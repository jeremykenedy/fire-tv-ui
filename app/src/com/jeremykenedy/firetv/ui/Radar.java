package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class Radar {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final LruCache<RadarRegion, Frame> CACHE = new LruCache<>(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private final String id;
    private int request;

    static final class Frame {
        final Bitmap image;
        final long modified;
        final long checked = System.currentTimeMillis();
        final boolean saved;

        Frame(Bitmap image, long modified, boolean saved) {
            this.image = image;
            this.modified = modified;
            this.saved = saved;
        }

        String stamp() {
            return DateTimeFormatter.ofPattern("HH:mm z").format(
                    Instant.ofEpochMilli(modified).atZone(ZoneId.systemDefault()));
        }

        boolean available() {
            return image != null && RadarRegion.current(modified, System.currentTimeMillis());
        }
    }

    interface Listener {
        void display(RadarRegion region, Frame frame, boolean loading);
    }

    Radar(Context context, String id) {
        prefs = context.getSharedPreferences("radar_regions", Context.MODE_PRIVATE);
        this.id = id;
    }

    RadarRegion region() {
        return RadarRegion.from(prefs.getString(id, null));
    }

    void choose(RadarRegion region) {
        prefs.edit().putString(id, region.name()).apply();
    }

    void cancel() {
        request++;
    }

    void load(boolean force, final Listener listener) {
        final int current = ++request;
        final RadarRegion region = region();
        final Frame old = region == null ? null : CACHE.get(region);
        long age = old == null ? Long.MAX_VALUE : System.currentTimeMillis() - old.checked;
        boolean fetch = region != null && (force || age < 0 || age >= 5 * 60000L);
        listener.display(region, old, fetch);
        if (!fetch) return;
        WORKER.execute(new Runnable() {
            @Override public void run() {
                Frame result;
                try {
                    result = download(region);
                } catch (IOException | RuntimeException unavailable) {
                    result = old != null && old.available() ? new Frame(old.image, old.modified, true)
                            : new Frame(null, 0, false);
                }
                final Frame frame = result;
                CACHE.put(region, frame);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (request == current && region == region()) listener.display(region, frame, false);
                    }
                });
            }
        });
    }

    private static Frame download(RadarRegion region) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(region.url()).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(7000);
        connection.setReadTimeout(10000);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "Fire-TV-UI (github.com/jeremykenedy/fire-tv-ui)");
        try {
            if (connection.getResponseCode() != 200) throw new IOException("Radar unavailable");
            long modified = connection.getLastModified();
            if (!RadarRegion.current(modified, System.currentTimeMillis())) throw new IOException("Old radar map");
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int length;
                while ((length = input.read(buffer)) != -1) {
                    if (bytes.size() + length > 1048576) throw new IOException("Image too large");
                    bytes.write(buffer, 0, length);
                }
                byte[] data = bytes.toByteArray();
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                if (!"image/gif".equals(bounds.outMimeType) || bounds.outWidth < 100 || bounds.outHeight < 100
                        || bounds.outWidth > 1600 || bounds.outHeight > 1200) throw new IOException("Invalid map");
                Bitmap image = BitmapFactory.decodeByteArray(data, 0, data.length);
                if (image == null) throw new IOException("Missing map");
                return new Frame(image, modified, false);
            }
        } finally {
            connection.disconnect();
        }
    }
}
