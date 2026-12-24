package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class SharedTitlesView extends StatusWidget {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private volatile int request;

    SharedTitlesView(Context context) {
        super(context, 60000);
        status.setText("Shared titles");
        title.setText("Checking...");
    }

    @Override protected void onDetachedFromWindow() {
        request++;
        super.onDetachedFromWindow();
    }

    @Override void update() {
        final int current = ++request;
        final Context context = getContext().getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override public void run() {
                if (current != request) return;
                WatchNextTitles feed = WatchNextTitles.load(context, true);
                final int titles = feed.items.size();
                final int apps = feed.countsByApp().size();
                final boolean limited = feed.message != null || feed.libraryError != null;
                if (current != request) return;
                post(new Runnable() {
                    @Override public void run() {
                        if (current != request || !isAttachedToWindow()) return;
                        if (titles == 0) {
                            title.setText(limited ? "Unavailable" : "No titles yet");
                            detail.setText(limited ? "Select for details" : "Browse by app");
                            return;
                        }
                        title.setText(titles + (titles == 1 ? " title" : " titles"));
                        detail.setText(apps + (apps == 1 ? " app" : " apps") + (limited ? " (partial)" : ""));
                    }
                });
            }
        });
    }
}
