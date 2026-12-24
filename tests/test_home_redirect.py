from pathlib import Path
import os
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class HomeRedirectChecks(unittest.TestCase):
    def test_home_preserves_settings_routes_and_recovers_after_launch_failures(self):
        stubs = {
            'android/accessibilityservice/AccessibilityServiceInfo.java': 'package android.accessibilityservice; public class AccessibilityServiceInfo { public static final int FLAG_RETRIEVE_INTERACTIVE_WINDOWS=64; public int flags=16; }',
            'com/jeremykenedy/firetv/ui/DeviceSettings.java': 'package com.jeremykenedy.firetv.ui; class DeviceSettings { static boolean fire=true; static boolean isFireTv(android.content.Context c){return fire;} }',
            'com/jeremykenedy/firetv/ui/HomeControl.java': 'package com.jeremykenedy.firetv.ui; class HomeControl { static boolean enabled=true; static boolean wanted(android.content.Context c){return enabled;} }',
            'android/os/SystemClock.java': 'package android.os; public class SystemClock { public static long now=1000; public static long uptimeMillis(){return now;} }',
            'android/content/Context.java': 'package android.content; public class Context { public int launches, attempts; public boolean failLaunch; public Intent lastLaunch; public android.content.pm.PackageManager getPackageManager(){return new android.content.pm.PackageManager();} public void startActivity(Intent i){attempts++;if(failLaunch)throw new IllegalStateException("synthetic private detail");launches++;lastLaunch=i;} }',
            'android/content/Intent.java': 'package android.content; public class Intent { public static final String CATEGORY_HOME="home"; public static final int FLAG_ACTIVITY_NEW_TASK=1,FLAG_ACTIVITY_RESET_TASK_IF_NEEDED=2,FLAG_ACTIVITY_NO_ANIMATION=4; public String category; public int flags; public Intent addCategory(String c){category=c;return this;} public Intent addFlags(int f){flags|=f;return this;} }',
            'android/content/pm/PackageManager.java': 'package android.content.pm; public class PackageManager { public static boolean missing,failResolution; public android.content.Intent getLaunchIntentForPackage(String p){if(failResolution)throw new IllegalStateException("synthetic resolver detail");return missing?null:new android.content.Intent();} }',
            'android/accessibilityservice/AccessibilityService.java': 'package android.accessibilityservice; public class AccessibilityService extends android.content.Context { public AccessibilityServiceInfo info=new AccessibilityServiceInfo(); public AccessibilityServiceInfo getServiceInfo(){return info;} public void setServiceInfo(AccessibilityServiceInfo i){info=i;} public static final String POWER_SERVICE="power"; public android.os.PowerManager power=new android.os.PowerManager(); public android.view.accessibility.AccessibilityNodeInfo root; public Object getSystemService(String name){return power;} public android.view.accessibility.AccessibilityNodeInfo getRootInActiveWindow(){return root;} protected void onServiceConnected(){} public void onAccessibilityEvent(android.view.accessibility.AccessibilityEvent e){} public void onInterrupt(){} public void onDestroy(){} }',
            'android/os/PowerManager.java': 'package android.os; public class PowerManager { public boolean interactive=true; public boolean isInteractive(){return interactive;} }',
            'android/view/accessibility/AccessibilityNodeInfo.java': '''package android.view.accessibility;
public class AccessibilityNodeInfo {
 private final String pkg;
 public boolean recycled, navigation, featured;
 public AccessibilityNodeInfo(String p){pkg=p;}
 public CharSequence getPackageName(){return pkg;}
 public void recycle(){recycled=true;}
 public boolean isVisibleToUser(){return true;}
 public java.util.List<AccessibilityNodeInfo> findAccessibilityNodeInfosByViewId(String id){
  boolean present = navigation && id.equals("com.amazon.tv.launcher:id/fragment_horizontal_nav")
    || featured && id.equals("com.amazon.tv.launcher:id/featured_item_rotator");
  return present ? java.util.List.of(new AccessibilityNodeInfo(pkg)) : java.util.List.of();
 }
}''',
            'android/os/Looper.java': 'package android.os; public class Looper { public static Looper getMainLooper(){return new Looper();} }',
            'android/os/Handler.java': 'package android.os; public class Handler { public static Runnable pending; public static long delay; public Handler(Looper l){} public void postDelayed(Runnable r,long ms){pending=r;delay=ms;} public void removeCallbacks(Runnable r){if(pending==r)pending=null;} }',
            'android/util/Log.java': 'package android.util; public class Log { public static final java.util.List<String> entries=new java.util.ArrayList<>(); public static void i(String tag,String message){entries.add(message);} public static void w(String tag,String message){entries.add(message);} }',
            'android/view/accessibility/AccessibilityEvent.java': 'package android.view.accessibility; public class AccessibilityEvent { public static final int TYPE_WINDOW_STATE_CHANGED=32; final String pkg,cls; public AccessibilityEvent(String p,String c){pkg=p;cls=c;} public CharSequence getPackageName(){return pkg;} public CharSequence getClassName(){return cls;} public int getEventType(){return 32;} }',
            'com/jeremykenedy/firetv/ui/EquipmentDialogRecovery.java': 'package com.jeremykenedy.firetv.ui; class EquipmentDialogRecovery { EquipmentDialogRecovery(android.content.Context c){} void check(){} void stop(){} }',
            'com/jeremykenedy/firetv/ui/FactoryHome.java': 'package com.jeremykenedy.firetv.ui; class FactoryHome { static boolean active; static boolean bypass(android.view.accessibility.AccessibilityEvent e){return active;} }',
        }
        with tempfile.TemporaryDirectory() as folder:
            files = []
            for name, content in stubs.items():
                target = Path(folder) / name
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(content)
                files.append(str(target))
            source = Path(os.environ.get('HOME_REDIRECT_SOURCE', ROOT / 'app/src/com/jeremykenedy/firetv/ui/HomeRedirectService.java'))
            subprocess.run(['javac', '-d', folder, *files, str(source),
                            str(ROOT / 'tests/HomeRedirectTest.java')], check=True)
            subprocess.run(['java', '-cp', folder,
                            'com.jeremykenedy.firetv.ui.HomeRedirectTest'], check=True)
