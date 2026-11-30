#!/usr/bin/env python3
"""Rami d'abete dal vero per le chiome vicine: r3b_branch innevato e r3c_branch carbonizzato (quello d'estate resta di gen_realistic.py).

Il ramo va da sinistra (attacco al tronco) a destra (punta), con l'asse a metà altezza. Rametti di secondo e terzo ordine inclinati
verso la punta, aghi corti e fitti tutto attorno; sopra più chiari (luce dal cielo), sotto più scuri e azzurrini, scuri anche vicino
all'asse (dove la luce non entra). Innevato: cuscinetti di neve bianchi con l'ombra azzurra posati sul lato alto di ogni rametto.
Carbonizzato: rametti neri quasi spogli, pochi aghi bruciati color ruggine, cenere grigia sopra e qualche brace accesa.

Uso: python3 tools/gen_branches2.py
"""
import math
import os

import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage as ndi

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
SS = 2
W, H = 512 * SS, 256 * SS
CY = H / 2


def half(t):
    """Metà altezza della chioma del ramo lungo l'asse (0 = attacco, 1 = punta)."""
    return (0.25 + 0.75 * math.sin(min(1.0, t / 0.3) * math.pi / 2)) * (1 - 0.75 * max(0.0, (t - 0.4) / 0.6)) * 100 * SS


def stem_y(x):
    return CY + math.sin(x / W * 2.4) * 7 * SS * (x / W)


def build(seed, kind):
    """Restituisce (rgba float HxWx4, maschera dei lati alti dei rametti per la neve, segmenti dei rametti)."""
    r = np.random.default_rng(seed)
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    twigs = []

    def needle_col(up, depth, tip):
        """up: -1 sotto .. 1 sopra; depth: 0 asse .. 1 bordo; tip: rametto giovane."""
        if kind == "burnt":
            if r.random() < 0.3:
                base = np.array([0.22, 0.11, 0.05]) * r.uniform(0.5, 1.1)          # aghi bruciati color ruggine
            else:
                base = np.array([0.06, 0.05, 0.05]) * r.uniform(0.6, 1.6)
        else:
            dark = np.array([0.06, 0.15, 0.10]); mid = np.array([0.14, 0.30, 0.17]); light = np.array([0.30, 0.47, 0.24])
            young = np.array([0.42, 0.62, 0.28])
            if kind == "snow":
                dark = np.array([0.04, 0.11, 0.10]); mid = np.array([0.09, 0.21, 0.17]); light = np.array([0.19, 0.33, 0.25]); young = np.array([0.26, 0.42, 0.3])
            k = 0.5 + 0.35 * up + 0.25 * depth + r.normal(0, 0.12)
            base = dark + (mid - dark) * min(1, max(0, k * 1.6)) + (light - mid) * max(0, k - 0.6) * 2.2
            if tip:
                base = base * 0.5 + young * 0.5
            if up < -0.3:
                base = base * np.array([0.85, 0.9, 1.05])                           # sotto: riflesso azzurrino del cielo
        return tuple(int(c * 255) for c in np.clip(base, 0, 1)) + (255,)

    def twig(x0, y0, ang, ln, width, level, depth0):
        """Rametto dritto appena curvo con gli aghi attorno; se level > 0 gemma rametti più piccoli."""
        n = max(4, int(ln / (2.2 * SS)))
        pts = []
        bend = r.uniform(-0.12, 0.12)
        for i in range(n + 1):
            t = i / n
            a = ang + bend * t
            pts.append((x0 + math.cos(a) * ln * t, y0 + math.sin(a) * ln * t))
        twigs.append((pts, width, level))
        bark = (70, 52, 36, 255) if kind != "burnt" else (16, 13, 12, 255)
        d.line(pts, fill=bark, width=max(1, int(width)))
        if level > 0:
            k = 0.2
            while k < 0.9:
                t = k
                px, py = pts[int(t * n)]
                for side in (-1, 1):
                    if r.random() < 0.15:
                        continue
                    sub = ln * (1 - t) * r.uniform(0.4, 0.6) + 5 * SS
                    twig(px, py, ang + side * r.uniform(0.7, 1.0), sub, width * 0.55, level - 1, depth0 + t * 0.3)
                k += r.uniform(0.1, 0.15)
        # aghi: corti, tutto attorno, inclinati verso la punta
        keep = 0.4 if kind == "burnt" else 1.0
        for i in range(1, n + 1):
            px, py = pts[i]
            t = i / n
            for _ in range(5 if level == 0 else 3):
                if r.random() > keep:
                    continue
                na = ang + r.choice((-1, 1)) * r.uniform(0.6, 1.3)
                nl = r.uniform(5.0, 8.0) * SS * (0.75 + 0.25 * (1 - t * 0.5))
                ex, ey = px + math.cos(na) * nl, py + math.sin(na) * nl
                up = max(-1.0, min(1.0, (CY - ey) / (90 * SS)))
                depth = min(1.0, abs(ey - stem_y(ex)) / max(1.0, half(ex / W)) + 0.2 * depth0)
                d.line([(px, py), (ex, ey)], fill=needle_col(up, depth, level == 0 and t > 0.7), width=max(1, int(1.3 * SS)))

    # strati: rametti dietro (che finiranno più scuri), poi davanti
    x = 0.04 * W
    while x < 0.9 * W:
        t = x / W
        hh = half(t)
        for side in (-1, 1):
            if r.random() < 0.12:
                continue
            ln = hh / math.sin(0.95) * r.uniform(0.8, 1.05)
            ang = side * r.uniform(0.8, 1.05) + r.uniform(-0.08, 0.08)
            twig(x, stem_y(x) + r.uniform(-3, 3) * SS, ang, ln, 2.2 * SS, 1, 0.0)
        x += r.uniform(15, 21) * SS
    d.line([(xx, stem_y(xx)) for xx in range(int(0.02 * W), int(0.96 * W), 5 * SS)], fill=(58, 42, 28, 255) if kind != "burnt" else (12, 10, 10, 255),
           width=int(4.0 * SS))
    twig(0.86 * W, stem_y(0.86 * W), 0.0, 0.12 * W, 2.0 * SS, 1, 0.0)            # germoglio di punta

    a = np.asarray(im).astype(float) / 255.0
    rgb, al = a[..., :3], a[..., 3]
    # ombra interna: dove la chioma è fitta (vicino all'asse) la luce non arriva
    dens = ndi.gaussian_filter(al, 9 * SS)
    occl = 1.0 - 0.45 * np.clip((dens - 0.35) / 0.5, 0, 1)
    rgb = rgb * occl[..., None]
    return rgb, al, twigs


