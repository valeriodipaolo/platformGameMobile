#!/usr/bin/env python3
"""Estate nel bosco (livelli 3D 2, 4 e 6 nuovi): prato d'estate, scarpata d'erba e roccia muschiosa, roccia, cielo sereno e le macchie d'alberi
delle colline lontane. Il prato è fatto di fili d'erba veri, disegnati uno sull'altro; gli alberi lontani di migliaia di foglie illuminate.

Uso:  python3 tools/gen_estate.py
"""
import os
import numpy as np
import cv2
from PIL import Image
from scipy import ndimage as ndi

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512


def fbm(seed, slope=1.0, lo=1, hi=256, n=N):
    r = np.random.default_rng(seed)
    fx, fy = np.meshgrid(np.fft.fftfreq(n) * n, np.fft.fftfreq(n) * n)
    f = np.hypot(fx, fy)
    amp = np.where((f >= lo) & (f <= hi), 1.0 / np.maximum(f, 1) ** (slope + 1), 0)
    v = np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(n, n))) * amp))
    return np.clip(0.5 + (v - v.mean()) / (v.std() + 1e-9) * 0.2, 0, 1)


def smooth(a, b, x):
    x = np.clip((x - a) / (b - a), 0, 1)
    return x * x * (3 - 2 * x)


def load(name): return np.asarray(Image.open(os.path.join(RES, name + ".png")).convert("RGB").resize((N, N), Image.BICUBIC)).astype(np.float32) / 255


def put(name, a): Image.fromarray((np.clip(a, 0, 1) * 255 + 0.5).astype(np.uint8)).save(os.path.join(RES, name + ".png"))


def normals(h, k):
    gx = (np.roll(h, -1, 1) - np.roll(h, 1, 1)) * 0.5 * k
    gy = (np.roll(h, -1, 0) - np.roll(h, 1, 0)) * 0.5 * k
    l = np.sqrt(gx * gx + gy * gy + 1)
    return np.dstack([-gx / l, gy / l, 1 / l]) * 0.5 + 0.5


# ------------------------------------------------------------------ prato
def turf():
    S = 2; M = N * S
    r = np.random.default_rng(3)
    dry, lush = fbm(11, 1.2, 1, 40), fbm(12, 1.0, 2, 60)
    img = np.zeros((M, M, 3), np.float32); img[:] = (0.075, 0.12, 0.035)
    hgt = np.zeros((M, M), np.float32)
    n = 52000
    x, y = r.uniform(0, M, n), r.uniform(0, M, n)
    for i in range(n):
        u = i / n; xi, yi = int(x[i] / S) % N, int(y[i] / S) % N
        d, l = dry[yi, xi], lush[yi, xi]
        base = np.array([0.20, 0.36, 0.075]) * (1 - l) + np.array([0.27, 0.47, 0.10]) * l
        base = base * (1 - 0.55 * smooth(0.55, 0.8, d)) + np.array([0.47, 0.47, 0.17]) * 0.55 * smooth(0.55, 0.8, d)
        c = base * (0.42 + 0.78 * u) * r.uniform(0.78, 1.22)
        a = r.uniform(0, 6.283); ln = S * r.uniform(7, 19); bend = r.uniform(-0.5, 0.5)
        p0 = np.array([x[i], y[i]]); p1 = p0 + ln * 0.55 * np.array([np.cos(a), np.sin(a)]); p2 = p1 + ln * 0.45 * np.array([np.cos(a + bend), np.sin(a + bend)])
        wd = S * r.uniform(0.55, 1.05); q = np.array([-np.sin(a), np.cos(a)])
        poly = np.array([p0 + q * wd, p1 + q * wd * 0.85, p2, p1 - q * wd * 0.85, p0 - q * wd])
        for ox in ((0, -M, M) if p0[0] < 45 or p0[0] > M - 45 else (0,)):
            for oy in ((0, -M, M) if p0[1] < 45 or p0[1] > M - 45 else (0,)):
                pp = np.round((poly + [ox, oy]) * 16).astype(np.int32)
                cv2.fillConvexPoly(img, pp, c.tolist(), cv2.LINE_AA, 4)
                cv2.fillConvexPoly(hgt, pp, float(u), cv2.LINE_8, 4)
    # trifogli e margheritine
    for k in range(150):
        cx, cy = r.uniform(20, M - 20, 2)
        for j in range(3):
            a = r.uniform(0, 6.283) if j == 0 else a + 2.094
            cv2.ellipse(img, (int(cx + 7 * np.cos(a)), int(cy + 7 * np.sin(a))), (7, 5), np.degrees(a), 0, 360, (np.array([0.18, 0.40, 0.12]) * r.uniform(0.9, 1.25)).tolist(), -1, cv2.LINE_AA)
    for k in range(26):
        cx, cy = r.uniform(24, M - 24, 2); q = r.uniform(5.5, 8)
        for j in range(11): a = j * 0.571; cv2.ellipse(img, (int(cx + q * np.cos(a)), int(cy + q * np.sin(a))), (int(q * 0.62), 2), np.degrees(a), 0, 360, (0.92, 0.91, 0.86), -1, cv2.LINE_AA)
        cv2.circle(img, (int(cx), int(cy)), int(q * 0.42), (0.92, 0.70, 0.12), -1, cv2.LINE_AA)
    img = cv2.resize(img, (N, N), interpolation=cv2.INTER_AREA); hgt = cv2.resize(hgt, (N, N), interpolation=cv2.INTER_AREA)
    img = img ** 0.95 * np.array([0.80, 0.86, 0.90], np.float32)                                    # nel gioco la luce è già filmica: si parte da un verde chiaro
    img *= (0.88 + 0.24 * fbm(13, 1.0, 1, 12))[..., None]
    put("r3w_turf", img); put("r3w_turf_n", normals(ndi.gaussian_filter(hgt, 0.8, mode="wrap"), 2.6))
    return img


