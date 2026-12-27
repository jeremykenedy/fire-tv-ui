from pathlib import Path
import json
import unittest

ROOT = Path(__file__).resolve().parents[1]
EXPECTED = {'facet-foundry': {'name': 'Facet Foundry',
                   'package': 'com.jeremykenedy.facetfoundry',
                   'dream': 'com.jeremykenedy.facetfoundry/.FoundryDreamService',
                   'repo': 'jeremykenedy/facet-foundry',
                   'tag': 'v1.0.0',
                   'url': 'https://github.com/jeremykenedy/facet-foundry/releases/download/v1.0.0/facet-foundry.apk',
                   'sha256': 'a3a4a4fc0e8b024985b56cc5bb71c4174550c907b251fe2e07ec51f95937dbd0',
                   'bytes': 58061,
                   'preview': 'com.jeremykenedy.facetfoundry/.PreviewActivity'},
 'prismatic-ascent': {'name': 'Prismatic Ascent',
                      'package': 'com.jeremykenedy.prismaticascent',
                      'dream': 'com.jeremykenedy.prismaticascent/.PrismaticDreamService',
                      'repo': 'jeremykenedy/prismatic-ascent',
                      'tag': 'v1.0.0',
                      'url': 'https://github.com/jeremykenedy/prismatic-ascent/releases/download/v1.0.0/prismatic-ascent.apk',
                      'sha256': '0c250d730b94af9e90ab1c57831fc29af38059b024bc180ff1de8a4891f27575',
                      'bytes': 66485,
                      'preview': 'com.jeremykenedy.prismaticascent/.PreviewActivity'}}


class GeometricScreensaverChecks(unittest.TestCase):
    def test_catalog_adds_both_signed_apps_with_their_existing_components(self):
        catalog = json.loads((ROOT / 'app/screensavers.json').read_text())
        self.assertEqual(len(catalog), 63)
        self.assertEqual([entry['id'] for entry in catalog[-2:]], ['facet-foundry', 'prismatic-ascent'])
        entries = {entry['id']: entry for entry in catalog}
        sources = json.loads((ROOT / 'app/previews/sources.json').read_text())
        for identifier, expected in EXPECTED.items():
            with self.subTest(screensaver=identifier):
                entry = entries[identifier]
                self.assertEqual({key: entry[key] for key in expected}, expected)
                package, name = entry['dream'].split('/')
                source = sources[package + '/' + package + name]
                self.assertEqual(source['settings_schema_count'], 15 if identifier == 'facet-foundry' else 13)
                self.assertIn('Google TV API 34', source['capture_note'])
                self.assertTrue((ROOT / 'app/previews/licenses' / (identifier + '-NOTICE.txt')).is_file())
                self.assertTrue((ROOT / 'app/previews/licenses' / (identifier + '-APACHE-2.0.txt')).is_file())
