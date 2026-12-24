package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public final class FavoriteTitlesActivity extends CardActivity {
    private LinearLayout body;
    private TextView status;
    private String id, selected;
    private int request;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        title("Favorite titles");
        status = text("", 17, MUTED);
        status.setPadding(0, 0, 0, dp(8));
        card.addView(status);
        body = scrollBody();
    }

    @Override protected void onResume() {
        super.onResume();
        if (id != null) load(null);
    }

    @Override protected void onPause() {
        request++;
        super.onPause();
    }

    private void load(String open) {
        load(open, null, null);
    }

    private void load(final String open, final String previous, final String replacement) {
        int current = ++request;
        status.setText("Checking shared titles...");
        body.removeAllViews();
        FavoriteTitles.load(this, id, false, new FavoriteTitles.Listener() {
            @Override public void loaded(FavoriteTitles list) {
                if (current != request || isFinishing() || isDestroyed()) return;
                if (previous != null) {
                    boolean replaced = list.replace(previous, replacement);
                    selected = replaced ? replacement : previous;
                    show(list);
                    if (!replaced) status.setText("The listing changed. Your favorites are unchanged. Try another title.");
                    return;
                }
                show(list);
                if (open == null) return;
                WatchNextTitles.Item item = list.available.get(open);
                if (item != null && list.saved.contains(open)) {
                    try {
                        startActivity(item.link());
                        return;
                    } catch (RuntimeException unavailable) { }
                }
                status.setText("This title changed or is unavailable. Refresh or choose another favorite.");
            }
        });
    }

    private void show(final FavoriteTitles list) {
        status.setText(list.message());
        TextView focus = null;
        for (final String key : list.saved) {
            if (!list.available.containsKey(key)) continue;
            TextView title = button(list.label(key), new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selected = key;
                    load(key);
                }
            });
            addButton(body, title);
            if (focus == null || key.equals(selected)) focus = title;
        }
        final List<String> choices = new ArrayList<>(list.available.keySet());
        choices.removeAll(list.saved);
        if (!choices.isEmpty() && list.saved.size() < FavoriteTitles.LIMIT) {
            addButton(body, button("Add a favorite", new View.OnClickListener() {
                @Override public void onClick(View v) { choose(list, choices, true); }
            }));
        }
        if (!list.saved.isEmpty()) {
            if (!choices.isEmpty()) {
                addButton(body, button("Replace a favorite", new View.OnClickListener() {
                    @Override public void onClick(View v) { replace(list, choices); }
                }));
            }
            addButton(body, button("Remove a favorite", new View.OnClickListener() {
                @Override public void onClick(View v) { choose(list, list.saved, false); }
            }));
        }
        addButton(body, button("Refresh titles", new View.OnClickListener() {
            @Override public void onClick(View v) { load(null); }
        }));
        if (focus == null) body.getChildAt(0).requestFocus();
        else focus.requestFocus();
    }

    private void picker(FavoriteTitles list, List<String> keys, String title, DialogInterface.OnClickListener action) {
        String[] labels = new String[keys.size()];
        for (int i = 0; i < keys.size(); i++) labels[i] = list.label(keys.get(i));
        new AlertDialog.Builder(this).setTitle(title).setItems(labels, action)
                .setNegativeButton("Cancel", null).show();
    }

    private void replace(final FavoriteTitles list, final List<String> choices) {
        picker(list, list.saved, "Replace a favorite", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int index) {
                final String old = list.saved.get(index);
                picker(list, choices, "Replace " + list.label(old) + " with", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface prompt, int which) {
                        load(null, old, choices.get(which));
                    }
                });
            }
        });
    }

    private void choose(final FavoriteTitles list, final List<String> keys, final boolean add) {
        picker(list, keys, add ? "Add a favorite" : "Remove a favorite",
                new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int index) {
                        String key = keys.get(index);
                        if (add) list.saved.add(key);
                        else list.saved.remove(key);
                        list.save();
                        selected = add ? key : null;
                        load(null);
                    }
                });
    }
}
