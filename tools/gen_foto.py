#!/usr/bin/env python3
"""Materiali del 3D da fotografie vere (tools/foto, CC0): roccia, rupe muschiata, roccia rossa, terra, prato, lettiera, terreno bruciato.

Ogni trama tiene il colore medio di quella disegnata che sostituisce (MEAN, in sRGB 0-255): la luce dei livelli è tarata su quello.
Il rilievo (<nome>_n.png) viene dalla quota fotografata più i dettagli fini della foto, nello stesso formato di gen_normals.py.
Uso: python3 tools/gen_foto.py [nomi]
"""
import os, sys
import numpy as np
from PIL import Image
from scipy import ndimage as ndi

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "app", "src", "main", "res", "drawable-nodpi")
W = np.array([0.299, 0.587, 0.114])


def load(n): return np.asarray(Image.open(os.path.join(HERE, "foto", n + ".jpg")).convert("RGB")).astype(np.float32) / 255
def height(n): return np.asarray(Image.open(os.path.join(HERE, "foto", n + "_h.jpg")).convert("L")).astype(np.float32) / 255
def sm(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)
def blur(a, s): return ndi.gaussian_filter(a, (s, s) + (0,) * (a.ndim - 2), mode="wrap")
def lum(a): return a @ W
def col(*c): return np.array(c, np.float32) / 255


def noise(seed, base=2, octaves=4, n=1024):
    """rumore morbido che si ripete senza giunture, 0..1"""
    r = np.random.default_rng(seed); out = np.zeros((n, n), np.float32)
    for o in range(octaves): out += 0.55 ** o * ndi.zoom(np.pad(r.random((base * 2 ** o,) * 2), 2, mode="wrap"), n / (base * 2 ** o), order=3, mode="grid-wrap", grid_mode=True)[int(2 * n / (base * 2 ** o)):int(2 * n / (base * 2 ** o)) + n, int(2 * n / (base * 2 ** o)):int(2 * n / (base * 2 ** o)) + n]
    lo, hi = np.percentile(out, 2), np.percentile(out, 98); return np.clip((out - lo) / (hi - lo), 0, 1)


def even(a, s=150, k=0.75):
    """toglie le grandi macchie chiare e scure: ripetuta, la trama non si riconosce"""
    l = blur(lum(a), s); return np.clip(a * (1 + k * (l.mean() / np.maximum(l, 0.05) - 1))[..., None], 0, 1)


def fit(a, mean, contrast=1.0):
    m = col(*mean); a = (a - a.mean((0, 1))) * contrast + a.mean((0, 1))
    for _ in range(4): a = np.clip(a * (float(m @ W) / max(1e-3, float(a.mean((0, 1)) @ W))), 0, 1)          # solo la luminosità: forzare canale per canale sporcava le tinte
    return a


def toned(a, c, keep):
    """stessa foto, altra tinta: c = colore medio, keep = quanto resta delle differenze di colore della foto"""
    l = lum(a)[..., None]; base = l * c / max(1e-3, float(c @ W)); return np.clip(base + (a - l) * keep, 0, 1)


def normal(h, k, size):
    h = h - ndi.gaussian_filter(h, 60, mode="wrap"); h = ndi.gaussian_filter(h, 0.7, mode="wrap"); h /= max(1e-4, np.percentile(np.abs(h), 98))
    gx = (np.roll(h, -1, 1) - np.roll(h, 1, 1)) * 0.5; gy = (np.roll(h, -1, 0) - np.roll(h, 1, 0)) * 0.5
    n = np.dstack([-gx * k, -gy * k, np.ones_like(h)]); n /= np.linalg.norm(n, axis=2, keepdims=True)
    return Image.fromarray(((n * 0.5 + 0.5) * 255).round().astype(np.uint8)).resize((size, size), Image.LANCZOS)


def save(name, a, h, k, size=1024, nsize=512):
    Image.fromarray((np.clip(a, 0, 1) * 255).round().astype(np.uint8)).resize((size, size), Image.LANCZOS).save(os.path.join(RES, name + ".jpg"), quality=90)          # jpg: una foto in png pesa cinque volte tanto
    normal(h, k, nsize).save(os.path.join(RES, name + "_n.jpg"), quality=93, subsampling=0)
    for q in ("", "_n"):
        if os.path.exists(os.path.join(RES, name + q + ".png")): os.remove(os.path.join(RES, name + q + ".png"))
    print(name, "colore medio", (a.mean((0, 1)) * 255).round())


