package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.HashMap;

/**
 * Created by Amehty on 2017-05-17.
 */

public class Notes implements LearnObject {

    private String noteName;
    private int noteNum;
    private int octaveNum;
    private int stringNum;
    private int fingerNum;
    private int measureNum;
    private int fifths;
    private String direction;
    private String dynamics;
    private String accidentals;
    private String effect;
    private RectF rectangle;
    private RectF rectangle2;
    private float bottom;
    private int color;
    private float length;
    private float startX; //this will update by time
    private float originalX; //this will remain constant. it is given to note at the very begining
    private int duration;
    private int divisions;
    private float noteHeight;
    private float barNum; //0,1,2,3,4
    private float baseY;
    private float lineGap;
    private Line ledger;
    private boolean rest;
    private Paint note = new Paint();

    private HashMap<Integer, Integer> fingeringColors = new HashMap<Integer, Integer>();
    int cyan = Color.CYAN;
    int blue = Color.BLUE;
    int magenta = Color.MAGENTA;
    int yellow = Color.YELLOW;
    int gray = Color.GRAY;

    private HashMap<String, Integer> notesNum = new HashMap<>();

    //adds the colors with the finger numbers to the map
    public void populateFingeringColors() {
        fingeringColors.put(1, cyan);
        fingeringColors.put(2, blue);
        fingeringColors.put(3, magenta);
        fingeringColors.put(4, yellow);
        fingeringColors.put(5, gray);
    }

    public void populateNotesNum() {
        notesNum.put("C", 0);
        notesNum.put("C#", 1);
        notesNum.put("Db", 1);
        notesNum.put("D", 2);
        notesNum.put("D#", 3);
        notesNum.put("Eb", 3);
        notesNum.put("E", 4);
        notesNum.put("F", 5);
        notesNum.put("F#", 6);
        notesNum.put("Gb", 6);
        notesNum.put("G", 7);
        notesNum.put("G#", 8);
        notesNum.put("Ab", 8);
        notesNum.put("A", 9);
        notesNum.put("A#", 10);
        notesNum.put("Bb", 10);
        notesNum.put("B", 11);

    }

    //sets note length
    public void setLength(float l) {
        this.length = l;
    }

    //sets the color base on fingering
    public void setColor(int fingerNum) {
        populateFingeringColors();
        this.fingerNum = fingerNum;
        if (fingerNum != 0) this.color = fingeringColors.get(fingerNum);
        else this.color = Color.BLACK;
        note.setColor(color);
    }

    //sets the notes number based on notes name and octave
    public int setNotesNum(String noteName, int octave, String accidental) {
        int tempNoteNumber = 0;
        populateNotesNum();
        if (!rest) {
            if (fifths > 0) {
                for (int i = 0; i < fifths; i++) {
                    String c = String.valueOf(Constants.sharps[i]);
                    if (noteName.equals(c))
                        tempNoteNumber = Constants.NOTE_NUMBERS[octave][notesNum.get(noteName.concat("#"))];
                    else
                        tempNoteNumber = Constants.NOTE_NUMBERS[octave][notesNum.get(noteName)];

                }

            } else if (fifths < 0) {
                for (int i = 0; i < Math.abs(fifths); i++) {
                    String c = String.valueOf(Constants.flats[i]);
                    if (noteName.equals(c))
                        tempNoteNumber = Constants.NOTE_NUMBERS[octave][notesNum.get(noteName.concat("b"))];
                    else
                        tempNoteNumber = Constants.NOTE_NUMBERS[octave][notesNum.get(noteName)];

                }

            } else
                tempNoteNumber = Constants.NOTE_NUMBERS[octave][notesNum.get(noteName)];

            switch (accidentals) {
                case "#":
                    tempNoteNumber++;
                    break;
                case "b":
                    tempNoteNumber--;
                case "nat":
                    break;

            }
            return tempNoteNumber;

        } else return -1;
    }


    // changes the color of the note
    public void setNoteColor(int color) {
        note.setColor(color);
    }

    // resets the color of the notes to the original color (color is for fingering)
    public void resetNoteColor() {
        note.setColor(this.color);
    }

    // sets the note name
    public void setNoteName(String noteName) {
        if (noteName != null) {
            this.noteName = noteName;
            this.barNum = setBarNum(noteName, octaveNum);
            this.noteNum = setNotesNum(noteName, octaveNum, null);
            bottom = baseY - (barNum * lineGap) + (noteHeight / 2);
            rectangle.set(rectangle.left, bottom - noteHeight, rectangle.right, bottom);
        }
    }

