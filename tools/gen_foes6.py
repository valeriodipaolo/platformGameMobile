#!/usr/bin/env python3
"""Nemici cartoon dei temi aggiunti: isola (6), deserto (7), fabbrica (8), montagna (9). Stessi posti di gen_foes4.py: camminatore, spinoso, volatile, saltatore.
Tutti guardano a sinistra.

Uso:  python3 tools/gen_foes6.py
"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_foes2 import C, INK, OUT  # noqa: E402
from gen_foes4 import BLK, W, bird, col, leg, spiky, squash  # noqa: E402


# ------------------------------------------------------------------ isola
def crab(c, f):
    up = 4 if f else -4
    for i in range(3):
        for s in (-1, 1): c.line([(54 + s * 20, 58), (54 + s * (36 + i * 5), 60 + i * 2), (54 + s * (32 + i * 8), 80 - (3 if (i + f) % 2 else 0))], INK, 8); c.line([(54 + s * 20, 58), (54 + s * (36 + i * 5), 60 + i * 2), (54 + s * (32 + i * 8), 79 - (3 if (i + f) % 2 else 0))], col(206, 62, 34), 4)
    for s in (-1, 1):                                            # chele
        x, y = 54 + s * 38, 34 + s * up; c.line([(54 + s * 22, 52), (x, y + 10)], INK, 10); c.line([(54 + s * 22, 52), (x, y + 10)], col(206, 62, 34), 6)
        c.e(x, y, 13, 12, col(238, 88, 48)); c.poly([(x - 5 * s, y - 14), (x + 2 * s, y - 2), (x + 9 * s, y - 15)], INK, 0); c.e(x - 4, y - 3, 4, 3, col(255, 170, 130), 0)
    c.e(54, 58, 30, 18, col(236, 84, 44)); c.e(54, 66, 20, 8, col(255, 190, 140), 0); c.e(42, 48, 8, 4, col(255, 160, 120), 0)
    for s, a in ((-1, 1), (1, 0)): c.line([(54 + s * 10, 46), (54 + s * 11, 34)], INK, 6); c.line([(54 + s * 10, 46), (54 + s * 11, 34)], col(236, 84, 44), 3); c.eye(54 + s * 11, 31, 7, -1, 1)


def urchin(c, f):
    cx, cy = 66, 54 + (2 if f else 0)
    for i, x in enumerate((48, 66, 84)): leg(c, x, 72, 9, 0.35 if (i + f) % 2 else -0.3, col(232, 150, 70), 7)
    for k in range(23):
        a = math.pi * (-0.04 + 1.08 * k / 22); ln = 24 * (0.8 + 0.3 * ((k * 7) % 3) / 2); p = (cx - math.cos(a) * 26, cy - math.sin(a) * 18); q = (cx - math.cos(a) * (26 + ln), cy - math.sin(a) * (18 + ln)); c.line([p, q], INK, 7); c.line([p, q], col(120, 60, 170), 4)
    c.e(cx, cy, 33, 23, col(92, 42, 138)); c.e(cx + 6, cy - 10, 14, 6, col(140, 84, 190), 0); c.e(44, 60, 17, 13, col(244, 196, 130)); c.eye(38, 56, 6, -1, 1); c.eye(52, 56, 6, -1, 0); c.line([(36, 67), (44, 64), (50, 68)], INK, 3)


def toucan(c, f):
    up = f == 0
    c.poly([(80, 50), (114, 46), (116, 60), (80, 62)], col(32, 34, 46))
    if not up: c.poly([(54, 54), (90, 52), (76, 88), (62, 86)], col(20, 22, 32))
    c.e(64, 54, 25, 17, col(34, 36, 48)); c.e(54, 60, 17, 10, W, 0); c.e(40, 40, 15, 14, col(34, 36, 48)); c.e(37, 44, 9, 8, W, 0)
    c.poly([(30, 34), (10, 32), (1, 46), (6, 52), (28, 48)], col(255, 150, 30)); c.poly([(3, 44), (10, 34), (12, 48), (6, 52)], col(200, 40, 30), 0); c.line([(4, 47), (29, 42)], INK, 2); c.eye(38, 37, 6, -1, 1)
    if up: c.poly([(52, 46), (92, 44), (98, 6), (72, 14)], col(20, 22, 32)); [c.line([(68 + k * 8, 40), (80 + k * 6, 14)], col(80, 84, 104), 2) for k in range(3)]


def tiki(c, f):
    dy = 0 if f == 0 else -4; w1, w2 = col(150, 92, 48), col(196, 134, 76)
    if f: [leg(c, x, 90, 10, s * .5, w1, 8) for x, s in ((36, -1), (60, 1))]
    c.poly([(20, 26 + dy), (30, 4 + dy), (38, 18 + dy), (48, 0 + dy), (58, 18 + dy), (68, 4 + dy), (76, 26 + dy)], col(70, 160, 70))      # ciuffo di foglie
    c.rr(18, 24 + dy, 78, 98 + dy, 9, w1); c.rr(23, 28 + dy, 73, 44 + dy, 5, w2, 0); c.line([(20, 48 + dy), (76, 48 + dy)], INK, 3); c.line([(20, 72 + dy), (76, 72 + dy)], INK, 3)
    c.eye(36, 58 + dy, 9, -1, 1); c.eye(60, 58 + dy, 9, -1, 1); c.rr(26, 76 + dy, 70, 92 + dy, 4, col(70, 26, 20), 2)
    for k in range(4): c.poly([(28 + k * 11, 77 + dy), (38 + k * 11, 77 + dy), (33 + k * 11, 86 + dy)], W, 0)


# ------------------------------------------------------------------ deserto
def fennec(c, f):
    sand, lite = col(232, 188, 122), col(252, 236, 206)
    c.line([(82, 60), (98, 52), (100, 36)], INK, 17); c.line([(82, 60), (98, 52), (100, 38)], sand, 12); c.e(100, 34, 6, 7, BLK, 2)
    for i, x in enumerate((44, 54, 74, 82)): leg(c, x, 66, 12, 0.45 if (i + f) % 2 else -0.35, sand, 6)
    c.e(64, 56, 25, 15, sand); c.e(60, 64, 16, 6, lite, 0)
    for x, t in ((24, 10), (42, 26)): c.poly([(x - 6, 36), (t, 2), (x + 10, 32)], sand); c.poly([(x - 2, 32), (t + 3, 10), (x + 6, 30)], col(240, 176, 160), 0)
    c.e(30, 46, 18, 14, sand); c.e(20, 53, 11, 7, lite, 0); c.e(9, 52, 4, 3, BLK, 2); c.eye(28, 43, 6, -1, 1)


def scorpion(c, f):
    b, d = col(196, 104, 40), col(150, 70, 26); s = 3 if f else -3
    for i, x in enumerate((54, 66, 78)): c.line([(x, 66), (x + 8, 72), (x + (6 if (i + f) % 2 else 14), 86)], INK, 7); c.line([(x, 66), (x + 8, 72), (x + (6 if (i + f) % 2 else 14), 85)], d, 3)
    tail = [(92, 60), (110, 50), (116, 34), (106, 19 + s), (90, 14 + s)]
    for k, (x, y) in enumerate(tail): c.e(x, y, 11 - k, 10 - k, b)
    c.poly([(86, 8 + s), (68, 16 + s), (84, 24 + s)], col(90, 20, 30))
    for k in range(4): c.e(88 - k * 11, 62, 13, 13, b if k % 2 else d)
    for sgn, y in ((-1, 50 + s), (1, 68 - s)): c.line([(44, 62), (26, y)], INK, 9); c.line([(44, 62), (26, y)], b, 5); c.e(18, y, 13, 9, b); c.poly([(2, y - 5), (15, y), (2, y + 5)], INK, 0)
    c.e(46, 62, 14, 13, b); c.eye(42, 57, 6, -1, 1)


def vulture(c, f):
    up = f == 0; br, dk = col(104, 74, 58), col(74, 50, 42)
    c.poly([(82, 52), (116, 50), (112, 66), (82, 64)], dk)
    if not up: c.poly([(54, 56), (94, 54), (92, 90), (80, 82), (68, 92), (62, 80)], dk)
    c.e(66, 56, 26, 17, br); c.e(46, 50, 14, 11, col(240, 230, 214)); c.line([(42, 48), (32, 36)], INK, 14); c.line([(42, 48), (32, 36)], col(230, 150, 130), 9); c.e(28, 34, 12, 11, col(236, 160, 140)); c.poly([(20, 32), (4, 38), (10, 46), (20, 42)], col(240, 196, 80), 2); c.eye(28, 31, 5, -1, 1)
    if up: c.poly([(54, 48), (98, 46), (106, 4), (94, 12), (84, 2), (74, 14)], dk); [c.line([(70 + k * 9, 42), (80 + k * 8, 14)], br, 3) for k in range(3)]


def jerboa(c, f):
    air = f == 1; b, l = col(216, 164, 104), col(250, 234, 206)
    c.line([(74, 86), (92, 70), (88, 40)], INK, 6); c.line([(74, 86), (92, 70), (88, 42)], b, 3); c.e(87, 34, 7, 10, BLK, 2); c.e(87, 29, 5, 5, W, 0)
    if air: leg(c, 60, 86, 20, 1.0, b, 7); leg(c, 52, 88, 18, .5, b, 7)
    else: c.line([(58, 86), (72, 92), (54, 101), (38, 101)], INK, 10); c.line([(58, 86), (72, 92), (54, 101), (39, 101)], b, 6)
    c.e(54, 74, 21, 19, b); c.e(47, 80, 13, 12, l, 0); c.line([(38, 76), (28, 82)], INK, 7); c.line([(38, 76), (28, 82)], b, 3)
    for x in (32, 46): c.e(x, 28, 8, 18, b); c.e(x, 29, 4, 12, col(240, 176, 160), 0)
    c.e(33, 56, 16, 14, b); c.e(24, 62, 8, 6, l, 0); c.e(16, 60, 3, 3, col(220, 100, 110), 2); c.eye(32, 53, 7, -1, 1)


# ------------------------------------------------------------------ fabbrica
def tinbot(c, f):
    m, d, y = col(150, 164, 178), col(96, 108, 122), col(250, 196, 40)
    c.rr(28, 64, 88, 82, 9, col(50, 54, 62))
    for k in range(3): c.e(38 + k * 20, 73, 6.5, 6.5, d, 2); a = f * .8 + k; c.line([(38 + k * 20 - 5 * math.cos(a), 73 - 5 * math.sin(a)), (38 + k * 20 + 5 * math.cos(a), 73 + 5 * math.sin(a))], INK, 2)
    c.rr(26, 28, 86, 64, 9, y); c.rr(30, 32, 82, 42, 5, col(255, 226, 120), 0); c.rr(24, 36, 54, 56, 7, col(36, 44, 56)); c.eye(38, 46, 8, -1, 1)
    for k in range(3): c.line([(62, 48 + k * 5), (80, 48 + k * 5)], INK, 2)
    c.line([(66, 28), (70, 12)], INK, 4); c.e(71, 10 + (2 if f else 0), 5, 5, col(230, 50, 40)); c.line([(26, 56), (12, 60)], INK, 9); c.line([(26, 56), (13, 60)], m, 5); c.poly([(14, 52), (2, 54), (10, 60), (2, 66), (14, 68)], m)


def sawbot(c, f):
    cx, cy = 74, 46
    for k in range(14):
        a = 6.2832 * (k + f * .5) / 14; b = a + .30; c.poly([(cx + 30 * math.cos(a - .18), cy + 30 * math.sin(a - .18)), (cx + 43 * math.cos(b), cy + 43 * math.sin(b)), (cx + 30 * math.cos(a + .26), cy + 30 * math.sin(a + .26))], col(214, 222, 230))
    c.e(cx, cy, 33, 33, col(170, 180, 192)); c.e(cx, cy, 22, 22, col(196, 206, 216), 2); c.e(cx, cy, 9, 9, col(80, 88, 100))
    c.rr(24, 54, 104, 80, 8, col(220, 74, 40)); c.rr(28, 57, 100, 63, 3, col(250, 140, 100), 0); c.eye(40, 66, 7, -1, 1); c.eye(56, 66, 7, -1, 0)
    for k in range(3): c.poly([(68 + k * 11, 72), (74 + k * 11, 64), (79 + k * 11, 64), (73 + k * 11, 72)], INK, 0)
    for x in (38, 88): c.e(x, 81, 7, 6, col(50, 54, 62))


def drone(c, f):
    for x in (24, 96): c.line([(60, 40), (x, 26)], INK, 8); c.line([(60, 40), (x, 26)], col(120, 130, 144), 4); c.rr(x - 5, 16, x + 5, 32, 3, col(60, 66, 76)); r = 24 if f == 0 else 9; c.e(x, 14, r, 4, col(210, 224, 236, 190), 2)
    c.e(60, 48, 27, 19, col(80, 148, 200)); c.e(56, 39, 16, 6, col(150, 206, 240), 0); c.e(54, 54, 14, 12, col(28, 34, 44)); c.eye(52, 54, 8, -1, 1)
    c.line([(44, 66), (38, 80)], INK, 4); c.line([(76, 66), (82, 80)], INK, 4); c.line([(30, 81), (48, 81)], INK, 5); c.line([(72, 81), (90, 81)], INK, 5); c.e(78, 50, 4, 4, col(240, 60, 40), 2)


def springbot(c, f):
    top = 34 if f == 0 else 10; bot = 98
    pts = []; y0 = top + 36
    for k in range(7): pts.append((30 if k % 2 else 66, y0 + (bot - y0 - 4) * k / 6))
    c.line(pts, INK, 10); c.line(pts, col(190, 200, 212), 5); c.rr(24, 94, 72, 104, 4, col(70, 76, 88))
    c.rr(16, top, 80, top + 38, 10, col(70, 176, 120)); c.rr(21, top + 4, 75, top + 12, 5, col(150, 226, 180), 0); c.eye(34, top + 21, 8, -1, 1); c.eye(56, top + 21, 8, -1, 0); c.line([(30, top + 33), (60, top + 33)], INK, 3)
    c.line([(48, top), (48, top - 8)], INK, 4); c.e(48, top - 9, 5, 5, col(250, 196, 40))


# ------------------------------------------------------------------ montagna
def marmot(c, f):
    b, d, l = col(158, 112, 70), col(104, 72, 48), col(226, 194, 150)
    c.e(92, 62, 12, 7, d)
    for i, x in enumerate((38, 50, 74, 84)): leg(c, x, 68, 10, 0.45 if (i + f) % 2 else -0.35, d, 8)
    c.e(64, 54, 31, 19, b); c.e(62, 64, 22, 8, l, 0); c.e(74, 43, 16, 6, col(190, 142, 94), 0); c.e(36, 30, 6, 6, d); c.e(27, 46, 19, 17, b); c.e(18, 53, 11, 9, l, 0); c.e(9, 48, 4, 4, BLK, 2); c.rr(12, 58, 20, 66, 1, W, 2); c.line([(16, 58), (16, 66)], INK, 1.5); c.eye(28, 41, 6, -1, 1)


def stonehog(c, f): spiky(c, f, col(112, 116, 124), col(150, 156, 166), W, col(206, 200, 190), 28, col(50, 46, 50))


def chough(c, f): bird(c, f, col(30, 32, 40), col(48, 52, 64), col(24, 26, 34), col(252, 204, 40), "fan")


def kid(c, f):
    """Il capretto di stambecco."""
    air = f == 1; b, l, d = col(190, 146, 98), col(246, 230, 204), col(92, 66, 48)
    if air:
        for x, a in ((36, -.9), (44, -.5), (68, .9), (74, 1.2)): leg(c, x, 82, 20, a, b, 6)
    else:
        for x, a in ((38, -.1), (46, .12), (68, -.1), (76, .12)): leg(c, x, 82, 18, a, b, 6)
    c.poly([(80, 62), (92, 54), (90, 68)], b); c.e(58, 72, 25, 16, b); c.e(56, 80, 17, 7, l, 0); c.line([(38, 66), (30, 50)], INK, 19); c.line([(38, 66), (30, 50)], b, 14)
    for x in (30, 40): c.line([(x, 34), (x + 4, 18), (x + 14, 8)], INK, 9); c.line([(x, 34), (x + 4, 18), (x + 14, 8)], d, 5); c.line([(x - 1, 27), (x + 5, 26)], INK, 2); c.line([(x + 2, 20), (x + 8, 21)], INK, 2)
    c.poly([(42, 42), (58, 36), (50, 50)], b); c.e(27, 46, 16, 13, b); c.e(16, 52, 10, 8, l); c.e(9, 50, 3, 3, BLK, 0); c.poly([(18, 60), (24, 60), (20, 70)], l, 2); c.eye(27, 42, 6, -1, 1)


SETS = {6: (crab, urchin, toucan, tiki), 7: (fennec, scorpion, vulture, jerboa), 8: (tinbot, sawbot, drone, springbot), 9: (marmot, stonehog, chough, kid)}


def main():
    sizes = [(104, 84), (128, 88), (120, 96), (96, 106)]
    for t, fs in SETS.items():
        base = "s2_%d_" % t
        for i, first in ((0, 0), (1, 3), (2, 5), (3, 7)):
            for k in range(2): c = C(*sizes[i]); fs[i](c, k); c.save(base + str(first + k))
        squash(base + "0", base + "2"); squash(base + "7", base + "9")


if __name__ == "__main__": main()
