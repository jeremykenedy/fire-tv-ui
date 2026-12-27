package com.jeremykenedy.firetv.ui;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

public final class TileBanner {
    private TileBanner() {}

    public static Bitmap nativeSize(Drawable drawable, int width, int height) {
        if (!(drawable instanceof BitmapDrawable)) return null;
        Bitmap image = ((BitmapDrawable) drawable).getBitmap();
        if (image == null || image.isRecycled() || image.getWidth() > width || image.getHeight() > height)
            return null;
        return image.getWidth() * height == image.getHeight() * width ? image : null;
    }
}
