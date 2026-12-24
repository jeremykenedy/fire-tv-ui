package com.jeremykenedy.firetv.ui;

import android.content.Context;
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
        status.setText(chart == null ? "Release dates" : chart.label);
        if (items.isEmpty()) {
            title.setText(chart == null ? "Choose a chart" : "Chart unavailable");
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
