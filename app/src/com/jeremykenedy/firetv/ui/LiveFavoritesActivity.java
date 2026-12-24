package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public final class LiveFavoritesActivity extends CardActivity {
    private LinearLayout body;
    private TextView status;
    private int request;
    private AlertDialog dialog;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Live TV favorites");
        status = text("", 17, MUTED);
        card.addView(status);
        body = scrollBody();
    }

    @Override protected void onResume() {
        super.onResume();
        load();
    }

    @Override protected void onPause() {
        request++;
        super.onPause();
    }

    private void load() {
        final int current = ++request;
        body.removeAllViews();
        status.setText("Checking TV guide...");
        LiveFavorites.load(this, false, new LiveFavorites.Callback() {
            @Override public void loaded(LiveFavorites guide) {
                if (current == request && !isFinishing() && !isDestroyed()) show(guide);
            }
        });
    }

    private void show(final LiveFavorites guide) {
        int visible = 0;
        for (final String key : guide.saved) {
            LiveFavorites.Station station = guide.stations.get(key);
            if (station == null) continue;
            String label = station.label + (visible == 0 ? "  |  Home channel" : "")
                    + "\nNow   " + station.now + "\nNext   " + station.next;
            addButton(body, button(label, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    guide.saved.remove(key);
                    guide.saved.add(0, key);
                    guide.save();
                    load();
                }
            }));
            visible++;
        }
        String hint = visible == 0 ? "Choose up to " + LiveFavorites.LIMIT + " channels for this TV."
                : "Select a channel to show it on Home.";
        if (guide.message != null) hint = guide.message
                + ". Set up channels in a compatible TV app and check TV listings access.";
        int missing = guide.saved.size() - visible;
        if (missing > 0) hint += "  " + missing + " unavailable.";
        status.setText(hint);
        if (!guide.stations.isEmpty() || missing > 0) {
            addButton(body, button("Choose channels", new View.OnClickListener() {
                @Override public void onClick(View view) { choose(guide); }
            }));
        }
        addButton(body, button(guide.message == null ? "Refresh guide" : "Retry",
                new View.OnClickListener() {
                    @Override public void onClick(View view) { load(); }
                }));
        if (!guide.saved.isEmpty()) {
            addButton(body, button("Clear favorites", new View.OnClickListener() {
                @Override public void onClick(View view) {
                    if (dialog != null && dialog.isShowing()) return;
                    dialog = new AlertDialog.Builder(LiveFavoritesActivity.this)
                            .setTitle("Clear all Live TV favorites on this TV?")
                            .setPositiveButton("Clear", new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface dialog, int which) {
                                    guide.saved.clear();
                                    guide.save();
                                    load();
                                }
                            }).setNegativeButton("Cancel", null).show();
                }
            }));
        }
        body.getChildAt(0).requestFocus();
    }

    private void choose(final LiveFavorites guide) {
        if (dialog != null && dialog.isShowing()) return;
        final List<String> keys = new ArrayList<>(guide.stations.keySet());
        for (String key : guide.saved) if (!guide.stations.containsKey(key)) keys.add(key);
        final List<String> choices = new ArrayList<>(guide.saved);
        String[] labels = new String[keys.size()];
        boolean[] checked = new boolean[keys.size()];
        for (int i = 0; i < keys.size(); i++) {
            LiveFavorites.Station station = guide.stations.get(keys.get(i));
            labels[i] = station == null ? "Unavailable favorite " + (guide.saved.indexOf(keys.get(i)) + 1)
                    : station.label;
            checked[i] = choices.contains(keys.get(i));
        }
        dialog = new AlertDialog.Builder(this).setTitle("Choose up to " + LiveFavorites.LIMIT + " channels")
                .setMultiChoiceItems(labels, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which, boolean selected) {
                        String key = keys.get(which);
                        if (!selected) choices.remove(key);
                        else if (choices.size() < LiveFavorites.LIMIT) choices.add(key);
                        else {
                            ListView list = ((AlertDialog) dialog).getListView();
                            list.setItemChecked(which, false);
                            Toast.makeText(LiveFavoritesActivity.this, "Remove a favorite first",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }).setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        guide.saved.clear();
                        guide.saved.addAll(choices);
                        guide.save();
                        load();
                    }
                }).setNegativeButton("Cancel", null).show();
    }
}
