package com.jeremykenedy.firetv.ui;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class HourlyForecast {
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("EEE HH:mm z");

    static final class City {
        final String name, label;
        final double latitude, longitude;
        final ZoneId zone;

        City(JSONObject row) throws JSONException {
            name = row.getString("name");
            String region = row.optString("admin1");
            label = name + (region.isEmpty() || region.equals(name) ? "" : ", " + region)
                    + ", " + row.getString("country_code");
            latitude = row.getDouble("latitude");
            longitude = row.getDouble("longitude");
            zone = ZoneId.of(row.getString("timezone"));
            if (name.trim().isEmpty() || !(Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180)) {
                throw new JSONException("Invalid location");
            }
        }
    }

    static final class Hour {
        final Instant time;
        final double celsius;
        final int probability;

        Hour(long seconds, double degrees, int probability) {
            time = Instant.ofEpochSecond(seconds);
            celsius = degrees;
            this.probability = probability;
        }

        String temperature(boolean fahrenheit) {
            return Math.round(fahrenheit ? celsius * 1.8 + 32 : celsius) + (fahrenheit ? "°F" : "°C");
        }

        String precipitation() {
            return probability < 0 ? "Unavailable" : probability + "%";
        }
    }

    static List<JSONObject> search(String city) throws Exception {
        JSONObject data = fetch("https://geocoding-api.open-meteo.com/v1/search?count=10&language=en&name="
                + URLEncoder.encode(city, "UTF-8"));
        List<JSONObject> results = new ArrayList<>();
        JSONArray rows = data.optJSONArray("results");
        if (rows == null) return results;
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.getJSONObject(i);
            try {
                row.put("label", new City(row).label);
                row.remove("postcodes");
                results.add(row);
            } catch (JSONException | java.time.DateTimeException unsupported) {
                // Skip results without usable coordinates or a local time zone.
            }
        }
        return results;
    }

    static JSONObject query(City city) throws Exception {
        return fetch("https://api.open-meteo.com/v1/forecast?latitude=" + city.latitude
                + "&longitude=" + city.longitude
                + "&hourly=temperature_2m,precipitation_probability&timeformat=unixtime&forecast_hours=24");
    }

    static List<Hour> upcoming(JSONObject response, Instant now) throws JSONException {
        JSONObject units = response.getJSONObject("hourly_units");
        if (!"°C".equals(units.getString("temperature_2m"))
                || !"%".equals(units.getString("precipitation_probability"))
                || !"unixtime".equals(units.getString("time"))) throw new JSONException("Unexpected units");
        JSONObject data = response.getJSONObject("hourly");
        JSONArray times = data.getJSONArray("time");
        JSONArray temperatures = data.getJSONArray("temperature_2m");
        JSONArray chances = data.getJSONArray("precipitation_probability");
        if (times.length() != temperatures.length() || times.length() != chances.length()) {
            throw new JSONException("Incomplete forecast");
        }
        List<Hour> hours = new ArrayList<>();
        long previous = 0;
        for (int i = 0; i < times.length() && hours.size() < 12; i++) {
            long time = times.getLong(i);
            if (time <= previous) throw new JSONException("Unordered forecast");
            previous = time;
            if (time <= now.getEpochSecond() || time > now.getEpochSecond() + 86400) continue;
            double degrees = temperatures.optDouble(i, Double.NaN);
            if (!(degrees >= -100 && degrees <= 70)) continue;
            int chance = chances.optInt(i, -1);
            hours.add(new Hour(time, degrees, chance >= 0 && chance <= 100 ? chance : -1));
        }
        return hours;
    }

    private static JSONObject fetch(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(7000);
        connection.setReadTimeout(10000);
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "Fire-TV-UI (github.com/jeremykenedy/fire-tv-ui)");
        try {
            if (connection.getResponseCode() != 200) throw new IOException("Weather service unavailable");
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (output.size() + count > 262144) throw new IOException("Weather response too large");
                    output.write(buffer, 0, count);
                }
                return new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }
}
