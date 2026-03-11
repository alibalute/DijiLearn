package com.balute.etarlearn;

import org.billthefarmer.mididriver.MidiDriver;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Created by Amehty on 2017-06-14.
 */

public class Metronome {

    private String TAG = "Metronome:";
    private MidiDriver midi;

    public Metronome(final MidiDriver midi) {

        this.midi = midi;
    }


    ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1);
    ScheduledFuture metronomeF;

    public void metronome(int tempo, final int beat) {
        final Runnable runnable = new Runnable() {
            @Override
            public void run() {
                System.out.println(TAG + " Running");

                int count = 1;

                if (count % beat == 1) {
                    sendMidi(0x99, 77, 64);
                } else {
                    sendMidi(0x99, 76, 64);
                }

                count++;
            }
        };

        metronomeF =
                scheduler.scheduleAtFixedRate(runnable, 0, (60000/tempo), TimeUnit.MILLISECONDS);
    }

    public void cancelMetronome() {
        if (metronomeF != null) {
            metronomeF.cancel(true);
        }
    }

    protected void sendMidi(int m, int n, int v)
    {
        byte msg[] = new byte[3];

        msg[0] = (byte) m;
        msg[1] = (byte) n;
        msg[2] = (byte) v;

        if (midi != null) midi.write(msg);
    }
}
