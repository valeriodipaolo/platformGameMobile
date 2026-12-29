#!/usr/bin/env python3
"""I mondi 2D aggiunti: isola (is), deserto (de), fabbrica (fa), montagna (mo, con la neve ne). Per ognuno: cielo, orizzonte, colline, atlante del terreno e atlante delle pareti
(come in gen_pareti2d.py, vedi core/Walls2D.java), pendio, ciuffi del bordo, piattaforma che cede, spine.

Uso:  python3 tools/gen_mondi2d.py [nome ...]
"""
import math, os, sys
import cairocffi as cairo
import numpy as np
from PIL import Image, ImageFilter
try: import imagequant
except ImportError: imagequant = None

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
C, P, N = 80, 320, 96
yy, xx = np.mgrid[0:P, 0:P].astype(np.float32); fx, fy = xx % C + .5, yy % C + .5


def find(n):
    for e in (".png", ".jpg"):
        if os.path.exists(os.path.join(RES, n + e)): return os.path.join(RES, n + e)
def tex(n, w, h=None, m="RGB"): return np.asarray(Image.open(find(n)).convert(m).resize((w, h or w), Image.LANCZOS)).astype(np.float32) / 255
def out(a, n, small=True):
    im = a if isinstance(a, Image.Image) else Image.fromarray((np.clip(a, 0, 1) * 255 + .5).astype(np.uint8), "RGBA" if a.shape[2] == 4 else "RGB")
    if n.endswith(".jpg"): im.convert("RGB").save(os.path.join(RES, n), quality=90); print("scritto", n, im.size); return
    if small and imagequant: im = imagequant.quantize_pil_image(im.convert("RGBA"), dithering_level=1.0, max_colors=256, min_quality=0, max_quality=100)
    im.save(os.path.join(RES, n + ".png"), optimize=True); print("scritto", n, im.size)
def wrap(a, n):
    k = np.linspace(0, 1, n)[None, :, None]; b = a[:, :-n].copy(); b[:, :n] = a[:, :n] * k + a[:, -n:] * (1 - k)
    k = k.transpose(1, 0, 2); c = b[:-n].copy(); c[:n] = b[:n] * k + b[-n:] * (1 - k); return c
def wave(seed, amp, n=P):
    r = np.random.default_rng(seed); t = np.arange(n) / n * 2 * np.pi; v = np.zeros(n)
    for k in (3, 5, 8, 13, 21, 34, 55): v += np.sin(k * t + r.uniform(0, 7)) / k ** .55
    v -= v.min(); return (v / v.max() * amp).astype(np.float32)
def surf(w, h, q=1): s = cairo.ImageSurface(cairo.FORMAT_ARGB32, int(w * q), int(h * q)); c = cairo.Context(s); c.scale(q, q); c.set_line_join(cairo.LINE_JOIN_ROUND); c.set_line_cap(cairo.LINE_CAP_ROUND); return s, c
def img(s, size=None):
    W, H = s.get_width(), s.get_height(); b = np.frombuffer(bytes(s.get_data()), np.uint8).reshape(H, W, 4)[..., [2, 1, 0, 3]].astype(np.float32); al = np.maximum(b[..., 3:], 1) / 255; b[..., :3] = np.clip(b[..., :3] / al, 0, 255)
    i = Image.fromarray(b.astype(np.uint8), "RGBA"); return i.resize(size, Image.LANCZOS) if size else i
def smooth(n, seed, octs, W):
    r = np.random.default_rng(seed); t = np.arange(W) / W * 2 * np.pi; return sum(np.sin(k * t + r.uniform(0, 7)) * a for k, a in octs)


# ---------------------------------------------------------------- terreno e pareti
def atlas(base, name, top=None, deep=0, rag=0.75, wl=7, wb=11, wt=3, r1=12., r2=22., bevel=1.0, seam=None):
    """base: trama 320x320 che si ripete; top: manto in cima (320 x quanto serve), alto circa deep pixel col bordo sfrangiato."""
    WT, WB, WL, WR = wave(1, wt), wave(2, wb), wave(3, wl), wave(4, wl); S = np.zeros((16 * C, 16 * C, 4), np.float32); big = np.full((P, P), 999, np.float32); edge = deep * .7 + wave(7, max(.01, deep * rag))
    for v in range(4):
        for h in range(4):
            t = fy - WT[None, :] if v in (0, 3) else big; b = C - fy - WB[None, :] * (1.4 if v == 3 else 1) if v in (2, 3) else big; l = fx - WL[:, None] if h in (0, 3) else big; r = C - fx - WR[:, None] if h in (2, 3) else big
            if v == 3 and wb > 4:
                if h in (0, 3): l = l - 14 * np.clip((fy - 26) / 54, 0, 1) ** 1.4
                if h in (2, 3): r = r - 14 * np.clip((fy - 26) / 54, 0, 1) ** 1.4
            qx, qy = np.minimum(l, r), np.minimum(t, b); q = np.where(t < b, r1, r2)
            d = np.where((qx < q) & (qy < q), q - np.hypot(q - np.minimum(qx, q), q - np.minimum(qy, q)), np.minimum(qx, qy)); a = np.clip(d + .5, 0, 1)
            sh = 1 + bevel * (.20 * np.exp(-np.clip(l, 0, None) / 9) - .36 * np.exp(-np.clip(r, 0, None) / 13) - .46 * np.exp(-np.clip(b, 0, None) / 20) - .35 * np.exp(-np.clip(d, 0, None) / 1.6)) + (.16 * np.exp(-np.clip(t, 0, None) / 7) if top is None else 0)
            c = base * sh[..., None]
            if top is not None and v in (0, 3):
                o = np.clip(edge[None, :] - fy + .5, 0, 1)[..., None]; c = c * (1 - .45 * np.exp(-np.clip(fy - edge[None, :], 0, None) / 6)[..., None]); g = top[(fy.astype(int)) % top.shape[0], xx.astype(int)]; c = c * (1 - o) + g * (1 - .25 * np.clip(fy / max(deep, 1) - .5, 0, 1))[..., None] * o
            S[v * P:v * P + P, h * P:h * P + P, :3] = np.clip(c, 0, 1); S[v * P:v * P + P, h * P:h * P + P, 3] = a
    out(S, name)
    return edge


def slope(base, top, deep, name, fringe=None):
    """Pendio a 45 gradi, come in gen_slopes.py: 96 x (28 + 96 + 33)."""
    q = 2; M, T, B = N * q, 28 * q, 33 * q; b = np.asarray(Image.fromarray((np.clip(base, 0, 1) * 255).astype(np.uint8)).resize((N * 4, N * 4), Image.LANCZOS).crop((0, 0, N, N)).resize((M, M), Image.LANCZOS)) / 255.
    g = np.asarray(Image.fromarray((np.clip(top, 0, 1) * 255).astype(np.uint8)).resize((N * 4, int(top.shape[0] * 1.2)), Image.LANCZOS).crop((0, 0, N, int(top.shape[0] * 1.2))).resize((M, int(top.shape[0] * 1.2 * q)), Image.LANCZOS)) / 255.
    I = np.zeros((M + T + B, M, 4)); band = int(deep * 1.2 * q * 1.05); f = None if fringe is None else np.asarray(fringe.convert("RGBA").resize((M, T), Image.LANCZOS)) / 255.
    for x in range(M):
        y0 = T + M - x; e = band + int(3 * q * math.sin(x / M * 2 * math.pi * 3))
        for y in range(y0, I.shape[0]):
            k = y - y0
            if k < e: I[y, x, :3] = g[min(k, g.shape[0] - 1), x]; I[y, x, 3] = 1
            elif y < M + T: I[y, x, :3] = b[y - T, x] * (1 - .45 * math.exp(-(k - e) / (6 * q))); I[y, x, 3] = 1
        if f is not None:
            for j in range(T):
                y = y0 - int(.27 / .29 * T) + j; a = f[j, x, 3]
                if 0 <= y < I.shape[0]: I[y, x, :3] = I[y, x, :3] * (1 - a) + f[j, x, :3] * a; I[y, x, 3] = max(I[y, x, 3], a)
    out(Image.fromarray((I * 255).astype(np.uint8), "RGBA").resize((N, N + 61), Image.LANCZOS), name, False)


def blades(name, cols, n, hmin, hmax, wid, seed=3, bend=5):
    s, c = surf(96, 28, 4); r = np.random.default_rng(seed)
    for i in range(n):
        x, h, w, b = 96 * (i + r.random()) / n, hmin + (hmax - hmin) * r.random(), wid * (.7 + .6 * r.random()), bend * (r.random() - .5) * 2; k = cols[int(r.integers(len(cols)))]
        for dx in (-96, 0, 96): c.move_to(x - w + dx, 28.5); c.curve_to(x - w * .6 + dx, 28 - h * .5, x + b * .5 + dx, 28 - h * .8, x + b + dx, 28 - h); c.curve_to(x + b * .5 + w * .5 + dx, 28 - h * .7, x + w * .7 + dx, 28 - h * .4, x + w + dx, 28.5); c.close_path(); c.set_source_rgb(*k); c.fill_preserve(); c.set_source_rgba(k[0] * .35, k[1] * .35, k[2] * .3, .55); c.set_line_width(.5); c.stroke()
    i = img(s, (96, 28)); out(i, name, False); return i


