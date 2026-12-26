package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Release summaries bundled with the installed launcher. */
public final class LauncherHistoryActivity extends CardActivity {
    private JSONArray releases;
    private TextView filter;
    private LinearLayout list;
    private int count;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("What's new in Fire TV UI");
        try (BufferedReader input = new BufferedReader(new InputStreamReader(
                getAssets().open("launcher-history.json"), "UTF-8"))) {
            releases = new JSONArray(input.readLine());
        } catch (IOException | JSONException e) {
            card.addView(text("Release history is unavailable. Press Back to return to Updates.", 17, MUTED));
            return;
        }
        card.addView(text("Choose your previous version or select a release to read the changes.", 16, MUTED));
        filter = button("", new View.OnClickListener() {
            @Override public void onClick(View view) { chooseVersion(); }
        });
        addButton(card, filter);
        list = scrollBody();
        showReleases(state == null ? releases.length() : state.getInt("count", releases.length()));
        filter.requestFocus();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("count", count);
        super.onSaveInstanceState(state);
    }

    private String previous(int length) {
        return length == releases.length() ? "1.162.0" : releases.optJSONObject(length).optString("version");
    }

    private void chooseVersion() {
        String[] versions = new String[releases.length()];
        for (int i = 0; i < versions.length; i++) versions[i] = previous(i + 1);
        new AlertDialog.Builder(this).setTitle("Which version did you use before?")
                .setSingleChoiceItems(versions, count - 1, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int index) {
                        dialog.dismiss();
                        showReleases(index + 1);
                        list.getChildAt(0).requestFocus();
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void showReleases(int length) {
        count = length;
        filter.setText("Since " + previous(count) + "    |    " + count + (count == 1 ? " release" : " releases"));
        list.removeAllViews();
        for (int i = 0; i < count; i++) {
            final JSONObject note = releases.optJSONObject(i);
            final String version = note.optString("version");
            String label = version + (i == 0 ? "   Installed" : "") + "\n" + note.optString("summary");
            addButton(list, button(label, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    new AlertDialog.Builder(LauncherHistoryActivity.this)
                            .setTitle("Fire TV UI " + version).setMessage(note.optString("changes"))
                            .setPositiveButton("Close", null).show();
                }
            }));
        }
    }
}
