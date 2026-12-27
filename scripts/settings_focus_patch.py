"""Keep the existing Home tile selected across a Settings visit."""


def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError(f'Expected one Settings focus anchor: {old[:80]}')
    return text.replace(old, new, 1)


def patch_settings_focus(paths):
    helper = 'Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;'
    bridge = 'Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;'
    # The Compose settings panel tracks its own submenu separately from the launcher.
    path = paths['LQ3/M7;']
    anchor = '    invoke-static/range {v28 .. v28}, LQ3/M7;->F(LN/Z;)Z\n\n    move-result v2\n\n    if-nez v2, :cond_b9'
    path.write_text(replace_once(path.read_text(), anchor, anchor.replace(
        '    if-nez', f'    invoke-static {{v2}}, {helper}->submenu(Z)V\n    if-nez')))

    # A D-pad press can land before the next frame. Focus an attached
    # submenu row now so the deferred request cannot undo that movement.
    path = paths['LQ3/k7;']
    text = replace_once(path.read_text(), '    :goto_1\n    new-instance v3, LQ3/A;', """
    :goto_1
    iget-object v3, p0, LQ3/k7;->n:Ljava/util/Map;
    invoke-interface {v3, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Le0/p;
    if-eqz v3, :wait_for_row
    iget-object v4, v3, Le0/p;->a:LP/d;
    iget v4, v4, LP/d;->i:I
    if-eqz v4, :wait_for_row
    sget-object v4, Le0/h;->l:Le0/h;
    invoke-virtual {v3, v4}, Le0/p;->a(Ln4/c;)Z
    move-result v4
    if-nez v4, :goto_5
    :wait_for_row
    new-instance v3, LQ3/A;""")
    path.write_text(text)

    path = paths['LQ3/Z3;']
    text = path.read_text()
    anchor = '    :goto_0\n    iget-object v2, p0, LQ3/Z3;->h:LQ3/T3;'
    text = replace_once(text, anchor, '    :goto_0\n'
        f'    invoke-static {{v1}}, {helper}->selected(Ljava/lang/String;)V\n'
        '    iget-object v2, p0, LQ3/Z3;->h:LQ3/T3;')
    path.write_text(text)

    path = paths['LQ3/Q4;']
    text = path.read_text()
    anchor = '    :pswitch_3\n    iget-object v0, p0, LQ3/Q4;->h:LQ3/T3;'
    text = replace_once(text, anchor, '    :pswitch_3\n'
        f'    invoke-static {{}}, {helper}->opened()V\n'
        '    iget-object v0, p0, LQ3/Q4;->h:LQ3/T3;')
    path.write_text(text)

    path = paths['LQ3/T5;']
    text = path.read_text()
    anchor = '.method public final h(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n    .locals 69\n'
    text = replace_once(text, anchor, anchor + '\n'
        '    move-object/from16 v0, p0\n'
        '    iget-object v1, v0, LQ3/T5;->g:LQ3/T3;\n'
        '    iget-object v2, v0, LQ3/T5;->s:Ljava/util/List;\n'
        f'    invoke-static {{v1, v2}}, {bridge}->register(LQ3/T3;Ljava/util/List;)V\n')
    path.write_text(text)

    path = paths['LQ3/y6;']
    text = path.read_text()
    anchor = '    :goto_0\n    iget-object p1, p0, LQ3/y6;->m:LQ3/T3;'
    text = replace_once(text, anchor, '    :goto_0\n'
        f'    invoke-static {{}}, {bridge}->restore()Z\n'
        '    move-result p1\n'
        '    if-nez p1, :goto_1\n'
        '    iget-object p1, p0, LQ3/y6;->m:LQ3/T3;')
    path.write_text(text)


def pin_settings_heading(menu):
    # Keep the panel and title fixed. Reuse the native column setup for the
    # scrolling rows so they keep the panel's spacing and focus behavior.
    start = menu.index('    invoke-static {v10}, Ll4/j;->k(LN/p;)Ls/D0;')
    end = menu.index('    invoke-static {v7}, Lg0/M;->c(I)J', start)
    scroll = menu[start:end]
    menu = menu[:start] + menu[end:]
    start = menu.index('    sget-object v4, Lx/i;->a:Lx/a;')
    end = menu.index('    const-wide v4, 0xff777777L', start)
    column = menu[start:end].replace(':cond_', ':rows_cond_').replace(':goto_', ':rows_goto_')
    column = replace_once(column, '    const/16 v4, 0x6', '    const/16 v4, 0x2')
    anchor = '    const v4, -0xa3196e9'
    menu = replace_once(menu, anchor,
        '    sget-object v1, LZ/l;->a:LZ/l;\n' + scroll + column + '    const/4 v1, 0x0\n' + anchor)
    close = '    invoke-virtual {v10, v0}, LN/p;->p(Z)V\n\n    :goto_9'
    menu = replace_once(menu, close, '    invoke-virtual {v10, v0}, LN/p;->p(Z)V\n' + close)
    menu = replace_once(menu, '    const-wide v4, 0xff777777L', '    const-wide v4, 0xffeeeeeeL')
    menu = replace_once(menu, '    const/16 v1, 0x18\n\n    int-to-float v15, v1',
                        '    const/16 v1, 0x8\n\n    int-to-float v15, v1')
    return menu


def patch_side_menu_colors(paths):
    layout = 'Lcom/jeremykenedy/firetv/ui/LauncherLayout;'
    # The main list and its submenus have separate renderers.
    for name, register, branch, alpha in (
            ('LQ3/M7;', 'v7', ':goto_f', 'v0'),
            ('LA3/a;', 'v3', ':goto_1e', 'v1')):
        path = paths[name]
        text = path.read_text()
        if name == 'LQ3/M7;':
            text = replace_once(text, '    const-wide v21, 0xff3b3b3bL',
                                f'    invoke-static {{}}, {layout}->settingsBackground()J\n'
                                '    move-result-wide v21')
        focus = f'    sget-wide {register}, Lg0/v;->f:J\n\n    goto {branch}\n'
        text = replace_once(text, focus,
                            f'    invoke-static {{}}, {layout}->settingsFocus()I\n'
                            f'    move-result {register}\n'
                            f'    invoke-static {{{register}}}, Lg0/M;->c(I)J\n'
                            f'    move-result-wide {register}\n    goto {branch}\n')
        label = f'    :cond_{"1d" if name == "LQ3/M7;" else "37"}\n    sget-wide {register}, Lg0/v;->f:J\n\n'
        if name == 'LQ3/M7;':
            label += '    const v0, 0x3f4ccccd    # 0.8f\n\n'
        text = replace_once(text, label, label +
                            f'    invoke-static {{{alpha}}}, {layout}->settingsLabelAlpha(F)F\n'
                            f'    move-result {alpha}\n')
        path.write_text(text)


def patch_settings_motion(paths):
    layout = 'Lcom/jeremykenedy/firetv/ui/LauncherLayout;'
    # Main menu, accessibility, submenu and gradient rows each animate focus.
    for name, rows in (('LQ3/M7;', [(12, 13), (6, 9)]), ('LA3/a;', [(9, 11), (20, 14)])):
        path = paths[name]
        text = path.read_text()
        for scale, duration in rows:
            text = replace_once(text, f'    const v{scale}, 0x3f866666    # 1.05f',
                                f'    invoke-static {{}}, {layout}->settingsScale()F\n'
                                f'    move-result v{scale}')
            text = replace_once(text, f'    const/16 v{duration}, 0x96\n',
                                f'    invoke-static {{}}, {layout}->settingsDuration()I\n'
                                f'    move-result v{duration}\n')
        path.write_text(text)
