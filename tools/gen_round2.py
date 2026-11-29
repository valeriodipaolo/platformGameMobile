#!/usr/bin/env python3
"""Trame rifatte nel secondo giro grafico: cemento della fabbrica (r3f_panel), roccia delle gallerie della miniera (r3m_wall), pietra
scolpita del tempio della giungla (r3j_temple), fogliame tropicale (r3j_foliage, opaco) e ciuffo di foglie per le chiome (r3j_crown,
con trasparenza). Tutte, tranne r3j_crown, si ripetono senza giunture. Uso: python3 tools/gen_round2.py"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
rng = np.random.default_rng(17)


def tnoise(n, octaves, seed, base=1):
    r = np.random.default_rng(seed)
    yy, xx = np.mgrid[0:n, 0:n] / n
    out = np.zeros((n, n)); amp = 1.0
    for o in range(octaves):
        f = base * 2 ** o
        for _ in range(5):
            kx, ky = r.integers(-f, f + 1, 2)
            out += amp * np.sin(2 * np.pi * (kx * xx + ky * yy) + r.uniform(0, 6.3))
        amp *= 0.55
    return (out - out.min()) / (out.max() - out.min())


def save(name, img):
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB" if img.shape[2] == 3 else "RGBA").save(os.path.join(RES, name + ".png"), optimize=True)


# ---- cemento: lastre con il giunto, macchie d'olio e di umidità, crepe sottili, granelli e una striscia gialla consumata
def concrete():
    n = 256
    yy, xx = np.mgrid[0:n, 0:n].astype(float)
    base = np.array((150, 150, 146), float)
    img = base * (0.82 + 0.25 * tnoise(n, 6, 1, 2))[..., None]
    stain = tnoise(n, 4, 2, 1)
    img *= (1 - 0.3 * np.clip((stain - 0.62) * 4, 0, 1))[..., None]
    oil = tnoise(n, 3, 3, 2)
    img = img * (1 - 0.45 * np.clip((oil - 0.8) * 6, 0, 1))[..., None]
    crack = (np.abs(tnoise(n, 5, 4, 2) - 0.5) < 0.004) & (tnoise(n, 3, 40, 1) > 0.55)
    img[crack] *= 0.7
    joint = (np.abs(xx - 0) < 2) | (np.abs(yy - 0) < 2) | (np.abs(xx - n + 1) < 2) | (np.abs(yy - n + 1) < 2)
    img[joint] *= 0.45
    stripe = (np.abs(yy - 200) < 9)
    wear = tnoise(n, 5, 5, 4) > 0.42
    img[stripe & wear] = np.array((214, 176, 40)) * (0.8 + 0.2 * tnoise(n, 3, 6, 4))[stripe & wear][:, None]
    img += rng.normal(0, 6, img.shape)
    save("r3f_panel", img)


# ---- roccia della galleria: strati inclinati di toni diversi, venature di quarzo, chiazze bagnate più scure e lucide
def minewall():
    n = 512
    yy, xx = np.mgrid[0:n, 0:n] / n
    warp = tnoise(n, 5, 7, 1)
    strata = np.sin((yy * 9 + xx * 2 + warp * 1.6) * 2 * np.pi)
    c1, c2, c3 = np.array((92, 72, 56), float), np.array((128, 104, 82), float), np.array((70, 58, 50), float)
    t = (strata + 1) / 2
    img = c1 + (c2 - c1) * t[..., None]
    img = img * (0.78 + 0.35 * tnoise(n, 6, 8, 4))[..., None]
    dark = tnoise(n, 4, 9, 2)
    img = img * (1 - 0.4 * np.clip((dark - 0.6) * 4, 0, 1))[..., None] + c3 * 0.0
    quartz = (np.abs(tnoise(n, 5, 10, 1) - 0.5) < 0.0045) & (tnoise(n, 3, 41, 1) > 0.5)
    img[quartz] = img[quartz] * 0.4 + np.array((200, 192, 176)) * 0.6
    ore = (tnoise(n, 6, 11, 8) > 0.88)
    img[ore] = np.array((196, 150, 70))
    cracks = np.abs(tnoise(n, 6, 12, 3) - 0.5) < 0.006
    img[cracks] *= 0.4
    img += rng.normal(0, 5, img.shape)
    save("r3m_wall", img)


# ---- tempio: blocchi squadrati di pietra con i giunti, uno su tre con un glifo inciso, muschio nelle fessure e dal basso
def temple():
    n = 256
    yy, xx = np.mgrid[0:n, 0:n].astype(float)
    stone = np.array((150, 140, 116), float)
    img = stone * (0.78 + 0.3 * tnoise(n, 6, 13, 2))[..., None]
    rows = 4
    bh = n / rows
    edge = np.zeros((n, n), bool)
    for r in range(rows):
        off = (r % 2) * n / 4
        y0 = r * bh
        edge |= np.abs(yy - y0) < 2.5
        for k in range(3):
            x = (off + k * n / 2) % n
            m = (yy >= y0) & (yy < y0 + bh)
            edge |= m & (np.abs(xx - x) < 2.5)
        tone = 0.85 + 0.3 * rng.random()
        img[(yy >= y0) & (yy < y0 + bh)] *= tone
    img[edge] *= 0.35
    glyph = Image.new("L", (n, n), 0)
    d = ImageDraw.Draw(glyph)
    for (cx, cy) in ((64, 32), (192, 160), (128, 224)):
        d.ellipse((cx - 18, cy - 18, cx + 18, cy + 18), outline=255, width=4)
        d.line((cx - 10, cy, cx + 10, cy), fill=255, width=4)
        d.line((cx, cy - 12, cx, cy + 6), fill=255, width=4)
        d.rectangle((cx - 4, cy + 8, cx + 4, cy + 13), fill=255)
    g = np.asarray(glyph, float) / 255
    img *= (1 - 0.45 * g)[..., None]
    moss = np.clip((tnoise(n, 5, 14, 2) - 0.45) * 3, 0, 1) * (0.35 + 0.65 * (yy / n))
    em = np.asarray(Image.fromarray((edge * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(4)), float) / 255
    moss = np.clip(moss + em * 0.8 * tnoise(n, 4, 15, 4), 0, 1)
    img = img * (1 - 0.7 * moss[..., None]) + np.array((70, 104, 40)) * 0.7 * moss[..., None]
    img += rng.normal(0, 4, img.shape)
    save("r3j_temple", img)


def leaf(d, cx, cy, ang, length, width, col, rr):
    """Foglia tropicale a lancia: margine curvo, nervatura centrale chiara, metà in ombra."""
    ca, sa = np.cos(ang), np.sin(ang)
    pts_l, pts_r = [], []
    for i in range(13):
        t = i / 12
        w = width * np.sin(np.pi * t) ** 0.8
        px, py = cx + ca * length * t, cy + sa * length * t
        pts_l.append((px - sa * w, py + ca * w)); pts_r.append((px + sa * w, py - ca * w))
    k = 0.8 + 0.4 * rr.random()
    c = tuple(int(min(255, v * k)) for v in col)
    cd = tuple(int(v * 0.72) for v in c)
    d.polygon(pts_l + [(cx + ca * length, cy + sa * length)], fill=c + (255,))
    d.polygon(pts_r + [(cx + ca * length, cy + sa * length)], fill=cd + (255,))
    d.line([(cx, cy), (cx + ca * length, cy + sa * length)], fill=tuple(min(255, int(v * 1.35)) for v in c) + (255,), width=2)
    for i in range(2, 11, 2):                                   # nervature laterali
        t = i / 12
        px, py = cx + ca * length * t, cy + sa * length * t
        w = width * np.sin(np.pi * t) ** 0.8 * 0.85
        d.line([(px, py), (px - sa * w + ca * 6, py + ca * w + sa * 6)], fill=cd + (255,), width=1)


def foliage():
    n = 256
    rr = np.random.default_rng(21)
    im = Image.new("RGBA", (n, n), (34, 70, 30, 255))
    d = ImageDraw.Draw(im)
    greens = [(60, 130, 50), (80, 150, 56), (46, 110, 48), (98, 160, 60), (70, 140, 74)]
    for _ in range(220):
        cx, cy = rr.uniform(0, n), rr.uniform(0, n)
        ang = rr.uniform(0, 2 * np.pi)
        for ox in (-n, 0, n):
            for oy in (-n, 0, n):
                leaf(d, cx + ox, cy + oy, ang, rr.uniform(26, 46), rr.uniform(6, 11), greens[rr.integers(len(greens))], rr)
    save("r3j_foliage", np.asarray(im.convert("RGB"), float))


def crown():
    n = 256
    rr = np.random.default_rng(22)
    im = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    greens = [(60, 130, 50), (80, 150, 56), (46, 110, 48), (98, 160, 60)]
    for _ in range(150):
        a = rr.uniform(0, 2 * np.pi)
        r0 = rr.uniform(0, 88) ** 1.0
        cx, cy = n / 2 + np.cos(a) * r0, n / 2 + np.sin(a) * r0
        leaf(d, cx, cy, a + rr.uniform(-0.6, 0.6), rr.uniform(34, 58), rr.uniform(8, 13), greens[rr.integers(len(greens))], rr)
    save("r3j_crown", np.asarray(im, float))


concrete(); minewall(); temple(); foliage(); crown()
print("ok")
