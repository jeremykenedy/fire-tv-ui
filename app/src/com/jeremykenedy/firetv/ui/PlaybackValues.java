package com.jeremykenedy.firetv.ui;

import android.media.AudioFormat;
import android.view.Display;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;

final class PlaybackValues {
    private PlaybackValues() {}

    static String formats(int[] values, boolean hdr) {
        Set<String> names = new LinkedHashSet<>();
        for (int value : values) names.add(hdr ? picture(value) : audio(value));
        return names.isEmpty() ? "None listed" : String.join(", ", names);
    }

    static String modes(boolean fullHd60, boolean uhd24, boolean uhd60) {
        StringBuilder result = new StringBuilder("1080p60 ").append(fullHd60 ? "yes" : "no");
        result.append("     4K24 ").append(uhd24 ? "yes" : "no");
        result.append("     4K60 ").append(uhd60 ? "yes" : "no");
        return result.toString();
    }

    static String numbers(int[] values) {
        Set<Integer> unique = new TreeSet<>();
        for (int value : values) if (value > 0) unique.add(value);
        StringBuilder list = new StringBuilder();
        for (int value : unique) {
            if (list.length() > 0) list.append(", ");
            list.append(value);
        }
        return list.length() == 0 ? "Not specified" : list.toString();
    }

    private static String picture(int value) {
        switch (value) {
            case Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION: return "Dolby Vision";
            case Display.HdrCapabilities.HDR_TYPE_HDR10: return "HDR10";
            case Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS: return "HDR10+";
            case Display.HdrCapabilities.HDR_TYPE_HLG: return "HLG";
            default: return "HDR type " + value;
        }
    }

    private static String audio(int value) {
        switch (value) {
            case AudioFormat.ENCODING_PCM_8BIT: return "8-bit PCM";
            case AudioFormat.ENCODING_PCM_16BIT: return "16-bit PCM";
            case AudioFormat.ENCODING_PCM_24BIT_PACKED: return "24-bit PCM";
            case AudioFormat.ENCODING_PCM_32BIT: return "32-bit PCM";
            case AudioFormat.ENCODING_PCM_FLOAT: return "Float PCM";
            case AudioFormat.ENCODING_AC3: return "Dolby Digital";
            case AudioFormat.ENCODING_E_AC3: return "Dolby Digital Plus";
            case AudioFormat.ENCODING_E_AC3_JOC: return "Dolby Digital Plus JOC";
            case AudioFormat.ENCODING_DOLBY_TRUEHD: return "Dolby TrueHD";
            case AudioFormat.ENCODING_DOLBY_MAT: return "Dolby MAT";
            case AudioFormat.ENCODING_AC4: return "AC-4";
            case AudioFormat.ENCODING_DTS: return "DTS";
            case AudioFormat.ENCODING_DTS_HD: return "DTS-HD";
            case AudioFormat.ENCODING_DTS_HD_MA: return "DTS-HD MA";
            case AudioFormat.ENCODING_DTS_UHD: return "DTS UHD";
            case AudioFormat.ENCODING_IEC61937: return "IEC 61937";
            case AudioFormat.ENCODING_AAC_LC: return "AAC LC";
            case AudioFormat.ENCODING_MP3: return "MP3";
            case AudioFormat.ENCODING_OPUS: return "Opus";
            case AudioFormat.ENCODING_DEFAULT: return "Default";
            default: return "Format " + value;
        }
    }
}
