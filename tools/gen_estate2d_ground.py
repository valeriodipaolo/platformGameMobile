"""Terreno e oggetti della campagna d'estate 2D. 96 pixel per casella."""
import sys
from est2d_kit import *

S = 768


def stone(p, x, y, rx, ry, seed, col='#b9a68c', lw=2.2):
    r = random.Random(seed); n = 9; pts = []
    for i in range(n):
        a = i * 6.2832 / n + r.uniform(-.18, .18); q = r.uniform(.86, 1.08); pts.append((x + rx * q * math.cos(a), y + ry * q * math.sin(a)))
    p.smooth(pts, k=.62); p.src(p.lin(x - rx * .4, y - ry, x + rx * .5, y + ry, shade(col, 1.18), col, shade(col, .66))); p.c.fill_preserve(); p.stroke(shade(col, .46), lw)
    p.smooth([(x - rx * .62, y - ry * .18), (x - rx * .35, y - ry * .62), (x + rx * .12, y - ry * .70)], close=False); p.stroke(shade(col, 1.42)[:3] + (.75,), max(1.5, ry * .13))


def soil(name, c0, c1, c2, seed, stones=26, dark=1.0, stone_col='#b59c7e'):
    n1 = noise(S, S, 190, seed, True, 5); n2 = noise(S, S, 34, seed + 1, True, 4); n3 = noise(S, S, 7, seed + 2, True, 2)
    yy = np.arange(S)[:, None] / S
    strata = 0.5 + 0.5 * np.sin(6.2832 * (yy * 6 + 1.1 * (n1 - 0.5) * 2))
    t = np.clip(0.42 * strata + 0.62 * n2 - 0.05, 0, 1)[..., None]
    A, B, C = [np.array(hexc(c)[:3]) * 255 for c in (c0, c1, c2)]
    rgb = np.where(t < 0.5, A + (B - A) * t * 2, B + (C - B) * (t - 0.5) * 2)
    rgb = rgb * (0.94 + 0.12 * n3[..., None])
    a = np.concatenate([rgb, np.full((S, S, 1), 255.0)], -1).astype(np.float32)
    r = random.Random(seed); p = Pic(S, S)

    def wrap(f, x, y):
        for dx in (-S, 0, S):
            for dy in (-S, 0, S):
                if -90 < x + dx < S + 90 and -90 < y + dy < S + 90: f(x + dx, y + dy)
    for i in range(16):                                         # zolle: archi scuri
        x, y, w = r.uniform(0, S), r.uniform(0, S), r.uniform(26, 60)
        wrap(lambda u, v: p.line([(u - w, v), (u - w * .3, v + w * .22), (u + w * .4, v + w * .16), (u + w, v - w * .06)], shade(c0, .8)[:3] + (.5,), 3), x, y)
    pos = []
    for i in range(stones):
        for _ in range(40):
            x, y, k = r.uniform(0, S), r.uniform(0, S), r.choice([7, 9, 12, 15, 20, 27])
            if all(min(abs(x - X), S - abs(x - X)) ** 2 + min(abs(y - Y), S - abs(y - Y)) ** 2 > (k + K + 26) ** 2 for X, Y, K in pos): break
        pos.append((x, y, k)); sd = r.randint(0, 9999); e = r.uniform(.68, .9)
        wrap(lambda u, v: (p.ell(u + 2, v + k * .35, k * 1.12, k * e), p.fill(shade(c0, .62)[:3] + (.45,)), stone(p, u, v, k, k * e, sd, shade(stone_col, dark * (.9 + .2 * (sd % 10) / 10)))), x, y)
    for i in range(80):
        x, y, k = r.uniform(0, S), r.uniform(0, S), r.uniform(1.6, 3.6)
        wrap(lambda u, v: (p.ell(u, v, k * 1.2, k), p.fill(shade(c2, 1.12)[:3] + (.7,)), p.ell(u + .8, v + k * .7, k, k * .5), p.fill(shade(c0, .7)[:3] + (.6,))), x, y)
    over(a, p.arr())
    save(name, a)


