package com.jeremykenedy.firetv.ui;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract.Calendars;
import android.provider.CalendarContract.Events;
import android.provider.CalendarContract.Instances;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class Agenda {
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private final Context context;
    private final SharedPreferences prefs;
    private final String id;

    static final class Calendar {
        final long number;
        final String key, label, choice, zone;

        Calendar(Cursor cursor) {
            number = cursor.getLong(0);
            String account = cursor.getString(2);
            String identity = number + "\n" + cursor.getString(3) + "\n" + account + "\n" + cursor.getString(4);
            key = UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8)).toString();
            String name = cursor.getString(1);
            label = name == null || name.trim().isEmpty() ? "Calendar " + number : name;
            choice = account == null || account.equals(label) ? label : label + "    " + account;
            zone = cursor.getString(5);
        }
    }

    static final class Schedule {
        final List<AgendaEntry> entries = new ArrayList<>();
        String label, zone;
        String message = "Choose a calendar";
    }

    Agenda(Context context, String id) {
        this.context = context.getApplicationContext();
        this.id = id;
        prefs = context.getSharedPreferences("calendar_agenda", Context.MODE_PRIVATE);
    }

    boolean allowed() {
        return context.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED;
    }

    boolean selected() {
        return prefs.contains(id);
    }

    void select(Calendar calendar) {
        prefs.edit().putString(id, calendar.key).apply();
    }

    void clear() {
        prefs.edit().remove(id).remove(id + "/zone").apply();
    }

    boolean useTvZone() {
        return prefs.getBoolean(id + "/zone", true);
    }

    void toggleZone() {
        prefs.edit().putBoolean(id + "/zone", !useTvZone()).apply();
    }

    List<Calendar> calendars() {
        List<Calendar> result = new ArrayList<>();
        String[] columns = {Calendars._ID, Calendars.CALENDAR_DISPLAY_NAME, Calendars.ACCOUNT_NAME,
                Calendars.ACCOUNT_TYPE, Calendars.NAME, Calendars.CALENDAR_TIME_ZONE};
        try (Cursor cursor = context.getContentResolver().query(Calendars.CONTENT_URI, columns,
                Calendars.VISIBLE + "=1", null, Calendars.CALENDAR_DISPLAY_NAME + " ASC")) {
            if (cursor == null) throw new IllegalStateException("Calendar service unavailable");
            while (cursor.moveToNext()) result.add(new Calendar(cursor));
        }
        return result;
    }

    Schedule read(boolean titles) {
        Schedule result = new Schedule();
        if (!allowed()) {
            result.message = "Access off";
            return result;
        }
        String key = prefs.getString(id, null);
        if (key == null) return result;
        try {
            for (Calendar calendar : calendars()) {
                if (!key.equals(calendar.key)) continue;
                ZoneId zone = ZoneId.systemDefault();
                if (!useTvZone()) {
                    try {
                        if (calendar.zone != null) zone = ZoneId.of(calendar.zone);
                    } catch (DateTimeException unsupported) {
                        // A provider may omit a valid calendar time zone.
                    }
                }
                result.label = calendar.label;
                result.zone = zone.getId();
                events(result.entries, calendar.number, zone, titles);
                result.message = result.entries.isEmpty() ? "No upcoming events" : result.entries.get(0).when;
                return result;
            }
            result.message = "Calendar unavailable";
        } catch (RuntimeException unavailable) {
            result.entries.clear();
            result.message = allowed() ? "Calendar unavailable" : "Access off";
        }
        return result;
    }

    private void events(List<AgendaEntry> entries, long number, ZoneId zone, boolean titles) {
        Instant now = Instant.now();
        LocalDate today = now.atZone(zone).toLocalDate();
        Instant until = today.plusDays(7).atStartOfDay(zone).toInstant();
        // All-day instances use UTC midnight as a date, regardless of the display zone.
        Uri.Builder uri = Instances.CONTENT_URI.buildUpon();
        ContentUris.appendId(uri, today.atStartOfDay(ZoneOffset.UTC).minusDays(1).toInstant().toEpochMilli());
        ContentUris.appendId(uri, until.plusSeconds(86400).toEpochMilli());
        String[] columns = titles ? new String[]{Instances.BEGIN, Instances.END, Instances.ALL_DAY, Instances.TITLE}
                : new String[]{Instances.BEGIN, Instances.END, Instances.ALL_DAY};
        String where = Instances.CALENDAR_ID + "=? AND " + Instances.VISIBLE + "=1 AND ("
                + Instances.STATUS + " IS NULL OR " + Instances.STATUS + "!=" + Events.STATUS_CANCELED + ")";
        try (Cursor rows = context.getContentResolver().query(uri.build(), columns, where,
                new String[]{Long.toString(number)}, Instances.BEGIN + " ASC")) {
            if (rows == null) throw new IllegalStateException("Events unavailable");
            while (rows.moveToNext()) {
                AgendaEntry entry = AgendaEntry.create(rows.getLong(0), rows.getLong(1),
                        rows.getInt(2) != 0, titles ? rows.getString(3) : "", zone, now, until);
                if (entry != null) entries.add(entry);
            }
        }
        entries.sort(new java.util.Comparator<AgendaEntry>() {
            @Override public int compare(AgendaEntry a, AgendaEntry b) { return a.start.compareTo(b.start); }
        });
    }
}
