package com.jeremykenedy.firetv.ui;

import java.time.ZonedDateTime;

public final class CountdownTest {
    public static void main(String[] args) {
        ZonedDateTime before = ZonedDateTime.parse("2026-03-07T12:00-08:00[America/Los_Angeles]");
        ZonedDateTime target = before.plusDays(1);
        check(before, target, "23h 0m");
        check(before.minusDays(1), target, "1d 23h 0m");
        check(target.minusSeconds(62), target, "2 min");
        check(target.minusMinutes(1), target, "1 min");
        check(target.minusSeconds(2), target, "Under a minute");
        check(target, target, "Time reached");
        check(target.plusHours(1), target, "Time reached");
        ZonedDateTime fall = ZonedDateTime.parse("2026-11-01T01:30-07:00[America/Los_Angeles]");
        check(fall, fall.withLaterOffsetAtOverlap(), "1h 0m");
        System.out.println("Countdown boundaries and daylight saving checks passed.");
    }

    private static void check(ZonedDateTime start, ZonedDateTime target, String expected) {
        String actual = Countdown.remaining(start.toInstant(), target);
        if (!expected.equals(actual)) throw new AssertionError(actual);
    }
}
