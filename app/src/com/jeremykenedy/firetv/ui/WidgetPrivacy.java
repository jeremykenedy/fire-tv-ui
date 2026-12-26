package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.Arrays;
import java.util.List;

final class WidgetPrivacy extends FrameLayout implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String[] MODES = {"Standard", "Counts only", "Hide details"};
    private static final int STANDARD = 0, COUNTS = 1, HIDDEN = 2;
    private static final List<String> TYPES = Arrays.asList(
            "Agenda", "Commute", "Countdown", "CustomFeed", "FavoriteTitles", "ServerStatus",
            "Reminders", "Slideshow", "LiveFavorites", "LocalEvents", "ReleaseDates", "Network",
            "Notes", "NowPlaying", "Deliveries", "PhotoFrame", "PlexRecent", "Tonight", "SharedTitles",
            "AirQuality", "Hourly", "SunMoon", "Radar", "WorldClock");
    private final String type, id;
    private final SharedPreferences prefs;
    private int displayed = -1;

    private static SharedPreferences settings(Context context) {
        return context.getSharedPreferences("widget_privacy", Context.MODE_PRIVATE);
    }

    private static int mode(Context context, String key) {
        int choice = settings(context).getInt(key, STANDARD);
        return choice >= 0 && choice < MODES.length ? choice : HIDDEN;
    }

    static String label(Context context) {
        int custom = 0;
        for (String type : TYPES) if (mode(context, type) != STANDARD) custom++;
        return "Widget privacy: " + MODES[mode(context, "mode")] + (custom == 0 ? "" : " (" + custom + " custom)");
    }

    static void choose(final Activity activity, final TextView button) {
        new AlertDialog.Builder(activity).setTitle("Personal widgets on Home")
                .setPositiveButton("Individual widgets", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        widgets(activity, button, 0);
                    }
                })
                .setSingleChoiceItems(MODES, mode(activity, "mode"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        settings(activity).edit().putInt("mode", which).apply();
                        button.setText(label(activity));
                        dialog.dismiss();
                        button.requestFocus();
                    }
                }).show();
    }

    private static void widgets(final Activity activity, final TextView button, int selected) {
        String[] rows = new String[TYPES.size()];
        for (int i = 0; i < rows.length; i++) {
            String type = TYPES.get(i);
            int choice = mode(activity, type);
            rows[i] = HomeContentOrder.widgetName(type) + ": " + (choice == STANDARD ? "Use global" : MODES[choice]);
        }
        AlertDialog list = new AlertDialog.Builder(activity)
                .setTitle("Global: " + MODES[mode(activity, "mode")] + ". The stricter setting applies.")
                .setItems(rows, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        chooseType(activity, button, which);
                    }
                }).show();
        list.getListView().setSelection(selected);
    }

    private static void chooseType(final Activity activity, final TextView button, final int index) {
        final String type = TYPES.get(index);
        final boolean countable;
        switch (type) {
            case "PhotoFrame": case "Slideshow": case "Countdown": case "Network":
            case "NowPlaying": case "ServerStatus": case "ReleaseDates": case "Commute":
            case "AirQuality": case "Hourly": case "SunMoon": case "Radar": case "WorldClock":
                countable = false;
                break;
            default:
                countable = true;
        }
        String[] choices = countable ? new String[]{"Use global", MODES[COUNTS], MODES[HIDDEN]}
                : new String[]{"Use global", MODES[HIDDEN]};
        int current = mode(activity, type);
        new AlertDialog.Builder(activity).setTitle(HomeContentOrder.widgetName(type))
                .setSingleChoiceItems(choices, countable || current == STANDARD ? current : 1,
                        new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        SharedPreferences.Editor editor = settings(activity).edit();
                        if (which == STANDARD) editor.remove(type);
                        else editor.putInt(type, countable ? which : HIDDEN);
                        editor.apply();
                        button.setText(label(activity));
                        dialog.dismiss();
                    }
                })
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override public void onDismiss(DialogInterface dialog) {
                        if (!activity.isFinishing() && !activity.isDestroyed()) widgets(activity, button, index);
                    }
                }).show();
    }

    static boolean wallpaperWeather(Context context) {
        return settings(context).getBoolean("wallpaper_weather", false);
    }

    static void toggleWallpaperWeather(Context context) {
        settings(context).edit().putBoolean("wallpaper_weather", !wallpaperWeather(context)).apply();
    }

    static boolean showTracks(Context context) {
        return mode(context, "mode") == STANDARD && mode(context, "NowPlaying") == STANDARD;
    }

    static boolean personal(String type) {
        return TYPES.contains(type);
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
        int mode = Math.max(mode(getContext(), "mode"), mode(getContext(), type));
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
                case "SharedTitles": return new SharedTitlesView(context);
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
