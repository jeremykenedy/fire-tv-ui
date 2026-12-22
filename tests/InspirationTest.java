package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public final class InspirationTest {
    public static void main(String[] args) {
        for (LocalDate start : new LocalDate[]{LocalDate.of(1969, 12, 20), LocalDate.of(2028, 2, 15)}) {
            Set<String> titles = new HashSet<>();
            Set<String> ideas = new HashSet<>();
            for (int i = 0; i < 31; i++) {
                LocalDate day = start.plusDays(i);
                Inspiration entry = Inspiration.forDate(day);
                if (entry.text.isEmpty() || !titles.add(entry.title) || !ideas.add(entry.text)
                        || !entry.text.equals(Inspiration.forDate(day.plusDays(31)).text)) {
                    throw new AssertionError(day);
                }
            }
        }
        System.out.println("Daily inspiration rotation passed across New Year and leap day.");
    }
}
