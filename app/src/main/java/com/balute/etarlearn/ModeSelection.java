package com.balute.etarlearn;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModeSelection extends AppCompatActivity {

    private String currentXml;
    private String currentSongName;
    private TextView txtSelectedLesson;

    private final ActivityResultLauncher<String[]> addLessonLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri == null) return;
                String path = LessonUtils.copyUriToUserLessons(this, uri);
                if (path != null) {
                    currentXml = path;
                    currentSongName = LessonUtils.displayNameFromPath(path);
                    if (txtSelectedLesson != null) txtSelectedLesson.setText(currentSongName);
                    Toast.makeText(this, "Lesson added", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Could not add lesson", Toast.LENGTH_SHORT).show();
                }
            });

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
            Log.e("ModeSelection", "listXmlAssetsIn failed: " + path, e);
        }
    }

    /** Shows a popup file browser listing .xml from assets and user-added lessons; on selection updates current lesson. */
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
            currentXml = path;
            currentSongName = displayNames.get(which);
            if (txtSelectedLesson != null) txtSelectedLesson.setText(currentSongName);
        });
        builder.setNegativeButton(android.R.string.cancel, null);
        builder.show();
    }

    private void openAddLessonFilePicker() {
        addLessonLauncher.launch(new String[]{"application/xml", "text/xml", "*/*"});
    }

    /** Starts PLayActivity with the given mode if a lesson is selected; otherwise shows picker. */
    private void startModeIfLessonSelected(String mode) {
        if (currentXml == null || currentXml.isEmpty()) {
            Toast.makeText(this, R.string.pick_lesson, Toast.LENGTH_SHORT).show();
            showLessonFileBrowser();
            return;
        }
        Intent playIntent = new Intent(this, PLayActivity.class);
        playIntent.putExtra("xml", currentXml);
        playIntent.putExtra("mode", mode);
        startActivity(playIntent);
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        this.requestWindowFeature(Window.FEATURE_ACTION_BAR);
        setContentView(R.layout.activity_mode_slection);

        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            String songName = intent.getExtras().getString("song");
            if (songName != null && !songName.isEmpty()) {
                currentXml = songName.contains(".xml") ? songName : songName.concat(".xml");
                currentSongName = currentXml.replace(".xml", "");
                int last = currentSongName.lastIndexOf('/');
                if (last >= 0) currentSongName = currentSongName.substring(last + 1);
            }
        }
        // When launched as main activity (e.g. after crash), song may be null; user can pick a lesson

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        txtSelectedLesson = findViewById(R.id.txtSelectedLesson);
        if (txtSelectedLesson != null) {
            txtSelectedLesson.setText(currentSongName != null ? currentSongName : getString(R.string.pick_lesson));
        }

        Button btnPickLesson = findViewById(R.id.btnPickLesson);
        if (btnPickLesson != null) {
            btnPickLesson.setOnClickListener(v -> showLessonFileBrowser());
        }
        Button btnAddLesson = findViewById(R.id.btnAddLesson);
        if (btnAddLesson != null) {
            btnAddLesson.setOnClickListener(v -> openAddLessonFilePicker());
        }

        Button play = (Button) findViewById(R.id.playForMe);
        Button game = (Button) findViewById(R.id.practice);
        Button edit = (Button) findViewById(R.id.edit);
        Button pitch = (Button) findViewById(R.id.pitchPanel);
        Button exitButton = (Button) findViewById(R.id.exitButton);

        if (play == null || game == null || edit == null || pitch == null || exitButton == null) {
            finish();
            return;
        }

        play.setOnClickListener(v -> startModeIfLessonSelected("play mode"));
        edit.setOnClickListener(v -> startModeIfLessonSelected("edit mode"));
        game.setOnClickListener(v -> startModeIfLessonSelected("game mode"));
        pitch.setOnClickListener(v -> startModeIfLessonSelected("pitch mode"));

        exitButton.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                finishAffinity();
            }
        });
    }

    public void onPause(){

        super.onPause();
    }
}