def slope(g):
    s, sn = load("r3h_slope"), load("r3h_slope_n")
    sat = s.max(2) - s.min(2)
    grass = smooth(0.13, 0.26, ndi.gaussian_filter(sat, 1.2, mode="wrap"))
    lum = s.mean(2)
    rock = np.dstack([lum * 1.02, lum * 1.00, lum * 0.94]) * 0.98
    moss = smooth(0.50, 0.72, fbm(21, 1.0, 2, 70)) * smooth(0.65, 0.25, lum)
    rock = rock * (1 - 0.6 * moss[..., None]) + np.array([0.24, 0.33, 0.10]) * 0.6 * moss[..., None]
    k = grass[..., None]
    put("r3w_slope", rock * (1 - k) + np.roll(g, 101, (0, 1)) * k)
    put("r3w_slope_n", sn * (1 - 0.5 * k) + load("r3w_turf_n") * 0.5 * k)


def rock():
    a = load("r3h_rock"); lum = a.mean(2)
    c = np.dstack([lum * 1.03, lum * 1.0, lum * 0.94])
    moss = smooth(0.46, 0.70, fbm(22, 1.1, 1, 60) * 0.7 + 0.3 * (1 - lum)) * 0.62
    lich = smooth(0.66, 0.74, fbm(23, 0.8, 4, 90)) * 0.35
    c = c * (1 - moss[..., None]) + (np.array([0.27, 0.36, 0.11]) * (0.55 + 0.9 * lum[..., None])) * moss[..., None]
    c = c * (1 - lich[..., None]) + np.array([0.62, 0.62, 0.48]) * lich[..., None]
    put("r3w_rock", c); put("r3w_rock_n", load("r3h_rock_n"))


# ------------------------------------------------------------------ cielo: riempie lo schermo, l'orizzonte sta in alto (la telecamera guarda in giù)
def sky():
    H, W = 512, 1024
    s = np.asarray(Image.open(os.path.join(RES, "r3_sky.png")).convert("RGB").resize((W, 340), Image.LANCZOS)).astype(np.float32) / 255
    out = np.zeros((H, W, 3), np.float32)
    v = np.linspace(0, 1, H)[:, None]
    haze = np.array([0.80, 0.90, 0.97]); blue = np.array([0.36, 0.62, 0.92])
    grad = blue + (haze - blue) * smooth(0.0, 0.42, v)
    out[:] = grad[:, None, :].reshape(H, 1, 3)
    cl = smooth(0.30, 0.75, s.min(2) / np.maximum(0.2, s.max(2)))                 # le nuvole sono la parte poco satura
    clouds = cl[:, :, None] * np.repeat(smooth(1.0, 0.45, np.linspace(0, 1, 340))[:, None], W, 1)[..., None]
    white = np.clip(s * 1.05 + 0.12, 0, 1)
    out[:340] = out[:340] * (1 - clouds) + white * clouds
    put("r3w_sky", out)


# ------------------------------------------------------------------ macchie d'alberi lontane
SUN = np.array([-0.45, 0.72, -0.53])                                                       # x a destra, y in alto, z verso chi guarda = negativa


def leaves(img, alp, r, pts):
    """pts: lista di (profondità, x, y, dimensione, colore)."""
    pts.sort(key=lambda q: -q[0])
    for _, x, y, s, c in pts:
        a = r.uniform(0, 6.283); n = 5
        ang = a + np.arange(n) * 6.283 / n; rad = s * r.uniform(0.55, 1.15, n)
        p = np.round(np.stack([x + rad * np.cos(ang), y + rad * np.sin(ang) * 0.8], 1) * 16).astype(np.int32)
        cv2.fillConvexPoly(img, p, c.tolist(), cv2.LINE_AA, 4); cv2.fillConvexPoly(alp, p, 1.0, cv2.LINE_AA, 4)


