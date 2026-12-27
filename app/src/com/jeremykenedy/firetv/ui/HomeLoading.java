package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;

/** A temporary decoration, never a gate on composition, input or focus. */
public final class HomeLoading implements Runnable {
    private static HomeLoading pending;
    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private LoaderView view;
    private final Runnable timeout = new Runnable() {
        @Override public void run() { if (pending == HomeLoading.this) ready(); }
    };

    private HomeLoading(Activity activity) { this.activity = activity; }

    public static void begin(Activity activity) {
        ready();
        SharedPreferences prefs = DeviceSettings.prefs(activity);
        if (LoaderOptions.read(prefs, LoaderOptions.DESIGN) == LoaderOptions.OFF) return;
        pending = new HomeLoading(activity);
        pending.main.postDelayed(pending, LoaderOptions.delay(prefs));
    }

    @Override public void run() {
        if (pending != this || activity.isFinishing() || activity.isDestroyed()) return;
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView();
        if (root.getWidth() == 0) {
            root.postOnAnimation(this);
            return;
        }
        LoaderOptions options = new LoaderOptions(DeviceSettings.prefs(activity));
        view = new LoaderView(activity, options);
        int size = Math.min(root.getHeight() / 2, Math.round(options.size() * activity.getResources().getDisplayMetrics().density));
        int margin = Math.min(size / 2, root.getHeight() / 12);
        int place = options.values[LoaderOptions.POSITION];
        int x = place == 3 ? margin : place == 4 ? root.getWidth() - margin - size : (root.getWidth() - size) / 2;
        int y = place == 0 ? (root.getHeight() - size) / 2 : place == 1 ? margin : root.getHeight() - size - margin;
        view.layout(x, y, x + size, y + size);
        root.getOverlay().add(view);
        main.postDelayed(timeout, 6000);
        if (options.design() == LoaderOptions.CUSTOM) {
            final LoaderView target = view;
            LoaderImage.load(activity, null, null, image -> {
                if (pending == this && image != null) target.custom(image);
            });
        }
    }

    public static void ready() {
        final HomeLoading job = pending;
        if (job == null) return;
        pending = null;
        job.main.removeCallbacks(job);
        job.main.removeCallbacks(job.timeout);
        if (job.view != null) {
            job.view.setVisibility(android.view.View.INVISIBLE);
            job.main.post(() -> ((ViewGroup) job.activity.getWindow().getDecorView()).getOverlay().remove(job.view));
        }
    }

    public static void paused(Activity activity) {
        HomeDiscovery.invalidate();
        if (pending != null && pending.activity == activity) ready();
    }
}
