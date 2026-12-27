#!/usr/bin/env python3
"""Apply checked changes to the pinned launcher before packaging."""

import json
import hashlib
from pathlib import Path
from install_icons import icon_files
import re
import shutil
import xml.etree.ElementTree as ET

from icon_focus_patch import patch_icon_focus
from featured_card_size_patch import patch_featured_card_size
from widget_contrast_patch import patch_widget_contrast
from icon_pack_patch import patch_builtin_icon_packs
from launcher_grid_patch import patch_launcher_grid
from menu_motion_patch import patch_menu_motion
from tile_appearance_patch import patch_tile_appearance
from card_controls_patch import patch_card_controls
from featured_artwork_patch import patch_featured_artwork
from settings_focus_patch import patch_settings_focus, pin_settings_heading, patch_side_menu_colors, patch_settings_motion
from remote_buttons_patch import patch_remote_buttons
from mixed_home_patch import patch_mixed_home
from home_discovery_patch import patch_home_discovery

ROOT = Path(__file__).resolve().parents[1]
CONFIG = json.loads((ROOT / "build.json").read_text())
ANDROID = "{http://schemas.android.com/apk/res/android}"
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")


def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError(f"Expected one patch anchor, found {text.count(old)}: {old[:100]}")
    return text.replace(old, new, 1)


def patch_home_startup(class_paths):
    # The intro held Home at zero opacity for 780 + 400 ms. Finish it
    # immediately, preserving the final idle timestamp and screensaver logic.
    intro = class_paths['LQ3/B6;']
    text = replace_once(intro.read_text(), 'const-wide/16 v5, 0x30c', 'const-wide/16 v5, 0x0')
    intro.write_text(replace_once(text, 'const-wide/16 v4, 0x190', 'const-wide/16 v4, 0x0'))
    model = class_paths['LQ3/T3;']
    model.write_text(replace_once(model.read_text(), 'const v6, 0x3f59999a    # 0.85f',
                                 'const/high16 v6, 0x3f800000    # 1.0f'))

    # Let nonempty rows render while artwork loads. Leave the completion
    # flag alone for the code that saves app order and edits folders.
    rows = class_paths['LQ3/Q6;']
    rows.write_text(replace_once(rows.read_text(),
        '    if-nez v0, :cond_0\n\n    goto :goto_0\n\n    :cond_0\n'
        '    iget-object v0, p0, LQ3/Q6;->l:Ljava/util/List;',
        '    iget-object v0, p0, LQ3/Q6;->l:Ljava/util/List;'))


def patch_quick_panel(class_paths):
    # The original quick panel truncates Preferences and Accessibility in its three-column rows.
    shortcuts = class_paths['LQ3/M7;']
    text = replace_once(shortcuts.read_text(),
        '    const/16 v3, 0x104\n\n    int-to-float v3, v3\n\n'
        '    invoke-static {v0, v3}, Landroidx/compose/foundation/layout/d;->n(LZ/o;F)LZ/o;',
        '    invoke-static/range {p14 .. p14}, Lcom/jeremykenedy/firetv/ui/SystemSettings;->quickPanelWidth(Landroid/content/Context;)F\n'
        '    move-result v3\n\n'
        '    invoke-static {v0, v3}, Landroidx/compose/foundation/layout/d;->n(LZ/o;F)LZ/o;')

    # Tile captions have their own fixed width independent of the popup.
    text = replace_once(text,
        '    if-eqz v10, :cond_e\n\n'
        '    const/16 v9, 0x56\n\n    int-to-float v9, v9\n\n'
        '    move-object/from16 v18, v0\n\n    goto :goto_d\n\n'
        '    :cond_e\n    move-object/from16 v18, v0\n\n'
        '    const/16 v9, 0x34\n\n    int-to-float v0, v9\n\n'
        '    move v9, v0\n\n    :goto_d\n',
        '    move-object/from16 v18, v0\n'
        '    invoke-static {v10}, Lcom/jeremykenedy/firetv/ui/SystemSettings;->quickTileWidth(Z)F\n'
        '    move-result v9\n')

    start = text.index('.method public static final A(ILjava/lang/String;Le0/p;')
    end = text.index('.end method', start)
    tile = text[start:end]
    if tile.count('    const/16 v13, 0x34\n') != 2:
        raise ValueError('Unexpected quick panel icon sizes')
    tile = tile.replace('    const/16 v13, 0x34\n',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SystemSettings;->quickIconSize()I\n'
        '    move-result v13\n')
    shortcuts.write_text(text[:start] + tile + text[end:])

    rows = class_paths['LQ3/g7;']
    text = replace_once(rows.read_text(),
        '    const/16 v5, 0x14\n\n    int-to-float v5, v5',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SystemSettings;->quickPadding()I\n'
        '    move-result v5\n    int-to-float v5, v5')
    rows.write_text(replace_once(text,
        '    const/16 v7, 0xc\n\n    int-to-float v7, v7',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SystemSettings;->quickRowGap()I\n'
        '    move-result v7\n    int-to-float v7, v7'))


def patch_gradient_preview(action):
    text = replace_once(action.read_text(), '.implements Ln4/a;',
                        '.implements Ln4/a;\n.implements Ljava/lang/Runnable;')
    # The original picker checks availability before invoking the gradient selection callback.
    start = text.index('    :cond_19\n    iget-object v0, v1, LQ3/A2;->j:Ljava/lang/Object;')
    end = text.index('    :goto_15', start)
    apply = text[start:end].split('\n', 1)[1].replace(', v1, LQ3/A2;', ', p0, LQ3/A2;')
    text = text[:start] + '''    :cond_19
    iget-object v2, v1, LQ3/A2;->k:Ljava/lang/Object;
    check-cast v2, Ljava/lang/String;
    invoke-static {v2}, LQ3/x2;->c(Ljava/lang/String;)Ljava/util/List;
    move-result-object v3
    invoke-interface {v3}, Ljava/util/List;->size()I
    move-result v4
    new-array v5, v4, [I
    const/4 v6, 0x0
    :gradient_color
    if-ge v6, v4, :gradient_preview
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v7
    check-cast v7, Lg0/v;
    iget-wide v8, v7, Lg0/v;->a:J
    invoke-static {v8, v9}, Lg0/M;->C(J)I
    move-result v7
    aput v7, v5, v6
    add-int/lit8 v6, v6, 0x1
    goto :gradient_color

    :gradient_preview
    invoke-static {v2, v5, v1}, Lcom/jeremykenedy/firetv/ui/GradientPreview;->show(Ljava/lang/String;[ILjava/lang/Runnable;)V

''' + text[end:]
    action.write_text(text + '\n.method public run()V\n    .locals 3\n' + apply +
                      '    return-void\n.end method\n')


def patch_wallpaper_preview(class_paths):
    preview = 'Lcom/jeremykenedy/firetv/ui/WallpaperPreview;'
    labels = class_paths['LQ3/S;']
    text = labels.read_text()
    start = text.index('    :pswitch_3\n')
    end = text.index('    :pswitch_4\n', start)
    labels.write_text(text[:start] + replace_once(text[start:end], '"Apply"', '"Preview"') + text[end:])

    # Handle Down before the single-line editor consumes it. Next follows the dialog tab order.
    field = class_paths['LQ3/t5;']
    field.write_text(replace_once(field.read_text(),
        '    invoke-static {v2, v5}, Landroidx/compose/ui/input/key/a;->a(LZ/o;Ln4/c;)LZ/o;',
        '    invoke-static {v2, v5}, Landroidx/compose/ui/input/key/a;->b(LZ/o;Ln4/c;)LZ/o;\n'
        '    move-result-object v2\n'
        '    const-wide v5, 0xffeeeeeeL\n'
        '    invoke-static {v5, v6}, Lg0/M;->d(J)J\n'
        '    move-result-wide v5\n'
        '    const/high16 v7, 0x40800000\n'
        '    invoke-static {v7}, LC/e;->b(F)LC/d;\n'
        '    move-result-object v7\n'
        '    invoke-static {v2, v5, v6, v7}, Landroidx/compose/foundation/a;->b(LZ/o;JLg0/S;)LZ/o;'))
    keys = class_paths['LQ3/s5;']
    keys.write_text(replace_once(keys.read_text(),
        '    :cond_0\n    iget-object p1, p0, LQ3/s5;->h:Le0/g;\n\n'
        '    check-cast p1, Le0/j;\n\n    const/4 v0, 0x6',
        '    :cond_0\n    iget-object p1, p0, LQ3/s5;->h:Le0/g;\n\n'
        '    check-cast p1, Le0/j;\n\n    const/4 v0, 0x1'))

    button = class_paths['LQ3/o5;']
    button.write_text(replace_once(button.read_text(), '    new-instance v1, LQ3/y5;',
        '    iget-object v3, p0, LQ3/o5;->j:Ljava/lang/String;\n'
        f'    invoke-static {{v3}}, {preview}->accepts(Ljava/lang/String;)Z\n'
        '    move-result v0\n    if-nez v0, :preview_url\n'
        '    sget-object v0, Lb4/n;->a:Lb4/n;\n    return-object v0\n'
        '    :preview_url\n    new-instance v1, LQ3/y5;'))

    download = class_paths['LQ3/O8;']
    text = replace_once(download.read_text(),
        '    iget-object p1, p0, LQ3/O8;->m:Ljava/lang/String;',
        '    iget-object p1, p0, LQ3/O8;->m:Ljava/lang/String;\n'
        '    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;\n    move-result-object p1')
    start = text.index('    :cond_3\n    new-instance v0, Ljava/io/File;')
    end = text.index('    :goto_2\n', start)
    download.write_text(text[:start] +
        '    :cond_3\n    :try_stage\n'
        f'    invoke-static {{v2, p1}}, {preview}->stage(Landroid/content/Context;Landroid/graphics/Bitmap;)Landroid/net/Uri;\n'
        '    move-result-object p1\n    :stage_end\n'
        '    .catch Ljava/lang/Exception; {:try_stage .. :stage_end} :catch_0\n'
        '    return-object p1\n    :goto_1\n' + text[end:])

    blur = class_paths['LQ3/x5;']
    text = blur.read_text()
    start = text.index('    new-instance v1, Ljava/io/File;')
    end = text.index('    new-instance v2, Ljava/io/FileOutputStream;', start)
    blur.write_text(text[:start] +
        '    iget-object v1, p0, LQ3/x5;->m:Landroid/net/Uri;\n'
        f'    invoke-static {{v1}}, {preview}->blur(Landroid/net/Uri;)Ljava/io/File;\n'
        '    move-result-object v1\n' + text[end:])

    # Keep the original theme callbacks, but run them only after confirmation.
    action = class_paths['LQ3/y5;']
    text = replace_once(action.read_text(), '.implements Ln4/e;',
                        '.implements Ln4/e;\n.implements Ljava/util/function/Consumer;')
    start = text.index('    :goto_2\n')
    end = text.index('    :cond_5\n', start)
    apply = text[start + len('    :goto_2\n'):end]
    text = text[:start] + '    :goto_2\n' + text[end:]
    text = replace_once(text, '    iget-object p1, p0, LQ3/y5;->u:Ln4/a;',
        '    iget-object v0, p0, LQ3/y5;->k:Landroid/net/Uri;\n'
        f'    invoke-static {{v0, p0}}, {preview}->show(Landroid/net/Uri;Ljava/util/function/Consumer;)V\n'
        '    iget-object p1, p0, LQ3/y5;->u:Ln4/a;')
    action.write_text(text +
        '\n.method public accept(Ljava/lang/Object;)V\n    .locals 4\n'
        '    move-object v0, p1\n    check-cast v0, Landroid/net/Uri;\n' +
        apply + '    return-void\n.end method\n\n')


def patch_video_recovery(class_paths):
    video = class_paths['Lq0/c;']
    text = video.read_text()
    start = text.index('.method public static final e(Landroid/net/Uri;ILZ/o;LN/p;I)V')
    end = text.index('.end method', start)
    if 'WallpaperVideoListener;' in text[start:end]:
        raise ValueError('Custom video recovery was already patched')
    method = replace_once(text[start:end],
        '    invoke-virtual {v3}, LI1/o;->a()LI1/E;\n\n    move-result-object v3',
        '    invoke-virtual {v3}, LI1/o;->a()LI1/E;\n\n    move-result-object v3\n'
        '    new-instance v5, Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;\n'
        '    invoke-direct {v5, v2, p0}, Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;-><init>(Landroid/content/Context;Landroid/net/Uri;)V\n'
        '    iget-object v6, v3, LI1/E;->l:LE1/o;\n'
        '    invoke-virtual {v6, v5}, LE1/o;->a(Ljava/lang/Object;)V')
    video.write_text(text[:start] + method + text[end:])


def patch_status_bar_style(class_paths):
    settings = class_paths['LQ3/M7;']
    text = settings.read_text()
    start = text.index('    const-string v2, "StatusBar_Weather"')
    end = text.index('    invoke-virtual {v10}, LN/p;->t()LN/o0;', start)
    weather = replace_once(text[start:end], '    const/4 v8, 0x0',
        '    new-instance v8, Lcom/jeremykenedy/firetv/ui/CardFocusAction;\n'
        '    const-string v9, "StatusBar_Style"\n'
        '    invoke-direct {v8, v13, v9}, Lcom/jeremykenedy/firetv/ui/CardFocusAction;-><init>(Ljava/util/Map;Ljava/lang/String;)V\n'
        '    const/4 v9, 0x0')
    anchor = '    invoke-static/range {v0 .. v12}, LA3/a;->A(Ljava/lang/String;ZZZLe0/p;Ln4/a;Ln4/a;Ln4/a;Ln4/a;Ln4/c;LN/p;II)V'
    weather = replace_once(weather, anchor, anchor + '\n'
        '    move-object/from16 v0, p1\n'
        '    invoke-static {v13, v10, v0}, Lcom/jeremykenedy/firetv/ui/StatusBarStyleRow;->draw(Ljava/util/Map;LN/p;Ln4/a;)V')
    settings.write_text(text[:start] + weather + text[end:])


def patch_app_discovery(text):
    # Keep the waiting panel separate from the editor's remembered choices and focus.
    entry = ('    move/from16 v6, p29\n\n    move-object/from16 v5, p51\n\n'
             '    move-object/from16 v7, p54\n\n'
             '    invoke-static/range {v5 .. v11}, LA3/a;->k(Ljava/util/List;ZLjava/util/Map;Ln4/c;Ln4/a;LN/p;I)V')
    return replace_once(text, entry,
        '    invoke-interface/range {p51 .. p51}, Ljava/util/List;->isEmpty()Z\n'
        '    move-result v6\n'
        '    add-int/lit16 v6, v6, 0x4a51\n'
        '    invoke-virtual {v10, v6}, LN/p;->V(I)V\n' + entry +
        '\n    invoke-virtual {v10}, LN/p;->s()V')


