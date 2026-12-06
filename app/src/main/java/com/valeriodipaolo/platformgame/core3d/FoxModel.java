package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * La volpe antropomorfa (skin 2): stessa ossatura e stesse animazioni del robot (HeroModel), pezzi suoi. Pelliccia a strati: ogni
 * pezzo è la pelle (trama a fibre) più sei gusci, copie della pelle gonfiate lungo le normali con le sezioni del pelo (cutout,
 * tools/gen_fur.py), più scuri alla radice e più chiari in punta, con le punte un po' piegate verso il basso. Il contorno così
 * diventa sfrangiato e morbido. Il pelo è più lungo sulla coda, sul collare e sulle guance, corto su muso, zampe e orecchie,
 * assente su occhi, naso e polpastrelli (pezzi lucidi a parte).
 */
final class FoxModel {
    static final int SHELLS = 6;

    /** Pezzo con pelliccia: pelle e gusci, da disegnare con la stessa matrice. */
    static final class Fur {
        final Mesh skin;
        final Mesh[] shells;

        Fur(Mesh skin, Mesh[] shells) {
            this.skin = skin;
            this.shells = shells;
        }

        void draw(Gfx3D g, float[] m, float fl, float flash) {
            g.draw(skin, m, fl, fl, fl, 1, flash);
            for (Mesh s : shells) g.draw(s, m, fl, fl, fl, 1, flash);
        }
    }

    /** Quanto pelo in un punto del pezzo (0 = niente, 1 = pieno): per tenere scoperti occhi e naso. */
    interface Amount {
        float at(float x, float y, float z);
    }

    private static final Amount FULL = new Amount() {
        @Override public float at(float x, float y, float z) { return 1f; }
    };

    static final float[] ORANGE = rgb(214, 106, 36), ORANGE_DK = rgb(160, 66, 22), CREAM = rgb(248, 238, 222), BLACK = rgb(46, 34, 28),
            EAR_IN = rgb(236, 206, 188);

    static float[] rgb(int r, int g, int b) {
        return new float[] {r / 255f, g / 255f, b / 255f};
    }

    /** Pelle e gusci dal builder: len = lunghezza del pelo, amt = dove crescere (null = ovunque). */
    static Fur fur(MeshBuilder b, float len, Amount amt) {
        if (amt == null) amt = FULL;
        Mesh skin = b.build(Img.FUR_SKIN, false, true);
        skin.spec = 0.04f; skin.shine = 10f;
        float[] v = skin.v;
        int n = skin.count;
        float[] k = new float[n];
        for (int i = 0; i < n; i++) { int o = i * Mesh.STRIDE; k[i] = amt.at(v[o], v[o + 1], v[o + 2]); }
        Mesh[] shells = new Mesh[SHELLS];
        for (int s = 0; s < SHELLS; s++) {
            float t = (s + 1f) / SHELLS, shade = 0.62f + 0.5f * t;     // radice in ombra, punte al sole
            float[] sv = new float[n * Mesh.STRIDE];
            int m = 0;
            for (int tri = 0; tri + 2 < n; tri += 3) {
                if (k[tri] < 0.05f && k[tri + 1] < 0.05f && k[tri + 2] < 0.05f) continue;    // niente pelo qui: il guscio non c'è
                for (int c = 0; c < 3; c++) {
                    int i = tri + c, o = i * Mesh.STRIDE, d = m * Mesh.STRIDE;
                    System.arraycopy(v, o, sv, d, Mesh.STRIDE);
                    float h = len * t * k[i];
                    sv[d] += v[o + 3] * h;
                    sv[d + 1] += v[o + 4] * h - 0.35f * len * t * t * k[i];    // le punte piegano un po' giù, come il pelo vero
                    sv[d + 2] += v[o + 5] * h;
                    sv[d + 8] *= shade; sv[d + 9] *= shade; sv[d + 10] *= shade;
                    m++;
                }
            }
            Mesh sh = new Mesh(java.util.Arrays.copyOf(sv, m * Mesh.STRIDE), m, Img.FUR_S0 + s, false, true);
            sh.cutout = true;
            sh.castShadow = false;
            sh.spec = 0.02f; sh.shine = 8f;
            shells[s] = sh;
        }
        return new Fur(skin, shells);
    }

