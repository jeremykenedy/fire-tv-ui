package com.jeremykenedy.firetv.ui;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

final class WorldClock {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, MMM d");
    static final DateTimeFormatter HOURS = DateTimeFormatter.ofPattern("HH:mm");
    static final DateTimeFormatter AM_PM = DateTimeFormatter.ofPattern("h:mm a");

    static ZonedDateTime time(String id, Instant now) {
        if (id == null) return null;
        try {
            return now.atZone(ZoneId.of(id));
        } catch (DateTimeException unavailable) {
            return null;
        }
    }

    static String city(String id) {
        return id.substring(id.lastIndexOf('/') + 1).replace('_', ' ');
    }

    static TreeMap<String, List<String>> regions() {
        TreeMap<String, List<String>> groups = new TreeMap<>();
        for (String id : ZoneId.getAvailableZoneIds()) {
            int slash = id.indexOf('/');
            if (slash < 0 || id.startsWith("SystemV/")) continue;
            String region = id.substring(0, slash);
            if (!groups.containsKey(region)) groups.put(region, new ArrayList<String>());
            groups.get(region).add(id);
        }
        return groups;
    }
}
