package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/**
 * Disegno della caduta dal cielo: la camera sta sopra il robot e guarda in giù, verso il mare e l'isola lontanissima che
 * cresce man mano; strati di nuvole da attraversare, scie di velocità, isolotti sospesi, falchi e nuvole temporalesche,
 * gemme e gettone; vicino all'isola il paracadute e l'atterraggio sul bersaglio.
 */
final class SkyfallScene {
    private Mesh sea, swell, shallow, island, beach, target, palms, puff, streak, gem, coin, canopy, cords, rockTop;
    private Mesh[] rockMesh;
    private float[][][] cloudPuffs;
    private final HeroModel hero = new HeroModel();
    private final FoeModels foes = new FoeModels();
    private Mesh farIsles;
    private final float[] view = new float[16], proj = new float[16], m = new float[16], m2 = new float[16];
    private float camX, camZ, camY, lastT = -1;
    private boolean init;

    private void build() {
        MeshBuilder b = new MeshBuilder();
        float r = 2600f;
        b.colorf(0.3f, 0.55f, 0.8f);
        b.quad(-r, 0, -r, r, 0, -r, r, 0, r, -r, 0, r, 0, 1, 0, -r / 14, -r / 14, r / 14, r / 14);
        sea = b.build(Img.R3J_WATER, false, true);
        sea.castShadow = false;
        sea.fogK = 0.5f;                                               // il mare si vede blu sotto la foschia, non un velo bianco
        // mare aperto a grande scala sopra le increspature: onde lunghe, chiazze di vento, schiuma sulle creste (un riquadro ogni 1400 m)
        b = new MeshBuilder();
        b.colorf(1f, 1f, 1f);
        b.quad(-r, 0.05f, -r, r, 0.05f, -r, r, 0.05f, r, -r, 0.05f, r, 0, 1, 0, -r / 1400, -r / 1400, r / 1400, r / 1400);
        swell = b.build(Img.R3S_OCEAN, false, true);
        swell.castShadow = false;
        swell.fogK = 0.5f;
        swell.spec = 0f;                                               // niente riflesso del sole: da lassù sbiancava tutto il mare
        // isole lontane all'orizzonte: colline verdi su un anello di sabbia, con la laguna chiara attorno
        b = new MeshBuilder();
        java.util.Random ri = new java.util.Random(57);
        for (int k = 0; k < 9; k++) {
            float an = ri.nextFloat() * 6.283f, d = 320f + 700f * ri.nextFloat(), rad = 18f + 40f * ri.nextFloat();
            float x = (float) Math.cos(an) * d, z = (float) Math.sin(an) * d;
            b.colorf(0.3f, 0.62f, 0.66f);
            b.ring(x, 0.2f, z, rad * 1.15f, rad * 1.6f, 24);
            b.colorf(0.86f, 0.78f, 0.58f);
            b.ellipsoid(x, 0f, z, rad * 1.18f, rad * 0.12f, rad * 1.1f, 16, 5);
            b.colorf(0.22f, 0.46f, 0.2f);
            b.ellipsoid(x + rad * 0.1f, 0f, z, rad * 1.02f, rad * 0.5f, rad * 0.95f, 14, 7);
            b.colorf(0.3f, 0.56f, 0.25f);
            b.ellipsoid(x - rad * 0.25f, 0f, z + rad * 0.2f, rad * 0.6f, rad * 0.75f, rad * 0.6f, 12, 7);
        }
        farIsles = b.build(-1, false, true);
        farIsles.castShadow = false;
        farIsles.fogK = 0.6f;
        b = new MeshBuilder();                                        // laguna chiara attorno all'isola
        b.colorf(0.55f, 0.95f, 0.9f);
        b.ring(0, 0.03f, 0, Skyfall.ISLE_R + 3.5f, Skyfall.ISLE_R + 14f, 48);
        shallow = b.build(-1, true, true);
        shallow.castShadow = false;
        island = buildIsland();
        beach = buildBeach();
        target = buildTarget();
        palms = buildPalms();
        b = new MeshBuilder();                                        // cumulo a batuffoli: cima luminosa, pancia piatta in ombra
        Scene3D.cloudCluster(b, 0, 0, 0, 0.85f, 0.45f, 0.85f, 6, new java.util.Random(41), new float[] {1.12f, 1.12f, 1.12f});
        puff = b.build(-1, true, true);
        puff.castShadow = false;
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
        canopy = buildChute();
        cords = buildCords();
        rockMesh = new Mesh[4];
        for (int i = 0; i < 4; i++) rockMesh[i] = buildRock(31 + i * 17);
        b = new MeshBuilder();
        b.color(120, 180, 80);
        int mk = b.mark();
        b.ellipsoid(0, 0.42f, 0, 0.92f, 0.16f, 0.92f, 16, 6);
        b.rough(mk, 0.04f, 3f, 5);
        rockTop = b.build(Img.R3_GRASS, false, true);
        Random rr = new Random(48);
        cloudPuffs = new float[Skyfall.CLOUDS.length][46][];
        for (int l = 0; l < Skyfall.CLOUDS.length; l++) {
            for (int i = 0; i < cloudPuffs[l].length; i++) {
                double a = rr.nextFloat() * 2 * Math.PI;
                float d = 4f + (float) Math.sqrt(rr.nextFloat()) * 70f;
                cloudPuffs[l][i] = new float[] {(float) Math.cos(a) * d, Skyfall.CLOUDS[l] + (rr.nextFloat() - 0.5f) * 10f, (float) Math.sin(a) * d, 5f + rr.nextFloat() * 9f};
            }
        }
    }

