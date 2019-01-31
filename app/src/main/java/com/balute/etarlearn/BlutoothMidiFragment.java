package com.balute.etarlearn;

import android.app.ActionBar;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.balute.etarlearn.common.logger.Log;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Created by Amehty on 2017-06-06.
 */

public class BlutoothMidiFragment extends Fragment {
    private static final String TAG = "BluetoothChatFragment";

    private MessageCallBack mCallBack;

    // Intent request codes
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int REQUEST_CONNECT_DEVICE_INSECURE = 2;
    private static final int REQUEST_ENABLE_BT = 3;

    // Layout Views
    private ListView mMidiEventsView;


    /**
     * Name of the connected device
     */
    private String mConnectedDeviceName = null;

    /**
     * Array adapter for the midi events thread
     */
    private ArrayAdapter<String> mMidiEventsArrayAdapter;



    /**
     * Local Bluetooth adapter
     */
    private BluetoothAdapter mBluetoothAdapter = null;

    /**
     * Member object for the midi services
     */
    private BluetoothMidiService mMidiService = null;

    private Button connect;

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onActivityCreated(savedInstanceState);
//        mCallBack = (MessageCallBack) getActivity();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        // Get local Bluetooth adapter
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        // If the adapter is null, then Bluetooth is not supported
        if (mBluetoothAdapter == null) {
            FragmentActivity activity = getActivity();
            Toast.makeText(activity, "Bluetooth is not available", Toast.LENGTH_LONG).show();
            activity.finish();
        }
        mCallBack = (MessageCallBack) getActivity();
    }


    @Override
    public void onStart() {
        super.onStart();
        // If BT is not on, request that it be enabled.
        // setupChat() will then be called during onActivityResult
        if (!mBluetoothAdapter.isEnabled()) {
            Intent enableIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableIntent, REQUEST_ENABLE_BT);
            // Otherwise, setup the chat session
        } else if (mMidiService == null) {
            setupChat();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mMidiService != null) {
            mMidiService.stop();
            //mMidiService = null; //tried this to disconnect from the device, it didnt work

        }
    }

    @Override
    public void onResume() {
        super.onResume();

        // Performing this check in onResume() covers the case in which BT was
        // not enabled during onStart(), so we were paused to enable it...
        // onResume() will be called when ACTION_REQUEST_ENABLE activity returns.
        if (mMidiService != null) {
            // Only if the state is STATE_NONE, do we know that we haven't started already
            if (mMidiService.getState() == BluetoothMidiService.STATE_NONE) {
                // Start the Bluetooth chat services
                mMidiService.start();
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.fragment_bluetooth_midi, container, false);
/*///////*this connect button got moved to play activity
        connect = (Button) view.findViewById(R.id.connect);
        connect.setOnClickListener(new Button.OnClickListener() {

            @Override
            public void onClick(View view) {
                // Launch the DeviceListActivity to see devices and do scan
                Intent serverIntent = new Intent(getActivity(), DeviceListActivity.class);
                startActivityForResult(serverIntent, REQUEST_CONNECT_DEVICE_INSECURE);
            }
        });
*//////////
        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        mMidiEventsView = (ListView) view.findViewById(R.id.in);
    }

    /**
     * Set up the UI and background operations for chat.
     */
    private void setupChat() {
        Log.d(TAG, "setupChat()");

        // Initialize the array adapter for the midi event thread
        mMidiEventsArrayAdapter = new ArrayAdapter<String>(getActivity(), R.layout.message);

        mMidiEventsView.setAdapter(mMidiEventsArrayAdapter);


        // Initialize the BluetoothMidiService to perform bluetooth connections
        mMidiService = new BluetoothMidiService(getActivity(), mHandler);

    }

    /**
     * Makes this device discoverable for 300 seconds (5 minutes).
     */
    private void ensureDiscoverable() {
        if (mBluetoothAdapter.getScanMode() !=
                BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE) {
            Intent discoverableIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE);
            discoverableIntent.putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300);
            startActivity(discoverableIntent);
        }
    }


    /**
     * Updates the status on the action bar.
     *
     * @param resId a string resource ID
     */
    private void setStatus(int resId) {
        FragmentActivity activity = getActivity();
        if (null == activity) {
            return;
        }
        final ActionBar actionBar = activity.getActionBar();
        if (null == actionBar) {
            return;
        }
        actionBar.setSubtitle(resId);
    }

    /**
     * Updates the status on the action bar.
     *
     * @param subTitle status
     */
    private void setStatus(CharSequence subTitle) {
        FragmentActivity activity = getActivity();
        if (null == activity) {
            return;
        }
        final ActionBar actionBar = activity.getActionBar();
        if (null == actionBar) {
            return;
        }
        actionBar.setSubtitle(subTitle);
    }

    private final static char[] mChars = "0123456789ABCDEF".toCharArray();


    public static String byte2HexStr(byte[] b, int iLen){
        StringBuilder sb = new StringBuilder();
        for (int n=0; n<iLen; n++){
            sb.append(mChars[(b[n] & 0xFF) >> 4]);
            sb.append(mChars[b[n] & 0x0F]);
            sb.append(' ');
        }
        return sb.toString().trim().toUpperCase(Locale.US);
    }

    private int noteNum;
    private long startTime;
    byte[] readBuf;
    String midiEvent;
    ArrayList<int[]> noteStack = new ArrayList<>();

    /**
     * The Handler that gets information back from the BluetoothMidiService
     */
    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {

            int noteNumber;
            int vel;
            int stringNum ;
            int upDown ;
            FragmentActivity activity = getActivity();
            switch (msg.what) {
                case Constants.MESSAGE_STATE_CHANGE:
                    switch (msg.arg1) {
                        case BluetoothMidiService.STATE_CONNECTED:
                            setStatus(getString(R.string.title_connected_to, mConnectedDeviceName));
                            mMidiEventsArrayAdapter.clear();
                            break;
                        case BluetoothMidiService.STATE_CONNECTING:
                            setStatus(R.string.title_connecting);
                            break;
                        case BluetoothMidiService.STATE_LISTEN:
                        case BluetoothMidiService.STATE_NONE:
                            setStatus(R.string.title_not_connected);
                            break;
                    }
                    break;

                case Constants.MESSAGE_READ:
                    readBuf = (byte[]) msg.obj;
                    midiEvent = byte2HexStr(readBuf, msg.arg1);
                    //mMidiEventsArrayAdapter.add(mConnectedDeviceName + ": " + midiEvent + " " + "read bytes: " + msg.arg1);
                    break;

                case Constants.MESSAGE_NOTE_ON:
                    readBuf = (byte[]) msg.obj;
                    midiEvent = byte2HexStr(readBuf, msg.arg1);

                    String[] events = midiEvent.split(" ");
                    noteNumber = (Integer.parseInt(events[1], 16)) - 12; // 12 is subtracted because the notes that eTar sends through bluetooth are apparently one octave higher than standard
                     vel = Integer.parseInt(events[2], 16);
                     stringNum = Integer.parseInt(events[4], 16);
                     upDown = Integer.parseInt(events[5], 16);

                    startTime = System.currentTimeMillis();

                    int[] note = {noteNumber, vel, stringNum, upDown};

                    noteStack.add(0, note);

                    mCallBack.onNOTE_ONRead(noteNumber, vel, stringNum, upDown, startTime);

                    //mMidiEventsArrayAdapter.add(mConnectedDeviceName + ": " + midiEvent + " " + "read bytes: " + msg.arg1);

                    break;

                case Constants.MESSAGE_NOTE_OFF:
                    readBuf = (byte[]) msg.obj;
                    midiEvent = byte2HexStr(readBuf, msg.arg1);

                    events = midiEvent.split(" ");
                    noteNumber = (Integer.parseInt(events[1], 16)) - 12;  // 12 is subtracted because the notes that eTar sends through bluetooth are apparently one octave higher than standard

                    for (int[] n: noteStack) {

                    }

                    int elapsedTime = (int) (System.currentTimeMillis() - startTime);
                    mCallBack.onNOTE_OFFRead(elapsedTime, noteNumber);

                   // mMidiEventsArrayAdapter.add(mConnectedDeviceName + ": " + midiEvent + " " + "read bytes: " + msg.arg1);


                    break;
                case Constants.MESSAGE_PITCH_BEND:
                    readBuf = (byte[]) msg.obj;
                    midiEvent = byte2HexStr(readBuf, msg.arg1);

                   // mMidiEventsArrayAdapter.add(mConnectedDeviceName + ": " + midiEvent + " " + "read bytes: " + msg.arg1);


                    break;
                case Constants.MESSAGE_SYS_REAL_TIME:
                    readBuf = (byte[]) msg.obj;
                    midiEvent = byte2HexStr(readBuf, msg.arg1);

                   // mMidiEventsArrayAdapter.add(mConnectedDeviceName + ": " + midiEvent + " " + "read bytes: " + msg.arg1);


                    break;
                case Constants.MESSAGE_DEVICE_NAME:
                    // save the connected device's name
                    mConnectedDeviceName = msg.getData().getString(Constants.DEVICE_NAME);
                    if (null != activity) {
                        Toast.makeText(activity, "Connected to "
                                + mConnectedDeviceName, Toast.LENGTH_SHORT).show();
                    }
                    break;
                case Constants.MESSAGE_TOAST:
                    if (null != activity) {
                        Toast.makeText(activity, msg.getData().getString(Constants.TOAST),
                                Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        }
    };

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_CONNECT_DEVICE_SECURE:
                // When DeviceListActivity returns with a device to connect
                if (resultCode == Activity.RESULT_OK) {
                    connectDevice(data, true);
                }
                break;
            case REQUEST_CONNECT_DEVICE_INSECURE:
                // When DeviceListActivity returns with a device to connect
                if (resultCode == Activity.RESULT_OK) {
                    connectDevice(data, false);
                }
                break;
            case REQUEST_ENABLE_BT:
                // When the request to enable Bluetooth returns
                if (resultCode == Activity.RESULT_OK) {
                    // Bluetooth is now enabled, so set up a chat session
                    setupChat();
                } else {
                    // User did not enable Bluetooth or an error occurred
                    Log.d(TAG, "BT not enabled");
                    Toast.makeText(getActivity(), R.string.bt_not_enabled_leaving,
                            Toast.LENGTH_SHORT).show();
                    getActivity().finish();
                }
        }
    }

    /**
     * Establish connection with other device
     *
     * @param data   An {@link Intent} with {@link DeviceListActivity#EXTRA_DEVICE_ADDRESS} extra.
     * @param secure Socket Security type - Secure (true) , Insecure (false)
     */
    private void connectDevice(Intent data, boolean secure) {
        // Get the device MAC address
        String address = data.getExtras()
                .getString(DeviceListActivity.EXTRA_DEVICE_ADDRESS);
        // Get the BluetoothDevice object
        BluetoothDevice device = mBluetoothAdapter.getRemoteDevice(address);
        // Attempt to connect to the device
        mMidiService.connect(device, secure);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.bluetooth_chat, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.secure_connect_scan: {
                // Launch the DeviceListActivity to see devices and do scan
                Intent serverIntent = new Intent(getActivity(), DeviceListActivity.class);
                startActivityForResult(serverIntent, REQUEST_CONNECT_DEVICE_SECURE);
                return true;
            }
            case R.id.insecure_connect_scan: {
                // Launch the DeviceListActivity to see devices and do scan
                Intent serverIntent = new Intent(getActivity(), DeviceListActivity.class);
                startActivityForResult(serverIntent, REQUEST_CONNECT_DEVICE_INSECURE);
                return true;
            }
            case R.id.discoverable: {
                // Ensure this device is discoverable by others
                ensureDiscoverable();
                return true;
            }
        }
        return false;
    }
}
