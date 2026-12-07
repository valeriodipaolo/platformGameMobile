#!/usr/bin/env python3
"""Caselle dei pendii del 2D (una per mondo): il terreno sale verso destra a 45 gradi. La terra è quella della casella di
terra del mondo, tagliata in diagonale; lungo il taglio corre la fascia d'erba della casella col prato (piegata a seguire il
pendio) e sopra, i ciuffi del bordo. Alta 96+28: la fascia in cima è lo spazio dei ciuffi, che sporgono sopra la superficie.
La discesa è la stessa immagine specchiata.
Sotto la casella altri 33 pixel: lì la fascia d'erba dell'angolo basso continua sopra la terra della casella di sotto (è
trasparente fuori dalla fascia), così si raccorda con la fascia del prato in piano accanto invece di finire di netto.

Uso:  python3 tools/gen_slopes.py
"""
import os

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
SETS = [("tile_grass", "tile_dirt", "grass_fringe", "slope_su"), ("au_grass", "au_dirt", "au_fringe", "slope_au"),
        ("ar_grass", "ar_dirt", "ar_fringe", "slope_ar"), ("fr_grass", "fr_dirt", "fr_fringe", "slope_fr"),
        ("sp_grass", "sp_dirt", "sp_fringe", "slope_sp"), ("hv_grass", "hv_dirt", "hv_fringe", "slope_hv")]
N, TOP, BOT, SS = 96, 28, 33, 4          # casella, spazio per i ciuffi sopra, sovracampionamento per il bordo liscio


def load(n, size=None):
    im = Image.open(os.path.join(RES, n + ".png")).convert("RGBA")
    if size: im = im.resize(size, Image.LANCZOS)
    return np.asarray(im).astype(float) / 255.0


for grass_n, dirt_n, fringe_n, out in SETS:
    M = N * SS
    grass, dirt, fringe = load(grass_n, (M, M)), load(dirt_n, (M, M)), load(fringe_n, (M, TOP * SS))
    img = np.zeros((M + TOP * SS + BOT * SS, M, 4))
    band = int(M * 0.34)                                 # fascia d'erba in cima alla casella col prato
    for x in range(M):
        s = M - x                                       # superficie nella colonna x (in pixel dalla cima della casella)
        y0 = TOP * SS + s
        col = np.concatenate([grass[:band, x], dirt[band:, x]])     # in cima l'erba, poi la terra (scorre lungo il pendio)
        # la terra sotto la fascia: quella della casella di terra, al suo posto (così si raccorda con la casella sotto)
        rows = np.arange(y0, M + TOP * SS)
        k = rows - y0
        src = np.where(k < band, k, np.clip(rows - TOP * SS, 0, M - 1))
        img[rows, x] = np.where((k < band)[:, None], grass[np.clip(src, 0, M - 1), x], dirt[np.clip(rows - TOP * SS, 0, M - 1), x])
        # sotto la casella: solo la fascia d'erba (il resto trasparente, si vede la casella di terra)
        ext = np.arange(M + TOP * SS, min(y0 + band, img.shape[0]))
        if len(ext): img[ext, x] = grass[np.clip(ext - y0, 0, M - 1), x]
        # ciuffi del bordo, appena sopra la superficie (come sulle caselle piane: 0.27 sopra, 0.02 dentro)
        fy0 = y0 - int(0.27 / 0.29 * TOP * SS)
        for j in range(TOP * SS):
            yy = fy0 + j
            if 0 <= yy < img.shape[0]:
                a = fringe[j, x, 3]
                img[yy, x, :3] = img[yy, x, :3] * (1 - a) + fringe[j, x, :3] * a
                img[yy, x, 3] = max(img[yy, x, 3], a)
    im = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8), "RGBA").resize((N, N + TOP + BOT), Image.LANCZOS)
    im.save(os.path.join(RES, out + ".png"))
    print("scritto", out)
