package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * La volpe rossa antropomorfa (skin 2), realistica: ossatura sua (gambe lunghe da digitigrado, con il garretto alto e la zampa
 * lunga che appoggia sulle dita; busto snello col torace profondo; collo; testa a cuneo col muso lungo e stretto; orecchie grandi),
 * mosse dalle stesse animazioni del robot (HeroModel, con le misure di questa classe).
 *
 * Pelliccia a strati: ogni pezzo è la pelle (trama a fibre) più otto gusci, copie della pelle gonfiate lungo le normali con le
 * sezioni del pelo (cutout, tools/gen_fur.py). Il pelo è pettinato: i gusci scivolano lungo la superficie nel verso del pelo
 * (giù sul corpo e sulle zampe, indietro sulla testa, verso la punta sulla coda) e le punte piegano un po' giù; più scuro alla
 * radice, chiaro in punta. Lunghezza diversa per zona: lunga su coda, guance, gola e petto, corta su muso, zampe e orecchie,
 * niente su occhi e naso. Mantello della volpe rossa: fulvo con la sella più scura e un po' di brizzolato, gola, petto e
 * pancia bianchi, calze nere sfumate, retro delle orecchie nero, segno scuro dall'occhio al muso, punta della coda bianca.
 */
final class FoxModel {
    static final int SHELLS = 8;

    /** Misure dell'ossatura della volpe (nel sistema del robot: y in su, z in avanti, origine a terra sotto il bacino). */
    static final float HIP_Y = 0.5f, HIP_X = 0.085f, KNEE_Y = -0.17f, ANKLE_Y = -0.36f, LEG_LEN = 0.5f,
            SHOULDER_X = 0.15f, SHOULDER_Y = 0.9f, ELBOW_Y = -0.2f, TAIL_Y = 0.55f, TAIL_Z = -0.11f;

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

    /** Quanto pelo in un punto del pezzo (0 = niente, 1 = normale, di più = più lungo). */
    interface Amount {
        float at(float x, float y, float z);
    }

    static final float[] RUFOUS = rgb(196, 92, 34), RUFOUS_LT = rgb(222, 128, 58), SADDLE = rgb(138, 58, 24), WHITE = rgb(238, 233, 224),
            BLACK = rgb(34, 26, 22), DARK = rgb(80, 44, 26), EAR_IN = rgb(226, 214, 200);

    static float[] rgb(int r, int g, int b) {
        return new float[] {r / 255f, g / 255f, b / 255f};
    }

    /** Variazione del pelo da un punto all'altro (agouti): tra 0 e 1, a macchie piccole. */
    static float mottle(float x, float y, float z) {
        double v = Math.sin(x * 61.0 + y * 17.0) * Math.sin(y * 53.0 - z * 29.0) + 0.5 * Math.sin(z * 97.0 + x * 41.0 + y * 13.0);
        return (float) (0.5 + 0.33 * v);
    }

    private static void tint(float[] o, float k) {
        o[0] *= k; o[1] *= k; o[2] *= k;
    }

