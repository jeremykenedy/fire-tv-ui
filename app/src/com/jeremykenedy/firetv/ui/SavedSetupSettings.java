package com.jeremykenedy.firetv.ui;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Only launcher presentation choices belong to a saved setup. */
final class SavedSetupSettings {
    private static final Map<String, String> TYPES = types();

    private SavedSetupSettings() {}

    static final java.util.List<Integer> IDLE_TIMES = Arrays.asList(0, 10, 20, 30, 60, 120, 300);

    static boolean validWallpaperClock(Object value) {
        return value instanceof Integer && (Integer) value >= 0 && (Integer) value <= 6;
    }

    static boolean validPanoramaColumns(Object value) {
        return value instanceof Integer && (Integer) value >= 4 && (Integer) value <= 8;
    }

    static boolean validWallColumns(Object value) {
        return value instanceof Integer && (Integer) value >= 5 && (Integer) value <= 10;
    }

    static boolean validHomeLayout(Object value) {
        return "classic".equals(value) || "dock".equals(value) || "wall".equals(value);
    }

    private static Map<String, String> types() {
        Map<String, String> result = new LinkedHashMap<>();
        add(result, "String", "app_order", "app_visibility", "channel_visibility", "custom_gradient",
                "custom_wallpaper_uri", "custom_video_uri", "display_order", "favorites_bg_mode", "folders",
                "icon_pack_package", "mode", "size", "status_bar_position", "status_bar_weather_loc",
                "status_bar_weather_unit", "subreddit_wallpaper_name", "widgets_config",
                "menu_animation", "menu_transition_style", "home_layout", "app_scroll_direction", "icon_focus_style",
                "menu_background_palette", "menu_overlay", "menu_overlay_palette", "input_names");
        add(result, "Boolean", "blur_favorites_background", "blur_on_scroll", "enable_widgets", "mix_widgets_and_cards", "reserve_card_positions",
                FeaturedCardSize.FIT, FeaturedCardSize.SMART, "hide_favorites_background", "hide_status_bar_unless_focused",
                "hide_watch_next", "hide_watch_next_titles", "icon_shadow", "keep_dock_bottom",
                "mini_mode", "minimal_status_bar", "poster_mode", "show_all_apps_button",
                "text_outside_cards", "tinted_status_bar", "use_24h_clock", "white_border",
                "menu_animation_frozen", "menu_overlay_frozen");
        add(result, "Int", "wall_columns", "panorama_columns", "wallpaper_idle_seconds", "wallpaper_clock", FeaturedCardSize.CROP_LIMIT, FeaturedCardSize.WIDGET_GAP, "apps_per_row", "app_max_rows", "featured_card_width_dp", "featured_card_height_dp", "featured_rotation_seconds", "icon_radius",
                "menu_animation_speed", "menu_animation_intensity", "menu_animation_brightness",
                "icon_focus_background", "icon_focus_border", "icon_focus_growth", "icon_focus_shadow_size", "icon_focus_duration_ms", "icon_focus_border_opacity", "icon_focus_border_width", "menu_overlay_speed",
                "menu_overlay_intensity", "menu_overlay_opacity");
        add(result, "StringSet", "home_content_order", "featured_card_order", "featured_feed_order", "hidden_featured_cards", "hidden_featured_series_labels",
                "featured_feed_rotation_seconds", "factory_icon_packages");
        return result;
    }

    private static boolean isColor(String key) {
        return key.matches("color_[a-zA-Z0-9_]{1,100}");
    }

    private static void add(Map<String, String> target, String type, String... keys) {
        for (String key : keys) target.put(key, type);
    }

    static JSONObject layoutFromBackup(JSONObject data, Map<String, ?> local) throws JSONException {
        JSONObject layout = new JSONObject();
        JSONArray keys = new JSONArray();
        for (java.util.Iterator<String> it = data.keys(); it.hasNext();) {
            String key = it.next();
            if (InputNameValues.SETTING.equals(key) || (!TYPES.containsKey(key) && !isColor(key))) continue;
            keys.put(key);
            layout.put(key, data.get(key));
        }
        validate(new JSONObject().put("keys", keys).put("values", layout));
        if (layout.has("app_visibility")) {
            JSONObject apps = new JSONObject(layout.getString("app_visibility"));
            JSONObject existing = local.containsKey("app_visibility")
                    ? new JSONObject((String) local.get("app_visibility")) : new JSONObject();
            for (java.util.Iterator<String> it = apps.keys(); it.hasNext();) {
                if (InputNameValues.input(it.next())) it.remove();
            }
            for (java.util.Iterator<String> it = existing.keys(); it.hasNext();) {
                String key = it.next();
                if (InputNameValues.input(key)) apps.put(key, existing.get(key));
            }
            layout.put("app_visibility", apps.toString());
        }
        if (layout.has("factory_icon_packages")) {
            JSONArray packages = layout.getJSONArray("factory_icon_packages");
            JSONArray merged = new JSONArray();
            for (int i = 0; i < packages.length(); i++) {
                String name = packages.getString(i);
                if (!InputNameValues.input(name)) merged.put(name);
            }
            Object current = local.get("factory_icon_packages");
            if (current instanceof Set) for (Object item : (Set<?>) current) {
                if (item instanceof String && InputNameValues.input((String) item)) merged.put(item);
            }
            layout.put("factory_icon_packages", merged);
        }
        return layout;
    }

