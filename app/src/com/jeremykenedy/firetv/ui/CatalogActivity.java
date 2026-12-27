package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.ScrollView;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CatalogActivity extends CardActivity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private LinearLayout rows;
    private TextView status;
    private ProgressBar progress;
    private ScreensaverCatalog.Entry pending;
    private File installing;
    private boolean downloading;
    private TextView installAll;
    private TextView updates;
    private final List<ScreensaverCatalog.Entry> missing = new ArrayList<>();
    private final ArrayDeque<ScreensaverCatalog.Entry> queue = new ArrayDeque<>();
    private int total;
    private String focusPackage;
    private int scrollPosition;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Screensaver catalog");
        status = text("Install a new screensaver or configure one already installed. Your TV asks you to confirm installs and removals.", 16, MUTED);
        status.setPadding(0, 0, 0, dp(8));
        card.addView(status);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setVisibility(View.GONE);
        card.addView(progress, new LinearLayout.LayoutParams(-1, dp(8)));
        installAll = button("Install all", new View.OnClickListener() {
            @Override public void onClick(View view) {
                confirmAll();
            }
        });
        addButton(card, installAll);
        updates = button("Check for updates to installed apps", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(CatalogActivity.this, UpdatesActivity.class));
            }
        });
        addButton(card, updates);
        rows = scrollBody();
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    @Override
    protected void onPause() {
        if (rows != null) scrollPosition = ((ScrollView) rows.getParent()).getScrollY();
        super.onPause();
    }

    private boolean installed(String pkg) {
        return installedPackage(pkg) != null;
    }

    private android.content.pm.PackageInfo installedPackage(String pkg) {
        try {
            return getPackageManager().getPackageInfo(pkg, 0);
        } catch (PackageManager.NameNotFoundException missing) {
            return null;
        }
    }

    private void load() {
        if (rows.getChildCount() > 0) scrollPosition = ((ScrollView) rows.getParent()).getScrollY();
        cancelRowWork();
        rows.removeAllViews();
        updates.setEnabled(!downloading);
        updates.setAlpha(downloading ? 0.6f : 1f);
        missing.clear();
        installAll.setEnabled(false);
        View returnFocus = null;
        try {
            for (final ScreensaverCatalog.Entry entry : ScreensaverCatalog.load(this)) {
                android.content.pm.PackageInfo info = installedPackage(entry.pkg);
                boolean installed = info != null;
                String version = installed ? info.versionName : entry.tag;
                TextView label = text(entry.name, 21, INK);
                label.setPadding(0, dp(12), 0, dp(4));
                rows.addView(label);
                if (!installed && entry.blocked()) {
                    rows.addView(text("Installation unavailable after a Play Protect warning.", 16, MUTED));
                    continue;
                }
                if (!installed) missing.add(entry);
                rows.addView(text((installed ? "Installed: " : "Available: ") + version, 16, MUTED));
                if (!entry.description.isEmpty()) rows.addView(text(entry.description, 14, MUTED));
                if (installed) {
                    rows.addView(storageSummary(entry.pkg, 14));
                } else {
                    rows.addView(text("Download " + PackageStorage.size(entry.bytes), 14, MUTED));
                }
                TextView action = button(installed ? "Configure " + entry.name : "Install " + entry.name,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                focusPackage = entry.pkg;
                                if (installed(entry.pkg)) {
                                    try {
                                        Intent controls = ScreensaverControls.resolve(CatalogActivity.this, entry.dream);
                                        if (controls == null) throw new IllegalStateException("This screensaver does not provide accessible settings.");
                                        startActivity(controls);
                                    } catch (RuntimeException unavailable) {
                                        error(unavailable);
                                    }
                                } else {
                                    install(entry);
                                }
                            }
                        });
                addButton(rows, action);
                action.setEnabled(!downloading);
                if (entry.pkg.equals(focusPackage)) returnFocus = action;
                if (installed) {
                    TextView remove = button("Uninstall " + entry.name, new View.OnClickListener() {
                        @Override public void onClick(View view) {
                            focusPackage = entry.pkg + ":uninstall";
                            uninstall(entry);
                        }
                    });
                    addButton(rows, remove);
                    remove.setEnabled(!downloading);
                    if ((entry.pkg + ":uninstall").equals(focusPackage)) returnFocus = remove;
                }
            }
            installAll.setText(missing.isEmpty() ? "All available screensavers installed"
                    : "Install all (" + missing.size() + " missing)");
            installAll.setEnabled(!downloading && !missing.isEmpty());
            installAll.setAlpha(installAll.isEnabled() ? 1f : 0.6f);
            final View focus = returnFocus;
            final int position = scrollPosition;
            rows.post(new Runnable() {
                @Override public void run() {
                    if (focus != null) focus.requestFocus();
                    ((ScrollView) rows.getParent()).scrollTo(0, position);
                }
            });
        } catch (Exception failed) {
            error(failed);
        }
    }

    private void confirmAll() {
        if (downloading || missing.isEmpty()) return;
        final List<ScreensaverCatalog.Entry> selected = new ArrayList<>(missing);
        long bytes = 0;
        for (ScreensaverCatalog.Entry entry : selected) bytes += entry.bytes;
        new AlertDialog.Builder(this).setTitle("Install all (" + selected.size() + " missing)?")
                .setMessage("Download " + PackageStorage.size(bytes) + ". Confirm each install on your TV. "
                        + "Cancel any install to stop. Installed apps and your active screensaver stay unchanged.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        focusPackage = null;
                        queue.addAll(selected);
                        total = queue.size();
                        installNext();
                    }
                }).show();
    }

    private void installNext() {
        while (!queue.isEmpty()) {
            ScreensaverCatalog.Entry next = queue.removeFirst();
            if (!installed(next.pkg)) {
                install(next);
                return;
            }
        }
        finishInstall("All selected screensavers are installed.");
    }

    private String position() {
        return total == 0 ? "" : (total - queue.size()) + " of " + total + " - ";
    }

    private void finishInstall(String message) {
        boolean batch = total > 0;
        queue.clear();
        total = 0;
        pending = null;
        downloading = false;
        progress.setVisibility(View.GONE);
        status.setText(message);
        load();
        if (batch) (installAll.isEnabled() ? installAll : updates).requestFocus();
    }

    private void install(final ScreensaverCatalog.Entry entry) {
        if (downloading) {
            return;
        }
        pending = entry;
        if (!getPackageManager().canRequestPackageInstalls()) {
            try {
                startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())), 20);
            } catch (Exception unavailable) {
                finishInstall("Installation permission is required.");
                error(new IllegalStateException("Use the CLI installer to allow Fire TV UI to install screensavers on this TV."));
            }
            return;
        }
        downloading = true;
        progress.setVisibility(View.VISIBLE);
        progress.setProgress(0);
        status.setText(position() + "Downloading " + entry.name + "...");
        load();
        worker.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    final File apk = ScreensaverDownload.download(CatalogActivity.this, entry,
                            new ScreensaverDownload.Progress() {
                                @Override
                                public void update(final int percent) {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            progress.setProgress(percent);
                                            status.setText(position() + "Downloading " + entry.name + ": " + percent + "%");
                                        }
                                    });
                                }
                            });
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || isDestroyed()) {
                                apk.delete();
                                return;
                            }
                            installing = apk;
                            status.setText(position() + entry.name + " verified. Confirm the install on your TV.");
                            progress.setVisibility(View.GONE);
                            Uri uri = new Uri.Builder().scheme("content").authority(getPackageName() + ".install")
                                    .appendPath(apk.getName()).build();
                            Intent installer = new Intent(Intent.ACTION_INSTALL_PACKAGE, uri)
                                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    .putExtra(Intent.EXTRA_RETURN_RESULT, true);
                            try {
                                startActivityForResult(installer, 21);
                            } catch (RuntimeException unavailable) {
                                apk.delete();
                                installing = null;
                                finishInstall("Installer could not open for " + entry.name + ". Try again.");
                                error(unavailable);
                            }
                        }
                    });
                } catch (final Exception failed) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing() && !isDestroyed()) {
                                finishInstall("Download failed for " + entry.name + ". Try again.");
                                error(failed);
                            }
                        }
                    });
                }
            }
        });
    }

    private void uninstall(final ScreensaverCatalog.Entry entry) {
        new AlertDialog.Builder(this).setTitle("Uninstall " + entry.name + "?")
                .setMessage("The TV will remove this screensaver and its saved options. "
                        + "If it is selected, choose another screensaver after removal.")
                .setNegativeButton("Cancel", null).setPositiveButton("Continue", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startActivityForResult(new Intent(Intent.ACTION_UNINSTALL_PACKAGE,
                                Uri.parse("package:" + entry.pkg)).putExtra(Intent.EXTRA_RETURN_RESULT, true), 22);
                    }
                }).show();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 20 && pending != null && getPackageManager().canRequestPackageInstalls()) {
            install(pending);
        } else if (request == 20) {
            finishInstall("Installation permission was not granted. Try again.");
        } else if (request == 22) {
            status.setText(result == RESULT_OK ? "The TV completed the change." : "No change was completed.");
        } else if (request == 21 && pending != null) {
            downloading = false;
            if (installing != null) {
                installing.delete();
                installing = null;
            }
            if (!installed(pending.pkg)) {
                finishInstall(total == 0 ? pending.name + " was not installed."
                        : "Stopped at " + pending.name + ". Choose Install all to continue.");
            } else if (total == 0) {
                finishInstall("Installed " + pending.name + ".");
            } else if (result != RESULT_OK) {
                finishInstall("Stopped after " + pending.name + ". Choose Install all to continue.");
            } else {
                installNext();
            }
        }
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
