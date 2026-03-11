package com.balute.etarlearn;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.ParcelFileDescriptor;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.FileDescriptor;
import java.io.InputStream;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Created by Amehty on 2017-05-18.
 */

public class NoteManager {

    private String TAG = "Note Manager: ";

    private static ArrayList<Notes> notes;
    private String noteName;
    private int octaveNum;
    private int stringNum;
    private int fingerNum;
    private int measureNum;
    private int duration;
    private int divisions;
    private float length;
    private float default_x;
    private float prev_default_x;
    private int noteHeight;
    private double barNum; //0,0.5,1,1.5,2,2.5,3,3.5,4
    private int baseY;
    private int lineGap;
    private int barGap;
    private int noteGap;
    private static int totalMeasures;
    public static float timeSigWidth;
    private int totalDecrement;

    private char[] sharps = "FCGDAE".toCharArray();
    private char[] flats = "BEADGC".toCharArray();

    private String accidentals = "";
    private String natural = "\u266E";
    private String flat = "\u266D";
    private String sharp = "\u266F";


    // private long startTime;
    private long initTime;

    public static int beats;
    private int beatType;
    private static float tempo;
    private float tempoPerMillis;
    private float speed;

    private KeySignature keySignature;
    private int fifths;
    private String mode;


    public float getSpeed() {
        return speed;
    }

    public static float getTempo() {
        return tempo;
    }

    public void setTempo(int tempo) {
        this.tempo = tempo;
        this.speed = barGap * tempo / (beats * 60000);
    }


    public Notes getNote(int i) {
        return notes.get(i);
    }

    public static int getNotesSize() {
        return notes.size();
    }

    public static int getTotalMeasures() {
        return totalMeasures;
    }

    public int getTotalDecrement() {
        return totalDecrement;
    }

    public void setTotalDecrement(int value) {
        totalDecrement = value;
    }

    public int getFingerNum() {
        return fingerNum;
    }

    public int getFifths() {
        return fifths;
    }


    public static ArrayList<Notes> getNotes() {
        return notes;
    }

    public NoteManager(int noteHeight, int baseY, int lineGap, int barGap, int noteGap, InputStream is) {

        this.noteHeight = noteHeight;
        this.baseY = baseY;
        this.lineGap = lineGap;
        this.barGap = barGap;
        this.noteGap = noteGap;
        this.default_x = -1;
        this.prev_default_x = -1;

        // notes = new ArrayList<>();
        totalDecrement = 0;

        populateNotes(is);
    }

