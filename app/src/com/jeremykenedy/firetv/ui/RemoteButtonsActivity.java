package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputFilter;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RemoteButtonsActivity extends CardActivity {
    private final Handler handler = new Handler();
    private LinearLayout body;
    private TextView status;
    private boolean learning, testing;
    private RemoteButtons.Button pressed;
    private long downTime;
    private final Runnable timeout = new Runnable() {
        @Override public void run() {
            if (pressed != null) {
                status.setText("Release the button to finish learning or testing it. Back cancels.");
                return;
            }
            learning = testing = false;
            pressed = null;
            status.setText("No supported button detected. Nothing changed. Try another button or remote.");
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        title("Remote buttons");
        body = scrollBody();
        render();
    }

    private void render() {
        body.removeAllViews();
        body.addView(text("Choose which app a supported remote shortcut opens from Fire TV UI Home. These mappings apply only on Home. "
                + "Some buttons are handled by the TV and are unavailable here.", 18, MUTED));
        status = text("Select Learn a button, then press the shortcut you want to change.", 16, MUTED);
        body.addView(status);
        TextView learn = button("Learn a button", new View.OnClickListener() {
            @Override public void onClick(View view) { begin(false); }
        });
        addButton(body, learn);
        addButton(body, button("Test a button", new View.OnClickListener() {
            @Override public void onClick(View view) { begin(true); }
        }));
        for (final RemoteButtons.Button saved : RemoteButtons.saved(this)) {
            addButton(body, button(saved.label + " (" + saved.device + ") opens " + appLabel(saved.app), new View.OnClickListener() {
                @Override public void onClick(View view) { edit(saved); }
            }));
        }
        addButton(body, button("Restore all", new View.OnClickListener() {
            @Override public void onClick(View view) { restore(null); }
        }));
        learn.requestFocus();
    }

    private void begin(boolean test) {
        learning = !test;
        testing = test;
        pressed = null;
        status.setText("Press an app shortcut button within 15 seconds. Back cancels. If the TV opens the original app, the button was not captured here.");
        handler.removeCallbacks(timeout);
        handler.postDelayed(timeout, 15000);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if ((!learning && !testing) || !RemoteButtons.eligible(event.getKeyCode())) return super.dispatchKeyEvent(event);
        RemoteButtons.Button button = RemoteButtons.received(event);
        if (button == null) {
            status.setText("This button could not be identified safely. Nothing changed.");
            return super.dispatchKeyEvent(event);
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                pressed = button;
                downTime = event.getDownTime();
            }
            return pressed != null && pressed.id.equals(button.id) && downTime == event.getDownTime();
        }
        if (event.getAction() != KeyEvent.ACTION_UP || pressed == null || !pressed.id.equals(button.id)
                || downTime != event.getDownTime()) return super.dispatchKeyEvent(event);
        handler.removeCallbacks(timeout);
        boolean wasTesting = testing;
        learning = testing = false;
        pressed = null;
        if (event.isCanceled()) { status.setText("Button press cancelled. Nothing changed."); return true; }
        status.setText("Detected a shortcut from " + button.device
                + ". Confirm that the original app did not also open. These mappings apply only on Home.");
        if (!wasTesting) name(button);
        return true;
    }

    private void name(final RemoteButtons.Button button) {
        final EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Name this physical button")
                .setMessage("Enter the name printed on the button.")
                .setView(name).setNegativeButton("Cancel", null).setPositiveButton("Choose app", null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface ignored) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        String label = name.getText().toString().trim();
                        if (label.isEmpty()) { name.setError("Enter a button name."); return; }
                        dialog.dismiss();
                        chooseApp(button, label);
                    }
                });
            }
        });
        dialog.show();
    }

    private void chooseApp(final RemoteButtons.Button button, final String label) {
        Map<String, ResolveInfo> apps = new LinkedHashMap<>();
        for (String category : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
            for (ResolveInfo info : getPackageManager().queryIntentActivities(query, 0)) {
                if (info.activityInfo != null && info.activityInfo.exported
                        && RemoteButtons.launchIntent(this, info.activityInfo.packageName) != null)
                    apps.put(info.activityInfo.packageName, info);
            }
        }
        final List<String> packages = new ArrayList<>(apps.keySet());
        Collections.sort(packages, new Comparator<String>() {
            @Override public int compare(String left, String right) { return appLabel(left).compareToIgnoreCase(appLabel(right)); }
        });
        if (packages.isEmpty()) { status.setText("No launchable apps found. Nothing was saved."); return; }
        String[] labels = new String[packages.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = appLabel(packages.get(i));
        new AlertDialog.Builder(this).setTitle("Open an app with " + label).setItems(labels, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                try { RemoteButtons.save(RemoteButtonsActivity.this, button, label, packages.get(which)); render(); }
                catch (RuntimeException failed) { error(failed); }
            }
        }).setNegativeButton("Cancel", null).show();
    }

    private String appLabel(String app) {
        try { return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(app, 0)).toString(); }
        catch (android.content.pm.PackageManager.NameNotFoundException missing) { return app + " (unavailable)"; }
    }

    private void edit(final RemoteButtons.Button button) {
        new AlertDialog.Builder(this).setTitle(button.label).setItems(new String[]{"Choose another app", "Restore factory"}, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                if (which == 0) chooseApp(button, button.label);
                else restore(button);
            }
        }).setNegativeButton("Cancel", null).show();
    }

    private void restore(final RemoteButtons.Button button) {
        new AlertDialog.Builder(this).setTitle(button == null ? "Restore all button mappings?" : "Restore factory for " + button.label + "?")
                .setMessage("Removes only our selected button mappings. Original apps and other settings are preserved. Check the original actions with your physical remote afterward.")
                .setNegativeButton("Cancel", null).setPositiveButton(button == null ? "Restore all" : "Restore factory", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            if (button == null) RemoteButtons.restoreAll(RemoteButtonsActivity.this);
                            else RemoteButtons.restore(RemoteButtonsActivity.this, button);
                            render();
                        } catch (RuntimeException failed) { error(failed); }
                    }
                }).show();
    }

    @Override protected void onPause() {
        handler.removeCallbacks(timeout);
        learning = testing = false;
        pressed = null;
        super.onPause();
    }
}
