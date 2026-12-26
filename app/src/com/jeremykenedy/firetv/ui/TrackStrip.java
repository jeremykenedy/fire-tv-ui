package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

final class TrackStrip extends LinearLayout implements NowPlaying.Listener {
    private static final String[] OPTIONS = {"Off", "Track changes", "Track changes and skip buttons"};
    private static final String MODE = "track_strip";
    private final Activity home;
    private final WallpaperIdle controls;
    private final NowPlaying playback;
    private final ImageView artwork;
    private final TextView title;
    private final TextView artist;
    private final boolean skip;
    private final boolean motion;
    private final Runnable dismiss = new Runnable() {
        @Override public void run() { setVisibility(GONE); }
    };
    private MediaController player;
    private int held;
    private boolean ready;
    private String previous;

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("widget_privacy", Context.MODE_PRIVATE);
    }

    private static int mode(Context context) {
        int value = preferences(context).getInt(MODE, 0);
        return value > 0 && value < OPTIONS.length ? value : 0;
    }

    static String label(Context context) {
        return "Now Playing strip: " + OPTIONS[mode(context)];
    }

    static void choose(final Activity activity, final TextView button) {
        new AlertDialog.Builder(activity).setTitle("Now Playing strip")
                .setSingleChoiceItems(OPTIONS, mode(activity), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        preferences(activity).edit().putInt(MODE, which).apply();
                        button.setText(label(activity));
                        dialog.dismiss();
                        if (which != 0) activity.startActivity(new Intent(activity, NowPlayingActivity.class));
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    static TrackStrip attach(Activity home, WallpaperIdle controls) {
        int mode = mode(home);
        if (mode == 0 || !WidgetPrivacy.showTracks(home)) return null;
        TrackStrip strip = new TrackStrip(home, controls, mode == 2);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                Math.min(strip.dp(376), home.getResources().getDisplayMetrics().widthPixels / 2),
                strip.dp(64), Gravity.TOP | Gravity.START);
        params.setMargins(strip.dp(32), strip.dp(14), strip.dp(32), 0);
        home.addContentView(strip, params);
        return strip;
    }

    private TrackStrip(Activity home, WallpaperIdle controls, boolean skip) {
        super(home);
        this.home = home;
        this.controls = controls;
        this.skip = skip;
        motion = !DeviceSettings.prefs(home).getBoolean(MenuMotionOptions.REDUCED, false);
        playback = new NowPlaying(home, this);
        setVisibility(GONE);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(dp(8), 0, dp(14), 0);
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(Color.argb(242, 14, 23, 34));
        panel.setCornerRadius(dp(12));
        panel.setStroke(1, Color.argb(84, 169, 216, 232));
        setBackground(panel);
        setElevation(dp(5));
        artwork = new ImageView(home);
        artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable cover = new GradientDrawable();
        cover.setColor(Color.rgb(38, 62, 74));
        cover.setCornerRadius(dp(7));
        artwork.setBackground(cover);
        artwork.setClipToOutline(true);
        addView(artwork, new LayoutParams(dp(48), dp(48)));
        LinearLayout lines = new LinearLayout(home);
        lines.setOrientation(VERTICAL);
        lines.setPadding(dp(11), 0, 0, 0);
        title = line(16, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        artist = line(13, Color.rgb(154, 221, 216));
        lines.addView(title, new LayoutParams(-1, -2));
        lines.addView(artist, new LayoutParams(-1, -2));
        addView(lines, new LayoutParams(0, -2, 1));
    }

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }

    private TextView line(int size, int color) {
        TextView text = new TextView(getContext());
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    void focus(boolean focused) {
        ready = focused;
        if (focused) {
            playback.start();
        } else {
            playback.stop();
            held = 0;
            clear();
        }
    }

    void detach() {
        if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
    }

    void hide() {
        removeCallbacks(dismiss);
        animate().cancel();
        setVisibility(GONE);
        title.setSelected(false);
    }

    private void clear() {
        hide();
        player = null;
        previous = null;
        artwork.setImageDrawable(null);
        title.setText("");
        artist.setText("");
    }

    @Override public void showPlayback(boolean access, MediaController controller, PlaybackState state,
            String name, String subtitle) {
        if (!ready || !access || controller == null || state == null
                || state.getState() != PlaybackState.STATE_PLAYING || !WidgetPrivacy.showTracks(home)) {
            clear();
            return;
        }
        boolean changed = player == null || !controller.getSessionToken().equals(player.getSessionToken());
        player = controller;
        String key = name + "\n" + subtitle;
        if (!changed && key.equals(previous)) return;
        previous = key;
        if (!controls.clearHome(home) || controls.sleeping()) return;
        Bitmap art = null;
        MediaMetadata data = player.getMetadata();
        if (data != null) art = data.getDescription().getIconBitmap();
        if (art == null || art.isRecycled()) artwork.setImageResource(android.R.drawable.ic_media_play);
        else artwork.setImageBitmap(art);
        title.setSelected(false);
        title.setText(name);
        if (motion) {
            title.setEllipsize(TextUtils.TruncateAt.MARQUEE);
            title.setMarqueeRepeatLimit(1);
            title.setSelected(true);
        }
        artist.setText(subtitle.isEmpty() ? "Now playing" : subtitle);
        setVisibility(VISIBLE);
        if (motion) {
            setAlpha(0f);
            animate().alpha(1f).setDuration(190).start();
        }
        removeCallbacks(dismiss);
        postDelayed(dismiss, name.length() > 33 ? 10000 : 6000);
    }

    boolean key(KeyEvent event) {
        int code = event.getKeyCode();
        if (!skip || (code != KeyEvent.KEYCODE_MEDIA_FAST_FORWARD && code != KeyEvent.KEYCODE_MEDIA_REWIND)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) hide();
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) {
            boolean consumed = held == code;
            held = 0;
            return consumed;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
        if (event.getRepeatCount() > 0) return held == code;
        held = 0;
        if (!ready || player == null || !controls.clearHome(home)) return false;
        if (!playback.access() || !WidgetPrivacy.showTracks(home)) {
            clear();
            return false;
        }
        boolean next = code == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD;
        long action = next ? PlaybackState.ACTION_SKIP_TO_NEXT : PlaybackState.ACTION_SKIP_TO_PREVIOUS;
        PlaybackState state = player.getPlaybackState();
        if (state == null || state.getState() != PlaybackState.STATE_PLAYING
                || (state.getActions() & action) == 0) return false;
        if (next) player.getTransportControls().skipToNext();
        else player.getTransportControls().skipToPrevious();
        held = code;
        return true;
    }
}
