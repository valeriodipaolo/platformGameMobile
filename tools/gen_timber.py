#!/usr/bin/env python3
"""Legname squadrato da armatura di miniera (r3m_timber, 256x256 piastrellabile): fibre lunghe lungo la trave, nodi scuri,
tacche d'ascia trasversali, legno ingrigito e annerito dall'umido e dal fumo delle lanterne, qualche crepa da essiccazione.

Uso: python3 tools/gen_timber.py
"""
import os
import numpy as np
from PIL import Image
from scipy import ndimage as ndi

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 256
r = np.random.default_rng(29)


def tile_noise(sx, sy, seed, power=1.6):
    rr = np.random.default_rng(seed)
    f = np.fft.fft2(rr.normal(size=(N, N)))
    ky = np.fft.fftfreq(N)[:, None] * sy; kx = np.fft.fftfreq(N)[None, :] * sx
    k = np.sqrt(kx ** 2 + ky ** 2) + 1e-3
    g = np.real(np.fft.ifft2(f / k ** power))
    return (g - g.mean()) / g.std()


fib = tile_noise(1.0, 14.0, 1, 1.2)               # fibre: molto allungate in verticale
warp = tile_noise(1.0, 1.0, 2, 2.2)
y, x = np.mgrid[0:N, 0:N]
rings = np.sin((x + warp * 10) / N * 2 * np.pi * 9) * 0.5 + 0.5      # venature del legno
t = 0.5 + 0.22 * fib + 0.18 * (rings - 0.5)
base = np.array([0.42, 0.31, 0.2]); dark = np.array([0.16, 0.11, 0.08]); grey = np.array([0.44, 0.4, 0.35])
rgb = dark + (base - dark) * np.clip(t, 0, 1)[..., None]
weather = np.clip(0.5 + 0.5 * tile_noise(1.0, 1.0, 3, 2.4), 0, 1)
rgb = rgb + (grey - rgb) * (0.35 * weather)[..., None]               # legno ingrigito a chiazze
soot = np.clip(tile_noise(1.0, 2.0, 4, 2.0) - 0.4, 0, 1)
rgb = rgb * (1 - 0.45 * soot[..., None])                              # annerito dal fumo
for _ in range(3):                                                    # nodi
    cx, cy = r.integers(0, N), r.integers(0, N)
    d = np.sqrt(((x - cx + N / 2) % N - N / 2) ** 2 * 1.0 + ((y - cy + N / 2) % N - N / 2) ** 2 * 0.25)
    rgb = rgb * (1 - 0.55 * np.clip(1 - d / 9, 0, 1) ** 1.5)[..., None]
for _ in range(10):                                                   # tacche d'ascia: bande trasversali leggermente più chiare con bordo scuro
    cy = r.integers(0, N); h = r.integers(6, 14)
    band = np.clip(1 - np.abs(((y - cy + N / 2) % N - N / 2)) / h, 0, 1)
    edge = np.clip(1 - np.abs(((y - cy - h + N / 2) % N - N / 2)) / 1.5, 0, 1)
    rgb = rgb * (1 + 0.12 * band[..., None]) * (1 - 0.35 * edge[..., None])
crack = (np.abs(tile_noise(1.0, 20.0, 5, 1.0)) < 0.04) & (tile_noise(1.0, 1.0, 6, 2.0) > 0.5)
rgb[crack] *= 0.35
Image.fromarray((np.clip(rgb, 0, 1) * 255).astype(np.uint8), "RGB").save(os.path.join(OUT, "r3m_timber.png"))
print("scritto r3m_timber")
