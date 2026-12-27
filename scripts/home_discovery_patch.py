"""Reuse the one early Home discovery pass without retaining stale package results."""


def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one Home discovery anchor: ' + old[:100])
    return text.replace(old, new, 1)


def patch_home_discovery(class_paths):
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
    loader.write_text(replace_once(loader.read_text(),
        '    invoke-static {v7, v1, v5}, Lx4/v;->w(Lf4/h;Ln4/e;Lf4/c;)Ljava/lang/Object;\n\n'
        '    move-result-object v1',
        '    invoke-virtual {v7, v7, v1}, Ly4/c;->B(Lf4/h;Ljava/lang/Runnable;)V\n'
        '    sget-object v1, Lb4/n;->a:Lb4/n;'))
