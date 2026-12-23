from pathlib import Path
import os
import subprocess
import tempfile
import unittest
from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]


class FeedHeadlineChecks(unittest.TestCase):
    def test_titles_and_input_limits(self):
        jar = json_runtime()
        with tempfile.TemporaryDirectory() as temp:
            subprocess.run(['javac', '-cp', str(jar), '-d', temp,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/FeedHeadlines.java'),
                            str(ROOT / 'tests/FeedHeadlinesTest.java')], check=True)
            subprocess.run(['java', '-cp', temp + os.pathsep + str(jar),
                            'com.jeremykenedy.firetv.ui.FeedHeadlinesTest'], check=True)
