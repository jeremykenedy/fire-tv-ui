package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class TvAudioActivity extends CardActivity implements Runnable {
    private TextView display, volume, outputs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("TV and Audio");
        LinearLayout body = scrollBody();
        display = row(body, "Display mode");
        volume = row(body, "Android media volume");
        outputs = row(body, "Available audio outputs");
        body.addView(text("Available outputs may be idle. Android does not confirm your receiver power or volume.", 16, MUTED));
        TextView back = button("Back to Home", new View.OnClickListener() {
            @Override public void onClick(View view) { finish(); }
        });
        addButton(body, back);
        back.requestFocus();
    }

    private TextView row(LinearLayout body, String label) {
        body.addView(text(label, 16, MUTED));
        TextView value = text("", 20, INK);
        value.setPadding(0, 0, 0, dp(12));
        body.addView(value);
        return value;
    }

    @Override protected void onResume() {
        super.onResume();
        card.post(this);
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        super.onPause();
    }

    @Override public void run() {
        display.setText(TvAudio.displayMode(card.getDisplay()));
        volume.setText(TvAudio.mediaVolume(this));
        outputs.setText(TvAudio.outputs(this));
        card.postDelayed(this, 3000);
    }
}
