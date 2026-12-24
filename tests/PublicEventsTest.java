package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.time.ZoneId;

public class PublicEventsTest {
    private static String event(String body) {
        return "BEGIN:VEVENT\r\n" + body + "\r\nEND:VEVENT\r\n";
    }

    public static void main(String[] args) throws Exception {
        ZoneId zone = ZoneId.of("America/Los_Angeles");
        Instant now = Instant.parse("2026-12-24T01:00:00Z");
        String data = "BEGIN:VCALENDAR\r\n"
                + event("SUMMARY:Late\r\nDTSTART:20261224T050000Z")
                + event("SUMMARY:Festival\r\nDTSTART;VALUE=DATE:20261223")
                + event("SUMMARY:Book\r\n fair\r\nLOCATION:Hall\\, Room 3\r\nDTSTART;TZID=America/New_York:20261223T210000")
                + event("SUMMARY:Old\r\nDTSTART:20261222T180000Z")
                + event("SUMMARY:Closed\r\nDTSTART:20261224T190000Z\r\nSTATUS:CANCELLED")
                + event("SUMMARY:Private\r\nDTSTART:20261224T190000Z\r\nCLASS:PRIVATE")
                + event("SUMMARY:Later\r\nDTSTART:20270224T190000Z")
                + event("SUMMARY:Repeats\r\nDTSTART:20261224T190000Z\r\nRRULE:FREQ=DAILY")
                + "END:VCALENDAR";
        PublicEvents events = PublicEvents.parse(data, now, zone);
        if (events.items.size() != 3 || !events.items.get(0).allDay || events.skipped != 3)
            throw new AssertionError("Expected today's all-day event and two timed events");
        PublicEvents.Event second = events.items.get(1);
        if (!second.title.equals("Bookfair") || !second.place.equals("Hall, Room 3")
                || !second.start.equals(Instant.parse("2026-12-24T02:00:00Z")))
            throw new AssertionError("Folded lines, locations or time zones");
        try {
            PublicEvents.parse("BEGIN:VCALENDAR", now, zone);
            throw new AssertionError("An incomplete download must not look empty");
        } catch (IllegalArgumentException expected) {}
    }
}
