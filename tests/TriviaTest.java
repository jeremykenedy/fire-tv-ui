package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class TriviaTest {
    public static void main(String[] args) {
        for (LocalDate start : new LocalDate[]{LocalDate.of(1969, 12, 29), LocalDate.of(2028, 2, 27)}) {
            Set<String> prompts = new HashSet<>();
            for (int day = 0; day < 6; day++) {
                int first = Trivia.start(start.plusDays(day));
                Set<String> topics = new HashSet<>();
                for (int n = 0; n < 5; n++) {
                    Trivia item = Trivia.at(first + n);
                    if (!topics.add(item.topic) || !prompts.add(item.prompt)
                            || new HashSet<>(Arrays.asList(item.options)).size() != 3
                            || item.options[item.answer].isEmpty() || item.explanation.isEmpty()) {
                        throw new AssertionError(item.prompt);
                    }
                }
                if (Trivia.at(first + 5) != Trivia.at(Trivia.start(start.plusDays(day + 1)))) {
                    throw new AssertionError("Another round must advance to the next set");
                }
            }
        }
    }
}
