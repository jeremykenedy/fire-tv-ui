import os
import re
import subprocess
import time
import unittest
import xml.etree.ElementTree as ET

SERIAL = os.environ.get('FIRE_TV_UI_UPDATES_EMULATOR')
PACKAGE = 'com.jeremykenedy.firetv.ui'


@unittest.skipUnless(SERIAL, 'Requires a configured emulator with icon access and an older Aerial Views.')
class UpdatesRemoteChecks(unittest.TestCase):
    def shell(self, *args):
        return subprocess.check_output(['adb', '-s', SERIAL, 'shell', *args], text=True, timeout=20).strip()

    def keys(self, *codes):
        self.shell('input', 'keyevent', *map(str, codes))
        time.sleep(0.4)

    def focused(self, expected):
        deadline = time.monotonic() + 25
        while True:
            xml = subprocess.check_output(
                ['adb', '-s', SERIAL, 'exec-out', 'uiautomator', 'dump', '/dev/tty'],
                text=True, timeout=20).split('</hierarchy>')[0]
            root = ET.fromstring(xml + '</hierarchy>')
            node = root.find('.//node[@focused="true"]')
            value = (node.get('content-desc') or node.get('text')) if node is not None else ''
            if value.startswith(expected) or time.monotonic() >= deadline:
                self.assertTrue(value.startswith(expected), (expected, value))
                return root
            time.sleep(0.3)

    def open_updates(self):
        self.assertTrue(SERIAL.startswith('emulator-'))
        self.assertEqual(self.shell('getprop', 'ro.kernel.qemu'), '1')
        self.shell('am', 'force-stop', PACKAGE)
        self.shell('am', 'start', '-W', '-n', PACKAGE + '/.MainActivity')
        time.sleep(1.5)
        self.keys(19, 19, 19, 22, 22, 23)
        self.keys(*([20] * 9))
        self.keys(23)
        self.focused('Check for updates')

    def move_to_icons(self):
        self.keys(20)
        self.focused("What's new in Fire TV UI")
        self.keys(20)
        self.focused('Add missing icon files')

    def check_aerial(self):
        self.move_to_icons()
        self.keys(20, 20)
        self.focused('Aerial Views: Check this app')
        self.keys(23)

    def test_individual_check_refreshes_a_recent_result(self):
        self.open_updates()
        for attempt in range(2):
            if attempt:
                self.keys(4)
                self.keys(23)
                self.focused('Check for updates')
            self.check_aerial()
            root = self.focused('Aerial Views: Check again')
            self.assertTrue(any(n.get('text') == 'Aerial Views  |  Update available.'
                                for n in root.iter('node')))

    def test_updates_only_keeps_checked_results_and_returns_to_all_apps(self):
        self.open_updates()
        self.check_aerial()
        self.focused('Aerial Views: Check again')
        self.keys(19, 19, 19, 19, 19, 21)
        filtered = self.focused('Aerial Views: Check again')
        labels = [n.get('text', '') for n in filtered.iter('node')]
        self.assertTrue(any('Updates only (1)' in item for item in labels))
        self.assertNotIn('Shared icons', labels)
        self.assertNotIn('Fire TV UI', labels)
        self.keys(22)
        self.focused('Aerial Views release details')
        self.keys(4)
        restored = self.focused('Aerial Views release details')
        labels = [n.get('text', '') for n in restored.iter('node')]
        self.assertIn('Shared icons', labels)
        self.assertIn('Update All (1)', labels)
        self.keys(85)
        self.focused('Aerial Views: Check again')
        self.keys(19, 19, 21)
        self.focused('Check for updates')
        self.keys(20)
        self.focused('Update All (1)')
        self.move_to_icons()
        self.keys(20, 20)
        self.focused('Aerial Views: Check again')

    def test_launcher_result_survives_text_size_change(self):
        self.open_updates()
        self.check_aerial()
        self.focused('Aerial Views: Check again')
        self.keys(19, 23)
        self.focused('Fire TV UI: Check again')
        self.keys(22)
        self.focused('Fire TV UI release details')
        scale = self.shell('settings', 'get', 'system', 'font_scale')
        try:
            self.shell('settings', 'put', 'system', 'font_scale', '1.0' if scale == '1.5' else '1.5')
            time.sleep(1.5)
            root = self.focused('Fire TV UI release details')
            self.assertTrue(any(n.get('text', '').startswith('Fire TV UI  |  No update needed')
                                for n in root.iter('node')))
            self.keys(21)
            self.focused('Fire TV UI: Check again')
        finally:
            if scale == 'null':
                self.shell('settings', 'delete', 'system', 'font_scale')
            else:
                self.shell('settings', 'put', 'system', 'font_scale', scale)

    def test_update_all_stays_visible_at_double_text_size(self):
        scale = self.shell('settings', 'get', 'system', 'font_scale')
        try:
            self.shell('settings', 'put', 'system', 'font_scale', '2.0')
            self.open_updates()
            self.check_aerial()
            self.focused('Aerial Views: Check again')
            self.keys(22)
            details = self.focused('Aerial Views release details')
            self.assertIsNotNone(details.find('.//node[@text="Update All (1)"]'))
            self.keys(19, 19, 19, 19)
            self.focused('Update All (1)')
            self.move_to_icons()
        finally:
            if scale == 'null':
                self.shell('settings', 'delete', 'system', 'font_scale')
            else:
                self.shell('settings', 'put', 'system', 'font_scale', scale)

    def test_icon_retry_and_aerial_install_focus(self):
        self.open_updates()
        self.assertTrue(self.shell('pm', 'path', 'com.neilturner.aerialviews'))
        self.move_to_icons()
        self.keys(23)
        self.focused('Add missing icon files')
        self.keys(20, 20)
        self.focused('Aerial Views: Check this app')
        self.keys(23)
        self.focused('Aerial Views: Check again')
        self.keys(22)
        self.focused('Aerial Views release details')
        self.keys(82)
        self.focused('Aerial Views: Check again')
        self.keys(19, 19, 19, 19)
        self.focused('Update All (1)')
        self.keys(23)
        dialog = self.focused('Update All')
        review = next(n.get('text') for n in dialog.iter('node') if n.get('text', '').startswith('Download '))
        self.assertIn('Aerial Views', review)
        self.assertIn(' free', review)
        self.assertNotIn('Fire TV UI', review)
        self.keys(4)
        self.focused('Update All (1)')
        self.keys(19)
        self.focused('Check for updates')
        self.keys(22)
        self.focused('Aerial Views: Check again')
        self.keys(19, 20)
        self.focused('Aerial Views: Check again')
        self.keys(22, 21)
        self.focused('Aerial Views: Check again')

        if 'package:com.androsaver' in self.shell('pm', 'list', 'packages', 'com.androsaver').splitlines():
            self.keys(20)
            self.focused('AndroSaver: Check this app')
            self.keys(23)
            root = self.focused('AndroSaver: Why blocked?')
            viewport = root.find('.//node[@class="android.widget.ScrollView"]')
            summary = viewport.find('.//node[@text="AndroSaver"]/..')
            self.assertIsNotNone(summary)
            top, bottom = map(int, re.findall(r',(\d+)\]', viewport.get('bounds')))
            start, end = map(int, re.findall(r',(\d+)\]', summary.get('bounds')))
            self.assertGreater(start, top, 'App name is cut off')
            self.assertLess(end, bottom, 'Check result is cut off')
            self.keys(82)
            root = self.focused('Aerial Views: Check again')
            self.assertTrue(any(n.get('text', '').startswith('Aerial Views  |  Update available')
                                for n in root.iter('node')))
