#!/usr/bin/env python3
"""Nuvole solide dei livelli del cielo 3D, con volume vero: tanti batuffoli che si accavallano (campo di altezze), illuminati dal sole
(sommità calde e luminose, pieghe in ombra azzurro-grigie), con un leggero velo di vapore. Si ripetono senza giunture.

- r3h_cloud: la superficie su cui si cammina (batuffoli larghi);
- r3h_body: i fianchi delle nuvole (batuffoli più piccoli e fitti).

Uso:  python3 tools/gen_clouds3d.py
"""
import os
import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")


def puffs(n, count, rmin, rmax, seed):
    r = np.random.default_rng(seed)
    yy, xx = np.mgrid[0:n, 0:n].astype(float)
    h = np.zeros((n, n))
    for _ in range(count):
        cx, cy, rad = r.uniform(0, n), r.uniform(0, n), r.uniform(rmin, rmax)
        for ox in (-n, 0, n):
            for oy in (-n, 0, n):
                d2 = ((xx - cx - ox) ** 2 + (yy - cy - oy) ** 2) / (rad * rad)
                h += np.exp(-d2 * 3.2) * rad                      # batuffoli morbidi che si sommano: niente spigoli
    # dettaglio fine: piccoli riccioli di vapore
    fine = np.zeros((n, n))
    for _ in range(count * 3):
        cx, cy, rad = r.uniform(0, n), r.uniform(0, n), r.uniform(rmin * 0.3, rmin * 0.6)
        d2 = ((xx - cx) % n - n / 2) ** 2 * 0 + ((np.minimum(np.abs(xx - cx), n - np.abs(xx - cx))) ** 2 + (np.minimum(np.abs(yy - cy), n - np.abs(yy - cy))) ** 2) / (rad * rad)
        fine += np.exp(-d2 * 2.5) * rad
    h = h + fine * 0.3
    return (h - h.min()) / (h.max() - h.min()) * n * 0.22


def shade(h, seed, scale_shadow):
    n = h.shape[0]
    hh = np.pad(h, 1, mode="wrap")
    gx = (hh[1:-1, 2:] - hh[1:-1, :-2]) * 0.5
    gy = (hh[2:, 1:-1] - hh[:-2, 1:-1]) * 0.5
    nz = 1.0 / np.sqrt(gx * gx + gy * gy + 1)
    nx, ny = -gx * nz, -gy * nz
    L = np.array((-0.45, -0.55, 0.7)); L /= np.linalg.norm(L)
    lam = np.clip(nx * L[0] + ny * L[1] + nz * L[2], 0, 1)
    ao = np.clip((h - h.min()) / (h.max() - h.min()), 0, 1) ** 0.6
    lit = np.array((1.0, 0.975, 0.93)) * 0.95
    shadow = np.array((0.6, 0.66, 0.8))
    k = np.clip(0.25 + 0.75 * lam, 0, 1) * (0.55 + 0.45 * ao)
    rgb = shadow[None, None, :] + (lit - shadow)[None, None, :] * k[..., None]
    rng = np.random.default_rng(seed)
    rgb += rng.normal(0, 0.008, rgb.shape)
    return np.clip(rgb, 0, 1)


for name, n, count, rmin, rmax, seed in (("r3h_cloud", 512, 110, 26, 70, 4), ("r3h_body", 256, 90, 9, 28, 7)):
    rgb = shade(puffs(n, count, rmin, rmax, seed), seed, 1)
    Image.fromarray((rgb * 255).astype(np.uint8), "RGB").save(os.path.join(RES, name + ".png"), optimize=True)
print("ok")
