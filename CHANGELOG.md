# Changelog

🇬🇧 English · [🇵🇱 Polski](CHANGELOG.pl.md)

What changed in each version of [CyborgBoard](README.md), newest first. Files to download are on the [releases page](https://github.com/pi0trdotsys/cyborgboard/releases).

## Unreleased

- **New splash screen.** The settings open with a short animation: the orange key is pressed and the prompt types itself. The NullPointer Studio logo is at the bottom (Android 12 and newer), and also at the end of the About screen.
- **Polish settings are complete.** Two texts in the suggestion settings were still in English.

## 0.6.1 (2026-12-19)

- **Autocorrect at the start of a sentence.** The first word is now corrected too. Names such as Sopot or Katowice stay untouched.
- **Glide typing uses context.** The previous word helps to choose between similar words.
- **Smart punctuation** (a setting, on by default). A space typed before `,` `.` `!` `?` is removed, and a space typed right after an automatic one is ignored, so there are no double spaces after a full stop.
- **Fixed a freeze.** After a cold start the keyboard could show no keys, and Android reported that it was not responding.

## 0.6.0 (2026-12-10)

- **Spelling by ear.** Autocorrect knows the pairs o/u (ó/u), rz/ż and ch/h.
- **Context.** The previous word decides: `nie morze` becomes `nie może`, `bardzo zle` becomes `bardzo źle`, and `nad morze` stays.
- **Fewer wrong corrections.** Commands and English words (git, docker, gradle and others) are left alone. Doubled letters (`kochamm`) and swapped letters are fixed more reliably.
- **About 230 more built-in phrases** for context and next-word suggestions.
- **Learned words screen.** See, search, forget, share, import from the clipboard or clear the words the keyboard has learned.
- **Quality test.** A list of 382 Polish examples guards the autocorrect: 138 of 143 wanted corrections applied (96%), 2 unwanted changes.

## 0.5.3 (2026-12-10)

- **New look.** The robot is gone. The launcher icon is an orange keycap with a terminal prompt (`>_`) on a graphite background, with a monochrome layer for Android 13 themed icons.
- **Removed** the "Cyborg (robot)" themes and their background picture. The *Cyborg Minimal* themes stay, and the default theme is still *Retro (round keys)*.
- **Brand guide** in [docs/BRAND.md](docs/BRAND.md): name, tagline, description, palette and wording. `utils/gen_brand_assets.py` generates the graphics.

## 0.5.2 (2026-12-10)

- **Termux command panel.** The Programmer layout has a **Cmd** key that opens a panel with commands (`ls -la`, `pkg install`, `git status` and others). Tap one to type it.
- **Your own commands.** Edit the list on the new *Termux commands* screen (one command per line, up to 20, paste from the clipboard, restore the defaults), or press **+** on the panel to save the text from the clipboard as a command.

## 0.5.1 (2026-12-10)

- **The Programmer layout works.** Ctrl and Alt apply to the next key (the key stays lit until then) and work with letters, digits and arrows, for example Ctrl+A. Esc and Tab send real key events, and the number hints no longer overlap the top row.
- **Undoing a correction works.** Backspace right after a correction restores the word you typed and remembers it as intended.

## 0.5.0 (2026-12-10)

- **Typo correction**, not only missing Polish letters: neighboring keys, swapped and doubled letters (`ppozdrawiam` becomes `pozdrawiam`, `dobrzee` becomes `dobrze`). Space applies a fix only when it is clearly the best match. Otherwise the word stays and the suggestion bar shows the options.
- **Learning.** Words you type often are remembered. Undoing a correction with one Backspace teaches the original word. Nothing is learned or corrected in password, e-mail and address fields or in incognito mode.
- **Next-word suggestions** from a built-in list of phrases and your own history. Glide typing prefers words that fit the previous one.
- **Quick settings** at the top of the menu: theme picker with previews, glide typing, suggestions, capital letters, number row, sounds and vibration.
- **7 more themes** (Tokyo Night, Catppuccin, Monokai, Rose Pine, Windows 95, Commodore 64, Hot dog stand) and 4 with a picture (Matrix, Blueprint, Synthwave, circuit board).
- **Sounds.** Listen to a sound pack in the settings. Separate sounds for a finished glide and an applied correction.
- **Programmer layout.** A row with Esc, Tab, Ctrl, Alt and arrows above QWERTY, symbols on long press.
- **CI.** GitHub Actions builds the APK and runs the unit tests.

## 0.4.0 (2026-12-10)

- **Glide typing fixed for Polish.** The letter `ł` had no key in the gesture engine, so words such as "właśnie" were matched wrongly.
- **Bigger Polish dictionary**, about 88,000 words, partly under CC BY-SA 4.0. See [README-pl.md](app/src/main/assets/ime/dict/README-pl.md).
- **Smarter autocorrect.** It picks the clearly dominant form with Polish letters (`dziekuje` to `dziękuję`, `bede` to `będę`, `chce` to `chcę`) and leaves ambiguous words (`zle`) and short real words (`ze`, `te`) alone.
- **10 sound packs** synthesized from scratch: blue, brown and red switches, Topre, typewriter, retro terminal, sci-fi, bubbles, 8-bit and Cyborg. Choose one in the *Sounds & Vibration* settings.
- **13 new themes:** Matrix, Amber terminal, Synthwave, Cyberpunk neon, Blueprint, Handheld green, Dracula, Nord, Gruvbox, Solarized, Keycaps 8008, Keycaps Olivia and Paper (light).

## 0.3.0 (2026-12-10)

- **Polish autocorrect.** Space fixes a word typed without Polish letters when exactly one word from the dictionary matches (`zrobic` becomes `zrobić`). Ambiguous words (`zle`, `zeby`), correct words, capitals, web addresses and incognito mode are left alone.
- **Polish letters on long press.** On the Polish keyboard, holding a letter types ą ć ę ł ń ó ś ź ż at once, without a pop-up. You can turn it off in the keyboard settings.
- **New default theme, *Retro (round keys)*:** a flat, warm dark background, fully round keys and amber accents.
- **Cleaner Polish dictionary:** 30,000 words from NKJP (CC BY 4.0) replace the OpenSubtitles list.

## 0.2.0 (2026-12-08)

- **New base: FlorisBoard 0.5.0-rc02.** Releases 0.1.x were built on the 0.6 development branch, which has no glide typing at all. The README said otherwise at that time, and it was wrong. This base has a working glide typing engine.
- **Polish by default.** Polish (`pl-PL`) QWERTY layout with ą ć ę ł ń ó ś ź ż in the long-press pop-ups and a bundled Polish dictionary (30,000 words, NKJP, CC BY 4.0), used for suggestions and glide typing. English still works.
- **Minimalist themes:** *Cyborg Minimal* and *Cyborg Minimal (borderless)*, with the same gray and orange palette and an orange glide trail on a flat dark background.
- The version code is higher than in 0.1.3, so it installs as an update.
