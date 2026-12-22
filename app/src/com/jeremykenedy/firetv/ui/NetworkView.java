package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class NetworkView extends StatusWidget {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private int request;

    NetworkView(Context context) {
        super(context, 10000);
        status.setText("Network Status");
        title.setText("Checking...");
    }

    @Override void update() {
        final int current = ++request;
        final Context context = getContext().getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override public void run() {
                final NetworkStatus network = NetworkStatus.read(context);
                post(new Runnable() {
                    @Override public void run() {
                        if (request != current || !isAttachedToWindow() || !hasWindowFocus()) return;
                        status.setText(network.vpn ? "VPN active" : "Network Status");
                        title.setText(network.transport);
                        detail.setText(network.address);
                    }
                });
            }
        });
    }
}
