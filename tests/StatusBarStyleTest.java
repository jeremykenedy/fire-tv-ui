package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatusBarStyleTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Context context = new Context(new File(args[0], "status-bar"));
        Map<String, Object> owner = context.prefs.values;
        owner.put("mode", "light");
        owner.put("custom_video_uri", "content://owner/video");
        owner.put("status_bar_position", "Left");
        owner.put("status_bar_weather_loc", "Owner city");
        owner.put("status_bar_weather_unit", "C");
        owner.put("use_24h_clock", true);
        owner.put("minimal_status_bar", true);
        owner.put("hide_status_bar_unless_focused", true);
        owner.put("menu_animation_frozen", true);
        owner.put("app_order", "owner.apps");
        owner.put("access_token", "owner token");
        owner.put("color_settings_focus_argb", 0xffffe45c);
        Map<String, Object> preserved = new LinkedHashMap<>(owner);
        check(StatusBarStyle.selected(context.prefs) == 2, "Untouched colors should be defaults");
        for (int choice = 0; choice < 2; choice++) {
            Map<String, Object> style = StatusBarStyle.values(choice);
            check(style.size() == 5, "Style must own only tint and two color/opacity pairs");
            SavedSetupSettings.apply(context.prefs, style);
            check(StatusBarStyle.selected(context.prefs) == choice, "Applied style not identified");
            check(owner.get("tinted_status_bar").equals(true), "Custom photo requires tint for explicit status colors");
            check(owner.get("color_status_bar_bg_color_opacity").equals(100)
                    && owner.get("color_status_bar_text_color_opacity").equals(100), "Preset needs opaque background and readable text");
            int background = (Integer) owner.get("color_status_bar_bg_color_argb");
            int text = (Integer) owner.get("color_status_bar_text_color_argb");
            check(((background >>> 24) & 255) == 255 && ((text >>> 24) & 255) == 255, "Preset color alpha must be opaque");
            check(choice == 0 ? (background & 0xff) < (text & 0xff) : (background & 0xff) > (text & 0xff), "Dark/light pairs reversed");
            for (Map.Entry<String, Object> entry : preserved.entrySet())
                check(entry.getValue().equals(owner.get(entry.getKey())), "Style changed " + entry.getKey());
        }
        SavedSetupSettings.apply(context.prefs, StatusBarStyle.values(0));
        SavedSetupStore store = new SavedSetupStore(context);
        String saved = store.save("Dark status bar", null);
        SavedSetupSettings.apply(context.prefs, StatusBarStyle.values(1));
        store.apply(saved, false);
        check(StatusBarStyle.selected(context.prefs) == 0, "Named setup did not restore status colors and tint");
        owner.put("color_status_bar_text_color_opacity", 42);
        check(StatusBarStyle.selected(context.prefs) == -1, "Custom edited opacity misidentified as preset");
        Map<String, Object> before = new LinkedHashMap<>(owner);
        context.prefs.failures = 1;
        try {
            SavedSetupSettings.apply(context.prefs, StatusBarStyle.values(1));
            throw new AssertionError("Failed save accepted");
        } catch (java.io.IOException expected) {}
        check(owner.equals(before), "Failed style write did not restore prior keys");
        SavedSetupSettings.apply(context.prefs, StatusBarStyle.values(2));
        for (String key : StatusBarStyle.values(2).keySet())
            check(!owner.containsKey(key), "Default colors left override " + key);
        for (Map.Entry<String, Object> entry : preserved.entrySet())
            check(entry.getValue().equals(owner.get(entry.getKey())), "Restore colors changed " + entry.getKey());
        check(StatusBarStyle.selected(context.prefs) == 2, "Restore colors not identified");
        for (int invalid : new int[]{-1, 3}) {
            try { StatusBarStyle.values(invalid); throw new AssertionError("Invalid style accepted"); }
            catch (IllegalArgumentException expected) {}
        }
        System.out.println("Status bar styles preserve weather, clock, position, modes and unrelated settings; setup roundtrip and failed writes passed.");
    }
}
