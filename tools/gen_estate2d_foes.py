"""Nemici della campagna d'estate 2D, da cartone animato: strisce di fotogrammi rivolti a sinistra. 128 pixel per casella."""
import sys
from est2d_kit import *

INK = '#2a1a14'


def strip(name, w, h, n, f):
    a = np.zeros((h, w * n, 4), np.float32)
    for i in range(n):
        p = Pic(w, h); f(p, i / n, i); a[:, i * w:(i + 1) * w] = p.arr()
    save(name, a)


def eye(p, x, y, r, look=(-.35, .05), lid=0.0, col='#ffffff', angry=0.0, skin='#7a3a2a'):
    p.ell(x, y, r, r * 1.12); p.fill(col, INK, max(2.2, r * .16)); X, Y = x + look[0] * r, y + look[1] * r
    p.ell(X, Y, r * .52, r * .60); p.fill('#20120e'); p.ell(X - r * .16, Y - r * .24, r * .19, r * .19); p.fill('#ffffff'); p.ell(X + r * .15, Y + r * .2, r * .09, r * .09); p.fill((1, 1, 1, .8))
    if lid or angry:
        p.c.save(); p.ell(x, y, r * 1.04, r * 1.16); p.c.clip()
        p.poly([(x - r * 1.3, y - r * 1.4), (x + r * 1.3, y - r * 1.4), (x + r * 1.3, y - r * (1.05 - 1.6 * lid) - angry * r * .55), (x - r * 1.3, y - r * (1.05 - 1.6 * lid) + angry * r * .55)]); p.fill(skin, INK, max(2, r * .16)); p.c.restore()
        p.ell(x, y, r, r * 1.12); p.stroke(INK, max(2.2, r * .16))


def leg(p, x, y, x1, y1, w, col, bend=-8):
    mx, my = (x + x1) / 2, (y + y1) / 2 + bend
    p.line([(x, y), (mx, my), (x1, y1)], INK, w + 5); p.line([(x, y), (mx, my), (x1, y1)], col, w)


def gait(t, k, n): return (t + k / n) % 1.0


def beetle(p, t, i, flat=False):
    """Cervo volante bonaccione: mandibole, corazza lucida, passo a sei zampe."""
    g = 118; bob = 3 * math.sin(t * 12.566)
    if flat: p.c.translate(0, 74); p.c.scale(1, .42)
    for k in range(3):
        a = gait(t, k * 1.5, 3); lift = max(0, math.sin(a * 6.283)) * 9; sx = 13 * math.cos(a * 6.283); X = 62 + k * 27; leg(p, X, 88, X - 6 + sx, g - lift, 7, '#5b2a1a')
    P = [(36, 84 + bob), (44, 44 + bob), (84, 22 + bob), (128, 36 + bob), (146, 74 + bob), (134, 98 + bob), (84, 104 + bob), (46, 100 + bob)]
    p.smooth(P, k=.62); p.src(p.rad(74, 44 + bob, 104, '#ff9a5c', '#d9542c', '#8f2a1a')); p.c.fill_preserve(); p.stroke(INK, 5)
    p.line([(76, 24 + bob), (92, 60 + bob), (94, 101 + bob)], '#6b1d12', 4.5); p.line([(98, 36 + bob), (118, 46 + bob), (128, 66 + bob)], (1, .85, .7, .75), 6)
    for x, y, r in ((112, 74, 8), (74, 74, 7), (106, 92, 5)): p.ell(x, y + bob, r, r * .85); p.fill('#7a2016')
    p.smooth([(14, 78 + bob), (20, 54 + bob), (44, 46 + bob), (62, 60 + bob), (62, 88 + bob), (38, 98 + bob)], k=.62); p.src(p.rad(32, 60 + bob, 46, '#a55738', '#6b2c1c')); p.c.fill_preserve(); p.stroke(INK, 5)
    o = 4 * math.sin(t * 6.283)
    for d, y in ((-1, 60), (1, 82)): p.taper([(18, y + bob), (-0 + 4, y + bob + d * (12 + o)), (4, y + bob + d * (3 + o) - 6)], 11, 2.5, '#c97a4a', INK, 3)
    eye(p, 34, 64 + bob, 13, (-.35, .1), 0, angry=.55, skin='#6b2c1c'); eye(p, 52, 62 + bob, 11, (-.4, .1), 0, angry=-.2, skin='#6b2c1c')
    p.line([(26, 88 + bob), (36, 91 + bob), (47, 87 + bob)], INK, 3.5)


