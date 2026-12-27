"""Reuse the one early Home discovery pass without retaining stale package results."""


def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one Home discovery anchor: ' + old[:100])
    return text.replace(old, new, 1)


def patch_home_discovery(class_paths):
    # Let the GPU fit native 16:9 TV banners to their tiles. Avoid expanding
    # them into larger intermediate bitmaps or suspending the decoder.
    artwork = class_paths['Landroid/support/v4/media/session/b;']
    load = ('    invoke-virtual {v0, p1}, Landroid/content/pm/PackageItemInfo;'
            '->loadBanner(Landroid/content/pm/PackageManager;)Landroid/graphics/drawable/Drawable;\n\n'
            '    move-result-object v0')
    artwork.write_text(replace_once(artwork.read_text(), load, load + """
    invoke-static {v0, p3, p4}, Lcom/jeremykenedy/firetv/ui/TileBanner;->nativeSize(Landroid/graphics/drawable/Drawable;II)Landroid/graphics/Bitmap;
    move-result-object v1
    if-eqz v1, :render_banner
    new-instance v2, Lg0/h;
    invoke-direct {v2, v1}, Lg0/h;-><init>(Landroid/graphics/Bitmap;)V
    return-object v2
    :render_banner
"""))
    apps = class_paths['LQ3/B7;']
    text = apps.read_text()
    for registers in ('v5, v4, v8', 'v5, v7, v8'):
        text = replace_once(text,
            '    invoke-virtual {' + registers + '}, Landroid/content/pm/PackageManager;'
            '->queryIntentActivities(Landroid/content/Intent;I)Ljava/util/List;',
            '    invoke-static {' + registers + '}, Lcom/jeremykenedy/firetv/ui/HomeDiscovery;'
            '->query(Landroid/content/pm/PackageManager;Landroid/content/Intent;I)Ljava/util/List;')
    text = replace_once(text,
        '    invoke-static {v1, v5}, Lcom/jeremykenedy/firetv/ui/AppLabels;'
        '->load(Landroid/content/pm/ResolveInfo;Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;',
        '    invoke-static {v1, v5}, Lcom/jeremykenedy/firetv/ui/HomeDiscovery;'
        '->label(Landroid/content/pm/ResolveInfo;Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;')
    text = replace_once(text,
        '    :cond_c\n    move/from16 v16, v2',
        '    :cond_c\n    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeDiscovery;->invalidate()V\n'
        '    move/from16 v16, v2')
    # Match saved entries in constant time, preserving discovery order for new apps.
    text = replace_once(text, '    :cond_19\n    new-instance v5, Ljava/util/ArrayList;',
        '    :cond_19\n'
        '    new-instance v12, Ljava/util/HashSet;\n'
        '    invoke-direct {v12, v15}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V\n'
        '    new-instance v5, Ljava/util/ArrayList;')
    text = replace_once(text, '    invoke-interface {v15, v11}, Ljava/util/List;->contains(Ljava/lang/Object;)Z',
                        '    invoke-virtual {v12, v11}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z')
    apps.write_text(text)
    receiver = class_paths['Lcom/overdevs/at4k/PackageChangedReceiver;']
    text = replace_once(receiver.read_text(),
        '.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V\n    .locals 2',
        '.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V\n    .locals 2\n\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeDiscovery;->invalidate()V')
    receiver.write_text(text)

    # Publish each decoded pair on the existing main dispatcher without
    # suspending the decoder. The final completion still follows these writes.
    pair = class_paths['LQ3/y7;']
    text = replace_once(pair.read_text(), '.implements Ln4/e;',
                        '.implements Ln4/e;\n.implements Ljava/lang/Runnable;')
    pair.write_text(text + """
.method public final run()V
    .locals 1
    sget-object v0, Lb4/n;->a:Lb4/n;
    invoke-virtual {p0, v0}, LQ3/y7;->k(Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method
""")
    loader = class_paths['LQ3/A7;']
    # B7 already puts saved apps first. A7 used to repartition the same
    # list with two linear searches per tile before decoding the first one.
    text = loader.read_text()
    start = text.index('    :cond_4\n    move-object/from16 v21, v0')
    end = text.index('    iget-object v3, v6, LQ3/A7;->I:Ljava/util/Map;', start)
    if text[start:end].count('Ljava/util/List;->contains(') != 2:
        raise ValueError('Unexpected artwork ordering loop')
    text = text[:start] + """
    :cond_4
    move-object/from16 v21, v0
    move-object/from16 p1, v3
    move-object/from16 v22, v4
    move-object/from16 v23, v11
    iget-object v12, v6, LQ3/A7;->G:Ljava/util/List;
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v0

""" + text[end:]
    loader.write_text(replace_once(text,
        '    invoke-static {v7, v1, v5}, Lx4/v;->w(Lf4/h;Ln4/e;Lf4/c;)Ljava/lang/Object;\n\n'
        '    move-result-object v1',
        '    invoke-virtual {v7, v7, v1}, Ly4/c;->B(Lf4/h;Ljava/lang/Runnable;)V\n'
        '    sget-object v1, Lb4/n;->a:Lb4/n;'))
