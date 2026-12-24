#!/usr/bin/env python3
"""Il paradiso: immagini dei livelli 3D del cielo. Nuvole bianche in pieno sole, marmo bianco venato d'oro, oro, cielo azzurro, arcobaleno.

Uso:  python3 tools/gen_paradiso.py [nome...]      (mare e cumuli partono dalle nuvole di gen_nubi.py)
"""
import os
import sys
import cv2
import numpy as np
from PIL import Image
import gen_nubi
from gen_arcipelago import fbm, smooth
import gen_cielo2d as c2
from gen_ore import ramp

RES = c2.RES


def tile_noise(n, cells, seed, octv=4):
    """Rumore 0..1 ripetibile su un quadrato di lato n."""
    rng = np.random.default_rng(seed); out = np.zeros((n, n), np.float32); a = 1.0; t = 0
    for o in range(octv):
        k = cells * 2 ** o
        g = rng.random((k, k)).astype(np.float32); g = np.pad(g, 2, mode="wrap")
        s = cv2.resize(g, None, fx=n / k, fy=n / k, interpolation=cv2.INTER_CUBIC); m = int(round(2 * n / k))
        out += a * s[m:m + n, m:m + n]; t += a; a *= 0.5
    return np.clip(out / t, 0, 1)


def soft(h, s):
    """Sfocatura che rispetta la ripetizione."""
    p = int(4 * s) + 2
    return cv2.GaussianBlur(np.pad(h, p, mode="wrap"), (0, 0), s)[p:-p, p:-p]


def billow(n, cells, seed):
    """Cavolfiore ripetibile: cupole di vapore accostate, 0 negli incavi e 1 in cima."""
    rng = np.random.default_rng(seed); y, x = np.mgrid[0:n, 0:n].astype(np.float32) / n * cells
    best = np.zeros((n, n), np.float32)
    for i in range(cells):
        for j in range(cells):
            cx, cy, r = i + rng.random(), j + rng.random(), 0.72 + 0.55 * rng.random()
            dx = np.abs(x - cx); dx = np.minimum(dx, cells - dx); dy = np.abs(y - cy); dy = np.minimum(dy, cells - dy)
            best = np.maximum(best, np.sqrt(np.clip(1 - (dx * dx + dy * dy) / (r * r), 0, 1)))
    return best


def nuvola(n=1024):
    """Il rilievo della nuvola su cui si cammina: rosso e verde = pendenza, blu = altezza. La luce e i colori li mette lo shader."""
    h = 0.62 * billow(n, 4, 1) + 0.30 * billow(n, 10, 2) + 0.09 * billow(n, 23, 3) + 0.08 * tile_noise(n, 12, 4)
    h = soft(h, 5)
    gx = (np.roll(h, -2, 1) - np.roll(h, 2, 1)); gy = (np.roll(h, -2, 0) - np.roll(h, 2, 0))
    t = np.clip((h - h.min()) / (h.max() - h.min()), 0, 1)
    c = np.dstack([np.clip(0.5 - 12 * gx, 0, 1), np.clip(0.5 - 12 * gy, 0, 1), t])
    c2.save("r3e_cloud", c)


def marmo(n=1024):
    """Marmo bianco lucidato: velature grigie larghe, vene sottili grigie e qualche filo d'oro."""
    y, x = np.mgrid[0:n, 0:n].astype(np.float32) / n
    a, b, w = tile_noise(n, 3, 11, 5), tile_noise(n, 4, 12, 6), tile_noise(n, 2, 13, 5)
    def vena(kx, ky, am, sh, seed):                                              # onde oblique ripetibili, spezzate dal rumore
        q = np.sin(2 * np.pi * (kx * x + ky * y + am * tile_noise(n, 3, seed, 6) + 0.35 * am * tile_noise(n, 9, seed + 1, 5)))
        return (1 - np.abs(q)) ** sh
    v1, v2, g = vena(1, 1, 2.2, 26, 14), vena(2, 1, 1.9, 40, 24), vena(1, 2, 2.4, 60, 34)
    c = np.ones((n, n, 3), np.float32) * np.array([0.965, 0.96, 0.95])
    c -= (0.13 * smooth(0.45, 0.8, a) + 0.05 * smooth(0.4, 0.8, b) + 0.05 * vena(1, 1, 2.2, 4, 14))[..., None] * np.array([1.0, 0.95, 0.85])
    c -= (0.30 * v1 * smooth(0.35, 0.62, w) + 0.20 * v2 * smooth(0.40, 0.62, b))[..., None] * np.array([1.0, 0.98, 0.92])
    k = (g * smooth(0.48, 0.60, a))[..., None] * 0.75
    c = c * (1 - k) + np.array([0.86, 0.64, 0.28]) * k
    c2.save("r3e_marble", cv2.resize(c.astype(np.float32), (1024, 1024), interpolation=cv2.INTER_AREA))


