"""Fondali della campagna d'estate 2D: cieli, nuvole, monti, colline coltivate, filare di alberi. 72 pixel per casella, ripetibili di lato."""
import sys
from est2d_kit import *

W = 2048


def wrapx(f, x, r):
    for dx in (-W, 0, W):
        if -r < x + dx < W + r: f(x + dx)


def ridge(seed, base, amp, n=7):
    r = random.Random(seed); ph = [(k, r.random() * 6.283, r.uniform(.5, 1) / k ** 0.9) for k in range(1, n + 1)]
    tot = sum(a for _, _, a in ph)
    return lambda x: base - amp * (0.5 + 0.5 * sum(a * math.sin(k * 6.283 * x / W + p) for k, p, a in ph) / tot * 1.7)


def sky(name, stops, sun, suncol, glow):
    w, h = 1024, 512; p = Pic(w, h)
    p.src(p.lin(0, 0, 0, h, *stops)); p.c.paint()
    x, y, r = sun
    p.src(p.rad(x, y, glow, (0.0, suncol + (0.95,)), (0.10, suncol + (0.75,)), (0.28, suncol + (0.30,)), (1.0, suncol + (0.0,)))); p.c.paint()
    p.ell(x, y, r, r); p.fill((1, 1, 0.96, 1))
    a = p.arr(); a[..., :3] += (np.random.RandomState(3).rand(h, w, 1) - 0.5) * 2.2                     # niente bande
    save(name, a)


def cloud(w, h, seed, top, bot):
    r = random.Random(seed); p = Pic(w, h); base = h * 0.80; B = []
    n = 26
    for i in range(n):
        u = (i + 0.5) / n; env = math.sin(math.pi * u) ** 0.7
        B.append((w * (0.10 + 0.80 * u), base - h * 0.36 * env * r.uniform(.15, 1.25), h * (0.08 + 0.13 * env) * r.uniform(.7, 1.25)))
    for x, y, k in B: p.ell(x, y, k, k); p.fill((1, 1, 1, 1))
    p.rrect(w * 0.10, base - h * 0.16, w * 0.80, h * 0.17, h * 0.08); p.fill((1, 1, 1, 1))
    a = p.arr(); al = a[..., 3] / 255
    q = Pic(w, h)
    for x, y, k in sorted(B, key=lambda t: t[1]):
        q.src(q.rad(x, y, k * 1.02, (0, mix(bot, top, 1.0)), (0.6, mix(bot, top, 0.90)), (1, mix(bot, top, 0.48)), fx=x - k * 0.38, fy=y - k * 0.45)); q.ell(x, y, k * 1.02, k * 1.02); q.c.fill()
    s = blur(q.arr(), 5.5); out = a.copy(); sa = s[..., 3:4] / 255; b0 = np.array(hexc(bot)[:3]) * 255
    out[..., :3] = s[..., :3] * sa + b0 * (1 - sa)
    yy = np.linspace(0, 1, h)[:, None]; und = np.clip((yy - 0.60) / 0.22, 0, 1)[..., None] * 0.75
    out[..., :3] = out[..., :3] * (1 - und) + b0 * und
    fade = np.clip((0.86 - yy) / 0.10, 0, 1); out[..., 3] = 255 * cv2.GaussianBlur(al, (0, 0), 1.6) * fade
    n = noise(w, h, 26, seed, False, 4); out[..., 3] *= np.clip(0.72 + 0.6 * n, 0, 1)
    return out


def clouds():
    H = 400; a = np.zeros((H, W, 4), np.float32); r = random.Random(11)
    spec = [(40, 60, 520, 230), (610, 10, 380, 170), (960, 110, 640, 270), (1560, 30, 430, 190), (300, 260, 300, 110), (1420, 285, 260, 90), (760, 290, 220, 80)]
    for i, (x, y, w, h) in enumerate(spec):
        c = cloud(w, h, 40 + i, '#ffffff', '#b9d2ea')
        for dx in (-W, 0, W): over(a, c, x + dx, y)
    save('f2_clouds', a)


def far():
    H = 432; out = np.zeros((H, W, 4), np.float32); xs = np.arange(W)
    layers = [(5, 215, 170, 9, '#9fc1e2', '#c9dff0'), (6, 285, 130, 7, '#83b3cd', '#bcdbe0'), (7, 340, 90, 6, '#74b39f', '#b4dcc0')]
    for k, (sd, base, amp, n, ct, cb) in enumerate(layers):
        f = ridge(sd, base, amp, n); jag = noise(W, 4, 60 if k == 0 else 90, sd, True, 5)[1] - 0.5
        y = np.array([f(x) for x in xs]) + jag * (70 if k == 0 else 26)
        yy = np.arange(H)[:, None]; al = np.clip(yy - y[None] + 0.5, 0, 1)
        t = np.clip((yy - y[None]) / 170, 0, 1)[..., None]
        c0 = np.array(hexc(ct)[:3]) * 255; c1 = np.array(hexc(cb)[:3]) * 255
        g = np.gradient(cv2.GaussianBlur(y.astype(np.float32)[None], (0, 0), 3)[0])
        n2 = noise(W, H, 46 if k == 0 else 80, sd + 20, True, 5)
        sl = np.stack([np.roll(g, int(d * 0.35)) for d in range(H)]); lit = np.clip(-sl * 0.22, -0.4, 0.4) * np.exp(-np.maximum(0, yy - y[None]) / 60) + (n2 - 0.5) * (0.55 if k == 0 else 0.25)
        rgb = (c0 * (1 - t) + c1 * t) * (1 + 0.42 * lit * (1 - 0.6 * t[..., 0]))[..., None]
        lay = np.concatenate([np.clip(rgb, 0, 255), (al * 255)[..., None]], -1).astype(np.float32)
        over(out, lay)
    save('f2_far', out)


