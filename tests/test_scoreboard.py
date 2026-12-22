from pathlib import Path
import subprocess
import tempfile
import unittest

from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]


class ScoreboardChecks(unittest.TestCase):
    def test_matchday_results_and_schedule(self):
        with tempfile.TemporaryDirectory() as folder:
            runtime = str(json_runtime())
            subprocess.run(['javac', '-cp', runtime, '-d', folder,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/Scoreboard.java'),
                            str(ROOT / 'tests/ScoreboardTest.java')], check=True)
            subprocess.run(['java', '-cp', folder + ':' + runtime,
                            'com.jeremykenedy.firetv.ui.ScoreboardTest'], check=True)