# ---------------------------------------------------------------- fondali
def peaks(W, H, spec, name, base_fade=(.62, .70, .80), seed=1):
    """File di vette con un versante in luce e uno in ombra, come nei monti dell'estate. spec: (cime [(x, y, pendenza)], luce, ombra, quota della neve)."""
    a = np.zeros((H, W, 4), np.float32); X = np.arange(W); r = np.random.default_rng(seed); Y = np.arange(H)[:, None]
    g = r.random((H, W)); g = np.asarray(Image.fromarray((g * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.3))).astype(np.float32) / 255; g = (g - g.mean()) / g.std()
    g2 = np.asarray(Image.fromarray((r.random((H // 5 + 1, W // 3 + 1)) * 255).astype(np.uint8)).resize((W, H), Image.BICUBIC)).astype(np.float32) / 255 - .5
    for ps, lit, dark, snow in spec:
        top = np.full(W, 1e9); own = np.zeros(W, int)
        for i, (px, py, sl) in enumerate(ps):
            dx = np.abs((X - px + W / 2) % W - W / 2); y = py + dx * sl * (1 - .18 * np.clip(dx / 260, 0, 1)); own = np.where(y < top, i, own); top = np.minimum(top, y)
        top = top + smooth(W, seed + 5, [(23, 3), (61, 2.4), (127, 1.8), (211, 1.4)], W); pxs = np.array([p[0] for p in ps])[own]; pys = np.array([p[1] for p in ps])[own]
        side = (X - pxs + W / 2) % W - W / 2; rib = (Y - pys) * .34 + 26 * np.sin(Y / 17. + own) + 12 * np.sin(Y / 7. + own * 2) + 46 * g2; shadow = np.clip((side - rib) / 5 + .5, 0, 1)
        c = np.array(lit) * (1 - shadow[..., None]) + np.array(dark) * shadow[..., None]; c = c * (1 + .075 * g[..., None] + .22 * g2[..., None])
        if snow is not None:
            line = snow + 16 * np.sin(X / 9. + own) + 10 * np.sin(X / 3.7) + 60 * g2; s = np.clip((line - Y) / 4 + .5, 0, 1)[..., None]; c = c * (1 - s) + (np.array([.96, .98, 1.0]) * (1 - shadow[..., None]) + np.array([.66, .76, .90]) * shadow[..., None]) * (1 + .03 * g[..., None]) * s
        f = np.clip((Y - pys) / H, 0, 1)[..., None] ** 1.6 * .55; c = c * (1 - f) + np.array(base_fade) * f; m = np.clip(Y - top[None, :] + .5, 0, 1)
        a[..., :3] = a[..., :3] * (1 - m[..., None]) + c * m[..., None]; a[..., 3] = np.maximum(a[..., 3], m)
    out(a, name)


def sky(name, stops, clouds=None, sun=None):
    W, H = 1536, 768; t = np.linspace(0, 1, H); a = np.stack([np.interp(t, [s[0] for s in stops], [s[1][k] for s in stops]) for k in range(3)], -1)[:, None].repeat(W, 1)
    if clouds:
        b = tex("bg_sky", W, H); w = np.clip((b.min(2) - .52) / .42, 0, 1); q = np.linspace(0, 1, 200)[None]; w[:, :200] = w[:, :200] * q + 0 * (1 - q); w[:, -200:] = w[:, -200:] * q[:, ::-1]; w = w * np.clip((.62 - t) / .2, 0, 1)[:, None]; a = a * (1 - w[..., None] * clouds[1]) + np.array(clouds[0]) * w[..., None] * clouds[1]
    if sun:
        Y, X = np.mgrid[0:H, 0:W]; d = np.hypot(X - sun[0] * W, Y - sun[1] * H) / H; g = np.exp(-(d / sun[2]) ** 2)[..., None] * .8 + np.clip((sun[2] * .42 - d) * 160, 0, 1)[..., None]; a = a * (1 - np.clip(g, 0, 1)) + np.array(sun[3]) * np.clip(g, 0, 1)
    out(a.astype(np.float32), name + ".jpg")


# ================================================================ montagna
def montagna():
    rk = wrap(tex("o2_cliff", P + 64), 64); lum = rk.mean(2); lum /= lum.mean()
    turf = wrap(tex("r3w_turf", P + 32), 32) * np.array([1.25, 1.12, .95]); turf = turf / turf.mean() * np.array([.40, .52, .20]).mean()
    blur = np.asarray(Image.fromarray((np.clip(np.tile(lum, (3, 3)) * .5, 0, 1) * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(14))).astype(np.float32)[P:2 * P, P:2 * P] / 255; blur /= blur.mean()
    soil = lum[..., None] ** 1.1 * np.array([.47, .44, .42]) * (.75 + .25 * blur[..., None]); wall = lum[..., None] ** 1.25 * np.array([.60, .61, .64])
    grass = np.clip(np.tile(tex("tile_grass", 80)[:30], (1, 4, 1)) * np.array([1.12, 1.0, .9]), 0, 1); r = np.random.default_rng(2)
    f = blades("mo_fringe", [(.42, .66, .20), (.52, .74, .26), (.33, .56, .17)], 34, 10, 21, 2.1)
    atlas(soil, "mo_ground", grass, 20); atlas(wall, "mo_walls", grass, 9, wl=9, wb=15); slope(soil, grass, 20, "mo_slope", f)
    n = r.random((60, P)); n = np.asarray(Image.fromarray((n * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(2))) / 255.; n = (n - n.mean()) * 1.6
    snow = np.clip(np.array([.93, .96, 1.0]) + n[..., None] * np.array([.5, .4, .25]), 0, 1); snow = snow * (1 - .22 * np.linspace(0, 1, 60) ** 2)[:, None, None]
    cold = lum[..., None] ** 1.2 * np.array([.42, .47, .56]) * (.8 + .2 * blur[..., None]); f = blades("ne_fringe", [(.94, .97, 1), (.86, .92, 1), (1, 1, 1)], 15, 7, 13, 6.5, 5, 2)
    atlas(cold, "ne_ground", snow, 26); atlas(lum[..., None] ** 1.3 * np.array([.52, .58, .68]), "ne_walls", snow, 15, wl=9, wb=15); slope(cold, snow, 26, "ne_slope", f)
    R = np.random.default_rng(12)
    peaks(2048, 700, [([(190, 170, 1.05), (560, 60, 1.15), (900, 200, .95), (1290, 20, 1.2), (1660, 150, 1.0), (1950, 90, 1.1)], (.60, .67, .77), (.42, .49, .60), 250),
                      ([(60, 330, .9), (400, 300, .95), (760, 350, .85), (1080, 290, 1.0), (1480, 340, .9), (1830, 300, .95)], (.52, .56, .62), (.33, .38, .46), 340)], "mo_mountains", (.66, .75, .86), 3)
    hills = Image.open(find("bg_hills")).convert("RGBA"); a = np.asarray(hills).astype(np.float32) / 255; L = a[..., :3].mean(2, keepdims=True); a[..., :3] = np.clip(a[..., :3] * .55 + L * np.array([.36, .52, .46]), 0, 1); out(a, "mo_hills")
    # la passerella di assi legate che cede, il cardo che punge
    s, c = surf(96, 96, 4)
    for k in range(4):
        x = 2 + k * 23.4; g = cairo.LinearGradient(x, 0, x + 21, 0); g.add_color_stop_rgb(0, .74, .55, .34); g.add_color_stop_rgb(1, .47, .31, .18); c.rectangle(x, 4 + k % 2 * 2, 21, 25); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.20, .12, .07); c.set_line_width(2.4); c.stroke()
        for q in range(3): c.move_to(x + 5 + q * 5, 8 + k % 2 * 2); c.line_to(x + 4 + q * 5.5, 25 + k % 2 * 2); c.set_source_rgba(.25, .15, .08, .5); c.set_line_width(1); c.stroke()
    for y in (10, 22): c.move_to(0, y); c.line_to(96, y); c.set_source_rgb(.24, .17, .10); c.set_line_width(5); c.stroke_preserve(); c.set_source_rgb(.84, .74, .52); c.set_line_width(2.8); c.set_dash([4, 2.5]); c.stroke(); c.set_dash([])
    out(img(s, (96, 96)), "mo_crumble", False); thistle()


def thistle():
    s, c = surf(96, 76, 4); r = np.random.default_rng(1)
    for sx, hx, hy, k in ((48, 48, 24, 1.0), (40, 20, 40, .72), (56, 77, 42, .72)):
        c.move_to(sx, 76); c.curve_to(sx, 62, hx, 64, hx, hy + 10); c.set_source_rgb(.15, .24, .12); c.set_line_width(6); c.stroke_preserve(); c.set_source_rgb(.42, .60, .34); c.set_line_width(3.4); c.stroke()
        for i in range(17): a = math.pi * (1.05 + .9 * i / 16); c.move_to(hx, hy); c.line_to(hx + 21 * k * math.cos(a), hy + 21 * k * math.sin(a)); c.set_source_rgb(.36, .10, .40); c.set_line_width(4.2 * k); c.stroke_preserve(); c.set_source_rgb(.80, .40, .86); c.set_line_width(2.2 * k); c.stroke()
        c.arc(hx, hy + 5, 11.5 * k, 0, 7); c.set_source_rgb(.38, .56, .32); c.fill_preserve(); c.set_source_rgb(.14, .22, .12); c.set_line_width(2.4); c.stroke()
        for i in range(9): a = math.pi * (-.1 + 1.2 * i / 8); c.move_to(hx + 9 * k * math.cos(a), hy + 5 + 9 * k * math.sin(a)); c.line_to(hx + 19 * k * math.cos(a), hy + 5 + 19 * k * math.sin(a)); c.set_source_rgb(.14, .22, .12); c.set_line_width(2.2); c.stroke()
    for sg in (-1, 1): c.move_to(48, 72); c.line_to(48 + sg * 16, 58); c.line_to(48 + sg * 20, 66); c.line_to(48 + sg * 34, 58); c.line_to(48 + sg * 33, 68); c.line_to(48 + sg * 46, 68); c.line_to(48 + sg * 24, 76); c.close_path(); c.set_source_rgb(.42, .60, .34); c.fill_preserve(); c.set_source_rgb(.14, .22, .12); c.set_line_width(2.2); c.stroke()
    out(img(s, (96, 76)), "mo_thorn", False)


# ================================================================ isola
def isola():
    sd = wrap(tex("r3j_sand", P + 64), 64); sd = sd / sd.mean((0, 1)); r = np.random.default_rng(4); wet = np.clip(sd ** 1.3 * np.array([.72, .54, .34]), 0, 1); top = np.clip(sd[:60] ** 1.1 * np.array([.98, .87, .62]), 0, 1)
    s, c = surf(P, P)                                                  # conchiglie e sassi nella sabbia bagnata
    for i in range(34):
        x, y, q = r.random() * P, r.random() * P, 3 + 4 * r.random(); k = [(.95, .86, .76), (.90, .66, .56), (.58, .50, .44)][i % 3]
        c.save(); c.translate(x, y); c.rotate(r.random() * 6); c.scale(1, .7); c.arc(0, 0, q, 0, 7); c.set_source_rgb(*k); c.fill_preserve(); c.set_source_rgba(.25, .16, .10, .8); c.set_line_width(1.2); c.stroke(); c.restore()
    a = np.asarray(img(s)).astype(np.float32) / 255; wet = wet * (1 - a[..., 3:]) + a[..., :3] * a[..., 3:]
    f = blades("is_fringe", [(.40, .66, .22), (.52, .74, .28), (.66, .76, .36)], 11, 9, 24, 2.3, 9, 9); atlas(wet, "is_ground", top, 26, .5); slope(wet, top, 26, "is_slope", f)
    st = wrap(tex("r3j_temple", P + 32), 32); st = np.clip(st * np.array([1.12, 1.04, .92]) * 1.12, 0, 1); green = np.clip(np.tile(tex("tile_grass", 80)[:30], (1, 4, 1)), 0, 1); atlas(st, "is_walls", green, 11, wl=4, wb=6, bevel=.9)
    sky("is_sky", [(0, (.10, .48, .86)), (.45, (.36, .76, .96)), (.75, (.80, .95, .98)), (1, (.98, .97, .88))], ((1, 1, 1), .95), None)
    # il mare con le isole, poi la fila di palme
    W, H = 2048, 512; s, c = surf(W, H); g = cairo.LinearGradient(0, 200, 0, H); g.add_color_stop_rgb(0, .10, .56, .76); g.add_color_stop_rgb(.25, .12, .68, .80); g.add_color_stop_rgb(1, .40, .88, .84)
    for x, w, h in ((230, 210, 120), (760, 150, 74), (1130, 300, 165), (1640, 180, 95), (1960, 130, 60)):
        for dx in (0, W, -W):
            c.move_to(x - w + dx, 203); 
            for i in range(41): u = i / 40; c.line_to(x - w + 2 * w * u + dx, 203 - h * (math.sin(math.pi * u) ** 1.3) * (.82 + .18 * math.sin(u * 19 + x)) - (h * .5 * math.exp(-((u - .42) * 9) ** 2)))
            c.close_path(); q = cairo.LinearGradient(x - w + dx, 0, x + w + dx, 0); q.add_color_stop_rgb(0, .50, .76, .62); q.add_color_stop_rgb(.45, .40, .68, .56); q.add_color_stop_rgb(1, .24, .48, .50); c.set_source(q); c.fill()
            c.move_to(x - w * 1.06 + dx, 204); c.curve_to(x - w * .5 + dx, 194, x + w * .5 + dx, 194, x + w * 1.06 + dx, 204); c.close_path(); c.set_source_rgb(.96, .90, .70); c.fill()
    c.rectangle(0, 200, W, H); c.set_source(g); c.fill()
    for i in range(520):
        y = 204 + 300 * r.random() ** 1.6; w = 8 + (y - 200) * .35 * r.random(); x = r.random() * W
        for dx in (0, -W): c.move_to(x + dx, y); c.curve_to(x + w * .3 + dx, y - 2, x + w * .7 + dx, y - 2, x + w + dx, y); c.set_source_rgba(1, 1, 1, .18 + .4 * r.random()); c.set_line_width(.8 + (y - 200) / 160); c.stroke()
    out(img(s), "is_mountains"); palms()
    s, c = surf(96, 96, 4)                                             # guscio di canne che cede
    for k in range(5):
        x = 1 + k * 19; g = cairo.LinearGradient(x, 0, x + 18, 0); g.add_color_stop_rgb(0, .92, .82, .46); g.add_color_stop_rgb(.4, .84, .70, .34); g.add_color_stop_rgb(1, .52, .40, .16); c.rectangle(x, 3 + (k % 2) * 3, 17, 27); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.26, .18, .07); c.set_line_width(2.2); c.stroke(); c.move_to(x, 17 + (k % 2) * 3); c.line_to(x + 17, 17 + (k % 2) * 3); c.set_source_rgba(.32, .22, .08, .8); c.set_line_width(2); c.stroke()
    for y in (11, 25): c.move_to(0, y); c.line_to(96, y); c.set_source_rgb(.22, .30, .12); c.set_line_width(5); c.stroke_preserve(); c.set_source_rgb(.48, .62, .26); c.set_line_width(2.8); c.stroke()
    out(img(s, (96, 96)), "is_crumble", False)
    s, c = surf(96, 76, 4)                                             # canne appuntite
    for i, (x, h, l) in enumerate(((14, 44, -9), (82, 44, 9), (30, 60, -5), (66, 60, 5), (48, 70, 0))):
        c.move_to(x - 7, 76); c.line_to(x - 6 + l, 76 - h * .62); c.line_to(x + l * 1.6, 76 - h); c.line_to(x + 6 + l, 76 - h * .62); c.line_to(x + 7, 76); c.close_path(); g = cairo.LinearGradient(x - 7, 0, x + 7, 0); g.add_color_stop_rgb(0, .96, .88, .56); g.add_color_stop_rgb(1, .56, .42, .18); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.22, .14, .06); c.set_line_width(2.6); c.stroke()
        c.move_to(x - 6 + l * .9, 76 - h * .5); c.line_to(x + 6 + l * .9, 76 - h * .5); c.set_source_rgb(.62, .16, .10); c.set_line_width(5); c.stroke()
    out(img(s, (96, 76)), "is_thorn", False)


def frond(c, x, y, l, a, k):
    """Una foglia di palma: la nervatura curva e le foglioline."""
    ex, ey = x + l * math.cos(a), y + l * math.sin(a) + l * .42; mx, my = x + l * .55 * math.cos(a), y + l * .75 * math.sin(a) - l * .10
    for i in range(1, 23):
        t = i / 22; px = (1 - t) ** 2 * x + 2 * t * (1 - t) * mx + t * t * ex; py = (1 - t) ** 2 * y + 2 * t * (1 - t) * my + t * t * ey; dx, dy = 2 * (1 - t) * (mx - x) + 2 * t * (ex - mx), 2 * (1 - t) * (my - y) + 2 * t * (ey - my); n = math.hypot(dx, dy); q = l * .30 * math.sin(math.pi * min(1, t * .92 + .08)) ** .7
        for s in (-1, 1): c.move_to(px, py); c.line_to(px + q * (dx / n * .55 - s * dy / n * .8), py + q * (dy / n * .55 + s * dx / n * .8) + q * .25); c.set_source_rgb(*(np.array(k) * (1.1 if s > 0 else .8))); c.set_line_width(max(1, l * .045)); c.stroke()


def palm(c, x, y, h, lean, k, tr=(.50, .38, .26)):
    X, Y = x + lean, y - h; pts = [(x + lean * t * t, y - h * t) for t in np.linspace(0, 1, 24)]
    for i in range(23): w = h * .058 * (1 - .45 * i / 23); c.move_to(*pts[i]); c.line_to(*pts[i + 1]); c.set_source_rgb(*(np.array(tr) * (1.0 if i % 2 else .82))); c.set_line_width(w); c.stroke()
    for i, a in enumerate((-2.9, -2.45, -1.95, -1.2, -.7, -.25, .1, 3.05)): frond(c, X, Y, h * .52, a, np.array(k) * (.85 + .06 * i))
    for i in range(3): c.arc(X - h * .03 + i * h * .03, Y + h * .025, h * .028, 0, 7); c.set_source_rgb(.36, .22, .12); c.fill()


def palms():
    W, H = 2048, 560; s, c = surf(W, H); r = np.random.default_rng(7)
    top = 190 + smooth(W, 3, [(2, 14), (5, 9), (11, 5)], W); c.move_to(0, H)
    for x in range(W): c.line_to(x, top[x] + 60)
    c.line_to(W, H); c.close_path(); g = cairo.LinearGradient(0, 190, 0, H); g.add_color_stop_rgb(0, .36, .62, .34); g.add_color_stop_rgb(1, .16, .38, .20); c.set_source(g); c.fill()
    for lay, (n, y0, hh, k) in enumerate(((26, 70, 150, (.42, .68, .44)), (20, 130, 190, (.28, .56, .28)), (15, 230, 230, (.18, .44, .18)))):
        for i in range(n):
            x = (i + r.random() * .7) * W / n; y = top[int(x) % W] + y0 + 30 * r.random(); h = hh * (.8 + .4 * r.random()); le = (r.random() - .5) * h * .5
            for dx in (0, W, -W): palm(c, x + dx, y, h, le, k)
        for i in range(n * 5):
            x = r.random() * W; y = top[int(x)] + y0 + 6 + 26 * r.random(); q = 20 + 26 * r.random() + lay * 10
            for dx in (0, W, -W):
                for a in np.linspace(-2.9, -.25, 9): c.move_to(x + dx, y + q * .4); c.line_to(x + dx + q * math.cos(a), y + q * .4 + q * math.sin(a) * .9); c.set_source_rgb(*(np.array(k) * (.75 + .5 * r.random()))); c.set_line_width(4 + lay * 2); c.stroke()
        g = cairo.LinearGradient(0, 190 + y0, 0, H); q = np.array(k); g.add_color_stop_rgba(0, *(q * .8), 0); g.add_color_stop_rgba(.35, *(q * .72), .9); g.add_color_stop_rgba(1, *(q * .55), 1); c.rectangle(0, 190 + y0, W, H); c.set_source(g); c.fill()
    out(img(s), "is_hills")
    s, c = surf(620, 700, 2); palm(c, 260, 696, 470, 60, (.30, .64, .22), (.62, .47, .32)); out(img(s, (620, 700)), "is_palm")


# ================================================================ deserto
def deserto():
    sd = wrap(tex("r3s_sand", P + 64), 64); sd = sd / sd.mean((0, 1)); L = np.zeros((P, P, 1), np.float32); w = wave(5, 9)
    for y in range(P): L[y, :, 0] = .5 + .5 * np.sin((y + w) / P * 2 * np.pi * 9)
    base = np.clip(sd ** 1.2 * (np.array([.78, .52, .30]) * (.86 + .20 * L)), 0, 1); d = wrap(tex("r3s_dune", P + 32, 160 + 32), 32); d = d / d.mean((0, 1)); top = np.clip(d[:60] ** .8 * np.array([.97, .76, .46]), 0, 1)
    f = blades("de_fringe", [(.86, .72, .42), (.74, .62, .34), (.62, .60, .30)], 6, 5, 17, 1.5, 4, 7); atlas(base, "de_ground", top, 24, .5); slope(base, top, 24, "de_slope", f)
    # arenaria a grandi blocchi, coi segni incisi
    st = wrap(tex("r3s_stone", P + 32), 32); st = st / st.mean((0, 1)); st = np.clip((.62 * st + .38) * np.array([.86, .60, .38]), 0, 1); s, c = surf(P, P); r = np.random.default_rng(3)
    for j in range(4):
        c.rectangle(0, j * 80 - 1, P, 2.6); c.set_source_rgba(.26, .13, .06, .75); c.fill(); c.rectangle(0, j * 80 + 1.6, P, 1.6); c.set_source_rgba(1, .88, .66, .5); c.fill()
        for i in range(2): x = i * 160 + (80 if j % 2 else 0); c.rectangle(x - 1, j * 80, 2.6, 80); c.set_source_rgba(.26, .13, .06, .75); c.fill(); c.rectangle(x + 1.6, j * 80, 1.6, 80); c.set_source_rgba(1, .88, .66, .5); c.fill()
    def glyph(x, y, k):
        for off, col in ((1.4, (1, .88, .66, .55)), (0, (.30, .15, .07, .85))):
            c.save(); c.translate(x + off, y + off); c.set_source_rgba(*col); c.set_line_width(3.2)
            if k == 0: c.arc(0, 0, 11, 0, 7); c.stroke(); [(c.move_to(15 * math.cos(a), 15 * math.sin(a)), c.line_to(21 * math.cos(a), 21 * math.sin(a)), c.stroke()) for a in np.arange(8) * .785]
            elif k == 1: [(c.move_to(-20, q), c.curve_to(-12, q - 9, -7, q - 9, 0, q), c.curve_to(7, q + 9, 12, q + 9, 20, q), c.stroke()) for q in (-10, 2, 14)]
            elif k == 2: c.move_to(-18, 14); c.line_to(0, -16); c.line_to(18, 14); c.close_path(); c.stroke(); c.arc(0, 5, 4, 0, 7); c.stroke()
            else: c.move_to(0, 18); c.line_to(0, -2); c.stroke(); c.arc(0, -10, 8, 0, 7); c.stroke(); c.move_to(-12, 4); c.line_to(12, 4); c.stroke()
            c.restore()
    glyph(80, 41, 0); glyph(240, 121, 1); glyph(0, 201, 2); glyph(320, 201, 2); glyph(160, 281, 3); a = np.asarray(img(s)).astype(np.float32) / 255; st = st * (1 - a[..., 3:]) + a[..., :3] * a[..., 3:]; atlas(st, "de_walls", None, 0, wl=3, wb=4, wt=2, r1=7, r2=9)
    sky("de_sky", [(0, (.20, .50, .80)), (.35, (.52, .74, .88)), (.62, (.96, .88, .70)), (.8, (1.0, .80, .52)), (1, (.98, .72, .42))], None, (.72, .30, .16, (1, .97, .82)))
    m = Image.open(find("r3s_mountains")).convert("RGBA"); print("monti", m.size); mesas()
    s, c = surf(96, 96, 4); g = cairo.LinearGradient(0, 0, 0, 34); g.add_color_stop_rgb(0, .96, .78, .50); g.add_color_stop_rgb(1, .60, .38, .20)
    c.move_to(1, 3); c.line_to(95, 3); c.line_to(95, 24); c.line_to(80, 32); c.line_to(62, 26); c.line_to(48, 35); c.line_to(30, 27); c.line_to(16, 33); c.line_to(1, 24); c.close_path(); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.30, .16, .07); c.set_line_width(2.4); c.stroke()
    for p in (((22, 3), (28, 14), (20, 24)), ((52, 3), (46, 12), (54, 20), (48, 34)), ((78, 3), (72, 15), (80, 30)), ((28, 14), (46, 12)), ((54, 20), (72, 15))): c.move_to(*p[0]); [c.line_to(*q) for q in p[1:]]; c.set_source_rgba(.34, .18, .08, .9); c.set_line_width(1.8); c.stroke()
    out(img(s, (96, 96)), "de_crumble", False)
    s, c = surf(96, 76, 4)                                             # cactus
    def arm(pts, w): c.move_to(*pts[0]); [c.line_to(*q) for q in pts[1:]]; c.set_source_rgb(.10, .24, .10); c.set_line_width(w + 5); c.stroke_preserve(); c.set_source_rgb(.34, .62, .28); c.set_line_width(w); c.stroke()
    arm([(24, 40), (24, 56), (46, 60)], 12); arm([(74, 32), (74, 50), (50, 54)], 12); arm([(48, 76), (48, 16)], 20)
    for x, y0, y1 in ((42, 14, 76), (48, 10, 76), (54, 14, 76), (24, 38, 54), (74, 30, 48)):
        c.move_to(x, y0); c.line_to(x, y1); c.set_source_rgba(.14, .34, .13, .7); c.set_line_width(1.6); c.stroke()
        for y in np.arange(y0 + 3, y1, 7): c.move_to(x - 4, y - 3); c.line_to(x, y); c.line_to(x + 4, y - 3); c.set_source_rgb(1, .98, .86); c.set_line_width(1.3); c.stroke()
    c.arc(48, 7, 6, 0, 7); c.set_source_rgb(.96, .36, .52); c.fill_preserve(); c.set_source_rgb(.36, .08, .16); c.set_line_width(2); c.stroke(); out(img(s, (96, 76)), "de_thorn", False)


def mesas():
    W, H = 2048, 512; s, c = surf(W, H); r = np.random.default_rng(9)
    for lay, (y, k, sc) in enumerate(((330, (.86, .62, .50), .8), (400, (.80, .48, .32), 1.05))):
        for x, w, h in (((170, 150, 190), (520, 90, 260), (900, 210, 150), (1350, 120, 230), (1760, 180, 170)) if lay == 0 else ((330, 120, 170), (760, 70, 230), (1150, 160, 130), (1560, 90, 210), (1960, 140, 150))):
            w, h = w * sc, h * sc
            for dx in (0, W, -W):
                pts = [(x - w * 1.5, y + 40), (x - w * 1.12, y - h * .30), (x - w * .92, y - h * .34), (x - w * .84, y - h), (x + w * .80, y - h), (x + w * .9, y - h * .36), (x + w * 1.14, y - h * .30), (x + w * 1.55, y + 40)]; c.new_path(); [c.line_to(q[0] + dx, q[1] + 3 * math.sin(i * 5 + x)) for i, q in enumerate(pts)]; c.close_path(); c.save(); c.clip_preserve()
                g = cairo.LinearGradient(x - w + dx, 0, x + w + dx, 0); q = np.array(k); g.add_color_stop_rgb(0, *np.clip(q * 1.18, 0, 1)); g.add_color_stop_rgb(.52, *q); g.add_color_stop_rgb(.60, *(q * .74)); g.add_color_stop_rgb(1, *(q * .66)); c.set_source(g); c.fill()
                for b in range(11): yb = y - h + h * b / 7.; c.rectangle(x - w * 1.7 + dx, yb, w * 3.4, h * .045 * (1 + b % 3)); c.set_source_rgba(.42, .16, .08, .13 + .07 * (b % 2)); c.fill()
                for b in range(26): xb = x - w + 2 * w * r.random() + dx; c.move_to(xb, y - h); c.line_to(xb + 4, y - h * .3); c.set_source_rgba(.30, .10, .06, .16); c.set_line_width(1 + 3 * r.random()); c.stroke()
                c.restore()
    g = cairo.LinearGradient(0, 330, 0, H); g.add_color_stop_rgba(0, .98, .78, .52, 0); g.add_color_stop_rgba(.5, .96, .74, .48, .9); g.add_color_stop_rgba(1, .94, .70, .44, 1); c.rectangle(0, 330, W, H); c.set_source(g); c.fill(); out(img(s), "de_mountains")
    W, H = 2048, 560; a = np.zeros((H, W, 4), np.float32); Y = np.arange(H)[:, None]; X = np.arange(W)
    for lay, (y0, am, k, seed) in enumerate(((70, 34, (.95, .74, .48), 2), (170, 52, (.90, .64, .36), 5), (290, 60, (.80, .52, .27), 8))):
        t = np.arange(W) / W * 2 * np.pi; n = 3 + lay; ph = (t * n + .6 * np.sin(t * 2 + seed)) % (2 * np.pi) / (2 * np.pi); prof = np.where(ph < .72, ph / .72, 1 - (ph - .72) / .28); prof = prof ** 1.25; top = y0 + am * 1.6 * (1 - prof) + 6 * np.sin(t * 5 + seed)
        lee = np.clip((ph - .72 + (Y - top) / 900.) * 60, 0, 1) * np.clip((ph - .52) / .18, 0, 1); d = np.clip(Y - top, 0, None); rip = np.sin((d * .28 + 7 * np.sin(X / 90. + d / 50.)) + X / 46.) * np.exp(-d / 260.); c = np.array(k) * (1.10 - .36 * lee[..., None] + .055 * rip[..., None] - .00045 * d[..., None]); m = np.clip(Y - top + .5, 0, 1)
        a[..., :3] = a[..., :3] * (1 - m[..., None]) + np.clip(c, 0, 1) * m[..., None]; a[..., 3] = np.maximum(a[..., 3], m)
    out(a, "de_hills")


# ================================================================ fabbrica
def fabbrica():
    r = np.random.default_rng(5); fl = wrap(tex("r3f_panel", P + 32), 32).mean(2, keepdims=True); fl = fl / fl.mean(); base = np.clip((.4 + .6 * fl) * np.array([.36, .39, .44]), 0, 1); s, c = surf(P, P)
    for j in range(4):                                                  # piastre rivettate, qualche feritoia
        for i in range(4):
            x, y = i * 80, j * 80
            if (i + j) % 2 == 0: c.rectangle(x + .5, y + .5, 159 if i < 3 else 79, 79); c.set_source_rgba(.08, .09, .11, .85); c.set_line_width(2.6); c.stroke(); c.move_to(x + 3, y + 3); c.line_to(x + 156, y + 3); c.set_source_rgba(1, 1, 1, .16); c.set_line_width(1.6); c.stroke()
            for q in ((9, 9), (71, 9), (9, 71), (71, 71)): c.arc(x + q[0], y + q[1], 3, 0, 7); c.set_source_rgb(.56, .60, .66); c.fill_preserve(); c.set_source_rgba(.08, .09, .11, .9); c.set_line_width(1.2); c.stroke()
    for x, y in ((104, 28), (264, 188)):
        for k in range(4): c.rectangle(x, y + k * 9, 32, 4.5); c.set_source_rgb(.09, .10, .12); c.fill()
    a = np.asarray(img(s)).astype(np.float32) / 255; base = base * (1 - a[..., 3:]) + a[..., :3] * a[..., 3:]
    s, c = surf(P, 40)
    c.rectangle(0, 0, P, 40); c.set_source_rgb(.98, .77, .14); c.fill()
    for k in range(-1, 9): c.move_to(k * 40, 22); c.line_to(k * 40 + 20, 22); c.line_to(k * 40 + 38, 6); c.line_to(k * 40 + 18, 6); c.close_path(); c.set_source_rgb(.13, .13, .15); c.fill()
    for y, h, k in ((0, 6, (.74, .78, .84)), (22, 5, (.50, .54, .60)), (5.4, 1.4, (.10, .10, .12)), (21.4, 1.2, (.10, .10, .12)), (0, 1.6, (.95, .97, 1))): c.rectangle(0, y, P, h); c.set_source_rgb(*k); c.fill()
    top = np.asarray(img(s)).astype(np.float32)[..., :3] / 255; atlas(base, "fa_ground", top, 37, .02, wl=.5, wb=.5, wt=.3, r1=5, r2=5); slope(base, top, 26, "fa_slope")
    Image.new("RGBA", (96, 28)).save(os.path.join(RES, "fa_fringe.png"))
    # mattoni scuri con telaio d'acciaio
    s, c = surf(P, P); c.rectangle(0, 0, P, P); c.set_source_rgb(.24, .17, .16); c.fill()
    for j in range(16):
        for i in range(-1, 9): k = .82 + .36 * r.random() if i >= 0 else 1; c.rectangle(i * 40 + (20 if j % 2 else 0) + 1.2, j * 20 + 1.2, 37.4, 17.4); c.set_source_rgb(.55 * k, .30 * k, .24 * k); c.fill(); c.rectangle(i * 40 + (20 if j % 2 else 0) + 1.2, j * 20 + 1.2, 37.4, 2.2); c.set_source_rgba(1, .8, .7, .16); c.fill()
    bk = np.asarray(img(s)).astype(np.float32)[..., :3] / 255; bk[:, 0:20] = bk[:, 280:300]; bk = np.clip(bk * (.7 + .3 * fl), 0, 1); s, c = surf(P, 40); g = cairo.LinearGradient(0, 0, 0, 24); g.add_color_stop_rgb(0, .80, .84, .90); g.add_color_stop_rgb(.5, .52, .57, .64); g.add_color_stop_rgb(1, .30, .33, .38); c.rectangle(0, 0, P, 40); c.set_source(g); c.fill()
    for i in range(8): c.arc(20 + i * 40, 11, 3.4, 0, 7); c.set_source_rgb(.86, .89, .94); c.fill_preserve(); c.set_source_rgb(.14, .15, .18); c.set_line_width(1.3); c.stroke()
    atlas(bk, "fa_walls", np.asarray(img(s)).astype(np.float32)[..., :3] / 255, 31, .02, wl=.5, wb=.5, wt=.3, r1=4, r2=4)
    sky("fa_sky", [(0, (.20, .26, .40)), (.4, (.50, .52, .60)), (.68, (.92, .66, .48)), (.85, (.98, .76, .50)), (1, (.86, .60, .46))], ((.95, .74, .62), .55), None); works()
    s, c = surf(96, 96, 4); c.rectangle(1, 3, 94, 24); c.set_source_rgb(.46, .50, .56); c.fill_preserve(); c.set_source_rgb(.10, .11, .13); c.set_line_width(2.4); c.stroke()
    for i in range(6): c.rectangle(6 + i * 15, 8, 9, 14); c.set_source_rgb(.12, .13, .16); c.fill()
    for x in (0, 48): c.rectangle(x + 1, 3, 46, 5); c.set_source_rgb(.90, .32, .16); c.fill()
    c.move_to(48, 3); c.line_to(43, 13); c.line_to(52, 18); c.line_to(46, 27); c.set_source_rgb(.95, .96, 1); c.set_line_width(2); c.stroke(); out(img(s, (96, 96)), "fa_crumble", False)
    s, c = surf(96, 76, 4)                                             # punte d'acciaio
    for i in range(4): x = 2 + i * 23; c.move_to(x, 68); c.line_to(x + 11.5, 12 + 5 * (i % 2)); c.line_to(x + 23, 68); c.close_path(); g = cairo.LinearGradient(x, 0, x + 23, 0); g.add_color_stop_rgb(0, .97, .98, 1); g.add_color_stop_rgb(.48, .72, .76, .82); g.add_color_stop_rgb(.52, .42, .46, .54); g.add_color_stop_rgb(1, .34, .38, .45); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.08, .09, .11); c.set_line_width(2.6); c.stroke()
    c.rectangle(0, 64, 96, 12); c.set_source_rgb(.84, .26, .16); c.fill_preserve(); c.set_source_rgb(.10, .06, .06); c.set_line_width(2.4); c.stroke(); out(img(s, (96, 76)), "fa_thorn", False)


def works():
    W, H = 2048, 512; r = np.random.default_rng(11)
    def hall(c, x, y, w, h, k, lit):
        c.rectangle(x, y - h, w, h + 400); g = cairo.LinearGradient(x, 0, x + w, 0); g.add_color_stop_rgb(0, *(np.array(k) * 1.15)); g.add_color_stop_rgb(.7, *k); g.add_color_stop_rgb(1, *(np.array(k) * .72)); c.set_source(g); c.fill(); n = max(2, int(w / 38)); t = w / n
        for i in range(n): c.move_to(x + i * t, y - h); c.line_to(x + i * t, y - h - 26); c.line_to(x + (i + 1) * t, y - h); c.close_path(); c.set_source_rgb(*(np.array(k) * .9)); c.fill(); c.move_to(x + i * t + 3, y - h - 2); c.line_to(x + i * t + 3, y - h - 19); c.line_to(x + i * t + 9, y - h - 16); c.line_to(x + i * t + 9, y - h - 2); c.close_path(); c.set_source_rgba(1, .86, .56, .55 * lit); c.fill()
        for j in range(int(h / 34)):
            for i in range(int(w / 24)):
                if r.random() < .62: c.rectangle(x + 9 + i * 24, y - h + 16 + j * 34, 12, 17); on = r.random() < .5; c.set_source_rgba(*((1, .80, .42, .9 * lit) if on else (.10, .11, .16, .5))); c.fill()
    def stack(c, x, y, w, h, k):
        c.move_to(x - w, y); c.line_to(x - w * .62, y - h); c.line_to(x + w * .62, y - h); c.line_to(x + w, y); c.close_path(); g = cairo.LinearGradient(x - w, 0, x + w, 0); g.add_color_stop_rgb(0, *(np.array(k) * 1.2)); g.add_color_stop_rgb(1, *(np.array(k) * .62)); c.set_source(g); c.fill()
        for q in (0.0, .12): ww = w * (.64 + .38 * q); c.rectangle(x - ww, y - h + h * q, 2 * ww, h * .055); c.set_source_rgb(.82, .30, .22) if q == 0 else c.set_source_rgb(.92, .88, .84); c.fill()
        for dx in (0, -2048):
            for i in range(15): t = i / 14; c.arc(x + dx + 14 + t * 190 + 9 * math.sin(i * 1.7), y - h - 10 - 46 * t ** .6 - 7 * math.sin((i + 0) * 2.3), 11 + 34 * t, 0, 7); c.set_source_rgba(.92, .84, .82, .30 * (1 - t) + .05); c.fill()
    def tank(c, x, y, w, h, k): c.rectangle(x - w, y - h, 2 * w, h); g = cairo.LinearGradient(x - w, 0, x + w, 0); g.add_color_stop_rgb(0, *(np.array(k) * 1.2)); g.add_color_stop_rgb(.4, *(np.array(k) * 1.05)); g.add_color_stop_rgb(1, *(np.array(k) * .6)); c.set_source(g); c.fill(); c.save(); c.translate(x, y - h); c.scale(w, w * .28); c.arc(0, 0, 1, 0, 7); c.restore(); c.set_source_rgb(*np.clip(np.array(k) * 1.25, 0, 1)); c.fill()
    s, c = surf(W, H); k = (.46, .42, .50)
    for i, x in enumerate(range(0, W, 146)): stack(c, x + 60 + 30 * r.random(), 420, 17, 230 + 120 * r.random(), k) if i % 3 != 1 else tank(c, x + 70, 420, 52, 170, k)
    for i in range(12): hall(c, i * 171, 420, 171 if i % 2 else 140, 90 + 70 * r.random(), k, .8)
    g = cairo.LinearGradient(0, 260, 0, H); g.add_color_stop_rgba(0, .92, .68, .54, 0); g.add_color_stop_rgba(1, .80, .58, .52, .95); c.rectangle(0, 260, W, H); c.set_source(g); c.fill(); out(img(s), "fa_mountains")
    W, H = 2048, 560; s, c = surf(W, H); k = (.27, .27, .34)
    for i, x in enumerate(range(0, W, 205)): stack(c, x + 40, 330, 20, 180 + 60 * r.random(), k) if i % 2 else tank(c, x + 90, 330, 62, 150, k)
    for i in range(10): hall(c, i * 205 + (20 if i % 3 == 0 else 0), 330, 205 if i % 3 else 160, 60 + 70 * r.random(), k, 1.0)
    for y, w, q in ((300, 22, (.62, .34, .24)), (338, 30, (.36, .48, .50)), (392, 38, (.50, .50, .56))):      # tubazioni in primo piano
        g = cairo.LinearGradient(0, y, 0, y + w); g.add_color_stop_rgb(0, *(np.array(q) * .8)); g.add_color_stop_rgb(.3, *np.clip(np.array(q) * 1.45, 0, 1)); g.add_color_stop_rgb(1, *(np.array(q) * .45)); c.rectangle(0, y, W, w); c.set_source(g); c.fill()
        for x in range(40, W, 256): c.rectangle(x + y % 90, y - 5, 18, w + 10); c.set_source(g); c.fill_preserve(); c.set_source_rgba(.05, .05, .07, .6); c.set_line_width(2); c.stroke()
    g = cairo.LinearGradient(0, 430, 0, H); g.add_color_stop_rgb(0, .22, .22, .28); g.add_color_stop_rgb(1, .14, .14, .19); c.rectangle(0, 430, W, H); c.set_source(g); c.fill(); out(img(s), "fa_hills")


# ================================================================ cose sparse: abete, abete innevato, ghiacciolo, sasso che cade, cactus grande, lampione
def cose():
    for name, snowy in (("mo_fir", 0), ("ne_fir", 1)):
        s, c = surf(300, 460, 2); r = np.random.default_rng(6); c.move_to(138, 460); c.line_to(143, 350); c.line_to(157, 350); c.line_to(162, 460); c.close_path(); c.set_source_rgb(.36, .24, .15); c.fill_preserve(); c.set_source_rgb(.15, .09, .05); c.set_line_width(3); c.stroke()
        for k in range(7):
            y0, w = 6 + k * 52, 34 + k * 17; b = y0 + 98; pts = [(150, y0)]; n = 5 + k
            for i in range(n + 1): u = i / n; pts.append((150 + w * (1 - 2 * u) + 3 * (r.random() - .5), b + 9 * math.sin(math.pi * u) + (0 if i % 1 else 0))); pts.append((150 + w * (1 - 2 * (u + .5 / n)), b - 9 + 9 * math.sin(math.pi * u))) if i < n else None
            c.new_path(); [c.line_to(*p) for p in pts]; c.close_path(); g = cairo.LinearGradient(150 - w, 0, 150 + w, 0); g.add_color_stop_rgb(0, .26, .52, .26); g.add_color_stop_rgb(.45, .18, .42, .22); g.add_color_stop_rgb(1, .07, .23, .14); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.04, .13, .08); c.set_line_width(3); c.stroke()
            if snowy: c.move_to(150, y0 - 1); c.line_to(150 - w * .80, b - 14); c.curve_to(150 - w * .55, b - 30, 150 - w * .45, b - 8, 150 - w * .22, b - 26); c.curve_to(150, b - 6, 150 + w * .10, b - 30, 150 + w * .34, b - 32); c.close_path(); c.set_source_rgb(.95, .98, 1); c.fill_preserve(); c.set_source_rgba(.45, .56, .70, .8); c.set_line_width(2); c.stroke()
        out(img(s, (300, 460)), name)
    s, c = surf(60, 96, 4); c.move_to(4, 2); c.curve_to(16, 8, 44, 8, 56, 2); c.curve_to(50, 30, 38, 50, 30, 94); c.curve_to(22, 50, 10, 30, 4, 2); g = cairo.LinearGradient(4, 0, 56, 0); g.add_color_stop_rgb(0, .92, .98, 1); g.add_color_stop_rgb(.5, .66, .86, .98); g.add_color_stop_rgb(1, .36, .60, .82); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.12, .26, .42); c.set_line_width(3); c.stroke(); c.move_to(18, 12); c.curve_to(22, 34, 26, 46, 29, 66); c.set_source_rgba(1, 1, 1, .85); c.set_line_width(4); c.stroke(); out(img(s, (60, 96)), "ne_icicle", False)
    s, c = surf(96, 96, 4); pts = [(12, 40), (28, 12), (58, 6), (84, 24), (92, 56), (74, 86), (40, 92), (14, 72)]; c.new_path(); [c.line_to(*p) for p in pts]; c.close_path(); g = cairo.LinearGradient(10, 6, 86, 90); g.add_color_stop_rgb(0, .78, .78, .80); g.add_color_stop_rgb(1, .36, .36, .41); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.13, .13, .16); c.set_line_width(4); c.stroke()
    for p in (((28, 12), (44, 34), (84, 24)), ((44, 34), (36, 64), (14, 72)), ((36, 64), (74, 86)), ((44, 34), (68, 54), (92, 56))): c.move_to(*p[0]); [c.line_to(*q) for q in p[1:]]; c.set_source_rgba(.13, .13, .16, .55); c.set_line_width(2.4); c.stroke()
    out(img(s, (96, 96)), "mo_rock", False)
    s, c = surf(200, 190, 3); r = np.random.default_rng(4)         # la bocca di una tana, orlata di sassi
    c.move_to(26, 190); c.curve_to(18, 90, 50, 28, 100, 26); c.curve_to(150, 28, 182, 90, 174, 190); c.close_path(); g = cairo.RadialGradient(100, 150, 10, 100, 120, 120); g.add_color_stop_rgb(0, .01, .01, .02); g.add_color_stop_rgb(1, .10, .09, .10); c.set_source(g); c.fill()
    for i in range(13):
        a = math.pi * (1.0 + i / 12.0); x, y = 100 + 80 * math.cos(a), 112 + 86 * math.sin(a) + (60 if i in (0, 12) else 22 if i in (1, 11) else 0); q = 17 + 5 * r.random(); c.save(); c.translate(x, y); c.rotate(r.random() * 6); c.scale(1.15, .9); c.arc(0, 0, q, 0, 7); c.restore(); g = cairo.LinearGradient(x - q, y - q, x + q, y + q); k = .55 + .15 * r.random(); g.add_color_stop_rgb(0, k * 1.25, k * 1.22, k * 1.2); g.add_color_stop_rgb(1, k * .55, k * .55, k * .6); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.12, .12, .15); c.set_line_width(3); c.stroke()
    out(img(s, (200, 190)), "mo_den", False)
    # cornice di neve che cede, punte di ghiaccio, bosco sotto la neve
    s, c = surf(96, 96, 4); c.move_to(1, 3); c.line_to(95, 3); c.line_to(95, 21); c.curve_to(88, 33, 78, 32, 72, 24); c.curve_to(66, 36, 52, 38, 46, 26); c.curve_to(40, 34, 28, 34, 24, 25); c.curve_to(16, 33, 6, 32, 1, 21); c.close_path(); g = cairo.LinearGradient(0, 2, 0, 36); g.add_color_stop_rgb(0, 1, 1, 1); g.add_color_stop_rgb(.5, .88, .94, 1); g.add_color_stop_rgb(1, .52, .72, .90); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.24, .40, .58); c.set_line_width(2.4); c.stroke()
    for q in (((20, 3), (26, 12), (19, 20)), ((48, 3), (42, 13), (52, 20), (47, 30)), ((76, 3), (70, 12), (78, 22)), ((26, 12), (42, 13))): c.move_to(*q[0]); [c.line_to(*k) for k in q[1:]]; c.set_source_rgba(.26, .46, .68, .85); c.set_line_width(1.8); c.stroke()
    out(img(s, (96, 96)), "ne_crumble", False)
    s, c = surf(96, 76, 4)
    for x, h, l, w in ((12, 40, -6, 9), (84, 42, 6, 9), (30, 58, -3, 11), (66, 56, 4, 11), (48, 72, 0, 12)): c.move_to(x - w, 76); c.line_to(x + l, 76 - h); c.line_to(x + w, 76); c.close_path(); g = cairo.LinearGradient(x - w, 0, x + w, 0); g.add_color_stop_rgb(0, .94, .99, 1); g.add_color_stop_rgb(.45, .66, .87, .98); g.add_color_stop_rgb(.55, .42, .66, .88); g.add_color_stop_rgb(1, .30, .52, .76); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.10, .24, .42); c.set_line_width(2.6); c.stroke()
    out(img(s, (96, 76)), "ne_thorn", False)
    a = np.asarray(Image.open(find("mo_hills")).convert("RGBA")).astype(np.float32) / 255; L = a[..., :3].mean(2); L = np.clip((L - .10) / .42, 0, 1)[..., None]; a[..., :3] = np.array([.20, .31, .44]) * (1 - L) + np.array([.95, .98, 1.0]) * L; out(a, "ne_hills")
    s, c = surf(260, 420, 2)
    arms = (([(130, 430), (130, 300, 130, 160, 130, 46)], 62), ([(130, 270), (60, 270, 50, 250, 50, 160)], 38), ([(130, 220), (205, 220, 212, 200, 212, 110)], 38))
    for ex, col in ((7, (.09, .22, .10)), (0, (.30, .58, .28))):
        for pts, w in arms: c.move_to(*pts[0]); [c.curve_to(*q) for q in pts[1:]]; c.set_source_rgb(*col); c.set_line_width(w + ex); c.stroke()
    for x, y0, y1 in ((112, 40, 420), (130, 24, 420), (148, 40, 420), (50, 156, 250), (212, 106, 200)):
        c.move_to(x, y0); c.line_to(x, y1); c.set_source_rgba(.13, .34, .14, .75); c.set_line_width(3); c.stroke()
        for y in np.arange(y0 + 10, y1, 22): c.move_to(x - 7, y - 6); c.line_to(x, y); c.line_to(x + 7, y - 6); c.set_source_rgb(.98, .96, .80); c.set_line_width(2); c.stroke()
    for x, y in ((130, 14), (50, 138), (212, 88)):
        for a in np.arange(6) * 1.047: c.arc(x + 9 * math.cos(a), y + 7 * math.sin(a), 8, 0, 7); c.set_source_rgb(.96, .40, .56); c.fill_preserve(); c.set_source_rgb(.45, .10, .22); c.set_line_width(1.6); c.stroke()
        c.arc(x, y, 6, 0, 7); c.set_source_rgb(1, .86, .36); c.fill()
    out(img(s, (260, 420)), "de_cactus")
    s, c = surf(160, 420, 2); c.rectangle(72, 60, 12, 360); g = cairo.LinearGradient(72, 0, 84, 0); g.add_color_stop_rgb(0, .62, .66, .74); g.add_color_stop_rgb(1, .22, .24, .30); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.08, .09, .12); c.set_line_width(3); c.stroke()
    c.move_to(78, 66); c.curve_to(78, 20, 100, 16, 128, 22); c.set_source_rgb(.08, .09, .12); c.set_line_width(14); c.stroke_preserve(); c.set_source_rgb(.48, .52, .60); c.set_line_width(8); c.stroke(); c.move_to(100, 34); c.line_to(156, 34); c.line_to(144, 14); c.line_to(112, 14); c.close_path(); c.set_source_rgb(.90, .70, .16); c.fill_preserve(); c.set_source_rgb(.08, .09, .12); c.set_line_width(3); c.stroke()
    c.rectangle(106, 34, 44, 9); c.set_source_rgb(1, .96, .74); c.fill(); g = cairo.LinearGradient(0, 40, 0, 230); g.add_color_stop_rgba(0, 1, .92, .60, .42); g.add_color_stop_rgba(1, 1, .92, .60, 0); c.move_to(106, 43); c.line_to(150, 43); c.line_to(160, 230); c.line_to(88, 230); c.close_path(); c.set_source(g); c.fill(); c.rectangle(60, 404, 36, 16); c.set_source_rgb(.30, .33, .40); c.fill(); out(img(s, (160, 420)), "fa_lamp")


