package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.KeyEvent;

/** Keeps the system Home fallback available when our launcher cannot open. */
public final class HomeKeyDispatch {
    private static final String TAG = "FireTvHomeKey";

    private HomeKeyDispatch() {
    }

    public static boolean dispatch(Context context, KeyEvent event, boolean enabled, Intent launch) {
        if (!enabled || event == null || event.getKeyCode() != KeyEvent.KEYCODE_HOME) {
            return false;
        }
        boolean released = event.getAction() == KeyEvent.ACTION_UP;
        if (released) Log.i(TAG, "Home up dispatch");
        try {
            if (launch == null) {
                launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
                if (launch == null) {
                    if (released) Log.w(TAG, "Home up unavailable");
                    return false;
                }
                launch.addCategory(Intent.CATEGORY_HOME);
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            }
            if (!released) return true;
            context.startActivity(launch);
            Log.i(TAG, "Home up launched");
            return true;
        } catch (Exception failed) {
            if (released) Log.w(TAG, "Home up launch failed");
            return false;
        }
    }
}
