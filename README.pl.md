<p align="center"><img src="docs/images/icon.png" alt="Ikona CyborgBoard" width="160"></p>

# CyborgBoard

[🇬🇧 English](README.md) · 🇵🇱 Polski

Szaro-pomarańczowa klawiatura na Androida w stylu mechaniczno-cyborgowym, zbudowana jako fork
[FlorisBoard](https://github.com/florisboard/florisboard) (Apache-2.0).

W Gboard nie da się zmienić tak wielu rzeczy (kolory klawiszy, kolor ścieżki gestów i dźwięki pisania
nie są konfigurowalne), dlatego ten projekt to kompletna klawiatura.

> **Poniższe obrazy to makiety projektu**, wyrenderowane z prawdziwych wartości kolorów motywu.
> Nie są zrzutami ekranu z telefonu.

| Klawiatura | Pisanie gestami (slide to type) |
|---|---|
| ![Makieta klawiatury](docs/images/keyboard.png) | ![Makieta pisania gestami](docs/images/glide-typing.png) |

![Grafika tła z robotem](docs/images/robot-background.png)

![Paleta i dźwięki](docs/images/palette-and-sounds.png)

## Co dodano do FlorisBoard

- **Motyw „Cyborg (grey-orange)"** i wariant bez obramowań: ciemne, prawie nieprzezroczyste klawisze (94 %) z cienką
  ramką, litery 24 sp o średniej grubości, spacja i Enter w kształcie pigułki, pomarańczowy stan wciśnięcia i akcenty, pomarańczowa
  **ścieżka gestów** (reguła `glide-trail`) oraz znacznik przeciągania.
- **Ikona i nazwa**: adaptacyjna ikona launchera (głowa robota, której usta to rząd klawiszy, z wersją monochromatyczną
  dla motywów systemu), aplikacja nazywa się teraz *CyborgBoard*.
- **Lepsze ustawienia domyślne**: motyw Cyborg jest domyślny (dzień i noc), pisanie gestami jest domyślnie włączone,
  a wybrany znak w dymku długiego naciśnięcia ma ciemny znak na pomarańczowym tle.
- **Czytelność przede wszystkim**: robot jest przyciemniony i widać go tylko wokół klawiszy i między nimi.
  Najgorszy możliwy kontrast, liczony względem najjaśniejszego piksela tła: litery 16,8:1, podpowiedzi klawiszy 12,4:1,
  sugestie 18,1:1, wciśnięty klawisz 8,2:1, dymek podglądu 16,5:1, Enter 7,3:1 (WCAG AAA wymaga 7:1).
- **Tło z robotem**: narysowany robot-cyborg ze świecącym okiem za klawiszami
  (`images/cyborg_robot.jpg`, ustawiany przez `background-image` w regule `window`).
  Wbudowane motywy nie mogły wcześniej używać obrazów; `FlorisAssetResolver.kt` kopiuje teraz zasoby do pamięci podręcznej.
  Pliki: `app/src/main/assets/extensions/org.florisboard.themes/stylesheets/floris_cyborg*.json`.
- **Mechaniczne dźwięki pisania**: cztery syntetyzowane próbki (klawisz, spacja, Enter, Backspace)
  w `app/src/main/res/raw/cyb_*.wav`, odtwarzane przez `SoundPool` z lekką losową zmianą wysokości.
  Zmiana w pliku `AndroidInteractionController.kt`. Włączysz je w *Settings → Input feedback → Enable audio feedback* (w polskim interfejsie: ustawienia opinii przy pisaniu).
- Reszta (pisanie gestami, podpowiedzi, polski układ, schowek, emoji itd.) pochodzi z FlorisBoard.

Opcjonalnie: `docs/images/background.png` to osobne tło z metalowych paneli i układów scalonych (1080×750)
dla funkcji Gboard *Mój motyw → obraz*. Surowa grafika robota: `docs/images/robot-background.png`.

## Instalacja

1. Zbuduj APK (poniżej) albo pobierz go z wydania, jeśli zostanie opublikowane.
2. Skopiuj plik na telefon, otwórz go i zezwól na instalację z tego źródła.
3. Włącz klawiaturę w ustawieniach Androida, a w jej ustawieniach wybierz motyw **Cyborg**.

Wersja debug ma identyfikator aplikacji `dev.patrickgold.florisboard.debug`, więc instaluje się obok
zwykłego FlorisBoard. Jest podpisana kluczem debugowym i nie nadaje się do Google Play.

## Budowanie

Wymagania: JDK 17+, Android SDK (platforma 37, NDK 29.0.14206865, CMake 4.1.2) oraz Rust z celem
`aarch64-linux-android`. **Najłatwiej na Linuksie lub w WSL**; na Windowsie Rust wymaga Visual Studio
Build Tools (`link.exe`). Trzymaj krótką ścieżkę projektu (Windows ma limit 260 znaków).

```bash
echo "sdk.dir=$HOME/android-sdk" > local.properties
./gradlew assembleDebug -Pandroid.injected.build.abi=arm64-v8a
# APK: app/build/intermediates/apk/debug/app-debug.apk
```

## Stan projektu

Build kończy się powodzeniem, ale **projekt nie był jeszcze testowany na prawdziwym telefonie**.
Dźwięki są syntetyzowane i mogą wymagać strojenia na słuch. Domyślnie tylko arm64-v8a.

## Autorzy i licencja

Na bazie [FlorisBoard](https://github.com/florisboard/florisboard) (Patrick Goldinger i współautorzy),
licencja Apache-2.0 (zob. [LICENSE](LICENSE)). Oryginalny README: [docs/UPSTREAM-README.md](docs/UPSTREAM-README.md).
Projekt nie jest powiązany z FlorisBoard ani z Google.
