package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** App shortcuts are tied to the hardware that sent them. */
public final class RemoteButtons {
    private static final String PREFIX = "button:";
    private static final String[] FIELDS = {"app", "label", "descriptor", "device", "vendor", "product", "code"};

    public static final class Button {
        public final String id, descriptor, device;
        public final int vendor, product, code;
        public String label = "", app = "";

        private Button(String id, String descriptor, String device, int vendor, int product, int code) {
            this.id = id;
            this.descriptor = descriptor;
            this.device = device;
            this.vendor = vendor;
            this.product = product;
            this.code = code;
        }
    }

    private Button pressed;
    private long downTime;
    private Intent launch;

    private static boolean standardShortcut(int code) {
        return code >= KeyEvent.KEYCODE_VIDEO_APP_1 && code <= KeyEvent.KEYCODE_FEATURED_APP_4;
    }

    private static boolean referenceShortcut(int code) {
        // Android TV's Google Reference RCU layout labels these keys YouTube and Netflix.
        return code == KeyEvent.KEYCODE_BUTTON_3 || code == KeyEvent.KEYCODE_BUTTON_4;
    }

    private static boolean fireCode(int code) {
        return code >= KeyEvent.KEYCODE_F9 && code <= KeyEvent.KEYCODE_F12;
    }

    public static boolean fireRemote(InputDevice device) {
        return device != null && !device.isVirtual() && device.getVendorId() == 0x0171
                && device.getProductId() == 0x0424;
    }

    private static boolean supported(int code, int vendor, int product) {
        if (vendor == 0x0171 && product == 0x0424) return fireCode(code);
        return standardShortcut(code) || (referenceShortcut(code) && vendor == 0x0957 && product == 0x0031);
    }

    public static boolean eligible(KeyEvent event) {
        int code = event.getKeyCode();
        if (!standardShortcut(code) && !referenceShortcut(code) && !fireCode(code)) return false;
        InputDevice device = event.getDevice();
        if (fireCode(code)) return fireRemote(device) && event.getScanCode() == 744 + code - KeyEvent.KEYCODE_F9;
        return device != null && supported(code, device.getVendorId(), device.getProductId());
    }

    public static Button slot(InputDevice device, int index) {
        if (!fireRemote(device) || index < 0 || index >= 4) throw new IllegalArgumentException("Unknown shortcut");
        return identify(device, KeyEvent.KEYCODE_F9 + index);
    }

    public static Button received(KeyEvent event) {
        if (event == null || !eligible(event) || event.getDeviceId() <= 0
                || (event.getFlags() & KeyEvent.FLAG_FROM_SYSTEM) == 0) return null;
        InputDevice device = event.getDevice();
        if (device == null || device.isVirtual() || device.getDescriptor() == null
                || device.getDescriptor().trim().isEmpty()) return null;
        return identify(device, event.getKeyCode());
    }

    private static Button identify(InputDevice device, int code) {
        String descriptor = device.getDescriptor();
        int vendor = device.getVendorId(), product = device.getProductId();
        String identity = descriptor + ":" + vendor + ":" + product;
        return new Button(PREFIX + hash(identity) + ":" + code + ":",
                descriptor, device.getName(), vendor, product, code);
    }

