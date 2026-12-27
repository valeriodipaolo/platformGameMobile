#!/usr/bin/env python3
"""Disegni dei minigiochi 2D (core/Mini*.java): frutta, pigna, riccio appallottolato, api, ghianda. Tinte piatte e contorno scuro, come gli altri nemici 2D."""
import math, os
import cairocffi as cairo

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
INK = (0.13, 0.12, 0.18)


def surf(w, h):
    s = cairo.ImageSurface(cairo.FORMAT_ARGB32, w, h)
    c = cairo.Context(s); c.set_line_join(cairo.LINE_JOIN_ROUND); c.set_line_cap(cairo.LINE_CAP_ROUND)
    return s, c


def rgb(h): return tuple(int(h[i:i + 2], 16) / 255 for i in (0, 2, 4))


def fill(c, col, lw=4.5, ink=INK):
    c.set_source_rgb(*(rgb(col) if isinstance(col, str) else col))
    if lw: c.fill_preserve(); c.set_source_rgb(*ink); c.set_line_width(lw); c.stroke()
    else: c.fill()


def oval(c, x, y, rx, ry, rot=0.0):
    c.save(); c.translate(x, y); c.rotate(rot); c.scale(rx, ry); c.new_sub_path(); c.arc(0, 0, 1, 0, 2 * math.pi); c.restore()


def shine(c, x, y, rx, ry, rot=-0.6, a=0.55):
    oval(c, x, y, rx, ry, rot); c.set_source_rgba(1, 1, 1, a); c.fill()


def leaf(c, x, y, l, rot, col="5dbb46"):
    c.save(); c.translate(x, y); c.rotate(rot); c.move_to(0, 0); c.curve_to(l * .3, -l * .42, l * .8, -l * .36, l, 0); c.curve_to(l * .7, l * .26, l * .3, l * .22, 0, 0); c.close_path(); c.restore(); fill(c, col, 3.5)


def stem(c, x, y, dx, dy, w=6):
    c.move_to(x, y); c.curve_to(x, y - 6, x + dx, y + dy + 6, x + dx, y + dy); c.set_source_rgb(*INK); c.set_line_width(w + 5); c.stroke_preserve(); c.set_source_rgb(*rgb("8a5a2c")); c.set_line_width(w); c.stroke()


def save(s, n): s.write_to_png(os.path.join(OUT, n + ".png"))


def apple(n, col, dark):
    s, c = surf(112, 112)
    def body():
        c.move_to(56, 38); c.curve_to(40, 24, 14, 32, 15, 62); c.curve_to(16, 88, 36, 104, 56, 97); c.curve_to(76, 104, 96, 88, 97, 62); c.curve_to(98, 32, 72, 24, 56, 38); c.close_path()
    body(); fill(c, col, 5)
    c.save(); body(); c.clip(); c.move_to(100, 30); c.curve_to(92, 88, 60, 96, 22, 90); c.line_to(30, 112); c.line_to(112, 112); c.line_to(112, 30); c.close_path(); c.set_source_rgba(*rgb(dark), 0.75); c.fill(); c.restore()
    body(); c.set_source_rgb(*INK); c.set_line_width(5); c.stroke()
    stem(c, 56, 38, 5, -20); leaf(c, 60, 27, 30, -0.35); shine(c, 34, 54, 8, 13, 0.4)
    save(s, n)


def pear():
    s, c = surf(112, 112)
    def body(): c.move_to(56, 22); c.curve_to(38, 22, 42, 44, 32, 56); c.curve_to(12, 78, 26, 104, 56, 104); c.curve_to(86, 104, 100, 78, 80, 56); c.curve_to(70, 44, 74, 22, 56, 22); c.close_path()
    body(); fill(c, "d8d93f", 5)
    c.save(); body(); c.clip(); c.move_to(76, 20); c.curve_to(76, 70, 90, 92, 26, 100); c.line_to(40, 112); c.line_to(112, 112); c.line_to(112, 20); c.close_path(); c.set_source_rgba(*rgb("a9a81f"), .8); c.fill(); c.restore()
    body(); c.set_source_rgb(*INK); c.set_line_width(5); c.stroke(); stem(c, 56, 22, 4, -14); leaf(c, 60, 13, 26, .25); shine(c, 40, 74, 7, 13, .3); save(s, "mg_pear")


