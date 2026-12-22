import os
import subprocess
import time
import unittest
import xml.etree.ElementTree as ET

SERIAL = os.environ.get('FIRE_TV_UI_MEDIA_EMULATOR')
PACKAGE = 'com.jeremykenedy.firetv.ui'
LISTENER = PACKAGE + '/' + PACKAGE + '.RecommendationService'


@unittest.skipUnless(SERIAL, 'Requires a disposable emulator with Now Playing first and no active player.')
class NowPlayingChecks(unittest.TestCase):
    def shell(self, *args):
        return subprocess.check_output(['adb', '-s', SERIAL, 'shell', *args], text=True, timeout=20).strip()

    def screen(self):
        time.sleep(0.6)
        xml = subprocess.check_output(['adb', '-s', SERIAL, 'exec-out', 'uiautomator', 'dump', '/dev/tty'],
                                      text=True, timeout=20)
        return ET.fromstring(xml.split('</hierarchy>')[0] + '</hierarchy>')

    def test_access_empty_and_back(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        self.assertEqual(self.shell('getprop', 'ro.kernel.qemu'), '1')
        self.assertNotIn(PACKAGE, self.shell('settings', 'get', 'secure', 'enabled_notification_listeners'))
        self.shell('am', 'force-stop', PACKAGE)
        self.shell('am', 'start', '-W', '-n', PACKAGE + '/.MainActivity')
        time.sleep(1.5)
        self.shell('input', 'keyevent', '19', '23')
        self.assertIsNotNone(self.screen().find('.//node[@text="Manage notification access"][@focused="true"]'))
        try:
            self.shell('cmd', 'notification', 'allow_listener', LISTENER)
            self.shell('input', 'keyevent', '4')
            self.assertIsNotNone(self.screen().find('.//node[@text="Nothing playing"]'))
            self.shell('input', 'keyevent', '23')
            controls = self.screen()
            self.assertIsNotNone(controls.find('.//node[@text="Back to Home"][@focused="true"]'))
            for action in ('Pause', 'Play', 'Next', 'Previous'):
                self.assertIsNone(controls.find(f'.//node[@text="{action}"]'))
        finally:
            self.shell('cmd', 'notification', 'disallow_listener', LISTENER)
        self.shell('input', 'keyevent', '4')
        self.assertIsNotNone(self.screen().find('.//node[@text="Select to set up"]'))
