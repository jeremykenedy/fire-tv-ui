package com.jeremykenedy.firetv.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class WhatToWatchActivity extends CardActivity {
    private static final String[] TYPES = {"Movies and shows", "Movies", "Shows"};
    private static final int PAGE = 12;
    private final WatchFilters filters = new WatchFilters();
    private SharedPreferences prefs;
    private WatchNextTitles feed;
    private LinearLayout body;
    private boolean editing, selectedDetails;
    private int offset, generation;
    private String returnKey;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("What to Watch");
        body = scrollBody();
        prefs = getSharedPreferences("what_to_watch", MODE_PRIVATE);
        filters.type = prefs.getInt("type", 0);
        filters.minutes = prefs.getInt("minutes", 0);
        filters.rating = prefs.getInt("rating", 0);
        filters.votes = prefs.getInt("votes", 0);
        filters.source = prefs.getString("source", "");
        filters.include.addAll(prefs.getStringSet("include", Collections.<String>emptySet()));
        filters.exclude.addAll(prefs.getStringSet("exclude", Collections.<String>emptySet()));
    }

    @Override protected void onResume() {
        super.onResume();
        load(null);
    }

    @Override protected void onPause() {
        generation++;
        super.onPause();
    }

    private void load(final WatchNextTitles.Item open) {
        final int request = ++generation;
        clear();
        note("Reading Watch Next...");
        new Thread(new Runnable() {
            @Override public void run() {
                final WatchNextTitles latest = WatchNextTitles.load(getApplicationContext());
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (request != generation || isFinishing()) return;
                        feed = latest;
                        if (open == null) results();
                        else openCurrent(open);
                    }
                });
            }
        }).start();
    }

    private void clear() {
        editing = selectedDetails = false;
        body.removeAllViews();
        ((View) body.getParent()).scrollTo(0, 0);
    }

    private void note(String message) {
        TextView line = text(message, 17, MUTED);
        line.setPadding(0, dp(4), 0, dp(12));
        body.addView(line);
    }

    private void results() {
        clear();
        List<WatchNextTitles.Item> matches = new ArrayList<>();
        for (WatchNextTitles.Item item : feed.items) {
            if (filters.matches(item.source, item.movie, item.duration, item.genres, item.score)) matches.add(item);
        }
        if (offset >= matches.size()) offset = 0;
        if (feed.message != null) note(feed.message);
        else if (matches.isEmpty()) note("No matches. Change your filters or refresh Watch Next.");
        else {
            String count = matches.size() == 1 ? "1 match" : matches.size() + " matches";
            if (matches.size() > PAGE) count = (offset + 1) + " to " + Math.min(offset + PAGE, matches.size())
                    + " of " + count;
            note(count + " from Watch Next. Your apps decide what is available to play.");
        }
        TextView edit = button("Filters", new View.OnClickListener() {
            @Override public void onClick(View v) { settings(); }
        });
        addButton(body, edit);
        addButton(body, button("Refresh Watch Next", new View.OnClickListener() {
            @Override public void onClick(View v) { load(null); }
        }));
        TextView focus = edit;
        for (int i = offset; i < Math.min(offset + PAGE, matches.size()); i++) {
            final WatchNextTitles.Item item = matches.get(i);
            TextView row = button(item.title + "\n" + item.description(feed.sources.get(item.source)),
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { details(item); }
                    });
            addButton(body, row);
            if (item.key.equals(returnKey)) focus = row;
        }
        returnKey = null;
        if (offset + PAGE < matches.size()) page("Next page", PAGE);
        if (offset > 0) page("Previous page", -PAGE);
        if (!HiddenCards.keys(this).isEmpty()) {
            addButton(body, button("Restore hidden cards", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(WhatToWatchActivity.this, HiddenCardsActivity.class));
                }
            }));
        }
        focus.requestFocus();
    }

    private void page(String label, final int step) {
        addButton(body, button(label, new View.OnClickListener() {
            @Override public void onClick(View v) { offset += step; results(); }
        }));
    }

    private void details(final WatchNextTitles.Item item) {
        clear();
        selectedDetails = true;
        returnKey = item.key;
        String app = feed.sources.get(item.source);
        body.addView(text(item.title, 22, INK));
        note(item.description(app));
        note(app + " shared this title with Watch Next. It matches your current filters.");
        Intent link = item.link();
        boolean canOpen = link != null && link.resolveActivity(getPackageManager()) != null;
        TextView first = null;
        if (canOpen) {
            first = button("Open in " + app, new View.OnClickListener() {
                @Override public void onClick(View v) { load(item); }
            });
            addButton(body, first);
        } else note("This app has no supported title link.");
        TextView back = button("Back to matches", new View.OnClickListener() {
            @Override public void onClick(View v) { results(); }
        });
        addButton(body, back);
        addButton(body, button("Not interested (hide card on Home too)", new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    HiddenCards.hide(WhatToWatchActivity.this, item.key);
                    load(null);
                } catch (Exception failure) { error(failure); }
            }
        }));
        (canOpen ? first : back).requestFocus();
    }

    private void openCurrent(WatchNextTitles.Item item) {
        for (WatchNextTitles.Item current : feed.items) {
            if (item.key.equals(current.key) && item.title.equals(current.title)
                    && item.route.equals(current.route) && item.source.equals(current.source)) {
                try {
                    startActivity(current.link());
                    return;
                } catch (RuntimeException unavailable) { break; }
            }
        }
        results();
        error(new IllegalStateException("This title changed or is no longer available. Choose another match."));
    }

    private void settings() {
        clear();
        editing = true;
        note("Choose any included genre. Exclusions win. Titles need a known value for each limit you set.");
        TextView show = button("Show matches", new View.OnClickListener() {
            @Override public void onClick(View v) { results(); }
        });
        addButton(body, show);
        addButton(body, button(TYPES[filters.type], new View.OnClickListener() {
            @Override public void onClick(View v) {
                filters.type = (filters.type + 1) % TYPES.length;
                ((TextView) v).setText(TYPES[filters.type]);
                save();
            }
        }));
        final List<String> apps = new ArrayList<>(feed.sources.keySet());
        apps.add(0, "");
        addButton(body, button(sourceLabel(), new View.OnClickListener() {
            @Override public void onClick(View v) {
                filters.source = apps.get((apps.indexOf(filters.source) + 1) % apps.size());
                ((TextView) v).setText(sourceLabel());
                save();
            }
        }));
        limit(Limit.MINUTES, filters.minutes, new int[]{0, 30, 60, 90, 120, 150, 180});
        limit(Limit.RATING, filters.rating, new int[]{0, 50, 60, 70, 80, 90});
        limit(Limit.VOTES, filters.votes, new int[]{0, 10, 50, 100, 500, 1000});
        addButton(body, button("Clear filters", new View.OnClickListener() {
            @Override public void onClick(View v) {
                filters.include.clear();
                filters.exclude.clear();
                filters.type = filters.minutes = filters.rating = filters.votes = 0;
                filters.source = "";
                save();
                settings();
            }
        }));
        Set<String> genres = new TreeSet<>();
        for (WatchNextTitles.Item item : feed.items) genres.addAll(item.genres);
        genres.addAll(filters.include);
        genres.addAll(filters.exclude);
        note(genres.isEmpty() ? "No genres shared by your apps." : "Select a genre to include, exclude or ignore it.");
        for (final String genre : genres) {
            addButton(body, button(genreLabel(genre), new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (filters.include.remove(genre)) filters.exclude.add(genre);
                    else if (!filters.exclude.remove(genre)) filters.include.add(genre);
                    ((TextView) v).setText(genreLabel(genre));
                    save();
                }
            }));
        }
        show.requestFocus();
    }

    private String sourceLabel() {
        if (filters.source.isEmpty()) return "All apps";
        String name = feed.sources.get(filters.source);
        return name == null ? "App unavailable (select to reset)" : "App: " + name;
    }

    private String genreLabel(String genre) {
        return genre + (filters.include.contains(genre) ? " (include)"
                : filters.exclude.contains(genre) ? " (exclude)" : " (any)");
    }

    private enum Limit {
        MINUTES("Maximum minutes"), RATING("Minimum rating (%)"), VOTES("Minimum votes");
        final String label;
        Limit(String label) { this.label = label; }
    }

    private void limit(final Limit field, int value, final int[] choices) {
        final String name = field.label;
        addButton(body, button(limitLabel(name, value), new View.OnClickListener() {
            @Override public void onClick(View v) {
                int current = field == Limit.MINUTES ? filters.minutes
                        : field == Limit.VOTES ? filters.votes : filters.rating;
                int next = 0;
                for (int choice : choices) if (choice > current) { next = choice; break; }
                if (field == Limit.MINUTES) filters.minutes = next;
                else if (field == Limit.VOTES) filters.votes = next;
                else filters.rating = next;
                ((TextView) v).setText(limitLabel(name, next));
                save();
            }
        }));
    }

    private static String limitLabel(String name, int value) {
        return name + ": " + (value == 0 ? "Any" : String.valueOf(value));
    }

    private void save() {
        offset = 0;
        prefs.edit().putInt("type", filters.type).putInt("minutes", filters.minutes)
                .putInt("rating", filters.rating).putInt("votes", filters.votes)
                .putString("source", filters.source).putStringSet("include", filters.include)
                .putStringSet("exclude", filters.exclude).apply();
    }

    @Override public void onBackPressed() {
        if (editing || selectedDetails) results();
        else super.onBackPressed();
    }
}