def peach():
    s, c = surf(112, 112); oval(c, 56, 64, 41, 38); fill(c, "ffab63", 5)
    c.save(); oval(c, 56, 64, 38.5, 35.5); c.clip(); g = cairo.RadialGradient(78, 86, 4, 70, 78, 52); g.add_color_stop_rgba(0, .93, .32, .25, .95); g.add_color_stop_rgba(1, .95, .4, .3, 0); c.set_source(g); c.paint(); c.restore()
    c.move_to(56, 27); c.curve_to(40, 46, 44, 82, 56, 100); c.set_source_rgba(*rgb("b8452f"), .9); c.set_line_width(4); c.stroke(); stem(c, 56, 28, -2, -12); leaf(c, 56, 22, 34, -.25); leaf(c, 54, 22, 28, 3.5, "4aa538"); shine(c, 32, 54, 6, 11, .5); save(s, "mg_peach")


def cone():
    s, c = surf(112, 128)
    def body(): c.move_to(56, 8); c.curve_to(92, 14, 104, 60, 90, 92); c.curve_to(82, 114, 66, 122, 56, 122); c.curve_to(46, 122, 30, 114, 22, 92); c.curve_to(8, 60, 20, 14, 56, 8); c.close_path()
    body(); fill(c, "6b4526", 5); c.save(); body(); c.clip()
    for r in range(8):
        y = 118 - r * 15
        for k in range(-3, 4):
            x = 56 + (k + (.5 if r % 2 else 0)) * 23; c.move_to(x - 13, y - 13); c.curve_to(x - 12, y + 4, x - 4, y + 7, x, y + 9); c.curve_to(x + 4, y + 7, x + 12, y + 4, x + 13, y - 13); c.close_path(); fill(c, "a8713c" if (r + k) % 2 else "96622f", 3)
            c.move_to(x - 5, y + 1); c.line_to(x + 5, y + 1); c.set_source_rgb(*rgb("d9a765")); c.set_line_width(3); c.stroke()
    c.restore(); body(); c.set_source_rgb(*INK); c.set_line_width(5); c.stroke(); save(s, "mg_cone")


def ball(n):
    """Il riccio appallottolato: aculei larghi e chiari tutt'attorno, il muso ben visibile al centro."""
    s, c = surf(144, 144)
    for R, L, N, w, cols in ((44, 25, 18, 11, ("e8cfa0", "c99f68")), (34, 24, 15, 10, ("f6e8c8", "dcb981"))):
        for i in range(N):
            a = 2 * math.pi * (i + (.5 if R == 34 else 0)) / N; x, y = math.cos(a), math.sin(a)
            c.move_to(72 + x * (R - 12) - y * w, 72 + y * (R - 12) + x * w); c.line_to(72 + x * (R + L), 72 + y * (R + L)); c.line_to(72 + x * (R - 12) + y * w, 72 + y * (R - 12) - x * w); c.close_path(); fill(c, cols[i % 2], 3)
    oval(c, 72, 72, 36, 36); fill(c, "8a5f39", 4); oval(c, 72, 76, 29, 26); fill(c, "ecca9c", 3.5)
    for x in (61, 84): oval(c, x, 69, 8.5, 10); fill(c, "ffffff", 3); oval(c, x + (1 if x < 72 else -1), 71, 4, 5); fill(c, INK, 0)
    oval(c, 72.5, 83, 7.5, 5.5); fill(c, INK, 0); shine(c, 70, 81, 2, 1.4, 0, .8); save(s, n)


