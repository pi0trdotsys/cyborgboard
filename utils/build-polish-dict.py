#!/usr/bin/env python3
"""Builds app/src/main/assets/ime/dict/pl.json for CyborgBoard.

Inputs (not committed):
  --nkjp   the NKJP-based 30k word list (previous pl.json, CC BY 4.0)
  --freq   FrequencyWords pl_full.txt (OpenSubtitles 2018, CC BY-SA 4.0)
Output: JSON object word -> score (128..255, log-scaled frequency).

Rules for the OpenSubtitles words: only Polish letters, count >= --min-count, and a word typed
without diacritics is dropped when its diacritic form is clearly more frequent (a typo in the corpus).
"""
import argparse, json, math, re, unicodedata

def strip(w):
    w = w.replace('ł', 'l').replace('Ł', 'L')
    return ''.join(c for c in unicodedata.normalize('NFD', w) if unicodedata.category(c) != 'Mn')

ap = argparse.ArgumentParser()
ap.add_argument('--nkjp', required=True); ap.add_argument('--freq', required=True)
ap.add_argument('--out', required=True); ap.add_argument('--min-count', type=int, default=300)
a = ap.parse_args()

nkjp = json.load(open(a.nkjp, encoding='utf-8'))
cnt = {}
for line in open(a.freq, encoding='utf-8'):
    p = line.split()
    if len(p) != 2: continue
    w, c = p[0].lower(), int(p[1])
    if not re.fullmatch(r'[a-ząćęłńóśźż]+', w): continue
    if len(w) == 1 and w not in 'aiouwz': continue
    if len(w) > 20 or (len(w) > 2 and not re.search('[aeiouyąęó]', w)): continue
    cnt[w] = cnt.get(w, 0) + c

by_stripped = {}
for w, c in cnt.items():
    by_stripped.setdefault(strip(w), []).append((c, w))

keep = {}
for w, c in cnt.items():
    if c < a.min_count: continue
    s = strip(w)
    if s == w:  # no diacritics: drop if a diacritic variant is much more common (typo in corpus)
        best = max((cc for cc, ww in by_stripped[s] if ww != w), default=0)
        if best > 2 * c: continue
    keep[w] = c

mx = math.log(max(keep.values())); mn = math.log(min(keep.values()))
out = {w: int(round(128 + 127 * (math.log(c) - mn) / (mx - mn))) for w, c in keep.items()}
for w, sc in nkjp.items():          # NKJP words are vetted: always keep, take the higher score
    out[w] = max(sc, out.get(w, 0))
json.dump(out, open(a.out, 'w', encoding='utf-8'), ensure_ascii=False, separators=(',', ':'))
print(len(out), 'words')