def patch_app_manager(text):
    # Give Icon and Settings room at large text sizes. The first two headers share a width.
    start = text.index('.method public static final k(Ljava/util/List;ZLjava/util/Map;')
    end = text.index('.end method', start)
    header = text[start:end]
    for old, new in ((120, 96), (50, 80), (100, 128)):
        width = f'    const/16 v5, {old:#x}\n\n    int-to-float v5, v5'
        header = replace_once(header, width, width.replace(f'{old:#x}', f'{new:#x}'))
    # Leave room above the first focused row for the Apps heading at 200% text.
    header = replace_once(header,
        '    invoke-static {v3, v7}, Landroidx/compose/foundation/layout/a;->i(LZ/o;F)LZ/o;',
        '    const/high16 v10, 0x41800000\n'
        '    invoke-static {v3, v7, v10}, Landroidx/compose/foundation/layout/a;->j(LZ/o;FF)LZ/o;')
    header = replace_once(header, '    const/16 v10, 0x18\n\n    int-to-float v10, v10',
                          '    const/16 v10, 0xc\n\n    int-to-float v10, v10')
    # The optional diamond shares the Icon width. Reserve space only when it is shown.
    diamond = '    const-string v5, "\\u25c6"\n\n    goto :goto_11\n\n    :cond_24\n    const-string v5, ""'
    header = replace_once(header, diamond,
        '    const-string v5, "\\u25c6"\n'
        '    const/16 v1, 0x30\n'
        '    int-to-float v1, v1\n'
        '    goto :goto_11\n\n    :cond_24\n    const-string v5, ""\n'
        '    const/4 v1, 0x0')
    text = text[:start] + header + text[end:]
    # Let the Pick label grow past its normal 32 dp height.
    height = ('    const/16 v9, 0x20\n\n    int-to-float v9, v9\n\n'
              '    invoke-static {v0, v9}, Landroidx/compose/foundation/layout/d;->g(LZ/o;F)LZ/o;')
    text = replace_once(text, height,
        '    const/16 v9, 0x20\n\n    int-to-float v9, v9\n\n'
        '    const/high16 v15, 0x7fc00000\n'
        '    invoke-static {v0, v9, v15}, Landroidx/compose/foundation/layout/d;->h(LZ/o;FF)LZ/o;')
    # Treat the checkmark as a 20 dp icon inside the 32 dp box, using LocalDensity.toSp.
    mark = ('    sget-wide v11, Lg0/v;->f:J\n\n'
            '    const/16 v0, 0x14\n\n    invoke-static {v0}, Lq0/c;->E(I)J\n\n'
            '    move-result-wide v0\n\n    sget-object v15, LM0/t;->q:LM0/t;\n\n'
            '    const/16 v26, 0x0\n\n    const v28, 0x30d86\n\n    const-string v9, "\\u2713"')
    text = replace_once(text, mark,
        '    sget-object v0, Lz0/h0;->f:LN/S0;\n'
        '    invoke-virtual {v12, v0}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n'
        '    move-result-object v0\n'
        '    check-cast v0, LT0/b;\n'
        '    const/high16 v1, 0x41a00000\n'
        '    invoke-interface {v0, v1}, LT0/b;->K(F)J\n'
        '    move-result-wide v0\n'
        '    sget-wide v11, Lg0/v;->f:J\n'
        '    sget-object v15, LM0/t;->q:LM0/t;\n'
        '    const/16 v26, 0x0\n'
        '    const v28, 0x30186\n'
        '    const-string v9, "\\u2713"')
    # Override the inherited line height too, or the baseline still drops out of the box.
    baseline = '    const v30, 0x1ffd2\n\n    move-wide/from16 v31, v0'
    text = replace_once(text, baseline,
        '    const v30, 0x1fbd2\n'
        '    move-wide/from16 v20, v0\n'
        '    move-wide/from16 v31, v0')
    # Remember the same focus listener as the checkboxes and match the settings row highlight.
    save = ('    const-wide v4, 0xff4caf50L\n\n    invoke-static {v4, v5}, Lg0/M;->d(J)J\n\n'
            '    move-result-wide v4\n\n    sget-wide v6, Lg0/v;->f:J')
    text = replace_once(text, save,
        '    const v4, 0x4a5110\n'
        '    invoke-virtual {v11, v4}, LN/p;->V(I)V\n'
        '    invoke-virtual {v11}, LN/p;->K()Ljava/lang/Object;\n'
        '    move-result-object v4\n'
        '    sget-object v5, LN/l;->a:LN/T;\n'
        '    if-ne v4, v5, :save_listener\n'
        '    sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n'
        '    sget-object v6, LN/T;->l:LN/T;\n'
        '    invoke-static {v5, v6}, LN/d;->M(Ljava/lang/Object;LN/I0;)LN/g0;\n'
        '    move-result-object v5\n'
        '    new-instance v4, LQ3/G;\n'
        '    const/4 v6, 0x5\n'
        '    invoke-direct {v4, v5, v6}, LQ3/G;-><init>(LN/Z;I)V\n'
        '    invoke-virtual {v11, v4}, LN/p;->f0(Ljava/lang/Object;)V\n'
        '    :save_listener\n'
        '    check-cast v4, LQ3/G;\n'
        '    invoke-virtual {v11, v12}, LN/p;->p(Z)V\n'
        '    invoke-static {v3, v4}, Landroidx/compose/ui/focus/a;->c(LZ/o;Ln4/c;)LZ/o;\n'
        '    move-result-object v3\n'
        '    iget-object v4, v4, LQ3/G;->h:LN/Z;\n'
        '    invoke-interface {v4}, LN/R0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v4\n'
        '    check-cast v4, Ljava/lang/Boolean;\n'
        '    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z\n'
        '    move-result v4\n'
        '    if-eqz v4, :save_idle\n'
        '    sget-wide v4, Lg0/v;->f:J\n'
        '    sget-wide v6, Lg0/v;->b:J\n'
        '    goto :save_colors\n'
        '    :save_idle\n' + save.replace('0xff4caf50L', '0xff236738L') + '\n'
        '    :save_colors')
    # Home also requests focus when the first app arrives. Leave it with the open editor.
    request = '    new-instance v0, LQ3/h1;'
    text = replace_once(text, request,
        '    if-eqz v10, :tile_focus_ready\n'
        '    move-object/from16 v0, p23\n'
        '    instance-of v0, v0, Lcom/jeremykenedy/firetv/ui/MainActivity;\n'
        '    if-eqz v0, :tile_focus_ready\n'
        '    move-object/from16 v0, p23\n'
        '    check-cast v0, Lcom/jeremykenedy/firetv/ui/MainActivity;\n'
        '    iget-object v0, v0, Lcom/jeremykenedy/firetv/ui/MainActivity;->A:LQ3/T3;\n'
        '    if-eqz v0, :tile_focus_ready\n'
        '    iget-object v0, v0, LQ3/T3;->J0:LN/g0;\n'
        '    invoke-virtual {v0}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v0\n'
        '    check-cast v0, Ljava/lang/Boolean;\n'
        '    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z\n'
        '    move-result v0\n'
        '    if-nez v0, :skip_tile_focus\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->keepStartupFocus()Z\n'
        '    move-result v0\n'
        '    if-eqz v0, :tile_focus_ready\n'
        '    :skip_tile_focus\n'
        '    const/4 v10, 0x0\n'
        '    :tile_focus_ready\n' + request)
    # Keep the panel compact until discovery supplies the rows.
    height = ('    invoke-static {v8, v7}, Landroidx/compose/foundation/layout/d;->b(LZ/o;F)LZ/o;\n\n'
              '    move-result-object v7\n\n    sget-object v8, LZ/b;->k:LZ/g;')
    text = replace_once(text, height,
        '    invoke-interface/range {p0 .. p0}, Ljava/util/List;->isEmpty()Z\n'
        '    move-result v63\n'
        '    if-eqz v63, :apps_full_height\n'
        '    move-object v7, v8\n'
        '    goto :apps_align\n'
        '    :apps_full_height\n'
        '    const v7, 0x3f666666    # 0.9f\n' + height.replace('    sget-object', '    :apps_align\n    sget-object'))
    body = ('    move-wide v5, v7\n\n    move-object v7, v11\n\n'
            '    move-object/from16 v11, v23\n\n    const/high16 v8, 0x3f800000    # 1.0f')
    # Read the completion flag from the same launcher state as the dismiss callback.
    return replace_once(text, body,
        '    invoke-interface/range {p0 .. p0}, Ljava/util/List;->isEmpty()Z\n'
        '    move-result v5\n'
        '    if-eqz v5, :apps_editor\n'
        '    move-object/from16 v5, p4\n'
        '    check-cast v5, LQ3/S3;\n'
        '    iget-object v5, v5, LQ3/S3;->h:LQ3/T3;\n'
        '    iget-object v5, v5, LQ3/T3;->c:LN/g0;\n'
        '    invoke-virtual {v5}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v5\n'
        '    check-cast v5, Ljava/lang/Boolean;\n'
        '    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z\n'
        '    move-result v5\n'
        '    if-nez v5, :apps_empty\n'
        '    const-string v5, "Finding installed apps... Press Back to cancel."\n'
        '    goto :apps_message\n'
        '    :apps_empty\n'
        '    const-string v5, "No apps found. Press Back to return to settings."\n'
        '    :apps_message\n'
        '    const/16 v9, 0x14\n'
        '    invoke-static {v9}, Lq0/c;->E(I)J\n'
        '    move-result-wide v9\n'
        '    const/4 v11, 0x0\n'
        '    const v26, 0x1fff0\n'
        '    invoke-static/range {v5 .. v26}, LK/L0;->b(Ljava/lang/String;LZ/o;JJLM0/t;LM0/i;JLS0/i;JIZIILH0/I;LN/p;III)V\n'
        '    move-object/from16 v11, v23\n'
        '    invoke-virtual {v11}, LN/p;->r()V\n'
        '    invoke-virtual {v11}, LN/p;->r()V\n'
        '    move-object/from16 v14, p0\n'
        '    move-object/from16 v15, p3\n'
        '    goto/16 :goto_30\n'
        '    :apps_editor\n' + body)


def patch_welcome(text):
    # Give enlarged text a wider card without reducing the system font scale.
    text = replace_once(text, '    const/16 v0, 0x208\n\n    int-to-float v0, v0',
        '    sget-object v0, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->a:LN/y;\n'
        '    invoke-virtual {v7, v0}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n'
        '    move-result-object v0\n'
        '    check-cast v0, Landroid/content/res/Configuration;\n'
        '    iget v0, v0, Landroid/content/res/Configuration;->fontScale:F\n'
        '    const/high16 v5, 0x3f800000\n'
        '    cmpl-float v0, v0, v5\n'
        '    if-lez v0, :welcome_normal\n'
        '    const/16 v0, 0x340\n'
        '    goto :welcome_width\n'
        '    :welcome_normal\n'
        '    const/16 v0, 0x208\n'
        '    :welcome_width\n'
        '    int-to-float v0, v0')
    text = replace_once(text, '    const/16 v5, 0x1a\n\n    int-to-float v5, v5',
                        '    const/16 v5, 0x14\n\n    int-to-float v5, v5')
    text = replace_once(text, '    const/16 v5, 0x10\n\n    int-to-float v8, v5',
                        '    const/16 v5, 0x8\n\n    int-to-float v8, v5')
    # Highlight whichever choice has focus, with the same treatment for both answers.
    text = replace_once(text, 'const-wide v19, 0xff4caf50L', 'const-wide v19, 0xff1565c0L')
    text = replace_once(text, 'const-wide v4, 0xff757575L', 'const-wide v4, 0xff1565c0L')
    text = replace_once(text, 'const v9, 0x3f4ccccd    # 0.8f',
                        'sget-wide v6, Lg0/v;->f:J\n    const v9, 0x3e19999a    # 0.15f')
    return replace_once(text,
        r'Welcome to Fire TV UI, when and IF enabled from settings, uses the AccessibilityService API to detect hardware button presses. This allows the launcher to intercept remote button actions for custom features.\n\nNo data is collected, stored, or shared. All processing happens on device only.\n\nDo you agree?',
        r'If you enable it in Settings, Fire TV UI uses the AccessibilityService API to detect and intercept remote button presses for custom actions.\nAll processing happens on this TV. No data is collected, stored, or shared.\nDo you agree?')


def patch_hidden_card_widget_row(text):
    gate = ('    iget-object v6, v4, LQ3/T5;->R:LN/R0;\n\n'
            '    if-eqz v2, :cond_1f\n\n'
            '    if-eqz v39, :cond_1e\n\n'
            '    goto :goto_f\n\n'
            '    :cond_1e\n')
    return replace_once(text, gate, gate.replace(
            '    if-eqz v2, :cond_1f\n\n    if-eqz v39, :cond_1e',
            '    if-nez v2, :check_remaining_widgets\n'
            '    invoke-virtual {v1}, LQ3/T3;->b()Ljava/util/List;\n'
            '    move-result-object v2\n'
            '    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z\n'
            '    move-result v2\n'
            '    if-eqz v2, :cond_1f\n'
            '    :check_remaining_widgets\n'
            '    invoke-virtual {v1}, LQ3/T3;->j()Z\n\n'
            '    move-result v2\n\n'
            '    if-nez v2, :cond_1f\n\n'
            '    if-eqz v39, :cond_1e'))


def patch_hidden_card_spacing(text):
    mini = ('    :cond_36\n'
            '    const v0, -0x2b40f54a\n\n'
            '    invoke-virtual {v7, v0}, LN/p;->V(I)V\n\n'
            '    const/16 v0, 0x15e')
    text = replace_once(text, mini, mini.replace('0x15e', '0x32'))
    bottom = ('    invoke-virtual/range {v42 .. v42}, LQ3/T3;->q()Z\n\n'
              '    move-result v0\n\n'
              '    if-eqz v0, :cond_39\n\n'
              '    invoke-virtual/range {v42 .. v42}, LQ3/T3;->m()Z\n\n'
              '    move-result v0\n\n'
              '    if-eqz v0, :cond_39\n\n'
              '    if-nez v39, :cond_39\n\n')
    return replace_once(text, bottom, bottom +
            '    goto :cond_39\n\n')


def patch_widget_focus(text):
    for register, label in (('v3', ':cond_40'), ('v2', ':cond_67')):
        hidden = (f'    invoke-virtual {{v0}}, LQ3/T3;->m()Z\n\n'
                  f'    move-result {register}\n\n'
                  f'    if-nez {register}, {label}\n\n')
        widgets = (f'    invoke-virtual {{v0}}, LQ3/T3;->j()Z\n\n'
                   f'    move-result {register}\n\n'
                   f'    if-eqz {register}, {label}\n')
        text = replace_once(text, hidden + widgets, widgets)
    return text


def java_hash(value):
    result = 0
    for character in value:
        result = (31 * result + ord(character)) & 0xffffffff
    return result if result < 0x80000000 else result - 0x100000000


def classes(decoded):
    result = {}
    for path in (decoded / "smali").rglob("*.smali"):
        text = path.read_text()
        name = re.search(r"^\.class[^\n]*? (L[^;]+;)$", text, re.M).group(1)
        if name in result:
            raise ValueError(f"Duplicate class: {name}")
        result[name] = path
    return result


def replace_method(text, signature, replacement):
    pattern = re.compile(r"^" + re.escape(signature) + r"\n.*?^\.end method", re.M | re.S)
    text, count = pattern.subn(lambda _: replacement.rstrip(), text)
    if count != 1:
        raise ValueError(f"Expected one method: {signature}")
    return text


