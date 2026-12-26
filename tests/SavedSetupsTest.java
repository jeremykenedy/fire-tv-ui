package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.net.Uri;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.nio.file.Files;
import java.util.*;

public class SavedSetupsTest {
    private static int checks;
    private static void check(boolean value, String label) {checks++; if (!value) throw new AssertionError(label);}
    private interface Work {void run() throws Exception;}
    private static void rejects(Work work, String label) throws Exception {
        checks++; try {work.run();} catch (Exception expected) {return;} throw new AssertionError(label);
    }
    private static void portablePictures(File folder) throws Exception {
        Context context = new Context(folder);
        BackupStore.folder = folder;
        File source = new File(folder, "source.png");
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(12, 9, 1), "png", source);
        byte[] original = Files.readAllBytes(source.toPath());
        String uri = Uri.fromFile(source).toString();
        context.prefs.values.put("custom_wallpaper_uri", uri);
        context.prefs.values.put("app_visibility", new JSONObject()
                .put("movie", new JSONObject().put("customIconUri", uri)).toString());
        ImageBackup archive = new ImageBackup(context);
        check(archive.save() == 1, "Deduplicate a shared picture");
        Files.delete(source.toPath());
        rejects(archive::save, "Missing source must preserve previous archive");
        context.prefs.values.clear();
        archive.restore(false);
        Map<String, ?> restored = context.prefs.getAll();
        String wallpaper = (String) restored.get("custom_wallpaper_uri");
        String icon = new JSONObject((String) restored.get("app_visibility"))
                .getJSONObject("movie").getString("customIconUri");
        check(icon.equals(wallpaper) && !uri.equals(icon) && Arrays.equals(original,
                Files.readAllBytes(new File(Uri.parse(icon).getPath()).toPath())), "Restore private copy");
        File zip = new File(folder, ImageBackup.NAME);
        try (java.util.zip.ZipOutputStream out = new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(zip))) {
            out.putNextEntry(new java.util.zip.ZipEntry("settings.json"));
            out.write(new JSONObject().put("custom_wallpaper_uri", "images/1").toString().getBytes());
            out.putNextEntry(new java.util.zip.ZipEntry("images/0"));
            out.write(original);
        }
        rejects(() -> archive.restore(false), "Reject missing referenced image");
        check(restored.equals(context.prefs.getAll())
                && new File(folder, "saved-setups").list().length == 1, "Failed import leaves no partial files");
    }

    public static void main(String[] args) throws Exception {
        portablePictures(new File(args[0], "pictures"));
        Context c = new Context(new File(args[0], "data"));
        c.prefs.values.put("icon_focus_growth", 30);
        c.prefs.values.put("icon_focus_shadow_size", 38);
        c.prefs.values.put("icon_shadow", false);
        c.prefs.values.put("icon_focus_duration_ms", 300);
        c.prefs.values.put("icon_focus_border_opacity", 0);
        c.prefs.values.put("icon_focus_border_width", 5);
        c.prefs.values.put("apps_per_row", 7);
        c.prefs.values.put("mix_widgets_and_cards", true);
        Set<String> sharedOrder = HomeContentOrderRules.move(java.util.Collections.<String>emptySet(),
                Arrays.asList(HomeContentOrderRules.column(0), HomeContentOrderRules.column(1)),
                HomeContentOrderRules.column(1), -1);
        c.prefs.values.put(HomeContentOrderRules.SETTING, sharedOrder);
        c.prefs.values.put("input_names", "{\"tvinput_name:HDMI 1\":\"Sony Receiver\"}");
        c.prefs.values.put("factory_icon_packages", new LinkedHashSet<>(Arrays.asList("app.one")));
        c.prefs.values.put("menu_overlay", "snow");
        c.prefs.values.put("menu_overlay_frozen", false);
        c.prefs.values.put("color_widget_bg_color_argb", 123);
        c.prefs.values.put("featured_feed_rotation_seconds", new LinkedHashSet<>(Arrays.asList(repeat('a',64)+":0",repeat('b',64)+":300")));
        String showLabel = repeat('a', 64) + "\nEntire show: Verified series";
        c.prefs.values.put("hidden_featured_series_labels", new LinkedHashSet<>(Arrays.asList(showLabel)));
        c.prefs.values.put("fire_tv_ui_sleep", 1200000);
        c.prefs.values.put("fire_tv_ui_equipment_remote", "device-local");
        c.prefs.values.put("access_token", "local-secret");
        c.prefs.values.put("folder_lock_pin", "local-pin");
        Map<String, Object> original = new HashMap<>(c.prefs.values);
        for (String id : new String[]{"halloween", "christmas", "winter", "hanukkah", "diwali"}) {
            c.prefs.values.put("menu_animation", "scene_" + id);
            c.prefs.values.put("menu_overlay", "scene_" + id);
            c.prefs.values.put("menu_background_palette", id);
            c.prefs.values.put("menu_overlay_palette", id);
            c.prefs.values.put("menu_overlay_frozen", true);
            Map<String, Object> scene = SavedSetupSettings.validate(SavedSetupSettings.capture(c.prefs.getAll()));
            check(scene.get("menu_animation").equals("scene_" + id)
                    && scene.get("menu_overlay").equals("scene_" + id)
                    && scene.get("menu_overlay_frozen").equals(true), "Scene layers and Still preserved");
            check(scene.get("factory_icon_packages").equals(original.get("factory_icon_packages"))
                    && scene.get("apps_per_row").equals(7), "Scene capture keeps owner icons and layout");
        }
        c.prefs.values.clear(); c.prefs.values.putAll(original);
        JSONObject capture = SavedSetupSettings.capture(c.prefs.getAll());
        Map<String,Object> saved = SavedSetupSettings.validate(capture);
        check(saved.get("apps_per_row").equals(7), "typed integer");
        check(Boolean.TRUE.equals(saved.get("mix_widgets_and_cards")) && sharedOrder.equals(saved.get(HomeContentOrderRules.SETTING)), "shared mode and typed order round trip");
        JSONObject malformedShared = new JSONObject(capture.toString());
        malformedShared.getJSONObject("values").put(HomeContentOrderRules.SETTING, new JSONArray().put("invalid"));
        rejects(() -> SavedSetupSettings.validate(malformedShared), "invalid shared order rejected");
        check(saved.get("icon_focus_growth").equals(30) && saved.get("icon_focus_shadow_size").equals(38)
                && saved.get("icon_shadow").equals(false), "focus size and explicit shadow Off round trip");
        for (String key : new String[]{"icon_focus_growth", "icon_focus_shadow_size"}) {
            for (Object invalid : new Object[]{-1, 39, "18", 18.5, true}) {
                JSONObject malformed = new JSONObject(capture.toString());
                malformed.getJSONObject("values").put(key, invalid);
                rejects(() -> SavedSetupSettings.validate(malformed), "invalid focus size rejected");
            }
        }
        check(saved.get("icon_focus_border_width").equals(5), "focus border width round trip");
        check(saved.get("icon_focus_duration_ms").equals(300) && saved.get("icon_focus_border_opacity").equals(0), "focus speed and border Off round trip");
        for (String key : new String[]{"icon_focus_duration_ms", "icon_focus_border_opacity", "icon_focus_border_width"}) {
            Object[] invalids = key.endsWith("_ms") ? new Object[]{0, 121, 301, "120", 120.5, true}
                    : key.endsWith("_width") ? new Object[]{0, 7, "2", 2.5, false}
                    : new Object[]{-1, 101, "50", 50.5, false};
            for (Object invalid : invalids) {
                JSONObject malformed = new JSONObject(capture.toString());
                malformed.getJSONObject("values").put(key, invalid);
                rejects(() -> SavedSetupSettings.validate(malformed), "invalid focus motion setting rejected");
            }
        }
        check(((String)saved.get("input_names")).contains("Sony Receiver"), "input names saved");
        check(((Set<?>)saved.get("factory_icon_packages")).contains("app.one"), "factory icon choice saved");
        check(saved.get("menu_overlay_frozen").equals(false), "typed boolean");
        check(saved.get("featured_feed_rotation_seconds") instanceof Set, "typed set");
        check(((Set<?>) saved.get("hidden_featured_series_labels")).contains(showLabel), "hidden show label round trip");
        JSONObject badShow = new JSONObject(capture.toString());
        badShow.getJSONObject("values").put("hidden_featured_series_labels", new JSONArray().put("bad\nShow"));
        rejects(() -> SavedSetupSettings.validate(badShow), "invalid show label rejected");
        check(saved.containsKey("menu_animation") && saved.get("menu_animation")==null, "absent settings recorded");
        check(!saved.containsKey("fire_tv_ui_sleep") && !saved.containsKey("access_token") && !saved.containsKey("folder_lock_pin"), "operational and secret exclusions");
        c.prefs.values.put("menu_animation", "aurora");
        c.prefs.values.put("color_later", 456);
        SavedSetupSettings.apply(c.prefs, SavedSetupSettings.toApply(capture,c.prefs.getAll(),true));
        check(!c.prefs.values.containsKey("menu_animation") && !c.prefs.values.containsKey("color_later"), "restore absence and custom colors");
        check(c.prefs.values.get("access_token").equals("local-secret") && c.prefs.values.get("fire_tv_ui_sleep").equals(1200000), "restore preserves account and device");
        JSONObject bad = new JSONObject(capture.toString());
        bad.getJSONObject("values").put("apps_per_row", "7");
        rejects(()->SavedSetupSettings.validate(bad),"wrong type");
        JSONObject unsafe = new JSONObject().put("keys",new JSONArray(Arrays.asList("fire_tv_ui_sleep"))).put("values",new JSONObject().put("fire_tv_ui_sleep",0));
        rejects(()->SavedSetupSettings.validate(unsafe),"unsafe key");
        JSONObject timers = new JSONObject(capture.toString());
        timers.getJSONObject("values").put("featured_feed_rotation_seconds",new JSONArray(Arrays.asList(repeat('a',64)+":0",repeat('a',64)+":5")));
        rejects(()->SavedSetupSettings.validate(timers),"conflicting timer feeds");
        Map<String,Object> before = new LinkedHashMap<>(c.prefs.values);
        c.prefs.failures=1;
        rejects(()->SavedSetupSettings.apply(c.prefs,Collections.singletonMap("apps_per_row",3)),"failed preference commit");
        check(c.prefs.values.equals(before),"failed preference commit rolls back memory");
        File source = new File(args[0],"wallpaper.png"); Files.write(source.toPath(),new byte[]{1,2,3,4});
        c.prefs.values.put("mode","customi");
        c.prefs.values.put("custom_wallpaper_uri",Uri.fromFile(source).toString());
        c.prefs.values.put("icon_pack_package","builtin:holiday:winter");
        c.prefs.values.put("app_visibility",new JSONObject().put("app.one",new JSONObject().put("hidden",true).put("customIconUri",Uri.fromFile(source).toString())).toString());
        SavedSetupStore store = new SavedSetupStore(c);
        String id=store.save("Winter night",null);
        check(store.list().size()==1,"save lists setup");
        JSONObject stored=store.list().get(0).getJSONObject("settings").getJSONObject("values");
        File copy=new File(Uri.parse(stored.getString("custom_wallpaper_uri")).getPath());
        check(copy.exists() && !copy.equals(source),"custom wallpaper privately copied");
        check(new JSONObject(stored.getString("app_visibility")).getJSONObject("app.one").getString("customIconUri").equals(Uri.fromFile(copy).toString()),"shared icon deduplicated");
        Files.delete(source.toPath());
        c.prefs.values.put("apps_per_row",3);
        File blur=new File(c.files,"wallpaper_blur.jpg");Files.write(blur.toPath(),new byte[]{6,6,6});
        store.apply(id,true);
        check(!blur.exists(),"switching wallpaper invalidates old blur cache");
        check(c.prefs.values.get("apps_per_row").equals(7),"apply restores layout");
        check(c.prefs.values.get("custom_wallpaper_uri").equals(Uri.fromFile(copy).toString()),"apply survives original image deletion");
        c.prefs.values.put("icon_pack_package","other-pack");
        c.prefs.values.put("factory_icon_packages", new LinkedHashSet<>(Arrays.asList("app.two")));
        c.prefs.values.put("app_visibility",new JSONObject().put("app.one",new JSONObject().put("hidden",false).put("customIconUri","asset:local.png")).toString());
        store.apply(id,false);
        check(c.prefs.values.get("icon_pack_package").equals("other-pack"),"optional icons preserves pack");
        check(((Set<?>)c.prefs.values.get("factory_icon_packages")).contains("app.two"),"optional icons preserves factory choices");
        JSONObject app=new JSONObject((String)c.prefs.values.get("app_visibility")).getJSONObject("app.one");
        check(app.getBoolean("hidden") && app.getString("customIconUri").equals("asset:local.png"),"optional icons preserves custom icon but restores visibility");
        c.prefs.values.put("app_visibility",new JSONObject().put("app.one",new JSONObject().put("customIconUri",Uri.fromFile(new File(args[0],"stale-icon.png")).toString())).toString());
        store.apply(id,false);
        check(new JSONObject((String)c.prefs.values.get("app_visibility")).getJSONObject("app.one").getString("customIconUri").endsWith("stale-icon.png"),"preserved missing icon does not block appearance restore");
        c.prefs.values.put("app_visibility",new JSONObject().put("app.one",new JSONObject().put("hidden",true).put("customIconUri","asset:local.png")).toString());
        rejects(()->store.save(" winter NIGHT ",null),"duplicate names case insensitive");
        rejects(()->store.save(" ",null),"blank name");
        AtomicFile.failNext=true;
        rejects(()->store.rename(id,"Changed"),"failed atomic write");
        check(store.list().get(0).getString("name").equals("Winter night"),"failed write keeps previous record");
        File secondImage=new File(args[0],"second.png");Files.write(secondImage.toPath(),new byte[]{9,8,7});
        c.prefs.values.put("custom_wallpaper_uri",Uri.fromFile(secondImage).toString());
        AtomicFile.failNext=true;
        rejects(()->store.save("Failed save",null),"failed save after image copy");
        check(store.list().size()==1 && new File(c.files,"saved-setups").listFiles((dir,name)->name.endsWith(".image")).length==1,"failed save cleans copied images and preserves registry");
        c.prefs.values.put("custom_wallpaper_uri",Uri.fromFile(copy).toString());
        String imageUri=Uri.fromFile(copy).toString();
        c.prefs.values.put("custom_wallpaper_uri",Uri.fromFile(new File(args[0],"missing.png")).toString());
        rejects(()->store.save("Missing image",null),"missing image rejects complete save");
        check(store.list().size()==1,"missing image does not add partial setup");
        c.prefs.values.put("custom_wallpaper_uri",imageUri);
        final SavedSetupStore other=new SavedSetupStore(c);
        final List<Throwable> failures=Collections.synchronizedList(new ArrayList<Throwable>());
        Thread first=new Thread(()->{try{store.save("Concurrent one",null);}catch(Throwable failure){failures.add(failure);}});
        Thread second=new Thread(()->{try{other.save("Concurrent two",null);}catch(Throwable failure){failures.add(failure);}});
        first.start();second.start();first.join();second.join();
        check(failures.isEmpty() && store.list().size()==3,"multiple store instances serialize registry changes");
        for(JSONObject entry:store.list())if(!entry.getString("id").equals(id))store.delete(entry.getString("id"));
        store.rename(id,"Quiet evening");
        check(store.list().get(0).getString("name").equals("Quiet evening"),"rename");
        c.prefs.values.put("apps_per_row",9);store.save("Quiet evening",id);store.apply(id,true);
        check(c.prefs.values.get("apps_per_row").equals(9) && store.list().size()==1,"update replaces same setup");
        store.delete(id);
        check(store.list().isEmpty() && copy.exists(),"delete preserves image used by current setup");
        c.prefs.values.remove("custom_wallpaper_uri");c.prefs.values.remove("app_visibility");
        String next=store.save("No images",null);
        check(!copy.exists(),"unused private images pruned");
        for(int i=1;i<24;i++)store.save("Setup "+i,null);
        rejects(()->store.save("Beyond limit",null),"bounded setup count");
        check(store.list().size()==24,"limit does not modify registry");
        Map<String,Object> unchanged=new LinkedHashMap<>(c.prefs.values);
        File registry=new File(c.files,"saved-setups/setups.json");
        Files.write(registry.toPath(),"{broken".getBytes("UTF-8"));
        rejects(()->store.apply(next,true),"corrupt registry fails before apply");
        check(c.prefs.values.equals(unchanged),"invalid snapshot leaves all preferences unchanged");
        Context sizes = new Context(new File(args[0], "card-size-data"));
        sizes.prefs.values.put("widgets_config", "independent");
        sizes.prefs.values.put(FeaturedCardSize.SMART, true);
        sizes.prefs.values.put(FeaturedCardSize.CROP_LIMIT, 20);
        sizes.prefs.values.put(FeaturedCardSize.WIDGET_GAP, 24);
        sizes.prefs.values.put(FeaturedCardSize.WIDTH, 600);
        sizes.prefs.values.put(FeaturedCardSize.HEIGHT, 300);
        SavedSetupStore sizeStore = new SavedSetupStore(sizes);
        String large = sizeStore.save("Large cards", null);
        sizes.prefs.values.remove(FeaturedCardSize.WIDTH);sizes.prefs.values.remove(FeaturedCardSize.HEIGHT);
        sizes.prefs.values.remove(FeaturedCardSize.CROP_LIMIT);
        sizes.prefs.values.remove(FeaturedCardSize.WIDGET_GAP);
        String defaultCards = sizeStore.save("Default cards", null);
        sizeStore.apply(large, true);
        check(Integer.valueOf(20).equals(sizes.prefs.values.get(FeaturedCardSize.CROP_LIMIT)), "setup restores crop limit");
        JSONObject legacySmart = new JSONObject().put("keys", new JSONArray().put(FeaturedCardSize.SMART))
                .put("values", new JSONObject().put(FeaturedCardSize.SMART, true));
        SavedSetupSettings.apply(sizes.prefs, SavedSetupSettings.toApply(legacySmart, sizes.prefs.getAll(), true));
        check(!sizes.prefs.values.containsKey(FeaturedCardSize.CROP_LIMIT), "older Smart fit setups use ten percent");
        check(Integer.valueOf(24).equals(sizes.prefs.values.get(FeaturedCardSize.WIDGET_GAP)), "setup restores wide widget spacing");
        check(sizes.prefs.values.get(FeaturedCardSize.WIDTH).equals(600) && sizes.prefs.values.get(FeaturedCardSize.HEIGHT).equals(300), "setup restores paired custom size");
        JSONObject older = new JSONObject().put("keys", new JSONArray().put("apps_per_row"))
                .put("values", new JSONObject().put("apps_per_row", 7));
        check(SavedSetupSettings.grid(older).equals(Collections.singletonMap("apps_per_row", 7)),
                "older grid leaves absent direction, layout and row limit alone");
        older.getJSONObject("values").put("apps_per_row", 999);
        rejects(() -> SavedSetupSettings.grid(older), "invalid column count");
        older.getJSONObject("values").put("apps_per_row", 7);
        SavedSetupSettings.apply(sizes.prefs, SavedSetupSettings.toApply(older, sizes.prefs.getAll(), true));
        check(Integer.valueOf(7).equals(sizes.prefs.values.get("apps_per_row"))
                && Integer.valueOf(600).equals(sizes.prefs.values.get(FeaturedCardSize.WIDTH))
                && Integer.valueOf(300).equals(sizes.prefs.values.get(FeaturedCardSize.HEIGHT)),
                "older layouts must preserve card dimensions they never recorded");
        sizeStore.apply(defaultCards, true);
        check(!sizes.prefs.values.containsKey(FeaturedCardSize.WIDTH) && !sizes.prefs.values.containsKey(FeaturedCardSize.HEIGHT), "default setup removes both dimensions");
        check(sizes.prefs.values.get("widgets_config").equals("independent"), "card sizing does not alter widgets");
        for (Object[] pair : new Object[][]{{240,null},{null,135},{239,135},{600,301},{"400",210}}) {
            JSONObject badSize = new JSONObject().put("keys", new org.json.JSONArray().put("mode").put(FeaturedCardSize.WIDTH).put(FeaturedCardSize.HEIGHT))
                    .put("values", new JSONObject().put("mode","custom").put(FeaturedCardSize.WIDTH,pair[0]).put(FeaturedCardSize.HEIGHT,pair[1]));
            Map<String,Object> beforeSize = new LinkedHashMap<>(sizes.prefs.values);
            rejects(() -> SavedSetupSettings.apply(sizes.prefs, SavedSetupSettings.toApply(badSize, sizes.prefs.values, true)), "malformed card size pair");
            check(beforeSize.equals(sizes.prefs.values), "malformed setup cannot partially apply");
        }
        inactiveWallpapers(new File(args[0], "inactive-wallpaper-data"));
        homeGrid(new File(args[0], "home-grid-data"));
        videoReferences(new File(args[0], "video-data"));
        System.out.println("Saved setups: "+checks+" checks passed");
    }
    private static void inactiveWallpapers(File directory) throws Exception {
        Context c = new Context(directory);
        SavedSetupStore store = new SavedSetupStore(c);
        String missing = Uri.fromFile(new File(directory, "missing.png")).toString();
        for (String mode : new String[]{"light", "dark", "custom"}) {
            c.prefs.values.put("mode", mode);
            c.prefs.values.put("custom_wallpaper_uri", missing);
            c.prefs.values.put("apps_per_row", 7);
            Map<String, Object> before = new LinkedHashMap<>(c.prefs.values);
            String id = store.save(mode + " with inactive image", null);
            check(c.prefs.values.equals(before), "saving inactive image history does not change current settings");
            JSONObject values = store.list().get(store.list().size()-1).getJSONObject("settings").getJSONObject("values");
            check(values.getString("custom_wallpaper_uri").equals(missing), "inactive stale URI is kept exactly");
            c.prefs.values.put("apps_per_row", 3);
            store.apply(id, true);
            check(c.prefs.values.get("apps_per_row").equals(7) && c.prefs.values.get("mode").equals(mode)
                    && c.prefs.values.get("custom_wallpaper_uri").equals(missing), "inactive missing image does not block setup apply");
        }
        for (String mode : new String[]{"customi", "customu", "custom_multi", "subreddit"}) {
            c.prefs.values.put("mode", mode);
            Map<String, Object> before = new LinkedHashMap<>(c.prefs.values);
            int count = store.list().size();
            rejects(() -> store.save("Missing active " + mode, null), "active missing image remains rejected");
            check(c.prefs.values.equals(before) && store.list().size()==count, "failed active image save is atomic");
        }
        File source = new File(directory, "active.png");
        Files.write(source.toPath(), new byte[]{1,2,3});
        c.prefs.values.put("mode", "customi");
        c.prefs.values.put("custom_wallpaper_uri", Uri.fromFile(source).toString());
        String active = store.save("Active image", null);
        JSONObject activeValues = store.list().get(store.list().size()-1).getJSONObject("settings").getJSONObject("values");
        File copy = new File(Uri.parse(activeValues.getString("custom_wallpaper_uri")).getPath());
        Files.delete(copy.toPath());
        c.prefs.values.put("mode", "light");
        c.prefs.values.put("apps_per_row", 3);
        File blur = new File(directory, "wallpaper_blur.jpg");Files.write(blur.toPath(),new byte[]{8,9});
        Map<String, Object> before = new LinkedHashMap<>(c.prefs.values);
        rejects(() -> store.apply(active, true), "active saved image missing rejects apply");
        check(c.prefs.values.equals(before) && Arrays.equals(Files.readAllBytes(blur.toPath()), new byte[]{8,9}), "failed active image apply preserves settings and cache");
        File dormant = new File(directory, "saved-setups/dormant.image");Files.write(dormant.toPath(),new byte[]{4,5});
        c.prefs.values.put("custom_wallpaper_uri", Uri.fromFile(dormant).toString());
        String old = store.save("Dormant saved image", null);
        c.prefs.values.remove("custom_wallpaper_uri");store.save("Different layout", null);
        check(dormant.exists(), "pruning preserves an inactive saved asset referenced by an older setup");
        Files.delete(dormant.toPath());store.apply(old, true);
        check(c.prefs.values.get("custom_wallpaper_uri").equals(Uri.fromFile(dormant).toString()), "older inactive missing asset remains restorable without rewriting its URI");
        c.prefs.values.put("app_visibility", new JSONObject().put("app.one",new JSONObject().put("customIconUri",missing)).toString());
        rejects(() -> store.save("Missing icon",null), "inactive wallpaper does not bypass custom icon validation");
    }

    private static void homeGrid(File directory) throws Exception {
        Context c = new Context(directory);
        SavedSetupStore store = new SavedSetupStore(c);
        c.prefs.values.put("widgets_config", "saved widgets");
        c.prefs.values.put("app_order", "saved apps");
        c.prefs.values.put("home_layout", "dock");
        c.prefs.values.put("panorama_columns", 8);
        String dock = store.save("Panorama", null);
        Map<String, Object> dockGrid = SavedSetupSettings.grid(store.list().get(0).getJSONObject("settings"));
        c.prefs.values.put("panorama_columns", 4);
        c.prefs.values.put("home_layout", "classic");
        c.prefs.values.put("apps_per_row", 8);
        c.prefs.values.put("app_scroll_direction", "horizontal");
        c.prefs.values.put("app_max_rows", 3);
        String grid = store.save("Three rows", null);
        c.prefs.values.put("app_order", "reordered");
        c.prefs.values.put("widgets_config", "updated widgets");
        Map<String, Object> gridExpected = new LinkedHashMap<>(c.prefs.values);
        store.applyGrid(dock, dockGrid);
        gridExpected.put("panorama_columns", 8);
        gridExpected.put("home_layout", "dock");
        check(c.prefs.values.equals(gridExpected), "Panorama preserves Classic grid and current settings");
        Map<String, Object> preview = SavedSetupSettings.grid(store.list().stream()
                .filter(item -> grid.equals(item.optString("id"))).findFirst().get().getJSONObject("settings"));
        rejects(() -> store.applyGrid(dock, preview), "grid must still match preview");
        check(c.prefs.values.equals(gridExpected), "stale preview leaves preferences alone");
        c.prefs.values.remove("app_max_rows");
        c.prefs.values.put("apps_per_row", 4);
        c.prefs.values.remove("app_scroll_direction");
        gridExpected.put("home_layout", "classic");
        store.applyGrid(grid, preview);
        check(c.prefs.values.equals(gridExpected), "Classic restores grid only");
        c.prefs.values.put("home_layout", "wall");
        c.prefs.values.put("wall_columns", 10);
        String wall = store.save("Dense", null);
        c.prefs.values.put("home_layout", "dock");
        c.prefs.values.put("panorama_columns", 6);
        c.prefs.values.remove("wall_columns");
        store.applyGrid(wall, Map.of("home_layout", "wall", "wall_columns", 10));
        gridExpected.put("home_layout", "wall");
        gridExpected.put("wall_columns", 10);
        gridExpected.put("panorama_columns", 6);
        check(c.prefs.values.equals(gridExpected), "App wall restores its density without changing other layouts");
    }

    private static void videoReferences(File directory) throws Exception {
        Context c = new Context(directory);
        SavedSetupStore store = new SavedSetupStore(c);
        File video = new File(directory, "wallpaper.mp4");
        Files.write(video.toPath(), new byte[]{1, 2, 3});
        String uri = Uri.fromFile(video).toString();
        c.prefs.values.put("mode", "customv");
        c.prefs.values.put("custom_video_uri", uri);
        c.prefs.values.put("apps_per_row", 7);
        c.prefs.values.put("mix_widgets_and_cards", true);
        Set<String> sharedOrder = HomeContentOrderRules.move(java.util.Collections.<String>emptySet(),
                Arrays.asList(HomeContentOrderRules.column(0), HomeContentOrderRules.column(1)),
                HomeContentOrderRules.column(1), -1);
        c.prefs.values.put(HomeContentOrderRules.SETTING, sharedOrder);
        c.prefs.values.put("menu_animation", "moonlit_lake");
        c.prefs.values.put("menu_overlay", "particles");
        c.prefs.values.put("icon_focus_border_width", 5);
        String id = store.save("Video wallpaper", null);
        JSONObject values = store.list().get(0).getJSONObject("settings").getJSONObject("values");
        check(values.getString("custom_video_uri").equals(uri), "video source saved without replacement");
        check(new File(directory, "saved-setups").listFiles((dir, name) -> name.endsWith(".image")).length == 0,
                "video is referenced instead of copied as an image");
        c.prefs.values.put("mode", "custom");
        c.prefs.values.put("custom_video_uri", "file:///different-video.mp4");
        c.prefs.values.put("apps_per_row", 3);
        store.apply(id, false);
        check(c.prefs.values.get("mode").equals("customv") && c.prefs.values.get("custom_video_uri").equals(uri),
                "video mode and original source round trip with icons excluded");
        check(c.prefs.values.get("apps_per_row").equals(7), "video setup restores layout");
        Files.delete(video.toPath());
        c.prefs.values.put("mode", "custom");
        c.prefs.values.put("apps_per_row", 3);
        Map<String, Object> before = new LinkedHashMap<>(c.prefs.values);
        File blur = new File(directory, "wallpaper_blur.jpg");
        Files.write(blur.toPath(), new byte[]{4, 5, 6});
        rejects(() -> store.apply(id, true), "missing video rejects apply");
        check(c.prefs.values.equals(before) && Arrays.equals(Files.readAllBytes(blur.toPath()), new byte[]{4, 5, 6}),
                "missing video preserves all current preferences and image cache");
        c.prefs.values.put("icon_pack_package", "local.icons");
        c.prefs.values.put("widgets_config", "local widgets");
        c.prefs.values.put("app_order", "local apps");
        Map<String, Object> expected = new LinkedHashMap<>(c.prefs.values);
        c.prefs.values.put("menu_animation", "off");
        c.prefs.values.remove("menu_overlay");
        c.prefs.values.put("icon_focus_border_width", 1);
        c.prefs.values.put(AppearancePresets.PANEL_FOCUS, AppearancePresets.HIGH_CONTRAST);
        store.applyAppearance(id);
        check(c.prefs.values.equals(expected) && blur.exists(),
                "appearance restores layers, focus and default panel colors without importing layout or missing media");
        String still = store.save("Still with inactive video reference", null);
        c.prefs.values.put("apps_per_row", 9);
        store.apply(still, true);
        check(c.prefs.values.get("apps_per_row").equals(3) && c.prefs.values.get("mode").equals("custom"),
                "inactive missing video does not block a different wallpaper mode");
        c.prefs.values.put("mode", "customv");
        c.prefs.values.remove("custom_video_uri");
        before = new LinkedHashMap<>(c.prefs.values);
        rejects(() -> store.save("Absent video source", null), "absent video source rejects save");
        check(c.prefs.values.equals(before) && store.list().size() == 2, "missing source leaves settings and setups unchanged");
        c.prefs.values.put("custom_video_uri", uri);
        File registry = new File(directory, "saved-setups/setups.json");
        byte[] saved = Files.readAllBytes(registry.toPath());
        JSONObject legacy = new JSONObject(new String(saved, "UTF-8"));
        legacy.getJSONArray("setups").getJSONObject(0).getJSONObject("settings").getJSONObject("values").remove("custom_video_uri");
        Files.write(registry.toPath(), legacy.toString().getBytes("UTF-8"));
        rejects(() -> store.apply(id, true), "old setup with no video source rejects apply");
        Files.write(registry.toPath(), saved);
        rejects(() -> store.save("Replacement", still), "missing active video rejects replacement");
        Files.write(video.toPath(), new byte[0]);
        rejects(() -> store.save("Replacement", still), "empty video rejects replacement");
        check(Arrays.equals(saved, Files.readAllBytes(registry.toPath())), "failed replacement keeps original setups intact");
        rejects(() -> store.apply(id, true), "empty video source rejects apply");
        Files.write(video.toPath(), new byte[]{7, 8});
        store.apply(id, true);
        check(c.prefs.values.get("custom_video_uri").equals(uri), "restored source becomes applicable again");
    }
    private static String repeat(char ch,int length){char[] values=new char[length];Arrays.fill(values,ch);return new String(values);}
}
