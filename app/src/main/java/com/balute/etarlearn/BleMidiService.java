package com.balute.etarlearn;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

/**
 * BLE MIDI service using standard GATT MIDI over BLE (MMA spec).
 * Replaces classic Bluetooth SPP with BLE for MIDI I/O.
 */
public class BleMidiService implements MidiServiceCompat {

    private static final String TAG = "BleMidiService";

    // Standard BLE MIDI GATT service and characteristic (MMA / MIDI over BLE)
    private static final UUID MIDI_SERVICE_UUID = UUID.fromString("03B80E5A-EDE8-4B33-A751-6C34F2A6D78D");
    // 16-bit MIDI service UUID (Bluetooth SIG) as fallback for some devices
    private static final UUID MIDI_SERVICE_UUID_ALT = UUID.fromString("00001826-0000-1000-8000-00805f9b34fb");
    private static final UUID MIDI_CHARACTERISTIC_UUID = UUID.fromString("7772E5DB-3868-4112-A1A9-F2669D106BF3");
    private static final UUID MIDI_CHARACTERISTIC_UUID_ALT = UUID.fromString("00002B84-0000-1000-8000-00805f9b34fb");
    private static final UUID CLIENT_CHARACTERISTIC_CONFIG = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    // BLE MIDI packet: first byte header (0x80-0x8F), then timestamp byte(s), then MIDI bytes
    private static final byte BLE_MIDI_HEADER = (byte) 0x80;

    public static final int STATE_NONE = 0;
    public static final int STATE_LISTEN = 1;
    public static final int STATE_CONNECTING = 2;
    public static final int STATE_CONNECTED = 3;

    private final BluetoothAdapter mAdapter;
    private final Handler mHandler;
    private BluetoothGatt mGatt;
    private BluetoothGattCharacteristic mMidiCharacteristic;
    /** Device we're enabling notifications for; used in onDescriptorWrite to call connected(). */
    private BluetoothDevice mPendingConnectedDevice;
    private int mState = STATE_NONE;
    private int mNewState = mState;

    private final Object mWriteLock = new Object();
    private final Deque<byte[]> mWriteQueue = new ArrayDeque<>();
    private boolean mWritePending;

    /** Buffer for incoming BLE MIDI packets (strip header, then parse NOTE_ON/NOTE_OFF). */
    private final Deque<Byte> mRxBuffer = new ArrayDeque<>();

    public BleMidiService(Context context, Handler handler) {
        mAdapter = BluetoothAdapter.getDefaultAdapter();
        mHandler = handler;
        mState = STATE_NONE;
        mNewState = mState;
    }

    public synchronized int getState() {
        return mState;
    }

    /**
     * Start listening / idle. For BLE we don't listen like classic BT; this just sets state to LISTEN.
     */
    public synchronized void start() {
        if (mState == STATE_NONE) {
            mState = STATE_LISTEN;
            mNewState = mState;
            updateUserInterfaceTitle();
        }
    }

