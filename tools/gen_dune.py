#!/usr/bin/env python3
"""Sabbia delle dune (r3s_dune): increspature del vento ondulate e ramificate, creste chiare e avvallamenti in ombra, granelli.
Si ripete senza giunture. Uso: python3 tools/gen_dune.py"""
import os
import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512
rng = np.random.default_rng(3)
y, x = np.mgrid[0:N, 0:N] / N


def tnoise(octaves, seed, base=1):
    r = np.random.default_rng(seed)
    out = np.zeros((N, N)); amp = 1.0
    for o in range(octaves):
        f = base * 2 ** o
        for _ in range(5):
            kx, ky = r.integers(-f, f + 1, 2)
            out += amp * np.sin(2 * np.pi * (kx * x + ky * y) + r.uniform(0, 6.3))
        amp *= 0.55
    return (out - out.min()) / (out.max() - out.min())


warp = tnoise(4, 1, 1) * 2.2 + tnoise(3, 2, 2) * 0.6
phase = 2 * np.pi * (y * 18 + x * 3) + warp * 6.0           # increspature quasi parallele, deformate dal vento
rip = np.sin(phase)
asym = np.where(rip > 0, np.abs(rip) ** 0.6, -(np.abs(rip) ** 1.6))      # cresta netta da un lato, pendio morbido dall'altro
light = 0.5 + 0.5 * asym
broad = tnoise(4, 7, 1)
base = np.array((214, 172, 118), float)
dark = np.array((158, 112, 70), float)
img = dark + (base - dark) * (0.25 + 0.75 * light)[..., None]
img *= (0.88 + 0.2 * broad)[..., None]
grain = rng.normal(0, 7, (N, N))
img += grain[..., None]
specks = rng.random((N, N)) < 0.004
img[specks] *= 0.6
Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").save(os.path.join(RES, "r3s_dune.png"), optimize=True)
print("ok")
