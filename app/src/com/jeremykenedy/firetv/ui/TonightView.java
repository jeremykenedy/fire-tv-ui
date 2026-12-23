package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;

final class TonightView extends MinuteWidget {
    TonightView(Context context) {
        super(context);
        status.setText("Tonight");
        update(Instant.now());
    }

    @Override boolean update(Instant now) {
        int count = new Tonight(getContext()).size();
        title.setText(count == 0 ? "Watchlist" : count + " saved");
        detail.setText(count == 0 ? "Choose titles" : "Check titles");
        return false;
    }
}