    /**
     * Connect to a BLE device. Device should be from BLE scan.
     */
    public synchronized void connect(BluetoothDevice device, boolean ignoredSecure) {
        if (device == null) return;
        if (mState == STATE_CONNECTING || mState == STATE_CONNECTED) {
            if (mGatt != null) {
                mGatt.close();
                mGatt = null;
            }
        }
        mState = STATE_CONNECTING;
        updateUserInterfaceTitle();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mGatt = device.connectGatt(null, false, mGattCallback, BluetoothDevice.TRANSPORT_LE);
            } else {
                mGatt = device.connectGatt(null, false, mGattCallback);
            }
        } catch (SecurityException e) {
            Log.e(TAG, "connectGatt SecurityException", e);
            connectionFailed();
        }
    }

    public synchronized void stop() {
        if (mGatt != null) {
            try {
                mGatt.close();
            } catch (Exception e) {
                Log.e(TAG, "close Gatt", e);
            }
            mGatt = null;
        }
        mMidiCharacteristic = null;
        mPendingConnectedDevice = null;
        mState = STATE_NONE;
        mWriteQueue.clear();
        mWritePending = false;
        mRxBuffer.clear();
        updateUserInterfaceTitle();
    }

    public void write(byte[] out) {
        if (out == null || out.length == 0) return;
        synchronized (this) {
            if (mState != STATE_CONNECTED || mMidiCharacteristic == null) return;
        }
        // Wrap in BLE MIDI packet: header 0x80, timestamp 0x80, then payload
        byte[] packet = new byte[out.length + 2];
        packet[0] = BLE_MIDI_HEADER;
        packet[1] = (byte) 0x80;
        System.arraycopy(out, 0, packet, 2, out.length);
        synchronized (mWriteLock) {
            mWriteQueue.add(packet);
            if (!mWritePending) {
                drainWriteQueue();
            }
        }
    }

    private void drainWriteQueue() {
        synchronized (mWriteLock) {
            if (mWritePending || mWriteQueue.isEmpty()) return;
            byte[] packet = mWriteQueue.poll();
            if (packet == null) return;
            mWritePending = true;
            BluetoothGattCharacteristic ch = mMidiCharacteristic;
            BluetoothGatt gatt = mGatt;
            if (ch == null || gatt == null) {
                mWritePending = false;
                return;
            }
            ch.setValue(packet);
            try {
                boolean ok = gatt.writeCharacteristic(ch);
                if (!ok) {
                    mWritePending = false;
                    drainWriteQueue();
                }
            } catch (SecurityException e) {
                Log.e(TAG, "writeCharacteristic SecurityException", e);
                mWritePending = false;
                drainWriteQueue();
            }
        }
    }

    private void onCharacteristicWriteDone() {
        synchronized (mWriteLock) {
            mWritePending = false;
            drainWriteQueue();
        }
    }

    private void updateUserInterfaceTitle() {
        mState = getState();
        Log.d(TAG, "updateUserInterfaceTitle() " + mNewState + " -> " + mState);
        mNewState = mState;
        mHandler.obtainMessage(Constants.MESSAGE_STATE_CHANGE, mNewState, -1).sendToTarget();
    }

    private void connectionFailed() {
        connectionFailedWithMessage("Unable to connect to BLE device");
    }

    private void connectionFailedWithMessage(String message) {
        mPendingConnectedDevice = null;
        Message msg = mHandler.obtainMessage(Constants.MESSAGE_TOAST);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.TOAST, message);
        msg.setData(bundle);
        mHandler.sendMessage(msg);
        mState = STATE_NONE;
        updateUserInterfaceTitle();
        start();
    }

    private void connectionLost() {
        mPendingConnectedDevice = null;
        Message msg = mHandler.obtainMessage(Constants.MESSAGE_TOAST);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.TOAST, "BLE device connection was lost");
        msg.setData(bundle);
        mHandler.sendMessage(msg);
        mState = STATE_NONE;
        if (mGatt != null) {
            try {
                mGatt.close();
            } catch (Exception ignored) { }
            mGatt = null;
        }
        mMidiCharacteristic = null;
        updateUserInterfaceTitle();
        start();
    }

    private void connected(BluetoothDevice device) {
        mState = STATE_CONNECTED;
        Message msg = mHandler.obtainMessage(Constants.MESSAGE_DEVICE_NAME);
        Bundle bundle = new Bundle();
        String name = null;
        try {
            name = device != null ? device.getName() : null;
        } catch (SecurityException ignored) { }
        bundle.putString(Constants.DEVICE_NAME, name != null ? name : "BLE device");
        msg.setData(bundle);
        mHandler.sendMessage(msg);
        updateUserInterfaceTitle();
    }

    /** BLE connected but no BLE MIDI service; close GATT and ask fragment to try classic Bluetooth (SPP). */
    private void tryClassicBluetoothFallback(BluetoothGatt gatt) {
        String address = null;
        try {
            if (gatt != null && gatt.getDevice() != null) {
                address = gatt.getDevice().getAddress();
            }
        } catch (SecurityException ignored) { }
        if (gatt != null) {
            gatt.close();
            mGatt = null;
        }
        mMidiCharacteristic = null;
        mState = STATE_NONE;
        updateUserInterfaceTitle();
        if (address != null && !address.isEmpty()) {
            Message msg = mHandler.obtainMessage(Constants.MESSAGE_TRY_CLASSIC_BT);
            Bundle bundle = new Bundle();
            bundle.putString(Constants.EXTRA_DEVICE_ADDRESS, address);
            msg.setData(bundle);
            mHandler.sendMessage(msg);
        } else {
            connectionFailedWithMessage("Device connected but BLE MIDI not found. Could not get device address for classic Bluetooth.");
        }
    }

    /** Find MIDI GATT service by iterating (more reliable than getService on some stacks). */
    private BluetoothGattService findMidiService(BluetoothGatt gatt) {
        try {
            List<BluetoothGattService> services = gatt.getServices();
            if (services == null) return null;
            String midi128 = MIDI_SERVICE_UUID.toString().toLowerCase();
            String midi16 = MIDI_SERVICE_UUID_ALT.toString().toLowerCase();
            for (BluetoothGattService s : services) {
                UUID u = s.getUuid();
                if (u == null) continue;
                String us = u.toString().toLowerCase();
                if (u.equals(MIDI_SERVICE_UUID) || u.equals(MIDI_SERVICE_UUID_ALT)
                        || us.equals(midi128) || us.equals(midi16)
                        || us.contains("1826") || us.contains("03b80e5a")) {
                    Log.d(TAG, "Found MIDI service: " + u);
                    return s;
                }
            }
            return null;
        } catch (SecurityException e) {
            Log.e(TAG, "getServices SecurityException", e);
            return null;
        }
    }

    /** Find MIDI I/O characteristic by iterating. */
    private BluetoothGattCharacteristic findMidiCharacteristic(BluetoothGattService midiService) {
        if (midiService == null) return null;
        try {
            List<BluetoothGattCharacteristic> chars = midiService.getCharacteristics();
            if (chars == null) return null;
            String midiChar128 = MIDI_CHARACTERISTIC_UUID.toString().toLowerCase();
            String midiChar16 = MIDI_CHARACTERISTIC_UUID_ALT.toString().toLowerCase();
            for (BluetoothGattCharacteristic c : chars) {
                UUID u = c.getUuid();
                if (u == null) continue;
                String us = u.toString().toLowerCase();
                if (u.equals(MIDI_CHARACTERISTIC_UUID) || u.equals(MIDI_CHARACTERISTIC_UUID_ALT)
                        || us.equals(midiChar128) || us.equals(midiChar16)
                        || us.contains("2b84") || us.contains("7772e5db")) {
                    Log.d(TAG, "Found MIDI characteristic: " + u);
                    return c;
                }
            }
            return null;
        } catch (SecurityException e) {
            Log.e(TAG, "getCharacteristics SecurityException", e);
            return null;
        }
    }

    /** Log device services for debugging when MIDI service is not found. */
    private void logServicesForDebug(BluetoothGatt gatt) {
        try {
            List<BluetoothGattService> services = gatt.getServices();
            if (services != null) {
                for (BluetoothGattService s : services) {
                    Log.d(TAG, "Device service: " + s.getUuid());
                }
            }
        } catch (SecurityException ignored) { }
    }

    /** Extract MIDI bytes from BLE MIDI packet (skip header + timestamp). */
    private void onMidiPacketReceived(byte[] value) {
        if (value == null || value.length < 3) return;
        // First byte: header (0x80-0x8F), second: timestamp. Rest is MIDI.
        int i = 2;
        while (i < value.length) {
            byte b = value[i];
            if ((b & (byte) 0x80) != 0) {
                // Status byte
                if (b == Constants.NOTE_ON || b == Constants.NOTE_ON_ONE) {
                    if (i + 3 <= value.length) {
                        byte[] onBuf = new byte[9];
                        onBuf[0] = value[i];
                        onBuf[1] = value[i + 1];
                        onBuf[2] = value[i + 2];
                        for (int j = 3; j < 9; j++) onBuf[j] = 0;
                        mHandler.obtainMessage(Constants.MESSAGE_NOTE_ON, 9, -1, onBuf).sendToTarget();
                        i += 3;
                        continue;
                    }
                } else if (b == Constants.NOTE_OFF || b == Constants.NOTE_OFF_ONE) {
                    if (i + 3 <= value.length) {
                        byte[] offBuf = new byte[6];
                        offBuf[0] = value[i];
                        offBuf[1] = value[i + 1];
                        offBuf[2] = value[i + 2];
                        for (int j = 3; j < 6; j++) offBuf[j] = 0;
                        mHandler.obtainMessage(Constants.MESSAGE_NOTE_OFF, 6, -1, offBuf).sendToTarget();
                        i += 3;
                        continue;
                    }
                }
                i++;
            } else {
                i++;
            }
        }
    }

    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.e(TAG, "GATT connection error status=" + status);
                connectionFailedWithMessage("BLE connection failed (code " + status + ")");
                return;
            }
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                try {
                    gatt.discoverServices();
                } catch (SecurityException e) {
                    Log.e(TAG, "discoverServices SecurityException", e);
                    connectionFailedWithMessage("BLE permission error during connection");
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                connectionLost();
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                connectionFailedWithMessage("BLE service discovery failed");
                return;
            }
            BluetoothGattService midiService = findMidiService(gatt);
            if (midiService == null) {
                logServicesForDebug(gatt);
                Log.i(TAG, "BLE MIDI service not found, trying classic Bluetooth for this device.");
                tryClassicBluetoothFallback(gatt);
                return;
            }
            mMidiCharacteristic = findMidiCharacteristic(midiService);
            if (mMidiCharacteristic == null) {
                Log.e(TAG, "MIDI characteristic not found in service");
                connectionFailedWithMessage("Device connected but BLE MIDI characteristic not found.");
                return;
            }
            try {
                if (!gatt.setCharacteristicNotification(mMidiCharacteristic, true)) {
                    connectionFailedWithMessage("Could not enable BLE MIDI notifications");
                    return;
                }
                mPendingConnectedDevice = gatt.getDevice();
                BluetoothGattDescriptor desc = mMidiCharacteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG);
                if (desc != null) {
                    desc.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                    gatt.writeDescriptor(desc);
                    // connected() will be called in onDescriptorWrite after notifications are enabled
                } else {
                    Log.w(TAG, "No CCC descriptor, considering connected anyway");
                    connected(mPendingConnectedDevice);
                    mPendingConnectedDevice = null;
                }
            } catch (SecurityException e) {
                Log.e(TAG, "setCharacteristicNotification SecurityException", e);
                connectionFailedWithMessage("BLE permission error enabling MIDI");
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            if (MIDI_CHARACTERISTIC_UUID.equals(characteristic.getUuid()) || MIDI_CHARACTERISTIC_UUID_ALT.equals(characteristic.getUuid())) {
                byte[] value = characteristic.getValue();
                onMidiPacketReceived(value);
            }
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            onCharacteristicWriteDone();
        }

        @Override
        public void onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            if (mPendingConnectedDevice != null) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    connected(mPendingConnectedDevice);
                } else {
                    Log.e(TAG, "Descriptor write failed, status=" + status);
                    connectionFailedWithMessage("Could not enable BLE MIDI (code " + status + ")");
                }
                mPendingConnectedDevice = null;
            }
        }
    };
}
