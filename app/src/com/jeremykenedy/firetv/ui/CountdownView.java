package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.Instant;
import java.time.ZonedDateTime;

final class CountdownView extends MinuteWidget {
    private final SharedPreferences prefs;

    CountdownView(Context context, String id) {
        super(context);
        prefs = context.getSharedPreferences("countdown_" + id, Context.MODE_PRIVATE);
    }

    @Override boolean update(Instant now) {
        String value = prefs.getString("target", null);
        status.setText(prefs.getString("label", "Countdown"));
        if (value == null) {
            title.setText("Set a date");
            detail.setText("Select to set up");
            return false;
        }
        ZonedDateTime target = ZonedDateTime.parse(value);
        detail.setText(Countdown.DATE.format(target));
        title.setText(Countdown.remaining(now, target));
        return now.isBefore(target.toInstant());
    }
}
