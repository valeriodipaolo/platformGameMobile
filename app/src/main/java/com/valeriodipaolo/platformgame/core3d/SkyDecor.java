package com.valeriodipaolo.platformgame.core3d;

import java.util.Random;

/**
 * Scenografia dei livelli del cielo (World3D.sights): acquedotti spezzati, menhir, alberi piegati dal vento, bandierine, bracieri,
 * cascate, isole sospese, stormi; e il tempo che cambia lungo la strada (World3D.weather): pioggia, buio, lampi lontani.
 */
final class SkyDecor {
    static final float AQUEDUCT = 1, MENHIR = 2, TREE = 3, FLAGS = 4, BRAZIER = 5, FALL = 6, ISLE = 7, BIRDS = 8, WALL = 9, FALLEN = 10,
            LIFT = 11 /* roccia che sale e scende: giro = escursione */;
    private final Scene3D s;
    private final FireFx fx;
    private final Ridge ridge;
    private Mesh[] rock, cap;
    private Mesh bird, flame, veil;
    private final float[] m = new float[16];
    /** Quanto è brutto il tempo dove sta il robot (0 sereno, 1 bufera). */
    float gloom;

    SkyDecor(Scene3D s, FireFx fx, Ridge ridge) { this.s = s; this.fx = fx; this.ridge = ridge; }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    void build(World3D w) {
        for (int i = 0; i < w.sights.size(); i++) {
            float[] d = w.sights.get(i);
            Random r = SkyProps.seed(w, i);
            float t = d[0];
            if (t == AQUEDUCT) aqueduct(d[1], d[2], d[3], d[4], SkyProps.tops(w, i, d[4], d[2]), r);
            else if (t == MENHIR) menhir(d[1], d[3], d[4], r);
            else if (t == TREE) tree(d[1], d[3], d[4], d[5], r);
            else if (t == FLAGS) flags(d[1], d[3], d[4], r);
            else if (t == BRAZIER) brazier(d[1], d[3], r);
        }
    }

    private float gy(float x, float z) { return s.meshAt(x, z); }

    private void stone(MeshBuilder b, float x, float z, float t) { s.lightAt(x, z, 1f); b.colorf(s.lt[0] * t * 1.3f, s.lt[1] * t * 1.27f, s.lt[2] * t * 1.22f); }

