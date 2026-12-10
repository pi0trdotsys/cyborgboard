# Słownik polski (`pl.json`) / Polish dictionary

## Źródło / Source

Słownik zbudowany z **NKJP Podkorpus Milionowy 1.2** — ręcznie anotowanego,
milionowego podkorpusu Narodowego Korpusu Języka Polskiego.

- Pobieranie / Download:
  `https://language.ipipan.waw.pl/resources/2012-01-national-corpus-of-polish/NKJP-PodkorpusMilionowy-1.2.tar.gz`
- SHA-256 pobranego archiwum / SHA-256 of the downloaded archive:
  `1ad87f5a653bf30c986bd791fa64d0b93989f8056887dbc28957596747ef953e`
- Licencja / Licence: **CC BY 4.0**
  (strona projektu IPI PAN: „available on CC-BY licence (NKJP tagset)”;
  wersja 4.0 potwierdzona przez konsorcjum NKJP).
- Autorstwo / Attribution: **NKJP Consortium (IPI PAN, IJP PAN, PWN,
  University of Łódź)**. Niniejszy plik jest utworem zależnym
  (lista frekwencyjna) na licencji CC BY 4.0 — przy redystrybucji
  zachowaj to uznanie autorstwa.

## Budowa / Build

Generator: `utils/build-polish-dict.py` (repo root):

```sh
python3 utils/build-polish-dict.py <rozpakowany-korpus-NKJP> [pl.json]
```

## Format

Taki sam jak `data.json`: `{"słowo": częstość}`, częstość 0–255,
posortowane malejąco po częstości. Częstość to logarytmiczna skala
liczby wystąpień w korpusie (najczęstsze słowo: 255).

## Zawartość / Contents

- **30 000** form wyrazowych, **~489 KB**.
- Tokenizacja tekstu `<ab>` z `text.xml`; token = ciąg liter polskich/łacińskich.
- Zachowane formy: liczba wystąpień ≥ 3; formy pisane wielką literą
  w większości wystąpień odrzucone (prawdopodobnie nazwy własne —
  autokorekta nigdy nie poprawia nazw własnych).
- Usunięte błędne formy bez ogonków: forma bez znaków diakrytycznych
  jest odrzucana, gdy jej odpowiednik z ogonkami jest ≥ 10× częstszy
  (np. `sie`, `juz`, `sa`, `tez`, `bedzie` — tak ludzie piszą w czatach;
  bez tej reguły blokowałyby poprawkę `sie` → `się`).
  Świadomy kompromis: reguła usuwa też kilka rzadkich, ale poprawnych
  form (`sad` [sad] → `sąd`, `sadu` → `sądu`, `chwile` [l. mn. od
  `chwila`] → `chwilę`, `piec` [piec] → `pięć`, `twierdza` → `twierdzą`);
  odpowiednik z ogonkami jest w każdym przypadku > 10× częstszy.
- Nazwy własne (`Łódź`, `Warszawa`) celowo nie występują w słowniku.

## Do czego służy / Purpose

Tylko jednoznaczna autokorekta diakrytyków na spacji
(`zrobic` → `zrobić`, `ktory` → `który`) — zob.
`LatinLanguageProvider` i `DiacriticAutocorrect`. Pełny silnik sugestii
i sprawdzania pisowni to osobny krok (milestone c).

## Rozszerzenie / Extension (0.4.0)

`pl.json` zawiera teraz ok. 88 000 słów: 30 000 słów NKJP (CC BY 4.0, jak wyżej) uzupełnionych słowami
z listy częstości **FrequencyWords** (Hermit Dave, 2018, `pl_full.txt`, oparta na OpenSubtitles) w wersji
z progiem co najmniej 100 wystąpień, bez form bez ogonków, które w korpusie są literówkami.
Ta część jest na licencji **CC BY-SA 4.0**; plik `pl.json` jako zbiór danych podlega więc również tej licencji
(kod aplikacji pozostaje na Apache-2.0). Generator: `utils/build-polish-dict.py`.

The merged `pl.json` (about 88,000 words) combines the NKJP words with the FrequencyWords list
(OpenSubtitles-based, CC BY-SA 4.0). The data file is therefore also available under CC BY-SA 4.0; the app code stays Apache-2.0.