def oro(n=256):
    """Oro battuto a mano."""
    h = 0.7 * billow(n, 14, 21) + 0.3 * tile_noise(n, 16, 22)
    h = soft(h, 1.2); gx = np.roll(h, -1, 1) - np.roll(h, 1, 1); gy = np.roll(h, -1, 0) - np.roll(h, 1, 0)
    t = np.clip(0.62 + 2.6 * (-gx - gy) + 0.35 * (h - 0.6), 0, 1)[..., None]
    c = np.array([0.62, 0.38, 0.10]) * (1 - t) + np.array([1.0, 0.84, 0.44]) * t
    c2.save("r3e_gold", c)


def cielo(W=1024, H=512):
    """Azzurro pieno in alto, luce verso l'orizzonte (a un terzo); cirri di seta."""
    y, x = np.mgrid[0:H, 0:W].astype(float); v = y / H
    c = ramp(v, [(0, (0.24, 0.53, 0.92)), (0.07, (0.36, 0.64, 0.96)), (0.15, (0.58, 0.79, 0.98)), (0.215, (0.86, 0.93, 0.99)), (0.26, (0.99, 0.98, 0.95)), (1, (0.93, 0.95, 0.98))])
    q = x + 60 * fbm(x / 260, y / 60, 31, 3)
    n = fbm(q / 210.0, (y + 0.10 * x) / 15.0, 32, 6); k = smooth(0.50, 0.80, n) * smooth(0.33, 0.2, v) * smooth(-0.02, 0.05, v)
    c = c + (np.array([1.0, 1.0, 1.0]) - c) * (0.62 * k)[..., None]
    c2.save("r3e_sky", c + np.random.default_rng(5).normal(0, 0.003, c.shape))


def arcobaleno(W=1024, H=512):
    """Arco intero visto da lontano, con l'arco secondario appena accennato."""
    y, x = np.mgrid[0:H, 0:W].astype(np.float32); r = np.hypot((x - W / 2) / (W / 2), (H - y) / H)
    def band(r0, r1, inv):
        t = np.clip((r - r0) / (r1 - r0), 0, 1); t = 1 - t if inv else t
        hue = 0.80 * np.clip(1.12 - 1.18 * t, 0, 1)                                                       # dentro viola, fuori rosso
        rgb = np.clip(np.stack([np.abs(hue * 6 - 3) - 1, 2 - np.abs(hue * 6 - 2), 2 - np.abs(hue * 6 - 4)], -1), 0, 1)
        rgb = 0.30 + 0.70 * rgb; m = smooth(r0, r0 + 0.16 * (r1 - r0), r) * smooth(r1, r1 - 0.14 * (r1 - r0), r)
        return rgb, m
    a1, m1 = band(0.80, 0.91, False); a2, m2 = band(0.955, 1.0, True)
    al = 0.80 * m1 + 0.22 * m2; c = (a1 * (0.80 * m1)[..., None] + a2 * (0.22 * m2)[..., None]) / np.maximum(al, 1e-3)[..., None]
    c2.save("r3e_rainbow", c, al * smooth(0, 0.16, 1 - y / H))


def iride(W=64, H=256):
    """Le lastre del ponte d'arcobaleno: vetro luminoso, i sette colori da un lato all'altro."""
    y, x = np.mgrid[0:H, 0:W].astype(np.float32); t = np.clip((y / H - 0.04) / 0.92, 0, 1)
    stops = [(0, (0.98, 0.36, 0.38)), (0.17, (1.0, 0.62, 0.30)), (0.34, (1.0, 0.90, 0.40)), (0.51, (0.50, 0.88, 0.48)), (0.68, (0.38, 0.78, 0.98)), (0.84, (0.46, 0.52, 0.98)), (1, (0.78, 0.50, 0.96))]
    c = ramp(t, stops); v = 1 - np.abs(x / W - 0.5) * 2
    c = c + (1 - c) * (0.30 * smooth(0.35, 0.0, v) + 0.16 * smooth(0.5, 1.0, v))[..., None]
    c2.save("r3e_iris", c)


def solicello(n=512):
    """Superficie di un piccolo sole: granuli chiari, solchi aranciati, qualche brace più viva."""
    h = 0.55 * billow(n, 13, 41) + 0.30 * tile_noise(n, 7, 42, 5) + 0.25 * tile_noise(n, 26, 43, 3); h = (h - h.min()) / (h.max() - h.min()); y = np.mgrid[0:n, 0:n][0] / n
    c2.save("r3e_sun", ramp(np.clip(h, 0, 1), [(0, (0.72, 0.20, 0.02)), (0.40, (0.94, 0.42, 0.05)), (0.65, (1.0, 0.68, 0.16)), (0.85, (1.0, 0.86, 0.42)), (1, (1.0, 0.96, 0.75))]))


