package com.jeremykenedy.firetv.ui;

public final class CardSourceStatusTest {
    public static void main(String[] args) {
        check(CardSourceStatus.recommendations(false, true, true).contains("Off"),
                "Notification permission alone must not imply that cards are enabled.");
        check(CardSourceStatus.recommendations(true, false, false).contains("access needed"),
                "A missing grant should lead to notification access setup.");
        check(CardSourceStatus.recommendations(true, true, false).contains("Waiting"),
                "An allowed listener may still be disconnected.");
        check(CardSourceStatus.recommendations(true, true, true).contains("Connected"),
                "A connected listener is independent of how many cards it received.");
        check(CardSourceStatus.refreshResult(0, 0).contains("No published cards"), "Empty scan");
        check(CardSourceStatus.refreshResult(1, 0).equals("1 source found"), "One publisher");
        check(CardSourceStatus.refreshResult(3, 0).equals("3 sources found"), "Multiple publishers");
        check(CardSourceStatus.refreshResult(0, 1).contains("Partial"), "One failed feed cannot confirm an empty scan");
        check(CardSourceStatus.refreshResult(2, 1).contains("Partial"), "A partial count is not a complete result");
        check(CardSourceStatus.refreshResult(0, 2).contains("unavailable"), "Failed scan");
        check(CardSourceStatus.app(false, 0, false).equals("Not installed on this TV"), "Missing app is not an empty feed.");
        check(CardSourceStatus.app(true, 0, false).contains("no shared content"), "Installed app alone is not content.");
        check(CardSourceStatus.app(true, 7, false).equals("7 shared content cards"), "Show real published count.");
        check(CardSourceStatus.app(true, 0, true).contains("could not be read"), "Failed reads must not look empty.");
        String empty = CardSourceStatus.summary(false, 0, 0, false);
        check(empty.contains("enabled") && empty.contains("have not published"), "Empty feed must explain missing published content.");
        String unavailable = CardSourceStatus.summary(false, 0, 0, true);
        check(unavailable.contains("could not be read") && !unavailable.contains("have not published"), "Read failure must never be reported as an empty feed.");
        check(CardSourceStatus.summary(true, 5, 2, false).contains("hidden"), "Visibility must explain why available cards stay hidden.");
        String published = CardSourceStatus.summary(false, 5, 2, false);
        check(published.contains("5 preview") && published.contains("2 System Watch Next"), "Both sources must be counted independently.");
        check(CardSourceStatus.summary(false, 0, 2, false).contains("0 preview"), "Watch Next alone is real available content.");
        check(CardSourceStatus.summary(true, 0, 0, true).contains("could not be read"), "Hidden cards must not conceal a source failure.");
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
