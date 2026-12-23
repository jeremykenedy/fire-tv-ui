package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

final class DailyArtView extends MinuteWidget implements DailyArtImage.Listener {
    private final DailyArtImage image;
    private LocalDate displayed;

    DailyArtView(Context context) {
        super(context);
        status.setText("Daily Art");
        title.setVisibility(GONE);
        detail.setVisibility(GONE);
        image = new DailyArtImage(context, this);
        addView(image, new LayoutParams(-1, 0, 1));
    }

    @Override boolean update(Instant now) {
        LocalDate today = now.atZone(ZoneId.systemDefault()).toLocalDate();
        if (!today.equals(displayed)) {
            displayed = today;
            image.load(today, true);
        }
        return true;
    }

    @Override protected void onDetachedFromWindow() {
        displayed = null;
        super.onDetachedFromWindow();
    }

    @Override public void show(String name, String credit, String source) {
        title.setText(name);
        title.setVisibility(source.isEmpty() ? VISIBLE : GONE);
        if (source.isEmpty()) displayed = null;
    }
}
