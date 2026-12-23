package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ListView;

final class RemotePaging {
    private RemotePaging() {}

    static void enable(AlertDialog dialog) {
        final ListView list = dialog.getListView();
        list.setOnKeyListener(new View.OnKeyListener() {
            @Override public boolean onKey(View view, int code, KeyEvent event) {
                if (code != KeyEvent.KEYCODE_DPAD_LEFT && code != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                if (event.getAction() != KeyEvent.ACTION_DOWN) return true;
                int current = list.getSelectedItemPosition();
                if (current < 0 || !list.canScrollVertically(1) && !list.canScrollVertically(-1)) return true;
                // Keep one row of context, even when the TV uses larger text.
                int step = Math.max(1, list.getLastVisiblePosition() - list.getFirstVisiblePosition());
                int next = current + (code == KeyEvent.KEYCODE_DPAD_RIGHT ? step : -step);
                list.setSelection(Math.max(0, Math.min(next, list.getCount() - 1)));
                return true;
            }
        });
    }
}
