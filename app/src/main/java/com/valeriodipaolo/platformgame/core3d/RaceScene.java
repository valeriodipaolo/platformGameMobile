package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/** La scena della gara di slitte: la pista ghiacciata che scende a valle fra gli abeti carichi di neve, le lanterne e le baite accese, sotto l'aurora. */
final class RaceScene extends MiniScene {
    private static final float CH = 40f, STEP = 2f, END = MiniRace.LEN + 200f;
    private static final float[] LAT = {-60, -44, -32, -23, -17, -12.5f, -9.5f, -7.6f, -6.4f, -5.6f, -4.8f, -4.2f, -3.6f, -3f, -2.4f, -1.8f, -1.2f, -0.6f, 0, 0.6f, 1.2f, 1.8f, 2.4f, 3f, 3.6f, 4.2f, 4.8f, 5.6f, 6.4f, 7.6f, 9.5f, 12.5f, 17, 23, 32, 44, 60};
    private MiniRace q;
    private final Arctic arctic = new Arctic();
    private Mesh[] snow, ice, trees, firs;
    private Mesh cabin, panes, lamp, flame, boulder;
    /** Baite {z, di traverso, girata di}; lanterne ogni LAMP metri, ora da una parte ora dall'altra. */
    private static final float[][] CABINS = {{46, 15.5f, 0.5f}, {238, -16f, -0.4f}, {420, 15f, 0.3f}, {610, -15.5f, -0.6f}, {742, 16f, 0.5f}, {1030, -15f, -0.3f}, {1180, 16f, 0.4f}, {1392, -15.5f, -0.5f}, {1512, 15.5f, 0.6f}, {1520, -16f, -0.5f}, {1546, 17f, 0.2f}, {1552, -17.5f, -0.2f}, {1578, 9f, 0.1f}, {1582, -10f, -0.1f}};
    private static final float LAMP = 28f;
    private static float lampSide(int i) { return (i & 1) == 0 ? -5.95f : 5.95f; }
    private final Mesh[] sled = new Mesh[4], scarf = new Mesh[4];
    private Mesh arrows, ramp, smallRamp, rock, pole, arch, wheel, stick, mountains, curtain, balls;
    private float camLat, fov = 60f;

    void play(MiniRace q) { this.q = q; }

    private static float n(float x, float z, int s) { return Scene3D.vnoise(x + 300f, z + 40f, s); }

    /** Quota del terreno, anche fuori pista: oltre il bordo la neve sale verso il bosco. */
    static float height(float z, float lat) {
        float a = Math.abs(lat);
        if (a <= 6.4f) return MiniRace.ground(z, lat);
        float edge = MiniRace.ground(z, 6.4f), u = a - 6.4f, x = MiniRace.cx(z) + lat;
        return edge - 0.35f * Math.min(1f, u / 2.5f) + 0.11f * u + (1.5f * n(x * 0.11f, z * 0.11f, 5) - 0.6f) * Math.min(1f, u / 5f) + 5f * n(x * 0.03f, z * 0.03f, 9) * Math.min(1f, u / 24f);
    }

