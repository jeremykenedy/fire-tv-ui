package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.LocalDate;

public final class TriviaActivity extends CardActivity {
    private TextView progress, prompt, feedback, next, home;
    private final TextView[] options = new TextView[3];
    private int index, score, choice = -1;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        index = Trivia.start(LocalDate.now());
        if (state != null) {
            index = state.getInt("index");
            score = state.getInt("score");
            choice = state.getInt("choice", -1);
        }
        title("Trivia");
        LinearLayout body = scrollBody();
        progress = text("", 16, MUTED);
        body.addView(progress);
        prompt = text("", 22, INK);
        prompt.setPadding(0, dp(10), 0, dp(14));
        body.addView(prompt);
        for (int i = 0; i < options.length; i++) {
            final int selected = i;
            options[i] = button("", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (choice != -1) return;
                    choice = selected;
                    if (choice == Trivia.at(index).answer) score++;
                    render();
                }
            });
            addButton(body, options[i]);
        }
        feedback = text("", 19, INK);
        feedback.setPadding(0, 0, 0, dp(16));
        body.addView(feedback);
        next = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                index++;
                if (index % Trivia.LENGTH == 0) score = 0;
                choice = -1;
                render();
            }
        });
        addButton(body, next);
        home = button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        addButton(body, home);
        render();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("index", index);
        state.putInt("score", score);
        state.putInt("choice", choice);
    }

    private void render() {
        Trivia question = Trivia.at(index);
        int number = index % Trivia.LENGTH + 1;
        boolean answered = choice >= 0;
        boolean finished = answered && number == Trivia.LENGTH;
        progress.setText(question.topic + "     Question " + number + " of " + Trivia.LENGTH
                + (finished ? "     Final score " + score + "/" + Trivia.LENGTH : "     Correct " + score));
        prompt.setText(question.prompt);
        for (int i = 0; i < options.length; i++) {
            options[i].setText(question.options[i]);
            options[i].setVisibility(answered ? View.GONE : View.VISIBLE);
        }
        feedback.setVisibility(answered ? View.VISIBLE : View.GONE);
        next.setVisibility(answered ? View.VISIBLE : View.GONE);
        home.setVisibility(finished ? View.VISIBLE : View.GONE);
        if (answered) {
            feedback.setText((choice == question.answer ? "Correct. " : "The answer is ")
                    + question.options[question.answer] + "\n" + question.explanation);
            next.setText(finished ? "Play another round" : "Next question");
            next.requestFocus();
        } else {
            options[0].requestFocus();
        }
    }
}
