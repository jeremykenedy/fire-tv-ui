package com.jeremykenedy.firetv.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

public final class AgendaActivity extends CardActivity implements Runnable {
    private Agenda agenda;
    private TextView message, events, choose, zone, clear, page;
    private Agenda.Schedule schedule;
    private int offset, request;
    private boolean picking, openAfterGrant;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        agenda = new Agenda(this, id);
        title("Calendar Agenda");
        LinearLayout body = scrollBody();
        message = text("", 16, MUTED);
        body.addView(message);
        events = text("", 18, INK);
        events.setPadding(0, dp(8), 0, dp(8));
        body.addView(events);
        page = button("Next events", new View.OnClickListener() {
            @Override public void onClick(View v) {
                offset += 3;
                showPage();
            }
        });
        addButton(body, page);
        choose = button("Choose a calendar", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (agenda.allowed()) browse();
                else requestPermissions(new String[]{Manifest.permission.READ_CALENDAR}, 1);
            }
        });
        addButton(body, choose);
        zone = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                agenda.toggleZone();
                offset = 0;
                refresh();
            }
        });
        addButton(body, zone);
        clear = button("Forget calendar", new View.OnClickListener() {
            @Override public void onClick(View v) {
                agenda.clear();
                offset = 0;
                refresh();
                choose.requestFocus();
            }
        });
        addButton(body, clear);
        addButton(body, button("Manage calendar access", new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName())));
                } catch (RuntimeException unavailable) {
                    message.setText("Open Apps in TV settings to change permissions.");
                }
            }
        }));
        choose.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (agenda != null) run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        request++;
        super.onPause();
    }

    @Override public void run() {
        refresh();
        card.postDelayed(this, 60000);
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == 1 && agenda.allowed()) {
            openAfterGrant = true;
            openPickerWhenReady();
        }
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) openPickerWhenReady();
    }

    private void openPickerWhenReady() {
        if (openAfterGrant && hasWindowFocus()) {
            openAfterGrant = false;
            browse();
        }
    }

    private void refresh() {
        final int current = ++request;
        boolean allowed = agenda.allowed();
        choose.setText(!allowed ? "Allow calendar access" : agenda.selected() ? "Change calendar" : "Choose a calendar");
        clear.setVisibility(agenda.selected() ? View.VISIBLE : View.GONE);
        zone.setVisibility(allowed && agenda.selected() ? View.VISIBLE : View.GONE);
        zone.setText(agenda.useTvZone() ? "Use calendar time zone" : "Use TV time zone");
        if (!allowed || !agenda.selected()) {
            schedule = null;
            events.setText("");
            page.setVisibility(View.GONE);
            message.setText((allowed ? "Choose one visible calendar. " : "Calendar access is off. Android grants read access to calendars on this TV. ")
                    + "Only the calendar you choose is shown. Anyone using the TV can open the agenda and see event titles.");
            return;
        }
        Agenda.WORKER.execute(new Runnable() {
            @Override public void run() {
                final Agenda.Schedule next = agenda.read(true);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (current != request || isFinishing() || isDestroyed()) return;
                        if (!agenda.allowed()) { refresh(); return; }
                        schedule = next;
                        showPage();
                    }
                });
            }
        });
    }

    private void showPage() {
        if (schedule == null) return;
        int size = schedule.entries.size();
        if (offset >= size) offset = 0;
        page.setVisibility(size > 3 ? View.VISIBLE : View.GONE);
        page.setText(offset + 3 < size ? "Next events" : "First events");
        message.setText(schedule.label == null ? "Calendar Agenda"
                : schedule.label + "    " + schedule.zone + "    Next 7 days");
        StringBuilder lines = new StringBuilder();
        for (int i = offset; i < Math.min(offset + 3, size); i++) {
            AgendaEntry entry = schedule.entries.get(i);
            if (i > offset) lines.append('\n');
            lines.append(entry.when).append("    ").append(entry.title.replace('\n', ' '));
        }
        events.setText(size == 0 ? schedule.message : lines.toString());
    }

    private void browse() {
        if (picking) return;
        picking = true;
        Agenda.WORKER.execute(new Runnable() {
            @Override public void run() {
                List<Agenda.Calendar> result = null;
                try {
                    result = agenda.calendars();
                } catch (RuntimeException unavailable) {
                    // Some TVs have no calendar provider.
                }
                final List<Agenda.Calendar> options = result;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        picking = false;
                        if (isFinishing() || isDestroyed() || !agenda.allowed() || !hasWindowFocus()) return;
                        pick(options);
                    }
                });
            }
        });
    }

    private void pick(final List<Agenda.Calendar> options) {
        if (options == null || options.isEmpty()) {
            message.setText(options == null ? "Calendar service unavailable on this TV."
                    : "No visible calendars. Add a local or synced calendar on this TV first.");
            return;
        }
        String[] labels = new String[options.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = options.get(i).choice;
        new AlertDialog.Builder(this).setTitle("Choose a calendar")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int index) {
                        agenda.select(options.get(index));
                        schedule = null;
                        events.setText("");
                        message.setText("Loading calendar...");
                        page.setVisibility(View.GONE);
                        offset = 0;
                        refresh();
                    }
                }).show();
    }
}
