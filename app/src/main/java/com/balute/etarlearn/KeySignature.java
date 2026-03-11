package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by Amehty on 2017-05-26.
 */

public class KeySignature implements LearnObject {
    private int fifths;
    private int cancel;
    private String mode;
    private ArrayList<RectF> rectangles;

    private float lineGap;
    private float baseY;

    Map<Integer, Float> lineNumSharps = new HashMap<>();
    Map<Integer, Float> lineNumFlats = new HashMap<>();




    private float keyLeftMargin ;
    private float signLength ;
    private float signHeight;
    /** Offset added to all x positions so time signature can be drawn before the key. */
    private float drawOffsetX;

    public float getKeySpace() {
        return drawOffsetX + keyLeftMargin + (Math.abs(fifths) * signLength);
    }

    public void setDrawOffsetX(float x) {
        this.drawOffsetX = x;
    }


    public KeySignature(int fifths, String mode, float lineGap, float baseY) {
        this.fifths = fifths;
        this.mode = mode;
        this.lineGap = lineGap;
        this.baseY = baseY;

        keyLeftMargin = 50;
        signLength = lineGap/2;
        signHeight = lineGap;

        lineNumSharps.put(0,5f);
        lineNumSharps.put(1,3.5f);
        lineNumSharps.put(2,5.5f);
        lineNumSharps.put(3,4f);
        lineNumSharps.put(4,2.5f);
        lineNumSharps.put(5,4.5f);

        lineNumFlats.put(0,3f);
        lineNumFlats.put(1,4.5f);
        lineNumFlats.put(2,2.5f);
        lineNumFlats.put(3,4f);
        lineNumFlats.put(4,2f);
        lineNumFlats.put(5,3.5f);

        rectangles = new ArrayList<>();

        for (int i = 0; i < Math.abs(fifths); i+=1) {
            rectangles.add(i, new RectF());
        }

        int num = 0;
        float currX = keyLeftMargin;

        if (fifths > 0) {
            for (RectF r : rectangles) {
                float lineNum = lineNumSharps.get(num) - 1;
                r.set(currX, baseY - (lineNum * lineGap) - (signHeight / 2), currX + signLength, baseY - (lineNum * lineGap) + (signHeight / 2));
                num += 1;
                currX += signLength;
            }
        }

        if (fifths < 0) {
            for (RectF r : rectangles) {
                float lineNum = lineNumFlats.get(num) - 1;
                r.set(currX, baseY - (lineNum * lineGap) - (signHeight / 2), currX + signLength, baseY - (lineNum * lineGap) + (signHeight / 2));
                num += 1;
                currX += signLength;
            }
        }
    }

    @Override
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setTextSize(lineGap);
        paint.setTextAlign(Paint.Align.LEFT);

        float spaceS = (signHeight - paint.measureText("#")) / 2;
        float spaceF = (signHeight - paint.measureText("b")) / 2;

        if (fifths > 0) {
            for (RectF r : rectangles) {
                canvas.drawText("#", r.left + drawOffsetX, r.bottom - spaceS, paint);
            }
        }

        if (fifths < 0) {
            for (RectF r : rectangles) {
                canvas.drawText("b", r.left + drawOffsetX, r.bottom - spaceF, paint);
            }
        }
    }

    @Override
    public void update(float speed, long startTime) {

    }
}
