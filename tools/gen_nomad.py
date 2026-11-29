#!/usr/bin/env python3
"""Trame del costume "Nomade" del protagonista: sciarpa di lana a righe con motivo a rombi (nm_scarf) e cotone indaco del turbante
con un giro ricamato in oro ogni quattro (nm_turban). Entrambe si ripetono senza giunture in orizzontale e in verticale.

Uso:  python3 tools/gen_nomad.py
"""
import os

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 256
rng = np.random.default_rng(7)


def tile_noise(n, octaves=5, seed=0):
    """Rumore che si ripete ai bordi: somma di onde con frequenze intere."""
    r = np.random.default_rng(seed)
    y, x = np.mgrid[0:n, 0:n] / n
    out = np.zeros((n, n))
    amp = 1.0
    for o in range(octaves):
        f = 2 ** (o + 1)
        for _ in range(6):
            kx, ky = r.integers(-f, f + 1, 2)
            ph = r.uniform(0, 2 * np.pi)
            out += amp * np.sin(2 * np.pi * (kx * x + ky * y) + ph)
        amp *= 0.55
    out -= out.min()
    return out / out.max()


def scarf():
    y, x = np.mgrid[0:N, 0:N] / N
    cols = np.array([(150, 38, 28), (150, 38, 28), (196, 140, 40), (222, 206, 166), (30, 42, 92), (150, 38, 28)], float)
    band = np.floor(y * len(cols)).astype(int) % len(cols)
    img = cols[band]
    # motivo a rombi: filo chiaro dove |fract(8u)-.5| + |fract(18v)-.5| vale circa 0.42
    d = np.abs((x * 8) % 1 - 0.5) + np.abs((y * 18) % 1 - 0.5)
    motif = np.clip(1 - np.abs(d - 0.42) / 0.05, 0, 1)
    img = img * (1 - motif[..., None] * 0.75) + np.array((214, 186, 120)) * motif[..., None] * 0.75
    # lana: righe della maglia e chiazze
    knit = 0.92 + 0.08 * np.sin(2 * np.pi * y * 64) ** 2
    blot = 0.86 + 0.24 * tile_noise(N, 5, 3)
    img = img * (knit * blot)[..., None]
    img += rng.normal(0, 5, img.shape)
    return np.clip(img, 0, 255).astype(np.uint8)


def turban():
    y, x = np.mgrid[0:N, 0:N] / N
    base = np.array((40, 54, 104), float)
    blot = 0.8 + 0.35 * tile_noise(N, 5, 11)
    weave = 0.93 + 0.07 * (np.sin(2 * np.pi * x * 96) * np.sin(2 * np.pi * y * 96)) ** 2
    img = base[None, None, :] * (blot * weave)[..., None]
    # un giro su quattro ricamato: fascia d'oro con losanghe e due bordini
    v = (y * 4) % 1
    k = np.floor(y * 4)
    emb = (k == 1) & (v > 0.32) & (v < 0.68)
    vv = (v - 0.32) / 0.36
    d = np.abs((x * 12) % 1 - 0.5) + np.abs(vv - 0.5)
    loz = (np.abs(d - 0.35) < 0.07) | (np.abs(vv - 0.5) < 0.06)
    edge = (np.abs(vv - 0.04) < 0.05) | (np.abs(vv - 0.96) < 0.05)
    gold = np.array((214, 166, 64), float)
    m = emb & (loz | edge)
    img[m] = gold * (0.85 + 0.25 * blot[m])[:, None]
    img[emb & ~m] *= 0.75
    img += rng.normal(0, 4, img.shape)
    return np.clip(img, 0, 255).astype(np.uint8)


for name, a in (("nm_scarf", scarf()), ("nm_turban", turban())):
    Image.fromarray(a, "RGB").save(os.path.join(RES, name + ".png"), optimize=True)
print("ok")
