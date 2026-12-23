#!/usr/bin/env python3
"""Trame della cresta sopra le nuvole (livelli del cielo 3D): pascolo d'alta quota, roccia fratturata, conci di pietra antica.
Prima si costruisce il rilievo vero (fratture, strati, sassi), poi colore e normali escono da quello: per questo la luce del gioco ci
gira sopra in modo credibile. Si ripetono senza giunture.

Uso:  python3 tools/gen_cresta.py
"""
import os
import numpy as np
from PIL import Image
from scipy import ndimage as ndi
from scipy.spatial import cKDTree

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512


def fbm(seed, slope=1.0, lo=1, hi=256, ax=1.0, ay=1.0):
    """Rumore ripetibile con spettro a legge di potenza, 0..1 circa; ax/ay lo stirano."""
    r = np.random.default_rng(seed)
    fx, fy = np.meshgrid(np.fft.fftfreq(N) * N * ax, np.fft.fftfreq(N) * N * ay)
    f = np.hypot(fx, fy)
    amp = np.where((f >= lo) & (f <= hi), 1.0 / np.maximum(f, 1) ** (slope + 1), 0)
    n = np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(N, N))) * amp))
    n = (n - n.mean()) / (n.std() + 1e-9)
    return np.clip(0.5 + n * 0.2, 0, 1)


def voronoi(seed, count, warp=None, stretch=1.0):
    """Distanza dal bordo tra le celle (0 sulla frattura) e indice della cella; ripetibile."""
    r = np.random.default_rng(seed)
    p = r.uniform(0, N, (count, 2))
    q = np.concatenate([p + [ox * N, oy * N] for ox in (-1, 0, 1) for oy in (-1, 0, 1)])
    yy, xx = np.mgrid[0:N, 0:N].astype(float)
    if warp is not None:
        xx = xx + warp[0]; yy = yy + warp[1]
    t = cKDTree(q * [1, stretch])
    d, i = t.query(np.dstack([xx, yy * stretch]).reshape(-1, 2), k=2)
    return (d[:, 1] - d[:, 0]).reshape(N, N), (i[:, 0] % count).reshape(N, N)


def smooth(a, b, x):
    x = np.clip((x - a) / (b - a), 0, 1)
    return x * x * (3 - 2 * x)


def mix(a, b, k):
    return a + (np.asarray(b) - a) * k[..., None]


def cavity(h, s):
    """Quanto un punto sta in una rientranza (occlusione): 1 aperto, <1 incassato."""
    return np.clip(1 + (h - ndi.gaussian_filter(h, s, mode="wrap")) * 0.42 / s, 0.45, 1.16)


def save(name, col, h, k):
    """Colore (0..1 sRGB) e mappa delle normali dal rilievo h, in pixel."""
    rgb = (np.clip(col, 0, 1) * 255).astype(np.uint8)
    Image.fromarray(rgb).save(os.path.join(RES, name + ".png"))
    gx = (np.roll(h, -1, 1) - np.roll(h, 1, 1)) * 0.5 * k
    gy = (np.roll(h, -1, 0) - np.roll(h, 1, 0)) * 0.5 * k
    n = np.dstack([-gx, -gy, np.ones_like(h)])
    n /= np.linalg.norm(n, axis=2, keepdims=True)
    Image.fromarray(((n * 0.5 + 0.5) * 255).round().astype(np.uint8)).resize((256, 256), Image.LANCZOS).save(os.path.join(RES, name + "_n.png"))
    print(name, rgb.mean((0, 1)).round())


