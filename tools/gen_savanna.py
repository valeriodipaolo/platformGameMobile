#!/usr/bin/env python3
"""Fondale del calcetto (livello 47): il Kilimangiaro con la calotta di neve, il Mawenzi frastagliato accanto,
colline basse e lontane e, all'orizzonte, una fila di acacie a ombrello nella foschia dorata della savana.

Uso:  python3 tools/gen_savanna.py
"""
import math
import os

import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_assets import fbm  # noqa: E402

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
W, H = 2048, 512
HORIZON = 420
rng = np.random.default_rng(4747)


def noise1(n, oct_=6, seed=0):
    r = np.random.default_rng(seed)
    out = np.zeros(n)
    for o in range(oct_):
        k = 2 ** o * 4
        pts = r.random(k + 1)
        xs = np.linspace(0, k, n)
        i = np.floor(xs).astype(int)
        f = xs - i
        f = f * f * (3 - 2 * f)
        out += (pts[np.minimum(i, k)] * (1 - f) + pts[np.minimum(i + 1, k)] * f) / 2 ** o
    return out / 2


def main():
    x = np.arange(W)
    # Kibo: scudo larghissimo, fianchi concavi, cima piatta
    cx, half_top, half_base, top = 1150, 150, 820, 118
    d = np.abs(x - cx)
    u = np.clip((d - half_top) / (half_base - half_top), 0, 1)
    kibo = top + (HORIZON - 10 - top) * (u ** 0.62)
    kibo += (noise1(W, 6, 1) - 0.25) * 18 * (0.3 + u)
    # Mawenzi: picco aguzzo e frastagliato a destra
    m = 1640
    dm = np.abs(x - m)
    maw = 232 + dm * 0.62 + (noise1(W, 7, 2) - 0.25) * 50 + np.abs(np.sin(x / 7.0) * np.sin(x / 13.0 + 1)) * 16 * np.clip(1 - dm / 260.0, 0, 1)
    maw = np.minimum(maw, HORIZON)
    ridge = np.minimum(kibo, maw)
    # colline lontane
    hills = 352 + (noise1(W, 6, 3) - 0.25) * 46
    hills2 = 382 + (noise1(W, 5, 4) - 0.25) * 22

    img = np.zeros((H, W, 4))
    yy = np.arange(H)[:, None]
    sky = np.zeros((H, W), bool)

    def layer(profile, col_top, col_bot, alpha=1.0):
        mask = yy >= profile[None, :]
        t = np.clip((yy - profile[None, :]) / 140.0, 0, 1)
        c = np.array(col_top)[None, None, :] * (1 - t[..., None]) + np.array(col_bot)[None, None, :] * t[..., None]
        img[..., :3] = np.where(mask[..., None], c / 255.0, img[..., :3])
        img[..., 3] = np.where(mask, alpha, img[..., 3])
        return mask

    # montagna: roccia azzurrina per la distanza, canaloni che scendono dalla cima, lato sinistro al sole
    mask = layer(ridge, (138, 148, 172), (168, 162, 154))
    streak = np.array(Image.fromarray((fbm(64, W, 2.0, 11, ax=1.0, ay=0.15) * 255).astype(np.uint8)).resize((W, H), Image.BICUBIC)) / 255.0
    grain = fbm(H, W, 2.4, 12)
    lit = np.clip(0.5 + (cx - x) / 1400.0, 0.35, 0.95)[None, :]
    rock = (0.78 + 0.3 * lit) * (0.86 + 0.22 * streak) * (0.92 + 0.16 * grain)
    img[..., :3] = np.where(mask[..., None], img[..., :3] * rock[..., None], img[..., :3])
    # neve: calotta in cima, ghiacciai a lingue irregolari che scendono nei canaloni
    depth = yy - ridge[None, :]
    line = 158 + 70 * (streak - 0.5) + 30 * (grain - 0.5)          # quota della neve: lingue più basse nei canaloni
    snow = mask & (yy < line) & (np.abs(x - cx)[None, :] < 520)
    snowc = np.dstack([np.full((H, W), 0.96), np.full((H, W), 0.97), np.full((H, W), 1.0)])
    snowc = snowc * (0.84 + 0.18 * lit[..., None]) * (0.95 + 0.08 * grain[..., None])
    snowc[..., 0] *= np.where(x[None, :] > cx + 60, 0.94, 1.0)
    img[..., :3] = np.where(snow[..., None], snowc, img[..., :3])
    mw_snow = mask & (depth < 4 + 16 * grain * streak) & (dm[None, :] < 60) & (yy < 262)
    img[..., :3] = np.where(mw_snow[..., None], np.array([0.88, 0.9, 0.96]), img[..., :3])
    # colline davanti, più calde
    layer(hills, (150, 150, 134), (176, 160, 120))
    layer(hills2, (172, 156, 112), (196, 170, 112))
    # pianura dorata fino in fondo
    layer(np.full(W, HORIZON), (204, 176, 112), (214, 182, 112))
    # acacie all'orizzonte: tronco sottile e chioma piatta
    for _ in range(70):
        tx = rng.integers(0, W)
        s = rng.uniform(0.5, 1.4)
        base = HORIZON + rng.uniform(-4, 30) * s
        th = 16 * s
        cw = rng.uniform(16, 30) * s
        ch = 5 * s
        col = np.array([92, 96, 60]) / 255.0 * rng.uniform(0.85, 1.1)
        y0, y1 = int(base - th - ch), int(base)
        for yv in range(max(0, y0), min(H, y1 + 1)):
            if yv < base - th:                                          # chioma
                k = 1 - ((yv - (base - th - ch / 2)) / (ch / 2 + 1e-3)) ** 2
                if k <= 0:
                    continue
                hw = cw * math.sqrt(k)
                a, bnd = int(tx - hw), int(tx + hw)
            else:
                a, bnd = int(tx - 1), int(tx + 1)
            a, bnd = max(0, a), min(W - 1, bnd)
            img[yv, a:bnd + 1, :3] = col
            img[yv, a:bnd + 1, 3] = 1
    # foschia: tutto si schiarisce verso l'orizzonte
    haze = np.clip((yy - 250) / 200.0, 0, 1) * 0.35
    img[..., :3] = img[..., :3] * (1 - haze[..., None]) + np.array([0.94, 0.86, 0.7]) * haze[..., None]
    # bordo alto della montagna leggermente sfumato (niente scalini)
    im = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8), "RGBA")
    im.save(os.path.join(OUT, "sc_mountains.png"))
    print("sc_mountains.png")


