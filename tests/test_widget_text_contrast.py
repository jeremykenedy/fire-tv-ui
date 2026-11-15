from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class WidgetTextContrastChecks(unittest.TestCase):
    def test_light_dark_transparent_and_custom_widget_surfaces(self):
        program = '''package com.jeremykenedy.firetv.ui;
public class WidgetContrastTest {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] args){
 check(WidgetTextContrast.color(.85f,.85f,.85f,0xffffffff,53)==0xff000000,"Light default retains dark text");
 check(WidgetTextContrast.color(.12f,.12f,.12f,0xffffffff,53)==0xff000000,"Dark wallpaper with light widget surface retains dark text");
 check(WidgetTextContrast.color(.12f,.06f,.28f,0xff000000,0)==0xffffffff,"Transparent widget over Indigo gets light text");
 check(WidgetTextContrast.color(.85f,.85f,.85f,0xff000000,100)==0xffffffff,"Opaque black widget surface gets light text");
 check(WidgetTextContrast.color(.12f,.06f,.28f,0xffffffff,100)==0xff000000,"Opaque white surface gets dark text");
 check(WidgetTextContrast.color(.1f,.1f,.1f,0x00ffffff,100)==0xff000000,"Opacity control matches native replacement of color alpha");
 check(WidgetTextContrast.color(.9f,.9f,.9f,0xff000000,-1)==0xff000000,"Invalid negative opacity safely uses wallpaper");
 System.out.println("Widget text contrast behavior passed");
 }}'''
        with tempfile.TemporaryDirectory() as folder:
            source = Path(folder) / 'WidgetContrastTest.java'
            source.write_text(program)
            subprocess.run(['javac', '-d', folder, str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/WidgetTextContrast.java'), str(source)], check=True)
            subprocess.run(['java', '-cp', folder, 'com.jeremykenedy.firetv.ui.WidgetContrastTest'], check=True)
