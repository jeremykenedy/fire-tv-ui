package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

final class AirQuality {
    private static final String[] PLANTS = {"Alder", "Birch", "Grass", "Mugwort", "Olive", "Ragweed"};
    final Instant time;
    final String aqi, uv, pollen;

    private AirQuality(Instant time, String aqi, String uv, String pollen) {
        this.time = time;
        this.aqi = aqi;
        this.uv = uv;
        this.pollen = pollen;
    }

    static JSONObject query(HourlyForecast.City city) throws Exception {
        StringBuilder fields = new StringBuilder("us_aqi,uv_index");
        for (String plant : PLANTS) fields.append(',').append(key(plant));
        return HourlyForecast.fetch("https://air-quality-api.open-meteo.com/v1/air-quality?latitude="
                + city.latitude + "&longitude=" + city.longitude + "&timeformat=unixtime&current=" + fields);
    }

    private static String key(String plant) {
        return plant.toLowerCase(Locale.ROOT) + "_pollen";
    }

    private static String value(JSONObject data, JSONObject units, String field, String unit) {
        Object raw = data.opt(field);
        if (!(raw instanceof Number) || !unit.equals(units.opt(field))) return null;
        double number = ((Number) raw).doubleValue();
        if (!Double.isFinite(number) || number < 0) return null;
        if (field.equals("us_aqi")) return Long.toString(Math.round(number));
        return number > 0 && number < 0.1 ? "<0.1" : String.format(Locale.US, "%.1f", number);
    }

    static AirQuality read(JSONObject response, Instant now) throws JSONException {
        JSONObject data = response.getJSONObject("current");
        JSONObject units = response.getJSONObject("current_units");
        if (!"unixtime".equals(units.getString("time"))) throw new JSONException("Unexpected time units");
        Instant time = Instant.ofEpochSecond(data.getLong("time"));
        if (time.isAfter(now) || !time.isAfter(now.minusSeconds(10800))) return null;
        String aqi = value(data, units, "us_aqi", "USAQI");
        String uv = value(data, units, "uv_index", "");
        StringBuilder pollen = new StringBuilder();
        int count = 0;
        for (String plant : PLANTS) {
            String grains = value(data, units, key(plant), "grains/m³");
            if (grains == null) continue;
            if (count > 0) pollen.append(count == 3 ? "\n" : "     ");
            pollen.append(plant).append(' ').append(grains);
            count++;
        }
        if (aqi == null && uv == null && count == 0) return null;
        return new AirQuality(time, aqi, uv, count == 0 ? "Pollen unavailable" : "Pollen in grains/m³\n" + pollen);
    }

    String summary() {
        if (aqi == null && uv == null) return "Pollen only";
        return (aqi == null ? "" : "US AQI " + aqi) + (aqi != null && uv != null ? "   " : "")
                + (uv == null ? "" : "UV " + uv);
    }

    String details() {
        return "US AQI   " + (aqi == null ? "Unavailable" : aqi)
                + "      UV index   " + (uv == null ? "Unavailable" : uv)
                + "\n" + pollen + "\nPollen coverage is seasonal in Europe. Only reported plants appear.";
    }
}
