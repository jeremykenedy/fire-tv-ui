package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class FavoriteTitles {
    interface Listener {
        void loaded(FavoriteTitles favorites);
    }

    static final int LIMIT = 12;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private final String id;
    final List<String> saved = new ArrayList<>();
    final Map<String, WatchNextTitles.Item> available = new LinkedHashMap<>();
    private WatchNextTitles feed;

    FavoriteTitles(Context context, String id) {
        prefs = context.getSharedPreferences("favorite_titles", Context.MODE_PRIVATE);
        this.id = id;
        String value = prefs.getString(id, "");
        if (!value.isEmpty()) Collections.addAll(saved, value.split(","));
    }

    void save() {
        prefs.edit().putString(id, TextUtils.join(",", saved)).apply();
    }

    boolean replace(String old, String next) {
        int index = saved.indexOf(old);
        if (index == -1 || saved.contains(next) || !available.containsKey(next)) return false;
        saved.set(index, next);
        save();
        return true;
    }

    String source(WatchNextTitles.Item item) {
        return feed.sources.get(item.service);
    }

    String label(String key) {
        WatchNextTitles.Item item = available.get(key);
        return item == null ? "Unavailable favorite " + (saved.indexOf(key) + 1)
                : item.title + "    |    " + source(item);
    }

    String message() {
        if (available.isEmpty()) {
            if (feed.message != null) return feed.message;
            if (feed.libraryError != null) return feed.libraryError;
            return "No supported titles. Check Watch Next and shared app channels.";
        }
        int missing = 0;
        for (String key : saved) if (!available.containsKey(key)) missing++;
        return missing > 0 ? missing + " unavailable. Changed links stay off Home."
                : "Select a favorite to open it in its app. The first available title appears on Home.";
    }

    static void load(Context context, final String id, final boolean preview, final Listener listener) {
        final Context app = context.getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override public void run() {
                final FavoriteTitles list = new FavoriteTitles(app, id);
                if (!preview || !list.saved.isEmpty()) {
                    list.feed = WatchNextTitles.load(app);
                    for (WatchNextTitles.Item item : list.feed.items) {
                        if (preview && !list.saved.contains(item.identity)) continue;
                        Intent intent = item.link();
                        if (intent != null && intent.resolveActivity(app.getPackageManager()) != null)
                            list.available.put(item.identity, item);
                    }
                }
                MAIN.post(new Runnable() {
                    @Override public void run() { listener.loaded(list); }
                });
            }
        });
    }
}
