package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class DashboardRotation implements Runnable {
    static final String[] NAMES = {"A", "B", "C"};
    static final String REGULAR = "Regular order";
    static final String TIMER = "Interval rotation";
    static final String DAILY = "Daily schedule";
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static DashboardRotation current;

    private final Activity home;
    private final Runnable refresh;
    private final List<Set<String>> layouts = new ArrayList<>();
    private final List<Set<String>> hidden = new ArrayList<>();
    private final int[] times = new int[NAMES.length];
    private final String mode;
    private final int seconds;
    private int position;

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("dashboard_positions", Context.MODE_PRIVATE);
    }

    static String mode(SharedPreferences prefs) {
        return prefs.getString("mode", prefs.getBoolean("enabled", false) ? TIMER : REGULAR);
    }

    static boolean automatic(String mode) {
        return TIMER.equals(mode) || DAILY.equals(mode);
    }

    static String manual(SharedPreferences prefs) {
        String saved = prefs.getString("manual", REGULAR);
        for (String name : NAMES) {
            if (name.equals(saved) && prefs.contains(name)) return name;
        }
        return REGULAR;
    }

    static String schedule(SharedPreferences prefs) {
        String saved = prefs.getString("schedule", null);
        return automatic(saved) ? saved : null;
    }

    static void select(SharedPreferences prefs, String selected) {
        String previous = mode(prefs);
        SharedPreferences.Editor edit = prefs.edit().putString("mode", selected);
        if (automatic(selected) != automatic(previous))
            edit.putString(automatic(previous) ? "schedule" : "manual", previous);
        edit.apply();
    }

    static void removeDashboard(SharedPreferences prefs, String name) {
        SharedPreferences.Editor edit = prefs.edit().remove(name).remove(hiddenKey(name));
        int remaining = 0;
        for (String other : NAMES) if (!other.equals(name) && prefs.contains(other)) remaining++;
        String active = mode(prefs);
        String fallback = manual(prefs);
        if (name.equals(fallback)) {
            edit.remove("manual");
            fallback = REGULAR;
        }
        if (name.equals(active)) edit.putString("mode", REGULAR);
        if (remaining < 2 && automatic(active))
            edit.putString("mode", fallback).putString("schedule", active);
        edit.apply();
    }

    static int startMinute(SharedPreferences prefs, int index) {
        return prefs.getInt("start_" + NAMES[index], (6 + 8 * index) * 60);
    }

    private DashboardRotation(Activity home, Runnable refresh, String mode) {
        this.home = home;
        this.refresh = refresh;
        this.mode = mode;
        SharedPreferences prefs = prefs(home);
        seconds = prefs.getInt("seconds", 30);
        for (int i = 0; i < NAMES.length; i++) {
            if (!TIMER.equals(mode) && !DAILY.equals(mode) && !NAMES[i].equals(mode)) continue;
            Set<String> order = prefs.getStringSet(NAMES[i], null);
            if (order != null && HomeContentOrderRules.valid(order) && !layouts.contains(order)) {
                times[layouts.size()] = startMinute(prefs, i);
                layouts.add(order);
                hidden.add(prefs.getStringSet(hiddenKey(NAMES[i]), Collections.<String>emptySet()));
            }
        }
    }

    public static void start(Activity home, Runnable refresh) {
        stop();
        if (!HomeContentOrder.enabled(home)) return;
        String mode = mode(prefs(home));
        if (REGULAR.equals(mode)) return;
        DashboardRotation session = new DashboardRotation(home, refresh, mode);
        if (session.layouts.size() < (DAILY.equals(mode) || TIMER.equals(mode) ? 2 : 1)) return;
        current = session;
        if (DAILY.equals(mode)) session.position = session.scheduledPosition();
        else postpone();
    }

    public static void stop() {
        if (current != null) handler.removeCallbacks(current);
        current = null;
    }

    public static void postpone() {
        if (current == null || !TIMER.equals(current.mode)) return;
        handler.removeCallbacks(current);
        handler.postDelayed(current, current.seconds * 1000L);
    }

    static String hiddenKey(String name) { return "hidden_feeds_" + name; }

    static boolean hidden(String key) {
        return current != null && current.hidden.get(current.position).contains(key);
    }

    static Set<String> order(Set<String> fallback) {
        return current == null ? fallback : current.layouts.get(current.position);
    }

    static int mostRecent(int[] starts, int count, int minute) {
        int best = 0;
        int age = 1440;
        for (int i = 0; i < count; i++) {
            int elapsed = (minute - starts[i] + 1440) % 1440;
            if (elapsed < age) {
                best = i;
                age = elapsed;
            }
        }
        return best;
    }

    private int scheduledPosition() {
        Calendar now = Calendar.getInstance();
        int minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        handler.postDelayed(this, 60000 - now.get(Calendar.SECOND) * 1000L - now.get(Calendar.MILLISECOND));
        return mostRecent(times, layouts.size(), minute);
    }

    @Override public void run() {
        if (this != current) return;
        int next = DAILY.equals(mode) ? scheduledPosition() : (position + 1) % layouts.size();
        if (next != position && home.hasWindowFocus() && HomeContentOrder.enabled(home)) {
            position = next;
            refresh.run();
        }
        postpone();
    }
}
