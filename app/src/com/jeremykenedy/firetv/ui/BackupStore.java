package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;
import android.util.AtomicFile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/** Public TV backups remain accessible after the app is removed. */
public final class BackupStore {
    public static final String BACKUP_NAME = "fire-tv-ui-backup.txt";
    public static final String IMPORT_NAME = "fire-tv-ui-import.txt";
    private static final String NOTICE_SHOWN = "accessibility_consent_shown";
    static final int MAX_BYTES = 8 * 1024 * 1024;

    private enum Mode { REPLACE, FILL_MISSING, LAYOUT }

    private BackupStore() {
    }

    public static File file(boolean incoming) {
        return new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), incoming ? IMPORT_NAME : BACKUP_NAME);
    }

    public static boolean hasAccess() {
        return Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager();
    }

    static JSONObject portableSettings(Context context) throws JSONException {
        JSONObject data = new JSONObject();
        for (Map.Entry<String, ?> entry : preferences(context).getAll().entrySet()) {
            if (isPortable(entry.getKey())) {
                Object value = entry.getValue();
                data.put(entry.getKey(), value instanceof Set
                        ? new JSONArray((Set<?>) value) : value);
            }
        }
        return data;
    }

    public static void save(Context context) throws IOException, JSONException {
        requireAccess();
        JSONObject data = portableSettings(context);
        File target = file(false);
        File parent = target.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("The TV Downloads folder could not be created.");
        }
        byte[] bytes = data.toString(2).getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) {
            throw new IOException("This backup exceeds the 8 MB limit.");
        }
        AtomicFile backup = new AtomicFile(target);
        FileOutputStream stream = null;
        try {
            stream = backup.startWrite();
            stream.write(bytes);
            backup.finishWrite(stream);
        } catch (IOException error) {
            if (stream != null) {
                backup.failWrite(stream);
            }
            throw error;
        }
    }

    static void checkRestoreFile(boolean incoming) throws IOException {
        requireAccess();
        try (FileInputStream stream = new AtomicFile(file(incoming)).openRead()) {
            long size = stream.getChannel().size();
            if (size == 0) throw new IOException("This backup is empty.");
            if (size > MAX_BYTES) throw new IOException("This backup exceeds the 8 MB limit.");
        }
    }

    static Set<String> layoutApps(boolean incoming) throws IOException, JSONException {
        requireAccess();
        JSONObject data;
        try (FileInputStream stream = new AtomicFile(file(incoming)).openRead()) {
            data = new JSONObject(read(stream));
        }
        Set<String> apps = new java.util.TreeSet<>();
        String order = data.optString("display_order", "");
        if (order.isEmpty()) order = data.optString("app_order", "");
        for (String id : order.split(",")) addApp(apps, id);
        if (data.has("folders") && !data.getString("folders").isEmpty()) {
            JSONObject folders = new JSONObject(data.getString("folders"));
            Iterator<String> keys = folders.keys();
            while (keys.hasNext()) {
                JSONArray members = folders.getJSONObject(keys.next()).getJSONArray("apps");
                for (int i = 0; i < members.length(); i++) addApp(apps, members.getString(i));
            }
        }
        return apps;
    }

    private static void addApp(Set<String> apps, String id) throws JSONException {
        if (id.length() <= 255 && id.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")) apps.add(id);
        if (apps.size() > 4096) throw new JSONException("Too many app entries.");
    }

    public static void restore(Context context, boolean incoming) throws IOException, JSONException {
        restore(context, incoming, false);
    }

    static void restore(Context context, boolean incoming, boolean layoutOnly) throws IOException, JSONException {
        requireAccess();
        try (FileInputStream stream = new AtomicFile(file(incoming)).openRead()) {
            apply(context, read(stream), layoutOnly ? Mode.LAYOUT : Mode.REPLACE);
        }
    }

    public static void simpleSetup(Context context) throws IOException, JSONException {
        try (java.io.InputStream stream = context.getAssets().open("simple-setup.json")) {
            apply(context, inputIcons(context, read(stream)));
        }
        if (DeviceSettings.canWrite(context)) DeviceSettings.repair(context);
    }

    public static void freshSetup(Context context) throws IOException, JSONException {
        try {
            android.content.pm.PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            if (info.firstInstallTime != info.lastUpdateTime) return;
        } catch (android.content.pm.PackageManager.NameNotFoundException unavailable) {
            throw new IOException("The initial installation could not be identified.", unavailable);
        }
        Map<String, ?> existing = preferences(context).getAll();
        // A restored installation can have fresh timestamps and only part of its layout.
        for (String key : new String[] {"app_visibility", "app_order", "display_order", "apps_per_row",
                "folders", "folder_lock_pin", InputNameValues.SETTING, "factory_icon_packages",
                "icon_pack_package", "mode", "custom_gradient", "widgets_config"}) {
            if (existing.containsKey(key)) return;
        }
        try (java.io.InputStream stream = context.getAssets().open("simple-setup.json")) {
            apply(context, inputIcons(context, read(stream)), Mode.FILL_MISSING);
        }
    }

    private static String inputIcons(Context context, String contents) throws IOException, JSONException {
        JSONObject data = new JSONObject(contents);
        if (!data.has("app_visibility")) return contents;
        JSONObject apps = new JSONObject(data.getString("app_visibility"));
        for (String name : new String[] {"xbox-one.png", "wii-u.png"}) {
            File directory = new File(context.getFilesDir(), "input-icons");
            if (!directory.isDirectory() && !directory.mkdirs()) {
                throw new IOException("The input icon folder could not be created.");
            }
            File icon = new File(directory, name);
            try (java.io.InputStream stream = context.getAssets().open("input-icons/" + name);
                    FileOutputStream output = new FileOutputStream(icon)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = stream.read(buffer)) != -1) output.write(buffer, 0, count);
            }
            Iterator<String> keys = apps.keys();
            while (keys.hasNext()) {
                JSONObject entry = apps.optJSONObject(keys.next());
                if (entry != null && ("asset:input-icons/" + name)
                        .equals(entry.optString("customIconUri"))) {
                    entry.put("customIconUri", android.net.Uri.fromFile(icon).toString());
                }
            }
        }
        return data.put("app_visibility", apps.toString()).toString();
    }

    private static String read(java.io.InputStream stream) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = stream.read(buffer)) != -1) {
            if (result.size() + count > MAX_BYTES) {
                throw new IOException("This backup exceeds the 8 MB limit.");
            }
            result.write(buffer, 0, count);
        }
        return new String(result.toByteArray(), StandardCharsets.UTF_8);
    }

    static void apply(Context context, String contents) throws JSONException, IOException {
        apply(context, contents, Mode.REPLACE);
    }

    static void applyLayout(Context context, String contents) throws JSONException, IOException {
        apply(context, contents, Mode.LAYOUT);
    }

    private static void apply(Context context, String contents, Mode mode) throws JSONException, IOException {
        SharedPreferences prefs = preferences(context);
        JSONObject data = new JSONObject(contents);
        if (mode == Mode.LAYOUT) data = SavedSetupSettings.layoutFromBackup(data, prefs.getAll());
        if (data.length() == 0) {
            throw new JSONException("This backup contains no settings.");
        }
        if (data.has(FeaturedCardSize.SMART) && !(data.get(FeaturedCardSize.SMART) instanceof Boolean))
            throw new JSONException("Invalid smart fit setting.");
        if (data.has(FeaturedCardSize.CROP_LIMIT)) {
            Object limit = data.get(FeaturedCardSize.CROP_LIMIT);
            if (!limit.equals(FeaturedCardSize.limit(limit))) throw new JSONException("Invalid artwork crop limit.");
        }
        if (data.has(FeaturedCardSize.WIDGET_GAP)) {
            Object gap = data.get(FeaturedCardSize.WIDGET_GAP);
            if (!gap.equals(FeaturedCardSize.spacing(gap))) throw new JSONException("Invalid widget spacing.");
        }
        Object cardWidth = data.has(FeaturedCardSize.WIDTH) ? data.get(FeaturedCardSize.WIDTH) : null;
        Object cardHeight = data.has(FeaturedCardSize.HEIGHT) ? data.get(FeaturedCardSize.HEIGHT) : null;
        if (!FeaturedCardSize.valid(cardWidth, cardHeight)) throw new JSONException("Invalid channel card size.");
        if (mode == Mode.FILL_MISSING && (cardWidth != null || cardHeight != null)
                && prefs.getAll().containsKey(FeaturedCardSize.WIDTH) != prefs.getAll().containsKey(FeaturedCardSize.HEIGHT))
            throw new JSONException("The existing channel card size is incomplete.");
        String localRemote = prefs.getString(EquipmentControl.REMOTE, null);
        SharedPreferences.Editor editor = prefs.edit();
        if (mode == Mode.REPLACE) editor.clear();
        if (mode == Mode.LAYOUT && data.optBoolean(FeaturedCardSize.SMART)
                && !data.has(FeaturedCardSize.CROP_LIMIT)) editor.remove(FeaturedCardSize.CROP_LIMIT);
        JSONObject schema;
        try (java.io.InputStream stream = context.getAssets().open("preference-types.json")) {
            schema = new JSONObject(read(stream));
        }
        int restored = 0;
        Iterator<String> keys = data.keys();
        // Validate every value before committing any of the settings.
        while (keys.hasNext()) {
            String key = keys.next();
            if (!isPortable(key) || mode == Mode.FILL_MISSING && prefs.getAll().containsKey(key)) {
                continue;
            }
            Object value = data.get(key);
            if (InputNameValues.SETTING.equals(key)) {
                if (!(value instanceof String)) throw new JSONException("Invalid input names.");
                InputNameValues.parse((String) value);
            }
            if ((CardOrderRules.SETTING.equals(key) || FeedOrder.SETTING.equals(key)) && (!(value instanceof JSONArray)
                    || ((JSONArray) value).length() > CardOrderRules.LIMIT)) {
                throw new JSONException("Invalid featured card order.");
            }
            if (("hidden_featured_cards".equals(key) || "hidden_featured_series_labels".equals(key)
                    || FeaturedCardTiming.OVERRIDES.equals(key)) && !(value instanceof JSONArray)) {
                throw new JSONException("Wrong value type in setting: " + key);
            }
            if (FeaturedCardTiming.SETTING.equals(key)
                    && (!(value instanceof Integer)
                            || FeaturedCardTiming.seconds((Integer) value) != (Integer) value)) {
                throw new JSONException("Invalid featured artwork rotation time.");
            }
            if (MenuMotionOptions.SETTING.equals(key) && !MenuMotionOptions.valid(value)) {
                throw new JSONException("Invalid settings transition style.");
            }
            if ("wallpaper_clock".equals(key) && !SavedSetupSettings.validWallpaperClock(value)) {
                throw new JSONException("Invalid wallpaper clock.");
            }
            if ("wallpaper_idle_seconds".equals(key) && !SavedSetupSettings.IDLE_TIMES.contains(value)) {
                throw new JSONException("Invalid wallpaper delay.");
            }
            if ("panorama_columns".equals(key) && !SavedSetupSettings.validPanoramaColumns(value)) {
                throw new JSONException("Invalid Panorama row size.");
            }
            if ("wall_columns".equals(key) && !SavedSetupSettings.validWallColumns(value)) {
                throw new JSONException("Invalid App wall column count.");
            }
            if ("home_layout".equals(key) && !SavedSetupSettings.validHomeLayout(value)) {
                throw new JSONException("Invalid Home layout.");
            }
            if ("app_scroll_direction".equals(key)
                    && !("vertical".equals(value) || "horizontal".equals(value))) {
                throw new JSONException("Invalid app scroll direction.");
            }
            if ("icon_focus_growth".equals(key)
                    && (!(value instanceof Integer) || (Integer) value < 0 || (Integer) value > 30)) {
                throw new JSONException("Invalid app focus growth.");
            }
            if ("icon_focus_shadow_size".equals(key)
                    && (!(value instanceof Integer) || (Integer) value < 1 || (Integer) value > 38)) {
                throw new JSONException("Invalid app focus shadow size.");
            }
            if ("icon_focus_duration_ms".equals(key)
                    && (!(value instanceof Integer) || !java.util.Arrays.asList(120, 180, 300).contains(value))) {
                throw new JSONException("Invalid app focus speed.");
            }
            if ("icon_focus_border_width".equals(key)
                    && (!(value instanceof Integer) || (Integer) value < 1 || (Integer) value > 6)) {
                throw new JSONException("Invalid app focus border width.");
            }
            if ("icon_focus_border_opacity".equals(key)
                    && (!(value instanceof Integer) || (Integer) value < 0 || (Integer) value > 100)) {
                throw new JSONException("Invalid app focus border opacity.");
            }
            if (LauncherText.SETTING.equals(key) && !LauncherText.SIZES.contains(value)) {
                throw new JSONException("Invalid launcher text size.");
            }
            if ("app_max_rows".equals(key)
                    && (!(value instanceof Integer) || (Integer) value < 0 || (Integer) value > 6)) {
                throw new JSONException("Invalid maximum app rows.");
            }
            if (MenuBackgroundOptions.STYLE.equals(key)
                    && (!(value instanceof String) || !java.util.Arrays.asList(MenuBackgroundOptions.STYLES).contains(value))) {
                throw new JSONException("Invalid animated menu background.");
            }
            if (MenuBackgroundOptions.SPEED.equals(key)
                    && (!(value instanceof Integer) || MenuBackgroundOptions.speed((Integer) value) != (Integer) value)) {
                throw new JSONException("Invalid menu animation speed.");
            }
            if ((MenuBackgroundOptions.INTENSITY.equals(key) || MenuBackgroundOptions.BRIGHTNESS.equals(key))
                    && (!(value instanceof Integer) || MenuBackgroundOptions.level((Integer) value) != (Integer) value)) {
                throw new JSONException("Invalid menu animation level.");
            }
            if (MenuBackgroundOptions.OVERLAY.equals(key)
                    && (!(value instanceof String) || !java.util.Arrays.asList(MenuBackgroundOptions.STYLES).contains(value))) {
                throw new JSONException("Invalid menu overlay.");
            }
            if ((MenuMotionOptions.REDUCED.equals(key) || MenuBackgroundOptions.FROZEN.equals(key) || MenuBackgroundOptions.OVERLAY_FROZEN.equals(key))
                    && !(value instanceof Boolean)) {
                throw new JSONException("Invalid motion choice.");
            }
            if (MenuBackgroundOptions.OVERLAY_SPEED.equals(key)
                    && (!(value instanceof Integer) || MenuBackgroundOptions.speed((Integer) value) != (Integer) value)) {
                throw new JSONException("Invalid overlay speed.");
            }
            if ((MenuBackgroundOptions.OVERLAY_INTENSITY.equals(key) || MenuBackgroundOptions.OVERLAY_OPACITY.equals(key))
                    && (!(value instanceof Integer) || MenuBackgroundOptions.level((Integer) value) != (Integer) value)) {
                throw new JSONException("Invalid overlay level.");
            }
            if ((MenuBackgroundOptions.PALETTE.equals(key) || MenuBackgroundOptions.OVERLAY_PALETTE.equals(key))
                    && (!(value instanceof String) || !((String) value).isEmpty() && HolidayThemes.find((String) value) == null)) {
                throw new JSONException("Invalid background or overlay colors.");
            }
            String expected = schema.optString(key, "");
            if ("Float".equals(expected) && value instanceof Number) {
                value = ((Number) value).floatValue();
            } else if ("Long".equals(expected) && value instanceof Number) {
                Number number = (Number) value;
                if (number.doubleValue() != number.longValue()) {
                    throw new JSONException("Invalid whole number in setting: " + key);
                }
                value = number.longValue();
            }
            boolean valid = expected.isEmpty()
                    || "Boolean".equals(expected) && value instanceof Boolean
                    || "String".equals(expected) && value instanceof String
                    || "StringSet".equals(expected) && value instanceof JSONArray
                    || "Int".equals(expected) && value instanceof Integer
                    || "Long".equals(expected) && value instanceof Long
                    || "Float".equals(expected) && value instanceof Number;
            if (!valid) {
                throw new JSONException("Wrong value type in setting: " + key);
            }
            if (value instanceof Boolean) {
                editor.putBoolean(key, (Boolean) value);
            } else if (value instanceof Integer) {
                editor.putInt(key, (Integer) value);
            } else if (value instanceof Long) {
                editor.putLong(key, (Long) value);
            } else if (value instanceof Number) {
                float number = ((Number) value).floatValue();
                if (Float.isInfinite(number) || Float.isNaN(number)) {
                    throw new JSONException("Invalid number in setting: " + key);
                }
                editor.putFloat(key, number);
            } else if (value instanceof String) {
                editor.putString(key, (String) value);
            } else if (value instanceof JSONArray) {
                JSONArray array = (JSONArray) value;
                if (("hidden_featured_cards".equals(key) || "hidden_featured_series_labels".equals(key))
                        && array.length() > 2048) {
                    throw new JSONException("Too many hidden featured cards.");
                }
                Set<String> strings = new HashSet<>();
                for (int i = 0; i < array.length(); i++) {
                    if (!(array.get(i) instanceof String)) {
                        throw new JSONException("Invalid list in setting: " + key);
                    }
                    if ("hidden_featured_cards".equals(key)
                            && !array.getString(i).matches("[a-f0-9]{64}")) {
                        throw new JSONException("Invalid hidden featured card identity.");
                    }
                    if ("hidden_featured_series_labels".equals(key)
                            && !FeaturedCardRules.validSeriesLabel(array.getString(i)))
                        throw new JSONException("Invalid hidden show label.");
                    if ((CardOrderRules.SETTING.equals(key) || FeedOrder.SETTING.equals(key))
                            && !CardOrderRules.valid(array.getString(i)))
                        throw new JSONException("Invalid featured card position.");
                    strings.add(array.getString(i));
                }
                if (FeaturedCardTiming.OVERRIDES.equals(key)
                        && (strings.size() != array.length() || !FeaturedCardTiming.validOverrides(strings))) {
                    throw new JSONException("Invalid channel card timers.");
                }
                if (HomeContentOrderRules.SETTING.equals(key)
                        && (strings.size() != array.length() || !HomeContentOrderRules.valid(strings)))
                    throw new JSONException("Invalid widgets and cards order.");
                editor.putStringSet(key, strings);
            } else {
                throw new JSONException("Invalid value in setting: " + key);
            }
            restored++;
        }
        if (restored == 0) {
            throw new JSONException("This backup contains no restorable settings.");
        }
        if (mode == Mode.REPLACE) {
            Object notice = prefs.getAll().get(NOTICE_SHOWN);
            if (notice instanceof Boolean) editor.putBoolean(NOTICE_SHOWN, (Boolean) notice);
        }
        if (localRemote != null) {
            editor.putString(EquipmentControl.REMOTE, localRemote);
        }
        editor.putBoolean("is_premium", true);
        // A failed disk write can still publish the new values in memory.
        Map<String, ?> previous = new HashMap<>(prefs.getAll());
        if (!editor.commit()) {
            if (!rollback(prefs, previous)) {
                throw new IOException("The TV could not confirm your previous settings were saved. "
                        + "Check available storage before trying again.");
            }
            throw new IOException("The TV could not save the restored settings. Your previous settings were kept.");
        }
        try {
            context.sendBroadcast(new Intent("com.jeremykenedy.firetv.ui.PREFS_CHANGED")
                    .setPackage(context.getPackageName()));
        } catch (RuntimeException ignored) {
            // Restored settings remain saved if notification delivery is unavailable.
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean rollback(SharedPreferences prefs, Map<String, ?> previous) {
        SharedPreferences.Editor editor = prefs.edit().clear();
        for (Map.Entry<String, ?> entry : previous.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof String) editor.putString(key, (String) value);
            else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
            else if (value instanceof Integer) editor.putInt(key, (Integer) value);
            else if (value instanceof Long) editor.putLong(key, (Long) value);
            else if (value instanceof Float) editor.putFloat(key, (Float) value);
            else if (value instanceof Set) editor.putStringSet(key, (Set<String>) value);
            else return false;
        }
        return editor.commit() && previous.equals(prefs.getAll());
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE);
    }

    private static boolean isPortable(String key) {
        return !key.equals("is_premium") && !key.equals("PREF_IS_PREMIUM")
                && !key.equals(EquipmentControl.REMOTE)
                && !key.equals(NOTICE_SHOWN)
                && !key.equals("fire_tv_ui_preset_undo")
                && !key.startsWith("fire_tv_ui_preview_")
                && !key.startsWith("fire_tv_ui_tv_sleep_")
                && !key.equals("app_launch_count") && !key.equals("rate_app_shown")
                && !key.equals("aerial_json_cache") && !key.equals("subreddit_wallpaper_urls");
    }

    private static void requireAccess() throws IOException {
        if (!hasAccess()) {
            throw new IOException("Allow TV backup access using the Fire TV CLI installer.");
        }
    }
}
