package com.jeremykenedy.firetv.ui;

import java.util.Random;

final class AmbientSignal {
    static final int RATE = 24000;
    static final String[] SOUNDS = {"Soft noise", "Low wind", "Rolling surf"};
    private final Random source = new Random();
    private double low, mid, volume;
    private long position;

    void fill(short[] samples, int sound, int percent) {
        double gain = Math.max(0, Math.min(100, percent)) / 100.0;
        for (int i = 0; i < samples.length; i++) {
            double noise = source.nextDouble() * 2 - 1;
            low += 0.025 * (noise - low);
            mid += 0.25 * (noise - mid);
            double seconds = position++ / (double) RATE;
            double value = mid * 0.42;
            if (sound == 1) value = low * (0.85 + 0.23 * Math.sin(seconds * 0.63) + 0.16 * Math.sin(seconds * 1.57));
            if (sound == 2) value = (0.66 * low + 0.34 * mid) * (0.59 - 0.36 * Math.cos(seconds * 0.87));
            volume += (gain - volume) * 0.003;
            samples[i] = (short) (Math.max(-0.95, Math.min(0.95, value)) * volume * 32767);
        }
    }
}
