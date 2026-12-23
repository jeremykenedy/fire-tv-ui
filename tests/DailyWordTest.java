package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class DailyWordTest {
    public static void main(String[] args) {
        for (LocalDate start : new LocalDate[]{LocalDate.of(1969, 12, 20), LocalDate.of(2028, 2, 15)}) {
            Set<String> words = new HashSet<>();
            for (int i = 0; i < 60; i++) {
                LocalDate day = start.plusDays(i);
                DailyWord entry = DailyWord.forDate(day);
                String word = entry.word.toLowerCase(Locale.ENGLISH);
                if (word.isEmpty() || !words.add(word) || entry.part.isEmpty() || entry.meaning.isEmpty()
                        || !entry.example.toLowerCase(Locale.ENGLISH).matches(".*\\b" + word + "\\b.*")
                        || !entry.word.equals(DailyWord.forDate(day.plusDays(60)).word)) {
                    throw new AssertionError(day + " " + word);
                }
            }
        }
        System.out.println("Word of the Day examples and rotation passed across New Year and leap day.");
    }
}
