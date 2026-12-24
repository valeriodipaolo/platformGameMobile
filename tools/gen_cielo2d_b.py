#!/usr/bin/env python3
"""Secondo giro dei livelli 2D del cielo: fulmine globulare, tornado, notte di luna e alba, neve, cascata, bracieri, colonne, cratere.
Le isole, i massi e l'aquila vengono invece dai modelli 3D (tools/preview/sprites/SkySprites.java).

Uso:  python3 tools/gen_cielo2d_b.py [nome ...]
"""
import os
import sys
import cv2
import numpy as np
from PIL import Image
from gen_arcipelago import fbm, ridged, smooth
from gen_cielo2d import save, load, over, peaks, RES
import gen_ore


def grid(W, H):
    y, x = np.mgrid[0:H, 0:W].astype(float)
    return x, y


def polar(W, H, cx, cy, R):
    x, y = grid(W, H)
    dx, dy = (x + .5 - cx) / R, (y + .5 - cy) / R
    return np.hypot(dx, dy), np.arctan2(dy, dx), dx, dy


def balls():
    N, ss = 224, 3
    for f in range(4):
        r = np.random.default_rng(30 + f)
        m = np.zeros((N * ss, N * ss), np.float32)

        def bolt(p, q, amp, th, dep):
            pts = [np.array(p, float), np.array(q, float)]
            for _ in range(5):
                n = [pts[0]]
                for a, b in zip(pts, pts[1:]):
                    d = b - a; n += [(a + b) / 2 + np.array([-d[1], d[0]]) / (np.hypot(*d) + 1e-6) * r.normal(0, amp), b]
                pts = n; amp *= 0.55
            for i, (a, b) in enumerate(zip(pts, pts[1:])):
                k = 1 - i / len(pts)
                cv2.line(m, tuple(int(v * ss) for v in a), tuple(int(v * ss) for v in b), 0.55 + 0.45 * k, max(1, int(th * k * ss + 1)), cv2.LINE_AA)
                if dep and r.random() < 0.14:
                    an = np.arctan2(*(b - a)[::-1]) + r.choice([-1, 1]) * r.uniform(0.4, 1.0)
                    bolt(a, a + np.array([np.cos(an), np.sin(an)]) * r.uniform(12, 30), 4, th * 0.5, 0)
        c = N / 2
        for k in range(9):
            an = k * 0.698 + r.uniform(-0.3, 0.3) + f; L = r.uniform(0.27, 0.46) * N
            bolt((c + 16 * np.cos(an), c + 16 * np.sin(an)), (c + L * np.cos(an), c + L * np.sin(an)), 9, 2.0, 1)
        core = cv2.resize(m, (N, N), interpolation=cv2.INTER_AREA)
        d, an, X, Y = polar(N, N, c, c, N / 2)
        g1, g2 = cv2.GaussianBlur(core, (0, 0), 2.5), cv2.GaussianBlur(core, (0, 0), 9)
        n = fbm(X * 3 + 5 + f, Y * 3 + 7, 60 + f, 4)
        hot = smooth(0.30, 0.10, d + 0.10 * (n - 0.5))
        shell = np.exp(-((d - 0.40 - 0.05 * (n - 0.5)) / 0.09) ** 2) * (0.35 + 0.75 * n)
        glow = np.exp(-(d / 0.42) ** 2) * 0.9 * smooth(1.0, 0.7, d)
        white = np.clip(hot + core, 0, 1)
        a = np.clip(white + 1.1 * g1 + 1.3 * g2 + 0.55 * shell + 0.6 * glow, 0, 1)
        col = white[..., None] * np.array([1, 1, 1.0]) + (g1 * 1.2)[..., None] * np.array([0.75, 0.86, 1]) + (g2 * 1.6 + shell * 0.7 + glow * 0.7)[..., None] * np.array([0.36, 0.55, 1.0])
        den = np.maximum(white + 1.2 * g1 + 1.6 * g2 + 0.7 * shell + 0.7 * glow, 1e-3)
        save("sk_ball_%d" % f, col / den[..., None], a * smooth(1.0, 0.86, d))


