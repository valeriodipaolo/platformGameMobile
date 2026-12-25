package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;
import java.util.Random;

/**
 * Gli abitanti dispettosi del paradiso: l'angioletto con l'arco d'oro, che tira boccioli di rosa (niente frecce: non è cattivo), e la campana
 * d'oro appesa a una nuvoletta, che dondola di traverso sul sentiero.
 *
 * Testa, braccia e gambe sono scolpite come una massa unica (somma morbida di volumi, poi rivestita di triangoli): guance, naso, palpebre e
 * pieghe della pelle si fondono senza giunture. Gli arti hanno due ossa e seguono le mani (tendere l'arco, scalciare in volo).
 */
final class Cherub {
    private static final float[] SKIN = {0.96f, 0.72f, 0.58f}, BLUSH = {0.95f, 0.47f, 0.41f}, LIPS = {0.82f, 0.34f, 0.33f};
    private static final float[] HAIR = {0.66f, 0.41f, 0.17f}, HAIR_HI = {0.98f, 0.76f, 0.42f}, CLOTH = {0.42f, 0.64f, 0.92f};

    private Mesh head, hair, eyes, torso, tunic, trim, upper, fore, thigh, shin, wing, bow, string, rose, bell, clapper, chain;
    private Mesh cloud;
    private final float[] a = new float[16], b = new float[16], c = new float[16], t = new float[16];

    // ------------------------------------------------------------------ scolpire

    /** Volume: distanza (circa) dalla superficie, negativa dentro. */
    abstract static class Clay { abstract float d(float x, float y, float z); }

    static float ball(float x, float y, float z, float cx, float cy, float cz, float r) { x -= cx; y -= cy; z -= cz; return (float) Math.sqrt(x * x + y * y + z * z) - r; }

    static float egg(float x, float y, float z, float cx, float cy, float cz, float rx, float ry, float rz) {
        x = (x - cx) / rx; y = (y - cy) / ry; z = (z - cz) / rz;
        float k = (float) Math.sqrt(x * x + y * y + z * z), g = (float) Math.sqrt(x * x / (rx * rx) + y * y / (ry * ry) + z * z / (rz * rz));
        return g < 1e-5f ? -Math.min(rx, Math.min(ry, rz)) : k * (k - 1f) / g;
    }

