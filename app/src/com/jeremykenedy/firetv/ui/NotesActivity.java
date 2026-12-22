package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.IOException;
import org.json.JSONException;
import org.json.JSONObject;

public final class NotesActivity extends CardActivity {
    private Notes notes;
    private LinearLayout body;
    private TextView message;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Notes and Lists");
        message = text("", 16, MUTED);
        message.setPadding(0, 0, 0, dp(10));
        card.addView(message);
        body = scrollBody();
        render(-1);
    }

    private void render(int focus) {
        body.removeAllViews();
        try {
            notes = new Notes(this);
            int count = notes.entries.length();
            message.setText(count >= Notes.LIMIT ? "List full. Delete an entry to add another."
                    : "Anyone using this TV can open these entries. They stay on this TV.");
            TextView target = null;
            for (int i = 0; i < count; i++) {
                final int index = i;
                final JSONObject entry = notes.entries.getJSONObject(i);
                String label = !entry.has("done") ? "Note" : entry.getBoolean("done") ? "Done" : "To do";
                TextView row = button(label + "    " + entry.getString("text"), new View.OnClickListener() {
                    @Override public void onClick(View v) { options(index, entry); }
                });
                addButton(body, row);
                if (i == focus) target = row;
            }
            if (count < Notes.LIMIT) {
                addButton(body, button("Add note", new View.OnClickListener() {
                    @Override public void onClick(View v) { edit(-1, false, null); }
                }));
                addButton(body, button("Add list item", new View.OnClickListener() {
                    @Override public void onClick(View v) { edit(-1, true, null); }
                }));
            }
            (target == null ? body.getChildAt(0) : target).requestFocus();
        } catch (IOException | JSONException failure) {
            body.removeAllViews();
            message.setText("Could not load notes. Your entries have not been changed.");
            addButton(body, button("Retry", new View.OnClickListener() {
                @Override public void onClick(View v) { render(-1); }
            }));
            body.getChildAt(0).requestFocus();
        }
    }

    private void options(final int index, final JSONObject entry) {
        String toggle = entry.optBoolean("done") ? "Mark unfinished" : "Mark done";
        String[] actions = entry.has("done") ? new String[]{toggle, "Edit", "Delete"} : new String[]{"Edit", "Delete"};
        new AlertDialog.Builder(this).setTitle("Entry options").setItems(actions, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                if (which == actions.length - 1) confirmDelete(index);
                else if (which == actions.length - 2) edit(index, entry.has("done"), entry);
                else save(index, entry.optString("text"), true, !entry.optBoolean("done"));
            }
        }).show();
    }

    private void edit(final int index, final boolean item, final JSONObject entry) {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(160)});
        if (entry != null) input.setText(entry.optString("text"));
        input.setSelection(input.length());
        input.setHint("Up to 160 characters");
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(item ? "List item" : "Note").setView(input)
                .setNegativeButton("Cancel", null).setPositiveButton("Save", null).show();
        View submit = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(submit.getId());
        submit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String text = input.getText().toString().trim();
                if (text.isEmpty()) {
                    input.setError("Enter some text");
                    input.requestFocus();
                    return;
                }
                dialog.dismiss();
                save(index, text, item, entry != null && entry.optBoolean("done"));
            }
        });
        input.requestFocus();
    }

    private void save(int index, String text, boolean item, boolean done) {
        try {
            JSONObject entry = new JSONObject().put("text", text);
            if (item) entry.put("done", done);
            if (index < 0) index = notes.entries.length();
            notes.entries.put(index, entry);
            persist(index);
        } catch (JSONException failure) {
            error(failure);
        }
    }

    private void confirmDelete(final int index) {
        AlertDialog confirm = new AlertDialog.Builder(this).setTitle("Delete this entry?").setMessage("This cannot be undone.")
                .setNegativeButton("Cancel", null).setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        notes.entries.remove(index);
                        persist(Math.min(index, notes.entries.length() - 1));
                    }
                }).show();
        confirm.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
    }

    private void persist(int index) {
        try {
            notes.save();
        } catch (IOException failure) {
            error(failure);
        }
        render(index);
    }
}
