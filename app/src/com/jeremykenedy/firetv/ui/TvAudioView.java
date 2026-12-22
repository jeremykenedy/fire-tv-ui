package com.jeremykenedy.firetv.ui;

import android.content.Context;

final class TvAudioView extends HomeWidget implements Runnable {
    TvAudioView(Context context) {
        super(context);
        status.setText("TV and Audio");
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) run();
        else removeCallbacks(this);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (hasWindowFocus()) run();
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(this);
        super.onDetachedFromWindow();
    }

    @Override public void run() {
        removeCallbacks(this);
        String volume = TvAudio.mediaVolume(getContext());
        String mode = TvAudio.displayMode(getDisplay());
        if (!volume.contentEquals(title.getText())) title.setText(volume);
        if (!mode.contentEquals(detail.getText())) detail.setText(mode);
        postDelayed(this, 3000);
    }
}
