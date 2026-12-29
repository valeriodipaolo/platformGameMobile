package com.valeriodipaolo.platformgame.core3d;

/** La foglia di ninfea (raggio 1, con lo spacco e il bordo rialzato) e il suo fiore. */
final class LilyModels {
    private LilyModels() {}

    static Mesh leaf() {
        MeshBuilder b = new MeshBuilder(); final int n = 40, rings = 6; final float cut = 0.20f;
        float[] rad = {0f, 0.3f, 0.6f, 0.86f, 0.97f, 1.0f}, up = {0.02f, 0.05f, 0.07f, 0.07f, 0.12f, 0.19f};
        for (int side = 0; side < 2; side++) for (int i = 0; i < n; i++) for (int k = 0; k + 1 < rings; k++) {
            float a0 = cut + (6.2832f - 2 * cut) * i / n, a1 = cut + (6.2832f - 2 * cut) * (i + 1) / n, d = side == 0 ? 0f : -0.045f;
            float[] p = at(a0, rad[k], up[k] + d), q = at(a1, rad[k], up[k] + d), r = at(a1, rad[k + 1], up[k + 1] + d), s = at(a0, rad[k + 1], up[k + 1] + d);
            float v0 = vein(a0), v1 = vein(a1), v = 0.5f * (v0 + v1), e = k >= 3 ? 0.30f : 0f, t = side == 0 ? 1f : 0.45f;
            b.colorf(t * (0.20f + 0.20f * v + e * 0.9f), t * (0.52f + 0.16f * v - e * 0.2f), t * (0.17f + 0.08f * v));
            if (side == 0) b.quad(p[0], p[1], p[2], s[0], s[1], s[2], r[0], r[1], r[2], q[0], q[1], q[2], 0, 1, 0, 0, 0, 1, 1); else b.quad(p[0], p[1], p[2], q[0], q[1], q[2], r[0], r[1], r[2], s[0], s[1], s[2], 0, -1, 0, 0, 0, 1, 1);
        }
        Mesh m = b.build(-1, false, true); m.spec = 0.55f; m.shine = 40f; return m;
    }
    private static float vein(float a) { float c = (float) Math.cos(a * 11f); return c > 0.82f ? 1f : 0f; }
    private static float[] at(float a, float r, float y) { return new float[] {r * (float) Math.cos(a), y + 0.012f * (float) Math.sin(a * 7f) * r, r * (float) Math.sin(a)}; }

    static Mesh flower() {
        MeshBuilder b = new MeshBuilder();
        for (int ring = 0; ring < 3; ring++) for (int i = 0; i < 9 - ring; i++) {
            float a = 6.2832f * i / (9 - ring) + ring * 0.4f, tilt = 0.35f + 0.42f * ring, len = 0.62f - 0.11f * ring, c = (float) Math.cos(a), s = (float) Math.sin(a), co = (float) Math.cos(tilt), si = (float) Math.sin(tilt), wd = 0.15f;
            float[] tip = {c * len * co, 0.08f + len * si, s * len * co}, mid = {c * len * 0.5f * co, 0.05f + len * 0.45f * si, s * len * 0.5f * co}; float px = -s * wd, pz = c * wd;
            for (int f = 0; f < 2; f++) {
                float g = f == 0 ? 1f : 0.86f, ny = f == 0 ? 1 : -1; b.colorf(1f * g, (0.66f + 0.10f * ring) * g, (0.80f + 0.06f * ring) * g);
                if (f == 0) b.quad(0, 0.06f, 0, mid[0] + px, mid[1], mid[2] + pz, tip[0], tip[1], tip[2], mid[0] - px, mid[1], mid[2] - pz, 0, ny, 0, 0, 0, 1, 1);
                else b.quad(0, 0.06f, 0, mid[0] - px, mid[1], mid[2] - pz, tip[0], tip[1], tip[2], mid[0] + px, mid[1], mid[2] + pz, 0, ny, 0, 0, 0, 1, 1);
            }
        }
        b.colorf(1f, 0.80f, 0.22f); b.ellipsoid(0, 0.14f, 0, 0.13f, 0.12f, 0.13f, 10, 7);
        Mesh m = b.build(-1, false, true); m.spec = 0.15f; m.shine = 14f; return m;
    }
}
