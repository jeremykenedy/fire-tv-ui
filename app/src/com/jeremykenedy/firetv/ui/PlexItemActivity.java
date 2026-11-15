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

import java.util.List;

public final class PlexItemActivity extends CardActivity {
    private TextView details;
    private TextView open;
    private TextView hide;
    private String hiddenKey;
    private String source;
    private String id;
    private long request;
    private boolean reading;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.rgb(35, 35, 35)));
        title("Your Plex library item");
        LinearLayout body = scrollBody();
        details = text("Reading this item from your Plex server...", 18, INK);
        body.addView(details);
        open =
                button(
                        "Open item in Plex",
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                readItem(true);
                            }
                        });
        addButton(body, open);
        open.setVisibility(View.GONE);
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
        addButton(body, button("Hide all cards from " + FeedOrder.appName(this, getPackageName()),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        try {
                            FeaturedCardMenu.hideSource(PlexItemActivity.this, getPackageName());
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
        request = PlexSession.begin();
        readItem(false);
    }

    private void readItem(boolean launch) {
        if (reading || !PlexSession.current(request)) return;
        reading = true;
        open.setVisibility(View.GONE);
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
                                    List<PlexLibrary.Item> items =
                                            PlexLibrary.items(
                                                    api.server(
                                                            connection, "/library/metadata/" + id));
                                    if (items.isEmpty() || !id.equals(items.get(0).id)) {
                                        showError(
                                                "This item is no longer available on your server."
                                                        + " Refresh your Plex library cards.");
                                        return;
                                    }
                                    PlexLibrary.Item item = items.get(0);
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
                                                    hide.setText(PlexItemLinks.hideLabel(item));
                                                    open.setVisibility(
                                                            detailsLink == null
                                                                    ? View.GONE
                                                                    : View.VISIBLE);
                                                    if (detailsLink == null) {
                                                        details.append(
                                                                "\n\n"
                                                                    + "This item cannot be opened"
                                                                    + " in Plex. Refresh your"
                                                                    + " library cards.");
                                                    } else if (launch) {
                                                        openItem(detailsLink);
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

    private void returnHome() {
        FeaturedCardMenu.reload(this);
        finish();
    }

    private void openItem(String link) {
        try {
            PlexSession.commit(
                    request,
                    new PlexSession.Change() {
                        @Override
                        public void apply() {
                            startActivity(
                                    new Intent(Intent.ACTION_VIEW, Uri.parse(link))
                                            .setPackage("com.plexapp.android"));
                        }
                    });
        } catch (ActivityNotFoundException unavailable) {
            details.append("\n\nInstall or update Plex on this TV to open this item.");
        } catch (Exception unavailable) {
            details.append("\n\nPlex could not open this item. Your library connection is saved.");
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
