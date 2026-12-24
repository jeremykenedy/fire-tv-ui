package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import com.jeremykenedy.firetv.ui.PlexFeedSettings.Audience;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PlexFeedSettingsActivity extends CardActivity {
    private LinearLayout body;
    private TextView status;
    private TextView additions;
    private TextView progress;
    private TextView historyRange;
    private final List<TextView> feeds = new ArrayList<>();
    private PlexConnection connection;
    private PlexFeedSettings settings;
    private boolean reading;
    private long activeRequest;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Plex library feeds");
        body = scrollBody();
        try {
            connection = PlexConnection.load(this);
            if (connection == null) {
                body.addView(text("Connect your own Plex server first.", 18, MUTED));
                return;
            }
            settings = connection.feeds;
            render();
            additions.requestFocus();
        } catch (Exception unavailable) {
            body.addView(
                    text(
                            "This TV's private Plex settings could not be read. Recheck the"
                                    + " approved link without clearing it.",
                            18,
                            MUTED));
        }
    }

    private void render() {
        body.removeAllViews();
        body.addView(
                text(
                        "Choose the library feeds shown on Home. These settings stay private to"
                                + " this TV and server. Refresh library cards after changes.",
                        18,
                        MUTED));
        additions = button("", new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) { chooseAdditions(); }
        });
        addButton(body, additions);
        progress = button("", new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) { chooseProgress(); }
        });
        addButton(body, progress);
        feeds.clear();
        for (int i = 0; i < PlexFeedSettings.KEYS.length; i++) {
            final String key = PlexFeedSettings.KEYS[i];
            TextView feed = button("", new android.view.View.OnClickListener() {
                @Override public void onClick(android.view.View view) {
                    Set<String> enabled = new LinkedHashSet<>(settings.enabled);
                    if (!enabled.remove(key)) enabled.add(key);
                    save(settings.withFeeds(enabled, settings.cards));
                }
            });
            feeds.add(feed);
            addButton(body, feed);
        }
        historyRange = button("", new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) { chooseHistoryRange(); }
        });
        addButton(body, historyRange);
        updateFeedLabels();
        body.addView(
                text(
                        "Continue Watching uses the authorized Plex account. Activity user filters"
                            + " apply only to Currently playing and Recently watched. They do not"
                            + " switch a Plex profile or unlock another user's Continue Watching.",
                        17,
                        MUTED));
        addButton(
                body,
                button(
                        "Other users' Continue Watching",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                startActivity(
                                        new android.content.Intent(
                                                PlexFeedSettingsActivity.this,
                                                PlexHomeActivity.class));
                            }
                        }));
        addButton(
                body,
                button(
                        audienceLabel(),
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                chooseAudience((TextView) view);
                            }
                        }));
        addButton(
                body,
                button(
                        "Per-feed card limit: " + settings.cards,
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                cardLimit((TextView) view);
                            }
                        }));
        body.addView(
                text(
                        "Up to 24 cards are shared across enabled feeds. Activity is limited to"
                            + " what your server permits; administrators may see all users, while"
                            + " other accounts see their own activity.",
                        17,
                        MUTED));
        addButton(
                body,
                button(
                        "Back to connection and refresh",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                finish();
                            }
                        }));
        status = text("Changes are saved privately on this TV.", 17, MUTED);
        body.addView(status);
    }

    private void updateFeedLabels() {
        historyRange.setText("Watch history: " + settings.historyRange.label);
        progress.setText("My Continue Watching: " + settings.progress.label);
        PlexFeedSettings.Additions current = settings.additions();
        additions.setText("New titles: " + (current == null ? "Custom" : current.label));
        for (int i = 0; i < feeds.size(); i++) {
            boolean enabled = settings.enabled.contains(PlexFeedSettings.KEYS[i]);
            feeds.get(i).setText(PlexFeedSettings.LABELS[i] + (enabled ? ": On" : ": Off"));
        }
    }

    private void chooseHistoryRange() {
        PlexFeedSettings.HistoryRange[] choices = PlexFeedSettings.HistoryRange.values();
        String[] labels = new String[choices.length];
        for (int i = 0; i < choices.length; i++) labels[i] = choices[i].label;
        new AlertDialog.Builder(this)
                .setTitle("Recently watched")
                .setSingleChoiceItems(labels, settings.historyRange.ordinal(),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface dialog, int which) {
                                if (save(settings.withHistoryRange(choices[which]))) dialog.dismiss();
                            }
                        })
                .show();
    }

    private void chooseProgress() {
        PlexFeedSettings.Progress[] choices = PlexFeedSettings.Progress.values();
        String[] labels = new String[choices.length];
        for (int i = 0; i < choices.length; i++) labels[i] = choices[i].label;
        new AlertDialog.Builder(this)
                .setTitle("My Continue Watching")
                .setSingleChoiceItems(labels, settings.progress.ordinal(),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface dialog, int which) {
                                if (save(settings.withProgress(choices[which]))) dialog.dismiss();
                            }
                        })
                .show();
    }

    private void chooseAdditions() {
        final PlexFeedSettings.Additions[] choices = PlexFeedSettings.Additions.values();
        String[] labels = new String[choices.length];
        for (int i = 0; i < choices.length; i++) labels[i] = choices[i].label;
        PlexFeedSettings.Additions current = settings.additions();
        new AlertDialog.Builder(this)
                .setTitle("New movies and TV episodes")
                .setSingleChoiceItems(labels, current == null ? -1 : current.ordinal(),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface dialog, int which) {
                                if (save(settings.withAdditions(choices[which]))) dialog.dismiss();
                            }
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private boolean save(PlexFeedSettings next) {
        long request = PlexSession.begin();
        try {
            PlexConnection current = PlexConnection.load(this);
            if (current == null || !current.sourceKey().equals(connection.sourceKey()))
                throw new IllegalStateException(
                        "The Plex connection changed. Reopen feed settings.");
            boolean saved =
                    PlexSession.commit(
                            request,
                            new PlexSession.Change() {
                                @Override
                                public void apply() throws Exception {
                                    current.withFeeds(next).save(PlexFeedSettingsActivity.this);
                                }
                            });
            if (!saved) return false;
            settings = next;
            updateFeedLabels();
            status.setText(
                    "Saved. Up to "
                            + next.limit()
                            + " cards per enabled feed. Refresh library cards to apply your"
                            + " choices.");
            return true;
        } catch (Exception unavailable) {
            status.setText("These changes could not be saved. The previous settings were kept.");
            return false;
        }
    }

    private void cardLimit(TextView action) {
        int[] choices = {4, 6, 8, 12};
        String[] labels = {"4 cards", "6 cards", "8 cards", "12 cards"};
        int selected = 0;
        for (int i = 0; i < choices.length; i++) if (settings.cards == choices[i]) selected = i;
        new AlertDialog.Builder(this)
                .setTitle("Cards per feed")
                .setSingleChoiceItems(
                        labels,
                        selected,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                if (save(settings.withFeeds(settings.enabled, choices[which]))) {
                                    action.setText("Per-feed card limit: " + settings.cards);
                                    dialog.dismiss();
                                }
                            }
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String audienceLabel() {
        return "Activity users: " + viewerCount(Audience.BOTH);
    }

    private String viewerCount(Audience audience) {
        if (audience == Audience.BOTH && !settings.users.equals(settings.historyUsers))
            return "Separate filters";
        int count = settings.viewers(audience).size();
        return count == 0 ? "All available" : count + " selected";
    }

    private void chooseAudience(final TextView action) {
        if (reading) return;
        final Audience[] options = Audience.values();
        String[] labels = new String[options.length];
        for (int i = 0; i < options.length; i++)
            labels[i] = options[i].label + ": " + viewerCount(options[i]);
        new AlertDialog.Builder(this)
                .setTitle("Activity users")
                .setItems(labels, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface dialog, int which) {
                        findUsers(action, options[which]);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void findUsers(TextView action, Audience audience) {
        if (reading) return;
        reading = true;
        final long request = activeRequest = PlexSession.begin();
        status.setText("Reading users exposed by your server and its recent activity...");
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    PlexConnection current =
                                            PlexConnection.load(PlexFeedSettingsActivity.this);
                                    if (current == null
                                            || !current.sourceKey().equals(connection.sourceKey()))
                                        throw new IllegalStateException();
                                    PlexApi api =
                                            new PlexApi(PlexFeedSettingsActivity.this, request);
                                    Map<String, String> users = new LinkedHashMap<>();
                                    try {
                                        users.putAll(
                                                PlexFeedData.accounts(
                                                        api.server(current, "/accounts", 100)));
                                    } catch (PlexApi.RequestFailure unavailable) {
                                        /* Recent activity remains available independently. */
                                    }
                                    int failed = 0;
                                    for (String path :
                                            new String[] {
                                                "/status/sessions/history/all?sort=viewedAt:desc",
                                                "/status/sessions"
                                            }) {
                                        try {
                                            users.putAll(
                                                    PlexFeedData.users(
                                                            PlexFeedData.namedActivity(
                                                                    api.server(current, path, 100),
                                                                    users)));
                                        } catch (PlexApi.RequestFailure unavailable) {
                                            failed++;
                                        }
                                    }
                                    if (failed == 2 && users.isEmpty())
                                        throw new java.io.IOException();
                                    final boolean partial = failed != 0;
                                    runOnUiThread(
                                            new Runnable() {
                                                @Override
                                                public void run() {
                                                    reading = false;
                                                    if (isFinishing()
                                                            || isDestroyed()
                                                            || !PlexSession.current(request))
                                                        return;
                                                    chooseUsers(users, action, partial, audience);
                                                }
                                            });
                                } catch (Exception unavailable) {
                                    runOnUiThread(
                                            new Runnable() {
                                                @Override
                                                public void run() {
                                                    reading = false;
                                                    if (!isFinishing()
                                                            && !isDestroyed()
                                                            && PlexSession.current(request))
                                                        status.setText(
                                                                "Activity users could not be read"
                                                                    + " with this connection."
                                                                    + " Existing choices were kept."
                                                                    + " Try refreshing library"
                                                                    + " cards first.");
                                                }
                                            });
                                }
                            }
                        },
                        "read-authorized-plex-users")
                .start();
    }

    @Override
    protected void onDestroy() {
        PlexSession.cancel(activeRequest);
        super.onDestroy();
    }

    private void chooseUsers(Map<String, String> available, TextView action, boolean partial, Audience audience) {
        Set<String> previous = new LinkedHashSet<>(settings.viewers(audience));
        if (audience == Audience.BOTH) {
            previous.addAll(settings.users);
            previous.addAll(settings.historyUsers);
        }
        for (String selected : previous)
            if (!available.containsKey(selected))
                available.put(selected, "Previously selected user " + selected);
        if (available.isEmpty()) {
            status.setText(
                    partial
                            ? "Some activity could not be read, and no available users were found."
                                    + " Existing choices were kept."
                            : "The server has not exposed any recent activity users. Existing"
                                    + " choices were kept.");
            return;
        }
        List<String> ids = new ArrayList<>(available.keySet());
        String[] labels = PlexFeedData.viewerLabels(available).toArray(new String[0]);
        boolean[] checked = new boolean[ids.size()];
        Set<String> selected = new LinkedHashSet<>(settings.viewers(audience));
        for (int i = 0; i < ids.size(); i++) {
            checked[i] = selected.contains(ids.get(i));
        }
        new AlertDialog.Builder(this)
                .setTitle("Activity users: " + audience.label)
                .setMultiChoiceItems(
                        labels,
                        checked,
                        new android.content.DialogInterface.OnMultiChoiceClickListener() {
                            @Override
                            public void onClick(
                                    android.content.DialogInterface dialog,
                                    int which,
                                    boolean checked) {
                                if (checked) selected.add(ids.get(which));
                                else selected.remove(ids.get(which));
                            }
                        })
                .setPositiveButton(
                        "Save selection",
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                if (selected.size() > 32) {
                                    status.setText(
                                            "Select up to 32 users, or choose All available.");
                                    return;
                                }
                                if (selected.isEmpty()) {
                                    status.setText(
                                            "Select at least one user, or choose All available.");
                                    return;
                                }
                                if (save(settings.withUsers(audience, selected))) action.setText(audienceLabel());
                            }
                        })
                .setNeutralButton(
                        "All available",
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                if (save(settings.withUsers(audience, java.util.Collections.<String>emptySet())))
                                    action.setText(audienceLabel());
                            }
                        })
                .setNegativeButton("Cancel", null)
                .show();
        status.setText(
                (partial ? "Some activity could not be read. " : "")
                        + "Matching names include user IDs. Choices filter activity"
                        + " only; no profile is switched.");
    }
}
