package com.jeremykenedy.firetv.ui;

import android.content.ContentProviderOperation;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.tv.TvContract;
import android.net.Uri;

import java.util.ArrayList;
import java.util.List;

final class PlexCards {
    private static final String RECENT = "fire-tv-ui-plex-recent";

    private PlexCards() {}

    static int publish(
            Context context,
            PlexApi api,
            PlexConnection connection,
            List<PlexFeedData.Feed> feeds,
            long request)
            throws Exception {
        java.util.Map<String, List<ContentValues>> rows = new java.util.LinkedHashMap<>();
        int total = 0;
        for (PlexFeedData.Feed feed : feeds) {
            PlexConnection credential =
                    feed.credentialSource == null
                            ? connection
                            : connection.forSource(feed.credentialSource);
            if (credential == null)
                throw new java.io.IOException("This Plex profile is no longer connected.");
            List<ContentValues> items = values(context, api, credential, feed.items, request);
            rows.put(feed.source, items);
            total += items.size();
        }
        if (!PlexSession.current(request)) return -1;
        final int count = total;
        boolean committed =
                PlexSession.commit(
                        request,
                        new PlexSession.Change() {
                            @Override
                            public void apply() throws Exception {
                                ArrayList<ContentProviderOperation> changes = new ArrayList<>();
                                for (String key : PlexFeedSettings.KEYS) {
                                    String source = PlexFeedData.source(key);
                                    List<ContentValues> selected = rows.get(source);
                                    replace(
                                            context,
                                            source,
                                            PlexFeedData.label(source),
                                            selected == null
                                                    ? java.util.Collections
                                                            .<ContentValues>emptyList()
                                                    : selected,
                                            changes,
                                            selected != null);
                                }
                                for (PlexFeedData.Feed feed : feeds) {
                                    if (feed.credentialSource != null)
                                        replace(
                                                context,
                                                feed.source,
                                                feed.title,
                                                rows.get(feed.source),
                                                changes,
                                                true);
                                }
                                try (Cursor owned =
                                        context.getContentResolver()
                                                .query(
                                                        TvContract.Channels.CONTENT_URI,
                                                        new String[] {
                                                            "internal_provider_id", "package_name"
                                                        },
                                                        null,
                                                        null,
                                                        null)) {
                                    if (owned == null)
                                        throw new java.io.IOException(
                                                "Plex profile feeds could not be read.");
                                    while (owned.moveToNext()) {
                                        String source = owned.getString(0);
                                        if (context.getPackageName().equals(owned.getString(1))
                                                && source != null
                                                && source.matches(
                                                        "fire-tv-ui-plex-profile-[0-9a-f]{64}")
                                                && !rows.containsKey(source))
                                            replace(
                                                    context,
                                                    source,
                                                    "Plex Home Continue Watching",
                                                    java.util.Collections
                                                            .<ContentValues>emptyList(),
                                                    changes,
                                                    false);
                                    }
                                }
                                replace(
                                        context,
                                        RECENT,
                                        "Plex Recently Added",
                                        java.util.Collections.<ContentValues>emptyList(),
                                        changes,
                                        false);
                                if (!changes.isEmpty())
                                    context.getContentResolver()
                                            .applyBatch(TvContract.AUTHORITY, changes);
                                connection.save(context);
                                java.util.Set<String> referenced = new java.util.HashSet<>();
                                for (List<ContentValues> feed : rows.values())
                                    for (ContentValues row : feed)
                                        referenced.add(row.getAsString("poster_art_uri"));
                                PlexArtwork.prune(context, referenced);
                            }
                        });
        return committed ? count : -1;
    }

