#!/usr/bin/env python3
"""Ciuffi di fiori di campo del 3D (r3*_flowers): steli sottili, foglioline, corolle viste di tre quarti, boccioli. Uso: python3 tools/gen_fiori.py"""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_chiome import Canvas, leaf, twig, SS

# petali: numero, lunghezza/larghezza, colore interno ed esterno, cuore, taglia
DAISY = (17, 0.20, (250, 250, 246), (240, 240, 236), (236, 184, 40), 30); POPPY = (5, 0.95, (170, 26, 18), (222, 52, 30), (34, 28, 26), 34); CORN = (11, 0.42, (70, 84, 196), (106, 128, 226), (52, 44, 128), 27); BUTTER = (5, 0.72, (236, 186, 20), (250, 216, 60), (206, 160, 24), 20)
ASTER = (19, 0.18, (132, 96, 172), (168, 136, 204), (226, 170, 44), 29); RUST = (13, 0.30, (168, 70, 24), (214, 120, 44), (92, 50, 24), 28); WHITE = (6, 0.60, (250, 246, 240), (246, 236, 232), (226, 206, 90), 27); PINK = (6, 0.58, (226, 130, 168), (244, 186, 208), (240, 214, 110), 27)
HIBI = (5, 0.86, (196, 30, 60), (238, 82, 96), (250, 210, 90), 38); GOLD = (7, 0.46, (246, 160, 20), (252, 206, 60), (170, 84, 20), 28); VIOLA = (5, 0.74, (88, 52, 160), (130, 92, 204), (244, 206, 70), 24)
SETS = {"r3_flowers": [DAISY, POPPY, CORN, BUTTER, DAISY], "r3a_flowers": [ASTER, RUST, WHITE, ASTER], "r3d_flowers": [WHITE, PINK, BUTTER, VIOLA, PINK], "r3j_flowers": [HIBI, GOLD, WHITE, HIBI]}


def head(kind, r, light):
    n, wide, c0, c1, heart, size = kind; s = 2.1 * size * r.uniform(0.8, 1.15) * SS; R = int(s * 0.62) + 2; yy, xx = np.mgrid[-R:R + 1, -R:R + 1].astype(np.float32); tilt = r.uniform(0.42, 0.95); rot = r.uniform(-0.6, 0.6)
    x = xx * math.cos(rot) + yy * math.sin(rot); y = (-xx * math.sin(rot) + yy * math.cos(rot)) / tilt; d = np.hypot(x, y) / (s * 0.5); a = np.arctan2(y, x) + r.uniform(0, 6.28); k = a * n / 6.2832; f = k - np.round(k); i = np.round(k)
    w = wide * np.sqrt(np.clip(np.sin(np.pi * np.clip(d * 0.94, 0, 1) ** 0.75), 0, 1)) * 0.5; off = np.abs(f) * 6.2832 / n * d; ln = 0.90 + 0.10 * np.sin(i * 7.3)
    m = np.clip((w - off) * s * 0.4, 0, 1) * (d < ln); m = np.maximum(m, np.clip((0.24 - d) * s * 0.3, 0, 1))
    c = np.array(c0, np.float32) * (1 - np.clip(d, 0, 1))[..., None] + np.array(c1, np.float32) * np.clip(d, 0, 1)[..., None]
    c *= (light * (0.86 + 0.16 * np.sin(i * 3.1)) * (1.03 - 0.30 * (off / np.maximum(w, 0.02)) ** 2) * (0.93 + 0.07 * np.sin(f * 40)) * np.clip(0.95 - 0.16 * y / (s * 0.5), 0.6, 1.15))[..., None]
    h = np.clip((0.23 - d) * s * 0.25, 0, 1)[..., None]; g = (0.80 + 0.30 * np.sin(x * 1.9) * np.sin(y * 1.9) - 0.9 * (d - 0.1))[..., None]; return c * (1 - h) + np.array(heart, np.float32) * light * g * h, m


def clump(name, kinds):
    N = 512; r = np.random.default_rng(sum(map(ord, name))); cv = Canvas(N, N, False); stems = []
    for i in range(19):
        x0, x1 = N / 2 + r.normal(0, 46), None; top = N * r.uniform(0.10, 0.62); x1 = np.clip(x0 + (x0 - N / 2) * r.uniform(0.9, 2.4) + r.normal(0, 40), 44, N - 44); stems.append((top, x0, x1))
    green = (86, 116, 48)
    for i in range(70):                                                              # foglie strette alla base
        x0 = N / 2 + r.normal(0, 70); an = -math.pi / 2 + (x0 - N / 2) / 190 + r.normal(0, 0.34); s = r.uniform(90, 200); c, m = leaf(dict(shape="long"), s, an, 1.0, r.uniform(0.28, 0.5), (r.uniform(84, 130), r.uniform(108, 146), r.uniform(40, 62)), r.uniform(0.5, 1.0)); cv.put(x0 + math.cos(an) * s * 0.46, N - 6 + math.sin(an) * s * 0.46, c, m, 0.25)
    for top, x0, x1 in sorted(stems, reverse=False):
        k = kinds[r.integers(len(kinds))]; px, py = x0, N - 2; li = r.uniform(0.82, 1.06)
        for j in range(1, 9): t = j / 8; qx = x0 + (x1 - x0) * t ** 1.7; qy = N - 2 + (top - N + 2) * t; twig(cv, px, py, qx, qy, 3.2, 2.6, np.array(green) * li); px, py = qx, qy
        for j in range(2): t = r.uniform(0.3, 0.8); an = r.choice([-0.5, math.pi + 0.5]) + r.normal(0, 0.3); s = r.uniform(26, 46); c, m = leaf(dict(shape="long"), s, an, 0.9, 0.8, (96, 130, 56), li); cv.put(x0 + (x1 - x0) * t ** 1.7 + math.cos(an) * s * 0.4, N + (top - N) * t + math.sin(an) * s * 0.4, c, m, 0.2)
        if r.random() < 0.16: c, m = leaf(dict(shape="oval"), 32, -math.pi / 2, 1, 1, tuple(np.array(k[3]) * 0.75), li); cv.put(x1, top, c, m, 0.2); continue      # bocciolo
        c, m = head(k, r, li); cv.put(x1, top, c, m, 0.3)
    cv.save(name, True)


if __name__ == "__main__":
    for n in SETS: clump(n, SETS[n])
