package com.jeremykenedy.firetv.ui;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.provider.Settings;
import android.widget.Toast;

/** Avoids Fire OS's Settings trampoline through the Amazon home screen. */
public final class SystemSettings {
    private SystemSettings() {
    }

    private static boolean compactQuickPanel() {
        Context home = HomePresentation.current();
        if (home == null) return false;
        Configuration screen = home.getResources().getConfiguration();
        // Reserve room below the three rows for the divider and full date.
        return screen.screenHeightDp < 332 + 84 * (screen.fontScale - 1f);
    }

    public static int quickIconSize() {
        return compactQuickPanel() ? 40 : 52;
    }

    public static int quickPadding() {
        return compactQuickPanel() ? 8 : 20;
    }

    public static int quickRowGap() {
        return compactQuickPanel() ? 3 : 12;
    }

    public static float quickPanelWidth(Context context) {
        Configuration screen = context.getResources().getConfiguration();
        // Three labels share each row after outer padding and the gaps between tiles.
        float preferred = 96f + 3 * 92f * Math.max(1f, screen.fontScale);
        return screen.screenWidthDp > 32 ? Math.min(preferred, screen.screenWidthDp - 32f) : preferred;
    }

    public static float quickTileWidth(boolean wide) {
        Context home = HomePresentation.current();
        float width = home == null ? 372f : quickPanelWidth(home);
        return (width - 80f) / (wide ? 2 : 3);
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
