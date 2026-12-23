package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Set;

public final class DashboardActivity extends CardActivity {
    private SharedPreferences prefs;
    private LinearLayout body;
    private TextView message;
    private Set<String> snapshot;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Dashboard rotation");
        prefs = DashboardRotation.prefs(this);
        body = scrollBody();
        java.util.List<String> order = getIntent().getStringArrayListExtra("order");
        if (order == null || order.isEmpty() || order.size() > HomeContentOrderRules.LIMIT) {
            finish();
            return;
        }
        snapshot = HomeContentOrderRules.encode(order);
        render(0);
    }

    private void render(int focus) {
        body.removeAllViews();
        message = text("Save this order, move widgets or cards, then save another order. Only their positions change. Remote input restarts the timer.", 17, MUTED);
        message.setPadding(0, 0, 0, dp(10));
        body.addView(message);
        final boolean enabled = prefs.getBoolean("enabled", false);
        addButton(body, button("Rotate on Home: " + (enabled ? "On" : "Off"), new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!enabled && count() < 2) {
                    message.setText("Save two different orders before starting rotation.");
                    return;
                }
                prefs.edit().putBoolean("enabled", !enabled).apply();
                render(0);
            }
        }));
        final int seconds = prefs.getInt("seconds", 30);
        addButton(body, button("Change every " + seconds + " seconds", new View.OnClickListener() {
            @Override public void onClick(View v) {
                int next = seconds == 15 ? 30 : seconds == 30 ? 60 : seconds == 60 ? 300 : 15;
                prefs.edit().putInt("seconds", next).apply();
                render(1);
            }
        }));
        for (int i = 0; i < DashboardRotation.NAMES.length; i++) {
            final int index = i;
            final String name = DashboardRotation.NAMES[i];
            Set<String> order = prefs.getStringSet(name, null);
            String label = order == null ? "Save current order as " + name
                    : "Dashboard " + name + (snapshot.equals(order) ? " (current order)" : " (saved)");
            addButton(body, button(label, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!prefs.contains(name)) save(index);
                    else actions(index);
                }
            }));
        }
        addButton(body, button("Back to arrange widgets and cards", new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        }));
        body.getChildAt(focus + 1).requestFocus();
    }

    private int count() {
        int size = 0;
        for (String name : DashboardRotation.NAMES) if (prefs.contains(name)) size++;
        return size;
    }

    private void save(int index) {
        for (String name : DashboardRotation.NAMES) {
            if (snapshot.equals(prefs.getStringSet(name, null))) {
                message.setText("Dashboard " + name + " already has this order. Move a widget or card first.");
                return;
            }
        }
        prefs.edit().putStringSet(DashboardRotation.NAMES[index], snapshot).apply();
        render(index + 2);
    }

    private void actions(final int index) {
        final String name = DashboardRotation.NAMES[index];
        new AlertDialog.Builder(this).setTitle("Dashboard " + name)
                .setItems(new String[]{"Cancel", "Replace with current order", "Remove from rotation"},
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                if (which == 1) save(index);
                                if (which == 2) {
                                    SharedPreferences.Editor edit = prefs.edit().remove(name);
                                    if (count() <= 2) edit.putBoolean("enabled", false);
                                    edit.apply();
                                    render(index + 2);
                                }
                            }
                        }).show();
    }
}
