package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

final class Tonight {
    private final SharedPreferences prefs;
    private final Set<String> saved;

    Tonight(Context context) {
        prefs = context.getSharedPreferences("what_to_watch", Context.MODE_PRIVATE);
        saved = new HashSet<>(prefs.getStringSet("tonight", Collections.<String>emptySet()));
    }

    int size() { return saved.size(); }

    boolean contains(WatchNextTitles.Item item) {
        return saved.contains(item.identity);
    }

    void toggle(WatchNextTitles.Item item) {
        String key = item.identity;
        if (!saved.remove(key)) saved.add(key);
        prefs.edit().putStringSet("tonight", new HashSet<>(saved)).apply();
    }

    void clear() {
        saved.clear();
        prefs.edit().remove("tonight").apply();
    }
}
