package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * L'aquila reale del cielo: due metri e mezzo d'apertura, penne una per una (copritrici, secondarie, primarie a dita), testa dorata, becco
 * adunco, artigli. Le ali hanno due snodi: in quota plana, in picchiata le raccoglie, sul robot le spalanca e allunga le zampe.
 */
final class FoeEagle {
    private Mesh body, eyes, inner, outer, tail, leg;
    private final float[] a = new float[16], b = new float[16], c = new float[16];
    /** Quanto sono raccolte le ali e quanto sono tese le zampe: seguono la fase con calma. */
    private final java.util.WeakHashMap<Enemy3, float[]> pose = new java.util.WeakHashMap<Enemy3, float[]>();

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    /** Una penna: da (x0, z0) verso l'angolo ang (0 = +x, negativo = indietro), curva appena in giù; barre scure e punta più scura. */
    private static void feather(MeshBuilder m, float x0, float y0, float z0, float ang, float len, float wd, float[] col, float dark, float droop, float finger) {
        final int n = 6;
        float dx = (float) Math.cos(ang), dz = (float) Math.sin(ang), px = -dz, pz = dx;
        float[][] l = new float[n + 1][], r = new float[n + 1][], q = new float[n + 1][];
        for (int i = 0; i <= n; i++) {
            float t = i / (float) n, w = wd * (0.55f + 0.45f * sm(t * 3f)) * (t > 0.72f ? (float) Math.sqrt(Math.max(0f, 1f - (t - 0.72f) * (t - 0.72f) / 0.0785f)) : 1f) * (1f - finger * sm((t - 0.45f) * 3f));
            float cx = x0 + dx * len * t, cz = z0 + dz * len * t, y = y0 - droop * t * t * len;
            q[i] = new float[] {cx, y + 0.006f, cz};
            l[i] = new float[] {cx + px * w, y - 0.004f, cz + pz * w};
            r[i] = new float[] {cx - px * w, y - 0.004f, cz - pz * w};
        }
        for (int i = 0; i < n; i++) for (int s = 0; s < 2; s++) {
            float[][] e = s == 0 ? l : r;
            float[][] v = {q[i], e[i], e[i + 1], q[i], e[i + 1], q[i + 1]};
            int[] k = {i, i, i + 1, i, i + 1, i + 1};
            boolean[] ed = {false, true, true, false, true, false};
            for (int j = 0; j < 6; j++) {
                float t = k[j] / (float) n, bar = 0.5f + 0.5f * (float) Math.sin(t * 22f + x0 * 9f), sh = (1f - dark * sm((t - 0.35f) * 1.6f)) * (0.88f + 0.12f * bar) * (ed[j] ? 0.72f : 1.08f);
                m.colorf(col[0] * sh, col[1] * sh, col[2] * sh);
                m.vert(v[j][0], v[j][1], v[j][2], ed[j] ? (s == 0 ? px : -px) * 0.35f : 0f, 0.94f, ed[j] ? (s == 0 ? pz : -pz) * 0.35f : 0f, ed[j] ? (s == 0 ? 0f : 1f) : 0.5f, t);
            }
        }
    }

    private static Mesh fin(MeshBuilder m, int tex, float spec, float shine) { Mesh q = m.build(tex, false, true); q.spec = spec; q.shine = shine; return q; }

