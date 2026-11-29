#!/usr/bin/env python3
"""Rete metallica a maglie romboidali per la recinzione del calcetto (sc_chain, 128x128 piastrellabile, con trasparenza):
fili zincati intrecciati a 45 gradi, ogni filo con il riflesso chiaro in mezzo e i bordi scuri, gli incroci leggermente in rilievo.

Uso: python3 tools/gen_chain.py
"""
import os
import numpy as np
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
N, SS = 128, 4
M = N * SS
y, x = np.mgrid[0:M, 0:M] / SS
P = 16.0                                            # passo della maglia in pixel
def wire(c):
    d = np.abs(((c / P) % 1.0) - 0.5) * P           # distanza dal filo più vicino
    return d
a, b = (x + y), (x - y)
da, db = wire(a) / 1.414, wire(b) / 1.414
R = 1.25                                            # raggio del filo
ma, mb = np.clip(1 - da / R, 0, 1), np.clip(1 - db / R, 0, 1)
alpha = np.clip(np.maximum(ma, mb) * 2.2, 0, 1)
# intreccio: agli incroci passa sopra ora un filo ora l'altro
over = ((np.floor(a / P) + np.floor(b / P)) % 2) == 0
lum_a = 0.45 + 0.5 * ma ** 0.6
lum_b = 0.45 + 0.5 * mb ** 0.6
lum = np.where(over, np.where(ma > 0.05, lum_a, lum_b), np.where(mb > 0.05, lum_b, lum_a))
base = np.array([0.56, 0.6, 0.6])
rgb = base[None, None, :] * lum[..., None]
img = np.dstack([np.clip(rgb, 0, 1), alpha])
im = Image.fromarray((img * 255).astype(np.uint8), "RGBA").resize((N, N), Image.LANCZOS)
im.save(os.path.join(OUT, "sc_chain.png"))
print("scritto sc_chain")
