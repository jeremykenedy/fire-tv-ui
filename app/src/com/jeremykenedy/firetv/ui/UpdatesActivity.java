package com.jeremykenedy.firetv.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageInstaller;
import android.content.pm.ResolveInfo;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.app.AlertDialog;
import java.io.File;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.json.JSONObject;

/** User-initiated stable release checks and normal Android replacement installs. */
public final class UpdatesActivity extends CardActivity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final ExecutorService iconWorker = Executors.newSingleThreadExecutor();
    private final List<Row> apps = new ArrayList<>();
    private LinearLayout rows;
    private TextView status;
    private String summaryPackage;
    private TextView check, updateAll, retryFailed, history;
    private final List<Row> remaining = new ArrayList<>();
    private int updateCount;
    private ProgressBar progress;
    private final List<View> primaryActions = new ArrayList<>();
    private Future<?> scan;
    private int scanId;
    private TextView iconStatus, iconAction;
    private boolean iconsBusy;
    private boolean updatesOnly;
    private boolean busy;
    private Row pending;
    private File installing;
    private long previousCode;

    private static final class Row {
        final String name;
        final String pkg;
        final ScreensaverCatalog.Entry bundled;
        ScreensaverCatalog.Entry published;
        String message = "Published release: not checked";
        boolean staged;
        String sourceRepo;
        String sourceAsset;
        boolean apkVersioned;
        Long publishedCode;
        String publishedAppVersion;
        boolean checked;
        boolean checking;
        boolean limited;
        String cachedAt;
        String blockedTag;
        boolean canInstall;
        TextView detail;
        TextView action;
        TextView verification;

        Row(String name, String pkg, ScreensaverCatalog.Entry bundled) {
            this.name = name;
            this.pkg = pkg;
            this.bundled = bundled;
            sourceRepo = bundled == null ? null : bundled.repo;
        }

        boolean installable() {
            return canInstall && !checking && blockedTag == null;
        }

        void copyResult(Row from) {
            checked = from.checked;
            published = from.published;
            publishedCode = from.publishedCode;
            publishedAppVersion = from.publishedAppVersion;
            message = from.message;
            limited = from.limited;
            cachedAt = from.cachedAt;
            blockedTag = from.blockedTag;
            staged = from.staged;
        }
    }

    public static void open(android.content.Context context) {
        context.startActivity(new Intent(context, UpdatesActivity.class));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Updates");
        status = text("Check all apps or just one. Press Menu to jump to an update or Right on an app for details.", 16, MUTED);
        card.addView(status);
        check = button("Check for updates", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (scan != null) stopScan();
                else checkUpdates(null);
            }
        });
        addButton(card, check);
        addNavigation(check, null);
        updateAll = button("Update All", new View.OnClickListener() {
            @Override public void onClick(View view) { confirmUpdates(); }
        });
        addButton(card, updateAll);
        addNavigation(updateAll, null);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setVisibility(View.INVISIBLE);
        card.addView(progress, new LinearLayout.LayoutParams(-1, dp(8)));
        rows = scrollBody();
        rows.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                revealFocusedRow();
            }
        });
        retryFailed = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (busy) return;
                check.requestFocus();
                checkUpdates(null, true);
            }
        });
        addButton(rows, retryFailed);
        addNavigation(retryFailed, null);
        history = button("What's new in Fire TV UI", new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(UpdatesActivity.this, LauncherHistoryActivity.class));
            }
        });
        addButton(rows, history);
        addNavigation(history, null);
        LinearLayout icons = actionRow();
        iconStatus = rowSummary(icons, "Shared icons");
        iconAction = button("Add missing icon files", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (iconsBusy) return;
                if (BundledIcons.hasAccess(UpdatesActivity.this)) refreshIcons();
                else allowIconAccess();
            }
        });
        icons.addView(iconAction, new LinearLayout.LayoutParams(0, -2, 5));
        addNavigation(iconAction, null);
        Row self = new Row("Fire TV UI", getPackageName(), null);
        self.sourceRepo = "jeremykenedy/fire-tv-ui";
        self.sourceAsset = "fire-tv-ui-{version}.apk";
        self.apkVersioned = true;
        apps.add(self);
        try {
            for (ScreensaverCatalog.Entry entry : ScreensaverCatalog.load(this)) {
                try {
                    getPackageManager().getPackageInfo(entry.pkg, 0);
                    apps.add(new Row(entry.name, entry.pkg, entry));
                } catch (PackageManager.NameNotFoundException absent) {
                    // This screen checks only apps already installed on the TV.
                }
            }
        } catch (Exception failed) {
            error(failed);
        }
        String[][] additional = {
            {"AT4K Launcher", "com.overdevs.at4k", "avadhesh18/at4k", "app-release.apk"},
            {"LTvLauncher", "com.leanbitlab.ltvL", "leanbitlab-org/LtvLauncher", "LTvLauncher-universal-release.apk"},
            {"Home Redirect", "com.jeremykenedy.firetv.homeredirect", "jeremykenedy/fire-tv-toolkit", "firetv-home-redirect.apk"},
            {"fire-iptv", "com.jeremykenedy.fireiptv", "jeremykenedy/fire-iptv", "fire-iptv.apk"},
            {"OwnTV", "tv.own.owntv", "ahXN00/OwnTV", "OwnTV-{tag}.apk"},
        };
        for (String[] source : additional) {
            try {
                getPackageManager().getPackageInfo(source[1], 0);
                Row app = new Row(source[0], source[1], null);
                app.sourceRepo = source[2];
                app.sourceAsset = source[3];
                app.apkVersioned = "com.jeremykenedy.firetv.homeredirect".equals(app.pkg);
                apps.add(app);
            } catch (PackageManager.NameNotFoundException absent) {
                // Only installed catalog apps appear in the update list.
            }
        }
        Set<String> known = new HashSet<>();
        for (Row app : apps) {
            known.add(app.pkg);
        }
        for (ResolveInfo dream : getPackageManager().queryIntentServices(
                new Intent("android.service.dreams.DreamService"), 0)) {
            if (dream.serviceInfo != null && known.add(dream.serviceInfo.packageName)) {
                Row app = new Row(String.valueOf(dream.loadLabel(getPackageManager())),
                        dream.serviceInfo.packageName, null);
                app.message = "No reviewed release source. Check this app's own publisher or TV system updates.";
                apps.add(app);
            }
        }
        boolean restored = false;
        Row individual = null;
        Object previous = getLastNonConfigurationInstance();
        if (previous instanceof Row[]) {
            for (Row saved : (Row[]) previous) {
                for (Row app : apps) {
                    if (app.pkg.equals(saved.pkg) && saved.sourceRepo.equals(app.sourceRepo)) {
                        app.copyResult(saved);
                        restored = true;
                        if (state != null && app.pkg.equals(state.getString("summaryPackage"))) individual = app;
                        break;
                    }
                }
            }
        }
        updatesOnly = restored && state != null && state.getBoolean("updatesOnly");
        render();
        if (restored) showSummary(individual);
        View target = check;
        if (state != null) {
            if (state.getBoolean("retryFailed") && retryFailed.getVisibility() == View.VISIBLE)
                target = retryFailed;
            if (state.getBoolean("updateAll") && updateAll.getVisibility() == View.VISIBLE) target = updateAll;
            if (state.getBoolean("history") && !updatesOnly) target = history;
            if (state.getBoolean("icons")) target = iconAction;
            for (Row app : apps) {
                if (app.pkg.equals(state.getString("package"))) {
                    target = state.getBoolean("details") && app.verification.getVisibility() == View.VISIBLE
                            ? app.verification : app.action;
                    break;
                }
            }
        }
        target.requestFocus();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putString("summaryPackage", summaryPackage);
        state.putBoolean("updatesOnly", updatesOnly);
        state.putBoolean("updateAll", updateAll.hasFocus());
        state.putBoolean("history", history.hasFocus());
        state.putBoolean("icons", iconAction.hasFocus());
        state.putBoolean("retryFailed", retryFailed.hasFocus());
        for (Row app : apps) {
            if (app.action.hasFocus() || app.verification.hasFocus()) {
                state.putString("package", app.pkg);
                state.putBoolean("details", app.verification.hasFocus());
                break;
            }
        }
        super.onSaveInstanceState(state);
    }

    @Override public Object onRetainNonConfigurationInstance() {
        // Keep completed checks in memory without retaining views or replaying requests.
        List<Row> results = new ArrayList<>();
        for (Row app : apps) {
            if (!app.checked || app.sourceRepo == null) continue;
            Row saved = new Row(app.name, app.pkg, app.bundled);
            saved.sourceRepo = app.sourceRepo;
            saved.copyResult(app);
            results.add(saved);
        }
        return results.isEmpty() ? null : results.toArray(new Row[0]);
    }

    private LinearLayout actionRow() {
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, dp(9), 0, dp(9));
        rows.addView(line, new LinearLayout.LayoutParams(-1, -2));
        return line;
    }

    private TextView rowSummary(LinearLayout line, String name) {
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(0, 0, dp(12), 0);
        info.addView(text(name, 20, INK));
        TextView detail = text("", 15, MUTED);
        info.addView(detail);
        line.addView(info, new LinearLayout.LayoutParams(0, -2, 5));
        return detail;
    }

    private void revealFocusedRow() {
        View row = rows.getFocusedChild();
        if (row == null) return;
        // Results can wrap after focus has moved. Keep the action visible even on very short screens.
        View viewport = (View) rows.getParent();
        View target = row.getHeight() <= viewport.getHeight() ? row : row.findFocus();
        if (target != null) target.requestRectangleOnScreen(new Rect(0, 0, target.getWidth(), target.getHeight()), true);
    }

    private static Row nextUpdate(List<Row> apps, int current) {
        for (int offset = 1; offset <= apps.size(); offset++) {
            Row app = apps.get((current + offset) % apps.size());
            if (app.installable()) return app;
        }
        return null;
    }

    private void jumpToUpdate() {
        if (busy && scan == null) return;
        int current = -1;
        for (int i = 0; i < apps.size(); i++) {
            Row app = apps.get(i);
            if (app.action.hasFocus() || app.verification.hasFocus()) {
                current = i;
                break;
            }
        }
        Row next = nextUpdate(apps, current);
        if (next == null || !next.action.requestFocus()) return;
        if (!busy && summaryPackage != null) showSummary(next);
        revealFocusedRow();
    }

    @Override public void onBackPressed() {
        if (updatesOnly) {
            updatesOnly = false;
            filterRows();
            return;
        }
        super.onBackPressed();
    }

    private void addNavigation(final View primary, final View details) {
        final int index = primaryActions.size();
        primaryActions.add(primary);
        // Android's geometric focus search can skip the primary action when rows wrap.
        View.OnKeyListener navigation = new View.OnKeyListener() {
            @Override public boolean onKey(View view, int code, KeyEvent event) {
                if (code == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                        || (primary == check && code == KeyEvent.KEYCODE_DPAD_LEFT)) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0
                            && !busy && nextUpdate(apps, -1) != null) {
                        updatesOnly = !updatesOnly;
                        filterRows();
                        if (updatesOnly) {
                            if (summaryPackage != null) showSummary(null);
                            nextUpdate(apps, -1).action.requestFocus();
                        }
                        revealFocusedRow();
                    }
                    return true;
                }
                if (code == KeyEvent.KEYCODE_MENU || (primary == check && code == KeyEvent.KEYCODE_DPAD_RIGHT)) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) jumpToUpdate();
                    return true;
                }
                if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
                View target = null;
                if (code == KeyEvent.KEYCODE_DPAD_LEFT) target = primary;
                else if (code == KeyEvent.KEYCODE_DPAD_RIGHT) target = details;
                else if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN) {
                    int step = code == KeyEvent.KEYCODE_DPAD_UP ? -1 : 1;
                    for (int next = index + step; next >= 0 && next < primaryActions.size(); next += step) {
                        if (primaryActions.get(next).isShown()) {
                            target = primaryActions.get(next);
                            break;
                        }
                    }
                } else return false;
                if (target != null && target.isShown() && target.requestFocus()) revealFocusedRow();
                return true;
            }
        };
        primary.setOnKeyListener(navigation);
        if (details != null) details.setOnKeyListener(navigation);
    }

    private void addRow(final Row app) {
        LinearLayout line = actionRow();
        app.detail = rowSummary(line, app.name);
        app.action = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (app.sourceRepo == null) {
                    new AlertDialog.Builder(UpdatesActivity.this).setTitle(app.name)
                            .setMessage(app.message).setPositiveButton("Close", null).show();
                    return;
                }
                if (app.checking || (busy && scan == null)) return;
                if (app.blockedTag != null) {
                    explainBlock(app);
                    return;
                }
                if (scan != null) stopScan();
                checkUpdates(app);
            }
        });
        line.addView(app.action, new LinearLayout.LayoutParams(0, -2, 3));
        app.verification = button("Release details", new View.OnClickListener() {
            @Override public void onClick(View view) {
                final ScreensaverCatalog.Entry release = app.published;
                if (release == null) return;
                AlertDialog.Builder details = new AlertDialog.Builder(UpdatesActivity.this)
                        .setTitle(app.name + " release details")
                        .setMessage(app.message + "\n\nSource: " + app.sourceRepo
                                + "\n\nSHA-256: " + release.sha256
                                + "\n\nPackage, checksum, signing certificate and version are verified before installation.")
                        .setPositiveButton("Close", null);
                if (!app.staged && !release.notes.isEmpty()) {
                    details.setNegativeButton("Release notes", new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface dialog, int which) {
                            showNotes(release);
                        }
                    });
                }
                details.show();
            }
        });
        app.verification.setContentDescription(app.name + " release details");
        LinearLayout.LayoutParams details = new LinearLayout.LayoutParams(0, -2, 2);
        details.leftMargin = dp(8);
        line.addView(app.verification, details);
        addNavigation(app.action, app.verification);
    }

    private void showNotes(ScreensaverCatalog.Entry release) {
        String notes = release.notes.replace("\r\n", "\n")
                .replaceAll("(?m)^#{1,6} +", "")
                .replaceAll("(?m)^```[^\\n]*$", "")
                .replace("**", "").replace("`", "")
                .replaceAll("\\[([^\\]\\n]+)\\]\\(https?://[^)\\n]+\\)", "$1");
        new AlertDialog.Builder(this).setTitle(release.name + " " + release.tag + " release notes")
                .setMessage(notes).setPositiveButton("Close", null).show();
    }

    private void explainBlock(final Row app) {
        new AlertDialog.Builder(this).setTitle(app.name + "  |  Release blocked")
                .setMessage("Fire TV UI blocked release " + app.blockedTag + " after a Play Protect warning. "
                        + "This applies to the published file. Your installed app has not changed. "
                        + "Check again to look for a different release.")
                .setNegativeButton("Close", null)
                .setPositiveButton("Check again", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (scan != null) stopScan();
                        checkUpdates(app);
                    }
                }).show();
    }

    private static String actionLabel(boolean checked, boolean checking, String version) {
        if (checking) return "Checking...";
        if (version == null) return checked ? "Retry check" : "Check this app";
        return "Check again";
    }

    private static List<Row> failedChecks(List<Row> apps) {
        List<Row> failed = new ArrayList<>();
        for (Row app : apps) {
            if (app.sourceRepo != null && app.checked && !app.checking && app.published == null
                    && app.blockedTag == null && !app.limited) failed.add(app);
        }
        return failed;
    }

    private void render() {
        for (Row app : apps) renderRow(app);
        filterRows();
    }

    private void renderRow(Row app) {
        if (app.action == null) addRow(app);
        app.canInstall = false;
        try {
            PackageInfo installed = getPackageManager().getPackageInfo(app.pkg, 0);
            String version = app.published == null ? null : app.publishedAppVersion == null
                    ? app.published.tag : app.publishedAppVersion;
            Integer order = app.published == null ? null
                    : UpdateVersions.compare(app.published.tag, installed.versionName,
                            app.publishedCode, versionCode(installed));
            app.canInstall = version != null && (order == null || order > 0);
            String info = "Installed " + installed.versionName;
            String label = actionLabel(app.checked, app.checking, version);
            if (app.sourceRepo == null) {
                info += "   No publisher source";
                label = "How to update";
            } else if (app.checking) info += "   Checking...";
            else if (app.blockedTag != null) {
                info += "\nRelease blocked after a Play Protect warning.";
                label = "Why blocked?";
            } else if (app.published != null) {
                if (app.canInstall) info += "\nUpdate " + version + "   " + PackageStorage.size(app.published.bytes);
                else info += order == 0 ? "   Matches checked release" : "   Installed version is newer";
                if (app.cachedAt != null) info += " (cached " + app.cachedAt + ")";
                if (app.staged) info += " (sent by computer)";
            } else if (app.checked) info += "\n" + app.message;
            if (busy && pending == app) label = "Installing...";
            if (!info.contentEquals(app.detail.getText())) app.detail.setText(info);
            if (!label.contentEquals(app.action.getText())) app.action.setText(label);
            String description = app.name + ": " + label;
            if (!description.equals(app.action.getContentDescription())) app.action.setContentDescription(description);
            app.verification.setVisibility(version == null ? View.INVISIBLE : View.VISIBLE);
        } catch (PackageManager.NameNotFoundException removed) {
            app.detail.setText("This app is no longer installed.");
            app.action.setText("Check again");
            app.verification.setVisibility(View.INVISIBLE);
        }
    }

    private void filterRows() {
        int count = 0;
        for (Row app : apps) if (app.installable()) count++;
        if (count == 0) updatesOnly = false;
        updateAll.setVisibility(count > 0 && !busy ? View.VISIBLE : View.GONE);
        updateAll.setText("Update All (" + count + ")");
        int failures = busy || updatesOnly ? 0 : failedChecks(apps).size();
        retryFailed.setVisibility(failures == 0 ? View.GONE : View.VISIBLE);
        if (failures > 0) retryFailed.setText("Retry failed checks (" + failures + ")");
        history.setVisibility(updatesOnly ? View.GONE : View.VISIBLE);
        ((View) iconAction.getParent()).setVisibility(updatesOnly ? View.GONE : View.VISIBLE);
        for (Row app : apps) {
            View row = (View) app.action.getParent();
            row.setVisibility(updatesOnly && !app.installable() ? View.GONE : View.VISIBLE);
        }
        String label = "Check for updates";
        if (updatesOnly) label += "   |   Updates only (" + count + ")   |   Back for all";
        else if (count > 0) label += "   |   Left for updates only (" + count + ")";
        check.setText(scan != null ? "Stop checking" : busy ? "Installing..." : label);
    }

    private void finishUpdates(String message) {
        remaining.clear();
        pending = null;
        busy = false;
        progress.setVisibility(View.INVISIBLE);
        status.setText(message);
        render();
        if (!updateAll.requestFocus()) check.requestFocus();
    }

    private void showSummary(Row retry) {
        summaryPackage = retry == null ? null : retry.pkg;
        if (retry == null) {
            status.setText(checkSummary());
        } else if (retry.blockedTag != null) {
            status.setText(retry.name + "  |  Release " + retry.blockedTag + " blocked after a Play Protect warning.");
        } else if (retry.published != null) {
            String result = retry.canInstall ? "Update available" : "No update needed";
            status.setText(retry.name + "  |  " + result + (retry.cachedAt == null ? "."
                    : ". Using the result from " + retry.cachedAt + "."));
        } else {
            String result = retry.limited ? "GitHub paused checks. Try again later."
                    : "Check failed. Select Retry check.";
            status.setText(retry.name + "  |  " + result);
        }
    }

    private String checkSummary() {
        int checked = 0, updates = 0, unavailable = 0, noSource = 0, blocked = 0;
        boolean limited = false;
        for (Row app : apps) {
            if (app.sourceRepo == null) {
                noSource++;
                continue;
            }
            if (!app.checked) continue;
            checked++;
            limited |= app.limited;
            if (app.blockedTag != null) {
                blocked++;
                continue;
            }
            if (app.published == null) {
                unavailable++;
                continue;
            }
            if (app.canInstall) updates++;
        }
        return summary(checked, updates, unavailable, noSource, blocked, limited);
    }

    static String summary(int checked, int updates, int unavailable, int noSource, int blocked, boolean limited) {
        String text = checked == unavailable ? "No checks completed."
                : checked == blocked + unavailable ? "No installable updates."
                : updates == 0 ? "No updates found in completed checks."
                : updates == 1 ? "1 update to review." : updates + " updates to review.";
        if (updates > 0) text += " Press Menu to jump to " + (updates == 1 ? "it." : "the next one.");
        if (blocked > 0) text += blocked == 1 ? " 1 release blocked." : " " + blocked + " releases blocked.";
        if (unavailable > 0) text += unavailable == 1 ? " 1 check unavailable." : " " + unavailable + " checks unavailable.";
        if (noSource > 0) text += noSource == 1 ? " 1 app has no source." : " " + noSource + " apps have no source.";
        if (limited) return text + " GitHub paused requests. Try again later.";
        return unavailable > 0 ? text + " Select Retry failed checks or retry one app." : text;
    }

    static String failureMessage(Exception failure) {
        if (failure instanceof java.net.UnknownHostException || failure instanceof java.net.ConnectException
                || failure instanceof java.net.SocketTimeoutException) {
            return "Could not reach the publisher. Check your connection and select Retry check.";
        }
        String reason = failure.getMessage();
        return reason == null || reason.trim().isEmpty() ? "Check unavailable. Try again later."
                : "Check unavailable: " + reason;
    }

    private void stopScan() {
        scanId++;
        scan.cancel(true);
        scan = null;
        busy = false;
        for (Row app : apps) app.checking = false;
        progress.setVisibility(View.INVISIBLE);
        status.setText("Check stopped. Completed results are still available.");
        render();
    }

    private static ScreensaverCatalog.Entry latest(Row app, boolean history) throws Exception {
        if (history) return ReleaseUpdates.latestContainingAsset(app.name, app.pkg, app.sourceRepo, app.sourceAsset, "", "");
        if (app.bundled != null) return ReleaseUpdates.latest(app.bundled);
        return ReleaseUpdates.latest(app.name, app.pkg, app.sourceRepo, app.sourceAsset, "", "");
    }

    private void checkUpdates(Row retry) {
        checkUpdates(retry, false);
    }

    private void checkUpdates(final Row retry, final boolean failedOnly) {
        if (busy) return;
        final List<Row> targets = failedOnly ? failedChecks(apps) : apps;
        if (targets.isEmpty()) return;
        updatesOnly = false;
        busy = true;
        summaryPackage = null;
        final int total;
        if (failedOnly) {
            // Keep the original failures available if the user stops this retry.
            for (Row app : targets) app.checking = true;
            total = targets.size();
        } else {
            total = resetCheck(targets, retry);
        }
        status.setText("Checking " + (retry == null ? targets.get(0).name : retry.name) + "...");
        progress.setIndeterminate(false);
        progress.setMax(total);
        progress.setProgress(0);
        progress.setVisibility(View.VISIBLE);
        final int id = ++scanId;
        scan = worker.submit(new Runnable() {
            @Override
            public void run() {
                boolean rateLimited = ReleaseUpdates.apiPaused();
                int checkedCount = 0;
                for (final Row app : targets) {
                    if (app.sourceRepo == null || (retry != null && retry != app)) continue;
                    if (Thread.currentThread().isInterrupted()) return;
                    final int position = checkedCount + 1;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (id == scanId && !isFinishing() && !isDestroyed())
                                status.setText("Checking " + app.name + " (" + position + " of " + total + ")");
                        }
                    });
                    ScreensaverCatalog.Entry found = null;
                    boolean local = false;
                    boolean limited = false;
                    String cachedTime = null;
                    String blockedTag = null;
                    Long apkCode = null;
                    String apkName = null;
                    String message;
                    try {
                        try {
                            JSONObject cached = cached(app);
                            boolean launcher = getPackageName().equals(app.pkg);
                            boolean refresh = launcher || retry != null || failedOnly;
                            boolean history = app.apkVersioned && !launcher;
                            if (!rateLimited && (cached == null || refresh)) {
                                try {
                                    found = latest(app, history);
                                } catch (ReleaseUpdates.RateLimitException paused) {
                                    rateLimited = true;
                                }
                            }
                            if (found == null && cached != null && (!refresh || history)) {
                                long checkedAt = cached.getLong("checked_at");
                                cachedTime = DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(checkedAt));
                                found = new ScreensaverCatalog.Entry(cached.getJSONObject("release"));
                                message = checkedMessage(found, checkedAt, app.apkVersioned) + " (cached)";
                            } else {
                                if (found == null) {
                                    if (history) throw new ReleaseUpdates.RateLimitException();
                                    found = ReleaseUpdates.publicRelease(app.name, app.pkg, app.sourceRepo, app.sourceAsset, app.bundled);
                                }
                                long checkedAt = System.currentTimeMillis();
                                saveCached(found, checkedAt);
                                message = checkedMessage(found, checkedAt, app.apkVersioned);
                            }
                        } catch (ReleaseUpdates.AccessUnavailableException inaccessible) {
                            StagedUiUpdate.Release staged = getPackageName().equals(app.pkg)
                                    ? StagedUiUpdate.load(UpdatesActivity.this) : null;
                            if (staged == null) throw inaccessible;
                            found = staged.entry;
                            local = true;
                            message = checkedMessage(found, staged.checkedAt, app.apkVersioned)
                                    + " (sent by computer)";
                        }
                        found.requireAvailable();
                        if (!local && (app.apkVersioned || app.bundled != null && UpdateVersions.needsApkVersion(found.tag))) {
                            boolean installed = getPackageName().equals(found.pkg)
                                    && UpdateVersions.matchesInstalledApk(new File(getPackageCodePath()), found.bytes, found.sha256);
                            PackageInfo inspected = installed ? getPackageManager().getPackageInfo(found.pkg, 0)
                                    : ScreensaverDownload.inspectRelease(UpdatesActivity.this, found);
                            apkCode = versionCode(inspected);
                            if (apkCode <= 0) throw new IllegalStateException("The Android APK has no usable version code.");
                            apkName = inspected.versionName == null || inspected.versionName.isEmpty()
                                    ? "Unknown" : inspected.versionName;
                        }
                    } catch (Exception failed) {
                        if (found != null && found.blocked()) blockedTag = found.tag;
                        cachedTime = null;
                        found = null;
                        local = false;
                        limited = failed instanceof ReleaseUpdates.RateLimitException;
                        rateLimited |= limited;
                        message = failureMessage(failed);
                        if (app.bundled == null && getPackageName().equals(app.pkg)
                                && failed instanceof ReleaseUpdates.AccessUnavailableException) {
                            message = "Published release inaccessible. Use Toolkit on an authenticated computer to check and send a private UI update, then check here again.";
                        }
                    }
                    final Long checkedCode = apkCode;
                    final String checkedName = apkName;
                    final boolean staged = local;
                    final ScreensaverCatalog.Entry release = found;
                    final String result = message;
                    final boolean paused = limited;
                    final String fromCache = cachedTime;
                    final String blocked = blockedTag;
                    final int completed = ++checkedCount;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (id == scanId && !isFinishing() && !isDestroyed()) {
                                progress.setProgress(completed);
                                app.checking = false;
                                app.checked = true;
                                app.limited = paused;
                                app.cachedAt = fromCache;
                                app.blockedTag = blocked;
                                app.published = release;
                                app.publishedCode = release == null ? null : checkedCode;
                                app.publishedAppVersion = release == null ? null : checkedName;
                                app.staged = staged;
                                app.message = result;
                                // All rows stay visible during a scan. Refresh totals when the scan ends.
                                renderRow(app);
                            }
                        }
                    });
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (id == scanId && !isFinishing() && !isDestroyed()) {
                            scan = null;
                            busy = false;
                            progress.setVisibility(View.INVISIBLE);
                            showSummary(retry);
                            render();
                        }
                    }
                });
            }
        });
        for (Row app : targets) if (app.checking) renderRow(app);
        filterRows();
    }

    private static int resetCheck(List<Row> apps, Row retry) {
        int count = 0;
        for (Row app : apps) {
            if (app.sourceRepo == null || (retry != null && retry != app)) continue;
            count++;
            app.limited = false;
            app.cachedAt = null;
            app.blockedTag = null;
            app.checking = true;
            app.canInstall = false;
            app.checked = false;
            app.published = null;
            app.publishedCode = null;
            app.publishedAppVersion = null;
            app.staged = false;
            app.message = "Checking published release...";
        }
        return count;
    }

    private String checkedMessage(ScreensaverCatalog.Entry release, long checkedAt, boolean repositoryTag) {
        return (repositoryTag ? "Repository release " : "Published ") + release.tag + "  |  Checked "
                + DateFormat.getDateTimeInstance().format(new Date(checkedAt))
                + "  |  Download " + PackageStorage.size(release.bytes);
    }

    private JSONObject cached(Row app) {
        try {
            String value = getSharedPreferences("release_update_cache", MODE_PRIVATE).getString(app.pkg, "");
            JSONObject record = new JSONObject(value);
            if (!UpdateVersions.cacheFresh(record.getLong("checked_at"), System.currentTimeMillis())) {
                return null;
            }
            ScreensaverCatalog.Entry entry = new ScreensaverCatalog.Entry(record.getJSONObject("release"));
            String repo = app.sourceRepo;
            if (app.sourceAsset != null && (app.apkVersioned || app.sourceAsset.contains("{tag}"))
                    && !ReleaseUpdates.matchesRequestedAsset(entry, app.sourceAsset)) return null;
            return app.pkg.equals(entry.pkg) && repo.equals(entry.repo) ? record : null;
        } catch (Exception unavailable) {
            return null;
        }
    }

    private void saveCached(ScreensaverCatalog.Entry release, long checkedAt) throws Exception {
        JSONObject value = release.json();
        JSONObject record = new JSONObject().put("checked_at", checkedAt).put("release", value);
        getSharedPreferences("release_update_cache", MODE_PRIVATE).edit()
                .putString(release.pkg, record.toString()).apply();
    }

    private static List<Row> installationOrder(List<Row> apps, String launcher) {
        // Replacing the launcher ends this process, so it must go last.
        List<Row> queue = new ArrayList<>();
        Row self = null;
        for (Row app : apps) {
            if (!app.installable() || !app.checked || app.published == null || app.sourceRepo == null) continue;
            if (app.pkg.equals(launcher)) self = app;
            else queue.add(app);
        }
        if (self != null) queue.add(self);
        return queue;
    }

    private static String updateReview(List<Row> queue, long available) {
        long download = 0;
        Row largest = null;
        for (Row app : queue) {
            if (!app.staged) download += app.published.bytes;
            if (largest == null || app.published.bytes > largest.published.bytes) largest = app;
        }
        StringBuilder message = new StringBuilder("Download ").append(PackageStorage.size(download));
        if (available > 0) {
            message.append("   |   ").append(PackageStorage.size(available)).append(" free");
            if (largest != null && largest.published.bytes > available) {
                message.append("\nFree up space for ").append(largest.name).append(" before updating.");
            }
        } else {
            message.append("   |   Free space unknown");
        }
        message.append("\nConfirm each installation on your TV. Cancelling stops the remaining updates.");
        for (Row app : queue) {
            message.append("\n\n").append(app.name).append("   ")
                    .append(app.publishedAppVersion == null ? app.published.tag : app.publishedAppVersion)
                    .append("   ").append(PackageStorage.size(app.published.bytes));
            if (app.staged) message.append(" (sent by computer)");
        }
        return message.toString();
    }

    private void confirmUpdates() {
        if (busy) return;
        final List<Row> queue = installationOrder(apps, getPackageName());
        if (queue.isEmpty()) return;
        File cache = getCacheDir();
        String message = updateReview(queue, cache == null ? 0 : cache.getUsableSpace());
        new AlertDialog.Builder(this).setTitle("Update All (" + queue.size() + ")")
                .setMessage(message).setNegativeButton("Cancel", null)
                .setPositiveButton("Update All", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (busy) return;
                        check.requestFocus();
                        remaining.addAll(queue);
                        updateCount = queue.size();
                        installNext();
                    }
                }).show();
    }

    private void installNext() {
        if (remaining.isEmpty()) {
            finishUpdates(updateCount == 1 ? "1 update installed and verified."
                    : updateCount + " updates installed and verified.");
            return;
        }
        busy = true;
        pending = remaining.remove(0);
        render();
        if (!getPackageManager().canRequestPackageInstalls()) {
            try {
                startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())), 30);
            } catch (RuntimeException unsupported) {
                finishUpdates("Allow app installation for Fire TV UI in the TV's settings first.");
            }
            return;
        }
        download(pending);
    }

    private void download(final Row app) {
        final String position = (updateCount - remaining.size()) + " of " + updateCount + "   ";
        status.setText(position + "Downloading and verifying " + app.name + "...");
        progress.setIndeterminate(false);
        progress.setMax(100);
        progress.setProgress(0);
        progress.setVisibility(View.VISIBLE);
        worker.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    ScreensaverDownload.Progress progress = new ScreensaverDownload.Progress() {
                                @Override
                                public void update(final int percent) {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (isFinishing() || isDestroyed()) return;
                                            UpdatesActivity.this.progress.setProgress(percent);
                                            status.setText(position + "Downloading " + app.name + ": " + percent + "%");
                                        }
                                    });
                                }
                            };
                    final File apk = app.staged
                            ? ScreensaverDownload.localUpdate(UpdatesActivity.this, app.published, StagedUiUpdate.apk(), progress)
                            : ScreensaverDownload.download(UpdatesActivity.this, app.published, progress);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || isDestroyed()) {
                                apk.delete();
                                return;
                            }
                            try {
                                previousCode = versionCode(getPackageManager().getPackageInfo(app.pkg, 0));
                                installing = apk;
                                Uri uri = new Uri.Builder().scheme("content").authority(getPackageName() + ".install")
                                        .appendPath(apk.getName()).build();
                                UpdatesActivity.this.progress.setVisibility(View.INVISIBLE);
                                status.setText("Ready to install " + app.name + ". Confirm the update on your TV.");
                                startActivityForResult(new Intent(Intent.ACTION_INSTALL_PACKAGE, uri)
                                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        .putExtra(Intent.EXTRA_RETURN_RESULT, true), 31);
                            } catch (Exception failed) {
                                apk.delete();
                                installing = null;
                                finishUpdates("Installer could not open for " + app.name + ". Select Update All to retry.");
                                error(failed);
                            }
                        }
                    });
                } catch (final Exception failed) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing() && !isDestroyed()) {
                                finishUpdates(app.name + " was not updated. Select Update All to retry.");
                                error(failed);
                            }
                        }
                    });
                }
            }
        });
    }

    static String installFailure(String name, int status, int legacy) {
        // Fire OS 7 returns the legacy PackageManager result for ACTION_INSTALL_PACKAGE.
        if (status == PackageInstaller.STATUS_FAILURE_STORAGE || legacy == -4) {
            return name + " needs more space. Free up storage on the TV, then select Update All.";
        }
        return name + " was not updated. Remaining updates stopped.";
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 30 && pending != null && getPackageManager().canRequestPackageInstalls()) {
            download(pending);
        } else if (request == 30 && pending != null) {
            finishUpdates("Installation permission was not granted. Select Update All to retry.");
        } else if (request == 31 && pending != null) {
            boolean updated = false;
            try {
                updated = versionCode(getPackageManager().getPackageInfo(pending.pkg, 0)) > previousCode;
            } catch (PackageManager.NameNotFoundException absent) {
                // Keep the result truthful if another process removed the app.
            }
            if (installing != null) {
                installing.delete();
                installing = null;
            }
            if (updated) installNext();
            else finishUpdates(installFailure(pending.name,
                    data == null ? 0 : data.getIntExtra(PackageInstaller.EXTRA_STATUS, 0),
                    data == null ? 0 : data.getIntExtra("android.intent.extra.INSTALL_RESULT", 0)));
        }
    }

    @Override protected void onResume() {
        super.onResume();
        refreshIcons();
    }

    private void refreshIcons() {
        if (iconsBusy || iconStatus == null) return;
        if (!BundledIcons.hasAccess(this)) {
            iconStatus.setText("Allow file access for Fire TV UI, then press Back to add missing icons.");
            iconAction.setText("Allow icon file access");
            return;
        }
        iconsBusy = true;
        iconAction.setText("Checking icons...");
        iconStatus.setText("Adding missing files and refreshing the picker.");
        iconWorker.execute(new Runnable() {
            @Override public void run() {
                String result;
                try {
                    IconFiles.Result files = BundledIcons.install(getApplicationContext(), 15000);
                    result = files.access ? files.copied + " added, " + files.preserved
                            + " kept, " + files.indexed + " indexed" : files.message();
                } catch (Exception failed) {
                    result = "Icon files could not be completed. Existing images were kept. Check storage access and retry. If copying was interrupted and an image remains damaged, remove that image in a file manager before retrying.";
                }
                final String message = result;
                if (Thread.currentThread().isInterrupted()) return;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (isDestroyed() || isFinishing()) return;
                        iconsBusy = false;
                        iconStatus.setText(message);
                        iconAction.setText(BundledIcons.hasAccess(UpdatesActivity.this)
                                ? "Add missing icon files" : "Allow icon file access");
                    }
                });
            }
        });
    }

    private void allowIconAccess() {
        if (Build.VERSION.SDK_INT < 30) {
            requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 2);
            return;
        }
        // Some TV builds expose only the package-specific settings action.
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
            // Try the shared list on TVs without an app-specific page.
        }
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
        } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
            iconStatus.setText("This TV has no shared-file access screen. Use the computer icon installer or release icon ZIP.");
        }
    }

    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request == 2) refreshIcons();
    }

    private static long versionCode(PackageInfo info) {
        return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        iconWorker.shutdownNow();
        super.onDestroy();
    }
}
