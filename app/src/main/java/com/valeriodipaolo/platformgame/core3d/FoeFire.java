package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * I nemici del rogo: riccio di magma, pipistrello di brace, tizzone, bomba di lava, salamandra. Roccia e pelle scura prendono la
 * luce del fuoco vicino (Gfx3D.lights); le crepe, le punte, gli occhi e le macchie ardono da soli, perché il loro colore supera 1
 * (GlShaders: nei modelli con durezza del riflesso negativa un colore oltre 1 è luce propria, non superficie). Le fiamme vere
 * attorno ai corpi sono particelle e le aggiunge Scene3D (foeFire). Ogni modello guarda verso +z con i piedi a y = 0.
 */
final class FoeFire {
    private static final float PI = (float) Math.PI;
    private final float[] a = new float[16], b2 = new float[16];
    private static final float[] ROCK = {0.085f, 0.07f, 0.066f}, ROCK2 = {0.23f, 0.18f, 0.16f}, HOT = {2.0f, 0.5f, 0.05f}, CORE = {2.0f, 1.42f, 0.5f};

    private static Mesh fin(MeshBuilder b, int tex, float spec, float shine) {
        Mesh m = b.build(tex, false, true);
        m.spec = spec; m.shine = -shine;                               // negativa: luce di contorno e colori che ardono
        return m;
    }

    private static float nz(float x, float y, float z, int seed) { return MeshBuilder.noise3(x, y, z, seed); }

    /**
     * Crosta di magma: la dipinge lo shader punto per punto (GlShaders.crustAt) dalla posizione nel modello, che viaggia al posto del
     * colore. freq = quante placche. In questi pezzi l'emissione passata a draw è il calore delle crepe (HEAT = normale).
     */
    private static final float HEAT = 0.4f;
    private static final FoeModels.Paint POS = new FoeModels.Paint() {
        @Override void col(float t, float an, float x, float y, float z, float[] o) { o[0] = x; o[1] = y; o[2] = z; }
    };

    private static Mesh crust(MeshBuilder b, float freq) {
        Mesh m = b.build(-1, false, true);
        m.spec = 0.4f; m.shine = -100f - freq;
        return m;
    }

    private static void eye(MeshBuilder b, float x, float y, float z, float r, float s) {
        b.colorf(0.03f, 0.02f, 0.02f); b.ellipsoid(x, y, z, r * 1.35f, r * 1.2f, r, 12, 8);
        b.colorf(CORE[0], CORE[1] * 1.15f, CORE[2]); b.ellipsoid(x + s * r * 0.12f, y, z + r * 0.35f, r, r * 0.86f, r * 0.8f, 12, 8);
        b.colorf(0.02f, 0.01f, 0.01f); b.ellipsoid(x + s * r * 0.2f, y, z + r * 1.05f, r * 0.24f, r * 0.62f, r * 0.24f, 8, 6);   // pupilla verticale
    }

    // ================================================================== riccio di magma
    private Mesh hogBody, hogBits, hogSpines, hogLeg;

