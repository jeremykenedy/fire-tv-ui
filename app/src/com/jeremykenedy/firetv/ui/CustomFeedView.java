package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.util.List;
import com.jeremykenedy.firetv.ui.FeedHeadlines.Story;

final class CustomFeedView extends StatusWidget {
    private final CustomFeed feed;
    private boolean loading;

    private final boolean counts;

    CustomFeedView(Context context, String id, boolean counts) {
        super(context, 60000);
        this.counts = counts;
        feed = new CustomFeed(context, id);
        show();
    }

    private void show() {
        String host = FeedHeadlines.host(feed.address());
        List<Story> entries = feed.items();
        if (counts) {
            status.setText("Custom feed");
            title.setText(entries.size() + (entries.size() == 1 ? " title" : " titles"));
            detail.setText("Select to open");
            return;
        }
        status.setText(host == null ? "Custom feed" : host);
        title.setText(host == null ? "Choose a feed" : entries.size() > 0 ? entries.get(0).title
                : loading ? "Checking..." : feed.hasHidden() ? "All titles hidden" : "Unavailable");
        detail.setText(!feed.error().isEmpty() && entries.size() > 0 ? "Saved titles" : "Select to open");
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
