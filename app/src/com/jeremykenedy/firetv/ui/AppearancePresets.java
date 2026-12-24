package com.jeremykenedy.firetv.ui;

import java.util.LinkedHashMap;
import java.util.Map;

final class AppearancePresets {
    static final String PANEL_FOCUS = "color_settings_focus_argb";
    static final int LAGOON = 0xff81edda;
    static final int HIGH_CONTRAST = 0xffffe45c;
    static final int DUSK = 0xffd7c2ff;
    static final int EMBER = 0xffffbc88;
    private static final String[] BACKGROUNDS = {null, "still_graphite", "still_midnight", "silk", "still_forest", "still_graphite", "moonlit_lake", "embers"};
    private static final Integer[] BORDERS = {null, 0xffffffff, 0xffffe4c2, 0xffc3e5ff, LAGOON, HIGH_CONTRAST, DUSK, EMBER};
    static final String[] NAMES = {"Default", "Restrained dark", "Cinematic", "Soft ambient", "Lagoon", "High contrast", "Dusk", "Ember"};
    static final String[] DETAILS = {
        "Reset background and app focus style to defaults: show your wallpaper, no overlay and original app focus. This does not restore a previous custom appearance.",
        "Still warm graphite background and a white app focus border. No overlay. Soft background light and 90% border opacity.",
        "Still midnight blue background and a warm white app focus border. No overlay. Soft background light and 90% border opacity.",
        "Flowing silk background and a pale blue app focus border. Slow, sparse motion with soft light, no overlay and 90% border opacity. Your Animated or Still choice is kept.",
        "Still forest dusk with a seafoam app border, deep blue settings panels and matching focus and dialog colors. No overlay.",
        "Still graphite background, solid yellow app focus border and black settings panels with white text and yellow highlights. No overlay.",
        "Moonlit Lake with a lavender app border, violet settings panels and matching highlights. No overlay.",
        "Warm embers with a peach app border, dark copper settings panels and matching highlights. No overlay."
    };

    private AppearancePresets() {}

    static int panelColor(int color) {
        return color == LAGOON || color == HIGH_CONTRAST || color == DUSK || color == EMBER ? color : 0xffffffff;
    }

    static int panelBackground(int color) {
        if (color == DUSK) return 0xff211934;
        if (color == EMBER) return 0xff301d19;
        if (color == LAGOON) return 0xff0b1c29;
        return color == HIGH_CONTRAST ? 0xff000000 : 0xff3b3b3b;
    }

    static Map<String, Object> values(int choice) {
        if (choice < 0 || choice >= NAMES.length) throw new IllegalArgumentException("Choose an available appearance preset.");
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("menu_animation", BACKGROUNDS[choice]);
        values.put("menu_overlay", choice == 0 ? null : "off");
        values.put("menu_background_palette", null);
        values.put("menu_animation_speed", choice == 0 ? null : 25);
        values.put("menu_animation_intensity", choice == 0 ? null : 25);
        values.put("menu_animation_brightness", choice == 0 ? null : 50);
        values.put("icon_focus_style", choice == 0 ? null : "border");
        Integer border = BORDERS[choice];
        boolean contrast = border != null && border == HIGH_CONTRAST;
        values.put("icon_focus_border", border);
        values.put(PANEL_FOCUS, border != null && panelColor(border) != 0xffffffff ? border : null);
        values.put("icon_focus_border_opacity", choice == 0 ? null : contrast ? 100 : 90);
        return values;
    }
}
