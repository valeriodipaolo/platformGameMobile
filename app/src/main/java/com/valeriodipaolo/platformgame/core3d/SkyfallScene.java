package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/**
 * Disegno della caduta dal cielo: la camera sta sopra il robot e guarda in giù, verso il mare e l'isola lontanissima che
 * cresce man mano; strati di nuvole da attraversare, scie di velocità, isolotti sospesi (che vanno in frantumi), aquile e girotondi di angioletti,
 * gemme e gettone; vicino all'isola il paracadute e l'atterraggio sul bersaglio.
 */
final class SkyfallScene {
    private Mesh sea, lagoon, island, beach, target, trunks, fronds, bush, stones, streak, gem, coin, canopy, cords;
    private Mesh[] rockMesh, rockTop;
    /** Nuvole a fette di quota: ogni fetta è una mesh, dalla più bassa alla più alta; slabY = quota della cima. */
    private Mesh[] slab, veil;
    private float[] slabY;
    private static final float SLAB = 20f, PITCH = 1.14f;
    private final HeroModel hero = new HeroModel();
    private final FoeModels foes = new FoeModels();
    private final FoeEagle eagle = new FoeEagle();
    private final Cherub cherub = new Cherub();
    private Mesh wellRock, wellTop;
    private final FireFx fx = new FireFx();
    private Mesh funnel, heart, gale;
    private final float[] view = new float[16], proj = new float[16], m = new float[16], m2 = new float[16];
    private float camX, camZ, camY, lastT = -1;
    private boolean init;

    private void build(Skyfall s) {
        MeshBuilder b = new MeshBuilder();
        final float r = 4200f, st = r / 18f, S1 = 1800f, S2 = 120f;                   // la veduta aerea (tools/gen_arcipelago.py): tutto l'arcipelago, e da vicino l'isola
        for (int i = 0; i < 1296; i++) {                             // a caselle (precisione); coordinate sempre sopra -1, se no MeshBuilder le trasla e le onde non combaciano
            float x = -r + (i % 36) * st, z = -r + (i / 36) * st;
            b.quad(x, -0.05f, z, x + st, -0.05f, z, x + st, -0.05f, z + st, x, -0.05f, z + st, 0, 1, 0, x / S1 + 0.5f, (z + st) / S1 + 0.5f, (x + st) / S1 + 0.5f, z / S1 + 0.5f);
        }
        sea = b.build(Img.R3S_ISLES, false, true);
        sea.castShadow = false; sea.spec = FireFx.OCEAN; sea.shine = S1;
        b = new MeshBuilder();
        for (float x = -60f; x < 60f; x += 15f) for (float z = -60f; z < 60f; z += 15f)
            b.quad(x, 0, z, x + 15f, 0, z, x + 15f, 0, z + 15f, x, 0, z + 15f, 0, 1, 0, x / S2 + 0.5f, (z + 15f) / S2 + 0.5f, (x + 15f) / S2 + 0.5f, z / S2 + 0.5f);
        lagoon = b.build(Img.R3S_ISLE, true, true);
        lagoon.castShadow = false; lagoon.spec = FireFx.OCEAN; lagoon.shine = S2;
        island = buildIsland();
        beach = buildBeach();
        target = buildTarget();
        buildPlants();
        buildClouds(s.clouds, s.top);
        b = new MeshBuilder();
        b.colorf(1f, 1f, 1f);
        b.box(0, 0, 0, 0.025f, 1f, 0.025f);
        streak = b.build(-1, true, true);
        streak.castShadow = false;
        b = new MeshBuilder().color(46, 214, 204);
        b.bipyramid(0, 0, 0, 0.36f, 0.64f, 6);
        gem = b.build(-1, false, true);
        gem.spec = 0.9f;
        gem.shine = 60f;
        coin = CoinModel.build();
        buildFunnel();
        canopy = buildChute();
        cords = buildCords();
        rockMesh = new Mesh[4];
        for (int i = 0; i < 4; i++) rockMesh[i] = buildRock(31 + i * 17);
        rockTop = new Mesh[4];
        for (int i = 0; i < 4; i++) rockTop[i] = buildCap(31 + i * 17);
        MeshBuilder[] wl = well(77); wellRock = wl[0].build(Img.R3H_ROCK, false, true); wellRock.spec = 0.07f; wellRock.shine = 14f; wellTop = wl[1].build(Img.R3H_TURF, false, true); wellTop.spec = 0.05f; wellTop.shine = 10f;
        for (Mesh[] a : new Mesh[][] {rockMesh, rockTop, {wellRock, wellTop}}) for (Mesh q : a) q.peek = true;      // non coprono mai il robot, e svaniscono appena superate
        foes.s4().sky = true;
        foes.s4().tilt = PITCH;
    }

    // ------------------------------------------------------------------ modelli

    /** Raggio della costa dell'isola d'arrivo (la stessa formula di tools/gen_arcipelago.py). */
    private static float coast(double a) {
        return (float) (21.5 + 1.6 * Math.sin(2 * a + 0.6) + 1.1 * Math.sin(3 * a + 2.1) + 0.7 * Math.sin(5 * a + 4.0));
    }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    /** Quota dell'isola: piana al centro (dove si atterra, uguale a prima), poi la spiaggia scende in acqua. */
    private static float ground(float x, float z) {
        float r = (float) Math.hypot(x, z), R = coast(Math.atan2(z, x)), F = Skyfall.ISLE_R, H = Skyfall.ISLE_Y;
        if (r <= F) return H + 0.6f * (1 - (r / F) * (r / F));
        float dune = 0.35f * (Scene3D.vnoise(x * 0.35f, z * 0.35f, 5) - 0.5f) * sm((r - F) / 2f);
        if (r <= R + 1f) return (H + 0.05f) * (1f - sm((r - F) / (R + 1f - F))) + dune * (1f - sm((r - R + 1.5f) / 2.5f)) - 0.05f;
        return -0.05f - 0.3f * (r - R - 1f);
    }

