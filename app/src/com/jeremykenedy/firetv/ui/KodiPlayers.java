package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

final class KodiPlayers {
    static final String[][] PLAYERS = {{"Kodi", "org.xbmc.kodi"}, {"Kodi FEL", "org.xbmc.kodi.fel"}};

    private KodiPlayers() {}

    static final class Player {
        final String name, pkg;
        boolean installed;
        Boolean enabled;
        boolean suspended;
        String version = "Unavailable", state = "Not installed or not visible to Fire TV UI";
        Intent launch;

        Player(String name, String pkg) { this.name = name; this.pkg = pkg; }

        String summary() {
            if (!installed) return pkg + "\n" + state;
            String enabledState = enabled == null ? "Enabled state unavailable" : enabled ? "Enabled" : "Disabled";
            return pkg + "\nInstalled " + version + "\n" + enabledState
                    + (suspended ? "\nSuspended by Android" : "") + "\n" + state;
        }
    }

    static Player read(Context context, int index) {
        Player player = new Player(PLAYERS[index][0], PLAYERS[index][1]);
        PackageManager packages = context.getPackageManager();
        try {
            PackageInfo app = packages.getPackageInfo(player.pkg, 0);
            player.installed = true;
            long code = Build.VERSION.SDK_INT >= 28 ? app.getLongVersionCode() : app.versionCode;
            player.version = (app.versionName == null || app.versionName.trim().isEmpty()
                    ? "version name unavailable" : app.versionName) + " (" + code + ")";
            if (app.applicationInfo != null) {
                player.enabled = app.applicationInfo.enabled;
                player.suspended = (app.applicationInfo.flags & ApplicationInfo.FLAG_SUSPENDED) != 0;
            }
        } catch (PackageManager.NameNotFoundException missing) {
            return player;
        } catch (RuntimeException unavailable) {
            player.state = "Android could not read this player's status. Try Refresh.";
            return player;
        }
        player.state = "No launchable activity";
        if (Boolean.FALSE.equals(player.enabled) || player.suspended) return player;
        try {
            Intent launch = packages.getLeanbackLaunchIntentForPackage(player.pkg);
            if (launch == null) launch = packages.getLaunchIntentForPackage(player.pkg);
            if (launch != null && packages.resolveActivity(launch, 0) != null) {
                player.launch = launch;
                player.state = "Launchable";
            }
        } catch (RuntimeException unavailable) {
            player.state = "Launch check unavailable. Try Refresh.";
        }
        return player;
    }

    static String open(Context context, int index, boolean details) {
        Player player = read(context, index);
        if (!player.installed) return player.name + " is not installed or its status is unavailable. Try Refresh.";
        Intent intent = details ? new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + player.pkg)) : player.launch;
        if (intent == null) return player.name + " cannot be opened. Check its enabled state in App info.";
        try {
            context.startActivity(intent);
            return null;
        } catch (RuntimeException unavailable) {
            return details ? "Android could not open App info for " + player.name + "."
                    : player.name + " could not be opened. Try Refresh or App info.";
        }
    }
}
