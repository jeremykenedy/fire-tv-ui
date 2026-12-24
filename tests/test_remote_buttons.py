from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class RemoteButtonsChecks(unittest.TestCase):
    def test_received_hardware_mapping_and_narrow_restore(self):
        stubs = {
            'android/content/SharedPreferences.java': '''package android.content;
import java.util.*;
public interface SharedPreferences {
 Map<String,?> getAll();String getString(String k,String d);int getInt(String k,int d);Editor edit();
 interface Editor {Editor putString(String k,String v);Editor putInt(String k,int v);Editor putBoolean(String k,boolean v);Editor putLong(String k,long v);Editor putFloat(String k,float v);Editor putStringSet(String k,Set<String> v);Editor remove(String k);boolean commit();}
}''',
            'android/content/Intent.java': '''package android.content;
public class Intent {public static final int FLAG_ACTIVITY_NEW_TASK=1;public String app;public Intent(String app){this.app=app;}public Intent addFlags(int flags){return this;}}
''',
            'android/content/pm/PackageManager.java': '''package android.content.pm;
import android.content.Intent;import java.util.*;
public class PackageManager {public Set<String> installed=new HashSet<>();public Intent getLeanbackLaunchIntentForPackage(String p){return installed.contains(p)?new Intent(p):null;}public Intent getLaunchIntentForPackage(String p){return null;}}
''',
            'android/content/Context.java': '''package android.content;
import android.content.pm.PackageManager;import java.util.*;
public class Context {
 public static final int MODE_PRIVATE=0;public Prefs prefs=new Prefs();public PackageManager pm=new PackageManager();public List<String> launched=new ArrayList<>();
 public SharedPreferences getSharedPreferences(String n,int m){if(!n.equals("remote_buttons"))throw new AssertionError(n);return prefs;}
 public PackageManager getPackageManager(){return pm;}public void startActivity(Intent i){launched.add(i.app);}
 public static class Prefs implements SharedPreferences {
  public Map<String,Object> values=new HashMap<>();public boolean fail;
  public Map<String,?> getAll(){return new HashMap<>(values);}public String getString(String k,String d){return (String)values.getOrDefault(k,d);}public int getInt(String k,int d){return (Integer)values.getOrDefault(k,d);}
  public Editor edit(){return new Editor(){Map<String,Object> pending=new HashMap<>();
   public Editor putString(String k,String v){pending.put(k,v);return this;}public Editor putInt(String k,int v){pending.put(k,v);return this;}
   public Editor putBoolean(String k,boolean v){pending.put(k,v);return this;}public Editor putLong(String k,long v){pending.put(k,v);return this;}public Editor putFloat(String k,float v){pending.put(k,v);return this;}public Editor putStringSet(String k,Set<String> v){pending.put(k,v);return this;}public Editor remove(String k){pending.put(k,null);return this;}
   public boolean commit(){for(String k:pending.keySet()){if(pending.get(k)==null)values.remove(k);else values.put(k,pending.get(k));}return !fail;}
  };}
 }
}''',
            'android/view/InputDevice.java': '''package android.view;
public class InputDevice {public int id=9,vendor=100,product=200;public boolean virtual;public String descriptor="remote-a";public String getDescriptor(){return descriptor;}public String getName(){return "Physical remote";}public int getVendorId(){return vendor;}public int getProductId(){return product;}public boolean isVirtual(){return virtual;}}
''',
            'android/view/KeyEvent.java': '''package android.view;
public class KeyEvent {
 public static final int KEYCODE_F9=139,KEYCODE_F12=142,KEYCODE_BUTTON_3=190,KEYCODE_BUTTON_4=191,KEYCODE_VIDEO_APP_1=289,KEYCODE_FEATURED_APP_4=300,FLAG_FROM_SYSTEM=8,ACTION_DOWN=0,ACTION_UP=1;
 public int code,action,repeat,flags=8,scan;public int getScanCode(){return scan;}public long time=10;public boolean canceled;public InputDevice device;
 public KeyEvent(InputDevice d,int c,int a){device=d;code=c;action=a;}public int getKeyCode(){return code;}public int getAction(){return action;}public int getDeviceId(){return device==null?-1:device.id;}public int getFlags(){return flags;}public InputDevice getDevice(){return device;}public int getRepeatCount(){return repeat;}public long getDownTime(){return time;}public boolean isCanceled(){return canceled;}
}''',
            'android/widget/Toast.java': '''package android.widget;
public class Toast {public static final int LENGTH_LONG=1;public static Toast makeText(android.content.Context c,String s,int d){return new Toast();}public void show(){}}
''',
            'com/jeremykenedy/firetv/ui/RemoteButtonsTest.java': '''package com.jeremykenedy.firetv.ui;
import android.content.*;import android.view.*;import java.util.*;
public class RemoteButtonsTest {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static KeyEvent event(InputDevice d,int a){return new KeyEvent(d,289,a);}
 static void fails(Runnable r){try{r.run();throw new AssertionError("Expected failure");}catch(IllegalStateException expected){}}
 public static void main(String[] args){
 Context context=new Context();context.pm.installed.add("app.one");context.pm.installed.add("app.two");InputDevice a=new InputDevice();InputDevice b=new InputDevice();b.descriptor="remote-b";
 RemoteButtons dispatch=new RemoteButtons();KeyEvent down=event(a,0),up=event(a,1);
 for(int code:new int[]{3,4,19,20,21,22,23,24,25,26,79,82,84,85,164,177,219,231,288,301,308}){
  KeyEvent key=new KeyEvent(a,code,0);check(RemoteButtons.received(key)==null,"Protected key was learned: "+code);check(!dispatch.dispatch(context,key,true),"Protected key consumed: "+code);
 }
 InputDevice fire=new InputDevice();fire.vendor=0x0171;fire.product=0x0424;
 for(int i=0;i<4;i++){
  KeyEvent start=new KeyEvent(fire,139+i,0),end=new KeyEvent(fire,139+i,1);
  start.scan=end.scan=744+i;
  RemoteButtons.Button slot=RemoteButtons.slot(fire,i);
  check(slot.id.equals(RemoteButtons.received(start).id),"Manual and learned buttons differ");
  check(!dispatch.dispatch(context,start,true),"Unassigned app key swallowed");
  RemoteButtons.save(context,slot,"App "+i,i==2?"app.two":"app.one");
  check(dispatch.dispatch(context,start,true)&&dispatch.dispatch(context,end,true),"App button missed");
  start.scan=748;check(RemoteButtons.received(start)==null,"Recents intercepted");
  start.scan=744+i;start.device=a;check(RemoteButtons.received(start)==null,"Keyboard F key intercepted");
  start.device=fire;
  for(int other:new int[]{3,4,24,26,82,219,290+i,293+i,139+(i+1)%4}){
   start.code=other;check(RemoteButtons.received(start)==null,"Incorrect code accepted on Fire remote");
  }
 }
 check(context.launched.equals(Arrays.asList("app.one","app.one","app.two","app.one")),"Wrong branded app");
 RemoteButtons.restoreAll(context);context.launched.clear();
 InputDevice reference=new InputDevice();reference.vendor=0x0957;reference.product=0x0031;
 for(int code:new int[]{190,191}){
  KeyEvent start=new KeyEvent(reference,code,0),end=new KeyEvent(reference,code,1);
  RemoteButtons.Button shortcut=RemoteButtons.received(start);
  check(shortcut!=null,"Reference remote shortcut ignored: "+code);
  check(!dispatch.dispatch(context,start,true),"Unmapped shortcut swallowed");
  RemoteButtons.save(context,shortcut,"Shortcut "+code,code==190?"app.one":"app.two");
  check(dispatch.dispatch(context,start,true)&&dispatch.dispatch(context,end,true),"Mapped shortcut not handled");
  for(int[] ids:new int[][]{{100,49},{2391,200},{100,200}}){
   InputDevice pad=new InputDevice();pad.vendor=ids[0];pad.product=ids[1];
   KeyEvent key=new KeyEvent(pad,code,0);
   check(RemoteButtons.received(key)==null&&!dispatch.dispatch(context,key,true),"Controller button intercepted");
  }
 }
 check(context.launched.equals(Arrays.asList("app.one","app.two")),"Wrong shortcut targets");
 check(RemoteButtons.received(new KeyEvent(reference,192,0))==null,"Unidentified shortcut learned");
 RemoteButtons.restoreAll(context);context.launched.clear();
 check(RemoteButtons.received(event(null,0))==null,"Missing hardware accepted");
 a.virtual=true;check(RemoteButtons.received(down)==null,"Software device accepted");a.virtual=false;
 a.id=-1;check(RemoteButtons.received(down)==null,"Injected device ID accepted");a.id=9;
 down.flags=0;check(RemoteButtons.received(down)==null,"Untrusted synthetic event accepted");down.flags=8;
 a.descriptor="";check(RemoteButtons.received(down)==null,"Empty descriptor accepted");a.descriptor="remote-a";
 RemoteButtons.Button button=RemoteButtons.received(down);RemoteButtons.Button other=RemoteButtons.received(event(b,0));
 context.prefs.values.put("other_setting",true);
 context.prefs.fail=true;fails(()->RemoteButtons.save(context,button,"Netflix","app.one"));check(RemoteButtons.saved(context).isEmpty(),"Failed save remained active");context.prefs.fail=false;
 RemoteButtons.save(context,button,"Netflix","app.one");
 check(!dispatch.dispatch(context,down,false),"Settings or unfocused window consumed mapped down");
 check(dispatch.dispatch(context,down,true),"Home did not accept mapped down");
 check(!dispatch.dispatch(context,up,false),"Leaving Home consumed or launched release");
 check(!dispatch.dispatch(context,up,true),"Home return launched stale release");
 check(context.launched.isEmpty(),"Non-Home path launched mapped app");check(RemoteButtons.saved(context).get(0).descriptor.equals("remote-a"),"Descriptor lost");
 check(!dispatch.dispatch(context,event(b,0),true),"Mapping crossed remote identities");
 a.product=201;check(!dispatch.dispatch(context,down,true),"Mapping crossed products");a.product=200;
 check(!dispatch.dispatch(context,up,true),"Unpaired release launched");check(dispatch.dispatch(context,down,true),"Mapped down not consumed");
 KeyEvent repeat=event(a,0);repeat.repeat=1;check(dispatch.dispatch(context,repeat,true),"Held repeat not consumed");check(context.launched.isEmpty(),"App launched before release");
 check(!dispatch.dispatch(context,event(b,1),true),"Other remote release consumed");check(dispatch.dispatch(context,up,true),"Mapped up not consumed");check(context.launched.equals(Arrays.asList("app.one")),"Repeat launched multiple apps");check(!dispatch.dispatch(context,up,true),"Duplicate release consumed");
 dispatch.dispatch(context,down,true);dispatch.cancel();check(!dispatch.dispatch(context,up,true),"Pause cancellation left stale release");
 dispatch.dispatch(context,down,true);up.canceled=true;check(dispatch.dispatch(context,up,true),"Cancelled pair leaked");check(context.launched.size()==1,"Cancelled key launched");up.canceled=false;
 context.pm.installed.remove("app.one");check(!dispatch.dispatch(context,down,true),"Missing target blocked original key");context.pm.installed.add("app.one");
 RemoteButtons.save(context,other,"Disney+","app.two");Map<String,Object> before=new HashMap<>(context.prefs.values);
 context.prefs.fail=true;fails(()->RemoteButtons.save(context,button,"Changed","app.two"));check(context.prefs.values.equals(before),"Failed replacement changed mapping");fails(()->RemoteButtons.restore(context,button));check(context.prefs.values.equals(before),"Failed per-button restore changed mappings");fails(()->RemoteButtons.restoreAll(context));check(context.prefs.values.equals(before),"Failed restore all changed mappings");context.prefs.fail=false;
 RemoteButtons.restore(context,button);check(RemoteButtons.saved(context).size()==1&&RemoteButtons.saved(context).get(0).id.equals(other.id),"Single restore removed another remote");check(!dispatch.dispatch(context,down,true),"Factory restore still consumes original button");
 RemoteButtons.restoreAll(context);check(RemoteButtons.saved(context).isEmpty(),"Restore all left mappings");check(context.prefs.values.equals(Collections.singletonMap("other_setting",true)),"Restore changed unrelated settings");check(context.pm.installed.contains("app.one")&&context.pm.installed.contains("app.two"),"Restore changed installed apps");
 System.out.println("Hardware identity, foreground dispatch, repeats, cancellation, missing targets and rollback/reset passed");
 }
}''',
        }
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for name, source in stubs.items():
                path = root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(source)
            source = ROOT / 'app/src/com/jeremykenedy/firetv/ui/RemoteButtons.java'
            subprocess.run(['javac', '-d', str(root), str(source),
                            *map(str, root.rglob('*.java'))], check=True)
            subprocess.run(['java', '-cp', str(root), 'com.jeremykenedy.firetv.ui.RemoteButtonsTest'], check=True)

    def test_built_home_hook_preserves_existing_dispatch_and_menu_focus(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the launcher to check its actual Home/menu integration.')
        sys.path.insert(0, str(ROOT / 'scripts'))
        from patch_launcher import classes
        paths = classes(decoded)
        main = paths['Lcom/jeremykenedy/firetv/ui/MainActivity;'].read_text()
        dispatch = main.split('.method public final dispatchKeyEvent(', 1)[1].split('.end method', 1)[0]
        self.assertIn('    .locals 3', dispatch)
        hook, original = dispatch.split('    :remote_buttons_pass', 1)
        for gate in ('RemoteButtons;->eligible(Landroid/view/KeyEvent;)Z', '->hasWindowFocus()Z',
                     'T3;->M()Z', 'T3;->m0:LN/g0;', 'T3;->K0:LN/g0;'):
            self.assertIn(gate, hook)
        self.assertIn('RemoteButtons;->dispatch(Landroid/content/Context;Landroid/view/KeyEvent;Z)Z', hook)
        self.assertIn('SettingsFocusReturn;->navigation()V', original)
        self.assertIn('SettingsFocusTarget;->restore()Z', original)
        self.assertIn('invoke-super {p0, p1}, Lc/k;->dispatchKeyEvent', original)
        pause = main.split('.method public onPause()V', 1)[1].split('.end method', 1)[0]
        self.assertIn('RemoteButtons;->cancel()V', pause)
        self.assertIn('HomePresentation;->paused(Landroid/app/Activity;)V', pause)
        row = paths['Lcom/jeremykenedy/firetv/ui/RemoteButtonsRow;'].read_text()
        self.assertIn('move-object v6, p2', row)
        self.assertIn('Controls_AccessibilityBtn', row)
        self.assertIn('Controls_OverrideBack', row)
        self.assertIn('RemoteButtonsRow;->draw', paths['LQ3/M7;'].read_text())
        self.assertIn('Controls_RemoteButtons', paths['LQ3/A3;'].read_text())
        self.assertIn('Controls_RemoteButtons', paths['LQ3/E1;'].read_text())
        self.assertIn('com.jeremykenedy.firetv.ui.RemoteButtonsActivity',
                      (decoded / 'AndroidManifest.xml').read_text())


if __name__ == '__main__':
    unittest.main()
