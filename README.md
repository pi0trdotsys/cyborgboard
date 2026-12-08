<p align="center"><img src="docs/images/icon.png" alt="CyborgBoard icon" width="160"></p>

# CyborgBoard

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

A grey-and-orange, mechanical / cyborg-style Android keyboard, built as a fork of
[FlorisBoard](https://github.com/florisboard/florisboard) (Apache-2.0).

Gboard cannot be skinned this deeply (key colours, glide-trail colour and keypress sounds are not
user-configurable there), so this project ships a complete keyboard instead.

> **Images below are design mockups**, rendered from the theme's real colour values. They are not
> screenshots from a device.

| Keyboard | Glide typing (slide to type) |
|---|---|
| ![Keyboard mockup](docs/images/keyboard.png) | ![Glide typing mockup](docs/images/glide-typing.png) |

![Robot background artwork](docs/images/robot-background.png)

![Palette and sounds](docs/images/palette-and-sounds.png)

## What is added on top of FlorisBoard

- **Theme "Cyborg (grey-orange)"** and a borderless variant: dark, almost opaque keys (94 %) with hairline borders, medium-weight 24 sp letters,
  pill-shaped Space and Enter keys, orange pressed state and accents, orange **glide trail**
  (`glide-trail` rule) and drag marker.
- **Icon and branding**: adaptive launcher icon (robot head whose mouth is a row of keycaps, with a themed/monochrome
  variant), app renamed to *CyborgBoard*.
- **Better defaults**: the Cyborg theme is the default (day and night), glide typing is on by default, the highlighted
  character in the long-press popup now has a dark glyph on orange.
- **Readability first**: the robot is dimmed and only shows around and between the keys. Worst-case contrast,
  computed against the brightest pixel of the background: letters 16.8:1, hints 12.4:1, suggestions 18.1:1,
  pressed key 8.2:1, key preview popup 16.5:1, Enter 7.3:1 (WCAG AAA needs 7:1).
- **Robot background**: a drawn cyborg robot with a glowing eye sits behind the keys
  (`images/cyborg_robot.jpg`, applied through the theme's `window` `background-image`).
  Built-in themes could not use images before; `FlorisAssetResolver.kt` now copies bundled assets to the cache.
  Files: `app/src/main/assets/extensions/org.florisboard.themes/stylesheets/floris_cyborg*.json`.
- **Mechanical typing sounds**: four synthesised samples (key, space, enter, backspace) in
  `app/src/main/res/raw/cyb_*.wav`, played through `SoundPool` with a small random pitch variation.
  Change: `AndroidInteractionController.kt`. Enable them in *Settings → Input feedback → Enable audio feedback*.
- Everything else (glide typing, suggestions, Polish layout, clipboard, emoji, …) comes from FlorisBoard.

Optional: `docs/images/background.png` is a separate metal-panel / circuit background (1080×750) for Gboard's
*My theme → image* feature. The raw robot artwork is in `docs/images/robot-background.png`.

## Install

1. Build the APK (below) or take it from a release if one is published.
2. Copy it to your phone, open it and allow installation from this source.
3. Enable the keyboard in Android settings, then choose the **Cyborg** theme in its settings.

The debug build uses the application id `dev.patrickgold.florisboard.debug`, so it installs next to a
regular FlorisBoard. It is signed with a debug key and is not suitable for Google Play.

## Build

Requirements: JDK 17+, Android SDK (platform 37, NDK 29.0.14206865, CMake 4.1.2) and Rust with the
`aarch64-linux-android` target. **Linux / WSL is the easiest route**; on Windows the Rust build needs
Visual Studio Build Tools (`link.exe`). Keep the path short (Windows has a 260-character limit).

```bash
echo "sdk.dir=$HOME/android-sdk" > local.properties
./gradlew assembleDebug -Pandroid.injected.build.abi=arm64-v8a
# APK: app/build/intermediates/apk/debug/app-debug.apk
```

## Status

Built successfully, **not yet tested on a physical device**. The sounds are synthesised and may need
tuning by ear. arm64-v8a only unless you build without the ABI filter.

## Credits and licence

Based on [FlorisBoard](https://github.com/florisboard/florisboard) by Patrick Goldinger and
contributors, licensed under Apache-2.0 (see [LICENSE](LICENSE)). The original README is kept in
[docs/UPSTREAM-README.md](docs/UPSTREAM-README.md). This project is not affiliated with FlorisBoard or Google.
