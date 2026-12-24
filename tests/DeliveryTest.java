package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.Arrays;

public final class DeliveryTest {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 31);
        Delivery saved = new Delivery(Delivery.Carrier.USPS, "TEST 0000 9911", 0, null);
        Delivery due = new Delivery(Delivery.Carrier.UPS, "1z-test 0000-7777", 1, today.plusDays(1));
        Delivery done = new Delivery(Delivery.Carrier.FEDEX, "TEST00000000", 4, today);
        if (!due.url().equals("https://www.ups.com/track?loc=en_US&tracknum=1ZTEST00007777")
                || !due.label().equals("UPS ending in 7777")) throw new AssertionError("Tracking link or mask");
        if (Delivery.next(Arrays.asList(saved, done, due)) != due
                || Delivery.next(Arrays.asList(done)) != null
                || !due.summary(today).contains("tomorrow") || !due.summary(today.plusDays(1)).contains("today")
                || !due.summary(today.plusDays(2)).contains("Was due") || !done.summary(today).equals("Delivered"))
            throw new AssertionError("Next delivery or date rollover");
        for (String input : Arrays.asList("short", "TEST00000&extra=1", "TEST0000/12345", "1".repeat(35))) {
            try {
                new Delivery(Delivery.Carrier.UPS, input, 0, null);
                throw new AssertionError("Invalid number accepted");
            } catch (IllegalArgumentException expected) {}
        }
    }
}
