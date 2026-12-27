#!/usr/bin/env python3
"""Fratture delle nuvole che cedono (r3e_crepe), viste dall'alto: spaccature irregolari, fonde, col ciglio in luce, e il bordo della lastra che sfuma nell'ombra.
Niente cerchi né raggiere: non deve sembrare un disegno appoggiato sopra. Si stende sulla faccia di sopra (core3d/Crag.rafts)."""
import math, os
import cv2
import numpy as np
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi", "r3e_crepe.png")
N, SS = 256, 4
M = N * SS; C = M / 2; r = np.random.default_rng(29)
deep = np.zeros((M, M), np.uint8)


def crack(x, y, ang, ln, w, depth):
    """Una spaccatura: tratti corti che cambiano direzione di scatto, sempre più sottile; ogni tanto si biforca."""
    left, base = ln, ang
    while left > 0:
        st = r.uniform(0.05, 0.13); a = base + r.choice([-1, 1]) * r.uniform(0.25, 0.85); base += r.normal() * 0.12
        x2, y2 = x + st * math.cos(a), y + st * math.sin(a); k = max(0.12, left / ln)
        n = np.array([-math.sin(a), math.cos(a)]); w0, w1 = w * k * C / 200, w * max(0.08, (left - st) / ln) * C / 200
        p, q = np.array([C + C * x, C + C * y]), np.array([C + C * x2, C + C * y2])
        cv2.fillPoly(deep, [np.array([p + n * w0, q + n * w1, q - n * w1, p - n * w0], np.int32)], 255, cv2.LINE_AA); cv2.circle(deep, tuple(int(v) for v in q), max(1, int(w1)), 255, -1, cv2.LINE_AA)
        if depth and r.random() < 0.38: crack(x2, y2, base + r.choice([-1, 1]) * r.uniform(0.7, 1.3), left * r.uniform(0.35, 0.6), w * k * 0.62, depth - 1)
        x, y, left = x2, y2, left - st


crack(-0.80, 0.22, -0.25, 1.75, 8.5, 2)            # la frattura grande attraversa la lastra; due minori le corrono incontro
crack(0.30, 0.84, -2.0, 0.95, 6.0, 1)
crack(0.18, -0.82, 1.9, 0.62, 5.0, 1)
deep = cv2.resize(deep, (N, N), interpolation=cv2.INTER_AREA).astype(np.float32) / 255
yy, xx = np.mgrid[0:N, 0:N].astype(np.float32); X, Y = (xx - N / 2 + .5) / (N / 2), (yy - N / 2 + .5) / (N / 2); R, T = np.hypot(X, Y), np.arctan2(Y, X)
sm = lambda a, b, v: (lambda t: t * t * (3 - 2 * t))(np.clip((v - a) / (b - a), 0, 1))
rr = R + 0.045 * np.sin(3 * T + 0.7) + 0.035 * np.sin(5 * T + 2.1) + 0.02 * np.sin(11 * T)
rim = 0.62 * sm(0.60, 0.95, rr) * (1 - sm(0.97, 1.0, R))                    # il bordo: ombra larga, non una riga
soft = cv2.GaussianBlur(deep, (0, 0), 5) * 0.75                             # la nuvola si scurisce attorno alla frattura
lit = np.clip(np.roll(np.roll(deep, 3, 0), 2, 1) - deep, 0, 1) * 0.95       # il ciglio opposto al sole prende luce
col = np.zeros((N, N, 3), np.float32) + np.array([176, 118, 84], np.float32)            # BGR
a = np.clip(np.maximum(rim, soft), 0, 1)
for m, c in ((lit, (255, 255, 255)), (deep, (92, 44, 24))): col = col * (1 - m[..., None]) + np.array(c, np.float32) * m[..., None]; a = np.maximum(a, m)
cv2.imwrite(OUT, np.dstack([col, a * 255]).clip(0, 255).astype(np.uint8))