    static void prepareShow(Context context, PlexApi api, PlexConnection connection,
            PlexLibrary.Item selected, long request) throws Exception {
        String source = connection.sourceKey();
        java.util.Map<String, PlexLibrary.Item> checked = new java.util.HashMap<>();
        checked.put(selected.id, selected);
        ArrayList<ContentProviderOperation> changes = new ArrayList<>();
        List<SeriesRow> selectedRows = new ArrayList<>();
        try (Cursor rows = context.getContentResolver().query(
                TvContract.PreviewPrograms.CONTENT_URI,
                new String[] {"_id", "package_name", "internal_provider_id", "intent_uri", "internal_provider_data"},
                null, null, null)) {
            if (rows == null) throw new java.io.IOException("Plex cards could not be read.");
            while (rows.moveToNext()) {
                if (!context.getPackageName().equals(rows.getString(1))) continue;
                Intent launch = Intent.parseUri(rows.getString(3), Intent.URI_INTENT_SCHEME);
                Uri uri = launch.getData();
                if (launch.getComponent() == null
                        || !(context.getPackageName() + ".PlexItemActivity").equals(launch.getComponent().getClassName())
                        || uri == null || !"firetvui".equals(uri.getScheme())
                        || !"plex".equals(uri.getAuthority()) || uri.getQuery() != null
                        || uri.getFragment() != null || !PlexValues.itemPath(uri.getEncodedPath())
                        || !source.equals(uri.getPathSegments().get(1))) continue;
                String id = uri.getPathSegments().get(2);
                if (!id.equals(rows.getString(2))
                        && !PlexValues.providerItemId(source, id).equals(rows.getString(2))) continue;
                if (!PlexSession.current(request)) throw new java.io.IOException("Plex connection changed.");
                PlexLibrary.Item item = checked.get(id);
                if (item == null) {
                    if (checked.size() >= 100) throw new java.io.IOException("Refresh your Plex library cards first.");
                    List<PlexLibrary.Item> items = PlexLibrary.items(api.server(connection, "/library/metadata/" + id));
                    if (items.isEmpty() || !id.equals(items.get(0).id))
                        throw new java.io.IOException("A published Plex item could not be verified.");
                    item = items.get(0);
                    checked.put(id, item);
                }
                if ("episode".equals(item.type) && item.seriesId.isEmpty())
                    throw new java.io.IOException("Plex did not identify a published episode's show.");
                if (!selected.seriesId.equals(item.seriesId)) continue;
                byte[] existing = rows.isNull(4) ? null : rows.getBlob(4);
                if (existing != null && existing.length > 8192)
                    throw new java.io.IOException("Refresh your Plex library cards first.");
                org.json.JSONObject metadata = existing == null ? new org.json.JSONObject()
                        : new org.json.JSONObject(new String(existing, java.nio.charset.StandardCharsets.UTF_8));
                metadata.put("fire_tv_ui_plex_series", seriesData(source, item));
                Uri target = ContentUris.withAppendedId(TvContract.PreviewPrograms.CONTENT_URI, rows.getLong(0));
                selectedRows.add(new SeriesRow(target, rows.getString(2), rows.getString(3), existing));
                changes.add(ContentProviderOperation.newUpdate(target)
                        .withExpectedCount(1)
                        .withValue("internal_provider_data", metadata.toString()
                                .getBytes(java.nio.charset.StandardCharsets.UTF_8)).build());
            }
        }
        if (!PlexSession.commit(request, new PlexSession.Change() {
            @Override public void apply() throws Exception {
                // Plex refreshes share this lock. Recheck rows after the network reads before annotating them.
                for (SeriesRow expected : selectedRows) {
                    try (Cursor current = context.getContentResolver().query(expected.uri,
                            new String[] {"package_name", "internal_provider_id", "intent_uri", "internal_provider_data"},
                            null, null, null)) {
                        if (current == null || !current.moveToFirst()
                                || !context.getPackageName().equals(current.getString(0))
                                || !expected.provider.equals(current.getString(1))
                                || !expected.intent.equals(current.getString(2))
                                || !java.util.Arrays.equals(expected.metadata, current.isNull(3) ? null : current.getBlob(3)))
                            throw new java.io.IOException("Plex cards changed. Try hiding this show again.");
                    }
                }
                if (!changes.isEmpty()) context.getContentResolver().applyBatch(TvContract.AUTHORITY, changes);
            }
        })) throw new java.io.IOException("Plex connection changed.");
    }

    private static final class SeriesRow {
        final Uri uri;
        final String provider;
        final String intent;
        final byte[] metadata;

        SeriesRow(Uri uri, String provider, String intent, byte[] metadata) {
            this.uri = uri;
            this.provider = provider;
            this.intent = intent;
            this.metadata = metadata;
        }
    }

    private static org.json.JSONObject seriesData(String source, PlexLibrary.Item item)
            throws org.json.JSONException {
        return new org.json.JSONObject().put("source", source)
                .put("ratingKey", item.seriesId).put("title", item.seriesTitle);
    }

