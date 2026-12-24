package com.jeremykenedy.firetv.ui;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DailyComicActivity extends CardActivity implements Runnable {
    private LocalDate today;
    private int offset, selected = -1;
    private TextView heading, controls;
    private final LinearLayout[] panels = new LinearLayout[3];
    private final TextView[] lines = new TextView[3];
    private final ComicScene[] scenes = new ComicScene[3];

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (saved != null) {
            offset = saved.getInt("offset");
            selected = saved.getInt("panel", -1);
        }
        heading = text("", 24, INK);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setSingleLine();
        heading.setAutoSizeTextTypeUniformWithConfiguration(12, 24, 1, TypedValue.COMPLEX_UNIT_SP);
        card.addView(heading);
        LinearLayout strip = new LinearLayout(this);
        strip.setPadding(0, dp(12), 0, dp(12));
        card.addView(strip, new LinearLayout.LayoutParams(-1, 0, 1));
        for (int i = 0; i < panels.length; i++) {
            LinearLayout panel = new LinearLayout(this);
            panel.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -1, 1);
            size.setMargins(dp(3), 0, dp(3), 0);
            strip.addView(panel, size);
            TextView line = text("", 20, 0xff203147);
            line.setTypeface(null, Typeface.BOLD);
            line.setGravity(Gravity.CENTER);
            line.setPadding(dp(10), dp(4), dp(10), dp(4));
            line.setBackgroundColor(0xfffff9e8);
            panel.addView(line, new LinearLayout.LayoutParams(-1, 0, 2));
            ComicScene scene = new ComicScene(this);
            panel.addView(scene, new LinearLayout.LayoutParams(-1, 0, 3));
            panels[i] = panel;
            lines[i] = line;
            scenes[i] = scene;
        }
        controls = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                selected = selected < 0 ? 0 : -1;
                render();
            }
        });
        controls.setGravity(Gravity.CENTER);
        card.addView(controls);
        controls.requestFocus();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("offset", offset);
        state.putInt("panel", selected);
        super.onSaveInstanceState(state);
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
        LocalDate current = LocalDate.now();
        if (!current.equals(today)) {
            today = current;
            render();
        }
        card.postDelayed(this, 60000);
    }

    private void render() {
        LocalDate day = today.plusDays(offset);
        String stamp = day.format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
        heading.setText(DailyComic.NAME + "    /    " + (offset == 0 ? "Today, " : "") + stamp
                + (selected < 0 ? "" : "    /    Panel " + (selected + 1) + " of 3"));
        for (int i = 0; i < panels.length; i++) {
            boolean visible = selected < 0 || selected == i;
            panels[i].setVisibility(visible ? View.VISIBLE : View.GONE);
            if (!visible) continue;
            String line = DailyComic.line(day, i);
            lines[i].setText(line);
            lines[i].setContentDescription((i == 1 ? "Socket. " : "Sprout. ") + line);
            lines[i].setAutoSizeTextTypeUniformWithConfiguration(9, selected < 0 ? 21 : 36, 1, TypedValue.COMPLEX_UNIT_SP);
            scenes[i].show(DailyComic.index(day), i, true);
        }
        controls.setText(selected < 0 ? "Left / Right for days     Select to enlarge     Play/Pause for today"
                : "Left / Right for panels     Select for full strip     Play/Pause for today");
    }

    @Override public boolean onKeyDown(int key, KeyEvent event) {
        if (key == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
            offset = 0;
            selected = -1;
        } else if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) {
            int step = key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1;
            if (selected < 0) offset += step;
            else {
                selected += step;
                if (selected < 0 || selected > 2) {
                    offset += step;
                    selected = step > 0 ? 0 : 2;
                }
            }
        } else return super.onKeyDown(key, event);
        render();
        return true;
    }

    @Override public void onBackPressed() {
        if (selected < 0) super.onBackPressed();
        else {
            selected = -1;
            render();
        }
    }
}
