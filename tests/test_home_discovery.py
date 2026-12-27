from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class HomeDiscoveryChecks(unittest.TestCase):
    def test_prefetch_fallback_and_package_invalidation(self):
        stubs = {
            'android/app/Activity.java': '''package android.app; public class Activity {
private final android.content.pm.PackageManager pm; public Activity(android.content.pm.PackageManager value){pm=value;}
public android.content.pm.PackageManager getPackageManager(){return pm;}}''',
            'android/content/Intent.java': '''package android.content; public class Intent {
public static final String ACTION_MAIN="main",CATEGORY_LEANBACK_LAUNCHER="tv",CATEGORY_LAUNCHER="apps";
private String action; private final java.util.Set<String> categories=new java.util.HashSet<>();
public Intent(String value){action=value;} public Intent addCategory(String value){categories.add(value);return this;}
public String getAction(){return action;} public java.util.Set<String> getCategories(){return categories;}
public Object getPackage(){return null;} public Object getComponent(){return null;} public Object getData(){return null;} public Object getType(){return null;}}''',
            'android/content/pm/ResolveInfo.java': 'package android.content.pm; public class ResolveInfo {}',
            'android/content/pm/PackageManager.java': '''package android.content.pm; public class PackageManager {
public volatile String name="old"; public final java.util.concurrent.atomic.AtomicInteger queries=new java.util.concurrent.atomic.AtomicInteger(),labels=new java.util.concurrent.atomic.AtomicInteger();
public java.util.concurrent.CountDownLatch entered,blocked;
public java.util.List<ResolveInfo> queryIntentActivities(android.content.Intent i,int flags){queries.incrementAndGet();
if(Thread.currentThread().getName().equals("home-app-discovery")&&blocked!=null){entered.countDown();try{blocked.await();}catch(InterruptedException e){}}
return new java.util.ArrayList<>(java.util.Collections.singletonList(new ResolveInfo()));}}''',
            'com/jeremykenedy/firetv/ui/AppLabels.java': '''package com.jeremykenedy.firetv.ui; public class AppLabels {
public static CharSequence load(android.content.pm.ResolveInfo entry,android.content.pm.PackageManager manager){manager.labels.incrementAndGet();return manager.name;}}''',
        }
        with tempfile.TemporaryDirectory() as temp:
            files = []
            for name, source in stubs.items():
                path = Path(temp) / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(source)
                files.append(path)
            subprocess.run(['javac', '-d', temp, *map(str, files),
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/HomeDiscovery.java'),
                            str(ROOT / 'tests/HomeDiscoveryTest.java')], check=True)
            subprocess.run(['java', '-cp', temp, 'com.jeremykenedy.firetv.ui.HomeDiscoveryTest'], check=True)
