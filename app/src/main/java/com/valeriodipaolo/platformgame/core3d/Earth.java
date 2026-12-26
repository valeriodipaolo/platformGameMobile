package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/**
 * Terra vera a quote diverse: balze di prato con le pareti di terra, il bosco ai lati che sale e scende con loro, la conca della frana (con la crosta che crolla
 * e la lastra retta dalle casse) e le conche piene d'acqua. Solo disegno; le regole stanno in Slide, Pool e World3D.
 */
final class Earth {
    private final Scene3D s;
    private float[] far = {}, near = {};                       // quota dei lati, per ogni confine di riga: lontano dal sentiero e sul suo bordo
    private Mesh crustTop, crustDirt, crustTrail, slabTop, slabDirt, slabTrail, clodTop, clodDirt, bubble, glow, zap;
    private Mesh[] water, deep;
    private float[][] tint;                                     // colore dell'erba di ogni zolla
    private static final int COLS = 8;

    Earth(Scene3D s) { this.s = s; }

    /** Quota del piano di riga: la balza, o il ciglio attorno a una conca. */
    private static float level(World3D w, int z) {
        if (z < 0 || z >= w.length) return 0f;
        if (w.slide != null && z >= w.slide.z0 && z < w.slide.s1) return w.slide.H;
        for (Pool p : w.pools) if (z >= p.z0 && z < p.z1) return (float) Math.ceil(p.top);
        int h = 0; for (int x = 0; x < w.W; x++) if (w.earthAt(x, z)) h = Math.max(h, w.height[z * w.W + x]);
        return h;
    }
    private static float edge(World3D w, int z) {
        if (z < 0 || z >= w.length) return 0f;
        if (w.slide != null && z >= w.slide.z0 && z < w.slide.s1) return 0f;
        for (Pool p : w.pools) if (z >= p.z0 && z < p.z1) return 0f;
        return level(w, z);
    }

    /** Prepara le quote dei lati: va fatto prima di ogni altra cosa, il bosco ci si appoggia. */
    void prepare(World3D w) {
        far = near = new float[0];
        if (w.earth == null) return;
        int n = w.length + 2; far = new float[n]; near = new float[n];
        for (int z = 0; z < n; z++) {
            float a = 0f, q = 0f;
            for (int i = -4; i <= 3; i++) { float k = 4.5f - Math.abs(i + 0.5f); a += k * level(w, z + i); q += k; }
            far[z] = a / q;
            near[z] = (edge(w, z - 1) + edge(w, z)) * 0.5f;
            boolean l = hole(w, z - 1), r = hole(w, z);
            if (l != r) near[z] = 0f;                           // la conca è scavata fino in fondo a filo della sua parete
        }
    }
    static boolean hole(World3D w, int z) {
        if (w.slide != null && z >= w.slide.z0 && z < w.slide.s1) return true;
        for (Pool p : w.pools) if (z >= p.z0 && z < p.z1) return true;
        return false;
    }
    private static float at(float[] a, float z) {
        if (a.length == 0 || z <= 0f || z >= a.length - 1) return 0f;
        int i = (int) z; float t = z - i; return a[i] * (1 - t) + a[i + 1] * t;
    }

    /** Di quanto sale il terreno accanto al sentiero, a distanza d dal suo bordo. */
    float rise(float z, float d) {
        if (far.length == 0) return 0f;
        float a = at(near, z), b = at(far, z), t = Math.max(0f, Math.min(1f, d / 1.3f));
        return a + (b - a) * t * t * (3 - 2 * t);
    }

    // ------------------------------------------------------------------ terreno fermo

    /** Una casella di prato alta h, con le pareti di terra dove il vicino è più basso. */
    void cell(World3D w, int x, int z, int h) {
        float fx = x - w.HALF;
        top(s.mb(Scene3D.K_GRASS, z), fx, z, h, 1.05f);
        MeshBuilder d = s.mb(Scene3D.K_DIRT, z);
        side(w, d, fx, z, fx + 1, z, h, low(w, x, z - 1, h), 0, -1);
        side(w, d, fx + 1, z + 1, fx, z + 1, h, low(w, x, z + 1, h), 0, 1);
        if (x > 0) side(w, d, fx, z + 1, fx, z, h, low(w, x - 1, z, h), -1, 0);
        if (x + 1 < w.W) side(w, d, fx + 1, z, fx + 1, z + 1, h, low(w, x + 1, z, h), 1, 0);
    }
    private float low(World3D w, int x, int z, int h) { int n = Scene3D.vis(w, x, z); return n == World3D.PIT ? -7f : Math.min(h, n); }

