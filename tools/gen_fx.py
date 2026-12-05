#!/usr/bin/env python3
"""Sprite degli effetti dei colpi per il 2D (le stesse forme dell'effetto 3D).

- hit_star0..3: stellina gialla a cinque punte con il bordo arancio e un velo di luce, in 4 rotazioni (18 gradi l'una: la stella si
  ripete ogni 72, così 4 fotogrammi bastano per farla girare)
- hit_ring: anello d'urto visto di sbieco (ellisse bianca sfumata), si stende sul suolo e si allarga
- hit_twinkle: scintilla a quattro raggi lunghi e sottili, bianca col cuore caldo: il colpo della giravolta
- hit_arc0..1: scarica elettrica azzurra (colpo subito: il robot va in corto); hit_smoke: sbuffo di fumo
- hit_streak, hit_ember: scintille di metallo roventi (colpo a vuoto: l'attacco rimbalza sull'acciaio o sul guscio)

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


def clink():
    """Scintilla del colpo a vuoto: come hit_twinkle ma acciaio azzurrino, più corta e tozza."""
    a = np.asarray(twinkle()).astype(float) / 255.0
    rgb = a[..., :3] * np.array([0.72, 0.82, 1.0]) + np.array([0.08, 0.08, 0.1]) * a[..., 3:4]
    return Image.fromarray((np.dstack([np.clip(rgb, 0, 1), a[..., 3]]) * 255).astype(np.uint8), "RGBA")


def arc(seed):
    """Scarica elettrica (il robot colpito va in corto): saetta a zig-zag orizzontale, cuore bianco e alone azzurro, che si ramifica."""
    W, H = 128 * SS, 40 * SS
    rng = np.random.default_rng(seed)
    core = Image.new("L", (W, H), 0)
    d = ImageDraw.Draw(core)
    def bolt(x0, y0, x1, y1, n, amp, width):
        pts = [(x0, y0)]
        for k in range(1, n):
            t = k / n
            pts.append((x0 + (x1 - x0) * t + rng.uniform(-0.3, 0.3) * (x1 - x0) / n, y0 + (y1 - y0) * t + rng.uniform(-amp, amp)))
        pts.append((x1, y1))
        d.line(pts, fill=255, width=width, joint="curve")
        return pts
    main = bolt(4 * SS, H / 2, W - 4 * SS, H / 2 + rng.uniform(-6, 6) * SS, 9, 9 * SS, int(2.2 * SS))
    for _ in range(2):                                    # due rametti che si staccano dalla saetta
        k = rng.integers(2, 7)
        x0, y0 = main[k]
        bolt(x0, y0, x0 + rng.uniform(14, 26) * SS, y0 + rng.choice([-1, 1]) * rng.uniform(8, 13) * SS, 4, 3 * SS, int(1.3 * SS))
    c = np.asarray(core).astype(float) / 255.0
    g1 = np.asarray(core.filter(ImageFilter.GaussianBlur(3 * SS))).astype(float) / 255.0
    g2 = np.asarray(core.filter(ImageFilter.GaussianBlur(8 * SS))).astype(float) / 255.0
    glow = np.clip(g1 * 2.2 + g2 * 1.4, 0, 1)
    a = np.clip(c + glow, 0, 1)
    w = np.clip(c + g1 * 0.6, 0, 1)                       # bianco al centro, azzurro elettrico nell'alone
    rgb = np.dstack([0.45 + 0.55 * w, 0.78 + 0.22 * w, np.ones_like(w)])
    img = np.dstack([rgb, a])
    return Image.fromarray((img * 255).astype(np.uint8), "RGBA").resize((128, 40), Image.LANCZOS)


def smoke():
    """Sbuffo di fumo grigio morbido, irregolare (esce dal robot in corto)."""
    N = 64
    rng = np.random.default_rng(5)
    y, x = np.mgrid[0:N, 0:N]
    a = np.zeros((N, N))
    for _ in range(7):                                    # più batuffoli sovrapposti: il bordo non è un cerchio
        cx, cy, r = rng.uniform(22, 42), rng.uniform(24, 40), rng.uniform(13, 19)
        a = np.maximum(a, np.clip(1 - ((x - cx) ** 2 + (y - cy) ** 2) / r ** 2, 0, 1) ** 1.3)
    n = np.asarray(Image.fromarray((rng.random((16, 16)) * 255).astype(np.uint8)).resize((N, N), Image.BICUBIC)).astype(float) / 255.0
    a = np.clip(a * (0.8 + 0.4 * n), 0, 1) ** 0.8 * 0.85
    shade = np.clip(0.55 + 0.35 * (1 - y / N) + 0.1 * n, 0, 1)    # più chiaro in alto, dove prende luce
    img = np.dstack([shade * 0.92, shade * 0.92, shade * 0.95, a])
    return Image.fromarray((img * 255).astype(np.uint8), "RGBA")


def streak():
    """Scintilla di metallo in volo: striscia orizzontale con la testa bianca rovente a destra e la coda arancio che sfuma."""
    W, H = 64 * SS, 12 * SS
    y, x = np.mgrid[0:H, 0:W]
    u = x / (W - 1)                                       # 0 coda, 1 testa
    dy = (y - (H - 1) / 2) / (H / 2)
    width = 0.12 + 0.4 * u ** 2
    a = np.exp(-(dy / width) ** 2) * np.clip(u * 1.15, 0, 1) ** 1.5 * np.clip((1 - u) * 14, 0, 1)
    halo = np.exp(-(dy / (width * 2.6)) ** 2) * u ** 2 * 0.35 * np.clip((1 - u) * 10, 0, 1)
    a = np.clip(a + halo, 0, 1)
    hot = np.clip((u - 0.55) / 0.4, 0, 1)
    rgb = np.dstack([np.ones_like(u), 0.55 + 0.45 * hot, 0.15 + 0.85 * hot ** 1.5])
    img = np.dstack([rgb, a])
    return Image.fromarray((img * 255).astype(np.uint8), "RGBA").resize((64, 12), Image.LANCZOS)


def ember():
    """Scintilla tonda rovente (2D: senza rotazioni, la scia la fanno più puntini di fila)."""
    N = 32
    y, x = np.mgrid[0:N, 0:N]
    r = np.sqrt((x - 15.5) ** 2 + (y - 15.5) ** 2) / 16
    core = np.exp(-(r / 0.22) ** 2)
    a = np.clip(core + np.exp(-(r / 0.55) ** 2) * 0.45, 0, 1)
    rgb = np.dstack([np.ones_like(r), 0.7 + 0.3 * core, 0.3 + 0.7 * core])
    return Image.fromarray((np.dstack([rgb, a]) * 255).astype(np.uint8), "RGBA")


for i in range(4):
    star(i * 18).save(os.path.join(OUT, "hit_star%d.png" % i))
ring().save(os.path.join(OUT, "hit_ring.png"))
twinkle().save(os.path.join(OUT, "hit_twinkle.png"))
clink().save(os.path.join(OUT, "hit_clink.png"))
arc(3).save(os.path.join(OUT, "hit_arc0.png"))
arc(11).save(os.path.join(OUT, "hit_arc1.png"))
smoke().save(os.path.join(OUT, "hit_smoke.png"))
streak().save(os.path.join(OUT, "hit_streak.png"))
ember().save(os.path.join(OUT, "hit_ember.png"))
print("scritti hit_star0..3, hit_ring, hit_twinkle, hit_clink, hit_arc0..1, hit_smoke, hit_streak, hit_ember")
