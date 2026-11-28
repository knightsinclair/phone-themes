# Phone Themes

An Android app that bundles Josie's own artwork:

- **Icon pack**: 63 icons in 5 colourways. Works with launchers that support icon packs (Nothing launcher, Nova, Lawnchair, Niagara, Smart Launcher…). Common apps get an icon automatically; the rest can be themed with the in-app *pin shortcut* tool.
- **Wallpapers**: home-screen, lock-screen and illustrated sets, set to home, lock or both in one tap.
- **Widgets**: 10 designs in 5 colourways as resizable home-screen picture widgets.

## Install

Every push builds the APK on GitHub Actions (Actions tab → latest run → *PhoneThemes-apk*). Builds on `main` are also published as the **latest** release, so you can download `PhoneThemes.apk` straight from your phone and open it to install (allow "install unknown apps" for your browser when asked).

## Updating the artwork

The original PNGs aren't stored in the repo. To regenerate the WebP files:

```
python3 tools/convert_assets.py "/path/to/Phone theme"
```

To change which icon an app gets, edit `MAPPING` in `tools/iconpack_map.py` and run `python3 tools/iconpack_map.py`.

## Build locally

Android SDK 35, JDK 17+: `./gradlew assembleRelease`
