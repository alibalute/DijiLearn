package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Ledger implements LearnObject{


    private float cursorPos;
    private int baseY;
    private int lineGap;





    public Ledger(float cursorPos , int baseY , int lineGap) {

        this.cursorPos = cursorPos;
        this.baseY = baseY;
        this.lineGap = lineGap;

    }

    @Override
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setStrokeWidth(1);
        paint.setStyle(Paint.Style.STROKE);

        canvas.drawLine(cursorPos - 50 , baseY + lineGap , cursorPos + 50, baseY + lineGap,  paint);
        canvas.drawLine(cursorPos - 50 , baseY + 2*lineGap , cursorPos + 50, baseY + 2*lineGap,  paint);
        canvas.drawLine(cursorPos - 50 , baseY + 3*lineGap , cursorPos + 50, baseY + 3*lineGap,  paint);
        canvas.drawLine(cursorPos - 50 , baseY + 4*lineGap , cursorPos + 50, baseY + 4*lineGap,  paint);
        canvas.drawLine(cursorPos - 50 , baseY - 5*lineGap , cursorPos + 50, baseY - 5* lineGap,  paint);
        canvas.drawLine(cursorPos - 50 , baseY - 6*lineGap , cursorPos + 50, baseY - 6* lineGap,  paint);
        canvas.drawLine(cursorPos - 50 , baseY - 7*lineGap , cursorPos + 50, baseY - 7* lineGap,  paint);
        canvas.drawLine(cursorPos - 50 , baseY - 8*lineGap , cursorPos + 50, baseY - 8* lineGap,  paint);





    }

    @Override
    public void update(float speed, long startTime) {

    }
}



