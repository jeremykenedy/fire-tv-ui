package com.jeremykenedy.firetv.ui;

public final class WidgetTextContrast {
    private WidgetTextContrast() {}

    public static int color(float red, float green, float blue, int background, int opacity) {
        float alpha = Math.max(0, Math.min(100, opacity)) / 100f;
        float r = red * (1 - alpha) + ((background >>> 16) & 255) / 255f * alpha;
        float g = green * (1 - alpha) + ((background >>> 8) & 255) / 255f * alpha;
        float b = blue * (1 - alpha) + (background & 255) / 255f * alpha;
        return .299f * r + .587f * g + .114f * b < .5f ? 0xffffffff : 0xff000000;
    }
}
