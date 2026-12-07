#!/usr/bin/env python3
"""Grotta sotterranea del 2D: cave_rock (casella di roccia viva, 96x96, si ripete senza giunture) e cave_bg (parete di fondo
scura con stalattiti, vene umide e qualche cristallo che brilla, 512x256, si ripete in orizzontale).

Uso:  python3 tools/gen_caves.py
"""
import os

import numpy as np
from PIL import Image, ImageFilter

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
rng = np.random.default_rng(12)


def tnoise(w, h, oct=5, seed=0):
    r = np.random.default_rng(seed)
    y, x = np.mgrid[0:h, 0:w]
    out = np.zeros((h, w)); amp = 1.0
    for o in range(oct):
        f = 2 ** (o + 1)
        for _ in range(5):
            kx, ky = r.integers(-f, f + 1), r.integers(-f, f + 1)
            out += amp * np.sin(2 * np.pi * (kx * x / w + ky * y / h) + r.uniform(0, 6.28))
        amp *= 0.55
    out -= out.min()
    return out / out.max()



def rock(name, mul, add=(0, 0, 0), vein=None, moss=None):
    n = tnoise(96, 96, 3, 3) * 0.6 + tnoise(96, 96, 6, 5) * 0.4             # forme grandi e grana fine
    cr = np.abs(tnoise(96, 96, 3, 9) - 0.5)
    crack = np.clip(1 - cr / 0.03, 0, 1)
    v = 0.17 + 0.2 * n - 0.1 * crack
    rgb = np.dstack([v * mul[0] + add[0], v * mul[1] + add[1], v * mul[2] + add[2]])
    hl = np.clip((n - np.roll(n, 3, axis=0)) * 2.2, 0, 0.09)               # luce da sopra sugli spigoli
    rgb = rgb + hl[..., None]
    if vein is not None:                                                    # vene che brillano nelle crepe (lava)
        rgb = rgb + crack[..., None] * np.array(vein)
    if moss is not None:                                                    # chiazze di muschio
        m = np.clip((tnoise(96, 96, 4, 13) - 0.55) * 4, 0, 1)
        rgb = rgb * (1 - m[..., None] * 0.6) + m[..., None] * np.array(moss) * 0.6
    rgb = np.clip(rgb, 0, 1)
    Image.fromarray((rgb * 255).astype(np.uint8), "RGB").save(os.path.join(RES, name + ".png"))


def wall(name, tint, glowc, base=0.1, span=0.16, low=False):
    global rng
    rng = np.random.default_rng(12)
    W, H = 512, 256
    n = tnoise(W, H, 6, 21)
    y, x = np.mgrid[0:H, 0:W]
    v = base + span * n
    v *= 0.75 + 0.25 * np.sin(2 * np.pi * x / W * 3 + n * 3)                # pieghe della roccia
    img = np.dstack([v * tint[0], v * tint[1], v * tint[2]])
    for _ in range(26):                                                     # stalattiti dall'alto
        cx, l, wdt = rng.uniform(0, W), rng.uniform(25, 90), rng.uniform(5, 13)
        dx = np.minimum(np.abs(x - cx), W - np.abs(x - cx))
        m = (dx < wdt * (1 - y / l)) & (y < l)
        img[m] = img[m] * 0.6 + np.array([0.2, 0.19, 0.2]) * 0.4
    glow = np.zeros((H, W))                                                 # cristalli che brillano (o bagliori di lava, in basso)
    for _ in range(14):
        cx, cy = rng.uniform(0, W), rng.uniform(H * (0.7 if low else 0.35), H * (1.0 if low else 0.9))
        dx = np.minimum(np.abs(x - cx), W - np.abs(x - cx))
        glow += np.exp(-(dx ** 2 + (y - cy) ** 2) / (2 * rng.uniform(6, 14) ** 2 * (3 if low else 1)))
    if low:
        glow += np.clip((y / H - 0.75) * 3, 0, 1) * 0.8                     # il rosso della lava che sale dal fondo
    img += glow[..., None] * np.array(glowc)
    img = np.clip(img, 0, 1)
    Image.fromarray((img * 255).astype(np.uint8), "RGB").filter(ImageFilter.GaussianBlur(0.6)).save(os.path.join(RES, name + ".png"))


# estate (base): grigio-bruno, cristalli azzurri
rock("cave_rock", (1.08, 0.98, 0.9))
wall("cave_bg", (0.95, 0.92, 1.05), (0.15, 0.45, 0.6))
# autunno: roccia calda, cristalli ambra
rock("cave_rock_au", (1.18, 0.95, 0.72))
wall("cave_bg_au", (1.08, 0.9, 0.76), (0.6, 0.38, 0.1))
# inverno: ghiaccio
rock("cave_rock_ar", (0.82, 0.98, 1.18), (0.1, 0.13, 0.17))
wall("cave_bg_ar", (0.8, 0.98, 1.25), (0.35, 0.6, 0.75), base=0.14, span=0.2)
# incendio: roccia scura con vene di lava
rock("cave_rock_fr", (1.0, 0.68, 0.58), vein=(0.75, 0.28, 0.04))
wall("cave_bg_fr", (1.12, 0.62, 0.55), (0.85, 0.32, 0.06), low=True)
# primavera: roccia con muschio, cristalli rosa
rock("cave_rock_sp", (0.95, 1.05, 0.85), moss=(0.25, 0.42, 0.15))
wall("cave_bg_sp", (0.85, 1.05, 0.9), (0.6, 0.28, 0.48))
print("scritte le caselle e le pareti di fondo delle grotte (base, autunno, inverno, incendio, primavera)")