def tornado():
    W, H = 320, 448
    x, y = grid(W, H); t = 1 - y / H
    for f in range(4):
        ph = f * 1.5708
        cx = W / 2 + 26 * np.sin(t * 4.4 + ph * 0.5) * t * (1.2 - t) * 1.6
        R = 11 + 132 * np.clip(t, 0, 1) ** 1.45
        img = np.zeros((H, W, 4))
        for layer, side in ((0.95, -1), (0.62, 1), (1.0, 1)):
            q = (x - cx) / (R * layer); ins = np.abs(q); an = np.arcsin(np.clip(q, -1, 1)); an = an if side > 0 else np.pi - an
            s = an * 1.0 - ph + t * 9.0
            n = fbm(np.cos(s) * 2.6 + 20, np.sin(s) * 2.6 + t * 15 + 9 * layer, 31, 6)
            d = smooth(0.0, 0.16, 1 - ins + 0.10 * (n - 0.5)) * (0.42 + 0.75 * ins ** 2) * smooth(0.30, 0.60, n)
            l = 0.30 + 0.50 * np.clip(np.cos(an + 0.9), 0, 1) + 0.75 * (n - 0.5)
            c = np.array([0.72, 0.68, 0.66]) * np.clip(l, 0.05, 1.2)[..., None]
            over(img, np.clip(c, 0, 1), np.clip(d * smooth(1.0, 0.84, t + 0.16 * (n - 0.5)), 0, 0.88))
        n = fbm(x / 30 + f * 3.1, y / 18, 44 + f, 5)
        dust = np.exp(-(((x - W / 2) / 92) ** 2 + ((y - H * 0.955) / 20) ** 2)) * smooth(0.26, 0.62, n)
        over(img, np.array([0.62, 0.55, 0.46]) * (0.6 + 0.7 * n)[..., None], np.clip(dust * 1.3, 0, 0.95))
        r = np.random.default_rng(7 + f)                                            # sassi e zolle in volo
        for i in range(16):
            tt = r.uniform(0.02, 0.8); an = r.uniform(0, 6.28) + ph; rr = 11 + 132 * tt ** 1.45 + 8
            cv2.circle(img, (int(W / 2 + rr * np.cos(an)), int((1 - tt) * H)), int(r.integers(1, 4)), (0.20, 0.17, 0.14, 0.95), -1, cv2.LINE_AA)
        save("sk_twister_%d" % f, img[..., :3], img[..., 3])


def skies():
    W, H = 2048, 683
    gen_ore.night(W, 2048)                                                        # poi si ritaglia: qui l'orizzonte sta in basso
    n = np.asarray(Image.open(os.path.join(RES, "r3h_night.png")).convert("RGB"), np.float32) / 255
    gen_ore.night()                                                               # l'immagine del 3D torna com'era
    top = cv2.resize(n[:640], (W, H), interpolation=cv2.INTER_AREA)
    v = np.linspace(0, 1, H)[:, None, None]
    top = top * (1 - 0.55 * smooth(0.45, 1.0, v)) + np.array([0.20, 0.29, 0.44]) * 0.55 * smooth(0.45, 1.0, v)
    m = np.asarray(Image.open(os.path.join(RES, "r3h_moon.png")).convert("RGBA"), np.float32) / 255
    m = cv2.resize(m, (420, 420), interpolation=cv2.INTER_AREA); X, Y = 1250, 40
    a = m[..., 3:]; top[Y:Y + 420, X:X + 420] = top[Y:Y + 420, X:X + 420] * (1 - a) + m[..., :3] * a
    save("sk_night", top)
    v = np.linspace(0, 1, H)[:, None] * np.ones((1, 256))
    c = gen_ore.ramp(v, [(0, (0.20, 0.33, 0.58)), (0.30, (0.40, 0.50, 0.71)), (0.52, (0.80, 0.63, 0.68)), (0.68, (0.99, 0.72, 0.56)), (0.82, (0.98, 0.80, 0.70)), (1, (0.90, 0.80, 0.80))])
    save("sk_dawn", c + np.random.default_rng(3).normal(0, 0.004, c.shape))


