#!/usr/bin/env python3
"""Segni a terra dei livelli 3D del cielo: il cratere delle meteore (r3h_crater), le sue braci (r3h_ember) e la bruciatura del fulmine
(r3h_burn), e la pozza delle cascate (r3h_pool). Visti dall'alto, con l'alfa irregolare: si stendono sul terreno (core3d/SkyFx)."""
import os
import numpy as np
import cv2
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "drawable-nodpi")
N = 512
yy, xx = np.mgrid[0:N, 0:N].astype(np.float32)
X, Y = (xx - N / 2 + 0.5) / (N / 2), (yy - N / 2 + 0.5) / (N / 2)
R, A = np.hypot(X, Y), np.arctan2(Y, X)


def noise(seed, f, octv=5, gain=0.55):
    r = np.random.default_rng(seed); out = np.zeros((N, N), np.float32); amp = 1.0; tot = 0
    for _ in range(octv):
        g = r.random((int(f) + 3, int(f) + 3)).astype(np.float32)
        s = int(np.ceil(N * (f + 2) / f)); big = cv2.resize(g, (s, s), interpolation=cv2.INTER_CUBIC)
        out += amp * big[:N, :N]; tot += amp; amp *= gain; f *= 2
    return out / tot


def around(seed, k):
    """Rumore lungo il giro, continuo."""
    r = np.random.default_rng(seed); out = np.zeros_like(A)
    for i in range(1, k):
        out += np.cos(A * i + r.random() * 6.283) * r.normal() / i ** 0.8
    return out / 2.0


def sm(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)


def cracks(seed, n, lo, hi, width, branch=0.55):
    """Crepe che partono dal centro, spezzate e ramificate."""
    r = np.random.default_rng(seed); ss = 2; m = np.zeros((N * ss, N * ss), np.float32)

    def go(x, y, a, l, w, d):
        while l > 0:
            s = r.uniform(0.02, 0.05); a2 = a + r.normal(0, 0.42); x2, y2 = x + np.cos(a2) * s, y + np.sin(a2) * s
            p = lambda u, v: (int((u + 1) * N * ss / 2), int((v + 1) * N * ss / 2))
            cv2.line(m, p(x, y), p(x2, y2), 1.0, max(1, int(w * ss)), cv2.LINE_AA)
            if d and r.random() < branch * 0.35:
                go(x2, y2, a + r.choice([-1, 1]) * r.uniform(0.5, 1.1), l * r.uniform(0.3, 0.6), w * 0.6, d - 1)
            a += r.normal(0, 0.10); x, y, l, w = x2, y2, l - s, max(0.6, w * 0.965)
    for i in range(n):
        a = 6.283 * (i + r.uniform(-0.3, 0.3)) / n
        go(np.cos(a) * lo, np.sin(a) * lo, a, r.uniform(0.6, 1.0) * (hi - lo), width * r.uniform(0.6, 1.2), 2)
    return cv2.resize(m, (N, N), interpolation=cv2.INTER_AREA)


def save(name, rgb, a):
    im = np.dstack([np.clip(rgb, 0, 1), np.clip(a, 0, 1)])
    Image.fromarray((im * 255).round().astype(np.uint8)).save(os.path.join(RES, name + ".png")); print(name)


