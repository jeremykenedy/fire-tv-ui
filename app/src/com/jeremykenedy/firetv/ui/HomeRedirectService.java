package com.jeremykenedy.firetv.ui;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Sends the Home button to the Fire TV UI launcher. Fire OS has no normal
 * Home chooser. The existing control service requests hardware key filtering;
 * this fallback watches for the Amazon home screen coming to the front
 * and opens Fire TV UI over it.
 *
 * Fire OS opens Settings by showing the home screen first and putting
 * Settings on top a moment later, and Settings is opened from Fire TV UI's own gear
 * icon. So when the home screen appears straight after Fire TV UI or Amazon's
 * settings app, the redirect waits briefly and is called off if another
 * Amazon launcher screen arrives. Coming from any other app there is nothing
 * to wait for, so the redirect is immediate. That is what keeps Settings
 * reachable without slowing Home down.
 */
public class HomeRedirectService extends AccessibilityService {
    private static final String TAG = "FireTvHomeRedirect";

    private static final String AMAZON_LAUNCHER = "com.amazon.tv.launcher";

    private static final String AMAZON_HOME_PREFIX =
            "com.amazon.tv.launcher.ui.HomeActivity";

    private static final String AMAZON_SETTINGS_PREFIX =
            "com.amazon.tv.settings";

    private static final String TARGET_LAUNCHER = "com.jeremykenedy.firetv.ui";

    private static final long DUPLICATE_WINDOW_MS = 250;
    private static final long SETTLE_MS = 550;
    private static final long RETRY_MS = 6000;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable redirect = new Runnable() {
        @Override
        public void run() {
            waiting = false;
            openTargetLauncher();
        }
    };

    private boolean waiting;

    private boolean settingsMayFollow;

    private String homePackage;
    private long lastLaunchAt = -1;

