package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;

final class TriviaView extends MinuteWidget {
    TriviaView(Context context) {
        super(context);
        status.setText("Trivia");
        title.setText("5 questions");
    }

    @Override boolean update(Instant now) {
        int start = Trivia.start(now.atZone(ZoneId.systemDefault()).toLocalDate());
        detail.setText("First up    " + Trivia.at(start).topic);
        return true;
    }
}
