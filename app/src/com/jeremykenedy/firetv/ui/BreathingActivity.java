package com.jeremykenedy.firetv.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class BreathingActivity extends CardActivity implements Runnable {
    private SharedPreferences prefs;
    private BreathingBreak session;
    private TextView phase, remaining, toggle, motion, end;
    private Ring ring;
    private boolean animated;
    private int lastSecond = -1;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Breathing break");
        prefs = getSharedPreferences("breathing_break", MODE_PRIVATE);
        LinearLayout body = scrollBody();
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        body.addView(row);
        ring = new Ring(this);
        row.addView(ring, new LinearLayout.LayoutParams(dp(200), dp(200)));
        LinearLayout info = new LinearLayout(this);
        info.setPadding(dp(20), 0, 0, 0);
        info.setOrientation(LinearLayout.VERTICAL);
        row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        phase = text("Ready", 30, INK);
        remaining = text("60 seconds", 20, INK);
        info.addView(phase);
        info.addView(remaining);
        info.addView(text("Three seconds in, three seconds out. Follow at your own pace or stop at any time.", 17, MUTED));
        toggle = button("Start", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (session != null && session.running()) pause();
                else {
                    if (session == null) session = new BreathingBreak();
                    session.start(SystemClock.elapsedRealtime());
                    toggle.setText("Pause");
                    end.setVisibility(View.VISIBLE);
                    lastSecond = -1;
                    run();
                }
            }
        });
        addButton(body, toggle);
        motion = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putBoolean("animate", !animated).apply();
                updateMotion();
            }
        });
        addButton(body, motion);
        end = button("End break", new View.OnClickListener() {
            @Override public void onClick(View v) { finishSession(false); }
        });
        end.setVisibility(View.GONE);
        addButton(body, end);
        addButton(body, button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        }));
        toggle.requestFocus();
    }

    private boolean reduced() {
        return DeviceSettings.prefs(this).getBoolean(MenuMotionOptions.REDUCED, false)
                || !ValueAnimator.areAnimatorsEnabled();
    }

    private void updateMotion() {
        boolean reduced = reduced();
        animated = !reduced && prefs.getBoolean("animate", false);
        motion.setText(reduced ? "Still circle (reduced motion)" : "Animate circle: " + (animated ? "On" : "Off"));
        motion.setEnabled(!reduced);
        if (!animated) ring.setExpansion(0.5f);
        if (session != null && session.running()) run();
    }

    @Override protected void onResume() {
        super.onResume();
        updateMotion();
    }

    @Override protected void onPause() {
        pause();
        super.onPause();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) pause();
        else if (motion != null) updateMotion();
    }

    private void pause() {
        if (session == null || !session.running()) return;
        session.pause(SystemClock.elapsedRealtime());
        card.removeCallbacks(this);
        phase.setText("Paused");
        toggle.setText("Resume");
    }

    private void finishSession(boolean completed) {
        card.removeCallbacks(this);
        session = null;
        phase.setText(completed ? "Break complete" : "Ready");
        remaining.setText(completed ? "60 seconds finished" : "60 seconds");
        ring.setExpansion(0.5f);
        toggle.setText(completed ? "Start again" : "Start");
        toggle.requestFocus();
        end.setVisibility(View.GONE);
    }

    @Override public void run() {
        card.removeCallbacks(this);
        if (session == null || !session.running()) return;
        long now = SystemClock.elapsedRealtime();
        int left = session.remaining(now);
        if (left == 0) {
            finishSession(true);
            return;
        }
        if (left != lastSecond) {
            lastSecond = left;
            if (animated && reduced()) {
                updateMotion();
                return;
            }
            phase.setText(session.inhale(now) ? "Breathe in" : "Breathe out");
            remaining.setText(left + (left == 1 ? " second left" : " seconds left"));
        }
        if (animated) {
            ring.setExpansion(session.expansion(now));
            card.postOnAnimation(this);
        } else card.postDelayed(this, 1000 - session.elapsed(now) % 1000);
    }

    private static final class Ring extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float expansion = 0.5f;

        Ring(Context context) {
            super(context);
            paint.setStyle(Paint.Style.STROKE);
        }

        void setExpansion(float value) {
            expansion = value;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float center = getWidth() / 2f;
            paint.setStrokeWidth(center * 0.025f);
            paint.setColor(0x667edccc);
            canvas.drawCircle(center, center, center * 0.89f, paint);
            paint.setStrokeWidth(center * 0.075f);
            paint.setColor(0xff89e8da);
            canvas.drawCircle(center, center, center * (0.4f + 0.44f * expansion), paint);
        }
    }
}
