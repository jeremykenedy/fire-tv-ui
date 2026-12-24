package com.jeremykenedy.firetv.ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

final class PlexFeedSettings {
    static final String[] KEYS = {"continue", "movies", "episodes", "recent", "playing", "history"};
    static final String[] LABELS = {
        "Continue Watching",
        "New movies",
        "New TV episodes",
        "Recently Added",
        "Currently playing",
        "Recently watched"
    };
    private static final java.util.List<String> NEW_TITLES =
            java.util.Arrays.asList("recent", "movies", "episodes");

    enum Additions {
        COMBINED("Recently Added", "recent"),
        SEPARATE("Separate movies and episodes", "movies", "episodes"),
        MOVIES("Movies only", "movies"),
        EPISODES("TV episodes only", "episodes"),
        OFF("Off");

        final String label;
        final java.util.List<String> feeds;

        Additions(String label, String... feeds) {
            this.label = label;
            this.feeds = Collections.unmodifiableList(java.util.Arrays.asList(feeds));
        }
    }

    final Set<String> enabled;
    enum Audience {
        BOTH("Both feeds"), PLAYING("Currently playing"), HISTORY("Recently watched");

        final String label;
        Audience(String label) { this.label = label; }
    }

    final Set<String> users;
    final Set<String> historyUsers;
    final int cards;
    final Progress progress;
    final HistoryRange historyRange;

    enum HistoryRange {
        ALL("Any time", 0), DAY("Last 24 hours", 1), WEEK("Last 7 days", 7), MONTH("Last 30 days", 30);

        final String label;
        private final long seconds;

        HistoryRange(String label, int days) {
            this.label = label;
            seconds = days * 86400L;
        }

        boolean includes(long viewedAt, long now) {
            return this == ALL || (viewedAt > 0 && viewedAt >= now - seconds && viewedAt <= now);
        }
    }

    enum Progress {
        SERVER("Plex order"), FIRST("In progress first"), ONLY("In progress only");

        final String label;
        Progress(String label) { this.label = label; }
    }

    PlexFeedSettings(Set<String> enabled, Set<String> users, int cards) {
        this(enabled, users, users, cards, Progress.SERVER, HistoryRange.ALL);
    }

    private PlexFeedSettings(Set<String> enabled, Set<String> users, Set<String> historyUsers,
            int cards, Progress progress, HistoryRange historyRange) {
        if (!(cards == 4 || cards == 6 || cards == 8 || cards == 12))
            throw new IllegalArgumentException("Choose 4, 6, 8, or 12 cards per feed.");
        for (String key : enabled)
            if (!java.util.Arrays.asList(KEYS).contains(key))
                throw new IllegalArgumentException("Unknown Plex feed.");
        this.enabled = Collections.unmodifiableSet(new LinkedHashSet<>(enabled));
        this.users = validatedUsers(users);
        this.historyUsers = validatedUsers(historyUsers);
        this.cards = cards;
        this.progress = progress;
        this.historyRange = historyRange;
    }

    private static Set<String> validatedUsers(Set<String> users) {
        if (users.size() > 32) throw new IllegalArgumentException("Select up to 32 users.");
        for (String user : users)
            if (user == null || !user.matches("[0-9]{1,18}"))
                throw new IllegalArgumentException("Invalid Plex user identity.");
        return Collections.unmodifiableSet(new LinkedHashSet<>(users));
    }

    static PlexFeedSettings defaults() {
        return new PlexFeedSettings(
                new LinkedHashSet<>(java.util.Arrays.asList("continue", "movies", "episodes")),
                Collections.<String>emptySet(),
                8);
    }

    Additions additions() {
        Set<String> current = new LinkedHashSet<>(enabled);
        current.retainAll(NEW_TITLES);
        for (Additions option : Additions.values()) {
            if (current.size() == option.feeds.size() && current.containsAll(option.feeds))
                return option;
        }
        return null;
    }

    PlexFeedSettings withAdditions(Additions option) {
        Set<String> next = new LinkedHashSet<>(enabled);
        next.removeAll(NEW_TITLES);
        next.addAll(option.feeds);
        return withFeeds(next, cards);
    }

    PlexFeedSettings withFeeds(Set<String> next, int limit) {
        return new PlexFeedSettings(next, users, historyUsers, limit, progress, historyRange);
    }

    PlexFeedSettings withProgress(Progress next) {
        return new PlexFeedSettings(enabled, users, historyUsers, cards, next, historyRange);
    }

    PlexFeedSettings withHistoryRange(HistoryRange next) {
        return new PlexFeedSettings(enabled, users, historyUsers, cards, progress, next);
    }

    PlexFeedSettings withUsers(Audience audience, Set<String> next) {
        return new PlexFeedSettings(enabled, audience == Audience.HISTORY ? users : next,
                audience == Audience.PLAYING ? historyUsers : next, cards, progress, historyRange);
    }

    Set<String> viewers(Audience audience) {
        if (audience == Audience.BOTH && !users.equals(historyUsers)) return Collections.emptySet();
        return audience == Audience.HISTORY ? historyUsers : users;
    }

    int limit() {
        return Math.min(cards, 24 / Math.max(1, enabled.size()));
    }

    boolean acceptsUser(String user, boolean history) {
        Set<String> selected = history ? historyUsers : users;
        return user != null
                && user.matches("[0-9]{1,18}")
                && (selected.isEmpty() || selected.contains(user));
    }

    JSONObject json() throws Exception {
        JSONObject result = new JSONObject()
                .put("enabled", new JSONArray(enabled))
                .put("users", new JSONArray(users))
                .put("cards", cards);
        if (!users.equals(historyUsers)) result.put("historyUsers", new JSONArray(historyUsers));
        if (historyRange != HistoryRange.ALL) result.put("historyRange", historyRange.name());
        if (progress != Progress.SERVER) result.put("progress", progress.name());
        return result;
    }

    static PlexFeedSettings parse(JSONObject value) throws Exception {
        if (value == null) return defaults();
        Set<String> users = strings(value.getJSONArray("users"));
        return new PlexFeedSettings(
                strings(value.getJSONArray("enabled")), users,
                value.has("historyUsers") ? strings(value.getJSONArray("historyUsers")) : users,
                value.getInt("cards"), Progress.valueOf(value.optString("progress", "SERVER")),
                HistoryRange.valueOf(value.optString("historyRange", "ALL")));
    }

    private static Set<String> strings(JSONArray values) throws Exception {
        Set<String> result = new LinkedHashSet<>();
        for (int i = 0; i < values.length(); i++) result.add(values.getString(i));
        return result;
    }
}
