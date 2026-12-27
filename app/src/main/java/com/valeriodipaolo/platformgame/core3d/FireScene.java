package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/** La scena del pompiere: una radura di primavera coi ciliegi in fiore, lo stagno, il prato fiorito e il bosco intorno; il fuoco arriva da più lontano, dove il bosco è già bruciato. */
final class FireScene extends MiniScene {
    private final MiniFire q;
    private Mesh grass, wood, burnt, pond, rim, dead, stump, glow, boughs, mountains, drop, tufts, flowers, charred, woodTrunks, woodCrowns;
    /** I ciliegi della radura: tronco e chioma, tre forme (alti 1). */
    private final Mesh[] trunk = new Mesh[3], crown = new Mesh[3];
    private float rain, smoky;

    FireScene(MiniFire q) { this.q = q; }

    static float height(float x, float z) {
        float r = (float) Math.hypot(x, z), n = Scene3D.vnoise(x * 0.16f + 50f, z * 0.16f + 50f, 4);
        if (r < 4.2f) return -0.32f * Mini3.smooth((3.0f - r) / 1.2f);
        float out = Mini3.smooth((r - 13.8f) / 9f);
        return 0.10f * (n - 0.5f) * Math.min(1f, (r - 4.2f)) + out * (1.0f + 2.4f * n) * (z < -8f ? 0.25f : 1f);
    }

