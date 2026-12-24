package com.jeremykenedy.firetv.ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class PlexFeedData {
    interface Reader {
        JSONObject read(String path, int count) throws Exception;
    }

    static final class Feed {
        final String source;
        final String title;
        final List<PlexLibrary.Item> items;
        String credentialSource;

        Feed(String key, List<PlexLibrary.Item> items) {
            this(source(key), label(source(key)), items);
        }

        Feed(String source, String title, List<PlexLibrary.Item> items) {
            this.source = source;
            this.title = title;
            this.items = items;
        }
    }

    private PlexFeedData() {}

    static String source(String key) {
        return "fire-tv-ui-plex-" + key;
    }

    static String label(String source) {
        for (int i = 0; i < PlexFeedSettings.KEYS.length; i++) {
            if (source(PlexFeedSettings.KEYS[i]).equals(source))
                return "Plex " + PlexFeedSettings.LABELS[i];
        }
        if (source != null && source.matches("fire-tv-ui-plex-profile-[0-9a-f]{64}"))
            return "Plex Home Continue Watching";
        return null;
    }

    static List<Feed> read(Reader reader, PlexFeedSettings options) throws Exception {
        return read(reader, options, options.limit());
    }

    static List<Feed> read(Reader reader, PlexFeedSettings options, int limit) throws Exception {
        if (limit < 1 || limit > 12) throw new IllegalArgumentException("Invalid Plex card limit.");
        List<Feed> feeds = new ArrayList<>();
        for (String key : PlexFeedSettings.KEYS) {
            if (!options.enabled.contains(key)) continue;
            String path;
            String type = null;
            int page = limit;
            if ("continue".equals(key)) {
                if (options.progress != PlexFeedSettings.Progress.SERVER) page = 12;
                path = "/hubs/continueWatching?count=" + page;
            } else if ("recent".equals(key)) path = "/library/recentlyAdded";
            else if ("movies".equals(key)) {
                path = "/library/all?type=1&sort=addedAt:desc";
                type = "movie";
            } else if ("episodes".equals(key)) {
                path = "/library/all?type=4&sort=addedAt:desc";
                type = "episode";
            } else {
                path =
                        "playing".equals(key)
                                ? "/status/sessions"
                                : "/status/sessions/history/all?sort=viewedAt:desc";
                page = 100;
            }
            JSONObject response = reader.read(path, page);
            if ("playing".equals(key) || "history".equals(key))
                response = activity(response, options, "history".equals(key));
            List<PlexLibrary.Item> items = "continue".equals(key)
                    ? watching(PlexLibrary.items(response, null, page), options.progress, limit)
                    : PlexLibrary.items(response, type, limit);
            feeds.add(new Feed(key, items));
        }
        return feeds;
    }

    private static List<PlexLibrary.Item> watching(
            List<PlexLibrary.Item> items, PlexFeedSettings.Progress progress, int limit) {
        if (progress == PlexFeedSettings.Progress.SERVER) return items;
        List<PlexLibrary.Item> result = new ArrayList<>();
        for (PlexLibrary.Item item : items) {
            if (inProgress(item)) result.add(item);
            if (result.size() == limit) return result;
        }
        if (progress == PlexFeedSettings.Progress.FIRST) {
            for (PlexLibrary.Item item : items) {
                if (!inProgress(item)) result.add(item);
                if (result.size() == limit) break;
            }
        }
        return result;
    }

    private static boolean inProgress(PlexLibrary.Item item) {
        return item.position > 0 && (item.duration == 0 || item.position < item.duration);
    }

    static JSONObject activity(JSONObject response, PlexFeedSettings options, boolean history) throws Exception {
        return activity(response, options, history, System.currentTimeMillis() / 1000);
    }

    static JSONObject activity(JSONObject response, PlexFeedSettings options, boolean history, long now)
            throws Exception {
        JSONObject container = response.optJSONObject("MediaContainer");
        JSONArray input = container == null ? null : container.optJSONArray("Metadata");
        Map<String, JSONObject> selected = new LinkedHashMap<>();
        Map<String, Map<String, String>> viewers = new LinkedHashMap<>();
        if (input != null)
            for (int i = 0; i < input.length(); i++) {
                JSONObject item = input.optJSONObject(i);
                if (item == null) continue;
                if (history && !options.historyRange.includes(item.optLong("viewedAt", 0), now)) continue;
                JSONObject user = item.optJSONObject("User");
                String id = viewerId(item, user);
                String media = item.optString("ratingKey", "");
                if (!options.acceptsUser(id, history) || !media.matches("[0-9]{1,18}")) continue;
                String name = viewerName(user, id);
                if (!selected.containsKey(media)) {
                    selected.put(media, new JSONObject(item.toString()));
                    viewers.put(media, new LinkedHashMap<String, String>());
                }
                viewers.get(media).put(id, name);
            }
        JSONArray result = new JSONArray();
        for (Map.Entry<String, JSONObject> entry : selected.entrySet()) {
            JSONObject item = entry.getValue();
            String names = String.join(", ", viewerLabels(viewers.get(entry.getKey())));
            item.put("title", names + " - " + item.optString("title", ""));
            result.put(item);
        }
        return new JSONObject().put("MediaContainer", new JSONObject().put("Metadata", result));
    }

    private static String viewerId(JSONObject item, JSONObject user) {
        if (user == null || user.isNull("id")) return item.optString("accountID", "");
        String id = user.optString("id", "");
        return id.isEmpty() ? item.optString("accountID", "") : id;
    }

    private static String viewerName(JSONObject user, String id) {
        String name = user == null || user.isNull("title") ? "" : user.optString("title").trim();
        return name.isEmpty() ? "User " + id : name;
    }

    static List<String> viewerLabels(Map<String, String> users) {
        List<String> labels = new ArrayList<>();
        for (Map.Entry<String, String> user : users.entrySet()) {
            String name = user.getValue();
            labels.add(java.util.Collections.frequency(users.values(), name) > 1
                    ? name + " (" + user.getKey() + ")" : name);
        }
        return labels;
    }

    static Map<String, String> accounts(JSONObject response) {
        Map<String, String> result = new LinkedHashMap<>();
        JSONObject container = response.optJSONObject("MediaContainer");
        JSONArray accounts = container == null ? null : container.optJSONArray("Account");
        for (int i = 0; accounts != null && i < Math.min(256, accounts.length()); i++) {
            JSONObject account = accounts.optJSONObject(i);
            if (account == null) continue;
            String id = account.optString("id", "");
            String name = account.optString("name", "").trim();
            if (id.matches("[0-9]{1,18}") && !name.isEmpty() && name.length() <= 128)
                result.put(id, name);
        }
        return result;
    }

    static JSONObject namedActivity(JSONObject response, Map<String, String> accounts)
            throws Exception {
        JSONObject named = new JSONObject(response.toString());
        JSONObject container = named.optJSONObject("MediaContainer");
        JSONArray rows = container == null ? null : container.optJSONArray("Metadata");
        for (int i = 0; rows != null && i < rows.length(); i++) {
            JSONObject item = rows.optJSONObject(i);
            if (item == null) continue;
            JSONObject user = item.optJSONObject("User");
            if (user != null && !user.isNull("title") && !user.optString("title").trim().isEmpty())
                continue;
            String id = viewerId(item, user);
            String name = accounts.get(id);
            if (name == null) continue;
            if (user == null) item.put("User", new JSONObject().put("id", id).put("title", name));
            else user.put("title", name);
        }
        return named;
    }

    static Map<String, String> users(JSONObject response) {
        Map<String, String> users = new LinkedHashMap<>();
        JSONObject container = response.optJSONObject("MediaContainer");
        JSONArray items = container == null ? null : container.optJSONArray("Metadata");
        if (items != null)
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                if (item == null) continue;
                JSONObject user = item.optJSONObject("User");
                String id = viewerId(item, user);
                if (!id.matches("[0-9]{1,18}")) continue;
                users.put(id, viewerName(user, id));
            }
        return users;
    }
}
