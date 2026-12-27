package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class HomeDiscovery {
    private static final String[] CATEGORIES = {
            Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER
    };
    private static Run current;

    private static final class Run {
        final PackageManager manager;
        final boolean[] consumed = new boolean[2];
        final List<List<ResolveInfo>> results = new ArrayList<>();
        final IdentityHashMap<ResolveInfo, CharSequence> labels = new IdentityHashMap<>();
        final IdentityHashMap<ResolveInfo, Boolean> claimed = new IdentityHashMap<>();
        Thread worker;
        boolean ready;

        Run(PackageManager manager) { this.manager = manager; }
    }

    private HomeDiscovery() {}

    public static synchronized void start(Activity activity) {
        invalidate();
        final Run run = new Run(activity.getPackageManager());
        current = run;
        run.worker = new Thread(new Runnable() {
            @Override public void run() { discover(run); }
        }, "home-app-discovery");
        run.worker.setPriority(Thread.MIN_PRIORITY);
        run.worker.setDaemon(true);
        run.worker.start();
    }

    public static synchronized void invalidate() {
        if (current != null && current.worker != null) current.worker.interrupt();
        current = null;
    }

    private static void discover(Run run) {
        try {
            List<List<ResolveInfo>> found = new ArrayList<>();
            for (String category : CATEGORIES) {
                if (!active(run)) return;
                List<ResolveInfo> entries = run.manager.queryIntentActivities(
                        new Intent(Intent.ACTION_MAIN).addCategory(category), 0);
                found.add(new ArrayList<>(entries));
            }
            synchronized (HomeDiscovery.class) {
                if (current != run) return;
                run.results.addAll(found);
                run.ready = true;
            }
            IdentityHashMap<ResolveInfo, Boolean> seen = new IdentityHashMap<>();
            for (List<ResolveInfo> entries : found) {
                for (ResolveInfo entry : entries) {
                    if (!active(run)) return;
                    if (seen.put(entry, Boolean.TRUE) != null) continue;
                    try {
                        CharSequence label = AppLabels.load(entry, run.manager);
                        synchronized (HomeDiscovery.class) {
                            if (current != run) return;
                            run.labels.put(entry, label);
                        }
                    } catch (RuntimeException unavailable) {
                        // The normal label loader retries when this app is used.
                    }
                }
            }
        } catch (RuntimeException unavailable) {
            synchronized (HomeDiscovery.class) {
                if (current == run) current = null;
            }
        }
    }

    private static synchronized boolean active(Run run) {
        return current == run && !Thread.currentThread().isInterrupted();
    }

    public static List<ResolveInfo> query(PackageManager manager, Intent intent, int flags) {
        synchronized (HomeDiscovery.class) {
            Run run = current;
            int category = category(intent, flags);
            if (run != null && run.manager == manager && category >= 0) {
                if (run.consumed[category]) {
                    invalidate();
                } else {
                    run.consumed[category] = true;
                    if (run.ready) {
                        List<ResolveInfo> result = new ArrayList<>(run.results.get(category));
                        for (ResolveInfo entry : result) run.claimed.put(entry, Boolean.TRUE);
                        return result;
                    }
                }
            }
        }
        return manager.queryIntentActivities(intent, flags);
    }

    public static CharSequence label(ResolveInfo entry, PackageManager manager) {
        synchronized (HomeDiscovery.class) {
            Run run = current;
            if (run != null && run.manager == manager && run.claimed.remove(entry) != null) {
                CharSequence label = run.labels.remove(entry);
                if (label != null) return label;
            }
        }
        return AppLabels.load(entry, manager);
    }

    private static int category(Intent intent, int flags) {
        if (flags != 0 || intent == null || !Intent.ACTION_MAIN.equals(intent.getAction())
                || intent.getPackage() != null || intent.getComponent() != null
                || intent.getData() != null || intent.getType() != null) return -1;
        Set<String> categories = intent.getCategories();
        if (categories == null || categories.size() != 1) return -1;
        for (int i = 0; i < CATEGORIES.length; i++) if (categories.contains(CATEGORIES[i])) return i;
        return -1;
    }
}
