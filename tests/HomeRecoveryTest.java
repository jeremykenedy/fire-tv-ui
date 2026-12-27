package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Handler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public final class HomeRecoveryTest {
    static final class Preferences {
        final Map<String, Object> values = new HashMap<>();
        int failures;
        final SharedPreferences prefs = (SharedPreferences) Proxy.newProxyInstance(
                SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getAll": return new HashMap<>(values);
                        case "contains": return values.containsKey(args[0]);
                        case "getInt": case "getLong": case "getString": case "getBoolean":
                            return values.getOrDefault(args[0], args[1]);
                        case "edit":
                            final Map<String, Object> pending = new HashMap<>();
                            return Proxy.newProxyInstance(SharedPreferences.Editor.class.getClassLoader(),
                                    new Class<?>[]{SharedPreferences.Editor.class}, (editor, operation, input) -> {
                                        if (operation.getName().startsWith("put")) {pending.put((String) input[0], input[1]); return editor;}
                                        if (operation.getName().equals("remove")) {pending.put((String) input[0], null); return editor;}
                                        if (operation.getName().equals("commit")) {
                                            pending.forEach((key, value) -> {if (value == null) values.remove(key); else values.put(key, value);});
                                            return failures-- <= 0;
                                        }
                                        throw new AssertionError(operation.getName());
                                    });
                        default: throw new AssertionError(method.getName());
                    }
                });
    }

    static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Preferences launcher = new Preferences(), saved = new Preferences();
        launcher.values.put("home_layout", "wall");
        launcher.values.put("wall_columns", 10);
        launcher.values.put("display_order", "one,two,three");
        launcher.values.put("folders", "personal folder data");
        launcher.values.put("app_visibility", "personal icons");
        launcher.values.put("custom_wallpaper_uri", "content://photo");
        Map<String, Object> original = new HashMap<>(launcher.values);
        HomeRecoveryState.prepare(saved.prefs, 330);
        check(!HomeRecoveryState.needed(saved.prefs), "New installation requested recovery");
        HomeRecoveryState.failed(saved.prefs);
        check(!HomeRecoveryState.needed(saved.prefs), "Single failure requested recovery");
        HomeRecoveryState.failed(saved.prefs);
        check(HomeRecoveryState.needed(saved.prefs), "Repeated failures did not request recovery");
        HomeRecoveryState.classic(launcher.prefs, saved.prefs);
        Map<String, Object> classic = new HashMap<>(original); classic.put("home_layout", "classic");
        check(launcher.values.equals(classic), "Classic replaced unrelated personal settings");
        check(HomeRecoveryState.previous(saved.prefs).equals("wall") && !HomeRecoveryState.needed(saved.prefs), "Previous layout or retry missing");
        HomeRecoveryState.classic(launcher.prefs, saved.prefs);
        check(HomeRecoveryState.previous(saved.prefs).equals("wall"), "Repeated Classic lost previous layout");
        HomeRecoveryState.restore(launcher.prefs, saved.prefs);
        check(original.equals(launcher.values), "Restore did not return the exact layout");
        HomeRecoveryState.failed(saved.prefs); HomeRecoveryState.failed(saved.prefs);
        HomeRecoveryState.prepare(saved.prefs, 331);
        check(!HomeRecoveryState.needed(saved.prefs) && HomeRecoveryState.previous(saved.prefs).equals("wall"), "Upgrade lost previous layout or retained crash loop");
        launcher.failures = 1;
        try { HomeRecoveryState.classic(launcher.prefs, saved.prefs); throw new AssertionError("Failed write claimed success"); }
        catch (IllegalStateException expected) { check(launcher.values.equals(original), "Failed Classic changed the layout in memory"); }
        saved.failures = 1;
        try { HomeRecoveryState.classic(launcher.prefs, saved.prefs); throw new AssertionError("Failed previous layout write claimed success"); }
        catch (IllegalStateException expected) { check(launcher.values.equals(original), "Changed layout without preserving previous"); }
        Thread.UncaughtExceptionHandler originalHandler = Thread.getDefaultUncaughtExceptionHandler();
        final int[] delegated = {0};
        Thread.setDefaultUncaughtExceptionHandler((thread, failure) -> delegated[0]++);
        try {
            Activity home = new Activity(saved.prefs);
            HomeRecovery.started(home);
            Thread.UncaughtExceptionHandler handler = Thread.getDefaultUncaughtExceptionHandler();
            handler.uncaughtException(Thread.currentThread(), new RuntimeException("first"));
            HomeRecovery.started(new Activity(saved.prefs));
            handler.uncaughtException(Thread.currentThread(), new RuntimeException("second"));
            Activity next = new Activity(saved.prefs);
            HomeRecovery.started(next);
            check(HomeRecovery.redirect(next) && next.launches == 1 && next.finished, "Crash loop did not reach recovery");
            HomeRecoveryState.retry(saved.prefs);
            home = new Activity(saved.prefs);
            HomeRecovery.started(home);
            check(!HomeRecovery.redirect(home), "Explicit retry returned to recovery");
            HomeRecovery.focused(home);
            Handler.runAll();
            handler.uncaughtException(Thread.currentThread(), new RuntimeException("later"));
            check(!HomeRecoveryState.needed(saved.prefs) && saved.prefs.getInt("startup_failures", -1) == 0, "Stable Home crash counted as startup failure");
            home = new Activity(saved.prefs);
            HomeRecovery.started(home);
            HomeRecovery.focused(home);
            HomeRecovery.paused(home);
            Handler.runAll();
            handler.uncaughtException(Thread.currentThread(), new RuntimeException("paused"));
            HomeRecovery.started(new Activity(saved.prefs));
            handler.uncaughtException(new Thread("worker"), new RuntimeException("background"));
            check(saved.prefs.getInt("startup_failures", -1) == 0, "Paused or background work counted as startup failure");
            check(delegated[0] == 5, "Default crash handler lost an exception");
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(originalHandler);
        }
        System.out.println("Recovery preserves personal settings, restores the previous layout and counts only startup crashes.");
    }
}
