package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.concurrent.Future;
import org.json.JSONArray;
import org.json.JSONObject;

final class DailyArtImage extends ImageView {
    interface Listener {
        void show(String title, String credit, String source);
    }

    private final Listener listener;
    private Future<?> request;
    private int generation;

    DailyArtImage(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        setScaleType(ScaleType.FIT_CENTER);
    }

    @Override protected void onDetachedFromWindow() {
        generation++;
        if (request != null) request.cancel(true);
        setImageDrawable(null);
        super.onDetachedFromWindow();
    }

    void load(final LocalDate day, final boolean thumbnail) {
        if (request != null) request.cancel(true);
        final int current = ++generation;
        final AssetManager assets = getContext().getAssets();
        request = PhotoFrame.WORKER.submit(new Runnable() {
            @Override public void run() {
                try {
                    JSONArray entries = catalog(assets);
                    int index = (int) Math.floorMod(day.toEpochDay(), (long) entries.length());
                    JSONObject entry = entries.getJSONObject(index);
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = thumbnail ? 2 : 1;
                    try (InputStream input = assets.open("daily-art/" + entry.getInt("id") + ".jpg")) {
                        Bitmap image = BitmapFactory.decodeStream(input, null, options);
                        if (image != null) {
                            display(current, image, entry.getString("title"),
                                    entry.getString("artist") + ", " + entry.getString("date"),
                                    entry.getString("source"));
                            return;
                        }
                    }
                } catch (Exception unavailable) { }
                display(current, null, "Art unavailable", "Try another day.", "");
            }
        });
    }

    private void display(final int current, final Bitmap bitmap, final String title,
            final String credit, final String source) {
        post(new Runnable() {
            @Override public void run() {
                if (current != generation) return;
                setImageBitmap(bitmap);
                setContentDescription(title + ". " + credit);
                listener.show(title, credit, source);
            }
        });
    }

    private static JSONArray catalog(AssetManager assets) throws Exception {
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(assets.open("daily-art/catalog.json"), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) json.append(line);
        }
        return new JSONArray(json.toString());
    }
}
