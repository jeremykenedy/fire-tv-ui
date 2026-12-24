package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

public class AppearancePresetsTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Context context = new Context(new File(args[0], "presets"));
        Map<String, Object> owner = context.prefs.values;
        for (String key : new String[]{"mode", "custom_wallpaper_uri", "custom_video_uri", "app_order", "display_order",
                "widgets_config", "icon_pack_package", "app_visibility", "access_token", "fire_tv_ui_equipment_remote"}) owner.put(key, "owner choice");
        File image = new File(context.getFilesDir(), "owner.png");
        java.nio.file.Files.write(image.toPath(), new byte[]{1, 2, 3});
        owner.put("custom_wallpaper_uri", android.net.Uri.fromFile(image).toString());
        owner.put("mode", "custom");
        owner.put("app_visibility", "{\"owner.app\":{\"hidden\":false}}");
        owner.put("icon_focus_growth", 30);
        owner.put("icon_focus_shadow_size", 38);
        owner.put("icon_focus_duration_ms", 300);
        owner.put("menu_animation_frozen", true);
        owner.put("menu_overlay_frozen", true);
        owner.put("menu_overlay_palette", "winter");
        owner.put("menu_overlay_opacity", 75);
        Map<String, Object> preserved = new LinkedHashMap<>(owner);
        SavedSetupStore store = new SavedSetupStore(context);
        owner.put("icon_focus_border_opacity", 0);
        owner.put("menu_animation", "aurora");
        Map<String, Object> original = new LinkedHashMap<>(owner);
        PresetUndo.apply(context.prefs, 5);
        PresetUndo.apply(context.prefs, 5);
        check(PresetUndo.available(context.prefs), "Reapplying a preset lost the original appearance");
        owner.put("menu_animation", "moonlit_lake");
        check(!PresetUndo.available(context.prefs), "Undo would overwrite later changes");
        owner.put("menu_animation", "still_graphite");
        owner.put("apps_per_row", 4);
        context.prefs.failures = 1;
        try { PresetUndo.restore(context.prefs); throw new AssertionError("Failed undo accepted"); }
        catch (java.io.IOException expected) {}
        check(PresetUndo.available(context.prefs), "Failed undo lost the previous appearance");
        PresetUndo.restore(context.prefs);
        check(owner.remove("apps_per_row").equals(4), "Undo changed the layout");
        check(original.equals(owner) && !PresetUndo.available(context.prefs), "Undo failed to restore exact values and absent keys");
        PresetUndo.apply(context.prefs, 4);
        PresetUndo.apply(context.prefs, 0);
        PresetUndo.restore(context.prefs);
        check(owner.get("color_settings_focus_argb").equals(0xff81edda), "Undo Default did not recover Lagoon");
        owner.clear();
        owner.putAll(original);
        String saved = store.save("My original appearance", null);
        for (int choice = 1; choice < AppearancePresets.NAMES.length; choice++) {
            SavedSetupSettings.apply(context.prefs, AppearancePresets.values(choice));
            for (Map.Entry<String, Object> entry : preserved.entrySet())
                check(entry.getValue().equals(owner.get(entry.getKey())), "Preset changed " + entry.getKey());
            check(owner.get("icon_focus_border_opacity").equals(choice == 5 ? 100 : 90), "Preset focus must be visible");
            check(store.list().size() == 1 && store.list().get(0).getString("id").equals(saved), "Preset overwrote a named setup");
        }
        check(owner.get("menu_animation").equals("embers") && owner.get("icon_focus_border").equals(0xffffbc88)
                && owner.get("color_settings_focus_argb").equals(0xffffbc88), "Ember lost its matching highlights");
        PresetUndo.apply(context.prefs, 6);
        check(owner.get("menu_animation").equals("moonlit_lake") && owner.get("icon_focus_border").equals(0xffd7c2ff)
                && owner.get("color_settings_focus_argb").equals(0xffd7c2ff), "Dusk did not pair the lake with lavender focus");
        PresetUndo.restore(context.prefs);
        check(owner.get("menu_animation").equals("embers"), "Undo did not restore Ember");
        SavedSetupSettings.apply(context.prefs, AppearancePresets.values(5));
        check(owner.get("icon_focus_border").equals(0xffffe45c) && owner.get("color_settings_focus_argb").equals(0xffffe45c),
                "High contrast should mark Home and panel focus together");
        String contrast = store.save("High contrast", null);
        SavedSetupSettings.apply(context.prefs, AppearancePresets.values(4));
        check(owner.get("icon_focus_border").equals(owner.get("color_settings_focus_argb")), "Lagoon focus colors differ");
        String lagoon = store.save("Lagoon", null);
        store.apply(saved, true);
        check(!owner.containsKey("color_settings_focus_argb"), "Older setup retained Lagoon panels");
        store.apply(lagoon, true);
        check(owner.get("color_settings_focus_argb").equals(0xff81edda), "Saved setup lost Lagoon focus");
        store.apply(contrast, true);
        check(owner.get("color_settings_focus_argb").equals(0xffffe45c) && owner.get("icon_focus_border_opacity").equals(100),
                "Saved high contrast lost its focus treatment");
        Map<String, Object> before = new LinkedHashMap<>(owner);
        context.prefs.failures = 1;
        try {
            SavedSetupSettings.apply(context.prefs, AppearancePresets.values(1));
            throw new AssertionError("Failed commit accepted");
        } catch (java.io.IOException expected) {}
        check(owner.equals(before), "Failed preset did not roll back");
        SavedSetupSettings.apply(context.prefs, AppearancePresets.values(0));
        for (String key : AppearancePresets.values(0).keySet()) check(!owner.containsKey(key), "Default left managed setting " + key);
        for (Map.Entry<String, Object> entry : preserved.entrySet())
            check(entry.getValue().equals(owner.get(entry.getKey())), "Default changed " + entry.getKey());
        store.apply(saved, true);
        check(owner.get("menu_animation").equals("aurora") && owner.get("icon_focus_border_opacity").equals(0), "Named setup failed to recover prior appearance");
        System.out.println("Appearance presets preserve owner settings, motion and named setups; Default and failed writes are bounded.");
    }
}