    /** Capsula che va da un raggio all'altro. */
    static float limb(float x, float y, float z, float x0, float y0, float z0, float x1, float y1, float z1, float r0, float r1) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, h = Math.max(0f, Math.min(1f, ((x - x0) * dx + (y - y0) * dy + (z - z0) * dz) / (dx * dx + dy * dy + dz * dz)));
        x -= x0 + dx * h; y -= y0 + dy * h; z -= z0 + dz * h;
        return (float) Math.sqrt(x * x + y * y + z * z) - (r0 + (r1 - r0) * h);
    }

    /** Unione morbida: le due masse si fondono entro k metri. */
    static float melt(float p, float q, float k) { float h = Math.max(0f, k - Math.abs(p - q)) / k; return Math.min(p, q) - h * h * k * 0.25f; }

    /** Scavo morbido di q dentro p. */
    static float carve(float p, float q, float k) { return -melt(-p, q, k); }

    /** Riveste il volume di triangoli: un vertice per ogni cella attraversata dalla superficie, a passo s. Il colore lo decide paint (t, a non usati). */
    static void sculpt(MeshBuilder m, Clay f, FoeModels.Paint paint, float x0, float y0, float z0, float x1, float y1, float z1, float s) {
        int nx = (int) Math.ceil((x1 - x0) / s) + 1, ny = (int) Math.ceil((y1 - y0) / s) + 1, nz = (int) Math.ceil((z1 - z0) / s) + 1, sy = nx, sz = nx * ny;
        float[] d = new float[sz * nz];
        for (int k = 0, q = 0; k < nz; k++) for (int j = 0; j < ny; j++) for (int i = 0; i < nx; i++) d[q++] = f.d(x0 + i * s, y0 + j * s, z0 + k * s);
        float[][] v = new float[d.length][];
        int[] co = {0, 1, sy, sy + 1, sz, sz + 1, sz + sy, sz + sy + 1};
        int[][] ed = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        float e = s * 0.5f;
        for (int k = 0; k < nz - 1; k++) for (int j = 0; j < ny - 1; j++) for (int i = 0; i < nx - 1; i++) {
            int o = i + j * sy + k * sz, in = 0;
            for (int q = 0; q < 8; q++) if (d[o + co[q]] < 0) in++;
            if (in == 0 || in == 8) continue;
            float vx = 0, vy = 0, vz = 0; int n = 0;
            for (int[] g : ed) {
                float p = d[o + co[g[0]]], r = d[o + co[g[1]]];
                if (p < 0 == r < 0) continue;
                float h = p / (p - r);
                vx += (g[0] & 1) + ((g[1] & 1) - (g[0] & 1)) * h; vy += (g[0] >> 1 & 1) + ((g[1] >> 1 & 1) - (g[0] >> 1 & 1)) * h; vz += (g[0] >> 2) + ((g[1] >> 2) - (g[0] >> 2)) * h; n++;
            }
            float x = x0 + (i + vx / n) * s, y = y0 + (j + vy / n) * s, z = z0 + (k + vz / n) * s;
            float gx = f.d(x + e, y, z) - f.d(x - e, y, z), gy = f.d(x, y + e, z) - f.d(x, y - e, z), gz = f.d(x, y, z + e) - f.d(x, y, z - e), l = (float) Math.sqrt(gx * gx + gy * gy + gz * gz) + 1e-9f;
            float[] w = {x, y, z, gx / l, gy / l, gz / l, 0, 0, 0}, col = new float[3];
            paint.col(0, 0, x, y, z, col);
            w[6] = col[0]; w[7] = col[1]; w[8] = col[2];
            v[o] = w;
        }
        int[] st = {1, sy, sz};
        for (int k = 1; k < nz - 1; k++) for (int j = 1; j < ny - 1; j++) for (int i = 1; i < nx - 1; i++) {
            int o = i + j * sy + k * sz;
            for (int ax = 0; ax < 3; ax++) {
                if (d[o] < 0 == d[o + st[ax]] < 0) continue;
                int p = st[(ax + 1) % 3], r = st[(ax + 2) % 3];
                float[][] q = {v[o], v[o - p], v[o - p - r], v[o - r]};
                if (q[0] == null || q[1] == null || q[2] == null || q[3] == null) continue;
                for (int h : new int[] {0, 1, 2, 0, 2, 3}) { float[] w = q[h]; m.colorf(w[6], w[7], w[8]); m.vert(w[0], w[1], w[2], w[3], w[4], w[5], 0.5f, 0.5f); }
            }
        }
    }

    private static float sm(float t) { return FoeModels.sm(t); }

    // ------------------------------------------------------------------ l'angioletto

    /** Dove cresce la chioma: tutto il cranio tranne il viso e la nuca bassa. */
    private static float scalp(float x, float y, float z) { return y - (z > 0 ? 0.055f + 0.30f * z : -0.055f) + 0.55f * Math.max(0f, Math.abs(x) - 0.10f) * (z > 0 ? 0f : 1f); }

    private void build() {
        final Clay face = new Clay() {
            @Override float d(float x, float y, float z) {
                float m = Math.abs(x);
                float q = egg(x, y, z, 0, 0.014f, -0.008f, 0.158f, 0.154f, 0.160f);
                q = melt(q, ball(m, y, z, 0.080f, -0.056f, 0.074f, 0.064f), 0.06f);                    // guance piene
                q = melt(q, ball(x, y, z, 0, -0.104f, 0.078f, 0.050f), 0.075f);                         // mento
                q = melt(q, egg(x, y, z, 0, 0.062f, 0.095f, 0.095f, 0.050f, 0.055f), 0.05f);           // fronte alta
                q = carve(q, egg(m, y, z, 0.056f, 0.004f, 0.172f, 0.038f, 0.027f, 0.027f), 0.022f);     // orbite
                q = melt(q, limb(x, y, z, 0, 0.012f, 0.142f, 0, -0.028f, 0.157f, 0.008f, 0.0145f), 0.018f); // nasino
                q = melt(q, ball(m, y, z, 0.013f, -0.032f, 0.151f, 0.0085f), 0.010f);
                q = melt(q, egg(x, y, z, 0, -0.066f, 0.1455f, 0.030f, 0.0075f, 0.0130f), 0.007f);       // labbra
                q = melt(q, egg(x, y, z, 0, -0.082f, 0.1425f, 0.024f, 0.0085f, 0.0130f), 0.008f);
                float cy = -0.0745f + 5.5f * x * x;                                                      // la bocca chiusa in un sorriso furbo
                if (m < 0.052f) q = carve(q, (float) Math.sqrt((y - cy) * (y - cy) * 1.4f + (z - 0.156f + 6.5f * x * x) * (z - 0.156f + 6.5f * x * x) * 0.16f) - 0.0032f, 0.006f);
                q = carve(q, ball(m, y, z, 0.053f, -0.060f, 0.146f, 0.0050f), 0.014f);                   // fossette
                float ear = egg(m, y, z, 0.160f, -0.015f, -0.012f, 0.016f, 0.036f, 0.026f);
                ear = carve(ear, egg(m, y, z, 0.176f, -0.012f, -0.004f, 0.010f, 0.022f, 0.014f), 0.008f);
                q = melt(q, ear, 0.016f);
                return melt(q, limb(x, y, z, 0, -0.09f, -0.02f, 0, -0.21f, -0.03f, 0.062f, 0.066f), 0.045f);  // collo
            }
        };
        FoeModels.Paint skin = new FoeModels.Paint() {
            @Override void col(float q, float an, float x, float y, float z, float[] o) {
                float m = Math.abs(x);
                o[0] = SKIN[0]; o[1] = SKIN[1]; o[2] = SKIN[2];
                float k = (float) Math.exp(-((m - 0.075f) * (m - 0.075f) + (y + 0.052f) * (y + 0.052f)) / 0.0011f) * sm((z - 0.04f) / 0.06f);
                FoeModels.mix(o, BLUSH, 0.62f * k, o);
                k = (float) Math.exp(-(x * x + (y + 0.030f) * (y + 0.030f)) / 0.00030f) * sm((z - 0.13f) / 0.02f); FoeModels.mix(o, BLUSH, 0.40f * k, o);
                k = sm((m - 0.156f) / 0.012f); FoeModels.mix(o, BLUSH, 0.45f * k, o);
                float lx = x / 0.034f, ly = (y + 0.0745f - 4.5f * x * x) / 0.0145f;
                k = sm((1.1f - lx * lx - ly * ly) * 2.2f) * sm((z - 0.12f) / 0.015f); FoeModels.mix(o, LIPS, 0.85f * k, o);
                k = sm((0.0040f - Math.abs(y + 0.0745f - 5.5f * x * x)) / 0.0030f) * sm((0.048f - m) / 0.01f) * sm((z - 0.11f) / 0.015f); FoeModels.mix(o, new float[] {0.42f, 0.13f, 0.13f}, 0.85f * k, o);
                k = sm(scalp(x, y, z) / 0.02f); FoeModels.mix(o, new float[] {HAIR[0] * 0.72f, HAIR[1] * 0.66f, HAIR[2] * 0.6f}, k, o);
            }
        };
        MeshBuilder m = new MeshBuilder();
        sculpt(m, face, skin, -0.20f, -0.23f, -0.20f, 0.20f, 0.20f, 0.20f, 0.0098f);
        head = fin(m, 0.10f, 16f);

        // riccioli: spirali appoggiate al cranio, una accanto all'altra
        m = new MeshBuilder();
        Random r = new Random(12);
        final int n = 200;
        for (int i = 0; i < n; i++) {
            float dy = 1f - 2f * (i + 0.5f) / n, an = i * 2.39996f, q = (float) Math.sqrt(1 - dy * dy), dx = q * (float) Math.cos(an), dz = q * (float) Math.sin(an);
            float px = 0.156f * dx, py = 0.012f + 0.164f * dy, pz = -0.008f + 0.164f * dz;
            if (scalp(px, py, pz) < 0.004f || py < -0.085f) continue;
            float R = 0.021f + 0.013f * r.nextFloat(), a0 = 6.283f * r.nextFloat(), sg = r.nextBoolean() ? 1 : -1, tone = r.nextFloat();
            // base del piano tangente
            float ux = -dz, uz = dx, ul = (float) Math.sqrt(ux * ux + uz * uz) + 1e-5f; ux /= ul; uz /= ul;
            float wx = dy * uz, wy = dz * ux - dx * uz, wz = -dy * ux;
            float[][] p = new float[13][]; float[] w = new float[13];
            for (int k = 0; k < 13; k++) {
                float u = k / 12f, an2 = a0 + sg * u * 10.2f, rr = R * (1f - 0.80f * u), h = 0.002f + 0.030f * u, ca = rr * (float) Math.cos(an2), sa = rr * (float) Math.sin(an2);
                p[k] = new float[] {px + dx * h + ux * ca + wx * sa, py + dy * h + wy * sa, pz + dz * h + uz * ca + wz * sa};
                w[k] = 0.0108f * (0.70f + 0.42f * (float) Math.sin(3.1416f * Math.min(1f, u * 1.15f + 0.1f)));
            }
            final float tn = 0.80f + 0.30f * tone;
            FoeModels.tube(m, p, w, 5, new FoeModels.Paint() { @Override void col(float q2, float an3, float x, float y, float z, float[] o) { FoeModels.mix(HAIR, HAIR_HI, 0.15f + 0.75f * (0.5f + 0.5f * (float) Math.sin(an3 * 2f + q2 * 5f)), o); float k = tn * (0.55f + 0.55f * q2); o[0] *= k; o[1] *= k; o[2] *= k; } });
        }
        hair = fin(m, 0.10f, 18f);

        // occhi grandi, palpebre e sopracciglia
        m = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) {
            float ex = s * 0.056f, ey = 0.004f, ez = 0.121f;
            m.colorf(0.97f, 0.96f, 0.95f); m.ellipsoid(ex, ey, ez, 0.031f, 0.031f, 0.031f, 18, 12);
            m.colorf(0.16f, 0.36f, 0.62f); m.ellipsoid(ex - s * 0.0015f, ey - 0.001f, ez + 0.0165f, 0.0190f, 0.0190f, 0.0160f, 18, 10);
            m.colorf(0.015f, 0.015f, 0.02f); m.ellipsoid(ex - s * 0.0015f, ey - 0.001f, ez + 0.0230f, 0.0105f, 0.0105f, 0.0110f, 14, 8);
            m.colorf(1.5f, 1.5f, 1.5f); m.ellipsoid(ex + 0.0045f, ey + 0.0058f, ez + 0.0312f, 0.0038f, 0.0038f, 0.0030f, 8, 6);
            FoeModels.Paint lid = FoeModels.flat(new float[] {SKIN[0] * 0.93f, SKIN[1] * 0.86f, SKIN[2] * 0.82f}), lash = FoeModels.flat(new float[] {0.42f, 0.25f, 0.12f}), brow = FoeModels.flat(new float[] {0.66f, 0.42f, 0.18f});
            float[][] up = new float[7][], dn = new float[7][], la = new float[7][], br = new float[7][];
            for (int k = 0; k < 7; k++) {
                float u = k / 3f - 1f, c2 = (float) Math.sqrt(Math.max(0f, 1f - 0.92f * u * u));
                up[k] = new float[] {ex + 0.0320f * u, ey + 0.0215f * c2 - 0.002f, ez + 0.0255f * c2 - 0.001f};
                la[k] = new float[] {ex + 0.0325f * u, ey + 0.0175f * c2 - 0.0015f, ez + 0.0300f * c2 - 0.001f};
                dn[k] = new float[] {ex + 0.0305f * u, ey - 0.0225f * c2, ez + 0.0225f * c2 - 0.001f};
                br[k] = new float[] {ex + 0.030f * u, ey + 0.047f + 0.010f * (float) Math.cos(u * 1.4f) + s * u * 0.008f, ez + 0.036f - 0.012f * u * u - (s * u > 0 ? 0.008f * u * s : 0)};
            }
            FoeModels.tube(m, up, new float[] {0.004f, 0.0075f, 0.0088f, 0.0090f, 0.0088f, 0.0075f, 0.004f}, 8, lid);
            FoeModels.tube(m, dn, new float[] {0.003f, 0.0050f, 0.0056f, 0.0058f, 0.0056f, 0.0050f, 0.003f}, 8, lid);
            FoeModels.tube(m, la, new float[] {0.001f, 0.0018f, 0.0022f, 0.0024f, 0.0022f, 0.0018f, 0.001f}, 6, lash);
            FoeModels.tube(m, br, new float[] {0.0015f, 0.0040f, 0.0052f, 0.0055f, 0.0048f, 0.0035f, 0.0012f}, 6, brow);
        }
        eyes = fin(m, 0.45f, 60f);

        // busto e spalle paffute
        FoeModels.Paint body = new FoeModels.Paint() { @Override void col(float q, float an, float x, float y, float z, float[] o) { o[0] = SKIN[0]; o[1] = SKIN[1]; o[2] = SKIN[2]; } };
        m = new MeshBuilder();
        sculpt(m, new Clay() {
            @Override float d(float x, float y, float z) {
                float q = egg(x, y, z, 0, 0.18f, 0, 0.125f, 0.15f, 0.10f);
                q = melt(q, limb(Math.abs(x), y, z, 0.03f, 0.285f, -0.01f, 0.115f, 0.265f, -0.005f, 0.055f, 0.055f), 0.05f);
                return melt(q, limb(x, y, z, 0, 0.26f, -0.01f, 0, 0.38f, -0.01f, 0.062f, 0.056f), 0.04f);
            }
        }, body, -0.20f, 0.0f, -0.14f, 0.20f, 0.42f, 0.14f, 0.018f);
        torso = fin(m, 0.10f, 16f);

        // la tunichetta: una stoffa celeste a pieghe, allacciata su una spalla, stretta in vita da un cordone d'oro
        m = new MeshBuilder();
        cloth(m);
        tunic = fin(m, 0.06f, 12f);
        m = new MeshBuilder();
        FoeModels.Paint au = FoeModels.flat(new float[] {1f, 0.74f, 0.28f});
        hoop(m, 0.135f, 0.135f, 0.110f, 0.0105f, 0f, au); hoop(m, 0.120f, 0.137f, 0.112f, 0.0105f, 0.4f, au);
        FoeModels.tube(m, new float[][] {{0.03f, 0.13f, 0.112f}, {0.045f, 0.07f, 0.135f}, {0.05f, 0.0f, 0.15f}}, new float[] {0.009f, 0.008f, 0.009f}, 6, au);
        FoeModels.tube(m, new float[][] {{0.03f, 0.13f, 0.112f}, {0.015f, 0.08f, 0.135f}, {0.018f, 0.03f, 0.148f}}, new float[] {0.009f, 0.008f, 0.009f}, 6, au);
        m.colorf(1f, 0.74f, 0.28f); m.ellipsoid(0.05f, -0.012f, 0.152f, 0.016f, 0.022f, 0.016f, 8, 6); m.ellipsoid(0.018f, 0.018f, 0.150f, 0.016f, 0.022f, 0.016f, 8, 6); m.ellipsoid(-0.102f, 0.318f, 0.035f, 0.024f, 0.024f, 0.013f, 12, 8);
        trim = fin(m, 0.8f, 40f);

        // arti: ossa lunghe 1 lungo +z (si scalano), carne in metri attorno
        m = new MeshBuilder();
        sculpt(m, new Clay() { @Override float d(float x, float y, float z) { return melt(limb(x, y, z, 0, 0, 0, 0, 0, 0.13f, 0.050f, 0.038f), ball(x, y, z, 0, 0.006f, 0.055f, 0.045f), 0.03f); } }, body, -0.07f, -0.07f, -0.07f, 0.07f, 0.07f, 0.19f, 0.016f);
        upper = fin(m, 0.10f, 16f);
        m = new MeshBuilder();
        sculpt(m, new Clay() {
            @Override float d(float x, float y, float z) {
                float q = melt(limb(x, y, z, 0, 0, 0, 0, 0, 0.115f, 0.038f, 0.025f), ball(x, y, z, 0, 0.003f, 0.040f, 0.040f), 0.025f);
                q = melt(q, egg(x, y, z, 0, 0, 0.150f, 0.026f, 0.030f, 0.028f), 0.012f);                          // manina chiusa
                for (int k = 0; k < 4; k++) q = melt(q, limb(x, y, z, 0.012f, 0.021f - 0.014f * k, 0.170f, 0.026f, 0.019f - 0.013f * k, 0.150f, 0.0085f, 0.0080f), 0.004f);
                return melt(q, limb(x, y, z, -0.012f, 0.022f, 0.145f, 0.010f, 0.036f, 0.166f, 0.010f, 0.0085f), 0.006f);
            }
        }, body, -0.06f, -0.06f, -0.055f, 0.06f, 0.06f, 0.20f, 0.0105f);
        fore = fin(m, 0.10f, 16f);
        m = new MeshBuilder();
        sculpt(m, new Clay() { @Override float d(float x, float y, float z) { return melt(limb(x, y, z, 0, 0, 0, 0, 0, 0.15f, 0.068f, 0.048f), ball(x, y, z, 0, 0.008f, 0.06f, 0.066f), 0.03f); } }, body, -0.10f, -0.10f, -0.10f, 0.10f, 0.10f, 0.23f, 0.019f);
        thigh = fin(m, 0.10f, 16f);
        m = new MeshBuilder();
        sculpt(m, new Clay() {
            @Override float d(float x, float y, float z) {
                float q = melt(limb(x, y, z, 0, 0, 0, 0, 0, 0.145f, 0.047f, 0.029f), ball(x, y, z, 0, -0.012f, 0.045f, 0.046f), 0.03f);
                q = melt(q, limb(x, y, z, 0, -0.006f, 0.165f, 0, 0.070f, 0.176f, 0.030f, 0.024f), 0.022f);               // piedino
                for (int k = 0; k < 5; k++) q = melt(q, ball(x, y, z, -0.020f + 0.010f * k, 0.092f - 0.0028f * k * k * 0.35f, 0.172f, k == 0 ? 0.0110f : 0.0082f), 0.005f);
                return q;
            }
        }, body, -0.075f, -0.075f, -0.065f, 0.075f, 0.12f, 0.225f, 0.0125f);
        shin = fin(m, 0.10f, 16f);

        // un'ala, tesa lungo +x e aperta verso l'alto: tre ordini di penne bianche, le lunghe appena dorate in punta
        m = new MeshBuilder();
        float[] w0 = {1.0f, 0.985f, 0.96f}, w1 = {1.0f, 0.93f, 0.80f};
        FoeModels.loft(m, new float[][] {{-0.02f, 0, 0}, {0.08f, 0.045f, 0}, {0.19f, 0.090f, 0}, {0.30f, 0.085f, 0}}, new float[] {0.030f, 0.030f, 0.024f, 0.010f}, new float[] {0.026f, 0.026f, 0.020f, 0.008f}, 0, 0, 1, 10, 1f, FoeModels.flat(w0), 1f, 1f);
        for (int row = 0; row < 3; row++) {
            int c2 = row == 0 ? 13 : 12;
            for (int k = 0; k < c2; k++) {
                float u = k / (c2 - 1f), x = 0.01f + 0.29f * u, y = (0.045f * sm(u * 3f) + 0.045f * sm(u * 1.6f)) * (1f - 0.1f * u), ang = -1.75f + 1.70f * u * u + 0.35f * u, len = (row == 0 ? 0.20f + 0.20f * sm(u * 1.2f) : row == 1 ? 0.14f + 0.08f * u : 0.075f + 0.03f * u);
                plume(m, x, y, 0.010f * row - 0.0016f * k, ang, len, row == 0 ? 0.030f : 0.027f, row == 0 ? w1 : w0);
            }
        }
        wing = fin(m, 0.05f, 12f);

        bow = bowMesh(); string = stringMesh(); rose = roseMesh();
    }

    private static Mesh fin(MeshBuilder m, float spec, float shine) { Mesh q = m.build(-1, false, true); q.spec = spec; q.shine = shine; return q; }

    /** Penna nel piano xy (l'ala in piedi), con la faccia verso +z. */
    private static void plume(MeshBuilder m, float x0, float y0, float z0, float ang, float len, float wd, float[] tip) {
        final int n = 9;
        float dx = (float) Math.cos(ang), dy = (float) Math.sin(ang), px = -dy, py = dx;
        for (int i = 0; i < n; i++) for (int s = -1; s <= 1; s += 2) for (int h : new int[] {0, 1, 2, 0, 2, 3}) {
            int k = i + (h == 2 || h == 3 ? 1 : 0); boolean e = h == 1 || h == 2;
            float u = 1f - (1f - k / (float) n) * (1f - k / (float) n), w = wd * (0.5f + 0.5f * sm(u * 3f)) * (u > 0.75f ? (float) Math.sqrt(Math.max(0f, 1f - (u - 0.75f) * (u - 0.75f) / 0.0625f)) : 1f), g = (e ? 0.86f : 1.0f) * (0.90f + 0.10f * u);
            float bend = -0.10f * u * u * len;
            m.colorf(g * (1 + (tip[0] - 1) * u), g * (0.985f + (tip[1] - 0.985f) * u), g * (0.97f + (tip[2] - 0.97f) * u));
            m.vert(x0 + dx * len * u + (e ? s * px * w : 0), y0 + dy * len * u + (e ? s * py * w : 0), z0 + bend + (e ? -0.004f : 0.004f), e ? s * px * 0.4f : 0, e ? s * py * 0.4f : 0, 0.92f, 0.5f, 0.5f);
        }
    }

    /** Un punto della tunica: v da 0 (petto) a 1 (orlo), an attorno al corpo (1,57 = davanti). */
    private static void tuck(float v, float an, float[] o) {
        float ca = (float) Math.cos(an), sa = (float) Math.sin(an);
        float strap = sm((0.35f - v) / 0.35f) * sm((-ca - 0.15f) / 0.5f);                                       // sale sulla spalla destra
        float y = 0.265f + 0.055f * strap - 0.345f * v, waist = (float) Math.exp(-(y - 0.128f) * (y - 0.128f) / 0.0011f), skirt = sm((0.13f - y) / 0.16f);
        float fold = (float) Math.sin(an * 11f + 1.2f * (float) Math.sin(an * 3f)) * (0.004f + 0.017f * skirt) + (float) Math.sin(an * 5f + 2f) * 0.012f * skirt;
        float rx = 0.139f + 0.004f * (1f - v) - 0.010f * waist + 0.075f * skirt - 0.012f * strap + fold, rz = 0.114f - 0.008f * waist + 0.075f * skirt + fold;
        if (y > 0.25f) { float q = (y - 0.25f) / 0.07f; rx -= 0.028f * q; rz -= 0.030f * q; }
        o[0] = rx * ca; o[1] = y + 0.010f * skirt * (float) Math.sin(an * 5f + 0.6f); o[2] = rz * sa; o[3] = fold;
    }

    private static void cloth(MeshBuilder m) {
        final int nv = 14, na = 72;
        float[] p = new float[4], q = new float[4], r = new float[4];
        for (int i = 0; i < nv; i++) for (int j = 0; j < na; j++) for (int h : new int[] {0, 1, 2, 0, 2, 3}) {
            float v = (i + (h == 2 || h == 3 ? 1 : 0)) / (float) nv, an = (j + (h == 1 || h == 2 ? 1 : 0)) * 6.28319f / na;
            tuck(v, an, p); tuck(v + 0.02f, an, q); tuck(v, an + 0.03f, r);
            float ax = q[0] - p[0], ay = q[1] - p[1], az = q[2] - p[2], bx = r[0] - p[0], by = r[1] - p[1], bz = r[2] - p[2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-9f;
            if (nx * p[0] + nz * p[2] < 0) l = -l;
            float g = 0.92f + 9f * p[3], hem = sm((v - 0.955f) / 0.02f) + sm((0.05f - v) / 0.02f);
            m.colorf(blend(CLOTH[0] * g, 1f, hem), blend(CLOTH[1] * g, 0.76f, hem), blend(CLOTH[2] * g, 0.32f, hem));
            m.vert(p[0], p[1], p[2], nx / l, ny / l, nz / l, 0.5f, 0.5f);
        }
    }

    private static float blend(float p, float q, float k) { return p + (q - p) * Math.min(1f, k); }

    private static void hoop(MeshBuilder m, float y, float rx, float rz, float t, float ph, FoeModels.Paint p) {
        final int n = 26;
        for (int i = 0; i < n; i++) { float q = i * 6.28319f / n, w = q + 6.28319f / n; FoeModels.tube(m, rx * (float) Math.cos(q), y + 0.004f * (float) Math.sin(3 * q + ph), rz * (float) Math.sin(q), rx * (float) Math.cos(w), y + 0.004f * (float) Math.sin(3 * w + ph), rz * (float) Math.sin(w), t, t, 6, p); }
    }

    // ------------------------------------------------------------------ arco e boccioli

    /** Punte dell'arco rispetto all'impugnatura: (0, ±TIP_Y, TIP_Z), con la freccia ideale lungo +z. */
    private static final float TIP_Y = 0.30f, TIP_Z = -0.115f;

    private static Mesh bowMesh() {
        MeshBuilder m = new MeshBuilder();
        FoeModels.Paint au = new FoeModels.Paint() { @Override void col(float q, float an, float x, float y, float z, float[] o) { float k = Math.abs(y) < 0.045f ? 0.62f + 0.3f * (float) Math.sin(y * 420f) : 1f; o[0] = 1f * k; o[1] = 0.74f * k; o[2] = 0.27f * k; } };
        for (int s = -1; s <= 1; s += 2) {
float[][] k = {{0, 0, 0.017f}, {0.05f, 0.004f, 0.016f}, {0.11f, 0.022f, 0.0155f}, {0.18f, 0.005f, 0.014f}, {0.24f, -0.055f, 0.012f}, {0.285f, -0.108f, 0.010f}, {0.318f, -0.112f, 0.009f}, {0.332f, -0.090f, 0.007f}, {0.318f, -0.080f, 0.004f}};
            float[][] p = new float[33][]; float[] w = new float[33];
            for (int i = 0; i < 33; i++) {                                              // curva morbida per i punti (Catmull-Rom)
                int q = Math.min(7, i / 4); float u = i / 4f - q; float[] o = new float[3];
                for (int c2 = 0; c2 < 3; c2++) { float p0 = k[Math.max(0, q - 1)][c2], p1 = k[q][c2], p2 = k[q + 1][c2], p3 = k[Math.min(8, q + 2)][c2]; o[c2] = 0.5f * (2 * p1 + (p2 - p0) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u * u + (3 * p1 - p0 - 3 * p2 + p3) * u * u * u); }
                p[i] = new float[] {0, s * o[0], o[1]}; w[i] = o[2];
            }
            FoeModels.tube(m, p, w, 10, au);
        }
        Mesh q = m.build(-1, false, true); q.spec = 0.9f; q.shine = 45f; return q;
    }

    private static Mesh stringMesh() { MeshBuilder m = new MeshBuilder(); FoeModels.tube(m, 0, 0, 0, 0, 0, 1f, 0.0038f, 0.0038f, 5, FoeModels.flat(new float[] {0.98f, 0.95f, 0.86f})); return fin(m, 0.2f, 20f); }

    /** Bocciolo di rosa di raggio 1 che si apre verso +z: tre giri di petali e i sepali verdi. */
    private static Mesh roseMesh() {
        MeshBuilder m = new MeshBuilder();
        float[] deep = {0.72f, 0.05f, 0.22f}, pink = {0.98f, 0.30f, 0.48f}, edge = {1.0f, 0.62f, 0.72f};
        float[] o = new float[3];
        for (int ring = 0; ring < 4; ring++) {
            int n = ring == 0 ? 5 : ring == 1 ? 5 : ring == 2 ? 4 : 3;
            float R = 1f - 0.24f * ring, hi = 0.80f + 0.10f * ring, curl = ring == 0 ? 0.42f : ring == 1 ? 0.24f : 0.08f;
            for (int i = 0; i < n; i++) {
                float a0 = 6.2832f * i / n + ring * 0.7f, half = 3.1416f / n * 1.45f;
                final int U = 6, V = 6;
                for (int j = 0; j < U; j++) for (int k = 0; k < V; k++) for (int h : new int[] {0, 1, 2, 0, 2, 3}) {
                    float u = (j + (h == 1 || h == 2 ? 1 : 0)) * 2f / U - 1f, v = (k + (h == 2 || h == 3 ? 1 : 0)) / (float) V;
                    float an = a0 + u * half * (0.55f + 0.45f * sm(v * 2.2f)), rr = R * (float) Math.sin(0.35f + 1.35f * v) * (1f - 0.05f * u * u) + curl * R * sm((v - 0.62f) / 0.38f) * (1f - 0.3f * u * u) + 0.05f * u, z = -0.72f + (hi + 0.78f) * v * (1f - 0.16f * u * u * v) - curl * 0.35f * sm((v - 0.8f) / 0.2f);
                    FoeModels.mix(deep, pink, sm(v * 1.3f) * (1f - 0.18f * ring), o); FoeModels.mix(o, edge, 0.75f * sm((v - 0.70f) / 0.30f), o);
                    float g = 0.82f + 0.18f * (1f - u * u);
                    m.colorf(o[0] * g, o[1] * g, o[2] * g);
                    float ca = (float) Math.cos(an), sa = (float) Math.sin(an), nz = -0.45f + 0.9f * v;
                    m.vert(rr * ca, rr * sa, z, ca * 0.85f, sa * 0.85f, nz, 0.5f, 0.5f);
                }
            }
        }
        for (int i = 0; i < 5; i++) {
            float an = 6.2832f * i / 5f + 0.4f, ca = (float) Math.cos(an), sa = (float) Math.sin(an);
            FoeModels.loft(m, new float[][] {{0.10f * ca, 0.10f * sa, -0.88f}, {0.62f * ca, 0.62f * sa, -0.70f}, {1.02f * ca, 1.02f * sa, -0.30f}, {1.22f * ca, 1.22f * sa, 0.10f}}, new float[] {0.10f, 0.20f, 0.13f, 0.01f}, new float[] {0.05f, 0.05f, 0.04f, 0.01f}, ca, sa, 0, 8, 1f, FoeModels.flat(new float[] {0.36f, 0.58f, 0.24f}), 0, 0);
        }
        m.colorf(0.34f, 0.54f, 0.22f); m.ellipsoid(0, 0, -0.84f, 0.26f, 0.26f, 0.20f, 10, 8);
        return fin(m, 0.14f, 18f);
    }

    // ------------------------------------------------------------------ disegno

    /** Osso da p a q (coordinate del corpo) lungo +z della mesh; up = verso della faccia superiore (+y). */
    private void bone(Gfx3D g, Mesh q, float[] p, float[] e, float ux, float uy, float uz, float len, float glow) {
        float zx = e[0] - p[0], zy = e[1] - p[1], zz = e[2] - p[2], l = (float) Math.sqrt(zx * zx + zy * zy + zz * zz) + 1e-6f;
        float sc = len < 0f ? 1f : len == 0f ? l : l / len;            // len: lunghezza della mesh (0 = lunga 1, negativa = non si scala)
        zx /= l; zy /= l; zz /= l;
        float xx = uy * zz - uz * zy, xy = uz * zx - ux * zz, xz = ux * zy - uy * zx, xl = (float) Math.sqrt(xx * xx + xy * xy + xz * xz) + 1e-6f;
        xx /= xl; xy /= xl; xz /= xl;
        float yx = zy * xz - zz * xy, yy = zz * xx - zx * xz, yz = zx * xy - zy * xx;
        t[0] = xx; t[1] = xy; t[2] = xz; t[3] = 0; t[4] = yx; t[5] = yy; t[6] = yz; t[7] = 0; t[8] = zx * sc; t[9] = zy * sc; t[10] = zz * sc; t[11] = 0; t[12] = p[0]; t[13] = p[1]; t[14] = p[2]; t[15] = 1;
        Mat4.mul(c, a, t);
        g.draw(q, c, 1, 1, 1, 1, glow);
    }

    private final float[] mid = new float[3];

    /** Snodo di un arto a due ossa lunghe l0 e l1 tra p e q, piegato verso (bx, by, bz). */
    private void joint(float[] p, float[] q, float l0, float l1, float bx, float by, float bz) {
        float dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2], d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-6f;
        dx /= d; dy /= d; dz /= d;
        d = Math.min(d, (l0 + l1) * 0.999f);
        float x = (d * d + l0 * l0 - l1 * l1) / (2 * d), h = (float) Math.sqrt(Math.max(0f, l0 * l0 - x * x)), k = bx * dx + by * dy + bz * dz;
        bx -= k * dx; by -= k * dy; bz -= k * dz;
        k = (float) Math.sqrt(bx * bx + by * by + bz * bz) + 1e-6f;
        mid[0] = p[0] + dx * x + bx / k * h; mid[1] = p[1] + dy * x + by / k * h; mid[2] = p[2] + dz * x + bz / k * h;
    }

    private static float lerp(float p, float q, float k) { return p + (q - p) * k; }

    /** Quanto è tesa la corda: 0 a riposo, 1 al massimo (poi scocca). */
    private static float draw(Enemy3 e) { return e.mode == 1 ? sm(e.t / (World3D.AIM * 0.8f)) : e.mode == 0 ? 1f - sm(e.t / 0.12f) : 0f; }

    /** m = piedi dell'angioletto, già girato verso il robot (+z). */
    void angel(Gfx3D g, float[] m, Enemy3 e) {
        if (head == null) build();
        float s = e.anim, aim = e.mode == 1 ? sm(e.t / 0.3f) : e.mode == 0 ? 1f - sm((e.t - 0.35f) / 0.4f) : 0f, pull = draw(e), laugh = e.mode == 2 ? 1f : 0f;
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.scale(a, 1.28f, 1.28f, 1.28f);
        Mat4.translate(a, 0, 0.33f, 0);
        Mat4.rotateZ(a, 0.07f * (float) Math.sin(s * 1.7f) + e.bank);
        Mat4.rotateX(a, 0.10f - 0.12f * aim + 0.14f * laugh * (float) Math.sin(s * 15f) + e.pitch);
        g.draw(torso, a, 1, 1, 1, 1, 0.04f); g.draw(tunic, a, 1, 1, 1, 1, 0.03f); g.draw(trim, a, 1, 1, 1, 1, 0.08f);
        // testa
        System.arraycopy(a, 0, b, 0, 16);
        Mat4.translate(b, 0, 0.50f, 0.012f);
        Mat4.rotateZ(b, 0.10f * (float) Math.sin(s * 0.9f) * (1 - aim) - 0.10f * aim); Mat4.rotateX(b, 0.05f * (float) Math.sin(s * 1.3f) + 0.22f * laugh * (float) Math.sin(s * 15f + 1f));
        Mat4.scale(b, 1.10f, 1.10f, 1.10f);
        g.draw(head, b, 1, 1, 1, 1, 0.06f); g.draw(hair, b, 1, 1, 1, 1, 0.05f); g.draw(eyes, b, 1, 1, 1, 1, 0.10f);
        // ali: battono fitte, più larghe quando si sposta
        float fl = (float) Math.sin(s * 17f);
        for (int q = -1; q <= 1; q += 2) {
            System.arraycopy(a, 0, b, 0, 16);
            Mat4.translate(b, q * 0.045f, 0.20f, -0.100f);
            if (q < 0) Mat4.scale(b, -1, 1, 1);
            Mat4.rotateY(b, 0.42f + 0.46f * fl); Mat4.rotateZ(b, 0.34f + 0.10f * (float) Math.sin(s * 17f - 0.8f));
            Mat4.scale(b, 1.30f, 1.30f, 1.30f);
            g.draw(wing, b, 1, 1, 1, 1, 0.10f);
        }
        // gambette che scalciano
        for (int q = -1; q <= 1; q += 2) {
            float k = (float) Math.sin(s * 3.4f + (q > 0 ? 0 : 2.4f));
            float[] hip = {q * 0.062f, 0.035f, 0.01f}, foot = {q * 0.085f, -0.225f + 0.03f * k, -0.035f + 0.085f * k};
            joint(hip, foot, 0.150f, 0.150f, q * 0.15f, 0, 1);
            float[] kn = {mid[0], mid[1], mid[2]};
            bone(g, thigh, hip, kn, 0, 0.3f, 1, 0.150f, 0.04f); bone(g, shin, kn, foot, 0, 0.35f, 1, 0.150f, 0.04f);
        }
        // braccia: la sinistra tiene l'arco davanti a sé, la destra tende la corda verso la guancia
        float[] grip = {lerp(0.215f, 0.110f, aim), lerp(0.10f, 0.215f, aim), lerp(0.150f, 0.250f, aim)}, nock = {lerp(grip[0], -0.010f, pull), grip[1] + 0.015f * pull, grip[2] + TIP_Z - 0.115f * pull};
        float[] sl = {0.128f, 0.255f, 0.0f}, sr = {-0.128f, 0.255f, 0.0f}, rest = {-0.20f, 0.11f + 0.02f * (float) Math.sin(s * 3f), 0.10f}, right = new float[3];
        if (laugh > 0) { rest[0] = -0.045f; rest[1] = 0.335f; rest[2] = 0.215f; }                                 // la manina davanti alla bocca: ride
        for (int q = 0; q < 3; q++) right[q] = lerp(rest[q], nock[q] + (q == 0 ? -0.02f : q == 2 ? -0.02f : 0f), aim);
        float[] wr = {grip[0] * 0.90f + sl[0] * 0.10f, grip[1] * 0.90f + sl[1] * 0.10f, grip[2] * 0.90f + sl[2] * 0.10f};
        joint(sl, wr, 0.130f, 0.128f, 1, -0.7f, 0); float[] el = {mid[0], mid[1], mid[2]};
        bone(g, upper, sl, el, 0, 1, 0.2f, 0.130f, 0.04f); bone(g, fore, el, wr, 0, 1, 0.2f, 0.150f, 0.04f);
        joint(sr, right, 0.130f, 0.140f, -1, -0.35f, -0.4f); el = new float[] {mid[0], mid[1], mid[2]};
        bone(g, upper, sr, el, 0, 1, 0.2f, 0.130f, 0.04f); bone(g, fore, el, right, 0, 1, 0.2f, 0.155f, 0.04f);
        // arco, corda, bocciolo incoccato
        float[] dir = {grip[0] + (grip[0] - nock[0]) * aim, grip[1] - 0.0f, grip[2] + 0.2f};
        float roll = 1.05f - 0.30f * aim;
        bone(g, bow, grip, dir, (float) Math.sin(roll), (float) Math.cos(roll), 0, -1f, 0.12f);
        float tx = (float) Math.sin(roll) * TIP_Y, ty = (float) Math.cos(roll) * TIP_Y;
        float[] t0 = {grip[0] + tx, grip[1] + ty, grip[2] + TIP_Z}, t1 = {grip[0] - tx, grip[1] - ty, grip[2] + TIP_Z};
        bone(g, string, t0, nock, 1, 0, 0, 0f, 0.2f); bone(g, string, nock, t1, 1, 0, 0, 0f, 0.2f);
        if (e.mode == 1 || e.mode == 0 && e.t > 0.9f) {
            Mat4.mul(b, a, IDENT);
            float k = e.mode == 1 ? 1f : sm((e.t - 0.9f) / 0.3f);
            Mat4.translate(b, nock[0] + (grip[0] - nock[0]) * 0.55f, nock[1], nock[2] + 0.075f + 0.03f * aim);
            Mat4.scale(b, 0.062f * k, 0.062f * k, 0.062f * k);
            g.draw(rose, b, 1, 1, 1, 1, 0.12f);
        }
    }

    private static final float[] IDENT = Mat4.identity();

    /** Il bocciolo in volo: gira su se stesso (la scia di petali la fa SkyFx). */
    void shot(Gfx3D g, float[] s, float time) {
        if (rose == null) rose = roseMesh();
        float l = (float) Math.sqrt(s[3] * s[3] + s[5] * s[5]) + 1e-5f;
        Mat4.setIdentity(b); Mat4.translate(b, s[0], s[1], s[2]);
        Mat4.rotateY(b, (float) Math.atan2(s[3], s[5])); Mat4.rotateX(b, -(float) Math.atan2(s[4], l)); Mat4.rotateZ(b, time * 7f);
        Mat4.scale(b, 0.21f, 0.21f, 0.21f);
        g.draw(rose, b, 1, 1, 1, 1, 0.16f);
    }

    // ------------------------------------------------------------------ campana

    /** Profilo tornito: {raggio, y}. */
    private static void lathe(MeshBuilder m, float[][] p, int n) {
        for (int i = 0; i + 1 < p.length; i++) {
            float dr = p[i + 1][0] - p[i][0], dy = p[i + 1][1] - p[i][1], l = (float) Math.sqrt(dr * dr + dy * dy) + 1e-6f, nr = dy / l, ny = -dr / l;
            for (int j = 0; j < n; j++) for (int h : new int[] {0, 1, 2, 0, 2, 3}) {
                float[] q = p[i + (h == 2 || h == 3 ? 1 : 0)];
                float an = (j + (h == 1 || h == 2 ? 1 : 0)) * 6.28319f / n, ca = (float) Math.cos(an), sa = (float) Math.sin(an);
                m.vert(q[0] * ca, q[1], q[0] * sa, nr * ca, ny, nr * sa, an / 6.28319f * 3f, q[1] * 1.5f);
            }
        }
    }

    /** Campana alta World3D.BELL_H con la bocca a y = 0; il battaglio è a parte. */
    private void buildBell() {
        MeshBuilder m = new MeshBuilder();
        final float H = World3D.BELL_H, R = World3D.BELL_R;
        java.util.ArrayList<float[]> p = new java.util.ArrayList<float[]>();
        for (int i = 0; i <= 44; i++) {                                              // fuori: labbro svasato, fianco incavato, spalla tonda; fasce in rilievo
            float v = i / 44f, r = v < 0.80f ? R * (0.60f + 0.40f * (float) Math.pow(1f - v / 0.80f, 2.1)) : R * 0.60f * (float) Math.sqrt(Math.max(0f, 1f - (v - 0.80f) * (v - 0.80f) / 0.0405f));
            for (float q : new float[] {0.07f, 0.13f, 0.50f, 0.74f}) r += 0.020f * (float) Math.exp(-(v - q) * (v - q) / 0.00016f);
            p.add(new float[] {Math.max(0.03f, r), v * H});
        }
        m.colorf(1f, 0.96f, 0.88f); lathe(m, p.toArray(new float[0][]), 48);
        p.clear();
        for (int i = 0; i <= 16; i++) { float v = i / 16f; p.add(new float[] {i == 16 ? R : R * (0.52f + 0.42f * (float) Math.pow(v, 2.1)), H * 0.80f * (1f - v)}); }     // dentro: più scura
        m.colorf(0.52f, 0.42f, 0.30f); lathe(m, p.toArray(new float[0][]), 40);
        m.colorf(1f, 0.96f, 0.88f);
        for (int i = 0; i < 12; i++) { float an = i * 0.5236f, v = 0.31f, r = R * (0.60f + 0.40f * (float) Math.pow(1f - v / 0.80f, 2.1)) + 0.012f, ca = (float) Math.cos(an), sa = (float) Math.sin(an);     // un giro di stelline in rilievo
            m.ellipsoid(r * ca, v * H, r * sa, 0.030f, 0.055f, 0.030f, 8, 6); m.ellipsoid(r * ca - 0.0f * sa, v * H, r * sa, 0.05f, 0.02f, 0.05f, 8, 6); }
        FoeModels.Paint au = FoeModels.flat(new float[] {1f, 0.95f, 0.85f});
        for (int i = 0; i < 14; i++) { float q = i * 0.44880f, w = q + 0.44880f; FoeModels.tube(m, 0.10f * (float) Math.cos(q), H + 0.09f + 0.10f * (float) Math.sin(q), 0, 0.10f * (float) Math.cos(w), H + 0.09f + 0.10f * (float) Math.sin(w), 0, 0.030f, 0.030f, 8, au); }
        bell = m.build(Img.R3E_GOLD, false, true); bell.spec = 0.95f; bell.shine = 42f;

        m = new MeshBuilder();
        m.colorf(0.92f, 0.84f, 0.72f);
        FoeModels.tube(m, 0, 0, 0, 0, -H * 0.74f, 0, 0.022f, 0.026f, 8, FoeModels.flat(new float[] {0.9f, 0.82f, 0.7f})); m.ellipsoid(0, -H * 0.80f, 0, 0.105f, 0.12f, 0.105f, 16, 12);
        clapper = m.build(Img.R3E_GOLD, false, true); clapper.spec = 0.9f; clapper.shine = 36f;

        m = new MeshBuilder();                                                       // un metro di catena d'oro, maglie alternate
        for (int k = 0; k < 8; k++) for (int i = 0; i < 12; i++) {
            float q = i * 0.5236f, w = q + 0.5236f, y = (k + 0.5f) / 8f, x0 = 0.038f * (float) Math.cos(q), x1 = 0.038f * (float) Math.cos(w), y0 = y + 0.080f * (float) Math.sin(q), y1 = y + 0.080f * (float) Math.sin(w);
            if (k % 2 == 0) FoeModels.tube(m, x0, y0, 0, x1, y1, 0, 0.013f, 0.013f, 5, au); else FoeModels.tube(m, 0, y0, x0, 0, y1, x1, 0.013f, 0.013f, 5, au);
        }
        chain = m.build(Img.R3E_GOLD, false, true); chain.spec = 0.95f; chain.shine = 42f;
        cloud = Eden.puff(48);
    }

    /** Quanto la nuvoletta sta sopra il perno. */
    private static final float CLOUD_UP = 3.8f;

    /** La nuvoletta, la catena e la campana che dondola. dx, dy = scarto della curva del mondo. */
    void bell(Gfx3D g, World3D w, Enemy3 e, float bump) {
        if (bell == null) buildBell();
        // resta sempre intera, anche superata: la nuvoletta sta più in alto della telecamera, così passandoci sotto non copre mai il robot
        float an = World3D.bellAngle(e, 0f), L = World3D.BELL_L, ch = L - World3D.BELL_H - 0.12f, cx = ch * (float) Math.sin(an), cy = -ch * (float) Math.cos(an), up = CLOUD_UP - cy, len = (float) Math.sqrt(cx * cx + up * up);
        Mat4.setIdentity(a);
        Mat4.translate(a, e.x0, e.y0 + bump, e.z0);
        System.arraycopy(a, 0, b, 0, 16);
        Mat4.translate(b, 0, CLOUD_UP + 0.22f + 0.05f * (float) Math.sin(w.time * 1.1f + e.z0), 0); Mat4.scale(b, 1.15f, 1.05f, 1f);
        g.draw(cloud, b, 1, 1, 1, 1, 0);
        int n = Math.max(1, Math.round(len));
        System.arraycopy(a, 0, b, 0, 16);
        Mat4.translate(b, cx, cy, 0);
        Mat4.rotateZ(b, (float) Math.atan2(cx, up));
        Mat4.scale(b, 1f, len / n, 1f);
        for (int i = 0; i < n; i++) { g.draw(chain, b, 1, 1, 1, 1, 0.10f); Mat4.translate(b, 0, 1f, 0); }
        Mat4.rotateZ(a, an);
        System.arraycopy(a, 0, b, 0, 16);
        Mat4.translate(b, 0, -L, 0);
        g.draw(bell, b, 1, 1, 1, 1, 0.10f);
        Mat4.translate(b, 0, World3D.BELL_H * 0.86f, 0);
        Mat4.rotateZ(b, 0.42f * (float) Math.sin(World3D.bellPhase(e, 0f) - 0.9f));
        g.draw(clapper, b, 1, 1, 1, 1, 0.05f);
    }
}
