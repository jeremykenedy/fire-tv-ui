package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.jeremykenedy.firetv.ui.FeedHeadlines.Story;
import java.util.List;

public final class CustomFeedActivity extends CardActivity {
    private static final String RELEASES = "https://github.com/jeremykenedy/fire-tv-ui/releases.atom";
    private CustomFeed feed;
    private TextView status, more, refresh, forget, restore;
    private final TextView[] entries = new TextView[3];
    private AlertDialog actions;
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
        body.addView(status);
        for (int i = 0; i < entries.length; i++) {
            entries[i] = button("", new View.OnClickListener() {
                @Override public void onClick(View view) { story((Story) view.getTag()); }
            });
            addButton(body, entries[i]);
        }
        more = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { offset += entries.length; show(); entries[0].requestFocus(); }
        });
        addButton(body, more);
        refresh = button("Refresh", new View.OnClickListener() {
            @Override public void onClick(View v) { load(); }
        });
        addButton(body, refresh);
        restore = button("Restore hidden headlines", new View.OnClickListener() {
            @Override public void onClick(View v) {
                feed.restore();
                offset = 0;
                show();
                focusTitle(0);
            }
        });
        addButton(body, restore);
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
        if (feed.address().isEmpty()) choose.requestFocus();
        else focusTitle(0);
    }

    private void focusTitle(int index) {
        while (index >= 0 && entries[index].getVisibility() != View.VISIBLE) index--;
        if (index >= 0) entries[index].requestFocus();
        else (feed.hasHidden() ? restore : refresh).requestFocus();
    }

    private void story(final Story story) {
        if (story == null || actions != null && actions.isShowing()) return;
        String host = FeedHeadlines.host(story.url);
        String[] options = host == null ? new String[]{"Hide headline"}
                : new String[]{"Open in " + host, "Hide headline"};
        actions = new AlertDialog.Builder(this).setTitle(story.title)
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (which == 0 && !story.url.isEmpty()) {
                            try {
                                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(story.url))
                                        .addCategory(Intent.CATEGORY_BROWSABLE));
                            } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
                                Toast.makeText(CustomFeedActivity.this, "No app can open this link",
                                        Toast.LENGTH_LONG).show();
                            }
                            return;
                        }
                        int index = 0;
                        for (int i = 0; i < entries.length; i++)
                            if (entries[i].getTag() == story) index = i;
                        feed.hide(story);
                        show();
                        focusTitle(index);
                    }
                }).setNegativeButton("Cancel", null).show();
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
        refresh.requestFocus();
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
                        boolean focusResults = refresh.hasFocus();
                        show();
                        if (focusResults) focusTitle(0);
                    }
                });
            }
        });
    }

    private void show() {
        String host = FeedHeadlines.host(feed.address());
        List<Story> items = feed.items();
        boolean failed = !feed.error().isEmpty();
        String state = loading ? "Checking..." : failed ? feed.error() : items.size() + (items.size() == 1 ? " title" : " titles");
        if (failed && !loading && items.size() > 0) state += " Showing saved titles.";
        status.setText(host == null ? "Add a public RSS, Atom or JSON feed. Anyone using this TV can read its titles."
                : host + "    " + state);
        if (offset >= items.size()) offset = 0;
        if (feed.hasHidden()) status.append("    Some headlines hidden");
        for (int i = 0; i < entries.length; i++) {
            int position = offset + i;
            Story item = position < items.size() ? items.get(position) : null;
            entries[i].setTag(item);
            entries[i].setText(item == null ? "" : (position + 1) + ". " + item.title);
            entries[i].setVisibility(item == null ? View.GONE : View.VISIBLE);
        }
        more.setText(offset + entries.length >= items.size() ? "First titles" : "Next titles");
        more.setVisibility(items.size() > entries.length ? View.VISIBLE : View.GONE);
        restore.setVisibility(feed.hasHidden() ? View.VISIBLE : View.GONE);
        refresh.setText(loading ? "Checking..." : failed ? "Retry" : "Refresh");
        refresh.setVisibility(host != null ? View.VISIBLE : View.GONE);
        forget.setVisibility(refresh.getVisibility());
    }
}
