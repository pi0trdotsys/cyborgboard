<div align="center">

<img src="docs/images/icon.png" width="96" alt="">

# CyborgBoard

**Pisz jak maszyna: klawiatura na Androida z mądrą polską autokorektą, pisaniem gestami i układem dla Termuxa.**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![CI](https://github.com/pi0trdotsys/cyborgboard/actions/workflows/android.yml/badge.svg)](https://github.com/pi0trdotsys/cyborgboard/actions/workflows/android.yml)
[![Wydanie](https://img.shields.io/github/v/release/pi0trdotsys/cyborgboard)](https://github.com/pi0trdotsys/cyborgboard/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![Licencja](https://img.shields.io/github/license/pi0trdotsys/cyborgboard)](LICENSE)
[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/pi0trdotsys/cyborgboard)](https://scorecard.dev/viewer/?uri=github.com/pi0trdotsys/cyborgboard)

[**Pobierz**](https://github.com/pi0trdotsys/cyborgboard/releases/latest) · [Historia zmian](CHANGELOG.pl.md) · [Motywy i dźwięki](docs/CONTENT.md) · [Zgłoś problem](https://github.com/pi0trdotsys/cyborgboard/issues)

</div>

CyborgBoard wygląda i brzmi jak klawiatura mechaniczna. Pilnuje polszczyzny za Ciebie: dopisuje ogonki, poprawia literówki z kontekstu i uczy się słów, których używasz. Jeśli pracujesz w terminalu, masz układ z Esc, Tab, Ctrl, Alt i strzałkami oraz klawisz z własnymi komendami Termuxa.

Gboard nie pozwala zmienić kolorów klawiszy, śladu gestu ani dźwięków, dlatego to osobna, kompletna klawiatura: fork [FlorisBoard](https://github.com/florisboard/florisboard) v0.5.0-rc02.

## Zrzuty ekranu

| Układ programisty, motyw *Matrix* | *Retro (round keys)*, motyw domyślny |
|---|---|
| ![Zielona klawiatura Matrix z rzędem Esc, Tab, Ctrl, Alt, strzałek i Cmd nad literami](docs/images/device/programmer-layout.png) | ![Ciemnoszara klawiatura w ciepłym odcieniu z okrągłymi klawiszami](docs/images/themes/retro-round-keys.png) |
| ***Synthwave* z obrazem** | ***Keycaps Olivia*** |
| ![Fioletowa klawiatura z różowym słońcem za klawiszami](docs/images/themes/synthwave-background.png) | ![Ciemna klawiatura z różowymi klawiszami](docs/images/themes/keycaps-olivia.png) |

<details>
<summary>12 kolejnych motywów, sfotografowanych na telefonie</summary>

| Cyborg Minimal | Matrix z obrazem | Amber terminal |
|---|---|---|
| ![Motyw Cyborg Minimal](docs/images/themes/cyborg-minimal.png) | ![Motyw Matrix z obrazem w tle](docs/images/themes/matrix-green-phosphor-background.png) | ![Motyw Amber terminal](docs/images/themes/amber-terminal.png) |
| **Synthwave** | **Cyberpunk neon** | **Blueprint** |
| ![Motyw Synthwave](docs/images/themes/synthwave.png) | ![Motyw Cyberpunk neon](docs/images/themes/cyberpunk-neon.png) | ![Motyw Blueprint](docs/images/themes/blueprint.png) |
| **Dracula** | **Keycaps 8008** | **Paper (jasny)** |
| ![Motyw Dracula](docs/images/themes/dracula.png) | ![Motyw Keycaps 8008](docs/images/themes/keycaps-8008.png) | ![Jasny motyw Paper](docs/images/themes/paper-light.png) |
| **Commodore 64** | **Windows 95** | **Tokyo Night** |
| ![Motyw Commodore 64](docs/images/themes/commodore-64.png) | ![Motyw Windows 95](docs/images/themes/windows-95.png) | ![Motyw Tokyo Night](docs/images/themes/tokyo-night.png) |

</details>

*Prawdziwe zrzuty z telefonu Poco (wydanie 0.5.3), przycięte do klawiatury.*

## Funkcje

- **Polska autokorekta.** `dziekuje` zmienia się w `dziękuję`, `dobrzee` w `dobrze`, a po `nie` słowo `morze` staje się `może`. Gdy poprawka była zła, jeden Backspace przywraca Twoje słowo i uczy go klawiaturę.
- **Uczy się Twoich słów.** Często wpisywane słowa są zapamiętywane i podpowiadane. Na ekranie *Nauczone słowa* możesz je wyszukać, wybrane zapomnieć, udostępnić listę albo usunąć wszystko.
- **Pisanie gestami.** Przesuwasz palcem po literach, a za nim ciągnie się pomarańczowy ślad. Działa z polskimi słowami i korzysta z poprzedniego słowa, by wybrać między podobnymi.
- **Podpowiedzi następnego słowa i porządek w interpunkcji.** Wbudowane zwroty i Twoja historia. Spacja wpisana przed przecinkiem albo kropką sama znika.
- **Polskie znaki po przytrzymaniu.** Przytrzymaj literę, a od razu dostaniesz ą ć ę ł ń ó ś ź ż, bez dymku.
- **Układ programisty.** Esc, Tab, Ctrl, Alt i strzałki nad literami oraz klawisz **Cmd** z własnymi komendami Termuxa.
- **33 motywy.** 29 ciemnych i 4 jasne, w tym cztery z obrazem. W edytorze motywów zrobisz też własny.
- **10 paczek dźwięków.** Przełączniki niebieskie, brązowe i czerwone, maszyna do pisania, terminal i inne, z osobnymi dźwiękami zakończonego gestu i zastosowanej poprawki.
- **Szybkie ustawienia.** Motyw, pisanie gestami, podpowiedzi, wielkie litery, rząd cyfr, dźwięki i wibracje na jednym ekranie.
- **Wszystko z FlorisBoard.** Schowek, emoji, tryb jednej ręki i zmiana rozmiaru.

## Jak zacząć

### Instalacja

Potrzebujesz telefonu z Androidem 8 lub nowszym i 64-bitowym procesorem ARM (arm64-v8a).

1. Pobierz `CyborgBoard-<wersja>.apk` z [najnowszego wydania](https://github.com/pi0trdotsys/cyborgboard/releases/latest).
2. Otwórz plik na telefonie i zezwól na instalację z tego źródła.
3. Otwórz CyborgBoard, włącz klawiaturę w ustawieniach Androida i wybierz ją.
4. Wybierz motyw i dźwięki w **Szybkich ustawieniach**.

CyborgBoard ma ten sam identyfikator aplikacji co FlorisBoard (`dev.patrickgold.florisboard`), więc na telefonie może być tylko jedna z nich. Jeśli używasz FlorisBoard, najpierw wyeksportuj dane i odinstaluj go.

### Aktualizacja

Zainstaluj nowszy plik APK na starej wersji. Ustawienia i nauczone słowa zostaną.

### Budowanie ze źródeł

Potrzebujesz JDK 21, Android SDK, NDK i CMake w wersjach z [`gradle/tools.versions.toml`](gradle/tools.versions.toml) oraz Rusta z celem `aarch64-linux-android`. Najłatwiej na Linuksie albo w WSL. Na Windowsie Rust wymaga też Visual Studio Build Tools (`link.exe`), a ścieżka projektu musi być krótka z powodu limitu 260 znaków.

```bash
echo "sdk.dir=$HOME/android-sdk" > local.properties
./gradlew assembleBenchmark       # ten sam mały APK co w wydaniach, w app/build/outputs/apk/benchmark/
./gradlew assembleDebug           # wersja debug, instaluje się obok zwykłej
```

## Układ programisty i Termux

| Przytrzymane Ctrl | Komendy Termuxa (klawisz **Cmd**) | Symbole (**?123**) |
|---|---|---|
| ![Układ programisty z podświetlonym klawiszem Ctrl](docs/images/device/ctrl-held.png) | ![Panel z komendami htop, ssh i ls oraz klawiszem plus](docs/images/device/termux-commands.png) | ![Warstwa symboli klawiatury](docs/images/device/symbols.png) |

- **Ctrl** i **Alt** działają na jeden klawisz: dotknij Ctrl, zaświeci się, potem dotknij A i masz Ctrl+A. Działają też z cyframi i strzałkami.
- **Esc** i **Tab** wysyłają prawdziwe zdarzenia klawiszy. Przytrzymaj literę, by wpisać symbol, który jest na niej narysowany.
- **Cmd** otwiera panel z komendami, na przykład `ls -la`, `pkg install` albo `git status`. Dotknij komendy, aby ją wpisać.
- **Własne komendy** są w ustawieniach *Komendy Termux*, po jednej w wierszu, do 20. Klawisz **+** w panelu zapisuje tekst ze schowka jako nową komendę.

## Motywy i dźwięki

Domyślny jest *Retro (round keys)*: płaskie, ciepłe i ciemne tło, okrągłe klawisze i bursztynowe akcenty. *Cyborg Minimal* i jego wersja bez obramowań mają grafitowo-pomarańczowe barwy projektu, spację i Enter w kształcie pigułki oraz pomarańczowy ślad gestu.

Wszystkie dźwięki są wygenerowane od zera i przy każdym naciśnięciu lekko zmieniają wysokość. Paczki możesz odsłuchać przed wyborem. Pełna lista 33 motywów i 10 paczek dźwięków jest w [docs/CONTENT.md](docs/CONTENT.md) (po angielsku).

## Prywatność

CyborgBoard nie ma uprawnienia do internetu, więc nie może wysłać tego, co piszesz. Nauczone słowa zostają w aplikacji na telefonie. W polach haseł, e-maili i adresów oraz w trybie incognito klawiatura niczego się nie uczy. Kopia zapasowa samego Androida, jeśli z niej korzystasz, może obejmować ustawienia klawiatury i osobisty słownik.

## Technologie

- Kotlin i Jetpack Compose, minimum Android 8.0 (API 26)
- Rust w części natywnej, budowanej przez CMake i NDK
- FlorisBoard v0.5.0-rc02 jako baza
- Skrypty w Pythonie do motywów, dźwięków, słownika i ikony

## Dla deweloperów

```bash
./gradlew :app:testDebugUnitTest  # testy jednostkowe, uruchamia je też CI
```

Jeden z testów sprawdza autokorektę na liście polskich przykładów i nie przechodzi, gdy jakość spadnie. CI ([android.yml](.github/workflows/android.yml)) uruchamia testy i buduje APK przy każdym wypchnięciu na `main` i w każdym pull requeście.

| Ścieżka | Co tam jest |
|---|---|
| `app/src/main/assets/ime/theme/org.florisboard.themes/stylesheets/` | pliki motywów, w większości z `utils/gen_themes.py` |
| `app/src/main/res/raw/` | dźwięki klawiszy, tworzy je `utils/gen_sound_packs.py` |
| `app/src/main/assets/ime/dict/` | słownik polski i jego [źródła](app/src/main/assets/ime/dict/README-pl.md) |
| `app/src/test/resources/pl_autocorrect_corpus.tsv` | przykłady do testu autokorekty |
| [docs/BRAND.md](docs/BRAND.md) | nazwa, ikona, kolory i język (po angielsku) |

<details>
<summary>Makiety projektu (narysowane z kolorów motywu, to nie zrzuty ekranu)</summary>

| Pisanie gestami | Kolory i dźwięki |
|---|---|
| ![Makieta pisania gestami z pomarańczowym śladem na klawiszach](docs/images/glide-typing.png) | ![Paleta kolorów i wykresy dźwięków paczki Cyborg](docs/images/palette-and-sounds.png) |

</details>

## Status projektu

Projekt aktywny. Korekta literówek i jej cofanie, pisanie gestami, układ programisty i panel Termuxa zostały sprawdzone ręcznie na jednym telefonie (Android 15, arm64). Na nim też otwarto i sfotografowano 15 motywów. Znane ograniczenia:

- Pozostałe motywy nie były sprawdzone na telefonie, a dźwięki mogą wymagać strojenia, bo nikt nie ocenił ich na słuch.
- Nie ma modelu gramatyki. Poprawki biorą się ze słownika, sąsiednich klawiszy, poprzedniego słowa i tego, czego nauczysz klawiaturę.
- Wydania są podpisane kluczem debug i nie ma ich w Google Play.

## Licencja

[Apache-2.0](LICENSE). CyborgBoard powstał na bazie [FlorisBoard](https://github.com/florisboard/florisboard), którego autorami są Patrick Goldinger i współtwórcy; ich oryginalny README jest w [docs/UPSTREAM-README.md](docs/UPSTREAM-README.md). Projekt nie jest powiązany z FlorisBoard ani z Google.

Słownik polski ma własne licencje: słowa z Podkorpusu Milionowego NKJP 1.2 (Konsorcjum NKJP, CC BY 4.0) i z listy FrequencyWords, której autorem jest Hermit Dave (na podstawie OpenSubtitles, CC BY-SA 4.0). Szczegóły są w [README-pl.md](app/src/main/assets/ime/dict/README-pl.md).
