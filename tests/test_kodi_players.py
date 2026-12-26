from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class KodiPlayerChecks(unittest.TestCase):
    def test_independent_status_launch_actions_and_unavailable_destinations(self):
        sources = {
            'android/net/Uri.java': '''package android.net;public class Uri {
 public final String value;private Uri(String v){value=v;}public static Uri parse(String v){return new Uri(v);}
}''',
            'android/content/Intent.java': '''package android.content;public class Intent {
 public final String action;public android.net.Uri data;
 public Intent(String a){action=a;}public Intent(String a,android.net.Uri d){action=a;data=d;}
}''',
            'android/content/Context.java': '''package android.content;public class Context {
 public final android.content.pm.PackageManager packages=new android.content.pm.PackageManager();
 public final java.util.List<Intent> opened=new java.util.ArrayList<>();public boolean blocked;
 public android.content.pm.PackageManager getPackageManager(){return packages;}
 public void startActivity(Intent i){if(blocked)throw new SecurityException();opened.add(i);}
}''',
            'android/content/pm/ApplicationInfo.java': '''package android.content.pm;public class ApplicationInfo {
 public static final int FLAG_SUSPENDED=1073741824;public boolean enabled=true;public int flags;
}''',
            'android/content/pm/PackageInfo.java': '''package android.content.pm;public class PackageInfo {
 public String versionName;public int versionCode;public ApplicationInfo applicationInfo=new ApplicationInfo();
 public long getLongVersionCode(){return ((long)versionCode)+4294967296L;}
}''',
            'android/content/pm/ResolveInfo.java': 'package android.content.pm;public class ResolveInfo {}',
            'android/content/pm/PackageManager.java': '''package android.content.pm;
import android.content.Intent;import java.util.*;
public class PackageManager {
 public final Map<String,PackageInfo> apps=new HashMap<>();public final Set<String> leanback=new HashSet<>(),ordinary=new HashSet<>();
 public boolean unavailable,launchFailure,unresolved;
 public static class NameNotFoundException extends Exception {}
 public PackageInfo getPackageInfo(String p,int f)throws NameNotFoundException {
  if(unavailable)throw new SecurityException();if(!apps.containsKey(p))throw new NameNotFoundException();return apps.get(p);
 }
 public Intent getLeanbackLaunchIntentForPackage(String p){if(launchFailure)throw new SecurityException();return leanback.contains(p)?new Intent("tv:"+p):null;}
 public Intent getLaunchIntentForPackage(String p){return ordinary.contains(p)?new Intent("app:"+p):null;}
 public ResolveInfo resolveActivity(Intent i,int f){return unresolved?null:new ResolveInfo();}
}''',
            'android/os/Build.java': 'package android.os;public class Build {public static class VERSION {public static int SDK_INT=30;}}',
            'android/provider/Settings.java': 'package android.provider;public class Settings {public static final String ACTION_APPLICATION_DETAILS_SETTINGS="details";}',
            'com/jeremykenedy/firetv/ui/KodiPlayersTest.java': '''package com.jeremykenedy.firetv.ui;
import android.content.*;import android.content.pm.*;
public class KodiPlayersTest {
 static void check(boolean v,String message){if(!v)throw new AssertionError(message);}
 public static void main(String[] args){
 Context c=new Context();String kodi="org.xbmc.kodi",fel="org.xbmc.kodi.fel";
 KodiPlayers.Player missing=KodiPlayers.read(c,0);
 check(!missing.installed&&missing.summary().contains("Not installed or not visible"),"Missing Kodi status");
 check(KodiPlayers.open(c,0,true)!=null&&c.opened.isEmpty(),"Missing player opened settings");
 PackageInfo app=new PackageInfo();app.versionName="21.3";app.versionCode=123;c.packages.apps.put(kodi,app);
 PackageInfo other=new PackageInfo();other.versionName="22 FEL";other.versionCode=456;c.packages.apps.put(fel,other);
 c.packages.leanback.add(kodi);c.packages.ordinary.add(kodi);c.packages.ordinary.add(fel);
 KodiPlayers.Player standard=KodiPlayers.read(c,0),enhanced=KodiPlayers.read(c,1);
 check(standard.summary().contains("Installed 21.3 (4294967419)")&&standard.summary().contains("Enabled"),"Version or enabled state missing");
 check(enhanced.summary().contains("22 FEL")&&enhanced.summary().contains(fel),"FEL inspection reused Kodi");
 check(KodiPlayers.open(c,0,false)==null&&c.opened.get(0).action.equals("tv:"+kodi),"TV launch should take precedence");
 check(KodiPlayers.open(c,1,false)==null&&c.opened.get(1).action.equals("app:"+fel),"Regular launch fallback missing");
 check(KodiPlayers.open(c,1,true)==null&&c.opened.get(2).action.equals("details")&&c.opened.get(2).data.value.equals("package:"+fel),"Wrong player App info");
 app.applicationInfo.enabled=false;standard=KodiPlayers.read(c,0);
 check(standard.launch==null&&standard.summary().contains("Disabled"),"Disabled Kodi offered Open");
 check(KodiPlayers.open(c,0,false)!=null&&c.opened.size()==3,"Launch used stale enabled status");
 check(KodiPlayers.open(c,0,true)==null,"Disabled app's App info is needed");
 app.applicationInfo.enabled=true;app.applicationInfo.flags=ApplicationInfo.FLAG_SUSPENDED;
 check(KodiPlayers.read(c,0).launch==null&&KodiPlayers.read(c,0).summary().contains("Suspended"),"Suspended app offered Open");
 app.applicationInfo.flags=0;c.packages.leanback.clear();c.packages.ordinary.remove(kodi);
 check(KodiPlayers.read(c,0).summary().contains("No launchable activity"),"Missing activity treated as missing app");
 c.packages.ordinary.add(kodi);c.packages.unresolved=true;
 check(KodiPlayers.read(c,0).launch==null,"Unresolved launch intent offered");
 c.packages.unresolved=false;c.packages.launchFailure=true;
 check(KodiPlayers.read(c,0).summary().contains("Launch check unavailable"),"Launch query failure lost installation");
 c.packages.launchFailure=false;c.blocked=true;
 check(KodiPlayers.open(c,0,false)!=null&&KodiPlayers.open(c,1,true)!=null,"Blocked actions escaped to UI");
 c.blocked=false;c.packages.apps.remove(kodi);
 check(KodiPlayers.open(c,0,false)!=null,"Player removed since report was launched");
 c.packages.unavailable=true;
 check(KodiPlayers.read(c,1).summary().contains("could not read"),"Query failure called uninstalled");
 c.packages.unavailable=false;other.versionName=null;android.os.Build.VERSION.SDK_INT=27;
 check(KodiPlayers.read(c,1).summary().contains("version name unavailable (456)"),"Old Android version code or null version name");
 check(c.packages.apps.get(fel)==other&&other.applicationInfo.enabled,"Reading changed player data");
 System.out.println("Separate Kodi installs, versions, enabled states, fresh launches and App info passed");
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
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/KodiPlayers.java')], check=True)
            subprocess.run(['java', '-cp', temp, 'com.jeremykenedy.firetv.ui.KodiPlayersTest'], check=True)
