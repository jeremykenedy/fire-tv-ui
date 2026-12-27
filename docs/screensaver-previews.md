# Screensaver previews

Each screensaver row shows a small sample beside its name. Screenshots captured for the device take priority, followed by bundled samples and the installed app's `android:previewImage` resource. An installed app without any image remains selectable and shows **Preview unavailable**.

The bundled samples cover Koi Pond, Glass Cadence, Cobalt Dust, Enamel Bloom, Fireworks Bay, Jellyfish Tides, Shark Passage, Grand Hearth, Pipe Foundry, Heart Voyage, Crown Orbit, Prism Dial, Solar Atlas, Cloud Passage, Orbital Console, Night Gallery, Lagoon Glass, Ion Vault, Harbor Lights, Ember Bed, Molten Marble, Thin Film, Spectral Silk, Chromatic Plumes, Alloy Tide, Amazon screensaver, Aerial Views, AndroSaver, Aquarium 4K, Aquarium Live, Cloud Drift Clock, Colors, Earthbound Orbit, Firefly Grove, Jellyfish Drift, Neon Corridor, Snoozy, Starfield Drift, Twilight Hearth, Nebula Drift, Vortex Spiral, Signal Rain, Retro Flight, Pipeworks Dream, Aqua Surface Drift, Perseid Passage, Split-Flap Drift, Canopy Drift, Skyburst Nocturne, Pulse Circuit, Rain on Glass, Rainforest Cascade, Blue Meridian, Helios Lightfield, Slot Vision, Hearth Presence, and Skycast Weather. These are examples of the apps' output; the scene or animation can change with the app's configuration.

## Running a preview

The picker distinguishes the sample image from the live preview action. **Preview** opens a reviewed exported preview activity when the installed app provides one. The target must belong to the selected screensaver's package, be enabled and exported, and require no permission missing from Fire TV UI.

**Preview controls** opens the app's own accessible Dream settings or launcher when its full-screen preview is private or missing. Select the app's Preview or Show aquarium button to continue. Aquarium 4K initially shows its settings panel with Show aquarium focused. This extra step is deliberate; opening settings is not counted as a full-screen preview.

