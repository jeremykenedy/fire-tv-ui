package com.jeremykenedy.firetv.ui;

final class LiveSchedule {
    private final long time;
    private long currentStart = Long.MIN_VALUE;
    long nextStart = Long.MAX_VALUE;
    String current, next;

    LiveSchedule(long time) {
        this.time = time;
    }

    void add(String title, long start, long end) {
        if (title == null || title.trim().isEmpty() || end <= start || end <= time) return;
        if (start <= time && start > currentStart) {
            current = title.trim();
            currentStart = start;
        } else if (start > time && start < nextStart) {
            next = title.trim();
            nextStart = start;
        }
    }
}
