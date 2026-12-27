# Device controls and backups

## Remote navigation

Press **Back** in a submenu to return to the row you opened. From App Manager, press **Back** to return to UI settings, again to return to Settings and once more to go Home. **Menu** closes the entire Settings panel. Home routing returns to Fire TV UI with its menus closed. Amazon Settings remains reachable from the gear icon, and Back returns from that screen to Fire TV UI.

<table>
  <tr>
    <td><img src="../art/screenshots/settings-back-submenu-code278-api34.png" alt="Remote controls submenu"><br>Remote controls submenu</td>
    <td><img src="../art/screenshots/settings-back-return-code278-api34.png" alt="Back returns to Remote controls"><br>Back returns to Remote controls</td>
    <td><img src="../art/screenshots/settings-back-themeback-code278-api34.png" alt="Back returns to Theme and wallpaper"><br>Back returns to Theme and wallpaper</td>
  </tr>
</table>

From **Layout and focus**, press **Back** to highlight the same row in UI settings. Press it again to return to Settings with **UI settings** highlighted. One more press closes the panel.

<table>
  <tr>
    <td><img src="../art/screenshots/layout-back-layoutopen-code284-api34.png" alt="Layout and focus"><br>Layout and focus</td>
    <td><img src="../art/screenshots/layout-back-layoutui-code284-api34.png" alt="Back highlights Layout and focus"><br>Back highlights Layout and focus</td>
    <td><img src="../art/screenshots/layout-back-layoutback-code284-api34.png" alt="Back again highlights UI settings"><br>Back again highlights UI settings</td>
  </tr>
</table>

## Remote buttons

