package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.AtomicFile;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

final class ImageBackup {
    static final String NAME = "fire-tv-ui-images.zip";
    private static final int MAX_IMAGE = 20 * 1024 * 1024;
    private static final int MAX_COUNT = 512;

    private final Context context;
    private final File archive;

    ImageBackup(Context context) {
        this.context = context;
        archive = new File(BackupStore.file(false).getParentFile(), NAME);
    }

    private interface Image {
        String replace(String source) throws Exception;
    }

    private static void rewrite(JSONObject settings, Image image) throws Exception {
        replace(settings, "custom_wallpaper_uri", image);
        if (!settings.has("app_visibility")) return;
        JSONObject apps = new JSONObject(settings.getString("app_visibility"));
        for (Iterator<String> keys = apps.keys(); keys.hasNext();) {
            JSONObject app = apps.optJSONObject(keys.next());
            if (app != null) replace(app, "customIconUri", image);
        }
        settings.put("app_visibility", apps.toString());
    }

    private static void replace(JSONObject obj, String key, Image image) throws Exception {
        if (!obj.has(key) || obj.isNull(key)) return;
        String source = obj.getString(key);
        if (!source.isEmpty() && !source.startsWith("asset:")) obj.put(key, image.replace(source));
    }

    int save() throws Exception {
        JSONObject settings = BackupStore.portableSettings(context);
        Map<String, String> images = new LinkedHashMap<>();
        rewrite(settings, new Image() {
            @Override public String replace(String source) throws IOException {
                if (!images.containsKey(source)) {
                    if (images.size() >= MAX_COUNT) throw new IOException("Too many custom images.");
                    images.put(source, "images/" + images.size());
                }
                return images.get(source);
            }
        });
        if (images.isEmpty()) throw new IOException("No custom pictures found. Choose Save backup on TV instead.");
        byte[] json = settings.toString().getBytes(StandardCharsets.UTF_8);
        if (json.length > BackupStore.MAX_BYTES) throw new IOException("Settings exceed 8 MB.");
        AtomicFile target = new AtomicFile(archive);
        FileOutputStream stream = target.startWrite();
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new java.io.FilterOutputStream(stream) {
                @Override public void write(byte[] b, int off, int len) throws IOException {
                    out.write(b, off, len);
                }
                @Override public void close() throws IOException { flush(); }
            })) {
                write(zip, json, images);
            }
            stream.getFD().sync();
            target.finishWrite(stream);
        } catch (Exception error) {
            target.failWrite(stream);
            throw error;
        }
        return images.size();
    }

    private void write(ZipOutputStream zip, byte[] json, Map<String, String> images) throws IOException {
        zip.putNextEntry(new ZipEntry("settings.json"));
        zip.write(json);
        zip.closeEntry();
        long available = SavedSetupStore.MAX_ASSETS;
        for (Map.Entry<String, String> entry : images.entrySet()) {
            Uri uri = Uri.parse(entry.getKey());
            if (!"file".equals(uri.getScheme()) && !"content".equals(uri.getScheme()))
                throw new IOException("Choose a picture stored on this TV before saving.");
            try (InputStream input = context.getContentResolver().openInputStream(uri)) {
                File temp = File.createTempFile("picture-", ".tmp", context.getCacheDir());
                try {
                    try (FileOutputStream output = new FileOutputStream(temp)) {
                        available -= copy(input, output, Math.min(available, MAX_IMAGE), null);
                    }
                    verifyImage(temp);
                    zip.putNextEntry(new ZipEntry(entry.getValue()));
                    try (InputStream picture = new java.io.FileInputStream(temp)) {
                        copy(picture, zip, MAX_IMAGE, null);
                    }
                    zip.closeEntry();
                } finally {
                    temp.delete();
                }
            }
        }
    }

    void restore(boolean layoutOnly) throws Exception {
        synchronized (SavedSetupStore.LOCK) {
            try (java.io.FileInputStream input = new AtomicFile(archive).openRead()) {
                if (input.getChannel().size() > 110L * 1024 * 1024)
                    throw new IOException("The archive is too large.");
            } catch (java.io.FileNotFoundException missing) {
                throw new IOException("Save or copy " + NAME + " to TV Downloads first.");
            }
            List<File> created = new ArrayList<>();
            try {
                JSONObject data;
                try (ZipFile zip = new ZipFile(archive)) {
                    data = unpack(zip, created);
                }
                if (layoutOnly) BackupStore.applyLayout(context, data.toString());
                else BackupStore.apply(context, data.toString());
            } catch (Exception error) {
                for (File file : created) file.delete();
                throw error;
            }
            new File(context.getFilesDir(), "wallpaper_blur.jpg").delete();
            new SavedSetupStore(context).pruneUnusedImages();
        }
    }

    private JSONObject unpack(ZipFile zip, List<File> created) throws Exception {
        if (zip.size() < 2 || zip.size() > MAX_COUNT + 1) throw new IOException("Invalid picture count.");
        ByteArrayOutputStream json = new ByteArrayOutputStream();
        extract(zip, "settings.json", json, BackupStore.MAX_BYTES);
        JSONObject data = new JSONObject(new String(json.toByteArray(), StandardCharsets.UTF_8));
        File folder = new File(context.getFilesDir(), "saved-setups");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Cannot store pictures on this TV.");
        Map<String, String> restored = new LinkedHashMap<>();
        long available = SavedSetupStore.MAX_ASSETS;
        for (int i = 0; i < zip.size() - 1; i++) {
            String key = "images/" + i;
            File picture = File.createTempFile("restored-", ".image", folder);
            created.add(picture);
            try (FileOutputStream output = new FileOutputStream(picture)) {
                available -= extract(zip, key, output, Math.min(available, MAX_IMAGE));
                output.getFD().sync();
            }
            verifyImage(picture);
            restored.put(key, Uri.fromFile(picture).toString());
        }
        rewrite(data, new Image() {
            @Override public String replace(String source) throws IOException {
                String uri = restored.get(source);
                if (uri == null) throw new IOException("A picture is missing from this backup.");
                return uri;
            }
        });
        return data;
    }

    private static long extract(ZipFile zip, String name, OutputStream output, long limit) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null || entry.getSize() > limit) throw new IOException("Missing or oversized backup entry.");
        CRC32 crc = new CRC32();
        try (InputStream input = zip.getInputStream(entry)) {
            long size = copy(input, output, limit, crc);
            if (size != entry.getSize() || crc.getValue() != entry.getCrc())
                throw new IOException("Damaged backup. Keep your original and try another copy.");
            return size;
        }
    }

    private static long copy(InputStream input, OutputStream output, long limit, CRC32 crc) throws IOException {
        if (input == null) throw new IOException("A picture is unavailable.");
        byte[] buffer = new byte[16384];
        int count;
        long size = 0;
        while ((count = input.read(buffer)) != -1) {
            size += count;
            if (size > limit) throw new IOException("Use pictures under 20 MB each and 96 MB total.");
            if (crc != null) crc.update(buffer, 0, count);
            output.write(buffer, 0, count);
        }
        return size;
    }

    private static void verifyImage(File file) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), options);
        if (options.outWidth <= 0 || options.outHeight <= 0 || options.outWidth > 16384
                || options.outHeight > 16384 || (long) options.outWidth * options.outHeight > 64000000)
            throw new IOException("Choose a readable picture up to 64 megapixels.");
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 512)
            options.inSampleSize *= 2;
        android.graphics.Bitmap sample = BitmapFactory.decodeFile(file.getPath(), options);
        if (sample == null) throw new IOException("A picture could not be decoded.");
        sample.recycle();
    }
}
