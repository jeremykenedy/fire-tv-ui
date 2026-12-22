package com.jeremykenedy.firetv.ui;

enum RadarRegion {
    CONUS("Contiguous US"),
    PACNORTHWEST("Pacific Northwest"),
    PACSOUTHWEST("Pacific Southwest"),
    NORTHROCKIES("Northern Rockies"),
    SOUTHROCKIES("Southern Rockies"),
    SOUTHPLAINS("Southern Plains"),
    UPPERMISSVLY("Upper Mississippi Valley"),
    SOUTHMISSVLY("Lower Mississippi Valley"),
    CENTGRLAKES("Central Great Lakes"),
    NORTHEAST("Northeast"),
    MIDATLANTIC("Mid-Atlantic"),
    SOUTHEAST("Southeast"),
    ALASKA("Alaska"),
    HAWAII("Hawaii"),
    CARIB("Caribbean");

    final String label;

    RadarRegion(String label) {
        this.label = label;
    }

    static RadarRegion from(String code) {
        for (RadarRegion region : values()) if (region.name().equals(code)) return region;
        return null;
    }

    String url() {
        return "https://radar.weather.gov/ridge/standard/" + name() + "_0.gif";
    }

    static boolean current(long modified, long now) {
        return modified > 0 && modified <= now && modified > now - 30 * 60000L;
    }
}
