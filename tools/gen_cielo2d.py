#!/usr/bin/env python3
"""Livelli 2D del cielo, con lo stesso materiale di quelli 3D: vette vere sopra le nuvole, banchi di cumuli volumetrici, roccia e
pascolo della cresta, conci di calcare, bronzo, e i nemici del cielo (temporale, tromba d'aria, sole furioso, meteora).

Prima servono tools/gen_nubi.py (lascia i volumi in /tmp/nubi) e tools/gen_cresta.py.   Uso:  python3 tools/gen_cielo2d.py
"""
import os
import cv2
import numpy as np
from PIL import Image
from scipy import ndimage as ndi
from gen_arcipelago import fbm, ridged, smooth
from gen_nubi import print_film

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
T = 128                                                              # lato di una casella
PAL = np.array([[0.55, 0.47, 0.25], [0.42, 0.41, 0.17], [0.33, 0.37, 0.15], [0.64, 0.56, 0.33], [0.36, 0.40, 0.17], [0.46, 0.36, 0.20]])


def load(n):
    return np.asarray(Image.open(os.path.join(RES, n + ".png")).convert("RGB"), np.float32) / 255


def save(n, rgb, a=None):
    x = np.clip(rgb, 0, 1) if a is None else np.dstack([np.clip(rgb, 0, 1), np.clip(a, 0, 1)])
    Image.fromarray((x * 255).round().astype(np.uint8)).save(os.path.join(RES, n + ".png"))
    print(n, x.shape)


def over(dst, col, a):
    """Sovrappone (col, a) a un'immagine RGBA con alfa dritta."""
    a = a[..., None]
    na = a + dst[..., 3:] * (1 - a)
    dst[..., :3] = np.where(na > 1e-4, (col * a + dst[..., :3] * dst[..., 3:] * (1 - a)) / np.maximum(na, 1e-4), dst[..., :3])
    dst[..., 3:] = na


