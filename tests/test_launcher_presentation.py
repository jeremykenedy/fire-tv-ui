from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class LauncherPresentationChecks(unittest.TestCase):
    def test_home_keeps_visible_and_returning_scenes_but_closes_focused_popup(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp)
            activity = path / 'android/app/Activity.java'
            activity.parent.mkdir(parents=True)
            activity.write_text('package android.app; public class Activity { public boolean focused=true; public int resets; public boolean hasWindowFocus(){return focused;} public void recreate(){resets++;} }')
            check = path / 'HomePresentationTest.java'
            check.write_text('''import android.app.Activity;
import com.jeremykenedy.firetv.ui.HomePresentation;
public class HomePresentationTest {
 public static void main(String[] args) {
  Activity home = new Activity();
  HomePresentation.resumed(home);
  for(int i=0;i<10;i++) HomePresentation.closeTransientWindow(home);
  if(home.resets!=0) throw new AssertionError("Repeated Home rebuilt visible launcher");
  HomePresentation.paused(home); home.focused=false;
  HomePresentation.closeTransientWindow(home);
  if(home.resets!=0) throw new AssertionError("App return rebuilt launcher");
  HomePresentation.resumed(home);
  HomePresentation.paused(home);
  HomePresentation.closeTransientWindow(home);
  if(home.resets!=1) throw new AssertionError("Focused popup no longer dismisses");
  HomePresentation.closeTransientWindow(home);
  if(home.resets!=1) throw new AssertionError("Popup reset was repeated");
  home.focused=true; HomePresentation.resumed(home);
  HomePresentation.paused(home); HomePresentation.closeTransientWindow(home);
  if(home.resets!=1) throw new AssertionError("Ordinary paused Home rebuilt launcher");
  Activity replacement=new Activity(); HomePresentation.resumed(replacement);
  HomePresentation.paused(home);
  replacement.focused=false; HomePresentation.closeTransientWindow(replacement);
  if(replacement.resets!=1) throw new AssertionError("Old activity paused new activity");
  for(int i=0;i<5;i++) HomePresentation.closeTransientWindow(replacement);
  HomePresentation.paused(replacement);
  HomePresentation.closeTransientWindow(replacement);
  if(replacement.resets!=1) throw new AssertionError("Rapid Home queued duplicate popup resets");
  Activity next=new Activity(); next.focused=false;
  HomePresentation.resumed(next); HomePresentation.closeTransientWindow(next);
  HomePresentation.paused(next); HomePresentation.closeTransientWindow(next);
  if(next.resets!=0) throw new AssertionError("Home before first focus recreated the replacement");
  HomePresentation.resumed(next);
  HomePresentation.focused(next);
  HomePresentation.paused(next); HomePresentation.closeTransientWindow(next);
  if(next.resets!=1) throw new AssertionError("Replacement lost its own popup dismissal");
 }
}''')
            subprocess.run(['javac', '-d', temp, str(activity), str(check), str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/HomePresentation.java')], check=True)
            subprocess.run(['java', '-cp', temp, 'HomePresentationTest'], check=True)

    def test_custom_column_values_and_existing_preferences(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp)
            prefs = path / 'android/content/SharedPreferences.java'
            prefs.parent.mkdir(parents=True)
            prefs.write_text('package android.content; public class SharedPreferences { public int value=5, rows, textSize, panel, panorama=5, wall=7; public boolean allApps, reduced, widgets; public boolean getBoolean(String key,boolean fallback){return key.equals("enable_widgets")?widgets:key.equals("reduce_motion")?reduced:allApps;} public String direction="vertical", style="classic", order="", legacy="", folders=""; public int getInt(String key,int fallback){return key.equals("wall_columns")?wall:key.equals("panorama_columns")?panorama:key.equals("apps_per_row")?value:key.equals("launcher_text_percent")?textSize:key.equals("color_settings_focus_argb")?panel:rows;} public String getString(String key,String fallback){return key.equals("home_layout")?style:key.equals("folders")?folders:key.equals("display_order")?order:key.equals("app_order")?legacy:direction;} }')
            activity = path / 'android/app/Activity.java'
            activity.parent.mkdir(parents=True)
            config = path / 'android/content/res/Configuration.java'
            config.parent.mkdir()
            config.write_text('package android.content.res; public class Configuration { public int screenHeightDp=540, screenWidthDp=960; }')
            activity.write_text('package android.app; public class Activity { public Activity getResources(){return this;} public android.content.res.Configuration getConfiguration(){return new android.content.res.Configuration();} public int recreates; public void recreate(){recreates++;} }')
            settings = path / 'DeviceSettings.java'
            settings.write_text('package com.jeremykenedy.firetv.ui; public class DeviceSettings { public static android.content.SharedPreferences prefs=new android.content.SharedPreferences(); public static android.content.SharedPreferences prefs(android.app.Activity activity){return prefs;} }')
            check = path / 'LauncherLayoutTest.java'
            check.write_text('''package com.jeremykenedy.firetv.ui;
import android.content.SharedPreferences;
public class LauncherLayoutTest {
 public static void main(String[] args) {
  java.util.List<String> order = java.util.Arrays.asList("app.two", "tvinput_name:HDMI 1", "app.two", "missing.app", "app.one");
  if (!LauncherLayout.uniqueOrder(order).equals(java.util.Arrays.asList("app.two", "tvinput_name:HDMI 1", "missing.app", "app.one")))
    throw new AssertionError("Repeated shortcut displaced the first occurrence or removed an unavailable tile");
  java.util.Map<String,Boolean> saved=java.util.Map.of("tvinput_name:HDMI 1",true,"app.one",true);
  java.util.Map<String,Boolean> edited=java.util.Map.of("app.one",false,"app.two",true);
  if(!LauncherLayout.updatedVisibility(saved,edited).equals(java.util.Map.of("tvinput_name:HDMI 1",true,"app.one",false,"app.two",true)))
    throw new AssertionError("App Manager lost a disconnected input or ignored a visibility change");
  java.util.List<String> mixed=java.util.List.of("app.one","folder://media","tvinput_name:HDMI 1","app.one");
  if(!LauncherLayout.removeFromFolder(mixed,"folder://media","app.one",true).equals(java.util.List.of("folder://media","app.one","tvinput_name:HDMI 1")))
    throw new AssertionError("Removed member should appear once beside the folder");
  if(!LauncherLayout.removeFromFolder(mixed,"folder://media","app.one",false).equals(java.util.List.of("app.one","tvinput_name:HDMI 1")))
    throw new AssertionError("Last member should replace the empty folder");
  for(int i=3;i<=12;i++) if(LauncherLayout.parseColumns(" "+i+" ")!=i) throw new AssertionError();
  String[] invalid={"", "0", "1", "2", "13", "-3", "2.5", "abc", "999999999999999"};
  for(String value:invalid){try{LauncherLayout.parseColumns(value);throw new AssertionError(value);}catch(IllegalArgumentException expected){}}
  SharedPreferences prefs=new SharedPreferences(); prefs.value=6;
  prefs.order="app.one,tvinput_name:HDMI 1,folder://media,app.one,missing.app";
  java.util.List<String> moved=java.util.Arrays.asList("folder://media","app.one","app.new");
  java.util.List<String> expected=java.util.Arrays.asList("folder://media","tvinput_name:HDMI 1","app.one","missing.app","app.new");
  if(!LauncherLayout.movedOrder(prefs,moved).equals(expected))throw new AssertionError("Move lost a saved position");
  prefs.legacy=prefs.order; prefs.order="";
  if(!LauncherLayout.movedOrder(prefs,moved).equals(expected))throw new AssertionError("Lost legacy order");
  if(!LauncherLayout.savedOrder(prefs).equals(prefs.legacy))throw new AssertionError("First edit ignored older layout");
  prefs.order=String.join(",",expected);
  if(!LauncherLayout.savedOrder(prefs).equals(prefs.order))throw new AssertionError("Older layout replaced latest edit");
  moved=java.util.Arrays.asList("tvinput_name:HDMI 1","app.one","folder://media","missing.app","app.new");
  if(!LauncherLayout.movedOrder(prefs,moved).equals(moved))throw new AssertionError("Returning input could not move");
  if(LauncherLayout.columns(prefs)!=6) throw new AssertionError("Existing choice changed");
  prefs.value=16;if(LauncherLayout.columns(prefs)!=16)throw new AssertionError("Legacy choice removed");
  prefs.value=0;if(LauncherLayout.columns(prefs)!=5)throw new AssertionError("Invalid grid fallback");
  for(int apps=0;apps<=300;apps++) for(int columns=3;columns<=12;columns++) for(int rows=1;rows<=6;rows++) {
    int width=LauncherLayout.horizontalColumns(apps,columns,rows);
    if(width<columns || (apps+width-1)/width>rows) throw new AssertionError("Grid exceeds row limit");
    boolean[] seen=new boolean[apps];
    for(int row=0;row<(apps+width-1)/width;row++) for(int column=0;column<width;column++) {
      int index=row*width+column;
      if(index<apps){if(seen[index])throw new AssertionError("Duplicate app");seen[index]=true;}
    }
    for(boolean reachable:seen)if(!reachable)throw new AssertionError("Hidden app");
  }
  if(LauncherLayout.horizontalColumns(11,5,2)!=6)throw new AssertionError("Incomplete last row");
  if(LauncherLayout.horizontalColumns(2,5,6)!=5)throw new AssertionError("Small list changed tile size");
  android.app.Activity home=new android.app.Activity();
  DeviceSettings.prefs=prefs; prefs.value=5;
  LauncherLayout.created(home);
  if(LauncherLayout.gridWidth(852f)!=852f)throw new AssertionError("Default width changed");
  prefs.folders="{media}"; prefs.value=3;
  float width=LauncherLayout.gridWidth(852f);
  if(LauncherLayout.folderInset()+22f<.15f*width/3 || LauncherLayout.tileGap(22f)<.15f*width/3 || width+2*LauncherLayout.folderInset()!=852f)
    throw new AssertionError("Focused folder extends past the dock or pushes the last tile out");
  prefs.folders="{}"; prefs.value=5;
  if(LauncherLayout.horizontal() || LauncherLayout.gridColumns(31,5)!=5)throw new AssertionError("Default layout changed");
  for(int i=0;i<10;i++)LauncherLayout.resumed(home);
  if(home.recreates!=0)throw new AssertionError("Ordinary Home rebuilt");
  prefs.direction="horizontal";LauncherLayout.resumed(home);
  if(home.recreates!=1 || LauncherLayout.gridColumns(31,5)!=31)throw new AssertionError("Horizontal default not applied");
  LauncherLayout.resumed(home);if(home.recreates!=1)throw new AssertionError("Repeated rebuild");
  if(LauncherLayout.gridWidth(852f)!=788f)throw new AssertionError("Focus boundary padding missing");
  if(!LauncherLayout.expandHomeApps())throw new AssertionError("Horizontal apps not expanded");
  prefs.allApps=true;if(LauncherLayout.expandHomeApps())throw new AssertionError("All apps button choice ignored");
  prefs.allApps=false;
  if(LauncherLayout.multipleHomeRows())throw new AssertionError("Single row placement changed");
  prefs.rows=2;LauncherLayout.resumed(home);
  if(!LauncherLayout.multipleHomeRows())throw new AssertionError("Multiple rows do not retain focus scrolling");
  prefs.allApps=true;if(LauncherLayout.multipleHomeRows())throw new AssertionError("All apps placement changed");prefs.allApps=false;
  if(home.recreates!=2 || LauncherLayout.gridColumns(31,5)!=16)throw new AssertionError("Row limit not applied");
  prefs.value=8;LauncherLayout.resumed(home);if(home.recreates!=2)throw new AssertionError("Column refresh changed");
  prefs.direction="vertical";LauncherLayout.resumed(home);
  if(home.recreates!=3 || prefs.rows!=2 || prefs.value!=8 || LauncherLayout.gridColumns(31,8)!=8)throw new AssertionError("Vertical restoration lost choices");
  if(LauncherLayout.multipleHomeRows())throw new AssertionError("Vertical placement changed");
  prefs.textSize=150;LauncherLayout.resumed(home);LauncherLayout.resumed(home);
  if(home.recreates!=4)throw new AssertionError("Text size should refresh Home once");
  prefs.reduced=true;
  if(LauncherLayout.settingsScale()!=1f || LauncherLayout.settingsDuration()!=0)
    throw new AssertionError("Reduced motion still animates the settings selection");
  prefs.reduced=false;
  if(LauncherLayout.settingsScale()!=1.05f || LauncherLayout.settingsDuration()!=150)
    throw new AssertionError("Settings focus animation did not resume");
  prefs.panel=AppearancePresets.HIGH_CONTRAST;LauncherLayout.resumed(home);
  if(home.recreates!=5 || LauncherLayout.settingsFocus()!=0xffffe45c || LauncherLayout.settingsBackground()!=0xff000000L || LauncherLayout.settingsLabelAlpha(.8f)!=1f)
    throw new AssertionError("High contrast missing in Settings");
  prefs.panel=0;LauncherLayout.resumed(home);
  if(home.recreates!=6 || LauncherLayout.settingsFocus()!=0xffffffff || LauncherLayout.settingsBackground()!=0xff3b3b3bL || LauncherLayout.settingsLabelAlpha(.8f)!=.8f)
    throw new AssertionError("Standard Settings colors not restored");
  prefs.panel=AppearancePresets.LAGOON;LauncherLayout.resumed(home);LauncherLayout.resumed(home);
  if(home.recreates!=7 || LauncherLayout.settingsFocus()!=0xff81edda || LauncherLayout.settingsBackground()!=0xff0b1c29L)
    throw new AssertionError("Lagoon focus and panel should refresh together once");
  prefs.panel=0x12121212;LauncherLayout.resumed(home);
  if(home.recreates!=8 || LauncherLayout.settingsFocus()!=0xffffffff || LauncherLayout.settingsBackground()!=0xff3b3b3bL)
    throw new AssertionError("Unknown panel color did not restore standard settings");
  prefs.style="dock";prefs.allApps=true;LauncherLayout.resumed(home);LauncherLayout.resumed(home);
  if(home.recreates!=9 || !LauncherLayout.expandHomeApps() || LauncherLayout.maximumRows(prefs)!=1
      || LauncherLayout.columns(prefs)!=5 || LauncherLayout.dockInset()<=0)
    throw new AssertionError("Panorama must show all apps along the bottom");
  float baseline=LauncherLayout.dockInset();
  prefs.panorama=4;
  if(LauncherLayout.columns(prefs)!=4 || LauncherLayout.dockInset()>=baseline)throw new AssertionError("Large Panorama tiles need extra space");
  prefs.panorama=8;
  if(LauncherLayout.columns(prefs)!=8 || LauncherLayout.dockInset()<=baseline)throw new AssertionError("Small Panorama tiles should leave more wallpaper visible");
  prefs.panorama=99;
  if(LauncherLayout.columns(prefs)!=5)throw new AssertionError("Invalid Panorama size");
  prefs.panorama=5;
  prefs.widgets=true;
  if(LauncherLayout.dockInset()!=0 || LauncherLayout.widgetHeight()>=270 || !LauncherLayout.horizontal() || LauncherLayout.columns(prefs)!=5)
    throw new AssertionError("The widget row and Panorama apps must share the viewport");
  prefs.widgets=false;
  if(LauncherLayout.dockInset()<=0)throw new AssertionError("Turning off widgets should reopen the wallpaper area");
  prefs.style="wall";LauncherLayout.resumed(home);
  if(home.recreates!=10 || LauncherLayout.horizontal() || LauncherLayout.columns(prefs)!=7
      || LauncherLayout.dockInset()!=0 || !LauncherLayout.homeFlag(prefs,"hide_favorites_background",false))
    throw new AssertionError("App wall should show seven columns without a tray");
  for (int count=5;count<=10;count++) {
    prefs.wall=count;
    if(LauncherLayout.columns(prefs)!=count || LauncherLayout.horizontal())throw new AssertionError("App wall lost its own column count");
  }
  prefs.wall=11;
  if(LauncherLayout.columns(prefs)!=7)throw new AssertionError("Invalid App wall size");
  prefs.style="classic";LauncherLayout.resumed(home);
  if(home.recreates!=11 || LauncherLayout.widgetHeight()!=270 || LauncherLayout.columns(prefs)!=8 || LauncherLayout.maximumRows(prefs)!=2
      || !LauncherLayout.homeFlag(prefs,"show_all_apps_button",false) || LauncherLayout.horizontal())
    throw new AssertionError("Classic must recover saved preferences");
  prefs.style="invalid";LauncherLayout.resumed(home);
  if(home.recreates!=11 || LauncherLayout.columns(prefs)!=8)throw new AssertionError("Unknown layout must use Classic");
  prefs.direction="invalid";if(LauncherLayout.horizontal(prefs))throw new AssertionError("Invalid direction enabled");
  prefs.rows=-1;if(LauncherLayout.maximumRows(prefs)!=1)throw new AssertionError("Invalid row fallback");
  prefs.rows=7;if(LauncherLayout.maximumRows(prefs)!=1)throw new AssertionError("Excess row fallback");
 }
}''')
            source = ROOT / 'app/src/com/jeremykenedy/firetv/ui'
            subprocess.run(['javac', '-d', temp, str(prefs), str(activity), str(config), str(settings), str(check),
                            str(source / 'AppearancePresets.java'), str(source / 'LauncherText.java'),
                            str(source / 'MenuMotionOptions.java'), str(source / 'LauncherLayout.java')], check=True)
            subprocess.run(['java', '-cp', temp, 'com.jeremykenedy.firetv.ui.LauncherLayoutTest'], check=True)
