package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/** La scena del pompiere: la radura, lo stagno, gli alberi ancora verdi e tutt'intorno il bosco bruciato sotto il cielo di fuoco. */
final class FireScene extends MiniScene {
    private final MiniFire q;
    private Mesh grass, burnt, pond, rim, fir, dead, stump, glow, boughs, mountains, drop, tufts, target;
    private float rain;

    FireScene(MiniFire q) { this.q = q; }

    static float height(float x, float z) {
        float r = (float) Math.hypot(x, z), n = Scene3D.vnoise(x * 0.16f + 50f, z * 0.16f + 50f, 4);
        if (r < 4.2f) return -0.32f * Mini3.smooth((3.0f - r) / 1.2f);
        float out = Mini3.smooth((r - 13.8f) / 9f);
        return 0.10f * (n - 0.5f) * Math.min(1f, (r - 4.2f)) + out * (1.0f + 2.4f * n) * (z < -8f ? 0.25f : 1f);
    }

    private static Mesh terrain(boolean green) {
        MeshBuilder b = new MeshBuilder(); float st = 1f, R = green ? 16f : 58f;
        for (float x = -R; x < R; x += st) for (float z = green ? -R : -34f; z < R; z += st) {
            float c = (float) Math.hypot(x + st / 2, z + st / 2);
            if (green ? c > 16.5f : c < 14.8f) continue;
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float ax = x + (k == 1 || k == 2 ? st : 0f), az = z + (k >= 2 ? st : 0f), r = (float) Math.hypot(ax, az), y = height(ax, az) + (green ? 0.02f : 0f), e = 0.4f;
                float nx = height(ax - e, az) - height(ax + e, az), nz = height(ax, az - e) - height(ax, az + e), l = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
                float t = 0.8f + 0.35f * Scene3D.vnoise(ax * 0.4f + 9f, az * 0.4f + 9f, 8), edge = Mini3.smooth((r - 11.5f) / 4.5f + 0.6f * (Scene3D.vnoise(ax * 0.7f + 30f, az * 0.7f + 30f, 6) - 0.5f));
                if (green) b.colorf(t * (1f - 0.62f * edge), t * (1f - 0.76f * edge), t * (1f - 0.72f * edge)); else b.colorf(t, t, t);      // ai margini l'erba è bruciacchiata
                b.vert(ax, y, az, nx / l, 2 * e / l, nz / l, ax * 0.24f, az * 0.24f);
            }
        }
        Mesh q = b.build(green ? Img.R3_GRASS : Img.R3C_FOREST, false, true); q.castShadow = false; return q;
    }

    private static void card(MeshBuilder b, float x, float y, float z, float h, float w, float a, float t) {
        for (int k = 0; k < 3; k++) {
            float c = (float) Math.cos(a + k * 1.047f), s = (float) Math.sin(a + k * 1.047f); b.colorf(t, t, t);
            b.quad(x - c * w, y, z - s * w, x + c * w, y, z + s * w, x + c * w, y + h, z + s * w, x - c * w, y + h, z - s * w, 0, 0.8f, -0.6f, 0, 0, 1, 1);
        }
    }

    private void build() {
        grass = terrain(true); burnt = terrain(false);
        MeshBuilder b = new MeshBuilder().color(255, 255, 255);
        for (int i = 0; i < 40; i++) { double a0 = Math.PI * 2 * i / 40, a1 = Math.PI * 2 * (i + 1) / 40; float r = 2.62f; float[][] v = {{0, 0}, {r * (float) Math.cos(a0), r * (float) Math.sin(a0)}, {r * (float) Math.cos(a1), r * (float) Math.sin(a1)}}; for (float[] p : v) b.vert(p[0], -0.10f, p[1], 0, 1, 0, p[0] * 0.3f, p[1] * 0.3f); }
        pond = b.build(Img.R3D_WATER, true, true); pond.castShadow = false; pond.spec = 0.9f; pond.shine = 70f;
        b = new MeshBuilder().color(190, 186, 176); Random r = new Random(5);
        for (int i = 0; i < 26; i++) { double a = Math.PI * 2 * i / 26; float s = 0.22f + 0.16f * r.nextFloat(), d = 2.72f + 0.12f * r.nextFloat(); b.rock(d * (float) Math.cos(a), 0.02f, d * (float) Math.sin(a), s * 1.2f, s * 0.75f, s, i * 7 + 1, 9, 6); }
        rim = b.build(Img.R3_ROCK, false, true);
        b = new MeshBuilder(); card(b, 0, -0.1f, 0, 1f, 0.27f, 0.3f, 1f); fir = b.build(Img.R3_FIRTREE, false, true); fir.cutout = true; fir.peek = true;
        b = new MeshBuilder(); card(b, 0, -0.1f, 0, 1f, 0.27f, 0.3f, 1f); Mesh one = b.build(Img.R3C_TREE, false, true); one.cutout = true; target = one;
        MeshBuilder cards = new MeshBuilder(); b = new MeshBuilder();
        for (int i = 0; i < 170; i++) {                                    // il bosco bruciato: fusti neri con qualche ramo, aperto dalla parte della camera
            float a = 6.283f * r.nextFloat(), d = 15.8f + 36f * (float) Math.pow(r.nextFloat(), 1.3f), x = d * (float) Math.cos(a), z = d * (float) Math.sin(a), h = 6f + 6f * r.nextFloat(), w = 0.22f + 0.2f * r.nextFloat(), y = height(x, z) - 0.2f, lx = (r.nextFloat() - 0.5f) * 1.4f, lz = (r.nextFloat() - 0.5f) * 1.4f;
            if (z < -6f && Math.abs(x) < 17f || z < -30f) continue;
            int seg = 8; float[][] c = {{x, y, z}, {x + lx * 0.3f, y + h * 0.4f, z + lz * 0.3f}, {x + lx, y + h, z + lz}}; float[] rr = {w * 1.5f, w, w * 0.25f};
            b.colorf(0.5f, 0.45f, 0.42f); FoeModels.tube(b, c, rr, seg, FoeModels.flat(new float[] {0.42f, 0.36f, 0.33f}));
            if (d < 34f) for (int k = 0; k < 7; k++) {
                float u = 0.32f + 0.62f * k / 7f, an = k * 2.4f + a * 5f, len = (1.0f - 0.65f * u) * (1.6f + 1.4f * r.nextFloat()), cs = (float) Math.cos(an), sn = (float) Math.sin(an), bx = x + lx * u, by = y + h * u, bz = z + lz * u, wd = len * 0.30f;
                cards.colorf(1f, 1f, 1f); cards.quad(bx - sn * wd, by, bz + cs * wd, bx + cs * len - sn * wd, by - 0.25f * len, bz + sn * len + cs * wd, bx + cs * len + sn * wd, by - 0.25f * len, bz + sn * len - cs * wd, bx + sn * wd, by, bz - cs * wd, 0, 1, 0, 0, 0, 1, 1);
            }
        }
        dead = b.build(Img.R3_BARK, false, true); dead.castShadow = false;
        boughs = cards.build(Img.R3C_BRANCH, false, true); boughs.cutout = true; boughs.castShadow = false;
        b = new MeshBuilder();
        for (int i = 0; i < 260; i++) {
            float a = 6.283f * r.nextFloat(), d = 3.2f + 10.5f * (float) Math.sqrt(r.nextFloat()), x = d * (float) Math.cos(a), z = d * (float) Math.sin(a), h = 0.35f + 0.3f * r.nextFloat(), w = h * 0.8f, c = (float) Math.cos(i), s = (float) Math.sin(i), t = 0.75f + 0.35f * r.nextFloat() - 0.4f * Mini3.smooth((d - 11f) / 3f);
            b.colorf(t, t, t); b.quad(x - c * w, height(x, z) - 0.03f, z - s * w, x + c * w, height(x, z) - 0.03f, z + s * w, x + c * w, height(x, z) + h, z + s * w, x - c * w, height(x, z) + h, z - s * w, 0, 1, 0, 0, 0, 1, 1);
        }
        tufts = b.build(Img.R3_TUFT, false, true); tufts.cutout = true; tufts.castShadow = false;
        b = new MeshBuilder().color(150, 130, 120); b.cylinder(0, -0.1f, 0.85f, 0, 0.82f, 0.62f, 18, false, false); int k = b.mark();
        for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * i / 6 + 0.4; FoeModels.tube(b, 0.55f * (float) Math.cos(a), 0.22f, 0.55f * (float) Math.sin(a), 1.25f * (float) Math.cos(a), -0.05f, 1.25f * (float) Math.sin(a), 0.2f, 0.06f, 8, FoeModels.flat(FoeModels.rgb(150, 130, 120))); }
        stump = b.build(Img.R3_BARK, false, true);
        b = new MeshBuilder().color(255, 120, 30); b.cylinder(0, 0.70f, 0.72f, 0, 0.6f, 0.6f, 18, true, false); glow = b.build(-1, false, true);
        b = new MeshBuilder(); b.quad(-330, -4, 0, 330, -4, 0, 330, 78, 0, -330, 78, 0, 0, 0, -1, 0, 0, 2, 1); mountains = b.build(Img.R3C_MOUNTAINS, true, true); mountains.fogK = 0.7f; mountains.castShadow = false;
        b = new MeshBuilder().color(200, 220, 255); b.box(0, 0, 0, 0.02f, 0.9f, 0.02f); drop = b.build(-1, true, true); drop.castShadow = false;
        coinMesh(); crate = crateMesh();
    }

    private void flames(float t, float x, float y, float z, float size, float spread, int n, int seed) {
        for (int k = 0; k < n; k++) {
            float life = 0.55f + 0.35f * Mini3.hash(k * 31 + seed), u = t / life + Mini3.hash(k * 17 + seed + 5), cyc = (float) Math.floor(u), ag = u - cyc;
            float h1 = Mini3.hash(k + seed * 7 + (int) cyc * 13), h2 = Mini3.hash(k + seed * 5 + (int) cyc * 29), sz = size * (0.75f + 0.5f * h1) * (1f - 0.25f * ag);
            fx.add(FireFx.FLAME, x + (h1 - 0.5f) * spread, y + sz * 0.4f + ag * size * 0.9f, z + (h2 - 0.5f) * spread, sz, sz * 1.45f, h1 + 0.07f * k, ag, 0.92f);
        }
    }

    private void smoke(float t, float x, float y, float z, float w, float up, int n, int seed, float str) {
        for (int k = 0; k < n; k++) { float u = (t * 0.45f + k / (float) n + Mini3.hash(seed + k)) % 1f; fx.add(FireFx.SMOKE, x + 0.4f * u * (float) Math.sin(seed + k * 2f), y + up * u, z, w * (0.6f + 1.3f * u), w * (0.6f + 1.3f * u), Mini3.hash(k + seed * 3), u, str * (1f - u) * Math.min(1f, u * 6f)); }
    }

    void render(Gfx3D g, float aspect) {
        if (grass == null) build();
        float t = q.time, d = dt(t), sh = q.w.shake, sx = 0.12f * sh * (float) Math.sin(t * 47f), sy = 0.12f * sh * (float) Math.sin(t * 59f);
        rain += ((q.rainT >= 0f ? 1f : 0f) - rain) * Math.min(1f, d * 1.2f);
        camera(q.x * 0.84f + sx, 7.4f + sy, q.z * 0.90f - 8.0f, q.x * 0.90f, 0.7f, q.z * 0.93f + 2.6f, d >= 1f ? 1f : 1f - (float) Math.exp(-d * 7f), 54f, aspect, 420f);
        fx.clear();
        g.begin(view, proj, 0.50f - 0.14f * rain, 0.235f + 0.12f * rain, 0.13f + 0.30f * rain, 18f, 95f, 0.9f);
        g.grade(1.18f - 0.45f * rain, 0.86f - 0.12f * rain, 0.68f + 0.12f * rain);
        // le quattro luci più forti: i fuochi più vicini al robot
        float[] L = new float[16]; float[] best = {1e9f, 1e9f, 1e9f, 1e9f};
        for (float[] f : q.fires) { float r = (float) Math.hypot(f[0] - q.x, f[1] - q.z) - 4f * f[2]; for (int i = 0; i < 4; i++) if (r < best[i]) { for (int j = 3; j > i; j--) { best[j] = best[j - 1]; System.arraycopy(L, j * 4 - 4, L, j * 4, 4); } best[i] = r; L[i * 4] = f[0]; L[i * 4 + 1] = 0.9f; L[i * 4 + 2] = f[1]; L[i * 4 + 3] = (0.5f + 1.7f * f[2]) * (0.9f + 0.1f * (float) Math.sin(t * 17f + f[4])); break; } }
        g.lights(L);
        float fl = 0.9f + 0.07f * (float) Math.sin(t * 7.3f);
        float rx0 = q.x, ry0 = q.h + 0.7f, rz0 = q.z;                       // dov'è il robot visto dalla camera: gli alberi che lo coprirebbero si aprono (Mesh.peek)
        g.mood(java.util.Arrays.copyOf(new float[] {0.12f, 0.10f, 0.095f, 0.6f, 1f, 0.36f, 0.085f, (0.45f - 0.35f * rain) * fl, 0.27f, 0.225f, 0.20f, 0.25f, 1f, 0.34f + 0.4f * rain, 0.06f + 0.8f * rain, 1f, 0, 0, 0, 0,
                view[0] * rx0 + view[4] * ry0 + view[8] * rz0 + view[12], view[1] * rx0 + view[5] * ry0 + view[9] * rz0 + view[13], view[2] * rx0 + view[6] * ry0 + view[10] * rz0 + view[14], -1e6f}, Gfx3D.MOOD));
        g.time(t);
        backdrop(g, Img.R3C_SKY, -0.1f);
        Mat4.setIdentity(m); Mat4.translate(m, eye[0] * 0.3f, -6f, eye[2] + 230f); g.draw(mountains, m, 1, 1, 1, 1, 1);
        g.draw(burnt, ident, 0.8f, 0.7f, 0.65f, 1, 0); g.draw(grass, ident, 1.0f, 1.05f, 0.9f, 1, 0); g.draw(tufts, ident, 1, 1, 1, 1, 0);
        g.draw(dead, ident, 0.9f, 0.8f, 0.75f, 1, 0.02f); g.draw(boughs, ident, 1.3f, 1.1f, 1.0f, 1, 0.1f); g.draw(rim, ident, 1, 1, 1, 1, 0);
        Mat4.setIdentity(m); Mat4.translate(m, 0, 0.012f * (float) Math.sin(t * 1.9f), 0); g.draw(pond, m, 0.65f, 0.95f, 1.15f, 0.9f, 0.35f);
        for (int i = 0; i < q.trees.size(); i++) {
            float[] e = q.trees.get(i); if (e[1] < eye[2] + 5f && q.w.state == World3D.PLAYING) continue;      // fra la camera e il robot coprirebbe tutto
            boolean lost = e[2] >= 1f; float hot = lost ? 1f : e[2], sw = hot > 0.05f && !lost ? 0.02f * (float) Math.sin(t * 30f) * hot : 0f;
            shadow(g, e[0], 0.06f, e[1], 3.0f, 3.0f, 0f, 0.4f);
            Mat4.setIdentity(m); Mat4.translate(m, e[0] + sw, 0, e[1]); Mat4.rotateY(m, i * 1.3f); Mat4.scale(m, e[3] * 1.15f, e[3], e[3] * 1.15f);
            if (lost) { g.draw(target, m, 1.4f, 1.2f, 1.1f, 1, 0.05f); if (rain < 0.7f) { flames(t, e[0], 0.4f, e[1] - 0.2f, 1.3f * (1f - rain), 1.1f, 5, i * 50); flames(t, e[0], 2.2f, e[1] - 0.2f, 0.9f * (1f - rain), 0.7f, 4, i * 50 + 9); } smoke(t, e[0], 3f, e[1], 1.4f, 4f, 5, i, 0.4f); }
            else { g.draw(fir, m, 1.25f + 0.5f * hot, 1.35f - 0.55f * hot, 1.0f - 0.5f * hot, 1, 0.12f); if (hot > 0.12f) smoke(t, e[0], 1.6f, e[1], 0.8f, 3.4f, 4, i, 0.55f * Math.min(1f, hot * 2f)); if (hot > 0.55f) flames(t, e[0], 0.5f, e[1] - 0.3f, 0.7f, 0.9f, 3, i * 50); }
        }
        Mat4.setIdentity(m); Mat4.translate(m, q.stump[0], 0, q.stump[1]); g.draw(stump, m, 1.0f, 0.85f, 0.75f, 1, 0.03f);
        if (q.stump[2] < 3f) { float k = (1f - q.stump[2] / 3f) * (0.75f + 0.25f * (float) Math.sin(t * 3f)); g.draw(glow, m, k, k * 0.8f, k * 0.7f, 1, 1f); smoke(t, q.stump[0], 0.8f, q.stump[1], 0.6f + (q.stump[3] < 1f ? 0.6f : 0f), 2.6f, 4, 77, q.stump[3] < 1f ? 0.8f : 0.45f); }
        else if (!q.w.coinOwned) coin(g, q.stump[0], 1.5f + 0.1f * (float) Math.sin(t * 3f), q.stump[1], t, 1.4f);
        for (float[] c : q.crates) { float gy = height(c[0], c[1]); shadow(g, c[0], gy + 0.06f, c[1], 1.7f, 1.7f, 0f, 0.55f / (1f + 0.2f * c[2])); Mat4.setIdentity(m); Mat4.translate(m, c[0], gy + c[2], c[1]); Mat4.rotateY(m, c[3]); g.draw(crate, m, 1.1f, 1.05f, 1f, 1, 0.06f); }
        for (float[] f : q.fires) {
            float s = f[2]; int sd = (int) f[4];
            fx.add(FireFx.SCORCH, f[0], height(f[0], f[1]) + 0.05f, f[1], 1.4f + 1.4f * s, 1.4f + 1.4f * s, Mini3.hash(sd), 0.5f, 0.8f);
            fx.add(FireFx.GLOW, f[0], height(f[0], f[1]) + 0.07f, f[1], 2.2f + 3.2f * s, 2.2f + 3.2f * s, Mini3.hash(sd), 0.5f, 0.55f * (0.5f + 0.5f * s));
            flames(t, f[0], 0f, f[1], 0.45f + 1.15f * s, 0.25f + 0.65f * s, 4 + (int) (5 * s), sd);
            if (s > 0.6f) smoke(t, f[0], 1.6f, f[1], 0.8f, 2.6f, 2, sd, 0.3f);
        }
        for (float[] e : q.embers) {                                       // il tizzone arriva dal bosco: a terra si vede dove cadrà
            float u = e[2] / MiniFire.EMBER_T, a = 6.283f * Mini3.hash((int) e[3]), px = e[0] + 9f * u * (float) Math.cos(a), pz = e[1] + 6f * u + 3f * u * (float) Math.sin(a), py = 15f * u * (1.35f - 0.35f * u);
            fx.add(FireFx.GLOW, e[0], 0.07f, e[1], 1.2f + 1.6f * (1f - u), 1.2f + 1.6f * (1f - u), 0.4f, 0.5f, 0.35f + 0.5f * (1f - u));
            flames(t, px, py - 0.2f, pz, 0.75f, 0.2f, 4, (int) e[3]);
            for (int k = 1; k < 7; k++) { float v = u + k * 0.035f; fx.add(FireFx.SPARK, e[0] + 9f * v * (float) Math.cos(a), 15f * v * (1.35f - 0.35f * v), e[1] + 6f * v + 3f * v * (float) Math.sin(a), 0.3f, 0.3f, 0.5f, 0f, 1f - k / 7f); }
        }
        robot(g, t);
        if (rain > 0.05f) for (int i = 0; i < 150; i++) { float rx = eye[0] - 13f + 26f * Mini3.hash(i), rz = eye[2] + 3f + 24f * Mini3.hash(i + 300), ry = 10f - 11f * ((Mini3.hash(i + 600) + t * (1.5f + 0.4f * Mini3.hash(i + 900))) % 1f); Mat4.setIdentity(m); Mat4.translate(m, rx, ry, rz); g.draw(drop, m, 0.8f, 0.9f, 1f, 0.4f * rain, 1f); }
        else for (int i = 0; i < 36; i++) { float u = (t * 0.09f + Mini3.hash(i)) % 1f; fx.add(FireFx.SPARK, eye[0] - 14f + 28f * Mini3.hash(i + 40) + (float) Math.sin(t + i), 9f * u, eye[2] + 5f + 26f * Mini3.hash(i + 80), 0.12f, 0.12f, 0.5f, 0f, 0.8f * (1f - u)); }
        bursts(g, q);
        particles(g);
        g.end();
    }

    private void robot(Gfx3D g, float t) {
        World3D w = q.w; float gy = height(q.x, q.z), y = gy + q.h;
        shadow(g, q.x, gy + 0.06f, q.z, 1.2f, 1.2f, 0f, 0.55f / (1f + q.h));
        if (q.sprayT < MiniFire.SPIN_T) for (int k = 0; k < 40; k++) {              // l'acqua: due getti a spirale che si allargano
            float u = (k / 40f + t * 2.2f) % 1f, a = q.spinAngle + (k % 2) * 3.1416f - 2.6f * u, r = 0.4f + (MiniFire.SPRAY - 0.4f) * u;
            fx.add(FireFx.MIST, q.x + r * (float) Math.cos(a), y + 0.8f + 0.9f * u - 1.5f * u * u, q.z + r * (float) Math.sin(a), 0.5f + 0.5f * u, 0.4f + 0.4f * u, Mini3.hash(k), u, 0.8f * (1f - 0.6f * u));
        }
        if (w.state == World3D.PLAYING && w.invuln > 0f && q.hitT > 0.16f && (int) (t * 14f) % 2 == 0) return;
        float[] b = m; Mat4.setIdentity(b); Mat4.translate(b, q.x, y, q.z); Mat4.rotateY(b, q.yaw + (q.spinning() ? q.spinAngle : 0f));
        if (w.state == World3D.DYING) Mat4.rotateX(b, -Math.min(1.5f, w.stateTime * 4f));
        hero.flash = q.hitT < 0.16f ? 1f - q.hitT / 0.16f : 0f; hero.still = false;
        hero.draw(g, b, t, q.vx, q.vh, q.vz, q.ground, q.spinning(), 0f, q.runPhase);
    }
}
