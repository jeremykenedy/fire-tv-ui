package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class HomeRecoveryActivity extends Activity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setBackgroundDrawableResource(android.R.color.black);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(32 * getResources().getDisplayMetrics().density);
        scroll.setFillViewport(true);
        body.setGravity(Gravity.CENTER_VERTICAL);
        body.setPadding(padding * 2, padding, padding * 2, padding);
        scroll.addView(body);
        setContentView(scroll);
        TextView title = new TextView(this);
        title.setText("Recover Home layout");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        body.addView(title);
        TextView explanation = new TextView(this);
        boolean failed = HomeRecoveryState.needed(HomeRecovery.state(this));
        Object layout = DeviceSettings.prefs(this).getAll().get("home_layout");
        boolean classic = layout == null || "classic".equals(layout);
        explanation.setText((failed ? "Home stopped during startup twice. " : "")
                + (classic ? "Classic Home is selected. " : "Try your current layout again or switch to Classic. ")
                + "Your app order, folders, icons, wallpaper and other settings stay saved.");
        explanation.setTextSize(19);
        explanation.setTextColor(Color.LTGRAY);
        explanation.setPadding(0, padding / 2, 0, padding / 2);
        body.addView(explanation);
        Button retry = action(body, "Try current layout", new View.OnClickListener() {
            @Override public void onClick(View view) { recover(0); }
        });
        if (!classic) action(body, "Use Classic Home", new View.OnClickListener() {
            @Override public void onClick(View view) { confirm(1); }
        });
        String previous = HomeRecoveryState.previous(HomeRecovery.state(this));
        if (classic && !previous.isEmpty()) {
            action(body, "Restore previous layout: " + ("dock".equals(previous) ? "Panorama" : "App wall"),
                    new View.OnClickListener() {
                        @Override public void onClick(View view) { confirm(2); }
                    });
        }
        retry.requestFocus();
    }

    private Button action(LinearLayout body, String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(18);
        button.setAllCaps(false);
        int unit = Math.round(8 * getResources().getDisplayMetrics().density);
        int[] focus = {android.R.attr.state_focused};
        int[] normal = {};
        StateListDrawable background = new StateListDrawable();
        background.addState(focus, surface(Color.WHITE, unit));
        background.addState(normal, surface(Color.rgb(43, 45, 50), unit));
        button.setBackground(background);
        button.setTextColor(new ColorStateList(new int[][] {focus, normal}, new int[] {Color.BLACK, Color.WHITE}));
        button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        button.setPadding(unit * 2, unit, unit * 2, unit);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = unit;
        body.addView(button, layout);
        return button;
    }

    private GradientDrawable surface(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private void confirm(final int choice) {
        AlertDialog prompt = new AlertDialog.Builder(this).setTitle(choice == 1 ? "Use Classic Home?" : "Restore previous layout?")
                .setMessage("Only the Home layout choice changes. Your apps, folders, order, icons, wallpaper and other settings stay saved.")
                .setNegativeButton("Cancel", null).setPositiveButton("Continue", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { recover(choice); }
                }).show();
        prompt.getButton(AlertDialog.BUTTON_NEGATIVE).requestFocus();
    }

    private void recover(int choice) {
        try {
            if (choice == 1) HomeRecoveryState.classic(DeviceSettings.prefs(this), HomeRecovery.state(this));
            else if (choice == 2) HomeRecoveryState.restore(DeviceSettings.prefs(this), HomeRecovery.state(this));
            else HomeRecoveryState.retry(HomeRecovery.state(this));
            HomeRecovery.openHome(this);
        } catch (RuntimeException failure) {
            new AlertDialog.Builder(this).setTitle("Could not recover Home")
                    .setMessage(failure.getMessage()).setPositiveButton("OK", null).show();
        }
    }
}
