package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.util.List;

final class QuickActionsView extends HomeWidget {
    private final QuickActions actions;

    QuickActionsView(Context context, String id) {
        super(context);
        actions = new QuickActions(context, id);
        status.setText("Quick Actions");
        refresh();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) refresh();
    }

    private void refresh() {
        List<String> keys = actions.selected();
        title.setText(keys.isEmpty() ? "Add shortcuts" : actions.label(keys.get(0)));
        detail.setText(keys.size() < 2 ? "Select to open" : "+" + (keys.size() - 1) + " more");
    }
}
