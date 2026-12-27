"""Apply app focus choices while retaining pinned artwork and focus easing."""

from pathlib import Path


def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one icon focus anchor: ' + old[:100])
    return text.replace(old, new, 1)


def patch_icon_focus(class_paths):
    menu = class_paths['LQ3/M7;']
    text = menu.read_text()
    start = text.index('    const-string v4, "Enable icon focus shadow"')
    end = text.index('    const-string v4, "Icons_BlurOnScroll"', start)
    row = text[start:end]
    row = replace_once(row,
        '    invoke-static/range {v4 .. v16}, LA3/a;->A(Ljava/lang/String;ZZZLe0/p;Ln4/a;Ln4/a;Ln4/a;Ln4/a;Ln4/c;LN/p;II)V',
        '    invoke-static {v1, v14, v10, v11, v12}, Lcom/jeremykenedy/firetv/ui/AppFocusRow;->draw(Ljava/util/Map;LN/p;Ln4/a;Ln4/a;Ln4/a;)V')
    menu.write_text(text[:start] + row + text[end:])
    destination = menu.parents[1] / 'com/jeremykenedy/firetv/ui'
    destination.mkdir(parents=True, exist_ok=True)
    for name in ('AppFocusRow.smali', 'AppFocusAction.smali'):
        (destination / name).write_text((Path(__file__).resolve().parents[1] / 'app/smali' / name).read_text())

    renderer = class_paths['LA3/a;']
    text = renderer.read_text()
    start = text.index('.method public static final g(LQ3/q;')
    end = text.index('.end method', start)
    method = text[start:end]
    method = replace_once(method,
        '    check-cast v5, Landroid/content/Context;',
        '    check-cast v5, Landroid/content/Context;\n\n'
        '    invoke-static {v5}, Lcom/jeremykenedy/firetv/ui/IconFocus;->configure(Landroid/content/Context;)V\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocusRevision;->observe()V')
    method = replace_once(method,
        '    const/4 v15, 0x1\n\n    move-object/from16 v18, v16\n\n    const/16 v16, 0x0',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->appLabelLines()I\n'
        '    move-result v15\n\n    move-object/from16 v18, v16\n\n    const/16 v16, 0x0')
    method = replace_once(method,
        '    invoke-static/range {v74 .. v74}, Lq0/c;->E(I)J',
        '    invoke-static/range {v74 .. v74}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->appLabelSize(I)I\n'
        '    move-result v6\n    invoke-static {v6}, Lq0/c;->E(I)J')
    # Compose remembers the draw lambda across pack changes. Its artwork model
    # must follow the currently rendered tile, including a reused lambda.
    method = replace_once(method,
        '    :cond_c0\n    check-cast v5, Ln4/c;',
        '    :cond_c0\n'
        '    move-object/from16 p20, v5\n'
        '    move-object/from16 p21, v8\n'
        '    move/from16 p22, v53\n'
        '    check-cast p20, LQ3/C0;\n'
        '    invoke-virtual/range {p20 .. p22}, LQ3/C0;->setArtwork(LQ3/q;Z)V\n\n'
        '    check-cast v5, Ln4/c;')
    # Only the built-in All Apps vector takes this branch. Custom artwork uses the bitmap path.
    method = replace_once(method,
        '    :goto_a4\n    const/16 v6, 0x30',
        '    :goto_a4\n'
        '    invoke-virtual/range {p20 .. p20}, LQ3/C0;->tileColor()J\n'
        '    move-result-wide v5\n'
        '    invoke-static {v3, v4, v5, v6}, Lcom/jeremykenedy/firetv/ui/IconFocus;->allAppsTint(JJ)J\n'
        '    move-result-wide v3\n'
        '    const/16 v6, 0x30')
    method = replace_once(method,
        '    const/16 v0, 0x12\n\n    int-to-float v0, v0',
        '    const/16 v0, 0x12\n\n    int-to-float v0, v0\n'
        '    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/IconFocus;->shadowSize(F)F\n'
        '    move-result v0')
    renderer.write_text(text[:start] + method + text[end:])

    scale = class_paths['LQ3/G0;']
    scale_text = replace_once(scale.read_text(),
        '    :pswitch_5\n    check-cast p1, Lg0/O;',
        '    :pswitch_5\n    check-cast p1, Lg0/O;\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocusRevision;->observe()V')
    scale.write_text(replace_once(scale_text,
        '    const v1, 0x3e3851ec    # 0.18f\n\n'
        '    mul-float/2addr v0, v1\n\n'
        '    const/high16 v1, 0x3f800000    # 1.0f\n\n'
        '    add-float/2addr v0, v1',
        '    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/IconFocus;->scale(F)F\n'
        '    move-result v0'))

    folder = class_paths['LQ3/C1;']
    folder_text = replace_once(folder.read_text(),
        '    const v6, 0x3f970a3d    # 1.18f',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocusRevision;->observe()V\n'
        '    const/high16 v6, 0x3f800000    # 1.0f\n'
        '    invoke-static {v6}, Lcom/jeremykenedy/firetv/ui/IconFocus;->scale(F)F\n'
        '    move-result v6')
    folder_text = replace_once(folder_text,
        '    int-to-float v11, v8\n\n'
        '    invoke-static {v14, v11, v2}, Lcom/overdevs/at4k/a;->a(LZ/o;FLC/d;)LZ/o;',
        '    int-to-float v11, v8\n'
        '    invoke-static {v11}, Lcom/jeremykenedy/firetv/ui/IconFocus;->shadowSize(F)F\n'
        '    move-result v11\n\n'
        '    invoke-static {v14, v11, v2}, Lcom/overdevs/at4k/a;->a(LZ/o;FLC/d;)LZ/o;')

    folder_text = replace_once(folder_text, '    const/16 v6, 0xb4',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocus;->duration()I\n'
        '    move-result v6')
    for label in ('BorderWidth', 'BorderAlpha'):
        anchor = '    const-string v8, "' + label + '"'
        folder_text = replace_once(folder_text, anchor,
            '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocus;->duration()I\n'
            '    move-result v7\n'
            '    const/4 v10, 0x2\n'
            '    invoke-static {v7, v10, v12}, Lr/d;->m(IILr/z;)Lr/l0;\n'
            '    move-result-object v7\n'
            '    const/16 v10, 0xc00\n'
            '    const/16 v11, 0x14\n\n' + anchor)
    folder_text = replace_once(folder_text,
        '    iget-wide v6, v0, LQ3/C1;->t:J\n\n'
        '    invoke-static {v6, v7, v11}, Lg0/v;->c(JF)J',
        '    iget-wide v6, v0, LQ3/C1;->t:J\n'
        '    invoke-static {v6, v7}, Lcom/jeremykenedy/firetv/ui/IconFocus;->border(J)J\n'
        '    move-result-wide v6\n'
        '    invoke-static {v11}, Lcom/jeremykenedy/firetv/ui/IconFocus;->borderAlpha(F)F\n'
        '    move-result v11\n\n'
        '    invoke-static {v6, v7, v11}, Lg0/v;->c(JF)J')
    folder_text = replace_once(folder_text,
        '    iget-boolean v7, v0, LQ3/C1;->j:Z\n\n    if-eqz v6, :cond_15',
        '    iget-boolean v7, v0, LQ3/C1;->j:Z\n'
        '    invoke-static {v7}, Lcom/jeremykenedy/firetv/ui/IconFocus;->borderEnabled(Z)Z\n'
        '    move-result v7\n\n    if-eqz v6, :cond_15')
    folder_text = replace_once(folder_text,
        '    invoke-static {v1, v10, v6, v7, v2}, Lm1/b;->e(LZ/o;FJLC/d;)LZ/o;',
        '    invoke-static {v10}, Lcom/jeremykenedy/firetv/ui/IconFocus;->borderWidth(F)F\n'
        '    move-result v10\n'
        '    invoke-static {v1, v10, v6, v7, v2}, Lm1/b;->e(LZ/o;FJLC/d;)LZ/o;')
    folder.write_text(folder_text)

    focus_motion = class_paths['LQ3/i1;']
    # Unfocused tiles start at zero. Avoid launching a tween for every idle
    # tile, but always let an in-flight animation reverse on a quick key press.
    text = replace_once(focus_motion.read_text(), '    new-instance v4, Ljava/lang/Float;', """
    iget-object v3, p0, LQ3/i1;->l:Lr/c;
    invoke-virtual {v3}, Lr/c;->d()Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Ljava/lang/Number;
    invoke-virtual {v4}, Ljava/lang/Number;->floatValue()F
    move-result v4
    cmpl-float v4, v4, p1
    if-nez v4, :animate_focus
    iget-object v3, v3, Lr/c;->d:LN/g0;
    invoke-virtual {v3}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v3
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    if-eq v3, v4, :goto_1
    :animate_focus
    new-instance v4, Ljava/lang/Float;""")
    # Front-load Fast focus while retaining the full settling interval
    # for smooth repeated presses. Share one curve across all tiles.
    text = replace_once(text, '# direct methods', """
.field private static final fastCurve:Lr/v;

# direct methods
.method static constructor <clinit>()V
    .locals 5
    new-instance v0, Lr/v;
    const/high16 v1, 0x3e000000    # 0.125f
    const/high16 v2, 0x3f400000    # 0.75f
    const/high16 v3, 0x3e800000    # 0.25f
    const/high16 v4, 0x3f800000    # 1.0f
    invoke-direct {v0, v1, v2, v3, v4}, Lr/v;-><init>(FFFF)V
    sput-object v0, LQ3/i1;->fastCurve:Lr/v;
    return-void
.end method
""")
    focus_motion.write_text(replace_once(text, '    const/16 v3, 0xb4', """
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocus;->duration()I
    move-result v3
    sget v6, Lcom/jeremykenedy/firetv/ui/IconFocus;->FAST_MS:I
    if-ne v3, v6, :focus_curve_ready
    sget-object p1, LQ3/i1;->fastCurve:Lr/v;
    :focus_curve_ready"""))

    revision = renderer.parents[1] / 'com/jeremykenedy/firetv/ui/IconFocusRevision.smali'
    revision.parent.mkdir(parents=True, exist_ok=True)
    revision.write_text((Path(__file__).resolve().parents[1] / 'app/smali/IconFocusRevision.smali').read_text())

    model = class_paths['LQ3/T3;']
    model.write_text(model.read_text() + REFRESH)
    main = class_paths['Lcom/overdevs/at4k/MainActivity;']
    anchor = '    invoke-super {p0}, Landroid/app/Activity;->onResume()V'
    main.write_text(replace_once(main.read_text(), anchor, anchor +
        '\n    iget-object v0, p0, Lcom/overdevs/at4k/MainActivity;->A:LQ3/T3;\n'
        '    if-eqz v0, :icon_focus_refresh_done\n'
        '    invoke-virtual {v0}, LQ3/T3;->refreshIconFocusShadow()V\n'
        '    :icon_focus_refresh_done\n'))

    background = class_paths['LQ3/C0;']
    text = background.read_text()
    text = replace_once(text, '# direct methods',
        '.field private artwork:LQ3/q;\n\n.field private iconMode:Z\n\n# direct methods')
    text += '''
.method public setArtwork(LQ3/q;Z)V
    .locals 0
    iput-object p1, p0, LQ3/C0;->artwork:LQ3/q;
    iput-boolean p2, p0, LQ3/C0;->iconMode:Z
    return-void
.end method
'''
    text = replace_once(text,
        '    invoke-static {v1, v2, v3, v4, p1}, Lg0/M;->u(JJF)J',
        '    iget-object v5, p0, LQ3/C0;->artwork:LQ3/q;\n'
        '    iget-boolean v6, p0, LQ3/C0;->iconMode:Z\n'
        '    if-eqz v6, :focus_banner\n'
        '    iget-object v6, v5, LQ3/q;->d:LN/g0;\n'
        '    invoke-virtual {v6}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v6\n'
        '    if-nez v6, :focus_bitmap\n'
        '    :focus_banner\n'
        '    iget-object v6, v5, LQ3/q;->c:LN/g0;\n'
        '    invoke-virtual {v6}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v6\n'
        '    :focus_bitmap\n'
        '    check-cast v6, Lg0/h;\n'
        '    const/4 v5, 0x0\n'
        '    if-eqz v6, :focus_color\n'
        '    iget-object v5, v6, Lg0/h;->a:Landroid/graphics/Bitmap;\n'
        '    :focus_color\n'
        '    invoke-static {v1, v2, v3, v4, v5}, Lcom/jeremykenedy/firetv/ui/IconFocus;->background(JJLandroid/graphics/Bitmap;)J\n'
        '    move-result-wide v3\n\n'
        '    invoke-static {v1, v2, v3, v4, p1}, Lg0/M;->u(JJF)J')
    # Use the same animated fill for the grid tint and the tile behind it.
    start = text.index('    iget-object p1, p0, LQ3/C0;->g:Lr/c;')
    end = text.index('    move-result-wide v1', text.index('Lg0/M;->u(JJF)J', start))
    color = text[start:end].replace('p1', 'v7')
    # Do not subscribe idle backgrounds to image changes or convert
    # endpoint colors through the interpolator's intermediate color space.
    color = replace_once(color, '    iget-wide v3, p0, LQ3/C0;->i:J', """
    const/4 v5, 0x0
    cmpl-float v5, v7, v5
    if-nez v5, :focus_visible
    return-wide v1
    :focus_visible
    iget-wide v3, p0, LQ3/C0;->i:J""")
    color = replace_once(color, '    invoke-static {v1, v2, v3, v4, v7}, Lg0/M;->u(JJF)J', """
    const/high16 v5, 0x3f800000
    cmpl-float v5, v7, v5
    if-nez v5, :blend_focus
    return-wide v3
    :blend_focus
    invoke-static {v1, v2, v3, v4, v7}, Lg0/M;->u(JJF)J""")
    text = text[:start] + '    invoke-virtual {p0}, LQ3/C0;->tileColor()J\n' + text[end:]
    text += '\n.method public final tileColor()J\n    .locals 8\n' + color + (
        '    move-result-wide v1\n    return-wide v1\n.end method\n')
    background.write_text(text)

    border = class_paths['LQ3/I0;']
    text = border.read_text()
    text = replace_once(text,
        '    iget-boolean v2, v0, LQ3/I0;->g:Z\n\n    if-eqz v2, :cond_1',
        '    iget-boolean v2, v0, LQ3/I0;->g:Z\n'
        '    invoke-static {v2}, Lcom/jeremykenedy/firetv/ui/IconFocus;->borderEnabled(Z)Z\n'
        '    move-result v2\n\n    if-eqz v2, :cond_1')
    text = replace_once(text,
        '    iget-wide v4, v0, LQ3/I0;->k:J\n\n    :goto_0',
        '    iget-wide v4, v0, LQ3/I0;->k:J\n'
        '    invoke-static {v4, v5}, Lcom/jeremykenedy/firetv/ui/IconFocus;->border(J)J\n'
        '    move-result-wide v4\n\n    :goto_0')
    text = replace_once(text, '    mul-float/2addr v2, v4',
        '    mul-float/2addr v2, v4\n'
        '    invoke-static {v2}, Lcom/jeremykenedy/firetv/ui/IconFocus;->borderAlpha(F)F\n'
        '    move-result v2')
    text = replace_once(text, '    mul-float/2addr v3, v2',
        '    mul-float/2addr v3, v2\n'
        '    invoke-static {v3}, Lcom/jeremykenedy/firetv/ui/IconFocus;->borderWidth(F)F\n'
        '    move-result v3')
    border.write_text(text)


REFRESH = '''
.method public final refreshIconFocusShadow()V
    .locals 3
    iget-object v0, p0, LQ3/T3;->a:Landroid/content/SharedPreferences;
    const-string v1, "icon_shadow"
    const/4 v2, 0x1
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v0
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object v0
    iget-object v1, p0, LQ3/T3;->k:LN/g0;
    invoke-virtual {v1, v0}, LN/g0;->setValue(Ljava/lang/Object;)V
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocus;->consumeSizeRefresh()Z
    move-result v0
    if-eqz v0, :icon_focus_no_size_change
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/IconFocusRevision;->changed()V
    :icon_focus_no_size_change
    return-void
.end method
'''
