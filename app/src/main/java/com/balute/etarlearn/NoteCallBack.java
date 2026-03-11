package com.balute.etarlearn;

/**
 * Created by Amehty on 2017-05-31.
 */

public interface NoteCallBack {
    Notes onNoteClicked(Notes note);
    void onModeSelected(boolean modeSelected);
    void onPlayModeSelected(boolean playMode);

}
