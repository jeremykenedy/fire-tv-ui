package com.jeremykenedy.firetv.ui;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

final class MusicLevels {
    static final int BARS = 72;
    private final float[] left = new float[BARS], right = new float[BARS];
    private final int channels, interval;
    private int index, frames, leftPeak, rightPeak;
    private long total;

    MusicLevels(int rate, int channels) {
        if (rate < 8000 || rate > 192000 || (channels != 1 && channels != 2))
            throw new IllegalArgumentException();
        this.channels = channels;
        interval = rate / 25;
    }

    synchronized void accept(ByteBuffer samples) {
        ByteBuffer pcm = samples.duplicate().order(ByteOrder.nativeOrder());
        if (pcm.remaining() % (2 * channels) != 0) throw new IllegalArgumentException();
        total += pcm.remaining() / (2 * channels);
        while (pcm.hasRemaining()) {
            int a = Math.abs((int) pcm.getShort());
            int b = channels == 1 ? a : Math.abs((int) pcm.getShort());
            leftPeak = Math.max(leftPeak, a);
            rightPeak = Math.max(rightPeak, b);
            if (++frames == interval) {
                left[index] = leftPeak / 32768f;
                right[index] = rightPeak / 32768f;
                index = (index + 1) % BARS;
                leftPeak = rightPeak = frames = 0;
            }
        }
    }

    synchronized long copy(float[] top, float[] bottom) {
        for (int i = 0; i < BARS; i++) {
            top[i] = left[(index + i) % BARS];
            bottom[i] = right[(index + i) % BARS];
        }
        return total;
    }
}