def flower():
    """Il fiore che fa lanciare tre ghiande alla volta."""
    s, c = surf(112, 112)
    for i in range(8):
        a = math.pi * i / 4; c.save(); c.translate(56, 56); c.rotate(a); oval(c, 0, -32, 14, 20); c.restore(); fill(c, "ff7fb0" if i % 2 else "ffa3c7", 4.5)
    oval(c, 56, 56, 19, 19); fill(c, "ffd23c", 4.5); shine(c, 50, 49, 5, 4); save(s, "mg_flower")


def queen(n, up):
    """L'ape regina: più grande, con la corona e il mantello di pelo chiaro."""
    s, c = surf(176, 144)
    for k, (x, rot) in enumerate(((92, -.35), (112, .1))):
        oval(c, x, 36 if up else 60, 15, 34 if up else 20, rot + (0 if up else 1.0)); c.set_source_rgba(.78, .9, .98, .9); c.fill_preserve(); c.set_source_rgb(*INK); c.set_line_width(4); c.stroke()
    def ab(): c.move_to(92, 66); c.curve_to(124, 52, 160, 78, 168, 104); c.curve_to(142, 118, 100, 116, 90, 98); c.close_path()
    ab(); fill(c, "f6b81f", 5); c.save(); ab(); c.clip()
    for x in (108, 126, 144): c.move_to(x, 50); c.curve_to(x + 8, 76, x + 4, 100, x - 4, 120); c.set_source_rgb(*rgb("3b2415")); c.set_line_width(9); c.stroke()
    c.restore(); ab(); c.set_source_rgb(*INK); c.set_line_width(5); c.stroke()
    oval(c, 80, 84, 22, 21); fill(c, "f4dfae", 5); oval(c, 50, 78, 25, 24); fill(c, "f6b81f", 5)
    oval(c, 40, 74, 8, 9); fill(c, "ffffff", 3.5); oval(c, 38, 75, 3.5, 4.5); fill(c, INK, 0); c.move_to(30, 62); c.line_to(48, 65); c.set_source_rgb(*INK); c.set_line_width(4.5); c.stroke(); c.arc(40, 90, 7, .3, 2.6); c.stroke()
    c.move_to(34, 54); c.line_to(30, 26); c.line_to(42, 40); c.line_to(52, 20); c.line_to(60, 40); c.line_to(74, 28); c.line_to(68, 56); c.curve_to(56, 50, 44, 50, 34, 54); c.close_path(); fill(c, "ffd84a", 4.5)
    for x, y, k in ((31, 26, "e5484d"), (52, 20, "4fb3e8"), (73, 28, "e5484d")): oval(c, x, y, 5, 5); fill(c, k, 3)
    save(s, n)


def sting():
    s, c = surf(48, 80); c.move_to(24, 76); c.curve_to(6, 44, 8, 8, 24, 6); c.curve_to(40, 8, 42, 44, 24, 76); c.close_path(); fill(c, "ffb32e", 4.5); shine(c, 18, 24, 4, 9, .1, .8); save(s, "mg_sting")


def nut():
    s, c = surf(64, 88); c.move_to(14, 40); c.curve_to(12, 66, 24, 80, 32, 84); c.curve_to(40, 80, 52, 66, 50, 40); c.close_path(); fill(c, "c98338", 4.5); shine(c, 24, 54, 4, 10, .15)
    c.move_to(8, 40); c.curve_to(6, 14, 58, 14, 56, 40); c.curve_to(44, 47, 20, 47, 8, 40); c.close_path(); fill(c, "7a4f27", 4.5); stem(c, 32, 20, 3, -12, 5); save(s, "mg_nut")


def hive():
    s, c = surf(200, 200); lay = ((60, 34, 34), (92, 56, 38), (118, 90, 40), (112, 124, 38), (78, 156, 32))
    stem(c, 100, 26, 0, -14, 12)
    for i, (w, y, h) in enumerate(lay): oval(c, 100, y, w * .72, h * .62); fill(c, "f2b53a" if i % 2 else "e8a126", 5.5)
    oval(c, 100, 126, 21, 19); fill(c, "4a2c12", 5); shine(c, 62, 70, 7, 16, .5, .45); save(s, "mg_hive")


