#!/usr/bin/env python3
"""Le ore del cielo 3D: la notte di luna piena (fondale di stelle, luna) e l'alba in vetta (fondale, catena di cime innevate).

Uso:  python3 tools/gen_ore.py
"""
import os
import cv2
import numpy as np
from PIL import Image
from gen_arcipelago import fbm, smooth
import gen_cielo2d as c2

RES = c2.RES


def ramp(v, stops):
    p = np.array([s[0] for s in stops]); c = np.array([s[1] for s in stops], float)
    return np.dstack([np.interp(v, p, c[:, k]) for k in range(3)])


def night(W=1024, H=512):
    """L'orizzonte sta a circa un terzo dall'alto: sopra le stelle, sotto (coperto dal mare di nuvole) una tinta unita."""
    y, x = np.mgrid[0:H, 0:W].astype(float); v = y / H; u = x / W
    c = ramp(v, [(0, (0.018, 0.034, 0.085)), (0.12, (0.040, 0.075, 0.160)), (0.24, (0.115, 0.185, 0.310)), (0.30, (0.20, 0.29, 0.43)), (1, (0.17, 0.24, 0.36))])
    band = np.exp(-((v - 0.02 - 0.32 * (u - 0.25)) / 0.075) ** 2)                    # Via Lattea di sbieco
    n = fbm(x / 95.0, y / 60.0, 3, 5)
    milk = band * smooth(0.35, 0.8, n)
    c += milk[..., None] * np.array([0.10, 0.115, 0.17])
    r = np.random.default_rng(8)
    st = np.zeros((H, W, 3), np.float32)
    for i in range(2600):
        X, Y = r.uniform(0, W), r.uniform(0, 0.30 * H)
        if r.random() > 0.55 + 0.45 * band[int(Y), int(X)]:
            continue
        m = r.pareto(2.1) * 0.12 + 0.10
        m = min(m, 1.6)
        tint = [np.array([1, 0.93, 0.84]), np.array([0.84, 0.91, 1.0]), np.array([1, 1, 1])][r.integers(3)]
        s = 0.55 + 0.35 * min(m, 1.4)
        x0, y0 = int(X), int(Y)
        for dy in range(-3, 4):
            for dx in range(-3, 4):
                if 0 <= y0 + dy < H:
                    st[y0 + dy, (x0 + dx) % W] += tint * m * np.exp(-((x0 + dx - X) ** 2 + (y0 + dy - Y) ** 2) / (2 * s * s))
    c += st * smooth(0.27, 0.10, v)[..., None]
    c2.save("r3h_night", c + r.normal(0, 0.004, c.shape))


def dawn(W=512, H=512):
    y, _ = np.mgrid[0:H, 0:W].astype(float); v = y / H
    c = ramp(v, [(0, (0.23, 0.36, 0.60)), (0.10, (0.42, 0.52, 0.72)), (0.19, (0.86, 0.66, 0.68)), (0.26, (0.99, 0.72, 0.56)), (0.32, (0.97, 0.80, 0.72)), (1, (0.90, 0.80, 0.80))])
    c2.save("r3h_dawn", c + np.random.default_rng(3).normal(0, 0.004, c.shape))


