package com.jeremykenedy.firetv.ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

final class PlexReviews {
    final Map<String, String> scores = new LinkedHashMap<>();
    final Map<URI, String> links = new LinkedHashMap<>();

    static PlexReviews parse(JSONObject response, String id) {
        PlexReviews result = new PlexReviews();
        JSONObject container = response.optJSONObject("MediaContainer");
        JSONArray rows = container == null ? null : container.optJSONArray("Metadata");
        if (rows == null) return result;
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null || !id.equals(row.optString("ratingKey"))) continue;
            result.readScores(row.optJSONArray("Rating"));
            String image = row.optString("ratingImage");
            result.addScore(image, image.startsWith("rottentomatoes://") ? "critic" : "",
                    row.optDouble("rating"));
            result.addScore(row.optString("audienceRatingImage"), "audience",
                    row.optDouble("audienceRating"));
            result.readLinks(row.optJSONArray("Review"));
            break;
        }
        return result;
    }

    private void readScores(JSONArray ratings) {
        if (ratings == null) return;
        for (int i = 0; i < ratings.length(); i++) {
            JSONObject rating = ratings.optJSONObject(i);
            if (rating != null) addScore(rating.optString("image"), rating.optString("type"),
                    rating.optDouble("value"));
        }
    }

    private void addScore(String image, String type, double score) {
        if (Double.isNaN(score) || score < 0 || score > 10) return;
        String source;
        if (image.startsWith("rottentomatoes://")) source = "Rotten Tomatoes";
        else if (image.startsWith("imdb://")) source = "IMDb";
        else if (image.startsWith("themoviedb://")) source = "TMDB";
        else return;
        if ("critic".equals(type)) source += " critics";
        else if ("audience".equals(type)) source += " audience";
        else if (!type.isEmpty() || scores.containsKey(source + " critics")
                || scores.containsKey(source + " audience")) return;
        scores.putIfAbsent(source, score + "/10");
    }

    private static String label(JSONObject review, String field) {
        if (!(review.opt(field) instanceof String)) return "";
        String value = review.optString(field).trim();
        return value.length() > 50 || value.matches("(?s).*\\p{C}.*") ? "" : value;
    }

    private void readLinks(JSONArray reviews) {
        if (reviews == null) return;
        for (int i = 0; i < reviews.length() && links.size() < 6; i++) {
            JSONObject review = reviews.optJSONObject(i);
            if (review == null || !(review.opt("link") instanceof String)) continue;
            try {
                URI link = URI.create(review.optString("link"));
                String host = link.getHost();
                if (!"https".equals(link.getScheme()) || host == null
                        || !host.matches("[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
                        || !host.equals(link.getRawAuthority())
                        || link.getRawQuery() != null || link.getRawFragment() != null) continue;
                String source = label(review, "source");
                String author = label(review, "tag");
                if (!author.isEmpty()) source = source.isEmpty() ? author : author + ", " + source;
                links.putIfAbsent(link, source.isEmpty() ? host : source + " (" + host + ")");
            } catch (IllegalArgumentException ignored) {
                // An invalid review link must not prevent opening the movie.
            }
        }
    }
}
