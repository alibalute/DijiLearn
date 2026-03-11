package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;

/**
 * Created by Amehty on 2017-05-17.
 */

public class Line implements LearnObject {

    public float startX;
    public float startY;
    public float stopX;
    public float stopY;
    private float originalX;
    public int color;

    public Point getStartPoint() {
        Point point = new Point();
        point.x = (int)(startX);
        point.y = (int)(startY);

        return point;
    }

    public Point getStopPoint() {
        Point point = new Point();
        point.x = (int)(stopX);
        point.y = (int)(stopY);

        return point;
    }

    public void incrementX(float x) {
        startX += x;
        stopX += x;
    }

    public void decrementX(float x) {
        startX -= x;
        stopX -= x;
    }

    // resets the x position of the line to the original position + the vlue of the x
    public void resetX(float x) {
        startX = x + originalX;
        stopX = x + originalX;
    }

    public Line(float startX, float startY, float stopX, float stopY, int color) {
        this.originalX =  startX; //originalX wont get updated
        this.startX = startX;
        this.startY = startY;
        this.stopX = stopX;
        this.stopY = stopY;
        this.color = color;
    }

    @Override
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(color);
        canvas.drawLine(startX, startY, stopX, stopY, paint);
    }


    //updates position of line based on the speed and the time passed
    public void update(float speed, long startTime) {

        float elapsedTime = (float)(System.currentTimeMillis() - startTime);
        decrementX(speed *  elapsedTime);

    }

}
