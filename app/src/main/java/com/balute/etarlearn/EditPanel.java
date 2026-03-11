package com.balute.etarlearn;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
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

class EditPanel extends SurfaceView implements SurfaceHolder.Callback, MidiDriver.OnMidiStartListener{

    private String TAG = "Play Panel";
    private MidiDriver midi;

    private Rect r = new Rect();

    public  MainThread thread;
    private Context context;
    private Ledger ledger;

    private Canvas canvas;
    // graphics
    private Staves staff;
    private BarLineManager barLineManager;
    private Cursor cursor;
    public NoteManager noteManager;

    private Metronome metronome;

    private Notes noteToPlay;
    private int noteToPlayIndex;
    private ArrayList<Notes> playedNotes;

    private ArrayList<Notes> backup;

    // constants
    private int sh = Constants.SCREEN_HEIGHT;
    private int sw = Constants.SCREEN_WIDTH;
    private int lineGap = (sh / 4) / 4;
    private int barGap = sw/2;
    private int noteGap = 4;
    private int baseY = (sh/2) + 2*lineGap;
    private float scrollLeft;
    private float scrollLength;
    private float barStartX = sw/6;
    private float barLength = 4*sw/6;
    private int totalMeasure;
    private float scoreLength;

    private int noteNum;

    private ArrayList<Integer> notesPlayed; //array of flags for notes if played or not

    private HashMap<String, Integer> notesNum = new HashMap<>() ; //map of note name to note number

    // flags
    private boolean over = false;
    private boolean stop = false;
    private boolean rew = false;
    private boolean scrollable = false;
    private boolean movable = false;
    private boolean start = false;
    private boolean started = false;
    private boolean playing = false;
    private boolean noteStop = false;
    private boolean metronomeOn = false;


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

    // x_component of cursor's position
    private float cursorPos;


    private int progress;
    private float speed;
    private float scrollBarSpeed;
    private float firstBarLinePos;
    private float lastBarLinePos;

    private volatile float pendingSeekProgress = -1f;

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

    public EditPanel(Context context, InputStream is, MidiDriver m) {
        super(context);

        this.midi = m;

        getHolder().addCallback(this);

        startTime = System.currentTimeMillis();
        initTime = System.currentTimeMillis();

        thread = new MainThread(getHolder(), null, null, this, null, midi);

        // graphics
        staff = new Staves(0, (sh/2) - 2*lineGap, sw, (sh/2) - 2*lineGap, lineGap, Color.BLACK);
        barLineManager = new BarLineManager(barGap, lineGap, (sh/2) - 2*lineGap, Color.BLACK);
        cursor = new Cursor(sw/3, 0, sw/3, sh, 0,Color.GREEN);
        //barNum,length,noteHeight,color,baseY,lineGap,barGap
        noteManager = new NoteManager(lineGap/2, baseY, lineGap, barGap, noteGap, is);

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        noteToPlay = noteManager.getNote(noteToPlayIndex);

        cursorPos = cursor.getCursor().startX;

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

        setFocusable(true);
    }


// resets the game

    public void reset() {


        barLineManager.resetX(cursorPos + barGap);
        noteManager.resetX(cursorPos + barGap);


        scrollLeft = barStartX;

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
        thread = new MainThread(getHolder(), null, null ,this, null, midi);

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

        // edit mode
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    cX = event.getX() - barLineManager.getBarLines().get(barLineManager.getBarLines().size() - 1).startX;
                    scrollable = true;

                    // if a note is clicked send a call back to onBottonClicked
                    for (int i = noteManager.getNotesSize() - 1; i >= 0; i -= 1) {
                        Notes n = noteManager.getNote(i);
                        if (n.getRectangle() != null) {
                            rectF.set(n.getRectangle().left, n.getRectangle().top - lineGap / 2, n.getRectangle().right, n.getRectangle().bottom + lineGap / 2);
                            if (rectF.contains(event.getX(), event.getY())) {
                                n = callBack.onNoteClicked(n);
                                scrollable = false;
                            }
                        }
                    }
                    break;

                case MotionEvent.ACTION_MOVE:
                    if (scrollable) {
                        float scrollDistance = scoreLength - barLength;
                        if (scrollDistance > 0 && event.getX() - cX < barStartX + barLength && event.getX() - cX + scoreLength > timeSigWidth) {
                            float offset = event.getX() - cX;
                            barLineManager.resetX(offset);
                            noteManager.resetX(offset);
                            float p = (cursorPos + barGap - offset) / scrollDistance;
                            p = Math.max(0f, Math.min(1f, p));
                            float range = barLength - scrollLength;
                            if (range > 0) scrollLeft = barStartX + p * range;
                        }
                    }
                    break;

                case MotionEvent.ACTION_UP:
                    scrollable = false;
                    break;
            }

