package com.jeremykenedy.firetv.ui;

import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class ReleaseChartTest {
    private static JSONObject entry(String id, String title, String date, String type) throws Exception {
        JSONObject attrs = new JSONObject().put("term", type).put("im:id", "6014").put("label", "Games");
        return new JSONObject()
                .put("im:name", new JSONObject().put("label", title))
                .put("id", new JSONObject().put("attributes", new JSONObject().put("im:id", id)))
                .put("im:contentType", new JSONObject().put("attributes", attrs))
                .put("category", new JSONObject().put("attributes", attrs))
                .put("im:releaseDate", new JSONObject().put("label", date));
    }

    public static void main(String[] args) throws Exception {
        JSONArray entries = new JSONArray()
                .put(entry("1", "Popular", "2024-12-31", "Movie"))
                .put(entry("2", "Recent", "2025-01-01T00:00:00+09:00", "Movie"))
                .put(entry("2", "Duplicate", "2025-01-01", "Movie"))
                .put(entry("3", "No date", "2025-02-31", "Movie"))
                .put(entry("4", "New game", "2026-05-01", "Application"))
                .put(entry("5/unsafe", "Invalid", "2026-05-02", "Movie"));
        String data = new JSONObject().put("feed", new JSONObject().put("entry", entries)).toString();
        List<ReleaseChart.Item> movies = ReleaseChart.MOVIES.parse(data);
        if (movies.size() != 2 || !"Recent".equals(movies.get(0).title)
                || !"2025-01-01".equals(movies.get(0).date.toString()))
            throw new AssertionError("Keep the source date and sort newest first");
        List<ReleaseChart.Item> games = ReleaseChart.GAMES.parse(data);
        if (games.size() != 1 || !"https://apps.apple.com/us/app/id4".equals(ReleaseChart.GAMES.link(games.get(0))))
            throw new AssertionError("Game links need the matching store and ID");
    }
}
