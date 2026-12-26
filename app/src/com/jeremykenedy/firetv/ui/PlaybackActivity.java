package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class PlaybackActivity extends CardActivity {
    private LinearLayout body;
    private int selected;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Playback capabilities");
        selected = state == null ? 0 : state.getInt("section");
        LinearLayout tabs = new LinearLayout(this);
        card.addView(tabs);
        for (int i = 0; i < PlaybackReport.PAGES.length; i++) {
            final int page = i;
            TextView tab = button(PlaybackReport.PAGES[i], new View.OnClickListener() {
                @Override public void onClick(View view) { show(page); }
            });
            final View.OnFocusChangeListener highlight = tab.getOnFocusChangeListener();
            tab.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View view, boolean focused) {
                    highlight.onFocusChange(view, focused);
                    if (focused && body != null && selected != page) show(page);
                }
            });
            tab.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
            if (i > 0) params.leftMargin = dp(10);
            tabs.addView(tab, params);
        }
        body = scrollBody();
        tabs.getChildAt(selected).requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        show(selected);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("section", selected);
        super.onSaveInstanceState(state);
    }

    private void show(int page) {
        selected = page;
        body.removeAllViews();
        TextView heading = text(PlaybackReport.PAGES[page] + "     Press Select to refresh", 16, MUTED);
        heading.setPadding(0, dp(14), 0, dp(10));
        body.addView(heading);
        for (String row : PlaybackReport.rows(this, page)) {
            int split = row.indexOf('\n');
            if (split >= 0) body.addView(text(row.substring(0, split), 17, INK));
            TextView detail = text(row.substring(split + 1), 16, MUTED);
            detail.setPadding(0, dp(2), 0, dp(14));
            body.addView(detail);
        }
        ((ScrollView) body.getParent()).scrollTo(0, 0);
    }
}
