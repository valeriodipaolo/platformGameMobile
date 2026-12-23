#!/usr/bin/env python3
"""Veduta aerea dell'arcipelago sotto la "Caduta dal cielo": r3s_isles (tutto, 1800 m) e r3s_isle (l'isola d'arrivo, 120 m).
Si costruisce il rilievo (costa frastagliata, creste, fondali) e da quello escono sabbia, foresta, roccia, laguna e barriera, con la
luce radente del tramonto. Alfa: 1 = acqua (lo shader ci aggiunge onde e riflessi), 0,5 = terra.

Uso:  python3 tools/gen_arcipelago.py
"""
import os
import numpy as np
from PIL import Image
from scipy import ndimage as ndi

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
SUN = np.array([0.66, 0.42, -0.62])


def smooth(a, b, x):
    x = np.clip((x - a) / (b - a), 0, 1)
    return x * x * (3 - 2 * x)


def noise(x, y, seed):
    """Rumore a gradiente liscio, 0..1, su coordinate qualsiasi."""
    xi, yi = np.floor(x).astype(np.int64), np.floor(y).astype(np.int64)
    fx, fy = x - xi, y - yi
    def g(i, j):
        h = (i * 374761393 + j * 668265263 + seed * 1442695041) & 0xFFFFFFFF
        h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
        a = (h ^ (h >> 16)) / 2 ** 32 * 2 * np.pi
        return np.cos(a) * (x - i) + np.sin(a) * (y - j)
    u, v = fx ** 3 * (fx * (fx * 6 - 15) + 10), fy ** 3 * (fy * (fy * 6 - 15) + 10)
    a = g(xi, yi) * (1 - u) + g(xi + 1, yi) * u
    b = g(xi, yi + 1) * (1 - u) + g(xi + 1, yi + 1) * u
    return 0.5 + 0.7 * (a * (1 - v) + b * v)


def fbm(x, y, seed, octv=6, gain=0.5):
    s = t = 0
    a = 1.0
    for o in range(octv):
        s = s + a * noise(x * 2 ** o + 17.3 * o, y * 2 ** o - 9.1 * o, seed + o); t += a; a *= gain
    return s / t


def ridged(x, y, seed, octv=6):
    s = t = 0
    a = 1.0
    for o in range(octv):
        s = s + a * (1 - abs(2 * noise(x * 2 ** o + 5.7 * o, y * 2 ** o + 3.3 * o, seed + o) - 1)) ** 2; t += a; a *= 0.5
    return s / t


def coast(a):
    """Raggio della costa dell'isola d'arrivo: la stessa formula di SkyfallScene.coast."""
    return 21.5 + 1.6 * np.sin(2 * a + 0.6) + 1.1 * np.sin(3 * a + 2.1) + 0.7 * np.sin(5 * a + 4.0)


