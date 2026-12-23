package com.jeremykenedy.firetv.ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class PlexLibrary {
    private PlexLibrary() {}

    static List<Item> items(JSONObject response) {
        return items(response, null, 12);
    }

    static List<Item> items(JSONObject response, String acceptedType, int limit) {
        if (limit < 1 || limit > 12) throw new IllegalArgumentException("Invalid Plex card limit.");
        Map<String, Item> result = new LinkedHashMap<>();
        JSONObject container = response.optJSONObject("MediaContainer");
        JSONArray hubs = container == null ? null : container.optJSONArray("Hub");
        if (container == null || (container.has("Hub") && hubs == null))
            throw new IllegalArgumentException("Invalid Plex library response.");
        collect(metadata(container, hubs != null && hubs.length() > 0), result, acceptedType, limit);
        if (hubs != null) {
            for (int i = 0; i < hubs.length() && result.size() < limit; i++) {
                collect(metadata(hubs.optJSONObject(i), false), result, acceptedType, limit);
            }
        }
        return new ArrayList<>(result.values());
    }

    private static JSONArray metadata(JSONObject container, boolean hasHubs) {
        if (container == null) throw new IllegalArgumentException("Invalid Plex hub.");
        JSONArray rows = container.optJSONArray("Metadata");
        if (rows == null && container.has("Metadata"))
            throw new IllegalArgumentException("Invalid Plex metadata.");
        boolean explicitList = rows != null || container.has("Hub");
        if (!hasHubs && (rows == null || rows.length() == 0)
                && container.optInt("size", explicitList ? 0 : -1) != 0)
            throw new IllegalArgumentException("Missing Plex library entries.");
        return rows;
    }

    private static void collect(
            JSONArray values, Map<String, Item> result, String acceptedType, int limit) {
        if (values == null) return;
        for (int i = 0; i < values.length() && result.size() < limit; i++) {
            JSONObject value = values.optJSONObject(i);
            if (value == null) continue;
            String id = value.optString("ratingKey", "");
            String type = value.optString("type", "");
            if (acceptedType != null && !acceptedType.equals(type)) continue;
            String title = value.optString("title", "").trim();
            if (!id.matches("[0-9]{1,18}")
                    || title.isEmpty()
                    || !("movie".equals(type) || "episode".equals(type) || "show".equals(type)))
                continue;
            if (result.containsKey(id)) continue;
            String series = value.optString("grandparentTitle", "").trim();
            String seriesId = "show".equals(type) ? id
                    : "episode".equals(type) ? value.optString("grandparentRatingKey", "") : "";
            if (!seriesId.matches("[0-9]{1,18}")) seriesId = "";
            String seriesTitle = "show".equals(type) ? title : series;
            if (!series.isEmpty()) title = series + ": " + title;
            String art = value.optString("art", "");
            boolean landscape = PlexValues.libraryPath(art);
            if (!landscape) art = value.optString("thumb", "");
            if (!PlexValues.libraryPath(art)) art = null;
            result.put(
                    id,
                    new Item(
                            id,
                            title,
                            value.optString("summary", ""),
                            type,
                            art,
                            landscape,
                            Math.max(0, value.optLong("viewOffset", 0)),
                            Math.max(0, value.optLong("duration", 0)),
                            value.optString("key", ""),
                            playable(value.optJSONArray("Media")),
                            seriesId,
                            seriesTitle));
        }
    }

    private static boolean playable(JSONArray media) {
        if (media == null) return false;
        for (int i = 0; i < media.length(); i++) {
            JSONObject version = media.optJSONObject(i);
            JSONArray parts = version == null ? null : version.optJSONArray("Part");
            if (parts == null) continue;
            for (int j = 0; j < parts.length(); j++) {
                JSONObject part = parts.optJSONObject(j);
                String key = part == null ? "" : part.optString("key", "");
                if (key.startsWith("/library/parts/") && PlexValues.libraryPath(key)) return true;
            }
        }
        return false;
    }

    static final class Item {
        final String id;
        final String title;
        final String summary;
        final String type;
        final String art;
        final boolean landscape;
        final long position;
        final long duration;
        final String key;
        final boolean playable;
        final String seriesId;
        final String seriesTitle;

        Item(
                String id,
                String title,
                String summary,
                String type,
                String art,
                boolean landscape,
                long position,
                long duration,
                String key,
                boolean playable) {
            this(id, title, summary, type, art, landscape, position, duration, key, playable, "", "");
        }

        Item(
                String id,
                String title,
                String summary,
                String type,
                String art,
                boolean landscape,
                long position,
                long duration,
                String key,
                boolean playable,
                String seriesId,
                String seriesTitle) {
            this.seriesId = seriesId;
            this.seriesTitle = seriesTitle;
            this.id = id;
            this.title = title;
            this.summary = summary;
            this.type = type;
            this.art = art;
            this.landscape = landscape;
            this.position = position;
            this.duration = duration;
            this.key = key;
            this.playable = playable;
        }
    }
}
