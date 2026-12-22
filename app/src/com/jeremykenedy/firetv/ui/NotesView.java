package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.io.IOException;
import org.json.JSONException;

final class NotesView extends HomeWidget {
    NotesView(Context context) {
        super(context);
        status.setText("Notes and Lists");
        refresh();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) refresh();
    }

    private void refresh() {
        try {
            Notes notes = new Notes(getContext());
            int count = notes.entries.length();
            int left = notes.remaining();
            title.setText(count == 0 ? "Add a note" : count + (count == 1 ? " entry" : " entries"));
            detail.setText(left == 0 ? "Select to open" : left + (left == 1 ? " item left" : " items left"));
        } catch (IOException | JSONException failure) {
            title.setText("Unavailable");
            detail.setText("Select to retry");
        }
    }
}
