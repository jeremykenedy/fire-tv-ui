import os
import re
import subprocess
import time
import unittest
import xml.etree.ElementTree as ET

SERIAL = os.environ.get('FIRE_TV_UI_AUDIO_EMULATOR')


@unittest.skipUnless(SERIAL, 'Requires a TV emulator with TV and Audio focused on Home and adjustable volume.')
class TvAudioChecks(unittest.TestCase):
    def shell(self, *args):
        return subprocess.check_output(['adb', '-s', SERIAL, 'shell', *args], text=True, timeout=20).strip()

    def screen(self):
        time.sleep(0.8)
        xml = subprocess.check_output(['adb', '-s', SERIAL, 'exec-out', 'uiautomator', 'dump', '/dev/tty'],
                                      text=True, timeout=20)
        return ET.fromstring(xml.split('</hierarchy>')[0] + '</hierarchy>')

    def test_media_level_matches_android_and_back_restores_widget(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        self.assertEqual(self.shell('getprop', 'ro.kernel.qemu'), '1')
        volume = self.shell('cmd', 'media_session', 'volume', '--stream', '3', '--get')
        levels = re.search(r'volume is (\d+) in range \[\d+\.\.(\d+)\]', volume)
        self.assertIsNotNone(levels)
        label = f'Volume {levels[1]} of {levels[2]}'
        self.assertIsNotNone(self.screen().find(f'.//node[@text="{label}"]'))
        self.shell('input', 'keyevent', '23')
        detail = self.screen()
        self.assertIsNotNone(detail.find(f'.//node[@text="{label}"]'))
        self.assertIsNotNone(detail.find('.//node[@text="Back to Home"][@focused="true"]'))
        self.shell('input', 'keyevent', '4')
        self.assertIsNotNone(self.screen().find(f'.//node[@text="{label}"]'))
        self.assertEqual(self.shell('cmd', 'media_session', 'volume', '--stream', '3', '--get'), volume)
