package com.jeremykenedy.firetv.ui;

final class CardSourceStatus {
    private CardSourceStatus() {
    }

    static String refreshResult(int sources, int failed) {
        if (failed == 2) return "Sources unavailable";
        if (failed > 0) return "Partial results";
        if (sources == 0) return "No published cards";
        return sources == 1 ? "1 source found" : sources + " sources found";
    }

    static String recommendations(boolean enabled, boolean access, boolean connected) {
        if (!enabled) return "App recommendation cards (Off)";
        if (!access) return "App recommendation cards (Notification access needed)";
        if (!connected) return "App recommendation cards (Waiting for connection)";
        return "App recommendation cards (Connected)";
    }

    static String app(boolean installed, int cards, boolean failed) {
        if (!installed) return "Not installed on this TV";
        if (failed) return "Installed; card availability could not be read";
        if (cards > 0) return cards + " shared content cards";
        return "Installed; no shared content cards yet";
    }

    static String summary(boolean hidden, int preview, int watchNext, boolean failed) {
        if (failed) {
            return "Some card sources could not be read. Review the source results below; an unavailable source is not an empty source.";
        }
        if (hidden) {
            return "Featured cards are hidden. Turn on Featured cards in UI settings > Cards > Featured card setup to show published cards.";
        }
        if (preview == 0 && watchNext == 0) {
            return "Featured cards are enabled, but installed apps have not published any Android TV preview or Continue Watching cards. Enabling cards does not create recommendations. Open a compatible app and use its recommendations or recent channels, then refresh.";
        }
        return "Apps have published " + preview + " preview cards and " + watchNext
                + " System Watch Next cards. Personal Plex feeds are published as preview cards. App and channel visibility settings can hide individual sources. Reload home cards after changing a source.";
    }
}
