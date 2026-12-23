package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class AppPin {
    private enum Step { OPEN, CHANGE, REMOVE, NEW, CONFIRM }
    private static final Executor WORKER = Executors.newSingleThreadExecutor();
    private static WeakReference<AlertDialog> active = new WeakReference<>(null);
    private static int failures;
    private static long retryAt;

    private final AppPinStore store;
    private final AlertDialog dialog;
    private final TextView status;
    private final Intent launch;
    private final char[] digits = new char[4];
    private char[] first;
    private Step step;
    private int count;
    private boolean busy;

    public static boolean eligible(Context context, String app) {
        return app != null && !app.equals(context.getPackageName()) && !"fire-tv-ui.allapps".equals(app)
                && !"com.amazon.tv.launcher".equals(app) && !"com.android.settings".equals(app)
                && app.matches("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+");
    }

    public static void manage(Context context, String app, String label) {
        if (!eligible(context, app)) return;
        AppPinStore store = new AppPinStore(context, app);
        if (!store.locked()) {
            new AppPin(context, store, label, Step.NEW, null);
            return;
        }
        AlertDialog options = new AlertDialog.Builder(context).setTitle(label)
                .setItems(new String[]{"Change app PIN", "Remove app PIN"}, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int index) {
                        new AppPin(context, store, label, index == 0 ? Step.CHANGE : Step.REMOVE, null);
                    }
                })
                .setNegativeButton("Cancel", null).show();
        if (context instanceof Activity) options.setOwnerActivity((Activity) context);
        active = new WeakReference<>(options);
    }

    public static boolean prompt(Activity activity, Intent intent) {
        if (intent == null || intent.getComponent() == null) return false;
        String app = intent.getComponent().getPackageName();
        if (!eligible(activity, app)) return false;
        AppPinStore store = new AppPinStore(activity, app);
        if (!store.locked()) return false;
        String label;
        try {
            PackageManager manager = activity.getPackageManager();
            ActivityInfo info = manager.getActivityInfo(intent.getComponent(), 0);
            label = AppLabels.label(info.loadLabel(manager), info, manager);
        } catch (PackageManager.NameNotFoundException missing) {
            label = app;
        }
        new AppPin(activity, store, label, Step.OPEN, new Intent(intent));
        return true;
    }

    public static void dismiss(Activity activity) {
        AlertDialog current = active.get();
        if (current != null && current.getOwnerActivity() == activity) current.dismiss();
    }

    private AppPin(Context context, AppPinStore store, String label, Step step, Intent launch) {
        this.store = store;
        this.step = step;
        this.launch = launch;
        LinearLayout pad = new LinearLayout(context);
        pad.setOrientation(LinearLayout.VERTICAL);
        status = new TextView(context);
        status.setGravity(Gravity.CENTER);
        status.setTextSize(17);
        pad.addView(status);
        Button initial = null;
        for (int row = 0; row < 4; row++) {
            LinearLayout line = new LinearLayout(context);
            pad.addView(line);
            for (int col = 0; col < 3; col++) {
                int index = row * 3 + col;
                int value = index == 10 ? 0 : index + 1;
                Button key = new Button(context);
                key.setText(value == 10 ? "Delete" : value == 12 ? "Cancel" : String.valueOf(value));
                key.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View view) {
                        press(value);
                    }
                });
                line.addView(key, new LinearLayout.LayoutParams(0, -2, 1));
                if (index == 0) initial = key;
            }
        }
        dialog = new AlertDialog.Builder(context).setTitle(label).setView(pad).create();
        if (context instanceof Activity) dialog.setOwnerActivity((Activity) context);
        dialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            public boolean onKey(DialogInterface window, int code, KeyEvent event) {
                if (code < KeyEvent.KEYCODE_0 || code > KeyEvent.KEYCODE_9) return false;
                if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                    press(code - KeyEvent.KEYCODE_0);
                }
                return true;
            }
        });
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface window) {
                Arrays.fill(digits, '\0');
                if (first != null) Arrays.fill(first, '\0');
            }
        });
        active = new WeakReference<>(dialog);
        showStep();
        dialog.show();
        initial.requestFocus();
    }

    private void showStep() {
        String title = step == Step.NEW ? "Set a four-digit PIN for launcher tiles"
                : step == Step.CONFIRM ? "Repeat the new PIN"
                : step == Step.OPEN ? "Enter app PIN" : "Enter current app PIN";
        status.setText(title + "\n" + "****".substring(0, count) + "____".substring(count));
    }

    private void press(int value) {
        if (value == 12) {
            dialog.cancel();
            return;
        }
        if (busy) return;
        if (SystemClock.elapsedRealtime() < retryAt) {
            status.setText("Too many attempts. Try again in a moment.");
            return;
        }
        if (value == 10) {
            if (count > 0) digits[--count] = '\0';
        } else {
            digits[count++] = (char) ('0' + value);
        }
        showStep();
        if (count < digits.length) return;
        count = 0;
        if (step == Step.NEW) {
            first = digits.clone();
            step = Step.CONFIRM;
            showStep();
        } else if (step == Step.CONFIRM && !Arrays.equals(first, digits)) {
            Arrays.fill(first, '\0');
            step = Step.NEW;
            status.setText("PINs differ. Enter a new PIN.");
        } else {
            busy = true;
            status.setText(step == Step.CONFIRM ? "Saving PIN..." : "Checking PIN...");
            char[] entered = digits.clone();
            WORKER.execute(new Runnable() {
                public void run() {
                    check(entered);
                }
            });
        }
        Arrays.fill(digits, '\0');
    }

    private void check(char[] entered) {
        try {
            boolean saving = step == Step.CONFIRM;
            boolean accepted = saving || store.accepts(entered);
            if (saving) store.save(entered);
            if (accepted && step == Step.REMOVE) store.remove();
            status.post(new Runnable() {
                public void run() {
                    finish(accepted);
                }
            });
        } catch (Exception error) {
            status.post(new Runnable() {
                public void run() {
                    status.setText("Cannot access app PIN. Press Back and try again.");
                }
            });
        } finally {
            Arrays.fill(entered, '\0');
        }
    }

    private void finish(boolean accepted) {
        if (!dialog.isShowing()) return;
        busy = false;
        if (!accepted) {
            if (++failures >= 5) {
                failures = 0;
                retryAt = SystemClock.elapsedRealtime() + 30000;
                status.setText("Incorrect PIN. Wait 30 seconds.");
            } else {
                status.setText("Incorrect PIN. Try again.");
            }
            return;
        }
        failures = 0;
        if (step == Step.CHANGE) {
            step = Step.NEW;
            showStep();
            return;
        }
        dialog.dismiss();
        Context context = dialog.getContext();
        if (step == Step.OPEN) {
            try {
                dialog.getOwnerActivity().startActivityForResult(launch, -1);
            } catch (RuntimeException unavailable) {
                Toast.makeText(context, "App unavailable", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, step == Step.REMOVE ? "App PIN removed" : "App PIN saved",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
