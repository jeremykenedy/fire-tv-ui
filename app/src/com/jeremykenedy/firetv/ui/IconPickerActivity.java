package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.VectorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Per-tile artwork with a private curated catalog and an explicit personal-image browser. */
public final class IconPickerActivity extends CardActivity {
    private final List<Entry> entries = new ArrayList<>();
    private final LruCache<String, Bitmap> thumbnails = new LruCache<String, Bitmap>(4 * 1024 * 1024) {
        @Override protected int sizeOf(String key, Bitmap value) { return value.getAllocationByteCount(); }
    };
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<Runnable>(24), new ThreadPoolExecutor.DiscardOldestPolicy());
    private int generation;
    private volatile boolean closed;
    private boolean saving, choosing, restoreGridFocus;
    private GridView grid;
    private TextView category, status, newer, older;
    private LinearLayout paging;
    private int personalPage;
    private boolean hasOlder;
    private String tile;
    private String source = "All built-in icons";
    private String selected = "";
    private final java.util.Set<String> unavailable = new java.util.HashSet<>();

    private static final class Entry {
        final String label, location;
        final Resources resources;
        final int drawable;
        Entry(String label, String location) { this(label, location, null, 0); }
        Entry(String label, String location, Resources resources, int drawable) {
            this.label = label; this.location = location; this.resources = resources; this.drawable = drawable;
        }
    }

    public static void open(Context context, String tile) {
        context.startActivity(new Intent(context, IconPickerActivity.class).putExtra("tile", tile));
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        tile = getIntent().getStringExtra("tile");
        if (tile == null || tile.isEmpty()) { finish(); return; }
        if (RecommendationRules.label(tile) != null) source = "channels";
        if (state != null) {
            source = state.getString("source", source);
            selected = state.getString("selected", "");
            personalPage = Math.max(0, state.getInt("page", 0));
            restoreGridFocus = state.getBoolean("grid_focused", false);
        }
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xff232323));
        title("Choose icon");
        category = button("", new View.OnClickListener() { @Override public void onClick(View view) { chooseCategory(); } });
        addButton(card, category);
        LinearLayout actions = new LinearLayout(this);
        TextView factory = button("Use factory icon", new View.OnClickListener() { @Override public void onClick(View view) { reset(true); } });
        TextView theme = button("Use theme icon", new View.OnClickListener() { @Override public void onClick(View view) { reset(false); } });
        LinearLayout.LayoutParams factoryLayout = new LinearLayout.LayoutParams(0, -2, 1);
        factoryLayout.rightMargin = dp(3);
        actions.addView(factory, factoryLayout);
        LinearLayout.LayoutParams themeLayout = new LinearLayout.LayoutParams(0, -2, 1);
        themeLayout.leftMargin = dp(3);
        actions.addView(theme, themeLayout);
        card.addView(actions);
        status = text("", 16, MUTED);
        status.setPadding(0, 0, 0, dp(4));
        card.addView(status);
        paging = new LinearLayout(this);
        newer = button("Newer images", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (!saving && personalPage > 0) { personalPage--; selected = ""; load(); }
            }
        });
        older = button("Older images", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (!saving && hasOlder) { personalPage++; selected = ""; load(); }
            }
        });
        paging.addView(newer, new LinearLayout.LayoutParams(0, -2, 1));
        paging.addView(older, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(paging);
        grid = new GridView(this);
        grid.setNumColumns(3);
        grid.setVerticalSpacing(dp(8));
        grid.setHorizontalSpacing(dp(8));
        android.graphics.drawable.GradientDrawable selection = background(0xff514276, 8);
        selection.setStroke(dp(2), INK);
        grid.setSelector(selection);
        grid.setDrawSelectorOnTop(false);
        grid.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) { Entry entry = (Entry) view.getTag(); if (entries.contains(entry)) save(entry); }
        });
        grid.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (view != null && view.getTag() instanceof Entry && entries.contains(view.getTag())) selected = ((Entry) view.getTag()).location;
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        card.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));
        load();
        category.requestFocus();
    }

    @Override public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("source", source); state.putString("selected", selected); state.putInt("page", personalPage);
        state.putBoolean("grid_focused", grid != null && grid.hasFocus());
    }

    @Override protected void onDestroy() {
        closed = true; generation++; worker.shutdownNow(); thumbnails.evictAll();
        super.onDestroy();
    }

    private void reset(final boolean factory) {
        if (saving) return;
        saving = true;
        worker.getQueue().clear();
        worker.execute(new Runnable() { @Override public void run() {
            try {
                IconOverrides.save(DeviceSettings.prefs(IconPickerActivity.this), tile, factory);
                runOnUiThread(new Runnable() { @Override public void run() { if (!closed) changed(); } });
            } catch (final Exception failure) { failed(failure); }
        } });
    }

    private void failed(final Exception failure) {
        runOnUiThread(new Runnable() { @Override public void run() {
            saving = false; choosing = false;
            if (!closed) error(failure);
        } });
    }

    private void chooseCategory() {
        if (saving || choosing) return;
        choosing = true;
        worker.getQueue().clear();
        worker.execute(new Runnable() { @Override public void run() {
            try {
                final LinkedHashMap<String, String> choices = new LinkedHashMap<>();
                JSONArray catalog = catalog();
                choices.put("channels", "Channel icons (installed apps)");
                choices.put("All built-in icons", "All built-in icons (" + catalog.length() + ")");
                for (int i = 0; i < catalog.length(); i++) {
                    String brand = catalog.getJSONObject(i).getString("brand"); choices.put(brand, brand);
                }
                LinkedHashSet<String> packages = new LinkedHashSet<>();
                for (String action : new String[]{"org.adw.launcher.THEMES", "com.gau.go.launcherex.theme"}) {
                    for (ResolveInfo app : getPackageManager().queryIntentActivities(new Intent(action), 0)) {
                        String name = app.activityInfo.packageName;
                        if (packages.add(name)) choices.put("pack:" + name, "Icon pack: " + app.loadLabel(getPackageManager()));
                    }
                }
                choices.put("personal", "Personal images (browse device)");
                runOnUiThread(new Runnable() { @Override public void run() {
                    if (closed || saving) { choosing = false; return; }
                    final String[] keys = choices.keySet().toArray(new String[0]);
                    new AlertDialog.Builder(IconPickerActivity.this).setTitle("Icon categories")
                            .setItems(choices.values().toArray(new String[0]), new android.content.DialogInterface.OnClickListener() {
                                @Override public void onClick(android.content.DialogInterface dialog, int index) {
                                    source = keys[index]; selected = ""; personalPage = 0; load(); category.requestFocus();
                                }
                            }).setNegativeButton("Cancel", null)
                            .setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                                @Override public void onDismiss(android.content.DialogInterface dialog) {
                                    choosing = false; grid.invalidateViews();
                                }
                            }).show();
                } });
            } catch (final Exception failure) { failed(failure); }
        } });
    }

    private JSONArray catalog() throws Exception {
        try (InputStream stream = getAssets().open("input-icons/catalog.json")) {
            java.io.ByteArrayOutputStream data = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096]; int count;
            while ((count = stream.read(buffer)) != -1) {
                if (data.size() + count > 131072) throw new java.io.IOException("Icon catalog is too large.");
                data.write(buffer, 0, count);
            }
            return new JSONArray(data.toString("UTF-8"));
        }
    }

    private void load() {
        final int request = ++generation;
        final String chosen = source;
        final int page = personalPage;
        hasOlder = false;
        paging.setVisibility(chosen.equals("personal") ? View.VISIBLE : View.GONE);
        entries.clear(); unavailable.clear(); thumbnails.evictAll();
        category.setText("Category: " + (chosen.equals("channels") ? "Channel icons" : chosen.startsWith("pack:") ? "Installed icon pack" : chosen.equals("personal") ? "Personal images" : chosen));
        status.setText("Loading icons...");
        grid.setAdapter(new ArtworkAdapter());
        worker.getQueue().clear();
        worker.execute(new Runnable() { @Override public void run() {
            final List<Entry> result = new ArrayList<>();
            String message;
            boolean next = false;
            try {
                if (chosen.equals("channels")) {
                    for (java.util.Map.Entry<String, String> channel : ChannelIcons.installed(IconPickerActivity.this).entrySet()) {
                        String location = "com.amazon.tv.livetv".equals(channel.getValue())
                                ? "asset:native-tiles/live-tv.4d2b0f25ad0a.png" : "app:" + channel.getValue();
                        result.add(new Entry(channel.getKey(), location));
                    }
                }
                else if (chosen.equals("personal")) next = loadPersonal(result, page);
                else if (chosen.startsWith("pack:")) loadPack(chosen.substring(5), result);
                else {
                    JSONArray catalog = catalog();
                    for (int i = 0; i < catalog.length(); i++) {
                        JSONObject row = catalog.getJSONObject(i);
                        if (chosen.equals("All built-in icons") || chosen.equals(row.getString("brand"))) {
                            String file = row.getString("file");
                            if (file.matches("[a-z0-9-]+\\.png")) result.add(new Entry(row.getString("name"), "asset:input-icons/" + file));
                        }
                    }
                }
                message = result.isEmpty() ? chosen.equals("channels")
                        ? "No channel apps are installed. Choose another icon category."
                        : "No readable images. Choose another category or page."
                        : result.size() + (chosen.equals("personal") ? " images on page " + (page + 1) : " icons")
                                + ". Select to apply; Back to cancel";
            } catch (Exception failure) { message = "Images unavailable. Choose another category or grant image access in device settings."; }
            final String text = message;
            final boolean more = next;
            runOnUiThread(new Runnable() { @Override public void run() {
                if (closed || generation != request) return;
                entries.addAll(result); status.setText(text); hasOlder = more;
                newer.setText(page > 0 ? "Newer images" : "Newer images (first page)");
                older.setText(more ? "Older images" : "Older images (last page)");
                grid.setAdapter(new ArtworkAdapter());
                if (restoreGridFocus && !entries.isEmpty()) grid.requestFocus();
                for (int i = 0; i < entries.size(); i++) if (entries.get(i).location.equals(selected)) grid.setSelection(i);
                restoreGridFocus = false;
            } });
        } });
    }

    private boolean loadPersonal(List<Entry> result, int page) throws Exception {
        try (Cursor cursor = getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                new String[]{"_id", "_display_name"}, "width > 0 AND height > 0", null, "date_added DESC, _id DESC")) {
            if (cursor == null || !cursor.moveToPosition(page * 256)) return false;
            do {
                if (Thread.currentThread().isInterrupted()) return false;
                if (result.size() == 256) return true;
                Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cursor.getLong(0));
                result.add(new Entry(cursor.getString(1), uri.toString()));
            } while (cursor.moveToNext());
            return false;
        }
    }

    private void loadPack(String name, List<Entry> result) throws Exception {
        Resources resources = getPackageManager().getResourcesForApplication(name);
        int xml = resources.getIdentifier("appfilter", "xml", name);
        XmlPullParser parser;
        InputStream stream = null;
        try {
            if (xml != 0) parser = resources.getXml(xml);
            else { stream = resources.getAssets().open("appfilter.xml"); parser = android.util.Xml.newPullParser(); parser.setInput(stream, "UTF-8"); }
            LinkedHashSet<String> seen = new LinkedHashSet<>();
            for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT && result.size() < 1024 && !Thread.currentThread().isInterrupted(); event = parser.next()) {
                if (event != XmlPullParser.START_TAG || !"item".equals(parser.getName())) continue;
                String drawable = parser.getAttributeValue(null, "drawable");
                if (drawable == null || !seen.add(drawable)) continue;
                int id = resources.getIdentifier(drawable, "drawable", name);
                if (id != 0) result.add(new Entry(drawable.replace('_', ' '), "pack:" + name + "/" + drawable, resources, id));
            }
        } finally { if (stream != null) stream.close(); }
    }

    private InputStream open(Entry entry) throws Exception {
        return entry.location.startsWith("asset:") ? getAssets().open(entry.location.substring(6))
                : getContentResolver().openInputStream(Uri.parse(entry.location));
    }

    private Bitmap decode(Entry entry) throws Exception {
        if (entry.location.startsWith("app:")) return ChannelIcons.render(this, entry.location.substring(4), 512);
        if (entry.resources != null) {
            BitmapFactory.Options options = new BitmapFactory.Options(); options.inJustDecodeBounds = true;
            BitmapFactory.decodeResource(entry.resources, entry.drawable, options);
            if (options.outWidth > 0 && options.outHeight > 0) {
                if (options.outWidth > 32768 || options.outHeight > 32768) throw new java.io.IOException("This image is too large.");
                options.inSampleSize = 1;
                while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 512) options.inSampleSize *= 2;
                options.inJustDecodeBounds = false; options.inScaled = false;
                Bitmap raster = BitmapFactory.decodeResource(entry.resources, entry.drawable, options);
                if (raster == null) throw new java.io.IOException("This image cannot be read.");
                return raster;
            }
            android.util.TypedValue value = new android.util.TypedValue();
            entry.resources.getValue(entry.drawable, value, true);
            if (value.string == null || !value.string.toString().endsWith(".xml")) throw new java.io.IOException("This artwork cannot be read.");
            Drawable drawable = entry.resources.getDrawable(entry.drawable, getTheme());
            int width = Math.max(1, drawable.getIntrinsicWidth()), height = Math.max(1, drawable.getIntrinsicHeight());
            float scale = 512f / Math.max(width, height);
            if (!(drawable instanceof VectorDrawable)) scale = Math.min(1f, scale);
            Bitmap bitmap = Bitmap.createBitmap(Math.max(1, Math.round(width * scale)),
                    Math.max(1, Math.round(height * scale)), Bitmap.Config.ARGB_8888);
            drawable.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight()); drawable.draw(new Canvas(bitmap)); return bitmap;
        }
        BitmapFactory.Options options = new BitmapFactory.Options(); options.inJustDecodeBounds = true;
        try (InputStream stream = open(entry)) { BitmapFactory.decodeStream(stream, null, options); }
        if (options.outWidth < 1 || options.outHeight < 1 || options.outWidth > 32768 || options.outHeight > 32768) throw new java.io.IOException("This image cannot be read.");
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 512) options.inSampleSize *= 2;
        options.inJustDecodeBounds = false;
        try (InputStream stream = open(entry)) {
            Bitmap bitmap = BitmapFactory.decodeStream(stream, null, options);
            if (bitmap == null) throw new java.io.IOException("This image cannot be read.");
            return bitmap;
        }
    }

    private void save(final Entry entry) {
        if (saving || unavailable.contains(entry.location)) return;
        saving = true; status.setText("Saving icon...");
        worker.getQueue().clear();
        worker.execute(new Runnable() { @Override public void run() {
            File candidate = null;
            try {
                Bitmap bitmap = entry.location.startsWith("app:")
                        ? ChannelIcons.render(IconPickerActivity.this, entry.location.substring(4), 2048) : decode(entry);
                File directory = new File(getFilesDir(), "selected-icons");
                if (!directory.isDirectory() && !directory.mkdirs()) throw new java.io.IOException("Icon storage is unavailable.");
                candidate = File.createTempFile("pending-", ".png", directory);
                try (FileOutputStream stream = new FileOutputStream(candidate)) {
                    if (entry.resources != null || entry.location.startsWith("app:")) {
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) throw new java.io.IOException("Icon could not be saved.");
                    } else {
                        try (InputStream input = open(entry)) {
                            byte[] buffer = new byte[8192]; int count, total = 0;
                            while ((count = input.read(buffer)) != -1) {
                                if (Thread.currentThread().isInterrupted()) throw new java.io.IOException("Icon selection cancelled.");
                                total += count;
                                if (total > 20 * 1024 * 1024) throw new java.io.IOException("Choose an image smaller than 20 MiB.");
                                stream.write(buffer, 0, count);
                            }
                        }
                    }
                } finally { bitmap.recycle(); }
                java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
                try (InputStream input = new java.io.FileInputStream(candidate)) {
                    byte[] buffer = new byte[8192]; int count;
                    while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
                }
                StringBuilder hash = new StringBuilder();
                for (byte value : digest.digest()) hash.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
                File retained = new File(directory, hash.toString() + ".png");
                if (retained.exists()) candidate.delete();
                else if (!candidate.renameTo(retained)) throw new java.io.IOException("Icon could not be retained.");
                candidate = null;
                if (closed || Thread.currentThread().isInterrupted()) return;
                IconPickerSettings.save(DeviceSettings.prefs(IconPickerActivity.this), tile, Uri.fromFile(retained).toString());
                runOnUiThread(new Runnable() { @Override public void run() { if (!closed) changed(); } });
            } catch (final Exception failure) {
                if (candidate != null) candidate.delete();
                failed(failure);
            }
        } });
    }

    private void changed() { IconOverrides.refresh(getApplicationContext()); finish(); }

    private final class ArtworkAdapter extends BaseAdapter {
        @Override public int getCount() { return entries.size(); }
        @Override public Object getItem(int position) { return entries.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public View getView(int position, View recycled, ViewGroup parent) {
            Entry entry = entries.get(position);
            LinearLayout cell = new LinearLayout(IconPickerActivity.this);
            cell.setTag(entry);
            cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER); cell.setPadding(dp(8), dp(8), dp(8), dp(8));
            ImageView image = new ImageView(IconPickerActivity.this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            cell.addView(image, new LinearLayout.LayoutParams(-1, dp(90)));
            TextView label = text(entry.label, 16, INK); label.setGravity(Gravity.CENTER); label.setMaxLines(2);
            label.setMinHeight(dp(44));
            cell.addView(label, new LinearLayout.LayoutParams(-1, -2));
            final ImageView target = image;
            final int request = generation;
            Bitmap cached = thumbnails.get(entry.location);
            if (cached != null) image.setImageBitmap(cached);
            else if (!saving && !choosing && !closed) worker.execute(new Runnable() { @Override public void run() {
                try {
                    final Bitmap bitmap = decode(entry);
                    runOnUiThread(new Runnable() { @Override public void run() {
                        if (closed || request != generation) { bitmap.recycle(); return; }
                        thumbnails.put(entry.location, bitmap); target.setImageBitmap(bitmap);
                    } });
                } catch (Exception failure) {
                    runOnUiThread(new Runnable() { @Override public void run() {
                        if (!closed && request == generation) {
                            unavailable.add(entry.location);
                            int position = grid.getSelectedItemPosition();
                            Entry focused = position >= 0 && position < entries.size() ? entries.get(position) : null;
                            if (!entries.remove(entry)) return;
                            int retained = focused == null ? -1 : entries.indexOf(focused);
                            if (retained < 0 && position >= 0 && !entries.isEmpty()) retained = Math.min(position, entries.size() - 1);
                            notifyDataSetChanged();
                            if (retained >= 0) grid.setSelection(retained);
                            status.setText(entries.isEmpty() ? "No readable images. Choose another category."
                                    : entries.size() + (source.equals("personal") ? " images on page " + (personalPage + 1) : " icons") + ". Select to apply; Back to cancel");
                        }
                    } });
                }
            } });
            return cell;
        }
    }
}