def crater():
    n1, n2, n3 = noise(3, 5), noise(4, 16), noise(5, 60, 3)
    rim = 0.44 + 0.055 * around(7, 9) + 0.10 * (n1 - 0.5)                     # il bordo della buca, tutt'altro che tondo
    q = R / rim
    # profilo: conca, orlo rialzato, materiale buttato fuori che si spegne
    h = np.where(q < 1, -0.9 * (1 - q ** 2.2), 0) + 0.55 * np.exp(-((q - 1.08) / 0.17) ** 2) + 0.22 * np.exp(-np.maximum(q - 1.1, 0) * 3) * n2 * 2
    h += 0.16 * (n2 - 0.5) + 0.10 * (n3 - 0.5)
    ck = cracks(11, 13, 0.20, 0.92, 3.0)
    h -= 0.35 * cv2.GaussianBlur(ck, (0, 0), 1.2)
    gy, gx = np.gradient(cv2.GaussianBlur(h, (0, 0), 1.3)); k = 34
    nz = 1 / np.sqrt(1 + (gx * k) ** 2 + (gy * k) ** 2)
    lit = np.clip((-gx * k * 0.55 - gy * k * 0.50 + 0.75) * nz, 0.05, 1.5)
    ray = sm(-0.2, 1.0, around(21, 26)) * np.exp(-np.maximum(q - 1.05, 0) * 1.6)
    char = np.clip(1.15 - 0.62 * np.maximum(q - 0.75, 0) + 0.7 * (n1 - 0.5) + 0.35 * ray, 0, 1)
    ash = sm(0.52, 0.74, n2) * sm(0.4, 1.1, q)
    base = np.array([0.105, 0.088, 0.078]) * (0.6 + 0.8 * n3[..., None])
    col = base * (1 - 0.65 * ash[..., None]) + np.array([0.40, 0.37, 0.34]) * 0.65 * ash[..., None] * (0.7 + 0.6 * n3[..., None])
    orlo = np.exp(-((q - 1.10) / 0.20) ** 2)[..., None]
    col = col * (1 - 0.55 * orlo) + np.array([0.33, 0.27, 0.22]) * (0.55 + 0.9 * n2[..., None]) * 0.55 * orlo
    col *= lit[..., None] * 1.35
    col *= (1 - 0.8 * np.clip(ck, 0, 1))[..., None]
    edge = 0.90 + 0.10 * around(31, 14) + 0.35 * (n1 - 0.5) + 0.30 * (n2 - 0.5)
    a = char * (1 - sm(0.52 * edge, 0.98 * edge, R)) * 1.05 + 0.9 * np.clip(ck, 0, 1) * (1 - sm(0.7, 0.95, R))
    a = np.maximum(a, sm(1.15, 0.95, q))
    a *= 1 - sm(0.90, 0.99, R)
    save("r3h_crater", col, a)
    # braci: nel fondo e dentro le crepe
    hot = np.clip(cv2.GaussianBlur(ck, (0, 0), 1.0) * 1.5, 0, 1) * (1 - sm(0.35, 0.80, R + 0.25 * (n1 - 0.5)))
    bed = sm(0.56, 0.72, n2 + 0.10 * (1 - q)) * sm(1.0, 0.45, q)
    glow = np.clip(hot + bed * 0.9, 0, 1); halo = cv2.GaussianBlur(glow, (0, 0), 9)
    t = np.clip(glow * 1.1 + halo * 0.8, 0, 1.4)
    c = np.dstack([np.clip(0.55 + 0.7 * t, 0, 1), np.clip(0.95 * t - 0.12, 0, 1), np.clip(0.8 * t - 0.55, 0, 1)])
    save("r3h_ember", c, np.clip(glow + halo * 0.75, 0, 1) * (1 - sm(0.80, 0.97, R)))


def burn():
    """Il fulmine lascia un disegno a felce (figura di Lichtenberg) attorno al punto colpito, annerito al centro."""
    n1, n2, n3 = noise(43, 6), noise(44, 20), noise(45, 70, 3)
    f = cracks(47, 11, 0.02, 0.95, 5.5, 0.95)
    soft = cv2.GaussianBlur(f, (0, 0), 5)
    core = 1 - sm(0.10, 0.42 + 0.10 * around(51, 11), R + 0.30 * (n1 - 0.5))
    a = np.clip(core * 0.95 + np.clip(f, 0, 1) * 0.85 * (1 - sm(0.60, 0.97, R)) + soft * 0.9 * (1 - sm(0.45, 0.85, R)), 0, 1)
    a *= 0.72 + 0.5 * n2
    col = np.array([0.075, 0.066, 0.064]) * (0.5 + n3[..., None]) + np.array([0.30, 0.28, 0.27]) * (sm(0.60, 0.8, n2) * core)[..., None] * 0.6
    save("r3h_burn", col, a * (1 - sm(0.92, 0.99, R)))



def pool():
    """Pozza ai piedi di una cascata: acqua scura e limpida, schiuma a riccioli più fitta dove l'acqua batte, bordo irregolare e bagnato."""
    n1, n2, n3 = noise(61, 5), noise(62, 14), noise(63, 46, 3)
    rim = 0.66 + 0.06 * around(71, 8) + 0.12 * (n1 - 0.5); q = R / rim
    w1 = np.abs(2 * noise(64, 7) - 1); w2 = np.abs(2 * noise(65, 13) - 1)       # riccioli: creste di rumore deformato
    foam = np.clip(sm(0.20, 0.02, w1) * 0.8 + sm(0.16, 0.02, w2) * 0.6, 0, 1) * (0.35 + 0.65 * sm(1.0, 0.2, q)) + sm(0.50, 0.12, q + 0.5 * (n2 - 0.5)) * 0.9
    foam = np.clip(foam + 0.75 * np.exp(-((q - 0.97) / 0.05) ** 2) * sm(0.42, 0.6, n2), 0, 1) * (0.7 + 0.5 * n3)
    deep = np.array([0.055, 0.115, 0.125]) * (1.3 - 0.6 * q[..., None]) + np.array([0.10, 0.16, 0.17]) * n2[..., None] * 0.6
    col = deep * (1 - foam[..., None]) + np.array([0.86, 0.91, 0.93]) * foam[..., None]
    shore = sm(0.98, 1.05, q); col = col * (1 - shore[..., None]) + np.array([0.06, 0.055, 0.05]) * shore[..., None]
    a = np.where(q < 1, 0.90 + 0.1 * foam, 0.75 * np.exp(-np.maximum(q - 1, 0) * 6)) * (1 - sm(0.90, 0.99, R))
    save("r3h_pool", col, a)


crater(); burn(); pool()
