package com.valeriodipaolo.platformgame.core3d;

/**
 * Gli animali del bosco d'autunno, modellati in creta (Clay): scoiattolo rosso e topo selvatico col pelo vero, gufo reale con le penne una per una.
 * Guardano verso +z, piedi a y = 0. Si costruiscono la prima volta che servono.
 */
final class Critters {
    private static final float PI = (float) Math.PI;
    private final float[] a = new float[16], c = new float[16], d = new float[16];
    /** Il pelo si disegna solo su chi è vicino. */
    boolean near = true;

    private static float[] rgb(int r, int g, int b) { return new float[] {r / 255f, g / 255f, b / 255f}; }
    private static float sm(float t) { return FoeModels.sm(t); }
    private static float ns(float x, float y, float z, int seed) { return MeshBuilder.noise3(x, y, z, seed); }
    private static void mix(float[] o, float[] c, float t) { for (int k = 0; k < 3; k++) o[k] += (c[k] - o[k]) * t; }
    private static void set(float[] o, float[] c) { o[0] = c[0]; o[1] = c[1]; o[2] = c[2]; }
    private static void tint(float[] o, float k) { o[0] *= k; o[1] *= k; o[2] *= k; }
    private static Mesh fin(MeshBuilder b, float spec, float shine) { Mesh m = b.build(-1, false, true); m.spec = spec; m.shine = shine; return m; }
    /** Distanza dal segmento a-b nel piano yz. */
    private static float seg(float y, float z, float ay, float az, float by, float bz) {
        float dy = by - ay, dz = bz - az, t = Math.max(0f, Math.min(1f, ((y - ay) * dy + (z - az) * dz) / (dy * dy + dz * dz))); return (float) Math.hypot(y - ay - dy * t, z - az - dz * t);
    }
    /** Occhio lucido con il suo riflesso. */
    private static void eye(MeshBuilder b, float x, float y, float z, float r, float[] iris) {
        for (int s = -1; s <= 1; s += 2) {
            if (iris == null) { b.colorf(0.035f, 0.022f, 0.018f); b.ellipsoid(s * x, y, z, r * 0.8f, r, r * 0.95f, 14, 10); }
            else {
                b.colorf(0.05f, 0.035f, 0.03f); b.ellipsoid(s * x, y, z - 0.18f * r, r * 1.12f, r * 1.12f, r, 18, 12);
                b.colorf(iris[0], iris[1], iris[2]); b.ellipsoid(s * x, y, z, r, r, r * 0.95f, 18, 12);
                b.colorf(0.01f, 0.01f, 0.01f); b.ellipsoid(s * x, y, z + 0.42f * r, r * 0.55f, r * 0.55f, r * 0.6f, 14, 10);
            }
            b.colorf(1f, 1f, 1f); b.ellipsoid(s * x + 0.3f * r, y + 0.45f * r, z + (iris == null ? 0.62f : 0.82f) * r, 0.2f * r, 0.2f * r, 0.12f * r, 8, 5);
        }
    }

    // ================================================================== scoiattolo rosso
    private static final float[] RUST = rgb(168, 78, 30), RUSTL = rgb(206, 112, 50), CREAM = rgb(240, 228, 206), BROWN = rgb(96, 46, 22);
    private Clay.Fur sqBody, sqHead, sqTail, sqHind, sqFore;
    private Mesh sqFace;

