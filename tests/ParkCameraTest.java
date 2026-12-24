package com.jeremykenedy.firetv.ui;

public final class ParkCameraTest {
    public static void main(String[] args) {
        long now = 1800000000000L;
        if (ParkCamera.from(null) != null || ParkCamera.from("unknown") != null)
            throw new AssertionError("An unconfigured widget must not choose a camera");
        if (!ParkCamera.recent(now - 60000, now, 0)
                || ParkCamera.recent(now + 1000, now, 0)
                || ParkCamera.recent(0, now, 0)
                || ParkCamera.recent(now - 1800000, now, 0)
                || ParkCamera.recent(now - 1740000, now, 60000))
            throw new AssertionError("Expire a snapshot 30 minutes after its source timestamp");
    }
}
