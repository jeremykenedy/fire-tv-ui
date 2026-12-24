package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.jeremykenedy.firetv.ui.WatchFilters.Order;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class WhatToWatchActivity extends CardActivity {
    static final String BY_APP = "browse_by_app";
    private boolean byApp;
    private String selectedApp, lastApp;

    private static final String[] TYPES = {"Movies and shows", "Movies", "Shows"};
    private static final int PAGE = 12;
    private final WatchFilters filters = new WatchFilters();
    private final Set<String> liked = new HashSet<>();
    private WatchFilters.Likes likes;
    private SharedPreferences prefs;
    private WatchNextTitles feed;
    private LinearLayout body;
    private boolean editing, selectedDetails;
    private int offset, generation;
    private String returnKey, collection;
    private Tonight tonight;
    private final List<WatchNextTitles.Item> availableTonight = new ArrayList<>();
    private boolean savedOnly;
    private Order order;
    private boolean focusFirst;
    private TextView heading;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        byApp = getIntent().getBooleanExtra(BY_APP, false);
        savedOnly = !byApp && getIntent().getBooleanExtra("tonight", false);
        if (byApp && state != null) {
            selectedApp = state.getString("selected_app");
            lastApp = state.getString("last_app");
            offset = state.getInt("offset");
        }
        heading = text(savedOnly ? "Tonight watchlist" : "What to Watch", 28, focusColor());
        if (byApp) heading.setText("Browse titles by app");
        heading.setMaxLines(2);
        heading.setEllipsize(android.text.TextUtils.TruncateAt.END);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setPadding(0, 0, 0, dp(8));
        card.addView(heading);
        body = scrollBody();
        prefs = getSharedPreferences("what_to_watch", MODE_PRIVATE);
        liked.addAll(prefs.getStringSet("liked", Collections.<String>emptySet()));
        try {
            order = Order.valueOf(prefs.getString("order", Order.PICKS.name()));
        } catch (IllegalArgumentException invalid) {
            order = Order.PICKS;
        }
        filters.type = prefs.getInt("type", 0);
        filters.minutes = prefs.getInt("minutes", 0);
        filters.allGenres = prefs.getBoolean("all_genres", false);
        filters.ratedOnly = prefs.getBoolean("rated_only", false);
        filters.rating = prefs.getInt("rating", 0);
        filters.votes = prefs.getInt("votes", 0);
        filters.library = prefs.getString("library", "");
        filters.source = prefs.getString("source", "");
        filters.include.addAll(prefs.getStringSet("include", Collections.<String>emptySet()));
        filters.exclude.addAll(prefs.getStringSet("exclude", Collections.<String>emptySet()));
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (byApp) {
            state.putString("selected_app", selectedApp);
            state.putString("last_app", lastApp);
            state.putInt("offset", offset);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        tonight = new Tonight(this);
        load(null);
    }

    @Override protected void onPause() {
        generation++;
        super.onPause();
    }

    private void load(final WatchNextTitles.Item open) {
        final int request = ++generation;
        final boolean allTypes = byApp || savedOnly;
        clear();
        note("Reading titles...");
        new Thread(new Runnable() {
            @Override public void run() {
                final WatchNextTitles latest = WatchNextTitles.load(getApplicationContext(), allTypes);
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

    private void appTitles() {
        if (feed.message != null) note(feed.message);
        if (feed.libraryError != null) note(feed.libraryError);
        TextView refresh = button("Refresh titles", new View.OnClickListener() {
            @Override public void onClick(View view) { load(null); }
        });
        if (selectedApp == null) {
            heading.setText("Browse titles by app");
            Map<String, Integer> counts = feed.countsByApp();
            if (counts.isEmpty() && feed.message == null && feed.libraryError == null)
                note("No visible titles yet. Open a supported app, then refresh its shared cards.");
            TextView focus = null;
            List<String> apps = new ArrayList<>(counts.keySet());
            Collections.sort(apps, new Comparator<String>() {
                @Override public int compare(String a, String b) {
                    return feed.sources.get(a).compareToIgnoreCase(feed.sources.get(b));
                }
            });
            for (String app : apps) {
                int count = counts.get(app);
                String name = feed.sources.get(app);
                if (Collections.frequency(feed.sources.values(), name) > 1) name += " (" + app + ")";
                TextView row = button(name + " (" + count + ")", new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        lastApp = selectedApp = app;
                        offset = 0;
                        results();
                    }
                });
                addButton(body, row);
                if (focus == null || app.equals(lastApp)) focus = row;
            }
            addButton(body, refresh);
            (focus == null ? refresh : focus).requestFocus();
            return;
        }
        List<WatchNextTitles.Item> matches = new ArrayList<>();
        for (WatchNextTitles.Item item : feed.items)
            if (selectedApp.equals(item.service)) matches.add(item);
        heading.setText(matches.isEmpty() ? "No visible titles" : feed.sources.get(selectedApp));
        if (matches.isEmpty()) note("This app has no visible titles. Press Back to choose another app.");
        if (offset >= matches.size()) offset = 0;
        addButton(body, refresh);
        focusFirst = true;
        titleRows(matches, refresh).requestFocus();
    }

    private void results() {
        clear();
        if (byApp) {
            appTitles();
            return;
        }
        heading.setText(savedOnly ? "Tonight watchlist" : "What to Watch");
        List<WatchNextTitles.Item> matches = new ArrayList<>();
        final Map<String, Integer> counts = new TreeMap<>();
        for (WatchNextTitles.Item item : feed.items) {
            if (savedOnly) {
                if (tonight.size() == 0) break;
                if (tonight.contains(item) && canOpen(item)) matches.add(item);
            } else if (filters.inLibrary(item.libraries) && filters.matchesTitle(item.title)
                    && filters.matches(item.service, item.movie, item.duration, item.genres, item.score)) {
                for (String genre : item.genres) {
                    Integer count = counts.get(genre);
                    counts.put(genre, count == null ? 1 : count + 1);
                }
                if (collection == null || item.genres.contains(collection)) matches.add(item);
            }
        }
        availableTonight.clear();
        if (savedOnly) {
            Map<String, WatchNextTitles.Item> items = new java.util.LinkedHashMap<>();
            for (WatchNextTitles.Item item : matches) items.put(item.identity, item);
            for (String id : tonight.ordered(new ArrayList<>(items.keySet())))
                availableTonight.add(items.get(id));
            matches = availableTonight;
        }
        if (!savedOnly && order != Order.PICKS) {
            Collections.sort(matches, new Comparator<WatchNextTitles.Item>() {
                @Override public int compare(WatchNextTitles.Item a, WatchNextTitles.Item b) {
                    return order.compare(a.score, b.score);
                }
            });
        } else if (!savedOnly && !liked.isEmpty()) {
            likes = new WatchFilters.Likes();
            for (WatchNextTitles.Item item : feed.items) {
                if (filters.inLibrary(item.libraries) && liked.contains(item.identity)) likes.add(item.genres);
            }
            Collections.sort(matches, new Comparator<WatchNextTitles.Item>() {
                @Override public int compare(WatchNextTitles.Item a, WatchNextTitles.Item b) {
                    return Integer.compare(rank(b), rank(a));
                }
            });
        }
        if (returnKey != null) {
            for (int i = 0; i < matches.size(); i++) {
                if (matches.get(i).key.equals(returnKey)) offset = i / PAGE * PAGE;
            }
        }
        if (offset >= matches.size()) offset = 0;
        if (savedOnly) {
            if (tonight.size() == 0) note("Choose a title in What to Watch and select Save to Tonight.");
            else {
                int missing = tonight.size() - matches.size();
                note(tonight.size() + " saved. " + (missing == 0 ? "Your apps decide what is available to play."
                        : missing + " hidden or unavailable. Refresh to check again."));
            }
            if (feed.message != null) note(feed.message);
        } else if (filters.acrossLibraries() && (feed.message != null || feed.libraryError != null)) {
            if (feed.message != null) note(feed.message);
            if (feed.libraryError != null) note(feed.libraryError);
            note(matches.size() + " matches in available titles.");
        } else if (!filters.acrossLibraries() && filters.library.isEmpty() && feed.message != null) note(feed.message);
        else if (!filters.acrossLibraries() && !filters.library.isEmpty() && feed.libraryError != null) note(feed.libraryError);
        else if (!filters.acrossLibraries() && !feed.libraries.containsKey(filters.library)) note("This library is unavailable. Choose another library in Filters.");
        else if (matches.isEmpty()) note("No matches. Change your filters or refresh the list.");
        else {
            String count = matches.size() == 1 ? "1 match" : matches.size() + " matches";
            if (matches.size() > PAGE) count = (offset + 1) + " to " + Math.min(offset + PAGE, matches.size())
                    + " of " + count;
            note(count + " from " + (filters.acrossLibraries() ? "all shared titles" : libraryName()) + ". Your apps decide what is available to play.");
        }
        TextView filterButton = button("Filters", new View.OnClickListener() {
            @Override public void onClick(View v) { settings(); }
        });
        if (!savedOnly) {
            addButton(body, filterButton);
            addButton(body, button(filters.searching() ? "Search: " + filters.query() : "Search all titles",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { search(); }
                    }));
            if (filters.searching()) addButton(body, button("Clear search", new View.OnClickListener() {
                @Override public void onClick(View v) { searchFor(""); }
            }));
        }
        TextView sort = button("Sort: " + order.label, new View.OnClickListener() {
            @Override public void onClick(View v) { chooseOrder(); }
        });
        if (!savedOnly) addButton(body, sort);
        TextView browse = null;
        if (!savedOnly && (!counts.isEmpty() || collection != null)) {
            browse = button(collection == null ? "Browse genres" : "Genre: " + collection, new View.OnClickListener() {
                @Override public void onClick(View v) { browseGenres(counts); }
            });
            addButton(body, browse);
        }
        TextView switchList = button(savedOnly ? "Browse What to Watch" : "Tonight watchlist (" + tonight.size() + ")",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        savedOnly = !savedOnly;
                        offset = 0;
                        load(null);
                    }
                });
        addButton(body, switchList);
        addButton(body, button(savedOnly || filters.searching() || !filters.library.isEmpty() ? "Refresh titles" : "Refresh Watch Next", new View.OnClickListener() {
            @Override public void onClick(View v) { load(null); }
        }));
        if (savedOnly && !availableTonight.isEmpty()) {
            addButton(body, button("Pick for me", new View.OnClickListener() {
                @Override public void onClick(View v) { chooseRuntime(); }
            }));
        }
        TextView focus = savedOnly ? switchList : filterButton;
        if (collection != null && browse != null) focus = browse;
        if (focusFirst && !savedOnly) focus = sort;
        focus = titleRows(matches, focus);
        if (savedOnly && tonight.arranged()) {
            addButton(body, button("Restore app order", new View.OnClickListener() {
                @Override public void onClick(View view) {
                    tonight.resetOrder();
                    offset = 0;
                    results();
                }
            }));
        }
        if (savedOnly && tonight.size() > 0) {
            addButton(body, button("Clear Tonight watchlist", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    AlertDialog prompt = new AlertDialog.Builder(WhatToWatchActivity.this)
                            .setTitle("Clear Tonight watchlist?")
                            .setMessage("Remove all saved titles on this TV, including unavailable ones. This leaves your apps and watch history unchanged.")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Clear", new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface dialog, int which) {
                                    tonight.clear();
                                    results();
                                }
                            }).show();
                    prompt.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
                }
            }));
        }
        if (!HiddenCards.keys(this).isEmpty()) {
            addButton(body, button("Restore hidden cards", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(WhatToWatchActivity.this, HiddenCardsActivity.class));
                }
            }));
        }
        focus.requestFocus();
    }

    private TextView titleRows(List<WatchNextTitles.Item> matches, TextView focus) {
        for (int i = offset; i < Math.min(offset + PAGE, matches.size()); i++) {
            final WatchNextTitles.Item item = matches.get(i);
            String source = byApp || (!savedOnly && filters.acrossLibraries()) ? origin(item) : feed.sources.get(item.service);
            TextView row = button(item.title + "\n" + item.description(source, false) + reason(item),
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { details(item); }
                    });
            addButton(body, row);
            if (item.key.equals(returnKey) || ((savedOnly || focusFirst) && returnKey == null && i == offset)) focus = row;
        }
        returnKey = null;
        focusFirst = false;
        if (offset + PAGE < matches.size()) page("Next page", PAGE);
        if (offset > 0) page("Previous page", -PAGE);
        return focus;
    }

    private void chooseOrder() {
        final Order[] orders = Order.values();
        String[] choices = new String[orders.length];
        for (int i = 0; i < choices.length; i++) choices[i] = orders[i].label;
        new AlertDialog.Builder(this).setTitle("Sort matches")
                .setSingleChoiceItems(choices, order.ordinal(), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        order = orders[which];
                        prefs.edit().putString("order", order.name()).apply();
                        offset = 0;
                        focusFirst = true;
                        results();
                    }
                }).show();
    }

    private void search() {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(80)});
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("Movie or show title");
        input.setText(filters.query());
        input.setSelectAllOnFocus(true);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Search all titles")
                .setMessage("Search Watch Next and all visible libraries on this TV. Other filters still apply.")
                .setView(input).setNegativeButton("Cancel", null)
                .setPositiveButton("Search", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { searchFor(input.getText().toString()); }
                }).show();
        input.setNextFocusDownId(dialog.getButton(DialogInterface.BUTTON_POSITIVE).getId());
        input.requestFocus();
    }

    private void searchFor(String text) {
        filters.search(text);
        collection = null;
        offset = 0;
        results();
    }

    private String origin(WatchNextTitles.Item item) {
        if (!byApp && !filters.acrossLibraries()) return libraryName();
        if (item.libraries.isEmpty()) return feed.sources.get(item.service) + " / Watch Next";
        List<String> names = new ArrayList<>();
        for (String library : item.libraries) names.add(feed.libraries.get(library));
        return String.join(", ", names);
    }

    private void browseGenres(Map<String, Integer> counts) {
        final List<String> genres = new ArrayList<>(counts.keySet());
        String[] choices = new String[genres.size() + 1];
        choices[0] = "All matches";
        for (int i = 0; i < genres.size(); i++) {
            String genre = genres.get(i);
            choices[i + 1] = genre + " (" + counts.get(genre) + ")";
        }
        new AlertDialog.Builder(this).setTitle("Genres in your matches")
                .setItems(choices, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        collection = which == 0 ? null : genres.get(which - 1);
                        offset = 0;
                        results();
                    }
                }).show();
    }

    private int rank(WatchNextTitles.Item item) {
        return liked.contains(item.identity) ? 0 : likes.rank(item.genres);
    }

    private String reason(WatchNextTitles.Item item) {
        if (byApp || savedOnly || liked.isEmpty()) return "";
        if (liked.contains(item.identity)) return "\nLiked on this TV";
        if (order != Order.PICKS) return "";
        Set<String> shared = likes.shared(item.genres);
        return shared.isEmpty() ? "" : "\nGenres you liked: " + android.text.TextUtils.join(", ", shared);
    }

    private void explain(WatchNextTitles.Item item, String app) {
        StringBuilder why = new StringBuilder(item.libraries.isEmpty()
                ? app + " shared this title with Watch Next." : "From " + origin(item) + ".").append("\n\n");
        if (order != Order.PICKS) {
            why.append(order.explanation(item.score)).append("\nLikes do not change this order.\n\n");
        } else if (liked.contains(item.identity)) {
            why.append("You liked this title on this TV. It helps rank other picks.\n\n");
        } else if (!liked.isEmpty() && rank(item) > 0) {
            why.append("Your likes helped this title rank higher.\n");
            int examples = 0;
            for (WatchNextTitles.Item other : feed.items) {
                if (!filters.inLibrary(other.libraries) || !liked.contains(other.identity)) continue;
                Set<String> shared = new TreeSet<>(other.genres);
                shared.retainAll(item.genres);
                if (shared.isEmpty()) continue;
                why.append("You liked ").append(other.title).append(". Both share ")
                        .append(String.join(", ", shared)).append(".\n");
                if (++examples == 3) break;
            }
            why.append('\n');
        } else {
            why.append("No likes contributed to this pick.\n\n");
        }
        why.append(filters.matchedFilters(app, item.genres, collection));
        new AlertDialog.Builder(this).setTitle("Why this pick?").setMessage(why.toString())
                .setPositiveButton("Back to title", null).show();
    }

    private void saveLikes() {
        prefs.edit().putStringSet("liked", new HashSet<>(liked)).apply();
    }

    private void page(String label, final int step) {
        addButton(body, button(label, new View.OnClickListener() {
            @Override public void onClick(View v) { offset += step; results(); }
        }));
    }

    private boolean canOpen(WatchNextTitles.Item item) {
        Intent link = item.link();
        return link != null && link.resolveActivity(getPackageManager()) != null;
    }

    private void moveTitle(final WatchNextTitles.Item item) {
        final List<String> ids = new ArrayList<>();
        String[] positions = new String[availableTonight.size()];
        for (int i = 0; i < positions.length; i++) {
            WatchNextTitles.Item current = availableTonight.get(i);
            ids.add(current.identity);
            positions[i] = (i + 1) + ". " + current.title;
        }
        final int from = ids.indexOf(item.identity);
        new AlertDialog.Builder(this).setTitle("Move " + item.title + " to position")
                .setSingleChoiceItems(positions, from, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        if (which != from) tonight.move(ids, item.identity, which);
                        returnKey = item.key;
                        results();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void chooseRuntime() {
        long[] durations = new long[availableTonight.size()];
        for (int i = 0; i < durations.length; i++) durations[i] = availableTonight.get(i).duration;
        final List<TonightPicks> options = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int minutes : new int[]{0, 30, 60, 90, 120}) {
            TonightPicks picks = new TonightPicks(durations, minutes);
            if (picks.size() == 0) continue;
            options.add(picks);
            String label = minutes == 0 ? "Any length" : "Up to " + minutes + " minutes";
            labels.add(label + " (" + picks.size() + ")");
        }
        new AlertDialog.Builder(this).setTitle("Pick from Tonight by runtime")
                .setItems(labels.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        showPick(options.get(which));
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void showPick(TonightPicks picks) {
        details(availableTonight.get(picks.next()), picks);
    }

    private void details(WatchNextTitles.Item item) {
        details(item, null);
    }

    private void details(final WatchNextTitles.Item item, final TonightPicks picks) {
        clear();
        selectedDetails = true;
        returnKey = item.key;
        String app = feed.sources.get(item.service);
        heading.setText(item.title);
        note(item.description(app, true));
        note(savedOnly ? "You saved this title from " + app + ". Playback depends on the app."
                : "From " + origin(item) + "." + reason(item));
        boolean canOpen = canOpen(item);
        TextView first = null;
        if (canOpen) {
            first = button("Open in " + app, new View.OnClickListener() {
                @Override public void onClick(View v) { load(item); }
            });
            addButton(body, first);
        } else note("This app has no supported title link.");
        TextView another = null;
        if (picks != null && picks.size() > 1) {
            another = button("Pick another", new View.OnClickListener() {
                @Override public void onClick(View v) { showPick(picks); }
            });
            addButton(body, another);
        }
        if (canOpen || tonight.contains(item)) {
            addButton(body, button(tonight.contains(item) ? "Remove from Tonight" : "Save to Tonight",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            tonight.toggle(item);
                            if (savedOnly) {
                                returnKey = null;
                                results();
                            } else {
                                ((TextView) v).setText(tonight.contains(item) ? "Remove from Tonight" : "Save to Tonight");
                            }
                        }
                    }));
        }
        if (savedOnly && availableTonight.size() > 1) {
            addButton(body, button("Move in Tonight", new View.OnClickListener() {
                @Override public void onClick(View view) { moveTitle(item); }
            }));
        }
        if (!byApp && !savedOnly && (!item.genres.isEmpty() || liked.contains(item.identity))) {
            addButton(body, button(liked.contains(item.identity) ? "Remove like" : "Like for similar picks",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            if (!liked.remove(item.identity)) liked.add(item.identity);
                            saveLikes();
                            returnKey = null;
                            offset = 0;
                            results();
                        }
                    }));
        }
        if (!byApp && !savedOnly) {
            addButton(body, button("Why this pick?", new View.OnClickListener() {
                @Override public void onClick(View v) { explain(item, app); }
            }));
        }
        TextView back = button(byApp ? "Back to titles" : savedOnly ? "Back to Tonight" : "Back to matches", new View.OnClickListener() {
            @Override public void onClick(View v) { results(); }
        });
        addButton(body, back);
        addButton(body, button("Not interested (hide card on Home too)", new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    HiddenCards.hide(WhatToWatchActivity.this, item.key);
                    if (liked.remove(item.identity)) saveLikes();
                    load(null);
                } catch (Exception failure) { error(failure); }
            }
        }));
        if (another != null) another.requestFocus();
        else (canOpen ? first : back).requestFocus();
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
        note("Excluded genres always win. Titles need a known value for each limit you set.");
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
        addButton(body, button(filters.searching() ? "Library: All (choose to end search)" : "Library: " + libraryName(), new View.OnClickListener() {
            @Override public void onClick(View v) { chooseLibrary(); }
        }));
        if (feed.libraryError != null) note(feed.libraryError);
        limit(Limit.MINUTES, filters.minutes, new int[]{0, 30, 60, 90, 120, 150, 180});
        addButton(body, button(ratedLabel(), new View.OnClickListener() {
            @Override public void onClick(View v) {
                filters.ratedOnly = !filters.ratedOnly;
                ((TextView) v).setText(ratedLabel());
                save();
            }
        }));
        limit(Limit.RATING, filters.rating, new int[]{0, 50, 60, 70, 80, 90});
        limit(Limit.VOTES, filters.votes, new int[]{0, 10, 50, 100, 500, 1000});
        addButton(body, button("Clear filters", new View.OnClickListener() {
            @Override public void onClick(View v) {
                filters.include.clear();
                filters.exclude.clear();
                filters.type = filters.minutes = filters.rating = filters.votes = 0;
                filters.ratedOnly = filters.allGenres = false;
                filters.search("");
                filters.library = "";
                filters.source = "";
                save();
                settings();
            }
        }));
        if (!liked.isEmpty()) {
            addButton(body, button("Clear likes on this TV", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    liked.clear();
                    saveLikes();
                    offset = 0;
                    settings();
                }
            }));
        }
        Set<String> genres = new TreeSet<>();
        for (WatchNextTitles.Item item : feed.items) if (filters.inLibrary(item.libraries)) genres.addAll(item.genres);
        genres.addAll(filters.include);
        genres.addAll(filters.exclude);
        note(genres.isEmpty() ? "No genres shared by your apps." : "Select a genre to include, exclude or ignore it.");
        if (genres.size() > 1) {
            addButton(body, button(matchLabel(), new View.OnClickListener() {
                @Override public void onClick(View v) {
                    filters.allGenres = !filters.allGenres;
                    ((TextView) v).setText(matchLabel());
                    save();
                }
            }));
        }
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

    private String libraryName() {
        String name = feed.libraries.get(filters.library);
        return name == null ? "Unavailable" : name;
    }

    private void chooseLibrary() {
        final List<String> keys = new ArrayList<>(feed.libraries.keySet());
        new AlertDialog.Builder(this).setTitle("Library")
                .setSingleChoiceItems(feed.libraries.values().toArray(new String[0]), keys.indexOf(filters.library),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                filters.search("");
                                filters.library = keys.get(which);
                                save();
                                dialog.dismiss();
                                settings();
                            }
                        }).show();
    }

    private String sourceLabel() {
        if (filters.source.isEmpty()) return "All apps";
        String name = feed.sources.get(filters.source);
        return name == null ? "App unavailable (select to reset)" : "App: " + name;
    }

    private String ratedLabel() {
        return "Require a rating: " + (filters.ratedOnly ? "Yes" : "No");
    }

    private String matchLabel() {
        return filters.allGenres ? "Match all included genres" : "Match any included genre";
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
        collection = null;
        offset = 0;
        prefs.edit().putInt("type", filters.type).putInt("minutes", filters.minutes)
                .putBoolean("all_genres", filters.allGenres)
                .putBoolean("rated_only", filters.ratedOnly)
                .putInt("rating", filters.rating).putInt("votes", filters.votes)
                .putString("library", filters.library).putString("source", filters.source).putStringSet("include", filters.include)
                .putStringSet("exclude", filters.exclude).apply();
    }

    @Override public void onBackPressed() {
        if (editing || selectedDetails) results();
        else if (byApp && selectedApp != null) {
            selectedApp = null;
            offset = 0;
            results();
        } else if (!savedOnly && collection != null) {
            collection = null;
            offset = 0;
            results();
        } else if (!savedOnly && filters.searching()) searchFor("");
        else super.onBackPressed();
    }
}
