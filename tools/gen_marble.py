#!/usr/bin/env python3
"""Marmo dei blocchi del cielo 3D (r3h_marble, 512x512, una lastra): marmo bianco di Carrara con le venature grigie ramificate e una
più calda dorata, leggero lucido a chiazze, bordo smussato con un filetto d'oro inciso e le giunture scure tra lastra e lastra.
Uso: python3 tools/gen_marble.py"""
import os
import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512
yy, xx = np.mgrid[0:N, 0:N] / N
rng = np.random.default_rng(9)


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


def veins(seed, freq, sharp):
    t = tnoise(6, seed, 1) + 0.5 * tnoise(5, seed + 40, 2)
    v = np.abs(np.sin((xx * 1.3 + yy * 0.7) * np.pi * freq + t * 9.0))
    return np.clip(1 - v * sharp, 0, 1) ** 1.6


base = np.array((212, 208, 198), float)
img = base * (0.94 + 0.06 * tnoise(4, 1, 2))[..., None]
v1 = veins(2, 2, 4) * (0.4 + 0.6 * tnoise(3, 5, 1))
v2 = veins(3, 5, 7) * 0.55
v3 = veins(4, 2, 9) * (tnoise(3, 6, 1) > 0.55)
img = img * (1 - 0.65 * v1[..., None]) + np.array((96, 98, 108)) * 0.65 * v1[..., None]
img = img * (1 - 0.3 * v2[..., None]) + np.array((150, 150, 158)) * 0.3 * v2[..., None]
img = img * (1 - 0.6 * v3[..., None]) + np.array((205, 170, 100)) * 0.6 * v3[..., None]
# bordo: smusso più chiaro in alto a sinistra, più scuro in basso a destra; filetto d'oro; giunture
px, py = xx * N, yy * N
e = np.minimum(np.minimum(px, N - 1 - px), np.minimum(py, N - 1 - py))
bevel = e < 18
light = np.where((px < py) & (px + py < N), 1.12, 0.82) * np.where((py < px) & (px + py < N), 1.0, 1.0)
lt = np.where(np.minimum(px, py) == e, 1.12, 0.82)
img[bevel] *= lt[bevel][:, None]
gold = (np.abs(e - 26) < 3)
img[gold] = np.array((214, 172, 84)) * (0.85 + 0.3 * tnoise(3, 8, 4))[gold][:, None]
img[e < 3] *= 0.5
img += rng.normal(0, 2, img.shape)
Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").save(os.path.join(RES, "r3h_marble.png"), optimize=True)
print("ok")
