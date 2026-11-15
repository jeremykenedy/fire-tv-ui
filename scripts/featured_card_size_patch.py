"""Size the existing channel-card renderer without changing widget layout."""
from pathlib import Path


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one featured card size anchor: ' + old[:100])
    return text.replace(old, new, 1)


def patch_featured_card_size(paths):
    renderer = paths['La/a;']
    text = renderer.read_text()
    start = text.index('.method public static final m(LQ3/S8;')
    end = text.index('.end method', start)
    method = text[start:end]
    anchor = '    const v3, -0x406a563\n\n    invoke-virtual {v5, v3}, LN/p;->X(I)LN/p;'
    method = once(method, anchor, anchor + '\n\n    invoke-static {}, Lcom/jeremykenedy/firetv/ui/FeaturedCardSizeRevision;->observe()V')
    method = once(method, '    :goto_15\n    sub-float v5, v13, v5',
                  '    :goto_15\n'
                  '    invoke-static {v13}, Lcom/jeremykenedy/firetv/ui/FeaturedCardSize;->height(F)F\n'
                  '    move-result v13\n'
                  '    sub-float v5, v13, v5')
    # The native width remember block also depends on the available artwork height.
    method = once(method, '    :goto_18\n    or-int/2addr v13, v14',
                  '    :goto_18\n    or-int/2addr v13, v14\n'
                  '    invoke-virtual {v8, v5}, LN/p;->c(F)Z\n'
                  '    move-result v14\n'
                  '    or-int/2addr v13, v14')
    method = once(method, '    iget v13, v14, LT0/e;->g:F',
                  '    iget v13, v14, LT0/e;->g:F\n'
                  '    invoke-static {v13}, Lcom/jeremykenedy/firetv/ui/FeaturedCardSize;->width(F)F\n'
                  '    move-result v13')
    renderer.write_text(text[:start] + method + text[end:])
    destination = renderer.parents[1] / 'com/jeremykenedy/firetv/ui/FeaturedCardSizeRevision.smali'
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text((Path(__file__).resolve().parents[1] / 'app/smali/FeaturedCardSizeRevision.smali').read_text())
    main = paths['Lcom/overdevs/at4k/MainActivity;']
    anchor = '    invoke-super {p0}, Landroid/app/Activity;->onResume()V'
    main.write_text(once(main.read_text(), anchor, anchor +
        '\n    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/FeaturedCardSizeRevision;->refresh(Landroid/content/Context;)V'))