def snow_on(rgb, al, twigs, seed):
    """Cuscinetti di neve sul lato alto dei rametti: bianco caldo in cima, azzurro in ombra sotto, qualche brillio."""
    r = np.random.default_rng(seed)
    sn = Image.new("L", (W, H), 0)
    ds = ImageDraw.Draw(sn)
    for pts, width, level in twigs:
        if level == 0 and r.random() < 0.6:
            continue
        for i in range(0, len(pts) - 1, 2):
            px, py = pts[i]
            t = i / max(1, len(pts) - 1)
            if r.random() < 0.55 + 0.3 * t:
                continue
            rx = r.uniform(3, 6) * SS * (1.2 if level >= 1 else 0.8)
            ry = rx * r.uniform(0.45, 0.6)
            qx, qy = pts[min(len(pts) - 1, i + 2)]
            for u in np.linspace(0, 1, 4):                       # cuscinetto allungato lungo il rametto
                cx, cy = px + (qx - px) * u, py + (qy - py) * u
                ds.ellipse([cx - rx, cy - ry * 1.5, cx + rx, cy + ry * 0.3], fill=255)
    s = np.asarray(sn).astype(float) / 255.0
    s = ndi.gaussian_filter(s, 1.2 * SS)
    s = np.clip((s - 0.35) * 3.0, 0, 1)
    # ombreggiatura della neve: gradiente verticale dentro ogni cuscinetto (sopra luce, sotto ombra azzurra)
    above = ndi.shift(s, (3 * SS, 0), order=0, cval=0)
    top = np.clip(s - above, 0, 1)
    shade = ndi.gaussian_filter(np.clip(s - ndi.shift(s, (-4 * SS, 0), order=0, cval=0), 0, 1), 1.5 * SS)
    lit = np.array([1.0, 0.99, 0.96]); shadow = np.array([0.66, 0.76, 0.92])
    k = np.clip(0.75 + 0.4 * ndi.gaussian_filter(top, 2 * SS) * 3 - 0.9 * shade, 0, 1)
    col = shadow + (lit - shadow) * k[..., None]
    grain = r.normal(0, 0.03, s.shape)
    col = np.clip(col + grain[..., None], 0, 1)
    spark = (r.random(s.shape) > 0.9975) & (s > 0.8)
    col[spark] = 1.0
    rgb = rgb * (1 - s[..., None]) + col * s[..., None]
    al = np.maximum(al, s)
    return rgb, al