def rock(seed=5):
    w = (60 * (fbm(seed, 1.2, 1, 40) - 0.5), 60 * (fbm(seed + 1, 1.2, 1, 40) - 0.5))
    e1, c1 = voronoi(seed + 2, 16, w, 2.1)                       # blocchi larghi e bassi: strati spezzati
    e2, c2 = voronoi(seed + 3, 90, (w[0] * 0.6, w[1] * 0.6), 1.7)
    r = np.random.default_rng(seed)
    base = r.uniform(-1, 1, 16)[c1] * 9 + r.uniform(-1, 1, 90)[c2] * 2.0
    base = ndi.gaussian_filter(base, 1.1, mode="wrap")
    fine = fbm(seed + 4, 0.75, 3, 256)
    strata = fbm(seed + 5, 0.9, 2, 120, ax=5.0, ay=0.8)              # venature quasi orizzontali
    h = base + 26 * (fbm(seed + 6, 1.4, 1, 64) - 0.5) + 15 * (fine - 0.5) + 12 * (strata - 0.5)
    lose = smooth(0.35, 0.6, fbm(seed + 13, 1.2, 1, 30))               # le fratture piccole si perdono qua e là
    h -= 8 * (1 - smooth(0, 5, e1)) + 3.2 * (1 - smooth(0, 3, e2)) * lose
    col = np.ones((N, N, 3)) * [0.47, 0.44, 0.405]
    col = mix(col, [0.60, 0.555, 0.49], smooth(0.35, 0.75, fbm(seed + 7, 1.2, 1, 60)))
    col = mix(col, [0.36, 0.35, 0.35], smooth(0.5, 0.8, strata) * 0.7)
    col *= (0.86 + 0.28 * r.uniform(0, 1, 90)[c2])[..., None]
    col *= (0.72 + 0.56 * fbm(seed + 8, 0.35, 8, 256))[..., None]      # grana
    li = smooth(0.62, 0.70, fbm(seed + 9, 1.0, 5, 128)) * smooth(0.45, 0.6, fbm(seed + 10, 1.4, 1, 12))
    col = mix(col, [0.70, 0.67, 0.55], li * 0.4)                     # licheni chiari e, più radi, arancio
    lo = smooth(0.70, 0.76, fbm(seed + 11, 1.0, 7, 128)) * smooth(0.5, 0.65, fbm(seed + 12, 1.4, 1, 10))
    col = mix(col, [0.57, 0.43, 0.24], lo * 0.4)
    col *= (cavity(h, 3) * cavity(h, 14) ** 0.8)[..., None]
    save("r3h_rock", col, h, 0.42)
    return h, col


def turf(rh, rc, seed=40, name="r3h_turf", bare=0.70):
    r = np.random.default_rng(seed)
    S = 2
    M = N * S
    cv_h = np.zeros((M, M), np.float32)
    col = np.zeros((M, M, 3), np.float32) + [0.13, 0.115, 0.065]
    import cv2
    # fili d'erba veri, dal basso all'alto: pagliericcio, oliva, verde spento, qualche filo rosso
    pal = np.array([[0.55, 0.47, 0.25], [0.42, 0.41, 0.17], [0.33, 0.35, 0.16], [0.64, 0.56, 0.33], [0.38, 0.39, 0.20], [0.46, 0.33, 0.21]])
    dirn = fbm(seed, 1.4, 1, 10) * 9
    dens = fbm(seed + 1, 1.2, 1, 30)
    for i in range(30000):
        x, y = r.uniform(0, N, 2)
        lev = i / 30000
        a = dirn[int(y), int(x)] + r.normal(0, 0.75)
        ln = r.uniform(9, 24) * S * (0.6 + 0.8 * dens[int(y), int(x)])
        bend = r.normal(0, 0.5)
        pts = []
        for t in np.linspace(0, 1, 5):
            pts.append([x * S + np.cos(a + bend * t) * ln * t, y * S + np.sin(a + bend * t) * ln * t])
        pts = np.array(pts)
        k = np.clip(int(r.integers(0, 6)) if r.random() < 0.35 else (0 if dens[int(y), int(x)] < 0.45 else 2 if dens[int(y), int(x)] > 0.6 else 1), 0, 5)
        c = pal[k] * r.uniform(0.75, 1.2) * (0.38 + 0.75 * lev)
        for ox in (-M, 0, M):
            for oy in (-M, 0, M):
                q = pts + [ox, oy]
                if q[:, 0].max() < 0 or q[:, 0].min() > M or q[:, 1].max() < 0 or q[:, 1].min() > M:
                    continue
                qq = (q * 16).astype(np.int32).reshape(-1, 1, 2)
                cv2.polylines(col, [qq], False, c.tolist(), 2 if lev > 0.3 else 3, cv2.LINE_AA, 4)
                cv2.polylines(cv_h, [qq], False, float(4 + 9 * lev), 2, cv2.LINE_AA, 4)
    col = cv2.resize(col, (N, N), interpolation=cv2.INTER_AREA).astype(float)
    h = cv2.resize(cv_h, (N, N), interpolation=cv2.INTER_AREA).astype(float)
    # affiora la roccia, con il bordo d'erba che la mangia
    m = smooth(bare, bare + 0.06, fbm(seed + 3, 1.3, 2, 22) + 0.16 * (fbm(seed + 4, 0.8, 8, 200) - 0.5))
    col = mix(col, 0, m) + rc * m[..., None] * 0.95
    h = h * (1 - m) + (rh * 0.35 + 8) * m
    # sassolini
    e, c = voronoi(seed + 5, 420)
    keep = r.random(420)[c] < 0.05
    st = smooth(1.5, 6, e) * keep * (1 - m)
    col = mix(col, 0, st) + (np.array([0.47, 0.445, 0.40]) * (0.7 + 0.5 * r.random(420)[c])[..., None] * (0.8 + 0.4 * fbm(seed + 6, 0.4, 10, 256))[..., None]) * st[..., None]
    h = h + st * 7
    col *= cavity(h, 5)[..., None]
    save(name, col, h, 0.30)


