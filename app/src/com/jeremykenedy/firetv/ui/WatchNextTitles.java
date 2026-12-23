package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.tv.TvContract;
import android.net.Uri;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.json.JSONObject;

final class WatchNextTitles {
    private static final String[] COLUMNS = {"_id", "package_name", "title", "internal_provider_id",
            "content_id", "intent_uri", "type", "canonical_genre", "duration_millis",
            "review_rating_style", "review_rating", "browsable"};
    final List<Item> items = new ArrayList<>();
    final Map<String, String> sources = new TreeMap<>();
    String message;

    static WatchNextTitles load(Context context) {
        WatchNextTitles feed = new WatchNextTitles();
        if (DeviceSettings.prefs(context).getBoolean("hide_watch_next", false)) {
            feed.message = "Featured cards are off. Turn them on in UI settings to browse Watch Next.";
            return feed;
        }
        Set<String> seen = new HashSet<>();
        try (Cursor rows = context.getContentResolver().query(
                Uri.parse("content://android.media.tv/watch_next_program"), COLUMNS, null, null, null)) {
            JSONObject visibility = new JSONObject(DeviceSettings.prefs(context).getString("app_visibility", "{}"));
            if (rows == null) throw new IllegalStateException();
            while (rows.getPosition() < 4095 && rows.moveToNext()) {
                if (rows.isNull(6) || rows.getInt(6) < 0 || rows.getInt(6) > 3 || rows.getInt(11) == 0) continue;
                String source = rows.getString(1);
                if (TextUtils.isEmpty(source) || TextUtils.isEmpty(rows.getString(2))) continue;
                JSONObject app = visibility.optJSONObject(source);
                if (app != null && app.optBoolean("hideWatchNext", false)) continue;
                if (!HiddenCards.visible(context, rows, true)) continue;
                String key = HiddenCards.key(context, rows, true);
                if (key == null || !seen.add(key)) continue;
                if (!feed.sources.containsKey(source)) {
                    feed.sources.put(source, label(context, source));
                }
                feed.items.add(new Item(key, rows));
            }
            if (feed.items.isEmpty()) feed.message = "No visible movies or shows. Open a compatible app that shares titles with Watch Next, then refresh.";
        } catch (Exception unavailable) {
            feed.items.clear();
            feed.sources.clear();
            feed.message = "Watch Next is unavailable on this TV.";
        }
        return feed;
    }

    private static String label(Context context, String source) {
        try {
            return context.getPackageManager().getApplicationInfo(source, 0)
                    .loadLabel(context.getPackageManager()).toString();
        } catch (Exception unavailable) { return source; }
    }

    static final class Item {
        final String key, source, title, route, identity;
        final boolean movie;
        final long duration;
        final Set<String> genres = new TreeSet<>();
        final WatchFilters.Score score;

        Item(String key, Cursor row) {
            this.key = key;
            source = row.getString(1);
            title = row.getString(2);
            route = row.getString(5);
            // Keep titles and potentially temporary provider URLs out of saved preferences.
            identity = FeaturedCardRules.key(key, true, title.length() + ":" + title + route, "");
            movie = row.getInt(6) == 0;
            for (String genre : TvContract.Programs.Genres.decode(row.getString(7))) {
                if (TvContract.Programs.Genres.isCanonical(genre)) {
                    genres.add(genre.charAt(0) + genre.substring(1).replace('_', ' ').toLowerCase(Locale.US));
                }
            }
            duration = row.getLong(8);
            score = row.isNull(9) ? null : WatchFilters.Score.parse(row.getInt(9), row.getString(10));
        }

        String description(String app, boolean details) {
            String result = app + (movie ? "  /  Movie" : "  /  Show");
            if (duration > 0) result += "  /  " + (1 + (duration - 1) / 60000) + " min";
            if (!genres.isEmpty()) result += "  /  " + TextUtils.join(", ", genres);
            if (score == null) return result + "  /  Rating unavailable";
            if (details) return result + "\nRating from " + app + ": " + score.label + "  /  " + score.details;
            result += "  /  " + app + " rating " + score.label;
            return result;
        }

        Intent link() {
            if (TextUtils.isEmpty(route)) return null;
            try {
                Intent posted = Intent.parseUri(route, Intent.URI_INTENT_SCHEME);
                Uri uri = posted.getData();
                if (uri == null || !Intent.ACTION_VIEW.equals(posted.getAction())
                        || posted.getSelector() != null || uri.getScheme() == null
                        || "file".equalsIgnoreCase(uri.getScheme()) || "content".equalsIgnoreCase(uri.getScheme())
                        || (posted.getPackage() != null && !source.equals(posted.getPackage()))
                        || (posted.getComponent() != null && !source.equals(posted.getComponent().getPackageName())))
                    return null;
                return new Intent(Intent.ACTION_VIEW, uri).setPackage(source);
            } catch (Exception invalid) { return null; }
        }
    }
}
