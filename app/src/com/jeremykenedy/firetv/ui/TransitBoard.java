package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.net.Uri;
import android.text.InputFilter;
import android.text.InputType;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

final class TransitBoard {
    private static final Executor WORKER = Executors.newSingleThreadExecutor();
    private static final String API = "https://api.transitous.org/api/";
    private final Activity activity;
    private AlertDialog dialog;

    TransitBoard(Activity activity) { this.activity = activity; }

    void close() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
    }

    void search() {
        final EditText input = new EditText(activity);
        input.setSingleLine();
        input.setHint("Station and city");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        dialog = new AlertDialog.Builder(activity).setTitle("Find transit departures")
                .setMessage("Search sends this text to Transitous. Selecting a station sends its stop ID. "
                        + "Your trip stays on this TV.\nTransitous and © OpenStreetMap contributors")
                .setView(input).setNegativeButton("Cancel", null)
                .setNeutralButton("Sources", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) { sources(); }
                }).setPositiveButton("Search", null).show();
        View submit = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(submit.getId());
        submit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String text = input.getText().toString().trim();
                if (text.length() < 2) {
                    input.setError("Enter at least two characters");
                    input.requestFocus();
                    return;
                }
                close();
                load("v1/geocode?type=STOP&text=" + Uri.encode(text), null);
            }
        });
        input.requestFocus();
    }

    private void sources() {
        TextView links = new TextView(activity);
        links.setPadding(40, 24, 40, 24);
        links.setAutoLinkMask(android.text.util.Linkify.WEB_URLS);
        links.setText("Transitous data sources\nhttps://transitous.org/sources/\n\n"
                + "© OpenStreetMap contributors\nhttps://www.openstreetmap.org/copyright");
        links.setMovementMethod(LinkMovementMethod.getInstance());
        dialog = new AlertDialog.Builder(activity).setTitle("Transit data")
                .setView(links).setPositiveButton("Close", null).show();
    }

    private void load(final String path, final Transit.Stop stop) {
        final AlertDialog waiting = new AlertDialog.Builder(activity)
                .setMessage(stop == null ? "Finding stations..." : "Checking departures...")
                .setNegativeButton("Cancel", null).show();
        dialog = waiting;
        WORKER.execute(new Runnable() {
            @Override public void run() {
                String data;
                try {
                    String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
                    data = WidgetData.get(API + path, 524288, 15000,
                            "Fire TV UI/" + version + " (https://github.com/jeremykenedy/fire-tv-ui)");
                } catch (Exception unavailable) {
                    data = null;
                }
                final String response = data;
                activity.runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (dialog != waiting || !waiting.isShowing()) return;
                        close();
                        try {
                            if (response == null) unavailable();
                            else if (stop == null) choose(Transit.stops(response));
                            else show(stop, Transit.departures(response));
                        } catch (org.json.JSONException invalid) {
                            unavailable();
                        }
                    }
                });
            }
        });
    }

    private void unavailable() {
        dialog = new AlertDialog.Builder(activity).setTitle("Transitous unavailable")
                .setMessage("Try again later. Your trip is unchanged.").setPositiveButton("Close", null).show();
    }

    private void choose(final List<Transit.Stop> stops) {
        AlertDialog.Builder options = new AlertDialog.Builder(activity).setTitle("Choose a station")
                .setNegativeButton("Cancel", null);
        if (stops.isEmpty()) {
            options.setMessage("No stations found. Try a station name and city.");
        } else {
            String[] labels = new String[stops.size()];
            for (int i = 0; i < labels.length; i++) labels[i] = stops.get(i).label;
            options.setItems(labels, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int which) { departures(stops.get(which)); }
            });
        }
        dialog = options.show();
    }

    private void departures(Transit.Stop stop) {
        load("v6/stoptimes?n=8&stopId=" + Uri.encode(stop.id), stop);
    }

    private void show(final Transit.Stop stop, List<String> rows) {
        String checked = DateTimeFormatter.ofPattern("HH:mm z").format(ZonedDateTime.now());
        AlertDialog.Builder result = new AlertDialog.Builder(activity).setTitle(stop.label)
                .setPositiveButton("Close", null)
                .setNegativeButton("Refresh", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) { departures(stop); }
                });
        String header = "Transitous   |   Checked " + checked;
        if (rows.isEmpty()) result.setMessage(header + "\nNo upcoming departures reported.");
        else result.setMessage(header + "\n\n" + android.text.TextUtils.join("\n\n", rows));
        dialog = result.show();
    }
}
