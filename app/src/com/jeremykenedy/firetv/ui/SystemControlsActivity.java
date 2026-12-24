package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class SystemControlsActivity extends CardActivity {
    private static final int VPN = 10;
    private TextView home;
    private TextView defaultHome;
    private TextView homeWarning;
    private TextView updates;
    private TextView appstore;
    private TextView protection;
    private TextView debugging;
    private TextView state;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        title("Startup and protection");
        LinearLayout body = scrollBody();
        boolean fireTv = DeviceSettings.isFireTv(this);
        if (fireTv) {
            state = text("", 16, MUTED);
            state.setPadding(0, 0, 0, dp(12));
            body.addView(state);
        }
        home = button("", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    HomeControl.setEnabled(SystemControlsActivity.this,
                            !HomeControl.wanted(SystemControlsActivity.this), true);
                    ProtectionService.start(SystemControlsActivity.this);
                    refresh();
                } catch (Exception failed) {
                    error(failed);
                }
            }
        });
        protection = button("", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean before = DeviceSettings.prefs(SystemControlsActivity.this).getBoolean(DeviceSettings.PROTECT, false);
                if (!before) {
                    DeviceSettings.capture(SystemControlsActivity.this);
                }
                DeviceSettings.prefs(SystemControlsActivity.this).edit().putBoolean(DeviceSettings.PROTECT, !before).commit();
                ProtectionService.start(SystemControlsActivity.this);
                refresh();
            }
        });
        addButton(body, home);
        addButton(body, protection);
        if (DeviceSettings.hasWifiAdb(this)) {
            debugging = button("", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        DeviceSettings.keepAdb(SystemControlsActivity.this,
                                !DeviceSettings.prefs(SystemControlsActivity.this)
                                        .getBoolean(DeviceSettings.KEEP_ADB, true));
                        ProtectionService.start(SystemControlsActivity.this);
                        refresh();
                    } catch (Exception failed) {
                        error(failed);
                    }
                }
            });
            addButton(body, debugging);
        }
        String help = "Your saved Home choice returns to Fire TV UI and starts it after boot. "
                + "Home stays enabled independently of general protection until you disable it here. "
                + "Protection checks your screensaver and timers locally.";
        if (debugging != null) {
            help += " ADB protection keeps network debugging enabled after restart and if Fire OS changes it. "
                    + "Turning it off allows the TV's debugging switch to change.";
        }
        if (fireTv) {
            addAmazonControls(body);
            help += " Update protection discards traffic only from Amazon update packages. "
                    + "It sends no data to a VPN server. Android allows one active VPN.";
        }
        addButton(body, button("Check startup status", new View.OnClickListener() {
            @Override public void onClick(View view) {
                showStartupStatus();
            }
        }));
        if (!fireTv) {
            addHomeChooser(body);
            if (defaultHome != null) {
                help += " The default Home app is a separate Android setting. Changing it leaves the startup and remote services alone.";
            }
        }
        TextView hint = text(help, 16, MUTED);
        hint.setPadding(0, dp(12), 0, dp(12));
        body.addView(hint);
        home.requestFocus();
    }

    private void addHomeChooser(LinearLayout body) {
        Intent settings = new Intent(Settings.ACTION_HOME_SETTINGS);
        ResolveInfo handler = getPackageManager().resolveActivity(settings,
                PackageManager.MATCH_SYSTEM_ONLY | PackageManager.MATCH_DEFAULT_ONLY);
        if (handler == null || handler.activityInfo == null || !handler.activityInfo.exported) return;
        settings.setPackage(handler.activityInfo.packageName);
        defaultHome = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
                try {
                    startActivity(settings);
                } catch (ActivityNotFoundException | SecurityException unavailable) {
                    error(new IllegalStateException("This TV could not open its default Home app settings."));
                }
            }
        });
        addButton(body, defaultHome);
        homeWarning = text("", 16, MUTED);
        body.addView(homeWarning);
    }

    private void refreshDefaultHome() {
        PackageManager manager = getPackageManager();
        Intent homeIntent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ResolveInfo current = manager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY);
        boolean known = current != null && current.activityInfo != null
                && !"android".equals(current.activityInfo.packageName);
        homeWarning.setVisibility(View.GONE);
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager roles = getSystemService(RoleManager.class);
            if (roles != null && roles.isRoleHeld(RoleManager.ROLE_HOME)) {
                defaultHome.setText("Default Home app: Fire TV UI");
                if (known && !getPackageName().equals(current.activityInfo.packageName)) {
                    homeWarning.setText("Android still routes Home to "
                            + current.activityInfo.applicationInfo.loadLabel(manager) + ". Check startup status for help.");
                    homeWarning.setVisibility(View.VISIBLE);
                }
                return;
            }
        }
        defaultHome.setText(known ? "Default Home app: " + current.activityInfo.applicationInfo.loadLabel(manager)
                : "Choose default Home app");
    }

    private void showStartupStatus() {
        AlertDialog.Builder report = new AlertDialog.Builder(this).setTitle("Startup status")
                .setMessage(HomeControl.startupStatus(this))
                .setNegativeButton("Back", null)
                .setPositiveButton("Open Accessibility", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                        } catch (ActivityNotFoundException | SecurityException unavailable) {
                            error(new IllegalStateException("Open Accessibility in the TV settings."));
                        }
                    }
                });
        if (HomeControl.canRepair(this)) {
            report.setNeutralButton("Repair Home", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) {
                    confirmHomeRepair();
                }
            });
        }
        report.show();
    }

    private void confirmHomeRepair() {
        new AlertDialog.Builder(this)
                .setTitle("Repair Home?")
                .setMessage("Reconnect the Fire TV UI Home and remote services. Your saved Home choices stay the same.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reconnect", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        repairHome();
                    }
                }).show();
    }

    private void repairHome() {
        try {
            if (!HomeControl.canRepair(this)) {
                showStartupStatus();
                return;
            }
            HomeControl.rebind(this);
            refresh();
            new AlertDialog.Builder(this)
                    .setTitle("Home services enabled")
                    .setMessage("Press Home to check that Fire TV UI opens.")
                    .setPositiveButton("Done", null)
                    .show();
        } catch (RuntimeException failed) {
            error(new IllegalStateException("Could not reconnect Home. Check both Fire TV UI services in Accessibility."));
        }
    }

    private void addAmazonControls(LinearLayout body) {
        updates = button("", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (DeviceSettings.prefs(SystemControlsActivity.this)
                        .getBoolean(ProtectionService.BLOCK_UPDATES, false)) {
                    block(false);
                } else {
                    enableBlocker();
                }
            }
        });
        appstore = button("", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean before = DeviceSettings.prefs(SystemControlsActivity.this)
                        .getBoolean(ProtectionService.BLOCK_APPSTORE, false);
                if (before) {
                    appstore(false);
                } else {
                    new AlertDialog.Builder(SystemControlsActivity.this).setTitle("Block Appstore auto-updates?")
                            .setMessage("This blocks Amazon Appstore traffic, including manual downloads. "
                                    + "Turn it off when you want to use the Appstore. Streaming, weather, "
                                    + "and screensaver downloads in Fire TV UI remain available.")
                            .setNegativeButton("Cancel", null).setPositiveButton("Block", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    appstore(true);
                                }
                            }).show();
                }
            }
        });
        addButton(body, updates);
        addButton(body, appstore);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        if (defaultHome != null) refreshDefaultHome();
        home.setText(HomeControl.wanted(this) ? "Disable Fire TV UI as startup and Home app"
                : "Enable Fire TV UI as startup and Home app");
        protection.setText("Protect screensaver and other settings: "
                + (DeviceSettings.prefs(this).getBoolean(DeviceSettings.PROTECT, false) ? "On" : "Off"));
        if (state != null) {
            boolean blocked = DeviceSettings.prefs(this).getBoolean(ProtectionService.BLOCK_UPDATES, false);
            updates.setText("Block Amazon system auto-updates: "
                    + (ProtectionService.updatesBlocked() ? "On" : blocked ? "Waiting for permission" : "Off"));
            appstore.setText("Include Amazon Appstore updates: "
                    + (DeviceSettings.prefs(this).getBoolean(ProtectionService.BLOCK_APPSTORE, false) ? "On" : "Off"));
            state.setText(ProtectionService.status());
        }
        if (debugging != null) {
            debugging.setText("Keep ADB debugging enabled: "
                    + (DeviceSettings.prefs(this).getBoolean(DeviceSettings.KEEP_ADB, true) ? "On" : "Off"));
        }
    }

    private void enableBlocker() {
        String always = Settings.Secure.getString(getContentResolver(), "always_on_vpn_app");
        if (always != null && !always.isEmpty() && !"null".equals(always) && !getPackageName().equals(always)) {
            error(new IllegalStateException("Another app is the TV's always-on VPN. Change that VPN setting before enabling update protection."));
            return;
        }
        Intent permission = VpnService.prepare(this);
        if (permission != null) {
            startActivityForResult(permission, VPN);
        } else {
            block(true);
        }
    }

    private void block(boolean enabled) {
        DeviceSettings.prefs(this).edit().putBoolean(ProtectionService.BLOCK_UPDATES, enabled).commit();
        if (DeviceSettings.canWrite(this)) {
            String always = Settings.Secure.getString(getContentResolver(), "always_on_vpn_app");
            if (enabled || getPackageName().equals(always)) {
                Settings.Secure.putString(getContentResolver(), "always_on_vpn_app", enabled ? getPackageName() : null);
                Settings.Secure.putInt(getContentResolver(), "always_on_vpn_lockdown", 0);
            }
        }
        ProtectionService.start(this);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                refresh();
            }
        }, 400);
    }

    private void appstore(boolean enabled) {
        DeviceSettings.prefs(this).edit().putBoolean(ProtectionService.BLOCK_APPSTORE, enabled).commit();
        if (DeviceSettings.prefs(this).getBoolean(ProtectionService.BLOCK_UPDATES, false)) {
            ProtectionService.start(this);
        }
        refresh();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == VPN && result == RESULT_OK) {
            block(true);
        }
    }
}
