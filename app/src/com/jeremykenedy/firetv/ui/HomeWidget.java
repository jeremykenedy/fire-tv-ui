package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

abstract class HomeWidget extends LinearLayout {
    final TextView status, title, detail;

    static void open(Context context, String type, String id) {
        Class<?> screen;
        switch (type) {
            case "LocalEvents": screen = LocalEventsActivity.class; break;
            case "FavoriteTitles": screen = FavoriteTitlesActivity.class; break;
            case "ServerStatus": screen = ServerStatusActivity.class; break;
            case "ReleaseDates": screen = ReleaseDatesActivity.class; break;
            case "Commute": screen = CommuteActivity.class; break;
            case "Deliveries": screen = DeliveriesActivity.class; break;
            case "NatureCam": screen = NatureCamActivity.class; break;
            case "LiveFavorites": screen = LiveFavoritesActivity.class; break;
            case "PlexRecent": screen = PlexRecentActivity.class; break;
            case "CustomFeed": screen = CustomFeedActivity.class; break;
            case "Ambient": screen = AmbientActivity.class; break;
            case "BreathingBreak": screen = BreathingActivity.class; break;
            case "DailyPuzzle": screen = DailyPuzzleActivity.class; break;
            case "Recipe": screen = RecipeActivity.class; break;
            case "Reminders": screen = RemindersActivity.class; break;
            case "Countdown": screen = CountdownActivity.class; break;
            case "WorldClock": screen = WorldClockActivity.class; break;
            case "Slideshow":
            case "PhotoFrame": screen = PhotoFrameActivity.class; break;
            case "TvAudio": screen = TvAudioActivity.class; break;
            case "Network": screen = NetworkSettingsActivity.class; break;
            case "Timer": screen = WidgetTimerActivity.class; break;
            case "QuickActions": screen = QuickActionsActivity.class; break;
            case "SunMoon": screen = SunMoonActivity.class; break;
            case "Horoscope": screen = HoroscopeActivity.class; break;
            case "Notes": screen = NotesActivity.class; break;
            case "Inspiration": screen = InspirationActivity.class; break;
            case "AirQuality":
            case "Hourly": screen = HourlyActivity.class; break;
            case "Agenda": screen = AgendaActivity.class; break;
            case "Trivia": screen = TriviaActivity.class; break;
            case "Radar": screen = RadarActivity.class; break;
            case "Scoreboard": screen = ScoreboardActivity.class; break;
            case "Astronomy": screen = AstronomyActivity.class; break;
            case "History": screen = HistoryActivity.class; break;
            case "DailyWord": screen = DailyWordActivity.class; break;
            case "MusicVisualizer": screen = MusicVisualizerActivity.class; break;
            case "SmartLights": screen = SmartLightsActivity.class; break;
            case "SharedTitles":
            case "Tonight":
            case "WhatToWatch": screen = WhatToWatchActivity.class; break;
            case "DailyComic": screen = DailyComicActivity.class; break;
            case "DailyArt": screen = DailyArtActivity.class; break;
            default: screen = NowPlayingActivity.class;
        }
        android.content.Intent intent = new android.content.Intent(context, screen).putExtra("widget", id);
        if (type.equals("AirQuality")) intent.putExtra("airQuality", true);
        if (type.equals("SharedTitles")) intent.putExtra(WhatToWatchActivity.BY_APP, true);
        if (type.equals("Tonight")) intent.putExtra("tonight", true);
        if (type.equals("Slideshow")) intent.putExtra("slideshow", true);
        context.startActivity(intent);
    }

    static View create(Context context, String type, String id) {
        if (WidgetPrivacy.personal(type)) return new WidgetPrivacy(context, type, id);
        return content(context, type, id);
    }

