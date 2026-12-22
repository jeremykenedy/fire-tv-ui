package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.media.session.MediaController;
import android.media.session.PlaybackState;

public final class NowPlayingView extends HomeWidget implements NowPlaying.Listener {
    private final NowPlaying playback;

    public NowPlayingView(Context context) {
        super(context);
        playback = new NowPlaying(context, this);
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