def treelet(p, x, y, k, c0, c1, r, kind=0):
    """Alberello lontano."""
    if kind == 1:                                             # pioppo
        p.taper([(x, y), (x, y - k * 0.6), (x, y - k * 2.6)], k * 0.75, 1, c0); p.taper([(x - k * .1, y - k * .2), (x - k * .12, y - k), (x - k * .02, y - k * 2.45)], k * 0.34, 1, c1); return
    p.line([(x, y), (x, y - k * 0.7)], '#5b4a33', max(1.2, k * 0.16))
    for i in range(6): p.ell(x + k * r.uniform(-.55, .55), y - k * r.uniform(.75, 1.45), k * .48, k * .42); p.fill(c0)
    for i in range(5): p.ell(x + k * r.uniform(-.6, .25), y - k * r.uniform(1.05, 1.7), k * .30, k * .24); p.fill(c1)


def mid():
    H = 520; p = Pic(W, H); r = random.Random(4); c = p.c
    # quattro ordini di colline coltivate, da lontano a vicino
    rows = [(21, 210, 120, 5, '#8fc27a', '#b7dc98', 0.38), (22, 285, 120, 5, '#86bd58', '#acd87a', 0.20), (23, 365, 120, 4, '#74b045', '#9ccd63', 0.08), (24, 445, 100, 4, '#62a03a', '#8bc152', 0.0)]
    fields = ['#e9c95b', '#f1d873', '#b9d566', '#d8b24e', '#93c65a', '#c9dc7d']
    hz = '#bfe0d2'
    for q, (sd, base, amp, n, ca, cb, haze) in enumerate(rows):
        f = ridge(sd, base, amp, n); pts = [(x, f(x)) for x in range(-20, W + 41, 10)]
        c.save(); p.poly(pts + [(W + 40, H + 10), (-20, H + 10)]); p.src(p.lin(0, base - amp, 0, base + 130, mix(cb, hz, haze), mix(ca, hz, haze))); c.fill_preserve(); c.clip()
        # campi a strisce che seguono la collina
        x = r.uniform(0, 120)
        while x < W - 60:
            w = r.uniform(170, 330); col = mix(r.choice(fields), hz, haze); d0 = r.uniform(6, 26); d1 = d0 + r.uniform(46, 92); sk = r.uniform(-70, 70)
            if r.random() < 0.72 and x + w < W - 10:
                top = [(X, f(X) + d0) for X in np.arange(x, x + w + 1, 12)]; bot = [(X + sk, f(X) + d1) for X in np.arange(x + w, x - 1, -12)]
                p.poly(top + bot); p.src(col); c.fill_preserve(); p.stroke(shade(col, 0.80), 1.4)
                c.save(); p.poly(top + bot); c.clip()
                for i in np.arange(0, w, 11):
                    p.line([(x + i, f(x + i) + d0), (x + i + sk, f(x + i) + d1)], shade(col, 0.88), 2.0); p.line([(x + i + 3.5, f(x + i) + d0), (x + i + 3.5 + sk, f(x + i) + d1)], shade(col, 1.08), 1.6)
                c.restore()
                for i in np.arange(0, d1 - d0, 7):                 # siepe lungo il bordo
                    t = i / (d1 - d0); k = 4.5 + 2.5 * r.random(); p.ell(x + sk * t, f(x) + d0 + i, k, k * .85); p.fill(mix('#4d8436', hz, haze)); p.ell(x + sk * t - 1.5, f(x) + d0 + i - 2, k * .55, k * .45); p.fill(mix('#7cb24e', hz, haze))
            x += w + r.uniform(8, 60)
        c.restore()
        p.poly(pts, close=False); p.stroke(mix(shade(cb, 1.10), hz, haze), 2.2)
        k = 13 + 5 * q
        for i in range(17 - 2 * q):                             # alberi e filari
            X = r.uniform(0, W); kind = 1 if r.random() < 0.28 else 0; m = r.randint(2, 6)
            for j in range(m):
                XX = X + j * k * (0.9 if kind else 1.35); kk = k * r.uniform(.75, 1.15); sd2 = r.randint(0, 9999)
                wrapx(lambda u: treelet(p, u, f(u % W) + 3, kk, mix('#3f7d3a', hz, haze), mix('#7fb850', hz, haze), random.Random(sd2), kind), XX, 60)
        if q == 1:                                               # la fattoria e il mulino a vento
            for X, kk in ((420, 1.0), (1500, 0.8)):
                Y = f(X) + 8
                for ox, ww, hh, col in ((0, 62, 34, '#f3e6cd'), (52, 40, 26, '#e6d3b2')):
                    x0 = X + ox * kk; w0 = ww * kk; h0 = hh * kk
                    p.poly([(x0, Y), (x0 + w0, Y), (x0 + w0, Y - h0), (x0, Y - h0)]); p.fill(mix(col, hz, haze))
                    p.poly([(x0 + w0 * .72, Y), (x0 + w0, Y), (x0 + w0, Y - h0), (x0 + w0 * .72, Y - h0)]); p.fill(mix(shade(col, .84), hz, haze))
                    p.poly([(x0 - 5, Y - h0), (x0 + w0 + 5, Y - h0), (x0 + w0 * .80, Y - h0 - 17 * kk), (x0 + w0 * .12, Y - h0 - 17 * kk)]); p.fill(mix('#c9573a', hz, haze))
                    for wx in (0.18, 0.48): p.poly([(x0 + w0 * wx, Y - h0 * .42), (x0 + w0 * wx + 7, Y - h0 * .42), (x0 + w0 * wx + 7, Y - h0 * .74), (x0 + w0 * wx, Y - h0 * .74)]); p.fill(mix('#5c7486', hz, haze))
    a = p.arr()
    a = grain(a, 5, 9, 7, True)
    a[..., 3] = np.where(a[..., 3] > 0, a[..., 3], 0)
    save('f2_mid', a)


