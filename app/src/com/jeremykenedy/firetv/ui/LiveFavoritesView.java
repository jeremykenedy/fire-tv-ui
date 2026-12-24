package com.jeremykenedy.firetv.ui;

import android.content.Context;

final class LiveFavoritesView extends StatusWidget {
    private final boolean counts;
    private int request;

    LiveFavoritesView(Context context, boolean counts) {
        super(context, 60000);
        this.counts = counts;
        status.setText("Live TV favorites");
        title.setText("Checking guide...");
    }

    @Override void update() {
        final int current = ++request;
        if (counts) {
            int count = new LiveFavorites(getContext()).saved.size();
            title.setText(count + (count == 1 ? " favorite" : " favorites"));
            detail.setText("Select to open");
            return;
        }
        LiveFavorites.load(getContext(), true, new LiveFavorites.Callback() {
            @Override public void loaded(LiveFavorites guide) {
                if (request != current || !isAttachedToWindow()) return;
                LiveFavorites.Station station = guide.first();
                if (station == null) {
                    status.setText("Live TV favorites");
                    title.setText(guide.saved.isEmpty() ? "Choose channels"
                            : guide.message == null ? "Channels unavailable" : guide.message);
                    detail.setText("Select to open");
                } else {
                    status.setText(station.label);
                    title.setText("Now  " + station.now);
                    detail.setText("Next  " + station.next);
                }
            }
        });
    }
}