def hog(p, t, i, curl=False):
    """Riccio: muso tondo, naso che spunta, aculei a ciuffi."""
    r = random.Random(4); g = 118; bob = 2.5 * math.sin(t * 12.566); cx, cy = 92, 74 + bob
    if not curl:
        for k in range(4):
            a = gait(t, k * 2, 4); X = (58, 78, 112, 132)[k]; leg(p, X, 96, X + 10 * math.cos(a * 6.283), g - 7 * max(0, math.sin(a * 6.283)), 10, '#c99468', 0)
    S = []
    for ring, (n, q) in enumerate(((21, .96), (20, .80), (17, .62), (13, .43), (9, .24), (6, .08))):
        for j in range(n):
            a = -math.pi * 1.16 + (math.pi * 1.36) * j / (n - 1) if not curl else j * 6.283 / n
            S.append((ring, a + r.uniform(-.06, .06), q, r.uniform(.88, 1.12)))
    if not curl: p.smooth([(40, 104 + bob), (38, 72 + bob), (70, 44 + bob), (116, 42 + bob), (150, 74 + bob), (142, 104 + bob)], k=.62); p.fill('#5a3d2c')
    else: p.ell(cx, cy, 48, 46); p.fill('#5a3d2c')
    for ring, a, q, m in S:
        x, y = cx + 4 + 58 * q * math.cos(a), cy + 10 * (not curl) + 50 * q * math.sin(a); L = 25 * m; an = a + (.5 if not curl else .3) * (1 if math.cos(a) > -2 else 1)
        c = mix('#6b4a36', '#e2c39a', .22 + .12 * ring + .12 * r.random()); p.poly([(x + 7 * math.cos(an + 1.57), y + 7 * math.sin(an + 1.57)), (x + L * math.cos(an), y + L * math.sin(an)), (x + 7 * math.cos(an - 1.57), y + 7 * math.sin(an - 1.57))]); p.fill(c, INK, 2.4)
    if curl: return
    p.smooth([(6, 90 + bob), (24, 74 + bob), (42, 60 + bob), (66, 66 + bob), (72, 92 + bob), (54, 108 + bob), (26, 104 + bob)], k=.62); p.src(p.rad(40, 74 + bob, 48, '#ffe3bf', '#e0aa7a')); p.c.fill_preserve(); p.stroke(INK, 4.5)
    p.ell(8, 88 + bob, 8.5, 7.5); p.fill('#33201a', INK, 2); p.ell(5.5, 85 + bob, 2.4, 2); p.fill('#ffffff'); p.ell(62, 62 + bob, 11, 12); p.fill('#d79d72', INK, 4)
    eye(p, 38, 80 + bob, 9.5, (-.35, 0), 0, angry=.5, skin='#e0aa7a'); p.line([(20, 100 + bob), (30, 103 + bob), (40, 99 + bob)], INK, 3.2); p.ell(50, 95 + bob, 7, 5); p.fill('#f59a86')


def bee(p, t, i, flat=False):
    """Ape panciuta; le ali battono."""
    if flat: p.c.translate(0, 70); p.c.scale(1, .42)
    f = math.sin(t * 6.283); y0 = 2 * math.cos(t * 6.283)
    for x, a, L in ((86, -2.0 + .55 * f, 62), (102, -1.35 + .55 * f, 66)):
        P = [(x, 52), (x + L * .55 * math.cos(a - .42), 52 + L * .55 * math.sin(a - .42)), (x + L * math.cos(a), 52 + L * math.sin(a)), (x + L * .6 * math.cos(a + .45), 52 + L * .6 * math.sin(a + .45))]; p.smooth(P, k=.62); p.fill((.86, .96, 1, .82), '#5d7d96', 3.5)
    p.poly([(140, 80 + y0), (160, 84 + y0), (140, 92 + y0)]); p.fill(INK)
    B = [(38, 84 + y0), (48, 52 + y0), (88, 44 + y0), (130, 58 + y0), (146, 84 + y0), (126, 106 + y0), (82, 112 + y0), (48, 104 + y0)]
    p.smooth(B, k=.62); p.src(p.rad(76, 62 + y0, 90, '#fff08a', '#ffc83a', '#e08a1c')); p.c.fill_preserve(); p.c.save(); p.c.clip()
    for x in (84, 110, 134): p.taper([(x, 40 + y0), (x + 7, 80 + y0), (x, 116 + y0)], 15, 15, '#4a2a16')
    p.line([(60, 56 + y0), (84, 50 + y0), (112, 56 + y0)], (1, 1, 1, .6), 6); p.c.restore(); p.smooth(B, k=.62); p.stroke(INK, 5)
    for x, a in ((40, -2.2), (56, -1.7)): p.line([(x, 54 + y0), (x + 16 * math.cos(a), 54 + y0 + 18 * math.sin(a)), (x + 28 * math.cos(a) - 5, 54 + y0 + 24 * math.sin(a))], INK, 4); p.ell(x + 28 * math.cos(a) - 5, 54 + y0 + 24 * math.sin(a), 5, 5); p.fill(INK)
    eye(p, 45, 76 + y0, 13, (-.35, .1), angry=.7, skin='#ffc83a'); eye(p, 67, 74 + y0, 13, (-.4, .1), angry=-.5, skin='#ffc83a'); p.line([(48, 98 + y0), (57, 95 + y0), (66, 98 + y0)], INK, 3.5)
    for x in (72, 92): leg(p, x, 106 + y0, x + 5, 120 + y0, 4, INK, 0)


