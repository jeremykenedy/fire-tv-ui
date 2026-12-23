package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;
import android.net.Uri;
import android.view.KeyEvent;

public final class FeaturedCardMenu {
    private FeaturedCardMenu() {}

    public static String label(String source) {
        return source == null ? "" : source;
    }

    public static boolean handle(
            Context context, KeyEvent event, String source, Uri artwork, long channel,
            String key, String title, Runnable open) {
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_MENU && code != KeyEvent.KEYCODE_DPAD_CENTER
                && code != KeyEvent.KEYCODE_ENTER && code != KeyEvent.KEYCODE_NUMPAD_ENTER) return false;
        if (event.getAction() != KeyEvent.ACTION_UP || event.isCanceled()) return true;
        show(context, source, artwork, channel, key, title, open);
        return true;
    }

    public static void show(Context context, String source, Uri artwork, long channel,
            String key, String title, Runnable open) {
        final HiddenCards.Card card = HiddenCards.selected(key, source, title, channel);
        final String original = RecommendationSources.channel(context, source, channel);
        String name = RecommendationRules.label(original);
        final String sourceOption = validSource(original) ? "Hide all cards from "
                + (name == null ? FeedOrder.appName(context, original) : name) : null;
        final long feed = channel;
        List<String> choices = new ArrayList<>();
        if (open != null) choices.add("Open");
        final CardArtworkPreview preview = CardArtworkPreview.find(artwork);
        if (preview != null) choices.add("Full-screen artwork");
        if (card != null) choices.add("Hide this title");
        if (feed >= 0 && validSource(source)) choices.add("Hide this feed");
        if (sourceOption != null) choices.add(sourceOption);
        final FeedBrowser browser = card == null ? null : FeedBrowser.forCard(card);
        if (card != null) {
            choices.add("Next title in this feed");
            choices.add("Previous title in this feed");
            if (browser != null) choices.add("Browse titles in this feed");
            if (feed >= 0) choices.add("Manage this feed and card order");
        }
        choices.add("Choose feeds and card settings");
        choices.add("Arrange widgets and cards");
        choices.add("Cancel");
        final String[] options = choices.toArray(new String[0]);
        class MenuClose implements android.content.DialogInterface.OnDismissListener {
            boolean previewing;
            boolean browsing;

            @Override public void onDismiss(android.content.DialogInterface dialog) {
                if (browsing) {
                    browsing = false;
                    browser.show((AlertDialog) dialog);
                } else if (previewing) {
                    previewing = false;
                    preview.show((AlertDialog) dialog, title, open);
                } else FeaturedCardClock.resume();
            }
        }
        final MenuClose close = new MenuClose();
        FeaturedCardClock.pause();
        new AlertDialog.Builder(context)
                .setOnDismissListener(close)
                .setTitle(title == null || title.isEmpty() ? "Card options" : title)
                .setItems(
                        options,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                String action = options[which];
                                if (action.equals("Browse titles in this feed")) {
                                    close.browsing = true;
                                    return;
                                }
                                if (action.equals("Full-screen artwork")) {
                                    close.previewing = true;
                                    return;
                                }
                                if (action.equals("Open")) {
                                    open.run();
                                    return;
                                }
                                if (action.equals("Hide this feed") || action.equals(sourceOption)) {
                                    try {
                                        if (action.equals("Hide this feed")) hideFeed(context, source, feed);
                                        else hideSource(context, original);
                                        reloadAfterHide(context);
                                    } catch (IllegalStateException error) {
                                        new AlertDialog.Builder(context).setTitle("Cards could not be hidden")
                                                .setMessage(error.getMessage()).setPositiveButton("OK", null).show();
                                    }
                                    return;
                                }
                                if (action.equals("Next title in this feed") || action.equals("Previous title in this feed")) {
                                    FeaturedGroups.move(FeedOrder.key(context, card.source, feed),
                                            action.startsWith("Next") ? 1 : -1);
                                    FeaturedCardClock.changed();
                                    return;
                                }
                                if (action.equals("Manage this feed and card order")) {
                                    ChannelCardsActivity.open(context, "Current feed", card.source,
                                            java.util.Collections.singletonList(feed));
                                    return;
                                }
                                if (action.equals("Choose feeds and card settings")) {
                                    context.startActivity(new Intent(context, FeaturedCardsActivity.class));
                                    return;
                                }
                                if (action.equals("Arrange widgets and cards")) {
                                    context.startActivity(new Intent(context, FeedOrderActivity.class));
                                    return;
                                }
                                if (!action.equals("Hide this title") || card == null) return;
                                try {
                                    HiddenCards.hide(context, card.key);
                                    reloadAfterHide(context);
                                } catch (IllegalStateException error) {
                                    new AlertDialog.Builder(context)
                                            .setTitle("Card could not be hidden")
                                            .setMessage(error.getMessage())
                                            .setPositiveButton("OK", null)
                                            .show();
                                }
                            }
                        })
                .show();
    }

    private static boolean validSource(String source) {
        return source != null && source.matches("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+");
    }

    static void hideSource(Context context, String source) {
        if (!validSource(source)) throw new IllegalStateException("This app's cards are unavailable.");
        hide(context, "app_visibility", source, -1, null);
    }

    private static void hideFeed(Context context, String source, long channel) {
        String name = FeedOrder.channelName(context, source, channel);
        if (name == null) throw new IllegalStateException("This feed is no longer available.");
        hide(context, "channel_visibility", source, channel, name);
    }

    private static void hide(Context context, String setting, String source, long channel, String name) {
        SharedPreferences preferences = DeviceSettings.prefs(context);
        Object previous = preferences.getAll().get(setting);
        if (previous != null && !(previous instanceof String))
            throw new IllegalStateException("The app card settings could not be read. Existing settings were kept.");
        final String updated;
        try {
            JSONObject all = new JSONObject(previous == null ? "{}" : (String) previous);
            String key = channel < 0 ? source : Long.toString(channel);
            JSONObject entry = all.optJSONObject(key);
            if (all.has(key) && entry == null) throw new IllegalStateException();
            if (entry == null) entry = new JSONObject();
            if (channel < 0) entry.put("hideWatchNext", true);
            else entry.put("channelId", channel).put("displayName", name)
                    .put("packageName", source).put("isHidden", true);
            all.put(key, entry);
            updated = all.toString();
        } catch (Exception invalid) {
            throw new IllegalStateException("The app card settings could not be read. Existing settings were kept.", invalid);
        }
        if (preferences.edit().putString(setting, updated).commit()
                && updated.equals(preferences.getAll().get(setting))) return;
        SharedPreferences.Editor rollback = preferences.edit();
        if (previous == null) rollback.remove(setting);
        else rollback.putString(setting, (String) previous);
        if (!rollback.commit() || !java.util.Objects.equals(previous, preferences.getAll().get(setting)))
            throw new IllegalStateException("The app card settings could not be recovered. Please try again.");
        throw new IllegalStateException("The app card setting could not be saved. Existing settings were kept.");
    }

    private static void reloadAfterHide(Context context) {
        Runnable restore = SettingsFocusReturn.leavingCard();
        reload(context);
        // The refreshed Home needs new focus requesters before it can select the previous tile.
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(restore, 350);
    }

    static void reload(Context context) {
        Intent home =
                context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (home != null) {
            home.addCategory(Intent.CATEGORY_HOME);
            home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            context.startActivity(home);
        }
    }
}
