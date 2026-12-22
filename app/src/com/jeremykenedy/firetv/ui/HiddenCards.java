package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class HiddenCards {
    static final String SETTING = "hidden_featured_cards";
    static final String SERIES_LABELS = "hidden_featured_series_labels";
    private static final Map<String, Card> cards = new LinkedHashMap<>();

    private HiddenCards() {}

    public static boolean visible(Context context, Cursor cursor, boolean watchNext) {
        Card card = identify(context, cursor, watchNext);
        if (card == null) return true;
        Card series = series(context, cursor, watchNext);
        remember(card);
        if (series != null) remember(series);
        Set<String> hidden = keys(context);
        return RecommendationSources.visible(context, cursor)
                && !hidden.contains(card.key) && (series == null || !hidden.contains(series.key));
    }

    private static void remember(Card card) {
        synchronized (cards) {
            cards.put(card.key, card);
            while (cards.size() > 2048) cards.remove(cards.keySet().iterator().next());
        }
    }

    static String seriesKey(String publisher, String source, String id) {
        return FeaturedCardRules.key(publisher, false,
                "plex-series:" + PlexValues.providerItemId(source, id), "");
    }

    static void hideShow(Context context, String source, PlexLibrary.Item item) {
        String key = seriesKey(context.getPackageName(), source, item.seriesId);
        String title = seriesLabel(item.seriesTitle, item.seriesId);
        Set<String> hidden = withKey(context, key);
        Set<String> labels = seriesLabels(context);
        for (java.util.Iterator<String> i = labels.iterator(); i.hasNext();)
            if (i.next().startsWith(key + "\n")) i.remove();
        labels.add(key + "\n" + title);
        save(context, hidden, labels);
    }

    private static String seriesLabel(String title, String id) {
        String label = "Entire show: " + (title.isEmpty() ? "Plex show " + id : title);
        return label.length() > 512 ? label.substring(0, 512) : label;
    }

    private static Card series(Context context, Cursor cursor, boolean watchNext) {
        if (watchNext || !context.getPackageName().equals(value(cursor, "package_name"))) return null;
        try {
            android.content.Intent launch = android.content.Intent.parseUri(
                    value(cursor, "intent_uri"), android.content.Intent.URI_INTENT_SCHEME);
            Uri uri = launch.getData();
            if (launch.getComponent() == null
                    || !(context.getPackageName() + ".PlexItemActivity").equals(launch.getComponent().getClassName())
                    || uri == null || !"firetvui".equals(uri.getScheme())
                    || !"plex".equals(uri.getAuthority()) || uri.getQuery() != null
                    || uri.getFragment() != null || !PlexValues.itemPath(uri.getEncodedPath())) return null;
            int column = cursor.getColumnIndex("internal_provider_data");
            if (column < 0 || cursor.isNull(column)) return null;
            byte[] bytes = cursor.getBlob(column);
            if (bytes == null || bytes.length > 8192) return null;
            org.json.JSONObject metadata = new org.json.JSONObject(
                    new String(bytes, java.nio.charset.StandardCharsets.UTF_8))
                    .getJSONObject("fire_tv_ui_plex_series");
            String source = metadata.getString("source");
            if (!source.equals(uri.getPathSegments().get(1))) return null;
            String id = metadata.getString("ratingKey");
            String key = seriesKey(context.getPackageName(), source, id);
            return new Card(key, context.getPackageName(),
                    seriesLabel(metadata.optString("title", ""), id), -1);
        } catch (Exception unavailable) {
            return null;
        }
    }

    static Card identify(Context context, Cursor cursor, boolean watchNext) {
        String source = value(cursor, "package_name");
        String intent = value(cursor, "intent_uri");
        String key =
                FeaturedCardRules.key(
                        source,
                        watchNext,
                        providerId(context, source, value(cursor, "internal_provider_id"), intent),
                        value(cursor, "content_id"));
        if (key == null) {
            int rowIndex = cursor.getColumnIndex("_id");
            if (rowIndex >= 0 && !cursor.isNull(rowIndex)) {
                long row = cursor.getLong(rowIndex);
                if (row > 0) key = FeaturedCardRules.rowKey(source, watchNext, row);
            }
        }
        int channelIndex = cursor.getColumnIndex("channel_id");
        long channel = channelIndex < 0 ? -1 : cursor.getLong(channelIndex);
        return key == null ? null : new Card(key, source, value(cursor, "title"), channel,
                FeaturedCardRules.lookup(source, watchNext, intent));
    }

    private static String providerId(Context context, String source, String id, String intent) {
        if (!context.getPackageName().equals(source)) return id;
        try {
            android.content.Intent launch =
                    android.content.Intent.parseUri(
                            intent, android.content.Intent.URI_INTENT_SCHEME);
            Uri data = launch.getData();
            if (launch.getComponent() == null
                    || !(source + ".PlexItemActivity").equals(launch.getComponent().getClassName())
                    || data == null
                    || !"firetvui".equals(data.getScheme())
                    || !"plex".equals(data.getAuthority())
                    || data.getQuery() != null
                    || data.getFragment() != null
                    || !PlexValues.itemPath(data.getEncodedPath())) return id;
            String item = data.getPathSegments().get(2);
            String canonical = PlexValues.providerItemId(data.getPathSegments().get(1), item);
            return id.equals(item) || id.equals(canonical) ? canonical : id;
        } catch (Exception unavailable) {
            return id;
        }
    }

    public static String key(Context context, Cursor cursor, boolean watchNext) {
        Card card = identify(context, cursor, watchNext);
        return card == null ? null : card.key;
    }

    static Card selected(String key, String source, String title, long channel) {
        if (!FeaturedCardRules.validKey(key)) return null;
        return new Card(key, source, title, channel);
    }

    static Card card(String key) {
        synchronized (cards) { return cards.get(key); }
    }

    static Card card(String source, Uri intent, boolean watchNext) {
        String lookup = FeaturedCardRules.lookup(source, watchNext, intent == null ? "" : intent.toString());
        synchronized (cards) {
            Card found = null;
            for (Card card : cards.values()) if (lookup.equals(card.lookup)) {
                if (found != null) return null;
                found = card;
            }
            return found;
        }
    }

    static boolean scan(Context context) {
        boolean available = true;
        for (String table : new String[] {"preview_program", "watch_next_program"}) {
            try (Cursor cursor =
                    context.getContentResolver()
                            .query(
                                    Uri.parse("content://android.media.tv/" + table),
                                    new String[] {
                                        "_id",
                                        "package_name",
                                        "title",
                                        "internal_provider_id",
                                        "content_id",
                                        "intent_uri",
                                        "internal_provider_data"
                                    },
                                    null,
                                    null,
                                    null)) {
                if (cursor == null) {
                    available = false;
                    continue;
                }
                int count = 0;
                while (count++ < 4096 && cursor.moveToNext())
                    visible(context, cursor, "watch_next_program".equals(table));
            } catch (Exception unavailable) {
                available = false;
            }
        }
        return available;
    }

    static Set<String> keys(Context context) {
        return new HashSet<>(
                DeviceSettings.prefs(context)
                        .getStringSet(SETTING, java.util.Collections.<String>emptySet()));
    }

    static void hide(Context context, String key) {
        save(context, withKey(context, key));
    }

    private static Set<String> withKey(Context context, String key) {
        if (!FeaturedCardRules.validKey(key))
            throw new IllegalArgumentException("Invalid card identity.");
        Set<String> hidden = keys(context);
        if (hidden.size() >= 2048 && !hidden.contains(key))
            throw new IllegalStateException("Restore a hidden card before hiding another.");
        hidden.add(key);
        return hidden;
    }

    static void restore(Context context, String key) {
        Set<String> hidden = keys(context);
        hidden.remove(key);
        save(context, hidden);
    }

    static void restore(Context context, Set<String> selected) {
        Set<String> hidden = keys(context);
        hidden.removeAll(selected);
        save(context, hidden);
    }

    static void restoreAll(Context context) {
        save(context, java.util.Collections.<String>emptySet());
    }

    static String label(Context context, String key) {
        for (String value : seriesLabels(context))
            if (value.startsWith(key + "\n")) return value.substring(65);
        synchronized (cards) {
            for (Card card : cards.values()) if (card.key.equals(key)) return card.title;
        }
        return "Unavailable card (" + key.substring(0, 8) + ")";
    }

    private static Set<String> seriesLabels(Context context) {
        return new HashSet<>(DeviceSettings.prefs(context)
                .getStringSet(SERIES_LABELS, java.util.Collections.<String>emptySet()));
    }

    private static void save(Context context, Set<String> hidden) {
        save(context, hidden, seriesLabels(context));
    }

    private static void save(Context context, Set<String> hidden, Set<String> labels) {
        for (java.util.Iterator<String> i = labels.iterator(); i.hasNext();) {
            String value = i.next();
            if (!FeaturedCardRules.validSeriesLabel(value)
                    || !hidden.contains(value.substring(0, 64))) i.remove();
        }
        if (!DeviceSettings.prefs(context).edit().putStringSet(SETTING, hidden)
                .putStringSet(SERIES_LABELS, labels).commit())
            throw new IllegalStateException("The hidden card change could not be saved.");
    }

    private static String value(Cursor cursor, String name) {
        int index = cursor.getColumnIndex(name);
        return index < 0 || cursor.isNull(index) ? "" : cursor.getString(index);
    }

    static final class Card {
        final String key;
        final String source;
        final String title;
        final long channel;
        final String lookup;

        Card(String key, String source, String title) {
            this(key, source, title, -1);
        }

        Card(String key, String source, String title, long channel) {
            this(key, source, title, channel, null);
        }

        Card(String key, String source, String title, long channel, String lookup) {
            this.lookup = lookup;
            this.channel = channel;
            this.key = key;
            this.source = source;
            this.title = title;
        }
    }
}
