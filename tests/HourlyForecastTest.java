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
        if (HourlyForecast.current(response, now) != null) throw new AssertionError("Legacy data has no reading");
        JSONObject current = new JSONObject().put("time", now.getEpochSecond()).put("is_day", 0)
                .put("weather_code", 0).put("temperature_2m", 0).put("apparent_temperature", -5)
                .put("wind_speed_10m", 16);
        response.put("current", current).put("current_units", new JSONObject().put("time", "unixtime")
                .put("temperature_2m", "°C").put("apparent_temperature", "°C").put("wind_speed_10m", "km/h"));
        HourlyForecast.Current reading = HourlyForecast.current(response, now);
        if (!"32°F   Clear".equals(reading.brief(true)) || !"0°C   Clear".equals(reading.brief(false))) {
            throw new AssertionError("Wallpaper needs current temperature and condition only");
        }
        if (!reading.summary(true).contains("32°F   Clear") || !reading.summary(true).contains("23°F")
                || !reading.summary(true).endsWith("10 mph") || !reading.summary(false).endsWith("16 km/h")
                || HourlyForecast.current(response, now.minusSeconds(1)) != null
                || HourlyForecast.current(response, now.plusSeconds(10800)) != null) {
            throw new AssertionError("Incorrect units, sky or freshness");
        }
        current.put("weather_code", 55).put("is_day", 1);
        if (!HourlyForecast.current(response, now).condition().equals("Drizzle")) throw new AssertionError();
        current.put("weather_code", JSONObject.NULL);
        if (HourlyForecast.current(response, now) != null || HourlyForecast.upcoming(response, now).size() != 12) {
            throw new AssertionError("Missing current conditions affected the forecast");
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
