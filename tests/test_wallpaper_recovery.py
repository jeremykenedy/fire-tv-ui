from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class WallpaperRecoveryChecks(unittest.TestCase):
    def test_failed_video_recovers_picture_or_builtin_and_ignores_old_players(self):
        sources = {
            'android/content/SharedPreferences.java': '''package android.content;
public interface SharedPreferences {
 java.util.Map<String,?> getAll(); String getString(String key,String fallback); Editor edit();
 interface Editor { Editor putString(String key,String value); Editor putInt(String key,int value); Editor remove(String key); boolean commit(); }
}''',
            'android/content/Context.java': '''package android.content;
public class Context { public ContentResolver getContentResolver(){return new ContentResolver();} }''',
            'android/content/ContentResolver.java': '''package android.content;
public class ContentResolver {
 public java.io.InputStream openInputStream(android.net.Uri uri) throws java.io.IOException {
  if(uri.value.contains("missing"))throw new java.io.IOException();
  if(uri.value.contains("revoked"))throw new SecurityException();
  return new java.io.ByteArrayInputStream(new byte[]{1});
 }
}''',
            'android/net/Uri.java': '''package android.net; public class Uri {
 public String value; private Uri(String s){value=s;}public static Uri parse(String s){return new Uri(s);}
 public String getScheme(){return value.substring(0,value.indexOf(':'));}
}''',
            'android/app/Activity.java': '''package android.app;
public class Activity extends android.content.Context {
 public int refreshed; public boolean isFinishing(){return false;}public boolean isDestroyed(){return false;}
 public void recreate(){refreshed++;}
}''',
            'android/app/AlertDialog.java': '''package android.app; public class AlertDialog {
 public static class Builder {public Builder(Activity a){}public Builder setTitle(String s){return this;}
 public Builder setMessage(String s){return this;}public Builder setPositiveButton(String s,Object o){return this;}public void show(){}}
}''',
            'android/graphics/Bitmap.java': 'package android.graphics; public class Bitmap {public void recycle(){}}',
            'android/graphics/BitmapFactory.java': '''package android.graphics;
public class BitmapFactory {
 public static boolean valid=true,pixels=true;
 public static class Options {public boolean inJustDecodeBounds;public int outWidth,outHeight,inSampleSize;}
 public static Bitmap decodeStream(java.io.InputStream stream,Object padding,Options bounds){
  if(bounds.inJustDecodeBounds){bounds.outWidth=valid?3840:-1;bounds.outHeight=valid?2160:-1;return null;}
  if(bounds.inSampleSize!=2)throw new AssertionError("Recovery image must be sampled");
  return pixels?new Bitmap():null;
 }
}''',
            'android/widget/Toast.java': '''package android.widget; public class Toast {
 public static final int LENGTH_LONG=1;public static String message;
 public static Toast makeText(android.content.Context c,String s,int duration){message=s;return new Toast();}
 public void show(){}
}''',
            'com/jeremykenedy/firetv/ui/HomePresentation.java': '''package com.jeremykenedy.firetv.ui;
class HomePresentation {static android.app.Activity home=new android.app.Activity();static android.app.Activity current(){return home;}}''',
            'com/jeremykenedy/firetv/ui/DeviceSettings.java': '''package com.jeremykenedy.firetv.ui;
import android.content.*;import java.util.*;
class DeviceSettings {
 static final Map<String,Object> values=new HashMap<>();static boolean fail;
 static SharedPreferences prefs(Context c){return new SharedPreferences(){
 public Map<String,?> getAll(){return new HashMap<>(values);}
 public String getString(String k,String d){return (String)values.getOrDefault(k,d);}
 public Editor edit(){return new Editor(){Map<String,Object> pending=new HashMap<>();
 public Editor putString(String k,String v){pending.put(k,v);return this;}
 public Editor putInt(String k,int v){pending.put(k,v);return this;}
 public Editor remove(String k){pending.put(k,null);return this;}
 public boolean commit(){for(Map.Entry<String,Object> e:pending.entrySet()){
 if(e.getValue()==null)values.remove(e.getKey());else values.put(e.getKey(),e.getValue());}
 if(fail){fail=false;return false;}return true;}
 };}
 };}
}''',
            'com/jeremykenedy/firetv/ui/RecoveryTest.java': '''package com.jeremykenedy.firetv.ui;
import android.content.*;import java.util.*;
public class RecoveryTest {
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 static void reset(String picture){DeviceSettings.values.clear();DeviceSettings.values.put("mode","customv");
 DeviceSettings.values.put("custom_video_uri","content://videos/current");
 DeviceSettings.values.put("custom_wallpaper_uri",picture);DeviceSettings.values.put("app_order","keep");
 HomePresentation.home.refreshed=0;android.widget.Toast.message=null;android.graphics.BitmapFactory.valid=true;android.graphics.BitmapFactory.pixels=true;}
 static void failed(String uri){WallpaperRecovery.failed(HomePresentation.home,uri);}
 public static void main(String[] args){
 reset("content://pictures/old");Map<String,Object> before=new HashMap<>(DeviceSettings.values);
 failed("content://videos/previous");failed(null);
 check(before.equals(DeviceSettings.values)&&HomePresentation.home.refreshed==0,"Old video changed new wallpaper");
 failed("content://videos/current");
 check("customi".equals(DeviceSettings.values.get("mode")),"Picture was not restored");
 check("content://videos/current".equals(DeviceSettings.values.get("custom_video_uri")),"Video URI lost");
 check("keep".equals(DeviceSettings.values.get("app_order")),"App order changed");
 check(HomePresentation.home.refreshed==1,"Home must refresh once");failed("content://videos/current");
 check(HomePresentation.home.refreshed==1,"Repeated errors recreated Home");
 for(String picture:new String[]{"", "content://pictures/missing", "content://pictures/revoked", "https://example.org/image"}){
 reset(picture);failed("content://videos/current");
 check("light".equals(DeviceSettings.values.get("mode")),"Missing picture did not use built-in wallpaper");}
 reset("file:///image.jpg");android.graphics.BitmapFactory.valid=false;failed("content://videos/current");
 check("light".equals(DeviceSettings.values.get("mode")),"Corrupt image accepted");
 reset("file:///image.jpg");android.graphics.BitmapFactory.pixels=false;failed("content://videos/current");
 check("light".equals(DeviceSettings.values.get("mode")),"Image headers without decoded pixels accepted");
 reset("file:///image.jpg");DeviceSettings.values.put("mode","customi");before=new HashMap<>(DeviceSettings.values);
 failed("content://videos/current");check(before.equals(DeviceSettings.values),"Inactive video changed a photo");
 reset("content://pictures/old");before=new HashMap<>(DeviceSettings.values);DeviceSettings.fail=true;failed("content://videos/current");
 check(before.equals(DeviceSettings.values),"Failed commit must restore previous settings");
 check(HomePresentation.home.refreshed==0,"Failed recovery must not refresh Home");
 check(android.widget.Toast.message.contains("Choose another wallpaper"),"Save failure needs recovery instructions");
 System.out.println("Video failure recovery, corrupt photos, stale callbacks and failed saves passed");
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
            app = ROOT / 'app/src/com/jeremykenedy/firetv/ui'
            subprocess.run(['javac', '-d', temp, *files,
                            str(app / 'WallpaperRecovery.java'), str(app / 'LayoutSave.java')], check=True)
            subprocess.run(['java', '-cp', temp, 'com.jeremykenedy.firetv.ui.RecoveryTest'], check=True)

    def test_custom_video_player_error_listener_patch_rejects_source_drift(self):
        sys.path.insert(0, str(ROOT / 'scripts'))
        from patch_launcher import patch_video_recovery
        original = '''.method public static final e(Landroid/net/Uri;ILZ/o;LN/p;I)V
    invoke-virtual {v3}, LI1/o;->a()LI1/E;

    move-result-object v3
.end method
'''
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / 'c.smali'
            path.write_text(original)
            patch_video_recovery({'Lq0/c;': path})
            self.assertIn('WallpaperVideoListener', path.read_text())
            with self.assertRaises(ValueError):
                patch_video_recovery({'Lq0/c;': path})