        return true;
    }




    /** Total duration of the lesson at current tempo (ms). Edit has no playback so seek bar stays scroll-based. */
    public long getTotalDurationMs() {
        if (scoreLength <= barLength || speed <= 0) return 0;
        return (long) ((scoreLength - barLength) / speed);
    }

    public float getSeekProgress() {
        if (scoreLength <= barLength) return -1f;
        float range = barLength - scrollLength;
        if (range <= 0) return 0f;
        float p = (scrollLeft - barStartX) / range;
        return Math.max(0f, Math.min(1f, p));
    }

    public void seekTo(float progress) {
        pendingSeekProgress = Math.max(0f, Math.min(1f, progress));
    }

    private void applySeek(float p) {
        if (noteManager == null || barLineManager == null || scoreLength <= barLength) return;
        float range = barLength - scrollLength;
        if (range <= 0) return;
        scrollLeft = barStartX + p * range;
        float scrollDistance = scoreLength - barLength;
        float offset = cursorPos + barGap - p * scrollDistance;
        barLineManager.resetX(offset);
        noteManager.resetX(offset);
    }

    /************************************************************************
     * Update
     */
    public void update() {
        if (pendingSeekProgress >= 0f) {
            float p = pendingSeekProgress;
            pendingSeekProgress = -1f;
            applySeek(p);
        }
        progress = PLayActivity.getProgress();
        speed = progress*noteManager.getSpeed()/100; // speed of notes and barlines

        //barLength/scoreLength = scrollLength/SCREEN_WIDTH
        // barLength-scrollLength = the distance scrollBar moves
        // scoreLength-barLength = the distance the notes and barlines move
        scrollBarSpeed = (barLength-scrollLength)*speed/(scoreLength-barLength); // speed of the scroll bar

        // x_component of first barline's position
        // the scroll bar starts to move after the first barline passes the left of the scrore bar
        firstBarLinePos = barLineManager.getBarLines().get(barLineManager.getBarLines().size()-1).startX;

        // x_component of the last barline's position
        lastBarLinePos = barLineManager.getBarLines().get(0).startX;


        startTime = System.currentTimeMillis();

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

    }

    @Override
    public void draw(Canvas canvas) {

        super.draw(canvas);

        canvas.drawColor(Color.WHITE);

            staff.draw(canvas);
            barLineManager.draw(canvas);
            cursor.draw(canvas);
            ledger.draw(canvas);
            noteManager.draw(canvas);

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
        if (midi == null) return;
        byte msg[] = new byte[2];

        msg[0] = (byte) m;
        msg[1] = (byte) p;

        midi.write(msg);
    }

    // Send a midi message

    protected void sendMidi(int m, int n, int v)
    {
        if (midi == null) return;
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
    }

    public void turnOnMetronome(boolean isChecked) {
        metronomeOn = isChecked;
        //thread.setMetronomeOn(isChecked);
        thread.setBeat(beats);
        setMetronomeTempo((int)tempo);
    }

    public Cursor getCursor(){return cursor;}

    public void startPlaying() {
        thread.setBeat(beats);
        setMetronomeTempo((int)tempo);
        thread.setMetronomeOn(true);
        startTime = System.currentTimeMillis();
        playing = true;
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


    public void populateAndReset(InputStream is){

        noteManager = new NoteManager(lineGap/2, baseY, lineGap, barGap, noteGap, is);
        barLineManager = new BarLineManager(barGap, lineGap, (sh/2) - 2*lineGap, Color.BLACK);
        cursor = new Cursor(sw/3, 0, sw/3, sh, 0,Color.GREEN);
        cursorPos = cursor.getCursor().startX;
        ledger = new Ledger(cursorPos , baseY , lineGap);
        //barNum,length,noteHeight,color,baseY,lineGap,barGap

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
}
