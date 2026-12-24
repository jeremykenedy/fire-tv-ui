package com.jeremykenedy.firetv.ui;

import android.content.Context;

final class FavoriteTitlesView extends StatusWidget {
    private final boolean counts;
    private final String id;
    private int request;

    FavoriteTitlesView(Context context, String id, boolean counts) {
        super(context, 60000);
        this.id = id;
        this.counts = counts;
        status.setText("Favorite titles");
        title.setText("Checking...");
    }

    @Override void update() {
        final int current = ++request;
        if (counts) {
            title.setText(new FavoriteTitles(getContext(), id).saved.size() + " saved");
            detail.setText("Select to open");
            return;
        }
        FavoriteTitles.load(getContext(), id, true, new FavoriteTitles.Listener() {
            @Override public void loaded(FavoriteTitles list) {
                if (request != current || !isAttachedToWindow()) return;
                for (String key : list.saved) {
                    WatchNextTitles.Item item = list.available.get(key);
                    if (item == null) continue;
                    title.setText(item.title);
                    detail.setText(list.source(item) + "  |  " + list.saved.size() + " saved");
                    return;
                }
                title.setText(list.saved.isEmpty() ? "Add a favorite" : "Titles unavailable");
                detail.setText("Select to open");
            }
        });
    }
}
