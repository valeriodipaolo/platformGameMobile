#!/usr/bin/env python3
"""Nuvole fotorealistiche dei livelli del cielo: compila ed esegue tools/nubi/nubi.c (marcia dei raggi in un volume di vapore, luce del
sole basso con diffusione multipla) e ne sviluppa le immagini come una pellicola.

- r3h_sea   mare di nuvole ripetibile, disegnato già inclinato come lo vede la telecamera del gioco
- r3h_cumuli quattro cumuli con trasparenza (2 x 2)
- r3s_cumuli gli stessi visti dall'alto, per la caduta
- hv_sky    orizzonte dei livelli 2D

Uso:  python3 tools/gen_nubi.py [mare] [cumuli] [alto] [cielo] [--rifai]      (qualche minuto)
"""
import os
import subprocess
import sys
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "app", "src", "main", "res", "drawable-nodpi")
TMP = "/tmp/nubi"


def film(c, ex=0.75):
    c = np.clip(c * ex, 0, None)
    c = c * (2.51 * c + 0.03) / (c * (2.43 * c + 0.59) + 0.14)
    c = np.clip(c, 0, 1) ** (1 / 2.2)
    g = c.mean(2, keepdims=True)
    c = np.clip(g + (c - g) * 1.35, 0, 1)                             # colore un po' più pieno, ombre fredde e luci calde
    return c


def print_film(c, ex=0.62):
    """Stampa più contrastata per le immagini del gioco 3D: creste dorate, incavi azzurri, volumi leggibili anche da lontano."""
    c = film(c, ex)
    l = c.mean(2, keepdims=True)
    t = np.clip((l - 0.30) / 0.62, 0, 1)
    t = 0.45 * t + 0.55 * t * t * (3 - 2 * t)
    lo, hi = np.array([0.40, 0.44, 0.58]), np.array([0.99, 0.91, 0.82])
    return np.clip(0.55 * (lo + (hi - lo) * t) + 0.45 * c * (lo.mean() + (hi.mean() - lo.mean()) * t) / np.maximum(l, 1e-3), 0, 1)


def run(mode, w, h, seed=0):
    out = os.path.join(TMP, "%s%d.raw" % (mode, seed))
    if not os.path.exists(out) or "--rifai" in sys.argv:              # la marcia dei raggi è lenta: si riusa se c'è già
        subprocess.check_call([os.path.join(TMP, "nubi"), mode, str(w), str(h), out, str(seed)])
    return np.fromfile(out, np.float32).reshape(h, w, 4)


def save(name, a):
    Image.fromarray((np.clip(a, 0, 1) * 255).round().astype(np.uint8)).save(os.path.join(RES, name + ".png"))
    print(name, a.shape)


def main():
    os.makedirs(TMP, exist_ok=True)
    subprocess.check_call(["gcc", "-O3", "-march=native", "-ffast-math", os.path.join(HERE, "nubi", "nubi.c"), "-o", os.path.join(TMP, "nubi"), "-lm", "-lpthread"])
    what = [a for a in sys.argv[1:] if a[0] != "-"] or ["mare", "cumuli", "alto", "cielo"]
    if "mare" in what:
        save("r3h_sea", print_film(run("mare", 1024, 1024)[..., :3]))
    if "cumuli" in what:
        atlas = np.zeros((1024, 1024, 4))
        for k, seed in enumerate((1, 3, 6, 8)):
            a = run("cumulo", 620, 620, seed)
            a = a[90:602, 54:566]
            al = a[..., 3:4]
            col = print_film(a[..., :3] / np.maximum(al, 1e-3))
            v = np.linspace(0, 1, 512)[:, None, None]
            al = al * np.clip((0.96 - v) / 0.24, 0, 1) * np.clip(v / 0.04, 0, 1)      # la base svanisce nel mare di nuvole
            al = al ** 0.75
            col = np.where(al > 0.004, col, 0.9)
            y, x = (k // 2) * 512, (k % 2) * 512
            atlas[y:y + 512, x:x + 512] = np.dstack([col, al])
        save("r3h_cumuli", atlas)
    if "alto" in what:
        atlas = np.zeros((1024, 1024, 4))
        for k, seed in enumerate((2, 5, 7, 11)):
            a = run("alto", 512, 512, seed)
            al = a[..., 3:4]
            col = print_film(a[..., :3] / np.maximum(al, 1e-3))
            yy, xx = np.mgrid[0:512, 0:512] / 255.5 - 1
            rim = np.clip((1 - np.maximum(abs(xx), abs(yy))) / 0.10, 0, 1)[..., None]
            y, x = (k // 2) * 512, (k % 2) * 512
            atlas[y:y + 512, x:x + 512] = np.dstack([np.where(al > 0.004, col, 0.9), al * rim])
        save("r3s_cumuli", atlas)
    if "cielo" in what:
        save("hv_sky", film(run("panorama", 2048, 683)[..., :3], 0.60))


if __name__ == "__main__":
    main()
