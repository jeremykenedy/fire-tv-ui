package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.AtomicFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

@SuppressWarnings("deprecation")
final class LoaderImage {
    interface Result { void accept(LoaderImage image); }
    private final byte[] bytes;
    private final Bitmap bitmap;
    private final Movie animation;
    private final Canvas buffer;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF bounds;
    private int lastTime = -1;

    static File saved(Context context) { return new File(context.getFilesDir(), "home-loader.img"); }

    static void load(Context context, Uri uri, File file, Result callback) {
        Context app = context.getApplicationContext();
        new Thread(() -> {
            LoaderImage result = null;
            try (InputStream in = uri != null ? app.getContentResolver().openInputStream(uri)
                    : file != null ? new FileInputStream(file) : new AtomicFile(saved(app)).openRead()) {
                if (in != null) result = new LoaderImage(in);
            } catch (IOException | RuntimeException ignored) {}
            LoaderImage image = result;
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(image));
        }, "home-loader-image").start();
    }

    private LoaderImage(InputStream stream) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] block = new byte[8192];
        int count;
        while ((count = stream.read(block)) != -1) {
            if (output.size() + count > 2 * 1024 * 1024) throw new IOException();
            output.write(block, 0, count);
        }
        bytes = output.toByteArray();
        BitmapFactory.Options info = new BitmapFactory.Options();
        info.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, info);
        int width = info.outWidth, height = info.outHeight;
        if (width < 1 || height < 1 || width > 512 || height > 512) throw new IOException();
        if ("image/gif".equals(info.outMimeType)) {
            animation = Movie.decodeByteArray(bytes, 0, bytes.length);
            if (animation == null || animation.width() != width || animation.height() != height) throw new IOException();
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            buffer = new Canvas(bitmap);
        } else {
            if (!"image/png".equals(info.outMimeType) && !"image/jpeg".equals(info.outMimeType)) throw new IOException();
            animation = null;
            buffer = null;
            bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (bitmap == null) throw new IOException();
        }
        float scale = 77f / Math.max(width, height);
        bounds = new RectF(-width * scale, -height * scale, width * scale, height * scale);
    }

    void store(Context context) throws IOException {
        AtomicFile file = new AtomicFile(saved(context));
        FileOutputStream out = file.startWrite();
        try {
            out.write(bytes);
            file.finishWrite(out);
        } catch (IOException e) {
            file.failWrite(out);
            throw e;
        }
    }

    void draw(Canvas canvas, float phase) {
        if (animation != null) {
            int time = (int) (phase * Math.max(1, animation.duration()));
            if (time != lastTime) {
                animation.setTime(time);
                buffer.drawColor(Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR);
                animation.draw(buffer, 0, 0);
                lastTime = time;
            }
        } else {
            float pulse = .92f + .08f * (float) Math.cos(phase * Math.PI * 2);
            canvas.scale(pulse, pulse);
        }
        canvas.drawBitmap(bitmap, null, bounds, paint);
    }

    int period() { return animation == null || animation.duration() <= 0 ? 2400 : animation.duration(); }
}
