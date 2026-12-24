package com.jeremykenedy.firetv.ui;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.media.tv.TvContract;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.text.format.DateFormat;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class LiveFavorites {
    interface Callback {
        void loaded(LiveFavorites guide);
    }

    static final int LIMIT = 12;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String[] CHANNEL = {"_id", "package_name", "input_id", "type",
            "internal_provider_id", "display_number", "display_name", "locked"};
    private static final String[] PROGRAM = {"title", "start_time_utc_millis", "end_time_utc_millis"};
    final Map<String, Station> stations = new LinkedHashMap<>();
    final List<String> saved = new ArrayList<>();
    private final SharedPreferences prefs;
    String message;

    static final class Station {
        final long id;
        final String key, label;
        String now = "No current listing", next = "No next listing";

        Station(Cursor row) {
            id = row.getLong(0);
            String number = clean(row.getString(5));
            String name = clean(row.getString(6));
            label = (number + "  " + name).trim();
            String provider = clean(row.getString(4));
            String identity = row.getString(1) + "\n" + row.getString(2) + "\n"
                    + (provider.isEmpty() ? "label:" + label : "id:" + provider);
            key = UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8)).toString();
        }

        private static String clean(String value) {
            return value == null ? "" : value.replace('\n', ' ').trim();
        }

        void schedule(Context context, long time) {
            Uri uri = TvContract.buildProgramsUriForChannel(id, time, time + 86400000L);
            LiveSchedule guide = new LiveSchedule(time);
            try (Cursor rows = context.getContentResolver().query(uri, PROGRAM, null, null, null)) {
                if (rows == null) return;
                while (rows.moveToNext())
                    guide.add(rows.getString(0), rows.getLong(1), rows.getLong(2));
            } catch (RuntimeException unavailable) {
                now = "Guide unavailable";
                return;
            }
            if (guide.current != null) now = clean(guide.current);
            if (guide.next != null) next = DateFormat.getTimeFormat(context)
                    .format(new Date(guide.nextStart)) + "  " + clean(guide.next);
        }
    }

    LiveFavorites(Context context) {
        prefs = context.getSharedPreferences("live_favorites", Context.MODE_PRIVATE);
        String keys = prefs.getString("stations", "");
        if (!keys.isEmpty()) Collections.addAll(saved, keys.split(","));
    }

    void save() {
        prefs.edit().putString("stations", TextUtils.join(",", saved)).apply();
    }

    Station first() {
        for (String key : saved) if (stations.containsKey(key)) return stations.get(key);
        return null;
    }

    static void load(Context context, final boolean preview, final Callback callback) {
        final Context app = context.getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override public void run() {
                final LiveFavorites guide = new LiveFavorites(app);
                if (!preview || !guide.saved.isEmpty()) guide.read(app, preview);
                MAIN.post(new Runnable() {
                    @Override public void run() { callback.loaded(guide); }
                });
            }
        });
    }

    private void read(Context context, boolean preview) {
        ContentResolver resolver = context.getContentResolver();
        try (Cursor rows = resolver.query(TvContract.Channels.CONTENT_URI, CHANNEL,
                null, null, "display_name ASC")) {
            if (rows == null) {
                message = "TV guide unavailable";
                return;
            }
            while (rows.moveToNext()) {
                if (rows.getInt(7) != 0 || TvContract.Channels.TYPE_PREVIEW.equals(rows.getString(3))) continue;
                Station station = new Station(rows);
                if (!station.label.isEmpty()) stations.put(station.key, station);
            }
        } catch (RuntimeException unavailable) {
            stations.clear();
            message = "TV guide unavailable";
            return;
        }
        if (stations.isEmpty()) message = "No live channels shared";
        long time = System.currentTimeMillis();
        for (String key : saved) {
            Station station = stations.get(key);
            if (station == null) continue;
            station.schedule(context, time);
            if (preview) break;
        }
    }
}
