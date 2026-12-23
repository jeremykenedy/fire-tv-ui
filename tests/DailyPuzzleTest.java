package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.Arrays;

public final class DailyPuzzleTest {
    public static void main(String[] args) {
        LocalDate start = LocalDate.of(2026, 12, 22);
        for (int i = 0; i < 3660; i++) {
            LocalDate day = start.plusDays(i);
            DailyPuzzle game = new DailyPuzzle(day);
            int matches = 0;
            for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) {
                if (a == b) continue;
                for (int c = 0; c < 4; c++) {
                    if (c == a || c == b) continue;
                    int d = 6 - a - b - c;
                    if (game.numbers[a] + game.numbers[4 + b] + game.numbers[8 + c] + game.numbers[12 + d] == game.target) {
                        matches++;
                        game.select(a);
                        game.select(4 + b);
                        game.select(8 + c);
                        game.select(12 + d);
                        if (game.solution != game.picks || game.total(game.picks) != game.target)
                            throw new AssertionError("Correct picks rejected on " + day);
                    }
                }
            }
            if (matches != 1) throw new AssertionError("Expected one solution on " + day);
        }
        DailyPuzzle game = new DailyPuzzle(start);
        if (!Arrays.equals(game.numbers, new DailyPuzzle(start).numbers)) throw new AssertionError("Board changed");
        game.select(0);
        if (game.select(4) || !game.picked(0)) throw new AssertionError("Duplicate column");
        game.select(1);
        if (game.picked(0) || !game.picked(1)) throw new AssertionError("Replacement failed");
        game.select(1);
        if (game.picks != 0) throw new AssertionError("Removal failed");
        System.out.println("Verified 3660 daily puzzles with one solution each.");
    }
}
