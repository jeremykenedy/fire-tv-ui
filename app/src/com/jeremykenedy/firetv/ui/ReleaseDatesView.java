package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.LocalDate;
import java.util.List;

final class ReleaseDatesView extends StatusWidget implements ReleaseDates.Listener {
    private final ReleaseDates dates;

    ReleaseDatesView(Context context, String id) {
        super(context, 60000);
        dates = new ReleaseDates(context, id);
        status.setText("Release dates");
        title.setText("Checking...");
    }

    @Override void update() { dates.load(false, this); }

    @Override protected void onDetachedFromWindow() {
        dates.cancel();
        super.onDetachedFromWindow();
    }

    @Override public void display(ReleaseChart chart, List<ReleaseChart.Item> items, boolean failed) {
        if (dates.calendar()) {
            LocalDate today = LocalDate.now();
            CalendarRelease next = CalendarRelease.next(dates.releases(), today);
            status.setText(next == null ? "My release calendar" : next.type + "   |   " + next.countdown(today));
            title.setText(next == null ? "No upcoming dates" : next.title);
            detail.setText(next == null ? "Select to add" : ReleaseChart.DATE.format(next.date));
            return;
        }
        status.setText(chart == null ? "Release dates" : chart.label);
        if (items.isEmpty()) {
            title.setText(chart == null ? "Calendar or chart" : "Chart unavailable");
            detail.setText(chart == null ? "Select to set up" : "Select to retry");
            return;
        }
        ReleaseChart.Item preview = items.get(0);
        String pinned = dates.pinned();
        for (ReleaseChart.Item item : items) if (item.id.equals(pinned)) preview = item;
        title.setText(preview.title);
        detail.setText((failed ? "Saved  " : "") + ReleaseChart.DATE.format(preview.date));
    }
}
