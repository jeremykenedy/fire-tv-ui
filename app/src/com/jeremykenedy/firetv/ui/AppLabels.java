package com.jeremykenedy.firetv.ui;

import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

public final class AppLabels {
    private AppLabels() {}

    public static String cachePrefix(String label) {
        return "default_" + Integer.toHexString(label.hashCode()) + "_";
    }

    public static CharSequence load(ResolveInfo entry, PackageManager manager) {
        return label(entry.loadLabel(manager), entry.activityInfo, manager);
    }

    static String label(CharSequence title, ActivityInfo activity, PackageManager manager) {
        if (visible(title)) return title.toString();
        CharSequence name = activity.applicationInfo.loadLabel(manager);
        return visible(name) ? name.toString() : activity.packageName;
    }

    private static boolean visible(CharSequence text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)
                    && Character.getType(c) != Character.FORMAT && !Character.isISOControl(c)) return true;
        }
        return false;
    }
}
