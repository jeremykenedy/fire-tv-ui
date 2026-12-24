package com.jeremykenedy.firetv.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class WatchFilters {
    static final String ALL_LIBRARIES = "all";
    final Set<String> include = new HashSet<>();
    final Set<String> exclude = new HashSet<>();
    String source = "";
    String library = "";
    private String query = "";
    private String[] words = new String[0];

    void search(String text) {
        query = text.trim();
        words = query.isEmpty() ? new String[0] : query.toLowerCase(java.util.Locale.ROOT).split("\\s+");
    }

    String query() { return query; }

    boolean searching() { return !query.isEmpty(); }

    boolean matchesTitle(String title) {
        if (!searching()) return true;
        String lower = title.toLowerCase(java.util.Locale.ROOT);
        for (String word : words) if (!lower.contains(word)) return false;
        return true;
    }

    boolean acrossLibraries() {
        return searching() || ALL_LIBRARIES.equals(library);
    }

    boolean inLibrary(Set<String> libraries) {
        if (acrossLibraries()) return true;
        return library.isEmpty() ? libraries.isEmpty() : libraries.contains(library);
    }

    int type, minutes, rating, votes;
    boolean ratedOnly, allGenres;

    boolean matches(String publisher, boolean movie, long duration, Set<String> genres, Score score) {
        if (!source.isEmpty() && !source.equals(publisher)) return false;
        if (type != 0 && type != (movie ? 1 : 2)) return false;
        if (minutes > 0 && (duration <= 0 || duration > minutes * 60000L)) return false;
        if (score == null && (ratedOnly || rating > 0 || votes > 0)) return false;
        if (rating > 0 && score.percent.compareTo(BigDecimal.valueOf(rating)) < 0) return false;
        if (votes > 0 && score.votes < votes) return false;
        if (!Collections.disjoint(exclude, genres)) return false;
        if (include.isEmpty()) return true;
        return allGenres ? genres.containsAll(include) : !Collections.disjoint(include, genres);
    }

    String matchedFilters(String app, Set<String> genres, String collection) {
        java.util.List<String> rules = new java.util.ArrayList<>();
        if (searching()) rules.add("Title contains: " + query);
        if (!source.isEmpty()) rules.add(app);
        if (type != 0) rules.add(type == 1 ? "Movies" : "Shows");
        if (minutes > 0) rules.add("Up to " + minutes + " min");
        if (rating > 0) rules.add("Rating of at least " + rating + "%");
        if (votes > 0) rules.add("At least " + votes + " votes");
        if (ratedOnly && rating == 0 && votes == 0) rules.add("Has a rating");
        Set<String> shared = new java.util.TreeSet<>(include);
        shared.retainAll(genres);
        if (!shared.isEmpty()) rules.add("Included genres (" + String.join(", ", shared) + ")");
        if (!exclude.isEmpty()) rules.add("No listed genres match " + String.join(", ", new java.util.TreeSet<>(exclude)));
        if (collection != null) rules.add(collection + " collection");
        if (rules.isEmpty()) return "No filters are active.";
        return "Matched filters\n" + String.join("\n", rules);
    }

    static final class Likes {
        private final Map<String, Integer> weights = new HashMap<>();

        void add(Set<String> genres) {
            for (String genre : genres) {
                Integer count = weights.get(genre);
                weights.put(genre, count == null ? 1 : count + 1);
            }
        }

        int rank(Set<String> genres) {
            int rank = 0;
            for (String genre : genres) {
                Integer count = weights.get(genre);
                if (count != null) rank += count;
            }
            return rank;
        }

        Set<String> shared(Set<String> genres) {
            Set<String> shared = new java.util.TreeSet<>(genres);
            shared.retainAll(weights.keySet());
            return shared;
        }
    }

    enum Order {
        PICKS("Recommended"), RATING("Highest rated"), VOTES("Most votes");

        final String label;

        Order(String label) { this.label = label; }

        int compare(Score a, Score b) {
            if (this == VOTES) return Long.compare(b == null ? 0 : b.votes, a == null ? 0 : a.votes);
            if (this == PICKS || a == b) return 0;
            if (a == null) return 1;
            if (b == null) return -1;
            return b.percent.compareTo(a.percent);
        }

        String explanation(Score score) {
            if (this == VOTES) return score == null || score.votes == 0
                    ? "Vote count unavailable. Titles with vote counts appear first."
                    : "Sorted by " + score.votes + (score.votes == 1 ? " vote." : " votes.");
            return score == null ? "Rating unavailable. Rated titles appear first."
                    : "Sorted by rating: " + score.percent.toPlainString() + "%.";
        }
    }

    static final class Score {
        final BigDecimal percent;
        final long votes;
        final String label, details;

        private Score(BigDecimal percent, long votes, String label, String details) {
            this.percent = percent;
            this.votes = votes;
            this.label = label;
            this.details = details;
        }

        static Score parse(int style, String value) {
            if (value == null || value.length() > 32) return null;
            try {
                if (style == 1 && value.matches("[0-9]+,[0-9]+")) {
                    String[] parts = value.split(",");
                    long up = Integer.parseInt(parts[0]);
                    long total = up + Integer.parseInt(parts[1]);
                    if (total == 0) return null;
                    // Keep a fraction just below a whole-number filter below it on screen too.
                    BigDecimal percent = BigDecimal.valueOf(100 * up)
                            .divide(BigDecimal.valueOf(total), 1, RoundingMode.DOWN).stripTrailingZeros();
                    return new Score(percent, total, percent.toPlainString() + "% positive ("
                            + total + (total == 1 ? " vote)" : " votes)"), up + " up, " + (total - up) + " down");
                }
                if ((style == 0 || style == 2) && value.matches("[0-9]+(\\.[0-9]+)?")) {
                    BigDecimal number = new BigDecimal(value);
                    if (style == 0 && number.compareTo(BigDecimal.valueOf(5)) <= 0) {
                        BigDecimal percent = number.multiply(BigDecimal.valueOf(20)).stripTrailingZeros();
                        return new Score(percent, 0, value + "/5 stars",
                                percent.toPlainString() + "% for filters. Vote count unavailable.");
                    }
                    if (style == 2 && number.compareTo(BigDecimal.valueOf(100)) <= 0)
                        return new Score(number, 0, value + "%", "Vote count unavailable.");
                }
            } catch (NumberFormatException invalid) { return null; }
            return null;
        }
    }
}
