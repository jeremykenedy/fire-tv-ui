package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;

final class AstronomyView extends MinuteWidget {
    AstronomyView(Context context) {
        super(context);
        status.setText("Daily Astronomy");
        update(Instant.now());
    }

    @Override boolean update(Instant now) {
        LocalDate date = now.atZone(ZoneId.systemDefault()).toLocalDate();
        if (!Orbit.supported(date)) {
            title.setText("Check TV date");
            detail.setText("1800 to 2050");
            return true;
        }
        Orbit planet = Orbit.PLANETS[Orbit.featured(date)];
        title.setText(planet.name);
        double distance = new Orbit.Path(planet, date).position().distance();
        detail.setText(String.format(Locale.US, "%.2f AU from Sun", distance));
        return true;
    }
}
