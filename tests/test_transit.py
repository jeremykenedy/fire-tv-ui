from pathlib import Path
import os
import subprocess
import tempfile
import unittest
from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]


class TransitChecks(unittest.TestCase):
    def test_departure_predictions_and_service_exceptions(self):
        jar = json_runtime()
        with tempfile.TemporaryDirectory() as temp:
            subprocess.run(['javac', '-cp', str(jar), '-d', temp,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/Transit.java'),
                            str(ROOT / 'tests/TransitTest.java')], check=True)
            subprocess.run(['java', '-cp', temp + os.pathsep + str(jar),
                            'com.jeremykenedy.firetv.ui.TransitTest'], check=True)