    private void buildHog() {
        MeshBuilder b = new MeshBuilder();
        int m0 = b.mark();
        FoeModels3.body(b, new float[][] {{0, 0.27f, -0.47f}, {0, 0.31f, -0.36f}, {0, 0.35f, -0.12f}, {0, 0.34f, 0.12f}, {0, 0.3f, 0.3f}, {0, 0.25f, 0.44f}, {0, 0.22f, 0.56f}, {0, 0.215f, 0.61f}},
                new float[] {0.03f, 0.23f, 0.33f, 0.31f, 0.23f, 0.14f, 0.075f, 0.02f}, new float[] {0.03f, 0.2f, 0.28f, 0.27f, 0.2f, 0.125f, 0.065f, 0.02f}, 34, 26, POS, 1f, 1f);
        b.rough(m0, 0.03f, 8f, 4, false);
        hogBody = crust(b, 6.5f);
        b = new MeshBuilder();
        b.colorf(0.03f, 0.025f, 0.025f); b.ellipsoid(0, 0.235f, 0.615f, 0.042f, 0.035f, 0.03f, 10, 7);                 // naso di ossidiana
        for (int s = -1; s <= 1; s += 2) {
            eye(b, s * 0.115f, 0.335f, 0.42f, 0.046f, s);
            FoeModels.tube(b, s * 0.045f, 0.375f, 0.48f, s * 0.18f, 0.425f, 0.38f, 0.026f, 0.018f, 7, FoeModels.flat(ROCK));     // sopracciglio di roccia, sguardo cattivo
            FoeModels.quill(b, s * 0.17f, 0.42f, 0.27f, s * 0.7f, 1f, 0.1f, 0.13f, 0.05f, ROCK, ROCK2, HOT);                  // orecchio a scheggia
        }
        hogBits = fin(b, -1, 0.35f, 22f);
        // aculei: lame di basalto con la punta che arde, più lunghi in cresta, pettinati all'indietro
        b = new MeshBuilder();
        java.util.Random r = new java.util.Random(6);
        for (int row = 0; row < 9; row++) {
            float z = 0.2f - row * 0.082f, ring = (float) Math.sqrt(Math.max(0.05f, 1f - (z + 0.1f) * (z + 0.1f) / 0.22f));
            int n = 13;
            for (int k = 0; k < n; k++) {
                float an = PI * (0.06f + 0.88f * (k + 0.5f * (row % 2)) / (n - 0.5f)) + (r.nextFloat() - 0.5f) * 0.09f;
                float ca = (float) Math.cos(an), sa = (float) Math.sin(an);
                float px = ca * 0.3f * ring, py = 0.34f + sa * 0.245f * ring, up = 0.55f + 0.45f * sa;
                float len = (0.2f + 0.17f * sa) * (0.85f + 0.3f * r.nextFloat());
                boolean live = r.nextFloat() < 0.8f;
                float h = 0.7f + 0.3f * r.nextFloat();
                FoeModels.quill(b, px, py, z, ca * 0.95f, sa * 0.95f * up + 0.15f, -0.75f - 0.25f * r.nextFloat(), len, 0.034f, ROCK, live ? new float[] {0.62f, 0.12f, 0.03f} : ROCK2,
                        live ? new float[] {2f * h, 1.05f * h, 0.22f * h} : new float[] {0.4f, 0.32f, 0.28f});
            }
        }
        hogSpines = fin(b, -1, 0.3f, 24f);
        b = new MeshBuilder();
        FoeModels.tube(b, new float[][] {{0, 0.03f, 0}, {0, -0.07f, 0.01f}, {0, -0.15f, 0.02f}}, new float[] {0.075f, 0.055f, 0.05f}, 10, POS);
        hogLeg = crust(b, 9f);
    }

    void drawHog(Gfx3D g, float[] m, Enemy3 e) {
        if (hogBody == null) buildHog();
        float walk = e.anim * 10f, pulse = 1f + 0.1f * (float) Math.sin(e.anim * 5f);
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.translate(a, 0, 0.015f * (float) Math.sin(walk * 2f), 0);
        Mat4.rotateZ(a, 0.04f * (float) Math.sin(walk));
        g.draw(hogBody, a, 1, 1, 1, 1, HEAT * pulse);
        g.draw(hogBits, a, 1, 1, 1, 1, 0);
        System.arraycopy(a, 0, b2, 0, 16);
        float puff = 1f + 0.035f * (float) Math.sin(e.anim * 4f);
        Mat4.translate(b2, 0, 0.33f, -0.05f);
        Mat4.scale(b2, puff, puff, puff);
        Mat4.translate(b2, 0, -0.33f, 0.05f);
        g.draw(hogSpines, b2, pulse, pulse, pulse, 1, 0);
        for (int i = 0; i < 4; i++) {
            int s = i % 2 == 0 ? -1 : 1;
            boolean front = i >= 2;
            System.arraycopy(m, 0, b2, 0, 16);
            Mat4.translate(b2, s * 0.2f, 0.17f, front ? 0.22f : -0.22f);
            Mat4.rotateX(b2, (float) Math.sin(walk + (s > 0 == front ? 0 : PI)) * 0.55f);
            g.draw(hogLeg, b2, 1, 1, 1, 1, HEAT);
        }
    }

