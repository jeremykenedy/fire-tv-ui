package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class Tonight {
    private final SharedPreferences prefs;
    private final Set<String> saved;
    private TonightOrder order;

    Tonight(Context context) {
        prefs = context.getSharedPreferences("what_to_watch", Context.MODE_PRIVATE);
        saved = new HashSet<>(prefs.getStringSet("tonight", Collections.<String>emptySet()));
        order = new TonightOrder(prefs.getString("tonight_order", ""), saved);
    }

    List<String> ordered(List<String> ids) { return order.visible(ids); }

    void move(List<String> ids, String id, int index) {
        order.move(ids, id, index);
        prefs.edit().putString("tonight_order", order.stored()).apply();
    }

    boolean arranged() { return !order.stored().isEmpty(); }

    void resetOrder() {
        order = new TonightOrder("", saved);
        prefs.edit().remove("tonight_order").apply();
    }

    int size() { return saved.size(); }

    boolean contains(WatchNextTitles.Item item) {
        return saved.contains(item.identity);
    }

    void toggle(WatchNextTitles.Item item) {
        String key = item.identity;
        if (saved.remove(key)) order.remove(key);
        else saved.add(key);
        prefs.edit().putStringSet("tonight", new HashSet<>(saved))
                .putString("tonight_order", order.stored()).apply();
    }

    void clear() {
        saved.clear();
        order = new TonightOrder("", saved);
        prefs.edit().remove("tonight").remove("tonight_order").apply();
    }
}