rock, rh, soil, sh = load("roccia"), height("roccia"), load("terreno"), height("terreno")
rock = even(rock, 120, 0.6); soil = even(soil)
fine = lum(rock) - blur(lum(rock), 6); rough = rh + 0.5 * fine                       # quota + grana
sfine = lum(soil) - blur(lum(soil), 5); srough = 0.7 * sh + 0.9 * sfine
green = sm(0.02, 0.16, soil[..., 1] - 0.5 * soil[..., 0] - 0.5 * soil[..., 2])       # dove nella foto c'è muschio
bare = np.clip(soil * np.array([1.02, 0.80, 1.25]) * (1 - 0.0 * green[..., None]), 0, 1)
earth = toned(soil, col(118, 90, 64), 0.25)                                          # la stessa terra senza il verde
cav = np.clip(1 + 1.1 * (rh - blur(rh, 14)), 0.45, 1.25)[..., None]                  # fessure più scure


blade = lum(load("erba")); blade = (blade - blur(blade, 10)); blade = np.clip(blade / (2.2 * blade.std()), -1, 1)      # i fili d'erba (disegnati, r3_grass di prima): la foto da sola è muschio


def grown(a, h, m, k=0.55):
    """sul verde crescono i fili"""
    return np.clip(a * (1 + k * m * blade[..., None]), 0, 1), h + 0.30 * m[..., 0] * blade


def leaves(a, h, n, colors, size, seed, petals=False):
    """foglie cadute (o petali), con l'ombra sotto: piccole, di tinte mescolate, alcune accartocciate"""
    r = np.random.default_rng(seed); N = a.shape[0]; a = a.copy(); h = h.copy(); yy, xx = np.mgrid[0:1, 0:1]
    for i in range(n):
        s = size * r.uniform(0.6, 1.25); R = int(s * 1.5) + 2; cx, cy = r.integers(0, N, 2); t = r.uniform(0, 6.283); c = col(*colors[r.integers(len(colors))]) * (r.uniform(0.80, 1.30) if not petals else r.uniform(0.85, 1.05))
        yy, xx = np.mgrid[-R:R + 1, -R:R + 1].astype(np.float32); u = xx * np.cos(t) + yy * np.sin(t); v = -xx * np.sin(t) + yy * np.cos(t); q = np.clip((u / s + 1) / 2, 0, 1)
        if petals: w = s * 0.62 * np.sqrt(np.clip(1 - (u / s) ** 2, 0, 1))
        else: w = s * (0.50 * np.sin(np.pi * q ** 0.85)) * (1 + 0.28 * np.abs(np.sin(q * 15 + i))) * (0.55 + 0.45 * r.random())
        m = np.clip((w - np.abs(v)) * 1.3, 0, 1) * (np.abs(u) < s)
        fold = 0.80 + 0.34 * (v > 0) * (0.5 + 0.5 * r.random()) ; vein = 1 - 0.28 * np.exp(-(v / 0.8) ** 2) - 0.10 * (np.abs(np.sin((np.abs(v) - u * 0.8) * 0.9)) > 0.93)
        py, px = (cy + np.arange(-R, R + 1)) % N, (cx + np.arange(-R, R + 1)) % N; g = np.ix_(py, px)
        sd = np.roll(np.roll(ndi.gaussian_filter(m, 1.6), 2, 0), 2, 1)[..., None]; a[g] = a[g] * (1 - 0.42 * sd)
        a[g] = a[g] * (1 - m[..., None]) + np.clip(c * (fold * (vein if not petals else 1))[..., None], 0, 1) * m[..., None]; h[g] = h[g] * (1 - m) + (h[g].mean() + 0.22 + 0.10 * (fold - 0.9)) * m
    return a, h


