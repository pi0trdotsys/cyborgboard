<p align="center"><img src="docs/images/icon.png" alt="Ikona CyborgBoard" width="160"></p>

# CyborgBoard

[🇬🇧 English](README.md) · 🇵🇱 Polski

> **Pisz jak maszyna.** Grafitowo-pomarańczowa klawiatura na Androida z duszą mechanika:
> pisanie gestami, prawdziwy polski słownik i autokorekta oraz dźwięki klawiszy, które słychać.

CyborgBoard to fork [FlorisBoard](https://github.com/florisboard/florisboard) **v0.5.0-rc02** (Apache-2.0).
Identyfikacja marki (nazwa, paleta, język, ikona) jest opisana w [docs/BRAND.md](docs/BRAND.md).

W Gboard nie da się zmienić tak wielu rzeczy (kolory klawiszy, kolor ścieżki gestów i dźwięki pisania
nie są konfigurowalne), dlatego ten projekt to kompletna klawiatura.

> **Poniższe obrazy to makiety projektu**, wyrenderowane z prawdziwych wartości kolorów motywu.
> Nie są zrzutami ekranu z telefonu.

| Klawiatura | Pisanie gestami (slide to type) |
|---|---|
| ![Makieta klawiatury](docs/images/keyboard.png) | ![Makieta pisania gestami](docs/images/glide-typing.png) |

![Paleta i dźwięki](docs/images/palette-and-sounds.png)

Prawdziwe zrzuty ekranu z telefonu (Esc, Ctrl, panel Cmd dla Termuxa, symbole) oraz spis wszystkich **33 motywów**
i **10 paczek dźwięków** są w [docs/CONTENT.md](docs/CONTENT.md) (po angielsku).

## Co nowego w 0.5.3 (zmiana marki)

- **Nowa identyfikacja**: robot zniknął. Ikona launchera to teraz pomarańczowy klawisz ze znakiem zachęty (`>_`)
  na grafitowym tle, z warstwą monochromatyczną dla ikon tematycznych Androida 13.
- **Usunięto** motywy „Cyborg (robot)" i ich obraz tła. Motywy *Cyborg Minimal* zostają, a domyślny motyw to nadal
  *Retro (round keys)*.
- **Księga marki** w [docs/BRAND.md](docs/BRAND.md): nazwa, hasło, opis, paleta i język. Zasoby generuje
  `utils/gen_brand_assets.py`.

## Co nowego w 0.5.2

- **Panel komend Termux**: układ Programmer ma klawisz **Cmd**, który otwiera panel gotowych komend
  (`ls -la`, `pkg install`, `git status`, ...). Dotknij, aby wpisać.
- **Własne komendy**: edytuj listę w nowym ekranie **Komendy Termux** (jedna komenda w linii, do 20, wklejanie ze
  schowka, przywracanie domyślnych) albo naciśnij **+** w panelu, aby zapisać tekst ze schowka jako komendę.

## Co nowego w 0.5.1

- **Układ Programmer działa**: Ctrl i Alt to modyfikatory jednorazowe (klawisz świeci do następnego klawisza; działają
  z literami, cyframi i strzałkami, np. Ctrl+A), Esc i Tab wysyłają prawdziwe zdarzenia klawiszy, a podpowiedzi cyfr
  nie nachodzą już na rząd dev.
- **Cofanie autokorekty działa**: Backspace tuż po autokorekcie przywraca wpisane słowo i uczy je jako zamierzone.

## Co nowego w 0.5.0

- **Korekta literówek**, nie tylko brakujących ogonków: pomyłki na sąsiednie klawisze, zamienione i podwojone litery (`ppozdrawiam` na `pozdrawiam`, `dobrzee` na `dobrze`). Poprawia po spacji tylko wtedy, gdy to wyraźnie najlepsze dopasowanie; w przeciwnym razie zostawia słowo, a pasek podpowiedzi pokazuje opcje.
- **Uczenie się**: często wpisywane słowa są zapamiętywane; cofnięcie autokorekty jednym Backspace uczy oryginalne słowo. Nic nie jest uczone ani poprawiane w polach haseł, e-maili i adresów ani w trybie incognito.
- **Podpowiedzi następnego słowa** (wbudowana lista zwrotów plus Twoja historia) i premia w rankingu gestów dla słów pasujących do poprzedniego.
- **Szybkie ustawienia** na górze menu: wybór motywu z podglądem, gesty, podpowiedzi, wielkie litery, rząd cyfr, dźwięki i wibracje.
- **7 kolejnych motywów** (Tokyo Night, Catppuccin, Monokai, Rose Pine, Windows 95, Commodore 64, Hot dog stand) i 4 warianty z obrazkowym tłem (Matrix, Blueprint, Synthwave, płytka drukowana).
- **Dźwięki**: odsłuch paczki w ustawieniach; osobne dźwięki końca gestu i zastosowanej autokorekty.
- **Układ Programmer**: rząd Esc / Tab / Ctrl / Alt / strzałki nad QWERTY, symbole po przytrzymaniu.
- **CI**: GitHub Actions buduje APK i uruchamia testy jednostkowe.

## Co było nowe w 0.4.0

- **Poprawka pisania gestami po polsku**: litera `ł` nie miała odpowiednika na klawiszu w silniku gestów, więc słowa jak „właśnie" były źle dopasowywane. Naprawione.
- **Większy słownik polski** (ok. 88 000 słów, część na licencji CC BY-SA, zob. `app/src/main/assets/ime/dict/README-pl.md`).
- **Mądrzejsza autokorekta**: wybiera wyraźnie dominującą formę z ogonkami (`dziekuje` na `dziękuję`, `bede` na `będę`, `chce` na `chcę`), a słowa niejednoznaczne (`zle`) i krótkie prawdziwe (`ze`, `te`) zostawia.
- **10 paczek dźwięków** syntezowanych od zera (przełączniki niebieskie/brązowe/czerwone, Topre, maszyna do pisania, retro terminal, sci-fi, bąbelki, 8-bit, Cyborg). Wybór w ustawieniach opinii przy pisaniu.
- **13 nowych motywów**: Matrix, bursztynowy terminal, Synthwave, Cyberpunk neon, Blueprint, zielona konsola, Dracula, Nord, Gruvbox, Solarized, keycapy 8008 i Olivia, jasny Paper.

## Co było nowe w 0.3.0

- **Polska autokorekta**: spacja poprawia słowo wpisane bez polskich znaków, gdy pasuje dokładnie jedno słowo ze słownika (`zrobic` zamienia się w `zrobić`). Słowa niejednoznaczne (`zle`, `zeby`), poprawne słowa, wielkie litery, adresy i tryb incognito są pomijane.
- **Polskie znaki po przytrzymaniu**: na polskiej klawiaturze przytrzymanie litery od razu wpisuje ą ć ę ł ń ó ś ź ż, bez dymku. Można to wyłączyć w ustawieniach klawiatury.
- Motyw **Retro (okrągłe klawisze)**, teraz domyślny: płaskie ciepłe grafitowe tło, całkiem okrągłe klawisze, bursztynowe akcenty.
- Czystszy słownik polski (30 000 słów z NKJP, CC BY 4.0) zastępuje listę z OpenSubtitles.

## Co było nowe w 0.2.0

- **Nowa baza: FlorisBoard 0.5.0-rc02.** Wcześniejsze wydania (0.1.x) powstały na gałęzi rozwojowej 0.6, w której
  **w ogóle nie ma pisania gestami**. Wcześniejszy README twierdził inaczej i było to nieprawdą. Ta baza ma działający
  silnik pisania gestami.
- **Domyślnie polski**: układ QWERTY `pl-PL` z ą ć ę ł ń ó ś ź ż w dymkach długiego naciśnięcia oraz wbudowany
  słownik polski (30 000 słów, NKJP, CC BY 4.0). Napędza podpowiedzi słów i dopasowanie słów przy pisaniu gestami. Angielski nadal działa.
- **Minimalistyczne motywy**: *Cyborg Minimal* i *Cyborg Minimal (borderless)* mają tę samą szaro-pomarańczową paletę
  i pomarańczową ścieżkę gestów na płaskim, ciemnym tle.
- Kod wersji jest wyższy niż w 0.1.3, więc instaluje się jako aktualizacja.

## Co dodano do FlorisBoard

- **Motywy** „Cyborg Minimal" i wariant bez obramowań: ciemne, prawie nieprzezroczyste klawisze,
  litery o średniej grubości, spacja i Enter w kształcie pigułki, pomarańczowy stan wciśnięcia, akcenty i **ścieżka gestów**.
  Wybierzesz je w ustawieniach motywu klawiatury.
- **Ikona i nazwa**: adaptacyjna ikona launchera (pomarańczowy klawisz z znakiem zachęty `>_`, z wersją monochromatyczną),
  aplikacja nazywa się *CyborgBoard* (patrz [docs/BRAND.md](docs/BRAND.md)).
- **Mechaniczne dźwięki pisania**: cztery syntetyzowane próbki (klawisz, spacja, Enter, Backspace)
  w `app/src/main/res/raw/cyb_*.wav`, odtwarzane przez `SoundPool` z lekką losową zmianą wysokości.
  Włączysz je w ustawieniach opinii przy pisaniu.
- **Układ Programmer i panel Termux**: Esc / Tab / Ctrl / Alt / strzałki nad QWERTY oraz klawisz **Cmd** z komendami,
  które możesz edytować (patrz 0.5.1 i 0.5.2 wyżej).
- **Słownik polski i domyślny układ polski** (patrz wyżej).
- Reszta (pisanie gestami, schowek, emoji, tryb jednej ręki, zmiana rozmiaru itd.) pochodzi z FlorisBoard.

Pliki motywów: `app/src/main/assets/ime/theme/org.florisboard.themes/stylesheets/` (motywy Cyborg to `floris_cyborg_minimal*.json`).

## Instalacja

1. Pobierz `CyborgBoard-<wersja>.apk` z [najnowszego wydania](https://github.com/pi0trdotsys/cyborgboard/releases/latest) albo zbuduj go (poniżej).
2. Skopiuj plik na telefon, otwórz go i zezwól na instalację z tego źródła.
3. Włącz klawiaturę w ustawieniach Androida, a w jej ustawieniach wybierz motyw (np. **Cyborg Minimal**). Wydanie ma ten sam identyfikator aplikacji co wcześniejsze wersje, więc instaluje się jako aktualizacja.

APK z wydania jest zminimalizowany i podpisany kluczem debugowym (nie nadaje się do Google Play). Ma identyfikator
aplikacji `dev.patrickgold.florisboard`, więc zastępuje zwykłego FlorisBoard; zwykły build `assembleDebug` ma
`dev.patrickgold.florisboard.debug` i instaluje się obok.

## Budowanie

Wymagania: JDK 21, Android SDK, NDK i CMake wymagane przez projekt oraz Rust z celem
`aarch64-linux-android`. **Najłatwiej na Linuksie lub w WSL**; na Windowsie Rust wymaga Visual Studio
Build Tools (`link.exe`). Trzymaj krótką ścieżkę projektu (Windows ma limit 260 znaków).

```bash
echo "sdk.dir=$HOME/android-sdk" > local.properties
./gradlew assembleBenchmark      # ten sam zminimalizowany APK, który trafia do wydań
# APK: app/build/outputs/apk/benchmark/
./gradlew :app:testDebugUnitTest # testy jednostkowe (uruchamia je też CI)
```

GitHub Actions (`.github/workflows/android.yml`) uruchamia testy jednostkowe i buduje APK przy każdym pushu i pull requeście.

## Stan projektu

Przetestowane ręcznie na jednym prawdziwym telefonie (Android 15, arm64): korekta literówek i jej cofanie, pisanie
gestami, układ Programmer (Esc, Tab, Ctrl, Alt, strzałki) i panel komend Termux. Nie sprawdzone na urządzeniu:
dźwięki na słuch (są syntetyzowane i mogą wymagać strojenia) oraz każdy z motywów. Nie ma modelu gramatyki;
korekta opiera się na słowniku, pomyłkach na sąsiednie klawisze i na tym, czego ją nauczysz. Tylko arm64-v8a.

## Autorzy i licencja

Na bazie [FlorisBoard](https://github.com/florisboard/florisboard) (Patrick Goldinger i współautorzy),
licencja Apache-2.0 (zob. [LICENSE](LICENSE)). Oryginalny README: [docs/UPSTREAM-README.md](docs/UPSTREAM-README.md).
Lista słów polskich: Podkorpus Milionowy NKJP 1.2 (Konsorcjum NKJP), CC BY 4.0, zob. `app/src/main/assets/ime/dict/README-pl.md`.
Projekt nie jest powiązany z FlorisBoard ani z Google.
