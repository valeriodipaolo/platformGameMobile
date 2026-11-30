#!/usr/bin/env python3
"""Oceano visto dall'alto (r3s_ocean, 512x512 piastrellabile): grandi onde lunghe del mare aperto, chiazze più scure e più chiare
dove il vento increspa l'acqua, schiuma bianca sparsa sulle creste (le "pecorelle"), strisce lasciate dal vento.
Si stende sopra il mare della caduta dal cielo a scala molto grande, così anche da centinaia di metri il mare non è una lastra.

Uso: python3 tools/gen_ocean.py
"""
import os
import numpy as np
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512
r = np.random.default_rng(13)


def field(power, aniso=1.0, seed=0):
    """Rumore piastrellabile con spettro a potenza (filtrato in frequenza), allungabile lungo una direzione (vento)."""
    rr = np.random.default_rng(seed)
    f = np.fft.fft2(rr.normal(size=(N, N)))
    ky = np.fft.fftfreq(N)[:, None]; kx = np.fft.fftfreq(N)[None, :]
    k = np.sqrt((kx * aniso) ** 2 + ky ** 2) + 1e-3
    g = np.real(np.fft.ifft2(f / k ** power))
    return (g - g.mean()) / g.std()


swell = field(1.8, 3.0, 1)              # onde lunghe, allungate
chop = field(1.2, 1.5, 2)               # increspature
tone = field(2.4, 1.0, 3)               # chiazze grandi
deep = np.array([0.03, 0.14, 0.3]); mid = np.array([0.07, 0.25, 0.43]); light = np.array([0.16, 0.4, 0.56])
t = 0.5 + 0.18 * swell + 0.1 * chop + 0.16 * tone
rgb = deep + (mid - deep) * np.clip(t * 1.4, 0, 1)[..., None] + (light - mid) * np.clip((t - 0.62) * 2.5, 0, 1)[..., None]
foam = np.clip((swell * 0.5 + chop * 0.7 - 2.3) * 2.0, 0, 1) * (r.random((N, N)) > 0.75)
rgb = rgb + (np.array([0.92, 0.95, 0.96]) - rgb) * foam[..., None] * 0.6
Image.fromarray((np.clip(rgb, 0, 1) * 255).astype(np.uint8), "RGB").save(os.path.join(OUT, "r3s_ocean.png"))
print("scritto r3s_ocean")
