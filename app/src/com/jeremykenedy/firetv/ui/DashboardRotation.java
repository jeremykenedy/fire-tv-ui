package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class DashboardRotation implements Runnable {
    static final String[] NAMES = {"A", "B", "C"};
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static DashboardRotation current;

    private final Activity home;
    private final Runnable refresh;
    private final List<Set<String>> layouts = new ArrayList<>();
    private final int seconds;
    private int position;

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("dashboard_positions", Context.MODE_PRIVATE);
    }

    private DashboardRotation(Activity home, Runnable refresh) {
        this.home = home;
        this.refresh = refresh;
        SharedPreferences prefs = prefs(home);
        seconds = prefs.getInt("seconds", 30);
        for (String name : NAMES) {
            Set<String> order = prefs.getStringSet(name, null);
            if (order != null && HomeContentOrderRules.valid(order) && !layouts.contains(order)) layouts.add(order);
        }
    }

    public static void start(Activity home, Runnable refresh) {
        stop();
        if (!HomeContentOrder.enabled(home) || !prefs(home).getBoolean("enabled", false)) return;
        DashboardRotation session = new DashboardRotation(home, refresh);
        if (session.layouts.size() < 2) return;
        current = session;
        postpone();
    }

    public static void stop() {
        if (current != null) handler.removeCallbacks(current);
        current = null;
    }

    public static void postpone() {
        if (current == null) return;
        handler.removeCallbacks(current);
        handler.postDelayed(current, current.seconds * 1000L);
    }

    static Set<String> order(Set<String> fallback) {
        return current == null ? fallback : current.layouts.get(current.position);
    }

    @Override public void run() {
        if (this != current) return;
        if (home.hasWindowFocus() && HomeContentOrder.enabled(home)) {
            position = (position + 1) % layouts.size();
            refresh.run();
        }
        postpone();
    }
}
