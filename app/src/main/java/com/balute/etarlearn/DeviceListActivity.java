/*
 * BLE device list: scan for BLE devices and return selected device address.
 */

package com.balute.etarlearn;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;

import com.balute.etarlearn.common.logger.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeviceListActivity extends Activity {

    private static final String TAG = "DeviceListActivity";
    public static String EXTRA_DEVICE_ADDRESS = "device_address";

    private static final int REQUEST_BLE_SCAN = 100;

    private BluetoothAdapter mBtAdapter;
    private BluetoothLeScanner mLeScanner;
    private ArrayAdapter<String> mDevicesAdapter;
    private final Map<String, String> mDeviceAddressToLine = new HashMap<>();
    private boolean mScanning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
        setContentView(R.layout.activity_device_list);

        setResult(Activity.RESULT_CANCELED);

        mBtAdapter = BluetoothAdapter.getDefaultAdapter();
        if (mBtAdapter == null) {
            Toast.makeText(this, R.string.bt_not_available, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mLeScanner = mBtAdapter.getBluetoothLeScanner();

        Button scanButton = (Button) findViewById(R.id.button_scan);
        if (scanButton != null) {
            scanButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mScanning) {
                        stopScan();
                    } else {
                        startBleScan();
                    }
                }
            });
        }

        mDevicesAdapter = new ArrayAdapter<>(this, R.layout.device_name);
        ListView pairedListView = (ListView) findViewById(R.id.paired_devices);
        if (pairedListView != null) {
            pairedListView.setAdapter(mDevicesAdapter);
            pairedListView.setOnItemClickListener(mDeviceClickListener);
        }
        View titlePaired = findViewById(R.id.title_paired_devices);
        if (titlePaired != null) {
            titlePaired.setVisibility(View.VISIBLE);
            if (titlePaired instanceof TextView) {
                ((TextView) titlePaired).setText(R.string.title_ble_devices);
            }
        }
        mDevicesAdapter.add(getString(R.string.ble_scan_hint));

        ListView newDevicesListView = (ListView) findViewById(R.id.new_devices);
        if (newDevicesListView != null) {
            newDevicesListView.setAdapter(new ArrayAdapter<>(this, R.layout.device_name));
            newDevicesListView.setVisibility(View.GONE);
        }
        View titleNew = findViewById(R.id.title_new_devices);
        if (titleNew != null) {
            titleNew.setVisibility(View.GONE);
        }
    }

    private boolean hasBleScanPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN)
                    == PackageManager.PERMISSION_GRANTED;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void requestBleScanPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.BLUETOOTH_SCAN}, REQUEST_BLE_SCAN);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_BLE_SCAN);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLE_SCAN && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startBleScan();
        } else {
            Toast.makeText(this, R.string.ble_scan_permission_required, Toast.LENGTH_SHORT).show();
        }
    }

    private void startBleScan() {
        if (mLeScanner == null) {
            Toast.makeText(this, "BLE not supported", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!hasBleScanPermission()) {
            requestBleScanPermission();
            return;
        }
        mDevicesAdapter.clear();
        mDeviceAddressToLine.clear();
        mScanning = true;
        setProgressBarIndeterminateVisibility(true);
        setTitle(R.string.scanning);
        try {
            mLeScanner.startScan(mScanCallback);
        } catch (SecurityException e) {
            Log.e(TAG, "startScan SecurityException", e);
            mScanning = false;
            setProgressBarIndeterminateVisibility(false);
            setTitle(R.string.select_device);
            Toast.makeText(this, "Scan failed", Toast.LENGTH_SHORT).show();
            return;
        }
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                stopScan();
            }
        }, 10000);
    }

    private void stopScan() {
        if (!mScanning || mLeScanner == null) return;
        try {
            mLeScanner.stopScan(mScanCallback);
        } catch (SecurityException ignored) { }
        mScanning = false;
        setProgressBarIndeterminateVisibility(false);
        setTitle(R.string.select_device);
        if (mDevicesAdapter.getCount() == 0) {
            mDevicesAdapter.add(getString(R.string.none_found));
        }
    }

    private final ScanCallback mScanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            BluetoothDevice device = result.getDevice();
            if (device == null) return;
            String address = device.getAddress();
            if (address == null || mDeviceAddressToLine.containsKey(address)) return;
            try {
                String name = device.getName();
                if (name == null) name = "Unknown";
                final String line = name + "\n" + address;
                mDeviceAddressToLine.put(address, line);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mDevicesAdapter.add(line);
                    }
                });
            } catch (SecurityException ignored) { }
        }

        @Override
        public void onScanFailed(int errorCode) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    stopScan();
                    Toast.makeText(DeviceListActivity.this, "Scan failed: " + errorCode, Toast.LENGTH_SHORT).show();
                }
            });
        }
    };

    private final AdapterView.OnItemClickListener mDeviceClickListener = new AdapterView.OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> av, View v, int position, long id) {
            stopScan();
            String info = ((TextView) v).getText().toString();
            if (info.length() < 17) return;
            String address = info.substring(info.length() - 17);
            if (!address.matches("[0-9A-Fa-f]{2}(:[0-9A-Fa-f]{2}){5}")) {
                return;
            }
            Intent intent = new Intent();
            intent.putExtra(EXTRA_DEVICE_ADDRESS, address);
            setResult(Activity.RESULT_OK, intent);
            finish();
        }
    };

    @Override
    protected void onDestroy() {
        stopScan();
        super.onDestroy();
    }
}
