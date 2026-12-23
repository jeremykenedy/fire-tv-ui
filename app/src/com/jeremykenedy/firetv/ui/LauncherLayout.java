package com.jeremykenedy.firetv.ui;

import android.content.SharedPreferences;
import android.app.Activity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class LauncherLayout {
    static final String COLUMNS = "apps_per_row";
    static final int DEFAULT_COLUMNS = 5;
    static final int[] PRESETS = {3, 4, 5, 6, 7, 8, 10, 12};
    static final String DIRECTION = "app_scroll_direction";
    static final String MAX_ROWS = "app_max_rows";
    private static SharedPreferences current;
    private static final WeakHashMap<Activity, String> layouts = new WeakHashMap<>();

    private LauncherLayout() {}

    public static List<String> uniqueOrder(List<String> saved) {
        return new ArrayList<>(new LinkedHashSet<>(saved));
    }

    public static <T> Map<String, T> updatedVisibility(Map<String, T> saved, Map<String, T> edited) {
        Map<String, T> result = new LinkedHashMap<>(saved);
        result.putAll(edited);
        return result;
    }

    public static List<String> removeFromFolder(List<String> saved, String folder, String app, boolean keepFolder) {
        List<String> result = uniqueOrder(saved);
        result.remove(app);
        int index = result.indexOf(folder);
        if (index < 0) {
            result.add(app);
        } else if (keepFolder) {
            result.add(index + 1, app);
        } else {
            result.set(index, app);
        }
        return result;
    }

    public static String savedOrder(SharedPreferences preferences) {
        String saved = preferences.getString("display_order", "");
        return saved.isEmpty() ? preferences.getString("app_order", "") : saved;
    }

    public static ArrayList<String> movedOrder(SharedPreferences preferences, List<String> visible) {
        String saved = savedOrder(preferences);
        LinkedHashSet<String> available = new LinkedHashSet<>(visible);
        ArrayList<String> result = new ArrayList<>();
        int next = 0;
        // Fill the visible slots in remote order, leaving unavailable tiles in place.
        for (String id : uniqueOrder(Arrays.asList(saved.split(",")))) {
            if (!id.isEmpty()) result.add(available.contains(id) ? visible.get(next++) : id);
        }
        result.addAll(visible.subList(next, visible.size()));
        return result;
    }

    static int parseColumns(String value) {
        int columns;
        try {
            columns = Integer.parseInt(value.trim());
        } catch (RuntimeException invalid) {
            throw new IllegalArgumentException("Enter a whole number from 3 to 12.");
        }
        if (columns < 3 || columns > 12) {
            throw new IllegalArgumentException("Choose between 3 and 12 apps per row.");
        }
        return columns;
    }

    public static Integer columns(SharedPreferences preferences) {
        int value = preferences.getInt(COLUMNS, DEFAULT_COLUMNS);
        return Integer.valueOf(value > 0 && value <= 20 ? value : DEFAULT_COLUMNS);
    }

    public static void created(Activity activity) {
        current = DeviceSettings.prefs(activity);
        layouts.put(activity, signature(current));
    }

    public static void resumed(Activity activity) {
        current = DeviceSettings.prefs(activity);
        String selected = signature(current);
        String previous = layouts.put(activity, selected);
        if (previous != null && !previous.equals(selected)) activity.recreate();
    }

    private static String signature(SharedPreferences preferences) {
        return horizontal(preferences) + ":" + maximumRows(preferences)
                + ":" + preferences.getInt(LauncherText.SETTING, 0) + ":" + settingsFocus();
    }

    private static boolean reducedMotion() {
        return current != null && current.getBoolean(MenuMotionOptions.REDUCED, false);
    }

    public static float settingsScale() {
        return reducedMotion() ? 1f : 1.05f;
    }

    public static int settingsDuration() {
        return reducedMotion() ? 0 : 150;
    }

    public static long settingsBackground() {
        int color = settingsFocus();
        if (color == AppearancePresets.LAGOON) return 0xff0b1c29L;
        return color == AppearancePresets.HIGH_CONTRAST ? 0xff000000L : 0xff3b3b3bL;
    }

    public static int settingsFocus() {
        return current == null ? 0xffffffff
                : AppearancePresets.panelColor(current.getInt(AppearancePresets.PANEL_FOCUS, 0));
    }

    public static float settingsLabelAlpha(float normal) {
        return settingsFocus() == AppearancePresets.HIGH_CONTRAST ? 1f : normal;
    }

    static boolean horizontal(SharedPreferences preferences) {
        return "horizontal".equals(preferences.getString(DIRECTION, "vertical"));
    }

    public static boolean horizontal() {
        return current != null && horizontal(current);
    }

    public static boolean expandHomeApps() {
        return horizontal() && !current.getBoolean("show_all_apps_button", false);
    }

    public static boolean multipleHomeRows() {
        return expandHomeApps() && maximumRows(current) > 1;
    }

    static int maximumRows(SharedPreferences preferences) {
        int rows = preferences.getInt(MAX_ROWS, 0);
        return rows >= 1 && rows <= 6 ? rows : 1;
    }

    public static int gridColumns(int apps, int visibleColumns) {
        if (!horizontal()) return visibleColumns;
        return horizontalColumns(apps, visibleColumns, maximumRows(current));
    }

    public static float folderInset() {
        if (current == null || current.getString("folders", "").length() <= 2) return 0f;
        // Allow for 30% growth at the edges of a 960 dp TV layout and the existing dock margin.
        return Math.max(0f, 144f / columns(current) - 12f);
    }

    public static float tileGap(float original) {
        return Math.max(original, folderInset() + 14f);
    }

    public static float gridWidth(float width) {
        return Math.max(1f, width - (horizontal() ? 64f : 2 * folderInset()));
    }

    static int horizontalColumns(int apps, int visibleColumns, int rows) {
        if (apps < 0 || visibleColumns < 1 || rows < 1 || rows > 6) {
            throw new IllegalArgumentException("Invalid app grid dimensions.");
        }
        return Math.max(visibleColumns, apps / rows + (apps % rows == 0 ? 0 : 1));
    }

}