    // ------------------------------------------------------------------ modelli

    private static Mesh buildIsland() {
        MeshBuilder b = new MeshBuilder();
        int n = 48, rings = 6;
        float R = Skyfall.ISLE_R, H = Skyfall.ISLE_Y;
        for (int i = 0; i < rings; i++) {
            float r0 = R * i / rings, r1 = R * (i + 1) / rings;
            float y0 = H + 0.6f * (1 - (r0 / R) * (r0 / R)), y1 = H + 0.6f * (1 - (r1 / R) * (r1 / R));
            for (int j = 0; j < n; j++) {
                double a0 = 2 * Math.PI * j / n, a1 = 2 * Math.PI * (j + 1) / n;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                float k = 0.92f + 0.12f * (float) Math.sin(j * 1.7f + i * 2.3f);
                b.colorf(0.62f * k, 0.86f * k, 0.46f * k);
                b.quad(r0 * c0, y0 - 0.6f + 0.6f, r0 * s0, r0 * c1, y0, r0 * s1, r1 * c1, y1, r1 * s1, r1 * c0, y1, r1 * s0, 0, 1, 0, r0 * c0 / 3, r0 * s0 / 3, r1 * c1 / 3, r1 * s1 / 3);
            }
        }
        Mesh m = b.build(Img.R3_GRASS, false, true);
        m.castShadow = false;
        return m;
    }

    private static Mesh buildBeach() {
        MeshBuilder b = new MeshBuilder();
        int n = 48;
        float R = Skyfall.ISLE_R, H = Skyfall.ISLE_Y;
        float[][] prof = {{R, H}, {R + 1.2f, H - 0.7f}, {R + 3.4f, 0.35f}, {R + 5f, -0.6f}};
        for (int i = 0; i < prof.length - 1; i++) {
            for (int j = 0; j < n; j++) {
                double a0 = 2 * Math.PI * j / n, a1 = 2 * Math.PI * (j + 1) / n;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                float ra = prof[i][0], ya = prof[i][1], rb = prof[i + 1][0], yb = prof[i + 1][1];
                if (i == 0) b.colorf(0.62f, 0.56f, 0.44f); else b.colorf(1f, 0.94f, 0.8f);
                float ny = 0.6f;
                b.quad(ra * c0, ya, ra * s0, ra * c1, ya, ra * s1, rb * c1, yb, rb * s1, rb * c0, yb, rb * s0, c0 * 0.6f, ny, s0 * 0.6f, ra * c0 / 3, ra * s0 / 3, rb * c1 / 3, rb * s1 / 3);
            }
        }
        Mesh m = b.build(Img.R3J_SAND, false, true);
        m.castShadow = false;
        return m;
    }

