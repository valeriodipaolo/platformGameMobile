"""Attrezzi per disegnare la campagna d'estate 2D (gen_estate2d.py): cairo per le forme, numpy e OpenCV per sfumature, trame e sfocature."""
import math, os, random
import numpy as np
import cv2
import cairocffi as cairo

T = 96                                                    # pixel per casella
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'app', 'src', 'main', 'res', 'drawable-nodpi')


def hexc(h, a=1.0):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)) + (a,)


def mix(a, b, t):
    a = hexc(a) if isinstance(a, str) else a
    b = hexc(b) if isinstance(b, str) else b
    return tuple(a[i] + (b[i] - a[i]) * t for i in range(4))


def shade(c, k):
    c = hexc(c) if isinstance(c, str) else c
    return (min(1, c[0] * k), min(1, c[1] * k), min(1, c[2] * k), c[3])


class Pic:
    def __init__(self, w, h):
        self.w, self.h = int(w), int(h)
        self.s = cairo.ImageSurface(cairo.FORMAT_ARGB32, self.w, self.h)
        self.c = cairo.Context(self.s)
        self.c.set_line_cap(cairo.LINE_CAP_ROUND)
        self.c.set_line_join(cairo.LINE_JOIN_ROUND)

    # --- colori e sfumature
    def src(self, col):
        if isinstance(col, str): col = hexc(col)
        if isinstance(col, tuple): self.c.set_source_rgba(*col)
        else: self.c.set_source(col)

    def lin(self, x0, y0, x1, y1, *stops):
        g = cairo.LinearGradient(x0, y0, x1, y1)
        for i, st in enumerate(stops):
            t, col = st if isinstance(st, tuple) and not isinstance(st[0], str) and len(st) == 2 else (i / max(1, len(stops) - 1), st)
            g.add_color_stop_rgba(t, *(hexc(col) if isinstance(col, str) else col))
        return g

    def rad(self, x, y, r, *stops, fx=None, fy=None):
        g = cairo.RadialGradient(x if fx is None else fx, y if fy is None else fy, 0, x, y, r)
        for i, st in enumerate(stops):
            t, col = st if isinstance(st, tuple) and not isinstance(st[0], str) and len(st) == 2 else (i / max(1, len(stops) - 1), st)
            g.add_color_stop_rgba(t, *(hexc(col) if isinstance(col, str) else col))
        return g

    # --- forme
    def poly(self, pts, close=True):
        self.c.new_path()
        for i, p in enumerate(pts): (self.c.move_to if i == 0 else self.c.line_to)(*p)
        if close: self.c.close_path()

    def smooth(self, pts, close=True, k=0.5):
        """Curva morbida per i punti (Catmull-Rom)."""
        n = len(pts); c = self.c
        c.new_path(); c.move_to(*pts[0])
        rng = range(n if close else n - 1)
        for i in rng:
            p0 = pts[(i - 1) % n] if close or i > 0 else pts[0]
            p1 = pts[i]; p2 = pts[(i + 1) % n]
            p3 = pts[(i + 2) % n] if close or i + 2 < n else pts[-1]
            c.curve_to(p1[0] + (p2[0] - p0[0]) * k / 3, p1[1] + (p2[1] - p0[1]) * k / 3, p2[0] - (p3[0] - p1[0]) * k / 3, p2[1] - (p3[1] - p1[1]) * k / 3, *p2)
        if close: c.close_path()

    def ell(self, x, y, rx, ry, rot=0.0):
        c = self.c
        c.new_path(); c.save(); c.translate(x, y); c.rotate(rot); c.scale(rx, ry); c.arc(0, 0, 1, 0, 2 * math.pi); c.restore()

    def rrect(self, x, y, w, h, r):
        c = self.c
        c.new_path(); c.arc(x + w - r, y + r, r, -math.pi / 2, 0); c.arc(x + w - r, y + h - r, r, 0, math.pi / 2)
        c.arc(x + r, y + h - r, r, math.pi / 2, math.pi); c.arc(x + r, y + r, r, math.pi, 1.5 * math.pi); c.close_path()

    def fill(self, col, line=None, lw=0):
        self.src(col)
        if line is None: self.c.fill()
        else: self.c.fill_preserve(); self.src(line); self.c.set_line_width(lw); self.c.stroke()

    def stroke(self, col, lw):
        self.src(col); self.c.set_line_width(lw); self.c.stroke()

    def line(self, pts, col, lw, smooth=True):
        if smooth and len(pts) > 2: self.smooth(pts, close=False)
        else: self.poly(pts, close=False)
        self.stroke(col, lw)

    def taper(self, pts, w0, w1, col, line=None, lw=0):
        """Nastro che si assottiglia lungo la curva (rami, zampe, fili d'erba)."""
        P = np.array(pts, float)
        d = np.gradient(P, axis=0); d /= np.maximum(1e-6, np.hypot(d[:, 0], d[:, 1]))[:, None]
        n = np.stack([-d[:, 1], d[:, 0]], 1); w = np.linspace(w0, w1, len(P))[:, None] / 2
        L = P + n * w; R = P - n * w
        self.smooth([tuple(p) for p in L] + [tuple(p) for p in R[::-1]], k=0.5) if len(P) > 2 else self.poly([tuple(p) for p in L] + [tuple(p) for p in R[::-1]])
        self.fill(col, line, lw)

    # --- passaggio a numpy (RGBA non premoltiplicato) e ritorno
    def arr(self):
        self.s.flush()
        a = np.frombuffer(self.s.get_data(), np.uint8).reshape(self.h, self.s.get_stride() // 4, 4)[:, :self.w].astype(np.float32)
        al = a[..., 3:4]; rgb = np.where(al > 0, a[..., :3] * 255 / np.maximum(al, 1), 0)[..., ::-1]
        return np.concatenate([np.clip(rgb, 0, 255), al], -1)

    def paste(self, arr, x=0, y=0, alpha=1.0):
        s = surf(arr)
        self.c.save(); self.c.set_source_surface(s, x, y); self.c.paint_with_alpha(alpha); self.c.restore()


def surf(arr):
    a = np.clip(arr, 0, 255).astype(np.float32); al = a[..., 3:4] / 255
    b = np.concatenate([a[..., 2::-1] * al, a[..., 3:4]], -1)
    b = np.ascontiguousarray(np.clip(b + 0.5, 0, 255).astype(np.uint8))
    s = cairo.ImageSurface.create_for_data(bytearray(b.tobytes()), cairo.FORMAT_ARGB32, b.shape[1], b.shape[0], b.shape[1] * 4)
    return s


def noise(w, h, cell, seed, wrap=True, octaves=4, gain=0.55):
    """Rumore morbido 0..1; si ripete ai bordi se wrap."""
    r = np.random.RandomState(seed); out = np.zeros((h, w), np.float32); amp = 1.0; tot = 0
    for o in range(octaves):
        cx = max(2, int(round(w / cell))); cy = max(2, int(round(h / cell)))
        g = r.rand(cy, cx).astype(np.float32)
        g = np.pad(g, 2, mode='wrap' if wrap else 'edge')
        u = (np.arange(w) + 0.5) * cx / w + 1.5; v = (np.arange(h) + 0.5) * cy / h + 1.5
        mx, my = np.meshgrid(u.astype(np.float32), v.astype(np.float32))
        out += amp * cv2.remap(g, mx, my, cv2.INTER_CUBIC); tot += amp; amp *= gain; cell = max(2, cell / 2)
    out /= tot
    return np.clip((out - 0.5) * 1.6 + 0.5, 0, 1)


def grain(a, k=8, seed=1, cell=5, wrap=False):
    """Trama leggera da pennello su tutto il disegno."""
    h, w = a.shape[:2]
    n = noise(w, h, cell, seed, wrap, 3) - 0.5
    a = a.copy(); a[..., :3] = np.clip(a[..., :3] + n[..., None] * 2 * k, 0, 255)
    return a


def light(a, k=0.35, ang=(-0.6, -0.8), blur=5.0):
    """Volume: bordo in luce dalla parte del sole, in ombra dall'altra (dal rilievo della sagoma sfocata)."""
    al = a[..., 3] / 255
    b = cv2.GaussianBlur(al, (0, 0), blur)
    gx = cv2.Sobel(b, cv2.CV_32F, 1, 0, ksize=3); gy = cv2.Sobel(b, cv2.CV_32F, 0, 1, ksize=3)
    d = -(gx * ang[0] + gy * ang[1]) * blur * 0.9
    a = a.copy(); a[..., :3] = np.clip(a[..., :3] * (1 - np.clip(d, -1, 1) * -k)[..., None], 0, 255) if False else np.clip(a[..., :3] * (1 + k * np.clip(-(-d), -1, 1))[..., None], 0, 255)
    return a


def blur(a, sig):
    """Sfocatura con alfa premoltiplicato."""
    al = a[..., 3:4] / 255; p = np.concatenate([a[..., :3] * al, a[..., 3:4]], -1)
    p = cv2.GaussianBlur(p, (0, 0), sig)
    return np.concatenate([np.where(p[..., 3:4] > 0.5, p[..., :3] * 255 / np.maximum(p[..., 3:4], 0.5), 0), p[..., 3:4]], -1)


def tint(a, col, k):
    c = np.array(hexc(col)[:3], np.float32) * 255
    a = a.copy(); a[..., :3] = a[..., :3] * (1 - k) + c * k
    return a


def over(dst, src, x=0, y=0):
    """Posa src su dst (entrambi RGBA float)."""
    h, w = src.shape[:2]; H, W = dst.shape[:2]
    x0, y0 = max(0, x), max(0, y); x1, y1 = min(W, x + w), min(H, y + h)
    if x1 <= x0 or y1 <= y0: return dst
    s = src[y0 - y:y1 - y, x0 - x:x1 - x]; d = dst[y0:y1, x0:x1]
    sa = s[..., 3:4] / 255; da = d[..., 3:4] / 255; oa = sa + da * (1 - sa)
    rgb = np.where(oa > 0, (s[..., :3] * sa + d[..., :3] * da * (1 - sa)) / np.maximum(oa, 1e-4), 0)
    dst[y0:y1, x0:x1] = np.concatenate([rgb, oa * 255], -1)
    return dst


def save(name, a):
    a = np.clip(a, 0, 255); a[..., :3] = np.where(a[..., 3:4] < 0.5, 0, a[..., :3])
    img = a.astype(np.uint8)
    if a[..., 3].min() >= 254.5: img = img[..., :3][..., ::-1]
    else: img = img[..., [2, 1, 0, 3]]
    cv2.imwrite(os.path.join(OUT, name + '.png'), img, [cv2.IMWRITE_PNG_COMPRESSION, 9])


def leaf(p, x, y, l, w, ang, col):
    c = p.c; c.save(); c.translate(x, y); c.rotate(ang)
    c.new_path(); c.move_to(0, 0); c.curve_to(l * 0.3, -w * 0.75, l * 0.75, -w * 0.55, l, 0); c.curve_to(l * 0.75, w * 0.55, l * 0.3, w * 0.75, 0, 0)
    p.src(col); c.fill(); c.restore()


def crown(w, h, seed, pal, lobes=11, n=2600, size=15, squash=0.92, holes=True):
    """Chioma dipinta a foglie: masse tonde in ombra, poi foglie sempre più chiare verso il sole (in alto a sinistra)."""
    r = random.Random(seed); p = Pic(w, h)
    dark, mid, lt, hi = pal
    cx, cy = w / 2, h / 2; rx, ry = w * 0.29, h * 0.27
    L = []
    for i in range(lobes):
        a = i * 2.39996 + r.random(); q = math.sqrt((i + 0.4) / lobes)
        L.append((cx + rx * q * math.cos(a), cy + ry * q * math.sin(a) * squash, min(w, h) * (0.17 + 0.06 * r.random())))
    L.sort(key=lambda t: -t[1])
    for x, y, k in L:
        for _ in range(60):
            a = r.random() * 6.283; leaf(p, x + k * 0.86 * math.cos(a), y + k * 0.86 * math.sin(a), size * 1.25, size * 0.8, a + r.uniform(-.7, .7), shade(dark, 0.92 + 0.12 * r.random()))
        p.ell(x, y, k * 0.95, k * 0.95); p.fill(dark)
    per = max(1, n // len(L))
    for x, y, k in L:                                        # dal basso in alto: le masse davanti coprono
        base = 0.5 - 0.35 * (y - cy) / (h * 0.5) - 0.12 * (x - cx) / (w * 0.5)
        P = []
        for _ in range(per):
            a = r.random() * 6.283; q = math.sqrt(r.random()) * k * 1.02
            P.append((q * math.cos(a), q * math.sin(a)))
        P.sort(key=lambda t: -(-t[1] * 0.8 - t[0] * 0.45))
        for dx, dy in P[::-1] if False else sorted(P, key=lambda t: (-t[1] * 0.8 - t[0] * 0.45)):
            t = base + 0.62 * ((-dy * 0.8 - dx * 0.5) / k) + r.uniform(-.16, .16)
            col = mix(dark, mid, max(0, min(1, t * 2))) if t < 0.5 else mix(mid, lt, max(0, min(1, (t - 0.5) * 2.2)))
            if t > 0.92 and r.random() < 0.55: col = hexc(hi)
            leaf(p, x + dx, y + dy, size * r.uniform(.7, 1.15), size * r.uniform(.45, .7), math.atan2(dy + k * 0.3, dx) + r.uniform(-.9, .9), col)
    return p.arr()
