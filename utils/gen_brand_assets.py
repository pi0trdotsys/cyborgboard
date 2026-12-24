#!/usr/bin/env python3
"""Generates the CyborgBoard brand assets: the keycap launcher icon (adaptive layers + legacy mipmaps),
the store/README icon and the README keyboard mockups (Polish, and glide typing also in English).

Usage: python utils/gen_brand_assets.py   (run from the repo root; needs Pillow)
Palette: see docs/BRAND.md.
"""
import math, os
from PIL import Image, ImageChops, ImageDraw, ImageFont, ImageFilter

GRAPHITE, STEEL, STEEL_HI, ORANGE, ORANGE_HI, ORANGE_DK = (
    '#121315', '#1b1d21', '#2d2f34', '#ff7a1a', '#ff9a4d', '#b8530e')
RES = os.path.join('app', 'src', 'main', 'res')
SS = 4  # supersampling


def rr(d, box, r, **kw):
    d.rounded_rectangle(box, radius=r, **kw)


def keycap_layers(px):
    """Returns (background, foreground, monochrome) RGBA images of px*px for the 108dp adaptive canvas."""
    s = px * SS / 108.0
    S = px * SS
    f = lambda *v: tuple(x * s for x in v)

    bg = Image.new('RGBA', (S, S), GRAPHITE)
    d = ImageDraw.Draw(bg)
    for i in range(-4, 14):  # faint diagonal "brushed metal" lines
        d.line(f(i * 9 - 10, 0, i * 9 + 100, 108), fill='#17181b', width=int(s * 1.2))

    def cap(d, glyph_fill, skirt, top, dish, gap=0.0, glyph_clear=False):
        rr(d, f(27, 40, 81, 80), 11 * s, fill=skirt)                      # skirt (front face)
        rr(d, f(33, 27 + gap, 75, 68), 9 * s, fill=top)                   # top face
        if dish:
            rr(d, f(37, 31 + gap, 71, 63), 6 * s, fill=dish)              # concave dish

    fg = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(fg)
    shadow = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    rr(sd, f(27, 45, 81, 84), 11 * s, fill=(0, 0, 0, 110))
    fg.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(2.2 * s)))
    d = ImageDraw.Draw(fg)
    cap(d, GRAPHITE, ORANGE_DK, ORANGE, ORANGE_HI)
    rr(d, f(37, 31, 71, 63), 6 * s, fill=ORANGE)
    d.line(f(40, 32.2, 68, 32.2), fill='#ffc08f', width=int(s * 1.1))   # rim highlight
    w = int(s * 5)
    pts = [f(46, 40), f(55, 47.5), f(46, 55)]
    d.line(pts, fill=GRAPHITE, width=w, joint='curve')
    for p in (pts[0], pts[2]):
        d.ellipse((p[0] - w / 2, p[1] - w / 2, p[0] + w / 2, p[1] + w / 2), fill=GRAPHITE)
    d.line(f(58, 56, 66, 56), fill=GRAPHITE, width=w)
    for p in (f(58, 56), f(66, 56)):
        d.ellipse((p[0] - w / 2, p[1] - w / 2, p[0] + w / 2, p[1] + w / 2), fill=GRAPHITE)

    mono = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(mono)
    rr(d, f(27, 41, 81, 80), 11 * s, fill='#000000')
    top = Image.new('L', (S, S), 0)
    td = ImageDraw.Draw(top)
    rr(td, f(33, 27, 75, 68), 9 * s, fill=255)
    mono.paste('#000000', mask=top)
    # carve the legend (transparent) into the top face
    carve = Image.new('L', (S, S), 0)
    cd = ImageDraw.Draw(carve)
    cd.line(pts, fill=255, width=w, joint='curve')
    for p in (pts[0], pts[2]):
        cd.ellipse((p[0] - w / 2, p[1] - w / 2, p[0] + w / 2, p[1] + w / 2), fill=255)
    cd.line(f(58, 56, 66, 56), fill=255, width=w)
    for p in (f(58, 56), f(66, 56)):
        cd.ellipse((p[0] - w / 2, p[1] - w / 2, p[0] + w / 2, p[1] + w / 2), fill=255)
    # gap line between top face and skirt
    gapm = Image.new('L', (S, S), 0)
    gd = ImageDraw.Draw(gapm)
    rr(gd, f(33 - 3, 27 - 3, 75 + 3, 68 + 3), 11 * s, outline=255, width=int(s * 2.4))
    a = mono.getchannel('A')
    a = ImageChops.subtract(a, carve)
    a = ImageChops.subtract(a, gapm)
    mono.putalpha(a)

    out = lambda im: im.resize((px, px), Image.LANCZOS)
    return out(bg), out(fg), out(mono)


def mask(px, shape):
    m = Image.new('L', (px * SS, px * SS), 0)
    d = ImageDraw.Draw(m)
    box = (0, 0, px * SS - 1, px * SS - 1)
    if shape == 'round':
        d.ellipse(box, fill=255)
    else:
        rr(d, box, 0.22 * px * SS, fill=255)
    return m.resize((px, px), Image.LANCZOS)


