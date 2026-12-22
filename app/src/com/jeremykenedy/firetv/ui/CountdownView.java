package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.Instant;
import java.time.ZonedDateTime;

final class CountdownView extends HomeWidget implements Runnable {
    private final SharedPreferences prefs;
    private ZonedDateTime target;

    CountdownView(Context context, String id) {
        super(context);
        prefs = context.getSharedPreferences("countdown_" + id, Context.MODE_PRIVATE);
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        removeCallbacks(this);
        if (focused) refresh();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (hasWindowFocus()) refresh();
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(this);
        super.onDetachedFromWindow();
    }

    private void refresh() {
        String value = prefs.getString("target", null);
        status.setText(prefs.getString("label", "Countdown"));
        if (value == null) {
            title.setText("Set a date");
            detail.setText("Select to set up");
            return;
        }
        target = ZonedDateTime.parse(value);
        detail.setText(Countdown.DATE.format(target));
        run();
    }

    @Override public void run() {
        Instant now = Instant.now();
        title.setText(Countdown.remaining(now, target));
        if (now.isBefore(target.toInstant())) postDelayed(this, 60010 - now.toEpochMilli() % 60000);
    }
}
