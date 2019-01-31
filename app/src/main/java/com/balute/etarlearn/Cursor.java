package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Created by Amehty on 2017-05-17.
 */

public class Cursor implements LearnObject{
    private Line cursor;
    private int color;
    private float  startX,  startY,  stopX,  stopY;
    private float circleY;

    // constants
    private int sh ;
    private int sw ;
    private int lineGap ;
    private int barGap ;
    private int noteGap;
    private int baseY ;



    public Line getCursor() {
        return cursor;
    }
    public void setCircleY(float circleY ){this.circleY = circleY;}


    public Cursor(float startX, float startY, float stopX, float stopY, float circleY ,int color ) {
        this.startX = startX;
        this.startY = startY;
        this.stopX = stopX;
        this.stopY = stopY;
        this.circleY = circleY;
        this.color = color;

        sh = Constants.SCREEN_HEIGHT;
        sw = Constants.SCREEN_WIDTH;
        lineGap = (sh / 4) / 4;
        barGap = sw/2;
        noteGap = 4;
        baseY = (sh/2) + 2*lineGap;


        cursor = new Line(startX, startY, stopX, stopY, color);
    }

    @Override
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setStrokeWidth(6);
        paint.setStyle(Paint.Style.STROKE);

        canvas.drawLine(this.startX, this.startY, this.stopX, this.stopY, paint);
        //draw two circles for a note and its octave
        canvas.drawCircle(this.startX, this.circleY , 20 , paint);
        canvas.drawCircle(this.startX, this.circleY - 3.5f *(float)lineGap , 20 , paint);
    }

    @Override
    public void update() {

    }
}
