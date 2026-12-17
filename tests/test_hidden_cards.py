from pathlib import Path
import subprocess
import tempfile
import unittest
from java_runtime import json_runtime

ROOT = Path(__file__).resolve().parents[1]


class HiddenCardChecks(unittest.TestCase):
    def test_hide_one_preserves_next_source_and_restore_choices(self):
        sources = {
            'com/jeremykenedy/firetv/ui/RecommendationSources.java': 'package com.jeremykenedy.firetv.ui; class RecommendationSources { static boolean visible(android.content.Context c,android.database.Cursor r){return true;} }',
            'android/media/tv/TvContract.java': '''package android.media.tv; public class TvContract { public static android.net.Uri buildPreviewProgramsUriForChannel(long channel){return android.net.Uri.parse("content://android.media.tv/channel/"+channel+"/preview_program");} }''',
            'android/content/Context.java': '''package android.content; public class Context { public String getPackageName(){return "ui.test";} public final Prefs prefs=new Prefs(); public ContentResolver getContentResolver(){return new ContentResolver();} }''',
            'android/content/ComponentName.java': '''package android.content; public class ComponentName { public String getClassName(){return "ui.test.PlexItemActivity";} }''',
            'android/content/Intent.java': '''package android.content; public class Intent { public static final int URI_INTENT_SCHEME=1; private String value; public static Intent parseUri(String value,int flags){Intent i=new Intent();i.value=value;return i;} public android.net.Uri getData(){return android.net.Uri.parse(value.split("#Intent;")[0]);} public ComponentName getComponent(){return value.contains("component=ui.test/.PlexItemActivity;")?new ComponentName():null;} }''',
            'android/content/ContentResolver.java': '''package android.content; public class ContentResolver { public static final java.util.Map<String,android.database.Cursor> rows=new java.util.HashMap<>(); public android.database.Cursor query(android.net.Uri u,String[] p,String s,String[] a,String o){return rows.get(u.toString());} }''',
            'android/content/Prefs.java': '''package android.content; import java.util.*; public class Prefs { public boolean fail; private final Map<String,Set<String>> saved=new HashMap<>(); public Set<String> getStringSet(String k,Set<String> fallback){return saved.getOrDefault(k,fallback);} public Editor edit(){return new Editor();} public class Editor { Map<String,Set<String>> pending=new HashMap<>(); public Editor putStringSet(String k,Set<String> v){pending.put(k,new HashSet<>(v));return this;} public boolean commit(){if(fail)return false;saved.putAll(pending);return true;} } }''',
            'android/database/Cursor.java': '''package android.database; public class Cursor implements AutoCloseable { private String metadata; public Cursor data(String value){metadata=value;return this;} public byte[] getBlob(int n){String value=getString(n);return value==null?null:value.getBytes(java.nio.charset.StandardCharsets.UTF_8);} public void close(){} private Cursor[] rows;private int position=-1;public Cursor(Cursor... list){rows=list;values=null;} public boolean moveToNext(){return rows!=null&&++position<rows.length;} private final String[] values; public Cursor(String source,String title,String id,String intent){values=new String[]{source,title,id,"",intent,"1"};} public Cursor(String source,String title,String id,String intent,long channel){values=new String[]{source,title,id,"",intent,String.valueOf(channel)};} public Cursor(String source,String title,String id,String intent,long channel,long row){values=new String[]{source,title,id,"",intent,String.valueOf(channel),String.valueOf(row)};} public int getColumnIndex(String name){return java.util.Arrays.asList("package_name","title","internal_provider_id","content_id","intent_uri","channel_id","_id","internal_provider_data").indexOf(name);} public int getColumnIndexOrThrow(String name){int n=getColumnIndex(name);if(n<0)throw new IllegalArgumentException();return n;} public boolean isNull(int n){return getString(n)==null;} public long getLong(int n){return Long.parseLong(getString(n));} public String getString(int n){return rows==null?(n==7?metadata:n<values.length?values[n]:null):rows[position].getString(n);} }''',
            'android/net/Uri.java': '''package android.net; public class Uri { private final String value; private Uri(String v){value=v;} public static Uri parse(String v){return new Uri(v);} public String toString(){return value;} private java.net.URI uri(){return java.net.URI.create(value);} public String getScheme(){return uri().getScheme();} public String getAuthority(){return uri().getAuthority();} public String getQuery(){return uri().getRawQuery();} public String getFragment(){return uri().getRawFragment();} public String getEncodedPath(){return uri().getRawPath();} public java.util.List<String> getPathSegments(){return java.util.Arrays.asList(uri().getPath().substring(1).split("/"));} }''',
            'com/jeremykenedy/firetv/ui/DeviceSettings.java': '''package com.jeremykenedy.firetv.ui; public class DeviceSettings { public static android.content.Prefs prefs(android.content.Context c){return c.prefs;} }''',
        }
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            files = []
            for name, content in sources.items():
                target = folder / name
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(content)
                files.append(str(target))
            runtime = str(json_runtime())
            subprocess.run(['javac', '-cp', runtime, '-d', temp, *files,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/FeaturedCardRules.java'),
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/PlexValues.java'),
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/PlexLibrary.java'),
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/HiddenCards.java'),
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/ChannelCards.java'),
                            str(ROOT / 'tests/HiddenCardsTest.java')], check=True)
            subprocess.run(['java', '-cp', temp + ':' + runtime,
                            'com.jeremykenedy.firetv.ui.HiddenCardsTest'], check=True)
