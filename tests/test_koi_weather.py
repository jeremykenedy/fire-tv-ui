from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class KoiWeatherChecks(unittest.TestCase):
    def test_only_selected_forecast_shares_with_verified_opted_in_pond(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            stubs = {
                'android/net/Uri.java': '''package android.net;
public class Uri { public static Uri parse(String value){return new Uri();} }''',
                'android/content/SharedPreferences.java': '''package android.content;
import java.util.*;
public class SharedPreferences {
 public Map<String,String> values=new HashMap<>();
 public String getString(String k,String d){return values.getOrDefault(k,d);}
 public Editor edit(){return new Editor();}
 public class Editor {
  Map<String,String> next=new HashMap<>(values);
  public Editor putString(String k,String v){next.put(k,v);return this;}
  public Editor remove(String k){next.remove(k);return this;}
  public boolean commit(){values=next;return true;}
  public void apply(){values=next;}
 }
}''',
                'android/content/ContentValues.java': '''package android.content;
public class ContentValues extends java.util.HashMap<String,Object> {
 public void put(String k,Integer v){super.put(k,v);}
 public void put(String k,Long v){super.put(k,v);}
}''',
                'android/content/Context.java': '''package android.content;
public class Context {
 public static final int MODE_PRIVATE=0;
 public SharedPreferences prefs=new SharedPreferences();
 public android.content.pm.PackageManager pm=new android.content.pm.PackageManager();
 public ContentResolver resolver=new ContentResolver();
 public SharedPreferences getSharedPreferences(String n,int m){return prefs;}
 public android.content.pm.PackageManager getPackageManager(){return pm;}
 public ContentResolver getContentResolver(){return resolver;}
}''',
                'android/content/ContentResolver.java': '''package android.content;
public class ContentResolver {
 public boolean enabled=true,missing; public int writes,deletes,queries; public ContentValues reading;
 public android.database.Cursor query(android.net.Uri u,Object p,Object s,Object a,Object o){queries++;return missing?null:new android.database.Cursor(enabled);}
 public int delete(android.net.Uri u,Object s,Object a){deletes++;reading=null;return 1;}
 public int update(android.net.Uri u,ContentValues v,Object s,Object a){writes++;reading=v;return 1;}
}''',
                'android/database/Cursor.java': '''package android.database;
public class Cursor implements AutoCloseable {
 private boolean enabled; public Cursor(boolean e){enabled=e;}
 public boolean moveToFirst(){return true;}
 public int getColumnIndex(String n){return 0;}
 public int getColumnIndexOrThrow(String n){return 0;}
 public int getInt(int i){return enabled?1:0;}
 public void close(){}
}''',
                'android/content/pm/ProviderInfo.java': '''package android.content.pm;
public class ProviderInfo {
 public String packageName="com.jeremykenedy.koipond",name="com.jeremykenedy.koipond.SettingsProvider";
 public boolean enabled=true,exported=true;
 public ProviderInfo applicationInfo=this;
}''',
                'android/content/pm/PackageInfo.java': '''package android.content.pm;
public class PackageInfo { public Signature[] signatures; }''',
                'android/content/pm/Signature.java': '''package android.content.pm;
public class Signature { private byte[] bytes; public Signature(byte[] b){bytes=b;} public byte[] toByteArray(){return bytes;} }''',
                'android/content/pm/PackageManager.java': '''package android.content.pm;
public class PackageManager {
 public static final int GET_SIGNATURES=64;
 public PackageInfo info=new PackageInfo();public ProviderInfo provider=new ProviderInfo();
 public ProviderInfo resolveContentProvider(String n,int f){return provider;}
 public PackageInfo getPackageInfo(String p,int f){return info;}
}''',
                'com/jeremykenedy/firetv/ui/HourlyForecast.java': '''package com.jeremykenedy.firetv.ui;
class HourlyForecast {
 static class City {}
 static class Current { int code=63,daylight=1;long observedAt=1234567890000L; }
}''',
                'com/jeremykenedy/firetv/ui/HourlyStore.java': '''package com.jeremykenedy.firetv.ui;
class HourlyStore {
 static final java.util.concurrent.ExecutorService WORKER=java.util.concurrent.Executors.newSingleThreadExecutor();
 boolean airQuality,stale;String widgetId; HourlyForecast.City city=new HourlyForecast.City();
 HourlyForecast.Current reading=new HourlyForecast.Current();
 HourlyStore(String id){widgetId=id;}
 HourlyForecast.City city(){return city;}
 boolean stale(){return stale;}
 HourlyForecast.Current current(){return reading;}
}''',
            }
            paths = []
            for name, contents in stubs.items():
                path = root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(contents)
                paths.append(str(path))
            subprocess.run(['javac', '-d', folder, *paths,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/KoiWeather.java'),
                            str(ROOT / 'tests/KoiWeatherTest.java')], check=True)
            subprocess.run(['java', '-cp', folder, 'com.jeremykenedy.firetv.ui.KoiWeatherTest',
                            str(ROOT / 'tests/fixtures/koi-pond-certificate.pem')], check=True, timeout=30)
