import os
import re
import subprocess
import time
import unittest
import xml.etree.ElementTree as ET


@unittest.skipUnless(os.environ.get('FIRE_TV_UI_MENU_TEST_SERIAL'),
                     'Set FIRE_TV_UI_MENU_TEST_SERIAL to a TV for remote navigation checks.')
class MenuNavigationChecks(unittest.TestCase):
    def adb(self, *args):
        return subprocess.check_output(
            ['adb', '-s', os.environ['FIRE_TV_UI_MENU_TEST_SERIAL'], *args], text=True, timeout=30)

    def screen(self):
        path = '/sdcard/fire-tv-ui-menu-test.xml'
        for attempt in range(3):
            self.adb('shell', 'rm', '-f', path)
            self.adb('shell', 'uiautomator', 'dump', path)
            try:
                return ET.fromstring(self.adb('shell', 'cat', path))
            except (subprocess.CalledProcessError, ET.ParseError):
                if attempt == 2:
                    raise
                time.sleep(0.5)

    def tap(self, label):
        deadline = time.monotonic() + 10
        while True:
            matches = [node for node in self.screen().iter('node')
                       if label in (node.get('text'), node.get('content-desc'))]
            if matches:
                break
            self.assertLess(time.monotonic(), deadline, 'Missing control: ' + label)
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', matches[0].get('bounds')))
        self.adb('shell', 'input', 'tap', str((x1 + x2) // 2), str((y1 + y2) // 2))

    def assert_home(self):
        screen = self.screen()
        # UI Automator can return an empty tree as Home replaces the icon picker.
        if not any(node.get('text') or node.get('content-desc') for node in screen.iter('node')):
            screen = self.screen()
        self.assertFalse(any(node.get('text') == 'Settings' for node in screen.iter('node')))
        self.assertTrue(any(node.get('content-desc') == 'Preferences'
                            for node in screen.iter('node')))
        self.assertIn('com.jeremykenedy.firetv.ui/.MainActivity',
                      self.adb('shell', 'dumpsys', 'activity', 'activities'))

    def test_startup_controls_match_the_tv(self):
        self.adb('shell', 'am', 'force-stop', 'com.jeremykenedy.firetv.ui')
        self.adb('shell', 'am', 'start', '-W', '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
        self.tap('Preferences')
        self.tap('Startup and protection')
        screen = self.screen()
        labels = ' '.join(node.get('text', '') for node in screen.iter('node'))
        self.assertIn('as startup and Home app', labels)
        self.assertIn('Protect screensaver and other settings', labels)
        fire_tv = 'feature:amazon.hardware.fire_tv' in self.adb('shell', 'pm', 'list', 'features')
        for label in ('Amazon system auto-updates', 'Amazon Appstore', 'Keep ADB debugging enabled'):
            self.assertEqual(label in labels, fire_tv, label)
        home_chooser = any(node.get('text', '').lower().startswith(('default home app:', 'choose default home app'))
                           for node in screen.iter('node'))
        if fire_tv:
            self.assertFalse(home_chooser)
        else:
            # Match Android's system-only default handler for the Home picker.
            chooser = self.adb('shell', 'cmd', 'package', 'resolve-activity', '--brief',
                               '--query-flags', '1114112', '-a', 'android.settings.HOME_SETTINGS')
            if '/' in chooser:
                self.assertTrue(home_chooser)
            self.assertNotIn('Amazon update', labels)
            self.assertNotIn('Fire OS', labels)
        self.adb('shell', 'input', 'keyevent', '4')

    def test_wallpaper_preview_is_reachable_and_rejects_plain_http(self):
        self.adb('shell', 'am', 'force-stop', 'com.jeremykenedy.firetv.ui')
        self.adb('shell', 'am', 'start', '-W', '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
        self.tap('Preferences')
        self.assertIsNotNone(self.screen().find(".//node[@text='Theme and wallpaper']"))
        self.adb('shell', 'input', 'keyevent', '20', '23')
        self.assertIsNotNone(self.screen().find(".//node[@text='Wallpaper theme']"))
        self.adb('shell', 'input', 'keyevent', '20', '20', '20', '23')
        self.assertIsNotNone(self.screen().find(".//node[@text='Enter Image URL']"))
        self.adb('shell', 'input', 'text', 'http://example.invalid/test.jpg')
        self.adb('shell', 'input', 'keyevent', '4')
        self.screen()
        self.adb('shell', 'input', 'keyevent', '20', '22')
        focus = self.screen().find(".//node[@focused='true']")
        self.assertIsNotNone(focus)
        self.assertIn('Preview', [node.get('text') for node in focus.iter('node')])
        self.adb('shell', 'input', 'keyevent', '23')
        self.assertIsNotNone(self.screen().find(".//node[@text='http://example.invalid/test.jpg']"))
        self.adb('shell', 'input', 'keyevent', '4')

    def test_background_paging_keeps_current_choice_until_select(self):
        self.adb('shell', 'am', 'force-stop', 'com.jeremykenedy.firetv.ui')
        self.adb('shell', 'am', 'start', '-W', '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
        self.tap('Preferences')
        self.assertIsNotNone(self.screen().find(".//node[@text='Theme and wallpaper']"))
        self.adb('shell', 'input', 'keyevent', '20', '23')
        self.assertIsNotNone(self.screen().find(".//node[@text='Wallpaper theme']"))
        self.adb('shell', 'input', 'keyevent', *(['20'] * 7))
        focus = self.screen().find(".//node[@focused='true']")
        self.assertIn('Backgrounds and overlays', [node.get('text') for node in focus.iter('node')])
        self.adb('shell', 'input', 'keyevent', '23')
        original = self.screen().find(".//node[@focused='true']").get('text')
        self.assertTrue(original.startswith('Background:'))
        self.adb('shell', 'input', 'keyevent', '23')
        first = self.screen()
        selected = first.find(".//node[@checked='true']").get('text')
        direction = '21' if first.find(".//node[@text='Juneteenth scene']") is not None else '22'
        self.adb('shell', 'input', 'keyevent', direction)
        after = self.screen()
        self.adb('shell', 'input', 'keyevent', '82')
        caption = self.screen().find(".//node[@class='android.widget.TextView']").get('text')
        self.assertIn('Select to apply', caption)
        self.adb('shell', 'input', 'keyevent', '22')
        changed = self.screen().find(".//node[@class='android.widget.TextView']").get('text')
        self.assertNotEqual(caption, changed)
        self.adb('shell', 'input', 'keyevent', '4')
        self.assertNotIn('Select to apply', ' '.join(n.get('text', '') for n in self.screen().iter('node')))
        self.assertNotEqual([n.get('text') for n in first.iter('node')],
                            [n.get('text') for n in after.iter('node')])
        self.adb('shell', 'input', 'keyevent', '4')
        self.assertEqual(self.screen().find(".//node[@focused='true']").get('text'), original)
        self.adb('shell', 'input', 'keyevent', '23')
        self.assertEqual(self.screen().find(".//node[@checked='true']").get('text'), selected)
        self.adb('shell', 'input', 'keyevent', '4', '4')

    def open_app_manager(self):
        self.adb('shell', 'am', 'force-stop', 'com.jeremykenedy.firetv.ui')
        self.adb('shell', 'am', 'start', '-W', '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
        self.tap('Preferences')
        self.tap('UI settings')
        self.assertTrue(any(n.get('text') == 'Apps' for n in self.screen().iter('node')))
        self.adb('shell', 'input', 'keyevent', '23')
        panel = self.screen()
        deadline = time.monotonic() + 35
        while any(n.get('text', '').startswith('Finding installed apps') for n in panel.iter('node')):
            self.assertFalse(any(n.get('text') == 'Save' for n in panel.iter('node')))
            self.assertLess(time.monotonic(), deadline, 'App discovery did not finish')
            panel = self.screen()
        self.assertTrue(any(n.get('text') == 'Save' for n in panel.iter('node')))
        return panel

    def test_back_from_layout_returns_to_ui_settings_and_parent(self):
        self.adb('shell', 'am', 'force-stop', 'com.jeremykenedy.firetv.ui')
        self.adb('shell', 'am', 'start', '-W', '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
        self.tap('Preferences')
        self.tap('UI settings')
        self.adb('shell', 'input', 'keyevent', *(['20'] * 6), '23')
        self.assertTrue(any(node.get('text', '').startswith('Apps per row') for node in self.screen().iter('node')))
        self.adb('shell', 'input', 'keyevent', '4')
        focus = self.screen().find(".//node[@focused='true']")
        self.assertIsNotNone(focus)
        self.assertEqual([node.get('text') for node in focus.iter('node') if node.get('text')], ['Layout and focus'])
        self.back_to_settings()

    def back_from_app_manager(self):
        self.adb('shell', 'input', 'keyevent', '4')
        self.assertIsNotNone(self.screen().find(".//node[@text='Apps']"))
        self.back_to_settings()

    def back_to_settings(self):
        self.adb('shell', 'input', 'keyevent', '4')
        panel = self.screen()
        self.assertIsNotNone(panel.find(".//node[@text='Settings']"))
        focus = panel.find(".//node[@focused='true']")
        self.assertIsNotNone(focus)
        self.assertIn('UI settings', [node.get('text') for node in focus.iter('node')])
        self.adb('shell', 'input', 'keyevent', '4')
        self.assert_home()

    def test_app_manager_large_text(self):
        if self.adb('shell', 'getprop', 'ro.kernel.qemu').strip() != '1':
            self.skipTest('Text size changes are limited to the emulator')
        scale = self.adb('shell', 'settings', 'get', 'system', 'font_scale').strip()
        try:
            self.adb('shell', 'settings', 'put', 'system', 'font_scale', '2.0')
            panel = self.open_app_manager()

            def height(label, index=0):
                nodes = panel.findall(f".//node[@text='{label}']")
                self.assertTrue(nodes, label)
                node = nodes[index]
                _, top, _, bottom = map(int, re.findall(r'\d+', node.get('bounds')))
                return bottom - top

            # The background UI settings menu can also expose an Apps row.
            self.assertGreaterEqual(height('Apps', -1), height('App') * 0.75)
            self.assertEqual(height('Icon'), height('App'))
            self.assertEqual(height('Settings'), height('App'))
            self.assertGreaterEqual(height('Pick'), height('Save'))

            focused = ".//node[@focused='true']"
            mark = ".//node[@text='✓']"
            box = panel.find(focused)
            self.assertIsNotNone(box)
            if box.find(mark) is None:
                self.adb('shell', 'input', 'keyevent', '23')
                box = self.screen().find(focused)
                self.assertIsNotNone(box)
            tick = box.find(mark)
            self.assertIsNotNone(tick)
            _, top, _, bottom = map(int, re.findall(r'\d+', box.get('bounds')))
            _, tick_top, _, tick_bottom = map(int, re.findall(r'\d+', tick.get('bounds')))
            self.assertGreaterEqual(tick_top, top)
            self.assertLessEqual(tick_bottom, bottom)
            self.back_from_app_manager()
        finally:
            if scale == 'null':
                self.adb('shell', 'settings', 'delete', 'system', 'font_scale')
            else:
                self.adb('shell', 'settings', 'put', 'system', 'font_scale', scale)

    def test_back_closes_app_manager_before_ui_settings(self):
        self.open_app_manager()
        self.adb('shell', 'input', 'keyevent', '23')
        self.assertTrue(any(n.get('text') == 'App Manager' for n in self.screen().iter('node')))
        self.adb('shell', 'input', 'keyevent', '4')
        labels = [n.get('text') for n in self.screen().iter('node')]
        self.assertNotIn('App Manager', labels)
        self.assertIn('UI settings', labels)
        self.assertIn('Apps', labels)
        self.adb('shell', 'input', 'keyevent', '23')
        self.assertTrue(any(n.get('text') == 'App Manager' for n in self.screen().iter('node')))
        self.back_from_app_manager()

    def test_back_from_resized_help_keeps_settings(self):
        if self.adb('shell', 'getprop', 'ro.kernel.qemu').strip() != '1':
            self.skipTest('Text size changes are limited to the emulator')
        scale = self.adb('shell', 'settings', 'get', 'system', 'font_scale').strip()
        try:
            self.adb('shell', 'settings', 'put', 'system', 'font_scale', '1.0')
            self.adb('shell', 'am', 'force-stop', 'com.jeremykenedy.firetv.ui')
            self.adb('shell', 'am', 'start', '-W', '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
            self.tap('Preferences')
            self.tap('Help')
            self.adb('shell', 'settings', 'put', 'system', 'font_scale', '1.5')
            self.assertTrue(any(n.get('text') == 'App focus' for n in self.screen().iter('node')))
            self.adb('shell', 'input', 'keyevent', '20', '21')
            self.assertTrue(any('Back to close' in n.get('text', '') for n in self.screen().iter('node')))
            self.adb('shell', 'input', 'keyevent', '4')
            self.assertTrue(any(n.get('text') == 'App icons' and n.get('focused') == 'true'
                                for n in self.screen().iter('node')))
            self.adb('shell', 'input', 'keyevent', '4')
            self.assertTrue(any(n.get('text') == 'Help' for n in self.screen().iter('node')))
            self.adb('shell', 'input', 'keyevent', *(['20'] * 12))
            labels = {node.get('text') for node in self.screen().iter('node')}
            self.assertIn('Network and IP', labels)
            self.assertIn('Settings', labels)
            self.adb('shell', 'input', 'keyevent', '4')
            self.assert_home()
        finally:
            if scale == 'null':
                self.adb('shell', 'settings', 'delete', 'system', 'font_scale')
            else:
                self.adb('shell', 'settings', 'put', 'system', 'font_scale', scale)

    def test_remote_menu_dismissal_and_home(self):
        self.adb('shell', 'am', 'start', '-a', 'android.intent.action.MAIN',
                 '-c', 'android.intent.category.HOME',
                 '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
        self.assert_home()
        for key in (4, 4, 82, 3):
            self.tap('Preferences')
            self.assertTrue(any(node.get('text') == 'Settings'
                                for node in self.screen().iter('node')))
            self.adb('shell', 'input', 'keyevent', str(key))
            self.assert_home()
        self.tap('Preferences')
        for label, title in [('Theme and wallpaper', 'Wallpaper theme'), ('Remote controls', 'Remote & Boot Controls')]:
            self.tap(label)
            self.assertIsNotNone(self.screen().find(".//node[@text='%s']" % title))
            self.adb('shell', 'input', 'keyevent', '4')
            panel = self.screen()
            self.assertIsNotNone(panel.find(".//node[@text='Settings']"))
            focus = panel.find(".//node[@focused='true']")
            self.assertIsNotNone(focus)
            self.assertIn(label, [node.get('text') for node in focus.iter('node')])
        self.adb('shell', 'input', 'keyevent', '4')
        self.assert_home()
        self.tap('Preferences')
        self.adb('shell', 'input', 'keyevent', '4')
        self.assert_home()

    def test_home_dismisses_long_press_app_menu(self):
        self.adb('shell', 'am', 'start', '-a', 'android.intent.action.MAIN',
                 '-c', 'android.intent.category.HOME',
                 '-n', 'com.jeremykenedy.firetv.ui/.MainActivity')
        time.sleep(2)
        self.adb('shell', 'input', 'keyevent', *(['19'] * 8))
        self.adb('shell', 'input', 'keyevent', '20')
        focused = [node for node in self.screen().iter('node')
                   if node.get('focused') == 'true']
        if any(child.get('text') == 'Watch Next'
               for node in focused for child in node.iter('node')):
            self.adb('shell', 'input', 'keyevent', '20')
        self.adb('shell', 'input', 'keyevent', '--longpress', '23')
        self.assertTrue(any(n.get('text') == 'Change Icon' for n in self.screen().iter('node')))
        self.adb('shell', 'input', 'keyevent', '3')
        time.sleep(2)
        self.assert_home()
        self.assertFalse(any(n.get('text') == 'Change Icon' for n in self.screen().iter('node')))

        self.adb('shell', 'input', 'keyevent', '--longpress', '23')
        menu = self.screen()
        actions = [n.get('text') for n in menu.iter('node') if n.get('text')]
        self.assertIn('Move App', actions)
        self.assertIn('Change Icon', actions)
        for direction, label in [('20', 'Cancel'), ('19', 'Move App')]:
            self.adb('shell', 'input', 'keyevent', *([direction] * 12))
            row = self.screen().find(".//node[@focused='true']")
            self.assertIsNotNone(row, label)
            self.assertIn(label, [child.get('text') for child in row.iter('node')])
        steps = actions.index('Change Icon') - actions.index('Move App')
        self.adb('shell', 'input', 'keyevent', *(['20'] * steps), '23')
        self.assertTrue(any(n.get('text') == 'Choose icon' for n in self.screen().iter('node')))
        self.adb('shell', 'input', 'keyevent', '4')
        self.adb('shell', 'input', 'keyevent', '3')
