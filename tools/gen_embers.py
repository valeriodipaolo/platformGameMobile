#!/usr/bin/env python3
"""Rami e abeti carbonizzati dei livelli di fuoco (r3c_branch, r3c_tree), ripresi dai rami bruciati: oltre al carbone nero, cenere grigia
chiara sul lato di sopra (dove si posa), e braci rosso-arancio che covano sulle punte degli aghi e lungo le crepe, così gli alberi non
sono sagome nere piatte. Uso: python3 tools/gen_embers.py  (parte dalle texture originali di tools/gen_fire.py: lanciarlo una volta sola)"""
import os
import numpy as np
from PIL import Image, ImageFilter

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")


def ember(name, seed, vertical_up):
    im = np.asarray(Image.open(os.path.join(RES, name + ".png")).convert("RGBA"), float) / 255
    h, w = im.shape[:2]
    rgb, a = im[..., :3], im[..., 3]
    r = np.random.default_rng(seed)
    # bordi del fogliame (punte): dove l'alfa cambia
    ab = np.asarray(Image.fromarray((a * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(2)), float) / 255
    tips = np.clip((a - ab) * 4, 0, 1)
    noise = np.asarray(Image.fromarray((r.random((h // 6 + 1, w // 6 + 1)) * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC), float) / 255
    fine = r.random((h, w))
    glow = np.clip(tips * 1.3 * (noise > 0.78) + (fine > 0.992) * 0.7 * (noise > 0.7), 0, 1) * (a > 0.2)
    up = (1 - np.linspace(0, 1, h))[:, None] if vertical_up else np.ones((h, 1))
    ash = np.clip((noise - 0.45) * 2.5, 0, 1) * (0.35 + 0.65 * up) * (1 - glow)
    lum = rgb.mean(axis=2, keepdims=True)
    charcoal = lum * np.array((1.15, 1.0, 0.95)) * 1.4
    out = charcoal * (1 - 0.6 * ash[..., None]) + np.array((0.42, 0.4, 0.38)) * 0.6 * ash[..., None]
    hot = np.array((1.0, 0.42, 0.08))
    out = out * (1 - glow[..., None]) + hot * glow[..., None]
    Image.fromarray((np.dstack([np.clip(out, 0, 1), a]) * 255).astype(np.uint8), "RGBA").save(os.path.join(RES, name + ".png"), optimize=True)


ember("r3c_branch", 3, False)
ember("r3c_tree", 4, True)
print("ok")