    /** Fila di piloni con archi, alta y sopra il sentiero; qua e là è crollata. x = lato, size = lunghezza. */
    private void aqueduct(float x, float top, float z0, float len, float[] tops, Random r) {
        final float step = SkyProps.STEP, wd = 1.5f, dp = 1.25f;
        int n = tops.length - 1;
        for (int i = 0; i <= n; i++) {
            float z = z0 + i * step, xx = x;
            boolean arch = i > 0 && tops[i] == top && tops[i - 1] == top || i < n && tops[i] == top && tops[i + 1] == top;
            float y = arch ? top - 2.4f : tops[i];
            int row = 0;
            for (float yy = y; yy > -15f; row++) {                              // pilone a conci sfalsati, più largo in basso
                float h = yy > -6f ? 0.62f + 0.16f * r.nextFloat() : 1.6f, wide = 1f + 0.05f * Math.max(0f, y - yy) * 0.35f;
                MeshBuilder b = s.mb(Scene3D.K_STONE, z);
                for (int k = 0; k < 2; k++) {
                    stone(b, xx, z, 0.78f + 0.26f * r.nextFloat());
                    int mk = b.mark();
                    float sz = dp * wide * (row % 2 == 0 ? 0.62f : 0.38f), oz = k == 0 ? -(dp * wide - sz) / 2 : (dp * wide - (dp * wide - sz)) / 2;
                    float zs = k == 0 ? sz : dp * wide - sz;
                    b.roundBox(xx, yy - h / 2, z + oz, wd * wide * (0.97f + 0.05f * r.nextFloat()), h * 0.985f, zs * 0.985f, 0.05f, 63, 1);
                    b.rough(mk, 0.05f, 1.9f, 21 + row);
                }
                yy -= h;
            }
            if (i == n || tops[i] != top || tops[i + 1] != top) continue;
            // arco a cunei e, sopra, il canale
            float zc = z + step / 2, R = (step - dp) / 2, yb = top - 2.4f;
            int nv = 11;
            for (int k = 0; k < nv; k++) {
                float a = (k + 0.5f) * 3.14159f / nv, rr = R + 0.34f, vy = yb + (float) Math.sin(a) * rr * 0.92f, vz = zc - (float) Math.cos(a) * rr;
                MeshBuilder b = s.mb(Scene3D.K_STONE, vz);
                stone(b, xx, vz, 0.80f + 0.25f * r.nextFloat());
                int mk = b.mark();
                b.roundBox(xx, vy, vz, wd * 0.98f, 0.66f, 0.70f, 0.05f, 63, 1);
                b.rough(mk, 0.05f, 2.1f, 40 + k);
            }
            for (float q = 0; q < step; q += 1.04f) {
                float qz = z + q + 0.52f;
                MeshBuilder b = s.mb(Scene3D.K_STONE, qz);
                stone(b, xx, qz, 0.80f + 0.25f * r.nextFloat());
                int mk = b.mark();
                b.roundBox(xx, top - 0.32f, qz, wd * 1.12f, 0.62f, 1.03f, 0.05f, 63, 1);
                b.rough(mk, 0.06f, 1.8f, 60);
                if (r.nextFloat() < 0.6f) s.fringeAt(xx - wd * 0.56f, qz - 0.5f, xx - wd * 0.56f, qz + 0.5f, -1, 0, top, 0.9f);
                if (r.nextFloat() < 0.6f) s.fringeAt(xx + wd * 0.56f, qz + 0.5f, xx + wd * 0.56f, qz - 0.5f, 1, 0, top, 0.9f);
                if (r.nextFloat() < 0.5f) s.tuft(Scene3D.K_TUFT, xx + (r.nextFloat() - 0.5f), top - 0.03f, qz, 0.25f + 0.25f * r.nextFloat(), 3, 0.3f, r);
            }
        }
    }

    /** Pietra lunga piantata da mani antiche, inclinata. */
    private void menhir(float x, float z, float h, Random r) {
        float y = gy(x, z);
        if (y < -4f) return;
        MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
        s.lightAt(x, z, 1f);
        float t = 1.0f + 0.2f * r.nextFloat(), lx = 0.18f * (r.nextFloat() - 0.5f), lz = 0.18f * (r.nextFloat() - 0.5f);
        b.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
        final int seg = 16, rows = 9;
        float[][][] p = new float[rows + 1][seg + 1][];
        int sd = r.nextInt(900);
        for (int i = 0; i <= rows; i++) for (int j = 0; j <= seg; j++) {
            float v = i / (float) rows, a = j * 6.2832f / seg, ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            float rad = h * 0.17f * (1.15f - 0.55f * v * v) * (float) Math.sqrt(Math.max(0f, 1f - (float) Math.pow(v, 7)));
            rad *= 0.80f + 0.42f * Scene3D.vnoise(ca * 1.3f + 7f + v * 1.4f, sa * 1.3f + 7f, sd) + 0.10f * Scene3D.vnoise(ca * 4f + 7f, sa * 4f + 7f + v * 6f, sd + 1);
            p[i][j] = new float[] {x + lx * v * h + rad * ca * 1.25f, y - 0.4f + v * (h + 0.4f), z + lz * v * h + rad * sa * 0.75f, j * 3f / seg, v * h * 0.55f};
        }
        skin(b, p, rows, seg);
        for (int k = 0; k < 5; k++) { float a = r.nextFloat() * 6.283f; s.tuft(Scene3D.K_TUFT, x + 0.3f * h * 0.6f * (float) Math.cos(a), y - 0.02f, z + 0.3f * h * 0.5f * (float) Math.sin(a), 0.25f + 0.2f * r.nextFloat(), 3, 0.3f, r); }
    }

