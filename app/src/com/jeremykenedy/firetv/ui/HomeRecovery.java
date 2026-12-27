package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;

public final class HomeRecovery {
    private static WeakReference<Activity> starting = new WeakReference<>(null);
    private static boolean installed;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static Runnable stable;

    private HomeRecovery() {}

    static SharedPreferences state(Context context) {
        return context.getSharedPreferences("home_recovery", Context.MODE_PRIVATE);
    }

    public static void started(final Activity activity) {
        if (stable != null) handler.removeCallbacks(stable);
        stable = null;
        try {
            long version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionCode;
            HomeRecoveryState.prepare(state(activity), version);
            starting = new WeakReference<>(HomeRecoveryState.needed(state(activity)) ? null : activity);
            if (installed) return;
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            if (previous == null) return;
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override public void uncaughtException(Thread thread, Throwable failure) {
                    try {
                        Activity home = starting.get();
                        if (home != null && thread == Looper.getMainLooper().getThread()) {
                            HomeRecoveryState.failed(state(home));
                        }
                    } catch (RuntimeException unavailable) {
                        android.util.Log.w("FireTvRecovery", "Could not record the Home startup failure.");
                    } finally {
                        previous.uncaughtException(thread, failure);
                    }
                }
            });
            installed = true;
        } catch (Exception unavailable) {
            android.util.Log.w("FireTvRecovery", "Home recovery status is unavailable.");
        }
    }

    public static boolean redirect(Activity activity) {
        if (!HomeRecoveryState.needed(state(activity))) return false;
        starting.clear();
        activity.startActivity(new Intent(activity, HomeRecoveryActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        activity.finish();
        return true;
    }

    public static void focused(final Activity activity) {
        if (starting.get() != activity || stable != null) return;
        stable = new Runnable() {
            @Override public void run() {
                stable = null;
                if (starting.get() != activity || !activity.hasWindowFocus()
                        || activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    HomeRecoveryState.retry(state(activity));
                } catch (IllegalStateException unavailable) {
                    android.util.Log.w("FireTvRecovery", "Could not clear Home recovery status.");
                }
                starting.clear();
            }
        };
        handler.postDelayed(stable, 8000);
    }

    public static void paused(Activity activity) {
        if (starting.get() != activity) return;
        starting.clear();
        if (stable != null) handler.removeCallbacks(stable);
        stable = null;
    }

    static void openHome(Activity activity) {
        activity.startActivity(new Intent().setClassName(activity.getPackageName(),
                activity.getPackageName() + ".MainActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        activity.finish();
    }
}