def band(name, seed, top, mid, deep, tip, flowers=(), soilc='#5e3c22', hmax=44, dens=1.0):
    """Cotica d'erba lunga otto caselle: la superficie sta a 56 pixel dall'alto; sotto, l'orlo irregolare con la sua ombra sulla terra."""
    H = 176; base = 56; r = random.Random(seed); p = Pic(S, H)
    n = noise(S, 4, 60, seed, True, 4)[1]; n2 = noise(S, 4, 17, seed + 1, True, 2)[1]
    low = [base + 38 + 34 * n[x % S] + 20 * (n2[x % S] - .5) for x in range(-8, S + 9, 4)]
    X = list(range(-8, S + 9, 4))
    p.poly([(-8, base)] + [(x, y + 15) for x, y in zip(X, low)] + [(S + 8, base)]); p.fill(hexc(soilc, .42))
    p.poly([(-8, base)] + [(x, y + 7) for x, y in zip(X, low)] + [(S + 8, base)]); p.fill(shade(deep, .62))
    p.poly([(-8, base - 1)] + [(x, y) for x, y in zip(X, low)] + [(S + 8, base - 1)]); p.src(p.lin(0, base, 0, base + 70, top, mid, deep)); p.c.fill()

    def wrap(f, x):
        for dx in (-S, 0, S):
            if -60 < x + dx < S + 60: f(x + dx)
    for i in range(int(330 * dens)):                            # frange che pendono sull'orlo
        x = r.uniform(0, S); y = low[min(len(low) - 1, int((x + 8) / 4))] - r.uniform(4, 16); l = r.uniform(9, 24); sw = r.uniform(-6, 6); c = mix(deep, mid, r.random())
        wrap(lambda u: p.taper([(u, y), (u + sw * .4, y + l * .55), (u + sw, y + l)], r.uniform(4, 7), .6, c), x)
    for i in range(int(520 * dens)):                            # tratti nel verde
        x = r.uniform(0, S); y = base + r.uniform(2, 34); l = r.uniform(7, 18); c = mix(mid, tip, r.random() * .8)
        wrap(lambda u: p.line([(u, y), (u + r.uniform(-3, 3), y - l)], c[:3] + (.55,), r.uniform(1.4, 2.6)), x)
    rows = [(int(300 * dens), hmax * .62, shade(deep, .92), mid), (int(330 * dens), hmax * .8, deep, top), (int(300 * dens), hmax * .62, mid, tip)]
    for cnt, hh, c0, c1 in rows:
        for i in range(cnt):
            x = r.uniform(0, S); h = hh * r.uniform(.45, 1.0) * (1.25 if r.random() < .07 else 1); sw = r.uniform(-.45, .45) * h; w = r.uniform(4, 7.5); y = base + r.uniform(2, 9)
            wrap(lambda u: p.taper([(u, y), (u + sw * .25, y - h * .5), (u + sw, y - h)], w, .7, p.lin(0, y, 0, y - h, c0, c1)), x)
    for i in range(len(flowers) and 15):
        x = r.uniform(0, S); h = r.uniform(16, 34); c = r.choice(flowers); k = r.uniform(4, 6)
        def fl(u):
            p.line([(u, base + 4), (u + 1, base - h * .5), (u + 3, base - h)], '#3f7a35', 2)
            for j in range(5): p.ell(u + 3 + k * .8 * math.cos(j * 1.2566), base - h + k * .8 * math.sin(j * 1.2566), k * .62, k * .62); p.fill(c)
            p.ell(u + 3, base - h, k * .5, k * .5); p.fill('#f7cf46')
        wrap(fl, x)
    save(name, p.arr())


def den_band():
    """Pavimento delle tane: orlo di terra battuta con sassolini e qualche filo secco (stesse misure delle cotiche d'erba)."""
    H = 176; base = 56; r = random.Random(77); p = Pic(S, H); n = noise(S, 4, 50, 78, True, 4)[1]
    X = list(range(-8, S + 9, 4)); top = [base - 3 + 7 * (n[x % S] - .5) for x in X]; low = [base + 20 + 16 * n[(x * 3 + 90) % S] for x in X]
    p.poly(list(zip(X, top)) + list(zip(X, low))[::-1]); p.src(p.lin(0, base - 6, 0, base + 36, '#d9a870', '#a87547', hexc('#7c5130', .2))); p.c.fill()
    p.poly(list(zip(X, top)), close=False); p.stroke('#f0cd96', 4.5)

    def wrap(f, x):
        for dx in (-S, 0, S):
            if -60 < x + dx < S + 60: f(x + dx)
    for i in range(34): x = r.uniform(0, S); k = r.uniform(4, 11); sd = r.randint(0, 999); wrap(lambda u: stone(p, u, base - k * .25, k, k * .72, sd, '#c4b08f', 2), x)
    for i in range(40): x = r.uniform(0, S); l = r.uniform(8, 20); sw = r.uniform(-9, 9); wrap(lambda u: p.line([(u, base), (u + sw * .4, base - l * .6), (u + sw, base - l)], '#d8b56c', 2.2), x)
    save('f2_band_3', p.arr())


