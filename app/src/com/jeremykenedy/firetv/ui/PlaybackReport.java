package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.view.Display;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

final class PlaybackReport {
    private PlaybackReport() {}

    static final int DECODERS = 3;
    static final String[] PAGES = {"Display", "Audio", "Players", "Decoders"};

    static String snapshot(Activity activity) {
        StringBuilder result = new StringBuilder();
        for (int page = 0; page < PAGES.length; page++) {
            result.append(PAGES[page]).append('\n');
            for (String row : rows(activity, page)) result.append(row).append('\n');
        }
        return result.toString().trim();
    }

    static List<String> rows(Activity activity, int page) {
        List<String> results = new ArrayList<>();
        try {
            if (page == DECODERS) return VideoDecoders.rows();
            if (page == 0) {
                Display display = activity.getWindowManager().getDefaultDisplay();
                results.add("Current display mode\n" + TvAudio.displayMode(display));
                Display.HdrCapabilities hdr = display.getHdrCapabilities();
                results.add("HDR types reported by Android\n" +
                        (hdr == null ? "Unavailable" : PlaybackValues.formats(hdr.getSupportedHdrTypes(), true)));
                TreeSet<Float> rates = new TreeSet<>();
                Display.Mode current = display.getMode();
                for (Display.Mode mode : display.getSupportedModes()) {
                    if (mode.getPhysicalWidth() == current.getPhysicalWidth()
                            && mode.getPhysicalHeight() == current.getPhysicalHeight()) rates.add(mode.getRefreshRate());
                }
                List<String> labels = new ArrayList<>();
                for (Float rate : rates) labels.add(String.format(Locale.getDefault(), "%.3f Hz", rate));
                results.add("Refresh rates at this resolution\n" +
                        (labels.isEmpty() ? "None listed" : String.join("   ", labels)));
                results.add("A listed HDR type does not confirm the format playing or full enhancement layer decoding.");
            } else if (page == 1) {
                AudioManager manager = activity.getSystemService(AudioManager.class);
                if (manager != null) {
                    for (AudioDeviceInfo output : manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
                        int[] formats = output.getEncodings();
                        int[] rates = output.getSampleRates();
                        int[] counts = output.getChannelCounts();
                        String detail = formats.length == 0 && rates.length == 0 && counts.length == 0
                                ? "Android did not list formats, sample rates or channel counts."
                                : "Formats   " + PlaybackValues.formats(formats, false)
                                        + "\nSample rates (Hz)   " + PlaybackValues.numbers(rates)
                                        + "\nChannel counts   " + PlaybackValues.numbers(counts);
                        results.add(TvAudio.outputName(output.getType()) + "\n" + detail);
                    }
                }
                if (results.isEmpty()) results.add("No audio outputs reported.");
                results.add("These outputs may be idle. Check the receiver during playback to verify passthrough.");
            } else {
                results.add("Device\n" + Build.MODEL + " (" + Build.DEVICE + ")   Android API " + Build.VERSION.SDK_INT);
                results.add("Firmware build\n" + Build.DISPLAY);
                player(activity, results, "Kodi", "org.xbmc.kodi");
                player(activity, results, "Kodi FEL", "org.xbmc.kodi.fel");
                results.add("The two players keep separate settings. Check device and firmware support before installing a player.");
            }
        } catch (RuntimeException unavailable) {
            results.add("Android could not complete this check. Select the section again to retry.");
        }
        return results;
    }

    private static void player(Activity activity, List<String> results, String name, String id) {
        String version;
        try {
            PackageInfo app = activity.getPackageManager().getPackageInfo(id, 0);
            version = app.versionName == null ? "Installed" : app.versionName;
            if (app.applicationInfo != null && !app.applicationInfo.enabled) version += " (disabled)";
        } catch (PackageManager.NameNotFoundException | SecurityException unavailable) {
            version = "Not visible to Fire TV UI";
        }
        results.add(name + "   " + version + "\n" + id);
    }
}
