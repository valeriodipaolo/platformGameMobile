#!/usr/bin/env python3
"""Pelliccia della volpe (pelo a strati): fur_skin è la pelle sotto il pelo, a fibre pettinate; fur_s0..fur_s7 sono le otto
sezioni del pelo a quote crescenti (dalla radice alla punta). Ogni pelo è un ciuffetto tondo che si assottiglia salendo e ha la
sua lunghezza: in fondo i peli coprono quasi tutto, in cima restano pochi ciuffi sottili. Il colore viene dai vertici del modello;
qui solo la luce: più scuro alla radice, più chiaro in punta. Tutte si ripetono senza giunture.

Uso:  python3 tools/gen_fur.py
"""
import os

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N, SHELLS = 256, 8
rng = np.random.default_rng(31)

# pelle: fibre lungo v (verticali nella trama), chiaro con venature
y, x = np.mgrid[0:N, 0:N]
streak = np.zeros((N, N))
for _ in range(900):
    cx, cy, l = rng.uniform(0, N), rng.uniform(0, N), rng.uniform(10, 40)
    w = rng.uniform(0.8, 2.0)
    dx = np.minimum(np.abs(x - cx), N - np.abs(x - cx))
    dy = (y - cy) % N
    streak = np.maximum(streak, np.exp(-(dx / w) ** 2) * (dy < l) * (1 - dy / l) * rng.uniform(0.4, 1.0))
skin = np.clip(0.78 + 0.22 * streak, 0, 1)
Image.fromarray((np.dstack([skin, skin, skin]) * 255).astype(np.uint8), "RGB").save(os.path.join(RES, "fur_skin.png"))

# peli: a ciocche. Ogni ciocca ha una decina di peli attorno al suo centro, che salendo convergono verso il centro (le punte
# si uniscono come nel pelo vero): da lontano si vedono le ciocche, da vicino i peli.
NC = 1900
ccx, ccy = rng.uniform(0, N, NC), rng.uniform(0, N, NC)
cl = rng.uniform(0.45, 1.0, NC) ** 0.6                     # lunghezza della ciocca
cx, cy, r0, ln, br, kx, ky = [], [], [], [], [], [], []
for i in range(NC):
    for _ in range(rng.integers(6, 12)):
        a, d = rng.uniform(0, 2 * np.pi), rng.uniform(0, 5.0)
        cx.append(ccx[i] + d * np.cos(a)); cy.append(ccy[i] + d * np.sin(a))
        kx.append(ccx[i]); ky.append(ccy[i])
        r0.append(rng.uniform(1.3, 2.1)); ln.append(cl[i] * rng.uniform(0.75, 1.0)); br.append(rng.uniform(0.85, 1.05))
cx, cy, r0, ln, br, kx, ky = map(np.array, (cx, cy, r0, ln, br, kx, ky))
for k in range(SHELLS):
    t = (k + 0.5) / SHELLS
    a = np.zeros((N, N)); c = np.zeros((N, N))
    sel = ln >= t
    pull = 0.75 * t                                        # verso il centro della ciocca, salendo
    for px, py, r, b in zip(cx[sel] + (kx[sel] - cx[sel]) * pull, cy[sel] + (ky[sel] - cy[sel]) * pull + 4 * t * t, r0[sel] * (1 - 0.5 * t), br[sel]):
        x0, x1, y0, y1 = int(px - r - 2), int(px + r + 3), int(py - r - 2), int(py + r + 3)
        for yy in range(y0, y1):
            for xx in range(x0, x1):
                d = np.hypot(xx + 0.5 - px, yy + 0.5 - py)
                v = np.clip(r + 0.5 - d, 0, 1)
                if v > 0:
                    X, Y = xx % N, yy % N
                    if v > a[Y, X]: a[Y, X] = v; c[Y, X] = b
    lum = np.clip((0.62 + 0.5 * t) * np.where(c > 0, c, 1), 0, 1)
    img = np.dstack([lum, lum, lum, a])
    Image.fromarray((img * 255).astype(np.uint8), "RGBA").save(os.path.join(RES, "fur_s%d.png" % k))
    print("fur_s%d: copertura %.0f%%" % (k, 100 * (a > 0.5).mean()))