def legacy_icon(px, shape):
    big = 4 * px  # render at high-res and downscale
    bg, fg, _ = keycap_layers(big)
    # the legacy icon shows the central 72/108 of the canvas, slightly enlarged
    full = bg.copy()
    full.alpha_composite(fg)
    c = int(big * 0.14)
    full = full.crop((c, c, big - c, big - c)).resize((px, px), Image.LANCZOS)
    full.putalpha(mask(px, shape))
    return full


def write_icons():
    dr = os.path.join(RES, 'drawable-nodpi')
    bg, fg, mono = keycap_layers(432)
    bg.convert('RGB').save(os.path.join(dr, 'ic_cyborg_background.png'))
    fg.save(os.path.join(dr, 'ic_cyborg_foreground.png'))
    mono.save(os.path.join(dr, 'ic_cyborg_monochrome.png'))
    sizes = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}
    for dens, px in sizes.items():
        for var in ('stable', 'beta', 'debug'):
            legacy_icon(px, 'square').save(os.path.join(RES, 'mipmap-' + dens, 'ic_app_icon_%s.png' % var))
            legacy_icon(px, 'round').save(os.path.join(RES, 'mipmap-' + dens, 'ic_app_icon_%s_round.png' % var))
    store = legacy_icon(512, 'square')
    store.save(os.path.join('docs', 'images', 'icon.png'))
    for p in ('fastlane/metadata/android/en-US/images/icon.png', 'fastlane/metadata/androidbeta/en-US/images/icon.png'):
        if os.path.exists(p):
            store.save(p)


# ---- README mockups -------------------------------------------------------------------------
def symfont(size):
    for n in ('seguisym.ttf', 'DejaVuSans.ttf', 'Arial Unicode.ttf'):
        try:
            return ImageFont.truetype(n, size)
        except OSError:
            pass
    return ImageFont.load_default()


def font(size, bold=False):
    for n in (['segoeuib.ttf', 'arialbd.ttf'] if bold else ['segoeui.ttf', 'arial.ttf']) + ['DejaVuSans.ttf', 'Arial.ttf']:
        try:
            return ImageFont.truetype(n, size)
        except OSError:
            pass
    return ImageFont.load_default()


def keyboard_mockup(path, glide=None, cands=('hej', 'hej,', 'hejka'), space='POLSKI'):
    W, H = 1080, 790
    im = Image.new('RGB', (W, H), GRAPHITE)
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, W, 96), fill='#0e0f11')
    for i, c in enumerate(cands):
        cx = 180 + i * 360
        d.text((cx, 50), c, font=font(34), fill=ORANGE if i == 1 else 'white', anchor='mm')
        if i:
            d.line((i * 360, 28, i * 360, 68), fill=STEEL_HI, width=2)
    centers = {}

    def key(x, y, w, h, label, fnt=None, fill=STEEL, fg='white', r=22):
        rr(d, (x, y, x + w, y + h), r, fill=fill, outline=STEEL_HI, width=2)
        d.text((x + w / 2, y + h / 2), label, font=fnt or font(46), fill=fg, anchor='mm')
        centers[label] = (x + w / 2, y + h / 2)

    kw, kh = 92, 150
    for i, c in enumerate('qwertyuiop'):
        key(12 + i * 107.5, 120, kw, kh, c)
        d.text((12 + i * 107.5 + kw - 16, 140), str((i + 1) % 10), font=font(18), fill='#8a8d93', anchor='mm')
    for i, c in enumerate('asdfghjkl'):
        key(65 + i * 107.5, 285, kw, kh, c)
    key(12, 450, 130, kh, '')
    d.polygon([(77, 495), (52, 527), (68, 527), (68, 552), (86, 552), (86, 527), (102, 527)], outline='white', width=3)
    for i, c in enumerate('zxcvbnm'):
        key(165 + i * 107.5, 450, kw, kh, c)
    key(940, 450, 130, kh, '')
    d.polygon([(965, 525), (990, 497), (1042, 497), (1042, 553), (990, 553)], outline='white', width=3)
    d.line((1000, 512, 1026, 538), fill='white', width=3)
    d.line((1026, 512, 1000, 538), fill='white', width=3)
    key(12, 613, 138, kh, '?123', font(34))
    key(165, 613, 92, kh, ',')
    key(273, 613, 535, kh, space, font(26), r=75, fg='#9a9da3')
    key(823, 613, 92, kh, '.')
    d.ellipse((930, 613, 1070, 763), fill=ORANGE)
    d.text((1000, 688), '↵', font=symfont(56), fill=GRAPHITE, anchor='mm')
    if glide:
        pts = [centers[c] for c in glide]
        for a, b, col, w in ((0, len(pts), '#8f4511', 16),):
            d.line(pts, fill=ORANGE, width=14, joint='curve')
        x, y = pts[-1]
        d.ellipse((x - 20, y - 20, x + 20, y + 20), fill=ORANGE, outline='white', width=4)
    im.save(path)


def main():
    write_icons()
    keyboard_mockup(os.path.join('docs', 'images', 'keyboard.png'))
    keyboard_mockup(os.path.join('docs', 'images', 'glide-typing.png'), glide=list('mechanik'),
                    cands=('mechanik', 'mechaniczny', 'mechaniki'))
    keyboard_mockup(os.path.join('docs', 'images', 'glide-typing-en.png'), glide=list('mechanic'),
                    cands=('mechanics', 'mechanic', 'mechanical'), space='ENGLISH')


if __name__ == '__main__':
    main()
