package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class SunMoonActivity extends CardActivity {
    private SharedPreferences prefs;
    private String id;
    private TextView summary;
    private final Map<String, List<String>> regions = new TreeMap<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        prefs = getSharedPreferences("sun_moon", MODE_PRIVATE);
        title("Sun and Moon");
        LinearLayout body = scrollBody();
        summary = text("", 20, INK);
        summary.setPadding(0, 0, 0, dp(12));
        body.addView(summary);
        TextView choose = button("Choose a city", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseRegion(); }
        });
        addButton(body, choose);
        addButton(body, button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View view) { finish(); }
        }));
        body.addView(text("Estimates use the selected city’s local date and time zone. Sunrise and sunset use "
                + "a level horizon and may differ by several minutes or more near the poles. "
                + "Moon phase uses an average lunar cycle. No location permission is needed.", 16, MUTED));
        choose.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (summary != null) refresh();
    }

    private void refresh() {
        String location = prefs.getString(id, null);
        Instant now = Instant.now();
        if (location == null || WorldClock.time(location.split(" ")[0], now) == null) {
            summary.setText("Choose a city for sunrise, sunset and the current moon phase.");
            return;
        }
        SunMoon sky = new SunMoon(now, location);
        summary.setText(sky.zone.replace('_', ' ') + "    " + sky.date
                + "\nSunrise to sunset    " + sky.daylight + "\nMoon phase    " + sky.phase);
    }

    private void chooseRegion() {
        if (regions.isEmpty()) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    getAssets().open("zone-locations.txt"), "UTF-8"))) {
                String line;
                Instant now = Instant.now();
                while ((line = reader.readLine()) != null) {
                    String zone = line.split(" ")[0];
                    if (WorldClock.time(zone, now) == null) continue;
                    String region = zone.substring(0, zone.indexOf('/'));
                    if (!regions.containsKey(region)) regions.put(region, new ArrayList<String>());
                    regions.get(region).add(line);
                }
            } catch (IOException unavailable) {
                regions.clear();
                error(unavailable);
                return;
            }
        }
        final String[] names = regions.keySet().toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Region").setItems(names, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int index) {
                chooseCity(names[index], regions.get(names[index]));
            }
        }).show();
    }

    private void chooseCity(String region, final List<String> cities) {
        String[] names = new String[cities.size()];
        for (int i = 0; i < names.length; i++) {
            String zone = cities.get(i).split(" ")[0];
            names[i] = zone.substring(zone.indexOf('/') + 1).replace('_', ' ');
        }
        new AlertDialog.Builder(this).setTitle(region).setItems(names, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int index) {
                prefs.edit().putString(id, cities.get(index)).apply();
                refresh();
            }
        }).show();
    }
}