def moon(N=512):
    """Luna piena: mari scuri, raggiera di crateri chiari, bordo appena più scuro; attorno l'alone nell'aria umida."""
    y, x = (np.mgrid[0:N, 0:N] - N / 2 + 0.5) / (N / 2)
    R = 0.42; q = np.hypot(x, y); d = q / R
    px, py = x / R, y / R
    k = 1 / np.maximum(0.25, np.sqrt(np.clip(1 - d * d, 0, 1)) * 0.5 + 0.5)
    X, Y = px * k * 2.2 + 9, py * k * 2.2 + 4
    maria = np.zeros_like(x)
    for cx, cy, r, s in [(-0.35, -0.38, 0.34, 1), (0.12, -0.36, 0.22, 1), (0.34, -0.12, 0.25, 1), (0.52, 0.12, 0.17, 0.9), (0.70, -0.20, 0.13, 0.9), (-0.58, 0.05, 0.34, 0.85), (-0.28, 0.30, 0.22, 0.75), (0.10, -0.08, 0.13, 0.7)]:
        e = np.hypot(px - cx, py - cy) + 0.22 * (fbm(X * 1.4, Y * 1.4, 21, 5) - 0.5)
        maria = np.maximum(maria, s * smooth(r + 0.07, r - 0.09, e))
    c = 0.90 - 0.30 * maria * (0.8 + 0.4 * fbm(X * 3, Y * 3, 22, 4)) + 0.16 * (fbm(X * 6, Y * 6, 23, 5) - 0.5)
    r = np.random.default_rng(4)
    for i in range(300):                                                              # crateri
        a, rr = r.uniform(0, 6.28), np.sqrt(r.uniform(0, 0.96)); cx, cy = rr * np.cos(a), rr * np.sin(a)
        s = 0.008 + 0.05 * r.random() ** 5
        e = np.hypot(px - cx, py - cy) / s
        c += (0.045 * np.exp(-((e - 1) / 0.35) ** 2) - 0.05 * np.exp(-(e / 0.7) ** 2)) * (1 - 0.4 * maria)
    for cx, cy, s in [(-0.08, 0.72, 0.9), (-0.38, 0.10, 0.45), (-0.72, 0.18, 0.3)]:      # Tycho, Copernico, Keplero
        e = np.hypot(px - cx, py - cy); a = np.arctan2(py - cy, px - cx)
        ray = np.clip(np.sin(a * 7 + 2 * np.sin(a * 3 + cx * 9)) + 0.4 * np.sin(a * 17), 0, 2)
        c += 0.13 * ray * np.exp(-e / (0.55 * s)) * smooth(0.02, 0.1, e) + 0.18 * np.exp(-(e / (0.05 + 0.03 * s)) ** 2)
    c *= 1 - 0.16 * np.clip(d, 0, 1) ** 4
    disk = smooth(1.012, 0.988, d)
    halo = np.exp(-np.clip(d - 1, 0, 9) * 3.2) * 0.42 * smooth(1.0, 0.62, q)
    a = np.maximum(disk, halo)
    rgb = c[..., None] * np.array([1.0, 0.975, 0.92]) * disk[..., None] + np.array([0.72, 0.82, 1.0]) * (1 - disk)[..., None]
    c2.save("r3h_moon", rgb, a)


def range_(W=2048, H=400):
    """Cime innevate lontane nella prima luce rosa, con la base persa nel mare di nuvole."""
    c, a = c2.peaks(W, H, 41)
    l = c.mean(2, keepdims=True)
    warm = np.clip((c[..., :1] - c[..., 2:]) * 3.0, 0, 1)
    snow = smooth(0.42, 0.66, l[..., 0])[..., None]
    rose = np.array([1.0, 0.80, 0.78]) * (0.35 + 0.85 * l); blue = np.array([0.50, 0.56, 0.72]) * (0.45 + 0.75 * l)
    c = blue + (rose - blue) * np.clip(warm + 0.45 * snow, 0, 1)
    c2.save("r3h_range", c, a)


def sunset(W=512, H=512):
    """Tramonto: indaco in alto, poi rosa, arancio, e la fascia d'oro all'orizzonte (a un terzo); veli di cirri accesi da sotto."""
    y, x = np.mgrid[0:H, 0:W].astype(float); v = y / H
    c = ramp(v, [(0, (0.52, 0.34, 0.50)), (0.05, (0.74, 0.44, 0.49)), (0.11, (0.92, 0.53, 0.42)), (0.18, (1.0, 0.68, 0.40)), (0.27, (1.0, 0.76, 0.46)), (0.36, (0.98, 0.66, 0.44)), (1, (0.86, 0.56, 0.46))])
    n = fbm(x / 120.0, y / 9.0, 17, 5); k = smooth(0.52, 0.78, n) * smooth(0.02, 0.08, v) * smooth(0.28, 0.20, v)
    lit = np.array([1.0, 0.66, 0.46]) * (1 - 0.35 * smooth(0.2, 0.04, v))[..., None]
    c = c + (lit - c) * (0.55 * k)[..., None]
    c2.save("r3h_sunset", c + np.random.default_rng(5).normal(0, 0.004, c.shape))


def sun(N=512):
    """Il sole basso: disco quasi bianco, alone largo d'oro."""
    y, x = (np.mgrid[0:N, 0:N] - N / 2 + 0.5) / (N / 2); q = np.hypot(x, y)
    disk = smooth(0.135, 0.120, q)
    halo = 0.85 * np.exp(-np.clip(q - 0.12, 0, 9) * 9) + 0.38 * np.exp(-np.clip(q - 0.12, 0, 9) * 3.0)
    a = np.maximum(disk, np.clip(halo, 0, 1) * smooth(1.0, 0.7, q))
    rgb = np.array([1.0, 0.97, 0.86]) * disk[..., None] + (np.array([1.0, 0.80, 0.46]) + np.array([0, 0.14, 0.24]) * np.exp(-q * 5)[..., None]) * (1 - disk)[..., None]
    c2.save("r3h_sun", rgb, a)


if __name__ == "__main__":
    night(); dawn(); moon(); range_(); sunset(); sun()
