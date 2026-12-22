# Fresh installation defaults

A fresh installation starts with the reviewed six-column Electric Indigo layout and app order, 20-minute light standby, deep sleep off and Alexa wake enabled where the TV supports it. Apps appear when installed. HDMI 1 and HDMI 2 retain the reviewed visibility and Xbox One/Wii U icon choices; both image files are bundled and copied into the app's own files directory, so a new TV does not depend on another TV's private image paths.

Defaults apply only when Android reports an initial installation and no visual layout settings exist. Existing layouts, imported settings and installer-created preferences are preserved. The explicit simple setup action uses the same reviewed template and no longer forces Never sleep.

The template excludes device-local remote recognition, trusted debugging network identity, accessibility consent, cached content and the selected DreamService. Weather widget locations are empty until configured. Existing system screensaver selection is retained rather than copying a component that might not be installed. Update blocking still requires Android VPN consent; the template does not grant it.

## Verification

On Google TV API 34, a fresh 1.25.5 installation and Simple setup both exported the same 40 settings. They matched the signed APK template after resolving the two bundled HDMI icon references to files on the emulator. Physical HDMI rendering still requires matching hardware.

Importing a 1.25.4 backup before first launch kept the welcome notice visible. Running Simple setup after acknowledging the notice kept it dismissed after a restart. The notice state stays on this installation and is separate from Android accessibility permissions.
