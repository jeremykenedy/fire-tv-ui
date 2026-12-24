package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class NatureCamActivity extends CardActivity implements NatureCam.Listener, Runnable {
    private NatureCam webcam;
    private TextView place, message, choose, refresh, clear;
    private ImageView photo;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        webcam = new NatureCam(this, id);
        title("Nature webcams");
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
        choose = button("Choose a camera", new View.OnClickListener() {
            @Override public void onClick(View v) { pick(); }
        });
        addButton(body, choose);
        refresh = button("Refresh", new View.OnClickListener() {
            @Override public void onClick(View v) { webcam.load(true, NatureCamActivity.this); }
        });
        addButton(body, refresh);
        clear = button("Turn off camera", new View.OnClickListener() {
            @Override public void onClick(View v) {
                webcam.choose(null);
                webcam.load(false, NatureCamActivity.this);
                choose.requestFocus();
            }
        });
        addButton(body, clear);
        body.addView(text("National Park Service, Glacier National Park\nChecks every five minutes while open. Cameras can be dark at night.", 15, MUTED));
        photo = new ImageView(this);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        photo.setPadding(dp(16), 0, 0, 0);
        row.addView(photo, new LinearLayout.LayoutParams(0, -1, 1.3f));
        choose.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (webcam != null) run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        if (webcam != null) webcam.cancel();
        super.onPause();
    }

    @Override public void run() {
        webcam.load(false, this);
        card.postDelayed(this, 60000);
    }

    private void pick() {
        final ParkCamera[] choices = ParkCamera.values();
        String[] labels = new String[choices.length];
        for (int i = 0; i < choices.length; i++) labels[i] = choices[i].label;
        ParkCamera selected = webcam.selected();
        new AlertDialog.Builder(this).setTitle("Glacier National Park")
                .setSingleChoiceItems(labels, selected == null ? -1 : selected.ordinal(),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int index) {
                                dialog.dismiss();
                                webcam.choose(choices[index]);
                                webcam.load(false, NatureCamActivity.this);
                            }
                        }).show();
    }

    @Override public void display(ParkCamera camera, NatureCam.Frame frame, boolean loading) {
        boolean ready = frame != null && frame.available();
        place.setText(camera == null ? "Glacier National Park" : camera.label);
        choose.setText(camera == null ? "Choose a camera" : "Change camera");
        refresh.setVisibility(camera == null ? View.GONE : View.VISIBLE);
        clear.setVisibility(refresh.getVisibility());
        refresh.setText(loading ? "Updating..." : ready ? "Refresh" : "Retry");
        refresh.setClickable(!loading);
        photo.setVisibility(ready ? View.VISIBLE : View.GONE);
        photo.setContentDescription(camera == null ? null : camera.label + " webcam");
        photo.setImageBitmap(ready ? frame.image : null);
        if (camera == null) message.setText("Choose a view to request snapshots from nps.gov.");
        else if (ready) message.setText("Source updated at " + frame.stamp());
        else if (loading) message.setText("Getting the latest photo...");
        else if (frame != null && frame.modified != 0) message.setText("No recent photo. Try another camera.");
        else message.setText("Camera unavailable. Check your connection or try another camera.");
    }
}
