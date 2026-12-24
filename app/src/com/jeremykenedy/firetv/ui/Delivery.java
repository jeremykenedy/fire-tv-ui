package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

final class Delivery {
    enum Carrier {
        USPS("USPS", "https://tools.usps.com/go/TrackConfirmAction?tLabels="),
        UPS("UPS", "https://www.ups.com/track?loc=en_US&tracknum="),
        FEDEX("FedEx", "https://www.fedex.com/fedextrack/?trknbr=");

        final String label;
        private final String url;

        Carrier(String label, String url) {
            this.label = label;
            this.url = url;
        }
    }

    static final String[] STATES = {"Saved", "In transit", "Out for delivery", "Delayed", "Delivered"};
    final Carrier carrier;
    final String number;
    final int state;
    final LocalDate expected;

    Delivery(Carrier carrier, String number, int state, LocalDate expected) {
        String compact = number.replace(" ", "").replace("-", "");
        if (!compact.matches("[a-zA-Z0-9]{8,34}") || state < 0 || state >= STATES.length)
            throw new IllegalArgumentException();
        this.carrier = carrier;
        this.number = compact.toUpperCase(Locale.ROOT);
        this.state = state;
        this.expected = expected;
    }

    String url() { return carrier.url + number; }

    String label() {
        return carrier.label + " ending in " + number.substring(number.length() - 4);
    }

    boolean delivered() { return state == 4; }

    String summary(LocalDate today) {
        if (delivered() || expected == null) return STATES[state];
        String day = expected.equals(today) ? "today" : expected.equals(today.plusDays(1)) ? "tomorrow"
                : expected.format(DateTimeFormatter.ofPattern("MMM d"));
        return STATES[state] + (expected.isBefore(today) ? "  |  Was due " : "  |  Due ") + day;
    }

    static Delivery next(List<Delivery> packages) {
        Delivery first = null;
        for (Delivery item : packages) {
            if (item.delivered()) continue;
            if (first == null || item.expected != null
                    && (first.expected == null || item.expected.isBefore(first.expected))) first = item;
        }
        return first;
    }
}
