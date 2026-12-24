package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public final class DailyComicTest {
    public static void main(String[] args) {
        for (LocalDate start : new LocalDate[]{LocalDate.of(1969, 12, 24), LocalDate.of(2028, 2, 20)}) {
            Set<String> strips = new HashSet<>();
            for (int i = 0; i < DailyComic.count(); i++) {
                LocalDate day = start.plusDays(i);
                StringBuilder strip = new StringBuilder();
                for (int panel = 0; panel < 3; panel++) {
                    String line = DailyComic.line(day, panel);
                    if (line.trim().isEmpty()) throw new AssertionError("Empty panel");
                    strip.append(line);
                }
                if (!strips.add(strip.toString())) throw new AssertionError("Repeated strip");
            }
            if (strips.size() < 31 || DailyComic.index(start) != DailyComic.index(start.plusDays(strips.size())))
                throw new AssertionError("Cycle across local date boundaries");
        }
    }
}
