package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

final class WidgetPrivacy extends FrameLayout implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String[] MODES = {"Standard", "Counts only", "Hide details"};
    private static final int STANDARD = 0, COUNTS = 1, HIDDEN = 2;
    private final String type, id;
    private final SharedPreferences prefs;
    private int displayed = -1;

    private static SharedPreferences settings(Context context) {
        return context.getSharedPreferences("widget_privacy", Context.MODE_PRIVATE);
    }

    private static int mode(Context context) {
        int choice = settings(context).getInt("mode", STANDARD);
        return choice >= 0 && choice < MODES.length ? choice : HIDDEN;
    }

    static String label(Context context) {
        return "Widget privacy: " + MODES[mode(context)];
    }

    static void choose(final Activity activity, final TextView button) {
        new AlertDialog.Builder(activity).setTitle("Personal widgets on Home")
                .setSingleChoiceItems(MODES, mode(activity), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        settings(activity).edit().putInt("mode", which).apply();
                        button.setText(label(activity));
                        dialog.dismiss();
                        button.requestFocus();
                    }
                }).show();
    }

    static boolean personal(String type) {
        switch (type) {
            case "Agenda":
            case "Reminders":
            case "Notes":
            case "PlexRecent":
            case "LiveFavorites":
            case "Deliveries":
            case "Tonight":
            case "CustomFeed":
            case "Commute":
            case "ReleaseDates":
            case "ServerStatus":
            case "FavoriteTitles":
            case "LocalEvents":
            case "Countdown":
            case "PhotoFrame":
            case "Slideshow":
            case "NowPlaying":
            case "Network":
                return true;
            default:
                return false;
        }
    }

    WidgetPrivacy(Context context, String type, String id) {
        super(context);
        this.type = type;
        this.id = id;
        prefs = settings(context);
        refresh();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        prefs.registerOnSharedPreferenceChangeListener(this);
        refresh();
    }

    @Override protected void onDetachedFromWindow() {
        prefs.unregisterOnSharedPreferenceChangeListener(this);
        super.onDetachedFromWindow();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        refresh();
    }

    private void refresh() {
        int mode = mode(getContext());
        if (displayed == mode) return;
        displayed = mode;
        removeAllViews();
        addView(content(mode), new LayoutParams(-1, -1));
    }

    private View content(int mode) {
        Context context = getContext();
        if (mode == STANDARD) return HomeWidget.content(context, type, id);
        if (mode == COUNTS) {
            switch (type) {
                case "Agenda": return new AgendaView(context, id, true);
                case "Reminders": return new RemindersView(context, true);
                case "Notes": return new NotesView(context);
                case "PlexRecent": return new PlexRecentView(context, true);
                case "LiveFavorites": return new LiveFavoritesView(context, true);
                case "Deliveries": return new DeliveriesView(context, true);
                case "FavoriteTitles": return new FavoriteTitlesView(context, id, true);
                case "LocalEvents": return new LocalEventsView(context, id, true);
                case "Tonight": return new TonightView(context);
                case "CustomFeed": return new CustomFeedView(context, id, true);
            }
        }
        HomeWidget cover = new HomeWidget(context) {};
        cover.status.setText(HomeContentOrder.widgetName(type));
        cover.title.setText("Details hidden");
        cover.detail.setText("Select to open");
        return cover;
    }
}