Open **Settings > Remote controls > Remote buttons**. On a supported Amazon remote, [choose an app for each numbered button](screenshots.md#remote-app-choices) even if setup is pending. The menu refreshes when the remote reconnects. If **Set up app buttons** appears, [check the layout](screenshots.md#remote-setup-check) before using Learn or Test. Wait until the setup warning clears before pressing a printed key. The QR code opens this guide. It contains no device details and changes no settings.

Highlight a numbered row and press **Select**, or tap the row once with a pointer. For a button that already has an assignment, choose **Choose another app**. Pick the app to save it. **Back** closes the picker without changing the assignment.

Use **Learn a button** when you know the printed name, or choose **App button 1** through **App button 4** if you know the slot. The numbers refer to the remote's app keys. Printed names and positions can vary.

<table>
  <tr>
    <td><img src="../art/screenshots/remote-buttons-code285-fire-tv-1920.png" alt="Four app buttons with Disney+ assigned to Plex"><br>Choose a button</td>
    <td><img src="../art/screenshots/remote-picker-code285-fire-tv-1920.png" alt="Installed apps for the Disney+ button with Plex selected"><br>Choose an app</td>
    <td><img src="../art/screenshots/remote-assignment-code285-fire-tv-1920.png" alt="Test shows Disney+ opens Plex with options to change or restore it"><br>Test or change the assignment</td>
  </tr>
</table>

### One-time setup for Amazon remotes

Fire OS normally opens the factory app before Learn or Test can see the press. The optional layout supports the four APP keys on Amazon remotes with vendor ID `0171` and product ID `0424`. It leaves Home, voice, power, volume, navigation and media controls alone. It requires a paired, awake remote, Fire TV UI 1.146.0 or later and an authorized ADB connection. Run this on a computer with the TV connected. Replace `YOUR_TV_IP` with its address.

```sh
adb -s YOUR_TV_IP:5555 shell 'CLASSPATH=$(pm path com.jeremykenedy.firetv.ui | head -1 | cut -d: -f2) app_process /system/bin com.jeremykenedy.firetv.ui.FireRemoteLayout enable'
```

Wait for `Fire TV app shortcuts enabled`, then choose **Check again** in Remote buttons. When a supported Amazon remote needs setup, Learn and Test pause for all connected remotes. If the warning remains, use the status command before trying again. No computer connection is needed during use. Replace `enable` with `status` to check the layout or `disable` to remove it without deleting your saved assignments. The setup leaves another selected layout in place. If the TV cannot apply the layout or you only see a setup message, do not press a branded key to learn it. The TV can still open its original app.

### Choose and check an app

1. Choose **Learn a button**. Press and release the shortcut within 15 seconds. Choose the printed name, such as **Disney+**, or type a name. Choose an installed app, such as **Plex**. The name labels the button you pressed.
2. Choose **Test a button** and press the same shortcut. The current assignment appears without launching either app. **Back** cancels. To change a saved shortcut, choose **Choose another app**, **Change button name** or **Restore factory**.
3. Return to Home and press the shortcut. With the launcher's accessibility key service active, mapped Fire TV buttons can also open apps outside Home. When the service is off, use Fire TV UI Home with menus closed. An unassigned key falls back to its original action if the foreground app does not handle it.

**Restore all** clears the launcher's button assignments. It keeps the optional layout available for Learn and Test. Mappings are local to each remote on each TV and are excluded from portable backups and named setups.

Other Android TV remotes can still use app keys delivered to Fire TV UI Home. The Google Reference RCU (0957:0031) also supports YouTube and Netflix when delivered as BUTTON_3 and BUTTON_4. These controls do not reassign gamepad buttons.

## Screensavers

Open **Install screensavers > Install all** to check the missing count and download size. The TV asks you to confirm each installation. Cancel to stop. Run **Install all** again to finish only the missing apps. Your active screensaver stays selected. Use **Updates** for installed versions.

Use **Left** and **Right** to move across a single screensaver's actions. Pressing toward the outside edge keeps focus on the end button. Use **Up** and **Down** for other rows or the toolbar. **Back** from a saver's settings returns to its Configure button.

Settings > Screensavers opens the picker directly. The current name appears at the top and its row is labeled Active. Each installed saver offers **Configure**, **Preview** and **Set active**. Configure opens that saver's options without changing the active saver. Preview opens a reviewed, accessible full-screen preview provided by the app. **Preview controls** opens the app's own settings or launcher instead; choose its Preview or Show aquarium control there. Back returns to the picker. These app routes leave the system selection, enabled state and timers unchanged. A callable system preview starter is used only when an app preview is unavailable; that temporary system selection is restored after the preview or a failed launch.

Choose **Aquarium Live > Preview** with [Aquarium Live 1.1.0](https://github.com/jeremykenedy/aquarium-live/releases/tag/v1.1.0) installed. Back returns to Preview. Choose **Configure > Start with** to select the opening shot. **Set active** is a separate action.

<table>
  <tr>
    <td><img src="../art/screenshots/reef-picker-code286-api34.png" alt="Aquarium Live Preview with Colors active"><br>Aquarium Live Preview with Colors active</td>
    <td><img src="../art/screenshots/reef-film-code286-api34.png" alt="Filmed reef in full screen"><br>Filmed reef in full screen</td>
    <td><img src="../art/screenshots/reef-settings-code286-api34.png" alt="Opening shot choices"><br>Opening shot choices</td>
  </tr>
</table>

Google TV 14 emulator at 1920 by 1080. [Filmed reef sources and license](https://github.com/jeremykenedy/aquarium-live/blob/v1.1.0/docs/FOOTAGE.md).

For [Aquarium 4K 1.4.0](https://github.com/jeremykenedy/fire-tv-aquarium/releases/tag/v1.4.0), select **Preview controls > Show aquarium**. Back returns to the controls. Press Back again to return to the picker. To see recorded fish instead of the simulation, change **Mode** to **Original 4K footage**. On TVs with a 1080p app window the video uses the HD copy.

<table>
  <tr>
    <td><img src="../art/screenshots/aquarium-both-code287-api34.png" alt="Aquarium 4K Preview controls"><br>Aquarium 4K Preview controls</td>
    <td><img src="../art/screenshots/aquarium-controls-code287-api34.png" alt="Show aquarium selected"><br>Show aquarium selected</td>
    <td><img src="../art/screenshots/aquarium-show-code287-api34.png" alt="Realistic aquarium with textured 3D fish"><br>Realistic aquarium with textured 3D fish</td>
  </tr>
</table>

Select **Contour Flow > Preview** to open the moving terrain. Press Back to return to the same button. The active saver stays in place until you choose **Set active**. These captures show Fire TV UI 1.146.3 and Contour Flow 1.2.0 on Google TV API 34.

<table>
  <tr>
    <td><img src="../art/screenshots/contour-picker-code288-api34.png" alt="Preview selected with Colors active"><br>Preview selected with Colors active</td>
    <td><img src="../art/screenshots/contour-scene-code288-api34.png" alt="Contour Flow running in full screen"><br>Contour Flow running in full screen</td>
    <td><img src="../art/screenshots/contour-back-code288-api34.png" alt="Back returns to Preview with Colors still active"><br>Back returns to Preview with Colors still active</td>
  </tr>
</table>

Open **Install screensavers** to add [Orbital Console or Night Gallery](screensaver-previews.md#orbital-console-and-night-gallery). In **Configure**, adjust cockpit lighting or pick an individual night scene and an optional clock.

<table>
  <tr><td><img src="../art/screenshots/orbital-console-firetv-code1-api30.png" alt="Orbital Console on Fire TV"><br>Orbital Console</td><td><img src="../art/screenshots/night-gallery-firetv-code1-api28.png" alt="Night Gallery on Fire TV"><br>Night Gallery</td></tr>
</table>

Open **Install screensavers** to add [Solar Atlas or Cloud Passage](screensaver-previews.md#solar-atlas-and-cloud-passage). In **Configure**, change the day length in Solar Atlas or choose the cloud cover in Cloud Passage.

<table>
  <tr><td><img src="../art/screenshots/solar-atlas-firetv-code1-api30.png" alt="Solar Atlas on Fire TV"><br>Solar Atlas</td><td><img src="../art/screenshots/cloud-passage-firetv-code1-api28.png" alt="Cloud Passage on Fire TV"><br>Cloud Passage</td></tr>
</table>

Open **Install screensavers** to add [Crown Orbit or Prism Dial](screensaver-previews.md#crown-orbit-and-prism-dial). In **Configure**, choose a model, adjust lighting or toggle diamonds.

<table>
  <tr><td><img src="../art/screenshots/crown-orbit-firetv-code1-api30.png" alt="Crown Orbit on Fire TV"><br>Crown Orbit</td><td><img src="../art/screenshots/prism-dial-firetv-code1-api28.png" alt="Prism Dial on Fire TV"><br>Prism Dial</td></tr>
</table>

Open **Install screensavers** to add [Heart Voyage](screensaver-previews.md#heart-voyage). In **Configure**, adjust spacing, change the palette or switch off particles.

<table>
  <tr><td><img src="../art/screenshots/heart-voyage-firetv-code1-api30.png" alt="Heart Voyage on Fire TV"><br>Heart Voyage</td></tr>
</table>

Open **Install screensavers** to add [Pipe Foundry](screensaver-previews.md#pipe-foundry). In **Configure**, choose one to twelve pipes, adjust thickness and switch between metallic and enamel finishes.

<table>
  <tr><td><img src="../art/screenshots/pipe-foundry-firetv-code1-api30.png" alt="Pipe Foundry on Fire TV"><br>Pipe Foundry</td></tr>
</table>

Open **Install screensavers** to add [Grand Hearth](screensaver-previews.md#grand-hearth). In **Configure**, choose the scene, mantel thickness, flame size and optional crackle.

<table>
  <tr><td><img src="../art/screenshots/grand-hearth-firetv-code1-api30.png" alt="Grand Hearth on Fire TV"><br>Grand Hearth</td></tr>
</table>

Open **Install screensavers** to add [Shark Passage](screensaver-previews.md#shark-passage). In **Configure**, select a scene, framing, speed and water color.

<table>
  <tr><td><img src="../art/screenshots/shark-passage-firetv-code1-api30.png" alt="Shark Passage on Fire TV"><br>Shark Passage</td></tr>
</table>

Open **Install screensavers** to add [Jellyfish Tides](screensaver-previews.md#jellyfish-tides). In **Configure**, select a scene, framing, speed and water background.

<table>
  <tr><td><img src="../art/screenshots/jellyfish-tides-firetv-code1-api30.png" alt="Jellyfish Tides on Fire TV"><br>Jellyfish Tides</td></tr>
</table>

Open **Install screensavers** to add [Fireworks Bay](screensaver-previews.md#fireworks-bay). In **Configure**, select a scene, framing, speed, colors and reflections.

<table>
  <tr><td><img src="../art/screenshots/fireworks-bay-firetv-code1-api30.png" alt="Fireworks Bay on Fire TV"><br>Fireworks Bay</td></tr>
</table>

Open **Install screensavers** to add [Enamel Bloom](screensaver-previews.md#enamel-bloom). In **Configure**, adjust veins, palette, motion, lighting, gold seams and flow.

<table>
  <tr><td><img src="../art/screenshots/enamel-bloom-firetv-code1-api30.png" alt="Enamel Bloom on Fire TV"><br>Enamel Bloom</td></tr>
</table>

Open **Install screensavers** to add [Cobalt Dust](screensaver-previews.md#cobalt-dust). In **Configure**, adjust particles, palette, motion, lighting, lens flares and focus.

<table>
  <tr><td><img src="../art/screenshots/cobalt-dust-firetv-code1-api30.png" alt="Cobalt Dust on Fire TV"><br>Cobalt Dust</td></tr>
</table>

Open **Install screensavers** to add [Glass Cadence](screensaver-previews.md#glass-cadence). In **Configure**, adjust columns, palette, motion, lighting, reflections and rhythm.

<table>
  <tr><td><img src="../art/screenshots/glass-cadence-firetv-code1-api30.png" alt="Glass Cadence on Fire TV"><br>Glass Cadence</td></tr>
</table>

Open **Install screensavers** to add [Koi Pond](screensaver-previews.md#koi-pond). For an existing copy, check [Updates](updates.md) for Koi Pond 1.3.0. In **Preview**, use the D-pad and Select to [feed the fish](screenshots.md#feeding-koi). You can also [link the pond to a forecast](configuration.md#koi-pond-weather).

Choose **Configure > Browse six live looks** and press Left or Right to [preview each pond](screenshots.md#koi-pond-live-looks). Back leaves the pond unchanged. If the controls disappear, press Select to show them. Press Select again and confirm **Use look** to replace the scene settings and turn off Randomize all.

Fine-tune fish size, colors, feeding, weather, ripples and lighting in **Configure**. **Undo last look > Restore** brings back your settings from before the last look, replacing later edits. Only one restore point is kept.

<table>
  <tr><td><img src="../art/screenshots/koi-pond-firetv-code1-api30.png" alt="Koi Pond on Fire TV"><br>Koi Pond</td></tr>
</table>

Choose [Lagoon Glass, Ion Vault, Harbor Lights or Ember Bed](screensaver-previews.md#water-metal-and-fire) from **Install screensavers**. Use **Preview** to try each scene.

<table>
  <tr><td><img src="../art/screenshots/lagoon-glass-firetv-code1-api30.png" alt="Lagoon Glass on Fire TV"><br>Lagoon Glass</td><td><img src="../art/screenshots/ion-vault-firetv-code1-api28.png" alt="Ion Vault on Fire TV"><br>Ion Vault</td></tr>
  <tr><td><img src="../art/screenshots/harbor-lights-firetv-code1-api30.png" alt="Harbor Lights on Fire TV"><br>Harbor Lights</td><td><img src="../art/screenshots/ember-bed-firetv-code1-api30.png" alt="Ember Bed on Fire TV"><br>Ember Bed</td></tr>
</table>

Open **Install screensavers** to add [Molten Marble, Thin Film, Spectral Silk or Chromatic Plumes](screensaver-previews.md#four-new-scenes). Choose **Configure** to adjust color, motion, lighting and scene detail. Preview leaves your existing selection in place. Use **Set active** to change what plays when the TV is idle.

<table>
  <tr><td><img src="../art/screenshots/molten-marble-firetv-code1-api30.png" alt="Molten Marble on Fire TV"><br>Molten Marble</td><td><img src="../art/screenshots/thin-film-drift-firetv-code1-api28.png" alt="Thin Film on Fire TV"><br>Thin Film</td></tr>
  <tr><td><img src="../art/screenshots/spectral-silk-firetv-code1-api30.png" alt="Spectral Silk on Fire TV"><br>Spectral Silk</td><td><img src="../art/screenshots/chromatic-plumes-firetv-code1-api30.png" alt="Chromatic Plumes on Fire TV"><br>Chromatic Plumes</td></tr>
</table>

Choose **Install screensavers > Alloy Tide** to add the moving tile wall. Open **Alloy Tide > Configure** and choose **Scene > Metal** for reflective tiles or **Scene > Neon** for illuminated edges. To try it without changing the active screensaver, choose **Preview** and press Back to return. Choose **Set active** to use it at idle.

<table>
  <tr>
    <td><img src="../art/screenshots/alloy-tide-picker-code290-api34.png" alt="Alloy Tide with Preview focused"><br>Preview Alloy Tide</td>
    <td><img src="../art/screenshots/alloy-tide-scene-code290-api34.png" alt="A wave crosses the reflective tiles"><br>Metal mode</td>
    <td><img src="../art/screenshots/alloy-tide-back-code290-api34.png" alt="Preview has focus and Colors remains active"><br>Back keeps Colors active</td>
  </tr>
</table>

In **Slot Vision > Configure**, choose **View mode > Slot machine** to see the lever pull before each spin. **Fullscreen reels** hides the cabinet and starts the reels directly. These Google TV captures show the picker and Classic preview with Slot Vision 1.1.0.

<table>
  <tr>
    <td><img src="../art/screenshots/slot-vision-picker-code289-api34.png" alt="Slot Vision selected with Colors active"><br>Slot Vision selected with Colors active</td>
    <td><img src="../art/screenshots/slot-vision-scene-code289-api34.png" alt="Classic cabinet in the private lounge"><br>Classic cabinet in the private lounge</td>
    <td><img src="../art/screenshots/slot-vision-back-code289-api34.png" alt="Back restores focus to Preview"><br>Back restores focus to Preview</td>
  </tr>
</table>

Configure opens the installed dream's `settingsActivity` declared in its dream metadata, falling back to its launcher activity when no dedicated settings screen is declared. Twilight Hearth, Nebula Drift, Vortex Spiral, Signal Rain, Cloud Drift Clock, and Earthbound Orbit each open their own settings screen from this control. The app controls which options and permissions it offers. On Fire TV, System timers lets you set or cancel the TV's one-time Sleep Timer directly from the page, alongside the screensaver delay, Deep Sleep toggle, and Deep Sleep timer. The one-time timer uses Fire TV's own sleep timer service and supports its built-in durations from 5 minutes to 4 hours. The Deep Sleep toggle controls Fire TV's Alexa auto-wake behavior (`secure str.auto_wake_up_enabled`), which determines whether Alexa can wake the TV after it enters deep sleep. The Deep Sleep timer controls the idle countdown before Fire TV enters deep sleep (`secure sleep_timeout`); choose Never to disable that automatic timer. Screensaver delay uses `system screen_off_timeout`.

Deep sleep defaults to Off in the app code. This toggle allows Alexa auto-wake; it does not cancel the separately saved Deep Sleep timer. Set that timer to Never to disable automatic idle sleep. Fire TV UI stores the deep sleep toggle and idle timer separately in persistent preferences and includes both in the TV backup. It reapplies the toggle and timer independently at startup and when Fire OS changes them, even if general settings protection is Off. Enabling general protection on the TV first captures the current selected screensaver, enabled state and idle delay. Both CLI backup receiver operations `protection-on` and `protection-off` also capture these values. Saved sleep and deep-sleep choices remain separate. Updates and restored backups retain the saved app choice.

On Fire TV devices that expose network debugging, Startup and protection includes Keep ADB debugging enabled. It defaults to On in the app code and saves that choice in app preferences. The app checks the developer-options, ADB, and Wi-Fi ADB flags at startup and when they change, independently of general settings protection. Turning this control Off releases those flags without disconnecting the current debugging session. Turn it Off before disabling ADB in Amazon Settings. The choice is included in the TV backup; unsupported Android TV devices do not expose or enable this control.

On Fire TV devices that expose `str.auto_wake_up_enabled`, the Deep Sleep toggle controls Alexa availability while the TV is asleep. It appears only when the setting exists and is included in the local settings guard and backup.

Memory usage shows RAM and internal storage with used/free values and percentage bars. App rows use Android StorageStats for installed files plus app data. Cache is included in data. When usage access is unavailable, the row identifies installed APK size and says data/cache size is unavailable.

Install screensavers contains the reviewed catalog in `app/screensavers.json`. Each included release has a pinned package, version, byte count and SHA-256; new source repositories do not become downloadable entries until their final release artifacts are verified. HTTPS downloads verify the pinned SHA-256, byte count, and package identity. Android confirms installation or removal. Removing the current app requires choosing another screensaver; protection drops a removed selection and disables the dream while keeping timer protection active.

## Launcher idle activation

Settings > Screensavers is the dedicated area. UI settings > Layout and focus configures the Home layout rather than duplicating screensaver selection. The Screensavers enabled switch and configured delay govern launcher idle activation; an old private launcher switch no longer acts as a second control. Returning to Main starts a fresh launcher inactivity period. It does not change the selected screensaver or system timers. Where available, Android 8.1 through 13 attempts the system starter before a reviewed app preview; Android 14 and later uses a reviewed app preview only. Unsupported paths leave Android's own idle handling active. No other screensaver or launcher clock is substituted. An app preview is distinct from a bound system DreamService.

## Startup and protection

If you use Fire TV UI for Home, the Home service checks once when it reconnects after an update on Fire TV. If it recognizes the Amazon Home navigation bar and featured area, it returns to your grid. The check skips sleeping TVs and leaves other apps alone. You may briefly see Amazon Home.

<table>
  <tr>
    <td><img src="../art/screenshots/home-recovery-homeentry-code280-api34.png" alt="Startup and protection"><br>Startup and protection</td>
    <td><img src="../art/screenshots/home-recovery-homerouting-code280-api34.png" alt="Home controls on Google TV"><br>Home controls on Google TV</td>
    <td><img src="../art/screenshots/home-recovery-homestatus-code280-api34.png" alt="Select Check startup status"><br>Select Check startup status</td>
  </tr>
</table>

Select **Check startup status** to compare your saved choice with the Home redirect and remote control services enabled on the TV. The report also shows the Home key detection choice, settings protection and permission to write secure settings. Reading the report changes nothing. Choose **Open Accessibility** to review the system settings. Press Back to return.

If an older setup has no combined Home preference, an explicit Off for either startup or Home keeps the combined control off. The original individual settings stay saved. To change both together, use the startup and Home button on this page.

### Repair Home

If Home stops returning to the launcher, select **Check startup status**. When your Home choice is On and secure settings permission is granted, choose **Repair Home** and then **Reconnect**. Press Back or select **Cancel** to leave the services alone.

<table>
  <tr>
    <td><img src="../art/screenshots/home-repair-repair-code262-api34.png" alt="Repair Home in Startup status"><br>Repair Home in Startup status</td>
    <td><img src="../art/screenshots/home-repair-confirm-code262-api34.png" alt="Confirm the reconnection"><br>Confirm the reconnection</td>
    <td><img src="../art/screenshots/home-repair-result-code262-api34.png" alt="Check Home with your remote"><br>Check Home with your remote</td>
  </tr>
</table>

This reconnects the Home redirect and remote control services without changing your saved startup choices. After the TV reports both services enabled, press Home to check the result. If secure settings permission is missing, use **Open Accessibility** to review both services. If you turned Home off, the repair button stays hidden.

### Default Home app on Android TV

On supported Android TV and Google TV devices, select **Default Home app** in **Startup and protection**. If Android reports no current default, the button reads **Choose default Home app**. Android lists the available launchers. Choose one or press Back to cancel.

<table>
  <tr>
    <td><img src="../art/screenshots/android-home-default-code265-api34.png" alt="The current default Home app"><br>The current default Home app</td>
    <td><img src="../art/screenshots/android-home-picker-code265-api34.png" alt="Android’s default Home app chooser"><br>Android’s default Home app chooser</td>
    <td><img src="../art/screenshots/android-home-changed-code265-api34.png" alt="Fire TV UI selected as the default"><br>Fire TV UI selected as the default</td>
  </tr>
</table>

When you return, check the reported default. Choosing a system launcher leaves the separate Fire TV UI startup preference and accessibility services alone. If Android selects Fire TV UI but still sends Home to another launcher, a warning names that launcher. Select **Check startup status** to see your routing options. This shortcut is hidden on Fire TV and on devices without a system Home app chooser.

### Startup behavior

On Google TV and other Android TV devices, this page shows the shared Home and settings protection choices. Amazon update controls, their VPN status and the Fire OS debugging instructions appear only on devices that report Fire TV hardware. A saved Amazon update preference remains inactive on other devices. Fire TV UI updates are separate.

Startup and Home routing defaults to On in the app code. Its saved choice is authoritative, included in backups, and reapplied independently of general settings protection. Enabling adds two accessibility services while preserving unrelated services. Disable saves Off, removes them, and disables startup. Fire OS retains its protected Amazon launcher; Home routing opens Fire TV UI when Amazon Home appears and leaves Amazon Settings reachable. Android TV launcher activities are also supported.

With Home routing on, the key service checks again at the next Home press if Android could not find Fire TV UI when the service started. If the launcher is still unavailable, the system can handle the press. With no saved key detection choice, the service follows the default Home setting. An explicit opt-out stays off.

Some TVs report their launcher window more than once for a single Home press. After requesting Home, Fire TV UI ignores repeated events from that launcher for up to 250 milliseconds. A switch to another app clears the filter. The existing recovery check still runs if the system cancels the launch.

The local guard checks saved Home, deep sleep, and supported Fire TV debugging choices when settings change and every 30 seconds, even with general protection Off. General protection additionally checks screensaver selection, enabled state, and the other timers. Boot and APK-update receivers rebind enabled Home services. Only boot may open Main according to the saved Home choice; replacing the APK does not interrupt the foreground app. Fire TV UI's DUMP-protected backup receiver can change the saved timer or screensaver preference together with its system value. Raw settings writes can be reverted by the local guard.

Home Redirect's on-TV screensaver picker sends `com.jeremykenedy.firetv.ui.SELECT_SCREENSAVER` to the `ScreensaverSelectionReceiver`, which requires `WRITE_SECURE_SETTINGS` and updates the active dream and Fire TV UI's protected preference together. If Fire TV UI is not installed, the picker writes the system setting directly and checks the result. Fire TV UI's screensaver unlock option releases its saved selection while retaining the other protected settings; the picker labels that state. Toolkit updater package restrictions are separate from the GUI VPN and are undone with `guard --off`.

Amazon auto-update blocking needs the TV's VPN permission. The tunnel includes only installed known Amazon updater packages and discards their traffic without a server or packet recording. It is registered as always-on when the device allows that setting. An empty updater list is rejected so it cannot route all apps. Streaming, weather, CDNs, and Fire TV UI downloads use their ordinary connection.

The optional Amazon Appstore toggle also blocks manual Appstore downloads. Turn it off when you want Appstore access. Android allows one active VPN; change another always-on VPN before enabling this blocker. The page reports actual active state. Firmware can restrict these controls or add updater packages; future Amazon firmware may need additional support.

## Playback capabilities

Open **Settings > Advanced > Playback capabilities**. Press Left or Right to switch sections, Up or Down to scroll, Select to refresh and Back to return. [See the screens](screenshots.md#playback-capabilities).

- **Display** shows the current display mode, refresh rates at that resolution and the HDR types Android lists.
- **Audio** lists available outputs, advertised formats, sample rates and channel counts. Empty lists mean Android supplied no specific values. An available output can be idle.
- **Players** shows the device model and firmware build. It checks the standard Kodi and [Kodi FEL](https://github.com/signde/xbmc/blob/Piers/docs/README.FireTV-FEL.md) package names independently. An app hidden from the launcher may still be installed.
- **Decoders** lists [regular video decoders](https://developer.android.com/reference/android/media/MediaCodecList#REGULAR_CODECS) for Dolby Vision, HEVC, AV1, VP9 and AVC. On Android 10 or later, the [decoder type](https://developer.android.com/reference/android/media/MediaCodecInfo#isHardwareAccelerated()) comes from the device when available.

[Compare modes](screenshots.md#video-decoders) for each decoder. **1080p60** means 1920 by 1080 at 60 fps. **4K24** and **4K60** mean 3840 by 2160 at 24 and 60 fps. A yes applies only to the [size and frame rate](https://developer.android.com/reference/android/media/MediaCodecInfo.VideoCapabilities#areSizeAndRateSupported(int,%20int,%20double)) the decoder reports. It does not establish smooth playback, secure playback or support for a specific file. A missing entry means no regular decoder was listed.

To keep a copy, use **Advanced > Diagnostics > Save report on TV**. For a receiver check, start a known title and inspect the format on the receiver. The report cannot establish passthrough, an active Atmos or DTS:X stream, or Dolby Vision enhancement layer decoding. It leaves playback, firmware and system settings alone.

## Setup health

Open **Settings > Advanced > Setup health**. Use **Refresh setup checks** to read the current status. Opening the page leaves your settings alone. Choose a settings button to inspect that part of setup, then press Back to refresh the results. Some TVs hide system settings. In that case the launcher shows instructions.

| Section | What to check |
| --- | --- |
| Home routing | Compare the saved preference with the Android Home destination and Home redirect service. Fire TV can keep its factory destination while routing Home through accessibility. Test with the physical Home button. |
| Branded app buttons | Check saved mappings, remote accessibility and visible shortcut layouts. Wake the remote before refreshing. Use **Remote button settings** to learn or test a shortcut. Home stays separate. |
| Media session access | Compare notification access with listener and media session status. Notification access is optional and can expose notification contents. A player may have no active session. |
| Screensaver permissions | Check the secure settings grant, enabled state and selected service. Permission help shows whether Toolkit setup is needed. |

An enabled service may still be disconnected. A selected screensaver may be idle. The page marks runtime states it cannot verify as unknown. [See screenshots](screenshots.md#setup-health)

## Advanced diagnostics

### Kodi players

Go to **Settings > Advanced > Diagnostics > Kodi players**. The page checks Kodi and Kodi FEL separately. Compare their versions, build numbers and launch status. Choose **Open** for the player you want or **App info** to see its Android settings. Use Back to return and check the updated status. [See the controls](screenshots.md#kodi-players)

A missing or hidden package has no actions. Disabled apps can still have an App info button. Opening a player can interrupt playback. These checks leave player settings, libraries and firmware alone. They cannot verify Dolby Vision FEL playback.

### Device report

Open Settings > Advanced > Diagnostics. Refresh report reads the selected screensaver and enabled setting, visible installed DreamService package versions, Android-reported display modes, TV RAM and internal storage, and recent Fire TV UI process exits on Android API 30 or later. The report never repairs, resets or reapplies a setting. Missing values and permission/API restrictions appear as unavailable.

The selected component does not establish which DreamService is currently bound or drawing. Active Dream inspection is available only if Android already grants the app system inspection access; this feature does not request or grant that permission. A current system Dream record is identified separately and does not prove rendered frames. Use Fire TV Toolkit's ADB diagnostics for broader system inspection.

The UI content dimensions describe this app's laid-out card. They do not measure another screensaver's actual surface buffer. Display refresh rate is not rendering FPS, and Android UI frame statistics do not establish OpenGL, Filament or video playback FPS. Those screensaver measurements are explicitly unavailable in this report. Process-exit history is labeled Fire TV UI only and is not a screensaver crash check.

Save report on TV writes a new timestamped `fire-tv-ui-diagnostics-*.txt` file in TV Downloads. It uses the platform's local storage APIs and reports an unavailable destination without changing access permissions. Nothing is uploaded or sent to another app. Reports contain package/version and device-status details; review a saved report before choosing to share it yourself.

## Network and IP

Settings > Network and IP shows the connected Wi-Fi and Ethernet addresses with their prefix lengths, default gateways and DNS servers. Refresh reads the current values again. If a VPN is active, the page identifies it and lists the physical connections separately, so the VPN address is not mistaken for the TV's local address. Missing fields are labeled Not reported.

Configure IP in TV settings opens an available native network settings screen. Use its Static option when supported, or Automatic/DHCP to return to automatic assignment. Fire TV UI cannot change the assignment mode itself. A router DHCP reservation is another way to keep the TV at a fixed address; it is configured on the router. The page does not infer Static versus DHCP from an address, request additional permissions or save network credentials.

## Persistent TV backups

Each installation remembers whether it has shown the welcome notice. Starting with 1.25.5, TV backups omit this flag, and restoring an older file ignores its copy. Simple setup preserves the local value. Android accessibility permissions remain under system control.

Open Settings > Backup/Restore > Manage TV backups. Save writes `/sdcard/Download/fire-tv-ui-backup.txt` atomically. Restore validates every value before replacing preferences. This Downloads file survives uninstall/reinstall. This text file only stores references to external images and videos. To include pictures, use the ZIP option below.

Before restoring a text backup, select **Check apps in backup**. Choose **Saved TV backup** for the local copy or **Backup sent from computer** for a transferred file. The check reads the app order and folders, counts each package once and shows which apps are disabled or could not be found. It leaves both the file and your settings unchanged.

<table>
  <tr>
    <td><img src="../art/screenshots/backup-apps-menu-code250-api34.png" alt="Check apps in backup"><br>Check apps in backup</td>
    <td><img src="../art/screenshots/backup-apps-source-code250-api34.png" alt="Choose a saved or transferred backup"><br>Choose a saved or transferred backup</td>
    <td><img src="../art/screenshots/backup-apps-issues-code250-api34.png" alt="Missing and disabled packages on a sample TV"><br>Missing and disabled packages on a sample TV</td>
  </tr>
</table>

The report covers package names saved in that layout. It skips input tiles and does not check picture ZIPs, account access or playback. If an app is missing, install it separately and run the check again. Some TVs limit which packages the launcher can see.

Choose **Restore saved TV backup** for `fire-tv-ui-backup.txt` or **Restore backup sent from computer** for `fire-tv-ui-import.txt`. The confirmation shows the filename. If the file is missing, save a TV copy or send the original from your computer. If the app reports an access problem, choose **Allow TV backup access**. Empty files and files larger than 8 MB need a replacement before you can continue.

If saving the imported settings fails, Fire TV UI tries to put the previous values back. A warning tells you if the TV cannot confirm that recovery was saved. Keep your original backup file, check free space on the TV and retry. Avoid saving a new backup over your original until you have checked the layout.

Changing the text size keeps the selected action highlighted. Back cancels a restore prompt. Dismissing a result keeps you on the same action. A successful restore reopens Home with the saved layout.

ADB can export a fresh backup or transfer a reviewed Fire TV UI backup. These commands require the app's existing storage setup and Android's shell access; they do not grant new permissions. Every broadcast must finish with `result=0` and `data="ok"` before continuing.

Export from the source TV:

```bash
adb -s SOURCE_TV_IP:5555 shell am broadcast --include-stopped-packages -n com.jeremykenedy.firetv.ui/.BackupReceiver --es operation save
adb -s SOURCE_TV_IP:5555 pull /sdcard/Download/fire-tv-ui-backup.txt /private/path/fire-tv-ui-backup.txt
```

After reviewing the backup, import it on the destination TV:

```bash
adb -s DESTINATION_TV_IP:5555 push /private/path/fire-tv-ui-backup.txt /sdcard/Download/fire-tv-ui-import.txt
adb -s DESTINATION_TV_IP:5555 shell am broadcast --include-stopped-packages -n com.jeremykenedy.firetv.ui/.BackupReceiver --es operation restore --es source import
```

Restore replaces validated launcher preferences. The import file remains separate from the canonical backup. Backups can contain private widget, weather or other user-entered values; keep transferred files private. Android permissions, VPN consent, external media and other apps' settings are not included. Recheck the selected screensaver, timers and Home routing on the destination. Do not uninstall or overwrite a source backup until the destination is verified.

## Restore a layout from another room

Open **Settings > Backup/Restore > Manage TV backups**. Pick a saved TV backup, a text backup sent from a computer or **Restore settings with pictures**. Choose **Layout only** in the prompt to apply the Home presentation choices in the backup. Press Back to cancel.

- App order, grid size, folders, styles, card settings and widgets can change. A picture ZIP can also supply a still wallpaper and custom app icons. Text backups still need accessible media.
- This TV keeps its input names, input icons and input visibility. Startup, protection, text size and reduced motion stay local. The launcher makes no requests to change the TV’s network assignment, media volume or HDMI hardware settings during layout import.
- Use **Restore** to apply all portable settings, including the other TV’s input names. Use only trusted backups. CLI restore commands continue to use full restore.

## Backups with pictures

1. Open **Settings > Backup/Restore > Manage TV backups**. Choose **Allow TV backup access** if needed.
2. Choose **Save settings with pictures** and confirm. Check the picture count. The launcher replaces `/sdcard/Download/fire-tv-ui-images.zip` only after it finishes saving. Your text backup stays separate.
3. Keep the ZIP private. It contains personal settings and original picture files, including any embedded metadata. For another TV, copy the ZIP to that TV’s Downloads folder with the same filename.
4. Choose **Restore settings with pictures** and confirm to replace the active layout and settings. Back cancels the prompt. Home reopens with private copies of the pictures. Keep the ZIP until you have checked your layout.

The ZIP includes the still wallpaper file and custom icons for apps and inputs. It can hold up to 512 distinct images, 20 MB per file and 96 MB of pictures total. Each picture must be readable, up to 64 megapixels and 16,384 pixels per side. A shared file counts once. Choose missing pictures again before saving. If you have no custom pictures, use **Save backup on TV**.

Keep original videos, rotating collections and other external media separately. The ZIP carries the active settings. Named setups stay on their original TV. Restore only a trusted ZIP, and use a fresh copy if the app reports damage.

## Privacy

Selected online features and user-initiated downloads retain network access. The app has no analytics, tracking, rating, or project prompts. Home routing and protection operate locally. Backup transfer occurs only when requested.

## Settings guard inspection

With existing Android shell diagnostic access, inspect the running service using:

```bash
adb -s TV_IP:5555 shell dumpsys activity service com.jeremykenedy.firetv.ui/.ProtectionService
```

The service contributes only the protection flag, preview-pending flag, previous/desired/current Dream components and the last local settings-repair result. A successful repair clears a prior failure. Permission failures and other repair failures use fixed descriptions; exception messages and full preferences are never included. VPN update-blocker status is separate. This read-only framework dump does not start a stopped guard, repair settings or grant permissions. Android may add its own service/process metadata around the app's report.

Jellyfish Tides previews use [footage by FASTILY](https://github.com/jeremykenedy/jellyfish-tides/blob/v1.0.0/NOTICE), adapted under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).

Fireworks Bay previews adapt [film by yamayamaworld](https://github.com/jeremykenedy/fireworks-bay/blob/v1.0.0/NOTICE) under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).
