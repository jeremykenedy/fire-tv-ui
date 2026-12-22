package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.Instant;
import java.time.ZoneId;

final class HoroscopeView extends MinuteWidget {
    private final SharedPreferences prefs;
    private final String id;

    HoroscopeView(Context context, String id) {
        super(context);
        this.id = id;
        prefs = context.getSharedPreferences("horoscope", Context.MODE_PRIVATE);
    }

    @Override boolean update(Instant now) {
        int index = prefs.getInt(id, -1);
        status.setText("For entertainment");
        if (!Horoscope.valid(index)) {
            title.setText("Horoscope");
            detail.setText("Choose a sign");
            return false;
        }
        Horoscope today = new Horoscope(index, now.atZone(ZoneId.systemDefault()).toLocalDate());
        title.setText(today.sign);
        detail.setText(today.heading);
        return true;
    }
}
