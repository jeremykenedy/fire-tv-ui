package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.widget.ImageView;

final class RadarView extends StatusWidget implements Radar.Listener {
    private final Radar radar;
    private final ImageView map;

    RadarView(Context context, String id) {
        super(context, 60000);
        radar = new Radar(context, id);
        map = new ImageView(context);
        map.setScaleType(ImageView.ScaleType.FIT_CENTER);
        addView(map, 2, new LayoutParams(-1, 0, 1));
        display(radar.region(), null, true);
    }

    @Override void update() {
        radar.load(false, this);
    }

    @Override protected void onDetachedFromWindow() {
        radar.cancel();
        super.onDetachedFromWindow();
    }

    @Override public void display(RadarRegion region, Radar.Frame frame, boolean loading) {
        boolean ready = frame != null && frame.available();
        status.setText(region == null ? "Weather Radar" : region.label);
        title.setVisibility(ready ? GONE : VISIBLE);
        title.setText(region == null ? "Choose a region" : loading ? "Updating..." : "Unavailable");
        detail.setText(ready ? (frame.saved ? "Saved " : "NWS ") + frame.stamp()
                : region == null ? "Select to set up" : "Select for details");
        map.setVisibility(ready ? VISIBLE : GONE);
        map.setContentDescription(region == null ? null : region.label + " radar");
        map.setImageBitmap(ready ? frame.image : null);
    }
}
