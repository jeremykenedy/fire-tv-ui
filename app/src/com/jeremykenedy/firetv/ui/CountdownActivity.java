package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.DialogInterface;
import android.view.View;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public final class CountdownActivity extends CardActivity {
    private SharedPreferences prefs;
    private ZonedDateTime target;
    private String label;
    private TextView preview, name;
    private final TextView[] fields = new TextView[5];
    private static final ChronoUnit[] UNITS = {
        ChronoUnit.YEARS, ChronoUnit.MONTHS, ChronoUnit.DAYS, ChronoUnit.HOURS, ChronoUnit.MINUTES
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        prefs = getSharedPreferences("countdown_" + id, MODE_PRIVATE);
        label = prefs.getString("label", "Countdown");
        String value = prefs.getString("target", null);
        target = value == null ? ZonedDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MINUTES)
                : ZonedDateTime.parse(value);
        title("Countdown");
        preview = text("", 18, INK);
        card.addView(preview);
        LinearLayout body = scrollBody();
        body.addView(text("Use Left and Right to adjust the date and time. Back cancels.", 16, MUTED));
        name = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { editLabel(); }
        });
        addButton(body, name);
        for (int i = 0; i < fields.length; i++) {
            ChronoUnit unit = UNITS[i];
            TextView field = button("", new View.OnClickListener() {
                @Override public void onClick(View v) { adjust(unit, 1); }
            });
            field.setOnKeyListener(new View.OnKeyListener() {
                @Override public boolean onKey(View v, int key, KeyEvent event) {
                    if (key != KeyEvent.KEYCODE_DPAD_LEFT && key != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        adjust(unit, key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                    }
                    return true;
                }
            });
            fields[i] = field;
            addButton(body, field);
        }
        addButton(body, button("Save countdown", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!target.isAfter(ZonedDateTime.now())) {
                    error(new IllegalArgumentException("Choose a time in the future."));
                    return;
                }
                prefs.edit().putString("label", label).putString("target", target.toString()).apply();
                finish();
            }
        }));
        if (value != null) addButton(body, button("Clear countdown", new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().clear().apply();
                finish();
            }
        }));
        render();
        name.requestFocus();
    }

    private void adjust(ChronoUnit unit, int amount) {
        ZonedDateTime next = target.plus(amount, unit);
        if (next.getYear() < 1 || next.getYear() > 9999) return;
        target = next;
        render();
    }

    private void render() {
        name.setText("Label   " + label);
        preview.setText(Countdown.DATE.format(target) + "   " + target.getZone().getId());
        fields[0].setText("Year   " + target.getYear());
        fields[1].setText("Month   " + target.getMonthValue());
        fields[2].setText("Day   " + target.getDayOfMonth());
        fields[3].setText("Hour   " + target.getHour());
        fields[4].setText("Minute   " + target.getMinute());
    }

    private void editLabel() {
        EditText input = new EditText(this);
        input.setSingleLine();
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
        input.setHint("Countdown");
        if (!"Countdown".equals(label)) input.setText(label);
        input.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this).setTitle("Countdown label").setView(input)
                .setNegativeButton("Cancel", null).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        String value = input.getText().toString().trim();
                        label = value.isEmpty() ? "Countdown" : value;
                        render();
                    }
                }).show();
        input.requestFocus();
    }
}