    /** Pelle di una superficie a righe e colonne, con le normali medie. */
    private static void skin(MeshBuilder b, float[][][] p, int rows, int seg) {
        for (int i = 0; i < rows; i++) for (int j = 0; j < seg; j++) for (int[] q : new int[][] {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i, j}, {i + 1, j + 1}, {i + 1, j}}) {
            float[] v = p[q[0]][q[1]], A = p[Math.max(0, q[0] - 1)][q[1]], B = p[Math.min(rows, q[0] + 1)][q[1]], C = p[q[0]][(q[1] - 1 + seg) % seg], D = p[q[0]][(q[1] + 1) % seg];
            float ux = B[0] - A[0], uy = B[1] - A[1], uz = B[2] - A[2], vx = D[0] - C[0], vy = D[1] - C[1], vz = D[2] - C[2];
            float nx = vy * uz - vz * uy, ny = vz * ux - vx * uz, nz = vx * uy - vy * ux, l = -((float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-9f);
            b.vert(v[0], v[1], v[2], nx / l, ny / l, nz / l, v[3], v[4]);
        }
    }

    /** Albero solitario che il vento ha piegato: tronco contorto, rami tutti da una parte, chioma rada color ruggine. */
    private void tree(float x, float z, float h, float lean, Random r) {
        float y = gy(x, z);
        if (y < -4f) return;
        MeshBuilder tb = s.mb(Scene3D.K_TRUNK, z), cb = s.mb(Scene3D.K_CROWN, z);
        s.lightAt(x, z, 1f);
        float[] bark = {s.lt[0] * 1.9f, s.lt[1] * 1.62f, s.lt[2] * 1.36f};
        int n = 9;
        float[][] c = new float[n][];
        float[] rad = new float[n];
        for (int i = 0; i < n; i++) {
            float v = i / (n - 1f);
            c[i] = new float[] {x + lean * v * v * h * 0.55f + 0.16f * (float) Math.sin(v * 7f + x), y - 0.2f + v * h * 0.78f, z + 0.35f * v * h * 0.3f + 0.12f * (float) Math.cos(v * 6f + z)};
            rad[i] = h * 0.055f * (1f - 0.75f * v) + (i == 0 ? h * 0.03f : 0f);
        }
        FoeModels.tube(tb, c, rad, 9, FoeModels.flat(bark));
        float[][] pal = {{1.25f, 0.62f, 0.26f}, {1.35f, 0.86f, 0.34f}, {1.05f, 0.42f, 0.22f}, {1.0f, 0.98f, 0.42f}};
        for (int k = 0; k < 11; k++) {
            float v = 0.42f + 0.58f * (k + r.nextFloat()) / 11f;
            int i = Math.min(n - 2, (int) (v * (n - 1)));
            float[] a = c[i];
            float az = (lean > 0 ? 0f : 3.1416f) + 2.6f * (r.nextFloat() - 0.5f), ln = h * (0.20f + 0.26f * r.nextFloat()), bx = a[0] + ln * (float) Math.cos(az), bz = a[2] + ln * (float) Math.sin(az) * 0.8f, by = a[1] + ln * (0.15f + 0.35f * r.nextFloat());
            FoeModels.tube(tb, a[0], a[1], a[2], bx, by, bz, rad[i] * 0.55f, 0.012f, 5, FoeModels.flat(bark));
            float[] tc = pal[r.nextInt(4)];
            for (int q = 0; q < 13; q++) {
                float f = 0.30f + 0.85f * r.nextFloat(), sz = h * (0.085f + 0.07f * r.nextFloat());
                s.leafCard(cb, a[0] + (bx - a[0]) * f + 0.13f * h * (r.nextFloat() - 0.5f), a[1] + (by - a[1]) * f + 0.10f * h * (r.nextFloat() - 0.35f), a[2] + (bz - a[2]) * f + 0.13f * h * (r.nextFloat() - 0.5f), sz, r.nextFloat() * 6.28f, -1.2f * r.nextFloat(), tc, 1.15f + 0.45f * r.nextFloat(), 0.9f);
            }
        }
    }

