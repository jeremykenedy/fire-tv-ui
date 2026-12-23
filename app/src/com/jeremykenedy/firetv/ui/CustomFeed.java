package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;

final class CustomFeed {
    static final ExecutorService WORKER = Executors.newFixedThreadPool(2);
    private final SharedPreferences prefs;

    CustomFeed(Context context, String id) {
        prefs = context.getSharedPreferences("custom_feed_" + id, Context.MODE_PRIVATE);
    }

    String address() { return prefs.getString("url", ""); }

    void choose(String url) {
        synchronized (prefs) {
            if (!address().equals(url)) prefs.edit().clear().putString("url", url).apply();
        }
    }

    void clear() { synchronized (prefs) { prefs.edit().clear().apply(); } }

    JSONArray items() {
        try { return new JSONArray(prefs.getString("titles", "[]")); }
        catch (Exception invalid) { return new JSONArray(); }
    }

    String error() { return prefs.getString("error", ""); }

    boolean due() {
        long age = System.currentTimeMillis() - prefs.getLong("checked", 0);
        return !address().isEmpty() && (age < 0 || age >= 900000);
    }

    void refresh(final String url) {
        if (FeedHeadlines.host(url) == null || !url.equals(address())) return;
        String data = null;
        JSONArray titles = null;
        try {
            data = WidgetData.get(url, FeedHeadlines.LIMIT, 20000);
            List<String> parsed = FeedHeadlines.parse(data);
            titles = new JSONArray(parsed);
        } catch (Exception unavailable) {
            // Keep the last good headlines for this address.
        }
        synchronized (prefs) {
            if (!url.equals(address())) return;
            SharedPreferences.Editor editor = prefs.edit().putLong("checked", System.currentTimeMillis());
            if (titles != null) editor.putString("titles", titles.toString()).remove("error");
            else editor.putString("error", data == null ? "Download failed. Check the address or connection."
                    : "No readable titles. Use RSS, Atom or JSON with an items list.");
            editor.apply();
        }
    }
}
