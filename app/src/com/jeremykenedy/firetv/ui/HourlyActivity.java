package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.Instant;
import java.util.List;
import org.json.JSONObject;

public final class HourlyActivity extends CardActivity implements Runnable {
    private HourlyStore store;
    private TextView pond;
    private boolean pondBusy;
    private TextView place, conditions, readings, message, page, search, units, refresh;
    private int offset, searchId, requestId;
    private boolean loading;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        store = new HourlyStore(this, id, getIntent().getBooleanExtra("airQuality", false));
        title(store.airQuality ? "Air Quality and UV" : "Hourly Forecast");
        LinearLayout body = scrollBody();
        place = text("", 19, INK);
        body.addView(place);
        conditions = text("", 19, focusColor());
        conditions.setVisibility(View.GONE);
        body.addView(conditions);
        message = text("", 16, MUTED);
        body.addView(message);
        readings = text("", 18, INK);
        readings.setPadding(0, dp(6), 0, dp(4));
        body.addView(readings);
        body.addView(text(store.airQuality
                ? "CAMS ENSEMBLE and CAMS Global via Open-Meteo    GeoNames    CC BY 4.0"
                : "Forecast by Open-Meteo    Locations by GeoNames    CC BY 4.0", 14, MUTED));
        page = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                offset += 3;
                render();
            }
        });
        addButton(body, page);
        search = button("Choose a city", new View.OnClickListener() {
            @Override public void onClick(View view) { askCity(); }
        });
        addButton(body, search);
        units = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                store.toggleUnit();
                render();
            }
        });
        addButton(body, units);
        refresh = button("Refresh", new View.OnClickListener() {
            @Override public void onClick(View view) { if (!loading) load(true); }
        });
        addButton(body, refresh);
        if (!store.airQuality) {
            pond = button("Koi Pond weather", new View.OnClickListener() {
                @Override public void onClick(View view) { choosePond(); }
            });
            addButton(body, pond);
        }
        render();
        (page.getVisibility() == View.VISIBLE ? page : search).requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (store != null) run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        searchId++;
        super.onPause();
    }

    @Override public void run() {
        if (store.city() != null && store.due()) load(false);
        else render();
        card.postDelayed(this, 60000);
    }

    private void load(boolean force) {
        if (loading && !force) return;
        final int current = ++requestId;
        loading = true;
        render();
        store.refresh(force, new Runnable() {
            @Override public void run() {
                if (current != requestId || isFinishing() || isDestroyed()) return;
                loading = false;
                render();
            }
        });
    }

    private void choosePond() {
        if (pondBusy) return;
        if (store.city() == null) {
            new AlertDialog.Builder(this).setMessage("Choose a forecast city first.")
                    .setPositiveButton("Close", null).show();
            return;
        }
        pondBusy = true;
        pond.setText("Checking Koi Pond...");
        HourlyStore.WORKER.execute(new Runnable() {
            @Override public void run() {
                boolean allowed = false;
                String problem = null;
                try { allowed = KoiWeather.enabled(HourlyActivity.this); }
                catch (Exception unavailable) { problem = unavailable.getMessage(); }
                final boolean enabled = allowed;
                final String failure = problem;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        pondBusy = false;
                        pond.setText("Koi Pond weather");
                        if (isFinishing() || isDestroyed()) return;
                        showPond(enabled, failure);
                    }
                });
            }
        });
    }

    private void showPond(boolean enabled, String failure) {
        String source = KoiWeather.source(this);
        String description = failure != null ? "Koi Pond is unavailable. Install or update the supported release."
                : !enabled ? "Open Koi Pond and enable Use local weather from Fire TV UI first."
                : "Share current daylight and weather for " + store.city().label
                        + ". One forecast can control the pond at a time. Saved pond settings return if readings expire.";
        if (!source.isEmpty()) description += KoiWeather.selected(this, store.widgetId)
                ? " This forecast is the selected source." : " Another forecast is currently selected.";
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle("Koi Pond weather")
                .setMessage(description).setNegativeButton("Cancel", null);
        if (enabled) dialog.setPositiveButton("Use this forecast", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int which) { changePond(true); }
        });
        if (!source.isEmpty()) dialog.setNeutralButton("Stop sharing", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int which) { changePond(false); }
        });
        dialog.show();
    }

    private void changePond(final boolean use) {
        if (!use) KoiWeather.revoke(this);
        pondBusy = true;
        pond.setText(use ? "Sharing forecast..." : "Stopping weather sharing...");
        HourlyStore.WORKER.execute(new Runnable() {
            @Override public void run() {
                String result;
                try {
                    if (use) result = KoiWeather.use(HourlyActivity.this, store);
                    else {
                        result = KoiWeather.stop(HourlyActivity.this);
                    }
                } catch (Exception unavailable) {
                    result = "The pond could not be updated. Refresh this forecast and try again.";
                }
                final String message = result;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        pondBusy = false;
                        pond.setText("Koi Pond weather");
                        if (isFinishing() || isDestroyed()) return;
                        new AlertDialog.Builder(HourlyActivity.this).setTitle("Koi Pond weather")
                                .setMessage(message).setPositiveButton("Close", null).show();
                        pond.requestFocus();
                    }
                });
            }
        });
    }

    private void render() {
        HourlyForecast.City city = store.city();
        search.setText(city == null ? "Choose a city" : "Change city");
        units.setText(store.fahrenheit() ? "Switch to Celsius" : "Switch to Fahrenheit");
        refresh.setVisibility(city == null ? View.GONE : View.VISIBLE);
        refresh.setText(loading ? "Updating..." : "Refresh");
        if (store.airQuality) {
            page.setVisibility(View.GONE);
            units.setVisibility(View.GONE);
            renderAir(city);
            return;
        }
        HourlyForecast.Current now = city == null ? null : store.current();
        conditions.setVisibility(now == null ? View.GONE : View.VISIBLE);
        if (now != null) {
            conditions.setText((store.stale() ? "Saved " : "Now ") + now.summary(store.fahrenheit()));
        }
        List<HourlyForecast.Hour> hours = store.hours();
        if (offset >= hours.size()) offset = 0;
        page.setVisibility(hours.size() > 3 ? View.VISIBLE : View.GONE);
        if (city == null) {
            place.setText("Choose a city to see the next 12 hours in local time.");
            message.setText("City searches and the selected city’s coordinates go to Open-Meteo.");
            readings.setText("The tile shows the next temperature and chance of precipitation.");
            return;
        }
        place.setText(city.label);
        String stamp = hours.isEmpty() ? "" : HourlyForecast.TIME.format(
                Instant.ofEpochMilli(store.updated()).atZone(city.zone));
        if (loading) message.setText("Updating forecast...");
        else if (hours.isEmpty()) message.setText("Forecast unavailable. Check the connection and select Refresh.");
        else message.setText((store.stale() ? "Refresh failed. Saved " : "Updated ") + stamp);
        StringBuilder lines = new StringBuilder();
        for (int i = offset; i < Math.min(offset + 3, hours.size()); i++) {
            HourlyForecast.Hour hour = hours.get(i);
            if (i > offset) lines.append('\n');
            lines.append(HourlyForecast.TIME.format(hour.time.atZone(city.zone)))
                    .append("      ").append(hour.temperature(store.fahrenheit()))
                    .append("      Precipitation   ").append(hour.precipitation());
        }
        readings.setText(lines);
        page.setText(offset + 3 < hours.size() ? "Next hours" : "First hours");
    }

    private void renderAir(HourlyForecast.City city) {
        if (city == null) {
            place.setText("Choose a city for air quality, UV and seasonal pollen estimates.");
            message.setText("City searches and the selected city’s coordinates go to Open-Meteo.");
            readings.setText("Pollen coverage is limited to Europe during pollen season.");
            return;
        }
        place.setText(city.label);
        AirQuality air = store.air();
        if (air == null) {
            message.setText(loading ? "Updating..." : "Air data unavailable. Check the connection and select Refresh.");
            readings.setText("");
            return;
        }
        String stamp = HourlyForecast.TIME.format(air.time.atZone(city.zone));
        message.setText((loading ? "Updating...  " : "") + (store.saved(air) ? "Saved estimate for " : "Estimate for ") + stamp);
        readings.setText(air.details());
    }

    private void askCity() {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setHint("City name");
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Search cities with Open-Meteo")
                .setView(input).setNegativeButton("Cancel", null).setPositiveButton("Search", null).show();
        View submit = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(submit.getId());
        submit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                String query = input.getText().toString().trim();
                if (query.length() < 2) {
                    input.setError("Enter at least two characters");
                    input.requestFocus();
                    return;
                }
                dialog.dismiss();
                find(query);
            }
        });
        input.requestFocus();
    }

    private void find(final String query) {
        final int request = ++searchId;
        final AlertDialog progress = new AlertDialog.Builder(this).setMessage("Searching for cities...")
                .setNegativeButton("Cancel", null).show();
        HourlyStore.WORKER.execute(new Runnable() {
            @Override public void run() {
                List<JSONObject> results = null;
                try {
                    results = HourlyForecast.search(query);
                } catch (Exception unavailable) {
                    // A failed request and an empty search have different recovery steps.
                }
                final List<JSONObject> cities = results;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (isFinishing() || isDestroyed() || !progress.isShowing()) return;
                        progress.dismiss();
                        if (request == searchId) choose(cities);
                    }
                });
            }
        });
    }

    private void choose(final List<JSONObject> cities) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setNegativeButton("Cancel", null);
        if (cities == null || cities.isEmpty()) {
            dialog.setMessage(cities == null ? "Search unavailable. Check your connection."
                    : "No cities found. Try a different name.").setPositiveButton("Search again",
                    new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int which) { askCity(); }
                    }).show();
            return;
        }
        String[] labels = new String[cities.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = cities.get(i).optString("label");
        dialog.setTitle("Choose a city").setItems(labels, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int index) {
                store.choose(cities.get(index));
                offset = 0;
                load(true);
            }
        }).show();
    }
}
