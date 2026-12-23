package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore.Images.Media;
import android.provider.Settings;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class PhotoFrameActivity extends CardActivity {
    private String id;
    private SharedPreferences prefs;
    private TextView message;
    private boolean loading;
    private Slideshow slides;
    private TextView visibility, interval, clear;

    private static final class Photo {
        final long number;
        final String name;

        Photo(long number, String name) {
            this.number = number;
            this.name = name;
        }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        prefs = getSharedPreferences("photo_frames", MODE_PRIVATE);
        if (getIntent().getBooleanExtra("slideshow", false)) slides = new Slideshow(this, id);
        title(slides == null ? "Photo Frame" : "Household slideshow");
        LinearLayout body = scrollBody();
        message = text("Pick a local photo to show everyone who uses this TV. Android may grant access to your whole photo library.", 17, MUTED);
        message.setPadding(0, 0, 0, dp(12));
        body.addView(message);
        TextView choose = button(slides == null ? "Choose a photo" : "Add or remove a photo", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (PhotoFrame.allowed(PhotoFrameActivity.this)) browse();
                else requestPermissions(PhotoFrame.permissions(), 1);
            }
        });
        addButton(body, choose);
        if (slides != null) slideshowControls(body);
        else if (prefs.contains(id)) addButton(body, button("Clear photo", new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().remove(id).apply();
                finish();
            }
        }));
        addButton(body, button("Manage photo access", new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName())));
                } catch (RuntimeException unavailable) {
                    message.setText("Open Apps in your TV settings to change photo access.");
                }
            }
        }));
        choose.requestFocus();
    }

    private void slideshowControls(LinearLayout body) {
        visibility = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                slides.toggleHidden();
                summary();
            }
        });
        addButton(body, visibility);
        interval = button("", new View.OnClickListener() {
            @Override public void onClick(View v) {
                slides.nextInterval();
                summary();
            }
        });
        addButton(body, interval);
        clear = button("Clear slideshow", new View.OnClickListener() {
            @Override public void onClick(View v) {
                AlertDialog prompt = new AlertDialog.Builder(PhotoFrameActivity.this)
                        .setTitle("Remove all photos from this slideshow?")
                        .setMessage("The files stay on this TV.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Clear", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                slides.clear();
                                finish();
                            }
                        }).show();
                prompt.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
            }
        });
        addButton(body, clear);
        summary();
    }

    private void summary() {
        message.setText(slides.size() + " selected. " + (slides.hidden() ? "Photos are hidden on Home."
                : "Everyone using this TV can see the selected photos on Home.")
                + " Android may grant access to your whole photo library.");
        visibility.setText(slides.hidden() ? "Show photos on Home" : "Hide photos on Home");
        interval.setText("Change every " + slides.seconds() + " seconds");
        clear.setVisibility(slides.size() > 0 ? View.VISIBLE : View.GONE);
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code != 1) return;
        if (PhotoFrame.allowed(this)) browse();
        else message.setText("Photo access is off. Choose Manage photo access to review permissions.");
    }

    private void browse() {
        if (loading) return;
        loading = true;
        message.setText("Looking for albums...");
        PhotoFrame.WORKER.execute(new Runnable() {
            @Override public void run() {
                final Map<String, List<Photo>> albums = new TreeMap<>();
                String[] columns = {Media._ID, Media.DISPLAY_NAME, Media.BUCKET_DISPLAY_NAME};
                try (Cursor cursor = getContentResolver().query(PhotoFrame.IMAGES, columns,
                        null, null, Media.DATE_ADDED + " DESC")) {
                    while (cursor != null && cursor.moveToNext()) {
                        String album = cursor.getString(2);
                        if (album == null) album = "Other photos";
                        if (!albums.containsKey(album)) albums.put(album, new ArrayList<Photo>());
                        albums.get(album).add(new Photo(cursor.getLong(0), cursor.getString(1)));
                    }
                } catch (RuntimeException unavailable) {
                    albums.clear();
                }
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        loading = false;
                        if (isFinishing() || isDestroyed()) return;
                        if (albums.isEmpty()) {
                            message.setText("No accessible photos. Check photo access or add an image to Pictures.");
                            return;
                        }
                        if (slides != null) summary();
                        else message.setText("Preview a photo before showing it on Home.");
                        final String[] names = albums.keySet().toArray(new String[0]);
                        new AlertDialog.Builder(PhotoFrameActivity.this).setTitle("Albums").setItems(names,
                                new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int index) {
                                        choosePhoto(names[index], albums.get(names[index]));
                                    }
                                }).show();
                    }
                });
            }
        });
    }

    private void choosePhoto(String album, final List<Photo> photos) {
        String[] names = new String[photos.size()];
        for (int i = 0; i < names.length; i++) names[i] = photos.get(i).name;
        new AlertDialog.Builder(this).setTitle(album).setItems(names, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int index) { preview(photos.get(index)); }
        }).show();
    }

    private void preview(final Photo photo) {
        loading = true;
        message.setText("Loading preview...");
        PhotoFrame.WORKER.execute(new Runnable() {
            @Override public void run() {
                final Bitmap bitmap = PhotoFrame.load(PhotoFrameActivity.this, photo.number);
                final String digest = slides != null && bitmap != null ? Slideshow.fingerprint(bitmap) : null;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        loading = false;
                        if (isFinishing() || isDestroyed()) return;
                        if (bitmap == null) {
                            message.setText("Cannot open this image. Check access or choose a different photo.");
                            return;
                        }
                        if (slides != null) summary();
                        else message.setText("Choose a photo to change this frame.");
                        String action = slides == null ? "Use photo" : slides.includes(photo.number)
                                ? "Remove from slideshow" : "Add to slideshow";
                        ImageView image = new ImageView(PhotoFrameActivity.this);
                        image.setAdjustViewBounds(true);
                        image.setMaxHeight(dp(220));
                        image.setImageBitmap(bitmap);
                        AlertDialog prompt = new AlertDialog.Builder(PhotoFrameActivity.this).setTitle(photo.name).setView(image)
                                .setNegativeButton("Cancel", null)
                                .setPositiveButton(action, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) {
                                        if (slides != null) {
                                            slides.toggle(photo.number, digest);
                                            summary();
                                            return;
                                        }
                                        prefs.edit().putLong(id, photo.number).apply();
                                        finish();
                                    }
                                }).show();
                        if (slides != null) prompt.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
                    }
                });
            }
        });
    }
}
