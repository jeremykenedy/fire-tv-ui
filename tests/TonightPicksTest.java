package com.jeremykenedy.firetv.ui;

import java.util.HashSet;
import java.util.Set;

public final class TonightPicksTest {
    public static void main(String[] args) {
        long[] lengths = {0, -1, 1800000, 1800001, 1200000};
        TonightPicks shortList = new TonightPicks(lengths, 30);
        int first = shortList.next(), second = shortList.next();
        if (shortList.size() != 2 || first == second || (first != 2 && first != 4)
                || (second != 2 && second != 4) || shortList.next() != first)
            throw new AssertionError("Include the exact runtime, exclude unknown and longer titles, rotate before repeating");
        TonightPicks all = new TonightPicks(lengths, 0);
        Set<Integer> round = new HashSet<>();
        for (int i = 0; i < lengths.length; i++) round.add(all.next());
        if (round.size() != lengths.length) throw new AssertionError("Any length includes unknown runtimes once each");
        if (new TonightPicks(lengths, 10).size() != 0) throw new AssertionError("Do not exceed a short time limit");
    }
}
