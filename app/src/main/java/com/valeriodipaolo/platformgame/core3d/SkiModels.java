package com.valeriodipaolo.platformgame.core3d;

/** Sci e bastoncini del robot nella discesa sugli sci. Origine tra i piedi, a terra; avanti è +z. */
final class SkiModels {
    private SkiModels() { }

    /** Due sci rossi con la fascia bianca, le punte curvate all'insù e gli attacchi grigi sotto gli scarponi. */
    static Mesh skis() {
        MeshBuilder b = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.12f, w = 0.095f, len = 1.5f, z0 = -0.62f;
            b.color(206, 32, 36);
            b.box(x, 0.016f, z0 + len / 2, w, 0.026f, len);
            b.color(245, 245, 245);
            b.box(x, 0.031f, z0 + len / 2, w * 0.3f, 0.006f, len * 0.92f);
            b.color(206, 32, 36);
            for (int k = 0; k < 5; k++) {                       // punta curva
                float t = (k + 1) / 5f, a = t * 1.0f;
                float zz = z0 + len + 0.045f * k + 0.02f, yy = 0.016f + 0.11f * t * t;
                tilted(b, x, yy, zz, w * (1f - 0.12f * t), 0.024f, 0.06f, a);
            }
            b.color(196, 30, 34);
            b.box(x, 0.03f, z0 - 0.04f, w, 0.03f, 0.08f);     // coda leggermente rialzata
            b.color(70, 74, 80);
            b.box(x, 0.06f, 0.0f, w * 0.85f, 0.05f, 0.34f);    // attacco
            b.color(40, 42, 46);
            b.box(x, 0.075f, 0.18f, w * 0.7f, 0.035f, 0.06f);
        }
        Mesh m = b.build(-1, false, true);
        m.spec = 0.6f;
        m.shine = 40f;
        return m;
    }

    /** Scatola di misure sx, sy, sz ruotata di a attorno all'asse x (il davanti sale per a > 0), centrata in (cx, cy, cz). */
    private static void tilted(MeshBuilder b, float cx, float cy, float cz, float sx, float sy, float sz, float a) {
        float c = (float) Math.cos(a), sn = (float) Math.sin(a);
        float[][] v = new float[8][];
        for (int i = 0; i < 8; i++) {
            float x = ((i & 1) == 0 ? -0.5f : 0.5f) * sx, y = ((i & 2) == 0 ? -0.5f : 0.5f) * sy, z = ((i & 4) == 0 ? -0.5f : 0.5f) * sz;
            v[i] = new float[] {cx + x, cy + y * c + z * sn, cz - y * sn + z * c};
        }
        int[][] f = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
        // facce: sotto, sopra, dietro, davanti, sinistra, destra (n ruotate come i vertici)
        float[][] nn = {{0, -c, sn}, {0, c, -sn}, {0, -sn, -c}, {0, sn, c}, {-1, 0, 0}, {1, 0, 0}};
        for (int k = 0; k < 6; k++) {
            float[] p0 = v[f[k][0]], p1 = v[f[k][1]], p2 = v[f[k][2]], p3 = v[f[k][3]];
            b.quad(p0[0], p0[1], p0[2], p1[0], p1[1], p1[2], p2[0], p2[1], p2[2], p3[0], p3[1], p3[2], nn[k][0], nn[k][1], nn[k][2], 0, 0, 1, 1);
        }
    }

    /** Bastoncini: dalla mano all'indietro fino alla neve, con la rotella vicino alla punta. */
    static Mesh poles() {
        MeshBuilder b = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) {
            float hx = s * 0.36f, hy = 0.5f, hz = 0.12f, tx = s * 0.44f, ty = -0.02f, tz = -0.55f;
            FoeModels.tube(b, hx, hy, hz, tx, ty, tz, 0.014f, 0.01f, 6, FoeModels.flat(FoeModels.rgb(200, 204, 210)));
            FoeModels.tube(b, hx, hy + 0.06f, hz + 0.03f, hx, hy - 0.06f, hz - 0.03f, 0.022f, 0.022f, 6, FoeModels.flat(FoeModels.rgb(30, 30, 34)));
            float u = 0.88f;
            b.color(30, 30, 34);
            b.ring(hx + (tx - hx) * u, hy + (ty - hy) * u, hz + (tz - hz) * u, 0.01f, 0.05f, 10);
        }
        Mesh m = b.build(-1, false, true);
        m.spec = 0.7f;
        m.shine = 50f;
        return m;
    }

    /** Paletto da pista con bandierina (colore dato al disegno: si moltiplica il bianco). */
    static Mesh pistePole() {
        MeshBuilder b = new MeshBuilder();
        b.color(250, 250, 250);
        b.cylinder(0, 0, 1.5f, 0, 0.035f, 0.03f, 8, true, false);
        b.box(0.18f * 0, 1.32f, 0.2f, 0.02f, 0.3f, 0.4f);
        Mesh m = b.build(-1, false, true);
        m.spec = 0.3f;
        return m;
    }
}
