#!/usr/bin/env python3
"""Caselle di nuvola dei livelli 2D del cielo (96x96): batuffoli di cumulo con volume vero (sommità luminose e calde, pieghe azzurrine
in ombra). hv_dirt è l'interno e si ripete senza giunture; hv_grass è la superficie, con un orlo di batuffoli tondi in cima; _l e _r
arrotondano anche il fianco sinistro o destro. Uso: python3 tools/gen_hvtiles.py"""
import os
import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 96
yy, xx = np.mgrid[0:N, 0:N].astype(float)


def field(seed, count=16, rmin=13, rmax=26):
    r = np.random.default_rng(seed)
    h = np.zeros((N, N))
    for _ in range(count):
        cx, cy, rad = r.uniform(0, N), r.uniform(0, N), r.uniform(rmin, rmax)
        for ox in (-N, 0, N):
            for oy in (-N, 0, N):
                d2 = ((xx - cx - ox) ** 2 + (yy - cy - oy) ** 2) / rad ** 2
                h += np.exp(-d2 * 3.0) * rad
    return (h - h.min()) / (h.max() - h.min()) * 22


def shade(h, extra_light=None):
    hh = np.pad(h, 1, mode="wrap")
    gx = (hh[1:-1, 2:] - hh[1:-1, :-2]) * 0.5
    gy = (hh[2:, 1:-1] - hh[:-2, 1:-1]) * 0.5
    nz = 1 / np.sqrt(gx * gx + gy * gy + 1)
    lam = np.clip(-gx * nz * -0.45 + -gy * nz * -0.6 + nz * 0.66, 0, 1)
    ao = (h / h.max()) ** 0.5
    k = np.clip(0.3 + 0.7 * lam, 0, 1) * (0.62 + 0.38 * ao)
    if extra_light is not None:
        k = np.clip(k + extra_light, 0, 1)
    lit, shd = np.array((1.0, 0.98, 0.95)), np.array((0.72, 0.78, 0.92))
    return shd + (lit - shd) * k[..., None]


def bumps_mask(top=True, left=False, right=False):
    """Orlo di batuffoli: alfa 1 dentro la nuvola. In cima tre batuffoli per casella; ai lati un fianco tondo."""
    m = np.ones((N, N))
    if top:
        edge = np.full(N, 99.0)
        for cx, rad in ((24, 27), (72, 27), (120, 27), (-24, 27)):
            dx = xx[0] - cx
            yb = 26 - np.sqrt(np.clip(rad ** 2 - dx ** 2, 0, None)) * 0.85
            edge = np.minimum(edge, np.where(np.abs(dx) < rad, yb, 99))
        m = (yy >= edge[None, :]).astype(float)
    if left:
        cxs = 30 - np.sqrt(np.clip(30 ** 2 - (yy - 48) ** 2 * 0.25, 0, None))
        m *= (xx >= cxs)
    if right:
        cxs = N - 30 + np.sqrt(np.clip(30 ** 2 - (yy - 48) ** 2 * 0.25, 0, None))
        m *= (xx <= cxs)
    return m


def save(name, rgb, a):
    out = np.dstack([np.clip(rgb, 0, 1), a])
    Image.fromarray((out * 255).astype(np.uint8), "RGBA").save(os.path.join(RES, name + ".png"), optimize=True)


h = field(5)
inner = shade(h)
save("hv_dirt", inner, np.ones((N, N)))
toplight = np.clip(1 - yy / 30, 0, 1) * 0.25                # la superficie prende più sole
for name, l, r in (("hv_grass", False, False), ("hv_grass_l", True, False), ("hv_grass_r", False, True)):
    m = bumps_mask(True, l, r)
    hh = h + 14 * m * np.clip(1 - yy / 40, 0, 1)
    save(name, shade(hh, toplight), m)
for name, l, r in (("hv_dirt_l", True, False), ("hv_dirt_r", False, True)):
    save(name, inner, bumps_mask(False, l, r))
print("ok")
