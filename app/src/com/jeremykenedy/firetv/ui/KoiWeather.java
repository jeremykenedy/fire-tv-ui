package com.jeremykenedy.firetv.ui;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.net.Uri;
import java.security.MessageDigest;
import java.util.Locale;

/** Shares an existing forecast after both apps have explicit consent. */
final class KoiWeather {
    private static final String PACKAGE = "com.jeremykenedy.koipond";
    private static final String AUTHORITY = PACKAGE + ".settings";
    private static final String SIGNER = "1a3aac180408d7f373e19d9c0a4852e1b4534cea389c5180c2c1bb69527efa99";
    private static final Uri WEATHER = Uri.parse("content://" + AUTHORITY + "/weather");

    private KoiWeather() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("koi_weather_source", Context.MODE_PRIVATE);
    }

    static String source(Context context) {
        return prefs(context).getString("widget", "");
    }

    static boolean selected(Context context, String id) {
        return !id.isEmpty() && id.equals(source(context));
    }

    static boolean enabled(Context context) throws Exception {
        verify(context);
        try (Cursor cursor = context.getContentResolver().query(WEATHER, null, null, null, null)) {
            if (cursor == null || !cursor.moveToFirst() || cursor.getColumnIndex("enabled") < 0)
                throw new IllegalStateException("Update Koi Pond to use local weather.");
            return cursor.getInt(cursor.getColumnIndexOrThrow("enabled")) == 1;
        }
    }

    private static void verify(Context context) throws Exception {
        PackageManager pm = context.getPackageManager();
        ProviderInfo provider = pm.resolveContentProvider(AUTHORITY, 0);
        if (provider == null || !PACKAGE.equals(provider.packageName)
                || !(PACKAGE + ".SettingsProvider").equals(provider.name)
                || !provider.enabled || !provider.exported || !provider.applicationInfo.enabled)
            throw new IllegalStateException("Install or update Koi Pond before sharing weather.");
        PackageInfo info = pm.getPackageInfo(PACKAGE, PackageManager.GET_SIGNATURES);
        if (info.signatures == null || info.signatures.length != 1)
            throw new SecurityException("Koi Pond's publisher could not be verified.");
        StringBuilder hash = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(info.signatures[0].toByteArray()))
            hash.append(String.format(Locale.ROOT, "%02x", value & 255));
        if (!SIGNER.equals(hash.toString()))
            throw new SecurityException("Koi Pond's publisher does not match the supported release.");
    }

    static String use(Context context, HourlyStore store) throws Exception {
        if (store.airQuality || store.city() == null)
            throw new IllegalStateException("Choose a forecast city first.");
        if (!enabled(context))
            throw new IllegalStateException("Open Koi Pond and enable Use local weather from Fire TV UI first.");
        context.getContentResolver().delete(WEATHER, null, null);
        if (!prefs(context).edit().putString("widget", store.widgetId).commit())
            throw new IllegalStateException("The weather source could not be saved. Try again.");
        return publish(context, store) ? "Koi Pond is using this forecast."
                : "Source saved. Refresh this forecast for current conditions to share.";
    }

    static void revoke(Context context) {
        prefs(context).edit().remove("widget").apply();
    }

    static String stop(Context context) throws Exception {
        if (!prefs(context).edit().remove("widget").commit())
            throw new IllegalStateException("The weather source could not be cleared. Try again.");
        try {
            verify(context);
            context.getContentResolver().delete(WEATHER, null, null);
            return "Weather sharing stopped.";
        } catch (Exception unavailable) {
            return "Sharing stopped in Fire TV UI. Koi Pond could not be reached. Its last reading expires within three hours.";
        }
    }

    static void cityChanged(final Context context, final String id) {
        if (!selected(context, id)) return;
        HourlyStore.WORKER.execute(new Runnable() {
            @Override public void run() {
                if (!selected(context, id)) return;
                try {
                    verify(context);
                    context.getContentResolver().delete(WEATHER, null, null);
                } catch (Exception unavailable) {
                    // The pond discards observations after three hours if clearing is unavailable.
                }
            }
        });
    }

    static void sync(final Context context, final HourlyStore store) {
        if (store.airQuality || !selected(context, store.widgetId)) return;
        HourlyStore.WORKER.execute(new Runnable() {
            @Override public void run() {
                try { publish(context, store); }
                catch (Exception unavailable) {
                    // Normal forecast refresh remains usable when the pond is unavailable.
                }
            }
        });
    }

    private static boolean publish(Context context, HourlyStore store) throws Exception {
        if (!selected(context, store.widgetId) || !enabled(context)) return false;
        HourlyForecast.Current reading = store.stale() ? null : store.current();
        if (reading == null) {
            context.getContentResolver().delete(WEATHER, null, null);
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("code", reading.code);
        values.put("observed_at", reading.observedAt);
        values.put("is_day", reading.daylight);
        return context.getContentResolver().update(WEATHER, values, null, null) == 1;
    }
}
