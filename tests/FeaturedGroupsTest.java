package com.jeremykenedy.firetv.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FeaturedGroupsTest {
    public static void main(String[] args) {
        List<Object> cards = Arrays.<Object>asList("Movie A", "Movie B", "Show C", "News A", "News B");
        List<String> feeds = Arrays.asList("plex", "plex", "plex-tv", "iptv", "iptv");
        List<String> ids = Arrays.asList("a", "b", "c", "d", "e");
        ArrayList<Object> slots = FeaturedGroups.group(cards, feeds, ids);
        check(slots.equals(Arrays.asList("Movie A", "Show C", "News A")), "One stable slot per logical feed");
        FeaturedGroups.advance();
        check(FeaturedGroups.current(slots.get(0)).equals("Movie B"), "First feed rotates internally");
        check(FeaturedGroups.current(slots.get(1)).equals("Show C"), "Single-item feed stays put");
        check(FeaturedGroups.current(slots.get(2)).equals("News B"), "Other feed rotates independently");
        check(slots.equals(Arrays.asList("Movie A", "Show C", "News A")), "Tick never reorders the strip");
        check(FeaturedGroups.rotatingFeeds().equals(Arrays.asList("plex", "iptv")), "Only multi-item feeds require deadlines");
        FeaturedGroups.advance(Arrays.asList("plex"));
        check(FeaturedGroups.current(slots.get(0)).equals("Movie A") && FeaturedGroups.current(slots.get(2)).equals("News B"),"A due deadline advances only its feed");
        FeaturedGroups.advance(Arrays.asList("plex"));
        Object copiedSlot = new Object();
        check(FeaturedGroups.current(copiedSlot, "plex").equals("Movie B"), "A copied slot resolves its stable logical feed");
        check(FeaturedGroups.current(copiedSlot, "plex-tv").equals("Show C"), "Same app's other logical channel stays distinct");
        check(FeaturedGroups.current(copiedSlot, "missing") == copiedSlot, "Removed feed cannot show an unrelated title");
        slots = FeaturedGroups.group(cards, feeds, ids);
        check(FeaturedGroups.current(slots.get(0)).equals("Movie B"), "Refresh retains current identity");
        slots = FeaturedGroups.group(Arrays.<Object>asList("News A", "News B", "Movie A", "Movie B", "Show C"),
                Arrays.asList("iptv", "iptv", "plex", "plex", "plex-tv"), Arrays.asList("d", "e", "a", "b", "c"));
        check(slots.equals(Arrays.asList("Movie A", "Show C", "News A")), "Provider refresh cannot move existing slots");
        FeaturedGroups.move("plex", -1);
        check(FeaturedGroups.current(slots.get(0)).equals("Movie A"), "Manual previous selects only that feed");
        check(FeaturedGroups.current(slots.get(2)).equals("News B"), "Manual action does not alter another feed");
        slots = FeaturedGroups.group(Arrays.<Object>asList("Movie B", "News A", "News B"),
                Arrays.asList("plex", "iptv", "iptv"), Arrays.asList("b", "d", "e"));
        check(FeaturedGroups.current(slots.get(0)).equals("Movie B"), "Removing current item selects surviving item");
        List<Object> many = new ArrayList<>(); List<String> manyFeeds = new ArrayList<>(), manyIds = new ArrayList<>();
        for (int i=0; i<75; i++) { many.add("Title"+i); manyFeeds.add("one-app"); manyIds.add("id"+i); }
        slots = FeaturedGroups.group(many, manyFeeds, manyIds);
        check(slots.size()==1, "Many items cannot flood top-level slots");
        for (int i=0; i<74; i++) FeaturedGroups.advance();
        check(FeaturedGroups.current(slots.get(0)).equals("Title74"), "No old ten-title cap");
        List<String> choices = FeaturedGroups.titles("one-app");
        check(choices.size() == 75 && FeaturedGroups.select("one-app", choices.get(36))
                && FeaturedGroups.current(slots.get(0)).equals("Title36"), "Jump directly to a title");
        slots = FeaturedGroups.group(Arrays.asList("Title52", "Title36"), Arrays.asList("one-app", "one-app"),
                Arrays.asList("id52", "id36"));
        check(FeaturedGroups.select("one-app", choices.get(52))
                && FeaturedGroups.current(slots.get(0)).equals("Title52"), "Selection survives reordering");
        check(!FeaturedGroups.select("one-app", choices.get(3)) && !FeaturedGroups.select("other", "id52")
                && FeaturedGroups.current(slots.get(0)).equals("Title52"), "A stale choice leaves the feed alone");
        FeaturedGroups.prepare();
        String registered = FeaturedGroups.feedKey(new android.content.Context(), "app", 1);
        FeaturedGroups.group(Arrays.<Object>asList("First", "Second"),
                Arrays.asList(registered, registered), Arrays.asList("first", "second"));
        FeaturedGroups.advance();
        FeaturedGroups.prepare();
        check(FeaturedGroups.feedKey("app", 1).equals(registered), "Refresh preparation retains the active stable feed cache");
        check(FeaturedGroups.current(new Object(), registered).equals("Second"), "Current child remains available during refresh");
        slots = FeaturedGroups.group(new ArrayList<Object>(), new ArrayList<String>(), new ArrayList<String>());
        check(slots.isEmpty(), "Removing last feed clears slots safely");
        FeaturedGroups.advance();
        System.out.println("Stable per-feed card rotation checks passed");
    }
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