def ring():
    """Anello d'oro con le stelle: il conto degli anelli nel volo notturno."""
    s, c = surf(96, 96); oval(c, 48, 48, 33, 33); c.set_source_rgb(*INK); c.set_line_width(19); c.stroke_preserve(); c.set_source_rgb(*rgb("ffc93c")); c.set_line_width(11); c.stroke()
    for i in range(5):
        a = 2 * math.pi * i / 5 - math.pi / 2; x, y = 48 + 33 * math.cos(a), 48 + 33 * math.sin(a)
        for k in range(10): q = a + math.pi * k / 5; d = 13 if k % 2 == 0 else 5.5; (c.move_to if k == 0 else c.line_to)(x + d * math.cos(q), y + d * math.sin(q))
        c.close_path(); fill(c, "fff0a8", 3)
    save(s, "mg_ring")


def fir():
    """Ciliegio in fiore: il conto degli alberi salvati dal pompiere."""
    s, c = surf(100, 108); c.move_to(42, 104); c.line_to(46, 66); c.line_to(56, 66); c.line_to(60, 104); c.close_path(); fill(c, "8a5a2c", 4.5)
    for k in (0, 1):
        for x, y, q in ((28, 52, 20), (72, 52, 20), (34, 30, 19), (66, 30, 19), (50, 22, 18), (50, 48, 24)): oval(c, x, y, q, q); fill(c, "f7a8c8", 9 if k == 0 else 0)
    for x, y in ((28, 48), (44, 34), (64, 26), (74, 50), (54, 54), (36, 62), (50, 16)):
        for n in range(5): a = n * 2 * math.pi / 5 + x; oval(c, x + 3.6 * math.cos(a), y + 3.6 * math.sin(a), 3.0, 3.0); fill(c, "ffe3ee", 0)
        oval(c, x, y, 2, 2); fill(c, "ffc94d", 0)
    save(s, "mg_fir")


def hornets():
    """Calabroni: le api dello sciame (s2_0_5 e _6), in rosso."""
    import colorsys
    from PIL import Image
    for k in (0, 1):
        im = Image.open(os.path.join(OUT, "s2_0_%d.png" % (5 + k))).convert("RGBA"); px = im.load()
        for y in range(im.height):
            for x in range(im.width):
                R, V, B, A = px[x, y]; h, l, st = colorsys.rgb_to_hls(R / 255, V / 255, B / 255)
                if A and 0.08 < h < 0.18 and st > 0.5 and l > 0.25: q = colorsys.hls_to_rgb(0.012, l * 0.95, 0.9); px[x, y] = tuple(int(255 * v) for v in q) + (A,)
        im.save(os.path.join(OUT, "mg_hornet_%d.png" % k))


def basket():
    s, c = surf(200, 130); c.move_to(14, 40); c.line_to(186, 40); c.line_to(164, 122); c.line_to(36, 122); c.close_path(); c.save(); fill(c, "c08a4a", 6); c.move_to(14, 40); c.line_to(186, 40); c.line_to(164, 122); c.line_to(36, 122); c.close_path(); c.clip()
    for r in range(5):
        for k in range(10): x, y = 8 + k * 21 + (10 if r % 2 else 0), 50 + r * 16; oval(c, x, y, 11, 7); fill(c, "d9a765" if (r + k) % 2 else "b07a3b", 3)
    c.restore(); oval(c, 100, 38, 90, 11); fill(c, "d9a765", 6); save(s, "mg_basket")


apple("mg_apple", "e63b36", "a81f2b"); pear(); peach(); cone(); ball("mg_ball"); flower(); queen("mg_queen_0", True); queen("mg_queen_1", False); sting(); nut(); hive(); basket(); ring(); fir(); hornets()
