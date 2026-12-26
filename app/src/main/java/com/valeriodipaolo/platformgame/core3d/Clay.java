package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.ArrayList;
import java.util.List;

/**
 * Creta per modellare animali: si mettono insieme salsicciotti (due sfere di raggio diverso e quello che ci sta in mezzo) che si fondono l'uno nell'altro, e
 * ne esce una pelle sola, liscia, senza giunture né pezzi che si staccano. Il modello è simmetrico: ogni pezzo a x positiva vale anche dall'altra parte.
 * Sopra si può mettere la pelliccia a gusci della volpe (FoxModel), con il pelo pettinato e lungo quanto serve punto per punto.
 */
final class Clay {
    /** Colore, lunghezza e verso del pelo in ogni punto della pelle. */
    abstract static class Coat {
        abstract void col(float x, float y, float z, float nx, float ny, float nz, float[] o);
        /** Lunghezza del pelo, in metri del modello. */
        float len(float x, float y, float z) { return 0f; }
        void comb(float x, float y, float z, float[] o) { o[0] = 0f; o[1] = -0.3f; o[2] = -1f; }
    }

    private final List<float[]> parts = new ArrayList<float[]>();
    private final boolean mirror;
    /** Quanto si fondono i pezzi fra loro. */
    private float blend = 0.03f;

    Clay(boolean mirror) { this.mirror = mirror; }
    Clay soft(float k) { blend = k; return this; }

    /** Da (ax, ay, az) di raggio ra a (bx, by, bz) di raggio rb. */
    Clay add(float ax, float ay, float az, float ra, float bx, float by, float bz, float rb) { parts.add(new float[] {ax, ay, az, ra, bx, by, bz, rb, blend, 1f}); return this; }
    /** Come add, ma toglie invece di mettere. */
    Clay dig(float ax, float ay, float az, float ra, float bx, float by, float bz, float rb) { parts.add(new float[] {ax, ay, az, ra, bx, by, bz, rb, blend, -1f}); return this; }

    float dist(float x, float y, float z) {
        if (mirror) x = Math.abs(x);
        float d = 1e3f;
        for (int i = 0; i < parts.size(); i++) {
            float[] p = parts.get(i);
            float bx = p[4] - p[0], by = p[5] - p[1], bz = p[6] - p[2], qx = x - p[0], qy = y - p[1], qz = z - p[2], l = bx * bx + by * by + bz * bz;
            float t = l < 1e-9f ? 0f : Math.max(0f, Math.min(1f, (qx * bx + qy * by + qz * bz) / l));
            float ex = qx - bx * t, ey = qy - by * t, ez = qz - bz * t, e = (float) Math.sqrt(ex * ex + ey * ey + ez * ez) - p[3] - (p[7] - p[3]) * t, k = p[8];
            if (p[9] < 0f) { float h = Math.max(k - Math.abs(d + e), 0f) / k; d = Math.max(d, -e) + h * h * k * 0.25f; }
            else { float h = Math.max(k - Math.abs(d - e), 0f) / k; d = Math.min(d, e) - h * h * k * 0.25f; }
        }
        return d;
    }

