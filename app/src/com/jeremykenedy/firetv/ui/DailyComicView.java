package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;

final class DailyComicView extends MinuteWidget {
    private final ComicScene preview;

    DailyComicView(Context context) {
        super(context);
        status.setText("Daily comic");
        title.setVisibility(GONE);
        detail.setVisibility(GONE);
        preview = new ComicScene(context);
        addView(preview, new LayoutParams(-1, 0, 1));
        update(Instant.now());
    }

    @Override boolean update(Instant now) {
        preview.show(DailyComic.index(now.atZone(ZoneId.systemDefault()).toLocalDate()), 0, false);
        return true;
    }
}
