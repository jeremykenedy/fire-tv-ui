package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

public final class ReleaseDatesActivity extends CardActivity implements ReleaseDates.Listener {
    private ReleaseDates dates;
    private LinearLayout body;
    private TextView status;
    private String selected;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        dates = new ReleaseDates(this, id);
        title("Movie and game releases");
        status = text("", 17, MUTED);
        status.setPadding(0, 0, 0, dp(8));
        card.addView(status);
        body = scrollBody();
    }

    @Override protected void onResume() {
        super.onResume();
        if (dates != null) load(false);
    }

    @Override protected void onPause() {
        if (dates != null) dates.cancel();
        super.onPause();
    }

    private void load(boolean force) {
        status.setText("Checking Apple’s US chart...");
        body.removeAllViews();
        dates.load(force, this);
    }

    @Override public void display(final ReleaseChart chart, List<ReleaseChart.Item> items, boolean failed) {
        if (isFinishing() || isDestroyed()) return;
        if (dates.calendar()) {
            calendar();
            return;
        }
        status.setText(chart == null ? "Use your own dates or select a US chart. Charts refresh every six hours while Home is active."
                : chart.label + "   |   Apple US   |   " + (items.isEmpty() ? "Chart unavailable"
                : failed ? "Refresh failed. Showing saved dates." : "Newest release dates first"));
        TextView focus = null;
        for (final ReleaseChart option : ReleaseChart.values()) {
            if (option == chart) continue;
            TextView row = button((chart == null ? "" : "Switch to ") + option.label, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selected = null;
                    dates.choose(option);
                    load(false);
                }
            });
            addButton(body, row);
            if (focus == null) focus = row;
        }
        if (chart != null) {
            TextView retry = button(failed ? "Retry" : "Refresh chart", new View.OnClickListener() {
                @Override public void onClick(View v) { load(true); }
            });
            addButton(body, retry);
            if (failed) focus = retry;
            String pinned = dates.pinned();
            if (!pinned.isEmpty()) {
                addButton(body, button("Use newest release on Home", new View.OnClickListener() {
                    @Override public void onClick(View v) { dates.pin(null); load(false); }
                }));
            }
            addButton(body, button("Turn off chart", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selected = null;
                    dates.choose(null);
                    load(false);
                }
            }));
        }
        addButton(body, button("Use my release calendar", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dates.useCalendar(true);
                load(false);
            }
        }));
        if (chart != null) {
            String pinned = dates.pinned();
            for (final ReleaseChart.Item item : items) {
                String label = ReleaseChart.DATE.format(item.date) + "    " + item.title
                        + (item.id.equals(pinned) ? "    |    Pinned" : "");
                TextView row = button(label, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        selected = item.id;
                        details(chart, item);
                    }
                });
                addButton(body, row);
                if (item.id.equals(selected) || (!failed && item == items.get(0))) focus = row;
            }
        }
        if (focus != null) focus.requestFocus();
    }

    private void calendar() {
        status.setText("My release calendar   |   Dates saved on this TV. Home shows the next release.");
        final ReleaseEditor editor = new ReleaseEditor(this, dates, new Runnable() {
            @Override public void run() { load(false); }
        });
        List<CalendarRelease> saved = dates.releases();
        TextView add = button("Add release", new View.OnClickListener() {
            @Override public void onClick(View v) { editor.add(); }
        });
        addButton(body, add);
        addButton(body, button("Return to Apple charts", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dates.useCalendar(false);
                load(false);
            }
        }));
        java.time.LocalDate today = java.time.LocalDate.now();
        CalendarRelease next = CalendarRelease.next(saved, today);
        TextView focus = add;
        for (final CalendarRelease item : saved) {
            String label = ReleaseChart.DATE.format(item.date) + "   |   " + item.type + "   |   "
                    + item.title + "   |   " + item.countdown(today);
            TextView row = button(label, new View.OnClickListener() {
                @Override public void onClick(View v) { editor.options(item); }
            });
            if (item == next) focus = row;
            addButton(body, row);
        }
        focus.requestFocus();
    }

    private void details(final ReleaseChart chart, final ReleaseChart.Item item) {
        final boolean pinned = item.id.equals(dates.pinned());
        new AlertDialog.Builder(this).setTitle(item.title)
                .setMessage(item.category + "    |    " + ReleaseChart.DATE.format(item.date) + "\nApple US")
                .setPositiveButton(pinned ? "Unpin" : "Pin on Home", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        dates.pin(pinned ? null : item.id);
                        load(false);
                    }
                }).setNegativeButton("Back", null)
                .setNeutralButton("Open Apple listing", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(chart.link(item)))
                                    .addCategory(Intent.CATEGORY_BROWSABLE));
                        } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
                            Toast.makeText(ReleaseDatesActivity.this, "No browser available", Toast.LENGTH_LONG).show();
                        }
                    }
                }).show();
    }
}
