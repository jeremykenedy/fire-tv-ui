<p align="center">
  <a href="https://github.com/jeremykenedy/fire-tv-ui#gh-light-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-light.98d256baacad.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-light.cc4cdf921b24.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-light.7cf87e68fb8d.svg"><img src="art/banner-light.e99322de878a.svg#gh-light-mode-only" alt="Fire TV UI" width="800"></picture></a>
  <a href="https://github.com/jeremykenedy/fire-tv-ui#gh-dark-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-dark.a324d51d0cd9.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-dark.c72c1431c05d.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-dark.6cfcbd32ad7d.svg"><img src="art/banner-dark.bf78d582be0e.svg#gh-dark-mode-only" alt="Fire TV UI" width="800"></picture></a>
</p>

<p align="center">A customizable Fire TV home screen with app shortcuts, channel cards, widgets and screensavers.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#guided-setup-and-updates">Setup assistant</a>.</p>

<p align="center">
  <a href="docs/screenshots.md#home-and-settings"><strong>Screenshot tour</strong></a> |
  <a href="#customize-the-four-app-buttons"><strong>Remote shortcuts</strong></a> |
  <a href="docs/navigation.md"><strong>Navigation tree</strong></a> |
  <a href="docs/screensaver-gallery.md"><strong>Screensaver gallery</strong></a>
</p>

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