def paint(n, span, isles, m_per_px, home):
    c = (np.arange(n) + 0.5) / n * span - span / 2
    X, Z = np.meshgrid(c, c)
    e = np.full((n, n), -9.0)                                   # quota "normalizzata": 0 sulla costa
    H = np.zeros((n, n))
    if not home:
        wx, wz = 90 * (fbm(X / 170, Z / 170, 3) - 0.5), 90 * (fbm(X / 170 + 40, Z / 170, 4) - 0.5)
        for x, z, r, h, st, an in isles:
            dx, dz = X - x + wx, Z - z + wz
            p, q = dx * np.cos(an) + dz * np.sin(an), -dx * np.sin(an) + dz * np.cos(an)
            d = np.hypot(p, q * st) / r
            k = 1 - d + 1.5 * (fbm((X + x) / (r * 1.1), (Z - z) / (r * 1.1), 11) - 0.5)
            up = k > e
            e = np.where(up, k, e); H = np.where(up, h, H)
        rr = np.hypot(X, Z)
        k = (coast(np.arctan2(Z, X)) - rr) / 34.0 + 0.02 * (fbm(X / 5, Z / 5, 21) - 0.5)
        e = np.where(rr < 90, k, e); H = np.where(rr < 60, 3, H)
    else:
        k = (coast(np.arctan2(Z, X)) - np.hypot(X, Z)) / 34.0
        e = k + 0.02 * (fbm(X / 5, Z / 5, 21) - 0.5)
        H[:] = 3
    # acqua: sabbia chiara sotto poca acqua, poi turchese, poi il blu del largo; chiazze di corallo e di alghe
    dp = np.clip(-e, 0, 9)
    scale = 1.0 if home else np.where(np.hypot(X, Z) < 90, 1.0, 0.75)              # attorno all'isola d'arrivo le due immagini combaciano
    dp = dp / scale + 0.10 * (fbm(X / 14, Z / 14, 31) - 0.5) * smooth(0.02, 0.2, dp)
    deep = np.array([0.045, 0.150, 0.265]); mid = np.array([0.04, 0.33, 0.42]); turq = np.array([0.22, 0.62, 0.62]); wet = np.array([0.66, 0.72, 0.60])
    col = np.where(dp[..., None] < 0.10, wet + (turq - wet) * smooth(0, 0.10, dp)[..., None], turq + (mid - turq) * smooth(0.10, 0.38, dp)[..., None])
    col = col + (deep - col) * smooth(0.30, 1.15, dp)[..., None]
    reef = smooth(0.52, 0.66, fbm(X / 9, Z / 9, 41)) * smooth(0.10, 0.2, dp) * (1 - smooth(0.45, 0.75, dp))
    col = col * (1 - 0.55 * reef[..., None]) + np.array([0.07, 0.17, 0.13]) * 0.55 * reef[..., None]
    col *= (0.93 + 0.14 * fbm(X / 260, Z / 260, 51))[..., None]
    # frangenti: due linee spezzate vicino alla riva
    br = fbm(X / 6 if not home else X / 3, Z / 6 if not home else Z / 3, 61)
    foam = smooth(0.030, 0.0, abs(e + 0.012 + 0.02 * (br - 0.5))) * smooth(0.35, 0.55, br) + 0.6 * smooth(0.014, 0.0, abs(e + 0.065 + 0.03 * (br - 0.5))) * smooth(0.5, 0.62, br)
    col += (np.array([0.95, 0.95, 0.92]) - col) * np.clip(foam, 0, 1)[..., None] * 0.85
    # terra
    land = smooth(-0.004, 0.006, e)
    rid = ridged(X / 95, Z / 95, 71)
    h = H * np.clip(e, 0, 1) ** 1.15 * (0.55 + 0.9 * rid) + 1.2 * fbm(X / 4, Z / 4, 81, 4) * np.clip(e * 6, 0, 1)
    crowns = ndi.gaussian_filter(np.random.default_rng(5).normal(size=(n, n)), 1.1 if not home else 5); crowns = crowns / crowns.std()
    veg = smooth(0.085, 0.15, e + 0.05 * (fbm(X / 11, Z / 11, 91) - 0.5)) if not home else np.zeros((n, n))
    h = h + veg * crowns * 1.6 * (m_per_px / 1.7)
    gy, gx = np.gradient(h, m_per_px)
    nrm = np.dstack([-gx, np.ones_like(h), -gy]); nrm /= np.linalg.norm(nrm, axis=2, keepdims=True)
    lit = np.clip((nrm * (SUN / np.linalg.norm(SUN))).sum(2), 0, 1)
    steep = smooth(0.70, 0.52, nrm[..., 1])
    sand = np.array([0.80, 0.70, 0.53]) * (0.93 + 0.14 * fbm(X / 3, Z / 3, 95))[..., None]
    f1, f2 = np.array([0.10, 0.17, 0.065]), np.array([0.25, 0.30, 0.11])
    fv = f1 + (f2 - f1) * np.clip(0.5 + 0.28 * crowns + 0.9 * (fbm(X / 60, Z / 60, 97) - 0.5), 0, 1)[..., None]
    lc = sand + (fv - sand) * veg[..., None]
    lc += (np.array([0.40, 0.36, 0.31]) - lc) * (steep * smooth(0.2, 0.4, e))[..., None]
    lc *= (0.42 + 1.05 * lit)[..., None] * np.array([1.08, 1.0, 0.9])
    lc = lc * (1 - 0.28 * smooth(0.03, 0.0, e))[..., None]                      # battigia bagnata
    col = col + (lc - col) * land[..., None]
    return np.dstack([np.clip(col, 0, 1), 1 - 0.5 * land])


def main():
    r = np.random.default_rng(12)
    isles = []
    while len(isles) < 15:
        a, d = r.uniform(0, 2 * np.pi), 170 + 640 * r.uniform() ** 0.8
        x, z, rad = np.cos(a) * d, np.sin(a) * d, 34 + 80 * r.uniform() ** 1.6
        if any(np.hypot(x - i[0], z - i[1]) < (rad + i[2]) * 1.1 for i in isles) or max(abs(x), abs(z)) + rad * 1.5 > 890 or d < 70 + rad * 1.6:
            continue
        isles.append((x, z, rad, rad * r.uniform(0.7, 1.2), r.uniform(1.0, 1.8), r.uniform(0, np.pi)))
    for name, n, span, home in (("r3s_isles", 1024, 1800.0, False), ("r3s_isle", 1024, 120.0, True)):
        a = paint(n, span, isles, span / n, home)
        Image.fromarray((a * 255).round().astype(np.uint8), "RGBA").save(os.path.join(RES, name + ".png"))
        print(name)


if __name__ == "__main__":
    main()
