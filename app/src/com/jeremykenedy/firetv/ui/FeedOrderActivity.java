package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

public final class FeedOrderActivity extends CardActivity {
    private LinearLayout body;
    private boolean changed;
    private String focusKey;
    private int focusDirection;
    private boolean resetFocus;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Arrange widgets and cards");
        body = scrollBody();
        load();
    }

    private void load() {
        body.removeAllViews();
        body.addView(text("Reading published card feeds...", 18, MUTED));
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    final List<FeedOrder.Feed> published = FeedOrder.read(FeedOrderActivity.this);
                    final List<FeedOrder.Feed> feeds = HomeContentOrder.enabled(FeedOrderActivity.this)
                            ? HomeContentOrder.read(FeedOrderActivity.this, published) : published;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (!isFinishing() && !isDestroyed()) render(feeds, published);
                        }
                    });
                } catch (final Exception unavailable) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (!isFinishing() && !isDestroyed()) {
                                body.removeAllViews();
                                body.addView(text("Card feeds could not be read. Refresh sources and try again.", 18, MUTED));
                            }
                        }
                    });
                }
            }
        }, "read-top-level-feeds").start();
    }

    private void render(final List<FeedOrder.Feed> feeds, final List<FeedOrder.Feed> published) {
        body.removeAllViews();
        final boolean mixed = HomeContentOrder.enabled(this);
        body.addView(text(mixed ? "Move widget columns and channel cards into one shared order. A column keeps one large widget or two small widgets. Use the existing widget controls to change individual widgets. Unavailable feeds keep their saved positions."
                : "Move channel cards left or right on Home. Missing feeds keep their places when you move other cards. Reset top-level order clears all saved feed positions.", 18, MUTED));
        TextView mode = button("Show widgets and cards together: " + (mixed ? "On" : "Off"), new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) {
                try {
                    HomeContentOrder.enabled(FeedOrderActivity.this, !mixed);
                    changed = true; focusKey = null; resetFocus = false; load();
                }
                catch (RuntimeException unavailable) { error(unavailable); }
            }
        });
        addButton(body, mode);
        if (mixed) {
            addButton(body, button(reserveLabel(), new android.view.View.OnClickListener() {
                @Override public void onClick(android.view.View view) {
                    try {
                        HomeContentOrder.reserve(FeedOrderActivity.this, !HomeContentOrder.reserve(FeedOrderActivity.this));
                        ((TextView) view).setText(reserveLabel());
                        changed = true;
                    } catch (RuntimeException unavailable) { error(unavailable); }
                }
            }));
            addButton(body, button("Dashboard rotation", new android.view.View.OnClickListener() {
                @Override public void onClick(android.view.View view) {
                    java.util.ArrayList<String> order = new java.util.ArrayList<>();
                    for (FeedOrder.Feed feed : feeds) order.add(feed.key);
                    Bundle labels = new Bundle();
                    for (FeedOrder.Feed feed : published)
                        labels.putString(feed.key, feed.label.substring(0, Math.min(120, feed.label.length())));
                    startActivity(new android.content.Intent(FeedOrderActivity.this, DashboardActivity.class)
                            .putStringArrayListExtra("order", order).putExtra("feed_labels", labels));
                }
            }));
        }
        addButton(body, button(spacingLabel(), new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) {
                chooseSpacing((TextView) view);
            }
        }));
        if (focusKey == null && !resetFocus) mode.requestFocus();
        if (feeds.isEmpty()) body.addView(text("No card feeds have been published yet.", 18, MUTED));
        for (int i = 0; i < feeds.size(); i++) {
            final FeedOrder.Feed feed = feeds.get(i);
            body.addView(text((i + 1) + ". " + feed.label, 20, INK));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView focusedAction = null;
            for (final int direction : new int[]{-1, 1}) {
                TextView action = button(direction < 0 ? "Move left" : "Move right",
                        new android.view.View.OnClickListener() {
                            @Override public void onClick(android.view.View view) {
                                try {
                                    if (mixed) HomeContentOrder.move(FeedOrderActivity.this, feeds, feed.key, direction);
                                    else FeedOrder.move(FeedOrderActivity.this, feeds, feed, direction);
                                    changed = true;
                                    focusKey = feed.key;
                                    focusDirection = direction;
                                    resetFocus = false;
                                    load();
                                } catch (RuntimeException unavailable) { error(unavailable); }
                            }
                        });
                action.setEnabled(feed.available && canMove(feeds, i, direction));
                row.addView(action, new LinearLayout.LayoutParams(0, -2, 1));
                if (feed.key.equals(focusKey) && action.isEnabled()
                        && (direction == focusDirection || !canMove(feeds, i, focusDirection)))
                    focusedAction = action;
            }
            body.addView(row);
            if (focusedAction != null) focusedAction.requestFocus();
        }
        TextView reset = button(mixed ? "Reset shared order" : "Reset top-level order", new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) {
                try {
                    if (mixed) HomeContentOrder.reset(FeedOrderActivity.this);
                    else FeedOrder.reset(FeedOrderActivity.this);
                    changed = true; focusKey = null; resetFocus = true; load();
                }
                catch (RuntimeException unavailable) { error(unavailable); }
            }
        });
        addButton(body, reset);
        if (resetFocus) reset.requestFocus();
    }

    private static final String[] SPACING = {"Compact (8 dp)", "Default (16 dp)", "Wide (24 dp)"};

    private int spacingIndex() {
        Object gap = DeviceSettings.prefs(this).getAll().get(FeaturedCardSize.WIDGET_GAP);
        return FeaturedCardSize.spacing(gap) / 8 - 1;
    }

    private String spacingLabel() {
        return "Widget spacing: " + SPACING[spacingIndex()];
    }

    private void chooseSpacing(final TextView button) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Widget spacing")
                .setSingleChoiceItems(SPACING, spacingIndex(), new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface dialog, int which) {
                        dialog.dismiss();
                        try {
                            FeaturedCardSize.saveSpacing(FeedOrderActivity.this, (which + 1) * 8);
                            changed = true;
                            button.setText(spacingLabel());
                            button.requestFocus();
                        } catch (RuntimeException unavailable) { error(unavailable); }
                    }
                }).show();
    }

    private String reserveLabel() {
        return "Reserve space for hidden or unavailable feeds: " + (HomeContentOrder.reserve(this) ? "On" : "Off");
    }

    private boolean canMove(List<FeedOrder.Feed> feeds, int position, int direction) {
        for (int i = position + direction; i >= 0 && i < feeds.size(); i += direction)
            if (feeds.get(i).available) return true;
        return false;
    }

    @Override public void onBackPressed() {
        if (changed) FeaturedCardMenu.reload(this);
        finish();
    }
}
