package com.jeremykenedy.firetv.ui;

enum ParkCamera {
    ST_MARY("St. Mary", "StMaryPTZ"),
    LAKE("Lake McDonald", "LakeMcDonald1"),
    APGAR("Apgar Mountain", "ApgarLookout-01"),
    RIVER("Flathead River", "MiddleForkBridge");

    final String label, url;

    ParkCamera(String label, String file) {
        this.label = label;
        url = "https://www.nps.gov/webcams-glac/" + file + ".jpg";
    }

    static ParkCamera from(String name) {
        for (ParkCamera camera : values()) if (camera.name().equals(name)) return camera;
        return null;
    }

    static boolean recent(long modified, long serverTime, long elapsed) {
        return modified > 0 && modified <= serverTime && elapsed >= 0
                && serverTime - modified < 1800000L - elapsed;
    }
}
