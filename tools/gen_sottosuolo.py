#!/usr/bin/env python3
"""Il sottosuolo dei livelli 2D, una serie per stagione (autunno, estate, inverno, primavera, fuoco): fondo lontano della caverna, radici degli alberi davanti al fondo, massa di terra e sassi, bordi di pavimento,
soffitto e pareti, radice-ponte, funghi, stalattiti, ragnatela, raggio di luce. 96 pixel per casella (64 i fondi).

Uso:  python3 tools/gen_sottosuolo.py
"""
import os

import cv2
import numpy as np

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 96


def tex(name):
    a = cv2.imread(os.path.join(RES, name + ".png"), cv2.IMREAD_UNCHANGED).astype(np.float32) / 255
    return a[..., [2, 1, 0, 3]] if a.shape[2] == 4 else a[..., ::-1]
def save(a, name):
    name += SUF; flat = name.startswith(("u2_far", "u2_mass"))      # i due grandi e pieni in jpg
    a = (np.clip(a, 0, 1) * 255 + 0.5).astype(np.uint8)
    a = a[..., [2, 1, 0, 3]] if a.shape[2] == 4 else a[..., ::-1]
    cv2.imwrite(os.path.join(RES, name + (".jpg" if flat else ".png")), a, [cv2.IMWRITE_JPEG_QUALITY, 90] if flat else [cv2.IMWRITE_PNG_COMPRESSION, 9]); print("scritto", name, a.shape[1], a.shape[0])
def rgb(r, g, b): return np.array([r, g, b], np.float32) / 255
def blur(a, s): return cv2.GaussianBlur(a, (0, 0), s)
def blurw(a, s):
    """Sfocatura che si ripete in orizzontale."""
    n = int(4 * s) + 2; return cv2.GaussianBlur(np.concatenate([a[:, -n:], a, a[:, :n]], 1), (0, 0), s)[:, n:-n]
def noise(w, h, cells, seed, octaves=4, wrapx=True, wrapy=False):
    r = np.random.default_rng(seed); out = np.zeros((h, w), np.float32); amp = 1; tot = 0
    for o in range(octaves):
        cx = max(1, int(round(cells * 2 ** o))); cy = max(1, int(round(cells * 2 ** o * h / w)))
        g = r.random((cy + 3, cx + 3)).astype(np.float32)
        if wrapx: g[:, cx:] = g[:, :3]
        if wrapy: g[cy:] = g[:3]
        x = np.arange(w) * cx / w; y = np.arange(h) * cy / h; mx, my = np.meshgrid(x + 1, y + 1)
        if wrapx: pass
        g2 = np.pad(g, 1, mode="wrap"); out += amp * cv2.remap(g2, (mx).astype(np.float32), (my).astype(np.float32), cv2.INTER_CUBIC, borderMode=cv2.BORDER_WRAP); tot += amp; amp *= 0.5
    out /= tot; return np.clip((out - 0.5) * 1.6 + 0.5, 0, 1)
