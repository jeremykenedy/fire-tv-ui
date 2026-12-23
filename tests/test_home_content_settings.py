from pathlib import Path
import os
import subprocess
import tempfile
import unittest
from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]


class HomeContentSettingsChecks(unittest.TestCase):
    def test_defaults_labels_and_failed_save_rollback(self):
        sources = {
            'android/os/Looper.java': 'package android.os; public class Looper {public static Looper getMainLooper(){return null;}}',
            'android/os/Handler.java': '''package android.os; public class Handler {
 public static Runnable pending;
 public Handler(Looper l){} public void removeCallbacks(Runnable r){if(pending==r) pending=null;}
 public boolean postDelayed(Runnable r,long ms){pending=r;return true;}
}''',
            'android/app/Activity.java': 'package android.app; public class Activity extends android.content.Context {public boolean focused=true;public boolean hasWindowFocus(){return focused;}}',
            'android/content/SharedPreferences.java': '''package android.content;
import java.util.*; public interface SharedPreferences {
 int getInt(String k,int d); boolean contains(String k); boolean getBoolean(String k,boolean d); String getString(String k,String d); Set<String> getStringSet(String k,Set<String>d); Editor edit();
 interface Editor {void apply();Editor putString(String k,String v);Editor putBoolean(String k,boolean v); Editor putStringSet(String k,Set<String>v); Editor remove(String k); boolean commit();}}''',
            'android/content/Context.java': '''package android.content;
import java.util.*; public class Context {
 public static final int MODE_PRIVATE=0;
 public final Prefs dashboards=new Prefs();
 public SharedPreferences getSharedPreferences(String name,int mode){return dashboards;}
 public final Prefs prefs=new Prefs(); public Context getApplicationContext(){return this;} public android.content.res.Resources getResources(){return new android.content.res.Resources();}
 public static class Prefs implements SharedPreferences {
  public int getInt(String k,int d){return values.containsKey(k)?(Integer)values.get(k):d;}
  public final Map<String,Object> values=new LinkedHashMap<>(); public int failures;
  public boolean contains(String k){return values.containsKey(k);} public boolean getBoolean(String k,boolean d){return values.containsKey(k)?(Boolean)values.get(k):d;}
  public String getString(String k,String d){return values.containsKey(k)?(String)values.get(k):d;} public Set<String> getStringSet(String k,Set<String>d){return values.containsKey(k)?(Set<String>)values.get(k):d;}
  public Editor edit(){return new Editor(){final Map<String,Object> changes=new HashMap<>();
   public void apply(){commit();}public Editor putString(String k,String v){changes.put(k,v);return this;}
   public Editor putBoolean(String k,boolean v){changes.put(k,v);return this;} public Editor putStringSet(String k,Set<String>v){changes.put(k,new HashSet<>(v));return this;}
   public Editor remove(String k){changes.put(k,null);return this;}
   public boolean commit(){for(Map.Entry<String,Object> e:changes.entrySet()){if(e.getValue()==null)values.remove(e.getKey());else values.put(e.getKey(),e.getValue());}return failures--<=0;}};}
 }}''',
            'android/content/res/Resources.java': '''package android.content.res; public class Resources {public Configuration getConfiguration(){return new Configuration();}}''',
            'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {public int screenWidthDp=960;}''',
            'android/text/TextUtils.java': '''package android.text; public class TextUtils {public static String join(CharSequence d,Iterable<?> xs){StringBuilder s=new StringBuilder();for(Object x:xs){if(s.length()>0)s.append(d);s.append(x);}return s.toString();}}''',
            'com/jeremykenedy/firetv/ui/DeviceSettings.java': '''package com.jeremykenedy.firetv.ui; final class DeviceSettings {static android.content.SharedPreferences prefs(android.content.Context c){return c.prefs;}}''',
            'com/jeremykenedy/firetv/ui/FeaturedGroups.java': 'package com.jeremykenedy.firetv.ui; final class FeaturedGroups {static String feedKey(String s,long n){return FeaturedCardRules.key(s,false,"feed:"+n,"");}}',
            'com/jeremykenedy/firetv/ui/FeedOrder.java': '''package com.jeremykenedy.firetv.ui; final class FeedOrder {
 static String key(android.content.Context c,String s,long n){return FeaturedCardRules.key(s,false,"feed:"+n,"");}
 static final class Feed {final String key,label;final boolean available;Feed(String k,String l){this(k,l,true);} Feed(String k,String l,boolean a){key=k;label=l;available=a;}}}''',
        }
        jar = json_runtime()
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            files = []
            for name, content in sources.items():
                path = folder / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(content)
                files.append(str(path))
            files.extend(str(ROOT / ('app/src/com/jeremykenedy/firetv/ui/' + name + '.java')) for name in (
                'FeaturedCardRules', 'CardOrderRules', 'HomeContentOrderRules', 'HomeContentOrder', 'HomeContentSlot', 'DashboardRotation'))
            files.append(str(ROOT / 'tests/HomeContentSettingsTest.java'))
            subprocess.run(['javac', '-cp', str(jar), '-d', temp, *files], check=True)
            subprocess.run(['java', '-cp', temp + os.pathsep + str(jar), 'com.jeremykenedy.firetv.ui.HomeContentSettingsTest'], check=True)