    /** Prato piano a quota y. */
    private void top(MeshBuilder g, float fx, float z, float y, float k) {
        for (int sx = 0; sx < 2; sx++) for (int sz = 0; sz < 2; sz++) for (int q : new int[] {0, 1, 2, 0, 2, 3}) {
            float ax = fx + (sx + (q == 1 || q == 2 ? 1 : 0)) * 0.5f, az = z + (sz + (q >= 2 ? 1 : 0)) * 0.5f;
            s.lightAt(ax, az, 1f);
            g.colorf(s.lt[0] * k, s.lt[1] * k, s.lt[2] * k);
            g.vert(ax, y + s.bumpAt(ax, az), az, 0, 1, 0, ax * 0.5f, az * 0.5f);
        }
    }

    /** Parete di terra dal ciglio alto top giù fino a bottom, un po' irregolare, con la frangia d'erba in cima. */
    private void side(World3D w, MeshBuilder d, float ax, float az, float bx, float bz, float top, float bottom, float nx, float nz) {
        if (bottom >= top - 0.02f) return;
        wall(d, ax, az, bx, bz, top, top, bottom, nx, nz);
        for (int i = 0; i < 2; i++) {
            float t0 = i * 0.5f, t1 = t0 + 0.5f;
            s.fringeAt(ax + (bx - ax) * t0, az + (bz - az) * t0, ax + (bx - ax) * t1, az + (bz - az) * t1, nx, nz, top + 0.05f, 1.0f);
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
        if (w.earth == null) return;
        for (int z = 0; z < w.length; z++) for (int side = -1; side <= 1; side += 2) {
            int c = side < 0 ? 0 : w.W - 1, h = Scene3D.vis(w, c, z); if (h == World3D.PIT) continue;
            if (h != 0 && !w.earthAt(c, z)) h = 0;
            for (int i = 0; i < 2; i++) {
                float za = z + i * 0.5f, zb = za + 0.5f, ya = rise(za, 0f), yb = rise(zb, 0f), x = side * w.HALF;
                if (Math.abs(ya - h) < 0.02f && Math.abs(yb - h) < 0.02f) continue;
                MeshBuilder d = s.mb(Scene3D.K_DIRT, z);
                if (ya >= h && yb >= h) wall(d, x, za, x, zb, ya, yb, h, -side, 0); else wall(d, x, za, x, zb, h, h, Math.min(ya, yb) - 0.3f, side, 0);
            }
        }
        if (w.slide != null) floor(w, w.slide.z0, w.slide.s1);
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

    // ------------------------------------------------------------------ pezzi che si muovono

    /** La superficie d'erba da z0 a z1 larga quanto la buca, con la quota zero in cima; e sotto la terra, coi bordi strappati. */
    private Mesh[] sheet(World3D w, int z0, int z1, float thick, float oz) {
        MeshBuilder g = new MeshBuilder(), d = new MeshBuilder();
        float hw = w.HALF + 1.32f; int nx = 16, nz = (z1 - z0) * 2;
        for (int i = 0; i < nx; i++) for (int j = 0; j < nz; j++) for (int q : new int[] {0, 1, 2, 0, 2, 3}) {
            float x = -hw + 2 * hw * (i + (q == 1 || q == 2 ? 1 : 0)) / nx, z = z0 + (z1 - z0) * (j + (q >= 2 ? 1 : 0)) / (float) nz;
            s.lightAt(x, z, 1f); g.colorf(s.lt[0] * 1.05f, s.lt[1] * 1.05f, s.lt[2] * 1.05f);
            g.vert(x, s.bumpAt(x, z), z - oz, 0, 1, 0, x * 0.5f, z * 0.5f);
        }
        for (int i = 0; i < nx; i++) {                               // il taglio davanti: terra e radici che pendono
            float x0 = -hw + 2 * hw * i / nx, x1 = x0 + 2 * hw / nx;
            float b0 = -thick * (0.9f + 0.7f * Scene3D.vnoise(x0 * 1.3f, z0, 71)), b1 = -thick * (0.9f + 0.7f * Scene3D.vnoise(x1 * 1.3f, z0, 71));
            for (int e = 0; e < 2; e++) {
                float z = (e == 0 ? z0 : z1) - oz; float n = e == 0 ? -1 : 1;
                float ze = e == 0 ? z0 : z1; float[][] p = {{x0, s.bumpAt(x0, ze) + 0.012f}, {x1, s.bumpAt(x1, ze) + 0.012f}, {x1, b1}, {x0, b0}};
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
            float za = z0 + j * 0.5f, zb = za + 0.5f, ca = Scene3D.trailX(za), cb = Scene3D.trailX(zb), u0 = k / 4f, u1 = u0 + 0.25f;
            float[][] p = {{ca + (u0 * 2 - 1) * Scene3D.TRAIL_HW, za, u0}, {ca + (u1 * 2 - 1) * Scene3D.TRAIL_HW, za, u1}, {cb + (u1 * 2 - 1) * Scene3D.TRAIL_HW, zb, u1}, {cb + (u0 * 2 - 1) * Scene3D.TRAIL_HW, zb, u0}};
            for (int q : new int[] {0, 1, 2, 0, 2, 3}) { s.lightAt(p[q][0], p[q][1], 1f); t.colorf(s.lt[0] * 0.92f, s.lt[1] * 0.82f, s.lt[2] * 0.74f); t.vert(p[q][0], s.bumpAt(p[q][0], p[q][1]) + 0.025f, p[q][1] - oz, 0, 1, 0, p[q][2], p[q][1] * 0.5f); }
        }
        Mesh c = t.build(Img.R3_TRAIL, true, true); c.castShadow = false;
        return new Mesh[] {a, b, c};
    }

    void models(World3D w) {
        crustTop = crustDirt = slabTop = slabDirt = null; water = deep = null;
        if (w.slide != null) {
            Slide q = w.slide; Mesh[] a = sheet(w, q.z0, q.z1, 0.8f, 0f), b = sheet(w, q.z1, q.s1, Slide.UNDER, q.s1);
            crustTop = a[0]; crustDirt = a[1]; crustTrail = a[2]; slabTop = b[0]; slabDirt = b[1]; slabTrail = b[2];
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
                Pool p = w.pools.get(i); float hw = w.HALF + 1.9f; MeshBuilder b = new MeshBuilder(), c = new MeshBuilder();
                for (int z = p.z0; z < p.z1; z++) for (int k = 0; k < 8; k++) {
                    float x0 = -hw + 2 * hw * k / 8f, x1 = x0 + 2 * hw / 8f;
                    b.colorf(1f, 1f, 1f); b.quad(x0, 0, z, x1, 0, z, x1, 0, z + 1, x0, 0, z + 1, 0, 1, 0, x0 * 0.28f, z * 0.28f, x1 * 0.28f, (z + 1) * 0.28f);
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
        MeshBuilder b = new MeshBuilder(); b.colorf(1f, 1f, 1f); b.box(0, 0, 0.5f, 0.05f, 0.05f, 1f); zap = b.build(-1, false, false); zap.castShadow = false;
    }

    void draw(World3D w, Gfx3D g, float[] ident) {
        float[] m = new float[16];
        if (w.slide != null && crustTop != null) slide(w, g, m);
        for (int i = 0; i < w.pools.size(); i++) pool(w, w.pools.get(i), i, g, m);
        for (float[] z : w.zaps) {                                   // la scarica: spezzata viola dalla cassa al robot
            float t = z[3] / 0.35f; if (t >= 1f) continue;
            float x = z[0], y = z[1], zz = z[2]; int n = 6;
            for (int i = 1; i <= n; i++) {
                float u = i / (float) n, j = i == n ? 0f : 0.32f; int sd = (int) (z[3] * 40f) * 7 + i;
                float qx = z[0] + (w.px - z[0]) * u + j * (Scene3D.hash(sd, 1, 3) - 0.5f) * 2f, qy = z[1] + (w.py + 0.7f - z[1]) * u + j * (Scene3D.hash(sd, 2, 3) - 0.5f) * 2f, qz = z[2] + (w.pz - z[2]) * u + j * (Scene3D.hash(sd, 3, 3) - 0.5f) * 2f;
                float dx = qx - x, dy = qy - y, dz = qz - zz, h = (float) Math.sqrt(dx * dx + dz * dz), len = (float) Math.sqrt(h * h + dy * dy);
                Mat4.setIdentity(m); Mat4.translate(m, x, y, zz); Mat4.rotateY(m, (float) Math.atan2(dx, dz)); Mat4.rotateX(m, -(float) Math.atan2(dy, h)); Mat4.scale(m, 1.2f - t, 1.2f - t, len);
                g.draw(zap, m, 0.85f, 0.45f, 1f, 1, 1f);
                x = qx; y = qy; zz = qz;
            }
        }
    }

    private void slide(World3D w, Gfx3D g, float[] m) {
        Slide q = w.slide;
        if (q.s1 < w.pz - 14f || q.z0 > w.pz + 110f) return;
        float sh = q.phase == Slide.TREMOR ? 0.03f * (float) Math.sin(w.time * 70f) : 0f;
        if (q.phase <= Slide.TREMOR) {
            Mat4.setIdentity(m); Mat4.translate(m, 0, q.H + sh, 0);
            g.draw(crustTop, m, 1, 1, 1, 1, 0); g.draw(crustDirt, m, 1, 1, 1, 1, 0); g.draw(crustTrail, m, 1, 1, 1, 1, 0);
        } else {
            float t = q.phase == Slide.FALLING ? q.t : q.t + 1f;       // le zolle: cadono una dopo l'altra, si spaccano e spariscono nel fondo
            for (int i = 0; i < tint.length; i++) {
                float a = Scene3D.hash(i, 1, 51), b = Scene3D.hash(i, 2, 51), c = Scene3D.hash(i, 3, 51), u = t - 0.28f * a;
                float x = i % COLS - COLS / 2 + 0.5f, z = q.z0 + i / COLS + 0.5f, y = q.H, rest = 0.12f + 0.25f * b, end = (float) Math.sqrt((q.H - rest) * 2f / 30f);
                if (u > 0f) y = Math.max(rest, q.H - 15f * u * u);
                float k = u < end + 0.35f ? 1f : 1f - (u - end - 0.35f) / 0.5f; if (k <= 0.02f) continue;
                float turn = Math.max(0f, Math.min(u, end)) * 3.2f;
                Mat4.setIdentity(m); Mat4.translate(m, x, y - 0.4f * (1f - k), z); Mat4.rotateX(m, turn * (b - 0.5f)); Mat4.rotateZ(m, turn * (c - 0.5f)); Mat4.rotateY(m, 0.9f * (c - 0.5f) + (u > 0 ? turn * 0.3f * (a - 0.5f) : 0f)); float big = k * (1.08f + 0.22f * b); Mat4.scale(m, big, k, big);
                g.draw(clodTop, m, tint[i][0], tint[i][1], tint[i][2], 1, 0); g.draw(clodDirt, m, 1, 1, 1, 1, 0);
            }
        }
        Mat4.setIdentity(m); Mat4.translate(m, 0, q.H + (q.near < q.H - 0.01f || q.phase != Slide.TREMOR ? 0f : sh), q.s1);
        float len = q.s1 - q.z1, a = (float) Math.atan2(q.H - q.near, len);
        Mat4.rotateX(m, -a); Mat4.scale(m, 1f, 1f, 1f / (float) Math.cos(a));
        g.draw(slabTop, m, 1, 1, 1, 1, 0); g.draw(slabDirt, m, 1, 1, 1, 1, 0); g.draw(slabTrail, m, 1, 1, 1, 1, 0);
    }

    private void pool(World3D w, Pool p, int i, Gfx3D g, float[] m) {
        if (p.z1 < w.pz - 14f || p.z0 > w.pz + 90f) return;
        int n = 0;
        for (float[] e : p.sparks) {
            n++;
            float y = e[1] + 0.14f * (float) Math.sin(w.time * 1.7f + n), k = 1f, al = 0.42f;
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
            float b = w.time - q.thud;
            if (q.phase == Slide.DOWN && b < 0.9f) for (int i = 0; i < 22; i++) {
                float a = b / 0.9f;
                fx.add(FireFx.MIST, (i / 21f - 0.5f) * 7f, q.near + 0.1f + 0.5f * a, q.z1 - 0.2f - 1.1f * a * Scene3D.hash(i, 1, 63), 0.7f + 1.5f * a, 0.5f + 0.9f * a, Scene3D.hash(i, 2, 63), a, 0.62f * (1f - a));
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
            for (float[] e : p.sparks) if (e[3] < 0f) fx.add(FireFx.SPARK, e[0], e[1] + 0.2f, e[2], 1.9f, 1.9f, 0.5f, 0f, 0.55f + 0.2f * (float) Math.sin(w.time * 3f + e[2]));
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