    private static String hash(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) result.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
            return result.toString();
        } catch (java.security.NoSuchAlgorithmException missing) {
            throw new IllegalStateException(missing);
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("remote_buttons", Context.MODE_PRIVATE);
    }

    public static List<Button> saved(Context context) {
        SharedPreferences prefs = prefs(context);
        List<Button> result = new ArrayList<>();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith(PREFIX) || !key.endsWith(":app") || !(entry.getValue() instanceof String)) continue;
            String id = key.substring(0, key.length() - 3);
            try {
                Button button = new Button(id, prefs.getString(id + "descriptor", ""),
                        prefs.getString(id + "device", "Remote"), prefs.getInt(id + "vendor", 0),
                        prefs.getInt(id + "product", 0), prefs.getInt(id + "code", 0));
                button.label = prefs.getString(id + "label", "App shortcut");
                button.app = (String) entry.getValue();
                if (supported(button.code, button.vendor, button.product) && !button.descriptor.isEmpty()) result.add(button);
            } catch (ClassCastException invalid) {
                // Leave invalid stored entries untouched and unavailable for dispatch.
            }
        }
        java.util.Collections.sort(result, new java.util.Comparator<Button>() {
            @Override public int compare(Button left, Button right) { return left.label.compareToIgnoreCase(right.label); }
        });
        return result;
    }

    public static Intent launchIntent(Context context, String app) {
        Intent intent = context.getPackageManager().getLeanbackLaunchIntentForPackage(app);
        if (intent == null) intent = context.getPackageManager().getLaunchIntentForPackage(app);
        return intent == null ? null : intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    private static boolean hasControlCharacter(String value) {
        for (int i = 0; i < value.length(); i++) if (Character.isISOControl(value.charAt(i))) return true;
        return false;
    }

    public static void save(Context context, Button button, String label, String app) {
        String name = label == null ? "" : label.trim();
        if (name.isEmpty() || name.length() > 40 || hasControlCharacter(name))
            throw new IllegalArgumentException("Enter a button name from 1 to 40 characters.");
        if (button == null || !supported(button.code, button.vendor, button.product) || button.descriptor.isEmpty()
                || launchIntent(context, app) == null)
            throw new IllegalArgumentException("Choose an installed app that can open.");
        SharedPreferences preferences = prefs(context);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString(button.id + "app", app).putString(button.id + "label", name)
                .putString(button.id + "descriptor", button.descriptor).putString(button.id + "device", button.device)
                .putInt(button.id + "vendor", button.vendor).putInt(button.id + "product", button.product)
                .putInt(button.id + "code", button.code);
        commit(preferences, edit, keys(button), "The button mapping could not be saved.");
    }

    public static void restore(Context context, Button button) {
        SharedPreferences preferences = prefs(context);
        SharedPreferences.Editor edit = preferences.edit();
        List<String> keys = keys(button);
        for (String key : keys) edit.remove(key);
        commit(preferences, edit, keys, "The button mapping could not be removed.");
    }

    public static void restoreAll(Context context) {
        SharedPreferences preferences = prefs(context);
        SharedPreferences.Editor edit = preferences.edit();
        List<String> keys = new ArrayList<>();
        for (String key : preferences.getAll().keySet()) if (key.startsWith(PREFIX)) { keys.add(key); edit.remove(key); }
        commit(preferences, edit, keys, "The button mappings could not be removed.");
    }

    private static List<String> keys(Button button) {
        List<String> keys = new ArrayList<>();
        for (String field : FIELDS) keys.add(button.id + field);
        return keys;
    }

    @SuppressWarnings("unchecked")
    private static void commit(SharedPreferences preferences, SharedPreferences.Editor edit, List<String> keys, String error) {
        Map<String, ?> before = preferences.getAll();
        if (edit.commit()) return;
        SharedPreferences.Editor rollback = preferences.edit();
        for (String key : keys) {
            Object value = before.get(key);
            if (value == null) rollback.remove(key);
            else if (value instanceof String) rollback.putString(key, (String) value);
            else if (value instanceof Integer) rollback.putInt(key, (Integer) value);
            else if (value instanceof Boolean) rollback.putBoolean(key, (Boolean) value);
            else if (value instanceof Long) rollback.putLong(key, (Long) value);
            else if (value instanceof Float) rollback.putFloat(key, (Float) value);
            else if (value instanceof Set) rollback.putStringSet(key, (Set<String>) value);
        }
        rollback.commit();
        throw new IllegalStateException(error);
    }

    public void cancel() {
        pressed = null;
        launch = null;
    }

    public boolean dispatch(Context context, KeyEvent event, boolean home) {
        if (!home) { cancel(); return false; }
        Button button = received(event);
        if (button == null) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() != 0) return pressed != null && pressed.id.equals(button.id)
                    && event.getDownTime() == downTime;
            cancel();
            for (Button saved : saved(context)) {
                if (!saved.id.equals(button.id)) continue;
                Intent target = launchIntent(context, saved.app);
                if (target == null) return false;
                pressed = button;
                downTime = event.getDownTime();
                launch = target;
                return true;
            }
            return false;
        }
        if (event.getAction() != KeyEvent.ACTION_UP || pressed == null || !pressed.id.equals(button.id)
                || event.getDownTime() != downTime) return false;
        Intent target = launch;
        cancel();
        if (!event.isCanceled()) {
            try { context.startActivity(target); }
            catch (RuntimeException failed) {
                Toast.makeText(context, "The mapped app could not open. Restore factory to remove this mapping.", Toast.LENGTH_LONG).show();
            }
        }
        return true;
    }
}