def side():
    """Fianco di un taglio: l'orlo della terra, che sporge irregolare verso sinistra (il terreno è a destra di x = 40)."""
    w, h = 64, 384; p = Pic(w, h); r = random.Random(5)
    n = noise(h, 4, 70, 6, True, 4)[1]; n2 = noise(h, 4, 22, 7, True, 2)[1]
    e = [40 - (6 + 22 * n[y % h] + 9 * n2[y % h]) for y in range(-4, h + 5, 4)]; Y = list(range(-4, h + 5, 4))
    p.poly([(64, -4)] + list(zip(e, Y)) + [(64, h + 4)]); p.src(p.lin(8, 0, 64, 0, '#6b4426', '#7c5130', hexc('#8a5c38', 0))); p.c.fill()
    p.poly(list(zip(e, Y)), close=False); p.stroke('#4a2e19', 3)
    p.poly([(x + 5, y) for x, y in zip(e, Y)], close=False); p.stroke(hexc('#b98a5c', .8), 3)
    save('f2_side', p.arr())


def caps():
    """Ciuffo d'erba che ricade oltre lo spigolo (il terreno è a destra di x = 58); una per cotica."""
    for i, (top, mid, deep, tip) in enumerate(BANDS):
        r = random.Random(60 + i); p = Pic(140, 176); b = 56
        for j in range(95):
            t = r.random(); x0 = 96 - 58 * t + r.uniform(-4, 4); y0 = b + r.uniform(2, 15) + 6 * t * t; l = r.uniform(24, 58) * (.55 + .6 * t); an = -1.45 - 1.9 * t ** 1.3 + r.uniform(-.25, .25)
            dx, dy = math.cos(an) * l, math.sin(an) * l; g = l * .55 * t
            c = mix(deep, mid, r.random()) if j < 45 else mix(mid, tip, r.random())
            p.taper([(x0, y0), (x0 + dx * .55, y0 + dy * .6 + g * .1), (x0 + dx, y0 + dy + g * 1.3)], r.uniform(6, 10), .8, c)
        save('f2_cap_%d' % i, p.arr())


def ceil():
    H = 120; p = Pic(S, H); r = random.Random(12)
    n = noise(S, 4, 80, 14, True, 4)[1]; n2 = noise(S, 4, 22, 15, True, 2)[1]
    X = list(range(-8, S + 9, 4)); e = [30 + 26 * n[x % S] + 12 * n2[x % S] for x in X]

    def wrap(f, x):
        for dx in (-S, 0, S):
            if -60 < x + dx < S + 60: f(x + dx)
    for i in range(46):                                         # radici che pendono
        x = r.uniform(0, S); y = e[int((x + 8) / 4)] - 8; l = r.uniform(18, 62); s1, s2 = r.uniform(-9, 9), r.uniform(-14, 14); w = r.uniform(3, 6.5); c = r.choice(['#a97e54', '#8f6640', '#c29a6c'])
        wrap(lambda u: p.taper([(u, y), (u + s1, y + l * .5), (u + s2, y + l)], w, .8, c), x)
    p.poly([(-8, 0)] + list(zip(X, e)) + [(S + 8, 0)]); p.src(p.lin(0, 0, 0, 62, hexc('#7c5130', 0), '#7c5130', '#5a3a21')); p.c.fill()
    p.poly(list(zip(X, e)), close=False); p.stroke('#3c2514', 4)
    save('f2_ceil', p.arr())


def shades():
    a = np.zeros((256, 8, 4), np.float32); t = np.linspace(0, 1, 256)[:, None]
    a[..., :3] = np.array(hexc('#2a1408')[:3]) * 255; a[..., 3] = 150 * (t * t * (3 - 2 * t)); save('f2_shade', a)


def water():
    H = 288; r = random.Random(3); p = Pic(S, H)
    p.src(p.lin(0, 26, 0, H, hexc('#59c3dc', .93), hexc('#2f93c0', .95), hexc('#1c5f93', .98), hexc('#143f6d', 1))); X = np.arange(-8, S + 9, 4)
    y = lambda x: 26 + 5 * math.sin(6.2832 * x / S * 5) + 3.5 * math.sin(6.2832 * x / S * 9 + 1)
    p.poly([(x, y(x)) for x in X] + [(S + 8, H + 4), (-8, H + 4)]); p.c.fill()

    def wrap(f, x):
        for dx in (-S, 0, S):
            if -160 < x + dx < S + 160: f(x + dx)
    for i in range(70):
        x, q = r.uniform(0, S), r.random() ** 1.5; yy = 44 + q * 200; w = r.uniform(22, 80); al = .42 * (1 - q)
        wrap(lambda u: p.line([(u - w, yy), (u - w * .3, yy - 5), (u + w * .4, yy + 1), (u + w, yy - 2)], (.82, .97, 1, al), r.uniform(2, 4.5)), x)
    p.poly([(x, y(x) + 7) for x in X], close=False); p.stroke(hexc('#a5ecf5', .65), 6)
    p.poly([(x, y(x) + 1) for x in X], close=False); p.stroke(hexc('#f2ffff', .95), 4.5)
    save('f2_water', p.arr())


