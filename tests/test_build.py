import hashlib
import json
from pathlib import Path
from tempfile import TemporaryDirectory
import sys
import unittest
import xml.etree.ElementTree as ET
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'scripts'))
from patch_launcher import classes, launcher_history, java_hash, replace_once
from capture_previews import full_component, preview_file


class BuildChecks(unittest.TestCase):
    def test_offline_release_history_includes_skipped_patches_and_excludes_future_builds(self):
        with TemporaryDirectory() as directory:
            folder = Path(directory)
            for version in ('1.169.2', '1.169.10', '1.170.0', '1.169.10-beta', '1.162.0'):
                (folder / f'v{version}.md').write_text(
                    f'# Fire TV UI {version}\n\nOpen [HDMI](https://example.org)\n\n'
                    '## Upgrade guide\n\nInstall instructions\n\n## Major changes\n\nNone.\n\n'
                    '## Minor changes and fixes\n\nRestore **focus**.')
            notes = launcher_history(folder, '1.169.10')
            self.assertEqual([note['version'] for note in notes], ['1.169.10', '1.169.2'])
            self.assertEqual(notes[0]['summary'], 'Open HDMI')
            self.assertEqual(notes[0]['changes'], 'Restore focus.')
            with self.assertRaisesRegex(ValueError, 'Missing notes'):
                launcher_history(folder, '1.171.0')

    def test_app_focus_sizes_reach_home_folder_and_return_without_changing_card_scale(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the launcher to check the focus size integration.')
        built = classes(decoded)
        renderer = built['LA3/a;'].read_text()
        app = renderer.split('.method public static final g(LQ3/q;', 1)[1].split('.end method', 1)[0]
        self.assertIn('IconFocus;->shadowSize(F)F', app)
        self.assertIn('IconFocusRevision;->observe()V', app)
        scale = built['LQ3/G0;'].read_text()
        self.assertIn('IconFocus;->scale(F)F', scale)
        self.assertIn('IconFocusRevision;->observe()V', scale)
        folder = built['LQ3/C1;'].read_text()
        self.assertIn('IconFocus;->scale(F)F', folder)
        self.assertIn('IconFocus;->shadowSize(F)F', folder)
        main = built['Lcom/jeremykenedy/firetv/ui/MainActivity;'].read_text()
        resume = main.split('.method public final onResume()V', 1)[1].split('.end method', 1)[0]
        self.assertIn('LQ3/T3;->refreshIconFocusShadow()V', resume)
        refresh = built['LQ3/T3;'].read_text().split('.method public final refreshIconFocusShadow()V', 1)[1].split('.end method', 1)[0]
        self.assertIn('LQ3/T3;->k:LN/g0;', refresh)
        self.assertIn('IconFocusRevision;->changed()V', refresh)
        self.assertNotIn('->recreate()', refresh)
        self.assertEqual(renderer.count('IconFocus;->shadowSize(F)F'), 1)
        self.assertNotIn('IconFocus;->scale(F)F', renderer)

    def test_rotation_setting_restarts_the_effect_without_recreating_home(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the native launcher to check rotation lifecycle wiring.')
        built = classes(decoded)
        model = built['LQ3/T3;'].read_text()
        self.assertIn('featuredRotation:LN/g0;', model)
        self.assertIn('.method public final refreshFeaturedRotation()V', model)
        main = built['Lcom/jeremykenedy/firetv/ui/MainActivity;'].read_text()
        resume = main.split('.method public final onResume()V', 1)[1].split('.end method', 1)[0]
        self.assertIn('LQ3/T3;->refreshFeaturedRotation()V', resume)
        self.assertNotIn('->recreate()', resume)
        wallpaper = built['LO4/m;'].read_text()
        self.assertIn('iget-object v9, v0, LQ3/T3;->featuredRotation:LN/g0;', wallpaper)
        self.assertIn('filled-new-array {v2, v3, v4, v7, v9}, [Ljava/lang/Object;', wallpaper)

    def test_ui_settings_layout_row_replaces_the_duplicate_saver_route(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the launcher to check the actual Appearance route.')
        built = classes(decoded)
        launcher = built['LQ3/M7;'].read_text()
        start = launcher.index('const-string v0, "Appearance_Screensaver"')
        end = launcher.index(':goto_19e', start)
        row = launcher[start:end]
        self.assertIn('UiSettingsRow;->draw', row)
        self.assertNotIn('LA3/a;->A(', row,
                         'The legacy toggle must not remain rendered alongside its replacement.')
        shortcut = built['Lcom/jeremykenedy/firetv/ui/UiSettingsRow;'].read_text()
        self.assertIn('UiSettingsAction;-><init>', shortcut)
        self.assertIn('Layout and focus', shortcut)
        self.assertNotIn('ScreensaverAction;-><init>', shortcut)
        self.assertIn('move-object v6, p2', shortcut)
        self.assertIn('Appearance_Favorites', shortcut)
        self.assertNotIn('SharedPreferences', shortcut)

    def test_menu_moves_grid_settings_without_breaking_remote_focus(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the launcher before checking the menu integration.')
        built = classes(decoded)
        launcher = built['LQ3/M7;'].read_text()
        self.assertIn('UiMenuLabels;->display', launcher)
        self.assertIn('UpdatesAction;-><init>', launcher)
        controls = launcher.split('.method public static final l(', 1)[1].split('.end method', 1)[0]
        self.assertIn('new-array v2, v2, [Ljava/lang/Integer;', controls)
        heading = controls.split('const-string v16, "Apps per row"', 1)[1].split('move/from16 v29, v4', 1)[0]
        self.assertNotIn('LK/L0;->b', heading)
        focus = built['LQ3/k7;'].read_text()
        self.assertNotIn('Controls_AppsRow_0', focus)
        self.assertIn('Controls_AccessibilityBtn', focus)
        self.assertNotIn('Controls_AppsRow_2', built['LQ3/E1;'].read_text())
        theme = built['Landroid/support/v4/media/session/b;'].read_text()
        row = theme.split('const-string v4, "Theme Mode_Screensaver"', 1)[1]
        row = row.split('SavedSetupsRow;->draw', 1)[0]
        self.assertIn('SavedSetupsRow;->draw', theme)
        setup_rows = built['Lcom/jeremykenedy/firetv/ui/SavedSetupsRow;'].read_text()
        self.assertIn('MenuBackgroundAction;-><init>', setup_rows)
        self.assertIn('SavedSetupsAction;-><init>', setup_rows)
        self.assertIn('"Backgrounds and overlays"', setup_rows)
        self.assertIn('"Saved setups"', setup_rows)
        self.assertIn('"Theme Mode_SavedSetups"', setup_rows)
        self.assertIn('"Theme Mode_Screensaver"', setup_rows)
        self.assertIn('move-object/from16 v8, p3', setup_rows)
        self.assertIn('move-object v6, p1', setup_rows)
        manifest = ET.parse(decoded / 'AndroidManifest.xml').getroot()
        android = '{http://schemas.android.com/apk/res/android}'
        saved_activity = next(a for a in manifest.find('application').findall('activity')
                              if a.get(android + 'name') == 'com.jeremykenedy.firetv.ui.SavedSetupsActivity')
        self.assertEqual(saved_activity.get(android + 'exported'), 'false')
        for callback in ('v21', 'v22', 'v23'):
            self.assertIn('check-cast ' + callback + ', Ln4/a;', row)

    def test_grouped_cards_keep_positions_and_backgrounds_keep_main_lifecycle_hooks(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the launcher before verifying actual native integration.')
        built = classes(decoded)
        rotation = built['LQ3/h8;'].read_text()
        self.assertNotIn('LQ3/T3;->U(I)V', rotation)
        self.assertNotIn('LQ3/T3;->t0:LN/g0;', rotation)
        row = built['LQ3/r3;'].read_text()
        self.assertLess(row.index('FeaturedGroupBridge;->current'), row.index('new-instance v9, LN4/k;'),
                        'Both rendering and the existing click action must receive the current child.')
        main = built['Lcom/jeremykenedy/firetv/ui/MainActivity;'].read_text()
        bridge = built['Lcom/jeremykenedy/firetv/ui/FeaturedGroupBridge;'].read_text()
        self.assertIn('FeaturedGroups;->feedKey(Ljava/lang/String;J)', bridge)
        self.assertIn('FeaturedGroups;->current(Ljava/lang/Object;Ljava/lang/String;)', bridge)
        self.assertIn('FeaturedGroupBridge;->start', main)
        self.assertIn('FeaturedCardClock;->stop', main)
        self.assertIn('MenuBackgroundView;->resumed(Z)V', main)
        resume = main[main.index('.method public final onResume()V'):]
        resume = resume[:resume.index('.end method')]
        self.assertLess(resume.index('\n    :resume_idle_reset_done\n'), resume.index('FeaturedGroupBridge;->start'),
                        'Cold Main has no model until Compose assigns it; its clock must still start.')
        self.assertLess(resume.index('\n    :resume_idle_reset_done\n'), resume.index('MenuBackgroundView;->resumed'),
                        'Native backgrounds must start on the first resume too.')
        background = built['LQ3/T5;'].read_text()
        self.assertIn('MenuBackgroundLayer;->draw', background)
        self.assertIn('if-nez v14, :goto_3', background)
        manifest = (decoded / 'AndroidManifest.xml').read_text()
        self.assertIn('MenuBackgroundActivity', manifest)

    def test_featured_setup_keeps_required_base_navigation_callbacks(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the native launcher to check navigation callback wiring.')
        built = classes(decoded)
        base = built['LA3/a;'].read_text()
        self.assertIn('const-string v3, "onSelect"', base)
        self.assertIn('const-string v3, "onNavigateLeft"', base)
        setup = built['Lcom/jeremykenedy/firetv/ui/FeaturedCardSetupRow;'].read_text()
        manager = built['Lcom/jeremykenedy/firetv/ui/ChannelManageRow;'].read_text()
        for row in (setup, manager):
            self.assertIn('move-object v6, p2', row,
                          'Every added row must receive the actual nonnull left-navigation callback.')
            self.assertNotIn('const/4 v6, 0x0', row)
            self.assertNotIn('const/4 v4, 0x0', row, 'The focus requester is required too.')
        launcher = built['LQ3/M7;'].read_text()
        setup_call = 'invoke-static {v13, v10, v6, v12}, Lcom/jeremykenedy/firetv/ui/FeaturedCardSetupRow;->draw'
        self.assertIn(setup_call, launcher)
        self.assertIn('move-object/from16 v12, p50', launcher)
        self.assertIn('"Cards_Sources"', built['LQ3/b5;'].read_text(),
                      'Entering Cards should focus the first control, not skip the new rows.')
        self.assertIn('move-object/from16 v5, p3', setup,
                      'Channel Cards must keep the original manager callback.')
        for label in ('Channel Cards', 'Card timers', 'Cards_Channels', 'Cards_Timers'):
            self.assertIn(label, setup)
        old_row = launcher.split('const-string v0, "Appearance_ChannelManager"', 1)[1]
        old_row = old_row.split('const-string v0, "Appearance_Icons"', 1)[0]
        self.assertNotIn('LA3/a;->A(', old_row, 'Only the Cards entry should render.')
        self.assertNotIn('"Channel Manager"', launcher)
        self.assertIn('"Channel Cards"', launcher)
        self.assertNotIn('Appearance_ChannelManager', built['LQ3/A3;'].read_text())
        self.assertNotIn('Appearance_ChannelManager', built['LQ3/A4;'].read_text())
        self.assertIn('CardTimersActivity', (decoded / 'AndroidManifest.xml').read_text())
        main = built['Lcom/jeremykenedy/firetv/ui/MainActivity;'].read_text()
        dispatch = main.split('.method public final dispatchKeyEvent(', 1)[1].split('.end method', 1)[0]
        dispatch = dispatch.split('    :remote_buttons_pass', 1)[-1]
        modal = dispatch.index('LQ3/T3;->K0:LN/g0;')
        settings = dispatch.index('LQ3/T3;->m0:LN/g0;')
        self.assertLess(modal, settings,
                        'The manager must receive Back before the underlying settings handler.')
        modal_handler = dispatch[modal:settings]
        self.assertIn('if-ne v2, v1, :settings_key_consumed', modal_handler,
                      'Consume key-down without dismissing so key-up cannot close settings too.')
        self.assertIn('LQ3/S3;->a()Ljava/lang/Object;', modal_handler)
        self.assertIn('goto :settings_key_consumed', modal_handler)
        dismiss = built['LQ3/S3;'].read_text()
        self.assertIn('ChannelCardsFocus;->restore()V', dismiss,
                      'Save and Back share the existing dismiss callback and return focus.')
        self.assertIn('ChannelCardsFocus;->remember(Le0/p;)V', setup)
        self.assertIn('move-object/from16 v73, p4', launcher,
                      'Manage cards must navigate left using the existing onDismiss callback.')

    def test_featured_card_copy_preserves_the_producer_source_and_visibility(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the native launcher to check its featured card copy.')
        classes_by_name = classes(decoded)
        card = classes_by_name['LQ3/S8;'].read_text()
        start = card.index('.method public static a(LQ3/S8;)LQ3/S8;')
        copy = card[start:card.index('.end method', start)]
        self.assertIn('iget-object v2, p0, LQ3/S8;->b:Ljava/lang/String;', copy)
        self.assertNotIn('const-string v2, "Watch Next"', copy)
        self.assertIn('iget-boolean v6, p0, LQ3/S8;->f:Z', copy)
        mapper = classes_by_name['Landroid/support/v4/media/session/b;'].read_text()
        start = mapper.index('.method public static M(Ljava/util/List;Ljava/util/List;)Ljava/util/ArrayList;')
        mapper = mapper[start:mapper.index('.end method', start)]
        self.assertIn('FeaturedProgramMapper;->map', mapper)
        programs = classes_by_name['Lcom/jeremykenedy/firetv/ui/FeaturedProgramMapper;'].read_text()
        self.assertIn('const/4 v6, 0x1', programs, 'Keep the verified preview inclusion behavior unchanged.')
        self.assertNotIn('const/16 v3, 0xa', programs, 'One app must not consume a global ten-item cap.')

    def test_idle_uses_selected_saver_and_reviewed_preview_mappings(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        mapped = {item['id']: item for item in entries if 'preview' in item}
        self.assertEqual(len(mapped), 57)
        self.assertEqual(mapped['alloy-tide']['preview'],
                         'com.jeremykenedy.alloytide/.PreviewActivity')
        self.assertEqual(mapped['alloy-tide']['dream'],
                         'com.jeremykenedy.alloytide/.AlloyDreamService')
        self.assertEqual(mapped['aquarium-live']['preview'],
                         'com.jeremykenedy.aquariumlive/.PreviewActivity')
        self.assertEqual(mapped['contour-flow']['preview'],
                         'com.jeremykenedy.contourflow/.PreviewActivity')
        private_or_missing = {'androsaver', 'aquarium-4k',
                              'nebula-drift', 'skyburst-nocturne', 'snoozy', 'split-flap-drift'}
        self.assertFalse(private_or_missing.intersection(mapped))
        controls = {item['id']: item['previewControls'] for item in entries if 'previewControls' in item}
        self.assertEqual(controls, {
            'contour-flow': 'com.jeremykenedy.contourflow/.ContourFlowActivity',
            'nebula-drift': 'com.jeremykenedy.nebuladrift/.NebulaActivity',
            'split-flap-drift': 'com.jeremykenedy.splitflapdrift/.SplitFlapActivity',
        })
        self.assertEqual(mapped['aerial']['preview'],
                         'com.neilturner.aerialviews/com.neilturner.aerialviews.ui.screensaver.TestActivity')
        for entry in mapped.values():
            self.assertEqual(entry['preview'].split('/', 1)[0], entry['package'])
        decoded = ROOT / '.build/decoded'
        if decoded.exists():
            idle = classes(decoded)['LQ3/T6;'].read_text()
            self.assertIn('IdleScreensaver;->start', idle)
            self.assertNotIn('com.neilturner.aerialviews', idle)
            self.assertIn('LQ3/T3;->V(Z)V', idle)
            self.assertIn('LQ3/T3;->S(J)V', idle)

    def test_prism_published_contract_and_physical_preview(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        entry = next(item for item in entries if item['id'] == 'prism-clock')
        self.assertEqual(entry['package'], 'com.jeremykenedy.prismclock')
        self.assertEqual(entry['dream'], entry['package'] + '/.PrismDreamService')
        self.assertEqual(entry['tag'], 'v1.1.0')
        self.assertEqual(entry['bytes'], 127947)
        self.assertEqual(entry['sha256'],
                         '6d1a3204ca648033c3c0c1d68adcceb29e90ed1ff61ec24b7f65e1326b7621e8')
        self.assertEqual(entry['url'], 'https://github.com/jeremykenedy/prism-clock/releases/'
                         'download/v1.1.0/prism-clock.apk')
        source = json.loads((ROOT / 'app/previews/sources.json').read_text())[
            full_component(entry['dream'])]
        self.assertIn('physical Fire TV', source['capture_note'])
        self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(),
                         source['source_sha256'])
        preview = ROOT / 'app/previews' / preview_file(entry['dream'])
        self.assertEqual(hashlib.sha256(preview.read_bytes()).hexdigest(), source['preview_sha256'])

        self.assertEqual(source['settings_schema_count'], 12)
        self.assertEqual(source['clock_visibility'], {'key': 'show_clock', 'type': 'boolean',
                                                    'default': True, 'randomAllowed': False})
        self.assertTrue((ROOT / 'app/previews/licenses/prism-clock-NOTICE.txt').is_file())
        self.assertTrue((ROOT / 'app/previews/licenses/prism-clock-APACHE-2.0.txt').is_file())

    def test_nibbles_published_pin_and_native_preview_match(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        entry = next(item for item in entries if item['id'] == 'nibbles-hd')
        self.assertEqual(entry['package'], 'com.jeremykenedy.nibbleshd')
        self.assertEqual(entry['dream'], entry['package'] + '/.NibblesDreamService')
        self.assertEqual(entry['preview'], entry['package'] + '/.PreviewActivity')
        self.assertEqual(entry['tag'], 'v1.1.0')
        self.assertEqual(entry['bytes'], 45823)
        self.assertEqual(entry['sha256'],
                         '706f36d98cec01114de6cd46489a8a32cf286fd7b42e11a6eff8d9d33ade5d1c')
        self.assertEqual(entry['url'], 'https://github.com/jeremykenedy/nibbles-hd/releases/download/v1.1.0/nibbles-hd.apk')
        source = json.loads((ROOT / 'app/previews/sources.json').read_text())[
            full_component(entry['dream'])]
        self.assertEqual(source['settings_schema_count'], 16)
        self.assertEqual(source['min_sdk'], 23)
        self.assertEqual(source['target_sdk'], 36)
        self.assertEqual(source['signer_sha256'],
                         'cdf8f4f4fd70dbb133fe8b05b6ab165eb3e98b033ddcb7d305cf0d84d874bc75')
        self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(),
                         source['source_sha256'])
        preview = ROOT / 'app/previews' / preview_file(entry['dream'])
        self.assertEqual(hashlib.sha256(preview.read_bytes()).hexdigest(), source['preview_sha256'])
        self.assertIn('Original autonomous snake gameplay',
                      (ROOT / 'app/previews/licenses/nibbles-hd-NOTICE.txt').read_text())
        self.assertTrue((ROOT / 'app/previews/licenses/nibbles-hd-APACHE-2.0.txt').is_file())

    def test_lumen_published_pin_matches_native_preview_and_offline_notices(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        entry = next(item for item in entries if item['id'] == 'lumen-breaker')
        self.assertEqual(entry['package'], 'com.jeremykenedy.lumenbreaker')
        self.assertEqual(entry['dream'], entry['package'] + '/.LumenDreamService')
        self.assertEqual(entry['preview'], entry['package'] + '/.PreviewActivity')
        self.assertEqual(entry['tag'], 'v1.1.0')
        self.assertEqual(entry['bytes'], 222007)
        self.assertEqual(entry['sha256'],
                         'b67d0ae49f43b75321dc407aab66c22693d94b9295d3c62da2802de6c4e620b6')
        source = json.loads((ROOT / 'app/previews/sources.json').read_text())[
            full_component(entry['dream'])]
        self.assertEqual(source['settings_schema_count'], 17)
        self.assertEqual(source['min_sdk'], 23)
        self.assertEqual(source['target_sdk'], 36)
        self.assertEqual(source['signer_sha256'],
                         'd3404786108a0b54fab7bedb1119d3851bd688cdea9c4712155a9582852182e4')
        self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(),
                         source['source_sha256'])
        preview = ROOT / 'app/previews' / preview_file(entry['dream'])
        self.assertEqual(hashlib.sha256(preview.read_bytes()).hexdigest(), source['preview_sha256'])
        self.assertIn('original to Lumen Breaker',
                      (ROOT / 'app/previews/licenses/lumen-breaker-NOTICE.txt').read_text())
        self.assertTrue((ROOT / 'app/previews/licenses/lumen-breaker-APACHE-2.0.txt').is_file())

    def test_pinned_base(self):
        config = json.loads((ROOT / 'build.json').read_text())
        self.assertEqual(hashlib.sha256((ROOT / 'vendor/launcher-base.apk').read_bytes()).hexdigest(),
                         config['base_sha256'])

    def test_unknown_input_fails_closed(self):
        for value in ('unexpected', 'anchor anchor'):
            with self.assertRaises(ValueError):
                replace_once(value, 'anchor', 'new')

    def test_menu_hash_is_java_compatible(self):
        self.assertEqual(java_hash('Premium'), 0x503d6637)
        self.assertEqual(java_hash('Help'), 0x224361)

    def test_preview_components_and_assets(self):
        self.assertEqual(full_component('com.tv/.Dream'), 'com.tv/com.tv.Dream')
        self.assertEqual(preview_file('com.tv/.Dream'), preview_file('com.tv/com.tv.Dream'))
        with self.assertRaises(ValueError):
            full_component('../private/data')
        index = json.loads((ROOT / 'app/previews/index.json').read_text())
        for component, filename in index.items():
            self.assertEqual(filename, preview_file(component))
            image = ROOT / 'app/previews' / filename
            self.assertTrue(image.is_file(), component)
            self.assertTrue(image.read_bytes().startswith(b'\xff\xd8'), component)
        apk = ROOT / '.build/combined.apk'
        if (ROOT / '.build/decoded').exists():
            self.assertTrue(apk.is_file(), 'Complete the APK build before checking its artifacts')
        if apk.exists():
            with ZipFile(apk) as archive:
                self.assertIsNone(archive.testzip())
                self.assertIn('classes.dex', archive.namelist())
                self.assertIn('classes2.dex', archive.namelist())
                for filename in index.values():
                    self.assertEqual(archive.read('assets/screensaver-previews/' + filename),
                                     (ROOT / 'app/previews' / filename).read_bytes())

    def test_weather_public_release_uses_current_native_preview_and_explicit_settings(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        entry = next(item for item in entries if item['id'] == 'skycast-weather')
        self.assertEqual(entry['package'], 'com.jeremykenedy.skycastweather')
        self.assertEqual(entry['dream'], entry['package'] + '/.WeatherDreamService')
        self.assertEqual(entry['preview'], entry['package'] + '/.PreviewActivity')
        self.assertEqual(entry['tag'], 'v1.0.0')
        self.assertEqual(entry['url'], 'https://github.com/jeremykenedy/skycast-weather/releases/download/v1.0.0/skycast-weather.apk')
        self.assertEqual(entry['sha256'], 'b8680ebc7314e8687281e5d405aa84d1b0f38d1f6505193f652b96fc9cf0e7e0')
        self.assertEqual(entry['bytes'], 39552020)
        source = json.loads((ROOT / 'app/previews/sources.json').read_text())[full_component(entry['dream'])]
        self.assertEqual(source['settings_keys'], ['units', 'days', 'motion', 'show_weather', 'location'])
        self.assertFalse(source['randomizable'])
        self.assertIn('overlay OFF', source['capture_note'])
        self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(), source['source_sha256'])
        preview = ROOT / 'app/previews' / preview_file(entry['dream'])
        self.assertEqual(hashlib.sha256(preview.read_bytes()).hexdigest(), source['preview_sha256'])
        notice = (ROOT / 'app/previews/licenses/skycast-weather-NOTICE.txt').read_text()
        self.assertIn('anotherview', notice)
        self.assertIn('Creative Commons Attribution 3.0', notice)

    def test_twilight_hearth_catalog_release_and_preview_are_pinned(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        entry = next(item for item in entries if item['id'] == 'twilight-hearth')
        self.assertEqual(entry['package'], 'com.jeremykenedy.twilighthearth')
        self.assertEqual(entry['dream'], 'com.jeremykenedy.twilighthearth/.HearthDreamService')
        self.assertEqual(entry['repo'], 'jeremykenedy/twilight-hearth')
        self.assertEqual(entry['tag'], 'v1.1.0')
        self.assertEqual(entry['url'],
                         'https://github.com/jeremykenedy/twilight-hearth/releases/download/'
                         'v1.1.0/twilight-hearth.apk')
        self.assertEqual(entry['bytes'], 27207363)
        self.assertEqual(entry['sha256'],
                         'dd39810f8bf2a67af7f133554897741323d9a14d606b3fc1a441285646b440f5')

        component = full_component(entry['dream'])
        index = json.loads((ROOT / 'app/previews/index.json').read_text())
        filename = preview_file(entry['dream'])
        self.assertEqual(index[component], filename)
        sources = json.loads((ROOT / 'app/previews/sources.json').read_text())
        source = sources[component]
        original = ROOT / source['source_file']
        preview = ROOT / 'app/previews' / filename
        self.assertTrue(original.is_file())
        self.assertEqual(hashlib.sha256(original.read_bytes()).hexdigest(), source['source_sha256'])
        self.assertEqual(hashlib.sha256(preview.read_bytes()).hexdigest(), source['preview_sha256'])

    def test_hearth_release_pin_matches_verified_artifact_and_physical_preview(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        entry = next(item for item in entries if item['id'] == 'hearth-presence')
        self.assertEqual(entry['package'], 'com.jeremykenedy.hearthpresence')
        self.assertEqual(entry['dream'], 'com.jeremykenedy.hearthpresence/.HearthDreamService')
        self.assertEqual(entry['tag'], 'v1.2.0')
        self.assertEqual(entry['url'], 'https://github.com/jeremykenedy/hearth-presence/releases/download/v1.2.0/hearth-presence.apk')
        self.assertEqual(entry['sha256'],
                         '66efd76697032755bd8c8ea863d21c5e9472d5bcea00198ff5958a9d1beb08c9')
        self.assertEqual(entry['bytes'], 14768362)
        sources = json.loads((ROOT / 'app/previews/sources.json').read_text())
        source = sources[full_component(entry['dream'])]
        self.assertIn('Google TV API 34', source['capture_note'])
        self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(),
                         source['source_sha256'])
        image = ROOT / 'app/previews' / preview_file(entry['dream'])
        self.assertEqual(hashlib.sha256(image.read_bytes()).hexdigest(), source['preview_sha256'])

        self.assertEqual(source['settings_schema_count'], 19)
        self.assertEqual(source['license'], 'CC-BY-3.0')
        self.assertIn('free video library', (ROOT / 'app/previews/licenses/hearth-presence-NOTICE.txt').read_text())

    def test_rainforest_update_preserves_identity_and_physical_preview(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        self.assertEqual(len(entries), 63)
        entry = next(item for item in entries if item['id'] == 'rainforest-cascade')
        self.assertEqual(entry['package'], 'com.jeremykenedy.rainforestcascade')
        self.assertEqual(entry['dream'], 'com.jeremykenedy.rainforestcascade/.WaterfallDreamService')
        self.assertEqual(entry['tag'], 'v1.2.0')
        self.assertEqual(entry['url'], 'https://github.com/jeremykenedy/rainforest-cascade/releases/download/v1.2.0/rainforest-cascade.apk')
        self.assertEqual(entry['sha256'],
                         '748860698a156376042615d0580d5e1ffecc0348a44f22f837c1e544962eeabe')
        self.assertEqual(entry['bytes'], 6419725)
        source = json.loads((ROOT / 'app/previews/sources.json').read_text())[
            full_component(entry['dream'])]
        self.assertIn('Google TV API 34', source['capture_note'])
        self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(),
                         source['source_sha256'])
        image = ROOT / 'app/previews' / preview_file(entry['dream'])
        self.assertEqual(hashlib.sha256(image.read_bytes()).hexdigest(), source['preview_sha256'])

    def test_slot_release_preserves_installed_identity_and_verified_download(self):
        entries = json.loads((ROOT / 'app/screensavers.json').read_text())
        entry = next(item for item in entries if item['id'] == 'slot-vision')
        self.assertEqual(entry['name'], 'Slot Vision')
        self.assertEqual(entry['package'], 'com.jeremykenedy.reelatrium')
        self.assertEqual(entry['dream'], 'com.jeremykenedy.reelatrium/.ReelAtriumDreamService')
        self.assertEqual(entry['url'], 'https://github.com/jeremykenedy/slot-vision/releases/download/v1.2.1/slot-vision.apk')
        self.assertEqual(entry['sha256'],
                         '8b17cf89719325da5df7f3a4d7ac233292f24e72245150f5b4d44e141b613beb')
        self.assertEqual(entry['bytes'], 64153150)
        source = json.loads((ROOT / 'app/previews/sources.json').read_text())[
            full_component(entry['dream'])]
        self.assertEqual(source['source_project'], 'jeremykenedy/slot-vision')
        self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(),
                         source['source_sha256'])
        image = ROOT / 'app/previews' / preview_file(entry['dream'])
        self.assertEqual(hashlib.sha256(image.read_bytes()).hexdigest(), source['preview_sha256'])

    def test_new_screensaver_catalog_releases_and_previews_are_pinned(self):
        expected = {
            'nebula-drift': (
                'Nebula Drift', 'com.jeremykenedy.nebuladrift',
                'com.jeremykenedy.nebuladrift/.NebulaDreamService', 'jeremykenedy/nebula-drift',
                '4d2d7db1d07fb7a317d4461c8946969ba83b949b7a38801d9377b4275a039f30', 29368),
            'vortex-spiral': (
                'Vortex Spiral', 'com.jeremykenedy.vortexspiral',
                'com.jeremykenedy.vortexspiral/.VortexDreamService', 'jeremykenedy/vortex-spiral',
                '8b1b9220c3459abf88eca84394d726eeb4783b518d527d47addc5b363d42844f', 45773),
            'signal-rain': (
                'Signal Rain', 'com.jeremykenedy.signalrain',
                'com.jeremykenedy.signalrain/.SignalRainDreamService', 'jeremykenedy/signal-rain',
                '738703da1ca229ab7e0b15d7108f0a20287a4054e502306961a1bd29527f95aa', 738124),
            'retro-flight': (
                'Retro Flight', 'com.jeremykenedy.retroflight',
                'com.jeremykenedy.retroflight/.RetroFlightDreamService', 'jeremykenedy/retro-flight',
                '7845db142ef5f4cb4e92d96c1b6fa92ee2f7bd86fe7c47cd52627b37cc92cbf2', 53965),
            'pipeworks-dream': (
                'Pipeworks Dream', 'com.jeremykenedy.pipeworksdream',
                'com.jeremykenedy.pipeworksdream/.PipeworksDreamService', 'jeremykenedy/pipeworks-dream',
                '62a038159d8db3b04346e23b0ae68707781fa48299ae37a6f77626f9ae646082', 62276),
            'aqua-surface': (
                'Aqua Surface Drift', 'com.jeremykenedy.aquasurfacedrift',
                'com.jeremykenedy.aquasurfacedrift/.AquaSurfaceDreamService', 'jeremykenedy/aqua-surface-drift',
                '1f67718f08f8c3e5f7a9e13c6635c71540816101a50a2bf51185639d36dbf24e', 78605),
            'cloud-drift-clock': (
                'Cloud Drift Clock', 'com.jeremykenedy.clouddriftclock',
                'com.jeremykenedy.clouddriftclock/.CloudDreamService', 'jeremykenedy/cloud-drift-clock',
                'abb8fdf3abdd1c94b95106b6bd0cbdf85822ccffd4caec9cdbd6dcb99919fae8', 40297575),
            'blue-meridian': (
                'Blue Meridian', 'com.jeremykenedy.bluemeridian',
                'com.jeremykenedy.bluemeridian/.BlueMeridianDreamService', 'jeremykenedy/blue-meridian',
                '8fe46e0724314e364e8c27c2104d143009d5f744d62a1794ff13359718c7a308', 2593993),
            'earthbound-orbit': (
                'Earthbound Orbit', 'com.jeremykenedy.earthboundorbit',
                'com.jeremykenedy.earthboundorbit/.EarthboundOrbitDreamService',
                'jeremykenedy/earthbound-orbit',
                'f80b6e9df5e329dab624b6d788323a0a996747d0203ed909e13804864eb8d5d1', 1401619),
            'perseid-passage': (
                'Perseid Passage', 'com.jeremykenedy.perseidpassage',
                'com.jeremykenedy.perseidpassage/.MeteorDreamService',
                'jeremykenedy/perseid-passage',
                '9fa45a8f906fd9783d2831dcc594d3387e8f6cc5f95900be1b2447b450df4799', 33652),
            'split-flap-drift': (
                'Split-Flap Drift', 'com.jeremykenedy.splitflapdrift',
                'com.jeremykenedy.splitflapdrift/.SplitFlapDreamService',
                'jeremykenedy/split-flap-drift',
                '9cbf91acf586bdf0cb056fef5d53e204ddc9be38f9e5c994a603bbd666cbb351', 29368),
            'canopy-drift': (
                'Canopy Drift', 'com.jeremykenedy.canopydrift',
                'com.jeremykenedy.canopydrift/.CanopyDreamService',
                'jeremykenedy/canopy-drift',
                'a13aafc956aeda2cb8961a96f430eed7eca25b19fc45f552837ddcc64cb7363e', 5772375),
            'contour-flow': (
                'Contour Flow', 'com.jeremykenedy.contourflow',
                'com.jeremykenedy.contourflow/.ContourFlowDreamService',
                'jeremykenedy/contour-flow',
                '43a5e71469ae26a89ac6a62c3d75edd6b7ca552b7eb3ff7c68f16d78dc05ba0a', 87052),
            'skyburst-nocturne': (
                'Skyburst Nocturne', 'com.jeremykenedy.skyburstnocturne',
                'com.jeremykenedy.skyburstnocturne/.FireworksDreamService',
                'jeremykenedy/skyburst-nocturne',
                'ec57970dfd721312adf02dfb8bb1efeaf36caead1a4cf17afb6db1ecf2c1ad98', 45940),
            'pulse-circuit': (
                'Pulse Circuit', 'com.jeremykenedy.pulsecircuit',
                'com.jeremykenedy.pulsecircuit/.PulseDreamService',
                'jeremykenedy/pulse-circuit',
                '1397aa50fd46c968aafeb6a377e057d4eb8d79e0c556f4fbcb308f4dca2bc370', 2134860),
        }
        entries = {item['id']: item for item in json.loads((ROOT / 'app/screensavers.json').read_text())}
        index = json.loads((ROOT / 'app/previews/index.json').read_text())
        sources = json.loads((ROOT / 'app/previews/sources.json').read_text())
        for identifier, (name, package, dream, repo, digest, byte_count) in expected.items():
            entry = entries[identifier]
            self.assertEqual(entry['name'], name)
            self.assertEqual(entry['package'], package)
            self.assertEqual(entry['dream'], dream)
            self.assertEqual(entry['repo'], repo)
            release_tag = {
                'aqua-surface': 'v1.2.0',
                'blue-meridian': 'v1.1.0',
                'canopy-drift': 'v1.2.0',
                'cloud-drift-clock': 'v2.0.0',
                'contour-flow': 'v1.2.0',
                'earthbound-orbit': 'v1.1.0',
                'nebula-drift': 'v1.1.0',
                'perseid-passage': 'v1.0.0',
                'pipeworks-dream': 'v1.1.1',
                'pulse-circuit': 'v1.1.0',
                'retro-flight': 'v1.0.0',
                'signal-rain': 'v1.1.0',
                'skyburst-nocturne': 'v1.1.0',
                'split-flap-drift': 'v1.1.0',
                'vortex-spiral': 'v1.1.0',
            }[identifier]
            self.assertEqual(entry['tag'], release_tag)
            asset = 'aqua-surface-drift.apk' if identifier == 'aqua-surface' else f'{identifier}.apk'
            self.assertEqual(entry['url'],
                             f'https://github.com/{repo}/releases/download/{release_tag}/{asset}')
            self.assertEqual(entry['sha256'], digest)
            self.assertEqual(entry['bytes'], byte_count)

            component = full_component(dream)
            filename = preview_file(dream)
            self.assertEqual(index[component], filename)
            record = sources[component]
            source = ROOT / record['source_file']
            preview = ROOT / 'app/previews' / filename
            self.assertTrue(source.is_file())
            self.assertEqual(hashlib.sha256(source.read_bytes()).hexdigest(), record['source_sha256'])
            self.assertEqual(hashlib.sha256(preview.read_bytes()).hexdigest(), record['preview_sha256'])

    def test_manifest_and_features(self):
        path = ROOT / '.build/decoded/AndroidManifest.xml'
        if not path.exists():
            self.skipTest('Build the APK for artifact checks')
        android = '{http://schemas.android.com/apk/res/android}'
        root = ET.parse(path).getroot()
        self.assertEqual(root.get('package'), 'com.jeremykenedy.firetv.ui')
        self.assertEqual(root.find('application').get(android + 'label'), 'Fire TV UI')
        permissions = {node.get(android + 'name') for node in root.findall('uses-permission')}
        self.assertIn('android.permission.WRITE_SECURE_SETTINGS', permissions)
        self.assertIn('android.permission.QUERY_ALL_PACKAGES', permissions)
        self.assertNotIn('com.android.vending.BILLING', permissions)
        self.assertIn('android.permission.INTERNET', permissions)
        self.assertIn('android.permission.ACCESS_NETWORK_STATE', permissions)
        for child in root.find('application'):
            self.assertNotIn('datatransport', child.get(android + 'name', ''))
            self.assertNotIn('billingclient', child.get(android + 'name', ''))
        self.assertTrue(any(node.get(android + 'name') == 'com.amazon.ftv.screensaver'
                            for node in root.find('queries').findall('package')))
        self.assertTrue(any(node.get(android + 'name') == 'com.amazon.tv.settings.v2'
                            for node in root.find('queries').findall('package')))
        self.assertTrue(any('ScreensaverActivity' in node.get(android + 'name', '')
                            for node in root.find('application').findall('activity')))
        receiver = next(node for node in root.find('application').findall('receiver')
                        if node.get(android + 'name', '').endswith('.ScreensaverSelectionReceiver'))
        self.assertEqual(receiver.get(android + 'exported'), 'true')
        self.assertEqual(receiver.get(android + 'permission'),
                         'android.permission.WRITE_SECURE_SETTINGS')
        self.assertTrue(any(action.get(android + 'name')
                            == 'com.jeremykenedy.firetv.ui.SELECT_SCREENSAVER'
                            for action in receiver.findall('intent-filter/action')))

    def test_help_and_feature_state(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the APK for artifact checks')
        paths = classes(decoded)
        main = paths['Lcom/jeremykenedy/firetv/ui/MainActivity;'].read_text()
        self.assertIn('DeviceSettings;->initialize', main)
        self.assertNotIn('->getBoolean(Ljava/lang/String;Z)Z', main)
        self.assertNotIn('app_launch_count', main)
        self.assertNotIn('app_launch_count', paths['LQ3/T3;'].read_text())
        telemetry = paths['Lcom/google/android/datatransport/cct/CctBackendFactory;'].read_text()
        self.assertNotIn('new-instance', telemetry.split('.method public create')[1])
        settings = paths['LQ3/M7;'].read_text()
        self.assertIn('ScreensaverAction;', settings)
        self.assertNotIn('Choose installed TV screensaver', settings)
        self.assertNotIn('Premium', settings)
        self.assertNotIn('one-time purchase', settings)
        self.assertNotIn('AT4K', settings)
        self.assertNotIn('View project', settings)
        self.assertIn('HelpAction;', settings)
        self.assertIn('HelpActivity;', paths['Lcom/jeremykenedy/firetv/ui/HelpAction;'].read_text())
        with ZipFile(ROOT / '.build/combined.apk') as apk:
            self.assertEqual(apk.read('assets/help/LICENSE.txt'), (ROOT / 'LICENSE').read_bytes())
            self.assertIn(b'END OF TERMS AND CONDITIONS',
                          apk.read('assets/screensaver-previews/licenses/prism-clock-APACHE-2.0.txt'))
            guide = apk.read('classes2.dex')
            for feature in (b'Custom Video', b'Clock and Weather', b'Year Progress', b'slideshow', b'Change Icon'):
                self.assertIn(feature, guide)
            for image in ('app-focus', 'built-in', 'wallpaper', 'widgets', 'featured-cards',
                          'contrast-panel', 'activate', 'learn-shortcut', 'updates-normal', 'backup'):
                data = apk.read('assets/help/' + image + '.png')
                self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n', image)
        self.assertEqual(paths['LQ3/r8;'].read_text().count('Support via BuyMeACoffee'), 0)


if __name__ == '__main__':
    unittest.main()
