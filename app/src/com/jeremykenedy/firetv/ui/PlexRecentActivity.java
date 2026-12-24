package com.jeremykenedy.firetv.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class PlexRecentActivity extends CardActivity {
    private LinearLayout body;
    private TextView status;
    private String selected;
    private int request;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Plex recent additions");
        status = text("", 17, MUTED);
        card.addView(status);
        body = scrollBody();
    }

    @Override protected void onResume() {
        super.onResume();
        load(false);
    }

    @Override protected void onPause() {
        request++;
        super.onPause();
    }

    private void load(boolean refresh) {
        final int current = ++request;
        status.setText("Checking your Plex library...");
        body.removeAllViews();
        PlexRecent.load(this, refresh, new PlexRecent.Callback() {
            @Override public void loaded(PlexRecent result) {
                if (current == request && !isFinishing() && !isDestroyed()) show(result);
            }
        });
    }

    private void show(final PlexRecent result) {
        status.setText(result.items.isEmpty() ? result.message : result.count() + " in server order");
        TextView focus = null;
        for (final PlexLibrary.Item item : result.items) {
            TextView row = button(item.title, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    if (!PlexSession.current(result.session)) {
                        load(true);
                        return;
                    }
                    selected = item.id;
                    startActivity(PlexCards.itemIntent(PlexRecentActivity.this, result.source, item.id));
                }
            });
            addButton(body, row);
            if (focus == null || item.id.equals(selected)) focus = row;
        }
        TextView refresh = button(result.source == null ? "Retry" : "Refresh additions",
                new View.OnClickListener() {
                    @Override public void onClick(View view) { load(true); }
                });
        addButton(body, refresh);
        TextView setup = button("Plex setup", new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(PlexRecentActivity.this, PlexCardsActivity.class));
            }
        });
        addButton(body, setup);
        if (focus != null) focus.requestFocus();
        else if ("Connect Plex".equals(result.message)) setup.requestFocus();
        else refresh.requestFocus();
    }
}