    /** Bersaglio d'atterraggio: cerchi bianchi e rossi al centro dell'isola. */
    private static Mesh buildTarget() {
        MeshBuilder b = new MeshBuilder();
        float y = Skyfall.ISLE_Y + 0.62f;
        float[] rs = {0.9f, 2.0f, 3.1f, 4.2f};
        for (int i = 0; i < rs.length; i++) {
            if (i % 2 == 0) b.color(222, 40, 40); else b.color(248, 248, 244);
            b.ring(0, y + 0.004f * (rs.length - i), 0, i == 0 ? 0f : rs[i - 1], rs[i], 40);
        }
        Mesh m = b.build(-1, false, true);
        m.castShadow = false;
        return m;
    }

    private static Mesh buildPalms() {
        MeshBuilder b = new MeshBuilder();
        Random r = new Random(9);
        for (int k = 0; k < 9; k++) {
            double a = 2 * Math.PI * k / 9 + r.nextFloat() * 0.4f;
            float d = 9f + r.nextFloat() * 5.5f, x = (float) Math.cos(a) * d, z = (float) Math.sin(a) * d;
            float y = Skyfall.ISLE_Y + 0.6f * (1 - (d / Skyfall.ISLE_R) * (d / Skyfall.ISLE_R)) - 0.1f;
            float h = 4.2f + r.nextFloat() * 1.8f, lx = (float) Math.cos(a) * 0.9f, lz = (float) Math.sin(a) * 0.9f;
            int n = 7;
            float[][] c = new float[n][];
            float[] rad = new float[n];
            for (int i = 0; i < n; i++) {
                float t = i / (float) (n - 1);
                c[i] = new float[] {x + lx * t * t * h * 0.35f, y + t * h, z + lz * t * t * h * 0.35f};
                rad[i] = 0.2f - 0.08f * t;
            }
            FoeModels.tube(b, c, rad, 7, FoeModels.flat(FoeModels.rgb(150, 116, 80)));
            float[] top = c[n - 1];
            int fronds = 8;
            for (int f = 0; f < fronds; f++) {
                float az = f * 6.283f / fronds + r.nextFloat() * 0.3f, ca = (float) Math.cos(az), sa = (float) Math.sin(az);
                float len = 2.2f + 0.6f * r.nextFloat(), up = 0.6f;
                for (int i = 0; i < 8; i++) {
                    float t0 = i / 8f, t1 = (i + 1) / 8f;
                    float x0 = top[0] + ca * len * t0, z0 = top[2] + sa * len * t0, y0 = top[1] + up * t0 - 0.75f * t0 * t0 * len;
                    float x1 = top[0] + ca * len * t1, z1 = top[2] + sa * len * t1, y1 = top[1] + up * t1 - 0.75f * t1 * t1 * len;
                    float wl = 0.55f * (1 - t0 * 0.7f);
                    for (int sg = -1; sg <= 1; sg += 2) {
                        float px = (x0 + x1) / 2 - sa * sg * wl, pz = (z0 + z1) / 2 + ca * sg * wl, py = (y0 + y1) / 2 - wl * 0.6f;
                        b.colorf(0.24f, 0.56f, 0.2f);
                        b.vert(x0, y0, z0, 0, 1, 0, 0.5f, 0.5f);
                        b.vert(x1, y1, z1, 0, 1, 0, 0.5f, 0.5f);
                        b.vert(px, py, pz, 0, 1, 0, 0.5f, 0.5f);
                        b.vert(x1, y1, z1, 0, 1, 0, 0.5f, 0.5f);
                        b.vert(x0, y0, z0, 0, 1, 0, 0.5f, 0.5f);
                        b.vert(px, py, pz, 0, 1, 0, 0.5f, 0.5f);
                    }
                }
            }
        }
        Mesh m = b.build(-1, false, true);
        m.spec = 0.1f;
        return m;
    }

