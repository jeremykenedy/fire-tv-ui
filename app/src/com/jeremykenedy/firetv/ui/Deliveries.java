package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONArray;
import org.json.JSONObject;

final class Deliveries {
    interface Callback {
        void loaded(List<Delivery> items, String error);
    }

    private static final String ALIAS = "fire_tv_ui_deliveries";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final AtomicFile file;

    Deliveries(Context context) {
        file = new AtomicFile(new File(context.getNoBackupFilesDir(), "deliveries"));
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

    private static SecretKey key() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        if (!store.containsAlias(ALIAS)) {
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
            generator.generateKey();
        }
        return (SecretKey) store.getKey(ALIAS, null);
    }

    private List<Delivery> read() throws Exception {
        List<Delivery> items = new ArrayList<>();
        byte[] bytes;
        try {
            bytes = file.readFully();
        } catch (FileNotFoundException missing) {
            if (file.getBaseFile().exists()) throw missing;
            return items;
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, bytes, 0, 12));
        byte[] plain = cipher.doFinal(bytes, 12, bytes.length - 12);
        JSONArray rows = new JSONArray(new String(plain, StandardCharsets.UTF_8));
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
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key());
        byte[] encrypted = cipher.doFinal(rows.toString().getBytes(StandardCharsets.UTF_8));
        byte[] iv = cipher.getIV();
        if (iv.length != 12) throw new IllegalStateException();
        FileOutputStream output = file.startWrite();
        try {
            output.write(iv);
            output.write(encrypted);
            file.finishWrite(output);
        } catch (Exception failed) {
            file.failWrite(output);
            throw failed;
        }
    }
}
