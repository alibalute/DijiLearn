package com.balute.etarlearn;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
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

class GamePanel extends SurfaceView implements SurfaceHolder.Callback, MidiDriver.OnMidiStartListener{

    private String TAG = "Game Panel";
    private MidiDriver midi;

    private Rect r = new Rect();

    public MainThread thread;
    private Context context;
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
    private int sh;
    private int sw ;
    private int lineGap ;
    private int barGap ;
    private int noteGap ;
    private int baseY ;
    private volatile float scrollLeft;
    private float scrollLength;
    private float barStartX;
    private float barLength ;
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
    private boolean wrongNote = false;
    private boolean tooSoon = false;
    private boolean tooLate = false;
    private boolean onTime = false;
    private boolean gameOver = false;
    private boolean metronomeOn = false;
    private boolean drawplayedNote = false;
    private ArrayList<Boolean> NOTE_ON = new ArrayList<>();

    private int notesPlayedBefore = 0;
    private ArrayList<int[]> notesONData = new ArrayList<>();
    private ArrayList<Integer> notesONData2 = new ArrayList<>();
    private ArrayList<Integer> notesOFFData = new ArrayList<>();

    private int score;
    private int maxScore;

    // cX is the distance from event.getX() and the first barline
    float cX;

    // sX is the distance from event.getX() and the scrollLeft
    float sX;


    RectF rectF = new RectF();
    RectF playedNoteRect;
    String[] playedNoteText = new String[2];

    // time variables
    private long startTime;
    private long lastMovementTime;
    private long pausedPositionMs;
    private long initTime;
    private long tapTime;
    private long gameOverTime;
    private long overTime;
    private long tooTime;
    private ArrayList<Long> noteOnStartTime = new ArrayList<>();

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

