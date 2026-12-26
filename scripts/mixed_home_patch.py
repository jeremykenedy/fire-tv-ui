"""Interleave native widget columns with the existing feed card cells."""
from pathlib import Path


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one mixed Home anchor: ' + old[:100])
    return text.replace(old, new, 1)


def method(text, name):
    start = text.index(' final ' + name + '(')
    start = text.rfind('.method ', 0, start)
    end = text.index('.end method', start) + len('.end method')
    return text[start:end]


def patch_mixed_home(paths):
    package = 'Lcom/jeremykenedy/firetv/ui/'
    destination = paths['LQ3/T3;'].parents[1] / 'com/jeremykenedy/firetv/ui'
    destination.mkdir(parents=True, exist_ok=True)
    source = Path(__file__).resolve().parents[1] / 'app/smali'
    for name in ('MixedHomeBridge', 'MixedRowItem', 'ReservedCardFactory'):
        (destination / (name + '.smali')).write_text((source / (name + '.smali')).read_text())

    widget_path = paths['LQ3/ya;']
    text = widget_path.read_text()
    original = method(text, 'w')
    # Both the normal row and the mixed columns use this spacing for stacked widgets.
    anchor = '    invoke-virtual {v12, v14}, LN/p;->X(I)LN/p;'
    spaced = once(original, anchor, anchor + '\n    invoke-static {}, ' + package + 'FeaturedCardSizeRevision;->observe()V')
    spaced = once(spaced, '    const/16 v15, 0x10e\n\n    int-to-float v15, v15',
                  '    invoke-static {}, ' + package + 'LauncherLayout;->widgetHeight()F\n    move-result v15')
    spaced = once(spaced, '    const/16 v0, 0x10\n\n    int-to-float v0, v0',
                  '    invoke-static {}, ' + package + 'FeaturedCardSize;->widgetSpacing()F\n    move-result v0')
    for register, args in (('v15', 'v7, v8, v12, v15'), ('v8', 'v9, v15, v12, v8')):
        layout = '    const/4 ' + register + ', 0x6\n\n    invoke-static {' + args + '}'
        spaced = once(spaced, layout, layout.replace('0x6', '0x0'))
    text = once(text, original, spaced)
    original = spaced
    signature = original.splitlines()[0]
    column = original.replace(' final w(', ' final draw(', 1)
    column = once(column, 'LN/p;I)V\n', 'LN/p;II)V\n')
    column = column.replace('0x438d65e0', '0x438d65e1')
    column = once(column,
        '    invoke-static {v1, v6}, Landroidx/compose/foundation/layout/d;->e(LZ/o;F)LZ/o;\n\n    move-result-object v8',
        '    move-object v8, v1')
    column = once(column,
        '    invoke-static {v7, v8, v6, v1}, Landroidx/compose/foundation/layout/a;->k(LZ/o;FFI)LZ/o;\n\n    move-result-object v6',
        '    move-object v6, v7')
    column = once(column, '    const/4 v1, 0x0\n\n    const/4 v6, 0x4\n\n    :goto_f',
        '    move/from16 v1, p17\n\n    add-int/lit8 v6, v1, 0x1\n\n    :goto_f')
    column = once(column, '    move/from16 v6, v23\n\n    move/from16 v0, v29\n\n    goto/16 :goto_f',
        '    move/from16 v6, p17\n    add-int/lit8 v6, v6, 0x1\n\n    move/from16 v0, v29\n\n    goto/16 :goto_f')
    column = column.replace('LQ3/d9;', package + 'MixedWidgetRenderer;')
    column = once(column, '    move-object/from16 v1, v37\n\n    iput-object v0, v1, LN/o0;->d:Ln4/e;',
        '    move/from16 v1, p17\n'
        '    iput v1, v0, ' + package + 'MixedWidgetRenderer;->column:I\n'
        '    move-object/from16 v1, v37\n\n    iput-object v0, v1, LN/o0;->d:Ln4/e;')
    (destination / 'MixedWidgetColumn.smali').write_text('.class public final ' + package + 'MixedWidgetColumn;\n.super Ljava/lang/Object;\n' + column + '\n')

    renderer = paths['LQ3/d9;'].read_text().replace('LQ3/d9;', package + 'MixedWidgetRenderer;')
    renderer = once(renderer, '# instance fields', '# instance fields\n.field public column:I')
    start = renderer.index('.method public final h(')
    renderer = renderer[:start] + '''.method public final h(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2
    check-cast p1, LN/p;
    iget v0, p0, Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;->column:I
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1, p1}, Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;->draw(ILe0/p;LN/p;)V
    sget-object v0, Lb4/n;->a:Lb4/n;
    return-object v0
.end method
''' + renderer[start:].replace('.method public final h(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;', '.method public final draw(ILe0/p;LN/p;)V', 1)
    start = renderer.index('.method public final draw(')
    draw = renderer[start:]
    draw = once(draw, '.locals 18', '.locals 19')
    a = draw.index('    move-object/from16 v16, p1')
    b = draw.index('    iget-object v7,', a)
    draw = draw[:a] + '    move-object/from16 v16, p3\n    const/16 v17, 0x1\n    move/from16 v18, p1\n\n' + draw[b:]
    draw = once(draw, '    iget-object v1, v0, ' + package + 'MixedWidgetRenderer;->g:LZ/o;',
        '    iget-object v1, v0, ' + package + 'MixedWidgetRenderer;->g:LZ/o;\n'
        '    move-object/from16 v2, p2\n'
        '    if-eqz v2, :column_modifier_ready\n'
        '    sget-object v1, LZ/l;->a:LZ/l;\n'
        '    invoke-static {v1, v2}, Landroidx/compose/ui/focus/a;->b(LZ/o;Le0/p;)LZ/o;\n'
        '    move-result-object v1\n'
        '    if-nez v18, :column_modifier_ready\n'
        '    iget-object v2, v0, ' + package + 'MixedWidgetRenderer;->g:LZ/o;\n'
        '    invoke-interface {v1, v2}, LZ/o;->i(LZ/o;)LZ/o;\n'
        '    move-result-object v1\n'
        '    :column_modifier_ready\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->columnWidth()I\n'
        '    move-result v2\n    int-to-float v2, v2\n'
        '    invoke-static {v1, v2}, Landroidx/compose/foundation/layout/d;->n(LZ/o;F)LZ/o;\n'
        '    move-result-object v1')
    draw = once(draw, 'invoke-static/range {v1 .. v17}, LQ3/ya;->w', 'invoke-static/range {v1 .. v18}, ' + package + 'MixedWidgetColumn;->draw')
    draw = once(draw, 'LN/p;I)V\n', 'LN/p;II)V\n')
    draw = draw.replace('    return-object v1', '    return-void')
    renderer = renderer[:start] + draw
    (destination / 'MixedWidgetRenderer.smali').write_text(renderer)

    prep = '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->enabled()Z\n    move-result v0\n    if-eqz v0, :legacy_widget_row\n'
    prep += '    new-instance v0, ' + package + 'MixedWidgetRenderer;\n'
    for target, original_param, kind in ((1, 0, 'object'), (2, 1, 'object'), (3, 2, 'wide'), (5, 4, 'wide'),
            (7, 6, 'object'), (8, 7, 'object'), (9, 8, 'object'), (10, 9, ''), (11, 10, 'object'),
            (12, 11, 'object'), (13, 12, 'object'), (14, 13, 'object'), (15, 14, 'object'), (16, 16, '')):
        prep += '    move' + ('-' + kind if kind else '') + '/from16 v' + str(target) + ', p' + str(original_param) + '\n'
    ctor = '(LZ/o;Ljava/util/List;JJLjava/util/ArrayList;Ljava/util/List;Ljava/util/List;ZLn4/e;Ln4/e;Ln4/a;Ln4/a;Ln4/a;I)V'
    prep += '    invoke-direct/range {v0 .. v16}, ' + package + 'MixedWidgetRenderer;-><init>' + ctor + '\n'
    prep += '    sput-object v0, ' + package + 'MixedHomeBridge;->widgets:' + package + 'MixedWidgetRenderer;\n    return-void\n    :legacy_widget_row\n'
    text = once(text, original, once(original, '    .locals 38\n', '    .locals 38\n\n' + prep))
    widget_path.write_text(text)

    path = paths['LQ3/u6;']
    text = path.read_text()
    anchor = ('    if-eqz v6, :cond_3\n\n'
              '    invoke-virtual {v2}, LQ3/T3;->m()Z')
    text = once(text, anchor,
        '    invoke-static {v6}, ' + package + 'MixedHomeBridge;->widgetsEnabled(Z)Z\n'
        '    move-result v6\n'
        '    if-eqz v6, :cond_3\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->enabled()Z\n'
        '    move-result v6\n'
        '    if-nez v6, :mixed_widget_entry\n'
        '    invoke-virtual {v2}, LQ3/T3;->m()Z')
    text = once(text, '    if-nez v7, :cond_3\n', '    :mixed_widget_entry\n    if-nez v7, :cond_3\n')
    path.write_text(text)

    path = paths['LQ3/T5;']
    text = path.read_text()
    anchor = '.method public final h(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n    .locals 69\n'
    text = once(text, anchor, anchor + '\n    invoke-static {}, ' + package + 'MixedHomeBridge;->clear()V\n    invoke-static {}, ' + package + 'MixedHomeBridge;->observe()V\n')
    anchor = '    invoke-virtual {v1}, LQ3/T3;->j()Z\n\n    move-result v2'
    if text.count(anchor) != 2: raise ValueError('Unexpected Home widget gates')
    text = text.replace(anchor, anchor + '\n    invoke-static {v2}, ' + package + 'MixedHomeBridge;->widgetsEnabled(Z)Z\n    move-result v2')
    anchor = '    move-wide/from16 v49, v18\n\n    goto/16 :goto_17\n\n    :cond_2e'
    text = once(text, anchor, '''    move-wide/from16 v49, v18
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->enabled()Z
    move-result v0
    if-eqz v0, :widget_row_complete
    move-wide/from16 v18, v49
    move-object/from16 v29, v42
    move-object/from16 v43, v52
    move-object/from16 v50, v1
    move-object/from16 v49, v51
    move-object/from16 v4, p0
    iget-object v13, v4, LQ3/T5;->u:Le0/p;
    iget-object v4, v4, LQ3/T5;->t:Le0/p;
    move-object/from16 v16, v4
    goto/16 :cond_31
    :widget_row_complete
    goto/16 :goto_17

    :cond_2e''')
    path.write_text(text)

    path = paths['La/a;']
    text = path.read_text()
    p = method(text, 'p')
    p = once(p, '    move/from16 v17, v5\n\n    sget-object v5, LN/l;->a:LN/T;',
        '    move/from16 v17, v5\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->enabled()Z\n'
        '    move-result v5\n    if-eqz v5, :original_empty_card_check\n'
        '    const/16 v17, 0x0\n    :original_empty_card_check\n'
        '    sget-object v5, LN/l;->a:LN/T;')
    text = once(text, method(text, 'p'), p)
    o = method(text, 'o')
    o = once(o, '    :goto_27\n    move-object v7, v9\n\n    check-cast v7, Ln4/c;',
        '    :goto_27\n    move-object v7, v9\n'
        '    check-cast v7, LQ3/D2;\n'
        '    invoke-static {v7}, ' + package + 'MixedHomeBridge;->attach(LQ3/D2;)V\n'
        '    check-cast v7, Ln4/c;')
    text = once(text, method(text, 'o'), o)
    path.write_text(text)

    path = paths['LQ3/D2;']
    text = once(path.read_text(), '# instance fields', '# instance fields\n.field public widgets:' + package + 'MixedWidgetRenderer;')
    anchor = '    new-instance v5, LV/a;\n\n    const v6, -0x410876af'
    text = once(text, anchor, '''    move-object/from16 v8, p0
    iget-object v9, v8, LQ3/D2;->widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;
    if-eqz v9, :original_feed_items
    iget-object v8, v8, LQ3/D2;->g:Ljava/util/List;
    invoke-static {v8}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->slots(Ljava/util/List;)Ljava/util/List;
    move-result-object v10
    new-instance v11, LB4/t;
    const/4 v8, 0x4
    invoke-direct {v11, v8}, LB4/t;-><init>(I)V
    new-instance v0, LA/Z;
    const/16 v8, 0x10
    invoke-direct {v0, v8, v11, v10}, LA/Z;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V
    new-instance v2, LQ3/U1;
    const/4 v8, 0x1
    invoke-direct {v2, v8, v10}, LQ3/U1;-><init>(ILjava/util/List;)V
    invoke-static {v10}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->requesters(Ljava/util/List;)Ljava/util/List;
    move-result-object v12
    iput-object v10, v4, LQ3/r3;->mixedSlots:Ljava/util/List;
    iput-object v12, v4, LQ3/r3;->mixedRequesters:Ljava/util/List;
    new-instance v8, Lcom/jeremykenedy/firetv/ui/MixedRowItem;
    invoke-direct {v8, v4, v9, v10, v12}, Lcom/jeremykenedy/firetv/ui/MixedRowItem;-><init>(LQ3/r3;Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;Ljava/util/List;Ljava/util/List;)V
    move-object v4, v8
    invoke-interface {v10}, Ljava/util/List;->size()I
    move-result v3
    :original_feed_items
    new-instance v5, LV/a;

    const v6, -0x410876af''')
    path.write_text(text)

    path = paths['LB4/t;']
    text = path.read_text()
    anchor = '.method public final h(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n    .locals 3\n'
    text = once(text, anchor, anchor + '\n'
        '    instance-of v0, p2, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;\n'
        '    if-eqz v0, :original_card_key\n'
        '    check-cast p2, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;\n'
        '    iget-object p2, p2, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;->key:Ljava/lang/String;\n'
        '    return-object p2\n'
        '    :original_card_key\n')
    path.write_text(text)

    path = paths['LQ3/r3;']
    text = once(path.read_text(), '# instance fields', '# instance fields\n.field public mixedIndex:I\n.field public mixedSlots:Ljava/util/List;\n.field public mixedRequesters:Ljava/util/List;')
    text = once(text, '    iput-object p1, p0, LQ3/r3;->h:Ljava/util/List;',
        '    iput-object p1, p0, LQ3/r3;->h:Ljava/util/List;\n'
        '    const/4 p1, -0x1\n    iput p1, p0, LQ3/r3;->mixedIndex:I')
    text = once(text,
        '    iget-object v5, v0, LQ3/r3;->i:Ljava/util/List;',
        '    iget v5, v0, LQ3/r3;->mixedIndex:I\n'
        '    if-ltz v5, :original_card_position\n'
        '    move v2, v5\n'
        '    :original_card_position\n'
        '    iget-object v5, v0, LQ3/r3;->mixedSlots:Ljava/util/List;\n'
        '    if-nez v5, :card_count_ready\n'
        '    iget-object v5, v0, LQ3/r3;->i:Ljava/util/List;\n'
        '    :card_count_ready')
    text = once(text,
        '    iget-object v5, v0, LQ3/r3;->j:Ljava/util/List;',
        '    iget-object v5, v0, LQ3/r3;->mixedRequesters:Ljava/util/List;\n'
        '    if-nez v5, :card_requesters_ready\n'
        '    iget-object v5, v0, LQ3/r3;->j:Ljava/util/List;\n'
        '    :card_requesters_ready')
    path.write_text(text)
