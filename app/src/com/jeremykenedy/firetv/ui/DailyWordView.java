package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;

final class DailyWordView extends MinuteWidget {
    DailyWordView(Context context) {
        super(context);
        status.setText("Daily Word");
    }

    @Override boolean update(Instant now) {
        DailyWord entry = DailyWord.forDate(now.atZone(ZoneId.systemDefault()).toLocalDate());
        title.setText(entry.word);
        detail.setText(entry.part);
        return true;
    }
}
