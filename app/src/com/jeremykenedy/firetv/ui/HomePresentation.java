package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import java.lang.ref.WeakReference;

/** Keeps ordinary Home delivery from rebuilding an already visible launcher. */
public final class HomePresentation {
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static WeakReference<Activity> pausedPopup = new WeakReference<>(null);
    private static WeakReference<Activity> focused = new WeakReference<>(null);

    private HomePresentation() {}

    static Activity current() {
        return resumed.get();
    }

    public static void focused(Activity activity) {
        focused = new WeakReference<>(activity);
    }

    public static void resumed(Activity activity) {
        resumed = new WeakReference<>(activity);
        if (activity.hasWindowFocus()) focused(activity);
        pausedPopup.clear();
    }

    public static void paused(Activity activity) {
        if (resumed.get() == activity) {
            // Android pauses the current activity before delivering a Home intent.
            pausedPopup = new WeakReference<>(activity.hasWindowFocus() ? null : activity);
            resumed.clear();
        }
    }

    public static void closeTransientWindow(Activity activity) {
        // A replacement window waiting for its first focus is not a popup.
        if (focused.get() != activity) return;
        // The pinned launcher has composition-local popup state. Retain its reset
        // only for a popup owning focus; normal Home and app returns keep the scene.
        if (pausedPopup.get() == activity
                || (resumed.get() == activity && !activity.hasWindowFocus())) {
            // Recreation is asynchronous. Consume this popup before another Home or pause arrives.
            focused.clear();
            pausedPopup.clear();
            activity.recreate();
        }
    }
}
