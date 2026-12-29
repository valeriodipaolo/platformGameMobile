"""I dieci fondali della mappa della storia (map_0..9), visti di tre quarti dall'alto: rilievo vero (quote, luce, ombre portate), un bioma per tema che sfuma nel
successivo, la strada che passa dai livelli. I posti vengono da tools/preview/DumpRoad ("n x y" e "r x y", in altezze di schermo).
Uso: gen_mappa.py strada.txt [temi...]    (pip install numpy scipy pillow)"""
import os, sys
import numpy as np
from PIL import Image
from scipy.ndimage import distance_transform_edt, gaussian_filter, gaussian_filter1d
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../app/src/main/res/drawable-nodpi/')
HS = 900; WS = int(2.2 * HS); MG = 160; TOP = 140; BOT = 330            # altezza e larghezza di un tema, margini: ai lati, sopra, e sotto (chi sta più giù ma è alto si vede)
ROAD = [l.split() for l in open(sys.argv[1])]
R = np.array([[float(a), float(b)] for k, a, b in ROAD if k == 'r']) * HS
N = np.array([[float(a), float(b)] for k, a, b in ROAD if k == 'n']) * HS

def sm(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)
def h2(ix, iy, s): v = np.sin(ix * 127.1 + iy * 311.7 + s * 74.7) * 43758.5453; return v - np.floor(v)
def noise(x, y, s=0):
    ix = np.floor(x); iy = np.floor(y); fx = x - ix; fy = y - iy; ux = fx ** 3 * (fx * (fx * 6 - 15) + 10); uy = fy ** 3 * (fy * (fy * 6 - 15) + 10); o = 0
    for dx in (0, 1):
        for dy in (0, 1):
            a = h2(ix + dx, iy + dy, s) * 6.2832; o = o + (np.cos(a) * (fx - dx) + np.sin(a) * (fy - dy)) * (ux if dx else 1 - ux) * (uy if dy else 1 - uy)
    return o * 1.45
def fbm(x, y, sc, s=0, o=4, r=.5):
    t = 0; a = 1; n = 0
    for i in range(o): t = t + a * noise(x / sc * 2 ** i, y / sc * 2 ** i, s + i * 17); n += a; a *= r
    return t / n
def ridge(x, y, sc, s=0, o=4):
    t = 0; a = 1; n = 0
    for i in range(o): t = t + a * (1 - np.abs(noise(x / sc * 2 ** i, y / sc * 2 ** i, s + i * 17)) * 1.6); n += a; a *= .5
    return np.clip(t / n, 0, 1)
def cells(x, y, sc, s=0):
    """Voronoi: distanza dal più vicino, dal secondo, e un numero a caso per cella."""
    x = x / sc; y = y / sc; ix = np.floor(x); iy = np.floor(y); d1 = np.full(x.shape, 9.); d2 = d1.copy(); idn = np.zeros(x.shape)
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            cx = ix + dx + .15 + .7 * h2(ix + dx, iy + dy, s); cy = iy + dy + .15 + .7 * h2(ix + dx, iy + dy, s + 5); d = np.hypot(cx - x, cy - y); m = d < d1
            d2 = np.where(m, d1, np.minimum(d2, d)); idn = np.where(m, h2(ix + dx, iy + dy, s + 9), idn); d1 = np.minimum(d1, d)
    return d1, d2, idn
def col(*c): return np.array(c, float) / 255
def mix(a, b, t): t = t[..., None] if np.ndim(t) else t; return a * (1 - t) + b * t
def put(C, m, c): return mix(C, c, np.clip(m, 0, 1))

# ------------------------------------------------------------------ biomi: quota, colore, acqua (0..1, piatta e lucida), luce propria, alberi [(nome, densità)]
class B: pass
def land(x, y, d, a, b, s, hill=64):
    f = sm(46, 190, d); H = f * (np.clip(fbm(x, y, 330, s) * 1.3 + .35, 0, 1) * hill + fbm(x, y, 70, s + 3, 3) * 7)
    C = mix(a, b, sm(-.35, .45, fbm(x, y, 170, s + 5))) * (1 + .13 * fbm(x, y, 16, s + 6, 3))[..., None]
    return H, C
def river(x, y, d, x0, w, s, amp=70):
    rx = x0 + amp * np.sin(y / 150 + s) + 34 * np.sin(y / 61 + 2 * s); q = np.abs(x - rx) + 9 * fbm(x, y, 60, s, 2); return q - w * (1 + .25 * np.sin(y / 97))
def lake(x, y, cx, cy, rx, ry, s): return (np.hypot((x - cx) / rx, (y - cy) / ry) - 1 + .30 * fbm(x, y, 90, s, 3)) * min(rx, ry)
def wet(H, C, q, deep, shal, bank, dig=9):
    """q < 0 = acqua."""
    b = sm(26, 2, q) * sm(-4, 2, q); C = put(C, b * .85, bank); w = sm(1.5, -1.5, q); C = put(C, w, mix(shal, deep, sm(0, -34, q))); H = H * sm(0, 60, q) - dig * w; return H, C, w
