package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.widget.ImageView;
import java.util.concurrent.Future;

final class PhotoFrameView extends HomeWidget {
    private final String id;
    private final ImageView image;
    private int generation;
    private Future<?> request;

    PhotoFrameView(Context context, String id) {
        super(context);
        this.id = id;
        image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription("Photo Frame");
        image.setVisibility(GONE);
        addView(image, new LayoutParams(-1, -1));
        status.setText("Photo Frame");
        title.setText("Choose a photo");
        detail.setText("Select to set up");
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) refresh();
        else cancel();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (hasWindowFocus()) refresh();
    }

    @Override protected void onDetachedFromWindow() {
        cancel();
        super.onDetachedFromWindow();
    }

    private void cancel() {
        generation++;
        if (request != null) request.cancel(true);
        image.setImageDrawable(null);
    }

    private void refresh() {
        cancel();
        final Context context = getContext().getApplicationContext();
        final long photo = context.getSharedPreferences("photo_frames", 0).getLong(id, -1);
        if (photo < 0) {
            show(null, "Choose a photo");
            return;
        }
        final int current = generation;
        request = PhotoFrame.WORKER.submit(new Runnable() {
            @Override public void run() {
                final Bitmap bitmap = PhotoFrame.load(context, photo);
                post(new Runnable() {
                    @Override public void run() {
                        if (current == generation) show(bitmap, "Photo unavailable");
                    }
                });
            }
        });
    }

    private void show(Bitmap bitmap, String message) {
        boolean empty = bitmap == null;
        title.setText(message);
        status.setVisibility(empty ? VISIBLE : GONE);
        title.setVisibility(empty ? VISIBLE : GONE);
        detail.setVisibility(empty ? VISIBLE : GONE);
        image.setImageBitmap(bitmap);
        image.setVisibility(empty ? GONE : VISIBLE);
    }
}
