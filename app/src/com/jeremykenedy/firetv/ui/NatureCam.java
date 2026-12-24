package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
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

final class NatureCam {
    interface Listener {
        void display(ParkCamera camera, Frame frame, boolean loading);
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<ParkCamera, Frame> CACHE = new LruCache<>(4);
    private final SharedPreferences prefs;
    private final String id;
    private int request;

    static final class Frame {
        final Bitmap image;
        final long modified, serverTime;
        final long checked = SystemClock.elapsedRealtime();

        Frame(Bitmap image, long modified, long serverTime) {
            this.image = image;
            this.modified = modified;
            this.serverTime = serverTime;
        }

        boolean available() {
            return image != null && ParkCamera.recent(modified, serverTime, SystemClock.elapsedRealtime() - checked);
        }

        String stamp() {
            return DateTimeFormatter.ofPattern("HH:mm z")
                    .format(Instant.ofEpochMilli(modified).atZone(ZoneId.systemDefault()));
        }
    }

    NatureCam(Context context, String id) {
        prefs = context.getSharedPreferences("nature_webcams", Context.MODE_PRIVATE);
        this.id = id;
    }

    ParkCamera selected() {
        return ParkCamera.from(prefs.getString(id, null));
    }

    void choose(ParkCamera camera) {
        prefs.edit().putString(id, camera == null ? null : camera.name()).apply();
    }

    void cancel() { request++; }

    void load(final boolean force, final Listener listener) {
        final int current = ++request;
        final ParkCamera camera = selected();
        final Frame cached = camera == null ? null : CACHE.get(camera);
        boolean fetch = camera != null && (force || due(cached));
        listener.display(camera, cached, fetch);
        if (!fetch) return;
        WORKER.execute(new Runnable() {
            @Override public void run() {
                Frame result = CACHE.get(camera);
                if (force || due(result)) {
                    try {
                        result = download(camera);
                    } catch (IOException | RuntimeException unavailable) {
                        result = new Frame(null, 0, 0);
                    }
                    CACHE.put(camera, result);
                }
                final Frame frame = result;
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (current == request && selected() == camera) listener.display(camera, frame, false);
                    }
                });
            }
        });
    }

    private static boolean due(Frame frame) {
        return frame == null || SystemClock.elapsedRealtime() - frame.checked >= 300000L;
    }

    private static Frame download(ParkCamera camera) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(camera.url).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(7000);
        connection.setReadTimeout(10000);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "Fire-TV-UI (github.com/jeremykenedy/fire-tv-ui)");
        try {
            if (connection.getResponseCode() != 200) throw new IOException("Camera unavailable");
            long modified = connection.getLastModified();
            long serverTime = connection.getDate();
            if (!ParkCamera.recent(modified, serverTime, 0)) return new Frame(null, modified, serverTime);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                long start = SystemClock.elapsedRealtime();
                int length;
                while ((length = input.read(buffer)) != -1) {
                    if (bytes.size() + length > 2097152 || SystemClock.elapsedRealtime() - start > 20000)
                        throw new IOException("Camera response exceeded limits");
                    bytes.write(buffer, 0, length);
                }
                byte[] data = bytes.toByteArray();
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(data, 0, data.length, options);
                if (!"image/jpeg".equals(options.outMimeType)) throw new IOException("Expected JPEG");
                options.inSampleSize = PhotoSample.size(options.outWidth, options.outHeight);
                options.inJustDecodeBounds = false;
                options.inPreferredConfig = Bitmap.Config.RGB_565;
                Bitmap image = BitmapFactory.decodeByteArray(data, 0, data.length, options);
                if (image == null) throw new IOException("Missing photo");
                return new Frame(image, modified, serverTime + SystemClock.elapsedRealtime() - start);
            }
        } finally {
            connection.disconnect();
        }
    }
}
