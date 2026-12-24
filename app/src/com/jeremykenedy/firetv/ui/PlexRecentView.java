package com.jeremykenedy.firetv.ui;

import android.content.Context;

final class PlexRecentView extends StatusWidget implements PlexRecent.Callback {
    private final boolean counts;
    private boolean loading;
    private long session = -1;

    PlexRecentView(Context context, boolean counts) {
        super(context, 60000);
        this.counts = counts;
        status.setText("Plex recent additions");
        title.setText("Checking Plex...");
    }

    @Override void update() {
        if (!PlexSession.current(session)) {
            title.setText("Checking Plex...");
            detail.setText("");
        }
        if (loading) return;
        loading = true;
        PlexRecent.load(getContext(), false, this);
    }

    @Override public void loaded(PlexRecent result) {
        loading = false;
        session = result.session;
        if (!isAttachedToWindow()) return;
        if (!PlexSession.current(session) && hasWindowFocus()) {
            update();
            return;
        }
        if (result.items.isEmpty()) {
            title.setText(result.message);
            detail.setText("Select to open");
        } else {
            title.setText(counts ? result.count() : result.items.get(0).title);
            detail.setText(counts ? "Select to open" : result.count() + "  |  Select to browse");
        }
    }
}
