package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.DialogInterface;
import android.view.View;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Named TV launcher setups, with remote-friendly actions and explicit restore scope. */
public final class SavedSetupsActivity extends CardActivity {
    private SavedSetupStore store;
    private LinearLayout body;
    private TextView status;
    private boolean busy;
    private String focusedSetup;
    private int focusedPosition;
    private int restoreOffset = -1;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    public static void open(Context context) {
        context.startActivity(new Intent(context, SavedSetupsActivity.class));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new SavedSetupStore(this);
        title("Saved setups");
        TextView description = text("Save your appearance, layout, app arrangement and card presentation. Switch back whenever you like.", 17, MUTED);
        description.setPadding(0, 0, 0, dp(10));
        card.addView(description);
        status = text("", 15, MUTED);
        card.addView(status);
        body = scrollBody();
        if (state != null) {
            focusedSetup = state.getString("focused_setup");
            focusedPosition = Math.max(0, state.getInt("focused_position", 0));
            restoreOffset = state.getInt("row_offset", -1);
        } else if (SettingsFocusReturn.setupId() != null) {
            focusedSetup = SettingsFocusReturn.setupId();
            restoreOffset = SettingsFocusReturn.setupOffset();
        }
        load(focusedSetup);
    }

    private void load(final String focusId) {
        execute("Loading saved setups...", new Job() { public Runnable run() throws Exception {
            final List<JSONObject> items = store.list();
            return new Runnable() { public void run() { render(items, focusId); } };
        } });
    }

