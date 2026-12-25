<p align="center">
  <a href="https://github.com/jeremykenedy/fire-tv-ui#gh-light-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-light.98d256baacad.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-light.cc4cdf921b24.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-light.7cf87e68fb8d.svg"><img src="art/banner-light.e99322de878a.svg#gh-light-mode-only" alt="Fire TV UI" width="800"></picture></a>
  <a href="https://github.com/jeremykenedy/fire-tv-ui#gh-dark-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-dark.a324d51d0cd9.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-dark.c72c1431c05d.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-dark.6cfcbd32ad7d.svg"><img src="art/banner-dark.bf78d582be0e.svg#gh-dark-mode-only" alt="Fire TV UI" width="800"></picture></a>
</p>

<p align="center">A customizable Fire TV home screen with app shortcuts, channel cards, widgets and screensavers.</p>

<p align="center">
  <a href="https://github.com/jeremykenedy/fire-tv-ui/releases"><img src="https://img.shields.io/github/downloads/jeremykenedy/fire-tv-ui/total" alt="Total downloads"></a>
  <a href="https://github.com/jeremykenedy/fire-tv-ui/releases/latest"><img src="https://img.shields.io/github/v/release/jeremykenedy/fire-tv-ui" alt="Latest stable version"></a>
  <a href="https://github.com/jeremykenedy/fire-tv-ui/actions/workflows/ci.yml"><img src="https://github.com/jeremykenedy/fire-tv-ui/actions/workflows/ci.yml/badge.svg" alt="Native build and checks"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License"></a>
</p>

<p align="center">
  <a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow&amp;style=social" alt="Follow"></a>
  <a href="https://github.com/jeremykenedy/fire-tv-ui"><img src="https://img.shields.io/github/stars/jeremykenedy/fire-tv-ui?label=Star&amp;style=social" alt="Star"></a>
  <a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-EA4AAA?logo=githubsponsors&amp;logoColor=white" alt="Sponsor"></a>
</p>

