package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class HourlyView extends StatusWidget {
    private static final Object FORECAST = new Object();
    private final HourlyStore store;

    static HourlyStore firstForecast(android.view.View root) {
        HourlyView view = root.findViewWithTag(FORECAST);
        return view != null && view.isShown() ? view.store : null;
    }
    private boolean loading;

    HourlyView(Context context, String id, boolean airQuality) {
        super(context, 60000);
        if (!airQuality) {
            setTag(FORECAST);
            fit(title, 1);
            fit(detail, 2);
        }
        store = new HourlyStore(context, id, airQuality);
        render();
    }

    private void fit(android.widget.TextView line, int lines) {
        line.setSingleLine(false);
        line.setMaxLines(lines);
        int min = Math.round(12 * getResources().getDisplayMetrics().density);
        int max = Math.round(line.getTextSize());
        if (max > min) line.setAutoSizeTextTypeUniformWithConfiguration(
                min, max, 1, android.util.TypedValue.COMPLEX_UNIT_PX);
    }

    @Override void update() {
        if (!loading && store.city() != null && store.due()) {
            loading = true;
            store.refresh(false, new Runnable() {
                @Override public void run() {
                    loading = false;
                    if (isAttachedToWindow()) render();
                }
            });
        }
        render();
    }

    private void unavailable() {
        title.setText(loading || store.due() ? "Updating..." : "Unavailable");
        detail.setText("Select for details");
    }

    private void render() {
        HourlyForecast.City city = store.city();
        if (city == null) {
            status.setText(store.airQuality ? "Air Quality and UV" : "Hourly Forecast");
            title.setText("Choose a city");
            detail.setText("Select to set up");
            return;
        }
        status.setText(city.name);
        if (store.airQuality) {
            AirQuality reading = store.air();
            if (reading == null) {
                unavailable();
                return;
            }
            status.setText((store.saved(reading) ? "Saved " : "")
                    + reading.time.atZone(city.zone).format(DateTimeFormatter.ofPattern("HH:mm")) + "   " + city.name);
            title.setTextSize(16);
            title.setText(reading.summary());
            detail.setTextSize(12);
            detail.setText("CAMS ENSEMBLE / Open-Meteo");
            return;
        }
        List<HourlyForecast.Hour> hours = store.hours();
        if (hours.isEmpty()) {
            unavailable();
            return;
        }
        HourlyForecast.Hour next = hours.get(0);
        String time = next.time.atZone(city.zone).format(DateTimeFormatter.ofPattern("HH:mm"));
        title.setText(time + "   " + next.temperature(store.fahrenheit()));
        String chance = next.probability < 0 ? "" : next.precipitation() + " precip  ";
        detail.setText((store.stale() ? "Saved  " : chance) + "Open-Meteo");
    }
}
