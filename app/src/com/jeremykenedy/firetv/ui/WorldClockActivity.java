package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class WorldClockActivity extends CardActivity {
    private SharedPreferences prefs;
    private String id;
    private final Instant now = Instant.now();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        prefs = getSharedPreferences("world_clocks", MODE_PRIVATE);
        title("World Clock");
        String current = prefs.getString(id, null);
        card.addView(text(current == null ? "Choose a city or browse by region."
                : "Current time zone   " + current, 18, MUTED));
        LinearLayout body = scrollBody();
        addButton(body, button("Browse by region", new View.OnClickListener() {
            @Override public void onClick(View view) { showRegions(); }
        }));
        for (String zone : Arrays.asList("UTC", "America/Los_Angeles", "America/New_York",
                "Europe/London", "Europe/Paris", "Asia/Kolkata", "Asia/Tokyo", "Australia/Sydney")) {
            if (WorldClock.time(zone, now) != null) addZone(body, zone);
        }
        body.getChildAt(0).requestFocus();
    }

    private void addZone(LinearLayout body, final String zone) {
        addButton(body, button(description(zone), new View.OnClickListener() {
            @Override public void onClick(View view) { selectZone(zone); }
        }));
    }

    private String description(String zone) {
        ZonedDateTime time = WorldClock.time(zone, now);
        String name = zone.substring(zone.indexOf('/') + 1).replace('_', ' ');
        if (zone.equals("UTC")) return "Coordinated Universal Time    UTC";
        return name + "    UTC" + (time.getOffset().getTotalSeconds() == 0 ? "+00:00" : time.getOffset());
    }

    private void showRegions() {
        final Map<String, List<String>> regions = WorldClock.regions();
        final String[] names = regions.keySet().toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Region").setItems(names, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                showCities(names[which], regions.get(names[which]));
            }
        }).show();
    }

    private void showCities(String region, final List<String> zones) {
        Collections.sort(zones);
        String[] names = new String[zones.size()];
        for (int i = 0; i < names.length; i++) names[i] = description(zones.get(i));
        new AlertDialog.Builder(this).setTitle(region).setItems(names, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) { selectZone(zones.get(which)); }
        }).show();
    }

    private void selectZone(String zone) {
        prefs.edit().putString(id, zone).apply();
        finish();
    }
}
