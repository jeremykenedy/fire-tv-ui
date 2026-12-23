package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class HouseholdReminderTest {
    public static void main(String[] args) {
        ZoneId zone = ZoneId.of("America/Los_Angeles");
        LocalDate first = LocalDate.of(2026, 3, 1);
        ZonedDateTime start = first.atTime(8, 0).atZone(zone);
        HouseholdReminder trash = new HouseholdReminder("Trash", first, 7, 480, null);
        if (!trash.due(start.minusMinutes(1)).equals(start) || !trash.due(start).equals(start))
            throw new AssertionError("First due time");
        HouseholdReminder done = new HouseholdReminder("Trash", first, 7, 480, first);
        ZonedDateTime next = start.plusWeeks(1);
        if (!done.done(next.minusMinutes(1)) || !done.due(start).equals(next) || done.done(next))
            throw new AssertionError("Completion must expire at the next local start across daylight saving");
        if (!trash.due(start.plusDays(24)).equals(start.plusDays(21)))
            throw new AssertionError("Missed weeks should show the latest occurrence");
        HouseholdReminder gap = new HouseholdReminder("Pets", first, 1, 150, first.plusDays(7));
        if (gap.due(next).getHour() != 2 || gap.due(next).getMinute() != 30)
            throw new AssertionError("Spring clock change shifted future reminders");
        HouseholdReminder fall = new HouseholdReminder("Plants", first, 1, 90, LocalDate.of(2026, 11, 1));
        ZonedDateTime repeated = LocalDate.of(2026, 11, 1).atTime(1, 45).atZone(zone).withLaterOffsetAtOverlap();
        if (!fall.done(repeated) || !fall.due(repeated).toLocalDate().equals(repeated.toLocalDate().plusDays(1)))
            throw new AssertionError("Repeated hour triggered a second reminder");
        System.out.println("Recurring household reminders and clock changes passed.");
    }
}
