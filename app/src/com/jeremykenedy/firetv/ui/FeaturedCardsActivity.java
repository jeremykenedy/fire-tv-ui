package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.InputType;
import android.widget.EditText;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FeaturedCardsActivity extends CardActivity {
    private LinearLayout sources;
    private TextView enabled;
    private TextView artwork;
    private TextView size;
    private TextView rotation;
    private TextView status;
    private int generation;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Featured cards");
        LinearLayout body = scrollBody();
        body.addView(
                text(
                        "Show recommendations and Continue Watching published by compatible apps."
                                + " Amazon Home recommendations use a separate service. Installed"
                                + " Netflix or Prime apps do not guarantee a card feed here.",
                        18,
                        MUTED));
        enabled =
                button(
                        "",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                boolean hidden =
                                        DeviceSettings.prefs(FeaturedCardsActivity.this)
                                                .getBoolean("hide_watch_next", false);
                                if (DeviceSettings.prefs(FeaturedCardsActivity.this)
                                        .edit()
                                        .putBoolean("hide_watch_next", !hidden)
                                        .commit()) labels();
                                else status.setText("The card setting could not be saved.");
                            }
                        });
        addButton(body, enabled);
        addButton(body, button("Arrange widgets and cards", new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) {
                startActivity(new Intent(FeaturedCardsActivity.this, FeedOrderActivity.class));
            }
        }));
        artwork =
                button(
                        "",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                boolean fit = fit(FeaturedCardsActivity.this);
                                if (DeviceSettings.prefs(FeaturedCardsActivity.this)
                                        .edit()
                                        .putBoolean("featured_artwork_fit", !fit)
                                        .commit()) labels();
                                else status.setText("The artwork setting could not be saved.");
                            }
                        });
        addButton(body, artwork);
        size = button("", new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) { chooseSize(); }
        });
        addButton(body, size);
        rotation =
                button(
                        "",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                startActivity(new Intent(FeaturedCardsActivity.this, CardTimersActivity.class));
                            }
                        });
        addButton(body, rotation);
        body.addView(text("Each app or channel stays in place and rotates its own visible titles. Manual only stops automatic title changes.", 17, MUTED));

        addButton(
                body,
                button(
                        "Hidden cards",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                startActivity(
                                        new Intent(
                                                FeaturedCardsActivity.this,
                                                HiddenCardsActivity.class));
                            }
                        }));
        addButton(
                body,
                button(
                        "Connect your own Plex library",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                startActivity(
                                        new Intent(
                                                FeaturedCardsActivity.this,
                                                PlexCardsActivity.class));
                            }
                        }));
        addButton(body, button("App recommendation cards", new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View view) {
                startActivity(new Intent(FeaturedCardsActivity.this, RecommendationCardsActivity.class));
            }
        }));
        addButton(
                body,
                button(
                        "Refresh sources",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                readSources();
                            }
                        }));
        addButton(
                body,
                button(
                        "Source details and refresh",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                startActivity(
                                        new Intent(
                                                FeaturedCardsActivity.this,
                                                CardSourcesActivity.class));
                            }
                        }));
        addButton(
                body,
                button(
                        "Reload home cards",
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                FeaturedCardMenu.reload(FeaturedCardsActivity.this);
                            }
                        }));
        status = text("Reading card sources...", 17, MUTED);
        body.addView(status);
        sources = new LinearLayout(this);
        sources.setOrientation(LinearLayout.VERTICAL);
        body.addView(sources);
        body.addView(
                text(
                        "Select a featured card or press Menu for Open and card controls."
                                + " Hide this title removes the current item; Hide cards from an app"
                                + " hides all of that app's feeds. Changes are saved.",
                        17,
                        MUTED));
        labels();
        enabled.requestFocus();
        readSources();
    }

    @Override protected void onResume() { super.onResume(); labels(); }

    public static boolean fit(android.content.Context context) {
        return DeviceSettings.prefs(context).getBoolean("featured_artwork_fit", true);
    }

    private void labels() {
        enabled.setText(
                "Featured cards: "
                        + (DeviceSettings.prefs(this).getBoolean("hide_watch_next", false)
                                ? "Off"
                                : "On"));
        artwork.setText("Artwork: " + (fit(this) ? "Fit entire image" : "Fill card (crop edges)"));
        size.setText("Channel card size: " + FeaturedCardSize.label(this));
        rotation.setText(
                "Card timers: "
                        + FeaturedCardTiming.label(
                                DeviceSettings.prefs(this).getInt(FeaturedCardTiming.SETTING, 8)));
    }

    private void chooseSize() {
        new AlertDialog.Builder(this).setTitle("Channel card size")
                .setSingleChoiceItems(FeaturedCardSize.LABELS, FeaturedCardSize.selected(this), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (which == 4) { dialog.dismiss(); customSize(); return; }
                        try {
                            FeaturedCardSize.preset(FeaturedCardsActivity.this, which);
                            labels(); dialog.dismiss(); size.requestFocus();
                        } catch (RuntimeException failure) { error(failure); }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void customSize() {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        final EditText width = sizeInput("Width (240 to 600 dp)", FeaturedCardSize.WIDTH, 400);
        final EditText height = sizeInput("Height (135 to 300 dp)", FeaturedCardSize.HEIGHT, 210);
        fields.addView(width); fields.addView(height);
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Custom channel card size")
                .setMessage("Width: 240 to 600 dp. Height: 135 to 300 dp. Widgets keep their own size.")
                .setView(fields).setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface ignored) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new android.view.View.OnClickListener() {
                    @Override public void onClick(android.view.View view) {
                        try {
                            int w = Integer.parseInt(width.getText().toString().trim());
                            int h = Integer.parseInt(height.getText().toString().trim());
                            if (!FeaturedCardSize.valid(w, h)) throw new NumberFormatException();
                            FeaturedCardSize.save(FeaturedCardsActivity.this, w, h);
                            labels(); dialog.dismiss(); size.requestFocus();
                        } catch (NumberFormatException invalid) {
                            width.setError("Width: 240 to 600 dp. Height: 135 to 300 dp."); width.requestFocus();
                        } catch (RuntimeException failure) { error(failure); }
                    }
                });
            }
        });
        dialog.show();
    }

    private EditText sizeInput(String hint, String key, int fallback) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true); input.setHint(hint);
        Object value = DeviceSettings.prefs(this).getAll().get(key);
        input.setText(String.valueOf(value instanceof Integer ? value : fallback));
        input.selectAll();
        return input;
    }

    private void readSources() {
        final int request = ++generation;
        status.setText("Reading card sources...");
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                Map<String, Integer> counts = new LinkedHashMap<>();
                                int failed = 0;
                                for (String table :
                                        new String[] {"preview_program", "watch_next_program"}) {
                                    try (Cursor cursor =
                                            getContentResolver()
                                                    .query(
                                                            Uri.parse(
                                                                    "content://android.media.tv/"
                                                                            + table),
                                                            new String[] {
                                                                "package_name",
                                                                "title",
                                                                "internal_provider_id",
                                                                "content_id",
                                                                "intent_uri",
                                                                "internal_provider_data"
                                                            },
                                                            null,
                                                            null,
                                                            null)) {
                                        if (cursor == null) {
                                            failed++;
                                            continue;
                                        }
                                        while (cursor.moveToNext()) {
                                            String source = RecommendationSources.row(FeaturedCardsActivity.this, cursor);
                                            if (source == null || source.isEmpty()) continue;
                                            Integer old = counts.get(source);
                                            counts.put(source, old == null ? 1 : old + 1);
                                            HiddenCards.visible(
                                                    FeaturedCardsActivity.this,
                                                    cursor,
                                                    "watch_next_program".equals(table));
                                        }
                                    } catch (Exception unavailable) {
                                        failed++;
                                    }
                                }
                                final int unavailable = failed;
                                runOnUiThread(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                if (isFinishing()
                                                        || isDestroyed()
                                                        || request != generation) return;
                                                sources.removeAllViews();
                                                status.setText(
                                                        unavailable > 0
                                                                ? "Some sources could not be read."
                                                                        + " Open Source details for"
                                                                        + " permission or provider"
                                                                        + " errors."
                                                                : counts.isEmpty()
                                                                        ? "No compatible cards have"
                                                                              + " been published."
                                                                              + " Open a compatible"
                                                                              + " app and use its"
                                                                              + " recent channels"
                                                                              + " or recommendations,"
                                                                              + " then refresh."
                                                                              + " Your own Plex"
                                                                              + " library can be"
                                                                              + " connected"
                                                                              + " separately."
                                                                        : "Published sources. Show"
                                                                              + " or hide a source"
                                                                              + " without changing"
                                                                              + " its app tile:");
                                                for (Map.Entry<String, Integer> item :
                                                        counts.entrySet())
                                                    source(item.getKey(), item.getValue());
                                            }
                                        });
                            }
                        },
                        "read-featured-card-setup")
                .start();
    }

    private void source(String name, int count) {
        String label = RecommendationRules.label(name);
        try {
            if (label == null) label =
                    getPackageManager()
                            .getApplicationLabel(getPackageManager().getApplicationInfo(name, 0))
                            .toString();
        } catch (android.content.pm.PackageManager.NameNotFoundException missing) {
            label = "Unavailable app";
        }
        final String title = label + ": " + count + " published cards";
        TextView source =
                button(
                        title + (sourceHidden(name) ? " (hidden)" : " (shown)"),
                        new android.view.View.OnClickListener() {
                            @Override
                            public void onClick(android.view.View view) {
                                try {
                                    JSONObject all =
                                            new JSONObject(
                                                    DeviceSettings.prefs(FeaturedCardsActivity.this)
                                                            .getString("app_visibility", "{}"));
                                    JSONObject app = all.optJSONObject(name);
                                    if (app == null) app = new JSONObject();
                                    boolean hidden = app.optBoolean("hideWatchNext", false);
                                    app.put("hideWatchNext", !hidden);
                                    all.put(name, app);
                                    if (!DeviceSettings.prefs(FeaturedCardsActivity.this)
                                            .edit()
                                            .putString("app_visibility", all.toString())
                                            .commit()) throw new IllegalStateException();
                                    ((TextView) view)
                                            .setText(title + (!hidden ? " (hidden)" : " (shown)"));
                                } catch (Exception unavailable) {
                                    status.setText(
                                            "The source change could not be saved. Existing app"
                                                    + " settings were kept.");
                                }
                            }
                        });
        addButton(sources, source);
    }

    private boolean sourceHidden(String name) {
        try {
            JSONObject value =
                    new JSONObject(DeviceSettings.prefs(this).getString("app_visibility", "{}"))
                            .optJSONObject(name);
            return value != null && value.optBoolean("hideWatchNext", false);
        } catch (Exception unavailable) {
            return false;
        }
    }
}
