#!/usr/bin/env python3
"""Casse speciali 3D (512x512) sullo stesso legno realistico di tools/gen_crate_wood.py, verniciate e con il simbolo a stampino scrostato:
r3j_tnt (rossa, scritta TNT su targa gialla), r3j_nitro (verde acido, teschio-punto esclamativo in un tondo), r3j_bounce (legno chiaro,
freccia in su), r3j_check (blu, la C del punto di controllo). Uso: python3 tools/gen_crate_special.py"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import importlib.util
spec = importlib.util.spec_from_file_location("cw", os.path.join(os.path.dirname(os.path.abspath(__file__)), "gen_crate_wood.py"))
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
_save = {}
src = open(spec.origin).read().split("Image.fromarray(crate(False)")[0]
ns = {"__file__": spec.origin}
exec(src, ns)
crate = ns["crate"]
N = 512
rng = np.random.default_rng(5)


def font(size):
    for f in ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf"):
        if os.path.exists(f):
            return ImageFont.truetype(f, size)
    return ImageFont.load_default()


def wear_mask(seed, k=0.86):
    r = np.random.default_rng(seed)
    g = r.random((N // 16 + 3, N // 16 + 3))
    a = np.asarray(Image.fromarray((g * 255).astype(np.uint8)).resize((N + 48, N + 48), Image.BICUBIC), float)[:N, :N] / 255
    f = r.random((N, N))
    edge = np.minimum(np.minimum(np.arange(N)[None, :], N - 1 - np.arange(N)[None, :]), np.minimum(np.arange(N)[:, None], N - 1 - np.arange(N)[:, None]))
    worn = (a > k) | (f > 0.993) | ((edge < 12) & (a > k - 0.3))
    return 1.0 - worn.astype(float) * 0.85


def make(name, paint, symbol, seed):
    wood = crate(False).astype(float) / 255
    lum = wood.mean(axis=2, keepdims=True)
    painted = lum * 1.6 * np.array(paint)[None, None, :] + 0.08 * wood
    m = wear_mask(seed)[..., None]
    img = wood * (1 - m) + painted * m                             # vernice scrostata: sotto si vede il legno
    sym = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    symbol(ImageDraw.Draw(sym))
    sa = np.asarray(sym, float) / 255
    sm = sa[..., 3:4] * wear_mask(seed + 9, 0.9)[..., None]
    img = img * (1 - sm) + (sa[..., :3] * (0.75 + 0.35 * lum)) * sm
    img = np.clip(img + rng.normal(0, 0.012, img.shape), 0, 1)
    Image.fromarray((img * 255).astype(np.uint8), "RGB").save(os.path.join(RES, name + ".png"), optimize=True)


def tnt(d):
    d.rounded_rectangle((96, 190, 416, 322), 10, fill=(236, 196, 52, 255))
    f = font(108)
    d.text((256, 256), "TNT", font=f, fill=(150, 20, 16, 255), anchor="mm")


def nitro(d):
    d.ellipse((136, 136, 376, 376), fill=(24, 40, 18, 255))
    d.ellipse((150, 150, 362, 362), outline=(180, 250, 90, 255), width=8)
    d.rounded_rectangle((234, 176, 278, 300), 14, fill=(180, 250, 90, 255))
    d.ellipse((232, 314, 280, 362), fill=(180, 250, 90, 255))


def bounce(d):
    d.polygon([(256, 120), (390, 270), (310, 270), (310, 392), (202, 392), (202, 270), (122, 270)], fill=(250, 236, 200, 255))


def check(d):
    f = font(250)
    d.text((262, 250), "C", font=f, fill=(250, 250, 250, 255), anchor="mm")


make("r3j_tnt", (0.95, 0.32, 0.12), tnt, 1)
make("r3j_nitro", (0.45, 0.95, 0.25), nitro, 2)
make("r3j_bounce", (1.0, 0.8, 0.55), bounce, 3)
make("r3j_check", (0.25, 0.45, 1.0), check, 4)
print("ok")
