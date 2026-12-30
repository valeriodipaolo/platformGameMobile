"""Cuori dei punti vita, medaglioni dei livelli sulla mappa della storia, alone e nuvola che copre i temi ancora chiusi (pip install numpy pillow)."""
import os
import numpy as np
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../app/src/main/res/drawable-nodpi/')
def grid(n, S=4): y, x = np.mgrid[0:n * S, 0:n * S]; return (x + .5) / (n * S) * 2 - 1, (y + .5) / (n * S) * 2 - 1
def sm(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)
def save(name, rgb, a, S=4):
    p = np.dstack([rgb * a[..., None], a]); h, w = p.shape[:2]; p = p.reshape(h // S, S, w // S, S, 4).mean((1, 3)); al = np.maximum(p[..., 3:], 1e-5); Image.fromarray((np.dstack([np.clip(p[..., :3] / al, 0, 1), p[..., 3:]]) * 255).round().astype(np.uint8), 'RGBA').save(OUT + name + '.png', optimize=True); print(name)
c = lambda *v: np.array(v, float) / 255
def over(rgb, a, col, m): m = np.clip(m, 0, 1); na = m + a * (1 - m); return (col * m[..., None] + rgb * (a * (1 - m))[..., None]) / np.maximum(na, 1e-6)[..., None], na
def bevel(d, w):
    """d = distanza con segno (dentro > 0): luce su un bordo tondo largo w."""
    gy, gx = np.gradient(d); l = np.maximum(np.hypot(gx, gy), 1e-6); s = np.clip(1 - d / w, 0, 1); return (gx / l * .55 + gy / l * .83) * s            # la luce viene da sinistra in alto

def heart(name, base, dark, shine):
    from scipy.ndimage import distance_transform_edt as edt
    x, y = grid(96); Y = -y * 1.12 - .02; X = np.abs(x) * 1.16; m = (X * X + Y * Y - .36) ** 3 - X * X * Y ** 3 * .75 < 0
    from_edge = (edt(m) - edt(~m)) / 192; k = 1 + .42 * bevel(np.minimum(from_edge, .4), .34); rgb = np.ones(x.shape + (3,)) * dark; a = np.zeros(x.shape); rgb, a = over(rgb, a, dark, sm(-.055, -.035, from_edge)); rgb, a = over(rgb, a, base * k[..., None], sm(.0, .02, from_edge)); gl = sm(1, .55, np.hypot((x + .36) / .20, (y + .34) / .14)) * shine; rgb, a = over(rgb, a, np.ones(3), gl * sm(.03, .06, from_edge)); save(name, rgb, a)
heart('heart', c(236, 44, 58), c(92, 8, 22), .75); heart('heart_off', c(70, 74, 86), c(22, 24, 32), .10)

def medal(name, face, rim, lock=False):
    x, y = grid(160); r = np.hypot(x, y); rgb = np.zeros(x.shape + (3,)); a = np.zeros(x.shape)
    rgb, a = over(rgb, a, c(20, 16, 26), .45 * sm(1.0, .72, np.hypot(x, (y - .10) / .96)))                                        # ombra a terra
    d = .86 - np.hypot(x, y + .04); rgb, a = over(rgb, a, rim * .45, sm(0, .015, d)); ring = np.minimum(d - .03, .20 - d); rgb, a = over(rgb, a, rim * (1 + bevel(d - .03, .09) - bevel(.21 - d, .06))[..., None], sm(0, .012, d - .03))
    e = .66 - np.hypot(x, y + .04); rgb, a = over(rgb, a, face * .42, sm(0, .012, e)); f = e - .035; g = 1.12 - .30 * sm(-.7, .7, y + .04); rgb, a = over(rgb, a, face * (g + .5 * bevel(f, .12))[..., None], sm(0, .012, f)); rgb, a = over(rgb, a, np.ones(3), .24 * sm(.0, .03, f - .02) * sm(-.02, -.06, y + .04 + .10 * x + .15 - .25 * x * x))
    if lock:
        s = np.abs(np.hypot(x, np.minimum(0, y + .16)) - .185); shackle = sm(.062, .045, s) * (y < .05) * (np.abs(x) < .26); shackle = np.where(y > -.16, sm(.062, .045, np.abs(np.abs(x) - .185)) * (y < .05), shackle); rgb, a = over(rgb, a, c(196, 202, 214), shackle)
        b = np.maximum(np.abs(x) - .29, np.abs(y - .14) - .20); rgb, a = over(rgb, a, c(36, 38, 48), sm(.035, .02, b)); rgb, a = over(rgb, a, c(222, 226, 236) * (1.05 - .35 * sm(-.05, .35, y))[..., None], sm(.0, -.015, b)); k = np.minimum(np.hypot(x, y - .09) - .062, np.maximum(np.abs(x) - .028, np.abs(y - .18) - .09)); rgb, a = over(rgb, a, c(46, 48, 60), sm(.0, -.012, k))
    save(name, rgb, a)
gold = c(236, 196, 96); medal('map_open', c(240, 112, 34), gold); medal('map_done', c(52, 156, 78), gold); medal('map_lock', c(92, 98, 116), c(150, 156, 172), True)

x, y = grid(200); th = np.arctan2(y + .02, x); r = np.hypot(x, y + .02); st = .84 + .13 * np.cos(th * 12); d = st - r; rgb = np.zeros(x.shape + (3,)); a = np.zeros(x.shape); rgb, a = over(rgb, a, c(20, 16, 26), .4 * sm(0, .1, st + .02 - np.hypot(x, y - .05))); rgb, a = over(rgb, a, c(70, 30, 104), sm(0, .015, d)); rgb, a = over(rgb, a, c(158, 92, 226) * (1 + .6 * bevel(d - .04, .16))[..., None], sm(0, .015, d - .04)); save('map_mini', rgb, a)
x, y = grid(160, 2); r = np.hypot(x, y); save('map_glow', np.ones(x.shape + (3,)) * c(255, 236, 160), sm(1, .45, r) ** 1.4 * .95, 2)
rn = np.random.RandomState(4); S = 2; W, H = 520, 300; yy, xx = np.mgrid[0:H * S, 0:W * S] / S; A = np.zeros(xx.shape); Z = np.full(xx.shape, -1e9); lum = np.zeros(xx.shape)
for i in range(46):
    u = rn.rand() * 2 - 1; px = W / 2 + u * 195; py = 172 - 62 * (1 - u * u) * rn.rand() + 34 * rn.rand(); r = (34 + 34 * rn.rand()) * (1 - .45 * abs(u)); q = np.hypot(xx - px, (yy - py) * 1.12) / r; nz = np.sqrt(np.clip(1 - q * q, 0, 1)); z = nz * r + rn.rand() * 12; k = .5 * nz + .30 * (py - yy) / r + .22 * (px - xx) / r; m = (q < 1) & (z > Z); Z = np.where(m, z, Z); lum = np.where(m, k, lum); A = np.maximum(A, sm(1, .72, q))
from scipy.ndimage import gaussian_filter
lum = gaussian_filter(lum, 7); A = gaussian_filter(A, 5); t = np.clip(.45 + lum, 0, 1)[..., None]; save('map_cloud', c(176, 196, 226) * (1 - t) + c(255, 255, 255) * t, A, S)

# la testa del robot = una vita; su un disco d'oro = una vita extra
hd = Image.open(OUT + 'hero_idle.png').convert('RGBA').crop((30, 2, 88, 66)); hd = hd.resize((hd.width * 9 // 4, hd.height * 9 // 4), Image.LANCZOS); m = np.asarray(hd, float) / 255; hh, ww = m.shape[:2]; yy, xx = np.mgrid[0:hh, 0:ww].astype(float)
keep = np.maximum(sm(1.04, .98, np.hypot((xx - 60) / 57, (yy - 91) / 49)), (yy < 60) * 1.); al = m[..., 3] * keep
for name, gold in (('life', False), ('life_extra', True)):
    n = 160; y, x = np.mgrid[0:n, 0:n].astype(float); rgb = np.zeros((n, n, 3)); a = np.zeros((n, n)); r = np.hypot(x - 80, y - 88)
    if gold: rgb, a = over(rgb, a, c(112, 72, 10), sm(73, 71, r)); rgb, a = over(rgb, a, c(255, 206, 70) * (1.08 - .30 * (y / n))[..., None], sm(68, 66, r))
    A = np.zeros((n, n)); C = np.zeros((n, n, 3)); ox, oy = (n - ww) // 2, 8; A[oy:oy + hh, ox:ox + ww] = al[:n - oy]; C[oy:oy + hh, ox:ox + ww] = m[:n - oy, :, :3]; ring = np.clip(gaussian_filter(A, 2.6) * 2.6, 0, 1); rgb, a = over(rgb, a, c(18, 26, 40), ring); rgb, a = over(rgb, a, C, A); save(name, rgb, a, 1)
