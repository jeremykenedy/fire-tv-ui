package com.jeremykenedy.firetv.ui;

import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public final class AmbientActivity extends CardActivity implements Runnable {
    private static final int[] MINUTES = {1, 5, 15, 30, 60};
    private final AudioAttributes attributes = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
    private AudioManager manager;
    private TextView status, toggle, sound, volume, timer;
    private volatile int level = 20, choice;
    private int interval = 2;
    private long deadline;
    private volatile Playback playback;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        manager = getSystemService(AudioManager.class);
        title("Ambient audio");
        LinearLayout body = scrollBody();
        status = text("Ready", 21, INK);
        status.setPadding(0, 0, 0, dp(12));
        body.addView(status);
        toggle = button("Play", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (playback == null) play();
                else stop("Stopped");
            }
        });
        addButton(body, toggle);
        sound = setting(body);
        volume = setting(body);
        timer = setting(body);
        controls();
        body.addView(text("Use Left and Right to adjust settings. Volume affects this sound only. Changing the timer restarts it. Leaving this screen stops playback.", 17, MUTED));
        toggle.requestFocus();
    }

    private TextView setting(LinearLayout body) {
        TextView row = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { adjust(v, 1); }
        });
        row.setOnKeyListener(new View.OnKeyListener() {
            @Override public boolean onKey(View v, int key, KeyEvent event) {
                if (key != KeyEvent.KEYCODE_DPAD_LEFT && key != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                if (event.getAction() == KeyEvent.ACTION_DOWN) adjust(v, key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                return true;
            }
        });
        addButton(body, row);
        return row;
    }

    private void adjust(View row, int direction) {
        if (row == sound) choice = (choice + direction + AmbientSignal.SOUNDS.length) % AmbientSignal.SOUNDS.length;
        if (row == volume) level = Math.max(0, Math.min(100, level + direction * 5));
        if (row == timer) {
            interval = (interval + direction + MINUTES.length) % MINUTES.length;
            if (playback != null) restartTimer();
        }
        controls();
    }

    private void controls() {
        sound.setText("Sound    " + AmbientSignal.SOUNDS[choice]);
        volume.setText("Sound volume    " + level + "%" + (level == 0 ? " (muted)" : ""));
        timer.setText("Stop after    " + MINUTES[interval] + (interval == 0 ? " minute" : " minutes"));
    }

    private void play() {
        Playback next = new Playback();
        try {
            if (manager == null || manager.requestAudioFocus(next.focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                status.setText("Audio is busy. Try again later.");
                return;
            }
            playback = next;
            toggle.setText("Stop");
            restartTimer();
            new Thread(next, "ambient-audio").start();
        } catch (RuntimeException unavailable) {
            stop("Audio unavailable. Try again later.");
        }
    }

    private void restartTimer() {
        deadline = SystemClock.elapsedRealtime() + MINUTES[interval] * 60000L;
        run();
    }

    @Override public void run() {
        card.removeCallbacks(this);
        if (playback == null) return;
        long left = deadline - SystemClock.elapsedRealtime();
        if (left <= 0) {
            stop("Timer finished");
            return;
        }
        long seconds = (left + 999) / 1000;
        status.setText(String.format(Locale.ROOT, "Playing    %d:%02d left", seconds / 60, seconds % 60));
        card.postDelayed(this, (left - 1) % 1000 + 1);
    }

    private void stop(String message) {
        Playback old = playback;
        playback = null;
        card.removeCallbacks(this);
        if (old != null) manager.abandonAudioFocusRequest(old.focus);
        status.setText(message);
        toggle.setText("Play");
    }

    @Override protected void onPause() {
        if (playback != null) stop("Stopped");
        super.onPause();
    }

    private final class Playback implements Runnable, AudioManager.OnAudioFocusChangeListener {
        final AudioFocusRequest focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attributes).setOnAudioFocusChangeListener(this).setWillPauseWhenDucked(true).build();

        @Override public void onAudioFocusChange(int change) {
            if (change < 0 && playback == this) stop("Stopped for other audio");
        }

        @Override public void run() {
            AudioTrack track = null;
            try {
                int minimum = AudioTrack.getMinBufferSize(AmbientSignal.RATE, AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT);
                if (minimum <= 0) throw new IllegalStateException();
                AudioFormat format = new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(AmbientSignal.RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build();
                track = new AudioTrack.Builder().setAudioAttributes(attributes).setAudioFormat(format)
                        .setTransferMode(AudioTrack.MODE_STREAM).setBufferSizeInBytes(Math.max(minimum, 4096)).build();
                if (playback != this) return;
                AmbientSignal signal = new AmbientSignal();
                short[] buffer = new short[1024];
                track.play();
                while (playback == this) {
                    signal.fill(buffer, choice, level);
                    int offset = 0;
                    while (offset < buffer.length && playback == this) {
                        int written = track.write(buffer, offset, buffer.length - offset);
                        if (written <= 0) throw new IllegalStateException();
                        offset += written;
                    }
                }
            } catch (RuntimeException failure) {
                card.post(new Runnable() {
                    @Override public void run() {
                        if (playback == Playback.this) stop("Audio unavailable. Try again later.");
                    }
                });
            } finally {
                if (track != null) track.release();
            }
        }
    }
}
