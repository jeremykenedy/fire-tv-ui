"""Keep the original vertical renderer and add an opt-in horizontal Home grid."""

import re


def once(text, before, after):
    if text.count(before) != 1:
        raise ValueError(f'Expected one launcher grid anchor: {before[:90]}')
    return text.replace(before, after, 1)


def method(text, name):
    matches = list(re.finditer(r'^\.method[^\n]* ' + re.escape(name) + r'\(.*?^\.end method', text, re.M | re.S))
    if len(matches) != 1:
        raise ValueError(f'Expected one grid method {name}')
    return matches[0].group(0)


def patch_folder_tile(text):
    start = '    move-object/from16 v3, v18\n\n    const/16 v5, 0x9'
    end = '    :goto_e\n    new-instance v1, LQ3/q;'
    if text.count(start) != 1 or text.count(end) != 1:
        raise ValueError('Expected one folder preview renderer')
    before, section = text.split(start)
    renderer, after = section.split(end)
    if '"FolderBitmap"' not in renderer:
        raise ValueError('Missing folder artwork loop')
    return before + '''    move-object/from16 v30, v2
    move-object/from16 v21, v10
    const/16 v5, 0x9
    invoke-interface {v0}, Ljava/util/List;->size()I
    move-result v6
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I
    move-result v5
    new-array v6, v5, [Landroid/graphics/Bitmap;
    const/4 v7, 0x0

    :folder_next
    if-ge v7, v5, :folder_draw
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v8
    check-cast v8, LQ3/q;
    iget-object v8, v8, LQ3/q;->c:LN/g0;
    invoke-virtual {v8}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v8
    check-cast v8, Lg0/h;
    if-eqz v8, :folder_skip
    invoke-static {v8}, Lg0/M;->l(Lg0/h;)Landroid/graphics/Bitmap;
    move-result-object v8
    aput-object v8, v6, v7

    :folder_skip
    add-int/lit8 v7, v7, 0x1
    goto :folder_next

    :folder_draw
    iget-object v5, v11, LQ3/p;->b:Ljava/lang/String;
    invoke-static {v15, v5, v6}, Lcom/jeremykenedy/firetv/ui/FolderTile;->draw(Landroid/graphics/Canvas;Ljava/lang/String;[Landroid/graphics/Bitmap;)V
    new-instance v0, Lg0/h;
    invoke-direct {v0, v9}, Lg0/h;-><init>(Landroid/graphics/Bitmap;)V

''' + end + after


def patch_folder_focus(paths):
    # The folder recreates its focus requesters when the visible member count changes.
    dialog = paths['LA3/a;']
    text = once(dialog.read_text(),
                '    invoke-static {v9, v12, v5}, LN/d;->e(LN/p;Ljava/lang/Object;Ln4/e;)V',
                '    invoke-static {v9, v6, v5}, LN/d;->e(LN/p;Ljava/lang/Object;Ln4/e;)V')
    create = '    invoke-direct {v5, v6, v13}, LQ3/D1;-><init>(Ljava/util/List;Lf4/c;)V'
    dialog.write_text(once(text, create, create + """
    invoke-interface {v14}, Ljava/util/List;->isEmpty()Z
    move-result v13
    if-eqz v13, :folder_has_members
    iput-object v15, v5, LQ3/D1;->dismiss:Ln4/a;
    :folder_has_members"""))

    # Run the normal dismiss callback after composition if the final tile disappeared.
    effect = paths['LQ3/D1;']
    text = once(effect.read_text(), '.field public k:I', '.field public k:I\n.field public dismiss:Ln4/a;')
    text = once(text, '    return-object p2', """    iget-object v0, p0, LQ3/D1;->dismiss:Ln4/a;
    iput-object v0, p2, LQ3/D1;->dismiss:Ln4/a;
    return-object p2""")
    resume = '    iget-object p1, p0, LQ3/D1;->l:Ljava/util/List;'
    effect.write_text(once(text, resume, """    iget-object v0, p0, LQ3/D1;->dismiss:Ln4/a;
    if-eqz v0, :focus_member
    invoke-interface {v0}, Ln4/a;->a()Ljava/lang/Object;
    goto :cond_3

    :focus_member
""" + resume))


