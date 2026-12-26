package com.jeremykenedy.firetv.ui;

import android.content.SharedPreferences;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

final class StatusBarStyle {
    static final String[] NAMES = {"High contrast dark", "High contrast light", "Restore default colors"};

    private StatusBarStyle() {}

    static Map<String, Object> values(int choice) {
        if (choice < 0 || choice >= NAMES.length) throw new IllegalArgumentException("Choose a status bar style.");
        boolean defaults = choice == 2;
        int background = choice == 0 ? 0xff111318 : 0xfff4f6f8;
        int text = choice == 0 ? 0xfff4f6f8 : 0xff111318;
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("tinted_status_bar", defaults ? null : true);
        values.put("color_status_bar_bg_color_argb", defaults ? null : background);
        values.put("color_status_bar_bg_color_opacity", defaults ? null : 100);
        values.put("color_status_bar_text_color_argb", defaults ? null : text);
        values.put("color_status_bar_text_color_opacity", defaults ? null : 100);
        return values;
    }

    static int selected(SharedPreferences prefs) {
        Map<String, ?> current = prefs.getAll();
        for (int i = 0; i < NAMES.length; i++) {
            boolean matches = true;
            for (Map.Entry<String, Object> entry : values(i).entrySet()) {
                if (!Objects.equals(current.get(entry.getKey()), entry.getValue())) matches = false;
            }
            if (matches) return i;
        }
        return -1;
    }
}
