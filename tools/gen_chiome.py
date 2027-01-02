#!/usr/bin/env python3
"""Chiome del 3D: fronde vere (rametti con tante foglie piccole, ognuna inclinata per conto suo), non più mazzi di foglie giganti.

<tema>_crown / r3w_leaves = una fronda ritagliata, per i cartoncini della chioma; <tema>_foliage = tappeto di foglie fitte per l'interno; <tema>_tree = albero
intero da lontano. I colori restano chiari: in gioco li tinge il vertice. Uso: python3 tools/gen_chiome.py [r3a r3d r3j r3w]
"""
import math, os, sys
import numpy as np
from PIL import Image
from scipy import ndimage as ndi
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
SS = 2

# forma della foglia: larghezza lungo la nervatura, denti; colori di base (chiari), quota di foglie "diverse"
KIND = {
    "r3a": dict(shape="oak", size=32, n=560, cols=[(232, 214, 150), (238, 206, 132), (226, 196, 128), (214, 206, 140), (206, 168, 112)], twig=(92, 72, 56)),
    "r3w": dict(shape="oval", size=27, n=700, cols=[(226, 236, 190), (214, 228, 172), (236, 240, 200), (200, 216, 160)], twig=(92, 78, 60)),
    "r3d": dict(shape="blossom", size=18, n=900, cols=[(252, 238, 242), (250, 226, 234), (246, 214, 226), (255, 246, 244)], twig=(84, 62, 58)),
    "r3j": dict(shape="long", size=62, n=230, cols=[(74, 128, 50), (60, 112, 44), (92, 144, 58), (48, 96, 42), (110, 150, 64)], twig=(70, 62, 44)),
}


