package com.balute.etarlearn;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Created by Amehty on 2017-05-25.
 */

public class ScrollBar implements LearnObject{

    private int barColor;
    private int circleCollor;
    private float scrollLeft;
    private float length;
    private float left;
    private float right;
    private RectF bar;
    private RectF scroll;

    // gets the scroll rectangle
    public RectF getScroll() {
        return scroll;
    }

    //gets the bar rectangle
    public RectF getBar() {
        return bar;
    }

    public ScrollBar(float left, float top, float right, float bottom, float scrollLeft, float length, int barColor, int circleColor) {
        bar = new RectF(left, top, right, bottom);
        scroll = new RectF(scrollLeft,top,scrollLeft + length,bottom);
        this.barColor = barColor;
        this.circleCollor = circleColor;
        this.left = left;
        this.right = right;
        this.length = length;
        this.scrollLeft = scrollLeft;
    }


    @Override
    public void draw(Canvas canvas) {
        Paint rectScroll = new Paint();
        rectScroll.setColor(circleCollor);
        rectScroll.setStyle(Paint.Style.FILL);

        Paint rectBar = new Paint();
        rectBar.setColor(barColor);
        rectBar.setStrokeWidth(1);

        rectBar.setStyle(Paint.Style.STROKE);

        canvas.drawRoundRect(scroll, 10, 10,rectScroll);
        canvas.drawRoundRect(bar, 10, 10, rectBar);

    }


    @Override
    public void update(float speed, long startTime) {

    }

    // updates the x_position of the scroll
    public void update(float scrollLeft) {
        if (scrollLeft >= left && scrollLeft+length <= right) {
            scroll.set(scrollLeft,scroll.top, scrollLeft+length, scroll.bottom);
        } else {
            if (scrollLeft < left) scroll.set(left,scroll.top, left+length, scroll.bottom);
            if (scrollLeft+length > right) scroll.set(right - length,scroll.top, right, scroll.bottom);
        }
    }

    // updates the scroll with the given speed
    public void update(float speed, long startTime, float firstBarPos) {
        int elapsedTime = (int) (System.currentTimeMillis() - startTime);
        float x = speed*elapsedTime;
        if (scroll.left+x >= left && scroll.right+x <= right && firstBarPos <= left) {
            scroll.set(scroll.left + x, scroll.top, scroll.right + x, scroll.bottom);
        }
    }
}
