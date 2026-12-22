package com.jeremykenedy.firetv.ui;

final class PhotoSample {
    static int size(int width, int height) {
        if (width <= 0 || height <= 0 || Math.max(width, height) > 32768 || (long) width * height > 100000000L) {
            throw new IllegalArgumentException("Unsupported photo dimensions");
        }
        int sample = 1;
        while (Math.max(width, height) > 1024 * sample) sample *= 2;
        return sample;
    }
}
