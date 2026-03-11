package com.balute.etarlearn;

import android.graphics.Canvas;

/**
 * Created by Amehty on 2017-05-17.
 */

public interface LearnObject {
    public void draw(Canvas canvas);
    public void update(float speed, long startTime);
}
