package com.jeremykenedy.firetv.ui;

public final class BreathingBreakTest {
    public static void main(String[] args) {
        BreathingBreak session = new BreathingBreak();
        session.start(500);
        if (!session.inhale(3499) || session.inhale(3500) || session.expansion(500) != 0
                || session.expansion(3500) != 1 || session.expansion(6500) != 0)
            throw new AssertionError("Circle and text are out of phase");
        session.pause(4500);
        if (session.running() || session.remaining(99000) != 56 || session.inhale(99000))
            throw new AssertionError("Time advanced while paused");
        session.start(100000);
        if (!session.inhale(102000) || session.remaining(155999) != 1 || session.remaining(156000) != 0)
            throw new AssertionError("Resume lost the session timing");
        System.out.println("One-minute breathing break, pause and phase boundaries passed.");
    }
}