def dry_grass():
    """Erba secca della savana: fondo ocra con ciuffi più chiari e più scuri e fili sottili (si ripete senza giunte)."""
    n = 512
    base = fbm(n, n, 2.0, 21)
    patches = fbm(n, n, 1.6, 22)
    blades = fbm(n, n, 2.6, 23, ax=3.0, ay=0.35)                 # fili allungati in verticale
    fine = fbm(n, n, 3.2, 24)
    c0 = np.array([150, 112, 58]) / 255.0
    c1 = np.array([222, 186, 112]) / 255.0
    t = np.clip(0.15 + 0.9 * base * 0.6 + 0.5 * (blades - 0.5) + 0.25 * (fine - 0.5), 0, 1)
    rgb = c0 * (1 - t[..., None]) + c1 * t[..., None]
    green = np.clip((patches - 0.62) * 3, 0, 1)[..., None]         # qualche chiazza ancora verde-oliva
    rgb = rgb * (1 - 0.45 * green) + np.array([118, 122, 62]) / 255.0 * 0.45 * green
    soil = np.clip((0.36 - patches) * 4, 0, 1)[..., None]           # terra rossa tra i ciuffi
    rgb = rgb * (1 - 0.5 * soil) + np.array([150, 86, 52]) / 255.0 * 0.5 * soil
    Image.fromarray((np.clip(rgb, 0, 1) * 255).astype(np.uint8)).save(os.path.join(OUT, "sc_dry.png"))
    print("sc_dry.png")


if __name__ == "__main__":
    main()
    dry_grass()
