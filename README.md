<div align="center">

<img src="docs/images/icon.png" width="96" alt="">

# CyborgBoard

**Type like a machine: an Android keyboard with smart Polish autocorrect, glide typing and a layout for Termux.**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![CI](https://github.com/pi0trdotsys/cyborgboard/actions/workflows/android.yml/badge.svg)](https://github.com/pi0trdotsys/cyborgboard/actions/workflows/android.yml)
[![Release](https://img.shields.io/github/v/release/pi0trdotsys/cyborgboard)](https://github.com/pi0trdotsys/cyborgboard/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![License](https://img.shields.io/github/license/pi0trdotsys/cyborgboard)](LICENSE)
[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/pi0trdotsys/cyborgboard)](https://scorecard.dev/viewer/?uri=github.com/pi0trdotsys/cyborgboard)

[**Download**](https://github.com/pi0trdotsys/cyborgboard/releases/latest) · [Changelog](CHANGELOG.md) · [Themes and sounds](docs/CONTENT.md) · [Report a problem](https://github.com/pi0trdotsys/cyborgboard/issues)

</div>

CyborgBoard looks and sounds like a mechanical keyboard. It writes good Polish for you: it adds missing Polish letters, fixes typos from context and learns the words you use. If you work in a terminal, there is a layout with Esc, Tab, Ctrl, Alt and arrows, and a key with your own Termux commands.

Gboard does not let you change the key colors, the glide trail or the key sounds, so this is a complete keyboard of its own, a fork of [FlorisBoard](https://github.com/florisboard/florisboard) v0.5.0-rc02.

## Screenshots

| Programmer layout, *Matrix* theme | *Retro (round keys)*, the default theme |
|---|---|
| ![Green Matrix keyboard with a row of Esc, Tab, Ctrl, Alt, arrows and Cmd above the letters](docs/images/device/programmer-layout.png) | ![Dark warm-gray keyboard with fully round keys](docs/images/themes/retro-round-keys.png) |
| ***Synthwave* with a picture** | ***Keycaps Olivia*** |
| ![Purple keyboard with a pink sun behind the keys](docs/images/themes/synthwave-background.png) | ![Dark keyboard with pink keycaps](docs/images/themes/keycaps-olivia.png) |

<details>
<summary>12 more themes, photographed on a phone</summary>

| Cyborg Minimal | Matrix with a picture | Amber terminal |
|---|---|---|
| ![Cyborg Minimal theme](docs/images/themes/cyborg-minimal.png) | ![Matrix theme with a picture background](docs/images/themes/matrix-green-phosphor-background.png) | ![Amber terminal theme](docs/images/themes/amber-terminal.png) |
| **Synthwave** | **Cyberpunk neon** | **Blueprint** |
| ![Synthwave theme](docs/images/themes/synthwave.png) | ![Cyberpunk neon theme](docs/images/themes/cyberpunk-neon.png) | ![Blueprint theme](docs/images/themes/blueprint.png) |
| **Dracula** | **Keycaps 8008** | **Paper (light)** |
| ![Dracula theme](docs/images/themes/dracula.png) | ![Keycaps 8008 theme](docs/images/themes/keycaps-8008.png) | ![Paper theme, light](docs/images/themes/paper-light.png) |
| **Commodore 64** | **Windows 95** | **Tokyo Night** |
| ![Commodore 64 theme](docs/images/themes/commodore-64.png) | ![Windows 95 theme](docs/images/themes/windows-95.png) | ![Tokyo Night theme](docs/images/themes/tokyo-night.png) |

</details>

*Real screenshots from a Poco phone (release 0.5.3), cropped to the keyboard.*

## Features

- **Polish autocorrect.** `dziekuje` becomes `dziękuję`, `dobrzee` becomes `dobrze`, and after `nie` the word `morze` becomes `może`. If the fix was wrong, one Backspace restores your word and teaches it.
- **Learns your words.** Words you type often are remembered and suggested. In *Learned words* you can search them, forget some, share the list or delete everything.
- **Glide typing.** Slide over the letters and follow the orange trail. It works for Polish words and uses the previous word to choose between similar ones.
- **Next-word suggestions and tidy punctuation.** Built-in phrases plus your own history. A space typed before a comma or a full stop disappears by itself.
- **Polish letters on long press.** Hold a letter to get ą ć ę ł ń ó ś ź ż at once, without a pop-up.
- **Programmer layout.** Esc, Tab, Ctrl, Alt and arrows above the letters, and a **Cmd** key with your own Termux commands.
- **33 themes.** 29 dark and 4 light, four of them with a picture. The theme editor lets you make your own.
- **10 sound packs.** Blue, brown and red switches, a typewriter, a terminal and more, with separate sounds for a finished glide and an applied correction.
- **Quick settings.** Theme, glide typing, suggestions, capital letters, number row, sounds and vibration on one screen.
- **Everything from FlorisBoard.** Clipboard, emoji, one-handed mode and resizing.

## Getting started

### Install

You need a phone with Android 8 or newer and a 64-bit ARM processor (arm64-v8a).

1. Download `CyborgBoard-<version>.apk` from the [latest release](https://github.com/pi0trdotsys/cyborgboard/releases/latest).
2. Open it on the phone and allow installation from this source.
3. Open CyborgBoard, turn the keyboard on in Android settings and select it.
4. Choose a theme and sounds in **Quick settings**.

CyborgBoard uses the same application id as FlorisBoard (`dev.patrickgold.florisboard`), so the phone can have only one of them. If you use FlorisBoard, export your data and uninstall it first.

### Update

Install the newer APK over the old one. Your settings and learned words stay.

### Build from source

You need JDK 21, the Android SDK, the NDK and CMake versions from [`gradle/tools.versions.toml`](gradle/tools.versions.toml), and Rust with the `aarch64-linux-android` target. It is easiest on Linux or in WSL. On Windows, Rust also needs Visual Studio Build Tools (`link.exe`), and the project path has to be short because of the 260-character limit.

```bash
echo "sdk.dir=$HOME/android-sdk" > local.properties
./gradlew assembleBenchmark       # the same small APK as in releases, in app/build/outputs/apk/benchmark/
./gradlew assembleDebug           # debug build that installs next to the normal one
```

## Programmer layout and Termux

| Ctrl held | Termux commands (**Cmd** key) | Symbols (**?123**) |
|---|---|---|
| ![Programmer layout with the Ctrl key lit up](docs/images/device/ctrl-held.png) | ![Panel with the commands htop, ssh and ls and a plus key](docs/images/device/termux-commands.png) | ![Symbols layer of the keyboard](docs/images/device/symbols.png) |

- **Ctrl** and **Alt** work for one key: tap Ctrl, it lights up, then tap A for Ctrl+A. They also work with digits and arrows.
- **Esc** and **Tab** send real key events. Hold a letter to get the symbol printed on it.
- **Cmd** opens a panel with commands such as `ls -la`, `pkg install` or `git status`. Tap one to type it.
- **Your own commands** are in *Termux commands* in the settings, one per line, up to 20. The **+** key on the panel saves the text from the clipboard as a new command.

## Themes and sounds

*Retro (round keys)* is the default: a flat, warm dark background, round keys and amber accents. *Cyborg Minimal* and its borderless version have the graphite and orange colors of the project, pill-shaped Space and Enter keys and an orange glide trail.

All sounds are synthesized from scratch and change pitch slightly with every key press. You can listen to a pack before choosing it. The full list of 33 themes and 10 sound packs is in [docs/CONTENT.md](docs/CONTENT.md).

## Privacy

CyborgBoard has no permission to use the internet, so it cannot send what you type. Words it learns stay in the app on your phone. In password, e-mail and address fields and in incognito mode it does not learn. Android's own backup, if you use it, may include the keyboard settings and your personal dictionary.

## Tech stack

- Kotlin, Jetpack Compose, minimum Android 8.0 (API 26)
- Rust for the native part, built with CMake and the NDK
- FlorisBoard v0.5.0-rc02 as the base
- Python scripts for the themes, sounds, dictionary and icon

## Development

```bash
./gradlew :app:testDebugUnitTest  # unit tests, also run by CI
```

One of the tests runs the autocorrect on a list of Polish examples and fails when the quality drops. CI ([android.yml](.github/workflows/android.yml)) runs the tests and builds the APK for every push to `main` and every pull request.

| Path | What is inside |
|---|---|
| `app/src/main/assets/ime/theme/org.florisboard.themes/stylesheets/` | theme files, made mostly by `utils/gen_themes.py` |
| `app/src/main/res/raw/` | key sounds, made by `utils/gen_sound_packs.py` |
| `app/src/main/assets/ime/dict/` | Polish dictionary and its [sources](app/src/main/assets/ime/dict/README-pl.md) |
| `app/src/test/resources/pl_autocorrect_corpus.tsv` | examples for the autocorrect test |
| [docs/BRAND.md](docs/BRAND.md) | name, icon, colors and wording |

<details>
<summary>Design mockups (drawn from the theme colors, not screenshots)</summary>

| Glide typing | Colors and sounds |
|---|---|
| ![Mockup of glide typing with an orange trail over the keys](docs/images/glide-typing-en.png) | ![Color palette and sound waves of the Cyborg pack](docs/images/palette-and-sounds.png) |

</details>

## Project status

Active. Typo correction and its undo, glide typing, the Programmer layout and the Termux panel were checked by hand on one phone (Android 15, arm64), and 15 themes were opened and photographed on it. Known limits:

- The other themes were not checked on a phone, and the sounds may need tuning because they were not judged by ear.
- There is no grammar model. Corrections come from the dictionary, neighboring keys, the previous word and what you teach the keyboard.
- Releases are signed with a debug key and are not on Google Play.

## License

[Apache-2.0](LICENSE). CyborgBoard is based on [FlorisBoard](https://github.com/florisboard/florisboard) by Patrick Goldinger and contributors; their original README is in [docs/UPSTREAM-README.md](docs/UPSTREAM-README.md). This project is not affiliated with FlorisBoard or Google.

The Polish dictionary has its own licenses: words from the NKJP One-Million Subcorpus 1.2 (NKJP Consortium, CC BY 4.0) and from the FrequencyWords list by Hermit Dave (based on OpenSubtitles, CC BY-SA 4.0). Details are in [README-pl.md](app/src/main/assets/ime/dict/README-pl.md).
