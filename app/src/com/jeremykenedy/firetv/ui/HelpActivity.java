package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class HelpActivity extends CardActivity {
    private static final String CREDITS = "Android SDK, AndroidX Libraries, Jetpack Compose and Material Components\n"
            + "Copyright © Google LLC\n\nKotlin and Kotlin Coroutines\nCopyright © JetBrains\n\n"
            + "Coil Image Loading Library\nCopyright © Coil Contributors\n\n"
            + "These components use the Apache License 2.0. All trademarks and application names belong to their respective owners.";
    private final ExecutorService images = Executors.newSingleThreadExecutor();
    private Future<?> pending;
    private LinearLayout topics;
    private TextView heading, explanation, hint;
    private ImageView example;
    private int selected;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Help");
        LinearLayout columns = new LinearLayout(this);
        card.addView(columns, new LinearLayout.LayoutParams(-1, 0, 1));
        ScrollView list = new ScrollView(this);
        columns.addView(list, new LinearLayout.LayoutParams(0, -1, 1));
        topics = new LinearLayout(this);
        topics.setOrientation(LinearLayout.VERTICAL);
        list.addView(topics);
        LinearLayout guide = new LinearLayout(this);
        guide.setOrientation(LinearLayout.VERTICAL);
        guide.setPadding(dp(24), 0, 0, 0);
        columns.addView(guide, new LinearLayout.LayoutParams(0, -1, 2));
        heading = text("", 22, focusColor());
        guide.addView(heading);
        explanation = text("", 17, INK);
        explanation.setPadding(0, dp(6), 0, dp(10));
        guide.addView(explanation);
        example = new ImageView(this);
        guide.addView(example, new LinearLayout.LayoutParams(-1, 0, 1));
        hint = text("", 15, MUTED);
        hint.setPadding(0, dp(8), 0, 0);
        guide.addView(hint);

        topic("App focus", "Make the selected app easier to see", "Open UI settings > App Icons > App hover and focus. "
                + "Adjust how much the selected tile grows, its shadow and the opacity of its border.", "app-focus");
        topic("App icons", "Change one icon", "Hold Select on a tile and choose Change Icon. "
                + "Choose a category, then select an image. Choose Use factory icon to restore the original artwork.", "built-in");
        topic("Wallpaper", "Set a picture, slideshow or video", "Open Theme and wallpaper. For a slideshow, choose Custom image, "
                + "then Select Multiple. For a video wallpaper, choose Custom Video. Keep the files on your TV.", "wallpaper");
        topic("Widgets", "Add a widget to Home", "Enable widgets under UI settings > Widgets. Choose Add Widget on Home. "
                + "Find Clock and Weather or Year Progress, then choose Add or Add Small.", "widgets");
        topic("Featured cards", "Choose what appears on Home", "Open UI settings > Cards > Featured card setup. "
                + "Choose sources or hide a title. Some apps do not share recommendations with the launcher.", "featured-cards");
        topic("Appearance", "Increase contrast or reduce motion", "Open Theme and wallpaper > Backgrounds and overlays. "
                + "Choose High contrast in Appearance presets or turn on Reduce motion to pause effects.", "contrast-panel");
        topic("Screensavers", "Try a screensaver", "In Screensavers, choose Preview to try a saver without changing the active one. "
                + "Choose Set active to switch. If permission is missing, follow the setup steps on the TV.", "activate");
        topic("App buttons", "Test a printed app shortcut", "Open Remote controls > Remote buttons. Test the printed button first. "
                + "If its factory app opens, Fire OS may control it. Learn works only for buttons the launcher receives.", "learn-shortcut");
        topic("Updates", "Check one app", "In Updates, move down to Check this app and press Select. "
                + "Press Right for release details and Left to return. Select Install update to start installation.", "updates-normal");
        topic("Backups", "Keep a copy of your settings", "In Backup/Restore, choose Save backup on TV. "
                + "Keep your pictures and videos separately. Restore saved TV backup replaces your current settings.", "backup");
        topic("Credits", "Licenses and credits", "Select to read the software credits. "
                + "Screensaver preview credits are available in Advanced.", null);
        selected = state == null ? 0 : state.getInt("topic");
        topics.getChildAt(selected).requestFocus();
    }

    private void topic(final String label, final String title, final String instructions, final String file) {
        final TextView item = button(label, new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (file == null) {
                    new AlertDialog.Builder(HelpActivity.this).setTitle(title).setMessage(CREDITS)
                            .setPositiveButton("Close", null).show();
                } else {
                    Dialog dialog = new Dialog(HelpActivity.this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
                    ImageView full = new ImageView(HelpActivity.this);
                    full.setContentDescription(title);
                    LinearLayout page = new LinearLayout(HelpActivity.this);
                    page.setOrientation(LinearLayout.VERTICAL);
                    TextView caption = text(label + " example. Press Back to close.", 17, INK);
                    caption.setGravity(android.view.Gravity.CENTER);
                    caption.setPadding(dp(12), dp(10), dp(12), dp(10));
                    page.addView(caption, new LinearLayout.LayoutParams(-1, -2));
                    page.addView(full, new LinearLayout.LayoutParams(-1, 0, 1));
                    dialog.setContentView(page);
                    dialog.show();
                    load(file, full);
                }
            }
        });
        final View.OnFocusChangeListener style = item.getOnFocusChangeListener();
        item.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View view, boolean focused) {
                style.onFocusChange(view, focused);
                if (!focused) return;
                selected = topics.indexOfChild(item);
                heading.setText(title);
                explanation.setText(instructions);
                hint.setText(file == null ? "Select for credits. Back returns to Settings."
                        : "Select to enlarge the example. Back returns to Settings.");
                example.setImageDrawable(null);
                example.setContentDescription(file == null ? null : label + " example");
                if (pending != null) pending.cancel(false);
                if (file != null) pending = load(file, example);
            }
        });
        addButton(topics, item);
    }

    private Future<?> load(final String file, final ImageView target) {
        final int topic = selected;
        return images.submit(new Runnable() {
            @Override public void run() {
                try (InputStream stream = getAssets().open("help/" + file + ".png")) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = target == example ? 2 : 1;
                    final Bitmap bitmap = BitmapFactory.decodeStream(stream, null, options);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (!isDestroyed() && selected == topic) target.setImageBitmap(bitmap);
                        }
                    });
                } catch (IOException unavailable) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (!isDestroyed() && selected == topic) hint.setText("Example unavailable. Back returns to Settings.");
                        }
                    });
                }
            }
        });
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("topic", selected);
        super.onSaveInstanceState(state);
    }

    @Override protected void onDestroy() {
        images.shutdownNow();
        super.onDestroy();
    }
}