def near():
    H = 470; a = np.zeros((H, W, 4), np.float32); r = random.Random(8)
    f = ridge(31, 345, 55, 5)
    pal = ('#2f6b35', '#4f9440', '#7dbb4e', '#b3da6a')
    crowns = [crown(330, 300, 300 + i, pal, 12, 2300, 13) for i in range(4)]
    small = [crown(210, 170, 320 + i, ('#357539', '#5ba045', '#8ac653', '#bfe272'), 8, 1100, 12) for i in range(4)]
    tr = Pic(W, H)
    X = 0; T0 = []
    while X < W - 60:
        T0.append((X + r.uniform(0, 40), r.randrange(4), r.uniform(.55, .98))); X += r.choice([95, 120, 150, 300, 420])
    for x, i, k in T0:
        y = f(x) + 10
        for dx in (-W, 0, W): tr.taper([(x + dx, y + 60), (x + dx + 3, y - 60 * k), (x + dx - 2, y - 130 * k)], 24 * k, 12 * k, '#5a4630'); tr.taper([(x + dx - 4, y + 60), (x + dx - 1, y - 60 * k)], 7 * k, 4 * k, '#8a6c48')
    over(a, tr.arr())
    for x, i, k in T0:
        c = crowns[i]; c = cv2.resize(blur(c, 0.01) if False else c, None, fx=k, fy=k, interpolation=cv2.INTER_AREA)
        for dx in (-W, 0, W): over(a, c, int(x + dx - c.shape[1] / 2), int(f(x) - 120 * k - c.shape[0] / 2 - 20))
    g = Pic(W, H); pts = [(x, f(x)) for x in range(-20, W + 41, 10)]
    g.poly(pts + [(W + 40, H + 10), (-20, H + 10)]); g.fill(g.lin(0, 270, 0, H, '#7fbb4c', '#4f9240', '#3a7a3a'))
    for i in range(5200):
        x = r.uniform(0, W); y = f(x) + r.random() ** 1.6 * 150; h = r.uniform(7, 17); t = r.random()
        wrapx(lambda u: g.line([(u, y), (u + r.uniform(-5, 5), y - h)], mix('#5c9e42', '#a9d863', t), 1.6), x, 20)
    over(a, g.arr())
    x = 0
    while x < W:
        c = small[r.randrange(4)]; k = r.uniform(.6, 1.05); c = cv2.resize(c, None, fx=k, fy=k, interpolation=cv2.INTER_AREA)
        for dx in (-W, 0, W): over(a, c, int(x + dx - c.shape[1] / 2), int(f(x) - c.shape[0] * 0.55 + r.uniform(5, 60)))
        x += r.uniform(130, 420)
    a = tint(a, '#cfe9d4', 0.30)
    save('f2_near', a)


if __name__ == '__main__':
    what = sys.argv[1:] or ['sky', 'clouds', 'far', 'mid', 'near']
    if 'sky' in what:
        sky('f2_sky_0', ('#2f86d6', '#6cb6ec', '#bfe3f4', '#f4f3dc'), (250, 120, 26), hexc('#fff6cf')[:3], 420)
        sky('f2_sky_1', ('#1f74cc', '#55a6e6', '#a9d8f0', '#fbeec0'), (640, 70, 24), hexc('#fff3c0')[:3], 380)
        sky('f2_sky_2', ('#4a63ad', '#a784b8', '#f2a87e', '#ffd995'), (720, 250, 30), hexc('#ffe2a0')[:3], 520)
    if 'clouds' in what: clouds()
    if 'far' in what: far()
    if 'mid' in what: mid()
    if 'near' in what: near()
