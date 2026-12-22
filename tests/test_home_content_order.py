from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class HomeContentOrderChecks(unittest.TestCase):
    def test_shared_order_preserves_unavailable_positions(self):
        with tempfile.TemporaryDirectory() as folder:
            subprocess.run(['javac', '-d', folder, *[str(ROOT / path) for path in (
                'app/src/com/jeremykenedy/firetv/ui/FeaturedCardRules.java',
                'app/src/com/jeremykenedy/firetv/ui/CardOrderRules.java',
                'app/src/com/jeremykenedy/firetv/ui/HomeContentOrderRules.java',
                'tests/HomeContentOrderTest.java')]], check=True)
            subprocess.run(['java', '-cp', folder, 'com.jeremykenedy.firetv.ui.HomeContentOrderTest'], check=True)
