package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;
import static com.jeremykenedy.firetv.ui.DashboardRotation.*;

public final class DashboardActivity extends CardActivity {
    private int editing = -1;
    private int minute;
    private SharedPreferences prefs;
    private LinearLayout body;
    private TextView message;
    private Set<String> snapshot;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Dashboard rotation");
        prefs = DashboardRotation.prefs(this);
        body = scrollBody();
        List<String> order = getIntent().getStringArrayListExtra("order");
        if (order == null || order.isEmpty() || order.size() > HomeContentOrderRules.LIMIT) {
            finish();
            return;
        }
        snapshot = HomeContentOrderRules.encode(order);
        render(0);
    }

    private void render(int focus) {
        body.removeAllViews();
        editing = -1;
        final String mode = mode(prefs);
        String hint = DAILY.equals(mode) ? "Choose a saved dashboard to set its start time. Times follow this TV (" + TimeZone.getDefault().getID() + ")."
                : TIMER.equals(mode) ? "Remote input restarts the interval. Select Home layout to switch to a daily schedule or keep one dashboard."
                : REGULAR.equals(mode) ? "Save an order, move a widget or card and save another. Select Home layout to choose how to use them."
                : "This dashboard stays on Home until you change the layout. Your daily start times are saved.";
        message = text(hint, 17, MUTED);
        message.setPadding(0, 0, 0, dp(10));
        body.addView(message);
        addButton(body, button("Home layout: " + label(mode), new View.OnClickListener() {
            @Override public void onClick(View v) { chooseLayout(); }
        }));
        final int seconds = prefs.getInt("seconds", 30);
        addButton(body, button("Rotation interval: " + seconds + " seconds", new View.OnClickListener() {
            @Override public void onClick(View v) {
                int next = seconds == 15 ? 30 : seconds == 30 ? 60 : seconds == 60 ? 300 : 15;
                prefs.edit().putInt("seconds", next).apply();
                render(1);
            }
        }));
        for (int i = 0; i < NAMES.length; i++) {
            final int index = i;
            final String name = NAMES[i];
            Set<String> order = prefs.getStringSet(name, null);
            String label = order == null ? "Save current order as " + name
                    : "Dashboard " + name + (snapshot.equals(order) ? " (current order)" : " (saved)");
            if (order != null) label += "   Daily start " + clock(startMinute(prefs, i));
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

    private String label(String mode) {
        return Arrays.asList(NAMES).contains(mode) ? "Keep dashboard " + mode : mode;
    }

    private void chooseLayout() {
        final List<String> modes = new ArrayList<>(Arrays.asList(REGULAR, TIMER, DAILY));
        for (String name : NAMES) if (prefs.contains(name)) modes.add(name);
        String[] labels = new String[modes.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = label(modes.get(i));
        new AlertDialog.Builder(this).setTitle("Home layout")
                .setSingleChoiceItems(labels, modes.indexOf(mode(prefs)), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        String selected = modes.get(which);
                        if ((TIMER.equals(selected) || DAILY.equals(selected)) && count() < 2) {
                            message.setText("Save two different orders first. You can keep a single saved dashboard on Home.");
                            return;
                        }
                        prefs.edit().putString("mode", selected).apply();
                        render(0);
                    }
                }).show();
    }

    private String clock(int value) {
        return String.format(Locale.ROOT, "%02d:%02d", value / 60, value % 60);
    }

    private boolean taken(int index, int value) {
        for (int i = 0; i < NAMES.length; i++) {
            if (i != index && prefs.contains(NAMES[i]) && startMinute(prefs, i) == value) return true;
        }
        return false;
    }

    private void editStart(final int index) {
        editing = index;
        minute = startMinute(prefs, index);
        body.removeAllViews();
        message = text("Use Left and Right to change the local time. Back cancels.", 17, MUTED);
        body.addView(message);
        TextView hours = field("Hour", 60);
        addButton(body, hours);
        addButton(body, field("Minute", 1));
        addButton(body, button("Save daily start for " + NAMES[index], new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (taken(index, minute)) {
                    message.setText("Another dashboard starts at " + clock(minute) + ". Choose a different time.");
                    return;
                }
                prefs.edit().putInt("start_" + NAMES[index], minute).apply();
                render(index + 2);
            }
        }));
        hours.requestFocus();
    }

    private TextView field(final String name, final int step) {
        final int limit = step == 60 ? 24 : 60;
        final TextView row = button(name + "   " + (minute / step % limit), new View.OnClickListener() {
            @Override public void onClick(View v) { adjust((TextView) v, name, step, limit, 1); }
        });
        row.setOnKeyListener(new View.OnKeyListener() {
            @Override public boolean onKey(View v, int key, KeyEvent event) {
                if (key != KeyEvent.KEYCODE_DPAD_LEFT && key != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                if (event.getAction() == KeyEvent.ACTION_DOWN)
                    adjust(row, name, step, limit, key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                return true;
            }
        });
        return row;
    }

    private void adjust(TextView row, String name, int step, int limit, int direction) {
        int old = minute / step % limit;
        int value = (old + direction + limit) % limit;
        minute += (value - old) * step;
        row.setText(name + "   " + value);
        message.setText("Dashboard " + NAMES[editing] + " starts at " + clock(minute) + " local time. Back cancels.");
    }

    @Override public void onBackPressed() {
        if (editing >= 0) render(editing + 2);
        else super.onBackPressed();
    }

    private int count() {
        int size = 0;
        for (String name : NAMES) if (prefs.contains(name)) size++;
        return size;
    }

    private void save(int index) {
        for (String name : NAMES) {
            if (snapshot.equals(prefs.getStringSet(name, null))) {
                message.setText("Dashboard " + name + " already has this order. Move a widget or card first.");
                return;
            }
        }
        int start = startMinute(prefs, index);
        while (taken(index, start)) start = (start + 60) % 1440;
        prefs.edit().putStringSet(NAMES[index], snapshot).putInt("start_" + NAMES[index], start).apply();
        render(index + 2);
    }

    private void actions(final int index) {
        final String name = NAMES[index];
        new AlertDialog.Builder(this).setTitle("Dashboard " + name)
                .setItems(new String[]{"Set daily start", "Replace with current order", "Remove dashboard", "Cancel"},
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                if (which == 0) editStart(index);
                                if (which == 1) save(index);
                                if (which == 2) {
                                    SharedPreferences.Editor edit = prefs.edit().remove(name);
                                    String mode = mode(prefs);
                                    if (name.equals(mode) || (count() <= 2 && (DAILY.equals(mode) || TIMER.equals(mode))))
                                        edit.putString("mode", REGULAR);
                                    edit.apply();
                                    render(index + 2);
                                }
                            }
                        }).show();
    }
}
