package com.jeremykenedy.firetv.ui;

import java.io.BufferedReader;
import java.io.StringReader;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class PublicEvents {
    private static final DateTimeFormatter LOCAL = DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIMED = DateTimeFormatter.ofPattern("EEE, MMM d   HH:mm z");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, MMM d");
    final List<Event> items = new ArrayList<>();
    int skipped;

    static final class Event {
        Instant start, end;
        boolean allDay, invalid;
        String title = "", place = "", url = "";

        String when(ZoneId zone) {
            return allDay ? DAY.format(start.atZone(zone)) + "   All day" : TIMED.format(start.atZone(zone));
        }

        private void field(String line, ZoneId zone) {
            int colon = line.indexOf(':');
            if (colon < 1 || invalid) return;
            String header = line.substring(0, colon);
            String value = line.substring(colon + 1);
            String[] parts = header.split(";");
            switch (parts[0].toUpperCase(Locale.ROOT)) {
                case "SUMMARY": title = clean(value); break;
                case "LOCATION": place = clean(value); break;
                case "URL": url = value.trim(); break;
                case "STATUS": invalid = "CANCELLED".equalsIgnoreCase(value); break;
                case "CLASS": invalid = !"PUBLIC".equalsIgnoreCase(value); break;
                case "RRULE":
                case "RDATE":
                case "EXDATE": invalid = true; break;
                case "DTSTART":
                case "DTEND":
                    boolean day = value.length() == 8;
                    boolean begin = parts[0].equalsIgnoreCase("DTSTART");
                    try {
                        Instant moment;
                        if (day) {
                            LocalDate date = LocalDate.parse(value, DateTimeFormatter.BASIC_ISO_DATE);
                            moment = date.atStartOfDay(zone).toInstant();
                            if (begin && end == null) end = date.plusDays(1).atStartOfDay(zone).toInstant();
                        } else {
                            for (String part : parts)
                                if (part.startsWith("TZID=")) zone = ZoneId.of(part.substring(5).replace("\"", ""));
                            if (value.endsWith("Z")) {
                                zone = ZoneOffset.UTC;
                                value = value.substring(0, value.length() - 1);
                            }
                            moment = LocalDateTime.parse(value, LOCAL).atZone(zone).toInstant();
                        }
                        if (begin) {
                            start = moment;
                            allDay = day;
                        } else end = moment;
                    } catch (DateTimeException malformed) { invalid = true; }
                    break;
            }
        }

        private static String clean(String text) {
            String value = text.replace("\\,", ",").replace("\\;", ";").replace("\\n", " ")
                    .replace("\\N", " ").replace("\\\\", "\\").trim();
            return value.length() <= 200 ? value : value.substring(0, 197) + "...";
        }
    }

    static PublicEvents parse(String data, Instant now, ZoneId zone) throws Exception {
        PublicEvents result = new PublicEvents();
        Instant until = now.atZone(zone).plusDays(30).toInstant();
        Event current = null;
        int nested = 0;
        boolean calendar = false, complete = false;
        BufferedReader reader = new BufferedReader(new StringReader(data));
        String raw = reader.readLine();
        while (raw != null) {
            StringBuilder line = new StringBuilder(raw);
            while ((raw = reader.readLine()) != null && (raw.startsWith(" ") || raw.startsWith("\t"))) {
                if (line.length() < 4096) line.append(raw.substring(1));
            }
            String value = line.toString();
            if ("BEGIN:VCALENDAR".equals(value)) calendar = true;
            else if ("END:VCALENDAR".equals(value)) { complete = true; break; }
            else if ("BEGIN:VEVENT".equals(value)) {
                current = new Event();
                nested = 0;
            } else if (current != null) {
                if ("END:VEVENT".equals(value)) {
                    if (current.invalid || current.start == null || current.title.isEmpty()) result.skipped++;
                    else if (current.start.isBefore(until) && (!current.start.isBefore(now)
                            || current.end != null && current.end.isAfter(now))) {
                        int index = 0;
                        while (index < result.items.size() && !current.start.isBefore(result.items.get(index).start)) index++;
                        if (index < 20) {
                            result.items.add(index, current);
                            if (result.items.size() > 20) result.items.remove(20);
                        }
                    }
                    current = null;
                } else if (value.startsWith("BEGIN:")) nested++;
                else if (value.startsWith("END:")) nested--;
                else if (nested == 0) current.field(value, zone);
            }
        }
        if (!calendar || !complete || current != null) throw new IllegalArgumentException("Invalid calendar");
        return result;
    }
}
