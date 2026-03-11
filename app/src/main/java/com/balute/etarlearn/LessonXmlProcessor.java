package com.balute.etarlearn;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

/**
 * Processes MusicXML from external sources (e.g. computer/file picker) so the app's
 * parser can read it: ensures time signature, tempo in direction, and strips
 * problematic content.
 */
public final class LessonXmlProcessor {

    /** Remove processing instructions except <?xml ... ?> so DOM parser doesn't choke. */
    private static final Pattern PI_PATTERN = Pattern.compile("<\\?(?!xml\\s)[^?]*\\?>", Pattern.DOTALL);

    private LessonXmlProcessor() {}

    /**
     * Reads XML from the input stream, normalizes it for the app's NoteManager/parser,
     * and writes the result to the output stream. If processing fails, returns false
     * and the caller can fall back to copying raw.
     *
     * @param in  XML input (e.g. from ContentResolver.openInputStream(uri))
     * @param out where to write the processed XML
     * @return true if processing succeeded, false if parse or write failed
     */
    public static boolean processAndWrite(InputStream in, OutputStream out) {
        try {
            byte[] raw = readAll(in);
            String cleaned = stripProcessingInstructions(new String(raw, StandardCharsets.UTF_8));
            Document doc = parse(cleaned);
            if (doc == null) return false;
            normalizeForApp(doc);
            String result = serialize(doc);
            if (result == null) return false;
            out.write(result.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Process XML from input stream and return as a new input stream, or null on failure.
     */
    public static InputStream processToInputStream(InputStream in) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (!processAndWrite(in, out)) return null;
        return new ByteArrayInputStream(out.toByteArray());
    }

    private static byte[] readAll(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = in.read(b)) > 0) buf.write(b, 0, n);
        return buf.toByteArray();
    }

    private static String stripProcessingInstructions(String xml) {
        return PI_PATTERN.matcher(xml).replaceAll("");
    }

    private static Document parse(String xml) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            return b.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Normalize document so the app's parser can read it: single part, time, tempo,
     * key mode, and strip problematic content.
     */
    private static void normalizeForApp(Document doc) {
        Element root = doc.getDocumentElement();
        if (root == null || !"score-partwise".equals(root.getNodeName())) return;

        // Keep only first part so parser sees one coherent score (Ayriliq, Faryad have multiple parts)
        ensureSinglePart(doc, root);

        NodeList measures = doc.getElementsByTagName("measure");
        if (measures.getLength() == 0) return;
        Element firstMeasure = (Element) measures.item(0);

        // Ensure key has mode (e.g. Faryad has fifths but no mode; KeySignature needs it)
        ensureKeyHasMode(doc, firstMeasure);

        // Ensure tempo is inside direction; add sound from metronome per-minute if needed (e.g. Ayriliq)
        ensureTempoInDirection(doc, firstMeasure);
        ensureTempoFromMetronome(doc, firstMeasure);

        // Ensure first measure has time (beats, beat-type) so speed isn't 0
        ensureTimeInFirstMeasure(doc, firstMeasure);

        removeCancelAndStaffDetailsInFirstAttributes(firstMeasure);
    }

    /** Keep only the first part and first score-part so the app parses one part. */
    private static void ensureSinglePart(Document doc, Element root) {
        NodeList parts = root.getElementsByTagName("part");
        for (int i = parts.getLength() - 1; i >= 1; i--) {
            Node part = parts.item(i);
            part.getParentNode().removeChild(part);
        }
        NodeList partLists = root.getElementsByTagName("part-list");
        for (int k = 0; k < partLists.getLength(); k++) {
            Element list = (Element) partLists.item(k);
            NodeList scoreParts = list.getElementsByTagName("score-part");
            for (int i = scoreParts.getLength() - 1; i >= 1; i--) {
                Node sp = scoreParts.item(i);
                sp.getParentNode().removeChild(sp);
            }
            NodeList partGroups = list.getElementsByTagName("part-group");
            for (int i = partGroups.getLength() - 1; i >= 0; i--) {
                list.removeChild(partGroups.item(i));
            }
        }
    }

