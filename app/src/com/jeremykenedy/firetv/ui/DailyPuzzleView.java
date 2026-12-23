package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

final class DailyPuzzleView extends MinuteWidget {
    DailyPuzzleView(Context context) {
        super(context);
        status.setText("Daily puzzle");
    }

    @Override boolean update(Instant now) {
        DailyPuzzle game = load(getContext(), now.atZone(ZoneId.systemDefault()).toLocalDate());
        title.setText("Make " + game.target);
        detail.setText(game.picks == game.solution ? "Solved today" : game.picks == 0 ? "Select to play"
                : Integer.bitCount(game.picks) + " of 4 picked");
        return true;
    }

    static DailyPuzzle load(Context context, LocalDate day) {
        DailyPuzzle game = new DailyPuzzle(day);
        game.picks = context.getSharedPreferences("daily_puzzle", Context.MODE_PRIVATE).getInt(day.toString(), 0);
        return game;
    }
}