def hornet(p, t, i, dive=False):
    """Calabrone: slanciato, pungiglione in vista, ali a riposo o in picchiata."""
    f = math.sin(t * 6.283); y0 = 2 * math.cos(t * 6.283)
    if dive: p.c.translate(96, 70); p.c.rotate(-.55); p.c.translate(-96, -70)
    for a, L in ((-1.05 + .5 * f, 84), (-.65 + .5 * f, 78)):
        P = [(92, 54), (92 + L * .55 * math.cos(a - .30), 54 + L * .55 * math.sin(a - .30)), (92 + L * math.cos(a), 54 + L * math.sin(a)), (92 + L * .6 * math.cos(a + .32), 54 + L * .6 * math.sin(a + .32))]; p.smooth(P, k=.62); p.fill((1, .93, .78, .82), '#8a5a2a', 3.5)
    B = [(112, 66 + y0), (134, 54 + y0), (162, 66 + y0), (180, 96 + y0), (150, 100 + y0), (120, 88 + y0)]
    p.poly([(168, 90 + y0), (190, 122 + y0), (176, 88 + y0)]); p.fill(INK); p.smooth(B, k=.62); p.src(p.lin(112, 50, 170, 104, '#ffb63a', '#f0761c', '#a83c10')); p.c.fill_preserve(); p.c.save(); p.c.clip()
    for x in (132, 150, 168): p.taper([(x + 6, 46 + y0), (x + 2, 76 + y0), (x - 10, 106 + y0)], 10, 10, '#3a1a12')
    p.c.restore(); p.smooth(B, k=.62); p.stroke(INK, 5)
    p.ell(94, 70 + y0, 25, 21); p.src(p.rad(86, 60 + y0, 32, '#8a4a26', '#3f1c10')); p.c.fill_preserve(); p.stroke(INK, 5)
    p.smooth([(26, 74 + y0), (34, 44 + y0), (62, 40 + y0), (80, 62 + y0), (70, 90 + y0), (40, 94 + y0)], k=.62); p.src(p.rad(48, 54 + y0, 44, '#ffd05a', '#f0861c')); p.c.fill_preserve(); p.stroke(INK, 5)
    for x, a in ((40, -2.4), (54, -2.0)): p.line([(x, 46 + y0), (x + 22 * math.cos(a), 46 + y0 + 20 * math.sin(a)), (x + 40 * math.cos(a), 44 + y0 + 22 * math.sin(a))], INK, 4)
    eye(p, 40, 66 + y0, 14, (-.3, .15), angry=1.0, skin='#f0861c'); eye(p, 62, 63 + y0, 12, (-.35, .15), angry=-.6, skin='#f0861c')
    p.poly([(30, 86 + y0), (22, 100 + y0), (38, 91 + y0)]); p.fill('#fff3d8', INK, 3); p.poly([(42, 91 + y0), (40, 106 + y0), (52, 91 + y0)]); p.fill('#fff3d8', INK, 3)
    for x in (86, 100): p.line([(x, 88 + y0), (x + 4, 104 + y0), (x + 14, 114 + y0)], INK, 5)


