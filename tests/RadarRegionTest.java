package com.jeremykenedy.firetv.ui;

public final class RadarRegionTest {
    public static void main(String[] args) {
        long now = 1750000000000L;
        if (!RadarRegion.current(now - 1799999, now) || RadarRegion.current(now - 1800000, now)
                || RadarRegion.current(now + 1000, now) || RadarRegion.current(0, now)) {
            throw new AssertionError("Only recent dated radar images should be visible");
        }
        if (RadarRegion.from(null) != null || RadarRegion.from("unlisted") != null
                || !RadarRegion.from("PACNORTHWEST").url().equals(
                        "https://radar.weather.gov/ridge/standard/PACNORTHWEST_0.gif")) {
            throw new AssertionError("Invalid region or unexpected provider URL");
        }
    }
}