def ashlar(seed=80):
    """Faccia di un concio di calcare: angoli consumati, sbrecciature, buchi, colature e muschio in basso."""
    yy, xx = np.mgrid[0:N, 0:N].astype(float)
    ed = np.minimum(np.minimum(xx, N - 1 - xx), np.minimum(yy, N - 1 - yy))
    wob = 34 * (fbm(seed, 1.1, 2, 60) - 0.5) + 14 * (fbm(seed + 1, 0.8, 8, 200) - 0.5)
    edge = smooth(-2, 20, ed + wob - 2)
    chip = smooth(0.66, 0.74, fbm(seed + 2, 1.2, 3, 60)) * smooth(110, 0, ed)
    h = 26 * edge - 11 * chip + 14 * (fbm(seed + 3, 1.0, 2, 256) - 0.5)
    pit = smooth(0.78, 0.86, fbm(seed + 4, 0.55, 14, 120))            # travertino: buchi allungati
    pit = np.maximum(pit, 0.7 * smooth(0.78, 0.9, fbm(seed + 5, 0.8, 6, 90, ax=0.8, ay=2.2)))
    h -= 5 * pit
    e, _ = voronoi(seed + 6, 5, (90 * (fbm(seed + 7, 1.1, 1, 60) - 0.5), 90 * (fbm(seed + 8, 1.1, 1, 60) - 0.5)))
    cr = (1 - smooth(0, 2.6, e)) * smooth(0.42, 0.6, fbm(seed + 9, 1.4, 1, 8))
    h -= 10 * cr
    col = np.ones((N, N, 3)) * [0.66, 0.60, 0.51]
    col = mix(col, [0.74, 0.69, 0.60], smooth(0.4, 0.7, fbm(seed + 10, 1.3, 1, 40)))
    col = mix(col, [0.52, 0.47, 0.40], smooth(0.5, 0.75, fbm(seed + 11, 1.0, 1, 90, ax=2.2, ay=0.35)) * 0.6)      # colature
    col *= (0.80 + 0.40 * fbm(seed + 12, 0.35, 8, 256))[..., None]
    col = mix(col, [0.30, 0.285, 0.26], (1 - edge) * 0.75)
    mo = smooth(0.45, 0.95, fbm(seed + 13, 0.8, 3, 200) + 0.30 * (1 - edge) + 0.12 * (yy / N - 0.6))      # muschio: una velatura, più fitta negli spigoli
    col = mix(col, 0, mo * 0.30) + (np.array([0.40, 0.39, 0.28]) * (0.6 + 0.8 * fbm(seed + 14, 0.3, 14, 256))[..., None]) * (mo * 0.30)[..., None]
    col = mix(col, [0.70, 0.49, 0.20], smooth(0.72, 0.78, fbm(seed + 15, 1.0, 7, 128)) * 0.25)
    col *= (cavity(h, 3) * cavity(h, 10) ** 0.6)[..., None]
    save("r3h_marble", col, h, 0.34)


if __name__ == "__main__":
    import sys
    if sys.argv[1:] == ["calcare"]:
        ashlar(); sys.exit()
    rh, rc = rock()
    turf(rh, rc)
    turf(rh, rc, 60, "r3h_slope", 0.47)                              # fianchi: metà pascolo, metà roccia
    ashlar()
