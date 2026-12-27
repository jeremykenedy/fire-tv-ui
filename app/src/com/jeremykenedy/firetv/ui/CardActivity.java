package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Shared TV card, focus treatment, and error presentation. */
public abstract class CardActivity extends Activity {
    protected LinearLayout card;
    private int panelFocus;
    private ExecutorService rowWorker;
    private FrameLayout root;
    private MenuBackgroundView menuBackground, menuOverlay;
    protected static final int INK = Color.WHITE;
    protected static final int MUTED = Color.rgb(207, 207, 207);

    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        applyTextSize(this, base);
    }

    public static void applyTextSize(Activity activity, Context base) {
        int percent = DeviceSettings.prefs(base).getInt(LauncherText.SETTING, 0);
        if (!LauncherText.SIZES.contains(percent)) return;
        Configuration override = new Configuration();
        override.fontScale = percent / 100f;
        activity.applyOverrideConfiguration(override);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        panelFocus = selectedPanelFocus();
        if (panelFocus != Color.WHITE) {
            String name = panelFocus == AppearancePresets.HIGH_CONTRAST ? "ContrastPanels" : "LagoonPanels";
            if (panelFocus == AppearancePresets.DUSK) name = "DuskPanels";
            if (panelFocus == AppearancePresets.EMBER) name = "EmberPanels";
            int theme = getResources().getIdentifier(name, "style", getPackageName());
            if (theme != 0) getTheme().applyStyle(theme, true);
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(0xff232323));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        root = new FrameLayout(this);
        FrameLayout page = new FrameLayout(this);
        page.setPadding(dp(32), dp(24), dp(32), dp(24));
        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(24), dp(20), dp(24), dp(20));
        page.addView(card, new FrameLayout.LayoutParams(-1, -1));
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        MenuMotion.apply(this, true);
    }

    @Override public void finish() {
        super.finish();
        MenuMotion.apply(this, false);
    }

    @Override protected void onResume() {
        super.onResume();
        refreshMenuBackground();
    }

    @Override protected void onPause() {
        cancelRowWork();
        if (menuBackground != null) menuBackground.menuResumed(false);
        if (menuOverlay != null) menuOverlay.menuResumed(false);
        super.onPause();
    }

    protected void cancelRowWork() {
        if (rowWorker != null) rowWorker.shutdownNow();
        rowWorker = null;
    }

    @Override protected void onDestroy() {
        cancelRowWork();
        super.onDestroy();
    }

    // A rebuilt list owns a new worker. Results from a previous list must not update it.
    protected <T> void loadRow(java.util.function.Supplier<T> read, java.util.function.Consumer<T> show) {
        if (rowWorker == null) rowWorker = Executors.newSingleThreadExecutor();
        ExecutorService worker = rowWorker;
        worker.execute(() -> {
            try {
                T result = read.get();
                runOnUiThread(() -> {
                    if (rowWorker == worker && !isFinishing() && !isDestroyed()) show.accept(result);
                });
            } catch (RuntimeException unavailable) {
                runOnUiThread(() -> {
                    if (rowWorker == worker && !isFinishing() && !isDestroyed()) error(unavailable);
                });
            }
        });
    }

    protected TextView storageSummary(String pkg, int size) {
        TextView label = text("Checking storage...", size, MUTED);
        loadRow(() -> PackageStorage.summary(this, pkg), label::setText);
        return label;
    }

    protected int selectedPanelFocus() {
        int color = DeviceSettings.prefs(this).getInt(AppearancePresets.PANEL_FOCUS, Color.WHITE);
        return AppearancePresets.panelColor(color);
    }

    protected int focusColor() {
        return panelFocus;
    }

    protected void refreshMenuBackground() {
        if (menuBackground == null && MenuBackgroundView.enabled(this)) {
            menuBackground = new MenuBackgroundView(this, false);
            root.addView(menuBackground, 0, new FrameLayout.LayoutParams(-1, -1));
        }
        if (menuOverlay == null && MenuBackgroundView.overlayEnabled(this)) {
            menuOverlay = new MenuBackgroundView(this, false, true);
            root.addView(menuOverlay, root.getChildCount() - 1, new FrameLayout.LayoutParams(-1, -1));
        }
        if (menuBackground != null) menuBackground.menuResumed(true);
        if (menuOverlay != null) menuOverlay.menuResumed(true);
        updatePanel();
    }

    private void updatePanel() {
        if (panelFocus == AppearancePresets.HIGH_CONTRAST) {
            GradientDrawable panel = background(Color.BLACK, 16);
            panel.setStroke(dp(2), Color.WHITE);
            card.setBackground(panel);
        } else if (panelFocus != Color.WHITE) {
            int tint = AppearancePresets.panelBackground(panelFocus);
            GradientDrawable panel = background((tint & 0x00ffffff) | 0xf3000000, 16);
            int stroke = panelFocus == AppearancePresets.DUSK ? 0xff574675
                    : panelFocus == AppearancePresets.EMBER ? 0xff774632 : 0xff2a4855;
            panel.setStroke(dp(1), stroke);
            card.setBackground(panel);
        } else {
            card.setBackground(background(MenuBackgroundView.enabled(this)
                    ? Color.argb(220, 28, 31, 42) : Color.rgb(59, 59, 59), 16));
        }
    }

    protected void title(String value) {
        TextView heading = text(value, 28, focusColor());
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(0, 0, 0, dp(8));
        card.addView(heading);
    }

    protected LinearLayout scrollBody() {
        ScrollView scroll = new ScrollView(this);
        // Keep the focused control visible during repeated D-pad presses.
        scroll.setSmoothScrollingEnabled(false);
        scroll.setFillViewport(true);
        card.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);
        return body;
    }

    protected TextView button(String label, View.OnClickListener action) {
        final TextView button = text(label, 17, INK);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(dp(14), dp(8), dp(14), dp(8));
        button.setMinHeight(dp(42));
        button.setFocusable(true);
        button.setFocusableInTouchMode(true);
        button.setClickable(true);
        final boolean contrast = panelFocus == AppearancePresets.HIGH_CONTRAST;
        final int idle = contrast ? 0xff1c1c1c : Color.argb(28, 255, 255, 255);
        final int activeText = contrast ? Color.BLACK : Color.rgb(35, 35, 35);
        final GradientDrawable highlight = background(idle, 8);
        button.setBackground(highlight);
        button.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean focused) {
                button.setTextColor(focused ? activeText : INK);
                highlight.setColor(focused ? focusColor() : idle);
            }
        });
        button.setOnClickListener(action);
        return button;
    }

    protected void addButton(LinearLayout body, TextView button) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(6);
        body.addView(button, params);
    }

    protected TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(panelFocus == AppearancePresets.HIGH_CONTRAST && color == MUTED ? INK : color);
        return view;
    }

    protected GradientDrawable background(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    protected int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    protected void error(Exception error) {
        new AlertDialog.Builder(this).setTitle("Could not complete the change")
                .setMessage(error.getMessage()).setPositiveButton("OK", null).show();
    }
}
