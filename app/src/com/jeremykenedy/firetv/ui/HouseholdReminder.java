package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

final class HouseholdReminder {
    final String name;
    final LocalDate first;
    final int days, minute;
    final LocalDate completed;

    HouseholdReminder(String name, LocalDate first, int days, int minute, LocalDate completed) {
        if (name.trim().isEmpty() || days < 1 || days > 31 || minute < 0 || minute >= 1440)
            throw new IllegalArgumentException("Check the task, repeat interval and time.");
        this.name = name;
        this.first = first;
        this.days = days;
        this.minute = minute;
        this.completed = completed;
    }

    private ZonedDateTime at(LocalDate day, ZonedDateTime now) {
        return day.atTime(LocalTime.ofSecondOfDay(minute * 60L)).atZone(now.getZone());
    }

    ZonedDateTime occurrence(ZonedDateTime now) {
        long elapsed = Math.max(0, ChronoUnit.DAYS.between(first, now.toLocalDate()));
        LocalDate date = first.plusDays(elapsed / days * days);
        ZonedDateTime latest = at(date, now);
        if (latest.isAfter(now) && !date.equals(first)) return at(date.minusDays(days), now);
        return latest;
    }

    boolean done(ZonedDateTime now) {
        return occurrence(now).toLocalDate().equals(completed);
    }

    ZonedDateTime due(ZonedDateTime now) {
        ZonedDateTime occurrence = occurrence(now);
        return done(now) ? at(occurrence.toLocalDate().plusDays(days), now) : occurrence;
    }

    String repeat() {
        if (days == 1) return "Daily";
        if (days == 7) return "Weekly";
        return "Every " + days + " days";
    }
}