Aquarium Live 1.1.0 opens full screen directly. Its bundled sample is a resized frame from the edited [clownfish footage by Horcrux92](https://commons.wikimedia.org/wiki/File:Aquarium_of_Cattolica_-_Clownfishes.webm), licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). See the [source list and edits](https://github.com/jeremykenedy/aquarium-live/blob/v1.1.0/docs/FOOTAGE.md).

**Contour Flow 1.1.0 and later** opens directly with Preview. Version 1.2.0 adds illuminated 3D terrain. The [sample](../art/screenshots/contour-preview-code7-fire-tv-1920.png) comes from its full-screen Preview on a physical Fire TV.

These apps use in-app controls.

| App | Choose inside the app |
| --- | --- |
| AndroSaver | Start Now |
| Aquarium 4K | Show aquarium |
| Aquarium Live before 1.1.0 | Preview |
| Contour Flow 1.0.0, Nebula Drift, Split-Flap Drift | Open full-screen preview |
| Skyburst Nocturne | Preview animation |
| Snoozy | Preview screensaver |

Contour Flow 1.0.0, Nebula Drift and Split-Flap Drift keep their general settings screens separate from their preview launchers. **Configure** opens settings. **Preview controls** opens the reviewed launcher containing its preview button. An app still needs usable configured content: an empty slideshow can open correctly while showing No images found.

Direct app previews and preview controls do not change the system's selected screensaver, enabled state or timers. Fire TV UI checks that the legacy system starter is callable before using it as a fallback, and restores any temporary selection on return or launch failure. Some Fire OS versions do not include that starter. If neither a live preview nor accessible controls exist, the action says Preview unavailable.

## Image sources

The Aquarium 4K sample comes from a [physical Fire OS 8 preview](../art/screenshots/aquarium-4k-reef-code11-fire-tv-1920.png) of version 1.4.0.

Amazon screensaver, AndroSaver and Colors were captured from the connected Fire TV on October 8, 2026. AndroSaver's [full screenshot](../art/screenshots/androsaver-tv-1920.png) shows a colorful visualizer after cycling through its animation modes with the remote. They remain the property of their respective app and content owners.

Aerial Views and Snoozy use clear screenshots maintained in the Fire TV CLI project's `docs/screenshots/screensaver-*.jpg` collection. New captures were also checked after 45 seconds. Aerial Views' hardware video remained absent from ADB screenshots. The existing screenshots show recognizable rendered scenes. All app and video content remains the property of its respective owners.

See [22 updated screensavers](screensaver-upgrades.md) for native Google TV API 34 captures, settings and individual release links. Neon Corridor, Cloud Drift Clock, Twilight Hearth, Nebula Drift, Retro Flight, Perseid Passage and Split-Flap Drift retain their earlier Android TV or Google TV captures. The source images and hashes are listed in `app/previews/sources.json`.

Pipeworks Dream uses an October 22, 2026 capture of its final signed 1.1.0 OpenGL ES renderer running on physical Fire TV AFTDEC012E, Android 11/API 30 at 1920x1080. The independently downloaded release APK is 62,276 bytes with SHA-256 a9642a20efe37fd3b39974d04f59b17eb4940935dbaca60c4b6cbf655eef03d0. The source is [the full television capture](../art/screenshots/pipeworks-fire-tv-preview.png).

[Hearth Presence v1.2.0](screensaver-upgrades.md#hearth-presence) includes a wood fire, gas flames, a linear burner and an outdoor campfire. Adjust the surround and frame width separately.

## Rain on Glass

[Rain on Glass v1.2.0](screensaver-upgrades.md#rain-on-glass) lets you choose the rain type, glass material, background and Gaussian blur. Try drizzle on smoked glass or a storm on frosted glass.

## Koi Pond

With [Koi Pond 1.4.0](https://github.com/jeremykenedy/koi-pond/releases/tag/v1.4.0), choose **Configure > Ripples** to adjust [the wake behind each fish](screenshots.md#koi-pond-wakes). **Gentle** and **Strong** respond to how fast, how deep and in which direction the koi swim. **Off** keeps wakes off. Upgrading preserves your choice.

In version 1.3.0 or later, choose **Preview** and move the feeding spot with the D-pad. With Ripples enabled, rings show where it moved. Press Select to [call the koi](screenshots.md#feeding-koi). A new preview starts in the center. Back closes the preview. This leaves the active screensaver and automatic feeding schedule unchanged.

The sample below shows the original pond. To see all six scenes in motion on your TV, open [Configure](screenshots.md#koi-pond-live-looks) with Koi Pond 1.1.0 or later installed. Version 1.2.0 can also [follow weather from an Hourly Forecast widget](screenshots.md#koi-pond-weather).

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Koi Pond](../art/screenshots/koi-pond-firetv-code1-api30.png) | Watch individual koi swim below lotus flowers and send ripples across the pond. | AFTDEC012E API 30 |

## Glass Cadence

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Glass Cadence](../art/screenshots/glass-cadence-firetv-code1-api30.png) | Watch waves roll across a skyline of luminous glass. | AFTDEC012E API 30 |

## Cobalt Dust

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Cobalt Dust](../art/screenshots/cobalt-dust-firetv-code1-api30.png) | Follow drifting flares through layers of soft light. | AFTDEC012E API 30 |

## Enamel Bloom

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Enamel Bloom](../art/screenshots/enamel-bloom-firetv-code1-api30.png) | Watch layers of lacquer curl around fine seams of gold. | AFTDEC012E API 30 |

## Fireworks Bay

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Fireworks Bay](../art/screenshots/fireworks-bay-firetv-code1-api30.png) | Watch fireworks above a dark bay with moving reflections. | AFTDEC012E API 30 |

## Jellyfish Tides

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Jellyfish Tides](../art/screenshots/jellyfish-tides-firetv-code1-api30.png) | Watch jellyfish drift in midnight, lagoon or daylight water. | AFTDEC012E API 30 |

## Shark Passage

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Shark Passage](../art/screenshots/shark-passage-v1.1.0-google-tv-api34-preview.png) | Choose a great white, whale shark, hammerhead or reef scene and adjust the camera framing. | Google TV API 34 |

## Grand Hearth

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Grand Hearth](../art/screenshots/grand-hearth-v1.1.0-google-tv-api34-preview.png) | Set the fire in a carved hearth, a modern room or beside a mountain lake. | Google TV API 34 |

## Pipe Foundry

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Pipe Foundry](../art/screenshots/pipe-foundry-firetv-code1-api30.png) | Watch polished pipes wind through a three-dimensional lattice. | AFTDEC012E API 30 |

## Heart Voyage

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Heart Voyage](../art/screenshots/heart-voyage-firetv-code1-api30.png) | Fly through illuminated glass hearts and streams of drifting sparks. | AFTDEC012E API 30 |