def wall():
    """Il muro di cinta attorno al portone: grandi conci chiari con l'edera, ripetibile in tutti i versi."""
    N = 768; r = random.Random(9); p = Pic(N, N); p.src('#5f5a4e'); p.c.paint()
    rows = 8; rh = N / rows
    for j in range(rows):
        x = -r.uniform(0, 90); xs = [0]
        while xs[-1] < N - 150: xs.append(xs[-1] + r.uniform(96, 176))
        xs.append(N); off = r.uniform(0, N)
        for i in range(len(xs) - 1):
            w = xs[i + 1] - xs[i]; c = shade(r.choice(['#b8ad98', '#a89d88', '#c4b9a2', '#b0a690']), r.uniform(.92, 1.06)); sd = r.randint(0, 999)
            for dx in (-N, 0):
                X = xs[i] + off + dx
                if X > N or X + w < 0: continue
                q = random.Random(sd); g = 4
                pts = [(X + g + q.uniform(0, 6), j * rh + g + q.uniform(0, 5)), (X + w / 2, j * rh + g + q.uniform(-1, 3)), (X + w - g - q.uniform(0, 6), j * rh + g + q.uniform(0, 5)), (X + w - g, j * rh + rh / 2), (X + w - g - q.uniform(0, 6), (j + 1) * rh - g - q.uniform(0, 5)), (X + w / 2, (j + 1) * rh - g), (X + g + q.uniform(0, 6), (j + 1) * rh - g - q.uniform(0, 5)), (X + g, j * rh + rh / 2)]
                p.smooth(pts, k=.55); p.src(p.lin(0, j * rh, 0, (j + 1) * rh, shade(c, 1.14), c, shade(c, .74))); p.c.fill_preserve(); p.stroke('#4b463c', 3)
                p.line([(X + 14, j * rh + 13), (X + w * .55, j * rh + 11)], shade(c, 1.32)[:3] + (.7,), 4)
                for _ in range(5): p.ell(X + q.uniform(14, w - 14), j * rh + q.uniform(22, rh - 14), q.uniform(2, 5), q.uniform(1.5, 3)); p.fill(shade(c, .80)[:3] + (.7,))
    a = grain(p.arr(), 9, 4, 9, True); q = Pic(N, N)
    for i in range(24):                                          # edera a cascata
        x, y = r.uniform(0, N), r.uniform(0, N); l = r.uniform(120, 330); sw = r.uniform(-50, 50); K = []
        for k in range(int(l / 6)):
            t = k * 6 / l
            for _ in range(3): K.append((x + sw * t + r.gauss(0, 20 * (1 - .6 * t)), y + l * t, r.uniform(13, 22), r.random(), r.uniform(0, 6.28)))
        for X, Y, s, t, an in K:
            for dx in (-N, 0, N):
                for dy in (-N, 0, N):
                    if -30 < X + dx < N + 30 and -30 < Y + dy < N + 30: leaf(q, X + dx + 2, Y + dy + 4, s, s * .85, an, (.1, .12, .08, .35)); leaf(q, X + dx, Y + dy, s, s * .85, an, mix(mix('#2f6d33', '#5fa845', t), '#a3d25f', max(0, t - .72) * 2.6))
    over(a, q.arr()); a[..., 3] = 255
    save('f2_wall', a)


BANDS = [('#8fd14c', '#6cb63c', '#458f34', '#c9ee7b'), ('#c3cf52', '#a3b13f', '#7a8a33', '#efe88b'), ('#6dba57', '#4b9a4a', '#2f7540', '#b4e07c')]

if __name__ == '__main__':
    what = sys.argv[1:] or ['soil', 'band', 'side', 'caps', 'ceil', 'shade', 'water', 'wall']
    if 'soil' in what:
        soil('f2_soil', '#6d4527', '#8b5b35', '#a87547', 3)
        soil('f2_den', '#3a2417', '#4a2f1e', '#5a3b26', 8, 20, .55, '#8d7558')
    if 'band' in what:
        band('f2_band_0', 21, *BANDS[0], flowers=('#ffffff', '#ffd6e8', '#fff3a8', '#f58fb0'))
        band('f2_band_1', 22, *BANDS[1], flowers=('#e8462f', '#e8462f', '#5b7fe0', '#ffffff'), hmax=52)
        den_band()
        band('f2_band_2', 23, *BANDS[2], flowers=('#ffffff', '#c9b2ff'), hmax=40)
    if 'side' in what: side()
    if 'caps' in what: caps()
    if 'ceil' in what: ceil()
    if 'shade' in what: shades()
    if 'water' in what: water()
    if 'wall' in what: wall()
