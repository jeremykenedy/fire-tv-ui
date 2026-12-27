package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public final class HomeDiscoveryTest {
    static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    static Intent query(String category) {
        return new Intent(Intent.ACTION_MAIN).addCategory(category);
    }

    static void finish() throws Exception {
        Field current = HomeDiscovery.class.getDeclaredField("current"); current.setAccessible(true);
        Object run = current.get(null);
        if (run == null) return;
        Field worker = run.getClass().getDeclaredField("worker"); worker.setAccessible(true);
        Thread thread = (Thread) worker.get(run);
        thread.join(1500);
        check(!thread.isAlive(), "Discovery worker did not finish");
    }

    public static void main(String[] args) throws Exception {
        PackageManager manager = new PackageManager();
        HomeDiscovery.start(new Activity(manager));
        finish();
        check(manager.queries.get() == 2 && manager.labels.get() == 2, "Did not discover and warm labels early");
        List<ResolveInfo> tv = HomeDiscovery.query(manager, query(Intent.CATEGORY_LEANBACK_LAUNCHER), 0);
        List<ResolveInfo> apps = HomeDiscovery.query(manager, query(Intent.CATEGORY_LAUNCHER), 0);
        check(manager.queries.get() == 2 && tv.size() == 1 && apps.size() == 1, "Repeated early package queries");
        check(HomeDiscovery.label(tv.get(0), manager).toString().equals("old"), "Lost warmed label");
        check(manager.labels.get() == 2, "Warmed label loaded twice");
        manager.name = "new";
        check(HomeDiscovery.label(tv.get(0), manager).toString().equals("new"), "Warmed label was not one use");
        HomeDiscovery.query(manager, query(Intent.CATEGORY_LEANBACK_LAUNCHER), 0);
        check(manager.queries.get() == 3, "Second discovery reused old package results");
        check(HomeDiscovery.label(apps.get(0), manager).toString().equals("new"), "Second pass retained old labels");
        HomeDiscovery.start(new Activity(manager));
        finish();
        HomeDiscovery.invalidate();
        manager.name = "after-install";
        ResolveInfo fresh = HomeDiscovery.query(manager, query(Intent.CATEGORY_LEANBACK_LAUNCHER), 0).get(0);
        check(HomeDiscovery.label(fresh, manager).toString().equals("after-install"), "Package invalidation retained old label");
        HomeDiscovery.start(new Activity(manager)); finish();
        int before = manager.queries.get();
        HomeDiscovery.query(manager, query(Intent.CATEGORY_LEANBACK_LAUNCHER), 1);
        check(manager.queries.get() == before + 1, "Changed query flags consumed incompatible results");
        PackageManager other = new PackageManager();
        HomeDiscovery.query(other, query(Intent.CATEGORY_LEANBACK_LAUNCHER), 0);
        check(other.queries.get() == 1, "Shared discovery with another package manager");
        manager.entered = new CountDownLatch(1);
        manager.blocked = new CountDownLatch(1);
        HomeDiscovery.start(new Activity(manager));
        check(manager.entered.await(1, java.util.concurrent.TimeUnit.SECONDS), "Worker did not start");
        long start = System.nanoTime();
        HomeDiscovery.query(manager, query(Intent.CATEGORY_LEANBACK_LAUNCHER), 0);
        check((System.nanoTime() - start) / 1000000 < 250, "Waited for blocked discovery instead of falling back");
        HomeDiscovery.invalidate();
        manager.name = "latest";
        manager.blocked.countDown();
        HomeDiscovery.start(new Activity(manager)); finish();
        ResolveInfo latest = HomeDiscovery.query(manager, query(Intent.CATEGORY_LEANBACK_LAUNCHER), 0).get(0);
        check(HomeDiscovery.label(latest, manager).toString().equals("latest"), "Obsolete worker replaced the current discovery");
        HomeDiscovery.invalidate();
        System.out.println("Early discovery warms one pass, falls back promptly and discards changed package data.");
    }
}
