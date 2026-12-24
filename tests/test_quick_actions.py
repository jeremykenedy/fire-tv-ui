import os
import subprocess
import time
import unittest
import xml.etree.ElementTree as ET

SERIAL = os.environ.get('FIRE_TV_UI_ACTIONS_EMULATOR')


@unittest.skipUnless(SERIAL, 'Requires an empty Quick Actions panel open on a disposable TV emulator.')
class QuickActionsChecks(unittest.TestCase):
    def screen(self, *keys):
        for key in keys:
            subprocess.run(['adb', '-s', SERIAL, 'shell', 'input', 'keyevent', str(key)], check=True, timeout=10)
            time.sleep(0.3)
        xml = subprocess.check_output(['adb', '-s', SERIAL, 'exec-out', 'uiautomator', 'dump', '/dev/tty'],
                                      text=True, timeout=20)
        return ET.fromstring(xml.split('</hierarchy>')[0] + '</hierarchy>')

    def test_saving_and_removing_a_setting_stays_in_the_panel(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        start = self.screen()
        self.assertIsNotNone(start.find('.//node[@text="Quick Actions"]'))
        self.assertIsNotNone(start.find('.//node[@text="Add app"][@focused="true"]'))
        self.assertIsNone(start.find('.//node[@text="Remove shortcut"]'))
        picker = self.screen(20, 23)
        self.assertIsNotNone(picker.find('.//node[@text="TV settings"]'))
        saved = self.screen(23)
        self.assertIsNotNone(saved.find('.//node[@text="Added TV settings"]'))
        self.assertIsNotNone(saved.find('.//node[@text="TV settings"][@focused="true"]'))
        self.assertIsNotNone(self.screen(20, 20, 20, 20).find('.//node[@text="Remove shortcut"][@focused="true"]'))
        removed = self.screen(23, 23)
        self.assertIsNotNone(removed.find('.//node[@text="Removed TV settings"]'))
        self.assertIsNone(removed.find('.//node[@text="TV settings"]'))

    def test_launcher_shortcut_opens_and_returns_to_the_same_row(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        picker = self.screen(20, 20, 23)
        self.assertIsNotNone(picker.find('.//node[@text="Updates"]'))
        added = self.screen(23)
        self.assertIsNotNone(added.find('.//node[@text="Updates"][@focused="true"]'))
        self.assertIsNotNone(self.screen(23).find('.//node[@text="Check for updates"]'))
        self.assertIsNotNone(self.screen(4).find('.//node[@text="Updates"][@focused="true"]'))
        remaining = self.screen(20, 20, 20, 23)
        self.assertIsNotNone(remaining.find('.//node[@text="Saved setups"]'))
        self.assertIsNone(remaining.find('.//node[@text="Updates"]'))
        removed = self.screen(4, 20, 23, 23)
        self.assertIsNotNone(removed.find('.//node[@text="Removed Updates"]'))
