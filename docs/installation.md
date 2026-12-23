# Installation and updates

Download the signed APK and checksum from [Fire TV UI 1.90.0](https://github.com/jeremykenedy/fire-tv-ui/releases/tag/v1.90.0). For an existing installation, follow [Updating](#updating).

## First installation

If Android asks to read TV listings, you can decline and still use Home. To change access later, open the system settings for **Apps > Fire TV UI > Permissions** where available.

On first launch, read the accessibility notice. Use Left or Right to highlight **Yes** or **No** in blue and press Select. Both choices let you use the launcher. Enabling the accessibility service is a separate step.

With ADB connected to your TV, verify the checksum and install the APK. Replace `YOUR_TV_IP:5555` with the TV's ADB serial.

```sh
shasum -a 256 -c fire-tv-ui-1.90.0.apk.sha256
adb -s YOUR_TV_IP:5555 install fire-tv-ui-1.90.0.apk
```

## Screensaver setup

To let Fire TV UI change the active screensaver, grant the permission once.

```sh
adb -s YOUR_TV_IP:5555 shell pm grant com.jeremykenedy.firetv.ui android.permission.WRITE_SECURE_SETTINGS
```

Select **Settings > Screensavers**. Each row includes a sample image to help identify the screensaver. Selecting an app makes it the active TV screensaver and enables it. The On/Off control preserves the selected app while changing the enabled state.

The permission grant is needed once after a fresh installation. If it is missing, the picker shows setup instructions and keeps the previous TV settings. The TV's existing timers are preserved until changed explicitly.

New screensaver APKs can provide their own preview image through dream metadata. See [Screensaver previews](screensaver-previews.md) for bundled samples and device-specific captures.

## Home button on Fire TV

Fire OS can keep its protected Amazon launcher as the Home target. Fire TV UI includes a Home-button accessibility service that opens Fire TV UI when Amazon Home appears. It waits briefly during transitions to Amazon Settings so those settings remain reachable.

Use **Settings > Startup and protection** to enable or disable startup and Home routing after WRITE_SECURE_SETTINGS is granted. This preserves unrelated accessibility services and rebinds the launcher services after updates and boot. Check Home and Amazon Settings on the actual device. See [Device controls and backups](device-controls.md) for protection and update blocking.

## Transfer existing launcher settings

Export settings from the existing launcher before changing anything. Fire TV UI has a separate app-data directory. Share the exported text or JSON backup to Fire TV UI to import it, or transfer a reviewed Fire TV UI backup with the ADB steps in [Persistent TV backups](device-controls.md#persistent-tv-backups). These backups are separate from other launchers' export formats.

Manage TV backups saves `/sdcard/Download/fire-tv-ui-backup.txt`, which survives uninstall/reinstall. For a copy of the still wallpaper and custom icons, choose [Save settings with pictures](device-controls.md#backups-with-pictures). Text backups require the original media. Keep videos separately.

## Updating

For stable 1.89.0/code 221, install the signed [1.90.0 update](releases/v1.90.0.md) in place through **Settings > Updates > Check for updates**, or use its documented ADB replacement command. The package and production certificate are unchanged. Keep the existing installation and data. The upgrade requires no extra permissions or migration. Calendar Agenda asks for calendar read access only during optional setup. Android API 27 remains the runtime minimum. Existing layouts, icons and card choices remain. Notification access for Now Playing and app recommendations remains optional. Earlier paths remain in the [1.88.0 to 1.89.0 guide](releases/v1.89.0.md), [1.87.0 to 1.88.0 guide](releases/v1.88.0.md), [1.86.0 to 1.87.0 guide](releases/v1.87.0.md), [1.85.0 to 1.86.0 guide](releases/v1.86.0.md), [1.84.0 to 1.85.0 guide](releases/v1.85.0.md), [1.83.0 to 1.84.0 guide](releases/v1.84.0.md), [1.82.0 to 1.83.0 guide](releases/v1.83.0.md), [1.81.0 to 1.82.0 guide](releases/v1.82.0.md), [1.80.0 to 1.81.0 guide](releases/v1.81.0.md), [1.79.1 to 1.80.0 guide](releases/v1.80.0.md), [1.79.0 to 1.79.1 guide](releases/v1.79.1.md), [1.78.0 to 1.79.0 guide](releases/v1.79.0.md), [1.77.0 to 1.78.0 guide](releases/v1.78.0.md), [1.76.1 to 1.77.0 guide](releases/v1.77.0.md), [1.76.0 to 1.76.1 guide](releases/v1.76.1.md), [1.75.0 to 1.76.0 guide](releases/v1.76.0.md), [1.74.1 to 1.75.0 guide](releases/v1.75.0.md), [1.74.0 to 1.74.1 guide](releases/v1.74.1.md), [1.73.3 to 1.74.0 guide](releases/v1.74.0.md), [1.73.2 to 1.73.3 guide](releases/v1.73.3.md), [1.73.1 to 1.73.2 guide](releases/v1.73.2.md), [1.73.0 to 1.73.1 guide](releases/v1.73.1.md), [1.72.5 to 1.73.0 guide](releases/v1.73.0.md), [1.72.4 to 1.72.5 guide](releases/v1.72.5.md), [1.72.3 to 1.72.4 guide](releases/v1.72.4.md), [1.72.2 to 1.72.3 guide](releases/v1.72.3.md), [1.72.1 to 1.72.2 guide](releases/v1.72.2.md), [1.72.0 to 1.72.1 guide](releases/v1.72.1.md), [1.71.10 to 1.72.0 guide](releases/v1.72.0.md), [1.71.9 to 1.71.10 guide](releases/v1.71.10.md), [1.71.8 to 1.71.9 guide](releases/v1.71.9.md), [1.71.7 to 1.71.8 guide](releases/v1.71.8.md), [1.71.6 to 1.71.7 guide](releases/v1.71.7.md), [1.71.5 to 1.71.6 guide](releases/v1.71.6.md), [1.71.4 to 1.71.5 guide](releases/v1.71.5.md), [1.71.3 to 1.71.4 guide](releases/v1.71.4.md), [1.71.2 to 1.71.3 guide](releases/v1.71.3.md), [1.71.1 to 1.71.2 guide](releases/v1.71.2.md), [1.71.0 to 1.71.1 guide](releases/v1.71.1.md), [1.70.0 to 1.71.0 guide](releases/v1.71.0.md), [1.69.3 to 1.70.0 guide](releases/v1.70.0.md), [1.69.2 to 1.69.3 guide](releases/v1.69.3.md), [1.69.1 to 1.69.2 guide](releases/v1.69.2.md), [1.69.0 to 1.69.1 guide](releases/v1.69.1.md), [1.68.0 to 1.69.0 guide](releases/v1.69.0.md), [1.67.0 to 1.68.0 guide](releases/v1.68.0.md), [1.66.0 to 1.67.0 guide](releases/v1.67.0.md), [1.65.0 to 1.66.0 guide](releases/v1.66.0.md), [1.64.0 to 1.65.0 guide](releases/v1.65.0.md), [1.63.0 to 1.64.0 guide](releases/v1.64.0.md), [1.62.0 to 1.63.0 guide](releases/v1.63.0.md), [1.61.0 to 1.62.0 guide](releases/v1.62.0.md), [1.60.0 to 1.61.0 guide](releases/v1.61.0.md), [1.59.0 to 1.60.0 guide](releases/v1.60.0.md), [1.58.0 to 1.59.0 guide](releases/v1.59.0.md), [1.57.0 to 1.58.0 guide](releases/v1.58.0.md), [1.56.0 to 1.57.0 guide](releases/v1.57.0.md), [1.55.0 to 1.56.0 guide](releases/v1.56.0.md), [1.54.0 to 1.55.0 guide](releases/v1.55.0.md), [1.53.0 to 1.54.0 guide](releases/v1.54.0.md), [1.52.0 to 1.53.0 guide](releases/v1.53.0.md), [1.51.19 to 1.52.0 guide](releases/v1.52.0.md), [1.51.18 to 1.51.19 guide](releases/v1.51.19.md), [1.51.17 to 1.51.18 guide](releases/v1.51.18.md), [1.51.16 to 1.51.17 guide](releases/v1.51.17.md), [1.51.15 to 1.51.16 guide](releases/v1.51.16.md), [1.51.14 to 1.51.15 guide](releases/v1.51.15.md), [1.51.13 to 1.51.14 guide](releases/v1.51.14.md), [1.51.12 to 1.51.13 guide](releases/v1.51.13.md), [1.51.11 to 1.51.12 guide](releases/v1.51.12.md), [1.51.10 to 1.51.11 guide](releases/v1.51.11.md), [1.51.9 to 1.51.10 guide](releases/v1.51.10.md), [1.51.8 to 1.51.9 guide](releases/v1.51.9.md), [1.51.7 to 1.51.8 guide](releases/v1.51.8.md), [1.51.6 to 1.51.7 guide](releases/v1.51.7.md), [1.51.5 to 1.51.6 guide](releases/v1.51.6.md), [1.51.4 to 1.51.5 guide](releases/v1.51.5.md), [1.51.3 to 1.51.4 guide](releases/v1.51.4.md), [1.51.2 to 1.51.3 guide](releases/v1.51.3.md), [1.51.1 to 1.51.2 guide](releases/v1.51.2.md), [1.51.0 to 1.51.1 guide](releases/v1.51.1.md), [1.50.7 to 1.51.0 guide](releases/v1.51.0.md), [1.50.6 to 1.50.7 guide](releases/v1.50.7.md), [1.50.5 to 1.50.6 guide](releases/v1.50.6.md), [1.50.4 to 1.50.5 guide](releases/v1.50.5.md), [1.50.3 to 1.50.4 guide](releases/v1.50.4.md), [1.50.2 to 1.50.3 guide](releases/v1.50.3.md), [1.50.1 to 1.50.2 guide](releases/v1.50.2.md), [1.50.0 to 1.50.1 guide](releases/v1.50.1.md), [1.49.0 to 1.50.0 guide](releases/v1.50.0.md), [1.48.0 to 1.49.0 guide](releases/v1.49.0.md), [1.47.0 to 1.48.0 guide](releases/v1.48.0.md), [1.46.0 to 1.47.0 guide](releases/v1.47.0.md), [1.45.0 to 1.46.0 guide](releases/v1.46.0.md), [1.44.0 to 1.45.0 guide](releases/v1.45.0.md), [1.43.0 to 1.44.0 guide](releases/v1.44.0.md), [1.42.1 to 1.43.0 guide](releases/v1.43.0.md), [1.42.0 to 1.42.1 guide](releases/v1.42.1.md), [1.41.0 to 1.42.0 guide](releases/v1.42.0.md), [1.40.0 to 1.41.0 guide](releases/v1.41.0.md), [1.39.0 to 1.40.0 guide](releases/v1.40.0.md), [1.38.0 to 1.39.0 guide](releases/v1.39.0.md), [1.37.0 to 1.38.0 guide](releases/v1.38.0.md), [1.36.0 to 1.37.0 guide](releases/v1.37.0.md), [1.35.0 to 1.36.0 guide](releases/v1.36.0.md), [1.34.0 to 1.35.0 guide](releases/v1.35.0.md), [1.33.0 to 1.34.0 guide](releases/v1.34.0.md), [1.32.0 to 1.33.0 guide](releases/v1.33.0.md), [1.31.0 to 1.32.0 guide](releases/v1.32.0.md), [1.30.0 to 1.31.0 guide](releases/v1.31.0.md), [1.29.1 to 1.30.0 guide](releases/v1.30.0.md), [1.29.0 to 1.29.1 guide](releases/v1.29.1.md), [1.28.6 to 1.29.0 guide](releases/v1.29.0.md), [1.28.5 to 1.28.6 guide](releases/v1.28.6.md), [1.28.4 to 1.28.5 guide](releases/v1.28.5.md), [1.28.3 to 1.28.4 guide](releases/v1.28.4.md), [1.28.2 to 1.28.3 guide](releases/v1.28.3.md), [1.28.1 to 1.28.2 guide](releases/v1.28.2.md), [1.28.0 to 1.28.1 guide](releases/v1.28.1.md), [1.27.2 to 1.28.0 guide](releases/v1.28.0.md), [1.27.1 to 1.27.2 guide](releases/v1.27.2.md), [1.27.0 to 1.27.1 guide](releases/v1.27.1.md), [1.26.1 to 1.27.0 guide](releases/v1.27.0.md), [1.26.0 to 1.26.1 guide](releases/v1.26.1.md), [1.25.6 to 1.26.0 guide](releases/v1.26.0.md), [1.25.5 to 1.25.6 guide](releases/v1.25.6.md), [1.25.4 to 1.25.5 guide](releases/v1.25.5.md), [1.25.3 to 1.25.4 guide](releases/v1.25.4.md), [1.25.2 to 1.25.3 guide](releases/v1.25.3.md), [1.25.1 to 1.25.2 guide](releases/v1.25.2.md), [1.25.0 to 1.25.1 guide](releases/v1.25.1.md), [1.24.0 to 1.25.0 guide](releases/v1.25.0.md), [1.23.0 to 1.24.0 guide](releases/v1.24.0.md), [1.22.0 to 1.23.0 guide](releases/v1.23.0.md), [1.21.0 to 1.22.0 guide](releases/v1.22.0.md), [1.20.1 to 1.21.0 guide](releases/v1.21.0.md), [1.20.0 to 1.20.1 repair guide](releases/v1.20.1.md), [1.19.0 to 1.20.0 guide](releases/v1.20.0.md), [1.18.1 to 1.19.0 guide](releases/v1.19.0.md), [1.18.0 to 1.18.1 guide](releases/v1.18.1.md), [1.17.1 to 1.18.0 guide](releases/v1.18.0.md) and [1.17.0 to 1.17.1 guide](releases/v1.17.1.md).

Save a backup before upgrading. If Android reports a signing mismatch, keep the installed app and its data. Uninstalling deletes private settings.

## Removing Fire TV UI

Remove its accessibility services from the enabled list before uninstalling it. Uninstalling the launcher does not uninstall or delete any screensaver apps. The TV's selected screensaver and enabled state are system settings and remain in place.

After a successful preference restore, the existing Home controls are notified to reload their cached choices. No notification is sent for invalid data or a failed commit. This is separate from verifying the TV's hardware Home behavior.

## Shared icon pack

The standalone icon script can copy the [HD icon pack](icons.md) to shared `Pictures/Icons` storage and publish it to image pickers. APK-only installations can recover missing bundled icons through Settings > Updates after storage access is granted. The separate icon ZIP and `python3 scripts/install_icons.py --serial YOUR_TV_IP:5555` remain available. Long press an app or input tile and choose **Change Icon**.