def snow():
    """Coltre di neve: sta sopra il prato (come la frangia d'erba), larga quattro caselle e ripetibile; e la stessa sul pendio."""
    T = 128; W, H = 4 * T, 96
    x, y = grid(W, H); th = x / W * 2 * np.pi
    cyc = lambda k, s: fbm(np.cos(th) * k + 5, np.sin(th) * k + 5, s, 4)
    top = 22 - 16 * (cyc(1.4, 3) - 0.5) - 5 * (cyc(5, 4) - 0.5)
    low = 54 + 34 * (cyc(4.5, 5) - 0.5) + 22 * np.clip(cyc(11, 6) - 0.52, 0, 1) * 3
    h = np.minimum(y - top, low - y)
    a = np.clip(h + 0.5, 0, 1)
    g = fbm(x / 7, y / 7, 9, 4)
    ed = np.clip((low - y) / 16, 0, 1); lit = np.clip((y - top) / 10, 0, 1)
    c = np.array([0.93, 0.95, 1.0]) * (0.60 + 0.40 * ed)[..., None] * (1.03 - 0.10 * lit)[..., None] * (0.94 + 0.12 * g)[..., None]
    c[..., 2] = np.minimum(1, c[..., 2] + 0.10 * (1 - ed))
    save("sk_snow", c, a)
    W, H = T, 220
    x, y = grid(W, H)
    s = H - 26 - (H - 92) * 0 - x - 4                                              # la linea del pendio: sale di una casella
    line = 170 - x
    n = fbm(x / 16, y / 16, 12, 4)
    d1, d2 = y - (line - 12 - 6 * (n - 0.5)), (line + 24 + 16 * (fbm(x / 9, 0 * y + 3, 13, 4) - 0.5)) - y
    a = np.clip(np.minimum(d1, d2) + 0.5, 0, 1)
    ed = np.clip(d2 / 16, 0, 1)
    c = np.array([0.93, 0.95, 1.0]) * (0.60 + 0.40 * ed)[..., None] * (0.95 + 0.10 * n)[..., None]
    save("sk_snow_slope", c, a)


def fall():
    """Un tratto di cascata, sfumato in alto e in basso: se ne fanno scendere tanti uno sull'altro."""
    W, H = 160, 384
    x, y = grid(W, H); u = np.abs(x / W * 2 - 1)
    n = fbm(x / 5.0, y / 70.0, 21, 5); n2 = fbm(x / 14.0, y / 120.0, 22, 4)
    b = smooth(1.0, 0.72, u + 0.25 * (n - 0.5))
    a = b * smooth(0.22, 0.62, n * 0.7 + n2 * 0.4) * np.sin(np.pi * y / H) ** 0.8
    c = np.array([0.62, 0.72, 0.82]) + np.array([0.36, 0.27, 0.17]) * smooth(0.42, 0.72, n)[..., None]
    save("sk_fall", c, a * 0.9)
    W, H = 256, 128
    x, y = grid(W, H); d = np.hypot((x - W / 2) / (W / 2), (y - H * 0.6) / (H * 0.55))
    n = fbm(x / 26, y / 22, 31, 5)
    save("sk_mist", np.ones((H, W, 3)) * [0.96, 0.96, 0.98], smooth(1.0, 0.2, d + 0.6 * (n - 0.5)) * 0.7)


