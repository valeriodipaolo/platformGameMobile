#!/usr/bin/env python3
"""Fogliame tropicale dal vero per le chiome della giungla.

- r3j_foliage (256x256, piastrellabile): massa di foglie lucide sovrapposte, quelle dietro scure (ombra dentro la chioma), quelle davanti
  chiare con la nervatura centrale, le venature e un riflesso di luce; tra le foglie, buchi d'ombra quasi neri.
- r3j_crown (256x256, con trasparenza): grappolo di foglie che sporge dal contorno della chioma, contorno frastagliato fatto dalle foglie.

Uso: python3 tools/gen_jungle_leaves.py
"""
import math
import os

import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage as ndi

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
SS = 3


def leaf_poly(cx, cy, L, Wd, ang, n=14):
    """Contorno di una foglia ellittica appuntita (base arrotondata, punta acuminata)."""
    ca, sa = math.cos(ang), math.sin(ang)
    left, right = [], []
    for i in range(n + 1):
        t = i / n
        w = Wd * math.sin(math.pi * t) ** 0.8 * (1 - 0.35 * t)                 # più larga verso la base
        x = (t - 0.5) * L
        left.append((x, -w / 2)); right.append((x, w / 2))
    pts = left + right[::-1]
    return [(cx + ca * x - sa * y, cy + sa * x + ca * y) for x, y in pts]


def draw_leaf(d, cx, cy, L, Wd, ang, base, light, r):
    """Foglia: due metà di tono diverso (luce da una parte), nervatura chiara, venature laterali, riflesso lucido."""
    ca, sa = math.cos(ang), math.sin(ang)
    poly = leaf_poly(cx, cy, L, Wd, ang)
    n = len(poly) // 2
    half_a = poly[:n] + [(cx + ca * L / 2, cy + sa * L / 2), (cx - ca * L / 2, cy - sa * L / 2)]
    col = np.clip(np.array(base) * light, 0, 1)
    c1 = tuple(int(v * 255) for v in col) + (255,)
    c2 = tuple(int(v * 255) for v in np.clip(col * 0.78, 0, 1)) + (255,)
    d.polygon(poly, fill=c1)
    d.polygon(half_a, fill=c2)
    rib = tuple(int(v * 255) for v in np.clip(col * 1.35 + 0.05, 0, 1)) + (255,)
    d.line([(cx - ca * L * 0.5, cy - sa * L * 0.5), (cx + ca * L * 0.47, cy + sa * L * 0.47)], fill=rib, width=max(1, int(SS * 0.9)))
    vein = tuple(int(v * 255) for v in np.clip(col * 1.15, 0, 1)) + (255,)
    for k in range(1, 7):
        t = k / 7 - 0.5
        px, py = cx + ca * t * L, cy + sa * t * L
        for side in (-1, 1):
            va = ang + side * 0.9
            ln = Wd * 0.42 * math.sin(math.pi * (t + 0.5))
            d.line([(px, py), (px + math.cos(va) * ln, py + math.sin(va) * ln)], fill=vein, width=1)


GREENS = [(0.16, 0.42, 0.12), (0.22, 0.50, 0.14), (0.12, 0.34, 0.12), (0.28, 0.55, 0.16), (0.20, 0.46, 0.20), (0.34, 0.58, 0.14)]


def foliage():
    N = 256 * SS
    r = np.random.default_rng(31)
    im = Image.new("RGBA", (N * 3, N * 3), (8, 22, 8, 255))                      # fondo: ombra profonda tra le foglie
    d = ImageDraw.Draw(im)
    for layer, (count, light) in enumerate(((260, 0.35), (260, 0.6), (240, 0.85), (200, 1.05))):
        for _ in range(count):
            cx, cy = r.uniform(N * 0.8, N * 2.2), r.uniform(N * 0.8, N * 2.2)
            L = r.uniform(34, 58) * SS
            draw_leaf(d, cx, cy, L, L * r.uniform(0.34, 0.46), r.uniform(0, 2 * math.pi), GREENS[r.integers(len(GREENS))],
                      light * r.uniform(0.85, 1.15), r)
    big = np.asarray(im).astype(float)[..., :3] / 255.0
    # tassello piastrellabile: si prende il centro e si sfuma ai bordi con la copia spostata di mezzo tassello
    tile = big[N:2 * N, N:2 * N]
    shifted = big[N // 2 + N // 2:N // 2 + N // 2 + N, N // 2:N // 2 + N]
    yy, xx = np.mgrid[0:N, 0:N] / N
    m = np.minimum(np.minimum(xx, 1 - xx), np.minimum(yy, 1 - yy))
    wgt = np.clip(m / 0.12, 0, 1)[..., None]
    tile = tile * wgt + np.roll(np.roll(tile, N // 2, 0), N // 2, 1) * (1 - wgt)
    out = Image.fromarray((np.clip(tile, 0, 1) * 255).astype(np.uint8), "RGB").resize((256, 256), Image.LANCZOS)
    out.save(os.path.join(OUT, "r3j_foliage.png"))
    print("scritto r3j_foliage")


def crown():
    N = 256 * SS
    r = np.random.default_rng(32)
    im = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    c = N / 2
    for layer, (count, light) in enumerate(((40, 0.45), (55, 0.7), (60, 0.95), (40, 1.1))):
        for _ in range(count):
            a = r.uniform(0, 2 * math.pi)
            rad = (r.uniform(0.0, 0.62) if layer < 2 else r.uniform(0.25, 0.8)) * c * 0.75
            L = r.uniform(70, 110) * SS
            cx, cy = c + math.cos(a) * rad, c + math.sin(a) * rad * 0.85
            ang = a + r.uniform(-0.5, 0.5)                                       # foglie che si aprono verso l'esterno
            cx += math.cos(ang) * L * 0.25; cy += math.sin(ang) * L * 0.25
            if abs(cx - c) > c * 0.82 or abs(cy - c) > c * 0.82:
                continue
            light2 = light * (1.1 - 0.35 * (cy / N))                             # sopra più luce
            draw_leaf(d, cx, cy, L, L * r.uniform(0.32, 0.42), ang, GREENS[r.integers(len(GREENS))], light2 * r.uniform(0.85, 1.15), r)
    a = np.asarray(im.resize((256, 256), Image.LANCZOS)).astype(float) / 255.0
    rgb, al = a[..., :3], a[..., 3]
    w8 = ndi.gaussian_filter(al, 2.0)[..., None] + 1e-4
    fill = np.dstack([ndi.gaussian_filter(rgb[..., i] * al, 2.0) for i in range(3)]) / w8
    rgb = np.where(al[..., None] > 0.5, rgb / np.maximum(al[..., None], 1e-3), fill)
    al = np.clip((al - 0.25) * 1.6, 0, 1)
    Image.fromarray((np.dstack([np.clip(rgb, 0, 1), al]) * 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "r3j_crown.png"))
    print("scritto r3j_crown")


foliage()
crown()
