package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

final class CommuteView extends MinuteWidget {
    private final SharedPreferences prefs;

    CommuteView(Context context, String id) {
        super(context);
        prefs = context.getSharedPreferences("commute_" + id, Context.MODE_PRIVATE);
    }

    @Override boolean update(Instant now) {
        int days = prefs.getInt("days", 0);
        if (days == 0) {
            status.setText("Commute and transit");
            title.setText("Plan a trip");
            detail.setText("Select to set up");
            return false;
        }
        ZonedDateTime leave = Commute.departure(now.atZone(ZoneId.systemDefault()), days,
                prefs.getInt("arrival", 540), prefs.getInt("minutes", 30));
        status.setText(Commute.MODES[prefs.getInt("mode", 0)]);
        title.setText(now.isBefore(leave.toInstant()) ? "In " + Countdown.remaining(now, leave) : "Leave now");
        detail.setText("Leave " + Commute.TIME.format(leave));
        return true;
    }
}
