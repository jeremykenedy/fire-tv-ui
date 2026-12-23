package com.jeremykenedy.firetv.ui;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DailyPuzzleActivity extends CardActivity implements Runnable {
    private final TextView[] cells = new TextView[16];
    private TextView progress, feedback, hint, clear;
    private LocalDate day;
    private DailyPuzzle game;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Daily puzzle");
        LinearLayout body = scrollBody();
        body.addView(text("Pick one number in each row and column to reach the target. Select a pick again to remove it.", 17, MUTED));
        progress = text("", 21, INK);
        progress.setPadding(0, dp(8), 0, dp(8));
        body.addView(progress);
        for (int row = 0; row < 4; row++) {
            LinearLayout line = new LinearLayout(this);
            body.addView(line);
            for (int col = 0; col < 4; col++) {
                final int index = row * 4 + col;
                TextView cell = button("", new View.OnClickListener() {
                    @Override public void onClick(View v) { pick(index); }
                });
                cell.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
                params.setMargins(dp(3), dp(2), dp(3), dp(2));
                line.addView(cell, params);
                cells[index] = cell;
            }
        }
        feedback = text("", 17, MUTED);
        feedback.setPadding(0, dp(8), 0, dp(8));
        body.addView(feedback);
        hint = button("Show a hint", new View.OnClickListener() {
            @Override public void onClick(View v) { feedback.setText(game.hint()); }
        });
        addButton(body, hint);
        clear = button("Clear picks", new View.OnClickListener() {
            @Override public void onClick(View v) {
                game.picks = 0;
                save();
                cells[0].requestFocus();
            }
        });
        addButton(body, clear);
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
        if (!today.equals(day)) {
            day = today;
            game = DailyPuzzleView.load(this, day);
            render();
            cells[0].requestFocus();
        }
        card.postDelayed(this, 60000);
    }

    private void pick(int index) {
        if (game.picks == game.solution) return;
        if (!game.select(index)) {
            feedback.setText("Column " + (index % 4 + 1) + " already has a pick. Remove it first.");
            return;
        }
        save();
    }

    private void save() {
        getSharedPreferences("daily_puzzle", MODE_PRIVATE).edit().clear().putInt(day.toString(), game.picks).apply();
        render();
    }

    private void render() {
        int count = Integer.bitCount(game.picks);
        boolean solved = game.picks == game.solution;
        progress.setText(day.format(DateTimeFormatter.ofPattern("MMM d")) + "      Target " + game.target
                + "      Total " + game.total(game.picks) + "      " + count + " of 4 picked");
        for (int i = 0; i < cells.length; i++) {
            TextView cell = cells[i];
            boolean picked = game.picked(i);
            cell.setText((picked ? "Picked   " : "") + game.numbers[i]);
            cell.setTypeface(null, picked ? Typeface.BOLD : Typeface.NORMAL);
            cell.setContentDescription("Row " + (i / 4 + 1) + ", column " + (i % 4 + 1) + ", " + cell.getText());
        }
        feedback.setText(solved ? "Solved! Come back tomorrow for a new puzzle."
                : count == 4 ? "Try a different combination. Select a picked number to free its column."
                : "Choosing another number in a row replaces that row’s pick.");
        hint.setVisibility(solved ? View.GONE : View.VISIBLE);
        clear.setVisibility(solved ? View.GONE : View.VISIBLE);
    }
}
