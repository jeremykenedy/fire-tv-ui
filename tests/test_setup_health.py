from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class SetupHealthChecks(unittest.TestCase):
    def test_configured_services_session_access_and_missing_permissions_are_independent(self):
        sources = {
            'android/content/Context.java': '''package android.content;public class Context {
 public android.app.NotificationManager notifications=new android.app.NotificationManager();
 public android.media.session.MediaSessionManager sessions=new android.media.session.MediaSessionManager();
 public final android.content.pm.PackageManager packages=new android.content.pm.PackageManager();
 public String getPackageName(){return "com.jeremykenedy.firetv.ui";}
 public Object getContentResolver(){return this;}
 public android.content.pm.PackageManager getPackageManager(){return packages;}
 public <T>T getSystemService(Class<T> kind){return kind==android.app.NotificationManager.class?kind.cast(notifications):kind.cast(sessions);}
}''',
            'android/content/ComponentName.java': '''package android.content;public class ComponentName {
 final String pkg,name;public ComponentName(String p,String n){pkg=p;name=n;}
 public ComponentName(Context c,Class<?> type){this(c.getPackageName(),type.getName());}
 public static ComponentName unflattenFromString(String raw){String[] v=raw.split("/",-1);if(v.length!=2)return null;return new ComponentName(v[0],v[1].startsWith(".")?v[0]+v[1]:v[1]);}
 public boolean equals(Object other){return other instanceof ComponentName&&pkg.equals(((ComponentName)other).pkg)&&name.equals(((ComponentName)other).name);}
}''',
            'android/content/Intent.java': '''package android.content;public class Intent {
 public static final String ACTION_MAIN="main",CATEGORY_HOME="home";public final String action;public String pkg,category;
 public Intent(String a){action=a;}public Intent addCategory(String c){category=c;return this;}public Intent setPackage(String p){pkg=p;return this;}
}''',
            'android/content/pm/PackageManager.java': '''package android.content.pm;public class PackageManager {
 public static final int MATCH_DEFAULT_ONLY=65536,MATCH_SYSTEM_ONLY=1048576;public boolean fail;public int flags;
 public ResolveInfo home,settings;
 public ResolveInfo resolveActivity(android.content.Intent i,int f){flags=f;if(fail)throw new SecurityException();return i.category==null?settings:home;}
}''',
            'android/content/pm/ResolveInfo.java': '''package android.content.pm;public class ResolveInfo {
 public ActivityInfo activityInfo=new ActivityInfo();
 public static class ActivityInfo {public String packageName;public boolean exported=true;}
}''',
            'android/provider/Settings.java': '''package android.provider;public class Settings {
 public static class Secure {public static final java.util.Map<String,String> values=new java.util.HashMap<>();public static boolean fail;
 public static String getString(Object resolver,String key){if(fail)throw new SecurityException();return values.get(key);}}
}''',
            'android/app/NotificationManager.java': '''package android.app;public class NotificationManager {
 public boolean granted;public boolean isNotificationListenerAccessGranted(android.content.ComponentName c){return granted;}
}''',
            'android/media/session/MediaController.java': 'package android.media.session;public class MediaController {}',
            'android/media/session/MediaSessionManager.java': '''package android.media.session;public class MediaSessionManager {
 public java.util.List<MediaController> active=new java.util.ArrayList<>();public boolean denied;
 public java.util.List<MediaController> getActiveSessions(android.content.ComponentName c){if(denied)throw new SecurityException();return active;}
}''',
            'android/view/InputDevice.java': '''package android.view;public class InputDevice {
 public static final java.util.Map<Integer,InputDevice> devices=new java.util.LinkedHashMap<>();public boolean fire,layout;
 public static int[] getDeviceIds(){return devices.keySet().stream().mapToInt(Integer::intValue).toArray();}
 public static InputDevice getDevice(int id){return devices.get(id);}
}''',
            'com/jeremykenedy/firetv/ui/HomeControl.java': '''package com.jeremykenedy.firetv.ui;class HomeControl {
 static boolean enabled;static boolean wanted(android.content.Context c){return enabled;}
}''',
            'com/jeremykenedy/firetv/ui/DeviceSettings.java': '''package com.jeremykenedy.firetv.ui;class DeviceSettings {
 static boolean write;static boolean canWrite(android.content.Context c){return write;}
}''',
            'com/jeremykenedy/firetv/ui/RemoteButtons.java': '''package com.jeremykenedy.firetv.ui;class RemoteButtons {
 static final java.util.List<String> buttons=new java.util.ArrayList<>();
 static java.util.List<String> saved(android.content.Context c){return buttons;}
 static boolean fireRemote(android.view.InputDevice d){return d!=null&&d.fire;}
}''',
            'com/jeremykenedy/firetv/ui/FireRemoteLayout.java': '''package com.jeremykenedy.firetv.ui;class FireRemoteLayout {
 static boolean active(android.view.InputDevice d){return d.layout;}
}''',
            'com/jeremykenedy/firetv/ui/RecommendationService.java': '''package com.jeremykenedy.firetv.ui;class RecommendationService {
 static boolean connected;static boolean isConnected(){return connected;}
}''',
            'com/jeremykenedy/firetv/ui/SetupHealthTest.java': '''package com.jeremykenedy.firetv.ui;
import android.content.*;import android.content.pm.*;import android.provider.Settings;import android.view.InputDevice;import java.util.*;
public class SetupHealthTest {
 static void check(boolean v,String m){if(!v)throw new AssertionError(m);}
 public static void main(String[] args){
 Context c=new Context();String pkg=c.getPackageName();
 check(SetupHealth.read(c,0).contains("accessibility: Unknown"),"Missing global Accessibility state must be unknown");
 Settings.Secure.values.put("accessibility_enabled","1");
 Settings.Secure.values.put("enabled_accessibility_services",pkg+"/.HomeRedirectService:"+pkg+"/.Hra");
 ResolveInfo home=new ResolveInfo();home.activityInfo.packageName="com.amazon.tv.launcher";c.packages.home=home;
 HomeControl.enabled=true;String route=SetupHealth.read(c,0);
 check(route.contains("choice: On")&&route.contains("destination: com.amazon.tv.launcher")&&route.contains("Enabled in Android"),"Configured choice must be independent from actual Home resolver");
 check(route.contains("Runtime connection: unknown"),"Enabled list was treated as connected");
 HomeControl.enabled=false;route=SetupHealth.read(c,0);
 check(route.contains("choice: Off")&&route.contains("Enabled in Android"),"Disabled Home preference hid enabled service");
 Settings.Secure.values.put("accessibility_enabled","0");
 check(SetupHealth.read(c,0).contains("Listed, but Accessibility is off"),"Global accessibility switch ignored");
 Settings.Secure.values.put("accessibility_enabled","1");Settings.Secure.values.put("enabled_accessibility_services",pkg+"/.HraExtra");
 check(SetupHealth.read(c,1).contains("Not enabled in Android"),"Service prefix accepted");
 Settings.Secure.values.put("enabled_accessibility_services",pkg+"/.Hra");
 RemoteButtons.buttons.add("mapping");InputDevice first=new InputDevice();first.fire=true;first.layout=true;
 InputDevice second=new InputDevice();second.fire=true;InputDevice.devices.put(1,first);InputDevice.devices.put(2,second);
 String buttons=SetupHealth.read(c,1);
 check(buttons.contains("mappings: 1")&&buttons.contains("1 of 2")&&buttons.contains("Enabled in Android"),"Mappings, layout and service should be reported separately");
 InputDevice.devices.clear();check(SetupHealth.read(c,1).contains("No supported Fire TV remote visible"),"Sleeping remote reported layout failure");
 c.sessions.denied=true;String media=SetupHealth.read(c,2);
 check(media.contains("Not granted")&&media.contains("denied session access"),"Denied session read reported success");
 c.notifications.granted=true;c.sessions.denied=false;
 check(SetupHealth.read(c,2).contains("Readable, 0 active sessions"),"No playback treated as setup failure");
 c.sessions.active.add(new android.media.session.MediaController());RecommendationService.connected=true;
 media=SetupHealth.read(c,2);check(media.contains("listener: Connected")&&media.contains("Readable, 1 active sessions"),"Listener and session read not checked");
 c.sessions=null;c.notifications=null;
 check(SetupHealth.read(c,2).contains("access: Unknown")&&SetupHealth.read(c,2).contains("sessions: Unavailable"),"Unavailable system service reported as missing permission");
 Settings.Secure.values.put("screensaver_enabled","1");Settings.Secure.values.put("screensaver_components","chosen/.Dream");
 String saver=SetupHealth.read(c,3);check(saver.contains("permission: Not granted")&&saver.contains("setting: On")&&saver.contains("chosen/.Dream"),"Saved screensaver hidden by missing permission");
 check(saver.contains("Currently running: unknown"),"Saved saver reported running");
 DeviceSettings.write=true;check(SetupHealth.read(c,3).contains("permission: Granted"),"Granted secure permission missing");
 Settings.Secure.values.put("screensaver_enabled","unexpected");check(SetupHealth.read(c,3).contains("setting: Unknown"),"Unknown saver value coerced to Off");
 Map<String,String> before=new HashMap<>(Settings.Secure.values);SetupHealth.read(c,3);check(before.equals(Settings.Secure.values),"Check changed secure settings");
 Settings.Secure.fail=true;check(SetupHealth.read(c,3).contains("could not complete"),"Blocked read crashed or reported false state");Settings.Secure.fail=false;
 check(SetupHealth.settings(c,"accessibility")==null,"Missing settings handler accepted");
 ResolveInfo settings=new ResolveInfo();settings.activityInfo.packageName="android.settings";settings.activityInfo.exported=false;c.packages.settings=settings;
 check(SetupHealth.settings(c,"accessibility")==null,"Private settings activity accepted");
 settings.activityInfo.exported=true;Intent destination=SetupHealth.settings(c,"accessibility");
 check(destination.pkg.equals("android.settings")&&destination.action.equals("accessibility"),"Settings target was not pinned");
 check((c.packages.flags&PackageManager.MATCH_SYSTEM_ONLY)!=0,"Third-party handler allowed for setup settings");
 System.out.println("Home configuration, unknown connections, real media reads and setup permissions passed");
 }
}''',
        }
        with tempfile.TemporaryDirectory() as temp:
            files = []
            for name, content in sources.items():
                path = Path(temp) / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(content)
                files.append(str(path))
            subprocess.run(['javac', '-d', temp, *files,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/SetupHealth.java')], check=True)
            subprocess.run(['java', '-cp', temp, 'com.jeremykenedy.firetv.ui.SetupHealthTest'], check=True)
