package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.tv.TvContract;
import android.net.Uri;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
    final Map<String, String> libraries = new LinkedHashMap<>();
    String message;
    String libraryError;

    static WatchNextTitles load(Context context) {
        return load(context, false);
    }

    static WatchNextTitles load(Context context, boolean allTypes) {
        WatchNextTitles feed = new WatchNextTitles();
        feed.libraries.put("", "Watch Next");
        feed.libraries.put(WatchFilters.ALL_LIBRARIES, "All shared titles");
        if (DeviceSettings.prefs(context).getBoolean("hide_watch_next", false)) {
            feed.message = "Featured cards are off. Turn them on in UI settings to browse titles.";
            return feed;
        }
        try {
            feed.read(context, null, allTypes);
        } catch (Exception unavailable) {
            feed.message = "Watch Next is unavailable on this TV.";
        }
        try {
            feed.read(context, channels(context), allTypes);
        } catch (Exception unavailable) {
            feed.libraryError = "Shared libraries are unavailable on this TV.";
        }
        return feed;
    }

    Map<String, Integer> countsByApp() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Item item : items) counts.put(item.service, counts.getOrDefault(item.service, 0) + 1);
        return counts;
    }

    private static final class Channel {
        final String owner, key, name;

        Channel(String owner, String key, String name) {
            this.owner = owner;
            this.key = key;
            this.name = name;
        }
    }

    private static Map<Long, Channel> channels(Context context) throws Exception {
        Map<Long, Channel> result = new HashMap<>();
        JSONObject visibility = new JSONObject(DeviceSettings.prefs(context).getString("channel_visibility", "{}"));
        try (Cursor rows = context.getContentResolver().query(TvContract.Channels.CONTENT_URI,
                new String[]{"_id", "package_name", "type", "internal_provider_id", "display_name"}, null, null, null)) {
            if (rows == null) throw new IllegalStateException();
            while (rows.getPosition() < 4095 && rows.moveToNext()) {
                if (!TvContract.Channels.TYPE_PREVIEW.equals(rows.getString(2))) continue;
                long id = rows.getLong(0);
                String source = rows.getString(1);
                JSONObject channel = visibility.optJSONObject(Long.toString(id));
                if (channel != null && channel.optBoolean("isHidden", false)) continue;
                if (TextUtils.isEmpty(source) || TextUtils.isEmpty(rows.getString(4))) continue;
                String name = rows.getString(4);
                String key = CardOrder.feedKey(source, rows.getString(3), name);
                if (key != null) result.put(id, new Channel(source, key, name));
            }
        }
        return result;
    }

    private void read(Context context, Map<Long, Channel> channels, boolean allTypes) throws Exception {
        boolean watch = channels == null;
        int lastType = allTypes ? TvContract.PreviewPrograms.TYPE_STATION : TvContract.PreviewPrograms.TYPE_TV_EPISODE;
        if (!watch && channels.isEmpty()) return;
        String[] columns = watch ? COLUMNS : Arrays.copyOf(COLUMNS, COLUMNS.length + 2);
        if (!watch) {
            columns[12] = "channel_id";
            columns[13] = "internal_provider_data";
        }
        Uri uri = watch ? TvContract.WatchNextPrograms.CONTENT_URI : TvContract.PreviewPrograms.CONTENT_URI;
        Map<String, Item> visible = new LinkedHashMap<>();
        JSONObject visibility = new JSONObject(DeviceSettings.prefs(context).getString("app_visibility", "{}"));
        try (Cursor rows = context.getContentResolver().query(uri, columns, null, null, null)) {
            if (rows == null) throw new IllegalStateException();
            while (rows.getPosition() < 4095 && rows.moveToNext()) {
                if (rows.isNull(6) || rows.getInt(6) < 0 || rows.getInt(6) > lastType || rows.getInt(11) == 0) continue;
                String source = rows.getString(1);
                if (TextUtils.isEmpty(source) || TextUtils.isEmpty(rows.getString(2))) continue;
                Channel channel = watch ? null : channels.get(rows.getLong(12));
                if (!watch && (channel == null || !source.equals(channel.owner))) continue;
                JSONObject app = visibility.optJSONObject(source);
                if (app != null && app.optBoolean("hideWatchNext", false)) continue;
                if (!HiddenCards.visible(context, rows, watch)) continue;
                String key = HiddenCards.key(context, rows, watch);
                if (key == null) continue;
                Item item = visible.get(key);
                if (item == null) {
                    String service = RecommendationSources.row(context, rows);
                    item = new Item(key, rows, service, context.getPackageName());
                    visible.put(key, item);
                    if (!sources.containsKey(service)) sources.put(service, label(context, service));
                }
                if (!watch) {
                    libraries.put(channel.key, sources.get(item.service) + " / " + channel.name);
                    item.libraries.add(channel.key);
                }
            }
        }
        items.addAll(visible.values());
    }

    private static String label(Context context, String source) {
        String known = RecommendationRules.label(source);
        if (known != null) return known;
        try {
            return context.getPackageManager().getApplicationInfo(source, 0)
                    .loadLabel(context.getPackageManager()).toString();
        } catch (Exception unavailable) { return source; }
    }

    static final class Item {
        final String key, source, title, route, identity;
        final Set<String> libraries = new TreeSet<>();
        final String service;
        final boolean local;
        final boolean movie;
        final String kind;
        final long duration;
        final Set<String> genres = new TreeSet<>();
        final WatchFilters.Score score;

        Item(String key, Cursor row, String service, String launcher) {
            this.service = service;
            local = launcher.equals(row.getString(1));
            this.key = key;
            source = row.getString(1);
            title = row.getString(2);
            route = row.getString(5);
            // Keep titles and potentially temporary provider URLs out of saved preferences.
            identity = FeaturedCardRules.key(key, true, title.length() + ":" + title + route, "");
            movie = row.getInt(6) == TvContract.PreviewPrograms.TYPE_MOVIE;
            kind = kind(row.getInt(6));
            for (String genre : TvContract.Programs.Genres.decode(row.getString(7))) {
                if (TvContract.Programs.Genres.isCanonical(genre)) {
                    genres.add(genre.charAt(0) + genre.substring(1).replace('_', ' ').toLowerCase(Locale.US));
                }
            }
            duration = row.getLong(8);
            score = row.isNull(9) ? null : WatchFilters.Score.parse(row.getInt(9), row.getString(10));
        }

        private static String kind(int type) {
            switch (type) {
                case TvContract.PreviewPrograms.TYPE_MOVIE: return "Movie";
                case TvContract.PreviewPrograms.TYPE_CLIP: return "Clip";
                case TvContract.PreviewPrograms.TYPE_EVENT: return "Event";
                case TvContract.PreviewPrograms.TYPE_CHANNEL: return "Channel";
                case TvContract.PreviewPrograms.TYPE_TRACK: return "Track";
                case TvContract.PreviewPrograms.TYPE_ALBUM: return "Album";
                case TvContract.PreviewPrograms.TYPE_ARTIST: return "Artist";
                case TvContract.PreviewPrograms.TYPE_PLAYLIST: return "Playlist";
                case TvContract.PreviewPrograms.TYPE_STATION: return "Station";
                default: return "Show";
            }
        }

        String description(String app, boolean details) {
            String result = app + "  /  " + kind;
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
                Intent result = new Intent(Intent.ACTION_VIEW, uri).setPackage(source);
                if (local && posted.getComponent() != null) {
                    String name = posted.getComponent().getClassName();
                    if (!(source + ".PlexItemActivity").equals(name)
                            && !(source + ".RecommendationItemActivity").equals(name)) return null;
                    result.setComponent(posted.getComponent());
                }
                return result;
            } catch (Exception invalid) { return null; }
        }
    }
}
