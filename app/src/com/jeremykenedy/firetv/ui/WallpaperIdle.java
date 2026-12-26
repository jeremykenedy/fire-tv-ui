package com.jeremykenedy.firetv.ui;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;

public abstract class WallpaperIdle implements Runnable, ViewTreeObserver.OnWindowFocusChangeListener {
    static final String KEY = "wallpaper_idle_seconds";
    private static WallpaperIdle active;
    private Activity home;
    private View root;
    private int delay;
    private boolean hidden;
    private int wakeKey;
    private WallpaperClock clock;
    private ValueAnimator fade;
    private TrackStrip tracks;
    private ShortcutShelf shelf;

    boolean sleeping() { return hidden; }

    protected abstract void opacity(float amount);
    protected abstract boolean clearHome(Activity activity);

    public static void start(Activity home, WallpaperIdle controls) {
        if (active != null) stop(active.home);
        int seconds = DeviceSettings.prefs(home).getInt(KEY, 0);
        controls.tracks = TrackStrip.attach(home, controls);
        if (!SavedSetupSettings.IDLE_TIMES.contains(seconds)) seconds = 0;
        if (ShortcutShelf.enabled(home)) controls.shelf = new ShortcutShelf(home);
        if (seconds == 0 && controls.tracks == null && controls.shelf == null) return;
        active = controls;
        controls.home = home;
        controls.root = home.getWindow().getDecorView();
        controls.delay = seconds * 1000;
        controls.root.getViewTreeObserver().addOnWindowFocusChangeListener(controls);
        controls.onWindowFocusChanged(home.hasWindowFocus());
    }

    public static void stop(Activity home) {
        if (active == null || active.home != home) return;
        active.root.getViewTreeObserver().removeOnWindowFocusChangeListener(active);
        active.onWindowFocusChanged(false);
        if (active.tracks != null) active.tracks.detach();
        if (active.shelf != null) active.shelf.dismiss();
        active = null;
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        root.removeCallbacks(this);
        reveal();
        wakeKey = 0;
        if (tracks != null) tracks.focus(focused);
        if (focused && delay > 0) root.postDelayed(this, delay);
    }

    private void reveal() {
        if (!hidden) return;
        hidden = false;
        if (fade != null) fade.cancel();
        if (clock != null) {
            ((android.view.ViewGroup) clock.getParent()).removeView(clock);
            clock = null;
        }
        opacity(1f);
    }

    @Override public void run() {
        if (active != this || !home.hasWindowFocus()) return;
        if (!clearHome(home)) {
            root.postDelayed(this, delay);
            return;
        }
        if (tracks != null) tracks.hide();
        hidden = true;
        clock = WallpaperClock.show(home);
        if (DeviceSettings.prefs(home).getBoolean(MenuMotionOptions.REDUCED, false)) {
            opacity(0f);
            return;
        }
        fade = ValueAnimator.ofFloat(1f, 0f);
        fade.setDuration(550);
        fade.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator animation) {
                float amount = (Float) animation.getAnimatedValue();
                opacity(amount);
                if (clock != null) clock.setAlpha(1f - amount);
            }
        });
        fade.start();
    }

    public static void postpone() {
        if (active == null || active.delay == 0) return;
        active.reveal();
        active.root.removeCallbacks(active);
        active.root.postDelayed(active, active.delay);
    }

    public static boolean key(Activity activity, KeyEvent event) {
        WallpaperIdle controls = active;
        if (controls == null || controls.home != activity) return false;
        int code = event.getKeyCode();
        boolean asleep = controls.hidden;
        postpone();
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            boolean navigation = code >= KeyEvent.KEYCODE_DPAD_UP && code <= KeyEvent.KEYCODE_DPAD_CENTER
                    || code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_MENU
                    || code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_NUMPAD_ENTER
                    || code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_BUTTON_B;
            controls.wakeKey = asleep && navigation ? code : 0;
        }
        if (controls.tracks != null && controls.tracks.key(event)) return true;
        if (code == KeyEvent.KEYCODE_MENU && code != controls.wakeKey && controls.shelf != null
                && activity.hasWindowFocus() && controls.clearHome(activity)) {
            if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) controls.shelf.show();
            return true;
        }
        if (code == 0 || code != controls.wakeKey) return false;
        if (event.getAction() == KeyEvent.ACTION_UP) controls.wakeKey = 0;
        return true;
    }
}