    /** Un pezzo di terreno a raggiera, da r0 a r1(angolo); trama in piano, normali dalla pendenza vera. */
    private static void terrain(MeshBuilder b, int rings, int n, float up, boolean grass, float uv, float cr, float cg, float cb) {
        for (int i = 0; i < rings; i++) for (int j = 0; j < n; j++) {
            float[][] q = new float[4][];
            for (int k = 0; k < 4; k++) {
                double a = 2 * Math.PI * (j + (k == 1 || k == 2 ? 1 : 0)) / n;
                float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                float R = grass ? 13.2f + 3.4f * Scene3D.vnoise(ca * 3f + 9f, sa * 3f + 9f, 7) + 1.2f * Scene3D.vnoise(ca * 11f + 9f, sa * 11f + 9f, 8) : coast(a) + 3f;
                float r = R * (float) Math.pow((i + (k >= 2 ? 1 : 0)) / (float) rings, grass ? 0.8 : 0.6), x = r * ca, z = r * sa;
                q[k] = new float[] {x, ground(x, z) + (grass && r < 4.3f ? -0.15f : up), z};      // sotto la piazzola il prato sta più basso
            }
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float x = q[k][0], z = q[k][2], e = 0.3f, nx = ground(x - e, z) - ground(x + e, z), nz = ground(x, z - e) - ground(x, z + e), l = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
                float t = 0.70f + 0.32f * Scene3D.vnoise(x * 0.22f, z * 0.22f, 9) + 0.28f * Scene3D.vnoise(x * 0.9f, z * 0.9f, 10), wet = grass ? 1f : 1f - 0.35f * sm((0.55f - q[k][1]) / 0.5f);      // la battigia bagnata è più scura
                b.colorf(cr * t * wet, cg * t * wet, cb * t * wet);
                b.vert(x, q[k][1], z, nx / l, 2 * e / l, nz / l, x / uv, z / uv);
            }
        }
    }

    private static Mesh buildIsland() {
        MeshBuilder b = new MeshBuilder();
        terrain(b, 18, 96, 0.07f, true, 4.4f, 0.80f, 0.74f, 0.66f);
        Mesh m = b.build(Img.R3J_GRASS, false, true);
        m.castShadow = false; m.spec = 0.05f; m.shine = 10f;
        return m;
    }

    private static Mesh buildBeach() {
        MeshBuilder b = new MeshBuilder();
        terrain(b, 26, 96, 0f, false, 3.2f, 1.02f, 0.96f, 0.86f);
        Mesh m = b.build(Img.R3J_SAND, false, true);
        m.castShadow = false;
        return m;
    }

    /** Bersaglio d'atterraggio: una piazzola di pietra con i cerchi dipinti, consumati dal sole e dalla salsedine. */
    private static Mesh buildTarget() {
        MeshBuilder b = new MeshBuilder();
        final float y = Skyfall.ISLE_Y + 0.66f;
        final int n = 72, rings = 22;
        for (int i = 0; i < rings; i++) for (int j = 0; j < n; j++) {
            float[][] q = new float[4][];
            for (int k = 0; k < 4; k++) {
                double a = 2 * Math.PI * (j + (k == 1 || k == 2 ? 1 : 0)) / n;
                float r = 4.4f * (i + (k >= 2 ? 1 : 0)) / rings;
                q[k] = new float[] {r * (float) Math.cos(a), r * (float) Math.sin(a)};
            }
            float rm = 4.4f * (i + 0.5f) / rings;
            int band = rm < 0.9f ? 0 : rm < 2f ? 1 : rm < 3.1f ? 2 : rm < 4.15f ? 3 : 4;
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float x = q[k][0], z = q[k][1], worn = 0.55f * sm((Scene3D.vnoise(x * 1.9f + 5f, z * 1.9f + 5f, 12) - 0.45f) * 4f);
                float[] p = band == 4 ? new float[] {0.8f, 0.78f, 0.74f} : (band & 1) == 0 ? new float[] {1.05f, 0.22f, 0.16f} : new float[] {1.4f, 1.38f, 1.32f};
                b.colorf(p[0] + (0.85f - p[0]) * worn, p[1] + (0.82f - p[1]) * worn, p[2] + (0.76f - p[2]) * worn);
                b.vert(x, y, z, 0, 1, 0, x / 2.2f, z / 2.2f);
            }
        }
        b.colorf(0.7f, 0.68f, 0.64f);
        for (int j = 0; j < n; j++) {
            double a0 = 2 * Math.PI * j / n, a1 = 2 * Math.PI * (j + 1) / n;
            float c0 = (float) Math.cos(a0) * 4.4f, s0 = (float) Math.sin(a0) * 4.4f, c1 = (float) Math.cos(a1) * 4.4f, s1 = (float) Math.sin(a1) * 4.4f;
            b.quad(c0, y - 0.35f, s0, c1, y - 0.35f, s1, c1, y, s1, c0, y, s0, c0 / 4.4f, 0, s0 / 4.4f, j / 6f, 0.2f, (j + 1) / 6f, 0f);
        }
        Mesh m = b.build(Img.R3H_MARBLE, false, true);
        m.castShadow = false; m.spec = 0.05f; m.shine = 12f;
        return m;
    }

    /** Palme vere, cespugli e ciuffi al margine del prato, scogli sulla riva. */
    private void buildPlants() {
        MeshBuilder tb = new MeshBuilder(), pb = new MeshBuilder(), gb = new MeshBuilder(), rb = new MeshBuilder();
        Random r = new Random(9);
        float[] one = {0.62f, 0.62f, 0.55f};
        for (int k = 0; k < 15; k++) {
            double a = 2 * Math.PI * (k + 0.7f * r.nextFloat()) / 15;
            float d = 8.5f + r.nextFloat() * 7.5f, x = (float) Math.cos(a) * d, z = (float) Math.sin(a) * d;
            Scene3D.palm(tb, pb, one, x, ground(x, z) - 0.1f, z, 3.8f + 2.6f * r.nextFloat(), r);
        }
        for (int k = 0; k < 900; k++) {
            double a = 2 * Math.PI * r.nextFloat();
            float d = k < 300 ? 5f + 9f * r.nextFloat() : 12.5f + 4f * r.nextFloat(), x = (float) Math.cos(a) * d, z = (float) Math.sin(a) * d, y = ground(x, z) - 0.03f, h = 0.25f + 0.5f * r.nextFloat() * r.nextFloat() + (k >= 300 ? 0.15f : 0f), rot = 3.14f * r.nextFloat(), t = 0.75f + 0.4f * r.nextFloat();
            for (int q = 0; q < 3; q++) {
                float cx = (float) Math.cos(rot + q * 1.047f) * h * 0.8f, cz = (float) Math.sin(rot + q * 1.047f) * h * 0.8f;
                for (int v : new int[] {0, 1, 2, 0, 2, 3}) {
                    boolean top = v >= 2, rt = v == 1 || v == 2;
                    float c = top ? t : t * 0.6f;
                    b(gb, c, x + (rt ? cx : -cx), top ? y + h : y, z + (rt ? cz : -cz), rt ? 1 : 0, top ? 0 : 1, top ? 0.8f : 0f);
                }
            }
        }
        for (int k = 0; k < 34; k++) {
            double a = 2 * Math.PI * r.nextFloat();
            float R = coast(a), d = R - 2.5f + 4.5f * r.nextFloat(), x = (float) Math.cos(a) * d, z = (float) Math.sin(a) * d, q = 0.3f + 1.0f * r.nextFloat() * r.nextFloat(), t = 0.7f + 0.3f * r.nextFloat();
            rb.colorf(t, t * 0.97f, t * 0.92f);
            rb.rock(x, ground(x, z) + q * 0.1f, z, q * (0.9f + 0.4f * r.nextFloat()), q * (0.6f + 0.4f * r.nextFloat()), q * (0.9f + 0.4f * r.nextFloat()), 900 + k, 14, 9);
        }
        trunks = tb.build(Img.R3_BARK, false, true);
        fronds = pb.build(Img.R3J_FROND, false, true);
        fronds.cutout = true;
        bush = gb.build(Img.R3J_TUFT, false, true);
        bush.cutout = true; bush.castShadow = false;
        stones = rb.build(Img.R3H_ROCK, false, true);
        stones.spec = 0.12f; stones.shine = 20f;
    }

    private static void b(MeshBuilder gb, float c, float x, float y, float z, float u, float v, float sway) {
        gb.colorf(c, c, c); gb.sway(sway);
        gb.vert(x, y, z, 0, 1, 0, u, v);
        gb.sway(0);
    }

    // isolotto sospeso: un pezzo di montagna strappato via, con il prato sopra (raggio 1); bordo e fianchi dallo stesso rumore
    static float rim(double a, int seed) {
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        return 0.80f + 0.30f * Scene3D.vnoise(c * 1.6f + 7f, s * 1.6f + 7f, seed) + 0.10f * Scene3D.vnoise(c * 5f + 7f, s * 5f + 7f, seed + 1);
    }

    static float capY(float x, float z, int seed) {
        float d = (float) Math.hypot(x, z);
        return 0.30f + 0.16f * Scene3D.vnoise(x * 1.8f + 4f, z * 1.8f + 4f, seed + 2) + 0.06f * Scene3D.vnoise(x * 6f + 4f, z * 6f + 4f, seed + 3) - 0.10f * d * d * d;
    }

    static Mesh buildCap(int seed) {
        Mesh m = capMesh(seed).build(Img.R3H_TURF, false, true);
        m.spec = 0.05f; m.shine = 10f;
        return m;
    }

    static MeshBuilder capMesh(int seed) {
        MeshBuilder b = new MeshBuilder();
        final int n = 40, rings = 9;
        for (int i = 0; i < rings; i++) for (int j = 0; j < n; j++) {
            float[][] q = new float[4][];
            for (int k = 0; k < 4; k++) {
                double a = 2 * Math.PI * (j + (k == 1 || k == 2 ? 1 : 0)) / n;
                float r = rim(a, seed) * (i + (k >= 2 ? 1 : 0)) / rings, x = r * (float) Math.cos(a), z = r * (float) Math.sin(a);
                q[k] = new float[] {x, capY(x, z, seed), z};
            }
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float x = q[k][0], z = q[k][2], e = 0.04f, nx = capY(x - e, z, seed) - capY(x + e, z, seed), nz = capY(x, z - e, seed) - capY(x, z + e, seed), l = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
                b.colorf(0.62f, 0.70f, 0.66f);
                b.vert(x, q[k][1], z, nx / l, 2 * e / l, nz / l, x * 1.1f, z * 1.1f);
            }
        }
        return b;
    }

    /** L'isola col pozzo: come le altre, ma forata da parte a parte (raggio 1, foro Skyfall.HOLE). Roccia e prato. */
    private static MeshBuilder[] well(int seed) {
        MeshBuilder b = new MeshBuilder(), top = new MeshBuilder();
        final int n = 56, out = 12, in = 7, cap = 8; final float H = Skyfall.HOLE;
        float[][][] p = new float[out + in + 1][n + 1][];
        for (int j = 0; j <= n; j++) {
            double a = 2 * Math.PI * (j % n) / n; float ca = (float) Math.cos(a), sa = (float) Math.sin(a), R = rim(a, seed) + 0.06f, lip = H * (1.02f + 0.10f * Scene3D.vnoise(ca * 3f + 5f, sa * 3f + 5f, seed + 9)), foot = 0f;
            for (int i = 0; i <= out; i++) {                               // il fianco: dal bordo del prato giù fino alla bocca di sotto
                float t = i / (float) out, cr = 1f - Math.abs(2f * Scene3D.vnoise(ca * 2.6f + 9f, sa * 2.6f + t * 1.5f + 9f, seed + 4) - 1f), fine = Scene3D.vnoise(ca * 7f + 9f, sa * 7f + t * 9f + 9f, seed + 5);
                float r = lip + (R - lip) * (float) Math.pow(1f - t, 0.55) * (1f + (0.36f * (cr - 0.6f) + 0.2f * (fine - 0.5f)) * sm(t * 6f)), y = i == 0 ? capY(R * ca, R * sa, seed) + 0.01f : capY(R * ca, R * sa, seed) - 1.15f * t * (0.8f + 0.4f * cr);
                p[i][j] = new float[] {r * ca, y, r * sa, (float) (j / (double) n * 5), t * 1.6f}; foot = y;
            }
            float brow = capY(lip * ca, lip * sa, seed) - 0.02f;
            for (int i = 1; i <= in; i++) {                                // la canna del pozzo, dal basso alla bocca
                float t = i / (float) in, r = lip * (1f + 0.07f * (Scene3D.vnoise(ca * 6f + 9f, sa * 6f + t * 7f + 9f, seed + 6) - 0.5f) * (i == in ? 0f : 1f));
                p[out + i][j] = new float[] {r * ca, foot + (brow - foot) * t, r * sa, (float) (j / (double) n * 3), t * 1.4f};
            }
        }
        for (int i = 0; i < out + in; i++) for (int j = 0; j < n; j++) {
            int[][] o = {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i, j}, {i + 1, j + 1}, {i + 1, j}};
            for (int f = 0; f < 2; f++) {
                float[] A = p[o[f * 3][0]][o[f * 3][1]], B = p[o[f * 3 + 1][0]][o[f * 3 + 1][1]], D = p[o[f * 3 + 2][0]][o[f * 3 + 2][1]];
                float ux = B[0] - A[0], uy = B[1] - A[1], uz = B[2] - A[2], vx = D[0] - A[0], vy = D[1] - A[1], vz = D[2] - A[2];
                float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-9f, side = nx * A[0] + nz * A[2];
                if (i < out ? side - 0.3f * ny < 0 : side > 0) l = -l;      // fuori la normale guarda fuori, nel pozzo guarda l'asse
                for (float[] v : new float[][] {A, B, D}) {
                    float c = i < out ? 1.05f - 0.35f * (v[4] / 1.6f) : 0.35f + 0.45f * (v[4] / 1.4f);
                    b.colorf(c, c * 0.97f, c * 0.93f); b.vert(v[0], v[1], v[2], nx / l, ny / l, nz / l, v[3], v[4]);
                }
            }
        }
        for (int i = 0; i < cap; i++) for (int j = 0; j < n; j++) {
            float[][] q = new float[4][];
            for (int k = 0; k < 4; k++) {
                int jj = (j + (k == 1 || k == 2 ? 1 : 0)) % n; double a = 2 * Math.PI * jj / n; float ca = (float) Math.cos(a), sa = (float) Math.sin(a), R = rim(a, seed) + 0.06f, lip = H * (1.02f + 0.10f * Scene3D.vnoise(ca * 3f + 5f, sa * 3f + 5f, seed + 9));
                float r = lip + (R - lip) * (i + (k >= 2 ? 1 : 0)) / cap; q[k] = new float[] {r * ca, capY(r * ca, r * sa, seed), r * sa};
            }
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float x = q[k][0], z = q[k][2], e = 0.04f, nx = capY(x - e, z, seed) - capY(x + e, z, seed), nz = capY(x, z - e, seed) - capY(x, z + e, seed), l = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
                top.colorf(0.62f, 0.70f, 0.66f); top.vert(x, q[k][1], z, nx / l, 2 * e / l, nz / l, x * 1.6f, z * 1.6f);
            }
        }
        return new MeshBuilder[] {b, top};
    }

    static Mesh buildRock(int seed) {
        Mesh m = rockMesh(seed).build(Img.R3H_ROCK, false, true);
        m.spec = 0.07f; m.shine = 14f;
        return m;
    }

    static MeshBuilder rockMesh(int seed) {
        MeshBuilder b = new MeshBuilder();
        final int n = 40, rings = 12;
        float[][][] p = new float[rings + 1][n + 1][];
        for (int i = 0; i <= rings; i++) for (int j = 0; j <= n; j++) {
            double a = 2 * Math.PI * (j % n) / n;
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a), t = i / (float) rings, R = rim(a, seed);
            float cr = 1f - Math.abs(2f * Scene3D.vnoise(ca * 2.6f + 9f, sa * 2.6f + t * 1.5f + 9f, seed + 4) - 1f), fine = Scene3D.vnoise(ca * 7f + 9f, sa * 7f + t * 9f + 9f, seed + 5);
            float r = R * (float) Math.pow(1f - t, 0.62) * (1f + (0.42f * (cr - 0.6f) + 0.22f * (fine - 0.5f)) * sm(t * 6f));
            float y = i == 0 ? capY(R * ca, R * sa, seed) + 0.01f : capY(R * ca, R * sa, seed) - 1.75f * t * (0.75f + 0.5f * cr);
            p[i][j] = new float[] {r * ca, y, r * sa, (float) (j / (double) n * 4), t * 1.9f};
        }
        for (int i = 0; i < rings; i++) for (int j = 0; j < n; j++) {
            int[][] o = {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i, j}, {i + 1, j + 1}, {i + 1, j}};
            for (int f = 0; f < 2; f++) {
                float[] A = p[o[f * 3][0]][o[f * 3][1]], B = p[o[f * 3 + 1][0]][o[f * 3 + 1][1]], D = p[o[f * 3 + 2][0]][o[f * 3 + 2][1]];
                float ux = B[0] - A[0], uy = B[1] - A[1], uz = B[2] - A[2], vx = D[0] - A[0], vy = D[1] - A[1], vz = D[2] - A[2];
                float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-9f;
                if (nx * A[0] + nz * A[2] - 0.3f * ny < 0) l = -l;
                for (float[] v : new float[][] {A, B, D}) {
                    float c = 1.05f - 0.35f * (v[4] / 1.9f);
                    b.colorf(c, c * 0.97f, c * 0.93f);
                    b.vert(v[0], v[1], v[2], nx / l, ny / l, nz / l, v[3], v[4]);
                }
            }
        }
        return b;
    }

    /**
     * Le nuvole: cumuli volumetrici visti da sopra (tools/gen_nubi.py), quadri rivolti alla telecamera, che in caduta guarda sempre con
     * la stessa inclinazione. Quattro coltri fitte da attraversare, qualche nuvola sparsa tra l'una e l'altra, e un mare rado di cumuli
     * bassi con un varco sopra l'isola. Quelle che passano davanti alla zona di gioco sono velate: ostacoli e gemme si vedono sempre.
     */
    private void buildClouds(java.util.List<Float> clouds, float top) {
        Random r = new Random(48);
        java.util.ArrayList<float[]> all = new java.util.ArrayList<>();
        for (float cy : clouds) for (int i = 0; i < 46; i++) {
            float a = 6.283f * r.nextFloat(), d = 8f + 190f * (float) Math.sqrt(r.nextFloat());
            all.add(new float[] {(float) Math.cos(a) * d, cy + 24f * (r.nextFloat() - 0.5f), (float) Math.sin(a) * d * 0.9f + 40f, 26f + 40f * r.nextFloat()});
        }
        for (float y = top - 60f; y > 220f; y -= 7f + 6f * r.nextFloat()) {
            float s = 24f + 34f * r.nextFloat(), side = r.nextBoolean() ? 1 : -1, x = side * (s + 20f + 130f * r.nextFloat());
            all.add(new float[] {x, y, -30f + 190f * r.nextFloat(), s});
        }
        for (int i = 0; i < 210; i++) {
            float a = 6.283f * r.nextFloat(), d = 130f + 820f * (float) Math.sqrt(r.nextFloat());
            all.add(new float[] {(float) Math.cos(a) * d, 84f + 40f * r.nextFloat(), (float) Math.sin(a) * d, 34f + 62f * r.nextFloat()});
        }
        final float sp = (float) Math.sin(PITCH), cp = (float) Math.cos(PITCH);
        int n = (int) (top / SLAB) + 1;
        slab = new Mesh[n]; veil = new Mesh[n]; slabY = new float[n];
        for (int k = 0; k < n; k++) {
            java.util.ArrayList<float[]> in = new java.util.ArrayList<>();
            for (float[] c : all) if ((int) (c[1] / SLAB) == k) in.add(c);
            slabY[k] = (k + 1) * SLAB;
            if (in.isEmpty()) continue;
            java.util.Collections.sort(in, new java.util.Comparator<float[]>() {                // dal più lontano al più vicino lungo lo sguardo
                @Override public int compare(float[] a, float[] b) { return Float.compare(a[1] * sp - a[2] * cp, b[1] * sp - b[2] * cp); }
            });
            MeshBuilder full = new MeshBuilder(), thin = new MeshBuilder();
            for (float[] c : in) {
                int cell = r.nextInt(4);
                float u0 = (cell % 2) * 0.5f + 0.002f, u1 = u0 + 0.496f, v0 = (cell / 2) * 0.5f + 0.002f, v1 = v0 + 0.496f, w = c[3];
                if (r.nextBoolean()) { float q = u0; u0 = u1; u1 = q; }
                MeshBuilder b = Math.abs(c[0]) < w * 0.9f + 15f && Math.abs(c[2]) < w * 0.45f + 18f ? thin : full;
                float t = 0.78f + 0.12f * r.nextFloat();
                b.colorf(t, t * 0.985f, t * 0.98f);
                b.quad(c[0] - w, c[1] - w * cp, c[2] - w * sp, c[0] + w, c[1] - w * cp, c[2] - w * sp, c[0] + w, c[1] + w * cp, c[2] + w * sp, c[0] - w, c[1] + w * cp, c[2] + w * sp, 0, sp, -cp, u0, v0, u1, v1);
            }
            slab[k] = cloudMesh(full); veil[k] = cloudMesh(thin);
        }
    }

    /** Vela a spicchi rossi e bianchi: ogni spicchio si gonfia tra due cuciture, l'orlo è festonato e in cima c'è il foro. */
    private static Mesh buildChute() {
        MeshBuilder b = new MeshBuilder();
        final int gores = 16, per = 6, rings = 14;
        for (int i = 0; i < rings; i++) for (int j = 0; j < gores * per; j++) {
            float[][] q = {chute(i, rings, j, gores, per), chute(i, rings, j + 1, gores, per), chute(i + 1, rings, j + 1, gores, per), chute(i + 1, rings, j, gores, per)};
            boolean red = (j / per) % 2 == 0;
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float[] v = q[k], n = {v[0] * 0.5f, v[1] * 2f, v[2] * 0.5f};
                float e = v[3], a = v[4], l = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]) + 1e-6f;
                float side = (e - 0.5f) * 0.9f * v[5];                                   // la tela gira attorno al rigonfiamento
                float nx = n[0] / l - (float) Math.sin(a) * side, nz = n[2] / l + (float) Math.cos(a) * side, ny = n[1] / l;
                float ln = (float) Math.sqrt(nx * nx + ny * ny + nz * nz), seam = 1f - 0.45f * (float) Math.pow(Math.abs(e * 2f - 1f), 10), t = seam * (0.92f + 0.12f * Scene3D.vnoise(v[0] * 2f + 9f, v[2] * 2f + 9f, 14));
                if (red) b.colorf(0.74f * t, 0.13f * t, 0.09f * t); else b.colorf(0.88f * t, 0.85f * t, 0.78f * t);
                b.vert(v[0], v[1], v[2], nx / ln, ny / ln, nz / ln, 0.5f, 0.5f);
            }
        }
        Mesh m = b.build(-1, false, true);
        m.spec = 0.10f; m.shine = 16f;
        return m;
    }

    /** Punto della vela: x, y, z, posizione nello spicchio 0..1, angolo, quanto è gonfio lì. */
    private static float[] chute(int i, int rings, int j, int gores, int per) {
        float t = 0.05f + 0.95f * i / rings, e = (j % per) / (float) per, bulge = (float) Math.sin(Math.PI * e), sw = sm(t * 1.6f);
        double a = 2 * Math.PI * j / (gores * per), p = Math.PI * 0.54 * t;
        float r = 2.6f * (float) Math.sin(p) * (1f + 0.055f * bulge * sw), y = 1.45f * (float) Math.cos(p) + 0.10f * bulge * sw * t - (i == rings ? 0.02f : 0f);
        if (i == rings) y += 0.16f * bulge;                                      // orlo festonato: tra due cordini risale
        return new float[] {r * (float) Math.cos(a), y, r * (float) Math.sin(a), e, (float) a, sw};
    }

    private static Mesh buildCords() {
        MeshBuilder b = new MeshBuilder();
        b.color(60, 60, 64);
        for (int j = 0; j < 16; j++) {
            double a = 2 * Math.PI * j / 16;
            float ex = (float) Math.cos(a) * 2.6f, ez = (float) Math.sin(a) * 2.6f;
            FoeModels.tube(b, ex, 0, ez, (ez > 0 ? 0.25f : -0.25f) * (ex > 0 ? 1 : -1), -2.6f, 0, 0.012f, 0.012f, 4, FoeModels.flat(FoeModels.rgb(60, 60, 64)));
        }
        Mesh m = b.build(-1, false, true);
        m.castShadow = false;
        return m;
    }

    // ------------------------------------------------------------------ disegno

    void render(World3D w, Gfx3D g, float aspect) {
        Skyfall s = w.sky;
        if (sea == null) build(s);
        float dt = lastT < 0 ? 1f : Math.max(0f, Math.min(0.1f, s.time - lastT));
        lastT = s.time;
        // la camera segue il robot solo in parte: spostandosi lo si vede andare per lo schermo (il campo è largo poco più dell'isola)
        float tx = s.x * 0.5f, tz = s.z * 0.5f;
        if (!init) { camX = tx; camZ = tz; camY = s.y; init = true; }
        float k = 1f - (float) Math.exp(-dt * 6f);
        camX += (tx - camX) * k;
        camZ += (tz - camZ) * k;
        camY = s.y;
        // in caduta libera la camera guarda quasi a picco; sotto il paracadute si abbassa dietro il robot per l'atterraggio
        float low = s.chuteT >= 0 ? Math.min(1f, s.chuteT / 3f) : 0f;
        if (s.landed) low = 1f;
        float eyeUp = 10f - 3.5f * low, back = 5.5f + 2.5f * low, ahead = 5.5f - 2.5f * low, down = 14f - 6f * low;
        Mat4.lookAt(view, camX, camY + eyeUp, camZ - back, camX, camY - down, camZ + ahead);
        Mat4.perspective(proj, 60f, aspect, 0.3f, 5200f);
        float alt = Math.max(0f, s.y);
        float fogEnd = 300f + alt * 1.1f;                              // il mare si vede anche da altissimo, velato
        fx.clear();
        g.begin(view, proj, 0.70f, 0.71f, 0.80f, 60f + alt * 0.3f, fogEnd, 0.55f);
        g.grade(0.86f, 0.80f, 0.77f);
        float rx = s.x, ry = s.y + 0.6f, rz = s.z;                        // dove sta il robot visto dalla camera: ciò che lo coprirebbe si apre (Mesh.peek)
        MOOD[20] = view[0] * rx + view[4] * ry + view[8] * rz + view[12]; MOOD[21] = view[1] * rx + view[5] * ry + view[9] * rz + view[13]; MOOD[22] = view[2] * rx + view[6] * ry + view[10] * rz + view[14]; MOOD[23] = -1e6f;
        g.mood(MOOD);
        g.time(s.time);
        float[] id = Mat4.identity();
        g.draw(sea, id, 1, 1, 1, 1, 1);
        if (alt < 900f) g.draw(lagoon, id, 1, 1, 1, 1, 1);
        if (alt < 700f) {
            g.draw(beach, id, 1, 1, 1, 1, 0);
            g.draw(island, id, 1, 1, 1, 1, 0);
            g.draw(target, id, 1, 1, 1, 1, 0);
            g.draw(stones, id, 1, 1, 1, 1, 0);
            g.draw(trunks, id, 1, 1, 1, 1, 0);
            g.draw(fronds, id, 1, 1, 1, 1, 0);
            if (alt < 160f) g.draw(bush, id, 1, 1, 1, 1, 0);
        }

        // quello che è già passato sopra il robot svanisce subito: la camera sta dieci metri più su, e ci finirebbe dentro
        float yMin = s.y - 160f, yMax = s.y + 5f;
        for (float[] r : s.rocks) {
            if (r[1] < yMin || r[1] > yMax) continue;
            boolean big = r[4] == Skyfall.GIANT; float a = fade(r[1] - s.y);
            if (a <= 0.02f) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, r[0], r[1], r[2]);
            Mat4.rotateY(m, r[4]);
            Mat4.scale(m, r[3], r[3] * 1.3f, r[3]);
            g.draw(big ? wellRock : rockMesh[(int) r[4] & 3], m, 1, 1, 1, a, 0);
            g.draw(big ? wellTop : rockTop[(int) r[4] & 3], m, 1, 1, 1, a, 0);
            if (big && !s.coinTaken) for (int i = 0; i < 16; i++) {          // il luccichio che sale dal pozzo
                float u = (s.time * 0.35f + hash(i + 20)) % 1f, an = 6.283f * hash(i + 60), d = Skyfall.HOLE * r[3] * 0.7f * hash(i + 90);
                fx.add(FireFx.SPARK, r[0] + d * (float) Math.cos(an), r[1] + 1f + 5.5f * u, r[2] + d * (float) Math.sin(an), 0.75f, 0.75f, 0.5f, 0f, 0.9f * (float) Math.sin(3.1416f * u));
            }
        }
        for (float[] q : s.shards) {                                      // i pezzi delle isole rotte
            float a = fade(q[1] - s.y) * Math.min(1f, (2.2f - q[8]) / 0.6f), z = q[6]; if (a <= 0.02f) continue;
            Mat4.setIdentity(m); Mat4.translate(m, q[0], q[1], q[2]); Mat4.rotateY(m, q[7] + q[8] * 3f); Mat4.rotateX(m, q[7] * 2f + q[8] * (3f + hash((int) q[7]) * 5f)); Mat4.scale(m, z, z * 0.9f, z);
            g.draw(rockMesh[(int) q[7] & 3], m, 1, 1, 1, a, 0); if ((int) q[7] % 2 == 0) g.draw(rockTop[(int) q[7] & 3], m, 1, 1, 1, a, 0);
        }
        if (s.crash != null && s.time - s.crash[4] < 1.1f) {                // la polvere della botta
            float u = (s.time - s.crash[4]) / 1.1f;
            for (int i = 0; i < 26; i++) {
                float an = 6.283f * hash(i + 210), d = s.crash[3] * (0.4f + 1.3f * (float) Math.sqrt(u)) * (0.5f + 0.5f * hash(i + 240)), y = s.crash[1] - 11f * u * 1.1f + 2f * (hash(i + 270) - 0.5f), sz = 1.6f + 2.6f * u;
                float a = 0.7f * (1f - u) * fade(y - s.y + 2f); if (a > 0.02f) fx.add(i % 2 == 0 ? FireFx.MIST : FireFx.SMOKE, s.crash[0] + d * (float) Math.cos(an), y, s.crash[2] + d * (float) Math.sin(an), sz, sz, hash(i + 300), u, a);
            }
        }
        for (int i = 0; i < s.meteors.size(); i++) {
            float[] q = s.meteors.get(i);
            float a = fade(q[6] - s.y - 1f);
            if (q[4] < 0f || q[6] < yMin || a <= 0.02f) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, q[5], q[6], q[7]);
            Mat4.rotateY(m, s.time * 2.1f + i); Mat4.rotateX(m, s.time * 2.7f);
            Mat4.scale(m, 1.15f, 1.15f, 1.15f);
            g.draw(rockMesh[i & 3], m, 0.42f, 0.30f, 0.24f, a, 0.25f);
            if (a > 0.6f) trail(s, q, i);
        }
        drawHeart(s, g);
        for (Enemy3 e : s.foes) {
            if (e.y < yMin || e.y > yMax || (e.dead && !e.flung)) continue;
            if (e.dead && e.y < s.y - 60f) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, e.x, e.y, e.z);
            Mat4.rotateY(m, e.yaw);
            float a = fade(e.y - s.y - 0.5f); if (a <= 0.02f) continue;
            Mat4.scale(m, a, a, a);
            if (e.type == Enemy3.ANGEL) { Mat4.rotateX(m, 0.55f); Mat4.scale(m, 1.75f, 1.75f, 1.75f); }
            else if (e.type == Enemy3.CROW) { if (!e.flung) Mat4.rotateZ(m, e.sx > 0 ? 0.42f : -0.42f); Mat4.scale(m, 1.5f, 1.5f, 1.5f); }
            else Mat4.scale(m, 1.35f, 1.35f, 1.35f);
            if (e.flung) Mat4.rotateX(m, e.anim * 6f);
            if (e.type == Enemy3.CROW) { e.mode = hash((int) e.x0 + (int) (s.time * 0.4f + e.reach)) < 0.4f ? 1 : 0; eagle.draw(g, m, e); } else if (e.type == Enemy3.ANGEL) cherub.angel(g, m, e); else foes.draw(g, m, e);
        }
        float spin = s.time * 3f;
        for (float[] gm : s.gems) {
            if (gm[3] != 0 || gm[1] < yMin || gm[1] > yMax) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, gm[0], gm[1], gm[2]);
            Mat4.rotateY(m, spin + gm[1]);
            g.draw(gem, m, 1, 1, 1, 1, 0.25f);
        }
        if (s.coin != null && !s.coinTaken && s.coin[1] > yMin && s.coin[1] < yMax) {
            Mat4.setIdentity(m);
            Mat4.translate(m, s.coin[0], s.coin[1], s.coin[2]);
            Mat4.rotateY(m, s.time * 4f);
            Mat4.rotateX(m, (float) Math.PI / 2);
            Mat4.scale(m, 1.6f, 1.6f, 1.6f);
            g.draw(coin, m, 1, 1, 1, 1, 0.35f);
        }

        drawRobot(w, s, g);

        // nuvole, dalle più basse alle più alte: quelle che la telecamera sta per attraversare si aprono
        float eye = camY + eyeUp;
        for (int q = 0; q < slab.length; q++) {
            float over = eye - slabY[q];
            if (over < -4f) break;
            float a = Math.min(1f, (over + 4f) / 22f);
            if (low > 0) a *= Math.min(1f, Math.max(0f, (over - 40f) / 60f));          // sotto il paracadute la telecamera si abbassa: solo le lontane
            if (a < 0.02f) continue;
            if (slab[q] != null) g.draw(slab[q], id, 1f, 1f, 1.05f, a, 1);
            if (veil[q] != null) g.draw(veil[q], id, 1f, 1f, 1.05f, a * 0.42f, 1);
        }
        // aria e fuoco: non lasciano traccia nella profondità, quindi dopo le nuvole che hanno sotto
        drawAir(s, g);
        if (fx.any()) { fx.build(view); g.draw(fx.mesh, id, 1, 1, 1, 1, 1); }
        // scie di velocità: righe bianche che salgono attorno al robot (più fitte in caduta libera)
        if (!s.landed && s.chuteT < 0) {
            float sp = -s.vy;
            for (int i = 0; i < 40; i++) {                            // ferme nel mondo: spostandosi di lato le si vede scorrere
                float a = hash(i) * 6.283f, d = 5f + (float) Math.sqrt(hash(i + 50)) * 20f;
                float off = ((hash(i + 100) * 40f + s.time * sp) % 40f);
                Mat4.setIdentity(m);
                Mat4.translate(m, (float) Math.cos(a) * d, s.y - 22f + off, (float) Math.sin(a) * d);
                Mat4.scale(m, 1f, 1.5f + sp * 0.12f, 1f);
                g.draw(streak, m, 1, 1, 1, 0.13f * Math.min(1f, sp / 20f), 1f);
            }
        }
        g.end();
    }

    // ------------------------------------------------------------------ tromba d'aria, corrente, meteore, temporale

    private static final float TALL = 50f;

    /** Raggio della tromba d'aria alla quota q (0..TALL): si ripete uguale, un tronco sopra l'altro. */
    private static float girth(float q) { double a = 2 * Math.PI * q / TALL; return 2.15f + 0.45f * (float) Math.sin(a + 0.6) + 0.25f * (float) Math.sin(2 * a); }

    /** Un tronco di tromba d'aria (cuore scuro e nastri di vapore a elica) e uno di corrente: lo shader fa correre i fili. */
    private void buildFunnel() {
        MeshBuilder b = new MeshBuilder(), c = new MeshBuilder(), d = new MeshBuilder();
        final int n = 40, sg = 28, rows = 40;
        for (int k = 0; k < 26; k++) {
            float y0 = TALL * k / 26f, a0 = k * 2.4f, turn = 4.6f + 1.6f * hash(k + 7), rise = 5f + 4f * hash(k + 40), hgt = 2.6f + 1.6f * hash(k + 80), off = 1.02f + 0.55f * hash(k + 120) * hash(k + 160);
            for (int i = 0; i < n; i++) for (int[] v : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                float t = (i + v[0]) / (float) n, a = a0 - t * turn, y = y0 + rise * t + v[1] * hgt, q = girth(y) * off;
                b.vert(q * (float) Math.cos(a), y, q * (float) Math.sin(a), (float) Math.cos(a) * 0.9f, 0.3f, (float) Math.sin(a) * 0.9f, v[1], t * 0.80f);
            }
        }
        for (int i = 0; i < rows; i++) for (int j = 0; j < sg; j++) for (int[] v : new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 0}, {1, 1}, {1, 0}}) {
            float y = TALL * (i + v[0]) / rows, a = (j + v[1]) % sg * 6.2832f / sg, tw = a + y * 6.2832f * 3f / TALL, l = 0.13f + 0.035f * (float) Math.sin(tw * 3f) + 0.02f * (float) Math.sin(tw * 5f + 1f), q = girth(y) * (0.86f + 0.07f * (float) Math.sin(tw * 3f));
            c.colorf(l, l * 0.98f, l * 1.10f);
            c.vert(q * (float) Math.cos(a), y, q * (float) Math.sin(a), (float) Math.cos(a) * 0.9f, 0.3f, (float) Math.sin(a) * 0.9f, 0.5f, 0.5f);
        }
        for (int k = 0; k < 16; k++) {                                            // la corrente: raggio 1, alta 1
            float a0 = k * 2.39996f, r0 = k < 12 ? 0.88f + 0.12f * hash(k + 200) : 0.5f, y0 = -0.05f + 0.3f * hash(k + 220), hh = 0.55f + 0.2f * hash(k + 240), wd = 0.10f + 0.06f * hash(k + 260), tw = 1.6f + 0.6f * hash(k + 280);
            for (int i = 0; i < 26; i++) for (int[] v : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                float t = (i + v[0]) / 26f, a = a0 + t * tw + (v[1] - 0.5f) * wd * 2f;
                d.vert(r0 * (float) Math.cos(a), y0 + hh * t, r0 * (float) Math.sin(a), (float) Math.cos(a), 0.2f, (float) Math.sin(a), v[1], t * 0.80f);
            }
        }
        heart = c.build(-1, false, true); heart.castShadow = false;
        funnel = b.build(-1, true, true); funnel.castShadow = false; funnel.spec = FireFx.TWIST; funnel.shine = 1f;
        gale = d.build(-1, true, true); gale.castShadow = false; gale.spec = FireFx.TWIST; gale.shine = 1f;
    }

    /** Il cuore opaco della tromba d'aria, con le altre cose piene. */
    private void drawHeart(Skyfall s, Gfx3D g) {
        for (float[] q : s.vortexes) for (float y = q[2]; y > q[3] + 1f; y -= TALL) {
            if (y < s.y - 190f || y - TALL > s.y + 14f) continue;
            Mat4.setIdentity(m); Mat4.translate(m, q[0], y - TALL, q[1]); Mat4.rotateY(m, s.time * 3.4f);
            g.draw(heart, m, 1, 1, 1, 1, 0.1f);
        }
    }

    private void drawAir(Skyfall s, Gfx3D g) {
        for (float[] q : s.vortexes) {
            for (float y = q[3] + TALL * (float) Math.ceil((q[2] - q[3]) / TALL); y > q[3] + 1f; y -= TALL) {
                if (y - TALL < s.y - 190f && y < s.y - 190f || y - TALL > s.y + 14f) continue;
                Mat4.setIdentity(m); Mat4.translate(m, q[0], y - TALL, q[1]); Mat4.rotateY(m, s.time * 2.6f);
                g.draw(funnel, m, 1f, 0.3f, 0.72f, 0.85f, 1);
            }
            if (s.y > q[2] + 60f || s.y < q[3] - 10f) continue;
            for (int i = 0; i < 90; i++) {                                         // sbuffi e schegge che le girano attorno
                float h1 = hash(i + 300), h2 = hash(i + 400), dy = ((h1 * 110f + s.time * 4f) % 110f), y = s.y - 100f + dy, a = 6.283f * h2 + s.time * (2.6f - 0.9f * h1), R = girth(((y - q[3]) % TALL + TALL) % TALL) * (1.05f + 0.7f * hash(i + 500));
                if (y > q[2] + 4f || y < q[3]) continue;
                boolean chip = i % 3 == 0; if (chip) R *= 1.6f;
                float sz = chip ? 0.25f + 0.3f * h2 : 2.2f + 2.2f * h2;
                fx.add(chip ? FireFx.ASH : i % 3 == 1 ? FireFx.SMOKE : FireFx.MIST, q[0] + R * (float) Math.cos(a), y, q[1] + R * (float) Math.sin(a), sz, sz, h1, chip ? h1 * 2f : 0.45f, (chip ? 0.95f : 0.42f) * Math.min(1f, dy / 12f));
            }
            for (int i = 0; i < 34; i++) {                                         // l'aria risucchiata: scie che si stringono a spirale
                float h1 = hash(i + 600), u = h1 + s.time * 0.55f, ag = u - (float) Math.floor(u), R = Skyfall.SUCK_R * (1f - ag) + 2f, a = 6.283f * hash(i + 700) + 2.4f * ag + s.time * 0.5f, y = s.y - 45f * hash(i + 800) - 2f;
                if (y > q[2] || y < q[3]) continue;
                fx.add(FireFx.MIST, q[0] + R * (float) Math.cos(a), y, q[1] + R * (float) Math.sin(a), 1.6f, 0.7f, h1, 0.4f, 0.5f * Math.min(1f, ag * 4f));
            }
        }
        for (float[] q : s.drafts) {
            if (s.y > q[3] + 160f || s.y < q[4] - 12f) continue;
            for (int k = 0; k < 2; k++) {
                Mat4.setIdentity(m); Mat4.translate(m, q[0], q[4], q[1]);
                Mat4.scale(m, q[2] * (k == 0 ? 1f : 0.7f), q[3] - q[4], q[2] * (k == 0 ? 1f : 0.7f));
                Mat4.rotateY(m, (k == 0 ? -0.35f : -0.6f) * s.time + k * 1.3f);
                g.draw(gale, m, 0f, 0.3f + 0.35f * k, 1f, k == 0 ? 0.55f : 0.42f, 1);
            }
            for (int i = 0; i < 40; i++) {                                         // foglie e polvere che salgono
                float h1 = hash(i + 900), u = h1 + s.time * (0.06f + 0.04f * hash(i + 950)), ag = u - (float) Math.floor(u), R = q[2] * (0.25f + 0.7f * hash(i + 1000)), a = 6.283f * hash(i + 1050) - 3f * ag, y = q[4] + (q[3] - q[4]) * ag, sz = 0.16f + 0.18f * h1;
                fx.add(FireFx.ASH, q[0] + R * (float) Math.cos(a), y, q[1] + R * (float) Math.sin(a), sz, sz, h1, 2f * ag, 0.9f);
            }
        }
    }

    /** Meteore: il sasso (disegnato coi massi) e la scia di fuoco, contro il verso in cui vola. */
    private void trail(Skyfall s, float[] q, int id) {
        float vx = Skyfall.METEOR_V * (float) Math.cos(q[1]), vy = -Skyfall.METEOR_FALL, vz = Skyfall.METEOR_V * (float) Math.sin(q[1]), l = (float) Math.sqrt(vx * vx + vy * vy + vz * vz), t = s.time;
        vx /= l; vy /= l; vz /= l;
        fx.add(FireFx.GLOW, q[5], q[6], q[7], 7f, 7f, 0.2f, 0f, 0.55f);
        for (int k = 0; k < 30; k++) {
            float ag = (t / 0.45f + hash(k + id * 31)) % 1f, h1 = hash(k + 50 + id) - 0.5f, h2 = hash(k + 90 + id) - 0.5f, d = 6.5f * ag, sz = 2.6f * (1f - 0.55f * ag) * (0.8f + 0.4f * h1);
            fx.add(FireFx.FLAME, q[5] - vx * d + h1 * 0.8f, q[6] - vy * d + h2 * 0.8f, q[7] - vz * d + h2 * 0.8f, sz, sz * 1.2f, h1 + 0.5f, 0.08f + 0.78f * ag, 0.95f);
        }
        for (int k = 0; k < 16; k++) {
            float ag = (t / 1.3f + k / 16f) % 1f, d = 4.5f + 15f * ag, sz = 1.8f + 3.4f * ag;
            fx.add(FireFx.SMOKE, q[5] - vx * d, q[6] - vy * d + ag, q[7] - vz * d, sz, sz, hash(k + 130 + id), ag, 0.6f * (1f - ag));
        }
        for (int k = 0; k < 12; k++) {
            float ag = (t / 0.7f + hash(k + 170 + id)) % 1f, h1 = hash(k + 210 + id) - 0.5f, h2 = hash(k + 250 + id) - 0.5f, d = 9f * ag;
            fx.add(FireFx.SPARK, q[5] - vx * d + h1 * 2.4f * ag, q[6] - vy * d + h2 * 2.4f * ag, q[7] - vz * d + h1 * h2, 0.28f, 0.28f, h1 + 0.5f, ag, 1f - ag);
        }
    }

    private static Mesh cloudMesh(MeshBuilder b) {
        if (b.mark() == 0) return null;
        Mesh m = b.build(Img.R3S_CUMULI, true, true);
        m.spec = FireFx.CLOUDS; m.shine = 0.0006f; m.castShadow = false;
        return m;
    }

    /** Luce del tramonto, come nei livelli sopra le nuvole (Gfx3D.mood). */
    private static final float[] MOOD = java.util.Arrays.copyOf(new float[] {0.85f, 0.78f, 0.78f, 0.2f, 1f, 0.66f, 0.38f, 0.22f, 0.86f, 0.77f, 0.73f, 0.06f, 1f, 0.86f, 0.62f, 0.7f, 0, 0, 0, 0, 0, 0, 1, 1e6f}, Gfx3D.MOOD);

    /** Quanto resta di una cosa che sta dy metri sopra il robot: intera fino alla sua altezza, sparita quattro metri più su. */
    private static float fade(float dy) { return Math.max(0f, Math.min(1f, (4f - dy) / 3f)); }

    private static float hash(int i) {
        float h = (float) Math.sin(i * 127.1f + 311.7f) * 43758.5453f;
        return h - (float) Math.floor(h);
    }

    private void drawRobot(World3D w, Skyfall s, Gfx3D g) {
        if (s.invuln > 0 && !s.landed && ((int) (s.time * 14f) % 2 == 0) && s.deadT < 0) return;
        Mat4.setIdentity(m);
        Mat4.translate(m, s.x, s.y, s.z);
        boolean chute = s.chuteT >= 0 && !s.landed;
        if (s.deadT >= 0) {
            Mat4.rotateX(m, s.deadT * 9f);
            Mat4.rotateZ(m, s.deadT * 5f);
        } else if (!s.landed && !chute) {                         // caduta libera: a pancia in giù, braccia e gambe aperte, si inclina dove va
            Mat4.rotateY(m, s.spinAngle);
            Mat4.translate(m, 0, 0.55f, 0);
            Mat4.rotateX(m, 1.25f - s.vz * 0.04f + (s.braking ? -0.25f : 0f));
            Mat4.rotateZ(m, -s.vx * 0.06f);
            Mat4.translate(m, 0, -0.55f, 0);
        } else if (chute) {
            Mat4.rotateZ(m, -s.vx * 0.04f);
        }
        hero.still = false;
        boolean ground = s.landed;
        hero.draw(g, m, s.time, s.vx * 0.2f, s.landed ? 0f : (chute ? -2f : (s.braking ? -1f : -6f)), s.vz * 0.2f, ground, s.spinning() || (s.braking && !chute), 0f, s.time * 6f);
        float open = chute ? Math.min(1f, s.chuteT / 0.7f) : s.landed ? Math.max(0f, 1f - s.landT / 1.2f) : 0f;
        if (open > 0.01f) {
            Mat4.setIdentity(m2);
            Mat4.translate(m2, s.x, s.y + 1.2f + 2.6f * open, s.z);
            Mat4.rotateZ(m2, -s.vx * 0.05f);
            Mat4.rotateX(m2, s.vz * 0.04f);
            float sx = 0.25f + 0.75f * open, sy = s.landed ? open : 0.4f + 0.6f * open;
            Mat4.scale(m2, sx, sy, sx);
            g.draw(canopy, m2, 1, 1, 1, 1, 0.05f);
            if (open > 0.5f) g.draw(cords, m2, 1, 1, 1, 1, 0);
        }
    }
}
