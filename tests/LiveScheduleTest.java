package com.jeremykenedy.firetv.ui;

public class LiveScheduleTest {
    public static void main(String[] args) {
        LiveSchedule guide = new LiveSchedule(100);
        guide.add("Earlier", 50, 100);
        guide.add("Empty", 200, 200);
        guide.add(" ", 90, 110);
        guide.add(null, 101, 111);
        guide.add("Evening", 500, 600);
        guide.add("Lunch", 200, 300);
        if (guide.current != null || !"Lunch".equals(guide.next) || guide.nextStart != 200)
            throw new AssertionError("A schedule gap must leave Now empty and keep the nearest future show.");
        guide.add(" News ", 100, 200);
        guide.add("Old slot", 70, 130);
        if (!"News".equals(guide.current) || !"Lunch".equals(guide.next))
            throw new AssertionError("At the boundary the most recently started show is on air.");
    }
}
