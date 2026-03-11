package com.balute.etarlearn;

import android.util.Xml;

import org.xmlpull.v1.XmlSerializer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Created by Amehty on 2017-06-02.
 */

public class XMLWriter {

    private int totalMeasures;
    private int totalNotes;

    public XMLWriter(ArrayList<Notes> notes, FileOutputStream fos) throws IOException {

        XmlSerializer serializer = Xml.newSerializer();

        serializer.setOutput(fos, "UTF-8");
        serializer.startDocument("<?xml", true);
        serializer.setFeature("http://xmlpull.org/v1/doc/features.html#indent-output", true);

        totalMeasures = NoteManager.getTotalMeasures();
        totalNotes = NoteManager.getNotesSize();

        for (int i = 0; i < totalMeasures; i++) {
            serializer.startTag(null, "measure");
            serializer.attribute(null, "number", String.valueOf(i+1));

            serializer.startTag(null, "pitch");

          /*  for (int j = totalNotes-1; j>=0; j--) {
                serializer.startTag(null, "step");
                Notes n = notes.get(j);
                if (n.getMeasureNum() == i+1) {
                    serializer.text(n.getNoteName());
                }
                serializer.endTag(null, "step");
                serializer.startTag(null, "octave");
                if (n.getMeasureNum() == i+1) {
                    serializer.text(String.valueOf(n.getOctaveNum()));
                }
                serializer.endTag(null, "octave");
            }*/
            serializer.endTag(null, "pitch");

            serializer.endTag(null, "measure");
        }
        serializer.endDocument();

        serializer.flush();

    }
}
