"""Oggetti della campagna d'estate 2D: alberi, passerelle, mulino, zattere, fiori. 96 pixel per casella."""
import sys
from est2d_kit import *

OAK = ('#2f6a2c', '#55983a', '#8dc44b', '#cdea74')
BUSH = ('#2f7033', '#58a23f', '#93cc50', '#d2ee7e')
WARM = ('#5f7a2a', '#96a838', '#cfc44e', '#f4e888')


def bark(p, pts, w0, w1, c='#7a5636', seed=1, knots=2):
    """Tronco o ramo: ombra a destra, luce a sinistra, venature."""
    P = np.array(pts, float); d = np.gradient(P, axis=0); d /= np.maximum(1e-6, np.hypot(d[:, 0], d[:, 1]))[:, None]
    N = np.stack([-d[:, 1], d[:, 0]], 1); W = np.linspace(w0, w1, len(P))
    p.taper([tuple(q) for q in P], w0 + 5, w1 + 4, shade(c, .42)); p.taper([tuple(q) for q in P], w0, w1, shade(c, .80))
    sg = -1 if N[len(P) // 2][0] > 0 else 1
    if abs(N[len(P) // 2][0]) < .35: sg = 1 if N[len(P) // 2][1] < 0 else -1
    p.taper([tuple(q + n * sg * w * .14) for q, n, w in zip(P, N, W)], w0 * .70, w1 * .70, c)
    p.taper([tuple(q + n * sg * w * .30) for q, n, w in zip(P, N, W)], w0 * .26, w1 * .26, shade(c, 1.25))
    r = random.Random(seed)
    for i in range(int(max(w0, w1) / 5)):
        o = r.uniform(-.42, .42); a, b = sorted((r.random(), r.random()))
        if b - a < .12: b = min(1, a + .25)
        ts = np.linspace(a, b, 6); Q = [tuple(np.array([np.interp(t, np.linspace(0, 1, len(P)), P[:, k] + N[:, k] * W * (o + .04 * math.sin(t * 19 + i))) for k in (0, 1)])) for t in ts]
        p.line(Q, shade(c, .55)[:3] + (.75,), r.uniform(1.5, 3.2))


def tree():
    w, h = 470, 860; p = Pic(w, h); cx = 235
    for a, l, k in ((-1.0, 190, 40), (-.45, 120, 44), (.5, 130, 44), (1.05, 185, 38)):         # radici
        bark(p, [(cx + a * 40, h - 120), (cx + a * 80, h - 50), (cx + a * l, h - 8)], 62, 9, seed=int(l))
    bark(p, [(cx - 60, 330), (cx - 110, 230), (cx - 190, 120)], 62, 26, seed=5); bark(p, [(cx + 55, 300), (cx + 120, 200), (cx + 195, 70)], 58, 24, seed=6); bark(p, [(cx, 300), (cx + 12, 150), (cx + 2, 10)], 78, 34, seed=7)
    bark(p, [(cx + 4, h - 10), (cx - 6, h - 220), (cx + 6, 470), (cx - 4, 300), (cx, 230)], 178, 118, seed=8)
    p.ell(cx - 18, 560, 27, 38); p.fill('#3a2415'); p.ell(cx - 18, 560, 31, 43); p.stroke('#a37a4f', 7); p.ell(cx - 14, 567, 20, 28); p.fill('#24140b')
    save('f2_trunk', grain(p.arr(), 6, 3, 8))
    save('f2_crown_0', crown(900, 620, 71, OAK, 15, 5200, 25))
    save('f2_crown_1', crown(560, 420, 72, OAK, 10, 2900, 23))


def bushes():
    for i, (w, h, pal) in enumerate(((330, 230, BUSH), (250, 180, BUSH), (300, 210, WARM))):
        a = crown(w, h, 80 + i, pal, 8, 1300, 19); al = np.zeros((h, w, 4), np.float32); over(al, a, 0, int(h * .16)); al[-3:, :, 3] = 0
        if i == 2:
            q = Pic(w, h); r = random.Random(4)
            for _ in range(26):
                x, y = w / 2 + r.gauss(0, w * .19), h * .60 + r.gauss(0, h * .14); q.ell(x + 1, y + 2, 7, 7); q.fill((.2, .05, .05, .5)); q.ell(x, y, 6.5, 6.5); q.fill('#c5304a'); q.ell(x - 2, y - 2, 2, 2); q.fill('#ffd0d8')
            over(al, q.arr())
        save('f2_bush_%d' % i, al)


def flower(p, x, y, h, kind, r):
    st = '#4a8a38'
    if kind == 0:                                             # margherite
        p.line([(x, y), (x + 2, y - h * .5), (x + 4, y - h)], st, 4)
        for j in range(12): a = j * .5236; leaf(p, x + 4 + 3 * math.cos(a), y - h + 3 * math.sin(a), 17, 8, a, '#ffffff' if j % 2 else '#e9eef8')
        p.ell(x + 4, y - h, 7, 7); p.fill('#f8c63a', '#cf8f1f', 1.5)
    elif kind == 1:                                           # papaveri
        p.line([(x, y), (x - 3, y - h * .5), (x + 2, y - h)], st, 3.5)
        for dx, dy, k in ((-9, -3, 13), (9, -3, 13), (0, 4, 13), (0, -7, 12)): p.ell(x + 2 + dx, y - h + dy, k, k * .9); p.fill(p.rad(x + 2 + dx - 3, y - h + dy - 5, k * 1.4, '#ff6b4a', '#d92f22'))
        p.ell(x + 2, y - h, 5, 5); p.fill('#3a1a1a')
    elif kind == 2:                                           # fiordalisi e lavanda
        p.line([(x, y), (x + 1, y - h)], st, 3.5)
        for j in range(9): p.ell(x + 1 + (6 if j % 2 else -6) * (1 - j / 14), y - h * (.55 + .05 * j), 7 - j * .3, 6 - j * .3); p.fill(mix('#6a58c9', '#a79cf2', (j % 3) / 2))
    else:                                                     # girasole
        p.taper([(x, y), (x - 4, y - h * .5), (x + 3, y - h)], 10, 7, '#4f8f36', '#2f6126', 2)
        for t, d in ((.35, 1), (.55, -1)): leaf(p, x - 2, y - h * t, 44, 30, -.5 if d > 0 else 3.6, '#5ea33f')
        for ring, c, L, n in ((0, '#e79a1c', 40, 16), (.2, '#ffcf33', 36, 16)):
            for j in range(n): a = j * 6.2832 / n + ring; leaf(p, x + 3 + 12 * math.cos(a), y - h + 12 * math.sin(a), L - 8, 15, a, c)
        p.ell(x + 3, y - h, 21, 21); p.fill(p.rad(x - 2, y - h - 6, 24, '#8a5a2a', '#4d2c12')); r2 = random.Random(3)
        for _ in range(34): a, q = r2.random() * 6.28, 18 * math.sqrt(r2.random()); p.ell(x + 3 + q * math.cos(a), y - h + q * math.sin(a), 1.8, 1.8); p.fill('#c08a45' if r2.random() < .5 else '#2c180a')


def flowers():
    r = random.Random(2)
    for k in range(4):
        w, h = (150, 220) if k == 3 else (190, 110); p = Pic(w, h)
        for i in range(22): x = r.uniform(18, w - 18); l = r.uniform(18, 40); p.taper([(x, h), (x + r.uniform(-5, 5), h - l * .6), (x + r.uniform(-12, 12), h - l)], 6, 1, mix('#4f9a38', '#9fd257', r.random()))
        if k == 3: flower(p, 78, h, 160, 3, r)
        else:
            for i in range(7): flower(p, 22 + i * 24 + r.uniform(-6, 6), h, r.uniform(44, 84), k, r)
        save('f2_flowers_%d' % k, p.arr())
    p = Pic(300, 250)                                          # spighe di grano
    for layer, (c0, c1) in enumerate((('#b98a2c', '#d9ab42'), ('#d3a53c', '#efcb62'), ('#e3b94a', '#ffe58f'))):
        for i in range(20):
            x = r.uniform(24, 276); l = r.uniform(105, 165) - layer * 12; sw = r.uniform(4, 26); tx, ty = x + sw, 250 - l
            p.line([(x, 250), (x + sw * .3, 250 - l * .5), (tx, ty)], c0, 3)
            for j in range(7): t = j / 7; leaf(p, tx + sw * .10 * j, ty + 4 - j * 5.0, 12, 7, -1.57 + (.75 if j % 2 else -.55), mix(c0, c1, .4 + .6 * r.random()))
            for j in range(4): p.line([(tx + j * 2, ty - 10), (tx + 8 + j * 5, ty - 44)], c1[:7], 1.1)
    save('f2_wheat', p.arr())
    p = Pic(200, 220)                                          # canne e tife
    for i in range(16):
        x = r.uniform(24, 176); l = r.uniform(90, 200); sw = r.uniform(-26, 26); p.taper([(x, 220), (x + sw * .3, 220 - l * .5), (x + sw, 220 - l)], 10, 1, mix('#3f8a42', '#94c95a', r.random()))
    for x, l in ((60, 170), (112, 195), (150, 150)): p.line([(x, 220), (x + 3, 220 - l)], '#5d9a45', 4); p.rrect(x - 5, 220 - l - 8, 15, 48, 7); p.fill(p.lin(x - 5, 0, x + 12, 0, '#a86a34', '#6e3f1c'), '#4a2811', 2)
    save('f2_reeds', p.arr())
    p = Pic(220, 150)                                          # felci
    for a in np.linspace(-2.75, -.4, 9):
        L = 92 + 26 * math.sin(-a); P = [(110 + math.cos(a) * L * t, 146 + math.sin(a) * L * t + 34 * t * t * abs(math.cos(a))) for t in np.linspace(0, 1, 13)]
        c = mix('#2f7a38', '#7fc050', random.Random(int(a * 99)).random())
        for i in range(1, 13):
            k = 25 * (1 - i / 13.5)
            for sd in (-1, 1): leaf(p, P[i][0], P[i][1], k, 8, a + sd * 1.05, c)
        p.line(P, shade(c, .7), 2.4)
    save('f2_fern', p.arr())


def rings(p, x, y, rx, ry):
    p.ell(x, y, rx, ry); p.fill('#ecd2a0', '#6e4a2a', 4)
    for i, k in enumerate((.78, .56, .34, .14)): p.ell(x + rx * .04, y, rx * k, ry * k); p.stroke('#c79a5f' if i % 2 else '#b98850', 2.2)


def sheets():
    """Passerelle a quattro caselle (sinistra, due centrali, destra) alte 1,5; il piano sta a 34 pixel dall'alto."""
    y = 34; H = 144
    # tronco coricato
    p = Pic(384, H); bark(p, [(-500, y + 27), (-100, y + 27), (300, y + 27), (700, y + 27)], 56, 56, '#8a6240', 3); bark(p, [(-60, y + 27), (100, y + 27), (260, y + 27), (440, y + 27)], 56, 56, '#8a6240', 4); q = Pic(384, H)
    a = p.arr(); m = a[:, 96:288].copy(); out = np.zeros((H, 384, 4), np.float32); out[:, 96:288] = m; out[:, :96] = a[:, :96]; out[:, 288:] = a[:, 288:]
    r = random.Random(5)
    for x0 in range(0, 384, 1):
        if r.random() < .75: x = x0; q.taper([(x, y + 7), (x + r.uniform(-3, 3), y - r.uniform(2, 11))], 5, 1, mix('#4f9a3a', '#a5d65c', r.random()))
    q.poly([(10, y + 12), (10, y - 1), (376, y - 1), (376, y + 12)]); q.fill('#6fb044')
    for x in range(12, 376, 5): l = r.uniform(5, 17); q.taper([(x, y + 9), (x + r.uniform(-2, 2), y + 9 + l)], 7, 1.5, mix('#4b9238', '#78b94a', r.random()))
    over(out, q.arr()); e = Pic(384, H); rings(e, 18, y + 27, 13, 28); m = np.ones((H, 384), np.float32); m[:, :14] = 0; m[:, 370:] = 0; out[..., 3] *= m; over(out, e.arr()); e = Pic(384, H); rings(e, 366, y + 27, 13, 28); over(out, e.arr()); save('f2_log', out)
    # assito: tavole su due travi, coi pali disegnati a parte
    p = Pic(384, H); p.rrect(0, y + 20, 384, 13, 2); p.fill('#5d3f25', '#3a2616', 2)
    for i in range(12):
        x = i * 32; c = shade('#b98a57', r.uniform(.88, 1.10)); d = r.uniform(-1.5, 1.5); p.rrect(x + 1.5, y - 1 + d, 29, 21, 4); p.fill(p.lin(0, y, 0, y + 20, shade(c, 1.22), c, shade(c, .74)), '#5a3b22', 2.4)
        p.line([(x + 6, y + 6 + d), (x + 24, y + 5 + d)], shade(c, .72)[:3] + (.8,), 1.5); p.line([(x + 8, y + 12 + d), (x + 20, y + 12.5 + d)], shade(c, .72)[:3] + (.7,), 1.3); p.ell(x + 16, y + 9 + d, 1.8, 1.8); p.fill('#4a3524')
    save('f2_plank', p.arr())
    # ramo frondoso
    p = Pic(384, H); bark(p, [(6, y + 22), (120, y + 17), (260, y + 17), (384, y + 22)], 14, 34, '#7a5636', 9); B = p.arr(); L = Pic(384, H)
    for k in range(560):
        x = r.uniform(4, 380); yy = y + 22 + r.gauss(0, 15) + 12 * math.sin(x * .05); t = max(0, min(1, .55 - (yy - y - 14) / 50 + r.uniform(-.2, .2)))
        if yy < y - 2: yy = y + r.uniform(0, 6)
        leaf(L, x, yy, r.uniform(15, 26), r.uniform(9, 14), r.uniform(-3.1, 3.1), mix(mix(OAK[0], OAK[1], min(1, t * 2)), OAK[2], max(0, t * 2 - 1)))
    for x in np.arange(2, 380, 9): leaf(L, x, y + 5, r.uniform(16, 24), 12, r.uniform(-.35, .25), mix(OAK[2], OAK[3], r.random()))
    over(B, L.arr()); save('f2_bough', B)
    # muretto a secco (pietra piena)
    p = Pic(384, 192); p.src('#5b5346'); p.c.paint(); r = random.Random(6)
    from gen_estate2d_ground import stone
    for j in range(4):
        x = -20 + 30 * (j % 2)
        while x < 384:
            w = r.uniform(26, 44); sd = r.randint(0, 9999); c = shade('#bcae95', r.uniform(.85, 1.1))
            for dx in (-384, 0, 384): stone(p, x + w * .5 + dx, 24 + j * 48, w * .56, 26, sd, c)
            x += w + 5
    save('f2_drywall', p.arr())
    # palo
    p = Pic(96, 384); bark(p, [(48, -10), (47, 130), (49, 260), (48, 394)], 30, 32, '#8a6240', 12); save('f2_post', p.arr())
    # ninfea
    p = Pic(120, 84); p.ell(60, 34, 57, 17); p.fill('#2b6b3a'); p.ell(60, 29, 57, 16); p.fill(p.lin(0, 12, 0, 46, '#8fd35a', '#4fa24a'), '#2d6f38', 2.5)
    for a in np.linspace(0.3, 6.0, 9): p.line([(60, 29), (60 + 48 * math.cos(a), 29 + 13 * math.sin(a))], '#3f8f45', 1.8)
    p.poly([(60, 29), (112, 20), (114, 34)]); p.fill('#2f86ac')
    save('f2_lily', p.arr())
    p = Pic(72, 60)
    for a, c in ((-2.5, '#f3a9c6'), (-.64, '#f3a9c6'), (-2.05, '#ffd3e3'), (-1.1, '#ffd3e3'), (-1.57, '#ffeaf2')): leaf(p, 36, 52, 38, 26, a, c)
    p.ell(36, 42, 6, 5); p.fill('#f9cf4a'); save('f2_lotus', p.arr())


def machines():
    r = random.Random(7)
    p = Pic(384, 150)                                          # zattera di tronchi, il piano a 40
    for x in range(20, 360, 41): rings(p, x + 21, 66, 20, 19)
    for i in range(10): c = shade('#c4955e', r.uniform(.88, 1.1)); p.rrect(8 + i * 37, 39, 35, 18, 4); p.fill(p.lin(0, 39, 0, 57, shade(c, 1.2), shade(c, .8)), '#5a3b22', 2.5)
    for x in (62, 316): p.rrect(x, 34, 15, 50, 5); p.fill('#d9c08e', '#8a6a3c', 2.5); [p.line([(x + 1, 42 + j * 9), (x + 14, 46 + j * 9)], '#8a6a3c', 2) for j in range(4)]
    save('f2_raft', p.arr())
    p = Pic(300, 330)                                          # cesta appesa: il piano a 250
    for x0, x1 in ((22, 142), (278, 158)): p.line([(x0, 250), (x1, 20)], '#8a6a3c', 8); p.line([(x0, 250), (x1, 20)], '#d9c08e', 4)
    p.ell(150, 18, 12, 12); p.stroke('#6b5637', 7)
    for i in range(8): c = shade('#c4955e', r.uniform(.88, 1.1)); p.rrect(12 + i * 34.5, 248, 33, 20, 4); p.fill(p.lin(0, 248, 0, 268, shade(c, 1.2), shade(c, .8)), '#5a3b22', 2.5)
    p.rrect(16, 268, 268, 13, 5); p.fill('#7c5632', '#4a3019', 3); save('f2_basket', p.arr())
    p = Pic(560, 900); cx = 280                                 # mulino a vento: torre
    p.poly([(cx - 118, 200), (cx + 118, 200), (cx + 176, 900), (cx - 176, 900)]); p.src(p.lin(cx - 170, 0, cx + 170, 0, '#fff4dc', '#f0dfbd', '#c9b08a')); p.c.fill_preserve(); p.stroke('#8d7350', 5)
    for i in range(40): x, y = cx + r.uniform(-130, 130), r.uniform(240, 880); w = r.uniform(18, 44); p.line([(x, y), (x + w, y)], (.62, .5, .34, .35), 3)
    p.poly([(cx - 150, 208), (cx + 150, 208), (cx + 92, 92), (cx, 34), (cx - 92, 92)]); p.src(p.lin(cx - 140, 0, cx + 140, 0, '#d9694a', '#b8472f', '#8f3322')); p.c.fill_preserve(); p.stroke('#5e2216', 5)
    for k in range(1, 4): p.line([(cx - 150 + 19 * k, 208 - 38 * k), (cx + 150 - 19 * k, 208 - 38 * k)], (.35, .1, .06, .5), 4)
    for y in (400, 620): p.rrect(cx - 28, y, 56, 76, 26); p.fill('#46606e', '#7d5f3d', 8); p.line([(cx, y + 6), (cx, y + 72)], '#7d5f3d', 5); p.line([(cx - 24, y + 42), (cx + 24, y + 42)], '#7d5f3d', 5)
    p.rrect(cx - 42, 770, 84, 140, 38); p.fill('#7c5632', '#4a3019', 6); [p.line([(cx + d, 782), (cx + d, 896)], '#5b3d22', 3) for d in (-20, 0, 20)]
    save('f2_mill', p.arr())
    p = Pic(150, 560)                                          # una pala: perno in basso al centro
    p.line([(75, 556), (75, 10)], '#6b4a2c', 15); p.line([(72, 556), (72, 10)], '#a67c4e', 6)
    p.poly([(80, 60), (142, 66), (142, 440), (80, 446)]); p.fill((1, .97, .88, .96), '#8a6a42', 4)
    for y in range(104, 440, 48): p.line([(78, y), (143, y + 2)], '#a67c4e', 5)
    p.line([(111, 62), (111, 442)], '#a67c4e', 4); p.poly([(80, 60), (110, 63), (110, 443), (80, 446)]); p.fill((.55, .42, .28, .16)); save('f2_sail', p.arr())
    p = Pic(110, 110); p.ell(55, 55, 48, 48); p.fill(p.rad(42, 40, 60, '#b98a57', '#6b4a2c'), '#40291a', 5); p.ell(55, 55, 15, 15); p.fill('#40291a'); save('f2_hub', p.arr())
    p = Pic(32, 192); [p.line([(9, y), (23, y + 9)], '#8a6a3c', 12) or p.line([(9, y), (23, y + 9)], '#d9c08e', 8) for y in range(-12, 200, 12)]; save('f2_rope', p.arr())
    p = Pic(120, 130)                                          # il nodo in fondo alla liana, con le foglie
    for i in range(16): leaf(p, 60 + r.uniform(-12, 12), 60 + r.uniform(-20, 26), r.uniform(26, 44), 17, r.uniform(0, 6.28), mix(OAK[0], OAK[2], r.random()))
    p.ell(60, 66, 26, 24); p.fill(p.rad(50, 56, 34, '#e8d3a4', '#a8834f'), '#6e5230', 4); [p.line([(40, 56 + j * 9), (80, 62 + j * 9)], '#8a6a3c', 3.5) for j in range(3)]; save('f2_knob', p.arr())
    # foglia a molla: due pose, ferma e schiacciata (la cima sta a 40, la casella comincia lì)
    for k, sq in enumerate((0, 1)):
        p = Pic(200, 150); top = 40 + 44 * sq; bot = 146
        P = [(100 + 26 * math.sin(t * 6.2832 * 2.5) * (1 - .25 * t), bot + (top + 14 - bot) * t) for t in np.linspace(0, 1, 40)]
        p.line(P, '#2f6a34', 17); p.line(P, '#62b04a', 10); p.line([(x - 2, y - 2) for x, y in P], '#a8dc6a', 3)
        for d in (-1, 1): p.smooth([(100, top + 18), (100 + d * 50, top + 24 + 5 * sq), (100 + d * 96, top + 2 - 12 * sq), (100 + d * 52, top - 5), (100, top)], k=.62); p.fill(p.lin(0, top - 6, 0, top + 26, '#c3ec72', '#6cb848', '#3f8a3a'), '#2b6431', 4)
        p.line([(12, top + 2 - 10 * sq), (60, top + 7), (100, top + 9), (140, top + 7), (188, top + 2 - 10 * sq)], '#e6fba6', 3.5)
        for d in (-1, 1): [p.line([(100 + d * x, top + 8), (100 + d * (x + 15), top + 17)], '#4c9a40', 2.4) for x in (18, 38, 58)]
        save('f2_spring_%d' % k, p.arr())


def things():
    r = random.Random(9)
    p = Pic(230, 220); p.ell(115, 112, 104, 102); p.fill(p.rad(80, 76, 160, '#ffe58e', '#e2b445', '#a87625'), '#7d5518', 5)      # rotoballa
    for i in range(15): k = 96 - i * 6.2; p.c.new_path(); p.c.arc(115 + i * .3, 112, k, i * .7, i * .7 + 5.2); p.stroke('#b98a2c' if i % 2 else '#fff0a8', 2.6)
    for i in range(70): a, q = r.random() * 6.28, 100 * math.sqrt(r.random()); x, y = 115 + q * math.cos(a), 112 + q * math.sin(a); p.line([(x, y), (x + r.uniform(-9, 9), y + r.uniform(-7, 7))], (.98, .88, .5, .8), 1.8)
    save('f2_hay', p.arr())
    p = Pic(384, 130)                                          # staccionata
    for y in (40, 78): p.rrect(-10, y, 404, 17, 5); p.fill(p.lin(0, y, 0, y + 17, '#d9b384', '#a97e50'), '#6b4a2c', 3)
    for x in (24, 120, 216, 312): p.poly([(x, 130), (x, 26), (x + 16, 10), (x + 32, 26), (x + 32, 130)]); p.fill(p.lin(x, 0, x + 32, 0, '#e8c696', '#b98a57'), '#6b4a2c', 3); p.ell(x + 16, 49, 3, 3); p.ell(x + 16, 49, 3, 3); p.fill('#5b4530'); p.ell(x + 16, 87, 3, 3); p.fill('#5b4530')
    save('f2_fence', p.arr())
    p = Pic(170, 230); p.line([(85, 0), (85, 40)], '#6b4a2c', 9)     # alveare
    for i, (y, w) in enumerate(((44, 38), (70, 58), (98, 70), (128, 74), (158, 66), (186, 46))): p.rrect(85 - w, y, 2 * w, 32, 16); p.fill(p.lin(85 - w, 0, 85 + w, 0, '#ffd978', '#e8a93a', '#a86a1c'), '#7d4c14', 3.5)
    p.ell(85, 148, 17, 19); p.fill('#3a1f0a', '#7d4c14', 4); save('f2_hive', p.arr())
    from gen_estate2d_ground import stone
    for i, (w, h, rx, ry) in enumerate(((220, 150, 100, 66), (330, 220, 154, 98))):
        p = Pic(w, h); stone(p, w / 2, h * .56, rx, ry, 31 + i, '#a9a28f', 4.5); q = Pic(w, h)
        for _ in range(150 + 110 * i): x = w / 2 + max(-rx * .8, min(rx * .8, r.gauss(0, rx * .42))); y = h * .56 - ry * .86 * math.sqrt(max(0, 1 - ((x - w / 2) / rx) ** 2)) + abs(r.gauss(0, ry * .16)); q.ell(x, y, r.uniform(4, 10), r.uniform(3, 7)); q.fill(mix('#4b8a38', '#a4d05c', r.random()))
        a = p.arr(); over(a, q.arr()); save('f2_rock_%d' % i, a)
    p = Pic(150, 120)                                          # funghi nel bosco (solo decorazione)
    for x, h, k in ((46, 62, 26), (92, 84, 34), (124, 40, 17)): p.taper([(x, 120), (x + 2, 120 - h)], k * .62, k * .44, '#f1e6cf', '#9b8a6b', 2.5); p.smooth([(x - k, 120 - h + 6), (x - k * .8, 120 - h - k * .5), (x, 120 - h - k * .9), (x + k * .8, 120 - h - k * .5), (x + k, 120 - h + 6), (x, 120 - h + 13)], k=.62); p.fill(p.rad(x - k * .3, 120 - h - k * .5, k * 1.7, '#e2b27a', '#a56a3a'), '#6e4322', 3)
    save('f2_shrooms', p.arr())
    p = Pic(64, 96); p.line([(32, 92), (32, 52)], '#b9a98a', 2.4)    # soffione
    for j in range(17): a = -3.0 + j * .18; x, y = 32 + 27 * math.cos(a), 50 + 27 * math.sin(a); p.line([(32, 52), (x, y)], (1, 1, 1, .75), 1.6); p.ell(x, y, 3, 3); p.fill((1, 1, 1, .95))
    save('f2_fluff', p.arr())
    p = Pic(256, 256); p.src(p.rad(128, 128, 128, (1, .96, .72, .95), (1, .9, .5, .35), (1, .85, .4, 0))); p.c.paint(); save('f2_glow', p.arr())
    p = Pic(300, 260); [bark(p, [(150 + a * 30, 0), (150 + a * 80, 90), (150 + a * 130, 170 + 40 * abs(a))], 30, 5, '#a07a50', int(20 + a * 9)) for a in (-1, -.35, .3, .95)]; save('f2_roots', p.arr())
    p = Pic(260, 130)                                          # tana: imbocco nel fianco della collina, scuro
    p.smooth([(6, 128), (24, 56), (80, 12), (180, 10), (238, 56), (254, 128)], k=.62); p.fill('#2b180d', '#6b4426', 10); save('f2_burrow', p.arr())
    a = np.zeros((700, 420, 4), np.float32); yy, xx = np.mgrid[0:700, 0:420].astype(np.float32); u = xx - 150 * (1 - yy / 700) - 40; c = np.exp(-((u - 115) / 62) ** 2) * np.clip(1 - yy / 700, 0, 1) * np.clip(yy / 60, 0, 1); a[..., :3] = (255, 244, 196); a[..., 3] = 105 * c; save('f2_ray', a)


if __name__ == '__main__':
    F = dict(tree=tree, bushes=bushes, flowers=flowers, sheets=sheets, machines=machines, things=things)
    for k in sys.argv[1:] or F: F[k]()