    /** Isolotto sospeso: roccia rovesciata a punta (raggio 1), cima d'erba disegnata a parte. */
    private static Mesh buildRock(int seed) {
        MeshBuilder b = new MeshBuilder();
        b.color(150, 140, 128);
        b.rock(0, 0.05f, 0, 1f, 0.42f, 1f, seed, 14, 8);
        b.color(128, 118, 106);
        b.rock(0, -0.38f, 0, 0.62f, 0.5f, 0.62f, seed + 1, 12, 7);
        b.color(110, 100, 92);
        b.rock(0, -0.8f, 0, 0.3f, 0.32f, 0.3f, seed + 2, 10, 6);
        Mesh m = b.build(Img.R3_ROCK, false, true);
        m.spec = 0.1f;
        return m;
    }

    /** Vela a spicchi rossi e bianchi, a cupola. */
    private static Mesh buildChute() {
        MeshBuilder b = new MeshBuilder();
        int seg = 12, rings = 5;
        for (int j = 0; j < seg; j++) {
            if (j % 2 == 0) b.color(226, 54, 48); else b.color(250, 246, 236);
            for (int i = 0; i < rings; i++) {
                double p0 = Math.PI / 2 * i / rings, p1 = Math.PI / 2 * (i + 1) / rings;
                double a0 = 2 * Math.PI * j / seg, a1 = 2 * Math.PI * (j + 1) / seg;
                float[][] q = new float[4][];
                double[][] pa = {{p0, a0}, {p0, a1}, {p1, a1}, {p1, a0}};
                for (int k = 0; k < 4; k++) {
                    float sp = (float) Math.sin(pa[k][0]), cp = (float) Math.cos(pa[k][0]);
                    q[k] = new float[] {sp * (float) Math.cos(pa[k][1]) * 2.6f, cp * 1.3f, sp * (float) Math.sin(pa[k][1]) * 2.6f};
                }
                for (int f = 0; f < 2; f++) {
                    float s = f == 0 ? 1 : -1;
                    int[] o = f == 0 ? new int[] {0, 1, 2, 0, 2, 3} : new int[] {0, 2, 1, 0, 3, 2};
                    for (int k : o) {
                        float l = (float) Math.sqrt(q[k][0] * q[k][0] + q[k][1] * q[k][1] + q[k][2] * q[k][2]);
                        b.vert(q[k][0], q[k][1], q[k][2], s * q[k][0] / l, s * q[k][1] / l, s * q[k][2] / l, 0.5f, 0.5f);
                    }
                }
            }
        }
        Mesh m = b.build(-1, false, true);
        m.spec = 0.3f;
        return m;
    }

    private static Mesh buildCords() {
        MeshBuilder b = new MeshBuilder();
        b.color(60, 60, 64);
        for (int j = 0; j < 12; j += 2) {
            double a = 2 * Math.PI * j / 12;
            float ex = (float) Math.cos(a) * 2.6f, ez = (float) Math.sin(a) * 2.6f;
            FoeModels.tube(b, ex, 0, ez, (j < 6 ? 0.25f : -0.25f), -2.6f, 0, 0.012f, 0.012f, 4, FoeModels.flat(FoeModels.rgb(60, 60, 64)));
        }
        Mesh m = b.build(-1, false, true);
        m.castShadow = false;
        return m;
    }

    // ------------------------------------------------------------------ disegno

