package com.jeremykenedy.firetv.ui;

public final class RecommendationRulesTest {
    public static void main(String[] args) {
        for (String source : RecommendationRules.PACKAGES) {
            check(RecommendationRules.eligible(source, "recommendation", source, "A program"));
            check(!RecommendationRules.eligible(source, "msg", source, "A private message"));
            check(!RecommendationRules.eligible(source, "recommendation", "another.app", "A program"));
            check(!RecommendationRules.eligible(source, "recommendation", source, " "));
        }
        check(!RecommendationRules.eligible("another.app", "recommendation", "another.app", "A program"));
        check(!RecommendationRules.eligible(null, "recommendation", null, "A program"));
        String[][] requested = {
            {"com.plexapp.android", "Plex"}, {"com.jeremykenedy.fireiptv", "Fire IPTV"},
            {"tv.own.owntv", "OwnTV"}, {"com.openiptv.app", "OpenIPTV"},
            {"com.amazon.spiderpork", "Luna"}, {"com.sling", "Sling"},
            {"com.apple.airplay.amazon.airplay", "AirPlay"}, {"com.hulu.plus", "Hulu"},
            {"com.amazon.bueller.music", "Amazon Music"}
        };
        for (String[] source : requested) {
            check(source[1].equals(RecommendationRules.label(source[0])));
            check(RecommendationRules.eligible(source[0], "recommendation", source[0], "Shared title"));
            check(!RecommendationRules.eligible(source[0], "transport", source[0], "Playback controls"));
        }
        check(RecommendationRules.perSourceLimit(1) == 24);
        check(RecommendationRules.perSourceLimit(4) == 24);
        check(RecommendationRules.perSourceLimit(16) == 6);
        for (int count = 1; count <= RecommendationRules.PACKAGES.length; count++) {
            check(RecommendationRules.perSourceLimit(count) > 0);
            check(RecommendationRules.perSourceLimit(count) * count <= 96);
        }
        check("com.hulu.plus".equals(RecommendationRules.source("fire-tv-ui-recommendations:com.hulu.plus")));
        check("com.hulu.plus".equals(RecommendationRules.source("fire-tv-ui-recommendations:com.hulu.plus:" + "a".repeat(64))));
        check(RecommendationRules.source("fire-tv-ui-recommendations:com.hulu.plus:invalid") == null);
        check(RecommendationRules.source("fire-tv-ui-recommendations:unknown.app") == null);
        check(RecommendationRules.source("not-our-feed:com.hulu.plus") == null);
        java.util.Map<String, Integer> settings = new java.util.HashMap<>();
        settings.put("limit.Netflix", 1);
        settings.put("limit.Prime Video", 3);
        settings.put("limit.YouTube", 10);
        settings.put("limit.Tubi", -1);
        RecommendationRules.CardLimits limits = new RecommendationRules.CardLimits(settings, 16);
        check(limits.take("com.netflix.ninja", 0));
        check(!limits.take("com.netflix.ninja", 1));
        check(limits.take("com.amazon.firebat", 0));
        check(limits.take("com.amazon.avod.thirdpartyclient", 0));
        check(limits.take("com.amazon.firebat", 1));
        check(!limits.take("com.amazon.avod.thirdpartyclient", 1));
        check(!limits.take("com.google.android.youtube.tv", 6));
        check(limits.take("com.tubitv.ott", 5));
        check(!limits.take("unknown.app", 0));
        settings.remove("limit.Netflix");
        limits = new RecommendationRules.CardLimits(settings, 2);
        check(limits.take("com.netflix.ninja", 23) && !limits.take("com.netflix.ninja", 24));
        check(limits.take("com.amazon.firebat", 0));
        String first = RecommendationRules.identity("com.netflix.ninja", "key", "A program");
        check(RecommendationRules.validIdentity(first));
        check(first.equals(RecommendationRules.identity("com.netflix.ninja", "key", "A program")));
        check(!first.equals(RecommendationRules.identity("com.tubitv.ott", "key", "A program")));
        check(!first.equals(RecommendationRules.identity("com.netflix.ninja", "key", "A different program")));
        check(!RecommendationRules.validIdentity("../credential"));
        System.out.println("Recommendation eligibility and stable card identity checks passed");
    }
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
}
