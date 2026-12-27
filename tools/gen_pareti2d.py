#!/usr/bin/env python3
"""Pareti, mensole e gradoni di pietra dei livelli 2D: niente blocchetti uguali in fila, ma roccia continua (estate, autunno, inverno, primavera,
fuoco) e architettura di marmo (cielo: colonne scanalate, architravi, muri a grandi lastre).

Ogni atlante è di 16 x 16 caselle: colonna = 4 * bordo orizzontale (0 sinistro, 1 nessuno, 2 destro, 3 tutti e due) + x % 4, riga = 4 * bordo
verticale (0 alto, 1 nessuno, 2 basso, 3 tutti e due) + y % 4 (vedi core/Walls2D.java).

Uso:  python3 tools/gen_pareti2d.py
"""
import math, os
import cairocffi as cairo
import numpy as np
from PIL import Image, ImageFilter

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
C, P = 80, 320
rnd = np.random.default_rng(12)
yy, xx = np.mgrid[0:P, 0:P].astype(np.float32)
fx, fy = xx % C + 0.5, yy % C + 0.5


def tex(n, mode="RGB"): return Image.open(os.path.join(RES, n + ".png")).convert(mode)
def arr(i): return np.asarray(i).astype(np.float32) / 255


def wrap2(a, n):
    k = np.linspace(0, 1, n)[None, :, None]
    b = a[:, :-n].copy(); b[:, :n] = a[:, :n] * k + a[:, -n:] * (1 - k)
    k = k.transpose(1, 0, 2); c = b[:-n].copy(); c[:n] = b[:n] * k + b[-n:] * (1 - k)
    return c


def wave(seed, amp):
    """Profilo irregolare lungo 4 caselle, che si ripete."""
    r = np.random.default_rng(seed); t = np.arange(P) / P * 2 * np.pi; v = np.zeros(P)
    for k in (3, 5, 8, 13, 21, 34, 55): v += np.sin(k * t + r.uniform(0, 7)) / k ** 0.55
    v -= v.min(); return (v / v.max() * amp).astype(np.float32)


