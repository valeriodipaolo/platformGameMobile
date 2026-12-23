package com.valeriodipaolo.platformgame.core3d;

import java.util.Random;

/**
 * I rialzi del cielo: dove il gioco ha caselle più alte, qui si vede montagna vera e non cubi. Ogni casella è un pezzo di balza con la
 * cima erbosa e i fianchi di roccia; la forma viene da un rumore che dipende solo dal punto del mondo, quindi le caselle vicine combaciano
 * e gli spigoli si perdono. Chi gioca cammina sempre dove vede: lo scarto dal bordo vero resta entro due palmi.
 * Qui anche i ponti di corda e le zolle sospese.
 */
final class Crag {
    private final Scene3D s;
    private static final int SUB = 4;

    Crag(Scene3D s) { this.s = s; }

    /** Spostamento naturale di un punto della roccia. */
    private static void wobble(float[] p, float amp) {
        float x = p[0], y = p[1], z = p[2];
        float a = MeshBuilder.noise3(x * 1.15f, y * 0.9f, z * 1.15f, 201) - 0.5f, b = MeshBuilder.noise3(x * 1.15f, y * 0.9f, z * 1.15f, 202) - 0.5f;
        float c = MeshBuilder.noise3(x * 3.6f, y * 2.6f, z * 3.6f, 203) - 0.5f, d = MeshBuilder.noise3(x * 3.6f, y * 2.6f, z * 3.6f, 204) - 0.5f;
        p[0] += amp * (1.5f * a + 0.55f * c); p[2] += amp * (1.5f * b + 0.55f * d);
        p[1] += amp * 0.35f * (MeshBuilder.noise3(x * 1.7f, y, z * 1.7f, 205) - 0.5f);
    }

    /** Il vicino copre questa casella fin qui? (fuori dal corridoio c'è il fianco della cresta) */
    private int nb(World3D w, int x, int z) {
        if (x < 0 || x >= w.W) return -1;
        int h = Scene3D.vis(w, x, z);
        return h == World3D.PIT ? -40 : h;
    }

