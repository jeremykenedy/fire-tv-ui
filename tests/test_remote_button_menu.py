import json
import os
import re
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

    def open_remote_buttons(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        self.assertEqual(self.adb('shell', 'getprop', 'ro.kernel.qemu').strip(), '1')
        self.adb('shell', 'am', 'force-stop', PACKAGE)
        self.adb('shell', 'am', 'start', '-W', '-n', PACKAGE + '/.MainActivity')
        time.sleep(1.5)
        self.keys(19, 22, 22, 23)
        self.keys(20, 20, 20, 23)
        self.keys(20, 23)
        self.screen('Learn a button', 'Test a button')

    def test_unconfigured_fire_remote_stops_listening_until_setup_is_checked(self):
        self.open_remote_buttons()
        self.keys(23)
        self.screen('Cancel', 'Next, name the button')
        remote = {'id': 2, 'command': 'register', 'name': 'Test app shortcuts',
                  'vid': 0x0171, 'pid': 0x0424, 'bus': 'usb',
                  'configuration': [{'type': 100, 'data': [1]},
                                    {'type': 101, 'data': [96, 103, 105, 106, 108, 158, 744, 745, 746, 747]}]}
        with subprocess.Popen(['adb', '-s', SERIAL, 'shell', 'uinput', '-'],
                              stdin=subprocess.PIPE, text=True) as driver:
            driver.stdin.write(json.dumps(remote) + '\n')
            driver.stdin.flush()
            time.sleep(2)
            self.screen('App button 1  |  Choose app', 'factory app')
            self.keys(20, 20, 20)
            self.screen('App button 4  |  Choose app', 'Set up app buttons')
            self.keys(23)
            self.assertIn('Open an app with App button 4',
                          self.adb('exec-out', 'uiautomator', 'dump', '/dev/tty'))
            self.keys(4)
            self.keys(20)
            self.keys(23)
            self.screen('Check again', 'Home stays separate')
            self.keys(4)
            self.keys(20, 23)
            self.screen('App button 1  |  Choose app', 'Check again')

            xml = self.adb('exec-out', 'uiautomator', 'dump', '/dev/tty').split('</hierarchy>')[0]
            row = ET.fromstring(xml + '</hierarchy>').find('.//node[@text="App button 2  |  Choose app"]')
            left, top, right, bottom = map(int, re.findall(r'\d+', row.get('bounds')))
            self.adb('shell', 'input', 'tap', str((left + right) // 2), str((top + bottom) // 2))
            self.assertIn('Open an app with App button 2',
                          self.adb('exec-out', 'uiautomator', 'dump', '/dev/tty'))
            self.keys(4)
        time.sleep(1)
        self.screen('Learn a button', 'Test a button')

    def test_listening_cancel_and_timeout(self):
        self.open_remote_buttons()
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
