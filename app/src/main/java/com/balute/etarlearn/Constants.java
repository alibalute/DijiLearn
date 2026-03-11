package com.balute.etarlearn;

/**
 * Created by Amehty on 2017-05-17.
 */

public class Constants {
    public static int SCREEN_WIDTH;
    public static int SCREEN_HEIGHT;
    public static int NOTE_NUMBERS[][] =
            {
                    {0,1,2,3,4,5,6,7,8,9,10,11},
                    {12,13,14,15,16,17,18,19,20,21,22,23},
                    {24,25,26,27,28,29,30,31,32,33,34,35},
                    {36,37,38,39,40,41,42,43,44,45,46,47},
                    {48,49,50,51,52,53,54,55,56,57,58,59},
                    {60,61,62,63,64,65,66,67,68,69,70,71},
                    {72,73,74,75,76,77,78,79,80,81,82,83},
                    {84,85,86,87,88,89,90,91,92,93,94,95},
                    {96,97,98,99,100,101,102,103,104,105,106,107},
                    {108,109,110,111,112,113,114,115,116,117,118,119},
                    {120,121,122,123,124,125,126,127}};

    public static char[] sharps = "FCGDAE".toCharArray();
    public static char[] flats = "BEADGC".toCharArray();


    // Message types sent from the BluetoothChatService Handler
    public static final int MESSAGE_STATE_CHANGE = 1;
    public static final int MESSAGE_READ = 2;
    public static final int MESSAGE_WRITE = 3;
    public static final int MESSAGE_DEVICE_NAME = 4;
    public static final int MESSAGE_TOAST = 5;
    public static final int MESSAGE_NOTE_ON = 6;
    public static final int MESSAGE_NOTE_OFF = 7;
    public static final int MESSAGE_PITCH_BEND = 8;
    public static final int MESSAGE_SYS_REAL_TIME = 9;
    /** Try classic Bluetooth (SPP) for MIDI when BLE MIDI service not found. Bundle key: {@link #EXTRA_DEVICE_ADDRESS} */
    public static final int MESSAGE_TRY_CLASSIC_BT = 10;

    // Key names received from the BluetoothChatService Handler
    public static final String DEVICE_NAME = "device_name";
    public static final String TOAST = "toast";
    public static final String EXTRA_DEVICE_ADDRESS = "device_address";

    public static final byte NOTE_OFF = (byte) 0x80;
    public static final byte NOTE_ON = (byte) 0x90;
    public static final byte NOTE_OFF_ONE = (byte) 0x81;
    public static final byte NOTE_ON_ONE = (byte) 0x91;
    public static final byte POLY_PRESSURE = (byte)0xA0;
    public static final byte CONTROL_CHANGE = (byte)0xB0;
    public static final byte PROGRAM_CHANGE = (byte)0xC0;
    public static final byte MONO_PRESSURE = (byte)0xD0;
    public static final byte PITCH_BEND = (byte)0xE0;
    public static final byte ACCEL_VIBR = (byte)0xF0;
    public static final byte SYS_REAL_TIME = (byte)0xFB;

}
