#!/usr/bin/env python3
"""Synthesises the CyborgBoard sound packs from scratch (no recordings, no third-party samples).

Usage: python utils/gen_sound_packs.py [out_dir]   (default: app/src/main/res/raw)
Writes snd_<pack>_<kind>.wav for kind in key, space, enter, back. Requires numpy.
"""
import os, sys, wave
import numpy as np

R = 44100
rng = np.random.default_rng(7)

def t_(dur): return np.arange(int(R * dur)) / R

def env(n, a, d):
    t = np.arange(n) / R
    return np.exp(-t / d) * (1 - np.exp(-t / a))

def noise(dur, lo, hi, decay, attack=0.0003):
    n = int(R * dur); x = rng.standard_normal(n)
    X = np.fft.rfft(x); f = np.fft.rfftfreq(n, 1 / R); X[(f < lo) | (f > hi)] = 0
    return np.fft.irfft(X, n) * env(n, attack, decay)

def modes(dur, freqs, tau, amps=None, attack=0.0002):
    n = int(R * dur); t = np.arange(n) / R; out = np.zeros(n)
    amps = amps or [1.0] * len(freqs)
    for f, a in zip(freqs, amps):
        out += a * np.sin(2 * np.pi * f * t + rng.uniform(0, 6.28)) * np.exp(-t / tau)
    return out * (1 - np.exp(-t / attack))

def sweep(dur, f0, f1, decay, shape='lin'):
    n = int(R * dur); t = np.arange(n) / R
    f = f0 * (f1 / f0) ** (t / dur) if shape == 'exp' else f0 + (f1 - f0) * t / dur
    return np.sin(2 * np.pi * np.cumsum(f) / R) * env(n, 0.0004, decay)

def pulse(dur, f, duty, decay=None, vib=0.0):
    n = int(R * dur); t = np.arange(n) / R
    ph = (f * t + vib * np.sin(2 * np.pi * 6 * t)) % 1.0
    x = np.where(ph < duty, 1.0, -1.0)
    e = np.exp(-t / decay) if decay else np.ones(n)
    return x * e * np.minimum(1, t / 0.0015) * np.minimum(1, (dur - t) / 0.004)

def mix(*parts):
    n = max(len(p) + int(off * R) for p, off, g in parts); out = np.zeros(n)
    for p, off, g in parts:
        o = int(off * R); out[o:o + len(p)] += p * g
    return out

def finish(x, rms=0.13, peak=0.9):
    x = x - np.mean(x)
    g = min(rms / (np.sqrt(np.mean(x ** 2)) + 1e-9), peak / (np.max(np.abs(x)) + 1e-9))
    x = x * g
    x = np.concatenate([x, np.zeros(int(R * 0.01))]); x[-300:] *= np.linspace(1, 0, 300)
    return x

# ---------------------------------------------------------------- packs
def switch(click, thock, case, body, kind):
    """Mechanical switch model: actuation transient, bottom-out thock and case resonance."""
    s = {'key': 1.0, 'space': 1.5, 'enter': 1.3, 'back': 0.9}[kind]
    lowshift = {'key': 1.0, 'space': 0.62, 'enter': 0.8, 'back': 1.15}[kind]
    parts = []
    if click: parts += [(noise(.006, 2500, 9500, .0016), 0, click), (modes(.05, [4200, 5600], .006), 0.0008, click * .5)]
    parts += [(noise(.012, 400, 3200, .004), 0.004, thock * s),
              (modes(.09, [b * lowshift for b in body], .012 * s), 0.004, thock),
              (modes(.15, [c * lowshift for c in case], .03 * s), 0.003, thock * .6)]
    return mix(*parts)

def pack_blue(k):  return switch(1.3, .8, [210, 430], [880, 1700], k)
def pack_brown(k): return switch(.35, .9, [180, 360], [700, 1300], k)
def pack_red(k):   return switch(0, 1.0, [170, 340], [420, 760], k)
def pack_topre(k): return switch(0, 1.2, [120, 250], [260, 520], k)

def pack_typewriter(k):
    base = mix((noise(.012, 700, 6000, .004), 0, 1.0), (modes(.18, [2800, 3900, 5200], .03, [1, .6, .3]), 0.001, .5),
               (modes(.12, [95, 190], .035), 0.002, 1.1))
    if k == 'space': return mix((noise(.02, 300, 2500, .008), 0, .8), (modes(.2, [70, 140], .06), 0.002, 1.4))
    if k == 'back': return mix((noise(.008, 1500, 9000, .002), 0, 1.0), (modes(.1, [3300, 4500], .02), 0.001, .6), (modes(.1, [120], .02), 0.001, .8))
    if k == 'enter':
        return mix((base, 0, 1.0), (modes(.8, [2400, 4800, 7200], .22, [1, .5, .25]), 0.09, .7), (modes(.12, [100], .03), 0.09, .5))
    return base

