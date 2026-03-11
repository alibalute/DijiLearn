package com.balute.etarlearn;

import android.Manifest;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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
import androidx.annotation.RequiresApi;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.drawerlayout.widget.DrawerLayout;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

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
    private SeekBar lessonSeekBar;
    private boolean lessonSeekBarUserTouching = false;
    private android.os.Handler lessonSeekUpdateHandler;
    private Runnable lessonSeekUpdateRunnable;
    private TextView tempoValue;
    private Button save;
    private Button modeSelect;
    private Button backButton;
    private Button connectButton;
    private TextView txtConnectStatus;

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

    private Button btnPickLesson;
    private TextView txtSelectedLesson;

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
        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            permissionToRecordAccepted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (!permissionToRecordAccepted) {
                finish();
                return;
            }
            // Permission granted: start microphone for pitch detection if in pitch mode
            if (pitchMode) {
                initializePitchProcessor();
            }
        }
    }

    /** called in BluetoothMidiFragment when a NOTE_ON is read
     *
     * @param n -> NOTE NUMBER
     * @param startT -> START TIME
     */

    @Override
    public void onNOTE_ONRead(int n, int vel, int stringNum, int direction, long startT ) {
        if (gamePanel != null) {
            gamePanel.checkNotesOn(n, vel, stringNum, direction, startT);
        }
    }

    /**
     * called in BluetoothMidiFragment when a NOTE_OFF is read
     */
    @Override
    public void onNOTE_OFFRead(int eT, int noteNum) {
        if (gamePanel != null) {
            gamePanel.checkNoteOff(eT, noteNum);
        }
    }

    /**
     * Set content to a single root with the panel (SurfaceView) and the play UI overlay.
     * Avoids BufferQueueProducer "disconnect: not connected" by not changing the view hierarchy after the SurfaceView is attached.
     */
    /** Horizontal margin (dp) so rotated panel does not go under phone navigation/buttons. */
    private static final float PANEL_SIDE_MARGIN_DP = 50f;

    private void setPanelAndOverlayAsContent(View panel) {
        try {
            android.widget.FrameLayout root = new android.widget.FrameLayout(this);
            root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            int sideMarginPx = (int) (PANEL_SIDE_MARGIN_DP * getResources().getDisplayMetrics().density);
            android.widget.FrameLayout.LayoutParams panelParams = new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            panelParams.setMargins(sideMarginPx, 0, sideMarginPx, 0);
            root.addView(panel, panelParams);
            View overlay = LayoutInflater.from(this).inflate(R.layout.activity_play, root, false);
            android.widget.FrameLayout.LayoutParams overlayParams = new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            overlayParams.setMargins(sideMarginPx, 0, sideMarginPx, 0);
            root.addView(overlay, overlayParams);
            setContentView(root);
            Log.d(TAG, "setPanelAndOverlayAsContent: panel and overlay set");
        } catch (Throwable t) {
            Log.e(TAG, "setPanelAndOverlayAsContent failed", t);
            setContentView(panel);
            Toast.makeText(this, "UI overlay failed: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()), Toast.LENGTH_LONG).show();
        }
    }

    /** Collects all .xml asset paths under the given path (recursive). */
    private void listXmlAssetsIn(String path, List<String> out) {
        try {
            String[] names = getAssets().list(path);
            if (names == null) return;
            for (String name : names) {
                String full = path.isEmpty() ? name : path + "/" + name;
                if (name.endsWith(".xml")) {
                    out.add(full);
                } else if (!name.contains(".")) {
                    listXmlAssetsIn(full, out);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "listXmlAssetsIn failed: " + path, e);
        }
    }

    /** Shows a popup file browser listing .xml from assets and user-added lessons; on selection loads that lesson. */
    private void showLessonFileBrowser() {
        final List<String> paths = new ArrayList<>();
        listXmlAssetsIn("", paths);
        paths.addAll(LessonUtils.listUserLessonPaths(this));
        Collections.sort(paths, String.CASE_INSENSITIVE_ORDER);
        if (paths.isEmpty()) {
            Toast.makeText(this, "No lesson files found", Toast.LENGTH_SHORT).show();
            return;
        }
        final List<String> displayNames = new ArrayList<>();
        for (String path : paths) {
            displayNames.add(LessonUtils.displayNameFromPath(path));
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this, androidx.appcompat.R.style.Theme_AppCompat_Dialog_Alert);
        builder.setTitle("Pick a lesson");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayNames);
        builder.setAdapter(adapter, (dialog, which) -> {
            String path = paths.get(which);
            try {
                if (is != null) {
                    is.close();
                }
                is = LessonUtils.openLessonStream(this, path);
                songName = displayNames.get(which);
                if (txtSelectedLesson != null) txtSelectedLesson.setText(songName);
                if (playPanel != null) playPanel.populateAndReset(is);
                if (pitchPanel != null) pitchPanel.populateAndReset(is);
                if (gamePanel != null) gamePanel.populateAndReset(is);
                if (editPanel != null) editPanel.populateAndReset(is);
                tempo = NoteManager.getTempo();
                tempoChanger = (SeekBar) findViewById(R.id.tempoChanger);
                if (tempoChanger != null) tempoChanger.setProgress((int) tempo);
            } catch (IOException e) {
                Log.e(TAG, "Could not open lesson: " + path, e);
                Toast.makeText(this, "Could not open: " + path, Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton(android.R.string.cancel, null);
        builder.show();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Log.e(TAG, "Uncaught exception", throwable);
            runOnUiThread(() -> Toast.makeText(PLayActivity.this,
                "Error: " + (throwable.getMessage() != null ? throwable.getMessage() : throwable.getClass().getSimpleName()),
                Toast.LENGTH_LONG).show());
        });
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN );
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);

        int width;
        int height;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Rect bounds = getWindowManager().getCurrentWindowMetrics().getBounds();
            width = bounds.width();
            height = bounds.height();
        } else {
            DisplayMetrics dm = new DisplayMetrics();
            getWindowManager().getDefaultDisplay().getMetrics(dm);
            width = dm.widthPixels;
            height = dm.heightPixels;
        }
        Constants.SCREEN_WIDTH = width;
        Constants.SCREEN_HEIGHT = height;

        sh = Constants.SCREEN_HEIGHT;
        sw = Constants.SCREEN_WIDTH;
        lineGap = (sh / 4) / 4;
        barGap = sw/2;
        noteGap = 4;
        baseY = (sh/2) + 2*lineGap;


        try {
                midi = MidiDriver.getInstance(this);
            } catch (Throwable e) {
                midi = null;
                Toast.makeText(this, R.string.midi_unavailable_no_sound, Toast.LENGTH_LONG).show();
            }
            // RECORD_AUDIO is requested only in pitch mode (when creating the pitch processor below).

            //File file = new File("/Users/mehty/Downloads/EtarLearn2/app/src/main/res/raw/file.txt");
       // String fileName = "file23.txt";

        //FileOutputStream fos;
       // FileInputStream fis;

        try {

            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            try {
                type = Typeface.createFromAsset(getAssets(), "fonts/Musica Regular.ttf");
            } catch (Exception e) {
                type = Typeface.DEFAULT;
            }


            //fos = openFileOutput(fileName, Context.MODE_APPEND);
             //if file doesnt exists, then create it
            //if (!file.exists()) {
            //    file.createNewFile();
           // }
            //fos = new FileOutputStream(file, true);

            Intent intent = getIntent();
            android.os.Bundle extras = intent != null ? intent.getExtras() : null;
            if (intent != null && intent.getCategories() != null && extras != null) {
                if (intent.getCategories().contains("play mode")) {
                    String e = extras.getString("play mode");
                    if (e == null || e.isEmpty()) { Toast.makeText(this, "No song selected", Toast.LENGTH_SHORT).show(); return; }
                    try {
                        is = getAssets().open(e + ".xml");
                        playPanel = new PlayPanel(this, is, midi);
                        setPanelAndOverlayAsContent(playPanel);
                        playMode = true;
                    } catch (Throwable t) {
                        Log.e(TAG, "Opening play panel failed", t);
                        Toast.makeText(this, "Could not open song: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()), Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }
                } else if (intent.getCategories().contains("game mode")) {
                    String e = extras.getString("game mode");
                    if (e == null || e.isEmpty()) { Toast.makeText(this, "No song selected", Toast.LENGTH_SHORT).show(); return; }
                    is = getAssets().open(e + ".xml");
                    gamePanel = new GamePanel(this, is, midi);
                    setPanelAndOverlayAsContent(gamePanel);
                    gameMode = true;
                } else if (intent.getCategories().contains("edit mode")) {
                    String e = extras.getString("edit mode");
                    if (e == null || e.isEmpty()) { Toast.makeText(this, "No song selected", Toast.LENGTH_SHORT).show(); return; }
                    is = getAssets().open(e + ".xml");
                    editPanel = new EditPanel(this, is, midi);
                    setPanelAndOverlayAsContent(editPanel);
                    editMode = true;
                } else if (intent.getCategories().contains("pitch mode")) {
                    String e = extras.getString("pitch mode");
                    if (e == null || e.isEmpty()) { Toast.makeText(this, "No song selected", Toast.LENGTH_SHORT).show(); return; }
                    is = getAssets().open(e + ".xml");
                    pitchPanel = new PitchPanel(this, is, midi);
                    setPanelAndOverlayAsContent(pitchPanel);
                    pitchMode = true;
                }
            } else {
                if (extras == null) {
                    Toast.makeText(this, "Missing intent data", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                String xml = extras.getString("xml");
                if (xml == null || xml.isEmpty()) {
                    Toast.makeText(this, "No song file specified", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                if (!xml.endsWith(".xml")) {
                    xml = xml + ".xml";
                }
                try {
                    is = LessonUtils.openLessonStream(this, xml);
                } catch (Throwable t) {
                    Log.e(TAG, "Could not open lesson: " + xml, t);
                    Toast.makeText(this, "Could not open song file: " + xml, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                songName = LessonUtils.displayNameFromPath(xml);

                mode = extras.getString("mode");
                if (mode == null || mode.isEmpty()) {
                    Toast.makeText(this, "Not the right mode...", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                try {
                    switch (mode) {
                        case "play mode":
                            playPanel = new PlayPanel(this, is, midi);
                            setPanelAndOverlayAsContent(playPanel);
                            playMode = true;
                            break;
                        case "edit mode":
                            editPanel = new EditPanel(this, is, midi);
                            setPanelAndOverlayAsContent(editPanel);
                            editMode = true;
                            break;
                        case "game mode":
                            gamePanel = new GamePanel(this, is, midi);
                            setPanelAndOverlayAsContent(gamePanel);
                            gameMode = true;
                            break;
                        case "pitch mode":
                            pitchPanel = new PitchPanel(this, is, midi);
                            setPanelAndOverlayAsContent(pitchPanel);
                            pitchMode = true;
                            break;
                        default:
                            Toast.makeText(this, "Unknown mode: " + mode, Toast.LENGTH_LONG).show();
                            finish();
                            return;
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "Opening panel failed", t);
                    Toast.makeText(this, "Could not open: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()), Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
            }


            // Overlay is already added by setPanelAndOverlayAsContent()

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





        // Pick lesson button: show popup file browser with .xml assets
        btnPickLesson = (Button) findViewById(R.id.btnPickLesson);
        txtSelectedLesson = (TextView) findViewById(R.id.txtSelectedLesson);
        if (btnPickLesson != null) {
            btnPickLesson.setText("Pick a lesson");
            if (txtSelectedLesson != null && songName != null && !songName.isEmpty()) {
                txtSelectedLesson.setText(songName);
            }
            btnPickLesson.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showLessonFileBrowser();
                }
            });
        }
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
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                // Request permission; mic will start in onRequestPermissionsResult when user grants
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO_PERMISSION);
            } else {
                try {
                    dispatcher =
                            AudioDispatcherFactory.fromDefaultMicrophone(sampleRate, bufferSize, bufferOverLap);
                } catch (IllegalStateException e) {
                    Log.e(TAG, "Microphone not ready (AudioRecord uninitialized)", e);
                    Toast.makeText(this, getString(R.string.mic_not_available), Toast.LENGTH_SHORT).show();
                } catch (SecurityException e) {
                    Log.e(TAG, "RECORD_AUDIO permission denied or mic access failed", e);
                }
            }

            if (dispatcher != null) {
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
        }

        pitchText = (TextView) findViewById(R.id.pitchText);
        noteText = (TextView) findViewById(R.id.noteText);
        pitch = (TextView) findViewById(R.id.pitch);
        note = (TextView) findViewById(R.id.note);

        //only in singing mode (pitchmode) the following views on the bottome of the screen are visible
        if(!pitchMode)
        {
            if (pitchText != null) pitchText.setVisibility(View.INVISIBLE);
            if (noteText != null) noteText.setVisibility(View.INVISIBLE);
            if (pitch != null) pitch.setVisibility(View.INVISIBLE);
            if (note != null) note.setVisibility(View.INVISIBLE);

        }


        play = (ImageButton) findViewById(R.id.playButton);
        pause = (ImageButton) findViewById(R.id.pauseButton);
        rew = (ImageButton) findViewById(R.id.rewButton);


        if (editMode) {
            if (play != null) play.setVisibility(View.INVISIBLE);
            if (pause != null) pause.setVisibility(View.INVISIBLE);
            if (rew != null) rew.setVisibility(View.INVISIBLE);

        }

        if (play != null)
        play.setOnClickListener(new ImageButton.OnClickListener() {

            @Override
            public void onClick(View view) {
                try {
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
                } catch (Throwable t) {
                    Log.e(TAG, "Play button onClick crash", t);
                    String msg = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                    Toast.makeText(PLayActivity.this, "Play failed: " + msg, Toast.LENGTH_LONG).show();
                }
            }
        });

        if (pause != null)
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
        if (rew != null)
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
        if (backButton != null)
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





        //connect button to connect to bluetooth device or disconnect when connected
        connectButton = (Button) findViewById(R.id.connectButton);
        txtConnectStatus = (TextView) findViewById(R.id.txtConnectStatus);
        if (connectButton != null) {
            connectButton.setOnClickListener(new Button.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (btMidiFragment != null && btMidiFragment.isConnected()) {
                        btMidiFragment.disconnect();
                    } else if (btMidiFragment != null) {
                        Intent serverIntent = new Intent(PLayActivity.this, DeviceListActivity.class);
                        btMidiFragment.startActivityForResult(serverIntent, REQUEST_CONNECT_DEVICE_INSECURE);
                    }
                }
            });
        }

        if (connectButton != null)
        switch(mode)
        {
            case "play mode":
                connectButton.setEnabled(false);
                connectButton.setVisibility(View.INVISIBLE);
                if (txtConnectStatus != null) txtConnectStatus.setVisibility(View.GONE);
                break;
            case "game mode":
                connectButton.setEnabled(true);
                connectButton.setVisibility(View.VISIBLE);
                break;
            case "edit mode":
                connectButton.setEnabled(false);
                connectButton.setVisibility(View.INVISIBLE);
                if (txtConnectStatus != null) txtConnectStatus.setVisibility(View.GONE);
                break;
            case "pitch mode":
                connectButton.setEnabled(false);
                connectButton.setVisibility(View.INVISIBLE);
                if (txtConnectStatus != null) txtConnectStatus.setVisibility(View.GONE);
                break;
        }
        if (btMidiFragment != null && connectButton != null) {
            updateConnectButtonState(btMidiFragment.getState());
        } else if (txtConnectStatus != null) {
            txtConnectStatus.setVisibility(View.GONE);
        }

        metronomeSwitch = (Switch) findViewById(R.id.metronome);
        if (metronomeSwitch != null) {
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
        }

        //initially get the tempo from NoteManager
        tempo = NoteManager.getTempo();
        tempoChanger = (SeekBar) findViewById(R.id.tempoChanger);
        if (tempoChanger != null) {
        tempoChanger.setProgress((int)tempo);
        }
        tempoValue = (TextView)  findViewById(R.id.tempoValue);
        if (tempoValue != null) tempoValue.setText(String.valueOf(tempo));

        if (tempoChanger != null)
        tempoChanger.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int p, boolean b) {
                tempo = (float) p;
                if(playPanel != null) playPanel.setMetronomeTempo((int)tempo);
                if(pitchPanel != null) pitchPanel.setMetronomeTempo((int)tempo);
                if(gamePanel != null) gamePanel.setMetronomeTempo((int)tempo);
                if(editPanel != null) editPanel.setMetronomeTempo((int)tempo);
                tempoValue.setText(String.valueOf(tempo));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        lessonSeekBar = (SeekBar) findViewById(R.id.lessonSeekBar);
        if (lessonSeekBar != null) {
            lessonSeekBar.setMax(1);
            lessonSeekBar.setProgress(0);
            lessonSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        int max = seekBar.getMax();
                        float p = (max > 0) ? ((float) progress / max) : 0f;
                        if (playMode && playPanel != null) playPanel.seekTo(p);
                        else if (gameMode && gamePanel != null) gamePanel.seekTo(p);
                        else if (editMode && editPanel != null) editPanel.seekTo(p);
                        else if (pitchMode && pitchPanel != null) pitchPanel.seekTo(p);
                    }
                }
                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                    lessonSeekBarUserTouching = true;
                }
                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    lessonSeekBarUserTouching = false;
                }
            });
            lessonSeekUpdateHandler = new android.os.Handler(android.os.Looper.getMainLooper());
            lessonSeekUpdateRunnable = new Runnable() {
                @Override
                public void run() {
                    if (lessonSeekBar == null || lessonSeekBarUserTouching) {
                        lessonSeekUpdateHandler.postDelayed(this, 200);
                        return;
                    }
                    float p = -1f;
                    long totalMs = 0;
                    if (playMode && playPanel != null) {
                        p = playPanel.getSeekProgress();
                        totalMs = playPanel.getTotalDurationMs();
                    } else if (gameMode && gamePanel != null) {
                        p = gamePanel.getSeekProgress();
                        totalMs = gamePanel.getTotalDurationMs();
                    } else if (editMode && editPanel != null) {
                        p = editPanel.getSeekProgress();
                        totalMs = editPanel.getTotalDurationMs();
                    } else if (pitchMode && pitchPanel != null) {
                        p = pitchPanel.getSeekProgress();
                        totalMs = pitchPanel.getTotalDurationMs();
                    }
                    if (p >= 0f && totalMs > 0) {
                        int maxSec = Math.max(1, (int) (totalMs / 1000));
                        if (lessonSeekBar.getMax() != maxSec)
                            lessonSeekBar.setMax(maxSec);
                        int progressSec = (int) (p * maxSec);
                        if (progressSec != lessonSeekBar.getProgress())
                            lessonSeekBar.setProgress(progressSec);
                    }
                    lessonSeekUpdateHandler.postDelayed(this, 200);
                }
            };
            lessonSeekUpdateHandler.postDelayed(lessonSeekUpdateRunnable, 300);
        }
    }

    /** Updates Connect button and status text based on BLE/Bluetooth state. Called by BlutoothMidiFragment. */
    public void updateConnectButtonState(int state) {
        if (connectButton == null) return;
        if (state == BleMidiService.STATE_CONNECTED) {
            connectButton.setText("Disconnect");
            if (txtConnectStatus != null) {
                txtConnectStatus.setText("connected");
                txtConnectStatus.setVisibility(View.VISIBLE);
            }
        } else {
            connectButton.setText("Connect");
            if (txtConnectStatus != null) {
                txtConnectStatus.setText("disconnected");
                txtConnectStatus.setVisibility(gameMode ? View.VISIBLE : View.GONE);
            }
        }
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
        // Only start pitch/microphone when in pitch (singing) mode; matches onCreate logic.
        if (pitchMode) {
            initializePitchProcessor();
        }
    }

    // On pause

    @Override
    protected void onPause() {
        super.onPause();
        if (lessonSeekUpdateHandler != null && lessonSeekUpdateRunnable != null)
            lessonSeekUpdateHandler.removeCallbacks(lessonSeekUpdateRunnable);
        if (midi != null)
            midi.stop();
        if (dispatcher != null) {
            dispatcher.stop();
            dispatcher = null;
        }
    }

    protected void sendMidi(int m, int p)
    {
        if (midi == null) return;
        byte msg[] = new byte[2];

        msg[0] = (byte) m;
        msg[1] = (byte) p;

        midi.write(msg);
    }

    protected void sendMidi(int m, int n, int v)
    {
        if (midi == null) return;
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
        if (dispatcher != null) {
            return; // already running (e.g. from onCreate)
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "initializePitchProcessor: RECORD_AUDIO permission not granted");
            return;
        }
        int sampleRate = getValidSampleRates();
        int bufferSize = 7168;
        int bufferOverLap = 0;

        try {
            dispatcher =
                    AudioDispatcherFactory.fromDefaultMicrophone(sampleRate, bufferSize, bufferOverLap);
        } catch (IllegalStateException e) {
            Log.e(TAG, "Microphone not ready (AudioRecord uninitialized)", e);
            runOnUiThread(() -> Toast.makeText(this, getString(R.string.mic_not_available), Toast.LENGTH_SHORT).show());
            return;
        } catch (SecurityException e) {
            Log.e(TAG, "RECORD_AUDIO permission denied or mic access failed", e);
            return;
        }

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