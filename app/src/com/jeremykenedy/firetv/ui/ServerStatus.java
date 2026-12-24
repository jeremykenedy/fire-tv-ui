package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import java.net.URI;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class ServerStatus {
    interface Listener {
        void show(URI address, ServerCheck result);
    }

    private static final ExecutorService WORKER = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private final String id;
    private int request;
    private boolean loading;

    ServerStatus(Context context, String id) {
        prefs = context.getSharedPreferences("home_servers", Context.MODE_PRIVATE);
        this.id = id;
    }

    String address() { return prefs.getString(id, ""); }

    void save(String address) {
        cancel();
        prefs.edit().putString(id, address).apply();
    }

    void cancel() {
        request++;
        loading = false;
    }

    void check(final Listener listener) {
        if (loading) return;
        final URI uri = ServerCheck.address(address());
        final int current = ++request;
        listener.show(uri, null);
        if (uri == null) return;
        loading = true;
        WORKER.execute(new Runnable() {
            @Override public void run() {
                final ServerCheck result = ServerCheck.run(uri);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (current != request) return;
                        loading = false;
                        if (uri.toString().equals(address())) listener.show(uri, result);
                    }
                });
            }
        });
    }
}