    /** Bandierine di preghiera su una corda tesa tra pali di legno: sbattono al vento. size = lunghezza. */
    private void flags(float x, float z0, float len, Random r) {
        float[][] col = {{0.10f, 0.26f, 0.62f}, {0.86f, 0.84f, 0.78f}, {0.72f, 0.12f, 0.09f}, {0.12f, 0.42f, 0.20f}, {0.88f, 0.60f, 0.10f}};
        int spans = Math.max(1, Math.round(len / 5.5f)), k = 0;
        float px = 0, py = 0, pz = 0;
        for (int i = 0; i <= spans; i++) {
            float z = z0 + len * i / spans, xx = x + 0.35f * (r.nextFloat() - 0.5f), y = gy(xx, z);
            if (y < -3f) y = -3f;
            float h = Math.max(1.6f, 2.5f - Math.min(0f, y)) + 0.3f * r.nextFloat(), tx = xx + 0.12f * (r.nextFloat() - 0.5f);
            FoeModels.tube(s.mb(Scene3D.K_TRUNK, z), xx, y - 0.3f, z, tx, y + h, z, 0.055f, 0.035f, 7, FoeModels.flat(new float[] {1.1f, 0.95f, 0.8f}));
            if (i > 0) {
                int n = Math.max(6, Math.round((z - pz) / 0.42f));
                float lx = 0, ly = 0, lz = 0;
                for (int q = 0; q <= n; q++) {
                    float t = q / (float) n, cx = px + (tx - px) * t, cz = pz + (z - pz) * t, cy = py + (y + h - 0.08f - py) * t - 0.55f * 4f * t * (1 - t);
                    if (q > 0) {
                        FoeModels.tube(s.mb(Scene3D.K_PROP, cz), lx, ly, lz, cx, cy, cz, 0.011f, 0.011f, 4, FoeModels.flat(new float[] {0.5f, 0.42f, 0.32f}));
                        float[] c = col[k++ % 5];
                        MeshBuilder b = s.mb(Scene3D.K_PROP, cz);
                        float fade = 0.85f + 0.4f * r.nextFloat(), dn = 0.32f, za = lz + 0.05f, zb = cz - 0.05f, bl = 0.14f + 0.10f * r.nextFloat();
                        for (int[] v : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                            float dy = v[1] == 0 ? 0f : -dn, sh = (v[1] == 0 ? 1f : 0.86f) * fade;
                            b.colorf(c[0] * sh, c[1] * sh, c[2] * sh);
                            b.sway(v[1] == 0 ? 0f : 1.2f);
                            b.vert((v[0] == 0 ? lx : cx) + (v[1] == 0 ? 0f : bl), (v[0] == 0 ? ly : cy) + dy, v[0] == 0 ? za : zb, -0.8f, 0.45f, -0.3f, 0.5f, 0.5f);
                        }
                        b.sway(0);
                    }
                    lx = cx; ly = cy; lz = cz;
                }
            }
            px = tx; py = y + h - 0.08f; pz = z;
        }
    }

    private void brazier(float x, float z, Random r) {
        float y = gy(x, z);
        MeshBuilder b = s.mb(Scene3D.K_STONE, z);
        stone(b, x, z, 0.85f);
        int mk = b.mark();
        b.cylinder(x, y - 0.2f, y + 0.75f, z, 0.30f, 0.22f, 14, false, false);
        b.cylinder(x, y + 0.75f, y + 1.05f, z, 0.24f, 0.50f, 16, false, false);
        b.cylinder(x, y + 1.05f, y + 1.14f, z, 0.52f, 0.52f, 16, true, false);
        b.rough(mk, 0.035f, 2.6f, 5);
        s.atmos.lamps.add(new float[] {x, y + 1.7f, z, 1.5f});
    }

    /** Un concio dei muri diroccati (SkyProps.BLOCK). */
    void block(float[] p) {
        MeshBuilder b = s.mb(Scene3D.K_STONE, p[3]);
        stone(b, p[1], p[3], p[7]);
        int mk = b.mark();
        b.roundBox(p[1], p[2] + s.bumpAt(p[1], p[3]), p[3], p[4], p[5], p[6], 0.06f, 63, 1);
        b.rough(mk, 0.05f, 2.2f, 70);
    }

    // ------------------------------------------------------------------ cose che si muovono

