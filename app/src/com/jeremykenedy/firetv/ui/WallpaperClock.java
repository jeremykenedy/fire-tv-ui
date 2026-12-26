package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextClock;

final class WallpaperClock extends LinearLayout {
    static final String KEY = "wallpaper_clock";
    static final String[] OPTIONS = {"Off", "Left", "Center", "Right",
            "Left with date", "Center with date", "Right with date"};

    static int choice(Activity activity) {
        int value = DeviceSettings.prefs(activity).getInt(KEY, 0);
        return SavedSetupSettings.validWallpaperClock(value) ? value : 0;
    }

    static WallpaperClock show(Activity home) {
        int choice = choice(home);
        if (choice == 0) return null;
        int position = (choice - 1) % 3;
        int gravity = position == 0 ? Gravity.LEFT : position == 1 ? Gravity.CENTER_HORIZONTAL : Gravity.RIGHT;
        WallpaperClock clock = new WallpaperClock(home, gravity, choice >= 4);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, gravity | Gravity.CENTER_VERTICAL);
        int margin = home.getResources().getDisplayMetrics().widthPixels / 14;
        params.setMargins(margin, 0, margin, 0);
        home.addContentView(clock, params);
        return clock;
    }

    private WallpaperClock(Activity home, int gravity, boolean date) {
        super(home);
        setOrientation(VERTICAL);
        setGravity(gravity);
        addLine(78, "sans-serif-light");
        if (date) {
            String pattern = DateFormat.getBestDateTimePattern(
                    getResources().getConfiguration().getLocales().get(0), "EEEEMMMMd");
            TextClock calendar = addLine(21, "sans-serif-medium");
            calendar.setFormat12Hour(pattern);
            calendar.setFormat24Hour(pattern);
        }
    }

    private TextClock addLine(int size, String font) {
        TextClock line = new TextClock(getContext());
        line.setTextColor(Color.WHITE);
        line.setTypeface(Typeface.create(font, Typeface.NORMAL));
        line.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        line.setIncludeFontPadding(false);
        line.setShadowLayer(12, 0, 2, 0xd9000000);
        line.setSingleLine(true);
        addView(line, new LayoutParams(-2, -2));
        return line;
    }
}
