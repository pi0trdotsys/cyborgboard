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
