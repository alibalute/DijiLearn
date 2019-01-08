package com.balute.etarlearn;

import android.app.ActionBar;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.ParcelUuid;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.PopupWindow;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

public class SettingsActivity extends AppCompatActivity {

    BluetoothAdapter BA;
    private Set<BluetoothDevice> pairedDevices;


    boolean[] sustainTable = {
            false,    //Acoustic Grand Piano
            false,    //Bright Grand Piano
            false,    //Electric Grand Piano
            false,    //Honky Tonk Grand Piano
            false,    //Electric Piano 1
            false,    //Electric Piano 2
            false,    //Harpsichord
            false,    //Clavi
            false,    //Celesta
            false,    //Glockenspiel
            true,    //Music Box
            false,    //Vibraphone
            false,    //Marimba
            false,    //Xylophone
            false,    //Tubular Bells
            false,    //Dulcimer
            true,    //Drawbar Organ
            true,    //Percussive Organ
            true,    //Rock Organ
            true,    //Church Organ
            true,    //Reed Organ
            true,    //Accordion
            true,    //Harmonica
            true,    //Tango Accordion
            false,    //Acoustic Guitar (nylon)
            false,    //Acoustic Guitar (steel)
            false,    //Electric Guitar (jazz)
            false,    //Electric Guitar (clean)
            false,    //Electric Guitar (muted)
            true,    //Overdriven Guitar
            true,    //Distortion Guitar
            false,    //Guitar Harmonics
            false,    //Acoustic Bass
            false,    //Electric Bass (finger)
            false,    //Electric Bass (pick)
            false,    //Fretless Bass
            false,    //Slap Bass 1
            false,    //Slap Bass 2
            false,    //Synth Bass 1
            false,    //Synth Bass 2
            true,    //Violin
            true,    //Viola
            true,    //Cello
            true,    //Contrabass
            true,    //Tremolo Strings
            false,    //Pizzicato Strings
            false,    //Orchestral Harp
            false,    //Timpani
            true,    //String Ensembles 1
            true,    //String Ensembles 2
            true,    //Synth Strings 1
            true,    //Synth Strings 2
            true,    //Choir Aahs
            true,    //Voice Oohs
            true,    //Synth Voice
            false,    //Orchestra Hit
            true,    //Trumpet
            true,    //Trombone
            true,    //Tuba
            true,    //Muted Trumpet
            true,    //French Horn
            true,    //Brass Section
            true,    //Synth Brass 1
            true,    //Synth Brass 2
            true,    //Soprano Sax
            true,    //Alto Sax
            true,    //Tenor Sax
            true,    //Baritone Sax
            true,    //Oboe
            true,    //English Horn
            true,    //Bassoon
            true,    //Clarinet
            true,    //Piccolo
            true,    //Flute
            true,    //Recorder
            true,    //Pan Flute
            true,    //Blown Bottle
            true,    //Shakuhachi
            true,    //Whistle
            true,    //Ocarina
            true,    //Square Lead (Lead 1)
            true,    //Saw Lead (Lead)
            true,    //Calliope Lead (Lead 3)
            true,    //Chiff Lead (Lead 4)
            true,    //Charang Lead (Lead 5)
            true,    //Voice Lead (Lead 6)
            true,    //Fifths Lead (Lead 7)
            true,    //Bass + Lead (Lead 8)
            true,    //New Age (Pad 1)
            true,    //Warm Pad (Pad 2)
            true,    //Polysynth (Pad 3)
            true,    //Choir (Pad 4)
            false,    //Bowed (Pad 5)
            false,    //Metallic (Pad 6)
            true,    //Halo (Pad 7)
            true,    //Sweep (Pad 8)
            true,    //Rain (FX 1)
            true,    //Sound Track (FX 2)
            false,    //Crystal (FX 3)
            false,    //Atmosphere (FX 4)
            false,    //Brightness (FX 5)
            true,    //Goblins (FX 6)
            true,    //Echoes (FX 7)
            true,    //Sci-Fi (FX 8)
            false,    //Sitar
            false,    //Banjo
            false,    //Shamisen
            false,    //Koto
            false,    //Kalimba
            true,    //Bag Pipe
            true,    //Fiddle
            true,    //Shanai
            false,    //Tinkle Bell
            false,    //Agogo
            false,    //Pitched Percussion
            false,    //Woodblock
            false,    //Taiko Drum
            false,    //Melodic Tom
            false,    //Synth Drum
            false,    //Reverse Cymbal
            false,    //Guitar Fret Noise
            false,    //Breath Noise
            true,    //Seashore
            false,    //Bird Tweet
            false,    //Telephone Ring
            true,    //Helicopter
            true,    //Applause
            false    //Gunshot
    };

    private BufferedOutputStream outputStream;
    private BufferedInputStream inputStream;
    private Spinner spinBTPairedList;

    //Select From List...
    private TextView txtBTConnected;
    private TextView txtBTConnStat;

    //Variables/Objects for Instrument Tuning
    private Spinner spinnerTuning;

    private SeekBar seekBarVolume;
    private TextView textViewVol;
    private SeekBar seekBarVibrato;
    private TextView txtViewVib;
    private SeekBar seekBarTranspose;
    private TextView textViewTrans;

    //private TextView txtBendSens;
    //private SeekBar seekPBSensitivity;

    private TextView txtTapDebounce;
    private SeekBar seekTapDebounce;

    private TextView txtDerivOffThresh;
    private SeekBar seekDerivOffThresh;

    private TextView txtDerivOnThresh;
    private SeekBar seekDerivOnThresh;

    private TextView txtDeflOffThresh;
    private SeekBar seekDeflOffThresh;

    private TextView txtDeflOnThresh;
    private SeekBar seekDeflOnThresh;

    private TextView txtVelocitySensitivity;
    private SeekBar sbVelocitySensitivity;

    private TextView txtConstVelocity;
    private SeekBar sbConstVelocity;

    private TextView txtPitchCenter;
    private SeekBar sbPitchCenter;

    private TextView txtSampleTime;
    private SeekBar sbSampleTime;

    private Spinner spinUSBConnectionType;

    private Spinner spinStr1Note;
    private Spinner spinStr2Note;
    private Spinner spinStr3Note;
    private Spinner spinStr4Note;

    private Spinner spinStr1Octave;
    private Spinner spinStr2Octave;
    private Spinner spinStr3Octave;
    private Spinner spinStr4Octave;

    private Spinner spinChannels;
    //string_channels

    //Variables/Objects for Instrument Setup
    private Spinner spinnerInst;
    private Spinner spinnerPitch;
    private Switch swiLeft;

    //Tuning interface objects
    private Switch swiSustain;
    private Switch swiPercussion;
    private Switch swiChord;
    private Switch swiHammer;
    private Switch swiQTones;
    private Switch swiNoteOnRelease;
    private Switch swiStaccato;
    private Switch swiCustomTuning;

    private ToggleButton tbtnSpeakers;
    private ToggleButton toggle1;
    private Button bQuickSettingEtar;
    private Button bQuickSettingUkulele;
    private Button btnSaveSettings;
    private Button btnLoadSettings;


    //State variables to track interface values and write out to file
    //for application state preservation on shut down and restart (phone rotate)
    //Variables for the slider bar interfaces
    int[] uiStates;
    public static final int volumeState=0;
    public static final int vibratoState=1;
    public static final int transposeState=2;

    //Variables for spinner interfaces
    public static final int intrumentState=3;
    public static final int pitchState=4;
    public static final int tuningState=5;

    //Variables for switch interfaces
    public static final int sustainState=6;
    public static final int percusState=7;
    public static final int chordState=8;
    public static final int hammerState=9;
    public static final int qtoneState=10;
    public static final int lefthandState=11;
    public static final int noteOnReleaseState=12;

    public static final int derivStartThreshState = 13;
    public static final int derivReturnThreshState=14;
    public static final int deflStartThreshState=15;
    public static final int deflReturnThreshState=16;
    public static final int tapDebounceState = 17;

    public static final int usbConnTypeState = 18;
    public static final int velocitySensState = 19;
    public static final int staccatoState=20;

    public static final int str1TuneState=21;
    public static final int str2TuneState=22;
    public static final int str3TuneState=23;
    public static final int str4TuneState=24;


    public static final int str1OctaveState=25;
    public static final int str2OctaveState=26;
    public static final int str3OctaveState=27;
    public static final int str4OctaveState=28;
    public static final int constVelocityState=29;
    public static final int customTuningState=30;
    public static final int speakersState=31;
    public static final int pitchCenterState=32;
    public static final int sampleTimeState=33;
    public static final int noteChannelsState=34;

    BluetoothConnect conn;
    BTConnectionManager btConnectionManager;
    BluetoothSocket btSocket = null;

    //Popup window stuff
    LayoutInflater layoutInflater;
    View popupView;
    PopupWindow popupWindow;

    int progBarVolume = 10;
    int progBarVibrato = 10;
    int progBarTranspose = 12;
    int progBarPBSens = 0;

