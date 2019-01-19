package com.balute.etarlearn;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

public class ModeSelection extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN );
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        this.requestWindowFeature(Window.FEATURE_ACTION_BAR);
        setContentView(R.layout.activity_mode_slection);

        ActionBar actionBar = getSupportActionBar();

        if (actionBar != null) {
            actionBar.setDefaultDisplayHomeAsUpEnabled(true);
        }

        final Intent intent = getIntent();
        final String songName = intent.getExtras().getString("song");
        final String xml;
        if (songName != null) {
            xml = songName.concat(".xml");
        } else {
            xml = null;
        }

        TextView songNameText = (TextView) findViewById(R.id.songName);
        Button songSelect = (Button) findViewById(R.id.songSelection);
        Button play = (Button) findViewById(R.id.playForMe);
        Button game = (Button) findViewById(R.id.practice);
        Button edit = (Button) findViewById(R.id.edit);
        Button pitch = (Button) findViewById(R.id.pitchPanel);

        songNameText.setText(songName);
        
        songSelect.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent1 = new Intent(ModeSelection.this, MainActivity.class);
                intent1.putExtra("tab", 1);
                startActivity(intent1);
                finish();
            }
        });

        play.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent playIntent = new Intent(ModeSelection.this, PLayActivity.class);
                playIntent.putExtra("xml", xml);
                playIntent.putExtra("mode", "play mode");
                startActivity(playIntent);
               finish(); //removing this line wont impact performance
            }
        });

        edit.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent playIntent = new Intent(ModeSelection.this, PLayActivity.class);
                playIntent.putExtra("xml", xml);
                playIntent.putExtra("mode", "edit mode");
                startActivity(playIntent);
                finish();
            }
        });

        game.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent playIntent = new Intent(ModeSelection.this, PLayActivity.class);
                playIntent.putExtra("xml", xml);
                playIntent.putExtra("mode", "game mode");
                startActivity(playIntent);
                finish();
            }
        });

        pitch.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent playIntent = new Intent(ModeSelection.this, PLayActivity.class);
                playIntent.putExtra("xml", xml);
                playIntent.putExtra("mode", "pitch mode");
                startActivity(playIntent);
                finish();
            }
        });
    }
}
