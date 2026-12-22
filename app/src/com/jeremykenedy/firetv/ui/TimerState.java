package com.jeremykenedy.firetv.ui;

import java.util.Locale;

final class TimerState {
    long duration = 60000;
    long left = duration;
    long deadline;
    boolean chime;

    long remaining(long now) {
        return deadline == 0 ? left : Math.max(0, deadline - now);
    }

    boolean running() {
        return deadline > 0;
    }

    void toggle(long now) {
        if (running()) {
            left = remaining(now);
            deadline = 0;
        } else {
            if (left == 0) left = duration;
            deadline = now + left;
        }
    }

    void reset() {
        deadline = 0;
        left = duration;
    }

    void adjust(int seconds) {
        if (running()) return;
        duration = Math.max(1000L, Math.min(86399000L, duration + seconds * 1000L));
        reset();
    }

    String status() {
        if (running()) return "Running";
        if (left == 0) return "Time reached";
        return left == duration ? "Ready" : "Paused";
    }

    static String format(long millis) {
        long total = (millis + 999) / 1000;
        String minutes = String.format(Locale.getDefault(), "%02d:%02d", total / 60 % 60, total % 60);
        return total < 3600 ? minutes : total / 3600 + ":" + minutes;
    }
}
