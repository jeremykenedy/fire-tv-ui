"""Keep an artwork-free card identifiable without changing its native layout."""
from pathlib import Path
import shutil


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one featured artwork anchor: ' + old[:100])
    return text.replace(old, new, 1)


def patch_featured_artwork(paths, decoded):
    path = paths['La/a;']
    text = path.read_text()
    start = text.index('.method public static final m(LQ3/S8;')
    end = text.index('.end method', start)
    method = text[start:end]
    method = once(method, '    .locals 63', '    .locals 67')
    anchor = '    invoke-static {v6, v5}, LA/p;->d(ILN/p;)Ljava/lang/Object;\n\n    move-result-object v6'
    # LA/p.d closes the preceding group before starting this remember group.
    method = once(method, anchor, '''    const/4 v10, 0x0
    invoke-virtual {v5, v10}, LN/p;->p(Z)V
    invoke-virtual {v5, v6}, LN/p;->V(I)V
    iget-object v6, v0, LQ3/S8;->d:Landroid/net/Uri;
    invoke-virtual {v5, v6}, LN/p;->f(Ljava/lang/Object;)Z
    move-result v6
    invoke-virtual {v5}, LN/p;->K()Ljava/lang/Object;
    move-result-object v10
    if-nez v6, :artwork_state_changed
    move-object v6, v10
    goto :artwork_state_ready
    :artwork_state_changed
    move-object v6, v2
    :artwork_state_ready''')
    anchor = '    :goto_1d\n    invoke-virtual {v8}, LN/p;->K()Ljava/lang/Object;'
    method = once(method, anchor, '''    :goto_1d
    invoke-virtual {v8, v6}, LN/p;->f(Ljava/lang/Object;)Z
    move-result v12
    or-int/2addr v10, v12
    invoke-virtual {v8}, LN/p;->K()Ljava/lang/Object;''')
    anchor = '''    if-nez v1, :cond_5f

    if-nez p5, :cond_66'''
    method = once(method, anchor, '''    move-object/from16 v63, p0
    move-object/from16 v64, v19
    move/from16 v65, p5
    move/from16 v66, v1
    invoke-static/range {v63 .. v66}, Lcom/jeremykenedy/firetv/ui/FeaturedArtworkTitle;->title(LQ3/S8;Landroid/content/Context;ZZ)Ljava/lang/String;
    move-result-object v2
    move-object/from16 v63, v2
    if-nez v1, :cond_5f
    if-eqz p5, :cond_5f
    invoke-static {v0, v7}, Lcom/jeremykenedy/firetv/ui/FeaturedArtworkTitle;->missing(LQ3/S8;LN/Z;)Z
    move-result v2
    if-eqz v2, :cond_66''')
    start_title = method.index('    :cond_63\n')
    tail = method[start_title:]
    title_call = '    invoke-virtual {v0}, LQ3/S8;->b()Ljava/lang/String;\n\n    move-result-object v1'
    if tail.count(title_call) != 2:
        raise ValueError('Expected the current inside title and its remember key.')
    tail = tail.replace(title_call, '    move-object/from16 v1, v63')
    tail = once(tail, '    iget-object v1, v0, LQ3/S8;->b:Ljava/lang/String;',
                '    iget-object v1, v0, LQ3/S8;->b:Ljava/lang/String;\n'
                '    move-object/from16 v64, v1\n'
                '    invoke-static/range {v63 .. v66}, Lcom/jeremykenedy/firetv/ui/FeaturedArtwork;->subtitle(Ljava/lang/String;Ljava/lang/String;ZZ)Ljava/lang/String;\n'
                '    move-result-object v1')
    method = method[:start_title] + tail
    text = text[:start] + method + text[end:]
    start = text.index('.method public static final n(LQ3/S8;')
    end = text.index('.end method', start)
    method = text[start:end]
    anchor = '    invoke-virtual {v11}, LN/p;->K()Ljava/lang/Object;\n\n    move-result-object v1'
    method = once(method, anchor, '    invoke-virtual {v11, v2}, LN/p;->f(Ljava/lang/Object;)Z\n    move-result v3\n' + anchor)
    method = once(method, '    if-ne v1, v5, :cond_2',
                  '    if-nez v3, :artwork_success_changed\n    if-ne v1, v5, :cond_2\n    :artwork_success_changed')
    anchor = '    invoke-static {v3, v11, v14}, LA/p;->e(ILN/p;Z)Ljava/lang/Object;\n\n    move-result-object v3'
    method = once(method, anchor, '''    invoke-virtual {v11, v14}, LN/p;->p(Z)V
    invoke-virtual {v11, v3}, LN/p;->V(I)V
    invoke-virtual {v11, v2}, LN/p;->f(Ljava/lang/Object;)Z
    move-result v4
    invoke-virtual {v11}, LN/p;->K()Ljava/lang/Object;
    move-result-object v3''')
    method = once(method, '    if-ne v3, v5, :cond_3',
                  '    if-nez v4, :artwork_error_changed\n    if-ne v3, v5, :cond_3\n    :artwork_error_changed')
    path.write_text(text[:start] + method + text[end:])
    destination = decoded / 'smali/com/jeremykenedy/firetv/ui'
    destination.mkdir(parents=True, exist_ok=True)
    shutil.copy(Path(__file__).resolve().parents[1] / 'app/smali/FeaturedArtworkTitle.smali', destination)