def tile(t, w, h, ox=0, oy=0): return np.tile(t, ((h + oy) // t.shape[0] + 1, (w + ox) // t.shape[1] + 1, 1))[oy:oy + h, ox:ox + w]
def over(dst, col, al):
    """col con copertura al sopra dst (rgba non premoltiplicato)."""
    al = al[..., None] if al.ndim == 2 else al; a0 = dst[..., 3:4]; a1 = al + a0 * (1 - al)
    dst[..., :3] = np.where(a1 > 1e-4, (col * al + dst[..., :3] * a0 * (1 - al)) / np.maximum(a1, 1e-4), dst[..., :3]); dst[..., 3:4] = a1
def relief(mask, r, k=1.0):
    """Luce dall'alto a sinistra su una sagoma gonfia."""
    s = blur(mask, r) + 0.6 * blur(mask, r / 3); gy, gx = np.gradient(s); return np.clip(0.86 + k * r * 0.95 * (gy * 0.95 + gx * 0.6), 0.32, 1.75)


ROCK = tex("r3m_rock"); BARK = tex("r3_bark")
LEAF = [tex("fx_leaf_%d" % i) for i in range(3)]
# stagione: {coda del nome, terra, pendio, tinta della roccia, tinta delle radici, muschio scuro e chiaro, foglie?, nebbia alta e bassa, lucine, tinta del fondo, brina?}
SEASONS = [
    dict(suf="", dirt="au_dirt", slope="slope_au", rock=(1, 1, 1), root=(1, 1, 1), moss=((92, 98, 34), (186, 176, 70)), leaf=True, haze=((120, 150, 152), (170, 140, 96)), glow=(255, 178, 74), far=(104, 82, 62), frost=0),
    dict(suf="_su", dirt="tile_dirt", slope="slope_su", rock=(0.98, 1.0, 0.94), root=(0.95, 1.0, 0.9), moss=((44, 92, 26), (132, 190, 60)), leaf=False, haze=((116, 160, 158), (140, 156, 104)), glow=(190, 240, 120), far=(92, 88, 66), frost=0),
    dict(suf="_wi", dirt="ar_dirt", slope="slope_ar", rock=(0.86, 1.02, 1.28), root=(0.78, 0.92, 1.12), moss=((150, 184, 214), (246, 252, 255)), leaf=False, haze=((112, 160, 206), (150, 186, 220)), glow=(170, 225, 255), far=(82, 100, 128), frost=1),
    dict(suf="_sp", dirt="sp_dirt", slope="slope_sp", rock=(1.0, 0.98, 0.98), root=(1, 0.98, 0.92), moss=((58, 112, 36), (150, 206, 84)), leaf="petal", haze=((140, 152, 176), (176, 150, 140)), glow=(255, 190, 214), far=(100, 82, 76), frost=0),
    dict(suf="_fr", dirt="au_dirt", dark=0.5, slope="slope_fr", rock=(0.62, 0.50, 0.48), root=(0.45, 0.38, 0.36), moss=((70, 34, 22), (190, 84, 30)), leaf=False, haze=((110, 52, 40), (255, 128, 44)), glow=(255, 130, 40), far=(66, 44, 40), frost=0),
]
S0 = None; SUF = ""; DIRT = None
def season(k):
    global S0, SUF, DIRT, LEAF; S0 = SEASONS[k]; SUF = S0["suf"]; DIRT = tex(S0["dirt"])[..., :3] * S0.get("dark", 1)
def c3(t): return rgb(*t)
def rk(*c): return rgb(*c) * np.array(S0["rock"], np.float32)


def paste(dst, spr, x, y, w, ang=0, alpha=1.0, flip=False, dark=1.0, wrap=False):
    k = w / spr.shape[1]; c, s = np.cos(ang), np.sin(ang); cx, cy = spr.shape[1] / 2, spr.shape[0] / 2; f = -1 if flip else 1
    M = np.array([[k * c * f, -k * s, 0], [k * s * f, k * c, 0]], np.float32); M[0, 2] = x - M[0, 0] * cx - M[0, 1] * cy; M[1, 2] = y - M[1, 0] * cx - M[1, 1] * cy
    p = spr.copy(); p[..., :3] *= p[..., 3:4]; H, W = dst.shape[:2]
    if k < 0.6: p = blur(p, 0.35 / k)
    for dx in ((-W, 0, W) if wrap else (0,)):
        m = M.copy(); m[0, 2] += dx; q = cv2.warpAffine(p, m, (W, H), flags=cv2.INTER_LINEAR); al = q[..., 3:4]
        if al.max() > 0.01: over(dst, np.where(al > 1e-3, q[..., :3] / np.maximum(al, 1e-3), 0) * dark, al[..., 0] * alpha)


def root(dst, pts, r0, r1, seed, light=1.0, warm=(1.30, 1.06, 0.82), wrap=True, moss=0.0):
    """Radice nodosa lungo i punti pts: fibre che corrono nel suo verso, tonda, con nodi e strozzature."""
    r = np.random.default_rng(seed); p = np.array(pts, np.float32); H, W = dst.shape[:2]; warm = np.array(warm) * np.array(S0["root"]); mc = c3(S0["moss"][1]) * 0.72
    if S0["frost"]: moss = max(moss, 0.75)
    t = np.linspace(0, len(p) - 1, 60 * (len(p) - 1)); i = np.clip(t.astype(int), 0, len(p) - 2); f = (t - i)[:, None]
    g = lambda q: p[np.clip(q, 0, len(p) - 1)]
    c = 0.5 * ((2 * g(i)) + (g(i + 1) - g(i - 1)) * f + (2 * g(i - 1) - 5 * g(i) + 4 * g(i + 1) - g(i + 2)) * f ** 2 + (3 * g(i) - g(i - 1) - 3 * g(i + 1) + g(i + 2)) * f ** 3)
    d = np.r_[0, np.cumsum(np.hypot(*np.diff(c, axis=0).T))]; L = d[-1]; s = np.arange(0, L, 1.0); x = np.interp(s, d, c[:, 0]); y = np.interp(s, d, c[:, 1])
    tx = np.gradient(x); ty = np.gradient(y); l = np.hypot(tx, ty) + 1e-6; tx /= l; ty /= l; u = s / L
    rad = (r0 + (r1 - r0) * u ** 0.8) * (1 + 0.10 * np.sin(s * 0.045 + r.random() * 6) + 0.07 * np.sin(s * 0.11 + r.random() * 6))
    fib = blur(r.random((1, 512)).astype(np.float32), 2.0)[0]; fib = (fib - fib.min()) / (fib.max() - fib.min()); kn = [(r.random() * L, r.uniform(-0.5, 0.5)) for _ in range(int(L / 140))]
    for k in range(0, len(s)):
        R = rad[k]; n = int(R) + 2; ix, iy = int(x[k]), int(y[k])
        if iy + n < 0 or iy - n >= H: continue
        yy, xx = np.mgrid[-n:n + 1, -n:n + 1].astype(np.float32); xx -= x[k] - ix; yy -= y[k] - iy
        v = (xx * -ty[k] + yy * tx[k]) / R; w = (xx * tx[k] + yy * ty[k]); a = np.clip((1 - np.abs(v)) * R + 0.5, 0, 1) * np.clip(1.6 - np.abs(w), 0, 1)
        z = np.sqrt(np.clip(1 - v * v, 0, 1)); nx, ny = -ty[k] * v, tx[k] * v; lum = 0.30 + 0.62 * z + 0.55 * np.clip(-ny * 0.85 - nx * 0.5, -0.5, 1)
        q = ((np.arcsin(np.clip(v, -1, 1)) / np.pi + 0.5) * 150 + 14 * np.sin(s[k] * 0.02 + seed) + s[k] * 0.05).astype(int) % 512; fb = fib[q]
        for ks, kv in kn: fb = fb * (1 - 0.75 * np.exp(-((s[k] - ks) / (0.6 * R)) ** 2 - ((v - kv) / 0.28) ** 2))
        col = (np.array([0.42, 0.29, 0.19]) * np.array(warm))[None, None] * ((0.45 + 0.95 * fb) * lum * light)[..., None]
        if moss > 0: m = np.clip(-ny * 1.6 - 0.15, 0, 1) * moss * (0.4 + 0.6 * fb); col = col * (1 - m[..., None]) + mc * (0.5 + 0.7 * fb)[..., None] * m[..., None] * light
        col *= (1 - 0.6 * np.clip((np.abs(v) - 0.86) / 0.14, 0, 1))[..., None]
        xs = np.arange(ix - n, ix + n + 1); ys = np.arange(iy - n, iy + n + 1); ok = (ys >= 0) & (ys < H)
        if wrap: xs = xs % W; okx = np.ones_like(xs, bool)
        else: okx = (xs >= 0) & (xs < W)
        if not ok.any() or not okx.any(): continue
        ii = np.ix_(ys[ok], xs[okx]); sub = dst[ii]; over(sub, col[np.ix_(ok, okx)].astype(np.float32), a[np.ix_(ok, okx)]); dst[ii] = sub


# ---------------------------------------------------------------- fondi

BW, BH = 2048, 768


def spikes(r, n, top, lo, hi, wlo, whi, amp):
    """Sagoma di stalattiti (top) o stalagmiti che si ripete in orizzontale: la quota del bordo per ogni colonna."""
    x = np.arange(BW, dtype=np.float32); e = amp * noise(BW, 8, 5, int(r.integers(1e6)))[0]
    for _ in range(n):
        cx, l, w = r.uniform(0, BW), r.uniform(lo, hi), r.uniform(wlo, whi); d = np.minimum(np.abs(x - cx), BW - np.abs(x - cx)); e = np.maximum(e, l * np.clip(1 - d / w, 0, 1) ** 1.6 + amp * 0.3)
    return e


def far():
    y = np.linspace(0, 1, BH, dtype=np.float32)[:, None]; x = np.arange(BW, dtype=np.float32)[None] / BW
    haze = 0.30 + 0.70 * np.exp(-((y - 0.56) / 0.27) ** 2) * (0.70 + 0.30 * np.cos(2 * np.pi * (x * 2 + 0.1)) * np.cos(2 * np.pi * x))
    img = haze[..., None] * (c3(S0["haze"][0]) * (1 - y[..., None]) + c3(S0["haze"][1]) * y[..., None]) * 0.95
    n = noise(BW, BH, 5, 3, 5)[..., None]; img = img * (0.80 + 0.4 * n); img = np.broadcast_to(img, (BH, BW, 3)).copy()
    r = np.random.default_rng(21); yy = np.arange(BH, dtype=np.float32)[:, None]; rock = cv2.resize(tile(ROCK, 1024, 512), (1024, 512)); rock = tile(rock, BW, BH); rock = rock / rock.mean()
    for i, (mixk, sc) in enumerate(((0.74, 0.55), (0.50, 0.8), (0.24, 1.15))):
        t = spikes(r, 26, True, 60 * sc, 330 * sc, 14 * sc, 46 * sc, 70 * sc + 30 * i); b = spikes(r, 16, False, 30 * sc, 190 * sc, 22 * sc, 70 * sc, 90 * sc + 34 * i)
        edge = 7 * (noise(BW, BH, 60, 40 + i, 3) - 0.5); m = np.maximum(np.clip(t[None] + edge - yy, 0, 1), np.clip(yy - (BH - b[None]) + edge, 0, 1))
        for _ in range((5, 4, 3)[i]):                      # colonne a clessidra, dal soffitto al pavimento
            cx, w = r.uniform(0, BW), r.uniform(26, 60) * sc; d = np.minimum(np.abs(np.arange(BW)[None] - cx), BW - np.abs(np.arange(BW)[None] - cx)); q = np.abs(yy / BH - 0.52) * 2
            m = np.maximum(m, np.clip(w * (0.75 + 1.9 * q ** 3) + 2.4 * edge * sc - d, 0, 1))
        m = m.astype(np.float32); lum = relief(m, 13 * sc, 1.1)[..., None]; hz = np.clip(haze, 0, 1)[..., None] * (c3(S0["haze"][0]) * 0.6 + c3(S0["haze"][1]) * 0.4)
        col = rock * c3(S0["far"]) * lum * (0.75 + 0.5 * noise(BW, BH, 9, 60 + i, 3)[..., None]); col = col * (1 - mixk) + hz * mixk * 0.92
        sm = blurw(m, (2.4, 1.4, 0.7)[i])[..., None]; img = img * (1 - sm) + col * sm
        for _ in range((10, 9, 7)[i]):                     # funghi lontani: puntini con l'alone
            cx, cy = r.uniform(0, BW), BH - np.interp(0, [0], [0]) - r.uniform(40, 210) * sc; c = c3(S0["glow"]); q = r.uniform(3, 6) * sc
            dx = np.minimum(np.abs(np.arange(BW)[None] - cx), BW - np.abs(np.arange(BW)[None] - cx)); dd = dx ** 2 + (yy - cy) ** 2
            img += (0.20 * np.exp(-dd / (2 * (q * 7) ** 2)) + 0.5 * np.exp(-dd / (2 * q ** 2)))[..., None] * c * (1 - 0.5 * mixk)
    for cx, w, sl, a in ((300, 90, 0.35, 0.20), (980, 130, 0.30, 0.16), (1560, 70, 0.38, 0.20)):      # luce che filtra dalle fessure
        d = (np.arange(BW)[None] - cx - sl * yy + BW / 2) % BW - BW / 2; img += (a * np.exp(-(d / (w * (0.5 + yy / BH))) ** 2) * (1 - yy / BH) ** 0.7)[..., None] * (rgb(255, 226, 170) if not S0["frost"] else rgb(200, 226, 255))
    img *= 0.62 * (0.72 + 0.28 * np.clip(1.25 - np.abs(y - 0.55) * 1.5, 0, 1))[..., None]
    save(img, "u2_far")


def near():
    a = np.zeros((BH, BW, 4), np.float32); r = np.random.default_rng(8)
    for k, cx in enumerate((130, 420, 760, 1120, 1390, 1790)):            # ogni albero di sopra manda giù un ciuffo di radici
        for j in range(int(r.integers(3, 6))):
            big = j == 0; x = cx + r.uniform(-90, 90); y = -40; pts = [(x, y)]; n = 6 if big else 5; dirx = r.uniform(-28, 28); drop = r.uniform(80, 128) if big else r.uniform(36, 84)
            for i in range(n): dirx = dirx * 0.7 + r.uniform(-46, 46); x += dirx; y += drop * r.uniform(0.8, 1.15); pts.append((x, y))
            r0 = r.uniform(24, 34) if big else r.uniform(9, 18); root(a, pts, r0, 2.0, 100 + 10 * k + j, 0.60, (1.15, 1.0, 0.86))
            for q in range(3 if big else 1):
                i = int(r.integers(1, n)); bx, by = pts[i]; sd = r.choice([-1, 1]); root(a, [(bx, by), (bx + sd * 30, by + 26), (bx + sd * r.uniform(50, 90), by + r.uniform(60, 120)), (bx + sd * r.uniform(50, 120), by + r.uniform(120, 190))], r0 * 0.42, 1.2, 300 + 10 * k + j + q, 0.56, (1.15, 1.0, 0.86))
    a[..., :3] = a[..., :3] * 0.62 + rgb(74, 76, 70) * 0.16; a = blur(a, 1.1); save(a, "u2_roots")        # stanno dietro: più spente e un filo sfocate, non si scambiano per i ponti


# ---------------------------------------------------------------- terreno

def mass():
    """Terra scura con sassi e radichette, otto caselle per otto, che si ripete in ogni verso."""
    S = 8 * N; a = np.ones((S, S, 4), np.float32); v = noise(S, S, 4, 5, 4, True, True)[..., None]; a[..., :3] = tile(DIRT, S, S) * (0.52 + 0.40 * v) * np.array([0.98, 0.94, 0.92])
    r = np.random.default_rng(4); rock = tile(ROCK, S, S); rock = rock / rock.mean()
    for i in range(52):
        cx, cy, w = r.uniform(0, S), r.uniform(0, S), r.uniform(12, 46) * (1 if i % 4 else 1.4); h = w * r.uniform(0.55, 0.85); n = 11; an = np.linspace(0, 2 * np.pi, n, endpoint=False) + r.uniform(0, 1); q = r.uniform(0.8, 1.12, n); rot = r.uniform(-0.5, 0.5)
        px, py = w * np.cos(an) * q, h * np.sin(an) * q; pts = np.stack([px * np.cos(rot) - py * np.sin(rot), px * np.sin(rot) + py * np.cos(rot)], 1); c = rk(*[(128, 112, 96), (108, 100, 94), (138, 112, 84)][i % 3]) * r.uniform(0.50, 0.80)
        for dx in (-S, 0, S):
            for dy in (-S, 0, S):
                x, y = cx + dx, cy + dy
                if x < -80 or x > S + 80 or y < -80 or y > S + 80: continue
                m = np.zeros((S, S), np.uint8); cv2.fillPoly(m, [((pts + [x, y]) * 16).astype(np.int32)], 255, cv2.LINE_AA, 4); m = blur(m.astype(np.float32) / 255, 1.6); m = np.clip((m - 0.35) * 3.2, 0, 1)
                sh = np.clip(blur(m, 6) * 1.2, 0, 1); a[..., :3] *= (1 - 0.42 * np.roll(sh, 4, 0) * (1 - m))[..., None]; a[..., :3] = a[..., :3] * (1 - m[..., None]) + rock * c * relief(m, w * 0.28, 1.0)[..., None] * m[..., None]
    for i in range(9): x, y = r.uniform(0, S), r.uniform(60, S - 120); root(a, [(x, y), (x + 50, y + r.uniform(-30, 30)), (x + 110, y + r.uniform(-40, 50)), (x + 190, y + r.uniform(-50, 60))], r.uniform(3, 6), 1.0, 50 + i, 0.85)
    save(a[..., :3] * 0.72, "u2_mass")


def leaves(a, r, n, y0, y1, w0=20, w1=34, x0=None, x1=None, wrap=True):
    for _ in range(n if S0["leaf"] is True else 0):
        x = r.uniform(0, a.shape[1]) if x0 is None else r.uniform(x0, x1); paste(a, LEAF[int(r.integers(3))], x, r.uniform(y0, y1), r.uniform(w0, w1), r.uniform(-3, 3), 1, r.random() < 0.5, r.uniform(0.62, 0.95), wrap)


def floor():
    """Bordo del pavimento: 40 pixel sopra la quota di calpestio, una casella sotto che sfuma nella terra."""
    W, UP, H = 8 * N, 40, 40 + N; a = np.zeros((H, W, 4), np.float32); r = np.random.default_rng(6); yy = np.arange(H, dtype=np.float32)[:, None] - UP
    rock = tile(ROCK, W, H, 60, 30); rock = rock / rock.mean(); edge = 5 * (noise(W, 4, 14, 2, 3)[0] - 0.5); body = np.clip(yy - edge + 1, 0, 1) * np.clip((78 + 26 * (noise(W, 4, 18, 9, 3)[0] - 0.5) - yy) / 26, 0, 1)
    x = -20.0; cob = np.zeros((H, W), np.float32); tone = np.ones((H, W), np.float32)                  # una fila di sassi incastrati, piatti in cima
    while x < W - 10:
        w = min(r.uniform(44, 92), W + 0 - x if W - x < 120 else 999); h = r.uniform(34, 62); m = np.zeros((H, W), np.uint8); n = 9; an = np.linspace(0, np.pi, n)
        p = [(x + 2, UP + 1 + r.uniform(0, 4)), (x + w / 2, UP + r.uniform(-3, 1)), (x + w - 2, UP + 1 + r.uniform(0, 4))] + [(x + w / 2 + w / 2 * np.cos(t) * r.uniform(0.86, 1), UP + 8 + h * np.sin(t) ** 0.7 * r.uniform(0.88, 1.05)) for t in an]
        for dx in (0, W): cv2.fillPoly(m, [((np.array(p) + [dx, 0]) * 16).astype(np.int32)], 255, cv2.LINE_AA, 4)
        m = np.clip((blur(m.astype(np.float32) / 255, 2.2) - 0.4) * 3, 0, 1); tone = tone * (1 - m) + m * r.uniform(0.78, 1.14); cob = np.maximum(cob, m); x += w - 3
    over(a, tile(DIRT, W, H, 0, 96 - UP % 96) * 0.62, body); cob = np.roll(cob, 0, 1); over(a, rock * rk(150, 128, 106) * (relief(cob, 9, 1.25) * tone * np.clip(1.12 - np.maximum(yy, 0) / 120, 0.4, 1.2))[..., None], cob)
    mo = np.clip((9 + 15 * noise(W, 4, 12, 31, 4)[0] - yy) / 5, 0, 1) * np.clip(yy - edge + 5, 0, 1); g = noise(W, H, 110, 12, 2)[..., None]                       # muschio
    over(a, (c3(S0["moss"][0]) * (1 - g) + c3(S0["moss"][1]) * g) * np.clip(1.18 - (yy[..., None] + 4) / 34, 0.35, 1.2), mo)
    for i in range(230):                                                # ciuffetti di muschio
        cx = r.uniform(0, W); h = r.uniform(5, 15); q0 = r.random(); c = c3(S0["moss"][0]) * 1.15 * (1 - q0) + c3(S0["moss"][1]) * q0
        for dx in (-W, 0, W):
            m = np.zeros((H, W), np.uint8); q = np.array([(cx + dx - 1.6, UP + 3), (cx + dx + 1.6, UP + 3), (cx + dx + r.uniform(-5, 5), UP - h)]); 
            if -20 < cx + dx < W + 20: cv2.fillPoly(m, [(q * 16).astype(np.int32)], 255, cv2.LINE_AA, 4); over(a, np.broadcast_to(c, a[..., :3].shape), m.astype(np.float32) / 255 * 0.95)
    leaves(a, r, 26, UP - 5, UP + 3); 
    if S0["leaf"] == "petal":                                          # fiorellini nel muschio
        for i in range(30):
            cx, cy = r.uniform(10, W - 10), UP - r.uniform(2, 9); c = [rgb(255, 176, 206), rgb(255, 240, 200), rgb(214, 180, 255)][i % 3]; m = np.zeros((H, W), np.uint8)
            for k in range(5): cv2.circle(m, (int((cx + 4.2 * np.cos(k * 1.257)) * 16), int((cy + 4.2 * np.sin(k * 1.257)) * 16)), 52, 255, -1, cv2.LINE_AA, 4)
            over(a, np.broadcast_to(c, a[..., :3].shape), m.astype(np.float32) / 255); m[:] = 0; cv2.circle(m, (int(cx * 16), int(cy * 16)), 34, 255, -1, cv2.LINE_AA, 4); over(a, np.broadcast_to(rgb(250, 196, 60), a[..., :3].shape), m.astype(np.float32) / 255)
    save(a, "u2_floor")


def ceiling():
    """Bordo del soffitto: 48 pixel dentro la terra, poi 84 che pendono sotto (radichette e sassi)."""
    W, IN, DN = 8 * N, 70, 84; H = IN + DN; a = np.zeros((H, W, 4), np.float32); r = np.random.default_rng(16); yy = np.arange(H, dtype=np.float32)[:, None] - IN
    e = 16 * (noise(W, 4, 10, 3, 4)[0] - 0.35)
    for i in range(36): x = r.uniform(0, W); l = r.uniform(24, 80); root(a, [(x, IN - 14), (x + r.uniform(-7, 7), IN + l * 0.35), (x + r.uniform(-14, 14), IN + l * 0.7), (x + r.uniform(-18, 18), IN + l)], r.uniform(2.2, 5.5), 0.8, 700 + i, 0.72)
    rock = tile(ROCK, W, H, 200, 10); rock = rock / rock.mean(); m = np.clip(e - yy, 0, 1) * np.clip((yy + IN) / 34, 0, 1); lum = np.clip(0.50 + 0.030 * (e - yy), 0.42, 1.0)
    over(a, tile(DIRT, W, H, 40, 20) * 0.72 * lum[..., None], m)
    for i in range(22):
        x, w = r.uniform(0, W), r.uniform(14, 36); q = np.zeros((H, W), np.uint8); an = np.linspace(0, 2 * np.pi, 9, endpoint=False); s = r.uniform(0.8, 1.1, 9)
        for dx in (-W, 0, W): cv2.fillPoly(q, [(np.stack([x + dx + w * np.cos(an) * s, IN + np.interp(x, np.arange(W), e) - w * 0.35 + 0.6 * w * np.sin(an) * s], 1) * 16).astype(np.int32)], 255, cv2.LINE_AA, 4)
        q = np.clip((blur(q.astype(np.float32) / 255, 2) - 0.4) * 3, 0, 1); over(a, rock * rk(118, 102, 88) * (relief(q, 8, 1.0) * 0.78)[..., None], q)
    save(a, "u2_ceil")


def wall():
    """Bordo di una parete che guarda a sinistra: 22 pixel che sporgono, 74 che sfumano dentro; otto caselle in altezza."""
    OUT, W, H = 22, N, 8 * N; a = np.zeros((W, H, 4), np.float32); r = np.random.default_rng(26); yy = np.arange(W, dtype=np.float32)[:, None] - OUT      # costruito coricato, poi girato
    e = 20 * (noise(H, 4, 12, 3, 4)[0] - 0.6); rock = tile(ROCK, H, W, 90, 80); rock = rock / rock.mean(); m = np.clip(yy - e, 0, 1) * np.clip((66 + 20 * (noise(H, 4, 16, 8, 2)[0] - 0.5) - yy) / 28, 0, 1)
    over(a, tile(DIRT, H, W, 10, 0) * np.clip(1.02 - (yy - e) / 110, 0.4, 1)[..., None] * 0.86, m); x = 0.0
    while x < H:
        w = r.uniform(34, 80); h = r.uniform(26, 48); q = np.zeros((W, H), np.uint8); an = np.linspace(0, 2 * np.pi, 11, endpoint=False); s = r.uniform(0.82, 1.06, 11); c = OUT + h * 0.42 + r.uniform(-6, 6)
        for dx in (-H, 0, H): cv2.fillPoly(q, [(np.stack([x + dx + w * 0.52 * np.cos(an) * s, c + h * 0.62 * np.sin(an) * s], 1) * 16).astype(np.int32)], 255, cv2.LINE_AA, 4)
        q = np.clip((blur(q.astype(np.float32) / 255, 2.4) - 0.4) * 3, 0, 1); s0 = blur(q, 9) + 0.6 * blur(q, 3); gy, gx = np.gradient(s0); lum = np.clip(0.80 + 9 * (gy * 0.7 + gx * 0.8), 0.3, 1.6)
        over(a, rock * rk(140, 120, 100) * (lum * r.uniform(0.8, 1.05))[..., None], q); x += w * r.uniform(0.8, 1.25)
    save(a.transpose(1, 0, 2), "u2_wall")


# ---------------------------------------------------------------- cose

def bridge():
    """Radice-ponte lunga cinque caselle: si cammina sulla sua schiena (24 pixel sotto il bordo alto dell'immagine)."""
    W, H, T = 6 * N, 150, 62; a = np.zeros((H, W, 4), np.float32); r = np.random.default_rng(2)
    for i, (x, l) in enumerate(((150, 60), (250, 82), (330, 52), (420, 74))): root(a, [(x, T + 24), (x + r.uniform(-8, 8), T + 24 + l * 0.5), (x + r.uniform(-16, 16), T + 24 + l)], 5, 0.8, 900 + i, 0.7, wrap=False)
    root(a, [(-6, 4), (26, T + 14), (90, T + 26), (200, T + 20), (330, T + 27), (460, T + 20), (546, T + 16), (582, 8)], 21, 17, 33, 1.05, wrap=False, moss=0.9)
    root(a, [(40, T + 40), (140, T + 24), (240, T + 40), (350, T + 26), (450, T + 38), (540, T + 26)], 9, 7, 34, 0.95, wrap=False)
    leaves(a, r, 9, T - 2, T + 4, 20, 32, 80, W - 80, False); save(a, "u2_bridge")


def shroom(a, x, y, w, h, stem, cap, spots, r, glow=0.0, lean=0.0):
    """Fungo col piede in (x, y): cappello largo w e alto h, gambo alto stem."""
    H, W = a.shape[:2]; yy, xx = np.mgrid[0:H, 0:W].astype(np.float32); cy = y - stem; cx = x + lean * stem
    t = np.clip((y - yy) / stem, 0, 1); sw = w * (0.15 + 0.07 * (1 - t) ** 2); u = (xx - (x + lean * stem * t ** 1.4)) / sw; m = np.clip((1 - np.abs(u)) * sw + 0.5, 0, 1) * np.clip(y - yy + 1, 0, 1) * np.clip(yy - cy + h * 0.3, 0, 1)
    over(a, rgb(240, 222, 188) * np.clip(0.98 - 0.40 * (u + 0.15) ** 2 - 0.35 * t ** 3 + 0.05 * np.sin(xx * 1.1), 0.25, 1.1)[..., None] * (1 + glow * 0.25), m)
    v = (yy - cy) / (h * 0.26); u = (xx - cx) / (w * 0.46); m = np.clip((1 - u * u - v * v) * h * 0.4, 0, 1); lam = 0.72 + 0.28 * np.sin(np.arctan2(v * 0.4 + 0.5, u) * 34); over(a, rgb(214, 176, 132) * (lam * (0.55 + 0.35 * np.clip(v, -1, 1)))[..., None] * (1 + glow), m)      # lamelle
    u = (xx - cx) / (w / 2); v = (cy + h * 0.10 - yy) / (h * 0.92); lim = 0.10 * u * u; m = np.clip((1 - np.abs(u) ** 2.5 - np.clip(v, 0, 2) ** 2) * h * 0.45, 0, 1) * np.clip((v - lim * -1 + 0.02) * h * 0.92, 0, 1)
    z = np.sqrt(np.clip(1 - u * u - v * v, 0, 1)); lum = np.clip(0.40 + 0.42 * z + 0.42 * v - 0.20 * u, 0.2, 1.4); col = cap * lum[..., None] + np.clip(1 - ((u + 0.32) / 0.22) ** 2 - ((v - 0.72) / 0.13) ** 2, 0, 1)[..., None] * 0.34
    for su, sv, sr in spots: q = np.clip((1 - ((u - su) / sr) ** 2 - ((v - sv) / (sr * w / 2 / h * (0.55 + 0.45 * (1 - sv)))) ** 2) * 6, 0, 1)[..., None]; col = col * (1 - q) + rgb(255, 240, 212) * np.clip(lum + 0.12, 0, 1.1)[..., None] * q
    ed = np.clip((np.abs(u) ** 2.5 + np.clip(v, 0, 2) ** 2 - 0.86) / 0.14, 0, 1)[..., None]; col = col * (1 - 0.35 * ed) * (1 + 0.5 * glow); over(a, col.astype(np.float32), m)


def halo(a, x, y, r, c, k):
    H, W = a.shape[:2]; yy, xx = np.mgrid[0:H, 0:W].astype(np.float32); g = k * np.exp(-((xx - x) ** 2 + (yy - y) ** 2) / (2 * r * r)) * np.clip(np.minimum(np.minimum(xx, W - 1 - xx), np.minimum(yy, H - 1 - yy) if y < H * 0.5 else yy) / 40, 0, 1); b = np.zeros_like(a); b[..., :3] = c; b[..., 3] = g; over(b, a[..., :3], a[..., 3]); a[:] = b


def mushrooms():
    a = np.zeros((210, 280, 4), np.float32); r = np.random.default_rng(3); cap = c3(S0["glow"]) * 0.82 if SUF else rgb(214, 132, 62)
    for x, st, w in sorted([(140, 92, 82), (98, 58, 60), (186, 66, 66), (66, 30, 38), (222, 34, 42), (122, 34, 34), (164, 26, 30)], key=lambda q: -q[1]): shroom(a, x, 204, w, w * 0.52, st, cap, [(-0.3, 0.5, 0.12), (0.3, 0.4, 0.10)], r, 0.25, (x - 140) / 420)
    halo(a, 140, 128, 58, c3(S0["glow"]), 0.26); save(a, "u2_glow")


def stones():
    """Stalattiti in gruppo (attaccate in alto) e stalagmiti (in basso)."""
    for name, W, H, seed, up in (("u2_stala", 300, 250, 3, False), ("u2_stalag", 260, 200, 7, True)):
        a = np.zeros((H, W, 4), np.float32); r = np.random.default_rng(seed); yy, xx = np.mgrid[0:H, 0:W].astype(np.float32); y = H - 1 - yy if up else yy; rock = tile(ROCK, W, H, seed * 30, 0); rock = rock / rock.mean()
        for x, l, w in sorted([(W * 0.5, H * 0.94, 44), (W * 0.29, H * 0.68, 34), (W * 0.72, H * 0.74, 36), (W * 0.13, H * 0.40, 26), (W * 0.88, H * 0.44, 26), (W * 0.41, H * 0.5, 24), (W * 0.60, H * 0.42, 24)], key=lambda q: q[1]):
            t = np.clip(y / l, 0, 1); hw = w * ((1 - t) ** 1.35 * 0.95 + 0.05) * (1 + 0.10 * np.sin(y * 0.16 + x) + 0.05 * np.sin(y * 0.41)); c = x + 4 * np.sin(y * 0.02 + x); u = (xx - c) / hw; m = np.clip((1 - np.abs(u)) * hw + 0.4, 0, 1) * (y <= l)
            lum = np.clip(0.30 + 0.72 * np.sqrt(np.clip(1 - u * u, 0, 1)) - 0.34 * u + 0.10 * np.cos(y * 0.16 + x), 0.18, 1.3) * (0.62 + 0.45 * t); over(a, rock * (rk(150, 126, 102) if not S0["frost"] else rgb(150, 190, 226)) * lum[..., None], m.astype(np.float32))
        a[..., 3] *= np.clip(y / 5, 0, 1) if not up else 1; save(a, name)


def web():
    S = 200; a = np.zeros((S, S, 4), np.float32); m = np.zeros((S * 4, S * 4), np.uint8); an = [0.03, 0.32, 0.62, 0.92, 1.24, 1.54]; r = np.random.default_rng(3); L = [r.uniform(0.86, 1) * S * 3.9 for _ in an]
    for q, l in zip(an, L): cv2.line(m, (0, 0), (int(l * np.cos(q)), int(l * np.sin(q))), 210, 4, cv2.LINE_AA)
    for k in range(1, 9):
        for i in range(5):
            f = k / 9.2; p0 = np.array([np.cos(an[i]), np.sin(an[i])]) * L[i] * f; p1 = np.array([np.cos(an[i + 1]), np.sin(an[i + 1])]) * L[i + 1] * f; c = (p0 + p1) / 2 * 0.90; t = np.linspace(0, 1, 12)[:, None]; cv2.polylines(m, [((1 - t) ** 2 * p0 + 2 * t * (1 - t) * c + t * t * p1).astype(np.int32)], False, 170, 3, cv2.LINE_AA)
    m = cv2.resize(m, (S, S), interpolation=cv2.INTER_AREA).astype(np.float32) / 255; a[..., :3] = rgb(232, 232, 226); a[..., 3] = m * 0.62; save(a, "u2_web")


def ray():
    W, H = 512, 640; yy, xx = np.mgrid[0:H, 0:W].astype(np.float32); a = np.zeros((H, W, 4), np.float32); t = yy / H; g = np.zeros((H, W), np.float32)
    for c0, c1, w0, w1, k in ((150, 250, 34, 90, 0.55), (225, 330, 20, 60, 0.5), (90, 160, 18, 54, 0.4), (290, 420, 14, 44, 0.35)): g += k * np.exp(-((xx - c0 - (c1 - c0) * t) / (w0 + (w1 - w0) * t)) ** 2)
    a[..., :3] = rgb(255, 232, 176); a[..., 3] = np.clip(g, 0, 1) * (1 - t) ** 1.1 * np.clip(yy / 14, 0, 1) * 0.55; save(a, "u2_ray")


def slope():
    """Il pendio del prato, senza la terra sotto: resta la fascia d'erba, che sfuma."""
    a = tex(S0["slope"]).copy(); H, W = a.shape[:2]; top = np.argmax(a[..., 3] > 0.5, 0); lim = np.array([np.median(top[max(0, x - 5):x + 6]) for x in range(W)]); d = np.arange(H)[:, None] - lim[None]; a[..., 3] *= np.clip((40 - d) / 12, 0, 1); save(a, "u2_slope")


import sys
for k in range(len(SEASONS)):
    if len(sys.argv) > 1 and str(k) not in sys.argv[1:]: continue
    season(k); far(); near(); mass(); floor(); ceiling(); wall(); bridge(); mushrooms(); stones(); slope()
    if k == 0: web(); ray()