class Canvas:
    def __init__(self, w, h, wrap):
        self.w, self.h, self.wrap = w * SS, h * SS, wrap; self.c = np.zeros((self.h, self.w, 3), np.float32); self.a = np.zeros((self.h, self.w), np.float32)

    def put(self, x, y, rgb, m, shadow=0.35, off=3):
        """colore e maschera centrati in (x, y); sotto lascia un'ombra morbida su ciò che c'è già"""
        R = m.shape[0] // 2; x, y = int(x * SS), int(y * SS); xs, ys = x + np.arange(-R, R + 1), y + np.arange(-R, R + 1)
        if self.wrap: xs, ys = xs % self.w, ys % self.h; kx = ky = slice(None)
        else: kx, ky = (xs >= 0) & (xs < self.w), (ys >= 0) & (ys < self.h); xs, ys = xs[kx], ys[ky]
        if len(xs) == 0 or len(ys) == 0: return
        g = np.ix_(ys, xs); mm = m[ky][:, kx]
        if shadow: s = np.roll(np.roll(ndi.uniform_filter(m, 2 * off + 1), off, 0), off // 2, 1)[ky][:, kx]; self.c[g] *= (1 - shadow * s)[..., None]
        self.c[g] = self.c[g] * (1 - mm[..., None]) + rgb[ky][:, kx] * mm[..., None]; self.a[g] = np.maximum(self.a[g], mm)

    def save(self, name, alpha, size=None):
        c, a = self.c, self.a
        if alpha:                                                                     # sotto il trasparente il colore delle foglie vicine: niente orli neri in lontananza
            w = ndi.gaussian_filter(a, 14) + 1e-4; f = np.dstack([ndi.gaussian_filter(c[..., i] * a, 14) / w for i in range(3)]); far = (c * a[..., None]).sum((0, 1)) / a.sum(); k = np.clip(w * 8, 0, 1)[..., None]
            c = c * a[..., None] + (f * k + far * (1 - k)) * (1 - a[..., None]); out = np.dstack([c, a * 255])
        else: out = c
        im = Image.fromarray(np.clip(out, 0, 255).round().astype(np.uint8)).resize(size or (self.w // SS, self.h // SS), Image.LANCZOS); im.save(os.path.join(RES, name + ".png"), optimize=True); print(name, im.size)


def leaf(k, s, ang, tip, side, col, light):
    """una foglia lunga s (pixel finali), girata di ang, accorciata di tip (0..1) lungo la nervatura e side di traverso"""
    s *= SS; R = int(s * 0.62) + 2; yy, xx = np.mgrid[-R:R + 1, -R:R + 1].astype(np.float32); u = (xx * math.cos(ang) + yy * math.sin(ang)) / (s * 0.5 * tip); v = (-xx * math.sin(ang) + yy * math.cos(ang)) / (s * 0.5)
    q = np.clip((u + 1) / 2, 0, 1); sh = k["shape"]
    if sh == "oak": w = 0.62 * np.sin(np.pi * q ** 0.8) * (0.74 + 0.30 * np.abs(np.sin(q * 11.5)))
    elif sh == "long": w = 0.34 * np.clip(np.sin(np.pi * q ** 0.75), 0, 1) ** 0.9
    else: w = 0.56 * np.sin(np.pi * q ** 0.72)
    w = w * side; m = np.clip((w - np.abs(v)) * s * 0.35, 0, 1) * (np.abs(u) < 1)
    vein = 1 + 0.16 * np.exp(-(v * s / 2.2) ** 2) - 0.07 * (np.sin((np.abs(v) * 1.1 - q * 2.0) * 30) > 0.72)
    half = np.where(v > 0, 1.07, 0.90)                                                 # le due metà piegate: una in luce, una no
    c = np.array(col, np.float32) * (light * half * vein * (0.88 + 0.20 * q))[..., None]; return c, m


def blossom(s, r, col, light):
    """fiorellino a cinque petali, inclinato"""
    s *= SS; R = int(s * 0.6) + 2; yy, xx = np.mgrid[-R:R + 1, -R:R + 1].astype(np.float32); t = r.uniform(0, 6.28); sq = r.uniform(0.55, 1); x = xx * math.cos(t) + yy * math.sin(t); y = (-xx * math.sin(t) + yy * math.cos(t)) / sq
    d = np.hypot(x, y) / (s * 0.5); a = np.arctan2(y, x); p = np.abs(np.cos(2.5 * a + r.uniform(0, 3))); rad = 0.52 + 0.46 * p ** 0.55; m = np.clip((rad - d) * s * 0.3, 0, 1)
    sh = 0.80 + 0.24 * d - 0.14 * (p < 0.35); c = np.array(col, np.float32) * (light * sh)[..., None]; e = np.clip(1 - d / 0.20, 0, 1)[..., None]; c = c * (1 - 0.65 * e) + np.array((206, 120, 122), np.float32) * light * 0.65 * e; return c, m


def twig(cv, x0, y0, x1, y1, w0, w1, col):
    n = int(math.hypot(x1 - x0, y1 - y0) * 0.8) + 2
    for i in range(n):
        t = i / (n - 1); w = (w0 + (w1 - w0) * t) * SS; R = int(w) + 2; yy, xx = np.mgrid[-R:R + 1, -R:R + 1].astype(np.float32); m = np.clip(w - np.hypot(xx, yy), 0, 1)
        cv.put(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, np.array(col, np.float32) * (0.95 + 0.25 * (-xx / max(1, w)))[..., None], m, 0)


def spray(name, k):
    """la fronda: un ramo che entra dal basso e si apre; le foglie crescono lungo i rametti, le ultime davanti"""
    N = 512; r = np.random.default_rng(len(name) * 7 + ord(name[2])); cv = Canvas(N, N, False); tips = []
    for b in range(11):
        a = math.radians(-90 + (b - 5) * 32.7 + r.uniform(-9, 9)); L = N * r.uniform(0.36, 0.47); x, y = N / 2, N * 0.52; px, py = x, y
        for i in range(7):
            a += r.uniform(-0.22, 0.22); nx, ny = px + math.cos(a) * L / 7, py + math.sin(a) * L / 7; twig(cv, px, py, nx, ny, 3.4 - 0.4 * i, 3.0 - 0.4 * i, k["twig"]); tips.append((nx, ny, a, i / 6)); px, py = nx, ny
            if i in (1, 3, 4):
                a2 = a + (1 if i % 2 else -1) * r.uniform(0.5, 0.95); qx, qy = px + math.cos(a2) * L * 0.34, py + math.sin(a2) * L * 0.34; twig(cv, px, py, qx, qy, 2.0, 1.0, k["twig"])
                for j in range(1, 4): tips.append((px + (qx - px) * j / 3, py + (qy - py) * j / 3, a2, 0.4 + 0.2 * j))
    for i in range(int(k["n"] * 1.35)):
        depth = i / (k["n"] * 1.35); tx, ty, a, t = tips[r.integers(len(tips))]; c = k["cols"][r.integers(len(k["cols"]))]; s = k["size"] * r.uniform(0.7, 1.2)
        light = (0.46 + 0.60 * depth) * r.uniform(0.86, 1.12)
        if k["shape"] == "blossom":
            if r.random() < 0.10: cc, m = leaf(dict(shape="oval"), s * 1.3, r.uniform(0, 6.28), r.uniform(0.6, 1), 0.7, (196, 214, 140), light * 0.9); cv.put(tx + r.normal(0, 9), ty + r.normal(0, 9), cc, m, 0.25)
            else: cc, m = blossom(s * 1.15, r, c, light * 0.98); cv.put(tx + r.normal(0, 15), ty + r.normal(0, 15), cc, m, 0.28)
        else:
            an = a + (1 if r.random() < 0.5 else -1) * r.uniform(0.25, 1.25); cc, m = leaf(k, s, an, r.uniform(0.62, 1), r.uniform(0.45, 1), c, light); d = s * 0.42; cv.put(tx + math.cos(an) * d + r.normal(0, 5), ty + math.sin(an) * d + r.normal(0, 5), cc, m, 0.34)
    cv.save(name, True)


def carpet(name, k):
    N = 512; r = np.random.default_rng(77); cv = Canvas(N, N, True); cv.c[:] = np.array(k["cols"][0], np.float32) * 0.20; cv.a[:] = 1; n = int(N * N / (k["size"] ** 2) * (9 if k["shape"] != "long" else 11))
    for i in range(n):
        d = i / n; c = k["cols"][r.integers(len(k["cols"]))]; s = k["size"] * r.uniform(0.75, 1.2); l = (0.24 + 0.66 * d) * r.uniform(0.8, 1.15); x, y = r.uniform(0, N, 2)
        if k["shape"] == "blossom": cc, m = blossom(s * 1.15, r, c, l)
        else: cc, m = leaf(k, s, r.uniform(0, 6.28), r.uniform(0.6, 1), r.uniform(0.45, 1), c, l)
        cv.put(x, y, cc, m, 0.42)
    cv.save(name, False)


def tree(name, k, conifer=False):
    """albero intero: tronco che si apre in rami, masse di foglioline illuminate dall'alto, buchi di cielo"""
    W, H = 512, 1024; r = np.random.default_rng(5); cv = Canvas(W, H, False); bark = np.array(k["twig"]) * 0.9; cx, top = W / 2, H * 0.66; clumps = []
    twig(cv, cx, H - 1, cx + 6, H * 0.80, 25, 17, bark); twig(cv, cx + 6, H * 0.80, cx, top, 17, 11, bark)
    for i in range(34):
        u = 1 - 1.8 * (i + 0.5) / 34; a = i * 2.39996; q = math.sqrt(max(0, 1 - u * u)); x = cx + math.cos(a) * q * W * 0.37; y = H * 0.37 - u * H * 0.27 + r.normal(0, 14); clumps.append((math.sin(a) * q, x, y, W * r.uniform(0.10, 0.145)))
        if i % 3 == 0: twig(cv, cx, top, cx + (x - cx) * 0.55, top + (y - top) * 0.55, 8, 4, bark); twig(cv, cx + (x - cx) * 0.55, top + (y - top) * 0.55, x, y, 4, 1.5, bark)
    for z, x, y, R in sorted(clumps):
        for i in range(620):
            a, q = r.uniform(0, 6.28), abs(r.normal(0, 0.62)); px, py = x + math.cos(a) * q * R, y + math.sin(a) * q * R * 0.82; c = k["cols"][r.integers(len(k["cols"]))]; up = -math.sin(a) * q; gl = 0.5 + 0.5 * np.clip((H * 0.6 - py) / (H * 0.5), 0, 1)
            l = (0.44 + 0.30 * up + 0.14 * z + 0.30 * i / 620) * (0.55 + 0.55 * gl) * r.uniform(0.8, 1.2); s = r.uniform(7, 11) * (1.5 if k["shape"] == "long" else 1)
            cc, m = leaf(dict(shape="oval" if k["shape"] != "long" else "long"), s, r.uniform(0, 6.28), r.uniform(0.7, 1), 0.95, c, max(0.14, l)); cv.put(px, py, cc, m, 0.20, 2)
    cv.save(name, True)


if __name__ == "__main__":
    for t in sys.argv[1:] or KIND:
        k = KIND[t]; spray("r3w_leaves" if t == "r3w" else t + "_crown", k)
        if t != "r3w": carpet(t + "_foliage", k); tree(t + "_tree", k)
