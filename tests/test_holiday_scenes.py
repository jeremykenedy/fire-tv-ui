from pathlib import Path
import json
import os
import re
import subprocess
import tempfile
import unittest
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]


class HolidaySceneChecks(unittest.TestCase):
    def test_every_catalog_background_is_packaged(self):
        themes = (ROOT / 'app/src/com/jeremykenedy/firetv/ui/HolidayThemes.java').read_text()
        expected = {name + '.jpg' for name in re.findall(r'theme\("([^"]+)"', themes)}
        assets = {path.name: path.read_bytes() for path in (ROOT / 'app/holiday-scenes').glob('*.jpg')}
        self.assertEqual(set(assets), expected)
        version = json.loads((ROOT / 'build.json').read_text())['version']
        archive = ROOT / 'dist' / ('fire-tv-ui-' + version + '.apk')
        if not archive.exists():
            archive = archive.with_name('fire-tv-ui-' + version + '-unsigned.apk')
        with ZipFile(archive) as apk:
            packaged = {Path(name).name: apk.read(name) for name in apk.namelist()
                        if name.startswith('assets/holiday-scenes/') and name.endswith('.jpg')}
        self.assertEqual(packaged, assets)

    def test_cache_bounds_transparency_invalidation_and_release(self):
        # Desktop raster stand-ins exercise the same illustration commands, not Android rendering.
        sources = {
            'Color': 'public static final int TRANSPARENT=0;',
            'Shader': 'java.awt.Paint ink; public enum TileMode {CLAMP}',
            'LinearGradient': '''extends Shader {
 public LinearGradient(float x,float y,float xx,float yy,int[] colors,float[] stops,TileMode mode){
  java.awt.Color[] inks=new java.awt.Color[colors.length];for(int i=0;i<colors.length;i++)inks[i]=new java.awt.Color(colors[i],true);
  ink=new java.awt.LinearGradientPaint(x,y,xx,yy,stops,inks);
 }''',
            'RadialGradient': """extends Shader {
 public RadialGradient(float x,float y,float radius,int[] colors,float[] stops,TileMode mode){
  java.awt.Color[] inks=new java.awt.Color[colors.length];for(int i=0;i<colors.length;i++)inks[i]=new java.awt.Color(colors[i],true);
  ink=new java.awt.RadialGradientPaint(x,y,radius,new float[]{0,1},inks);
 }""",
            'Paint': '''public static final int ANTI_ALIAS_FLAG=1,DITHER_FLAG=2,FILTER_BITMAP_FLAG=4;
 public enum Style{FILL,STROKE} public enum Cap{ROUND,BUTT}
 int color=0xff000000,alpha=255; float stroke=1; Style style=Style.FILL; Cap cap=Cap.BUTT; Shader shader;
 public Paint(int flags){} public void setShader(Shader s){shader=s;} public void setColor(int v){color=v;alpha=v>>>24;}
 public void setAlpha(int v){alpha=v;} public void setStyle(Style v){style=v;} public void setStrokeWidth(float v){stroke=v;}
 public void setStrokeCap(Cap v){cap=v;}''',
            'RectF': 'float x,y,xx,yy; public void set(float a,float b,float c,float d){x=a;y=b;xx=c;yy=d;}',
            'Path': '''final java.awt.geom.Path2D.Float shape=new java.awt.geom.Path2D.Float();
 public void reset(){shape.reset();} public void moveTo(float x,float y){shape.moveTo(x,y);}
 public void lineTo(float x,float y){shape.lineTo(x,y);} public void close(){shape.closePath();}
 public void quadTo(float a,float b,float c,float d){shape.quadTo(a,b,c,d);}
 public void cubicTo(float a,float b,float c,float d,float e,float f){shape.curveTo(a,b,c,d,e,f);}''',
            'Bitmap': '''public enum Config{ARGB_8888} public final java.awt.image.BufferedImage image; public boolean recycled;
 private Bitmap(int w,int h){image=new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_ARGB);}
 public static Bitmap createBitmap(int w,int h,Config c){return new Bitmap(w,h);}
 public int getWidth(){return image.getWidth();} public int getHeight(){return image.getHeight();}
 public int getAllocationByteCount(){return getWidth()*getHeight()*4;} public void recycle(){recycled=true;}''',
            'BitmapFactory': '''public static final class Options { public int inSampleSize=1; }
 public static Bitmap decodeStream(java.io.InputStream stream,Object padding,Options options){
  try{java.awt.image.BufferedImage source=javax.imageio.ImageIO.read(stream);if(source==null)return null;
   Bitmap b=Bitmap.createBitmap(source.getWidth()/options.inSampleSize,source.getHeight()/options.inSampleSize,Bitmap.Config.ARGB_8888);
   java.awt.Graphics2D g=b.image.createGraphics();g.drawImage(source,0,0,b.getWidth(),b.getHeight(),null);g.dispose();return b;
  }catch(java.io.IOException error){return null;}
 }''',
            'Canvas': '''final java.awt.Graphics2D graphics; final java.util.Stack<java.awt.geom.AffineTransform> transforms=new java.util.Stack<>();
 public Canvas(Bitmap b){graphics=b.image.createGraphics();graphics.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);}
 public void scale(float x,float y){graphics.scale(x,y);} public void translate(float x,float y){graphics.translate(x,y);}
 public void rotate(float angle){graphics.rotate(Math.toRadians(angle));}
 public void save(){transforms.push(graphics.getTransform());} public void restore(){graphics.setTransform(transforms.pop());}
 private void shape(java.awt.Shape s,Paint p){
  graphics.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,p.alpha/255f));
  graphics.setPaint(p.shader==null?new java.awt.Color(p.color & 0xffffff):p.shader.ink);
  if(p.style==Paint.Style.STROKE){graphics.setStroke(new java.awt.BasicStroke(p.stroke,p.cap==Paint.Cap.ROUND?1:0,1));graphics.draw(s);}else graphics.fill(s);
 }
 public void drawRect(float x,float y,float xx,float yy,Paint p){shape(new java.awt.geom.Rectangle2D.Float(x,y,xx-x,yy-y),p);}
 public void drawOval(float x,float y,float xx,float yy,Paint p){shape(new java.awt.geom.Ellipse2D.Float(x,y,xx-x,yy-y),p);}
 public void drawRoundRect(float x,float y,float xx,float yy,float rx,float ry,Paint p){shape(new java.awt.geom.RoundRectangle2D.Float(x,y,xx-x,yy-y,rx*2,ry*2),p);}
 public void drawLine(float x,float y,float xx,float yy,Paint p){
  Paint.Style old=p.style;p.style=Paint.Style.STROKE;shape(new java.awt.geom.Line2D.Float(x,y,xx,yy),p);p.style=old;
 }
 public void drawPath(Path path,Paint p){shape(path.shape,p);}
 public void drawBitmap(Bitmap b,Object unused,RectF r,Paint p){
  graphics.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,p.alpha/255f));
  graphics.drawImage(b.image,(int)r.x,(int)r.y,(int)r.xx,(int)r.yy,0,0,b.getWidth(),b.getHeight(),null);
 }''',
        }
        main = '''package com.jeremykenedy.firetv.ui;
import android.graphics.*; import java.lang.reflect.*; import java.util.*; import java.io.*;
public class HolidaySceneTest {
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 static Bitmap cache(HolidayScene scene)throws Exception{Field field=HolidayScene.class.getDeclaredField("bitmap");field.setAccessible(true);return (Bitmap)field.get(scene);}
 public static void main(String[] args)throws Exception{
  HolidayScene scene=new HolidayScene(new android.content.res.AssetManager(args[0]));Set<Integer> fingerprints=new HashSet<>(), overlays=new HashSet<>();
  for(HolidayThemes.Theme theme:HolidayThemes.ALL){
   String id=theme.id;
   HolidayThemes.Theme colors=HolidayThemes.find(id);scene.prepare(id,colors,false,1920,1080,true);Bitmap b=cache(scene);
   check(b.getAllocationByteCount()<=2073600,"Cache exceeds 960x540 ARGB bound");
   int[] pixels=b.image.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());
   for(int pixel:pixels)check((pixel>>>24)==255,"Full scene must be opaque");
   check(fingerprints.add(Arrays.hashCode(pixels)),"Scenes have identical rendering");
   if(args.length>1)javax.imageio.ImageIO.write(b.image,"png",new File(args[1],id+"-host-only.png"));
   scene.prepare(id,colors,false,1920,1080,true);check(cache(scene)==b,"Unchanged frame rebuilt cache");
   scene.prepare(id,HolidayThemes.find("new_year"),false,1920,1080,false);
   check(cache(scene)==b && !b.recycled,"Visible paused transition lost or rebuilt its static scene");

   scene.prepare(id,colors,true,1920,1080,true);check(b.recycled,"Layer change did not release previous cache");
   Bitmap overlay=cache(scene);check((overlay.image.getRGB(480,200)>>>24)==0,"Overlay covered central wallpaper");
   check(overlay.image.getRGB(0,0)==0,"Overlay painted full sky");
   check(overlays.add(Arrays.hashCode(overlay.image.getRGB(0,0,960,540,null,0,960))),"Identical overlay artwork: "+id);
   if(!Arrays.asList("halloween","christmas","winter","hanukkah","diwali").contains(id)) {
    int painted=0;
    for(int y=0;y<540;y++)for(int x=0;x<960;x++) {
     if((overlay.image.getRGB(x,y)>>>24)==0)continue;
     painted++;
     check(y>=82 && y<323,"Scene decor entered status or app-tray region: "+id+" at "+x+","+y);
     check(x<210 || x>=750,"Scene decor covered central foreground: "+id);
    }
    check(painted>1000,"Recognizable scene illustration missing: "+id);
   }
   Bitmap target=Bitmap.createBitmap(960,540,Bitmap.Config.ARGB_8888);scene.draw(new Canvas(target),960,540,64);
   int maximum=0;for(int pixel:target.image.getRGB(0,0,960,540,null,0,960))maximum=Math.max(maximum,pixel>>>24);
   check(maximum>0 && maximum<=64,"Overlay opacity ignored");
   scene.prepare(id,HolidayThemes.find("new_year".equals(id)?"christmas":"new_year"),true,1920,1080,true);check(overlay.recycled,"Palette invalidation retained old cache");
   Bitmap previous=cache(scene);scene.prepare(id,colors,true,320,180,true);check(previous.recycled,"Resize retained old cache");
   check(cache(scene).getWidth()==320,"Small preview unnecessarily upscaled");
   previous=cache(scene);scene.prepare(null,null,false,1920,1080,false);check(previous.recycled && cache(scene)==null,"Off retained scene cache");
   scene.prepare(id,colors,false,1920,1080,true);previous=cache(scene);scene.release();check(previous.recycled && cache(scene)==null,"Detach retained scene cache");
   scene.prepare(id,colors,false,1920,1080,false);check(cache(scene)==null,"Paused hidden window prepared a new scene");
   scene.prepare(id,colors,false,1920,1080,true);check(cache(scene)!=null,"Resumed visible window failed to rebuild its scene");
   scene.release();

  }
  scene.release();System.out.println("Forty-one distinct scenes, thirty-six new scenes outside status/content/app tray, transparent overlays, bounded reusable cache, palette/size/Off/detach release passed (desktop raster only).");
 }
}'''
        with tempfile.TemporaryDirectory(prefix='holiday-scene-test-') as folder:
            files = []
            asset = Path(folder) / 'android/content/res/AssetManager.java'
            asset.parent.mkdir(parents=True, exist_ok=True)
            asset.write_text('package android.content.res; public class AssetManager { final String root; public AssetManager(String root){this.root=root;} public java.io.InputStream open(String path)throws java.io.IOException{return new java.io.FileInputStream(new java.io.File(root,path));} }')
            files.append(str(asset))
            for name, body in sources.items():
                base = ''
                if body.startswith('extends Shader {'):
                    base, body = ' extends Shader', body[len('extends Shader {'):]
                path = Path(folder) / 'android/graphics' / (name + '.java')
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text('package android.graphics; public class ' + name + base + ' {' + body + '\n}')
                files.append(str(path))
            path = Path(folder) / 'HolidaySceneTest.java'
            path.write_text(main)
            source = ROOT / 'app/src/com/jeremykenedy/firetv/ui'
            subprocess.run(['javac', '-d', folder, *files, str(path),
                            str(source / 'HolidayThemes.java'), str(source / 'HolidayScene.java')], check=True)
            output = os.environ.get('HOLIDAY_SCENE_OUTPUT')
            if output:
                Path(output).mkdir(parents=True, exist_ok=True)
            subprocess.run(['java', '-Djava.awt.headless=true', '-cp', folder,
                            'com.jeremykenedy.firetv.ui.HolidaySceneTest', str(ROOT / 'app'), *([output] if output else [])], check=True)
