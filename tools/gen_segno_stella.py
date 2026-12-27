#!/usr/bin/env python3
"""Il segno dove cadono sempre le stelle: un medaglione blu notte con la stella d'oro, che si legge sul marmo e sulle nuvole bianche. Dall'alto (3D) e di taglio (2D)."""
import math, os
import cairocffi as cairo
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")


def medal(c, r):
    def disc(q, col): c.arc(0, 0, q * r, 0, 7); c.set_source_rgba(*col); c.fill()
    disc(1.0, (0.10, 0.08, 0.22, 0.35)); disc(0.95, (0.96, 0.74, 0.20, 1)); disc(0.86, (0.42, 0.20, 0.06, 1)); disc(0.83, (0.09, 0.13, 0.38, 1))
    g = cairo.RadialGradient(0, 0, 0, 0, 0, 0.83 * r); g.add_color_stop_rgba(0, 0.26, 0.40, 0.86, 1); g.add_color_stop_rgba(1, 0.07, 0.10, 0.32, 1)
    c.arc(0, 0, 0.83 * r, 0, 7); c.set_source(g); c.fill()
    for i in range(16):                                    # raggi incisi
        a = i * math.pi / 8 + math.pi / 16; c.move_to(0.56 * r * math.cos(a), 0.56 * r * math.sin(a)); c.line_to(0.76 * r * math.cos(a), 0.76 * r * math.sin(a))
    c.set_source_rgba(0.98, 0.82, 0.36, 0.9); c.set_line_width(0.035 * r); c.stroke()
    for q, col in ((0.66, (0.45, 0.20, 0.04, 1)), (0.60, (1.0, 0.80, 0.22, 1)), (0.34, (1.0, 0.95, 0.66, 1))):
        for i in range(10): a = -math.pi / 2 + i * math.pi / 5; d = q * r * (1 if i % 2 == 0 else 0.44); (c.move_to if i == 0 else c.line_to)(d * math.cos(a), d * math.sin(a))
        c.close_path(); c.set_source_rgba(*col); c.fill()


def save(s, n): s.write_to_png(os.path.join(OUT, n + ".png"))


s = cairo.ImageSurface(cairo.FORMAT_ARGB32, 256, 256); c = cairo.Context(s); c.translate(128, 128); medal(c, 124); save(s, "fx_star_spot")
s = cairo.ImageSurface(cairo.FORMAT_ARGB32, 256, 64); c = cairo.Context(s)
c.save(); c.translate(128, 36); c.scale(1, 0.21); c.arc(0, 0, 122, 0, 7); c.set_source_rgba(0.42, 0.20, 0.06, 1); c.fill(); c.restore()      # lo spessore
c.save(); c.translate(128, 29); c.scale(1, 0.21); medal(c, 124); c.restore(); save(s, "fx_star_spot2")
