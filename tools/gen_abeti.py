#!/usr/bin/env python3
"""Rami d'abete del 3D: rametti con gli aghi uno per uno (r3_branch), carichi di neve (r3b_branch), bruciati (r3c_branch), e gli abeti interi da lontano
montati con gli stessi rami (r3_firtree, r3b_tree, r3c_tree). Il ramo va da sinistra (attaccatura) a destra (punta). Uso: python3 tools/gen_abeti.py"""
import math, os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from scipy import ndimage as ndi
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
S = 3


def branch(kind, seed, W=512, H=256):
    r = np.random.default_rng(seed); w, h = W * S, H * S; im = Image.new("RGBA", (w, h), (0, 0, 0, 0)); d = ImageDraw.Draw(im); twigs = []; burnt = kind == "burnt"
    mid = lambda t: h * (0.5 + 0.012 * math.sin(t * 5))
    n = 17
    for i in range(n):                                                                     # rametti alterni, più corti verso la punta
        for sd in (-1, 1):
            t = (i + 0.5 * (sd > 0) + r.uniform(-0.2, 0.2)) / n * 0.93 + 0.03; L = h * 0.60 * (1 - t) ** 0.72 * min(1, 0.45 + t * 4) * r.uniform(0.82, 1.1) + h * 0.05; a = sd * math.radians(r.uniform(44, 58) - 16 * t); twigs.append((w * t, mid(t), a, L, 0))
            if L > h * 0.2:
                for j in range(int(L / (h * 0.085))): u = (j + 1) * h * 0.085 / L; twigs.append((w * t + math.cos(a * (1 - 0.12 * u)) * L * u, mid(t) + math.sin(a) * L * u, a + (1 if j % 2 else -1) * r.uniform(0.5, 0.75), L * 0.30 * (1.15 - u), 1))
    twigs.append((w * 0.9, mid(0.9), 0, w * 0.085, 0)); order = list(twigs); r.shuffle(order)
    for x, y, a, L, lv in order:
        ex, ey = x + math.cos(a) * L, y + math.sin(a) * L
        d.line([(x, y), (ex, ey)], fill=(38, 30, 26, 255) if burnt else (84, 66, 48, 255), width=int((2.0 if lv == 0 else 1.2) * S * (1.1 if burnt else 1)))
        if burnt and r.random() < 0.52: continue                                        # bruciato: metà rametti nudi
        m = max(4, int(L / (1.7 * S)))
        for k in range(m):
            u = k / m; px, py = x + (ex - x) * u, y + (ey - y) * u
            for sd in (-1, 1):
                if burnt and r.random() < 0.45: continue
                na = a + sd * r.uniform(0.55, 0.95); nl = S * r.uniform(7.5, 11.5) * (1 - 0.35 * u); q = r.uniform(0.72, 1.18) * (0.78 + 0.34 * u)
                c = (70, 54, 42) if burnt else (58, 88, 52) if r.random() < 0.75 else (78, 108, 58); d.line([(px, py), (px + math.cos(na) * nl, py + math.sin(na) * nl)], fill=tuple(int(min(255, v * q)) for v in c) + (255,), width=int(1.25 * S))
    d.line([(w * q / 20, mid(q / 20)) for q in range(20)], fill=(34, 27, 24, 255) if burnt else (78, 60, 44, 255), width=int(4 * S))
    if kind == "snow":                                                                     # la neve si posa a cuscinetti lungo i rametti
        sn = Image.new("L", (w, h), 0); q = ImageDraw.Draw(sn)
        for x, y, a, L, lv in twigs:
            for k in range(int(L / (5 * S)) + 1):
                if r.random() < 0.30: continue
                u = r.uniform(0.05, 1.0); px, py = x + math.cos(a) * L * u, y + math.sin(a) * L * u; rr = S * r.uniform(2.8, 6.0) * (1 if lv == 0 else 0.8); q.ellipse([px - rr * 1.3, py - rr * 0.85, px + rr * 1.3, py + rr * 0.85], fill=255)
        g = np.asarray(sn.filter(ImageFilter.GaussianBlur(1.3 * S))).astype(np.float32) / 255; m = np.clip((g - 0.52) * 5, 0, 1); hh = ndi.gaussian_filter(g, 2.5 * S); sh = np.clip(0.90 + (np.roll(hh, 2 * S, 0) - np.roll(hh, -2 * S, 0)) * -1.1 + 0.10 * (g - 0.5), 0.66, 1.0)
        a = np.asarray(im).astype(np.float32).copy(); c = np.dstack([sh * 226, sh * 236, 60 + sh * 190]); a[..., :3] = a[..., :3] * (1 - m[..., None]) + c * m[..., None]; a[..., 3] = np.maximum(a[..., 3], m * 255); im = Image.fromarray(a.clip(0, 255).astype(np.uint8))
    if burnt:                                                                              # cenere sulle creste e qualche brace
        d = ImageDraw.Draw(im)
        for x, y, a, L, lv in twigs:
            for k in range(3):
                u = r.random(); px, py = x + math.cos(a) * L * u, y + math.sin(a) * L * u; rr = S * r.uniform(0.6, 1.5); e = r.random(); d.ellipse([px - rr, py - rr, px + rr, py + rr], fill=(255, 122, 30, 255) if e < 0.07 else (150, 142, 136, 255) if e < 0.45 else (30, 25, 23, 255))
    return im


