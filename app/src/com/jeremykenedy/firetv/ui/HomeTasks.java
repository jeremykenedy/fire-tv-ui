package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import java.lang.ref.WeakReference;

/** Android can put an explicit Home launch in a separate task despite singleTask. */
public final class HomeTasks {
    private static WeakReference<Activity> owner = new WeakReference<>(null);

    private HomeTasks() {}

    public static void created(Activity home) {
        Activity previous = owner.get();
        owner = new WeakReference<>(home);
        if (previous == null || previous.isFinishing() || previous.isDestroyed()
                || previous.isChangingConfigurations() || previous.getTaskId() == home.getTaskId()) return;
        if (previous.getWindowManager().getDefaultDisplay().getDisplayId()
                == home.getWindowManager().getDefaultDisplay().getDisplayId()) {
            previous.finish();
        }
    }

    public static boolean release(Activity home) {
        if (owner.get() != home) return false;
        owner.clear();
        return true;
    }
}
