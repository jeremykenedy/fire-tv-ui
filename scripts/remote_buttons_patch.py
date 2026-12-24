"""Add foreground app-button controls without changing accessibility or Home routing."""

from pathlib import Path


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one remote button anchor: ' + old[:100])
    return text.replace(old, new, 1)


def patch_remote_buttons(class_paths):
    main = class_paths['Lcom/overdevs/at4k/MainActivity;']
    text = main.read_text()
    text = once(text, '# instance fields',
                '# instance fields\n.field private remoteButtons:Lcom/jeremykenedy/firetv/ui/RemoteButtons;\n')
    anchor = '    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I'
    text = once(text, anchor, '''    invoke-static {p1}, Lcom/jeremykenedy/firetv/ui/RemoteButtons;->eligible(Landroid/view/KeyEvent;)Z
    move-result v0
    if-eqz v0, :remote_buttons_pass
    const/4 v2, 0x0
    invoke-virtual {p0}, Landroid/app/Activity;->hasWindowFocus()Z
    move-result v0
    if-eqz v0, :remote_buttons_scope_ready
    iget-object v0, p0, Lcom/overdevs/at4k/MainActivity;->A:LQ3/T3;
    if-eqz v0, :remote_buttons_scope_ready
    invoke-virtual {v0}, LQ3/T3;->M()Z
    move-result v1
    if-nez v1, :remote_buttons_scope_ready
    iget-object v1, v0, LQ3/T3;->m0:LN/g0;
    invoke-virtual {v1}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Ljava/lang/Boolean;
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v1
    if-nez v1, :remote_buttons_scope_ready
    iget-object v1, v0, LQ3/T3;->K0:LN/g0;
    invoke-virtual {v1}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Ljava/lang/Boolean;
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v1
    if-nez v1, :remote_buttons_scope_ready
    const/4 v2, 0x1
    :remote_buttons_scope_ready
    iget-object v0, p0, Lcom/overdevs/at4k/MainActivity;->remoteButtons:Lcom/jeremykenedy/firetv/ui/RemoteButtons;
    if-nez v0, :remote_buttons_ready
    new-instance v0, Lcom/jeremykenedy/firetv/ui/RemoteButtons;
    invoke-direct {v0}, Lcom/jeremykenedy/firetv/ui/RemoteButtons;-><init>()V
    iput-object v0, p0, Lcom/overdevs/at4k/MainActivity;->remoteButtons:Lcom/jeremykenedy/firetv/ui/RemoteButtons;
    :remote_buttons_ready
    invoke-virtual {v0, p0, p1, v2}, Lcom/jeremykenedy/firetv/ui/RemoteButtons;->dispatch(Landroid/content/Context;Landroid/view/KeyEvent;Z)Z
    move-result v0
    if-eqz v0, :remote_buttons_pass
    const/4 v0, 0x1
    return v0
    :remote_buttons_pass
''' + anchor)
    text = once(text, '.method public onPause()V\n    .locals 1',
                '.method public onPause()V\n    .locals 1\n'
                '    iget-object v0, p0, Lcom/overdevs/at4k/MainActivity;->remoteButtons:Lcom/jeremykenedy/firetv/ui/RemoteButtons;\n'
                '    if-eqz v0, :remote_buttons_paused\n'
                '    invoke-virtual {v0}, Lcom/jeremykenedy/firetv/ui/RemoteButtons;->cancel()V\n'
                '    :remote_buttons_paused')
    main.write_text(text)

    service = class_paths['Lcom/overdevs/at4k/Hra;']
    disabled = '    and-int/lit8 v0, v0, -0x21'
    service_text = once(service.read_text(), disabled, """    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/RemoteButtonsActivity;->hasFireMappings(Landroid/content/Context;)Z
    move-result v1
    if-eqz v1, :no_app_shortcuts
    or-int/2addr v0, v3
    goto :app_shortcuts_ready
    :no_app_shortcuts
    and-int/lit8 v0, v0, -0x21
    :app_shortcuts_ready""")
    home = '    invoke-static {p1}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->homeKey(Landroid/view/KeyEvent;)V'
    service.write_text(once(service_text, home, """    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/RemoteButtonsActivity;->filterShortcut(Landroid/content/Context;Landroid/view/KeyEvent;)Z
    move-result v0
    if-eqz v0, :normal_key
    return v0
    :normal_key
""" + home))

    menu = class_paths['LQ3/M7;']
    text = menu.read_text()
    anchor = '    const-string v4, "Controls_OverrideBack"'
    menu.write_text(once(text, anchor,
        '    move-object/from16 v5, p8\n'
        '    invoke-static {v3, v7, v5}, Lcom/jeremykenedy/firetv/ui/RemoteButtonsRow;->draw(Ljava/util/Map;LN/p;Ln4/a;)V\n\n' + anchor))


    focus = class_paths['LQ3/E1;']
    focus.write_text(once(focus.read_text(), '    const-string p1, "Controls_OverrideBack"',
                         '    const-string p1, "Controls_RemoteButtons"'))
    focus = class_paths['LQ3/A3;']
    focus.write_text(once(focus.read_text(),
        '    :pswitch_12\n    const-string v0, "Controls_AccessibilityBtn"',
        '    :pswitch_12\n    const-string v0, "Controls_RemoteButtons"'))
    destination = main.parents[3] / 'com/jeremykenedy/firetv/ui'
    destination.mkdir(parents=True, exist_ok=True)
    for name in ('RemoteButtonsAction.smali', 'RemoteButtonsRow.smali'):
        (destination / name).write_text((Path(__file__).resolve().parents[1] / 'app/smali' / name).read_text())