def brazier():
    W, H = 128, 160
    mar = load("r3h_marble"); mar = cv2.resize(mar, (256, 256), interpolation=cv2.INTER_AREA)
    x, y = grid(W, H); cx = W / 2
    def cyl(w0, w1, y0, y1, img):
        t = np.clip((y - y0) / (y1 - y0), 0, 1); R = w0 + (w1 - w0) * t; q = (x + .5 - cx) / R
        ins = np.clip((1 - np.abs(q)) * R, 0, 1) * (y >= y0) * (y < y1)
        l = 0.42 + 0.75 * np.sqrt(np.clip(1 - np.clip(q + 0.35, -1, 1) ** 2, 0, 1))
        tex = mar[(y.astype(int) * 2) % 256, (np.arcsin(np.clip(q, -1, 1)) * 60 + 128).astype(int) % 256]
        over(img, np.clip(tex * l[..., None], 0, 1), ins)
    img = np.zeros((H, W, 4))
    cyl(24, 28, 138, 160, img); cyl(15, 18, 62, 140, img); cyl(20, 15, 54, 64, img); cyl(52, 24, 30, 56, img); cyl(54, 52, 22, 32, img)
    e = np.clip(1 - np.hypot((x - cx) / 48, (y - 25) / 7), 0, 1); g = fbm(x / 5, y / 4, 3, 4)
    over(img, np.dstack([0.5 + 0.9 * g, 0.10 + 0.55 * g, 0.04 + 0.1 * g]).clip(0, 1), np.clip(e * 4, 0, 1))
    save("sk_brazier", img[..., :3], img[..., 3])
    W, H = 128, 176
    x, y = grid(W, H); up = 1 - y / H
    for f in range(4):
        n = fbm(x / 22 + f * 7, y / 34 + f * 3, 70 + f, 5); n2 = fbm(x / 9 + f * 5, y / 15 + f * 9, 80 + f, 4)
        q = (x - W / 2) / (W / 2) + (n - 0.5) * 1.1 * up
        h = 1.15 - np.abs(q) * (1.15 + 0.8 * up) - up * 0.95 + (n2 - 0.5) * (0.5 + 1.1 * up)
        h *= smooth(0.0, 0.10, 1 - np.abs((x - W / 2) / (W / 2)))
        a = smooth(0.0, 0.30, h) * smooth(0.0, 0.05, y / H)
        c = np.dstack([np.clip(0.75 + 1.2 * h, 0, 1), np.clip(0.18 + 1.35 * h, 0, 1), np.clip(-0.10 + 1.25 * h * h, 0, 1)])
        save("sk_flame_%d" % f, c, a)
    d, _, _, _ = polar(256, 256, 128, 128, 128)
    save("sk_glow", np.ones((256, 256, 3)) * [1.0, 0.66, 0.30], np.clip(1 - d, 0, 1) ** 2.2 * 0.75)


def column():
    mar = load("r3h_marble"); r = np.random.default_rng(3)
    for k, (H, br) in enumerate(((448, 34), (256, 60))):
        W = 128; x, y = grid(W, H); img = np.zeros((H, W, 4)); cx = W / 2
        R = 40 - 5 * (1 - y / H); q = (x + .5 - cx) / R; ang = np.arcsin(np.clip(q, -1, 1))
        flu = 0.5 + 0.5 * np.cos(ang * 11)
        cut = br + 26 * (fbm(x / 26, 0 * y + k, 40 + k, 4) - 0.5) * 2 + 0.35 * (x - cx)
        ins = np.clip((1 - np.abs(q)) * R, 0, 1) * np.clip(y - cut, 0, 1) * (y < H - 26)
        l = (0.36 + 0.80 * np.sqrt(np.clip(1 - np.clip(q + 0.4, -1, 1) ** 2, 0, 1))) * (0.66 + 0.40 * flu)
        joint = 1 - 0.55 * np.exp(-(((y - 40 * k) % 118 - 59) / 1.8) ** 2)
        tex = mar[(y.astype(int)) % 512, (ang * 90 + 256).astype(int) % 512]
        over(img, np.clip(tex * (l * joint)[..., None] * 1.05, 0, 1), ins)
        for w0, a, b in ((50, H - 28, H - 13), (58, H - 14, H)):
            q2 = (x + .5 - cx) / w0; ins = np.clip((1 - np.abs(q2)) * w0, 0, 1) * (y >= a) * (y < b)
            over(img, np.clip(mar[y.astype(int) % 512, x.astype(int) * 2 % 512] * (1.05 - 0.35 * (q2 + 1) / 2)[..., None], 0, 1), ins)
        save("sk_column_%d" % k, img[..., :3], img[..., 3])


