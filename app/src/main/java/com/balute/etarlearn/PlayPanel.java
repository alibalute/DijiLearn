package com.balute.etarlearn;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import org.billthefarmer.mididriver.MidiDriver;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

import static com.balute.etarlearn.NoteManager.beats;
import static com.balute.etarlearn.NoteManager.timeSigWidth;
import static com.balute.etarlearn.PLayActivity.tempo;

/**
 * Created by Amehty on 2017-05-17.
 */

class PlayPanel extends SurfaceView implements SurfaceHolder.Callback, MidiDriver.OnMidiStartListener{

    private String TAG = "Play Panel";
    private MidiDriver midi;

    private Rect r = new Rect();

    public MainThread thread;
    private Canvas canvas;

    // graphics
    private Staves staff;
    private BarLineManager barLineManager;
    private Cursor cursor;
    private Ledger ledger;
    public NoteManager noteManager;

    private Metronome metronome;

    private Notes noteToPlay;
    private int noteToPlayIndex;
    private ArrayList<Notes> playedNotes;

    private ArrayList<Notes> backup;

    // constants
    private int sh ;
    private int sw ;
    private int lineGap ;
    private int barGap ;
    private int noteGap;
    private int baseY ;
    private ScrollBar scrollBar;
    private float scrollLeft;
    private float scrollLength;
    private float barStartX ;
    private float barLength ;
    private int totalMeasure;
    private float scoreLength;

    private long tick;
    private int count;


    private int noteNum;

    private ArrayList<Integer> notesPlayed; //array of flags for notes if played or not

    private HashMap<String, Integer> notesNum = new HashMap<>() ; //map of note name to note number

    // flags
    private boolean over;
    private boolean stop ;
    private boolean rew ;
    private boolean scrollable ;
    private boolean movable ;
    private boolean start ;
    private boolean started ;
    private boolean playing ;
    private boolean noteStop ;
    private boolean playMode ;
    private boolean metronomeOn ;
    private ArrayList<Boolean> NOTE_ON = new ArrayList<>();

    // cX is the distance from event.getX() and the first barline
    float cX;

    // sX is the distance from event.getX() and the scrollLeft
    float sX;


    RectF rectF = new RectF();
    RectF playedNoteRect;
    String[] playedNoteText = new String[2];

    // time variables
    private long startTime;
    private long initTime;
    private ArrayList<Long> noteOnStartTime = new ArrayList<>();

    // x_component of cursor's position
    private float cursorPos;

    private int progress;
    private float speed;
    private float scrollBarSpeed;
    private float firstBarLinePos;
    private float lastBarLinePos;

    private char[] sharps = "FCGDAE".toCharArray();
    private char[] flats = "BEADGC".toCharArray();
    private String natural = "\u266E";
    private String flat = "\u266D";
    private String sharp = "\u266F";
    private String doubleFlat = "\uD834\uDD2B";
    private String doubleSharp = "\uD834\uDD2A";
    private int fifths;
    private String accidental;

    private NoteCallBack callBack;

