package com.jeremykenedy.firetv.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.view.InputDevice;

import java.lang.reflect.Method;

/** Android reads the keyboard layout from the receiver's manifest metadata. */
public final class FireRemoteLayout extends BroadcastReceiver {
    private static final String PACKAGE = "com.jeremykenedy.firetv.ui";
    private static final String LAYOUT = PACKAGE + "/" + PACKAGE + ".FireRemoteLayout/app_buttons";

    @Override public void onReceive(Context context, Intent intent) {}

    static boolean active(InputDevice device) {
        for (int i = 0; i < 4; i++) {
            if (device.getKeyCharacterMap().getDisplayLabel(android.view.KeyEvent.KEYCODE_F9 + i) != '1' + i)
                return false;
        }
        return true;
    }

    // SET_KEYBOARD_LAYOUT belongs to the ADB shell. The launcher cannot grant it to itself.
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !(args[0].equals("enable") || args[0].equals("disable") || args[0].equals("status")))
            throw new IllegalArgumentException("Use enable, disable or status");
        Class<?> manager = Class.forName("android.hardware.input.InputManager");
        Class<?> identifier = Class.forName("android.hardware.input.InputDeviceIdentifier");
        Object input = manager.getMethod("getInstance").invoke(null);
        Method get = manager.getMethod("getCurrentKeyboardLayoutForInputDevice", identifier);
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice device = InputDevice.getDevice(id);
            if (!RemoteButtons.fireRemote(device)) continue;
            Object remote = InputDevice.class.getMethod("getIdentifier").invoke(device);
            String current = (String) get.invoke(input, remote);
            if (args[0].equals("enable") && !LAYOUT.equals(current)) {
                if (current != null) throw new IllegalStateException("Keeping existing remote layout " + current);
                if (manager.getMethod("getKeyboardLayout", String.class).invoke(input, LAYOUT) == null)
                    throw new IllegalStateException("Fire TV app shortcuts layout unavailable");
                manager.getMethod("setCurrentKeyboardLayoutForInputDevice", identifier, String.class)
                        .invoke(input, remote, LAYOUT);
            } else if (args[0].equals("disable") && LAYOUT.equals(current)) {
                manager.getMethod("removeKeyboardLayoutForInputDevice", identifier, String.class)
                        .invoke(input, remote, LAYOUT);
            }
            boolean enabled = LAYOUT.equals(get.invoke(input, remote));
            if (!args[0].equals("status") && enabled != args[0].equals("enable"))
                throw new IllegalStateException("The TV did not save the requested layout");
            for (int i = 0; i < 25; i++) {
                InputDevice updated = InputDevice.getDevice(id);
                if (updated != null && active(updated) == enabled) {
                    System.out.println("Fire TV app shortcuts " + (enabled ? "enabled" : "disabled"));
                    return;
                }
                Thread.sleep(100);
            }
            if ("enable".equals(args[0]) && current == null) {
                manager.getMethod("removeKeyboardLayoutForInputDevice", identifier, String.class)
                        .invoke(input, remote, LAYOUT);
            }
            throw new IllegalStateException("Remote layout verification failed");
        }
        throw new IllegalStateException("Wake the Amazon 0171:0424 remote and retry");
    }
}
