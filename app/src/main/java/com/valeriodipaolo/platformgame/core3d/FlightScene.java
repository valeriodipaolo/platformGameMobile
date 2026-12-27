package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/** La scena del volo notturno: luna, stelle, un mare di nuvole in basso, anelli d'oro e la nuvoletta del robot. */
final class FlightScene extends MiniScene {
    private static final float CH = 60f, SEA = -34f;
    private final MiniFlight q;
    private final Critters critters = new Critters();
    private final Enemy3 owl = new Enemy3(0, 0, true, 0, 0);
    private Mesh moon, sea, ring, puff, jewel;
    private Mesh[] rock, cap, clouds;
    private float roll, pitch, under, cx, cy;

    FlightScene(MiniFlight q) { this.q = q; owl.type = Enemy3.OWL; owl.mode = 3; }

    private void build() {
        MeshBuilder b = new MeshBuilder(); b.quad(-60, -60, 0, 60, -60, 0, 60, 60, 0, -60, 60, 0, 0, 0, -1, 0, 0, 1, 1);
        moon = b.build(Img.R3H_MOON, true, false); moon.castShadow = false;
        b = new MeshBuilder().color(255, 255, 255);
        for (int i = -14; i < 14; i++) for (int j = -3; j < 25; j++) { float x = i * 40f, z = j * 40f; b.quad(x, 0, z, x + 40f, 0, z, x + 40f, 0, z + 40f, x, 0, z + 40f, 0, 1, 0, x / 160f, z / 160f, x / 160f + 0.25f, z / 160f + 0.25f); }
        sea = b.build(Img.R3H_SEA, false, true); sea.castShadow = false;
        b = new MeshBuilder();                                             // anello: un cerchio d'oro con dieci stelline
        float[][] c = new float[41][]; float[] r = new float[41];
        for (int i = 0; i <= 40; i++) { double a = Math.PI * 2 * i / 40; c[i] = new float[] {MiniFlight.RING_R * (float) Math.cos(a), MiniFlight.RING_R * (float) Math.sin(a), 0}; r[i] = 0.12f; }
        FoeModels.tube(b, c, r, 10, FoeModels.flat(FoeModels.rgb(255, 196, 60)));
        for (int i = 0; i < 10; i++) { double a = Math.PI * 2 * i / 10; star(b, MiniFlight.RING_R * (float) Math.cos(a), MiniFlight.RING_R * (float) Math.sin(a), i % 2 == 0 ? 0.46f : 0.32f, (float) a); }
        ring = b.build(-1, false, true); ring.spec = 0.6f; ring.shine = 40f; ring.castShadow = false;
        b = new MeshBuilder().color(255, 255, 255);                        // la nuvoletta: batuffoli attorno a un cuscino
        Random o = new Random(9);
        b.ellipsoid(0, -0.28f, 0, 0.95f, 0.34f, 1.05f, 20, 12);
        for (int i = 0; i < 13; i++) { double a = Math.PI * 2 * i / 13; float s = 0.34f + 0.16f * o.nextFloat(); b.ellipsoid(0.88f * (float) Math.cos(a), -0.26f + 0.10f * o.nextFloat(), 0.98f * (float) Math.sin(a), s, s * 0.82f, s, 12, 8); }
        for (int i = 0; i < 4; i++) { float s = 0.30f - 0.05f * i; b.ellipsoid(0.12f * (i % 2 == 0 ? 1 : -1), -0.28f + 0.03f * i, -1.35f - 0.34f * i, s, s * 0.8f, s * 1.1f, 10, 8); }
        puff = b.build(-1, false, true); puff.spec = 0.05f;
        rock = new Mesh[4]; cap = new Mesh[4];
        for (int i = 0; i < 4; i++) { rock[i] = SkyfallScene.buildRock(31 + i * 17); cap[i] = SkyfallScene.buildCap(31 + i * 17); }
        int n = (int) ((MiniFlight.LEN + 700f) / CH); clouds = new Mesh[n]; Random d = new Random(74);
        for (int k = 0; k < n; k++) {                                      // cumuli ai lati e in basso, dal più lontano al più vicino
            java.util.ArrayList<float[]> in = new java.util.ArrayList<float[]>();
            for (int i = 0; i < 9; i++) { float side = d.nextBoolean() ? 1 : -1, s = 9f + 15f * d.nextFloat(); in.add(new float[] {side * (30f + s * 0.7f + 95f * d.nextFloat()), SEA + 0.5f * s + 30f * (float) Math.pow(d.nextFloat(), 1.7f), k * CH + CH * d.nextFloat(), s}); }
            for (int i = 0; i < 5; i++) { float s = 10f + 12f * d.nextFloat(); in.add(new float[] {-40f + 80f * d.nextFloat(), SEA + 0.45f * s + 2f * d.nextFloat(), k * CH + CH * d.nextFloat(), s}); }
            java.util.Collections.sort(in, new java.util.Comparator<float[]>() { @Override public int compare(float[] a, float[] e) { return Float.compare(e[2], a[2]); } });
            b = new MeshBuilder();
            for (float[] e : in) {
                int cell = d.nextInt(4); float u0 = (cell % 2) * 0.5f + 0.004f, u1 = u0 + 0.492f, v0 = (cell / 2) * 0.5f + 0.004f, v1 = v0 + 0.492f, t = 0.80f + 0.2f * d.nextFloat();
                b.colorf(t, t, t); float s = e[3]; b.quad(e[0] - s, e[1] - s * 0.62f, e[2], e[0] + s, e[1] - s * 0.62f, e[2], e[0] + s, e[1] + s * 0.62f, e[2], e[0] - s, e[1] + s * 0.62f, e[2], 0, 0.4f, -0.9f, u0, v0, u1, v1);
            }
            clouds[k] = b.build(Img.R3H_CUMULI, true, true); clouds[k].castShadow = false;
        }
        coinMesh();
        b = new MeshBuilder().color(46, 214, 204); b.bipyramid(0, 0, 0, 0.42f, 0.74f, 6); jewel = b.build(-1, false, true); jewel.spec = 0.9f; jewel.shine = 60f; jewel.castShadow = false;
    }