# ================================================================ macchine: pestello di pietra, pressa, nastro, calamita, sabbie mobili, liana
def macchine():
    for sabbia in (0, 1):
        s, c = surf(288, 288, 2)                                           # pestello: un faccione di pietra, tre caselle per tre
        g = cairo.LinearGradient(0, 0, 288, 288); g.add_color_stop_rgb(0, *((.78, .72, .60), (.98, .78, .46))[sabbia]); g.add_color_stop_rgb(1, *((.44, .40, .34), (.72, .46, .24))[sabbia])
        def rr(x0, y0, x1, y1, r): c.new_sub_path(); c.arc(x1 - r, y0 + r, r, -math.pi / 2, 0); c.arc(x1 - r, y1 - r, r, 0, math.pi / 2); c.arc(x0 + r, y1 - r, r, math.pi / 2, math.pi); c.arc(x0 + r, y0 + r, r, math.pi, 1.5 * math.pi); c.close_path()
        ink = (.15, .12, .10); rr(4, 4, 284, 284, 22); c.set_source(g); c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(6); c.stroke()
        r = np.random.default_rng(3)
        for i in range(60): x, y = 14 + 260 * r.random(), 14 + 260 * r.random(); c.arc(x, y, 1 + 2.5 * r.random(), 0, 7); c.set_source_rgba(.2, .16, .12, .25); c.fill()
        for i in range(0 if sabbia else 26): x, y, q = 288 * r.random(), 6 + 34 * r.random() ** 2, 9 + 9 * r.random(); c.arc(min(276, max(12, x)), y + 4, q, 0, 7); c.set_source_rgb(*(np.array([.32, .52, .20]) * (.8 + .4 * r.random()))); c.fill()
        rr(4, 4, 284, 284, 22); c.set_source_rgb(*ink); c.set_line_width(6); c.stroke()
        for x in (84, 204):                                                # occhi e sopracciglia
            c.arc(x, 128, 29, 0, 7); c.set_source_rgb(.20, .16, .13); c.fill(); c.arc(x, 130, 21, 0, 7); c.set_source_rgb(.98, .82, .26); c.fill(); c.arc(x + (4 if x < 144 else -4), 136, 9, 0, 7); c.set_source_rgb(.55, .10, .06); c.fill()
        for a, b in (((40, 88), (124, 112)), ((248, 88), (164, 112))): c.move_to(*a); c.line_to(*b); c.set_source_rgb(*ink); c.set_line_width(24); c.stroke_preserve(); c.set_source_rgb(.62, .56, .46); c.set_line_width(15); c.stroke()
        c.move_to(144, 128); c.line_to(122, 180); c.line_to(166, 180); c.close_path(); c.set_source_rgb(.66, .60, .50); c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(5); c.stroke()
        rr(52, 200, 236, 252, 12); c.set_source_rgb(.18, .10, .08); c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(5); c.stroke()
        for k in range(6): c.rectangle(58 + k * 29.4, 203, 25, 20); c.set_source_rgb(.93, .89, .76); c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(2.5); c.stroke(); c.rectangle(58 + k * 29.4, 229, 25, 20); c.set_source_rgb(.86, .81, .68); c.fill_preserve(); c.set_source_rgb(*ink); c.stroke()
        out(img(s, (288, 288)), ("is_press", "de_press")[sabbia])
    s, c = surf(288, 288, 2)                                           # la pressa: testa d'acciaio, bande gialle, spie
    g = cairo.LinearGradient(0, 0, 288, 0); g.add_color_stop_rgb(0, .48, .53, .60); g.add_color_stop_rgb(.3, .80, .84, .90); g.add_color_stop_rgb(1, .28, .31, .37); rr(20, 4, 268, 226, 14); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.09, .10, .12); c.set_line_width(6); c.stroke()
    rr(48, 40, 240, 128, 10); c.set_source_rgb(.86, .26, .16); c.fill_preserve(); c.set_source_rgb(.09, .10, .12); c.set_line_width(5); c.stroke()
    c.move_to(144, 50); c.line_to(186, 118); c.line_to(102, 118); c.close_path(); c.set_source_rgb(1, .84, .20); c.fill_preserve(); c.set_source_rgb(.09, .10, .12); c.set_line_width(5); c.stroke(); c.rectangle(139, 72, 10, 24); c.arc(144, 107, 5.5, 0, 7); c.set_source_rgb(.09, .10, .12); c.fill()
    for x in (40, 248):
        for y in (24, 206): c.arc(x, y, 8, 0, 7); c.set_source_rgb(.88, .91, .95); c.fill_preserve(); c.set_source_rgb(.09, .10, .12); c.set_line_width(3); c.stroke()
    for k in range(3): c.arc(92 + k * 52, 164, 12, 0, 7); c.set_source_rgb(*((.96, .30, .20), (1, .80, .22), (.36, .86, .40))[k]); c.fill_preserve(); c.set_source_rgb(.09, .10, .12); c.set_line_width(4); c.stroke()
    c.save(); rr(4, 214, 284, 284, 8); c.clip(); c.rectangle(0, 210, 288, 80); c.set_source_rgb(1, .80, .14); c.fill()
    for k in range(-1, 6): c.move_to(k * 58, 288); c.line_to(k * 58 + 29, 288); c.line_to(k * 58 + 69, 210); c.line_to(k * 58 + 40, 210); c.close_path(); c.set_source_rgb(.12, .12, .14); c.fill()
    c.restore(); rr(4, 214, 284, 284, 8); c.set_source_rgb(.09, .10, .12); c.set_line_width(6); c.stroke(); out(img(s, (288, 288)), "fa_press")
    s, c = surf(192, 96, 3); c.rectangle(0, 2, 192, 52); c.set_source_rgb(.17, .18, .21); c.fill()                      # nastro: due caselle che si ripetono
    for k in range(4): c.rectangle(k * 48 + 2, 2, 40, 10); c.set_source_rgb(.34, .36, .40); c.fill(); c.rectangle(k * 48 + 2, 2, 40, 3); c.set_source_rgb(.55, .58, .63); c.fill(); c.move_to(k * 48 + 16, 4); c.line_to(k * 48 + 28, 7); c.line_to(k * 48 + 16, 10); c.set_source_rgb(1, .78, .14); c.fill()
    out(img(s, (192, 96)), "fa_belt", False)
    s, c = surf(96, 96, 4); g = cairo.LinearGradient(0, 0, 96, 0); g.add_color_stop_rgb(0, .92, .94, .97); g.add_color_stop_rgb(1, .36, .40, .47)      # rullo
    c.arc(48, 48, 44, 0, 7); c.set_source_rgb(.12, .13, .16); c.fill(); c.arc(48, 48, 36, 0, 7); c.set_source(g); c.fill(); [(c.move_to(48, 48), c.line_to(48 + 34 * math.cos(a), 48 + 34 * math.sin(a)), c.set_source_rgb(.16, .17, .20), c.set_line_width(7), c.stroke()) for a in (0, 2.094, 4.189)]; c.arc(48, 48, 10, 0, 7); c.set_source_rgb(.90, .30, .18); c.fill(); out(img(s, (96, 96)), "fa_roller", False)
    s, c = surf(192, 150, 3)                                           # calamita a ferro di cavallo, coi poli in giù
    def shoe(w, col): c.move_to(38, 138); c.line_to(38, 76); c.curve_to(38, 6, 154, 6, 154, 76); c.line_to(154, 138); c.set_source_rgb(*col); c.set_line_width(w); c.set_line_cap(cairo.LINE_CAP_BUTT); c.stroke()
    shoe(56, (.10, .06, .07)); shoe(45, (.88, .20, .16)); c.move_to(26, 100); c.line_to(26, 76); c.curve_to(28, 24, 70, 8, 96, 14); c.set_source_rgba(1, .72, .62, .8); c.set_line_width(7); c.set_line_cap(cairo.LINE_CAP_ROUND); c.stroke()
    for x in (38, 154): c.rectangle(x - 25.5, 110, 51, 33); c.set_source_rgb(.90, .93, .97); c.fill_preserve(); c.set_source_rgb(.10, .06, .07); c.set_line_width(5); c.stroke()
    c.arc(96, 20, 13, 0, 7); c.set_source_rgb(.30, .33, .39); c.fill_preserve(); c.set_source_rgb(.10, .06, .07); c.set_line_width(5); c.stroke(); out(img(s, (192, 150)), "fa_magnet", False)
    q = wrap(tex("r3s_dune", 384 + 32, 96 + 32), 32); q = q / q.mean((0, 1)); a = np.ones((96, 384, 4), np.float32); a[..., :3] = np.clip(q ** 1.3 * np.array([.66, .46, .25]), 0, 1); a[..., :3] *= (1.12 - .30 * np.linspace(0, 1, 96))[:, None, None]; out(a, "de_quick")
    s, c = surf(96, 192, 3)                                            # liana, due caselle che si ripetono
    for ex, col in ((0, (.12, .22, .08)), (-5, (.34, .56, .20))):
        c.move_to(48, -4)
        for k in range(9): c.curve_to(48 + (9 if k % 2 else -9), k * 24 + 4, 48 + (9 if k % 2 else -9), k * 24 + 16, 48, k * 24 + 20)
        c.set_source_rgb(*col); c.set_line_width(17 + ex); c.stroke()
    for k, y in enumerate((20, 62, 112, 154)): sg = 1 if k % 2 else -1; c.save(); c.translate(48 + sg * 6, y); c.rotate(sg * .5); c.scale(sg, 1); c.move_to(0, 0); c.curve_to(12, -16, 34, -10, 40, 4); c.curve_to(28, 14, 10, 14, 0, 0); c.restore(); c.set_source_rgb(.44, .72, .28); c.fill_preserve(); c.set_source_rgb(.12, .22, .08); c.set_line_width(3); c.stroke()
    out(img(s, (96, 192)), "is_vine", False)


