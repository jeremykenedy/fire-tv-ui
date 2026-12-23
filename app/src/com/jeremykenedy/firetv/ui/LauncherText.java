package com.jeremykenedy.firetv.ui;

import java.util.Arrays;
import java.util.List;

final class LauncherText {
    static final String SETTING = "launcher_text_percent";
    static final List<Integer> SIZES = Arrays.asList(100, 115, 130, 150, 200);

    private LauncherText() {}

    static String label(int percent) {
        return SIZES.contains(percent) ? percent + "%" : "Follow TV";
    }
}
