package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;

public final class AgendaEntryTest {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        ZoneId zone = ZoneId.of("America/Los_Angeles");
        long date = Instant.parse("2026-03-08T00:00:00Z").toEpochMilli();
        Instant now = Instant.parse("2026-03-09T06:30:00Z");
        Instant until = Instant.parse("2026-03-15T07:00:00Z");
        AgendaEntry event = AgendaEntry.create(date, date + 86400000, true, null, zone, now, until);
        if (!event.when.equals("Sun, Mar 8   All day") || !event.title.equals("Busy"))
            throw new AssertionError("All-day date shifted during daylight saving change");
        long current = now.toEpochMilli();
        if (AgendaEntry.create(date, current, false, "Past", zone, now, until) != null)
            throw new AssertionError("Included an ended event");
        if (!AgendaEntry.create(date, current + 1000, false, "Playing", zone, now, until).when.equals("Now"))
            throw new AssertionError("Missing event in progress");
        long boundary = until.toEpochMilli();
        if (AgendaEntry.create(boundary, boundary + 1000, false, "Later", zone, now, until) != null)
            throw new AssertionError("Included an event outside the week");
    }
}
