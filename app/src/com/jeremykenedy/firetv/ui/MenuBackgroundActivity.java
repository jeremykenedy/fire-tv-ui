package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MenuBackgroundActivity extends CardActivity {
    private static final String[] PANEL_NAMES = {"Default", "Lagoon", "High contrast", "Dusk", "Ember"};
    private static final Integer[] PANEL_COLORS = {null, AppearancePresets.LAGOON,
            AppearancePresets.HIGH_CONTRAST, AppearancePresets.DUSK, AppearancePresets.EMBER};
    private TextView undoPreset, reduceMotion, style, motion, speed, intensity, brightness, palette;
    private TextView overlay, overlayMotion, overlaySpeed, overlayIntensity, overlayOpacity, overlayPalette;
    private MenuBackgroundView preview, overlayPreview;
    private LinearLayout body;
    private Dialog fullPreview;

    public static void open(Context context) {
        context.startActivity(new Intent(context, MenuBackgroundActivity.class));
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        title("Backgrounds and overlays");
        body = scrollBody();
        body.addView(text("Keep your wallpaper and add a transparent overlay, or choose a full background. Each layer has its own motion and colors. The preview uses a neutral base.", 18, MUTED));
        FrameLayout sample = new FrameLayout(this);
        sample.setBackground(background(Color.rgb(34, 40, 51), 8));
        preview = new MenuBackgroundView(this, false);
        overlayPreview = new MenuBackgroundView(this, false, true);
        sample.addView(preview, new FrameLayout.LayoutParams(-1, -1));
        sample.addView(overlayPreview, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams previewSize = new LinearLayout.LayoutParams(dp(320), dp(180));
        previewSize.topMargin = dp(10); previewSize.bottomMargin = dp(10);
        body.addView(sample, previewSize);
        final TextView presets = button("Appearance presets", new View.OnClickListener() {
            @Override public void onClick(final View view) { choosePreset(view); }
        });
        presets.setTag("appearance_presets");
        addButton(body, presets);
        undoPreset = button("Undo last preset", new View.OnClickListener() {
            @Override public void onClick(View view) {
                new AlertDialog.Builder(MenuBackgroundActivity.this).setTitle("Undo last preset?")
                        .setMessage("Restore the background, overlay and focus settings from before the last preset. Your layout stays in place.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Undo", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                changePreset(presets, null);
                            }
                        }).show();
            }
        });
        undoPreset.setTag("undo_preset");
        addButton(body, undoPreset);
        TextView colors = button("Settings colors: " + PANEL_NAMES[panelIndex()], new View.OnClickListener() {
            @Override public void onClick(View view) { chooseSettingsColors(view); }
        });
        colors.setTag(AppearancePresets.PANEL_FOCUS);
        addButton(body, colors);
        reduceMotion = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                SharedPreferences prefs = DeviceSettings.prefs(MenuBackgroundActivity.this);
                boolean reduced = prefs.getBoolean(MenuMotionOptions.REDUCED, false);
                commit(prefs.edit().putBoolean(MenuMotionOptions.REDUCED, !reduced));
            }
        });
        reduceMotion.setTag(MenuMotionOptions.REDUCED);
        addButton(body, reduceMotion);
        body.addView(text("Pause backgrounds and overlays, skip settings transitions and make app focus instant. Turn off to resume your saved choices.", 16, MUTED));
        TextView holidays = button("Holiday themes", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseHoliday(); }
        });
        holidays.setTag("holiday_themes");
        addButton(body, holidays);
        style = choice(body, "Background", MenuBackgroundOptions.STYLE, MenuBackgroundOptions.LABELS, MenuBackgroundOptions.STYLES);
        motion = motion(body, MenuBackgroundOptions.FROZEN);
        speed = level(body, MenuBackgroundOptions.SPEED, "Background speed", MenuBackgroundOptions.SPEEDS);
        intensity = level(body, MenuBackgroundOptions.INTENSITY, "Background density", MenuBackgroundOptions.LEVELS);
        brightness = level(body, MenuBackgroundOptions.BRIGHTNESS, "Background brightness", MenuBackgroundOptions.LEVELS);
        palette = palette(body, false);
        body.addView(text("Transparent overlay", 22, INK));
        body.addView(text("Off removes only the overlay. Your background, wallpaper and app layout remain as they are.", 16, MUTED));
        String[] overlayLabels = MenuBackgroundOptions.LABELS.clone();
        overlayLabels[0] = "Off: no overlay";
        overlay = choice(body, "Overlay", MenuBackgroundOptions.OVERLAY, overlayLabels, MenuBackgroundOptions.STYLES);
        overlayMotion = motion(body, MenuBackgroundOptions.OVERLAY_FROZEN);
        overlaySpeed = level(body, MenuBackgroundOptions.OVERLAY_SPEED, "Overlay speed", MenuBackgroundOptions.SPEEDS);
        overlayIntensity = level(body, MenuBackgroundOptions.OVERLAY_INTENSITY, "Overlay density", MenuBackgroundOptions.LEVELS);
        overlayOpacity = level(body, MenuBackgroundOptions.OVERLAY_OPACITY, "Overlay opacity", MenuBackgroundOptions.LEVELS);
        overlayPalette = palette(body, true);
        refresh();
        View focus = state == null ? null : body.findViewWithTag(state.getString("focused_control"));
        if (focus == null || !focus.requestFocus()) style.requestFocus();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        View focus = body.findFocus();
        if (focus != null && focus.getTag() instanceof String) {
            state.putString("focused_control", (String) focus.getTag());
        }
        super.onSaveInstanceState(state);
    }

    private TextView choice(LinearLayout body, final String title, final String key,
            final String[] labels, final String[] values) {
        TextView control = button(title, new View.OnClickListener() {
            @Override public void onClick(final View view) {
                int selected = MenuBackgroundOptions.style(DeviceSettings.prefs(MenuBackgroundActivity.this).getString(key, "off"));
                final int[] order = MenuBackgroundOptions.pickerOrder();
                String[] choices = new String[order.length];
                int current = 0;
                for (int i = 0; i < order.length; i++) {
                    choices[i] = labels[order[i]];
                    if (order[i] == selected) current = i;
                }
                final DialogInterface.OnClickListener apply = new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (commit(DeviceSettings.prefs(MenuBackgroundActivity.this).edit().putString(key, values[order[which]]))) {
                            dialog.dismiss(); view.requestFocus();
                        }
                    }
                };
                final AlertDialog picker = new AlertDialog.Builder(MenuBackgroundActivity.this)
                        .setTitle(title + " (Menu to preview, Left/Right to page)")
                        .setSingleChoiceItems(choices, current, apply)
                        .setNegativeButton("Cancel", null).show();
                RemotePaging.enable(picker);
                picker.setOnKeyListener(new DialogInterface.OnKeyListener() {
                    @Override public boolean onKey(DialogInterface dialog, int code, KeyEvent event) {
                        if (code != KeyEvent.KEYCODE_MENU && code != KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) return false;
                        int row = picker.getListView().getSelectedItemPosition();
                        if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled() && row >= 0) {
                            browse(picker, row, MenuBackgroundOptions.OVERLAY.equals(key), choices, order, apply);
                        }
                        return true;
                    }
                });
            }
        });
        control.setTag(key);
        addButton(body, control);
        return control;
    }

    private void browse(final AlertDialog picker, final int row, final boolean isOverlay,
            final String[] choices, final int[] order, final DialogInterface.OnClickListener apply) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Material_NoActionBar_Fullscreen);
        fullPreview = dialog;
        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(Color.rgb(34, 40, 51));
        MenuBackgroundView base = new MenuBackgroundView(this, false);
        MenuBackgroundView top = new MenuBackgroundView(this, false, true);
        screen.addView(base);
        screen.addView(top);
        final MenuBackgroundView layer = isOverlay ? top : base;
        (isOverlay ? base : top).menuResumed(true);
        final TextView caption = text("", 18, Color.WHITE);
        caption.setGravity(Gravity.CENTER);
        caption.setBackground(background(0xe010141a, 12));
        caption.setPadding(dp(24), dp(10), dp(24), dp(10));
        FrameLayout.LayoutParams placement = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        placement.bottomMargin = dp(24);
        screen.addView(caption, placement);

        class Browser implements View.OnClickListener, View.OnKeyListener {
            int index = row;

            void show(int next) {
                index = (next + order.length) % order.length;
                layer.previewStyle(order[index]);
                caption.setText((isOverlay ? "Overlay" : "Background") + "   " + (index + 1) + " / " + order.length
                        + "     " + choices[index] + "\nLeft/Right to browse     Select to apply     Back to cancel");
            }

            @Override public boolean onKey(View view, int code, KeyEvent event) {
                if (code != KeyEvent.KEYCODE_DPAD_LEFT && code != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                    show(index + (code == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1));
                }
                return true;
            }

            @Override public void onClick(View view) {
                dialog.dismiss();
                apply.onClick(picker, index);
            }
        }
        final Browser browser = new Browser();
        browser.show(row);
        screen.setFocusable(true);
        screen.setOnKeyListener(browser);
        screen.setOnClickListener(browser);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface dismissed) {
                fullPreview = null;
                if (picker.isShowing()) picker.getListView().setSelection(browser.index);
            }
        });
        dialog.setContentView(screen);
        dialog.getWindow().setLayout(-1, -1);
        dialog.show();
        screen.requestFocus();
    }

    private TextView motion(LinearLayout body, final String key) {
        TextView control = button("Motion", new View.OnClickListener() {
            @Override public void onClick(final View view) {
                int selected = DeviceSettings.prefs(MenuBackgroundActivity.this).getBoolean(key, false) ? 1 : 0;
                new AlertDialog.Builder(MenuBackgroundActivity.this).setTitle("Motion")
                        .setSingleChoiceItems(new String[]{"Animated", "Still"}, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (commit(DeviceSettings.prefs(MenuBackgroundActivity.this).edit().putBoolean(key, which == 1))) {
                            dialog.dismiss(); view.requestFocus();
                        }
                    }
                }).setNegativeButton("Cancel", null).show();
            }
        });
        control.setTag(key);
        addButton(body, control);
        return control;
    }

    private TextView level(LinearLayout body, final String key, final String title, final int[] choices) {
        TextView control = button(title, new View.OnClickListener() {
            @Override public void onClick(final View view) {
                String[] labels = new String[choices.length];
                int current = DeviceSettings.prefs(MenuBackgroundActivity.this).getInt(key, 50), selected = 0;
                for (int i = 0; i < choices.length; i++) { labels[i] = choices[i] + "%"; if (choices[i] == current) selected = i; }
                new AlertDialog.Builder(MenuBackgroundActivity.this).setTitle(title).setSingleChoiceItems(labels, selected,
                        new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (commit(DeviceSettings.prefs(MenuBackgroundActivity.this).edit().putInt(key, choices[which]))) {
                            dialog.dismiss(); view.requestFocus();
                        }
                    }
                }).setNegativeButton("Cancel", null).show();
            }
        });
        control.setTag(key);
        addButton(body, control);
        return control;
    }

    private TextView palette(LinearLayout body, final boolean overlayLayer) {
        final String key = overlayLayer ? MenuBackgroundOptions.OVERLAY_PALETTE : MenuBackgroundOptions.PALETTE;
        TextView control = button("Colors", new View.OnClickListener() {
            @Override public void onClick(final View view) {
                String[] names = new String[HolidayThemes.ALL.length + 1];
                names[0] = "Original colors";
                for (int i = 0; i < HolidayThemes.ALL.length; i++) names[i + 1] = HolidayThemes.ALL[i].name;
                String current = DeviceSettings.prefs(MenuBackgroundActivity.this).getString(key, "");
                int selected = 0;
                for (int i = 0; i < HolidayThemes.ALL.length; i++) if (HolidayThemes.ALL[i].id.equals(current)) selected = i + 1;
                AlertDialog picker = new AlertDialog.Builder(MenuBackgroundActivity.this).setTitle("Colors (Left/Right to page)")
                        .setSingleChoiceItems(names, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        SharedPreferences.Editor edit = DeviceSettings.prefs(MenuBackgroundActivity.this).edit();
                        if (which == 0) edit.remove(key); else edit.putString(key, HolidayThemes.ALL[which - 1].id);
                        if (commit(edit)) { dialog.dismiss(); view.requestFocus(); }
                    }
                }).setNegativeButton("Cancel", null).show();
                RemotePaging.enable(picker);
            }
        });
        control.setTag(key);
        addButton(body, control);
        return control;
    }

    private void chooseHoliday() {
        String[] names = HolidayThemes.names();
        String[] choices = java.util.Arrays.copyOf(names, names.length + 1);
        choices[names.length] = "My own celebration";
        AlertDialog picker = new AlertDialog.Builder(this).setTitle("Holiday themes (Left/Right to page)")
                .setItems(choices, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                if (which < HolidayThemes.ALL.length) configureHoliday(HolidayThemes.ALL[which]);
                else new AlertDialog.Builder(MenuBackgroundActivity.this)
                        .setTitle("My own celebration")
                        .setMessage("Choose any background or overlay, colors and motion here. Then save the setup under your celebration's name in Saved setups.")
                        .setPositiveButton("Choose appearance", null).show();
            }
        }).setNegativeButton("Cancel", null).show();
        RemotePaging.enable(picker);
    }

    private int panelIndex() {
        int focus = selectedPanelFocus();
        for (int i = 1; i < PANEL_COLORS.length; i++) if (PANEL_COLORS[i] == focus) return i;
        return 0;
    }

    private void chooseSettingsColors(final View control) {
        final int current = panelIndex();
        new AlertDialog.Builder(this).setTitle("Settings colors")
                .setSingleChoiceItems(PANEL_NAMES, current, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        control.requestFocus();
                        if (which == current) return;
                        try {
                            SavedSetupSettings.apply(DeviceSettings.prefs(MenuBackgroundActivity.this),
                                    java.util.Collections.<String, Object>singletonMap(
                                            AppearancePresets.PANEL_FOCUS, PANEL_COLORS[which]));
                            recreate();
                        } catch (java.io.IOException failed) { error(failed); }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void choosePreset(final View control) {
        new AlertDialog.Builder(this).setTitle("Appearance presets")
                .setItems(AppearancePresets.NAMES, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, final int choice) {
                        new AlertDialog.Builder(MenuBackgroundActivity.this).setTitle(AppearancePresets.NAMES[choice])
                                .setMessage(AppearancePresets.DETAILS[choice]
                                        + "\n\nLayout and motion choices stay saved. Use Undo last preset before customizing this look.")
                                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) { control.requestFocus(); }
                                }).setNeutralButton("Save current setup first", new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) { SavedSetupsActivity.open(MenuBackgroundActivity.this); }
                                }).setPositiveButton("Apply", new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) {
                                        changePreset(control, choice);
                                    }
                                }).show();
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void changePreset(View control, Integer choice) {
        SharedPreferences prefs = DeviceSettings.prefs(this);
        int oldFocus = selectedPanelFocus();
        try {
            if (choice == null) PresetUndo.restore(prefs);
            else PresetUndo.apply(prefs, choice);
            control.requestFocus();
            if (oldFocus != selectedPanelFocus()) recreate();
            else refresh();
        } catch (java.io.IOException failed) { error(failed); }
    }

    private void configureHoliday(final HolidayThemes.Theme theme) {
        final boolean[] choices = {true, true, false};
        new AlertDialog.Builder(this).setTitle(theme.name)
                .setMultiChoiceItems(new String[]{"Transparent overlay over my current background", "Animated (off for still)", "Use coordinated icon colors"}, choices,
                        new DialogInterface.OnMultiChoiceClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which, boolean checked) { choices[which] = checked; }
                }).setNegativeButton("Cancel", null).setPositiveButton("Apply", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            HolidayThemeSettings.apply(MenuBackgroundActivity.this, theme.id, choices[0], choices[1], choices[2]);
                            refresh();
                            if (choices[2]) {
                                Intent home = getPackageManager().getLaunchIntentForPackage(getPackageName());
                                if (home != null) {
                                    home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(home); finish();
                                }
                            }
                        } catch (RuntimeException failed) { error(failed); }
                    }
                }).show();
    }

    private boolean commit(SharedPreferences.Editor edit) {
        if (!edit.commit()) { error(new IllegalStateException("The appearance could not be saved.")); return false; }
        refresh(); return true;
    }

    private void refresh() {
        refreshMenuBackground(); preview.refresh(); overlayPreview.refresh();
        SharedPreferences prefs = DeviceSettings.prefs(this);
        undoPreset.setVisibility(PresetUndo.available(prefs) ? View.VISIBLE : View.GONE);
        reduceMotion.setText("Reduce motion: " + (prefs.getBoolean(MenuMotionOptions.REDUCED, false) ? "On" : "Off"));
        int baseStyle = MenuBackgroundOptions.style(prefs.getString(MenuBackgroundOptions.STYLE, "off"));
        int overlayStyle = MenuBackgroundOptions.style(prefs.getString(MenuBackgroundOptions.OVERLAY, "off"));
        style.setText("Background: " + MenuBackgroundOptions.LABELS[baseStyle]);
        overlay.setText("Overlay: " + (overlayStyle == 0 ? "Off" : MenuBackgroundOptions.LABELS[overlayStyle]));
        refreshLayer(prefs, baseStyle, false, motion, speed, intensity, brightness, palette);
        refreshLayer(prefs, overlayStyle, true, overlayMotion, overlaySpeed, overlayIntensity, overlayOpacity, overlayPalette);
    }

    private void refreshLayer(SharedPreferences prefs, int selected, boolean overlayLayer, TextView motion,
            TextView speed, TextView density, TextView level, TextView colors) {
        boolean reduced = prefs.getBoolean(MenuMotionOptions.REDUCED, false);
        boolean frozen = prefs.getBoolean(overlayLayer ? MenuBackgroundOptions.OVERLAY_FROZEN : MenuBackgroundOptions.FROZEN, false);
        boolean movable = MenuBackgroundOptions.animated(selected);
        motion.setVisibility(movable && !reduced ? View.VISIBLE : View.GONE);
        motion.setText("Motion: " + (frozen || !movable ? "Still" : "Animated"));
        speed.setVisibility(movable && !reduced && !frozen ? View.VISIBLE : View.GONE);
        density.setVisibility(selected == 0 ? View.GONE : View.VISIBLE);
        level.setVisibility(selected == 0 ? View.GONE : View.VISIBLE);
        colors.setVisibility(selected == 0 ? View.GONE : View.VISIBLE);
        String prefix = overlayLayer ? "Overlay " : "Background ";
        speed.setText(prefix + "speed: " + prefs.getInt(overlayLayer ? MenuBackgroundOptions.OVERLAY_SPEED : MenuBackgroundOptions.SPEED, 50) + "%");
        density.setText(prefix + "density: " + prefs.getInt(overlayLayer ? MenuBackgroundOptions.OVERLAY_INTENSITY : MenuBackgroundOptions.INTENSITY, 50) + "%");
        level.setText(prefix + (overlayLayer ? "opacity: " : "brightness: ")
                + prefs.getInt(overlayLayer ? MenuBackgroundOptions.OVERLAY_OPACITY : MenuBackgroundOptions.BRIGHTNESS, 50) + "%");
        HolidayThemes.Theme theme = HolidayThemes.find(prefs.getString(overlayLayer ? MenuBackgroundOptions.OVERLAY_PALETTE : MenuBackgroundOptions.PALETTE, ""));
        colors.setText(prefix + "colors: " + (theme == null ? "Original" : theme.name));
    }

    @Override protected void onResume() {
        super.onResume(); preview.menuResumed(true); overlayPreview.menuResumed(true);
    }
    @Override protected void onPause() {
        if (fullPreview != null) fullPreview.dismiss();
        preview.menuResumed(false); overlayPreview.menuResumed(false); super.onPause();
    }
}
