from pathlib import Path
import os
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class HomeRecoveryChecks(unittest.TestCase):
    def test_startup_failures_recover_without_losing_personal_settings(self):
        sdk = Path(os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT')
                   or Path.home() / 'Library/Android/sdk')
        android = sdk / 'platforms/android-36/android.jar'
        if not android.is_file():
            self.skipTest('Android SDK36 is required for the recovery behavior check.')
        stubs = {
            'android/content/Context.java': '''package android.content;
public class Context { public static final int MODE_PRIVATE=0; public SharedPreferences prefs;
public SharedPreferences getSharedPreferences(String name,int mode){return prefs;}
public String getPackageName(){return "test.ui";}
public android.content.pm.PackageManager getPackageManager(){return new android.content.pm.PackageManager();}}''',
            'android/content/pm/PackageInfo.java': 'package android.content.pm; public class PackageInfo {public int versionCode=331;}',
            'android/content/pm/PackageManager.java': 'package android.content.pm; public class PackageManager {public PackageInfo getPackageInfo(String name,int flags){return new PackageInfo();}}',
            'android/content/Intent.java': '''package android.content; public class Intent {
public static final int FLAG_ACTIVITY_NEW_TASK=1,FLAG_ACTIVITY_CLEAR_TASK=2;
public Intent(){} public Intent(Context c,Class<?> cls){}
public Intent addFlags(int flags){return this;} public Intent setClassName(String pkg,String name){return this;}}''',
            'android/app/Activity.java': '''package android.app; public class Activity extends android.content.Context {
public int launches; public boolean finished; public Activity(android.content.SharedPreferences p){prefs=p;}
public boolean hasWindowFocus(){return true;} public boolean isFinishing(){return finished;}
public boolean isDestroyed(){return false;} public void recreate(){}
public void startActivity(android.content.Intent i){launches++;} public void finish(){finished=true;}}''',
            'android/os/Looper.java': '''package android.os; public class Looper {private static final Looper main=new Looper();
private final Thread thread=Thread.currentThread(); public static Looper getMainLooper(){return main;} public Thread getThread(){return thread;}}''',
            'android/os/Handler.java': '''package android.os; public class Handler {static final java.util.List<Runnable> pending=new java.util.ArrayList<>();
public Handler(Looper looper){} public boolean postDelayed(Runnable r,long ms){pending.add(r);return true;}
public void removeCallbacks(Runnable r){pending.remove(r);} public static void runAll(){for(Runnable r:new java.util.ArrayList<>(pending)){pending.remove(r);r.run();}}}''',
            'android/util/Log.java': 'package android.util; public class Log {public static int w(String tag,String text){return 0;}}',
            'com/jeremykenedy/firetv/ui/HomeRecoveryActivity.java': 'package com.jeremykenedy.firetv.ui; public class HomeRecoveryActivity {}',
        }
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            files = []
            for name, source in stubs.items():
                path = folder / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(source)
                files.append(path)
            sources = ROOT / 'app/src/com/jeremykenedy/firetv/ui'
            subprocess.run(['javac', '-cp', str(android), '-d', temp,
                            *map(str, files),
                            *map(str, (sources / name for name in ('HomeRecovery.java', 'HomeRecoveryState.java', 'HomePresentation.java', 'LayoutSave.java'))),
                            str(ROOT / 'tests/HomeRecoveryTest.java')], check=True)
            subprocess.run(['java', '-cp', os.pathsep.join((temp, str(android))),
                            'com.jeremykenedy.firetv.ui.HomeRecoveryTest'], check=True)
