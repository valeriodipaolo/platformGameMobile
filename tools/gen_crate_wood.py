#!/usr/bin/env python3
"""Casse di legno 3D realistiche (512x512, una faccia): assi con venature, nodi e fessure tra un'asse e l'altra, cornice di tavole più
scure, traversa diagonale in rilievo, chiodi e bordi consumati.

- r3j_crate: la cassa di legno;
- r3j_steel: la stessa cassa con angolari, fasce e bulloni d'acciaio graffiato (si rompe solo con la giravolta).

Uso:  python3 tools/gen_crate_wood.py
"""
import os

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512
rng = np.random.default_rng(11)
yy, xx = np.mgrid[0:N, 0:N].astype(float)


def smooth_noise(scale, seed):
    r = np.random.default_rng(seed)
    g = r.random((N // scale + 3, N // scale + 3))
    im = Image.fromarray((g * 255).astype(np.uint8)).resize((N + 3 * scale, N + 3 * scale), Image.BICUBIC)
    return np.asarray(im, float)[:N, :N] / 255.0


def streaks(seed, sx, sy):
    """Rumore allungato lungo x (fibre del legno): celle larghe sx e alte sy pixel."""
    r = np.random.default_rng(seed)
    g = r.random((N // sy + 3, N // sx + 3))
    im = Image.fromarray((g * 255).astype(np.uint8)).resize((N + 3 * sx, N + 3 * sy), Image.BICUBIC)
    return np.asarray(im, float)[:N, :N] / 255.0


def wood(u, v, seed, base, dark):
    """Venature lungo u (lunghe e quasi diritte), fibre sottili, qualche nodo con le venature che ci girano attorno."""
    iu = np.clip(u, 0, N - 1).astype(int) % N
    iv = np.clip(v, 0, 10 * N).astype(int) % N
    a = streaks(seed, 160, 5)[iv, iu]
    b = streaks(seed + 1, 60, 2)[iv, iu]
    c = streaks(seed + 2, 220, 18)[iv, iu]
    k = 0.35 + 0.35 * a + 0.18 * b + 0.22 * c
    r = np.random.default_rng(seed)
    for _ in range(1 + int(r.random() < 0.5)):
        cx, cy = r.uniform(60, N - 60), r.uniform(0, N)
        d = np.sqrt(((u - cx) * 0.45) ** 2 + (v - cy) ** 2 * 2.5)
        k = k - 0.5 * np.exp(-d / 6.0) + 0.1 * np.sin(d * 0.8) * np.exp(-d / 18.0)
    k = np.clip(k, 0, 1)
    return dark[None, None, :] + (base - dark)[None, None, :] * k[..., None]


def crate(steel=False):
    base = np.array((176, 120, 70), float)
    dark = np.array((92, 56, 30), float)
    img = np.zeros((N, N, 3))
    height = np.zeros((N, N))
    # assi orizzontali con fessure scure
    planks = 5
    ph = N / planks
    for i in range(planks):
        m = (yy >= i * ph) & (yy < (i + 1) * ph)
        tone = 0.86 + 0.24 * rng.random()
        w = wood(xx + i * 97, yy, 30 + i, base * tone, dark * tone)
        img[m] = w[m]
        gap = np.abs(yy - i * ph) < 2.2
        img[gap & m] *= 0.32
        height[m] = 0.5
    # cornice: quattro tavole più scure e in rilievo
    fw = 54
    frame = (xx < fw) | (xx >= N - fw) | (yy < fw) | (yy >= N - fw)
    fv = np.where((xx < fw) | (xx >= N - fw), xx, yy)
    fu = np.where((xx < fw) | (xx >= N - fw), yy, xx)
    fwood = wood(fu, fv * 1.0, 80, base * 0.78, dark * 0.7)
    img[frame] = fwood[frame]
    height[frame] = 1.0
    # traversa diagonale
    d = (xx - yy) / np.sqrt(2)
    diag = (np.abs(d) < 30) & ~frame
    du = (xx + yy) / np.sqrt(2)
    dwood = wood(du, d * 1.0 + 200, 90, base * 0.84, dark * 0.75)
    img[diag] = dwood[diag]
    height[diag] = 1.0
    # ombre e luci dei rilievi (luce dall'alto a sinistra)
    hb = np.asarray(Image.fromarray((height * 255).astype(np.uint8)).resize((N, N)), float) / 255
    gy, gx = np.gradient(hb)
    shade = 1.0 - 9.0 * (gx + gy)
    img *= np.clip(shade, 0.45, 1.35)[..., None]
    # bordi consumati: più chiari sugli spigoli della cornice
    edge = np.minimum(np.minimum(xx, N - 1 - xx), np.minimum(yy, N - 1 - yy))
    wear = np.exp(-edge / 5.0) * (0.5 + 0.5 * smooth_noise(16, 5))
    img = img * (1 - 0.35 * wear[..., None]) + np.array((205, 170, 120)) * 0.35 * wear[..., None]
    # chiodi agli angoli della cornice e sulla traversa
    nails = [(fw / 2, fw / 2), (N - fw / 2, fw / 2), (fw / 2, N - fw / 2), (N - fw / 2, N - fw / 2), (N / 2 - 10, N / 2 - 10), (N / 2 + 10, N / 2 + 10)]
    for (cx, cy) in nails:
        r2 = (xx - cx) ** 2 + (yy - cy) ** 2
        head = r2 < 36
        img[head] = np.array((70, 66, 62)) + 70 * np.clip(1 - ((xx[head] - cx + 2) ** 2 + (yy[head] - cy + 2) ** 2) / 30, 0, 1)[:, None]
        ring = (r2 >= 36) & (r2 < 70)
        img[ring] *= 0.6
    if steel:
        metal = np.zeros((N, N), bool)
        bw = 44
        band = (np.abs(xx - N / 2) < bw / 2) | (np.abs(yy - N / 2) < bw / 2)
        corner = np.zeros((N, N), bool)
        cs = 120
        for (ax, ay) in ((0, 0), (N, 0), (0, N), (N, N)):
            dx, dy = np.abs(xx - ax), np.abs(yy - ay)
            corner |= ((dx < cs) & (dy < 42)) | ((dy < cs) & (dx < 42))
        metal = band | corner
        brushed = 0.82 + 0.12 * np.sin(xx * 0.9 + smooth_noise(4, 9) * 6) * 0.5 + 0.1 * smooth_noise(16, 12)
        scratch = (smooth_noise(2, 13) > 0.93) * 0.25
        steelc = np.array((142, 146, 152))[None, None, :] * (brushed + scratch)[..., None]
        rust = smooth_noise(24, 14) > 0.72
        steelc[rust] = steelc[rust] * 0.6 + np.array((120, 70, 40)) * 0.4
        img[metal] = steelc[metal]
        # bordi della lamiera
        me = metal.astype(float)
        my, mx = np.gradient(me)
        img *= np.clip(1.0 - 1.2 * (mx + my), 0.5, 1.4)[..., None]
        bolts = [(N / 2, N / 2)] + [(ax, ay) for ax in (22, N - 22) for ay in (22, 90, N - 90, N - 22)] + [(ax, ay) for ay in (22, N - 22) for ax in (90, N - 90)]
        bolts += [(N / 2, 120), (N / 2, N - 120), (120, N / 2), (N - 120, N / 2)]
        for (cx, cy) in bolts:
            r2 = (xx - cx) ** 2 + (yy - cy) ** 2
            h = r2 < 81
            img[h] = np.array((110, 112, 118)) + 110 * np.clip(1 - ((xx[h] - cx + 3) ** 2 + (yy[h] - cy + 3) ** 2) / 50, 0, 1)[:, None]
            img[(r2 >= 81) & (r2 < 120)] *= 0.55
    img += rng.normal(0, 3, img.shape)
    return np.clip(img, 0, 255).astype(np.uint8)


Image.fromarray(crate(False), "RGB").save(os.path.join(RES, "r3j_crate.png"), optimize=True)
Image.fromarray(crate(True), "RGB").save(os.path.join(RES, "r3j_steel.png"), optimize=True)
print("ok")
