package com.jeremykenedy.firetv.ui;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Size;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class PhotoFrame {
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    static final Uri IMAGES = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

    static String[] permissions() {
        if (Build.VERSION.SDK_INT >= 34) return new String[]{Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED};
        return new String[]{Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE};
    }

    static boolean allowed(Context context) {
        for (String permission : permissions()) {
            if (context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) return true;
        }
        return false;
    }

    static Bitmap load(Context context, long photo) {
        if (photo < 0 || !allowed(context)) return null;
        Uri uri = ContentUris.withAppendedId(IMAGES, photo);
        try {
            if (Build.VERSION.SDK_INT >= 28) return decode(context, uri);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(stream, null, options);
            }
            options.inSampleSize = PhotoSample.size(options.outWidth, options.outHeight);
            options.inJustDecodeBounds = false;
            try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
                return BitmapFactory.decodeStream(stream, null, options);
            }
        } catch (IOException | RuntimeException inaccessible) {
            return null;
        }
    }

    private static Bitmap decode(Context context, Uri uri) throws IOException {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.getContentResolver(), uri),
                new ImageDecoder.OnHeaderDecodedListener() {
                    @Override public void onHeaderDecoded(ImageDecoder decoder, ImageDecoder.ImageInfo info,
                            ImageDecoder.Source source) {
                        Size size = info.getSize();
                        decoder.setTargetSampleSize(PhotoSample.size(size.getWidth(), size.getHeight()));
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    }
                });
    }
}
