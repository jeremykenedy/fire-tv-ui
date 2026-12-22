package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.SharedPreferences;

public final class ListingsPermission {
    private static final String PROMPTED = "tv_listings_prompted";

    private ListingsPermission() {}

    public static boolean shouldRequest(Activity activity, boolean granted) {
        SharedPreferences preferences = activity.getPreferences(Activity.MODE_PRIVATE);
        if (preferences.getBoolean(PROMPTED, false)) return false;

        // Older versions may already have asked. Android still owns the grant.
        preferences.edit().putBoolean(PROMPTED, true).apply();
        return !granted && !activity.shouldShowRequestPermissionRationale(
                "android.permission.READ_TV_LISTINGS");
    }
}
