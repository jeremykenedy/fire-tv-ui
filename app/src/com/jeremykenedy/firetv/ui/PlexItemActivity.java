package com.jeremykenedy.firetv.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.net.URI;
import java.util.List;
import java.util.Map;

public final class PlexItemActivity extends CardActivity {
    private static final String PLEX = "com.plexapp.android";
    private static final String DETAILS = "Request title details in Plex";
    private LinearLayout reviews;
    private TextView details;
    private TextView status;
    private TextView manual;
    private TextView open;
    private TextView hide;
    private TextView hideShow;
    private PlexLibrary.Item currentItem;
    private String hiddenKey;
    private String source;
    private String id;
    private long request;
    private boolean reading;
    private boolean canOpen;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.rgb(35, 35, 35)));
        title("Your Plex library item");
        LinearLayout body = scrollBody();
        details = text("Reading this item from your Plex server...", 18, INK);
        body.addView(details);
        status = text("", 17, MUTED);
        status.setVisibility(View.GONE);
        body.addView(status);
        open =
                button(
                        DETAILS,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                readItem(canOpen);
                            }
                        });
        addButton(body, open);
        open.setVisibility(View.GONE);
        reviews = new LinearLayout(this);
        reviews.setOrientation(LinearLayout.VERTICAL);
        body.addView(reviews);
        manual = button("Open Plex to find the title manually", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (reading || currentItem == null || !active()) return;
                openPlex(null);
            }
        });
        addButton(body, manual);
        manual.setVisibility(View.GONE);
        hide = button("Hide this item", new View.OnClickListener() {
            @Override public void onClick(View view) {
                try {
                    HiddenCards.hide(PlexItemActivity.this, hiddenKey);
                    returnHome();
                } catch (IllegalArgumentException | IllegalStateException failure) {
                    error(failure);
                }
            }
        });
        addButton(body, hide);
        hide.setVisibility(View.GONE);
        hideShow = button("Hide entire show", new View.OnClickListener() {
            @Override public void onClick(View view) {
                hideEntireShow();
            }
        });
        addButton(body, hideShow);
        hideShow.setVisibility(View.GONE);
        Uri uri = getIntent().getData();
        if (uri == null
                || !"firetvui".equals(uri.getScheme())
                || !"plex".equals(uri.getAuthority())
                || uri.getQuery() != null
                || uri.getFragment() != null
                || !PlexValues.itemPath(uri.getEncodedPath())) {
            details.setText("This Plex card is invalid. Refresh your library cards.");
            return;
        }
        source = uri.getPathSegments().get(1);
        id = uri.getPathSegments().get(2);
        hiddenKey = FeaturedCardRules.key(getPackageName(), false,
                PlexValues.providerItemId(source, id), "");
        hide.setVisibility(View.VISIBLE);
        addButton(body, button("Hide all cards from Plex",
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        try {
                            FeaturedCardMenu.hideSource(PlexItemActivity.this, PLEX);
                            returnHome();
                        } catch (IllegalStateException failure) {
                            error(failure);
                        }
                    }
                }));
        addButton(body, button("Plex feed settings", new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(PlexItemActivity.this, PlexFeedSettingsActivity.class));
            }
        }));
        open.setVisibility(View.VISIBLE);
        open.requestFocus();
        request = PlexSession.begin();
        readItem(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (request != 0 && !PlexSession.current(request)) recreate();
    }

    private void readItem(boolean launch) {
        if (reading || !PlexSession.current(request)) return;
        reading = true;
        currentItem = null;
        canOpen = false;
        status.setVisibility(View.GONE);
        manual.setVisibility(View.GONE);
        reviews.removeAllViews();
        hideShow.setVisibility(View.GONE);
        open.setText("Checking Plex item...");
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    PlexConnection connection =
                                            PlexConnection.load(PlexItemActivity.this);
                                    connection =
                                            connection == null
                                                    ? null
                                                    : connection.forSource(source);
                                    if (connection == null) {
                                        showError(
                                                "This card belongs to a previous server connection."
                                                        + " Refresh your Plex library cards.");
                                        return;
                                    }
                                    PlexApi api = new PlexApi(PlexItemActivity.this, request);
                                    String machine =
                                            api.server(connection, "/identity")
                                                    .getJSONObject("MediaContainer")
                                                    .getString("machineIdentifier");
                                    if (connection.machine.isEmpty()
                                            || !connection.machine.equals(machine)) {
                                        showError(
                                                "The Plex server identity changed. Reconnect your"
                                                        + " server before opening this item.");
                                        return;
                                    }
                                    JSONObject metadata =
                                            api.server(connection, "/library/metadata/" + id);
                                    List<PlexLibrary.Item> items = PlexLibrary.items(metadata);
                                    if (items.isEmpty() || !id.equals(items.get(0).id)) {
                                        showError(
                                                "This item is no longer available on your server."
                                                        + " Refresh your Plex library cards.");
                                        return;
                                    }
                                    PlexLibrary.Item item = items.get(0);
                                    PlexReviews ratings = PlexReviews.parse(metadata, id);
                                    String detailsLink = PlexItemLinks.details(machine, item);
                                    runOnUiThread(
                                            new Runnable() {
                                                @Override
                                                public void run() {
                                                    if (!active()) return;
                                                    reading = false;
                                                    details.setText(
                                                            item.title
                                                                    + "\n\n"
                                                                    + item.summary
                                                                    + PlexItemLinks.savedProgress(
                                                                            item));
                                                    showReviews(ratings);
                                                    currentItem = item;
                                                    manual.setVisibility(View.VISIBLE);
                                                    hide.setText(PlexItemLinks.hideLabel(item));
                                                    hideShow.setVisibility(item.seriesId.isEmpty()
                                                            ? View.GONE : View.VISIBLE);
                                                    canOpen = detailsLink != null;
                                                    if (!canOpen) {
                                                        open.setText("Retry item check");
                                                        showStatus("No title link is available. Find this title manually in Plex.");
                                                    } else {
                                                        open.setText(DETAILS);
                                                        if (launch && hasWindowFocus()) openPlex(detailsLink);
                                                    }
                                                }
                                            });
                                } catch (Exception error) {
                                    showError(
                                            "This Plex item could not be read. Check your server or"
                                                    + " refresh your Plex connection.");
                                }
                            }
                        },
                        "read-plex-card-item")
                .start();
    }

    private void showReviews(PlexReviews ratings) {
        for (Map.Entry<String, String> score : ratings.scores.entrySet()) {
            reviews.addView(text(score.getKey() + "   " + score.getValue(), 17, INK));
        }
        for (Map.Entry<URI, String> review : ratings.links.entrySet()) {
            addButton(reviews, button("Read review from " + review.getValue(), new View.OnClickListener() {
                @Override public void onClick(View view) {
                    if (reading || !active()) return;
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(review.getKey().toASCIIString()));
                    intent.addCategory(Intent.CATEGORY_BROWSABLE);
                    try {
                        startActivity(intent);
                    } catch (ActivityNotFoundException | SecurityException unavailable) {
                        android.widget.Toast.makeText(PlexItemActivity.this,
                                "No browser could open this review.", android.widget.Toast.LENGTH_LONG).show();
                    }
                }
            }));
        }
    }

    private void hideEntireShow() {
        if (reading || currentItem == null || currentItem.seriesId.isEmpty() || !active()) return;
        reading = true;
        hideShow.setEnabled(false);
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    PlexConnection saved = PlexConnection.load(PlexItemActivity.this);
                    PlexConnection connection = saved == null ? null : saved.forSource(source);
                    if (connection == null) throw new java.io.IOException("Plex connection changed.");
                    PlexApi api = new PlexApi(PlexItemActivity.this, request);
                    String machine = api.server(connection, "/identity")
                            .getJSONObject("MediaContainer").getString("machineIdentifier");
                    if (connection.machine.isEmpty() || !connection.machine.equals(machine))
                        throw new java.io.IOException("Plex server identity changed.");
                    PlexCards.prepareShow(PlexItemActivity.this, api, connection, currentItem, request);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (!active()) return;
                            reading = false;
                            hideShow.setEnabled(true);
                            try {
                                HiddenCards.hideShow(PlexItemActivity.this, source, currentItem);
                                returnHome();
                            } catch (IllegalArgumentException | IllegalStateException failure) {
                                error(failure);
                            }
                        }
                    });
                } catch (Exception failure) {
                    showError("This show could not be hidden because its published episodes could not be verified. "
                            + "Refresh your Plex library cards or hide this item separately.");
                }
            }
        }, "hide-plex-show").start();
    }

    private void returnHome() {
        FeaturedCardMenu.reload(this);
        finish();
    }

    private void showStatus(String message) {
        status.setText(message);
        status.setVisibility(View.VISIBLE);
    }

    private void openPlex(String detailsLink) {
        try {
            PlexSession.commit(request, new PlexSession.Change() {
                @Override public void apply() {
                    if (detailsLink == null) {
                        Intent app = RemoteButtons.launchIntent(PlexItemActivity.this, PLEX);
                        if (app == null) throw new ActivityNotFoundException();
                        startActivity(app);
                        showStatus("Only the Plex app was requested. Choose the title and playback in Plex.");
                    } else {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(detailsLink)).setPackage(PLEX));
                        showStatus("Details requested. If Plex showed Home after profile selection, retry here or find the title manually.");
                    }
                }
            });
        } catch (ActivityNotFoundException unavailable) {
            showStatus(detailsLink == null ? "Install or update Plex on this TV."
                    : "Plex could not handle the title link. Try opening the app below or install Plex.");
        } catch (Exception unavailable) {
            showStatus("Could not open Plex. Your library connection is saved.");
        }
    }

    private boolean active() {
        return !isFinishing() && !isDestroyed() && PlexSession.current(request);
    }

    private void showError(String value) {
        runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (!active()) return;
                        reading = false;
                        hideShow.setEnabled(true);
                        if (currentItem == null) open.setText("Retry item check");
                        details.setText(value);
                    }
                });
    }

    @Override
    protected void onDestroy() {
        PlexSession.cancel(request);
        super.onDestroy();
    }
}