    // ================================================================== pipistrello di brace
    private Mesh batBody, batWing;

    private void buildBat() {
        final float[] fur = {0.17f, 0.115f, 0.1f}, furD = {0.07f, 0.05f, 0.048f}, ash = {0.34f, 0.25f, 0.21f};
        MeshBuilder b = new MeshBuilder();
        FoeModels.Paint coat = new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) {
                FoeModels.mix(furD, fur, nz(x * 26f, y * 11f, z * 26f, 4), o);
                float chest = FoeModels.sm((z - 0.06f) * 9f) * FoeModels.sm((nz(x * 15f, y * 15f, z * 15f, 9) - 0.42f) * 6f) * FoeModels.sm(1.6f - Math.abs(y + 0.03f) * 14f);
                FoeModels.mix(o, HOT, chest, o);                                   // il petto arde sotto il pelo
            }
        };
        int m0 = b.mark();
        FoeModels.ballY(b, 0, -0.02f, 0, 0.15f, 0.21f, 0.14f, 26, 20, coat, 0, 0);
        FoeModels.ballY(b, 0, 0.165f, 0.045f, 0.12f, 0.108f, 0.11f, 24, 16, coat, 0, 0);
        b.rough(m0, 0.014f, 22f, 6, false);
        java.util.Random r = new java.util.Random(8);
        for (int i = 0; i < 90; i++) {                                                // collare e dorso: ciocche irte color cenere
            float an = r.nextFloat() * 2 * PI, y = 0.1f - 0.26f * r.nextFloat(), ca = (float) Math.cos(an), sa = (float) Math.sin(an);
            if (sa > 0.45f && y < 0.03f) continue;
            FoeModels.quill(b, ca * 0.125f, y, sa * 0.115f, ca, 0.35f - 1.1f * r.nextFloat(), sa, 0.075f, 0.017f, furD, fur, ash);
        }
        b.colorf(0.13f, 0.09f, 0.085f); b.ellipsoid(0, 0.13f, 0.15f, 0.058f, 0.045f, 0.05f, 14, 9);
        b.colorf(0.05f, 0.03f, 0.03f); b.bipyramid(0, 0.165f, 0.195f, 0.024f, 0.026f, 5);
        for (int s = -1; s <= 1; s += 2) {
            // orecchie grandi: scheggia scura fuori, brace dentro
            FoeModels.quill(b, s * 0.07f, 0.235f, 0.03f, s * 0.35f, 1f, -0.12f, 0.23f, 0.062f, furD, fur, ash);
            FoeModels.quill(b, s * 0.072f, 0.245f, 0.06f, s * 0.35f, 1f, -0.1f, 0.15f, 0.034f, new float[] {0.7f, 0.12f, 0.03f}, HOT, HOT);
            eye(b, s * 0.056f, 0.19f, 0.128f, 0.026f, s);
            b.colorf(0.95f, 0.9f, 0.8f); b.bipyramid(s * 0.022f, 0.09f, 0.18f, 0.009f, 0.026f, 5);                 // zanne
            FoeModels.quill(b, s * 0.06f, -0.21f, 0.02f, s * 0.15f, -1f, 0.25f, 0.08f, 0.018f, furD, furD, ash);       // zampette
        }
        batBody = fin(b, -1, 0.15f, 12f);
        // ala: dita ossute, membrana di cuoio scuro che verso il bordo si consuma in brace; bordo a festoni
        b = new MeshBuilder();
        final float[] bone = {0.1f, 0.07f, 0.065f}, mem = {0.2f, 0.075f, 0.05f}, memL = {0.5f, 0.13f, 0.05f};
        float wx = 0.29f, wy = 0.12f, wz = 0f;
        FoeModels.tube(b, 0, 0, 0, wx, wy, wz, 0.028f, 0.02f, 8, FoeModels.flat(bone));
        float[][] tips = {{0.7f, 0.25f, -0.02f}, {0.8f, 0.03f, -0.07f}, {0.68f, -0.2f, -0.09f}, {0.4f, -0.29f, -0.08f}};
        for (float[] t : tips) FoeModels.tube(b, wx, wy, wz + 0.006f, t[0], t[1], t[2] + 0.006f, 0.015f, 0.006f, 6, FoeModels.flat(bone));
        FoeModels.quill(b, wx, wy, wz, 0.2f, 1f, 0.4f, 0.09f, 0.02f, bone, bone, CORE);
        float[][] pts = {{0.02f, -0.12f, -0.03f}, tips[3], tips[2], tips[1], tips[0]};
        int N = 9, R = 5;
        for (int k = 0; k < pts.length - 1; k++) {
            float[] p = pts[k], q = pts[k + 1];
            for (int i = 0; i < N; i++) for (int j = 0; j < R; j++) {
                float[][] v = new float[4][];
                float[] jit = new float[4];
                for (int c = 0; c < 4; c++) {
                    float u = (i + (c == 1 || c == 2 ? 1 : 0)) / (float) N, w = (j + (c >= 2 ? 1 : 0)) / (float) R;
                    float sag = (float) Math.sin(u * PI), rr = w * (1f - 0.2f * sag);
                    v[c] = new float[] {wx + (p[0] + (q[0] - p[0]) * u - wx) * rr, wy + (p[1] + (q[1] - p[1]) * u - wy) * rr, wz + (p[2] + (q[2] - p[2]) * u - wz) * rr - 0.05f * sag * w};
                    jit[c] = w;
                }
                int[] ord = {0, 1, 2, 0, 2, 3};
                for (int c : ord) {
                    float w = jit[c], n = nz(v[c][0] * 14f, v[c][1] * 14f, k * 3f, 11);
                    float[] o = new float[3];
                    FoeModels.mix(mem, memL, FoeModels.sm(w * 1.2f - 0.25f + 0.5f * (n - 0.5f)), o);
                    FoeModels.mix(o, HOT, FoeModels.sm((w - 0.86f + 0.4f * (n - 0.5f)) * 5f), o);      // l'orlo brucia
                    b.colorf(o[0], o[1], o[2]);
                    b.vert(v[c][0], v[c][1], v[c][2], 0, 0.25f, 0.97f, 0, 0);
                }
            }
        }
        batWing = fin(b, -1, 0.1f, 10f);
    }

    void drawBat(Gfx3D g, float[] m, Enemy3 e) {
        if (batBody == null) buildBat();
        System.arraycopy(m, 0, a, 0, 16);
        float beat = e.anim * 17f, flap = 0.75f * (float) Math.sin(beat);
        Mat4.translate(a, 0, 0.5f - 0.05f * (float) Math.sin(beat), 0);
        Mat4.rotateX(a, 0.12f);
        Mat4.scale(a, 1.12f, 1.12f, 1.12f);
        g.draw(batBody, a, 1, 1, 1, 1, 0);
        for (int sd = -1; sd <= 1; sd += 2) {
            System.arraycopy(a, 0, b2, 0, 16);
            Mat4.translate(b2, sd * 0.11f, 0.05f, -0.01f);
            if (sd < 0) Mat4.scale(b2, -1, 1, 1);
            Mat4.rotateZ(b2, flap);
            Mat4.rotateY(b2, 0.25f * (float) Math.cos(beat));                       // l'ala remigando si torce
            g.draw(batWing, b2, 1, 1, 1, 1, 0);
        }
    }

    // ================================================================== tizzone e bomba di lava
    private Mesh ember, emberEyes, bomb;

    void drawEmber(Gfx3D g, float[] m, Enemy3 e) {
        if (ember == null) {
            // un moncone di ramo carbonizzato: corteccia a scaglie quadrate (il carbone si spacca così), brace nelle spaccature
            MeshBuilder b = new MeshBuilder();
            int m0 = b.mark();
            FoeModels3.body(b, new float[][] {{0, 0.23f, -0.34f}, {0, 0.23f, -0.31f}, {0.02f, 0.25f, -0.12f}, {0, 0.24f, 0.08f}, {-0.01f, 0.23f, 0.28f}, {0, 0.23f, 0.31f}},
                    new float[] {0.02f, 0.18f, 0.215f, 0.21f, 0.18f, 0.02f}, new float[] {0.02f, 0.17f, 0.2f, 0.195f, 0.17f, 0.02f}, 36, 30, POS, 1f, 1f);
            b.rough(m0, 0.035f, 8f, 4, false);
            ember = crust(b, 7.5f);
            b = new MeshBuilder();
            for (int s = -1; s <= 1; s += 2) FoeModels.tube(b, s * 0.15f, 0.34f, -0.05f - s * 0.08f, s * 0.29f, 0.52f, -0.1f - s * 0.06f, 0.05f, 0.022f, 8, FoeModels.along(ROCK, HOT));   // rametti spezzati
            for (int s = -1; s <= 1; s += 2) {
                eye(b, s * 0.085f, 0.29f, 0.285f, 0.05f, s);
                FoeModels.tube(b, s * 0.02f, 0.335f, 0.335f, s * 0.15f, 0.39f, 0.3f, 0.024f, 0.016f, 6, FoeModels.flat(ROCK));
            }
            FoeModels.tube(b, new float[][] {{-0.09f, 0.17f, 0.29f}, {-0.03f, 0.15f, 0.315f}, {0.03f, 0.17f, 0.315f}, {0.09f, 0.15f, 0.29f}}, new float[] {0.012f, 0.02f, 0.02f, 0.012f}, 6, FoeModels.flat(HOT));   // ghigno a zig-zag
            emberEyes = fin(b, -1, 0.3f, 30f);
        }
        float air = Math.max(0f, e.y - e.baseY), gl = 1f + 0.12f * (float) Math.sin(e.anim * 9f) + 0.06f * (float) Math.sin(e.anim * 23f);
        System.arraycopy(m, 0, a, 0, 16);
        if (air > 0.05f) { Mat4.translate(a, 0, 0.23f, 0); Mat4.rotateX(a, 0.35f * (float) Math.sin(e.anim * 7f)); Mat4.translate(a, 0, -0.23f, 0); }
        Mat4.scale(a, 1.12f, 1.12f, 1.12f);
        g.draw(ember, a, 1, 1, 1, 1, HEAT * 1.15f * gl);
        g.draw(emberEyes, a, 1, 1, 1, 1, 0);
    }

    void drawBomb(Gfx3D g, float[] m, Enemy3 e) {
        if (e.mode == 0) return;
        if (bomb == null) {
            MeshBuilder b = new MeshBuilder();
            int m0 = b.mark();
            FoeModels.ballY(b, 0, 0, 0, 0.35f, 0.33f, 0.37f, 36, 24, POS, 1f, 1f);
            b.rough(m0, 0.09f, 5f, 8, false);
            bomb = crust(b, 5.5f);
        }
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.translate(a, 0, 0.36f, 0);
        Mat4.rotateX(a, e.anim * 3f);
        Mat4.rotateZ(a, e.anim * 1.7f);
        float f = 1f + 0.12f * (float) Math.sin(e.anim * 30f);
        g.draw(bomb, a, 1, 1, 1, 1, HEAT * 1.4f * f);
    }

    // ================================================================== salamandra di fuoco
    private Mesh salBody, salLeg, salCrest;

    private void buildSalamander() {
        final float[] black = {0.045f, 0.035f, 0.04f}, black2 = {0.15f, 0.105f, 0.1f}, belly = {0.75f, 0.2f, 0.05f};
        final float[] spot = {1.75f, 0.74f, 0.06f}, spot2 = {1.9f, 1.25f, 0.28f};
        FoeModels.Paint skin = new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) {
                float up = (float) Math.sin(an);
                FoeModels.mix(black, black2, FoeModels.sm(nz(x * 40f, y * 40f, z * 40f, 5) * 1.3f - 0.1f), o);           // pelle granulosa
                FoeModels.mix(o, belly, FoeModels.sm(-up * 2f - 0.5f), o);
                float n = nz(Math.abs(x) * 9f + 3f, y * 4f, z * 9f, 17);                                              // macchie simmetriche, che ardono dal centro
                float sp = FoeModels.sm((n - 0.55f) * 14f) * FoeModels.sm(up * 3f + 0.4f);
                FoeModels.mix(o, spot, sp, o);
                FoeModels.mix(o, spot2, FoeModels.sm((n - 0.66f) * 12f) * sp, o);
            }
        };
        MeshBuilder b = new MeshBuilder();
        int m0 = b.mark();
        // corpo largo e basso, fianchi che sporgono, testa alzata larga e piatta, coda che si assottiglia di lato
        FoeModels3.body(b, new float[][] {{0.03f, 0.13f, -1.12f}, {0.08f, 0.12f, -0.86f}, {0.03f, 0.14f, -0.52f}, {0, 0.19f, -0.2f}, {0, 0.215f, 0.08f}, {0, 0.22f, 0.32f}, {0, 0.245f, 0.46f}, {0, 0.275f, 0.6f}, {0, 0.265f, 0.74f}, {0, 0.25f, 0.8f}},
                new float[] {0.01f, 0.05f, 0.095f, 0.165f, 0.19f, 0.15f, 0.135f, 0.18f, 0.12f, 0.02f}, new float[] {0.01f, 0.06f, 0.095f, 0.13f, 0.14f, 0.115f, 0.095f, 0.098f, 0.06f, 0.015f}, 84, 30, skin, 2f, 2f);
        b.rough(m0, 0.008f, 30f, 9, false);
        for (int s = -1; s <= 1; s += 2) {
            FoeModels.ballZ(b, s * 0.115f, 0.35f, 0.56f, 0.062f, 0.055f, 0.07f, 14, 10, FoeModels.flat(black2), 1f, 1f);          // gobba dell'occhio
            eye(b, s * 0.135f, 0.365f, 0.605f, 0.044f, s);
            b.colorf(0.02f, 0.02f, 0.02f); b.ellipsoid(s * 0.045f, 0.292f, 0.785f, 0.012f, 0.01f, 0.01f, 6, 4);                    // narici
        }
        FoeModels.tube(b, new float[][] {{-0.155f, 0.25f, 0.62f}, {-0.09f, 0.232f, 0.765f}, {0, 0.228f, 0.8f}, {0.09f, 0.232f, 0.765f}, {0.155f, 0.25f, 0.62f}},
                new float[] {0.008f, 0.013f, 0.014f, 0.013f, 0.008f}, 6, FoeModels.flat(HOT));                                       // bocca: una fessura di fuoco
        salBody = fin(b, Img.FOE_FROG, 0.55f, 46f);
        // cresta di lame ardenti dalla nuca alla coda
        b = new MeshBuilder();
        for (int i = 0; i < 26; i++) {
            float u = i / 25f, z = 0.42f - 1.42f * u;
            float y = z > 0.3f ? 0.31f : z > -0.2f ? 0.31f + 0.035f * (1f - Math.abs(z - 0.08f) / 0.28f) : 0.30f - (-0.2f - z) * 0.17f;
            float x = z < -0.3f ? 0.06f * (float) Math.sin((-0.3f - z) * 3.6f) : 0f;
            float h = (0.10f + 0.10f * (float) Math.sin(PI * Math.min(1f, u * 1.3f))) * (i % 2 == 0 ? 1f : 0.7f);
            FoeModels.quill(b, x, y - 0.03f, z, 0, 1f, -0.65f, h, 0.026f, new float[] {0.55f, 0.08f, 0.02f}, HOT, CORE);
        }
        salCrest = fin(b, -1, 0f, 10f);
        // zampa: braccio in fuori, avambraccio giù, quattro dita con la punta che arde
        b = new MeshBuilder();
        FoeModels.tube(b, new float[][] {{0, 0, 0}, {0.11f, 0.015f, 0.02f}, {0.19f, -0.045f, 0.04f}, {0.22f, -0.165f, 0.06f}}, new float[] {0.058f, 0.047f, 0.04f, 0.034f}, 12, FoeModels.along(black2, black));
        b.colorf(spot[0], spot[1], spot[2]); b.ellipsoid(0.12f, 0.045f, 0.025f, 0.036f, 0.018f, 0.03f, 10, 6);
        for (int k = 0; k < 4; k++) {
            float an = -0.65f + k * 0.42f;
            FoeModels.tube(b, 0.22f, -0.165f, 0.06f, 0.22f + 0.09f * (float) Math.sin(an), -0.18f, 0.06f + 0.09f * (float) Math.cos(an), 0.017f, 0.01f, 6, FoeModels.along(black, HOT));
        }
        salLeg = fin(b, Img.FOE_FROG, 0.45f, 36f);
    }

    /** mode 0 cammina, 1 si gonfia e s'accende, 2 sputa fuoco (la fiammata è di particelle: Scene3D.foeFire). */
    void drawSalamander(Gfx3D g, float[] m, Enemy3 e) {
        if (salBody == null) buildSalamander();
        float an = e.anim, walk = e.mode == 0 ? an * 8f : 0f;
        System.arraycopy(m, 0, a, 0, 16);
        float sw = e.mode == 1 ? 1.06f + 0.07f * (float) Math.sin(an * 30f) : 1f;
        Mat4.scale(a, 1.08f * sw, 1.08f * sw, 1.04f);
        Mat4.rotateY(a, 0.13f * (float) Math.sin(walk));
        if (e.mode == 1) Mat4.rotateX(a, -0.1f);                                                     // alza il muso: sta per sputare
        float hot = e.mode == 1 ? 1.45f + 0.25f * (float) Math.sin(an * 26f) : e.mode == 2 ? 1.35f : 0.95f + 0.07f * (float) Math.sin(an * 4f);
        g.draw(salBody, a, hot, hot, hot, 1, 0);
        g.draw(salCrest, a, hot, hot, hot, 1, 0);
        float[][] hips = {{0.12f, 0.185f, 0.38f}, {0.12f, 0.185f, -0.2f}};
        for (int i = 0; i < 4; i++) {
            int s = i % 2 == 0 ? 1 : -1, k = i / 2;
            float ph = walk + (s > 0 ? 0 : PI) + k * PI;
            System.arraycopy(a, 0, b2, 0, 16);
            Mat4.translate(b2, s * hips[k][0], hips[k][1], hips[k][2]);
            if (s < 0) Mat4.scale(b2, -1, 1, 1);
            Mat4.rotateY(b2, (k == 0 ? -0.3f : 0.4f) + 0.45f * (float) Math.sin(ph));
            Mat4.rotateZ(b2, 0.15f * Math.max(0f, (float) Math.cos(ph)));
            g.draw(salLeg, b2, 1, 1, 1, 1, 0);
        }
    }
}