def hopper(p, t, i, kind=0):
    """Cavalletta: 0-1 a terra (respira), 2 in salto, 3 schiacciata."""
    G = 124; air = i == 2
    if i == 3: p.c.translate(0, 76); p.c.scale(1, .40)
    dy = -14 if air else (2 if i == 1 else 0); rot = -.30 if air else 0
    p.c.save(); p.c.translate(84, 84 + dy); p.c.rotate(-rot); p.c.translate(-84, -84)
    if air: leg(p, 100, 84, 158, 116, 9, '#4f9a34', 14); leg(p, 158, 116, 172, 96, 6, '#4f9a34', 0)
    else: leg(p, 104, 88, 142, 48, 13, '#5fae3c', 0); leg(p, 142, 48, 152, G - dy, 7, '#4f9a34', 0)
    for x in (50, 70): leg(p, x, 94, x - (14 if air else 6), (116 if air else G - dy), 6, '#4f9a34', 2)
    B = [(26, 78), (40, 52), (74, 50), (124, 68), (160, 88), (124, 100), (74, 106), (38, 102)]; p.smooth(B, k=.62); p.src(p.lin(0, 48, 0, 108, '#c9f26a', '#7cc944', '#3f8f34')); p.c.fill_preserve(); p.stroke(INK, 5)
    p.smooth([(66, 60), (112, 66), (166, 84), (118, 88), (74, 78)], k=.62); p.fill('#a5de52', '#3a7a2c', 3.5); p.line([(76, 67), (118, 75), (152, 83)], '#3a7a2c', 2.5)
    for a in (-2.25, -1.8): p.line([(42, 54), (42 + 26 * math.cos(a), 54 + 26 * math.sin(a)), (42 + 50 * math.cos(a + .35), 54 + 42 * math.sin(a + .35))], INK, 3.5)
    eye(p, 40, 68, 14, (-.35, .05), angry=.35, skin='#7cc944'); eye(p, 60, 66, 11, (-.4, .05), angry=-.2, skin='#7cc944'); p.line([(30, 92), (40, 96), (54, 91)], INK, 3.5)
    p.ell(55, 87, 6, 4.5); p.fill('#f2a26a'); p.c.restore()


def shell(p, x, y, k, closed=False):
    p.ell(x, y, 46 * k, 43 * k); p.src(p.rad(x - 14 * k, y - 18 * k, 66 * k, '#ffd9a0', '#e08a4c', '#8f3f26')); p.c.fill_preserve(); p.stroke(INK, 5)
    P = [(x + (40 - 37 * u) * k * math.cos(.6 + u * 12.6), y + (37 - 34 * u) * k * math.sin(.6 + u * 12.6)) for u in np.linspace(0, 1, 46)]; p.line(P, '#8a3a22', 6 * k); p.line([(a - 2, b - 2.5) for a, b in P[4:30]], (1, .9, .7, .6), 2.5 * k)
    p.line([(x - 26 * k, y - 26 * k), (x - 8 * k, y - 34 * k)], (1, 1, 1, .8), 6 * k)


def snail(p, t, i, bare=False):
    """Lumaca: il piede si allunga e si accorcia."""
    e = math.sin(t * 6.283) * 5; G = 124
    P = [(16 - e, 100), (22 - e, 74), (42 - e, 72), (54, 92), (100, 98), (150 + e, 114), (160 + e, G), (20 - e, G), (10 - e, 116)]; p.smooth(P, k=.62); p.src(p.lin(0, 70, 0, G, '#ffe9a8', '#e8be6a', '#b8843c')); p.c.fill_preserve(); p.stroke(INK, 5)
    for x in range(44, 146, 17): p.ell(x + e * .4, 116, 4, 3); p.fill('#b8843c')
    if bare: p.smooth([(58, 94), (84, 74), (120, 84), (140, 108)], close=False); p.stroke(INK, 5); p.smooth([(58, 96), (84, 77), (118, 87), (138, 110), (100, 108)], k=.62); p.fill('#f6d58a')
    else: shell(p, 96, 70, 1.0)
    for x, a in ((24 - e, -2.0), (42 - e, -1.35)): X, Y = x + 34 * math.cos(a), 78 + 40 * math.sin(a); p.line([(x, 78), (X, Y)], INK, 11); p.line([(x, 78), (X, Y)], '#f2d083', 6); eye(p, X, Y, 11, (-.35, .1), lid=.0 if bare else .30, skin='#e8be6a')
    p.line([(16 - e, 100), (26 - e, 105), (38 - e, 101)], INK, 3.5); p.ell(42 - e, 96, 6, 4); p.fill('#f0956a')


def snails(p, t, i):
    if i < 4: snail(p, i / 4, i)
    elif i == 4: shell(p, 88, 80, 1.0); p.ell(60, 114, 20, 9); p.fill('#5b2c18', INK, 3)
    elif i < 7: snail(p, (i - 5) / 2, i, True)
    else: p.c.translate(0, 78); p.c.scale(1, .38); snail(p, 0, 0, True)