def biome(g, x, y, d):
    """x, y globali in pixel; d = distanza dalla strada."""
    b = B(); X = x - g * WS; b.E = np.zeros(x.shape + (3,)); b.W = np.zeros(x.shape); b.trees = []; b.road = (col(202, 168, 118), col(156, 120, 78)); b.bank = None
    if g == 0:
        H, C = land(x, y, d, col(104, 168, 62), col(142, 194, 78), 1)
        d1, d2, idn = cells(x, y * 1.5, 150, 3); far = sm(80, 130, d) * sm(.02, .10, fbm(x, y, 420, 8, 2) + .02); rows = .5 + .5 * np.sin((x * np.cos(idn * 3.1) + y * 1.5 * np.sin(idn * 3.1)) / 3.1)      # campi coltivati
        fc = np.stack([np.interp(idn, [0, .33, .66, 1], [c[i] for c in (col(222, 196, 92), col(150, 176, 64), col(196, 152, 84), col(118, 160, 62))]) for i in range(3)], -1)
        f = far * sm(.05, .09, d2 - d1); C = put(C, f, fc * (.86 + .2 * rows)[..., None]); H = H * (1 - .75 * far); b.keep = f
        q = np.minimum(river(x, y, d, 1185, 25, 1.0), lake(x, y, 300, 130, 190, 82, 2)); H, C, b.W = wet(H, C, q, col(38, 118, 170), col(92, 182, 200), col(214, 198, 148))
        b.trees = [('oak', .55, 0), ('oak2', .35, 0), ('bush', .25, 0)]; b.q = q
    elif g == 1:
        H, C = land(x, y, d, col(168, 142, 66), col(196, 158, 78), 21, 78); C = put(C, sm(.1, .5, fbm(x, y, 60, 27, 3)) * .6, col(190, 104, 48))
        q = np.minimum(river(x, y, d, WS + 760, 21, 2.2), lake(x, y, WS + 1500, 790, 170, 70, 22)); H, C, b.W = wet(H, C, q, col(44, 92, 116), col(104, 150, 146), col(150, 112, 70))
        b.trees = [('red', .5, 0), ('orange', .6, 0), ('gold', .5, 0), ('bush_a', .2, 0)]; b.q = q
    elif g == 2:
        H, C = land(x, y, d, col(226, 236, 248), col(206, 222, 242), 41, 84); m = sm(.62, .82, ridge(x, y, 300, 44)) * sm(130, 260, d); H = H + m * 70; C = put(C, sm(.35, .8, m) * sm(-.1, .3, fbm(x, y, 26, 47)), col(116, 128, 148))
        q = np.minimum(lake(x, y, 2 * WS + 560, 760, 250, 88, 42), lake(x, y, 2 * WS + 1330, 150, 210, 74, 45)); H, C, b.W = wet(H, C, q, col(126, 184, 220), col(178, 218, 238), col(240, 246, 252), 5)
        cr = np.abs(fbm(x, y, 90, 48, 3)); C = put(C, b.W * sm(.03, .0, cr) * .7, col(236, 248, 255)); b.W = b.W * .45; b.trees = [('fir_s', .95, 0)]; b.road = (col(196, 200, 214), col(150, 158, 184)); b.q = q
    elif g == 3:
        H, C = land(x, y, d, col(120, 190, 84), col(160, 214, 104), 61, 60); fl = h2(np.floor(x / 3), np.floor(y / 2.4), 7); patch = sm(.02, .32, fbm(x, y, 110, 66, 3))
        for k, c in enumerate((col(250, 170, 206), col(255, 244, 250), col(252, 224, 96), col(190, 140, 230))): C = put(C, ((fl > .80 + .05 * k) & (fl < .85 + .05 * k)) * patch * .95, c)
        q = np.minimum(river(x, y, d, 3 * WS + 1010, 23, 3.1), lake(x, y, 3 * WS + 1640, 110, 180, 66, 62)); H, C, b.W = wet(H, C, q, col(54, 140, 186), col(120, 202, 214), col(224, 210, 160))
        b.trees = [('cherry', .75, 0), ('cherry2', .4, 0), ('oak2', .12, 0)]; b.q = q
    elif g == 4:
        H, C = land(x, y, d, col(82, 68, 68), col(112, 88, 78), 81, 70); rr = ridge(x, y, 240, 84); H = H + sm(120, 260, d) * rr ** 2 * 80; C = C * (.8 + .5 * rr)[..., None]
        for cx, cy, r0, hh in ((520, 175, 215, 120), (1500, 880, 210, 150)):                                   # vulcani col cratere acceso
            v = np.hypot(x - (4 * WS + cx), (y - cy) * 1.25) + 14 * fbm(x, y, 50, 88, 3); H = H + hh * np.clip(1 - v / r0, 0, 1) ** 1.35 * sm(20, 110, d); c = sm(40, 26, v); H = H - c * hh * .30; b.E = np.maximum(b.E, (c * sm(34, 8, v))[..., None] * col(255, 150, 40)); C = put(C, sm(r0, 60, v) * .5, col(70, 50, 50))
            g1 = sm(.055, .0, np.abs(np.sin(np.arctan2((y - cy), x - (4 * WS + cx)) * 3.5 + fbm(x, y, 120, 89) * 2.2)) * v / 120) * sm(r0 * 1.0, r0 * .8, v) * sm(24, 40, v); b.E = np.maximum(b.E, g1[..., None] * col(255, 110, 24) * .95)
        q = np.minimum(river(x, y, d, 4 * WS + 1040, 18, 4.4, 90), lake(x, y, 4 * WS + 240, 790, 200, 70, 82)); w = sm(1.5, -1.5, q); H = H * sm(0, 50, q) - 7 * w; crust = sm(.05, .30, fbm(x, y, 34, 86, 3)); lava = mix(col(255, 176, 48), col(214, 58, 16), sm(-2, -20, q) * .4 + crust * .6); C = put(C, sm(20, 0, q), col(34, 26, 28)); C = put(C, w, lava)
        b.E = np.maximum(b.E, w[..., None] * lava); b.glow = q; b.trees = [('dead', .5, 0), ('rock_d', .25, 0)]; b.road = (col(124, 104, 98), col(78, 62, 60)); b.q = q
    elif g == 5:
        H, C = land(x, y, d, col(104, 146, 78), col(132, 160, 92), 101, 40); m = ridge(x, y, 380, 104, 3) * .93 + .07 * ridge(x, y, 60, 105, 2); big = sm(105, 300, d) * (.45 + .55 * sm(.35, .75, m)); H = H + big * m ** 1.6 * 250; rock = sm(26, 60, H); C = put(C, rock, mix(col(116, 108, 108), col(150, 140, 134), sm(-.3, .4, fbm(x, y, 40, 107)))); C = put(C, sm(96, 128, H + 30 * fbm(x, y, 60, 108)), col(244, 248, 255))
        q = lake(x, y, 5 * WS + 1330, 800, 170, 62, 102); H, C, b.W = wet(H, C, q, col(40, 122, 150), col(110, 190, 196), col(150, 146, 136)); b.trees = [('fir', .95, 34)]; b.road = (col(196, 180, 156), col(140, 124, 106)); b.q = q
    elif g == 6:
        cl = np.clip(.5 + .75 * fbm(x, y, 210, 121, 3), 0, 1); bl = np.abs(noise(x / 105, y / 82, 124)) ** .8; b2 = np.abs(noise(x / 46, y / 37, 126)) ** .8; b3 = np.abs(noise(x / 21, y / 17, 127)); H = -104 + 46 * cl + 50 * cl * bl + 24 * b2 * cl + 8 * b3 * cl; H = gaussian_filter(H, 1.6); hole = sm(.36, .20, cl)
        C = mix(col(255, 255, 255), col(196, 216, 248), sm(-40, -82, H)); C = put(C, hole, col(96, 162, 232)); H = H * (1 - hole) - 96 * hole
        w = 62 + 26 * fbm(x, y, 80, 127, 3); isle = sm(1, -1, d - w); ex = lambda cx, cy, r: np.hypot(x - 6 * WS - cx, (y - cy) * 1.3) - r + 16 * fbm(x, y, 50, 128, 3)
        for cx, cy, r in ((330, 800, 90), (980, 90, 105), (1640, 820, 84), (1500, 120, 60), (620, 130, 52)): isle = np.maximum(isle, sm(1, -1, ex(cx, cy, r)))
        g0 = mix(col(150, 206, 120), col(190, 226, 150), sm(-.3, .4, fbm(x, y, 60, 129))); C = put(C, isle, g0); H = H * (1 - isle) + isle * 4 * fbm(x, y, 60, 130); b.rockface = isle; b.trees = [('white', .5, -30), ('cherry2', .15, -30)]; b.road = (col(250, 236, 190), col(218, 180, 96)); b.q = np.full(x.shape, 99.) - 99 * (1 - isle); b.sky = 1 - isle
    elif g == 7:
        w = 105 + 60 * fbm(x, y, 170, 141, 3); q = d - w
        for cx, cy, r in ((250, 90, 100), (1010, 820, 92), (1660, 110, 130), (560, 850, 60)): q = np.minimum(q, np.hypot(x - 7 * WS - cx, (y - cy) * 1.25) - r + 26 * fbm(x, y, 70, 143, 3))
        q = q + 6 * fbm(x, y, 30, 144, 2); sea = mix(col(96, 214, 206), col(18, 118, 176), sm(0, 120, q)); sea = put(sea, sm(.55, .75, ridge(x, y * 1.6, 60, 146, 2)) * sm(150, 20, q) * .25, col(190, 250, 240)); sand = mix(col(246, 226, 168), col(232, 204, 138), sm(-.3, .4, fbm(x, y, 40, 147))); C = mix(sand, sea, sm(-1.5, 1.5, q))
        for k in (9, 24): C = put(C, sm(2.6, .6, np.abs(q - k - 5 * fbm(x, y, 50, 148 + k, 2))) * (.8 if k == 9 else .4), col(255, 255, 255))
        jung = sm(-44, -58, q + 12 * fbm(x, y, 50, 149, 3)) * sm(36, 60, d); C = put(C, jung, mix(col(70, 150, 62), col(108, 178, 72), sm(-.3, .4, fbm(x, y, 50, 150)))); H = -8 * sm(-4, 4, q) + jung * 26 * np.clip(.5 + fbm(x, y, 150, 151), 0, 1); b.W = sm(-1, 1.5, q); b.trees = [('palm', .55, -50), ('jungle', .5, 4)]; b.q = -q; b.road = (col(224, 190, 126), col(178, 138, 84)); b.palms = sm(-10, -24, q)
    elif g == 8:
        wv = y * .82 + x * .32 + 95 * fbm(x, y, 420, 161, 2); u = (wv / 118) % 1; du = np.where(u < .72, u / .72, (1 - u) / .28); f = sm(50, 200, d); b.keep = np.zeros(x.shape); H = f * (du ** 1.35 * 46 * np.clip(.7 + fbm(x, y, 300, 163), .15, 1.4)); H = gaussian_filter(H, 1.6); C = mix(col(238, 200, 124), col(222, 172, 96), sm(-.4, .4, fbm(x, y, 220, 164))) * (1 + .05 * np.sin(wv / 2.6 + 3 * fbm(x, y, 60, 165)))[..., None]
        for cx, cy, r, hh in ((440, 170, 150, 104), (690, 120, 104, 70), (1560, 815, 140, 98)):              # piramidi
            c = np.maximum(np.abs(x - 8 * WS - cx), np.abs(y - cy)); p = np.clip(1 - c / r, 0, 1); st = np.floor(p * r / 9) * 9 / r; H = np.where(p > 0, H * (1 - sm(0, .1, p)) + st * hh, H); b.keep = np.maximum(b.keep, c < r + 14); C = put(C, (p > 0) * 1., col(224, 186, 118) * (.92 + .1 * h2(np.floor(x / 14), np.floor(y / 9), 2))[..., None])
        q = lake(x, y, 8 * WS + 1130, 170, 130, 56, 162); H, C, b.W = wet(H, C, q, col(30, 126, 150), col(98, 198, 196), col(120, 170, 80)); C = put(C, sm(46, 10, q) * sm(-2, 4, q) * .8, col(116, 168, 76)); b.trees = [('cactus', .16, 0), ('rock_s', .10, 0)]; b.q = q; b.oasis = sm(60, 20, q) * sm(4, 10, q); b.road = (col(206, 160, 98), col(160, 116, 68))
    else:
        gx = np.floor(x / 58); gy = np.floor(y / 46); a = np.minimum(x % 58, 58 - x % 58); c = np.minimum(y % 46, 46 - y % 46); seam = sm(2.2, .8, np.minimum(a, c)); v = h2(gx, gy, 181); C = mix(col(96, 104, 116), col(120, 126, 136), v) * (1 + .10 * fbm(x, y, 20, 182))[..., None]; C = put(C, seam, col(56, 62, 72)); C = put(C, sm(3.2, 2.2, np.hypot(a - 7, c - 7)), col(150, 156, 166))
        H = np.zeros(x.shape); bx = np.floor(x / 174); by = np.floor(y / 138); lx = x - bx * 174; ly = y - by * 138; r = h2(bx, by, 185); mn = np.full(x.shape, 1e9)
        w = 60 + 20 * h2(bx, by, 186); hh = 44 + 100 * h2(bx, by, 187); inn = (np.abs(lx - 87) < w) & (np.abs(ly - 69) < 44); free = d > 0
        cxs, cys = bx * 174 + 87, by * 138 + 69; near = np.min(np.stack([np.hypot(cxs - px, cys - py) for px, py in b_near(g)]), 0) > 158; body = inn & near & (r > .22)
        roof = mix(col(126, 72, 56), col(82, 98, 112), sm(.45, .55, r)); H = np.where(body, hh, H); C = np.where(body[..., None], roof * (.90 + .16 * ((lx // 9) % 2))[..., None], C); rim = body & ((np.abs(lx - 87) > w - 5) | (np.abs(ly - 69) > 39)); C = np.where(rim[..., None], roof * 1.35, C)
        ch = np.hypot(lx - 87 - (h2(bx, by, 188) - .5) * 60, (ly - 56) * 1.0); st = near & (r > .5) & (ch < 15); H = np.where(st, hh + 85, H); C = np.where(st[..., None], np.where((ch < 9)[..., None], col(30, 26, 28), col(176, 96, 74)), C)
        tank = near & (r <= .22) & (np.hypot(lx - 87, ly - 69) < 46); td = np.hypot(lx - 87, ly - 69); H = np.where(tank, 40., H); C = np.where(tank[..., None], col(150, 158, 168), C); hot = tank & (td < 37); H = np.where(hot, 32., H); C = np.where(hot[..., None], col(60, 26, 12), C); b.E = np.where(hot[..., None], mix(col(255, 168, 44), col(214, 74, 18), sm(-.2, .3, fbm(x, y, 26, 189))), b.E); b.walls = 1.; b.q = np.full(x.shape, 99.); b.road = (col(150, 154, 160), col(96, 100, 108)); b.smoke = [(cx, cy) for cx, cy in []]
    b.H = H; b.C = C
    if not hasattr(b, 'q'): b.q = np.full(x.shape, 99.)
    return b
def b_near(g):
    m = (R[:, 0] > g * WS - 400) & (R[:, 0] < (g + 1) * WS + 400); return R[m][::9]

# ------------------------------------------------------------------ alberi: timbri disegnati una volta, a sfere illuminate
L = np.array([-.50, .62, .60]); L /= np.linalg.norm(L)                                                     # luce da sinistra in alto, verso chi guarda
def balls(w, h, items, seed=0):
    """items: (x, y dal basso, raggio, colore, schiacciamento). Restituisce RGBA premoltiplicato a metà misura."""
    S = 3; W, Hh = w * S, h * S; yy, xx = np.mgrid[0:Hh, 0:W].astype(float); yy = Hh - yy; Z = np.full((Hh, W), -1e9); rgb = np.zeros((Hh, W, 3)); A = np.zeros((Hh, W)); rough = fbm(xx, yy, 5 * S, seed, 2)
    for x, y, r, c, sq in items:
        dx = (xx - x * S) / (r * S); dy = (yy - y * S) / (r * S * sq); rr = dx * dx + dy * dy + .30 * rough; m = rr < 1; nz = np.sqrt(np.clip(1 - rr, 0, 1)); z = nz * r + (y * .02); m &= z > Z
        lam = np.clip(dx * L[0] + dy * L[1] + nz * L[2], 0, 1); k = .42 + .78 * lam + .16 * rough; Z = np.where(m, z, Z); rgb = np.where(m[..., None], np.asarray(c) * k[..., None], rgb); A = np.where(m, 1, A)
    im = np.dstack([rgb * A[..., None], A]).reshape(h, S, w, S, 4).mean((1, 3)); return im
def stamps():
    rn = np.random.RandomState(5); T = {}
    def crown(c, n=9, w=44, h=52, r=10.5, trunk=col(96, 66, 42), c2=None):
        out = []
        for v in range(4):
            it = [(w / 2, 2 + k * 3, 3.0, trunk, 1) for k in range(5)]
            for k in range(n): a = rn.rand() * 6.28; q = rn.rand() ** .5; it.append((w / 2 + 11 * q * np.cos(a), 29 + 10 * q * np.sin(a), r * (.75 + .4 * rn.rand()), (c if c2 is None or rn.rand() < .6 else c2) * (.88 + .24 * rn.rand()), .92))
            out.append(balls(w, h, it, v))
        return out
    T['oak'] = crown(col(74, 142, 50)); T['oak2'] = crown(col(104, 164, 56)); T['red'] = crown(col(196, 62, 36), c2=col(222, 96, 40)); T['orange'] = crown(col(232, 128, 38)); T['gold'] = crown(col(236, 186, 56)); T['cherry'] = crown(col(248, 164, 198), c2=col(255, 204, 224)); T['cherry2'] = crown(col(255, 214, 230)); T['white'] = crown(col(236, 226, 160), c2=col(255, 246, 214)); T['jungle'] = crown(col(44, 126, 56), 10, 48, 50, 12)
    T['bush'] = [balls(28, 20, [(14 + dx, 7 + abs(dx) * -.2, 6.5, col(88, 150, 52) * k, .9) for dx, k in ((-6, .95), (6, 1.0), (0, 1.1))], 3)]; T['bush_a'] = [balls(28, 20, [(14 + dx, 7, 6.5, col(206, 116, 44) * k, .9) for dx, k in ((-6, .95), (6, 1.0), (0, 1.1))], 3)]
    def fir(c, snow):
        out = []
        for v in range(3):
            it = [(20, 3 + k * 2, 2.6, col(84, 60, 44), 1) for k in range(4)]
            for t in range(7):
                r = 13 - t * 1.75; y = 13 + t * 6.2
                for k in range(7): x = 20 + (k - 3) / 3 * r * .82; it.append((x, y - abs(k - 3) * .9, 4.0 - t * .22, c * (.86 + .25 * rn.rand()), .75))
                if snow: it += [(20 + (k - 2) / 2 * r * .66, y + 2.6 - abs(k - 2) * .8, 3.3 - t * .2, col(246, 250, 255), .6) for k in range(5)]
            out.append(balls(40, 62, it, v))
        return out
    T['fir'] = fir(col(52, 104, 66), False); T['fir_s'] = fir(col(60, 108, 92), True)
    pal = []
    for v in range(3):
        it = []; lean = (v - 1) * 7
        for k in range(12): it.append((30 + lean * (k / 11) ** 2, 3 + k * 3.3, 2.3, col(164, 126, 82) * (1 if k % 2 else .85), .9))
        for a in np.linspace(-.35, 3.5, 8):
            for k in range(8): q = k / 7 * 20; it.append((30 + lean + q * np.cos(a), 41 + q * np.sin(a) * .62 - (k / 7) ** 2 * 9, 3.4 - k * .27, col(66, 152, 62) * (.85 + .06 * k), .62))
        pal.append(balls(64, 62, it, v))
    T['palm'] = pal
    T['cactus'] = [balls(30, 40, [(15, 3 + k * 2.6, 4.2, col(84, 146, 78), 1) for k in range(12)] + [(15 + s * (4 + 1.6 * k), 14 + s * 2, 2.8, col(84, 146, 78), 1) for s in (-1, 1) for k in range(4)] + [(15 + s * 9, 14 + s * 2 + 2 * k, 2.8, col(90, 154, 82), 1) for s in (-1, 1) for k in range(5)], 1)]
    def rock(c): return [balls(34, 24, [(17 + dx, 6 + dy, r, c * k, .8) for dx, dy, r, k in ((-6, 0, 7, .95), (6, 0, 6, .9), (0, 4, 8, 1.05))], v) for v in range(2)]
    T['rock_d'] = rock(col(82, 70, 72)); T['rock_s'] = rock(col(206, 160, 104)); dead = []
    for v in range(3):
        it = [(20, 2 + k * 2.4, 2.4 - k * .1, col(52, 40, 40), 1) for k in range(14)]
        for q, y0, l in ((-1, 16, 7), (1, 20, 8), (-1, 25, 5), (1, 28, 4)): it += [(20 + q * k * 1.5, y0 + k * 1.5 + v, 1.7 - k * .12, col(58, 44, 42), 1) for k in range(l)]
        dead.append(balls(40, 46, it, v))
    T['dead'] = dead
    return T
T = None

def render(g):
    global T
    if T is None: T = stamps()
    x0 = g * WS - MG; W = WS + 2 * MG; HH = TOP + HS + BOT; yy, xx = np.mgrid[0:HH, 0:W].astype(float); x = xx + x0; y = yy - TOP
    m = np.ones((HH, W), bool); p = R[(R[:, 0] > x0 - 5) & (R[:, 0] < x0 + W + 5)]; dense = np.concatenate([np.linspace(p[i], p[i + 1], 14) for i in range(len(p) - 1)]); ix = np.clip((dense[:, 0] - x0).round().astype(int), 0, W - 1); iy = np.clip((dense[:, 1] + TOP).round().astype(int), 0, HH - 1); m[iy, ix] = False; d = distance_transform_edt(m)
    dd = d + 6 * fbm(x, y, 40, 5, 2)
    # sfumatura fra i temi: il confine ondeggia
    e = x / WS + (46 * fbm(x, y, 260, 200, 3) + 12 * fbm(x, y, 40, 201, 2)) / WS; H = np.zeros((HH, W)); C = np.zeros((HH, W, 3)); E = np.zeros((HH, W, 3)); WW = np.zeros((HH, W)); q = np.zeros((HH, W)); ra = np.zeros((HH, W, 3)); rb = np.zeros((HH, W, 3)); bs = {}; tot = 0; sky = np.zeros((HH, W)); face = np.zeros((HH, W))
    for k in (g - 1, g, g + 1):
        if k < 0 or k > 9: continue
        lo = sm(k - .035, k + .035, e) if k > 0 else 1.; hi = 1 - sm(k + 1 - .035, k + 1 + .035, e) if k < 9 else 1.; w = lo * hi * np.ones((HH, W))
        if w.max() <= 0: continue
        b = biome(k, x, y, d); bs[k] = (b, w); H += w * b.H; C += w[..., None] * b.C; E += w[..., None] * b.E; WW += w * b.W; q += w * b.q; ra += w[..., None] * b.road[0]; rb += w[..., None] * b.road[1]; tot = tot + w; sky += w * getattr(b, 'sky', 0.); face += w * getattr(b, 'walls', 0.)
    H /= tot; C /= tot[..., None]; q /= tot; ra /= tot[..., None]; rb /= tot[..., None]
    # la strada: battuta, coi bordi più scuri; sull'acqua un ponte di assi
    rw = 15.5; over = sm(7, 1, q) if g != 6 else np.zeros_like(q); H = H * sm(12, 60, d) + over * sm(rw + 5, rw + 2, d) * 5; rd = sm(rw + 1.5, rw - 1.5, d + 2.6 * fbm(x, y, 18, 6, 2) * (1 - over)); ed = sm(rw + 8, rw, d) * (1 - rd); C = put(C, ed * .55, rb * .8); C = put(C, rd, mix(ra, rb, sm(rw * .35, rw, d) * .55 + .12 * fbm(x, y, 9, 8, 2)))
    plank = sm(.10, .2, np.abs(((x + .35 * y) / 8) % 1 - .5) * 2); bd = over * sm(rw + 4, rw + 3, d); C = put(C, bd, col(170, 122, 74) * (.62 + .42 * plank)[..., None]); C = put(C, bd * sm(rw - .5, rw + 1.5, d), col(96, 64, 40)); E *= (1 - np.clip(rd + bd, 0, 1))[..., None]; WW *= 1 - np.clip(rd + bd, 0, 1)
    # gli alberi si piantano prima, perché facciano ombra
    rn = np.random.RandomState(300 + g); plants = []; shade = np.zeros((HH, W))
    for k, (b, w) in bs.items():
        r2 = np.random.RandomState(700 + k); n = 5200; px = r2.rand(n) * (WS + 2 * MG) - MG + k * WS; py = r2.rand(n) * (HS + BOT) - 10; u = r2.rand(n); kind = r2.rand(n); used = {}
        wood = lambda i, j: fbm(x[i, j:j + 1], y[i, j:j + 1], 130, 220 + k, 3)[0]
        for i in range(n):
            j = int(px[i] - x0); t = int(py[i] + TOP)
            if j < 2 or j >= W - 2 or t < 2 or t >= HH - 2 or w[t, j] < .5 or d[t, j] < 34 + 8 * u[i] or q[t, j] < 9 or WW[t, j] > .1: continue
            if k != 7 and wood(t, j) < -.02 + .30 * (u[i] - .5): continue
            if getattr(b, 'keep', None) is not None and b.keep[t, j] > .3: continue
            if getattr(b, 'sky', None) is not None and b.sky[t, j] > .05: continue
            cell = (int(px[i] // 17), int(py[i] // 12))
            if cell in used: continue
            s = 0; name = None; tr = b.trees
            if k == 8 and b.oasis[t, j] > .4: tr = [('palm', 1., 0)]
            if k == 7: tr = [('palm', .10 + .25 * (u[i] < .5), 0)] if b.H[t, j] < 1.5 else [('jungle', .8, 0), ('palm', .15, 0)]
            for nm, de, _ in tr:
                s += de / max(1., sum(z[1] for z in tr))
                if kind[i] < s: name = nm; break
            if name is None or (k == 5 and H[t, j] > 74) or (k == 2 and H[t, j] > 100): continue
            used[cell] = 1; st = T[name][int(u[i] * 97) % len(T[name])]; plants.append((py[i], j, t, st, .80 + .35 * r2.rand())); sw = st.shape[1] * .30
            a0, a1, c0, c1 = max(0, t - 9), min(HH, t + 14), max(0, j - 14), min(W, j + 34); shade[a0:a1, c0:c1] = np.maximum(shade[a0:a1, c0:c1], .42 * sm(1.1, .55, np.hypot((xx[a0:a1, c0:c1] - j - 8) / sw, (yy[a0:a1, c0:c1] - t - 1.5) / (sw * .42))))
    # luce: pendenza e ombre portate
    Hs = gaussian_filter(H, .8); gy, gx = np.gradient(Hs); k = .72 if g in (2, 5) else 1.15; nx, ny, nz = -gx * k, -gy * k, 1.; ln = np.sqrt(nx * nx + ny * ny + 1); sun = np.array([-.56, -.34, .76]); lam = np.clip((nx * sun[0] + ny * sun[1] + nz * sun[2]) / ln, 0, 1) / .76; sh = np.zeros((HH, W))
    for s in range(3, 150, 3):
        dx, dy = int(round(s * .85)), int(round(s * .52)); a = np.zeros((HH, W)); a[dy:, dx:] = Hs[:HH - dy, :W - dx]; a[:dy] = -1e3; a[:, :dx] = -1e3; sh = np.maximum(sh, sm(0, 7, a - Hs - s * .80))
    sh = gaussian_filter(sh, 1.2); ao = np.clip((gaussian_filter(Hs, 12) - Hs) / 60, 0, .28); soft = np.clip(sky, 0, 1); lam = lam * (1 - .45 * soft) + .45 * soft; sh = sh * (1 - .6 * soft); lit = (.44 + .10 * soft + .62 * lam) * (1 - .40 * sh) * (1 - ao) * (1 - shade); tint = mix(col(186, 200, 255) * 1.02, np.ones(3), np.clip(lit * 1.05, 0, 1)); S = C * lit[..., None] * tint
    gl = sm(.55, .78, ridge(x, y * 1.8, 34, 230, 3)) * WW; S = put(S, gl * (.17 if g == 7 else .28), np.ones(3)); S = np.maximum(S, E); glow = gaussian_filter(E, (16, 16, 0)); S = S + glow * (.55 - .45 * np.clip(face, 0, 1))[..., None]
    # proiezione: dal fondo verso chi guarda; le facce ripide prendono il colore della cima, più scuro
    top = np.full(W, float(TOP + HS) + 0.); out = np.zeros((HS, W, 3)); deep = np.full((HS, W), -1); cols = np.arange(W); ybuf = np.full(W, HS)
    for r in range(HH - 1, -1, -1):
        ys = np.clip(np.round(r - TOP - H[r]).astype(int), 0, HS); n = ybuf - ys; mx = n.max()
        if mx <= 0: continue
        for t in range(mx):
            on = t < n; c = cols[on]; yp = ys[on] + t; v = S[r, c]
            if mx > 3:
                wl = n[on] > 13; f = np.where(wl, np.where(t < 2, 1., (.74 if g == 9 else .60) - .16 * np.clip(t / 90, 0, 1)), 1.); v = v * f[:, None]
                if face[r].max() > .5: gx1 = (c + x0) % 16; win = wl & (face[r, c] > .5) & (t > 8) & ((t % 17) > 6) & ((t % 17) < 13) & (gx1 > 4) & (gx1 < 12) & (C[r, c].sum(1) < 2.3) & (E[r, c].sum(1) < .1); lum = h2(np.floor((c + x0) / 16), np.floor(t / 17) + r * 3, 5); v = np.where(win[:, None], np.where((lum > .45)[:, None], col(255, 206, 110), col(58, 66, 82)), v)
                if sky[r].max() > -1 and g == 6: iso = wl & (sky[r, c] < .5) & (t > 5); rk = .75 + .35 * noise((c + x0) / 9., (yp) / 14., 9); v = np.where(iso[:, None], col(176, 150, 128) * rk[:, None] * np.clip(1 - t / 150, .5, 1)[..., None] if np.ndim(t) else col(176, 150, 128) * rk[:, None] * max(.55, 1 - t / 150), v)
            out[yp, c] = v; deep[yp, c] = r
        ybuf = np.minimum(ybuf, ys)
    # gli alberi, dal più lontano
    for py, j, t, st, z in sorted(plants, key=lambda a: a[0]):
        h, w = st.shape[:2]
        if z != 1: st = np.dstack([np.asarray(Image.fromarray(st[..., q].astype(np.float32)).resize((max(2, int(w * z)), max(2, int(h * z))), Image.BILINEAR), float) for q in range(4)]).clip(0, 1); h, w = st.shape[:2]
        by = int(round(t - TOP - H[t, j])); 
        if by < 0 or by >= HS + 40: continue
        if by < HS and deep[by, j] > t + 9: continue
        y0, xa = by - h + 2, j - w // 2; a0, a1, c0, c1 = max(0, y0), min(HS, y0 + h), max(0, xa), min(W, xa + w)
        if a0 >= a1 or c0 >= c1: continue
        s = st[a0 - y0:a1 - y0, c0 - xa:c1 - xa]; k = (1 - .35 * sh[t, j]); out[a0:a1, c0:c1] = out[a0:a1, c0:c1] * (1 - s[..., 3:]) + s[..., :3] * k
    if g == 9 or g == 4:                                                                             # fumo dei camini e dei vulcani
        rn = np.random.RandomState(9); Y, Xx = np.mgrid[0:HS, 0:W]
        src = [(520 + MG, 175 - 80, .9), (1500 + MG, 880 - 112, .9)] if g == 4 else []
        if g == 9:
            for bx in range(int(x0 // 174), int((x0 + W) // 174) + 1):
                for by in range(-1, 9):
                    cx, cy = bx * 174 + 87, by * 138 + 69; bb = np.array(b_near(9)); r = float(h2(np.float64(bx), np.float64(by), 185)); hh = 44 + 100 * float(h2(np.float64(bx), np.float64(by), 187))
                    if r > .5 and np.min(np.hypot(bb[:, 0] - cx, bb[:, 1] - cy)) > 158: src.append((cx + (float(h2(np.float64(bx), np.float64(by), 188)) - .5) * 60 - x0, by * 138 + 56 - hh - 85, .55))
        for sx, sy, k in src:
            for i in range(16):
                px, py, r = sx + i * 7 * k + rn.randn() * 4, sy - i * 11 * k + rn.randn() * 3, (9 + i * 3.4) * k; a0, a1, c0, c1 = max(0, int(py - r)), min(HS, int(py + r)), max(0, int(px - r)), min(W, int(px + r))
                if a0 >= a1 or c0 >= c1: continue
                dn = np.hypot(Xx[a0:a1, c0:c1] - px, Y[a0:a1, c0:c1] - py) / r; al = sm(1, .2, dn) * .34 * (1 - i / 17); lt = .55 + .3 * sm(1, -1, (Xx[a0:a1, c0:c1] - px + Y[a0:a1, c0:c1] - py) / r); c = lt[..., None] * (col(210, 196, 190) if g == 4 else col(226, 230, 238)); out[a0:a1, c0:c1] = out[a0:a1, c0:c1] * (1 - al[..., None]) + c * al[..., None]
    out = np.clip(out, 0, 1); out = np.clip((out - .5) * 1.08 + .515, 0, 1); gr = out.mean(2, keepdims=True); out = np.clip(gr + (out - gr) * 1.02, 0, 1)
    return Image.fromarray((out[:, MG:MG + WS] * 255).astype(np.uint8))

if __name__ == '__main__':
    for g in ([int(a) for a in sys.argv[2:]] or range(10)):
        render(g).save(OUT + 'map_%d.jpg' % g, quality=84, optimize=True); print(g, os.path.getsize(OUT + 'map_%d.jpg' % g) // 1024, 'KB', flush=True)
