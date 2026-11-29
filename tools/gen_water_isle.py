#!/usr/bin/env python3
"""Acqua dell'isola (r3j_water) e degli stagni di primavera (r3d_water): verde-azzurro profondo, più chiaro dove è bassa, con la rete delle caustiche (la luce rifratta dalle
increspature che disegna linee chiare sul fondo) e qualche riflesso. Si ripete senza giunture. Uso: python3 tools/gen_water_isle.py"""
import os
import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512
rng = np.random.default_rng(21)
yy, xx = np.mgrid[0:N, 0:N] / N


def tnoise(octaves, seed, base=1):
    r = np.random.default_rng(seed)
    out = np.zeros((N, N)); amp = 1.0
    for o in range(octaves):
        f = base * 2 ** o
        for _ in range(5):
            kx, ky = r.integers(-f, f + 1, 2)
            out += amp * np.sin(2 * np.pi * (kx * xx + ky * yy) + r.uniform(0, 6.3))
        amp *= 0.55
    return (out - out.min()) / (out.max() - out.min())


def caustics(cells, seed, warp):
    """Distanza dal bordo delle celle di Voronoi (periodiche): linee sottili luminose."""
    r = np.random.default_rng(seed)
    pts = r.random((cells, 2))
    wx = xx + warp * (tnoise(3, seed + 1, 2) - 0.5)
    wy = yy + warp * (tnoise(3, seed + 2, 2) - 0.5)
    d1 = np.full((N, N), 9.0); d2 = np.full((N, N), 9.0)
    for px, py in pts:
        for ox in (-1, 0, 1):
            for oy in (-1, 0, 1):
                d = np.sqrt((wx - px - ox) ** 2 + (wy - py - oy) ** 2)
                d2 = np.where(d < d1, d1, np.minimum(d2, d))
                d1 = np.minimum(d1, d)
    edge = d2 - d1
    return np.exp(-edge * 60)


def water(name, deep, shallow, caus, seed):
    depth = tnoise(4, seed, 1)
    img = deep + (shallow - deep) * depth[..., None]
    c = 0.6 * caustics(26, seed + 2, 0.12) + 0.4 * caustics(40, seed + 6, 0.08)
    img = img + caus * (c ** 1.5)[..., None] * 0.55
    glint = tnoise(5, seed + 28, 3)
    img = img + 70 * np.clip((glint - 0.82) * 6, 0, 1)[..., None]
    img = img + rng.normal(0, 2, img.shape)
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").save(os.path.join(RES, name + ".png"), optimize=True)


# isola: verde-azzurro tropicale; stagni di primavera: acqua dolce limpida, azzurro-verde con il fondo di ciottoli chiari
water("r3j_water", np.array((14, 62, 74), float), np.array((46, 128, 120), float), np.array((120, 170, 150)), 3)
water("r3d_water", np.array((30, 84, 110), float), np.array((88, 150, 160), float), np.array((150, 200, 210)), 13)
print("ok")
