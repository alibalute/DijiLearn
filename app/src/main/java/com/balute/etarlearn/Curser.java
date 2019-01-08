package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Created by Amehty on 2017-05-17.
 */

public class Curser implements LearnObject{
    private Line curser;
    private int color;

    public Line getCurser() {
        return curser;
    }


    public Curser(float startX, float startY, float stopX, float stopY, int color) {
        curser = new Line(startX, startY, stopX, stopY, color);
        this.color = color;
    }

    @Override
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(16);
        curser.draw(canvas);
    }

    @Override
    public void update() {

    }
}
