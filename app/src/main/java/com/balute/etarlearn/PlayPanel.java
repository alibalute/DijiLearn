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
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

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
    private volatile float scrollLeft;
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
    /** Time of last frame used for note/bar movement delta (so we apply speed * delta, not speed * total elapsed). */
    private long lastMovementTime;
    private long initTime;
    private ArrayList<Long> noteOnStartTime = new ArrayList<>();

    // x_component of cursor's position
    private float cursorPos;

    private int progress;
    private float speed;
    private float scrollBarSpeed;
    private float firstBarLinePos;
    private float lastBarLinePos;

    /** Pending seek (0..1). Applied on panel thread in update(). -1 = none. */
    private volatile float pendingSeekProgress = -1f;
    /** Playback position in ms when paused, so seek bar does not advance. */
    private long pausedPositionMs;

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

    /** Shown once when update() or draw() throws so user sees an error message. */
    private boolean errorToastShown;

    public PlayPanel(Context context, InputStream is, MidiDriver m) {
        super(context);
        if (is == null) {
            throw new IllegalArgumentException("PlayPanel requires a non-null InputStream (song XML)");
        }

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

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        noteToPlay = (noteToPlayIndex >= 0) ? noteManager.getNote(noteToPlayIndex) : null;

        barLineManager.resetX(cursorPos + barGap);
        noteManager.resetX(cursorPos + barGap);

        scrollLeft = barStartX;
        totalMeasure = noteManager.getTotalMeasures();
        scoreLength = totalMeasure * barGap;
        scrollLength = (scoreLength > 0) ? ((sw - barStartX - 16) * barLength) / scoreLength : barLength;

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

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        noteToPlay = (noteToPlayIndex >= 0) ? noteManager.getNote(noteToPlayIndex) : null;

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

        if (thread != null) {
            thread.setRunning(false);
            thread.resetMetronome();
        }

        startTime = System.currentTimeMillis();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width,  int height){

    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        try {
            thread = new MainThread(getHolder(), this, null, null, null, midi);
            thread.setRunning(true);
            thread.start();
        } catch (Throwable t) {
            Log.e(TAG, "surfaceCreated failed", t);
            thread = null;
            if (getContext() instanceof android.app.Activity) {
                ((android.app.Activity) getContext()).runOnUiThread(() ->
                    Toast.makeText(getContext(), "PlayPanel start failed: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()), Toast.LENGTH_LONG).show()
                );
            }
        }
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        try {
            if (thread != null) {
                thread.setRunning(false);
                thread.cancel();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        try {
            if (barLineManager == null) return true;
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (!over && !playing) {
                        java.util.List<Line> lines = barLineManager.getBarLines();
                        if (lines != null && !lines.isEmpty()) {
                            cX = event.getX() - lines.get(lines.size() - 1).startX;
                        }
                        sX = event.getX() - scrollLeft;
                    }
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!over && !playing && event.getX() - cX + scoreLength > timeSigWidth && event.getX() - cX < barStartX + barLength) {
                        barLineManager.resetX(event.getX() - cX);
                        noteManager.resetX(event.getX() - cX);
                        scrollLeft = barLength * (cX - event.getX()) / scoreLength;
                        float range = barLength - scrollLength;
                        if (range > 0)
                            scrollLeft = Math.max(barStartX, Math.min(barStartX + range, scrollLeft));
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    break;
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "onTouchEvent failed", t);
            showErrorToastOnce("Touch error: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()));
            return true;
        }
    }




    /************************************************************************
     * Update
     */
    /** Total duration of the lesson at current tempo (ms). Used so seek bar max = total time. */
    public long getTotalDurationMs() {
        if (scoreLength <= barLength || speed <= 0) return 0;
        return (long) ((scoreLength - barLength) / speed);
    }

    /** Returns current position in the lesson as 0..1 based on playback time, or -1 if not available. */
    public float getSeekProgress() {
        long totalMs = getTotalDurationMs();
        if (totalMs <= 0) return -1f;
        long currentMs = playing ? (System.currentTimeMillis() - startTime) : pausedPositionMs;
        float p = (float) currentMs / totalMs;
        return Math.max(0f, Math.min(1f, p));
    }

    /** Seek to position in the lesson (0..1). Applied on panel thread. */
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
        long totalDurationMs = (scrollDistance > 0 && speed > 0) ? (long) (scrollDistance / speed) : 0;
        startTime = System.currentTimeMillis() - (long) (p * totalDurationMs);
        pausedPositionMs = (long) (p * totalDurationMs);
        lastMovementTime = System.currentTimeMillis();
        int size = noteManager.getNotesSize();
        if (notesPlayed != null && size > 0) {
            noteToPlayIndex = size - 1;
            for (int i = size - 1; i >= 0; i--) {
                Notes n = noteManager.getNote(i);
                if (n.getRectangle() != null && n.getRectangle().left >= cursorPos) {
                    noteToPlayIndex = i;
                    break;
                }
                if (i == 0) noteToPlayIndex = 0;
            }
            noteToPlay = noteManager.getNote(noteToPlayIndex);
            for (int i = noteToPlayIndex + 1; i < size; i++) notesPlayed.set(i, 1);
            for (int i = 0; i <= noteToPlayIndex; i++) notesPlayed.set(i, 0);
        }
    }

    public void update() {
        try {
        if (noteManager == null || barLineManager == null || staff == null || cursor == null || ledger == null) {
            return;
        }
        if (pendingSeekProgress >= 0f) {
            float p = pendingSeekProgress;
            pendingSeekProgress = -1f;
            applySeek(p);
        }
        java.util.List<Line> barLines = barLineManager.getBarLines();
        if (barLines == null || barLines.isEmpty()) {
            return;
        }

       // progress = PLayActivity.getProgress();
        //speed = noteManager.getSpeed(); // speed of notes and barlines

        //barLength/scoreLength = scrollLength/SCREEN_WIDTH
        // barLength-scrollLength = the distance scrollBar moves
        // scoreLength-barLength = the distance the notes and barlines move
        float denom = scoreLength - barLength;
        scrollBarSpeed = (denom != 0 && scoreLength > 0) ? (barLength - scrollLength) * speed / denom : 0f;

        // x_component of first barline's position
        // the scroll bar starts to move after the first barline passes the left of the scrore bar
        firstBarLinePos = barLines.get(barLines.size() - 1).startX;

        // x_component of the last barline's position
        lastBarLinePos = barLines.get(0).startX;

        if (!over && playing) { //playing means play button is pressed
           // metronome(); ///////this is to test if puting metronome here help sounds played in sync
           // Log.i(TAG, "Playing!!!");
            //sending the midi event to play the notes
            if (notesPlayed == null || noteToPlay == null || noteToPlayIndex < 0 || noteToPlayIndex >= noteManager.getNotesSize() || noteToPlayIndex >= notesPlayed.size()) {
                over = true;
                playing = false;
            } else {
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
            if (thread != null) thread.setMetronomeOn(metronomeOn);

            started = true;

            // update scroll position from playback time
            float denomScroll = scoreLength - barLength;
            if (denomScroll > 0 && (barLength - scrollLength) > 0) {
                long elapsed = System.currentTimeMillis() - startTime;
                float progress = (speed * elapsed) / denomScroll;
                progress = Math.max(0f, Math.min(1f, progress));
                scrollLeft = barStartX + progress * (barLength - scrollLength);
            }
            if (lastBarLinePos >= cursorPos) {
                long now = System.currentTimeMillis();
                if (lastMovementTime == 0) lastMovementTime = now;
                float deltaMs = (float) (now - lastMovementTime);
                lastMovementTime = now;
                for (Line ln : barLineManager.getBarLines()) {
                    ln.decrementX(speed * deltaMs);
                }
                for (Notes n : noteManager.getNotes()) {
                    n.decrementX(speed * deltaMs);
                }
            }

            if (!over && !playing) {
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
                lastMovementTime = 0;
            }

            if (!playing) {
                if (thread != null) thread.setMetronomeOn(false);
            }

            }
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
        } catch (Throwable t) {
            Log.e(TAG, "PlayPanel.update() crash", t);
            showErrorToastOnce("PlayPanel update: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()));
        }
    }

    private void showErrorToastOnce(String message) {
        if (errorToastShown) return;
        errorToastShown = true;
        if (getContext() instanceof android.app.Activity) {
            ((android.app.Activity) getContext()).runOnUiThread(() ->
                Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show()
            );
        }
    }

    public static float convertDpToPixel(float dp, Context context){
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        return dp * ((float)metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT);
    }

    @Override
    public void draw(Canvas canvas) {
        try {
        if (canvas == null) return;
        super.draw(canvas);

        canvas.drawColor(Color.WHITE);

        if (staff == null || barLineManager == null || cursor == null || ledger == null || noteManager == null) {
            return;
        }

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
        if (PLayActivity.type != null) {
            rectT.setTypeface(PLayActivity.type);
        }

        staff.draw(canvas);
        barLineManager.draw(canvas);
        cursor.draw(canvas);
        ledger.draw(canvas);
        noteManager.draw(canvas);

        if (playedNotes == null) return;
        for (Notes n: playedNotes) {
            // only draws the notes when they are before time signature and key signature
            // hides the notes when they pass
            if (n.getRectangle() != null && n.getRectangle().left>=timeSigWidth) {
                n.draw(canvas);
            }
        }
        } catch (Throwable t) {
            Log.e(TAG, "PlayPanel.draw() crash", t);
            showErrorToastOnce("PlayPanel draw: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()));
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
        if (thread == null) return;
        thread.setBeat(beats);
        setMetronomeTempo((int)tempo);
        thread.setMetronomeOn(true);
        playing = true;
        startTime = System.currentTimeMillis() - pausedPositionMs;
        lastMovementTime = 0;

        if (!metronomeOn) {
            thread.setMetronomeOn(false);
        }
    }

    public void pausePlaying() {
        if (playing) pausedPositionMs = System.currentTimeMillis() - startTime;
        playing = false;
        lastMovementTime = 0;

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

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        noteToPlay = (noteToPlayIndex >= 0) ? noteManager.getNote(noteToPlayIndex) : null;

        barLineManager.resetX(cursorPos + barGap);
        //noteManager.resetX(cursorPos + barGap);

        scrollLeft = barStartX;
        totalMeasure = noteManager.getTotalMeasures();
        scoreLength = totalMeasure * barGap;
        scrollLength = (scoreLength > 0) ? ((sw-barStartX-16) * barLength) / scoreLength : barLength;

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