def patch_home_widgets(paths):
    # Append after Year Progress so saved widget names and existing ordinal dispatch stay intact.
    widgets = [('NowPlaying', 'Now Playing'), ('Countdown', 'Countdown'), ('WorldClock', 'World Clock'),
               ('PhotoFrame', 'Photo Frame'),
               ('TvAudio', 'TV and Audio'),
               ('Network', 'Network Status'),
               ('QuickActions', 'Quick Actions'),
               ('SunMoon', 'Sun and Moon'),
               ('Horoscope', 'Daily Horoscope'),
               ('Notes', 'Notes and Lists'),
               ('Inspiration', 'Daily Inspiration'),
               ('Hourly', 'Hourly Forecast'),
               ('Agenda', 'Calendar Agenda'),
               ('AirQuality', 'Air Quality and UV'),
               ('Trivia', 'Trivia'),
               ('Radar', 'Weather Radar'),
               ('Scoreboard', 'Sports Scoreboard'),
               ('Astronomy', 'Daily Astronomy'),
               ('History', 'On This Day'),
               ('DailyWord', 'Word of the Day'),
               ('WhatToWatch', 'What to Watch'),
               ('DailyArt', 'Daily Art'),
               ('Tonight', 'Tonight watchlist'),
               ('Slideshow', 'Household slideshow'),
               ('Reminders', 'Household reminders'),
               ('Recipe', 'Recipe of the Day'),
               ('DailyPuzzle', 'Daily puzzle'),
               ('BreathingBreak', 'Breathing break'),
               ('Ambient', 'Ambient audio'),
               ('CustomFeed', 'Custom feed'),
               ('PlexRecent', 'Plex recent additions'),
               ('LiveFavorites', 'Live TV favorites'),
               ('NatureCam', 'Nature webcams'),
               ('Deliveries', 'Package tracking'),
               ('Commute', 'Commute and transit'),
               ('ReleaseDates', 'Movie and game releases'),
               ('ServerStatus', 'Home server'),
               ('FavoriteTitles', 'Favorite titles'),
               ('LocalEvents', 'Local events'),
               ('SharedTitles', 'Shared titles'),
               ('SmartLights', 'Smart-home favorites'),
               ('MusicVisualizer', 'Music visualizer'),
               ('DailyComic', 'Daily comic')]
    types = paths['LQ3/b9;']
    last = 21 + len(widgets)
    text = replace_once(types.read_text(), '    .locals 23', f'    .locals {last + 3}')
    init = [f'    move-object/16 v{last+1}, v1', f'    move-object/16 v{last+2}, v2']
    dispatch = [
        '    invoke-static/range {p0 .. p0}, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->needsLocation(LQ3/Z8;)Z',
        '    move-result v6',
        '    if-nez v6, :home_widget',
        '    sget-object v6, LQ3/b9;->t:LQ3/b9;', '    if-eq v5, v6, :home_widget']
    for ordinal, (key, label) in enumerate(widgets, 21):
        field = key[0].lower() + key[1:] + ':LQ3/b9;'
        anchor = '.field public static final synthetic x:'
        text = replace_once(text, anchor, f'.field public static final enum {field}\n\n' + anchor)
        init.extend(['    new-instance v0, LQ3/b9;', f'    const-string v1, "{key}"',
            f'    const/16 v2, {ordinal}',
            '    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V',
            f'    sput-object v0, LQ3/b9;->{field}', f'    move-object/16 v{ordinal+1}, v0'])
        dispatch.extend([f'    sget-object v6, LQ3/b9;->{field}', '    if-eq v5, v6, :home_widget'])
    init.extend([f'    move-object/from16 v1, v{last+1}', f'    move-object/from16 v2, v{last+2}',
        f'    filled-new-array/range {{v1 .. v{last}}}, [LQ3/b9;'])
    types.write_text(replace_once(text, '    filled-new-array/range {v1 .. v21}, [LQ3/b9;', '\n'.join(init)))

    renderer = paths['LQ3/ya;']
    text = renderer.read_text()
    for name in ['K(LQ3/b9;)Ljava/lang/Integer;', 'L(LQ3/b9;)Ljava/lang/String;']:
        start = text.index('.method public static final ' + name)
        end = text.index('.end method', start)
        switches = ['        :pswitch_0']
        results = []
        for key, label in widgets:
            switches.append('        :widget_' + key)
            result = 'const/4 p0, 0x0' if name.startswith('K') else f'const-string p0, "{label}"'
            results.extend(['    :widget_' + key, '    ' + result, '    return-object p0'])
        method = replace_once(text[start:end], '        :pswitch_0\n    .end packed-switch',
            '\n'.join(switches) + '\n    .end packed-switch')
        text = text[:start] + method + '\n'.join(results) + '\n' + text[end:]
    marker = '    sget-object v6, LQ3/b9;->g:LQ3/b9;\n\n    if-ne v5, v6, :cond_3a'
    text = replace_once(text, marker, '\n'.join(dispatch) + """
    goto :original_widget
    :home_widget
    invoke-static {v7, v1, v2}, Landroidx/compose/foundation/d;->b(LZ/o;Lw/j;I)LZ/o;
    move-result-object v7
    invoke-static {v4}, LQ3/ya;->A(LN/Z;)Z
    move-result v2
    if-eqz v2, :draw_home_widget
    const/high16 v2, 0x41200000
    invoke-static {v2}, LC/e;->b(F)LC/d;
    move-result-object v2
    invoke-static {}, Lg0/M;->t()J
    move-result-wide v3
    const/high16 v5, 0x40400000
    invoke-static {v7, v5, v3, v4, v2}, Lm1/b;->e(LZ/o;FJLC/d;)LZ/o;
    move-result-object v7

    :draw_home_widget
    move-object/from16 v6, p0
    invoke-static {v7, v10, v12, v6}, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->draw(LZ/o;Ln4/a;LN/p;LQ3/Z8;)V
    goto/16 :finish_widget

    :original_widget
""" + marker)
    end = '    invoke-virtual {v12}, LN/p;->s()V\n\n    invoke-virtual {v12}, LN/p;->t()LN/o0;\n\n    move-result-object v1\n\n    if-eqz v1, :cond_9a'
    renderer.write_text(replace_once(text, end, '    :finish_widget\n' + end))


def manager_back(field, action, otherwise):
    # The pinned launcher has separate dismissal callbacks for each manager.
    return (
        f'    iget-object v2, v0, LQ3/T3;->{field}:LN/g0;\n'
        '    invoke-virtual {v2}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v2\n'
        '    check-cast v2, Ljava/lang/Boolean;\n'
        '    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z\n'
        '    move-result v2\n'
        f'    if-eqz v2, :{otherwise}\n'
        '    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I\n'
        '    move-result v2\n'
        '    const/4 v1, 0x1\n'
        '    if-ne v2, v1, :settings_key_consumed\n'
        '    new-instance v2, LQ3/S3;\n'
        f'    const/4 v1, 0x{action}\n'
        '    invoke-direct {v2, v0, v1}, LQ3/S3;-><init>(LQ3/T3;I)V\n'
        '    invoke-virtual {v2}, LQ3/S3;->a()Ljava/lang/Object;\n'
        '    goto :settings_key_consumed\n')


def launcher_history(folder, version):
    current = tuple(map(int, version.split('.')))
    notes = {}
    for path in folder.glob('v*.md'):
        if not re.fullmatch(r'v\d+\.\d+\.\d+', path.stem):
            continue
        number = tuple(map(int, path.stem[1:].split('.')))
        if not (1, 162, 0) < number <= current:
            continue
        parts = path.read_text(encoding='utf-8').strip().split('\n## ')
        summary = parts[0].split('\n', 1)[-1].strip()
        changes = []
        for section in parts[1:]:
            heading, _, body = section.partition('\n')
            if heading in ('Breaking changes', 'Major changes', 'Minor changes and fixes'):
                if body.strip() and not body.strip().startswith('None.'):
                    changes.append(body.strip())
        if not summary or not changes:
            raise ValueError(f'Missing release summary or changes in {path.name}')
        def plain(text):
            return re.sub(r'\[([^]]+)\]\([^)]+\)', r'\1', text).replace('**', '').replace(chr(96), '')
        notes[number] = dict(version=path.stem[1:], summary=plain(summary), changes=plain('\n\n'.join(changes)))
    if current not in notes:
        raise ValueError(f'Missing notes for {version}')
    return [notes[key] for key in sorted(notes, reverse=True)]


