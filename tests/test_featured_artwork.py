from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class FeaturedArtworkChecks(unittest.TestCase):
    def test_hidden_artwork_fallback_uses_feed_or_installed_source_identity(self):
        sources = {
            'android/content/Context.java': 'package android.content; public class Context {}',
            'com/jeremykenedy/firetv/ui/FeedOrder.java': '''package com.jeremykenedy.firetv.ui;
class FeedOrder {static String appName(android.content.Context c,String source){
 if("com.example.movies".equals(source)) return "Movie Library";
 if("com.example.music".equals(source)) return "Music Library";
 return "Unavailable app";
}}''',
            'com/jeremykenedy/firetv/ui/FeaturedArtworkTest.java': '''package com.jeremykenedy.firetv.ui;
public class FeaturedArtworkTest {
 static final android.content.Context c=new android.content.Context();
 static void equal(String expected,String actual){if(!expected.equals(actual))throw new AssertionError(actual);}
 public static void main(String[] args){
 String source="com.example.movies";
 equal("Continue watching",FeaturedArtwork.title(c,"Private episode","Continue watching",source,true,false));
 equal("Movie Library",FeaturedArtwork.title(c,"Private episode",null,source,true,false));
 equal("Movie Library",FeaturedArtwork.title(c,"Private episode"," ",source,true,false));
 equal("Movie Library",FeaturedArtwork.title(c,"Private episode",source,source,true,false));
 equal("Music Library",FeaturedArtwork.title(c,"Private song",null,"com.example.music",true,false));
 equal("Unavailable app",FeaturedArtwork.title(c,"Private episode",null,"unknown.raw.identifier",true,false));
 for(boolean hidden:new boolean[]{false,true}){
 equal("Current title B",FeaturedArtwork.title(c,"Current title B","Feed",source,hidden,true));
 }
 equal("Current title B",FeaturedArtwork.title(c,"Current title B","Feed",source,false,false));
 equal("Current title C",FeaturedArtwork.title(c,"Current title C","Feed",source,false,false));
 equal("",FeaturedArtwork.subtitle("Feed","Feed",true,false));
 equal("Source",FeaturedArtwork.subtitle("Feed","Source",true,false));
 equal("Feed",FeaturedArtwork.subtitle("Feed","Feed",true,true));
 equal("Feed",FeaturedArtwork.subtitle("Feed","Feed",false,false));
 System.out.println("Artwork fallback keeps feed identity and current focused titles");
 }}'''
        }
        with tempfile.TemporaryDirectory() as temp:
            files = []
            for name, content in sources.items():
                path = Path(temp) / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(content)
                files.append(str(path))
            subprocess.run(['javac', '-d', temp, *files,
                            str(ROOT / 'app/src/com/jeremykenedy/firetv/ui/FeaturedArtwork.java')], check=True)
            subprocess.run(['java', '-cp', temp,
                            'com.jeremykenedy.firetv.ui.FeaturedArtworkTest'], check=True)

    def test_built_keyed_remember_preserves_compose_group_boundaries(self):
        decoded = ROOT / '.build/decoded'
        if not decoded.exists():
            self.skipTest('Build the launcher to check the native remember group.')
        sys.path.insert(0, str(ROOT / 'scripts'))
        from patch_launcher import classes
        paths = classes(decoded)
        native = paths['LA/p;'].read_text().split('.method public static d(', 1)[1].split('.end method', 1)[0]
        self.assertLess(native.index('->p(Z)V'), native.index('->V(I)V'))
        renderer = paths['La/a;'].read_text()
        group = renderer.split('    const v6, 0x56dd6152', 1)[1].split('    :cond_1e', 1)[0]
        self.assertLess(group.index('->p(Z)V'), group.index('->V(I)V'))
        self.assertLess(group.index('->f(Ljava/lang/Object;)Z'), group.index('->K()Ljava/lang/Object;'))
