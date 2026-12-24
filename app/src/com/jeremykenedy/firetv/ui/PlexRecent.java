package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class PlexRecent {
    interface Callback {
        void loaded(PlexRecent result);
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static PlexRecent cached;
    final long session;
    final String source;
    final String message;
    final List<PlexLibrary.Item> items;
    private final long time = SystemClock.elapsedRealtime();

    private PlexRecent(long session, String source, String message, List<PlexLibrary.Item> items) {
        this.session = session;
        this.source = source;
        this.message = message;
        this.items = items;
    }

    private static PlexRecent empty(long session, String message) {
        return new PlexRecent(session, null, message, Collections.<PlexLibrary.Item>emptyList());
    }

    static void load(Context context, final boolean refresh, final Callback callback) {
        final Context app = context.getApplicationContext();
        final long session = PlexSession.snapshot();
        WORKER.execute(new Runnable() {
            @Override public void run() {
                final PlexRecent result = read(app, session, refresh);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        callback.loaded(PlexSession.current(session)
                                ? result : empty(session, "Plex connection changed"));
                    }
                });
            }
        });
    }

    private static PlexRecent read(Context context, long session, boolean refresh) {
        if (!RecommendationSources.sourceVisible(context, "com.plexapp.android"))
            return empty(session, "Plex cards hidden");
        try {
            if (refresh || cached == null || cached.session != session
                    || SystemClock.elapsedRealtime() - cached.time >= 60000) {
                cached = null;
                PlexConnection connection = PlexConnection.load(context);
                if (connection == null) return empty(session, "Connect Plex");
                PlexApi api = new PlexApi(context, session);
                api.verifyServer(connection);
                List<PlexLibrary.Item> items = PlexLibrary.items(api.server(connection, "/library/recentlyAdded"));
                cached = new PlexRecent(session, connection.sourceKey(), "", items);
            }
            String publisher = context.getPackageName();
            Set<String> hidden = HiddenCards.keys(context);
            List<PlexLibrary.Item> visible = new java.util.ArrayList<>();
            for (PlexLibrary.Item item : cached.items) {
                String id = PlexValues.providerItemId(cached.source, item.id);
                if (hidden.contains(FeaturedCardRules.key(publisher, false, id, ""))) continue;
                if (!item.seriesId.isEmpty()
                        && hidden.contains(HiddenCards.seriesKey(publisher, cached.source, item.seriesId))) continue;
                visible.add(item);
            }
            return new PlexRecent(session, cached.source, visible.isEmpty() ? "No new titles" : "", visible);
        } catch (Exception unavailable) {
            return empty(session, "Plex unavailable");
        }
    }

    String count() {
        return items.size() + (items.size() == 1 ? " title" : " titles");
    }
}