    void cell(World3D w, int x, int z, int h) {
        float fx = x - w.HALF;
        boolean l = nb(w, x - 1, z) < h, r = nb(w, x + 1, z) < h, n = nb(w, x, z - 1) < h, f = nb(w, x, z + 1) < h;
        MeshBuilder top = s.mb(Scene3D.K_BANK, z);
        float[][][] g = new float[SUB + 1][SUB + 1][];
        for (int i = 0; i <= SUB; i++) for (int j = 0; j <= SUB; j++) g[i][j] = point(fx, z, i, j, h, l, r, n, f, 0f, h);
        for (int i = 0; i < SUB; i++) for (int j = 0; j < SUB; j++) {
            float[][] q = {g[i][j], g[i + 1][j], g[i + 1][j + 1], g[i][j + 1]};
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float[] p = q[k];
                s.lightAt(p[0], p[2], 1f);
                float t = (1.06f + 0.16f * (Scene3D.vnoise(p[0] * 0.8f, p[2] * 0.8f, 206) - 0.5f)) * foot(w, x, z, h, p[0] - fx, p[2] - z);
                float e = 0.10f, nx = (up(p[0] - e, p[2]) - up(p[0] + e, p[2])), nz = (up(p[0], p[2] - e) - up(p[0], p[2] + e)), m = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
                top.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
                top.vert(p[0], p[1], p[2], nx / m, 2 * e / m, nz / m, 0, 0);
            }
        }
        if (l) side(w, x, z, h, 0, l, r, n, f);
        if (r) side(w, x, z, h, 1, l, r, n, f);
        if (n) side(w, x, z, h, 2, l, r, n, f);
        if (f) side(w, x, z, h, 3, l, r, n, f);
        Random rr = new Random(x * 131 + z * 17);
        for (int k = 0; k < 3; k++) s.tuft(Scene3D.K_TUFT, fx + 0.1f + 0.8f * rr.nextFloat(), h - 0.02f, z + 0.1f + 0.8f * rr.nextFloat(), 0.16f + 0.16f * rr.nextFloat(), 3, 0.3f, rr);
        if (rr.nextFloat() < 0.16f) pebble(fx + 0.15f + 0.7f * rr.nextFloat(), h, z + 0.15f + 0.7f * rr.nextFloat(), 0.07f + 0.08f * rr.nextFloat(), rr);
    }

    /** Ombra al piede delle caselle più alte accanto: così i gradoni si leggono anche dall'alto. */
    private float foot(World3D w, int x, int z, int h, float u, float v) {
        float d = 9f;
        if (up1(w, x - 1, z, h)) d = Math.min(d, u);
        if (up1(w, x + 1, z, h)) d = Math.min(d, 1f - u);
        if (up1(w, x, z - 1, h)) d = Math.min(d, v);
        if (up1(w, x, z + 1, h)) d = Math.min(d, 1f - v);
        return d > 0.8f ? 1f : 0.42f + 0.58f * sm(Math.max(0f, d) / 0.8f);
    }

    private static boolean up1(World3D w, int x, int z, int h) { return x >= 0 && x < w.W && z >= 0 && z < w.length && Scene3D.vis(w, x, z) > h; }

    void pebble(float x, float y, float z, float k, Random r) {
        MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
        s.lightAt(x, z, 1f);
        float t = 0.85f + 0.3f * r.nextFloat();
        b.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
        b.rock(x, y + k * 0.15f, z, k * (0.9f + 0.6f * r.nextFloat()), k * (0.5f + 0.4f * r.nextFloat()), k * (0.9f + 0.6f * r.nextFloat()), r.nextInt(9999), 8, 5);
    }

    private static float up(float x, float z) { return 0.045f * (MeshBuilder.noise3(x * 2.1f, 0, z * 2.1f, 207) - 0.5f) * 2f; }

    /**
     * Punto (i, j) della griglia della casella alla quota y; out = quanto sporge il fianco lì. Gli angoli liberi si smussano verso
     * l'interno, i bordi liberi seguono il rumore, il resto sta fermo.
     */
    private float[] point(float fx, float fz, int i, int j, float y, boolean l, boolean r, boolean n, boolean f, float out, int h) {
        float u = i / (float) SUB, v = j / (float) SUB, x = fx + u, z = fz + v;
        float el = l ? sm(1f - u * 2f) : 0f, er = r ? sm(u * 2f - 1f) : 0f, en = n ? sm(1f - v * 2f) : 0f, ef = f ? sm(v * 2f - 1f) : 0f;
        float cut = 0.24f;                                                    // smusso degli angoli
        x += cut * (el * (en * en + ef * ef) - er * (en * en + ef * ef));
        z += cut * (en * (el * el + er * er) - ef * (el * el + er * er));
        if (i == 0 && l) x -= out; if (i == SUB && r) x += out;
        if (j == 0 && n) z -= out; if (j == SUB && f) z += out;
        float[] p = {x, y, z};
        wobble(p, 0.17f);
        if (y == h) p[1] = h + up(p[0], p[2]) - 0.06f * Math.max(Math.max(el, er), Math.max(en, ef)) * Math.max(Math.max(el, er), Math.max(en, ef));
        return p;
    }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    /** Fianco libero: dal prato della cima giù fino al terreno del vicino, o fin dentro le nuvole. */
    private void side(World3D w, int x, int z, int h, int sd, boolean l, boolean r, boolean n, boolean f) {
        float fx = x - w.HALF, base = 0;
        int nx = sd == 0 ? x - 1 : sd == 1 ? x + 1 : x, nz = sd == 2 ? z - 1 : sd == 3 ? z + 1 : z;
        int hn = nb(w, nx, nz);
        if (hn == -1) { float gx = nx < 0 ? -w.HALF - 0.25f : w.HALF + 0.25f; base = Math.min(s.groundAt(gx, z), Math.min(s.groundAt(gx, z + 0.5f), s.groundAt(gx, z + 1f))) - 0.5f; if (base < -2f) base = -18f; }
        else base = hn == -40 ? -18f : hn - 0.35f;
        java.util.ArrayList<Float> ys = new java.util.ArrayList<Float>();
        float y = h;
        ys.add(y); y -= 0.10f; ys.add(y);
        while (y > base) { y -= y > -3f ? 0.36f : 1.6f; ys.add(Math.max(base, y)); }
        int rows = ys.size();
        float[][][] p = new float[rows][SUB + 1][];
        for (int a = 0; a < rows; a++) for (int k = 0; k <= SUB; k++) {
            int i = sd == 0 ? 0 : sd == 1 ? SUB : k, j = sd == 2 ? 0 : sd == 3 ? SUB : k;
            float yy = ys.get(a), dn = h - yy;
            float ledge = Scene3D.vnoise((fx + i / 4f + z + j / 4f) * 0.9f, yy * 1.7f, 208);
            float out = a == 0 ? 0f : a == 1 ? 0.02f : -0.05f + 0.05f * Math.min(4f, dn) + 0.20f * (ledge - 0.45f) * Math.min(1f, dn);     // sotto il ciglio rientra, poi si allarga a balze
            p[a][k] = point(fx, z, i, j, yy, l, r, n, f, Math.max(-0.07f, out), h);
        }
        MeshBuilder b = s.mb(Scene3D.K_FOREST, z);
        float sx = sd == 0 ? -1 : sd == 1 ? 1 : 0, sz = sd == 2 ? -1 : sd == 3 ? 1 : 0;
        for (int a = 0; a + 1 < rows; a++) for (int k = 0; k < SUB; k++) {
            int[][] o = {{a, k}, {a, k + 1}, {a + 1, k + 1}, {a, k}, {a + 1, k + 1}, {a + 1, k}};
            for (int[] q : o) {
                float[] v = p[q[0]][q[1]], A = p[Math.max(0, q[0] - 1)][q[1]], B = p[Math.min(rows - 1, q[0] + 1)][q[1]], C = p[q[0]][Math.max(0, q[1] - 1)], D = p[q[0]][Math.min(SUB, q[1] + 1)];
                float ux = B[0] - A[0], uy = B[1] - A[1], uz = B[2] - A[2], vx = D[0] - C[0], vy = D[1] - C[1], vz = D[2] - C[2];
                float mx = uy * vz - uz * vy, my = uz * vx - ux * vz, mz = ux * vy - uy * vx, m = (float) Math.sqrt(mx * mx + my * my + mz * mz) + 1e-9f;
                if (mx * sx + mz * sz < 0) m = -m;
                s.lightAt(v[0], v[2], 1f);
                float foot = base > -10f ? 0.38f + 0.42f * sm((v[1] - base) / 1.0f) : 0.85f, lip = q[0] <= 1 ? 1.25f : 0.90f;
                float t = foot * lip * 0.98f;
                b.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
                b.vert(v[0], v[1], v[2], mx / m, my / m, mz / m, 0, 0);
            }
        }
        for (int k = 0; k < SUB; k++) {                                          // erba che pende dal ciglio, a chiazze
            float[] a = p[0][k], c = p[0][k + 1];
            float hang = Scene3D.vnoise(a[0] * 1.3f + 5f, a[2] * 1.3f + h, 209);
            if (hang > 0.42f) s.fringeAt(a[0], a[2], c[0], c[2], sx, sz, Math.min(a[1], c[1]) + 0.03f, 0.35f + 0.9f * (hang - 0.42f) / 0.58f);
        }
    }

    // ------------------------------------------------------------------ ponti di corda

    /** Un ponte sospeso per ogni gruppo di righe con caselle LOOK_BRIDGE: assi consumate, corde che pendono, pali alle estremità. */
    void bridges(World3D w) {
        if (w.look == null) return;
        for (int z = 1; z < w.length - 1; z++) {
            if (!bridge(w, z) || bridge(w, z - 1)) continue;
            int z1 = z;
            while (bridge(w, z1 + 1)) z1++;
            int x0 = w.W, x1 = -1;
            for (int x = 0; x < w.W; x++) if (w.look[z * w.W + x] == World3D.LOOK_BRIDGE) { x0 = Math.min(x0, x); x1 = Math.max(x1, x); }
            build(x0 - w.HALF, x1 + 1 - w.HALF, z, z1 + 1);
        }
    }

    private static boolean bridge(World3D w, int z) {
        for (int x = 0; x < w.W; x++) if (z >= 0 && z < w.length && w.look[z * w.W + x] == World3D.LOOK_BRIDGE) return true;
        return false;
    }

    private void build(float xa, float xb, float za, float zb) {
        Random r = new Random((long) (za * 31));
        float len = zb - za;
        for (float z = za - 0.25f; z < zb + 0.25f; z += 0.29f + 0.03f * r.nextFloat()) {         // le assi: larghezze, inclinazioni e toni diversi, qualcuna spezzata
            MeshBuilder b = s.mb(Scene3D.K_TRUNK, z);
            float y = sag(z, za, zb) - 0.045f, wd = 0.105f + 0.03f * r.nextFloat(), t = 1.15f + 0.6f * r.nextFloat(), yaw = 0.07f * (r.nextFloat() - 0.5f), roll = 0.05f * (r.nextFloat() - 0.5f);
            float ea = xa - 0.12f - 0.16f * r.nextFloat(), eb = xb + 0.12f + 0.16f * r.nextFloat();
            if (r.nextFloat() < 0.10f) { if (r.nextBoolean()) ea += 0.35f; else eb -= 0.35f; }
            b.colorf(0.92f * t, 0.80f * t, 0.66f * t);
            int mk = b.mark();
            plank(b, ea, eb, y, z, wd, 0.035f, yaw, roll);
            b.rough(mk, 0.015f, 5f, 3);
        }
        for (int sd = -1; sd <= 1; sd += 2) {
            float x = sd < 0 ? xa - 0.10f : xb + 0.10f;
            float[] rope = {0.62f, 0.50f, 0.34f};
            int n = Math.max(6, Math.round(len / 0.8f));
            for (int level = 0; level < 2; level++) {                                          // corrimano e corda che regge le assi
                for (int i = 0; i < n; i++) {
                    float z0 = za + len * i / n, z1 = za + len * (i + 1) / n;
                    float y0 = level == 0 ? hand(z0, za, zb) : sag(z0, za, zb) - 0.07f, y1 = level == 0 ? hand(z1, za, zb) : sag(z1, za, zb) - 0.07f;
                    FoeModels.tube(s.mb(Scene3D.K_PROP, z0), x, y0, z0, x, y1, z1, 0.028f, 0.028f, 6, FoeModels.flat(rope));
                }
            }
            for (float z = za + 0.5f; z < zb - 0.2f; z += 0.85f + 0.25f * r.nextFloat())
                FoeModels.tube(s.mb(Scene3D.K_PROP, z), x, sag(z, za, zb) - 0.06f, z, x + 0.03f * (r.nextFloat() - 0.5f), hand(z, za, zb), z + 0.08f * (r.nextFloat() - 0.5f), 0.014f, 0.014f, 5, FoeModels.flat(rope));
            for (int e = 0; e < 2; e++) {                                                       // pali storti, legati
                float z = e == 0 ? za - 0.15f : zb + 0.15f, lx = 0.10f * sd, h = 1.25f + 0.3f * r.nextFloat();
                MeshBuilder b = s.mb(Scene3D.K_TRUNK, z);
                FoeModels.tube(b, x, -0.4f, z, x + lx, h, z + 0.08f * (r.nextFloat() - 0.5f), 0.10f, 0.075f, 9, FoeModels.flat(new float[] {1.2f, 1.02f, 0.84f}));
                FoeModels.tube(s.mb(Scene3D.K_PROP, z), x + lx * 0.6f, 0.86f, z, x + lx * 0.7f, 1.0f, z, 0.115f, 0.115f, 9, FoeModels.flat(rope));
            }
        }
    }

    private static float sag(float z, float za, float zb) { float t = Math.max(0f, Math.min(1f, (z - za) / (zb - za))); return -0.02f - 0.10f * 4f * t * (1 - t); }

    private static float hand(float z, float za, float zb) { float t = Math.max(0f, Math.min(1f, (z - za) / (zb - za))); return 1.0f - 0.34f * 4f * t * (1 - t); }

    private static void plank(MeshBuilder b, float xa, float xb, float y, float z, float hw, float hh, float yaw, float roll) {
        float cx = (xa + xb) / 2, hl = (xb - xa) / 2;
        float[][] c = new float[8][];
        for (int i = 0; i < 8; i++) {
            float dx = (i & 1) == 0 ? -hl : hl, dy = (i & 2) == 0 ? -hh : hh, dz = (i & 4) == 0 ? -hw : hw;
            c[i] = new float[] {cx + dx + dz * yaw, y + dy + dx * roll, z + dz - dx * yaw};
        }
        int[][] f = {{2, 3, 7, 6}, {0, 1, 5, 4}, {0, 1, 3, 2}, {4, 5, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        float[][] n = {{0, 1, 0}, {0, -1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
        for (int k = 0; k < 6; k++) for (int q : new int[] {0, 1, 2, 0, 2, 3}) {
            float[] v = c[f[k][q]];
            b.vert(v[0], v[1], v[2], n[k][0], n[k][1], n[k][2], (v[2] + v[1]) * 1.5f, v[0] * 0.45f + z * 0.37f);
        }
    }

    // ------------------------------------------------------------------ zolle sospese (le zattere del cielo)

    private Mesh[] rock, cap;

    /** Pezzi di montagna che galleggiano: reggono un istante chi ci sale, poi cedono e precipitano nelle nuvole; dopo un po' ne risale un'altra. */
    void rafts(World3D w, Gfx3D g, float near, float far) {
        if (w.rafts.isEmpty()) return;
        if (rock == null) {
            rock = new Mesh[3]; cap = new Mesh[3];
            for (int i = 0; i < 3; i++) { rock[i] = SkyfallScene.buildRock(61 + i * 13); cap[i] = SkyfallScene.buildCap(61 + i * 13); }
        }
        float[] m = new float[16];
        for (float[] r : w.rafts) {
            float z = r[1] + 0.5f, x = r[0] - w.HALF + 0.5f;
            if (z < near || z > far + 4) continue;
            float sink = World3D.raftSink(r, w.time), age = r[2] < 0 ? -1f : w.time - r[2];
            float y = -0.36f + 0.05f * (float) Math.sin(w.time * 1.4f + z * 2.1f + x), k = 0.66f, shake = 0f;
            if (age >= 0f && age < 0.55f) shake = age / 0.55f;                       // trema prima di cedere
            else if (sink > 0f) {
                if (age < r[3]) { float t = age - 0.55f; if (t > 1.3f) continue; y -= 11f * t * t + 1.2f * t; }
                else y -= 2.5f * sink;                                             // un'altra risale dalle nuvole
            }
            int v = ((int) (r[0] * 3 + r[1])) % 3;
            Mat4.setIdentity(m);
            Mat4.translate(m, x + 0.03f * shake * (float) Math.sin(w.time * 47f), y, z);
            Mat4.rotateY(m, r[0] * 1.9f + r[1] * 0.7f);
            Mat4.rotateZ(m, 0.03f * (float) Math.sin(w.time * 1.1f + z) + 0.05f * shake * (float) Math.sin(w.time * 39f) + (sink > 0f && age < r[3] ? 0.9f * (age - 0.55f) : 0f));
            Mat4.scale(m, k, k * 1.15f, k);
            g.draw(rock[v], m, 0.95f, 0.93f, 0.9f, 1, 0);
            g.draw(cap[v], m, 1.55f, 1.4f, 1.35f, 1, 0);
        }
    }
}