    // sets the octave
    public void setOctaveNum(int octave) {
        this.octaveNum = octave;
        this.barNum = setBarNum(noteName, octave);
        this.noteNum = setNotesNum(noteName, octave, null);
        bottom = baseY - (barNum * lineGap) + (noteHeight / 2);
        rectangle.set(rectangle.left, bottom - noteHeight, rectangle.right, bottom);
    }

    // gets notes height
    public float getNoteHeight() {
        return noteHeight;
    }

    //gets measure number
    public int getMeasureNum() {
        return measureNum;
    }

    //gets finger number
    public int getFingerNum() {
        return fingerNum;
    }

    // gets the note number
    public int getNoteNum() {
        return noteNum;
    }

    // gets the note name
    public String getNoteName() {
        return noteName;
    }

    // gets the octave number
    public int getOctaveNum() {
        return octaveNum;
    }

    // gets the note rectangle if it is not rest
    public RectF getRectangle() {
        if (!rest) return rectangle;
        else return null;
    }

    // gets divisions
    public int getDivisions() {
        return divisions;
    }

    // gets duration
    public int getDuration() {
        return duration;
    }


    // gets the length of the note
    public float getLength() {
        return length;
    }

    //returns the starting point of the note rectangle
    public float getStartX() {
        return startX;
    }

    // increments the x position of the notes
    public void incrementX(float x) {
        startX += x;
        rectangle.left += x;
        rectangle.right += x;
        rectangle2.left += x;
        rectangle2.right += x;
        if (barNum == (int) barNum && (barNum < 0 || barNum > 4)) {
            ledger.incrementX(x);
        }
    }

    // decrements the x_position of the notes
    public void decrementX(float x) {
        startX -= x;
        rectangle.left -= x;
        rectangle.right -= x;
        rectangle2.left -= x;
        rectangle2.right -= x;
        if (barNum == (int) barNum && (barNum < 0 || barNum > 4)) {
            ledger.decrementX(x);
        }
    }

//    // updates the x_position of the notes
//    public void updateX(float x) {
//        startX = x;
//        rectangle.set(x, rectangle.top, x+rectangle.width(), rectangle.bottom);
//        rectangle2.set(x, rectangle2.top, x+rectangle2.width(), rectangle2.bottom);
//        if (ledger != null) {
//            ledger.updateX(x);
//        }
//    }

    // updates the x_position of the notes relative to its original x
    public void resetX(float x) {
        startX = originalX + x;
        rectangle.set(startX, rectangle.top, startX + rectangle.width(), rectangle.bottom);
        rectangle2.set(startX, rectangle2.top, startX + rectangle2.width(), rectangle2.bottom);
//        if (ledger != null) {
//            ledger.updateX(startX);
//        }
    }

    // finding the line where the note should be on according to the note name and octave
    public float setBarNum(String noteName, int octaveNum) {
        if (noteName.equals("C")) {
            if (octaveNum == 3) barNum = -4.5f;
            if (octaveNum == 4) barNum = -1f;
            if (octaveNum == 5) barNum = 2.5f;
        }

        if (noteName.equals("D")) {
            if (octaveNum == 3) barNum = -4.0f;
            if (octaveNum == 4) barNum = -0.5f;
            if (octaveNum == 5) barNum = 3f;
        }
        if (noteName.equals("E")) {
            if (octaveNum == 3) barNum = -3.5f;
            if (octaveNum == 4) barNum = 0f;
            if (octaveNum == 5) barNum = 3.5f;
        }
        if (noteName.equals("F")) {
            if (octaveNum == 3) barNum = -3.0f;
            if (octaveNum == 4) barNum = 0.5f;
            if (octaveNum == 5) barNum = 4f;
        }

        if (noteName.equals("G")) {
            if (octaveNum == 3) barNum = -2.5f;
            if (octaveNum == 4) barNum = 1f;
            if (octaveNum == 5) barNum = 4.5f;
        }

        if (noteName.equals("A")) {
            if (octaveNum == 3) barNum = -2.0f;
            if (octaveNum == 4) barNum = 1.5f;
            if (octaveNum == 5) barNum = 5f;
        }

        if (noteName.equals("B")) {
            if (octaveNum == 3) barNum = -1.5f;
            if (octaveNum == 4) barNum = 2f;
            if (octaveNum == 5) barNum = 5.5f;
        }

        return barNum;
    }

