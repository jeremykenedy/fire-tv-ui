package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.Instant;

public final class ScoreboardActivity extends CardActivity implements ScoreStore.Listener, Runnable {
    private ScoreStore store;
    private TextView header, lines, page, choose;
    private Scoreboard scores;
    private int offset;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        store = new ScoreStore(this, id);
        title("Sports Scoreboard");
        LinearLayout body = scrollBody();
        header = text("Checking scores...", 18, INK);
        body.addView(header);
        lines = text("", 18, INK);
        lines.setPadding(0, dp(12), 0, dp(12));
        body.addView(lines);
        page = button("Next matches", new View.OnClickListener() {
            @Override public void onClick(View view) {
                offset += 3;
                render();
            }
        });
        page.setVisibility(View.GONE);
        addButton(body, page);
        choose = button("Choose a league", new View.OnClickListener() {
            @Override public void onClick(View view) { pick(); }
        });
        addButton(body, choose);
        body.addView(text("OpenLigaDB (www.openligadb.de)    ODbL 1.0\nSoccer results can be delayed. Checks about every eight hours while visible. Times use the TV time zone.", 15, MUTED));
        choose.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (store != null) run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        if (store != null) store.cancel();
        super.onPause();
    }

    @Override public void run() {
        store.load(this);
        card.postDelayed(this, 300000);
    }

    private void pick() {
        final Scoreboard.League[] leagues = Scoreboard.League.values();
        String[] names = new String[leagues.length];
        for (int i = 0; i < names.length; i++) names[i] = leagues[i].label;
        Scoreboard.League selected = store.league();
        new AlertDialog.Builder(this).setTitle("Choose a soccer league")
                .setSingleChoiceItems(names, selected == null ? -1 : selected.ordinal(),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                offset = 0;
                                store.select(leagues[which]);
                                display(leagues[which], null, "Checking scores...");
                                store.load(ScoreboardActivity.this);
                            }
                        }).show();
    }

    @Override public void display(Scoreboard.League league, Scoreboard result, String status) {
        scores = result;
        choose.setText(league == null ? "Choose a league" : "Change league");
        if (league == null) {
            header.setText("Choose a soccer league for this tile.");
            lines.setText("OpenLigaDB receives your league choice and provides matchday results.");
            return;
        }
        header.setText(league.label + (scores == null ? "" : "    Round " + scores.round) + "    " + status);
        render();
    }

    private void render() {
        int size = scores == null ? 0 : scores.matches.size();
        if (offset >= size) offset = 0;
        StringBuilder list = new StringBuilder();
        for (int i = offset; i < Math.min(offset + 3, size); i++) {
            if (i > offset) list.append('\n');
            list.append(scores.matches.get(i).line(Instant.now()));
        }
        lines.setText(list);
        page.setVisibility(size > 3 ? View.VISIBLE : View.GONE);
        page.setText(offset + 3 < size ? "Next matches" : "First matches");
    }
}
