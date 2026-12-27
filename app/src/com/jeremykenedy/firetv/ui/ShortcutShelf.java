package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.media.tv.TvContract;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

final class ShortcutShelf {
    static final String ID = "home_shelf";
    private static final String ENABLED = "menu_opens_shelf";
    private final Activity home;
    private final QuickActions actions;
    private Dialog dialog;
    private String last;

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("quick_actions", Context.MODE_PRIVATE);
    }

    static boolean enabled(Context context) {
        return prefs(context).getBoolean(ENABLED, false);
    }

    static String label(Context context) {
        return "Shortcut shelf: " + (enabled(context) ? "Menu on Home" : "Off");
    }

    static void choose(final Activity activity, final TextView button) {
        new AlertDialog.Builder(activity).setTitle("Shortcut shelf")
                .setSingleChoiceItems(new String[]{"Off", "Menu on Home", "Edit shortcuts"},
                        enabled(activity) ? 1 : 0, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        if (which != 2) {
                            prefs(activity).edit().putBoolean(ENABLED, which == 1).apply();
                            button.setText(label(activity));
                        }
                        if (which == 2 || (which == 1 && new QuickActions(activity, ID).selected().isEmpty())) {
                            HomeWidget.open(activity, "QuickActions", ID);
                        }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    ShortcutShelf(Activity home) {
        this.home = home;
        actions = new QuickActions(home, ID);
    }

    void dismiss() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
    }

    void show() {
        dismiss();
        List<String> keys = actions.selected();
        if (keys.isEmpty()) {
            HomeWidget.open(home, "QuickActions", ID);
            return;
        }
        dialog = new Dialog(home);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = AppearancePresets.panelColor(DeviceSettings.prefs(home)
                .getInt(AppearancePresets.PANEL_FOCUS, Color.WHITE));
        LinearLayout panel = new LinearLayout(home);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(32), dp(16), dp(32), dp(28));
        panel.setBackgroundColor(accent == Color.WHITE ? 0xf5121924 : AppearancePresets.panelBackground(accent));
        TextView heading = new TextView(home);
        heading.setText("Shortcut shelf");
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(accent);
        heading.setTextSize(21);
        heading.setPadding(0, 0, 0, dp(12));
        panel.addView(heading);
        HorizontalScrollView scroll = new HorizontalScrollView(home);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(home);
        scroll.addView(row);
        panel.addView(scroll);
        View focus = null;
        for (String key : keys) {
            View item = add(row, key, accent);
            if (key.equals(last)) focus = item;
        }
        add(row, null, accent);
        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM);
        window.setDimAmount(0.28f);
        window.setLayout(-1, -2);
        dialog.show();
        (focus == null ? row.getChildAt(0) : focus).requestFocus();
    }

    private View add(LinearLayout row, final String key, final int accent) {
        final TextView tile = new TextView(home);
        tile.setFocusable(true);
        tile.setGravity(Gravity.CENTER);
        tile.setMaxLines(2);
        tile.setEllipsize(TextUtils.TruncateAt.END);
        tile.setPadding(dp(12), dp(10), dp(12), dp(10));
        tile.setTextSize(17);
        tile.setTextColor(Color.WHITE);
        tile.setText(key == null ? "Edit shortcuts" : actions.label(key));
        final GradientDrawable highlight = surface(0x20ffffff);
        tile.setBackground(highlight);
        if (key != null) {
            Intent intent = actions.resolve(key);
            if (intent == null) tile.setText(actions.label(key) + " (unavailable)");
            else {
                Drawable icon = icon(intent);
                if (icon != null) {
                    icon.setBounds(0, 0, dp(44), dp(44));
                    tile.setCompoundDrawables(null, icon, null, null);
                    tile.setCompoundDrawablePadding(dp(6));
                }
            }
        }
        tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View view, boolean focused) {
                highlight.setColor(focused ? accent : 0x20ffffff);
                tile.setTextColor(focused ? 0xff101620 : Color.WHITE);
            }
        });
        tile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                dismiss();
                last = key;
                if (key == null) HomeWidget.open(home, "QuickActions", ID);
                else if (!actions.open(home, key)) {
                    Toast.makeText(home, "Shortcut unavailable. Choose Edit shortcuts to remove it.", Toast.LENGTH_LONG).show();
                }
            }
        });
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(166), -1);
        size.setMarginEnd(dp(10));
        row.addView(tile, size);
        return tile;
    }

    private Drawable icon(Intent intent) {
        if (intent.getData() != null && TvContract.isChannelUriForPassthroughInput(intent.getData())) {
            return home.getDrawable(android.R.drawable.ic_menu_slideshow);
        }
        ActivityInfo info = intent.resolveActivityInfo(home.getPackageManager(), 0);
        return info == null ? null : info.loadIcon(home.getPackageManager());
    }

    private GradientDrawable surface(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(12));
        shape.setColor(color);
        return shape;
    }

    private int dp(int value) {
        return Math.round(value * home.getResources().getDisplayMetrics().density);
    }
}
