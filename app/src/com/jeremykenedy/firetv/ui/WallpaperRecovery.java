package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.Toast;
import java.io.InputStream;

/** Recovers Home when a selected video can no longer be played. */
public final class WallpaperRecovery {
    private WallpaperRecovery() {}

    public static void failed(Context context, String source) {
        Activity home = HomePresentation.current();
        if (home == null || home.isFinishing() || home.isDestroyed()) return;
        SharedPreferences prefs = DeviceSettings.prefs(context);
        if (!selected(prefs, source)) return;
        boolean picture = readablePicture(context, prefs.getString("custom_wallpaper_uri", ""));
        try {
            if (!recover(prefs, source, picture)) return;
        } catch (IllegalStateException failure) {
            Toast.makeText(home, "The video wallpaper could not play. Choose another wallpaper in Settings.", Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(home, picture ? "Video wallpaper could not play. Restored your picture."
                : "Video wallpaper could not play. Restored the built-in wallpaper.", Toast.LENGTH_LONG).show();
        home.recreate();
    }

    private static boolean selected(SharedPreferences prefs, String source) {
        return source != null && "customv".equals(prefs.getString("mode", ""))
                && source.equals(prefs.getString("custom_video_uri", ""));
    }

    static boolean recover(SharedPreferences prefs, String source, boolean picture) {
        if (!selected(prefs, source)) return false;
        LayoutSave.save(prefs, "mode", picture ? "customi" : "light");
        return true;
    }

    private static boolean readablePicture(Context context, String source) {
        if (source.isEmpty()) return false;
        Uri uri = Uri.parse(source);
        if (!"file".equals(uri.getScheme()) && !"content".equals(uri.getScheme())) return false;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) return false;
            BitmapFactory.decodeStream(input, null, options);
            if (options.outWidth <= 0 || options.outHeight <= 0) return false;
        } catch (Exception unavailable) {
            return false;
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (options.outWidth / options.inSampleSize > 1920 || options.outHeight / options.inSampleSize > 1920)
            options.inSampleSize *= 2;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) return false;
            Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
            if (bitmap == null) return false;
            bitmap.recycle();
            return true;
        } catch (Exception | OutOfMemoryError unavailable) {
            return false;
        }
    }
}
