package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

enum ReleaseChart {
    MOVIES("Top movies", "topmovies/limit=50", "Movie"),
    GAMES("Top free iOS games", "topfreeapplications/limit=50/genre=6014", "Application");

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, uuuu");
    final String label, url;
    private final String type;

    ReleaseChart(String label, String path, String type) {
        this.label = label;
        this.url = "https://itunes.apple.com/us/rss/" + path + "/json";
        this.type = type;
    }

    static ReleaseChart from(String name) {
        for (ReleaseChart chart : values()) if (chart.name().equals(name)) return chart;
        return null;
    }

    static final class Item implements Comparable<Item> {
        final String id, title, category;
        final LocalDate date;

        Item(String id, String title, String category, LocalDate date) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.date = date;
        }

        @Override public int compareTo(Item other) {
            return other.date.compareTo(date);
        }
    }

    String link(Item item) {
        String base = this == MOVIES ? "https://itunes.apple.com/us/movie/id" : "https://apps.apple.com/us/app/id";
        return base + item.id;
    }

    List<Item> parse(String data) throws Exception {
        JSONArray rows = new JSONObject(data).getJSONObject("feed").getJSONArray("entry");
        List<Item> items = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < rows.length() && i < 50; i++) {
            try {
                JSONObject row = rows.getJSONObject(i);
                if (!type.equals(row.getJSONObject("im:contentType").getJSONObject("attributes").getString("term"))) continue;
                JSONObject category = row.getJSONObject("category").getJSONObject("attributes");
                if (this == GAMES && !"6014".equals(category.getString("im:id"))) continue;
                String id = row.getJSONObject("id").getJSONObject("attributes").getString("im:id");
                String title = row.getJSONObject("im:name").getString("label").trim();
                String value = row.getJSONObject("im:releaseDate").getString("label");
                if (!id.matches("[0-9]{1,16}") || title.isEmpty() || title.length() > 180 || value.length() < 10) continue;
                LocalDate date = LocalDate.parse(value.substring(0, 10));
                if (seen.add(id)) items.add(new Item(id, title, category.getString("label"), date));
            } catch (org.json.JSONException | java.time.format.DateTimeParseException invalid) {
                // One incomplete chart entry should not hide the others.
            }
        }
        if (items.isEmpty()) throw new IllegalArgumentException("No dated releases");
        Collections.sort(items);
        return items;
    }
}
