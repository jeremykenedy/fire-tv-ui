package com.jeremykenedy.firetv.ui;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CardSourcesActivity extends CardActivity {
    private TextView report;
    private TextView recommendations;
    private TextView refresh;
    private int generation;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Featured card sources");
        LinearLayout body = scrollBody();
        recommendations = button("App recommendation cards", new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(CardSourcesActivity.this, RecommendationCardsActivity.class));
            }
        });
        addButton(body, recommendations);
        report = text("Reading card sources...", 18, INK);
        body.addView(report);
        body.addView(
                text(
                        "Fire TV recommendations inside Amazon Home use a separate service. Only"
                                + " Android TV cards published by apps appear here. Widgets are a"
                                + " separate UI settings option.",
                        17,
                        MUTED));
        refresh =
                button(
                        "Refresh sources",
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                readSources();
                            }
                        });
        addButton(body, refresh);
        addButton(
                body,
                button(
                        "Reload home cards",
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Intent home =
                                        getPackageManager()
                                                .getLaunchIntentForPackage(getPackageName());
                                if (home != null) {
                                    home.addCategory(Intent.CATEGORY_HOME);
                                    home.addFlags(
                                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                    startActivity(home);
                                    finish();
                                }
                            }
                        }));
        addButton(
                body,
                button(
                        "Connect your own Plex library",
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(
                                        new Intent(
                                                CardSourcesActivity.this, PlexCardsActivity.class));
                            }
                        }));
        recommendations.requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        readSources();
    }

    private void readSources() {
        recommendations.setText(CardSourceStatus.recommendations(
                RecommendationService.enabled(this), RecommendationService.hasAccess(this),
                RecommendationService.isConnected()));
        final int request = ++generation;
        refresh.setClickable(false);
        report.setText("Reading card sources...");
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                final Source preview = read("preview_program");
                                final Source watchNext = read("watch_next_program");
                                final Source channels = read("channel");
                                final boolean hidden =
                                        DeviceSettings.prefs(CardSourcesActivity.this)
                                                .getBoolean("hide_watch_next", false);
                                final String value =
                                        CardSourceStatus.summary(
                                                        hidden,
                                                        preview.count,
                                                        watchNext.count,
                                                        preview.error != null
                                                                || watchNext.error != null)
                                                + "\n\n"
                                                + requestedApps(preview, watchNext)
                                                + "\n\n"
                                                + preview.describe(
                                                        "Featured cards", CardSourcesActivity.this)
                                                + "\n\n"
                                                + watchNext.describe(
                                                        "System Watch Next",
                                                        CardSourcesActivity.this)
                                                + "\n\n"
                                                + channels.describe(
                                                        "Live TV and app channels",
                                                        CardSourcesActivity.this)
                                                + "\n\n"
                                                + personalFeeds();
                                runOnUiThread(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                if (!isFinishing()
                                                        && !isDestroyed()
                                                        && request == generation) {
                                                    report.setText(value);
                                                    refresh.setClickable(true);
                                                }
                                            }
                                        });
                            }
                        },
                        "read-card-sources")
                .start();
    }

    private String requestedApps(Source preview, Source watchNext) {
        Source shared = sharedCards();
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, Boolean> installed = new LinkedHashMap<>();
        for (String source : RecommendationRules.PACKAGES) {
            String label = RecommendationRules.label(source);
            if (!counts.containsKey(label)) { counts.put(label, 0); installed.put(label, false); }
            for (Source snapshot : new Source[] {preview, watchNext, shared}) {
                Integer count = snapshot.packages.get(source);
                if (count != null) counts.put(label, counts.get(label) + count);
            }
            try {
                getPackageManager().getApplicationInfo(source, 0);
                installed.put(label, true);
            } catch (android.content.pm.PackageManager.NameNotFoundException absent) { }
        }
        boolean failed = preview.error != null || watchNext.error != null || shared.error != null;
        StringBuilder value = new StringBuilder("Cards from your apps:");
        for (String label : counts.keySet()) {
            value.append("\n").append(label).append(": ")
                    .append(CardSourceStatus.app(installed.get(label), counts.get(label), failed));
        }
        return value.append("\n\nCounts include shared recommendations and connected Plex feeds."
                + " Hidden cards remain published; an installed app alone does not supply content.")
                .toString();
    }

    private Source sharedCards() {
        Source result = new Source();
        Map<Long, String> channels = new LinkedHashMap<>();
        try {
            try (Cursor cursor = getContentResolver().query(
                    Uri.parse("content://android.media.tv/channel"),
                    new String[] {"_id", "package_name", "internal_provider_id"}, null, null, null)) {
                if (cursor == null) throw new IllegalStateException();
                while (cursor.moveToNext()) {
                    if (!getPackageName().equals(cursor.getString(1))) continue;
                    String provider = cursor.getString(2);
                    if (provider == null) continue;
                    String source = null;
                    String prefix = "fire-tv-ui-recommendations:";
                    if (provider.startsWith(prefix)) {
                        String candidate = provider.substring(prefix.length());
                        if (RecommendationRules.label(candidate) != null) source = candidate;
                    } else if (PlexFeedData.label(provider) != null) source = "com.plexapp.android";
                    if (source != null) channels.put(cursor.getLong(0), source);
                }
            }
            try (Cursor cursor = getContentResolver().query(
                    Uri.parse("content://android.media.tv/preview_program"),
                    new String[] {"package_name", "channel_id"}, null, null, null)) {
                if (cursor == null) throw new IllegalStateException();
                while (cursor.moveToNext()) {
                    if (!getPackageName().equals(cursor.getString(0))) continue;
                    String source = channels.get(cursor.getLong(1));
                    if (source == null) continue;
                    Integer previous = result.packages.get(source);
                    result.packages.put(source, previous == null ? 1 : previous + 1);
                }
            }
        } catch (Exception unavailable) { result.error = "Shared cards could not be read."; }
        return result;
    }

    private String personalFeeds() {
        Map<Long, String> feeds = new LinkedHashMap<>();
        Map<Long, Integer> counts = new LinkedHashMap<>();
        try {
            try (Cursor cursor =
                    getContentResolver()
                            .query(
                                    Uri.parse("content://android.media.tv/channel"),
                                    new String[] {
                                        "_id",
                                        "package_name",
                                        "internal_provider_id",
                                        "display_name"
                                    },
                                    null,
                                    null,
                                    null)) {
                if (cursor == null) return "Your Plex library feeds: unavailable.";
                while (cursor.moveToNext()) {
                    if (!getPackageName().equals(cursor.getString(1))) continue;
                    String logical = cursor.getString(2);
                    String name = PlexFeedData.label(logical);
                    if (name != null
                            && logical.startsWith("fire-tv-ui-plex-profile-")
                            && !cursor.isNull(3)
                            && !cursor.getString(3).trim().isEmpty()) name = cursor.getString(3);
                    if (name != null) {
                        feeds.put(cursor.getLong(0), name);
                        counts.put(cursor.getLong(0), 0);
                    }
                }
            }
            if (feeds.isEmpty())
                return "Your Plex library: no personal feeds have been published."
                        + " Connect your own server to add Continue Watching and Recently Added.";
            try (Cursor cursor =
                    getContentResolver()
                            .query(
                                    Uri.parse("content://android.media.tv/preview_program"),
                                    new String[] {"channel_id"},
                                    null,
                                    null,
                                    null)) {
                if (cursor == null) return "Your Plex library feeds: card counts unavailable.";
                while (cursor.moveToNext()) {
                    long id = cursor.getLong(0);
                    if (counts.containsKey(id)) counts.put(id, counts.get(id) + 1);
                }
            }
            StringBuilder report = new StringBuilder("Your Plex library feeds:");
            for (Map.Entry<Long, String> feed : feeds.entrySet()) {
                report.append("\n")
                        .append(feed.getValue())
                        .append(": ")
                        .append(counts.get(feed.getKey()))
                        .append(" published cards");
            }
            return report.toString();
        } catch (Exception unavailable) {
            return "Your Plex library feeds: unavailable. The TV provider could not read these"
                    + " feeds.";
        }
    }

    private Source read(String table) {
        Source source = new Source();
        try (Cursor cursor =
                getContentResolver()
                        .query(
                                Uri.parse("content://android.media.tv/" + table),
                                new String[] {"_id", "package_name"},
                                null,
                                null,
                                null)) {
            if (cursor == null) {
                source.error = "The TV provider returned no cursor.";
                return source;
            }
            int packageIndex = cursor.getColumnIndexOrThrow("package_name");
            while (cursor.moveToNext()) {
                source.count++;
                String name = cursor.getString(packageIndex);
                Integer previous = source.packages.get(name);
                source.packages.put(name, previous == null ? 1 : previous + 1);
            }
        } catch (SecurityException error) {
            source.error = "The TV provider did not permit this app to read this source.";
        } catch (Exception error) {
            source.error =
                    "The TV provider could not read this source ("
                            + error.getClass().getSimpleName()
                            + ").";
        }
        return source;
    }

    private static final class Source {
        int count;
        String error;
        final Map<String, Integer> packages = new LinkedHashMap<>();

        String describe(String label, android.content.Context context) {
            if (error != null) {
                return label + ": unavailable. " + error;
            }
            StringBuilder value = new StringBuilder(label).append(": ").append(count);
            for (Map.Entry<String, Integer> item : packages.entrySet()) {
                String name;
                try {
                    name =
                            context.getPackageManager()
                                    .getApplicationLabel(
                                            context.getPackageManager()
                                                    .getApplicationInfo(item.getKey(), 0))
                                    .toString();
                } catch (android.content.pm.PackageManager.NameNotFoundException unavailable) {
                    name = "An app that is no longer installed";
                }
                value.append("\n").append(name).append(": ").append(item.getValue());
            }
            return value.toString();
        }
    }
}