    public PlayPanel(Context context, InputStream is, MidiDriver m) {
        super(context);



        sh = Constants.SCREEN_HEIGHT;
        sw = Constants.SCREEN_WIDTH;
        lineGap = (sh / 4) / 4;
        barGap = sw/2;
        noteGap = 4;
        baseY = (sh/2) + 2*lineGap;
        barStartX = sw/6;
        barLength = 4*sw/6;

        over = false;
        stop = false;
        rew = false;
        scrollable = false;
        movable = false;
        start = false;
        started = false;
        playing = false;
        noteStop = false;
        playMode = false;
        metronomeOn = false;


        tick = 0;
        count = 1;



        this.midi = m;

        getHolder().addCallback(this);

        startTime = System.currentTimeMillis();
        initTime = System.currentTimeMillis();

        thread = new MainThread(getHolder(), this, null, null, null,  midi);

        // graphics
        staff = new Staves(0, (sh/2) - 2*lineGap, sw, (sh/2) - 2*lineGap, lineGap, Color.BLACK);
        noteManager = new NoteManager(lineGap/2, baseY, lineGap, barGap, noteGap, is);
        barLineManager = new BarLineManager(barGap, lineGap, (sh/2) - 2*lineGap, Color.BLACK);
        cursor = new Cursor(sw/3, 0, sw/3, sh, 0,Color.GREEN);
        cursorPos = cursor.getCursor().startX;
        ledger = new Ledger(cursorPos , baseY , lineGap);
        //barNum,length,noteHeight,color,baseY,lineGap,barGap


        scrollBar = new ScrollBar(barStartX, lineGap,barStartX + barLength, 2*lineGap, scrollLeft, scrollLength, Color.BLACK, Color.GREEN);

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        //noteToPlay = noteManager.getNote(noteToPlayIndex);



        barLineManager.resetX(cursorPos + barGap);
        noteManager.resetX(cursorPos + barGap);

        scrollLeft = barStartX;
        totalMeasure = noteManager.getTotalMeasures();
        scoreLength = totalMeasure * barGap;
        scrollLength = ((sw-barStartX-16) * barLength) / scoreLength;

        // initializing the array of flags to zero. No notes are played
        notesPlayed = new ArrayList<>();
        for (int i = 0; i < noteManager.getNotesSize(); i++) {
            notesPlayed.add(0);
        }


        callBack = (NoteCallBack) context;

        backup = new ArrayList<>();
        for (int i = 0; i < noteManager.getNotesSize(); i++) {
            backup.add(i, noteManager.getNote(i));
        }

        //populate the noteNum map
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

        playedNoteRect = new RectF(cursorPos, baseY-6*lineGap, cursorPos+barGap/4, baseY-5*lineGap);

        playedNotes = new ArrayList<>();

        fifths = noteManager.getFifths();

        reset();
        setFocusable(true);
    }


// resets the game

