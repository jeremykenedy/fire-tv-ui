package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.Date;

public final class SetupHealthActivity extends CardActivity {
    private final TextView[] details = new TextView[SetupHealth.SECTIONS.length];
    private LinearLayout body;
    private TextView checked;
    private String restore = "refresh";
    private boolean firstResume = true;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Setup health");
        if (state != null) restore = state.getString("focus", "refresh");
        body = scrollBody();
        body.addView(text("Refresh reads the current setup. Open a setting to make changes yourself.", 16, MUTED));
        addAction("Refresh setup checks", "refresh", new View.OnClickListener() {
            @Override public void onClick(View view) { refresh(); }
        });
        checked = text("", 15, MUTED);
        body.addView(checked);
        for (int i = 0; i < details.length; i++) {
            TextView title = text(SetupHealth.SECTIONS[i], 21, INK);
            title.setPadding(0, dp(16), 0, dp(6));
            body.addView(title);
            details[i] = text("", 17, MUTED);
            details[i].setPadding(0, 0, 0, dp(10));
            body.addView(details[i]);
            if (i == 0) {
                settingsAction("Default Home settings", "home", Settings.ACTION_HOME_SETTINGS,
                        "If your TV offers a default Home app picker, select Fire TV UI there. Fire TV uses Startup and protection for its Home routing choice. This check does not change that choice.");
                settingsAction("Accessibility settings", "accessibility", Settings.ACTION_ACCESSIBILITY_SETTINGS,
                        "Open Accessibility in the TV settings and inspect Fire TV UI's Home redirect and remote control services. Enable only the services you want. The health screen does not enable or restart them.");
            } else if (i == 1) {
                addAction("Remote button settings", "buttons", new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        startActivity(new Intent(SetupHealthActivity.this, RemoteButtonsActivity.class));
                    }
                });
            } else if (i == 2) {
                settingsAction("Notification access settings", "media", Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                        "If your TV exposes notification access, allow Fire TV UI only if you want media information or recommendation cards. This grants broad notification access. Start playback in an app that shares a media session, then refresh here.");
            } else {
                settingsAction("Android screensaver settings", "screensaver", Settings.ACTION_DREAM_SETTINGS,
                        "This TV does not expose Android screensaver settings. Use Fire TV UI's Screensavers page to inspect your selection. If setup permission is missing, connect this TV to Fire TV Toolkit and use its setup permission instructions.");
                addAction("Screensaver permission help", "permission", new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        help("Screensaver permission", DeviceSettings.canWrite(SetupHealthActivity.this)
                                ? "Already granted. Fire TV UI can change the screensaver and sleep timers."
                                : "To change the screensaver and sleep timers, connect this TV to Fire TV Toolkit and grant setup permission.");
                    }
                });
            }
        }
    }

    private void addAction(String label, String tag, View.OnClickListener click) {
        TextView action = button(label, click);
        action.setTag(tag);
        addButton(body, action);
    }

    private void settingsAction(final String label, String tag, final String action, final String instructions) {
        addAction(label, tag, new View.OnClickListener() {
            @Override public void onClick(View view) {
                try {
                    Intent settings = SetupHealth.settings(SetupHealthActivity.this, action);
                    if (settings != null) {
                        startActivity(settings);
                        return;
                    }
                } catch (RuntimeException unavailable) {
                    // Keep instructions available when Fire OS hides or blocks a setting.
                }
                help(label, instructions);
            }
        });
    }

    private void help(String title, String message) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("Close", null).show();
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
        if (firstResume) {
            firstResume = false;
            View target = body.findViewWithTag(restore);
            if (target == null) target = body.findViewWithTag("refresh");
            target.requestFocus();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        View focused = getWindow().getDecorView().findFocus();
        state.putString("focus", focused != null && focused.getTag() instanceof String ? (String) focused.getTag() : restore);
        super.onSaveInstanceState(state);
    }

    private void refresh() {
        for (int i = 0; i < details.length; i++) details[i].setText(SetupHealth.read(this, i));
        checked.setText("Checked " + DateFormat.getTimeInstance().format(new Date()));
    }
}
