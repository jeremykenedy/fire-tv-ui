package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class DailyPuzzle {
    final int[] numbers = new int[16];
    final int target;
    final int solution;
    int picks;

    DailyPuzzle(LocalDate day) {
        Random random = new Random(day.toEpochDay());
        List<Integer> values = new ArrayList<>();
        for (int i = 1; i <= 16; i++) values.add(i);
        List<Integer> choices = new ArrayList<>();
        int[] answers;
        do {
            Collections.shuffle(values, random);
            for (int i = 0; i < numbers.length; i++) numbers[i] = values.get(i);
            answers = new int[59];
            enumerate(0, 0, 0, answers);
            for (int i = 0; i < answers.length; i++) if (answers[i] > 0) choices.add(i);
        } while (choices.isEmpty());
        target = choices.get(random.nextInt(choices.size()));
        solution = answers[target];
    }

    private void enumerate(int row, int used, int mask, int[] answers) {
        if (row == 4) {
            int sum = total(mask);
            answers[sum] = answers[sum] == 0 ? mask : -1;
            return;
        }
        for (int col = 0; col < 4; col++) {
            if ((used & (1 << col)) == 0)
                enumerate(row + 1, used | (1 << col), mask | (1 << (4 * row + col)), answers);
        }
    }

    int total(int mask) {
        int sum = 0;
        for (int i = 0; i < numbers.length; i++) if ((mask & (1 << i)) != 0) sum += numbers[i];
        return sum;
    }

    boolean picked(int index) {
        return (picks & (1 << index)) != 0;
    }

    boolean select(int index) {
        if (picked(index)) picks &= ~(1 << index);
        else {
            if ((picks & (0x1111 << (index % 4))) != 0) return false;
            picks = (picks & ~(15 << (4 * (index / 4)))) | (1 << index);
        }
        return true;
    }

    String hint() {
        for (int i = 0; i < numbers.length; i++) {
            if ((solution & (1 << i)) != 0 && !picked(i))
                return "Try " + numbers[i] + " in row " + (i / 4 + 1) + ", column " + (i % 4 + 1) + ".";
        }
        return "Solved";
    }
}