    public GamePanel(Context context, InputStream is, MidiDriver m) {
        super(context);
        this.context = context;
        this.midi = m;

        // constants
        sh = Constants.SCREEN_HEIGHT;
        sw = Constants.SCREEN_WIDTH;
        lineGap = (sh / 4) / 4;
        barGap = sw/2;
        noteGap = 4;
        baseY = (sh/2) + 2*lineGap;
        barStartX = sw/6;
        barLength = 4*sw/6;

        getHolder().addCallback(this);

        startTime = System.currentTimeMillis();
        initTime = System.currentTimeMillis();

        thread = new MainThread(getHolder(), null, this, null, null,  midi);


        // graphics
        staff = new Staves(0, (sh/2) - 2*lineGap, sw, (sh/2) - 2*lineGap, lineGap, Color.BLACK);
        noteManager = new NoteManager(lineGap/2, baseY, lineGap, barGap, noteGap, is);
        barLineManager = new BarLineManager(barGap, lineGap, (sh/2) - 2*lineGap, Color.BLACK);
        cursor = new Cursor(sw/3, 0, sw/3, sh, 0,Color.GREEN);
        cursorPos = cursor.getCursor().startX;
        ledger = new Ledger(cursorPos , baseY , lineGap);
        //barNum,length,noteHeight,color,baseY,lineGap,barGap

        noteToPlayIndex = noteManager.getNotesSize() - 1;
        noteToPlay = noteManager.getNote(noteToPlayIndex);

        cursorPos = cursor.getCursor().startX;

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

        score = 0;
        if (maxScore <= 0) maxScore = 0;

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

        float px = convertDpToPixel(16f, context);

        playedNoteRect = new RectF(cursorPos, sh - px - lineGap, cursorPos+barGap/4, sh - px);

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
        noteToPlay = noteManager.getNote(noteToPlayIndex);

        for (int i = 0; i < noteManager.getNotesSize(); i++) {
            notesPlayed.set(i,0);
        }

        score = 0;

        over = false;
        stop = false;
        scrollable = false;
        movable = false;
        start = false;
        started = false;
        playing = false;
        noteStop = false;
        tooSoon = false;
        tooLate = false;
        onTime = false;
        gameOver = false;
        NOTE_ON.clear();
        notesONData.clear();
        noteOnStartTime.clear();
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
        thread = new MainThread(getHolder(), null, this, null, null,  midi);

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
                    if (!gameOver && !over) {
                        for (int i = noteManager.getNotesSize() - 1; i >= 0; i -= 1) {
                            Notes n = noteManager.getNote(i);
                            noteNum = n.getNoteNum();

                            if (n.getRectangle() != null) {
                                rectF.set(n.getRectangle().left, n.getRectangle().top - lineGap / 2, n.getRectangle().right, n.getRectangle().bottom + lineGap / 2);
                                if (rectF.contains(event.getX(), event.getY())) {
                                    sendMidi(0x90, noteNum + 12, 63); //note number is added to 12 because of disagreement between note manager xml parser and C4 starndard
                                    tapTime = System.currentTimeMillis();
                                    if (n.getRectangle().left > cursor.getCursor().startX + 50 && notesPlayed.get(i) == 0) { //AT : 50 used to be 16, made it bigger to make it more relaxed
                                        tooSoon = true;
                                        score -= 50;
                                        n.setNoteColor(Color.RED);
                                        notesPlayed.set(i, 1);
                                    } else if (n.getRectangle().left < cursor.getCursor().startX - 50 && notesPlayed.get(i) == 0) { //AT : 50 used to be 16, made it bigger to make it more relaxed
                                        tooLate = true;
                                        score -= 50;
                                        n.setNoteColor(Color.RED);
                                        notesPlayed.set(i, 1);
                                    } else if (notesPlayed.get(i) == 0) {
                                        onTime = true;
                                        score += 100;
                                        n.setNoteColor(Color.GREEN);
                                        notesPlayed.set(i, 1);
                                    }
                                }
                            }
                        }
                    }
                    if (gameOver && System.currentTimeMillis() - gameOverTime >= 2000) {
                        playing = false;
                        stop = false;
                        scrollable = false;
                        movable = false;
                        gameOver = false;
                        NOTE_ON .clear();
                        reset();
                    }

                    if (over && System.currentTimeMillis() - overTime >= 2000) {
                        over = false;
                        stop = false;
                        playing = false;
                        scrollable = false;
                        movable = false;
                        reset();
                    }

                    //if (!start) start = true;
                   // if (!playing) playing = true;
                    break;

                case MotionEvent.ACTION_MOVE:
                    break;

                case MotionEvent.ACTION_UP:
                    if (!gameOver && !over && playing) {
                        for (int i = noteManager.getNotesSize() - 1; i >= 0; i -= 1) {
                            Notes n = noteManager.getNote(i);
                            noteNum = n.getNoteNum();
                            int progress = PLayActivity.getProgress();
                            float speed = progress * noteManager.getSpeed() / 100;
                            if (n.getRectangle() != null && n.getRectangle().contains(event.getX(), event.getY())) {
                                sendMidi(0x80, noteNum, 0);
                                int elapsedTime = (int) (System.currentTimeMillis() - tapTime);
                                if (onTime) {
                                    score += (elapsedTime * speed) * (elapsedTime * speed) / 100;
                                }
                                onTime = false;
                                tooLate = false;
                                tooSoon = false;
                            }
                        }
                    }
                    break;
            }