    private void buildSquirrel() {
        sqBody = new Clay(true).soft(0.05f)
                .add(0, 0.152f, -0.115f, 0.088f, 0, 0.178f, 0.03f, 0.080f).add(0, 0.178f, 0.03f, 0.078f, 0, 0.215f, 0.095f, 0.058f)          // schiena, petto, collo
                .add(0.052f, 0.125f, -0.125f, 0.068f, 0.064f, 0.098f, -0.055f, 0.050f).add(0.04f, 0.16f, 0.055f, 0.042f, 0.04f, 0.14f, 0.06f, 0.036f)      // cosce, spalle
                .fur(0.017f, 18f, new Clay.Coat() {
                    @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) {
                        set(o, RUST); mix(o, RUSTL, 0.75f * ns(x * 26f, y * 26f, z * 26f, 3));
                        mix(o, BROWN, 0.45f * sm((ny - 0.55f) * 2.2f));
                        mix(o, CREAM, sm((-ny - 0.12f + 1.1f * sm((z - 0.02f) * 9f) * nz) * 3f) * (1f - sm((Math.abs(x) - 0.055f) * 40f)));      // pancia e petto
                    }
                    @Override float len(float x, float y, float z) { return 0.017f + 0.010f * sm((z - 0.03f) * 12f) * sm((0.22f - y) * 20f); }
                }, 5);
        // testa, con l'origine nella nuca: cranio tondo, muso corto, guance; orecchie dritte col pennacchio
        sqHead = new Clay(true).soft(0.028f)
                .add(0, 0.045f, 0.035f, 0.056f, 0, 0.035f, 0.065f, 0.046f).add(0, 0.024f, 0.085f, 0.032f, 0, 0.015f, 0.118f, 0.019f).add(0.024f, 0.016f, 0.066f, 0.027f, 0.018f, 0.012f, 0.088f, 0.02f)
                .add(0, 0.0f, 0.0f, 0.045f, 0, -0.03f, -0.02f, 0.045f)
                .soft(0.014f).add(0.033f, 0.085f, 0.022f, 0.014f, 0.043f, 0.133f, 0.012f, 0.005f).add(0.026f, 0.085f, 0.022f, 0.011f, 0.040f, 0.12f, 0.013f, 0.005f)
                .fur(0.0112f, 22f, new Clay.Coat() {
                    @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) {
                        float ax = Math.abs(x);
                        set(o, RUST); mix(o, RUSTL, 0.3f + 0.6f * ns(x * 34f, y * 34f, z * 34f, 5));
                        mix(o, BROWN, 0.35f * sm((ny - 0.6f) * 2.5f) * (z < 0.09f ? 1f : 0f));
                        mix(o, CREAM, sm((0.017f - y) * 60f) * sm((z + 0.01f) * 30f));                                   // gola e mento
                        float ex = (float) Math.hypot(y - 0.052f, z - 0.075f); if (ax > 0.025f) mix(o, CREAM, 0.8f * sm((0.026f - ex) * 130f));      // anello chiaro attorno all'occhio
                        if (y > 0.095f) { mix(o, BROWN, sm((y - 0.10f) * 32f)); if (nz > 0.3f) mix(o, rgb(196, 140, 112), 0.7f * sm((nz - 0.3f) * 3f) * (1f - sm((y - 0.12f) * 60f))); }
                    }
                    @Override float len(float x, float y, float z) {
                        if (z > 0.108f) return 0f;
                        if (y > 0.118f) return 0.034f;                                                                    // il pennacchio
                        if (y > 0.095f) return 0.007f;
                        float ex = (float) Math.hypot(y - 0.052f, z - 0.075f); if (Math.abs(x) > 0.03f && ex < 0.02f) return 0.001f;
                        return 0.004f + 0.012f * sm((0.095f - z) * 22f);
                    }
                    @Override void comb(float x, float y, float z, float[] o) { o[0] = 0f; o[1] = y > 0.095f ? 1f : -0.25f; o[2] = y > 0.095f ? -0.25f : -1f; }
                }, 5);
        MeshBuilder b = new MeshBuilder();
        eye(b, 0.044f, 0.052f, 0.077f, 0.0155f, null);
        b.colorf(0.10f, 0.055f, 0.05f); b.ellipsoid(0, 0.021f, 0.136f, 0.0085f, 0.0065f, 0.006f, 10, 7);
        for (int s = -1; s <= 1; s += 2) for (int k = -1; k <= 1; k++) FoeModels.tube(b, s * 0.012f, 0.012f, 0.122f, s * 0.075f, 0.014f + k * 0.02f, 0.105f + 0.012f * k, 0.0011f, 0.0005f, 3, FoeModels.along(rgb(50, 34, 26), rgb(150, 130, 110)));
        sqFace = fin(b, 1f, 70f);
        // la coda: una S di pelo lungo, origine alla radice
        final float[][] tl = {{0.0f, 0.0f}, {0.02f, -0.065f}, {0.085f, -0.105f}, {0.17f, -0.095f}, {0.245f, -0.06f}, {0.30f, -0.075f}, {0.325f, -0.125f}};
        final float[] tr = {0.03f, 0.05f, 0.066f, 0.074f, 0.07f, 0.054f, 0.028f};
        Clay t = new Clay(false).soft(0.03f); for (int i = 0; i + 1 < tl.length; i++) t.add(0, tl[i][0], tl[i][1], tr[i], 0, tl[i + 1][0], tl[i + 1][1], tr[i + 1]);
        sqTail = t.fur(0.0185f, 15f, new Clay.Coat() {
            private int near(float y, float z) { int b = 0; float bd = 9f; for (int i = 0; i + 1 < tl.length; i++) { float q = seg(y, z, tl[i][0], tl[i][1], tl[i + 1][0], tl[i + 1][1]); if (q < bd) { bd = q; b = i; } } return b; }
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) {
                set(o, RUST); mix(o, RUSTL, 0.8f * ns(x * 18f, y * 40f, z * 40f, 9)); mix(o, BROWN, 0.5f * (1f - sm((Math.abs(x) - 0.004f) * 45f)));      // più scura lungo la riga di mezzo, chiara ai bordi
            }
            @Override float len(float x, float y, float z) { return 0.022f + 0.03f * sm((float) Math.hypot(y, z) * 9f - 0.3f); }
            @Override void comb(float x, float y, float z, float[] o) { int i = near(y, z); o[0] = 6f * x; o[1] = tl[i + 1][0] - tl[i][0]; o[2] = tl[i + 1][1] - tl[i][1]; float l = (float) Math.hypot(o[1], o[2]); o[1] /= l; o[2] /= l; }
        }, 6);
        Clay.Coat leg = new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) { set(o, RUST); mix(o, RUSTL, 0.7f * ns(x * 30f, y * 30f, z * 30f, 7)); mix(o, BROWN, sm((-0.055f - y) * 28f)); }
            @Override float len(float x, float y, float z) { return 0.011f * sm((y + 0.10f) * 14f) + 0.003f; }
            @Override void comb(float x, float y, float z, float[] o) { o[0] = 0; o[1] = -1; o[2] = -0.2f; }
        };
        Clay h = new Clay(false).soft(0.02f).add(0, 0, 0, 0.04f, 0, -0.045f, 0.045f, 0.030f).add(0, -0.045f, 0.045f, 0.026f, 0, -0.098f, -0.028f, 0.013f).add(0, -0.098f, -0.028f, 0.013f, 0, -0.107f, 0.045f, 0.0125f).soft(0.006f);
        for (int k = -1; k <= 1; k++) h.add(k * 0.007f, -0.108f, 0.045f, 0.0075f, k * 0.017f, -0.112f, 0.078f, 0.0052f);
        sqHind = h.fur(0.0092f, 22f, leg, 3);
        Clay f = new Clay(false).soft(0.016f).add(0, 0.005f, 0, 0.028f, 0, -0.05f, -0.016f, 0.0185f).add(0, -0.05f, -0.016f, 0.0175f, 0, -0.108f, 0.008f, 0.0115f).soft(0.006f);
        for (int k = -1; k <= 1; k++) f.add(0, -0.112f, 0.008f, 0.0095f, k * 0.013f, -0.119f, 0.036f, 0.005f);
        sqFore = f.fur(0.0092f, 22f, leg, 3);
    }

    /** Raffica di balzi, poi ritto sulle zampe dietro a guardarsi intorno (Enemy3.SQ_CYCLE). */
    void squirrel(Gfx3D g, float[] m, Enemy3 e) {
        if (sqBody == null) buildSquirrel();
        float ph = e.hopT % Enemy3.SQ_CYCLE, air = Math.max(0f, Math.min(1f, (e.y - e.baseY) / 0.25f));
        float sit = ph < Enemy3.SQ_RUN ? 0f : sm(Math.min(1f, (ph - Enemy3.SQ_RUN) / 0.22f) * Math.min(1f, (Enemy3.SQ_CYCLE - ph) / 0.18f));
        float u = ph < Enemy3.SQ_RUN ? (ph % 0.3f) / 0.3f : 0f, reach = ph < Enemy3.SQ_RUN ? (float) Math.sin(u * 2 * PI) : 0f;      // + si allunga, - si raccoglie
        System.arraycopy(m, 0, a, 0, 16); Mat4.scale(a, 1.75f, 1.75f, 1.75f);
        // il corpo ruota sul bacino: disteso in corsa, ritto quando si ferma
        float hipY = 0.125f, hipZ = -0.11f, lean = -0.12f * reach * (1f - sit) - 0.95f * sit;
        float[] body = c; System.arraycopy(a, 0, body, 0, 16);
        Mat4.translate(body, 0, hipY - 0.012f * sit, hipZ + 0.03f * sit); Mat4.rotateX(body, lean); Mat4.translate(body, 0, -hipY, -hipZ);
        sqBody.draw(g, body, near);
        System.arraycopy(body, 0, d, 0, 16); Mat4.translate(d, 0, 0.243f, 0.105f);
        Mat4.rotateX(d, -lean * 0.95f + 0.05f * reach); Mat4.rotateY(d, sit * 0.75f * (float) Math.sin(e.anim * 2.3f)); Mat4.scale(d, 1.28f, 1.28f, 1.28f);
        sqHead.draw(g, d, near); g.draw(sqFace, d, 1, 1, 1, 1, 0.04f);
        System.arraycopy(body, 0, d, 0, 16); Mat4.translate(d, 0, 0.165f, -0.185f);
        Mat4.rotateX(d, -lean * 0.8f - 0.45f * (1f - sit) + 0.18f * reach + 0.06f * (float) Math.sin(e.anim * 5f)); Mat4.scale(d, 1.15f, 1.15f, 1.15f);
        sqTail.draw(g, d, near);
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, s * 0.062f, hipY - 0.005f, hipZ + 0.02f + 0.03f * sit); if (s < 0) Mat4.scale(d, -1, 1, 1);
            Mat4.rotateX(d, 0.75f * reach * (1f - sit) + 0.25f * air * (1f - sit)); sqHind.draw(g, d, near);
            System.arraycopy(body, 0, d, 0, 16); Mat4.translate(d, s * 0.044f, 0.128f, 0.062f); if (s < 0) Mat4.scale(d, -1, 1, 1);
            Mat4.rotateX(d, -0.85f * reach * (1f - sit) - 0.2f * air - 0.35f * sit); sqFore.draw(g, d, near);
        }
    }

    // ================================================================== topo selvatico
    private Clay.Fur moBody, moFoot;
    private Mesh moFace, moTail;

    private void buildMouse() {
        final float[] fur = rgb(140, 98, 60), furL = rgb(176, 130, 82), belly = rgb(236, 224, 204), pink = rgb(224, 164, 152), back = rgb(92, 64, 42);
        moBody = new Clay(true).soft(0.06f)
                .add(0, 0.135f, -0.15f, 0.105f, 0, 0.135f, 0.02f, 0.10f).add(0, 0.15f, 0.12f, 0.085f, 0, 0.14f, 0.2f, 0.062f).add(0.055f, 0.09f, -0.15f, 0.065f, 0.055f, 0.07f, -0.1f, 0.05f)
                .soft(0.035f).add(0, 0.13f, 0.24f, 0.042f, 0, 0.115f, 0.31f, 0.018f).add(0.024f, 0.115f, 0.24f, 0.026f, 0.018f, 0.108f, 0.28f, 0.016f)
                .fur(0.0195f, 17f, new Clay.Coat() {
                    @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) {
                        set(o, fur); mix(o, furL, 0.8f * ns(x * 22f, y * 22f, z * 22f, 3)); mix(o, back, 0.55f * sm((ny - 0.5f) * 2.2f)); mix(o, belly, sm((-ny - 0.1f) * 3f)); if (z > 0.29f) mix(o, pink, sm((z - 0.29f) * 40f));
                    }
                    @Override float len(float x, float y, float z) { return z > 0.29f ? 0.002f : 0.006f + 0.014f * sm((0.24f - z) * 9f); }
                }, 5);
        MeshBuilder b = new MeshBuilder();
        eye(b, 0.052f, 0.168f, 0.215f, 0.021f, null);
        b.colorf(0.62f, 0.32f, 0.30f); b.ellipsoid(0, 0.117f, 0.33f, 0.012f, 0.010f, 0.009f, 10, 7);
        for (int s = -1; s <= 1; s += 2) {
            // orecchio: conchiglia sottile, rosa dentro e bruna dietro
            int n = 14; float[][] ec = new float[n][]; float[] ex = new float[n], ey = new float[n];
            for (int i = 0; i < n; i++) { float u = i / (n - 1f), w = (float) Math.sqrt(Math.max(0f, 1f - (u - 0.52f) * (u - 0.52f) / 0.2704f)); ec[i] = new float[] {s * (0.045f + 0.042f * u), 0.195f + 0.1f * u, 0.128f - 0.03f * u}; ex[i] = 0.006f + 0.043f * w; ey[i] = 0.003f + 0.005f * w; }
            FoeModels.loft(b, ec, ex, ey, 0, 0, 1, 24, 1f, new FoeModels.Paint() {
                @Override void col(float t, float an, float x, float y, float z, float[] o) { float in = (float) Math.sin(an); set(o, fur); tint(o, 0.85f); mix(o, rgb(196, 122, 108), sm((in - 0.25f) * 3f)); tint(o, 0.75f + 0.3f * t); }
            }, 0, 0);
            for (int k = -1; k <= 2; k++) FoeModels.tube(b, s * 0.016f, 0.112f, 0.305f, s * 0.125f, 0.115f + k * 0.026f, 0.275f + 0.012f * k, 0.0014f, 0.0006f, 3, FoeModels.along(rgb(60, 50, 40), rgb(210, 200, 185)));
        }
        moFace = fin(b, 0.8f, 60f);
        b = new MeshBuilder();
        float[][] tc = new float[15][]; float[] r = new float[15];
        for (int i = 0; i < 15; i++) { float u = i / 14f; tc[i] = new float[] {0.055f * (float) Math.sin(u * 5f), 0.105f - 0.085f * sm(u * 1.8f) + 0.05f * u * u, -0.235f - 0.44f * u}; r[i] = 0.017f * (1f - 0.82f * u); }
        FoeModels.tube(b, tc, r, 10, new FoeModels.Paint() { @Override void col(float t, float an, float x, float y, float z, float[] o) { set(o, pink); mix(o, back, 0.35f * sm((float) Math.sin(an)) + 0.15f * (0.5f + 0.5f * (float) Math.sin(t * 170f))); } });
        moTail = fin(b, 0.2f, 20f);
        Clay f = new Clay(false).soft(0.02f).add(0, 0.02f, 0, 0.034f, 0, -0.03f, -0.006f, 0.018f).add(0, -0.03f, -0.006f, 0.016f, 0, -0.068f, 0.006f, 0.011f).soft(0.006f);
        for (int k = -1; k <= 1; k++) f.add(0, -0.072f, 0.008f, 0.0095f, k * 0.018f, -0.076f, 0.046f, 0.0055f);
        moFoot = f.fur(0.0092f, 20f, new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) { set(o, fur); mix(o, pink, sm((-0.03f - y) * 45f)); }
            @Override float len(float x, float y, float z) { return 0.010f * sm((y + 0.05f) * 25f); }
            @Override void comb(float x, float y, float z, float[] o) { o[0] = 0; o[1] = -1; o[2] = -0.2f; }
        }, 4);
    }

    void mouse(Gfx3D g, float[] m, Enemy3 e) {
        if (moBody == null) buildMouse();
        float run = e.anim * 16f;
        System.arraycopy(m, 0, a, 0, 16); Mat4.scale(a, 1.4f, 1.4f, 1.4f); Mat4.translate(a, 0, 0.012f * (float) Math.abs(Math.sin(run)), 0); Mat4.rotateX(a, 0.03f * (float) Math.sin(run));
        moBody.draw(g, a, near); g.draw(moFace, a, 1, 1, 1, 1, 0.03f);
        System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, 0, 0.1f, -0.23f); Mat4.rotateY(d, 0.28f * (float) Math.sin(e.anim * 5f)); Mat4.translate(d, 0, -0.1f, 0.23f); g.draw(moTail, d, 1, 1, 1, 1, 0);
        float[][] feet = {{0.052f, 0.085f}, {-0.052f, 0.085f}, {0.068f, -0.115f}, {-0.068f, -0.115f}};
        for (int i = 0; i < 4; i++) { System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, feet[i][0], 0.079f, feet[i][1]); Mat4.rotateX(d, 0.65f * (float) Math.sin(run + (i == 0 || i == 3 ? 0 : PI))); moFoot.draw(g, d, near); }
    }

    // ================================================================== gufo reale
    private static final float[] OWL = rgb(128, 88, 54), OWLL = rgb(196, 156, 108), OWLD = rgb(56, 37, 25), OWLP = rgb(206, 178, 136);
    private Mesh owBody, owFace, owArm, owHand, owFeet;

    /**
     * Una penna: dalla radice p lungo dir, larga w, con la punta tonda e il rachide un po' in rilievo. up = da che parte guarda la pagina; bars = quante barre
     * scure, k = tono. I bordi sono più chiari, così ognuna si stacca da quella sotto.
     */
    private static void feather(MeshBuilder b, float[] p, float[] dir, float[] up, float len, float w, float droop, int bars, float[] base, float[] dark, float k) {
        float dl = (float) Math.sqrt(dir[0] * dir[0] + dir[1] * dir[1] + dir[2] * dir[2]); float dx = dir[0] / dl, dy = dir[1] / dl, dz = dir[2] / dl;
        float sx = dy * up[2] - dz * up[1], sy = dz * up[0] - dx * up[2], sz = dx * up[1] - dy * up[0], sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz); sx /= sl; sy /= sl; sz /= sl;
        float ux = sy * dz - sz * dy, uy = sz * dx - sx * dz, uz = sx * dy - sy * dx;
        int n = bars > 0 ? 4 * bars : 4; float[][] c = new float[n + 1][], col = new float[n + 1][];
        for (int i = 0; i <= n; i++) {
            float t = i / (float) n, wd = w * (float) Math.sqrt(Math.max(0f, 1f - (float) Math.pow(Math.max(0f, (t - 0.55f) / 0.45f), 2.4))) * (0.55f + 0.45f * sm(t * 4f)), dr = -droop * t * t;
            c[i] = new float[] {p[0] + dx * len * t + ux * dr, p[1] + dy * len * t + uy * dr, p[2] + dz * len * t + uz * dr, wd};
            float[] o = base.clone(); if (bars > 0) mix(o, dark, 0.85f * sm(2.2f * (float) Math.sin(t * bars * 2 * PI) + 0.1f)); else mix(o, dark, 0.35f * (1f - t)); tint(o, k * (0.82f + 0.24f * t)); col[i] = o;
        }
        for (int i = 0; i < n; i++) for (int s = -1; s <= 1; s += 2) {
            float[] q0 = c[i], q1 = c[i + 1]; float e = 0.18f * w;
            float[][] v = {{q0[0] + ux * e, q0[1] + uy * e, q0[2] + uz * e}, {q0[0] + s * sx * q0[3], q0[1] + s * sy * q0[3], q0[2] + s * sz * q0[3]}, {q1[0] + s * sx * q1[3], q1[1] + s * sy * q1[3], q1[2] + s * sz * q1[3]}, {q1[0] + ux * e, q1[1] + uy * e, q1[2] + uz * e}};
            for (int j : new int[] {0, 1, 2, 0, 2, 3}) {
                float[] o = col[j < 2 ? i : i + 1]; boolean edge = j == 1 || j == 2; float r = edge ? 1.12f : 0.92f;
                b.colorf(Math.min(1f, o[0] * r), Math.min(1f, o[1] * r), Math.min(1f, o[2] * r));
                b.vert(v[j][0], v[j][1], v[j][2], ux + (edge ? s * 0.35f * sx : 0), uy + (edge ? s * 0.35f * sy : 0), uz + (edge ? s * 0.35f * sz : 0), 0, 0);
            }
        }
    }

    private void buildOwl() {
        // corpo in volo, quasi disteso: ventre, petto, testa grossa e tonda, due conche per la faccia
        Clay o = new Clay(true).soft(0.07f)
                .add(0, 0.18f, -0.22f, 0.05f, 0, 0.21f, -0.06f, 0.125f).add(0, 0.21f, -0.06f, 0.125f, 0, 0.29f, 0.09f, 0.135f).add(0, 0.36f, 0.17f, 0.125f, 0, 0.39f, 0.2f, 0.122f).add(0.05f, 0.38f, 0.21f, 0.09f, 0.06f, 0.38f, 0.23f, 0.075f)
                .soft(0.03f).dig(0.068f, 0.375f, 0.40f, 0.094f, 0.068f, 0.365f, 0.40f, 0.094f);
        MeshBuilder b = new MeshBuilder();
        final Clay.Coat plum = new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] c) {
                float face = (float) Math.hypot(Math.abs(x) - 0.066f, y - 0.37f);
                set(c, OWL); mix(c, OWLD, 0.55f * sm((ny - 0.1f) * 2f)); mix(c, OWLL, sm((-ny + 0.15f) * 2f));
                if (z > 0.2f && nz > 0.35f && face < 0.105f) { set(c, OWLP); mix(c, OWL, 0.45f * sm((0.05f - face) * 40f)); mix(c, OWLD, sm((face - 0.088f) * 90f)); mix(c, OWLP, sm((0.02f - Math.abs(x)) * 90f) * sm((0.40f - y) * 30f)); }
            }
        };
        o.skin(b, 0.014f, 0f, plum);
        // il mantello di penne: file sfalsate dalla coda alla testa, ognuna copre la radice di quella dietro
        java.util.Random r = new java.util.Random(12); float[] col = new float[3];
        for (int row = 0; row < 36; row++) {
            float u = row / 35f, cz = -0.245f + 0.525f * u, cy = 0.18f + 0.22f * sm(u * 1.02f), ty = 0.42f, L = 0.085f - 0.05f * u; int n = 26;
            for (int i = 0; i < n; i++) {
                double an = (i + 0.5 * (row % 2) + 0.35 * (r.nextFloat() - 0.5)) * 2 * Math.PI / n; float ca = (float) Math.cos(an), sa = (float) Math.sin(an);
                float lo = 0f, hi = 0.3f; for (int k = 0; k < 12; k++) { float mid = (lo + hi) / 2; if (o.dist(ca * mid, cy + sa * mid, cz) < 0) lo = mid; else hi = mid; }
                float x = ca * lo, y = cy + sa * lo, h = 0.004f, gx = o.dist(x + h, y, cz) - o.dist(x - h, y, cz), gy = o.dist(x, y + h, cz) - o.dist(x, y - h, cz), gz = o.dist(x, y, cz + h) - o.dist(x, y, cz - h), gl = (float) Math.sqrt(gx * gx + gy * gy + gz * gz) + 1e-9f; gx /= gl; gy /= gl; gz /= gl;
                float face = (float) Math.hypot(Math.abs(x) - 0.066f, y - 0.37f); if (cz > 0.19f && gz > 0.25f && face < 0.115f) continue;
                float vy = -0.12f, vz = -1f, dt = gy * vy + gz * vz, fx = -gx * dt + gx * 0.16f, fy = vy - gy * dt + gy * 0.16f, fz = vz - gz * dt + gz * 0.16f;      // verso la coda, la punta appena staccata
                boolean up = gy > 0.1f; set(col, up ? OWL : OWLL); mix(col, up ? OWLL : OWLP, 0.55f * r.nextFloat()); mix(col, OWLD, up ? 0.32f * r.nextFloat() : 0f);
                float w = 0.62f * L * (0.9f + 0.25f * r.nextFloat()), k = 0.92f + 0.16f * r.nextFloat();
                feather(b, new float[] {x - gx * 0.004f, y - gy * 0.004f, cz - gz * 0.004f}, new float[] {fx, fy, fz}, new float[] {gx, gy, gz}, L, w * 0.62f, 0f, 0, col, OWLD, k);
                if (!up || r.nextFloat() < 0.6f) {                                     // la goccia scura lungo il rachide
                    float q = 0.11f * w, e0 = 0.004f; float[][] v = new float[3][]; float sx = fy * gz - fz * gy, sy = fz * gx - fx * gz, sz = fx * gy - fy * gx;
                    float p0 = 0.35f * L, p1 = 0.96f * L; e0 += 0.12f * w;
                    v[0] = new float[] {x + fx * p0 + gx * e0 + sx * q, y + fy * p0 + gy * e0 + sy * q, cz + fz * p0 + gz * e0 + sz * q}; v[1] = new float[] {x + fx * p0 + gx * e0 - sx * q, y + fy * p0 + gy * e0 - sy * q, cz + fz * p0 + gz * e0 - sz * q}; v[2] = new float[] {x + fx * p1 + gx * e0, y + fy * p1 + gy * e0, cz + fz * p1 + gz * e0};
                    b.colorf(OWLD[0] * 1.35f, OWLD[1] * 1.3f, OWLD[2] * 1.2f); for (float[] p : v) b.vert(p[0], p[1], p[2], gx, gy, gz, 0, 0);
                }
            }
        }
        float[] top = {0, 1, 0};
        for (int k = -4; k <= 4; k++) feather(b, new float[] {0.012f * k, 0.185f - 0.002f * Math.abs(k), -0.2f}, new float[] {0.12f * k, -0.12f, -1f}, top, 0.27f - 0.006f * k * k, 0.03f, 0.015f, 3, OWL, OWLD, 1.05f - 0.04f * (k & 1));      // coda a ventaglio
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 6; k++)              // i ciuffi: penne lunghe, dritte e un po' indietro
            feather(b, new float[] {s * (0.066f + 0.008f * (k % 3)), 0.475f, 0.205f - 0.012f * (k / 3)}, new float[] {s * (0.42f + 0.10f * (k % 3)), 1f, -0.35f - 0.12f * (k / 3)}, new float[] {0, 0.3f, 1}, 0.135f - 0.014f * k, 0.016f, 0f, 0, k < 3 ? OWL : OWLD, OWLD, 0.9f);
        owBody = fin(b, 0.05f, 10f);
        // la faccia: raggi di piumette attorno agli occhi, sopracciglia chiare a V, occhi arancio, becco nero adunco
        b = new MeshBuilder();
        eye(b, 0.064f, 0.375f, 0.298f, 0.033f, rgb(250, 140, 20));
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 40; k++) {
                float an = k * 2 * PI / 40, ca = (float) Math.cos(an), sa = (float) Math.sin(an); if (s * ca < -0.55f && sa > -0.3f && sa < 0.75f) continue;
                float x = s * 0.066f + 0.034f * ca, y = 0.373f + 0.034f * sa, l = 0.056f + 0.01f * (k % 3), z = 0.297f; float ox = x + ca * l, oy = y + sa * l;
                float lo = 0.18f, hi = 0.36f; for (int j = 0; j < 12; j++) { float mid = (lo + hi) / 2; if (o.dist(ox, oy, mid) < 0) lo = mid; else hi = mid; }
                feather(b, new float[] {x, y, z}, new float[] {ox - x, oy - y, Math.max(lo + 0.004f, 0.262f) - z}, new float[] {0, 0, 1}, (float) Math.sqrt(l * l + 0.0006f), 0.0072f, 0f, 0, k % 2 == 0 ? OWLP : OWLL, OWLD, 1f);
            }
            for (int k = 0; k < 7; k++) feather(b, new float[] {s * (0.012f + 0.011f * k), 0.398f + 0.0075f * k, 0.322f - 0.0035f * k}, new float[] {s * 1f, 0.75f, -0.18f}, new float[] {0, 0.2f, 1}, 0.052f, 0.0095f, 0f, 0, OWLP, OWL, 1.08f);      // sopracciglia: lo sguardo severo
        }
        FoeModels.tube(b, new float[][] {{0, 0.372f, 0.29f}, {0, 0.362f, 0.33f}, {0, 0.343f, 0.352f}, {0, 0.318f, 0.352f}, {0, 0.303f, 0.341f}}, new float[] {0.02f, 0.0185f, 0.0145f, 0.008f, 0.001f}, 12, FoeModels.along(rgb(70, 64, 62), rgb(22, 20, 22)));
        for (int k = 0; k < 9; k++) { float an = -0.25f + 0.31f * (k - 4) * 0.8f; feather(b, new float[] {0.004f * (k - 4), 0.372f, 0.318f}, new float[] {(float) Math.sin(an), -0.75f, 0.12f}, new float[] {0, 0, 1}, 0.05f, 0.007f, 0f, 0, OWLP, OWLL, 1.05f); }      // baffi attorno al becco
        owFace = fin(b, 0.55f, 60f);
        // l'ala in due pezzi (braccio e mano), verso +x: copritrici in tre file sopra e sotto, remiganti barrate
        float[] dn = {0, -1, 0};
        b = new MeshBuilder();
        FoeModels.loft(b, new float[][] {{-0.02f, 0, 0}, {0.08f, 0.012f, 0.02f}, {0.2f, 0.012f, 0.045f}, {0.33f, 0, 0.05f}}, new float[] {0.05f, 0.055f, 0.045f, 0.035f}, new float[] {0.03f, 0.024f, 0.017f, 0.012f}, 0, 1, 0, 14, 1f, FoeModels.along(OWL, OWL), 0, 0);
        for (int k = 0; k < 12; k++) { float t = k / 11f; feather(b, new float[] {0.0f + 0.33f * t, -0.004f - 0.001f * k, -0.005f + 0.04f * t}, new float[] {0.05f + 0.22f * t, -0.03f, -1f}, top, 0.29f + 0.03f * t, 0.034f, 0.02f, 4, OWL, OWLD, 0.95f + 0.06f * (k & 1)); }
        for (int row = 0; row < 6; row++) for (int k = 0; k < 13; k++) {
            float t = (k + 0.5f * (row & 1)) / 12.5f, z = -0.035f + 0.032f * row + 0.045f * t, L = 0.125f - 0.015f * row; float[] cl = OWL.clone(); mix(cl, row == 1 ? OWLL : OWLD, 0.35f * r.nextFloat() + (row == 1 ? 0.3f : 0.12f));
            feather(b, new float[] {0.34f * t, 0.014f + (row < 4 ? 0.004f * row : 0.016f - 0.007f * (row - 3)), z}, new float[] {0.05f + 0.2f * t, -0.09f, -1f}, top, L, 0.022f, 0.004f, row < 2 ? 1 : 0, cl, OWLD, 1f);
            feather(b, new float[] {0.34f * t, -0.012f - 0.003f * row, z}, new float[] {0.05f + 0.2f * t, 0.05f, -1f}, dn, L, 0.022f, 0.004f, 0, OWLL, OWL, 1f);
        }
        owArm = fin(b, 0.05f, 10f);
        b = new MeshBuilder();
        FoeModels.loft(b, new float[][] {{-0.02f, 0, 0}, {0.05f, 0, 0.005f}, {0.12f, -0.002f, -0.01f}, {0.17f, -0.004f, -0.035f}}, new float[] {0.036f, 0.032f, 0.022f, 0.006f}, new float[] {0.012f, 0.01f, 0.007f, 0.003f}, 0, 1, 0, 12, 1f, FoeModels.along(OWL, OWL), 0, 0);
        for (int k = 0; k < 10; k++) { float t = k / 9f, an = 1.33f - 1.25f * t; feather(b, new float[] {-0.01f + 0.15f * t, -0.004f - 0.0012f * k, -0.012f - 0.012f * t}, new float[] {(float) Math.cos(an), -0.02f, -(float) Math.sin(an)}, top, 0.32f + 0.075f * (float) Math.sin(t * 2.4f), 0.031f, 0.03f, 5, OWL, OWLD, 0.92f + 0.07f * (k & 1)); }
        for (int row = 0; row < 4; row++) for (int k = 0; k < 8; k++) {
            float t = (k + 0.5f * (row & 1)) / 7.5f, an = 1.38f - 1.1f * t; float[] cl = OWL.clone(); mix(cl, OWLD, 0.3f * r.nextFloat() + 0.1f);
            for (int s = 0; s < 2; s++) feather(b, new float[] {-0.01f + 0.14f * t, s == 0 ? 0.011f + 0.003f * row : -0.01f - 0.002f * row, -0.02f + 0.024f * row - 0.012f * t}, new float[] {(float) Math.cos(an), s == 0 ? -0.08f : 0.05f, -(float) Math.sin(an)}, s == 0 ? top : dn, 0.13f - 0.028f * row, 0.021f, 0.003f, s == 0 && row == 0 ? 1 : 0, s == 0 ? cl : OWLL, s == 0 ? OWLD : OWL, 1f);
        }
        owHand = fin(b, 0.05f, 10f);
        // zampe piumate, dita gialle, artigli neri (origine all'anca)
        b = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.06f;
            FoeModels.tube(b, new float[][] {{x, 0.03f, -0.01f}, {x, -0.03f, 0.0f}, {x, -0.085f, 0.015f}, {x, -0.105f, 0.02f}}, new float[] {0.045f, 0.036f, 0.022f, 0.012f}, 12, FoeModels.along(OWLL, OWLP));
            for (int t = 0; t < 4; t++) {
                float an = t == 3 ? PI : -0.55f + 0.55f * t, cx = (float) Math.sin(an), cz = (float) Math.cos(an), l = t == 3 ? 0.035f : 0.05f;
                FoeModels.tube(b, new float[][] {{x, -0.1f, 0.018f}, {x + cx * l * 0.6f, -0.1f, 0.018f + cz * l * 0.6f}, {x + cx * l, -0.115f, 0.018f + cz * l}}, new float[] {0.013f, 0.0115f, 0.009f}, 8, FoeModels.along(rgb(214, 178, 96), rgb(186, 146, 70)));
                FoeModels.tube(b, new float[][] {{x + cx * l, -0.115f, 0.018f + cz * l}, {x + cx * (l + 0.016f), -0.128f, 0.018f + cz * (l + 0.016f)}, {x + cx * (l + 0.012f), -0.152f, 0.018f + cz * (l + 0.012f)}}, new float[] {0.0085f, 0.006f, 0.0008f}, 7, FoeModels.along(rgb(40, 34, 34), rgb(8, 8, 8)));
            }
        }
        owFeet = fin(b, 0.35f, 30f);
    }

    /** flap = battito del braccio, sweep = ali raccolte indietro, strike = artigli avanti. */
    void owl(Gfx3D g, float[] m, Enemy3 e) {
        if (owBody == null) buildOwl();
        float t = e.t, an = e.anim, flap, lag, sweep = 0f, strike = 0f;
        if (e.mode == 1) {                                            // picchiata: ali chiuse a V, in fondo si spalancano per frenare
            float u = Math.min(1f, t / 0.85f), br = sm((u - 0.72f) / 0.28f); flap = 0.45f - 0.35f * br; lag = -0.35f + 0.55f * br; sweep = 0.8f * (1f - br); strike = br;
        } else if (e.mode == 2) { flap = 0.15f + 0.75f * (float) Math.sin(t * 16f); lag = -0.5f * (float) Math.cos(t * 16f); strike = Math.max(0f, 1f - t * 4f); }
        else { float w = e.mode == 3 ? an * 9f : an * 5.5f; flap = 0.1f + 0.62f * (float) Math.sin(w); lag = -0.08f - 0.5f * (float) Math.cos(w); }
        System.arraycopy(m, 0, a, 0, 16); Mat4.translate(a, 0, -0.06f - 0.05f * (float) Math.sin(flap), 0); Mat4.scale(a, 1.18f, 1.18f, 1.18f);
        g.draw(owBody, a, 1, 1, 1, 1, 0); g.draw(owFace, a, 1, 1, 1, 1, 0.06f);
        System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, 0, 0.12f, -0.07f + 0.09f * strike); Mat4.rotateX(d, 0.95f - 1.75f * strike); g.draw(owFeet, d, 1, 1, 1, 1, 0);
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, s * 0.085f, 0.315f, 0.03f); if (s < 0) Mat4.scale(d, -1, 1, 1);
            Mat4.rotateY(d, sweep * 0.6f); Mat4.rotateZ(d, flap); g.draw(owArm, d, 1, 1, 1, 1, 0);
            Mat4.translate(d, 0.33f, 0, 0.045f); Mat4.rotateY(d, sweep * 0.9f); Mat4.rotateZ(d, lag); g.draw(owHand, d, 1, 1, 1, 1, 0);
        }
    }
}
