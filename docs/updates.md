# Published app updates

Open **Settings > Updates** (also available through Advanced), or **Screensavers > Install screensavers > Check for updates to installed apps**. Select **Check for updates** to request stable published releases. The screen includes Fire TV UI and installed catalog screensavers, launchers and IPTV apps. Other discovered DreamServices show an unavailable publisher source rather than an invented update status.

## Launcher history

Open **Settings > Updates > What's new in Fire TV UI**. This works offline, even before you check for updates. If the list only shows apps with updates, press Back to restore the full list.

1. Select **Since** and pick your previous launcher version. If you came from 1.168.0, for example, the list includes both 1.169.0 and the 1.169.1 startup fix.
2. Select any release to read its changes. Back returns to that release. Back again returns to Updates.

[See the TV screens](screenshots.md#launcher-history). Each visit starts with all bundled changes after 1.162.0, newest first. The history ends with your installed build. For other apps and newer downloads, use **Check for updates** and **Release details**.

## Checking one app

Select **Check this app** beside the app name. The result appears on the same row. Press **Right** for release details or move up to **Update All** to install the available updates. To install just one update, reopen Updates and check only that app.

<table>
  <tr>
    <td><img src="../art/screenshots/updates-item-code279-api34.png" alt="Check one app"><br>Check one app</td>
    <td><img src="../art/screenshots/updates-checked-code279-api34.png" alt="See the checked version"><br>See the checked version</td>
    <td><img src="../art/screenshots/updates-details-code279-api34.png" alt="Move right for release details"><br>Move right for release details</td>
  </tr>
</table>

If an older Fire OS 7 installation reports a different signing certificate during a check, follow the [upgrade instructions](installation.md#updating). Keep the installed app and its data if Android rejects the update.

## Update All

Choose **Check for updates**, wait for the check to finish, then press **Down** to reach **Update All**. The button stays above the list as you scroll. Its count includes every available update from completed checks. [Review the total download, free space and each app's size](screenshots.md#update-all-storage). Press Up from the buttons to scroll through a long list. Select **Update All** again to begin or **Cancel** to keep the results without installing anything.

The download total excludes files sent from a computer. Fire TV UI checks available space where it saves installers, including local copies of those files. The review warns when the largest package exceeds that space. Updates install one at a time and Android may need extra room. If the TV cannot report available space, the review shows **Free space unknown**.

To update only Aerial Views, open Updates and check just that app. Press Up to reach **Update All (1)**. Check the name in the review, confirm and choose **Update** in the Android installer. This example shows Fire TV UI 1.184.0 on Google TV API 34.

<table>
  <tr>
    <td><img src="../art/tour/aerial-available-code331-api34.png" alt="Aerial Views 1.8.5 with the 1.9.1 update available"><br>Check Aerial Views</td>
    <td><img src="../art/tour/aerial-review-code331-api34.png" alt="Update All lists only Aerial Views and a 9.6 MB download"><br>Review one update</td>
    <td><img src="../art/tour/aerial-complete-code331-api34.png" alt="Aerial Views 1.9.1 installed and verified"><br>Verify the new version</td>
  </tr>
</table>

<table>
  <tr>
    <td><img src="../art/screenshots/update-all-visible-available-code283-api34.png" alt="An update is ready"><br>An update is ready</td>
    <td><img src="../art/screenshots/update-all-visible-largedetails-code283-api34.png" alt="Release details at 200% text size"><br>Release details at 200% text size</td>
    <td><img src="../art/screenshots/update-all-visible-largeall-code283-api34.png" alt="Update All at 200% text size"><br>Update All at 200% text size</td>
  </tr>
</table>

Android asks for confirmation for each installation. Fire TV UI checks the installed version after each update and updates itself last. If you cancel or a check fails during installation, the remaining installs stop. Completed updates stay installed. Select **Update All** again to retry the remaining apps.

## Installer storage

After a successful launcher upgrade, Fire TV UI removes old temporary installers from its private cache. It keeps new downloads, icons, saved settings and files in the TV’s Downloads folder.

If Android reports insufficient space during installation, free space on the TV and select **Update All** again. The TV needs enough room to stage the update before cleanup can run. Keep your app data and backups. If needed, [install the signed APK from a computer](installation.md#updating).

<table>
  <tr>
    <td><img src="../art/screenshots/installer-space-installed-code282-api34.png" alt="Check the installed version"><br>Check the installed version</td>
    <td><img src="../art/screenshots/installer-space-ready-code282-api34.png" alt="Select Update All"><br>Select Update All</td>
    <td><img src="../art/screenshots/installer-space-review-code282-api34.png" alt="Review the app before confirming"><br>Review the app before confirming</td>
  </tr>
</table>

## Using the remote

| Button | Action |
| --- | --- |
| Up or Down | Move to the main action on the previous or next row. |
| Menu | Jump to the next app with an available update. From the last one, return to the first. |
| Right | From **Check for updates**, jump to the first available update. On an app, move to **Release details** when a checked release is available. |
| Left | On Check for updates, switch views when an update is available. On an app, return to its main action. |
| Back | Leave Updates only and keep the selected button. From the full list, return to Settings. |
| Play/Pause | Switch between available updates and the full list after checking. |
| Select | Run the focused action. Android asks for confirmation before installing. |

The shortcuts move focus only. Press Select to start the focused action. Menu skips blocked releases, pending checks and apps without an update. If no update is available, focus stays in place.

The list keeps the selected app, result and action in view when a check finishes. With very large text, a row may be taller than the list. The focused action then takes priority.

Changing the TV text size keeps completed results and the selected control on this screen. If the change interrupts a check, select **Check this app** again. Leaving Updates or restarting the app clears the on-screen results.

Choose **Check this app** to check one app without waiting for the rest of the list. Individual checks request current release information, even if you just reopened Updates. A full scan always refreshes Fire TV UI and can reuse a verified result for other apps for up to six hours. Cached rows show the original check time. **Check again** and **Retry check** request fresh results. Open **Release details** for the published tag, original check time, download size, source and SHA-256.

During a full check, the heading shows the current app and its position. **Stop checking** keeps completed results. Starting another check on a ready row stops the remaining checks. Update All appears when checking stops and at least one update is available.

## Updates only

After a check finds an update, focus **Check for updates** and press **Left**. The number tells you how many apps are ready. You can also press **Play/Pause** from any row while the list is idle.

The first update receives focus. Use **Right** for release details. Press **Back** to restore all apps and shared icons with the same button selected. Press **Back** again to return to Settings. You can still review earlier results and retry failures. Switching views does not contact a publisher or install anything.

<table>
  <tr>
    <td><img src="../art/screenshots/updates-back-filtered-code281-api34.png" alt="Updates only with Release details selected"><br>Updates only with Release details selected</td>
    <td><img src="../art/screenshots/updates-back-unfiltered-code281-api34.png" alt="Back restores all apps and keeps focus"><br>Back restores all apps and keeps focus</td>
    <td><img src="../art/screenshots/updates-back-leftscreen-code281-api34.png" alt="Back again returns to Settings"><br>Back again returns to Settings</td>
  </tr>
</table>

Starting a new check or leaving Updates restores the full list. The filter is unavailable while checking or installing and when there are no installable updates.

## Release notes

Press Right on a checked app, select **Release details**, then choose **Release notes**. The heading identifies the app and release tag. Scroll with Up and Down. Back returns to the app row without starting an installation.

<table>
  <tr>
    <td><img src="../art/screenshots/update-notes-details-code253-api34.png" alt="Release details for the checked version"><br>Release details for the checked version</td>
    <td><img src="../art/screenshots/update-notes-notes-code253-api34.png" alt="Read release notes on the TV"><br>Read release notes on the TV</td>
    <td><img src="../art/screenshots/update-notes-end-code253-api34.png" alt="Scroll to later sections"><br>Scroll to later sections</td>
  </tr>
</table>

The launcher shows plain text from the publisher. It keeps notes with the checked version and shortens entries longer than 16,384 characters. The reader is available when GitHub supplies notes with the release. Checks that return only download information, older cached entries and files sent by computer may have no notes button.

## Shared icon access

**Allow icon file access** opens Android settings. On TVs that show a list, select **Fire TV UI**. Android calls this permission **Allow access to manage all files**. It gives broad file access and is optional. You can skip it and use the [icon ZIP](icons.md) instead. This permission is separate from approval to install app updates.

Press Back to return to the same button. If you allowed access, the launcher adds missing icons automatically. If you declined, the button remains available. When neither Android settings screen is available, use the computer icon installer or the release ZIP.

**Add missing icon files** keeps focus while it runs. The counts beside **Shared icons** show how many files were added, kept and indexed. Icon work runs separately from the app checks.

## Reading the results

Fire TV UI compares the installed launcher file against the published size and SHA-256. If both match, it skips the APK download. Otherwise it downloads and checks the published file. **Release details** shows the published file size even when the check skipped the download.

The summary counts apps without a reviewed source separately. They stay visible while the launcher checks other apps. Use their publisher or TV system settings for updates.

After an individual check, the heading names the app you checked. If the check failed, read the reason on its row. Other results stay available. Changing the text size keeps the same heading.

After a full scan, the heading summarizes all apps. If no checks complete, the summary says so. After a timeout or connection failure, check the connection and choose either option.

- Move down to **Retry failed checks** and select it to check all affected apps together. The count excludes successful checks, blocked releases, paused requests, apps without a source and apps you have not checked.
- Select **Retry check** on one app to request a fresh result for that app alone.

Available updates stay in place. During a group retry, select **Stop checking** to keep completed results and retry unfinished checks later. Once all failures clear, the retry button disappears.

If GitHub pauses API requests, the launcher can use the latest public release page for apps that publish their APK there. It checks the asset name, size and published checksum before offering the update. An unavailable or conflicting checksum blocks the update.

Home Redirect needs a search through older Toolkit releases. During an API pause it can use a recent cached result. If none is available, try again after the pause. A Play Protect warning has a separate result.

## Blocked releases

Select **Why blocked?** for the affected release. The warning concerns a published file and does not assess your installed copy. **Check again** looks for a different release. If the publisher still offers the same blocked file, Fire TV UI keeps installation unavailable. **Close** returns to the same app without changing anything.

## Choosing a release

OwnTV releases use the exact TV artifact name `OwnTV-{tag}.apk`, with the checked numeric release tag substituted. Mobile APKs, a lone APK for an older tag and ambiguous alternatives are rejected. Cached metadata must match that exact filename too.

Choose **Update All** to download and verify each APK. Fire TV UI checks its byte count, SHA-256, expected package, installed signing certificate and higher Android version code before opening the normal Android installation confirmation. Replacement installs retain the existing app's data. A cancelled or rejected install does not remove the current app. The TV may require you to allow installation from Fire TV UI through its normal settings screen.

The APK bundles the 48 shared icon images. The Updates screen reports icon access and missing files, and offers Add missing icon files. After storage access is granted, installation and retry copy only missing files and index them for image pickers. Existing files, including custom replacements, are preserved. The release ZIP and repository installer remain available; see [icons](icons.md).

## Screensaver releases

Starting in 1.25.6, a catalog tag such as `mirror-v1.0` can trigger an APK download during the check. Fire TV UI verifies the file, package and signing certificate and reads the Android version code. If the codes match, the row says **Matches checked release** and offers no reinstall. Checking alone never installs the file.

Google Play Protect blocked the AndroSaver mirror and Aquarium Live 1.0.3 during Google TV testing. The catalog and updater withhold those two specific APKs by checksum. Installed copies stay in place. Different builds remain eligible for the usual checks.

## Home Redirect releases

Home Redirect shares the Toolkit repository, whose newest desktop release may not contain an Android helper. Its check searches up to 100 release-history entries for the exact `firetv-home-redirect.apk` in a published stable release, choosing the newest publication time. Other APKs are never substituted.

The small helper APK is downloaded and verified against its published size and SHA-256, expected package and currently installed signing certificate. Its compiled Android version name and code appear separately from the repository tag. For example, Toolkit tag `v3.9.1` contains Home Redirect app `1.2.6` (code 10). Installing that version already means it matches the checked release; the Toolkit tag is not a newer Home Redirect version. Read-only inspection removes its temporary APK and does not install anything.

## Fire TV UI releases

Stable 1.18.1/code 81 adds missing hide actions to personal Plex details and exposes growth and shadow controls inside App Icons. Its direct replacement source is 1.18.0/code 80. The versioned APK and checksum use this existing update flow with the same production package and signer. No new update settings, permissions or migration are required. See the [1.18.1 upgrade guide](releases/v1.18.1.md).

The TV checks the public UI release directly, selects its exact versioned APK and verifies the compiled Android version, package and current production signer. A desktop or other APK is never substituted for a missing UI asset. No GitHub token is stored on the TV.

If repository access is required or the published release is inaccessible, an authenticated computer handoff remains available. The row explains that the check is unavailable rather than claiming the installed version is current.

On a computer, sign in to GitHub with access to the repository and use Toolkit's **Check for updates** action or `firetv-updates --ip TV_IP --check`. Choose the checked `fire-tv-ui` update. Toolkit downloads and checksum-verifies the published APK, reads its compiled package/version metadata, and sends only the APK and reviewed release metadata to fixed files in TV Downloads. The protected receiver verifies the current signer and higher version code before acknowledging the handoff. Open the TV's Updates screen again and confirm installation there.

The metadata expires after six hours. Before offering the computer transfer, Fire TV UI checks that it can still read the APK and that its size and SHA-256 match. If the file is missing or changed, send it again. If access was revoked, restore TV storage access first. APK bytes are checked again immediately before installation. The handoff does not contain credentials, change settings, grant permissions or silently install the UI.

## Platform limits

An upstream app without a published checksum cannot receive an automatically verified update through this screen. Its installed version remains visible and its check explains the missing verification. If the version cannot be compared, the app requires APK verification before it can report a match. Android may reject an otherwise valid APK for device compatibility or policy reasons.

Fire OS can interrupt accessibility Home routing during an APK update. From 1.11.0/code 69, the package-replacement receiver and settings repair rebind enabled Home routing while preserving the values and presence of all four saved Home choices: enabled preference, startup, Home override and improved detection. Earlier builds could normalize the latter three choices during repair. Explicitly enabling or disabling Home still applies the ordinary startup and routing choices. Earlier signed in-place updates preserved the current layout and protection state. The current release's public self-check is verified separately from completing a normal Android replacement confirmation.

## Computer Home transactions

Code 69 adds a narrow, DUMP-protected receiver contract for computer clients. The
`home-preference-state` operation returns exactly `home-preference=unset`,
`home-preference=on` or `home-preference=off`. The `home-preference-on` and
`home-preference-off` operations write only the enabled preference;
`home-preference-clear` restores its absence. These operations do not change
accessibility routing or the other three saved Home choices.

A client can set this preference before changing the OS Home route, verify that
route, then use `home-on` or `home-off` to commit the ordinary explicit Home
behavior. If routing fails, restore the prior enabled preference, including an
absent key, and the prior OS route. A failed full native Home operation restores
all four prior preference values and key presence before reporting the error.
Clients requiring this preservation contract must require code 69 or newer.
