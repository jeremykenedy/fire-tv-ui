package com.jeremykenedy.firetv.ui;

import java.time.ZonedDateTime;

public final class CommuteTest {
    public static void main(String[] args) {
        ZonedDateTime friday = ZonedDateTime.parse("2026-12-25T08:30:42-08:00[America/Los_Angeles]");
        ZonedDateTime now = Commute.departure(friday, 31, 540, 30);
        if (!now.equals(friday.withSecond(0))) throw new AssertionError("Keep the departure minute visible");
        ZonedDateTime monday = Commute.departure(friday.plusMinutes(1), 31, 540, 30);
        if (!monday.equals(now.plusDays(3))) throw new AssertionError("Skip the weekend");
        ZonedDateTime sunday = Commute.departure(friday, 1, 15, 45);
        if (!sunday.equals(monday.minusHours(9))) throw new AssertionError("Leave on Sunday for Monday");
        if (!Commute.departure(sunday.plusMinutes(1), 1, 15, 45).equals(sunday.plusWeeks(1)))
            throw new AssertionError("Cross midnight into next week");
        ZonedDateTime spring = ZonedDateTime.parse("2026-03-08T00:00:00-08:00[America/Los_Angeles]");
        if (!Commute.departure(spring, 64, 210, 60).equals(spring.plusMinutes(90)))
            throw new AssertionError("Use elapsed minutes across clock changes");
    }
}