def mole(p, t, i):
    """Talpa: 0 mucchio di terra, 1 il muso, 2-3 fuori (guarda, urla), 4 lancia la zolla, 5 stordita."""
    G = 150; up = (0, .45, 1, 1, 1, .35)[i]; w = 170
    if up > 0:
        p.c.save(); p.c.rectangle(0, 0, w, G - 8); p.c.clip(); y = G - 8 - 104 * up; cx = 85
        P = [(cx - 46, G + 30), (cx - 47, y + 50), (cx - 28, y + 8), (cx, y), (cx + 28, y + 8), (cx + 47, y + 50), (cx + 46, G + 30)]; p.smooth(P, k=.62); p.src(p.rad(cx - 14, y + 34, 92, '#8f7fa0', '#5a4c70', '#33284a')); p.c.fill_preserve(); p.stroke(INK, 5)
        p.smooth([(cx - 26, G + 20), (cx - 28, y + 76), (cx, y + 62), (cx + 28, y + 76), (cx + 26, G + 20)], k=.62); p.fill('#cdbfd8')
        p.ell(cx - 10, y + 46, 25, 18); p.fill('#e8d6e4', INK, 3.5); p.ell(cx - 22, y + 37, 12, 9.5); p.fill('#ff8fa0', INK, 3.5); p.ell(cx - 26, y + 34, 3.5, 2.6); p.fill('#ffffff')
        if i == 5:
            for X in (cx - 20, cx + 14): p.line([(X - 7, y + 14), (X + 7, y + 26)], INK, 4); p.line([(X + 7, y + 14), (X - 7, y + 26)], INK, 4)
        else:
            eye(p, cx - 22, y + 20, 10, (-.35, .1), angry=.6, skin='#5a4c70'); eye(p, cx + 12, y + 20, 10, (-.45, .1), angry=-.6, skin='#5a4c70')
            p.line([(cx - 32, y + 20), (cx - 12, y + 20)], '#d9a13a', 0.1)
        if i in (3, 4): p.ell(cx - 6, y + 57, 11, 9 if i == 3 else 12); p.fill('#7a2030', INK, 3.5); p.rrect(cx - 11, y + 49, 11, 8, 2); p.fill('#ffffff', INK, 2)
        elif i == 2: p.line([(cx - 16, y + 58), (cx - 5, y + 62), (cx + 7, y + 57)], INK, 3.5)
        for d in (-1, 1):
            hx, hy = (cx + d * 48, G - 24) if not (i == 4 and d < 0) else (cx - 52, y + 6)
            if up == 1: leg(p, cx + d * 40, y + 62, hx, hy, 15, '#6f6088', 0)
            p.ell(hx, hy, 17, 14); p.fill('#ffb6b0', INK, 4); [p.taper([(hx + q * 9 - 4 * d, hy + 3), (hx + q * 11 - 5 * d, hy + 16)], 7, 2, '#fff6e6', INK, 2) for q in (-1, 0, 1)]
        p.c.restore()
    r = random.Random(3)
    p.smooth([(8, G + 6), (26, G - 14), (54, G - 25 + 8 * (i > 1)), (86, G - 29 + 14 * (i > 1)), (118, G - 25 + 8 * (i > 1)), (146, G - 14), (164, G + 6)], k=.62); p.src(p.lin(0, G - 30, 0, G + 6, '#b98050', '#7c5130', '#5a3a21')); p.c.fill_preserve(); p.stroke(INK, 4.5)
    for _ in range(13): x, y = r.uniform(26, 146), G - r.uniform(-1, 15); p.ell(x, y, r.uniform(3, 8), r.uniform(3, 6)); p.fill(mix('#6b4426', '#c99264', r.random()))


