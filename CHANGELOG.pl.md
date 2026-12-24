# Historia zmian

[🇬🇧 English](CHANGELOG.md) · 🇵🇱 Polski

Co zmieniło się w kolejnych wersjach [CyborgBoard](README.pl.md), od najnowszej. Pliki do pobrania są na [stronie wydań](https://github.com/pi0trdotsys/cyborgboard/releases).

## Jeszcze niewydane

- **Nowy ekran startowy.** Ustawienia otwierają się krótką animacją: pomarańczowy klawisz się wciska, a znak zachęty sam się wpisuje. Na dole jest logo NullPointer Studio (Android 12 i nowsze). Znak studia jest też na końcu ekranu „Informacje o oprogramowaniu”.
- **Ustawienia w całości po polsku.** Dwa teksty w ustawieniach podpowiedzi były jeszcze po angielsku.

## 0.6.1 (2026-12-19)

- **Autokorekta na początku zdania.** Pierwsze słowo też jest teraz poprawiane. Nazwy takie jak Sopot czy Katowice zostają bez zmian.
- **Pisanie gestami korzysta z kontekstu.** Poprzednie słowo pomaga wybrać między podobnymi.
- **Mądra interpunkcja** (ustawienie, domyślnie włączone). Spacja wpisana przed `,` `.` `!` `?` znika, a spacja wpisana tuż po automatycznej jest pomijana, więc po kropce nie ma podwójnych odstępów.
- **Naprawione zawieszanie.** Po zimnym starcie klawiatura mogła nie pokazać klawiszy, a Android zgłaszał, że nie odpowiada.

## 0.6.0 (2026-12-10)

- **Pisownia ze słuchu.** Autokorekta zna pary o/u (ó/u), rz/ż i ch/h.
- **Kontekst.** Decyduje poprzednie słowo: `nie morze` zmienia się w `nie może`, `bardzo zle` w `bardzo źle`, a `nad morze` zostaje.
- **Mniej błędnych poprawek.** Komendy i angielskie słowa (git, docker, gradle i inne) zostają w spokoju. Podwojone litery (`kochamm`) i zamienione litery są poprawiane pewniej.
- **Około 230 nowych wbudowanych zwrotów** do kontekstu i podpowiedzi następnego słowa.
- **Ekran nauczonych słów.** Możesz przejrzeć, wyszukać, zapomnieć, udostępnić, wczytać ze schowka albo wyczyścić słowa, których klawiatura się nauczyła.
- **Test jakości.** Autokorekty pilnuje lista 382 polskich przykładów: zastosowano 138 ze 143 oczekiwanych poprawek (96%), niechcianych zmian było 2.

## 0.5.3 (2026-12-10)

- **Nowy wygląd.** Robot zniknął. Ikona aplikacji to pomarańczowy klawisz ze znakiem zachęty terminala (`>_`) na grafitowym tle, z warstwą monochromatyczną dla ikon tematycznych Androida 13.
- **Usunięto** motywy „Cyborg (robot)” i ich obraz tła. Motywy *Cyborg Minimal* zostają, a domyślny motyw to nadal *Retro (round keys)*.
- **Księga marki** w [docs/BRAND.md](docs/BRAND.md) (po angielsku): nazwa, hasło, opis, paleta i język. Grafikę generuje `utils/gen_brand_assets.py`.

## 0.5.2 (2026-12-10)

- **Panel komend Termuxa.** Układ programisty ma klawisz **Cmd**, który otwiera panel z komendami (`ls -la`, `pkg install`, `git status` i inne). Dotknij jednej, aby ją wpisać.
- **Własne komendy.** Edytuj listę na nowym ekranie *Komendy Termux* (jedna komenda w wierszu, do 20, wklejanie ze schowka, przywracanie domyślnych) albo naciśnij **+** w panelu, aby zapisać tekst ze schowka jako komendę.

## 0.5.1 (2026-12-10)

- **Układ programisty działa.** Ctrl i Alt dotyczą następnego klawisza (świecą, dopóki go nie naciśniesz) i działają z literami, cyframi i strzałkami, na przykład Ctrl+A. Esc i Tab wysyłają prawdziwe zdarzenia klawiszy, a podpowiedzi cyfr nie nachodzą już na górny rząd.
- **Cofanie poprawki działa.** Backspace tuż po autokorekcie przywraca wpisane słowo i zapamiętuje je jako zamierzone.

## 0.5.0 (2026-12-10)

- **Korekta literówek**, nie tylko brakujących polskich znaków: sąsiednie klawisze, zamienione i podwojone litery (`ppozdrawiam` zmienia się w `pozdrawiam`, `dobrzee` w `dobrze`). Spacja stosuje poprawkę tylko wtedy, gdy to wyraźnie najlepsze dopasowanie. W innym razie słowo zostaje, a pasek podpowiedzi pokazuje możliwości.
- **Uczenie się.** Często wpisywane słowa są zapamiętywane. Cofnięcie poprawki jednym Backspace uczy oryginalnego słowa. W polach haseł, e-maili i adresów oraz w trybie incognito klawiatura niczego się nie uczy i nie poprawia.
- **Podpowiedzi następnego słowa** z wbudowanej listy zwrotów i Twojej historii. Pisanie gestami woli słowa pasujące do poprzedniego.
- **Szybkie ustawienia** na górze menu: wybór motywu z podglądem, pisanie gestami, podpowiedzi, wielkie litery, rząd cyfr, dźwięki i wibracje.
- **7 kolejnych motywów** (Tokyo Night, Catppuccin, Monokai, Rose Pine, Windows 95, Commodore 64, Hot dog stand) i 4 z obrazem (Matrix, Blueprint, Synthwave, płytka drukowana).
- **Dźwięki.** Odsłuch paczki w ustawieniach. Osobne dźwięki zakończonego gestu i zastosowanej poprawki.
- **Układ programisty.** Rząd z Esc, Tab, Ctrl, Alt i strzałkami nad QWERTY, symbole po przytrzymaniu.
- **CI.** GitHub Actions buduje APK i uruchamia testy jednostkowe.

## 0.4.0 (2026-12-10)

- **Poprawione pisanie gestami po polsku.** Litera `ł` nie miała klawisza w silniku gestów, więc słowa takie jak „właśnie” były źle dopasowywane.
- **Większy słownik polski**, około 88 000 słów, częściowo na licencji CC BY-SA 4.0. Zobacz [README-pl.md](app/src/main/assets/ime/dict/README-pl.md).
- **Mądrzejsza autokorekta.** Wybiera wyraźnie dominującą formę z polskimi znakami (`dziekuje` na `dziękuję`, `bede` na `będę`, `chce` na `chcę`), a słowa niejednoznaczne (`zle`) i krótkie poprawne (`ze`, `te`) zostawia.
- **10 paczek dźwięków** wygenerowanych od zera: przełączniki niebieskie, brązowe i czerwone, Topre, maszyna do pisania, terminal retro, sci-fi, bąbelki, 8-bit i Cyborg. Wybierzesz je w ustawieniach *Dźwięki & Wibracje*.
- **13 nowych motywów:** Matrix, Amber terminal, Synthwave, Cyberpunk neon, Blueprint, Handheld green, Dracula, Nord, Gruvbox, Solarized, Keycaps 8008, Keycaps Olivia i Paper (jasny).

## 0.3.0 (2026-12-10)

- **Polska autokorekta.** Spacja poprawia słowo wpisane bez polskich znaków, gdy pasuje dokładnie jedno słowo ze słownika (`zrobic` zmienia się w `zrobić`). Słowa niejednoznaczne (`zle`, `zeby`), poprawne słowa, wielkie litery, adresy stron i tryb incognito są pomijane.
- **Polskie znaki po przytrzymaniu.** Na polskiej klawiaturze przytrzymanie litery od razu wpisuje ą ć ę ł ń ó ś ź ż, bez dymku. Możesz to wyłączyć w ustawieniach klawiatury.
- **Nowy domyślny motyw *Retro (round keys)*:** płaskie, ciepłe i ciemne tło, całkiem okrągłe klawisze i bursztynowe akcenty.
- **Czystszy słownik polski:** 30 000 słów z NKJP (CC BY 4.0) zamiast listy z OpenSubtitles.

## 0.2.0 (2026-12-08)

- **Nowa baza: FlorisBoard 0.5.0-rc02.** Wydania 0.1.x powstały na gałęzi rozwojowej 0.6, w której w ogóle nie ma pisania gestami. Ówczesny README twierdził inaczej i to była nieprawda. Ta baza ma działający silnik gestów.
- **Domyślnie polski.** Polski (`pl-PL`) układ QWERTY z ą ć ę ł ń ó ś ź ż w dymkach po przytrzymaniu i wbudowany słownik polski (30 000 słów, NKJP, CC BY 4.0), używany w podpowiedziach i przy pisaniu gestami. Angielski nadal działa.
- **Minimalistyczne motywy:** *Cyborg Minimal* i *Cyborg Minimal (borderless)*, z tą samą szaro-pomarańczową paletą i pomarańczową ścieżką gestów na płaskim, ciemnym tle.
- Kod wersji jest wyższy niż w 0.1.3, więc wydanie instaluje się jako aktualizacja.
