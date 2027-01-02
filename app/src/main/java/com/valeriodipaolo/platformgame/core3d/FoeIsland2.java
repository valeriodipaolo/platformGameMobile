package com.valeriodipaolo.platformgame.core3d;

/**
 * Modelli rifatti di cinque nemici dell'isola, del deserto, della fabbrica e della miniera: totem tiki intagliato, robottino industriale,
 * pipistrello con le ali a dita, stalattite di roccia, piranha dal vero. Stesse parti e stessi punti d'attacco dei modelli di prima, così
 * le animazioni di FoeIsland restano quelle.
 */
final class FoeIsland2 {
    private FoeIsland2() {}

    private static final float PI = (float) Math.PI;

    private static Mesh done(MeshBuilder b, float spec, float shine) {
        Mesh m = b.build(-1, false, true);
        m.spec = spec; m.shine = -shine;                               // negativa: luce di contorno, come il protagonista
        return m;
    }
    static Mesh done(MeshBuilder b, int tex, float spec, float shine) { Mesh m = b.build(tex, false, true); m.spec = spec; m.shine = -shine; return m; }

    private static float hash(float x, float y, float z) {
        float h = (float) Math.sin(x * 127.1f + y * 311.7f + z * 74.7f) * 43758.5f;
        return h - (float) Math.floor(h);
    }

    // ------------------------------------------------------------------ totem tiki

