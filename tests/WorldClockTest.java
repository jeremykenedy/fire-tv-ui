package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.time.ZonedDateTime;

public final class WorldClockTest {
    public static void main(String[] args) {
        Instant spring = Instant.parse("2026-03-08T07:00:00Z");
        check("America/New_York", spring.minusSeconds(1), "2026-03-08T01:59:59");
        check("America/New_York", spring, "2026-03-08T03:00");
        check("America/Los_Angeles", spring, "2026-03-07T23:00");
        check("Asia/Kathmandu", spring, "2026-03-08T12:45");
        if (!WorldClock.regions().get("America").contains("America/New_York")
                || !"New York".equals(WorldClock.city("America/New_York"))
                || WorldClock.time("Invalid/Zone", spring) != null || WorldClock.time(null, spring) != null) {
            throw new AssertionError();
        }
        System.out.println("World clock changes, date boundaries and missing zones passed.");
    }

    private static void check(String city, Instant now, String expected) {
        ZonedDateTime result = WorldClock.time(city, now);
        if (!expected.equals(result.toLocalDateTime().toString())) throw new AssertionError(result);
    }
}
