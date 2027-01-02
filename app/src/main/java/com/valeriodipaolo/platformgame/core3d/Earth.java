package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/**
 * Terra vera a quote diverse: balze di prato con le pareti di terra, il bosco ai lati che sale e scende con loro, la buca della frana (con la crosta che crolla
 * e la bocca della galleria) e le conche piene d'acqua. Solo disegno; le regole stanno in Slide, Pool e World3D.
 */
final class Earth {
    private final Scene3D s;
    private float[] far = {}, near = {};                       // quota dei lati, per ogni confine di riga: lontano dal sentiero e sul suo bordo
    private Mesh crustTop, crustDirt, crustTrail, lidTop, lidDirt, lidTrail, clodTop, clodDirt, bubble, glow;
    private Mesh[] water, deep;
    private float[][] tint;                                     // colore dell'erba di ogni zolla
    private static final int COLS = 10;

    Earth(Scene3D s) { this.s = s; }

    /** Quota del prato attorno, al confine di riga z: dove sotto c'è la buca o la galleria, quella di sopra. */
    private static float over(World3D w, int z) {
        z = Math.max(0, Math.min(w.length, z));
        Slide q = w.slide;
        if (q != null && z >= q.z0 && z <= q.z2) return q.H * Math.max(0f, Math.min(1f, (q.z2 + 2 - z) / 16f));      // verso l'uscita il colle scende
        for (Pool p : w.pools) if (z >= p.z0 && z <= p.z1) return (float) Math.ceil(p.top);
        return w.grade == null ? 0f : w.grade[z];
    }

    /** Prepara le quote dei lati: va fatto prima di ogni altra cosa, il bosco ci si appoggia. */
    void prepare(World3D w) {
        far = near = new float[0];
        if (w.grade == null) return;
        slide = w.slide;
        int n = w.length + 1; far = new float[n]; near = new float[n];
        for (int z = 0; z < n; z++) {
            float a = 0f, q = 0f;
            for (int i = -4; i <= 4; i++) { float k = 5f - Math.abs(i); a += k * over(w, z + i); q += k; }
            far[z] = a / q;
            near[z] = hole(w, z - 1) || hole(w, z) ? 0f : w.grade[z];      // la conca è scavata fino in fondo a filo della sua parete
        }
    }
    static boolean hole(World3D w, int z) {
        if (w.slide != null && w.slide.hollow(z)) return true;
        for (Pool p : w.pools) if (z >= p.z0 && z < p.z1) return true;
        return false;
    }
    private Slide slide;
    private static float at(float[] a, float z) {
        if (a.length == 0 || z <= 0f || z >= a.length - 1) return 0f;
        int i = (int) z; float t = z - i; return a[i] * (1 - t) + a[i + 1] * t;
    }

    /** Di quanto sale il terreno accanto al sentiero, a distanza d dal suo bordo. */
    float rise(float z, float d) {
        if (far.length == 0) return 0f;
        float a = at(near, z), b = at(far, z), from = 0f, wide = 1.3f;
        if (slide != null && z > slide.z0 && z < slide.z2) { from = z > slide.z1 + 0.01f ? 2.9f : 0.5f; wide = 1.7f; }      // il fondo della galleria è largo; la buca ha le sponde
        float t = Math.max(0f, Math.min(1f, (d - from) / wide));
        return a + (b - a) * t * t * (3 - 2 * t);
    }

    /** Fra le distanze d0 e d1 dal sentiero il fianco è una scarpata: lì si vede la terra, non il prato stirato. */
    boolean scar(float z, float d0, float d1) { return far.length > 0 && Math.max(Math.abs(rise(z, d1) - rise(z, d0)), Math.abs(rise(z + 1f, d1) - rise(z + 1f, d0))) > 1.3f * (d1 - d0); }

    // ------------------------------------------------------------------ terreno fermo