        return true;
    }


    /** Total duration of the lesson at current tempo (ms). */
    public long getTotalDurationMs() {
        if (scoreLength <= barLength || speed <= 0) return 0;
        return (long) ((scoreLength - barLength) / speed);
    }

    /** Returns current position as 0..1 based on playback time. */
    public float getSeekProgress() {
        long totalMs = getTotalDurationMs();
        if (totalMs <= 0) return -1f;
        long currentMs = (start) ? (System.currentTimeMillis() - startTime) : pausedPositionMs;
        float p = (float) currentMs / totalMs;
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
        long totalDurationMs = (scrollDistance > 0 && speed > 0) ? (long) (scrollDistance / speed) : 0;
        startTime = System.currentTimeMillis() - (long) (p * totalDurationMs);
        pausedPositionMs = (long) (p * totalDurationMs);
        lastMovementTime = System.currentTimeMillis();
        int size = noteManager.getNotesSize();
        noteToPlayIndex = 0;
        for (int i = size - 1; i >= 0; i--) {
            Notes n = noteManager.getNote(i);
            if (n.getRectangle() != null && n.getRectangle().left >= cursorPos) {
                noteToPlayIndex = i;
                break;
            }
            if (i == 0) noteToPlayIndex = 0;
        }
        noteToPlay = noteManager.getNote(noteToPlayIndex);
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
        if (!stop) {
           // progress = PLayActivity.getProgress();
           // speed = progress * noteManager.getSpeed() / 100; // speed of notes and barlines

            //barLength/scoreLength = scrollLength/SCREEN_WIDTH
            // barLength-scrollLength = the distance scrollBar moves
            // scoreLength-barLength = the distance the notes and barlines move
            scrollBarSpeed = (barLength - scrollLength) * speed / (scoreLength - barLength); // speed of the scroll bar

            // x_component of first barline's position
            // the scroll bar starts to move after the first barline passes the left of the scrore bar
            firstBarLinePos = barLineManager.getBarLines().get(barLineManager.getBarLines().size() - 1).startX;

            // x_component of the last barline's position
            lastBarLinePos = barLineManager.getBarLines().get(0).startX;

            // updates the current note
            if (noteToPlay.getRectangle() != null && noteToPlay.getRectangle().right <= cursorPos && noteToPlayIndex > 0) {
                noteToPlayIndex--;
                noteToPlay = noteManager.getNote(noteToPlayIndex);
            }
            // if it is rest
            if (noteToPlay.getRectangle() == null && noteToPlayIndex > 0) {
                noteToPlayIndex--;
                noteToPlay = noteManager.getNote(noteToPlayIndex);
            }

            if (start) {
                if (!over && !stop && !gameOver) {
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
                        barLineManager.decrementX(speed * deltaMs);
                        noteManager.decrementX(speed * deltaMs);
                        for (Notes n : playedNotes) {
                            n.decrementX(speed * deltaMs);
                        }
                    }
                    if (System.currentTimeMillis() - tooTime >= 1000) {
                        wrongNote = onTime = tooLate = tooSoon = false;
                    }

                    for (int i = 0; i < NOTE_ON.size(); i++) {
                        if (NOTE_ON.get(i)) {
                            int elapsedTime = (int) (System.currentTimeMillis() - noteOnStartTime.get(i));
                            float noteLength = speed * elapsedTime;

                            if (onTime) score += (elapsedTime * speed) / 10;

                            if (!playedNotes.isEmpty()) {
                                Notes played = playedNotes.get(i);
                                RectF playedRect = played.getRectangle();
                                played.setLength(noteLength);
                                playedRect.set(playedRect.left, playedRect.top, playedRect.left + noteLength, playedRect.bottom);
                            }
                        }
                    }
                }
            }
            if (!gameOver) {
                for (int i = noteManager.getNotesSize() - 1; i >= 0; i -= 1) {
                    Notes n = noteManager.getNote(i);
                    if (n.getRectangle() != null && n.getRectangle().right < cursor.getCursor().startX && notesPlayed.get(i) == 0) {
                        //gameOver = true;  //AT. no game over to let it go to the end
                        gameOverTime = System.currentTimeMillis();
                        if (score > maxScore) maxScore = score;
                    }
                }
            }

            //*********************************************************

            // when the song is over
            // count for max score
            if (!over && lastBarLinePos <= cursorPos) {
                overTime = System.currentTimeMillis();
                pausedPositionMs = getTotalDurationMs();
                if (score > maxScore) maxScore = score;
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

        float px = convertDpToPixel(16f, getContext());

        Paint paint = new Paint();
        paint.setTextSize(50);
        paint.setColor(Color.DKGRAY);
       // canvas.drawText("Score: " + score, px, sh - px, paint);

        // button paint
        Paint rect = new Paint();
        rect.setColor(Color.LTGRAY);

        // text paint
        Paint rectT = new Paint();
        rectT.setColor(Color.BLACK);
        rectT.setTextSize(40);
        rectT.setTypeface(PLayActivity.type);

        String[] gameOverTexts = {"Gameover!", "Score: " + score, "Max score: " + maxScore, "Tap the screen to start over"};
        String[] overTexts = {"Yay!", "Score: " + score, "Max score: " + maxScore, "Tap the screen to start over"};
        String[] startText = {"Tap the screen to start"};
        String[] tooSooon = {"too soon!"};
        String[] tooLatee = {"too late!"};



            staff.draw(canvas);
            barLineManager.draw(canvas);
            cursor.draw(canvas);
            ledger.draw(canvas);
            noteManager.draw(canvas);

                canvas.drawRect(playedNoteRect, rect);
                if (playedNoteText[0] != null && playedNoteText[1] != null) {

                    rectT.setTextAlign(Paint.Align.LEFT);

                    float w0 = rectT.measureText(playedNoteText[0]);
                    float w1 = rectT.measureText(playedNoteText[1]);

                    Drawable naturalSign = getResources().getDrawable(R.drawable.music_natural_sign);
                    naturalSign.setBounds((int)(playedNoteRect.left + w0), (int)playedNoteRect.top, (int)(playedNoteRect.left +2*w0), (int)playedNoteRect.bottom);

                    if (accidental != null) {
                        if (accidental.equals(natural)) {
                            canvas.drawText(playedNoteText[0], playedNoteRect.left, playedNoteRect.bottom, rectT);
                            naturalSign.draw(canvas);
                            canvas.drawText(playedNoteText[1], playedNoteRect.left + 2 * w0, playedNoteRect.bottom, rectT);

                        } else if (accidental.isEmpty()) {
                            String sub = playedNoteText[0].substring(0, 1);
                            canvas.drawText(sub, playedNoteRect.left, playedNoteRect.bottom, rectT);


                            canvas.drawText(playedNoteText[1], playedNoteRect.left + w0, playedNoteRect.bottom, rectT);
                        }
                    }
                }

                for (Notes n: (ArrayList<Notes>) playedNotes.clone()) {
                    // only draws the notes when they are before time signature and key signature
                    // hides the notes when they pass
                    if (n.getRectangle() != null && n.getRectangle().left>=timeSigWidth) {
                        n.draw(canvas);
                    }
                }

                if (gameOver) {
                    //drawCenterTexts(canvas, paint, gameOverTexts, System.currentTimeMillis() - gameOverTime >= 2000, 3);
                }
                else if (over) {
                    //drawCenterTexts(canvas, paint, overTexts, System.currentTimeMillis() - overTime >= 2000, 3);
                }
                else if (!start) {
                    //drawCenterTexts(canvas, paint, startText, true, 0);
                }
                else if (tooSoon) {
                    drawCenterTexts(canvas, paint, tooSooon, true, 0);
                }
                else if (tooLate) {
                    drawCenterTexts(canvas, paint, tooLatee, true, 0);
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


    /** is called when a NOTE_ON received from etar
     *
     * @param noteNumber: is the note number of the note played by etar
     * @param startT: the start time of the played note.
     *
     */
    public void checkNotesOn(int noteNumber, int vel, int stringNum, int d, long startT) {
      //  System.out.println("String number: " + stringNum);
        NOTE_ON.add(true);
        notesPlayedBefore++; // increment the amount of notes played
        noteOnStartTime.add(0, startT); // add the start time of each note played
        int[] noteData = {noteNumber, vel, stringNum, d};
        notesONData.add(0,noteData);
        int[] noteAttr = getNoteFromNoteNum(noteNumber); //[noteNumber, octaveNumber]
        String noteName = "";
        for (String s: notesNum.keySet()) {
            if (notesNum.get(s) == noteAttr[0]) {
                noteName = s;
            }
        }

        // get the accidental
        accidental = getAccidental(noteName);

        String direction = "";
        if (d == 0) direction = "up";
        else if (d ==1) direction = "down";

            if (!gameOver && !over) {
                // get the note number of the note that should be played
                noteNum = noteToPlay.getNoteNum();

                // set the text for the note played by etar
                playedNoteText[0] = noteName;
                playedNoteText[1] = String.valueOf(noteAttr[1]);

                // start the note played by etar and add it to the arraylist
                float noteLength = 0;
                //noteName,octaveNum,stringNum,fingerNum, measureNum, direction,dynamics,accidentals,effect,startX ,duration, divisions,length,noteHeight,baseY,lineGap, restFlag
                playedNotes.add(0,new Notes(noteName, noteAttr[1], stringNum,0,noteToPlay.getMeasureNum(), fifths, direction, "", "", "", cursorPos - noteLength, 0,0,noteLength, noteToPlay.getNoteHeight() - 4, baseY, lineGap, false));

                if (noteNum == noteNumber) {
                    RectF noteRect = noteToPlay.getRectangle();
                    if (noteRect != null) {
                        if (noteRect.left < cursorPos + 32) {
                            if (noteRect.left > cursorPos + 50 && notesPlayed.get(noteToPlayIndex) == 0) {//AT: 50 used to be 15
                                tooSoon = true;
                                tooTime = System.currentTimeMillis();
                                score -= 50;
                                noteToPlay.setNoteColor(Color.RED);
                                notesPlayed.set(noteToPlayIndex, 1);
                            } else if (noteRect.left < cursorPos - 50 && notesPlayed.get(noteToPlayIndex) == 0) {
                                tooLate = true;
                                tooTime = System.currentTimeMillis();
                                score -= 50;
                                noteToPlay.setNoteColor(Color.RED);
                                notesPlayed.set(noteToPlayIndex, 1);
                            } else if (notesPlayed.get(noteToPlayIndex) == 0) {
                                onTime = true;
                                tooTime = System.currentTimeMillis();
                                score += 100;
                                noteToPlay.setNoteColor(Color.GREEN);
                                notesPlayed.set(noteToPlayIndex, 1);
                            }
                        }
                    }

                } else {
                    wrongNote = true;
                    tooTime = System.currentTimeMillis();
                }
            }
    }



    /**
     * gets called when receives a NOTE_OFF from etar
     * sets NOTE_ON flag to false
     */
    public void checkNoteOff(int eT, int noteNumber) {
      //  System.out.println("note played: " + notesONData.size());
        notesOFFData.add(0, noteNumber);
        for (int i = 0; i < NOTE_ON.size(); i++) {
            if (notesONData.get(i)[0] == noteNumber) {
                NOTE_ON.set(i, false);
                notesPlayedBefore--;
                break;
            }
        }
        if (notesPlayedBefore == 0) NOTE_ON.clear();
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
        playing = true;
        startTime = System.currentTimeMillis();

        if (!metronomeOn) {
            thread.setMetronomeOn(false);
        }

        start = true;
        stop = false;
        startTime = System.currentTimeMillis() - pausedPositionMs;
        lastMovementTime = 0;
    }

    public void pausePlaying() {
        if (start) pausedPositionMs = System.currentTimeMillis() - startTime;
        playing = false;
        stop = true;
        start = false;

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

        score = 0;
        if (maxScore <= 0) maxScore = 0;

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

        float px = convertDpToPixel(16f, context);

        playedNoteRect = new RectF(cursorPos, sh - px - lineGap, cursorPos+barGap/4, sh - px);

        playedNotes = new ArrayList<>();

        fifths = noteManager.getFifths();

        reset();

        setFocusable(true);


    }

}
