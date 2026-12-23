package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;

public final class CustomFeedActivity extends CardActivity {
    private static final String RELEASES = "https://github.com/jeremykenedy/fire-tv-ui/releases.atom";
    private CustomFeed feed;
    private TextView status, entries, more, refresh, forget;
    private int offset, request;
    private boolean loading;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        feed = new CustomFeed(this, id);
        title("Custom feed");
        LinearLayout body = scrollBody();
        status = text("", 17, MUTED);
        entries = text("", 18, INK);
        entries.setPadding(0, dp(8), 0, dp(12));
        body.addView(status);
        body.addView(entries);
        more = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { offset += 3; show(); }
        });
        addButton(body, more);
        refresh = button("Refresh", new View.OnClickListener() {
            @Override public void onClick(View v) { load(); }
        });
        addButton(body, refresh);
        TextView choose = button("Enter feed address", new View.OnClickListener() {
            @Override public void onClick(View v) { address(); }
        });
        addButton(body, choose);
        addButton(body, button("Use Fire TV UI releases from GitHub", new View.OnClickListener() {
            @Override public void onClick(View v) { select(RELEASES); }
        }));
        forget = button("Forget feed and saved titles", new View.OnClickListener() {
            @Override public void onClick(View v) {
                request++;
                loading = false;
                feed.clear();
                show();
                choose.requestFocus();
            }
        });
        addButton(body, forget);
        show();
        if (feed.due()) load();
        (more.getVisibility() == View.VISIBLE ? more : feed.address().isEmpty() ? choose : refresh).requestFocus();
    }

    private void address() {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1024)});
        input.setHint("https://");
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Public HTTPS feed")
                .setMessage("Use a public address without passwords or tokens. Titles appear on Home.")
                .setView(input).setNegativeButton("Cancel", null).setPositiveButton("Use feed", null).show();
        View apply = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(apply.getId());
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String url = input.getText().toString().trim();
                if (FeedHeadlines.host(url) == null) {
                    input.setError("Enter an HTTPS address without credentials or a fragment.");
                    input.requestFocus();
                    return;
                }
                dialog.dismiss();
                select(url);
            }
        });
        input.requestFocus();
    }

    private void select(String url) {
        if (loading && url.equals(feed.address())) return;
        feed.choose(url);
        loading = false;
        load();
    }

    private void load() {
        if (loading) return;
        loading = true;
        offset = 0;
        final int current = ++request;
        final String url = feed.address();
        show();
        CustomFeed.WORKER.execute(new Runnable() {
            @Override public void run() {
                feed.refresh(url);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (current != request || isFinishing() || isDestroyed()) return;
                        loading = false;
                        show();
                    }
                });
            }
        });
    }

    private void show() {
        String host = FeedHeadlines.host(feed.address());
        JSONArray items = feed.items();
        boolean failed = !feed.error().isEmpty();
        String state = loading ? "Checking..." : failed ? feed.error() : items.length() + " titles";
        if (failed && !loading && items.length() > 0) state += " Showing saved titles.";
        status.setText(host == null ? "Add a public RSS, Atom or JSON feed. Anyone using this TV can read its titles."
                : host + "    " + state);
        if (offset >= items.length()) offset = 0;
        StringBuilder page = new StringBuilder();
        for (int i = offset; i < Math.min(offset + 3, items.length()); i++) {
            if (page.length() > 0) page.append('\n');
            page.append(i + 1).append(". ").append(items.optString(i));
        }
        entries.setText(page);
        more.setText(offset + 3 >= items.length() ? "First titles" : "Next titles");
        more.setVisibility(items.length() > 3 ? View.VISIBLE : View.GONE);
        refresh.setText(loading ? "Checking..." : failed ? "Retry" : "Refresh");
        refresh.setVisibility(host != null ? View.VISIBLE : View.GONE);
        forget.setVisibility(refresh.getVisibility());
    }
}