def fish(p, t, i):
    """Luccio che salta fuori dal lago, muso in su (0) o in giù (1)."""
    if i == 1: p.c.translate(0, 190); p.c.scale(1, -1)
    p.poly([(62, 150), (28, 186), (66, 174), (104, 186), (72, 150)]); p.fill('#e8803a', INK, 5); p.poly([(94, 84), (122, 112), (92, 124)]); p.fill('#e8803a', INK, 4.5)
    B = [(66, 6), (94, 44), (98, 92), (78, 156), (56, 156), (36, 96), (36, 46)]; p.smooth(B, k=.62); p.src(p.lin(30, 0, 100, 0, '#d9f7e6', '#6fc7a8', '#23756e')); p.c.fill_preserve(); p.stroke(INK, 5)
    for x, y, r in ((82, 86, 7), (84, 112, 6), (72, 100, 5), (74, 128, 5), (84, 64, 5)): p.ell(x, y, r, r); p.fill('#1f665f')
    p.poly([(52, 22), (66, 4), (82, 24), (74, 40), (58, 40)]); p.fill('#7a2030', INK, 4); [p.poly([(x, y), (x + 5, y + d), (x + 9, y)]) or p.fill('#ffffff') for x, y, d in ((56, 25, 9), (66, 24, 9), (60, 39, -8), (68, 39, -8))]
    eye(p, 50, 56, 12, (.1, -.35), angry=.4, skin='#6fc7a8'); eye(p, 78, 56, 11, (.1, -.35), angry=-.4, skin='#6fc7a8')


def cone(p, t, i):
    """Pigna pronta a cadere."""
    p.line([(60, 0), (60, 20)], '#5a3a21', 8)
    for j in range(7):
        y = 100 - j * 13; w = 40 * math.sin(math.pi * min(1, (.18 + .74 * (1 - j / 7)))) + 8
        for k in range(-2, 3): x = 60 + k * w * .42; leaf(p, x, y - 16, 30, 24, 1.57 + k * .12, INK); leaf(p, x, y - 15, 26, 19, 1.57 + k * .12, mix('#8a4f2a', '#e0a062', .5 - .16 * abs(k) + .05 * j))
    eye(p, 48, 60, 9, (-.1, .3), angry=.6, skin='#8a4f2a'); eye(p, 72, 60, 9, (-.3, .3), angry=-.6, skin='#8a4f2a')


def minis():
    p = Pic(72, 60); p.c.scale(.40, .40); p.c.translate(0, 20); bee(p, .1, 0); save('f2_mini_0', p.arr()); p = Pic(72, 60); p.c.scale(.40, .40); p.c.translate(0, 20); bee(p, .6, 1); save('f2_mini_1', p.arr())
    p = Pic(64, 60); r = random.Random(4); p.smooth([(8, 34), (18, 12), (42, 8), (56, 28), (48, 50), (20, 52)], k=.62); p.src(p.rad(26, 20, 40, '#c99264', '#7c5130', '#4a2e19')); p.c.fill_preserve(); p.stroke(INK, 4); p.ell(26, 22, 5, 4); p.fill('#dcae80'); save('f2_clod', p.arr())
    p = Pic(200, 150)
    for x, t, w in ((40, -.62, 15), (62, -.34, 19), (86, -.12, 22), (112, .10, 22), (138, .33, 19), (160, .62, 15)): p.taper([(100 + (x - 100) * .55, 148), (x + t * 30, 96), (x + t * 92, 36 + 40 * abs(t))], w, 3, p.lin(0, 30, 0, 148, '#ffffff', '#c9f1fb', '#6fc9e4'))
    for _ in range(26): x = r.uniform(12, 188); y = 14 + abs(x - 100) * .55 + r.uniform(-10, 46); k = r.uniform(2.5, 6.5); p.ell(x, y, k, k * 1.15); p.fill('#e9fbff'); p.ell(x - k * .3, y - k * .3, k * .35, k * .35); p.fill('#ffffff')
    save('f2_splash', p.arr())


if __name__ == '__main__':
    strip('f2_beetle', 160, 128, 7, lambda p, t, i: beetle(p, i / 6, i, i == 6))
    strip('f2_hog', 186, 140, 7, lambda p, t, i: p.c.translate(2, 12) or hog(p, i / 6, i, i == 6))
    strip('f2_bee', 168, 148, 5, lambda p, t, i: p.c.translate(0, 20) or bee(p, i / 4, i, i == 4))
    strip('f2_hornet', 210, 176, 6, lambda p, t, i: p.c.translate(4, 28) or hornet(p, (i % 4) / 4 if i < 4 else (i - 4) / 2, i, i >= 4))
    strip('f2_hopper', 190, 150, 4, lambda p, t, i: p.c.translate(4, 20) or hopper(p, t, i))
    strip('f2_snail', 190, 136, 8, lambda p, t, i: p.c.translate(12, 8) or snails(p, t, i))
    strip('f2_mole', 170, 156, 6, mole)
    strip('f2_fish', 132, 190, 2, fish)
    strip('f2_cone', 120, 116, 1, cone)
    minis()
