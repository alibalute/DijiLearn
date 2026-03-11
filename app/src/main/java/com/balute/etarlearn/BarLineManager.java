package com.balute.etarlearn;

import android.graphics.Canvas;

import java.util.ArrayList;

/**
 * Created by Amehty on 2017-05-17.
 */

public class BarLineManager {
    private ArrayList<Line> barLines;
    private int barGap;
    private int lineGap;
    private int startY;
    private int color;


    public ArrayList<Line> getBarLines() {
        return barLines;
    }

    public BarLineManager(int barGap, int lineGap, int startY, int color) {
        this.barGap = barGap;
        this.lineGap = lineGap;
        this.startY = startY;
        this.color = color;

        barLines = new ArrayList<>();

        populateBarLines();
    }

    //adds the barLines to the barLines array based on the number of total measures
    public void populateBarLines() {
        int currX = 0;// Constants.SCREEN_WIDTH;
        for (int i = 0; i < NoteManager.getTotalMeasures() + 1 ; i+=1) {
            barLines.add(0, new Line(currX, startY, currX, startY + 4*lineGap, color));
            currX += barGap;
        }
    }

    // resets the position of the barlines
    public void resetX(float x) {
//        float currX = Constants.SCREEN_WIDTH;
//        for (int i = barLines.size()-1 ; i >= 0 ; i-=1) {
//            Line ln = barLines.get(i);
//            ln.updateX(currX);
//            currX += barGap;
//        }

        for (Line ln: barLines) {
            ln.resetX(x);
        }
    }

//    // updates the position of the barlines
//    public void updateX(float x) {
//        for (int i = barLines.size()-1 ; i >= 0 ; i-=1) {
//            Line ln = barLines.get(i);
//            ln.updateX(x);
//            x += barGap;
//        }
//    }

    //increments the x_pos of all the lines
    public void incrementX(float x) {
        for (Line ln: barLines) {
            ln.incrementX(x);
        }
    }

    //decrements the x_pos of all the lines
    public void decrementX(float x) {
        for (Line ln: barLines) {
            ln.decrementX(x);
        }
    }

    // updates the barlines according to the given speed
    public void update(float speed, long startTime) {
//        float elapsedTime = (float)(System.currentTimeMillis() - startTime);
//        for (Line ln : barLines) {
//            ln.decrementX(speed *  elapsedTime/1000000);
//        }

        for (Line ln: barLines) {
            ln.update(speed , startTime);
        }
    }

    public void draw(Canvas canvas) {
        for (Line ln : barLines) {
            if (ln.startX>=NoteManager.timeSigWidth) {
                ln.draw(canvas);
            }
        }
    }
}
