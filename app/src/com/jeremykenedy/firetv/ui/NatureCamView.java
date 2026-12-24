package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.widget.ImageView;

final class NatureCamView extends StatusWidget implements NatureCam.Listener {
    private final NatureCam webcam;
    private final ImageView photo;

    NatureCamView(Context context, String id) {
        super(context, 60000);
        webcam = new NatureCam(context, id);
        photo = new ImageView(context);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        addView(photo, 2, new LayoutParams(-1, 0, 1));
        display(webcam.selected(), null, true);
    }

    @Override void update() {
        webcam.load(false, this);
    }

    @Override protected void onDetachedFromWindow() {
        webcam.cancel();
        super.onDetachedFromWindow();
    }

    @Override public void display(ParkCamera camera, NatureCam.Frame frame, boolean loading) {
        boolean ready = frame != null && frame.available();
        status.setText(camera == null ? "Nature webcams" : camera.label);
        title.setVisibility(ready ? GONE : VISIBLE);
        title.setText(camera == null ? "Choose a camera" : loading ? "Updating..." : "Unavailable");
        detail.setText(ready ? "NPS " + frame.stamp()
                : camera == null ? "Select to set up" : "Select for details");
        photo.setVisibility(ready ? VISIBLE : GONE);
        photo.setContentDescription(camera == null ? null : camera.label + " webcam");
        photo.setImageBitmap(ready ? frame.image : null);
    }
}
