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


# roccia viva: grigio-bruno con crepe e spigoli chiari
n = tnoise(96, 96, 3, 3) * 0.6 + tnoise(96, 96, 6, 5) * 0.4             # forme grandi e grana fine
cr = np.abs(tnoise(96, 96, 3, 9) - 0.5)
crack = np.clip(1 - cr / 0.03, 0, 1)
v = 0.17 + 0.2 * n - 0.1 * crack
rgb = np.dstack([v * 1.08, v * 0.98, v * 0.9])
hl = np.clip((n - np.roll(n, 3, axis=0)) * 2.2, 0, 0.09)               # luce da sopra sugli spigoli
rgb = np.clip(rgb + hl[..., None], 0, 1)
Image.fromarray((rgb * 255).astype(np.uint8), "RGB").save(os.path.join(RES, "cave_rock.png"))

# parete di fondo
W, H = 512, 256
n = tnoise(W, H, 6, 21)
y, x = np.mgrid[0:H, 0:W]
v = 0.1 + 0.16 * n
v *= 0.75 + 0.25 * np.sin(2 * np.pi * x / W * 3 + n * 3)                # pieghe della roccia
img = np.dstack([v * 0.95, v * 0.92, v * 1.05])
# stalattiti dall'alto
for _ in range(26):
    cx, l, wdt = rng.uniform(0, W), rng.uniform(25, 90), rng.uniform(5, 13)
    dx = np.minimum(np.abs(x - cx), W - np.abs(x - cx))
    m = (dx < wdt * (1 - y / l)) & (y < l)
    img[m] = img[m] * 0.6 + np.array([0.2, 0.19, 0.2]) * 0.4
# cristalli che brillano
glow = np.zeros((H, W))
for _ in range(14):
    cx, cy = rng.uniform(0, W), rng.uniform(H * 0.35, H * 0.9)
    dx = np.minimum(np.abs(x - cx), W - np.abs(x - cx))
    glow += np.exp(-(dx ** 2 + (y - cy) ** 2) / (2 * rng.uniform(6, 14) ** 2))
img += glow[..., None] * np.array([0.15, 0.45, 0.6])
img = np.clip(img, 0, 1)
Image.fromarray((img * 255).astype(np.uint8), "RGB").filter(ImageFilter.GaussianBlur(0.6)).save(os.path.join(RES, "cave_bg.png"))
print("scritti cave_rock, cave_bg")
