package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Created by Amehty on 2017-05-17.
 */

public class Cursor implements LearnObject{
    private Line cursor;
    private int color;

    public Line getCursor() {
        return cursor;
    }


    public Cursor(float startX, float startY, float stopX, float stopY, int color) {
        cursor = new Line(startX, startY, stopX, stopY, color);
        this.color = color;
    }

    @Override
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(16);
        cursor.draw(canvas);
    }

    @Override
    public void update() {

    }
}
