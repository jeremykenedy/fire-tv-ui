import os
import struct
import subprocess
import time
import unittest

SERIAL = os.environ.get('FIRE_TV_UI_STARTUP_EMULATOR')
PACKAGE = 'com.jeremykenedy.firetv.ui'


@unittest.skipUnless(SERIAL, 'Requires an onboarded TV emulator with a static background and visible apps.')
class HomeStartupChecks(unittest.TestCase):
    def adb(self, *args):
        return subprocess.check_output(['adb', '-s', SERIAL, *args], timeout=20)

    def tile_edges(self):
        frame = self.adb('exec-out', 'screencap')
        width, height, format_id = struct.unpack_from('<3I', frame)
        self.assertIn(format_id, (1, 2))
        pixels = memoryview(frame)[-width * height * 4:]
        # Compare high-contrast detail below the clock, ignoring flat wallpaper.
        return {i for y in range(height // 4, height, 4)
                for i in range(y * width * 4, ((y + 1) * width - 8) * 4, 16)
                if abs(pixels[i + 1] - pixels[i + 33]) > 60}

    def setUp(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        self.assertEqual(self.adb('shell', 'getprop', 'ro.kernel.qemu').strip(), b'1')
        self.adb('shell', 'am', 'force-stop', PACKAGE)
        result = self.adb('shell', 'am', 'start', '-W', '-n', PACKAGE + '/.MainActivity')
        self.assertIn(b'Status: ok', result)

    def test_tiles_appear_before_the_old_intro_finished(self):
        time.sleep(0.45)
        early = self.tile_edges()
        time.sleep(1.5)
        settled = self.tile_edges()
        self.assertGreater(len(settled), 100, 'Use a fixture with visible high-contrast app icons')
        self.assertGreater(len(early & settled) / len(settled), 0.6, 'Home was still missing tile detail')

    def test_quick_focus_reversal_restores_the_original_tiles(self):
        time.sleep(1.5)
        initial = self.tile_edges()
        self.adb('shell', 'input', 'keyevent', '22')
        time.sleep(0.5)
        moved = self.tile_edges()
        changed = initial ^ moved
        self.assertGreater(len(changed), 30, 'Use a row with two visible apps and focus growth')

        self.adb('shell', 'input keyevent 21; sleep 0.05; input keyevent 22; sleep 0.05; input keyevent 21')
        time.sleep(0.5)
        returned = self.tile_edges()
        self.assertLess(len((returned ^ initial) & changed), len(changed) * 0.1,
                        'Rapid navigation left a tile in the wrong focus state')
