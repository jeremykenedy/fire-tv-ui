from pathlib import Path
import subprocess
import tempfile
import unittest

from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]


class HistoryDayChecks(unittest.TestCase):
    def test_leap_date_and_saved_events(self):
        with tempfile.TemporaryDirectory() as folder:
            runtime = str(json_runtime())
            subprocess.run(['javac', '-cp', runtime, '-d', folder,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/HistoryDay.java'),
                            str(ROOT / 'tests/HistoryDayTest.java')], check=True)
            subprocess.run(['java', '-cp', folder + ':' + runtime,
                            'com.jeremykenedy.firetv.ui.HistoryDayTest'], check=True)
