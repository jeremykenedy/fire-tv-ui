package com.jeremykenedy.firetv.ui;

final class GradientPixels {
    static final int WIDTH = 64;

    private GradientPixels() {}

    static int[] strip(int[] colors, int height) {
        int[] pixels = new int[WIDTH * height];
        int range = height - 1;
        for (int y = 0; y < height; y++) {
            int position = y * (colors.length - 1);
            int index = Math.min(position / range, colors.length - 2);
            int fraction = position - index * range;
            int top = colors[index];
            int bottom = colors[index + 1];
            // Spread each fractional channel over adjacent pixels instead of rounding a whole row.
            int phase = (y * 37 + (y >> 2) * 13) % WIDTH;
            for (int x = 0; x < WIDTH; x++) {
                int threshold = ((x * 25 + phase) % WIDTH * 2 + 1) * range / (WIDTH * 2);
                int pixel = 0xff000000;
                for (int shift = 0; shift <= 16; shift += 8) {
                    int a = (top >> shift) & 255;
                    int b = (bottom >> shift) & 255;
                    int value = (a * (range - fraction) + b * fraction + threshold) / range;
                    pixel |= value << shift;
                }
                pixels[y * WIDTH + x] = pixel;
            }
        }
        return pixels;
    }
}
