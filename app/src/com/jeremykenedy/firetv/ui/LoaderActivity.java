package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.KeyEvent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import static com.jeremykenedy.firetv.ui.LoaderOptions.*;

public final class LoaderActivity extends CardActivity {
    private static final int PICK = 42;
    private static final String HINT = "Left or Right to preview. Select to see all choices. Back discards changes.";
    private final String[] designs = new String[OFF + 1];
    private final TextView[] controls = new TextView[LABELS.length];
    private LoaderOptions draft;
    private LoaderView preview;
    private LoaderImage image;
    private TextView name, number, status, apply;
    private boolean importing, imported, saving;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        int index = 0;
        for (String[] family : new String[][] {LuminousLoaders.NAMES, GlassLoaders.NAMES, CosmicLoaders.NAMES}) {
            for (String title : family) designs[index++] = title;
        }
        designs[CUSTOM] = "My image";
        designs[OFF] = "Off";
        draft = new LoaderOptions(DeviceSettings.prefs(this));
        if (state != null && state.getIntArray("draft") != null) {
            System.arraycopy(state.getIntArray("draft"), 0, draft.values, 0, draft.values.length);
        }
        title("Home loader");
        LinearLayout row = new LinearLayout(this);
        card.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout stage = new LinearLayout(this);
        stage.setGravity(Gravity.CENTER_HORIZONTAL);
        stage.setOrientation(LinearLayout.VERTICAL);
        stage.setPadding(dp(16), dp(14), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] {0xff192d45, 0xff080e21, 0xff171330});
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), 0xff45556a);
        stage.setBackground(bg);
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, -1, 1);
        left.rightMargin = dp(20);
        row.addView(stage, left);
        number = text("", 14, 0xff8cecff);
        number.setLetterSpacing(.1f);
        stage.addView(number);
        FrameLayout field = new FrameLayout(this);
        stage.addView(field, new LinearLayout.LayoutParams(-1, 0, 1));
        preview = new LoaderView(this, draft);
        field.addView(preview, new FrameLayout.LayoutParams(dp(140), dp(140), Gravity.CENTER));
        name = text("", 23, INK);
        name.setGravity(Gravity.CENTER);
        name.setTypeface(null, Typeface.BOLD);
        stage.addView(name);
        status = text("", 15, 0xffc2cfe6);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(10), 0, 0);
        stage.addView(status);
        ScrollView scroll = new ScrollView(this);
        scroll.setSmoothScrollingEnabled(false);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1.2f));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);
        addChoice(body, DESIGN);
        apply = button("Apply", v -> save());
        addButton(body, apply);
        addButton(body, button("Import a loader", v -> chooseFile()));
        for (int key = 1; key < LABELS.length; key++) addChoice(body, key);
        addButton(body, button("Preview defaults", v -> {
            draft.reset();
            refresh();
            controls[DESIGN].requestFocus();
            scroll.scrollTo(0, 0);
        }));
        refresh();
        controls[DESIGN].requestFocus();
        if (LoaderImage.saved(this).isFile()) read(null, null);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putIntArray("draft", draft.values);
    }

    private String[] choices(int key) { return key == DESIGN ? designs : CHOICES[key]; }

    private void addChoice(LinearLayout body, int key) {
        TextView control = button("", v -> new AlertDialog.Builder(this)
                .setTitle(LABELS[key]).setSingleChoiceItems(choices(key), draft.values[key], (dialog, which) -> {
                    dialog.dismiss();
                    select(key, which);
                }).setNegativeButton("Cancel", null).show());
        control.setOnKeyListener((v, code, event) -> {
            if (code != KeyEvent.KEYCODE_DPAD_LEFT && code != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                int n = choices(key).length;
                select(key, (draft.values[key] + n + (code == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1)) % n);
            }
            return true;
        });
        controls[key] = control;
        addButton(body, control);
    }

    private void select(int key, int value) {
        draft.values[key] = value;
        refresh();
    }

    private void refresh() {
        int design = draft.design();
        for (int k = 0; k < controls.length; k++) {
            controls[k].setText(LABELS[k] + "    " + choices(k)[draft.values[k]]);
        }
        number.setText(design == OFF ? "DISABLED" : design == CUSTOM ? "CUSTOM IMAGE"
                : "LIVE PREVIEW     " + (design + 1) + " / " + CUSTOM);
        name.setText(designs[design]);
        boolean missing = design == CUSTOM && image == null;
        preview.setVisibility(missing || design == OFF ? android.view.View.INVISIBLE : android.view.View.VISIBLE);
        int side = dp(draft.size());
        int[] placements = {Gravity.CENTER, Gravity.TOP | Gravity.CENTER_HORIZONTAL, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL,
                Gravity.BOTTOM | Gravity.LEFT, Gravity.BOTTOM | Gravity.RIGHT};
        preview.setLayoutParams(new FrameLayout.LayoutParams(side, side, placements[draft.values[POSITION]]));
        preview.changed();
        status.setText(missing ? "Choose Import a loader to add a GIF, PNG or JPEG." :
                design == OFF ? "Home will open without a loader." :
                draft.reduced ? "Reduce motion is on. Your loader will stay still." : HINT);
        apply.setEnabled(!missing && !importing);
        apply.setAlpha(apply.isEnabled() ? 1f : .5f);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        return saving || super.dispatchKeyEvent(event);
    }

    private void save() {
        if (importing || (draft.design() == CUSTOM && image == null)) return;
        if (imported && draft.design() == CUSTOM) {
            apply.setEnabled(false);
            saving = true;
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
            status.setText("Saving your loader...");
            new Thread(() -> {
                try {
                    image.store(getApplicationContext());
                    runOnUiThread(this::finishSaving);
                } catch (IOException | RuntimeException error) {
                    runOnUiThread(() -> {
                        saving = false;
                        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                        apply.setEnabled(true);
                        status.setText("Could not save the image. Check the free space on your TV.");
                    });
                }
            }, "save-loader").start();
        } else finishSaving();
    }

    private void finishSaving() {
        if (isFinishing() || isDestroyed()) return;
        draft.save(DeviceSettings.prefs(this));
        finish();
    }

    private void chooseFile() {
        if (importing) return;
        new AlertDialog.Builder(this).setTitle("Import a loader")
                .setMessage("Use an animated GIF, PNG or JPEG up to 512 by 512 pixels and 2 MB. Choose a file on this TV or send it to Downloads with Fire TV Toolkit. Apply saves a private copy.")
                .setPositiveButton("Choose file", (dialog, which) -> {
                    Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                            .setType("image/*").putExtra(Intent.EXTRA_MIME_TYPES,
                                    new String[]{"image/gif", "image/png", "image/jpeg"});
                    ResolveInfo target = getPackageManager().resolveActivity(picker, 0);
                    if (target != null && !"com.android.tv.frameworkpackagestubs".equals(target.activityInfo.packageName)) {
                        try { startActivityForResult(picker, PICK); return; }
                        catch (RuntimeException unavailable) { /* Use the local folders below. */ }
                    }
                    folders();
                }).setNeutralButton("TV folders", (dialog, which) -> folders())
                .setNegativeButton("Cancel", null).show();
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK || result != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri != null && "content".equals(uri.getScheme())) read(uri, null);
        else status.setText("Cannot open this file. Try TV folders.");
    }

    private void folders() {
        File local = getExternalFilesDir("Loaders");
        File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        ArrayList<File> files = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();
        for (File dir : new File[]{local, downloads}) {
            File[] list = dir == null ? null : dir.listFiles();
            if (list == null) continue;
            Arrays.sort(list);
            for (File f : list) {
                if (!f.isFile() || !f.getName().toLowerCase(Locale.ROOT).matches(".+\\.(gif|png|jpe?g)")) continue;
                try {
                    if (!dir.getCanonicalFile().equals(f.getCanonicalFile().getParentFile())) continue;
                } catch (IOException invalid) { continue; }
                names.add(dir.getName() + " / " + f.getName());
                files.add(f);
            }
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle("TV folders");
        if (files.isEmpty()) {
            dialog.setMessage("No readable images in Downloads or the app folder. Copy a GIF, PNG or JPEG to " +
                    (local == null ? downloads : local) + " and try again.");
        } else {
            dialog.setItems(names.toArray(new String[0]), (d, i) -> read(null, files.get(i)));
        }
        dialog.setNegativeButton("Cancel", null).show();
    }

    private void read(Uri uri, File file) {
        boolean chosen = uri != null || file != null;
        importing = true;
        apply.setEnabled(false);
        status.setText("Reading image...");
        LoaderImage.load(this, uri, file, loaded -> {
            if (isFinishing() || isDestroyed()) return;
            importing = false;
            if (loaded != null) {
                image = loaded;
                preview.custom(loaded);
                if (chosen) {
                    imported = true;
                    draft.values[DESIGN] = CUSTOM;
                }
            }
            refresh();
            if (loaded != null && chosen) apply.requestFocus();
            if (loaded == null) status.setText("Choose a valid GIF, PNG or JPEG up to 512 by 512 pixels and 2 MB.");
        });
    }
}