    /** Una casella di prato alta h, con le pareti di terra dove il vicino è più basso. */
    void cell(World3D w, int x, int z, int h) {
        float fx = x - w.HALF;
        boolean slope = w.isRamp(x, z);
        top(w, s.mb(Scene3D.K_GRASS, z), fx, z, slope ? Float.NaN : h, 1.05f);
        if (slope) return;                                      // in pendio non ci sono salti di quota: i lati salgono insieme al sentiero
        MeshBuilder d = s.mb(Scene3D.K_DIRT, z);
        side(w, d, fx, z, fx + 1, z, h, low(w, x, z - 1, h), 0, -1);
        side(w, d, fx + 1, z + 1, fx, z + 1, h, low(w, x, z + 1, h), 0, 1);
        if (x > 0) side(w, d, fx, z + 1, fx, z, h, low(w, x - 1, z, h), -1, 0);
        if (x + 1 < w.W) side(w, d, fx + 1, z, fx + 1, z + 1, h, low(w, x + 1, z, h), 1, 0);
    }
    private float low(World3D w, int x, int z, int h) { int n = Scene3D.vis(w, x, z); return n == World3D.PIT ? -7f : w.isRamp(x, z) ? h : Math.min(h, n); }

    /** Prato piano a quota y. */
    private void top(World3D w, MeshBuilder g, float fx, float z, float y, float k) {
        for (int sx = 0; sx < 2; sx++) for (int sz = 0; sz < 2; sz++) for (int q : new int[] {0, 1, 2, 0, 2, 3}) {
            float ax = fx + (sx + (q == 1 || q == 2 ? 1 : 0)) * 0.5f, az = z + (sz + (q >= 2 ? 1 : 0)) * 0.5f;
            s.lightAt(ax, az, 1f);
            g.colorf(s.lt[0] * k, s.lt[1] * k, s.lt[2] * k);
            float m = y != y ? w.rampY(az + 0.2f) - w.rampY(az - 0.2f) : 0f, l = (float) Math.sqrt(0.16f + m * m);
            g.vert(ax, (y != y ? w.rampY(az) : y) + s.bumpAt(ax, az), az, 0, 0.4f / l, -m / l, ax * 0.5f, az * 0.5f);
        }
    }

