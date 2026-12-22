package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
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
    private TextView countdown;
    private boolean testing;
    private RemoteButtons.Button pressed;
    private long downTime, deadline;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long remaining = deadline - SystemClock.elapsedRealtime();
            if (remaining <= 0) {
                render(pressed == null ? "No supported shortcut received. Try another app button or remote."
                        : "The button release was missing. Try a short press.");
                return;
            }
            countdown.setText((testing ? "Test" : "Learn") + " a button  |  " + ((remaining + 999) / 1000) + "s left");
            handler.postDelayed(this, Math.min(1000, remaining));
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        title("Remote buttons");
        body = scrollBody();
        render("Learn a shortcut to choose its app, or test a button without making changes.");
    }

    private void render(String message) {
        handler.removeCallbacks(tick);
        countdown = null;
        pressed = null;
        body.removeAllViews();
        status = text(message, 20, INK);
        status.setPadding(0, 0, 0, dp(14));
        body.addView(status);
        TextView learn = button("Learn a button", new View.OnClickListener() {
            @Override public void onClick(View view) { begin(false); }
        });
        addButton(body, learn);
        TextView test = button("Test a button", new View.OnClickListener() {
            @Override public void onClick(View view) { begin(true); }
        });
        addButton(body, test);
        List<RemoteButtons.Button> mappings = RemoteButtons.saved(this);
        for (final RemoteButtons.Button saved : mappings) {
            addButton(body, button(saved.label + " (" + saved.device + ") opens " + appLabel(saved.app), new View.OnClickListener() {
                @Override public void onClick(View view) { edit(saved); }
            }));
        }
        if (!mappings.isEmpty()) {
            addButton(body, button("Restore all", new View.OnClickListener() {
                @Override public void onClick(View view) { restore(null); }
            }));
        }
        body.addView(text("Shortcuts work on Fire TV UI Home with menus closed. Some TVs handle branded buttons themselves.", 17, MUTED));
        (testing ? test : learn).requestFocus();
    }

    private void begin(boolean test) {
        testing = test;
        body.removeAllViews();
        countdown = text("", 24, focusColor());
        body.addView(countdown);
        status = text("Press and release a printed app button on your remote now.", 21, INK);
        status.setPadding(0, dp(12), 0, dp(8));
        body.addView(status);
        body.addView(text(test ? "You’ll see what this button opens. Testing won’t change any shortcuts."
                : "Next, name the button and choose the app it should open.", 18, MUTED));
        TextView hint = text("If the original app opens, your TV may control that button. Press Back to cancel.", 17, MUTED);
        hint.setPadding(0, dp(8), 0, dp(18));
        body.addView(hint);
        TextView cancel = button("Cancel", new View.OnClickListener() {
            @Override public void onClick(View view) { cancelListening(); }
        });
        addButton(body, cancel);
        cancel.requestFocus();
        deadline = SystemClock.elapsedRealtime() + 15000;
        tick.run();
    }

    private void cancelListening() {
        render((testing ? "Test" : "Learning") + " cancelled. Nothing changed.");
    }

    @Override public void onBackPressed() {
        if (countdown != null) cancelListening();
        else super.onBackPressed();
    }

    private String testResult(RemoteButtons.Button button) {
        for (RemoteButtons.Button saved : RemoteButtons.saved(this)) {
            if (saved.id.equals(button.id)) return saved.label + " on " + saved.device + " opens " + appLabel(saved.app) + " from Home.";
        }
        return "Shortcut detected on " + button.device + ". Choose Learn a button to assign an app.";
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (countdown == null || !RemoteButtons.eligible(event)) return super.dispatchKeyEvent(event);
        RemoteButtons.Button button = RemoteButtons.received(event);
        if (button == null) {
            status.setText("This button could not be identified safely. Nothing changed.");
            return super.dispatchKeyEvent(event);
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                pressed = button;
                downTime = event.getDownTime();
                status.setText("Release the button to finish.");
            }
            return pressed != null && pressed.id.equals(button.id) && downTime == event.getDownTime();
        }
        if (event.getAction() != KeyEvent.ACTION_UP || pressed == null || !pressed.id.equals(button.id)
                || downTime != event.getDownTime()) return super.dispatchKeyEvent(event);
        if (event.isCanceled()) {
            cancelListening();
            return true;
        }
        render(testing ? testResult(button) : "Shortcut detected on " + button.device + ".");
        if (!testing) name(button);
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
                try {
                    RemoteButtons.save(RemoteButtonsActivity.this, button, label, packages.get(which));
                    render(label + " now opens " + appLabel(packages.get(which)) + " from Home.");
                }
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
                            render(button == null ? "All shortcuts removed." : button.label + " shortcut removed.");
                        } catch (RuntimeException failed) { error(failed); }
                    }
                }).show();
    }

    @Override protected void onPause() {
        if (countdown != null) {
            render("Listening stopped when you left. If the original app opened, try another button. Nothing changed.");
        }
        super.onPause();
    }
}
