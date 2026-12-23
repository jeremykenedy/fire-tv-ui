package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.util.Base64;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

final class Slideshow {
    private final SharedPreferences prefs;
    private final List<Long> photos = new ArrayList<>();

    Slideshow(Context context, String id) {
        prefs = context.getSharedPreferences("slideshow_" + id, Context.MODE_PRIVATE);
        for (String value : prefs.getString("photos", "").split(",")) {
            if (!value.isEmpty()) photos.add(Long.parseLong(value));
        }
    }

    int size() { return photos.size(); }
    boolean hidden() { return prefs.getBoolean("hidden", false); }
    int seconds() { return prefs.getInt("seconds", 10); }
    boolean includes(long photo) { return photos.contains(photo); }

    void toggleHidden() { prefs.edit().putBoolean("hidden", !hidden()).apply(); }

    void nextInterval() {
        int seconds = seconds();
        prefs.edit().putInt("seconds", seconds == 10 ? 30 : seconds == 30 ? 60 : 10).apply();
    }

    void toggle(long photo, String digest) {
        SharedPreferences.Editor edit = prefs.edit();
        if (photos.remove(Long.valueOf(photo))) edit.remove("image_" + photo);
        else {
            photos.add(photo);
            edit.putString("image_" + photo, digest);
        }
        edit.putString("photos", android.text.TextUtils.join(",", photos)).apply();
    }

    void clear() {
        photos.clear();
        prefs.edit().clear().apply();
    }

    Bitmap load(Context context, int index) {
        long photo = photos.get(index);
        Bitmap image = PhotoFrame.load(context, photo);
        if (image == null || !fingerprint(image).equals(prefs.getString("image_" + photo, ""))) return null;
        return image;
    }

    // A media library ID can be reused. Show only the image that was previewed.
    static String fingerprint(Bitmap image) {
        try {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            int[] pixels = new int[image.getWidth()];
            ByteBuffer row = ByteBuffer.allocate(pixels.length * 4);
            hash.update(ByteBuffer.allocate(8).putInt(image.getWidth()).putInt(image.getHeight()).array());
            for (int y = 0; y < image.getHeight(); y++) {
                image.getPixels(pixels, 0, pixels.length, 0, y, pixels.length, 1);
                row.asIntBuffer().put(pixels);
                hash.update(row.array());
            }
            return Base64.encodeToString(hash.digest(), Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }
}
