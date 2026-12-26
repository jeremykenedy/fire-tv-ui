package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class KodiPlayersActivity extends CardActivity {
    private final TextView[] status = new TextView[KodiPlayers.PLAYERS.length];
    private final TextView[] launch = new TextView[KodiPlayers.PLAYERS.length];
    private final TextView[] info = new TextView[KodiPlayers.PLAYERS.length];
    private TextView refresh;
    private String restore = "refresh";
    private boolean firstResume = true;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Kodi players");
        if (state != null) restore = state.getString("focus", "refresh");
        LinearLayout body = scrollBody();
        body.addView(text("Inspect each installation separately. Open a player or its Android App info. These checks do not test playback or Dolby Vision FEL support.", 16, MUTED));
        refresh = button("Refresh player status", new View.OnClickListener() {
            @Override public void onClick(View view) { restore = "refresh"; refresh(); }
        });
        refresh.setTag("refresh");
        addButton(body, refresh);
        for (int i = 0; i < status.length; i++) {
            final int index = i;
            TextView name = text(KodiPlayers.PLAYERS[i][0], 21, INK);
            name.setPadding(0, dp(16), 0, dp(6));
            body.addView(name);
            status[i] = text("", 17, MUTED);
            status[i].setPadding(0, 0, 0, dp(10));
            body.addView(status[i]);
            launch[i] = button("Open " + KodiPlayers.PLAYERS[i][0], new View.OnClickListener() {
                @Override public void onClick(View view) { open(index, false); }
            });
            launch[i].setTag("open:" + i);
            addButton(body, launch[i]);
            info[i] = button(KodiPlayers.PLAYERS[i][0] + " App info", new View.OnClickListener() {
                @Override public void onClick(View view) { open(index, true); }
            });
            info[i].setTag("info:" + i);
            addButton(body, info[i]);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        View focused = getWindow().getDecorView().findFocus();
        if (!firstResume && focused != null && focused.getTag() instanceof String) restore = (String) focused.getTag();
        firstResume = false;
        refresh();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        View focused = getWindow().getDecorView().findFocus();
        state.putString("focus", focused == null ? restore : String.valueOf(focused.getTag()));
        super.onSaveInstanceState(state);
    }

    private void refresh() {
        View target = refresh;
        for (int i = 0; i < status.length; i++) {
            KodiPlayers.Player player = KodiPlayers.read(this, i);
            status[i].setText(player.summary());
            launch[i].setVisibility(player.launch == null ? View.GONE : View.VISIBLE);
            info[i].setVisibility(player.installed ? View.VISIBLE : View.GONE);
            if (restore.equals(launch[i].getTag())) {
                if (player.launch != null) target = launch[i];
                else if (player.installed) target = info[i];
            } else if (restore.equals(info[i].getTag()) && player.installed) {
                target = info[i];
            }
        }
        target.requestFocus();
        if (target.getTag() != null) restore = (String) target.getTag();
    }

    private void open(int index, boolean details) {
        restore = (details ? "info:" : "open:") + index;
        String message = KodiPlayers.open(this, index, details);
        if (message != null) {
            refresh();
            new AlertDialog.Builder(this).setTitle("Player unavailable").setMessage(message)
                    .setPositiveButton("Close", null).show();
        }
    }
}
