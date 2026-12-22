package com.jeremykenedy.firetv.ui;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;

import java.util.List;

final class NowPlaying extends MediaController.Callback implements MediaSessionManager.OnActiveSessionsChangedListener {
    interface Listener {
        void showPlayback(boolean access, MediaController controller, PlaybackState state, String title, String subtitle);
    }

    private final MediaSessionManager manager;
    private final NotificationManager notifications;
    private final ComponentName component;
    private final Listener listener;
    private MediaController current;
    private boolean listening;

    NowPlaying(Context context, Listener listener) {
        manager = context.getSystemService(MediaSessionManager.class);
        notifications = context.getSystemService(NotificationManager.class);
        component = new ComponentName(context, RecommendationService.class);
        this.listener = listener;
    }

    void start() {
        if (listening) return;
        try {
            if (manager == null || !access()) {
                unavailable();
                return;
            }
            manager.addOnActiveSessionsChangedListener(this, component);
            listening = true;
            refresh();
        } catch (SecurityException denied) {
            unavailable();
        }
    }

    void stop() {
        if (listening) {
            listening = false;
            manager.removeOnActiveSessionsChangedListener(this);
        }
        if (current != null) current.unregisterCallback(this);
        current = null;
    }

    private boolean access() {
        return notifications != null && notifications.isNotificationListenerAccessGranted(component);
    }

    private void unavailable() {
        stop();
        listener.showPlayback(false, null, null, "Now Playing", "Select to set up");
    }

    private void refresh() {
        if (!listening) return;
        try {
            onActiveSessionsChanged(manager.getActiveSessions(component));
        } catch (SecurityException denied) {
            unavailable();
        }
    }

    @Override public void onActiveSessionsChanged(List<MediaController> sessions) {
        if (!listening) return;
        if (!access()) {
            unavailable();
            return;
        }
        MediaController best = null;
        if (sessions != null) {
            for (MediaController session : sessions) {
                PlaybackState state = session.getPlaybackState();
                if (state == null) continue;
                if (state.getState() == PlaybackState.STATE_PLAYING) {
                    best = session;
                    break;
                }
                if (best == null && state.getState() == PlaybackState.STATE_PAUSED) best = session;
            }
        }
        if (current != null && (best == null || !current.getSessionToken().equals(best.getSessionToken()))) {
            current.unregisterCallback(this);
            current = null;
        }
        if (current == null && best != null) {
            current = best;
            current.registerCallback(this);
        }
        render();
    }

    private void render() {
        if (!listening) return;
        if (!access()) {
            unavailable();
            return;
        }
        PlaybackState state = current == null ? null : current.getPlaybackState();
        if (state == null) {
            listener.showPlayback(true, null, null, "Nothing playing", "Start music or video");
            return;
        }
        MediaMetadata data = current.getMetadata();
        CharSequence title = data == null ? null : data.getDescription().getTitle();
        CharSequence artist = data == null ? null : data.getDescription().getSubtitle();
        listener.showPlayback(true, current, state, title == null || title.length() == 0
                ? "Untitled media" : title.toString(), artist == null ? "" : artist.toString());
    }

    @Override public void onPlaybackStateChanged(PlaybackState state) { refresh(); }
    @Override public void onMetadataChanged(MediaMetadata data) { render(); }
    @Override public void onSessionDestroyed() { refresh(); }
}