    private final Runnable retry = new Runnable() {
        @Override
        public void run() {
            PowerManager power = (PowerManager) getSystemService(POWER_SERVICE);
            if (homePackage == null || power == null || !power.isInteractive()) {
                cancelWait();
                return;
            }
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null) {
                handler.postDelayed(this, RETRY_MS);
                return;
            }
            boolean stillHome;
            try {
                stillHome = homePackage.contentEquals(root.getPackageName() == null
                        ? "" : root.getPackageName());
            } finally {
                root.recycle();
            }
            if (stillHome) {
                openTargetLauncher();
            } else {
                cancelWait();
            }
        }
    };

    // An APK replacement can reconnect the service after Amazon Home is already visible.
    private boolean temporaryWindows;
    private final Runnable recoverHome = new Runnable() {
        @Override public void run() {
            try {
                if (!amazonHomeVisible()) return;
            } finally {
                endRecovery();
            }
            homePackage = AMAZON_LAUNCHER;
            openTargetLauncher();
        }
    };

    private boolean amazonHomeVisible() {
        PowerManager power = (PowerManager) getSystemService(POWER_SERVICE);
        if (power == null || !power.isInteractive() || !HomeControl.wanted(this)) return false;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return false;
        try {
            return AMAZON_LAUNCHER.equals(String.valueOf(root.getPackageName()))
                    && visible(root, "fragment_horizontal_nav") && visible(root, "featured_item_rotator");
        } finally {
            root.recycle();
        }
    }

    private void endRecovery() {
        handler.removeCallbacks(recoverHome);
        if (!temporaryWindows) return;
        temporaryWindows = false;
        AccessibilityServiceInfo info = getServiceInfo();
        if (info != null) {
            info.flags &= ~AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
            setServiceInfo(info);
        }
    }

    private static boolean visible(AccessibilityNodeInfo root, String id) {
        boolean visible = false;
        for (AccessibilityNodeInfo node : root.findAccessibilityNodeInfosByViewId(AMAZON_LAUNCHER + ":id/" + id)) {
            visible |= node.isVisibleToUser();
            node.recycle();
        }
        return visible;
    }

    private EquipmentDialogRecovery equipmentDialogs;

    @Override
    protected void onServiceConnected() {
        if (DeviceSettings.isFireTv(this) && HomeControl.wanted(this)) {
            // Fire OS 7 otherwise returns no active root until the next window change.
            AccessibilityServiceInfo info = getServiceInfo();
            if (info != null && (info.flags & AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS) == 0) {
                info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
                setServiceInfo(info);
                temporaryWindows = true;
            }
            handler.removeCallbacks(recoverHome);
            handler.postDelayed(recoverHome, SETTLE_MS);
        }
        equipmentDialogs = new EquipmentDialogRecovery(this);
        equipmentDialogs.check();
    }

    /**
     * Fire TV UI's gear icon hands off to Amazon's settings app, which is what
     * brings the home screen up.
     */
    static boolean canOpenSettings(CharSequence pkg) {
        return pkg != null && pkg.toString().startsWith(AMAZON_SETTINGS_PREFIX);
    }

    static boolean isHome(CharSequence pkg, CharSequence cls) {
        if (cls == null) {
            return false;
        }
        return AMAZON_LAUNCHER.contentEquals(pkg)
                && cls.toString().startsWith(AMAZON_HOME_PREFIX)
                || "com.google.android.tvlauncher".contentEquals(pkg)
                && "com.google.android.tvlauncher.MainActivity".contentEquals(cls)
                || "com.google.android.leanbacklauncher".contentEquals(pkg)
                && "com.google.android.leanbacklauncher.MainActivity".contentEquals(cls)
                || "com.google.android.apps.tv.launcherx".contentEquals(pkg)
                && cls.toString().startsWith("com.google.android.apps.tv.launcherx.home.HomeActivity");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (FactoryHome.bypass(event)) {
            cancelWait();
            return;
        }
        CharSequence pkg = event.getPackageName();
        if (equipmentDialogs != null && "com.amazon.tv.devicecontrolsettings".contentEquals(
                pkg == null ? "" : pkg)) {
            equipmentDialogs.check();
        }
        int type = event.getEventType();
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                || pkg == null) {
            return;
        }
        if (!isHome(pkg, event.getClassName())) {
            cancelWait();
            settingsMayFollow = canOpenSettings(pkg);
            return;
        }
        endRecovery();
        if (waiting) {
            return;
        }
        // A single Home press can raise the same launcher window twice during handoff.
        if (lastLaunchAt >= 0 && homePackage != null && homePackage.contentEquals(pkg)
                && SystemClock.uptimeMillis() - lastLaunchAt < DUPLICATE_WINDOW_MS) {
            return;
        }
        homePackage = pkg.toString();
        if (settingsMayFollow) {
            waiting = true;
            handler.postDelayed(redirect, SETTLE_MS);
        } else {
            openTargetLauncher();
        }
    }

    private void cancelWait() {
        waiting = false;
        homePackage = null;
        lastLaunchAt = -1;
        endRecovery();
        handler.removeCallbacks(redirect);
        handler.removeCallbacks(retry);
    }

    private void openTargetLauncher() {
        Log.i(TAG, "Window Home dispatch");
        try {
            Intent launch =
                    getPackageManager().getLaunchIntentForPackage(TARGET_LAUNCHER);
            if (launch == null) {
                Log.w(TAG, "Window Home unavailable");
                return;
            }
            launch.addCategory(Intent.CATEGORY_HOME);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                    | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(launch);
            lastLaunchAt = SystemClock.uptimeMillis();
            Log.i(TAG, "Window Home launch requested");
            // Another Home press can cancel Fire OS's queued activity start.
            handler.removeCallbacks(retry);
            handler.postDelayed(retry, RETRY_MS);
        } catch (RuntimeException failed) {
            // Leave system Home available and the accessibility callback alive.
            Log.w(TAG, "Window Home launch failed");
        }
    }

    @Override
    public void onInterrupt() {
        cancelWait();
    }

    @Override
    public void onDestroy() {
        cancelWait();
        if (equipmentDialogs != null) {
            equipmentDialogs.stop();
        }
        super.onDestroy();
    }
}
