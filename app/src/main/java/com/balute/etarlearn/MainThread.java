package com.balute.etarlearn;

import android.graphics.Canvas;
import android.view.SurfaceHolder;

import org.billthefarmer.mididriver.MidiDriver;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Created by Amehty on 2017-05-17.
 */

public class MainThread {
    private final String TAG = "Main Thread";
    public static final int MAX_FPS = 30;
    private double averageFPS;
    private SurfaceHolder surfaceHolder;
    private PlayPanel playPanel;
    private GamePanel gamePanel;
    private EditPanel editPanel;
    private PitchPanel pitchPanel;
    private boolean running ;
    private boolean metronomeOn;
    private int beat;
    private int tempo;
    public  Canvas canvas;
    private MidiDriver midi;

    private ScheduledExecutorService scheduler ;
    private ScheduledFuture scheduledFuture;

    private long tick;
    private int count;

    public void setRunning(boolean running) {
        this.running = running;
    }

    public void setMetronomeOn(boolean isChecked) {
        this.metronomeOn = isChecked;
    }

    public void setBeat(int beat) {
        this.beat = beat;
    }

    public void setTempo(int tempo) {
        this.tempo = tempo;
    }

    public MainThread(SurfaceHolder surfaceHolder, PlayPanel playPanel, GamePanel gamePanel, EditPanel editPanel, PitchPanel pitchPanel, MidiDriver midi) {
        super();
        this.surfaceHolder = surfaceHolder;
        this.playPanel = playPanel;
        this.gamePanel = gamePanel;
        this.editPanel = editPanel;
        this.pitchPanel = pitchPanel;
        this.midi = midi;

        tick = 0;
        count = 1;
        running = false;

        scheduler = Executors.newScheduledThreadPool(1);



    }

    /*
    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void run() {
        long startTime;
        long timeMillis = 1000/MAX_FPS;
        long waitTime;
        long frameCount = 0;
        long totalTime = 0;
        long targetTime = 1000/MAX_FPS;

        while(running) {
            startTime = System.currentTimeMillis();
            canvas = null;

            try {
                canvas = this.surfaceHolder.lockCanvas();
                synchronized (surfaceHolder) {
                    this.playPanel.update();
                    this.playPanel.draw(canvas);
                }
            } catch(Exception e) {
                e.printStackTrace();
            } finally {
                if (canvas != null) {
                    try {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    } catch(Exception e) {e.printStackTrace();}
                }
            }
            timeMillis = (System.currentTimeMillis() - startTime)/1000000;
            waitTime = targetTime - timeMillis;
            try {
                if(waitTime > 0) {
                    this.sleep(waitTime);
                }
            } catch(Exception e) {e.printStackTrace();}

            totalTime += System.currentTimeMillis() - startTime;
            frameCount++;
            if(frameCount == MAX_FPS) {
                averageFPS = 1000/((totalTime/frameCount)/1000000);
                frameCount = 0;
                totalTime = 0;
                System.out.println(averageFPS);
            }
        }
    }*/

    public int getCount() {
        return count;
    }


    public void resetMetronome() {
        tick = 0;
        count = 1;
    }

    public void metronome() {
        /*if (tick == 0) {
            if (metronomeOn) {
                if (count % beat == 1) {
                    sendMidi(0x99, 77, 64);
                } else {
                    sendMidi(0x99, 76, 64);
                }
            }
            count++;
            tick++;
        } else if (tick >= 600/60 - 1) {
            tick = 0;
        } else {
            tick++;
        } */

        if (metronomeOn) {
            if (tick == 0) {
                if (count % beat == 1) {
                    sendMidi(0x99, 77, 64);
                } else {
                    sendMidi(0x99, 76, 64);
                }
                count++;
                tick++;
            } else if (tick >= 2000 / tempo - 1) {
                tick = 0;
            } else {
                tick++;
            }
        } else {
            tick = 0;
            count = 1;
        }
    }

    public void start() {

        final Runnable runnable = new Runnable() {
            @Override
            public void run() {

                canvas = null;
                metronome();

               // try {

                    // canvas = surfaceHolder.lockCanvas();
                     //if (canvas != null) {  // there was an error due to null canvas when moving from panel to panel. by adding this "if" got solved
                         if (playPanel != null) {
                             playPanel.update();
                            // playPanel.draw(canvas);
                             // Log.i(TAG, "updating play panel");

                         }
                         if (gamePanel != null) {
                             gamePanel.update();

                           //  gamePanel.draw(canvas);
                         }
                         if (editPanel != null) {
                             editPanel.update();
                            // editPanel.draw(canvas);
                         }
                         if (pitchPanel != null) {
                             pitchPanel.update();
                             //pitchPanel.draw(canvas);
                         }
                 //    }
               // } catch (Exception e) {
               //     e.printStackTrace();
               // } finally {
              //     if (canvas != null) {
               //         try {
               //             surfaceHolder.unlockCanvasAndPost(canvas);
                //        } catch (Exception e) {
                //            e.printStackTrace();
                //        }
               //     }
                //}
            }
        };

       scheduledFuture =
                scheduler.scheduleAtFixedRate(runnable, 0, 30, TimeUnit.MILLISECONDS);
    }


    public void cancel() {
        scheduledFuture.cancel(true);
    }

    protected void sendMidi(int m, int n, int v)
    {
        byte msg[] = new byte[3];

        msg[0] = (byte) m;
        msg[1] = (byte) n;
        msg[2] = (byte) v;

        if (midi != null) midi.write(msg);
    }



   /* @Override
    public void onTick(long l) {

        long startTime;
        long timeMillis = 1000/MAX_FPS;
        long waitTime;
        long frameCount = 0;
        long totalTime = 0;
        long targetTime = 1000/MAX_FPS;

        while(running) {
            startTime = System.currentTimeMillis();
            canvas = null;

            try {
                canvas = this.surfaceHolder.lockCanvas();
                this.playPanel.update();
                this.playPanel.draw(canvas);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (canvas != null) {
                    try {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    @Override
    public void onFinish() {

    } */
}