def crater():
    W, H = 256, 72
    x, y = grid(W, H); d = np.hypot((x - W / 2) / (W / 2), (y - 30) / 26)
    n = fbm(x / 16, y / 9, 5, 5); cr = ridged(x / 40, y / 14, 6, 4)
    a = smooth(1.0, 0.62, d + 0.5 * (n - 0.5))
    c = np.array([0.10, 0.075, 0.06]) * (0.5 + 1.2 * n)[..., None]
    hot = smooth(0.80, 0.97, cr) * smooth(0.75, 0.2, d)
    c = c + hot[..., None] * np.array([1.0, 0.38, 0.06])
    save("sk_crater", c, a)


def terra():
    """Roccia delle isole: un disegno solo largo 8 x 8 caselle, con la stessa trama e la stessa luce della roccia che pende sotto; il prato che ci
    sta sopra (4 caselle, ripetibile); il bordo scosceso."""
    import gen_cresta as gc
    old, oldsave = gc.N, gc.save
    gc.N = 1024; got = {}
    gc.save = lambda n, col, h, k: got.update(col=col, h=h)
    gc.rock(5); gc.N, gc.save = old, oldsave
    col, h = got["col"], got["h"]
    gx = (np.roll(h, -1, 1) - np.roll(h, 1, 1)) * 0.5; gy = (np.roll(h, -1, 0) - np.roll(h, 1, 0)) * 0.5
    lit = np.clip(0.62 + 0.10 * gx * -0.7 + 0.13 * -gy * -0.9, 0.25, 1.35)
    big = gc_fbm(1024, 77)
    c = np.clip(col, 0, 1) * (lit * (0.78 + 0.44 * big))[..., None] * np.array([1.12, 1.03, 0.92]) * 1.42
    save("sk_rock", c)
    g = np.concatenate([np.asarray(Image.open(os.path.join(RES, "hv_grass%s.png" % v)).convert("RGBA"), np.float32) / 255 for v in ("", "_v1", "", "_v1")], 1)
    H, W = g.shape[:2]; x, y = grid(W, H); th = x / W * 2 * np.pi
    lim = 50 + 16 * (fbm(np.cos(th) * 9 + 5, np.sin(th) * 9 + y / 60, 8, 4) - 0.5) * 2
    green = smooth(0.0, 0.05, g[..., 1] - g[..., 2] - 0.06)
    a = np.clip((lim - y) / 7, 0, 1) * np.clip(green * 1.4 + (y < 26), 0, 1)
    sh = np.clip((y - lim + 16) / 16, 0, 1)
    save("sk_turf", g[..., :3] * (1 - 0.35 * sh)[..., None], a)
    W, H = 64, 512
    x, y = grid(W, H); ty = y / H * 2 * np.pi
    e = 30 - 22 * (fbm(np.cos(ty) * 3 + 5, np.sin(ty) * 3 + 5, 15, 4) - 0.5) * 2 - 9 * (fbm(np.cos(ty) * 11 + 5, np.sin(ty) * 11 + 5, 16, 4) - 0.5) * 2
    d = x - e
    tex = c[(y.astype(int)) % 1024, (x.astype(int) + 200) % 1024]
    dark = 0.50 + 0.50 * smooth(0, 26, d)
    save("sk_edge", tex * dark[..., None], np.clip(d + 0.5, 0, 1) * smooth(W, W - 14, x))


