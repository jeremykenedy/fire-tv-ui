from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class FeaturedCardSizeChecks(unittest.TestCase):
    def test_sizes_default_fallback_and_atomic_save(self):
        sources = {
            'android/content/Context.java': 'package android.content; public class Context {}',
            'android/content/SharedPreferences.java': '''package android.content;
public interface SharedPreferences { java.util.Map<String,?> getAll(); Editor edit();
 interface Editor {Editor putInt(String k,int v);Editor remove(String k);boolean commit();}}
''',
            'com/jeremykenedy/firetv/ui/DeviceSettings.java': '''package com.jeremykenedy.firetv.ui;
import android.content.*; import java.util.*;
class DeviceSettings {
 static final Map<String,Object> values=new HashMap<>(); static boolean fail,dropHeight;
 static SharedPreferences prefs(Context c){return new SharedPreferences(){
 public Map<String,?> getAll(){return new HashMap<>(values);}
 public Editor edit(){return new Editor(){Map<String,Object> pending=new HashMap<>();
 public Editor putInt(String k,int v){pending.put(k,v);return this;}
 public Editor remove(String k){pending.put(k,null);return this;}
 public boolean commit(){for(Map.Entry<String,Object> e:pending.entrySet()){
  if(dropHeight && e.getKey().equals(FeaturedCardSize.HEIGHT))continue;
  if(e.getValue()==null)values.remove(e.getKey());else values.put(e.getKey(),e.getValue());
 } boolean ok=!fail;fail=false;dropHeight=false;return ok;}
 };}};}
}''',
            'com/jeremykenedy/firetv/ui/FeaturedCardSizeTest.java': '''package com.jeremykenedy.firetv.ui;
import android.content.Context; import java.util.*;
public class FeaturedCardSizeTest {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static long size(float w,float h){return ((long)Float.floatToIntBits(w)<<32)|(Float.floatToIntBits(h)&0xffffffffL);}
 public static void main(String[] args){Context c=new Context();
 long card=size(400,210);
 check(FeaturedCardSize.smartFill(size(800,450),card),"wide thumbnail fills");
 check(!FeaturedCardSize.smartFill(size(400,500),card),"portrait stays whole");
 check(!FeaturedCardSize.smartFill(size(1,1),card),"square stays whole");
 check(FeaturedCardSize.smartFill(size(90,100),size(100,100)),"ten percent crop");
 check(!FeaturedCardSize.smartFill(size(100,89),size(100,100)),"excessive horizontal crop");
 check(!FeaturedCardSize.smartFill(size(800,450),size(240,300)),"custom portrait card");
 for(float v:new float[]{0,-1,Float.NaN,Float.POSITIVE_INFINITY})
 check(!FeaturedCardSize.smartFill(size(v,1),card),"invalid dimension");
 check(!FeaturedCardSize.configure(c),"initial default unchanged");
 for(float v:new float[]{0,154,210,242,293.3333f,400,480}){
 check(Float.floatToIntBits(FeaturedCardSize.width(v))==Float.floatToIntBits(v),"default width passes through exactly");
 check(Float.floatToIntBits(FeaturedCardSize.height(v))==Float.floatToIntBits(v),"default height passes through exactly");}
 DeviceSettings.values.put("widgets_config","untouched");
 for(int i=1;i<=3;i++){FeaturedCardSize.preset(c,i);check(FeaturedCardSize.selected(c)==i,"preset saved");check(FeaturedCardSize.configure(c),"size refresh");}
 FeaturedCardSize.save(c,600,300);FeaturedCardSize.configure(c);
 check(FeaturedCardSize.width(400)==600&&FeaturedCardSize.height(210)==300,"custom reaches renderer");
 check(!FeaturedCardSize.configure(c),"unchanged resume does not invalidate");
 DeviceSettings.values.put("featured_artwork_smart",true);
 check(FeaturedCardSize.configure(c)&&!FeaturedCardSize.configure(c),"Smart fit refreshes once");
 DeviceSettings.values.put(FeaturedCardSize.CROP_LIMIT,5);
 check(FeaturedCardSize.configure(c)&&!FeaturedCardSize.configure(c),"crop limit changes refresh once");
 check(FeaturedCardSize.smartFill(size(95,100),size(100,100))&&!FeaturedCardSize.smartFill(size(94,100),size(100,100)),"five percent limit");
 DeviceSettings.values.put(FeaturedCardSize.CROP_LIMIT,20);
 check(FeaturedCardSize.configure(c)&&FeaturedCardSize.smartFill(size(100,80),size(100,100))&&!FeaturedCardSize.smartFill(size(100,79),size(100,100)),"twenty percent limit");
 DeviceSettings.values.remove(FeaturedCardSize.CROP_LIMIT);
 check(FeaturedCardSize.configure(c)&&!FeaturedCardSize.smartFill(size(89,100),size(100,100)),"restore legacy limit");
 DeviceSettings.values.remove("featured_artwork_smart");
 check(FeaturedCardSize.configure(c),"return to Fit");
 DeviceSettings.values.put("featured_artwork_fit",false);
 check(FeaturedCardSize.configure(c),"Fill must refresh existing cards without resizing");
 check(!FeaturedCardSize.configure(c),"unchanged Fill does not invalidate");
 DeviceSettings.values.put("featured_artwork_fit",true);
 check(FeaturedCardSize.configure(c),"Fit must restore the whole image on resume");
 DeviceSettings.values.remove("featured_artwork_fit");
 check(!FeaturedCardSize.configure(c),"missing choice uses Fit");
 check(FeaturedCardSize.width(400)==600&&FeaturedCardSize.height(210)==300,"artwork choice preserves size");
 Map<String,Object> before=new HashMap<>(DeviceSettings.values);
 for(boolean failure:new boolean[]{true,false}){
 DeviceSettings.fail=failure;DeviceSettings.dropHeight=!failure;
 try{FeaturedCardSize.save(c,240,135);throw new AssertionError("failed save accepted");}catch(IllegalStateException expected){}
 check(before.equals(DeviceSettings.values),"failed commit or readback restores both dimensions and other settings");}
 for(Integer[] pair:new Integer[][]{{239,135},{601,135},{240,134},{240,301},{240,null},{null,135}}){
 try{FeaturedCardSize.save(c,pair[0],pair[1]);throw new AssertionError("invalid pair accepted");}catch(IllegalArgumentException expected){}
 check(before.equals(DeviceSettings.values),"invalid pair cannot change settings");}
 FeaturedCardSize.preset(c,0);check(FeaturedCardSize.configure(c),"reset refreshes renderer");
 check(!DeviceSettings.values.containsKey(FeaturedCardSize.WIDTH)&&!DeviceSettings.values.containsKey(FeaturedCardSize.HEIGHT),"default removes both keys");
 check(FeaturedCardSize.width(480)==480&&FeaturedCardSize.height(242)==242,"reset restores original alternate geometry");
 check(DeviceSettings.values.get("widgets_config").equals("untouched"),"widget settings preserved");
 DeviceSettings.values.put(FeaturedCardSize.WIDTH,600);FeaturedCardSize.configure(c);
 check(FeaturedCardSize.width(400)==400&&FeaturedCardSize.height(210)==210,"incomplete pair falls back together");
 DeviceSettings.values.put(FeaturedCardSize.HEIGHT,"300");FeaturedCardSize.configure(c);
 check(FeaturedCardSize.width(400)==400,"wrong type fails safely");
 check(FeaturedCardSize.widgetSpacing()==16,"original spacing");
 FeaturedCardSize.saveSpacing(c,8);
 check(FeaturedCardSize.configure(c)&&FeaturedCardSize.widgetSpacing()==8,"compact spacing reaches the row");
 DeviceSettings.fail=true;
 try{FeaturedCardSize.saveSpacing(c,24);throw new AssertionError("failed spacing write accepted");}
 catch(IllegalStateException expected){}
 check(!FeaturedCardSize.configure(c)&&FeaturedCardSize.widgetSpacing()==8,"failed write preserves compact spacing");
 DeviceSettings.values.put(FeaturedCardSize.WIDGET_GAP,-3);
 check(FeaturedCardSize.configure(c)&&FeaturedCardSize.widgetSpacing()==16,"invalid spacing uses original gap");
 System.out.println("Featured card size behavior passed");
 }}'''
        }
        with tempfile.TemporaryDirectory() as temp:
            files = []
            for name, content in sources.items():
                target = Path(temp) / name
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(content)
                files.append(str(target))
            subprocess.run(['javac', '-d', temp, *files, str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/FeaturedCardSize.java')], check=True)
            subprocess.run(['java', '-cp', temp, 'com.jeremykenedy.firetv.ui.FeaturedCardSizeTest'], check=True)
