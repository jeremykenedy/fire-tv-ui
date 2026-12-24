package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class HomeContentOrder {
    static final String MIXED = "mix_widgets_and_cards";
    private static final String RESERVE = "reserve_card_positions";
    private static Context context;

    private HomeContentOrder() {}

    public static void initialize(Context value) { context = value.getApplicationContext(); }
    public static boolean enabled() { return context != null && enabled(context); }
    static boolean enabled(Context value) { return DeviceSettings.prefs(value).getBoolean(MIXED, false); }
    public static int columnWidth() { return Math.max(120, (context.getResources().getConfiguration().screenWidthDp - 112) / 4); }
    public static String columnKey(int index) { return HomeContentOrderRules.column(index); }
    public static String feedKey(String source, long channel) { return FeaturedGroups.feedKey(source, channel); }
    static Set<String> saved(Context value) {
        return DeviceSettings.prefs(value).getStringSet(HomeContentOrderRules.SETTING, Collections.<String>emptySet());
    }
    public static List<String> order(List<String> available) {
        return order(available, false);
    }

    private static List<String> order(List<String> available, boolean reserve) {
        try {
            Set<String> positions = DashboardRotation.order(saved(context));
            return reserve ? HomeContentOrderRules.all(positions, available) : HomeContentOrderRules.visible(positions, available);
        }
        catch (IllegalArgumentException | IllegalStateException invalid) { return new ArrayList<>(available); }
    }

    public static List<HomeContentSlot> slots(String[] feedKeys) {
        Map<String, HomeContentSlot> slots = new LinkedHashMap<>();
        for (int i = 0; i < 4; i++) {
            String key = columnKey(i);
            slots.put(key, new HomeContentSlot(key, i, -1));
        }
        boolean cards = !DeviceSettings.prefs(context).getBoolean("hide_watch_next", false);
        for (int i = 0; cards && i < feedKeys.length; i++) {
            String key = feedKeys[i];
            if (key == null) key = FeaturedCardRules.key("fire-tv-ui", false, "temporary-feed:" + i, "");
            slots.put(key, new HomeContentSlot(key, -1, i));
        }
        List<HomeContentSlot> result = new ArrayList<>();
        for (String key : order(new ArrayList<>(slots.keySet()), cards && reserve(context))) {
            HomeContentSlot slot = slots.get(key);
            if ((slot == null || slot.column < 0) && DashboardRotation.hidden(key)) continue;
            result.add(slot == null ? new HomeContentSlot(key, -1, -1) : slot);
        }
        return result;
    }

    static void enabled(Context value, boolean enabled) {
        setOption(value, MIXED, enabled);
    }

    static boolean reserve(Context value) { return DeviceSettings.prefs(value).getBoolean(RESERVE, false); }
    static void reserve(Context value, boolean enabled) { setOption(value, RESERVE, enabled); }

    private static void setOption(Context value, String key, boolean enabled) {
        SharedPreferences prefs = DeviceSettings.prefs(value);
        boolean present = prefs.contains(key);
        boolean previous = prefs.getBoolean(key, false);
        if (!prefs.edit().putBoolean(key, enabled).commit()) {
            SharedPreferences.Editor rollback = prefs.edit();
            if (present) rollback.putBoolean(key, previous); else rollback.remove(key);
            rollback.commit();
            throw new IllegalStateException("The widgets and cards setting could not be saved.");
        }
    }

    static void move(Context value, List<FeedOrder.Feed> entries, String key, int direction) {
        List<String> available = new ArrayList<>();
        for (FeedOrder.Feed entry : entries) if (entry.available) available.add(entry.key);
        save(value, HomeContentOrderRules.move(saved(value), available, key, direction));
    }

    static void reset(Context value) { save(value, Collections.<String>emptySet()); }

    private static void save(Context value, Set<String> next) {
        SharedPreferences prefs = DeviceSettings.prefs(value);
        boolean present = prefs.contains(HomeContentOrderRules.SETTING);
        Set<String> previous = new java.util.LinkedHashSet<>(saved(value));
        if (!prefs.edit().putStringSet(HomeContentOrderRules.SETTING, next).commit()) {
            SharedPreferences.Editor rollback = prefs.edit();
            if (present) rollback.putStringSet(HomeContentOrderRules.SETTING, previous);
            else rollback.remove(HomeContentOrderRules.SETTING);
            rollback.commit();
            throw new IllegalStateException("The widgets and cards order could not be saved.");
        }
    }

    static List<FeedOrder.Feed> read(Context value, List<FeedOrder.Feed> feeds) {
        Map<String, FeedOrder.Feed> entries = new LinkedHashMap<>();
        JSONArray columns;
        try { columns = new JSONArray(DeviceSettings.prefs(value).getString("widgets_config", "[]")); }
        catch (Exception unavailable) { columns = new JSONArray(); }
        for (int i = 0; i < 4; i++) {
            List<String> names = new ArrayList<>();
            JSONArray widgets = columns.optJSONArray(i);
            if (widgets != null) for (int j = 0; j < widgets.length(); j++) {
                JSONObject widget = widgets.optJSONObject(j);
                if (widget != null) {
                    String type = widget.optString("type", "Empty");
                    if (!"Empty".equals(type)) names.add(widgetName(type));
                }
            }
            String name = names.isEmpty() ? "empty" : android.text.TextUtils.join(" + ", names);
            String key = columnKey(i);
            entries.put(key, new FeedOrder.Feed(key, "Widget column " + (i + 1) + ": " + name));
        }
        for (FeedOrder.Feed feed : feeds) entries.put(feed.key, feed);
        List<FeedOrder.Feed> result = new ArrayList<>();
        List<String> order;
        try { order = HomeContentOrderRules.all(saved(value), new ArrayList<>(entries.keySet())); }
        catch (IllegalStateException full) { order = new ArrayList<>(entries.keySet()); }
        for (String key : order) {
            FeedOrder.Feed entry = entries.get(key);
            result.add(entry == null ? new FeedOrder.Feed(key, "Unavailable saved card feed", false) : entry);
        }
        return result;
    }

    static String widgetName(String type) {
        if ("AirQuality".equals(type)) return "Air Quality and UV";
        if ("Hourly".equals(type)) return "Hourly Forecast";
        if ("SunMoon".equals(type)) return "Sun and Moon";
        if ("Radar".equals(type)) return "Weather Radar";
        if ("Agenda".equals(type)) return "Calendar Agenda";
        if ("Network".equals(type)) return "Network Status";
        if ("Notes".equals(type)) return "Notes and Lists";
        if ("CustomFeed".equals(type)) return "Custom feed";
        if ("ClockWeather".equals(type)) return "Clock and Weather";
        if ("DailyWord".equals(type)) return "Word of the Day";
        if ("WhatToWatch".equals(type)) return "What to Watch";
        if ("PlexRecent".equals(type)) return "Plex recent additions";
        if ("LiveFavorites".equals(type)) return "Live TV favorites";
        if ("NatureCam".equals(type)) return "Nature webcams";
        if ("Deliveries".equals(type)) return "Package tracking";
        if ("Commute".equals(type)) return "Commute and transit";
        if ("ReleaseDates".equals(type)) return "Movie and game releases";
        if ("ServerStatus".equals(type)) return "Home server";
        if ("FavoriteTitles".equals(type)) return "Favorite titles";
        if ("LocalEvents".equals(type)) return "Local events";
        if ("DailyComic".equals(type)) return "Daily comic";
        if ("MusicVisualizer".equals(type)) return "Music visualizer";
        if ("SmartLights".equals(type)) return "Smart-home favorites";
        if ("SharedTitles".equals(type)) return "Shared titles";
        if ("Tonight".equals(type)) return "Tonight watchlist";
        if ("Ambient".equals(type)) return "Ambient audio";
        if ("Recipe".equals(type)) return "Recipe of the Day";
        if ("Reminders".equals(type)) return "Household reminders";
        if ("Slideshow".equals(type)) return "Household slideshow";
        if ("RamMonitor".equals(type)) return "RAM Monitor";
        if ("LcdWeatherClock".equals(type)) return "LCD Weather Clock";
        return type.replaceAll("([a-z])([A-Z0-9])", "$1 $2").replace("Rss", "RSS");
    }
}