    static JSONObject capture(Map<String, ?> preferences) throws JSONException {
        JSONObject values = new JSONObject();
        Set<String> keys = new LinkedHashSet<>(TYPES.keySet());
        for (String key : preferences.keySet()) if (isColor(key)) keys.add(key);
        for (String key : keys) {
            if (!preferences.containsKey(key)) continue;
            Object value = preferences.get(key);
            if (value instanceof Set) value = new JSONArray((Set<?>) value);
            values.put(key, value);
        }
        JSONObject snapshot = new JSONObject().put("keys", new JSONArray(keys)).put("values", values);
        validate(snapshot);
        return snapshot;
    }

    static Map<String, Object> validate(JSONObject snapshot) throws JSONException {
        if (snapshot == null || snapshot.length() != 2) throw invalid();
        JSONArray keys = snapshot.getJSONArray("keys");
        JSONObject values = snapshot.getJSONObject("values");
        if (keys.length() > TYPES.size() + 256) throw invalid();
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < keys.length(); i++) {
            Object item = keys.get(i);
            if (!(item instanceof String)) throw invalid();
            String key = (String) item;
            if ((!TYPES.containsKey(key) && !isColor(key)) || result.containsKey(key)) throw invalid();
            Object value = values.has(key) ? values.get(key) : null;
            if (value != null) value = validateValue(key, value);
            result.put(key, value);
        }
        for (java.util.Iterator<String> i = values.keys(); i.hasNext();) {
            if (!result.containsKey(i.next())) throw invalid();
        }
        Object limit = result.get(FeaturedCardSize.CROP_LIMIT);
        if (limit != null && !limit.equals(FeaturedCardSize.limit(limit))) throw invalid();
        if (Boolean.TRUE.equals(result.get(FeaturedCardSize.SMART)) && limit == null) {
            result.put(FeaturedCardSize.CROP_LIMIT, null);
        }
        Object gap = result.get(FeaturedCardSize.WIDGET_GAP);
        if (gap != null && !gap.equals(FeaturedCardSize.spacing(gap))) throw invalid();
        if (!FeaturedCardSize.valid(result.get(FeaturedCardSize.WIDTH), result.get(FeaturedCardSize.HEIGHT))) throw invalid();
        if (result.containsKey(FeaturedCardSize.WIDTH) != result.containsKey(FeaturedCardSize.HEIGHT)) throw invalid();
        return result;
    }

    private static Object validateValue(String key, Object value) throws JSONException {
        String type = isColor(key) ? "Int" : TYPES.get(key);
        boolean valid = "String".equals(type) && value instanceof String
                || "Boolean".equals(type) && value instanceof Boolean
                || "Int".equals(type) && value instanceof Integer
                || "StringSet".equals(type) && value instanceof JSONArray;
        if (!valid) throw invalid();
        if (value instanceof String && ((String) value).length() > 1024 * 1024) throw invalid();
        if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            if (array.length() > 2048) throw invalid();
            Set<String> strings = new LinkedHashSet<>();
            for (int i = 0; i < array.length(); i++) {
                Object item = array.get(i);
                if (!(item instanceof String) || ((String) item).length() > 4096 || !strings.add((String) item)) throw invalid();
            }
            value = strings;
        }
        if (HomeContentOrderRules.SETTING.equals(key)
                && !HomeContentOrderRules.valid((Set<String>) value)) throw invalid();
        if ("hidden_featured_series_labels".equals(key)) {
            for (String label : (Set<String>) value)
                if (!FeaturedCardRules.validSeriesLabel(label)) throw invalid();
        }
        if ("featured_rotation_seconds".equals(key) && ((Integer) value < 0 || (Integer) value > 86400)) throw invalid();
        if ("icon_focus_growth".equals(key) && ((Integer) value < 0 || (Integer) value > 30)) throw invalid();
        if ("icon_focus_shadow_size".equals(key) && ((Integer) value < 1 || (Integer) value > 38)) throw invalid();
        if ("icon_focus_duration_ms".equals(key) && !Arrays.asList(120, 180, 300).contains(value)) throw invalid();
        if ("icon_focus_border_width".equals(key) && ((Integer) value < 1 || (Integer) value > 6)) throw invalid();
        if ("icon_focus_border_opacity".equals(key) && ((Integer) value < 0 || (Integer) value > 100)) throw invalid();
        if ("app_max_rows".equals(key) && ((Integer) value < 0 || (Integer) value > 6)) throw invalid();
        if ("wallpaper_clock".equals(key) && !validWallpaperClock(value)) throw invalid();
        if ("wallpaper_idle_seconds".equals(key) && !IDLE_TIMES.contains(value)) throw invalid();
        if ("panorama_columns".equals(key) && !validPanoramaColumns(value)) throw invalid();
        if ("wall_columns".equals(key) && !validWallColumns(value)) throw invalid();
        if ("home_layout".equals(key) && !validHomeLayout(value)) throw invalid();
        if ("app_scroll_direction".equals(key) && !Arrays.asList("vertical", "horizontal").contains(value)) throw invalid();
        if ("menu_transition_style".equals(key) && !Arrays.asList("default", "none", "fade", "slide").contains(value)) throw invalid();
        if ("featured_feed_rotation_seconds".equals(key)) {
            if (!FeaturedCardTiming.validOverrides((Set<?>) value)) throw invalid();
        }
        if ("app_visibility".equals(key)) new JSONObject((String) value);
        if ("input_names".equals(key)) InputNameValues.parse((String) value);
        return value;
    }

    static Map<String, Object> grid(JSONObject snapshot) throws JSONException {
        Map<String, Object> values = validate(snapshot);
        Object layout = values.get("home_layout");
        if ("dock".equals(layout) || "wall".equals(layout)) {
            String columns = "dock".equals(layout) ? "panorama_columns" : "wall_columns";
            values.keySet().retainAll(Arrays.asList("home_layout", columns));
            return values;
        }
        values.keySet().retainAll(Arrays.asList("home_layout", "apps_per_row", "app_scroll_direction", "app_max_rows"));
        Integer columns = (Integer) values.get("apps_per_row");
        if (values.isEmpty() || columns != null && (columns < 1 || columns > 20)) throw invalid();
        return values;
    }

    static Map<String, Object> appearance(JSONObject snapshot) throws JSONException {
        Map<String, Object> result = validate(snapshot);
        result.keySet().retainAll(Arrays.asList(
                "menu_animation", "menu_animation_speed", "menu_animation_intensity", "menu_animation_brightness",
                "menu_animation_frozen", "menu_background_palette", "menu_overlay", "menu_overlay_speed",
                "menu_overlay_intensity", "menu_overlay_opacity", "menu_overlay_frozen", "menu_overlay_palette",
                "icon_focus_style", "icon_focus_background", "icon_focus_border", "icon_focus_border_width",
                "icon_focus_border_opacity", "icon_focus_growth", "icon_focus_shadow_size", "icon_focus_duration_ms",
                "white_border", AppearancePresets.PANEL_FOCUS));
        // Unlike other setup keys, the default panel color is omitted entirely when saving.
        if (!result.containsKey(AppearancePresets.PANEL_FOCUS)) result.put(AppearancePresets.PANEL_FOCUS, null);
        return result;
    }

    static Map<String, Object> toApply(JSONObject snapshot, Map<String, ?> current, boolean icons) throws JSONException {
        Map<String, Object> result = validate(snapshot);
        for (String key : current.keySet()) if (isColor(key) && !result.containsKey(key)) result.put(key, null);
        if (!icons) {
            result.remove("icon_pack_package");
            result.remove("factory_icon_packages");
            if (result.containsKey("app_visibility")) {
                Object saved = result.get("app_visibility");
                Object present = current.get("app_visibility");
                JSONObject target = new JSONObject(saved == null ? "{}" : (String) saved);
                JSONObject source = new JSONObject(present == null ? "{}" : (String) present);
                Set<String> ids = new LinkedHashSet<>();
                for (java.util.Iterator<String> i = target.keys(); i.hasNext();) ids.add(i.next());
                for (java.util.Iterator<String> i = source.keys(); i.hasNext();) ids.add(i.next());
                for (String id : ids) {
                    JSONObject old = source.optJSONObject(id), next = target.optJSONObject(id);
                    if (next == null) next = new JSONObject();
                    if (old != null && old.has("customIconUri")) next.put("customIconUri", old.get("customIconUri"));
                    else next.remove("customIconUri");
                    if (next.length() > 0) target.put(id, next);
                }
                result.put("app_visibility", saved == null && target.length() == 0 ? null : target.toString());
            }
        }
        return result;
    }

    static void apply(SharedPreferences preferences, Map<String, Object> values) throws IOException {
        Map<String, ?> current = preferences.getAll();
        Map<String, Object> before = new LinkedHashMap<>();
        for (String key : values.keySet()) before.put(key, current.get(key));
        if (!edit(preferences, values).commit()) {
            edit(preferences, before).commit();
            throw new IOException("The setup could not be saved. Your saved setups are still available. Please try again.");
        }
    }

    private static SharedPreferences.Editor edit(SharedPreferences preferences, Map<String, ?> values) {
        SharedPreferences.Editor edit = preferences.edit();
        for (Map.Entry<String, ?> entry : values.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (value == null) edit.remove(key);
            else if (value instanceof String) edit.putString(key, (String) value);
            else if (value instanceof Boolean) edit.putBoolean(key, (Boolean) value);
            else if (value instanceof Integer) edit.putInt(key, (Integer) value);
            else if (value instanceof Set) {
                Set<String> strings = new LinkedHashSet<>();
                for (Object item : (Set<?>) value) strings.add((String) item);
                edit.putStringSet(key, strings);
            }
            else throw new IllegalArgumentException("Unsupported saved setup value.");
        }
        return edit;
    }

    private static JSONException invalid() {
        return new JSONException("This saved setup contains invalid settings. No settings were applied.");
    }
}
