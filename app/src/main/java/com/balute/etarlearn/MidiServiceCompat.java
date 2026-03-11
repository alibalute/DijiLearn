package com.balute.etarlearn;

import android.bluetooth.BluetoothDevice;

/**
 * Common interface for BLE and classic Bluetooth MIDI services so the fragment can use either.
 */
public interface MidiServiceCompat {
    int getState();
    void start();
    void stop();
    void connect(BluetoothDevice device, boolean secure);
    void write(byte[] out);
}
