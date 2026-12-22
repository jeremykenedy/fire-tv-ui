package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class WidgetTimerActivity extends CardActivity implements WidgetTimer.Listener {
    private WidgetTimer timer;
    private TextView time, toggle, minutes, seconds, sound;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        timer = new WidgetTimer(this, id, this);
        title("Timer");
        time = text("", 24, INK);
        card.addView(time);
        LinearLayout body = scrollBody();
        toggle = button("Start", new View.OnClickListener() {
            @Override public void onClick(View v) { timer.toggle(); }
        });
        addButton(body, toggle);
        minutes = adjustment(60);
        seconds = adjustment(1);
        addButton(body, minutes);
        addButton(body, seconds);
        addButton(body, button("Reset", new View.OnClickListener() {
            @Override public void onClick(View v) { timer.reset(); }
        }));
        sound = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { timer.toggleSound(); }
        });
        addButton(body, sound);
        body.addView(text("Left and Right change the duration. The chime plays only on Home or this screen. "
                + "Timers keep counting in standby without waking the TV.", 16, MUTED));
        toggle.requestFocus();
    }

    private TextView adjustment(final int step) {
        TextView row = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { timer.adjust(step); }
        });
        row.setOnKeyListener(new View.OnKeyListener() {
            @Override public boolean onKey(View v, int key, KeyEvent event) {
                if (key != KeyEvent.KEYCODE_DPAD_LEFT && key != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                if (event.getAction() == KeyEvent.ACTION_DOWN) timer.adjust(key == KeyEvent.KEYCODE_DPAD_LEFT ? -step : step);
                return true;
            }
        });
        return row;
    }

    @Override protected void onResume() {
        super.onResume();
        if (timer != null) timer.attach();
    }

    @Override protected void onPause() {
        if (timer != null) timer.detach();
        super.onPause();
    }

    @Override public void display(TimerState state, long remaining) {
        time.setText(TimerState.format(remaining) + "   " + state.status());
        toggle.setText(state.running() ? "Pause" : state.left == 0 ? "Restart" : state.left < state.duration ? "Resume" : "Start");
        minutes.setVisibility(state.running() ? View.GONE : View.VISIBLE);
        seconds.setVisibility(minutes.getVisibility());
        minutes.setText("Minutes   " + state.duration / 60000);
        seconds.setText("Seconds   " + state.duration / 1000 % 60);
        sound.setText(state.chime ? "Sound   Chime" : "Sound   Silent");
    }
}
