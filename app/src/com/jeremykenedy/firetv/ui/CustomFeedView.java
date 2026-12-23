package com.jeremykenedy.firetv.ui;

import android.content.Context;
import org.json.JSONArray;

final class CustomFeedView extends StatusWidget {
    private final CustomFeed feed;
    private boolean loading;

    CustomFeedView(Context context, String id) {
        super(context, 60000);
        feed = new CustomFeed(context, id);
        show();
    }

    private void show() {
        String host = FeedHeadlines.host(feed.address());
        JSONArray entries = feed.items();
        status.setText(host == null ? "Custom feed" : host);
        title.setText(host == null ? "Choose a feed" : entries.length() > 0 ? entries.optString(0)
                : loading ? "Checking..." : "Unavailable");
        detail.setText(!feed.error().isEmpty() && entries.length() > 0 ? "Saved titles" : "Select to open");
    }

    @Override void update() {
        if (!loading && feed.due()) {
            loading = true;
            final String url = feed.address();
            CustomFeed.WORKER.execute(new Runnable() {
                @Override public void run() {
                    feed.refresh(url);
                    post(new Runnable() {
                        @Override public void run() { loading = false; show(); }
                    });
                }
            });
        }
        show();
    }
}