[Download Fire TV UI 1.192.2](https://github.com/jeremykenedy/fire-tv-ui/releases/tag/v1.192.2) | [Upgrade guide](docs/releases/v1.192.2.md)

[![Original Fire TV UI app grid with Plex, Netflix, Tubi and Prime Video](art/screenshots/home-ui-1.4.1-code40-fire-tv-1920.png)](docs/screenshots.md#current-stable-interface)

*Original Home layout on a physical Fire TV, captured in 1.4.1.*

<table>
  <tr>
    <td width="50%"><a href="art/tour/settings-code297.png"><img src="art/tour/settings-code297.png" alt="Settings alongside the app grid"></a><br>Settings alongside the app grid</td>
    <td width="50%"><a href="art/screenshots/library-ui1922-1920x1080.png"><img src="art/screenshots/library-ui1922-1920x1080.png" alt="Screensaver previews and activation controls"></a><br>Screensaver previews and activation controls</td>
  </tr>
</table>

## Table of Contents

- [Customize the four app buttons](#customize-the-four-app-buttons)
- [Requirements](#requirements)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [Features](#features)
- [Screensavers](#screensavers)
- [Input icons](#input-icons)
- [Configuration](#configuration)
- [Building](#building)
- [Testing](#testing)
- [Documentation](#documentation)
- [Screensaver Skill](#screensaver-skill)
- [Screenshots](#screenshots)
- [License](#license)

## Customize the four app buttons

Make **Disney+ open Plex** or choose another installed app for each branded shortcut on a supported remote. Home has its [own settings](docs/home-routing.md).

[![Four branded app buttons below the playback controls on an example Fire TV remote](art/tour/remote-shortcuts.svg)](docs/device-controls.md#remote-buttons)

Open **Settings > Remote controls > Remote buttons**.

1. Select [App button 1 through 4](docs/screenshots.md#remote-app-choices) and choose an installed app. You can save each choice before setup.
2. If **Set up app buttons** appears, complete the [one-time ADB setup](docs/device-controls.md#one-time-setup-for-amazon-remotes) before pressing a printed shortcut. Otherwise the factory app may open.
3. Use **Learn a button** to identify a printed key or **Test a button** to check its assignment.

[See the Disney+ to Plex example](docs/device-controls.md#remote-buttons) | [Find the menu in the navigation tree](docs/navigation.md)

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
| Home layouts | [Home shows apps as icons load](docs/screenshots.md#home-startup). Keep Classic, show [four to eight apps](docs/screenshots.md#panorama-row-size) across in Panorama, or fit [five to ten across](docs/screenshots.md#app-wall-columns) with App wall. | [Compare layouts](docs/screenshots.md#home-layouts) |
| App artwork | Apps without a TV banner show an icon and name. Blank names fall back to the application or package name. | [Layout and focus](docs/configuration.md#layout-and-focus) |
| App PINs | Hold Select on an app and scroll down to **App PIN** to require four digits when opening its tile or Quick Actions shortcut. The lock applies only in the launcher and stays on this device. | [PIN setup](docs/configuration.md#layout-and-focus) |
| Folders | See folder names and up to nine previews. Move or remove members with the remote. Restore hidden folders in App Manager. | [Layout and focus](docs/configuration.md#layout-and-focus) |
| Home loader | Preview 31 animated designs, import a GIF or image, or turn loading artwork off. [Adjust timing, motion and placement](docs/configuration.md#home-loader). | [See the loader picker](docs/screenshots.md#home-loaders) |
| Home layout | Move apps and folders with the remote. Keep positions for returning apps and unavailable inputs, including in older layouts. Choose columns, scrolling, app focus speed, growth, shadow, border width and opacity. | [Configuration](docs/configuration.md) |
| Widget spacing | Set compact, default or wide gaps between widgets. | [Widget spacing](docs/featured-cards.md#widget-spacing) |
| Full-screen artwork | Enlarge a card picture and open the selected title from the preview. | [Card artwork](docs/featured-cards.md#full-screen-artwork) |
| Playback progress | See the percentage watched on supported Home cards. | [Playback progress](docs/featured-cards.md#playback-progress) |
| Card titles | Place titles over or below the artwork, or show them only on the focused card. | [Card titles](docs/featured-cards.md#card-titles) |
| Title order | Move titles with the remote or switch one channel back to publisher order without unhiding anything. | [Title order](docs/featured-cards.md#title-order) |
| Featured cards | Browse shared titles by app, open a title or save it to Tonight. Use Left and Right to choose a title for Home. Hide one feed or every feed from an app. When the last card goes away, Home closes the gap and returns focus to your app. Keep channel positions when feeds go offline. Arrange cards alongside widgets and optionally reserve space for missing feeds. Check recommendation access and limit how many cards each app contributes. Put unfinished Plex titles first or show only those titles. Combine new movies and episodes into Recently Added or keep separate feeds. Pick different viewers for Currently playing and Recently watched. Filter watch history by the last 24 hours, 7 days or 30 days. Compare ratings, open review links and request title details in Plex. Adjust card size and timers. Choose a 5%, 10% or 20% crop limit for Smart fit. | [Featured cards](docs/featured-cards.md) |
| Gradient previews | See the colors across the TV before applying a gradient. | [Gradient previews](docs/backgrounds-and-overlays.md#gradient-previews) |
| Wallpaper mode | Hide Home controls after a delay. Place the [clock and date](docs/screenshots.md#wallpaper-clock) on the left, in the center or on the right. Add [local weather](docs/screenshots.md#wallpaper-weather) from Hourly Forecast. Press Select once to restore Home. | [Show wallpaper](docs/configuration.md#show-wallpaper-after) |
| Custom wallpaper | Preview a picture from an HTTPS link or choose a local picture or video. If playback fails, [Home restores your wallpaper](docs/screenshots.md#video-wallpaper-recovery). | [Wallpaper setup](docs/backgrounds-and-overlays.md#custom-wallpaper) |
| Backgrounds and overlays | Preview backgrounds and overlays together across the whole TV before applying either one. | [Backgrounds and overlays](docs/backgrounds-and-overlays.md) |
| Text size | Follow the TV or select 100%, 115%, 130%, 150% or 200% for Fire TV UI. | [Layout and focus](docs/configuration.md#layout-and-focus) |
| Reduce motion | Keep Settings rows still as focus moves. Pause backgrounds, overlays, settings transitions and app focus animation together. | [Reduce motion](docs/backgrounds-and-overlays.md#reduce-motion) |
| Appearance presets | Match Home and Settings with Dusk or Ember, or use their menu colors alone. Undo a preset even after restarting. | [Appearance presets](docs/backgrounds-and-overlays.md#appearance-presets) |
| Saved setups | [Compare and restore just the Home grid](docs/saved-setups.md#apply-home-grid-only) or reuse the background, overlay, Settings colors and app focus without moving your apps. | [Saved setups](docs/saved-setups.md) |
| Now Playing | Show new tracks on Home and optionally use Rewind and Fast Forward to skip tracks. | [Now Playing](docs/configuration.md#now-playing) |
| Countdown | Count down to a named event in the time zone where you set it up. | [Countdown](docs/configuration.md#countdown) |
| World Clock | Show the local time and date in different cities side by side. | [World Clock](docs/configuration.md#world-clock) |
| Household slideshow | Rotate selected local photos on Home, hide them or clear the selection without deleting files. | [Household slideshow](docs/configuration.md#household-slideshow) |
| Photo Frame | Choose a local photo for each frame and preview it before it appears on Home. | [Photo Frame](docs/configuration.md#photo-frame) |
| TV and Audio | See display resolution, refresh rate and Android media volume without changing any settings. | [TV and Audio](docs/configuration.md#tv-and-audio) |
| Network Status | Show Wi-Fi or Ethernet and the local IP address on Home. | [Network Status](docs/configuration.md#network-status) |
| Timer | Pause, resume or reset a local timer and choose Silent or Chime. | [Timer](docs/configuration.md#timer) |
| Shortcut shelf | Press Menu on Home for a second row of apps, settings and HDMI inputs in your own order. | [Setup](docs/configuration.md#shortcut-shelf) and [screenshots](docs/screenshots.md#shortcut-shelf) |
| Quick Actions | Open apps, settings and HDMI inputs from a widget. Move shortcuts into the order you want. | [Quick Actions](docs/configuration.md#quick-actions) |
| Sun and Moon | See estimated sunrise, sunset and moon phase for a city you choose. | [Sun and Moon](docs/configuration.md#sun-and-moon) |
| Daily Horoscope | Choose a sign for an offline daily reading, just for entertainment. | [Daily Horoscope](docs/configuration.md#daily-horoscope) |
| Household reminders | Schedule recurring chores, see what is due and mark tasks done. | [Household reminders](docs/configuration.md#household-reminders) |
| Notes and Lists | Keep notes and check off household tasks on this TV. Home shows counts only. | [Notes and Lists](docs/configuration.md#notes-and-lists) |
| Daily Inspiration | Read an original daily prompt or revisit yesterday’s idea offline. | [Daily Inspiration](docs/configuration.md#daily-inspiration) |
| Status bar | Choose a [light or dark status bar](docs/screenshots.md#status-bar-styles), clock format, weather city and unit. Open the [resizable quick panel](docs/screenshots.md#quick-panel-labels) from the minimal clock. | [Quick panel](docs/configuration.md#status-bar-shortcuts), [weather](docs/configuration.md#status-bar-weather-and-clock) and [startup focus](docs/screenshots.md#startup-focus) |
| Weather setup | Select a weather tile with no location to choose a city and temperature unit. | [Weather setup](docs/configuration.md#weather-setup) |
| Hourly Forecast | Check [current conditions](docs/screenshots.md#current-conditions), wind, apparent temperature and the next 12 hours for each city. | [Hourly Forecast](docs/configuration.md#hourly-forecast) |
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
| Remote app buttons | Choose an app for each of the [four numbered buttons](docs/screenshots.md#remote-app-choices) on supported Amazon remotes. The [setup check](docs/screenshots.md#remote-setup-check) warns when an Amazon remote could open the factory app. Home stays separate. | [Remote buttons](docs/device-controls.md#remote-buttons) |
| Settings motion | Choose Default, None, Fade or Short slide for native settings pages. | [Settings transitions](docs/configuration.md#settings-transitions) |
| Screensavers | [Preview the koi wakes](docs/screenshots.md#koi-pond-wakes), [feed koi with the D-pad](docs/screenshots.md#feeding-koi), try [six live Koi Pond looks](docs/screenshots.md#koi-pond-live-looks) or [let your forecast control daylight and rain](docs/screenshots.md#koi-pond-weather). Try [Facet Foundry and Prismatic Ascent](docs/screensaver-upgrades.md#facet-foundry). | [Screensavers](docs/device-controls.md#screensavers) |
| Launcher idle | Follow the selected TV screensaver when the launcher is idle. | [Platform limits](docs/device-controls.md#launcher-idle-activation) |
| Timers and Home routing | Manage TV timers and the startup and Home app. | [Device controls](docs/device-controls.md) |
| Local protection | Preserve saved choices and optionally block known Amazon updater traffic. | [Protection](docs/device-controls.md#startup-and-protection) |
| App updates | [Read changes since your previous version](docs/updates.md#launcher-history) offline. [Check one app](docs/updates.md#checking-one-app) or all apps, review release notes and install available updates with [Update All](docs/updates.md#update-all). Review the [download size and free space](docs/screenshots.md#update-all-storage) before installing. Press Back in [Updates only](docs/updates.md#updates-only) to restore all results. The launcher [removes old installers](docs/updates.md#installer-storage) after an upgrade. See the [Fire OS 7 upgrade instructions](docs/installation.md#updating) if a check reports a certificate mismatch. | [Updates](docs/updates.md) |
| Native TV tiles | Open Amazon Home or the built-in Live TV guide on supported Fire TVs. | [Native tiles](docs/factory-home.md) |
| Network and IP | View local connection details and open the TV's IP configuration. | [Network settings](docs/device-controls.md#network-and-ip) |
| Playback capabilities | Compare [1080p and 4K decoder modes](docs/screenshots.md#video-decoders), HDR types, refresh rates, audio outputs and separate Kodi and Kodi FEL installations. | [Playback report](docs/device-controls.md#playback-capabilities) |
| Home recovery | Retry Home after startup crashes or confirm a return to Classic. Your previous layout stays available. | [Recovery options](docs/screenshots.md#home-recovery) |
| Setup health | Check Home routing, remote services, media access and screensaver permissions together. | [Setup checks](docs/device-controls.md#setup-health) |
| Advanced diagnostics | Inspect device status, [open Kodi or Kodi FEL](docs/screenshots.md#kodi-players) and save a local report. | [Diagnostics](docs/device-controls.md#advanced-diagnostics) |
| Persistent backups | Check for missing or disabled apps before restoring a text backup. Include wallpaper and icons in a ZIP. Choose Layout only to bring over another TV’s layout while keeping this room’s input names, icons and device settings. | [Backups](docs/device-controls.md#persistent-tv-backups) |

## Screensavers

[All screenshots and repositories](docs/screensaver-gallery.md) | [Compare 22 updated scenes and their settings](docs/screensaver-upgrades.md)

Open a screenshot or name to visit the screensaver’s repository. **Install all** adds eligible missing screensavers and keeps your active choice.

<!-- screensavers:start -->
<table>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/theothernt/AerialViews"><img src="app/previews/802b00ee6ab8652b906930d018b1c4d0266ecd5677f65b2e436b1d89f7604be5.jpg" alt="Aerial Views preview"><br>Aerial Views</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/alloy-tide"><img src="app/previews/97314989252ac926352791a47ee5aec270af7137c8587995297feb0b65d5822a.jpg" alt="Alloy Tide preview"><br>Alloy Tide</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/androsaver"><img src="app/previews/f0922fe72a93b6e3a99a71e7cca132aa0ac69a6ae5490203d42a594834bf9472.jpg" alt="AndroSaver preview"><br>AndroSaver</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/aqua-surface-drift"><img src="app/previews/a6f23b633ed7a3b614caeceb112f6f77713969094195d62e3f669b1b638dbe4a.jpg" alt="Aqua Surface Drift preview"><br>Aqua Surface Drift</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/fire-tv-aquarium"><img src="app/previews/159f7092b374332ed08bbe131128736fd7580cfe74415a7a296d56c664bc6a92.jpg" alt="Aquarium 4K preview"><br>Aquarium 4K</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/aquarium-live"><img src="app/previews/6edf1587ad0d2dd78fd042d2b8d7aca4aa76031877e6614788de6e1c7fa1fd32.jpg" alt="Aquarium Live preview"><br>Aquarium Live</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/black-screen-dream"><img src="app/previews/5cca0eb7f5b0cd613680ec7c7b0cc7b70678ce2d7cba3d1b8a25f7e9008ff963.jpg" alt="Black Screen preview"><br>Black Screen</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/blue-meridian"><img src="app/previews/4d68263c2c15df87fdaa3c2b93bfe4afac5c1ba2a1413b6c589f4b7258c9205e.jpg" alt="Blue Meridian preview"><br>Blue Meridian</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/canopy-drift"><img src="app/previews/1cb8c639b6468d88e3da29d58d85c6f052be0feaf61f8a10ced85ef75750f130.jpg" alt="Canopy Drift preview"><br>Canopy Drift</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/chromatic-plumes"><img src="app/previews/d255e311c5c1f65b5d989f475177e6b2be13c37dbeac680ef04ba9c06b783d66.jpg" alt="Chromatic Plumes preview"><br>Chromatic Plumes</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/cloud-drift-clock"><img src="app/previews/df945582f212867df0b640ef9f620ed45f402018182dac2ca9e2d8f34fbe69b1.jpg" alt="Cloud Drift Clock preview"><br>Cloud Drift Clock</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/cloud-passage"><img src="app/previews/781dbb6ce691c47a93a8dae2da0cedcca4306cc183d15c81f4744bd39dba9a5d.jpg" alt="Cloud Passage preview"><br>Cloud Passage</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/cobalt-dust"><img src="app/previews/cf31563978acf02d3db05fb41d3434145eda0646b5d40fcd7b165782d3bacd51.jpg" alt="Cobalt Dust preview"><br>Cobalt Dust</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/contour-flow"><img src="app/previews/38e1682f25341c01af673c7e41b6779490496d775c67b0ddd736da05478116ab.jpg" alt="Contour Flow preview"><br>Contour Flow</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/crown-orbit"><img src="app/previews/c01b2b615d601a0311bc2d4494a6c8814ec4022347489296706c9bade728f96a.jpg" alt="Crown Orbit preview"><br>Crown Orbit</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/earthbound-orbit"><img src="app/previews/9ca6cf0fed7cd9f102cc09242fdefe8d49ed4976770fc8636f6a9d0e8f4f39c5.jpg" alt="Earthbound Orbit preview"><br>Earthbound Orbit</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/ember-bed"><img src="app/previews/868a922fcbe772ba3d3c46e45a0e7385d6c719e96193f5afac7033880db8feaf.jpg" alt="Ember Bed preview"><br>Ember Bed</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/enamel-bloom"><img src="app/previews/2fcc04372a42d3c0767e10f6d055572147aee4afbe470edf105447b8a8262a41.jpg" alt="Enamel Bloom preview"><br>Enamel Bloom</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/facet-foundry"><img src="app/previews/5f08f34a0b9ce87a8197672e61796863764e7e03603b22b4c45596909cca72e9.jpg" alt="Facet Foundry preview"><br>Facet Foundry</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/firefly-grove"><img src="app/previews/2dd86df17b3cc4f767d862ec3b3fa38a285fbf6d18d00914747a54bc9895a40c.jpg" alt="Firefly Grove preview"><br>Firefly Grove</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/fireworks-bay"><img src="app/previews/c65b9e3739278f59243bcb63f6703032a25b89a7a415f5c1e2bc9af0c4140569.jpg" alt="Fireworks Bay preview"><br>Fireworks Bay</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/glass-cadence"><img src="app/previews/42213572f198daf6815a270d7bf50cfed5a15db04026c5517f8f01acda9f8038.jpg" alt="Glass Cadence preview"><br>Glass Cadence</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/grand-hearth"><img src="app/previews/b7e2b0590795a5aa7a0d371a846a33183eed2f525c9bc7b24fb999a605dd5a64.jpg" alt="Grand Hearth preview"><br>Grand Hearth</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/harbor-lights"><img src="app/previews/f87b09f0800ddf4ebc6953e47d57978414da82cf846c1cfcc124afdc71c1ea02.jpg" alt="Harbor Lights preview"><br>Harbor Lights</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/heart-voyage"><img src="app/previews/a88f550110fba4544c93bed6190afaaaddd0ab03ba2c89818f6962f089485cd6.jpg" alt="Heart Voyage preview"><br>Heart Voyage</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/hearth-presence"><img src="app/previews/f480c9f49b2b6f05b3a0351e076eb89840fe1a3b400130b0f2e53d9c06270f71.jpg" alt="Hearth Presence preview"><br>Hearth Presence</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/helios-lightfield"><img src="app/previews/6c7a7226321c43a1e5ac644df52e7fcf80308473e26b8965d30f388dfe83a2df.jpg" alt="Helios Lightfield preview"><br>Helios Lightfield</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/ion-vault"><img src="app/previews/cbe5a827a52752860170d4f472973deb4dc5128bf5413bfd99b1705d57d055c6.jpg" alt="Ion Vault preview"><br>Ion Vault</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/jellyfish-drift"><img src="app/previews/98214b0f36788e459f1ceed6f0f81324ad4daabc1eac31763214ac63b4842740.jpg" alt="Jellyfish Drift preview"><br>Jellyfish Drift</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/jellyfish-drift-v2"><img src="app/previews/69388a91ee1363f3c18178d9aec0f5024045f788b2fbf62e454aa2ead8075f70.jpg" alt="Jellyfish Drift V2 preview"><br>Jellyfish Drift V2</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/jellyfish-tides"><img src="app/previews/26f93ce013b14d2b1edc27baecb7be4e2c55f193f1e7aa59e41de5f296f8976a.jpg" alt="Jellyfish Tides preview"><br>Jellyfish Tides</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/koi-pond"><img src="app/previews/def44543401539294bdc1dcf7a25cdf753200ad212f3a1eceab318be83d97ae0.jpg" alt="Koi Pond preview"><br>Koi Pond</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/lagoon-glass"><img src="app/previews/38079d1b8f5c2741ff08d47b0428369cd8783a516a92891d541876e16e355022.jpg" alt="Lagoon Glass preview"><br>Lagoon Glass</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/lumen-breaker"><img src="app/previews/fe2256b24768911facf7ee85305dcdf2a22c58eb537d7837f804aa2b2c317e94.jpg" alt="Lumen Breaker preview"><br>Lumen Breaker</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/molten-marble"><img src="app/previews/117ae1a7316b7c0008a1d4b5a7a305e147104fcc8fe8136d45785423e7ee218e.jpg" alt="Molten Marble preview"><br>Molten Marble</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/nebula-drift"><img src="app/previews/9c90443439b9e837c6f7401cff50cdbf02488c4bdc0423f714366da5ebfd0352.jpg" alt="Nebula Drift preview"><br>Nebula Drift</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/neon-corridor"><img src="app/previews/7ca899e521c49be3767d82e7b8607dfbac61f5165ca7a05efe118c300557601d.jpg" alt="Neon Corridor preview"><br>Neon Corridor</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/nibbles-hd"><img src="app/previews/bccc3c2b7973ff4509da4740d71c91d5670ca7db3093fa7a016078e626fd097f.jpg" alt="Nibbles HD preview"><br>Nibbles HD</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/night-gallery"><img src="app/previews/890203bc2e07037bbe2551fb7afd5332789561814512edacca69a25ef68b2c2d.jpg" alt="Night Gallery preview"><br>Night Gallery</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/orbital-console"><img src="app/previews/e7e0d739c7b5955aa03eaab9a2f0016d25bef450b0866077c5611ce83e9394e2.jpg" alt="Orbital Console preview"><br>Orbital Console</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/perseid-passage"><img src="app/previews/c5ab28b8e4ab7e528b914f82d4075dba660cad7301c7a3de7df549a408df0563.jpg" alt="Perseid Passage preview"><br>Perseid Passage</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/pipe-foundry"><img src="app/previews/d5df270bbd0f9f8a8d58b890d32eb004842ad6c4b5742a3641f2209deb0176b2.jpg" alt="Pipe Foundry preview"><br>Pipe Foundry</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/pipeworks-dream"><img src="app/previews/2cc3cd1e37f068a6541b8b8a6df3f6c2a1d569cc03673d12580056a746443476.jpg" alt="Pipeworks Dream preview"><br>Pipeworks Dream</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/prism-clock"><img src="app/previews/bd7d14673cad3e045fa62b27b78ac4b6030ffdc42e1b4928eb02c40edd6f48d0.jpg" alt="Prism Clock preview"><br>Prism Clock</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/prism-dial"><img src="app/previews/0e2990c3a312d03751ba204df48a7b25db62dfde1a20c173cff1ebfc3929e046.jpg" alt="Prism Dial preview"><br>Prism Dial</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/prismatic-ascent"><img src="app/previews/503637a8d25583398baa34c37b0ca593fe49eb1a4449385e3045ebf2625de19b.jpg" alt="Prismatic Ascent preview"><br>Prismatic Ascent</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/pulse-circuit"><img src="app/previews/d752d5739810907e8d0434f3941070bf2d83adbc902011f827187fe4afd909b6.jpg" alt="Pulse Circuit preview"><br>Pulse Circuit</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/rain-on-glass"><img src="app/previews/bd5ccb65cc099d4fa15add3d00c6984b482fb669302dcd61ad43a2fa7a80dc17.jpg" alt="Rain on Glass preview"><br>Rain on Glass</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/rainforest-cascade"><img src="app/previews/a8e2d0a13f12066103740fa8213f82c2734a2b7f73806ca5f60494d993069cfc.jpg" alt="Rainforest Cascade preview"><br>Rainforest Cascade</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/retro-flight"><img src="app/previews/0f1cc38b01d9c89fafb42e09548388c84cf7201d6a327db8c1a284a425ce05a6.jpg" alt="Retro Flight preview"><br>Retro Flight</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/shark-passage"><img src="app/previews/b290b588a9e4a7b856291a1ed906bdac9cea6f9e3ce72a30d113a64c176fa91a.jpg" alt="Shark Passage preview"><br>Shark Passage</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/signal-rain"><img src="app/previews/ed7b95dbdc1c0c3a4523551b4d6cddce37e924b9a84d0e0a895211447746b7f6.jpg" alt="Signal Rain preview"><br>Signal Rain</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/skyburst-nocturne"><img src="app/previews/64fdc74c5e5d23a9397cc81faaa331404405ccde7e8f01264ee04e91c38daa80.jpg" alt="Skyburst Nocturne preview"><br>Skyburst Nocturne</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/skycast-weather"><img src="app/previews/d0aa7b5dff2d6aed1ca0af47297c491473a36bc7ce25868c065f5e2cddb9eef1.jpg" alt="Skycast Weather preview"><br>Skycast Weather</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/slot-vision"><img src="app/previews/d4c99da3be34c14e061e1968439f9e7c2b1bd6ffa1e00578a29ec423a37a1bab.jpg" alt="Slot Vision preview"><br>Slot Vision</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/Snoozy"><img src="app/previews/012f69b91edf10288491b59ad20df162cb8483a69558c1268c4affec6bc8975f.jpg" alt="Snoozy preview"><br>Snoozy</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/solar-atlas"><img src="app/previews/d3af1ccb4726d83588979176949fdb508e37dbece5cbe2ad13462826d198d263.jpg" alt="Solar Atlas preview"><br>Solar Atlas</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/spectral-silk"><img src="app/previews/8939e7031d9fdb30f96bad71bf91ee2f09abd05a50e4815fa95b3be8ba491e67.jpg" alt="Spectral Silk preview"><br>Spectral Silk</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/split-flap-drift"><img src="app/previews/982f942f0f840c97179a8be9447f316c6c2e87123d456cf65468af4a98921c76.jpg" alt="Split-Flap Drift preview"><br>Split-Flap Drift</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/starfield-drift"><img src="app/previews/7618604ede1568dc621d94a59bf606a248b21fb9cfce8fb92c82abb994aae60c.jpg" alt="Starfield Drift preview"><br>Starfield Drift</a></td>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/thin-film-drift"><img src="app/previews/f6653f3d9aaaba2dc8edcf1350dac3fde811829e782f36afa0f6335485a2e99d.jpg" alt="Thin Film preview"><br>Thin Film</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/twilight-hearth"><img src="app/previews/04a47365101c10630b5dca5723dc54ed4ec957a1f5d07be1ab37dbbafaf394f4.jpg" alt="Twilight Hearth preview"><br>Twilight Hearth</a></td>
    <td align="center" width="33%"><a href="https://github.com/jeremykenedy/vortex-spiral"><img src="app/previews/b5f3f097e1450796f0f893d56fc17b4f7bb2046d17125d6f661ac3eb160b66fd.jpg" alt="Vortex Spiral preview"><br>Vortex Spiral</a></td>
  </tr>
</table>

Fireworks Bay previews adapt [film by yamayamaworld](https://github.com/jeremykenedy/fireworks-bay/blob/v1.0.0/NOTICE) under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).
Jellyfish Tides previews use [footage by FASTILY](https://github.com/jeremykenedy/jellyfish-tides/blob/v1.0.0/NOTICE), adapted under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
<!-- screensavers:end -->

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

[See Home and Settings in 1.192.2](docs/screenshots.md#home-startup), [see the launcher on a physical Fire TV](docs/screenshots.md#home-and-settings) or [browse the navigation tree](docs/navigation.md).

## License

This package is open-sourced software licensed under the [MIT license](LICENSE).