def broad(pts, trunks, r, cx, base, h, tint):
    w = h * r.uniform(0.34, 0.44); cy = base - h * 0.60
    lobes = [(cx, cy, 0.0, w * 0.75, h * 0.30)]
    for k in range(r.integers(9, 14)):
        a = r.uniform(0, 6.283); q = r.uniform(0.35, 0.95)
        lobes.append((cx + w * q * np.cos(a), cy + h * 0.30 * r.uniform(-0.75, 1.0) * -1, w * q * np.sin(a) * 0.9, w * r.uniform(0.30, 0.48), h * r.uniform(0.11, 0.17)))
    for lx, ly, lz, lr, lv in lobes:
        k = 520
        u = r.uniform(-1, 1, k); a = r.uniform(0, 6.283, k); q = np.sqrt(1 - u * u)
        nx, ny, nz = q * np.cos(a), u, q * np.sin(a)
        f = r.uniform(0.72, 1.10, k)
        lit = np.clip(nx * SUN[0] + ny * SUN[1] + nz * SUN[2], 0, 1)
        up = (cy + h * 0.38 - (ly - ny * lv)) / (h * 0.76)                                    # più scuro sotto la chioma
        for i in range(k):
            if nz[i] > 0.45: continue
            sh = (0.20 + 0.80 * lit[i]) * (0.50 + 0.55 * np.clip(up[i], 0, 1)) * r.uniform(0.72, 1.22)
            col = tint * sh + np.array([0.10, 0.11, 0.0]) * lit[i] ** 3
            pts.append((lz + nz[i] * lr, lx + nx[i] * lr * f[i], ly - ny[i] * lv * f[i], h * 0.013 * r.uniform(0.7, 1.4), col))
    trunks.append((cx, base, h, w * 0.055))


def firs(pts, trunks, r, cx, base, h, tint):
    k = int(5200)
    t = r.uniform(0, 1, k) ** 1.25; a = r.uniform(0, 6.283, k); w = h * 0.19
    jit = 0.035 * np.sin(a * 2 + cx) + 0.03 * np.sin(a * 5 + h); tt = np.clip(t + jit, 0, 0.999); nt = 17
    tier = np.floor(tt * nt) / nt; f = (tt - tier) * nt
    rad = w * 1.28 * (1.02 - tier) ** 0.9 * (1.0 - 0.42 * f) * r.uniform(0.35, 1.08, k) ** 0.5
    y = base - h * (0.10 + 0.90 * t) + rad * 0.35
    lit = np.clip(np.cos(a) * SUN[0] + 0.45 * SUN[1] + np.sin(a) * SUN[2], 0, 1)
    for i in range(k):
        if np.sin(a[i]) > 0.5: continue
        sh = (0.24 + 0.85 * lit[i]) * (0.55 + 0.5 * (1 - f[i])) * r.uniform(0.7, 1.2)
        pts.append((rad[i] * np.sin(a[i]), cx + rad[i] * np.cos(a[i]), y[i], h * 0.0085 * r.uniform(0.7, 1.5), tint * sh))
    trunks.append((cx, base, h, h * 0.010))