def mossy(base, amount, seed, tint):
    """muschio e licheni nelle sporgenze e nelle macchie di umido"""
    m = sm(0.5 - amount * 0.5, 0.75 - amount * 0.5, 0.62 * noise(seed, 3, 5) + 0.38 * (0.5 + 2.2 * (rh - blur(rh, 30))))
    g = toned(np.roll(soil, 300, 0), col(*tint), 0.5); return base * (1 - m[..., None]) + g * m[..., None], rough * (1 - 0.6 * m) + 0.5 * m * srough


def r3_rock(): save("r3_rock", fit(toned(rock * cav, col(124, 122, 117), 0.7), (109, 108, 104), 1.15), rough, 7)
def r3w_rock(): a, h = mossy(toned(rock * cav, col(124, 122, 117), 0.8), 0.05, 5, (66, 76, 40)); save("r3w_rock", fit(a, (108, 110, 95), 1.12), h, 7)
def r3h_rock(): save("r3h_rock", fit(toned(rock * cav, col(126, 121, 112), 0.95), (116, 112, 105), 1.2), rough, 7.5)
def r3s_stone():
    y = np.linspace(0, 1, 1024, endpoint=False)[:, None] + 0.02 * (noise(8, 3, 3) - 0.5); band = 0.5 + 0.5 * np.sin(2 * np.pi * (3 * y + 0.35 * np.sin(2 * np.pi * 5 * y)))          # strati chiari e scuri, come l'arenaria dei canyon
    c = toned(rock * cav, col(160, 104, 74), 0.6); c = c * (1 - 0.35 * band[..., None]) + toned(rock * cav, col(196, 152, 116), 0.45) * 0.35 * band[..., None]; save("r3s_stone", fit(c, (164, 112, 78), 1.2), rough, 7)
def r3_dirt(): save("r3_dirt", fit(earth, (104, 79, 56), 1.1), srough, 5)
def r3m_rock(): save("r3m_rock", fit(toned(earth, col(90, 76, 64), 0.2), (70, 58, 49), 1.15), srough, 5)
def r3m_wall(): save("r3m_wall", fit(toned(rock * cav, col(112, 92, 76), 0.6), (104, 84, 68), 1.2), rough, 7)
def grass(name, tint, mean, k=0.45, thick=0.55):
    d = noise(21, 3, 5)[..., None]; g = toned(soil, col(*tint), k); e = fit(earth, (96, 78, 52)); m = np.clip(thick + 0.5 * green[..., None] + 0.35 * (d - 0.5), 0, 1); a, h = grown(e * (1 - m) + g * m, srough, m); save(name, fit(a, mean, 1.1), h, 6)
def r3_grass(): grass("r3_grass", (66, 92, 48), (58, 80, 42))
def r3_forest(): grass("r3_forest", (80, 98, 46), (76, 82, 42), 0.6, 0.18)
def r3w_turf(): grass("r3w_turf", (62, 94, 44), (62, 88, 42), 0.32, 0.62)
def r3j_grass(): grass("r3j_grass", (52, 86, 40), (50, 78, 36), 0.45, 0.65)
def r3j_forest(): grass("r3j_forest", (62, 80, 40), (58, 70, 36), 0.5, 0.15)
def litter(name, n, mean, seed, size=15):
    q = np.full((1024, 1024, 1), 0.7); a, h = grown(toned(soil, col(100, 80, 46), 0.25), srough, q, 0.5); a, h = leaves(a, h, n, [(196, 122, 38), (176, 84, 30), (206, 158, 56), (150, 64, 30), (134, 96, 52), (110, 78, 46), (188, 140, 70)], size, seed); save(name, fit(a, mean, 1.0), h, 5)
def r3a_grass(): litter("r3a_grass", 800, (108, 86, 48), 3)
def r3a_forest(): litter("r3a_forest", 2600, (122, 88, 46), 4)
def bloom(name, tint, mean, n, thick):
    d = noise(22, 3, 5)[..., None]; g = toned(soil, col(*tint), 0.30); m = np.clip(thick + 0.5 * green[..., None] + 0.35 * (d - 0.5), 0, 1); a, h = grown(fit(earth, (96, 78, 52)) * (1 - m) + g * m, srough, m); a, h = leaves(a, h, n, [(244, 206, 214), (250, 232, 234), (232, 178, 194), (246, 240, 226)], 6.5, 6, True); save(name, fit(a, mean, 1.0), h, 4)
