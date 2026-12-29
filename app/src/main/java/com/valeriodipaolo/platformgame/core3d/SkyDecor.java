package com.valeriodipaolo.platformgame.core3d;

import java.util.Random;

/**
 * Scenografia dei livelli del cielo (World3D.sights): acquedotti spezzati, menhir, alberi piegati dal vento, bandierine, bracieri,
 * cascate, isole sospese, stormi; e il tempo che cambia lungo la strada (World3D.weather): pioggia, buio, lampi lontani.
 */
final class SkyDecor {
    /** Fontana di marmo e oro: size = raggio della vasca. */
    static final float FOUNT = 14;
    static final float AQUEDUCT = 1, MENHIR = 2, TREE = 3, FLAGS = 4, BRAZIER = 5, FALL = 6, ISLE = 7, WALL = 9, FALLEN = 10,
            LIFT = 11 /* roccia che sale e scende: giro = escursione */,
            STUMP = 15 /* ceppo gigante che spunta dal lago: y = quota del taglio, size = raggio */, ORBIT = 12 /* masso in giostra: {.., centro x, y, centro z, grandezza, fase, raggio, giri al secondo x 2pi} */,
            FERRY = 13 /* masso traghetto: {.., x, y, z di partenza, grandezza, fase 0..1, x, y, z d'arrivo, periodo} */;
    private final Scene3D s;
    private final FireFx fx;
    private final Ridge ridge;
    private Mesh[] rock, cap;
    private Mesh flame;
    private final Mesh[] bow = new Mesh[1];
    private final Falls falls;
    private final float[] m = new float[16], at = new float[3];
    /** Quanto è brutto il tempo dove sta il robot (0 sereno, 1 bufera). */
    float gloom;

    SkyDecor(Scene3D s, FireFx fx, Ridge ridge) { this.s = s; this.fx = fx; this.ridge = ridge; falls = new Falls(s, fx); }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    void build(World3D w) {
        falls.clear();
        for (int i = 0; i < w.sights.size(); i++) {
            float[] d = w.sights.get(i);
            Random r = SkyProps.seed(w, i);
            float t = d[0];
            if (t == AQUEDUCT) aqueduct(d[1], d[2], d[3], d[4], SkyProps.tops(w, i, d[4], d[2]), r);
            else if (t == MENHIR) menhir(d[1], d[3], d[4], r);
            else if (t == TREE) tree(d[1], d[3], d[4], d[5], r);
            else if (t == ISLE && w.wood) { for (Solid o : w.props.solids) if (o.kind == Solid.ISLE && o.x == d[1] && o.z == d[3]) { s.wood.isle(w, o, r); if (d[4] > 3.2f && w.land != 2 && w.alp == 0) falls.isle(w, o, -1.5708f + (d[1] > 0 ? -1 : 1) * (0.25f + 0.55f * r.nextFloat()), r); break; } }
            else if (t == LIFT && w.wood) s.wood.crane(w, d);
            else if (t == ORBIT && w.wood) { if (d[5] == 0f && d.length > 8) s.wood.trestle(w, d); }
            else if (t == FLAGS) flags(d[1], d[3], d[4], r);
            else if (t == BRAZIER) brazier(d[1], d[3], r);
            else if (t == FOUNT) Eden.fountain(s, d[1], gy(d[1], d[3]), d[3], d[4]);
            else if (t == FALL) falls.cliff(w, d[1], d[2], d[3], d[4], r);
            else if (t == ISLE && d[4] > 3.2f && !w.ice()) for (Solid o : w.props.solids) if (o.kind == Solid.ISLE && o.x == d[1] && o.z == d[3]) {      // verso chi arriva, un po' dalla parte del sentiero
                falls.isle(w, o, -1.5708f + (d[1] > 0 ? -1 : 1) * (0.25f + 0.55f * r.nextFloat()), r);
                break;
            }
        }
    }

    private float gy(float x, float z) { return s.meshAt(x, z); }