    // Class constructor
    //noteName, octaveNum,stringNum,fingerNum, measureNum, direction,dynamics,accidentals,effect,startX ,startY,length,noteHeight,color,baseY
    public Notes(String noteName, int octaveNum, int stringNum, int fingerNum, int measureNum, int fifths, String direction, String dynamics, String accidentals, String effect, float startX, int duration, int divisions, float length, float noteHeight, float baseY, float lineGap, boolean rest) {
        this.noteName = noteName;
        this.octaveNum = octaveNum;
        this.stringNum = stringNum;
        this.fingerNum = fingerNum;
        this.measureNum = measureNum;
        this.direction = direction;
        this.dynamics = dynamics;
        this.accidentals = accidentals;
        this.effect = effect;
        this.length = length;
        this.startX = startX;
        this.originalX = startX; //originalX won't change anymore. it shows position of the note relative to the first note, where is at zero.
        this.noteHeight = noteHeight;
        this.baseY = baseY;
        //this.barNum = barNum;
        this.lineGap = lineGap;
        this.rest = rest;

        this.fifths = fifths;

        this.duration = duration;
        this.divisions = divisions;

        setColor(fingerNum);

        this.barNum = setBarNum(noteName, octaveNum);
        this.noteNum = setNotesNum(noteName, octaveNum, accidentals);

        bottom = baseY - (barNum * lineGap) + (noteHeight / 2);
        //l,t,r,b
        rectangle = new RectF(startX, bottom - noteHeight, startX + length, bottom);
        rectangle2 = new RectF(startX, baseY + 2 * lineGap, startX + length, baseY + noteHeight + 2 * lineGap);

        if (barNum == (int) barNum && (barNum < 0 || barNum > 4)) {
            ledger = new Line(startX - 8, baseY - (barNum * lineGap), startX + length + 8, baseY - (barNum * lineGap), Color.BLACK);
        }

    }


    @Override
    public void draw(Canvas canvas) {

        Paint rect2 = new Paint();
        rect2.setColor(Color.WHITE);
        rect2.setStyle(Paint.Style.FILL);

        Paint paint2 = new Paint();
        paint2.setColor(Color.WHITE);
        paint2.setTextSize(25);
        paint2.setTextAlign(Paint.Align.RIGHT);
        //paint.getTextBounds(noteName, 0, noteName.length(), rectangle);

        Paint strNumPaint = new Paint();
        strNumPaint.setColor(Color.BLACK);
        strNumPaint.setTextSize(lineGap);
        strNumPaint.setStrokeWidth(10);


        float w1 = (length - paint2.measureText(noteName)) / 2;
        float w2 = (length - strNumPaint.measureText(noteName + " " + fingerNum)) / 2;
        float textSize1 = paint2.getTextSize();
        float textSize2 = strNumPaint.getTextSize();
        float space1 = (noteHeight - paint2.measureText(noteName)) / 2;
        float space2 = (noteHeight - textSize2) / 2;

        if (!rest) {
            canvas.drawRoundRect(rectangle, 30, 30, note);
            // canvas.drawRect(rectangle2, rect2);

            if (fingerNum != 0)
                canvas.drawText(String.valueOf(fingerNum) + accidentals, rectangle.right - w1, rectangle.bottom - space1, paint2);

            if (!dynamics.isEmpty() && stringNum != 0)
                canvas.drawText(dynamics + " " + stringNum, rectangle2.right - length, rectangle2.bottom - space2, strNumPaint);

//            if (ledger != null) {
//                ledger.draw(canvas);
//            }

            if (accidentals != null)
                switch (accidentals) {
                    case "#":
                        canvas.drawText("#", rectangle.left + lineGap / 4, (rectangle.top - lineGap / 16), strNumPaint);
                        break;
                    case "b":
                        canvas.drawText("b", rectangle.left + lineGap / 4, (rectangle.top - lineGap / 16), strNumPaint);
                        break;
                    case "nat":
                        canvas.drawText("N", rectangle.left + lineGap / 4, rectangle.top - lineGap / 16, strNumPaint);
                        break;

                }

        }
    }


    @Override

    // updates the notes with the given speed
    public void update(float s, long startTime) {
        float elapsedTime = (float) (System.currentTimeMillis() - startTime);
        decrementX(s * elapsedTime );
    }
}
