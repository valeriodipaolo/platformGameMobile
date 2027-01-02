package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/** Il fiore a molla della primavera: una grande ninfea vera, con le foglie sotto, tre giri di petali a coppa e gli stami in mezzo. */
final class Bloom {
    private Bloom() { }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    /**
     * Petalo (o foglia): una lama a punta lunga len e larga hw, che parte a r0 dal centro nella direzione an, sale di lift verso la punta ed è
     * incavata di cup; c0 alla radice, c1 in punta. Due facce.
     */
    private static void blade(MeshBuilder b, float an, float r0, float y0, float len, float hw, float lift, float cup, float[] c0, float[] c1, float vein) {
        final int L = 6, A = 4; float ca = (float) Math.cos(an), sa = (float) Math.sin(an);
        float[][][] P = new float[L + 1][A + 1][];
        for (int i = 0; i <= L; i++) for (int j = 0; j <= A; j++) {
            float t = i / (float) L, s = j * 2f / A - 1f, w = hw * (float) Math.pow(Math.sin(Math.PI * Math.min(0.995f, 0.10f + 0.90f * (float) Math.pow(t, 0.8f))), 0.72f), r = r0 + len * t * (1f - 0.12f * lift * t);
            float y = y0 + lift * len * t * t + cup * s * s * w - 0.05f * len * (float) Math.sin(Math.PI * t), x = s * w;
            P[i][j] = new float[] {ca * r - sa * x, y, sa * r + ca * x, t, s};
        }
        for (int f = 0; f < 2; f++) for (int i = 0; i < L; i++) for (int j = 0; j < A; j++) {
            float[][] q = {P[i][j], P[i][j + 1], P[i + 1][j + 1], P[i + 1][j]};
            for (int k : f == 0 ? new int[] {0, 1, 2, 0, 2, 3} : new int[] {0, 2, 1, 0, 3, 2}) {
                float[] v = q[k]; int ii = k >= 2 ? i + 1 : i, jj = k == 1 || k == 2 ? j + 1 : j;
                float[] a = P[Math.max(0, ii - 1)][jj], c = P[Math.min(L, ii + 1)][jj], d = P[ii][Math.max(0, jj - 1)], e = P[ii][Math.min(A, jj + 1)];
                float ux = c[0] - a[0], uy = c[1] - a[1], uz = c[2] - a[2], vx = e[0] - d[0], vy = e[1] - d[1], vz = e[2] - d[2];
                float nx = vy * uz - vz * uy, ny = vz * ux - vx * uz, nz = vx * uy - vy * ux, l = Math.max(1e-6f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)) * (ny < 0 ? -1f : 1f) * (f == 0 ? 1f : -1f);
                float m = sm(v[3]), g = (f == 0 ? 1f : 0.72f) * (0.70f + 0.30f * sm(v[3] * 3f)) * (1f - vein * Math.max(0f, 1f - Math.abs(v[4]) * 3f));
                b.colorf((c0[0] + (c1[0] - c0[0]) * m) * g, (c0[1] + (c1[1] - c0[1]) * m) * g, (c0[2] + (c1[2] - c0[2]) * m) * g);
                b.vert(v[0], v[1] - f * 0.004f, v[2], nx / l, Math.abs(ny / l), nz / l, v[4] * 0.5f + 0.5f, v[3] * 1.4f);
            }
        }
    }

    /** Foglie larghe a raggiera e il gambo grosso, che si schiaccia quando ci si salta sopra. */
    static Mesh leaves() {
        MeshBuilder b = new MeshBuilder(); float[] c0 = {0.16f, 0.27f, 0.10f}, c1 = {0.33f, 0.47f, 0.17f};
        b.colorf(0.22f, 0.34f, 0.13f); b.cylinder(0, 0, 0.18f, 0, 0.34f, 0.24f, 16, true, false);
        for (int i = 0; i < 8; i++) blade(b, i * 0.7854f + 0.2f, 0.12f, 0.15f, 0.62f + 0.06f * (i % 3), 0.27f, -0.10f, 0.15f, c0, c1, -0.35f);
        Mesh m = b.build(Img.FOE_PETAL, false, true); m.spec = 0.22f; m.shine = 24f; return m;
    }

    /** La corolla: petali rosa che schiariscono verso la radice, e al centro un cuscino di stami color zafferano. */
    static Mesh corolla() {
        MeshBuilder b = new MeshBuilder();
        for (int ring = 0; ring < 3; ring++) for (int i = 0, n = 10 - ring; i < n; i++) {
            float h = Scene3D.hash(i, ring, 991), k = 0.92f + 0.12f * h; float[] c0 = {0.94f * k, 0.72f * k, 0.70f * k}, c1 = {(0.86f - 0.05f * ring) * k, (0.36f - 0.05f * ring) * k, (0.52f - 0.04f * ring) * k};
            blade(b, 6.2832f * (i + 0.5f * ring + 0.15f * (h - 0.5f)) / n, 0.10f, 0.015f + 0.022f * ring, 0.60f - 0.13f * ring, 0.19f - 0.025f * ring, 0.16f + 0.20f * ring, 0.42f, c0, c1, 0.10f);
        }
        b.colorf(0.62f, 0.46f, 0.12f); b.ellipsoid(0, 0.045f, 0, 0.13f, 0.05f, 0.13f, 14, 8);
        for (int i = 0; i < 30; i++) {
            float a = i * 2.39996f, r = 0.165f * (float) Math.sqrt((i + 0.5f) / 30f), x = r * (float) Math.cos(a), z = r * (float) Math.sin(a), y = 0.125f - 1.6f * r * r;
            FoeModels.tube(b, x * 0.75f, 0.05f, z * 0.75f, x, y, z, 0.006f, 0.005f, 4, FoeModels.flat(new float[] {0.80f, 0.60f, 0.20f})); b.colorf(0.86f, 0.52f, 0.10f); b.ellipsoid(x, y + 0.008f, z, 0.012f, 0.016f, 0.012f, 5, 4);
        }
        Mesh m = b.build(Img.FOE_PETAL, false, true); m.spec = 0.10f; m.shine = 16f; return m;
    }
}
