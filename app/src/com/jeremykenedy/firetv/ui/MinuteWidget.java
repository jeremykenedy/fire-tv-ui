package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;

abstract class MinuteWidget extends HomeWidget implements Runnable {
    MinuteWidget(Context context) {
        super(context);
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        removeCallbacks(this);
        if (focused) run();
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
        Instant now = Instant.now();
        if (update(now)) postDelayed(this, 60010 - now.toEpochMilli() % 60000);
    }

    abstract boolean update(Instant now);
}
