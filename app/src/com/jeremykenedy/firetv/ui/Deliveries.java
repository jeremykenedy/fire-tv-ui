package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

final class Deliveries {
    interface Callback {
        void loaded(List<Delivery> items, String error);
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final EncryptedFile file;

    Deliveries(Context context) {
        file = new EncryptedFile(context, "deliveries");
    }

    void load(final Callback callback) {
        WORKER.execute(new Runnable() {
            @Override public void run() {
                try {
                    finish(callback, read(), null);
                } catch (Exception unavailable) {
                    finish(callback, null, "Could not read saved packages on this TV.");
                }
            }
        });
    }

    void save(final List<Delivery> items, final Callback callback) {
        WORKER.execute(new Runnable() {
            @Override public void run() {
                try {
                    write(items);
                    finish(callback, items, null);
                } catch (Exception unavailable) {
                    finish(callback, null, "Could not save changes on this TV.");
                }
            }
        });
    }

    private static void finish(final Callback callback, final List<Delivery> items, final String error) {
        MAIN.post(new Runnable() {
            @Override public void run() { callback.loaded(items, error); }
        });
    }

    private List<Delivery> read() throws Exception {
        List<Delivery> items = new ArrayList<>();
        String saved = file.read();
        if (saved == null) return items;
        JSONArray rows = new JSONArray(saved);
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.getJSONObject(i);
            items.add(new Delivery(Delivery.Carrier.valueOf(row.getString("carrier")), row.getString("number"),
                    row.getInt("state"), row.has("date") ? LocalDate.parse(row.getString("date")) : null));
        }
        return items;
    }

    private void write(List<Delivery> items) throws Exception {
        JSONArray rows = new JSONArray();
        for (Delivery item : items) {
            JSONObject row = new JSONObject().put("carrier", item.carrier.name()).put("number", item.number)
                    .put("state", item.state);
            if (item.expected != null) row.put("date", item.expected.toString());
            rows.put(row);
        }
        file.write(rows.toString());
    }
}