    /** Parete di terra dal ciglio alto top giù fino a bottom, un po' irregolare, con la frangia d'erba in cima. */
    private void side(World3D w, MeshBuilder d, float ax, float az, float bx, float bz, float top, float bottom, float nx, float nz) {
        if (bottom >= top - 0.02f) return;
        wall(d, ax, az, bx, bz, top, top, bottom, nx, nz);
        for (int i = 0; i < 2; i++) {
            float t0 = i * 0.5f, t1 = t0 + 0.5f;
            s.fringeAt(ax + (bx - ax) * t0, az + (bz - az) * t0, ax + (bx - ax) * t1, az + (bz - az) * t1, nx, nz, top + (slide != null && nz > 0 && Math.abs(az - slide.z0) < 0.01f ? -0.08f : 0.05f), 1.0f);
        }
    }
    private void wall(MeshBuilder d, float ax, float az, float bx, float bz, float ta, float tb, float bottom, float nx, float nz) {
        int rows = Math.max(1, Math.round((Math.max(ta, tb) - bottom) * 2f)), cols = 2;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            float[][] p = new float[4][];
            for (int q = 0; q < 4; q++) {
                float t = (c + (q == 1 || q == 2 ? 1 : 0)) / (float) cols, v = (r + (q >= 2 ? 1 : 0)) / (float) rows;
                float x = ax + (bx - ax) * t, z = az + (bz - az) * t, tp = ta + (tb - ta) * t, y = tp + (bottom - tp) * v;
                float in = v == 0f ? 0f : 0.16f * (Scene3D.vnoise((x + z) * 1.7f + 3f, y * 1.9f, 91) - 0.15f);      // rientra, non sporge: il muro del gioco è dritto
                p[q] = new float[] {x - nx * in, y, z - nz * in, (x + z) * 0.5f, -y * 0.5f, v};
            }
            for (int q : new int[] {0, 1, 2, 0, 2, 3}) {
                float dep = Math.max(0f, (Math.max(ta, tb) - p[q][1])), k = 1.12f - 0.10f * dep + 0.25f * (Scene3D.vnoise(p[q][0] * 0.9f + p[q][2] * 0.9f, p[q][1] * 0.8f, 92) - 0.5f);
                if (p[q][1] < 0f) k *= Math.max(0f, 1f + p[q][1] / 5f);
                k = Math.max(0.05f, k);
                d.colorf(k, k * 0.9f, k * 0.8f);
                d.vert(p[q][0], p[q][1], p[q][2], nx, 0.25f, nz, p[q][3], p[q][4]);
            }
        }
    }

    /** Fra il bordo del sentiero e il fianco, dove le quote non combaciano: terra. */
    void seams(World3D w) {
        for (Pool p : w.pools) shore(w, p);
        if (w.grade == null) return;
        if (w.slide != null) mouth(w);
        for (int z = 0; z < w.length; z++) for (int side = -1; side <= 1; side += 2) {
            int c = side < 0 ? 0 : w.W - 1, h = Scene3D.vis(w, c, z); if (h == World3D.PIT) continue;
            if (w.isRamp(c, z)) continue;
            if (h != 0 && !w.earthAt(c, z)) h = 0;
            for (int i = 0; i < 2; i++) {
                float za = z + i * 0.5f, zb = za + 0.5f, ya = rise(za, 0f), yb = rise(zb, 0f), x = side * w.HALF;
                if (Math.abs(ya - h) < 0.02f && Math.abs(yb - h) < 0.02f) continue;
                MeshBuilder d = s.mb(Scene3D.K_DIRT, z);
                if (ya >= h && yb >= h) wall(d, x, za, x, zb, ya, yb, h, -side, 0); else wall(d, x, za, x, zb, h, h, Math.min(ya, yb) - 0.3f, side, 0);
            }
        }
        if (w.slide != null) floor(w, w.slide.z0, w.slide.z1);
    }

    /** La parete di terra in cui si apre la galleria: tutto quello che non è bocca, dal fondo della buca al prato. */
    private void mouth(World3D w) {
        Slide q = w.slide; float[] c = null; for (float[] k : w.caves) if (k[6] == q.z1) c = k;
        if (c == null) return;
        float e = 0.3f, hw = w.HALF + 5.2f, z = q.z1 + LIP; int nx = Math.round(2 * hw / e), ny = Math.round((q.H + 0.3f) / e);
        MeshBuilder d = s.mb(Scene3D.K_DIRT, z);
        for (int i = 0; i < nx; i++) for (int j = 0; j < ny; j++) {
            float x0 = -hw + 2 * hw * i / nx, x1 = x0 + 2 * hw / nx, y0 = (q.H + 0.02f) * j / ny, y1 = (q.H + 0.02f) * (j + 1) / ny, mx = (x0 + x1) / 2, my = (y0 + y1) / 2;
            float in = w.HALF + 2.45f;                          // filo interno della volta
            if (Math.abs(mx) < in && my < s.vaultY(c, mx < 0 ? -1 : 1, 0f, 0f, mx, c[2]) + 0.1f) continue;
            float[][] p = {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}};
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float x = p[k][0], y = p[k][1], in2 = y > q.H - 0.05f ? 0f : 0.35f * Scene3D.vnoise(x * 0.9f, y * 0.9f, 93) + 0.12f * Scene3D.vnoise(x * 2.7f, y * 2.7f, 94);
                float t = (0.62f + 0.4f * y / q.H) * (0.86f + 0.3f * Scene3D.vnoise(x * 1.3f, y * 1.1f, 95));
                d.colorf(t, t * 0.9f, t * 0.8f); d.vert(x, y, z + in2, 0, 0.2f, -1, x * 0.5f, -y * 0.5f);
            }
        }
        for (int i = 0; i < nx; i++) { float x0 = -hw + 2 * hw * i / nx; s.fringeAt(x0, z, x0 + 2 * hw / nx, z, 0, -1, q.H - 0.06f, 1.2f); }
        Random r = new Random(9);                               // massi ai piedi della bocca
        for (int i = 0; i < 14; i++) { float sd = i % 2 == 0 ? 1 : -1, x = sd * (w.HALF + 0.5f + 2.4f * r.nextFloat()), k = 0.3f + 0.5f * r.nextFloat(); MeshBuilder b = s.mb(Scene3D.K_ROCK, z); b.colorf(0.72f, 0.64f, 0.56f); b.rock(x, k * 0.35f, z - 0.4f - 0.9f * r.nextFloat(), k, k * 0.8f, k, 70 + i, 9, 7); }
    }

    /** Sul fondo della buca: sassi e zolle contro le pareti, dove non si passa. */
    private void floor(World3D w, int z0, int z1) {
        Random r = new Random(5);
        for (int i = 0; i < 46; i++) {
            float z = z0 + (z1 - z0) * r.nextFloat(), sd = r.nextBoolean() ? 1 : -1, x = sd * (w.HALF + 0.05f + 0.75f * r.nextFloat()), q = 0.16f + 0.34f * r.nextFloat() * r.nextFloat();
            MeshBuilder k = s.mb(r.nextFloat() < 0.6f ? Scene3D.K_ROCK : Scene3D.K_DIRT, z);
            s.lightAt(x, z, 0.85f); k.colorf(s.lt[0], s.lt[1] * 0.95f, s.lt[2] * 0.9f);
            k.rock(x, rise(z, Math.abs(x) - w.HALF) + q * 0.3f, z, q, q * 0.75f, q, 40 + i, 8, 6);
        }
    }

    /** Riva dello stagno: sassi bagnati, erba e foglie morte sul filo dell'acqua, così il bordo non è una riga diritta. */
    private void shore(World3D w, Pool p) {
        Random r = new Random(17 + p.z0);
        for (int sd = -1; sd <= 1; sd += 2) for (float z = p.z0 + 0.3f; z < p.z1 - 0.2f; z += 0.32f + 0.5f * r.nextFloat()) {
            float d = 0.2f; while (d < 2.6f && rise(z, d) < p.top) d += 0.05f;           // dove la sponda esce dall'acqua
            float e = d + 0.05f + 0.55f * r.nextFloat() * r.nextFloat(), x = sd * (w.HALF + e), y = rise(z, e), q = r.nextFloat();
            if (q < 0.45f) {
                float k = 0.14f + 0.30f * r.nextFloat() * r.nextFloat(); MeshBuilder b = s.mb(Scene3D.K_ROCK, z); s.lightAt(x, z, 0.8f);
                b.colorf(s.lt[0] * 0.86f, s.lt[1] * 0.84f, s.lt[2] * 0.80f); b.rock(x, y + 0.2f * k, z, k, k * 0.7f, k * (0.9f + 0.5f * r.nextFloat()), 300 + r.nextInt(900), 9, 7);
            } else s.tuft(q < 0.9f ? Scene3D.K_TUFT : Scene3D.K_FERN, x + sd * 0.1f, y - 0.03f, z, 0.45f + 0.45f * r.nextFloat(), 4, 0.45f, r);
        }
    }

    // ------------------------------------------------------------------ pezzi che si muovono

    /** Di quanto la parete della galleria sta più in là del filo della buca. */
    private static final float LIP = 0.35f;
    /** Il prato sopra il vuoto, uguale a com'è attorno: sul sentiero con gli stessi vertici delle sue caselle, fuori con le stesse gobbe. */
    private float lawn(World3D w, float x, float z) {
        float d = Math.abs(x) - w.HALF; if (d > 0f) return s.bumpAt(x, z) + s.lumps(x, z, d);
        float a = (float) Math.floor(x * 2f + 1e-3f) / 2f, t = (x - a) * 2f; return s.bumpAt(a, z) * (1 - t) + s.bumpAt(a + 0.5f, z) * t;
    }
    /** La superficie d'erba da z0 a z1 (tagliata fra cut0 e cut1) larga quanto la buca, con la quota zero in cima; e sotto la terra, coi bordi strappati. */
    private Mesh[] sheet(World3D w, int z0, int z1, float cut0, float cut1, float thick, float hw) {
        final float oz = 0f;
        MeshBuilder g = new MeshBuilder(), d = new MeshBuilder();
        int nx = Math.round(hw * 4f), nz = (z1 - z0) * 2;
        for (int i = 0; i < nx; i++) for (int j = 0; j < nz; j++) for (int q : new int[] {0, 1, 2, 0, 2, 3}) {
            float x = -hw + 2 * hw * (i + (q == 1 || q == 2 ? 1 : 0)) / nx, z = Math.max(cut0, Math.min(cut1, z0 + (z1 - z0) * (j + (q >= 2 ? 1 : 0)) / (float) nz));
            s.lightAt(x, z, 1f); g.colorf(s.lt[0] * 1.05f, s.lt[1] * 1.05f, s.lt[2] * 1.05f);
            g.vert(x, lawn(w, x, z), z - oz, 0, 1, 0, x * 0.5f, z * 0.5f);
        }
        for (int i = 0; i < nx; i++) {                               // il taglio davanti: terra e radici che pendono
            float x0 = -hw + 2 * hw * i / nx, x1 = x0 + 2 * hw / nx;
            float b0 = -thick * (0.9f + 0.7f * Scene3D.vnoise(x0 * 1.3f, z0, 71)), b1 = -thick * (0.9f + 0.7f * Scene3D.vnoise(x1 * 1.3f, z0, 71));
            for (int e = 0; e < 2; e++) {
                float z = e == 0 ? cut0 : cut1; float n = e == 0 ? -1 : 1;
                float[][] p = {{x0, lawn(w, x0, z) - 0.03f}, {x1, lawn(w, x1, z) - 0.03f}, {x1, b1}, {x0, b0}};
                for (int q : new int[] {0, 1, 2, 0, 2, 3}) { float k = q < 2 ? 1.05f : 0.72f; d.colorf(k, k * 0.88f, k * 0.76f); d.vert(p[q][0], p[q][1], z, 0, 0.1f, n, p[q][0] * 0.5f, p[q][1] * 0.5f); }
            }
            for (int j = 0; j < z1 - z0; j++) {                      // sotto
                float za = z0 + j - oz;
                d.colorf(0.5f, 0.43f, 0.37f); d.quad(x0, b0, za, x1, b1, za, x1, b1, za + 1, x0, b0, za + 1, 0, -1, 0, x0 * 0.5f, za * 0.5f, x1 * 0.5f, za * 0.5f + 0.5f);
            }
        }
        for (int sd = -1; sd <= 1; sd += 2) for (int j = 0; j < z1 - z0; j++) {
            float za = z0 + j - oz, x = sd * hw; d.colorf(0.8f, 0.7f, 0.6f);
            d.quad(x, -thick, za, x, -thick, za + 1, x, 0.02f, za + 1, x, 0.02f, za, sd, 0, 0, za * 0.5f, 0, za * 0.5f + 0.5f, 0.3f);
        }
        Mesh a = g.build(s.ktex[Scene3D.K_GRASS], false, true), b = d.build(Img.R3_DIRT, false, true); a.spec = 0.05f; a.shine = 10f;
        MeshBuilder t = new MeshBuilder();                            // il viottolo continua anche qui sopra
        for (int j = 0; j < nz; j++) for (int k = 0; k < 4; k++) {
            float za = Math.max(cut0, Math.min(cut1, z0 + j * 0.5f)), zb = Math.max(cut0, Math.min(cut1, z0 + j * 0.5f + 0.5f)), ca = Scene3D.trailX(za), cb = Scene3D.trailX(zb), u0 = k / 4f, u1 = u0 + 0.25f;
            float[][] p = {{ca + (u0 * 2 - 1) * Scene3D.TRAIL_HW, za, u0}, {ca + (u1 * 2 - 1) * Scene3D.TRAIL_HW, za, u1}, {cb + (u1 * 2 - 1) * Scene3D.TRAIL_HW, zb, u1}, {cb + (u0 * 2 - 1) * Scene3D.TRAIL_HW, zb, u0}};
            for (int q : new int[] {0, 1, 2, 0, 2, 3}) { s.lightAt(p[q][0], p[q][1], 1f); t.colorf(s.lt[0] * 0.92f, s.lt[1] * 0.82f, s.lt[2] * 0.74f); t.vert(p[q][0], s.bumpAt(p[q][0], p[q][1]) + 0.025f, p[q][1] - oz, 0, 1, 0, p[q][2], p[q][1] * 0.5f); }
        }
        Mesh c = t.build(Img.R3_TRAIL, true, true); c.castShadow = false;
        return new Mesh[] {a, b, c};
    }

    void models(World3D w) {
        crustTop = crustDirt = lidTop = lidDirt = null; water = deep = null;
        if (w.slide != null) {
            Slide q = w.slide; Mesh[] a = sheet(w, q.z0, q.z1 + 1, q.z0, q.z1 + LIP, 0.8f, w.HALF + 2.35f);
            int end = Math.min(q.z2 - 16, q.z1 + 70); Mesh[] b = sheet(w, q.z1, end, q.z1 + LIP, end, 0.5f, w.HALF + 4.65f);
            crustTop = a[0]; crustDirt = a[1]; crustTrail = a[2]; lidTop = b[0]; lidDirt = b[1]; lidTrail = b[2];
            tint = new float[COLS * (q.z1 - q.z0)][];
            for (int i = 0; i < tint.length; i++) { s.lightAt(i % COLS - COLS / 2 + 0.5f, q.z0 + i / COLS + 0.5f, 1.05f); tint[i] = s.lt.clone(); }
            MeshBuilder g = new MeshBuilder(), d = new MeshBuilder();
            g.colorf(1, 1, 1); g.roundBox(0, 0, 0, 1.0f, 0.16f, 1.0f, 0.06f); g.rough(0, 0.05f, 2f, 4);
            d.colorf(0.95f, 0.84f, 0.72f); d.rock(0, -0.36f, 0, 0.56f, 0.42f, 0.56f, 12, 9, 7);
            clodTop = g.build(s.ktex[Scene3D.K_GRASS], false, true); clodDirt = d.build(Img.R3_DIRT, false, true);
        }
        if (!w.pools.isEmpty()) {
            water = new Mesh[w.pools.size()]; deep = new Mesh[w.pools.size()];
            for (int i = 0; i < water.length; i++) {
                Pool p = w.pools.get(i); float hw = w.HALF + 2.3f; MeshBuilder b = new MeshBuilder(), c = new MeshBuilder();
                for (int z = p.z0; z < p.z1; z++) for (int k = 0; k < 8; k++) {
                    float x0 = -hw + 2 * hw * k / 8f, x1 = x0 + 2 * hw / 8f;
                    b.colorf(1f, 1f, 1f); b.quad(x0, 0, z, x1, 0, z, x1, 0, z + 1, x0, 0, z + 1, 0, 1, 0, x0 * 0.17f, (z + 1) * 0.17f, x1 * 0.17f, z * 0.17f);
                    c.colorf(0.10f, 0.34f, 0.36f); c.quad(x0, 0, z, x1, 0, z, x1, 0, z + 1, x0, 0, z + 1, 0, 1, 0, 0, 0, 1, 1);
                }
                water[i] = b.build(Img.R3D_WATER, true, true); water[i].spec = 0.9f; water[i].shine = 70f; water[i].castShadow = false;
                deep[i] = c.build(-1, true, true); deep[i].castShadow = false;
            }
            MeshBuilder b = new MeshBuilder(); b.colorf(0.55f, 0.95f, 1f); b.ellipsoid(0, 0, 0, 0.55f, 0.55f, 0.55f, 18, 12); bubble = b.build(-1, true, true); bubble.spec = 1f; bubble.shine = 40f; bubble.castShadow = false;
            b = new MeshBuilder(); b.colorf(1f, 0.92f, 0.35f);        // dentro la bolla, il fulmine della carica
            float[][] v = {{0.06f, 0.30f}, {-0.16f, -0.02f}, {-0.02f, -0.02f}, {-0.08f, -0.30f}, {0.16f, 0.06f}, {0.02f, 0.06f}};
            for (int sd = -1; sd <= 1; sd += 2) for (int[] t : new int[][] {{0, 1, 2}, {0, 2, 5}, {5, 2, 3}, {5, 3, 4}}) for (int q : t) b.vert(v[q][0], v[q][1], sd * 0.03f, 0, 0, sd, 0, 0);
            glow = b.build(-1, false, false); glow.castShadow = false;
        }
    }

    void draw(World3D w, Gfx3D g, float[] ident) {
        float[] m = new float[16];
        if (w.slide != null && crustTop != null) slide(w, g, m);
        for (int i = 0; i < w.pools.size(); i++) pool(w, w.pools.get(i), i, g, m);
    }

    private void slide(World3D w, Gfx3D g, float[] m) {
        Slide q = w.slide;
        if (q.z1 < w.pz - 3f || q.z0 > w.pz + 110f) return;           // entrati nella galleria, sopra non si vede più niente
        float sh = q.phase == Slide.TREMOR ? 0.03f * (float) Math.sin(w.time * 70f) : 0f;
        if (q.phase <= Slide.TREMOR) {
            Mat4.setIdentity(m); Mat4.translate(m, 0, q.H + sh, 0);
            g.draw(crustTop, m, 1, 1, 1, 1, 0); g.draw(crustDirt, m, 1, 1, 1, 1, 0); g.draw(crustTrail, m, 1, 1, 1, 1, 0);
        } else {
            float t = q.phase == Slide.FALLING ? q.t : q.t + 1f;       // le zolle: cadono una dopo l'altra, si spaccano e spariscono nel fondo
            for (int i = 0; i < tint.length; i++) {
                float a = Scene3D.hash(i, 1, 51), b = Scene3D.hash(i, 2, 51), c = Scene3D.hash(i, 3, 51), u = t - 0.05f * a;
                float x = i % COLS - COLS / 2 + 0.5f, z = q.z0 + i / COLS + 0.5f, y = q.H, rest = 0.12f + 0.25f * b, end = (float) Math.sqrt((q.H - rest) / 27f);
                if (u > 0f) y = Math.max(rest, q.H - 27f * u * u);          // più svelte del robot: gli cadono sotto i piedi, non addosso
                float k = u < end + 0.35f ? 1f : 1f - (u - end - 0.35f) / 0.5f; if (k <= 0.02f) continue;
                float turn = Math.max(0f, Math.min(u, end)) * 3.2f;
                Mat4.setIdentity(m); Mat4.translate(m, x, y - 0.4f * (1f - k), z); Mat4.rotateX(m, turn * (b - 0.5f)); Mat4.rotateZ(m, turn * (c - 0.5f)); Mat4.rotateY(m, 0.9f * (c - 0.5f) + (u > 0 ? turn * 0.3f * (a - 0.5f) : 0f)); float big = k * (1.08f + 0.22f * b); Mat4.scale(m, big, k, big);
                g.draw(clodTop, m, tint[i][0], tint[i][1], tint[i][2], 1, 0); g.draw(clodDirt, m, 1, 1, 1, 1, 0);
            }
        }
        Mat4.setIdentity(m); Mat4.translate(m, 0, q.H, 0);        // il prato di là, che resta su
        g.draw(lidTop, m, 1, 1, 1, 1, 0); g.draw(lidDirt, m, 1, 1, 1, 1, 0); g.draw(lidTrail, m, 1, 1, 1, 1, 0);
    }

    private void pool(World3D w, Pool p, int i, Gfx3D g, float[] m) {
        if (p.z1 < w.pz - 14f || p.z0 > w.pz + 90f) return;
        int n = 0;
        for (float[] e : p.sparks) {
            n++;
            float y = e[1] + 0.14f * (float) Math.sin(w.time * 1.7f + n), k = 1f, al = 0.42f;
            if (e[3] == -99f) continue;
            if (e[3] >= 0f) { float t = (w.time - e[3]) / 0.4f; if (t >= 1f) continue; k = 1f + 1.2f * t; al *= 1f - t; }
            Mat4.setIdentity(m); Mat4.translate(m, e[0], y, e[2]); Mat4.rotateY(m, w.time * 1.8f + n); Mat4.scale(m, 2.0f, 2.0f, 2.0f);
            if (e[3] < 0f) g.draw(glow, m, 1.6f, 1.6f, 1.6f, 1, 1f);
            Mat4.setIdentity(m); Mat4.translate(m, e[0], y, e[2]); Mat4.scale(m, k, k, k); g.draw(bubble, m, 1.3f, 1.3f, 1.2f, al, 0.7f);
        }
        Mat4.setIdentity(m); Mat4.translate(m, 0, p.top - 0.35f, 0); g.draw(deep[i], m, 1, 1, 1, 0.38f, 0.25f);       // l'acqua sotto: il fondo si vela di verde
        Mat4.setIdentity(m); Mat4.translate(m, 0.14f * (float) Math.sin(w.time * 0.6f), p.top + 0.03f * (float) Math.sin(w.time * 1.7f), 0.2f * (float) Math.sin(w.time * 0.45f));
        g.draw(water[i], m, 1, 1, 1, 0.42f, 0.2f);
    }

    /** Polvere della frana, spruzzi, bollicine. */
    void dust(World3D w, FireFx fx) {
        Slide q = w.slide;
        if (q != null) {
            float t = q.phase == Slide.FALLING ? q.t : q.phase == Slide.DOWN ? q.t + 0.6f : -1f;
            if (q.phase == Slide.TREMOR) for (int i = 0; i < 26; i++) {
                float a = (q.t * 1.8f + Scene3D.hash(i, 1, 61)) % 1f;
                fx.add(FireFx.MIST, (Scene3D.hash(i, 2, 61) - 0.5f) * 6f, q.H + 0.15f + 0.7f * a, q.z0 + (q.z1 - q.z0) * Scene3D.hash(i, 3, 61), 0.5f + 1.3f * a, 0.4f + 0.7f * a, Scene3D.hash(i, 4, 61), a, 0.6f * (1f - a));
            }
            if (t >= 0f && t < 3.4f) for (int i = 0; i < 54; i++) {
                float l = 1.6f + 1.8f * Scene3D.hash(i, 1, 62), a = t / l; if (a >= 1f) continue;
                float x = (Scene3D.hash(i, 2, 62) - 0.5f) * 6.5f, z = q.z0 + (q.z1 - q.z0) * Scene3D.hash(i, 3, 62), y = 0.4f + (q.H + 0.5f) * Scene3D.hash(i, 4, 62) * (0.4f + 0.6f * a);
                fx.add(FireFx.MIST, x, y, z, 1.6f + 3.2f * a, 1.3f + 2.4f * a, Scene3D.hash(i, 5, 62), a, 0.78f * Math.min(1f, a * 7f) * (1f - a));
            }
        }
        for (Pool p : w.pools) {
            if (p.z1 < w.pz - 10f || p.z0 > w.pz + 40f) continue;
            for (int i = 0; i < 26; i++) {                             // bollicine dal fondo e scintillio in superficie
                float per = 2.4f + 2f * Scene3D.hash(i, 1, 64), c = w.time / per + Scene3D.hash(i, 2, 64), a = c - (float) Math.floor(c); int n = (int) c;
                float x = (Scene3D.hash(i, n, 65) - 0.5f) * 6f, z = p.z0 + 0.5f + (p.z1 - p.z0 - 1f) * Scene3D.hash(i, n, 66), sz = 0.07f + 0.08f * Scene3D.hash(i, 3, 64);
                fx.add(FireFx.SPARK, x + 0.08f * (float) Math.sin(a * 20f), 0.1f + (p.top - 0.2f) * a, z, sz, sz, 0.5f, 0f, 0.5f);
                fx.add(FireFx.SPARK, x, p.top + 0.05f, p.z0 + (p.z1 - p.z0) * Scene3D.hash(i, n, 67), 0.4f, 0.12f, 0.5f, 0f, 0.55f * (float) Math.sin(a * Math.PI));
            }
            for (float[] e : p.sparks) if (e[3] == -1f) fx.add(FireFx.SPARK, e[0], e[1] + 0.2f, e[2], 1.9f, 1.9f, 0.5f, 0f, 0.55f + 0.2f * (float) Math.sin(w.time * 3f + e[2]));
            if (p.wet) for (int i = 0; i < 7; i++) {
                float a = (w.time * 0.9f + i / 7f) % 1f;
                fx.add(FireFx.SPARK, w.px + 0.25f * (float) Math.sin(i * 2.1f + w.time * 3f), w.py + 1f + (p.top - w.py - 1f) * a, w.pz, 0.12f, 0.12f, 0.5f, 0f, 0.7f * (1f - a));
            }
            if (w.splash != null && p.covers(w.splash[1])) {
                float t = w.time - w.splash[2];
                for (int i = 0; i < 34 && t < 0.9f; i++) {
                    float an = i * 2.4f, v = 1.2f + 2.6f * Scene3D.hash(i, 1, 68), y = p.top + (2.5f + 3.5f * Scene3D.hash(i, 2, 68)) * t - 7f * t * t; if (y < p.top) continue;
                    fx.add(FireFx.SPARK, w.splash[0] + v * t * (float) Math.cos(an), y, w.splash[1] + v * t * (float) Math.sin(an), 0.3f, 0.3f, 0.5f, 0f, 0.9f * (1f - t));
                }
            }
        }
    }
}