def cumuli():
    out = []
    for s in (1, 2, 3, 4, 6, 8, 9, 12):
        a = np.fromfile("/tmp/nubi/cumulo%d.raw" % s, np.float32).reshape(620, 620, 4)
        al = a[..., 3]
        ys, xs = np.nonzero(al > 0.02)
        a = a[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
        hh, ww = a.shape[:2]; q = np.minimum(np.arange(ww), np.arange(ww)[::-1])[None] / ww
        a = a * (np.clip(np.arange(hh) / (0.16 * hh), 0, 1)[:, None] * np.clip(q / 0.08, 0, 1))[..., None]
        out.append(np.dstack([print_film(a[..., :3] / np.maximum(a[..., 3:], 1e-3)), a[..., 3]]).astype(np.float32))
    return out


def bank(W, H, clouds, rows, seed):
    """Banco di cumuli ripetibile in orizzontale: righe dal fondo al davanti (y della base, larghezza media, quanti, tinta, sfumatura della base)."""
    r = np.random.default_rng(seed)
    img = np.zeros((H, W, 4), np.float32); img[..., :3] = 0.9
    for y0, w, n, tint, fade in rows:
        for k in range(n):
            c = clouds[r.integers(len(clouds))]
            if r.random() < 0.5:
                c = c[:, ::-1]
            ww = int(w * r.uniform(0.7, 1.35)); hh = int(ww * c.shape[0] / c.shape[1] * r.uniform(0.75, 1.0))
            hh = min(hh, int(y0 - 0.04 * H))                                                      # mai oltre il bordo alto dell'immagine
            c = cv2.resize(c, (ww, hh), interpolation=cv2.INTER_AREA)
            x, y = int((k + r.uniform(-0.35, 0.35)) / n * W) - ww // 2, int(y0 + r.uniform(-0.03, 0.03) * H) - hh
            v = np.linspace(0, 1, hh)[:, None]
            al = c[..., 3] * np.clip((1 - v) / fade, 0, 1)
            col = c[..., :3] * np.asarray(tint)
            for ox in (-W, 0, W):
                xa, xb, ya, yb = max(0, x + ox), min(W, x + ox + ww), max(0, y), min(H, y + hh)
                if xa >= xb or ya >= yb:
                    continue
                over(img[ya:yb, xa:xb], col[ya - y:yb - y, xa - x - ox:xb - x - ox], al[ya - y:yb - y, xa - x - ox:xb - x - ox])
    return img


def peaks(W, H, seed):
    """Vette viste di fronte: un rilievo vero (creste ed erosione), luce radente da sinistra, neve dove regge, base persa nelle nuvole."""
    D = 520
    th = np.arange(W) / W * 2 * np.pi
    z = np.arange(D)[:, None] / 100.0
    # il rumore gira su un cerchio: bordo destro e sinistro combaciano
    R = W / 100.0 / (2 * np.pi)
    X, Y = (R * np.cos(th))[None] * np.ones((D, 1)), (R * np.sin(th))[None] * np.ones((D, 1))
    big = fbm(X * 0.30 + z * 0.17, Y * 0.30 + z * 0.23, seed, 3)
    w1, w2 = 0.5 * (fbm(X * 0.8 + z, Y * 0.8, 91, 3) - 0.5), 0.5 * (fbm(X * 0.8, Y * 0.8 + z, 92, 3) - 0.5)
    rid = ridged(X * 0.42 + z * 0.36 + w1, Y * 0.42 - z * 0.33 + w2, seed + 9, 8)
    env = np.sin(np.clip(np.arange(D)[:, None] / D, 0, 1) * np.pi) ** 0.8
    h = (smooth(0.38, 0.72, big) * (0.30 + 0.75 * rid) + 0.10 * rid) * env
    h = h / h.max() * H * 0.80
    gz, gx = np.gradient(h)
    n = np.dstack([-gx, np.full_like(h, 0.9), -gz * 1.0]); n /= np.linalg.norm(n, axis=2, keepdims=True)
    sun = np.array([-0.74, 0.42, -0.52]); lit = np.clip((n * sun).sum(2), 0, 1)
    proj = h + np.arange(D)[:, None] * 0.10
    m = np.maximum.accumulate(proj, 0)
    rowsv = np.arange(H - 1, -1, -1)
    idx = np.stack([np.searchsorted(m[:, x], rowsv, side="left") for x in range(W)], 1)       # prima fetta che copre il pixel
    vis = idx < D
    i = np.minimum(idx, D - 1); xx = np.arange(W)[None].repeat(H, 0)
    L, hh, ny = lit[i, xx], h[i, xx] / H, n[i, xx, 1]
    g = fbm(xx / 9.0, i / 5.0 + rowsv[:, None] / 14.0, 77, 4)
    rock = np.array([0.40, 0.36, 0.35]) * (0.72 + 0.56 * g)[..., None]
    snow = smooth(0.30, 0.52, ny + 0.5 * (g - 0.5) + 0.35 * (hh - 0.45)) * smooth(0.16, 0.36, hh)
    c = rock + (np.array([0.93, 0.92, 0.95]) - rock) * snow[..., None]
    c = c * (L[..., None] * np.array([1.30, 0.98, 0.72]) + np.array([0.30, 0.37, 0.52]))
    c = np.clip(c, 0, 1.2); c = c / (1 + 0.18 * c)
    far = (i / D)[..., None]
    c = c + (np.array([0.80, 0.74, 0.74]) - c) * (0.22 + 0.42 * far)                             # aria
    a = vis.astype(float)
    a = cv2.GaussianBlur(a, (0, 0), 0.6) * vis
    v = (np.arange(H) / H)[:, None]
    fog = smooth(0.52, 0.74, v + 0.10 * (fbm(xx / 60.0, rowsv[:, None] / 40.0, 5, 4) - 0.5))
    return c, a * (1 - fog)


def blades(w, h, roots, seed, ss=4, up=True, tone=1.0):
    """Fili d'erba disegnati uno per uno; roots = funzione(r) -> x, y, angolo, lunghezza, spessore. Ripetibile in orizzontale."""
    r = np.random.default_rng(seed)
    W, H = w * ss, h * ss
    col, al = np.zeros((H, W, 3), np.float32), np.zeros((H, W), np.float32)
    for x, y, an, ln, th, dep in roots(r):
        c = PAL[r.integers(len(PAL))] * r.uniform(0.75, 1.25) * tone * (0.55 + 0.65 * dep)
        p = [np.array([x, y], float)]
        a = an
        for _ in range(6):
            a += r.normal(0, 0.10) + (0.10 if np.cos(a) > 0 else -0.10) * (1 if up else 0.4)
            p.append(p[-1] + np.array([np.cos(a), np.sin(a)]) * ln / 6)
        p = np.array(p) * ss
        for ox in (-W, 0, W):
            q = p + [ox, 0]
            if q[:, 0].max() < 0 or q[:, 0].min() > W:
                continue
            for k in range(6):
                t = max(1, int(round(th * ss * (1 - k / 7))))
                cc = c * (0.8 + 0.07 * k)
                cv2.line(col, tuple(int(v) for v in q[k]), tuple(int(v) for v in q[k + 1]), [float(v) for v in cc], t, cv2.LINE_8)
                cv2.line(al, tuple(int(v) for v in q[k]), tuple(int(v) for v in q[k + 1]), 1.0, t, cv2.LINE_8)
    a = cv2.resize(al, (w, h), interpolation=cv2.INTER_AREA)
    c = cv2.resize(col * al[..., None], (w, h), interpolation=cv2.INTER_AREA) / np.maximum(a, 1e-3)[..., None]
    return c, a


def noise1(n, seed, lo, hi):
    """Profilo ripetibile di n punti, 0..1."""
    r = np.random.default_rng(seed); t = np.arange(n) / n * 2 * np.pi
    s = sum(np.sin(k * t + r.uniform(0, 6.28)) * r.uniform(0.5, 1) / k ** 0.8 for k in range(lo, hi))
    return (s - s.min()) / (s.max() - s.min())


def ground():
    rk = cv2.resize(load("r3h_rock"), (2 * T, 2 * T), interpolation=cv2.INTER_AREA)               # un disegno di 2 x 2 caselle: si ripete meno
    rk = np.clip(0.52 + (rk - rk.mean()) * 1.45, 0, 1) * np.array([0.98, 0.92, 0.87])
    # luce radente: la parte alta di ogni scaglia prende il sole
    rel = ndi.gaussian_filter(rk.mean(2), 1.0, mode="wrap")
    lt = np.roll(rel, 2, 1) + np.roll(rel, 2, 0) - 2 * rel
    block = np.clip(rk * (1 - 1.8 * lt)[..., None], 0, 1)
    for v in range(4):
        tiles(block, v & 1, v >> 1, "" if v == 0 else "_v%d" % v)


def tiles(block, vx, vy, suf):
    """Le caselle del terreno per una delle quattro posizioni nel disegno della roccia (Img.skyTile)."""
    dirt = block[vy * T:(vy + 1) * T, vx * T:(vx + 1) * T]
    img = np.dstack([dirt, np.ones((T, T))])
    top = np.dstack([dirt * 1.0, np.ones((T, T))])
    y = np.arange(T)[:, None]
    edge = 0.26 * T + 0.16 * T * noise1(T, 4, 2, 9)[None]
    sh = 1 - 0.55 * smooth(edge + 22, edge - 2, y)                                                # ombra dell'erba sulla roccia
    top[..., :3] *= sh[..., None]
    soil = smooth(edge - 6, edge - 14, y)
    top[..., :3] += (np.array([0.16, 0.14, 0.07]) - top[..., :3]) * soil[..., None]

    def hang(r):
        o = []
        for i in range(1500):
            yy = r.uniform(-0.04, 0.24) * T
            o.append((r.uniform(0, T), yy, np.pi / 2 + r.normal(0, 0.45), r.uniform(0.10, 0.26) * T, r.uniform(0.7, 1.5), 1 - yy / (0.30 * T)))
        return sorted(o, key=lambda q: -q[1])
    c, a = blades(T, T, hang, 8, up=False)
    over(top, c, a)
    hl = np.exp(-(np.arange(T) / (0.05 * T)) ** 2)[:, None, None]
    top[..., :3] *= 1 + 0.35 * hl * np.array([1.1, 1.0, 0.7])
    save("hv_dirt" + suf, dirt); save("hv_grass" + suf, top[..., :3])
    # spigoli: roccia spezzata, più chiara a sinistra (il sole è lì), in ombra a destra
    x = np.arange(T)[None]
    for nm, src in (("dirt", img), ("grass", top)):
        for side in "lr":
            pr = (2 + 9 * noise1(T, 21, 2, 14))[:, None]
            if nm == "grass":
                pr = pr * smooth(0, 40, y) + (1 - smooth(0, 34, y)) * 13 * (1 - np.sqrt(np.clip(1 - (1 - np.minimum(y, 34) / 34.0) ** 2, 0, 1)))
            xs = x if side == "l" else T - 1 - x
            a = np.clip(xs - pr + 0.5, 0, 1) * np.ones((T, T))
            shade = smooth(16, 0, xs - pr)
            o = src[..., :3] * (1 + (0.35 if side == "l" else -0.42) * shade)[..., None]
            save("hv_%s_%s" % (nm, side) + suf, o, a)

    def stand(r):
        o = []
        for i in range(260):
            o.append((r.uniform(0, T), 37 + r.uniform(0, 3), -np.pi / 2 + r.normal(0, 0.42), r.uniform(8, 34) * r.uniform(0.6, 1), r.uniform(0.8, 1.6), r.uniform(0.5, 1.1)))
        return o
    c, a = blades(T, 37, stand, 12, tone=1.12)
    if not suf:
        save("hv_fringe", c, a)
    # pendio: stessa roccia e stessa erba, girate lungo la salita
    H = int(round(T * 157 / 96)); k = T / 96.0
    yy, xx = np.mgrid[0:H, 0:T].astype(float)
    line = 124 * k - xx                                                                          # quota del terreno
    d = yy - line
    big = block[(np.arange(H) - int(28 * k) + vy * T) % (2 * T), vx * T:(vx + 1) * T]
    s = np.dstack([big, ((d > 0) & (yy < 124 * k)).astype(float)])
    s[..., :3] *= (1 - 0.5 * smooth(62, 26, d))[..., None]
    band = smooth(0, 1.5, d) * smooth(36, 30, d + 9 * (noise1(T, 6, 2, 9)[None] - 0.5))
    over(s, np.ones((H, T, 3)) * [0.17, 0.15, 0.075], band)

    def slope(r):
        o = []
        for i in range(1900):
            u = r.uniform(-0.1, 1.1) * T; t = r.uniform(-2, 26)
            o.append((u, 124 * k - u + t * 1.2, np.pi / 2 + r.normal(0, 0.45) - 0.25, r.uniform(10, 24), r.uniform(0.7, 1.5), 1 - t / 34))
        for i in range(330):
            u = r.uniform(-0.1, 1.1) * T
            o.append((u, 124 * k - u + 3, -np.pi / 2 + r.normal(0, 0.4), r.uniform(8, 30), r.uniform(0.8, 1.6), 1.0))
        return sorted(o, key=lambda q: -(q[1] + q[0]))
    r = np.random.default_rng(3); ss = 4
    col, al = np.zeros((H * ss, T * ss, 3), np.float32), np.zeros((H * ss, T * ss), np.float32)
    for x0, y0, an, ln, th, dep in slope(r):
        c = PAL[r.integers(len(PAL))] * r.uniform(0.75, 1.25) * (0.55 + 0.65 * dep)
        a, p = an, [np.array([x0, y0])]
        for _ in range(6):
            a += r.normal(0, 0.1); p.append(p[-1] + np.array([np.cos(a), np.sin(a)]) * ln / 6)
        q = (np.array(p) * ss).astype(int)
        for i in range(6):
            t = max(1, int(round(th * ss * (1 - i / 7))))
            cv2.line(col, tuple(int(v) for v in q[i]), tuple(int(v) for v in q[i + 1]), [float(v) for v in c * (0.8 + 0.07 * i)], t)
            cv2.line(al, tuple(int(v) for v in q[i]), tuple(int(v) for v in q[i + 1]), 1.0, t)
    a = cv2.resize(al, (T, H), interpolation=cv2.INTER_AREA)
    c = cv2.resize(col * al[..., None], (T, H), interpolation=cv2.INTER_AREA) / np.maximum(a, 1e-3)[..., None]
    over(s, c, a)
    save("slope_hv" + suf, s[..., :3], s[..., 3])


def ashlar(w, h, crop, seed, warm=1.0):
    m = load("r3h_marble")
    c = cv2.resize(m, (w, h), interpolation=cv2.INTER_AREA) if crop is None else cv2.resize(m[crop[1]:crop[3], crop[0]:crop[2]], (w, h), interpolation=cv2.INTER_AREA)
    c = np.clip(0.60 + (c - 0.5) * 1.2, 0, 1) * np.array([0.98, 0.985, 1.0]) * warm
    yy, xx = np.mgrid[0:h, 0:w].astype(float)
    e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    r = 7 * h / 128
    # spigoli smussati: chiaro in alto e a sinistra, scuro in basso e a destra
    b = smooth(r, 0, yy) * 0.30 + smooth(r, 0, xx) * 0.18 - smooth(r, 0, h - 1 - yy) * 0.45 - smooth(r, 0, w - 1 - xx) * 0.28
    cx, cy = np.maximum(0, r - np.minimum(xx, w - 1 - xx)), np.maximum(0, r - np.minimum(yy, h - 1 - yy))
    a = np.clip(r - np.hypot(cx, cy) + 0.8, 0, 1) * np.clip(e + 1, 0, 1)
    return np.clip(c * (1 + b)[..., None], 0, 1), a


def blocks():
    c, a = ashlar(T, T, None, 1)
    save("hv_stone", c, a)
    # mattoni che si rompono: due corsi di conci più caldi, con le crepe
    img = np.zeros((T, T, 4)); img[..., :3] = [0.20, 0.17, 0.14]; img[2:-2, 2:-2, 3] = 1
    h = T // 2
    for x0, y0, w, cr in ((0, 0, 76, (60, 60, 330, 250)), (76, 0, 52, (250, 90, 440, 300)), (0, h, 46, (90, 250, 280, 440)), (46, h, 82, (120, 200, 450, 430))):
        c, a = ashlar(w - 2, h - 2, cr, 2)
        over(img[y0 + 1:y0 + h - 1, x0 + 1:x0 + w - 1], c * np.array([1.12, 0.93, 0.70]), a)
    r = np.random.default_rng(9)
    ov = np.zeros((T, T), np.float32)
    for sx, sy in ((30, 4), (96, 60), (70, 126)):
        p = np.array([sx, sy], float); an = r.uniform(0.8, 2.2) * (1 if sy < 64 else -1)
        for _ in range(11):
            q = p + np.array([np.cos(an), np.sin(an)]) * 6
            cv2.line(ov, tuple(int(v) for v in p), tuple(int(v) for v in q), 1.0, 2, cv2.LINE_AA); p = q; an += r.normal(0, 0.6)
    img[..., :3] *= (1 - 0.65 * ov)[..., None]
    save("hv_brick", img[..., :3], img[..., 3])
    # lastra che cede: calcare spaccato in pezzi che stanno per staccarsi
    c, a = ashlar(T, T, (40, 40, 470, 470), 3, 0.86)
    yy, xx = np.mgrid[0:T, 0:T].astype(float)
    p = np.random.default_rng(4).uniform(0, T, (11, 2))
    d = np.sort(np.stack([np.hypot(xx - q[0] + 9 * (fbm(xx / 18, yy / 18, 5) - 0.5), yy - q[1] + 9 * (fbm(xx / 18, yy / 18, 6) - 0.5)) for q in p]), 0)
    gap = d[1] - d[0]
    a = a * smooth(1.0, 3.2, gap - 2.2 * smooth(0.45, 1, yy / T)) * np.clip((T - 5 - 11 * noise1(T, 8, 2, 12)[None]) - yy, 0, 1)
    c = c * (1 - 0.55 * smooth(9, 2, gap))[..., None]
    save("hv_crumble", c, a)
    # trampolino: rocchio di calcare e disco di bronzo
    img = np.zeros((T, T, 4))
    m = cv2.resize(load("r3h_marble")[60:450, 60:450], (T, T), interpolation=cv2.INTER_AREA)
    u = (xx - T / 2) / (T * 0.44); inside = np.abs(u) < 1
    y0, y1 = T * 0.40 + 5 * np.sqrt(np.clip(1 - u * u, 0, 1)), T * 1.0
    body = inside & (yy > y0 - 3) & (yy < y1)
    flute = 0.86 + 0.14 * np.cos(np.arcsin(np.clip(u, -1, 1)) * 22)
    lam = np.clip(np.cos(np.arcsin(np.clip(u, -1, 1)) + 0.65), 0, 1)
    band = 1 - 0.35 * (np.abs(yy - T * 0.86) < 1.6) - 0.35 * (np.abs(yy - T * 0.56) < 1.6)
    over(img, m * ((0.36 + 0.85 * lam) * flute * band)[..., None] * np.array([1.05, 1.0, 0.92]), body.astype(float))
    ex, ey, rx, ry = T / 2, T * 0.33, T * 0.485, T * 0.115
    for dy in range(9, -1, -1):
        d = np.hypot((xx - ex) / rx, (yy - ey - dy) / ry)
        a = np.clip((1 - d) * ry * 1.2, 0, 1)
        an = np.arctan2((yy - ey - dy) / ry, (xx - ex) / rx)
        if dy:
            k = 0.30 + 0.75 * np.clip(np.cos(an - 2.5), 0, 1) ** 2 + 0.25 * np.clip(np.cos(an - 0.9), 0, 1) ** 6
            col = np.array([0.62, 0.40, 0.17]) * k[..., None]
        else:
            ring = 0.5 + 0.5 * np.cos(d * 26); sheen = np.clip(np.cos(2 * (an - 2.3)), 0, 1) ** 3 + 0.5 * np.clip(np.cos(2 * (an - 0.6)), 0, 1) ** 8
            pat = fbm(xx / 14, yy / 7, 3)
            col = (np.array([0.66, 0.43, 0.18]) * (0.55 + 0.35 * ring)[..., None] + np.array([1.0, 0.82, 0.5]) * (0.62 * sheen * (0.5 + 0.5 * ring))[..., None]) * (0.75 + 0.5 * pat)[..., None]
            col += (np.array([0.24, 0.42, 0.34]) - col) * (0.35 * smooth(0.55, 0.7, pat) * (1 - ring))[..., None]
        over(img, np.clip(col, 0, 1), a)
    save("hv_spring", img[..., :3], img[..., 3])


def foes(clouds):
    def face(img, cx, cy, s, glow, ss=4):
        """Occhi che ardono dentro la nuvola: due fessure oblique con l'alone; sopracciglia d'ombra."""
        H, W = img.shape[:2]
        m, sh = np.zeros((H * ss, W * ss), np.float32), np.zeros((H * ss, W * ss), np.float32)
        for sd in (-1, 1):
            P = lambda x, y: [int((cx + sd * x * s) * ss), int((cy + y * s) * ss)]
            cv2.fillPoly(sh, [np.array([P(0.04, 0.02), P(0.52, -0.34), P(0.56, 0.16), P(0.34, 0.30), P(0.10, 0.24)])], 1.0)
            cv2.fillPoly(m, [np.array([P(0.13, 0.07), P(0.42, -0.10), P(0.44, 0.08), P(0.31, 0.19), P(0.17, 0.17)])], 1.0)
        sh = cv2.resize(cv2.GaussianBlur(sh, (0, 0), 0.05 * s * ss), (W, H), interpolation=cv2.INTER_AREA)
        g = cv2.resize(cv2.GaussianBlur(m, (0, 0), 0.09 * s * ss), (W, H), interpolation=cv2.INTER_AREA)
        m = cv2.resize(m, (W, H), interpolation=cv2.INTER_AREA)
        over(img, np.zeros((H, W, 3)) + [0.05, 0.05, 0.08], sh * 0.75 * (img[..., 3] > 0.3))
        c1 = np.array(glow)
        img[..., :3] += g[..., None] * c1 * 0.75
        over(img, np.clip(c1 * 0.45 + 0.62, 0, 1) * np.ones((H, W, 3)), m)

    for nm, on in (("hv_storm", 0), ("hv_storm_c", 1)):
        W, H = 220, 176
        c = cv2.resize(clouds[2], (W, int(H * 0.92)), interpolation=cv2.INTER_AREA)
        c2 = cv2.resize(clouds[1][:, ::-1], (int(W * 0.86), int(H * 0.62)), interpolation=cv2.INTER_AREA)
        img = np.zeros((H, W, 4), np.float32)
        over(img[:c.shape[0]], c[..., :3], c[..., 3])
        o = (W - c2.shape[1]) // 2; y0 = H - c2.shape[0] - 6
        over(img[y0:y0 + c2.shape[0], o:o + c2.shape[1]], c2[..., :3], c2[..., 3])
        v = (np.arange(H) / H)[:, None, None]
        l = img[..., :3].mean(2, keepdims=True)
        dark = np.clip((l - 0.42) * 1.25 + 0.10, 0.02, 1) * (0.95 - 0.62 * v) * np.array([0.90, 0.93, 1.05])
        img[..., :3] = dark
        if on:
            yy, xx = np.mgrid[0:H, 0:W]
            k = np.exp(-(((xx - W * 0.5) / 62.0) ** 2 + ((yy - H * 0.66) / 40.0) ** 2))[..., None]
            img[..., :3] += k * np.array([0.55, 0.62, 0.95]) * (0.35 + 0.9 * l)
        face(img, W * 0.5, H * 0.60, 62, (1.0, 0.85, 0.30) if on else (0.95, 0.66, 0.20))
        save(nm, img[..., :3], img[..., 3])
    # fulmine: spezzata frattale con le ramificazioni e l'alone azzurro
    W, H, ss = 96, 384, 3
    r = np.random.default_rng(15); m = np.zeros((H * ss, W * ss), np.float32)

    def bolt(p, q, amp, th, dep):
        pts = [np.array(p, float), np.array(q, float)]
        for _ in range(6):
            n = [pts[0]]
            for a, b in zip(pts, pts[1:]):
                d = b - a; n += [(a + b) / 2 + np.array([-d[1], d[0]]) / (np.hypot(*d) + 1e-6) * r.normal(0, amp), b]
            pts = n; amp *= 0.54
        for i, (a, b) in enumerate(zip(pts, pts[1:])):
            cv2.line(m, tuple(int(v * ss) for v in a), tuple(int(v * ss) for v in b), 1.0, max(1, int(th * ss)), cv2.LINE_AA)
            if dep and r.random() < 0.10:
                e = a + np.array([r.choice([-1, 1]) * r.uniform(10, 26), r.uniform(18, 60)])
                bolt(a, (np.clip(e[0], 6, W - 6), min(e[1], H - 4)), 4, th * 0.45, 0)
    bolt((W / 2, 0), (W / 2, H), 13, 2.6, 1)
    core = cv2.resize(m, (W, H), interpolation=cv2.INTER_AREA)
    g1, g2 = cv2.GaussianBlur(core, (0, 0), 3), cv2.GaussianBlur(core, (0, 0), 10)
    a = np.clip(core + 1.5 * g1 + 1.6 * g2, 0, 1)
    c = (core[..., None] * np.array([1, 1, 1]) + g1[..., None] * 1.6 * np.array([0.80, 0.88, 1.0]) + g2[..., None] * 2.2 * np.array([0.45, 0.60, 1.0])) / np.maximum(core + 1.6 * g1 + 2.2 * g2, 1e-3)[..., None]
    save("hv_bolt", c, a)
    # tromba d'aria: polvere e vapore che si avvitano, più fitta sui fianchi dell'imbuto
    W, H = 192, 222
    yy, xx = np.mgrid[0:H, 0:W].astype(float); t = 1 - yy / H
    for nm, ph in (("hv_whirl", 0.0), ("hv_whirl_b", 1.7)):
        cx = W / 2 + 7 * np.sin(t * 5 + ph) * t * (1 - t) * 3
        R = 10 + 78 * np.clip(t, 0, 1) ** 1.55
        col, al = np.zeros((H, W, 3)), np.zeros((H, W))
        img = np.zeros((H, W, 4))
        for layer, side in ((0.92, -1), (0.66, 1), (1.0, 1)):
            u = np.clip((xx - cx) / (R * layer), -1, 1); inside = np.abs((xx - cx) / (R * layer))
            an = np.arcsin(u) if side > 0 else np.pi - np.arcsin(u)
            q = an * 1.15 + t * 7.5 + ph
            n = fbm(q * 2.0 + 20, t * 13 - an * 1.4 + 9 * layer, 31, 5)
            lim = 1 - inside
            d = smooth(0.0, 0.10, lim) * (0.35 + 0.75 * inside ** 2) * smooth(0.36, 0.62, n) * 0.95
            l = 0.40 + 0.55 * np.clip(np.cos(an + 0.9), 0, 1) + 0.55 * (n - 0.5)
            c = np.array([0.80, 0.74, 0.68]) * l[..., None]
            over(img, np.clip(c, 0, 1), np.clip(d * smooth(1.0, 0.86, t + 0.10 * (n - 0.5)), 0, 0.80))
        n = fbm(xx / 26 + ph * 3, yy / 16, 44, 5)
        dust = np.exp(-(((xx - W / 2) / 62) ** 2 + ((yy - H * 0.95) / 15) ** 2)) * smooth(0.28, 0.62, n)
        over(img, np.array([0.66, 0.57, 0.46]) * (0.7 + 0.6 * n)[..., None], np.clip(dust * 1.2, 0, 0.95))
        face(img, W * 0.5, H * 0.24, 58, (1.0, 0.72, 0.25))
        save(nm, img[..., :3], img[..., 3])
    # sole furioso: plasma, macchie, protuberanze
    N = 192
    yy, xx = np.mgrid[0:N, 0:N].astype(float); X, Y = (xx - N / 2 + 0.5) / (N / 2), (yy - N / 2 + 0.5) / (N / 2)
    r_, an = np.hypot(X, Y), np.arctan2(Y, X); R = 0.62
    zz = np.sqrt(np.clip(1 - (r_ / R) ** 2, 0, 1)); k = 1 / (0.45 + 0.55 * zz)
    g = ridged(X * 3.2 * k + 5, Y * 3.2 * k + 5, 3, 6); g2 = fbm(X * 7 * k + 9, Y * 7 * k, 8, 5)
    heat = 0.30 + 0.85 * g + 0.45 * (g2 - 0.5) + 0.30 * zz - 0.45 * smooth(0.62, 0.72, fbm(X * 2.4 * k, Y * 2.4 * k + 3, 14, 3))
    ramp = lambda h: np.dstack([np.clip(0.55 + 0.9 * h, 0, 1), np.clip(1.25 * h - 0.18, 0, 1), np.clip(1.5 * h - 0.95, 0, 1)])
    disc = np.clip((R - r_) * N / 2, 0, 1)
    fl = fbm(np.cos(an) * 3.4 + 7, np.sin(an) * 3.4 + 7, 21, 5); fl2 = fbm(np.cos(an) * 5 + r_ * 5, np.sin(an) * 5 - r_ * 5, 25, 5)
    ext = np.clip((r_ - R) / 0.36, 0, 1)
    cor = smooth(0.05, 0.75, (fl * 0.9 + fl2 * 0.8 - 0.28) - ext * 0.95) * (r_ > R - 0.03) * smooth(1.0, 0.9, r_)
    img = np.zeros((N, N, 4))
    halo = np.exp(-np.clip(r_ - R, 0, 9) / 0.13) * smooth(1.0, 0.75, r_) * 0.55
    over(img, np.ones((N, N, 3)) * [1.0, 0.45, 0.08], halo)
    over(img, ramp(0.95 - 0.75 * ext), cor)
    over(img, ramp(np.clip(heat, 0.05, 1.3)), disc)
    face(img, N * 0.5, N * 0.50, 78, (1.0, 0.92, 0.55))
    save("fx_sunny", img[..., :3], img[..., 3])
    # meteora: masso incandescente in basso a sinistra, fuoco e fumo che si strappano verso l'alto a destra
    N = 216
    yy, xx = np.mgrid[0:N, 0:N].astype(float); hx, hy = N * 0.34, N * 0.68
    ux, uy = 0.77, -0.64
    s = ((xx - hx) * ux + (yy - hy) * uy) / N; w = (-(xx - hx) * uy + (yy - hy) * ux) / N
    n = fbm(s * 9 - 3, w * 17 + 6, 51, 6); n2 = fbm(s * 15, w * 24 + 3, 58, 5)
    img = np.zeros((N, N, 4))
    wid = 0.155 * np.clip(1 - s / 0.92, 0.05, 1) ** 0.7
    smoke = smooth(0.1, 0.8, 1 - np.abs(w) / (wid * 1.35) + (n - 0.5) * 1.7) * smooth(0.10, 0.34, s) * smooth(0.92, 0.6, s)
    over(img, np.array([0.20, 0.17, 0.16]) * (0.6 + 0.8 * n)[..., None], np.clip(smoke * 0.75, 0, 1))
    heat = (1 - np.abs(w) / wid) * 1.1 + (n2 - 0.5) * 1.6 - np.clip(s, 0, 1) * 1.55 + 0.28
    fire = smooth(0.0, 0.5, heat) * smooth(-0.17, -0.08, s)
    over(img, ramp(np.clip(heat, 0, 1.15)), np.clip(fire, 0, 1))
    rr = np.hypot(xx - hx, yy - hy) / (N * 0.150) + 0.30 * (fbm(xx / 24, yy / 24, 61, 4) - 0.5)
    lm = np.clip(1.0 + 0.3 * (ux * (hx - xx) + uy * (hy - yy)) / (N * 0.15), 0, 2)
    cr = np.abs(fbm(xx / 25, yy / 25, 66, 5) - 0.5)
    rock = np.array([0.17, 0.135, 0.12]) * (0.6 + 0.9 * fbm(xx / 7, yy / 7, 63, 4))[..., None] * lm[..., None]
    hot = np.clip(smooth(0.045, 0.0, cr) + 0.7 * smooth(0.65, 1.0, rr) * smooth(1.2, 0.8, lm * 0.7), 0, 1)
    over(img, rock + (ramp(np.full((N, N), 0.72)) - rock) * hot[..., None], np.clip((1 - rr) * N * 0.15, 0, 1))
    save("fx_star", img[..., :3], img[..., 3])


def main():
    cl = cumuli()
    c, a = peaks(4096, 512, 40)
    save("hv_mountains", c, a)
    H = 560
    b = bank(2048, H, cl, [(250, 210, 17, (0.86, 0.84, 0.88), 0.45), (330, 300, 14, (0.93, 0.90, 0.91), 0.40), (440, 420, 11, (1.0, 0.97, 0.95), 0.35), (600, 540, 9, (0.90, 0.88, 0.92), 0.30)], 7)
    v = (np.arange(H) / H)[:, None] * np.ones((1, 2048))
    under = np.zeros((H, 2048, 4)); under[..., :3] = [0.80, 0.74, 0.76]; under[..., 3] = smooth(0.52, 0.80, v)
    over(under, b[..., :3], b[..., 3])
    save("hv_hills", under[..., :3], under[..., 3])
    # la nuvola in fondo ai vuoti
    b = bank(768, 288, cl, [(150, 170, 9, (0.80, 0.78, 0.84), 0.30), (240, 230, 8, (0.92, 0.88, 0.89), 0.30), (330, 280, 7, (0.84, 0.81, 0.86), 0.30)], 11)
    v = (np.arange(288) / 288)[:, None] * np.ones((1, 768))
    under = np.zeros((288, 768, 4)); under[..., :3] = [0.74, 0.69, 0.74]; under[..., 3] = smooth(0.28, 0.60, v)
    over(under, b[..., :3], b[..., 3])
    save("hv_sea", under[..., :3], under[..., 3])
    # nuvola su cui si cammina
    c = cl[0]; c = cv2.resize(c, (240, 146), interpolation=cv2.INTER_AREA)
    save("hv_puff", c[..., :3] * np.array([1.0, 0.98, 0.97]), np.clip(c[..., 3] * 1.1, 0, 1))
    ground(); blocks(); foes(cl)


if __name__ == "__main__":
    main()
