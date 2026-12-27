#!/usr/bin/env python3
"""Serpentello di magma dei livelli 2D del fuoco: guizza fuori dalla lava e ci si rituffa (prima al suo posto c'era una palla con gli occhi, il lapillo)."""
import math, os
import cairocffi as cairo
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi", "fx_lapillo.png")
W, H = 144, 256
INK = (0.13, 0.07, 0.07)
s = cairo.ImageSurface(cairo.FORMAT_ARGB32, W, H); c = cairo.Context(s); c.set_line_join(cairo.LINE_JOIN_ROUND); c.set_line_cap(cairo.LINE_CAP_ROUND)


def fill(col, w=5):
    c.set_source_rgb(*col); c.fill_preserve(); c.set_source_rgb(*INK); c.set_line_width(w); c.stroke()


def mid(u): return 72 + 25 * math.sin(u * 7.4) * (0.35 + 0.65 * u), 74 + 158 * u
def half(u): return 21 * (1 - u) ** 0.75 + 3


def frame(u):
    x, y = mid(u); a, b = mid(u - 0.01), mid(u + 0.01); dx, dy = b[0] - a[0], b[1] - a[1]; l = math.hypot(dx, dy)
    return x, y, -dy / l, dx / l


def body(k):
    N = 60; L, R = [], []
    for i in range(N + 1):
        x, y, nx, ny = frame(i / N); h = half(i / N) * k; L.append((x + nx * h, y + ny * h)); R.append((x - nx * h, y - ny * h))
    c.move_to(*L[0]); [c.line_to(*q) for q in L[1:]]; [c.line_to(*q) for q in reversed(R)]; c.close_path()


for i in range(9):                                      # fiammelle lungo i fianchi
    u = 0.10 + 0.095 * i; x, y, nx, ny = frame(u); h = half(u); z = 17 * (1 - 0.55 * u)
    for sd in (-1, 1):
        px, py = x + sd * nx * h * 0.75, y + sd * ny * h * 0.75
        c.move_to(px, py - z * 0.55); c.curve_to(px + sd * nx * z, py + sd * ny * z - z * 0.2, px + sd * nx * z * 1.1, py + z * 0.4, px + sd * nx * z * 1.25, py + z * 1.25); c.curve_to(px + sd * nx * z * 0.5, py + z * 0.9, px, py + z * 0.8, px, py + z * 0.6); c.close_path(); fill((1.0, 0.52, 0.10), 3.5)
x, y = mid(1.0)                                         # la coda finisce in una fiamma
c.move_to(x - 9, y - 6); c.curve_to(x - 17, y + 8, x - 6, y + 12, x - 5, y + 22); c.curve_to(x + 2, y + 16, x + 15, y + 9, x + 9, y - 6); c.close_path(); fill((1.0, 0.62, 0.14), 3.5)
body(1.0); fill((0.10, 0.50, 0.50), 6)                  # squame verde acqua: nel rosso dell.incendio si vede subito
c.save(); body(0.96); c.clip()
for i in range(13):                                     # anelli di magma, incandescenti in mezzo
    u = 0.04 + 0.075 * i; x, y, nx, ny = frame(u); h = half(u)
    for col, w, k in (((0.93, 0.27, 0.07), 8.5, 0.92), ((1.0, 0.66, 0.16), 4.8, 0.72), ((1.0, 0.92, 0.55), 2.0, 0.45)):
        c.move_to(x + nx * h * k, y + ny * h * k - 4); c.curve_to(x + nx * h * k * 0.5, y + 5, x - nx * h * k * 0.5, y + 5, x - nx * h * k, y - ny * h * k - 4); c.set_source_rgb(*col); c.set_line_width(w * (1 - 0.6 * u)); c.stroke()
c.restore()
for sd in (-1, 1):                                      # corna
    c.move_to(72 + sd * 24, 34); c.curve_to(72 + sd * 42, 30, 72 + sd * 50, 14, 72 + sd * 45, 3); c.curve_to(72 + sd * 38, 14, 72 + sd * 24, 14, 72 + sd * 12, 22); c.close_path(); fill((0.96, 0.85, 0.62), 5)
c.move_to(72, 14)                                       # testa a cuneo, guance larghe
for sd in (1, -1):
    if sd == 1: c.curve_to(96, 12, 114, 32, 113, 54); c.curve_to(112, 74, 94, 90, 72, 92)
    else: c.curve_to(50, 90, 32, 74, 31, 54); c.curve_to(30, 32, 48, 12, 72, 14)
c.close_path(); fill((0.16, 0.66, 0.60), 6)
c.move_to(50, 60); c.curve_to(58, 52, 86, 52, 94, 60); c.curve_to(110, 68, 108, 92, 72, 97); c.curve_to(36, 92, 34, 68, 50, 60); c.close_path(); fill((0.58, 0.88, 0.66), 4.5)        # muso largo da drago
c.move_to(43, 74); c.curve_to(56, 83, 88, 83, 101, 74); c.curve_to(98, 90, 84, 94, 72, 94); c.curve_to(60, 94, 46, 90, 43, 74); c.close_path(); fill((0.30, 0.03, 0.04), 4)      # bocca spalancata
for sd in (-1, 1):
    for q, z in ((21, 11), (10, 7)): c.move_to(72 + sd * (q + 4), 78.5); c.line_to(72 + sd * q, 79 + z); c.line_to(72 + sd * (q - 4), 80); c.close_path(); fill((1, 1, 0.95), 2)
    c.arc(72 + sd * 10, 63, 3.2, 0, 7); c.set_source_rgb(*INK); c.fill()
    c.arc(72 + sd * 19, 44, 13, 0, 7); fill((1.0, 0.93, 0.35), 4.5)                                                     # occhi gialli da rettile
    c.save(); c.translate(72 + sd * 18, 46); c.scale(0.42, 1); c.arc(0, 0, 8.5, 0, 7); c.restore(); c.set_source_rgb(*INK); c.fill()
    c.arc(72 + sd * 22 - 3, 40, 2.6, 0, 7); c.set_source_rgb(1, 1, 1); c.fill()
    c.move_to(72 + sd * 5, 38); c.line_to(72 + sd * 34, 27); c.set_source_rgb(*INK); c.set_line_width(8); c.stroke()     # sopracciglia cattive
c.move_to(72, 20); c.curve_to(67, 26, 67, 32, 72, 38); c.curve_to(77, 32, 77, 26, 72, 20); c.close_path(); fill((1.0, 0.66, 0.16), 3)
s.write_to_png(OUT)