    /** Venatura del legno: fasce che seguono il tronco, più scure nei solchi dell'intaglio. */
    private static FoeModels.Paint woodGrain(final float[] lt, final float[] dk) {
        return new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                float g = 0.5f + 0.5f * (float) Math.sin(a * 9f + (float) Math.sin(y * 7f + a * 2f) * 1.6f);
                float k = 0.55f + 0.35f * g + 0.1f * hash(a * 3f, y * 20f, 0);
                FoeModels.mix(dk, lt, k, o);
                float w = 0.72f + 0.28f * FoeModels.sm(y / 0.5f), cr = MeshBuilder.noise3(x * 9f, y * 1.3f, z * 9f, 5);      // umido e scuro al piede, spaccature del legno secco
                if (cr > 0.66f) w *= 0.62f;
                for (int i = 0; i < 3; i++) o[i] *= w;
            }
        };
    }

    /** Tronco intagliato: base, due facce sovrapposte (sopra quella grande e arrabbiata), sopracciglia sporgenti, ciuffo di fronde. */
    static Mesh[] tiki() {
        final float[] wood = FoeModels.rgb(156, 104, 60), woodD = FoeModels.rgb(84, 50, 26), woodL = FoeModels.rgb(196, 146, 92);
        MeshBuilder b = new MeshBuilder();
        // tronco: un po' irregolare, più largo alla base, con due anelli incisi tra le facce
        float[] ys = {0f, 0.06f, 0.2f, 0.42f, 0.5f, 0.56f, 0.8f, 1.05f, 1.22f, 1.3f};
        float[] rr = {0.38f, 0.36f, 0.33f, 0.32f, 0.27f, 0.32f, 0.33f, 0.32f, 0.3f, 0.2f};
        float[][] c = new float[ys.length][];
        for (int i = 0; i < ys.length; i++) c[i] = new float[] {0, ys[i], 0};
        FoeModels.loft(b, c, rr, rr, 0, 0, 1, 20, 1f, woodGrain(wood, woodD), 0, 0);
        // faccia piccola in basso: occhi a fessura e bocca stretta incise
        b.colorf(woodD[0] * 0.7f, woodD[1] * 0.7f, woodD[2] * 0.7f);
        for (int s = -1; s <= 1; s += 2) b.roundBox(s * 0.12f, 0.34f, 0.3f, 0.12f, 0.035f, 0.06f, 0.015f);
        b.roundBox(0, 0.18f, 0.31f, 0.2f, 0.04f, 0.06f, 0.015f);
        // faccia grande: arcata sopraccigliare sporgente, naso largo con le narici
        FoeModels.tube(b, new float[][] {{-0.28f, 1.12f, 0.24f}, {-0.12f, 1.18f, 0.33f}, {0f, 1.13f, 0.35f}, {0.12f, 1.18f, 0.33f}, {0.28f, 1.12f, 0.24f}},
                new float[] {0.035f, 0.05f, 0.045f, 0.05f, 0.035f}, 8, FoeModels.flat(woodL));
        FoeModels.ballZ(b, 0, 0.94f, 0.33f, 0.1f, 0.13f, 0.09f, 12, 8, FoeModels.ud(wood, woodL), 0, 0);
        b.colorf(woodD[0] * 0.5f, woodD[1] * 0.5f, woodD[2] * 0.5f);
        for (int s = -1; s <= 1; s += 2) b.ellipsoid(s * 0.05f, 0.86f, 0.4f, 0.03f, 0.022f, 0.02f, 8, 5);
        // incavi degli occhi, scuri
        for (int s = -1; s <= 1; s += 2) b.ellipsoid(s * 0.135f, 1.05f, 0.29f, 0.095f, 0.075f, 0.05f, 12, 7);
        Mesh body = done(b.wrap(0, 1.5f), com.valeriodipaolo.platformgame.core.Img.FOE_NUT, 0.10f, 12f);      // legno vero: venatura lungo il tronco

        b = new MeshBuilder();
        // occhi di conchiglia con la pupilla rossa accesa, bocca spalancata con i denti e la lingua
        for (int s = -1; s <= 1; s += 2) {
            b.colorf(0.96f, 0.92f, 0.8f);
            b.ellipsoid(s * 0.135f, 1.05f, 0.315f, 0.07f, 0.055f, 0.035f, 12, 7);
            b.colorf(0.95f, 0.2f, 0.08f);
            b.ellipsoid(s * 0.13f, 1.05f, 0.345f, 0.03f, 0.03f, 0.015f, 8, 5);
        }
        b.colorf(0.12f, 0.05f, 0.03f);
        b.ellipsoid(0, 0.7f, 0.3f, 0.22f, 0.1f, 0.06f, 16, 8);
        b.colorf(0.62f, 0.16f, 0.12f);
        b.ellipsoid(0, 0.66f, 0.33f, 0.12f, 0.04f, 0.03f, 10, 5);
        b.colorf(0.98f, 0.95f, 0.85f);
        for (int i = -3; i <= 3; i++) {
            float x = i * 0.055f, yt = 0.775f - Math.abs(i) * 0.008f;
            b.bipyramid(x, yt - 0.025f, 0.335f, 0.022f, 0.03f, 4);              // denti di sopra
            if (i > -3 && i < 3) b.bipyramid(x, 0.625f + Math.abs(i) * 0.006f, 0.33f, 0.02f, 0.025f, 4);
        }
        Mesh face = done(b, 0.45f, 26f);

        b = new MeshBuilder();
        // corona di fronde di palma, curve verso il basso, con la nervatura centrale chiara
        final float[] leaf = FoeModels.rgb(58, 146, 52), leafD = FoeModels.rgb(28, 88, 30);
        for (int i = 0; i < 9; i++) {
            float an = i * 2 * PI / 9 + 0.2f * (i & 1), ca = (float) Math.cos(an), sa = (float) Math.sin(an), len = 0.55f + 0.12f * (i % 3);
            FoeModels.plume(b, 0, 1.28f, 0, ca * len, 0.18f + 0.06f * (i & 1), sa * len, 0.13f, 0.35f, leafD, leaf);
        }
        b.colorf(0.86f, 0.2f, 0.1f);                                               // un fiore rosso infilato tra le fronde
        int fl = b.mark(); b.ellipsoid(0.12f, 1.36f, 0.12f, 0.06f, 0.04f, 0.06f, 8, 5); b.flatUV(fl, 0.4f, 0.5f);
        Mesh leaves = done(b, com.valeriodipaolo.platformgame.core.Img.FOE_CARD, 0.10f, 14f); leaves.cutout = true; leaves.shine = 14f;
        return new Mesh[] {body, face, leaves};
    }

    // ------------------------------------------------------------------ robottino della fabbrica

    /** Carrozzeria a pannelli smaltati con le giunture, paraurti a strisce gialle e nere, testa-telecamera sul collo, braccini a pinza. */
    static Mesh[] robot() {
        final float[] yel = FoeModels.rgb(236, 178, 30), yelD = FoeModels.rgb(170, 118, 16), steel = FoeModels.rgb(120, 126, 134), dark = FoeModels.rgb(40, 42, 48);
        MeshBuilder b = new MeshBuilder();
        // telaio basso d'acciaio tra le ruote
        b.colorf(steel[0] * 0.7f, steel[1] * 0.7f, steel[2] * 0.7f);
        b.roundBox(0, 0.17f, 0, 0.56f, 0.1f, 0.5f, 0.03f);
        // carrozzeria: due pannelli con una giuntura scura in mezzo, spigoli smussati
        b.colorf(yel[0], yel[1], yel[2]);
        b.roundBox(0, 0.42f, 0.03f, 0.58f, 0.38f, 0.5f, 0.07f, 63, 2);
        b.colorf(dark[0], dark[1], dark[2]);
        b.box(0, 0.42f, 0.03f, 0.6f, 0.012f, 0.52f);
        b.box(0, 0.42f, 0.03f, 0.012f, 0.4f, 0.52f);
        // griglia di ventilazione sul fianco e bulloni agli angoli
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 4; k++) b.box(s * 0.293f, 0.33f + k * 0.04f, -0.08f, 0.01f, 0.015f, 0.18f);
        b.colorf(steel[0], steel[1], steel[2]);
        for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) b.ellipsoid(sx * 0.24f, 0.42f + sy * 0.15f, 0.285f, 0.018f, 0.018f, 0.01f, 6, 4);
        // paraurti davanti a strisce di pericolo
        for (int i = -4; i <= 4; i++) {
            if ((i & 1) == 0) b.colorf(0.95f, 0.8f, 0.1f); else b.colorf(0.08f, 0.08f, 0.09f);
            b.box(i * 0.062f, 0.2f, 0.29f, 0.062f, 0.07f, 0.04f);
        }
        // collo snodato e testa a telecamera
        b.colorf(steel[0], steel[1], steel[2]);
        b.cylinder(0, 0.6f, 0.72f, 0.02f, 0.045f, 0.04f, 10, false, false);
        b.colorf(dark[0] * 1.4f, dark[1] * 1.4f, dark[2] * 1.4f);
        b.ellipsoid(0, 0.72f, 0.02f, 0.06f, 0.035f, 0.06f, 10, 5);
        b.colorf(yelD[0], yelD[1], yelD[2]);
        b.roundBox(0, 0.8f, 0.04f, 0.26f, 0.15f, 0.2f, 0.04f);
        b.colorf(dark[0], dark[1], dark[2]);
        FoeModels.tube(b, 0, 0.8f, 0.14f, 0, 0.8f, 0.2f, 0.06f, 0.055f, 14, FoeModels.flat(dark));   // obiettivo
        // antenna con la lucina
        b.colorf(steel[0], steel[1], steel[2]);
        b.cylinder(0.09f, 0.87f, 1.02f, -0.02f, 0.008f, 0.006f, 5, false, false);
        // braccini a pinza ai lati
        for (int s = -1; s <= 1; s += 2) {
            FoeModels.tube(b, new float[][] {{s * 0.3f, 0.5f, 0.05f}, {s * 0.38f, 0.42f, 0.14f}, {s * 0.34f, 0.36f, 0.26f}}, new float[] {0.03f, 0.026f, 0.024f}, 8, FoeModels.flat(steel));
            b.colorf(dark[0], dark[1], dark[2]);
            b.ellipsoid(s * 0.38f, 0.42f, 0.14f, 0.035f, 0.035f, 0.035f, 8, 5);
            for (int f = -1; f <= 1; f += 2)
                FoeModels.tube(b, s * 0.34f, 0.36f, 0.26f, s * 0.34f + f * 0.03f, 0.33f, 0.33f, 0.014f, 0.008f, 5, FoeModels.flat(steel));
        }
        Mesh body = done(b.wrap(0, 1.25f), com.valeriodipaolo.platformgame.core.Img.R3F_METAL, 0.42f, 34f);      // vernice scrostata e sporca

        b = new MeshBuilder();
        // ruota: gomma con i tasselli, cerchione d'acciaio e mozzo
        final float[] tyre = FoeModels.rgb(28, 28, 30);
        float[][] wc = {{-0.075f, 0, 0}, {-0.07f, 0, 0}, {-0.05f, 0, 0}, {0.05f, 0, 0}, {0.07f, 0, 0}, {0.075f, 0, 0}};
        FoeModels.loft(b, wc, new float[] {0.09f, 0.13f, 0.15f, 0.15f, 0.13f, 0.09f}, new float[] {0.09f, 0.13f, 0.15f, 0.15f, 0.13f, 0.09f}, 0, 1, 0, 16, 1f,
                new FoeModels.Paint() {
                    @Override void col(float t, float a, float x, float y, float z, float[] o) {
                        float k = ((int) (a * 16f / 6.2832f) & 1) == 0 ? 1f : 0.65f;     // tasselli
                        o[0] = tyre[0] * k; o[1] = tyre[1] * k; o[2] = tyre[2] * k;
                    }
                }, 0, 0);
        for (int s = -1; s <= 1; s += 2) {
            FoeModels.ballZ(b, s * 0.072f, 0, 0, 0.012f, 0.085f, 0.085f, 14, 6, FoeModels.flat(steel), 0, 0);
            b.colorf(yel[0], yel[1], yel[2]);
            b.ellipsoid(s * 0.082f, 0, 0, 0.012f, 0.03f, 0.03f, 8, 4);
        }
        Mesh wheel = done(b.wrap(0, 2.2f), com.valeriodipaolo.platformgame.core.Img.FOE_SKIN, 0.18f, 14f);

        b = new MeshBuilder();
        // la lente rossa della telecamera e la lucina dell'antenna
        b.colorf(1f, 0.2f, 0.12f);
        b.ellipsoid(0, 0.8f, 0.205f, 0.042f, 0.042f, 0.012f, 12, 6);
        b.colorf(1f, 0.85f, 0.75f);
        b.ellipsoid(0.012f, 0.812f, 0.215f, 0.012f, 0.012f, 0.004f, 6, 3);
        b.colorf(1f, 0.25f, 0.1f);
        b.ellipsoid(0.09f, 1.03f, -0.02f, 0.025f, 0.025f, 0.025f, 8, 5);
        Mesh eye = done(b, 0.9f, 60f);
        return new Mesh[] {body, wheel, eye};
    }

    // ------------------------------------------------------------------ pipistrello

    /** Corpo peloso a chiazze, muso con il naso a foglia, orecchie grandi con l'interno rosato, occhietti e zanne. */
    static Mesh batBody() {
        final float[] fur = FoeModels.rgb(70, 52, 44), furD = FoeModels.rgb(38, 28, 26), pink = FoeModels.rgb(170, 104, 104);
        MeshBuilder b = new MeshBuilder();
        FoeModels.ballY(b, 0, -0.02f, 0, 0.15f, 0.2f, 0.14f, 14, 10, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                FoeModels.mix(furD, fur, 0.45f + 0.4f * (float) Math.sin(a * 11f + y * 30f) * 0.5f + 0.3f * hash(a, y * 8f, 1f), o);
            }
        }, 0, 0);
        FoeModels.ballY(b, 0, 0.15f, 0.04f, 0.11f, 0.1f, 0.1f, 12, 8, FoeModels.flat(fur), 0, 0);   // testa
        b.colorf(furD[0], furD[1], furD[2]);
        b.ellipsoid(0, 0.12f, 0.13f, 0.05f, 0.04f, 0.045f, 10, 6);                                  // muso
        b.colorf(pink[0] * 0.8f, pink[1] * 0.8f, pink[2] * 0.8f);
        b.bipyramid(0, 0.16f, 0.17f, 0.022f, 0.02f, 4);                                           // naso a foglia
        for (int s = -1; s <= 1; s += 2) {
            FoeModels.plume(b, s * 0.05f, 0.22f, 0.02f, s * 0.07f, 0.17f, 0.0f, 0.045f, 0.4f, furD, fur);   // orecchie
            b.colorf(pink[0], pink[1], pink[2]);
            b.ellipsoid(s * 0.075f, 0.3f, 0.035f, 0.022f, 0.05f, 0.008f, 8, 5);
            b.colorf(1f, 0.82f, 0.25f);
            b.ellipsoid(s * 0.04f, 0.18f, 0.115f, 0.018f, 0.018f, 0.012f, 6, 4);                    // occhi
            b.colorf(0.98f, 0.96f, 0.9f);
            b.bipyramid(s * 0.018f, 0.085f, 0.16f, 0.007f, 0.018f, 4);                            // zanne
        }
        return done(b.wrap(0, 3f), com.valeriodipaolo.platformgame.core.Img.FOE_FUR, 0.08f, 10f);
    }

    /**
     * Ala: avambraccio e quattro dita ossute a ventaglio, la membrana tesa tra un dito e l'altro con il bordo a festoni, scura con le
     * venature più chiare. Origine alla spalla, si apre verso x positivo (il disegno la specchia per l'altro lato).
     */
    static Mesh batWing() {
        final float[] bone = FoeModels.rgb(58, 42, 40), mem = FoeModels.rgb(66, 44, 40), memL = FoeModels.rgb(92, 62, 54);
        MeshBuilder b = new MeshBuilder();
        float wx = 0.26f, wy = 0.1f, wz = 0.0f;                                      // il polso
        FoeModels.tube(b, 0, 0, 0, wx, wy, wz, 0.022f, 0.016f, 6, FoeModels.flat(bone));
        float[][] tips = {{0.58f, 0.2f, -0.02f}, {0.66f, 0.02f, -0.06f}, {0.56f, -0.16f, -0.08f}, {0.34f, -0.22f, -0.07f}};
        for (float[] t : tips) FoeModels.tube(b, wx, wy, wz, t[0], t[1], t[2], 0.012f, 0.005f, 5, FoeModels.flat(bone));
        b.colorf(bone[0], bone[1], bone[2]);
        b.bipyramid(wx + 0.02f, wy + 0.05f, wz, 0.012f, 0.03f, 4);                    // il pollice con l'unghia
        // membrana: ventaglio di settori dal polso, chiuso verso il corpo; bordo a festoni tra le punte
        float[][] pts = {{0.0f, -0.02f, 0}, tips[3], tips[2], tips[1], tips[0]};
        int N = 8;
        for (int k = 0; k < pts.length - 1; k++) {
            float[] p = pts[k], q = pts[k + 1];
            for (int i = 0; i < N; i++) {
                float u0 = i / (float) N, u1 = (i + 1) / (float) N;
                float sag0 = (float) Math.sin(u0 * PI) * 0.06f, sag1 = (float) Math.sin(u1 * PI) * 0.06f;     // il bordo rientra tra due dita
                float ax = p[0] + (q[0] - p[0]) * u0, ay = p[1] + (q[1] - p[1]) * u0 - sag0 * 0.3f, az = p[2] + (q[2] - p[2]) * u0;
                float bx = p[0] + (q[0] - p[0]) * u1, by = p[1] + (q[1] - p[1]) * u1 - sag1 * 0.3f, bz = p[2] + (q[2] - p[2]) * u1;
                float cxa = wx + (ax - wx) * (1f - sag0 * 2.2f), cya = wy + (ay - wy) * (1f - sag0 * 2.2f);
                float cxb = wx + (bx - wx) * (1f - sag1 * 2.2f), cyb = wy + (by - wy) * (1f - sag1 * 2.2f);
                float vein = (i == 0 || i == N - 1) ? 1f : 0f;
                float[] cl = vein > 0 ? memL : mem;
                b.colorf(cl[0], cl[1], cl[2]);
                b.vert(wx, wy, wz, 0, 0, 1, 0, 0);
                b.vert(cxa, cya, az, 0, 0, 1, 0, 0);
                b.vert(cxb, cyb, bz, 0, 0, 1, 0, 0);
            }
        }
        // la parte di membrana tra il braccio e il fianco
        b.colorf(mem[0] * 0.85f, mem[1] * 0.85f, mem[2] * 0.85f);
        b.vert(0, 0.02f, 0, 0, 0, 1, 0, 0);
        b.vert(wx, wy, wz, 0, 0, 1, 0, 0);
        b.vert(0.0f, -0.12f, -0.04f, 0, 0, 1, 0, 0);
        Mesh m = done(b.wrap(0, 2.4f), com.valeriodipaolo.platformgame.core.Img.FOE_SKIN, 0.16f, 16f); m.shine = 16f; return m;              // pelle sottile e rugosa
    }

    // ------------------------------------------------------------------ stalattite della miniera

    /** Stalattite: roccia a strati di minerale, attaccata al soffitto con un tappo largo e spezzato, punta bagnata e lucida. */
    static Mesh stalactite() {
        MeshBuilder b = new MeshBuilder();
        final float[] rockL = FoeModels.rgb(255, 236, 208), rockD = FoeModels.rgb(190, 168, 148), ore = FoeModels.rgb(190, 150, 90);
        float[] ys = {0.56f, 0.5f, 0.38f, 0.22f, 0.05f, -0.12f, -0.28f, -0.42f, -0.52f};
        float[] rr = {0.34f, 0.36f, 0.3f, 0.24f, 0.18f, 0.13f, 0.085f, 0.04f, 0.006f};
        float[][] c = new float[ys.length][];
        for (int i = 0; i < ys.length; i++) c[i] = new float[] {0.02f * (float) Math.sin(i * 1.7f), ys[i], 0.02f * (float) Math.cos(i * 1.3f)};
        int mk = b.mark();
        FoeModels.loft(b, c, rr, rr, 0, 0, 1, 14, 1f, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                float band = 0.5f + 0.5f * (float) Math.sin(y * 34f + (float) Math.sin(a * 3f) * 1.5f);   // strati di calcare
                FoeModels.mix(rockD, rockL, 0.35f + 0.5f * band + 0.15f * hash(a, y * 5f, 2f), o);
                if (band > 0.93f && y > -0.2f) FoeModels.mix(o, ore, 0.6f, o);                     // venature di minerale
                if (y < -0.3f) FoeModels.mix(o, FoeModels.rgb(70, 64, 60), FoeModels.sm((-0.3f - y) / 0.2f) * 0.6f, o);   // punta bagnata, più scura
            }
        }, 3f, 2.2f);
        b.rough(mk, 0.035f, 2.4f, 77);
        // il tappo spezzato in alto: sassi irregolari
        b.colorf(rockD[0], rockD[1], rockD[2]);
        b.rock(0.0f, 0.58f, 0.0f, 0.36f, 0.09f, 0.34f, 5, 10, 6);
        b.colorf(rockL[0] * 0.9f, rockL[1] * 0.9f, rockL[2] * 0.9f);
        b.rock(0.18f, 0.6f, 0.1f, 0.12f, 0.07f, 0.12f, 9, 8, 5);
        b.rock(-0.16f, 0.6f, -0.12f, 0.1f, 0.06f, 0.11f, 13, 8, 5);
        // goccia d'acqua appesa alla punta
        b.colorf(0.75f, 0.85f, 0.95f);
        b.ellipsoid(0, -0.56f, 0, 0.018f, 0.026f, 0.018f, 8, 5);
        return done(b, com.valeriodipaolo.platformgame.core.Img.R3M_WALL, 0.30f, 30f);      // la stessa roccia della grotta
    }

    // ------------------------------------------------------------------ piranha

    /** Corpo alto e stretto: dorso grigio-oliva a scaglie, fianchi argento con le macchie scure, gola e pancia rosso-arancio, occhio dorato. */
    static Mesh piranhaBody() {
        final float[] back = FoeModels.rgb(70, 82, 80), silver = FoeModels.rgb(176, 184, 186), red = FoeModels.rgb(214, 62, 34);
        MeshBuilder b = new MeshBuilder();
        float[] zs = {-0.36f, -0.3f, -0.18f, -0.02f, 0.14f, 0.27f, 0.36f, 0.42f};
        float[] w = {0.03f, 0.06f, 0.11f, 0.14f, 0.14f, 0.12f, 0.09f, 0.04f};      // spessore (stretto)
        float[] h = {0.06f, 0.11f, 0.21f, 0.28f, 0.29f, 0.25f, 0.18f, 0.08f};       // altezza (alto)
        int N = 30;                                                                 // sagoma morbida: trenta sezioni, non otto
        float[][] c = new float[N][]; float[] wi = new float[N], hi = new float[N];
        for (int i = 0; i < N; i++) {
            float f = i * (zs.length - 1) / (N - 1f); int k = Math.min(zs.length - 2, (int) f); float t = f - k;
            c[i] = new float[] {0, -0.006f * f, cr(zs, k, t)}; wi[i] = cr(w, k, t); hi[i] = cr(h, k, t);
        }
        FoeModels.loft(b, c, wi, hi, 0, 1, 0, 26, 1f, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                float up = y + 0.02f;
                float scale = 0.92f + 0.16f * MeshBuilder.noise3(x * 14f, y * 14f, z * 14f, 9);
                if (up > 0.08f) FoeModels.mix(silver, back, FoeModels.sm((up - 0.08f) / 0.14f), o);
                else if (up > -0.08f) { o[0] = silver[0]; o[1] = silver[1]; o[2] = silver[2]; }
                else FoeModels.mix(silver, red, FoeModels.sm((-0.08f - up) / 0.1f), o);
                if (z > 0.22f && up < 0.02f) FoeModels.mix(o, red, 0.7f, o);                    // la gola rossa
                float sp = MeshBuilder.noise3(x * 5f, y * 30f, z * 30f, 21);                      // macchie scure sfumate sui fianchi
                if (up > -0.06f) { float m = 1f - 0.55f * FoeModels.sm((sp - 0.58f) * 8f); o[0] *= m; o[1] *= m; o[2] *= m; }
                float gill = Math.abs(z - 0.19f + up * up * 1.6f);                          // l'arco scuro della branchia
                if (gill < 0.012f && Math.abs(up) < 0.16f) { o[0] *= 0.45f; o[1] *= 0.42f; o[2] *= 0.42f; }
                o[0] *= scale; o[1] *= scale; o[2] *= scale;
            }
        }, 0, 0);
        // mandibola sporgente sotto il muso (il morso a "underbite")
        FoeModels.ballZ(b, 0, -0.1f, 0.34f, 0.085f, 0.06f, 0.1f, 12, 7, FoeModels.flat(red), 0, 0);
        for (int s = -1; s <= 1; s += 2) {
            b.colorf(0.95f, 0.7f, 0.15f);
            b.ellipsoid(s * 0.085f, 0.06f, 0.29f, 0.045f, 0.045f, 0.03f, 10, 6);           // occhio dorato
            b.colorf(0.03f, 0.03f, 0.03f);
            b.ellipsoid(s * 0.1f, 0.062f, 0.3f, 0.022f, 0.025f, 0.015f, 8, 5);
            b.colorf(0.9f, 0.9f, 0.85f);
            b.ellipsoid(s * 0.108f, 0.072f, 0.305f, 0.007f, 0.007f, 0.004f, 4, 3);
        }
        return done(b.wrap(0, 5f), com.valeriodipaolo.platformgame.core.Img.FOE_SCALE, 0.55f, 36f);
    }

    /** Curva di Catmull-Rom tra i valori v[k] e v[k+1]. */
    private static float cr(float[] v, int k, float t) {
        float p0 = v[Math.max(0, k - 1)], p1 = v[k], p2 = v[k + 1], p3 = v[Math.min(v.length - 1, k + 2)];
        return 0.5f * (2 * p1 + (p2 - p0) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (3 * p1 - p0 - 3 * p2 + p3) * t * t * t);
    }

    /** Denti: due file di triangoli aguzzi, quella di sotto più grande e avanti. */
    static Mesh piranhaTeeth() {
        MeshBuilder b = new MeshBuilder();
        b.colorf(1f, 0.99f, 0.94f);
        for (int i = -3; i <= 3; i++) {
            float x = i * 0.024f, zz = 0.42f - Math.abs(i) * 0.012f;
            b.bipyramid(x, -0.06f, zz, 0.011f, 0.03f, 3);
            b.bipyramid(x * 0.85f, -0.01f, zz - 0.02f, 0.009f, 0.022f, 3);
        }
        return done(b, 0.7f, 40f);
    }

    /** Pinne: coda a forbice, dorsale alta, anale e le due pettorali, trasparenti verso il bordo (più chiare). */
    static Mesh piranhaFins() {
        final float[] fin = FoeModels.rgb(60, 66, 66), finL = FoeModels.rgb(120, 116, 104), redF = FoeModels.rgb(190, 70, 40);
        MeshBuilder b = new MeshBuilder();
        // coda: due lobi
        fan(b, 0, 0, -0.34f, new float[][] {{0, 0.24f, -0.6f}, {0, 0.12f, -0.56f}, {0, 0.02f, -0.48f}, {0, -0.08f, -0.56f}, {0, -0.2f, -0.6f}}, fin, finL);
        // dorsale e anale
        fan(b, 0, 0.3f, 0.02f, new float[][] {{0, 0.3f, 0.14f}, {0, 0.44f, 0.02f}, {0, 0.4f, -0.08f}, {0, 0.28f, -0.14f}}, fin, finL);
        fan(b, 0, -0.26f, -0.04f, new float[][] {{0, -0.26f, 0.08f}, {0, -0.38f, -0.02f}, {0, -0.34f, -0.12f}, {0, -0.24f, -0.18f}}, redF, finL);
        // pettorali
        for (int s = -1; s <= 1; s += 2) fan(b, s * 0.1f, -0.06f, 0.18f, new float[][] {{s * 0.16f, -0.08f, 0.12f}, {s * 0.2f, -0.14f, 0.06f}, {s * 0.14f, -0.16f, 0.04f}}, redF, finL);
        return done(b, 0.3f, 14f);
    }

    /** Pinna a raggi: dal punto (x,y,z) ai punti dati, a spicchi sottili; raggi scuri e membrana chiara, bordo sfrangiato. */
    private static void fan(MeshBuilder b, float x, float y, float z, float[][] p, float[] base, float[] edge) {
        final int S = 6;
        for (int i = 0; i + 1 < p.length; i++) for (int k = 0; k < S; k++) {
            float[][] q = new float[2][]; float[] ray = new float[2];
            for (int e = 0; e < 2; e++) {
                float t = (k + e) / (float) S; ray[e] = ((k + e) & 1) == 0 ? 0.62f : 1.12f; float l = ((k + e) & 1) == 0 ? 1.04f : 0.93f;
                q[e] = new float[] {x + (p[i][0] + (p[i + 1][0] - p[i][0]) * t - x) * l, y + (p[i][1] + (p[i + 1][1] - p[i][1]) * t - y) * l, z + (p[i][2] + (p[i + 1][2] - p[i][2]) * t - z) * l};
            }
            float nx = (q[0][1] - y) * (q[1][2] - z) - (q[0][2] - z) * (q[1][1] - y), ny = (q[0][2] - z) * (q[1][0] - x) - (q[0][0] - x) * (q[1][2] - z), nz = (q[0][0] - x) * (q[1][1] - y) - (q[0][1] - y) * (q[1][0] - x);
            float l = Math.max(1e-6f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); nx /= l; ny /= l; nz /= l;
            b.colorf(base[0], base[1], base[2]); b.vert(x, y, z, nx, ny, nz, 0, 0);
            for (int e = 0; e < 2; e++) { b.colorf(edge[0] * ray[e] * 0.6f, edge[1] * ray[e] * 0.6f, edge[2] * ray[e] * 0.6f); b.vert(q[e][0], q[e][1], q[e][2], nx, ny, nz, 0, 0); }
        }
    }

    // ------------------------------------------------------------------ granchio

    /** Carapace largo a ventaglio, rosso-arancio screziato con i tubercoli più scuri, bordo dentellato, pancia crema; occhi neri sugli steli. */
    static Mesh[] crab() {
        final float[] red = FoeModels.rgb(200, 66, 34), redD = FoeModels.rgb(120, 30, 18), cream = FoeModels.rgb(240, 214, 176);
        MeshBuilder b = new MeshBuilder();
        FoeModels.ballY(b, 0, 0.3f, 0, 0.44f, 0.17f, 0.32f, 24, 12, new FoeModels.Paint() {
            @Override void col(float t, float a, float x, float y, float z, float[] o) {
                float n = hash((float) Math.floor(x * 22f), (float) Math.floor(z * 22f), 5f), m = (float) Math.sin(x * 9f) * (float) Math.sin(z * 11f);
                FoeModels.mix(redD, red, 0.55f + 0.3f * m + 0.15f * n, o);
                if (n > 0.86f && y > 0.36f) FoeModels.mix(o, redD, 0.8f, o);                    // tubercoli
                if (y < 0.27f) FoeModels.mix(o, cream, FoeModels.sm((0.27f - y) / 0.05f), o);   // pancia
            }
        }, 5f, 3f);
        for (int k = -4; k <= 4; k++) {                                                       // dentelli sul bordo davanti
            float an = k * 0.16f;
            b.colorf(redD[0] * 1.2f, redD[1] * 1.2f, redD[2] * 1.2f);
            b.bipyramid((float) Math.sin(an) * 0.43f, 0.31f, (float) Math.cos(an) * 0.3f, 0.025f, 0.03f, 4);
        }
        b.colorf(cream[0] * 0.9f, cream[1] * 0.9f, cream[2] * 0.9f);
        b.ellipsoid(0, 0.18f, 0.08f, 0.22f, 0.04f, 0.15f, 12, 5);                               // bocca sotto il muso
        Mesh body = done(b, com.valeriodipaolo.platformgame.core.Img.FOE_SKIN, 0.40f, 34f);
        b = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) {
            FoeModels.tube(b, s * 0.09f, 0.4f, 0.24f, s * 0.11f, 0.52f, 0.27f, 0.018f, 0.015f, 6, FoeModels.flat(red));
            b.colorf(0.04f, 0.04f, 0.05f);
            b.ellipsoid(s * 0.11f, 0.55f, 0.28f, 0.035f, 0.04f, 0.035f, 10, 6);
            b.colorf(0.9f, 0.9f, 0.95f);
            b.ellipsoid(s * 0.118f, 0.565f, 0.305f, 0.008f, 0.008f, 0.005f, 4, 3);
        }
        Mesh eyes = done(b, 0.8f, 60f);
        b = new MeshBuilder();                                                                 // zampa a tre segmenti con la punta a uncino
        FoeModels.tube(b, new float[][] {{0, 0, 0}, {0.16f, 0.1f, 0}, {0.3f, 0.02f, 0}, {0.36f, -0.2f, 0}}, new float[] {0.04f, 0.034f, 0.024f, 0.006f}, 8,
                FoeModels.along(red, redD));
        for (float[] j : new float[][] {{0.16f, 0.1f}, {0.3f, 0.02f}}) { b.colorf(cream[0], cream[1], cream[2]); b.ellipsoid(j[0], j[1], 0, 0.028f, 0.028f, 0.028f, 6, 4); }
        Mesh leg = done(b, 0.35f, 22f);
        b = new MeshBuilder();                                                                 // chela grossa con le dita dentate e la punta scura
        FoeModels.tube(b, new float[][] {{0, 0, 0}, {0.12f, 0.06f, 0.12f}, {0.16f, 0.12f, 0.24f}}, new float[] {0.045f, 0.06f, 0.07f}, 10, FoeModels.flat(red));
        FoeModels.ballZ(b, 0.17f, 0.14f, 0.33f, 0.12f, 0.1f, 0.14f, 18, 12, FoeModels.ud(redD, red), 2.5f, 2f);
        FoeModels.tube(b, new float[][] {{0.13f, 0.16f, 0.42f}, {0.12f, 0.15f, 0.52f}, {0.1f, 0.12f, 0.58f}}, new float[] {0.045f, 0.035f, 0.012f}, 8, FoeModels.along(red, FoeModels.rgb(40, 20, 16)));
        FoeModels.tube(b, new float[][] {{0.22f, 0.1f, 0.42f}, {0.23f, 0.1f, 0.5f}, {0.2f, 0.12f, 0.56f}}, new float[] {0.04f, 0.03f, 0.01f}, 8, FoeModels.along(red, FoeModels.rgb(40, 20, 16)));
        b.colorf(cream[0], cream[1], cream[2]);
        for (int k = 0; k < 4; k++) b.bipyramid(0.165f, 0.13f, 0.44f + k * 0.03f, 0.008f, 0.014f, 3);
        Mesh claw = done(b, com.valeriodipaolo.platformgame.core.Img.FOE_SKIN, 0.45f, 34f);
        return new Mesh[] {body, eyes, leg, claw};
    }
}
