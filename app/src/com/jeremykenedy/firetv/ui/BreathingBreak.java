package com.jeremykenedy.firetv.ui;

final class BreathingBreak {
    private static final long PHASE = 3000;
    private long started, elapsed;
    private boolean running;

    void start(long now) {
        started = now;
        running = true;
    }

    void pause(long now) {
        if (running) elapsed = elapsed(now);
        running = false;
    }

    boolean running() { return running; }

    long elapsed(long now) {
        return elapsed + (running ? Math.max(0, now - started) : 0);
    }

    boolean inhale(long now) { return elapsed(now) / PHASE % 2 == 0; }

    float expansion(long now) {
        return (float) ((1 - Math.cos(Math.PI * (elapsed(now) % (PHASE * 2)) / PHASE)) / 2);
    }

    int remaining(long now) {
        return (int) Math.max(0, (60000 - elapsed(now) + 999) / 1000);
    }
}
