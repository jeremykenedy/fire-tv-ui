# Build and source layout

Fire TV UI 1.173.0 (code 317) uses the launcher in `vendor/launcher-base.apk`, the changes in `scripts/patch_launcher.py` and the Java code and resources in `app/`. The version, package and checksums are in `build.json`.

## Build requirements

Install Python 3.10 or newer, JDK 21, Android SDK platform 36 and build-tools 36.0.0. Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` to the SDK. The default on macOS is `~/Library/Android/sdk`.

```sh
sdkmanager 'platforms;android-36' 'build-tools;36.0.0'
python3 scripts/build.py --unsigned
bash scripts/test.sh
```

The build downloads [QR Code generator 1.8.0](https://central.sonatype.com/artifact/io.nayuki/qrcodegen/1.8.0) from Maven Central into `.cache/` and verifies its SHA-256 against `build.json`. The APK includes the [MIT license](../vendor/qrcodegen-LICENSE.txt).

The build packages the release summaries and change sections from stable files in `docs/releases` after 1.162.0 through the configured version. Include the current release notes before building.

The build checks the base APK and Apktool hashes, applies the launcher changes and compiles the Java sources. It writes an unsigned APK, an icon ZIP and their checksums to `dist/`. Use the [signed release](https://github.com/jeremykenedy/fire-tv-ui/releases/tag/v1.173.0) for installation.

## Signing

Running `python3 scripts/build.py` without `--unsigned` signs the APK. Set `FIRE_TV_UI_KEYSTORE`, `FIRE_TV_UI_PASSWORD_FILE` and `FIRE_TV_UI_KEY_ALIAS` to use an existing key. If the default key is missing and no keystore is specified, the script generates a local key. An update must use the same certificate as the installed app. Keep keys and passwords outside the repository.

## Reproduce a published build

For 1.173.0, use the [tagged source](https://github.com/jeremykenedy/fire-tv-ui/tree/v1.173.0) and the build commands above. The historical maintenance recipes cover versions through 1.25.2.

### Historical maintenance builds

Use a checkout with full Git history and a new output directory. The maintenance recipe verifies the pinned source tree, builds the unsigned APK, runs checks and records hashes in `build-provenance.json`.

```sh
python3 maintenance/build_repair.py --version 1.25.2 --output-dir /tmp/fire-tv-ui-1.25.2
```

## Attribution

Fire TV UI modifies the supplied AT4K launcher 1.2 using Apktool and Smali adapters. The original Gradle, Kotlin and Compose sources were not supplied. The [MIT license](../LICENSE) covers applicable original work. Third-party components retain their own terms. See the [icon notices](../icons/NOTICE.txt).
