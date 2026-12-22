package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;

final class HistoryView extends MinuteWidget {
    HistoryView(Context context) {
        super(context);
        status.setText("On This Day");
        detail.setText("Explore history");
        update(Instant.now());
    }

    @Override boolean update(Instant now) {
        title.setText(HistoryDay.DATE.format(now.atZone(ZoneId.systemDefault()).toLocalDate()));
        return true;
    }
}
