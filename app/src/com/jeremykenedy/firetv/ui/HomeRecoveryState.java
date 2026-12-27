package com.jeremykenedy.firetv.ui;

import android.content.SharedPreferences;

final class HomeRecoveryState {
    private static final String FAILURES = "startup_failures";
    private static final String VERSION = "version";
    private static final String PREVIOUS = "previous_layout";

    private HomeRecoveryState() {}

    static void prepare(SharedPreferences state, long version) {
        if (state.getLong(VERSION, -1) != version) {
            if (!state.edit().putLong(VERSION, version).putInt(FAILURES, 0).commit()) {
                throw new IllegalStateException("Could not save Home recovery status.");
            }
        }
    }

    static boolean needed(SharedPreferences state) {
        return state.getInt(FAILURES, 0) >= 2;
    }

    static void failed(SharedPreferences state) {
        state.edit().putInt(FAILURES, Math.min(2, state.getInt(FAILURES, 0) + 1)).commit();
    }

    static void retry(SharedPreferences state) {
        LayoutSave.save(state, FAILURES, 0);
    }

    static String previous(SharedPreferences state) {
        String previous = state.getString(PREVIOUS, "");
        return "dock".equals(previous) || "wall".equals(previous) ? previous : "";
    }

    static void classic(SharedPreferences launcher, SharedPreferences state) {
        String selected = launcher.getString("home_layout", "classic");
        if ("dock".equals(selected) || "wall".equals(selected)) LayoutSave.save(state, PREVIOUS, selected);
        retry(state);
        LayoutSave.save(launcher, "home_layout", "classic");
    }

    static void restore(SharedPreferences launcher, SharedPreferences state) {
        String previous = previous(state);
        if (previous.isEmpty()) throw new IllegalStateException("There is no previous Home layout to restore.");
        retry(state);
        LayoutSave.save(launcher, "home_layout", previous);
    }
}