    // ------------------------------------------------------------------ pezzi (nelle stesse coordinate dei pezzi del robot)

    /** Busto: torace arancio con petto e pancia crema, schiena più scura; collare di pelo folto attorno al collo. */
    static Fur torso() {
        MeshBuilder b = new MeshBuilder();
        float[] ys = {0.31f, 0.36f, 0.44f, 0.52f, 0.61f, 0.70f, 0.78f, 0.85f, 0.92f};
        float[] rx = {0.15f, 0.185f, 0.195f, 0.185f, 0.19f, 0.2f, 0.195f, 0.15f, 0.085f};
        float[] rz = {0.14f, 0.165f, 0.17f, 0.16f, 0.165f, 0.17f, 0.16f, 0.12f, 0.075f};
        float[][] c = new float[ys.length][];
        for (int i = 0; i < ys.length; i++) c[i] = new float[] {0, ys[i], 0};
        FoeModels.loft(b, c, rx, rz, 0, 0, 1, 28, 1f, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                float front = FoeModels.sm((z - 0.02f) / 0.08f) * (1f - FoeModels.sm((Math.abs(x) - 0.08f) / 0.06f));
                float back = FoeModels.sm((-z - 0.04f) / 0.1f);
                FoeModels.mix(ORANGE, ORANGE_DK, back * 0.8f, o);
                FoeModels.mix(o.clone(), CREAM, front, o);
            }
        }, 9f, 7f);
        // collare: pelo folto attorno al collo, crema davanti
        float[][] cc = {{0, 0.82f, 0.01f}, {0, 0.86f, 0.015f}, {0, 0.91f, 0.015f}, {0, 0.96f, 0.01f}};
        FoeModels.loft(b, cc, new float[] {0.15f, 0.185f, 0.17f, 0.11f}, new float[] {0.13f, 0.165f, 0.15f, 0.1f}, 0, 0, 1, 20, 1f, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                FoeModels.mix(ORANGE, CREAM, FoeModels.sm((z + 0.02f) / 0.1f), o);
            }
        }, 7f, 6f);
        return fur(b, 0.04f, null);
    }

    /** Testa: cranio arancio con guance crema e ciuffi laterali, muso allungato crema sotto e arancio sopra, orecchie a punta. */
    static Fur head() {
        MeshBuilder b = new MeshBuilder();
        final float hy = 1.07f;
        FoeModels.ballY(b, 0, hy, 0.01f, 0.185f, 0.165f, 0.175f, 28, 16, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                float cheek = (1f - FoeModels.sm((y - (hy - 0.03f)) / 0.06f)) * FoeModels.sm((z + 0.02f) / 0.1f);
                float top = FoeModels.sm((y - hy - 0.08f) / 0.08f);
                FoeModels.mix(ORANGE, ORANGE_DK, top * 0.6f, o);
                FoeModels.mix(o.clone(), CREAM, cheek, o);
                // mascherina chiara sopra gli occhi
                float brow = Math.max(0f, 1f - (float) Math.hypot((Math.abs(x) - 0.07f) / 0.05f, (y - hy - 0.07f) / 0.025f)) * FoeModels.sm(z / 0.1f);
                FoeModels.mix(o.clone(), CREAM, brow * 0.7f, o);
            }
        }, 7f, 4f);
        // ciuffi delle guance: piccoli coni che sporgono di lato e in giù
        for (int sd = -1; sd <= 1; sd += 2) {
            FoeModels.loft(b, new float[][] {{sd * 0.13f, hy - 0.05f, 0.05f}, {sd * 0.18f, hy - 0.075f, 0.04f}, {sd * 0.215f, hy - 0.1f, 0.025f}},
                    new float[] {0.05f, 0.032f, 0.005f}, new float[] {0.045f, 0.028f, 0.005f}, 0, 1, 0, 12, 1f, FoeModels.flat(CREAM), 2f, 3f);
        }
        // muso
        float[][] mc = {{0, hy - 0.035f, 0.09f}, {0, hy - 0.045f, 0.18f}, {0, hy - 0.06f, 0.26f}, {0, hy - 0.07f, 0.315f}, {0, hy - 0.072f, 0.335f}};
        FoeModels.loft(b, mc, new float[] {0.105f, 0.08f, 0.055f, 0.033f, 0.012f}, new float[] {0.09f, 0.065f, 0.045f, 0.028f, 0.01f}, 0, 1, 0, 18, 1f,
                new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) {
                        float under = 1f - FoeModels.sm((y - (hy - 0.06f + 0.03f * (1f - t))) / 0.02f);
                        FoeModels.mix(ORANGE, CREAM, Math.max(under, 0.3f * (1f - t)), o);
                        if (z > 0.3f) FoeModels.mix(o.clone(), BLACK, FoeModels.sm((z - 0.3f) / 0.02f), o);
                    }
                }, 4f, 6f);
        // orecchie: triangoli alti, arancio fuori, interno chiaro, punta nera
        for (int sd = -1; sd <= 1; sd += 2) {
            float[][] ec = {{sd * 0.1f, hy + 0.1f, -0.01f}, {sd * 0.12f, hy + 0.17f, -0.015f}, {sd * 0.14f, hy + 0.24f, -0.02f}, {sd * 0.155f, hy + 0.3f, -0.025f}, {sd * 0.165f, hy + 0.33f, -0.027f}};
            final int fs = sd;
            FoeModels.loft(b, ec, new float[] {0.075f, 0.062f, 0.042f, 0.018f, 0.003f}, new float[] {0.035f, 0.03f, 0.022f, 0.012f, 0.003f}, 0, 0, 1, 14, 1f,
                    new FoeModels.Paint() {
                        @Override void col(float t, float a, float x, float y, float z, float[] o) {
                            boolean inner = Math.sin(a) > 0.2;                     // la faccia che guarda avanti
                            float[] base = inner ? EAR_IN : ORANGE;
                            FoeModels.mix(base, BLACK, FoeModels.sm((t - 0.42f) / 0.2f), o);
                        }
                    }, 2f, 3f);
        }
        return fur(b, 0.022f, new Amount() {
            @Override public float at(float x, float y, float z) {
                // niente pelo davanti agli occhi e sulla punta del muso; corto sul muso, più lungo su guance e nuca
                float eye = Math.min((float) Math.hypot((x - 0.075f) / 0.05f, (y - 1.105f) / 0.045f), (float) Math.hypot((x + 0.075f) / 0.05f, (y - 1.105f) / 0.045f));
                float k = z > 0.1f ? FoeModels.sm(eye - 1f) : 1f;
                if (z > 0.2f) k *= 0.5f * (1f - FoeModels.sm((z - 0.28f) / 0.04f));
                if (Math.abs(x) > 0.13f && y < 1.05f) k *= 1.6f;
                return Math.min(1.6f, k);
            }
        });
    }

    /** Occhi ambra con pupilla e luce, naso nero lucido: senza pelo. */
    static Mesh face() {
        MeshBuilder b = new MeshBuilder();
        final float hy = 1.07f;
        for (int sd = -1; sd <= 1; sd += 2) {
            b.colorf(0.96f, 0.62f, 0.12f);
            b.ellipsoid(sd * 0.072f, hy + 0.035f, 0.163f, 0.036f, 0.04f, 0.026f, 12, 8);
            b.colorf(0.05f, 0.03f, 0.02f);
            b.ellipsoid(sd * 0.074f, hy + 0.035f, 0.185f, 0.012f, 0.03f, 0.008f, 8, 6);       // pupilla a fessura
            b.colorf(1f, 1f, 1f);
            b.ellipsoid(sd * 0.064f, hy + 0.05f, 0.19f, 0.007f, 0.007f, 0.004f, 6, 4);        // luce
        }
        b.colorf(0.08f, 0.06f, 0.06f);
        b.ellipsoid(0, hy - 0.058f, 0.335f, 0.03f, 0.022f, 0.022f, 10, 7);                     // naso
        Mesh m = b.build(-1, false, true);
        m.spec = 1f; m.shine = 80f;
        return m;
    }

    /** Braccio (origine alla spalla): omero arancio [0]; avambraccio e mano nere [1], piegati al gomito (ELBOW_Y = -0.205). */
    static Fur[] arm() {
        MeshBuilder a = new MeshBuilder(), f = new MeshBuilder();
        FoeModels.loft(a, new float[][] {{0, 0.04f, 0}, {0, -0.02f, 0}, {0, -0.12f, 0}, {0, -0.21f, 0}},
                new float[] {0.06f, 0.07f, 0.06f, 0.052f}, new float[] {0.06f, 0.07f, 0.06f, 0.052f}, 0, 0, 1, 14, 1f, new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) { FoeModels.mix(ORANGE, ORANGE_DK, FoeModels.sm((y + 0.12f) / -0.09f) * 0.5f, o); }
                }, 3f, 5f);
        FoeModels.loft(f, new float[][] {{0, -0.19f, 0}, {0, -0.25f, 0}, {0, -0.31f, 0}, {0, -0.34f, 0}},
                new float[] {0.052f, 0.048f, 0.042f, 0.04f}, new float[] {0.052f, 0.048f, 0.042f, 0.04f}, 0, 0, 1, 12, 1f, FoeModels.flat(BLACK), 3f, 5f);
        FoeModels.ballY(f, 0, -0.365f, 0.005f, 0.052f, 0.048f, 0.042f, 12, 8, FoeModels.flat(BLACK), 2f, 2f);
        for (int k = -1; k <= 1; k++)
            FoeModels.tube(f, k * 0.024f, -0.385f, 0.012f, k * 0.027f, -0.42f, 0.02f, 0.015f, 0.012f, 6, FoeModels.flat(BLACK));
        return new Fur[] {fur(a, 0.028f, null), fur(f, 0.018f, null)};
    }

    /** Gamba (origine all'anca): coscia arancio folta [0]; stinco nero [1] e zampa [2], piegati a ginocchio (-0.12) e caviglia (-0.29). */
    static Fur[] leg() {
        MeshBuilder t = new MeshBuilder(), s = new MeshBuilder(), p = new MeshBuilder();
        FoeModels.loft(t, new float[][] {{0, 0.05f, 0}, {0, -0.02f, 0.005f}, {0, -0.09f, 0.01f}, {0, -0.13f, 0.005f}},
                new float[] {0.08f, 0.09f, 0.078f, 0.062f}, new float[] {0.08f, 0.09f, 0.078f, 0.062f}, 0, 0, 1, 14, 1f, FoeModels.flat(ORANGE), 3f, 4f);
        FoeModels.loft(s, new float[][] {{0, -0.12f, 0}, {0, -0.18f, 0}, {0, -0.25f, 0}, {0, -0.3f, 0}},
                new float[] {0.06f, 0.052f, 0.045f, 0.042f}, new float[] {0.06f, 0.052f, 0.045f, 0.042f}, 0, 0, 1, 12, 1f, new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) { FoeModels.mix(ORANGE_DK, BLACK, FoeModels.sm((-y - 0.12f) / 0.06f), o); }
                }, 3f, 5f);
        FoeModels.ballZ(p, 0, -0.325f, 0.045f, 0.06f, 0.045f, 0.11f, 12, 8, FoeModels.flat(BLACK), 2f, 2f);
        return new Fur[] {fur(t, 0.034f, null), fur(s, 0.02f, null), fur(p, 0.016f, null)};
    }

    /** Coda folta (origine all'attacco sul sedere): grossa, curva in su, punta crema. */
    static Fur tail() {
        MeshBuilder b = new MeshBuilder();
        float[][] c = {{0, 0, 0}, {0, -0.04f, -0.13f}, {0, -0.02f, -0.27f}, {0, 0.06f, -0.4f}, {0, 0.18f, -0.49f}, {0, 0.32f, -0.53f}, {0, 0.44f, -0.5f}, {0, 0.5f, -0.45f}};
        FoeModels.loft(b, c, new float[] {0.045f, 0.085f, 0.12f, 0.14f, 0.135f, 0.11f, 0.065f, 0.006f},
                new float[] {0.045f, 0.085f, 0.12f, 0.14f, 0.135f, 0.11f, 0.065f, 0.006f}, 1, 0, 0, 18, 1f, new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) {
                        FoeModels.mix(ORANGE, ORANGE_DK, 0.35f * (float) Math.max(0, Math.sin(a)), o);
                        FoeModels.mix(o.clone(), CREAM, FoeModels.sm((t - 0.72f) / 0.12f), o);
                    }
                }, 6f, 5f);
        return fur(b, 0.06f, null);
    }

    private FoxModel() {}
}
