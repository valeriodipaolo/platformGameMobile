#!/usr/bin/env python3
"""Fronda di palma da cocco (r3j_frond, 512x128 con trasparenza): rachide da sinistra (attacco) a destra (punta) a metà altezza,
foglioline lunghe e strette da ogni lato, inclinate verso la punta, ognuna con la nervatura chiara, il lato in luce più chiaro e
qualche punta secca e lacerata; sopra il rachide (v < 0,5) le foglioline di un lato, sotto quelle dell'altro.

Uso: python3 tools/gen_frond.py
"""
import math
import os

import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage as ndi

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
SS = 3
W, H = 512 * SS, 128 * SS
CY = H / 2
r = np.random.default_rng(55)
im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
d = ImageDraw.Draw(im)
greens = [np.array(c) for c in ((0.25, 0.48, 0.13), (0.32, 0.55, 0.15), (0.20, 0.42, 0.12), (0.38, 0.58, 0.18))]
dry = np.array((0.62, 0.52, 0.28))

x = 0.06 * W
while x < 0.97 * W:
    t = x / W
    for side in (-1, 1):
        if r.random() < 0.06:                                         # qualche fogliolina strappata via
            continue
        L = (0.92 - 0.55 * t ** 1.6) * (H / 2 - 2 * SS) / math.sin(1.0) * r.uniform(0.85, 1.05)
        ang = side * r.uniform(0.75, 1.0)                              # inclinate verso la punta
        wd = r.uniform(4.0, 6.0) * SS * (1 - 0.4 * t)
        ca, sa = math.cos(ang), math.sin(ang)
        base = greens[r.integers(len(greens))] * r.uniform(0.85, 1.15)
        tipdry = r.random() < 0.25
        n = 10
        left, right = [], []
        bend = r.uniform(0.0, 0.25) * side
        for i in range(n + 1):
            u = i / n
            a = ang + bend * u
            px, py = x + math.cos(a) * L * u, CY + math.sin(a) * L * u
            w = wd * (1 - u ** 1.5) * min(1.0, u * 6 + 0.3)
            nx, ny = -math.sin(a), math.cos(a)
            left.append((px + nx * w / 2, py + ny * w / 2)); right.append((px - nx * w / 2, py - ny * w / 2))
        for i in range(n):
            u = i / n
            col = base
            if tipdry and u > 0.65:
                col = base + (dry - base) * min(1, (u - 0.65) / 0.25)
            lit = 1.08 if side < 0 else 0.86                             # il lato che guarda il cielo è più chiaro
            c1 = tuple(int(v * 255) for v in np.clip(col * lit, 0, 1)) + (255,)
            c2 = tuple(int(v * 255) for v in np.clip(col * lit * 0.8, 0, 1)) + (255,)
            mid = [((left[i][0] + right[i][0]) / 2, (left[i][1] + right[i][1]) / 2), ((left[i + 1][0] + right[i + 1][0]) / 2, (left[i + 1][1] + right[i + 1][1]) / 2)]
            d.polygon([left[i], left[i + 1], mid[1], mid[0]], fill=c1)
            d.polygon([mid[0], mid[1], right[i + 1], right[i]], fill=c2)
        rib = tuple(int(v * 255) for v in np.clip(base * 1.45 + 0.05, 0, 1)) + (255,)
        d.line([(x, CY), (x + ca * L * 0.9, CY + sa * L * 0.9)], fill=rib, width=max(1, SS))
    x += r.uniform(4.5, 6.5) * SS
d.line([(xx, CY) for xx in range(0, int(0.98 * W), SS)], fill=(150, 140, 70, 255), width=int(3.2 * SS))     # rachide giallastro

a = np.asarray(im.resize((512, 128), Image.LANCZOS)).astype(float) / 255.0
rgb, al = a[..., :3], a[..., 3]
w8 = ndi.gaussian_filter(al, 2.0)[..., None] + 1e-4
fill = np.dstack([ndi.gaussian_filter(rgb[..., i] * al, 2.0) for i in range(3)]) / w8
rgb = np.where(al[..., None] > 0.5, rgb / np.maximum(al[..., None], 1e-3), fill)
al = np.clip((al - 0.25) * 1.6, 0, 1)
Image.fromarray((np.dstack([np.clip(rgb, 0, 1), al]) * 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "r3j_frond.png"))
print("scritto r3j_frond")
