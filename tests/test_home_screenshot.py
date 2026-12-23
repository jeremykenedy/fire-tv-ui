import hashlib
from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[1]
GRID = 'art/screenshots/home-ui-1.4.1-code40-fire-tv-1920.png'


class HomeScreenshotChecks(unittest.TestCase):
    def test_public_pages_show_the_original_fire_tv_grid(self):
        readme = (ROOT / 'README.md').read_text()
        gallery = (ROOT / 'docs/screenshots.md').read_text()
        self.assertIn('## Current stable interface', gallery)
        current = gallery.split('## Current stable interface', 1)[1].split('<details>', 1)[0]
        for page in (readme, current):
            images = re.findall(r'(?:!\[[^\]]*\]\(|<img\b[^>]*\bsrc=["\x27])([^)"\x27]+)', page)
            self.assertEqual([path.removeprefix('../') for path in images if 'art/screenshots/' in path], [GRID])
        self.assertEqual(hashlib.sha256((ROOT / GRID).read_bytes()).hexdigest(),
                         '523378ea047fd60a052d5478d48721471978f0e483ac11fbe08a8a0e7f4d5128')