    void draw(World3D w, Gfx3D g) {
        float t = w.time;
        for (int q = 0; q < w.sights.size(); q++) {
            float[] d = w.sights.get(q);
            float x = d[1], y = d[2], z = d[3], k = d[4];
            if (z < w.pz - 25f || z > w.pz + 170f) continue;
            if (d[0] == ISLE || d[0] == LIFT) {
                if (rock == null) { rock = new Mesh[3]; cap = new Mesh[3]; for (int i = 0; i < 3; i++) { rock[i] = SkyfallScene.buildRock(31 + i * 17); cap[i] = SkyfallScene.buildCap(31 + i * 17); } }
                int v = q % 3;
                boolean step = k < 2.6f;                                    // piccola: ci si salta sopra, sta ferma
                float yy = d[0] == LIFT ? y + SkyProps.lift(d[5], z, t) : step ? y : y + 0.35f * (float) Math.sin(t * 0.45f + q);
                Mat4.setIdentity(m);
                Mat4.translate(m, x, yy, z);
                Mat4.rotateY(m, (d[0] == LIFT ? z : d[5]) + (step ? 0f : 0.05f * (float) Math.sin(t * 0.2f + q)));
                Mat4.scale(m, k, k * 1.35f, k);
                g.draw(rock[v], m, 1.45f, 1.38f, 1.30f, 1, 0);
                g.draw(cap[v], m, 1.55f, 1.40f, 1.30f, 1, 0);
                if (k > 3.2f && z < w.pz + 95f) fall(g, x + k * 0.35f * (float) Math.cos(d[5] * 3f), yy + 0.28f * k, z - k * 0.80f, 0.20f * k, 10f + 1.4f * k, 0f, t, q, 6);
            } else if (d[0] == FALL && z < w.pz + 80f) fall(g, x, y, z, k, d[5], x > 0 ? 0.75f : -0.75f, t, q, 9);
            else if (d[0] == BIRDS) birds(g, x, y, z, k, t, q);
            else if (d[0] == BRAZIER && z < w.pz + 70f) {
                float yy = gy(x, z) + 1.15f;
                for (int i = 0; i < 7; i++) {
                    float life = 0.55f + 0.3f * Scene3D.hash(i, q, 231), u = t / life + Scene3D.hash(i, q, 232), c = (float) Math.floor(u), ag = u - c, h1 = Scene3D.hash(i + q * 7, (int) c, 233), h2 = Scene3D.hash(i + q * 7, (int) c, 234), sz = 0.75f * (1f - 0.35f * ag);
                    fx.add(FireFx.FLAME, x + (h1 - 0.5f) * 0.45f, yy + 0.25f + 0.75f * ag, z + (h2 - 0.5f) * 0.4f, sz, sz * 1.5f, h1 + 0.1f * i, ag, 0.95f);
                }
                for (int i = 0; i < 3; i++) { float u = t / 1.1f + i / 3f, ag = u - (float) Math.floor(u); fx.add(FireFx.SPARK, x + 0.4f * (float) Math.sin(u * 5f + i), yy + 0.6f + 1.9f * ag, z, 0.08f, 0.08f, 0.4f, ag, 1f - ag); }
            }
        }
        for (int q = 0; q < w.drafts.size(); q++) draft(w.drafts.get(q), w, t, q);
        for (Solid s : w.props.lifts) if (Math.abs(s.z - w.pz) < 45f) for (int i = 0; i < 7; i++) {        // sotto le rocce-ascensore l'aria spinge
            float u = t * 1.3f + i / 7f, ag = u - (float) Math.floor(u), an = i * 2.4f + (float) Math.floor(u);
            fx.add(FireFx.MIST, s.x + 0.6f * (float) Math.cos(an), s.y0 + s.dy - 0.6f - 2.6f * (1f - ag), s.z + 0.6f * (float) Math.sin(an), 0.5f, 1.5f, i * 0.13f, 0.4f, 0.55f * ag * (1f - ag) * 4f);
        }
        weather(w);
    }

