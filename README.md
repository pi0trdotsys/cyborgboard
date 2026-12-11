<p align="center"><img src="docs/images/icon.png" alt="CyborgBoard icon" width="160"></p>

# CyborgBoard

[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/pi0trdotsys/cyborgboard)](https://scorecard.dev/viewer/?uri=github.com/pi0trdotsys/cyborgboard)

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

> **Type like a machine.** A graphite-and-orange Android keyboard with the feel of a mechanical one:
> glide typing, a real Polish dictionary and autocorrect, a Programmer layout for Termux, and keypress sounds you can hear.

CyborgBoard is a fork of [FlorisBoard](https://github.com/florisboard/florisboard) **v0.5.0-rc02** (Apache-2.0).
Gboard cannot be skinned this deeply (key colours, glide-trail colour and keypress sounds are not
user-configurable there), so this project ships a complete keyboard instead. Brand guide: [docs/BRAND.md](docs/BRAND.md).

## At a glance

- **33 themes** (29 dark, 4 light), 4 of them with a picture background. Pick one on the **Quick settings** screen.
- **10 mechanical sound packs** (blue, brown and red switches, Topre, typewriter, terminal, sci-fi, bubbles, 8-bit,
  Cyborg) plus separate sounds for glide and autocorrection, all synthesised from scratch.
- **Polish first**: `pl-PL` layout, ą ć ę ł ń ó ś ź ż on long press, a dictionary of about 88,000 words, diacritic and
  typo autocorrect (`dziekuje` becomes `dziękuję`), learning from what you type, next-word suggestions.
- **Glide typing** (slide to type) with an orange glide trail, working for Polish words.
- **Programmer layout**: Esc, Tab, one-shot Ctrl and Alt, arrows, and a **Cmd** key with editable Termux command snippets.
- **Quick settings**: theme, glide, suggestions, capital letters, number row, sounds and vibration in one place.
- Everything else from FlorisBoard: clipboard, emoji, one-handed mode, resizing, theme editor.

## Screenshots

Everything here is a **real screenshot from a phone** (Poco, release 0.5.3), cropped to the keyboard, except the
two pictures marked as mockups at the end.

| Programmer layout (Matrix theme) | Ctrl held (one-shot, the key lights up) |
|---|---|
| ![Programmer layout](docs/images/device/programmer-layout.png) | ![Ctrl held](docs/images/device/ctrl-held.png) |

| Termux command panel (Cmd key) | Symbols layer (?123) |
|---|---|
| ![Termux commands](docs/images/device/termux-commands.png) | ![Symbols](docs/images/device/symbols.png) |

### Themes

| ![Cyborg Minimal](docs/images/themes/cyborg-minimal.png) | ![Retro (round keys)](docs/images/themes/retro-round-keys.png) | ![Matrix + background](docs/images/themes/matrix-green-phosphor-background.png) |
|---|---|---|
| **Cyborg Minimal** | **Retro (round keys)** | **Matrix + background** |
| ![Amber terminal](docs/images/themes/amber-terminal.png) | ![Synthwave](docs/images/themes/synthwave.png) | ![Synthwave + background](docs/images/themes/synthwave-background.png) |
| **Amber terminal** | **Synthwave** | **Synthwave + background** |
| ![Cyberpunk neon](docs/images/themes/cyberpunk-neon.png) | ![Blueprint](docs/images/themes/blueprint.png) | ![Dracula](docs/images/themes/dracula.png) |
| **Cyberpunk neon** | **Blueprint** | **Dracula** |
| ![Keycaps 8008](docs/images/themes/keycaps-8008.png) | ![Keycaps Olivia](docs/images/themes/keycaps-olivia.png) | ![Paper (light)](docs/images/themes/paper-light.png) |
| **Keycaps 8008** | **Keycaps Olivia** | **Paper (light)** |
| ![Commodore 64](docs/images/themes/commodore-64.png) | ![Windows 95](docs/images/themes/windows-95.png) | ![Tokyo Night](docs/images/themes/tokyo-night.png) |
| **Commodore 64** | **Windows 95** | **Tokyo Night** |

All 33 themes and 10 sound packs are listed in [docs/CONTENT.md](docs/CONTENT.md).

### Mockups

Design mockups drawn from the real theme colours (not screenshots): glide typing and the palette.

| Glide typing (mockup) | Palette and sounds (mockup) |
|---|---|
| ![Glide typing mockup](docs/images/glide-typing.png) | ![Palette and sounds](docs/images/palette-and-sounds.png) |

## Under the hood

- **Themes** "Cyborg Minimal" and its borderless variant: dark, almost opaque keys, medium-weight
  letters, pill-shaped Space and Enter, orange pressed state, accents and **glide trail**.
  Pick one in the keyboard's theme settings.
- **Icon and branding**: adaptive keycap launcher icon (orange keycap with a `>_` prompt, with a monochrome
  variant), app named *CyborgBoard* (see [docs/BRAND.md](docs/BRAND.md)).
- **Mechanical typing sounds**: four synthesised samples (key, space, enter, backspace) in
  `app/src/main/res/raw/cyb_*.wav`, played through `SoundPool` with a small random pitch variation.
  Enable them in the keyboard's input feedback settings.
- **Programmer layout and Termux panel**: Esc / Tab / Ctrl / Alt / arrows above QWERTY, and a **Cmd** key with command
  snippets you can edit (see 0.5.1 and 0.5.2 above).
- **Polish dictionary and default layout** (see above).
- Everything else (glide typing, clipboard, emoji, one-handed mode, resizing, ...) comes from FlorisBoard.

Theme files: `app/src/main/assets/ime/theme/org.florisboard.themes/stylesheets/` (the Cyborg ones are `floris_cyborg_minimal*.json`).

## Install

1. Download `CyborgBoard-<version>.apk` from the [latest release](https://github.com/pi0trdotsys/cyborgboard/releases/latest), or build it (below).
2. Copy it to your phone, open it and allow installation from this source.
3. Enable the keyboard in Android settings, then pick a theme (for example **Cyborg Minimal**) in its settings. The release uses the same application id as earlier versions, so it installs as an update.

The release APK is minified and signed with a debug key (it is not suitable for Google Play). It uses the
application id `dev.patrickgold.florisboard`, so it replaces a regular FlorisBoard install; a plain
`assembleDebug` build uses `dev.patrickgold.florisboard.debug` and installs next to it.

## Build

Requirements: JDK 21, Android SDK, NDK and CMake as required by the project, and Rust with the
`aarch64-linux-android` target. **Linux / WSL is the easiest route**; on Windows the Rust build needs
Visual Studio Build Tools (`link.exe`). Keep the path short (Windows has a 260-character limit).

```bash
echo "sdk.dir=$HOME/android-sdk" > local.properties
./gradlew assembleBenchmark      # the same minified APK that is attached to releases
# APK: app/build/outputs/apk/benchmark/
./gradlew :app:testDebugUnitTest # unit tests (also run by CI)
```

GitHub Actions (`.github/workflows/android.yml`) runs the unit tests and builds the APK on every push and pull request.

## Status

Tested by hand on one physical phone (Android 15, arm64): typo correction and undo, glide typing, the Programmer
layout (Esc, Tab, Ctrl, Alt, arrows) and the Termux command panel. Fifteen themes were also opened and photographed on the device (the gallery above). Not checked on a device: the sounds by ear
(they are synthesised and may need tuning) and the other themes. There is no grammar model; correction
uses the dictionary, keyboard-neighbour typos and what you teach it. arm64-v8a only.

## Credits and licence

Based on [FlorisBoard](https://github.com/florisboard/florisboard) by Patrick Goldinger and
contributors, licensed under Apache-2.0 (see [LICENSE](LICENSE)). The original README is kept in
[docs/UPSTREAM-README.md](docs/UPSTREAM-README.md). Polish word list: NKJP One-Million Subcorpus 1.2 (NKJP Consortium), CC BY 4.0, see `app/src/main/assets/ime/dict/README-pl.md`. This project is not affiliated with FlorisBoard or Google.

## Changelog

### What is new in 0.5.3 (rebrand)

- **New identity**: the robot is gone. The launcher icon is now an orange keycap with a terminal prompt (`>_`) on a
  graphite background, with a monochrome layer for Android 13 themed icons.
- **Removed** the "Cyborg (robot)" themes and their background picture. The *Cyborg Minimal* themes stay; the
  default theme is still *Retro (round keys)*.
- **Brand guide** in [docs/BRAND.md](docs/BRAND.md): name, tagline, pitch, palette and wording.
  Assets are generated by `utils/gen_brand_assets.py`.

### What is new in 0.5.2

- **Termux command panel**: the Programmer layout has a **Cmd** key that opens a panel of command snippets
  (`ls -la`, `pkg install`, `git status`, ...). Tap one to type it.
- **Your own commands**: edit the list in the new **Termux commands** screen (one command per line, up to 20, paste
  from the clipboard, restore defaults), or press **+** on the panel to save the text on your clipboard as a command.

### What is new in 0.5.1

- **Programmer layout works**: Ctrl and Alt are one-shot modifiers (the key lights up until the next key; works with
  letters, digits and arrows, e.g. Ctrl+A), Esc and Tab send real key events, and the number hints no longer
  overlap the developer row.
- **Undoing an autocorrection now works**: Backspace right after an autocorrection restores the word you typed and
  teaches it as intended.

### What is new in 0.5.0

- **Typo correction**, not only missing diacritics: keyboard-neighbour slips, swapped and doubled letters (`ppozdrawiam` becomes `pozdrawiam`, `dobrzee` becomes `dobrze`). It applies a fix on space only when it is clearly the best match; otherwise the word stays and the suggestion bar offers options.
- **Learning**: words you type often are remembered; undoing an autocorrection with one Backspace teaches the original word. Nothing is learned or corrected in password, e-mail and URL fields or in incognito.
- **Next-word suggestions** (a built-in phrase list plus your own history) and a ranking boost for glide words that fit the previous word.
- **Quick settings** screen at the top of the menu: theme picker with previews, glide, suggestions, capital letters, number row, sounds and vibration.
- **7 more themes** (Tokyo Night, Catppuccin, Monokai, Rose Pine, Windows 95, Commodore 64, Hot dog stand) and 4 variants with a picture background (Matrix, Blueprint, Synthwave, circuit board).
- **Sounds**: listen to a sound pack in settings; separate sounds for finishing a glide and for an applied autocorrection.
- **Programmer layout**: an Esc / Tab / Ctrl / Alt / arrows row above QWERTY, symbols on long press.
- **CI**: GitHub Actions builds the APK and runs the unit tests.

### What was new in 0.4.0

- **Glide typing fix for Polish**: `ł` had no key mapping in the gesture engine, so words such as "właśnie" were mismatched. Fixed.
- **Bigger Polish dictionary** (about 88,000 words, CC BY-SA 4.0 part, see `app/src/main/assets/ime/dict/README-pl.md`).
- **Smarter autocorrect**: picks the clearly dominant diacritic form (`dziekuje` to `dziękuję`, `bede` to `będę`, `chce` to `chcę`) and still leaves ambiguous words (`zle`) and short real words (`ze`, `te`) alone.
- **10 sound packs** synthesised from scratch (blue/brown/red switches, Topre, typewriter, retro terminal, sci-fi, bubbles, 8-bit, Cyborg). Choose one in the input feedback settings.
- **13 new themes**: Matrix, Amber terminal, Synthwave, Cyberpunk neon, Blueprint, Handheld green, Dracula, Nord, Gruvbox, Solarized, Keycaps 8008, Keycaps Olivia, Paper (light).

### What was new in 0.3.0

- **Polish autocorrect**: pressing space fixes a word typed without Polish letters when exactly one dictionary word matches (`zrobic` becomes `zrobić`). Ambiguous words (`zle`, `zeby`), real words, capitals, URLs and incognito are left alone.
- **Polish letters on long press**: on the Polish keyboard, holding a letter types ą ć ę ł ń ó ś ź ż immediately, with no popup. It can be switched off in the keyboard settings.
- **Retro (round keys)** theme, now the default: flat warm-charcoal background, fully round keys, amber accents.
- A cleaner Polish dictionary (30,000 words from NKJP, CC BY 4.0) replaces the OpenSubtitles list.

### What was new in 0.2.0

- **Rebased on FlorisBoard 0.5.0-rc02.** The previous releases (0.1.x) were built on the 0.6 development branch,
  which has **no glide typing at all**. The earlier README claimed otherwise, and that was wrong. This base has the
  working glide-typing engine.
- **Polish by default**: Polish (`pl-PL`) QWERTY layout with ą ć ę ł ń ó ś ź ż in the long-press popups, and a
  bundled Polish dictionary (30,000 words, NKJP, CC BY 4.0). It drives word suggestions and glide-typing word matching. English still works.
- **Minimalist themes**: *Cyborg Minimal* and *Cyborg Minimal (borderless)* use the same grey/orange palette and
  orange glide trail on a flat dark background.
- The version code is higher than 0.1.3, so it installs as an update.