    private void build() {
        final float[] dark = {0.27f, 0.17f, 0.10f}, mid = {0.44f, 0.29f, 0.17f}, gold = {0.86f, 0.58f, 0.27f}, pale = {0.70f, 0.58f, 0.42f}, black = {0.12f, 0.085f, 0.065f};
        FoeModels.Paint plum = new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) {
                float f = 0.5f + 0.5f * (float) Math.sin(x * 90f + (float) Math.sin(z * 38f) * 2.4f) * (float) Math.sin(z * 64f);
                FoeModels.mix(dark, mid, 0.25f + 0.55f * f, o);
                FoeModels.mix(o, gold, sm((z - 0.26f) / 0.16f) * (0.55f + 0.45f * f) * (float) (0.55 + 0.45 * Math.sin(an)), o);      // nuca dorata
                FoeModels.mix(o, pale, 0.35f * sm(-(float) Math.sin(an) * 1.6f) * f, o);
            }
        };
        MeshBuilder m = new MeshBuilder();
        FoeModels.loft(m, new float[][] {{0, -0.01f, -0.46f}, {0, 0, -0.32f}, {0, 0.0f, -0.10f}, {0, 0.02f, 0.12f}, {0, 0.05f, 0.27f}, {0, 0.085f, 0.37f}, {0, 0.10f, 0.45f}, {0, 0.095f, 0.53f}, {0, 0.08f, 0.575f}},
                new float[] {0.05f, 0.11f, 0.175f, 0.18f, 0.13f, 0.095f, 0.09f, 0.065f, 0.03f}, new float[] {0.035f, 0.09f, 0.145f, 0.155f, 0.125f, 0.095f, 0.088f, 0.062f, 0.035f}, 0, 1, 0, 20, 1f, plum, 3f, 3f);
        // penne del collo e del dorso: scaglie appuntite sovrapposte
        java.util.Random r = new java.util.Random(5);
        for (int i = 0; i < 64; i++) {
            float z = 0.40f - 0.74f * i / 64f, an = 0.35f + 2.45f * r.nextFloat(), w = z > 0.25f ? 0.105f : 0.17f, x = w * (float) Math.cos(an), y = (z > 0.25f ? 0.085f : 0.01f) + (z > 0.25f ? 0.095f : 0.145f) * (float) Math.sin(an);
            float[] col = z > 0.2f ? gold : r.nextFloat() < 0.4f ? mid : dark;
            feather(m, x, y, z, -1.5708f + 0.35f * x, 0.13f + 0.05f * r.nextFloat(), 0.026f, col, 0.25f, 0.35f, 0f);
        }
        // becco: cera gialla, uncino scuro
        FoeModels.tube(m, new float[][] {{0, 0.092f, 0.545f}, {0, 0.094f, 0.60f}, {0, 0.080f, 0.655f}, {0, 0.040f, 0.690f}, {0, 0.000f, 0.688f}}, new float[] {0.048f, 0.042f, 0.032f, 0.018f, 0.002f}, 12, new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) { FoeModels.mix(new float[] {0.95f, 0.70f, 0.14f}, new float[] {0.10f, 0.09f, 0.10f}, sm((z - 0.585f) / 0.05f), o); }
        });
        FoeModels.tube(m, new float[][] {{0, 0.062f, 0.56f}, {0, 0.052f, 0.62f}, {0, 0.045f, 0.655f}}, new float[] {0.026f, 0.020f, 0.004f}, 8, FoeModels.flat(new float[] {0.22f, 0.17f, 0.12f}));
        body = fin(m, Img.FOE_OWL, 0.05f, 12f);

        m = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) {
            m.colorf(1.0f, 0.62f, 0.08f); m.ellipsoid(s * 0.066f, 0.118f, 0.515f, 0.016f, 0.017f, 0.018f, 10, 7);
            m.colorf(0.01f, 0.01f, 0.01f); m.ellipsoid(s * 0.076f, 0.118f, 0.522f, 0.009f, 0.011f, 0.011f, 8, 5);
            m.colorf(0.16f, 0.10f, 0.06f); m.ellipsoid(s * 0.063f, 0.138f, 0.515f, 0.026f, 0.010f, 0.036f, 8, 5);          // arcata: lo sguardo severo
        }
        eyes = fin(m, -1, 0.7f, 70f);

        // braccio: dalla spalla al polso
        FoeModels.Paint arm = new FoeModels.Paint() { @Override void col(float t, float an, float x, float y, float z, float[] o) { float f = 0.5f + 0.5f * (float) Math.sin(x * 70f) * (float) Math.sin(z * 90f); FoeModels.mix(dark, mid, 0.35f + 0.5f * f, o); } };
        m = new MeshBuilder();
        FoeModels.loft(m, new float[][] {{-0.06f, 0, 0}, {0.18f, 0.02f, 0.05f}, {0.40f, 0.025f, 0.10f}, {0.58f, 0.015f, 0.11f}}, new float[] {0.12f, 0.11f, 0.085f, 0.06f}, new float[] {0.05f, 0.042f, 0.032f, 0.024f}, 0, 1, 0, 12, 1f, arm, 2f, 2f);
        for (int row = 0; row < 3; row++) {                                       // secondarie, copritrici grandi, copritrici piccole
            int n = row == 0 ? 12 : row == 1 ? 13 : 12;
            for (int k = 0; k < n; k++) {
                float u = k / (n - 1f), x = 0.02f + 0.56f * u, z = 0.02f + 0.08f * u - (row == 0 ? 0.03f : row == 1 ? 0.0f : -0.035f), len = row == 0 ? 0.45f + 0.03f * (float) Math.sin(u * 3f) : row == 1 ? 0.25f : 0.14f;
                feather(m, x, 0.004f + 0.014f * row - 0.0012f * k, z, -1.5708f + 0.10f + 0.16f * u, len, row == 0 ? 0.040f : 0.034f, row == 0 ? dark : row == 1 ? mid : (k % 3 == 0 ? pale : mid), row == 0 ? 0.55f : 0.35f, 0.10f, 0f);
            }
        }
        inner = fin(m, Img.FOE_OWLWING, 0.05f, 12f);

        // mano: dal polso alla punta, con le primarie a dita
        m = new MeshBuilder();
        FoeModels.loft(m, new float[][] {{-0.03f, 0, 0}, {0.12f, 0.004f, 0.012f}, {0.27f, 0, -0.015f}}, new float[] {0.062f, 0.050f, 0.022f}, new float[] {0.026f, 0.020f, 0.010f}, 0, 1, 0, 10, 1f, arm, 2f, 2f);
        for (int k = 0; k < 10; k++) {
            float u = k / 9f, x = 0.0f + 0.27f * u, ang = -1.42f + 1.28f * u, len = 0.45f + 0.20f * (float) Math.sin(3.1416f * (0.15f + 0.72f * u));
            feather(m, x, 0.0f - 0.0014f * k, -0.01f, ang, len, 0.037f, black, 0.1f, -0.10f - 0.10f * u, 0.55f * sm(u * 1.8f));
        }
        for (int k = 0; k < 9; k++) { float u = k / 8f; feather(m, 0.26f * u, 0.014f, 0.005f, -1.42f + 1.12f * u, 0.20f, 0.030f, mid, 0.4f, 0f, 0f); }
        outer = fin(m, Img.FOE_OWLWING, 0.05f, 12f);

        m = new MeshBuilder();
        for (int k = 0; k < 12; k++) { float u = k / 11f * 2 - 1; feather(m, 0.05f * u, -0.003f * Math.abs(k - 5.5f), 0f, -1.5708f + 0.62f * u, 0.44f - 0.05f * u * u, 0.042f, k % 2 == 0 ? dark : black, 0.55f, 0.06f, 0f); }
        for (int k = 0; k < 7; k++) { float u = k / 6f * 2 - 1; feather(m, 0.05f * u, 0.012f, 0.03f, -1.5708f + 0.45f * u, 0.20f, 0.036f, pale, 0.3f, 0.05f, 0f); }
        tail = fin(m, Img.FOE_OWLWING, 0.05f, 12f);

        // zampa: calzone di penne, tarso giallo, quattro dita con gli artigli
        m = new MeshBuilder();
        FoeModels.tube(m, new float[][] {{0, 0.02f, 0}, {0, -0.09f, 0.02f}, {0, -0.17f, 0.03f}}, new float[] {0.07f, 0.055f, 0.026f}, 10, FoeModels.flat(new float[] {0.50f, 0.34f, 0.20f}));
        FoeModels.tube(m, new float[][] {{0, -0.15f, 0.03f}, {0, -0.25f, 0.04f}}, new float[] {0.021f, 0.019f}, 8, FoeModels.flat(new float[] {0.92f, 0.70f, 0.16f}));
        for (int k = 0; k < 4; k++) {
            float an = k == 3 ? 3.1416f : (k - 1) * 0.55f, dx = (float) Math.sin(an), dz = (float) Math.cos(an);
            FoeModels.tube(m, new float[][] {{0, -0.25f, 0.04f}, {dx * 0.055f, -0.262f, 0.04f + dz * 0.055f}, {dx * 0.10f, -0.285f, 0.04f + dz * 0.10f}}, new float[] {0.017f, 0.015f, 0.012f}, 7, FoeModels.flat(new float[] {0.92f, 0.70f, 0.16f}));
            FoeModels.tube(m, new float[][] {{dx * 0.10f, -0.283f, 0.04f + dz * 0.10f}, {dx * 0.128f, -0.305f, 0.04f + dz * 0.128f}, {dx * 0.120f, -0.345f, 0.04f + dz * 0.120f}}, new float[] {0.012f, 0.009f, 0.001f}, 7, FoeModels.flat(new float[] {0.06f, 0.05f, 0.05f}));
        }
        leg = fin(m, -1, 0.18f, 24f);
    }

    void draw(Gfx3D g, float[] m, Enemy3 e) {
        if (body == null) build();
        float[] p = pose.get(e);
        if (p == null) pose.put(e, p = new float[] {0f, 0f, e.anim});
        float dt = Math.max(0f, Math.min(0.1f, e.anim - p[2])), u = e.mode == 2 ? Math.max(0f, e.t / World3D.DIVE - 0.11f) : 0f;
        p[2] = e.anim;
        float fold = e.mode == 2 && u < 0.36f ? 1f : 0f, reach = e.mode == 2 && u > 0.22f && u < 0.62f ? 1f : 0f;
        p[0] += (fold - p[0]) * Math.min(1f, 7f * dt); p[1] += (reach - p[1]) * Math.min(1f, 9f * dt);
        boolean beat = e.mode == 1 || e.mode == 3 || e.mode == 2 && u > 0.5f;
        float ph = e.anim * (beat ? 9.5f : 1.1f), amp = beat ? 0.62f : 0.05f, fl = (float) Math.sin(ph) * amp * (1f - p[0]), fl2 = (float) Math.sin(ph - 0.9f) * amp * 0.8f * (1f - p[0]);
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.translate(a, 0, 0.35f - 0.10f * fl, 0);
        Mat4.scale(a, 1.25f, 1.25f, 1.25f);
        g.draw(body, a, 1, 1, 1, 1, 0);
        g.draw(eyes, a, 1, 1, 1, 1, 0.15f);
        System.arraycopy(a, 0, b, 0, 16);
        Mat4.translate(b, 0, 0.0f, -0.40f);
        Mat4.rotateX(b, 0.10f - 0.45f * p[1]);
        Mat4.scale(b, 1f - 0.45f * p[0], 1f, 1f);
        g.draw(tail, b, 1, 1, 1, 1, 0);
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(a, 0, b, 0, 16);
            if (s < 0) Mat4.scale(b, -1, 1, 1);
            Mat4.translate(b, 0.13f, 0.09f, 0.10f);
            Mat4.rotateZ(b, 0.16f + fl + 0.25f * p[0] + 0.35f * p[1]);
            Mat4.rotateY(b, 0.55f * p[0]);
            g.draw(inner, b, 1, 1, 1, 1, 0);
            Mat4.translate(b, 0.57f, 0.015f, 0.105f);
            Mat4.rotateZ(b, -0.10f + fl2 - 0.2f * p[0]);
            Mat4.rotateY(b, 0.10f + 1.15f * p[0]);
            g.draw(outer, b, 1, 1, 1, 1, 0);
            System.arraycopy(a, 0, c, 0, 16);
            Mat4.translate(c, s * 0.08f, -0.08f, -0.08f);
            Mat4.rotateX(c, 1.35f - 2.05f * p[1]);
            g.draw(leg, c, 1, 1, 1, 1, 0);
        }
    }
}
