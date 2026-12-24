package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class ReleaseDates {
    interface Listener {
        void display(ReleaseChart chart, List<ReleaseChart.Item> items, boolean failed);
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final EnumMap<ReleaseChart, Result> CACHE = new EnumMap<>(ReleaseChart.class);
    private final SharedPreferences prefs;
    private int request;

    private static final class Result {
        final List<ReleaseChart.Item> items;
        final boolean failed;
        final long checked = SystemClock.elapsedRealtime();

        Result(List<ReleaseChart.Item> items, boolean failed) {
            this.items = items;
            this.failed = failed;
        }
    }

    ReleaseDates(Context context, String id) {
        prefs = context.getSharedPreferences("release_dates_" + id, Context.MODE_PRIVATE);
    }

    ReleaseChart chart() { return ReleaseChart.from(prefs.getString("chart", null)); }

    void choose(ReleaseChart chart) {
        if (chart != chart()) prefs.edit().remove("pinned").putString("chart", chart == null ? null : chart.name()).apply();
    }

    boolean calendar() { return prefs.getBoolean("calendar", false); }

    void useCalendar(boolean enabled) {
        cancel();
        prefs.edit().putBoolean("calendar", enabled).apply();
    }

    private Set<String> entries() {
        return prefs.getStringSet("entries", Collections.<String>emptySet());
    }

    List<CalendarRelease> releases() { return CalendarRelease.read(entries()); }

    boolean change(CalendarRelease old, CalendarRelease replacement) {
        Set<String> items = new HashSet<>(entries());
        if (old != null) items.remove(old.stored());
        if (replacement != null && !items.add(replacement.stored())) return false;
        prefs.edit().putStringSet("entries", items).apply();
        return true;
    }

    String pinned() { return prefs.getString("pinned", ""); }

    void pin(String id) { prefs.edit().putString("pinned", id).apply(); }

    void cancel() { request++; }

    void load(final boolean force, final Listener listener) {
        final ReleaseChart chart = chart();
        final int current = ++request;
        if (calendar() || chart == null) {
            listener.display(null, Collections.<ReleaseChart.Item>emptyList(), false);
            return;
        }
        WORKER.execute(new Runnable() {
            @Override public void run() {
                Result old = CACHE.get(chart);
                if (old == null || force || SystemClock.elapsedRealtime() - old.checked >= (old.failed ? 900000L : 21600000L)) {
                    try {
                        CACHE.put(chart, new Result(chart.parse(WidgetData.get(chart.url, 524288, 20000)), false));
                    } catch (Exception unavailable) {
                        CACHE.put(chart, new Result(old == null ? Collections.<ReleaseChart.Item>emptyList() : old.items, true));
                    }
                }
                final Result result = CACHE.get(chart);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (current == request && !calendar() && chart == chart()) listener.display(chart, result.items, result.failed);
                    }
                });
            }
        });
    }
}