    // parsing the xml file (the inputStream) and adding the notes data to the notes array
    public void populateNotes(InputStream is) {
        int currX = 0;//Constants.SCREEN_WIDTH;

        notes = new ArrayList<>();


        try {

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(is);
            Element element = doc.getDocumentElement();
            element.normalize();

            // Use only the first part's measures when score has multiple parts (e.g. Faryad, Ayriliq)
            NodeList measures;
            NodeList parts = doc.getElementsByTagName("part");
            if (parts.getLength() > 0) {
                measures = ((Element) parts.item(0)).getElementsByTagName("measure");
            } else {
                measures = doc.getElementsByTagName("measure");
            }

            totalMeasures = measures.getLength(); // number of total measures
            //System.out.println("Measures: " + totalMeasures);

            for (int i = 0; i < totalMeasures; i++) {
                Node measure = measures.item(i);
                if (measure.getNodeType() == Node.ELEMENT_NODE) {
                    Element measureElem = (Element) measure;
                    measureNum = Integer.parseInt(measureElem.getAttribute("number"));
                    //System.out.println("Measure Number: " + measureNum);

                    NodeList direction = measureElem.getElementsByTagName("direction");
                    NodeList notesNode = measureElem.getElementsByTagName("note");
                    NodeList attributes = measureElem.getElementsByTagName("attributes");

                    if (direction.getLength() != 0) {
                        Node directionNode = direction.item(0);
                        if (directionNode.getNodeType() == Node.ELEMENT_NODE) {
                            Element directionElem = (Element) directionNode;
                            NodeList soundList = directionElem.getElementsByTagName("sound");
                            if (soundList.getLength() != 0) {
                                Node soundNode = soundList.item(0);
                                if (soundNode != null && soundNode.getNodeType() == Node.ELEMENT_NODE) {
                                    Element sound = (Element) soundNode;
                                    String tempoAttr = sound.getAttribute("tempo");
                                    if (tempoAttr != null && !tempoAttr.isEmpty()) {
                                        tempo = Float.parseFloat(tempoAttr);
                                        tempoPerMillis = tempo / 60000.0f;
                                    }
                                }
                            }
                            if (tempoPerMillis == 0) {
                                tempo = 60.0f;
                                tempoPerMillis = tempo / 60000.0f;
                            }
                        }
                    }
                    if (tempoPerMillis == 0) {
                        tempo = 60.0f;
                        tempoPerMillis = tempo / 60000.0f;
                    }

                    if (attributes.getLength() != 0) {
                        Node attributesNode = attributes.item(0);
                        if (attributesNode.getNodeType() == Node.ELEMENT_NODE) {
                            Element attrElem = (Element) attributesNode;
                            if (getValue("divisions", attrElem) != null)
                                divisions = Integer.parseInt(getValue("divisions", attrElem));
                            //System.out.println("divisions: " + divisions);

                            NodeList key = attrElem.getElementsByTagName("key");
                            NodeList time = measureElem.getElementsByTagName("time");

                            if (key.getLength() != 0) {
                                Node keyNode = key.item(0);
                                if (keyNode.getNodeType() == Node.ELEMENT_NODE) {
                                    Element keyElem = (Element) keyNode;
                                    fifths = Integer.parseInt(getValue("fifths", keyElem)); //key signature based on circle of fifths 0 for c major, 1 for g major -1 for fa major and so on

                                    mode = getValue("mode", keyElem);
                                    if (mode == null || mode.isEmpty()) mode = "major";
                                }
                            }

                            if (time.getLength() != 0) {
                                Node timeNode = time.item(0);
                                if (timeNode.getNodeType() == Node.ELEMENT_NODE) {
                                    Element timeElem = (Element) timeNode;
                                    beats = Integer.parseInt(getValue("beats", timeElem));
                                    beatType = Integer.parseInt(getValue("beat-type", timeElem));
                                    //System.out.println("beats/beat type: " + beats + " / " + beatType);
                                }
                            }

                            // barGap is a distance of a measure and the time that one measure gets played is number of beats * (60000 millis / tempo)
                            this.speed = barGap * tempo / (beats * 60000);
                        }
                    }

                    //System.out.println("Notes: " + notesNode.getLength());
                    for (int j = 0; j < notesNode.getLength(); j++) {
                        boolean restFlag = false;
                        //System.out.println("note " + j);
                        Node note = notesNode.item(j);

                        if (note.getNodeType() == Node.ELEMENT_NODE) {

                            Element noteElem = (Element) note;
                            String s = noteElem.getAttribute("default-x");
                            if (s != null && !s.isEmpty()) {
                                default_x = Float.parseFloat(s);
                            } else {
                                // No default-x (e.g. MusicXML from Harmony Assistant): use currX so note order and chord detection work
                                default_x = currX;
                            }

                            duration = Integer.parseInt(getValue("duration", noteElem));


                            //The duration element is an integer that represents a note’s duration in terms of divisions per quarter note.
                            length = (((float) duration / (float) divisions) * ((float) barGap / (float) beats) * ((float) beatType / 4.0f));//
                            // noteGap;

                            NodeList pitch = noteElem.getElementsByTagName("pitch");
                            NodeList rest = noteElem.getElementsByTagName("rest");
                            NodeList notations = noteElem.getElementsByTagName("notations");
                            NodeList accidental = noteElem.getElementsByTagName("accidental");

                            if (accidental.getLength() != 0) {
                                Node accidentalNode = accidental.item(0);
                                if (accidentalNode.getTextContent().equals("sharp"))
                                    accidentals = "#";
                                if (accidentalNode.getTextContent().equals("flat"))
                                    accidentals = "b";
                                if (accidentalNode.getTextContent().equals("natural"))
                                    accidentals = "nat";
                            } else accidentals = "";

                            if (notations.getLength() != 0) {
                                Node notationsNode = notations.item(0);
                                if (notationsNode.getNodeType() == Node.ELEMENT_NODE) {
                                    Element notationsElem = (Element) notationsNode;
                                    NodeList technical = notationsElem.getElementsByTagName("technical");
                                    if (technical.getLength() != 0) {
                                        Node technicalNode = technical.item(0);
                                        if (technicalNode.getNodeType() == Node.ELEMENT_NODE) {
                                            Element technicalElem = (Element) technicalNode;
                                            fingerNum = Integer.parseInt(getValue("fingering", technicalElem));
                                        }
                                    } else fingerNum = 0; //if there is no fingering data
                                }
                            }


                            if (pitch.getLength() != 0) {
                                Node pitchNode = pitch.item(0);
                                if (pitchNode.getNodeType() == Node.ELEMENT_NODE) {
                                    Element pitchElem = (Element) pitchNode;
                                    noteName = getValue("step", pitchElem);
                                    octaveNum = Integer.parseInt(getValue("octave", pitchElem));
                                    //System.out.println("step: " + noteName + " octave: " + octaveNum );
                                }

                                //if the x position of the note in the xml is the same as the previous note, we are having a chord, so the currX should be decreased to fall over the previous note
                                if (default_x == prev_default_x)
                                    currX -= length;
                                //noteName,octaveNum,stringNum,fingerNum, measureNum, fifths, direction,dynamics,accidentals,effect,startX ,duration, divisions,length,noteHeight,baseY,lineGap, restFlag
                                notes.add(0, new Notes(noteName, octaveNum, 2, fingerNum, measureNum, fifths, "up", "", accidentals, "", currX, duration, divisions, length, noteHeight, baseY, lineGap, restFlag));
                                currX += length;


                                prev_default_x = default_x;
                            }

                            if (rest.getLength() != 0) {
                                Node restNode = rest.item(0);
                                if (restNode.getNodeType() == Node.ELEMENT_NODE) {
                                    restFlag = true;
                                }
                                // First note may be a rest (no pitch yet); use defaults so KeySignature/display don't fail
                                String restNoteName = (noteName != null) ? noteName : "C";
                                int restOctave = (noteName != null) ? octaveNum : 4;
                                //noteName,octaveNum,stringNum,fingerNum, measureNum, fifths, direction,dynamics,accidentals,effect,startX ,duration, divisions,length,noteHeight,baseY,lineGap, restFlag
                                notes.add(0, new Notes(restNoteName, restOctave, 2, fingerNum, measureNum, fifths, "up", "", accidentals, "", currX, duration, divisions, length, noteHeight, baseY, lineGap, restFlag));
                                //if the x position of the note in the xml is the same as the previous note, we are having a chord, so the total x should not increase

                                currX += length;// + noteGap;

                            }

                            //the first note goes to initial currx = 0


                        }
                    }
                }
            }

            keySignature = new KeySignature(fifths, mode, lineGap, baseY); //drawing the key signature

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // getting the value of a tag from an element in the xml file
    private static String getValue(String tag, Element element) {
        NodeList tagNodeList = element.getElementsByTagName(tag);
        if (tagNodeList.getLength() != 0)
            return element.getElementsByTagName(tag).item(0).getTextContent();
        else
            return null;
    }

    // resets all the notes to their original location plus the value of x, and reset the colors
    public void resetX(float x) {

        for (Notes n : notes) {
            n.resetX(x);
            n.resetNoteColor();
        }
    }

//    // resets the notes
//    public void reset() {
//        float currX = Constants.SCREEN_WIDTH;
//        for (int i = notes.size()-1 ; i >= 0; i -= 1) {
//            Notes n = notes.get(i);
//            n.updateX(currX);
//            n.resetNoteColor();
//            currX += n.getLength() + noteGap;
//        }
//    }

//    //updates the x_pos of each note
//    public void updateX(float x) {
//
//        //put the first note at x, and change other notes accordingly
//
//        Notes prevNote = notes.get(0); //initialize prevNote with last note
//        for (int i = notes.size()-1 ; i >= 0; i -= 1) {
//            Notes currentNote = notes.get(i);
//            if (currentNote.getRectangle().left != prevNote.getRectangle().left) //if
//                currentNote.updateX(x);
//
//                x += currentNote.getLength();// + noteGap;
//        }
//    }

    //increments the X_pos of each note
    public void incrementX(float x) {
        for (Notes n : notes) {
            n.incrementX(x);
        }
    }

    //decrements the X_pos of each note
    public void decrementX(float x) {
        for (Notes n : notes) {
            n.decrementX(x);
        }
    }

    // updates the notes with the given speed
    public void update(float s, long startTime) { //s is speed
        float elapsedTime = (float) (System.currentTimeMillis() - startTime);
        ////System.out.println(TAG + "elapsed time float: " + elapsedTime + " elapsed time long " + (System.currentTimeMillis() - startTime));
        for (Notes n : notes) {
            n.update(s, startTime);
        }


        keySignature.update(s, startTime);
    }

    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setTextSize(2.5f * lineGap);
        paint.setTextAlign(Paint.Align.LEFT);

        // Draw time signature first (before key signature)
        float timeSigLeft = 0f;
        float timeSigOnlyWidth = Math.max(paint.measureText(String.valueOf(beats)), paint.measureText(String.valueOf(beatType))) + 4f;
        canvas.drawText(String.valueOf(beatType), timeSigLeft, baseY, paint);
        canvas.drawText(String.valueOf(beats), timeSigLeft, baseY - (2 * lineGap), paint);

        keySignature.setDrawOffsetX(timeSigOnlyWidth);
        keySignature.draw(canvas);
        timeSigWidth = keySignature.getKeySpace();

        for (Notes n : notes) {
            // only draws the notes when they are before time signature and key signature
            // hides the notes when they pass
            if (n.getRectangle() != null && n.getRectangle().left >= timeSigWidth) {
                n.draw(canvas);
            }
        }
    }
}
