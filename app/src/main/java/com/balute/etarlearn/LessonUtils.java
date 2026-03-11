package com.balute.etarlearn;

import android.content.Context;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Helpers for lesson files: assets and user-added lessons stored in app files dir.
 */
public final class LessonUtils {

    public static final String USER_LESSONS_DIR = "user_lessons";

    private LessonUtils() {}

    /** Directory where user-added lesson files are stored. */
    public static File getUserLessonsDir(Context context) {
        File dir = new File(context.getFilesDir(), USER_LESSONS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /** Lists paths of user-added lessons (e.g. "user_lessons/lesson.xml"). */
    public static List<String> listUserLessonPaths(Context context) {
        File dir = getUserLessonsDir(context);
        File[] files = dir.listFiles((d, name) -> name != null && name.endsWith(".xml"));
        if (files == null) return Collections.emptyList();
        List<String> paths = new ArrayList<>();
        for (File f : files) {
            paths.add(USER_LESSONS_DIR + "/" + f.getName());
        }
        Collections.sort(paths, String.CASE_INSENSITIVE_ORDER);
        return paths;
    }

    /** Opens an input stream for a lesson path (asset or user_lessons). */
    public static InputStream openLessonStream(Context context, String path) throws IOException {
        if (path == null) throw new IOException("path is null");
        if (path.startsWith(USER_LESSONS_DIR + "/")) {
            File file = new File(context.getFilesDir(), path);
            return new java.io.FileInputStream(file);
        }
        return context.getAssets().open(path);
    }

    /** Display name from path: "user_lessons/foo.xml" -> "foo", "a/b.xml" -> "b". */
    public static String displayNameFromPath(String path) {
        if (path == null) return "";
        int last = path.lastIndexOf('/');
        String name = last >= 0 ? path.substring(last + 1) : path;
        return name.endsWith(".xml") ? name.substring(0, name.length() - 4) : name;
    }

    /**
     * Reads XML from the given URI, processes it for app compatibility (time signature,
     * tempo in direction, strip PIs), then saves to user_lessons. If processing fails,
     * falls back to copying the file as-is.
     *
     * @return the stored path (e.g. "user_lessons/name.xml") or null on failure
     */
    public static String copyUriToUserLessons(Context context, android.net.Uri uri) {
        String displayName = getDisplayName(context, uri);
        String base = (displayName != null && !displayName.isEmpty())
            ? displayName.replaceAll("[^a-zA-Z0-9._-]", "_")
            : "lesson";
        if (!base.toLowerCase().endsWith(".xml")) base += ".xml";
        File dir = getUserLessonsDir(context);
        File outFile = new File(dir, base);
        int n = 0;
        while (outFile.exists()) {
            String name = base.replace(".xml", "") + "_" + (++n) + ".xml";
            outFile = new File(dir, name);
        }
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            try (OutputStream out = new FileOutputStream(outFile)) {
                boolean processed = LessonXmlProcessor.processAndWrite(in, out);
                if (!processed) {
                    out.close();
                    if (outFile.exists()) outFile.delete();
                    // Re-open URI and copy raw (in was consumed by processAndWrite)
                    try (InputStream in2 = context.getContentResolver().openInputStream(uri);
                         OutputStream out2 = new FileOutputStream(outFile)) {
                        if (in2 == null) return null;
                        byte[] buf = new byte[8192];
                        int len;
                        while ((len = in2.read(buf)) > 0) out2.write(buf, 0, len);
                    }
                }
                return USER_LESSONS_DIR + "/" + outFile.getName();
            }
        } catch (IOException e) {
            if (outFile.exists()) outFile.delete();
            return null;
        }
    }

    private static String getDisplayName(Context context, android.net.Uri uri) {
        try (android.database.Cursor c = context.getContentResolver()
                .query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) return c.getString(i);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
