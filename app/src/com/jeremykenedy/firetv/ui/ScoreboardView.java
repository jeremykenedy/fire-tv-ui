package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

final class ScoreboardView extends StatusWidget implements ScoreStore.Listener {
    private final ScoreStore store;

    ScoreboardView(Context context, String id) {
        super(context, 300000);
        store = new ScoreStore(context, id);
        status.setText("Sports Scoreboard");
        title.setText(store.league() == null ? "Choose a league" : "Checking...");
        title.setTextSize(16);
        detail.setText("OpenLigaDB");
    }

    @Override void update() { store.load(this); }

    @Override protected void onDetachedFromWindow() {
        store.cancel();
        super.onDetachedFromWindow();
    }

    @Override public void display(Scoreboard.League league, Scoreboard scores, String stamp) {
        if (scores == null) {
            status.setText(league == null ? "Sports Scoreboard" : league.label);
            title.setText(league == null ? "Choose a league" : "Unavailable");
            detail.setText("OpenLigaDB");
            return;
        }
        Scoreboard.Match game = scores.matches.get(0);
        String day = DateTimeFormatter.ofPattern("MMM d").format(game.kickoff.atZone(ZoneId.systemDefault()));
        status.setText((store.saved(league) ? "Saved   " : "") + day + "   " + game.status(Instant.now()));
        title.setText(game.home + "   " + (game.score == null ? "vs" : game.score));
        detail.setText(game.away);
    }
}
