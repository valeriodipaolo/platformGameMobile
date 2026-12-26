"""Cassa avariata: la cassa di legno con le assi spaccate, marcia di muffa e con la carica che trapela dalle fessure (pip install cairocffi pillow numpy)."""
import os, math, random
import numpy as np, cairocffi as C
from PIL import Image, ImageFilter
D = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../app/src/main/res/drawable-nodpi/')
random.seed(4); rng = np.random.default_rng(4)
def noise(n, k):
    a = Image.fromarray((rng.random((k, k)) * 255).astype('uint8')).resize((n, n), Image.BICUBIC); return np.asarray(a).astype('f4') / 255
def make(src, out, S):
    im = Image.open(D + src + '.png').convert('RGB').resize((S, S), Image.LANCZOS); a = np.asarray(im).astype('f4') / 255
    g = a @ np.array([.3, .59, .11], 'f4')
    a = g[..., None] * np.array([.78, .74, .70], 'f4') * .86 + a * .2                       # legno ingrigito, bagnato
    m = np.clip((noise(S, 5) * .6 + noise(S, 13) * .4 - .52) * 5, 0, 1)[..., None]           # muffa
    a = a * (1 - .75 * m) + (g[..., None] * np.array([.50, .72, .28], 'f4') + .03) * .75 * m
    a = np.clip(a, 0, 1); im = Image.fromarray((a * 255).astype('uint8'))
    s = C.ImageSurface(C.FORMAT_ARGB32, S, S); c = C.Context(s); u = S / 512
    glow = C.ImageSurface(C.FORMAT_ARGB32, S, S); q = C.Context(glow)
    def crack(x, y, ang, l, w):
        P = [(x, y)]
        while l > 0:
            st = random.uniform(16, 34) * u; b = ang + random.uniform(-.8, .8); x += st * math.cos(b); y += st * math.sin(b); P.append((x, y)); l -= st
        up = [(p[0], p[1] - w * u * math.sin(math.pi * i / (len(P) - 1))) for i, p in enumerate(P)]; dn = [(p[0], p[1] + w * u * math.sin(math.pi * i / (len(P) - 1))) for i, p in enumerate(P)]
        for ctx, col in ((c, (.05, .03, .06)), (q, (.72, .30, 1.0))):
            ctx.move_to(*up[0]); [ctx.line_to(*p) for p in up[1:]]; [ctx.line_to(*p) for p in reversed(dn)]; ctx.close_path(); ctx.set_source_rgb(*col); ctx.fill()
        c.set_source_rgba(.85, .55, 1, .9); c.set_line_width(2.2 * u); c.move_to(*P[0]); [c.line_to(*p) for p in P[1:]]; c.stroke()
    for x, y, an, l, w in ((70, 150, .1, 330, 13), (330, 90, 1.7, 260, 10), (120, 390, -.25, 300, 12), (250, 260, .7, 170, 8), (400, 330, 2.4, 190, 8)): crack(x * u, y * u, an, l * u, w)
    for x, y in ((180, 262), (372, 205), (300, 420)):                                          # buchi: assi mancanti
        c.move_to((x - 34) * u, (y - 12) * u)
        for i in range(9): c.line_to((x - 34 + i * 8.5) * u, (y - 14 + random.uniform(-6, 6)) * u)
        for i in range(9): c.line_to((x + 34 - i * 8.5) * u, (y + 14 + random.uniform(-6, 6)) * u)
        c.close_path(); c.set_source_rgb(.06, .03, .08); c.fill()
    def pil(f): return Image.frombuffer('RGBa', (S, S), bytes(f.get_data()), 'raw', 'BGRa', 0, 1).convert('RGBA')
    gl = pil(glow).filter(ImageFilter.GaussianBlur(12 * u)); base = np.asarray(im).astype('f4'); G = np.asarray(gl).astype('f4')
    base = np.clip(base + G[..., :3] * (G[..., 3:] / 255) * .75, 0, 255); im = Image.fromarray(base.astype('uint8')); o = pil(s); im.paste(o, (0, 0), o); im.save(D + out + '.png')
make('r3j_crate', 'r3j_bad', 512); make('crate2d', 'crate2d_bad', 96)
