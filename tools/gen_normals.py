#!/usr/bin/env python3
"""Mappe di rilievo (normal map, spazio tangente) per le trame opache del 3D: <nome>_n.png accanto a ogni trama.

Il rilievo si ricava dalla trama stessa: le parti scure sono incavi (crepe, fughe tra le pietre, solchi della corteccia), le chiare
sporgono. Si tengono i dettagli fini e medi (filtro passa-alto a due scale) e si scarta la sfumatura larga del colore, che non è
forma. Le derivate si calcolano con l'avvolgimento ai bordi, così la mappa resta piastrellabile come la trama.
Codifica: R = x lungo u (verso destra), G = y lungo v (verso il basso dell'immagine), B = z fuori dalla superficie.

Uso: python3 tools/gen_normals.py            (tutte)
     python3 tools/gen_normals.py r3_rock    (solo quelle indicate)
"""
import os
import sys

import numpy as np
from PIL import Image
from scipy import ndimage as ndi

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")

# forza del rilievo per trama: pietra, legno e costruzioni in rilievo marcato; terreni medio; pelli e piume dei nemici leggero
STRONG = ["r3_rock", "r3_bark", "r3_wood", "r3h_marble", "r3j_temple", "r3j_crate", "r3j_tnt", "r3j_nitro", "r3j_bounce", "r3j_check",
          "r3s_stone", "r3f_floor", "r3f_panel", "r3f_block", "r3m_rock", "r3m_wall", "r3m_block", "r3m_timber", "r3j_steel"]
MEDIUM = ["r3_grass", "r3_forest", "r3_dirt", "r3a_grass", "r3a_forest", "r3a_foliage", "r3b_grass", "r3b_forest", "r3b_ice",
          "r3c_grass", "r3c_forest", "r3d_grass", "r3d_forest", "r3d_foliage", "r3j_grass", "r3j_forest", "r3j_foliage", "r3j_sand",
          "r3s_sand", "r3s_dune", "r3s_quick", "r3f_belt", "sc_dry", "r3h_cloud"]
MILD = ["foe_fur", "foe_plume", "foe_nut", "foe_cap", "foe_chitin", "foe_skin", "foe_scale", "foe_shell", "foe_snow", "foe_down",
        "foe_petal", "foe_mahogany", "foe_owl", "foe_owlwing", "foe_pengfur", "foe_frog", "foe_trap", "r3h_body"]
STRENGTH = {**{n: 3.2 for n in STRONG}, **{n: 2.0 for n in MEDIUM}, **{n: 1.2 for n in MILD}, "r3d_foliage": 0.9}      # petali: rilievo leggero, forte sembrava lana
ALL = STRONG + MEDIUM + MILD


def normal_map(name, k):
    im = Image.open(os.path.join(RES, name + ".png")).convert("RGB")
    a = np.asarray(im).astype(float) / 255.0
    lum = a @ np.array([0.299, 0.587, 0.114])
    W = lum.shape[1]
    s = W / 256.0                                                    # le scale dei filtri seguono la risoluzione della trama
    fine = lum - ndi.gaussian_filter(lum, 3.0 * s, mode="wrap")
    mid = ndi.gaussian_filter(lum, 1.0 * s, mode="wrap") - ndi.gaussian_filter(lum, 12.0 * s, mode="wrap")
    h = 0.25 * fine + 0.75 * mid                                    # le crepe e le fughe contano più della grana
    h = ndi.gaussian_filter(h, 0.6 * s, mode="wrap")                # niente rumore di pixel
    h /= max(1e-4, np.percentile(np.abs(h), 98))
    gx = (np.roll(h, -1, 1) - np.roll(h, 1, 1)) * 0.5
    gy = (np.roll(h, -1, 0) - np.roll(h, 1, 0)) * 0.5
    sc = k * 2.2 / s                                                 # pendenza in "pixel della trama a 256"
    n = np.dstack([-gx * sc, -gy * sc, np.ones_like(h)])
    n /= np.linalg.norm(n, axis=2, keepdims=True)
    out = ((n * 0.5 + 0.5) * 255).round().astype(np.uint8)
    img = Image.fromarray(out, "RGB")
    if max(img.size) > 256:                                          # metà risoluzione: il rilievo è soprattutto a media scala, e l'APK resta leggero
        img = img.resize((max(64, img.size[0] // 2), max(64, img.size[1] // 2)), Image.LANCZOS)
    img.save(os.path.join(RES, name + "_n.png"), optimize=True)
    flat = float(np.mean(n[..., 2]))
    print("scritto %s_n (forza %.1f, z medio %.2f)" % (name, k, flat))


if __name__ == "__main__":
    for n in (sys.argv[1:] or ALL):
        normal_map(n, STRENGTH[n])
