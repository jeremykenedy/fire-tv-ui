from pathlib import Path
import subprocess
import tempfile
import unittest

from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]


class HourlyForecastChecks(unittest.TestCase):
    def test_hours_units_and_missing_data(self):
        with tempfile.TemporaryDirectory() as folder:
            runtime = str(json_runtime())
            subprocess.run(['javac', '-cp', runtime, '-d', folder,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/WidgetData.java'),
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/HourlyForecast.java'),
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/AirQuality.java'),
                            str(ROOT / 'tests/AirQualityTest.java'),
                            str(ROOT / 'tests/HourlyForecastTest.java')], check=True)
            subprocess.run(['java', '-cp', folder + ':' + runtime,
                            'com.jeremykenedy.firetv.ui.HourlyForecastTest'], check=True)
            subprocess.run(['java', '-cp', folder + ':' + runtime,
                            'com.jeremykenedy.firetv.ui.AirQualityTest'], check=True)