## Crown Orbit and Prism Dial

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Crown Orbit](../art/screenshots/crown-orbit-firetv-code1-api30.png) | A floating mechanical watch with a live date and moving hands. | AFTDEC012E API 30 |
| [Prism Dial](../art/screenshots/prism-dial-firetv-code1-api28.png) | A curved digital watch with live time and a moving seconds light. | AFTALMO API 28 |

## Solar Atlas and Cloud Passage

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Solar Atlas](../art/screenshots/solar-atlas-firetv-code1-api30.png) | Follow sunlight and city lights across a world map with drifting clouds. | AFTDEC012E API 30 |
| [Cloud Passage](../art/screenshots/cloud-passage-firetv-code1-api28.png) | Fly through sunlit clouds with moving shadows and passing mist. | AFTALMO API 28 |

## Orbital Console and Night Gallery

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Orbital Console](../art/screenshots/orbital-console-v1.1.0-google-tv-api34-preview.png) | Watch the stars through a spacecraft cockpit with working instruments. | Google TV API 34 |
| [Night Gallery](../art/screenshots/night-gallery-firetv-code1-api28.png) | Travel through a rotating collection of animated night scenes. | AFTALMO API 28 |

## Water, metal and fire

Select a name to see the full preview frame.

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Lagoon Glass](../art/screenshots/lagoon-glass-firetv-code1-api30.png) | Sunlight dances across blue mosaic tiles beneath moving water. | AFTDEC012E API 30 |
| [Ion Vault](../art/screenshots/ion-vault-v1.1.0-google-tv-api34-preview.png) | Travel through a round, square or octagonal tunnel with adjustable metal finishes and reflections. | Google TV API 34 |
| [Harbor Lights](../art/screenshots/harbor-lights-firetv-code1-api30.png) | Out-of-focus city lights shimmer across the water. | AFTDEC012E API 30 |
| [Ember Bed](../art/screenshots/ember-bed-firetv-code1-api30.png) | Hot embers glow under dancing flames and drifting sparks. | AFTDEC012E API 30 |

## Four new scenes

Each thumbnail uses the full frame from the signed 1.0.0 app. Select a name for the original Fire TV capture.

| Screensaver | Motion | Preview device |
| --- | --- | --- |
| [Molten Marble](../art/screenshots/molten-marble-firetv-code1-api30.png) | Moving pigment carries gold veins through the stone. | AFTDEC012E API 30 |
| [Thin Film](../art/screenshots/thin-film-drift-firetv-code1-api28.png) | Light breaks into moving bands on floating soap films. | AFTALMO API 28 |
| [Spectral Silk](../art/screenshots/spectral-silk-firetv-code1-api30.png) | Bands of light flow along a twisting weave. | AFTDEC012E API 30 |
| [Chromatic Plumes](../art/screenshots/chromatic-plumes-firetv-code1-api30.png) | Two streams of dye curl into one another. | AFTDEC012E API 30 |

## Alloy Tide

The Alloy Tide thumbnail comes from a [Fire TV capture of Metal mode](../art/screenshots/alloy-tide-metal-code1-api30.png). The TV displayed the 1600x900 render at 1920x1080. The thumbnail keeps the full frame at 384x216.