    public void reset() {


        barLineManager.resetX(cursorPos + barGap);
        noteManager.resetX(cursorPos + barGap);

        scrollLeft = barStartX;
        scrollBar = new ScrollBar(barStartX, lineGap,barStartX + barLength, 2*lineGap, scrollLeft, scrollLength, Color.BLACK, Color.GREEN);

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        noteToPlay = noteManager.getNote(noteToPlayIndex);

        for (int i = 0; i < noteManager.getNotesSize(); i++) {
            notesPlayed.set(i,0);
        }

        over = false;
        stop = false;
        scrollable = false;
        movable = false;
        start = false;
        started = false;
        playing = false;
        noteStop = false;
        playedNotes.clear();

        thread.setRunning(false);
        thread.resetMetronome();

        startTime = System.currentTimeMillis();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width,  int height){

    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        thread = new MainThread(getHolder(), this, null, null, null, midi);

        thread.setRunning(true);
        thread.start();

    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        while(retry) {
            try {
                thread.setRunning(false);
                thread.cancel();
            } catch (Exception e) {
                e.printStackTrace();
            }
            retry = false;
        }
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {

            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (!over && !playing) {
                        if (scrollBar.getBar().contains(event.getX(), event.getY())) {
                            scrollLeft = event.getX() - scrollLength / 2;
                            float dx = scrollBar.getScroll().left - scrollBar.getBar().left;
                            float relativeDX = scoreLength * dx / barLength;
                            barLineManager.resetX(barStartX - relativeDX);
                            noteManager.resetX(barStartX - relativeDX);
                        } else {
                            cX = event.getX() - barLineManager.getBarLines().get(barLineManager.getBarLines().size() - 1).startX;
                            sX = event.getX() - scrollBar.getScroll().left;
                        }
                    }
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!over && !playing) {
                        //scroll with scroll bar
                        if (scrollBar.getBar().contains(event.getX(), event.getY())) {
                            // scrollLeft = event.getX() - scrollLength / 2;
                            // float dx = scrollBar.getScroll().left - scrollBar.getBar().left;
                            //  float relativeDX = scoreLength * dx / barLength;
                            //  barLineManager.resetX(barStartX - relativeDX);
                            //  noteManager.resetX(barStartX - relativeDX);
                        }
                        //scroll without scroll bar
                        else if (event.getX() - cX < scrollBar.getBar().right && event.getX() - cX + scoreLength > timeSigWidth) {
                            barLineManager.resetX(event.getX() - cX);
                            noteManager.resetX(event.getX() - cX);
                            scrollLeft = barLength * (cX - event.getX()) / scoreLength;
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    break;
            }
        return true;
    }




    /************************************************************************
     * Update
     */
    public void update() {


       // progress = PLayActivity.getProgress();
        //speed = noteManager.getSpeed(); // speed of notes and barlines

        //barLength/scoreLength = scrollLength/SCREEN_WIDTH
        // barLength-scrollLength = the distance scrollBar moves
        // scoreLength-barLength = the distance the notes and barlines move
        scrollBarSpeed = (barLength-scrollLength)*speed/(scoreLength-barLength); // speed of the scroll bar

        // x_component of first barline's position
        // the scroll bar starts to move after the first barline passes the left of the scrore bar
        firstBarLinePos = barLineManager.getBarLines().get(barLineManager.getBarLines().size()-1).startX;

        // x_component of the last barline's position
        lastBarLinePos = barLineManager.getBarLines().get(0).startX;

        if (!over && playing) { //playing means play button is pressed
           // metronome(); ///////this is to test if puting metronome here help sounds played in sync
           // Log.i(TAG, "Playing!!!");
            //sending the midi event to play the notes
            noteNum = noteToPlay.getNoteNum();
            if (noteToPlay.getRectangle() != null && noteToPlayIndex >= 0) {
                //note on
                if (cursorPos >= noteToPlay.getRectangle().left && notesPlayed.get(noteToPlayIndex) == 0) {
                    sendMidi(0x90, noteNum +12, 63);
                    notesPlayed.set(noteToPlayIndex, 1);
                    noteStop = true; //TODO: what is this for?
                    //System.out.println("yuck");
                }
                //note off
                if (cursorPos >= noteToPlay.getRectangle().right && noteStop) {
                    sendMidi(0x80, noteNum + 12, 0); // AT: added 12 to play one octave higher to match the pitch processor frequency
                    noteStop = false;
                    //System.out.println("muck");
                }
            }

            // updates the current note
            if (noteToPlay.getRectangle() != null &&/* noteToPlay.getRectangle().right <= cursorPos &&*/ noteToPlayIndex > 0) { //removed the center condition to allow for chords to play, otherwise waits for all chord notes to pass the cursor then get played
                if (notesPlayed.get(noteToPlayIndex) == 1) { //however we shouldnt update noteToPlay index unless the note is played
                    noteToPlayIndex--;
                    noteToPlay = noteManager.getNote(noteToPlayIndex);
                }
            }
            // if it is rest
            if (noteToPlay.getRectangle() == null && noteToPlayIndex > 0) {
                noteToPlayIndex--;
                noteToPlay = noteManager.getNote(noteToPlayIndex);
            }
            //turning the metronome on
            thread.setMetronomeOn(metronomeOn);

            started = true;

            // update the graphics
            //staff.update();
            //cursor.update();
            scrollBar.update(scrollBarSpeed, startTime, firstBarLinePos);
            scrollLeft = scrollBar.getScroll().left;
            if (lastBarLinePos >= cursorPos) {
                long elapsedTime = System.currentTimeMillis() - startTime;
                // float xPosition = cursorPos + barGap - (speed*elapsedTime);
                //barLineManager.resetX(xPosition);
                // noteManager.resetX(xPosition);
                for (Line ln: barLineManager.getBarLines()) {
                    ln.decrementX(speed * elapsedTime);
                }
                for (Notes n: noteManager.getNotes()) {
                    n.decrementX(speed * elapsedTime);
                }
                // barLineManager.update(speed, startTime);
                // noteManager.update(speed,startTime);
            }

            if (!over && !playing) {
                scrollBar.update(scrollLeft);
                scrollLeft = scrollBar.getScroll().left;

                startTime = System.currentTimeMillis();
            }
            if(!started) {
                barLineManager.resetX(cursorPos + barGap);
                noteManager.resetX(cursorPos + barGap);
            }

            // when the song is over
            // count for max score
            if (!over && lastBarLinePos <= cursorPos) {
                over = true;
                playing = false;
            }

            if (!playing) {
                thread.setMetronomeOn(false);
            }

            startTime = System.currentTimeMillis();
        }
        try {
            canvas = null;
            canvas = getHolder().lockCanvas();
            if(canvas != null){

                draw(canvas);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (canvas != null) {
                try {
                    getHolder().unlockCanvasAndPost(canvas);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        //*********************************************************
    }

    public static float convertDpToPixel(float dp, Context context){
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        return dp * ((float)metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT);
    }

    @Override
    public void draw(Canvas canvas) {

        super.draw(canvas);

        canvas.drawColor(Color.WHITE);

        Paint paint = new Paint();
        paint.setTextSize(50);
        paint.setColor(Color.DKGRAY);

        // button paint
        Paint rect = new Paint();
        rect.setColor(Color.LTGRAY);

        // text paint
        Paint rectT = new Paint();
        rectT.setColor(Color.BLACK);
        rectT.setTextSize(40);
        rectT.setTypeface(PLayActivity.type);

        scrollBar.draw(canvas);
        staff.draw(canvas);
        barLineManager.draw(canvas);
        cursor.draw(canvas);
        ledger.draw(canvas);
        noteManager.draw(canvas);

        for (Notes n: playedNotes) {
            // only draws the notes when they are before time signature and key signature
            // hides the notes when they pass
            if (n.getRectangle() != null && n.getRectangle().left>=timeSigWidth) {
                n.draw(canvas);
            }
        }
    }


    // takes an array of strings and draws each string in a new line according to the condition for the given index
    private void drawCenterTexts(Canvas canvas, Paint paint, String[] texts, boolean condition, int index) {
        int lineBreak = 50;
        int i = 0;
        for (String text: texts) {
            canvas.getClipBounds(r);
            int cHeight = r.height();
            int cWidth = r.width();
            paint.setTextAlign(Paint.Align.LEFT);
            paint.getTextBounds(text, 0, text.length(), r);
            float x = cWidth / 2f - r.width() / 2f - r.left;
            float y = (cHeight / 2f + r.height() / 2f - r.bottom) - (texts.length-1-i)*lineBreak;
            if (i != index) {canvas.drawText(text, x, y, paint);}
            else if (condition) {canvas.drawText(text, x, y, paint);}
            i++;
        }
    }



    @Override
    public void onMidiStart() {

        sendMidi(0xc0, 6);
    }

    protected void sendMidi(int m, int p)
    {
        byte msg[] = new byte[2];

        msg[0] = (byte) m;
        msg[1] = (byte) p;

        midi.write(msg);
    }

    // Send a midi message

    protected void sendMidi(int m, int n, int v)
    {
        byte msg[] = new byte[3];

        msg[0] = (byte) m;
        msg[1] = (byte) n;
        msg[2] = (byte) v;

        midi.write(msg);
    }


    public static int[] getNoteFromNoteNum(int noteNumber) {
        int[] noteAttr = new int[2];
        int octaveNum = noteNumber/12;
        int noteNameNum = noteNumber%12;
        noteAttr[0] = noteNameNum;
        noteAttr[1] = octaveNum;
        return noteAttr;
    }

    /**
     * get the accidental of a note
     * @param noteName
     * @return String: accidental
     */
    public String getAccidental(String noteName) {
        String accidentals = "";
        for (int f = 0; f < fifths; f++) {
            //System.out.println("noteName: " + noteName + " " + sharps[f] + " " + String.valueOf(noteName.charAt(0) == sharps[f]));
            if (noteName.charAt(0) == sharps[f] || noteName.charAt(0) == flats[f]) {
                // System.out.println(String.valueOf(noteName.length() == 1));
                if (noteName.length() == 1) {
                    //playedNoteText = noteName.concat(natural);
                    //System.out.println(noteName.concat(natural));
                    accidentals = natural;
                }
                // System.out.println(String.valueOf(noteName.length() == 2));
                if (noteName.length() == 2) {
                    //System.out.println(String.valueOf(((noteName.charAt(0) == sharps[f] && noteName.charAt(1) == '#')
                    //      || (noteName.charAt(0) == flats[f] && noteName.charAt(1) == 'b'))));
                    //System.out.println(noteName.charAt(0) + " " + sharps[f] + " " + noteName.charAt(1) + " " + '#');
                    if ((noteName.charAt(0) == sharps[f] && noteName.charAt(1) == '#')
                            || (noteName.charAt(0) == flats[f] && noteName.charAt(1) == 'b')) {
                        //  playedNoteText = String.valueOf(noteName.charAt(0));
                        accidentals = "";
                        // System.out.println(" aaaaaa: " + accidental);
                    } else if (noteName.charAt(0) == sharps[f] && noteName.charAt(1) == 'b') {
                        // playedNoteText = noteName.replaceAll(noteName.substring(1), doubleFlat);
                        accidentals = doubleFlat;
                    } else if (noteName.charAt(0) == flats[f] && noteName.charAt(1) == '#') {
                        // playedNoteText = noteName.replaceAll(noteName.substring(1), doubleSharp);
                        accidentals = doubleSharp;
                    }

                }
            } else if (noteName.length() == 1) {
                //playedNoteText = noteName;
                accidentals = "";
            } else if (noteName.length() == 2) {
                //playedNoteText = noteName;
                accidentals = noteName.substring(1);
            }
        }
        return accidentals;
    }


    public void setMetronomeTempo(int tempo) {
        thread.setTempo(tempo);
        this.speed = barGap * (float)tempo / (beats * 60000);
    }

    public void turnOnMetronome(boolean isChecked) {
        metronomeOn = isChecked;
        //thread.setMetronomeOn(isChecked);
        thread.setBeat(beats);
        setMetronomeTempo((int)tempo);
    }

    //private boolean beating =

    public void startPlaying() {

        thread.setBeat(beats);
        setMetronomeTempo((int)tempo);
        thread.setMetronomeOn(true);
        boolean first = false;
        while (thread.getCount() <= beats+1) {
            thread.setMetronomeOn(true);
        }
        playing = true; // it really matters this line to be after the while loop
        startTime = System.currentTimeMillis();

        if (!metronomeOn) {
            thread.setMetronomeOn(false);
        }
    }

    public void pausePlaying() {
        playing = false;

        if (metronomeOn) {
            thread.setMetronomeOn(false);
        }
    }
    public Cursor getCursor(){return cursor;}
    public void populateAndReset(InputStream is){

        noteManager = new NoteManager(lineGap/2, baseY, lineGap, barGap, noteGap, is);
        barLineManager = new BarLineManager(barGap, lineGap, (sh/2) - 2*lineGap, Color.BLACK);
        cursor = new Cursor(sw/3, 0, sw/3, sh, 0,Color.GREEN);
        cursorPos = cursor.getCursor().startX;
        ledger = new Ledger(cursorPos , baseY , lineGap);
        //barNum,length,noteHeight,color,baseY,lineGap,barGap


        scrollBar = new ScrollBar(barStartX, lineGap/2,barStartX + barLength, 2*lineGap, scrollLeft, scrollLength, Color.BLACK, Color.GREEN);

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        noteToPlay = noteManager.getNote(noteToPlayIndex);



        barLineManager.resetX(cursorPos + barGap);
        //noteManager.resetX(cursorPos + barGap);

        scrollLeft = barStartX;
        totalMeasure = noteManager.getTotalMeasures();
        scoreLength = totalMeasure * barGap;
        scrollLength = ((sw-barStartX-16) * barLength) / scoreLength;

        // initializing the array of flags to zero. No notes are played
        notesPlayed = new ArrayList<>();
        for (int i = 0; i < noteManager.getNotesSize(); i++) {
            notesPlayed.add(0);
        }



        backup = new ArrayList<>();
        for (int i = 0; i < noteManager.getNotesSize(); i++) {
            backup.add(i, noteManager.getNote(i));
        }

        //populate the noteNum map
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

        playedNoteRect = new RectF(cursorPos, baseY-6*lineGap, cursorPos+barGap/4, baseY-5*lineGap);

        playedNotes = new ArrayList<>();

        fifths = noteManager.getFifths();

        reset();
        setFocusable(true);


    }

    public void metronome() {
        /*if (tick == 0) {
            if (metronomeOn) {
                if (count % beat == 1) {
                    sendMidi(0x99, 77, 64);
                } else {
                    sendMidi(0x99, 76, 64);
                }
            }
            count++;
            tick++;
        } else if (tick >= 600/60 - 1) {
            tick = 0;
        } else {
            tick++;
        } */

        if (metronomeOn) {
            if (tick == 0) {
                if (count % beats == 1) {
                    sendMidi(0x99, 77, 64);
                } else {
                    sendMidi(0x99, 76, 64);
                }
                count++;
                tick++;
            } else if (tick >= 2000 / tempo - 1) {
                tick = 0;
            } else {
                tick++;
            }
        } else {
            tick = 0;
            count = 1;
        }
    }
}