    private void stone(MeshBuilder b, float x, float z, float t) { s.lightAt(x, z, 1f); if (s.lvl.eden) { t = 0.86f + 0.14f * t; b.colorf(t, t, t); return; } b.colorf(s.lt[0] * t * 1.3f, s.lt[1] * t * 1.27f, s.lt[2] * t * 1.22f); }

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
                if (s.lvl.eden) continue;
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
        if (s.lvl.wood) { s.wood.tree(x, y, z, h, r); return; }
        MeshBuilder tb = s.mb(Scene3D.K_TRUNK, z), cb = s.mb(Scene3D.K_CROWN, z);
        s.lightAt(x, z, 1f);
        boolean eden = s.lvl.eden;                                       // in paradiso sono in fiore: tronco chiaro, chioma rosa e bianca
        float[] bark = eden ? new float[] {s.lt[0] * 2.3f, s.lt[1] * 2.2f, s.lt[2] * 2.15f} : new float[] {s.lt[0] * 1.9f, s.lt[1] * 1.62f, s.lt[2] * 1.36f};
        int n = 9;
        float[][] c = new float[n][];
        float[] rad = new float[n];
        for (int i = 0; i < n; i++) {
            float v = i / (n - 1f);
            c[i] = new float[] {x + lean * v * v * h * 0.55f + 0.16f * (float) Math.sin(v * 7f + x), y - 0.2f + v * h * 0.78f, z + 0.35f * v * h * 0.3f + 0.12f * (float) Math.cos(v * 6f + z)};
            rad[i] = h * 0.055f * (1f - 0.75f * v) + (i == 0 ? h * 0.03f : 0f);
        }
        FoeModels.tube(tb, c, rad, 9, FoeModels.flat(bark));
        float[][] pal = eden ? new float[][] {{1.12f, 0.92f, 0.99f}, {1.15f, 1.08f, 1.09f}, {1.12f, 0.80f, 0.91f}, {1.15f, 1.0f, 1.03f}} : new float[][] {{1.25f, 0.62f, 0.26f}, {1.35f, 0.86f, 0.34f}, {1.05f, 0.42f, 0.22f}, {1.0f, 0.98f, 0.42f}};
        final int nb = eden ? 18 : 11;
        for (int k = 0; k < nb; k++) {
            float v = 0.42f + 0.58f * (k + r.nextFloat()) / nb;
            int i = Math.min(n - 2, (int) (v * (n - 1)));
            float[] a = c[i];
            float az = (lean > 0 ? 0f : 3.1416f) + (eden ? 6.28f : 2.6f) * (r.nextFloat() - 0.5f), ln = h * (0.20f + 0.26f * r.nextFloat()), bx = a[0] + ln * (float) Math.cos(az), bz = a[2] + ln * (float) Math.sin(az) * 0.8f, by = a[1] + ln * (0.15f + 0.35f * r.nextFloat());
            FoeModels.tube(tb, a[0], a[1], a[2], bx, by, bz, rad[i] * 0.55f, 0.012f, 5, FoeModels.flat(bark));
            float[] tc = pal[r.nextInt(4)];
            for (int q = 0; q < (eden ? 17 : 13); q++) {
                float f = 0.30f + 0.85f * r.nextFloat(), sz = h * (0.085f + 0.07f * r.nextFloat());
                s.leafCard(cb, a[0] + (bx - a[0]) * f + 0.13f * h * (r.nextFloat() - 0.5f), a[1] + (by - a[1]) * f + 0.10f * h * (r.nextFloat() - 0.35f), a[2] + (bz - a[2]) * f + 0.13f * h * (r.nextFloat() - 0.5f), sz, r.nextFloat() * 6.28f, -1.2f * r.nextFloat(), tc, 1.15f + 0.45f * r.nextFloat(), 0.9f);
            }
        }
    }

    /** Bandierine di preghiera su una corda tesa tra pali di legno: sbattono al vento. size = lunghezza. */
    private void flags(float x, float z0, float len, Random r) {
        float[][] col = s.lvl.eden ? new float[][] {{1.0f, 0.98f, 0.95f}, {1.0f, 0.74f, 0.26f}, {0.56f, 0.80f, 1.0f}, {1.0f, 0.62f, 0.74f}, {0.76f, 0.70f, 1.0f}} : new float[][] {{0.10f, 0.26f, 0.62f}, {0.86f, 0.84f, 0.78f}, {0.72f, 0.12f, 0.09f}, {0.12f, 0.42f, 0.20f}, {0.88f, 0.60f, 0.10f}};
        int spans = Math.max(1, Math.round(len / 5.5f)), k = 0;
        float px = 0, py = 0, pz = 0;
        for (int i = 0; i <= spans; i++) {
            float z = z0 + len * i / spans, xx = x + 0.35f * (r.nextFloat() - 0.5f), y = gy(xx, z);
            if (y < -3f) y = -3f;
            float h = Math.max(1.6f, 2.5f - Math.min(0f, y)) + 0.3f * r.nextFloat(), tx = xx + 0.12f * (r.nextFloat() - 0.5f);
            FoeModels.tube(s.mb(Scene3D.K_TRUNK, z), xx, y - 0.3f, z, tx, y + h, z, 0.055f, 0.035f, 7, FoeModels.flat(s.lvl.eden ? new float[] {2.6f, 2.5f, 2.4f} : new float[] {1.1f, 0.95f, 0.8f}));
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
            boolean trip = d[0] == ORBIT || d[0] == FERRY;
            if (trip) { SkyProps.travel(d, t, at); x = at[0]; y = at[1]; z = at[2]; }
            if (z < w.pz - 25f || z > w.pz + 170f) continue;
            if (w.wood) { if (d[0] == LIFT) s.wood.platform(g, w, d, x, y + SkyProps.lift(d[5], z, t), z, q); else if (trip) s.wood.platform(g, w, d, x, y, z, q); }
            else if (d[0] == ISLE || d[0] == LIFT || trip) {
                if (rock == null) { rock = new Mesh[12]; cap = new Mesh[12]; for (int i = 0; i < (w.eden ? 12 : 3); i++) if (w.eden) { float size = i % 6 < 3 ? 1.65f : 5.5f; rock[i] = Eden.isleBody(31 + i % 3 * 17, size, i >= 6); cap[i] = Eden.isleTop(31 + i % 3 * 17, size); rock[i].peek = cap[i].peek = true; } else { rock[i] = SkyfallScene.buildRock(31 + i * 17); cap[i] = SkyfallScene.buildCap(31 + i * 17); rock[i].peek = cap[i].peek = true; } }      // se copre il robot si apre attorno a lui
                int v = q % 3 + (w.eden ? (k > 3f ? 3 : 0) + (z - w.pz > (k > 3f ? 40f : 18f) ? 6 : 0) : 0);
                boolean step = true;                                         // ci si può salire: sta ferma
                float yy = d[0] == LIFT ? y + SkyProps.lift(d[5], z, t) : step ? y : y + 0.35f * (float) Math.sin(t * 0.45f + q);
                Mat4.setIdentity(m);
                Mat4.translate(m, x, yy, z);
                Mat4.rotateY(m, (d[0] == LIFT ? z : d[5]) + (step ? 0f : 0.05f * (float) Math.sin(t * 0.2f + q)));
                Mat4.scale(m, k, k * 1.35f, k);
                rock[v].snow = cap[v].snow = s.snowAt(z);
                g.draw(rock[v], m, 1.45f, 1.38f, 1.30f, 1, 0);
                g.draw(cap[v], m, 1.55f, 1.40f, 1.30f, 1, 0);
            } else if (d[0] == FOUNT && z < w.pz + 70f) Eden.water(fx, t, x, gy(x, z), z, k, q);
            else if (d[0] == BRAZIER && z < w.pz + 70f) {
                float yy = gy(x, z) + 1.15f;
                for (int i = 0; i < 7; i++) {
                    float life = 0.55f + 0.3f * Scene3D.hash(i, q, 231), u = t / life + Scene3D.hash(i, q, 232), c = (float) Math.floor(u), ag = u - c, h1 = Scene3D.hash(i + q * 7, (int) c, 233), h2 = Scene3D.hash(i + q * 7, (int) c, 234), sz = 0.75f * (1f - 0.35f * ag);
                    fx.add(FireFx.FLAME, x + (h1 - 0.5f) * 0.45f, yy + 0.25f + 0.75f * ag, z + (h2 - 0.5f) * 0.4f, sz, sz * 1.5f, h1 + 0.1f * i, ag, 0.95f);
                }
                for (int i = 0; i < 3; i++) { float u = t / 1.1f + i / 3f, ag = u - (float) Math.floor(u); fx.add(FireFx.SPARK, x + 0.4f * (float) Math.sin(u * 5f + i), yy + 0.6f + 1.9f * ag, z, 0.08f, 0.08f, 0.4f, ag, 1f - ag); }
            }
        }
        if (w.eden) Eden.bows(w, g, bow, m);
        for (int q = 0; q < w.drafts.size(); q++) draft(g, w.drafts.get(q), w, t, q);
        falls.draw(w, g);
        if (!w.wood) for (Solid s : w.props.trips) if (Math.abs(s.z - w.pz) < 40f) for (int i = 0; i < 5; i++) {        // brandelli di nuvola che il masso si trascina dietro
            float u = t / 1.7f + i / 5f + s.a, ag = u - (float) Math.floor(u), an = i * 2.4f + s.a * 9f;
            fx.add(FireFx.MIST, s.x + 0.7f * s.a * (float) Math.cos(an), s.y0 + s.dy - 0.9f * s.a - 0.7f * ag, s.z + 0.7f * s.a * (float) Math.sin(an), 1.1f + 1.1f * ag, 0.6f + 0.6f * ag, Scene3D.hash(i, 3, 271), 0.2f + 0.7f * ag, 0.34f * (float) Math.sin(3.1416f * ag));
        }
        if (!w.wood) for (Solid s : w.props.lifts) if (Math.abs(s.z - w.pz) < 45f) for (int i = 0; i < 7; i++) {        // sotto le rocce-ascensore l'aria spinge
            float u = t * 1.3f + i / 7f, ag = u - (float) Math.floor(u), an = i * 2.4f + (float) Math.floor(u);
            fx.add(FireFx.MIST, s.x + 0.6f * (float) Math.cos(an), s.y0 + s.dy - 0.6f - 2.6f * (1f - ag), s.z + 0.6f * (float) Math.sin(an), 0.5f, 1.5f, i * 0.13f, 0.4f, 0.55f * ag * (1f - ag) * 4f);
        }
        weather(w);
    }

    private Mesh gale;

    /** Nastri d'aria che salgono avvitandosi su una colonna di raggio e altezza 1: lo shader del tornado ci fa correre i fili verso l'alto. */
    private void buildGale() {
        MeshBuilder b = new MeshBuilder();
        final int n = 22;
        for (int k = 0; k < 13; k++) {
            float a0 = k * 2.39996f, r0 = k < 9 ? 0.86f + 0.14f * Scene3D.hash(k, 1, 411) : 0.45f + 0.2f * Scene3D.hash(k, 1, 411), y0 = -0.10f + 0.28f * Scene3D.hash(k, 2, 411), hh = 0.80f + 0.25f * Scene3D.hash(k, 3, 411), wd = 0.15f + 0.09f * Scene3D.hash(k, 4, 411), tw = 0.9f + 0.5f * Scene3D.hash(k, 5, 411);
            for (int i = 0; i < n; i++) for (int[] v : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                float t = (i + v[0]) / (float) n, a = a0 + t * tw + (v[1] - 0.5f) * wd * 2f, r = r0 * (0.92f + 0.10f * t);
                b.vert(r * (float) Math.cos(a), y0 + hh * t, r * (float) Math.sin(a), (float) Math.cos(a), 0.2f, (float) Math.sin(a), v[1], t * 0.80f);
            }
        }
        gale = b.build(-1, true, true);
        gale.castShadow = false; gale.spec = FireFx.TWIST; gale.shine = 1f;
    }

    /**
     * Corrente ascensionale: una colonna larga di nastri d'aria azzurri che salgono, zolle di terra e foglie sollevate, e alla quota del
     * sentiero un anello di sassi che gira sospeso attorno alla bocca. Da vicino e da lontano si capisce dove saltare.
     */
    private void draft(Gfx3D g, float[] d, World3D w, float t, int q) {
        float x = d[0], z = d[1], rx = d[2], rz = d[4], top = d[3], bot = -6.5f, H = top - bot + 1.0f, far = z - w.pz;
        if (far < -14f || far > 75f) return;
        if (gale == null) buildGale();
        for (int k = 0; k < 2; k++) {
            Mat4.setIdentity(m);
            Mat4.translate(m, x, bot, z);
            Mat4.scale(m, rx * (k == 0 ? 1f : 0.72f), H, rz * (k == 0 ? 1f : 0.72f));
            Mat4.rotateY(m, (k == 0 ? -0.5f : -0.8f) * t + k * 1.3f);
            g.draw(gale, m, 0f, 0.3f + 0.35f * k + 0.1f * q, 1f, k == 0 ? 0.62f : 0.5f, 1);
        }
        if (rock != null && !w.eden) for (int i = 0; i < 20; i++) {                             // zolle: otto salgono nella colonna, dodici girano attorno alla bocca
            boolean ring = i >= 8;
            float h1 = Scene3D.hash(i, q, 412), u = h1 + t * (0.20f + 0.08f * h1), c = (float) Math.floor(u), ag = u - c, an, y, k, rr;
            if (ring) { an = 6.283f * (i - 8) / 12f + t * 0.75f; rr = 1.02f + 0.06f * h1; y = 0.25f + 0.28f * (float) Math.sin(t * 1.3f + i * 1.9f); k = 0.17f + 0.13f * h1; }
            else { an = 6.283f * Scene3D.hash(i, (int) c, 413) + 2.2f * ag; rr = 0.25f + 0.6f * Scene3D.hash(i, (int) c, 414); y = bot + 1f + (H - 1f) * ag; k = (0.13f + 0.12f * h1) * Math.min(1f, Math.min(ag * 6f, (1f - ag) * 6f)); }
            if (k < 0.02f) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, x + rx * rr * (float) Math.cos(an), y, z + rz * rr * (float) Math.sin(an));
            Mat4.rotateY(m, t * (1.2f + h1) + i); Mat4.rotateZ(m, 0.35f * (float) Math.sin(t * 1.7f + i));
            Mat4.scale(m, k, k * 0.9f, k);
            g.draw(rock[i % 3], m, 1.35f, 1.28f, 1.2f, 1, 0);
            g.draw(cap[i % 3], m, 1.55f, 1.40f, 1.30f, 1, 0);
        }
        int n = far < 35f ? 46 : 22;
        for (int i = 0; i < n; i++) {                                               // foglie risucchiate in alto
            float h1 = Scene3D.hash(i, q, 355), u = h1 + t * (0.34f + 0.16f * h1), c = (float) Math.floor(u), ag = u - c, an = 6.283f * Scene3D.hash(i, (int) c, 356) + 4f * ag, r = 0.35f + 0.65f * Scene3D.hash(i, (int) c, 357), sz = 0.20f + 0.14f * h1;
            fx.add(w.eden ? FireFx.PETAL : FireFx.ASH, x + rx * r * (float) Math.cos(an), bot + H * ag, z + rz * r * (float) Math.sin(an), sz, sz, h1, ag * 2f, 0.95f);
        }
        for (int i = 0; i < 26; i++) {                                              // scie luminose veloci, il verso della spinta
            float h1 = Scene3D.hash(i, q, 351), u = h1 + t * (0.75f + 0.35f * h1), c = (float) Math.floor(u), ag = u - c, an = 6.283f * Scene3D.hash(i, (int) c, 353), r = (float) Math.sqrt(Scene3D.hash(i, (int) c, 354));
            fx.add(FireFx.SPARK, x + rx * r * (float) Math.cos(an), bot + H * ag, z + rz * r * (float) Math.sin(an), 0.10f, 2.2f, h1, 0f, 0.9f * Math.min(1f, Math.min(ag * 6f, (1f - ag) * 5f)));
        }
        float sg = x < 0 ? -1f : 1f;
        for (int i = 0; i < 16; i++) {                                              // dal ciglio l'aria tira le foglie nella colonna
            float h1 = Scene3D.hash(i, q, 359), u = h1 + t * 0.6f, c = (float) Math.floor(u), ag = u - c, zz = z + (Scene3D.hash(i, (int) c, 360) - 0.5f) * 1.8f * rz, x0 = sg * 0.8f, x1 = x - sg * rx * 0.3f, sz = 0.18f + 0.10f * h1;
            fx.add(w.eden ? FireFx.PETAL : FireFx.ASH, x0 + (x1 - x0) * ag, Math.max(0.3f, w.groundY + 0.3f) + 0.5f * h1 + 1.8f * ag * ag, zz + (z - zz) * ag * 0.4f, sz, sz, h1, ag * 2f, 0.95f * Math.min(1f, ag * 6f));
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
        if (w.ice()) {                                                           // in vetta nevica: fiocchi di traverso, nella bufera quasi orizzontali
            n = Math.round(60 + 170 * gloom);
            for (int i = 0; i < n; i++) {
                float sp = 0.22f + 0.35f * gloom, u = t * sp * (0.7f + 0.6f * Scene3D.hash(i, 4, 268)) + Scene3D.hash(i, 1, 261), c = (float) Math.floor(u), ag = u - c, dr = 2f + 15f * gloom, sz = 0.055f + 0.07f * Scene3D.hash(i, 6, 269);
                float x = w.px + 24f * (Scene3D.hash(i, (int) c, 262) - 0.5f) + dr * (ag - 0.5f) + 0.4f * (float) Math.sin(ag * 9f + i), z = w.pz - 4f + 20f * Scene3D.hash(i, (int) c, 263);
                fx.add(FireFx.SPARK, x, w.py + 7f - 9f * ag, z, sz * (1f + 1.5f * gloom), sz, 0.5f, 0f, (0.45f + 0.35f * gloom) * Math.min(1f, 5f * ag * (1f - ag) + 0.2f));
            }
        } else for (int i = 0; i < n; i++) {                                           // pioggia di traverso
            float u = t * 1.9f + Scene3D.hash(i, 1, 261), c = (float) Math.floor(u), ag = u - c, x = w.px + 22f * (Scene3D.hash(i, (int) c, 262) - 0.5f) + 2.2f * ag, z = w.pz - 3f + 20f * Scene3D.hash(i, (int) c, 263);
            fx.add(FireFx.SPARK, x, w.py + 7.5f - 10.5f * ag, z, 0.045f, 1.15f, 0.5f, 0f, 0.34f * gloom);
        }
        for (int i = 0; i < 16; i++) {                                           // brandelli di nube che corrono sul crinale
            float u = t * 0.16f + i / 16f, ag = u - (float) Math.floor(u), z = w.pz + 3f + 46f * Scene3D.hash(i, 2, 264), y = 0.4f + 2.6f * Scene3D.hash(i, 3, 265) + Math.max(0f, w.groundY), sz = 5f + 4f * Scene3D.hash(i, 4, 266);
            fx.add(FireFx.MIST, -22f + 44f * ag, y, z, sz, sz * 0.5f, Scene3D.hash(i, 5, 267), 0.35f, 0.42f * gloom * (float) Math.sin(3.1416f * ag));
        }
    }
}
