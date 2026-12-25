#!/usr/bin/env python3
"""Pezzi nuovi del livello 5 nello stile originale dei livelli 2D dell'estate (stesse trame di erba, terra, corteccia e roccia, 96 pixel per
casella): tronchi, assi, pali, massi col muschio, zattera, parete di roccia attorno al portone.

Uso:  python3 tools/gen_estate_classica.py
"""
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 96
rnd = np.random.default_rng(29)


def tex(name): return Image.open(os.path.join(RES, name + ".png")).convert("RGB")
def arr(im): return np.asarray(im).astype(np.float32) / 255.0
def save(a, name):
    Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8), "RGBA").save(os.path.join(RES, name + ".png"))
    print("scritto", name, a.shape[1], a.shape[0])


def wrap(a, n):
    """Ripetibile in orizzontale: gli ultimi n pixel sfumano nei primi."""
    k = np.linspace(0, 1, n)[None, :, None]
    out = a[:, :-n].copy(); out[:, :n] = a[:, :n] * k + a[:, -n:] * (1 - k)
    return out


def bark(w, h, warm=1.0):
    """Corteccia col filo in orizzontale, tondeggiante: chiara in alto, scura sotto."""
    b = tex("r3_bark").rotate(90, expand=True).resize((512, 200), Image.LANCZOS)
    a = arr(b)
    a = np.concatenate([a, a[:, ::-1]], 1)[:, :w + 40]
    a = wrap(a, 40)[20:20 + h, :w]
    v = np.linspace(0, 1, h)[:, None, None]
    lum = 0.35 + 1.45 * np.sin(np.pi * np.clip(v * 0.82 + 0.16, 0, 1)) ** 1.1 * (1.05 - 0.5 * v)
    return np.clip(a * lum * np.array([1.30, 1.14, 0.96]) * warm, 0, 1)


def log():
    h = 60
    a = np.ones((h, N * 4, 4), np.float32); a[..., :3] = bark(N * 4, h)
    a[:2, :, :3] *= 0.5; a[-3:, :, :3] *= 0.35
    # ciuffi di muschio in cima, come il bordo d'erba del terreno ma radi
    f = np.asarray(Image.open(os.path.join(RES, "grass_fringe.png")).convert("RGBA")).astype(np.float32) / 255
    out = np.zeros((h + 14, N * 4, 4), np.float32); out[14:] = a
    for x0, w in ((20, 60), (150, 80), (290, 50)):
        for i in range(w):
            e = min(1, i / 14, (w - 1 - i) / 14); col = f[8:, (x0 + i) % 96]
            hh = int(16 * e)
            if hh < 2: continue
            c = col[-hh:]; y0 = 17 - hh
            al = c[:, 3:4]; seg = out[y0:y0 + hh, x0 + i]
            seg[:, :3] = seg[:, :3] * (1 - al) + c[:, :3] * al; seg[:, 3:4] = np.maximum(seg[:, 3:4], al)
    save(out, "o2_log")
    # la testa segata: anelli, un poco di sbieco
    S = 4; w = 30
    im = Image.new("RGBA", (w * S, h * S)); d = ImageDraw.Draw(im)
    d.ellipse([0, 0, w * S - 1, h * S - 1], fill=(74, 50, 34, 255))
    for k in range(9):
        q = 0.88 - k * 0.095; c = (206 - k % 2 * 34, 160 - k % 2 * 34, 104 - k % 2 * 28, 255)
        d.ellipse([w * S / 2 * (1 - q), h * S / 2 * (1 - q), w * S / 2 * (1 + q), h * S / 2 * (1 + q)], fill=c)
    im = im.resize((w, h), Image.LANCZOS); a = np.asarray(im).astype(np.float32) / 255
    a[..., :3] *= np.linspace(1.12, 0.72, h)[:, None, None]
    save(a, "o2_logend")


def board():
    """Passerella vista di fianco: assi affiancate legate con la corda, sopra una trave."""
    w, h = N * 4, 40
    t = arr(tex("r3m_timber").resize((w + 40, 200), Image.LANCZOS)); t = wrap(t, 40)
    out = np.zeros((h, w, 4), np.float32)
    beam = np.clip(t[90:108] * 1.5, 0, 1) * np.linspace(0.75, 0.4, 18)[:, None, None]
    out[20:38, :, :3] = beam; out[20:38, :, 3] = 1
    k = 0
    for x in range(0, w, 24):
        c = 0.9 + 0.25 * rnd.random(); y0 = int(rnd.integers(0, 3))
        p = np.clip(t[20 + k * 7 % 120:20 + k * 7 % 120 + 20 - y0, x:x + 22] * 2.1 * c, 0, 1) * np.linspace(1.15, 0.72, 20 - y0)[:, None, None]
        out[y0:20, x + 1:x + 23, :3] = p[:, :22]; out[y0:20, x + 1:x + 23, 3] = 1
        out[y0:20, x + 1, :3] *= 0.55; out[y0:20, x + 22, :3] *= 0.45; out[18:20, x + 1:x + 23, :3] *= 0.5
        k += 1
    out[36:38, :, :3] *= 0.5
    save(out, "o2_board")


