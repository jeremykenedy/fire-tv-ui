package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;

public final class StatusWeather {
    private StatusWeather() {}

    public static String label(String city) {
        return city == null ? "Weather" : "Weather: " + city;
    }

    public static void open(String city, DialogInterface.OnClickListener action) {
        if (city == null) {
            action.onClick(null, 0);
            return;
        }
        Activity home = HomePresentation.current();
        if (home == null || home.isFinishing() || home.isDestroyed()) return;
        String unit = DeviceSettings.prefs(home).getString("status_bar_weather_unit", "C");
        new AlertDialog.Builder(home).setTitle(city + " (°" + unit + ")")
                .setItems(new String[]{"Change city or unit", "Remove weather"}, action)
                .setNegativeButton("Cancel", null).show();
    }
}
