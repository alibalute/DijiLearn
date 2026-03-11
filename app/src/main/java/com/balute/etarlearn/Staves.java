package com.balute.etarlearn;


import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Created by Amehty on 2017-05-17.
 */

public class Staves implements LearnObject {
    private Line line1;
    private Line line2;
    private Line line3;
    private Line line4;
    private Line line5;
    private int color;

    public Staves(float startX, float startY, float stopX, float stopY, int lineGap, int color) {
        line1 = new Line(startX, startY, stopX, stopY, color);
        line2 = new Line(startX, startY + lineGap, stopX, stopY + lineGap, color);
        line3 = new Line(startX, startY + 2*lineGap, stopX, stopY + 2*lineGap, color);
        line4 = new Line(startX, startY + 3*lineGap, stopX, stopY + 3*lineGap, color);
        line5 = new Line(startX, startY + 4*lineGap, stopX, stopY + 4*lineGap, color);
        this.color = color;

    }

    @Override
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(color);
        canvas.drawLine(line1.startX, line1.startY, line1.stopX, line1.stopY, paint);
        canvas.drawLine(line2.startX, line2.startY, line2.stopX, line2.stopY, paint);
        canvas.drawLine(line3.startX, line3.startY, line3.stopX, line3.stopY, paint);
        canvas.drawLine(line4.startX, line4.startY, line4.stopX, line4.stopY, paint);
        canvas.drawLine(line5.startX, line5.startY, line5.stopX, line5.stopY, paint);

    }


    @Override
    public void update(float speed, long startTime) {

    }
}