    /** Add <mode>major</mode> to first key if missing (e.g. Faryad, MusicXML 3.1). */
    private static void ensureKeyHasMode(Document doc, Element firstMeasure) {
        NodeList attrs = firstMeasure.getElementsByTagName("attributes");
        if (attrs.getLength() == 0) return;
        Element attr = (Element) attrs.item(0);
        NodeList keys = attr.getElementsByTagName("key");
        if (keys.getLength() == 0) return;
        Element key = (Element) keys.item(0);
        if (key.getElementsByTagName("mode").getLength() > 0) return;
        Element mode = doc.createElement("mode");
        mode.setTextContent("major");
        key.appendChild(mode);
    }

    /** If first measure has direction with metronome per-minute but no sound, add <sound tempo="..."/>. */
    private static void ensureTempoFromMetronome(Document doc, Element firstMeasure) {
        NodeList directions = firstMeasure.getElementsByTagName("direction");
        for (int d = 0; d < directions.getLength(); d++) {
            Node dirNode = directions.item(d);
            if (dirNode.getNodeType() != Node.ELEMENT_NODE) continue;
            Element dir = (Element) dirNode;
            if (dir.getElementsByTagName("sound").getLength() > 0) return; // already has sound
            NodeList perMinute = dir.getElementsByTagName("per-minute");
            if (perMinute.getLength() == 0) continue;
            String text = perMinute.item(0).getTextContent();
            if (text == null || text.trim().isEmpty()) continue;
            try {
                int tempo = (int) Float.parseFloat(text.trim());
                Element sound = doc.createElement("sound");
                sound.setAttribute("tempo", String.valueOf(tempo));
                dir.appendChild(sound);
                return;
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static void ensureTempoInDirection(Document doc, Element firstMeasure) {
        NodeList sounds = firstMeasure.getElementsByTagName("sound");
        for (int i = 0; i < sounds.getLength(); i++) {
            Node soundNode = sounds.item(i);
            if (soundNode.getNodeType() != Node.ELEMENT_NODE) continue;
            Element sound = (Element) soundNode;
            String tempo = sound.getAttribute("tempo");
            if (tempo == null || tempo.isEmpty()) continue;
            Node parent = sound.getParentNode();
            if (parent != null && "direction".equals(parent.getNodeName())) continue; // already in direction
            // Wrap this sound in a direction
            Element direction = doc.createElement("direction");
            Element directionType = doc.createElement("direction-type");
            direction.appendChild(directionType);
            direction.appendChild(sound.cloneNode(true));
            firstMeasure.removeChild(sound);
            firstMeasure.insertBefore(direction, firstMeasure.getFirstChild());
            break; // only wrap first sound
        }
    }

    private static void ensureTimeInFirstMeasure(Document doc, Element firstMeasure) {
        NodeList timeList = firstMeasure.getElementsByTagName("time");
        if (timeList.getLength() > 0) return; // already has time
        NodeList attrs = firstMeasure.getElementsByTagName("attributes");
        Element time = doc.createElement("time");
        Element beats = doc.createElement("beats");
        beats.setTextContent("4");
        Element beatType = doc.createElement("beat-type");
        beatType.setTextContent("4");
        time.appendChild(beats);
        time.appendChild(beatType);
        if (attrs.getLength() > 0) {
            Element attr = (Element) attrs.item(0);
            attr.appendChild(time);
        } else {
            firstMeasure.insertBefore(time, firstMeasure.getFirstChild());
        }
    }

    private static void removeCancelAndStaffDetailsInFirstAttributes(Element firstMeasure) {
        NodeList attrs = firstMeasure.getElementsByTagName("attributes");
        if (attrs.getLength() == 0) return;
        Element attr = (Element) attrs.item(0);
        NodeList keys = attr.getElementsByTagName("key");
        for (int i = 0; i < keys.getLength(); i++) {
            Element key = (Element) keys.item(i);
            NodeList cancels = key.getElementsByTagName("cancel");
            for (int j = cancels.getLength() - 1; j >= 0; j--) {
                key.removeChild(cancels.item(j));
            }
        }
        NodeList staffDetails = attr.getElementsByTagName("staff-details");
        for (int j = staffDetails.getLength() - 1; j >= 0; j--) {
            attr.removeChild(staffDetails.item(j));
        }
    }

    private static String serialize(Document doc) {
        try {
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer t = tf.newTransformer();
            t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            StringWriter sw = new StringWriter();
            t.transform(new DOMSource(doc), new StreamResult(sw));
            return sw.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