def save(sheet, n):
    Image.fromarray((np.clip(sheet, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA").save(os.path.join(RES, n + ".png")); print("scritto", n)


# ---------------------------------------------------------------- roccia
cliff = arr(tex("o2_cliff").resize((384, 384), Image.LANCZOS))
cliff = wrap2(cliff, 64)
lum = cliff.mean(2); lum = lum / lum.mean()
soft = arr(Image.fromarray((np.clip(lum * 0.5, 0, 1) * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(9)))
crack = np.clip((0.86 - lum) / 0.35, 0, 1)
WT, WB, WL, WR = wave(1, 3), wave(2, 13), wave(3, 7), wave(4, 7)
ROCK = [  # nome, colore, tessera d'erba, quanto scende il manto
    ("w2_su", (0.60, 0.57, 0.49), "tile_grass", 15), ("w2_au", (0.56, 0.45, 0.35), "au_grass", 17), ("w2_ar", (0.45, 0.53, 0.66), "ar_grass", 20),
    ("w2_fr", (0.20, 0.17, 0.17), "fr_grass", 11), ("w2_sp", (0.53, 0.55, 0.47), "sp_grass", 17)]
for name, col, turf, deep in ROCK:
    base = lum[..., None] ** 1.15 * np.array(col, np.float32)
    if name == "w2_ar": base += crack[..., None] * np.array([0.05, 0.16, 0.26]) * 0.6
    if name == "w2_fr": base += (np.clip((0.62 - lum) / 0.25, 0, 1) ** 1.3)[..., None] * np.array([1.0, 0.36, 0.05]) * 0.9
    g = arr(tex(turf).resize((C, C), Image.LANCZOS)); g = np.concatenate([g, g[:, ::-1]] * 2, 1); g = np.concatenate([g] * 4, 0)
    edge = deep * 0.7 + wave(7, deep * 0.75)
    sheet = np.zeros((16 * C, 16 * C, 4), np.float32)
    for v in range(4):
        for h in range(4):
            big = np.full((P, P), 999, np.float32)
            top = fy - WT[None, :] if v in (0, 3) else big
            bot = C - fy - WB[None, :] * (1.5 if v == 3 else 1) if v in (2, 3) else big
            lef = fx - WL[:, None] if h in (0, 3) else big
            rig = C - fx - WR[:, None] if h in (2, 3) else big
            if v == 3:                                                  # una mensola: sotto si assottiglia verso i capi
                if h in (0, 3): lef = lef - 14 * np.clip((fy - 26) / 54, 0, 1) ** 1.4
                if h in (2, 3): rig = rig - 14 * np.clip((fy - 26) / 54, 0, 1) ** 1.4
            qx, qy = np.minimum(lef, rig), np.minimum(top, bot)
            r = np.where(top < bot, 12.0, 24.0)
            d = np.where((qx < r) & (qy < r), r - np.hypot(r - np.minimum(qx, r), r - np.minimum(qy, r)), np.minimum(qx, qy))
            a = np.clip(d + 0.5, 0, 1)
            sh = 1 + 0.20 * np.exp(-np.clip(lef, 0, None) / 9) - 0.36 * np.exp(-np.clip(rig, 0, None) / 13) - 0.50 * np.exp(-np.clip(bot, 0, None) / 20) - 0.35 * np.exp(-np.clip(d, 0, None) / 1.6)
            c = base * sh[..., None]
            if v in (0, 3):
                over = np.clip(edge[None, :] - fy + 0.5, 0, 1); shade = np.exp(-np.clip(fy - edge[None, :], 0, None) / 6) * 0.45
                c = c * (1 - shade[..., None]); c = c * (1 - over[..., None]) + g * over[..., None]
                a = np.where((fy < 6) & (over > 0) & (qx > 2), 1, a)
            sheet[v * P:v * P + P, h * P:h * P + P, :3] = np.clip(c, 0, 1); sheet[v * P:v * P + P, h * P:h * P + P, 3] = a
    save(sheet, name)

# ---------------------------------------------------------------- marmo
m = arr(tex("r3e_marble").resize((P + 40, P + 40), Image.LANCZOS)); m = wrap2(m, 40)
m = 0.45 * m + 0.55 * np.clip(m.mean((0, 1), keepdims=True) * 1.03, 0, 1)      # venature leggere, senza macchie
MARBLE = np.clip(m ** 1.3 * np.array([0.95, 0.92, 0.90], np.float32), 0, 1)
GOLD, GOLDL, GOLDD, INK = (0.86, 0.63, 0.20), (1.0, 0.90, 0.55), (0.50, 0.33, 0.08), (0.33, 0.30, 0.36)


def over(rgb, a, draw):
    """Disegna con cairo sopra la lastra (4 x 4 caselle); fuori dalla sagoma non resta niente."""
    s = cairo.ImageSurface(cairo.FORMAT_ARGB32, P, P); c = cairo.Context(s); draw(c)
    b = np.frombuffer(bytes(s.get_data()), np.uint8).reshape(P, P, 4).astype(np.float32) / 255
    return b[..., 2::-1] + rgb * (1 - b[..., 3:]), np.maximum(a, b[..., 3])


def hline(c, x0, x1, y, w, col, al=1.0): c.set_source_rgba(*col, al); c.rectangle(x0, y, x1 - x0, w); c.fill()
def vline(c, x, y0, y1, w, col, al=1.0): c.set_source_rgba(*col, al); c.rectangle(x, y0, w, y1 - y0); c.fill()


def gold(c, x0, x1, y):
    hline(c, x0, x1, y, 5, GOLD); hline(c, x0, x1, y, 1.6, GOLDL); hline(c, x0, x1, y + 4, 1.4, GOLDD)


def meander(c, x0, y0, x1):
    """Greca incisa: un tratto continuo, ombra e luce."""
    def path():
        c.new_path(); c.move_to(x0, y0 + 24)
        x = x0
        while x < x1 - 1:
            for dx, dy in ((0, 0), (32, 0), (32, 18), (15, 18), (15, 9), (23, 9)): c.line_to(x + dx, y0 + dy)
            c.move_to(x + 32, y0 + 18); c.line_to(x + 32, y0 + 24); c.line_to(x + 40, y0 + 24); x += 40
    c.set_line_join(cairo.LINE_JOIN_MITER)
    for dx, col, al, w in ((1.2, (1, 1, 1), 0.9, 3.4), (0, (0.46, 0.42, 0.50), 0.85, 3.2)):
        c.save(); c.translate(dx, dx); path(); c.set_source_rgba(*col, al); c.set_line_width(w); c.stroke(); c.restore()


sheet = np.zeros((16 * C, 16 * C, 4), np.float32)
for v in range(4):
    for h in range(4):
        rgb, a = MARBLE.copy(), np.ones((P, P), np.float32)
        L, R, T, B = h in (0, 3), h in (2, 3), v in (0, 3), v in (2, 3)
        if h == 3 and v != 3:                                           # colonna
            u = (fx - C / 2) / 33.0
            cyl = np.sqrt(np.clip(1 - u * u, 0, 1)); lit = 0.52 + 0.56 * np.clip(0.78 * cyl - 0.42 * u, 0, 1.1)
            fl = np.arcsin(np.clip(u, -1, 1)) / np.pi * 9; k = np.cos(fl * 2 * np.pi); lit = lit * (1 - 0.20 * np.clip(-k, 0, 1) + 0.05 * np.clip(k, 0, 1))
            rgb *= lit[..., None]; a = np.clip(33.5 - np.abs(fx - C / 2), 0, 1)
            def dr(c):
                for i in range(4):
                    for j in range(4):
                        c.save(); c.translate(i * C, j * C); c.rectangle(0, 0, C, C); c.clip()
                        for x in (7, 71.4): vline(c, x, 0, C, 1.6, INK, 0.75)
                        if v == 0:                                      # capitello con le volute
                            g = cairo.LinearGradient(0, 0, C, 0); g.add_color_stop_rgb(0, 0.99, 0.97, 0.94); g.add_color_stop_rgb(1, 0.70, 0.67, 0.70)
                            c.move_to(1, 17); c.line_to(79, 17); c.curve_to(79, 32, 70, 38, 70, 46); c.line_to(10, 46); c.curve_to(10, 38, 1, 32, 1, 17); c.close_path(); c.set_source(g); c.fill_preserve(); c.set_source_rgba(*INK, 0.8); c.set_line_width(1.6); c.stroke()
                            for sx in (14, 66):
                                c.arc(sx, 29, 11.5, 0, 7); c.set_source(g); c.fill_preserve(); c.set_source_rgba(*INK, 0.8); c.set_line_width(1.6); c.stroke()
                                c.arc(sx, 29, 7, 0, 7); c.set_source_rgba(*GOLDD, 0.9); c.set_line_width(2.4); c.stroke(); c.arc(sx, 29, 3, 0, 7); c.set_source_rgb(*GOLD); c.fill()
                            for q in range(3): c.arc(32 + 8 * q, 25, 3.6, 0, math.pi); c.set_source_rgba(*INK, 0.45); c.set_line_width(1.6); c.stroke()
                            c.rectangle(0, 0, C, 13); c.set_source(g); c.fill(); hline(c, 0, C, 0, 1.6, INK, 0.7); gold(c, 0, C, 13); gold(c, 8, 72, 46)
                        if v == 2:                                      # base
                            g = cairo.LinearGradient(0, 0, C, 0); g.add_color_stop_rgb(0, 0.90, 0.88, 0.86); g.add_color_stop_rgb(0.3, 1, 0.98, 0.95); g.add_color_stop_rgb(1, 0.60, 0.57, 0.62)
                            gold(c, 6, 74, 46)
                            for y, w, t in ((51, 35, 11), (61, 38, 8)):
                                c.new_path(); c.arc(40 - w + t / 2, y + t / 2, t / 2, math.pi / 2, 1.5 * math.pi); c.arc(40 + w - t / 2, y + t / 2, t / 2, -math.pi / 2, math.pi / 2); c.close_path(); c.set_source(g); c.fill_preserve(); c.set_source_rgba(*INK, 0.7); c.set_line_width(1.4); c.stroke()
                            c.rectangle(0, 69, C, 11); c.set_source(g); c.fill(); hline(c, 0, C, 69, 1.4, INK, 0.7); hline(c, 0, C, 78.4, 1.6, INK, 0.8)
                        c.restore()
        else:                                                           # muro a lastre, cornicione, architrave
            sh = np.ones((P, P), np.float32)
            if T: sh = np.where(fy < 13, 1.10 - 0.012 * fy, np.where(fy < 24, 0.80 + 0.018 * (fy - 13), 1.0))
            if v == 3: sh = np.where(fy > 56, 1.02 - 0.016 * (fy - 56), sh)
            elif B: sh = np.where(fy > 56, 1.02 - 0.012 * (fy - 56), sh)
            if L: sh = sh + 0.10 * np.exp(-fx / 8)
            if R: sh = sh - 0.26 * np.exp(-(C - fx) / 12)
            rgb *= sh[..., None]
            if v == 3:                                                  # sotto l'architrave i dentelli
                a = np.where((fy > 68) & ((fx % 16 < 2.5) | (fx % 16 > 13.5)), 0, a)
                if L: a = np.where((fx < 5) & (fy > 18), 0, a)
                if R: a = np.where((C - fx < 5) & (fy > 18), 0, a)
            def dr(c):
                if v in (0, 1, 2):
                    for j in range(4):                                  # giunti sottili: lastre di 4 caselle per 2, sfalsate
                        if j % 2 == 0 and not (T and False): hline(c, 0, P, j * C, 1.8, INK, 0.50 if v == 1 else 0); hline(c, 0, P, j * C + 1.4, 1.2, (1, 1, 1), 0.6 if v == 1 else 0)
                        x = 0 if j < 2 else 2 * C; y0 = j * C + (56 if T else 0); vline(c, x, y0, j * C + (50 if B else C), 1.6, INK, 0.50); vline(c, x + 1.4, y0, j * C + (50 if B else C), 1.2, (1, 1, 1), 0.6)
                for i in range(4):
                    for j in range(4):
                        c.save(); c.translate(i * C, j * C); c.rectangle(0, 0, C, C); c.clip(); i0, i1 = (5 if L and v == 3 else 0), (C - 5 if R and v == 3 else C)
                        if T: hline(c, 0, C, 0, 1.6, INK, 0.7); gold(c, 0, C, 13); meander(c, 0, 24, C)
                        if T and v != 3 or v == 3: gold(c, i0, i1, 52)
                        if v == 2: gold(c, 0, C, 50); hline(c, 0, C, 66, 1.4, INK, 0.4); hline(c, 0, C, 78.4, 1.6, INK, 0.8)
                        if v == 3:
                            hline(c, i0, i1, 67, 1.4, INK, 0.45)
                            for q in range(5): hline(c, max(i0, 16 * q + 2.5), min(i1, 16 * q + 13.5), 78.4, 1.6, INK, 0.7)
                        if L: vline(c, i0, 18 if v == 3 else 0, 68 if v == 3 else C, 1.6, INK, 0.8); vline(c, i0 + 9, 18 if T else 0, 52 if T or B else C, 1.4, INK, 0.35 if v != 3 else 0)
                        if R: vline(c, i1 - 1.6, 18 if v == 3 else 0, 68 if v == 3 else C, 1.6, INK, 0.8); vline(c, i1 - 10, 18 if T else 0, 52 if T or B else C, 1.4, INK, 0.35 if v != 3 else 0)
                        if v == 3 and (L or R):
                            for on, x in ((L, 0), (R, C - 1.6)):
                                if on: vline(c, x, 0, 18, 1.6, INK, 0.7)
                        c.restore()
        rgb, al = over(rgb * a[..., None], a, dr)
        ok = al > 0.004
        rgb = np.where(ok[..., None], rgb / np.maximum(al, 0.004)[..., None], 0)
        sheet[v * P:v * P + P, h * P:h * P + P, :3] = rgb; sheet[v * P:v * P + P, h * P:h * P + P, 3] = al
save(sheet, "w2_hv")

# ---------------------------------------------------------------- lastre che cedono: marmo sottile già spezzato, ogni pezzo diverso
N = 96
s = cairo.ImageSurface(cairo.FORMAT_ARGB32, 4 * N, N); c = cairo.Context(s); c.set_line_join(cairo.LINE_JOIN_ROUND); r = np.random.default_rng(5)
for i in range(4):
    c.save(); c.translate(i * N, 0)
    left = [(1.5 + r.uniform(0, 3), y) for y in (2, 14, 27, 38, 50)]; right = [(N - 1.5 - r.uniform(0, 3), y) for y in (50, 38, 27, 14, 2)]
    left[0] = (1.5, 2); right[-1] = (N - 1.5, 2)
    under = [(x, 52 + r.uniform(0, 1) * (13 if 20 < x < 76 else 6)) for x in (12, 24, 35, 47, 58, 70, 83)]
    pts = left + under + right
    c.move_to(*pts[0]); [c.line_to(*q) for q in pts[1:]]; c.close_path()
    g = cairo.LinearGradient(0, 0, 0, 74); g.add_color_stop_rgb(0, 0.99, 0.96, 0.92); g.add_color_stop_rgb(0.25, 0.90, 0.86, 0.84); g.add_color_stop_rgb(1, 0.58, 0.53, 0.60)
    c.set_source(g); c.fill_preserve(); c.save(); c.clip()
    c.rectangle(0, 0, N, 11); c.set_source_rgba(1, 1, 1, 0.55); c.fill(); c.rectangle(0, 11, N, 2.2); c.set_source_rgba(*INK, 0.35); c.fill()
    for q in range(3):                                                  # crepe che partono dal bordo e si aprono
        x, y = r.uniform(12, 84), 0; c.move_to(x, y)
        while y < 74: x += r.uniform(-11, 11); y += r.uniform(7, 14); c.line_to(x, y)
        c.set_source_rgba(0.22, 0.18, 0.26, 0.95); c.set_line_width(2.6 if q else 4.2); c.stroke_preserve(); c.save(); c.translate(1.6, 0.8); c.restore(); c.new_path()
    c.restore()
    c.move_to(*pts[0]); [c.line_to(*q) for q in pts[1:]]; c.close_path(); c.set_source_rgba(0.30, 0.26, 0.34, 0.95); c.set_line_width(2.4); c.stroke()
    for q in range(3):                                                  # schegge che pendono staccate
        x, y, k = r.uniform(18, 78), r.uniform(78, 88), r.uniform(2.5, 5); c.move_to(x - k, y); c.line_to(x + k * 0.6, y - k); c.line_to(x + k, y + k * 0.7); c.close_path(); c.set_source_rgb(0.76, 0.72, 0.74); c.fill_preserve(); c.set_source_rgba(0.30, 0.26, 0.34, 0.9); c.set_line_width(1.4); c.stroke()
    c.restore()
s.write_to_png(os.path.join(RES, "w2_crumble.png")); print("scritto w2_crumble")
