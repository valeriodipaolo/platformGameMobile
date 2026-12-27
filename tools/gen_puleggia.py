#!/usr/bin/env python3
"""Sostegno delle campane nel cielo 2D: una puleggia d'oro tenuta su da due alucce. Prima era una nuvoletta, uguale a quelle su cui si salta."""
import math, os
import cairocffi as cairo
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi", "fx_puleggia.png")
W, H = 320, 170
INK = (0.13, 0.12, 0.20)
s = cairo.ImageSurface(cairo.FORMAT_ARGB32, W, H); c = cairo.Context(s); c.set_line_join(cairo.LINE_JOIN_ROUND); c.set_line_cap(cairo.LINE_CAP_ROUND)


def shape(col, w=6):
    c.set_source_rgb(*col); c.fill_preserve(); c.set_source_rgb(*INK); c.set_line_width(w); c.stroke()


for sd in (-1, 1):                                         # ali: quattro penne, dalla più lunga in alto alla più corta
    c.save(); c.translate(W / 2 + sd * 26, 96); c.scale(sd, 1)
    for ang, ln, wd, col in ((-34, 122, 25, (0.80, 0.88, 0.99)), (-19, 112, 24, (0.88, 0.94, 1.0)), (-3, 92, 22, (0.95, 0.98, 1.0)), (14, 66, 19, (1, 1, 1))):
        c.save(); c.rotate(math.radians(ang)); c.move_to(0, -wd * 0.45); c.curve_to(ln * 0.4, -wd, ln * 0.85, -wd * 0.9, ln, 0); c.curve_to(ln * 0.8, wd * 0.55, ln * 0.35, wd * 0.6, 0, wd * 0.45); c.close_path(); shape(col); c.restore()
    c.restore()
c.arc(W / 2, 96, 44, 0, 7); shape((0.96, 0.72, 0.16), 7)     # la ruota
c.arc(W / 2, 96, 30, 0, 7); shape((0.78, 0.48, 0.08), 5)
for i in range(4):
    a = i * math.pi / 2 + math.pi / 4; c.move_to(W / 2, 96); c.line_to(W / 2 + 29 * math.cos(a), 96 + 29 * math.sin(a))
c.set_source_rgb(0.98, 0.80, 0.28); c.set_line_width(9); c.stroke()
c.arc(W / 2, 96, 11, 0, 7); shape((1.0, 0.88, 0.45), 5)
c.arc(W / 2, 96, 37, 3.6, 4.7); c.set_source_rgba(1, 0.97, 0.80, 0.9); c.set_line_width(6); c.stroke()      # riflesso
s.write_to_png(OUT)
