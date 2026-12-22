package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

final class AgendaEntry {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, MMM d");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("EEE HH:mm z");
    final Instant start;
    final String when, title;

    private AgendaEntry(Instant start, String when, String title) {
        this.start = start;
        this.when = when;
        this.title = title == null || title.trim().isEmpty() ? "Busy" : title;
    }

    static AgendaEntry create(long beginMillis, long endMillis, boolean allDay, String title,
                              ZoneId zone, Instant now, Instant until) {
        Instant start = Instant.ofEpochMilli(beginMillis);
        Instant end = Instant.ofEpochMilli(endMillis);
        if (allDay) {
            // CalendarContract stores all-day dates at UTC midnight.
            start = start.atZone(ZoneOffset.UTC).toLocalDate().atStartOfDay(zone).toInstant();
            end = end.atZone(ZoneOffset.UTC).toLocalDate().atStartOfDay(zone).toInstant();
        }
        if (!start.isBefore(until) || (!end.isAfter(now) && start.isBefore(now))) return null;
        String when;
        if (allDay) {
            LocalDate date = (start.isBefore(now) ? now : start).atZone(zone).toLocalDate();
            when = DAY.format(date) + "   All day";
        } else {
            when = start.isAfter(now) ? TIME.format(start.atZone(zone)) : "Now";
        }
        return new AgendaEntry(start, when, title);
    }
}
