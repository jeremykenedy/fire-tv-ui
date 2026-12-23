package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.widget.ImageView;
import java.util.concurrent.Future;

final class SlideshowView extends HomeWidget implements Runnable {
    private final String id;
    private final ImageView image;
    private int generation, next;
    private Future<?> request;

    SlideshowView(Context context, String id) {
        super(context);
        this.id = id;
        image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setContentDescription("Household slideshow");
        addView(image, new LayoutParams(-1, -1));
        status.setText("Slideshow");
        detail.setText("Select to set up");
        display(null, "Choose photos");
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) run();
        else cancel();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (hasWindowFocus()) run();
    }

    @Override protected void onDetachedFromWindow() {
        cancel();
        super.onDetachedFromWindow();
    }

    private void cancel() {
        generation++;
        removeCallbacks(this);
        if (request != null) request.cancel(true);
        image.setImageDrawable(null);
    }

    @Override public void run() {
        generation++;
        removeCallbacks(this);
        if (request != null) request.cancel(true);
        final Context context = getContext().getApplicationContext();
        final Slideshow slides = new Slideshow(context, id);
        if (slides.size() == 0 || slides.hidden() || !PhotoFrame.allowed(context)) {
            display(null, slides.size() == 0 ? "Choose photos" : slides.hidden() ? "Photos hidden" : "Check access");
            return;
        }
        final int current = generation;
        final int first = next % slides.size();
        request = PhotoFrame.WORKER.submit(new Runnable() {
            @Override public void run() {
                for (int i = 0; i < slides.size(); i++) {
                    if (Thread.currentThread().isInterrupted()) return;
                    final int index = (first + i) % slides.size();
                    final Bitmap bitmap = slides.load(context, index);
                    if (bitmap == null && i + 1 < slides.size()) continue;
                    post(new Runnable() {
                        @Override public void run() {
                            if (generation != current || !hasWindowFocus()) return;
                            display(bitmap, "No photos");
                            next = index + 1;
                            if (bitmap != null && slides.size() > 1) {
                                postDelayed(SlideshowView.this, slides.seconds() * 1000L);
                            }
                        }
                    });
                    return;
                }
            }
        });
    }

    private void display(Bitmap bitmap, String message) {
        int labels = bitmap == null ? VISIBLE : GONE;
        status.setVisibility(labels);
        title.setVisibility(labels);
        detail.setVisibility(labels);
        title.setText(message);
        image.setVisibility(bitmap == null ? GONE : VISIBLE);
        image.setImageBitmap(bitmap);
    }
}