# ================================================================ pareti di fondo delle sale: tempio, piramide, officina (512 = quattro caselle, si ripetono)
def fondi():
    r = np.random.default_rng(12)
    def finish(c, s, name, tint, amp):
        a = np.asarray(img(s, (512, 512)).convert("RGBA"), np.float32) / 255; n = np.random.default_rng(5).random((512, 512)); n = np.real(np.fft.ifft2(np.fft.fft2(n) * np.exp(-((np.fft.fftfreq(512)[:, None] ** 2 + np.fft.fftfreq(512)[None] ** 2) * 9000)))); n = (n - n.mean()) / n.std()
        a[..., :3] = np.clip(a[..., :3] * (1 + amp * n[..., None]) * np.array(tint), 0, 1); a[..., 3] = 1; out(a, name)
    s, c = surf(512, 512, 2); c.rectangle(0, 0, 512, 512); c.set_source_rgb(.13, .17, .13); c.fill()      # tempio: blocchi verdi con greche
    for j in range(4):
        for i in range(-1, 3): x, y = i * 256 + (128 if j % 2 else 0), j * 128; q = .23 + .04 * r.random(); c.rectangle(x + 4, y + 4, 248, 120); c.set_source_rgb(q * .95, q * 1.12, q * .82); c.fill(); c.rectangle(x + 4, y + 4, 248, 7); c.set_source_rgb(q * 1.25, q * 1.45, q * 1.05); c.fill(); c.rectangle(x + 4, y + 117, 248, 7); c.set_source_rgb(q * .6, q * .75, q * .55); c.fill()
    for x in (128, 384):                                               # la greca, sulla riga di mezzo
        c.move_to(x - 70, 340); c.line_to(x - 70, 300); c.line_to(x + 10, 300); c.line_to(x + 10, 340); c.line_to(x - 30, 340); c.line_to(x - 30, 322); c.set_source_rgb(.13, .18, .12); c.set_line_width(10); c.stroke()
        c.arc(x + 62, 320, 22, 0, 7); c.set_line_width(9); c.stroke(); c.arc(x + 62, 320, 7, 0, 7); c.fill()
    finish(c, s, "is_back", (1, 1, 1), .10)
    s, c = surf(512, 512, 2); c.rectangle(0, 0, 512, 512); c.set_source_rgb(.24, .15, .09); c.fill()      # piramide: lastre con una fascia dipinta
    for j in range(8):
        for i in range(-1, 5): x, y = i * 128 + (64 if j % 2 else 0), j * 64; q = .38 + .05 * r.random(); c.rectangle(x + 2, y + 2, 124, 60); c.set_source_rgb(q, q * .66, q * .40); c.fill()
    c.rectangle(0, 192, 512, 128); c.set_source_rgb(.44, .29, .17); c.fill()
    for y in (192, 312): c.rectangle(0, y, 512, 8); c.set_source_rgb(.20, .30, .36); c.fill()
    for i in range(4):
        x = 64 + i * 128; c.set_source_rgb(.22, .13, .08); c.set_line_width(7)
        if i == 0: c.arc(x, 256, 20, 0, 7); c.stroke(); [(c.move_to(x + 28 * math.cos(a), 256 + 28 * math.sin(a)), c.line_to(x + 40 * math.cos(a), 256 + 40 * math.sin(a)), c.stroke()) for a in np.arange(8) * math.pi / 4]
        if i == 1: [(c.move_to(x - 42, 236 + 20 * k), c.curve_to(x - 28, 222 + 20 * k, x - 14, 222 + 20 * k, x, 236 + 20 * k), c.curve_to(x + 14, 250 + 20 * k, x + 28, 250 + 20 * k, x + 42, 236 + 20 * k), c.stroke()) for k in range(3)]
        if i == 2: c.move_to(x - 40, 256); c.curve_to(x - 20, 230, x + 20, 230, x + 40, 256); c.curve_to(x + 20, 278, x - 20, 278, x - 40, 256); c.stroke(); c.arc(x, 256, 9, 0, 7); c.fill(); c.move_to(x - 4, 276); c.line_to(x - 14, 298); c.stroke()
        if i == 3: c.move_to(x - 36, 288); c.line_to(x, 224); c.line_to(x + 36, 288); c.close_path(); c.stroke(); c.move_to(x - 18, 262); c.line_to(x + 18, 262); c.stroke()
    finish(c, s, "de_back", (1, 1, 1), .08)
    s, c = surf(512, 512, 2); c.rectangle(0, 0, 512, 512); c.set_source_rgb(.10, .12, .16); c.fill()      # officina: lamiera, tubi e una finestra a quadrotti
    for i in range(4):
        q = .21 + .02 * (i % 2); c.rectangle(i * 128 + 2, 0, 124, 512); c.set_source_rgb(q * .86, q, q * 1.24); c.fill(); c.rectangle(i * 128 + 2, 0, 5, 512); c.set_source_rgb(q * 1.2, q * 1.4, q * 1.7); c.fill()
        for y in range(16, 512, 64): c.arc(i * 128 + 16, y, 4, 0, 7); c.set_source_rgb(.36, .41, .50); c.fill()
    for y, h, col in ((40, 30, (.34, .20, .14)), (84, 18, (.18, .32, .34))): g = cairo.LinearGradient(0, y, 0, y + h); g.add_color_stop_rgb(0, *[v * 1.5 for v in col]); g.add_color_stop_rgb(1, *[v * .6 for v in col]); c.rectangle(0, y, 512, h); c.set_source(g); c.fill(); [(c.rectangle(x, y - 4, 18, h + 8), c.set_source_rgb(*[v * .9 for v in col]), c.fill()) for x in (100, 356)]
    for k in range(6): c.rectangle(150 + (k % 3) * 72, 200 + (k // 3) * 72, 66, 66); c.set_source_rgb(*((.30, .36, .42), (.36, .33, .30))[k % 2]); c.fill()
    c.rectangle(143, 193, 224, 152); c.set_source_rgb(.09, .10, .13); c.set_line_width(9); c.stroke()
    finish(c, s, "fa_back", (1, 1, 1), .06)


# ================================================================ i pezzi dei minigiochi: forziere, verme delle sabbie, barile, teschio, robottini
def giochi():
    ink = (.13, .09, .07)
    def st(c, w=6, col=ink): c.set_source_rgb(*col); c.set_line_width(w); c.set_line_join(cairo.LINE_JOIN_ROUND); c.stroke()
    def rr(c, x0, y0, x1, y1, r): c.new_sub_path(); c.arc(x1 - r, y0 + r, r, -math.pi / 2, 0); c.arc(x1 - r, y1 - r, r, 0, math.pi / 2); c.arc(x0 + r, y1 - r, r, math.pi / 2, math.pi); c.arc(x0 + r, y0 + r, r, math.pi, 1.5 * math.pi); c.close_path()
    def gl(c, y0, y1, a, b): g = cairo.LinearGradient(0, y0, 0, y1); g.add_color_stop_rgb(0, *a); g.add_color_stop_rgb(1, *b); c.set_source(g)
    s, c = surf(192, 160, 3)                                           # forziere aperto, pieno di gemme
    rr(c, 14, 8, 178, 74, 26); gl(c, 8, 74, (.62, .36, .16), (.36, .19, .08)); c.fill_preserve(); st(c); rr(c, 30, 26, 162, 72, 14); c.set_source_rgb(.18, .09, .05); c.fill()
    for i, x in enumerate((52, 82, 112, 140, 66, 98, 126)): y = 74 - 16 * (i > 3) - 4 * (i % 2); c.move_to(x, y - 20); c.line_to(x + 15, y - 4); c.line_to(x, y + 18); c.line_to(x - 15, y - 4); c.close_path(); c.set_source_rgb(*((.30, .88, .92), (.98, .80, .26), (.55, .95, .85))[i % 3]); c.fill_preserve(); st(c, 3.5)
    rr(c, 10, 76, 182, 152, 10); gl(c, 76, 152, (.72, .44, .20), (.42, .23, .10)); c.fill_preserve(); st(c)
    for x in (30, 146): c.rectangle(x, 76, 16, 76); gl(c, 76, 152, (1, .86, .40), (.72, .50, .14)); c.fill_preserve(); st(c, 4)
    c.arc(96, 104, 15, 0, 7); gl(c, 88, 120, (1, .90, .46), (.76, .54, .16)); c.fill_preserve(); st(c, 4.5); c.arc(96, 102, 4.5, 0, 7); c.rectangle(93.5, 102, 5, 11); c.set_source_rgb(*ink); c.fill(); out(img(s, (192, 160)), "mg_chest", False)
    s, c = surf(256, 256, 2)                                           # testa del verme, vista di lato, che guarda in su: bocca tonda coi denti
    c.move_to(40, 250); c.curve_to(26, 170, 22, 120, 48, 74); c.curve_to(80, 26, 176, 26, 208, 74); c.curve_to(234, 120, 230, 170, 216, 250); c.close_path(); g = cairo.LinearGradient(30, 0, 230, 0); g.add_color_stop_rgb(0, .98, .70, .42); g.add_color_stop_rgb(.55, .86, .46, .26); g.add_color_stop_rgb(1, .54, .24, .16); c.set_source(g); c.fill_preserve(); st(c, 8)
    for y in (190, 228): c.move_to(36, y); c.curve_to(90, y + 20, 166, y + 20, 220, y); c.set_source_rgba(.36, .14, .08, .55); c.set_line_width(7); c.stroke()
    c.save(); c.translate(128, 74); c.scale(82, 40); c.arc(0, 0, 1, 0, 7); c.restore(); c.set_source_rgb(.36, .07, .09); c.fill_preserve(); st(c, 8)
    for i in range(12):
        a = i * math.pi / 6; ca, sa = math.cos(a), math.sin(a); c.move_to(128 + 80 * math.cos(a - .20), 74 + 38 * math.sin(a - .20)); c.line_to(128 + 80 * math.cos(a + .20), 74 + 38 * math.sin(a + .20)); c.line_to(128 + 44 * ca, 74 + 20 * sa); c.close_path(); c.set_source_rgb(.99, .95, .82); c.fill_preserve(); st(c, 3)
    for x in (82, 174): c.arc(x, 146, 22, 0, 7); c.set_source_rgb(1, .98, .90); c.fill_preserve(); st(c, 6); c.arc(x + (5 if x < 128 else -5), 142, 10, 0, 7); c.set_source_rgb(.12, .06, .05); c.fill(); c.move_to(x - 28, 118 if x < 128 else 132); c.line_to(x + 28, 132 if x < 128 else 118); st(c, 11)
    out(img(s, (256, 256)), "mg_worm")
    s, c = surf(192, 128, 2); rr(c, 8, 8, 184, 120, 44); g = cairo.LinearGradient(8, 0, 184, 0); g.add_color_stop_rgb(0, .96, .66, .40); g.add_color_stop_rgb(.55, .82, .42, .24); g.add_color_stop_rgb(1, .50, .22, .15); c.set_source(g); c.fill_preserve(); st(c, 7); c.move_to(26, 86); c.curve_to(70, 104, 122, 104, 166, 86); c.set_source_rgba(.36, .14, .08, .5); c.set_line_width(7); c.stroke()
    for x in (62, 96, 130): c.arc(x, 44, 7, 0, 7); c.set_source_rgba(1, .86, .56, .7); c.fill()
    out(img(s, (192, 128)), "mg_worm_seg")
    s, c = surf(128, 160, 3); rr(c, 12, 30, 116, 154, 16); g = cairo.LinearGradient(12, 0, 116, 0); g.add_color_stop_rgb(0, .82, .16, .12); g.add_color_stop_rgb(.3, 1, .42, .32); g.add_color_stop_rgb(1, .52, .08, .08); c.set_source(g); c.fill_preserve(); st(c)      # barile di dinamite
    for y in (50, 126): c.rectangle(12, y, 104, 12); c.set_source_rgb(.30, .30, .34); c.fill_preserve(); st(c, 3.5)
    c.rectangle(20, 70, 88, 48); c.set_source_rgb(1, .94, .80); c.fill_preserve(); st(c, 4); c.arc(64, 98, 14, 0, 7); c.set_source_rgb(*ink); c.fill(); c.move_to(72, 86); c.line_to(82, 78); st(c, 5); c.arc(85, 76, 5, 0, 7); c.set_source_rgb(1, .60, .10); c.fill()
    c.move_to(64, 30); c.curve_to(62, 16, 78, 18, 80, 6); st(c, 5.5, (.42, .30, .20)); out(img(s, (128, 160)), "mg_barrel", False)
    s, c = surf(224, 160, 3)                                           # teschio di bue
    for sg in (-1, 1): c.move_to(112 + sg * 40, 58); c.curve_to(112 + sg * 78, 64, 112 + sg * 104, 42, 112 + sg * 100, 8); c.curve_to(112 + sg * 84, 34, 112 + sg * 60, 36, 112 + sg * 34, 34); c.close_path(); c.set_source_rgb(.80, .72, .58); c.fill_preserve(); st(c, 5)
    c.move_to(68, 44); c.curve_to(80, 18, 144, 18, 156, 44); c.curve_to(160, 84, 140, 100, 136, 150); c.line_to(88, 150); c.curve_to(84, 100, 64, 84, 68, 44); c.close_path(); gl(c, 20, 150, (.99, .96, .86), (.80, .73, .60)); c.fill_preserve(); st(c, 6)
    for x in (88, 136): c.arc(x, 70, 13, 0, 7); c.set_source_rgb(.20, .13, .10); c.fill()
    for x in (102, 122): c.save(); c.translate(x, 130); c.scale(5, 9); c.arc(0, 0, 1, 0, 7); c.restore(); c.set_source_rgb(.20, .13, .10); c.fill()
    out(img(s, (224, 160)), "mg_skull", False)
    for name, lamp, body, face in (("mg_bot_ok", (.36, .96, .44), (.42, .70, .94), 1), ("mg_bot_bad", (1, .24, .16), (.92, .56, .30), -1), ("mg_bot_off", (.40, .42, .46), (.64, .67, .72), 0)):      # robottini giocattolo: buono, guasto, spento
        s, c = surf(160, 192, 3); c.move_to(80, 44); c.line_to(80, 28); st(c, 7); c.arc(80, 18, 14, 0, 7); c.set_source_rgb(*lamp); c.fill_preserve(); st(c, 5); c.arc(75, 13, 4, 0, 7); c.set_source_rgba(1, 1, 1, .8); c.fill()
        for x in (48, 112): c.rectangle(x - 12, 156, 24, 22); c.set_source_rgb(.32, .34, .40); c.fill_preserve(); st(c, 4); rr(c, x - 19, 172, x + 19, 188, 7); c.set_source_rgb(.24, .26, .31); c.fill_preserve(); st(c, 4)
        for x in (13, 147): rr(c, x - 10, 108, x + 10, 150, 9); c.set_source_rgb(*np.array(body) * .72); c.fill_preserve(); st(c, 4)
        rr(c, 24, 98, 136, 160, 14); gl(c, 98, 160, np.array(body), np.array(body) * .66); c.fill_preserve(); st(c); rr(c, 18, 42, 142, 106, 20); gl(c, 42, 106, np.clip(np.array(body) * 1.2, 0, 1), np.array(body) * .82); c.fill_preserve(); st(c); rr(c, 34, 54, 126, 96, 12); c.set_source_rgb(.10, .13, .18); c.fill()
        for x in (60, 100):
            if face == 1: c.arc(x, 70, 7.5, 0, 7); c.set_source_rgb(.56, 1, .70); c.fill()
            elif face == -1: [(c.move_to(x - 8, 70 - 8 * q), c.line_to(x + 8, 70 + 8 * q), st(c, 5, (1, .38, .26))) for q in (-1, 1)]
            else: c.move_to(x - 8, 72); c.line_to(x + 8, 72); st(c, 5, (.46, .50, .56))
        if face == 1: c.arc(80, 76, 12, .3, math.pi - .3); st(c, 4.5, (.56, 1, .70))
        elif face == -1: c.move_to(62, 88); [c.line_to(62 + 6 * i, 88 - 6 * (i % 2)) for i in range(1, 7)]; st(c, 4.5, (1, .38, .26)); c.move_to(108, 104); c.line_to(98, 120); c.line_to(112, 128); c.line_to(100, 150); st(c, 4.5)
        else: c.move_to(68, 88); c.line_to(92, 88); st(c, 4.5, (.46, .50, .56))
        rr(c, 64, 116, 96, 144, 6); c.set_source_rgb(*np.array(lamp) * .9); c.fill_preserve(); st(c, 4); out(img(s, (160, 192)), name, False)


# ================================================================ sottosuolo: pareti di fondo della stessa roccia di davanti (1024 = otto caselle), l'orlo del pavimento, gli arredi delle tane
def tane():
    Q = 1024; rk = wrap(tex("o2_cliff", 512 + 64), 64); lum = rk.mean(2); lum = np.tile(lum / lum.mean(), (2, 2)); r = np.random.default_rng(8)
    def cloud(seed, cut):
        n = np.random.default_rng(seed).random((Q, Q)); f = np.fft.fftfreq(Q); n = np.real(np.fft.ifft2(np.fft.fft2(n) * np.exp(-(f[:, None] ** 2 + f[None] ** 2) * cut))); return (n - n.mean()) / n.std()
    A, B = cloud(3, 60000), cloud(4, 6000); shade = np.clip(1 + .13 * A + .06 * B, .6, 1.4)[..., None]
    def put(base, s): a = np.asarray(img(s)).astype(np.float32) / 255; return base * (1 - a[..., 3:]) + a[..., :3] * a[..., 3:]
    def nine(c, f):                                                    # ogni segno anche oltre i bordi, così la trama si ripete
        for dx in (-Q, 0, Q):
            for dy in (-Q, 0, Q): c.save(); c.translate(dx, dy); f(c); c.restore()
    def stone(c, x, y, q, col, seed):
        z = np.random.default_rng(seed); n = 9; P_ = [(x + q * (.82 + .3 * z.random()) * math.cos(a), y + q * .78 * (.82 + .3 * z.random()) * math.sin(a)) for a in np.arange(n) * 2 * math.pi / n]
        c.move_to(*[(a + b) / 2 for a, b in zip(P_[-1], P_[0])])
        for i in range(n): a, b = P_[i], P_[(i + 1) % n]; m = ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2); c.curve_to(a[0], a[1], a[0], a[1], *m)
        c.close_path(); g = cairo.LinearGradient(x, y - q, x, y + q); g.add_color_stop_rgb(0, *(np.array(col) * 1.25)); g.add_color_stop_rgb(1, *(np.array(col) * .7)); c.set_source(g); c.fill_preserve(); c.set_source_rgba(.05, .035, .03, .55); c.set_line_width(4); c.stroke()
    # terra: calda, a strati, coi sassi dentro e le radici sottili
    e = (lum ** .7)[..., None] * np.array([.255, .175, .118]) * shade; yy_ = np.arange(Q)[:, None]; st = .5 + .5 * np.sin(2 * math.pi * yy_ / Q * 5 + 1.3 * np.sin(2 * math.pi * np.arange(Q)[None] / Q * 2) + .9 * A); e = e * (.86 + .24 * st[..., None])
    sf, c = surf(Q, Q); SS = [(r.random() * Q, r.random() * Q, 13 + 30 * r.random() ** 2, i) for i in range(34)]; nine(c, lambda c: [stone(c, x, y, q, (.27, .225, .185), i) for x, y, q, i in SS]); e = put(e, sf); out(np.dstack([np.clip(e, 0, 1), np.ones((Q, Q))]), "mo_back_earth")
    # galleria: roccia fredda e scura coi segni di piccone
    m = (lum ** 1.15)[..., None] * np.array([.190, .178, .182]) * shade; sf, c = surf(Q, Q); L = [(r.random() * Q, r.random() * Q, 16 + 26 * r.random(), .6 + .5 * r.random()) for _ in range(90)]
    def cuts(c):
        for x, y, l, a in L: c.move_to(x, y); c.line_to(x + l * math.cos(a), y + l * math.sin(a)); c.set_source_rgba(.05, .045, .05, .5); c.set_line_width(5); c.stroke(); c.move_to(x + 2, y - 4); c.line_to(x + 2 + l * math.cos(a), y - 4 + l * math.sin(a)); c.set_source_rgba(.42, .39, .38, .28); c.set_line_width(2.5); c.stroke()
    nine(c, cuts); m = put(m, sf); out(np.dstack([np.clip(m, 0, 1), np.ones((Q, Q))]), "mo_back_mine")
    # cristalli: roccia blu violetta con vene chiare e punte incastonate
    k_ = (lum ** 1.05)[..., None] * np.array([.150, .160, .250]) * shade; vein = np.exp(-np.abs(B) * 9)[..., None]; k_ = k_ + vein * np.array([.05, .10, .15]); sf, c = surf(Q, Q); G = [(r.random() * Q, r.random() * Q, 44 + 46 * r.random(), r.random() * 6.28, int(r.integers(3))) for _ in range(11)]
    def gems(c):
        for x, y, q, a, t in G:
            for j, (da, l) in enumerate(((-.55, .7), (.5, .75), (0, 1.1))):
                b = a + da; ux, uy = math.cos(b), math.sin(b); w = q * .24; col = np.array(((.24, .50, .66), (.40, .34, .68), (.22, .58, .62))[t]) * (.72 + .16 * j)
                for sg, f in ((-1, 1.18), (1, .72)): c.move_to(x, y); c.line_to(x - uy * w * sg, y + ux * w * sg); c.line_to(x + ux * q * l * .8 - uy * w * sg, y + uy * q * l * .8 + ux * w * sg); c.line_to(x + ux * q * l * 1.15, y + uy * q * l * 1.15); c.close_path(); c.set_source_rgb(*np.clip(col * f, 0, 1)); c.fill()
    nine(c, gems); k_ = put(k_, sf); out(np.dstack([np.clip(k_, 0, 1), np.ones((Q, Q))]), "mo_back_crystal")
    i_ = (.6 + .4 * lum)[..., None] * np.array([.27, .42, .56]) * shade; i_ = i_ + np.exp(-np.abs(B + .3 * A) * 5)[..., None] * np.array([.05, .07, .08]); out(np.dstack([np.clip(i_, 0, 1), np.ones((Q, Q))]), "mo_back_ice")
    ink = (.12, .08, .06)
    def st_(c, w=5, col=ink): c.set_source_rgb(*col); c.set_line_width(w); c.stroke()
    s_, c = surf(96, 28, 4)                                            # orlo del pavimento: terra battuta e sassolini
    c.move_to(0, 28); c.line_to(0, 15)
    for i in range(13): c.line_to(i * 8, 14 + 3 * math.sin(i * 2.1) * (0 < i < 12))
    c.line_to(96, 28); c.close_path(); c.set_source_rgb(.44, .34, .25); c.fill()
    for i in range(13): c.move_to(i * 8 - 1, 15 + 3 * math.sin(i * 2.1) * (0 < i < 12)); c.line_to(i * 8 + 7, 15 + 3 * math.sin((i + 1) * 2.1) * (0 < i + 1 < 12)); c.set_source_rgb(.66, .53, .39); c.set_line_width(2.6); c.stroke()
    for x, y, q in ((13, 13, 4.5), (30, 14, 3), (52, 12, 5), (61, 15, 3), (80, 13, 4)): c.arc(x, y, q, 0, 7); c.set_source_rgb(.55, .52, .49); c.fill_preserve(); st_(c, 1.4)
    out(img(s_, (96, 28)), "mo_rim", False)
    def wood(c, x0, y0, x1, y1, w):
        a = math.atan2(y1 - y0, x1 - x0); l = math.hypot(x1 - x0, y1 - y0); c.save(); c.translate(x0, y0); c.rotate(a); c.rectangle(0, -w / 2, l, w); g = cairo.LinearGradient(0, -w / 2, 0, w / 2); g.add_color_stop_rgb(0, .66, .46, .27); g.add_color_stop_rgb(1, .36, .23, .13); c.set_source(g); c.fill_preserve(); st_(c, 5)
        z = np.random.default_rng(int(x0 + y1))
        for _ in range(int(l / 26)): q = z.random() * l * .85; y = (z.random() - .5) * w * .7; c.move_to(q, y); c.line_to(q + 14 + 20 * z.random(), y + 1.5); c.set_source_rgba(.17, .10, .05, .6); c.set_line_width(2.2); c.stroke()
        c.restore()
    s_, c = surf(400, 560, 1.5)                                        # armatura di legno: cinque caselle per sette
    wood(c, 42, 60, 42, 556, 40); wood(c, 358, 60, 358, 556, 40); wood(c, 58, 150, 140, 62, 22); wood(c, 342, 150, 260, 62, 22); wood(c, 4, 38, 396, 38, 46)
    for x in (42, 358): [(c.arc(x + d, 38, 5, 0, 7), c.set_source_rgb(.30, .30, .33), c.fill()) for d in (-10, 10)]
    out(img(s_, (400, 560)), "mo_timber")
    s_, c = surf(240, 280, 2); g = cairo.RadialGradient(120, 150, 6, 120, 150, 118)      # lanterna col suo alone
    for t, a in ((0, .62), (.35, .26), (1, 0)): g.add_color_stop_rgba(t, 1, .78, .36, a)
    c.arc(120, 150, 118, 0, 7); c.set_source(g); c.fill(); c.move_to(120, 0); c.line_to(120, 104); st_(c, 5, (.25, .20, .16)); c.arc(120, 114, 12, math.pi, 0); st_(c, 5)
    c.rectangle(98, 122, 44, 54); c.set_source_rgb(1, .84, .42); c.fill(); c.move_to(120, 134); c.curve_to(134, 150, 130, 168, 120, 168); c.curve_to(110, 168, 106, 150, 120, 134); c.set_source_rgb(1, .97, .82); c.fill()
    for x in (98, 120, 142): c.move_to(x, 122); c.line_to(x, 176); st_(c, 4)
    for y, h in ((112, 12), (174, 12)): c.rectangle(92, y, 56, h); c.set_source_rgb(.42, .34, .28); c.fill_preserve(); st_(c, 4)
    out(img(s_, (240, 280)), "mo_lantern")
    s_, c = surf(280, 220, 2)                                          # radici che pendono dal soffitto
    for x0, dx, l, w in ((60, -34, 150, 15), (110, 12, 205, 20), (150, 30, 130, 13), (190, -8, 175, 17), (228, 36, 120, 12), (92, -50, 95, 9), (170, 60, 88, 9)):
        T_ = [(x0 + dx * t + 9 * math.sin(t * 7 + x0), -6 + l * t) for t in np.linspace(0, 1, 26)]
        for extra, col in ((5, ink), (0, (.50, .35, .22)), (-.55, (.66, .49, .32))):
            for i in range(25): ww = w * (1 - i / 26) ** .8; ww = ww + extra if extra >= 0 else ww * .32; c.move_to(T_[i][0] - (0 if extra >= 0 else ww * .8), T_[i][1]); c.line_to(T_[i + 1][0] - (0 if extra >= 0 else ww * .8), T_[i + 1][1]); c.set_source_rgb(*col); c.set_line_width(max(1, ww)); c.stroke()
    out(img(s_, (280, 220)), "mo_root")
    s_, c = surf(260, 200, 2)                                          # cristalli grandi che spuntano dal pavimento
    g = cairo.RadialGradient(130, 130, 6, 130, 130, 128); g.add_color_stop_rgba(0, .45, .85, 1, .42); g.add_color_stop_rgba(1, .45, .85, 1, 0); c.arc(130, 130, 128, 0, 7); c.set_source(g); c.fill()
    for x, h, w, a, col in ((84, 96, 32, -.35, (.36, .62, .90)), (182, 104, 34, .32, (.50, .46, .92)), (150, 82, 26, .10, (.34, .78, .86)), (118, 158, 44, -.06, (.42, .80, .98)), (60, 58, 22, -.6, (.52, .48, .94)), (212, 58, 22, .62, (.34, .78, .86))):
        c.save(); c.translate(x, 198); c.rotate(a); c.move_to(-w / 2, 4); c.line_to(-w / 2, -h * .78); c.line_to(0, -h); c.line_to(w / 2, -h * .78); c.line_to(w / 2, 4); c.close_path(); c.set_source_rgb(*col); c.fill_preserve(); st_(c, 5, (.08, .12, .24))
        for x0, x1, f in ((-w / 2 + 2, -w * .14, 1.32), (w * .16, w / 2 - 2, .66)): c.move_to(x0, 2); c.line_to(x0, -h * .77); c.line_to(0, -h + 4); c.line_to(x1, -h * .72); c.line_to(x1, 2); c.close_path(); c.set_source_rgba(*np.clip(np.array(col) * f, 0, 1), .85); c.fill()
        c.restore()
    out(img(s_, (260, 200)), "mo_crystals")
    s_, c = surf(160, 110, 3)                                          # funghi
    for x, h, w, col in ((44, 58, 56, (.86, .44, .30)), (104, 82, 76, (.92, .62, .30)), (136, 40, 40, (.86, .44, .30))):
        c.move_to(x - w * .13, 110); c.curve_to(x - w * .08, 110 - h * .5, x - w * .1, 110 - h * .6, x - w * .1, 110 - h * .7); c.line_to(x + w * .1, 110 - h * .7); c.curve_to(x + w * .1, 110 - h * .5, x + w * .08, 110 - h * .4, x + w * .14, 110); c.close_path(); c.set_source_rgb(.93, .86, .72); c.fill_preserve(); st_(c, 4)
        c.move_to(x - w / 2, 110 - h * .6); c.curve_to(x - w / 2, 110 - h * 1.12, x + w / 2, 110 - h * 1.12, x + w / 2, 110 - h * .6); c.curve_to(x + w * .25, 110 - h * .5, x - w * .25, 110 - h * .5, x - w / 2, 110 - h * .6); c.close_path(); c.set_source_rgb(*col); c.fill_preserve(); st_(c, 4)
        for dx, dy, q in ((-.2, .78, .07), (.12, .86, .08), (.28, .7, .05)): c.arc(x + dx * w, 110 - h * dy, w * q, 0, 7); c.set_source_rgb(1, .95, .84); c.fill()
    out(img(s_, (160, 110)), "mo_shrooms", False)
    s_, c = surf(260, 150, 2); z = np.random.default_rng(4)            # mucchio di nocciole
    for row in range(5):
        for i in range(9 - 2 * row):
            x, y = 130 + (i - (8 - 2 * row) / 2) * 27 + 5 * (z.random() - .5), 132 - row * 24 + 4 * z.random(); c.save(); c.translate(x, y); c.rotate((z.random() - .5) * 1.2); c.move_to(0, -17); c.curve_to(20, -10, 18, 16, 0, 17); c.curve_to(-18, 16, -20, -10, 0, -17); c.close_path(); g = cairo.LinearGradient(-14, -10, 14, 14); g.add_color_stop_rgb(0, .86, .58, .30); g.add_color_stop_rgb(1, .50, .28, .12); c.set_source(g); c.fill_preserve(); st_(c, 3.4); c.arc(0, 9, 9, .2, math.pi - .2); c.set_source_rgb(.80, .70, .52); c.fill(); c.restore()
    out(img(s_, (260, 150)), "mo_nuts", False)
    s_, c = surf(300, 130, 2); c.move_to(14, 126); c.curve_to(0, 78, 40, 62, 150, 62); c.curve_to(260, 62, 300, 78, 286, 126); c.close_path(); c.set_source_rgb(.80, .64, .32); c.fill_preserve(); st_(c, 5); z = np.random.default_rng(5)      # giaciglio di paglia, con la coperta e un cuscino
    for _ in range(80): x, y = 16 + 268 * z.random(), 70 + 54 * z.random(); a = (z.random() - .5) * .9; c.move_to(x, y); c.line_to(x + 22 * math.cos(a), y + 22 * math.sin(a)); st_(c, 2.2, ((.95, .82, .48), (.60, .44, .18))[int(z.random() < .4)])
    c.move_to(120, 66); c.curve_to(150, 34, 260, 36, 280, 74); c.line_to(286, 122); c.line_to(128, 122); c.close_path(); c.set_source_rgb(.74, .24, .20); c.fill_preserve(); st_(c, 5)
    for i in range(3): c.move_to(160 + 44 * i, 44 + 2 * i); c.line_to(164 + 44 * i, 122); st_(c, 8, (.94, .80, .50))
    c.save(); c.translate(68, 62); c.scale(44, 21); c.arc(0, 0, 1, 0, 7); c.restore(); c.set_source_rgb(.95, .92, .84); c.fill_preserve(); st_(c, 5); out(img(s_, (300, 130)), "mo_bed", False)
    s_, c = surf(320, 260, 2)                                          # la dispensa: due ripiani con vasi e formaggi
    for y in (120, 236):
        for i, x in enumerate((40, 92, 150, 214, 276)):
            t = (i + (y > 200)) % 4
            if t == 0: c.rectangle(x - 19, y - 52, 38, 50); c.set_source_rgb(.78, .32, .22); c.fill_preserve(); st_(c, 4); c.rectangle(x - 23, y - 62, 46, 14); c.set_source_rgb(.90, .80, .58); c.fill_preserve(); st_(c, 4)
            if t == 1: c.move_to(x - 28, y - 2); c.line_to(x - 28, y - 26); c.line_to(x + 28, y - 40); c.line_to(x + 28, y - 2); c.close_path(); c.set_source_rgb(.98, .80, .32); c.fill_preserve(); st_(c, 4); [(c.arc(x + dx, y - dy, 4.5, 0, 7), c.set_source_rgb(.80, .58, .16), c.fill()) for dx, dy in ((-12, 14), (8, 20), (18, 10))]
            if t == 2: c.move_to(x - 15, y - 2); c.curve_to(x - 30, y - 36, x - 12, y - 46, x - 9, y - 58); c.line_to(x + 9, y - 58); c.curve_to(x + 12, y - 46, x + 30, y - 36, x + 15, y - 2); c.close_path(); c.set_source_rgb(.42, .56, .46); c.fill_preserve(); st_(c, 4)
            if t == 3: [(c.arc(x + dx, y - dy, 13, 0, 7), c.set_source_rgb(.84, .26, .20), c.fill_preserve(), st_(c, 4)) for dx, dy in ((-14, 14), (14, 14), (0, 34))]
        wood(c, 6, y + 9, 314, y + 9, 20)
    wood(c, 18, 60, 18, 258, 18); wood(c, 302, 60, 302, 258, 18); out(img(s_, (320, 260)), "mo_shelf")

    ghiaccio()


def ghiaccio():
    """L'ago di ghiaccio che si stacca e resta piantato (in cima è largo e piatto, con un cuscino di neve), e la lastra sottile che l'ago sfonda."""
    s, c = surf(200, 400, 3); r = np.random.default_rng(12); ink = (.10, .27, .42)
    L = [(8, 26), (16, 90), (30, 150), (40, 214), (62, 282), (78, 336), (99, 396)]; R = [(192, 26), (186, 84), (170, 150), (162, 220), (138, 280), (122, 338), (101, 396)]; M = [(78, 26), (88, 96), (84, 170), (96, 240), (98, 310), (100, 396)]; N = [(140, 26), (134, 110), (128, 190), (116, 262), (108, 330), (100, 396)]
    def poly(P_, col, a=1): c.move_to(*P_[0]); [c.line_to(*q) for q in P_[1:]]; c.close_path(); c.set_source_rgba(*col, a); c.fill()
    poly(L + M[::-1], (.74, .91, .99)); poly(M + N[::-1], (.52, .80, .97)); poly(N + R[::-1], (.30, .60, .86))
    for y0, y1, k in ((60, 120, 0), (150, 206, 1), (172, 222, 1), (110, 160, 2), (190, 250, 2)): P_ = [(L, M, N)[k][i] for i in (1, 2, 3)]; x = (28, 92, 136)[k] + 8 * r.random(); poly([(x, y0), (x + 16, y0 + 14), (x + 13, y1), (x + 3, y1 - 10)], (.95, .99, 1), .55)
    for a, b in (((18, 100), (86, 128)), ((86, 170), (166, 150)), ((44, 226), (96, 244)), ((96, 250), (150, 236)), ((68, 300), (128, 312))): c.move_to(*a); c.line_to(*b); c.set_source_rgba(1, 1, 1, .6); c.set_line_width(3); c.stroke()
    c.move_to(*L[0]); [c.line_to(*q) for q in L[1:] + R[::-1]]; c.close_path(); c.set_source_rgb(*ink); c.set_line_width(7); c.stroke()
    c.move_to(4, 24); c.curve_to(2, 6, 30, 2, 60, 6); c.curve_to(100, 0, 150, 2, 176, 6); c.curve_to(200, 8, 200, 22, 195, 32); c.curve_to(186, 48, 172, 46, 164, 34); c.curve_to(150, 54, 124, 52, 114, 36); c.curve_to(100, 50, 78, 50, 70, 36); c.curve_to(56, 56, 34, 50, 28, 36); c.curve_to(18, 46, 6, 40, 4, 24); c.close_path()
    g = cairo.LinearGradient(0, 2, 0, 50); g.add_color_stop_rgb(0, 1, 1, 1); g.add_color_stop_rgb(1, .76, .87, .97); c.set_source(g); c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(5); c.stroke(); out(img(s, (200, 400)), "ne_needle")
    s, c = surf(192, 192, 3); g = cairo.LinearGradient(0, 0, 0, 192); g.add_color_stop_rgba(0, .84, .96, 1, .96); g.add_color_stop_rgba(.35, .56, .82, .96, .90); g.add_color_stop_rgba(1, .28, .54, .78, .92); c.rectangle(0, 0, 192, 192); c.set_source(g); c.fill()
    for P_ in ([(96, 20), (84, 62), (104, 96), (88, 140), (98, 192)], [(84, 62), (46, 78), (30, 116), (0, 124)], [(104, 96), (142, 108), (160, 146), (192, 152)], [(30, 116), (40, 158), (26, 192)], [(142, 108), (158, 70), (192, 60)], [(46, 78), (20, 50), (0, 56)]):
        for col, w, dx in ((ink, 5, 0), ((1, 1, 1), 2.4, 3)): c.move_to(P_[0][0] + dx, P_[0][1]); [c.line_to(x + dx, y) for x, y in P_[1:]]; c.set_source_rgba(*col, .85); c.set_line_width(w); c.stroke()
    c.rectangle(0, 0, 192, 13); c.set_source_rgb(.98, 1, 1); c.fill(); c.rectangle(0, 13, 192, 4); c.set_source_rgba(*ink, .55); c.fill(); out(img(s, (192, 192)), "ne_thin", False)
    s, c = surf(260, 126, 3); r = np.random.default_rng(21); ink = (.16, .09, .05)      # nido di rametti, con tre ovetti che spuntano
    for x, col in ((96, (.80, .90, .92)), (166, (.72, .86, .88))): c.save(); c.translate(x, 44); c.scale(20, 26); c.arc(0, 0, 1, 0, 7); c.restore(); c.set_source_rgb(*col); c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(5); c.stroke(); [(c.arc(x + dx, 34 + dy, 2.4, 0, 7), c.set_source_rgb(.42, .46, .42), c.fill()) for dx, dy in ((-7, 0), (5, -6), (8, 6), (-2, 9))]
    c.move_to(10, 62); c.curve_to(40, 50, 220, 50, 250, 62); c.curve_to(244, 104, 200, 124, 130, 124); c.curve_to(60, 124, 16, 104, 10, 62); c.close_path(); g = cairo.LinearGradient(0, 50, 0, 124); g.add_color_stop_rgb(0, .62, .42, .22); g.add_color_stop_rgb(1, .30, .18, .09); c.set_source(g); c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(6); c.stroke()
    for i in range(62):
        x, y, a, l = 26 + 208 * r.random(), 58 + 56 * r.random(), (r.random() - .5) * .9, 26 + 36 * r.random(); y = min(y, 118 - abs(x - 130) * .34); k = .7 + .6 * r.random(); dx, dy = math.cos(a) * l / 2, math.sin(a) * l / 2
        for w, col in ((7, ink), (3.8, (.70 * k, .48 * k, .25 * k))): c.move_to(x - dx, y - dy); c.line_to(x + dx, y + dy); c.set_source_rgb(*col); c.set_line_width(w); c.stroke()
    for x, y, x1, y1 in ((8, 70, -4, 52), (246, 74, 258, 50), (40, 58, 26, 40), (222, 58, 236, 42)): c.move_to(x, y); c.line_to(x1, y1); c.set_source_rgb(*ink); c.set_line_width(5); c.stroke()
    out(img(s, (260, 126)), "mo_nest")
    a = np.asarray(Image.open(find("mo_rim")).convert("RGBA")).astype(np.float32) / 255; L = a[..., :3].mean(2, keepdims=True); L = np.clip((L - .10) / .45, 0, 1); a[..., :3] = np.array([.34, .56, .78]) * (1 - L) + np.array([.92, .97, 1.0]) * L; out(a, "ne_rim", False)      # il ciglio dei ripiani dentro il ghiacciaio: brina
    T = 64; at = np.zeros((4 * T, 4 * T, 4), np.float32); u = (np.arange(T) + .5) / T; u = u * u * (3 - 2 * u); X, Y = np.meshgrid(u, u)      # ombra sfumata: un riquadro per ogni combinazione di spigoli vicini alla roccia
    for m in range(16):
        k = [(m >> b) & 1 for b in range(4)]; v = (k[0] * (1 - X) + k[1] * X) * (1 - Y) + (k[2] * (1 - X) + k[3] * X) * Y; at[m // 4 * T:(m // 4 + 1) * T, m % 4 * T:(m % 4 + 1) * T, 3] = .62 * v
    out(at, "mo_shade", False)
    for n in "ab":                                                     # la quercia d'autunno: la stessa chioma, dal verde all'arancio
        a = np.asarray(Image.open(find("o2_crown_" + n)).convert("RGBA")).astype(np.float32) / 255; L = a[..., :3].max(2, keepdims=True); t = np.clip(L / .75, 0, 1); a[..., :3] = np.array([.30, .10, .03]) * (1 - t) + np.array([.98, .56, .14]) * t; out(a, "au_crown_" + n)


if __name__ == "__main__":
    for n in sys.argv[1:] or ("montagna", "isola", "deserto", "fabbrica", "cose", "macchine", "fondi", "giochi", "tane", "ghiaccio"): globals()[n]()