def patch_folder_removal(text):
    action = method(text, 'J')
    # The original handler already checks whether the open folder still has members.
    changed = once(action, '    :cond_38\n    const/4 v14, 0x0',
                   '    :cond_38\n    const/4 v11, 0x0\n    const/4 v14, 0x0')
    changed = once(changed, '    if-eqz v0, :cond_3a\n\n    goto :goto_1c',
                   '    if-eqz v0, :cond_3a\n    const/4 v11, 0x1\n    goto :goto_1c')
    start = changed.index('    invoke-interface {v5, v0}, Ljava/util/List;->indexOf', changed.index('    :goto_1c'))
    end = changed.index('    invoke-virtual {v9, v14}, LQ3/X3;->b', start)
    changed = changed[:start] + (
        '    invoke-static {v5, v0, v1, v11}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;'
        '->removeFromFolder(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;Z)Ljava/util/List;\n'
        '    move-result-object v14\n\n') + changed[end:]
    return once(text, action, changed)


def patch_manager_save(paths):
    # Reuse the original visibility serializer for both explicit and automatic saves.
    serializer = paths['LA3/a;']
    text = serializer.read_text()
    original = method(text, 'e0')
    start = original.index('    const-string v0, "appVisibilityMap"')
    end = original.index('    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()', start)
    write = original.index('    invoke-interface {p0, p1, v0}', end)
    encode = '    invoke-virtual {v0}, Lorg/json/JSONObject;->toString()Ljava/lang/String;'
    helper = ('.method public static visibilityJson(Ljava/util/Map;)Ljava/lang/String;\n'
              '    .locals 7\n' + original[start:end].replace('p1', 'p0') + encode +
              '\n    move-result-object v0\n    return-object v0\n.end method\n\n')
    delegate = ('    invoke-static {p1}, LA3/a;->visibilityJson(Ljava/util/Map;)Ljava/lang/String;\n'
                '    move-result-object v0\n')
    changed = original[:start] + delegate + original[end:original.index(encode)] + original[write:]
    serializer.write_text(once(text, original, helper + changed))

    # App Manager only returns rows it could discover. Keep preferences for absent tiles.
    manager = paths['LQ3/X3;']
    save = '    invoke-virtual {v0, p1}, LQ3/T3;->O(Ljava/util/Map;)V'
    manager.write_text(once(manager.read_text(), save,
                            '    invoke-virtual {v0}, LQ3/T3;->e()Ljava/util/Map;\n'
                            '    move-result-object v1\n'
                            '    invoke-static {v1, p1}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;'
                            '->updatedVisibility(Ljava/util/Map;Ljava/util/Map;)Ljava/util/Map;\n'
                            '    move-result-object p1\n'
                            '    iget-object v1, v0, LQ3/T3;->a:Landroid/content/SharedPreferences;\n'
                            '    invoke-static {p1}, LA3/a;->visibilityJson(Ljava/util/Map;)Ljava/lang/String;\n'
                            '    move-result-object v2\n'
                            '    invoke-static {v1, v2}, Lcom/jeremykenedy/firetv/ui/LayoutSave;'
                            '->visibility(Landroid/content/SharedPreferences;Ljava/lang/String;)Z\n'
                            '    move-result v1\n'
                            '    if-nez v1, :visibility_saved\n'
                            '    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n'
                            '    return-object v1\n'
                            '    :visibility_saved\n' + save))

    # Leave the draft open and skip refresh/dismiss callbacks on failure.
    callback = paths['LQ3/R1;']
    call = ('    iget-object v0, p0, LQ3/R1;->k:Ljava/lang/Object;\n\n'
            '    check-cast v0, Ln4/c;\n\n'
            '    invoke-interface {v0, p1}, Ln4/c;->b(Ljava/lang/Object;)Ljava/lang/Object;')
    callback.write_text(once(callback.read_text(), call, call +
                             '\n    move-result-object v2\n'
                             '    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n'
                             '    if-ne v2, v3, :app_settings_ready\n'
                             '    sget-object p1, Lb4/n;->a:Lb4/n;\n'
                             '    return-object p1\n'
                             '    :app_settings_ready'))


