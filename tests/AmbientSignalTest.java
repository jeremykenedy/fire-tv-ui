package com.jeremykenedy.firetv.ui;

public final class AmbientSignalTest {
    public static void main(String[] args) {
        AmbientSignal signal = new AmbientSignal();
        short[] samples = new short[AmbientSignal.RATE];
        for (int i = 0; i < AmbientSignal.SOUNDS.length; i++) {
            signal.fill(samples, i, 20);
            long soft = energy(samples);
            signal.fill(samples, i, 100);
            long loud = energy(samples);
            if (soft == 0 || loud <= soft * 4) throw new AssertionError("Volume did not change the signal");
            signal.fill(samples, i, 0);
            if (energy(samples) != 0) throw new AssertionError("Muted audio was not silent after fade");
        }
        System.out.println("All three ambient sounds produced bounded audio and faded to silence.");
    }

    private static long energy(short[] samples) {
        long sum = 0;
        for (int i = samples.length / 2; i < samples.length; i++) {
            if (Math.abs(samples[i]) >= 32767) throw new AssertionError("Clipped sample");
            sum += samples[i] * samples[i];
        }
        return sum;
    }
}
