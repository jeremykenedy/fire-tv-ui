package com.jeremykenedy.firetv.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class NowPlayingActivity extends CardActivity implements NowPlaying.Listener {
    private NowPlaying playback;
    private MediaController player;
    private long toggleAction;
    private TextView name, description, toggle, previous, next, setup, close;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Now Playing");
        LinearLayout body = scrollBody();
        name = text("", 23, INK);
        body.addView(name);
        description = text("", 17, MUTED);
        description.setPadding(0, dp(6), 0, dp(14));
        body.addView(description);
        toggle = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                send(toggleAction);
            }
        });
        previous = button("Previous", new View.OnClickListener() {
            @Override public void onClick(View view) { send(PlaybackState.ACTION_SKIP_TO_PREVIOUS); }
        });
        next = button("Next", new View.OnClickListener() {
            @Override public void onClick(View view) { send(PlaybackState.ACTION_SKIP_TO_NEXT); }
        });
        setup = button("Manage notification access", new View.OnClickListener() {
            @Override public void onClick(View view) {
                try {
                    startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                } catch (ActivityNotFoundException | SecurityException unavailable) {
                    description.setText("This TV does not expose notification access. No permissions were changed.");
                }
            }
        });
        close = button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View view) { finish(); }
        });
        for (TextView action : new TextView[]{toggle, previous, next, setup, close}) addButton(body, action);
        playback = new NowPlaying(this, this);
    }

    @Override protected void onResume() {
        super.onResume();
        playback.start();
    }

    @Override protected void onPause() {
        playback.stop();
        player = null;
        super.onPause();
    }

    private static boolean supports(PlaybackState state, long action) {
        if (state == null) return false;
        if (action == PlaybackState.ACTION_PLAY || action == PlaybackState.ACTION_PAUSE) {
            action |= PlaybackState.ACTION_PLAY_PAUSE;
        }
        return (state.getActions() & action) != 0;
    }

    private void send(long action) {
        if (player == null) return;
        PlaybackState state = player.getPlaybackState();
        if (!supports(state, action)) return;
        MediaController.TransportControls controls = player.getTransportControls();
        if (action == PlaybackState.ACTION_SKIP_TO_PREVIOUS) controls.skipToPrevious();
        else if (action == PlaybackState.ACTION_SKIP_TO_NEXT) controls.skipToNext();
        else if (action == PlaybackState.ACTION_PAUSE && state.getState() == PlaybackState.STATE_PLAYING) controls.pause();
        else if (action == PlaybackState.ACTION_PLAY && state.getState() == PlaybackState.STATE_PAUSED) controls.play();
    }

    @Override public void showPlayback(boolean access, MediaController controller, PlaybackState state,
            String title, String subtitle) {
        player = controller;
        name.setText(access ? title : "Notification access required");
        boolean playing = state != null && state.getState() == PlaybackState.STATE_PLAYING;
        String details = playing ? "Playing" : "Paused";
        if (!subtitle.isEmpty()) details += "   " + subtitle;
        if (!access) details = "Android requires notification access to see active media sessions. This grants broad access to notifications. "
                + "Allow Fire TV UI only if you want playback information on Home. App recommendations stay separate.";
        else if (state == null) details = "Start music or video in an app that shares playback with Android, then return to Home.";
        else if ((state.getActions() & (PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                | PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_SKIP_TO_NEXT
                | PlaybackState.ACTION_SKIP_TO_PREVIOUS)) == 0) details += "\nThis app offers no remote playback controls.";
        description.setText(details);
        toggleAction = playing ? PlaybackState.ACTION_PAUSE : PlaybackState.ACTION_PLAY;
        toggle.setText(playing ? "Pause" : "Play");
        toggle.setVisibility(supports(state, toggleAction) ? View.VISIBLE : View.GONE);
        previous.setVisibility(supports(state, PlaybackState.ACTION_SKIP_TO_PREVIOUS) ? View.VISIBLE : View.GONE);
        next.setVisibility(supports(state, PlaybackState.ACTION_SKIP_TO_NEXT) ? View.VISIBLE : View.GONE);
        setup.setVisibility(access ? View.GONE : View.VISIBLE);
        if (getCurrentFocus() == null || !getCurrentFocus().isShown()) {
            for (TextView button : new TextView[]{toggle, previous, next, setup, close}) {
                if (button.getVisibility() == View.VISIBLE && button.requestFocus()) break;
            }
        }
    }
}
