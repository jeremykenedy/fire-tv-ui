package com.jeremykenedy.firetv.ui;

import java.util.LinkedHashMap;
import java.util.Map;

final class AppearancePresets {
    static final String[] NAMES = {"Default", "Restrained dark", "Cinematic", "Soft ambient"};
    static final String[] DETAILS = {
        "Use your wallpaper with no overlay and the original app focus style. Reset background speed, density, brightness, colors and focus border opacity to their defaults.",
        "Still warm graphite background, no overlay and a white app focus border. Background brightness is 50% and density is 25%.",
        "Still midnight blue background, no overlay and a warm white app focus border. Background brightness is 50% and density is 25%.",
        "Flowing silk background at 25% speed and density, 50% brightness, no overlay and a pale blue app focus border. Your current Animated or Still choice is kept."
    };

    private AppearancePresets() {}

    static Map<String, Object> values(int choice) {
        if (choice < 0 || choice >= NAMES.length) throw new IllegalArgumentException("Choose an available appearance preset.");
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("menu_animation", choice == 0 ? null : choice == 1 ? "still_graphite" : choice == 2 ? "still_midnight" : "silk");
        values.put("menu_overlay", choice == 0 ? null : "off");
        values.put("menu_background_palette", null);
        values.put("menu_animation_speed", choice == 0 ? null : 25);
        values.put("menu_animation_intensity", choice == 0 ? null : 25);
        values.put("menu_animation_brightness", choice == 0 ? null : 50);
        values.put("icon_focus_style", choice == 0 ? null : "border");
        values.put("icon_focus_border", choice == 0 ? null : choice == 1 ? 0xffffffff : choice == 2 ? 0xffffe4c2 : 0xffc3e5ff);
        values.put("icon_focus_border_opacity", choice == 0 ? null : 90);
        return values;
    }
}
