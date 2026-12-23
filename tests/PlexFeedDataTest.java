package com.jeremykenedy.firetv.ui;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

public final class PlexFeedDataTest {
    public static void main(String[] args) throws Exception {
        JSONObject accounts = new JSONObject("{\"MediaContainer\":{\"Account\":[{\"id\":5,\"name\":\"Calvin\"}]}}");
        JSONObject history = new JSONObject("{\"MediaContainer\":{\"Metadata\":[{\"accountID\":5,\"ratingKey\":\"55\",\"title\":\"Sample\"}]}}");
        JSONObject named = PlexFeedData.namedActivity(history, PlexFeedData.accounts(accounts));
        check("Calvin".equals(PlexFeedData.users(named).get("5")),
                "History's server-local account ID resolves to its real server account name.");
        check(history.getJSONObject("MediaContainer").getJSONArray("Metadata").getJSONObject(0).optJSONObject("User") == null,
                "Naming activity must not mutate the original server response.");

        JSONObject partial = new JSONObject("{\"MediaContainer\":{\"Metadata\":["
                + "{\"ratingKey\":\"71\",\"type\":\"movie\",\"title\":\"River\","
                + "\"accountID\":5,\"User\":{}},"
                + "{\"ratingKey\":\"72\",\"type\":\"movie\",\"title\":\"Lake\","
                + "\"accountID\":5,\"User\":{\"id\":8,\"title\":\"Other\"}}]}}");
        JSONObject resolvedUsers = PlexFeedData.namedActivity(partial, PlexFeedData.accounts(accounts));
        check("Calvin".equals(PlexFeedData.users(resolvedUsers).get("5")),
                "An incomplete User object must not hide a known account from the picker.");
        PlexFeedSettings single = new PlexFeedSettings(
                new LinkedHashSet<>(Arrays.asList("playing", "history")), Collections.singleton("5"), 4);
        for (PlexFeedData.Feed feed : PlexFeedData.read((path, count) -> resolvedUsers, single)) {
            check(feed.items.size() == 1 && feed.items.get(0).title.equals("Calvin - River"),
                    "Both activity feeds should use accountID only when the user ID is absent.");
        }

        PlexFeedSettings legacy = PlexFeedSettings.parse(single.json());
        check(legacy.historyUsers.equals(single.users), "Old filters must still protect both feeds.");
        PlexFeedSettings separate = legacy.withUsers(PlexFeedSettings.Audience.HISTORY, Collections.singleton("8"));
        separate = PlexFeedSettings.parse(separate.withFeeds(single.enabled, 6).json());
        List<PlexFeedData.Feed> byFeed = PlexFeedData.read((path, count) -> resolvedUsers, separate);
        check(byFeed.get(0).items.size() == 1 && byFeed.get(0).items.get(0).id.equals("71"),
                "Currently playing must keep its viewer.");
        check(byFeed.get(1).items.size() == 1 && byFeed.get(1).items.get(0).id.equals("72"),
                "Recently watched must use its own viewer.");
        PlexFeedSettings cleared = separate.withUsers(PlexFeedSettings.Audience.HISTORY, Collections.emptySet());
        List<PlexFeedData.Feed> open = PlexFeedData.read((path, count) -> resolvedUsers,
                PlexFeedSettings.parse(cleared.json()));
        check(open.get(0).items.size() == 1 && open.get(1).items.size() == 2, "All applies to one feed.");
        check(!separate.withUsers(PlexFeedSettings.Audience.BOTH, single.users).json().has("historyUsers"),
                "A shared choice should replace both filters.");

        List<String> requests = new ArrayList<>();
        List<PlexFeedData.Feed> defaults =
                PlexFeedData.read(
                        new PlexFeedData.Reader() {
                            @Override
                            public JSONObject read(String path, int count) throws Exception {
                                requests.add(path);
                                check(
                                        count == 8,
                                        "Default three feeds must divide the 24-card budget"
                                                + " equally.");
                                return new JSONObject("{\"MediaContainer\":{\"Metadata\":[]}}");
                            }
                        },
                        PlexFeedSettings.defaults());
        check(
                defaults.size() == 3
                        && requests.get(1).contains("type=1")
                        && requests.get(2).contains("type=4"),
                "New movies and episodes require separate real media queries.");
        check(
                requests.get(0).equals("/hubs/continueWatching?count=8"),
                "Continue Watching must not pretend to support another account via an undocumented"
                        + " parameter.");
        PlexFeedSettings recent = new PlexFeedSettings(
                new LinkedHashSet<>(Arrays.asList("recent")), Collections.<String>emptySet(), 4);
        List<PlexFeedData.Feed> combined = PlexFeedData.read(
                (path, count) -> {
                    check(path.equals("/library/recentlyAdded") && count == 4,
                            "Only the selected combined feed should be requested.");
                    return new JSONObject("{\"MediaContainer\":{\"Metadata\":["
                            + "{\"ratingKey\":1,\"type\":\"episode\",\"title\":\"Pilot\"},"
                            + "{\"ratingKey\":2,\"type\":\"movie\",\"title\":\"Movie\"}]}}");
                },
                PlexFeedSettings.parse(recent.json()));
        check(combined.size() == 1 && combined.get(0).source.equals("fire-tv-ui-plex-recent")
                        && combined.get(0).title.equals("Plex Recently Added")
                        && combined.get(0).items.size() == 2
                        && combined.get(0).items.get(0).type.equals("episode")
                        && combined.get(0).items.get(1).type.equals("movie"),
                "Recently Added should retain the original channel and mixed server order.");
        JSONObject sameName = new JSONObject("{\"MediaContainer\":{\"Metadata\":["
                + "{\"ratingKey\":7,\"type\":\"movie\",\"title\":\"Valley\",\"User\":{\"id\":3,\"title\":\"Sam\"}},"
                + "{\"ratingKey\":7,\"type\":\"movie\",\"title\":\"Valley\",\"User\":{\"id\":4,\"title\":\"Sam\"}},"
                + "{\"ratingKey\":8,\"type\":\"movie\",\"title\":\"Summit\",\"User\":{\"id\":5,\"title\":\" \"}}]}}");
        JSONObject resolved = PlexFeedData.namedActivity(sameName, PlexFeedData.accounts(accounts));
        check("Calvin".equals(PlexFeedData.users(resolved).get("5")),
                "A blank session name should retain the server account name.");
        List<PlexLibrary.Item> viewers =
                PlexLibrary.items(PlexFeedData.activity(resolved, PlexFeedSettings.defaults(), false));
        check(viewers.get(0).title.equals("Sam (3), Sam (4) - Valley"),
                "Two different viewers with the same name must remain distinguishable.");
        PlexFeedSettings oneViewer = new PlexFeedSettings(Collections.singleton("playing"),
                Collections.singleton("4"), 4);
        List<PlexLibrary.Item> filtered =
                PlexLibrary.items(PlexFeedData.activity(resolved, oneViewer, false));
        check(filtered.size() == 1 && filtered.get(0).title.equals("Sam - Valley"),
                "Names from unselected accounts must not affect the displayed viewer.");
        JSONObject sessions =
                new JSONObject(
                        "{\"MediaContainer\":{\"Metadata\":[{\"ratingKey\":\"1\",\"type\":\"movie\",\"title\":\"Other\",\"User\":{\"id\":\"8\",\"title\":\"Other"
                            + " user\"}},{\"ratingKey\":\"2\",\"type\":\"movie\",\"title\":\"Selected\",\"User\":{\"id\":\"7\",\"title\":\"Sample"
                            + " user\"}},"
                            + "{\"ratingKey\":\"3\",\"type\":\"episode\",\"title\":\"History\",\"accountID\":9},"
                            + "{\"ratingKey\":\"4\",\"type\":\"movie\",\"title\":\"Unidentified\"}]}}");
        PlexFeedSettings selected =
                new PlexFeedSettings(
                        new LinkedHashSet<>(Arrays.asList("playing", "history")),
                        new LinkedHashSet<>(Arrays.asList("7", "9")),
                        4);
        List<PlexLibrary.Item> items = PlexLibrary.items(PlexFeedData.activity(sessions, selected, false));
        check(
                items.size() == 2
                        && items.get(0).id.equals("2")
                        && items.get(0).title.contains("Sample user"),
                "Multiple-user activity filtering must exclude unrelated users before applying card"
                        + " limits.");
        JSONObject shared =
                new JSONObject(
                        "{\"MediaContainer\":{\"Metadata\":[{\"ratingKey\":\"2\",\"type\":\"movie\",\"title\":\"Same"
                            + " movie\",\"User\":{\"id\":\"7\",\"title\":\"One\"}},{\"ratingKey\":\"2\",\"type\":\"movie\",\"title\":\"Same"
                            + " movie\",\"User\":{\"id\":\"9\",\"title\":\"Two\"}}]}}");
        List<PlexLibrary.Item> sharedItems =
                PlexLibrary.items(PlexFeedData.activity(shared, selected, false));
        check(
                sharedItems.size() == 1 && sharedItems.get(0).title.contains("One, Two"),
                "Multiple viewers of the same item must not lose the second selected user during"
                    + " deduplication.");
        check(
                PlexFeedData.users(sessions).get("7").equals("Sample user")
                        && PlexFeedData.users(sessions).containsKey("9")
                        && PlexFeedData.users(sessions).size() == 3,
                "User choices must come from actual server IDs and available names, excluding"
                        + " unidentified rows.");
        check(
                PlexFeedData.read(
                                new PlexFeedData.Reader() {
                                    @Override
                                    public JSONObject read(String path, int count) {
                                        throw new AssertionError(
                                                "Disabled feeds must not fetch personal data.");
                                    }
                                },
                                new PlexFeedSettings(
                                        Collections.<String>emptySet(),
                                        Collections.<String>emptySet(),
                                        8))
                        .isEmpty(),
                "Disabling all feeds must make no server calls.");
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