    private void build() {
        int nc = (int) (END / CH) + 2;
        snow = new Mesh[nc]; trees = new Mesh[nc]; ice = new Mesh[nc]; firs = new Mesh[nc];
        Random r = new Random(71);
        for (int c = 0; c < nc; c++) {
            float z0 = c * CH - CH;
            MeshBuilder b = new MeshBuilder(), track = new MeshBuilder();
            for (float z = z0; z < z0 + CH - 0.01f; z += STEP) for (int i = 0; i + 1 < LAT.length; i++) for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float lat = LAT[k == 1 || k == 2 ? i + 1 : i], zz = z + (k >= 2 ? STEP : 0f), x = MiniRace.cx(zz) + lat, y = height(zz, lat), e = 0.4f;
                float nx = height(zz, lat - e) - height(zz, lat + e), nz = height(zz - e, lat) - height(zz + e, lat), l = (float) Math.sqrt(nx * nx + nz * nz + 4f * e * e);
                float a = Math.abs(lat), t = 0.9f + 0.18f * n(x * 0.35f, zz * 0.35f, 3);
                if (LAT[i] >= -4.9f && LAT[i + 1] <= 4.9f) {                       // la pista: ghiaccio lisciato dalle slitte, coi solchi dei pattini e la brina ai lati
                    float line = n(lat * 1.9f, zz * 0.02f, 2), rut = line > 0.62f ? 0.72f : 1f, rime = Mini3.smooth((a - 3.3f) / 1.5f);
                    t *= 0.92f * rut; track.colorf(t * (0.78f + 0.62f * rime), t * (0.95f + 0.30f * rime), t * (1.05f + 0.10f * rime));
                    track.vert(x, y, zz, nx / l, 2f * e / l, nz / l, x * 0.16f, zz * 0.045f);      // la trama stirata nel verso della corsa
                    continue;
                }
                float dip = 0.80f + 0.20f * Mini3.smooth((a - 5f) / 2.5f) + 0.10f * (n(x * 0.13f, zz * 0.13f, 4) - 0.5f);      // il gradino tra pista e neve fresca sta in ombra
                b.colorf(t * dip * 0.96f, t * dip, t * 1.05f * dip);
                b.vert(x, y, zz, nx / l, 2f * e / l, nz / l, x * 0.22f, zz * 0.22f);
            }
            ice[c] = track.build(Img.R3B_ICE, false, true); ice[c].castShadow = false; ice[c].spec = 0.55f; ice[c].shine = 46f;
            snow[c] = b.build(Img.R3B_GRASS, false, true); snow[c].castShadow = false; snow[c].spec = 0.10f; snow[c].shine = 24f;
            b = new MeshBuilder();
            MeshBuilder fb = new MeshBuilder();
            for (int i = 0; i < 50; i++) {                                       // vicino alla pista abeti veri, a palchi; più in là le sagome
                float z = z0 + CH * r.nextFloat(), a = 9.0f + 42f * (float) Math.pow(r.nextFloat(), 1.45f), lat = r.nextBoolean() ? a : -a, h = 4.6f + 5.2f * r.nextFloat();
                if (Math.abs(z - 862f) < 6f && lat < 0f && a < 13f || z > MiniRace.LEN + 5f && a < 22f) continue;
                boolean hut = false; for (float[] q : CABINS) if (Math.hypot(z - q[0], lat - q[1]) < 5.5f || lat * q[1] > 0f && a < Math.abs(q[1]) && z < q[0] + 2f && z > q[0] - 12f) hut = true;
                if (hut) continue;
                float x = MiniRace.cx(z) + lat, y = height(z, lat) - 0.25f, an = r.nextFloat() * 3f;
                if (a < 20f) fir(fb, x, y, z, h, a < 13f ? 8 : 6, r); else tree(b, x, y, z, h, an);
            }
            if (z0 <= 853f && z0 + CH > 853f) fir(fb, MiniRace.cx(853f) - 7.1f, height(853f, -7.1f) - 0.3f, 853f, 7.5f, 9, r);      // l'abete che nasconde il gettone
            firs[c] = fb.build(Img.R3B_BRANCH, false, true); firs[c].cutout = true;
            trees[c] = b.build(Img.R3B_TREE, false, true); trees[c].cutout = true; trees[c].castShadow = false;
        }
        int[][] col = {{66, 130, 220}, {214, 52, 44}, {240, 180, 30}, {52, 150, 66}};
        for (int i = 0; i < 4; i++) { sled[i] = sledMesh(col[i]); if (i > 0) scarf[i] = scarfMesh(col[i]); }
        MeshBuilder b = new MeshBuilder();                                 // tre frecce azzurre che si accendono
        for (int k = 0; k < 3; k++) for (int s = -1; s <= 1; s += 2) {
            float z = -2.6f + 1.8f * k; b.color(8, 40, 110);
            b.quad(0, 0, z + 0.86f, s * 1.62f, 0, z - 0.16f, s * 1.62f, 0, z + 1.14f, 0, 0, z + 2.06f, 0, 1, 0, 0, 0, 1, 1);
            b.color(40, 190, 255);
            b.quad(0, 0.02f, z + 1.02f, s * 1.45f, 0.02f, z + 0.10f, s * 1.45f, 0.02f, z + 0.92f, 0, 0.02f, z + 1.88f, 0, 1, 0, 0, 0, 1, 1);
        }
        arrows = b.build(-1, false, true); arrows.castShadow = false;
        ramp = rampMesh(1.7f); smallRamp = rampMesh(0.95f);
        b = new MeshBuilder().color(210, 214, 224); b.rock(0, 0.35f, 0, 1.15f, 0.85f, 0.95f, 7, 18, 12); rock = b.build(Img.R3_ROCK, false, true); rock.snow = 0.75f;
        pole = SkiModels.pistePole(); cabinMesh(); lampMesh();
        b = new MeshBuilder().color(190, 196, 210); b.rock(0, 0.2f, 0, 1.3f, 1.0f, 1.1f, 21, 20, 13); boulder = b.build(Img.R3_ROCK, false, true); boulder.snow = 0.85f;
        arch = archMesh(); wheel = wheelMesh();
        b = new MeshBuilder(); for (int i = 0; i < 6; i++) { if (i % 2 == 0) b.color(245, 245, 245); else b.color(60, 120, 215); b.cylinder(0, 0.25f * i, 0.25f * (i + 1), 0.06f, 0.05f, 0.05f, 12, true, false); }
        stick = b.build(-1, false, true);
        crate = crateMesh();
        balls = Arctic.snowBalls();
        b = new MeshBuilder(); b.quad(-330, -4, 0, 330, -4, 0, 330, 78, 0, -330, 78, 0, 0, 0, -1, 0, 0, 2, 1);
        mountains = b.build(Img.R3B_MOUNTAINS, true, false); mountains.castShadow = false;
        b = new MeshBuilder(); b.quad(-350, 0, 0, 350, 0, 0, 350, 105, 0, -350, 105, 0, 0, 0, -1, 0, 0, 2.4f, 1);
        curtain = b.build(Img.R3B_AURORA, true, false); curtain.castShadow = false;
    }

    private static void tree(MeshBuilder b, float x, float y, float z, float h, float a) {
        float w = h * 0.27f;
        for (int k = 0; k < 3; k++) {
            float c = (float) Math.cos(a + k * 1.047f), s = (float) Math.sin(a + k * 1.047f), t = 0.86f + 0.14f * Mini3.hash((int) (x * 7) + k);
            b.colorf(t, t, t * 1.04f);
            b.quad(x - c * w, y, z - s * w, x + c * w, y, z + s * w, x + c * w, y + h, z + s * w, x - c * w, y + h, z - s * w, 0, 0.8f, -0.6f, 0, 0, 1, 1);
        }
    }

    /** Un abete a palchi: rami carichi di neve che si piegano verso il basso, più corti salendo. */
    private static void fir(MeshBuilder b, float x, float y, float z, float h, int tiers, Random r) {
        float a0 = 6.283f * r.nextFloat();
        for (int i = 0; i < tiers; i++) {
            float u = i / (float) tiers, yy = y + h * (0.12f + 0.80f * u), L = h * (0.30f * (1f - u) + 0.035f), drop = L * (0.42f + 0.10f * r.nextFloat()); int n = Math.max(4, 8 - i / 2);
            for (int k = 0; k < n; k++) {
                float a = a0 + i * 0.9f + 6.283f * (k + 0.35f * r.nextFloat()) / n, c = (float) Math.cos(a), s = (float) Math.sin(a), len = L * (0.88f + 0.25f * r.nextFloat()), w = len * 0.36f, t = (0.72f + 0.38f * u) * (0.88f + 0.22f * r.nextFloat());
                b.colorf(t * 0.95f, t, t * 1.06f); b.sway(0.25f);
                b.quad(x - s * w - c * 0.12f * len, yy + drop * 0.55f, z + c * w - s * 0.12f * len, x + s * w - c * 0.12f * len, yy + drop * 0.55f, z - c * w - s * 0.12f * len, x + c * len + s * w, yy - drop, z + s * len - c * w, x + c * len - s * w, yy - drop, z + s * len + c * w, c * 0.45f, 0.85f, s * 0.45f, 0.45f, 0f, 1f, 1f);
                b.sway(0f);
            }
        }
        for (int k = 0; k < 3; k++) { float a = a0 + k * 1.047f, c = (float) Math.cos(a), s = (float) Math.sin(a), w = h * 0.030f, y0 = y + h * 0.80f, y1 = y + h * 0.99f; b.colorf(0.55f, 0.62f, 0.68f); b.quad(x - c * w, y0, z - s * w, x + c * w, y0, z + s * w, x + c * w * 0.2f, y1, z + s * w * 0.2f, x - c * w * 0.2f, y1, z - s * w * 0.2f, 0, 0.8f, -0.6f, 0.2f, 0.2f, 0.8f, 0.8f); }
    }

    /** Baita di tronchi col tetto sepolto dalla neve; le finestre accese sono una mesh a parte. Guarda la pista (-x). */
    private void cabinMesh() {
        MeshBuilder b = new MeshBuilder(), w = new MeshBuilder(); float X = 2.3f, Z = 2.9f, R = 0.17f;
        for (int i = 0; i < 9; i++) {
            float y = -0.5f + i * 0.31f, k = 0.86f + 0.24f * Mini3.hash(i * 7); FoeModels.Paint p = FoeModels.flat(new float[] {0.42f * k, 0.25f * k, 0.13f * k});
            for (int s = -1; s <= 1; s += 2) { FoeModels.tube(b, s * X, y, -Z - 0.3f, s * X, y, Z + 0.3f, R, R, 9, p); FoeModels.tube(b, -X - 0.3f, y + 0.155f, s * Z, X + 0.3f, y + 0.155f, s * Z, R, R, 9, p); }
        }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) { float y = 2.35f + i * 0.28f, hx = X * (1f - i / 6.2f); FoeModels.tube(b, -hx, y, s * Z, hx, y, s * Z, R, R, 8, FoeModels.flat(new float[] {0.38f, 0.23f, 0.12f})); }
        float rise = 1.95f, over = 0.75f;                                       // il tetto: assi scure sotto, un palmo di neve sopra, col bordo tondo
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 8; i++) {
            float u0 = i / 8f, u1 = (i + 1) / 8f, x0 = s * (X + over) * (1f - u0), x1 = s * (X + over) * (1f - u1), y0 = 2.0f + (rise + 0.35f) * u0, y1 = 2.0f + (rise + 0.35f) * u1, zz = Z + 0.7f, nx = s * 0.62f, th = 0.42f;
            float s0 = th * (float) Math.sqrt(Math.min(1f, u0 * 5f + 0.05f)), s1 = th;
            b.colorf(0.25f, 0.16f, 0.10f); b.quad(x0, y0, -zz, x0, y0, zz, x1, y1, zz, x1, y1, -zz, -nx, -0.78f, 0, 0, 0, 1, 1);
            b.colorf(0.96f, 1.0f, 1.06f); b.quad(x0, y0 + s0, -zz, x0, y0 + s0, zz, x1, y1 + s1, zz, x1, y1 + s1, -zz, nx, 0.78f, 0, 0, 0, 1, 1);
            for (int q = -1; q <= 1; q += 2) { b.colorf(0.80f, 0.88f, 1.0f); b.quad(x0, y0, q * zz, x0, y0 + s0, q * zz, x1, y1 + s1, q * zz, x1, y1, q * zz, 0, 0.2f, q, 0, 0, 1, 1); }
            if (i == 0) { b.colorf(0.86f, 0.93f, 1.02f); b.quad(x0, y0 - 0.02f, -zz, x0, y0 - 0.02f, zz, x0, y0 + s0, zz, x0, y0 + s0, -zz, s, 0.2f, 0, 0, 0, 1, 1); }
        }
        b.colorf(0.45f, 0.43f, 0.44f); b.box(0.9f, 4.3f, 1.2f, 0.62f, 1.5f, 0.62f); b.colorf(0.97f, 1f, 1.05f); b.roundBox(0.9f, 5.1f, 1.2f, 0.8f, 0.22f, 0.8f, 0.1f);
        for (float z : new float[] {-1.55f, 1.55f}) for (int s = -1; s <= 1; s += 2) {      // finestre a croce, sui due fianchi
            w.colorf(1f, 0.74f, 0.34f); w.box(s * (X + 0.14f), 1.15f, z, 0.10f, 0.92f, 0.92f);
            b.colorf(0.30f, 0.18f, 0.10f); b.box(s * (X + 0.20f), 1.15f, z, 0.07f, 1.0f, 0.08f); b.box(s * (X + 0.20f), 1.15f, z, 0.07f, 0.08f, 1.0f);
            for (int q = -1; q <= 1; q += 2) { b.box(s * (X + 0.19f), 1.15f, z + q * 0.5f, 0.10f, 1.1f, 0.10f); b.box(s * (X + 0.19f), 1.15f + q * 0.5f, z, 0.10f, 0.10f, 1.1f); }
            b.colorf(0.98f, 1.02f, 1.08f); b.roundBox(s * (X + 0.27f), 0.62f, z, 0.24f, 0.14f, 1.15f, 0.06f);
        }
        w.colorf(1f, 0.74f, 0.34f); w.box(0f, 1.3f, -Z - 0.14f, 0.9f, 0.8f, 0.10f);
        b.colorf(0.30f, 0.18f, 0.10f); b.box(0f, 1.3f, -Z - 0.2f, 0.08f, 0.9f, 0.07f); b.box(0f, 1.3f, -Z - 0.2f, 1.0f, 0.08f, 0.07f);
        cabin = b.wrap(0, 0.9f).build(com.valeriodipaolo.platformgame.core.Img.FOE_NUT, false, true); panes = w.build(-1, false, true); panes.castShadow = false;
    }

    /** Lanterna: palo di legno con la mensola, gabbietta di ferro, cappello di neve; la luce è una mesh a parte. */
    private void lampMesh() {
        MeshBuilder b = new MeshBuilder(), w = new MeshBuilder(); FoeModels.Paint wd = FoeModels.flat(new float[] {0.36f, 0.22f, 0.12f}), fe = FoeModels.flat(new float[] {0.14f, 0.13f, 0.14f});
        FoeModels.tube(b, 0, -0.4f, 0, 0, 2.55f, 0, 0.085f, 0.07f, 9, wd); FoeModels.tube(b, -0.05f, 2.40f, 0, 0.72f, 2.46f, 0, 0.05f, 0.045f, 8, wd); FoeModels.tube(b, 0, 1.95f, 0, 0.42f, 2.40f, 0, 0.035f, 0.035f, 7, wd);
        b.colorf(0.97f, 1f, 1.06f); b.ellipsoid(0, 2.60f, 0, 0.17f, 0.11f, 0.17f, 12, 8); b.ellipsoid(0.40f, 2.52f, 0, 0.32f, 0.055f, 0.075f, 12, 8);
        FoeModels.tube(b, 0.62f, 2.42f, 0, 0.62f, 2.24f, 0, 0.012f, 0.012f, 5, fe);
        for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + i * Math.PI / 2; float x = 0.62f + 0.15f * (float) Math.cos(a), z = 0.15f * (float) Math.sin(a); FoeModels.tube(b, x, 1.84f, z, x, 2.18f, z, 0.014f, 0.014f, 5, fe); }
        b.colorf(0.14f, 0.13f, 0.14f); b.box(0.62f, 1.83f, 0, 0.27f, 0.04f, 0.27f); b.cylinder(0.62f, 2.17f, 2.27f, 0, 0.21f, 0.05f, 12, true, false); b.colorf(0.97f, 1f, 1.06f); b.ellipsoid(0.62f, 2.265f, 0, 0.17f, 0.06f, 0.17f, 12, 6);
        w.colorf(1f, 0.76f, 0.36f); w.ellipsoid(0.62f, 2.0f, 0, 0.115f, 0.145f, 0.115f, 12, 9);
        lamp = b.wrap(0, 1.4f).build(com.valeriodipaolo.platformgame.core.Img.FOE_NUT, false, true); flame = w.build(-1, false, true); flame.castShadow = false;
    }

    /** Slitta di legno: due pattini ricurvi colorati, traverse e assi. */
    private static Mesh sledMesh(int[] c) {
        MeshBuilder b = new MeshBuilder();
        FoeModels.Paint p = FoeModels.flat(FoeModels.rgb(c[0], c[1], c[2])), wd = FoeModels.flat(FoeModels.rgb(120, 78, 42));
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.36f;
            FoeModels.tube(b, new float[][] {{x, 0.05f, -0.85f}, {x, 0.03f, -0.4f}, {x, 0.03f, 0.35f}, {x, 0.07f, 0.72f}, {x, 0.2f, 0.95f}, {x, 0.38f, 1.0f}, {x, 0.46f, 0.9f}}, new float[] {0.032f, 0.036f, 0.036f, 0.036f, 0.034f, 0.032f, 0.03f}, 10, p);
            for (float z : new float[] {-0.6f, -0.05f, 0.5f}) FoeModels.tube(b, x, 0.04f, z, x, 0.27f, z, 0.026f, 0.026f, 8, wd);
        }
        FoeModels.tube(b, -0.36f, 0.45f, 0.91f, 0.36f, 0.45f, 0.91f, 0.03f, 0.03f, 8, p);
        for (int i = 0; i < 5; i++) { float t = i % 2 == 0 ? 1f : 0.86f; b.colorf(0.62f * t, 0.42f * t, 0.23f * t); b.roundBox(-0.32f + 0.16f * i, 0.30f, -0.08f, 0.145f, 0.05f, 1.45f, 0.018f); }
        b.colorf(0.40f, 0.26f, 0.14f); for (float z : new float[] {-0.6f, -0.05f, 0.5f}) b.box(0, 0.262f, z, 0.76f, 0.04f, 0.09f);
        Mesh q = b.wrap(0, 1.5f).build(com.valeriodipaolo.platformgame.core.Img.FOE_NUT, false, true); q.spec = 0.22f; q.shine = 30f; return q;
    }

    /** Sciarpa del pinguino, col capo che vola indietro. */
    private static Mesh scarfMesh(int[] c) {
        MeshBuilder b = new MeshBuilder();
        FoeModels.Paint p = FoeModels.flat(FoeModels.rgb(c[0], c[1], c[2]));
        float[][] o = new float[17][]; float[] r = new float[17];
        for (int i = 0; i <= 16; i++) { double a = Math.PI * 2 * i / 16; o[i] = new float[] {0.20f * (float) Math.cos(a), 1.17f + 0.02f * (float) Math.sin(a * 2), 0.01f + 0.20f * (float) Math.sin(a)}; r[i] = 0.058f; }
        FoeModels.tube(b, o, r, 10, p);
        FoeModels.tube(b, new float[][] {{0.10f, 1.17f, -0.17f}, {0.13f, 1.19f, -0.36f}, {0.10f, 1.15f, -0.56f}, {0.15f, 1.18f, -0.76f}}, new float[] {0.05f, 0.06f, 0.065f, 0.05f}, 8, p);
        return b.wrap(0, 5f).build(com.valeriodipaolo.platformgame.core.Img.FOE_SKIN, false, true);
    }

    /** Rampa di neve pressata con il bordo di assi rosse. */
    private static Mesh rampMesh(float hw) {
        MeshBuilder b = new MeshBuilder(); float L = MiniRace.RAMP_L, H = MiniRace.RAMP_H, l = (float) Math.sqrt(L * L + H * H);
        b.colorf(0.80f, 0.92f, 1f);
        int n = 8;
        for (int i = 0; i < n; i++) { float a = L * i / n, c = L * (i + 1) / n; float t = i % 2 == 0 ? 1f : 0.72f; b.colorf(0.95f * t, t < 1f ? 0.42f : 0.95f, t < 1f ? 0.30f : 1f); b.quad(-hw, H * a / L + 0.02f, a, hw, H * a / L + 0.02f, a, hw, H * c / L + 0.02f, c, -hw, H * c / L + 0.02f, c, 0, L / l, -H / l, 0, 0, 1, 1); }
        b.colorf(0.78f, 0.86f, 0.95f);
        for (int s = -1; s <= 1; s += 2) b.quad(s * hw, -0.4f, 0, s * hw, -0.4f, L, s * hw, H + 0.02f, L, s * hw, 0.02f, 0, s, 0, 0, 0, 0, 1, 1);
        b.quad(-hw, -0.6f, L, hw, -0.6f, L, hw, H + 0.02f, L, -hw, H + 0.02f, L, 0, 0, 1, 0, 0, 1, 1);
        return b.wrap(0, 0.6f).build(com.valeriodipaolo.platformgame.core.Img.FOE_SNOW, false, true);
    }

    /** Girandola: otto vele piegate, rosse e gialle, col mozzo bianco; il centro è nell'origine e guarda chi arriva (-z). */
    private static Mesh wheelMesh() {
        MeshBuilder b = new MeshBuilder(); float R = 1.0f;
        for (int i = 0; i < 8; i++) for (int side = -1; side <= 1; side += 2) {
            double a0 = Math.PI * i / 4, a1 = a0 + Math.PI / 4; float k = side < 0 ? 1f : 0.7f;
            if (i % 2 == 0) b.colorf(0.92f * k, 0.13f * k, 0.12f * k); else b.colorf(1f * k, 0.78f * k, 0.10f * k);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1), z = side * 0.004f;
            float[][] v = {{0, 0, z}, {R * c0, R * s0, z - 0.02f}, {R * 0.80f * (c0 + 0.62f * (c1 - c0)), R * 0.80f * (s0 + 0.62f * (s1 - s0)), z - 0.30f}, {R * 0.34f * c1, R * 0.34f * s1, z - 0.24f}};
            for (int q : new int[] {0, 1, 2, 0, 2, 3}) b.vert(v[q][0], v[q][1], v[q][2], 0.35f * -s0, 0.35f * c0, side * 0.93f, 0, 0);
        }
        b.color(250, 250, 250); b.ellipsoid(0, 0, -0.06f, 0.13f, 0.13f, 0.12f, 14, 10);
        Mesh m = b.build(-1, false, true); m.spec = 0.4f; m.shine = 30f; return m;
    }

    /** Arco di partenza e d'arrivo: due pali a strisce e lo striscione a scacchi. */
    private static Mesh archMesh() {
        MeshBuilder b = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 10; i++) { if (i % 2 == 0) b.color(214, 44, 40); else b.color(245, 245, 245); b.cylinder(s * 6.3f, 0.55f * i - 0.6f, 0.55f * (i + 1) - 0.6f, 0, 0.16f, 0.16f, 14, true, false); }
        for (int i = 0; i < 24; i++) for (int j = 0; j < 3; j++) { int k = (i + j) % 2 == 0 ? 24 : 245; b.color(k, k, k); b.box(-6.04f + 0.525f * i, 3.55f + 0.42f * j, 0, 0.525f, 0.42f, 0.09f); }
        for (int i = 0; i < 20; i++) for (int j = 0; j < 2; j++) { int k = (i + j) % 2 == 0 ? 40 : 235; b.color(k, k, k); }
        return b.wrap(0, 0.5f).build(com.valeriodipaolo.platformgame.core.Img.R3F_METAL, false, true);
    }

    // ------------------------------------------------------------------ disegno

    void render(Gfx3D g, float aspect) {
        if (snow == null) build();
        float t = q.time, d = dt(t), z = q.me.z, lat = q.me.lat;
        boolean won = q.endT >= 0f;
        camLat += (lat * 0.72f - camLat) * (1f - (float) Math.exp(-d * 7f));
        float ez = z - 6.6f, lz = z + 8f, k = d >= 1f ? 1f : 1f - (float) Math.exp(-d * 16f);
        fov += ((q.me.boost > 0f ? 72f : 60f) - fov) * Math.min(1f, d * 4f);
        float sh = q.w.shake, sx = sh * 0.10f * (float) Math.sin(t * 47f), sy = sh * 0.12f * (float) Math.sin(t * 61f);
        // di fianco la camera sta sulla tangente della pista, in altezza sopra la neve che ha sotto e davanti
        float ey = Math.max(height(ez, camLat), MiniRace.cy(z)) + 3.5f, ly = MiniRace.cy(lz) + 1.1f;
        eye[2] = ez; look[2] = lz;                                          // avanti senza ritardo: la velocità non fa slittare la camera
        camera(MiniRace.cx(ez) + camLat + sx, ey + sy, ez, MiniRace.cx(lz) + camLat * 0.9f, ly, lz, k, fov, aspect, 420f);
        fx.clear();
        g.begin(view, proj, 0.20f, 0.38f, 0.56f, 40f, 190f, 0.92f);
        g.grade(0.32f, 0.40f, 0.62f);
        float[] L = new float[16]; int near = Math.round((z + 5f) / LAMP);       // le lanterne più vicine illuminano neve e slitte
        for (int i = 0; i < 4; i++) { int q2 = near + (i == 0 ? 0 : i == 1 ? 1 : i == 2 ? -1 : 2); float pz = q2 * LAMP, s = lampSide(q2); if (pz < 0f || pz > END - 30f) continue; L[i * 4] = MiniRace.cx(pz) + s - Math.signum(s) * 1.4f; L[i * 4 + 1] = height(pz, s) + 1.5f; L[i * 4 + 2] = pz; L[i * 4 + 3] = 2.6f + 0.08f * (float) Math.sin(t * 9f + q2 * 2f); }
        g.lights(L);
        float a1 = 0.5f + 0.5f * (float) Math.sin(t * 0.21f);
        float[] mood = java.util.Arrays.copyOf(new float[] {0.08f, 0.32f + 0.10f * a1, 0.42f, 0.5f, 1f, 0.60f, 0.26f, 0.03f, 0.80f, 0.90f, 1f, 0.1f, 0.86f, 0.95f, 1f, 0.8f, 0, 0, 0, 0, 0, 0, 0, 1e6f}, Gfx3D.MOOD);
        g.mood(mood);
        g.time(t);
        backdrop(g, Img.R3B_SKY, -1f);
        for (int i = 0; i < 3; i++) {
            float tt = t * (0.12f + 0.05f * i) + i * 2.1f;
            Mat4.setIdentity(m); Mat4.translate(m, eye[0] + 50f * (float) Math.sin(tt) + (i - 1) * 90f, eye[1] - 6f + i * 4f, eye[2] + 330f + i * 6f);
            Mat4.scale(m, 1.2f + 0.18f * (float) Math.sin(tt * 1.7f + i), 0.9f + 0.12f * (float) Math.sin(tt * 1.3f + 1.0f + i), 1f);
            g.draw(curtain, m, 1, 1, 1, 0.55f + 0.3f * (float) Math.sin(t * 0.5f + i * 1.9f), 1);
        }
        Mat4.setIdentity(m); Mat4.translate(m, eye[0], eye[1] - 62f, eye[2] + 320f); Mat4.scale(m, 1.3f, 1.15f, 1f); g.draw(mountains, m, 1.5f, 1.8f, 2.3f, 1, 1f);

        for (int c = 0; c < snow.length; c++) {
            float z0 = c * CH - CH;
            if (z0 + CH < ez - 4f || z0 > z + 215f) continue;
            g.draw(snow[c], ident, 1, 1, 1, 1, 0f); g.draw(ice[c], ident, 1, 1, 1, 1, 0f); g.draw(trees[c], ident, 0.46f, 0.56f, 0.68f, 1, 0.06f); g.draw(firs[c], ident, 1.05f, 1.08f, 1.12f, 1, 0.05f);
        }
        for (int i = Math.max(0, (int) (ez / LAMP)); i * LAMP < Math.min(z + 200f, END - 30f); i++) {
            float pz = i * LAMP, s = lampSide(i), lx = MiniRace.cx(pz) + s, ly2 = height(pz, s);
            Mat4.setIdentity(m); Mat4.translate(m, lx, ly2, pz); if (s > 0f) Mat4.rotateY(m, (float) Math.PI); Mat4.scale(m, 1.15f, 1.15f, 1.15f);
            g.draw(lamp, m, 1, 1, 1, 1, 0.05f); g.draw(flame, m, 1, 1, 1, 1, 1f);
            float gx = lx - Math.signum(s) * 0.71f, fl = 0.92f + 0.08f * (float) Math.sin(t * 11f + i * 3f);
            fx.add(FireFx.GLOW, gx, ly2 + 2.3f, pz, 2.6f * fl, 2.6f * fl, 0.4f, 0f, 0.75f);
        }
        for (float[] c : CABINS) {
            if (c[0] < ez - 5f || c[0] > z + 210f) continue;
            float x = MiniRace.cx(c[0]) + c[1], y = Math.max(height(c[0], c[1]), Math.max(height(c[0] - 2.5f, c[1]), height(c[0] + 2.5f, c[1])) - 0.5f);
            Mat4.setIdentity(m); Mat4.translate(m, x, y + 0.1f, c[0]); Mat4.rotateY(m, turn(c[0]) + c[2]);
            g.draw(cabin, m, 1, 1, 1, 1, 0.04f); g.draw(panes, m, 1, 1, 1, 1, 1f);
            float in = -Math.signum(c[1]);
            fx.add(FireFx.GLOW, x + in * 2.8f, y + 1.3f, c[0] - 1f, 5.5f, 4.2f, 0.4f, 0f, 0.55f);
            for (int k2 = 0; k2 < 5; k2++) { float u = (t * 0.16f + k2 / 5f) % 1f; fx.add(FireFx.SMOKE, x + 0.9f + 1.3f * u, y + 5.4f + 4f * u, c[0] + 1.2f, 0.8f + 1.8f * u, 0.8f + 1.8f * u, Mini3.hash(k2), u, 0.34f * (1f - u) * Math.min(1f, u * 6f)); }
        }
        for (int i = (int) (ez / 11f); i < (z + 170f) / 11f; i++) {                  // sassi e speroni ai lati
            float pz = i * 11f + 5f * Mini3.hash(i + 40), la = (Mini3.hash(i + 70) < 0.5f ? -1f : 1f) * (7.6f + 7f * Mini3.hash(i + 90)), s = 0.5f + 1.5f * Mini3.hash(i + 110) * Mini3.hash(i + 130);
            if (i < 0 || pz > MiniRace.LEN || Math.abs(pz - 860f) < 9f) continue;
            Mat4.setIdentity(m); Mat4.translate(m, MiniRace.cx(pz) + la, height(pz, la) - 0.15f, pz); Mat4.rotateY(m, i * 1.7f); Mat4.scale(m, s, s * 0.9f, s); g.draw(boulder, m, 0.72f, 0.76f, 0.86f, 1, 0.03f);
        }
        for (int i = (int) (ez / 14f); i < (z + 130f) / 14f; i++) for (int s = -1; s <= 1; s += 2) {
            float pz = i * 14f; if (pz < 0f || pz > MiniRace.LEN + 60f) continue;
            Mat4.setIdentity(m); Mat4.translate(m, MiniRace.cx(pz) + s * 6.1f, height(pz, s * 6.1f), pz);
            boolean red = (i + (s > 0 ? 1 : 0) & 1) == 0; g.draw(pole, m, red ? 1f : 0.25f, red ? 0.25f : 0.45f, red ? 0.2f : 1f, 1, 0.25f);
        }
        for (float az : new float[] {3.5f, MiniRace.LEN}) if (az > ez - 2f && az < z + 220f) { Mat4.setIdentity(m); Mat4.translate(m, MiniRace.cx(az), MiniRace.cy(az) + 0.3f, az); g.draw(arch, m, 1, 1, 1, 1, 0.2f); }
        things(g, t, ez, z + 150f);
        if (!q.w.coinOwned && q.coin[0] > ez && q.coin[0] < z + 60f) coin(g, MiniRace.cx(q.coin[0]) + q.coin[1], height(q.coin[0], q.coin[1]) + 2.35f, q.coin[0], t, 1.5f);
        if (z > MiniRace.LEN - 150f) for (int i = 0; i < 6; i++) {                 // il pubblico all'arrivo
            float pz = MiniRace.LEN + 4f + 3.2f * (i / 2), pl = (i % 2 == 0 ? -7.6f : 7.6f) + 0.7f * (float) Math.sin(i * 5f), hop = Math.abs((float) Math.sin(t * 5f + i * 1.3f)) * 0.35f;
            Mat4.setIdentity(m); Mat4.translate(m, MiniRace.cx(pz) + pl, height(pz, pl) + hop, pz); Mat4.rotateY(m, pl > 0f ? -2.2f : 2.2f);
            crowd.anim = t + i; arctic.near = false; arctic.penguin(g, m, crowd, true);
        }
        for (MiniRace.Sled s : q.sleds) if (s.z > ez - 3f && s.z < z + 170f) sled(g, s, t, won);
        for (int i = 0; i < 90; i++) {                                              // nevica piano
            float sp = 1.2f + Mini3.hash(i), bx = eye[0] - 14f + 28f * ((Mini3.hash(i + 200) + 0.02f * t * (i % 3 - 1) + 10f) % 1f), bz = eye[2] + 2f + 30f * ((Mini3.hash(i + 300) - z / 30f % 1f + 2f) % 1f);
            float by = eye[1] + 5f - 11f * ((Mini3.hash(i + 400) + t * sp * 0.09f) % 1f);
            fx.add(FireFx.SPARK, bx, by, bz, 0.09f, 0.09f, 0.5f, 0f, 0.55f);
        }
        bursts(g, q);
        particles(g);
        g.end();
    }

    private final Enemy3 crowd = new Enemy3(0, 0, true, 0, 0);

    /** Inclinazione della neve lungo la pista. */
    private static float pitch(float z, float lat) { return (float) Math.atan((height(z + 0.8f, lat) - height(z - 0.8f, lat)) / 1.6f); }
    private static float turn(float z) { return (float) Math.atan((MiniRace.cx(z + 1f) - MiniRace.cx(z - 1f)) / 2f); }

    private void things(Gfx3D g, float t, float z0, float z1) {
        for (float[] e : q.things) {
            int k = (int) e[0];
            if (e[1] < z0 || e[1] > z1 || e[3] >= 0f && k != MiniRace.PINWHEEL) continue; float x = MiniRace.cx(e[1]) + e[2], y = height(e[1], e[2]);
            Mat4.setIdentity(m); Mat4.translate(m, x, y, e[1]); Mat4.rotateY(m, turn(e[1]));
            if (k == MiniRace.BOOST) {
                Mat4.translate(m, 0, 0.06f, 0); Mat4.rotateX(m, -pitch(e[1], e[2])); float pu = 0.75f + 0.25f * (float) Math.sin(t * 7f);
                g.draw(arrows, m, 0.55f * pu, 1.0f * pu, 1.2f * pu, 1, 1f);
            } else if (k == MiniRace.RAMP || k == MiniRace.SMALL_RAMP) { Mat4.rotateX(m, -pitch(e[1] + 2f, e[2])); g.draw(k == MiniRace.RAMP ? ramp : smallRamp, m, 1, 1, 1, 1, 0.1f); }
            else if (k == MiniRace.PINWHEEL) {                                   // chi ci passa sopra la piega; dopo la giravolta gira all'impazzata
                float near = clamp(1f - Math.abs(q.me.z - e[1]) / 2.2f, 1f), lean = Math.max(0f, near) * Math.max(0f, 1f - Math.abs(q.me.lat - e[2]) / 0.9f) * 1.1f;
                float an = 1.6f * t + (e[3] < 0f ? 0f : 34f * (1f - (float) Math.exp(-(t - e[3]) * 1.1f)));
                Mat4.scale(m, 1.12f, 1.12f, 1.12f); Mat4.rotateX(m, lean); g.draw(stick, m, 1, 1, 1, 1, 0.1f);
                Mat4.translate(m, 0, 1.5f, 0); Mat4.rotateZ(m, an); g.draw(wheel, m, 1, 1, 1, 1, 0.3f);
            }
            else if (k == MiniRace.CRATE) { shadow(g, x, y + 0.03f, e[1], 1.7f, 1.7f, 0f, e[4] > 0f ? 0.32f : 0.45f); if (e[4] > 0f) Mat4.translate(m, 0, e[4] + 0.06f * (float) Math.sin(t * 2f + e[1]), 0); g.draw(crate, m, 1.25f, 1.2f, 1.15f, 1, 0.12f); }
            else if (k == MiniRace.ROCK) { Mat4.rotateY(m, e[1]); g.draw(rock, m, 0.75f, 0.78f, 0.85f, 1, 0.05f); }
            else snowman(g, m, t);
        }
    }

    private final FoeModels foes = new FoeModels();
    private final Enemy3 man = new Enemy3(0, 0, true, 0, 0);
    private void snowman(Gfx3D g, float[] mm, float t) { man.type = Enemy3.SNOWMAN; man.face = 0; Mat4.rotateY(mm, (float) Math.PI); Mat4.scale(mm, 1.15f, 1.15f, 1.15f); foes.s4().ice = true; foes.draw(g, mm, man); }

    private void sled(Gfx3D g, MiniRace.Sled s, float t, boolean won) {
        float gy = height(s.z, s.lat), x = MiniRace.cx(s.z) + s.lat, y = gy + s.h, bump = s.ground ? 0.02f * (float) Math.sin(s.z * 2.3f) * Math.min(1f, s.v / 10f) : 0f;
        shadow(g, x, gy + 0.05f, s.z, 1.5f, 2.6f, -pitch(s.z, s.lat), 0.5f / (1f + 0.5f * s.h));
        float[] b = m;
        Mat4.setIdentity(b); Mat4.translate(b, x, y + bump, s.z);
        Mat4.rotateY(b, turn(s.z) + clamp(s.vlat * 0.075f, 0.5f) + (s.stun > 0f ? s.stunAngle : 0f));
        Mat4.rotateX(b, -(s.ground ? pitch(s.z, s.lat) : clamp(s.vh * 0.035f, 0.32f)));
        Mat4.rotateZ(b, -clamp(s.vlat * 0.045f, 0.3f));
        g.draw(sled[s.kind], b, 1, 1, 1, 1, 0.08f);
        Mat4.translate(b, 0, 0.32f, -0.1f);
        if (s == q.me) {
            Mat4.rotateX(b, 0.16f);
            if (q.spinning()) Mat4.rotateY(b, q.spinAngle);
            hero.still = true;
            hero.draw(g, b, t, 0f, 0f, 0f, true, q.spinning(), 0f, 0f);
        } else {
            Mat4.rotateX(b, 0.12f); Mat4.scale(b, 0.92f, 0.92f, 0.92f);
            s.bird.anim = 0f; arctic.near = Math.abs(s.z - q.me.z) < 18f;
            System.arraycopy(b, 0, m2, 0, 16);
            arctic.penguin(g, b, s.bird, true); g.draw(scarf[s.kind], m2, 1, 1, 1, 1, 0.05f);
        }
        if (s.ground && s.v > 4f) for (int i = 0; i < 7; i++) for (int e = -1; e <= 1; e += 2) {      // la neve che schizza dietro i pattini
            float u = (t * 2.6f + i / 7f + s.kind * 0.13f) % 1f, sz = s.z - 0.8f - u * 1.9f;
            fx.add(FireFx.MIST, MiniRace.cx(sz) + s.lat + e * (0.36f + 0.5f * u) - s.vlat * 0.05f * u, height(sz, s.lat) + 0.10f + 0.5f * u * (1f - 0.4f * u), sz, 0.6f + 1.5f * u, 0.5f + 1.1f * u, Mini3.hash(i + s.kind * 9), u, (0.55f + Math.min(0.35f, Math.abs(s.vlat) * 0.08f)) * (1f - u));
        }
        if (s.boost > 0f) for (int i = 0; i < 8; i++) { float u = (t * 3f + i / 8f) % 1f; fx.add(FireFx.SPARK, x + (Mini3.hash(i) - 0.5f) * 0.9f, y + 0.25f + 0.5f * Mini3.hash(i + 9), s.z - 0.8f - 2.6f * u, 0.22f, 0.22f, 0.5f, 0f, 1f - u); }
    }

    private static float clamp(float v, float a) { return v < -a ? -a : v > a ? a : v; }
}