def bleed(im):
    """colore anche sotto il trasparente, per le versioni rimpicciolite"""
    a = np.asarray(im).astype(np.float32); al = a[..., 3] / 255; w = ndi.gaussian_filter(al, 6) + 1e-3; c = np.dstack([ndi.gaussian_filter(a[..., i] * al, 6) / w for i in range(3)]); mean = (a[..., :3] * al[..., None]).sum((0, 1)) / al.sum(); k = np.clip(w * 12, 0, 1)[..., None]
    c = c * k + mean * (1 - k); a[..., :3] = a[..., :3] * al[..., None] + c * (1 - al[..., None]); return Image.fromarray(a.clip(0, 255).round().astype(np.uint8))


def tree(br, kind, seed, W=512, H=1024):
    r = np.random.default_rng(seed); im = Image.new("RGBA", (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(im); burnt = kind == "burnt"; d.polygon([(W / 2 - 3, 20), (W / 2 + 3, 20), (W / 2 + 15, H), (W / 2 - 15, H)], fill=(36, 30, 27, 255) if burnt else (72, 56, 44, 255)); tiers = 30
    for i in range(tiers):                                                                 # dal basso in su: i palchi alti coprono quelli bassi
        f = 1 - i / (tiers - 1); y = H * (0.035 + 0.84 * f); L = W * (0.05 + 0.45 * f ** 0.85)
        for sd in r.permutation([-1, 1, -1, 1, 0, 0]):
            if burnt and r.random() < 0.35: continue
            l = L * r.uniform(0.72, 1.05) * (1 if sd else 0.6); b = br.resize((max(8, int(l)), max(6, int(l * (0.52 if sd else 0.9))))); q = (0.50 + 0.42 * (1 - f) + 0.16 * r.random()) * (1 if sd else 1.12)
            b = Image.fromarray((np.asarray(b) * np.array([q, q, q, 1])).clip(0, 255).astype(np.uint8)); an = 14 + 20 * f + r.uniform(-7, 7)
            if sd == 0: b = b.rotate(-90 + r.uniform(-28, 28), expand=True, resample=Image.BICUBIC); im.alpha_composite(b, (max(0, int(W / 2 - b.width / 2 + r.uniform(-0.3, 0.3) * L)), min(H - b.height, int(y)))); continue
            b = b.rotate(-an, expand=True, resample=Image.BICUBIC); x = int(W / 2)
            if sd < 0: b = b.transpose(Image.FLIP_LEFT_RIGHT); x -= b.width
            oy = int(y - b.height * 0.22); im.alpha_composite(b, (min(W - b.width, max(0, x)), min(H - b.height, max(0, oy))))
    return im


if __name__ == "__main__":
    for kind, b, t in (("green", "r3_branch", "r3_firtree"), ("snow", "r3b_branch", "r3b_tree"), ("burnt", "r3c_branch", "r3c_tree")):
        big = branch(kind, 7).resize((512, 256), Image.LANCZOS); bleed(big).save(os.path.join(RES, b + ".png"), optimize=True); bleed(tree(big, kind, 3)).save(os.path.join(RES, t + ".png"), optimize=True); print(b, t)
