package com.jeremykenedy.firetv.ui;

import android.content.Context;

public final class FeaturedArtwork {
    private FeaturedArtwork() {}

    public static String title(Context context, String title, String channel, String source,
            boolean hidden, boolean focused) {
        if (!hidden || focused) return title;
        if (channel != null && !channel.trim().isEmpty() && !channel.equals(source)) return channel;
        return FeedOrder.appName(context, source);
    }

    public static int millis(Long value) {
        return value == null || value <= 0 || value > Integer.MAX_VALUE ? 0 : value.intValue();
    }

    public static String progress(String feed, int position, int duration) {
        if (position <= 0 || duration <= 0) return feed;
        long percent = Math.min(100, 100L * position / duration);
        String label = (percent == 0 ? "<1" : String.valueOf(percent)) + "% watched";
        return feed == null || feed.isEmpty() ? label : label + " (" + feed + ")";
    }

    public static String subtitle(String title, String subtitle, boolean hidden, boolean focused) {
        return hidden && !focused && title.equals(subtitle) ? "" : subtitle;
    }
}
