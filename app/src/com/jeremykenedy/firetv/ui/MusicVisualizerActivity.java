package com.jeremykenedy.firetv.ui;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class MusicVisualizerActivity extends CardActivity implements MusicPlayback.Listener, Runnable {
    private static final int PICK = 1;
    private Uri selected;
    private TextView status, toggle;
    private History history;
    private MusicPlayback playback;
    private boolean reduced;
    private long last;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        title("Music visualizer");
        LinearLayout body = scrollBody();
        status = text("Choose your audio, then press Play.", 18, INK);
        body.addView(status);
        history = new History(this);
        body.addView(history, new LinearLayout.LayoutParams(-1, dp(110)));
        toggle = button("Play", new View.OnClickListener() {
            @Override public void onClick(View v) { togglePlayback(); }
        });
        toggle.setVisibility(View.GONE);
        addButton(body, toggle);
        TextView choose = button("Choose audio file", new View.OnClickListener() {
            @Override public void onClick(View v) {
                stop("Choose a file");
                Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("audio/*");
                android.content.pm.ResolveInfo match = getPackageManager().resolveActivity(picker, 0);
                if (match == null || match.activityInfo == null
                        || "com.android.tv.frameworkpackagestubs".equals(match.activityInfo.packageName)) {
                    folder();
                    return;
                }
                try {
                    startActivityForResult(picker, PICK);
                } catch (RuntimeException unavailable) {
                    folder();
                }
            }
        });
        addButton(body, choose);
        addButton(body, button("Browse app music folder", new View.OnClickListener() {
            @Override public void onClick(View v) {
                stop("Choose a file");
                folder();
            }
        }));
        body.addView(text("Left and right channel peaks appear above and below the line. Only files you choose here work. Other apps and microphone audio are not captured. Leaving stops playback.", 16, MUTED));
        choose.requestFocus();
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK || result != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null || !"content".equals(uri.getScheme())) {
            status.setText("Cannot access this file. Try the app music folder.");
            return;
        }
        select(uri, "Audio file selected");
    }

    private void folder() {
        final File dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        File[] files = dir == null ? null : dir.listFiles();
        if (files == null) {
            status.setText("Music folder unavailable.");
            return;
        }
        final List<String> names = new ArrayList<>();
        for (File file : files) {
            if (file.isFile() && file.getName().toLowerCase(Locale.ROOT).matches(".+\\.(wav|mp3|flac|aac|m4a|ogg|opus)"))
                names.add(file.getName());
        }
        if (names.isEmpty()) {
            status.setText("Copy your audio files to " + dir + " and browse again.");
            return;
        }
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        new AlertDialog.Builder(this).setTitle("App music folder")
                .setItems(names.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        String name = names.get(which);
                        select(Uri.fromFile(new File(dir, name)), name);
                    }
                }).show();
    }

    private void select(Uri uri, String name) {
        selected = uri;
        status.setText(name);
        toggle.setVisibility(View.VISIBLE);
        toggle.requestFocus();
    }

    @Override public boolean onKeyDown(int key, KeyEvent event) {
        if (key == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE && selected != null) {
            if (event.getRepeatCount() == 0) togglePlayback();
            return true;
        }
        return super.onKeyDown(key, event);
    }

    private void togglePlayback() {
        if (playback != null) {
            stop("Stopped");
            return;
        }
        reduced = DeviceSettings.prefs(this).getBoolean(MenuMotionOptions.REDUCED, false)
                || !ValueAnimator.areAnimatorsEnabled();
        playback = new MusicPlayback(this, selected, this);
        try {
            if (!playback.start()) {
                stop("Audio is busy. Try again later.");
                return;
            }
            last = -2;
            toggle.setText("Stop");
            run();
        } catch (RuntimeException unavailable) {
            stop("Audio unavailable.");
        }
    }

    @Override public void run() {
        if (playback == null) return;
        long seconds = playback.display(history.left, history.right);
        if (seconds != last) {
            last = seconds;
            status.setText(seconds < 0 ? "Opening..." : String.format(Locale.ROOT, "Playing    %d:%02d%s",
                    seconds / 60, seconds % 60, reduced ? "    Reduced motion" : ""));
        }
        if (!reduced) history.invalidate();
        card.postDelayed(this, reduced ? 500 : 40);
    }

    @Override public void ended(MusicPlayback source, String reason) {
        if (source == playback) stop(reason);
    }

    private void stop(String reason) {
        if (playback == null) return;
        playback.stop();
        playback = null;
        card.removeCallbacks(this);
        status.setText(reason);
        toggle.setText("Play");
        history.reset();
    }

    @Override protected void onPause() {
        stop("Stopped");
        super.onPause();
    }

    private static final class History extends View {
        final float[] left = new float[MusicLevels.BARS], right = new float[MusicLevels.BARS];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        History(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void reset() {
            java.util.Arrays.fill(left, 0);
            java.util.Arrays.fill(right, 0);
            invalidate();
        }

        @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
            paint.setShader(new LinearGradient(0, 0, w, 0,
                    new int[]{0xff6884de, 0xff49cdd1, 0xff9bf3b9}, null, Shader.TileMode.CLAMP));
        }

        @Override protected void onDraw(Canvas canvas) {
            float step = getWidth() / (float) left.length;
            float center = getHeight() / 2f, height = center * .88f;
            float radius = step * .22f;
            for (int i = 0; i < left.length; i++) {
                float x = (i + .5f) * step;
                canvas.drawRoundRect(x - radius, center - radius - left[i] * height,
                        x + radius, center + radius + right[i] * height, radius, radius, paint);
            }
        }
    }
}
