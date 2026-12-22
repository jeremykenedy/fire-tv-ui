package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;

final class InspirationView extends MinuteWidget {
    InspirationView(Context context) {
        super(context);
        status.setText("Daily Inspiration");
        detail.setText("Select to read");
    }

    @Override boolean update(Instant now) {
        title.setText(Inspiration.forDate(now.atZone(ZoneId.systemDefault()).toLocalDate()).title);
        return true;
    }
}
