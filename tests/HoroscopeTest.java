package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public final class HoroscopeTest {
    public static void main(String[] args) {
        LocalDate start = LocalDate.of(2028, 2, 28);
        if (Horoscope.valid(-1) || Horoscope.valid(12)) throw new AssertionError();
        for (int offset = 0; offset < 366; offset++) {
            LocalDate day = start.plusDays(offset);
            Set<String> readings = new HashSet<>();
            for (int sign = 0; sign < 12; sign++) {
                Horoscope now = new Horoscope(sign, day);
                Horoscope tomorrow = new Horoscope(sign, day.plusDays(1));
                if (!readings.add(now.reading) || now.reading.equals(tomorrow.reading)
                        || !now.reading.equals(new Horoscope(sign, day).reading)
                        || now.color.equals(tomorrow.color)) throw new AssertionError(day);
            }
        }
        System.out.println("Daily readings and local date changes passed across leap day and New Year.");
    }
}
