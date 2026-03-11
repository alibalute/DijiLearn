package com.balute.etarlearn;

/**
 * Created by Amehty on 2017-06-07.
 */

public interface MessageCallBack {
    void onNOTE_ONRead(int noteNum, int vel, int stringNum, int direction,  long startT);
    void onNOTE_OFFRead(int eT, int noteNumber);
}
