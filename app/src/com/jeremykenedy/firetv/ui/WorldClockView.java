package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.format.DateFormat;
import java.time.Instant;
import java.time.ZonedDateTime;

final class WorldClockView extends MinuteWidget {
    private final SharedPreferences prefs;
    private final String id;

    WorldClockView(Context context, String id) {
        super(context);
        this.id = id;
        prefs = context.getSharedPreferences("world_clocks", Context.MODE_PRIVATE);
    }

    @Override boolean update(Instant now) {
        String zone = prefs.getString(id, null);
        ZonedDateTime local = WorldClock.time(zone, now);
        if (local == null) {
            status.setText("World Clock");
            title.setText(zone == null ? "Choose a city" : "Zone unavailable");
            detail.setText("Select to set up");
            return false;
        }
        status.setText(WorldClock.city(zone));
        title.setText((DateFormat.is24HourFormat(getContext()) ? WorldClock.HOURS : WorldClock.AM_PM).format(local));
        detail.setText(WorldClock.DATE.format(local));
        return true;
    }
}
