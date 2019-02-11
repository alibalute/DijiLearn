package com.balute.etarlearn;

import android.Manifest;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.content.pm.PackageManager;




import android.app.Dialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Typeface;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.support.annotation.RequiresApi;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.widget.DrawerLayout;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.billthefarmer.mididriver.MidiDriver;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

import be.tarsos.dsp.AudioDispatcher;
import be.tarsos.dsp.AudioEvent;
import be.tarsos.dsp.AudioProcessor;
import be.tarsos.dsp.io.android.AudioDispatcherFactory;
import be.tarsos.dsp.pitch.PitchDetectionHandler;
import be.tarsos.dsp.pitch.PitchDetectionResult;
import be.tarsos.dsp.pitch.PitchProcessor;



public class PLayActivity extends FragmentActivity implements MidiDriver.OnMidiStartListener, NoteCallBack, MessageCallBack{

    protected MidiDriver midi;

    private String TAG = "Play Activity";

    private static final String LOG_TAG = "AudioRecordTest";
    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;

    // Intent request codes
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int REQUEST_CONNECT_DEVICE_INSECURE = 2;
    private static final int REQUEST_ENABLE_BT = 3;

    BlutoothMidiFragment btMidiFragment;

    int count = 1;
    final int beats = NoteManager.beats;

    String mode;

    private PlayPanel playPanel;
    private GamePanel gamePanel;
    private EditPanel editPanel;
    private PitchPanel pitchPanel;

    private boolean metronomeOn = false;

    private long countDownInterval;
    private long countDownDuration = Long.MAX_VALUE;

    private CountDownTimer metronomeTimer;

    private SeekBar tempoChanger;
    private TextView tempoValue;
    private Button save;
    private Button modeSelect;
    private Button backButton;
    private Button connectButton;

    private ImageButton play;
    private ImageButton pause;
    private ImageButton rew;
    private Switch metronomeSwitch;
    private DrawerLayout drawerLayout;
    private ListView leftDrawer;
    private TextView pitchText;
    private TextView noteText;
    private TextView pitch;
    private TextView note;

    private Cursor cursor;

    private String[] fromAUp = {"A","A#","B","C","C#","D","D#","E","F","F#","G","G#"};
    private boolean notePlayed = false;
    private HashMap<String, Integer> notesNum = new HashMap<>() ;

    public static float tempo;
    private static boolean modeSelection = true;
    private boolean playMode = false;
    private boolean gameMode = false;
    private boolean pitchMode = false;
    private boolean editMode = false;
    private boolean playing = false;

    private InputStream is;
    private AudioDispatcher dispatcher;

    private Spinner spinLessons;
    private TextView lessonsText;

    private RadioGroup radioGroup;

    private static String modeName;


    public static Typeface type;

    private static int progress;

    public static int getProgress() {
        return progress;
    }
    public static boolean getModeSelection() {return modeSelection;}

    private String songName;

    private int sh ;
    private int sw ;
    private int lineGap ;
    private int barGap;
    private int noteGap ;
    private int baseY;