def post():
    w, h = 26, N * 2
    a = np.ones((h, w, 4), np.float32)
    b = arr(tex("r3_bark").resize((120, h + 40), Image.LANCZOS)); b = wrap(b.transpose(1, 0, 2), 40).transpose(1, 0, 2)[:h, 40:40 + w]
    u = np.linspace(0, 1, w)[None, :, None]
    a[..., :3] = np.clip(b * (0.45 + 1.5 * np.sin(np.pi * np.clip(u * 0.85 + 0.1, 0, 1)) * (1.05 - 0.55 * u)) * np.array([1.26, 1.10, 0.93]), 0, 1)
    a[:, :2, :3] *= 0.4; a[:, -2:, :3] *= 0.35
    save(a, "o2_post")


def rock(cw, ch, name, seed):
    """Masso di cw x ch caselle: quasi piatto in cima (ci si cammina), fianchi tondi, luce dall'alto a sinistra, erba in testa."""
    r = np.random.default_rng(seed); S = 2; m = 14                    # margine sopra e ai lati
    W, H = (cw * N + 2 * m), (ch * N + 24)
    n = 56; pts = []
    for i in range(n):                                               # superellisse irregolare, tagliata dal terreno in basso
        t = np.pi * i / (n - 1); c, s = np.cos(np.pi - t), np.sin(t); e = 0.36
        x = np.sign(c) * abs(c) ** e; y = abs(s) ** e
        j = 1 - 0.05 * r.random() * (0.2 + abs(c))
        pts.append((m + cw * N / 2 * (1 + x * j) if abs(x) > 0.02 else W / 2, 24 + ch * N * (1 - y * (1 - 0.018 * r.random()))))
    im = Image.new("L", (W * S, H * S)); ImageDraw.Draw(im).polygon([(x * S, y * S) for x, y in [(pts[0][0], H)] + pts + [(pts[-1][0], H)]], fill=255)
    mask = arr(im.resize((W, H), Image.LANCZOS).filter(ImageFilter.GaussianBlur(0.6)).convert("RGB"))[..., 0]
    soft = arr(Image.fromarray((mask * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(16)).convert("RGB"))[..., 0]
    gy, gx = np.gradient(soft); lum = np.clip(0.95 + 16 * (gy * 0.9 + gx * 0.75), 0.42, 1.5)
    t = tex("r3_rock"); t = arr(t)[(seed * 37) % 100:, (seed * 53) % 100:]; t = np.tile(t, (2, 2, 1))[:H, :W]
    a = np.zeros((H, W, 4), np.float32)
    a[..., :3] = np.clip(t * 1.5 * np.array([1.0, 0.98, 0.94]) * lum[..., None], 0, 1); a[..., 3] = mask
    edge = np.clip((mask - 0.5) * 2, 0, 1) * (soft < 0.62); a[..., :3] *= (1 - 0.35 * edge)[..., None]
    # erba in cima: la stessa fascia della casella del prato, sfrangiata
    g = np.asarray(Image.open(os.path.join(RES, "tile_grass.png")).convert("RGB")).astype(np.float32) / 255
    f = np.asarray(Image.open(os.path.join(RES, "grass_fringe.png")).convert("RGBA")).astype(np.float32) / 255
    for x in range(W):
        col = np.nonzero(mask[:, x] > 0.5)[0]
        if len(col) == 0: continue
        y0 = col[0]
        if y0 > 24 + 30: continue
        k = 1 - (y0 - 24) / 34
        d = int(max(0, (13 + 6 * np.sin(x * 0.13 + seed) + 5 * r.random()) * min(1, k)))
        for j in range(d):
            if y0 + j < H: a[y0 + j, x, :3] = g[j + 2, x % 96] * (1 - 0.25 * j / max(1, d))
        c = f[:, x % 96]; hh = int(20 * min(1, max(0, k)))
        for j in range(hh):
            y = y0 - j
            if 0 <= y: s = c[-1 - j]; al = s[3]; a[y, x, :3] = a[y, x, :3] * (1 - al) + s[:3] * al if a[y, x, 3] > 0 else s[:3]; a[y, x, 3] = max(a[y, x, 3], al)
    save(a, name)


def raft():
    w, h = int(3.6 * N), 66
    a = np.zeros((h, w, 4), np.float32); b = bark(384, 44)[:, :w]
    a[14:58, 10:w - 10, :3] = b[:, 10:w - 10]; a[14:58, 10:w - 10, 3] = 1
    a[14:16, 10:w - 10, :3] *= 0.5; a[55:58, 10:w - 10, :3] *= 0.4
    im = Image.fromarray((a * 255).astype(np.uint8), "RGBA")
    e = Image.open(os.path.join(RES, "o2_logend.png")).resize((22, 44), Image.LANCZOS)
    im.alpha_composite(e, (0, 14)); im.alpha_composite(e, (w - 22, 14))
    rope = Image.open(os.path.join(RES, "fx_rope.png")).resize((12, 48), Image.LANCZOS)
    for x in (62, 72, w - 84, w - 74): im.alpha_composite(rope, (x, 12))
    im.save(os.path.join(RES, "o2_raft.png"))


def cliff():
    t = arr(tex("r3_rock")); s = arr(tex("r3w_rock").resize((512, 512)))
    a = np.ones((512, 512, 4), np.float32); a[..., :3] = np.clip((t * 0.75 + s * 0.35) * 1.25 * np.array([1.0, 0.98, 0.93]), 0, 1)
    save(a, "o2_cliff")


def crown(cw, ch, name, seed, n):
    """Chioma di quercia larga cw e alta ch caselle: ciuffi di foglie vere uno sull'altro, dal fondo scuro alle cime in luce (da alto a sinistra)."""
    r = np.random.default_rng(seed); W, H = int(cw * N), int(ch * N)
    leaf = Image.open(os.path.join(RES, "r3j_crown.png")).convert("RGBA")
    im = Image.new("RGBA", (W, H)); items = []
    lobes = [(0.5, 0.42, 0.34, 0.36), (0.22, 0.52, 0.20, 0.32), (0.78, 0.52, 0.20, 0.32), (0.36, 0.34, 0.2, 0.26), (0.64, 0.34, 0.2, 0.26), (0.5, 0.66, 0.30, 0.22)]
    for lx, ly, rx, ry in lobes:
        for _ in range(n):
            a, q = r.random() * 6.283, r.random() ** 0.5
            x, y = np.cos(a) * q, np.sin(a) * q
            lum = np.clip(0.62 - 0.42 * y - 0.18 * x + 0.12 * (r.random() - 0.5), 0.2, 1.05) * (0.86 if ly > 0.6 else 1)
            items.append((q * 0.6 - lum + r.random() * 0.25, (lx + x * rx) * W, (ly + y * ry) * H, lum))
    items.sort(key=lambda t: t[3])
    for _, x, y, lum in items:
        s = int(N * (0.42 + 0.22 * r.random())); c = leaf.resize((s, s), Image.LANCZOS).rotate(float(r.random() * 360), resample=Image.BICUBIC)
        a = np.asarray(c).astype(np.float32); a[..., :3] = np.clip(a[..., :3] * (0.34 + 0.86 * lum) * np.array([1.0, 1.0, 0.78]), 0, 255)
        c = Image.fromarray(a.astype(np.uint8), "RGBA")
        px, py = int(np.clip(x - s / 2, 0, W - s)), int(np.clip(y - s / 2, 0, H - s)); im.alpha_composite(c, (px, py))
    im.save(os.path.join(RES, name + ".png")); print("scritto", name, W, H)


def trunk():
    """Fusto che si allarga alle radici, alto quattro caselle (chi lo disegna lo allunga verso l'alto)."""
    w, h = 110, N * 4
    b = arr(tex("r3_bark").resize((180, 384), Image.LANCZOS))[:, 30:30 + w]
    a = np.zeros((h, w, 4), np.float32)
    for y in range(h):
        d = (h - y) / N; half = 19 + 4 * (1 - y / h) * 0 + 5 * y / h + 24 * np.exp(-d * 2.6)
        u = (np.arange(w) - w / 2 + 0.5) / half; m = np.clip((1 - np.abs(u)) * half + 0.5, 0, 1)
        lum = np.clip(1.35 - 0.75 * (u + 0.25) ** 2 - 0.45 * np.clip(u, 0, 1), 0.3, 1.5)
        a[y, :, :3] = np.clip(b[y] * lum[:, None] * np.array([1.30, 1.10, 0.92]), 0, 1); a[y, :, 3] = m
    save(a, "o2_trunk")


def bits():
    c = Image.open(os.path.join(RES, "crate2d.png")).convert("RGBA"); s = Image.open(os.path.join(RES, "crate2d_steel.png")).convert("RGBA")
    for k, (im, box) in enumerate(((c, (8, 22, 72, 42)), (c, (14, 56, 78, 76)), (s, (0, 0, 64, 18)))):
        o = Image.new("RGBA", (64, box[3] - box[1]), (50, 32, 18, 255)); o.paste(im.crop(box).crop((0, 0, 64, box[3] - box[1])), (0, 0))
        d = ImageDraw.Draw(o); d.rectangle([0, 0, 63, o.height - 1], outline=(52, 34, 20, 255), width=2); o.save(os.path.join(RES, "crate_bit_%d.png" % k))


if __name__ == "__main__":
    crown(5.6, 3.4, "o2_crown_a", 4, 60); crown(4.4, 3.0, "o2_crown_b", 9, 48); trunk(); bits()
    log(); board(); post()
    rock(2, 1, "o2_rock_a", 3); rock(2, 2, "o2_rock_b", 5); rock(3, 2, "o2_rock_c", 8); rock(3, 3, "o2_rock_d", 13)
    raft(); cliff()
