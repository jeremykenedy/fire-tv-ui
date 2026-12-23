package com.jeremykenedy.firetv.ui;

public final class GradientPixelsTest {
    public static void main(String[] args) {
        int[] colors = {0xff232229, 0xff34393a, 0xff151515};
        int[] pixels = GradientPixels.strip(colors, 1081);
        int width = GradientPixels.WIDTH;
        for (int y = 0; y <= 1080; y++) {
            int band = y < 540 ? 0 : 1;
            double fraction = (y - band * 540) / 540.0;
            for (int shift = 0; shift <= 16; shift += 8) {
                int from = colors[band] >> shift & 255;
                int to = colors[band + 1] >> shift & 255;
                double expected = from + (to - from) * fraction;
                int sum = 0;
                for (int x = 0; x < width; x++) {
                    int value = pixels[y * width + x] >> shift & 255;
                    if (Math.abs(value - expected) >= 1) throw new AssertionError("Visible speckle at " + y);
                    sum += value;
                }
                if (Math.abs((double) sum / width - expected) > 0.01)
                    throw new AssertionError("Lost color precision at " + y);
            }
        }
        System.out.println("Gradient preview retained color stops and fractional shades.");
    }
}
