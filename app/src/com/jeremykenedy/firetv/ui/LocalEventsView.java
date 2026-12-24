package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.ZoneId;

final class LocalEventsView extends StatusWidget implements LocalEvents.Listener {
    private final LocalEvents calendar;
    private final boolean counts;

    LocalEventsView(Context context, String id, boolean counts) {
        super(context, 60000);
        this.counts = counts;
        calendar = new LocalEvents(context, id);
        status.setText("Local events");
        title.setText("Checking...");
    }

    @Override void update() { calendar.load(false, this); }

    @Override protected void onDetachedFromWindow() {
        calendar.cancel();
        super.onDetachedFromWindow();
    }

    @Override public void show(String host, PublicEvents events) {
        status.setText(host == null || counts ? "Local events" : host);
        if (host == null || events == null || events.items.isEmpty()) {
            title.setText(host == null ? "Add calendar" : events == null ? "Unavailable" : "No events listed");
            detail.setText("Select to open");
        } else if (counts) {
            int n = events.items.size();
            title.setText(n + (n == 1 ? " event" : " events"));
            detail.setText("Select to open");
        } else {
            PublicEvents.Event first = events.items.get(0);
            title.setText(first.title);
            detail.setText(first.when(ZoneId.systemDefault()));
        }
    }
}
