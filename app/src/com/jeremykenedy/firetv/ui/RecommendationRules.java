package com.jeremykenedy.firetv.ui;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

final class RecommendationRules {
    static final String[] PACKAGES = {
        "com.netflix.ninja", "com.amazon.firebat", "com.amazon.avod.thirdpartyclient",
        "com.amazon.tv.livetv", "com.amazon.hedwig", "com.amazon.firetv.youtube",
        "com.amazon.firetv.youtube.tv", "com.google.android.youtube.tv",
        "com.spotify.tv.android", "com.tubitv.ott", "com.plexapp.android",
        "com.jeremykenedy.fireiptv", "tv.own.owntv", "com.openiptv.app",
        "com.amazon.spiderpork", "com.sling", "com.apple.airplay.amazon.airplay",
        "com.hulu.plus", "com.amazon.bueller.music"
    };

    private RecommendationRules() {}

    static String label(String source) {
        if (source == null) return null;
        switch (source) {
            case "com.netflix.ninja": return "Netflix";
            case "com.amazon.firebat":
            case "com.amazon.avod.thirdpartyclient": return "Prime Video";
            case "com.amazon.tv.livetv": return "Live TV";
            case "com.amazon.hedwig": return "News";
            case "com.amazon.firetv.youtube":
            case "com.amazon.firetv.youtube.tv":
            case "com.google.android.youtube.tv": return "YouTube";
            case "com.spotify.tv.android": return "Spotify";
            case "com.tubitv.ott": return "Tubi";
            case "com.plexapp.android": return "Plex";
            case "com.jeremykenedy.fireiptv": return "Fire IPTV";
            case "tv.own.owntv": return "OwnTV";
            case "com.openiptv.app": return "OpenIPTV";
            case "com.amazon.spiderpork": return "Luna";
            case "com.sling": return "Sling";
            case "com.apple.airplay.amazon.airplay": return "AirPlay";
            case "com.hulu.plus": return "Hulu";
            case "com.amazon.bueller.music": return "Amazon Music";
            default: return null;
        }
    }

    static boolean eligible(String source, String category, String creator, String title) {
        return label(source) != null && source.equals(creator)
                && "recommendation".equals(category) && title != null
                && !title.trim().isEmpty() && title.length() <= 512;
    }

    static String source(String provider) {
        String prefix = "fire-tv-ui-recommendations:";
        if (provider == null || !provider.startsWith(prefix)) return null;
        String value = provider.substring(prefix.length());
        int separator = value.indexOf(':');
        if (separator >= 0) {
            if (!validIdentity(value.substring(separator + 1))) return null;
            value = value.substring(0, separator);
        }
        return label(value) == null ? null : value;
    }

    static final int[] LIMITS = {0, 1, 3, 5, 10};

    static int limit(Map<String, ?> settings, String app) {
        Object value = settings.get("limit." + app);
        for (int limit : LIMITS) if (Integer.valueOf(limit).equals(value)) return limit;
        return 0;
    }

    static final class CardLimits {
        private final Map<String, ?> settings;
        private final Map<String, Integer> counts = new HashMap<>();
        private final int perSource;

        CardLimits(Map<String, ?> settings, int sources) {
            this.settings = settings;
            perSource = perSourceLimit(sources);
        }

        boolean take(String source, int packageCount) {
            String app = label(source);
            if (app == null || packageCount >= perSource) return false;
            int cap = limit(settings, app);
            if (cap == 0) return true;
            // Different packages can publish under one app name, such as Prime Video.
            int count = counts.getOrDefault(app, 0);
            if (count >= cap) return false;
            counts.put(app, count + 1);
            return true;
        }
    }

    static int perSourceLimit(int sources) {
        return sources <= 0 ? 24 : Math.min(24, 96 / sources);
    }

    static String identity(String source, String notificationKey, String title) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(
                    (source + "\n" + notificationKey + "\n" + title)
                            .getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte value : bytes)
                result.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
            return result.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    static boolean validIdentity(String id) {
        return id != null && id.matches("[a-f0-9]{64}");
    }
}