    // Requesting permission to RECORD_AUDIO
    private boolean permissionToRecordAccepted = false;
    private String [] permissions = {Manifest.permission.RECORD_AUDIO};

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_RECORD_AUDIO_PERMISSION:
                permissionToRecordAccepted = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                break;
        }
        if (!permissionToRecordAccepted) finish();
    }

    /** called in BluetoothMidiFragment when a NOTE_ON is read
     *
     * @param n -> NOTE NUMBER
     * @param startT -> START TIME
     */

    @Override
    public void onNOTE_ONRead(int n, int vel, int stringNum, int direction, long startT ) {
        gamePanel.checkNotesOn(n, vel, stringNum, direction, startT);
    }

    /**
     * called in BluetoothMidiFragment when a NOTE_OFF is read
     */
    @Override
    public void onNOTE_OFFRead(int eT, int noteNum) {
        gamePanel.checkNoteOff(eT, noteNum);
    }



    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN );
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        Constants.SCREEN_WIDTH = dm.widthPixels;
        Constants.SCREEN_HEIGHT = dm.heightPixels;

        sh = Constants.SCREEN_HEIGHT;
        sw = Constants.SCREEN_WIDTH;
        lineGap = (sh / 4) / 4;
        barGap = sw/2;
        noteGap = 4;
        baseY = (sh/2) + 2*lineGap;


        midi = new MidiDriver();
            ActivityCompat.requestPermissions(this, permissions, REQUEST_RECORD_AUDIO_PERMISSION);



            //File file = new File("/Users/mehty/Downloads/EtarLearn2/app/src/main/res/raw/file.txt");
       // String fileName = "file23.txt";

        //FileOutputStream fos;
       // FileInputStream fis;

        try {

            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            type = Typeface.createFromAsset(getAssets(), "fonts/Musica Regular.ttf");


            //fos = openFileOutput(fileName, Context.MODE_APPEND);
             //if file doesnt exists, then create it
            //if (!file.exists()) {
            //    file.createNewFile();
           // }
            //fos = new FileOutputStream(file, true);

            Intent intent = getIntent();
            if (intent.getCategories() != null) {
                if (intent.getCategories().contains("play mode")) {
                    String e = intent.getExtras().getString("play mode");
                    is = getAssets().open(e + ".xml");
                    playPanel = new PlayPanel(this, is, midi);
                    setContentView(playPanel);
                    playMode = true;
                } else if (intent.getCategories().contains("game mode")) {
                    String e = intent.getExtras().getString("game mode");
                    is = getAssets().open(e + ".xml");
                    gamePanel = new GamePanel(this, is, midi);
                    setContentView(gamePanel);
                    gameMode = true;
                } else if (intent.getCategories().contains("edit mode")) {
                    String e = intent.getExtras().getString("edit mode");
                    is = getAssets().open(e + ".xml");
                    editPanel = new EditPanel(this, is, midi);
                    setContentView(editPanel);
                    editMode = true;
                } else if (intent.getCategories().contains("pitch mode")) {
                    String e = intent.getExtras().getString("pitch mode");
                    is = getAssets().open(e + ".xml");
                    pitchPanel = new PitchPanel(this, is, midi);
                    setContentView(pitchPanel);
                    pitchMode = true;
                }
            } else {
                String xml = intent.getExtras().getString("xml");
                if (xml != null) {
                    is = getAssets().open(xml);
                    songName = xml.replace(".xml", "");
                } else {
                    Toast.makeText(this, "could not find the xml file", Toast.LENGTH_LONG).show();
                }

                mode = intent.getExtras().getString("mode");
                if (mode != null) {
                    switch (mode) {

                        case "play mode":



                            playPanel = new PlayPanel(this, is, midi);
                            setContentView(playPanel);
                            playMode = true;
                            break;
                        case "edit mode":

                            editPanel = new EditPanel(this, is, midi);
                            setContentView(editPanel);
                            editMode = true;
                            break;
                        case "game mode":

                            gamePanel = new GamePanel(this, is, midi);
                            setContentView(gamePanel);
                            gameMode = true;
                            break;
                        case "pitch mode":

                           pitchPanel = new PitchPanel(this, is, midi);
                          setContentView(pitchPanel);
                           pitchMode = true;
                            break;
                    }
                } else {
                    Toast.makeText(this, "not the right mode...", Toast.LENGTH_LONG).show();
                }
            }


            //XMLWriter(NoteManager.getNotes(), fos);

           // System.out.println(fos);
           ViewGroup.LayoutParams lp =
                   new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            View secondLayerView = LayoutInflater.from(this).inflate(R.layout.activity_play, null, false);
         addContentView(secondLayerView, lp);

            //drawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
           // drawerLayout.bringToFront();
           // drawerLayout.requestDisallowInterceptTouchEvent(false);

          //  leftDrawer = (ListView) findViewById(R.id.left_drawer);
          //  leftDrawer.setAdapter(new ArrayAdapter<String>(this,
           //         R.layout.message, getResources().getStringArray(R.array.song_names)));


            // BlutoothMidiFragment is created here, which creates the connect button and starts listenint to bluetooth packets
            if (savedInstanceState == null && gameMode) {
                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                btMidiFragment = new BlutoothMidiFragment(); //connect button is created in this class
                transaction.add(R.id.btMidiFragment, btMidiFragment);
                transaction.commit();
            }

        } catch(IOException e) {e.printStackTrace();}





        //load list of lessons in the spinner
        spinLessons = (Spinner) findViewById(R.id.spinLessons);
        ArrayAdapter<CharSequence> lessonsAdapter = ArrayAdapter.createFromResource(this,
                R.array.song_names, android.R.layout.simple_spinner_item);
        // Drop down layout style - list view with radio button
        lessonsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // attaching data adapter to spinner
        spinLessons.setAdapter(lessonsAdapter);

        //set the default value for the lessons spinner
        spinLessons.setSelection(0); //this.xml

        spinLessons.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String songName = parent.getItemAtPosition(position).toString();
                try {
                    //
                    is.close();

                    is = getAssets().open(songName + ".xml");


                    if(playPanel != null) {
                        playPanel.populateAndReset(is);
                        //playPanel.noteManager.draw(playPanel.thread.canvas);
                    }
                    if(pitchPanel != null) {
                        pitchPanel.populateAndReset(is);
                       // pitchPanel.noteManager.draw(pitchPanel.thread.canvas);
                       // pitchPanel.update();
                    }
                    if(gamePanel != null) {
                        gamePanel.populateAndReset(is);
                        //gamePanel.noteManager.draw(gamePanel.thread.canvas);
                    }
                    if(editPanel != null) {
                        editPanel.populateAndReset(is);
                       // editPanel.noteManager.draw(editPanel.thread.canvas);
                    }
                    tempo = NoteManager.getTempo(); //for the first time, get tempo from the notemanager, i.e. from the xml file
                    tempoChanger = (SeekBar) findViewById(R.id.tempoChanger);
                    tempoChanger.setProgress((int) tempo);



                }catch(IOException e) {e.printStackTrace();}



            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
