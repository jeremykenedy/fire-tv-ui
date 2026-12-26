# Saved setups

Open **Settings > Theme and wallpaper > Saved setups** to keep named versions of your current Fire TV UI appearance and layout.

Choose **Save current setup**, enter a name, and save. Select a saved setup to apply it, rename it, replace it with your current setup, or delete it. Applying a setup replaces the current presentation settings, so save the current setup first if you want to return to it. You can leave **Apply saved icons too** unchecked to keep the current icon pack and custom tile images.

Press Back to return to Theme and wallpaper. If you reopen Saved setups before leaving Settings, the launcher returns to the same entry and scroll position. A new visit from Home starts at **Save current setup**.

The selected setup stays in view after renaming or a screen reload. Deleting it moves focus to the next setup, or the previous setup at the end of the list. If the list cannot load, choose **Retry loading saved setups**. An empty list keeps **Save current setup** selected.

## Apply Home grid only

Select a saved setup and choose **Apply Home grid only**. [Compare the current and saved grids](screenshots.md#restore-a-home-grid). Press **Apply grid** to return to Home or **Cancel** to keep your current layout.

Classic uses the saved apps per row, scrolling direction and horizontal row limit. Panorama restores its own [row size](screenshots.md#panorama-row-size). App wall restores its [column count](screenshots.md#app-wall-columns). Both Panorama and App wall keep the Classic preferences on this TV. If an older setup lacks a setting, the launcher keeps the current value.

The order of your apps, folders, widgets, wallpaper, icons and input names stays the same. An unavailable video wallpaper in the saved setup does not prevent a grid restore. If the saved grid changes while the confirmation is open, reopen the setup to review it.

## Apply appearance only

Select a setup, choose **Apply appearance only**, then **Apply**. For example, you can reuse the look you saved with four columns and keep the six columns you use now. Press Back at the confirmation to leave everything as it was.

<table>
  <tr>
    <td><img src="../art/screenshots/saved-appearance-save-code255-api34.png" alt="Select a saved setup"><br>Select a saved setup</td>
    <td><img src="../art/screenshots/saved-appearance-actions-code255-api34.png" alt="Choose Apply appearance only"><br>Choose Apply appearance only</td>
    <td><img src="../art/screenshots/saved-appearance-question-code255-api34.png" alt="Confirm which settings will change"><br>Confirm which settings will change</td>
  </tr>
</table>

This restores the background and overlay, their colors and animation controls, Settings colors and app focus styling. Your wallpaper stays selected underneath the background. Choose **Background > Off** to see it again.

App order, folders, icons, widgets, cards, clock, text size and Reduce motion keep their current settings. This option works even when a saved video is unavailable. To change the wallpaper and layout too, use **Apply setup**.

## What is saved

| Area | Included settings |
| --- | --- |
| Appearance | Theme, wallpaper, colors, backgrounds, overlays and animation controls |
| Layout | App order and visibility, folders, columns, scrolling, row limits, focus styles, growth, shadow, speed and border opacity |
| Cards | Channel visibility, item and feed order, hidden items and whole Plex shows, card size, artwork fit and global/per-channel timers |
| Widgets | Widget configuration, status bar presentation, clock and weather display choices; optional shared widget and card order in 1.21.0 |
| Icons | Selected icon pack and copied custom tile images, applied optionally |

Active still wallpaper and icon images are copied into private app storage. An unused historical wallpaper reference is retained without requiring that old image to remain available. Selecting a wallpaper mode that uses the image still requires a readable image when saving or applying. Video wallpapers save the selected source reference without copying the video file. Keep that original video accessible. Before saving, replacing or applying a video setup, the launcher checks that it can open the source and read data. If that fails, the saved setup and current settings stay unchanged. Restore access or choose another wallpaper and retry. A missing video does not prevent applying a setup that uses a different wallpaper mode. Installed icon packs still need to remain installed. Up to 24 setups are supported, with 96 MB of copied images in total and a 20 MB limit per image. Names can contain 1 to 60 characters and must be unique.

## What stays unchanged

Setups created before card sizing was available leave your current channel card dimensions alone. A setup saved with **Default** removes a custom width and height. A setup saved with a custom size restores both dimensions together.

TV power, sleep timers, screensaver selection, Home protection, account connections, Plex authorization and settings inside other apps are unchanged. Applying a setup does not switch a Plex household user or enable Android notification permissions.

Saved setups are local to this Fire TV UI installation. They are not included in the existing portable preference backup. Clearing Fire TV UI app data or uninstalling the app removes the setup library and its copied images. Ordinary app updates preserve it.

Deleting a saved setup leaves the current appearance in place. A copied image that is still used by the current setup is retained. Unavailable images needed by the selected setup and invalid saved data produce an error instead of partially replacing the current settings.

See [backgrounds and overlays](backgrounds-and-overlays.md) for holiday palettes and [featured cards](featured-cards.md) for card timers.
