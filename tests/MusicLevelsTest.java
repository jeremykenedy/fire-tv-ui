package com.jeremykenedy.firetv.ui;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class MusicLevelsTest {
    public static void main(String[] args) {
        float[] top = new float[MusicLevels.BARS], bottom = new float[MusicLevels.BARS];
        int last = top.length - 1;
        MusicLevels stereo = new MusicLevels(8000, 2);
        ByteBuffer block = ByteBuffer.allocate(320 * 4).order(ByteOrder.nativeOrder());
        block.putShort(0, Short.MIN_VALUE);
        block.putShort(2, (short) 8192);
        block.limit(316 * 4);
        stereo.accept(block);
        if (block.position() != 0 || stereo.copy(top, bottom) != 316 || top[last] != 0)
            throw new AssertionError("Preserve the playback buffer and carry a partial window forward");
        block.limit(block.capacity()).position(316 * 4);
        stereo.accept(block);
        if (stereo.copy(top, bottom) != 320 || top[last] != 1 || bottom[last] != .25f)
            throw new AssertionError("Negative peak and independent right channel");
        stereo.accept(ByteBuffer.allocate(320 * 4 * MusicLevels.BARS));
        stereo.copy(top, bottom);
        for (int i = 0; i < top.length; i++)
            if (top[i] != 0 || bottom[i] != 0) throw new AssertionError("Silence clears prior peaks");
        MusicLevels mono = new MusicLevels(16000, 1);
        mono.accept(ByteBuffer.allocate(640 * 2).order(ByteOrder.nativeOrder()).putShort(64, (short) 16384));
        if (mono.copy(top, bottom) != 640 || top[last] != .5f || bottom[last] != .5f)
            throw new AssertionError("Mono mirrors both sides at the actual sample rate");
    }
}
