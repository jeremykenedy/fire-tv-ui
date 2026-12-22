package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class HoroscopeActivity extends CardActivity implements Runnable {
    private SharedPreferences prefs;
    private String id;
    private TextView heading, reading, color, choose;
    private LocalDate displayed;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        prefs = getSharedPreferences("horoscope", MODE_PRIVATE);
        title("Daily Horoscope");
        LinearLayout body = scrollBody();
        body.addView(text("For entertainment only", 16, MUTED));
        heading = text("", 22, INK);
        heading.setPadding(0, dp(12), 0, dp(8));
        body.addView(heading);
        reading = text("", 19, INK);
        body.addView(reading);
        color = text("", 17, MUTED);
        color.setPadding(0, dp(8), 0, dp(16));
        body.addView(color);
        choose = button("Choose a sign", new View.OnClickListener() {
            @Override public void onClick(View v) { pick(); }
        });
        addButton(body, choose);
        addButton(body, button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        }));
        choose.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (prefs != null) run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        super.onPause();
    }

    @Override public void run() {
        LocalDate day = LocalDate.now();
        if (!day.equals(displayed)) render(day);
        card.postDelayed(this, 60000);
    }

    private void render(LocalDate day) {
        displayed = day;
        int index = prefs.getInt(id, -1);
        if (!Horoscope.valid(index)) {
            heading.setText("Choose a sign for today’s reading");
            reading.setText("Your choice stays on this TV. No birth date or account needed.");
            return;
        }
        Horoscope today = new Horoscope(index, day);
        heading.setText(today.sign + "    " + day.format(DateTimeFormatter.ofPattern("MMMM d")) + "    " + today.heading);
        reading.setText(today.reading);
        color.setText("Lucky color    " + today.color);
        choose.setText("Change sign");
    }

    private void pick() {
        new AlertDialog.Builder(this).setTitle("Choose a sign").setItems(Horoscope.SIGNS,
                new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int index) {
                        prefs.edit().putInt(id, index).apply();
                        render(LocalDate.now());
                    }
                }).show();
    }
}
