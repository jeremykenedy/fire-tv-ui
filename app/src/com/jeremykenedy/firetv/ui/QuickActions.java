package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.provider.Settings;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class QuickActions {
    private static final String HDMI = "hdmi:";

    private enum Page {
        UPDATES("Updates", UpdatesActivity.class),
        SETUPS("Saved setups", SavedSetupsActivity.class),
        BACKGROUNDS("Backgrounds and overlays", MenuBackgroundActivity.class),
        LAYOUT("Layout and focus", UiSettingsActivity.class),
        CARDS("Featured cards", FeaturedCardsActivity.class),
        BUTTONS("Remote buttons", RemoteButtonsActivity.class),
        NETWORK("Network and IP", NetworkSettingsActivity.class),
        HELP("Help", HelpActivity.class);

        final String key;
        final String title;
        final Class<? extends CardActivity> activity;

        Page(String title, Class<? extends CardActivity> activity) {
            this.key = "launcher:" + name();
            this.title = title;
            this.activity = activity;
        }

        static Page find(String key) {
            for (Page page : values()) if (page.key.equals(key)) return page;
            return null;
        }
    }

    private final SharedPreferences prefs;
    private final String id;
    private final Context context;
    private final Map<String, String> settings = new LinkedHashMap<>();

    QuickActions(Context context, String id) {
        this.context = context;
        this.id = id;
        prefs = context.getSharedPreferences("quick_actions", Context.MODE_PRIVATE);
        settings.put(Settings.ACTION_SETTINGS, "TV settings");
        settings.put(Settings.ACTION_WIFI_SETTINGS, "Network settings");
        settings.put(Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth settings");
        settings.put(Settings.ACTION_SOUND_SETTINGS, "Sound settings");
        settings.put(Settings.ACTION_DISPLAY_SETTINGS, "Display settings");
        settings.put(Settings.ACTION_ACCESSIBILITY_SETTINGS, "Accessibility settings");
        settings.put(Settings.ACTION_APPLICATION_SETTINGS, "App settings");
        settings.put(EquipmentDialogRecovery.ACTION, "Equipment Control");
    }

    List<String> selected() {
        String value = prefs.getString(id, "");
        if (value.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(value.split("\n")));
    }

    void save(List<String> actions) {
        prefs.edit().putString(id, TextUtils.join("\n", actions)).apply();
    }

    private boolean physicalPort(TvInputInfo info) {
        return info != null && info.getType() == TvInputInfo.TYPE_HDMI && info.getParentId() == null
                && !info.isHidden(context) && !info.getId().contains("\n");
    }

    private TvInputInfo port(String key) {
        try {
            TvInputManager manager = context.getSystemService(TvInputManager.class);
            if (manager == null) return null;
            TvInputInfo info = manager.getTvInputInfo(key.substring(HDMI.length()));
            return physicalPort(info) ? info : null;
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    List<String> ports() {
        List<String> keys = new ArrayList<>();
        try {
            TvInputManager manager = context.getSystemService(TvInputManager.class);
            if (manager == null) return keys;
            for (TvInputInfo info : manager.getTvInputList()) {
                if (physicalPort(info)) keys.add(HDMI + info.getId());
            }
        } catch (RuntimeException unavailable) {
            keys.clear();
        }
        keys.removeAll(selected());
        java.util.Collections.sort(keys);
        return keys;
    }

    String label(String key) {
        if (key.startsWith(HDMI)) {
            TvInputInfo info = port(key);
            if (info == null) return "HDMI input";
            CharSequence label = info.loadLabel(context);
            String factory = label == null ? "HDMI" : label.toString();
            String name = InputNames.displayName(context, "tvinput_name:" + factory, factory);
            return factory.equals(name) ? name : name + " (" + factory + ")";
        }
        Page page = Page.find(key);
        if (page != null) return page.title;
        if (settings.containsKey(key)) return settings.get(key);
        PackageManager pm = context.getPackageManager();
        try {
            return pm.getApplicationLabel(pm.getApplicationInfo(key, 0)).toString();
        } catch (PackageManager.NameNotFoundException missing) {
            return key;
        }
    }

    boolean open(Activity owner, String key) {
        try {
            Intent intent = resolve(key);
            if (intent != null && key.startsWith(HDMI)) {
                if (TvInputs.openFireTv(owner, key.substring(HDMI.length()))) return true;
                ResolveInfo match = owner.getPackageManager().resolveActivity(intent, PackageManager.MATCH_SYSTEM_ONLY
                        | PackageManager.MATCH_DEFAULT_ONLY);
                if (match == null || match.activityInfo == null || !match.activityInfo.exported) return false;
                intent.setClassName(match.activityInfo.packageName, match.activityInfo.name);
            }
            if (intent == null) return false;
            if (!AppPin.prompt(owner, intent)) owner.startActivity(intent);
            return true;
        } catch (RuntimeException unavailable) {
            // A package can disappear between resolution and launch.
            return false;
        }
    }

    Intent resolve(String key) {
        if (key.startsWith(HDMI)) {
            TvInputInfo info = port(key);
            return info == null ? null : new Intent(Intent.ACTION_VIEW,
                    TvContract.buildChannelUriForPassthroughInput(info.getId()));
        }
        Page page = Page.find(key);
        if (page != null) return new Intent(context, page.activity);
        Intent intent;
        if (EquipmentDialogRecovery.ACTION.equals(key)) intent = EquipmentDialogRecovery.settingsIntent();
        else intent = settings.containsKey(key) ? new Intent(key) : RemoteButtons.launchIntent(context, key);
        if (intent == null) return null;
        ResolveInfo match = context.getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
        ActivityInfo info = match == null ? null : match.activityInfo;
        if (info == null || !info.enabled || !info.exported || info.applicationInfo == null
                || !info.applicationInfo.enabled || context.getPackageName().equals(info.packageName)
                || (info.permission != null && context.checkSelfPermission(info.permission)
                != PackageManager.PERMISSION_GRANTED)) return null;
        return intent;
    }

    List<String> launcherPages() {
        List<String> choices = new ArrayList<>();
        for (Page page : Page.values()) choices.add(page.key);
        choices.removeAll(selected());
        return choices;
    }

    List<String> choices(boolean apps) {
        List<String> choices = new ArrayList<>();
        if (apps) {
            for (String category : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
                Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
                for (ResolveInfo item : context.getPackageManager().queryIntentActivities(query, 0)) {
                    if (item.activityInfo == null) continue;
                    String pkg = item.activityInfo.packageName;
                    if (!choices.contains(pkg) && !settings.containsKey(pkg) && resolve(pkg) != null) choices.add(pkg);
                }
            }
        } else {
            for (String key : settings.keySet()) if (resolve(key) != null) choices.add(key);
        }
        choices.removeAll(selected());
        return choices;
    }
}
