#!/usr/bin/env python3
"""Generates the CyborgBoard colour themes (Snygg stylesheets) from floris_retro.json.

Usage: python utils/gen_themes.py   (run from the repo root; edits stylesheets/ and extension.json)
Each theme is a palette + key shape (+ optional monospace font). Contrast is checked (WCAG) and the
script fails when letters are below 7:1 or accent text below 4.5:1.
"""
import json, os, sys
D = os.path.join('app', 'src', 'main', 'assets', 'ime', 'theme', 'org.florisboard.themes')
PILL, SOFT, SQUARE, KEYCAP = ('rounded-corner(50%, 50%, 50%, 50%)', 'rounded-corner(14dp, 14dp, 14dp, 14dp)',
                              'rounded-corner(3dp, 3dp, 3dp, 3dp)', 'rounded-corner(8dp, 8dp, 8dp, 8dp)')

# id, label, night, bg, bg2(smartbar), key, text, accent, on_accent, hint, shape, mono
T = [
 ('floris_matrix', 'Matrix (green phosphor)', True, '#020a04', '#010603', '#0b1c10', '#39ff6a', '#00e055', '#001a08', '#2fbf55', SQUARE, True),
 ('floris_amber', 'Amber terminal', True, '#140d00', '#0e0900', '#251700', '#ffb000', '#ff9a00', '#1a0f00', '#c98a00', SQUARE, True),
 ('floris_synthwave', 'Synthwave', True, '#170a2b', '#12071f', '#2b1650', '#f5e9ff', '#ff2d95', '#1a0010', '#b9a2e6', PILL, False),
 ('floris_neon', 'Cyberpunk neon', True, '#08080f', '#05050a', '#14142a', '#e6faff', '#fcee0a', '#141400', '#8fb4c4', SOFT, False),
 ('floris_blueprint', 'Blueprint', True, '#0a2342', '#071a31', '#123a66', '#e3f2ff', '#8dd3ff', '#04213a', '#9cc4e8', SQUARE, True),
 ('floris_gameboy', 'Handheld green', True, '#0f380f', '#0a280a', '#2a5a2a', '#f8ffd9', '#9bbc0f', '#0f380f', '#cfe58a', SQUARE, True),
 ('floris_dracula', 'Dracula', True, '#1e1f29', '#191a23', '#343746', '#f8f8f2', '#bd93f9', '#1b1030', '#b4b7c9', SOFT, False),
 ('floris_nord', 'Nord', True, '#242933', '#1d222b', '#3b4252', '#eceff4', '#88c0d0', '#0c2530', '#b8c2d4', SOFT, False),
 ('floris_gruvbox', 'Gruvbox', True, '#1d2021', '#171919', '#3c3836', '#ebdbb2', '#fabd2f', '#2a1d00', '#bdae93', SOFT, True),
 ('floris_solarized', 'Solarized dark', True, '#00212b', '#001a22', '#073642', '#c5d1d1', '#b58900', '#1a1300', '#93a1a1', SOFT, False),
 ('floris_8008', 'Keycaps 8008', True, '#2a2c31', '#212328', '#c4c8ce', '#23262b', '#ff5a1f', '#1c0a02', '#4a4e55', KEYCAP, False),
 ('floris_olivia', 'Keycaps Olivia', True, '#1b1b1f', '#151518', '#f0c6d2', '#2a1d22', '#4a4a52', '#ffffff', '#5e4650', KEYCAP, False),
 ('floris_paper', 'Paper (light)', False, '#e9e4d8', '#ded8c9', '#fbf8f0', '#1f1d1a', '#c2410c', '#ffffff', '#5a554b', SOFT, False),
 ('floris_tokyo', 'Tokyo Night', True, '#16161e', '#101015', '#24283b', '#c0caf5', '#7aa2f7', '#0d1530', '#9aa5ce', SOFT, False),
 ('floris_catppuccin', 'Catppuccin Mocha', True, '#181825', '#11111b', '#313244', '#cdd6f4', '#cba6f7', '#1a1030', '#a6adc8', PILL, False),
 ('floris_monokai', 'Monokai', True, '#1e1f1c', '#171815', '#34352f', '#f8f8f2', '#a6e22e', '#10200a', '#b8b8aa', SQUARE, True),
 ('floris_rosepine', 'Rose Pine', True, '#191724', '#13111c', '#26233a', '#e0def4', '#ebbcba', '#2a1618', '#a9a4c4', PILL, False),
 ('floris_win95', 'Windows 95', False, '#005f5f', '#c0c0c0', '#c0c0c0', '#000000', '#000080', '#ffffff', '#303030', SQUARE, False),
 ('floris_c64', 'Commodore 64', True, '#352879', '#2a2061', '#4a3d9a', '#ffffff', '#70a4b2', '#0a1a22', '#c9c0ff', SQUARE, True),
 ('floris_hotdog', 'Hot dog stand', True, '#8a0000', '#6a0000', '#ffe400', '#000000', '#ffffff', '#8a0000', '#3a3000', SQUARE, True),
]

def lum(h):
    h = h.lstrip('#'); r, g, b = [int(h[i:i+2], 16) / 255 for i in (0, 2, 4)]
    f = lambda c: c / 12.92 if c <= .03928 else ((c + .055) / 1.055) ** 2.4
    return .2126 * f(r) + .7152 * f(g) + .0722 * f(b)
def cr(a, b):
    la, lb = sorted((lum(a), lum(b)), reverse=True); return (la + .05) / (lb + .05)
def mix(a, b, t):
    a = a.lstrip('#'); b = b.lstrip('#')
    return '#' + ''.join('%02x' % round(int(a[i:i+2], 16) * (1 - t) + int(b[i:i+2], 16) * t) for i in (0, 2, 4))

