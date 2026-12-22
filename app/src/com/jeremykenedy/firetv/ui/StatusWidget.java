package com.jeremykenedy.firetv.ui;

import android.content.Context;

abstract class StatusWidget extends HomeWidget implements Runnable {
    private final long interval;

    StatusWidget(Context context, long interval) {
        super(context);
        this.interval = interval;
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

    @Override public final void run() {
        removeCallbacks(this);
        update();
        postDelayed(this, interval);
    }

    abstract void update();
}