    /** Corrente ascensionale: strie d'aria che corrono verso l'alto, foglie risucchiate, un anello di nebbia al piede. */
    private void draft(float[] d, World3D w, float t, int q) {
        float x = d[0], z = d[1], R = d[2], top = d[3], bot = -4.5f, H = top - bot + 1.2f;
        if (z < w.pz - 12f || z > w.pz + 60f) return;
        for (int i = 0; i < 54; i++) {
            float h1 = Scene3D.hash(i, q, 351), u = h1 + t * (0.55f + 0.35f * Scene3D.hash(i, q, 352)), c = (float) Math.floor(u), ag = u - c, an = 6.283f * Scene3D.hash(i, (int) c, 353) + 1.6f * ag, r = R * (0.25f + 0.75f * Scene3D.hash(i, (int) c, 354)), fade = Math.min(1f, Math.min(ag * 5f, (1f - ag) * 4f));
            fx.add(FireFx.MIST, x + r * (float) Math.cos(an), bot + H * ag, z + r * (float) Math.sin(an), 0.42f, 3.0f, h1, 0.4f, 0.95f * fade);
            if (i % 3 == 0) fx.add(FireFx.SPARK, x + r * (float) Math.cos(an + 1f), bot + H * ag, z + r * (float) Math.sin(an + 1f), 0.07f, 1.5f, h1, ag, 0.85f * fade);
        }
        for (int i = 0; i < 12; i++) {
            float h1 = Scene3D.hash(i, q, 355), u = h1 + t * 0.42f, c = (float) Math.floor(u), ag = u - c, an = 6.283f * h1 + 7f * ag, r = R * 0.8f, sz = 0.14f + 0.10f * h1;
            fx.add(FireFx.ASH, x + r * (float) Math.cos(an), bot + H * ag, z + r * (float) Math.sin(an), sz, sz, h1, ag * 2f, 0.9f);
        }
        for (int i = 0; i < 9; i++) { float an = i * 0.698f + t * 1.8f; fx.add(FireFx.MIST, x + R * (float) Math.cos(an), top + 0.2f, z + R * (float) Math.sin(an), 0.9f, 0.35f, i * 0.1f, 0.4f, 0.45f); }
    }

    /** Cascata: un velo d'acqua che corre e si sfilaccia (lo dipinge lo shader, FireFx.WATER) e il pulviscolo dove si perde nelle nuvole. */
    private void fall(Gfx3D g, float x, float y, float z, float wide, float drop, float face, float t, int q, int n) {
        if (veil == null) {
            MeshBuilder b = new MeshBuilder();
            for (int i = 0; i < 10; i++) {                                      // un filo curva in fuori appena lascia il ciglio
                float a = i / 10f, c = (i + 1) / 10f;
                float za = -0.9f * (float) Math.sqrt(a), zb = -0.9f * (float) Math.sqrt(c), wa = 0.5f + 0.35f * a, wb = 0.5f + 0.35f * c;
                float[][] p = {{-wa, -a, za, 0, a}, {wa, -a, za, 1, a}, {wb, -c, zb, 1, c}, {-wb, -c, zb, 0, c}};
                for (int k : new int[] {0, 1, 2, 0, 2, 3}) b.vert(p[k][0], p[k][1], p[k][2], 0, 0, -1, p[k][3], p[k][4]);
            }
            veil = b.build(-1, true, true);
            veil.castShadow = false; veil.spec = FireFx.WATER; veil.shine = 1f;
        }
        Mat4.setIdentity(m);
        Mat4.translate(m, x, y, z);
        Mat4.rotateY(m, face);
        Mat4.scale(m, wide, drop, 1f);
        g.draw(veil, m, drop / 10f, Scene3D.hash(q, 1, 241), wide, 1, 1);
        for (int i = 0; i < n; i++) {
            float u = t / 1.3f + (i + Scene3D.hash(i, q, 241)) / n, ag = u - (float) Math.floor(u), h1 = Scene3D.hash(i, q, 242) - 0.5f, sz = wide * (0.9f + 1.5f * ag);
            fx.add(FireFx.MIST, x + h1 * wide * (1.4f + ag), y - drop * (0.80f + 0.12f * h1) + 1.0f * ag, z - 0.9f - 0.6f * ag, sz, sz * 0.9f, Scene3D.hash(i, q, 243), 0.25f + 0.5f * ag, 0.8f * (1f - ag));
        }
    }