[Slot Vision v1.2.1](screensaver-upgrades.md#slot-vision) shows the updated lounge. Choose the cabinet finish, reel speed, lighting, camera and outcome mix.

[Rainforest Cascade v1.2.0](screensaver-upgrades.md#rainforest-cascade) lets you change the waterfall formation, width and whitewater.

`app/previews/index.json` maps each fully qualified dream service to its image. Filenames use SHA-256 of the complete component name so different dream services in the same app have separate samples.

## Capture another installed screensaver

The capture helper supports Android 11 / API 30 Fire TVs and requires ImageMagick on the computer. Open the picker once before copying a device preview so its app directory exists.

```bash
python3 scripts/capture_previews.py \
  --serial YOUR_TV_IP:5555 \
  --component com.example.screensaver/.DreamService \
  --delay 45 \
  --output /tmp/screensaver-previews \
  --device-copy
```

The command briefly selects and starts the dream, captures a 384x216 sample, and restores the TV's original screensaver selection and On/Off setting. Inspect the image before adding it to the package: hardware video surfaces can be missing from ADB screenshots even when the dream is running. Some visualizers also stay faint without audio. Use the app's supported controls to choose a visibly rendered mode and inspect it at thumbnail size. Restore any app preferences changed for the capture. Reopen the picker to load a newly copied image.

For a bundled image, omit `--output` and `--device-copy`, then rebuild the APK. New samples are stored in `app/previews/` along with the component index.

## Hearth release catalog verification

The isolated integration candidate 1.3.0/code 34, SHA-256 e65025fc2199fc3a1107ea0b2bc662401582cca78e184d83e1c83499fc43ffc8, was exercised on Google TV API 34 at 1920x1080. From the installed-screensaver picker, the D-pad focused Install screensavers before Select opened the actual catalog. The final Hearth Presence row showed Installed and measured app files, with unavailable data/cache statistics labelled honestly. The destructive uninstall action was not activated. Back returned to the picker; Home and app stop completed with all five secure selection/enable/timer values unchanged. The [native catalog capture](../art/screenshots/install-hearth-catalog-api34-1920.png) was opened and viewed. This is an emulator route check, not physical launcher or unified UI release acceptance. The original checkout's concurrent launcher changes remain separate.

## Prism Clock published preview

Prism Clock uses the [unretouched physical clock-On capture](../art/screenshots/prism-clock-clock-visible-fire-tv-api28.png) of public 1.1.0/code 4 on Fire TV AFTALMO/API 28 at 1920x1080. Its verified APK is 127,947 bytes, SHA-256 6d1a3204ca648033c3c0c1d68adcceb29e90ed1ff61ec24b7f65e1326b7621e8. The twelve-row provider retains the original eleven choices and adds Show clock (`show_clock`, boolean/default true/randomAllowed false). Turning it Off hides clock, date and seconds without discarding their choices; randomize-all cannot turn them back on. The renderer remains the original accepted surface, with API 28 default 17-18 presents/s and no GPU-upgrade claim. Native final 4 Preview/controls and preservation are separate from equivalent code 2 natural-idle evidence. The bundled native thumbnail is a plain resize; tagged Apache 2.0 NOTICE and license are included in offline Preview media credits.

## Cloud Drift Clock 2.0

The Cloud Drift Clock preview now comes from its final physical Fire TV API 28 capture of the real sunset flight, with the clock off. The 384x216 thumbnail is resized from the unretouched [native capture](../art/screenshots/cloud-flight-fire-tv-api28-1920.png). The filmed scene is by anotherview under CC BY 3.0; its attribution and complete license are bundled in **Advanced > Preview media credits**.

The catalog pins the published 2.0.0/code5 APK, 40,297,575 bytes, SHA-256 `abb8fdf3abdd1c94b95106b6bd0cbdf85822ccffd4caec9cdbd6dcb99919fae8`. The package, signer and CloudDreamService remain unchanged. Screensaver settings opens the app's native settings activity, which exposes seven effective controls for playback and the optional clock. The old palette and density values remain stored but are inactive and are not offered as visual effects. Updating the catalog does not change the selected screensaver or its configuration.

## Blue Meridian

[Blue Meridian v1.1.0](screensaver-upgrades.md#blue-meridian) uses archival daytime, cloud and night-light imagery. Credits are available offline.

## Skycast Weather

The bundled image is the published 1.0.0/code 4 [clouds-only physical API 28 Dream capture](../art/screenshots/skycast-weather-clouds-only-fire-tv-api28-1920.png), resized only to 384x216. The silent sunset flight is by anotherview under CC BY 3.0; the full notice and license are available in the offline Preview media credits. The edited ambient loop does not depict the configured city or current conditions.

Skycast Weather offers units, one/three/five/seven days, motion speed and Show weather, plus explicit city setup in its native Settings. Show weather Off removes all scene text and stops scene weather requests. No owner location or forecast is bundled into Fire TV UI. Weather/geocoding provider terms remain separate from the app's code license.


## Nibbles HD

[Nibbles HD v1.1.0](screensaver-upgrades.md#nibbles-hd) has 12 stages. Choose a starting board, campaign, shuffle or a single stage. The original license and notice remain in Preview media credits.

## Lumen Breaker

[Lumen Breaker v1.1.0](screensaver-upgrades.md#lumen-breaker) has 24 stages, power-ups and up to eight starting balls. Set the level time limit or turn it off.

## Updating the README grid

After changing the catalog or screenshots, run `python3 scripts/screensaver_grid.py` from the repository root and commit the updated README and gallery.

Jellyfish Tides previews use [footage by FASTILY](https://github.com/jeremykenedy/jellyfish-tides/blob/v1.0.0/NOTICE), adapted under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).

Fireworks Bay previews adapt [film by yamayamaworld](https://github.com/jeremykenedy/fireworks-bay/blob/v1.0.0/NOTICE) under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).

Facet Foundry and Prismatic Ascent previews come from their published 1.0.0 native apps on Google TV API 34. Their [scene variants and settings](screensaver-upgrades.md#facet-foundry) are included in the native gallery. Original captures and signing details are recorded in `app/previews/sources.json`.
