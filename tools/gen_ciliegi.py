#!/usr/bin/env python3
"""Primavera, seconda parte: chiome di ciliegio, legno del grande albero (atlante come in gen_pareti2d.py), l'interno cavo, il soffione che regge.

Uso:  python3 tools/gen_ciliegi.py
"""
import math, os
import cairocffi as cairo
import numpy as np
from PIL import Image, ImageFilter

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 96
def tex(n, m="RGB"): return Image.open(os.path.join(RES, n + ".png")).convert(m)
def arr(i): return np.asarray(i).astype(np.float32) / 255
def out(im, n): im.save(os.path.join(RES, n + ".png"), optimize=True); print("scritto", n, im.size)


def flower(s, r, lum):
    """Un fiore di ciliegio a cinque petali, disegnato."""
    q = 4; f = cairo.ImageSurface(cairo.FORMAT_ARGB32, s * q, s * q); c = cairo.Context(f); c.scale(s * q, s * q); c.translate(.5, .5); c.rotate(r.random() * 6.3)
    base = np.array([1.0, 0.70, 0.82]) * (0.55 + 0.5 * lum); lite = np.array([1.0, 0.92, 0.95]) * (0.62 + 0.42 * lum)
    for k in range(5):
        c.save(); c.rotate(k * 2 * math.pi / 5)
        c.move_to(0, 0); c.curve_to(-.30, -.16, -.22, -.46, -.05, -.47); c.line_to(0, -.41); c.line_to(.05, -.47); c.curve_to(.22, -.46, .30, -.16, 0, 0)
        g = cairo.LinearGradient(0, 0, 0, -.47); g.add_color_stop_rgb(0, *np.clip(base * [0.92, 0.62, 0.72], 0, 1)); g.add_color_stop_rgb(.5, *np.clip(base, 0, 1)); g.add_color_stop_rgb(1, *np.clip(lite, 0, 1))
        c.set_source(g); c.fill_preserve(); c.set_source_rgba(.62, .22, .38, .38); c.set_line_width(.022); c.stroke(); c.restore()
    c.arc(0, 0, .085, 0, 7); c.set_source_rgb(.86, .30, .42); c.fill()
    for k in range(7): a = k * .9; c.arc(.13 * math.cos(a), .13 * math.sin(a), .024, 0, 7); c.set_source_rgb(1, .86, .35); c.fill()
    b = np.frombuffer(bytes(f.get_data()), np.uint8).reshape(s * q, s * q, 4)[..., [2, 1, 0, 3]].copy(); al = np.maximum(b[..., 3:], 1) / 255.; b[..., :3] = np.clip(b[..., :3] / al, 0, 255)
    return Image.fromarray(b, "RGBA").resize((s, s), Image.LANCZOS)


def crown(cw, ch, name, seed, n):
    r = np.random.default_rng(seed); W, H = int(cw * N), int(ch * N); im = Image.new("RGBA", (W, H)); items = []
    lobes = [(0.5, 0.42, 0.34, 0.36), (0.22, 0.52, 0.19, 0.31), (0.78, 0.52, 0.19, 0.31), (0.36, 0.34, 0.2, 0.26), (0.64, 0.34, 0.2, 0.26), (0.5, 0.66, 0.30, 0.22)]
    # sotto, una massa piena: fra un fiore e l'altro non si vede il cielo
    m = np.zeros((H, W), np.float32); Y, X = np.mgrid[0:H, 0:W]
    for lx, ly, rx, ry in lobes: m = np.maximum(m, 1 - np.hypot((X / W - lx) / (rx * .97), (Y / H - ly) / (ry * .97)))
    a = np.zeros((H, W, 4), np.float32); t = np.clip(Y / H, 0, 1)[..., None]; a[..., :3] = (1 - t) * np.array([.95, .55, .70]) + t * np.array([.50, .20, .36]); a[..., 3] = np.clip(m * 40, 0, 1)
    im = Image.fromarray((a * 255).astype(np.uint8), "RGBA")
    for lx, ly, rx, ry in lobes:
        for _ in range(n):
            g, q = r.random() * 6.283, r.random() ** 0.5; x, y = np.cos(g) * q, np.sin(g) * q
            items.append((np.clip(0.62 - 0.42 * y - 0.18 * x + 0.14 * (r.random() - 0.5), 0.12, 1.05) * (0.86 if ly > 0.6 else 1), (lx + x * rx) * W, (ly + y * ry) * H))
    items.sort()
    for lum, x, y in items:
        s = int(N * (0.24 + 0.15 * r.random())); c = flower(s, r, float(lum))
        im.alpha_composite(c, (int(np.clip(x - s / 2, 0, W - s)), int(np.clip(y - s / 2, 0, H - s))))
    out(im, name)


