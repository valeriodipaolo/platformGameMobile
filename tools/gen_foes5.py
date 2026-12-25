#!/usr/bin/env python3
"""Nemici 2D che prima c'erano solo nel 3D, nello stesso stile a cartone (contorno scuro, occhi espressivi): il tronco e la campana
che dondolano, l'angioletto con l'arco e il suo bocciolo, la testa della pianta che si allunga a mordere, lo scoppio del riccio.

Uso:  python3 tools/gen_foes5.py
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_foes2 import C, INK  # noqa: E402

W = (255, 255, 255, 255)


def log():
    c = C(132, 156)                                              # appeso in verticale, il perno è in alto al centro
    c.rr(16, 26, 116, 140, 22, (126, 82, 50, 255), 4)
    for x, y0, y1 in ((32, 44, 96), (48, 60, 128), (68, 40, 84), (84, 74, 130), (100, 46, 104)):
        c.line([(x, y0), (x + 3, (y0 + y1) / 2), (x, y1)], (88, 54, 32, 255), 4)
    c.rr(22, 32, 34, 128, 6, (160, 110, 70, 255), 0)
    c.e(66, 28, 48, 15, (224, 182, 124, 255), 4)
    c.e(66, 28, 32, 9, (198, 150, 94, 255), 0); c.e(66, 28, 18, 5, (224, 182, 124, 255), 0)
    c.poly([(108, 78), (128, 66), (130, 78), (110, 94)], (126, 82, 50, 255), 3); c.e(126, 72, 4, 6, (224, 182, 124, 255), 2)      # il moncone di un ramo
    c.line([(66, 28), (22, 52)], INK, 11); c.line([(66, 28), (22, 52)], (206, 176, 116, 255), 5)
    c.rr(12, 50, 120, 60, 4, (206, 176, 116, 255), 3)
    c.line([(66, 0), (66, 26)], INK, 12); c.line([(66, 0), (66, 26)], (206, 176, 116, 255), 6)
    c.save("fx_log")


def bell():
    c = C(132, 156)
    c.e(66, 142, 13, 11, (190, 130, 30, 255), 4)
    c.poly([(42, 30), (90, 30), (102, 92), (124, 128), (8, 128), (30, 92)], (246, 196, 60, 255), 4)
    c.poly([(48, 36), (58, 36), (48, 92), (32, 120), (24, 120), (40, 90)], (255, 236, 160, 255), 0)
    c.rr(8, 118, 124, 134, 7, (226, 164, 40, 255), 4)
    c.rr(34, 74, 98, 82, 3, (208, 140, 30, 255), 0)
    c.e(66, 22, 14, 12, (226, 164, 40, 255), 4)
    c.line([(66, 0), (66, 14)], INK, 10); c.line([(66, 0), (66, 14)], (236, 90, 110, 255), 5)
    c.save("fx_bell")


def angel(f):
    c = C(136, 128)
    skin, hair = (255, 214, 184, 255), (250, 206, 90, 255)
    up = f == 0
    for dx, dy in ((0, 0), (10, 8)):                             # ali dietro la schiena
        c.poly([(76, 66), (100 + dx, (16 if up else 44) + dy), (126 - dx, (26 if up else 62) + dy), (118 - dx, (54 if up else 86) + dy), (90, 82)], W)
    c.poly([(54, 62), (88, 62), (98, 106), (46, 106)], (250, 250, 255, 255))
    c.line([(56, 104), (50, 118)], INK, 13); c.line([(56, 104), (50, 118)], skin, 7)
    c.line([(80, 104), (86, 118)], INK, 13); c.line([(80, 104), (86, 118)], skin, 7)
    c.line([(48, 76), (96, 86)], (236, 120, 140, 255), 5)
    c.e(66, 40, 24, 22, skin)
    for x, y, r in ((50, 22, 10), (66, 16, 12), (82, 22, 11), (90, 36, 9)):
        c.e(x, y, r, r, hair, 3)
    for x, y, r in ((52, 24, 8), (66, 19, 10), (80, 25, 9)):
        c.e(x, y, r, r, hair, 0)
    c.e(48, 50, 6, 4, (255, 170, 160, 255), 0)
    c.eye(52, 40, 7, -1, 1); c.eye(70, 40, 7, -1, -1)
    c.line([(48, 54), (56, 57), (66, 52)], INK, 3)
    c.d.ellipse([46 * 4, 0, 90 * 4, 10 * 4], outline=(255, 214, 90, 255), width=12)
    pull = 0 if f != 2 else 20
    c.line([(26, 48), (14, 62), (10, 78), (14, 94), (26, 108)], INK, 9)
    c.line([(26, 48), (14, 62), (10, 78), (14, 94), (26, 108)], (190, 120, 60, 255), 4)
    c.line([(26, 48), (28 + pull, 78), (26, 108)], (90, 70, 60, 255), 2)
    c.line([(60, 76), (18, 78)], INK, 12); c.line([(60, 76), (18, 78)], skin, 6)
    if f == 2:
        c.line([(4, 78), (48, 78)], (110, 80, 50, 255), 3)
        c.e(6, 78, 7, 6, (240, 90, 130, 255), 2)
    c.save("fx_angel_%d" % f)


def rose():
    c = C(64, 48)
    c.line([(26, 24), (60, 24)], INK, 7); c.line([(26, 24), (60, 24)], (86, 160, 70, 255), 3)
    c.poly([(40, 22), (52, 10), (50, 22)], (110, 190, 80, 255), 2)
    c.e(20, 24, 15, 13, (240, 90, 130, 255))
    c.e(17, 22, 8, 7, (255, 160, 184, 255), 0); c.e(16, 22, 3, 3, (240, 90, 130, 255), 0)
    c.save("fx_rose")


def trap():
    c = C(104, 112)                                              # guarda in su: chi la disegna la gira verso il robot
    r = (214, 60, 90, 255)
    c.e(52, 70, 36, 32, r)
    c.poly([(14, 56), (52, 78), (90, 56), (84, 12), (52, 40), (20, 12)], r)
    c.poly([(26, 54), (52, 70), (78, 54), (76, 28), (52, 50), (28, 28)], (90, 16, 40, 255), 0)
    for x, y, d in ((24, 30, 1), (26, 42, 1), (34, 54, 1), (80, 30, -1), (78, 42, -1), (70, 54, -1)):
        c.poly([(x - 4 * d, y - 6), (x - 4 * d, y + 6), (x + 11 * d, y - 1)], W, 0)
    for x, y in ((36, 84), (54, 92), (72, 82)):
        c.e(x, y, 5, 5, (255, 236, 240, 255), 0)
    c.save("fx_trap")


def burst():
    c = C(224, 128)                                              # onda di polvere e aculei rasoterra
    for x, y, r in ((36, 104, 20), (68, 92, 26), (112, 84, 32), (156, 92, 26), (190, 104, 20)):
        c.e(x, y, r, r * 0.8, (236, 214, 170, 255), 3)
    for x, y, r in ((36, 104, 20), (68, 92, 26), (112, 84, 32), (156, 92, 26), (190, 104, 20)):
        c.e(x, y, r - 2, r * 0.8 - 2, (250, 236, 206, 255), 0)
    for k in range(9):
        a = math.pi * (k + 0.5) / 9
        x0, y0, x1, y1 = 112 - 56 * math.cos(a), 104 - 40 * math.sin(a), 112 - 104 * math.cos(a), 104 - 92 * math.sin(a)
        c.line([(x0, y0), (x1, y1)], INK, 8); c.line([(x0, y0), (x1, y1)], (150, 176, 60, 255), 4)
    c.save("fx_burst")


def strands():
    c = C(16, 64)                                                # corda: trefoli in diagonale, si ripete in verticale
    c.d.rectangle([2 * 4, 0, 14 * 4, 64 * 4], fill=INK); c.d.rectangle([4 * 4, 0, 12 * 4, 64 * 4], fill=(206, 176, 116, 255))
    for y in range(-16, 72, 16):
        c.line([(4, y + 10), (12, y)], (150, 116, 66, 255), 2.5)
    c.save("fx_rope")
    c = C(16, 64)
    c.d.rectangle([1 * 4, 0, 15 * 4, 64 * 4], fill=INK); c.d.rectangle([4 * 4, 0, 12 * 4, 64 * 4], fill=(70, 150, 60, 255)); c.d.rectangle([5 * 4, 0, 7 * 4, 64 * 4], fill=(120, 190, 96, 255))
    c.save("fx_stem")


if __name__ == "__main__":
    log(); bell(); rose(); trap(); burst(); strands()
    for q in range(3):
        angel(q)