    static View content(Context context, String type, String id) {
        if (type.equals("Weather") || type.equals("ClockAndWeather") || type.equals("LcdWeatherClock")) {
            HomeWidget prompt = new HomeWidget(context) {};
            prompt.status.setText(type.equals("Weather") ? "Weather"
                    : type.equals("ClockAndWeather") ? "Clock and Weather" : "LCD Weather Clock");
            prompt.title.setText("Choose a city");
            prompt.detail.setText("Select to set up");
            return prompt;
        }
        if (type.equals("LocalEvents")) return new LocalEventsView(context, id, false);
        if (type.equals("FavoriteTitles")) return new FavoriteTitlesView(context, id, false);
        if (type.equals("ServerStatus")) return new ServerStatusView(context, id);
        if (type.equals("ReleaseDates")) return new ReleaseDatesView(context, id);
        if (type.equals("Commute")) return new CommuteView(context, id);
        if (type.equals("Deliveries")) return new DeliveriesView(context, false);
        if (type.equals("NatureCam")) return new NatureCamView(context, id);
        if (type.equals("LiveFavorites")) return new LiveFavoritesView(context, false);
        if (type.equals("PlexRecent")) return new PlexRecentView(context, false);
        if (type.equals("CustomFeed")) return new CustomFeedView(context, id, false);
        if (type.equals("Ambient")) {
            HomeWidget prompt = new HomeWidget(context) {};
            prompt.status.setText("Offline sounds");
            prompt.title.setText("Ambient audio");
            prompt.detail.setText("Select to open");
            return prompt;
        }
        if (type.equals("BreathingBreak")) {
            HomeWidget prompt = new HomeWidget(context) {};
            prompt.status.setText("One minute");
            prompt.title.setText("Breathing break");
            prompt.detail.setText("Select to open");
            return prompt;
        }
        if (type.equals("DailyPuzzle")) return new DailyPuzzleView(context);
        if (type.equals("Recipe")) return new RecipeView(context);
        if (type.equals("Reminders")) return new RemindersView(context, false);
        if (type.equals("Countdown")) return new CountdownView(context, id);
        if (type.equals("WorldClock")) return new WorldClockView(context, id);
        if (type.equals("PhotoFrame")) return new PhotoFrameView(context, id);
        if (type.equals("TvAudio")) return new TvAudioView(context);
        if (type.equals("Network")) return new NetworkView(context);
        if (type.equals("Timer")) return new WidgetTimerView(context, id);
        if (type.equals("QuickActions")) return new QuickActionsView(context, id);
        if (type.equals("SunMoon")) return new SunMoonView(context, id);
        if (type.equals("Horoscope")) return new HoroscopeView(context, id);
        if (type.equals("Notes")) return new NotesView(context);
        if (type.equals("Inspiration")) return new InspirationView(context);
        if (type.equals("Hourly") || type.equals("AirQuality")) {
            return new HourlyView(context, id, type.equals("AirQuality"));
        }
        if (type.equals("Agenda")) return new AgendaView(context, id, false);
        if (type.equals("Trivia")) return new TriviaView(context);
        if (type.equals("Radar")) return new RadarView(context, id);
        if (type.equals("Scoreboard")) return new ScoreboardView(context, id);
        if (type.equals("Astronomy")) return new AstronomyView(context);
        if (type.equals("History")) return new HistoryView(context);
        if (type.equals("DailyWord")) return new DailyWordView(context);
        if (type.equals("WhatToWatch")) {
            HomeWidget picks = new HomeWidget(context) {};
            picks.status.setText("What to Watch");
            picks.title.setText("Find a match");
            picks.detail.setText("Watch Next");
            return picks;
        }
        if (type.equals("DailyComic")) return new DailyComicView(context);
        if (type.equals("DailyArt")) return new DailyArtView(context);
        if (type.equals("MusicVisualizer")) {
            HomeWidget music = new HomeWidget(context) {};
            music.status.setText("Local music");
            music.title.setText("Visualizer");
            music.detail.setText("Choose a file");
            return music;
        }
        if (type.equals("SmartLights")) {
            HomeWidget lights = new HomeWidget(context) {};
            lights.status.setText("Smart home");
            lights.title.setText("Lights");
            lights.detail.setText("Home Assistant");
            return lights;
        }
        if (type.equals("SharedTitles")) return new SharedTitlesView(context);
        if (type.equals("Tonight")) return new TonightView(context);
        if (type.equals("Slideshow")) return new SlideshowView(context, id);
        return new NowPlayingView(context);
    }

    HomeWidget(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_VERTICAL);
        int padding = Math.round(10 * getResources().getDisplayMetrics().density);
        setPadding(padding, padding / 2, padding, padding / 2);
        setMinimumWidth(padding * 10);
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(0xff142434);
        panel.setCornerRadius(padding * 2);
        setBackground(panel);
        status = line(14, 0xff89e8da);
        title = line(19, Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        detail = line(15, 0xffdce6ed);
    }

    private TextView line(int size, int color) {
        TextView label = new TextView(getContext());
        label.setTextSize(size);
        label.setTextColor(color);
        label.setSingleLine();
        label.setEllipsize(TextUtils.TruncateAt.END);
        addView(label, new LayoutParams(-1, -2));
        return label;
    }
}
