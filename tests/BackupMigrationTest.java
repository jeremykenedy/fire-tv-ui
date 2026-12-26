package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.os.Environment;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

public final class BackupMigrationTest {
    private static final String NOTICE = "accessibility_consent_shown";
    private static final String REMOTE = "fire_tv_ui_equipment_remote";

    private static void check(boolean value) {
        if (!value) throw new AssertionError("Backup/default settings behavior differed");
    }

    public static void main(String[] args) throws Exception {
        Environment.directory = new java.io.File(args[0]);
        Context.files = new java.io.File(args[0]);
        Context context = new Context();
        context.prefs.values.put(REMOTE, "destination-identity");
        context.prefs.values.put("theme", "old");
        try { BackupStore.checkRestoreFile(false); throw new AssertionError("Missing backup accepted"); }
        catch (java.io.FileNotFoundException expected) { check(!BackupStore.file(false).exists()); }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                .put("display_order", "folder://1,tvinput_name:HDMI 1,tv.player,tv.player")
                .put("app_order", "tv.old")
                .put("folders", new JSONObject().put("1", new JSONObject()
                        .put("apps", new org.json.JSONArray().put("tv.player").put("tv.movies"))).toString()).toString());
        check(BackupStore.layoutApps(true).equals(java.util.Set.of("tv.player", "tv.movies")));
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject().put("app_order", "tv.old").toString());
        check(BackupStore.layoutApps(true).equals(java.util.Set.of("tv.old")));
        check(context.broadcasts.isEmpty() && context.prefs.values.get("theme").equals("old"));
        Files.writeString(BackupStore.file(true).toPath(), "");
        try { BackupStore.checkRestoreFile(true); throw new AssertionError("Empty import accepted"); }
        catch (java.io.IOException expected) { check(expected.getMessage().contains("empty")); }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                .put(REMOTE, "source-identity").put(NOTICE, true).put("theme", "new").toString());
        BackupStore.checkRestoreFile(true);
        check("old".equals(context.prefs.values.get("theme")) && context.broadcasts.isEmpty());
        BackupStore.restore(context, true);
        check("destination-identity".equals(context.prefs.values.get(REMOTE)));
        check("new".equals(context.prefs.values.get("theme")));
        check(!context.prefs.values.containsKey(NOTICE));

        check(context.broadcasts.size() == 1);
        check(context.broadcasts.get(0).action.equals("com.jeremykenedy.firetv.ui.PREFS_CHANGED"));
        check(context.broadcasts.get(0).pkg.equals(context.getPackageName()));
        check(context.valuesAtBroadcast.equals(context.prefs.values));
        context.prefs.values.put(NOTICE, false);
        context.prefs.values.put("fire_tv_ui_preset_undo", "local");
        BackupStore.save(context);
        JSONObject exported = new JSONObject(Files.readString(BackupStore.file(false).toPath()));
        check(!exported.has(NOTICE) && !exported.has("fire_tv_ui_preset_undo"));
        check(!exported.has(REMOTE) && exported.getString("theme").equals("new"));
        context.prefs.values.remove(REMOTE);
        BackupStore.restore(context, true);
        check(!context.prefs.values.containsKey(REMOTE));
        check(Boolean.FALSE.equals(context.prefs.values.get(NOTICE)));
        context.prefs.values.put(REMOTE, "destination-identity");
        context.prefs.values.put("custom_wallpaper_uri", "content://wallpapers/42");
        context.prefs.values.put("apps_per_row", 6);
        context.prefs.values.put("last_refresh", 1234567890123L);
        context.prefs.values.put("alpha", 0.75f);
        context.prefs.values.put("categories", new java.util.HashSet<>(java.util.Arrays.asList("news", "films")));
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                .put("theme", "replacement").put("new_field", "incoming").toString());
        Map<String,Object> before = new HashMap<>(context.prefs.values);
        int notificationsBefore = context.broadcasts.size();
        context.prefs.failures = 1;
        try { BackupStore.restore(context, true); throw new AssertionError("Failed commit accepted"); }
        catch (java.io.IOException expected) {
            check(before.equals(context.prefs.values));
            check(context.broadcasts.size() == notificationsBefore);
        }
        context.prefs.failures = 2;
        try { BackupStore.restore(context, true); throw new AssertionError("Double failure accepted"); }
        catch (java.io.IOException expected) {
            check(expected.getMessage().contains("could not confirm"));
            check(before.equals(context.prefs.values) && context.broadcasts.size() == notificationsBefore);
        }
        context.prefs.failures = 0;
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                .put(REMOTE, "source-identity").put("theme", 123).toString());
        try { BackupStore.restore(context, true); throw new AssertionError("Invalid backup accepted"); }
        catch (org.json.JSONException expected) { check(before.equals(context.prefs.values)); }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject().put(REMOTE, "source-identity").toString());
        try { BackupStore.restore(context, true); throw new AssertionError("Identity-only backup accepted"); }
        catch (org.json.JSONException expected) { check(before.equals(context.prefs.values)); }
        check(context.broadcasts.size() == notificationsBefore);
        Context notificationDenied = new Context();
        notificationDenied.rejectBroadcast = true;
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject().put("theme", "saved").toString());
        BackupStore.restore(notificationDenied, true);
        check(notificationDenied.prefs.values.get("theme").equals("saved"));
        JSONObject visibility = new JSONObject().put("hdmi", new JSONObject()
                .put("customIconUri", "asset:input-icons/xbox-one.png"));
        JSONObject defaults = new JSONObject().put("apps_per_row", 5)
                .put("custom_gradient", "X Pro").put("fire_tv_ui_sleep", 1200000)
                .put("fire_tv_ui_deep_sleep_enabled", false).put("fire_tv_ui_auto_wake", 1)
                .put("fire_tv_ui_home_enabled", true).put("app_visibility", visibility.toString());
        android.content.res.AssetManager.contents.put("simple-setup.json", defaults.toString());
        android.content.res.AssetManager.contents.put("input-icons/xbox-one.png", "bundled-xbox");
        android.content.res.AssetManager.contents.put("input-icons/wii-u.png", "bundled-wii");
        Context upgrade = new Context();
        upgrade.prefs.values.put("fire_tv_ui_home_enabled", false);
        Map<String,Object> upgradeBefore = new HashMap<>(upgrade.prefs.values);
        android.content.pm.PackageManager.info.lastUpdateTime = 2;
        BackupStore.freshSetup(upgrade);
        check(upgradeBefore.equals(upgrade.prefs.values));
        android.content.pm.PackageManager.info.lastUpdateTime = 1;
        Context restored = new Context();
        restored.prefs.values.put("app_order", "tv.two,tv.one");
        Map<String,Object> savedOrder = new HashMap<>(restored.prefs.values);
        BackupStore.freshSetup(restored);
        check(savedOrder.equals(restored.prefs.values));
        Context namedInput = new Context();
        namedInput.prefs.values.put("input_names", new JSONObject().put("tvinput_name:HDMI 1", "Console").toString());
        BackupStore.freshSetup(namedInput);
        check(!namedInput.prefs.values.containsKey("app_visibility"));
        Context fresh = new Context();
        fresh.prefs.values.put(REMOTE, "destination-identity");
        fresh.prefs.values.put("fire_tv_ui_home_enabled", false);
        BackupStore.freshSetup(fresh);
        check(Integer.valueOf(5).equals(fresh.prefs.values.get("apps_per_row")));
        check(fresh.prefs.values.get("fire_tv_ui_sleep").equals(1200000));
        check(fresh.prefs.values.get("fire_tv_ui_deep_sleep_enabled").equals(false));
        check(fresh.prefs.values.get("fire_tv_ui_auto_wake").equals(1));
        check(fresh.prefs.values.get("fire_tv_ui_home_enabled").equals(false));
        check(fresh.prefs.values.get(REMOTE).equals("destination-identity"));
        String icon = new JSONObject((String)fresh.prefs.values.get("app_visibility"))
                .getJSONObject("hdmi").getString("customIconUri");
        check(Files.readString(new java.io.File(java.net.URI.create(icon)).toPath()).equals("bundled-xbox"));
        Map<String,Object> existing = new HashMap<>(fresh.prefs.values);
        fresh.prefs.values.put("apps_per_row", 6);
        existing.put("apps_per_row", 6);
        BackupStore.freshSetup(fresh);
        check(existing.equals(fresh.prefs.values));
        fresh.prefs.values.put(NOTICE, true);
        BackupStore.simpleSetup(fresh);
        check(Boolean.TRUE.equals(fresh.prefs.values.get(NOTICE)));
        check(DeviceSettings.repaired && Integer.valueOf(5).equals(fresh.prefs.values.get("apps_per_row")));
        check(fresh.prefs.values.get(REMOTE).equals("destination-identity"));
        String hidden = new String(new char[64]).replace('\0', 'a');
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                .put("hidden_featured_cards", new org.json.JSONArray().put(hidden)).toString());
        BackupStore.restore(context, true);
        check(((java.util.Set<?>) context.prefs.values.get("hidden_featured_cards")).contains(hidden));
        BackupStore.save(context);
        check(new JSONObject(Files.readString(BackupStore.file(false).toPath()))
                .getJSONArray("hidden_featured_cards").getString(0).equals(hidden));
        String showLabel = hidden + "\nEntire show: Verified series";
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                .put("hidden_featured_series_labels", new org.json.JSONArray().put(showLabel)).toString());
        BackupStore.restore(context, true);
        check(((java.util.Set<?>) context.prefs.values.get("hidden_featured_series_labels")).contains(showLabel));
        BackupStore.save(context);
        check(new JSONObject(Files.readString(BackupStore.file(false).toPath()))
                .getJSONArray("hidden_featured_series_labels").getString(0).equals(showLabel));
        Map<String,Object> hiddenBefore = new HashMap<>(context.prefs.values);
        for (Object bad : new Object[] {"raw-intent", new org.json.JSONArray().put("raw-intent")}) {
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                    .put("hidden_featured_cards", bad).toString());
            try { BackupStore.restore(context, true); throw new AssertionError("Invalid hidden identity accepted"); }
            catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
        }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                .put("hidden_featured_series_labels", new org.json.JSONArray().put("raw-identity\nShow")).toString());
        try { BackupStore.restore(context, true); throw new AssertionError("Invalid show label accepted"); }
        catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
        for (String key : new String[]{"menu_animation", "menu_animation_speed", "menu_animation_intensity", "menu_animation_brightness"}) {
            Object invalid = key.equals("menu_animation") ? "unknown-style" : 6;
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject().put(key, invalid).toString());
            try { BackupStore.restore(context, true); throw new AssertionError("Invalid animation accepted"); }
            catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
        }
        for (String key : new String[]{"menu_overlay", "menu_overlay_speed", "menu_overlay_intensity",
                "menu_overlay_opacity", "reduce_motion", "menu_animation_frozen", "menu_overlay_frozen",
                "menu_background_palette", "menu_overlay_palette"}) {
            Object invalid = key.endsWith("palette") || key.equals("menu_overlay") ? "unknown" : 6;
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject().put(key, invalid).toString());
            try { BackupStore.restore(context, true); throw new AssertionError("Invalid overlay accepted"); }
            catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
        }
        JSONObject layers = new JSONObject().put("menu_animation", "aurora")
                .put("menu_overlay", "hearts_floating").put("menu_overlay_speed", 25)
                .put("menu_overlay_intensity", 75).put("menu_overlay_opacity", 50)
                .put("reduce_motion", true).put("menu_animation_frozen", false).put("menu_overlay_frozen", true)
                .put("menu_background_palette", "").put("menu_overlay_palette", "valentine");
        Files.writeString(BackupStore.file(true).toPath(), layers.toString());
        BackupStore.restore(context, true); BackupStore.save(context);
        JSONObject restoredLayers = new JSONObject(Files.readString(BackupStore.file(false).toPath()));
        for (String key : layers.keySet()) check(layers.get(key).equals(restoredLayers.get(key)));
        for (String id : new String[]{"halloween", "christmas", "winter", "hanukkah", "diwali"}) {
            JSONObject scene = new JSONObject().put("menu_animation", "scene_" + id)
                    .put("menu_overlay", "scene_" + id).put("menu_background_palette", id)
                    .put("menu_overlay_palette", id).put("menu_animation_frozen", true)
                    .put("menu_overlay_frozen", false);
            Files.writeString(BackupStore.file(true).toPath(), scene.toString());
            BackupStore.restore(context, true); BackupStore.save(context);
            JSONObject exportedScene = new JSONObject(Files.readString(BackupStore.file(false).toPath()));
            for (String key : scene.keySet()) check(scene.get(key).equals(exportedScene.get(key)));
        }
        JSONObject animation = new JSONObject().put("menu_animation", "aurora")
                .put("menu_animation_speed", 25).put("menu_animation_intensity", 75)
                .put("menu_animation_brightness", 50);
        Files.writeString(BackupStore.file(true).toPath(), animation.toString());
        BackupStore.restore(context, true);
        check(context.prefs.values.get("menu_animation").equals("aurora"));
        check(context.prefs.values.get("menu_animation_speed").equals(25));
        for (String value : new String[]{"silk", "bokeh", "stars", "embers", "waves", "rain", "orbits", "rays",
                "still_midnight", "still_graphite", "still_forest", "still_plum"}) {
            animation.put("menu_animation", value);
            Files.writeString(BackupStore.file(true).toPath(), animation.toString());
            BackupStore.restore(context, true);
            check(context.prefs.values.get("menu_animation").equals(value));
            BackupStore.save(context);
            check(new JSONObject(Files.readString(BackupStore.file(false).toPath()))
                    .getString("menu_animation").equals(value));
        }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).toString());
        BackupStore.restore(context, true);
        for (int seconds : new int[] {0, 1, 5, 7, 8, 15, 30, 86400}) {
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore)
                    .put("featured_rotation_seconds", seconds).toString());
            BackupStore.restore(context, true);
            BackupStore.save(context);
            String saved = Files.readString(BackupStore.file(false).toPath());
            check(new JSONObject(saved).getInt("featured_rotation_seconds") == seconds);
            context.prefs.values.put("featured_rotation_seconds", 15);
            Files.writeString(BackupStore.file(true).toPath(), saved);
            BackupStore.restore(context, true);
            check(context.prefs.values.get("featured_rotation_seconds").equals(seconds));
            check(FeaturedCardTiming.delay(context.prefs)
                    == (seconds == 0 ? Long.MAX_VALUE : seconds * 1000L));
        }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).toString());
        BackupStore.restore(context, true);
        for (Object invalid : new Object[] {-1, 86401, 3600000, "7", 7.5, true}) {
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject()
                    .put("featured_rotation_seconds", invalid).toString());
            try { BackupStore.restore(context, true); throw new AssertionError("Invalid rotation accepted"); }
            catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
        }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore)
                .put(FeaturedCardSize.SMART, "true").toString());
        try { BackupStore.restore(context, true); throw new AssertionError("Invalid Smart fit accepted"); }
        catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
        for (Object invalid : new Object[]{-1, 21, "5", true}) {
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore)
                    .put(FeaturedCardSize.CROP_LIMIT, invalid).toString());
            try { BackupStore.restore(context, true); throw new AssertionError("Invalid crop limit accepted"); }
            catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
        }
        for (String key : new String[]{"icon_focus_duration_ms", "icon_focus_border_opacity", "icon_focus_border_width"}) {
            int[] choices = key.endsWith("_ms") ? new int[]{120, 180, 300}
                    : key.endsWith("_width") ? new int[]{1, 2, 4, 6} : new int[]{0, 25, 50, 75, 90, 100};
            for (int value : choices) {
                Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).put(key, value).toString());
                BackupStore.restore(context, true);
                check(context.prefs.values.get(key).equals(value));
                BackupStore.save(context);
                check(new JSONObject(Files.readString(BackupStore.file(false).toPath())).getInt(key) == value);
            }
            Map<String,Object> focusBefore = new HashMap<>(context.prefs.values);
            Object[] invalids = key.endsWith("_ms") ? new Object[]{0, 121, 301, "120", 120.5, true}
                    : key.endsWith("_width") ? new Object[]{0, 7, "2", 2.5, false}
                    : new Object[]{-1, 101, "50", 50.5, false};
            for (Object invalid : invalids) {
                Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).put(key, invalid).toString());
                try { BackupStore.restore(context, true); throw new AssertionError("Invalid focus setting accepted"); }
                catch (org.json.JSONException expected) { check(context.prefs.values.equals(focusBefore)); }
            }
        }
        for (String key : new String[]{"icon_focus_growth", "icon_focus_shadow_size"}) {
            for (int value : key.equals("icon_focus_growth") ? new int[]{0,18,30} : new int[]{1,18,28,38}) {
                Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).put(key,value).put("icon_shadow",false).toString());
                BackupStore.restore(context,true);
                check(context.prefs.values.get(key).equals(value));
                check(context.prefs.values.get("icon_shadow").equals(false));
                BackupStore.save(context);
                check(new JSONObject(Files.readString(BackupStore.file(false).toPath())).getInt(key)==value);
            }
            for(Object invalid:new Object[]{-1,39,"18",18.5,true}) {
                Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).put(key,invalid).toString());
                Map<String,Object> beforeInvalid=new HashMap<>(context.prefs.values);
                try { BackupStore.restore(context,true);throw new AssertionError("Invalid focus size accepted"); }
                catch(org.json.JSONException expected){check(beforeInvalid.equals(context.prefs.values));}
            }
        }
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).toString());
        BackupStore.restore(context,true);
        for (String key : new String[] {"wallpaper_clock", "wallpaper_idle_seconds", "panorama_columns", "wall_columns", "home_layout", "menu_transition_style", "app_scroll_direction", "app_max_rows", "launcher_text_percent"}) {
            Object[] good = key.equals("menu_transition_style") ? new Object[] {"default", "none", "fade", "slide"}
                    : key.equals("wallpaper_idle_seconds") ? new Object[] {0, 10, 20, 30, 60, 120, 300}
                    : key.equals("panorama_columns") ? new Object[] {4, 5, 6, 7, 8}
                    : key.equals("wall_columns") ? new Object[] {5, 6, 7, 8, 9, 10}
                    : key.equals("home_layout") ? new Object[] {"classic", "dock", "wall"}
                    : key.equals("app_scroll_direction") ? new Object[] {"vertical", "horizontal"}
                    : key.equals("launcher_text_percent") ? new Object[] {100, 115, 130, 150, 200}
                    : new Object[] {0, 1, 2, 3, 4, 5, 6};
            for (Object value : good) {
                Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).put(key, value).toString());
                BackupStore.restore(context, true);
                check(context.prefs.values.get(key).equals(value));
                BackupStore.save(context);
                check(new JSONObject(Files.readString(BackupStore.file(false).toPath())).get(key).equals(value));
            }
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).toString());
            BackupStore.restore(context, true);
            for (Object bad : new Object[] {"unknown", "1", -1, key.equals("panorama_columns") ? 3 : key.equals("wall_columns") ? 4 : 7, 11, 1.5, true}) {
                Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore)
                        .put("theme", "must-not-be-committed").put(key, bad).toString());
                try { BackupStore.restore(context, true); throw new AssertionError("Invalid layout/motion accepted"); }
                catch (org.json.JSONException expected) { check(hiddenBefore.equals(context.prefs.values)); }
            }
        }
        String feed = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        org.json.JSONArray customTimers = new org.json.JSONArray().put(feed + ":7");
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore)
                .put(FeaturedCardTiming.OVERRIDES, customTimers).toString());
        BackupStore.restore(context, true);
        BackupStore.save(context);
        check(FeaturedCardTiming.seconds(context.prefs, feed) == 7);
        check(new JSONObject(Files.readString(BackupStore.file(false).toPath()))
                .getJSONArray(FeaturedCardTiming.OVERRIDES).getString(0).equals(feed + ":7"));
        Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore).toString());
        BackupStore.restore(context, true);
        for (Object bad : new Object[]{"wrong",
                new org.json.JSONArray().put(feed + ":7").put(feed + ":8"),
                new org.json.JSONArray().put(feed + ":7").put(feed + ":7"),
                new org.json.JSONArray().put(feed + ":86401"),
                new org.json.JSONArray().put(7), new org.json.JSONArray().put("bad:7")}) {
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore)
                    .put("theme", "should-not-commit").put(FeaturedCardTiming.OVERRIDES, bad).toString());
            try {
                BackupStore.restore(context, true);
                throw new AssertionError("Invalid channel timer accepted");
            } catch (org.json.JSONException expected) {
                check(hiddenBefore.equals(context.prefs.values));
            }
        }
        for (int[] pair : new int[][]{{240,135},{320,168},{400,210},{480,252},{600,300}}) {
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject(hiddenBefore)
                    .put(FeaturedCardSize.WIDTH,pair[0]).put(FeaturedCardSize.HEIGHT,pair[1]).toString());
            BackupStore.restore(context,true); BackupStore.save(context);
            JSONObject saved = new JSONObject(Files.readString(BackupStore.file(false).toPath()));
            check(saved.getInt(FeaturedCardSize.WIDTH)==pair[0] && saved.getInt(FeaturedCardSize.HEIGHT)==pair[1]);
        }
        for (Object[] pair : new Object[][]{{240,null},{null,135},{239,135},{600,301},{"400",210},{400,210.5}}) {
            Map<String,Object> beforeSize=new HashMap<>(context.prefs.values);
            Files.writeString(BackupStore.file(true).toPath(), new JSONObject().put("theme","must-not-apply")
                    .put(FeaturedCardSize.WIDTH,pair[0]).put(FeaturedCardSize.HEIGHT,pair[1]).toString());
            try { BackupStore.restore(context,true);throw new AssertionError("Invalid card size accepted"); }
            catch(org.json.JSONException expected){check(beforeSize.equals(context.prefs.values));}
        }
        java.util.Set<String> shared = HomeContentOrderRules.move(java.util.Collections.<String>emptySet(),
                java.util.Arrays.asList(HomeContentOrderRules.column(0), HomeContentOrderRules.column(1)),
                HomeContentOrderRules.column(1), -1);
        JSONObject mixed = new JSONObject().put("mix_widgets_and_cards",true)
                .put(HomeContentOrderRules.SETTING,new org.json.JSONArray(shared));
        Files.writeString(BackupStore.file(true).toPath(),mixed.toString());
        BackupStore.restore(context,true);
        check(Boolean.TRUE.equals(context.prefs.values.get("mix_widgets_and_cards")));
        check(shared.equals(context.prefs.values.get(HomeContentOrderRules.SETTING)));
        Map<String,Object> mixedBefore = new HashMap<>(context.prefs.values);
        mixed.put(HomeContentOrderRules.SETTING,new org.json.JSONArray().put("bad"));
        Files.writeString(BackupStore.file(true).toPath(),mixed.toString());
        try { BackupStore.restore(context,true); throw new AssertionError("Invalid shared order accepted"); }
        catch(org.json.JSONException expected) { check(mixedBefore.equals(context.prefs.values)); }
        String hdmi = "tvinput_name:HDMI 1";
        JSONObject localInput = new JSONObject().put("customIconUri", "file:///room.png").put("hidden", true);
        context.prefs.values.put("input_names", new JSONObject().put(hdmi, "Game room").toString());
        context.prefs.values.put("app_visibility", new JSONObject().put(hdmi, localInput).toString());
        context.prefs.values.put("factory_icon_packages", java.util.Collections.singleton(hdmi));
        context.prefs.values.put("fire_tv_ui_home_enabled", false);
        context.prefs.values.put("fire_tv_ui_keep_adb", false);
        context.prefs.values.put("launcher_text_percent", 130);
        JSONObject layout = new JSONObject().put("apps_per_row", 7)
                .put("input_names", new JSONObject().put(hdmi, "Other room").toString())
                .put("factory_icon_packages", new org.json.JSONArray().put("movie").put("tvinput_name:HDMI 2"))
                .put("app_visibility", new JSONObject().put("movie", new JSONObject().put("hidden", true))
                        .put(hdmi, new JSONObject()).put("tvinput_name:HDMI 2", new JSONObject()).toString())
                .put("launcher_text_percent", 100).put("fire_tv_ui_home_enabled", true)
                .put("fire_tv_ui_keep_adb", true).put("volume_music", 1).put("wifi_on", true);
        Files.writeString(BackupStore.file(true).toPath(), layout.toString());
        BackupStore.restore(context, true, true);
        Map<String, Object> local = context.prefs.values;
        check(Integer.valueOf(7).equals(local.get("apps_per_row")));
        check(Integer.valueOf(130).equals(local.get("launcher_text_percent")));
        check(Boolean.FALSE.equals(local.get("fire_tv_ui_home_enabled")));
        check(Boolean.FALSE.equals(local.get("fire_tv_ui_keep_adb")));
        check(!local.containsKey("volume_music") && !local.containsKey("wifi_on"));
        check(java.util.Set.of("movie", hdmi).equals(local.get("factory_icon_packages")));
        check("Game room".equals(new JSONObject((String) local.get("input_names")).getString(hdmi)));
        JSONObject apps = new JSONObject((String) local.get("app_visibility"));
        check(apps.length() == 2 && apps.getJSONObject("movie").getBoolean("hidden"));
        check("file:///room.png".equals(apps.getJSONObject(hdmi).getString("customIconUri")));
        Map<String, Object> kept = new HashMap<>(local);
        try { BackupStore.applyLayout(context, layout.put("app_visibility","broken").toString());
            throw new AssertionError("Invalid layout applied"); }
        catch (org.json.JSONException expected) { check(kept.equals(local)); }
        System.out.println("Device-local backup migration checks passed.");
    }
}
