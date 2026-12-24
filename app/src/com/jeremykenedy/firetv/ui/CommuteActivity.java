package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.time.ZonedDateTime;
import java.util.Locale;

public final class CommuteActivity extends CardActivity {
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private TransitBoard board;
    private SharedPreferences prefs;
    private TextView preview, weekdays, origin, destination, directions;
    private final TextView[] fields = new TextView[4];
    private int days, arrival, minutes, mode;
    private String from, to;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        prefs = getSharedPreferences("commute_" + id, MODE_PRIVATE);
        days = prefs.getInt("days", 31);
        arrival = prefs.getInt("arrival", 540);
        minutes = prefs.getInt("minutes", 30);
        mode = prefs.getInt("mode", 0);
        from = prefs.getString("from", "");
        to = prefs.getString("to", "");
        title("Commute and transit");
        preview = text("", 20, INK);
        card.addView(preview);
        LinearLayout body = scrollBody();
        body.addView(text("Use Left and Right to adjust your plan. Include waiting time in the trip duration. Back discards changes.", 16, MUTED));
        weekdays = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { chooseDays(); }
        });
        addButton(body, weekdays);
        for (int i = 0; i < fields.length; i++) {
            final int field = i;
            fields[i] = button("", new View.OnClickListener() {
                @Override public void onClick(View v) { adjust(field, 1); }
            });
            fields[i].setOnKeyListener(new View.OnKeyListener() {
                @Override public boolean onKey(View v, int code, KeyEvent event) {
                    if (code != KeyEvent.KEYCODE_DPAD_LEFT && code != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                    if (event.getAction() == KeyEvent.ACTION_DOWN)
                        adjust(field, code == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                    return true;
                }
            });
            addButton(body, fields[i]);
        }
        addButton(body, button("Save trip", new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putInt("days", days).putInt("arrival", arrival)
                        .putInt("minutes", minutes).putInt("mode", mode)
                        .putString("from", from).putString("to", to).apply();
                finish();
            }
        }));
        body.addView(text("Optional directions. Anyone using this TV can see saved stops.", 16, MUTED));
        origin = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { stop(true); }
        });
        destination = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { stop(false); }
        });
        addButton(body, origin);
        addButton(body, destination);
        directions = button("Open directions", new View.OnClickListener() {
            @Override public void onClick(View v) { directions(); }
        });
        addButton(body, directions);
        if (prefs.contains("days")) addButton(body, button("Clear trip", new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(CommuteActivity.this).setTitle("Clear this trip and saved stops?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Clear", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                prefs.edit().clear().apply();
                                finish();
                            }
                        }).show();
            }
        }));
        board = new TransitBoard(this);
        addButton(body, button("Find transit departures", new View.OnClickListener() {
            @Override public void onClick(View v) { board.search(); }
        }));
        weekdays.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (prefs != null) render();
    }

    @Override protected void onPause() {
        if (board != null) board.close();
        super.onPause();
    }

    private void adjust(int field, int delta) {
        switch (field) {
            case 0: arrival = Math.floorMod(arrival + 60 * delta, 1440); break;
            case 1: arrival = arrival / 60 * 60 + Math.floorMod(arrival + delta, 60); break;
            case 2: minutes = Math.max(1, Math.min(360, minutes + delta)); break;
            case 3: mode = Math.floorMod(mode + delta, Commute.MODES.length); break;
        }
        render();
    }

    private void render() {
        ZonedDateTime leave = Commute.departure(ZonedDateTime.now(), days, arrival, minutes);
        preview.setText("Leave " + Commute.TIME.format(leave) + "    Arrive "
                + Commute.TIME.format(leave.plusMinutes(minutes)));
        StringBuilder selected = new StringBuilder("Arrival days   ");
        for (int i = 0; i < DAYS.length; i++) if ((days & (1 << i)) != 0) selected.append(" ").append(DAYS[i]);
        weekdays.setText(selected);
        fields[0].setText("Arrival hour   " + arrival / 60);
        fields[1].setText("Arrival minute   " + arrival % 60);
        fields[2].setText("Trip duration   " + minutes + " min");
        fields[3].setText("Travel mode   " + Commute.MODES[mode]);
        origin.setText("From   " + (from.isEmpty() ? "Add start" : from));
        destination.setText("To   " + (to.isEmpty() ? "Add destination" : to));
        directions.setVisibility(from.isEmpty() || to.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void chooseDays() {
        final boolean[] checked = new boolean[DAYS.length];
        for (int i = 0; i < checked.length; i++) checked[i] = (days & (1 << i)) != 0;
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Arrival days")
                .setMultiChoiceItems(DAYS, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override public void onClick(DialogInterface dialog, int index, boolean enabled) {
                        checked[index] = enabled;
                    }
                })
                .setNegativeButton("Cancel", null).setPositiveButton("Apply", null).show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int selected = 0;
                for (int i = 0; i < checked.length; i++) if (checked[i]) selected |= 1 << i;
                if (selected == 0) {
                    Toast.makeText(CommuteActivity.this, "Choose at least one day", Toast.LENGTH_SHORT).show();
                    return;
                }
                days = selected;
                dialog.dismiss();
                render();
            }
        });
    }

    private void stop(final boolean start) {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        input.setText(start ? from : to);
        input.setSelectAllOnFocus(true);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(start ? "Starting point" : "Destination")
                .setView(input).setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (start) from = input.getText().toString().trim();
                        else to = input.getText().toString().trim();
                        render();
                    }
                }).show();
        input.setNextFocusDownId(dialog.getButton(DialogInterface.BUTTON_POSITIVE).getId());
        input.requestFocus();
    }

    private void directions() {
        new AlertDialog.Builder(this).setTitle("Open Google Maps?")
                .setMessage("Both stops and your travel mode will be shared with Maps or your browser. This does not update the saved duration.")
                .setNegativeButton("Cancel", null).setPositiveButton("Open", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        Uri link = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
                                .appendQueryParameter("api", "1").appendQueryParameter("origin", from)
                                .appendQueryParameter("destination", to)
                                .appendQueryParameter("travelmode", Commute.MODES[mode].toLowerCase(Locale.ROOT)).build();
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, link).addCategory(Intent.CATEGORY_BROWSABLE));
                        } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
                            Toast.makeText(CommuteActivity.this, "No compatible app available", Toast.LENGTH_LONG).show();
                        }
                    }
                }).show();
    }
}
