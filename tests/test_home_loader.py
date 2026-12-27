from pathlib import Path
import subprocess
import tempfile
import unittest

SOURCE = Path(__file__).resolve().parents[1] / 'app/src/com/jeremykenedy/firetv/ui'


class LoaderSettingsChecks(unittest.TestCase):
    def test_preview_apply_reset_and_invalid_preferences(self):
        with tempfile.TemporaryDirectory() as folder:
            prefs = Path(folder) / 'SharedPreferences.java'
            prefs.write_text('''package android.content;
public class SharedPreferences {
    public java.util.Map<String,Object> values = new java.util.HashMap<>();
    public int getInt(String k,int fallback){return (int) values.getOrDefault(k,fallback);}
    public boolean getBoolean(String k,boolean fallback){return (boolean) values.getOrDefault(k,fallback);}
    public Editor edit(){return new Editor();}
    public class Editor {
        public Editor remove(String k){values.remove(k);return this;}
        public Editor putInt(String k,int v){values.put(k,v);return this;}
        public void apply(){}
    }
}''')
            test = Path(folder) / 'LoaderTest.java'
            test.write_text('''package com.jeremykenedy.firetv.ui;
import static com.jeremykenedy.firetv.ui.LoaderOptions.*;
public class LoaderTest {
    public static void main(String[] args) {
        android.content.SharedPreferences prefs = new android.content.SharedPreferences();
        prefs.values.put("home_layout","wall");
        LoaderOptions preview = new LoaderOptions(prefs);
        preview.values[DESIGN] = CUSTOM;
        preview.values[DELAY] = 0;
        assert new LoaderOptions(prefs).design() == 0 && delay(prefs) == 500;
        preview.save(prefs);
        assert new LoaderOptions(prefs).design() == CUSTOM && delay(prefs) == 0;
        preview.values[DESIGN] = OFF;
        preview.save(prefs);
        assert new LoaderOptions(prefs).design() == OFF;
        prefs.values.put("home_loader_design", -1);
        prefs.values.put("home_loader_delay", "bad");
        prefs.values.put("home_loader_fps", 999);
        prefs.values.put("reduce_motion", true);
        LoaderOptions safe = new LoaderOptions(prefs);
        assert safe.design() == 0 && delay(prefs) == 500 && safe.rate() == 24 && safe.speed() == 0;
        preview.reset();
        preview.save(prefs);
        assert prefs.values.size() == 2 && prefs.values.get("home_layout").equals("wall");
        assert new LoaderOptions(prefs).speed() == 0;
    }
}''')
            subprocess.run(['javac', '-d', folder, prefs, test, SOURCE / 'LoaderOptions.java',
                            SOURCE / 'MenuMotionOptions.java'], check=True)
            subprocess.run(['java', '-ea', '-cp', folder, 'com.jeremykenedy.firetv.ui.LoaderTest'], check=True)
