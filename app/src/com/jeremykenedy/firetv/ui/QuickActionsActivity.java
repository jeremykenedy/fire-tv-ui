package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

public final class QuickActionsActivity extends CardActivity {
    private QuickActions actions;
    private LinearLayout body;
    private TextView message;
    private String last;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        actions = new QuickActions(this, id);
        title("Quick Actions");
        message = text("", 17, MUTED);
        message.setPadding(0, 0, 0, dp(10));
        card.addView(message);
        body = scrollBody();
    }

    @Override protected void onResume() {
        super.onResume();
        if (actions != null) render();
    }

    @Override protected void onPause() {
        AppPin.dismiss(this);
        super.onPause();
    }

    private void render() {
        body.removeAllViews();
        List<String> selected = actions.selected();
        message.setText(selected.isEmpty() ? "Add an app, TV setting or launcher page. Adding a shortcut does not open it."
                : "Select a shortcut to open it. Manage shortcuts below.");
        TextView focus = null;
        for (final String key : selected) {
            String label = actions.label(key) + (actions.resolve(key) == null ? " (unavailable)" : "");
            TextView row = button(label, new View.OnClickListener() {
                @Override public void onClick(View view) { open(key); }
            });
            addButton(body, row);
            if (key.equals(last)) focus = row;
        }
        addButton(body, button("Add app", new View.OnClickListener() {
            @Override public void onClick(View view) { choose("Add app", actions.choices(true), false); }
        }));
        addButton(body, button("Add TV setting", new View.OnClickListener() {
            @Override public void onClick(View view) { choose("Add TV setting", actions.choices(false), false); }
        }));
        addButton(body, button("Add launcher setting", new View.OnClickListener() {
            @Override public void onClick(View view) { choose("Add launcher setting", actions.launcherPages(), false); }
        }));
        if (!selected.isEmpty()) addButton(body, button("Remove shortcut", new View.OnClickListener() {
            @Override public void onClick(View view) { choose("Remove shortcut", actions.selected(), true); }
        }));
        (focus == null ? body.getChildAt(0) : focus).requestFocus();
    }

    private void choose(String title, final List<String> options, final boolean remove) {
        if (options.isEmpty()) {
            message.setText("No more available shortcuts in this category.");
            return;
        }
        String[] labels = new String[options.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = actions.label(options.get(i));
        AlertDialog picker = new AlertDialog.Builder(this).setTitle(title).setItems(labels, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                String key = options.get(which);
                List<String> selected = actions.selected();
                if (remove) selected.remove(key);
                else if (!selected.contains(key)) selected.add(key);
                actions.save(selected);
                last = remove ? null : key;
                render();
                message.setText((remove ? "Removed " : "Added ") + actions.label(key));
            }
        }).show();
        RemotePaging.enable(picker);
    }

    private void open(String key) {
        last = key;
        try {
            Intent intent = actions.resolve(key);
            if (intent != null) {
                if (!AppPin.prompt(this, intent)) startActivity(intent);
                return;
            }
        } catch (RuntimeException unavailable) {
            // The target can disappear between resolution and launch.
        }
        message.setText("Shortcut unavailable. Remove it or check the app in TV settings.");
    }
}