    /** La pelle, a maglia di passo s, aggiunta a b. rep = quante volte per metro si ripete la trama. */
    void skin(MeshBuilder b, float s, float rep, Coat coat) {
        float x0 = 1e3f, y0 = x0, z0 = x0, x1 = -x0, y1 = -x0, z1 = -x0;
        for (float[] p : parts) for (int e = 0; e < 8; e += 4) {
            if (p[9] < 0f) continue;
            float r = p[e + 3] + 2.5f * s;
            x0 = Math.min(x0, (mirror ? -p[e] : p[e]) - r); x1 = Math.max(x1, p[e] + r); y0 = Math.min(y0, p[e + 1] - r); y1 = Math.max(y1, p[e + 1] + r); z0 = Math.min(z0, p[e + 2] - r); z1 = Math.max(z1, p[e + 2] + r);
        }
        if (mirror) { x1 = Math.max(x1, -x0); x0 = -x1; }
        int nx = (int) Math.ceil((x1 - x0) / s) + 1, ny = (int) Math.ceil((y1 - y0) / s) + 1, nz = (int) Math.ceil((z1 - z0) / s) + 1;
        float[] f = new float[nx * ny * nz];
        for (int k = 0; k < nz; k++) for (int j = 0; j < ny; j++) for (int i = 0; i < nx; i++) f[(k * ny + j) * nx + i] = dist(x0 + i * s, y0 + j * s, z0 + k * s);
        // un vertice per ogni cubetto attraversato dalla superficie, nel mezzo dei punti in cui la taglia
        int[] id = new int[f.length]; float[] v = new float[3 * 4096]; int n = 0;
        for (int k = 0; k + 1 < nz; k++) for (int j = 0; j + 1 < ny; j++) for (int i = 0; i + 1 < nx; i++) {
            float sx = 0, sy = 0, sz = 0; int c = 0, base = (k * ny + j) * nx + i;
            for (int e = 0; e < 12; e++) {
                int ax = e >> 2, u = e & 1, w = e >> 1 & 1, ai = ax == 0 ? 0 : u, aj = ax == 1 ? 0 : ax == 0 ? u : w, ak = ax == 2 ? 0 : w;
                int p = base + (ak * ny + aj) * nx + ai, q = p + (ax == 0 ? 1 : ax == 1 ? nx : nx * ny);
                float a = f[p], d = f[q]; if (a < 0 == d < 0) continue;
                float t = a / (a - d); sx += ai + (ax == 0 ? t : 0); sy += aj + (ax == 1 ? t : 0); sz += ak + (ax == 2 ? t : 0); c++;
            }
            if (c == 0) continue;
            if (3 * n + 3 > v.length) v = java.util.Arrays.copyOf(v, v.length * 2);
            v[3 * n] = x0 + (i + sx / c) * s; v[3 * n + 1] = y0 + (j + sy / c) * s; v[3 * n + 2] = z0 + (k + sz / c) * s; id[base] = ++n;
        }
        float[] nr = new float[3 * n], cl = new float[3 * n], o = new float[3]; float h = 0.6f * s;
        for (int i = 0; i < n; i++) {
            float x = v[3 * i], y = v[3 * i + 1], z = v[3 * i + 2], gx = dist(x + h, y, z) - dist(x - h, y, z), gy = dist(x, y + h, z) - dist(x, y - h, z), gz = dist(x, y, z + h) - dist(x, y, z - h), l = (float) Math.sqrt(gx * gx + gy * gy + gz * gz) + 1e-9f;
            nr[3 * i] = gx / l; nr[3 * i + 1] = gy / l; nr[3 * i + 2] = gz / l;
            coat.col(x, y, z, gx / l, gy / l, gz / l, o); cl[3 * i] = o[0]; cl[3 * i + 1] = o[1]; cl[3 * i + 2] = o[2];
        }
        for (int k = 1; k + 1 < nz; k++) for (int j = 1; j + 1 < ny; j++) for (int i = 1; i + 1 < nx; i++) for (int ax = 0; ax < 3; ax++) {
            int p = (k * ny + j) * nx + i, st = ax == 0 ? 1 : ax == 1 ? nx : nx * ny; boolean in = f[p] < 0; if (in == f[p + st] < 0) continue;
            int u = ax == 0 ? nx : ax == 1 ? nx * ny : 1, w = ax == 0 ? nx * ny : ax == 1 ? 1 : nx;
            int[] q = {id[p - u - w] - 1, id[p - w] - 1, id[p] - 1, id[p - u] - 1}; if (!in) { int t = q[1]; q[1] = q[3]; q[3] = t; }
            float mx = Math.abs(nr[3 * q[0]] + nr[3 * q[2]]), my = Math.abs(nr[3 * q[0] + 1] + nr[3 * q[2] + 1]), mz = Math.abs(nr[3 * q[0] + 2] + nr[3 * q[2] + 2]);
            for (int t : new int[] {0, 1, 2, 0, 2, 3}) {
                int a = 3 * q[t]; float x = v[a], y = v[a + 1], z = v[a + 2];
                b.colorf(cl[a], cl[a + 1], cl[a + 2]);
                b.vert(x, y, z, nr[a], nr[a + 1], nr[a + 2], (mx >= my && mx >= mz ? z : x) * rep, (my > mx && my >= mz ? z : y) * rep);
            }
        }
    }

    /** Pelle e pelliccia pronte da disegnare. */
    Fur fur(float s, float rep, Coat coat, int shells) {
        MeshBuilder b = new MeshBuilder(); skin(b, s, rep, coat);
        return fur(b, coat, shells);
    }

    static final class Fur {
        final Mesh skin; final Mesh[] shells;
        Fur(Mesh skin, Mesh[] shells) { this.skin = skin; this.shells = shells; }
        /** near = abbastanza vicino da vedere il pelo. */
        void draw(Gfx3D g, float[] m, boolean near) { g.draw(skin, m, 1, 1, 1, 1, 0); if (near) for (Mesh q : shells) g.draw(q, m, 1, 1, 1, 1, 0); }
    }

    static Fur fur(MeshBuilder b, Coat coat, int shells) {
        Mesh skin = b.build(Img.FUR_SKIN, false, true); skin.spec = 0.04f; skin.shine = -8f;
        float[] v = skin.v, o = new float[3]; int n = skin.count; Mesh[] out = new Mesh[shells];
        float[] len = new float[n], cb = new float[3 * n];
        for (int i = 0; i < n; i++) {
            int a = i * Mesh.STRIDE; len[i] = coat.len(v[a], v[a + 1], v[a + 2]); coat.comb(v[a], v[a + 1], v[a + 2], o);
            float d = o[0] * v[a + 3] + o[1] * v[a + 4] + o[2] * v[a + 5]; for (int k = 0; k < 3; k++) o[k] -= d * v[a + 3 + k];
            float l = Math.max(0.25f, (float) Math.sqrt(o[0] * o[0] + o[1] * o[1] + o[2] * o[2])); for (int k = 0; k < 3; k++) cb[3 * i + k] = o[k] / l;
        }
        for (int s = 0; s < shells; s++) {
            float t = (s + 1f) / shells, shade = 0.76f + 0.30f * t; float[] w = new float[v.length]; int m = 0;
            for (int tri = 0; tri + 2 < n; tri += 3) {
                if (len[tri] < 1e-3f && len[tri + 1] < 1e-3f && len[tri + 2] < 1e-3f) continue;
                for (int c = 0; c < 3; c++, m++) {
                    int i = tri + c, a = i * Mesh.STRIDE, d = m * Mesh.STRIDE; System.arraycopy(v, a, w, d, Mesh.STRIDE);
                    float h = len[i] * t, up = h * (1f - 0.35f * t), go = 1.1f * h * t;
                    for (int k = 0; k < 3; k++) { w[d + k] += v[a + 3 + k] * up + cb[3 * i + k] * go; w[d + 8 + k] *= shade; }
                }
            }
            Mesh q = new Mesh(java.util.Arrays.copyOf(w, m * Mesh.STRIDE), m, Img.FUR_S0 + Math.min(7, Math.round(t * 8f) - 1), false, true);
            q.cutout = true; q.castShadow = false; q.spec = 0.02f; q.shine = 8f; out[s] = q;
        }
        return new Fur(skin, out);
    }
}
