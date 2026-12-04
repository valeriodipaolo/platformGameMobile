#!/usr/bin/env python3
"""Sprite degli effetti dei colpi per il 2D (le stesse forme dell'effetto 3D).

- hit_star0..3: stellina gialla a cinque punte con il bordo arancio e un velo di luce, in 4 rotazioni (18 gradi l'una: la stella si
  ripete ogni 72, così 4 fotogrammi bastano per farla girare)
- hit_ring: anello d'urto visto di sbieco (ellisse bianca sfumata), si stende sul suolo e si allarga
- hit_twinkle: scintilla a quattro raggi lunghi e sottili, bianca col cuore caldo: il colpo della giravolta

Uso: python3 tools/gen_fx.py
"""
import math
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
SS = 4


def star(rot):
    N = 64 * SS
    im = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    c = N / 2
    def pts(ro, ri):
        p = []
        for k in range(10):
            a = math.radians(rot) + k * math.pi / 5 - math.pi / 2
            r = ro if k % 2 == 0 else ri
            p.append((c + math.cos(a) * r, c + math.sin(a) * r))
        return p
    glow = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    ImageDraw.Draw(glow).polygon(pts(N * 0.46, N * 0.22), fill=(255, 230, 120, 150))
    glow = glow.filter(ImageFilter.GaussianBlur(6 * SS))
    im.alpha_composite(glow)
    d.polygon(pts(N * 0.42, N * 0.18), fill=(240, 150, 30, 255))
    d.polygon(pts(N * 0.36, N * 0.15), fill=(255, 220, 70, 255))
    d.polygon(pts(N * 0.2, N * 0.09), fill=(255, 250, 200, 255))
    return im.resize((64, 64), Image.LANCZOS)


def ring():
    W, H = 256 * SS, 64 * SS
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for w, a in ((14, 70), (8, 160), (4, 255)):
        d.ellipse([6 * SS, 6 * SS, W - 6 * SS, H - 6 * SS], outline=(255, 255, 255, a), width=w * SS // 2)
    im = im.filter(ImageFilter.GaussianBlur(1.5 * SS))
    return im.resize((256, 64), Image.LANCZOS)


def twinkle():
    N = 64 * SS
    y, x = np.mgrid[0:N, 0:N]
    c = (N - 1) / 2
    dx, dy = (x - c) / (N / 2), (y - c) / (N / 2)
    r = np.sqrt(dx ** 2 + dy ** 2) + 1e-6
    rays = np.exp(-np.abs(dx) * 40) * np.clip(1 - np.abs(dy), 0, 1) ** 2 + np.exp(-np.abs(dy) * 40) * np.clip(1 - np.abs(dx), 0, 1) ** 2
    diag = (np.exp(-np.abs(dx - dy) * 30) + np.exp(-np.abs(dx + dy) * 30)) * np.clip(1 - r * 1.9, 0, 1) ** 2 * 0.5
    core = np.exp(-(r / 0.12) ** 2)
    a = np.clip(rays + diag + core, 0, 1)
    col = np.dstack([np.ones_like(a), 0.93 + 0.07 * (1 - core), 0.75 + 0.25 * (1 - core)])
    img = np.dstack([col, a])
    return Image.fromarray((img * 255).astype(np.uint8), "RGBA").resize((64, 64), Image.LANCZOS)


for i in range(4):
    star(i * 18).save(os.path.join(OUT, "hit_star%d.png" % i))
ring().save(os.path.join(OUT, "hit_ring.png"))
twinkle().save(os.path.join(OUT, "hit_twinkle.png"))
print("scritti hit_star0..3, hit_ring, hit_twinkle")
