# HD app and input icons

The `icons/` folder contains 48 PNG images at 1920x1080. Logos are centered, keep their proportions, and have no additional text captions. Dark backgrounds keep the artwork legible inside wide launcher tiles.

## Install on the TV

The repository APK installer is currently unavailable. The separate icon script can copy the icon pack to a selected device.

To copy only the icons from this repository:

```bash
python3 scripts/install_icons.py --serial YOUR_TV_IP:5555
```

Images are copied to `/sdcard/Pictures/Icons`. The installer scans them and clears Android's pending-media flag so app image pickers can see them. Close and reopen an already-open picker after installation.

Each release also includes `fire-tv-ui-icons-VERSION.zip`. Extract its `Icons` directory into the TV's shared Pictures folder. The APK also bundles these images. Open Settings > Updates to grant icon storage access if needed and add missing files. Package replacement performs the same missing-only recovery when access already exists. Existing files are never overwritten by this native recovery. Use the script above to index files copied manually with ADB.

## Choose an icon

To leave the app menu without changing the tile, press Back or move down to **Cancel** and press Select. When selected, **Cancel** has a white background and black text.

In Fire TV UI, long press the app or input tile you want to change and choose **Change Icon**. **Choose icon** opens Channel icons for recognized service apps and the 48 original HD logos for other tiles. Use **Category** to select a brand, an available installed icon pack, or the separate **Personal images (browse device)** collection. Screenshots and downloads do not appear in the built-in catalog. Personal images has Older and Newer page controls so images remain reachable in larger collections.


**Channel icons (installed apps)** includes Plex, Netflix, Tubi, Prime Video, Live TV, Fire IPTV, OwnTV, OpenIPTV, Spotify, Luna, Sling, AirPlay, News, Hulu, Amazon Music and YouTube when their recognized app is installed. It reads the app's TV banner, falling back to its icon; Live TV uses the existing bundled tile. Duplicate package variants appear once. No account or recommendation permission is needed. This chooses artwork for a tile; it does not install services, add TV broadcasts or supply streaming content.

For installed icon packs, the picker draws Android vector icons at 512 pixels on the longest edge and preserves their proportions. Starting in 1.27.1 this also applies to vectors designed at small sizes. To refresh a previously saved icon, select it again while its pack is installed. The launcher keeps the saved copy if the pack is later removed.

Artwork keeps its original proportions. Saved channel images retain their source size up to a 2048-pixel longest edge, without enlarging smaller originals. The picker uses smaller previews. Quality depends on the installed app's artwork; the bundled 48 HD logos stay unchanged.

Select an image to apply it to that tile, or press Back to cancel. The selected logo keeps its position and focus if Android recreates the chooser. The image is copied into private app storage, so removing or replacing the original file does not change an existing tile. Select the updated image again to update the tile. The picker preserves original image proportions and supports personal images up to 20 MiB. Personal-image access depends on the TV's existing media permissions; built-in logos need no shared-storage grant.

Long press a tile and choose **Use factory icon** to remove its custom image and show its original artwork. This affects only that tile, even when an icon pack is enabled. **Use theme icon** removes the individual override and follows the selected icon pack again. **Change Icon** still lets you choose another image. The image picker also offers **Use factory icon** and **Use theme icon**.

In LTvLauncher, long press an app, choose **Set Custom Banner**, and select the image through its gallery picker. The same shared images are available to both apps. LTvLauncher's built-in input panel does not offer the same custom-image control as its app banners.

## Rename an input

Long press an HDMI or other TV input tile and choose **Rename input**. Enter a name such as Sony Receiver or Game Console and choose **Save**. Choose **Use factory name** in the same menu to restore its original label.

Names change only in Fire TV UI. The input connection, icon, position and visibility stay attached to the original input. Name and icon resets are separate. Custom input names and factory icon choices are included in portable backups and saved setups; applying a saved setup without icons preserves the current icon choices.

## Optional built-in styles

Theme and wallpaper > Icon pack also offers Clean line and Muted solid. These use installed app artwork with an optional frame or subdued plate, independent of the 48 downloadable input images. None (original artwork) and external packs remain available, and existing custom artwork stays selected. See [configuration](configuration.md#icon-styles).

## On-TV pickers

<table>
  <tr>
    <td><img src="../art/screenshots/channels-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 installed channel icons"><br>Installed channel artwork</td>
    <td><img src="../art/screenshots/icons-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 original HD logos with readable focus"><br>Original 48 HD logos</td>
    <td><img src="../art/screenshots/large-text-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 channel chooser at 150 percent system font scale"><br>Larger text</td>
  </tr>
</table>

## Included icons

| Category | Icons |
| --- | --- |
| Nintendo | NES, SNES, Nintendo 64, GameCube, Wii, Wii U, Switch, Switch 2, Switch Lite |
| Sega | Genesis, Master System, Dreamcast, Saturn |
| PlayStation | PlayStation 1, PlayStation 2, PlayStation 3, PlayStation 4, PlayStation 5 |
| Xbox | Xbox, Xbox 360, Xbox One, Xbox Series X |
| Media | DVD, VCR, Blu-ray, LaserDisc, Stereo Receiver |
| VR | Meta VR, Meta Quest |
| Computers | MacBook, Laptop, PC |
| Audio brands | Sony, Kenwood, Insignia, Denon, Yamaha, Onkyo, Pioneer, Marantz, Bose, JBL, Sonos, Samsung, LG, Vizio, Harman Kardon, Klipsch |

## Sources and regeneration

[The catalog](../icons/catalog.json) records each source URL and source SHA-256. [The notice](../icons/NOTICE.txt) credits logo sources and their owners. Product names and logos belong to their respective owners.

`source_sha256` identifies the exact bundled SVG bytes at `source`: the retained upstream file when `source_url` is present, or the original locally authored vector otherwise. Vizio retains the unmodified inline SVG from its official navigation; its catalog entry identifies this extraction. Keep those source files unchanged. Rendering adjustments belong in the renderer, and the generated PNGs have separate hashes in the bundled icon manifest.

To render the bundled vector sources again, install Pillow and librsvg's `rsvg-convert`, then run:

```bash
python3 scripts/build_icons.py
```

These rendering tools are optional and are not required to install or build the application with the existing PNGs.
