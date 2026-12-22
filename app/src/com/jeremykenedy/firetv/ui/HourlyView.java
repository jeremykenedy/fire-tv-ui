package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class HourlyView extends StatusWidget {
    private final HourlyStore store;
    private boolean loading;

    HourlyView(Context context, String id) {
        super(context, 60000);
        store = new HourlyStore(context, id);
        render();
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

    private void render() {
        HourlyForecast.City city = store.city();
        if (city == null) {
            status.setText("Hourly Forecast");
            title.setText("Choose a city");
            detail.setText("Select to set up");
            return;
        }
        List<HourlyForecast.Hour> hours = store.hours();
        status.setText(city.name);
        if (hours.isEmpty()) {
            title.setText(loading || store.due() ? "Updating..." : "Unavailable");
            detail.setText("Select for details");
            return;
        }
        HourlyForecast.Hour next = hours.get(0);
        String time = next.time.atZone(city.zone).format(DateTimeFormatter.ofPattern("HH:mm"));
        title.setText(time + "   " + next.temperature(store.fahrenheit()));
        String chance = next.probability < 0 ? "" : next.precipitation() + " precip  ";
        detail.setText((store.stale() ? "Saved  " : chance) + "Open-Meteo");
    }
}
