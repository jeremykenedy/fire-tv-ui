package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class HourlyForecastTest {
    public static void main(String[] args) throws Exception {
        Instant now = Instant.parse("2026-11-01T07:00:00Z");
        JSONObject data = new JSONObject();
        JSONArray times = new JSONArray();
        JSONArray temps = new JSONArray();
        JSONArray chances = new JSONArray();
        for (int i = 0; i < 24; i++) {
            times.put(now.plusSeconds(i * 3600).getEpochSecond());
            temps.put(i == 3 ? JSONObject.NULL : 0);
            chances.put(i == 1 ? JSONObject.NULL : 30);
        }
        data.put("time", times).put("temperature_2m", temps).put("precipitation_probability", chances);
        JSONObject units = new JSONObject().put("temperature_2m", "°C")
                .put("precipitation_probability", "%").put("time", "unixtime");
        JSONObject response = new JSONObject().put("hourly", data).put("hourly_units", units);
        List<HourlyForecast.Hour> hours = HourlyForecast.upcoming(response, now);
        ZoneId zone = ZoneId.of("America/Los_Angeles");
        HourlyForecast.Hour first = hours.get(0), second = hours.get(1);
        if (hours.size() != 12 || !first.time.equals(now.plusSeconds(3600))
                || !hours.get(2).time.equals(now.plusSeconds(14400))
                || !first.temperature(true).equals("32°F") || !second.temperature(false).equals("0°C")
                || !first.precipitation().equals("Unavailable") || !second.precipitation().equals("30%")
                || HourlyForecast.TIME.format(first.time.atZone(zone)).equals(HourlyForecast.TIME.format(second.time.atZone(zone)))
                || !HourlyForecast.upcoming(response, now.plusSeconds(86400)).isEmpty()) {
            throw new AssertionError("Incorrect hourly values across the fall clock change");
        }
        chances.remove(0);
        try {
            HourlyForecast.upcoming(response, now);
            throw new AssertionError("Misaligned forecast was accepted");
        } catch (JSONException expected) {
            // Missing values must not shift precipitation to the previous hour.
        }
    }
}
