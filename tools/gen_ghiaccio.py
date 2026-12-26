#!/usr/bin/env python3
"""ar_crumble: la lastra di ghiaccio sottile dei livelli 2D d'inverno, una casella; si affianca a se stessa.

Uso:  python3 tools/gen_ghiaccio.py
"""
import os

import cv2
import numpy as np

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N, S = 96, 4
r = np.random.default_rng(12); yy, xx = np.mgrid[0:N, 0:N].astype(np.float32)
low = 44 + 7 * np.sin(2 * np.pi * xx / N) + 4 * np.sin(4 * np.pi * xx / N + 1)                     # sotto, il bordo rotto
ice = np.array([0.62, 0.84, 0.96]) * (1.05 - 0.0065 * yy[..., None]); ice += 0.10 * np.exp(-((yy - 14 - 0.25 * xx) / 7) ** 2)[..., None] + 0.08 * np.exp(-((yy - 44 + 0.4 * xx) / 5) ** 2)[..., None]
al = np.clip((low - yy) / 1.5, 0, 1) * 0.86
c = np.zeros((N * S, N * S), np.uint8)
for x, y, a, l in ((22, 6, 1.1, 40), (22, 6, 2.0, 24), (60, 4, 1.7, 38), (60, 4, 0.7, 34), (84, 10, 2.2, 28)):          # crepe
    p = [(x, y)]
    for _ in range(5): a += r.uniform(-0.45, 0.45); p.append((p[-1][0] + l / 5 * np.cos(a), p[-1][1] + l / 5 * np.sin(a)))
    for dx in (-N, 0, N): cv2.polylines(c, [(np.array([(q[0] + dx, q[1]) for q in p]) * S).astype(np.int32)], False, 255, 4, cv2.LINE_AA)
c = cv2.resize(c, (N, N), interpolation=cv2.INTER_AREA).astype(np.float32)[..., None] / 255; ice = ice * (1 - 0.65 * c) + 0.65 * c * np.array([0.95, 1, 1])
ice += (0.9 - ice) * np.clip(1 - np.abs(yy - 1.5) / 2.2, 0, 1)[..., None]; ice *= (1 - 0.35 * np.clip(1 - np.abs(yy - low + 2) / 3, 0, 1))[..., None]
sn = np.clip((7 + 2.5 * np.sin(2 * np.pi * xx * 2 / N) - yy) / 2, 0, 1)[..., None] * (0.55 + 0.45 * np.sin(2 * np.pi * xx * 3 / N + 2) > 0.5)[..., None]; ice = ice * (1 - 0.8 * sn) + 0.8 * sn
a = np.dstack([np.clip(ice, 0, 1)[..., ::-1], al]); cv2.imwrite(os.path.join(RES, "ar_crumble.png"), (a * 255).astype(np.uint8)); print("scritto ar_crumble")
