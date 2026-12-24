package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class RecommendationCardsActivity extends CardActivity {
    private TextView report;
    private TextView toggle;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("App recommendation cards");
        LinearLayout body = scrollBody();
        body.addView(text("Show movie, show, video and music recommendations shared by your installed"
                + " apps, including Plex, Netflix, Tubi, Prime Video, Live TV, Fire IPTV, OwnTV,"
                + " OpenIPTV, Spotify, Luna, Sling, AirPlay, News, Hulu, Amazon Music and YouTube."
                + " An app must share a recommendation before a content card can appear.", 18, INK));
        body.addView(text("Android notification access is required. The listener ignores other apps"
                + " and other notification categories. Recommendations stay on this TV; card actions"
                + " use the original app's action. Hiding a card does not dismiss its notification.", 17, MUTED));
        report = text("", 18, INK);
        body.addView(report);
        toggle = button("", new View.OnClickListener() {
            @Override public void onClick(View view) {
            boolean next = !RecommendationService.enabled(RecommendationCardsActivity.this);
            try {
                RecommendationService.setEnabled(RecommendationCardsActivity.this, next);
                refresh();
            } catch (IllegalStateException unavailable) {
                report.setText("The recommendation setting could not be saved.");
            }
            }
        });
        addButton(body, toggle);
        addButton(body, button("Cards per app", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseApp(0); }
        }));
        addButton(body, button("Browse titles by app", new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(RecommendationCardsActivity.this, WhatToWatchActivity.class)
                        .putExtra(WhatToWatchActivity.BY_APP, true));
            }
        }));
        addButton(body, button("Manage notification access", new View.OnClickListener() {
            @Override public void onClick(View view) {
            try {
                Intent settings = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
                startActivity(settings);
            } catch (android.content.ActivityNotFoundException unavailable) {
                new android.app.AlertDialog.Builder(RecommendationCardsActivity.this).setTitle("Notification access")
                        .setMessage("This Fire TV does not expose the Android notification-access"
                                + " screen. Notification access must be configured through this TV's"
                                + " authorized ADB connection. No access has been changed.")
                        .setPositiveButton("OK", null).show();
            }
            }
        }));
        addButton(body, button("Refresh app recommendations", new View.OnClickListener() {
            @Override public void onClick(View view) {
                RecommendationService.refresh(RecommendationCardsActivity.this);
                report.postDelayed(new Runnable() {
                    @Override public void run() { refresh(); }
                }, 500);
            }
        }));
        addButton(body, button("Reload home cards", new View.OnClickListener() {
            @Override public void onClick(View view) {
            Intent home = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (home != null) {
                home.addCategory(Intent.CATEGORY_HOME);
                home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(home); finish();
            }
            }
        }));
        addButton(body, button("View cards available from each app", new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(RecommendationCardsActivity.this, CardSourcesActivity.class));
            }
        }));
        toggle.requestFocus();
    }

    @Override
    protected void onResume() { super.onResume(); refresh(); }

    private static String limitLabel(int count) {
        if (count == 0) return "Automatic";
        return count == 1 ? "1 card" : count + " cards";
    }

    private void chooseApp(int position) {
        List<String> apps = new ArrayList<>();
        for (String source : RecommendationRules.PACKAGES) {
            String app = RecommendationRules.label(source);
            if (!apps.contains(app)) apps.add(app);
        }
        Map<String, ?> settings = RecommendationService.preferences(this).getAll();
        String[] rows = new String[apps.size()];
        for (int i = 0; i < rows.length; i++) {
            String app = apps.get(i);
            rows[i] = app + ": " + limitLabel(RecommendationRules.limit(settings, app));
        }
        AlertDialog list = new AlertDialog.Builder(this)
                .setTitle("Cards per app")
                .setItems(rows, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        chooseLimit(apps.get(which), which);
                    }
                }).show();
        list.getListView().setSelection(position);
    }

    private void chooseLimit(String app, int position) {
        SharedPreferences settings = RecommendationService.preferences(this);
        int current = RecommendationRules.limit(settings.getAll(), app);
        int[] limits = RecommendationRules.LIMITS;
        String[] rows = new String[limits.length];
        int selected = 0;
        for (int i = 0; i < limits.length; i++) {
            rows[i] = limitLabel(limits[i]);
            if (limits[i] == current) selected = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(app + " recommendations")
                .setSingleChoiceItems(rows, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        SharedPreferences.Editor edit = settings.edit();
                        if (limits[which] == 0) edit.remove("limit." + app);
                        else edit.putInt("limit." + app, limits[which]);
                        if (!edit.commit()) {
                            dialog.dismiss();
                            report.setText("The recommendation limit could not be saved.");
                            return;
                        }
                        dialog.dismiss();
                        if (RecommendationService.enabled(RecommendationCardsActivity.this))
                            RecommendationService.refresh(RecommendationCardsActivity.this);
                        chooseApp(position);
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override public void onCancel(DialogInterface dialog) { chooseApp(position); }
                }).show();
    }

    private void refresh() {
        if (report == null) return;
        boolean access = RecommendationService.hasAccess(this);
        toggle.setText(RecommendationService.enabled(this) ? "App recommendation cards: ON" : "App recommendation cards: OFF");
        report.setText("\nNotification access: " + (access ? "allowed" : "not allowed")
                + "\n" + RecommendationService.status() + "\n");
    }
}
