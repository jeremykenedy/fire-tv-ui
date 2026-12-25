from pathlib import Path
import unittest

from scripts.screensaver_grid import gallery_page, screensaver_grid


class ScreensaverGridChecks(unittest.TestCase):
    def test_readme_shows_the_current_catalog_with_bundled_screenshots(self):
        root = Path(__file__).resolve().parents[1]
        readme = (root / 'README.md').read_text()
        self.assertIn('href="docs/screensaver-gallery.md"', readme)
        self.assertEqual((root / 'docs/screensaver-gallery.md').read_text(), gallery_page())
        self.assertIn('<!-- screensavers:start -->\n' + screensaver_grid() +
                      '\n<!-- screensavers:end -->', readme, 'Run python3 scripts/screensaver_grid.py')