def char_on(rgb, al, twigs, seed):
    """Cenere grigia sul lato alto dei rametti e braci arancioni sparse."""
    r = np.random.default_rng(seed)
    ash = Image.new("L", (W, H), 0)
    da = ImageDraw.Draw(ash)
    emb = Image.new("L", (W, H), 0)
    de = ImageDraw.Draw(emb)
    for pts, width, level in twigs:
        for i in range(0, len(pts) - 1, 3):
            px, py = pts[i]
            if r.random() < 0.3:
                rx = r.uniform(2, 5) * SS
                da.ellipse([px - rx, py - rx * 0.7, px + rx, py + rx * 0.1], fill=int(r.uniform(120, 255)))
            if r.random() < 0.012:
                er = r.uniform(1.5, 3.5) * SS
                de.ellipse([px - er, py - er, px + er, py + er], fill=255)
    a = ndi.gaussian_filter(np.asarray(ash).astype(float) / 255.0, 1.0 * SS) * al
    e = ndi.gaussian_filter(np.asarray(emb).astype(float) / 255.0, 1.2 * SS)
    ashc = np.array([0.3, 0.29, 0.28]) + r.normal(0, 0.05, a.shape)[..., None]
    rgb = rgb * (1 - 0.6 * a[..., None]) + ashc * 0.6 * a[..., None]
    glow = np.array([1.0, 0.45, 0.08])
    rgb = rgb * (1 - e[..., None]) + glow * e[..., None]
    rgb = rgb + np.array([0.9, 0.3, 0.02]) * ndi.gaussian_filter(e, 4 * SS)[..., None] * 0.5 * al[..., None]
    return np.clip(rgb, 0, 1), al


def save(name, rgb, al):
    a8 = np.dstack([np.clip(rgb, 0, 1), np.clip(al, 0, 1)])
    im = Image.fromarray((a8 * 255).astype(np.uint8), "RGBA").resize((W // SS, H // SS), Image.LANCZOS)
    a = np.asarray(im).astype(float) / 255.0
    rgb, al = a[..., :3], a[..., 3]
    w8 = ndi.gaussian_filter(al, 2.0)[..., None] + 1e-4                       # niente alone scuro sul contorno
    fill = np.dstack([ndi.gaussian_filter(rgb[..., i] * al, 2.0) for i in range(3)]) / w8
    rgb = np.where(al[..., None] > 0.5, rgb / np.maximum(al[..., None], 1e-3), fill)
    al = np.clip((al - 0.25) * 1.6, 0, 1)
    Image.fromarray((np.dstack([np.clip(rgb, 0, 1), al]) * 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, name + ".png"))
    print("scritto", name)


import sys
if "--summer" in sys.argv:
    rgb, al, tw = build(901, "summer")
    save("r3_branch", rgb, al)
    sys.exit()
rgb, al, tw = build(902, "snow")
rgb, al = snow_on(rgb, al, tw, 77)
save("r3b_branch", rgb, al)
rgb, al, tw = build(903, "burnt")
rgb, al = char_on(rgb, al, tw, 78)
save("r3c_branch", rgb, al)
