#!/usr/bin/env python3
"""Ciuffo d'erba secca che spunta dalla neve (r3b_tuft, 256x256 con trasparenza): steli sottili color paglia e nocciola,
alcuni piegati dal vento o dal peso della neve, con le punte brinate e qualche spiga vuota; al piede un velo di neve.

Uso: python3 tools/gen_dry_tuft.py
"""
import math
import os
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage as ndi

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
SS = 3
N = 256 * SS
r = np.random.default_rng(71)
im = Image.new("RGBA", (N, N), (0, 0, 0, 0))
d = ImageDraw.Draw(im)
straw = [np.array(c) for c in ((0.72, 0.62, 0.42), (0.6, 0.5, 0.33), (0.8, 0.7, 0.5), (0.5, 0.42, 0.3), (0.66, 0.58, 0.44))]
for k in range(70):
    x0 = N / 2 + r.normal(0, N * 0.11)
    L = r.uniform(0.35, 0.9) * N * 0.9
    lean = r.normal(0, 0.35)
    droop = r.uniform(0, 1) ** 3 * 1.6 * np.sign(lean if lean != 0 else 1)
    col = straw[r.integers(len(straw))] * r.uniform(0.8, 1.1)
    w0 = r.uniform(1.6, 3.2) * SS
    pts = []
    for i in range(16):
        t = i / 15
        a = lean * t + droop * t * t
        pts.append((x0 + math.sin(a) * L * t * 0.9, N - 2 - math.cos(a) * L * t))
    for i in range(15):
        t = i / 15
        c = col * (0.65 + 0.45 * t)                                    # alla base in ombra, verso la punta più chiara
        if t > 0.8:
            c = c + (np.array([0.95, 0.97, 1.0]) - c) * (t - 0.8) / 0.2 * 0.7   # brina sulle punte
        w = max(1, int(w0 * (1 - t * 0.85)))
        d.line([pts[i], pts[i + 1]], fill=tuple(int(v * 255) for v in np.clip(c, 0, 1)) + (255,), width=w)
    if r.random() < 0.18:                                               # spiga vuota in cima
        ex, ey = pts[-1]
        for j in range(5):
            d.line([(ex, ey + j * 3 * SS), (ex + r.uniform(-4, 4) * SS, ey + j * 3 * SS - 5 * SS)], fill=(205, 185, 140, 255), width=SS)
# velo di neve al piede del ciuffo
for k in range(30):
    cx, cy = N / 2 + r.normal(0, N * 0.12), N - r.uniform(0, 10) * SS
    rx = r.uniform(10, 26) * SS
    d.ellipse([cx - rx, cy - rx * 0.35, cx + rx, cy + rx * 0.35], fill=(236, 242, 250, 255))
a = np.asarray(im.resize((256, 256), Image.LANCZOS)).astype(float) / 255.0
rgb, al = a[..., :3], a[..., 3]
w8 = ndi.gaussian_filter(al, 2.0)[..., None] + 1e-4
fill = np.dstack([ndi.gaussian_filter(rgb[..., i] * al, 2.0) for i in range(3)]) / w8
rgb = np.where(al[..., None] > 0.5, rgb / np.maximum(al[..., None], 1e-3), fill)
al = np.clip((al - 0.2) * 1.6, 0, 1)
Image.fromarray((np.dstack([np.clip(rgb, 0, 1), al]) * 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "r3b_tuft.png"))
print("scritto r3b_tuft")
