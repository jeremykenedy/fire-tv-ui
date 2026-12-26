import os
from pathlib import Path
import subprocess
import tempfile
import unittest


class PlaybackValuesTest(unittest.TestCase):
    def test_report_preserves_unknown_formats_and_unspecified_audio_values(self):
        sdk = Path(os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT')
                   or Path.home() / 'Library/Android/sdk')
        android = sdk / 'platforms/android-36/android.jar'
        source = Path(__file__).resolve().parents[1] / 'app/src/com/jeremykenedy/firetv/ui'
        with tempfile.TemporaryDirectory() as temp:
            check = Path(temp) / 'CheckPlayback.java'
            check.write_text('''package com.jeremykenedy.firetv.ui;
import static android.media.AudioFormat.*;
import static android.view.Display.HdrCapabilities.*;

public class CheckPlayback {
    public static void main(String[] args) {
        assert PlaybackValues.formats(new int[]{}, true).equals("None listed");
        assert PlaybackValues.formats(new int[]{HDR_TYPE_HDR10, HDR_TYPE_DOLBY_VISION,
                HDR_TYPE_HDR10, 999}, true).equals("HDR10, Dolby Vision, HDR type 999");
        assert PlaybackValues.formats(new int[]{ENCODING_E_AC3_JOC, ENCODING_DTS_HD,
                ENCODING_DOLBY_TRUEHD, 999}, false)
                .equals("Dolby Digital Plus JOC, DTS-HD, Dolby TrueHD, Format 999");
        assert PlaybackValues.modes(false, true, false).equals("1080p60 no     4K24 yes     4K60 no");
        assert PlaybackValues.modes(true, false, true).equals("1080p60 yes     4K24 no     4K60 yes");
        assert PlaybackValues.numbers(new int[]{-1, 0}).equals("Not specified");
        assert PlaybackValues.numbers(new int[]{48000, 44100, 48000}).equals("44100, 48000");
    }
}
''')
            subprocess.run(['javac', '-cp', str(android), '-d', temp,
                            str(source / 'PlaybackValues.java'), str(check)], check=True)
            subprocess.run(['java', '-ea', '-cp', temp, 'com.jeremykenedy.firetv.ui.CheckPlayback'],
                           check=True)
