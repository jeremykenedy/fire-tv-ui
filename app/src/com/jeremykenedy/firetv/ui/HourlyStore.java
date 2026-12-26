package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

final class HourlyStore {
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private final Context context;
    final String widgetId;
    private final SharedPreferences prefs;
    private final String id;

    final boolean airQuality;

    HourlyStore(Context context, String id, boolean airQuality) {
        this.airQuality = airQuality;
        this.context = context.getApplicationContext();
        widgetId = id;
        prefs = context.getSharedPreferences(airQuality ? "air_quality" : "hourly", Context.MODE_PRIVATE);
        this.id = id + "/";
    }

    HourlyForecast.City city() {
        try {
            String value = prefs.getString(id + "city", null);
            return value == null ? null : new HourlyForecast.City(new JSONObject(value));
        } catch (Exception invalid) {
            return null;
        }
    }

    void choose(JSONObject city) {
        prefs.edit().putString(id + "city", city.toString()).remove(id + "forecast")
                .remove(id + "updated").remove(id + "failed").apply();
        if (!airQuality) KoiWeather.cityChanged(context, widgetId);
    }

    boolean fahrenheit() {
        return prefs.getBoolean(id + "fahrenheit", true);
    }

    void toggleUnit() {
        prefs.edit().putBoolean(id + "fahrenheit", !fahrenheit()).apply();
    }

    long updated() {
        return prefs.getLong(id + "updated", 0);
    }

    boolean stale() {
        long age = System.currentTimeMillis() - updated();
        return prefs.contains(id + "failed") || age < 0 || age >= 3600000;
    }

    boolean due() {
        long age = System.currentTimeMillis() - prefs.getLong(id + "failed", 0);
        if (age >= 0 && age < 600000) return false;
        if (stale()) return true;
        if (!airQuality) return false;
        AirQuality reading = air();
        return reading == null || saved(reading);
    }

    HourlyForecast.Current current() {
        try {
            String cached = prefs.getString(id + "forecast", null);
            return cached == null ? null : HourlyForecast.current(new JSONObject(cached), Instant.now());
        } catch (org.json.JSONException invalid) {
            return null;
        }
    }

    List<HourlyForecast.Hour> hours() {
        try {
            String cached = prefs.getString(id + "forecast", null);
            if (cached != null) return HourlyForecast.upcoming(new JSONObject(cached), Instant.now());
        } catch (Exception invalid) {
            // Never display invalid cached values.
        }
        return Collections.emptyList();
    }

    AirQuality air() {
        try {
            String cached = prefs.getString(id + "forecast", null);
            return cached == null ? null : AirQuality.read(new JSONObject(cached), Instant.now());
        } catch (Exception invalid) {
            return null;
        }
    }

    boolean saved(AirQuality reading) {
        return stale() || !reading.time.plusSeconds(3600).isAfter(Instant.now());
    }

    void refresh(final boolean force, final Runnable complete) {
        final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        final String selected = prefs.getString(id + "city", null);
        WORKER.execute(new Runnable() {
            @Override public void run() {
                JSONObject forecast = null;
                try {
                    if (selected != null && (force || due())) {
                        HourlyForecast.City city = new HourlyForecast.City(new JSONObject(selected));
                        if (airQuality) {
                            JSONObject result = AirQuality.query(city);
                            AirQuality reading = AirQuality.read(result, Instant.now());
                            if (reading != null && reading.time.plusSeconds(3600).isAfter(Instant.now())) forecast = result;
                        } else {
                            JSONObject result = HourlyForecast.query(city);
                            if (!HourlyForecast.upcoming(result, Instant.now()).isEmpty()) forecast = result;
                        }
                    } else {
                        KoiWeather.sync(context, HourlyStore.this);
                        main.post(complete);
                        return;
                    }
                } catch (Exception unavailable) {
                    // Retain valid readings from the last successful response for this city.
                }
                final JSONObject result = forecast;
                main.post(new Runnable() {
                    @Override public void run() {
                        if (selected.equals(prefs.getString(id + "city", null))) {
                            SharedPreferences.Editor edit = prefs.edit();
                            if (result == null) edit.putLong(id + "failed", System.currentTimeMillis());
                            else edit.putString(id + "forecast", result.toString())
                                    .putLong(id + "updated", System.currentTimeMillis()).remove(id + "failed");
                            edit.apply();
                        }
                        KoiWeather.sync(context, HourlyStore.this);
                        complete.run();
                    }
                });
            }
        });
    }
}
