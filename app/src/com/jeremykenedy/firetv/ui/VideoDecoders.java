package com.jeremykenedy.firetv.ui;

import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.os.Build;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class VideoDecoders {
    private static final String[][] FORMATS = {
        {"Dolby Vision", "video/dolby-vision"}, {"HEVC / H.265", "video/hevc"},
        {"AV1", "video/av01"}, {"VP9", "video/x-vnd.on2.vp9"}, {"AVC / H.264", "video/avc"}
    };

    private VideoDecoders() {}

    static List<String> rows() {
        List<String> rows = new ArrayList<>();
        MediaCodecInfo[] codecs = new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos();
        rows.add("Reported modes only. Playback, DRM and Dolby Vision FEL are unverified.");
        for (String[] format : FORMATS) {
            Set<String> matches = new LinkedHashSet<>();
            boolean incomplete = false;
            for (MediaCodecInfo codec : codecs) {
                try {
                    if (codec.isEncoder() || (Build.VERSION.SDK_INT >= 29 && codec.isAlias())) continue;
                    for (String type : codec.getSupportedTypes()) {
                        if (!type.equalsIgnoreCase(format[1])) continue;
                        String kind = "";
                        if (Build.VERSION.SDK_INT >= 29) {
                            if (codec.isHardwareAccelerated()) kind = "Hardware   ";
                            else if (codec.isSoftwareOnly()) kind = "Software   ";
                        }
                        MediaCodecInfo.VideoCapabilities caps = codec.getCapabilitiesForType(type).getVideoCapabilities();
                        String modes = caps == null ? "Modes unavailable" : PlaybackValues.modes(
                                caps.areSizeAndRateSupported(1920, 1080, 60),
                                caps.areSizeAndRateSupported(3840, 2160, 24),
                                caps.areSizeAndRateSupported(3840, 2160, 60));
                        matches.add(kind + codec.getName() + "\n" + modes);
                    }
                } catch (RuntimeException unavailable) {
                    incomplete = true;
                }
            }
            if (incomplete) matches.add("Some decoder details unavailable");
            if (matches.isEmpty()) matches.add("No regular decoder listed");
            rows.add(format[0] + "\n" + String.join("\n", matches));
        }
        return rows;
    }
}
