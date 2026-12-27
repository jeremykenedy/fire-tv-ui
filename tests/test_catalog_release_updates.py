from pathlib import Path
import hashlib
import json
import unittest

ROOT = Path(__file__).resolve().parents[1]


class CatalogReleaseChecks(unittest.TestCase):
    def test_published_packages_and_native_previews_match_verified_pins(self):
        entries = {item['id']: item for item in json.loads((ROOT / 'app/screensavers.json').read_text())}
        sources = json.loads((ROOT / 'app/previews/sources.json').read_text())
        index = json.loads((ROOT / 'app/previews/index.json').read_text())
        pins = json.loads((ROOT / 'tests/catalog-release-pins.json').read_text())
        for identifier, pin in pins.items():
            with self.subTest(screensaver=identifier):
                entry = entries[identifier]
                for key in ('repo', 'tag', 'url', 'sha256', 'bytes'):
                    self.assertEqual(entry[key], pin[key])
                package, name = entry['dream'].split('/', 1)
                component = package + '/' + (package + name if name.startswith('.') else name)
                source = sources[component]
                self.assertEqual(source['source_project'], entry['repo'])
                self.assertEqual(source['source_tag'], entry['tag'])
                self.assertEqual(source['published_apk_sha256'], entry['sha256'])
                self.assertEqual(hashlib.sha256((ROOT / source['source_file']).read_bytes()).hexdigest(), source['source_sha256'])
                self.assertEqual(hashlib.sha256((ROOT / 'app/previews' / index[component]).read_bytes()).hexdigest(), source['preview_sha256'])
                for frame in ('preview', 'later', 'settings'):
                    self.assertTrue((ROOT / pin[frame + '_file']).is_file())
