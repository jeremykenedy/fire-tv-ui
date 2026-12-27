package com.jeremykenedy.firetv.ui;

import android.content.SharedPreferences;

final class LoaderOptions {
    static final int CUSTOM = 31, OFF = 32;
    static final int DESIGN = 0, DELAY = 1, COLOR = 2, SPEED = 3, SIZE = 4, POSITION = 5,
            BACKDROP = 6, GLOW = 7, DIRECTION = 8, FRAME_RATE = 9, OPACITY = 10;
    static final String[] LABELS = {"Design", "Show after", "Color", "Speed", "Size", "Position",
            "Backdrop", "Glow", "Direction", "Frame rate", "Opacity"};
    static final String[][] CHOICES = {
        null, {"Instant", "150 ms", "300 ms", "500 ms", "1 second", "2 seconds"},
        {"Glacier", "Mint", "Electric blue", "Orchid", "Rose", "Sunrise", "Amber", "Pearl"},
        {"Still", "0.5x", "0.75x", "1x", "1.5x", "2x"},
        {"Small", "Medium", "Large", "Extra large"},
        {"Center", "Top", "Bottom", "Bottom left", "Bottom right"},
        {"Midnight", "Glass", "None"}, {"Off", "Soft", "Bright"},
        {"Forward", "Reverse"}, {"15 fps", "24 fps", "30 fps", "60 fps"},
        {"40%", "60%", "80%", "100%"}
    };
    private static final String[] KEYS = {"design", "delay", "color", "speed", "size", "position",
            "backdrop", "glow", "direction", "fps", "opacity"};
    private static final int[] DEFAULTS = {0, 3, 0, 3, 1, 0, 0, 1, 0, 1, 3};
    private static final int[] DELAYS = {0, 150, 300, 500, 1000, 2000};
    private static final int[] COLORS = {0xff51e7ff, 0xff52ffd1, 0xff498aff, 0xffc898ff,
            0xffff649f, 0xffff8453, 0xffffce53, 0xffe7f4ff};
    private static final float[] SPEEDS = {0, .5f, .75f, 1, 1.5f, 2};
    private static final int[] SIZES = {60, 88, 120, 160};
    private static final int[] RATES = {15, 24, 30, 60};
    final int[] values = DEFAULTS.clone();
    boolean reduced;

    static int read(SharedPreferences prefs, int key) {
        try {
            int value = prefs.getInt("home_loader_" + KEYS[key], DEFAULTS[key]);
            int limit = key == DESIGN ? OFF + 1 : CHOICES[key].length;
            if (value >= 0 && value < limit) return value;
        } catch (ClassCastException ignored) {}
        return DEFAULTS[key];
    }

    LoaderOptions(SharedPreferences prefs) {
        for (int i = 0; i < values.length; i++) values[i] = read(prefs, i);
        reduced = prefs.getBoolean(MenuMotionOptions.REDUCED, false);
    }

    void save(SharedPreferences prefs) {
        SharedPreferences.Editor edit = prefs.edit();
        for (int i = 0; i < values.length; i++) {
            String key = "home_loader_" + KEYS[i];
            if (values[i] == DEFAULTS[i]) edit.remove(key);
            else edit.putInt(key, values[i]);
        }
        edit.apply();
    }

    static int delay(SharedPreferences prefs) { return DELAYS[read(prefs, DELAY)]; }
    void reset() { System.arraycopy(DEFAULTS, 0, values, 0, values.length); }
    int design() { return values[DESIGN]; }
    int color() { return COLORS[values[COLOR]]; }
    int size() { return SIZES[values[SIZE]]; }
    int rate() { return RATES[values[FRAME_RATE]]; }
    float speed() { return reduced ? 0 : SPEEDS[values[SPEED]]; }
}