def pack_terminal(k):
    f = {'key': 1500, 'space': 750, 'enter': 1100, 'back': 520}[k]
    if k == 'enter': return mix((pulse(.045, 880, .5, .03), 0, 1), (pulse(.07, 1320, .5, .04), 0.05, 1))
    if k == 'back': return pulse(.05, f, .5, .03) * 1.0
    return pulse(.03 if k == 'key' else .05, f, .5, .02)

def pack_scifi(k):
    if k == 'key':   return mix((sweep(.07, 1900, 2600, .02), 0, .8), (noise(.03, 3000, 8000, .008), 0, .3))
    if k == 'space': return mix((sweep(.18, 260, 140, .08), 0, 1.0), (sweep(.12, 1200, 700, .03), 0, .35))
    if k == 'enter': return mix((sweep(.12, 500, 1900, .06, 'exp'), 0, 1.0), (sweep(.2, 1900, 1900, .09), 0.1, .5), (noise(.05, 2000, 9000, .015), 0.01, .25))
    return mix((sweep(.09, 2300, 600, .03, 'exp'), 0, 1.0), (noise(.02, 2000, 7000, .006), 0, .3))

def pack_bubble(k):
    f0, f1, d = {'key': (500, 1300, .03), 'space': (260, 700, .06), 'enter': (380, 1500, .08), 'back': (1100, 450, .035)}[k]
    dur = d * 3.2; n = int(R * dur); t = np.arange(n) / R
    f = f0 * (f1 / f0) ** (t / dur)
    return np.sin(2 * np.pi * np.cumsum(f) / R) * env(n, 0.001, d)

def pack_gameboy(k):
    if k == 'key':   return pulse(.04, 988, .25, .03)
    if k == 'space': return pulse(.06, 440, .125, .05)
    if k == 'enter': return mix((pulse(.05, 523, .25, .04), 0, 1), (pulse(.05, 659, .25, .04), .05, 1), (pulse(.08, 784, .25, .06), .1, 1))
    return mix((pulse(.04, 392, .5, .03), 0, 1), (pulse(.05, 262, .5, .04), .04, 1))

def pack_cyborg(k):
    if k == 'key':   return mix((noise(.012, 2500, 9000, .003), 0, 1.0), (sweep(.05, 1800, 900, .012), 0.002, .35), (sweep(.07, 170, 110, .02), 0.006, .5), (noise(.02, 300, 1500, .006), 0.01, .4))
    if k == 'space': return mix((noise(.015, 1500, 6000, .004), 0, .7), (sweep(.14, 120, 70, .045), 0.003, 1.0), (noise(.05, 200, 900, .012), 0.004, .5), (sweep(.05, 900, 500, .01), 0.03, .2))
    if k == 'enter': return mix((noise(.012, 2000, 8000, .003), 0, .8), (sweep(.16, 150, 60, .05), 0.002, 1.0), (sweep(.06, 1200, 300, .015), 0.004, .5), (noise(.03, 400, 2500, .008), 0.07, .5))
    return mix((noise(.01, 3000, 10000, .002), 0, .8), (sweep(.08, 2400, 600, .014), 0, .5), (sweep(.08, 140, 90, .022), 0.004, .7))

PACKS = {'cyborg': pack_cyborg, 'blue': pack_blue, 'brown': pack_brown, 'red': pack_red, 'topre': pack_topre,
         'typewriter': pack_typewriter, 'terminal': pack_terminal, 'scifi': pack_scifi, 'bubble': pack_bubble,
         'gameboy': pack_gameboy}

def save(path, x):
    with wave.open(path, 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(R)
        w.writeframes((np.clip(x, -1, 1) * 32767).astype('<i2').tobytes())

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join('app', 'src', 'main', 'res', 'raw')
    os.makedirs(out, exist_ok=True)
    for name, fn in PACKS.items():
        for kind in ('key', 'space', 'enter', 'back'):
            save(os.path.join(out, f'snd_{name}_{kind}.wav'), finish(fn(kind)))
    print('wrote', len(PACKS) * 4, 'files to', out)