    /**
     * Pelle e gusci dal builder: len = lunghezza del pelo; (cx, cy, cz) = verso in cui è pettinato, nel sistema del pezzo;
     * amt = dove e quanto (null = ovunque uguale).
     */
    static Fur fur(MeshBuilder b, float len, float cx, float cy, float cz, Amount amt) {
        Mesh skin = b.build(Img.FUR_SKIN, false, true);
        skin.spec = 0.03f; skin.shine = 8f;
        float[] v = skin.v;
        int n = skin.count;
        float[] k = new float[n];
        for (int i = 0; i < n; i++) { int o = i * Mesh.STRIDE; k[i] = amt == null ? 1f : amt.at(v[o], v[o + 1], v[o + 2]); }
        float cl = (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
        cx /= cl; cy /= cl; cz /= cl;
        Mesh[] shells = new Mesh[SHELLS];
        for (int s = 0; s < SHELLS; s++) {
            float t = (s + 1f) / SHELLS, shade = 0.5f + 0.58f * t;     // radice in ombra, punte al sole
            float[] sv = new float[n * Mesh.STRIDE];
            int m = 0;
            for (int tri = 0; tri + 2 < n; tri += 3) {
                if (k[tri] < 0.05f && k[tri + 1] < 0.05f && k[tri + 2] < 0.05f) continue;    // niente pelo qui: il guscio non c'è
                for (int c = 0; c < 3; c++) {
                    int i = tri + c, o = i * Mesh.STRIDE, d = m * Mesh.STRIDE;
                    System.arraycopy(v, o, sv, d, Mesh.STRIDE);
                    float nx = v[o + 3], ny = v[o + 4], nz = v[o + 5];
                    float dot = cx * nx + cy * ny + cz * nz;
                    float tx = cx - nx * dot, ty = cy - ny * dot, tz = cz - nz * dot;   // verso del pelo, sulla superficie
                    float h = len * t * k[i], slide = h * 0.9f * t;
                    sv[d] += nx * h + tx * slide;
                    sv[d + 1] += ny * h + ty * slide - 0.25f * len * t * t * k[i];
                    sv[d + 2] += nz * h + tz * slide;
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

    // ------------------------------------------------------------------ pezzi

    /** Busto (nel sistema del busto): bacino, vita, torace profondo, spalle, collo. Fulvo, sella scura, gola/petto/pancia bianchi. */
    static Fur torso() {
        MeshBuilder b = new MeshBuilder();
        final float[] ys = {0.44f, 0.5f, 0.58f, 0.66f, 0.74f, 0.82f, 0.89f, 0.95f, 1.0f, 1.06f, 1.1f};
        final float[] rx = {0.105f, 0.13f, 0.12f, 0.122f, 0.138f, 0.145f, 0.135f, 0.105f, 0.08f, 0.068f, 0.062f};
        final float[] rz = {0.095f, 0.11f, 0.1f, 0.11f, 0.13f, 0.14f, 0.125f, 0.095f, 0.075f, 0.066f, 0.06f};
        final float[] zc = {-0.01f, -0.015f, 0f, 0.01f, 0.02f, 0.025f, 0.02f, 0.02f, 0.03f, 0.045f, 0.055f};
        float[][] c = new float[ys.length][];
        for (int i = 0; i < ys.length; i++) c[i] = new float[] {0, ys[i], zc[i]};
        FoeModels.loft(b, c, rx, rz, 0, 0, 1, 32, 1f, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                int i = 0;
                while (i < ys.length - 2 && y > ys[i + 1]) i++;
                float f = Math.max(0f, Math.min(1f, (y - ys[i]) / (ys[i + 1] - ys[i])));
                float zcc = zc[i] + (zc[i + 1] - zc[i]) * f, rzz = rz[i] + (rz[i + 1] - rz[i]) * f, rxx = rx[i] + (rx[i + 1] - rx[i]) * f;
                float fz = (z - zcc) / rzz, fx = x / rxx;                     // -1..1 dietro/davanti, sinistra/destra
                // bianco davanti: largo su gola e petto, si stringe sulla pancia
                float wid = y > 0.8f ? 0.62f : 0.38f + (y - 0.5f) * 0.6f;
                float white = FoeModels.sm((fz - 0.35f) / 0.35f) * (1f - FoeModels.sm((Math.abs(fx) - wid) / 0.2f));
                float saddle = FoeModels.sm((-fz - 0.15f) / 0.5f) * FoeModels.sm((y - 0.55f) / 0.15f);
                FoeModels.mix(RUFOUS_LT, RUFOUS, 0.5f + 0.5f * Math.min(1f, Math.abs(fx)), o);
                FoeModels.mix(o.clone(), SADDLE, saddle * 0.85f, o);
                FoeModels.mix(o.clone(), WHITE, white, o);
                tint(o, 0.9f + 0.2f * mottle(x, y, z));
            }
        }, 14f, 12f);
        return fur(b, 0.032f, 0, -1, -0.45f, new Amount() {
            @Override public float at(float x, float y, float z) {
                if (y > 0.82f && z > 0.03f) return 1.7f;                      // gorgiera di pelo su gola e petto
                if (y > 0.98f) return 1.4f;                                    // collo folto
                return 1f;
            }
        });
    }

    private static final float HY = 1.17f, K = 1.38f;      // centro e scala della testa

    /** Testa a cuneo: cranio, guance larghe con la gorgiera, muso lungo e stretto; orecchie grandi a punta. */
    static Fur head() {
        MeshBuilder b = new MeshBuilder();
        // cranio tondo con la fronte che scende di colpo agli occhi ("stop"), poi il muso lungo e stretto
        final float[] zs = {-0.1f, -0.075f, -0.035f, 0.005f, 0.045f, 0.08f, 0.115f, 0.155f, 0.19f, 0.215f, 0.228f};
        final float[] yy = {0.012f, 0.018f, 0.02f, 0.012f, -0.002f, -0.022f, -0.04f, -0.048f, -0.054f, -0.058f, -0.059f};
        final float[] rx = {0.035f, 0.075f, 0.092f, 0.098f, 0.09f, 0.06f, 0.04f, 0.03f, 0.021f, 0.011f, 0.003f};
        final float[] ry = {0.042f, 0.082f, 0.094f, 0.092f, 0.078f, 0.052f, 0.038f, 0.03f, 0.022f, 0.012f, 0.003f};
        for (int i = 0; i < zs.length; i++) { zs[i] *= K; yy[i] = HY + yy[i] * K; rx[i] *= K; ry[i] *= K; }
        float[][] c = new float[zs.length][];
        for (int i = 0; i < zs.length; i++) c[i] = new float[] {0, yy[i], zs[i]};
        FoeModels.loft(b, c, rx, ry, 0, 1, 0, 28, 0.82f, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                int i = 0;
                while (i < zs.length - 2 && z > zs[i + 1]) i++;
                float f = Math.max(0f, Math.min(1f, (z - zs[i]) / (zs[i + 1] - zs[i])));
                float cy = yy[i] + (yy[i + 1] - yy[i]) * f, ryy = ry[i] + (ry[i + 1] - ry[i]) * f;
                float fy = (y - cy) / Math.max(0.004f, ryy);                    // -1 sotto, +1 sopra
                float under = (1f - FoeModels.sm((fy + 0.15f) / 0.35f)) * FoeModels.sm((z + 0.01f) / 0.05f);   // guance, mascella e gola bianche, solo davanti
                float cheek = z < 0.12f * K ? 1f : 1f - FoeModels.sm((z - 0.12f * K) / 0.06f);
                FoeModels.mix(RUFOUS_LT, RUFOUS, FoeModels.sm((fy - 0.2f) / 0.6f), o);           // fronte un po' più scura
                FoeModels.mix(o.clone(), WHITE, under * cheek, o);
                // segno scuro dall'angolo dell'occhio verso il muso, sui lati
                float tear = Math.max(0f, 1f - (float) Math.hypot((z - 0.11f * K) / 0.06f, (fy + 0.05f) / 0.35f)) * FoeModels.sm((Math.abs(x) - 0.02f) / 0.02f);
                FoeModels.mix(o.clone(), DARK, tear * 0.75f, o);
                if (z > 0.18f * K) FoeModels.mix(o.clone(), BLACK, FoeModels.sm((z - 0.19f * K) / 0.035f), o);   // naso e labbra scuri
                tint(o, 0.92f + 0.16f * mottle(x, y, z));
            }
        }, 9f, 9f);
        // orecchie: grandi triangoli, retro nero, dentro pelo chiaro, bordo fulvo alla base
        for (int sd = -1; sd <= 1; sd += 2) {
            float[][] ec = new float[6][];
            float[] er = new float[6], et = new float[6];
            for (int i = 0; i < 6; i++) {
                float u = i / 5f;
                ec[i] = new float[] {sd * (0.05f + 0.032f * u) * K, HY + (0.06f + 0.12f * u) * K, (-0.035f - 0.02f * u) * K};
                er[i] = (0.042f * (1f - u) + 0.003f) * K;
                et[i] = (0.013f * (1f - u) + 0.002f) * K;
            }
            FoeModels.loft(b, ec, er, et, 0, 0, 1, 14, 1f, new FoeModels.Paint() {
                @Override void col(float t, float a, float x, float y, float z, float[] o) {
                    boolean front = Math.sin(a) > 0.1;
                    if (front) FoeModels.mix(EAR_IN, BLACK, FoeModels.sm((t - 0.75f) / 0.2f) * 0.6f, o);
                    else FoeModels.mix(RUFOUS, BLACK, FoeModels.sm((t - 0.15f) / 0.2f), o);
                }
            }, 2f, 3f);
        }
        return fur(b, 0.02f, 0, -0.35f, -1f, new Amount() {
            @Override public float at(float x, float y, float z) {
                float ex = 0.064f * K, ey = HY + 0.004f * K;
                float eye = Math.min((float) Math.hypot((x - ex) / 0.034f, (y - ey) / 0.024f), (float) Math.hypot((x + ex) / 0.034f, (y - ey) / 0.024f));
                float k = z > 0.04f * K ? FoeModels.sm(eye - 1f) : 1f;
                if (z > 0.13f * K) k *= 0.45f * (1f - FoeModels.sm((z - 0.19f * K) / 0.03f));  // muso a pelo corto, naso nudo
                if (y > HY + 0.06f * K) k *= 0.6f;                                             // orecchie a pelo corto
                if (z < 0.07f * K && z > -0.06f * K && y < HY - 0.01f && Math.abs(x) > 0.055f * K) k *= 2.4f;  // gorgiera delle guance
                return k;
            }
        });
    }

    /** Occhi ambra a mandorla con pupilla a fessura e contorno nero, naso nero lucido: senza pelo. */
    static Mesh face() {
        MeshBuilder b = new MeshBuilder();
        for (int sd = -1; sd <= 1; sd += 2) {                 // sul fianco della fronte, poco sopra lo "stop", un po' girati di lato
            float ex = sd * 0.064f * K, ey = HY + 0.004f * K, ez = 0.064f * K;         // mezzo affondati nella superficie della testa
            b.colorf(0.05f, 0.035f, 0.03f);
            b.ellipsoid(ex, ey, ez, 0.024f * K, 0.014f * K, 0.017f * K, 12, 8);              // contorno scuro
            b.colorf(0.86f, 0.52f, 0.1f);
            b.ellipsoid(ex + sd * 0.002f, ey + 0.001f, ez + 0.006f * K, 0.018f * K, 0.011f * K, 0.015f * K, 12, 8);    // iride ambra
            b.colorf(0.02f, 0.015f, 0.01f);
            b.ellipsoid(ex + sd * 0.003f, ey + 0.001f, ez + 0.019f * K, 0.0035f * K, 0.0095f * K, 0.004f * K, 6, 5);  // pupilla a fessura
            b.colorf(1f, 1f, 1f);
            b.ellipsoid(ex - sd * 0.002f, ey + 0.006f, ez + 0.021f * K, 0.003f * K, 0.0026f * K, 0.0017f * K, 5, 4);  // luce
        }
        b.colorf(0.06f, 0.05f, 0.05f);
        b.ellipsoid(0, HY - 0.052f * K, 0.224f * K, 0.015f * K, 0.011f * K, 0.012f * K, 10, 7);                    // naso
        Mesh m = b.build(-1, false, true);
        m.spec = 1f; m.shine = 90f;
        return m;
    }

    /** Braccio snello (origine alla spalla): omero [0]; avambraccio con la calza nera e mano a quattro dita [1], piegato al gomito. */
    static Fur[] arm() {
        MeshBuilder a = new MeshBuilder(), f = new MeshBuilder();
        FoeModels.loft(a, new float[][] {{0, 0.035f, 0}, {0, -0.02f, 0.005f}, {0, -0.11f, 0}, {0, -0.205f, -0.005f}},
                new float[] {0.05f, 0.052f, 0.042f, 0.036f}, new float[] {0.05f, 0.055f, 0.044f, 0.036f}, 0, 0, 1, 14, 1f, new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) {
                        FoeModels.mix(RUFOUS, RUFOUS_LT, z > 0 ? 0.4f : 0f, o);
                        tint(o, 0.9f + 0.2f * mottle(x, y, z));
                    }
                }, 5f, 8f);
        FoeModels.loft(f, new float[][] {{0, -0.19f, -0.005f}, {0, -0.25f, 0}, {0, -0.31f, 0.003f}, {0, -0.355f, 0.005f}},
                new float[] {0.036f, 0.033f, 0.028f, 0.026f}, new float[] {0.036f, 0.034f, 0.029f, 0.026f}, 0, 0, 1, 12, 1f, new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) { FoeModels.mix(RUFOUS, BLACK, FoeModels.sm((-y - 0.22f) / 0.06f), o); }
                }, 5f, 8f);
        FoeModels.ballY(f, 0, -0.375f, 0.006f, 0.032f, 0.03f, 0.026f, 12, 8, FoeModels.flat(BLACK), 2f, 2f);
        for (int k = 0; k < 4; k++) {
            float xx = (k - 1.5f) * 0.016f;
            FoeModels.tube(f, xx, -0.392f, 0.014f, xx * 1.15f, -0.425f, 0.02f, 0.009f, 0.007f, 6, FoeModels.flat(BLACK));
        }
        return new Fur[] {fur(a, 0.022f, 0, -1, 0, null), fur(f, 0.014f, 0, -1, 0.2f, null)};
    }

    /**
     * Gamba da digitigrado (origine all'anca): coscia muscolosa [0]; stinco che sale al garretto [1]; zampa lunga che scende in
     * avanti fino alle dita [2]. Ginocchio a KNEE_Y, garretto a ANKLE_Y, pianta a -LEG_LEN.
     */
    static Fur[] leg() {
        MeshBuilder t = new MeshBuilder(), s = new MeshBuilder(), p = new MeshBuilder();
        FoeModels.loft(t, new float[][] {{0, 0.06f, -0.01f}, {0, -0.01f, 0.0f}, {0, -0.08f, 0.012f}, {0, -0.14f, 0.012f}, {0, -0.18f, 0.0f}},
                new float[] {0.075f, 0.085f, 0.075f, 0.058f, 0.045f}, new float[] {0.08f, 0.095f, 0.085f, 0.062f, 0.045f}, 0, 0, 1, 14, 1f, new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) {
                        FoeModels.mix(RUFOUS, SADDLE, FoeModels.sm((-z - 0.01f) / 0.05f) * 0.5f, o);
                        tint(o, 0.9f + 0.2f * mottle(x, y, z));
                    }
                }, 5f, 7f);
        FoeModels.loft(s, new float[][] {{0, -0.16f, 0f}, {0, -0.22f, -0.012f}, {0, -0.29f, -0.024f}, {0, -0.36f, -0.03f}},
                new float[] {0.045f, 0.036f, 0.03f, 0.028f}, new float[] {0.045f, 0.036f, 0.03f, 0.03f}, 0, 0, 1, 12, 1f, new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) { FoeModels.mix(RUFOUS, BLACK, FoeModels.sm((-y - 0.2f) / 0.07f), o); }
                }, 5f, 8f);
        FoeModels.loft(p, new float[][] {{0, -0.35f, -0.03f}, {0, -0.39f, -0.012f}, {0, -0.44f, 0.022f}, {0, -0.475f, 0.06f}},
                new float[] {0.028f, 0.026f, 0.025f, 0.026f}, new float[] {0.03f, 0.026f, 0.024f, 0.022f}, 0, 0, 1, 12, 1f, FoeModels.flat(BLACK), 4f, 6f);
        FoeModels.ballZ(p, 0, -0.48f, 0.09f, 0.034f, 0.021f, 0.048f, 12, 8, FoeModels.flat(BLACK), 2f, 2f);   // le dita
        return new Fur[] {fur(t, 0.03f, 0, -1, -0.3f, null), fur(s, 0.016f, 0, -1, 0, null), fur(p, 0.012f, 0, -0.6f, 1f, null)};
    }

    /** Coda lunga e folta (origine all'attacco): portata bassa, quasi orizzontale, brizzolata sopra, punta bianca. */
    static Fur tail() {
        MeshBuilder b = new MeshBuilder();
        float[][] c = {{0, 0, 0}, {0, -0.035f, -0.1f}, {0, -0.07f, -0.22f}, {0, -0.085f, -0.36f}, {0, -0.075f, -0.5f}, {0, -0.04f, -0.62f}, {0, -0.01f, -0.7f}, {0, 0.005f, -0.745f}};
        float[] r = {0.035f, 0.075f, 0.105f, 0.12f, 0.118f, 0.098f, 0.058f, 0.008f};
        FoeModels.loft(b, c, r, r, 1, 0, 0, 18, 1f, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                float top = (float) Math.max(0, Math.sin(a));
                FoeModels.mix(RUFOUS, SADDLE, 0.25f + 0.4f * top, o);
                float grizzle = FoeModels.sm((t - 0.3f) / 0.2f) * (1f - FoeModels.sm((t - 0.78f) / 0.06f));       // peli dalla punta nera
                tint(o, 1f - 0.35f * grizzle * mottle(x * 2, y * 2, z * 2));
                FoeModels.mix(o.clone(), WHITE, FoeModels.sm((t - 0.8f) / 0.08f), o);
            }
        }, 9f, 7f);
        return fur(b, 0.09f, 0, -0.15f, -1f, null);
    }

    private FoxModel() {}
}
