package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.hardware.input.InputManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.InputFilter;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RemoteButtonsActivity extends CardActivity implements InputManager.InputDeviceListener {
    private static final String INTRO = "Learn a shortcut to choose its app, or test a button without making changes.";
    private static final String[] BUTTON_NAMES = {
        "Disney+", "Netflix", "Prime Video", "Hulu", "YouTube", "Amazon Music", "Peacock",
        "Paramount+", "Max", "Other name"
    };
    private static final RemoteButtons shortcuts = new RemoteButtons();
    private static boolean listening;

    public static boolean filterShortcut(Context context, KeyEvent event) {
        if (listening || event == null || !RemoteButtons.eligible(event)
                || !RemoteButtons.fireRemote(event.getDevice())) return false;
        return shortcuts.dispatch(context, event, true);
    }

    public static boolean hasFireMappings(Context context) {
        for (RemoteButtons.Button button : RemoteButtons.saved(context)) {
            if (button.vendor == 0x0171 && button.product == 0x0424) return true;
        }
        return false;
    }

    private void refreshFilter() {
        shortcuts.cancel();
        if (!HomeControl.useHomeKey(DeviceSettings.prefs(this)))
            sendBroadcast(new Intent(getPackageName() + ".PREFS_CHANGED").setPackage(getPackageName()));
    }

    private final Handler handler = new Handler();
    private LinearLayout body;
    private TextView status;
    private TextView countdown;
    private boolean testing;
    private RemoteButtons.Button pressed;
    private long downTime, deadline;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (needsSetup(fireRemotes())) {
                render(INTRO);
                return;
            }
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
        render(INTRO);
    }

    private String deviceState = "";

    @Override protected void onResume() {
        super.onResume();
        getSystemService(InputManager.class).registerInputDeviceListener(this, handler);
        refreshDevices();
    }

    @Override protected void onPause() {
        getSystemService(InputManager.class).unregisterInputDeviceListener(this);
        if (countdown != null) render("Listening stopped. No mapping was saved.");
        super.onPause();
    }

    @Override public void onInputDeviceAdded(int id) { refreshDevices(); }
    @Override public void onInputDeviceChanged(int id) { refreshDevices(); }
    @Override public void onInputDeviceRemoved(int id) { refreshDevices(); }

    private static String state(List<InputDevice> remotes) {
        StringBuilder state = new StringBuilder();
        for (InputDevice device : remotes) {
            state.append(device.getDescriptor()).append(':').append(FireRemoteLayout.active(device)).append(';');
        }
        return state.toString();
    }

    private void refreshDevices() {
        if (!deviceState.equals(state(fireRemotes()))) render(INTRO);
    }

    private void addSlot(String title, View.OnClickListener action) {
        TextView row = button(title, action);
        // A focusable-in-touch-mode row consumes the first tap just to take focus.
        row.setFocusableInTouchMode(false);
        addButton(body, row);
    }

    private void addSlots(InputDevice device, List<RemoteButtons.Button> mappings) {
        for (int i = 0; i < 4; i++) {
            final RemoteButtons.Button slot = RemoteButtons.slot(device, i);
            final String label = "App button " + (i + 1);
            boolean assigned = false;
            for (final RemoteButtons.Button saved : mappings) {
                if (!saved.id.equals(slot.id)) continue;
                String name = label.equals(saved.label) ? label : label + "  |  " + saved.label;
                addSlot(name + " opens " + appLabel(saved.app), new View.OnClickListener() {
                    @Override public void onClick(View view) { edit(saved); }
                });
                assigned = true;
                break;
            }
            if (!assigned) {
                addSlot(label + "  |  Choose app", new View.OnClickListener() {
                    @Override public void onClick(View view) { chooseApp(slot, label); }
                });
            }
        }
    }

    private static List<InputDevice> fireRemotes() {
        List<InputDevice> remotes = new ArrayList<>();
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice device = InputDevice.getDevice(id);
            if (RemoteButtons.fireRemote(device)) remotes.add(device);
        }
        return remotes;
    }

    private static boolean needsSetup(List<InputDevice> remotes) {
        for (InputDevice device : remotes) {
            if (!FireRemoteLayout.active(device)) return true;
        }
        return false;
    }

    private void setupGuide() {
        String guide = "https://github.com/jeremykenedy/fire-tv-ui/blob/main/docs/device-controls.md#remote-buttons";
        LinearLayout row = new LinearLayout(this);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(8), dp(16), dp(8));
        row.addView(new TrackingCode(this, guide, "Remote button setup guide"), dp(182), dp(182));
        TextView help = text("Scan for the setup guide. Use a computer to enable the app buttons with ADB, then check again. Home stays separate.", 16, INK);
        help.setPadding(dp(16), 0, 0, 0);
        row.addView(help, new LinearLayout.LayoutParams(0, -2, 1));
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(row);
        AlertDialog guideDialog = new AlertDialog.Builder(this).setTitle("Set up the four app buttons")
                .setView(scroll)
                .setPositiveButton("Check again", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { render(INTRO); }
                }).setNegativeButton("Back", null).show();
        guideDialog.getButton(AlertDialog.BUTTON_POSITIVE).requestFocus();
    }

    private void render(String message) {
        listening = false;
        handler.removeCallbacks(tick);
        countdown = null;
        pressed = null;
        body.removeAllViews();
        status = text(message, 20, INK);
        status.setPadding(0, 0, 0, dp(14));
        body.addView(status);
        List<InputDevice> remotes = fireRemotes();
        deviceState = state(remotes);
        boolean setup = needsSetup(remotes);
        boolean absent = remotes.isEmpty() && DeviceSettings.isFireTv(this);
        boolean slots = !remotes.isEmpty();
        boolean updated = !INTRO.equals(message);
        if (setup) {
            status.setText((updated ? message + " " : "") + "Choose apps now. Finish setup before pressing the printed keys or the factory apps may open.");
        } else if (absent) {
            status.setText("No supported Amazon remote detected. Press a direction on the paired remote to wake it, then check again.");
        } else if (slots && !updated) {
            status.setText("Choose an app for each button. Use Learn to identify a printed key.");
        }
        List<RemoteButtons.Button> mappings = RemoteButtons.saved(this);
        List<String> connected = new ArrayList<>();
        for (InputDevice device : remotes) {
            connected.add(device.getDescriptor());
            addSlots(device, mappings);
        }
        if (setup) {
            addButton(body, button("Set up app buttons", view -> setupGuide()));
        }
        if (setup || absent) {
            addButton(body, button("Check again", view -> render(INTRO)));
        }
        if (!setup) {
            addButton(body, button("Learn a button", view -> begin(false)));
            addButton(body, button("Test a button", view -> begin(true)));
        }
        for (final RemoteButtons.Button saved : mappings) {
            if (connected.contains(saved.descriptor)) continue;
            addButton(body, button(saved.label + " (" + saved.device + ") opens " + appLabel(saved.app), new View.OnClickListener() {
                @Override public void onClick(View view) { edit(saved); }
            }));
        }
        if (!mappings.isEmpty()) {
            addButton(body, button("Restore all", new View.OnClickListener() {
                @Override public void onClick(View view) { restore(null); }
            }));
        }
        if (!setup && !absent) body.addView(text(slots ? "Use Learn to identify a printed button. Unassigned buttons keep their original action."
                : "Other supported remotes work on Fire TV UI Home with menus closed.", 17, MUTED));
        int focus = !slots && !absent && testing ? 2 : 1;
        body.getChildAt(focus).requestFocus();
    }

    private void begin(boolean test) {
        if (needsSetup(fireRemotes())) {
            render(INTRO);
            return;
        }
        testing = test;
        shortcuts.cancel();
        listening = true;
        body.removeAllViews();
        countdown = text("", 24, focusColor());
        body.addView(countdown);
        status = text("Press and release a printed app button on your remote now.", 21, INK);
        status.setPadding(0, dp(12), 0, dp(8));
        body.addView(status);
        body.addView(text(test ? "Testing shows the current app. You can then assign a different app or leave the shortcut unchanged."
                : "Next, name the button and choose the app it should open.", 18, MUTED));
        TextView hint = text("Back cancels without changing your shortcuts.", 17, MUTED);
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

    private void offerShortcut(final RemoteButtons.Button button) {
        for (RemoteButtons.Button saved : RemoteButtons.saved(this)) {
            if (!saved.id.equals(button.id)) continue;
            render(saved.label + " on " + saved.device + " opens " + appLabel(saved.app) + ".");
            edit(saved);
            return;
        }
        render("Shortcut detected on " + button.device + ".");
        if (!testing) {
            chooseName(button);
            return;
        }
        new AlertDialog.Builder(this).setTitle("App shortcut detected")
                .setMessage("Assign an app to this button on " + button.device + " without pressing it again.")
                .setNegativeButton("Done", null)
                .setPositiveButton("Assign app", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        chooseName(button);
                    }
                }).show();
    }

    private void chooseName(final RemoteButtons.Button button) {
        new AlertDialog.Builder(this).setTitle("Which name is printed on the button?")
                .setItems(BUTTON_NAMES, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (which == BUTTON_NAMES.length - 1) name(button);
                        else named(button, BUTTON_NAMES[which]);
                    }
                }).setNegativeButton("Cancel", null).show();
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
        offerShortcut(button);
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
                        named(button, label);
                    }
                });
            }
        });
        dialog.show();
    }

    private void named(RemoteButtons.Button button, String label) {
        if (button.app.isEmpty()) {
            chooseApp(button, label);
            return;
        }
        try {
            RemoteButtons.save(this, button, label, button.app);
            render(label + " opens " + appLabel(button.app) + ".");
        } catch (RuntimeException failed) {
            error(failed);
        }
    }

    private void chooseApp(final RemoteButtons.Button button, final String label) {
        cancelRowWork();
        String order = LauncherLayout.savedOrder(DeviceSettings.prefs(this));
        loadRow(() -> appChoices(order), apps -> showChoices(button, label, apps));
    }

    private Map<String, String> appChoices(String order) {
        Map<String, String> apps = new LinkedHashMap<>();
        for (String category : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
            for (ResolveInfo info : getPackageManager().queryIntentActivities(query, 0)) {
                if (Thread.currentThread().isInterrupted()) return apps;
                if (info.activityInfo == null || !info.activityInfo.exported) continue;
                String pkg = info.activityInfo.packageName;
                if (apps.containsKey(pkg) || RemoteButtons.launchIntent(this, pkg) == null) continue;
                apps.put(pkg, info.activityInfo.applicationInfo.loadLabel(getPackageManager()).toString());
            }
        }
        Map<String, String> sorted = new LinkedHashMap<>();
        for (String id : order.split(",")) {
            String title = apps.remove(id);
            if (title != null) sorted.put(id, title);
        }
        List<String> remaining = new ArrayList<>(apps.keySet());
        remaining.sort((left, right) -> apps.get(left).compareToIgnoreCase(apps.get(right)));
        for (String id : remaining) sorted.put(id, apps.get(id));
        return sorted;
    }

    private void showChoices(RemoteButtons.Button button, String label, Map<String, String> apps) {
        final List<String> packages = new ArrayList<>(apps.keySet());
        if (packages.isEmpty()) { status.setText("No launchable apps found. Nothing was saved."); return; }
        String[] labels = apps.values().toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Open an app with " + label).setItems(labels, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                try {
                    RemoteButtons.save(RemoteButtonsActivity.this, button, label, packages.get(which));
                    refreshFilter();
                    render(label + " now opens " + appLabel(packages.get(which)) + ".");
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
        new AlertDialog.Builder(this).setTitle(button.label + " opens " + appLabel(button.app))
                .setItems(new String[]{"Choose another app", "Change button name", "Restore factory"}, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                if (which == 0) chooseApp(button, button.label);
                else if (which == 1) chooseName(button);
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
                            refreshFilter();
                            render(button == null ? "All shortcuts removed." : button.label + " shortcut removed.");
                        } catch (RuntimeException failed) { error(failed); }
                    }
                }).show();
    }

}
