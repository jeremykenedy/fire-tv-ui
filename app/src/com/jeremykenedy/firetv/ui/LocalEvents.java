package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.LruCache;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class LocalEvents {
    interface Listener {
        void show(String host, PublicEvents events);
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Result> CACHE = new LruCache<>(4);
    private final SharedPreferences prefs;
    private final String id;
    private int request;

    private static final class Result {
        final long checked = SystemClock.elapsedRealtime();
        final PublicEvents events;
        final ZoneId zone;

        Result(PublicEvents events, ZoneId zone) {
            this.events = events;
            this.zone = zone;
        }

        boolean current(ZoneId zone) {
            if (!this.zone.equals(zone) || SystemClock.elapsedRealtime() - checked >= 900000L) return false;
            if (events == null || events.items.isEmpty()) return true;
            PublicEvents.Event first = events.items.get(0);
            return (first.end == null ? first.start : first.end).isAfter(Instant.now());
        }
    }

    LocalEvents(Context context, String id) {
        prefs = context.getSharedPreferences("public_events", Context.MODE_PRIVATE);
        this.id = id;
    }

    String address() { return prefs.getString(id, ""); }

    void choose(String url) {
        CACHE.remove(address());
        prefs.edit().putString(id, url).apply();
    }

    void cancel() { request++; }

    void load(final boolean force, final Listener listener) {
        final int current = ++request;
        final String url = address();
        final String host = FeedHeadlines.host(url);
        if (host == null) {
            listener.show(null, null);
            return;
        }
        WORKER.execute(new Runnable() {
            @Override public void run() {
                ZoneId zone = ZoneId.systemDefault();
                Result result = CACHE.get(url);
                if (force || result == null || !result.current(zone)) {
                    try {
                        String data = WidgetData.get(url, 4194304, 25000);
                        result = new Result(PublicEvents.parse(data, Instant.now(), zone), zone);
                    } catch (Exception unavailable) {
                        result = new Result(null, zone);
                    }
                    if (url.equals(address())) CACHE.put(url, result);
                }
                final PublicEvents events = result.events;
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (current == request && url.equals(address())) listener.show(host, events);
                    }
                });
            }
        });
    }
}
