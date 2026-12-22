import os
import subprocess
import time
import unittest
import xml.etree.ElementTree as ET

SERIAL = os.environ.get('FIRE_TV_UI_REMOTE_BUTTONS_EMULATOR')
PACKAGE = 'com.jeremykenedy.firetv.ui'


@unittest.skipUnless(SERIAL, 'Requires an emulator with launcher onboarding complete.')
class RemoteButtonMenuChecks(unittest.TestCase):
    def adb(self, *args):
        return subprocess.check_output(['adb', '-s', SERIAL, *args], text=True, timeout=25)

    def keys(self, *codes):
        self.adb('shell', 'input', 'keyevent', *map(str, codes))
        time.sleep(0.5)

    def screen(self, focus, message):
        xml = self.adb('exec-out', 'uiautomator', 'dump', '/dev/tty').split('</hierarchy>')[0]
        root = ET.fromstring(xml + '</hierarchy>')
        self.assertEqual(root.find('.//node[@focused="true"]').get('text'), focus)
        self.assertIn(message, ' '.join(node.get('text', '') for node in root.iter('node')))

    def test_listening_cancel_and_timeout(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        self.assertEqual(self.adb('shell', 'getprop', 'ro.kernel.qemu').strip(), '1')
        self.adb('shell', 'am', 'force-stop', PACKAGE)
        self.adb('shell', 'am', 'start', '-W', '-n', PACKAGE + '/.MainActivity')
        time.sleep(1.5)
        self.keys(19, 22, 22, 23)
        self.keys(20, 20, 20, 23)
        self.keys(20, 23)
        self.screen('Learn a button', 'Test a button')
        self.keys(23)
        self.screen('Cancel', 'Next, name the button')
        self.keys(4)
        self.screen('Learn a button', 'Learning cancelled')
        self.keys(20, 23)
        self.screen('Cancel', 'Testing')
        self.keys(23)
        self.screen('Test a button', 'Test cancelled')
        self.keys(23)
        time.sleep(15)
        self.screen('Test a button', 'No supported shortcut received')
