package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

final class Commute {
    static final String[] MODES = {"Transit", "Driving", "Walking", "Bicycling"};
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("EEE HH:mm");

    static ZonedDateTime departure(ZonedDateTime now, int days, int arrival, int minutes) {
        LocalDate date = now.toLocalDate();
        for (int i = 0; i <= 8; i++, date = date.plusDays(1)) {
            int bit = 1 << (date.getDayOfWeek().getValue() - 1);
            if ((days & bit) == 0) continue;
            ZonedDateTime leave = date.atTime(arrival / 60, arrival % 60).atZone(now.getZone())
                    .minusMinutes(minutes);
            if (now.isBefore(leave.plusMinutes(1))) return leave;
        }
        throw new IllegalArgumentException("Choose at least one arrival day");
    }
}
