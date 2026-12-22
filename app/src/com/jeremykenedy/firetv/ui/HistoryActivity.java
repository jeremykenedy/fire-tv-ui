package com.jeremykenedy.firetv.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.LocalDate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

public final class HistoryActivity extends CardActivity implements Runnable {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private TextView heading, event, next, previous, change, credit;
    private LocalDate displayed;
    private boolean yesterday;
    private HistoryDay history;
    private int position, request;
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("on_this_day", MODE_PRIVATE);
        if (state != null) {
            position = state.getInt("position");
            yesterday = state.getBoolean("yesterday");
        }
        title("On This Day");
        LinearLayout body = scrollBody();
        heading = text("", 17, MUTED);
        body.addView(heading);
        event = text("", 20, INK);
        event.setPadding(0, dp(8), 0, dp(14));
        body.addView(event);
        next = button("Next event", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (history == null) load();
                else show(position + 1);
            }
        });
        addButton(body, next);
        previous = button("Previous event", new View.OnClickListener() {
            @Override public void onClick(View v) { show(position - 1); }
        });
        addButton(body, previous);
        change = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                yesterday = !yesterday;
                position = 0;
                load();
            }
        });
        addButton(body, change);
        credit = text("", 14, MUTED);
        body.addView(credit);
        next.requestFocus();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("yesterday", yesterday);
        state.putInt("position", position);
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
        if (!day().equals(displayed)) {
            if (displayed != null) position = 0;
            load();
        }
        card.postDelayed(this, 60000);
    }

    private LocalDate day() {
        return LocalDate.now().minusDays(yesterday ? 1 : 0);
    }

    private void load() {
        final int current = ++request;
        final LocalDate date = day();
        displayed = date;
        history = null;
        heading.setText(HistoryDay.DATE.format(date));
        event.setText("Loading events from English Wikipedia...");
        next.setText("Loading...");
        next.setVisibility(View.VISIBLE);
        next.setClickable(false);
        previous.setVisibility(View.GONE);
        change.setText(yesterday ? "Show today" : "Show yesterday");
        change.setClickable(false);
        credit.setText("");
        WORKER.execute(new Runnable() {
            @Override public void run() {
                final HistoryDay result = read(date);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (isFinishing() || isDestroyed() || current != request) return;
                        if (!date.equals(day())) { position = 0; load(); return; }
                        history = result;
                        next.setClickable(true);
                        change.setClickable(true);
                        if (result == null) {
                            event.setText("Events unavailable. Check the connection or try the other date.");
                            next.setText("Retry");
                            return;
                        }
                        next.setVisibility(result.events.size() > 1 ? View.VISIBLE : View.GONE);
                        previous.setVisibility(next.getVisibility());
                        credit.setText("English Wikipedia contributors    " + HistoryDay.source(date)
                                + "\nCC BY-SA 4.0    https://creativecommons.org/licenses/by-sa/4.0/");
                        show(position);
                    }
                });
            }
        });
    }

    private HistoryDay read(LocalDate date) {
        String key = date.toString();
        String cache = prefs.getString(key, null);
        if (cache != null) {
            try {
                return new HistoryDay(new JSONArray(cache));
            } catch (Exception invalid) {
                prefs.edit().remove(key).apply();
            }
        }
        try {
            String data = WidgetData.get(HistoryDay.url(date), 1048576);
            HistoryDay result = new HistoryDay(new JSONObject(data).getJSONArray("selected"));
            LocalDate today = LocalDate.now();
            SharedPreferences.Editor edit = prefs.edit();
            for (String saved : prefs.getAll().keySet()) {
                if (!saved.equals(today.toString()) && !saved.equals(today.minusDays(1).toString())) edit.remove(saved);
            }
            edit.putString(key, result.saved.toString()).apply();
            return result;
        } catch (Exception unavailable) {
            return null;
        }
    }

    private void show(int index) {
        int count = history.events.size();
        position = Math.floorMod(index, count);
        heading.setText(HistoryDay.DATE.format(displayed) + "    Event " + (position + 1) + " of " + count);
        event.setText(history.events.get(position));
        next.setText(position == count - 1 ? "First event" : "Next event");
    }
}