    /** Il terreno: 0 la radura, 1 il bosco in fiore, 2 il bosco bruciato, oltre. */
    private static Mesh terrain(int kind) {
        MeshBuilder b = new MeshBuilder(); float st = 1f, R = kind == 0 ? 16f : kind == 1 ? 36f : 62f;
        for (float x = -R; x < R; x += st) for (float z = kind == 0 ? -R : -34f; z < R; z += st) {
            float c = (float) Math.hypot(x + st / 2, z + st / 2);
            if (kind == 0 ? c > 16.5f : kind == 1 ? c < 14.8f || c > 34.5f : c < 32.5f) continue;
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float ax = x + (k == 1 || k == 2 ? st : 0f), az = z + (k >= 2 ? st : 0f), r = (float) Math.hypot(ax, az), y = height(ax, az) + (kind == 0 ? 0.02f : kind == 1 ? 0f : -0.03f), e = 0.4f;
                float nx = height(ax - e, az) - height(ax + e, az), nz = height(ax, az - e) - height(ax, az + e), l = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
                float t = 0.8f + 0.35f * Scene3D.vnoise(ax * 0.4f + 9f, az * 0.4f + 9f, 8), edge = Mini3.smooth((r - 12.5f) / 4.5f + 0.6f * (Scene3D.vnoise(ax * 0.7f + 30f, az * 0.7f + 30f, 6) - 0.5f)), far = Mini3.smooth((r - 26f) / 8f);
                if (kind == 0) b.colorf(t * (1f - 0.18f * edge), t * (1f - 0.24f * edge), t * (1f - 0.26f * edge)); else if (kind == 1) b.colorf(t * (0.95f - 0.45f * far), t * (0.95f - 0.62f * far), t * (0.9f - 0.62f * far)); else b.colorf(t, t, t);      // verso il fondo il sottobosco è già bruciacchiato
                b.vert(ax, y, az, nx / l, 2 * e / l, nz / l, ax * 0.24f, az * 0.24f);
            }
        }
        Mesh q = b.build(kind == 0 ? Img.R3D_GRASS : kind == 1 ? Img.R3D_FOREST : Img.R3C_FOREST, false, true); q.castShadow = false; return q;
    }

    private static final float[][] PINK = {{1.20f, 0.90f, 1.02f}, {1.22f, 1.08f, 1.12f}, {1.18f, 0.76f, 0.92f}, {1.20f, 0.98f, 1.05f}};

    /** Un ciliegio alto h: tronco che si biforca in rami, chioma a palchi di fiori rosa e bianchi (cards foglie). bark = tinta del tronco. */
    private static void cherry(MeshBuilder tb, MeshBuilder cb, float x, float y, float z, float h, int cards, float[] bark, Random r) {
        float lean = (r.nextFloat() - 0.5f) * 0.10f * h, a0 = 6.283f * r.nextFloat();
        float[] top = {x + lean, y + 0.40f * h, z + lean * 0.4f};
        FoeModels.tube(tb, new float[][] {{x, y - 0.05f * h, z}, {x + 0.25f * lean + 0.012f * h, y + 0.12f * h, z}, {x + 0.6f * lean - 0.010f * h, y + 0.27f * h, z + 0.2f * lean}, top}, new float[] {0.062f * h, 0.040f * h, 0.034f * h, 0.028f * h}, 9, FoeModels.flat(bark));
        int lobes = 6; float[][] lo = new float[lobes][];
        for (int i = 0; i < lobes; i++) {                                        // i rami portano ognuno il suo palco di fiori
            float a = a0 + i * 6.283f / (lobes - 1) + 0.5f * (r.nextFloat() - 0.5f), d = i == lobes - 1 ? 0f : (0.17f + 0.07f * r.nextFloat()) * h, up = i == lobes - 1 ? 0.84f : 0.54f + 0.16f * r.nextFloat();
            lo[i] = new float[] {top[0] + d * (float) Math.cos(a), y + up * h, top[2] + d * (float) Math.sin(a), (i == lobes - 1 ? 0.17f : 0.13f + 0.045f * r.nextFloat()) * h};
            FoeModels.tube(tb, new float[][] {{x + 0.7f * lean, y + (0.30f + 0.015f * i) * h, z + 0.3f * lean}, {(top[0] + lo[i][0]) / 2, y + (0.24f + up * 0.42f) * h, (top[2] + lo[i][2]) / 2}, {lo[i][0], lo[i][1], lo[i][2]}}, new float[] {0.022f * h, 0.014f * h, 0.004f * h}, 6, FoeModels.flat(bark));
        }
        if (cb == null) return;
        for (int i = 0; i < cards; i++) {
            float[] l = lo[i % lobes]; float u = 1f - 1.75f * r.nextFloat(), a = 6.283f * r.nextFloat(), q = (float) Math.sqrt(Math.max(0f, 1f - u * u)), k = l[3] * (0.72f + 0.38f * r.nextFloat());
            float nx = q * (float) Math.cos(a), ny = u, nz = q * (float) Math.sin(a), px = l[0] + k * nx, py = l[1] + 0.80f * k * ny, pz = l[2] + k * nz, sz = l[3] * (0.36f + 0.22f * r.nextFloat());
            float yaw = 6.283f * r.nextFloat(), tl = 1.3f * (r.nextFloat() - 0.5f), ux = (float) Math.cos(yaw), uz = (float) Math.sin(yaw), vx = -uz * (float) Math.sin(tl), vy = (float) Math.cos(tl), vz = ux * (float) Math.sin(tl);
            float hi = Mini3.clamp((py - y - 0.42f * h) / (0.5f * h), 0f, 1f), t = (0.66f + 0.42f * hi) * (0.88f + 0.24f * r.nextFloat()); float[] c = PINK[r.nextInt(4)];
            cb.colorf(c[0] * t, c[1] * t, c[2] * t); cb.sway(0.35f);
            cb.quad(px - ux * sz - vx * sz, py - vy * sz, pz - uz * sz - vz * sz, px + ux * sz - vx * sz, py - vy * sz, pz + uz * sz - vz * sz, px + ux * sz + vx * sz, py + vy * sz, pz + uz * sz + vz * sz, px - ux * sz + vx * sz, py + vy * sz, pz - uz * sz + vz * sz, nx * 0.6f, 0.45f + 0.55f * ny, nz * 0.6f, 0, 0, 1, 1);
            cb.sway(0f);
        }
    }

    private void build() {
        grass = terrain(0); wood = terrain(1); burnt = terrain(2);
        MeshBuilder b = new MeshBuilder().color(255, 255, 255);
        for (int i = 0; i < 40; i++) { double a0 = Math.PI * 2 * i / 40, a1 = Math.PI * 2 * (i + 1) / 40; float r = 2.62f; float[][] v = {{0, 0}, {r * (float) Math.cos(a0), r * (float) Math.sin(a0)}, {r * (float) Math.cos(a1), r * (float) Math.sin(a1)}}; for (float[] p : v) b.vert(p[0], -0.10f, p[1], 0, 1, 0, p[0] * 0.3f, p[1] * 0.3f); }
        pond = b.build(Img.R3D_WATER, true, true); pond.castShadow = false; pond.spec = 0.9f; pond.shine = 70f;
        b = new MeshBuilder().color(190, 186, 176); Random r = new Random(5);
        for (int i = 0; i < 26; i++) { double a = Math.PI * 2 * i / 26; float s = 0.22f + 0.16f * r.nextFloat(), d = 2.72f + 0.12f * r.nextFloat(); b.rock(d * (float) Math.cos(a), 0.02f, d * (float) Math.sin(a), s * 1.2f, s * 0.75f, s, i * 7 + 1, 9, 6); }
        rim = b.build(Img.R3_ROCK, false, true);
        for (int i = 0; i < 3; i++) {
            MeshBuilder tb = new MeshBuilder(), cb = new MeshBuilder(); cherry(tb, cb, 0, 0, 0, 1f, 420, new float[] {1.25f, 0.98f, 0.88f}, new Random(40 + i * 7));
            trunk[i] = tb.build(Img.R3_BARK, false, true); crown[i] = cb.build(Img.R3E_BLOOM, false, true); crown[i].cutout = true; trunk[i].peek = crown[i].peek = true;
        }
        b = new MeshBuilder(); cherry(b, null, 0, 0, 0, 1f, 0, new float[] {0.16f, 0.13f, 0.12f}, new Random(40)); charred = b.build(Img.R3_BARK, false, true); charred.peek = true;
        MeshBuilder wt = new MeshBuilder(), wc = new MeshBuilder();        // il bosco in fiore tutt'intorno, aperto dalla parte della camera
        for (int i = 0; i < 78; i++) {
            float a = 6.283f * (i + 0.7f * r.nextFloat()) / 78f, d = i % 3 == 0 ? 16.6f + 2.5f * r.nextFloat() : 19f + 13f * r.nextFloat(), x = d * (float) Math.cos(a), z = d * (float) Math.sin(a);
            if (z < -4f && Math.abs(x) < 20f || z < -26f) continue;
            cherry(wt, wc, x, height(x, z) - 0.1f, z, 5.5f + 3f * r.nextFloat(), d < 20f ? 150 : 84, new float[] {1.05f, 0.84f, 0.76f}, r);
        }
        woodTrunks = wt.build(Img.R3_BARK, false, true); woodTrunks.castShadow = false; woodCrowns = wc.build(Img.R3E_BLOOM, false, true); woodCrowns.cutout = true; woodCrowns.castShadow = false;
        MeshBuilder cards = new MeshBuilder(); b = new MeshBuilder();
        for (int i = 0; i < 120; i++) {                                    // più lontano, il bosco bruciato: fusti neri con qualche ramo
            float a = 6.283f * r.nextFloat(), d = 33f + 24f * (float) Math.pow(r.nextFloat(), 1.2f), x = d * (float) Math.cos(a), z = d * (float) Math.sin(a), h = 6f + 6f * r.nextFloat(), w = 0.22f + 0.2f * r.nextFloat(), y = height(x, z) - 0.2f, lx = (r.nextFloat() - 0.5f) * 1.4f, lz = (r.nextFloat() - 0.5f) * 1.4f;
            if (z < -6f && Math.abs(x) < 17f || z < -30f) continue;
            int seg = 8; float[][] c = {{x, y, z}, {x + lx * 0.3f, y + h * 0.4f, z + lz * 0.3f}, {x + lx, y + h, z + lz}}; float[] rr = {w * 1.5f, w, w * 0.25f};
            b.colorf(0.5f, 0.45f, 0.42f); FoeModels.tube(b, c, rr, seg, FoeModels.flat(new float[] {0.42f, 0.36f, 0.33f}));
            if (d < 40f) for (int k = 0; k < 7; k++) {
                float u = 0.32f + 0.62f * k / 7f, an = k * 2.4f + a * 5f, len = (1.0f - 0.65f * u) * (1.6f + 1.4f * r.nextFloat()), cs = (float) Math.cos(an), sn = (float) Math.sin(an), bx = x + lx * u, by = y + h * u, bz = z + lz * u, wd = len * 0.30f;
                cards.colorf(1f, 1f, 1f); cards.quad(bx - sn * wd, by, bz + cs * wd, bx + cs * len - sn * wd, by - 0.25f * len, bz + sn * len + cs * wd, bx + cs * len + sn * wd, by - 0.25f * len, bz + sn * len - cs * wd, bx + sn * wd, by, bz - cs * wd, 0, 1, 0, 0, 0, 1, 1);
            }
        }
        dead = b.build(Img.R3_BARK, false, true); dead.castShadow = false;
        boughs = cards.build(Img.R3C_BRANCH, false, true); boughs.cutout = true; boughs.castShadow = false;
        b = new MeshBuilder();
        for (int i = 0; i < 260; i++) {
            float a = 6.283f * r.nextFloat(), d = 3.2f + 10.5f * (float) Math.sqrt(r.nextFloat()), x = d * (float) Math.cos(a), z = d * (float) Math.sin(a), h = 0.35f + 0.3f * r.nextFloat(), w = h * 0.8f, c = (float) Math.cos(i), s = (float) Math.sin(i), t = 0.80f + 0.35f * r.nextFloat();
            b.colorf(t, t, t); b.quad(x - c * w, height(x, z) - 0.03f, z - s * w, x + c * w, height(x, z) - 0.03f, z + s * w, x + c * w, height(x, z) + h, z + s * w, x - c * w, height(x, z) + h, z - s * w, 0, 1, 0, 0, 0, 1, 1);
        }
        tufts = b.build(Img.R3D_TUFT, false, true); tufts.cutout = true; tufts.castShadow = false;
        b = new MeshBuilder();                                             // i fiori: a macchie, più fitti verso il bosco
        for (int i = 0; i < 420; i++) {
            float a = 6.283f * r.nextFloat(), d = i < 200 ? 10.8f + 5f * r.nextFloat() : 3.4f + 8f * r.nextFloat(), x = d * (float) Math.cos(a), z = d * (float) Math.sin(a), h = 0.62f + 0.35f * r.nextFloat(), w = h * 0.7f, y = height(x, z) - 0.03f, t = 0.95f + 0.25f * r.nextFloat();
            if (Scene3D.vnoise(x * 0.35f + 70f, z * 0.35f + 70f, 12) < 0.46f) continue;
            b.colorf(t, t, t); float lay = 0.95f * h; b.quad(x - w, y, z, x + w, y, z, x + w, y + h * 0.75f, z + lay, x - w, y + h * 0.75f, z + lay, 0, 1, 0, 0, 0, 1, 1);      // coricati all'indietro: la camera li guarda dall'alto
        }
        flowers = b.build(Img.R3D_FLOWERS, false, true); flowers.cutout = true; flowers.castShadow = false;
        b = new MeshBuilder().color(150, 130, 120); b.cylinder(0, -0.1f, 0.85f, 0, 0.82f, 0.62f, 18, false, false); int k = b.mark();
        for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * i / 6 + 0.4; FoeModels.tube(b, 0.55f * (float) Math.cos(a), 0.22f, 0.55f * (float) Math.sin(a), 1.25f * (float) Math.cos(a), -0.05f, 1.25f * (float) Math.sin(a), 0.2f, 0.06f, 8, FoeModels.flat(FoeModels.rgb(150, 130, 120))); }
        stump = b.build(Img.R3_BARK, false, true);
        b = new MeshBuilder().color(255, 120, 30); b.cylinder(0, 0.70f, 0.72f, 0, 0.6f, 0.6f, 18, true, false); glow = b.build(-1, false, true);
        b = new MeshBuilder(); b.quad(-330, -4, 0, 330, -4, 0, 330, 78, 0, -330, 78, 0, 0, 0, -1, 0, 0, 2, 1); mountains = b.build(Img.R3D_MOUNTAINS, true, true); mountains.fogK = 0.7f; mountains.castShadow = false;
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
        float burn = 0f; for (float[] e : q.fires) burn += e[2]; smoky += (Math.min(1f, burn / 7f) * (1f - rain) - smoky) * Math.min(1f, d * 0.8f);
        // la camera sta alta e resta vicina al centro: si vedono sempre quasi tutta la radura, i fuochi e gli otto alberi
        camera(q.x * 0.66f + sx, 12.4f + sy, q.z * 0.66f - 9.8f, q.x * 0.72f, 0f, q.z * 0.76f + 1.9f, d >= 1f ? 1f : 1f - (float) Math.exp(-d * 7f), 56f, aspect, 420f);
        fx.clear();
        g.begin(view, proj, 0.72f + 0.10f * smoky - 0.24f * rain, 0.74f - 0.14f * smoky - 0.22f * rain, 0.80f - 0.32f * smoky - 0.18f * rain, 26f, 120f, 0.85f);
        g.grade(0.84f + 0.12f * smoky - 0.18f * rain, 0.83f - 0.06f * smoky - 0.14f * rain, 0.83f - 0.17f * smoky - 0.04f * rain);
        // le quattro luci più forti: i fuochi più vicini al robot
        float[] L = new float[16]; float[] best = {1e9f, 1e9f, 1e9f, 1e9f};
        for (float[] f : q.fires) { float r = (float) Math.hypot(f[0] - q.x, f[1] - q.z) - 4f * f[2]; for (int i = 0; i < 4; i++) if (r < best[i]) { for (int j = 3; j > i; j--) { best[j] = best[j - 1]; System.arraycopy(L, j * 4 - 4, L, j * 4, 4); } best[i] = r; L[i * 4] = f[0]; L[i * 4 + 1] = 0.9f; L[i * 4 + 2] = f[1]; L[i * 4 + 3] = (0.5f + 1.7f * f[2]) * (0.9f + 0.1f * (float) Math.sin(t * 17f + f[4])); break; } }
        g.lights(L);
        float fl = 0.9f + 0.07f * (float) Math.sin(t * 7.3f);
        float rx0 = q.x, ry0 = q.h + 0.7f, rz0 = q.z;                       // dov'è il robot visto dalla camera: gli alberi che lo coprirebbero si aprono (Mesh.peek)
        g.mood(java.util.Arrays.copyOf(new float[] {0.55f, 0.60f, 0.70f, 0.3f, 1f, 0.36f, 0.085f, (0.04f + 0.26f * smoky) * fl, 0.52f - 0.15f * smoky, 0.50f - 0.18f * smoky, 0.50f - 0.20f * smoky, 0.16f, 1f, 0.62f + 0.2f * rain, 0.30f + 0.6f * rain, 0.5f, 0, 0, 0, 0,
                view[0] * rx0 + view[4] * ry0 + view[8] * rz0 + view[12], view[1] * rx0 + view[5] * ry0 + view[9] * rz0 + view[13], view[2] * rx0 + view[6] * ry0 + view[10] * rz0 + view[14], -1e6f}, Gfx3D.MOOD));
        g.time(t);
        backdrop(g, Img.R3D_SKY, -0.1f);
        Mat4.setIdentity(m); Mat4.translate(m, eye[0] * 0.3f, -6f, eye[2] + 230f); g.draw(mountains, m, 1, 1, 1, 1, 1);
        g.draw(burnt, ident, 0.8f, 0.7f, 0.65f, 1, 0); g.draw(wood, ident, 0.62f, 0.72f, 0.70f, 1, 0); g.draw(grass, ident, 1.0f, 1.0f, 0.95f, 1, 0); g.draw(tufts, ident, 1.05f, 1.05f, 1, 1, 0); g.draw(flowers, ident, 0.92f, 0.86f, 0.90f, 1, 0.05f);
        g.draw(woodTrunks, ident, 1, 1, 1, 1, 0); g.draw(woodCrowns, ident, 1, 1, 1, 1, 0.10f);
        for (int i = 0; i < 11; i++) { float a = 0.5f + i * 0.214f, d2 = i % 2 == 0 ? 21.5f + (i % 4) : 33f, x = d2 * (float) Math.cos(a), z = d2 * (float) Math.sin(a); if (rain < 0.7f) flames(t, x, height(x, z) + 0.4f, z, 2.5f * (1f - rain), 3.6f, 5, 900 + i * 40); smoke(t, x, 3f, z, 3.4f, 9f, 4, 300 + i * 9, 0.42f); }      // in fondo, tra i ciliegi, il bosco brucia già
        g.draw(dead, ident, 0.9f, 0.8f, 0.75f, 1, 0.02f); g.draw(boughs, ident, 1.3f, 1.1f, 1.0f, 1, 0.1f); g.draw(rim, ident, 1, 1, 1, 1, 0);
        Mat4.setIdentity(m); Mat4.translate(m, 0, 0.012f * (float) Math.sin(t * 1.9f), 0); g.draw(pond, m, 0.65f, 0.95f, 1.15f, 0.9f, 0.35f);
        for (int i = 0; i < q.trees.size(); i++) {
            float[] e = q.trees.get(i); float near = q.w.state == World3D.PLAYING ? Mini3.clamp((e[1] - eye[2] - 1.5f) / 2.5f, 0f, 1f) : 1f;      // quello proprio davanti all'obiettivo si dissolve
            boolean lost = e[2] >= 1f; float hot = lost ? 1f : e[2], sw = hot > 0.05f && !lost ? 0.02f * (float) Math.sin(t * 30f) * hot : 0f, ho = 1f - hot;
            shadow(g, e[0], 0.06f, e[1], 3.6f, 3.6f, 0f, 0.45f);
            if (near < 0.02f) continue;
            Mat4.setIdentity(m); Mat4.translate(m, e[0] + sw, 0, e[1]); Mat4.rotateY(m, i * 1.3f); Mat4.scale(m, e[3] * 0.88f, e[3] * 0.92f, e[3] * 0.88f);
            if (lost) { g.draw(charred, m, 1f, 0.95f, 0.9f, near, 0.05f); if (rain < 0.7f) { flames(t, e[0], 0.8f, e[1] - 0.2f, 1.3f * (1f - rain), 1.1f, 5, i * 50); flames(t, e[0], 2.8f, e[1] - 0.2f, 1.1f * (1f - rain), 1.6f, 5, i * 50 + 9); } smoke(t, e[0], 3.4f, e[1], 1.4f, 4f, 5, i, 0.4f); }
            else {
                g.draw(trunk[i % 3], m, 0.5f + 0.5f * ho, 0.42f + 0.58f * ho, 0.4f + 0.6f * ho, near, 0f);
                g.draw(crown[i % 3], m, 0.72f + 0.28f * ho, 0.42f + 0.58f * ho * ho, 0.22f + 0.78f * ho * ho, near, 0.10f);      // scaldandosi i fiori seccano: dal rosa al marrone
                if (hot > 0.12f) smoke(t, e[0], 2.4f, e[1], 0.9f, 3.4f, 4, i, 0.55f * Math.min(1f, hot * 2f)); if (hot > 0.55f) flames(t, e[0], 1.6f, e[1] - 0.3f, 0.8f, 1.6f, 4, i * 50);
            }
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
        for (int i = 0; i < 46; i++) {                                     // petali nell'aria
            float h1 = Mini3.hash(i + 700), u = (t * (0.07f + 0.05f * h1) + Mini3.hash(i + 740)) % 1f, y = 8.5f * (1f - u);
            fx.add(FireFx.PETAL, -15f + 30f * Mini3.hash(i + 780) + 1.6f * (float) Math.sin(t * 0.8f + i), y, -9f + 24f * Mini3.hash(i + 820) + (float) Math.cos(t * 0.6f + i * 2f), 0.26f, 0.26f, h1, h1 * 6f + t * 0.3f, 0.95f * Math.min(1f, u * 8f) * Math.min(1f, (1f - u) * 8f));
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
