package com.jeremykenedy.firetv.ui;

import android.content.Context;

final class TvAudioView extends StatusWidget {
    TvAudioView(Context context) {
        super(context, 3000);
        status.setText("TV and Audio");
    }

    @Override void update() {
        String volume = TvAudio.mediaVolume(getContext());
        String mode = TvAudio.displayMode(getDisplay());
        if (!volume.contentEquals(title.getText())) title.setText(volume);
        if (!mode.contentEquals(detail.getText())) detail.setText(mode);
    }
}
