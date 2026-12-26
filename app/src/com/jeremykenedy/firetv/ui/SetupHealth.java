package com.jeremykenedy.firetv.ui;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.provider.Settings;
import android.view.InputDevice;
import java.util.List;

final class SetupHealth {
    static final String[] SECTIONS = {"Home routing", "Branded app buttons", "Media session access", "Screensaver permissions"};

    private SetupHealth() {}

    static String read(Context context, int section) {
        try {
            switch (section) {
                case 0: return home(context);
                case 1: return buttons(context);
                case 2: return media(context);
                case 3: return screensaver(context);
                default: throw new IllegalArgumentException("Unknown setup check");
            }
        } catch (RuntimeException unavailable) {
            return "Android could not complete this check. Try Refresh or open the relevant settings.";
        }
    }

    private static String home(Context context) {
        String target = "Unknown";
        ResolveInfo current = context.getPackageManager().resolveActivity(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY);
        if (current != null && current.activityInfo != null && !"android".equals(current.activityInfo.packageName))
            target = current.activityInfo.packageName;
        return "Saved Home routing choice: " + (HomeControl.wanted(context) ? "On" : "Off")
                + "\nAndroid Home destination: " + target
                + "\nHome redirect accessibility: " + service(context, ".HomeRedirectService")
                + "\nRuntime connection: unknown. Android's enabled list does not confirm a bound service."
                + "\nVerify routing with a physical Home press after returning from another app.";
    }

    private static String service(Context context, String name) {
        String enabled = Settings.Secure.getString(context.getContentResolver(), "accessibility_enabled");
        String services = Settings.Secure.getString(context.getContentResolver(), "enabled_accessibility_services");
        if (!"0".equals(enabled) && !"1".equals(enabled)) return "Unknown";
        ComponentName expected = new ComponentName(context.getPackageName(), context.getPackageName() + name);
        boolean listed = false;
        if (services != null) {
            for (String entry : services.split(":")) {
                if (expected.equals(ComponentName.unflattenFromString(entry))) listed = true;
            }
        }
        return listed ? "1".equals(enabled) ? "Enabled in Android" : "Listed, but Accessibility is off"
                : "Not enabled in Android";
    }

    private static String buttons(Context context) {
        int remotes = 0, layouts = 0;
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice device = InputDevice.getDevice(id);
            if (RemoteButtons.fireRemote(device)) {
                remotes++;
                if (FireRemoteLayout.active(device)) layouts++;
            }
        }
        String layout = remotes == 0 ? "No supported Fire TV remote visible. Wake the remote and refresh."
                : layouts + " of " + remotes + " visible Fire TV remotes use the app-button layout.";
        return "Saved app-button mappings: " + RemoteButtons.saved(context).size()
                + "\nRemote control accessibility: " + service(context, ".Hra")
                + "\nRuntime connection: unknown. Use Test a button to check delivery."
                + "\n" + layout
                + "\nFire TV branded app keys need the shortcut layout and remote control service. Home is configured separately.";
    }

    private static String media(Context context) {
        NotificationManager notifications = context.getSystemService(NotificationManager.class);
        ComponentName listener = new ComponentName(context, RecommendationService.class);
        String access = notifications == null ? "Unknown" : notifications.isNotificationListenerAccessGranted(listener) ? "Granted" : "Not granted";
        String sessions = "Unavailable";
        MediaSessionManager manager = context.getSystemService(MediaSessionManager.class);
        if (manager != null) {
            try {
                List<MediaController> active = manager.getActiveSessions(listener);
                sessions = active == null ? "Unknown" : "Readable, " + active.size() + " active sessions";
            } catch (SecurityException denied) {
                sessions = "Android denied session access";
            }
        }
        return "Notification access: " + access
                + "\nNotification listener: " + (RecommendationService.isConnected() ? "Connected" : "Not connected in this process")
                + "\nMedia sessions: " + sessions
                + "\nNo active sessions can simply mean no app is playing. Notification access is optional and grants broad access to notifications.";
    }

    private static String screensaver(Context context) {
        String enabled = Settings.Secure.getString(context.getContentResolver(), "screensaver_enabled");
        String selected = Settings.Secure.getString(context.getContentResolver(), "screensaver_components");
        return "Secure settings permission: " + (DeviceSettings.canWrite(context) ? "Granted" : "Not granted")
                + "\nScreensaver setting: " + ("1".equals(enabled) ? "On" : "0".equals(enabled) ? "Off" : "Unknown")
                + "\nSelected screensaver: " + (selected == null || selected.isEmpty() ? "None reported" : selected)
                + "\nCurrently running: unknown. A saved selection does not confirm an active screensaver."
                + "\nChanging screensaver selection and system timers requires the setup permission. Reading these values does not grant it.";
    }

    static Intent settings(Context context, String action) {
        Intent intent = new Intent(action);
        ResolveInfo handler = context.getPackageManager().resolveActivity(intent,
                PackageManager.MATCH_SYSTEM_ONLY | PackageManager.MATCH_DEFAULT_ONLY);
        if (handler == null || handler.activityInfo == null || !handler.activityInfo.exported) return null;
        return intent.setPackage(handler.activityInfo.packageName);
    }
}