[Download Fire TV UI 1.150.0](https://github.com/jeremykenedy/fire-tv-ui/releases/tag/v1.150.0) | [Upgrade guide](docs/releases/v1.150.0.md)

[![Original Fire TV UI app grid with Plex, Netflix, Tubi and Prime Video](art/screenshots/home-ui-1.4.1-code40-fire-tv-1920.png)](docs/screenshots.md#current-stable-interface)

*Original Home layout on a physical Fire TV, captured in 1.4.1.*

## Table of Contents

- [Requirements](#requirements)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [Features](#features)
- [Input icons](#input-icons)
- [Configuration](#configuration)
- [Building](#building)
- [Testing](#testing)
- [Documentation](#documentation)
- [Screensaver Skill](#screensaver-skill)
- [Screenshots](#screenshots)
- [License](#license)

## Requirements

- Fire TV or Android TV running Android 8.1 / API 27 or newer.
- ADB access for installation and the one-time screensaver permission grant.
- Python 3.10+, JDK 21, Android SDK platform 36, and build-tools 36.0.0 to build locally.

## Installation

Download the signed APK and its checksum. Follow the [installation guide](docs/installation.md) for a new TV. To update an existing installation, back up your settings and use **Settings > Updates > Check for updates**.

## Quick Start

TV listings are optional. You can decline access and still use Home.

Open **Fire TV UI**, choose **Yes** or **No** on the welcome screen, and use the preferences icon in the top bar to open Settings.

Press **Back** to return one level in [Settings](docs/device-controls.md#remote-navigation) or **Menu** to close the panel. Leaving Layout and focus keeps the row you opened highlighted. **Home** returns to the launcher with the panel closed when Home routing is enabled.

Choose **Settings > Screensavers** to select an installed screensaver. Each saver has its own **Configure**, **Preview** and **Set active** actions. Configure and Preview leave the selected saver unchanged; returning restores your position in the list. Open **Install screensavers > Install all** to add every missing screensaver. Confirm each install on the TV. Cancel to stop and resume later.

In **Settings > Startup and protection**, choose whether Fire TV UI handles Home and startup. On supported Android TV devices, you can also [choose the default Home app](docs/device-controls.md#default-home-app-on-android-tv). Use **Check startup status** to review accessibility services. If Home stops responding, choose **Repair Home** to reconnect both services when secure settings permission is available. Pressing Home retries a missing startup target. On Fire TV, the [Home service](docs/device-controls.md#startup-and-protection) can return to your grid if an update leaves Amazon Home on screen. Repeated presses while closing an app menu share one reset. You can also protect selected settings. Amazon update controls appear only on Fire TV hardware. Streaming, weather, CDNs, and screensaver downloads remain available. No analytics, tracking, rating, or project prompts are included.

## Features

| Feature | What it does | Guide |
| --- | --- | --- |
| Illustrated Help | Press Left to read instructions, Select to enlarge an example or Right to open linked settings. | [Help](docs/configuration.md#help) |
| App Manager | Hide apps and cards separately. App Manager keeps the Apps heading visible at 200% text on the first row. Retry a failed save without reentering changes. Saving keeps visibility and icon choices for unavailable TV inputs. | [App Manager](docs/configuration.md#app-manager) |
| Settings | The heading stays visible while you scroll. The highlighted row has room to expand at the top and bottom. | [Configuration](docs/configuration.md) |
| App artwork | Apps without a TV banner show an icon and name. Blank names fall back to the application or package name. | [Layout and focus](docs/configuration.md#layout-and-focus) |
| App PINs | Hold Select on an app and scroll down to **App PIN** to require four digits when opening its tile or Quick Actions shortcut. The lock applies only in the launcher and stays on this device. | [PIN setup](docs/configuration.md#layout-and-focus) |
| Folders | See folder names and up to nine previews. Move or remove members with the remote. Restore hidden folders in App Manager. | [Layout and focus](docs/configuration.md#layout-and-focus) |
| Home layout | Move apps and folders with the remote. Keep positions for returning apps and unavailable inputs, including in older layouts. Choose columns, scrolling, app focus speed, growth, shadow, border width and opacity. | [Configuration](docs/configuration.md) |
| Widget spacing | Set compact, default or wide gaps between widgets. | [Widget spacing](docs/featured-cards.md#widget-spacing) |
| Full-screen artwork | Enlarge a card picture and open the selected title from the preview. | [Card artwork](docs/featured-cards.md#full-screen-artwork) |
| Playback progress | See the percentage watched on supported Home cards. | [Playback progress](docs/featured-cards.md#playback-progress) |
| Card titles | Place titles over or below the artwork, or show them only on the focused card. | [Card titles](docs/featured-cards.md#card-titles) |
| Title order | Move titles with the remote or switch one channel back to publisher order without unhiding anything. | [Title order](docs/featured-cards.md#title-order) |
| Featured cards | Browse shared titles by app, open a title or save it to Tonight. Use Left and Right to choose a title for Home. Hide one feed or every feed from an app. When the last card goes away, Home closes the gap and returns focus to your app. Keep channel positions when feeds go offline. Arrange cards alongside widgets and optionally reserve space for missing feeds. Check recommendation access and limit how many cards each app contributes. Put unfinished Plex titles first or show only those titles. Combine new movies and episodes into Recently Added or keep separate feeds. Pick different viewers for Currently playing and Recently watched. Filter watch history by the last 24 hours, 7 days or 30 days. Compare ratings, open review links and request title details in Plex. Adjust card size and timers. Choose a 5%, 10% or 20% crop limit for Smart fit. | [Featured cards](docs/featured-cards.md) |
| Gradient previews | See the colors across the TV before applying a gradient. | [Gradient previews](docs/backgrounds-and-overlays.md#gradient-previews) |
| Custom wallpaper | Preview a picture from an HTTPS link or choose a local picture or video for Home. | [Wallpaper setup](docs/backgrounds-and-overlays.md#custom-wallpaper) |
| Backgrounds and overlays | Preview backgrounds and overlays together across the whole TV before applying either one. | [Backgrounds and overlays](docs/backgrounds-and-overlays.md) |
| Text size | Follow the TV or select 100%, 115%, 130%, 150% or 200% for Fire TV UI. | [Layout and focus](docs/configuration.md#layout-and-focus) |
| Reduce motion | Keep Settings rows still as focus moves. Pause backgrounds, overlays, settings transitions and app focus animation together. | [Reduce motion](docs/backgrounds-and-overlays.md#reduce-motion) |
| Appearance presets | Match Home and Settings with Dusk or Ember, or use their menu colors alone. Undo a preset even after restarting. | [Appearance presets](docs/backgrounds-and-overlays.md#appearance-presets) |
| Saved setups | Save named layouts or reuse just the background, overlay, Settings colors and app focus without moving your apps. | [Saved setups](docs/saved-setups.md) |
| Now Playing | See the current track and use the playback controls the player supports. | [Now Playing](docs/configuration.md#now-playing) |
| Countdown | Count down to a named event in the time zone where you set it up. | [Countdown](docs/configuration.md#countdown) |
| World Clock | Show the local time and date in different cities side by side. | [World Clock](docs/configuration.md#world-clock) |
| Household slideshow | Rotate selected local photos on Home, hide them or clear the selection without deleting files. | [Household slideshow](docs/configuration.md#household-slideshow) |
| Photo Frame | Choose a local photo for each frame and preview it before it appears on Home. | [Photo Frame](docs/configuration.md#photo-frame) |
| TV and Audio | See display resolution, refresh rate and Android media volume without changing any settings. | [TV and Audio](docs/configuration.md#tv-and-audio) |
| Network Status | Show Wi-Fi or Ethernet and the local IP address on Home. | [Network Status](docs/configuration.md#network-status) |
| Timer | Pause, resume or reset a local timer and choose Silent or Chime. | [Timer](docs/configuration.md#timer) |
| Quick Actions | Open Updates, Saved setups and six more launcher pages alongside app and TV shortcuts on Home. | [Quick Actions](docs/configuration.md#quick-actions) |
| Sun and Moon | See estimated sunrise, sunset and moon phase for a city you choose. | [Sun and Moon](docs/configuration.md#sun-and-moon) |
| Daily Horoscope | Choose a sign for an offline daily reading, just for entertainment. | [Daily Horoscope](docs/configuration.md#daily-horoscope) |
| Household reminders | Schedule recurring chores, see what is due and mark tasks done. | [Household reminders](docs/configuration.md#household-reminders) |
| Notes and Lists | Keep notes and check off household tasks on this TV. Home shows counts only. | [Notes and Lists](docs/configuration.md#notes-and-lists) |
| Daily Inspiration | Read an original daily prompt or revisit yesterday’s idea offline. | [Daily Inspiration](docs/configuration.md#daily-inspiration) |
| Status bar | Open TV shortcuts from the clock in minimal mode. Choose a clock format, weather city and unit. | [Quick panel](docs/configuration.md#status-bar-shortcuts) and [weather](docs/configuration.md#status-bar-weather-and-clock) |
| Weather setup | Select a weather tile with no location to choose a city and temperature unit. | [Weather setup](docs/configuration.md#weather-setup) |
| Hourly Forecast | See hourly temperatures and precipitation chances for a city you choose. | [Hourly Forecast](docs/configuration.md#hourly-forecast) |
| Calendar Agenda | Show the next event time and open a seven-day agenda for one calendar on your TV. | [Calendar Agenda](docs/configuration.md#calendar-agenda) |
| Air Quality and UV | See air quality and UV estimates for a city, plus seasonal pollen where available. | [Air Quality and UV](docs/configuration.md#air-quality-and-uv) |
| Trivia | Play five offline questions with the remote and see an explanation after each answer. | [Trivia](docs/configuration.md#trivia) |
| Local events | Browse the next 30 days from a public community or venue calendar. | [Local events](docs/configuration.md#local-events) |
| Smart-home favorites | Check a Home Assistant light and confirm before turning it on or off. | [Light setup](docs/configuration.md#smart-home-favorites) |
| Home server | Check the response code and time for a web service you manage. | [Server setup](docs/configuration.md#home-server) |
| Movie and game releases | Count down to [movies and console games](docs/configuration.md#my-release-calendar) or pin an Apple US chart title. | [Release dates](docs/configuration.md#movie-and-game-releases) |
| Commute and transit | Count down to a trip, open directions or [check station departures](docs/configuration.md#station-departures). | [Trip setup](docs/configuration.md#commute-and-transit) |
| Package tracking | Save deliveries, set expected dates and track them on the TV or [on your phone](docs/configuration.md#track-on-phone). | [Package tracking](docs/configuration.md#package-tracking) |
| Nature webcams | See recent snapshots from four Glacier National Park cameras. | [Nature webcams](docs/configuration.md#nature-webcams) |
| Weather Radar | Choose a regional National Weather Service radar map and open it for a larger view. | [Weather Radar](docs/configuration.md#weather-radar) |
| Sports Scoreboard | Follow soccer matchday results in six competitions, with separate choices for each tile. | [Sports Scoreboard](docs/configuration.md#sports-scoreboard) |
| Daily Astronomy | Explore eight planetary orbits and see the featured planet’s distance from the Sun. | [Daily Astronomy](docs/configuration.md#daily-astronomy) |
| On This Day | Browse historical events for today and yesterday with the remote. | [On This Day](docs/configuration.md#on-this-day) |
| Live TV favorites | Check current and upcoming programs on your favorite channels. | [Live TV guide](docs/configuration.md#live-tv-favorites) |
| Plex recent additions | Browse the latest movies and episodes from your server in a Home widget. | [Plex widget](docs/featured-cards.md#plex-recent-additions-widget) |
| Favorite titles | Launch a movie or show and [replace a favorite](docs/configuration.md#replace-a-favorite) without losing its position. | [Favorite titles](docs/configuration.md#favorite-titles) |
| Tonight watchlist | Arrange saved titles or [pick one that fits your time](docs/configuration.md#pick-for-me). | [Tonight watchlist](docs/configuration.md#tonight-watchlist) |
| Shared titles | Check visible title and app counts on Home. Select the widget to browse by app. | [Shared titles](docs/configuration.md#shared-titles) |
| What to Watch | Browse [all shared titles](docs/configuration.md#all-shared-titles) together. Filter by genre, rating or votes and see why a pick appeared. | [What to Watch](docs/configuration.md#what-to-watch) |
| Word of the Day | Read an English definition and example sentence offline, or revisit yesterday’s word. | [Word of the Day](docs/configuration.md#word-of-the-day) |
| Widget privacy | Show counts or hide previews, including [city names and radar maps](docs/configuration.md#location-widgets). | [Widget privacy](docs/configuration.md#widget-privacy) |
| Custom feed | Open or hide individual stories from a public RSS, Atom or JSON feed. | [Custom feed](docs/configuration.md#custom-feed) |
| Daily comic | Read Sprout & Socket offline, one strip or one enlarged panel at a time. | [Daily comic](docs/configuration.md#daily-comic) |
| Music visualizer | Play a local file and see left and right channel peaks. | [Music visualizer](docs/configuration.md#music-visualizer) |
| Ambient audio | Play three offline sounds with an independent volume control and stop timer. | [Ambient audio](docs/configuration.md#ambient-audio) |
| Breathing break | Start a silent one-minute timer with text cues and an optional moving circle. | [Breathing break](docs/configuration.md#breathing-break) |
| Daily puzzle | Match the target with one number per row and column. Resume your picks on this TV. | [Daily puzzle](docs/configuration.md#daily-puzzle) |
| Recipe of the Day | Read a recipe for two offline or scan its code to open it on a phone. | [Recipe collection](docs/recipes.md) |
| Daily Art | Browse 28 public-domain works from The Met offline, with artist and museum credits. | [Daily Art](docs/configuration.md#daily-art) |
| Dashboard rotation | Choose feeds per dashboard. Return to your manual layout and resume a daily schedule or interval rotation. | [Dashboard rotation](docs/configuration.md#dashboard-rotation) |
| Themes and widgets | Choose wallpapers and widgets, with optional shared widget and card order. | [Configuration](docs/configuration.md) |
| Icon styles | Choose built-in Clean line or Muted solid artwork treatments, or keep an existing pack. | [Icon styles](docs/configuration.md#icon-styles) |
| Remote app buttons | Choose which app each branded button opens on supported remotes. Amazon remotes need one-time setup. Home stays separate. | [Remote buttons](docs/device-controls.md#remote-buttons) |
| Settings motion | Choose Default, None, Fade or Short slide for native settings pages. | [Settings transitions](docs/configuration.md#settings-transitions) |
| Screensavers | Preview Lagoon Glass, Ion Vault, Harbor Lights or Ember Bed and use Back to return to the same row. | [Screensavers](docs/device-controls.md#screensavers) |
| Launcher idle | Follow the selected TV screensaver when the launcher is idle. | [Platform limits](docs/device-controls.md#launcher-idle-activation) |
| Timers and Home routing | Manage TV timers and the startup and Home app. | [Device controls](docs/device-controls.md) |
| Local protection | Preserve saved choices and optionally block known Amazon updater traffic. | [Protection](docs/device-controls.md#startup-and-protection) |
| App updates | [Check one app](docs/updates.md#checking-one-app) or all apps, review release notes and install available updates with [Update All](docs/updates.md#update-all). Update All stays visible as you scroll. Press Back in [Updates only](docs/updates.md#updates-only) to restore all results. The launcher [removes old installers](docs/updates.md#installer-storage) after an upgrade. See the [Fire OS 7 upgrade instructions](docs/installation.md#updating) if a check reports a certificate mismatch. | [Updates](docs/updates.md) |
| Native TV tiles | Open Amazon Home or the built-in Live TV guide on supported Fire TVs. | [Native tiles](docs/factory-home.md) |
| Network and IP | View local connection details and open the TV's IP configuration. | [Network settings](docs/device-controls.md#network-and-ip) |
| Advanced diagnostics | Inspect device status and save a local report with explicit measurement limits. | [Diagnostics](docs/device-controls.md#advanced-diagnostics) |
| Persistent backups | Check for missing or disabled apps before restoring a text backup. Include wallpaper and icons in a ZIP. Choose Layout only to bring over another TV’s layout while keeping this room’s input names, icons and device settings. | [Backups](docs/device-controls.md#persistent-tv-backups) |

## Input icons

Small vector icons from installed packs now keep fine details on TV. To refresh an existing tile, choose its icon again through **Change Icon**.

The [48 HD icons](docs/icons.md) cover audio brands, consoles, media players, VR, and computers. **Change Icon** opens installed channel artwork for recognized service apps, and these HD logos for other tiles. Category keeps both collections, installed icon packs and Personal images available. Each tile contains a centered logo at 1920x1080, with its original proportions and no extra caption. The standalone icon script copies them into the TV's shared `Pictures/Icons` folder and makes them visible to image pickers.

Open **Settings > Updates > Shared icons** to restore missing files. If prompted, choose **Allow icon file access**, select **Fire TV UI** in Android settings and press Back after granting access. Existing images stay unchanged. The release icon ZIP and standalone icon script remain available; see the [icon guide](docs/icons.md).

Hold Select on an app or input tile, move to an action and press Select once. Choose **Use factory icon** to restore its original artwork without moving the tile. Choose **Change Icon** to pick an image, or **Cancel** to leave the tile unchanged. For LTvLauncher, use **Set Custom Banner** on an app. See the [icon guide](docs/icons.md) for the full catalog and standalone installation.

## Configuration

Use the preferences icon to open the remote-friendly Settings menu. [Configuration](docs/configuration.md) describes each entry; [device controls](docs/device-controls.md) covers screensavers, timers, protection and backups.


## Building

Build the unsigned APK and icon bundle in `dist/`. See [Build and source layout](docs/building.md) for requirements and signing.

```bash
python3 scripts/build.py --unsigned
```

## Testing

After building, run the host checks against the launcher and its assets.

```bash
bash scripts/test.sh
```

See [Verification](docs/verification.md) for device checks and platform limits.

## Documentation

- [Documentation index](docs/index.md)
- [Configuration](docs/configuration.md)
- [Full screenshot gallery](docs/screenshots.md)
- [HD input and app icons](docs/icons.md)
- [Installation and updates](docs/installation.md)
- [Build and source layout](docs/building.md)
- [Verification](docs/verification.md)
- [Screensaver previews](docs/screensaver-previews.md)
- [Device controls and backups](docs/device-controls.md)
- [Featured cards and personal Plex](docs/featured-cards.md)
- [Animated menu backgrounds](docs/animated-backgrounds.md)
- [Backgrounds, overlays and holiday themes](docs/backgrounds-and-overlays.md)
- [Saved UI setups](docs/saved-setups.md)
- [Fire TV UI 1.24.0 holiday scenes and upgrade guide](docs/releases/v1.24.0.md)
- [Fire TV UI 1.21.0 shared Home layout and upgrade guide](docs/releases/v1.21.0.md)
- [Fire TV UI 1.20.1 UI repair and upgrade guide](docs/releases/v1.20.1.md)
- [Fire TV UI 1.19.0 controls and upgrade guide](docs/releases/v1.19.0.md)
- [Fire TV UI 1.18.1 controls and upgrade guide](docs/releases/v1.18.1.md)
- [Fire TV UI 1.17.1 repair and upgrade guide](docs/releases/v1.17.1.md)
- [Fire TV UI 1.17.0 release notes and upgrade guide](docs/releases/v1.17.0.md)
- [Fire TV UI 1.13.0 release notes and upgrade guide](docs/releases/v1.13.0.md)
- [Fire TV UI 1.11.1 release notes and upgrade guide](docs/releases/v1.11.1.md)
- [Fire TV UI 1.11.0 release notes and upgrade guide](docs/releases/v1.11.0.md)
- [Fire TV UI 1.10.1 release notes and upgrade guide](docs/releases/v1.10.1.md)
- [Fire TV UI 1.10.0 release notes and upgrade guide](docs/releases/v1.10.0.md)
- [Fire TV UI 1.9.2 release notes and upgrade guide](docs/releases/v1.9.2.md)
- [Fire TV UI 1.9.1 release notes and upgrade guide](docs/releases/v1.9.1.md)
- [Fire TV UI 1.6.0 release notes and upgrade guide](docs/releases/v1.6.0.md)
- [Fire TV UI 1.4.1 release notes and upgrade guide](docs/releases/v1.4.1.md)
- [Fire TV UI 1.3.2 release notes and upgrade guide](docs/releases/v1.3.2.md)
- [Fire TV UI 1.3.1 release notes and upgrade guide](docs/releases/v1.3.1.md)
- [Fire TV UI 1.3.0 release notes and upgrade guide](docs/releases/v1.3.0.md)
- [Fire TV UI 1.2.0 release notes and upgrade guide](docs/releases/v1.2.0.md)
- [Fire TV UI 1.1.3 release notes and upgrade guide](docs/releases/v1.1.3.md)
- [Fire TV UI 1.1.2 release notes and upgrade guide](docs/releases/v1.1.2.md)
- [Fire TV UI 1.1.1 release notes and upgrade guide](docs/releases/v1.1.1.md)

## Screensaver Skill

[Add a Fire TV screensaver](skills/add-fire-tv-screensaver/SKILL.md) describes how to add new screensaver repos, include a useful image in their APKs, verify them in Fire TV UI, and register them with the Fire TV CLI installer.

Copy `skills/add-fire-tv-screensaver/` into `~/.codex/skills/` to install it locally. Invoke it with `$add-fire-tv-screensaver` and provide the screensaver repo. The CLI registry remains in the separate Fire TV CLI project.

## Screenshots

[View the original Fire TV app grid](docs/screenshots.md#current-stable-interface). The apps, inputs and order depend on your setup.

## License

This package is open-sourced software licensed under the [MIT license](LICENSE).
