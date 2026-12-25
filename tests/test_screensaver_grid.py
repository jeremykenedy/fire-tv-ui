from pathlib import Path
import unittest

from scripts.screensaver_grid import screensaver_grid


class ScreensaverGridChecks(unittest.TestCase):
    def test_readme_shows_the_current_catalog_with_bundled_screenshots(self):
        readme = (Path(__file__).resolve().parents[1] / 'README.md').read_text()
        self.assertIn('<!-- screensavers:start -->\n' + screensaver_grid() +
                      '\n<!-- screensavers:end -->', readme, 'Run python3 scripts/screensaver_grid.py')
