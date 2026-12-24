package com.jeremykenedy.firetv.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class TonightPicks {
    private final List<Integer> choices = new ArrayList<>();
    private int position;

    TonightPicks(long[] durations, int minutes) {
        for (int i = 0; i < durations.length; i++) {
            if (minutes == 0 || (durations[i] > 0 && durations[i] <= minutes * 60000L)) choices.add(i);
        }
        Collections.shuffle(choices);
    }

    int size() { return choices.size(); }

    int next() {
        int item = choices.get(position);
        position = (position + 1) % choices.size();
        return item;
    }
}
