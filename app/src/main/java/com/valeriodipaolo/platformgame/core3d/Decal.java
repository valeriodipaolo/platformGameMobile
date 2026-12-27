package com.valeriodipaolo.platformgame.core3d;

/**
 * Un'immagine stesa sul terreno (ombra, cratere, bruciatura): una maglia fitta i cui punti si adagiano su quello che c'è sotto, prato,
 * roccia, gradoni, isolotti, assi del ponte, così appare uguale ovunque. Dove sotto c'è il vuoto non si vede.
 */
final class Decal {
    private final int n;
    /** Dislivello, in un quadretto, oltre il quale è una parete: l'immagine riprende sul piano sotto. */
    private static final float STEP = 0.5f;
    final Mesh mesh;
    private final float[] y;

    Decal(int n, int tex) { this(n, tex, 18); }

    /** room = vertici per quadretto: 18 bastano sul terreno; dove l'immagine cade quasi tutta sul ciglio di un blocco ne servono fino a 96. */
    Decal(int n, int tex, int room) {
        this.n = n;
        y = new float[(n + 1) * (n + 1)];
        mesh = new Mesh(new float[n * n * room * Mesh.STRIDE], n * n * room, tex, true, false);
        mesh.dynamic = true; mesh.radius = -1f; mesh.castShadow = false;
    }

    /** Stende l'immagine larga size attorno a (x, z), girata di ang, sulle superfici non più alte di max; lift = quanto sta sopra. */
    void lay(Scene3D s, World3D w, float x, float z, float size, float ang, float max, float lift) {
        float base = w.groundUnder(x, z, max), c = (float) Math.cos(ang), sn = (float) Math.sin(ang);
        for (int i = 0; i <= n; i++) for (int j = 0; j <= n; j++) {
            float u = (i / (float) n - 0.5f) * size, v = (j / (float) n - 0.5f) * size, px = x + u * c - v * sn, pz = z + u * sn + v * c, h = w.groundUnder(px, pz, max);
            if (h != h && w.groundUnder(px, pz, 1e6f) == w.groundUnder(px, pz, 1e6f)) h = base;      // sotto un masso più alto prosegue in piano: la base del masso è più stretta della casella
            y[i * (n + 1) + j] = h + s.bumpAt(px, pz) + lift;
        }
        float[] d = mesh.v;
        int o = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            float a = y[i * (n + 1) + j], e = y[(i + 1) * (n + 1) + j], f = y[(i + 1) * (n + 1) + j + 1], g = y[i * (n + 1) + j + 1];
            if (!(Math.max(Math.max(a, e), Math.max(f, g)) - Math.min(Math.min(a, e), Math.min(f, g)) < STEP)) {      // sul ciglio di un gradino: a quadretti fini, fermandosi un palmo prima dell'orlo (la roccia è smussata)
                final int fine = 4;
                for (int p = 0; p < fine * fine; p++) {
                    float u0 = (i + (p % fine) / (float) fine) / n, v0 = (j + (p / fine) / (float) fine) / n, du = 1f / (n * fine), uc = (u0 + du / 2 - 0.5f) * size, vc = (v0 + du / 2 - 0.5f) * size, cx = x + uc * c - vc * sn, cz = z + uc * sn + vc * c, h = w.groundUnder(cx, cz, max);
                    if (h != h || o + 6 * Mesh.STRIDE > d.length) continue;
                    boolean brink = false;
                    for (int q = 0; q < 4 && !brink; q++) { float t = w.groundUnder(cx + (q == 0 ? 0.13f : q == 1 ? -0.13f : 0f), cz + (q == 2 ? 0.13f : q == 3 ? -0.13f : 0f), 1e6f); brink = !(t > h - STEP); }
                    if (brink) continue;
                    for (int k = 0; k < 6; k++) {
                        float uu = u0 + (k == 1 || k == 2 || k == 4 ? du : 0f), vv = v0 + (k == 2 || k == 4 || k == 5 ? du : 0f), u = (uu - 0.5f) * size, v = (vv - 0.5f) * size;
                        d[o] = x + u * c - v * sn; d[o + 1] = h + s.bumpAt(cx, cz) + lift; d[o + 2] = z + u * sn + v * c;
                        d[o + 3] = 0; d[o + 4] = 1; d[o + 5] = 0; d[o + 6] = uu; d[o + 7] = vv; d[o + 8] = d[o + 9] = d[o + 10] = 1f; d[o + 11] = 0;
                        o += Mesh.STRIDE;
                    }
                }
                continue;
            }
            if (o + 6 * Mesh.STRIDE > d.length) continue;
            for (int k = 0; k < 6; k++) {
                int di = k == 1 || k == 2 || k == 4 ? 1 : 0, dj = k == 2 || k == 4 || k == 5 ? 1 : 0;
                float uu = (i + di) / (float) n, vv = (j + dj) / (float) n, u = (uu - 0.5f) * size, v = (vv - 0.5f) * size;
                d[o] = x + u * c - v * sn; d[o + 1] = y[(i + di) * (n + 1) + j + dj]; d[o + 2] = z + u * sn + v * c;
                d[o + 3] = 0; d[o + 4] = 1; d[o + 5] = 0; d[o + 6] = uu; d[o + 7] = vv; d[o + 8] = d[o + 9] = d[o + 10] = 1f; d[o + 11] = 0;
                o += Mesh.STRIDE;
            }
        }
        mesh.live = o / Mesh.STRIDE;
        mesh.version++;
    }
}
