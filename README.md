<p align="center"><img src="docs/images/icon.png" alt="CyborgBoard icon" width="160"></p>

# CyborgBoard

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

A grey-and-orange, mechanical / cyborg-style Android keyboard, built as a fork of
[FlorisBoard](https://github.com/florisboard/florisboard) **v0.5.0-rc02** (Apache-2.0).

Gboard cannot be skinned this deeply (key colours, glide-trail colour and keypress sounds are not
user-configurable there), so this project ships a complete keyboard instead.

> **Images below are design mockups**, rendered from the theme's real colour values. They are not
> screenshots from a device.

| Keyboard | Glide typing (slide to type) |
|---|---|
| ![Keyboard mockup](docs/images/keyboard.png) | ![Glide typing mockup](docs/images/glide-typing.png) |

![Palette and sounds](docs/images/palette-and-sounds.png)

## What is new in 0.5.2

- **Termux command panel**: the Programmer layout has a **Cmd** key that opens a panel of command snippets
  (`ls -la`, `pkg install`, `git status`, ...). Tap one to type it.
- **Your own commands**: edit the list in the new **Termux commands** screen (one command per line, up to 20, paste
  from the clipboard, restore defaults), or press **+** on the panel to save the text on your clipboard as a command.

## What is new in 0.5.1

- **Programmer layout works**: Ctrl and Alt are one-shot modifiers (the key lights up until the next key; works with
  letters, digits and arrows, e.g. Ctrl+A), Esc and Tab send real key events, and the number hints no longer
  overlap the developer row.
- **Undoing an autocorrection now works**: Backspace right after an autocorrection restores the word you typed and
  teaches it as intended.

## What is new in 0.5.0

- **Typo correction**, not only missing diacritics: keyboard-neighbour slips, swapped and doubled letters (`ppozdrawiam` becomes `pozdrawiam`, `dobrzee` becomes `dobrze`). It applies a fix on space only when it is clearly the best match; otherwise the word stays and the suggestion bar offers options.
- **Learning**: words you type often are remembered; undoing an autocorrection with one Backspace teaches the original word. Nothing is learned or corrected in password, e-mail and URL fields or in incognito.
- **Next-word suggestions** (a built-in phrase list plus your own history) and a ranking boost for glide words that fit the previous word.
- **Quick settings** screen at the top of the menu: theme picker with previews, glide, suggestions, capital letters, number row, sounds and vibration.
- **7 more themes** (Tokyo Night, Catppuccin, Monokai, Rose Pine, Windows 95, Commodore 64, Hot dog stand) and 4 variants with a picture background (Matrix, Blueprint, Synthwave, circuit board).
- **Sounds**: listen to a sound pack in settings; separate sounds for finishing a glide and for an applied autocorrection.
- **Programmer layout**: an Esc / Tab / Ctrl / Alt / arrows row above QWERTY, symbols on long press.
- **CI**: GitHub Actions builds the APK and runs the unit tests.

## What was new in 0.4.0

- **Glide typing fix for Polish**: `ł` had no key mapping in the gesture engine, so words such as "właśnie" were mismatched. Fixed.
- **Bigger Polish dictionary** (about 88,000 words, CC BY-SA 4.0 part, see `app/src/main/assets/ime/dict/README-pl.md`).
- **Smarter autocorrect**: picks the clearly dominant diacritic form (`dziekuje` to `dziękuję`, `bede` to `będę`, `chce` to `chcę`) and still leaves ambiguous words (`zle`) and short real words (`ze`, `te`) alone.
- **10 sound packs** synthesised from scratch (blue/brown/red switches, Topre, typewriter, retro terminal, sci-fi, bubbles, 8-bit, Cyborg). Choose one in the input feedback settings.
- **13 new themes**: Matrix, Amber terminal, Synthwave, Cyberpunk neon, Blueprint, Handheld green, Dracula, Nord, Gruvbox, Solarized, Keycaps 8008, Keycaps Olivia, Paper (light).

## What was new in 0.3.0

- **Polish autocorrect**: pressing space fixes a word typed without Polish letters when exactly one dictionary word matches (`zrobic` becomes `zrobić`). Ambiguous words (`zle`, `zeby`), real words, capitals, URLs and incognito are left alone.
- **Polish letters on long press**: on the Polish keyboard, holding a letter types ą ć ę ł ń ó ś ź ż immediately, with no popup. It can be switched off in the keyboard settings.
- **Retro (round keys)** theme, now the default: flat warm-charcoal background, fully round keys, amber accents.
- A cleaner Polish dictionary (30,000 words from NKJP, CC BY 4.0) replaces the OpenSubtitles list.

## What was new in 0.2.0

- **Rebased on FlorisBoard 0.5.0-rc02.** The previous releases (0.1.x) were built on the 0.6 development branch,
  which has **no glide typing at all**. The earlier README claimed otherwise, and that was wrong. This base has the
  working glide-typing engine.
- **Polish by default**: Polish (`pl-PL`) QWERTY layout with ą ć ę ł ń ó ś ź ż in the long-press popups, and a
  bundled Polish dictionary (30,000 words, NKJP, CC BY 4.0). It drives word suggestions and glide-typing word matching. English still works.
- **Minimalist themes**: *Cyborg Minimal* and *Cyborg Minimal (borderless)* use the same grey/orange palette and
  orange glide trail on a flat dark background, with no robot image.
- The version code is higher than 0.1.3, so it installs as an update.

## What is added on top of FlorisBoard

- **Themes** "Cyborg (robot)", "Cyborg Minimal" and borderless variants: dark, almost opaque keys, medium-weight
  letters, pill-shaped Space and Enter, orange pressed state, accents and **glide trail**.
  Pick one in the keyboard's theme settings.
- **Robot background** in the "Cyborg (robot)" themes (`images/cyborg_robot.jpg`), dimmed so letters stay readable.
- **Icon and branding**: adaptive launcher icon (robot head whose mouth is a row of keycaps, with a monochrome
  variant), app renamed to *CyborgBoard*.
- **Mechanical typing sounds**: four synthesised samples (key, space, enter, backspace) in
  `app/src/main/res/raw/cyb_*.wav`, played through `SoundPool` with a small random pitch variation.
  Enable them in the keyboard's input feedback settings.
- **Programmer layout and Termux panel**: Esc / Tab / Ctrl / Alt / arrows above QWERTY, and a **Cmd** key with command
  snippets you can edit (see 0.5.1 and 0.5.2 above).
- **Polish dictionary and default layout** (see above).
- Everything else (glide typing, clipboard, emoji, one-handed mode, resizing, ...) comes from FlorisBoard.

Theme files: `app/src/main/assets/ime/theme/org.florisboard.themes/stylesheets/floris_cyborg*.json`.

## Install

1. Download `CyborgBoard-<version>.apk` from the [latest release](https://github.com/pi0trdotsys/cyborgboard/releases/latest), or build it yourself (below).
2. Copy it to your phone, open it and allow installation from this source.
3. Enable the keyboard in Android settings, then open the app: **Quick settings** has the theme picker.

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
layout (Esc, Tab, Ctrl, Alt, arrows) and the Termux command panel. Not checked on a device: the sounds by ear
(they are synthesised and may need tuning) and every one of the themes. There is no grammar model; correction
uses the dictionary, keyboard-neighbour typos and what you teach it. arm64-v8a only.

## Credits and licence

Based on [FlorisBoard](https://github.com/florisboard/florisboard) by Patrick Goldinger and
contributors, licensed under Apache-2.0 (see [LICENSE](LICENSE)). The original README is kept in
[docs/UPSTREAM-README.md](docs/UPSTREAM-README.md). Polish word list: NKJP One-Million Subcorpus 1.2 (NKJP Consortium), CC BY 4.0, see `app/src/main/assets/ime/dict/README-pl.md`. This project is not affiliated with FlorisBoard or Google.
