"""Keep an artwork-free card identifiable without changing its native layout."""
from pathlib import Path
import shutil


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one featured artwork anchor: ' + old[:100])
    return text.replace(old, new, 1)


def patch_playback(paths):
    # The preview loader and the channel refresh both discarded the provider's times.
    path = paths['LQ3/F8;']
    text = path.read_text()
    anchor = '    const-string v0, "getPackageName(...)"'
    reads = ''
    for field, register in (('last_playback_position_millis', 17), ('duration_millis', 18)):
        reads += f'''    const-string v8, "{field}"
    invoke-virtual {{v0, v8}}, Landroid/content/ContentValues;->getAsLong(Ljava/lang/String;)Ljava/lang/Long;
    move-result-object v8
    invoke-static {{v8}}, Lcom/jeremykenedy/firetv/ui/FeaturedArtwork;->millis(Ljava/lang/Long;)I
    move-result v{register}
'''
    text = once(text, anchor, reads + anchor)
    path.write_text(once(text, '    const/16 v18, 0x0\n\n    const/16 v17, 0x0\n\n', ''))

    path = paths['LQ3/E7;']
    anchor = '    iget-object v11, v4, LQ3/k8;->a:Ljava/lang/String;'
    text = once(path.read_text(), anchor, '''    iget v11, v4, LQ3/k8;->g:I
    move/from16 v31, v11
    iget v11, v4, LQ3/k8;->h:I
    move/from16 v32, v11
''' + anchor)
    path.write_text(once(text, '    const/16 v31, 0x0\n\n    const/16 v32, 0x0\n\n', ''))


def patch_featured_artwork(paths, decoded):
    patch_playback(paths)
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
    # v2 holds the outside title size across the progress bar.
    method = once(method, '    const-string v16, "Continue"', '''    const/4 v1, 0x0
    iget v4, v7, LQ3/S8;->i:I
    iget v3, v7, LQ3/S8;->j:I
    invoke-static {v1, v4, v3}, Lcom/jeremykenedy/firetv/ui/FeaturedArtwork;->progress(Ljava/lang/String;II)Ljava/lang/String;
    move-result-object v16''')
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
                '''    move-result-object v1
    if-nez v66, :show_playback
    if-nez v65, :skip_playback
    :show_playback
    iget v2, v0, LQ3/S8;->i:I
    iget v3, v0, LQ3/S8;->j:I
    invoke-static {v1, v2, v3}, Lcom/jeremykenedy/firetv/ui/FeaturedArtwork;->progress(Ljava/lang/String;II)Ljava/lang/String;
    move-result-object v1
    :skip_playback''')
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
    callbacks = paths['LQ3/G;']
    text = callbacks.read_text()
    for state, result in (('h', 'q'), ('f', 'e')):
        anchor = f'    check-cast p1, LO2/{state};'
        drawable = ('    iget-object v1, v0, LY2/q;->a:Landroid/graphics/drawable/Drawable;'
                    if state == 'h' else '    const/4 v1, 0x0')
        text = once(text, anchor, anchor + f'''
    iget-object v0, p1, LO2/{state};->b:LY2/{result};
{drawable}
    iget-object v0, v0, LY2/{result};->b:LY2/j;
    iget-object v0, v0, LY2/j;->b:Ljava/lang/Object;
    invoke-static {{v0, v1}}, Lcom/jeremykenedy/firetv/ui/CardArtworkPreview;->loaded(Ljava/lang/Object;Landroid/graphics/drawable/Drawable;)V''')
    callbacks.write_text(text)
    destination = decoded / 'smali/com/jeremykenedy/firetv/ui'
    destination.mkdir(parents=True, exist_ok=True)
    shutil.copy(Path(__file__).resolve().parents[1] / 'app/smali/FeaturedArtworkTitle.smali', destination)