    //Varaibles for bluetooth connection
    String btDeviceName="";

    int uiInitFlag;
    int btConnectionFlag;
    int btEnabledFlag;
    int valueLoadFlag;

    //Timer Variables for keep alive BT packet
    private Timer timer;
    private TimerTask tTask;
    private Handler hTimerHandler;
    private int btWriteFalg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN );
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_settings);
        uiStates = new int[50];
        uiInitFlag=0;
        btConnectionFlag=0;
        btEnabledFlag=0;
        valueLoadFlag=0;
        btWriteFalg = 0;

        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        hTimerHandler = new Handler();

        mText = (TextView) findViewById(R.id.midiEvents);

        //Instantiate UI objects
        //Bluetooth Interface
        txtBTConnected = (TextView) findViewById(R.id.textViewBTConn);
        txtBTConnStat = (TextView) findViewById(R.id.textViewConnStat);
        toggle1 = (ToggleButton) findViewById(R.id.toggleButton);

        spinBTPairedList = (Spinner)findViewById(R.id.spinnerBTPaired);
        spinnerInst = (Spinner) findViewById(R.id.spinInstrument);
        spinnerPitch = (Spinner) findViewById(R.id.spinPitch);
        spinnerTuning = (Spinner) findViewById(R.id.spinTune);

        //Progress Bars
        textViewVol = (TextView) findViewById(R.id.labelVolume);
        txtViewVib = (TextView) findViewById(R.id.labelVibrato);
        textViewTrans = (TextView) findViewById(R.id.labelTranspose);
        txtConstVelocity = (TextView)findViewById(R.id.labelConstVelocity);

        seekBarVolume = (SeekBar) findViewById(R.id.seekBarVol);
        seekBarVibrato = (SeekBar) findViewById(R.id.seekBarVib);
        seekBarTranspose = (SeekBar) findViewById(R.id.seekBarTransp);
        //seekPBSensitivity = (SeekBar)findViewById(R.id.seekBendSens);
        sbConstVelocity = (SeekBar)findViewById(R.id.seekbarConstVelocity);

        swiLeft = (Switch) findViewById(R.id.switchLeft);
        swiSustain = (Switch) findViewById(R.id.switchSustain);
        swiPercussion = (Switch) findViewById(R.id.switchPercussion);
        swiChord = (Switch) findViewById(R.id.switchChord);
        swiHammer = (Switch) findViewById(R.id.switchHammer);
        swiQTones = (Switch) findViewById(R.id.switchQT);
        swiNoteOnRelease = (Switch)findViewById(R.id.switchNoteOnRelease);
        swiStaccato = (Switch)findViewById(R.id.switchStaccato);
        swiCustomTuning = (Switch)findViewById(R.id.switchCustomTuning);

        tbtnSpeakers = (ToggleButton)findViewById(R.id.tglbtnSpeakers);
        //txtBendSens = (TextView)findViewById(R.id.txtBendSensitivity);

        txtTapDebounce= (TextView)findViewById(R.id.textTapDebounce);
        seekTapDebounce=(SeekBar)findViewById(R.id.seekbarTapDebounce);

        //Seek Bar pair for the derivative (plucked insturments) thresholds
        txtDerivOnThresh=(TextView)findViewById(R.id.textDerivOnThresh);
        seekDerivOnThresh=(SeekBar)findViewById(R.id.seekbarStrumThresh);
        txtDerivOffThresh=(TextView)findViewById(R.id.textDerivOffThresh);
        seekDerivOffThresh=(SeekBar)findViewById(R.id.seekBarDerivOffThresh);
        //Seek Bar pair for the deflection (bowed instrument) thresholds
        txtDeflOnThresh=(TextView)findViewById(R.id.textDeflStartThresh);
        seekDeflOnThresh=(SeekBar)findViewById(R.id.seekbarStartThresh);
        txtDeflOffThresh=(TextView)findViewById(R.id.textDeflOffThresh);
        seekDeflOffThresh=(SeekBar)findViewById(R.id.seekbarReturnThreshold);

        txtVelocitySensitivity=(TextView)findViewById(R.id.textVelocitySens);
        sbVelocitySensitivity=(SeekBar)findViewById(R.id.seekVelocitySens);

        txtPitchCenter=(TextView)findViewById(R.id.labelPitchCenter);
        sbPitchCenter=(SeekBar) findViewById(R.id.seekbarPitchCenter);

        txtSampleTime=(TextView)findViewById(R.id.labelSampleTime);
        sbSampleTime=(SeekBar)findViewById(R.id.seekbarSampleTime);

        spinUSBConnectionType=(Spinner) findViewById(R.id.spinnerUSBConnType);
        spinChannels=(Spinner)findViewById(R.id.spinnerNoteChannels);
        spinStr1Note=(Spinner)findViewById(R.id.spinnerStr1Note);
        spinStr2Note=(Spinner)findViewById(R.id.spinnerStr2Note);
        spinStr3Note=(Spinner)findViewById(R.id.spinnerStr3Note);
        spinStr4Note=(Spinner)findViewById(R.id.spinnerStr4Note);

        spinStr1Octave=(Spinner)findViewById(R.id.spinnerStr1Oct);
        spinStr2Octave=(Spinner)findViewById(R.id.spinnerStr2Oct);
        spinStr3Octave=(Spinner)findViewById(R.id.spinnerStr3Oct);
        spinStr4Octave=(Spinner)findViewById(R.id.spinnerStr4Oct);

        bQuickSettingEtar=(Button)findViewById(R.id.bQSEtar);
        bQuickSettingUkulele=(Button)findViewById(R.id.bQSUkulele);
        btnSaveSettings=(Button)findViewById(R.id.btnSaveUISettings);
        btnLoadSettings=(Button)findViewById(R.id.btnLoadUISettings);


/////////////// Seekbars

        sbSampleTime.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[sampleTimeState]=progress;
                txtSampleTime.setText("Sample Time:"+String.valueOf(progress)+"ms");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x46, uiStates[sampleTimeState]);
            }
        });

        sbPitchCenter.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[pitchCenterState]=progress;
                txtPitchCenter.setText("Pitch Center:"+String.valueOf(progress-200));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x43,(uiStates[pitchCenterState]-200) );
            }
        });

        sbVelocitySensitivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[velocitySensState]=progress;
                txtVelocitySensitivity.setText("Velocity Sensitivity:"+String.valueOf(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x44,uiStates[velocitySensState]);
            }
        });


        ///Derivative threshold
        seekDerivOnThresh.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[derivStartThreshState]=progress;
                txtDerivOnThresh.setText("Deriv. On Threshold:"+String.valueOf(progress));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x36,uiStates[derivStartThreshState]);
            }
        });

        seekDerivOffThresh.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[derivReturnThreshState]=progress;
                txtDerivOffThresh.setText("Deriv. Off Threshold:"+String.valueOf(progress));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x42,uiStates[derivReturnThreshState]);
            }
        });

        //Deflection threshold
        seekDeflOnThresh.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[deflStartThreshState]=progress;
                txtDeflOnThresh.setText("Defl. On Threshold:"+String.valueOf(progress));
                if(!fromUser){
                    new BluetoothWrite().execute(0x37,uiStates[deflStartThreshState]);
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x37,uiStates[deflStartThreshState]);
            }
        });

        seekDeflOffThresh.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[deflReturnThreshState]=progress;
                if(progress>uiStates[deflStartThreshState]){
                    seekDeflOnThresh.setProgress(progress);
                }
                txtDeflOffThresh.setText("Defl. Off Threshold:"+String.valueOf(progress));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x38,uiStates[deflReturnThreshState]);
            }
        });

        seekTapDebounce.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[tapDebounceState]=progress;
                txtTapDebounce.setText("Hammer On Delay:"+String.valueOf(progress));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x39,uiStates[tapDebounceState]);
            }
        });

        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                progBarVolume = progress;
                uiStates[volumeState] = progress;
                textViewVol.setText("Volume: " + progBarVolume);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                textViewVol.setText("Volume: " + progBarVolume);
                new BluetoothWrite().execute(23, progBarVolume);
            }
        });

        seekBarVibrato.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                progBarVibrato = progress;
                uiStates[vibratoState] = progress;
                txtViewVib.setText("Vibrato: " + progBarVibrato);
                if(!fromUser){
                    new BluetoothWrite().execute(13, progBarVibrato);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                txtViewVib.setText("Vibrato: " + progBarVibrato);
                new BluetoothWrite().execute(13, progBarVibrato);
            }
        });
        //seekBarVibrato.setProgress(0);
        //seekBarVibrato.setEnabled(false);

        seekBarTranspose.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                progBarTranspose = progress;
                uiStates[transposeState] = progress;
                textViewTrans.setText("Transpose: " + (progress-12));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(25, (progBarTranspose-12) );
            }
        });

        sbConstVelocity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                uiStates[constVelocityState]=progress;
                if(progress==0) {
                    txtConstVelocity.setText("Constant Velocity:Off");
                    if(fromUser){
                        sbVelocitySensitivity.setEnabled(true);
                    }
                }else{
                    txtConstVelocity.setText("Constant Velocity:"+String.valueOf(progress));
                    if(fromUser) {
                        sbVelocitySensitivity.setEnabled(false);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                new BluetoothWrite().execute(0x45, (uiStates[constVelocityState]) );
            }
        });

