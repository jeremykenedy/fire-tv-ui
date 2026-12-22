package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class NowPlayingView extends LinearLayout implements NowPlaying.Listener {
    private final NowPlaying playback;
    private final TextView status, title, detail;

    public NowPlayingView(Context context) {
        super(context);
        playback = new NowPlaying(context, this);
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

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) playback.start();
        else playback.stop();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (hasWindowFocus()) playback.start();
    }

    @Override protected void onDetachedFromWindow() {
        playback.stop();
        super.onDetachedFromWindow();
    }

    @Override public void showPlayback(boolean access, MediaController controller, PlaybackState state,
            String name, String subtitle) {
        status.setText(state == null ? (access ? "Now Playing" : "Media access")
                : state.getState() == PlaybackState.STATE_PLAYING ? "Playing" : "Paused");
        status.setCompoundDrawablesWithIntrinsicBounds(state == null ? 0
                : state.getState() == PlaybackState.STATE_PLAYING ? android.R.drawable.ic_media_play
                : android.R.drawable.ic_media_pause, 0, 0, 0);
        title.setText(name);
        detail.setText(subtitle);
    }
}