def fiori(n=512):
    """Fronda in fiore: grappolo di fiorellini bianchi e rosa, qualche foglia tenera. Contorno ritagliato."""
    S = 2; m = n * S; rng = np.random.default_rng(9); img = np.zeros((m, m, 4), np.float32)
    def stamp(cx, cy, mask, col):
        h = mask.shape[0]; x0, y0 = int(cx - h / 2), int(cy - h / 2)
        if x0 < 0 or y0 < 0 or x0 + h > m or y0 + h > m: return
        d = img[y0:y0 + h, x0:x0 + h]; a = mask[..., None]; d[..., :3] = d[..., :3] * (1 - a) + col * a; d[..., 3] = np.maximum(d[..., 3], mask)
    def petals(r, k, a0, wd):
        h = int(2 * r) + 4; y, x = np.mgrid[0:h, 0:h].astype(np.float32) - h / 2; q = np.hypot(x, y) / r; an = np.arctan2(y, x) + a0
        lobe = 0.62 + 0.38 * np.abs(np.cos(an * k / 2)) ** wd; return np.clip((lobe - q) * r / 1.5, 0, 1), q, an
    pts = [(rng.normal(0, 0.20), rng.normal(0, 0.18)) for _ in range(430)]; pts = [p for p in pts if (p[0] / 0.45) ** 2 + (p[1] / 0.40) ** 2 < 1]
    for i, (px, py) in enumerate(pts):
        cx, cy, z = (0.5 + px) * m, (0.5 + py) * m, i / len(pts); lt = (0.80 + 0.20 * z) * (1.04 - 0.18 * (py + 0.4))
        if i % 6 == 0:
            r = 0.055 * m; h = int(2 * r); y, x = np.mgrid[0:h, 0:h].astype(np.float32) - h / 2; a = rng.random() * 6.28; u, v = x * np.cos(a) + y * np.sin(a), -x * np.sin(a) + y * np.cos(a)
            stamp(cx, cy, np.clip((1 - (u / r) ** 2 - (v / (0.40 * r)) ** 2) * 6, 0, 1), (np.array([0.50, 0.68, 0.34]) * lt * (0.85 + 0.3 * np.clip(v / r + 0.5, 0, 1))[..., None])); continue
        r = (0.034 + 0.016 * rng.random()) * m; ma, q, an = petals(r, 5, rng.random() * 6.28, 0.6)
        pk = rng.random(); base = np.array([1.0, 0.96, 0.97]) * (1 - pk) + np.array([1.0, 0.72, 0.82]) * pk
        c = base * (0.86 + 0.14 * np.clip(q, 0, 1))[..., None] * lt; c = np.where((q < 0.42)[..., None], c * np.array([1.0, 0.80, 0.86]), c); c = np.where((q < 0.17)[..., None], np.array([1.0, 0.80, 0.34]) * lt, c)
        stamp(cx, cy, ma, c)
    out = cv2.resize(img, (n, n), interpolation=cv2.INTER_AREA); al = out[..., 3]; rgb = np.where(al[..., None] > 0.02, out[..., :3], np.array([0.95, 0.85, 0.88]))
    c2.save("r3e_bloom", np.clip(rgb, 0, 1), al)


def day_film(c, ex):
    """Pellicola da mezzogiorno: creste bianche, incavi celesti."""
    c = gen_nubi.film(c, ex); l = c.mean(2, keepdims=True); t = np.clip((l - 0.26) / 0.56, 0, 1); t = t * t * (3 - 2 * t)
    lo, hi = np.array([0.56, 0.68, 0.88]), np.array([1.0, 0.99, 0.975])
    return lo + (hi - lo) * t


def mare(): c2.save("r3e_sea", day_film(gen_nubi.run("mare", 1024, 1024)[..., :3], 0.34))


def cumuli():
    """I quattro cumuli di gen_nubi, in pieno sole."""
    atlas = np.zeros((1024, 1024, 4))
    for k, seed in enumerate((1, 3, 6, 8)):
        a = gen_nubi.run("cumulo", 620, 620, seed)[90:602, 54:566]; al = a[..., 3:4]
        col = day_film(a[..., :3] / np.maximum(al, 1e-3), 0.40); v = np.linspace(0, 1, 512)[:, None, None]
        al = (al * np.clip((0.96 - v) / 0.24, 0, 1) * np.clip(v / 0.04, 0, 1)) ** 0.75
        y, x = (k // 2) * 512, (k % 2) * 512
        atlas[y:y + 512, x:x + 512] = np.dstack([np.where(al > 0.004, col, 0.95), al])
    c2.save("r3e_cumuli", atlas[..., :3], atlas[..., 3])


ALL = dict(nuvola=nuvola, marmo=marmo, oro=oro, cielo=cielo, arcobaleno=arcobaleno, iride=iride, fiori=fiori, solicello=solicello, mare=mare, cumuli=cumuli)
if __name__ == "__main__":
    for k in (sys.argv[1:] or ALL):
        ALL[k]()
