package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;

final class WidgetTimer {
    interface Listener {
        void display(TimerState timer, long remaining);
    }

    private final SharedPreferences prefs;
    private final int boot;
    private final Listener listener;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final TimerState timer = new TimerState();
    private final Runnable tick = new Runnable() {
        @Override public void run() { refresh(true); }
    };

    WidgetTimer(Context context, String id, Listener listener) {
        this.listener = listener;
        prefs = context.getSharedPreferences("widget_timer_" + id, Context.MODE_PRIVATE);
        boot = Settings.Global.getInt(context.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
    }

    void attach() {
        timer.duration = prefs.getLong("duration", 60000);
        timer.left = prefs.getLong("left", timer.duration);
        timer.chime = prefs.getBoolean("chime", false);
        timer.deadline = prefs.getLong("deadline", 0);
        if (timer.running() && (boot < 0 || boot != prefs.getInt("boot", -1))) {
            long left = prefs.getLong("wallEnd", 0) - System.currentTimeMillis();
            timer.deadline = SystemClock.elapsedRealtime() + Math.max(0, Math.min(left, timer.duration));
        }
        refresh(false);
    }

    void detach() {
        handler.removeCallbacks(tick);
    }

    void toggle() {
        timer.toggle(SystemClock.elapsedRealtime());
        save();
    }

    void reset() {
        timer.reset();
        save();
    }

    void adjust(int seconds) {
        timer.adjust(seconds);
        save();
    }

    void toggleSound() {
        timer.chime = !timer.chime;
        save();
    }

    private void save() {
        long wallEnd = System.currentTimeMillis() + timer.remaining(SystemClock.elapsedRealtime());
        prefs.edit().putLong("duration", timer.duration).putLong("left", timer.left)
                .putLong("deadline", timer.deadline).putInt("boot", boot).putLong("wallEnd", wallEnd)
                .putBoolean("chime", timer.chime).apply();
        refresh(false);
    }

    private void refresh(boolean visibleTick) {
        detach();
        long now = SystemClock.elapsedRealtime();
        long left = timer.remaining(now);
        if (timer.running() && left == 0) {
            boolean sound = visibleTick && timer.chime && now - timer.deadline < 1000;
            timer.toggle(now);
            save();
            if (sound) playChime();
            return;
        }
        listener.display(timer, left);
        if (timer.running()) handler.postDelayed(tick, (left - 1) % 1000 + 1);
    }

    private void playChime() {
        try {
            final ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 40);
            handler.postDelayed(new Runnable() {
                @Override public void run() { tone.release(); }
            }, 700);
            tone.startTone(ToneGenerator.TONE_PROP_ACK, 400);
        } catch (RuntimeException unavailable) {
            // The visual completion state is independent of sound support.
        }
    }
}
