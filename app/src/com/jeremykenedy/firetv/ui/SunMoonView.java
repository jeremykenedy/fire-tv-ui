package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.Instant;

final class SunMoonView extends MinuteWidget {
    private final SharedPreferences prefs;
    private final String id;

    SunMoonView(Context context, String id) {
        super(context);
        this.id = id;
        prefs = context.getSharedPreferences("sun_moon", Context.MODE_PRIVATE);
    }

    @Override boolean update(Instant now) {
        String location = prefs.getString(id, null);
        if (location == null || WorldClock.time(location.split(" ")[0], now) == null) {
            status.setText("Sun and Moon");
            title.setText("Choose a city");
            detail.setText("Select to set up");
            return false;
        }
        SunMoon sky = new SunMoon(now, location);
        status.setText(WorldClock.city(sky.zone));
        title.setText(sky.daylight);
        detail.setText(sky.phase);
        return true;
    }
}