def raccordi():
    """Il pendio con la roccia nuova; la roccia che pende (da SkySprites) sfuma in alto dentro il terreno."""
    rk = load("sk_rock")
    a = np.asarray(Image.open(os.path.join(RES, "slope_hv_v1.png")).convert("RGBA"), np.float32) / 255
    H, W = a.shape[:2]; x, y = grid(W, H)
    grass = smooth(0.02, 0.09, a[..., 1] - a[..., 2]) * smooth(46, 30, y - (164 - x) )
    r = rk[(y.astype(int) + 40) % 1024, x.astype(int) % 1024]
    save("sk_slope", r + (a[..., :3] - r) * grass[..., None], a[..., 3])
    for i in range(3):
        p = os.path.join(RES, "sk_under_%d.png" % i)
        u = np.asarray(Image.open(p).convert("RGBA"), np.float32) / 255
        H, W = u.shape[:2]; x, y = grid(W, H)
        k = 34 + 44 * (fbm(x / 60, y / 60, 90 + i, 4) - 0.2)
        save("sk_under_%d" % i, u[..., :3] * np.array([0.86, 0.82, 0.78]), u[..., 3] * smooth(k * 0.35, k, y))


def gc_fbm(n, seed):
    r = np.random.default_rng(seed)
    f = np.hypot(*np.meshgrid(np.fft.fftfreq(n) * n, np.fft.fftfreq(n) * n))
    amp = np.where((f >= 1) & (f <= 9), 1 / np.maximum(f, 1) ** 1.6, 0)
    q = np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(n, n))) * amp)); q = (q - q.mean()) / q.std()
    return np.clip(0.5 + 0.22 * q, 0, 1)


def lontane():
    """Le isole dello sfondo: gli stessi massi, coperti di foschia (opachi: niente vette in trasparenza)."""
    for i in range(3):
        a = np.asarray(Image.open(os.path.join(RES, "sk_isle_%d.png" % i)).convert("RGBA"), np.float32) / 255
        l = a[..., :3].mean(2, keepdims=True); v = np.linspace(0, 1, a.shape[0])[:, None, None]
        c = 0.35 * a[..., :3] + 0.65 * l; k = 0.66 + 0.24 * v
        save("sk_far_%d" % i, c * (1 - k) + np.array([0.76, 0.76, 0.82]) * k, a[..., 3])
        k = 0.42 + 0.30 * v                                                       # di notte: sagome blu, con un filo di luna in cima
        save("sk_far_%d" % (i + 3), l * np.array([0.50, 0.60, 0.82]) * (1 - k) + np.array([0.13, 0.19, 0.33]) * k, a[..., 3])
        k = 0.50 + 0.28 * v                                                       # all'alba: viola in ombra, rosa verso il basso
        h = np.array([0.42, 0.42, 0.60]) * (1 - v) + np.array([0.80, 0.62, 0.64]) * v
        save("sk_far_%d" % (i + 6), (0.5 * c + 0.5 * l * np.array([1.0, 0.86, 0.90])) * (1 - k) + h * k, a[..., 3])


def notturni():
    """Le montagne e il mare di nuvole dei livelli 2D, sotto la luna: azzurri, con le creste d'argento."""
    for src, dst, size in (("hv_hills", "sk_hills_n", None), ("hv_mountains", "sk_mountains_n", (2816, 352))):
        im = Image.open(os.path.join(RES, src + ".png")).convert("RGBA")
        if size: im = im.resize(size, Image.LANCZOS)
        a = np.asarray(im, np.float32) / 255; l = a[..., :3].mean(2); m = a[..., 3] > 0.5
        lo, hi = np.percentile(l[m], [2, 99]); l = np.clip((l - lo) / (hi - lo), 0, 1)[..., None]
        c = (1 - l) * np.array([0.10, 0.16, 0.30]) + l * np.array([0.66, 0.76, 0.96])
        save(dst, c, a[..., 3])


ALL = dict(terra=terra, raccordi=raccordi, lontane=lontane, notturni=notturni, ball=balls, tornado=tornado, cieli=skies, neve=snow, cascata=fall, braciere=brazier, colonna=column, cratere=crater)
if __name__ == "__main__":
    for k in (sys.argv[1:] or ALL):
        ALL[k]()
