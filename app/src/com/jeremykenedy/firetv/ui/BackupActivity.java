package com.jeremykenedy.firetv.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

public final class BackupActivity extends CardActivity {
    private TextView status;
    private int focusedAction;
    private static final java.util.concurrent.atomic.AtomicBoolean copying =
            new java.util.concurrent.atomic.AtomicBoolean();

    public static void open(Context context) {
        context.startActivity(new Intent(context, BackupActivity.class));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Backup and restore");
        LinearLayout root = scrollBody();
        TextView description = text("Your backup stays in TV Downloads after uninstalling or reinstalling Fire TV UI.",
                17, Color.rgb(193, 201, 214));
        root.addView(description);
        status = text("", 16, Color.rgb(151, 164, 183));
        status.setPadding(0, dp(12), 0, dp(18));
        root.addView(status);
        root.addView(button("Save backup on TV", 0));
        root.addView(button("Restore saved TV backup", 1));
        root.addView(button("Restore backup sent from computer", 2));
        root.addView(button("Allow TV backup access", 3));
        root.addView(button("Save settings with pictures", 4));
        root.addView(button("Restore settings with pictures", 5));
        root.addView(button("Check apps in backup", 6));
        TextView hint = text("The Fire TV CLI can retrieve this backup or send one to the TV. Press Back to return.",
                14, Color.rgb(151, 164, 183));
        hint.setPadding(0, dp(20), 0, 0);
        root.addView(hint);
        int action = state == null ? 0 : state.getInt("backup_action");
        View selected = root.findViewWithTag(action);
        if (selected == null) selected = root.findViewWithTag(0);
        selected.requestFocus();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putInt("backup_action", focusedAction);
        super.onSaveInstanceState(state);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private TextView button(String label, final int action) {
        TextView button = text(label, 20, Color.WHITE);
        button.setTag(action);
        button.setMinHeight(dp(52));
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(dp(18), dp(12), dp(18), dp(12));
        button.setFocusable(true);
        button.setFocusableInTouchMode(true);
        button.setClickable(true);
        style(button, false);
        button.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean focused) {
                if (focused) focusedAction = action;
                style((TextView) view, focused);
            }
        });
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (copying.get()) {
                    message("Backup in progress", "Wait for the pictures to finish copying.");
                } else if (action == 6) {
                    chooseAppCheck();
                } else if (action >= 4) {
                    confirmPictures(action == 5);
                } else if (action == 0) {
                    save();
                } else if (action == 3) {
                    allowAccess();
                } else {
                    confirmRestore(action == 2);
                }
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(6);
        button.setLayoutParams(params);
        return button;
    }

    private void chooseAppCheck() {
        if (!BackupStore.hasAccess() || (Build.VERSION.SDK_INT < 30
                && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)) {
            message("Backup access needed", "Choose Allow TV backup access, then try again.");
            return;
        }
        new AlertDialog.Builder(this).setTitle("Compare apps without restoring")
                .setItems(new String[]{"Saved TV backup", "Backup sent from computer"},
                        new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { checkApps(which == 1); }
                }).setNegativeButton("Cancel", null).show();
    }

    private void checkApps(final boolean incoming) {
        final AlertDialog progress = new AlertDialog.Builder(this).setMessage("Checking apps on this TV...")
                .setCancelable(false).show();
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Set<String> apps = BackupStore.layoutApps(incoming);
                    PackageManager manager = getPackageManager();
                    List<String> issues = new ArrayList<>();
                    for (String name : apps) {
                        try {
                            ApplicationInfo info = manager.getApplicationInfo(name, 0);
                            if (!info.enabled) issues.add("Disabled: " + name);
                        } catch (PackageManager.NameNotFoundException missing) {
                            issues.add("Not found: " + name);
                        }
                    }
                    finishCheck(apps.size(), issues, null);
                } catch (Exception error) {
                    finishCheck(0, null, error);
                }
            }

            private void finishCheck(int count, List<String> issues, Exception error) {
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (isFinishing() || isDestroyed()) return;
                        progress.dismiss();
                        if (error != null) {
                            restoreFailure(incoming, error);
                            return;
                        }
                        String title = incoming ? "Backup sent from computer" : "Saved TV backup";
                        if (count == 0) {
                            message(title, "No app package names found in the saved order or folders.");
                        } else if (issues.isEmpty()) {
                            message(title, "All " + count + " saved app packages are installed and enabled. No settings changed.");
                        } else {
                            new AlertDialog.Builder(BackupActivity.this)
                                    .setTitle(title + ": " + (count - issues.size()) + " of " + count + " enabled")
                                    .setItems(issues.toArray(new String[0]), null)
                                    .setPositiveButton("Done", null).show();
                        }
                    }
                });
            }
        }, "check-backup-apps").start();
    }

    private void confirmPictures(boolean restore) {
        if (!BackupStore.hasAccess() || (Build.VERSION.SDK_INT < 30 && checkSelfPermission(
                restore ? Manifest.permission.READ_EXTERNAL_STORAGE : Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED)) {
            message("Backup access needed", "Choose Allow TV backup access, then try again.");
            return;
        }
        String location = "TV Downloads / " + ImageBackup.NAME;
        String prompt = restore ? "Replace your layout and settings with the pictures and settings from "
                + location + "? Layout only keeps this TV’s input names, input icons and device settings."
                : "Save settings, wallpaper and custom icons to " + location
                + "? This replaces the previous ZIP. Keep it private. Videos are excluded.";
        AlertDialog.Builder promptBuilder = new AlertDialog.Builder(this).setTitle(restore ? "Restore pictures and settings?" : "Save pictures and settings?")
                .setMessage(prompt).setNegativeButton("Cancel", null)
                .setPositiveButton(restore ? "Restore" : "Save", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface dialog, int which) {
                        copyPictures(restore, false);
                    }
                });
        if (restore) {
            promptBuilder.setNeutralButton("Layout only", new android.content.DialogInterface.OnClickListener() {
                @Override public void onClick(android.content.DialogInterface dialog, int which) {
                    copyPictures(true, true);
                }
            });
        }
        promptBuilder.show();
    }

    private void copyPictures(boolean restore, boolean layoutOnly) {
        if (!copying.compareAndSet(false, true)) return;
        final android.app.Dialog progress = new AlertDialog.Builder(this)
                .setMessage(restore ? "Checking pictures and restoring settings..." : "Saving pictures and settings...")
                .setCancelable(false).show();
        new Thread(new Runnable() {
            @Override public void run() {
                ImageBackup backup = new ImageBackup(getApplicationContext());
                try {
                    int count = restore ? 0 : backup.save();
                    if (restore) backup.restore(layoutOnly);
                    complete(null, count);
                } catch (Exception error) {
                    complete(error, 0);
                }
            }

            private void complete(Exception error, int count) {
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        copying.set(false);
                        if (isFinishing() || isDestroyed()) return;
                        progress.dismiss();
                        if (error != null) pictureFailure(error);
                        else if (restore) reopenHome();
                        else message("Backup saved", "Settings and pictures saved to TV Downloads / "
                                + ImageBackup.NAME + ". The ZIP contains " + count + (count == 1 ? " picture." : " pictures."));
                    }
                });
            }
        }, "backup-pictures").start();
    }

    private void pictureFailure(Exception error) {
        if (error instanceof FileNotFoundException || error instanceof SecurityException) {
            message("Backup could not be completed",
                    "Check backup access and choose any missing wallpaper or icons again. Your previous ZIP is unchanged.");
        } else if (error instanceof java.util.zip.ZipException || error instanceof org.json.JSONException) {
            message("Backup could not be completed",
                    "This picture backup is damaged or incomplete. Copy the original ZIP to TV Downloads and try again.");
        } else {
            failure(error);
        }
    }

    private void save() {
        try {
            BackupStore.save(this);
            refresh();
            message("Backup saved", "Your settings are saved on the TV and will remain after uninstalling the app.");
        } catch (Exception error) {
            failure(error);
        }
    }

    private void confirmRestore(final boolean incoming) {
        if (!BackupStore.hasAccess() || (Build.VERSION.SDK_INT < 30
                && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)) {
            message("Backup access needed", "Choose Allow TV backup access, then try restoring again.");
            return;
        }
        try {
            BackupStore.checkRestoreFile(incoming);
        } catch (IOException | SecurityException error) {
            restoreFailure(incoming, error);
            return;
        }
        new AlertDialog.Builder(this).setTitle("Restore settings?")
                .setMessage("Replace the current layout and settings with "
                        + BackupStore.file(incoming).getName() + " from TV Downloads? "
                        + "Layout only keeps this TV’s input names, input icons and device settings.")
                .setNeutralButton("Layout only", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface dialog, int which) {
                        restore(incoming, true);
                    }
                })
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Restore", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        restore(incoming, false);
                    }
                }).show();
    }

    private void restore(boolean incoming, boolean layoutOnly) {
        try {
            BackupStore.restore(this, incoming, layoutOnly);
        } catch (Exception error) {
            restoreFailure(incoming, error);
            return;
        }
        reopenHome();
    }

    private void reopenHome() {
        try {
            Intent main = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (main == null) {
                throw new IllegalStateException("The launcher could not be opened.");
            }
            main.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(main);
            finish();
        } catch (Exception error) {
            message("Settings restored", "Reopen Fire TV UI to see your restored layout.");
        }
    }

    private void restoreFailure(boolean incoming, Exception error) {
        if (error instanceof FileNotFoundException) {
            if (incoming) {
                message("Computer backup unavailable", "Send " + BackupStore.IMPORT_NAME
                        + " to TV Downloads with the Fire TV CLI, then try again.");
            } else {
                message("TV backup unavailable", "Choose Save backup on TV to create a backup, "
                        + "or restore a backup sent from your computer.");
            }
        } else if (error instanceof SecurityException) {
            message("Backup access needed", "Choose Allow TV backup access, then try restoring again.");
        } else if (error instanceof org.json.JSONException) {
            message("Invalid backup", "Choose a valid Fire TV UI backup. Your current settings were kept.");
        } else {
            failure(error);
        }
    }

    private void allowAccess() {
        if (Build.VERSION.SDK_INT < 30) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[] {Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
            } else {
                message("Backup access ready", "You can save and restore your TV backup.");
            }
            return;
        }
        if (BackupStore.hasAccess()) {
            message("Backup access ready", "You can save and restore your TV backup.");
            return;
        }
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
        } catch (Exception unavailable) {
            message("Allow TV backup access", "Run the Fire TV CLI installer on your computer. It grants backup access automatically.");
        }
    }

    private void refresh() {
        if (status == null) {
            return;
        }
        File backup = BackupStore.file(false);
        String saved = backup.isFile() ? "Saved " + DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(backup.lastModified())) : "No saved TV backup yet";
        status.setText(saved + "\nTV Downloads / " + BackupStore.BACKUP_NAME);
    }

    private void failure(Exception error) {
        message("Backup could not be completed", error.getMessage() == null ? "Please try again." : error.getMessage());
    }

    private void message(String title, String body) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK", null).show();
    }

    private void style(TextView view, boolean focused) {
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(8));
        background.setColor(focused ? focusColor() : Color.argb(28, 255, 255, 255));
        view.setTextColor(focused ? Color.rgb(35, 35, 35) : Color.WHITE);
        if (focused) {
            background.setStroke(dp(2), focusColor());
        }
        view.setBackground(background);
    }

}