def patch(decoded):
    class_paths = classes(decoded)
    menu_rows = class_paths['LA3/a;']
    menu_rows.write_text(replace_once(menu_rows.read_text(),
        '    const/16 v8, 0x2c\n\n    int-to-float v8, v8\n\n'
        '    invoke-static {v0, v8}, Landroidx/compose/foundation/layout/d;->g(LZ/o;F)LZ/o;',
        '    const/16 v8, 0x2c\n\n    int-to-float v8, v8\n\n'
        '    const/high16 v11, 0x7fc00000\n\n'
        '    invoke-static {v0, v8, v11}, Landroidx/compose/foundation/layout/d;->h(LZ/o;FF)LZ/o;'))
    patch_settings_focus(class_paths)
    patch_side_menu_colors(class_paths)
    patch_settings_motion(class_paths)
    patch_icon_focus(class_paths)
    patch_featured_card_size(class_paths)
    patch_widget_contrast(class_paths)
    patch_home_widgets(class_paths)
    patch_builtin_icon_packs(class_paths)

    patch_home_startup(class_paths)
    patch_launcher_grid(class_paths)
    patch_tile_appearance(class_paths)
    patch_home_discovery(class_paths)
    # The composer has resolved actual artwork for a visible tile.
    tile = class_paths['LA3/a;']
    icon = '    :cond_c8\n    if-eqz v0, :cond_ca\n'
    tile.write_text(replace_once(tile.read_text(), icon, icon +
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeLoading;->ready()V\n'))

    dismiss = class_paths['LQ3/S3;']
    dismiss_text = dismiss.read_text()
    dismiss_anchor = ('    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n\n'
        '    iget-object v1, v1, LQ3/T3;->K0:LN/g0;\n\n'
        '    invoke-virtual {v1, v2}, LN/g0;->setValue(Ljava/lang/Object;)V')
    dismiss.write_text(replace_once(dismiss_text, dismiss_anchor, dismiss_anchor +
        '\n    invoke-static {}, Lcom/jeremykenedy/firetv/ui/ChannelCardsFocus;->restore()V'))
    main = class_paths["Lcom/overdevs/at4k/MainActivity;"]
    text = main.read_text()
    text += (
        '\n.method protected attachBaseContext(Landroid/content/Context;)V\n'
        '    .locals 0\n'
        '    invoke-super {p0, p1}, Lc/k;->attachBaseContext(Landroid/content/Context;)V\n'
        '    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/CardActivity;'
        '->applyTextSize(Landroid/app/Activity;Landroid/content/Context;)V\n'
        '    return-void\n'
        '.end method\n')
    text = replace_once(text,
        '    :goto_3\n    if-nez v4, :cond_9',
        '    :goto_3\n'
        '    invoke-static {p0, v4}, Lcom/jeremykenedy/firetv/ui/ListingsPermission;->shouldRequest(Landroid/app/Activity;Z)Z\n'
        '    move-result v5\n'
        '    if-eqz v5, :cond_9')
    text = replace_once(text,
        '    const-string v0, "event"\n\n'
        '    invoke-static {p1, v0}, Lo4/j;->e(Ljava/lang/Object;Ljava/lang/String;)V',
        '    const-string v0, "event"\n\n'
        '    invoke-static {p1, v0}, Lo4/j;->e(Ljava/lang/Object;Ljava/lang/String;)V\n\n'
        '    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/WallpaperIdle;->key(Landroid/app/Activity;Landroid/view/KeyEvent;)Z\n'
        '    move-result v0\n    if-eqz v0, :wallpaper_awake\n    return v0\n    :wallpaper_awake\n'
        '    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I\n'
        '    move-result v1\n'
        # The waiting panel has no focusable rows. Keep D-pad presses off the menu behind it.
        '    const/16 v2, 0x42\n'
        '    if-eq v1, v2, :apps_check_input\n'
        '    const/16 v2, 0x13\n'
        '    if-lt v1, v2, :settings_other_key\n'
        '    const/16 v2, 0x17\n'
        '    if-gt v1, v2, :settings_other_key\n'
        '    :apps_check_input\n'
        '    iget-object v0, p0, Lcom/overdevs/at4k/MainActivity;->A:LQ3/T3;\n'
        '    if-eqz v0, :settings_key_done\n'
        '    iget-object v2, v0, LQ3/T3;->J0:LN/g0;\n'
        '    invoke-virtual {v2}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v2\n'
        '    check-cast v2, Ljava/lang/Boolean;\n'
        '    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z\n'
        '    move-result v2\n'
        '    if-eqz v2, :settings_key_done\n'
        '    invoke-virtual {v0}, LQ3/T3;->a()Ljava/util/List;\n'
        '    move-result-object v2\n'
        '    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z\n'
        '    move-result v2\n'
        '    if-eqz v2, :settings_key_done\n'
        '    const/4 v0, 0x1\n'
        '    return v0\n'
        '    :settings_other_key\n'
        '    const/4 v2, 0x4\n'
        '    if-eq v1, v2, :settings_dismiss_key\n'
        '    const/16 v2, 0x52\n'
        '    if-ne v1, v2, :settings_key_done\n'
        '    :settings_dismiss_key\n'
        '    iget-object v0, p0, Lcom/overdevs/at4k/MainActivity;->A:LQ3/T3;\n'
        '    if-eqz v0, :settings_key_done\n'
        '    const/4 v2, 0x4\n'
        '    if-ne v1, v2, :settings_modal_checked\n'
        + manager_back('K0', 7, 'settings_check_apps')
        + '    :settings_check_apps\n'
        + manager_back('J0', 6, 'settings_modal_checked')
        + '    :settings_modal_checked\n'
        '    iget-object v2, v0, LQ3/T3;->m0:LN/g0;\n'
        '    invoke-virtual {v2}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v2\n'
        '    check-cast v2, Ljava/lang/Boolean;\n'
        '    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z\n'
        '    move-result v2\n'
        '    if-eqz v2, :settings_key_done\n'
        '    const/4 v2, 0x4\n'
        '    if-ne v1, v2, :settings_close_panel\n'
        '    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I\n'
        '    move-result v1\n'
        '    invoke-virtual {p1}, Landroid/view/KeyEvent;->getRepeatCount()I\n'
        '    move-result v2\n'
        '    invoke-static {v1, v2}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->consumeSubmenuBack(II)Z\n'
        '    move-result v2\n'
        '    if-nez v2, :settings_key_consumed\n'
        '    const/4 v1, 0x4\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->inSubmenu()Z\n'
        '    move-result v2\n'
        '    if-nez v2, :settings_key_done\n'
        '    :settings_close_panel\n'
        '    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I\n'
        '    move-result v2\n'
        '    const/4 v1, 0x1\n'
        '    if-ne v2, v1, :settings_key_consumed\n'
        '    invoke-virtual {v0}, LQ3/T3;->u()Ljava/lang/String;\n'
        '    move-result-object v2\n'
        '    if-nez v2, :settings_submenu_close\n'
        '    iget-object v2, v0, LQ3/T3;->m0:LN/g0;\n'
        '    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n'
        '    invoke-virtual {v2, v1}, LN/g0;->setValue(Ljava/lang/Object;)V\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;->restore()Z\n'
        '    :settings_submenu_close\n'
        '    const/4 v1, 0x0\n'
        '    invoke-virtual {v0, v1}, LQ3/T3;->T(Ljava/lang/String;)V\n'
        '    :settings_key_consumed\n'
        '    const/4 v1, 0x1\n'
        '    return v1\n'
        '    :settings_key_done\n'
        '    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I\n'
        '    move-result v0\n'
        '    if-nez v0, :settings_navigation_done\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->navigation()V\n'
        '    const/16 v2, 0x13\n'
        '    if-lt v1, v2, :settings_navigation_done\n'
        '    const/16 v2, 0x16\n'
        '    if-gt v1, v2, :settings_navigation_done\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->direction()V\n'
        '    :settings_navigation_done')
    text = replace_once(text,
        '    const-string v5, "is_premium"\n\n'
        '    invoke-interface {p1, v5, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z\n\n'
        '    move-result p1', '    const/4 p1, 0x1')
    text = replace_once(text,
        '    invoke-super {p0, p1}, Lc/k;->onCreate(Landroid/os/Bundle;)V',
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeRecovery;->started(Landroid/app/Activity;)V\n'
        '    invoke-super {p0, p1}, Lc/k;->onCreate(Landroid/os/Bundle;)V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeRecovery;->redirect(Landroid/app/Activity;)Z\n'
        '    move-result v1\n    if-eqz v1, :home_startup_normal\n    return-void\n    :home_startup_normal\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeTasks;->created(Landroid/app/Activity;)V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeDiscovery;->start(Landroid/app/Activity;)V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/DeviceSettings;->initialize(Landroid/content/Context;)V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->initialize(Landroid/content/Context;)V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->created(Landroid/app/Activity;)V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeLoading;->begin(Landroid/app/Activity;)V')
    home_signature = '.method public final onNewIntent(Landroid/content/Intent;)V'
    home_pattern = re.compile(r'^' + re.escape(home_signature) + r'\n.*?^\.end method', re.M | re.S)
    home = home_pattern.search(text).group(0)
    # Ordinary Home delivery keeps the existing scene. Only a focused popup needs the legacy reset.
    home = replace_once(home, '    :cond_2\n    return-void',
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomePresentation;->closeTransientWindow(Landroid/app/Activity;)V\n\n'
        '    :cond_2\n    return-void')
    text = replace_method(text, home_signature, home)
    counter_start = text.index('    const-string v5, "app_launch_count"')
    counter_end = text.index('    new-instance v4, Lcom/overdevs/at4k/PackageChangedReceiver;', counter_start)
    text = text[:counter_start] + text[counter_end:]
    text += '\n.method public startActivity(Landroid/content/Intent;)V\n    .locals 0\n'
    text += '    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->beforeLaunch(Landroid/content/Context;Landroid/content/Intent;)V\n'
    text += '    invoke-super {p0, p1}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V\n    return-void\n.end method\n'
    # Ordinary Activity launches also forward here. Animated tiles supply the options directly.
    text += '\n.method public startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V\n    .locals 1\n'
    text += '    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/AppPin;->prompt(Landroid/app/Activity;Landroid/content/Intent;)Z\n'
    text += '    move-result v0\n    if-eqz v0, :launch\n    return-void\n    :launch\n'
    text += '    invoke-super {p0, p1, p2}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V\n    return-void\n.end method\n'
    text = replace_once(text,
        '    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V',
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeTasks;->release(Landroid/app/Activity;)Z\n'
        '    move-result v0\n    if-eqz v0, :home_destroy\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->reset()V\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->destroyed()V\n'
        '    :home_destroy\n'
        '    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V')
    resume_signature = '.method public final onResume()V'
    resume = re.search(r'^' + re.escape(resume_signature) + r'\n.*?^\.end method', text, re.M | re.S).group(0)
    resume = replace_once(resume, '    .locals 2', '    .locals 3')
    resume = replace_once(resume,
        '    invoke-super {p0}, Landroid/app/Activity;->onResume()V',
        '    invoke-super {p0}, Landroid/app/Activity;->onResume()V\n'
        '    new-instance v0, Lcom/jeremykenedy/firetv/ui/HomeFade;\n'
        '    invoke-direct {v0}, Lcom/jeremykenedy/firetv/ui/HomeFade;-><init>()V\n'
        '    invoke-static {p0, v0}, Lcom/jeremykenedy/firetv/ui/WallpaperIdle;->start(Landroid/app/Activity;Lcom/jeremykenedy/firetv/ui/WallpaperIdle;)V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomePresentation;->resumed(Landroid/app/Activity;)V\n'
        '    new-instance v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;\n'
        '    invoke-direct {v0}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;-><init>()V\n'
        '    invoke-static {p0, v0}, Lcom/jeremykenedy/firetv/ui/DashboardRotation;->start(Landroid/app/Activity;Ljava/lang/Runnable;)V\n'
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->refresh()V\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->resumed(Landroid/app/Activity;)V\n'
        '    iget-object v0, p0, Lcom/overdevs/at4k/MainActivity;->A:LQ3/T3;\n'
        '    if-eqz v0, :resume_idle_reset_done\n'
        '    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J\n'
        '    move-result-wide v1\n'
        '    invoke-virtual {v0, v1, v2}, LQ3/T3;->S(J)V\n'
        '    invoke-virtual {v0}, LQ3/T3;->refreshFeaturedRotation()V\n'
        '    invoke-virtual {v0}, LQ3/T3;->refreshCardVisibility()V\n'
        '    invoke-virtual {v0}, LQ3/T3;->refreshLauncherLayout()V\n'
        '    :resume_idle_reset_done\n'
        '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/FeaturedGroupBridge;->start(Landroid/content/Context;)V\n'
        '    const/4 v1, 0x1\n'
        '    invoke-static {v1}, Lcom/jeremykenedy/firetv/ui/MenuBackgroundView;->resumed(Z)V')
    text = replace_method(text, resume_signature, resume)
    text += '\n.method public onWindowFocusChanged(Z)V\n    .locals 0\n'
    text += '    invoke-super {p0, p1}, Landroid/app/Activity;->onWindowFocusChanged(Z)V\n'
    text += '    if-eqz p1, :done\n'
    text += '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomePresentation;->focused(Landroid/app/Activity;)V\n'
    text += '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeRecovery;->focused(Landroid/app/Activity;)V\n'
    text += '    :done\n    return-void\n.end method\n'
    text += '\n.method public onPause()V\n    .locals 1\n'
    text += '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/AppPin;->dismiss(Landroid/app/Activity;)V\n'
    text += '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/WallpaperIdle;->stop(Landroid/app/Activity;)V\n'
    text += '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeLoading;->paused(Landroid/app/Activity;)V\n'
    text += '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomePresentation;->paused(Landroid/app/Activity;)V\n'
    text += '    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/HomeRecovery;->paused(Landroid/app/Activity;)V\n'
    text += '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/FeaturedCardClock;->stop()V\n'
    text += '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/DashboardRotation;->stop()V\n'
    text += '    const/4 v0, 0x0\n    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/MenuBackgroundView;->resumed(Z)V\n'
    text += '    invoke-super {p0}, Landroid/app/Activity;->onPause()V\n    return-void\n.end method\n'
    text += '\n.method public onUserInteraction()V\n    .locals 0\n'
    text += '    invoke-super {p0}, Landroid/app/Activity;->onUserInteraction()V\n'
    text += '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/WallpaperIdle;->postpone()V\n'
    text += '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/DashboardRotation;->postpone()V\n'
    text += '    return-void\n.end method\n'
    main.write_text(text)

    hra = class_paths["Lcom/overdevs/at4k/Hra;"]
    text = hra.read_text()
    text = replace_once(text,
        '    const-string v2, "better_home_detection"\n\n'
        '    invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z',
        '    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/HomeControl;->useHomeKey(Landroid/content/SharedPreferences;)Z')
    text = replace_once(text,
        '.method public final onAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V\n    .locals 6',
        '.method public final onAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V\n    .locals 6\n\n'
        '    invoke-static {p1}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->bypass(Landroid/view/accessibility/AccessibilityEvent;)Z\n'
        '    move-result v0\n'
        '    if-eqz v0, :factory_home_redirect_normal\n'
        '    return-void\n'
        '    :factory_home_redirect_normal')
    text = replace_method(text, '.method public final onKeyEvent(Landroid/view/KeyEvent;)Z',
        '.method public final onKeyEvent(Landroid/view/KeyEvent;)Z\n    .locals 2\n\n'
        '    invoke-static {p1}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->homeKey(Landroid/view/KeyEvent;)V\n'
        '    iget-boolean v0, p0, Lcom/overdevs/at4k/Hra;->h:Z\n'
        '    iget-object v1, p0, Lcom/overdevs/at4k/Hra;->j:Landroid/content/Intent;\n'
        '    invoke-static {p0, p1, v0, v1}, Lcom/jeremykenedy/firetv/ui/HomeKeyDispatch;->dispatch(Landroid/content/Context;Landroid/view/KeyEvent;ZLandroid/content/Intent;)Z\n'
        '    move-result v0\n'
        '    return v0\n.end method')
    hra.write_text(text)
    apps = class_paths["LQ3/B7;"]
    text = apps.read_text()
    text = replace_once(text,
        '    move-result-object v4\n\n    new-instance v7, Ljava/util/HashSet;',
        '    move-result-object v4\n\n'
        '    invoke-static {v4, v5}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->addTile(Ljava/util/List;Landroid/content/pm/PackageManager;)V\n'
        '    invoke-static {v4, v5}, Lcom/jeremykenedy/firetv/ui/NativeLiveTv;->addTile(Ljava/util/List;Landroid/content/pm/PackageManager;)V\n\n'
        '    new-instance v7, Ljava/util/HashSet;')
    apps.write_text(text)
    artwork = class_paths["LQ3/A7;"]
    text = artwork.read_text()
    text = replace_once(text,
        '    move-result-object v13\n    const-string v0, "_"',
        '    move-result-object v13\n'
        '    invoke-static {v4, v11, v7}, Lcom/jeremykenedy/firetv/ui/NativeTileArtwork;->uri(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n'
        '    move-result-object v7\n\n'
        '    const-string v0, "_"')
    artwork.write_text(text)
    launch = class_paths["LQ3/O4;"]
    text = launch.read_text()
    text = replace_once(text,
        '    :cond_0\n    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;',
        '    :cond_0\n'
        '    invoke-static {v1, p1}, Lcom/jeremykenedy/firetv/ui/NativeLiveTv;->open(Landroid/content/Context;Ljava/lang/String;)Z\n'
        '    move-result v0\n'
        '    if-nez v0, :goto_0\n'
        '    invoke-static {v1, p1}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->open(Landroid/content/Context;Ljava/lang/String;)Z\n'
        '    move-result v0\n'
        '    if-nez v0, :goto_0\n'
        '    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;')
    launch.write_text(text)
    context_menu = class_paths["LQ3/U0;"]
    text = context_menu.read_text()
    text = replace_once(text,
        '    iget-object v3, v2, LQ3/q;->b:Ljava/lang/String;\n\n'
        '    invoke-virtual {v1, v3}, Landroid/content/pm/PackageManager;->getLeanbackLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;',
        '    iget-object v3, v2, LQ3/q;->b:Ljava/lang/String;\n\n'
        '    invoke-static {v0, v3}, Lcom/jeremykenedy/firetv/ui/NativeLiveTv;->open(Landroid/content/Context;Ljava/lang/String;)Z\n'
        '    move-result v4\n'
        '    if-nez v4, :goto_f\n'
        '    invoke-static {v0, v3}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->open(Landroid/content/Context;Ljava/lang/String;)Z\n'
        '    move-result v4\n'
        '    if-nez v4, :goto_f\n'
        '    invoke-virtual {v1, v3}, Landroid/content/pm/PackageManager;->getLeanbackLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;')
    context_menu.write_text(text)
    intents = class_paths["LQ3/ya;"]
    text = intents.read_text()
    text = replace_once(text,
        '.method public static final G(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/Intent;\n    .locals 1',
        '.method public static final G(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/Intent;\n    .locals 1\n\n'
        '    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/NativeLiveTv;->launchIntent(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/Intent;\n'
        '    move-result-object v0\n'
        '    if-eqz v0, :native_factory_intent\n'
        '    return-object v0\n'
        '    :native_factory_intent\n'
        '    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->launchIntent(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/Intent;\n'
        '    move-result-object v0\n'
        '    if-eqz v0, :ordinary_launch_intent\n'
        '    return-object v0\n'
        '    :ordinary_launch_intent')
    intents.write_text(text)
    poster = class_paths["LQ3/a0;"]
    text = poster.read_text()
    text = replace_once(text,
        '    iget-object v0, v0, LQ3/q;->b:Ljava/lang/String;\n\n'
        '    invoke-virtual {v2}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;',
        '    iget-object v0, v0, LQ3/q;->b:Ljava/lang/String;\n\n'
        '    invoke-static {v2, v0}, Lcom/jeremykenedy/firetv/ui/NativeLiveTv;->open(Landroid/content/Context;Ljava/lang/String;)Z\n'
        '    move-result v6\n'
        '    if-nez v6, :goto_4\n'
        '    invoke-static {v2, v0}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->open(Landroid/content/Context;Ljava/lang/String;)Z\n'
        '    move-result v6\n'
        '    if-nez v6, :goto_4\n'
        '    invoke-virtual {v2}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;')
    poster.write_text(text)
    animated = class_paths["LA3/a;"]
    text = animated.read_text()
    signature = '.method public static final j(Ln4/a;LQ3/q;Ln4/c;Landroid/content/Context;[Lf0/d;LQ3/t;Landroid/view/View;)V'
    pattern = re.compile(r'^' + re.escape(signature) + r'\n.*?^\.end method', re.M | re.S)
    method = pattern.search(text).group(0)
    method = replace_once(method,
        '    invoke-virtual {p1, p0}, Landroid/content/pm/PackageManager;->getLeanbackLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;',
        '    invoke-static {p1, p0}, Lcom/jeremykenedy/firetv/ui/NativeLiveTv;->launchIntent(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/Intent;\n'
        '    move-result-object p2\n'
        '    if-nez p2, :cond_3\n'
        '    invoke-static {p1, p0}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->launchIntent(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/Intent;\n'
        '    move-result-object p2\n'
        '    if-nez p2, :cond_3\n'
        '    invoke-virtual {p1, p0}, Landroid/content/pm/PackageManager;->getLeanbackLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;')
    for invocation in (
            '    invoke-virtual {p3, p2, p4}, Landroid/content/Context;->startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V',
            '    invoke-virtual {p3, p2}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V'):
        method = replace_once(method, invocation,
            '    invoke-static {p3, p2}, Lcom/jeremykenedy/firetv/ui/FactoryHome;->beforeLaunch(Landroid/content/Context;Landroid/content/Intent;)V\n' + invocation)
    animated.write_text(replace_method(text, signature, method))

    preferences = class_paths['LQ3/T3;']
    text = preferences.read_text()
    prompt_start = text.index('    iget-object v2, v1, LQ3/T3;->a:Landroid/content/SharedPreferences;\n\n'
                              '    const-string v6, "app_launch_count"')
    prompt_end = text.index('    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;', prompt_start)
    text = text[:prompt_start] + '    const/4 v4, 0x0\n\n' + text[prompt_end:]
    preferences.write_text(text)

    state = class_paths["LQ3/r8;"]
    text = state.read_text()
    text = replace_once(text,
        '    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;',
        '    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;')
    text = replace_once(text,
        '    sput-object v3, LQ3/r8;->f:LA4/u;\n\n',
        '    sput-object v3, LQ3/r8;->f:LA4/u;\n\n'
        '    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n\n')
    text = replace_method(text, '.method public final a(ILN/p;)V',
        '.method public final a(ILN/p;)V\n    .locals 0\n    return-void\n.end method')
    state.write_text(text)

    persist = class_paths["LQ3/W6;"]
    persist.write_text(replace_once(persist.read_text(),
        '    const-string v0, "is_premium"\n\n    iget-boolean v1, p0, LQ3/W6;->l:Z',
        '    const-string v0, "is_premium"\n\n    const/4 v1, 0x1'))

    idle = class_paths["LQ3/T6;"]
    idle.write_text(replace_method(idle.read_text(),
        ".method public final k(Ljava/lang/Object;)Ljava/lang/Object;",
        """.method public final k(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7
    sget-object v0, Lg4/a;->g:Lg4/a;
    iget v1, p0, LQ3/T6;->k:I
    invoke-static {p1}, Lq4/a;->l0(Ljava/lang/Object;)V
    if-nez v1, :idle_restore_focus
    iget-object v1, p0, LQ3/T6;->l:LQ3/T3;
    invoke-virtual {v1}, LQ3/T3;->M()Z
    move-result v2
    if-eqz v2, :idle_focus_delay
    iget-object v2, p0, LQ3/T6;->m:Landroid/content/Context;
    iget-object v3, v1, LQ3/T3;->l1:LN/g0;
    invoke-virtual {v3}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/Number;
    invoke-virtual {v3}, Ljava/lang/Number;->longValue()J
    move-result-wide v3
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
    move-result-wide v5
    sub-long v3, v5, v3
    invoke-static {v2, v3, v4}, Lcom/jeremykenedy/firetv/ui/IdleScreensaver;->start(Landroid/content/Context;J)V
    const/4 v2, 0x0
    invoke-virtual {v1, v2}, LQ3/T3;->V(Z)V
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
    move-result-wide v2
    invoke-virtual {v1, v2, v3}, LQ3/T3;->S(J)V
    goto :idle_done
    :idle_focus_delay
    const/4 v1, 0x1
    iput v1, p0, LQ3/T6;->k:I
    const-wide/16 v1, 0x64
    invoke-static {v1, v2, p0}, Lx4/v;->e(JLf4/c;)Ljava/lang/Object;
    move-result-object p1
    if-ne p1, v0, :idle_restore_focus
    return-object v0
    :idle_restore_focus
    iget-object p1, p0, LQ3/T6;->o:Ljava/util/List;
    const/4 v0, 0x0
    invoke-static {v0, p1}, Lc4/r;->D0(ILjava/util/List;)Ljava/lang/Object;
    move-result-object p1
    check-cast p1, Le0/p;
    if-eqz p1, :idle_done
    invoke-static {p1}, LQ3/M7;->T(Le0/p;)V
    :idle_done
    sget-object p1, Lb4/n;->a:Lb4/n;
    return-object p1
.end method"""))

    idle_clock = class_paths["LQ3/S6;"]
    idle_threshold = replace_once(idle_clock.read_text(),
        '    invoke-virtual {p1}, LQ3/T3;->y()Z',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/DeviceSettings;->launcherIdleEnabled()Z')
    idle_clock.write_text(replace_once(idle_threshold,
        '    const-wide/32 v5, 0x15f90',
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/DeviceSettings;->launcherIdleDelay()J\n'
        '    move-result-wide v5'))

    featured = class_paths["LQ3/S8;"]
    text = featured.read_text()
    signature = '.method public static a(LQ3/S8;)LQ3/S8;'
    pattern = re.compile(r'^' + re.escape(signature) + r'\n.*?^\.end method', re.M | re.S)
    copy = pattern.search(text).group(0)
    copy = replace_once(copy, '    .locals 13',
        '    .locals 15\n\n'
        '    iget-object v13, p0, LQ3/S8;->hiddenCardKey:Ljava/lang/String;\n'
        '    iget-object v14, p0, LQ3/S8;->hiddenCardTitle:Ljava/lang/String;\n'
        '    iget-object v2, p0, LQ3/S8;->b:Ljava/lang/String;\n'
        '    invoke-static {v2}, Lcom/jeremykenedy/firetv/ui/FeaturedCardMenu;->label(Ljava/lang/String;)Ljava/lang/String;\n'
        '    move-result-object v2')
    copy = replace_once(copy, '    const-string v2, "Watch Next"\n\n', '')
    copy = replace_once(copy, '    return-object v0',
        '    iput-object v13, v0, LQ3/S8;->hiddenCardKey:Ljava/lang/String;\n'
        '    iput-object v14, v0, LQ3/S8;->hiddenCardTitle:Ljava/lang/String;\n'
        '    return-object v0')
    text = replace_once(text, '# instance fields',
        '# instance fields\n.field public hiddenCardKey:Ljava/lang/String;\n.field public hiddenCardTitle:Ljava/lang/String;\n')
    featured.write_text(replace_method(text, signature, copy))
    program = class_paths['LQ3/k8;']
    program.write_text(replace_once(program.read_text(), '# instance fields',
        '# instance fields\n.field public hiddenCardKey:Ljava/lang/String;\n'))
    for descriptor in ('LQ3/S8;', 'LQ3/k8;'):
        path = class_paths[descriptor]
        text = path.read_text()
        anchor = '    check-cast p1, ' + descriptor
        equality = ('\n    iget-object v1, p0, ' + descriptor + '->hiddenCardKey:Ljava/lang/String;\n'
            + '    iget-object v3, p1, ' + descriptor + '->hiddenCardKey:Ljava/lang/String;\n'
            + '    invoke-static {v1, v3}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z\n'
            + '    move-result v1\n    if-nez v1, :same_card_identity\n'
            + '    const/4 v1, 0x0\n    return v1\n    :same_card_identity\n')
        path.write_text(replace_once(text, anchor, anchor + equality))


    rebuilt = class_paths['LQ3/S3;']
    rebuilt_text = replace_once(rebuilt.read_text(), '    .locals 26', '    .locals 27')
    for program_register, card_register, title_register, arguments in (
            ('v5', 'v6', 'v7', 'v6 .. v18'),
            ('v10', 'v11', 'v12', 'v11 .. v23')):
        anchor = '    check-cast ' + program_register + ', LQ3/k8;\n\n    new-instance ' + card_register + ', LQ3/S8;'
        rebuilt_text = replace_once(rebuilt_text, anchor,
            '    check-cast ' + program_register + ', LQ3/k8;\n'
            + '    iget-object ' + card_register + ', ' + program_register + ', LQ3/k8;->hiddenCardKey:Ljava/lang/String;\n'
            + '    move-object/from16 v26, ' + card_register + '\n\n'
            + '    new-instance ' + card_register + ', LQ3/S8;')
        constructor = '    invoke-direct/range {' + arguments + '}, LQ3/S8;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/net/Uri;Landroid/net/Uri;ZFJIILjava/lang/String;)V'
        rebuilt_text = replace_once(rebuilt_text, constructor, constructor + '\n'
            + '    move-object/from16 ' + program_register + ', v26\n'
            + '    iput-object ' + program_register + ', ' + card_register + ', LQ3/S8;->hiddenCardKey:Ljava/lang/String;\n'
            + '    iput-object ' + title_register + ', ' + card_register + ', LQ3/S8;->hiddenCardTitle:Ljava/lang/String;')
    rebuilt.write_text(rebuilt_text)

    mapper = class_paths["Landroid/support/v4/media/session/b;"]
    mapper.write_text(replace_method(mapper.read_text(),
        '.method public static M(Ljava/util/List;Ljava/util/List;)Ljava/util/ArrayList;',
        '.method public static M(Ljava/util/List;Ljava/util/List;)Ljava/util/ArrayList;\n'
        '    .locals 1\n'
        '    invoke-static {p0, p1}, Lcom/jeremykenedy/firetv/ui/FeaturedProgramMapper;->map(Ljava/util/List;Ljava/util/List;)Ljava/util/ArrayList;\n'
        '    move-result-object v0\n    return-object v0\n.end method'))
    card_slot = class_paths["LQ3/r3;"]
    card_slot.write_text(replace_once(card_slot.read_text(),
        '    check-cast v4, LQ3/S8;',
        '    check-cast v4, LQ3/S8;\n'
        '    invoke-static {v4}, Lcom/jeremykenedy/firetv/ui/FeaturedGroupBridge;->current(LQ3/S8;)LQ3/S8;\n'
        '    move-result-object v4'))

    for descriptor, cursor, finish, temporary in (
            ("LQ3/F8;", "v7", ":cond_c", "v8"),
            ("LQ3/H8;", "v8", ":cond_10", "v14")):
        loader = class_paths[descriptor]
        contents = loader.read_text()
        context = "v0" if descriptor == "LQ3/F8;" else "v13"
        watched = "0x0" if descriptor == "LQ3/F8;" else "0x1"
        hook = ("    if-eqz v0, " + finish + "\n\n")
        contents = replace_once(contents, hook, hook
            + "    iget-object " + context + ", v1, " + descriptor + "->l:Landroid/content/Context;\n"
            + "    const/4 " + temporary + ", " + watched + "\n"
            + "    invoke-static {" + context + ", " + cursor + ", " + temporary + "}, Lcom/jeremykenedy/firetv/ui/HiddenCards;->visible(Landroid/content/Context;Landroid/database/Cursor;Z)Z\n"
            + "    move-result " + context + "\n"
            + "    if-eqz " + context + ", :goto_0\n\n")
        if descriptor == "LQ3/F8;":
            contents = replace_once(contents, '->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;\n\n    move-result-object v7\n',
                '->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;\n\n    move-result-object v7\n'
                '    iget-object v0, v1, LQ3/F8;->l:Landroid/content/Context;\n'
                '    invoke-static {v0, v7}, Lcom/jeremykenedy/firetv/ui/CardOrder;->prepare(Landroid/content/Context;Landroid/database/Cursor;)Landroid/database/Cursor;\n'
                '    move-result-object v7\n')
        constructor = '    invoke-direct/range {' + ('v10 .. v18' if descriptor == 'LQ3/F8;' else 'v20 .. v28') + '}, LQ3/k8;-><init>(Ljava/lang/String;Ljava/lang/String;Landroid/net/Uri;Landroid/net/Uri;Ljava/lang/String;FII)V'
        attach = ('    iget-object ' + context + ', v1, ' + descriptor + '->l:Landroid/content/Context;\n'
            + '    const/4 ' + temporary + ', ' + watched + '\n'
            + '    invoke-static {' + context + ', ' + cursor + ', ' + temporary + '}, Lcom/jeremykenedy/firetv/ui/HiddenCards;->key(Landroid/content/Context;Landroid/database/Cursor;Z)Ljava/lang/String;\n'
            + '    move-result-object ' + context + '\n')
        if descriptor == 'LQ3/F8;':
            attach += '    iput-object v0, v10, LQ3/k8;->hiddenCardKey:Ljava/lang/String;\n'
        else:
            attach += '    move-object/from16 v0, v20\n    iput-object v13, v0, LQ3/k8;->hiddenCardKey:Ljava/lang/String;\n'
        contents = replace_once(contents, constructor, constructor + '\n' + attach)
        loader.write_text(contents)

    feed_loader = class_paths["LQ3/E7;"]
    feed_text = replace_once(feed_loader.read_text(), '    .locals 34', '    .locals 35')
    feed_text = replace_once(feed_text, '    check-cast v4, LQ3/k8;\n\n    iget-object v11, v4, LQ3/k8;->a:Ljava/lang/String;',
        '    check-cast v4, LQ3/k8;\n'
        '    iget-object v11, v4, LQ3/k8;->hiddenCardKey:Ljava/lang/String;\n'
        '    move-object/from16 v34, v11\n\n'
        '    iget-object v11, v4, LQ3/k8;->a:Ljava/lang/String;')
    feed_constructor = '    invoke-direct/range {v21 .. v33}, LQ3/S8;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/net/Uri;Landroid/net/Uri;ZFJIILjava/lang/String;)V'
    feed_text = replace_once(feed_text, feed_constructor + '\n\n    move-object/from16 v0, v21',
        feed_constructor + '\n\n    move-object/from16 v0, v21\n'
        '    move-object/from16 v11, v34\n'
        '    iput-object v11, v0, LQ3/S8;->hiddenCardKey:Ljava/lang/String;\n'
        '    move-object/from16 v11, v22\n'
        '    iput-object v11, v0, LQ3/S8;->hiddenCardTitle:Ljava/lang/String;')
    feed_loader.write_text(replace_once(feed_text,
        '    sget-object v0, LQ3/J8;->c:Ljava/util/ArrayList;',
        '    iget-object v0, v1, LQ3/E7;->r:Landroid/content/Context;\n'
        '    invoke-static {v0, v10}, Lcom/jeremykenedy/firetv/ui/FeedOrderBridge;->order(Landroid/content/Context;Ljava/util/List;)Ljava/util/ArrayList;\n'
        '    move-result-object v10\n'
        '    sget-object v0, LQ3/J8;->c:Ljava/util/ArrayList;'))

    main_background = class_paths["LQ3/T5;"]
    main_background.write_text(patch_hidden_card_spacing(
        patch_widget_focus(patch_hidden_card_widget_row(main_background.read_text()))))
    main_background.write_text(replace_once(main_background.read_text(),
        '    if-eqz v4, :cond_f',
        '    iget-object v14, v0, LQ3/T5;->z:Landroid/content/Context;\n'
        '    invoke-static {v14, v7}, Lcom/jeremykenedy/firetv/ui/MenuBackgroundLayer;->draw(Landroid/content/Context;LN/p;)Z\n'
        '    move-result v14\n'
        '    if-nez v14, :goto_3\n'
        '    if-eqz v4, :cond_f'))
    # Compose the transparent layer after the original wallpaper, before Home controls.
    main_background.write_text(replace_once(main_background.read_text(),
        '    :goto_8\n    invoke-virtual {v7, v8}, LN/p;->p(Z)V',
        '    :goto_8\n    invoke-virtual {v7, v8}, LN/p;->p(Z)V\n'
        '    iget-object v1, v0, LQ3/T5;->z:Landroid/content/Context;\n'
        '    invoke-static {v1, v7}, Lcom/jeremykenedy/firetv/ui/MenuOverlayLayer;->draw(Landroid/content/Context;LN/p;)Z'))

    # Keep the wallpaper and overlay live. Scale only the foreground controls.
    controls = '    invoke-static {v2, v3}, La/a;->s(LZ/o;F)LZ/o;'
    main_background.write_text(replace_once(main_background.read_text(), controls,
        '    invoke-static {v3}, Lcom/jeremykenedy/firetv/ui/HomeFade;->scale(F)F\n'
        '    move-result v3\n' + controls))

    featured_image = class_paths["La/a;"]
    # Haze draws the dock blur on the wallpaper itself, outside the controls' alpha layer.
    dock_blur = ('    invoke-static/range {v21 .. v21}, LC/e;->b(F)LC/d;\n\n    move-result-object v9\n\n'
                 '    invoke-static {v1, v4, v9}, Ldev/chrisbanes/haze/a;->a(LZ/o;LZ3/h;LC/d;)LZ/o;')
    featured_image.write_text(replace_once(featured_image.read_text(), dock_blur,
        '    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeFade;->visible()Z\n'
        '    move-result v9\n    if-eqz v9, :cond_25\n' + dock_blur))

    image_signature = '.method public static final n(LQ3/S8;IILC/d;LN2/k;LN/Z;Landroid/content/Context;LN/Z;LN/p;)V'
    image = featured_image.read_text()
    image_pattern = re.compile(r'^' + re.escape(image_signature) + r'\n.*?^\.end method', re.M | re.S)
    poster = image_pattern.search(image).group(0)
    poster = replace_once(poster, 'sget-object p0, Lw0/h;->a:Lw0/J;',
        '''invoke-static/range {p6 .. p6}, Lcom/jeremykenedy/firetv/ui/FeaturedCardsActivity;->smart(Landroid/content/Context;)Z
    move-result p0
    if-eqz p0, :featured_standard
    sget-object p0, Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;->INSTANCE:Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;
    goto :featured_scale_ready
    :featured_standard
    invoke-static/range {p6 .. p6}, Lcom/jeremykenedy/firetv/ui/FeaturedCardsActivity;->fit(Landroid/content/Context;)Z
    move-result p0
    if-eqz p0, :featured_fill_artwork
    sget-object p0, Lw0/h;->b:Lw0/J;
    goto :featured_scale_ready
    :featured_fill_artwork
    sget-object p0, Lw0/h;->a:Lw0/J;
    :featured_scale_ready''')
    # ContentScale now changes on resume. Let Compose compare it instead of assuming a constant.
    poster = replace_once(poster, '    const v12, 0x180030', '    const/16 v12, 0x30')
    featured_image.write_text(replace_method(image, image_signature, poster))

    renderer_signature = '.method public static final m(LQ3/S8;Ln4/a;Le0/p;ZZZZJIJJLn4/a;Ln4/a;Ln4/c;IILn4/a;JLN2/k;LN/p;II)V'
    renderer = featured_image.read_text()
    renderer_pattern = re.compile(r'^' + re.escape(renderer_signature) + r'\n.*?^\.end method', re.M | re.S)
    card_render = renderer_pattern.search(renderer).group(0)
    card_render = replace_once(card_render, '    .locals 54', '    .locals 58')
    card_render = replace_once(card_render,
        '    invoke-static {v13, v4}, Landroidx/compose/ui/input/key/a;->a(LZ/o;Ln4/c;)LZ/o;',
        '    new-instance v54, Lcom/jeremykenedy/firetv/ui/CardKeyAction;\n'
        '    move-object/from16 v55, v4\n'
        '    move-object/from16 v56, v19\n'
        '    move-object/from16 v57, p0\n'
        '    invoke-direct/range {v54 .. v57}, Lcom/jeremykenedy/firetv/ui/CardKeyAction;-><init>(Ln4/c;Landroid/content/Context;LQ3/S8;)V\n'
        '    move-object/from16 v4, v54\n'
        '    invoke-static {v13, v4}, Landroidx/compose/ui/input/key/a;->a(LZ/o;Ln4/c;)LZ/o;')
    featured_image.write_text(replace_method(renderer, renderer_signature, card_render))
    patch_card_controls(class_paths, decoded)
    patch_featured_artwork(class_paths, decoded)
    patch_mixed_home(class_paths)

    rotation = class_paths["LQ3/h8;"]
    rotation.write_text(replace_method(rotation.read_text(),
        '.method public final k(Ljava/lang/Object;)Ljava/lang/Object;',
        '.method public final k(Ljava/lang/Object;)Ljava/lang/Object;\n'
        '    .locals 1\n    sget-object v0, Lb4/n;->a:Lb4/n;\n'
        '    return-object v0\n.end method'))

    model = class_paths["LQ3/T3;"]
    text = replace_once(model.read_text(), '# instance fields',
        '# instance fields\n.field public final featuredRotation:LN/g0;\n')
    text = replace_once(text,
        '    iput-object v0, v1, LQ3/T3;->a:Landroid/content/SharedPreferences;',
        '    iput-object v0, v1, LQ3/T3;->a:Landroid/content/SharedPreferences;\n'
        '    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/FeaturedCardTiming;->setting(Landroid/content/SharedPreferences;)Ljava/lang/Integer;\n'
        '    move-result-object v2\n'
        '    sget-object v3, LN/T;->l:LN/T;\n'
        '    invoke-static {v2, v3}, LN/d;->M(Ljava/lang/Object;LN/I0;)LN/g0;\n'
        '    move-result-object v2\n'
        '    iput-object v2, v1, LQ3/T3;->featuredRotation:LN/g0;')
    text += '''
.method public final refreshFeaturedRotation()V
    .locals 2
    iget-object v0, p0, LQ3/T3;->a:Landroid/content/SharedPreferences;
    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/FeaturedCardTiming;->setting(Landroid/content/SharedPreferences;)Ljava/lang/Integer;
    move-result-object v0
    iget-object v1, p0, LQ3/T3;->featuredRotation:LN/g0;
    invoke-virtual {v1, v0}, LN/g0;->setValue(Ljava/lang/Object;)V
    return-void
.end method
'''
    text += '''
.method public final refreshCardVisibility()V
    .locals 3
'''
    for key, field in (('hide_watch_next', 'C'), ('hide_watch_next_titles', 'D'), ('text_outside_cards', 'E')):
        text += f'''
    iget-object v0, p0, LQ3/T3;->a:Landroid/content/SharedPreferences;
    const-string v1, "{key}"
    const/4 v2, 0x0
    invoke-interface {{v0, v1, v2}}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v0
    invoke-static {{v0}}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object v0
    iget-object v1, p0, LQ3/T3;->{field}:LN/g0;
    invoke-virtual {{v1, v0}}, LN/g0;->setValue(Ljava/lang/Object;)V
'''
    text += '''
    new-instance v0, LQ3/F6;
    iget-object v1, p0, LQ3/T3;->a:Landroid/content/SharedPreferences;
    const/4 v2, 0x0
    invoke-direct {v0, p0, v1, v2}, LQ3/F6;-><init>(LQ3/T3;Landroid/content/SharedPreferences;Lf4/c;)V
    sget-object v1, Lb4/n;->a:Lb4/n;
    invoke-virtual {v0, v1}, LQ3/F6;->k(Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method
'''
    text += '''
.method public final refreshLauncherLayout()V
    .locals 2
    iget-object v0, p0, LQ3/T3;->a:Landroid/content/SharedPreferences;
    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/LauncherLayout;->columns(Landroid/content/SharedPreferences;)Ljava/lang/Integer;
    move-result-object v0
    iget-object v1, p0, LQ3/T3;->i:LN/g0;
    invoke-virtual {v1, v0}, LN/g0;->setValue(Ljava/lang/Object;)V
    return-void
.end method
'''
    model.write_text(text)
    wallpaper = class_paths["LO4/m;"]
    wallpaper_text = replace_once(wallpaper.read_text(),
        '    :cond_17\n    :goto_f\n    const v4, -0x34120e8a',
        '    :cond_17\n    :goto_f\n'
        '    invoke-static {v2}, Lcom/jeremykenedy/firetv/ui/FeaturedGroupBridge;->current(LQ3/S8;)LQ3/S8;\n'
        '    move-result-object v2\n'
        '    const v4, -0x34120e8a')
    wallpaper.write_text(replace_once(wallpaper_text,
        '    filled-new-array {v2, v3, v4, v7}, [Ljava/lang/Object;',
        '    iget-object v9, v0, LQ3/T3;->featuredRotation:LN/g0;\n'
        '    invoke-virtual {v9}, LN/g0;->getValue()Ljava/lang/Object;\n'
        '    move-result-object v9\n'
        '    filled-new-array {v2, v3, v4, v7, v9}, [Ljava/lang/Object;'))

    settings = class_paths["LQ3/M7;"]
    text = settings.read_text()
    text = replace_once(text,
        '    if-eqz v0, :cond_1b5\n\n    const-string v1, "Remove weather"\n\n'
        '    goto :goto_134\n\n    :cond_1b5\n    const-string v1, "Weather"\n\n    :goto_134',
        '    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/StatusWeather;->label(Ljava/lang/String;)Ljava/lang/String;\n'
        '    move-result-object v1')
    weather = 'Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;'
    text = replace_once(text,
        '    new-instance v3, LQ3/U0;\n\n    move-object/from16 v14, p26\n\n'
        '    move-object/from16 v2, p27\n\n    const/16 v5, 0x9\n\n'
        '    invoke-direct {v3, v0, v2, v14, v5}, LQ3/U0;-><init>(Ljava/lang/Object;Lb4/c;Ljava/lang/Object;I)V',
        f'    new-instance v3, {weather}\n    move-object/from16 v14, p26\n'
        '    move-object/from16 v2, p27\n'
        f'    invoke-direct {{v3, v0, v14, v2}}, {weather}-><init>(Ljava/lang/String;Ln4/a;Ln4/a;)V')
    text = replace_once(text, '    const-string v0, "Appearance"',
        '    const-string v0, "UI settings"')
    text = replace_once(text, '    filled-new-array/range {v49 .. v55}, [Ljava/lang/String;',
        '    const-string v56, "Startup and protection"\n\n'
        '    const-string v57, \"Advanced\"\n\n'
        '    const-string v58, "Updates"\n\n'
        '    const-string v59, "Network and IP"\n\n'
        '    filled-new-array/range {v49 .. v59}, [Ljava/lang/String;')
    text = replace_method(text, '.method public static final H(ZLn4/a;Ljava/util/Map;LN/p;I)V',
        '.method public static final H(ZLn4/a;Ljava/util/Map;LN/p;I)V\n    .locals 0\n    return-void\n.end method')
    menu_signature = '.method public static final G(Ljava/util/List;ILjava/util/List;Ljava/util/Map;Ln4/c;Ln4/a;LN/p;I)V'
    menu_pattern = re.compile(r'^' + re.escape(menu_signature) + r'\n.*?^\.end method', re.M | re.S)
    menu = menu_pattern.search(text).group(0)
    menu = replace_once(menu, '    const/16 v4, 0xc\n\n    int-to-float v4, v4',
        '    const/16 v4, 0x6\n\n    int-to-float v4, v4')
    menu = replace_once(menu, '    const/4 v11, 0x0\n\n'
        '    invoke-static/range {v4 .. v11}, LQ3/M7;->I',
        '    const-string v11, "Network and IP"\n\n'
        '    invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n'
        '    move-result v11\n'
        '    if-eqz v11, :network_settings_action_next\n'
        '    sget-object v11, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;\n'
        '    invoke-virtual {v10, v11}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n'
        '    move-result-object v11\n'
        '    check-cast v11, Landroid/content/Context;\n'
        '    new-instance v9, Lcom/jeremykenedy/firetv/ui/NetworkSettingsAction;\n'
        '    invoke-direct {v9, v11}, Lcom/jeremykenedy/firetv/ui/NetworkSettingsAction;-><init>(Landroid/content/Context;)V\n'
        '    goto :native_settings_action_done\n'
        '    :network_settings_action_next\n'
        '    const-string v11, "Advanced"\n\n'
        '    invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n\n'
        '    move-result v11\n\n'
        '    if-eqz v11, :screensaver_settings_action\n\n'
        '    sget-object v11, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;\n\n'
        '    invoke-virtual {v10, v11}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n\n'
        '    move-result-object v11\n\n'
        '    check-cast v11, Landroid/content/Context;\n\n'
        '    new-instance v9, Lcom/jeremykenedy/firetv/ui/AdvancedAction;\n\n'
        '    invoke-direct {v9, v11}, Lcom/jeremykenedy/firetv/ui/AdvancedAction;-><init>(Landroid/content/Context;)V\n\n'
        '    goto :native_settings_action_done\n\n'
        '    :screensaver_settings_action\n'
        '    const-string v11, "TV screensaver"\n\n'
        '    invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n\n'
        '    move-result v11\n\n'
        '    if-eqz v11, :normal_settings_action\n\n'
        '    sget-object v11, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;\n\n'
        '    invoke-virtual {v10, v11}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n\n'
        '    move-result-object v11\n\n'
        '    check-cast v11, Landroid/content/Context;\n\n'
        '    new-instance v9, Lcom/jeremykenedy/firetv/ui/ScreensaverAction;\n\n'
        '    invoke-direct {v9, v11}, Lcom/jeremykenedy/firetv/ui/ScreensaverAction;-><init>(Landroid/content/Context;)V\n\n'
        '    goto :native_settings_action_done\n\n'
        '    :normal_settings_action\n'
        '    const-string v11, "Help"\n'
        '    invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n'
        '    move-result v11\n'
        '    if-eqz v11, :updates_settings_action\n'
        '    sget-object v11, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;\n'
        '    invoke-virtual {v10, v11}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n'
        '    move-result-object v11\n'
        '    check-cast v11, Landroid/content/Context;\n'
        '    new-instance v9, Lcom/jeremykenedy/firetv/ui/HelpAction;\n'
        '    invoke-direct {v9, v11}, Lcom/jeremykenedy/firetv/ui/HelpAction;-><init>(Landroid/content/Context;)V\n'
        '    goto :native_settings_action_done\n'
        '    :updates_settings_action\n'
        '    const-string v11, "Updates"\n'
        '    invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n'
        '    move-result v11\n'
        '    if-eqz v11, :startup_settings_action\n'
        '    sget-object v11, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;\n'
        '    invoke-virtual {v10, v11}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n'
        '    move-result-object v11\n'
        '    check-cast v11, Landroid/content/Context;\n'
        '    new-instance v9, Lcom/jeremykenedy/firetv/ui/UpdatesAction;\n'
        '    invoke-direct {v9, v11}, Lcom/jeremykenedy/firetv/ui/UpdatesAction;-><init>(Landroid/content/Context;)V\n'
        '    goto :native_settings_action_done\n'
        '    :startup_settings_action\n'
        '    const-string v11, "Startup and protection"\n\n'
        '    invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n\n'
        '    move-result v11\n\n'
        '    if-eqz v11, :native_settings_action_done\n\n'
        '    sget-object v11, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;\n\n'
        '    invoke-virtual {v10, v11}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n\n'
        '    move-result-object v11\n\n'
        '    check-cast v11, Landroid/content/Context;\n\n'
        '    new-instance v9, Lcom/jeremykenedy/firetv/ui/SystemControlsAction;\n\n'
        '    invoke-direct {v9, v11}, Lcom/jeremykenedy/firetv/ui/SystemControlsAction;-><init>(Landroid/content/Context;)V\n\n'
        '    :native_settings_action_done\n'
        '    const/4 v11, 0x0\n\n'
        '    invoke-static/range {v4 .. v11}, LQ3/M7;->I')
    text = replace_method(text, menu_signature, pin_settings_heading(menu))
    label_signature = '.method public static final I(Ljava/lang/String;IZLe0/p;Ln4/c;Ln4/a;LN/p;I)V'
    label_method = re.search(r'^' + re.escape(label_signature) + r'\n.*?^\.end method', text, re.M | re.S).group(0)
    label_method = replace_once(label_method, '    move-object/from16 v1, p0\n\n    invoke-virtual {v10, v1}, LN/p;->f(Ljava/lang/Object;)Z',
        '    move-object/from16 v1, p0\n'
        '    invoke-static {v1}, Lcom/jeremykenedy/firetv/ui/UiMenuLabels;->display(Ljava/lang/String;)Ljava/lang/String;\n'
        '    move-result-object v1\n\n    invoke-virtual {v10, v1}, LN/p;->f(Ljava/lang/Object;)Z')
    # Reserve vertical room for the focused row's 5% growth inside the scroll clip.
    graphics = '    invoke-static {v0, v9}, Landroidx/compose/ui/graphics/a;->a(LZ/o;Ln4/c;)LZ/o;'
    label_method = replace_once(label_method, graphics,
        '    const/4 v7, 0x0\n    const/high16 v8, 0x40400000    # 3.0f\n'
        '    invoke-static {v0, v7, v8}, Landroidx/compose/foundation/layout/a;->j(LZ/o;FF)LZ/o;\n'
        '    move-result-object v0\n' + graphics)
    text = replace_method(text, label_signature, label_method)
    controls_signature = '.method public static final l(IZZZZZZLandroid/content/Context;Ln4/a;Ln4/a;Ljava/util/Map;Ln4/c;Ln4/c;Ln4/c;Ln4/c;Ln4/c;Ln4/c;LN/p;II)V'
    controls = re.search(r'^' + re.escape(controls_signature) + r'\n.*?^\.end method', text, re.M | re.S).group(0)
    controls = replace_once(controls,
        '    filled-new-array {v2, v3, v4}, [Ljava/lang/Integer;\n\n    move-result-object v2',
        '    const/4 v2, 0x0\n    new-array v2, v2, [Ljava/lang/Integer;')
    heading = controls.index('    const-string v16, "Apps per row"')
    heading_end = controls.index('    invoke-static/range {v16 .. v37}, LK/L0;->b', heading)
    line_end = controls.index('\n', heading_end)
    controls = controls[:heading_end] + controls[line_end:]
    text = replace_method(text, controls_signature, controls)
    text = replace_once(text,
        '    move/from16 v1, p15\n\n'
        '    invoke-static/range {v0 .. v12}, LA3/a;->A(Ljava/lang/String;ZZZLe0/p;Ln4/a;Ln4/a;Ln4/a;Ln4/a;Ln4/c;LN/p;II)V',
        '    move/from16 v1, p15\n\n'
        # Keep the original row's Back action so the parent Settings menu regains focus.
        '    invoke-static {v13, v10, v6}, Lcom/jeremykenedy/firetv/ui/UiSettingsRow;->draw(Ljava/util/Map;LN/p;Ln4/a;)V')

    text = replace_once(text,
        '    const-string v0, "Cards_PosterMode"\n\n    move-object/from16 v13, p29',
        '    move-object/from16 v13, p29\n'
        '    const-string v0, "Cards_PosterMode"')
    poster_start = text.index('    const-string v0, "Cards_PosterMode"')
    poster_end = text.index('    const-string v0, "Cards_HideWatchNext"', poster_start)
    poster_row = text[poster_start:poster_end]
    poster_row = replace_once(poster_row, '    const/4 v7, 0x0',
        '    new-instance v7, Lcom/jeremykenedy/firetv/ui/CardFocusAction;\n'
        '    const-string v12, "Cards_Timers"\n'
        '    invoke-direct {v7, v13, v12}, Lcom/jeremykenedy/firetv/ui/CardFocusAction;-><init>(Ljava/util/Map;Ljava/lang/String;)V')
    poster_row = replace_once(poster_row,
        '    invoke-static/range {v0 .. v12}, LA3/a;->A',
        '    move-object/from16 v12, p50\n'
        '    invoke-static {v13, v10, v6, v12}, Lcom/jeremykenedy/firetv/ui/FeaturedCardSetupRow;->draw(Ljava/util/Map;LN/p;Ln4/a;Ln4/a;)V\n'
        '    const/16 v12, 0x41c\n\n'
        '    invoke-static/range {v0 .. v12}, LA3/a;->A')
    text = text[:poster_start] + poster_row + text[poster_end:]
    cards_entry = class_paths['LQ3/b5;']
    cards_entry.write_text(replace_once(cards_entry.read_text(),
        '    const-string p1, "Cards_PosterMode"', '    const-string p1, "Cards_Sources"'))
    # Keep the existing manager callback, but place its only visible entry in Cards.
    channel_start = text.index('    const-string v0, "Appearance_ChannelManager"')
    channel_end = text.index('    const-string v0, "Appearance_Icons"', channel_start)
    old_channel_row = text[channel_start:channel_end]
    old_channel_row = replace_once(old_channel_row,
        '    invoke-static/range {v0 .. v12}, LA3/a;->A(Ljava/lang/String;ZZZLe0/p;Ln4/a;Ln4/a;Ln4/a;Ln4/a;Ln4/c;LN/p;II)V', '')
    text = text[:channel_start] + old_channel_row + text[channel_end:]
    text = replace_once(text, '    const-string v6, "Channel Manager"', '    const-string v6, "Channel Cards"')
    for class_name, target in [('LQ3/A3;', 'Appearance_Icons'), ('LQ3/A4;', 'Appearance_AppManager')]:
        focus_path = class_paths[class_name]
        focus_path.write_text(replace_once(focus_path.read_text(),
            '    const-string v0, "Appearance_ChannelManager"',
            '    const-string v0, "' + target + '"'))
    channel_signature = '.method public static final j(Ljava/util/List;Ljava/util/Map;Ln4/a;Ln4/c;Ln4/a;LN/p;I)V'
    channel_pattern = re.compile(r'^' + re.escape(channel_signature) + r'\n.*?^\.end method', re.M | re.S)
    channel_manager = channel_pattern.search(text).group(0)
    channel_manager = replace_once(channel_manager, '    .locals 71', '    .locals 74')
    channel_manager = replace_once(channel_manager,
        '    invoke-static {v4, v15}, Landroidx/compose/ui/input/key/a;->a(LZ/o;Ln4/c;)LZ/o;',
        '    move-object/from16 v71, v15\n'
        '    move-object/from16 v72, v40\n'
        '    move-object/from16 v73, v9\n'
        '    invoke-static/range {v71 .. v73}, Lcom/jeremykenedy/firetv/ui/ChannelCardsKeyAction;->wrap(Ln4/c;LQ3/l5;LN/p;)Ln4/c;\n'
        '    move-result-object v15\n'
        '    invoke-static {v4, v15}, Landroidx/compose/ui/input/key/a;->a(LZ/o;Ln4/c;)LZ/o;')
    channel_manager = replace_once(channel_manager,
        '    const v6, -0x14adc380',
        '    move-object/from16 v71, v40\n'
        '    move-object/from16 v72, v9\n'
        '    move-object/from16 v73, p4\n'
        '    invoke-static/range {v71 .. v73}, Lcom/jeremykenedy/firetv/ui/ChannelManageRow;->draw(LQ3/l5;LN/p;Ln4/a;)V\n\n'
        '    const v6, -0x14adc380')
    text = replace_method(text, channel_signature, channel_manager)

    text = replace_once(text,
        '    :cond_4\n    const/high16 v0, 0x10000000\n\n'
        '    :try_start_0\n    invoke-static {p2}, Landroid/media/tv/TvContract;->buildChannelUriForPassthroughInput',
        '    :cond_4\n'
        '    invoke-static {p1, p2}, Lcom/jeremykenedy/firetv/ui/TvInputs;->openFireTv(Landroid/content/Context;Ljava/lang/String;)Z\n'
        '    move-result v0\n'
        '    if-eqz v0, :standard_tv_input\n'
        '    return-void\n'
        '    :standard_tv_input\n'
        '    const/high16 v0, 0x10000000\n\n'
        '    :try_start_0\n    invoke-static {p2}, Landroid/media/tv/TvContract;->buildChannelUriForPassthroughInput')
    text = replace_method(text, '.method public static final i(Landroid/content/Context;Landroid/content/SharedPreferences;Ln4/a;Ljava/util/Map;LN/p;I)V',
        (ROOT / 'app/smali/backup-panel.smali').read_text())
    text = replace_once(text, '    const-string v3, "Rate on Play Store"',
        '    move-object/from16 v8, p0\n\n    const-string v3, "Close"')
    text = replace_once(text, 'Open source license credits at the bottom of Help tab',
        'Open Help > Credits for open source licenses.')
    text, count = re.subn(r'const-string v0, "\\nAT4K Launcher.*?"\n',
        'const-string v0, "Open Settings > Help for illustrated topics."\n', text)
    if count != 1:
        raise ValueError('Help text anchor was not found')
    settings.write_text(patch_app_discovery(text))

    focus = class_paths['LQ3/k7;']
    text = focus.read_text().replace('Controls_AppsRow_0', 'Controls_AccessibilityBtn')
    new_hash = java_hash('Screensavers')
    hash_literal = f'-0x{-new_hash:x}' if new_hash < 0 else f'0x{new_hash:x}'
    text = replace_once(text, '        0x503d6637 -> :sswitch_0',
        f'        {hash_literal} -> :sswitch_0')
    def order_switch(match):
        rows = match.group(1).splitlines()
        rows.sort(key=lambda row: int(row.strip().split()[0], 0))
        return '    .sparse-switch\n' + '\n'.join(rows) + '\n    .end sparse-switch'
    text = re.sub(r'    \.sparse-switch\n(.*?)\n    \.end sparse-switch', order_switch, text, flags=re.S)
    focus.write_text(text)

    patch_remote_buttons(class_paths)

    remote_focus = class_paths['LQ3/E1;']
    remote_focus.write_text(replace_once(remote_focus.read_text(),
        'Controls_AppsRow_2', 'Controls_AccessibilityBtn'))
    theme = class_paths['Landroid/support/v4/media/session/b;']
    theme_text = theme.read_text()
    theme_start = theme_text.index('    const-string v4, "Theme Mode_Screensaver"')
    theme_row = theme_text.index('    invoke-static/range {v15 .. v27}, LA3/a;->A', theme_start)
    theme_call = '    invoke-static/range {v15 .. v27}, LA3/a;->A(Ljava/lang/String;ZZZLe0/p;Ln4/a;Ln4/a;Ln4/a;Ln4/a;Ln4/c;LN/p;II)V'
    if not theme_text[theme_row:].startswith(theme_call):
        raise ValueError('Theme background row anchor changed')
    theme_text = theme_text[:theme_row] + theme_text[theme_row:].replace(theme_call,
        '    move-object/from16 v15, v19\n'
        '    move-object/from16 v16, v21\n'
        '    move-object/from16 v17, v22\n'
        '    move-object/from16 v18, v23\n'
        '    move-object/from16 v19, v25\n'
        '    move-object/from16 v20, p7\n'
        '    invoke-static/range {v15 .. v20}, Lcom/jeremykenedy/firetv/ui/SavedSetupsRow;->draw(Le0/p;Ln4/a;Ln4/a;Ln4/a;LN/p;Ljava/util/Map;)V', 1)
    theme.write_text(theme_text)

    patch_gradient_preview(class_paths['LQ3/A2;'])
    patch_wallpaper_preview(class_paths)
    patch_video_recovery(class_paths)
    patch_status_bar_style(class_paths)

    project = class_paths['LQ3/F2;']
    text = project.read_text()
    start = text.index('    const-string v2, "context"')
    end = text.index('    :pswitch_0', start)
    text = text[:start] + '    return-object v0\n\n' + text[end:]
    text = replace_once(text,
        '    :pswitch_2\n    new-instance v2, Landroid/content/Intent;\n\n'
        '    const-string v3, "android.settings.SETTINGS"\n\n'
        '    invoke-direct {v2, v3}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V\n\n'
        '    invoke-virtual {v1, v2}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V',
        '    :pswitch_2\n'
        '    invoke-static {v1}, Lcom/jeremykenedy/firetv/ui/SystemSettings;->open(Landroid/content/Context;)V')
    settings = 'Lcom/jeremykenedy/firetv/ui/SystemSettings;->open(Landroid/content/Context;'
    start_activity = 'Landroid/content/Context;->startActivity(Landroid/content/Intent;)V'
    project.write_text(replace_once(text,
        'invoke-virtual {v1, v2}, ' + start_activity,
        'invoke-static {v1, v2}, ' + settings + 'Landroid/content/Intent;)V'))

    patch_quick_panel(class_paths)
    panel = class_paths['LQ3/i4;']
    text = panel.read_text()
    direct = 'invoke-virtual {v1, v0}, ' + start_activity
    fallback = 'LQ3/M7;->z(Landroid/content/Context;Landroid/content/Intent;Landroid/content/Intent;)V'
    if text.count(direct) != 2 or text.count(fallback) != 4:
        raise ValueError('Unexpected status bar shortcut handlers')
    text = text.replace(direct, 'invoke-static {v1, v0}, ' + settings + 'Landroid/content/Intent;)V')
    panel.write_text(text.replace(fallback, settings + 'Landroid/content/Intent;Landroid/content/Intent;)V'))

    boot = class_paths['Lcom/overdevs/at4k/BootReceiver;']
    boot.write_text(replace_method(boot.read_text(),
        '.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V',
        '.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V\n'
        '    .locals 0\n    return-void\n.end method'))

    telemetry = class_paths['Lcom/google/android/datatransport/cct/CctBackendFactory;']
    telemetry.write_text(replace_method(telemetry.read_text(),
        '.method public create(Li3/c;)Li3/g;',
        '.method public create(Li3/c;)Li3/g;\n    .locals 1\n'
        '    const/4 v0, 0x0\n    return-object v0\n.end method'))

    replacements = {
        'com.overdevs.at4k': CONFIG['package'],
        'com/overdevs/at4k': CONFIG['package'].replace('.', '/'),
        'AT4K Launcher': CONFIG['name'], 'AT4K': CONFIG['name'], 'At4k': CONFIG['name'],
        'Rate on Play Store': 'Close',
        'Enjoying AT4K Launcher?': '',
        'If you like using the app, please take a moment to rate and review it on the Play Store. It helps a lot!':
            '',
        'Developed by Avadhesh': 'Fire TV UI',
        'Privacy policy: https://at4klauncher.com/privacy': 'No analytics or tracking. Settings and backups stay on this TV.',
        'Premium_Close': 'Screensavers_Close', 'Premium0': 'Screensavers0',
        '"Premium"': '"Screensavers"',
        'TV screensaver': 'Screensavers',
        'Enable screensaver': 'Launcher idle screensaver',
        'Premium feature!': 'Feature available', 'Premium feature': 'Feature available',
        'Get premium to unlock this': 'Feature available',
        'Premium Unlocked Successfully!': 'Settings updated',
        'Buy Premium': 'Features', 'Unlock Fire TV UI Premium': 'Fire TV UI',
        'Support via BuyMeACoffee': 'Fire TV UI',
        'onPremiumPurchased': 'onFeaturesReady', 'isPremiumLocked': 'isFeatureLocked',
        'at4kbackup': 'fire-tv-ui-backup',
        'at4k.allapps': 'fire-tv-ui.allapps',
        'Scan to purchase via Buy Me A Coffee, then enter your license code below.': 'All features are available.',
        'https://at4klic.cutelittle.workers.dev/validate': 'https://github.com/jeremykenedy/fire-tv-ui',
    }
    text_paths = list((decoded / 'smali').rglob('*.smali'))
    text_paths += list((decoded / 'res').rglob('*.xml'))
    text_paths.append(decoded / 'AndroidManifest.xml')
    for path in text_paths:
        text = path.read_text()
        for old, new in replacements.items():
            text = text.replace(old, new)
        # Normalize the punctuation in UI prose.
        text = text.replace(r'\u2014', '-').replace(r'\u2013', '-')
        path.write_text(text)

    # Request focus again if the TV rebuilds the welcome dialog at another text size.
    dialogs = class_paths['LA3/a;']
    dialogs.write_text(replace_once(patch_app_manager(dialogs.read_text()),
        '    sget-object v5, Lb4/n;->a:Lb4/n;\n\n    const v6, 0x44dfee1f',
        '    sget-object v5, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->a:LN/y;\n'
        '    invoke-virtual {p1, v5}, LN/p;->k(LN/m0;)Ljava/lang/Object;\n'
        '    move-result-object v5\n\n    const v6, 0x44dfee1f'))
    welcome = class_paths['LQ3/Q0;']
    welcome.write_text(patch_welcome(welcome.read_text()))

    destination = decoded / 'smali/com/jeremykenedy/firetv/ui'
    destination.mkdir(parents=True, exist_ok=True)
    shutil.copy(ROOT / 'app/smali/ScreensaverAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/UiSettingsRow.smali', destination)
    shutil.copy(ROOT / 'app/smali/UiSettingsAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/HelpAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/HomeWidgetTile.smali', destination)
    shutil.copy(ROOT / 'app/smali/UpdatesAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/StatusWeatherAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/BackupAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/SystemControlsAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/AdvancedAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/NetworkSettingsAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/CardSourcesAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/CardFocusAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/CardKeyAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/SmartArtworkScale.smali', destination)
    shutil.copy(ROOT / 'app/smali/FeedOrderBridge.smali', destination)
    shutil.copy(ROOT / 'app/smali/FeaturedGroupBridge.smali', destination)
    shutil.copy(ROOT / 'app/smali/FeaturedProgramMapper.smali', destination)
    shutil.copy(ROOT / 'app/smali/MenuBackgroundLayer.smali', destination)
    shutil.copy(ROOT / 'app/smali/HomeFade.smali', destination)
    shutil.copy(ROOT / 'app/smali/WallpaperVideoListener.smali', destination)
    shutil.copy(ROOT / 'app/smali/StatusBarStyleAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/StatusBarStyleRow.smali', destination)
    shutil.copy(ROOT / 'app/smali/MenuOverlayLayer.smali', destination)
    shutil.copy(ROOT / 'app/smali/MenuBackgroundAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/SavedSetupsAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/SavedSetupsRow.smali', destination)
    shutil.copy(ROOT / 'app/smali/FeaturedCardSetupRow.smali', destination)
    shutil.copy(ROOT / 'app/smali/CardTimersAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/SettingsFocusTarget.smali', destination)
    shutil.copy(ROOT / 'app/smali/ChannelCardsFocus.smali', destination)
    shutil.copy(ROOT / 'app/smali/ChannelCardsAction.smali', destination)
    shutil.copy(ROOT / 'app/smali/ChannelManageRow.smali', destination)
    shutil.copy(ROOT / 'app/smali/ChannelCardsKeyAction.smali', destination)
    patch_menu_motion(decoded)
    patch_manifest(decoded)

    manifest = ET.parse(decoded / 'AndroidManifest.xml')
    application = manifest.getroot().find('application')
    ET.SubElement(application, 'provider', {
        ANDROID + 'name': CONFIG['package'] + '.PlexArtworkProvider',
        ANDROID + 'authorities': CONFIG['package'] + '.plex.art',
        ANDROID + 'exported': 'false',
    })
    ET.SubElement(application, 'provider', {
        ANDROID + 'name': CONFIG['package'] + '.RecommendationArtworkProvider',
        ANDROID + 'authorities': CONFIG['package'] + '.recommendation.art',
        ANDROID + 'exported': 'false',
    })
    manifest.write(decoded / 'AndroidManifest.xml', encoding='utf-8', xml_declaration=True)

    metadata = decoded / 'apktool.yml'
    text = metadata.read_text()
    text = re.sub(r'  versionCode: \d+', f"  versionCode: {CONFIG['version_code']}", text)
    text = re.sub(r'  versionName: .*', f"  versionName: {CONFIG['version']}", text)
    metadata.write_text(text)

    for path in (decoded / 'res').glob('mipmap-*/ic_launcher*.png'):
        source = ('icon-foreground.png' if 'foreground' in path.name else
                  'icon-background.png' if 'background' in path.name else 'icon.png')
        shutil.copy(ROOT / 'art' / source, path)
    for path in (decoded / 'res').glob('drawable-*/full.png'):
        shutil.copy(ROOT / 'art/tv-banner.png', path)
    shutil.copy(ROOT / 'art/icon.png', decoded / 'res/drawable/play.png')
    for resource in ('values/panels.xml', 'drawable/lagoon_dialog.xml', 'drawable/contrast_dialog.xml',
                     'drawable/dusk_dialog.xml', 'drawable/ember_dialog.xml'):
        shutil.copy(ROOT / 'app/res' / resource, decoded / 'res' / resource)
    # Compiled profiles refer to the original dex layout.
    shutil.rmtree(decoded / 'assets/dexopt', ignore_errors=True)
    help_dir = decoded / 'assets/help'
    shutil.copytree(ROOT / 'app/help', help_dir, dirs_exist_ok=True)
    shutil.copy(ROOT / 'LICENSE', help_dir / 'LICENSE.txt')
    for image in ('app-focus-ui1252-code92', 'built-in-ui1271-code100', 'featured-cards-ui123-code87',
                  'contrast-panel-ui1290-code109', 'activate-ui1261-code98', 'learn-shortcut-ui1284-code106',
                  'updates-normal-ui1291-code110', 'backup-ui1255-code95'):
        shutil.copy(ROOT / 'art/screenshots' / (image + '-api34.png'), help_dir / (image.split('-ui')[0] + '.png'))
    shutil.copy(ROOT / 'vendor/qrcodegen-LICENSE.txt', decoded / 'assets/qrcodegen-LICENSE.txt')
    shutil.copy(ROOT / 'docs/recipes.md', decoded / 'assets/recipes.md')
    shutil.copytree(ROOT / 'app/recipe-codes', decoded / 'assets/recipe-codes', dirs_exist_ok=True)
    shutil.copytree(ROOT / 'app/daily-art', decoded / 'assets/daily-art', dirs_exist_ok=True)
    shutil.copytree(ROOT / 'app/previews', decoded / 'assets/screensaver-previews', dirs_exist_ok=True)
    (decoded / 'assets/holiday-scenes').mkdir(exist_ok=True)
    for image in (ROOT / 'app/holiday-scenes').glob('*.jpg'):
        shutil.copy(image, decoded / 'assets/holiday-scenes' / image.name)
    shutil.copy(ROOT / 'app/simple-setup.json', decoded / 'assets/simple-setup.json')
    shutil.copy(ROOT / 'app/zone-locations.txt', decoded / 'assets/zone-locations.txt')
    (decoded / 'assets/native-tiles').mkdir(exist_ok=True)
    for image in (ROOT / 'app/native-tiles').glob('*.png'):
        shutil.copy(image, decoded / 'assets/native-tiles' / image.name)
    (decoded / 'assets/input-icons').mkdir(exist_ok=True)
    icon_manifest = []
    for icon in icon_files():
        shutil.copy(icon, decoded / 'assets/input-icons' / icon.name)
        icon_manifest.append({'file': icon.name, 'bytes': icon.stat().st_size,
                              'sha256': hashlib.sha256(icon.read_bytes()).hexdigest()})
    (decoded / 'assets/input-icons/manifest.json').write_text(json.dumps(icon_manifest))
    shutil.copy(ROOT / 'icons/NOTICE.txt', decoded / 'assets/input-icons/NOTICE.txt')
    shutil.copy(ROOT / 'icons/catalog.json', decoded / 'assets/input-icons/catalog.json')
    history = launcher_history(ROOT / 'docs/releases', CONFIG['version'])
    (decoded / 'assets/launcher-history.json').write_text(json.dumps(history))
    shutil.copy(ROOT / 'app/screensavers.json', decoded / 'assets/screensavers.json')
    shutil.copy(ROOT / 'app/preference-types.json', decoded / 'assets/preference-types.json')


def patch_manifest(decoded):
    path = decoded / 'AndroidManifest.xml'
    tree = ET.parse(path)
    root = tree.getroot()
    app = root.find('application')
    app.set(ANDROID + 'label', CONFIG['name'])
    # Compose resizes the launcher in place so returning from Help keeps the Settings stack.
    main = next(activity for activity in app.findall('activity')
                if activity.get(ANDROID + 'name') == CONFIG['package'] + '.MainActivity')
    main.set(ANDROID + 'configChanges', 'fontScale')
    for permission in ['android.permission.WRITE_SECURE_SETTINGS', 'android.permission.QUERY_ALL_PACKAGES',
                       'android.permission.MANAGE_EXTERNAL_STORAGE', 'android.permission.PACKAGE_USAGE_STATS',
                       'android.permission.REQUEST_INSTALL_PACKAGES', 'android.permission.REQUEST_DELETE_PACKAGES',
                       'android.permission.FOREGROUND_SERVICE', 'android.permission.FOREGROUND_SERVICE_SPECIAL_USE',
                       'android.permission.POST_NOTIFICATIONS', 'android.permission.READ_CALENDAR']:
        ET.SubElement(root, 'uses-permission', {ANDROID + 'name': permission})
    ET.SubElement(root, 'uses-permission', {
        ANDROID + 'name': 'android.permission.WRITE_EXTERNAL_STORAGE',
        ANDROID + 'maxSdkVersion': '29',
    })
    app.set(ANDROID + 'requestLegacyExternalStorage', 'true')
    queries = root.find('queries')
    ET.SubElement(queries, 'package', {ANDROID + 'name': 'com.amazon.ftv.screensaver'})
    ET.SubElement(queries, 'package', {ANDROID + 'name': 'com.amazon.tv.launcher'})
    ET.SubElement(queries, 'package', {ANDROID + 'name': 'com.amazon.tv.livetv'})
    for player in ('org.xbmc.kodi', 'org.xbmc.kodi.fel'):
        ET.SubElement(queries, 'package', {ANDROID + 'name': player})
    ET.SubElement(queries, 'package', {ANDROID + 'name': 'com.amazon.tv.settings.v2'})
    query = ET.SubElement(queries, 'intent')
    ET.SubElement(query, 'action', {ANDROID + 'name': 'android.service.dreams.DreamService'})
    for action in ('android.settings.WIFI_IP_SETTINGS', 'android.settings.WIFI_SETTINGS',
                   'android.settings.WIRELESS_SETTINGS', 'android.settings.ETHERNET_SETTINGS'):
        query = ET.SubElement(queries, 'intent')
        ET.SubElement(query, 'action', {ANDROID + 'name': action})
    for query in list(queries):
        action = query.find('action')
        if action is not None and 'billing' in action.get(ANDROID + 'name', '').lower():
            queries.remove(query)
    for child in list(root):
        if child.get(ANDROID + 'name') == 'com.android.vending.BILLING':
            root.remove(child)
    for child in list(app):
        name = child.get(ANDROID + 'name', '')
        if 'billingclient' in name or name.startswith('com.google.android.datatransport.') \
                or name.startswith('com.google.android.gms.'):
            app.remove(child)
    ET.SubElement(app, 'activity', {
        ANDROID + 'name': CONFIG['package'] + '.ScreensaverActivity',
        ANDROID + 'label': 'Screensavers',
        ANDROID + 'exported': 'true',
        ANDROID + 'screenOrientation': 'landscape',
        ANDROID + 'theme': '@android:style/Theme.Translucent.NoTitleBar',
    })
    ET.SubElement(app, 'activity', {
        ANDROID + 'name': CONFIG['package'] + '.BackupActivity',
        ANDROID + 'label': 'Backup and restore',
        ANDROID + 'exported': 'false',
        ANDROID + 'screenOrientation': 'landscape',
        ANDROID + 'theme': '@android:style/Theme.Translucent.NoTitleBar',
    })
    for resource in ('xml/fire_remote_layouts.xml', 'raw/fire_remote_buttons.kcm'):
        target = decoded / 'res' / resource
        target.parent.mkdir(exist_ok=True)
        shutil.copy(ROOT / 'app/res' / resource, target)
    layouts = ET.SubElement(app, 'receiver', {
        ANDROID + 'name': CONFIG['package'] + '.FireRemoteLayout',
        ANDROID + 'exported': 'true',
    })
    ET.SubElement(ET.SubElement(layouts, 'intent-filter'), 'action', {
        ANDROID + 'name': 'android.hardware.input.action.QUERY_KEYBOARD_LAYOUTS',
    })
    ET.SubElement(layouts, 'meta-data', {
        ANDROID + 'name': 'android.hardware.input.metadata.KEYBOARD_LAYOUTS',
        ANDROID + 'resource': '@xml/fire_remote_layouts',
    })
    for name in ('LoaderActivity', 'TimersActivity', 'WidgetTimerActivity', 'SmartLightsActivity', 'MusicVisualizerActivity', 'DailyComicActivity', 'MemoryActivity', 'CatalogActivity', 'SystemControlsActivity', 'AdvancedActivity', 'PreviewCreditsActivity', 'DiagnosticsActivity', 'SetupHealthActivity', 'HomeRecoveryActivity', 'KodiPlayersActivity', 'PlaybackActivity', 'UpdatesActivity', 'LauncherHistoryActivity', 'HelpActivity', 'NowPlayingActivity', 'CountdownActivity', 'RemindersActivity', 'RecipeActivity', 'DailyPuzzleActivity', 'BreathingActivity', 'AmbientActivity', 'CustomFeedActivity', 'PlexRecentActivity', 'LiveFavoritesActivity', 'NatureCamActivity', 'DeliveriesActivity', 'CommuteActivity', 'ReleaseDatesActivity', 'ServerStatusActivity', 'FavoriteTitlesActivity', 'LocalEventsActivity', 'WorldClockActivity', 'PhotoFrameActivity', 'TvAudioActivity', 'QuickActionsActivity', 'SunMoonActivity', 'HoroscopeActivity', 'NotesActivity', 'InspirationActivity', 'HourlyActivity', 'AgendaActivity', 'TriviaActivity', 'RadarActivity', 'ScoreboardActivity', 'AstronomyActivity', 'HistoryActivity', 'DailyWordActivity', 'WhatToWatchActivity', 'DailyArtActivity', 'CardSourcesActivity', 'PlexCardsActivity', 'PlexItemActivity', 'FeaturedCardsActivity', 'CardTimersActivity', 'HiddenCardsActivity', 'ChannelCardsActivity', 'PlexFeedSettingsActivity', 'PlexHomeActivity', 'RecommendationCardsActivity', 'RecommendationItemActivity', 'FeedOrderActivity', 'DashboardActivity', 'MenuBackgroundActivity', 'SavedSetupsActivity', 'UiSettingsActivity', 'NetworkSettingsActivity', 'IconPickerActivity', 'RemoteButtonsActivity'):
        ET.SubElement(app, 'activity', {
            ANDROID + 'name': CONFIG['package'] + '.' + name,
            ANDROID + 'exported': 'false',
            ANDROID + 'screenOrientation': 'landscape',
            ANDROID + 'theme': '@android:style/Theme.Translucent.NoTitleBar',
        })
    listener = ET.SubElement(app, 'service', {
        ANDROID + 'name': CONFIG['package'] + '.RecommendationService',
        ANDROID + 'label': 'Fire TV UI app recommendation cards',
        ANDROID + 'exported': 'false',
        ANDROID + 'permission': 'android.permission.BIND_NOTIFICATION_LISTENER_SERVICE',
    })
    listener_filter = ET.SubElement(listener, 'intent-filter')
    ET.SubElement(listener_filter, 'action', {
        ANDROID + 'name': 'android.service.notification.NotificationListenerService',
    })
    provider = ET.SubElement(app, 'provider', {
        ANDROID + 'name': CONFIG['package'] + '.PackageFileProvider',
        ANDROID + 'authorities': CONFIG['package'] + '.install',
        ANDROID + 'exported': 'false',
        ANDROID + 'grantUriPermissions': 'true',
    })
    service = ET.SubElement(app, 'service', {
        ANDROID + 'name': CONFIG['package'] + '.ProtectionService',
        ANDROID + 'exported': 'true',
        ANDROID + 'permission': 'android.permission.BIND_VPN_SERVICE',
        ANDROID + 'foregroundServiceType': 'specialUse',
    })
    vpn_filter = ET.SubElement(service, 'intent-filter')
    ET.SubElement(vpn_filter, 'action', {ANDROID + 'name': 'android.net.VpnService'})
    ET.SubElement(service, 'property', {
        ANDROID + 'name': 'android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE',
        ANDROID + 'value': 'Local TV settings guard and scoped Amazon update traffic blocker',
    })
    receiver = ET.SubElement(app, 'receiver', {
        ANDROID + 'name': CONFIG['package'] + '.DeviceBootReceiver',
        ANDROID + 'exported': 'false',
    })
    boot_filter = ET.SubElement(receiver, 'intent-filter')
    for action in ('android.intent.action.BOOT_COMPLETED', 'android.intent.action.MY_PACKAGE_REPLACED'):
        ET.SubElement(boot_filter, 'action', {ANDROID + 'name': action})
    ET.SubElement(app, 'receiver', {
        ANDROID + 'name': CONFIG['package'] + '.BackupReceiver',
        ANDROID + 'exported': 'true',
        ANDROID + 'permission': 'android.permission.DUMP',
    })
    selection_receiver = ET.SubElement(app, 'receiver', {
        ANDROID + 'name': CONFIG['package'] + '.ScreensaverSelectionReceiver',
        ANDROID + 'exported': 'true',
        ANDROID + 'permission': 'android.permission.WRITE_SECURE_SETTINGS',
    })
    selection_filter = ET.SubElement(selection_receiver, 'intent-filter')
    ET.SubElement(selection_filter, 'action', {
        ANDROID + 'name': CONFIG['package'] + '.SELECT_SCREENSAVER',
    })
    service = ET.SubElement(app, 'service', {
        ANDROID + 'name': CONFIG['package'] + '.HomeRedirectService',
        ANDROID + 'label': CONFIG['name'] + ' Home button',
        ANDROID + 'exported': 'true',
        ANDROID + 'permission': 'android.permission.BIND_ACCESSIBILITY_SERVICE',
    })
    intent = ET.SubElement(service, 'intent-filter')
    ET.SubElement(intent, 'action', {ANDROID + 'name': 'android.accessibilityservice.AccessibilityService'})
    ET.SubElement(service, 'meta-data', {
        ANDROID + 'name': 'android.accessibilityservice',
        ANDROID + 'resource': '@xml/fire_tv_home_redirect',
    })
    shutil.copy(ROOT / 'app/fire_tv_home_redirect.xml', decoded / 'res/xml/fire_tv_home_redirect.xml')
    tree.write(path, encoding='utf-8', xml_declaration=True)


if __name__ == '__main__':
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument('decoded', type=Path)
    patch(parser.parse_args().decoded)
