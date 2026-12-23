package com.jeremykenedy.firetv.ui;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.widget.Toast;

/** Avoids Fire OS's Settings trampoline through the Amazon home screen. */
public final class SystemSettings {
    private SystemSettings() {
    }

    public static void open(Context context) {
        open(context, new Intent(Settings.ACTION_SETTINGS));
    }

    public static void open(Context context, Intent target) {
        open(context, target, Settings.ACTION_SETTINGS.equals(target.getAction())
                ? null : new Intent(Settings.ACTION_SETTINGS));
    }

    public static void open(Context context, Intent target, Intent fallback) {
        if (!launch(context, target) && (fallback == null || !launch(context, fallback))) {
            Toast.makeText(context, "Shortcut unavailable on this TV.", Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean launch(Context context, Intent intent) {
        if (Settings.ACTION_SETTINGS.equals(intent.getAction()) && fireTvSettings(context)) return true;
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            return false;
        }
    }

    private static boolean fireTvSettings(Context context) {
        ComponentName settings = new ComponentName("com.amazon.tv.launcher",
                "com.amazon.tv.launcher.ui.MainSettingsActivity");
        try {
            ActivityInfo activity = context.getPackageManager().getActivityInfo(settings, 0);
            if (activity.exported && activity.enabled && activity.applicationInfo.enabled
                    && (activity.permission == null || context.checkSelfPermission(activity.permission)
                        == PackageManager.PERMISSION_GRANTED)) {
                context.startActivity(new Intent().setComponent(settings).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return true;
            }
        } catch (PackageManager.NameNotFoundException | ActivityNotFoundException | SecurityException unavailable) {
            // Other TV platforms use the standard Settings action.
        }
        return false;
    }
}