    private static void star(MeshBuilder b, float x, float y, float s, float rot) {
        b.color(255, 226, 120);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 10; i++) {
            double a0 = rot + Math.PI * i / 5, a1 = rot + Math.PI * (i + 1) / 5; float r0 = i % 2 == 0 ? s : s * 0.42f, r1 = i % 2 == 0 ? s * 0.42f : s;
            float[][] v = {{x, y, side * s * 0.34f}, {x + r0 * (float) Math.cos(a0), y + r0 * (float) Math.sin(a0), 0}, {x + r1 * (float) Math.cos(a1), y + r1 * (float) Math.sin(a1), 0}};
            float mx = (float) Math.cos((a0 + a1) / 2) * 0.6f, my = (float) Math.sin((a0 + a1) / 2) * 0.6f;
            for (float[] p : v) b.vert(p[0], p[1], p[2], mx, my, side * 0.8f, 0, 0);
        }
    }

    void render(Gfx3D g, float aspect) {
        if (sea == null) build();
        float t = q.time, d = dt(t), z = q.z, kk = d >= 1f ? 1f : 1f - (float) Math.exp(-d * 6f);
        roll += (-q.vx * 0.05f - roll) * kk; pitch += (-q.vy * 0.035f - pitch) * kk;
        float sh = q.w.shake, sx = 0.12f * sh * (float) Math.sin(t * 47f), sy = 0.12f * sh * (float) Math.sin(t * 59f);
        float bx = MiniFlight.px(z), by = MiniFlight.py(z), ez = z - 7.4f, lz = z + 16f;
        float low = 0f;                                                          // sotto un'isola la camera scende sotto il robot, se no ci finisce dentro
        for (float[] s : q.isles) if (q.y < s[1] && Math.abs(q.x - s[0]) < s[3] + 2f && z > s[2] - s[3] - 16f && z < s[2] + s[3] + 9f) low = 1f;
        under += (low - under) * Math.min(1f, d * 5f);
        // la camera segue la strada senza ritardo, e lo spostamento del robot solo in parte: lo si vede andare dove punta la levetta
        float k2 = d >= 1f ? 1f : 1f - (float) Math.exp(-d * 5f);
        float mx = Math.min(Math.abs(q.ox) * 0.38f, 2.4f), my = Math.min(Math.abs(q.oy) * 0.38f, q.oy < 0f ? 1.1f : 1.6f);      // quanto può scostarsi dal centro dello schermo: scendendo tanto non esce dall'inquadratura
        cx += (q.ox - Math.copySign(mx, q.ox) - cx) * k2; cy += (q.oy - Math.copySign(my, q.oy) - cy) * k2;
        cx = Math.max(q.ox - 4.5f, Math.min(q.ox + 4.5f, cx)); cy = Math.max(q.oy - 2.6f, Math.min(q.oy + 1.8f, cy));
        camera(MiniFlight.px(ez) * 0.4f + bx * 0.6f + cx + sx, (by + cy + 2.3f) * (1f - under) + (q.y - 1.0f) * under + sy, ez, MiniFlight.px(lz) * 0.5f + bx * 0.5f + cx * 0.8f, (MiniFlight.py(lz) * 0.5f + by * 0.5f + cy - Math.max(-0.6f, Math.min(0.6f, cy * 0.25f)) + 0.3f) * (1f - under) + (q.y + 0.6f) * under, lz, 1f, 60f, aspect, 900f);
        fx.clear();
        g.begin(view, proj, 0.15f, 0.21f, 0.36f, 90f, 620f, 0.96f);
        g.grade(0.42f, 0.50f, 0.74f);
        g.lights(DARK);
        g.mood(java.util.Arrays.copyOf(new float[] {0.10f, 0.16f, 0.30f, 0.4f, 1f, 0.72f, 0.36f, 0.20f, 0.44f, 0.54f, 0.72f, 0.06f, 1f, 0.90f, 0.55f, 0.9f, 0, 0, 0, 0, 0, 0, 0, 1e6f}, Gfx3D.MOOD));
        g.time(t);
        backdrop(g, Img.R3H_NIGHT, -1f);
        Mat4.setIdentity(m); Mat4.translate(m, eye[0] + 170f, eye[1] + 128f, ez + 640f); g.draw(moon, m, 1.15f, 1.12f, 1.0f, 1, 1f);
        for (int i = 0; i < 130; i++) {                                          // le stelle, legate all'occhio
            float a = (Mini3.hash(i) - 0.5f) * 900f, h = 18f + 330f * Mini3.hash(i + 500), tw = 0.55f + 0.45f * (float) Math.sin(t * (1f + 2f * Mini3.hash(i + 900)) + i), s = 2.2f + 3.4f * Mini3.hash(i + 700);
            fx.add(FireFx.SPARK, eye[0] + a, eye[1] + h, ez + 600f, s, s, 0.5f, 0f, 0.85f * tw);
        }
        Mat4.setIdentity(m); Mat4.translate(m, 0, SEA, (float) Math.floor(z / 160f) * 160f); g.draw(sea, m, 0.36f, 0.45f, 0.70f, 1, 1f);
        for (int k = clouds.length - 1; k >= 0; k--) if (k * CH + CH > ez && k * CH < z + 640f) g.draw(clouds[k], ident, 0.50f, 0.58f, 0.82f, 0.94f, 1f);
        for (float[] s : q.isles) {
            if (s[2] < ez - 8f || s[2] > z + 400f) continue;
            int i = (int) s[4] & 3; float bob = 0.25f * (float) Math.sin(t * 0.6f + s[4]);
            Mat4.setIdentity(m); Mat4.translate(m, s[0], s[1] + bob * (s[4] == 12f ? 0f : 1f), s[2]); Mat4.rotateY(m, s[4] * 1.7f); Mat4.scale(m, s[3], s[3] * (s[4] == 12f ? MiniFlight.BIG : 1f), s[3]);
            g.draw(rock[i], m, 1.1f, 1.1f, 1.15f, 1, 0.06f); g.draw(cap[i], m, 1.1f, 1.1f, 1.1f, 1, 0.06f);
        }
        if (!q.w.coinOwned && q.coin[2] > ez && q.coin[2] < z + 150f) coin(g, q.coin[0], q.coin[1], q.coin[2], t, 1.9f);
        for (float[] e : q.gems) {
            if (e[3] != 0f || e[2] < ez || e[2] > z + 170f) continue;
            Mat4.setIdentity(m); Mat4.translate(m, e[0], e[1], e[2]); Mat4.rotateY(m, t * 3f + e[2]); g.draw(jewel, m, 1, 1, 1, 1, 0.45f);
        }
        // la polvere di stelle che indica la strada
        for (float p = (float) Math.ceil((z + 3f) / 3.4f) * 3.4f; p < z + 95f && p < MiniFlight.LEN; p += 3.4f) {
            float f = Math.min(1f, (p - z) / 12f) * (1f - (p - z) / 100f), tw = 0.6f + 0.4f * (float) Math.sin(t * 5f + p);
            fx.add(FireFx.SPARK, MiniFlight.px(p) + 0.25f * (float) Math.sin(p * 1.7f + t), MiniFlight.py(p) + 0.25f * (float) Math.cos(p * 1.3f + t), p, 0.85f, 0.85f, 0.5f, 0f, 0.95f * f * tw);
        }
        int next = 0; while (next < q.rings.size() && q.rings.get(next)[3] != 0f) next++;
        for (int i = q.rings.size() - 1; i >= 0; i--) {
            float[] r = q.rings.get(i);
            if (r[2] < ez - 1f || r[2] > z + 260f) continue;
            float s = 1f, a = 1f, em = 0.75f, dim = 1f;
            if (r[3] == 1f) { float u = (t - r[4]) / 0.5f; if (u > 1f) continue; s = 1f + 0.8f * u; }
            else if (r[3] == 2f) { dim = 0.35f; em = 0.2f; } else if (i == next) s = 1f + 0.045f * (float) Math.sin(t * 7f); else dim = 0.82f;
            Mat4.setIdentity(m); Mat4.translate(m, r[0], r[1], r[2]);
            Mat4.rotateY(m, (float) Math.atan((MiniFlight.px(r[2] + 2f) - MiniFlight.px(r[2] - 2f)) / 4f)); Mat4.rotateZ(m, t * 0.8f + i); Mat4.scale(m, s, s, s);
            g.draw(ring, m, dim, dim, dim, a, em);
            if (r[3] == 0f && i < next + 3) for (int k = 0; k < 6; k++) { double an = t * 1.6 + k * 1.047; fx.add(FireFx.SPARK, r[0] + MiniFlight.RING_R * (float) Math.cos(an), r[1] + MiniFlight.RING_R * (float) Math.sin(an), r[2] - 0.1f, 0.8f, 0.8f, 0.5f, 0f, 0.7f); }
        }
        for (float[] s : q.owls) {                                               // i gufi: fermi a mezz'aria, guardano verso chi arriva
            if (s[2] < ez || s[2] > z + 200f) continue;
            float gone = s[3] < 0f ? 0f : (t - s[3]) / 0.9f; if (gone >= 1f) continue;
            float side = Math.signum(s[0] - q.x + 0.01f);
            Mat4.setIdentity(m); Mat4.translate(m, s[0] + side * 9f * gone, s[1] - 0.5f + 0.22f * (float) Math.sin(t * 2.1f + s[2]) + 5f * gone * (1f - gone), s[2] + 6f * gone);
            Mat4.rotateY(m, 3.1416f + 0.12f * (float) Math.sin(t * 1.3f + s[2])); if (gone > 0f) Mat4.rotateZ(m, side * gone * 9f);
            Mat4.scale(m, 2.3f, 2.3f, 2.3f);
            owl.anim = t + s[2]; owl.t = t; owl.x = s[0]; owl.z = s[2]; owl.y = s[1];
            critters.owl(g, m, owl);
        }
        for (int i = 0; i < q.meteors.size(); i++) {
            float[] e = q.meteors.get(i); if (e[2] - z > MiniFlight.METEOR_SEEN || e[2] < z - 12f) continue;
            float[] p = MiniFlight.meteor(e, z);
            if (p[2] < ez - 2f) continue;
            float in = Math.min(1f, (MiniFlight.METEOR_SEEN - (e[2] - z)) / 10f);
            Mat4.setIdentity(m); Mat4.translate(m, p[0], p[1], p[2]); Mat4.rotateY(m, t * 2.1f + i); Mat4.rotateX(m, t * 2.7f); Mat4.scale(m, 1.35f * in, 1.35f * in, 1.35f * in);
            g.draw(rock[i & 3], m, 0.75f, 0.45f, 0.32f, 1, 0.4f);
            for (int k = 0; k < 24; k++) {                                       // la coda di fuoco, all'indietro lungo la corsia
                float u = k / 24f, bz = p[2] + 13f * u, s = 3.4f * in * (1f - 0.6f * u) * Math.max(0f, Math.min(1f, (bz - ez - 2f) / 9f)), an = 6.283f * Mini3.hash(k + i * 31);
                fx.add(FireFx.FLAME, MiniFlight.px(bz) + e[0] + 0.7f * u * (float) Math.cos(an), MiniFlight.py(bz) + e[1] + 0.7f * u * (float) Math.sin(an) + 0.8f * u, bz, s, s, Mini3.hash(k + i * 17), (u + t * 1.7f) % 1f * 0.5f + 0.4f * u, 0.95f);
            }
            fx.add(FireFx.GLOW, p[0], p[1], p[2] - 0.5f, 8f * in, 8f * in, 0.5f, 0f, 0.8f * Math.max(0f, Math.min(1f, (p[2] - ez - 2f) / 9f)));
            for (float a = (float) Math.floor(p[2] / 3f) * 3f; a > z + 4f; a -= 3f) {            // le faville che la precedono: dicono in quale corsia arriva
                float s = 0.75f + 0.25f * (float) Math.sin(a * 0.9f + t * 16f);
                fx.add(FireFx.FLAME, MiniFlight.px(a) + e[0], MiniFlight.py(a) + e[1], a, s, s, Mini3.hash((int) a), 0.25f, 0.9f * in);
            }
        }
        robot(g, t);
        for (int i = 0; i < 26; i++) {                                           // aria che scorre: dà il senso della velocità
            float a = 6.283f * Mini3.hash(i + 60), rr = 4f + 9f * Mini3.hash(i + 90), pz = ez + 60f * ((Mini3.hash(i + 30) - z / 60f % 1f + 2f) % 1f);
            fx.add(FireFx.SPARK, eye[0] + rr * (float) Math.cos(a), eye[1] + rr * (float) Math.sin(a), pz, 0.12f, 0.12f, 0.5f, 0f, 0.45f);
        }
        bursts(g, q);
        particles(g);
        g.end();
    }

    private void robot(Gfx3D g, float t) {
        World3D w = q.w;
        for (int i = 0; i < 16; i++) { float u = (t * 1.6f + i / 16f) % 1f; fx.add(FireFx.SPARK, q.x + (Mini3.hash(i + (int) (t * 1.6f + i / 16f)) - 0.5f) * 1.2f - q.vx * 0.10f * u, q.y - 0.1f - 0.5f * u, q.z - 1.2f - 3.4f * u, 0.34f * (1f - 0.5f * u), 0.34f * (1f - 0.5f * u), 0.5f, 0f, 0.8f * (1f - u)); }
        if (w.state == World3D.PLAYING && w.invuln > 0f && q.hitT > 0.16f && (int) (t * 14f) % 2 == 0) return;
        float[] b = m;
        Mat4.setIdentity(b); Mat4.translate(b, q.x, q.y + 0.06f * (float) Math.sin(t * 2.6f), q.z);
        if (w.state == World3D.DYING) Mat4.rotateX(b, w.stateTime * 3f);
        Mat4.rotateY(b, q.vx * 0.03f); Mat4.rotateX(b, pitch); Mat4.rotateZ(b, roll);
        g.draw(puff, b, 0.80f, 0.86f, 1.0f, 1, 0.16f);
        if (q.spinning()) Mat4.rotateY(b, q.spinAngle);
        hero.flash = q.hitT < 0.16f ? 1f - q.hitT / 0.16f : 0f;
        hero.still = true;
        hero.draw(g, b, t, 0f, 0f, 0f, true, q.spinning(), 0f, 0f);
    }
}
