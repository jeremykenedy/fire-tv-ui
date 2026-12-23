package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;

public final class LayoutSave {
    private LayoutSave() {}

    public static boolean visibility(SharedPreferences prefs, String json) {
        try {
            save(prefs, "app_visibility", json);
            return true;
        } catch (IllegalStateException failure) {
            Activity home = HomePresentation.current();
            if (home != null && !home.isFinishing() && !home.isDestroyed()) {
                new AlertDialog.Builder(home).setTitle("Could not save app settings")
                        .setMessage(failure.getMessage()).setPositiveButton("OK", null).show();
            }
            return false;
        }
    }

    static void save(SharedPreferences prefs, String key, Object value) {
        Object previous = prefs.getAll().get(key);
        if (write(prefs, key, value)) return;
        // A failed commit can still replace the in-memory value.
        if (!write(prefs, key, previous)) {
            throw new IllegalStateException("Could not confirm the previous setting. Try saving again.");
        }
        throw new IllegalStateException("Your changes are still here. Try saving again or cancel to keep the previous settings.");
    }

    private static boolean write(SharedPreferences prefs, String key, Object value) {
        try {
            SharedPreferences.Editor edit = prefs.edit();
            if (value == null) edit.remove(key);
            else if (value instanceof Integer) edit.putInt(key, (Integer) value);
            else edit.putString(key, (String) value);
            return edit.commit();
        } catch (RuntimeException failure) {
            return false;
        }
    }
}
