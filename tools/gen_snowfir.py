#!/usr/bin/env python3
"""Rami d'abete innevati (r3b_branch, r3b_tree) ricavati dai rami verdi d'estate: aghi verde scuro freddo, e la neve posata a cumuli
morbidi solo sul lato di sopra (dove cade), con un bordo in ombra azzurrina; sotto il ramo resta verde. Uso: python3 tools/gen_snowfir.py"""
import os
import numpy as np
from PIL import Image, ImageFilter

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")


def blobs(h, w, count, rmin, rmax, seed):
    r = np.random.default_rng(seed)
    yy, xx = np.mgrid[0:h, 0:w].astype(float)
    m = np.zeros((h, w))
    for _ in range(count):
        cx, cy, rad = r.uniform(0, w), r.uniform(0, h), r.uniform(rmin, rmax)
        m = np.maximum(m, np.clip(1 - ((xx - cx) ** 2 + ((yy - cy) * 1.6) ** 2) / rad ** 2, 0, 1))
    return m


def snowy(src, dst, seed, top_weight):
    im = np.asarray(Image.open(os.path.join(RES, src)).convert("RGBA"), float) / 255
    h, w = im.shape[:2]
    rgb, a = im[..., :3], im[..., 3]
    lum = rgb.mean(axis=2, keepdims=True)
    cold = lum * np.array((0.42, 0.78, 0.72)) * 1.15            # aghi verde-azzurro scuro, conservano luci e ombre
    # neve: cumuli sopra il ramo; più in alto nell'immagine = più neve
    up = np.clip(1 - np.linspace(0, 1, h)[:, None] * top_weight, 0, 1)
    m = blobs(h, w, 900, w * 0.015, w * 0.045, seed) * up
    m = np.asarray(Image.fromarray((m * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.2)), float) / 255
    m = np.clip((m - 0.15) * 2.6, 0, 1) * (a > 0.1)
    # ombra sotto ogni cumulo (la neve fa spessore)
    sh = np.roll(m, 3, axis=0) * (1 - m)
    snow = np.array((0.93, 0.95, 0.98)) * (0.85 + 0.15 * np.roll(m, -2, axis=0))[..., None]
    out = cold * (1 - 0.45 * sh[..., None])
    out = out * (1 - m[..., None]) + snow * m[..., None]
    Image.fromarray((np.dstack([np.clip(out, 0, 1), a]) * 255).astype(np.uint8), "RGBA").save(os.path.join(RES, dst), optimize=True)


snowy("r3_branch.png", "r3b_branch.png", 5, 1.25)
print("ok")
