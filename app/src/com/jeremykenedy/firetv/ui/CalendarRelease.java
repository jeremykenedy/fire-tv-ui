package com.jeremykenedy.firetv.ui;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

final class CalendarRelease implements Comparable<CalendarRelease> {
    static final String[] TYPES = {"Movie", "PlayStation", "Xbox", "Nintendo", "PC", "Other game"};
    final String title, type;
    final LocalDate date;

    CalendarRelease(String title, String type, LocalDate date) {
        this.title = title;
        this.type = type;
        this.date = date;
    }

    String stored() { return date + "|" + type + "|" + title; }

    @Override public int compareTo(CalendarRelease other) {
        int order = date.compareTo(other.date);
        if (order == 0) order = title.compareToIgnoreCase(other.title);
        return order == 0 ? type.compareTo(other.type) : order;
    }

    String countdown(LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, date);
        if (days < 0) return "Past";
        if (days == 0) return "Today";
        return days == 1 ? "Tomorrow" : "In " + days + " days";
    }

    static List<CalendarRelease> read(Set<String> values) {
        List<CalendarRelease> items = new ArrayList<>();
        for (String value : values) {
            String[] parts = value.split("\\|", 3);
            if (parts.length != 3 || !Arrays.asList(TYPES).contains(parts[1]) || parts[2].trim().isEmpty()) continue;
            try {
                items.add(new CalendarRelease(parts[2], parts[1], LocalDate.parse(parts[0])));
            } catch (DateTimeException invalid) {
                // Keep valid entries if one date is unreadable.
            }
        }
        Collections.sort(items);
        return items;
    }

    static CalendarRelease next(List<CalendarRelease> items, LocalDate today) {
        for (CalendarRelease item : items) if (!item.date.isBefore(today)) return item;
        return null;
    }
}
