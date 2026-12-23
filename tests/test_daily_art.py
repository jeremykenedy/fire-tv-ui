import hashlib
import json
from pathlib import Path
import unittest
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]


class DailyArtChecks(unittest.TestCase):
    def test_packaged_works_match_museum_credits(self):
        version = json.loads((ROOT / 'build.json').read_text())['version']
        apk = ROOT / 'dist' / f'fire-tv-ui-{version}.apk'
        if not apk.exists():
            apk = apk.with_name(f'fire-tv-ui-{version}-unsigned.apk')
        with ZipFile(apk) as archive:
            catalog = json.loads(archive.read('assets/daily-art/catalog.json'))
            self.assertGreaterEqual(len(catalog), 28)
            self.assertEqual(len({item['sha256'] for item in catalog}), len(catalog))
            for item in catalog:
                with self.subTest(work=item['id']):
                    self.assertTrue(item['artist'] and item['title'] and item['date'])
                    self.assertEqual(item['source'], f"https://www.metmuseum.org/art/collection/search/{item['id']}")
                    self.assertTrue(item['image'].startswith('https://images.metmuseum.org/'))
                    data = archive.read(f"assets/daily-art/{item['id']}.jpg")
                    self.assertEqual(hashlib.sha256(data).hexdigest(), item['sha256'])
