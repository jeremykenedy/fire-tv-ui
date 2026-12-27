# Screenshots

## Current stable interface

![Original Fire TV UI app grid with Plex, Netflix, Tubi and Prime Video](../art/screenshots/home-ui-1.4.1-code40-fire-tv-1920.png)

The original Home layout above was captured on a physical Fire TV running 1.4.1. Your installed apps, inputs and saved order determine which tiles appear.

[Current release notes](https://github.com/jeremykenedy/fire-tv-ui/releases/latest) | [Configure Home](configuration.md#layout-and-focus) | [Check one app](updates.md#checking-one-app) | [Update All on Android TV](updates.md#update-all)

## Home loaders

[Home loader settings](configuration.md#home-loader) let you preview a design without restarting Home. These captures show Fire TV UI 1.189.0 on the Google TV API 34 emulator.

| Photon | Sapphire gyroscope | Event Horizon |
| --- | --- | --- |
| ![Photon with the default half-second delay](../art/tour/home-loader-code336-api34.png) | ![Sapphire gyroscope in the live preview](../art/tour/home-loader-glass-code336-api34.png) | ![Event Horizon with a warm color](../art/tour/home-loader-space-code336-api34.png) |

## Home startup

Home starts at full size. You can move through the app row while the launcher loads the rest of the artwork. This works with Classic, Panorama and App wall without switching your layout.

With **Fast** motion, the highlight moves sooner after a direction press. When you open a submenu, you can move immediately. Press Back to return to the parent menu.

Fire TV UI 1.192.2 on the Google TV API 34 emulator with sample apps. [Choose a layout](#home-layouts)

<table>
  <tr>
    <td width="33%"><a href="../art/screenshots/home-focus-ui1922-1920x1080.png"><img src="../art/screenshots/home-focus-ui1922-1920x1080.png" alt="Second app focused after one Right press"></a><br>Home after pressing Right</td>
    <td width="33%"><a href="../art/screenshots/settings-ui1922-1920x1080.png"><img src="../art/screenshots/settings-ui1922-1920x1080.png" alt="Settings open with Screensavers highlighted"></a><br>Settings over Home</td>
    <td width="33%"><a href="../art/screenshots/library-ui1922-1920x1080.png"><img src="../art/screenshots/library-ui1922-1920x1080.png" alt="Screensaver list with loaded previews and controls"></a><br>Screensaver previews</td>
  </tr>
</table>

## Home recovery

Open **Settings > Advanced > Recover Home layout**. This screen also opens after two detected Home startup crashes on the same version. It leaves your layout in place until you choose a different one and confirm.

1. Choose **Try current layout** to restart Home with your settings.
2. If Panorama or App wall fails again, choose **Use Classic Home**. The confirmation starts on **Cancel**. Select **Continue** to change only the layout choice.
3. To switch back, return here and choose **Restore previous layout**. The button names the saved layout. Confirm to restore it.

<table>
  <tr>
    <td><img src="../art/tour/recover-startup-code333-api34.png" alt="Recovery after two failed starts"><br>Retry Home</td>
    <td><img src="../art/tour/recover-confirm-code333-api34.png" alt="Use Classic Home with Cancel initially selected"><br>Confirm a change</td>
    <td><img src="../art/tour/recover-restore-code333-api34.png" alt="Restore the previous Panorama layout"><br>Switch back</td>
  </tr>
</table>

Fire TV UI 1.186.0 on Google TV API 34. Recovery counts uncaught errors on the main thread during Home startup. Normal exits do not count. After eight seconds of stable focus or a version change, the counter resets. Failures before recovery starts, operating system kills and device restarts can bypass it.

## Screensaver choices

[Facet Foundry and Prismatic Ascent](screensaver-upgrades.md#facet-foundry) show metal and neon green cube installations and rising soap film bubbles, with native settings screens.

Open **Settings > Screensavers** to see the apps installed on the TV. **Install screensavers** opens the catalog. The [scene and settings gallery](screensaver-upgrades.md) shows what changed in 22 screensavers.

| Installed screensavers | Installation catalog |
| --- | --- |
| ![Installed screensavers with preview and configuration actions](../art/tour/screensaver-picker-code339-api34.png) | ![Catalog with screensaver installation choices](../art/tour/screensaver-catalog-code339-api34.png) |

Captured on Google TV API 34 with Fire TV UI 1.192.0. Installed apps vary by TV.

## Remote app choices

In **Settings > Remote controls > Remote buttons**, select a numbered button to choose an installed app. Select an assigned button to change or restore it. Complete [Amazon remote setup](device-controls.md#one-time-setup-for-amazon-remotes) before pressing any printed shortcuts.

| Four numbered buttons | Choose an app | Saved choices |
| --- | --- | --- |
| ![All four buttons available before setup](../art/tour/remote-slots-code340-api34.png) | ![App picker for button 4](../art/tour/remote-picker-code340-api34.png) | ![All four buttons assigned to the same app for testing](../art/tour/remote-assigned-code340-api34.png) |

Captured on Google TV API 34 with a simulated Amazon remote in Fire TV UI 1.192.1. Each button can open a different app. Printed labels and positions vary by remote.

## Remote setup check

Fire TV UI 1.185.0 checks the four branded app keys before listening. If a supported Amazon remote needs setup, scan the [guide](device-controls.md#remote-buttons) and choose **Check again** after enabling the shortcut layout. The screenshots show a simulated Amazon remote on Google TV API 34.

<table>
  <tr>
    <td><img src="../art/tour/remote-check-code332-api34.png" alt="Remote setup required before Learn or Test"><br>Setup required</td>
    <td><img src="../art/tour/remote-guide-code332-api34.png" alt="Setup guide with Check again focused"><br>Open the guide</td>
    <td><img src="../art/tour/remote-large-code332-api34.png" alt="Remote guide at twice the standard text size"><br>200% text</td>
  </tr>
</table>

## Update All storage

Open [Update All](updates.md#update-all) to see what will download before you confirm. These captures show the same 11 updates on Google TV API 34 with Fire TV UI 1.184.0.

<table>
  <tr>
    <td><img src="../art/tour/updates-storage-code331-api34.png" alt="Total download and available storage above the app list"><br>Download and free space</td>
    <td><img src="../art/tour/updates-large-code331-api34.png" alt="Update All with large text and the first three packages"><br>200% text</td>
    <td><img src="../art/tour/updates-cancel-code331-api34.png" alt="Cancel selected after scrolling to the last package at 200%"><br>Last package and Cancel</td>
  </tr>
</table>

## Home layouts

Open [Home layout](configuration.md#layout-and-focus) to try these options. These captures show Fire TV UI 1.164.0 on the Android TV API 34 emulator. Classic keeps the original layout shown above.

| Panorama | App wall |
| --- | --- |
| [![One app row below an open wallpaper area](../art/tour/panorama-code307.png)](../art/tour/panorama-code307.png) | [![Seven columns of apps with the full status bar](../art/tour/app-wall-code307.png)](../art/tour/app-wall-code307.png) |
| Scroll left and right through one row. | Scroll up and down through a compact grid. |

[View the layout picker](../art/tour/layouts-code307.png)

## Koi Pond wakes

Choose **Settings > Screensavers > Koi Pond > Preview**. Watch the water behind each fish as it turns or swims toward the surface. Press **Back** to return to the same button. Only **Set active** changes which screensaver starts when the TV is idle.

| Preview in Fire TV UI 1.187.0 | Live water in Koi Pond 1.4.0 |
| --- | --- |
| ![Koi Pond Preview button focused while Aquarium Live remains active](../art/tour/koi-list-code334-api34.png) | ![Koi swimming beneath ripples and lily pads](../art/tour/koi-wakes-code334-api34.png) |

Both captures are from Google TV API 34. [Adjust the water](screensaver-previews.md#koi-pond)

## Feeding koi

Open **Settings > Screensavers**, find Koi Pond and choose **Preview**. Press the D-pad to move the feeding spot and Select to call the koi. This Google TV API 34 preview shows Koi Pond 1.3.0. [Preview controls](screensaver-previews.md#koi-pond)

![Koi approaching the feeding spot on the right of the pond](../art/tour/koi-feeding-code322-api34.png)

## Koi Pond weather

[Connect a forecast](configuration.md#koi-pond-weather) to change the light and water in Koi Pond. These Google TV API 34 captures show Fire TV UI 1.175.0 with Koi Pond 1.2.0.

| Selected forecast | Preview during drizzle |
| --- | --- |
| ![Selected forecast with Use this forecast, Cancel and Stop sharing](../art/tour/pond-source-code320-api34.png) | ![Rain rings among swimming koi during drizzle](../art/tour/pond-rain-code320-api34.png) |

## Koi Pond live looks

In **Screensavers**, choose **Configure** on the Koi Pond row, then **Browse six live looks**. Use Left or Right to compare scenes. [Apply or undo a look](device-controls.md#screensavers) without changing which screensaver starts when the TV is idle.

| Fire TV UI 1.170.0 on Google TV API 34 | Koi Pond 1.1.0 on Fire TV |
| --- | --- |
| [![Configure selected beside Koi Pond](../art/tour/koi-configure-code314-api34.png)](../art/tour/koi-configure-code314-api34.png) | [![Maple rain in the live preview](../art/tour/koi-maple-1.1-firetv.png)](../art/tour/koi-maple-1.1-firetv.png) |

## Launcher history

[What's new in Fire TV UI](updates.md#launcher-history) on Google TV API 34. Selecting 1.168.0 as the previous version shows four newer releases through the installed 1.171.0.

<table><tr>
<td><a href="../art/tour/history-entry-code315-api34.png"><img src="../art/tour/history-entry-code315-api34.png" alt="Open launcher history in Updates"></a><br>Updates</td>
<td><a href="../art/tour/history-list-code315-api34.png"><img src="../art/tour/history-list-code315-api34.png" alt="Four releases since 1.168.0"></a><br>Filtered history</td>
<td><a href="../art/tour/history-details-code315-api34.png"><img src="../art/tour/history-details-code315-api34.png" alt="HDMI shortcut changes in 1.169.0"></a><br>Release details</td>
</tr></table>

## Startup focus

Fire TV UI 1.169.1 with App wall on Google TV API 34. [Status bar shortcuts](configuration.md#status-bar-shortcuts) keep focus when you move to them before the first apps appear.

<table><tr>
<td><a href="../art/tour/startup-tile-code313-api34.png"><img src="../art/tour/startup-tile-code313-api34.png" alt="First app selected"></a><br>First app selected</td>
<td><a href="../art/tour/startup-status-code313-api34.png"><img src="../art/tour/startup-status-code313-api34.png" alt="Launcher settings selected in the status bar"></a><br>Launcher settings selected in the status bar</td>
<td><a href="../art/tour/startup-panel-code313-api34.png"><img src="../art/tour/startup-panel-code313-api34.png" alt="Settings open over the app grid"></a><br>Settings open over the app grid</td>
</tr></table>

## HDMI shortcuts

Fire TV UI 1.169.0 on a physical Fire TV with four HDMI ports. [Pin a port](configuration.md#hdmi-shortcuts).

<table><tr>
<td><a href="../art/tour/hdmi-add-code312-firetv.png"><img src="../art/tour/hdmi-add-code312-firetv.png" alt="Edit shortcut shelf on Fire TV"></a><br>Edit shortcut shelf on Fire TV</td>
<td><a href="../art/tour/hdmi-picker-code312-firetv.png"><img src="../art/tour/hdmi-picker-code312-firetv.png" alt="HDMI input picker on Fire TV"></a><br>HDMI input picker on Fire TV</td>
<td><a href="../art/tour/hdmi-saved-code312-firetv.png"><img src="../art/tour/hdmi-saved-code312-firetv.png" alt="Saved HDMI shortcut on Fire TV"></a><br>Saved HDMI shortcut on Fire TV</td>
</tr></table>

## Shortcut shelf

Fire TV UI 1.168.0 on Google TV API 34 with the optional App wall layout. [Set up Menu on Home](configuration.md#shortcut-shelf).

<table><tr>
<td><a href="../art/tour/shelf-options-code311-api34.png"><img src="../art/tour/shelf-options-code311-api34.png" alt="Shortcut shelf choices"></a><br>Shortcut shelf choices</td>
<td><a href="../art/tour/shelf-home-code311-api34.png"><img src="../art/tour/shelf-home-code311-api34.png" alt="Apps and settings on the shortcut shelf"></a><br>Apps and settings on the shortcut shelf</td>
<td><a href="../art/tour/shelf-move-code311-api34.png"><img src="../art/tour/shelf-move-code311-api34.png" alt="Moving Network settings to a new position"></a><br>Moving Network settings to a new position</td>
</tr></table>

## Now Playing strip

Fire TV UI 1.167.0 on Google TV API 34 using a local test media session. [Choose a mode](configuration.md#now-playing-strip).

<table><tr>
<td><a href="../art/tour/playing-options-code310.png"><img src="../art/tour/playing-options-code310.png" alt="Now Playing strip choices"></a><br>Now Playing strip choices</td>
<td><a href="../art/tour/playing-track-code310.png"><img src="../art/tour/playing-track-code310.png" alt="Sample artwork, title and artist on Home"></a><br>Sample artwork, title and artist on Home</td>
<td><a href="../art/tour/playing-change-code310.png"><img src="../art/tour/playing-change-code310.png" alt="New track after a skip request"></a><br>New track after a skip request</td>
</tr></table>

## Video wallpaper recovery

A damaged video triggered this message on Google TV API 34. Home restored the last picture, a still from Koi Pond. [Choose a different wallpaper](backgrounds-and-overlays.md#custom-wallpaper)

![Home with the saved pond picture and a message confirming recovery](../art/tour/wallpaper-recovery-code319-api34.png)

## Wallpaper mode

Fire TV UI 1.166.0 on Google TV API 34. The custom image is a still captured from Koi Pond. [Set the delay](configuration.md#show-wallpaper-after).

<table><tr>
<td><a href="../art/tour/wallpaper-timer-code309.png"><img src="../art/tour/wallpaper-timer-code309.png" alt="Wallpaper delay options"></a><br>Wallpaper delay options</td>
<td><a href="../art/tour/wallpaper-dock-code309.png"><img src="../art/tour/wallpaper-dock-code309.png" alt="Panorama controls after Select"></a><br>Panorama controls after Select</td>
<td><a href="../art/tour/wallpaper-idle-code309.png"><img src="../art/tour/wallpaper-idle-code309.png" alt="Custom image with controls hidden"></a><br>Custom image with controls hidden</td>
</tr></table>

## Restore a Home grid

[Saved setups](saved-setups.md#apply-home-grid-only) lets you compare the grids before switching. Fire TV UI 1.181.0 on Google TV API 34.

| Choose the restore scope | Compare both grids |
| --- | --- |
| ![Apply Home grid only in the saved setup menu](../art/tour/grid-choice-code327-api34.png) | ![Switch from seven across in App wall to five across in Classic](../art/tour/grid-compare-code327-api34.png) |

## App wall columns

Select **Settings > UI settings > Layout and focus > Home layout > App wall**. Under **Apps per row in App wall**, choose five through ten. These Fire TV UI 1.183.0 captures show the same app selected on Google TV API 34.

| Five across | Ten across |
| --- | --- |
| ![Pipeworks Dream focused in a five-column grid](../art/tour/wall-five-code330-api34.png) | ![Pipeworks Dream wraps to two lines with ten columns](../art/tour/wall-ten-code330-api34.png) |

## Panorama row size

Choose **Settings > UI settings > Layout and focus > Home layout > Panorama**. Under **Visible apps in Panorama**, choose four through eight. Both captures show the first app selected on Google TV API 34 with Fire TV UI 1.182.0.

| Four across | Eight across |
| --- | --- |
| ![Four larger apps in the Panorama row](../art/tour/panorama-four-code329-api34.png) | ![Eight smaller apps in the same order](../art/tour/panorama-eight-code329-api34.png) |

## Panorama with widgets

Turn on **Settings > UI settings > Widgets > Enable widgets** in [Panorama](configuration.md#layout-and-focus). Press Up from the app row to reach your widgets. Both screenshots show Fire TV UI 1.181.1 on Google TV API 34.

| 1080p with default text | 720p with 200% text |
| --- | --- |
| ![Panorama app row below Hourly Forecast](../art/tour/panorama-widgets-code328-api34.png) | ![Large forecast text and the full dock on a smaller screen](../art/tour/panorama-large-code328-api34.png) |

## Wallpaper weather

[Wallpaper weather](configuration.md#wallpaper-weather) uses your Home forecast. These Google TV API 34 captures show the same photo and clock in Fire TV UI 1.180.0.

| Standard widget privacy | Hide details |
| --- | --- |
| ![Clock and date with drizzle and current temperature in Portland](../art/tour/wallpaper-weather-code326-api34.png) | ![Clock and date without the city or forecast](../art/tour/wallpaper-private-code326-api34.png) |

## Wallpaper clock

These Google TV API 34 captures show Fire TV UI 1.172.0 with a still pond wallpaper. Choose a delay under [Show wallpaper after](configuration.md#show-wallpaper-after) to reveal **Wallpaper clock**. All three positions support the date.

<table><tr>
<td><a href="../art/tour/clock-left-code316-api34.png"><img src="../art/tour/clock-left-code316-api34.png" alt="Time alone on the left"></a><br>Left</td>
<td><a href="../art/tour/clock-center-code316-api34.png"><img src="../art/tour/clock-center-code316-api34.png" alt="Clock and date in the center"></a><br>Center with date</td>
<td><a href="../art/tour/clock-right-code316-api34.png"><img src="../art/tour/clock-right-code316-api34.png" alt="Time and date on the right"></a><br>Right with date</td>
</tr></table>

## Current conditions

[Hourly Forecast](configuration.md#hourly-forecast) on Google TV API 34 running Fire TV UI 1.174.0. These captures show the same city and observation in both unit systems.

| Fahrenheit and mph | Celsius and km/h |
| --- | --- |
| [![Drizzle and wind in mph](../art/tour/forecast-us-code318-api34.png)](../art/tour/forecast-us-code318-api34.png) | [![Wind in km/h with Refresh selected](../art/tour/forecast-metric-code318-api34.png)](../art/tour/forecast-metric-code318-api34.png) |

## Status bar styles

[Choose a style](configuration.md#status-bar-style) to keep the clock and shortcuts visible against a photo. Both captures show the same wallpaper in Fire TV UI 1.179.0 on Google TV API 34.

| High contrast dark | High contrast light |
| --- | --- |
| ![White clock and shortcut icons on a dark bar](../art/tour/status-dark-code325-api34.png) | ![Dark clock and shortcut icons on a light bar](../art/tour/status-light-code325-api34.png) |

## Quick panel labels

[Open the quick panel](configuration.md#status-bar-shortcuts) from the minimal clock. Fire TV UI 1.178.1 on Google TV API 34 shows the full shortcut labels and date at both sizes.

| 1080p with default text | 720p with 200% text |
| --- | --- |
| ![Full Preferences label with remote focus](../art/tour/quick-panel-code324-api34.png) | ![Full Accessibility label and date on a 720p display](../art/tour/quick-panel-large-code324-api34.png) |

## Setup health

[Check your setup](device-controls.md#setup-health) in Fire TV UI 1.178.0. These Google TV API 34 examples show different Home destinations and the screensaver permission dialog at 200% text size.

| Home routing | Permission help at 720p |
| --- | --- |
| ![Setup health comparing the saved choice and Android Home destination](../art/tour/setup-health-code323-api34.png) | ![Confirmation that screensaver permission has already been granted](../art/tour/setup-health-large-code323-api34.png) |

## Kodi players

[Open Kodi players](device-controls.md#kodi-players) to check the two installations independently. These Google TV API 34 emulator captures use test packages with example version numbers. The second screen shows the disabled test package at 200% font scale and 720p.

| Launch and settings | Disabled app |
| --- | --- |
| ![Kodi test package with Open and App info actions](../art/tour/kodi-players-code321-api34.png) | ![Disabled Kodi FEL test package with App info available](../art/tour/kodi-large-code321-api34.png) |

## Video decoders

Fire TV UI 1.173.0 on a Fire TV Edition running Fire OS API 30. This TV lists five hardware Dolby Vision decoders. Its AV1 hardware and software decoders report different frame rates. These readings do not verify playback of a particular file.

| Dolby Vision and HEVC | AV1, VP9 and AVC |
| --- | --- |
| [![Five Dolby Vision decoders on Fire TV](../art/tour/decoder-display-code317-firetv.png)](../art/tour/decoder-display-code317-firetv.png) | [![Hardware and software decoder modes on Fire TV](../art/tour/decoder-scroll-code317-firetv.png)](../art/tour/decoder-scroll-code317-firetv.png) |

Fire TV UI 1.173.0 on the Google TV API 34 emulator. The [Decoders tab](device-controls.md#playback-capabilities) lists each implementation separately. Scroll down to compare the two VP9 decoders. The results describe the emulator and will vary on a physical TV.

| Codec list | Additional decoders |
| --- | --- |
| [![Dolby Vision, HEVC, AV1 and VP9 on Google TV](../art/tour/decoder-list-code317-api34.png)](../art/tour/decoder-list-code317-api34.png) | [![Different mode reports for the two VP9 implementations](../art/tour/decoder-modes-code317-api34.png)](../art/tour/decoder-modes-code317-api34.png) |

## Playback capabilities

These 1.165.0 captures show the [playback report](device-controls.md#playback-capabilities) on a physical Fire TV Edition running Fire OS API 30. They show the display mode and available formats Android reports. Confirm actual playback on your receiver.

| Display | Audio | Players |
| --- | --- | --- |
| [![Display mode at 3840 by 2160 with four HDR types](../art/tour/playback-display-code308-firetv.png)](../art/tour/playback-display-code308-firetv.png) | [![Speaker formats, sample rates and channel counts](../art/tour/playback-audio-code308-firetv.png)](../art/tour/playback-audio-code308-firetv.png) | [![Fire TV model, firmware build and Kodi checks](../art/tour/playback-players-code308-firetv.png)](../art/tour/playback-players-code308-firetv.png) |

The API 34 TV emulator below supplies fewer values. An empty list means Android did not specify the formats.

| Display | Audio | Players |
| --- | --- | --- |
| ![Display mode, HDR types and refresh rates](../art/tour/playback-display-code308.png) | ![Available audio outputs](../art/tour/playback-audio-code308.png) | ![Device build and separate Kodi installations](../art/tour/playback-players-code308.png) |

## Home and settings

These 1920 × 1080 screenshots show Fire TV UI 1.154.0 on a physical Fire TV. Select an image to open it at full size. [Follow the navigation tree](navigation.md) to find each screen.

<table>
  <tr>
    <td width="50%"><a href="../art/tour/home-code297.png"><img src="../art/tour/home-code297.png" alt="Favorites, apps and HDMI inputs on Home"></a><br>Favorites, apps and HDMI inputs on Home</td>
    <td width="50%"><a href="../art/tour/settings-code297.png"><img src="../art/tour/settings-code297.png" alt="Settings alongside the app grid"></a><br>Settings alongside the app grid</td>
  </tr>
  <tr>
    <td width="50%"><a href="../art/tour/ui-code297.png"><img src="../art/tour/ui-code297.png" alt="UI settings for apps, widgets, cards and layout"></a><br>UI settings for apps, widgets, cards and layout</td>
    <td width="50%"><a href="../art/tour/updates-code297.png"><img src="../art/tour/updates-code297.png" alt="More Settings rows below Startup and protection"></a><br>More Settings rows below Startup and protection</td>
  </tr>
</table>

## Customize Home

Open **Theme and wallpaper** for the background and icon pack. Open **UI settings** to adjust individual icons, highlight colors and featured cards.

<table>
  <tr>
    <td width="50%"><a href="../art/tour/theme-code297.png"><img src="../art/tour/theme-code297.png" alt="Theme, wallpaper and icon pack choices"></a><br>Theme, wallpaper and icon pack choices</td>
    <td width="50%"><a href="../art/tour/icons-code297.png"><img src="../art/tour/icons-code297.png" alt="Icon shape, focus border and highlight color"></a><br>Icon shape, focus border and highlight color</td>
  </tr>
  <tr>
    <td width="50%"><a href="../art/tour/cards-code297.png"><img src="../art/tour/cards-code297.png" alt="Featured cards and channel controls"></a><br>Featured cards and channel controls</td>
    <td width="50%"><a href="../art/tour/library-code297.png"><img src="../art/tour/library-code297.png" alt="Screensaver previews and activation controls"></a><br>Screensaver previews and activation controls</td>
  </tr>
</table>

[Explore featured cards](featured-cards.md) | [Browse the screensaver gallery](screensaver-gallery.md)

## Remote shortcuts

<table>
  <tr>
    <td width="50%"><a href="../art/tour/chosen-code297.png"><img src="../art/tour/chosen-code297.png" alt="Remote buttons under Remote controls"></a><br>Remote buttons under Remote controls</td>
    <td width="50%"><a href="../art/tour/buttons-code297.png"><img src="../art/tour/buttons-code297.png" alt="One-time setup prompt on an Amazon remote"></a><br>One-time setup prompt on an Amazon remote</td>
  </tr>
</table>

The setup prompt appears before the shortcut layout is enabled. [See how to assign Disney+ to Plex](device-controls.md#remote-buttons), including the app picker and test result.

<details>
<summary>Historical screenshots and test captures</summary>

## Historical stable 1.73.2 interface

Fire TV UI 1.73.2 (code 201) on Google TV API 34 at 1920x1080. The Settings menu uses the High contrast preset. UI settings is shown at 200% text.

<table>
  <tr>
    <td><img src="../art/screenshots/settings-contrast-ui1732-code201-api34.png" alt="Fire TV UI 1.73.2 High contrast in Settings with UI settings focused"><br>High contrast in Settings with UI settings focused</td>
    <td><img src="../art/screenshots/large-contrast-ui1732-code201-api34.png" alt="Fire TV UI 1.73.2 Layout and focus selected at 200% text"><br>Layout and focus selected at 200% text</td>
    <td><img src="../art/screenshots/home-ui1732-code201-api34.png" alt="Fire TV UI 1.73.2 Home with the High contrast preset"><br>Home with the High contrast preset</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1732-code201-provenance.json) include APK and image hashes. See [Appearance presets](backgrounds-and-overlays.md#appearance-presets) and the [upgrade guide](releases/v1.73.2.md).

## Historical stable 1.73.1 interface

Fire TV UI 1.73.1 (code 200) on Google TV API 34 at 1920x1080. App Manager is shown at 200% and 100% with the first row focused.

<table>
  <tr>
    <td><img src="../art/screenshots/apps-large-ui1731-code200-api34.png" alt="Fire TV UI 1.73.1 App Manager with the Apps heading at 200% text"><br>App Manager with the Apps heading at 200% text</td>
    <td><img src="../art/screenshots/apps-normal-ui1731-code200-api34.png" alt="Fire TV UI 1.73.1 App Manager at 100% text"><br>App Manager at 100% text</td>
    <td><img src="../art/screenshots/home-ui1731-code200-api34.png" alt="Fire TV UI 1.73.1 Home after leaving App Manager"><br>Home after leaving App Manager</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1731-code200-provenance.json) include APK and image hashes. See [App Manager](configuration.md#app-manager) and the [upgrade guide](releases/v1.73.1.md).

## Historical stable 1.73.0 interface

Fire TV UI 1.73.0 (code 199) on Google TV API 34 at 1920x1080. The picker and Layout and focus use 200% text. Home follows the TV at 100%.

<table>
  <tr>
    <td><img src="../art/screenshots/text-size-ui1730-code199-api34.png" alt="Fire TV UI 1.73.0 Text size choices with 200% selected"><br>Text size choices with 200% selected</td>
    <td><img src="../art/screenshots/large-layout-ui1730-code199-api34.png" alt="Fire TV UI 1.73.0 Layout and focus at 200%"><br>Layout and focus at 200%</td>
    <td><img src="../art/screenshots/home-ui1730-code199-api34.png" alt="Fire TV UI 1.73.0 Home with Follow TV restored"><br>Home with Follow TV restored</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1730-code199-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.73.0.md).

## Historical stable 1.72.5 interface

Fire TV UI 1.72.5 (code 198) on Google TV API 34 at 1920x1080. The column picker marks the active preset. The App Manager example shows a pending change before Save.

<table>
  <tr>
    <td><img src="../art/screenshots/grid-choice-ui1725-code198-api34.png" alt="Fire TV UI 1.72.5 Apps per row with the current preset selected"><br>Apps per row with the current preset selected</td>
    <td><img src="../art/screenshots/manager-choice-ui1725-code198-api34.png" alt="Fire TV UI 1.72.5 App Manager with YouTube selected for hiding"><br>App Manager with YouTube selected for hiding</td>
    <td><img src="../art/screenshots/home-ui1725-code198-api34.png" alt="Fire TV UI 1.72.5 Home after showing YouTube again"><br>Home after showing YouTube again</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1725-code198-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.72.5.md).

## Historical stable 1.72.4 interface

Fire TV UI 1.72.4 (code 197) on Google TV API 34 at 1920x1080. Eight temporary setups were used to check a scrolled list. The example shows the sixth entry after reopening Saved setups.

<table>
  <tr>
    <td><img src="../art/screenshots/setup-return-ui1724-code197-api34.png" alt="Fire TV UI 1.72.4 Sixth setup still selected after reopening the list"><br>Sixth setup still selected after reopening the list</td>
    <td><img src="../art/screenshots/theme-return-ui1724-code197-api34.png" alt="Fire TV UI 1.72.4 Theme and wallpaper with Saved setups still selected"><br>Theme and wallpaper with Saved setups still selected</td>
    <td><img src="../art/screenshots/home-ui1724-code197-api34.png" alt="Fire TV UI 1.72.4 Home with Settings, YouTube and Play Store"><br>Home with Settings, YouTube and Play Store</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1724-code197-provenance.json) include APK and image hashes. See [Backgrounds and saved setups](configuration.md#backgrounds-and-saved-setups) and the [upgrade guide](releases/v1.72.4.md).

## Historical stable 1.72.3 interface

Fire TV UI 1.72.3 (code 196) on Google TV API 34 at 1920x1080. The Settings panel uses 200% system text in both examples. Home shows the restored system text size.

<table>
  <tr>
    <td><img src="../art/screenshots/settings-last-ui1723-code196-api34.png" alt="Fire TV UI 1.72.3 Settings with Network and IP in focus at 200% text"><br>Settings with Network and IP in focus at 200% text</td>
    <td><img src="../art/screenshots/settings-updates-ui1723-code196-api34.png" alt="Fire TV UI 1.72.3 Updates one row above Network and IP"><br>Updates one row above Network and IP</td>
    <td><img src="../art/screenshots/home-ui1723-code196-api34.png" alt="Fire TV UI 1.72.3 Home with Settings, YouTube and Play Store"><br>Home with Settings, YouTube and Play Store</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1723-code196-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.72.3.md).

## Historical stable 1.72.2 interface

Fire TV UI 1.72.2 (code 195) on Google TV API 34 at 1920x1080. The app menu captures use 200% system text. Home shows the original text size after the test.

<table>
  <tr>
    <td><img src="../art/screenshots/menu-pin-ui1722-code195-api34.png" alt="Fire TV UI 1.72.2 App PIN in focus at 200% text"><br>App PIN in focus at 200% text</td>
    <td><img src="../art/screenshots/menu-top-ui1722-code195-api34.png" alt="Fire TV UI 1.72.2 Move App after returning to the top at 200% text"><br>Move App after returning to the top at 200% text</td>
    <td><img src="../art/screenshots/home-ui1722-code195-api34.png" alt="Fire TV UI 1.72.2 Home with Settings, YouTube and Play Store"><br>Home with Settings, YouTube and Play Store</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1722-code195-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.72.2.md).

## Historical stable 1.72.1 interface

Fire TV UI 1.72.1 (code 194) on Google TV API 34 at 1920x1080. The signed upgrade went through one intermediate build. Trails and local.tv.missing are emulator test apps without TV artwork.

<table>
  <tr>
    <td><img src="../art/screenshots/fallback-name-ui1721-code194-api34.png" alt="Fire TV UI 1.72.1 Trails using its application name beside the default icon"><br>Trails using its application name beside the default icon</td>
    <td><img src="../art/screenshots/package-name-ui1721-code194-api34.png" alt="Fire TV UI 1.72.1 A package name in place of two blank labels"><br>A package name in place of two blank labels</td>
    <td><img src="../art/screenshots/home-ui1721-code194-api34.png" alt="Fire TV UI 1.72.1 Home with Settings, YouTube and Play Store"><br>Home with Settings, YouTube and Play Store</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1721-code194-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.72.1.md).

## Historical stable 1.72.0 interface

Fire TV UI 1.72.0 (code 193) on Google TV API 34 at 1920x1080. The signed upgrade went through one intermediate build. The keypad shows a test app on the emulator. The folder prompt uses a separate PIN.

<table>
  <tr>
    <td><img src="../art/screenshots/app-pin-ui1720-code193-api34.png" alt="Fire TV UI 1.72.0 App PIN keypad for the TV entry test app"><br>App PIN keypad for the TV entry test app</td>
    <td><img src="../art/screenshots/folder-pin-ui1720-code193-api34.png" alt="Fire TV UI 1.72.0 Separate PIN prompt for the Media folder"><br>Separate PIN prompt for the Media folder</td>
    <td><img src="../art/screenshots/home-ui1720-code193-api34.png" alt="Fire TV UI 1.72.0 Home with Settings, YouTube and Play Store"><br>Home with Settings, YouTube and Play Store</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1720-code193-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.72.0.md).

## Historical stable 1.71.10 interface

Fire TV UI 1.71.10 (code 192) on Google TV API 34 at 1920x1080. The signed upgrade included one intermediate build. The Media folder returned when the two Hide checkmarks were cleared and saved.

<table>
  <tr>
    <td><img src="../art/screenshots/hidden-members-ui17110-code192-api34.png" alt="Fire TV UI 1.71.10 App Manager with both Media apps hidden"><br>App Manager with both Media apps hidden</td>
    <td><img src="../art/screenshots/folder-members-ui17110-code192-api34.png" alt="Fire TV UI 1.71.10 The restored folder with Google Play first"><br>The restored folder with Google Play first</td>
    <td><img src="../art/screenshots/home-ui17110-code192-api34.png" alt="Fire TV UI 1.71.10 Home with Media restored beside Settings"><br>Home with Media restored beside Settings</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui17110-code192-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.71.10.md).

## Historical stable 1.71.9 interface

Fire TV UI 1.71.9 (code 191) on Google TV API 34 at 1920x1080. These captures show one app inside Media and two inside Utilities. The signed upgrade included two intermediate test builds.

<table>
  <tr>
    <td><img src="../art/screenshots/folder-open-ui1719-code191-api34.png" alt="Fire TV UI 1.71.9 Utilities open with Settings and Google Play"><br>Utilities open with Settings and Google Play</td>
    <td><img src="../art/screenshots/folder-return-ui1719-code191-api34.png" alt="Fire TV UI 1.71.9 Focus back on Utilities after closing the folder"><br>Focus back on Utilities after closing the folder</td>
    <td><img src="../art/screenshots/home-ui1719-code191-api34.png" alt="Fire TV UI 1.71.9 Home with labeled Media and Utilities folders"><br>Home with labeled Media and Utilities folders</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1719-code191-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.71.9.md).

## Historical stable 1.71.8 interface

Fire TV UI 1.71.8 (code 190) on Google TV API 34 at 1920x1080. The same Google TV emulator shows the app before saving, after hiding and after restoring it. HDMI entries were in the saved layout only.

<table>
  <tr>
    <td><img src="../art/screenshots/hide-app-ui1718-code190-api34.png" alt="Fire TV UI 1.71.8 YouTube selected for hiding in App Manager"><br>YouTube selected for hiding in App Manager</td>
    <td><img src="../art/screenshots/hidden-app-ui1718-code190-api34.png" alt="Fire TV UI 1.71.8 Home after hiding YouTube"><br>Home after hiding YouTube</td>
    <td><img src="../art/screenshots/home-ui1718-code190-api34.png" alt="Fire TV UI 1.71.8 Home after showing YouTube again"><br>Home after showing YouTube again</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1718-code190-provenance.json) include APK and image hashes. See [App Manager](configuration.md#app-manager) and the [upgrade guide](releases/v1.71.8.md).

## Historical stable 1.71.7 interface

Fire TV UI 1.71.7 (code 189) on Google TV API 34 at 1920x1080. Tools contains Settings. The sample app has one TV shortcut and a second launcher entry. The emulator has no HDMI ports.

<table>
  <tr>
    <td><img src="../art/screenshots/folder-name-ui1717-code189-api34.png" alt="Fire TV UI 1.71.7 Naming a new folder Tools while an app is unavailable"><br>Naming a new folder Tools while an app is unavailable</td>
    <td><img src="../art/screenshots/tools-ui1717-code189-api34.png" alt="Fire TV UI 1.71.7 Tools replacing Settings before the app returns"><br>Tools replacing Settings before the app returns</td>
    <td><img src="../art/screenshots/home-ui1717-code189-api34.png" alt="Fire TV UI 1.71.7 Home with Tools first and the reinstalled sample app second"><br>Home with Tools first and the reinstalled sample app second</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1717-code189-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.71.7.md).

## Historical stable 1.71.6 interface

Fire TV UI 1.71.6 (code 188) on Google TV API 34 at 1920x1080. Media contains YouTube. These captures show remote moves on a Google TV emulator without physical inputs.

<table>
  <tr>
    <td><img src="../art/screenshots/move-folder-ui1716-code188-api34.png" alt="Fire TV UI 1.71.6 Move Folder selected for Media"><br>Move Folder selected for Media</td>
    <td><img src="../art/screenshots/folder-first-ui1716-code188-api34.png" alt="Fire TV UI 1.71.6 Media in the first position after restarting Home"><br>Media in the first position after restarting Home</td>
    <td><img src="../art/screenshots/home-ui1716-code188-api34.png" alt="Fire TV UI 1.71.6 Home with Google Play moved ahead of Media and Settings"><br>Home with Google Play moved ahead of Media and Settings</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1716-code188-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.71.6.md).

## Historical stable 1.71.5 interface

Fire TV UI 1.71.5 (code 187) on Google TV API 34 at 1920x1080. The signed upgrade included an intermediate test build. The two Home layouts show distinct saved orders on the same emulator.

<table>
  <tr>
    <td><img src="../art/screenshots/shortcut-menu-ui1715-code187-api34.png" alt="Fire TV UI 1.71.5 Move App selected on the YouTube tile"><br>Move App selected on the YouTube tile</td>
    <td><img src="../art/screenshots/original-order-ui1715-code187-api34.png" alt="Fire TV UI 1.71.5 Home after restoring the initial order"><br>Home after restoring the initial order</td>
    <td><img src="../art/screenshots/home-ui1715-code187-api34.png" alt="Fire TV UI 1.71.5 Home with YouTube in the first saved position"><br>Home with YouTube in the first saved position</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1715-code187-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.71.5.md).

## Historical stable 1.71.4 interface

Fire TV UI 1.71.4 (code 186) on Google TV API 34 at 1920x1080. The test device checked Fire TV UI and Aerial Views individually before publication. The launcher was newer than the published version at capture time.

<table>
  <tr>
    <td><img src="../art/screenshots/update-list-ui1714-code186-api34.png" alt="Fire TV UI 1.71.4 Individual app checks in Updates"><br>Individual app checks in Updates</td>
    <td><img src="../art/screenshots/update-focus-ui1714-code186-api34.png" alt="Fire TV UI 1.71.4 Install update selected after an individual check"><br>Install update selected after an individual check</td>
    <td><img src="../art/screenshots/home-ui1714-code186-api34.png" alt="Fire TV UI 1.71.4 Home with Settings, YouTube and Google Play"><br>Home with Settings, YouTube and Google Play</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1714-code186-provenance.json) include APK and image hashes. See [Fire TV UI releases](updates.md#fire-tv-ui-releases) and the [upgrade guide](releases/v1.71.4.md).

## Historical stable 1.71.3 interface

Fire TV UI 1.71.3 (code 185) on Google TV API 34 at 1920x1080. The confirmation shows which Downloads file will be used.

<table>
  <tr>
    <td><img src="../art/screenshots/transfer-check-ui1713-code185-api34.png" alt="Fire TV UI 1.71.3 Confirmation for a backup sent from a computer"><br>Confirmation for a backup sent from a computer</td>
    <td><img src="../art/screenshots/local-check-ui1713-code185-api34.png" alt="Fire TV UI 1.71.3 Confirmation for the saved TV backup"><br>Confirmation for the saved TV backup</td>
    <td><img src="../art/screenshots/home-ui1713-code185-api34.png" alt="Fire TV UI 1.71.3 Home with Settings, YouTube and Google Play"><br>Home with Settings, YouTube and Google Play</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1713-code185-provenance.json) include APK and image hashes. See [Persistent TV backups](device-controls.md#persistent-tv-backups) and the [upgrade guide](releases/v1.71.3.md).

## Historical stable 1.71.2 interface

Fire TV UI 1.71.2 (code 184) on Google TV API 34 at 1920x1080. The wallpaper menu contains the video selection and the saved layout controls.

<table>
  <tr>
    <td><img src="../art/screenshots/wallpaper-menu-ui1712-code184-api34.png" alt="Fire TV UI 1.71.2 Custom Video and Saved setups in the wallpaper menu"><br>Custom Video and Saved setups in the wallpaper menu</td>
    <td><img src="../art/screenshots/save-layout-ui1712-code184-api34.png" alt="Fire TV UI 1.71.2 Save current setup selected"><br>Save current setup selected</td>
    <td><img src="../art/screenshots/home-ui1712-code184-api34.png" alt="Fire TV UI 1.71.2 Home with Settings, YouTube and Google Play"><br>Home with Settings, YouTube and Google Play</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1712-code184-provenance.json) include APK and image hashes. See [Saved setups](saved-setups.md) and the [upgrade guide](releases/v1.71.2.md).

## Historical stable 1.71.1 interface

Fire TV UI 1.71.1 (code 183) on Google TV API 34 at 1920x1080. The settings screens show where to save a layout.

<table>
  <tr>
    <td><img src="../art/screenshots/saved-setups-ui1711-code183-api34.png" alt="Fire TV UI 1.71.1 Save current setup selected"><br>Save current setup selected</td>
    <td><img src="../art/screenshots/theme-settings-ui1711-code183-api34.png" alt="Fire TV UI 1.71.1 Saved setups in Theme and wallpaper"><br>Saved setups in Theme and wallpaper</td>
    <td><img src="../art/screenshots/home-ui1711-code183-api34.png" alt="Fire TV UI 1.71.1 Home with Settings, YouTube and Google Play"><br>Home with Settings, YouTube and Google Play</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1711-code183-provenance.json) include APK and image hashes. See [Saved setups](saved-setups.md) and the [upgrade guide](releases/v1.71.1.md).

## Historical stable 1.71.0 interface

Fire TV UI 1.71.0 (code 182) on Google TV API 34 at 1920x1080. The emulator has no linked Plex account. The library screen shows the setup path.

<table>
  <tr>
    <td><img src="../art/screenshots/plex-connection-ui1710-code182-api34.png" alt="Fire TV UI 1.71.0 Personal Plex library settings before connecting"><br>Personal Plex library settings before connecting</td>
    <td><img src="../art/screenshots/plex-library-ui1710-code182-api34.png" alt="Fire TV UI 1.71.0 Plex library entry in Featured cards"><br>Plex library entry in Featured cards</td>
    <td><img src="../art/screenshots/home-ui1710-code182-api34.png" alt="Fire TV UI 1.71.0 Home with Settings, YouTube and Google Play"><br>Home with Settings, YouTube and Google Play</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1710-code182-provenance.json) include APK and image hashes. See [Personal Plex server](featured-cards.md#personal-plex-server) and the [upgrade guide](releases/v1.71.0.md).

## Historical stable 1.70.0 interface

Fire TV UI 1.70.0 (code 181) on Google TV API 34 at 1920x1080. The signed upgrade included an intermediate test build. Sample TV is a test provider.

<table>
  <tr>
    <td><img src="../art/screenshots/reserved-setting-ui1700-code181-api34.png" alt="Fire TV UI 1.70.0 Reserve space for hidden or unavailable feeds"><br>Reserve space for hidden or unavailable feeds</td>
    <td><img src="../art/screenshots/returned-feed-ui1700-code181-api34.png" alt="Fire TV UI 1.70.0 Sample TV back in its saved position"><br>Sample TV back in its saved position</td>
    <td><img src="../art/screenshots/home-ui1700-code181-api34.png" alt="Fire TV UI 1.70.0 Home with a reserved card position"><br>Home with a reserved card position</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1700-code181-provenance.json) include APK and image hashes. See [Arrange widgets and cards](featured-cards.md#arrange-widgets-and-cards) and the [upgrade guide](releases/v1.70.0.md).

## Historical stable 1.69.3 interface

Fire TV UI 1.69.3 (code 180) on Google TV API 34 at 1920x1080. The menu opens with a long press. The icon picker opens with the next Select.

<table>
  <tr>
    <td><img src="../art/screenshots/change-icon-action-ui1693-code180-api34.png" alt="Fire TV UI 1.69.3 Change Icon selected in the app menu"><br>Change Icon selected in the app menu</td>
    <td><img src="../art/screenshots/single-select-ui1693-code180-api34.png" alt="Fire TV UI 1.69.3 Icon picker after one Select press"><br>Icon picker after one Select press</td>
    <td><img src="../art/screenshots/home-ui1693-code180-api34.png" alt="Fire TV UI 1.69.3 Home with YouTube focused"><br>Home with YouTube focused</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1693-code180-provenance.json) include APK and image hashes. See [App hover and focus](configuration.md#app-hover-and-focus) and the [upgrade guide](releases/v1.69.3.md).

## Historical stable 1.69.2 interface

Fire TV UI 1.69.2 (code 179) on Google TV API 34 at 1920x1080. The example uses a personal image from the emulator. The moved tile keeps its position after restoring the original artwork.

<table>
  <tr>
    <td><img src="../art/screenshots/restore-factory-ui1692-code179-api34.png" alt="Fire TV UI 1.69.2 Use factory icon selected for a customized tile"><br>Use factory icon selected for a customized tile</td>
    <td><img src="../art/screenshots/personal-icon-ui1692-code179-api34.png" alt="Fire TV UI 1.69.2 Moved YouTube tile with a test image after upgrade"><br>Moved YouTube tile with a test image after upgrade</td>
    <td><img src="../art/screenshots/home-ui1692-code179-api34.png" alt="Fire TV UI 1.69.2 Home after restoring the YouTube icon in its new position"><br>Home after restoring the YouTube icon in its new position</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1692-code179-provenance.json) include APK and image hashes. See [Icon styles](configuration.md#icon-styles) and the [upgrade guide](releases/v1.69.2.md).

## Historical stable 1.69.1 interface

Fire TV UI 1.69.1 (code 178) on Google TV API 34 at 1920x1080. The signed upgrade went through a test build. The app menu and Home captures show the final build.

<table>
  <tr>
    <td><img src="../art/screenshots/app-menu-ui1691-code178-api34.png" alt="Fire TV UI 1.69.1 App menu before pressing Home"><br>App menu before pressing Home</td>
    <td><img src="../art/screenshots/home-return-ui1691-code178-api34.png" alt="Fire TV UI 1.69.1 Home after three rapid presses"><br>Home after three rapid presses</td>
    <td><img src="../art/screenshots/home-ui1691-code178-api34.png" alt="Fire TV UI 1.69.1 Home with Settings selected"><br>Home with Settings selected</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1691-code178-provenance.json) include APK and image hashes. See [Home button](configuration.md#home-button) and the [upgrade guide](releases/v1.69.1.md).

## Historical stable 1.69.0 interface

Fire TV UI 1.69.0 (code 177) on Google TV API 34 at 1920x1080. Help includes offline example images. Press Right on supported topics to reach live settings.

<table>
  <tr>
    <td><img src="../art/screenshots/help-topics-ui1690-code177-api34.png" alt="Fire TV UI 1.69.0 Help with App focus selected and remote controls below the example"><br>Help with App focus selected and remote controls below the example</td>
    <td><img src="../art/screenshots/help-credits-ui1690-code177-api34.png" alt="Fire TV UI 1.69.0 Offline software credits and license reader"><br>Offline software credits and license reader</td>
    <td><img src="../art/screenshots/home-ui1690-code177-api34.png" alt="Fire TV UI 1.69.0 Home with the default app row and widgets off"><br>Home with the default app row and widgets off</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1690-code177-provenance.json) include APK and image hashes. See [Help](configuration.md#help) and the [upgrade guide](releases/v1.69.0.md).

## Historical stable 1.68.0 interface

Fire TV UI 1.68.0 (code 176) on Google TV API 34 at 1920x1080. Sample TV provided six titles for genre discovery. The GitHub widget shows a feed headline.

<table>
  <tr>
    <td><img src="../art/screenshots/genre-collections-ui1680-code176-api34.png" alt="Fire TV UI 1.68.0 Genre collections and current match counts"><br>Genre collections and current match counts</td>
    <td><img src="../art/screenshots/genre-exclusions-ui1680-code176-api34.png" alt="Fire TV UI 1.68.0 Comedy excluded and Drama included"><br>Comedy excluded and Drama included</td>
    <td><img src="../art/screenshots/home-ui1680-code176-api34.png" alt="Fire TV UI 1.68.0 Home with What to Watch and Calendar Agenda"><br>Home with What to Watch and Calendar Agenda</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1680-code176-provenance.json) include APK and image hashes. See [What to Watch](configuration.md#what-to-watch) and the [upgrade guide](releases/v1.68.0.md).

## Historical stable 1.67.0 interface

Fire TV UI 1.67.0 (code 175) on Google TV API 34 at 1920x1080. A test app supplied the ratings. The GitHub widget shows a feed headline.

<table>
  <tr>
    <td><img src="../art/screenshots/rating-details-ui1670-code175-api34.png" alt="Fire TV UI 1.67.0 Rating source and votes for a sample movie"><br>Rating source and votes for a sample movie</td>
    <td><img src="../art/screenshots/star-rating-ui1670-code175-api34.png" alt="Fire TV UI 1.67.0 Star rating and percentage used for filters"><br>Star rating and percentage used for filters</td>
    <td><img src="../art/screenshots/home-ui1670-code175-api34.png" alt="Fire TV UI 1.67.0 Home with What to Watch beside the clock"><br>Home with What to Watch beside the clock</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1670-code175-provenance.json) include APK and image hashes. See [What to Watch](configuration.md#what-to-watch) and the [upgrade guide](releases/v1.67.0.md).

## Historical stable 1.66.0 interface

Fire TV UI 1.66.0 (code 174) on Google TV API 34 at 1920x1080. Sample TV supplied the example movies and shows. The GitHub feed on Home shows the previous release headline.

<table>
  <tr>
    <td><img src="../art/screenshots/watch-picks-ui1660-code174-api34.png" alt="Fire TV UI 1.66.0 Watch Next matches ranked by genres you liked"><br>Watch Next matches ranked by genres you liked</td>
    <td><img src="../art/screenshots/like-title-ui1660-code174-api34.png" alt="Fire TV UI 1.66.0 Like for similar picks on a sample show"><br>Like for similar picks on a sample show</td>
    <td><img src="../art/screenshots/home-ui1660-code174-api34.png" alt="Fire TV UI 1.66.0 Home with the What to Watch widget"><br>Home with the What to Watch widget</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1660-code174-provenance.json) include APK and image hashes. See [What to Watch](configuration.md#what-to-watch) and the [upgrade guide](releases/v1.66.0.md).

## Historical stable 1.65.0 interface

Fire TV UI 1.65.0 (code 173) on Google TV API 34 at 1920x1080. These examples use a test calendar, sample tasks and the public release feed. Opening a widget still reveals its details.

<table>
  <tr>
    <td><img src="../art/screenshots/widget-privacy-ui1650-code173-api34.png" alt="Fire TV UI 1.65.0 Widget privacy choices in Layout and focus"><br>Widget privacy choices in Layout and focus</td>
    <td><img src="../art/screenshots/hidden-widgets-ui1650-code173-api34.png" alt="Fire TV UI 1.65.0 Personal widgets with details hidden after restart"><br>Personal widgets with details hidden after restart</td>
    <td><img src="../art/screenshots/home-ui1650-code173-api34.png" alt="Fire TV UI 1.65.0 Home showing counts for feeds, calendars and reminders"><br>Home showing counts for feeds, calendars and reminders</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1650-code173-provenance.json) include APK and image hashes. See [Widget privacy](configuration.md#widget-privacy) and the [upgrade guide](releases/v1.65.0.md).

## Historical stable 1.64.0 interface

Fire TV UI 1.64.0 (code 172) on Google TV API 34 at 1920x1080. The 1.63.0 headline was the latest published release when these 1.64.0 screenshots were taken.

<table>
  <tr>
    <td><img src="../art/screenshots/custom-feed-ui1640-code172-api34.png" alt="Fire TV UI 1.64.0 Custom feed showing GitHub release titles"><br>Custom feed showing GitHub release titles</td>
    <td><img src="../art/screenshots/saved-titles-ui1640-code172-api34.png" alt="Fire TV UI 1.64.0 Saved titles after a download timeout"><br>Saved titles after a download timeout</td>
    <td><img src="../art/screenshots/home-ui1640-code172-api34.png" alt="Fire TV UI 1.64.0 Home with the GitHub release feed"><br>Home with the GitHub release feed</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1640-code172-provenance.json) include APK and image hashes. See [Custom feed](configuration.md#custom-feed) and the [upgrade guide](releases/v1.64.0.md).

## Historical stable 1.63.0 interface

Fire TV UI 1.63.0 (code 171) on Google TV API 34 at 1920x1080. The emulator ran the Android audio track with host audio disabled. A separate local test app requested audio focus.

<table>
  <tr>
    <td><img src="../art/screenshots/ambient-audio-ui1630-code171-api34.png" alt="Fire TV UI 1.63.0 Rolling surf with a one-minute stop timer"><br>Rolling surf with a one-minute stop timer</td>
    <td><img src="../art/screenshots/ambient-focus-ui1630-code171-api34.png" alt="Fire TV UI 1.63.0 Ambient audio stopped when another app took audio focus"><br>Ambient audio stopped when another app took audio focus</td>
    <td><img src="../art/screenshots/home-ui1630-code171-api34.png" alt="Fire TV UI 1.63.0 Home with Ambient audio and Breathing break"><br>Home with Ambient audio and Breathing break</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1630-code171-provenance.json) include APK and image hashes. See [Ambient audio](configuration.md#ambient-audio) and the [upgrade guide](releases/v1.63.0.md).

## Historical stable 1.62.0 interface

Fire TV UI 1.62.0 (code 170) on Google TV API 34 at 1920x1080. The circle stays still by default. The two examples show optional animation and the reduced motion setting.

<table>
  <tr>
    <td><img src="../art/screenshots/breathing-break-ui1620-code170-api34.png" alt="Fire TV UI 1.62.0 Breathing break with optional circle motion"><br>Breathing break with optional circle motion</td>
    <td><img src="../art/screenshots/breathing-still-ui1620-code170-api34.png" alt="Fire TV UI 1.62.0 Still circle with reduced motion enabled"><br>Still circle with reduced motion enabled</td>
    <td><img src="../art/screenshots/home-ui1620-code170-api34.png" alt="Fire TV UI 1.62.0 Home with Breathing break and Daily puzzle"><br>Home with Breathing break and Daily puzzle</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1620-code170-provenance.json) include APK and image hashes. See [Breathing break](configuration.md#breathing-break) and the [upgrade guide](releases/v1.62.0.md).

## Historical stable 1.61.0 interface

Fire TV UI 1.61.0 (code 169) on Google TV API 34 at 1920x1080. The puzzle, hint and Home tile show the same board on the same local date.

<table>
  <tr>
    <td><img src="../art/screenshots/daily-puzzle-ui1610-code169-api34.png" alt="Fire TV UI 1.61.0 Daily puzzle with two saved picks after restarting"><br>Daily puzzle with two saved picks after restarting</td>
    <td><img src="../art/screenshots/puzzle-hint-ui1610-code169-api34.png" alt="Fire TV UI 1.61.0 A hint after four picks missed the target"><br>A hint after four picks missed the target</td>
    <td><img src="../art/screenshots/home-ui1610-code169-api34.png" alt="Fire TV UI 1.61.0 Home with daily puzzle progress and a recipe"><br>Home with daily puzzle progress and a recipe</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1610-code169-provenance.json) include APK and image hashes. See [Daily puzzle](configuration.md#daily-puzzle) and the [upgrade guide](releases/v1.61.0.md).

## Historical stable 1.60.0 interface

Fire TV UI 1.60.0 (code 168) on Google TV API 34 at 1920x1080. The widget and phone links use the same collection of 16 original recipes.

<table>
  <tr>
    <td><img src="../art/screenshots/daily-recipe-ui1600-code168-api34.png" alt="Fire TV UI 1.60.0 Cocoa banana shakes with a phone link"><br>Cocoa banana shakes with a phone link</td>
    <td><img src="../art/screenshots/recipe-tacos-ui1600-code168-api34.png" alt="Fire TV UI 1.60.0 Lime corn tacos from the same collection"><br>Lime corn tacos from the same collection</td>
    <td><img src="../art/screenshots/home-ui1600-code168-api34.png" alt="Fire TV UI 1.60.0 Home with the daily recipe and a household reminder"><br>Home with the daily recipe and a household reminder</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1600-code168-provenance.json) include APK and image hashes. See [Recipe of the Day](configuration.md#recipe-of-the-day) and the [upgrade guide](releases/v1.60.0.md).

## Historical stable 1.59.0 interface

Fire TV UI 1.59.0 (code 167) on Google TV API 34 at 1920x1080. The example tasks are local to the emulator. The signed upgrade included an earlier test build of 1.59.0. All captures show the final build.

<table>
  <tr>
    <td><img src="../art/screenshots/household-reminders-ui1590-code167-api34.png" alt="Fire TV UI 1.59.0 Recurring tasks with completed, due and upcoming dates"><br>Recurring tasks with completed, due and upcoming dates</td>
    <td><img src="../art/screenshots/reminder-editor-ui1590-code167-api34.png" alt="Fire TV UI 1.59.0 Setting a custom reminder with the remote"><br>Setting a custom reminder with the remote</td>
    <td><img src="../art/screenshots/home-ui1590-code167-api34.png" alt="Fire TV UI 1.59.0 Home with the next household reminder"><br>Home with the next household reminder</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1590-code167-provenance.json) include APK and image hashes. See [Household reminders](configuration.md#household-reminders) and the [upgrade guide](releases/v1.59.0.md).

## Historical stable 1.58.0 interface

Fire TV UI 1.58.0 (code 166) on Google TV API 34 at 1920x1080. Home switched at 20:03 local time without remote input.

<table>
  <tr>
    <td><img src="../art/screenshots/daily-schedule-ui1580-code166-api34.png" alt="Fire TV UI 1.58.0 Daily schedule with two start times in the TV time zone"><br>Daily schedule with two start times in the TV time zone</td>
    <td><img src="../art/screenshots/daily-before-ui1580-code166-api34.png" alt="Fire TV UI 1.58.0 Dashboard B before the evening change"><br>Dashboard B before the evening change</td>
    <td><img src="../art/screenshots/home-ui1580-code166-api34.png" alt="Fire TV UI 1.58.0 Home after the scheduled switch to dashboard A"><br>Home after the scheduled switch to dashboard A</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1580-code166-provenance.json) include APK and image hashes. See [Dashboard schedules](configuration.md#dashboard-rotation) and the [upgrade guide](releases/v1.58.0.md).

## Historical stable 1.57.0 interface

Fire TV UI 1.57.0 (code 165) on Google TV API 34 at 1920x1080. The two dashboards use the same four widget columns. The daily word moves to the first position on dashboard B.

<table>
  <tr>
    <td><img src="../art/screenshots/dashboard-rotation-ui1570-code165-api34.png" alt="Fire TV UI 1.57.0 Dashboard rotation with two saved orders and a 15 second interval"><br>Dashboard rotation with two saved orders and a 15 second interval</td>
    <td><img src="../art/screenshots/dashboard-b-ui1570-code165-api34.png" alt="Fire TV UI 1.57.0 Dashboard B with the daily word first"><br>Dashboard B with the daily word first</td>
    <td><img src="../art/screenshots/home-ui1570-code165-api34.png" alt="Fire TV UI 1.57.0 Home with the photo widgets first on dashboard A"><br>Home with the photo widgets first on dashboard A</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1570-code165-provenance.json) include APK and image hashes. See [Dashboard rotation](configuration.md#dashboard-rotation) and the [upgrade guide](releases/v1.57.0.md).

## Historical stable 1.56.0 interface

Fire TV UI 1.56.0 (code 164) on Google TV API 34 at 1920x1080. These captures use two local test images from The Metropolitan Museum of Art’s Open Access collection (CC0), Wheat Field with Cypresses by Vincent van Gogh and The Great Wave by Katsushika Hokusai.

<table>
  <tr>
    <td><img src="../art/screenshots/slideshow-controls-ui1560-code164-api34.png" alt="Fire TV UI 1.56.0 Household slideshow controls with two selected photos"><br>Household slideshow controls with two selected photos</td>
    <td><img src="../art/screenshots/slideshow-wave-ui1560-code164-api34.png" alt="Fire TV UI 1.56.0 The Great Wave after the first rotation"><br>The Great Wave after the first rotation</td>
    <td><img src="../art/screenshots/home-ui1560-code164-api34.png" alt="Fire TV UI 1.56.0 Home with the household slideshow and Word of the Day"><br>Home with the household slideshow and Word of the Day</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1560-code164-provenance.json) include APK and image hashes. See [Household slideshow](configuration.md#household-slideshow) and the [upgrade guide](releases/v1.56.0.md).

## Historical stable 1.55.0 interface

Fire TV UI 1.55.0 (code 163) on Google TV API 34 at 1920x1080. The list and movie use titles shared by Sample TV, a local test app. Home shows the widget after the test app and saved examples were removed.

<table>
  <tr>
    <td><img src="../art/screenshots/tonight-list-ui1550-code163-api34.png" alt="Fire TV UI 1.55.0 Tonight watchlist with two titles from the Sample TV test app"><br>Tonight watchlist with two titles from the Sample TV test app</td>
    <td><img src="../art/screenshots/tonight-save-ui1550-code163-api34.png" alt="Fire TV UI 1.55.0 Save to Tonight from a sample movie"><br>Save to Tonight from a sample movie</td>
    <td><img src="../art/screenshots/home-ui1550-code163-api34.png" alt="Fire TV UI 1.55.0 Home with Tonight watchlist and Word of the Day"><br>Home with Tonight watchlist and Word of the Day</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1550-code163-provenance.json) include APK and image hashes. See [Tonight watchlist](configuration.md#tonight-watchlist) and the [upgrade guide](releases/v1.55.0.md).

## Historical stable 1.54.0 interface

Fire TV UI 1.54.0 (code 162) on Google TV API 34 at 1920x1080. Daily Art shows a different work each day from The Metropolitan Museum of Art. The images and credits are available offline through the museum’s Open Access program (CC0).

<table>
  <tr>
    <td><img src="../art/screenshots/daily-art-ui1540-code162-api34.png" alt="Fire TV UI 1.54.0 Daily Art showing Wheat Field with Cypresses by Vincent van Gogh"><br>Daily Art showing Wheat Field with Cypresses by Vincent van Gogh</td>
    <td><img src="../art/screenshots/daily-art-wave-ui1540-code162-api34.png" alt="Fire TV UI 1.54.0 The Great Wave by Katsushika Hokusai"><br>The Great Wave by Katsushika Hokusai</td>
    <td><img src="../art/screenshots/home-ui1540-code162-api34.png" alt="Fire TV UI 1.54.0 Home with Daily Art and Word of the Day"><br>Home with Daily Art and Word of the Day</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1540-code162-provenance.json) include APK and image hashes. See [Daily Art](configuration.md#daily-art) and the [upgrade guide](releases/v1.54.0.md).

## Historical stable 1.53.0 interface

Fire TV UI 1.53.0 (code 161) on Google TV API 34 at 1920x1080. The filter and result screens use titles supplied by a local test app called Sample TV. The Home capture shows the launcher after removing the test app.

<table>
  <tr>
    <td><img src="../art/screenshots/watch-filters-ui1530-code161-api34.png" alt="Fire TV UI 1.53.0 What to Watch filters using Sample TV data"><br>What to Watch filters using Sample TV data</td>
    <td><img src="../art/screenshots/watch-matches-ui1530-code161-api34.png" alt="Fire TV UI 1.53.0 Four sample movies and shows from a test app"><br>Four sample movies and shows from a test app</td>
    <td><img src="../art/screenshots/home-ui1530-code161-api34.png" alt="Fire TV UI 1.53.0 Home with What to Watch and Word of the Day"><br>Home with What to Watch and Word of the Day</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1530-code161-provenance.json) include APK and image hashes. See [What to Watch](configuration.md#what-to-watch) and the [upgrade guide](releases/v1.53.0.md).

## Historical stable 1.52.0 interface

Fire TV UI 1.52.0 (code 160) on Google TV API 34 at 1920x1080. Select the word on Home to read its definition and an example sentence. Show yesterday revisits the previous entry.

<table>
  <tr>
    <td><img src="../art/screenshots/daily-word-ui1520-code160-api34.png" alt="Fire TV UI 1.52.0 Word of the Day with a definition and example"><br>Word of the Day with a definition and example</td>
    <td><img src="../art/screenshots/daily-word-yesterday-ui1520-code160-api34.png" alt="Fire TV UI 1.52.0 Yesterday’s word and the return to today"><br>Yesterday’s word and the return to today</td>
    <td><img src="../art/screenshots/home-ui1520-code160-api34.png" alt="Fire TV UI 1.52.0 Home with Word of the Day, a clock and year progress"><br>Home with Word of the Day, a clock and year progress</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1520-code160-provenance.json) include APK and image hashes. See [Word of the Day](configuration.md#word-of-the-day) and the [upgrade guide](releases/v1.52.0.md).

## Historical stable 1.51.19 interface

Fire TV UI 1.51.19 (code 159) on Google TV API 34 at 1920x1080. Google TV shows the shared Home and settings protection controls. The Amazon update and Appstore options require a device that reports Fire TV hardware.

<table>
  <tr>
    <td><img src="../art/screenshots/startup-google-tv-ui15119-code159-api34.png" alt="Fire TV UI 1.51.19 Startup and protection on Google TV"><br>Startup and protection on Google TV</td>
    <td><img src="../art/screenshots/home-settings-ui15119-code159-api34.png" alt="Fire TV UI 1.51.19 Startup and protection in Settings"><br>Startup and protection in Settings</td>
    <td><img src="../art/screenshots/home-ui15119-code159-api34.png" alt="Fire TV UI 1.51.19 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15119-code159-provenance.json) include APK and image hashes. See [Startup and protection](device-controls.md#startup-and-protection) and the [upgrade guide](releases/v1.51.19.md).

## Historical stable 1.51.18 interface

Fire TV UI 1.51.18 (code 158) on Google TV API 34 at 1920x1080. The saved Home setting and the launcher appear here. Still images cannot show the timing of a transition.

<table>
  <tr>
    <td><img src="../art/screenshots/startup-home-ui15118-code158-api34.png" alt="Fire TV UI 1.51.18 Home controls under Startup and protection"><br>Home controls under Startup and protection</td>
    <td><img src="../art/screenshots/home-settings-ui15118-code158-api34.png" alt="Fire TV UI 1.51.18 Startup and protection in Settings"><br>Startup and protection in Settings</td>
    <td><img src="../art/screenshots/home-ui15118-code158-api34.png" alt="Fire TV UI 1.51.18 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15118-code158-provenance.json) include APK and image hashes. See [Startup and protection](device-controls.md#startup-and-protection) and the [upgrade guide](releases/v1.51.18.md).

## Historical stable 1.51.17 interface

Fire TV UI 1.51.17 (code 157) on Google TV API 34 at 1920x1080. Both source reports show the same TV with YouTube installed. Neither example grants notification access.

<table>
  <tr>
    <td><img src="../art/screenshots/recommendation-permission-ui15117-code157-api34.png" alt="Fire TV UI 1.51.17 App recommendations enabled with notification access still needed"><br>App recommendations enabled with notification access still needed</td>
    <td><img src="../art/screenshots/recommendations-off-ui15117-code157-api34.png" alt="Fire TV UI 1.51.17 App recommendations switched off above the provider list"><br>App recommendations switched off above the provider list</td>
    <td><img src="../art/screenshots/home-ui15117-code157-api34.png" alt="Fire TV UI 1.51.17 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15117-code157-provenance.json) include APK and image hashes. See [App recommendations](featured-cards.md#app-recommendations) and the [upgrade guide](releases/v1.51.17.md).

## Historical stable 1.51.16 interface

Fire TV UI 1.51.16 (code 156) on Google TV API 34 at 1920x1080. The test device has notification access off. The setup page shows how to enable it and refresh recommendations.

<table>
  <tr>
    <td><img src="../art/screenshots/recommendation-access-ui15116-code156-api34.png" alt="Fire TV UI 1.51.16 App recommendation controls with notification access off"><br>App recommendation controls with notification access off</td>
    <td><img src="../art/screenshots/recommendation-menu-ui15116-code156-api34.png" alt="Fire TV UI 1.51.16 App recommendation cards in Featured cards"><br>App recommendation cards in Featured cards</td>
    <td><img src="../art/screenshots/home-ui15116-code156-api34.png" alt="Fire TV UI 1.51.16 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15116-code156-provenance.json) include APK and image hashes. See [App recommendations](featured-cards.md#app-recommendations) and the [upgrade guide](releases/v1.51.16.md).

## Historical stable 1.51.15 interface

Fire TV UI 1.51.15 (code 155) on Google TV API 34 at 1920x1080. The Startup and protection screen shows the saved Home choice. The option to disable it appears when it is on.

<table>
  <tr>
    <td><img src="../art/screenshots/startup-home-ui15115-code155-api34.png" alt="Fire TV UI 1.51.15 Startup and protection with Home enabled"><br>Startup and protection with Home enabled</td>
    <td><img src="../art/screenshots/settings-menu-ui15115-code155-api34.png" alt="Fire TV UI 1.51.15 Startup and protection in the Settings menu"><br>Startup and protection in the Settings menu</td>
    <td><img src="../art/screenshots/home-ui15115-code155-api34.png" alt="Fire TV UI 1.51.15 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15115-code155-provenance.json) include APK and image hashes. See [Startup and protection](device-controls.md#startup-and-protection) and the [upgrade guide](releases/v1.51.15.md).

## Historical stable 1.51.14 interface

Fire TV UI 1.51.14 (code 154) on Google TV API 34 at 1920x1080. These screens show where to refresh personal cards on a TV without a linked account.

<table>
  <tr>
    <td><img src="../art/screenshots/plex-refresh-ui15114-code154-api34.png" alt="Fire TV UI 1.51.14 Refresh my library cards in Plex setup"><br>Refresh my library cards in Plex setup</td>
    <td><img src="../art/screenshots/plex-setup-ui15114-code154-api34.png" alt="Fire TV UI 1.51.14 Connect your own Plex library in Featured cards"><br>Connect your own Plex library in Featured cards</td>
    <td><img src="../art/screenshots/home-ui15114-code154-api34.png" alt="Fire TV UI 1.51.14 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15114-code154-provenance.json) include APK and image hashes. See [Personal Plex server](featured-cards.md#personal-plex-server) and the [upgrade guide](releases/v1.51.14.md).

## Historical stable 1.51.13 interface

Fire TV UI 1.51.13 (code 153) on Google TV API 34 at 1920x1080. These screens show the path to Plex activity settings before linking an account.

<table>
  <tr>
    <td><img src="../art/screenshots/plex-activity-users-ui15113-code153-api34.png" alt="Fire TV UI 1.51.13 Library feeds and activity users in Plex setup"><br>Library feeds and activity users in Plex setup</td>
    <td><img src="../art/screenshots/plex-setup-ui15113-code153-api34.png" alt="Fire TV UI 1.51.13 Connect your own Plex library in Featured cards"><br>Connect your own Plex library in Featured cards</td>
    <td><img src="../art/screenshots/home-ui15113-code153-api34.png" alt="Fire TV UI 1.51.13 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15113-code153-provenance.json) include APK and image hashes. See [Personal Plex server](featured-cards.md#personal-plex-server) and the [upgrade guide](releases/v1.51.13.md).

## Historical stable 1.51.12 interface

Fire TV UI 1.51.12 (code 152) on Google TV API 34 at 1920x1080. The emulator has no linked Plex account. These screens show where to connect a server and refresh cards.

<table>
  <tr>
    <td><img src="../art/screenshots/plex-library-ui15112-code152-api34.png" alt="Fire TV UI 1.51.12 Plex setup and library refresh controls"><br>Plex setup and library refresh controls</td>
    <td><img src="../art/screenshots/plex-setup-ui15112-code152-api34.png" alt="Fire TV UI 1.51.12 Connect your own Plex library in Featured cards"><br>Connect your own Plex library in Featured cards</td>
    <td><img src="../art/screenshots/home-ui15112-code152-api34.png" alt="Fire TV UI 1.51.12 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15112-code152-provenance.json) include APK and image hashes. See [Personal Plex server](featured-cards.md#personal-plex-server) and the [upgrade guide](releases/v1.51.12.md).

## Historical stable 1.51.11 interface

Fire TV UI 1.51.11 (code 151) on Google TV API 34 at 1920x1080. A temporary app published one test card for the first example. The empty list and Home show the emulator without that app.

<table>
  <tr>
    <td><img src="../art/screenshots/card-source-count-ui15111-code151-api34.png" alt="Fire TV UI 1.51.11 Refresh sources with one publisher found"><br>Refresh sources with one publisher found</td>
    <td><img src="../art/screenshots/card-source-empty-ui15111-code151-api34.png" alt="Fire TV UI 1.51.11 Refresh sources with no published cards"><br>Refresh sources with no published cards</td>
    <td><img src="../art/screenshots/home-ui15111-code151-api34.png" alt="Fire TV UI 1.51.11 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15111-code151-provenance.json) include APK and image hashes. See [Featured cards](featured-cards.md#choose-cards) and the [upgrade guide](releases/v1.51.11.md).

## Historical stable 1.51.10 interface

Fire TV UI 1.51.10 (code 150) on Google TV API 34 at 1920x1080. The two artwork examples use a temporary test feed on the emulator. The feed was removed before capturing the main Home screen.

<table>
  <tr>
    <td><img src="../art/screenshots/featured-card-setup-ui15110-code150-api34.png" alt="Fire TV UI 1.51.10 Featured card setup with Fit entire image selected"><br>Featured card setup with Fit entire image selected</td>
    <td><img src="../art/screenshots/home-ui15110-code150-api34.png" alt="Fire TV UI 1.51.10 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/featured-fit-ui15110-code150-api34.png" alt="Fire TV UI 1.51.10 Fit keeps the entire test image visible"><br>Fit keeps the entire test image visible</td>
    <td><img src="../art/screenshots/featured-fill-ui15110-code150-api34.png" alt="Fire TV UI 1.51.10 Fill crops the top and bottom of the same image"><br>Fill crops the top and bottom of the same image</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui15110-code150-provenance.json) include APK and image hashes. See [Featured cards](featured-cards.md#choose-cards) and the [upgrade guide](releases/v1.51.10.md).

## Historical stable 1.51.9 interface

Fire TV UI 1.51.9 (code 149) on Google TV API 34 at 1920x1080. Save has a light background only when it has focus. The apps on Home depend on the device.

<table>
  <tr>
    <td><img src="../art/screenshots/app-manager-save-focus-ui1519-code149-api34.png" alt="Fire TV UI 1.51.9 Save highlighted after moving down through the app list"><br>Save highlighted after moving down through the app list</td>
    <td><img src="../art/screenshots/app-manager-list-focus-ui1519-code149-api34.png" alt="Fire TV UI 1.51.9 Focus back on the app list at 200% text"><br>Focus back on the app list at 200% text</td>
    <td><img src="../art/screenshots/home-ui1519-code149-api34.png" alt="Fire TV UI 1.51.9 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1519-code149-provenance.json) include APK and image hashes. See [App Manager](configuration.md#app-manager) and the [upgrade guide](releases/v1.51.9.md).

## Historical stable 1.51.8 interface

Fire TV UI 1.51.8 (code 148) on Google TV API 34 at 1920x1080. The example shows pending visibility changes before saving. The apps on Home depend on the device.

<table>
  <tr>
    <td><img src="../art/screenshots/app-visibility-large-text-ui1518-code148-api34.png" alt="Fire TV UI 1.51.8 Hide and Hide Cards checked at 200% text"><br>Hide and Hide Cards checked at 200% text</td>
    <td><img src="../art/screenshots/app-visibility-ui1518-code148-api34.png" alt="Fire TV UI 1.51.8 Hide and Hide Cards checked at the default text size"><br>Hide and Hide Cards checked at the default text size</td>
    <td><img src="../art/screenshots/home-ui1518-code148-api34.png" alt="Fire TV UI 1.51.8 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1518-code148-provenance.json) include APK and image hashes. See [App Manager](configuration.md#app-manager) and the [upgrade guide](releases/v1.51.8.md).

## Historical stable 1.51.7 interface

Fire TV UI 1.51.7 (code 147) on Google TV API 34 at 1920x1080. App Manager is shown at 200% and 100% system text. The apps on Home depend on the device.

<table>
  <tr>
    <td><img src="../art/screenshots/app-manager-large-text-ui1517-code147-api34.png" alt="Fire TV UI 1.51.7 App Manager with system text at 200%"><br>App Manager with system text at 200%</td>
    <td><img src="../art/screenshots/app-manager-ui1517-code147-api34.png" alt="Fire TV UI 1.51.7 App Manager at the default text size"><br>App Manager at the default text size</td>
    <td><img src="../art/screenshots/home-ui1517-code147-api34.png" alt="Fire TV UI 1.51.7 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1517-code147-provenance.json) include APK and image hashes. See [App Manager](configuration.md#app-manager) and the [upgrade guide](releases/v1.51.7.md).

## Historical stable 1.51.6 interface

Fire TV UI 1.51.6 (code 146) on Google TV API 34 at 1920x1080. The list and Home shortcuts reflect the apps on this test device.

<table>
  <tr>
    <td><img src="../art/screenshots/app-manager-ui1516-code146-api34.png" alt="Fire TV UI 1.51.6 App Manager with the first Hide checkbox selected"><br>App Manager with the first Hide checkbox selected</td>
    <td><img src="../art/screenshots/app-manager-hide-cards-ui1516-code146-api34.png" alt="Fire TV UI 1.51.6 Hide Cards selected for Play Store before saving"><br>Hide Cards selected for Play Store before saving</td>
    <td><img src="../art/screenshots/home-ui1516-code146-api34.png" alt="Fire TV UI 1.51.6 Home with Settings, Play Store and YouTube"><br>Home with Settings, Play Store and YouTube</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1516-code146-provenance.json) include APK and image hashes. See [App Manager](configuration.md#app-manager) and the [upgrade guide](releases/v1.51.6.md).

## Historical stable 1.51.5 interface

Fire TV UI 1.51.5 (code 145) on Google TV API 34 at 1920x1080. The installed apps on this emulator determine which shortcuts and updates appear.

<table>
  <tr>
    <td><img src="../art/screenshots/updates-fresh-ui1515-code145-api34.png" alt="Fire TV UI 1.51.5 Aerial Views update with Install update selected"><br>Aerial Views update with Install update selected</td>
    <td><img src="../art/screenshots/updates-release-ui1515-code145-api34.png" alt="Fire TV UI 1.51.5 Release details with check time and checksum"><br>Release details with check time and checksum</td>
    <td><img src="../art/screenshots/home-ui1515-code145-api34.png" alt="Fire TV UI 1.51.5 Home on the Google TV test device"><br>Home on the Google TV test device</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1515-code145-provenance.json) include APK and image hashes. See [Using the remote](updates.md#using-the-remote) and the [upgrade guide](releases/v1.51.5.md).

## Historical stable 1.51.4 interface

Fire TV UI 1.51.4 (code 144) on Google TV API 34 at 1920x1080. We delayed the emulator network to trigger a timeout and then restored it for the retry. The launcher under test was newer than the published version.

<table>
  <tr>
    <td><img src="../art/screenshots/updates-recovered-ui1514-code144-api34.png" alt="Fire TV UI 1.51.4 Successful launcher retry with another update available"><br>Successful launcher retry with another update available</td>
    <td><img src="../art/screenshots/updates-timeout-ui1514-code144-api34.png" alt="Fire TV UI 1.51.4 Launcher timeout with Retry check selected"><br>Launcher timeout with Retry check selected</td>
    <td><img src="../art/screenshots/updates-timeout-large-ui1514-code144-api34.png" alt="Fire TV UI 1.51.4 Retry check at 150% text"><br>Retry check at 150% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1514-code144-provenance.json) include APK and image hashes. See [Reading the results](updates.md#reading-the-results) and the [upgrade guide](releases/v1.51.4.md).

## Historical stable 1.51.3 interface

Fire TV UI 1.51.3 (code 143) on Google TV API 34 at 1920x1080. The example starts with Play Store hidden. Back discards the edits and leaves Apps selected.

<table>
  <tr>
    <td><img src="../art/screenshots/app-manager-edit-ui1513-code143-api34.png" alt="Fire TV UI 1.51.3 Editing the Hide Cards checkmark"><br>Editing the Hide Cards checkmark</td>
    <td><img src="../art/screenshots/app-manager-back-ui1513-code143-api34.png" alt="Fire TV UI 1.51.3 Apps selected after pressing Back"><br>Apps selected after pressing Back</td>
    <td><img src="../art/screenshots/app-manager-reopen-ui1513-code143-api34.png" alt="Fire TV UI 1.51.3 Original checkmarks after reopening Apps"><br>Original checkmarks after reopening Apps</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1513-code143-provenance.json) include APK and image hashes. See [App Manager](configuration.md#app-manager) and the [upgrade guide](releases/v1.51.3.md).

## Historical stable 1.51.2 interface

Fire TV UI 1.51.2 (code 142) on Google TV API 34 at 1920x1080. The test installation used 1.51.2 while the published APK was 1.51.1. This exercises the full download path.

<table>
  <tr>
    <td><img src="../art/screenshots/launcher-check-ui1512-code142-api34.png" alt="Fire TV UI 1.51.2 Check this app selected on the launcher row"><br>Check this app selected on the launcher row</td>
    <td><img src="../art/screenshots/launcher-newer-ui1512-code142-api34.png" alt="Fire TV UI 1.51.2 Newer installed launcher with Check again selected"><br>Newer installed launcher with Check again selected</td>
    <td><img src="../art/screenshots/launcher-details-ui1512-code142-api34.png" alt="Fire TV UI 1.51.2 Release details and published checksum"><br>Release details and published checksum</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1512-code142-provenance.json) include APK and image hashes. See [Reading the results](updates.md#reading-the-results) and the [upgrade guide](releases/v1.51.2.md).

## Historical stable 1.51.1 interface

Fire TV UI 1.51.1 (code 141) on Google TV API 34 at 1920x1080. The test build was newer than the published 1.51.0 release during capture.

<table>
  <tr>
    <td><img src="../art/screenshots/updates-full-ui1511-code141-api34.png" alt="Fire TV UI 1.51.1 Full scan with a fresh launcher check"><br>Full scan with a fresh launcher check</td>
    <td><img src="../art/screenshots/updates-version-ui1511-code141-api34.png" alt="Fire TV UI 1.51.1 Launcher release details after the full scan"><br>Launcher release details after the full scan</td>
    <td><img src="../art/screenshots/updates-recheck-ui1511-code141-api34.png" alt="Fire TV UI 1.51.1 Individual check with the other results preserved"><br>Individual check with the other results preserved</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1511-code141-provenance.json) include APK and image hashes. See [Using the remote](updates.md#using-the-remote) and the [upgrade guide](releases/v1.51.1.md).

## Historical stable 1.51.0 interface

Fire TV UI 1.51.0 (code 140) on Google TV API 34 at 1920x1080. Press Right to open the setting, then Back to return to the same topic. The final example uses 200% text.

<table>
  <tr>
    <td><img src="../art/screenshots/help-updates-ui1510-code140-api34.png" alt="Fire TV UI 1.51.0 Help for Updates"><br>Help for Updates</td>
    <td><img src="../art/screenshots/help-open-updates-ui1510-code140-api34.png" alt="Fire TV UI 1.51.0 Updates after pressing Right"><br>Updates after pressing Right</td>
    <td><img src="../art/screenshots/help-return-updates-ui1510-code140-api34.png" alt="Fire TV UI 1.51.0 Back to the Updates topic at 200% text"><br>Back to the Updates topic at 200% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1510-code140-provenance.json) include APK and image hashes. See [Help](configuration.md#help) and the [upgrade guide](releases/v1.51.0.md).

## Historical stable 1.50.7 interface

Fire TV UI 1.50.7 (code 139) on Google TV API 34 at 1920x1080. The emulator kept its previous TV listings denial during the upgrade.

<table>
  <tr>
    <td><img src="../art/screenshots/home-no-listings-ui1507-code139-api34.png" alt="Fire TV UI 1.50.7 Home after declining TV listings"><br>Home after declining TV listings</td>
    <td><img src="../art/screenshots/preferences-no-listings-ui1507-code139-api34.png" alt="Fire TV UI 1.50.7 Preferences after restarting the launcher"><br>Preferences after restarting the launcher</td>
    <td><img src="../art/screenshots/settings-no-listings-ui1507-code139-api34.png" alt="Fire TV UI 1.50.7 Settings with TV listings disabled"><br>Settings with TV listings disabled</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1507-code139-provenance.json) include APK and image hashes. See [First installation](installation.md#first-installation) and the [upgrade guide](releases/v1.50.7.md).

## Historical stable 1.50.6 interface

Fire TV UI 1.50.6 (code 138) on Google TV API 34 at 1920x1080. The emulator was upgraded while the welcome notice was pending.

<table>
  <tr>
    <td><img src="../art/screenshots/welcome-large-ui1506-code138-api34.png" alt="Fire TV UI 1.50.6 Welcome screen at 150% text"><br>Welcome screen at 150% text</td>
    <td><img src="../art/screenshots/welcome-yes-ui1506-code138-api34.png" alt="Fire TV UI 1.50.6 Yes selected at 200% text"><br>Yes selected at 200% text</td>
    <td><img src="../art/screenshots/welcome-no-ui1506-code138-api34.png" alt="Fire TV UI 1.50.6 No selected at 200% text"><br>No selected at 200% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1506-code138-provenance.json) include APK and image hashes. See [First installation](installation.md#first-installation) and the [upgrade guide](releases/v1.50.6.md).

## Historical stable 1.50.5 interface

Fire TV UI 1.50.5 (code 137) on Google TV API 34 at 1920x1080. The first two captures show the same Help visit before and after pressing Back.

<table>
  <tr>
    <td><img src="../art/screenshots/help-resize-ui1505-code137-api34.png" alt="Fire TV UI 1.50.5 Appearance help at 150% text"><br>Appearance help at 150% text</td>
    <td><img src="../art/screenshots/help-back-ui1505-code137-api34.png" alt="Fire TV UI 1.50.5 Back returns to Help in Settings"><br>Back returns to Help in Settings</td>
    <td><img src="../art/screenshots/menu-resize-ui1505-code137-api34.png" alt="Fire TV UI 1.50.5 App menu after switching to 200% text"><br>App menu after switching to 200% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1505-code137-provenance.json) include APK and image hashes. See [Illustrated Help](configuration.md#help) and the [upgrade guide](releases/v1.50.5.md).

## Historical stable 1.50.4 interface

Fire TV UI 1.50.4 (code 136) on Google TV API 34 at 1920x1080. These captures show the app menu opened by holding Select on the Settings tile.

<table>
  <tr>
    <td><img src="../art/screenshots/app-menu-cancel-ui1504-code136-api34.png" alt="Fire TV UI 1.50.4 Cancel selected at 150% text"><br>Cancel selected at 150% text</td>
    <td><img src="../art/screenshots/app-menu-theme-ui1504-code136-api34.png" alt="Fire TV UI 1.50.4 Focus moved up to Use theme icon"><br>Focus moved up to Use theme icon</td>
    <td><img src="../art/screenshots/app-menu-large-ui1504-code136-api34.png" alt="Fire TV UI 1.50.4 Cancel selected at 200% text"><br>Cancel selected at 200% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1504-code136-provenance.json) include APK and image hashes. See [App menu](icons.md#choose-an-icon) and the [upgrade guide](releases/v1.50.4.md).

## Historical stable 1.50.3 interface

Fire TV UI 1.50.3 (code 135) on Google TV API 34 at 1920x1080. The first and last captures use 150% text.

<table>
  <tr>
    <td><img src="../art/screenshots/backup-confirm-ui1503-code135-api34.png" alt="Fire TV UI 1.50.3 Restore confirmation with the TV backup filename"><br>Restore confirmation with the TV backup filename</td>
    <td><img src="../art/screenshots/backup-missing-ui1503-code135-api34.png" alt="Fire TV UI 1.50.3 Missing TV backup guidance"><br>Missing TV backup guidance</td>
    <td><img src="../art/screenshots/backup-transfer-ui1503-code135-api34.png" alt="Fire TV UI 1.50.3 Missing computer transfer at 150% text"><br>Missing computer transfer at 150% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1503-code135-provenance.json) include APK and image hashes. See [Persistent TV backups](device-controls.md#persistent-tv-backups) and the [upgrade guide](releases/v1.50.3.md).

## Historical stable 1.50.2 interface

Fire TV UI 1.50.2 (code 134) on Google TV API 34 at 1920x1080. The installed test build was one patch ahead of the published release during this check.

<table>
  <tr>
    <td><img src="../art/screenshots/updates-launcher-ui1502-code134-api34.png" alt="Fire TV UI 1.50.2 Individual Fire TV UI check"><br>Individual Fire TV UI check</td>
    <td><img src="../art/screenshots/updates-details-ui1502-code134-api34.png" alt="Fire TV UI 1.50.2 Release details selected at 150% text"><br>Release details selected at 150% text</td>
    <td><img src="../art/screenshots/updates-icons-ui1502-code134-api34.png" alt="Fire TV UI 1.50.2 Shared icons selected after returning to 100% text"><br>Shared icons selected after returning to 100% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1502-code134-provenance.json) include APK and image hashes. See [Using the remote](updates.md#using-the-remote) and the [upgrade guide](releases/v1.50.2.md).

## Historical stable 1.50.1 interface

Fire TV UI 1.50.1 (code 133) on Google TV API 34 at 1920x1080. The last capture shows the selected action after Android recreated the screen at 150% text.

<table>
  <tr>
    <td><img src="../art/screenshots/backup-actions-ui1501-code133-api34.png" alt="Fire TV UI 1.50.1 Restore saved TV backup after cancelling"><br>Restore saved TV backup after cancelling</td>
    <td><img src="../art/screenshots/backup-saved-ui1501-code133-api34.png" alt="Fire TV UI 1.50.1 Confirmation after saving on the TV"><br>Confirmation after saving on the TV</td>
    <td><img src="../art/screenshots/backup-access-ui1501-code133-api34.png" alt="Fire TV UI 1.50.1 Backup access at 150% text"><br>Backup access at 150% text</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1501-code133-provenance.json) include APK and image hashes. See [Persistent TV backups](device-controls.md#persistent-tv-backups) and the [upgrade guide](releases/v1.50.1.md).

## Historical stable 1.50.0 interface

Fire TV UI 1.50.0 (code 132) on Google TV API 34 at 1920x1080. Event text from [English Wikipedia contributors](https://en.wikipedia.org/wiki/Wikipedia:On_this_day/December_22) under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).

<table>
  <tr>
    <td><img src="../art/screenshots/history-home-ui1500-code132-api34.png" alt="Fire TV UI 1.50.0 On This Day in both sizes"><br>On This Day in both sizes</td>
    <td><img src="../art/screenshots/history-event-ui1500-code132-api34.png" alt="Fire TV UI 1.50.0 A selected anniversary from December 22"><br>A selected anniversary from December 22</td>
    <td><img src="../art/screenshots/history-last-ui1500-code132-api34.png" alt="Fire TV UI 1.50.0 End of the list with the first event one press away"><br>End of the list with the first event one press away</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1500-code132-provenance.json) include APK and image hashes. See [On This Day](configuration.md#on-this-day) and the [upgrade guide](releases/v1.50.0.md).

## Historical stable 1.49.0 interface

Fire TV UI 1.49.0 (code 131) on Google TV API 34 at 1920x1080. The launcher draws these maps from NASA JPL orbital elements on the TV.

<table>
  <tr>
    <td><img src="../art/screenshots/astronomy-home-ui1490-code131-api34.png" alt="Fire TV UI 1.49.0 Featured planet and distance from the Sun"><br>Featured planet and distance from the Sun</td>
    <td><img src="../art/screenshots/astronomy-inner-ui1490-code131-api34.png" alt="Fire TV UI 1.49.0 Venus on the inner planet map"><br>Venus on the inner planet map</td>
    <td><img src="../art/screenshots/astronomy-outer-ui1490-code131-api34.png" alt="Fire TV UI 1.49.0 Neptune on the outer planet map"><br>Neptune on the outer planet map</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1490-code131-provenance.json) include APK and image hashes. See [Daily Astronomy](configuration.md#daily-astronomy) and the [upgrade guide](releases/v1.49.0.md).

## Historical stable 1.48.0 interface

Fire TV UI 1.48.0 (code 130) on Google TV API 34 at 1920x1080. Match data from [OpenLigaDB](https://www.openligadb.de/) under [ODbL 1.0](https://www.openligadb.de/en/license) reflects the capture time.

<table>
  <tr>
    <td><img src="../art/screenshots/score-home-ui1480-code130-api34.png" alt="Fire TV UI 1.48.0 Two soccer competitions on Home"><br>Two soccer competitions on Home</td>
    <td><img src="../art/screenshots/score-choices-ui1480-code130-api34.png" alt="Fire TV UI 1.48.0 Choosing a soccer competition"><br>Choosing a soccer competition</td>
    <td><img src="../art/screenshots/score-results-ui1480-code130-api34.png" alt="Fire TV UI 1.48.0 Final scores and the last check time"><br>Final scores and the last check time</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1480-code130-provenance.json) include APK and image hashes. See [Sports Scoreboard](configuration.md#sports-scoreboard) and the [upgrade guide](releases/v1.48.0.md).

## Historical stable 1.47.0 interface

Fire TV UI 1.47.0 (code 129) on Google TV API 34 at 1920x1080. Maps from NOAA National Weather Service reflect the capture time.

<table>
  <tr>
    <td><img src="../art/screenshots/radar-home-ui1470-code129-api34.png" alt="Fire TV UI 1.47.0 Two regions on Home"><br>Two regions on Home</td>
    <td><img src="../art/screenshots/radar-picker-ui1470-code129-api34.png" alt="Fire TV UI 1.47.0 Choosing a radar region"><br>Choosing a radar region</td>
    <td><img src="../art/screenshots/radar-northwest-ui1470-code129-api34.png" alt="Fire TV UI 1.47.0 Pacific Northwest map and local file time"><br>Pacific Northwest map and local file time</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1470-code129-provenance.json) include APK and image hashes. See [Weather Radar](configuration.md#weather-radar) and the [upgrade guide](releases/v1.47.0.md).

## Historical stable 1.46.0 interface

Fire TV UI 1.46.0 (code 128) on Google TV API 34 at 1920x1080. The screenshots show a sample round and the two tile sizes.

<table>
  <tr>
    <td><img src="../art/screenshots/trivia-home-ui1460-code128-api34.png" alt="Fire TV UI 1.46.0 Trivia in both tile sizes"><br>Trivia in both tile sizes</td>
    <td><img src="../art/screenshots/trivia-question-ui1460-code128-api34.png" alt="Fire TV UI 1.46.0 Choosing one of three answers"><br>Choosing one of three answers</td>
    <td><img src="../art/screenshots/trivia-score-ui1460-code128-api34.png" alt="Fire TV UI 1.46.0 Answer explanation and final score"><br>Answer explanation and final score</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1460-code128-provenance.json) include APK and image hashes. See [Trivia](configuration.md#trivia) and the [upgrade guide](releases/v1.46.0.md).

## Historical stable 1.45.0 interface

Fire TV UI 1.45.0 (code 127) on Google TV API 34 at 1920x1080. The estimates shown came from CAMS ENSEMBLE and CAMS Global via Open-Meteo during testing.

<table>
  <tr>
    <td><img src="../art/screenshots/air-home-ui1450-code127-api34.png" alt="Fire TV UI 1.45.0 Local time, US AQI and UV for two cities"><br>Local time, US AQI and UV for two cities</td>
    <td><img src="../art/screenshots/air-portland-ui1450-code127-api34.png" alt="Fire TV UI 1.45.0 Portland with unavailable pollen data"><br>Portland with unavailable pollen data</td>
    <td><img src="../art/screenshots/air-paris-ui1450-code127-api34.png" alt="Fire TV UI 1.45.0 Paris with six reported pollen types"><br>Paris with six reported pollen types</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1450-code127-provenance.json) include APK and image hashes. See [Air Quality and UV](configuration.md#air-quality-and-uv) and the [upgrade guide](releases/v1.45.0.md).

## Historical stable 1.44.0 interface

Fire TV UI 1.44.0 (code 126) on Google TV API 34 at 1920x1080. The calendars and events in these screenshots are local samples.

<table>
  <tr>
    <td><img src="../art/screenshots/calendar-home-ui1440-code126-api34.png" alt="Fire TV UI 1.44.0 Next event time and count on Home"><br>Next event time and count on Home</td>
    <td><img src="../art/screenshots/calendar-picker-ui1440-code126-api34.png" alt="Fire TV UI 1.44.0 Selecting a visible calendar"><br>Selecting a visible calendar</td>
    <td><img src="../art/screenshots/calendar-detail-ui1440-code126-api34.png" alt="Fire TV UI 1.44.0 Timed and all-day events in the calendar time zone"><br>Timed and all-day events in the calendar time zone</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1440-code126-provenance.json) include APK and image hashes. See [Calendar Agenda](configuration.md#calendar-agenda) and the [upgrade guide](releases/v1.44.0.md).

## Historical stable 1.43.0 interface

Fire TV UI 1.43.0 (code 125) on Google TV API 34 at 1920x1080. The two examples use real readings captured during testing.

<table>
  <tr>
    <td><img src="../art/screenshots/hourly-home-ui1430-code125-api34.png" alt="Fire TV UI 1.43.0 Two cities with independent temperature units"><br>Two cities with independent temperature units</td>
    <td><img src="../art/screenshots/hourly-search-ui1430-code125-api34.png" alt="Fire TV UI 1.43.0 Choosing Portland by region and country"><br>Choosing Portland by region and country</td>
    <td><img src="../art/screenshots/hourly-detail-ui1430-code125-api34.png" alt="Fire TV UI 1.43.0 Temperature and chance of precipitation in local time"><br>Temperature and chance of precipitation in local time</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1430-code125-provenance.json) include APK and image hashes. See [Hourly Forecast](configuration.md#hourly-forecast) and the [upgrade guide](releases/v1.43.0.md).

## Historical stable 1.42.1 interface

Fire TV UI 1.42.1 (code 124) on Google TV API 34 at 1920x1080. The sample weather reading was captured during testing.

<table>
  <tr>
    <td><img src="../art/screenshots/weather-home-ui1421-code124-api34.png" alt="Fire TV UI 1.42.1 Weather ready to configure on Home"><br>Weather ready to configure on Home</td>
    <td><img src="../art/screenshots/weather-cities-ui1421-code124-api34.png" alt="Fire TV UI 1.42.1 Choosing a city from the search results"><br>Choosing a city from the search results</td>
    <td><img src="../art/screenshots/weather-configured-ui1421-code124-api34.png" alt="Fire TV UI 1.42.1 Weather after saving the city and restarting"><br>Weather after saving the city and restarting</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1421-code124-provenance.json) include APK and image hashes. See [Weather setup](configuration.md#weather-setup) and the [upgrade guide](releases/v1.42.1.md).

## Historical stable 1.42.0 interface

Fire TV UI 1.42.0 (code 123) on Google TV API 34 at 1920x1080. The examples show consecutive days using the TV’s local date.

<table>
  <tr>
    <td><img src="../art/screenshots/inspiration-home-ui1420-code123-api34.png" alt="Fire TV UI 1.42.0 Daily Inspiration selected on Home"><br>Daily Inspiration selected on Home</td>
    <td><img src="../art/screenshots/inspiration-today-ui1420-code123-api34.png" alt="Fire TV UI 1.42.0 Reading today’s prompt"><br>Reading today’s prompt</td>
    <td><img src="../art/screenshots/inspiration-yesterday-ui1420-code123-api34.png" alt="Fire TV UI 1.42.0 Revisiting yesterday’s prompt"><br>Revisiting yesterday’s prompt</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1420-code123-provenance.json) include APK and image hashes. See [Daily Inspiration](configuration.md#daily-inspiration) and the [upgrade guide](releases/v1.42.0.md).

## Historical stable 1.41.0 interface

Fire TV UI 1.41.0 (code 122) on Google TV API 34 at 1920x1080. Both tiles open the same list. These examples use sample entries.

<table>
  <tr>
    <td><img src="../art/screenshots/notes-home-ui1410-code122-api34.png" alt="Fire TV UI 1.41.0 Small and regular tiles showing the same household list"><br>Small and regular tiles showing the same household list</td>
    <td><img src="../art/screenshots/notes-list-ui1410-code122-api34.png" alt="Fire TV UI 1.41.0 A note and an unfinished list item"><br>A note and an unfinished list item</td>
    <td><img src="../art/screenshots/notes-actions-ui1410-code122-api34.png" alt="Fire TV UI 1.41.0 Marking an item done, editing it or deleting it"><br>Marking an item done, editing it or deleting it</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1410-code122-provenance.json) include APK and image hashes. See [Notes and Lists](configuration.md#notes-and-lists) and the [upgrade guide](releases/v1.41.0.md).

## Historical stable 1.40.0 interface

Fire TV UI 1.40.0 (code 121) on Google TV API 34 at 1920x1080. These are examples of the built-in entertainment readings.

<table>
  <tr>
    <td><img src="../art/screenshots/daily-horoscope-ui1400-code121-api34.png" alt="Fire TV UI 1.40.0 Daily Horoscope selected on Home"><br>Daily Horoscope selected on Home</td>
    <td><img src="../art/screenshots/horoscope-sign-ui1400-code121-api34.png" alt="Fire TV UI 1.40.0 Choosing a sign with the remote"><br>Choosing a sign with the remote</td>
    <td><img src="../art/screenshots/horoscope-reading-ui1400-code121-api34.png" alt="Fire TV UI 1.40.0 Reading and lucky color for Leo"><br>Reading and lucky color for Leo</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1400-code121-provenance.json) include APK and image hashes. See [Daily Horoscope](configuration.md#daily-horoscope) and the [upgrade guide](releases/v1.40.0.md).

## Historical stable 1.39.0 interface

Fire TV UI 1.39.0 (code 120) on Google TV API 34 at 1920x1080. These offline examples use reference coordinates for two selected cities.

<table>
  <tr>
    <td><img src="../art/screenshots/sun-moon-ui1390-code120-api34.png" alt="Fire TV UI 1.39.0 Longyearbyen and London on Home"><br>Longyearbyen and London on Home</td>
    <td><img src="../art/screenshots/sun-moon-city-ui1390-code120-api34.png" alt="Fire TV UI 1.39.0 Choosing a location in Europe"><br>Choosing a location in Europe</td>
    <td><img src="../art/screenshots/sun-moon-details-ui1390-code120-api34.png" alt="Fire TV UI 1.39.0 Local date, daylight and estimated moon phase"><br>Local date, daylight and estimated moon phase</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1390-code120-provenance.json) include APK and image hashes. See [Sun and Moon](configuration.md#sun-and-moon) and the [upgrade guide](releases/v1.39.0.md).

## Historical stable 1.38.0 interface

Fire TV UI 1.38.0 (code 119) on Google TV API 34 at 1920x1080. Available apps and settings vary by device.

<table>
  <tr>
    <td><img src="../art/screenshots/quick-actions-ui1380-code119-api34.png" alt="Fire TV UI 1.38.0 A group of three shortcuts on Home"><br>A group of three shortcuts on Home</td>
    <td><img src="../art/screenshots/quick-actions-list-ui1380-code119-api34.png" alt="Fire TV UI 1.38.0 An app and two TV settings"><br>An app and two TV settings</td>
    <td><img src="../art/screenshots/quick-actions-choices-ui1380-code119-api34.png" alt="Fire TV UI 1.38.0 Choosing a supported TV setting"><br>Choosing a supported TV setting</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1380-code119-provenance.json) include APK and image hashes. See [Quick Actions](configuration.md#quick-actions) and the [upgrade guide](releases/v1.38.0.md).

## Historical stable 1.37.0 interface

Fire TV UI 1.37.0 (code 118) on Google TV API 34 at 1920x1080. These are local widget timers. System sleep settings are separate.

<table>
  <tr>
    <td><img src="../art/screenshots/timer-home-ui1370-code118-api34.png" alt="Fire TV UI 1.37.0 Five-minute timer running on Home"><br>Five-minute timer running on Home</td>
    <td><img src="../art/screenshots/timer-paused-ui1370-code118-api34.png" alt="Fire TV UI 1.37.0 Resume or change a paused timer"><br>Resume or change a paused timer</td>
    <td><img src="../art/screenshots/timer-sound-ui1370-code118-api34.png" alt="Fire TV UI 1.37.0 Optional chime selected"><br>Optional chime selected</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1370-code118-provenance.json) include APK and image hashes. See [Timer](configuration.md#timer) and the [upgrade guide](releases/v1.37.0.md).

## Historical stable 1.36.0 interface

Fire TV UI 1.36.0 (code 117) on Google TV API 34 at 1920x1080. Addresses belong to the emulator’s virtual network.

<table>
  <tr>
    <td><img src="../art/screenshots/network-status-ui1360-code117-api34.png" alt="Fire TV UI 1.36.0 Ethernet address on Home"><br>Ethernet address on Home</td>
    <td><img src="../art/screenshots/network-details-ui1360-code117-api34.png" alt="Fire TV UI 1.36.0 Read-only local network details"><br>Read-only local network details</td>
    <td><img src="../art/screenshots/network-large-ui1360-code117-api34.png" alt="Fire TV UI 1.36.0 Network details at 150% text size"><br>Network details at 150% text size</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1360-code117-provenance.json) include APK and image hashes. See [Network Status](configuration.md#network-status) and the [upgrade guide](releases/v1.36.0.md).

## Historical stable 1.35.0 interface

Fire TV UI 1.35.0 (code 116) on Google TV API 34 at 1920x1080. The values reflect the emulator display and Android media stream.

<table>
  <tr>
    <td><img src="../art/screenshots/tv-audio-ui1350-code116-api34.png" alt="Fire TV UI 1.35.0 Android media volume and display mode on Home"><br>Android media volume and display mode on Home</td>
    <td><img src="../art/screenshots/tv-audio-details-ui1350-code116-api34.png" alt="Fire TV UI 1.35.0 Available audio outputs and refresh rate"><br>Available audio outputs and refresh rate</td>
    <td><img src="../art/screenshots/tv-audio-muted-ui1350-code116-api34.png" alt="Fire TV UI 1.35.0 Muted media on Home"><br>Muted media on Home</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1350-code116-provenance.json) include APK and image hashes. See [TV and Audio](configuration.md#tv-and-audio) and the [upgrade guide](releases/v1.35.0.md).

## Historical stable 1.34.0 interface

Fire TV UI 1.34.0 (code 115) on Google TV API 34 at 1920x1080. The test album contains copies of the bundled Autumn and Christmas scenes.

<table>
  <tr>
    <td><img src="../art/screenshots/photo-frames-ui1340-code115-api34.png" alt="Fire TV UI 1.34.0 Two independent frames on Home"><br>Two independent frames on Home</td>
    <td><img src="../art/screenshots/photo-frame-access-ui1340-code115-api34.png" alt="Fire TV UI 1.34.0 Photo selection and access settings"><br>Photo selection and access settings</td>
    <td><img src="../art/screenshots/photo-frame-preview-ui1340-code115-api34.png" alt="Fire TV UI 1.34.0 Preview before adding a photo"><br>Preview before adding a photo</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1340-code115-provenance.json) include APK and image hashes. See [Photo Frame](configuration.md#photo-frame) and the [upgrade guide](releases/v1.34.0.md).

## Historical stable 1.33.0 interface

Fire TV UI 1.33.0 (code 114) on Google TV API 34 at 1920x1080. Each clock uses the time zone selected for that tile.

<table>
  <tr>
    <td><img src="../art/screenshots/world-clock-ui1330-code114-api34.png" alt="Fire TV UI 1.33.0 Kiritimati and Tokyo on different dates"><br>Kiritimati and Tokyo on different dates</td>
    <td><img src="../art/screenshots/world-clock-setup-ui1330-code114-api34.png" alt="Fire TV UI 1.33.0 City shortcuts and region browser"><br>City shortcuts and region browser</td>
    <td><img src="../art/screenshots/world-clock-pacific-ui1330-code114-api34.png" alt="Fire TV UI 1.33.0 Selecting Kiritimati from the Pacific region"><br>Selecting Kiritimati from the Pacific region</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1330-code114-provenance.json) include APK and image hashes. See [World Clock](configuration.md#world-clock) and the [upgrade guide](releases/v1.33.0.md).

## Historical stable 1.32.0 interface

Fire TV UI 1.32.0 (code 113) on Google TV API 34 at 1920x1080. The event labels and dates are examples.

<table>
  <tr>
    <td><img src="../art/screenshots/countdown-ui1320-code113-api34.png" alt="Fire TV UI 1.32.0 Two countdowns on Home"><br>Two countdowns on Home</td>
    <td><img src="../art/screenshots/countdown-editor-ui1320-code113-api34.png" alt="Fire TV UI 1.32.0 Adjusting a named countdown"><br>Adjusting a named countdown</td>
    <td><img src="../art/screenshots/countdown-date-ui1320-code113-api34.png" alt="Fire TV UI 1.32.0 Choosing a future time"><br>Choosing a future time</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1320-code113-provenance.json) include APK and image hashes. See [Countdown](configuration.md#countdown) and the [upgrade guide](releases/v1.32.0.md).

## Historical stable 1.31.0 interface

Fire TV UI 1.31.0 (code 112) on Google TV API 34 at 1920x1080. A local test player provided sample tracks through an Android media session.

<table>
  <tr>
    <td><img src="../art/screenshots/playing-ui1310-code112-api34.png" alt="Fire TV UI 1.31.0 Now Playing selected on Home"><br>Now Playing selected on Home</td>
    <td><img src="../art/screenshots/playback-controls-ui1310-code112-api34.png" alt="Fire TV UI 1.31.0 Play and Next for a paused track"><br>Play and Next for a paused track</td>
    <td><img src="../art/screenshots/playback-readonly-ui1310-code112-api34.png" alt="Fire TV UI 1.31.0 A player that shares a title without controls"><br>A player that shares a title without controls</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1310-code112-provenance.json) include APK and image hashes. See [Now Playing](configuration.md#now-playing) and the [upgrade guide](releases/v1.31.0.md).

## Historical stable 1.30.0 interface

Fire TV UI 1.30.0 (code 111) on Google TV API 34 at 1920x1080. Help includes examples from earlier 1.x versions. The version and results inside the Updates example are sample data.

<table>
  <tr>
    <td><img src="../art/screenshots/help-topics-ui1300-code111-api34.png" alt="Fire TV UI 1.30.0 Browse topics with Up and Down"><br>Browse topics with Up and Down</td>
    <td><img src="../art/screenshots/help-shortcuts-ui1300-code111-api34.png" alt="Fire TV UI 1.30.0 Test a printed app button"><br>Test a printed app button</td>
    <td><img src="../art/screenshots/help-enlarged-ui1300-code111-api34.png" alt="Fire TV UI 1.30.0 An enlarged example of checking one app"><br>An enlarged example of checking one app</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1300-code111-provenance.json) include APK and image hashes. See [Help](configuration.md#help) and the [upgrade guide](releases/v1.30.0.md).

## Historical stable 1.29.1 interface

Fire TV UI 1.29.1 (code 110) on Google TV API 34 at 1920x1080. At 150% system text, the selected row stays visible after a check and when moving back up the list. Empty test packages represent AndroSaver and Aquarium Live.

<table>
  <tr>
    <td><img src="../art/screenshots/update-message-ui1291-code110-api34.png" alt="Fire TV UI 1.29.1 Expanded result with Why blocked focused"><br>Expanded result with Why blocked focused</td>
    <td><img src="../art/screenshots/update-last-ui1291-code110-api34.png" alt="Fire TV UI 1.29.1 The last app and its update instructions"><br>The last app and its update instructions</td>
    <td><img src="../art/screenshots/update-install-ui1291-code110-api34.png" alt="Fire TV UI 1.29.1 Back on Install update for Aerial Views"><br>Back on Install update for Aerial Views</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1291-code110-provenance.json) include APK and image hashes. See [Using the remote](updates.md#using-the-remote) and the [upgrade guide](releases/v1.29.1.md).

## Historical stable 1.29.0 interface

Fire TV UI 1.29.0 (code 109) on Google TV API 34 at 1920x1080. The first two screens show High contrast. The third shows the confirmation before applying it with enlarged system text.

<table>
  <tr>
    <td><img src="../art/screenshots/contrast-panel-ui1290-code109-api34.png" alt="Fire TV UI 1.29.0 Yellow focus on the black settings panel"><br>Yellow focus on the black settings panel</td>
    <td><img src="../art/screenshots/contrast-picker-ui1290-code109-api34.png" alt="Fire TV UI 1.29.0 High contrast in the preset list"><br>High contrast in the preset list</td>
    <td><img src="../art/screenshots/contrast-large-ui1290-code109-api34.png" alt="Fire TV UI 1.29.0 Confirming the change at 150% text size"><br>Confirming the change at 150% text size</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1290-code109-provenance.json) include APK and image hashes. See [Appearance presets](backgrounds-and-overlays.md#appearance-presets) and the [upgrade guide](releases/v1.29.0.md).

## Historical stable 1.28.6 interface

Fire TV UI 1.28.6 (code 108) on Google TV API 34 at 1920x1080. Empty test packages represent the installed apps. The launcher checked published metadata without installing either blocked release.

<table>
  <tr>
    <td><img src="../art/screenshots/blocked-app-ui1286-code108-api34.png" alt="Fire TV UI 1.28.6 AndroSaver with Why blocked focused"><br>AndroSaver with Why blocked focused</td>
    <td><img src="../art/screenshots/blocked-release-ui1286-code108-api34.png" alt="Fire TV UI 1.28.6 The blocked release and the option to check again"><br>The blocked release and the option to check again</td>
    <td><img src="../art/screenshots/blocked-summary-ui1286-code108-api34.png" alt="Fire TV UI 1.28.6 Two blocked releases counted separately"><br>Two blocked releases counted separately</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1286-code108-provenance.json) include APK and image hashes. See [Blocked releases](updates.md#blocked-releases) and the [upgrade guide](releases/v1.28.6.md).

## Historical stable 1.28.5 interface

Fire TV UI 1.28.5 (code 107) on Google TV API 34 at 1920x1080. The individual check found Aerial Views 1.9.1 while GitHub limited API requests. The next check used the saved result.

<table>
  <tr>
    <td><img src="../art/screenshots/single-app-update-ui1285-code107-api34.png" alt="Fire TV UI 1.28.5 Aerial Views update found with Check this app"><br>Aerial Views update found with Check this app</td>
    <td><img src="../art/screenshots/cached-update-ui1285-code107-api34.png" alt="Fire TV UI 1.28.5 The same update with the original check time"><br>The same update with the original check time</td>
    <td><img src="../art/screenshots/installed-update-ui1285-code107-api34.png" alt="Fire TV UI 1.28.5 Installed Aerial Views 1.9.1 with focus restored"><br>Installed Aerial Views 1.9.1 with focus restored</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1285-code107-provenance.json) include APK and image hashes. See [App update checks](updates.md#reading-the-results) and the [upgrade guide](releases/v1.28.5.md).

## Historical stable 1.28.4 interface

Fire TV UI 1.28.4 (code 106) on Google TV API 34 at 1920x1080. A simulated Google Reference remote supplied the Netflix button. The TV must pass the shortcut to the launcher.

<table>
  <tr>
    <td><img src="../art/screenshots/learn-shortcut-ui1284-code106-api34.png" alt="Fire TV UI 1.28.4 Learn a button with the countdown running"><br>Learn a button with the countdown running</td>
    <td><img src="../art/screenshots/choose-shortcut-ui1284-code106-api34.png" alt="Fire TV UI 1.28.4 Choosing an app for the Netflix button"><br>Choosing an app for the Netflix button</td>
    <td><img src="../art/screenshots/test-shortcut-ui1284-code106-api34.png" alt="Fire TV UI 1.28.4 Test confirms that Netflix opens Live TV"><br>Test confirms that Netflix opens Live TV</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1284-code106-provenance.json) include APK and image hashes. See [Remote buttons](device-controls.md#remote-buttons) and the [upgrade guide](releases/v1.28.4.md).

## Historical stable 1.28.3 interface

Fire TV UI 1.28.3 (code 105) on Google TV API 34 at 1920x1080. The first two screens show what happens when you allow file access for Fire TV UI and return to Updates.

<table>
  <tr>
    <td><img src="../art/screenshots/icon-access-ui1283-code105-api34.png" alt="Fire TV UI 1.28.3 Allow icon file access"><br>Allow icon file access</td>
    <td><img src="../art/screenshots/icons-restored-ui1283-code105-api34.png" alt="Fire TV UI 1.28.3 One icon restored and 47 kept"><br>One icon restored and 47 kept</td>
    <td><img src="../art/screenshots/install-action-ui1283-code105-api34.png" alt="Fire TV UI 1.28.3 Aerial Views with Install update focused"><br>Aerial Views with Install update focused</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1283-code105-provenance.json) include APK and image hashes. See [Shared icon access](updates.md#shared-icon-access) and the [upgrade guide](releases/v1.28.3.md).

## Historical stable 1.28.2 interface

Fire TV UI 1.28.2 (code 104) on Google TV API 34 at 1920x1080. The first two screens show a single app check. The last screen shows the result after a full scan and installation. The launcher was tested before publication, when the latest public build was 1.28.1.

<table>
  <tr>
    <td><img src="../art/screenshots/icon-refresh-ui1282-code104-api34.png" alt="Fire TV UI 1.28.2 Focus stays on Add missing icon files"><br>Focus stays on Add missing icon files</td>
    <td><img src="../art/screenshots/aerial-update-ui1282-code104-api34.png" alt="Fire TV UI 1.28.2 Install update for Aerial Views"><br>Install update for Aerial Views</td>
    <td><img src="../art/screenshots/aerial-installed-ui1282-code104-api34.png" alt="Fire TV UI 1.28.2 Aerial Views after the confirmed update"><br>Aerial Views after the confirmed update</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1282-code104-provenance.json) include APK and image hashes. See [Using the remote](updates.md#using-the-remote) and the [upgrade guide](releases/v1.28.2.md).

## Historical stable 1.28.1 interface

Fire TV UI 1.28.1 (code 103) on Google TV API 34 at 1920x1080. These captures show a clean installation on a Google TV emulator. The [original Fire TV app grid](../art/screenshots/home-ui-1.4.1-code40-fire-tv-1920.png) shows a physical TV running 1.4.1 with a larger app library.

<table>
  <tr>
    <td><img src="../art/screenshots/settings-ui1281-code103-api34.png" alt="Fire TV UI 1.28.1 Launcher settings"><br>Launcher settings</td>
    <td><img src="../art/screenshots/layout-ui1281-code103-api34.png" alt="Fire TV UI 1.28.1 Apps, widgets and layout controls"><br>Apps, widgets and layout controls</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1281-code103-provenance.json) include APK and image hashes. See the [upgrade guide](releases/v1.28.1.md).

## Historical stable 1.28.0 interface

Fire TV UI 1.28.0 (code 102) on Google TV API 34 at 1920x1080. The sample server responses contain fictional titles without artwork.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1280-code102-api34.png" alt="Fire TV UI 1.28.0 Home with two sample Plex feeds"><br>Home with two sample Plex feeds</td>
    <td><img src="../art/screenshots/defaults-ui1280-code102-api34.png" alt="Fire TV UI 1.28.0 Default library feeds after upgrading"><br>Default library feeds after upgrading</td>
    <td><img src="../art/screenshots/recent-ui1280-code102-api34.png" alt="Fire TV UI 1.28.0 Recently Added enabled with the separate feeds off"><br>Recently Added enabled with the separate feeds off</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1280-code102-provenance.json) include APK and image hashes. See [Personal Plex server](featured-cards.md#personal-plex-server) and the [upgrade guide](releases/v1.28.0.md).

## Historical stable 1.27.2 interface

Fire TV UI 1.27.2 (code 101) on Google TV API 34 at 1920x1080. The second capture shows a connection timeout. The third shows the same app after retry, when 1.27.1 was still the latest public release.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1272-code101-api34.png" alt="Fire TV UI 1.27.2 Home after upgrading"><br>Home after upgrading</td>
    <td><img src="../art/screenshots/timeout-ui1272-code101-api34.png" alt="Fire TV UI 1.27.2 Connection timeout with Retry check focused"><br>Connection timeout with Retry check focused</td>
    <td><img src="../art/screenshots/retry-ui1272-code101-api34.png" alt="Fire TV UI 1.27.2 Release details after a successful retry"><br>Release details after a successful retry</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1272-code101-provenance.json) include APK and image hashes. See [update checks](updates.md) and the [upgrade guide](releases/v1.27.2.md).

## Historical stable 1.27.1 interface

Fire TV UI 1.27.1 (code 100) on Google TV API 34 at 1920x1080. The landscape images come from an example icon pack used for testing. The bundled gallery still has 48 logos.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1271-code100-api34.png" alt="Fire TV UI 1.27.1 Home with a selected vector icon"><br>Home with a selected vector icon</td>
    <td><img src="../art/screenshots/pack-ui1271-code100-api34.png" alt="Fire TV UI 1.27.1 Two sample vector icons"><br>Two sample vector icons</td>
    <td><img src="../art/screenshots/built-in-ui1271-code100-api34.png" alt="Fire TV UI 1.27.1 Built-in logo picker"><br>Built-in logo picker</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1271-code100-provenance.json) include APK and image hashes. See [choosing icons](icons.md) and the [upgrade guide](releases/v1.27.1.md).

## Historical stable 1.27.0 interface

Fire TV UI 1.27.0 (code 99) on Google TV API 34 at 1920x1080. Lagoon is optional. Installing the update keeps your current appearance.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1270-code99-api34.png" alt="Fire TV UI 1.27.0 Home with the Lagoon app border"><br>Home with the Lagoon app border</td>
    <td><img src="../art/screenshots/lagoon-ui1270-code99-api34.png" alt="Fire TV UI 1.27.0 Lagoon settings with Reduce motion"><br>Lagoon settings with Reduce motion</td>
    <td><img src="../art/screenshots/dialog-ui1270-code99-api34.png" alt="Fire TV UI 1.27.0 Lagoon preset details"><br>Lagoon preset details</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1270-code99-provenance.json) include APK and image hashes. See [Appearance presets](backgrounds-and-overlays.md#appearance-presets) and the [upgrade guide](releases/v1.27.0.md).

## Historical stable 1.26.1 interface

Fire TV UI 1.26.1 (code 98) on Google TV API 34 at 1920x1080. Left and Right stop at the first and last actions on the same screensaver.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1261-code98-api34.png" alt="Fire TV UI 1.26.1 Home after the update"><br>Home after the update</td>
    <td><img src="../art/screenshots/configure-ui1261-code98-api34.png" alt="Fire TV UI 1.26.1 Left stops at Configure"><br>Left stops at Configure</td>
    <td><img src="../art/screenshots/activate-ui1261-code98-api34.png" alt="Fire TV UI 1.26.1 Right stops at Set active"><br>Right stops at Set active</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1261-code98-provenance.json) include APK and image hashes. See [screensaver controls](device-controls.md#screensavers) and the [upgrade guide](releases/v1.26.1.md).

## Historical stable 1.26.0 interface

Fire TV UI 1.26.0 (code 97) on Google TV API 34 at 1920x1080. The same switch is shown at normal and enlarged system text sizes.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1260-code97-api34.png" alt="Fire TV UI 1.26.0 Home with Firefly drift and Quiet particles paused"><br>Home with Firefly drift and Quiet particles paused</td>
    <td><img src="../art/screenshots/motion-ui1260-code97-api34.png" alt="Fire TV UI 1.26.0 Reduce motion enabled"><br>Reduce motion enabled</td>
    <td><img src="../art/screenshots/large-text-ui1260-code97-api34.png" alt="Fire TV UI 1.26.0 Reduce motion at 150% system text size"><br>Reduce motion at 150% system text size</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1260-code97-provenance.json) include APK and image hashes. See [Reduce motion](backgrounds-and-overlays.md#reduce-motion) and the [upgrade guide](releases/v1.26.0.md).

## Historical stable 1.25.6 interface

Fire TV UI 1.25.6 (code 96) on Google TV API 34 at 1920x1080. The catalog explains why a download is unavailable. Updates shows the installed and published versions of Snoozy.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1256-code96-api34.png" alt="Fire TV UI 1.25.6 Home after a fresh installation"><br>Home after a fresh installation</td>
    <td><img src="../art/screenshots/catalog-ui1256-code96-api34.png" alt="Fire TV UI 1.25.6 A withheld screensaver download"><br>A withheld screensaver download</td>
    <td><img src="../art/screenshots/updates-ui1256-code96-api34.png" alt="Fire TV UI 1.25.6 Snoozy matches its mirrored release"><br>Snoozy matches its mirrored release</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1256-code96-provenance.json) include APK and image hashes. See [update checks](updates.md) and the [upgrade guide](releases/v1.25.6.md).

## Historical stable 1.25.5 interface

Fire TV UI 1.25.5 (code 95) on Google TV API 34 at 1920x1080. The welcome notice still appears on a new installation when a backup has already been imported.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1255-code95-api34.png" alt="Fire TV UI 1.25.5 Home after a fresh installation"><br>Home after a fresh installation</td>
    <td><img src="../art/screenshots/welcome-ui1255-code95-api34.png" alt="Fire TV UI 1.25.5 First launch after importing a backup"><br>First launch after importing a backup</td>
    <td><img src="../art/screenshots/backup-ui1255-code95-api34.png" alt="Fire TV UI 1.25.5 Backup and restore options"><br>Backup and restore options</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1255-code95-provenance.json) include APK and image hashes. See [fresh installation defaults](fresh-defaults.md) and the [upgrade guide](releases/v1.25.5.md).

## Historical stable 1.25.4 interface

Fire TV UI 1.25.4 (code 94) on Google TV API 34 at 1920x1080. All three examples show the same selected All Apps shortcut. The grid changes color against the white highlight.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1254-code94-api34.png" alt="Fire TV UI 1.25.4 All Apps with default focus"><br>All Apps with default focus</td>
    <td><img src="../art/screenshots/all-apps-border-ui1254-code94-api34.png" alt="Fire TV UI 1.25.4 Border only"><br>Border only</td>
    <td><img src="../art/screenshots/all-apps-fill-ui1254-code94-api34.png" alt="Fire TV UI 1.25.4 Color and border"><br>Color and border</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1254-code94-provenance.json) include APK and image hashes. See [Layout and focus](configuration.md#layout-and-focus) and the [upgrade guide](releases/v1.25.4.md).

## Historical stable 1.25.3 interface

Fire TV UI 1.25.3 (code 93) on Google TV API 34 at 1920x1080. Lab TV Remote simulates the Google Reference remote. The last screen shows the apps assigned to its two shortcuts.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1253-code93-api34.png" alt="Fire TV UI 1.25.3 Home after upgrading"><br>Home after upgrading</td>
    <td><img src="../art/screenshots/shortcut-test-ui1253-code93-api34.png" alt="Fire TV UI 1.25.3 Test a button with a simulated remote"><br>Test a button with a simulated remote</td>
    <td><img src="../art/screenshots/remote-buttons-ui1253-code93-api34.png" alt="Fire TV UI 1.25.3 Two saved shortcuts after restarting"><br>Two saved shortcuts after restarting</td>
  </tr>
</table>

[Capture details](../art/screenshots/ui1253-code93-provenance.json) include the signed APK and image hashes. See the [remote button guide](device-controls.md#remote-buttons) for supported keys and [release notes](releases/v1.25.3.md#verification-and-limits) for test limits.

## Historical stable 1.25.2 interface

Unmodified native captures from production-signed Fire TV UI 1.25.2/code 92 on Google TV API 34 at 1920x1080. Your installed apps and saved choices determine your Home. The larger-text capture shows border opacity still selected after Android reloads the screen.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1252-code92-api34.png" alt="Fire TV UI 1.25.2 Home after installation"><br>Home after installation</td>
    <td><img src="../art/screenshots/app-focus-ui1252-code92-api34.png" alt="Fire TV UI 1.25.2 App hover and focus controls"><br>App hover and focus controls</td>
    <td><img src="../art/screenshots/large-app-focus-ui1252-code92-api34.png" alt="Fire TV UI 1.25.2 Retained border opacity selection at 150 percent text size"><br>Retained border opacity selection at 150 percent text size</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui1252-code92-provenance.json) records the signed APK and image hashes. See the [release notes](releases/v1.25.2.md#verification-and-limits) for upgrade checks and limitations. Earlier galleries below are historical.


## Historical stable 1.25.1 interface

Unmodified native captures from production-signed Fire TV UI 1.25.1/code 91 on Google TV API 34 at 1920x1080. These examples use sample saved setups and the emulator's installed apps. Your installed apps and saved choices determine your Home. The Retry example uses an injected loading failure in the isolated emulator.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui1251-code91-api34.png" alt="Fire TV UI 1.25.1 Existing Home"><br>Existing Home</td>
    <td><img src="../art/screenshots/saved-setups-ui1251-code91-api34.png" alt="Fire TV UI 1.25.1 Selected saved setup"><br>Selected saved setup</td>
    <td><img src="../art/screenshots/empty-setups-ui1251-code91-api34.png" alt="Fire TV UI 1.25.1 Empty saved setup library"><br>Empty saved setup library</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/retry-setups-ui1251-code91-api34.png" alt="Fire TV UI 1.25.1 Retry after a load failure"><br>Retry after a load failure</td>
    <td><img src="../art/screenshots/large-setups-ui1251-code91-api34.png" alt="Fire TV UI 1.25.1 Last setup at 150 percent text size"><br>Last setup at 150 percent text size</td>
    <td><img src="../art/screenshots/large-overlay-ui1251-code91-api34.png" alt="Fire TV UI 1.25.1 Overlay selection retained at 150 percent text size"><br>Overlay selection retained at 150 percent text size</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui1251-code91-provenance.json) records the signed APK and image hashes. See the [release notes](releases/v1.25.1.md#verification-and-limits) for upgrade checks and limitations. Earlier galleries below are historical.


## Historical stable 1.25.0 interface

Unmodified native captures from production-signed Fire TV UI 1.25.0/code 90 on Google TV API 34 at 1920x1080. The existing production Home and controls are retained. Channel artwork comes from installed-app test packages; these screenshots show artwork and navigation, not service playback. Your installed apps and saved choices determine your Home.

<table>
  <tr>
    <td><img src="../art/screenshots/home-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 existing Home"><br>Existing Home</td>
    <td><img src="../art/screenshots/channels-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 installed channel artwork"><br>Channel icons</td>
    <td><img src="../art/screenshots/channels-last-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 later channel choices with AirPlay selected"><br>More installed channels</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/icons-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 original 48 HD icons"><br>Original HD logos</td>
    <td><img src="../art/screenshots/large-text-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 channel chooser at 150 percent font scale"><br>Larger text</td>
    <td><img src="../art/screenshots/large-text-last-ui125-code90-api34.png" alt="Fire TV UI 1.25.0 last channel reachable with larger text"><br>Last channel at larger text</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui125-code90-provenance.json) records the signed APK and image hashes. Upgrade verification and limitations are in the [release notes](releases/v1.25.0.md#verification-and-limits). Earlier galleries below are historical.


## Historical stable 1.24.0 interface

Unmodified native captures from production-signed Fire TV UI 1.24.0/code 89 on Google TV API 34 at 1920x1080. These examples use the emulator's installed apps. Your apps, cards, widgets and saved choices determine your Home. Holiday scenes are optional; the original layout and HD artwork remain available. All 41 scenes were rendered and reviewed on the native platform.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui124-code89-api34.png"><img src="../art/screenshots/home-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Halloween background on the existing Home"></a><br>Halloween background on the existing Home</td>
    <td><a href="../art/screenshots/holiday-chooser-ui124-code89-api34.png"><img src="../art/screenshots/holiday-chooser-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Holiday scene chooser"></a><br>Holiday scene chooser</td>
    <td><a href="../art/screenshots/background-editor-ui124-code89-api34.png"><img src="../art/screenshots/background-editor-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Christmas background with animation enabled"></a><br>Christmas background with animation enabled</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/lunar_new_year-ui124-code89-api34.png"><img src="../art/screenshots/lunar_new_year-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Lunar New Year scene"></a><br>Lunar New Year scene</td>
    <td><a href="../art/screenshots/valentine-ui124-code89-api34.png"><img src="../art/screenshots/valentine-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Valentine's Day scene"></a><br>Valentine's Day scene</td>
    <td><a href="../art/screenshots/ramadan-ui124-code89-api34.png"><img src="../art/screenshots/ramadan-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Ramadan scene"></a><br>Ramadan scene</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/gurpurab-ui124-code89-api34.png"><img src="../art/screenshots/gurpurab-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Gurpurab scene"></a><br>Gurpurab scene</td>
    <td><a href="../art/screenshots/paryushan-ui124-code89-api34.png"><img src="../art/screenshots/paryushan-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Paryushan scene"></a><br>Paryushan scene</td>
    <td><a href="../art/screenshots/kwanzaa-ui124-code89-api34.png"><img src="../art/screenshots/kwanzaa-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Kwanzaa scene"></a><br>Kwanzaa scene</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/nowruz-ui124-code89-api34.png"><img src="../art/screenshots/nowruz-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Nowruz scene"></a><br>Nowruz scene</td>
    <td><a href="../art/screenshots/juneteenth-ui124-code89-api34.png"><img src="../art/screenshots/juneteenth-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Juneteenth scene"></a><br>Juneteenth scene</td>
    <td><a href="../art/screenshots/summer-ui124-code89-api34.png"><img src="../art/screenshots/summer-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Summer solstice scene"></a><br>Summer solstice scene</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/overlay-ui124-code89-api34.png"><img src="../art/screenshots/overlay-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Independent leaves overlay over the existing wallpaper"></a><br>Independent leaves overlay over the existing wallpaper</td>
    <td><a href="../art/screenshots/still-ui124-code89-api34.png"><img src="../art/screenshots/still-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Still mode for the illustrated background"></a><br>Still mode for the illustrated background</td>
    <td><a href="../art/screenshots/saved-setup-ui124-code89-api34.png"><img src="../art/screenshots/saved-setup-ui124-code89-api34.png" alt="Fire TV UI 1.24.0 Named holiday setup"></a><br>Named holiday setup</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui124-code89-provenance.json) records the exact signed APK and raw image hashes. Earlier release galleries below are historical.

## Fire TV UI 1.23.0, code 87

Unmodified native captures from production-signed Fire TV UI 1.23.0/code 87 on Android TV API 34 at 1920x1080. This isolated lab uses synthetic recommendations and a sample Plex row to show the actual interface safely. These images do not demonstrate real vendor feeds or personal account availability. Your installed apps, shared content and saved choices determine your Home. The original layout and HD artwork remain available.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui123-code87-api34.png"><img src="../art/screenshots/home-ui123-code87-api34.png" alt="Fire TV UI 1.23.0 Existing Home with sample content cards"></a><br>Existing Home with sample content cards</td>
    <td><a href="../art/screenshots/card-menu-ui123-code87-api34.png"><img src="../art/screenshots/card-menu-ui123-code87-api34.png" alt="Fire TV UI 1.23.0 Card title and service hiding controls"></a><br>Card title and service hiding controls</td>
    <td><a href="../art/screenshots/featured-cards-ui123-code87-api34.png"><img src="../art/screenshots/featured-cards-ui123-code87-api34.png" alt="Fire TV UI 1.23.0 Featured cards settings"></a><br>Featured cards settings</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/card-sources-ui123-code87-api34.png"><img src="../art/screenshots/card-sources-ui123-code87-api34.png" alt="Fire TV UI 1.23.0 Independent service visibility"></a><br>Independent service visibility</td>
    <td><a href="../art/screenshots/recommendations-ui123-code87-api34.png"><img src="../art/screenshots/recommendations-ui123-code87-api34.png" alt="Fire TV UI 1.23.0 Optional app recommendation access"></a><br>Optional app recommendation access</td>
    <td><a href="../art/screenshots/source-status-ui123-code87-api34.png"><img src="../art/screenshots/source-status-ui123-code87-api34.png" alt="Fire TV UI 1.23.0 Per-service shared content status"></a><br>Per-service shared content status</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/source-status-down-ui123-code87-api34.png"><img src="../art/screenshots/source-status-down-ui123-code87-api34.png" alt="Fire TV UI 1.23.0 Remaining sources and feed details"></a><br>Remaining sources and feed details</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui123-code87-provenance.json) records the exact signed APK and raw image hashes. Earlier release galleries below are historical.

## Fire TV UI 1.22.0, code 86

Unmodified native captures from production-signed Fire TV UI 1.22.0/code 86 on Android TV API 34 at 1920x1080. Examples use sample apps and retained original HD logos. The PS5 artwork is a selected custom image on a sample app, not a detected console input. Holiday scenes and button mappings are optional; your apps, inputs, widgets and saved choices determine your Home.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui122-code86-api34.png"><img src="../art/screenshots/home-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Original Home with a retained HD logo"></a><br>Original Home with a retained HD logo</td>
    <td><a href="../art/screenshots/settings-ui122-code86-api34.png"><img src="../art/screenshots/settings-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Settings"></a><br>Settings</td>
    <td><a href="../art/screenshots/app-icons-ui122-code86-api34.png"><img src="../art/screenshots/app-icons-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 App focus and icon controls"></a><br>App focus and icon controls</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/icon-picker-ui122-code86-api34.png"><img src="../art/screenshots/icon-picker-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Original 48 HD logos"></a><br>Original 48 HD logos</td>
    <td><a href="../art/screenshots/remote-buttons-ui122-code86-api34.png"><img src="../art/screenshots/remote-buttons-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Home app-button controls"></a><br>Home app-button controls</td>
    <td><a href="../art/screenshots/enlarged-menu-ui122-code86-api34.png"><img src="../art/screenshots/enlarged-menu-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Readable enlarged menu text"></a><br>Readable enlarged menu text</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/halloween-ui122-code86-api34.png"><img src="../art/screenshots/halloween-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Halloween scene"></a><br>Halloween scene</td>
    <td><a href="../art/screenshots/christmas-ui122-code86-api34.png"><img src="../art/screenshots/christmas-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Christmas scene"></a><br>Christmas scene</td>
    <td><a href="../art/screenshots/winter-solstice-ui122-code86-api34.png"><img src="../art/screenshots/winter-solstice-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Winter solstice scene"></a><br>Winter solstice scene</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/hanukkah-ui122-code86-api34.png"><img src="../art/screenshots/hanukkah-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Hanukkah scene"></a><br>Hanukkah scene</td>
    <td><a href="../art/screenshots/diwali-ui122-code86-api34.png"><img src="../art/screenshots/diwali-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Diwali scene"></a><br>Diwali scene</td>
    <td><a href="../art/screenshots/holiday-chooser-ui122-code86-api34.png"><img src="../art/screenshots/holiday-chooser-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Illustrated scenes and palette choices"></a><br>Illustrated scenes and palette choices</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/background-editor-ui122-code86-api34.png"><img src="../art/screenshots/background-editor-ui122-code86-api34.png" alt="Fire TV UI 1.22.0 Background editor"></a><br>Background editor</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui122-code86-provenance.json) records the exact signed APK and raw image hashes. Earlier releases remain labeled below.

## Fire TV UI 1.21.0, code 85

Unmodified native captures from production-signed Fire TV UI 1.21.0/code 85 on Android TV API 34 at 1920x1080. Examples use local sample apps, the original widgets and HD icons, and synthetic card feeds. Circles printed in the sample artwork are part of those images. The existing Home layout remains the default; the shared row is optional. Your apps, inputs, widgets and saved settings determine your Home layout.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui121-code85-api34.png"><img src="../art/screenshots/home-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 Existing Home layout"></a><br>Existing Home layout</td>
    <td><a href="../art/screenshots/settings-ui121-code85-api34.png"><img src="../art/screenshots/settings-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 Settings"></a><br>Settings</td>
    <td><a href="../art/screenshots/ui-settings-ui121-code85-api34.png"><img src="../art/screenshots/ui-settings-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 UI settings"></a><br>UI settings</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/mixed-home-ui121-code85-api34.png"><img src="../art/screenshots/mixed-home-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 Optional shared widgets and cards"></a><br>Optional shared widgets and cards</td>
    <td><a href="../art/screenshots/shared-order-ui121-code85-api34.png"><img src="../art/screenshots/shared-order-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 Arrange widgets and cards"></a><br>Arrange widgets and cards</td>
    <td><a href="../art/screenshots/light-widgets-ui121-code85-api34.png"><img src="../art/screenshots/light-widgets-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 Light widgets at selected 50% opacity"></a><br>Light widgets at selected 50% opacity</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/card-menu-ui121-code85-api34.png"><img src="../art/screenshots/card-menu-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 Current card controls"></a><br>Current card controls</td>
    <td><a href="../art/screenshots/app-icons-ui121-code85-api34.png"><img src="../art/screenshots/app-icons-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 App Icons controls"></a><br>App Icons controls</td>
    <td><a href="../art/screenshots/icon-picker-ui121-code85-api34.png"><img src="../art/screenshots/icon-picker-ui121-code85-api34.png" alt="Fire TV UI 1.21.0 Original 48 HD logos"></a><br>Original 48 HD logos</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui121-code85-provenance.json) records the exact signed APK and raw image hashes. Earlier releases remain labeled below.

## Fire TV UI 1.20.1, code 84

Unmodified native captures from production-signed Fire TV UI 1.20.1/code 84 on Android TV API 34 at 1920x1080. Home uses retained sample appearance choices, including an original HD custom icon and Muted solid style. Card examples use synthetic local feeds. Your apps, inputs, widgets and saved settings determine your Home layout. Updates was captured before publication, when 1.20.0 was still the latest public release.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui1201-code84-api34.png"><img src="../art/screenshots/home-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Home with retained HD artwork"></a><br>Home with retained HD artwork</td>
    <td><a href="../art/screenshots/settings-ui1201-code84-api34.png"><img src="../art/screenshots/settings-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Settings"></a><br>Settings</td>
    <td><a href="../art/screenshots/ui-settings-ui1201-code84-api34.png"><img src="../art/screenshots/ui-settings-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 UI settings"></a><br>UI settings</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/app-icons-ui1201-code84-api34.png"><img src="../art/screenshots/app-icons-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 App Icons controls"></a><br>App Icons controls</td>
    <td><a href="../art/screenshots/focus-controls-ui1201-code84-api34.png"><img src="../art/screenshots/focus-controls-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 App hover and focus controls"></a><br>App hover and focus controls</td>
    <td><a href="../art/screenshots/focus-growth-ui1201-code84-api34.png"><img src="../art/screenshots/focus-growth-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 App focus growth choices"></a><br>App focus growth choices</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/focus-shadow-ui1201-code84-api34.png"><img src="../art/screenshots/focus-shadow-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 App focus shadow choices"></a><br>App focus shadow choices</td>
    <td><a href="../art/screenshots/icon-picker-ui1201-code84-api34.png"><img src="../art/screenshots/icon-picker-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Original 48 HD logos"></a><br>Original 48 HD logos</td>
    <td><a href="../art/screenshots/custom-icon-home-ui1201-code84-api34.png"><img src="../art/screenshots/custom-icon-home-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Retained custom HD icon and Muted solid style"></a><br>Retained custom HD icon and Muted solid style</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/backgrounds-ui1201-code84-api34.png"><img src="../art/screenshots/backgrounds-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Backgrounds without previous menu bleed"></a><br>Backgrounds without previous menu bleed</td>
    <td><a href="../art/screenshots/appearance-presets-ui1201-code84-api34.png"><img src="../art/screenshots/appearance-presets-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Optional appearance presets"></a><br>Optional appearance presets</td>
    <td><a href="../art/screenshots/updates-ui1201-code84-api34.png"><img src="../art/screenshots/updates-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Installed and available release versions"></a><br>Installed and available release versions</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/updates-recheck-pending-ui1201-code84-api34.png"><img src="../art/screenshots/updates-recheck-pending-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Update recheck clears old details"></a><br>Update recheck clears old details</td>
    <td><a href="../art/screenshots/card-fallback-ui1201-code84-api34.png"><img src="../art/screenshots/card-fallback-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Missing artwork with hidden titles"></a><br>Missing artwork with hidden titles</td>
    <td><a href="../art/screenshots/card-artwork-ui1201-code84-api34.png"><img src="../art/screenshots/card-artwork-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Current title with successful artwork"></a><br>Current title with successful artwork</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/card-menu-ui1201-code84-api34.png"><img src="../art/screenshots/card-menu-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Current card controls"></a><br>Current card controls</td>
    <td><a href="../art/screenshots/saved-setup-ui1201-code84-api34.png"><img src="../art/screenshots/saved-setup-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Saved setup with unused image history"></a><br>Saved setup with unused image history</td>
    <td><a href="../art/screenshots/saved-setup-home-ui1201-code84-api34.png"><img src="../art/screenshots/saved-setup-home-ui1201-code84-api34.png" alt="Fire TV UI 1.20.1 Applied Light setup and saved layout"></a><br>Applied Light setup and saved layout</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui1201-code84-provenance.json) records the exact signed APK and raw image hashes. Earlier releases remain labeled below.

## Fire TV UI 1.20.0, code 83

Unmodified native captures from production-signed Fire TV UI 1.20.0/code 83 on Android TV API 34 at 1920x1080. These examples use stock apps and saved sample appearance choices. Your apps, inputs, widgets and saved settings determine your Home layout.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui120-code83-api34.png"><img src="../art/screenshots/home-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Home with cards disabled"></a><br>Home with cards disabled</td>
    <td><a href="../art/screenshots/settings-ui120-code83-api34.png"><img src="../art/screenshots/settings-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Settings"></a><br>Settings</td>
    <td><a href="../art/screenshots/ui-settings-ui120-code83-api34.png"><img src="../art/screenshots/ui-settings-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 UI settings"></a><br>UI settings</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/app-icons-ui120-code83-api34.png"><img src="../art/screenshots/app-icons-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 App Icons controls"></a><br>App Icons controls</td>
    <td><a href="../art/screenshots/widgets-opacity-ui120-code83-api34.png"><img src="../art/screenshots/widgets-opacity-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Clock and Year widgets at selected 50% text opacity"></a><br>Clock and Year widgets at selected 50% text opacity</td>
    <td><a href="../art/screenshots/widget-text-ui120-code83-api34.png"><img src="../art/screenshots/widget-text-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Widget text controls"></a><br>Widget text controls</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/appearance-presets-ui120-code83-api34.png"><img src="../art/screenshots/appearance-presets-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Appearance presets"></a><br>Appearance presets</td>
    <td><a href="../art/screenshots/cinematic-details-ui120-code83-api34.png"><img src="../art/screenshots/cinematic-details-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Cinematic preset details"></a><br>Cinematic preset details</td>
    <td><a href="../art/screenshots/home-cinematic-ui120-code83-api34.png"><img src="../art/screenshots/home-cinematic-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Cinematic preset applied on Home"></a><br>Cinematic preset applied on Home</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/background-editor-ui120-code83-api34.png"><img src="../art/screenshots/background-editor-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Contour field controls"></a><br>Contour field controls</td>
    <td><a href="../art/screenshots/home-contours-ui120-code83-api34.png"><img src="../art/screenshots/home-contours-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Contour field on Home with an existing HD custom icon"></a><br>Contour field on Home with an existing HD custom icon</td>
    <td><a href="../art/screenshots/home-fireflies-ui120-code83-api34.png"><img src="../art/screenshots/home-fireflies-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Firefly drift on Home"></a><br>Firefly drift on Home</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/icon-picker-ui120-code83-api34.png"><img src="../art/screenshots/icon-picker-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Original HD logo picker"></a><br>Original HD logo picker</td>
    <td><a href="../art/screenshots/custom-icon-home-ui120-code83-api34.png"><img src="../art/screenshots/custom-icon-home-ui120-code83-api34.png" alt="Fire TV UI 1.20.0 Selected HD logo with Muted solid style"></a><br>Selected HD logo with Muted solid style</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui120-code83-provenance.json) records the exact signed APK and raw image hashes. Earlier releases remain labeled below.

## Fire TV UI 1.19.0, code 82

Unmodified native captures from production-signed Fire TV UI 1.19.0/code 82 on Android TV API 34 at 1920x1080. Home and Settings use stock apps and saved sample choices. Card examples use synthetic Plex library metadata and artwork. Your apps, inputs, widgets and saved settings determine your Home layout.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui119-code82-api34.png"><img src="../art/screenshots/home-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Home with cards disabled"></a><br>Home with cards disabled</td>
    <td><a href="../art/screenshots/settings-ui119-code82-api34.png"><img src="../art/screenshots/settings-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Settings"></a><br>Settings</td>
    <td><a href="../art/screenshots/app-icons-ui119-code82-api34.png"><img src="../art/screenshots/app-icons-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 App Icons shortcut"></a><br>App Icons shortcut</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/app-focus-ui119-code82-api34.png"><img src="../art/screenshots/app-focus-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 App hover and focus"></a><br>App hover and focus</td>
    <td><a href="../art/screenshots/app-speed-ui119-code82-api34.png"><img src="../art/screenshots/app-speed-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 App focus speed"></a><br>App focus speed</td>
    <td><a href="../art/screenshots/border-opacity-ui119-code82-api34.png"><img src="../art/screenshots/border-opacity-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Focused border opacity"></a><br>Focused border opacity</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/app-growth-ui119-code82-api34.png"><img src="../art/screenshots/app-growth-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 App focus growth"></a><br>App focus growth</td>
    <td><a href="../art/screenshots/app-shadow-ui119-code82-api34.png"><img src="../art/screenshots/app-shadow-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 App focus shadow"></a><br>App focus shadow</td>
    <td><a href="../art/screenshots/card-size-ui119-code82-api34.png"><img src="../art/screenshots/card-size-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Channel card size"></a><br>Channel card size</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/cards-default-ui119-code82-api34.png"><img src="../art/screenshots/cards-default-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Default cards with sample content"></a><br>Default cards with sample content</td>
    <td><a href="../art/screenshots/cards-compact-ui119-code82-api34.png"><img src="../art/screenshots/cards-compact-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Compact cards with sample content"></a><br>Compact cards with sample content</td>
    <td><a href="../art/screenshots/cards-large-ui119-code82-api34.png"><img src="../art/screenshots/cards-large-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Large cards with sample content"></a><br>Large cards with sample content</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/icon-picker-ui119-code82-api34.png"><img src="../art/screenshots/icon-picker-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Original HD logo picker"></a><br>Original HD logo picker</td>
    <td><a href="../art/screenshots/custom-icon-home-ui119-code82-api34.png"><img src="../art/screenshots/custom-icon-home-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Selected HD logo with Muted solid style"></a><br>Selected HD logo with Muted solid style</td>
    <td><a href="../art/screenshots/plex-show-ui119-code82-api34.png"><img src="../art/screenshots/plex-show-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Personal Plex episode and whole-show controls"></a><br>Personal Plex episode and whole-show controls</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/hidden-shows-ui119-code82-api34.png"><img src="../art/screenshots/hidden-shows-ui119-code82-api34.png" alt="Fire TV UI 1.19.0 Named hidden shows and individual items"></a><br>Named hidden shows and individual items</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui119-code82-provenance.json) records the exact signed APK and raw image hashes. Earlier releases remain labeled below.

## Fire TV UI 1.18.1, code 81

Unmodified native captures from production-signed Fire TV UI 1.18.1/code 81 on Android TV API 34 at 1920x1080. Home and Settings show stock apps with cards disabled and a sample appearance. Plex details use synthetic library metadata. Your apps, inputs and saved settings determine your Home layout.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui1181-code81-api34.png"><img src="../art/screenshots/home-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Home with cards disabled"></a><br>Home with cards disabled</td>
    <td><a href="../art/screenshots/settings-ui1181-code81-api34.png"><img src="../art/screenshots/settings-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Settings"></a><br>Settings</td>
    <td><a href="../art/screenshots/app-icons-ui1181-code81-api34.png"><img src="../art/screenshots/app-icons-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 App Icons shortcut"></a><br>App Icons shortcut</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/app-focus-ui1181-code81-api34.png"><img src="../art/screenshots/app-focus-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Growth and shadow controls"></a><br>Growth and shadow controls</td>
    <td><a href="../art/screenshots/app-growth-ui1181-code81-api34.png"><img src="../art/screenshots/app-growth-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Growth choices"></a><br>Growth choices</td>
    <td><a href="../art/screenshots/app-shadow-ui1181-code81-api34.png"><img src="../art/screenshots/app-shadow-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Shadow choices"></a><br>Shadow choices</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/plex-show-ui1181-code81-api34.png"><img src="../art/screenshots/plex-show-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Personal Plex show controls"></a><br>Personal Plex show controls</td>
    <td><a href="../art/screenshots/plex-movie-ui1181-code81-api34.png"><img src="../art/screenshots/plex-movie-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Personal Plex movie controls"></a><br>Personal Plex movie controls</td>
    <td><a href="../art/screenshots/shadow-off-ui1181-code81-api34.png"><img src="../art/screenshots/shadow-off-ui1181-code81-api34.png" alt="Fire TV UI 1.18.1 Home with shadow Off"></a><br>Home with shadow Off</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui1181-code81-provenance.json) records the exact signed APK and raw image hashes. Earlier releases remain labeled below.


## Fire TV UI 1.18.0, code 80

Unmodified native captures from the production-signed Fire TV UI 1.18.0/code 80 APK on Android TV API 34 at 1920x1080. Home uses stock apps and a saved sample appearance. Card examples use a local sample feed without personal accounts or watch history. Your apps, inputs, widgets and saved appearance determine your Home layout.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui118-code80-api34.png"><img src="../art/screenshots/home-ui118-code80-api34.png" alt="Fire TV UI 1.18.0 Home with stock app tiles and no reserved card band"></a><br>Home with cards off</td>
    <td><a href="../art/screenshots/settings-ui118-code80-api34.png"><img src="../art/screenshots/settings-ui118-code80-api34.png" alt="Fire TV UI 1.18.0 Settings menu over the existing Home interface"></a><br>Settings</td>
    <td><a href="../art/screenshots/ui-settings-ui118-code80-api34.png"><img src="../art/screenshots/ui-settings-ui118-code80-api34.png" alt="Fire TV UI 1.18.0 UI settings with layout and card routes"></a><br>UI settings</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/layout-focus-ui118-code80-api34.png"><img src="../art/screenshots/layout-focus-ui118-code80-api34.png" alt="Native Layout and focus controls for Fire TV UI 1.18.0"></a><br>Layout and focus</td>
    <td><a href="../art/screenshots/app-growth-ui118-code80-api34.png"><img src="../art/screenshots/app-growth-ui118-code80-api34.png" alt="App focus growth choices including Off and 30 percent"></a><br>App focus growth</td>
    <td><a href="../art/screenshots/app-shadow-ui118-code80-api34.png"><img src="../art/screenshots/app-shadow-ui118-code80-api34.png" alt="App focus shadow choices including Off and Extra large"></a><br>App focus shadow</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/home-sample-cards-ui118-code80-api34.png"><img src="../art/screenshots/home-sample-cards-ui118-code80-api34.png" alt="Fire TV UI 1.18.0 Home with a safe local sample card feed"></a><br>Home with sample cards</td>
    <td><a href="../art/screenshots/card-menu-ui118-code80-api34.png"><img src="../art/screenshots/card-menu-ui118-code80-api34.png" alt="Selecting a sample card offers Open, Hide this title and publisher-wide hiding"></a><br>Card controls</td>
    <td><a href="../art/screenshots/hidden-cards-ui118-code80-api34.png"><img src="../art/screenshots/hidden-cards-ui118-code80-api34.png" alt="Fire TV UI 1.18.0 hidden card management with safe sample content"></a><br>Hidden cards</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui118-code80-provenance.json) records the exact signed APK and raw image hashes. Earlier captures remain labeled by version below.

## Fire TV UI 1.17.1, code 79

Unmodified captures from the final production-signed Fire TV UI 1.17.1/code 79 APK at 1920x1080 on Android TV API 34. Home and Settings use stock apps with no personal accounts. The card examples use a local sample feed to demonstrate hiding one item without hiding another item that shares its playback link. Your apps, inputs, widgets and saved appearance determine your Home layout.

<table>
  <tr>
    <td><a href="../art/screenshots/home-ui1171-code79-api34.png"><img src="../art/screenshots/home-ui1171-code79-api34.png" alt="Fire TV UI 1.17.1 Home with the existing purple gradient, status bar and stock app tiles"></a><br>Home</td>
    <td><a href="../art/screenshots/settings-ui1171-code79-api34.png"><img src="../art/screenshots/settings-ui1171-code79-api34.png" alt="Fire TV UI 1.17.1 Settings panel over Home"></a><br>Settings</td>
    <td><a href="../art/screenshots/cards-off-ui1171-code79-api34.png"><img src="../art/screenshots/cards-off-ui1171-code79-api34.png" alt="Home immediately after returning from Featured cards Off, with the card region hidden"></a><br>Cards switched off</td>
  </tr>
  <tr>
    <td><a href="../art/screenshots/card-menu-ui1171-code79-api34.png"><img src="../art/screenshots/card-menu-ui1171-code79-api34.png" alt="Menu for the focused sample item Shared route Beta, offering Hide this card"></a><br>Selected item menu</td>
    <td><a href="../art/screenshots/card-dismissed-ui1171-code79-api34.png"><img src="../art/screenshots/card-dismissed-ui1171-code79-api34.png" alt="Shared route Alpha and Watch next Control remain after Shared route Beta is dismissed"></a><br>Other items retained</td>
  </tr>
</table>

[Capture provenance](../art/screenshots/ui1171-code79-provenance.json) records the exact signed APK and raw image hashes. Earlier captures remain labeled by version below.

## Fire TV UI 1.17.0, code 78

Native Android TV API 34 and Fire TV captures from version code 78. The picker fits the complete wide logo, and each tile offers an individual factory reset. Input menus scroll so Rename input and Use factory name remain reachable with the remote.

<table>
  <tr>
    <td><img src="../art/screenshots/audio-brand-picker-ui117-code78-api34.png" alt="Native image picker displaying complete audio brand logos"><br>Audio brand icons</td>
    <td><img src="../art/screenshots/tile-icon-reset-ui117-code78-api34.png" alt="Native tile menu with Use factory icon and Use theme icon"><br>Individual icon reset</td>
    <td><img src="../art/screenshots/input-name-reset-ui117-code78-firetv.png" alt="Fire TV input menu with Rename input and Use factory name visible"><br>Input name and factory reset</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/network-ip-ui117-code78-api34.png" alt="Network and IP page showing actual emulator connection details and native configuration action"><br>Network and IP</td>
  </tr>
</table>


## Fire TV UI 1.16.0, code 77

Native Android TV API 34 captures at 1920x1080 from the final signed release candidate `1df13d6b`. Saved setups restore appearance, layout and card presentation. Cards contains Channel Cards and global/per-channel timers. Backgrounds and overlays can be configured separately, with 41 holiday and seasonal palettes. Existing settings remain the defaults.

<table>
<tr>
<td><img src="../art/screenshots/saved-setups-ui116-code77-api34.png" alt="Fire TV UI 1.16 native saved setups"><br>Saved setups</td>
<td><img src="../art/screenshots/cards-menu-ui116-code77-api34.png" alt="Fire TV UI 1.16 native cards menu"><br>Cards menu</td>
<td><img src="../art/screenshots/card-timers-ui116-code77-api34.png" alt="Fire TV UI 1.16 native card timers"><br>Card timers</td>
</tr>
<tr>
<td><img src="../art/screenshots/card-timer-options-ui116-code77-api34.png" alt="Fire TV UI 1.16 native global timer options"><br>Global timer options</td>
<td><img src="../art/screenshots/backgrounds-overlays-ui116-code77-api34.png" alt="Fire TV UI 1.16 native backgrounds and overlays"><br>Backgrounds and overlays</td>
<td><img src="../art/screenshots/overlay-controls-ui116-code77-api34.png" alt="Fire TV UI 1.16 native overlay controls"><br>Overlay controls</td>
</tr>
<tr>
<td><img src="../art/screenshots/holiday-themes-ui116-code77-api34.png" alt="Fire TV UI 1.16 native holiday themes"><br>Holiday themes</td>
<td><img src="../art/screenshots/holiday-options-ui116-code77-api34.png" alt="Fire TV UI 1.16 native holiday appearance options"><br>Holiday appearance options</td>
<td><img src="../art/screenshots/about-ui116-code77-api34.png" alt="Fire TV UI 1.16 native release version"><br>Release version</td>
</tr>
</table>

[Capture provenance](../art/screenshots/ui116-code77-provenance.json) records the exact APK and unchanged image hashes. These captures contain no personal accounts or library history. Native physical tests separately covered independent card timing, transparent overlays and saved setup restore. Video setups were checked on the TV emulator, including safe failure when a source is missing. See [verification](verification.md#fire-tv-ui-1160-version-code-77) for performance measurements and remaining limits. Earlier captures retain their original version labels below.

## Fire TV UI 1.15.0, code 76

Native Android TV API 34 captures at 1920x1080 from the final signed APK `f8a7ac4d`. Horizontal scrolling, built-in icon styles and settings transitions are optional. Vertical layout and existing saved choices remain the defaults.

<table><tr>
<td><img src="../art/screenshots/layout-ui115-code76-api34.png" alt="Fire TV UI 1.15 native layout and focus"><br>Layout and focus</td>
<td><img src="../art/screenshots/horizontal-first-ui115-code76-api34.png" alt="Fire TV UI 1.15 native first horizontal tile"><br>First horizontal tile</td>
<td><img src="../art/screenshots/horizontal-last-ui115-code76-api34.png" alt="Fire TV UI 1.15 native last horizontal tile"><br>Last horizontal tile</td>
</tr><tr>
<td><img src="../art/screenshots/horizontal-two-rows-ui115-code76-api34.png" alt="Fire TV UI 1.15 native two horizontal rows"><br>Two horizontal rows</td>
<td><img src="../art/screenshots/transitions-ui115-code76-api34.png" alt="Fire TV UI 1.15 native settings transitions"><br>Settings transitions</td>
<td><img src="../art/screenshots/icon-packs-ui115-code76-api34.png" alt="Fire TV UI 1.15 native built-in icon choices"><br>Built-in icon choices</td>
</tr><tr>
<td><img src="../art/screenshots/clean-line-ui115-code76-api34.png" alt="Fire TV UI 1.15 native clean line artwork"><br>Clean line artwork</td>
</tr></table>

[Capture provenance](../art/screenshots/ui115-code76-provenance.json) records the exact APK and unchanged PNG hashes. Native row/focus navigation, saved transition choices and icon selection were checked. These captures do not establish physical remote Home, universal animation performance or owner acceptance of other screensaver visuals. Earlier captures remain labeled below.

## Fire TV UI 1.14.0, code 75

Native Android TV API 34 settings at 1920x1080 from the final signed APK `08ca77dd`. The four still palettes use the same Home and menu background layer as the existing animations. Speed is hidden for still styles; Intensity and Brightness remain available. All captures use 50% controls.

<table><tr>
<td><img src="../art/screenshots/background-midnight-ui114-code75-api34.png" alt="Fire TV UI 1.14 Midnight blue still background"><br>Midnight blue</td>
<td><img src="../art/screenshots/background-graphite-ui114-code75-api34.png" alt="Fire TV UI 1.14 Warm graphite still background"><br>Warm graphite</td>
<td><img src="../art/screenshots/background-forest-ui114-code75-api34.png" alt="Fire TV UI 1.14 Forest dusk still background"><br>Forest dusk</td>
</tr><tr>
<td><img src="../art/screenshots/background-plum-ui114-code75-api34.png" alt="Fire TV UI 1.14 Plum velvet still background"><br>Plum velvet</td>
</tr></table>

[Capture provenance](../art/screenshots/ui114-code75-provenance.json) records the exact APK and unmodified PNG hashes. Native controls, still-frame stability and backup round trips were checked. Physical TV appearance remains device dependent. Earlier release screens remain below under their original versions.

## Fire TV UI 1.13.0, code 74

Native Android TV API 34 captures at 1920x1080 from the exact signed APK `0592d60d`. The dedicated Screensavers area keeps Configure, Preview and Set active beside each saver. UI settings groups layout and card controls, and Updates keeps version details and recovery actions visible. Installed saver names and thumbnails depend on the device; their presence does not establish visual acceptance of those savers.

<table><tr>
<td><img src="../art/screenshots/settings-ui113-code74-api34.png" alt="Fire TV UI 1.13 native UI settings panel"><br>UI settings</td>
<td><img src="../art/screenshots/screensavers-ui113-code74-api34.png" alt="Fire TV UI 1.13 separate Configure Preview and Set active actions beside each installed saver"><br>Screensaver management</td>
<td><img src="../art/screenshots/cards-ui113-code74-api34.png" alt="Fire TV UI 1.13 featured card controls with saved default eight-second interval"><br>Featured cards</td>
</tr><tr>
<td><img src="../art/screenshots/updates-ui113-code74-api34.png" alt="Fire TV UI 1.13 update screen with installed and available versions and missing icon access action"><br>Updates</td>
<td><img src="../art/screenshots/layout-focus-ui113-code74-api34.png" alt="Fire TV UI 1.13 native custom layout and icon focus settings restored to defaults"><br>Layout and focus</td>
</tr></table>

[Capture provenance](../art/screenshots/ui113-code74-provenance.json) records the unchanged PNG hashes. Native tests verified inactive-saver configuration and preview fallback with selection/timer preservation and exact focus/scroll return. Custom seven-second timing was saved and restored through a native backup round trip; no published feeds were available to verify live title cadence. These captures do not establish physical remote Home routing, Alexa, receiver behavior or screenshots of newer screensaver visuals. Earlier release evidence remains labeled below.

## Fire TV UI 1.12.0, code 72

Actual API 34 TV emulator settings from the exact final signed APK `930660de` at 1920x1080. Flowing silk, Soft bokeh and Light rays are three of twelve animated styles, plus Off. Each capture shows native 50% controls; Brightness is below the current scroll fold. The unchanged raw settings images contain no personal cards or library history.

<table><tr>
<td><img src="../art/screenshots/silk-settings-ui112-code72-api34.png" alt="Final signed code 72 API 34 Flowing silk background settings"><br>Flowing silk</td>
<td><img src="../art/screenshots/bokeh-settings-ui112-code72-api34.png" alt="Final signed code 72 API 34 Soft bokeh background settings"><br>Soft bokeh</td>
<td><img src="../art/screenshots/rays-settings-ui112-code72-api34.png" alt="Final signed code 72 API 34 Light rays background settings"><br>Light rays</td>
</tr></table>

[Capture provenance](../art/screenshots/ui112-code72-provenance.json) records full APK, source and raw PNG hashes. The six background sources and 14 compiled background class payloads match the initial physical code 71 background candidate; this is not full DEX equality. That separate physical gate selected all 12 styles, checked saved values and maximum controls, reached ordinary Aerial at 301.296 seconds and recorded zero UI presents during a stable 3-second Dream window. [Verification](verification.md#fire-tv-ui-1120-version-code-72) distinguishes those observations from the final native same-process restore-cache check. Neither these stills nor the cache check proves physical hardware Home delivery or universal performance. Earlier feature evidence remains below under its own version.

## Fire TV UI 1.11.1, code 70

Signed `14676d28` output on the API 34 TV emulator at native 1920x1080. Entry 36 is the verified public Lumen Breaker 1.0.0 release. Its thumbnail comes from an actual native code 3 capture. The host's Preview it action opened its real PreviewActivity for 40 seconds, and Back returned with Slot Vision still selected. Both launcher DEX files and all 35 previous catalog entries match public code 69.

<table><tr>
<td><img src="../art/screenshots/lumen-picker-ui1111-code70-api34.png" alt="Code 70 installed picker showing the full native Lumen thumbnail while Slot Vision stays selected"><br>Native picker image</td>
<td><img src="../art/screenshots/lumen-catalog-ui1111-code70-api34.png" alt="Code 70 installation catalog showing Nibbles and the new Lumen Breaker entry with its description"><br>Catalog entry 36</td>
<td><img src="../art/screenshots/lumen-preview-ui1111-code70-api34.png" alt="Lumen gameplay after the code 70 host opened its real native PreviewActivity"><br>Actual app Preview</td>
</tr><tr>
<td><img src="../art/screenshots/lumen-options-ui1111-code70-api34.png" alt="Lumen's declared native settings activity with ball speed, palette, formations, density and balls controls"><br>App-owned settings</td>
<td><img src="../art/screenshots/lumen-notice-ui1111-code70-api34.png" alt="Code 70 offline reader shows the complete Lumen original-work notice"><br>Offline Lumen notice</td>
</tr></table>

Lumen's declared SettingsActivity was opened directly and returned with Back. The selected-saver Settings button continued to address Slot because Dream selection was preserved. The actual Advanced > Preview media credits route displayed the complete Lumen notice and scrolled through its Apache text. The native TextView exactly matched the bundled 11,358-character license body; this is content proof, not a claim that every license page was visually read. A poorly framed Apache-header image and an immediate Back capture holding a stale game surface are excluded. Back is established by the returned Activity and the separately settled picker image. All 14 UI preferences, 19 protected OS values, 34 APK identities, provider settings, grants, UID/appops modes, external files and stopped states were restored apart from the intended stopped UI 70 upgrade. [Capture provenance](../art/screenshots/ui1111-code70-provenance.json) records the unchanged raw bytes. These are native emulator packaging and routing captures; they add no physical Home, system Dream binding or performance claim. Earlier feature evidence remains below with its release identified.


## Fire TV UI 1.11.0, code 69

Signed `d5abce3b` output on the API 34 TV emulator at native 1920x1080. The catalog now has 35 entries and pins the verified public Nibbles HD 1.0.0 APK. Its thumbnail comes from actual physical gameplay, and Preview it opens the app's real PreviewActivity without changing the selected Slot Vision Dream.

<table><tr>
<td><img src="../art/screenshots/nibbles-catalog-ui111-code69-api34.png" alt="Code69 catalog showing the 35th entry, installed Nibbles HD"><br>New catalog entry</td>
<td><img src="../art/screenshots/nibbles-preview-ui111-code69-api34.png" alt="Actual Nibbles HD native game opened by the code 69 Preview action"><br>Native Preview</td>
<td><img src="../art/screenshots/nibbles-options-ui111-code69-api34.png" alt="Nibbles HD's declared settings activity with its own game and appearance controls"><br>App-owned settings</td>
</tr><tr>
<td><img src="../art/screenshots/nibbles-credits-ui111-code69-api34.png" alt="Code69 offline reader showing the Nibbles original-work notice"><br>Nibbles notice</td>
<td><img src="../art/screenshots/nibbles-license-ui111-code69-api34.png" alt="Code69 offline reader showing the full bundled Nibbles Apache license"><br>Full license</td>
</tr></table>

The declared Nibbles settings activity was opened directly, navigated with the D-pad and closed with Back. The selected-saver Settings button remained associated with Slot because the gate did not change Dream selection. Both new offline texts opened through Advanced and scrolled with D-pad/Page Down. The actual 68-to-69 update preserved mixed Home values and a missing override key before Main initialization. Permission-denied Home on/off restored all four prior values and key presence. All 14 UI preferences, 19 OS values, 34 APK identities, readable providers, grants, appops, cached images, external files and stopped states were restored apart from the intended stopped UI 69 upgrade. [Capture provenance](../art/screenshots/ui111-code69-provenance.json) records unchanged raw images. These emulator checks do not establish physical Fire OS Home behavior, a new Dream binding result or performance. The sections below preserve historical feature evidence for their named releases.

## Fire TV UI 1.10.1, code 68

Current signed `ab7b5019` output on the API 34 TV emulator. The catalog still has 34 entries, with the verified public Hearth Presence and Prism Clock 1.1.0 APKs. Both launcher DEX files match public code 67. The picker uses current physical thumbnails. Screensaver settings opened each app's real native controls: Hearth retains eleven provider rows and Prism has twelve, including independent, nonrandom Show clock. These images are emulator output; they do not establish physical performance or system Dream binding.

<table><tr>
<td><img src="../art/screenshots/hearth-prism-picker-ui1101-code68-api34.png" alt="Code 68 picker with the new real Prism thumbnail and its temporary selected state"><br>Current native picker</td>
<td><img src="../art/screenshots/hearth-options-ui1101-code68-api34.png" alt="Hearth native wood settings with the existing Flame height control"><br>App-owned Hearth options</td>
<td><img src="../art/screenshots/prism-options-ui1101-code68-api34.png" alt="Prism native settings with the new Show clock switch"><br>App-owned Prism options</td>
</tr><tr>
<td><img src="../art/screenshots/hearth-preview-ui1101-code68-api34.png" alt="Actual Hearth wood fireplace preview opened from its native controls"><br>Hearth Preview</td>
<td><img src="../art/screenshots/prism-clock-off-ui1101-code68-api34.png" alt="Actual Prism surface with clock, date and seconds absent"><br>Show clock Off</td>
<td><img src="../art/screenshots/prism-clock-on-ui1101-code68-api34.png" alt="Actual Prism surface with the clock and date visible again"><br>Show clock On</td>
</tr></table>

The remote toggled Show clock Off and On, opened both previews and returned with Back. The previous On value was retained. Settings > Advanced > Preview media credits opened the bundled reader, which scrolled with the D-pad and closed with Back. Full Hearth and Prism notices and applicable licenses are byte-verified in the signed APK. The original Slot Vision selection, all fourteen UI preferences, nineteen OS values, readable providers, external files, appops and accessibility/guard state were restored. [Capture provenance](../art/screenshots/ui1101-code68-provenance.json) records the exact images.

## Fire TV UI 1.10.0, code 67

Current native output from signed `1a64f59c` on API 34. The catalog contains 34 screensavers. Its new Skycast Weather entry uses the verified public 1.0.0/code 4 APK and a real word-free physical thumbnail. The host Preview it action opened its exported PreviewActivity and visibly rendered the clouds-only film; Back returned without changing the selected screensaver. The public app's native Show weather control and the host's offline attribution reader are shown below. Weather settings retained the original no-city/display choices and the new default Show weather On after cleanup. No personal Plex data was used.

<table><tr>
<td><img src="../art/screenshots/weather-picker-ui110-code67-api34.png" alt="Final code 67 picker showing the real text-free Weather thumbnail without changing Slot Vision selection"><br>Word-free preview</td>
<td><img src="../art/screenshots/weather-catalog-ui110-code67-api34.png" alt="Final code 67 catalog entry describes optional weather and its real ambient cloud flight"><br>34th catalog entry</td>
<td><img src="../art/screenshots/weather-options-ui110-code67-api34.png" alt="Published Weather native settings with Show weather information turned Off and no city configured"><br>Native Weather options</td>
</tr><tr>
<td><img src="../art/screenshots/weather-preview-ui110-code67-api34.png" alt="Actual clouds-only film reached through the final host's direct Weather preview action"><br>Direct native preview</td>
<td><img src="../art/screenshots/credits-start-ui110-code67-api34.png" alt="Final code 67 offline media credits reader"><br>Offline credits</td>
<td><img src="../art/screenshots/credits-weather-ui110-code67-api34.png" alt="Weather film creator, source, license and resize attribution visible at the end of offline credits"><br>Weather attribution</td>
</tr></table>

## Fixed feeds and backgrounds, code 66 runtime

Both DEX files are byte-identical between code 66 and final code 67. These unretouched API 34 emulator captures show signed `3fe275c0` with two owned sample feeds, not a personal Plex library. The same two card positions retain coherent child titles and artwork while rotating. The native Menu holds the current child. Animated backgrounds are optional and stop away from Main. These images establish emulator behavior, not physical TV performance or Plex playback.

<table><tr>
<td><img src="../art/screenshots/fixed-feeds-first-ui110-api34.png" alt="Two fixed sample feeds with first child titles and cyan artwork"><br>Fixed feed positions</td>
<td><img src="../art/screenshots/fixed-feeds-next-ui110-api34.png" alt="The same positions show next titles with matching red and yellow artwork"><br>Independent child rotation</td>
<td><img src="../art/screenshots/card-menu-ui110-api34.png" alt="Current sample card menu holds its title and offers item and feed actions"><br>Current item actions</td>
</tr><tr>
<td><img src="../art/screenshots/background-particles-ui110-api34.png" alt="Quiet particles behind the native launcher"><br>Quiet particles</td>
<td><img src="../art/screenshots/background-aurora-ui110-api34.png" alt="Aurora ribbons behind the native launcher"><br>Aurora ribbons</td>
<td><img src="../art/screenshots/background-prism-ui110-api34.png" alt="Prism light behind the native launcher"><br>Prism light</td>
</tr></table>

## Fire TV UI 1.9.2, code 63

The current picker and Blue Meridian action were captured from signed `f6e859da` on a physical API 28 Fire TV. The full button labels fit on one line. Black Screen remained selected and enabled after returning from the previews. The Split-Flap image is its own unchanged released launcher, reached through final code 62's preview-controls route before the host-only label adjustment.

<table><tr>
<td><img src="../art/screenshots/screensavers-ui-1.9.2-api28.png" alt="Final code 63 Screensavers picker with fully readable Preview controls labels"><br>Readable preview actions</td>
<td><img src="../art/screenshots/split-flap-preview-controls-ui-1.9.2-api28.png" alt="Split-Flap Drift launcher exposes Open full-screen preview separately from Settings"><br>App-owned preview controls</td>
<td><img src="../art/screenshots/blue-preview-ui-1.9.2-api28.png" alt="Blue Meridian visibly rendering detailed Earth after the final host preview action"><br>Direct app preview</td>
</tr></table>

The unchanged direct route also showed the [Cloud Drift Clock scene](../art/screenshots/cloud-preview-ui-1.9.2-api28.png) for 40 seconds on code 61. Preview controls requires choosing the app's own Preview or Show aquarium control. All 25 reviewed direct routes and eight controls routes returned with state restored on code 62. The layout-only code 63 then passed the current-label check, direct Blue route and Contour controls/full-screen Preview/Back route. These are activity-preview checks, not system DreamService binding claims. Aerial's video area remained absent from its capture; AndroSaver's selected slideshow had no images. App content and video visibility are separate from opening its preview.

[Preview behavior and available controls](screensaver-previews.md) documents the extra step. The existing offline [media attribution](screensaver-previews.md#image-sources) applies to these screensaver captures.

## Fire TV UI 1.9.1, code 59

Actual signed `2ac87445` output on the API 34 emulator. The catalog pins the public Cloud Drift Clock 2.0.0 and Blue Meridian 1.0.1 APKs. The installed picker loads their real native captures while Slot Vision stays selected. Cloud was initially absent, temporarily installed from its verified public release for this check, then removed to restore that absence. No account or existing screensaver settings were changed.

<table><tr>
<td><img src="../art/screenshots/screensavers-ui-1.9.1-api34.png" alt="Current installed picker showing the new real Cloud and Blue previews with Slot Vision still selected"><br>Real picker previews</td>
<td><img src="../art/screenshots/cloud-catalog-ui-1.9.1-api34.png" alt="Cloud Drift Clock 2.0.0 catalog entry with accurate real-flight description"><br>Cloud public catalog</td>
<td><img src="../art/screenshots/blue-catalog-ui-1.9.1-api34.png" alt="Blue Meridian installed entry with archival Earth imagery and gentle screen-drift description"><br>Blue public catalog</td>
</tr><tr>
<td><img src="../art/screenshots/cloud-2-settings-api34.png" alt="Cloud Drift Clock 2.0 native playback and clock settings without inactive palette or density widgets"><br>Cloud native controls</td>
<td><img src="../art/screenshots/preview-credits-ui-1.9.1-api34.png" alt="Current offline preview attribution and full license reader"><br>Offline media credits</td>
<td><img src="../art/screenshots/preview-credits-scroll-ui-1.9.1-api34.png" alt="Full bundled license text scrolling with the TV remote"><br>Remote scrolling</td>
</tr></table>

The Cloud settings image is that screensaver's own native activity. Fire TV UI's Screensaver settings action resolves the app-provided activity rather than inventing a generic scene editor. The credits reader opened, scrolled with the D-pad and closed with Back. All 14 portable preferences, 11 OS values, external backup bytes, storage appop and actual accessibility state were restored, with the guard stopped and the emulator alive at its prior Home. Hearth and preexisting fixtures were left untouched.

## Fire TV UI 1.9.0, code 57

Actual signed `be47742d` API 34 public self-update check before publication. The previous stable 1.8.0 APK was downloaded and verified, its compiled code 53 appeared, and the newer installed 1.9.0 build was preserved. No installation was requested.

<table><tr><td><img src="../art/screenshots/public-ui-update-ui-1.9.0-api34.png" alt="Fire TV UI 1.9.0 public self-check verifies previous stable app 1.8.0 code 53 and disables downgrade"><br>Verified public self-check</td></tr></table>

### Unchanged profile and credit controls, code 56

Actual signed `f32cbc7a` API 34 output. The profile controls use an isolated sample connection with fictional names; no account authorization, personal server details or library content are shown. The bundled media credits opened offline, scrolled with the D-pad and closed with Back. The fixture was removed after capture.

<table><tr>
<td><img src="../art/screenshots/plex-home-ui-1.9.0-api34.png" alt="Separate authorized Plex Home Continue Watching profiles using safe sample names"><br>Plex Home profiles</td>
<td><img src="../art/screenshots/preview-media-credits-ui-1.9.0-api34.png" alt="Offline preview media attribution and complete license text"><br>Preview media credits</td>
<td><img src="../art/screenshots/preview-media-credits-scroll-ui-1.9.0-api34.png" alt="Full bundled preview license scrolled with the TV remote"><br>Remote scrolling</td>
</tr></table>

## Fire TV UI 1.8.0, code 53

Actual signed `e7bcb815` API 34 output with safe sample cards. Remote Menu opened Arrange top-level cards. Moving Recently Added left changed Home feed order while preserving the items inside each feed.

<table><tr>
<td><img src="../art/screenshots/top-feed-options-ui-1.8.0-api34.png" alt="Focused card Menu includes Arrange top-level cards"><br>Card options</td>
<td><img src="../art/screenshots/top-feed-order-ui-1.8.0-api34.png" alt="Top-level feed ordering with Move left and Move right"><br>Feed order</td>
<td><img src="../art/screenshots/top-feed-home-ui-1.8.0-api34.png" alt="Recently Added moved before Continue Watching on Home"><br>Saved Home order</td>
</tr></table>

## Fire TV UI 1.7.0, code 52

Actual signed `a3c6c343` API 34 output with public sample cards. Remote Menu opened the focused card's options. Move down reordered its feed, and returning to Home showed the next item first while the other feed stayed unchanged.

<table><tr>
<td><img src="../art/screenshots/card-options-ui-1.7.0-api34.png" alt="Current item Menu offers Hide, feed ordering and source settings"><br>Inside the card</td>
<td><img src="../art/screenshots/card-order-ui-1.7.0-api34.png" alt="Individual feed cards each have Hide, Move up and Move down controls"><br>Individual card order</td>
<td><img src="../art/screenshots/card-order-home-ui-1.7.0-api34.png" alt="Home honors the changed first card while preserving the other feed"><br>Saved order on Home</td>
</tr></table>

## Fire TV UI 1.6.0 interface, code 50

Signed `45345c43` output on the API 34 TV emulator uses public sample recommendations, not personal library metadata. The actual original producer action opened item B after remote Up and Center. The recommendation setup capture precedes access approval; the later Home frame shows the published cards. Listener revoke, reconnect and disable were checked separately with exact state restoration. Final code 51 changes only package update startup dispatch; its card interface and artwork are unchanged.

<table><tr>
<td><img src="../art/screenshots/cards-home-ui-1.6.0-api34.png" alt="Fire TV UI 1.6.0 with a real sample Netflix recommendation and producer source label"><br>Recommendation on Home</td>
<td><img src="../art/screenshots/recommendation-setup-ui-1.6.0-api34.png" alt="Fire TV UI 1.6.0 optional app recommendation setup before notification access approval"><br>Explicit source access</td>
<td><img src="../art/screenshots/recommendation-action-ui-1.6.0-api34.png" alt="Original sample producer activity confirms item B opened from the featured card using the remote"><br>Exact original action</td>
</tr></table>

## Fire TV UI 1.4.1, code 40

Current physical Fire OS output from the exact signed `ca1b8b5a` release candidate. Live TV is visible beside OwnTV on the first page. Opening it reached the native GuideActivity; the guide frame shows schedules loading and does not establish channel playback. Back and injected Home returned to Main. A hardware remote Home check remains separate.

<table>
<tr>
<td><img src="../art/screenshots/home-ui-1.4.1-code40-fire-tv-1920.png" alt="Current Fire TV UI 1.4.1 code 40 first page with original Live TV artwork beside OwnTV"><br>First-page Live TV</td>
<td><img src="../art/screenshots/native-guide-ui-1.4.1-code40-fire-tv-1920.png" alt="Native Amazon channel guide opened by the code 40 Live TV tile, with schedules loading"><br>Native guide</td>
<td><img src="../art/screenshots/home-after-guide-ui-1.4.1-code40-fire-tv-1920.png" alt="Fire TV UI Main first page restored after leaving the native guide and pressing injected Home"><br>Back and Home</td>
</tr>
</table>

All 46 current portable UI preferences, nine OS values and both external backup/import files were preserved. The live settings guard and VPN remained active. The comparison used the fresh current layout after the deliberate Live TV placement change, rather than restoring its old position.

## Preliminary 1.4.1 code 39 helper verification

Earlier physical Fire OS output from preliminary code 39, exact signed `153da5a2`. The final release is code 40; these captures establish the unchanged helper-check interface and are not final-build screenshots. The helper row verifies the Android app version separately from its repository tag and disables replacement for the already installed version. The launcher capture is scrolled to its native TV tile row. The OwnTV capture was taken before Check for updates and correctly says not checked; it is not a current-version claim. A separate completed native check verified OwnTV 5.2.1 against its published TV APK.

<table>
<tr>
<td><img src="../art/screenshots/updates-helper-ui-1.4.1-fire-tv-1920.png" alt="Fire TV UI 1.4.1 verified Home Redirect app 1.2.6 code 10 separately from Toolkit tag v3.9.1"><br>Verified helper version</td>
<td><img src="../art/screenshots/home-ui-1.4.1-fire-tv-1920.png" alt="Fire TV UI 1.4.1 preserved five-column native Factory UI and Live TV tile row"><br>Native TV tiles</td>
<td><img src="../art/screenshots/updates-owntv-ui-1.4.1-fire-tv-1920.png" alt="Fire TV UI 1.4.1 installed OwnTV 5.2.1 and Fire IPTV 1.1.1 before an explicit update check"><br>Before checking updates</td>
</tr>
</table>


## Previous Fire TV UI 1.4.0

These unretouched 1920x1080 captures show signed candidate `44057a7d` on physical Fire TV AFTDEC012E, Android 11/API 30. The repeated source build has all 631 app payload entries identical. The update check found the exact published OwnTV 5.2.1 TV APK and checksum. The native catalog installed accepted Prism Clock 1.0.0 through Android confirmation; installed APK bytes and signer were independently verified. Its picker row shows the bundled physical screenshot. The row capture shows the UI, while the separate settled Dream capture and binder record establish actual Prism rendering.

<table>
<tr>
<td><img src="../art/screenshots/home-ui-1.4.0-fire-tv-1920.png" alt="Physical Fire TV UI 1.4.0 five-column launcher with preserved original app order"><br>Home</td>
<td><img src="../art/screenshots/updates-ui-1.4.0-fire-tv-1920.png" alt="OwnTV 5.2.1 checked exact TV APK and matching published checksum"><br>Updates</td>
<td><img src="../art/screenshots/prism-picker-ui-1.4.0-fire-tv-1920.png" alt="Installed Prism Clock row and bundled native screenshot in UI 1.4.0"><br>Prism picker</td>
</tr>
<tr>
<td><img src="../art/screenshots/native-tiles-ui-1.4.0-fire-tv-1920.png" alt="Current UI 1.4.0 native Factory UI and Live TV tiles on physical Fire TV"><br>TV tiles</td>
<td><img src="../art/screenshots/prism-dream-ui-1.4.0-fire-tv-1920.png" alt="Actual Prism Clock Dream launched through the UI Preview it action"><br>Prism Dream</td>
<td><img src="../art/screenshots/updates-ui-1.4.0-api34-1920.png" alt="UI 1.4.0 emulator update check distinguishes private sign-in and newer unpublished test builds"><br>API 34 check</td>
</tr>
</table>

Back restored the selected Aquarium Dream. All 46 UI preferences and eight recorded OS settings read back unchanged; the external backup, live guard and VPN were preserved. Home from the settings route returned to the UI. A single Factory tile tap then opened actual Amazon Home for the physical-remote follow-up. That hardware Home check remains unverified; no shell-injected key is treated as equivalent proof. Unpublished emulator builds remain separate from downloadable stable catalog releases.

## Historical selected-idle candidate checks

These unretouched captures show the recovered Fire TV UI 1.3.3 candidate on Google TV API 34 at 1920x1080. Slot Vision is its separately released 1.0.0 APK. An activity preview does not establish a system DreamService binding.

<table>
<tr>
<td><img src="../art/screenshots/appearance-selected-idle-api34-1920.png" alt="Fire TV UI 1.3.3 Appearance with the launcher idle option"><br>Idle</td>
<td><img src="../art/screenshots/launcher-unsupported-idle-api34-1920.png" alt="Fire TV UI 1.3.3 remaining in the launcher after 95 seconds for an unsupported Aquarium preview"><br>No app preview</td>
<td><img src="../art/screenshots/slot-selected-idle-api34-1920.png" alt="Selected Slot Vision preview opened by Fire TV UI 1.3.3 after 95 seconds"><br>Slot preview</td>
</tr>
</table>

## Earlier launcher, catalog and preview captures

Captured on Fire TV hardware and documented TV emulators. Existing launcher and icon captures retain their documented versions. The corrected storage catalog shows 1.3.2 on physical Fire TV; the Rainforest catalog shows 1.3.1 and Advanced and Diagnostics show the 1.3.0 build on Google TV API 34 at 1920x1080.

<table>
  <tr>
    <td><img src="../art/screenshots/icon-picker-tv-1920.png" alt="HD console and media logos in the Fire TV UI image picker"><br>Icons</td>
    <td><img src="../art/screenshots/input-icon-tv-1920.png" alt="Centered Xbox One logo assigned to HDMI 1"><br>Input icon</td>
    <td><img src="../art/screenshots/app-menu-tv-1920.png" alt="Long-press app menu with Change Icon"><br>App menu</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/home-tv-1920.png" alt="Fire TV UI home screen on Fire TV with Settings dismissed"><br>Home</td>
    <td><img src="../art/screenshots/settings-tv-1920.png" alt="Dismissible Settings menu with the TV screensaver entry"><br>Settings</td>
    <td><img src="../art/screenshots/tv-screensaver-first-tv-1920.png" alt="Installed screensavers with screenshot previews"><br>Savers</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/theme-tv-1920.png" alt="Wallpaper and theme choices"><br>Theme</td>
    <td><img src="../art/screenshots/appearance-tv-1920.png" alt="Earlier Appearance menu before the launcher idle label correction"><br>Old layout</td>
    <td><img src="../art/screenshots/controls-tv-1920.png" alt="Remote controls and app rows"><br>Controls</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/backup-tv-1920.png" alt="Launcher backup and restore actions"><br>Backups</td>
    <td><img src="../art/screenshots/about-tv-1920.png" alt="Fire TV UI app name, version, and privacy information"><br>About</td>
    <td><img src="../art/screenshots/help-tv-1920.png" alt="Feature guide without purchase or upgrade messaging"><br>Help</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/timers-tv-1920.png" alt="TV Sleep Timer duration controls, screensaver delay, Deep Sleep timer and Deep Sleep toggle"><br>Timers</td>
    <td><img src="../art/screenshots/memory-tv-1920.png" alt="Used and free RAM and TV storage with percentage bars"><br>Memory</td>
    <td><img src="../art/screenshots/protection-tv-1920.png" alt="Startup, Home routing, and Amazon update protection controls"><br>Guard</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/catalog-storage-fire-tv-1.3.2-1920.png" alt="Fire TV UI 1.3.2 physical catalog rejecting impossible Hearth storage figures and showing measured app files"><br>Storage</td>
    <td><img src="../art/screenshots/install-rainforest-catalog-api34-1920.png" alt="Fire TV UI 1.3.1 native catalog showing Rainforest Cascade installed on Google TV API 34"><br>Catalog</td>
    <td><img src="../art/screenshots/persistent-backups-tv-1920.png" alt="Persistent TV backup and CLI import restoration"><br>Backup</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/aquarium-idle-fire-tv-1920.png" alt="Aquarium 4K running automatically after inactivity on Fire TV"><br>Aqua</td>
    <td><img src="../art/screenshots/aquarium-motion-fire-tv-1920.png" alt="A later Aquarium 4K frame showing swimming fish"><br>Motion</td>
    <td><img src="../art/screenshots/tv-screensaver-lower-tv-1920.png" alt="More installed screensavers on Fire TV"><br>More savers</td>
  </tr>
  <tr>
    <td><img src="../art/screenshots/advanced-tv-1920.png" alt="Advanced page with a focused read-only Diagnostics action"><br>Tools</td>
    <td><img src="../art/screenshots/diagnostics-tv-1920.png" alt="Diagnostics showing selected screensaver and unavailable privileged DreamService inspection"><br>Report</td>
    <td><img src="../art/screenshots/diagnostics-report-tv-1920.png" alt="Diagnostic report distinguishing display mode, UI content size, memory and local app exits"><br>Details</td>
  </tr>
</table>

## Existing catalog previews

Earlier catalog images and their release provenance remain recorded in [screensaver previews](screensaver-previews.md). Listing an existing stable release is not a claim that its visual design has received new acceptance.

</details>
