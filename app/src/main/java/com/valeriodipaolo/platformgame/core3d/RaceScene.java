package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/** La scena della gara di slitte: la conca di neve che scende fra gli abeti sotto l'aurora, le slitte, i pinguini. */
final class RaceScene extends MiniScene {
    private static final float CH = 40f, STEP = 2f, END = MiniRace.LEN + 200f;
    private static final float[] LAT = {-60, -44, -32, -23, -17, -12.5f, -9.5f, -7.6f, -6.4f, -5.6f, -4.8f, -4.0f, -3f, -2f, -1f, 0, 1f, 2f, 3f, 4.0f, 4.8f, 5.6f, 6.4f, 7.6f, 9.5f, 12.5f, 17, 23, 32, 44, 60};
    private MiniRace q;
    private final Arctic arctic = new Arctic();
    private Mesh[] snow, trees;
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
        snow = new Mesh[nc]; trees = new Mesh[nc];
        Random r = new Random(71);
        for (int c = 0; c < nc; c++) {
            float z0 = c * CH - CH;
            MeshBuilder b = new MeshBuilder();
            for (float z = z0; z < z0 + CH - 0.01f; z += STEP) for (int i = 0; i + 1 < LAT.length; i++) for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float lat = LAT[k == 1 || k == 2 ? i + 1 : i], zz = z + (k >= 2 ? STEP : 0f), x = MiniRace.cx(zz) + lat, y = height(zz, lat), e = 0.4f;
                float nx = height(zz, lat - e) - height(zz, lat + e), nz = height(zz - e, lat) - height(zz + e, lat), l = (float) Math.sqrt(nx * nx + nz * nz + 4f * e * e);
                float a = Math.abs(lat), t = 0.9f + 0.18f * n(x * 0.35f, zz * 0.35f, 3);
                if (a < 5f) { float groove = 0.5f + 0.5f * (float) Math.sin(lat * 5.2f + n(0, zz * 0.05f, 2) * 6f); t *= 0.70f + 0.20f * groove; b.colorf(t * 0.74f, t * 0.90f, t * 1.05f); }      // neve battuta: i solchi delle slitte
                else b.colorf(t, t * 1.0f, t * 1.02f);
                b.vert(x, y, zz, nx / l, 2f * e / l, nz / l, x * 0.22f, zz * 0.22f);
            }
            snow[c] = b.build(Img.R3B_GRASS, false, true); snow[c].castShadow = false; snow[c].spec = 0.10f; snow[c].shine = 24f;
            b = new MeshBuilder();
            for (int i = 0; i < 46; i++) {
                float z = z0 + CH * r.nextFloat(), a = 9.4f + 40f * (float) Math.pow(r.nextFloat(), 1.5f), lat = r.nextBoolean() ? a : -a, h = 5f + 5f * r.nextFloat();
                if (Math.abs(z - 862f) < 6f && lat < 0f && a < 13f) continue;
                tree(b, MiniRace.cx(z) + lat, height(z, lat) - 0.25f, z, h, r.nextFloat() * 3f);
            }
            if (z0 <= 853f && z0 + CH > 853f) tree(b, MiniRace.cx(853f) - 7.1f, height(853f, -7.1f) - 0.3f, 853f, 7.5f, 0.4f);      // l'abete che nasconde il gettone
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
        pole = SkiModels.pistePole();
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
        Mesh q = b.build(-1, false, true); q.spec = 0.35f; q.shine = 30f; return q;
    }

    /** Sciarpa del pinguino, col capo che vola indietro. */
    private static Mesh scarfMesh(int[] c) {
        MeshBuilder b = new MeshBuilder();
        FoeModels.Paint p = FoeModels.flat(FoeModels.rgb(c[0], c[1], c[2]));
        float[][] o = new float[17][]; float[] r = new float[17];
        for (int i = 0; i <= 16; i++) { double a = Math.PI * 2 * i / 16; o[i] = new float[] {0.20f * (float) Math.cos(a), 1.17f + 0.02f * (float) Math.sin(a * 2), 0.01f + 0.20f * (float) Math.sin(a)}; r[i] = 0.058f; }
        FoeModels.tube(b, o, r, 10, p);
        FoeModels.tube(b, new float[][] {{0.10f, 1.17f, -0.17f}, {0.13f, 1.19f, -0.36f}, {0.10f, 1.15f, -0.56f}, {0.15f, 1.18f, -0.76f}}, new float[] {0.05f, 0.06f, 0.065f, 0.05f}, 8, p);
        return b.build(-1, false, true);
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
        return b.build(-1, false, true);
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
        return b.build(-1, false, true);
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
        g.grade(0.34f, 0.44f, 0.66f);
        g.lights(DARK);
        float a1 = 0.5f + 0.5f * (float) Math.sin(t * 0.21f);
        float[] mood = java.util.Arrays.copyOf(new float[] {0.08f, 0.32f + 0.10f * a1, 0.42f, 0.5f, 0.3f, 0.7f, 0.9f, 0.40f, 0.80f, 0.90f, 1f, 0.1f, 0.86f, 0.95f, 1f, 0.8f, 0, 0, 0, 0, 0, 0, 0, 1e6f}, Gfx3D.MOOD);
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
            g.draw(snow[c], ident, 1, 1, 1, 1, 0f); g.draw(trees[c], ident, 1, 1, 1, 1, 0.12f);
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
