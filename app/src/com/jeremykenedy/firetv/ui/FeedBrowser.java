package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

final class FeedBrowser {
    private final String feed;
    private final List<String> ids = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private int selected;

    private FeedBrowser(String feed) {
        this.feed = feed;
    }

    static FeedBrowser forCard(HiddenCards.Card current) {
        String feed = FeaturedGroups.feedKey(current.source, current.channel);
        if (feed == null) return null;
        FeedBrowser browser = new FeedBrowser(feed);
        for (String id : FeaturedGroups.titles(feed)) {
            HiddenCards.Card card = HiddenCards.card(id);
            if (card == null || !current.source.equals(card.source) || card.channel != current.channel) continue;
            browser.ids.add(id);
            browser.labels.add(card.title == null || card.title.trim().isEmpty()
                    ? "Title " + browser.ids.size() : card.title);
        }
        browser.selected = browser.ids.indexOf(current.key);
        return browser.selected < 0 || browser.ids.size() < 2 ? null : browser;
    }

    void show(final AlertDialog menu) {
        final Activity home = HomePresentation.current();
        if (home == null || home.isFinishing() || home.isDestroyed()) {
            FeaturedCardClock.resume();
            return;
        }
        AlertDialog list = new AlertDialog.Builder(home)
                .setTitle("Choose a title to show on Home")
                .setSingleChoiceItems(labels.toArray(new String[0]), selected,
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                if (FeaturedGroups.select(feed, ids.get(which))) {
                                    FeaturedCardClock.changed();
                                } else {
                                    Toast.makeText(home, "This title is no longer in the feed.",
                                            Toast.LENGTH_SHORT).show();
                                }
                                FeaturedCardClock.resume();
                            }
                        })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override public void onCancel(DialogInterface dialog) {
                        if (home.isFinishing() || home.isDestroyed()) FeaturedCardClock.resume();
                        else menu.show();
                    }
                }).show();
        list.getListView().setSelection(selected);
        RemotePaging.enable(list);
    }
}
