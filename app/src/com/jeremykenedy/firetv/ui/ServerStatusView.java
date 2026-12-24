package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.net.URI;

final class ServerStatusView extends StatusWidget implements ServerStatus.Listener {
    private final ServerStatus server;

    ServerStatusView(Context context, String id) {
        super(context, 60000);
        server = new ServerStatus(context, id);
        status.setText("Home server");
        title.setText("Checking...");
    }

    @Override void update() { server.check(this); }

    @Override protected void onDetachedFromWindow() {
        server.cancel();
        super.onDetachedFromWindow();
    }

    @Override public void show(URI address, ServerCheck result) {
        status.setText(address == null ? "Home server" : address.getHost());
        title.setText(address == null ? "Add server" : result == null ? "Checking..." : result.status);
        detail.setText(result == null ? "Select for details" : result.detail);
    }
}