    private void render(List<JSONObject> items, String focusId) {
        body.removeAllViews();
        TextView save = button("Save current setup", new View.OnClickListener() { public void onClick(View v) { nameDialog(null, false); } });
        save.setTag("");
        addButton(body, save);
        TextView focus = null;
        for (final JSONObject item : items) {
            String id = item.optString("id");
            String date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(item.optLong("savedAt")));
            TextView row = button(item.optString("name") + "\n" + date, new View.OnClickListener() { public void onClick(View v) { actions(item); } });
            row.setTag(id);
            addButton(body, row);
            if (id.equals(focusId)) focus = row;
        }
        TextView scope = text("TV power, sleep, Home protection, account connections and settings inside other apps stay as they are. Still wallpaper and icon images are copied to private TV storage. Video wallpapers keep their source reference, so the original video must remain accessible. Installed icon packs must remain installed. Setups are removed when Fire TV UI app data is cleared or the app is uninstalled.", 14, MUTED);
        scope.setPadding(0, dp(14), 0, 0);
        body.addView(scope);
        status.setText(items.isEmpty() ? "No saved setups yet. Choose Save current setup to create one."
                : items.size() + " of " + SavedSetupStore.MAX_SETUPS + " setups saved");
        if (focus == null) focus = (TextView) body.getChildAt(Math.min(focusedPosition, items.size()));
        focusedSetup = (String) focus.getTag();
        focusedPosition = body.indexOfChild(focus);
        focus.requestFocus();
        if (restoreOffset >= 0 && focusedSetup.equals(focusId)) {
            restoreRow(focus, restoreOffset);
        }
        restoreOffset = -1;
    }

    private void restoreRow(final View row, final int offset) {
        final View scroll = (View) body.getParent();
        row.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                view.removeOnLayoutChangeListener(this);
                if (!view.isFocused()) return;
                int available = Math.max(0, scroll.getHeight() - view.getHeight());
                scroll.scrollTo(0, view.getTop() - Math.min(offset, available));
            }
        });
    }

    private int rowOffset() {
        View row = body.findFocus();
        if (row == null) return -1;
        return Math.max(0, row.getTop() - ((View) body.getParent()).getScrollY());
    }

    private void rememberFocus() {
        View focused = body.findFocus();
        if (focused != null && focused.getTag() instanceof String) {
            focusedSetup = (String) focused.getTag();
            focusedPosition = body.indexOfChild(focused);
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        rememberFocus();
        state.putInt("row_offset", rowOffset());
        state.putString("focused_setup", focusedSetup);
        state.putInt("focused_position", focusedPosition);
        super.onSaveInstanceState(state);
    }

    private void actions(final JSONObject item) {
        rememberFocus();
        final String id = item.optString("id");
        new AlertDialog.Builder(this).setTitle(item.optString("name"))
                .setItems(new String[]{"Apply setup", "Apply appearance only", "Apply Home grid only", "Rename", "Update with current setup", "Delete"}, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int selected) {
                        if (selected == 0) applyDialog(item);
                        else if (selected == 1) confirm("Apply appearance from " + item.optString("name") + "?",
                                "Use the saved background, overlay, settings colors and app focus. Keep your wallpaper, layout, widgets and icons.",
                                "Apply", "Applying appearance...", new Job() {
                                    public Runnable run() throws Exception {
                                        store.applyAppearance(id);
                                        return returnHome(id);
                                    }
                                });
                        else if (selected == 2) gridDialog(item);
                        else if (selected == 3) nameDialog(item, true);
                        else if (selected == 4) confirm("Update saved setup?", "Replace this saved setup with your current UI settings?", "Update", "Updating saved setup...", new Job() {
                            public Runnable run() throws Exception {
                                store.save(item.getString("name"), id);
                                return new Runnable() { public void run() { load(id); } };
                            }
                        });
                        else confirm("Delete saved setup?", "Delete " + item.optString("name") + "? Your current TV setup will stay as it is.", "Delete", "Deleting saved setup...", new Job() {
                            public Runnable run() throws Exception {
                                store.delete(id);
                                return new Runnable() { public void run() { load(id); } };
                            }
                        });
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void nameDialog(final JSONObject item, final boolean rename) {
        rememberFocus();
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Setup name");
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(60)});
        if (item != null) input.setText(item.optString("name"));
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle(rename ? "Rename setup" : "Save current setup")
                .setView(input).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() { public void onShow(DialogInterface shown) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() { public void onClick(View view) {
                final String name = input.getText().toString();
                execute(rename ? "Renaming setup..." : "Saving current setup...", new Job() { public Runnable run() throws Exception {
                    final String id;
                    if (rename) { id = item.getString("id"); store.rename(id, name); }
                    else id = store.save(name, null);
                    return new Runnable() { public void run() { dialog.dismiss(); load(id); } };
                } });
            } });
        } });
        dialog.show();
        input.requestFocus();
    }

    private static String gridLabel(Map<String, ?> values) {
        Object style = values.get(LauncherLayout.STYLE);
        if ("dock".equals(style)) {
            Object count = values.get(LauncherLayout.PANORAMA);
            return "Panorama, " + (count == null ? LauncherLayout.DEFAULT_COLUMNS : count) + " across";
        }
        if ("wall".equals(style)) {
            Object count = values.get(LauncherLayout.WALL);
            return "App wall, " + (count == null ? LauncherLayout.DEFAULT_WALL : count) + " across";
        }
        Object columns = values.get(LauncherLayout.COLUMNS);
        String label = "Classic, " + (columns == null ? LauncherLayout.DEFAULT_COLUMNS : columns) + " across";
        if (!"horizontal".equals(values.get(LauncherLayout.DIRECTION))) return label + ", vertical";
        Object rows = values.get(LauncherLayout.MAX_ROWS);
        int limit = rows instanceof Integer ? Math.max(1, (Integer) rows) : 1;
        return label + ", horizontal, " + limit + (limit == 1 ? " row" : " rows");
    }

    private void gridDialog(JSONObject item) {
        final Map<String, Object> grid;
        final String id = item.optString("id");
        try {
            grid = SavedSetupSettings.grid(item.getJSONObject("settings"));
        } catch (org.json.JSONException invalid) {
            status.setText("This setup has no usable Home grid.");
            return;
        }
        Map<String, ?> current = DeviceSettings.prefs(this).getAll();
        Map<String, Object> next = new LinkedHashMap<>(current);
        next.putAll(grid);
        confirm("Apply Home grid only?", "Current: " + gridLabel(current) + "\nSaved: " + gridLabel(next)
                + "\n\nKeep app order, folders, widgets, wallpaper and icons.",
                "Apply grid", "Applying Home grid...", new Job() {
                    public Runnable run() throws Exception {
                        store.applyGrid(id, grid);
                        return returnHome(id);
                    }
                });
    }

    private void applyDialog(final JSONObject item) {
        final CheckBox icons = new CheckBox(this);
        icons.setText("Apply saved icons too");
        icons.setChecked(true);
        new AlertDialog.Builder(this).setTitle("Apply " + item.optString("name") + "?")
                .setMessage("This replaces your current UI setup. Save your current setup first if you want to return to it.")
                .setView(icons).setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", new DialogInterface.OnClickListener() { public void onClick(DialogInterface dialog, int which) {
                    final boolean includeIcons = icons.isChecked();
                    execute("Applying saved setup...", new Job() { public Runnable run() throws Exception {
                        store.apply(item.getString("id"), includeIcons);
                        return returnHome(item.optString("id"));
                    } });
                } }).show();
    }

    private Runnable returnHome(final String id) {
        return new Runnable() { public void run() {
            Intent home = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (home != null) {
                home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(home);
                finish();
            } else { refreshMenuBackground(); load(id); }
        } };
    }

    private void confirm(String heading, String message, String action, final String progress, final Job job) {
        new AlertDialog.Builder(this).setTitle(heading).setMessage(message)
                .setNegativeButton("Cancel", null).setPositiveButton(action, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) { execute(progress, job); }
                }).show();
    }

    private interface Job { Runnable run() throws Exception; }

    private void execute(String progress, final Job job) {
        if (busy) return;
        busy = true;
        final View previousFocus = body.findFocus();
        enableActions(false);
        status.setText(progress);
        worker.execute(new Runnable() { public void run() {
            try {
                final Runnable complete = job.run();
                runOnUiThread(new Runnable() { public void run() {
                    busy = false;
                    enableActions(true);
                    if (!isFinishing() && !isDestroyed()) complete.run();
                } });
            } catch (final Exception failure) {
                runOnUiThread(new Runnable() { public void run() {
                    busy = false;
                    enableActions(true);
                    if (!isFinishing() && !isDestroyed()) {
                        if (body.getChildCount() == 0) {
                            status.setText("Saved setups could not be loaded. Try again.");
                            TextView retry = button("Retry loading saved setups", new View.OnClickListener() {
                                public void onClick(View view) { load(focusedSetup); }
                            });
                            addButton(body, retry);
                            retry.requestFocus();
                        } else {
                            status.setText("Could not complete the change. Try again.");
                            if (previousFocus != null) previousFocus.requestFocus();
                        }
                        error(failure);
                    }
                } });
            }
        } });
    }

    private void enableActions(boolean enabled) {
        for (int i = 0; i < body.getChildCount(); i++) {
            View child = body.getChildAt(i);
            if (child.isClickable()) { child.setEnabled(enabled); child.setFocusableInTouchMode(enabled); }
        }
    }

    @Override public void onBackPressed() {
        if (busy) { status.setText("Finishing your setup change..."); return; }
        rememberFocus();
        SettingsFocusReturn.rememberSetup(focusedSetup, rowOffset());
        super.onBackPressed();
    }

    @Override protected void onDestroy() {
        worker.shutdown();
        super.onDestroy();
    }
}