def wrap(a, n):
    k = np.linspace(0, 1, n)[None, :, None]; b = a[:, :-n].copy(); b[:, :n] = a[:, :n] * k + a[:, -n:] * (1 - k)
    k = k.transpose(1, 0, 2); c = b[:-n].copy(); c[:n] = b[:n] * k + b[-n:] * (1 - k); return c


def wood():
    C, P = 80, 320; yy, xx = np.mgrid[0:P, 0:P].astype(np.float32); fx, fy = xx % C + .5, yy % C + .5
    b = np.tile(wrap(arr(tex("r3_bark").resize((P // 2 + 32, P + 32), Image.LANCZOS)), 32), (1, 2, 1))      # crepe allungate in verticale
    base = np.clip(b * np.array([1.42, 1.12, 1.02]) * 1.12, 0, 1)
    def wave(seed, amp):
        r = np.random.default_rng(seed); t = np.arange(P) / P * 2 * np.pi; v = sum(np.sin(k * t + r.uniform(0, 7)) / k ** .5 for k in (3, 5, 8, 13, 21, 34)); v -= v.min(); return (v / v.max() * amp).astype(np.float32)
    WT, WB, WL, WR = wave(1, 4), wave(2, 9), wave(3, 7), wave(4, 7); moss = 9 + wave(9, 12)
    S = np.zeros((16 * C, 16 * C, 4), np.float32); big = np.full((P, P), 999, np.float32)
    green = arr(tex("sp_grass").resize((C, C), Image.LANCZOS)); green = np.tile(green[:24], (14, 4, 1))[:P]
    for v in range(4):
        for h in range(4):
            top = fy - WT[None, :] if v in (0, 3) else big; bot = C - fy - WB[None, :] if v in (2, 3) else big; lef = fx - WL[:, None] if h in (0, 3) else big; rig = C - fx - WR[:, None] if h in (2, 3) else big
            qx, qy = np.minimum(lef, rig), np.minimum(top, bot); r = 20.
            d = np.where((qx < r) & (qy < r), r - np.hypot(r - np.minimum(qx, r), r - np.minimum(qy, r)), np.minimum(qx, qy)); a = np.clip(d + .5, 0, 1)
            sh = 1 + .24 * np.exp(-np.clip(lef, 0, None) / 10) - .42 * np.exp(-np.clip(rig, 0, None) / 15) - .5 * np.exp(-np.clip(bot, 0, None) / 18) + .18 * np.exp(-np.clip(top, 0, None) / 10) - .4 * np.exp(-np.clip(d, 0, None) / 1.8)
            c = base * sh[..., None]
            if v in (0, 3):
                o = np.clip(moss[None, :] - fy + .5, 0, 1)[..., None]; c = c * (1 - .4 * np.exp(-np.clip(fy - moss[None, :], 0, None) / 6)[..., None]); g = green[(fy.astype(int) % 24), xx.astype(int)]; c = c * (1 - o) + g * (1.05 - .02 * fy[..., None]) * o
            S[v * P:v * P + P, h * P:h * P + P, :3] = np.clip(c, 0, 1); S[v * P:v * P + P, h * P:h * P + P, 3] = a
    out(Image.fromarray((S * 255 + .5).astype(np.uint8), "RGBA"), "w2_ci")
    k = np.tile(wrap(arr(tex("r3_bark").resize((256 + 32, 512 + 32), Image.LANCZOS)), 32), (1, 2, 1)); k = k.mean(2, keepdims=True) * np.array([.62, .42, .32]) * .92 + np.array([.07, .035, .035])
    out(Image.fromarray((np.clip(k, 0, 1) * 255).astype(np.uint8)), "ch_hollow")


def puff():
    """Il seme di soffione: l'ombrellino di fili bianchi su cui si sta, il gambo e il seme."""
    q = 3; W, H = 330 * q, 250 * q; f = cairo.ImageSurface(cairo.FORMAT_ARGB32, W, H); c = cairo.Context(f); c.scale(q, q); r = np.random.default_rng(4); cx, cy = 165, 118
    c.set_line_cap(cairo.LINE_CAP_ROUND)
    g = cairo.RadialGradient(cx, 60, 10, cx, 60, 170); g.add_color_stop_rgba(0, 1, 1, 1, .62); g.add_color_stop_rgba(1, .86, .93, 1, .30)
    c.move_to(cx, cy); c.curve_to(cx - 40, 78, cx - 110, 70, 8, 26); c.curve_to(cx - 60, 6, cx + 60, 6, 322, 26); c.curve_to(cx + 110, 70, cx + 40, 78, cx, cy); c.set_source(g); c.fill()
    for i in range(70):
        u = -1 + 2 * (i + r.random() * .6) / 70; x = cx + u * 158; y = 9 + 20 * u * u + 5 * r.random()
        c.move_to(cx, cy); c.curve_to(cx + u * 20, 84, cx + u * 90, 62 + 10 * r.random(), x, y); c.set_source_rgba(.62, .70, .80, .50); c.set_line_width(2.3); c.stroke_preserve(); c.set_source_rgba(1, 1, 1, .95); c.set_line_width(1.2); c.stroke()
        for k in range(6):
            a = -math.pi / 2 + (k - 2.5) * .42 + u * .5; l = 9 + 5 * r.random(); c.move_to(x, y + 3); c.line_to(x + l * math.cos(a), y + 3 + l * math.sin(a) * .8); c.set_source_rgba(1, 1, 1, .9); c.set_line_width(1.1); c.stroke()
    c.move_to(cx, cy); c.curve_to(cx + 5, 150, cx - 5, 175, cx, 200); c.set_source_rgb(.42, .30, .20); c.set_line_width(4.4); c.stroke_preserve(); c.set_source_rgb(.78, .62, .42); c.set_line_width(2.4); c.stroke()
    c.save(); c.translate(cx, 218); c.scale(1, 2.2); c.arc(0, 0, 12, 0, 7); c.restore(); g = cairo.LinearGradient(cx - 12, 0, cx + 12, 0); g.add_color_stop_rgb(0, .80, .52, .28); g.add_color_stop_rgb(1, .38, .20, .10); c.set_source(g); c.fill_preserve(); c.set_source_rgb(.24, .12, .07); c.set_line_width(2.4); c.stroke()
    b = np.frombuffer(bytes(f.get_data()), np.uint8).reshape(H, W, 4)[..., [2, 1, 0, 3]].copy(); al = np.maximum(b[..., 3:], 1) / 255.; b[..., :3] = np.clip(b[..., :3] / al, 0, 255)
    out(Image.fromarray(b, "RGBA").resize((330, 250), Image.LANCZOS), "ch_puff")


def clock():
    """Il soffione intero, sul suo stelo: sta sullo sfondo e in primo piano nei prati."""
    q = 3; W, H = 200 * q, 420 * q; f = cairo.ImageSurface(cairo.FORMAT_ARGB32, W, H); c = cairo.Context(f); c.scale(q, q); r = np.random.default_rng(8); cx, cy = 100, 100
    g = cairo.LinearGradient(88, 0, 112, 0); g.add_color_stop_rgb(0, .55, .74, .32); g.add_color_stop_rgb(1, .24, .42, .16)
    c.move_to(95, 110); c.curve_to(92, 240, 104, 320, 94, 420); c.line_to(106, 420); c.curve_to(114, 320, 101, 240, 104, 110); c.close_path(); c.set_source(g); c.fill_preserve(); c.set_source_rgba(.12, .24, .08, .8); c.set_line_width(2); c.stroke()
    g = cairo.RadialGradient(82, 76, 6, cx, cy, 96); g.add_color_stop_rgba(0, 1, 1, 1, .75); g.add_color_stop_rgba(.75, .92, .96, 1, .38); g.add_color_stop_rgba(1, .85, .92, 1, .05); c.arc(cx, cy, 94, 0, 7); c.set_source(g); c.fill()
    for i in range(150):
        a, l = r.random() * 6.283, 94 * (0.45 + .55 * r.random() ** .5); x, y = cx + l * .86 * math.cos(a), cy + l * .86 * math.sin(a)
        c.move_to(cx + 10 * math.cos(a), cy + 10 * math.sin(a)); c.line_to(x, y); c.set_source_rgba(.66, .72, .80, .55); c.set_line_width(1.1); c.stroke()
        for k in range(7): b = a + (k - 3) * .42; c.move_to(x, y); c.line_to(x + 12 * math.cos(b), y + 12 * math.sin(b)); c.set_source_rgba(1, 1, 1, .9); c.set_line_width(1); c.stroke()
    c.arc(cx, cy, 13, 0, 7); c.set_source_rgb(.52, .38, .24); c.fill()
    for i in range(26): a, l = r.random() * 6.3, 11 * r.random() ** .5; c.arc(cx + l * math.cos(a), cy + l * math.sin(a), 1.7, 0, 7); c.set_source_rgb(.30, .19, .11); c.fill()
    b = np.frombuffer(bytes(f.get_data()), np.uint8).reshape(H, W, 4)[..., [2, 1, 0, 3]].copy(); al = np.maximum(b[..., 3:], 1) / 255.; b[..., :3] = np.clip(b[..., :3] / al, 0, 255)
    out(Image.fromarray(b, "RGBA").resize((200, 420), Image.LANCZOS), "ch_clock")


if __name__ == "__main__":
    crown(5.6, 3.4, "ch_crown_a", 5, 150); crown(4.4, 3.0, "ch_crown_b", 9, 120); wood(); puff(); clock()