    /** Stormo a V che attraversa il cielo sotto l'orizzonte. */
    private void birds(Gfx3D g, float x, float y, float z, float n, float t, int q) {
        if (bird == null) {
            MeshBuilder b = new MeshBuilder();
            float[][] v = {{0, 0, 0.32f}, {0.05f, 0.03f, 0}, {0, 0, -0.30f}, {-0.05f, 0.03f, 0}, {1.0f, 0.10f, -0.22f}, {0.52f, 0.12f, 0.12f}, {0.42f, 0.08f, -0.12f}, {-1.0f, 0.10f, -0.22f}, {-0.52f, 0.12f, 0.12f}, {-0.42f, 0.08f, -0.12f}};
            int[][] f = {{0, 1, 3}, {1, 2, 3}, {1, 5, 6}, {5, 4, 6}, {3, 9, 8}, {8, 9, 7}};
            for (int[] a : f) for (int i : a) { float c = i == 4 || i == 7 ? 0.14f : 0.92f; b.colorf(c, c, c * 1.02f); b.vert(v[i][0], v[i][1], v[i][2], 0, 1, 0, 0.5f, 0.5f); }
            bird = b.build(-1, false, true);
            bird.castShadow = false;
        }
        float sp = 3.2f, span = 70f, cx = ((t * sp + q * 23f) % span) - span / 2;
        if (q % 2 == 1) cx = -cx;
        for (int i = 0; i < (int) n; i++) {
            int side = (i + 1) / 2 * (i % 2 == 0 ? 1 : -1);
            float dir = q % 2 == 1 ? -1 : 1, bx = x + cx - dir * Math.abs(side) * 1.3f, bz = z + side * 1.15f, fl = (float) Math.sin(t * 6.5f + i * 0.9f), by = y + 0.35f * (float) Math.sin(t * 0.7f + i) + 0.10f * fl;
            Mat4.setIdentity(m);
            Mat4.translate(m, bx, by, bz);
            Mat4.rotateY(m, dir * 1.57f);
            Mat4.scale(m, 0.85f - 0.12f * fl, 1f + 5.5f * fl, 0.85f);
            g.draw(bird, m, 1, 1, 1, 1, 0.1f);
        }
    }

    // ------------------------------------------------------------------ il tempo

    /** Lampi dentro le nuvole lontane quando il cielo è cupo. */
    float distant(World3D w) {
        gloom = w.weather == null ? 0f : Scene3D.nodes(w.weather, w.pz);
        if (gloom < 0.15f) return 0f;
        float t = w.time, c = (float) Math.floor(t / 2.3f), a = t - c * 2.3f, st = Scene3D.hash((int) c, 3, 251) * 1.4f;
        if (Scene3D.hash((int) c, 5, 252) > 0.75f || a < st) return 0f;
        a -= st;
        return gloom * 0.42f * (a < 0.06f ? 1f : a < 0.12f ? 0.2f : Math.max(0f, 0.9f - (a - 0.12f) * 3f));
    }

    private void weather(World3D w) {
        if (gloom < 0.05f) return;
        float t = w.time;
        int n = Math.round(150 * gloom);
        for (int i = 0; i < n; i++) {                                           // pioggia di traverso
            float u = t * 1.9f + Scene3D.hash(i, 1, 261), c = (float) Math.floor(u), ag = u - c, x = w.px + 22f * (Scene3D.hash(i, (int) c, 262) - 0.5f) + 2.2f * ag, z = w.pz - 3f + 20f * Scene3D.hash(i, (int) c, 263);
            fx.add(FireFx.SPARK, x, w.py + 7.5f - 10.5f * ag, z, 0.045f, 1.15f, 0.5f, 0f, 0.34f * gloom);
        }
        for (int i = 0; i < 16; i++) {                                           // brandelli di nube che corrono sul crinale
            float u = t * 0.16f + i / 16f, ag = u - (float) Math.floor(u), z = w.pz + 3f + 46f * Scene3D.hash(i, 2, 264), y = 0.4f + 2.6f * Scene3D.hash(i, 3, 265) + Math.max(0f, w.groundY), sz = 5f + 4f * Scene3D.hash(i, 4, 266);
            fx.add(FireFx.MIST, -22f + 44f * ag, y, z, sz, sz * 0.5f, Scene3D.hash(i, 5, 267), 0.35f, 0.42f * gloom * (float) Math.sin(3.1416f * ag));
        }
    }
}