    void render(World3D w, Gfx3D g, float aspect) {
        Skyfall s = w.sky;
        if (sea == null) build();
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
        Mat4.perspective(proj, 60f, aspect, 0.3f, 3000f);
        float alt = Math.max(0f, s.y);
        float fogEnd = 300f + alt * 1.1f;                              // il mare si vede anche da altissimo, velato
        g.begin(view, proj, 0.7f, 0.84f, 0.98f, 60f + alt * 0.3f, fogEnd, 0.7f);
        g.grade(1.04f, 1.02f, 0.98f);
        g.time(s.time);
        float[] id = Mat4.identity();
        if (alt < 60f) g.draw(sea, id, 1, 1, 1, 1, 0);                // vicino all'acqua le increspature fini
        else g.draw(swell, id, 1, 1, 1, 1, 0);                        // dall'alto le onde lunghe del mare aperto
        g.draw(farIsles, id, 1, 1, 1, 1, 0);
        g.draw(shallow, id, 1, 1, 1, 0.55f, 0.2f);
        g.draw(island, id, 1, 1, 1, 1, 0);
        g.draw(beach, id, 1, 1, 1, 1, 0);
        g.draw(target, id, 1, 1, 1, 1, 0.2f);
        g.draw(palms, id, 1, 1, 1, 1, 0);

        float yMin = s.y - 160f, yMax = s.y + 14f;
        for (float[] r : s.rocks) {
            if (r[1] < yMin || r[1] > yMax) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, r[0], r[1], r[2]);
            Mat4.rotateY(m, r[4]);
            Mat4.scale(m, r[3], r[3] * 1.3f, r[3]);
            g.draw(rockMesh[(int) r[4] & 3], m, 1, 1, 1, 1, 0);
            g.draw(rockTop, m, 1, 1, 1, 1, 0);
        }
        for (Enemy3 e : s.foes) {
            if (e.y < yMin || e.y > yMax || (e.dead && !e.flung)) continue;
            if (e.dead && e.y < s.y - 60f) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, e.x, e.y, e.z);
            Mat4.rotateY(m, e.yaw);
            if (e.type == Enemy3.STORM) Mat4.scale(m, 1.6f, 1.6f, 1.6f);
            else Mat4.scale(m, 1.5f, 1.5f, 1.5f);
            if (e.flung) Mat4.rotateX(m, e.anim * 6f);
            float yy = e.y;
            if (e.type == Enemy3.STORM) e.y = Skyfall.BOLT / 1.6f;     // il fulmine lungo quanto la scarica vera (il disegno usa la quota)
            foes.draw(g, m, e);
            e.y = yy;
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

        // strati di nuvole: si attraversano (sbuffi trasparenti), sotto il robot e attorno
        for (int l = 0; l < Skyfall.CLOUDS.length; l++) {
            float cy = Skyfall.CLOUDS[l];
            if (cy < s.y - 220f || cy > s.y + 30f) continue;
            for (float[] p : cloudPuffs[l]) {
                float near = Math.abs(p[1] - s.y) < p[3] * 0.6f && Math.hypot(p[0] - s.x, p[2] - s.z) < p[3] ? 0.5f : 1f;
                for (int q = 0; q < 3; q++) {                       // tre gusci uno dentro l'altro: bordi sfumati, cuore pieno
                    float sc = 1f - q * 0.22f;
                    Mat4.setIdentity(m);
                    Mat4.translate(m, p[0], p[1], p[2]);
                    Mat4.scale(m, p[3] * sc, p[3] * sc, p[3] * sc);
                    g.draw(puff, m, 1, 1, 1, 0.2f * near, 0.55f);
                }
            }
        }
        // scie di velocità: righe bianche che salgono attorno al robot (più fitte in caduta libera)
        if (!s.landed && s.chuteT < 0) {
            float sp = -s.vy;
            for (int i = 0; i < 40; i++) {                            // ferme nel mondo: spostandosi di lato le si vede scorrere
                float a = hash(i) * 6.283f, d = (float) Math.sqrt(hash(i + 50)) * 24f;
                float off = ((hash(i + 100) * 40f + s.time * sp) % 40f);
                Mat4.setIdentity(m);
                Mat4.translate(m, (float) Math.cos(a) * d, s.y - 22f + off, (float) Math.sin(a) * d);
                Mat4.scale(m, 1f, 1.5f + sp * 0.12f, 1f);
                g.draw(streak, m, 1, 1, 1, 0.22f * Math.min(1f, sp / 20f), 1f);
            }
        }
        g.end();
    }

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
