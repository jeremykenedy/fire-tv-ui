package com.jeremykenedy.firetv.ui;

public final class PhotoSampleTest {
    public static void main(String[] args) {
        if (PhotoSample.size(1024, 640) != 1 || PhotoSample.size(1025, 512) != 2
                || PhotoSample.size(7680, 4320) != 8 || PhotoSample.size(1080, 1920) != 2) {
            throw new AssertionError();
        }
        for (int side : new int[]{0, -1, 20000, Integer.MAX_VALUE}) {
            try {
                PhotoSample.size(side, side);
                throw new AssertionError(side);
            } catch (IllegalArgumentException expected) {}
        }
        System.out.println("Photo frame decode limits passed.");
    }
}