    private static List<ContentValues> values(
            Context context,
            PlexApi api,
            PlexConnection connection,
            List<PlexLibrary.Item> items,
            long request)
            throws Exception {
        List<ContentValues> values = new ArrayList<>();
        for (PlexLibrary.Item item : items) {
            if (!PlexSession.current(request)) break;
            Uri art = PlexArtwork.cache(context, api, connection, item, request);
            if (!PlexSession.current(request)) break;
            ContentValues row = new ContentValues();
            row.put(
                    "internal_provider_id",
                    PlexValues.providerItemId(connection.sourceKey(), item.id));
            if (!item.seriesId.isEmpty()) {
                row.put("internal_provider_data", new org.json.JSONObject()
                        .put("fire_tv_ui_plex_series", seriesData(connection.sourceKey(), item)).toString()
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            row.put("title", item.title);
            row.put("short_description", item.summary);
            row.put(
                    "type",
                    "movie".equals(item.type)
                            ? TvContract.PreviewPrograms.TYPE_MOVIE
                            : TvContract.PreviewPrograms.TYPE_TV_EPISODE);
            row.put(
                    "poster_art_aspect_ratio",
                    item.landscape
                            ? TvContract.PreviewPrograms.ASPECT_RATIO_16_9
                            : TvContract.PreviewPrograms.ASPECT_RATIO_2_3);
            if (art != null) row.put("poster_art_uri", art.toString());
            Intent launch =
                    new Intent(
                            Intent.ACTION_VIEW,
                            new Uri.Builder()
                                    .scheme("firetvui")
                                    .authority("plex")
                                    .appendPath("item")
                                    .appendPath(connection.sourceKey())
                                    .appendPath(item.id)
                                    .build());
            launch.setClassName(context, context.getPackageName() + ".PlexItemActivity");
            row.put("intent_uri", launch.toUri(Intent.URI_INTENT_SCHEME));
            row.put("weight", items.size() - values.size());
            values.add(row);
        }
        return values;
    }

    private static long channel(Context context, String source, String label, boolean create)
            throws Exception {
        try (Cursor cursor =
                context.getContentResolver()
                        .query(
                                TvContract.Channels.CONTENT_URI,
                                new String[] {"_id", "package_name", "internal_provider_id"},
                                null,
                                null,
                                null)) {
            if (cursor == null)
                throw new java.io.IOException("Plex card channels could not be read.");
            while (cursor.moveToNext()) {
                if (context.getPackageName().equals(cursor.getString(1))
                        && source.equals(cursor.getString(2))) return cursor.getLong(0);
            }
        }
        if (!create) return -1;
        ContentValues values = new ContentValues();
        values.put("type", TvContract.Channels.TYPE_PREVIEW);
        values.put("display_name", label);
        values.put("internal_provider_id", source);
        Intent intent =
                context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent != null)
            values.put("app_link_intent_uri", intent.toUri(Intent.URI_INTENT_SCHEME));
        Uri inserted = context.getContentResolver().insert(TvContract.Channels.CONTENT_URI, values);
        if (inserted == null)
            throw new java.io.IOException("Plex card channels could not be created.");
        return ContentUris.parseId(inserted);
    }

    private static void replace(
            Context context,
            String source,
            String label,
            List<ContentValues> values,
            ArrayList<ContentProviderOperation> changes,
            boolean create)
            throws Exception {
        long channel = channel(context, source, label, create);
        if (channel < 0) return;
        Uri programs =
                TvContract.PreviewPrograms.CONTENT_URI
                        .buildUpon()
                        .appendQueryParameter("channel", Long.toString(channel))
                        .build();
        try (Cursor cursor =
                context.getContentResolver()
                        .query(programs, new String[] {"_id", "package_name"}, null, null, null)) {
            if (cursor == null)
                throw new java.io.IOException("Existing Plex cards could not be read.");
            while (cursor.moveToNext()) {
                if (context.getPackageName().equals(cursor.getString(1))) {
                    changes.add(
                            ContentProviderOperation.newDelete(
                                            ContentUris.withAppendedId(
                                                    TvContract.PreviewPrograms.CONTENT_URI,
                                                    cursor.getLong(0)))
                                    .build());
                }
            }
        }
        for (ContentValues row : values) {
            row.put("channel_id", channel);
            changes.add(
                    ContentProviderOperation.newInsert(TvContract.PreviewPrograms.CONTENT_URI)
                            .withValues(row)
                            .build());
        }
    }

    static void remove(Context context) throws Exception {
        List<Long> channels = new ArrayList<>();
        try (Cursor cursor =
                context.getContentResolver()
                        .query(
                                TvContract.Channels.CONTENT_URI,
                                new String[] {"_id", "package_name", "internal_provider_id"},
                                null,
                                null,
                                null)) {
            if (cursor == null) throw new java.io.IOException("Plex channels could not be read.");
            while (cursor.moveToNext()) {
                if (context.getPackageName().equals(cursor.getString(1))
                        && PlexFeedData.label(cursor.getString(2)) != null)
                    channels.add(cursor.getLong(0));
            }
        }
        for (long channel : channels)
            context.getContentResolver()
                    .delete(
                            ContentUris.withAppendedId(TvContract.Channels.CONTENT_URI, channel),
                            null,
                            null);
        java.io.File[] images = PlexArtwork.directory(context).listFiles();
        if (images != null) for (java.io.File image : images) image.delete();
    }
}
