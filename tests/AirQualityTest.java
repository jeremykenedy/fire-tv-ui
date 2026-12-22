package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import org.json.JSONObject;

public final class AirQualityTest {
    public static void main(String[] args) throws Exception {
        Instant t = Instant.parse("2026-12-22T16:00:00Z");
        JSONObject units = new JSONObject().put("time", "unixtime").put("us_aqi", "USAQI")
                .put("uv_index", "").put("grass_pollen", "grains/m³").put("olive_pollen", "grains/m³");
        JSONObject data = new JSONObject().put("time", t.getEpochSecond()).put("us_aqi", 34)
                .put("uv_index", 0.0).put("grass_pollen", JSONObject.NULL);
        JSONObject response = new JSONObject().put("current_units", units).put("current", data);
        AirQuality air = AirQuality.read(response, t);
        if (!air.summary().contains("UV 0.0") || !air.pollen.equals("Pollen unavailable"))
            throw new AssertionError("No pollen coverage is distinct from a measured zero");
        data.put("grass_pollen", 0).put("olive_pollen", 0.01);
        units.put("us_aqi", "unknown");
        air = AirQuality.read(response, t.plusSeconds(3601));
        if (air.aqi != null || !air.pollen.contains("Grass 0.0") || !air.pollen.contains("Olive <0.1"))
            throw new AssertionError("Mixed units or trace counts were misrepresented");
        if (AirQuality.read(response, t.minusSeconds(1)) != null || AirQuality.read(response, t.plusSeconds(10800)) != null)
            throw new AssertionError("Future or expired data was displayed");
        data.put("grass_pollen", -1).put("olive_pollen", JSONObject.NULL).put("uv_index", -1);
        if (AirQuality.read(response, t) != null) throw new AssertionError("No valid readings");
    }
}
