package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class InspirationActivity extends CardActivity implements Runnable {
    private TextView heading, idea, change;
    private boolean yesterday;
    private LocalDate displayed;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Daily Inspiration");
        LinearLayout body = scrollBody();
        heading = text("", 22, INK);
        body.addView(heading);
        idea = text("", 19, MUTED);
        idea.setPadding(0, dp(12), 0, dp(18));
        body.addView(idea);
        change = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                yesterday = !yesterday;
                render(LocalDate.now());
            }
        });
        addButton(body, change);
        addButton(body, button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        }));
        change.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        super.onPause();
    }

    @Override public void run() {
        LocalDate today = LocalDate.now();
        if (!today.equals(displayed)) render(today);
        card.postDelayed(this, 60000);
    }

    private void render(LocalDate today) {
        displayed = today;
        LocalDate day = yesterday ? today.minusDays(1) : today;
        Inspiration entry = Inspiration.forDate(day);
        heading.setText(day.format(DateTimeFormatter.ofPattern("MMMM d")) + "    " + entry.title);
        idea.setText(entry.text);
        change.setText(yesterday ? "Show today" : "Show yesterday");
    }
}