/*
        radioGroup = (RadioGroup)findViewById(R.id.modeRadiogroup );
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener()
        {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {

                RadioButton rb=(RadioButton)findViewById(checkedId);
                Toast.makeText(getApplicationContext(), rb.getText(), Toast.LENGTH_SHORT).show();
                Log.d(TAG, "index: " + rb.getText().toString());



                switch( rb.getText().toString()) {
                    case "Acoustic" :
                        Log.d(TAG, "index: " + "acoustic");
                        modeName = "pitch mode";
                        //pitchPanel = new PitchPanel(getParent(), is, midi);
                        // setContentView(pitchPanel);
                        // System.out.println("acoustic mode");

                        break;
                    case "MIDI" :
                        Log.d(TAG, "index: " + "midi");
                        modeName = "play mode";

                        // playPanel = new PlayPanel(getParent(), is, midi);
                        //setContentView(playPanel);
                       // playMode = true;
                        // System.out.println("MIDI mode");

                        break;
                    case "Tap":
                        Log.d(TAG, "index: " + "tap");
                        modeName = "game mode";

                        // gamePanel = new GamePanel(getParent(), is, midi);
                        //  setContentView(gamePanel);
                        // gameMode = true;
                        // System.out.println("Tap mode");

                        break;
                    case "Edit" :
                        Log.d(TAG, "index: " + "edit");
                        modeName = "edit mode";

                        //  editPanel = new EditPanel(getParent(), is, midi);
                        // setContentView(editPanel);
                        // System.out.println("Edit mode");


                        break;
                }


                // Add logic here

            }
        });
*/
       //only in pitch Mode, process the audio and find the pitch
        if(pitchMode) {
            int sampleRate = getValidSampleRates();
            int bufferSize = 7168;
            int bufferOverLap = 0;

            dispatcher =
                    AudioDispatcherFactory.fromDefaultMicrophone(sampleRate, bufferSize, bufferOverLap);

            PitchDetectionHandler pdh = new PitchDetectionHandler() {
                @Override
                public void handlePitch(PitchDetectionResult res, AudioEvent e) {
                    final float pitchInHz = res.getPitch();
                    final boolean isPitched = res.isPitched();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (isPitched) {
                                long startTime = System.currentTimeMillis();
                                if(pitchPanel != null)
                                    processPitch(pitchInHz, startTime);
                            }
                        }
                    });
                }
            };

            AudioProcessor pitchProcessor =
                    new PitchProcessor(PitchProcessor.PitchEstimationAlgorithm.FFT_YIN, 44100, bufferSize, pdh);
            dispatcher.addAudioProcessor(pitchProcessor);

            Thread audioThread = new Thread(dispatcher, "Audio Thread");
            audioThread.start();



        }

        pitchText = (TextView) findViewById(R.id.pitchText);
        noteText = (TextView) findViewById(R.id.noteText);
        pitch = (TextView) findViewById(R.id.pitch);
        note = (TextView) findViewById(R.id.note);

        //only in singing mode (pitchmode) the following views on the bottome of the screen are visible
        if(!pitchMode)
        {
            pitchText.setVisibility(View.INVISIBLE);
            noteText.setVisibility(View.INVISIBLE);
            pitch.setVisibility(View.INVISIBLE);
            note.setVisibility(View.INVISIBLE);

        }


        play = (ImageButton) findViewById(R.id.playButton);
        pause = (ImageButton) findViewById(R.id.pauseButton);
        rew = (ImageButton) findViewById(R.id.rewButton);


        if (editMode) {
            play.setVisibility(View.INVISIBLE);
            pause.setVisibility(View.INVISIBLE);
            rew.setVisibility(View.INVISIBLE);

        }




        play.setOnClickListener(new ImageButton.OnClickListener() {

            @Override
            public void onClick(View view) {

                if(playPanel != null) {
                    playPanel.startPlaying();
                }
                if(pitchPanel != null) {
                    pitchPanel.startPlaying();
                }
                if(gamePanel != null) {
                    gamePanel.startPlaying();

                }
                if(editPanel != null) {
                    editPanel.startPlaying();
                }


            }
        });

        pause.setOnClickListener(new ImageButton.OnClickListener() {

            @Override
            public void onClick(View view) {


                if(playPanel != null) {
                    playPanel.pausePlaying();
                }
                if(pitchPanel != null) {
                    pitchPanel.pausePlaying();
                }
                if(gamePanel != null) {
                    gamePanel.pausePlaying();

                }
                if(editPanel != null) {
                    editPanel.pausePlaying();
                }


            }

        });

        //rewind button
        rew.setOnClickListener(new ImageButton.OnClickListener() {

            @Override
            public void onClick(View view) {



                if(playPanel != null) {
                    playPanel.reset();
                }
                if(pitchPanel != null) {
                    pitchPanel.reset();
                }
                if(gamePanel != null) {
                    gamePanel.reset();

                }
                if(editPanel != null) {
                    editPanel.reset();
                }



            }
        });

        //this button bring the mode selection page
        backButton = (Button)findViewById(R.id.backButton);
        backButton.setOnClickListener(new Button.OnClickListener(){

            @Override
            public void onClick(View view) {
                playMode = false;
                gameMode = false;
                pitchMode = false;
                editMode = false;

                Intent intent = new Intent(PLayActivity.this, ModeSelection.class);
                intent.putExtra("song", songName);
                startActivity(intent);
                finish(); //this is necessary, not to get back here after pressing exit button of the mode selection activity. also disconnects the BT device when exiting game mode

            }
        });





        //connect button to connect to bluetooth device
        connectButton = (Button)findViewById(R.id.connectButton);
        connectButton.setOnClickListener(new Button.OnClickListener(){

            @Override
            public void onClick(View view) {

                Intent serverIntent = new Intent(PLayActivity.this, DeviceListActivity.class);
                btMidiFragment.startActivityForResult(serverIntent, REQUEST_CONNECT_DEVICE_INSECURE);
            }
        });

        switch(mode)
        {
            case "play mode":
                connectButton.setEnabled(false);
                connectButton.setVisibility(View.INVISIBLE);
                break;
            case "game mode":
                connectButton.setEnabled(true);
                connectButton.setVisibility(View.VISIBLE);

                break;
            case "edit mode":
                connectButton.setEnabled(false);
                connectButton.setVisibility(View.INVISIBLE);

                break;
            case "pitch mode":
                connectButton.setEnabled(false);
                connectButton.setVisibility(View.INVISIBLE);

                break;
        }



        metronomeSwitch = (Switch) findViewById(R.id.metronome);
        metronomeSwitch.setChecked(false);

        metronomeSwitch.setOnCheckedChangeListener(new Switch.OnCheckedChangeListener() {

            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {



                if(playPanel != null) {
                    playPanel.turnOnMetronome(isChecked);
                }
                if(pitchPanel != null) {
                    pitchPanel.turnOnMetronome(isChecked);
                }
                if(gamePanel != null) {
                    gamePanel.turnOnMetronome(isChecked);

                }
                if(editPanel != null) {
                    editPanel.turnOnMetronome(isChecked);
                }



                /* metronomeOn = isChecked;
                if (isChecked) {
                    count = 1;
                    metronomeTimer = new CountDownTimer(countDownDuration, countDownInterval) {
                        public void onTick(long millisUntilFinished) {
                            if (count%beats == 1) sendMidi(0x99,77,64);
                            else sendMidi(0x99,76,64);
                            count++;
                        }

                        public void onFinish() {

                        }
                    };
                    metronomeTimer.start();
                } else if (metronomeTimer != null) {
                    metronomeTimer.cancel();

                } */
            }
        });

        //initially get the tempo from NoteManager
        tempo = NoteManager.getTempo();
        tempoChanger = (SeekBar) findViewById(R.id.tempoChanger);
        tempoChanger.setProgress((int)tempo);

        tempoValue = (TextView)  findViewById(R.id.tempoValue);
        tempoValue.setText(String.valueOf(tempo));

        tempoChanger.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int p, boolean b) {
                tempo = (float) p;




                if(playPanel != null) {
                    playPanel.setMetronomeTempo((int)tempo);

                }
                if(pitchPanel != null) {
                    pitchPanel.setMetronomeTempo((int)tempo);

                }
                if(gamePanel != null) {
                    gamePanel.setMetronomeTempo((int)tempo);

                }
                if(editPanel != null) {
                    editPanel.setMetronomeTempo((int)tempo);

                }


                tempoValue.setText(String.valueOf(tempo));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    /**
     * gets the maximum valid sample rate supported by the device
     * @return sample rate
     */
    public int getValidSampleRates() {
        int maxRate = 0;
        for (int rate : new int[] {8000, 11025, 16000, 22050, 44100}) {  // add the rates you wish to check against
            int bufferSize = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_DEFAULT, AudioFormat.ENCODING_PCM_16BIT);
            if (bufferSize > 0) {
                // buffer size is valid, Sample rate supported
                AudioRecord audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC,
                        rate, AudioFormat.CHANNEL_IN_DEFAULT,
                        AudioFormat.ENCODING_PCM_16BIT, bufferSize);
                if (audioRecord.getState() == 1)
                    if (rate > maxRate) maxRate = rate;
            }
        }
        return maxRate;
    }

    /**
     * it calculate the number of cents measuring the interval from a to b
     * @param a: frequency in Hz
     * @param b: frequency in Hz
     * @return number of cents
     */
    public double centsFromAToB(float a, float b) {
        return (1200 * (Math.log(b/a) / Math.log(2)));
    }



    /**
     * process the given pitch to get the note
     * @param pitchInHz: the pitch retrieved from the pitch detection algorithm
     * @param startT: the start time of the received pitch
     */
    public void processPitch(float pitchInHz, long startT) {

        String[] notes = {"C","C#","D","D#","E","F","F#","G","G#","A","A#","B"};
        int A4Index = 9;
        String play = "Play a Note!";
        float a4 = 440.00f;
        float E4 = 329.63f;

        int octave;
        String noteName = "";

        if (pitchInHz >= 0) {
            int cents = roundToClosestHundred(centsFromAToB(a4, pitchInHz));
            int quotient = cents / 1200;
            int remainder = cents % 1200;

            System.out.println("Pitch detection: q = " + quotient + " r = " + remainder + " %: " + cents);

            octave = 4 + quotient; //4 is the octave of the reference note A4

            int indx = A4Index + (remainder / 100);

            if (indx >= 0 && indx <12) {
                noteName = notes[indx ];
            } else if (indx >= 12) {
                octave += indx / 12;
                noteName = notes[indx % 12];
            } else if (indx < 0) {
                octave -= 1;
                noteName = notes[12 + (indx % 12)];
            }

            int noteNum = setNotesNum(noteName, octave);
            String text = noteName + octave;
            noteText.setText(text);
            pitchText.setText(String.valueOf(pitchInHz));
           // find note interval to E4 in cents, then relate it to height
            double pitchHeight = baseY - (3.5 * lineGap * centsFromAToB(E4, pitchInHz) / 1200);
            //check if the note is at the right pitch
            if (pitchMode && noteNum != -1)
                pitchPanel.checkNoteOnPitch(noteName, octave, noteNum, startT , pitchHeight);


            if(pitchPanel != null)
                pitchPanel.getCursor().setCircleY((float)pitchHeight);

        } else if (pitchInHz == -1) {
            noteText.setText(play);
        } else {
            noteText.setText(play);
        }
    }

    public void setText(final TextView textView, final String text) {
        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                textView.setText(text);
            }
        });
    }


    public int roundToClosestHundred(double d)
    {

        //
        return (int)(Math.round(d/100)*100);
    }

    public void populateNotesNum() {
        notesNum.put("C", 0);
        notesNum.put("C#", 1);
        notesNum.put("D", 2);
        notesNum.put("D#", 3);
        notesNum.put("E", 4);
        notesNum.put("F", 5);
        notesNum.put("F#", 6);
        notesNum.put("G", 7);
        notesNum.put("G#", 8);
        notesNum.put("A", 9);
        notesNum.put("A#", 10);
        notesNum.put("B", 11);
    }

    //sets the notes number based on notes name and octave
    public int setNotesNum(String noteName, int octave) {
        populateNotesNum();
        //assert(octave > 0 && octave < 11);
        if (notesNum.containsKey(noteName) && octave > 0 && octave < 11) {
            Log.d(TAG, "octave: " + octave + " note: " + notesNum.get(noteName));
            return Constants.NOTE_NUMBERS[octave][notesNum.get(noteName)];
        }
        return -1;
    }


    //creates a dialog when a note is clicked and shows it
    @Override
    public Notes onNoteClicked(final Notes note) {

        final String[] noteAttrs = new String[3]; // [noteName, octaveNum, fingerNum]
        final Dialog dialog = new Dialog(PLayActivity.this);
        LayoutInflater inflater = getLayoutInflater();

        View editView = inflater.inflate(R.layout.activity_edit, null);
        dialog.setContentView(editView);

        // spinner for selecting the noteName
        final Spinner pitch = (Spinner) dialog.findViewById(R.id.pitchSpinner);
        ArrayAdapter<CharSequence> adapter1 = ArrayAdapter.createFromResource(PLayActivity.this,
                R.array.string_notes, android.R.layout.simple_spinner_item);
        adapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pitch.setAdapter(adapter1);
        setSpinnerByStr(pitch, note.getNoteName());

        //spinner for selecting the octave
        final Spinner octave = (Spinner) dialog.findViewById(R.id.octaveSpinner);
        ArrayAdapter<CharSequence> adapter2 = ArrayAdapter.createFromResource(PLayActivity.this,
                R.array.string_octaves, android.R.layout.simple_spinner_item);
        adapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        octave.setAdapter(adapter2);
        setSpinnerByInt(octave, note.getOctaveNum());

        // Spinner for Selecting the fingering
        final Spinner fingering = (Spinner) dialog.findViewById(R.id.fingeringSpinner);
        ArrayAdapter<CharSequence> adapter3 = ArrayAdapter.createFromResource(PLayActivity.this,
                R.array.fingering_colors, android.R.layout.simple_spinner_item);
        adapter3.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        fingering.setAdapter(adapter3);
        fingering.setSelection(note.getFingerNum()-1);

        // EditText for editing the length
        EditText length = (EditText) dialog.findViewById(R.id.lengthEdit) ;
        length.setText(note.getDuration()+"/"+note.getDivisions());

        // Button for cancelling the changes
        final Button cancel = (Button) dialog.findViewById(R.id.cancelButton);

        //Button for saving the changes
        final Button save = (Button) dialog.findViewById(R.id.saveButton);

        save.setOnClickListener(new Button.OnClickListener() {

            @Override
            public void onClick(View view) {
                noteAttrs[0] = String.valueOf(pitch.getSelectedItem());
                noteAttrs[1] = String.valueOf(octave.getSelectedItem());
                note.setNoteName(noteAttrs[0]);
                note.setOctaveNum(Integer.parseInt(noteAttrs[1]));
                note.setColor(fingering.getSelectedItemPosition()+1);
                dialog.hide();

            }
        });

        cancel.setOnClickListener(new Button.OnClickListener() {

            @Override
            public void onClick(View view) {
                dialog.cancel();
            }
        });

        dialog.show();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(length.getWindowToken(), 0);
        return note;
    }

    // if on mode selection hide the button, acting on the callback
    @Override
    public void onModeSelected(boolean modeSelected) {

    }

    //call back when selecting playmode
    //sets playmode true
    @Override
    public void onPlayModeSelected(boolean pM) {

    }

    //check through the spinner for a match with the given string and sets the selection to that position
    public void setSpinnerByStr(Spinner spinner,String str) {
        int spinnerCount = spinner.getCount();
        for (int i = 0; i < spinnerCount; i++) {
            if (str.equals(spinner.getItemAtPosition(i))) {
                spinner.setSelection(i);
            }
        }
    }

    //check through the spinner for a match with the given integer and sets the selection to that position
    public void setSpinnerByInt(Spinner spinner,int in) {
        int spinnerCount = spinner.getCount();
        for (int i = 0; i < spinnerCount; i++) {
            if (in == Integer.parseInt(String.valueOf(spinner.getItemAtPosition(i)))) {
                spinner.setSelection(i);
            }
        }
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        // Start midi

       if (midi != null)
            midi.start(); //this can go to playpanel, gamepanel, and so on
         initializePitchProcessor();




    }

    // On pause

    @Override
    protected void onPause() {
        super.onPause();

        // Stop midi

        if (midi != null)
            midi.stop();
        if (dispatcher != null) {
            dispatcher.stop();
            dispatcher = null;
        }


    }

    protected void sendMidi(int m, int p)
    {
        byte msg[] = new byte[2];

        msg[0] = (byte) m;
        msg[1] = (byte) p;

        midi.write(msg);
    }

    protected void sendMidi(int m, int n, int v)
    {
        byte msg[] = new byte[3];

        msg[0] = (byte) m;
        msg[1] = (byte) n;
        msg[2] = (byte) v;

        midi.write(msg);
    }

    @Override
    public void onMidiStart() {
        sendMidi(0xc0, 6);
    }

    public static  String  getModeName()
    {
        return modeName;
    }
    private void initializePitchProcessor()
    {
        int sampleRate = getValidSampleRates();
        int bufferSize = 7168;
        int bufferOverLap = 0;

        dispatcher =
                AudioDispatcherFactory.fromDefaultMicrophone(sampleRate, bufferSize, bufferOverLap);

        PitchDetectionHandler pdh = new PitchDetectionHandler() {
            @Override
            public void handlePitch(PitchDetectionResult res, AudioEvent e) {
                final float pitchInHz = res.getPitch();
                final boolean isPitched = res.isPitched();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isPitched) {
                            long startTime = System.currentTimeMillis();
                            if(pitchPanel != null)
                                processPitch(pitchInHz, startTime); //find pitch only in sing mode
                        }
                    }
                });
            }
        };

        AudioProcessor pitchProcessor =
                new PitchProcessor(PitchProcessor.PitchEstimationAlgorithm.FFT_YIN, 44100, bufferSize, pdh);
        dispatcher.addAudioProcessor(pitchProcessor);

        Thread audioThread = new Thread(dispatcher, "Audio Thread");
        audioThread.start();




    }



}