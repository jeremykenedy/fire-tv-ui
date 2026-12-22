package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import java.util.LinkedHashMap;

final class ChannelIcons {
    private ChannelIcons() {}

    static LinkedHashMap<String, String> installed(Context context) {
        LinkedHashMap<String, String> channels = new LinkedHashMap<>();
        PackageManager packages = context.getPackageManager();
        for (String source : RecommendationRules.PACKAGES) {
            String name = RecommendationRules.label(source);
            if (channels.containsKey(name)) continue;
            try {
                packages.getApplicationInfo(source, 0);
                channels.put(name, source);
            } catch (PackageManager.NameNotFoundException missing) {
                // An app's artwork becomes available when it is installed.
            }
        }
        return channels;
    }

    static Bitmap render(Context context, String source, int limit) throws Exception {
        PackageManager packages = context.getPackageManager();
        Drawable artwork = null;
        Intent launch = packages.getLeanbackLaunchIntentForPackage(source);
        if (launch == null) launch = packages.getLaunchIntentForPackage(source);
        if (launch != null) artwork = packages.getActivityBanner(launch);
        if (artwork == null) artwork = packages.getApplicationBanner(source);
        if (artwork == null) artwork = packages.getApplicationIcon(source);
        int width = artwork.getIntrinsicWidth();
        int height = artwork.getIntrinsicHeight();
        if (width <= 0 || height <= 0 || width > 8192 || height > 8192)
            throw new java.io.IOException("This channel icon cannot be read.");
        float scale = Math.min(1f, (float) limit / Math.max(width, height));
        Bitmap bitmap = Bitmap.createBitmap(Math.max(1, Math.round(width * scale)),
                Math.max(1, Math.round(height * scale)), Bitmap.Config.ARGB_8888);
        Rect bounds = new Rect(artwork.getBounds());
        try {
            artwork.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight());
            artwork.draw(new Canvas(bitmap));
        } finally {
            artwork.setBounds(bounds);
        }
        return bitmap;
    }
}
