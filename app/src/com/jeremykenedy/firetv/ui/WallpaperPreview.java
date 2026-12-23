package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.DisplayMetrics;
import android.widget.ImageView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.function.Consumer;

public final class WallpaperPreview {
    private WallpaperPreview() {}

    public static boolean accepts(String address) {
        try {
            URI uri = URI.create(address.trim());
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && uri.getRawUserInfo() == null) return true;
        } catch (IllegalArgumentException invalid) {
            // Leave the address open for editing.
        }
        Activity home = HomePresentation.current();
        if (home != null) Toast.makeText(home, "Enter an HTTPS link to a picture.", Toast.LENGTH_LONG).show();
        return false;
    }

    public static Uri stage(Context context, Bitmap image) throws IOException {
        File file = File.createTempFile("wallpaper-", ".jpg", context.getCacheDir());
        try (FileOutputStream output = new FileOutputStream(file)) {
            if (!image.compress(Bitmap.CompressFormat.JPEG, 90, output)) throw new IOException();
        } catch (IOException failure) {
            file.delete();
            throw failure;
        }
        return Uri.fromFile(file);
    }

    public static File blur(Uri image) {
        return new File(image.getPath() + ".blur");
    }

    public static void show(final Uri image, final Consumer<Uri> apply) {
        final Activity home = HomePresentation.current();
        if (home == null || home.isFinishing() || home.isDestroyed()) {
            if (image != null) {
                new File(image.getPath()).delete();
                blur(image).delete();
            }
            return;
        }
        if (image == null) {
            Toast.makeText(home, "Could not load the picture. Check the link and connection.", Toast.LENGTH_LONG).show();
            return;
        }
        final File file = new File(image.getPath());
        final File blurred = blur(image);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 2;
        Bitmap bitmap = BitmapFactory.decodeFile(file.getPath(), options);
        if (bitmap == null) {
            file.delete();
            blurred.delete();
            Toast.makeText(home, "Could not read this picture.", Toast.LENGTH_LONG).show();
            return;
        }
        ImageView preview = new ImageView(home) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                DisplayMetrics tv = getResources().getDisplayMetrics();
                int width = resolveSize(tv.widthPixels / 2, widthSpec);
                int height = resolveSize(width * tv.heightPixels / tv.widthPixels, heightSpec);
                setMeasuredDimension(width, height);
            }
        };
        preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        preview.setImageBitmap(bitmap);
        preview.setContentDescription("Wallpaper preview");
        new AlertDialog.Builder(home).setTitle("Wallpaper preview").setView(preview)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Use wallpaper", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        File target = new File(home.getFilesDir(), "wallpaper_url.jpg");
                        String active = DeviceSettings.prefs(home).getString("custom_wallpaper_uri", "");
                        if (Uri.fromFile(target).toString().equals(active)) {
                            target = new File(home.getFilesDir(), "wallpaper_url_alt.jpg");
                        }
                        if (!file.renameTo(target)) {
                            Toast.makeText(home, "Could not save the picture. Check free space.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        File background = new File(home.getFilesDir(), "wallpaper_blur.jpg");
                        if (blurred.length() == 0 || !blurred.renameTo(background)) background.delete();
                        apply.accept(Uri.fromFile(target));
                    }
                })
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override public void onDismiss(DialogInterface dialog) {
                        file.delete();
                        blurred.delete();
                    }
                }).show();
    }
}
