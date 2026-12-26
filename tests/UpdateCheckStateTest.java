package com.jeremykenedy.firetv.ui;

import java.io.File;
import java.nio.file.Files;
import java.lang.reflect.*;
import java.util.*;
import org.json.JSONObject;

public final class UpdateCheckStateTest {
    static Class<?> row;
    static Object get(Object target, String name) throws Exception {
        Field field = row.getDeclaredField(name); field.setAccessible(true); return field.get(target);
    }
    static void set(Object target, String name, Object value) throws Exception {
        Field field = row.getDeclaredField(name); field.setAccessible(true); field.set(target, value);
    }
    static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    static void cleared(Object target) throws Exception {
        for (String key : new String[]{"published", "publishedCode", "publishedAppVersion", "blockedTag"})
            check(get(target, key) == null, "Stale " + key);
        check(Boolean.TRUE.equals(get(target, "checking")), "Missing checking state");
        check(Boolean.FALSE.equals(get(target, "checked")) && Boolean.FALSE.equals(get(target, "staged")), "Stale completion state");
        check(get(target, "message").equals("Checking published release..."), "Stale message");
        check(get(target, "sourceRepo").equals("jeremykenedy/example"), "Source changed");
    }
    public static void main(String[] args) throws Exception {
        File cache = new File(args[0], "test-cache");
        check(cache.mkdir(), "Missing test cache");
        File old = new File(cache, "screensaver-123.apk");
        Files.write(old.toPath(), new byte[]{1, 2, 3});
        long installed = old.lastModified();
        check(old.setLastModified(installed - 60000), "Could not date previous installer");
        File current = new File(cache, "screensaver-456.apk");
        File other = new File(cache, "other.apk");
        File folder = new File(cache, "screensaver-folder.apk");
        check(current.createNewFile() && other.createNewFile() && folder.mkdir(), "Missing cache fixtures");
        check(other.setLastModified(installed - 60000) && folder.setLastModified(installed - 60000), "Fixture dates");
        check(PackageFileProvider.removeOldInstallers(cache, installed) == 3 && !old.exists(), "Old APK retained");
        check(current.exists() && other.exists() && folder.exists(), "Unrelated or active download removed");
        check(PackageFileProvider.removeOldInstallers(cache, installed) == 0, "Counted old APK twice");
        for (String failure : new String[]{UpdatesActivity.installFailure("Example", 6, 0),
                UpdatesActivity.installFailure("Example", 0, -4)}) {
            check(failure.contains("Example") && failure.contains("storage") && failure.contains("Update All"), failure);
        }
        check(!UpdatesActivity.installFailure("Example", 0, 0).contains("storage"), "Cancellation claimed low space");
        row = Class.forName("com.jeremykenedy.firetv.ui.UpdatesActivity$Row");
        Constructor<?> constructor = row.getDeclaredConstructor(String.class, String.class, ScreensaverCatalog.Entry.class);
        constructor.setAccessible(true);
        ScreensaverCatalog.Entry release = new ScreensaverCatalog.Entry(new JSONObject()
                .put("name", "Example").put("package", "example.app").put("repo", "jeremykenedy/example")
                .put("url", "https://github.com/jeremykenedy/example/releases/download/v1.2.3/example.apk")
                .put("sha256", String.join("", Collections.nCopies(64, "a"))).put("tag", "v1.2.3").put("dream", "").put("bytes", 100));
        List<Object> rows = new ArrayList<>();
        for (String message : new String[]{"Checked release (cached)", "Matches checked release", "Check unavailable: previous failure"}) {
            Object target = constructor.newInstance(message, "example.app", null);
            set(target, "published", message.startsWith("Check unavailable") ? null : release);
            set(target, "publishedCode", 123L); set(target, "publishedAppVersion", "1.2.3");
            set(target, "staged", true); set(target, "checked", true);
            set(target, "message", message); set(target, "sourceRepo", "jeremykenedy/example"); rows.add(target);
        }
        set(rows.get(2), "blockedTag", "v1.2.3");
        Method next = UpdatesActivity.class.getDeclaredMethod("nextUpdate", List.class, int.class);
        next.setAccessible(true);
        check(next.invoke(null, rows, -1) == null, "No available update should leave focus in place");
        for (Object item : rows) set(item, "canInstall", true);
        check(next.invoke(null, rows, -1) == rows.get(0), "Start at the first update");
        check(next.invoke(null, rows, 0) == rows.get(1), "Move to the next update");
        check(next.invoke(null, rows, 1) == rows.get(0), "Skip blocked releases and wrap");
        Method queue = UpdatesActivity.class.getDeclaredMethod("installationOrder", List.class, String.class);
        queue.setAccessible(true);
        Object launcher = constructor.newInstance("Fire TV UI", "ui.app", null);
        set(launcher, "checked", true); set(launcher, "canInstall", true);
        set(launcher, "published", release); set(launcher, "sourceRepo", "jeremykenedy/fire-tv-ui");
        set(rows.get(2), "published", release);
        List<Object> batch = Arrays.asList(launcher, rows.get(1), rows.get(2), rows.get(0));
        check(queue.invoke(null, batch, "ui.app").equals(Arrays.asList(rows.get(1), rows.get(0), launcher)),
                "Blocked release included or launcher did not go last");
        Method review = UpdatesActivity.class.getDeclaredMethod("updateReview", List.class, long.class);
        review.setAccessible(true);
        Object ready = queue.invoke(null, batch, "ui.app");
        String mixedReview = (String) review.invoke(null, ready, 150L);
        check(mixedReview.contains("Download 100 B") && mixedReview.contains("150 B free")
                && mixedReview.contains("sent by computer") && !mixedReview.contains("Free up space"), mixedReview);
        String low = (String) review.invoke(null, Collections.singletonList(launcher), 99L);
        check(low.contains("Free up space for Fire TV UI"), low);
        String local = (String) review.invoke(null, Collections.singletonList(rows.get(1)), 0L);
        check(local.contains("Download 0 B") && local.contains("Free space unknown"), local);
        set(rows.get(1), "checking", true); set(rows.get(0), "canInstall", false);
        check(queue.invoke(null, batch, "ui.app").equals(Collections.singletonList(launcher)),
                "Current or in-progress rows were queued");
        set(rows.get(1), "checking", false); set(rows.get(0), "canInstall", true);
        set(rows.get(2), "published", null);
        Method failed = UpdatesActivity.class.getDeclaredMethod("failedChecks", List.class);
        failed.setAccessible(true);
        Object offline = constructor.newInstance("Offline", "example.offline", null);
        Object timeout = constructor.newInstance("Timeout", "example.timeout", null);
        Object limited = constructor.newInstance("Paused", "example.limited", null);
        Object unchecked = constructor.newInstance("Unchecked", "example.unchecked", null);
        for (Object app : Arrays.asList(offline, timeout, limited, unchecked)) {
            set(app, "sourceRepo", "example/project");
            set(app, "checked", app != unchecked);
        }
        set(limited, "limited", true);
        List<Object> mixedRows = new ArrayList<>(rows);
        mixedRows.addAll(Arrays.asList(offline, limited, unchecked, timeout));
        List<?> retries = (List<?>) failed.invoke(null, mixedRows);
        check(retries.equals(Arrays.asList(offline, timeout)), "Retry must skip successes, blocked, paused and unchecked apps");
        set(offline, "checking", true);
        check(failed.invoke(null, mixedRows).equals(Collections.singletonList(timeout)), "Duplicate retry included");
        check(retries.size() == 2, "Progress changed the running retry list");
        Method reset = UpdatesActivity.class.getDeclaredMethod("resetCheck", List.class, row); reset.setAccessible(true);
        reset.invoke(null, rows, rows.get(2)); cleared(rows.get(2));
        check(next.invoke(null, rows, 1) == rows.get(0), "Skip an app being checked again");
        check(get(rows.get(0), "published") == release && get(rows.get(0), "message").equals("Checked release (cached)")
                && Boolean.TRUE.equals(get(rows.get(0), "checked")) && Boolean.FALSE.equals(get(rows.get(0), "checking")), "Retry changed another cached row");
        check(get(rows.get(1), "publishedCode").equals(123L) && get(rows.get(1), "publishedAppVersion").equals("1.2.3")
                && Boolean.TRUE.equals(get(rows.get(1), "staged")) && get(rows.get(1), "message").equals("Matches checked release"), "Retry changed another matched row");
        Object system = constructor.newInstance("Colors", "android.colors", null);
        rows.add(system);
        set(rows.get(0), "limited", true);
        check(reset.invoke(null, rows, null).equals(3), "A system app was counted as a network request");
        check(get(system, "checking").equals(false), "No-source row changed to Checking");
        rows.remove(system);
        check(next.invoke(null, rows, -1) == null, "A new scan must clear old install actions");
        check(get(rows.get(0), "limited").equals(false), "Retry retained a rate limit");
        check(UpdatesActivity.summary(1, 0, 0, 1, 0, false).equals("No updates found in completed checks. 1 app has no source."),
                "An unsupported app should not prompt a retry");
        check(UpdatesActivity.summary(2, 1, 1, 0, 0, true).contains("GitHub paused requests"), "Missing rate limit notice");
        check(UpdatesActivity.summary(2, 0, 2, 0, 0, false).startsWith("No checks completed."), "Offline scan reported success");
        String blocked = UpdatesActivity.summary(41, 0, 0, 3, 2, false);
        check(blocked.contains("2 releases blocked") && !blocked.contains("Retry") && !blocked.contains("unavailable"),
                "A blocked release looked like a failed connection");
        String mixed = UpdatesActivity.summary(3, 1, 1, 0, 1, false);
        check(mixed.contains("1 release blocked") && mixed.contains("1 check unavailable") && mixed.contains("Retry"),
                "Network failures were hidden by a blocked release");
        check(UpdatesActivity.failureMessage(new java.net.UnknownHostException()).contains("Retry check"), "No connection recovery");
        check(UpdatesActivity.failureMessage(new IllegalStateException("Checksum mismatch")).contains("Checksum mismatch"),
                "Release verification failures must remain visible");
        for (Object target : rows) cleared(target);
        System.out.println("Actual update check state clears stale results and preserves other retry rows.");
    }
}
