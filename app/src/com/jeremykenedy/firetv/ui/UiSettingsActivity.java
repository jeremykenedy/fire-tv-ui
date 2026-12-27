package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public final class UiSettingsActivity extends CardActivity {
    private static final String[] IDLE_LABELS = {"Off", "10 seconds", "20 seconds", "30 seconds", "1 minute", "2 minutes", "5 minutes"};
    private TextView wallpaperIdle, wallpaperClock, wallpaperWeather, weatherHint;
    private static final String[] LAYOUT_NAMES = {"Classic", "Panorama", "App wall"};
    private TextView layout, layoutHint;
    private TextView columns, direction, maximumRows, transitions, focusStyle, focusBackground, focusBorder, focusGrowth, focusShadow, focusSpeed, borderOpacity, borderWidth;
    private LinearLayout body;
    private static final int[] FOCUS_COLORS = {
            0xffffffff, 0xff9ebcfa, 0xffbcacff, 0xffffcd78, 0xffffa9a2, 0xff263a5c
    };
    private static final String[] FOCUS_COLOR_LABELS = {
            "White", "Light blue", "Lavender", "Amber", "Coral", "Deep blue"
    };

    public static void open(Context context) {
        context.startActivity(new Intent(context, UiSettingsActivity.class));
    }

    public static void openAppFocus(Context context) {
        context.startActivity(appFocusIntent(context));
    }

    static Intent appFocusIntent(Context context) {
        return new Intent(context, UiSettingsActivity.class).putExtra("app_focus", true);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (getIntent().getBooleanExtra("app_focus", false)) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.rgb(35, 35, 35)));
            title("App hover and focus");
            body = scrollBody();
            body.addView(text("Adjust the highlight for apps and folders. Choose Border only for an outline without a fill.", 18, MUTED));
            addFocusSizes(body);
            addFocusStyle(body);
            refreshFocus();
            restoreFocus(state, focusGrowth);
            return;
        }
        title("Layout and focus");
        body = scrollBody();
        layout = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseLayout(); }
        });
        layout.setTag(LauncherLayout.STYLE);
        addButton(body, layout);
        layoutHint = text("", 18, MUTED);
        body.addView(layoutHint);
        TextView loader = button("Home loader", new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(UiSettingsActivity.this, LoaderActivity.class));
            }
        });
        loader.setTag("home_loader");
        addButton(body, loader);
        wallpaperIdle = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseWallpaperIdle(); }
        });
        wallpaperIdle.setTag(WallpaperIdle.KEY);
        addButton(body, wallpaperIdle);
        body.addView(text("Hide Home controls after inactivity. Press a direction or Select once to bring them back. Screensaver timing stays the same.", 16, MUTED));
        wallpaperClock = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseWallpaperClock(); }
        });
        wallpaperClock.setTag(WallpaperClock.KEY);
        addButton(body, wallpaperClock);
        wallpaperWeather = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                WidgetPrivacy.toggleWallpaperWeather(UiSettingsActivity.this);
                refreshColumns();
            }
        });
        wallpaperWeather.setTag("wallpaper_weather");
        addButton(body, wallpaperWeather);
        weatherHint = text("Uses the first Hourly Forecast widget on Home. Choose a city and use Standard widget privacy to see current conditions.", 16, MUTED);
        body.addView(weatherHint);
        TextView tracks = button(TrackStrip.label(this), new View.OnClickListener() {
            @Override public void onClick(View view) { TrackStrip.choose(UiSettingsActivity.this, (TextView) view); }
        });
        tracks.setTag("track_strip");
        addButton(body, tracks);
        body.addView(text("Show each new track briefly on Home. Optionally use Rewind and Fast Forward for previous and next. Requires notification access and standard widget privacy.", 16, MUTED));
        TextView shelf = button(ShortcutShelf.label(this), new View.OnClickListener() {
            @Override public void onClick(View view) { ShortcutShelf.choose(UiSettingsActivity.this, (TextView) view); }
        });
        shelf.setTag(ShortcutShelf.ID);
        addButton(body, shelf);
        body.addView(text("Use Menu on Home for a second row of shortcuts. This replaces the usual Menu action on Home while enabled.", 16, MUTED));
        columns = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                int style = LauncherLayout.style(DeviceSettings.prefs(UiSettingsActivity.this));
                if (style != 0) chooseLayoutSize(style == 1);
                else chooseColumns();
            }
        });
        columns.setTag(LauncherLayout.COLUMNS);
        addButton(body, columns);
        direction = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseDirection(); }
        });
        maximumRows = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseMaximumRows(); }
        });
        direction.setTag(LauncherLayout.DIRECTION);
        maximumRows.setTag(LauncherLayout.MAX_ROWS);
        addButton(body, direction);
        addButton(body, maximumRows);
        int percent = DeviceSettings.prefs(this).getInt(LauncherText.SETTING, 0);
        TextView textSize = button("Text size: " + LauncherText.label(percent), new View.OnClickListener() {
            @Override public void onClick(View view) { chooseTextSize(view, percent); }
        });
        textSize.setTag(LauncherText.SETTING);
        addButton(body, textSize);
        TextView privacy = button(WidgetPrivacy.label(this), new View.OnClickListener() {
            @Override public void onClick(View v) { WidgetPrivacy.choose(UiSettingsActivity.this, (TextView) v); }
        });
        privacy.setTag("widget_privacy");
        addButton(body, privacy);
        body.addView(text("Limit calendar, reminder, feed, photo and other personal details on Home. Anyone can still open a widget. This choice stays on this TV.", 16, MUTED));
        refreshColumns();
        body.addView(text("Choose how settings pages open and close. Default keeps the current behavior.", 16, MUTED));
        transitions = button(transitionLabel(), new View.OnClickListener() {
            @Override public void onClick(View view) {
                MenuMotion.choose(UiSettingsActivity.this, new Runnable() {
                    @Override public void run() {
                        transitions.setText(transitionLabel());
                        transitions.requestFocus();
                    }
                });
            }
        });
        transitions.setTag(MenuMotionOptions.SETTING);
        addButton(body, transitions);
        body.addView(text("Default keeps your existing highlight. Border only leaves the icon background unchanged. Color and border adds a fill behind the artwork.", 16, MUTED));
        addFocusStyle(body);
        focusBackground = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                chooseFocusColor(IconFocus.BACKGROUND, "Focus fill color", focusBackground);
            }
        });
        focusBorder = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                chooseFocusColor(IconFocus.BORDER, "Focus border color", focusBorder);
            }
        });
        focusBackground.setTag(IconFocus.BACKGROUND);
        focusBorder.setTag(IconFocus.BORDER);
        addButton(body, focusBackground);
        addButton(body, focusBorder);
        addFocusSizes(body);
        refreshFocus();
        restoreFocus(state, layout);
    }

    private String transitionLabel() {
        return "Settings transitions: " + MenuMotion.label(this) + motionStatus();
    }

    private String motionStatus() {
        return DeviceSettings.prefs(this).getBoolean(MenuMotionOptions.REDUCED, false)
                ? " (paused by Reduce motion)" : "";
    }

    private void restoreFocus(Bundle state, View fallback) {
        View focus = state == null ? null : body.findViewWithTag(state.getString("focused_control"));
        if (focus == null || !focus.requestFocus()) fallback.requestFocus();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        View focus = body.findFocus();
        if (focus != null && focus.getTag() instanceof String) {
            state.putString("focused_control", (String) focus.getTag());
        }
        super.onSaveInstanceState(state);
    }

    private void addFocusStyle(LinearLayout body) {
        focusStyle = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseFocusStyle(); }
        });
        focusStyle.setTag(IconFocus.STYLE);
        addButton(body, focusStyle);
    }

    private void addFocusSizes(LinearLayout body) {
        focusGrowth = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseFocusSize(false); }
        });
        focusShadow = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseFocusSize(true); }
        });
        focusGrowth.setTag(IconFocus.GROWTH);
        focusShadow.setTag(IconFocus.SHADOW_SIZE);
        addButton(body, focusGrowth);
        addButton(body, focusShadow);
        focusSpeed = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseFocusSpeed(); }
        });
        borderOpacity = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseBorderOpacity(); }
        });
        focusSpeed.setTag(IconFocus.DURATION);
        borderOpacity.setTag(IconFocus.BORDER_OPACITY);
        addButton(body, focusSpeed);
        addButton(body, borderOpacity);
        borderWidth = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseBorderWidth(); }
        });
        borderWidth.setTag(IconFocus.BORDER_WIDTH);
        addButton(body, borderWidth);
    }

    private void chooseLayout() {
        String[] labels = {"Classic (your settings)", "Panorama (one row along the bottom)", "App wall (vertical grid)"};
        new AlertDialog.Builder(this).setTitle("Home layout")
                .setSingleChoiceItems(labels, LauncherLayout.style(DeviceSettings.prefs(this)),
                    new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface dialog, int which) {
                            if (!saveLayout(LauncherLayout.STYLE, which == 0 ? null : LauncherLayout.STYLES[which])) return;
                            dialog.dismiss();
                            layout.requestFocus();
                        }
                    }).setNegativeButton("Cancel", null).show();
    }

    private int idleChoice() {
        int delay = DeviceSettings.prefs(this).getInt(WallpaperIdle.KEY, 0);
        return Math.max(0, SavedSetupSettings.IDLE_TIMES.indexOf(delay));
    }

    private void chooseWallpaperIdle() {
        new AlertDialog.Builder(this).setTitle("Show wallpaper after")
                .setSingleChoiceItems(IDLE_LABELS, idleChoice(), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (!saveLayout(WallpaperIdle.KEY, which == 0 ? null : SavedSetupSettings.IDLE_TIMES.get(which))) return;
                        dialog.dismiss();
                        wallpaperIdle.requestFocus();
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseWallpaperClock() {
        new AlertDialog.Builder(this).setTitle("Wallpaper clock")
                .setSingleChoiceItems(WallpaperClock.OPTIONS, WallpaperClock.choice(this), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (!saveLayout(WallpaperClock.KEY, which == 0 ? null : which)) return;
                        dialog.dismiss();
                        wallpaperClock.requestFocus();
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void refreshColumns() {
        SharedPreferences prefs = DeviceSettings.prefs(this);
        int style = LauncherLayout.style(prefs);
        wallpaperIdle.setText("Show wallpaper after: " + IDLE_LABELS[idleChoice()]);
        wallpaperClock.setVisibility(idleChoice() == 0 ? View.GONE : View.VISIBLE);
        wallpaperClock.setText("Wallpaper clock: " + WallpaperClock.OPTIONS[WallpaperClock.choice(this)]);
        boolean showWeather = idleChoice() != 0 && WallpaperClock.choice(this) != 0;
        wallpaperWeather.setVisibility(showWeather ? View.VISIBLE : View.GONE);
        weatherHint.setVisibility(wallpaperWeather.getVisibility());
        wallpaperWeather.setText("Wallpaper weather: " + (WidgetPrivacy.wallpaperWeather(this) ? "On" : "Off"));
        layout.setText("Home layout: " + LAYOUT_NAMES[style]);
        layoutHint.setText(style == 0 ? "Choose the number of apps per row and the scroll direction."
                : style == 1 ? "Scroll sideways through your apps. Switch to Classic to restore your previous layout."
                : "Scroll up and down through a compact grid. Classic keeps your original settings.");
        direction.setVisibility(style == 0 ? View.VISIBLE : View.GONE);
        boolean horizontal = LauncherLayout.horizontal(prefs);
        columns.setText((horizontal ? "Visible apps per row: " : "Apps per row: ") + LauncherLayout.columns(prefs)
                + (prefs.contains(LauncherLayout.COLUMNS) ? "" : " (Auto / default)"));
        if (style == 1) columns.setText("Visible apps in Panorama: " + LauncherLayout.columns(prefs));
        if (style == 2) columns.setText("Apps per row in App wall: " + LauncherLayout.columns(prefs));
        direction.setText("App scrolling: " + (horizontal ? "Horizontal" : "Vertical (Default)"));
        int rows = prefs.getInt(LauncherLayout.MAX_ROWS, 0);
        maximumRows.setText("Maximum rows (horizontal): "
                + (rows == 0 ? "Auto / default (1)" : LauncherLayout.maximumRows(prefs)));
        maximumRows.setVisibility(style == 0 && horizontal ? View.VISIBLE : View.GONE);
    }

    private void chooseTextSize(final View control, final int percent) {
        String[] labels = new String[LauncherText.SIZES.size() + 1];
        labels[0] = LauncherText.label(0);
        for (int i = 1; i < labels.length; i++) labels[i] = LauncherText.label(LauncherText.SIZES.get(i - 1));
        new AlertDialog.Builder(this).setTitle("Text size in Fire TV UI")
                .setSingleChoiceItems(labels, LauncherText.SIZES.indexOf(percent) + 1,
                        new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        int next = which == 0 ? 0 : LauncherText.SIZES.get(which - 1);
                        if (next != percent && !saveLayout(LauncherText.SETTING, next == 0 ? null : next)) return;
                        dialog.dismiss();
                        control.requestFocus();
                        if (next != percent) recreate();
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseDirection() {
        final String[] labels = {"Vertical (Default)", "Horizontal"};
        new AlertDialog.Builder(this).setTitle("App scrolling")
                .setSingleChoiceItems(labels, LauncherLayout.horizontal(DeviceSettings.prefs(this)) ? 1 : 0,
                        new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (saveLayout(LauncherLayout.DIRECTION, which == 0 ? null : "horizontal")) {
                            dialog.dismiss();
                            direction.requestFocus();
                        }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseMaximumRows() {
        String[] labels = {"Auto / default (1)", "1", "2", "3", "4", "5", "6"};
        int selected = DeviceSettings.prefs(this).getInt(LauncherLayout.MAX_ROWS, 0);
        if (selected < 0 || selected > 6) selected = 0;
        new AlertDialog.Builder(this).setTitle("Maximum rows")
                .setSingleChoiceItems(labels, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (saveLayout(LauncherLayout.MAX_ROWS, which == 0 ? null : which)) {
                            dialog.dismiss();
                            maximumRows.requestFocus();
                        }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private boolean saveLayout(String key, Object value) {
        try {
            LayoutSave.save(DeviceSettings.prefs(this), key, value);
        } catch (IllegalStateException failure) {
            error(failure);
            return false;
        }
        refreshColumns();
        return true;
    }

    private void chooseLayoutSize(boolean panorama) {
        String[] choices = panorama
                ? new String[] {"4 (Largest tiles)", "5 (Default)", "6", "7", "8 (Smallest tiles)"}
                : new String[] {"5 (Largest tiles)", "6", "7 (Default)", "8", "9", "10 (Smallest tiles)"};
        final int first = panorama ? 4 : 5;
        final int defaultSize = panorama ? LauncherLayout.DEFAULT_COLUMNS : LauncherLayout.DEFAULT_WALL;
        final String key = panorama ? LauncherLayout.PANORAMA : LauncherLayout.WALL;
        new AlertDialog.Builder(this).setTitle(panorama ? "Visible apps in Panorama" : "Apps per row in App wall")
                .setSingleChoiceItems(choices, LauncherLayout.columns(DeviceSettings.prefs(this)) - first,
                    new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface dialog, int which) {
                            int count = which + first;
                            if (saveLayout(key, count == defaultSize ? null : count)) {
                                dialog.dismiss();
                                columns.requestFocus();
                            }
                        }
                    }).setNegativeButton("Cancel", null).show();
    }

    private void chooseColumns() {
        final String[] labels = new String[LauncherLayout.PRESETS.length + 2];
        SharedPreferences prefs = DeviceSettings.prefs(this);
        int current = prefs.getInt(LauncherLayout.COLUMNS, 0);
        int selected = current == 0 ? 0 : labels.length - 1;
        labels[0] = "Auto / default (5)";
        for (int i = 0; i < LauncherLayout.PRESETS.length; i++) {
            labels[i + 1] = Integer.toString(LauncherLayout.PRESETS[i]);
            if (LauncherLayout.PRESETS[i] == current) selected = i + 1;
        }
        labels[labels.length - 1] = "Custom...";
        new AlertDialog.Builder(this).setTitle(LauncherLayout.horizontal(prefs)
                ? "Visible apps per row" : "Apps per row")
                .setSingleChoiceItems(labels, selected, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int index) {
                if (index == labels.length - 1) {
                    dialog.dismiss();
                    customColumns();
                } else if (saveColumns(index == 0 ? null : LauncherLayout.PRESETS[index - 1])) {
                    dialog.dismiss();
                }
            }
        }).setNegativeButton("Cancel", null).show();
    }

    private void customColumns() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setText(LauncherLayout.columns(DeviceSettings.prefs(this)).toString());
        input.selectAll();
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Custom apps per row")
                .setMessage("Enter a whole number from 3 to 12.").setView(input)
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface shown) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        try {
                            int value = LauncherLayout.parseColumns(input.getText().toString());
                            if (saveColumns(value)) dialog.dismiss();
                        } catch (IllegalArgumentException invalid) {
                            input.setError(invalid.getMessage());
                            input.requestFocus();
                        }
                    }
                });
            }
        });
        dialog.show();
    }

    private boolean saveColumns(Integer value) {
        if (!saveLayout(LauncherLayout.COLUMNS, value)) return false;
        columns.requestFocus();
        return true;
    }

    private void refreshFocus() {
        String selected = IconFocus.style(this);
        String label = IconFocus.LABELS[0];
        for (int i = 0; i < IconFocus.STYLES.length; i++) {
            if (IconFocus.STYLES[i].equals(selected)) label = IconFocus.LABELS[i];
        }
        focusStyle.setText("Focus style: " + label);
        refreshFocusSizes();
        if (focusBackground == null) return;
        focusBackground.setText("Fill color (Color and border): " + hex(IconFocus.color(
                this, IconFocus.BACKGROUND, IconFocus.DEFAULT_BACKGROUND)));
        focusBorder.setText("Border color (custom styles): " + hex(IconFocus.color(
                this, IconFocus.BORDER, IconFocus.DEFAULT_BORDER)));
    }

    private void refreshFocusSizes() {
        int growth = IconFocus.growth(this), shadow = IconFocus.shadow(this);
        focusGrowth.setText("App focus growth: " + (growth == 0 ? "Off" : growth + "%")
                + (DeviceSettings.prefs(this).contains(IconFocus.GROWTH) ? "" : " (Default)"));
        focusShadow.setText("App focus shadow: " + (shadow == 0 ? "Off" : shadow == 18
                ? "Default" : shadow == 28 ? "Large" : shadow == 38 ? "Extra large" : shadow + " dp"));
        int duration = IconFocus.duration(this), opacity = IconFocus.borderOpacity(this);
        focusSpeed.setText("App focus speed: " + (duration == IconFocus.FAST_MS ? "Fast (Default)"
                : duration == IconFocus.NORMAL_MS ? "Normal" : "Slow") + motionStatus());
        int width = IconFocus.borderWidth(this);
        borderWidth.setText("Focused border width: " + width + " dp"
                + (width == IconFocus.DEFAULT_BORDER_WIDTH ? " (Default)" : ""));
        borderOpacity.setText("Focused border opacity: " + (opacity == 0 ? "Off" : opacity + "%")
                + (DeviceSettings.prefs(this).contains(IconFocus.BORDER_OPACITY) ? "" : " (Default)"));
    }

    private void chooseFocusSize(final boolean shadow) {
        final String[] labels = shadow ? new String[]{"Off", "Default", "Large", "Extra large"}
                : new String[]{"Default (18%)", "Off", "6%", "12%", "24%", "30%"};
        final int[] values = shadow ? new int[]{0, 18, 28, 38} : new int[]{18, 0, 6, 12, 24, 30};
        int current = shadow ? IconFocus.shadow(this) : IconFocus.growth(this);
        int selected = -1;
        for (int i = 0; i < values.length; i++) if (values[i] == current) selected = i;
        new AlertDialog.Builder(this).setTitle(shadow ? "App focus shadow" : "App focus growth")
                .setSingleChoiceItems(labels, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            if (shadow) IconFocus.setShadow(UiSettingsActivity.this, values[which]);
                            else IconFocus.setGrowth(UiSettingsActivity.this, which == 0 ? null : values[which]);
                            dialog.dismiss();
                            refreshFocusSizes();
                            (shadow ? focusShadow : focusGrowth).requestFocus();
                        } catch (IllegalStateException failed) { error(failed); }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseFocusSpeed() {
        final int[] values = {IconFocus.FAST_MS, IconFocus.NORMAL_MS, IconFocus.SLOW_MS};
        int current = IconFocus.duration(this), selected = current == values[1] ? 1 : current == values[2] ? 2 : 0;
        new AlertDialog.Builder(this).setTitle("App focus speed")
                .setSingleChoiceItems(new String[]{"Fast (Default)", "Normal", "Slow"}, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            IconFocus.setDuration(UiSettingsActivity.this, values[which]);
                            dialog.dismiss();
                            refreshFocusSizes();
                            focusSpeed.requestFocus();
                        } catch (IllegalStateException failed) { error(failed); }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseBorderWidth() {
        String[] labels = new String[IconFocus.MAX_BORDER_WIDTH];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = (i + 1) + " dp" + (i + 1 == IconFocus.DEFAULT_BORDER_WIDTH ? " (Default)" : "");
        }
        new AlertDialog.Builder(this).setTitle("Focused border width")
                .setSingleChoiceItems(labels, IconFocus.borderWidth(this) - 1, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            IconFocus.setBorderWidth(UiSettingsActivity.this, which + 1);
                            dialog.dismiss();
                            refreshFocusSizes();
                            borderWidth.requestFocus();
                        } catch (IllegalStateException failed) { error(failed); }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseBorderOpacity() {
        final int[] values = {90, 0, 25, 50, 75, 100};
        int selected = -1, current = IconFocus.borderOpacity(this);
        for (int i = 0; i < values.length; i++) if (values[i] == current) selected = i;
        new AlertDialog.Builder(this).setTitle("Focused border opacity")
                .setSingleChoiceItems(new String[]{"Default (90%)", "Off", "25%", "50%", "75%", "100%"}, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            IconFocus.setBorderOpacity(UiSettingsActivity.this, which == 0 ? null : values[which]);
                            dialog.dismiss();
                            refreshFocusSizes();
                            borderOpacity.requestFocus();
                        } catch (IllegalStateException failed) { error(failed); }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseFocusStyle() {
        int selected = 0;
        String current = IconFocus.style(this);
        for (int i = 0; i < IconFocus.STYLES.length; i++) {
            if (IconFocus.STYLES[i].equals(current)) selected = i;
        }
        new AlertDialog.Builder(this).setTitle("Icon focus style")
                .setSingleChoiceItems(IconFocus.LABELS, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            IconFocus.setStyle(UiSettingsActivity.this, IconFocus.STYLES[which]);
                            dialog.dismiss();
                            refreshFocus();
                            focusStyle.requestFocus();
                        } catch (IllegalStateException failed) {
                            error(failed);
                        }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void chooseFocusColor(final String key, final String title, final TextView control) {
        String[] labels = new String[FOCUS_COLORS.length + 2];
        labels[0] = "Default: " + hex(defaultColor(key));
        for (int i = 0; i < FOCUS_COLORS.length; i++) {
            labels[i + 1] = FOCUS_COLOR_LABELS[i] + ": " + hex(FOCUS_COLORS[i]);
        }
        labels[labels.length - 1] = "Custom hex color...";
        new AlertDialog.Builder(this).setTitle(title).setItems(labels, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                if (which == FOCUS_COLORS.length + 1) {
                    customFocusColor(key, title, control);
                } else {
                    saveFocusColor(key, which == 0 ? defaultColor(key) : FOCUS_COLORS[which - 1], control);
                }
            }
        }).setNegativeButton("Cancel", null).show();
    }

    private void customFocusColor(final String key, String title, final TextView control) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        input.setSingleLine(true);
        input.setText(hex(IconFocus.color(this, key, defaultColor(key))));
        input.selectAll();
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title)
                .setMessage("Enter six hexadecimal digits, such as #9EBCFA.").setView(input)
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface shown) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        String value = input.getText().toString().trim();
                        if (!value.matches("#?[0-9a-fA-F]{6}")) {
                            input.setError("Enter six hexadecimal digits, such as #9EBCFA.");
                            input.requestFocus();
                            return;
                        }
                        if (saveFocusColor(key, Color.parseColor(value.startsWith("#") ? value : "#" + value), control)) {
                            dialog.dismiss();
                        }
                    }
                });
            }
        });
        dialog.show();
    }

    private boolean saveFocusColor(String key, int color, TextView control) {
        try {
            IconFocus.setColor(this, key, color);
            refreshFocus();
            control.requestFocus();
            return true;
        } catch (IllegalStateException failed) {
            error(failed);
            return false;
        }
    }

    private static int defaultColor(String key) {
        return IconFocus.BACKGROUND.equals(key) ? IconFocus.DEFAULT_BACKGROUND : IconFocus.DEFAULT_BORDER;
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xffffff);
    }

}
