package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class RadarActivity extends CardActivity implements Radar.Listener, Runnable {
    private Radar radar;
    private TextView place, message, choose, refresh;
    private ImageView map;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        radar = new Radar(this, id);
        title("Weather Radar");
        LinearLayout row = new LinearLayout(this);
        card.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        ScrollView scroll = new ScrollView(this);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);
        place = text("", 21, INK);
        body.addView(place);
        message = text("", 17, MUTED);
        message.setPadding(0, dp(8), 0, dp(14));
        body.addView(message);
        choose = button("Choose a region", new View.OnClickListener() {
            @Override public void onClick(View v) { pick(); }
        });
        addButton(body, choose);
        refresh = button("Refresh", new View.OnClickListener() {
            @Override public void onClick(View v) { radar.load(true, RadarActivity.this); }
        });
        addButton(body, refresh);
        body.addView(text("NOAA National Weather Service\nChecks every five minutes while open. Map times are UTC. Use local alerts for warnings.", 15, MUTED));
        map = new ImageView(this);
        map.setScaleType(ImageView.ScaleType.FIT_CENTER);
        map.setPadding(dp(16), 0, 0, 0);
        row.addView(map, new LinearLayout.LayoutParams(0, -1, 1.3f));
        choose.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (radar != null) run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        if (radar != null) radar.cancel();
        super.onPause();
    }

    @Override public void run() {
        radar.load(false, this);
        card.postDelayed(this, 60000);
    }

    private void pick() {
        final RadarRegion[] choices = RadarRegion.values();
        String[] labels = new String[choices.length];
        for (int i = 0; i < choices.length; i++) labels[i] = choices[i].label;
        RadarRegion selected = radar.region();
        new AlertDialog.Builder(this).setTitle("Choose a radar region")
                .setSingleChoiceItems(labels, selected == null ? -1 : selected.ordinal(),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int index) {
                                dialog.dismiss();
                                radar.choose(choices[index]);
                                radar.load(false, RadarActivity.this);
                            }
                        }).show();
    }

    @Override public void display(RadarRegion region, Radar.Frame frame, boolean loading) {
        boolean ready = frame != null && frame.available();
        place.setText(region == null ? "Select a US radar map" : region.label);
        choose.setText(region == null ? "Choose a region" : "Change region");
        refresh.setVisibility(region == null ? View.GONE : View.VISIBLE);
        refresh.setText(loading ? "Updating..." : "Refresh");
        refresh.setClickable(!loading);
        map.setVisibility(ready ? View.VISIBLE : View.GONE);
        map.setContentDescription(region == null ? null : region.label + " radar");
        map.setImageBitmap(ready ? frame.image : null);
        if (region == null) message.setText("The weather service receives your selected region. No precise location is needed.");
        else if (ready) message.setText((frame.saved ? "Refresh failed. Saved map from " : "Map file updated at ") + frame.stamp());
        else message.setText(loading ? "Getting the latest map..." : "No recent map available. Select Refresh or try another region.");
    }
}
