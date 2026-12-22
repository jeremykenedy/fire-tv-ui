package com.jeremykenedy.firetv.ui;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

final class Countdown {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, uuuu  HH:mm z");

    static String remaining(Instant now, ZonedDateTime target) {
        Duration left = Duration.between(now, target.toInstant());
        if (left.isZero() || left.isNegative()) return "Time reached";
        if (left.getSeconds() < 60) return "Under a minute";
        long minutes = (left.toMillis() + 59999) / 60000;
        if (minutes >= 1440) return minutes / 1440 + "d " + minutes / 60 % 24 + "h " + minutes % 60 + "m";
        if (minutes >= 60) return minutes / 60 + "h " + minutes % 60 + "m";
        return minutes + " min";
    }
}
