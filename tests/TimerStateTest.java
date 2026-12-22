package com.jeremykenedy.firetv.ui;

public final class TimerStateTest {
    public static void main(String[] args) {
        TimerState timer = new TimerState();
        require(!timer.chime && timer.status().equals("Ready"));
        timer.toggle(500);
        require(timer.remaining(10500) == 50000);
        timer.toggle(10500);
        require(timer.status().equals("Paused") && timer.remaining(90000) == 50000);
        timer.toggle(90000);
        require(timer.remaining(139999) == 1 && timer.remaining(150000) == 0);
        timer.toggle(150000);
        require(timer.status().equals("Time reached"));
        timer.toggle(160000);
        require(timer.remaining(160000) == 60000);
        timer.reset();
        timer.adjust(-60);
        require(timer.duration == 1000 && TimerState.format(1).equals("00:01"));
        timer.adjust(100000);
        require(timer.duration == 86399000 && TimerState.format(timer.left).equals("23:59:59"));
        System.out.println("Timer deadlines, pause, resume, expiry and reset passed.");
    }

    private static void require(boolean result) {
        if (!result) throw new AssertionError();
    }
}
