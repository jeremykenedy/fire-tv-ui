package com.jeremykenedy.firetv.ui;

import android.content.Context;

final class WidgetTimerView extends HomeWidget implements WidgetTimer.Listener {
    private final WidgetTimer timer;

    WidgetTimerView(Context context, String id) {
        super(context);
        timer = new WidgetTimer(context, id, this);
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) timer.attach();
        else timer.detach();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (hasWindowFocus()) timer.attach();
    }

    @Override protected void onDetachedFromWindow() {
        timer.detach();
        super.onDetachedFromWindow();
    }

    @Override public void display(TimerState state, long remaining) {
        status.setText("Timer");
        title.setText(TimerState.format(remaining));
        detail.setText(state.status() + (state.chime ? "   Chime" : "   Silent"));
    }
}