def woods():
    C = 1024; atlas = np.zeros((1024, 1024, 4), np.float32); r = np.random.default_rng(8)
    G = [np.array(c) for c in ((0.30, 0.46, 0.13), (0.36, 0.50, 0.15), (0.26, 0.42, 0.15), (0.42, 0.50, 0.17))]; F = np.array([0.15, 0.29, 0.16])
    plans = [[("b", 300, 640), ("b", 710, 700), ("b", 500, 920)], [("f", 200, 860), ("b", 430, 600), ("f", 620, 960), ("b", 780, 560)],
             [("f", 170, 700), ("f", 330, 880), ("f", 520, 980), ("f", 700, 800), ("f", 860, 660)], [("b", 520, 900), ("b", 240, 420), ("b", 790, 470)]]
    for q, plan in enumerate(plans):
        img = np.zeros((C, C, 3), np.float32); alp = np.zeros((C, C), np.float32); img[:] = (0.10, 0.16, 0.06)
        layers = []
        for kind, x, h in plan:
            pts, tr = [], []
            (broad if kind == "b" else firs)(pts, tr, r, x, 1010, h, G[r.integers(4)] if kind == "b" else F * r.uniform(0.9, 1.15))
            layers.append((h, pts, tr))
        for h, pts, tr in sorted(layers, key=lambda l: -l[0]):                                    # prima i più alti (dietro)
            for cx, base, hh, rad in tr:
                p = np.array([[cx - rad * 1.5, base + 12], [cx - rad * 0.7, base - hh * 0.55], [cx + rad * 0.7, base - hh * 0.55], [cx + rad * 1.5, base + 12]]).astype(np.int32)
                cv2.fillConvexPoly(img, p, (0.19, 0.145, 0.10), cv2.LINE_AA); cv2.fillConvexPoly(alp, p, 1.0, cv2.LINE_AA)
            leaves(img, alp, r, pts)
        und = []                                                                                 # sottobosco: chiude tra i tronchi
        for i in range(5200):
            x = r.uniform(30, C - 30); top = 120 * np.sin(np.pi * x / C) ** 0.5 * (0.7 + 0.3 * np.sin(x * 0.02 + q)); y = 1016 - r.uniform(0, 1) * top
            und.append((0, x, y, r.uniform(6, 13), G[2] * r.uniform(0.30, 0.85) * (0.5 + 0.7 * (1016 - y) / 130)))
        leaves(img, alp, r, und)
        img = np.clip(img, 0, 1) ** 0.85
        a = cv2.resize(alp, (512, 512), interpolation=cv2.INTER_AREA); c = cv2.resize(img * alp[..., None], (512, 512), interpolation=cv2.INTER_AREA) / np.maximum(a, 0.02)[..., None]
        c = np.where(a[..., None] > 0.02, c, (0.22, 0.32, 0.12))
        atlas[(q // 2) * 512:(q // 2) * 512 + 512, (q % 2) * 512:(q % 2) * 512 + 512] = np.dstack([c, a])
    put("r3w_woods", atlas)


def spray():
    """Un ciuffo di foglie sul ramo, chiaro (il verde lo mette la chioma): sagoma sfrangiata, buchi, foglie con la nervatura."""
    M = 1024; r = np.random.default_rng(4)
    img = np.zeros((M, M, 3), np.float32); img[:] = (0.62, 0.62, 0.46); alp = np.zeros((M, M), np.float32)
    for k in range(9):                                                    # rametti
        a = r.uniform(0, 6.283); q = r.uniform(200, 400)
        cv2.line(img, (512, 512), (int(512 + q * np.cos(a)), int(512 + q * np.sin(a))), (0.30, 0.24, 0.16), 9, cv2.LINE_AA); cv2.line(alp, (512, 512), (int(512 + q * np.cos(a)), int(512 + q * np.sin(a))), 1.0, 9, cv2.LINE_AA)
    n = 175
    for i in range(n):
        a = r.uniform(0, 6.283); q = 455 * r.uniform(0.0, 1.0) ** 0.62 * (0.80 + 0.20 * np.sin(a * 5 + 1)); x, y = 512 + q * np.cos(a), 512 + q * np.sin(a)
        d = a + r.normal(0, 0.8); ln = r.uniform(58, 88); wd = ln * r.uniform(0.36, 0.48); t = (0.52 + 0.48 * i / n) * r.uniform(0.86, 1.10); warm = r.uniform(0.0, 1.0)
        c = np.array([0.93 + 0.07 * warm, 0.96, 0.66 + 0.12 * (1 - warm)]) * t
        u = np.linspace(-1, 1, 15); w = wd * np.sqrt(np.clip(1 - np.abs(u) ** 1.7, 0, 1)) * (1 - 0.25 * u); ca, sa = np.cos(d), np.sin(d)
        up = np.stack([x + u * ln * ca - w * sa, y + u * ln * sa + w * ca], 1); dn = np.stack([x + u * ln * ca + w * sa, y + u * ln * sa - w * ca], 1)
        md = np.stack([x + u * ln * ca, y + u * ln * sa], 1)
        P = lambda p: np.round(p * 16).astype(np.int32)
        cv2.fillPoly(img, [P(np.concatenate([up + 5, dn[::-1] + 5]))], (c * 0.42).tolist(), cv2.LINE_AA, 4)
        cv2.fillPoly(img, [P(np.concatenate([up, md[::-1]]))], np.clip(c * 1.06, 0, 1).tolist(), cv2.LINE_AA, 4); cv2.fillPoly(img, [P(np.concatenate([dn, md[::-1]]))], (c * 0.84).tolist(), cv2.LINE_AA, 4)
        cv2.polylines(img, [P(md)], False, (c * 0.66).tolist(), 3, cv2.LINE_AA, 4)
        cv2.fillPoly(alp, [P(np.concatenate([up, dn[::-1]]))], 1.0, cv2.LINE_AA, 4)
    a = cv2.resize(alp, (256, 256), interpolation=cv2.INTER_AREA); c = cv2.resize(img, (256, 256), interpolation=cv2.INTER_AREA)
    put("r3w_leaves", np.dstack([c, a]))


if __name__ == "__main__":
    g = turf(); slope(g); rock(); sky(); woods(); spray()
