package com.jeremykenedy.firetv.ui;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class WatchFilters {
    final Set<String> include = new HashSet<>();
    final Set<String> exclude = new HashSet<>();
    String source = "";
    int type, minutes, rating, votes;

    boolean matches(String publisher, boolean movie, long duration, Set<String> genres, Score score) {
        if (!source.isEmpty() && !source.equals(publisher)) return false;
        if (type != 0 && type != (movie ? 1 : 2)) return false;
        if (minutes > 0 && (duration <= 0 || duration > minutes * 60000L)) return false;
        if (rating > 0 && (score == null || score.percent < rating)) return false;
        if (votes > 0 && (score == null || score.votes < votes)) return false;
        return Collections.disjoint(exclude, genres)
                && (include.isEmpty() || !Collections.disjoint(include, genres));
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

    static final class Score {
        final double percent;
        final long votes;
        final String label;

        private Score(double percent, long votes, String label) {
            this.percent = percent;
            this.votes = votes;
            this.label = label;
        }

        static Score parse(int style, String value) {
            if (value == null || value.length() > 32) return null;
            try {
                if (style == 1 && value.matches("[0-9]+,[0-9]+")) {
                    String[] parts = value.split(",");
                    long up = Integer.parseInt(parts[0]);
                    long total = up + Integer.parseInt(parts[1]);
                    if (total == 0) return null;
                    double percent = 100.0 * up / total;
                    return new Score(percent, total, Math.round(percent) + "% positive (" + total + " votes)");
                }
                if ((style == 0 || style == 2) && value.matches("[0-9]+(\\.[0-9]+)?")) {
                    double number = Double.parseDouble(value);
                    if (style == 0 && number <= 5) return new Score(number * 20, 0, value + "/5");
                    if (style == 2 && number <= 100) return new Score(number, 0, value + "%");
                }
            } catch (NumberFormatException invalid) { return null; }
            return null;
        }
    }
}