def patch_launcher_grid(paths):
    patch_folder_focus(paths)
    folders = paths['LQ3/A2;']
    folders.write_text(patch_folder_tile(folders.read_text()))

    # App loading and the Home grid read the saved order independently.
    for name, register, anchor in (
            ('B7', 'v15', '    new-instance v10, Ljava/util/ArrayList;'),
            ('G6', 'p1', '    invoke-virtual {v0, p1}, LQ3/T3;->P(Ljava/util/List;)V')):
        path = paths['LQ3/' + name + ';']
        call = ('    invoke-static {' + register + '}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->uniqueOrder(Ljava/util/List;)Ljava/util/List;\n'
                '    move-result-object ' + register + '\n\n')
        path.write_text(once(path.read_text(), anchor, call + anchor))

    patch_manager_save(paths)

    # The first folder edit can run before the app loader migrates an older order.
    folders = paths['LQ3/G6;']
    folders.write_text(once(folders.read_text(),
                            '    invoke-interface {p1, v1, v2}, Landroid/content/SharedPreferences;'
                            '->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;',
                            '    invoke-static {p1}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;'
                            '->savedOrder(Landroid/content/SharedPreferences;)Ljava/lang/String;'))

    grid = paths['LQ3/M7;']
    move = '    invoke-virtual {p0, v4}, LQ3/T3;->P(Ljava/util/List;)V'
    grid.write_text(once(patch_folder_removal(grid.read_text()), move,
                         '    invoke-static {p1, v4}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;'
                         '->movedOrder(Landroid/content/SharedPreferences;Ljava/util/List;)Ljava/util/ArrayList;\n'
                         '    move-result-object v4\n\n' + move))

    destination = paths['LQ3/Z4;'].parent.parent / 'com/jeremykenedy/firetv/ui'
    destination.mkdir(parents=True, exist_ok=True)

    # Separate copies leave the existing vertical scroll nodes and folder grids intact.
    clones = {
        'Landroidx/compose/foundation/f;': 'Lcom/jeremykenedy/firetv/ui/HorizontalAppScroll;',
        'Landroidx/compose/foundation/ScrollSemanticsElement;': 'Lcom/jeremykenedy/firetv/ui/HorizontalAppSemantics;',
        'Landroidx/compose/foundation/ScrollingLayoutElement;': 'Lcom/jeremykenedy/firetv/ui/HorizontalAppLayout;',
    }
    for original, replacement in clones.items():
        text = paths[original].read_text()
        for before, after in clones.items():
            text = text.replace(before, after)
        if original.endswith('/f;'):
            text = once(text, 'sget-object v2, Lu/V;->g:Lu/V;', 'sget-object v2, Lu/V;->h:Lu/V;')
        else:
            node = 'Ls/A0;' if 'Semantics' in original else 'Ls/E0;'
            text = once(text, 'const/4 v1, 0x1\n\n    iput-boolean v1, v0, ' + node + '->u:Z',
                        'const/4 v1, 0x0\n\n    iput-boolean v1, v0, ' + node + '->u:Z')
            text = once(text, 'const/4 v0, 0x1\n\n    iput-boolean v0, p1, ' + node + '->u:Z',
                        'const/4 v0, 0x0\n\n    iput-boolean v0, p1, ' + node + '->u:Z')
            text = text.replace('isVertical=true', 'isVertical=false')
        (destination / (replacement.split('/')[-1][:-1] + '.smali')).write_text(text)

    bridge = '''.class public final Lcom/jeremykenedy/firetv/ui/LauncherGridScroll;
.super Ljava/lang/Object;

.method public static modifier(LZ/o;LN/p;FFI)LZ/o;
    .locals 6
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->horizontal()Z
    move-result v0
    if-nez v0, :horizontal
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->folderInset()F
    move-result v0
    const/4 v1, 0x0
    cmpg-float v2, v0, v1
    if-lez v2, :no_folder_padding
    const/high16 v1, 0x3f000000
    mul-float/2addr v1, v0
    invoke-static {p0, v0, v1}, Landroidx/compose/foundation/layout/a;->j(LZ/o;FF)LZ/o;
    move-result-object p0
    :no_folder_padding
    return-object p0
    :horizontal
    const v0, 0x41e7263
    invoke-virtual {p1, v0}, LN/p;->V(I)V
    invoke-virtual {p1}, LN/p;->K()Ljava/lang/Object;
    move-result-object v0
    sget-object v1, LN/l;->a:LN/T;
    if-ne v0, v1, :remembered
    new-instance v0, Ls/D0;
    const/4 v1, 0x0
    invoke-direct {v0, v1}, Ls/D0;-><init>(I)V
    invoke-virtual {p1, v0}, LN/p;->f0(Ljava/lang/Object;)V
    :remembered
    check-cast v0, Ls/D0;
    const/4 v1, 0x0
    invoke-virtual {p1, v1}, LN/p;->p(Z)V
    new-instance v1, Lcom/jeremykenedy/firetv/ui/HorizontalAppScroll;
    invoke-direct {v1, v0}, Lcom/jeremykenedy/firetv/ui/HorizontalAppScroll;-><init>(Ls/D0;)V
    invoke-static {p0, v1}, LZ/a;->a(LZ/o;Ln4/f;)LZ/o;
    move-result-object v0
    int-to-float v1, p4
    add-float v2, p2, p3
    mul-float/2addr v1, v2
    sub-float/2addr v1, p3
    const/high16 v2, 0x42800000    # 64dp for focused artwork at both ends
    add-float/2addr v1, v2
    invoke-static {v0, v1}, Landroidx/compose/foundation/layout/d;->n(LZ/o;F)LZ/o;
    move-result-object v0
    const/high16 v1, 0x42000000    # 32dp at each scroll boundary
    const/4 v2, 0x0
    invoke-static {v0, v1, v2}, Landroidx/compose/foundation/layout/a;->j(LZ/o;FF)LZ/o;
    move-result-object v0
    return-object v0
.end method
'''
    (destination / 'LauncherGridScroll.smali').write_text(bridge)

    grid = paths['LQ3/Z4;'].read_text().replace('LQ3/Z4;', 'Lcom/jeremykenedy/firetv/ui/LauncherAppGrid;')
    grid = once(grid, '    :cond_9\n    add-int/lit8 v15, v13, -0x1',
                '    :cond_9\n'
                '    invoke-static {v8}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->tileGap(F)F\n'
                '    move-result v8\n'
                '    invoke-static {v4}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->gridWidth(F)F\n'
                '    move-result v4\n'
                '    add-int/lit8 v15, v13, -0x1')
    grid = once(grid, '    :goto_9\n    invoke-interface {v14}, Ljava/util/List;->size()I',
                '    :goto_9\n'
                '    invoke-interface {v14}, Ljava/util/List;->size()I\n'
                '    move-result v4\n'
                '    invoke-static {v4, v13}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->gridColumns(II)I\n'
                '    move-result v13\n'
                '    invoke-interface {v14}, Ljava/util/List;->size()I')
    # Low scratch registers are restored before the original Column setup resumes.
    grid = once(grid, '    :goto_a\n    iget-boolean v1, v0, Lcom/jeremykenedy/firetv/ui/LauncherAppGrid;->g:Z',
                '    :goto_a\n'
                '    move/from16 v16, v2\n'
                '    move/from16 v17, v4\n'
                '    move-object/from16 v18, v9\n'
                '    move-object/from16 v19, v6\n'
                '    move-object/from16 v20, v5\n'
                '    move/from16 v21, v31\n'
                '    move/from16 v22, v8\n'
                '    move/from16 v23, v13\n'
                '    invoke-static/range {v19 .. v23}, Lcom/jeremykenedy/firetv/ui/LauncherGridScroll;->modifier(LZ/o;LN/p;FFI)LZ/o;\n'
                '    move-result-object v6\n'
                '    move/from16 v2, v16\n'
                '    move/from16 v4, v17\n'
                '    move-object/from16 v9, v18\n'
                '    iget-boolean v1, v0, Lcom/jeremykenedy/firetv/ui/LauncherAppGrid;->g:Z')
    (destination / 'LauncherAppGrid.smali').write_text(grid)

    menu = paths['LQ3/M7;'].read_text()
    # Resolve presentation flags at the pinned launcher's preference read, before composition.
    for key, register, fallback in (
            ('apps_per_row', 'v2', 'v4'), ('hide_watch_next', 'v8', 'v6'),
            ('keep_dock_bottom', 'v11', 'v6'), ('show_all_apps_button', 'v15', 'v6'),
            ('minimal_status_bar', 'v5', 'v6'), ('hide_favorites_background', 'v3', 'v6'),
            ('blur_favorites_background', 'v0', 'v6')):
        columns = key == 'apps_per_row'
        prefix = f'    const-string {register}, "{key}"\n\n'
        if columns:
            prefix += '    const/4 v4, 0x5\n\n'
        args = '{v1, ' + register + ', ' + fallback + '}, '
        result = 'I)I' if columns else 'Z)Z'
        read = 'getInt' if columns else 'getBoolean'
        override = 'homeColumns' if columns else 'homeFlag'
        menu = once(menu, prefix + '    invoke-interface ' + args + 'Landroid/content/SharedPreferences;->'
                    + read + '(Ljava/lang/String;' + result,
                    prefix + '    invoke-static ' + args + 'Lcom/jeremykenedy/firetv/ui/LauncherLayout;->'
                    + override + '(Landroid/content/SharedPreferences;Ljava/lang/String;' + result)
    renderer = method(menu, 'd').replace(' final d(', ' final appGrid(')
    renderer = renderer.replace('LQ3/Z4;', 'Lcom/jeremykenedy/firetv/ui/LauncherAppGrid;')
    renderer = renderer.replace('LQ3/k4;', 'Lcom/jeremykenedy/firetv/ui/LauncherAppGridRecompose;')
    paths['LQ3/M7;'].write_text(menu + '\n' + renderer + '\n')
    callback = paths['LQ3/k4;'].read_text().replace('LQ3/k4;', 'Lcom/jeremykenedy/firetv/ui/LauncherAppGridRecompose;')
    callback = callback.replace('LQ3/M7;->d(', 'LQ3/M7;->appGrid(')
    (destination / 'LauncherAppGridRecompose.smali').write_text(callback)

    # The legacy favorites focus callback always scrolls the whole page to the
    # top. Expanded rows must let the existing parent scroll reveal focus.
    focus = paths['LQ3/F5;'].read_text()
    focus = once(focus, '    new-instance v0, LQ3/I5;',
                 '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->multipleHomeRows()Z\n'
                 '    move-result v0\n'
                 '    if-eqz v0, :legacy_favorites_scroll\n'
                 '    sget-object v0, Lb4/n;->a:Lb4/n;\n'
                 '    return-object v0\n'
                 '    :legacy_favorites_scroll\n'
                 '    new-instance v0, LQ3/I5;')
    paths['LQ3/F5;'].write_text(focus)
    home = paths['La/a;'].read_text()
    first = method(home, 'a')
    padding = ('    invoke-static {v4, v3, v6, v3, v6}, Landroidx/compose/foundation/layout/a;->l(LZ/o;FFFF)LZ/o;\n\n'
               '    move-result-object v4')
    first = once(first, padding,
                 '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->dockInset()F\n'
                 '    move-result v5\n' + padding.replace('v4, v3, v6,', 'v4, v3, v5,') +
                 '\n    const/4 v5, 0x0')
    first = once(first,
                 '    invoke-static/range {p0 .. p1}, Lc4/r;->O0(Ljava/lang/Iterable;I)Ljava/util/List;\n\n    move-result-object v4',
                 '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->expandHomeApps()Z\n'
                 '    move-result v4\n'
                 '    if-eqz v4, :vertical_first_apps\n'
                 '    move-object/from16 v4, p0\n'
                 '    goto :first_apps_ready\n'
                 '    :vertical_first_apps\n'
                 '    invoke-static/range {p0 .. p1}, Lc4/r;->O0(Ljava/lang/Iterable;I)Ljava/util/List;\n'
                 '    move-result-object v4\n'
                 '    :first_apps_ready')
    first = first.replace('LQ3/M7;->d(', 'LQ3/M7;->appGrid(')
    home = home.replace(method(home, 'a'), first, 1)
    remainder = method(home, 'i')
    remainder = re.sub(r'(    \.locals \d+\n)', r'\1\n'
                       '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->horizontal()Z\n'
                       '    move-result v0\n'
                       '    if-eqz v0, :vertical_remaining_apps\n'
                       '    return-void\n'
                       '    :vertical_remaining_apps\n', remainder, count=1)
    home = home.replace(method(home, 'i'), remainder, 1)
    paths['La/a;'].write_text(home)
