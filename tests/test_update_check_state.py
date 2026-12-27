from pathlib import Path
import os
import subprocess
import sys
import tempfile
import unittest
from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'scripts'))
from build import qr_library


class UpdateCheckStateChecks(unittest.TestCase):
    def test_fresh_check_resets_only_affected_rows(self):
        sdk = Path(os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT')
                   or Path.home() / 'Library/Android/sdk')
        android = sdk / 'platforms/android-36/android.jar'
        if not android.is_file():
            self.skipTest('Android SDK36 is required to load actual update activity state.')
        boot = os.pathsep.join(map(str, [android, sdk / 'build-tools/36.0.0/core-lambda-stubs.jar']))
        jar = json_runtime()
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            classes = folder / 'classes'
            classes.mkdir()
            subprocess.run(['javac', '-source', '8', '-target', '8', '-Xlint:-options',
                            '-bootclasspath', boot, '-classpath', str(qr_library()),
                            '-d', str(classes),
                            *map(str, sorted((ROOT / 'app/src').rglob('*.java')))], check=True)
            color = folder / 'android/graphics/Color.java'
            color.parent.mkdir(parents=True)
            color.write_text('package android.graphics; public class Color {public static final int WHITE=-1; public static int rgb(int r,int g,int b){return 0xff000000|(r<<16)|(g<<8)|b;}}')
            subprocess.run(['javac', '-cp', os.pathsep.join(map(str, (classes, jar, android))),
                            '-d', str(folder), str(color),
                            str(ROOT / 'tests/UpdateCheckStateTest.java')], check=True)
            subprocess.run(['java', '-cp', os.pathsep.join(map(str, (folder, classes, jar, android))),
                            'com.jeremykenedy.firetv.ui.UpdateCheckStateTest', str(folder)], check=True)
