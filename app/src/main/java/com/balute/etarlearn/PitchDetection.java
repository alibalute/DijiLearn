package com.balute.etarlearn;

import android.content.pm.ActivityInfo;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import android.view.WindowManager;
import android.widget.TextView;

import be.tarsos.dsp.AudioDispatcher;
import be.tarsos.dsp.AudioEvent;
import be.tarsos.dsp.AudioProcessor;
import be.tarsos.dsp.io.android.AudioDispatcherFactory;
import be.tarsos.dsp.pitch.PitchDetectionHandler;
import be.tarsos.dsp.pitch.PitchDetectionResult;
import be.tarsos.dsp.pitch.PitchProcessor;

public class PitchDetection extends AppCompatActivity {

    private TextView pitchText;
    private TextView noteText;
    private TextView cents;
    private AudioFormat format;


    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN );
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_pitch_detection);

        int sampleRate = getValidSampleRates();
        int bufferSize = 7168;
        int bufferOverLap = 0;

        AudioDispatcher dispatcher =
                AudioDispatcherFactory.fromDefaultMicrophone(sampleRate, bufferSize, bufferOverLap);

        PitchDetectionHandler pdh = new PitchDetectionHandler() {
            @Override
            public void handlePitch(PitchDetectionResult res, AudioEvent e){
                final float pitchInHz = res.getPitch();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        processPitch(pitchInHz);
                    }
                });
            }
        };

        AudioProcessor pitchProcessor =
                new PitchProcessor(PitchProcessor.PitchEstimationAlgorithm.FFT_YIN, sampleRate, bufferSize, pdh);
        dispatcher.addAudioProcessor(pitchProcessor);

        Thread audioThread = new Thread(dispatcher, "Audio Thread");
        audioThread.start();

        pitchText = (TextView) findViewById(R.id.pitchText) ;
        noteText = (TextView) findViewById(R.id.noteText);
        cents = (TextView) findViewById(R.id.cents);

    }

    public int getValidSampleRates() {
        int maxRate = 0;
        for (int rate : new int[] {8000, 11025, 16000, 22050, 44100}) {  // add the rates you wish to check against
            int bufferSize = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_DEFAULT, AudioFormat.ENCODING_PCM_16BIT);
            if (bufferSize > 0) {
                // buffer size is valid, Sample rate supported
                AudioRecord audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC,
                        rate, AudioFormat.CHANNEL_IN_DEFAULT,
                        AudioFormat.ENCODING_PCM_16BIT, bufferSize);
                if (audioRecord.getState() == 1)
                    if (rate > maxRate){
                        maxRate = rate;
                        System.out.println(maxRate +" "+ audioRecord.getState() + " " + bufferSize);
                    }
            }
        }
        return maxRate;
    }

    public double centsFromAToB(float a, float b) {
        double n = (1200 * (Math.log(b/a) / Math.log(2)));
        cents.setText(String.valueOf(n));
        return n;
    }

    public void processPitch(float pitchInHz) {

        String[] notes = {"C","C#","D","D#","E","F","F#","G","G#","A","A#","B"};
        int A4Index = 9;
        String play = "Play a Note!";
        float a4 = 440.00f;
        int octave;
        String noteName = "";

        pitchText.setText(String.valueOf(pitchInHz));

        if (pitchInHz >= 0) {
            int cents = roundToClosestHundred(centsFromAToB(a4, pitchInHz));
            int quotient = cents / 1200;
            int remainder = cents % 1200;

            System.out.println("Pitch detection: q = " + quotient + " r = " + remainder + " %: " + cents);

            octave = 4 + quotient;

            int indx = A4Index + (remainder / 100);

            if (indx >= 0 && indx <12) {
                noteName = notes[indx ];
            } else if (indx >= 12) {
                octave += indx / 12;
                noteName = notes[indx % 12];
            } else if (indx < 0) {
                octave -= 1;
                noteName = notes[12 + (indx % 12)];
            }

            String text = noteName + octave;
            noteText.setText(text);

        } else if (pitchInHz == -1) {
            noteText.setText(play);
        } else {
            noteText.setText(play);
        }
    }

    public int roundToClosestHundred(double d) {
        return (int)(Math.round(d/100)*100);
    }
}