def r3d_grass(): bloom("r3d_grass", (68, 98, 50), (70, 92, 48), 420, 0.58)
def r3d_forest(): bloom("r3d_forest", (72, 98, 52), (74, 92, 48), 900, 0.35)
def burnt(name, mean, seed, glow):
    l = lum(soil)[..., None]; ash = noise(seed, 3, 5)[..., None]; c = np.clip(l * col(92, 74, 62) / 0.3 * 0.62, 0, 1); c = c * (1 - 0.55 * sm(0.55, 0.9, ash)) + 0.55 * sm(0.55, 0.9, ash) * np.clip(l * 0.85 + 0.05, 0, 1) * col(200, 192, 186)
    c = fit(c, mean, 1.25); k = (sm(0.90, 0.99, noise(seed + 1, 48, 3)) * sm(0.35, 0.1, sh) * glow)[..., None]; save(name, c * (1 - k) + col(255, 118, 28) * k, srough, 5.5)
def r3c_grass(): burnt("r3c_grass", (62, 47, 36), 31, 0.8)
def r3c_forest(): burnt("r3c_forest", (52, 38, 29), 41, 1.0)

def r3f_metal():
    """lamiera verniciata: graffi, colature di sporco, scrostature col bordo di ruggine. Chiara: il colore lo dà il vertice."""
    g = np.random.default_rng(9); n = 1024; d = noise(51, 3, 6); e = noise(52, 6, 5); a = np.ones((n, n, 3), np.float32) * (0.90 + 0.05 * (d - 0.5) + 0.05 * (e - 0.5))[..., None]; h = np.zeros((n, n), np.float32)
    drip = ndi.gaussian_filter(sm(0.55, 0.95, noise(53, 24, 3)), (70, 2.0), mode="wrap"); drip = drip / drip.max(); a *= 1 - 0.30 * (drip * sm(0.3, 0.8, d))[..., None] * np.array([0.8, 1.0, 1.25])
    chip = sm(0.74, 0.79, 0.45 * e + 0.55 * noise(54, 34, 4) + 0.10 * (lum(rock) - 0.4)); ring = np.clip(blur(chip, 4) * 1.5 - chip * 0.2, 0, 1)[..., None]; rust = toned(rock * cav, col(122, 80, 56), 0.5) * 0.62
    a = a * (1 - 0.45 * ring * np.array([0.35, 0.8, 1.1])); a = a * (1 - chip[..., None]) + rust * chip[..., None]; h -= chip * 0.8
    for i in range(150):                                                             # graffi
        x, y = g.integers(0, n, 2); an = g.uniform(0, 6.28); L = g.integers(20, 130); t = np.arange(L); xs, ys = (x + np.cos(an) * t).astype(int) % n, (y + np.sin(an) * t).astype(int) % n; a[ys, xs] *= g.uniform(0.62, 0.84); h[ys, xs] -= 0.5
    save("r3f_metal", a, h + 0.05 * e, 3)


def dry(name, c, contrast):
    """la sabbia resta quella disegnata, ma del colore della sabbia vera: beige, non gialla"""
    p = os.path.join(RES, name + ".png"); a = np.asarray(Image.open(p).convert("RGB")).astype(np.float32) / 255; l = lum(a)[..., None]; a = np.clip((l / l.mean() - 1) * contrast + 1, 0.2, 1.8) * col(*c); Image.fromarray((np.clip(a, 0, 1) * 255).round().astype(np.uint8)).save(p, optimize=True); print(name)
def r3s_sand(): dry("r3s_sand", (172, 146, 114), 1.0)
def r3s_dune(): dry("r3s_dune", (176, 142, 106), 1.0)
def r3j_sand(): dry("r3j_sand", (176, 158, 128), 1.0)


ALL = [r3s_sand, r3s_dune, r3j_sand, r3_rock, r3w_rock, r3h_rock, r3s_stone, r3_dirt, r3m_rock, r3m_wall, r3_grass, r3_forest, r3w_turf, r3j_grass, r3j_forest, r3a_grass, r3a_forest, r3d_grass, r3d_forest, r3c_grass, r3c_forest, r3f_metal]
if __name__ == "__main__":
    for f in ALL:
        if len(sys.argv) < 2 or f.__name__ in sys.argv[1:]: f()
