package com.jeremykenedy.firetv.ui;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import com.jeremykenedy.firetv.ui.WatchFilters.Order;
import com.jeremykenedy.firetv.ui.WatchFilters.Score;

public final class WatchFiltersTest {
    public static void main(String[] args) {
        WatchFilters filters = new WatchFilters();
        Set<String> libraries = new HashSet<>(Arrays.asList("films", "favorites"));
        if (filters.inLibrary(libraries) || !filters.inLibrary(java.util.Collections.emptySet()))
            throw new AssertionError("Default list remains Watch Next");
        filters.library = "films";
        if (!filters.inLibrary(libraries) || filters.inLibrary(java.util.Collections.emptySet()))
            throw new AssertionError("Library selection includes titles shared by multiple feeds");
        filters.library = "missing";
        if (filters.inLibrary(libraries)) throw new AssertionError("Missing library must not widen results");
        filters.search("  LaKe   north ");
        if (!filters.inLibrary(libraries) || !filters.inLibrary(java.util.Collections.emptySet())
                || !filters.matchesTitle("North of the Lake") || filters.matchesTitle("South Lake")
                || filters.matchesTitle("North Fork"))
            throw new AssertionError("Search all visible feeds for every word, in any order");
        filters.search("  ");
        if (filters.searching() || filters.inLibrary(libraries) || !filters.matchesTitle("Other"))
            throw new AssertionError("Clearing search restores the selected library");
        filters.library = WatchFilters.ALL_LIBRARIES;
        if (filters.searching() || !filters.inLibrary(libraries) || !filters.inLibrary(java.util.Collections.emptySet()))
            throw new AssertionError("All shared titles includes Watch Next and app libraries without a query");
        filters.search("lake");
        if (filters.matchesTitle("Forest")) throw new AssertionError("Search still narrows all libraries");
        filters.search("");
        if (!filters.matchesTitle("Forest") || !filters.inLibrary(libraries)
                || !filters.inLibrary(java.util.Collections.emptySet()))
            throw new AssertionError("Clearing the search must keep all libraries selected");
        filters.library = "";
        Set<String> genres = new HashSet<>(Arrays.asList("Drama", "Comedy"));
        if (!filters.matches("tv", false, 0, genres, null)) throw new AssertionError("Unrated");
        if (!filters.matchedFilters("Player", genres, null).equals("No filters are active."))
            throw new AssertionError("Unfiltered picks must not claim a match");
        filters.ratedOnly = true;
        if (filters.matches("tv", false, 0, genres, null)
                || !filters.matches("tv", false, 0, genres, Score.parse(1, "0,10"))
                || !filters.matches("tv", false, 0, genres, Score.parse(2, "0"))
                || !filters.matches("tv", false, 0, genres, Score.parse(0, "0.0")))
            throw new AssertionError("A score of zero is a rating");
        filters.ratedOnly = false;
        filters.type = 1;
        filters.source = "tv";
        filters.minutes = 90;
        filters.rating = 80;
        filters.include.add("Drama");
        filters.include.add("Family");
        long limit = 90 * 60000L;
        Score star = Score.parse(0, "4.0");
        if (!filters.matches("tv", true, limit, genres, star)
                || !filters.matches("tv", true, limit, genres, Score.parse(2, "80"))
                || filters.matches("other", true, limit, genres, star)
                || filters.matches("tv", false, limit, genres, star)
                || filters.matches("tv", true, 0, genres, star)
                || filters.matches("tv", true, limit + 1, genres, star)
                || filters.matches("tv", true, limit, genres, null)
                || filters.matches("tv", true, limit, genres, Score.parse(2, "79.9")))
            throw new AssertionError("Source, movie, time or score");
        Score close = Score.parse(1, "799,201");
        if (!close.label.startsWith("79.9%") || !close.details.equals("799 up, 201 down")
                || filters.matches("tv", true, limit, genres, close)
                || filters.matches("tv", true, limit, genres, Score.parse(0, "3.99999999999999999999")))
            throw new AssertionError("Do not round up to the rating threshold");
        filters.votes = 100;
        Score vote = Score.parse(1, "80,20");
        if (!filters.matches("tv", true, limit, genres, vote)
                || filters.matches("tv", true, limit, genres, star)
                || filters.matches("tv", true, limit, genres, Score.parse(1, "9,1")))
            throw new AssertionError("Vote count");
        String why = filters.matchedFilters("Player", genres, "Comedy");
        if (!why.contains("Player") || !why.contains("Movies") || !why.contains("90 min")
                || !why.contains("80%") || !why.contains("100 votes") || !why.contains("Drama")
                || why.contains("Family") || !why.contains("Comedy collection"))
            throw new AssertionError("Explain only the genres and limits that matched");
        filters.allGenres = true;
        if (filters.matches("tv", true, limit, genres, vote)) throw new AssertionError("Missing Family");
        genres.add("Family");
        if (!filters.matches("tv", true, limit, genres, vote)
                || filters.matches("tv", true, limit + 1, genres, vote)
                || filters.matches("tv", true, limit, genres, star))
            throw new AssertionError("All genres with runtime and vote limits");
        filters.exclude.add("Comedy");
        if (filters.matches("tv", true, limit, genres, vote)) throw new AssertionError("Excluded");
        filters.allGenres = false;
        genres.remove("Family");
        if (filters.matches("tv", true, limit, genres, vote)) throw new AssertionError("Excluded in any mode");
        filters.exclude.clear();
        genres.remove("Drama");
        if (filters.matches("tv", true, limit, genres, vote)) throw new AssertionError("Not included");
        if (Score.parse(0, "5.1") != null || Score.parse(2, "NaN") != null
                || Score.parse(1, "0,0") != null || Score.parse(1, "99999999999999,1") != null
                || Score.parse(2, "101") != null || Score.parse(-1, "99") != null)
            throw new AssertionError("Bad source rating");
        Score zero = Score.parse(2, "0");
        Score popular = Score.parse(1, "70,130");
        if (Order.RATING.compare(star, vote) != 0 || Order.RATING.compare(star, popular) >= 0
                || Order.RATING.compare(zero, null) >= 0 || Order.RATING.compare(null, null) != 0)
            throw new AssertionError("Compare equivalent scales and place zero before missing ratings");
        if (Order.VOTES.compare(popular, vote) >= 0 || Order.VOTES.compare(vote, star) >= 0
                || Order.VOTES.compare(null, star) != 0)
            throw new AssertionError("Vote totals are separate from scores and absent counts tie");
        WatchFilters.Likes likes = new WatchFilters.Likes();
        genres.add("Drama");
        likes.add(genres);
        likes.add(java.util.Collections.singleton("Drama"));
        Set<String> mixed = new HashSet<>(Arrays.asList("Drama", "Travel"));
        if (likes.rank(genres) != 3 || likes.rank(mixed) != 2 || likes.rank(java.util.Collections.singleton("Travel")) != 0
                || !likes.shared(mixed).equals(java.util.Collections.singleton("Drama")) || mixed.size() != 2)
            throw new AssertionError("Rank by shared genres and explain only the matching genres");
        System.out.println("What to Watch genre, source, runtime, review score and vote checks passed.");
    }
}
