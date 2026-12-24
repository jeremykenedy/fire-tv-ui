package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import com.jeremykenedy.firetv.ui.FeedHeadlines.Story;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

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

    private List<String> hidden() {
        String saved = prefs.getString("hidden", "");
        List<String> keys = new ArrayList<>();
        if (!saved.isEmpty()) keys.addAll(Arrays.asList(saved.split(",")));
        return keys;
    }

    boolean hasHidden() { return prefs.contains("hidden"); }

    void restore() { prefs.edit().remove("hidden").apply(); }

    void hide(Story story) {
        List<String> keys = hidden();
        if (keys.contains(story.key)) return;
        if (keys.size() >= 200) keys.remove(0);
        keys.add(story.key);
        prefs.edit().putString("hidden", TextUtils.join(",", keys)).apply();
    }

    List<Story> items() {
        List<Story> visible = new ArrayList<>();
        List<String> hidden = hidden();
        try {
            JSONArray entries = new JSONArray(prefs.getString("titles", "[]"));
            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.optJSONObject(i);
                // Earlier versions saved an array of plain titles.
                Story story = entry == null ? new Story(entries.getString(i), "")
                        : new Story(entry.getString("title"), entry.optString("url", ""));
                if (!hidden.contains(story.key)) visible.add(story);
            }
        } catch (Exception invalid) {
            visible.clear();
        }
        return visible;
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
            JSONArray entries = new JSONArray();
            for (Story story : FeedHeadlines.parse(data))
                entries.put(new JSONObject().put("title", story.title).put("url", story.url));
            titles = entries;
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
