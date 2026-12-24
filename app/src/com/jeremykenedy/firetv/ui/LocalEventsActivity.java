package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.time.ZoneId;

public final class LocalEventsActivity extends CardActivity implements LocalEvents.Listener {
    private LocalEvents calendar;
    private TextView status;
    private LinearLayout body;
    private String selected;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        calendar = new LocalEvents(this, id);
        title("Local events");
        status = text("", 17, MUTED);
        status.setPadding(0, 0, 0, dp(8));
        card.addView(status);
        body = scrollBody();
    }

    @Override protected void onResume() {
        super.onResume();
        if (calendar != null) load(false);
    }

    @Override protected void onPause() {
        if (calendar != null) calendar.cancel();
        super.onPause();
    }

    private void load(boolean force) {
        body.removeAllViews();
        status.setText("Checking calendar...");
        calendar.load(force, this);
    }

    @Override public void show(String host, PublicEvents events) {
        TextView focus = button(host == null ? "Add calendar" : "Change calendar", new View.OnClickListener() {
            @Override public void onClick(View v) { address(); }
        });
        addButton(body, focus);
        if (host == null) {
            status.setText("Choose a public iCalendar feed for a venue, school or community. No location access needed.");
        } else {
            TextView refresh = button(events == null ? "Retry" : "Refresh events", new View.OnClickListener() {
                @Override public void onClick(View v) { load(true); }
            });
            addButton(body, refresh);
            addButton(body, button("Remove calendar", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    calendar.choose(null);
                    selected = null;
                    load(false);
                }
            }));
            focus = refresh;
            if (events == null) status.setText(host + "    Could not read this calendar. Use a direct public .ics link.");
            else {
                status.setText(host + "    " + (events.items.isEmpty() ? "No listed events in the next 30 days."
                        : "Next 30 days, up to 20 events.") + (events.skipped > 0 ? " Some entries were skipped." : ""));
                for (final PublicEvents.Event event : events.items) {
                    String label = event.title + "\n" + event.when(ZoneId.systemDefault());
                    TextView row = button(label, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            selected = event.start + event.title;
                            details(event);
                        }
                    });
                    addButton(body, row);
                    if (event == events.items.get(0) || (event.start + event.title).equals(selected)) focus = row;
                }
            }
        }
        focus.requestFocus();
    }

    private void details(final PublicEvents.Event event) {
        String message = event.when(ZoneId.systemDefault()) + (event.place.isEmpty() ? "" : "\n" + event.place);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle(event.title)
                .setMessage(message).setNegativeButton("Back", null);
        String host = FeedHeadlines.host(event.url);
        if (host != null) dialog.setPositiveButton("Open " + host, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(event.url)).addCategory(Intent.CATEGORY_BROWSABLE));
                } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
                    Toast.makeText(LocalEventsActivity.this, "No browser available", Toast.LENGTH_LONG).show();
                }
            }
        });
        dialog.show();
    }

    private void address() {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1024)});
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setText(calendar.address());
        input.setSelectAllOnFocus(true);
        input.setHint("https://example.org/calendar.ics");
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Public calendar address")
                .setMessage("Use a public HTTPS feed without passwords or tokens. Anyone using the TV can read it. Recurring rules are skipped.")
                .setView(input).setNegativeButton("Cancel", null).setPositiveButton("Use calendar", null).show();
        View apply = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(apply.getId());
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String url = input.getText().toString().trim();
                if (FeedHeadlines.host(url) == null) {
                    input.setError("Enter a public HTTPS calendar address without credentials or a fragment.");
                    input.requestFocus();
                    return;
                }
                dialog.dismiss();
                selected = null;
                calendar.choose(url);
                load(true);
            }
        });
        input.requestFocus();
    }
}