/////////////// Spinners

        spinChannels.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                uiStates[noteChannelsState]=position;
                new BluetoothWrite().execute(0x47, position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        ArrayAdapter<CharSequence> noteChannelAdapter = ArrayAdapter.createFromResource(this,
                R.array.string_channels, android.R.layout.simple_spinner_item);
        // Drop down layout style - list view with radio button
        noteChannelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinChannels.setAdapter(noteChannelAdapter);

        spinStr1Note.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int octavePosition = spinStr1Octave.getSelectedItemPosition();
                uiStates[str1TuneState]=position;
                noteValue=(position)+((octavePosition+3)*24);
                new BluetoothWrite().execute(0x0F,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinStr2Note.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int octavePosition = spinStr2Octave.getSelectedItemPosition();
                uiStates[str2TuneState]=position;
                noteValue=(position)+((octavePosition+3)*24);
                new BluetoothWrite().execute(0x11,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinStr3Note.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int octavePosition = spinStr3Octave.getSelectedItemPosition();
                uiStates[str3TuneState]=position;
                noteValue=(position)+((octavePosition+3)*24);
                new BluetoothWrite().execute(0x12,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinStr4Note.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int octavePosition = spinStr4Octave.getSelectedItemPosition();
                uiStates[str4TuneState]=position;
                noteValue=(position)+((octavePosition+3)*24);
                new BluetoothWrite().execute(0x13,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        ArrayAdapter<CharSequence> stringNoteAdapter = ArrayAdapter.createFromResource(this,
                R.array.string_notes, android.R.layout.simple_spinner_item);
        // Drop down layout style - list view with radio button
        stringNoteAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinStr1Note.setAdapter(stringNoteAdapter);
        spinStr2Note.setAdapter(stringNoteAdapter);
        spinStr3Note.setAdapter(stringNoteAdapter);
        spinStr4Note.setAdapter(stringNoteAdapter);


        spinStr1Octave.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int notePosition = spinStr1Note.getSelectedItemPosition();
                uiStates[str1OctaveState]=position;
                noteValue=(notePosition)+((position+3)*24);
                new BluetoothWrite().execute(0x0F,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinStr2Octave.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int notePosition = spinStr2Note.getSelectedItemPosition();
                uiStates[str2OctaveState]=position;
                noteValue=(notePosition)+((position+3)*24);
                new BluetoothWrite().execute(0x11,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinStr3Octave.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int notePosition = spinStr3Note.getSelectedItemPosition();
                uiStates[str3OctaveState]=position;
                noteValue=(notePosition)+((position+3)*24);
                new BluetoothWrite().execute(0x12,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinStr4Octave.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int noteValue;
                int notePosition = spinStr4Note.getSelectedItemPosition();
                uiStates[str4OctaveState]=position;
                noteValue=(notePosition)+((position+3)*24);
                new BluetoothWrite().execute(0x13,noteValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        ArrayAdapter<CharSequence> octaveAdapter = ArrayAdapter.createFromResource(this,
                R.array.string_octaves, android.R.layout.simple_spinner_item);
        // Drop down layout style - list view with radio button
        octaveAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinStr1Octave.setAdapter(octaveAdapter);
        spinStr2Octave.setAdapter(octaveAdapter);
        spinStr3Octave.setAdapter(octaveAdapter);
        spinStr4Octave.setAdapter(octaveAdapter);


        spinnerInst.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d("InstSel","Enter");
                uiStates[intrumentState]=position;
                if(sustainTable[position]==false){
                    uiStates[sustainState]=1;
                    swiSustain.setChecked(true);
                }else{
                    uiStates[sustainState]=0;
                    swiSustain.setChecked(false);
                }

                new BluetoothWrite().execute(22, position);
                new BluetoothWrite().execute(1,uiStates[sustainState]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        ArrayAdapter<CharSequence> instrumentdataAdapter = ArrayAdapter.createFromResource(this,
                R.array.instrument_names, android.R.layout.simple_spinner_item);
        // Drop down layout style - list view with radio button
        instrumentdataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinnerInst.setAdapter(instrumentdataAdapter);

        spinnerTuning.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                new BluetoothWrite().execute(14, position);
                uiStates[tuningState]=position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        ArrayAdapter<CharSequence> tunedataAdapter = ArrayAdapter.createFromResource(this,
                R.array.tuning_names, android.R.layout.simple_spinner_item);
        // Drop down layout style - list view with radio button
        tunedataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinnerTuning.setAdapter(tunedataAdapter);

        spinnerPitch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                new BluetoothWrite().execute(0x34, position);
                uiStates[pitchState]=position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        ArrayAdapter<CharSequence> pitchdataAdapter = ArrayAdapter.createFromResource(this,
                R.array.pitch_names, android.R.layout.simple_spinner_dropdown_item);
        // Drop down layout style - list view with radio button
        pitchdataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinnerPitch.setAdapter(pitchdataAdapter);

        spinBTPairedList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int index = 0;
                BluetoothDevice btDevice = null;
                BluetoothSocket btSocket = null;
                if(btConnectionFlag==0) {
                    String deviceName =  spinBTPairedList.getSelectedItem().toString();

                    //verify that the name belongs to a valid paired device
                    for(BluetoothDevice device: pairedDevices){
                        if(deviceName.equals(device.getName())){
                            btDevice=device;
                        }
                    }

                    Log.d("BT Item Sel:", "Selected:" + deviceName);

                    if (btDevice != null) {
                        //Toast.makeText(getApplicationContext(), btDevice.getName(), Toast.LENGTH_LONG).show();
                        btDeviceName = btDevice.getName();
                        WriteBluetoothSettingsFile("BT_settings.txt", btDeviceName);
                        txtBTConnected.setText(btDeviceName);
                    }
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        ArrayAdapter<CharSequence> paireddataAdapter = ArrayAdapter.createFromResource(this,
                R.array.paired_names, android.R.layout.simple_spinner_item);
        // Drop down layout style - list view with radio button
        paireddataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinnerTuning.setAdapter(tunedataAdapter);



        spinUSBConnectionType.post(new Runnable() {
            @Override
            public void run() {
                spinUSBConnectionType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        new BluetoothWrite().execute(0x40, position);
                        //new BluetoothWrite().execute(0x43, position);
                        uiStates[usbConnTypeState]=position;

                        if(position==3){
                            seekBarVibrato.setProgress(0);
                            seekBarVibrato.setEnabled(false);
                        }
                        else if(position==5){
                            seekBarVibrato.setProgress(0);
                            swiQTones.setChecked(false);
                            seekBarVibrato.setEnabled(false);
                            swiQTones.setEnabled(false);
                        }
                        else{
                            swiQTones.setEnabled(true);
                            seekBarVibrato.setEnabled(true);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
            }
        });

        ArrayAdapter<CharSequence> ConntypeAdapter = ArrayAdapter.createFromResource(this,
                R.array.usb_connection_types, android.R.layout.simple_spinner_dropdown_item);
        // Drop down layout style - list view with radio button
        ConntypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinUSBConnectionType.setAdapter(ConntypeAdapter);
        /////////////// Switches

        swiStaccato.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    uiStates[staccatoState]=1;
                    new BluetoothWrite().execute(0x09,1);
                }else{
                    uiStates[staccatoState]=0;
                    new BluetoothWrite().execute(0x09,0);
                }
            }
        });

        swiNoteOnRelease.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // setting for sustain 0x01, sustain value 1
                    uiStates[noteOnReleaseState]=1;
                    new BluetoothWrite().execute(0x41, 1);
                } else {
                    uiStates[noteOnReleaseState]=0;
                    new BluetoothWrite().execute(0x41, 0);
                }
            }
        });

        swiSustain.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.d("SusEnter",String.valueOf(uiInitFlag));
                if (isChecked) {
                    // setting for sustain 0x01, sustain value 1
                    new BluetoothWrite().execute(1, 1);
                    uiStates[sustainState] = 1;
                } else {
                    new BluetoothWrite().execute(1, 0);
                    uiStates[sustainState]=0;
                }
            }
        });

        swiPercussion.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // setting for percussion 0x32, sustain value 1
                    new BluetoothWrite().execute(0x32, 1);
                    uiStates[percusState] = 1;
                } else {
                    new BluetoothWrite().execute(0x32, 0);
                    uiStates[percusState]=0;
                }
            }
        });

        swiChord.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // setting for ChordMode 0x35, chord value 1
                    new BluetoothWrite().execute(0x35, 1);
                    uiStates[chordState] = 1;
                } else {
                    new BluetoothWrite().execute(0x35, 0);
                    uiStates[chordState]=0;
                }
            }
        });

        swiHammer.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // setting for hammer or Tapping 0x06, tap value 1
                    new BluetoothWrite().execute(6, 1);
                    uiStates[hammerState] = 1;
                    seekTapDebounce.setEnabled(true);
                } else {
                    new BluetoothWrite().execute(6, 0);
                    uiStates[hammerState]=0;
                    seekTapDebounce.setEnabled(false);
                }
            }
        });

        swiQTones.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // setting for QuarterTones 0x15,  value 1
                    new BluetoothWrite().execute(0x15, 1);
                    uiStates[qtoneState] = 1;
                } else {
                    new BluetoothWrite().execute(0x15, 0);
                    uiStates[qtoneState] = 0;
                }
            }
        });

        swiLeft.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // setting for lefthand 0x14, lefthand value 1
                    new BluetoothWrite().execute(0x14, 1);
                    uiStates[lefthandState] = 1;

                } else {
                    new BluetoothWrite().execute(0x14, 0);
                    uiStates[lefthandState] = 0;
                }
            }
        });

        swiCustomTuning.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int noteValue=0;
                if(isChecked){
                    uiStates[customTuningState]=1;
                    spinnerTuning.setEnabled(false);
                    spinStr1Note.setEnabled(true);
                    spinStr2Note.setEnabled(true);
                    spinStr3Note.setEnabled(true);
                    spinStr4Note.setEnabled(true);
                    spinStr1Octave.setEnabled(true);
                    spinStr2Octave.setEnabled(true);
                    spinStr3Octave.setEnabled(true);
                    spinStr4Octave.setEnabled(true);

                    noteValue=(spinStr1Note.getSelectedItemPosition())+((spinStr1Octave.getSelectedItemPosition()+3)*24);
                    new BluetoothWrite().execute(0x0F,noteValue);
                    noteValue=(spinStr2Note.getSelectedItemPosition())+((spinStr2Octave.getSelectedItemPosition()+3)*24);
                    new BluetoothWrite().execute(0x11,noteValue);
                    noteValue=(spinStr3Note.getSelectedItemPosition())+((spinStr3Octave.getSelectedItemPosition()+3)*24);
                    new BluetoothWrite().execute(0x12,noteValue);
                    noteValue=(spinStr4Note.getSelectedItemPosition())+((spinStr4Octave.getSelectedItemPosition()+3)*24);
                    new BluetoothWrite().execute(0x13,noteValue);

                }else{
                    uiStates[customTuningState]=0;
                    spinnerTuning.setEnabled(true);
                    spinStr1Note.setEnabled(false);
                    spinStr2Note.setEnabled(false);
                    spinStr3Note.setEnabled(false);
                    spinStr4Note.setEnabled(false);
                    spinStr1Octave.setEnabled(false);
                    spinStr2Octave.setEnabled(false);
                    spinStr3Octave.setEnabled(false);
                    spinStr4Octave.setEnabled(false);

                    new BluetoothWrite().execute(14, uiStates[tuningState]);
                }
            }
        });

        //Toggle buttons
        tbtnSpeakers.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    uiStates[speakersState]=1;
                    new BluetoothWrite().execute(0x30, 0);
                }
                else{
                    uiStates[speakersState]=0;
                    new BluetoothWrite().execute(0x31, 0);
                }
            }
        });


        //Buttons
        bQuickSettingEtar.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View v) {
                GetEtarDefaultSettings();
                setUIStates();
                if(btSocket!=null){
                    new LoadSettings().execute(btSocket);
                }
            }
        });

        bQuickSettingUkulele.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View v) {
                GetUkuleleDefaultSettings();
                setUIStates();
                if(btSocket!=null){
                    new LoadSettings().execute(btSocket);
                }
            }
        });

        btnSaveSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WriteSettingsFile("UserSettings.txt");
            }
        });

        btnLoadSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] settings = ReadSettingsFile("UserSettings.txt");
                if(settings!=null) {

                    Log.d("SettRead",String.valueOf(settings.length));
                    int i=0;
                    for(String s: settings){

                        Log.d("Read:",s);
                        uiStates[i]=Integer.parseInt(settings[i]);
                        i++;
                    }
                    setUIStates();
                    if(btSocket!=null) {
                        new LoadSettings().execute(btSocket);
                    }
                }
            }
        });

    }//onCreate end

    @Override
    protected void onPause(){
        super.onPause();
        popupWindow=null;
        //timer.cancel();
        //stopTimer();
        //Write out the current settings to be saved for next
        //start up
        String fName = "eTar_settings.txt";
        WriteSettingsFile(fName);

        String fBTName = "BT_settings.txt";
        WriteBluetoothSettingsFile(fBTName,btDeviceName);

        //terminate any bluetooth connections gracefully
        //disableEnableUI(false);
        BluetoothOff();
    }

    @Override
    protected void onResume() {
        super.onResume();
        //startTimer();
        //Popup window stuff
        Toast.makeText(getApplicationContext(), "Press control labels for help.", Toast.LENGTH_LONG).show();
        layoutInflater = (LayoutInflater)getSystemService(LAYOUT_INFLATER_SERVICE);
        popupView = layoutInflater.inflate(R.layout.popup,null);
        popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        //Grab the Bluetooth settings from the file
        BA = BluetoothAdapter.getDefaultAdapter();
        String temp = ReadBluetoothSettingsFile("BT_settings.txt");
        btDeviceName = temp;
        BluetoothOn();

        //Grab the state of the UI from the settings file
        String[] settings=null;
        settings = ReadSettingsFile("eTar_settings.txt");
        GetDefaultSettings();
        setUIStates();

        toggle1.setChecked(false);
        ArrayList deviceList = new ArrayList<String>();
        int index = 0;
        int defaultSel=0;

        if(pairedDevices!=null) {
            for (BluetoothDevice bt : pairedDevices) {

                deviceList.add(bt.getName());
                if (btDeviceName != "" && btDeviceName != null) {

                    if (btDeviceName.equals(bt.getName())) {
                        defaultSel = index;
                        txtBTConnected.setText(btDeviceName);
                    }
                }
                index++;
            }
            ArrayAdapter deviceListAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceList);
            spinBTPairedList.setAdapter(deviceListAdapter);
            spinBTPairedList.setSelection(defaultSel);
        }

        if(settings!=null) {

            Log.d("SettRead",String.valueOf(settings.length));
            int i=0;
            for(String s: settings){

                Log.d("Read:",s);
                uiStates[i]=Integer.parseInt(settings[i]);
                i++;
            }
            setUIStates();
        }else{
            GetDefaultSettings();
            WriteSettingsFile("BT_settings.txt");
            setUIStates();
        }

        disableEnableUI(false);
    }

    @Override
    protected  void onDestroy(){
        super.onDestroy();

    }


    public void onPopupClicked(View view){
        popupWindow.dismiss();
    }

    public void onLabelClicked(View view) throws InterruptedException{
        TextView popupTitle = (TextView)popupView.findViewById(R.id.txtHelpTitle);
        TextView popupBody = (TextView)popupView.findViewById(R.id.txtHelpText);

        switch(view.getId()){
            ///// Frequent Settings
            case R.id.labelBTList:
                popupTitle.setText(R.string.title_btList);
                popupBody.setText(R.string.body_btList);
                //popupWindow.showAsDropDown(findViewById(view.getId()),50,-30);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.textViewConnStat:
                popupTitle.setText(R.string.title_ConnState);
                popupBody.setText(R.string.body_ConnState);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelInstrumentPresets:
                popupTitle.setText(R.string.title_InstrumentPreset);
                popupBody.setText(R.string.body_InstrumentPreset);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelInstrumentSel:
                popupTitle.setText(R.string.title_InstrumentSel);
                popupBody.setText(R.string.body_InstrumentSel);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelTuningPresets:
                popupTitle.setText(R.string.title_TunePreset);
                popupBody.setText(R.string.body_TunePreset);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelVolume:
                popupTitle.setText(R.string.title_Volume);
                popupBody.setText(R.string.body_Volume);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelSpeakers:
                popupTitle.setText(R.string.title_Speakers);
                popupBody.setText(R.string.body_Speakers);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelVibrato:
                popupTitle.setText(R.string.title_Vibrato);
                popupBody.setText(R.string.body_Vibrato);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelTranspose:
                popupTitle.setText(R.string.title_Transpose);
                popupBody.setText(R.string.body_Transpose);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelSustain:
                popupTitle.setText(R.string.title_Sustain);
                popupBody.setText(R.string.body_Sustain);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelChordMode:
                popupTitle.setText(R.string.title_ChordMode);
                popupBody.setText(R.string.body_ChordMode);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelHammerOn:
                popupTitle.setText(R.string.title_HammerOn);
                popupBody.setText(R.string.body_HammerOn);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelQuarterTones:
                popupTitle.setText(R.string.title_QuarterTones);
                popupBody.setText(R.string.body_QuarterTones);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelPercussion:
                popupTitle.setText(R.string.title_Percussion);
                popupBody.setText(R.string.body_Percussion);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;

            ///// Occasional Settings
            case R.id.labelLeftHand:
                popupTitle.setText(R.string.title_LeftHand);
                popupBody.setText(R.string.body_LeftHand);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelStaccato:
                popupTitle.setText(R.string.title_Staccato);
                popupBody.setText(R.string.body_Staccato);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelPitchSystem:
                popupTitle.setText(R.string.title_PitchSystem);
                popupBody.setText(R.string.body_PitchSystem);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelCustomTuning:
                popupTitle.setText(R.string.title_CustomTuning);
                popupBody.setText(R.string.body_CustomTuning);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelNoteOnRelease:
                popupTitle.setText(R.string.title_NoteOnRelease);
                popupBody.setText(R.string.body_NoteOnRelease);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelConstVelocity:
                popupTitle.setText(R.string.title_ConstantVelocity);
                popupBody.setText(R.string.body_ConstantVelocity);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;

            ///// Technical Settings
            case R.id.labelUSBTarget:
                popupTitle.setText(R.string.title_USBTarget);
                popupBody.setText(R.string.body_USBTarget);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
/*            case R.id.txtBendSensitivity:
                popupTitle.setText(R.string.title_btList);
                popupBody.setText(R.string.body_btList);
                popupWindow.showAsDropDown(findViewById(view.getId()),50,-30);
                break;*/
            case R.id.textTapDebounce:
                popupTitle.setText(R.string.title_HammerOnDelay);
                popupBody.setText(R.string.body_HammerOnDelay);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.textVelocitySens:
                popupTitle.setText(R.string.title_VelocitySensitivity);
                popupBody.setText(R.string.body_VelocitySensitivity);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.textDerivOnThresh:
                popupTitle.setText(R.string.title_DerivOnThresh);
                popupBody.setText(R.string.body_DerivOnThresh);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.textDerivOffThresh:
                popupTitle.setText(R.string.title_DerivOffThresh);
                popupBody.setText(R.string.body_DerivOffThresh);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.textDeflStartThresh:
                popupTitle.setText(R.string.title_DeflOnThresh);
                popupBody.setText(R.string.body_DeflOnThresh);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.textDeflOffThresh:
                popupTitle.setText(R.string.title_DeflOffThresh);
                popupBody.setText(R.string.body_DeflOffThresh);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelPitchCenter:
                popupTitle.setText(R.string.title_PitchCenter);
                popupBody.setText(R.string.body_PitchCenter);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
            case R.id.labelSampleTime:
                popupTitle.setText(R.string.title_SampleTime);
                popupBody.setText(R.string.body_SampleTime);
                popupWindow.showAtLocation(findViewById(R.id.tableLayout1), Gravity.CENTER, 0, 0);
                break;
        }
    }

    //This is the onClick event for the Bluetooth toggle button
    public void onToggleClicked(View view) throws InterruptedException {
        //BluetoothDevice device=null;
        boolean on = ((ToggleButton) view).isChecked();

        //When toggled on try to initialize Bluetooth capabilities
        if (on) {

            //When the Bluetooth is connected hide the list of paired devices
            ArrayList deviceList = new ArrayList<String>();
            deviceList.add("Disconnect to see list..");
            ArrayAdapter deviceListAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceList);
            spinBTPairedList.setAdapter(deviceListAdapter);
            spinBTPairedList.setSelection(0);

            //Turn the bluetooth module on
            BluetoothOn();

            BluetoothDevice btDevice = null;

            if(btDeviceName!="" && btDeviceName!=null) {
                for (BluetoothDevice device : pairedDevices) {
                    if (btDeviceName.equals(device.getName())) {
                        btDevice = device;
                    }
                }
            }

            if(btDevice!=null){
                txtBTConnected.setText(btDeviceName);
                conn = new BluetoothConnect(this);
                conn.execute(btDevice);

            }else {
                Toast.makeText(getApplicationContext(), "No default device.", Toast.LENGTH_LONG).show();

                txtBTConnStat.setText("Disconnected:");
                txtBTConnected.setText(btDeviceName);

                deviceList = new ArrayList<String>();
                int index = 0;
                int defaultSel = 0;
                for (BluetoothDevice bt : pairedDevices) {

                    deviceList.add(bt.getName());
                    if (btDeviceName != "" && btDeviceName != null) {
                        if (btDeviceName.equals(bt.getName())) {
                            defaultSel = index;
                            txtBTConnected.setText(btDeviceName);
                        }
                    }
                    index++;
                }
                deviceListAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceList);
                spinBTPairedList.setAdapter(deviceListAdapter);
                spinBTPairedList.setSelection(defaultSel);

                //btDevice = ReadBluetoothSettingsFile(fName);
                toggle1.setChecked(false);
            }
        }

        //When toggled off, close socket and turn Bluetooth capabilities off
        else {

            if(conn!=null){
                conn.cancel(true);
            }

            //Update
            ArrayList deviceList = new ArrayList<String>();
            int index = 0;
            int defaultSel=0;
            for (BluetoothDevice bt : pairedDevices) {

                deviceList.add(bt.getName());
                if(btDeviceName.equals(bt.getName()))
                {
                    defaultSel=index;
                }
                index++;
            }
            ArrayAdapter deviceListAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceList);
            spinBTPairedList.setAdapter(deviceListAdapter);
            spinBTPairedList.setSelection(defaultSel);

            BluetoothOff();

            disableEnableUI(false);
        }
    }//onToggleClicked


    private void WriteBluetoothSettingsFile(String fName, String deviceName){
        if(deviceName != null) {
            try {
                OutputStreamWriter oSettingStream = new OutputStreamWriter(this.openFileOutput(fName, Context.MODE_PRIVATE));
                oSettingStream.write(deviceName);
                oSettingStream.close();
                Log.d("Wrote-", deviceName);
                String temp = ReadBluetoothSettingsFile(fName);
                if(temp!=null)
                    Log.d("Wrote-", temp);
            } catch (FileNotFoundException e) {
                Log.e("Input Stream - ", "File not Found" + e.toString());
                Log.d("Wrote-", "Failed");
            } catch (IOException e) {
                Log.e("Input Stream - ", "Can't write to file" + e.toString());
                Log.d("Wrote-", "Failed");
            }
        }
    }

    private String ReadBluetoothSettingsFile(String fName){

        String btNameIn="";

        File fBTSettings = new File(this.getFilesDir(),fName);

        if(fBTSettings.exists()) {
            //Open a stream to the file and attempt to read from it

            try {
                InputStream iStream = this.openFileInput(fName);
                if (iStream != null) {
                    InputStreamReader iSettingStream = new InputStreamReader(iStream);
                    BufferedReader bufSettingStream = new BufferedReader(iSettingStream);
                    btNameIn = bufSettingStream.readLine();
                }
                iStream.close();
            } catch (FileNotFoundException e) {
                Log.e("Input Stream - ", "File not Found" + e.toString());
            } catch (IOException e) {
                Log.e("Input Stream - ", "Can't read file" + e.toString());
            }

        }else{
            try {
                fBTSettings.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return(btNameIn);
    }





    /*************************** Asynchronous Tasks **************************/
    /*************************************************************************/



    // Task Name:       BluetoothConnect()
    // Task Arguments:  BluetoothDevice[] params -  An array but only a single
    //                                              bluetooth device is used.
    // Task Methods:    doInBackground()
    private class BluetoothConnect extends AsyncTask<BluetoothDevice, Void, Void> {

        Context uiContext;

        public BluetoothConnect(Context context){
            uiContext = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            txtBTConnStat.setText("Connecting:");
        }

        @Override
        protected Void doInBackground(BluetoothDevice... params) {

            btSocket = null;
            BluetoothDevice device = params[0];

            Sleep(1000);

            //Attempt to connect with the device and if signal flag if successful
            //If none match then don't attempt to connect to it
            if (device != null && BA.isEnabled()) {
                //Get the uuids from the device capture from the for loop
                ParcelUuid[] uuids = device.getUuids();

                try {

                    //Initialize a RFCOM Bluetooth connection
                    btSocket = device.createInsecureRfcommSocketToServiceRecord(uuids[0].getUuid());

                    //Attempt to connect with the device and if signal
                    //flag if successful.printStackTrace();
                    if (btSocket != null) {
                        btSocket.connect();
                        btConnectionFlag = 1;
                    }

                    //If the socket is connects successfully then set the outputStream to it
                    if (btConnectionFlag == 1) {
                        outputStream = new BufferedOutputStream(btSocket.getOutputStream());
                        inputStream = new BufferedInputStream(btSocket.getInputStream());
                        btDeviceName = device.getName();
                        //beginListenForData();
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            conn = null;

            if(btConnectionFlag == 1) {
                new LoadSettings().execute(btSocket);
                txtBTConnStat.post(new Runnable() {
                    @Override
                    public void run() {
                        txtBTConnStat.setText("Connected To:");
                        txtBTConnected.setText(btDeviceName);
                    }
                });
                disableEnableUI(true);
            }
            else{
                Toast.makeText(getApplicationContext(), "Couldn't Connect", Toast.LENGTH_LONG).show();
                txtBTConnStat.setText("Disconnected:");
                txtBTConnected.setText(btDeviceName);
                toggle1.setChecked(false);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ArrayList deviceList = new ArrayList<String>();
                        int index = 0;
                        int defaultSel=0;
                        for (BluetoothDevice bt : pairedDevices) {

                            deviceList.add(bt.getName());
                            if(btDeviceName.equals(bt.getName()))
                            {
                                defaultSel=index;
                            }
                            index++;
                        }
                        ArrayAdapter deviceListAdapter = new ArrayAdapter(uiContext, android.R.layout.simple_list_item_1, deviceList);
                        spinBTPairedList.setAdapter(deviceListAdapter);
                        spinBTPairedList.setSelection(defaultSel);
                    }
                });

            }
        }

        @Override
        protected void onCancelled() {
            super.onCancelled();
            if(conn!=null) {
                //Close the Bluetooth socket if it exists
                if (outputStream != null) {
                    try {
                        outputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                btConnectionFlag = 0;
            }
        }

    }




    private class BTConnectionManager extends AsyncTask<BluetoothSocket,Void, Void>{

        private static final byte NOTE_OFF = (byte) 0x80;
        private static final byte NOTE_ON = (byte) 0x90;
        private static final byte POLY_PRESSURE = (byte)0xA0;
        private static final byte CONTROL_CHANGE = (byte)0xB0;
        private static final byte PROGRAM_CHANGE = (byte)0xC0;
        private static final byte MONO_PRESSURE = (byte)0xD0;
        private static final byte PITCH_BEND = (byte)0xE0;
        private static final byte ACCEL_VIBR = (byte)0xF0;

        private BluetoothSocket btmSocket;
        private InputStream btmInStream;

        public void testing(){

        }

        @Override
        protected Void doInBackground(BluetoothSocket... params) {
            btmSocket = params[0];

            InputStream tmpIn=null;
            OutputStream tmpOut=null;

            try {
                tmpIn = btmSocket.getInputStream();
                tmpOut = btmSocket.getOutputStream();
            }catch (IOException e){
                e.printStackTrace();
            }
            if(tmpIn!=null && tmpOut!=null){
                btmInStream = tmpIn;
            }

           byte readByte;
            byte tmpReadByte;

            try {
                while (true) {

                    //Read Byte in from the bluetooth socket.
                    readByte = (byte) btmInStream.read();
                    tmpReadByte = (byte)(readByte&0xF0);
                }
            }catch(IOException e){
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            byte readByte;
            byte tmpReadByte;

            if (btmInStream != null && btmSocket != null) {
                try {
                    while (true) {

                        //Read Byte in from the bluetooth socket.
                        readByte = (byte) btmInStream.read();
                        tmpReadByte = (byte) (readByte & 0xF0);
                        mText.setText(readByte);
                        System.out.println(readByte);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
            super.onProgressUpdate(values);
        }

        @Override
        protected void onCancelled() {
            super.onCancelled();
            try {
                btmInStream.close();
                btmSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }


    // Task Name:       LoadSettings()
    // Task Arguments:  Void - no parameters are used
    // Task Methods:    doInBackground()
    private class LoadSettings extends AsyncTask<BluetoothSocket,Integer,Void>{
        BluetoothSocket btSocket;

        //Write out all setting values to the eTar. Ensure that there is
        //a delay between writes as multiple wirtes tends to overwhelm the eTar
        protected Void doInBackground(BluetoothSocket...params){

            btSocket = params[0];

            BluetoothWriteInstruction(23,uiStates[volumeState]);
            BluetoothWriteInstruction(13,uiStates[vibratoState]);
            BluetoothWriteInstruction(25,(uiStates[transposeState]-12) );

            BluetoothWriteInstruction(20,uiStates[lefthandState]);
            BluetoothWriteInstruction(1,uiStates[sustainState]);
            BluetoothWriteInstruction(50,uiStates[percusState]);
            BluetoothWriteInstruction(53,uiStates[chordState]);
            BluetoothWriteInstruction(6,uiStates[hammerState]);
            BluetoothWriteInstruction(21,uiStates[qtoneState]);
            BluetoothWriteInstruction(0x41,uiStates[noteOnReleaseState]);

            BluetoothWriteInstruction(22,uiStates[intrumentState]);
            BluetoothWriteInstruction(14,uiStates[tuningState]);
            BluetoothWriteInstruction(52,uiStates[pitchState]);

            BluetoothWriteInstruction(0x42,uiStates[derivReturnThreshState]);
            BluetoothWriteInstruction(0x36,uiStates[derivStartThreshState]);
            BluetoothWriteInstruction(0x37,uiStates[deflStartThreshState]);
            BluetoothWriteInstruction(0x38,uiStates[deflReturnThreshState]);
            BluetoothWriteInstruction(0x43,(uiStates[pitchCenterState]-200));

            BluetoothWriteInstruction(0x46, uiStates[sampleTimeState]);
            BluetoothWriteInstruction(0x45,uiStates[constVelocityState]);
            BluetoothWriteInstruction(0x47, uiStates[noteChannelsState]);
            BluetoothWriteInstruction(9,uiStates[staccatoState]);

            valueLoadFlag = 1;
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            btConnectionManager = new BTConnectionManager();
            btConnectionManager.executeOnExecutor(THREAD_POOL_EXECUTOR, btSocket);
        }
    }

    // Task Name:       BluetoothWrite()
    // Task Arguments:  Integer[] params -  Expects two integers representing
    //                                      Instruction type and value.
    // Task Methods:    doInBackground()
    class BluetoothWrite extends AsyncTask<Integer,Void,Void>{

        @Override
        //Simply write out an instruction pair (type,value) to the eTar
        protected Void doInBackground(Integer... params) {
            BluetoothWriteInstruction(params[0],params[1]);
            return null;
        }
    }





    /***************** Asynchronous Task - Utility Methods *******************/
    /*************************************************************************/

    public void BluetoothWriteInstruction(int instruction, int value){
        Log.d("Enter", "write:" + instruction+","+value);
        if(BA != null && BA.isEnabled() && btConnectionFlag == 1){
            try {
                //byte valueLSB = (byte)((0x00FF&value));
                // byte valueMSB=(byte)((0xFF00&value)>>8);

                btWriteFalg = 1;
                outputStream.write(instruction);
                outputStream.flush();
                Sleep(100);
                outputStream.write(value);
                outputStream.flush();
                Sleep(100);
/*                outputStream.write(valueMSB);
                outputStream.flush();
                Sleep(100);*/

                btWriteFalg = 0;

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void Sleep(int milsec){
        try {
            Thread.sleep(milsec,0);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void UpdateBTPairedList(int connState){
        ArrayList deviceList;
        ArrayAdapter deviceListAdapter;

        if(connState==1) {
            //pairedDevices = BA.getBondedDevices();
            deviceList = new ArrayList<String>();
            int index = 0;
            int defaultSel=0;
            for (BluetoothDevice bt : pairedDevices) {

                deviceList.add(bt.getName());
                if(btDeviceName.equals(bt.getName()))
                {
                    defaultSel=index;
                }
                index++;
            }
            deviceListAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceList);
            spinBTPairedList.setAdapter(deviceListAdapter);
            spinBTPairedList.setSelection(defaultSel);
        }
        else{
            deviceList = new ArrayList<String>();
            deviceList.add("Disconnect to see list..");
            deviceListAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceList);
            spinBTPairedList.setAdapter(deviceListAdapter);
            spinBTPairedList.setSelection(0);
        }
    }

    /**************************************************************************
     * Method Name:     setUIStates()
     * Arguments:       void
     * Returns:         void
     * Description      This method will set the values of each UI object in
     *                  the main activity. Note that this function is using
     *                  globals but should accept a state array argument.
     *************************************************************************/
    private void setUIStates(){

        seekBarVolume.setProgress(uiStates[volumeState]);
        seekBarVibrato.setProgress(uiStates[vibratoState]);
        seekBarTranspose.setProgress(uiStates[transposeState]);
        seekDerivOnThresh.setProgress(uiStates[derivStartThreshState]);
        seekDerivOffThresh.setProgress(uiStates[derivReturnThreshState]);
        seekDeflOnThresh.setProgress(uiStates[deflStartThreshState]);
        seekDeflOffThresh.setProgress(uiStates[deflReturnThreshState]);
        sbVelocitySensitivity.setProgress(uiStates[velocitySensState]);
        sbConstVelocity.setProgress(uiStates[constVelocityState]);
        sbPitchCenter.setProgress(uiStates[pitchCenterState]);
        sbSampleTime.setProgress(uiStates[sampleTimeState]);

        /// The +"" on the end of each of the .setText calls gets rid of a warning
        //  that is the only reason they are there
        textViewVol.setText("Volume: " + seekBarVolume.getProgress()+"");
        txtViewVib.setText("Vibrato: " + seekBarVibrato.getProgress()+"");
        textViewTrans.setText("Transpose: " + (seekBarTranspose.getProgress() - 12)+"");
        txtDeflOnThresh.setText("Defl. On Threshold:"+String.valueOf(uiStates[deflStartThreshState])+"");
        txtDeflOffThresh.setText("Defl. Off Threshold:"+String.valueOf(uiStates[deflReturnThreshState])+"");
        txtDerivOffThresh.setText("Deriv. Off Threshold:"+String.valueOf(uiStates[derivReturnThreshState])+"");
        txtDerivOnThresh.setText("Deriv. On Threshold:"+String.valueOf(uiStates[derivStartThreshState])+"");
        txtVelocitySensitivity.setText("Velocity Sensitivity:"+String.valueOf(uiStates[velocitySensState])+"");
        txtConstVelocity.setText("Constant Velocity:"+String.valueOf(uiStates[constVelocityState])+"");
        txtPitchCenter.setText("Pitch Center:"+String.valueOf(uiStates[pitchCenterState]-200)+"");
        txtSampleTime.setText("Sample Time:"+String.valueOf(uiStates[sampleTimeState])+"ms");

        seekTapDebounce.setProgress(uiStates[tapDebounceState]);
        txtTapDebounce.setText("Hammer On Delay:" + uiStates[tapDebounceState]+"");
        if(uiStates[hammerState]==1) {
            seekTapDebounce.setEnabled(true);
        }else{
            seekTapDebounce.setEnabled(false);
        }

        spinnerPitch.post(new Runnable() {
            @Override
            public void run() {
                spinnerPitch.setSelection(uiStates[pitchState]);
            }
        });
        spinnerInst.post(new Runnable() {
            @Override
            public void run() {
                spinnerInst.setSelection(uiStates[intrumentState]);
            }
        });
        spinnerTuning.post(new Runnable() {
            @Override
            public void run() {
                spinnerTuning.setSelection(uiStates[tuningState]);
            }
        });
        spinStr1Note.setSelection(uiStates[str1TuneState]);
        spinStr2Note.setSelection(uiStates[str2TuneState]);
        spinStr3Note.setSelection(uiStates[str3TuneState]);
        spinStr4Note.setSelection(uiStates[str4TuneState]);

        spinStr1Octave.setSelection(uiStates[str1OctaveState]);
        spinStr2Octave.setSelection(uiStates[str2OctaveState]);
        spinStr3Octave.setSelection(uiStates[str3OctaveState]);
        spinStr4Octave.setSelection(uiStates[str4OctaveState]);

        Sleep(100);

        if(uiStates[hammerState]==1){swiHammer.setChecked(true);}
        else{swiHammer.setChecked(false);}

        if(uiStates[sustainState]==1){swiSustain.setChecked(true);}
        else{swiSustain.setChecked(false);}

        if(uiStates[percusState]==1){swiPercussion.setChecked(true);}
        else{swiPercussion.setChecked(false);}

        if(uiStates[chordState]==1){swiChord.setChecked(true);}
        else{swiChord.setChecked(false);}

        if(uiStates[qtoneState]==1){swiQTones.setChecked(true);}
        else{swiQTones.setChecked(false);}

        if(uiStates[lefthandState]==1){swiLeft.setChecked(true);}
        else{swiLeft.setChecked(false);}

        if(uiStates[noteOnReleaseState]==1){swiNoteOnRelease.setChecked(true);}
        else{swiNoteOnRelease.setChecked(false);}

        if(uiStates[customTuningState]==1){swiCustomTuning.setChecked(true);}
        else{swiCustomTuning.setChecked(false);}

        if(uiStates[speakersState]==1){tbtnSpeakers.setChecked(true);}
        else{tbtnSpeakers.setChecked(false);}
    }





    /**************************************************************************
     * Method Name:     writeSettingsFile()
     * Arguments:       String fName - name of the file to write to
     * Returns:         void
     * Description      This method takes the name of the file, opens it, and
     *                  writes in the values of the state array delimiting with
     *                  commas. Note the state array should be an argument.
     *************************************************************************/
    private void WriteSettingsFile(String fName){
        String oString = "";
        int index=0;
        try{
            OutputStreamWriter oSettingStream = new OutputStreamWriter(this.openFileOutput(fName,Context.MODE_PRIVATE));
            StringBuilder sb = new StringBuilder();

            for(int i=0;i<uiStates.length;i++){
                sb.append(String.valueOf(uiStates[index]));
                index=index+1;
                if(index!=uiStates.length)
                    sb.append(",");
            }
            oString = sb.toString();
            Log.d("WroteSet",oString);
            //Toast.makeText(getApplicationContext(), "Wrote:"+oString, Toast.LENGTH_LONG).show();
            oSettingStream.write(oString);
            oSettingStream.close();
        }catch (FileNotFoundException e) {
            Log.e("Input Stream - ","File not Found"+e.toString());
        }catch (IOException e){
            Log.e("Input Stream - ","Can't write to file"+e.toString());
        }
    }


    /**************************************************************************
     * Method Name:     readSettingsFile()
     * Arguments:       String fName - name of the file to write to
     * Returns:         void
     * Description      This method takes the name of the file and attempts to
     *                  open and read from it to get the settings. The read in
     *                  line should be comma delimited and a split string
     *                  returned as an array of settings.
     *************************************************************************/
    private String[] ReadSettingsFile(String fName){

        File fUISettings = new File(this.getFilesDir(),fName);
        String settingsIn="";
        String[] splitSettings=null;
        //uiStates = new int[13];

        //Only try to read and parse the file if it exists otherwise create a new file
        //with the given argument string name.
        if(fUISettings.exists()) {
            //Open a stream to the file and attempt to read from it
            try {
                InputStream iStream = this.openFileInput(fName);
                if (iStream != null) {
                    InputStreamReader iSettingStream = new InputStreamReader(iStream);
                    BufferedReader bufSettingStream = new BufferedReader(iSettingStream);
                    //settingsIn = "";
                    settingsIn = bufSettingStream.readLine();

                    //Toast.makeText(getApplicationContext(), "Read:"+settingsIn, Toast.LENGTH_LONG).show();
                }
                iStream.close();
            } catch (FileNotFoundException e) {
                Log.e("Input Stream - ", "File not Found" + e.toString());
            } catch (IOException e) {
                Log.e("Input Stream - ", "Can't read file" + e.toString());
            }

            if(settingsIn == null){
                splitSettings=null;
                //Toast.makeText(getApplicationContext(), "", Toast.LENGTH_LONG).show();
            }else{
                splitSettings = settingsIn.split(",");
            }

        }else{
            //Create the settings file
            try {
                fUISettings.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }

            //ensure the return type is an error value
            splitSettings = null;
        }
        return(splitSettings);
    }

    /**************************************************************************
     * Method Name:     getDefaultSettings()
     * Arguments:       void
     * Returns:         void
     * Description      This method simply sets the state array to predefined
     *                  values.
     *************************************************************************/
    private void GetDefaultSettings(){
        //uiStates = new int[13];
        uiStates[volumeState]=50;
        uiStates[vibratoState]=0;
        uiStates[transposeState]=12;
        uiStates[velocitySensState]=2;

        uiStates[sustainState]=1;
        uiStates[percusState]=0;
        uiStates[chordState]=0;
        uiStates[hammerState]=0;
        uiStates[qtoneState]=0;
        uiStates[lefthandState]=0;
        uiStates[noteOnReleaseState]=0;

        uiStates[intrumentState]=0;
        uiStates[pitchState]=0;
        uiStates[tuningState]=0;

        uiStates[deflStartThreshState]=30;
        uiStates[deflReturnThreshState]=23;
        uiStates[derivStartThreshState]=11;
        uiStates[derivReturnThreshState]=9;
        uiStates[tapDebounceState]=5;
        uiStates[pitchCenterState]=200;

        uiStates[sampleTimeState]=10;
        uiStates[constVelocityState]=127;
        uiStates[speakersState]=1;
        uiStates[noteChannelsState]=0;
    }


    private void GetEtarDefaultSettings(){
        //uiStates = new int[13];
        uiStates[volumeState]=50;
        uiStates[vibratoState]=0;
        uiStates[transposeState]=12;
        uiStates[velocitySensState]=2;

        uiStates[sustainState]=1;
        uiStates[percusState]=0;
        uiStates[chordState]=0;
        uiStates[hammerState]=0;
        uiStates[qtoneState]=1;
        uiStates[lefthandState]=0;
        uiStates[noteOnReleaseState]=0;

        uiStates[intrumentState]=104;//sitar
        uiStates[pitchState]=0;
        uiStates[tuningState]=0;

        uiStates[deflStartThreshState]=30;
        uiStates[deflReturnThreshState]=23;
        uiStates[derivStartThreshState]=11;
        uiStates[derivReturnThreshState]=9;
        uiStates[tapDebounceState]=3;
        uiStates[pitchCenterState]=200;

        uiStates[sampleTimeState]=10;
        uiStates[constVelocityState]=127;
        uiStates[speakersState]=1;
        uiStates[noteChannelsState]=0;

    }


    private void GetUkuleleDefaultSettings(){
        //uiStates = new int[13];
        uiStates[volumeState]=50;
        uiStates[vibratoState]=0;
        uiStates[transposeState]=12;
        uiStates[velocitySensState]=2;

        uiStates[sustainState]=1;
        uiStates[percusState]=0;
        uiStates[chordState]=0;
        uiStates[hammerState]=0;
        uiStates[qtoneState]=0;
        uiStates[lefthandState]=0;
        uiStates[noteOnReleaseState]=1;

        uiStates[intrumentState]=24;//nylon guitar
        uiStates[pitchState]=0;
        uiStates[tuningState]=16;

        uiStates[deflStartThreshState]=30;
        uiStates[deflReturnThreshState]=23;
        uiStates[derivStartThreshState]=11;
        uiStates[derivReturnThreshState]=9;
        uiStates[tapDebounceState]=3;
        uiStates[pitchCenterState]=200;

        uiStates[sampleTimeState]=10;
        uiStates[constVelocityState]=127;
        uiStates[speakersState]=1;
        uiStates[noteChannelsState]=0;
    }

    /**************************************************************************
     * Method Name:     BluetoothOn()
     * Arguments:       void
     * Returns:         void
     * Description      This method simply sets the state array to predefined
     *                  values.
     *************************************************************************/
    private void BluetoothOn(){
        BluetoothDevice btDevice=null;

        if (BA != null) {
            if (!BA.isEnabled()) {
                Intent turnOn = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(turnOn, 0);
            } else {
                //Attempt a connection with the last known bluetooth device
                btEnabledFlag = 1;
                pairedDevices = BA.getBondedDevices();
            }
        } else {
            Toast.makeText(getApplicationContext(), "Bluetooth Not Supported", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode,int resultCode, Intent data){
        BluetoothDevice device=null;
        if(requestCode==0){
            if(resultCode == RESULT_OK) {
                Log.d("Bluetooth Intent-","Connecting");
                pairedDevices = BA.getBondedDevices();
            }
            else {
                toggle1.setChecked(false);
            }
        }
    }

    private BluetoothDevice GetBTDeviceFromName(String btName){
        BluetoothDevice btDevice=null;
        //BluetoothDevice device=null;

        Log.d("Paired","Enter"+String.valueOf(btName.isEmpty())+btName);
        if(!btName.isEmpty()) {
            //pairedDevices = BA.getBondedDevices();
            for (BluetoothDevice device : pairedDevices) {
                Log.d("Paired",device.getName());
                if (device.getName().equals(btName)) {
                    btDevice = device;
                    break;
                }
            }
        }

        return btDevice;
    }

    /**************************************************************************
     * Method Name:     BluetoothOff()
     * Arguments:       void
     * Returns:         void
     * Description      This method simply sets the state array to predefined
     *                  values.
     *************************************************************************/
    private void BluetoothOff(){
        //Close the Bluetooth socket if it exists
        if (outputStream != null) {
            try {
                //socket.close();//this needs to be looked at as this socket isn't being used
                outputStream.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        btConnectionFlag = 0;
        txtBTConnStat.setText("Disconnected:");
        txtBTConnected.setText("");
    }


    private void stopTimer(){
        if(timer!=null){
            timer.cancel();
            timer.purge();
        }
    }

    private void startTimer(){
        timer = new Timer();
        tTask = new TimerTask() {
            @Override
            public void run() {
                hTimerHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (btConnectionFlag == 1 && btWriteFalg == 0) {
                            new BluetoothWrite().execute(23, uiStates[volumeState]);
                        }
                    }
                });
            }
        };
        timer.schedule(tTask,1,1000);
    }

    private void disableEnableUI(boolean state){
/*        TableLayout tl = (TableLayout)findViewById(R.id.tableLayout1);

        if((view instanceof TableRow) || (view instanceof LinearLayout)){

            disableEnableUI(view,state);
        }else{
            if(view instanceof TableRow){

            }else if(view instanceof LinearLayout){

            }
        }

        for(int i=3; i<tl.getChildCount(); i++){
            View view = tl.getChildAt(i);
            if( (view instanceof TableRow) || (view instanceof LinearLayout) ){
                disableEnableUI(state);
            }else{
                TableRow tRow = (TableRow)view;
                for(int j=0;j<tRow.getChildCount(); j++){
                    View rowView = tRow.getChildAt(j);
                    rowView.setEnabled(state);
                }
            }
        }*/
        seekBarVolume.setEnabled(state);
        seekBarVibrato.setEnabled(state);
        seekBarTranspose.setEnabled(state);
        sbSampleTime.setEnabled(state);
        //seekPBSensitivity.setEnabled(state);
        //seekTapDebounce.setEnabled(state);
        seekDerivOffThresh.setEnabled(state);
        seekDerivOnThresh.setEnabled(state);
        seekDeflOffThresh.setEnabled(state);
        seekDeflOnThresh.setEnabled(state);
        sbPitchCenter.setEnabled(state);
        sbConstVelocity.setEnabled(state);
        spinUSBConnectionType.setEnabled(state);

        if(state) {
            //only if Custom tuning is selected upload the individual tunings
            if (uiStates[customTuningState] == 1) {
                spinStr1Note.setEnabled(state);
                spinStr2Note.setEnabled(state);
                spinStr3Note.setEnabled(state);
                spinStr4Note.setEnabled(state);
                spinStr1Octave.setEnabled(state);
                spinStr2Octave.setEnabled(state);
                spinStr3Octave.setEnabled(state);
                spinStr4Octave.setEnabled(state);
            } else if (uiStates[customTuningState] == 0) {
                spinnerTuning.setEnabled(state);
            }

            //Only if the hammer on is selected send the Hammer on delay
            if(uiStates[hammerState]==1){
                seekTapDebounce.setEnabled(state);
            }

            if(uiStates[constVelocityState]==0){
                sbVelocitySensitivity.setEnabled(state);
            }
        }else{
            spinStr1Note.setEnabled(state);
            spinStr2Note.setEnabled(state);
            spinStr3Note.setEnabled(state);
            spinStr4Note.setEnabled(state);
            spinStr1Octave.setEnabled(state);
            spinStr2Octave.setEnabled(state);
            spinStr3Octave.setEnabled(state);
            spinStr4Octave.setEnabled(state);
            spinnerTuning.setEnabled(state);
            sbVelocitySensitivity.setEnabled(state);
        }

        spinnerInst.setEnabled(state);
        spinnerPitch.setEnabled(state);
        swiLeft.setEnabled(state);
        swiSustain.setEnabled(state);
        swiPercussion.setEnabled(state);
        swiChord.setEnabled(state);
        swiHammer.setEnabled(state);
        swiQTones.setEnabled(state);
        swiNoteOnRelease.setEnabled(state);
        swiStaccato.setEnabled(state);
        swiCustomTuning.setEnabled(state);
        tbtnSpeakers.setEnabled(state);
        bQuickSettingEtar.setEnabled(state);
        bQuickSettingUkulele.setEnabled(state);
        btnLoadSettings.setEnabled(state);
        btnSaveSettings.setEnabled(state);

    }


    Thread workerThread;
    byte[] readBuffer;
    int readBufferPosition;
    int counter;
    volatile boolean stopWorker;
    TextView mText;

    void beginListenForData()
    {
        final Handler handler = new Handler();
        final byte delimiter = 10; //This is the ASCII code for a newline character

        stopWorker = false;
        readBufferPosition = 0;
        readBuffer = new byte[1024];
        workerThread = new Thread(new Runnable()
        {
            public void run()
            {
                while(!Thread.currentThread().isInterrupted() && !stopWorker)
                {
                    try
                    {
                        int bytesAvailable = inputStream.available();
                        if(bytesAvailable > 0)
                        {
                            byte[] packetBytes = new byte[bytesAvailable];
                            inputStream.read(packetBytes);
                            for(int i=0;i<bytesAvailable;i++)
                            {
                                byte b = packetBytes[i];
                                if(b == delimiter)
                                {
                                    byte[] encodedBytes = new byte[readBufferPosition];
                                    System.arraycopy(readBuffer, 0, encodedBytes, 0, encodedBytes.length);
                                    final String data = new String(encodedBytes, "UTF-16LE");
                                    readBufferPosition = 0;

                                    handler.post(new Runnable()
                                    {
                                        public void run()
                                        {
                                            mText.setText(data);
                                        }
                                    });
                                }
                                else
                                {
                                    readBuffer[readBufferPosition++] = b;
                                }
                            }
                        }
                    }
                    catch (IOException ex)
                    {
                        stopWorker = true;
                    }
                }
            }
        });

        workerThread.start();
    }




}//MainActivity

