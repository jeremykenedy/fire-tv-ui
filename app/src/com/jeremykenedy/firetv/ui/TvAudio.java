package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.view.Display;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

final class TvAudio {
    static String mediaVolume(Context context) {
        try {
            AudioManager audio = context.getSystemService(AudioManager.class);
            if (audio == null) return "Volume unavailable";
            if (audio.isStreamMute(AudioManager.STREAM_MUSIC)) return "Media muted";
            if (audio.isVolumeFixed()) return "Fixed volume";
            int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int level = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (max > 0 && level >= 0 && level <= max) return "Volume " + level + " of " + max;
        } catch (RuntimeException unavailable) {
            return "Volume unavailable";
        }
        return "Volume unavailable";
    }

    static String displayMode(Display display) {
        if (display == null || !display.isValid()) return "Display unavailable";
        Display.Mode mode = display.getMode();
        return mode.getPhysicalWidth() + " x " + mode.getPhysicalHeight() + "   "
                + String.format(Locale.getDefault(), "%.2f Hz", mode.getRefreshRate());
    }

    static String outputs(Context context) {
        Set<String> names = new LinkedHashSet<>();
        try {
            AudioManager audio = context.getSystemService(AudioManager.class);
            if (audio != null) {
                for (AudioDeviceInfo device : audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
                    names.add(outputName(device.getType()));
                }
            }
        } catch (RuntimeException unavailable) {
            return "Unavailable";
        }
        return names.isEmpty() ? "None reported" : android.text.TextUtils.join(", ", names);
    }

    static String outputName(int type) {
        switch (type) {
            case AudioDeviceInfo.TYPE_BUILTIN_SPEAKER: return "Built-in speaker";
            case AudioDeviceInfo.TYPE_HDMI: return "HDMI";
            case AudioDeviceInfo.TYPE_HDMI_ARC: return "HDMI ARC";
            case AudioDeviceInfo.TYPE_HDMI_EARC: return "HDMI eARC";
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
            case AudioDeviceInfo.TYPE_BLUETOOTH_SCO:
            case AudioDeviceInfo.TYPE_BLE_HEADSET:
            case AudioDeviceInfo.TYPE_BLE_SPEAKER: return "Bluetooth";
            case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:
            case AudioDeviceInfo.TYPE_WIRED_HEADSET: return "Wired headphones";
            case AudioDeviceInfo.TYPE_USB_ACCESSORY:
            case AudioDeviceInfo.TYPE_USB_HEADSET:
            case AudioDeviceInfo.TYPE_USB_DEVICE: return "USB audio";
            case AudioDeviceInfo.TYPE_REMOTE_SUBMIX: return "Remote submix";
            case AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE: return "Built-in speaker (safe)";
            case AudioDeviceInfo.TYPE_LINE_DIGITAL: return "Digital line";
            case AudioDeviceInfo.TYPE_LINE_ANALOG: return "Analog line";
            default: return "Other";
        }
    }
}
