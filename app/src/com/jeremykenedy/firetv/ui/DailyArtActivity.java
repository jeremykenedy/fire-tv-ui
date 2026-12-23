package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DailyArtActivity extends CardActivity implements DailyArtImage.Listener, Runnable {
    private DailyArtImage image;
    private TextView date, name, credit, source;
    private LocalDate displayed;
    private int offset;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout row = new LinearLayout(this);
        card.addView(row, new LinearLayout.LayoutParams(-1, -1));
        image = new DailyArtImage(this, this);
        row.addView(image, new LinearLayout.LayoutParams(0, -1, 3));
        ScrollView scroll = new ScrollView(this);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -1, 2));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(22), 0, 0, 0);
        scroll.addView(body);
        date = text("", 17, MUTED);
        body.addView(date);
        name = text("", 24, INK);
        name.setPadding(0, dp(10), 0, dp(6));
        body.addView(name);
        credit = text("", 18, INK);
        body.addView(credit);
        source = text("", 15, MUTED);
        source.setPadding(0, dp(12), 0, dp(16));
        body.addView(source);
        TextView next = button("Next day", new View.OnClickListener() {
            @Override public void onClick(View v) { offset++; render(); }
        });
        addButton(body, next);
        addButton(body, button("Previous day", new View.OnClickListener() {
            @Override public void onClick(View v) { offset--; render(); }
        }));
        addButton(body, button("Today", new View.OnClickListener() {
            @Override public void onClick(View v) { offset = 0; render(); }
        }));
        addButton(body, button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        }));
        next.requestFocus();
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
        if (!LocalDate.now().equals(displayed)) render();
        card.postDelayed(this, 60000);
    }

    private void render() {
        displayed = LocalDate.now();
        image.load(displayed.plusDays(offset), false);
    }

    @Override public void show(String title, String artist, String url) {
        date.setText("Daily Art   /   " + displayed.plusDays(offset).format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        name.setText(title);
        credit.setText(artist);
        source.setText(url.isEmpty() ? "" : "The Metropolitan Museum of Art\nOpen Access (CC0)\n" + url);
    }
}
