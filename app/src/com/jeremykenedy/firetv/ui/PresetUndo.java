package com.jeremykenedy.firetv.ui;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

final class PresetUndo {
    private static final String KEY = "fire_tv_ui_preset_undo";

    private PresetUndo() {}

    static void apply(SharedPreferences prefs, int choice) throws IOException {
        Map<String, ?> current = prefs.getAll();
        Map<String, Object> preset = AppearancePresets.values(choice);
        if (matches(current, preset)) return;
        try {
            JSONObject before = new JSONObject();
            for (String key : preset.keySet()) before.put(key, current.get(key));
            JSONObject snapshot = new JSONObject().put("keys", new JSONArray(preset.keySet())).put("values", before);
            SavedSetupSettings.validate(snapshot);
            preset.put(KEY, new JSONObject().put("choice", choice).put("before", snapshot).toString());
            SavedSetupSettings.apply(prefs, preset);
        } catch (JSONException invalid) {
            throw new IOException("Could not save the previous appearance. The preset was not applied.", invalid);
        }
    }

    static boolean available(SharedPreferences prefs) {
        return previous(prefs) != null;
    }

    static void restore(SharedPreferences prefs) throws IOException {
        Map<String, Object> previous = previous(prefs);
        if (previous == null) throw new IOException("Your appearance changed. Nothing was restored.");
        previous.put(KEY, null);
        SavedSetupSettings.apply(prefs, previous);
    }

    private static Map<String, Object> previous(SharedPreferences prefs) {
        Map<String, ?> current = prefs.getAll();
        Object raw = current.get(KEY);
        if (!(raw instanceof String)) return null;
        try {
            JSONObject saved = new JSONObject((String) raw);
            int choice = saved.getInt("choice");
            if (choice < 0 || choice >= AppearancePresets.NAMES.length) return null;
            Map<String, Object> preset = AppearancePresets.values(choice);
            if (!matches(current, preset)) return null;
            Map<String, Object> before = SavedSetupSettings.validate(saved.getJSONObject("before"));
            return before.keySet().equals(preset.keySet()) ? before : null;
        } catch (JSONException invalid) {
            return null;
        }
    }

    private static boolean matches(Map<String, ?> current, Map<String, Object> preset) {
        for (String key : preset.keySet()) if (!Objects.equals(current.get(key), preset.get(key))) return false;
        return true;
    }
}