base = json.load(open(os.path.join(D, 'stylesheets', 'floris_retro.json'), encoding='utf-8'))
ext = json.load(open(os.path.join(D, 'extension.json'), encoding='utf-8'))
ext['themes'] = [t for t in ext['themes'] if not t['id'] in {x[0] for x in T}]
bad = False
BGTEXT = {'floris_8008': '#e8e9ec', 'floris_olivia': '#f6e9ee', 'floris_win95': '#ffffff', 'floris_hotdog': '#ffe400'}
for (tid, label, night, bg, bg2, key, text, acc, onacc, hint, shape, mono) in reversed(T):
    bgtext = BGTEXT.get(tid, text)
    # checks
    for name, a, b, need in (('letters', text, key, 7), ('smartbar text', BGTEXT.get(tid, text), bg, 7), ('hint', hint, key, 4.5),
                             ('accent text', onacc, acc, 4.5)):
        c = cr(a, b)
        if c < need: print('LOW CONTRAST', tid, name, round(c, 2), '<', need); bad = True
    d = json.loads(json.dumps(base))
    df = d['@defines']
    sec = mix(acc, '#ffffff', .25)
    df.update({'--primary': acc, '--primary-variant': mix(acc, bg, .4), '--secondary': sec, '--secondary-variant': mix(acc, bg, .6),
               '--background': bg, '--background-variant': bg2, '--surface': key, '--surface-variant': mix(key, text, .15),
               '--popup-surface': key + 'ff', '--focused-popup-surface': acc, '--drag-marker': acc,
               '--one-hand-background': mix(bg, text, .12), '--one-hand-foreground': bgtext, '--on-primary': onacc,
               '--on-background': bgtext, '--on-surface': text, '--on-surface-variant': hint, '--key-border': '#00000000',
               '--shape': shape, '--shape-variant': 'rounded-corner(16dp, 16dp, 16dp, 16dp)'})
    k = d['key']; k['shape'] = shape; k['margin'] = '3dp 3dp'
    if mono: k['font-family'] = 'monospace'
    if shape == KEYCAP: k['shadow-elevation'] = '2dp'
    d['key:pressed'] = {'background': 'var(--primary)', 'foreground': 'var(--on-primary)'}
    for sel in ('key[code=10]', 'key[code=10]:pressed', 'key[code=32]'):
        d[sel]['shape'] = shape if shape != PILL else PILL
    d['key[code=10]']['foreground'] = 'var(--on-primary)'
    d['key[code=32]']['foreground'] = 'var(--on-surface-variant)'
    d['smartbar-candidate-word']['foreground'] = 'var(--on-background)'
    json.dump(d, open(os.path.join(D, 'stylesheets', tid + '.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    ext['themes'].insert(1, {'id': tid, 'label': label, 'authors': ['cyborgboard'], 'isNight': night})
# Variants with a background picture (dim, so letters stay readable: keys keep their opaque colour).
IMG = {'floris_matrix': 'bg_matrix.jpg', 'floris_blueprint': 'bg_blueprint.jpg', 'floris_synthwave': 'bg_synthwave.jpg',
       'floris_amber': 'bg_circuit.jpg'}
for (tid, label, night, bg, bg2, *_rest) in [t for t in T if t[0] in IMG]:
    d = json.load(open(os.path.join(D, 'stylesheets', tid + '.json'), encoding='utf-8'))
    d['window']['background-image'] = 'uri(`flex:/images/%s`)' % IMG[tid]
    d['window']['content-scale'] = 'crop'
    d['smartbar']['background'] = bg2 + 'f2'
    nid = tid + '_img'
    json.dump(d, open(os.path.join(D, 'stylesheets', nid + '.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    ext['themes'] = [t for t in ext['themes'] if t['id'] != nid]
    ext['themes'].insert(2, {'id': nid, 'label': label + ' + background', 'authors': ['cyborgboard'], 'isNight': night})
json.dump(ext, open(os.path.join(D, 'extension.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
# Preview swatches for the quick-settings theme picker: id, label, background, key, text, accent
MANUAL = [('floris_retro', 'Retro (round keys)', '#1b1a18', '#2b2a27', '#f5f0e6', '#e8a33d'),
          ('floris_cyborg_minimal', 'Cyborg Minimal', '#121315', '#1b1d21', '#ffffff', '#ff7a1a'),
          ('floris_cyborg', 'Cyborg (robot)', '#121315', '#1b1d21', '#ffffff', '#ff7a1a')]
rows = list(MANUAL) + [(t[0], t[1], t[3], t[5], t[6], t[7]) for t in T] + \
       [(t[0] + '_img', t[1] + ' + background', t[3], t[5], t[6], t[7]) for t in T if t[0] in IMG]
kt = os.path.join('app', 'src', 'main', 'kotlin', 'dev', 'patrickgold', 'florisboard', 'app', 'settings', 'ThemePreviewColors.kt')
with open(kt, 'w', encoding='utf-8', newline='\n') as f:
    f.write('// Generated by utils/gen_themes.py - do not edit.\npackage dev.patrickgold.florisboard.app.settings\n\n')
    f.write('class ThemePreview(val id: String, val label: String, val background: Long, val key: Long, val text: Long, val accent: Long)\n\n')
    f.write('val THEME_PREVIEWS = listOf(\n')
    for i, l, b, k, tx, a in rows:
        c = lambda h: '0xFF' + h.lstrip('#').upper()
        f.write('    ThemePreview("%s", "%s", %s, %s, %s, %s),\n' % (i, l, c(b), c(k), c(tx), c(a)))
    f.write(')\n')
print('wrote', len(T), 'themes'); sys.exit(1 if bad else 0)
