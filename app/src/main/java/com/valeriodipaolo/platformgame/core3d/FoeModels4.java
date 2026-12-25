package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * Gli ultimi nemici rifatti realistici: scoiattolo (autunno, salta come la ghianda), nuvola temporalesca, tromba d'aria, meteora (al posto della stella cadente) e fulmine globulare (al posto
 * del solleone). In più il cespuglio di rovo in fiore della primavera. Ogni modello guarda verso +z con i piedi a y = 0.
 * Si costruiscono solo quando servono la prima volta.
 */
final class FoeModels4 {
    private static final float PI = (float) Math.PI;
    private final float[] a = new float[16], b2 = new float[16];

    private static float[] rgb(int r, int g, int b) { return new float[] {r / 255f, g / 255f, b / 255f}; }

    private static Mesh fin(MeshBuilder b, int tex, float spec, float shine) {
        Mesh m = b.build(tex, false, true);
        m.spec = spec; m.shine = -shine;                               // negativa: luce di contorno, come il protagonista
        return m;
    }

    private static float nz(float x, float y, float z, int seed) { return MeshBuilder.noise3(x, y, z, seed); }

    // ================================================================== scoiattolo
    private Mesh sqBody, sqTail, sqHind, sqFore, sqEyes;

    private void buildSquirrel() {
        final float[] rust = rgb(156, 74, 30), rust2 = rgb(186, 98, 44), cream = rgb(236, 222, 196), dark = rgb(92, 44, 20);
        FoeModels.Paint fur = new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) {
                FoeModels.mix(rust, rust2, nz(x * 30f, y * 30f, z * 30f, 3), o);
                FoeModels.mix(o, cream, FoeModels.sm(-(float) Math.sin(an) * 2.2f - 0.3f), o);   // ventre e gola crema
            }
        };
        MeshBuilder b = new MeshBuilder();
        // corpo raccolto, schiena arcuata, petto alto
        FoeModels3.body(b, new float[][] {{0, 0.17f, -0.2f}, {0, 0.21f, -0.12f}, {0, 0.24f, 0.0f}, {0, 0.27f, 0.1f}, {0, 0.3f, 0.17f}},
                new float[] {0.03f, 0.1f, 0.105f, 0.085f, 0.06f}, new float[] {0.03f, 0.1f, 0.11f, 0.09f, 0.06f}, 18, 16, fur, 2f, 2f);
        // testa con muso corto
        FoeModels.ballZ(b, 0, 0.35f, 0.22f, 0.07f, 0.068f, 0.085f, 14, 10, fur, 2f, 2f);
        FoeModels.ballZ(b, 0, 0.33f, 0.29f, 0.04f, 0.038f, 0.045f, 10, 7, fur, 1f, 1f);
        b.colorf(0.16f, 0.1f, 0.08f); b.ellipsoid(0, 0.338f, 0.334f, 0.012f, 0.009f, 0.007f, 6, 4);    // naso
        // orecchie a punta con il ciuffo scuro
        for (int s = -1; s <= 1; s += 2) {
            FoeModels.quill(b, s * 0.035f, 0.395f, 0.2f, s * 0.25f, 1f, -0.2f, 0.07f, 0.022f, rust, rust2, dark);
            FoeModels.quill(b, s * 0.04f, 0.43f, 0.195f, s * 0.2f, 1f, -0.35f, 0.07f, 0.012f, dark, dark, rgb(60, 30, 14));
        }
        sqBody = fin(b, Img.FOE_PENGFUR, 0.08f, 10f);
        b = new MeshBuilder();
        for (int s = -1; s <= 1; s += 2) {
            b.colorf(0.04f, 0.03f, 0.03f); b.ellipsoid(s * 0.052f, 0.365f, 0.255f, 0.018f, 0.02f, 0.016f, 8, 6);
            b.colorf(0.9f, 0.9f, 0.9f); b.ellipsoid(s * 0.06f, 0.374f, 0.265f, 0.004f, 0.004f, 0.003f, 4, 3);
            b.colorf(0.86f, 0.8f, 0.7f); b.ellipsoid(s * 0.046f, 0.36f, 0.25f, 0.022f, 0.005f, 0.018f, 6, 3);   // anello chiaro attorno all'occhio
        }
        sqEyes = fin(b, -1, 0.9f, 80f);
        // coda folta che sale a S dietro la schiena
        b = new MeshBuilder();
        final float[] tail = rgb(140, 64, 26), tail2 = rgb(178, 92, 40);
        FoeModels.Paint tp = new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) {
                FoeModels.mix(tail, tail2, nz(x * 40f, y * 40f, z * 40f, 9), o);
                float k = 0.85f + 0.15f * (float) Math.sin(an * 7f + t * 30f);           // ciocche
                o[0] *= k; o[1] *= k; o[2] *= k;
            }
        };
        int m0 = b.mark();
        float[][] tc = {{0, 0.2f, -0.17f}, {0, 0.25f, -0.3f}, {0, 0.36f, -0.37f}, {0, 0.49f, -0.35f}, {0, 0.58f, -0.26f}, {0, 0.61f, -0.15f}, {0, 0.58f, -0.06f}};
        float[] tr = {0.04f, 0.09f, 0.13f, 0.145f, 0.13f, 0.1f, 0.03f};
        FoeModels3.body(b, tc, tr, new float[] {0.04f, 0.08f, 0.11f, 0.12f, 0.11f, 0.085f, 0.03f}, 22, 14, tp, 2f, 2f);
        // ciocche di pelo che escono dal profilo della coda
        java.util.Random rr = new java.util.Random(4);
        for (int i = 0; i < 70; i++) {
            float f = 0.12f + 0.8f * rr.nextFloat() * (tc.length - 1);
            int k = Math.min(tc.length - 2, (int) f);
            float u = f - k;
            float px = 0, py = tc[k][1] + (tc[k + 1][1] - tc[k][1]) * u, pz = tc[k][2] + (tc[k + 1][2] - tc[k][2]) * u;
            float rad = (tr[k] + (tr[k + 1] - tr[k]) * u) * 0.75f;
            float an = rr.nextFloat() * 2 * PI;
            float ox = (float) Math.cos(an), oy = (float) Math.sin(an) * 0.8f, oz = (float) Math.sin(an) * 0.6f;
            FoeModels.quill(b, px + ox * rad, py + oy * rad, pz + oz * rad * 0.5f, ox, oy + 0.2f, oz - 0.5f, 0.09f, 0.03f, tail, tail2, rgb(200, 130, 70));
        }
        b.rough(m0, 0.03f, 14f, 5, false);
        sqTail = fin(b, Img.FOE_PENGFUR, 0.05f, 8f);
        // zampa posteriore: coscia grossa, piede lungo (anca all'origine)
        b = new MeshBuilder();
        FoeModels.ballZ(b, 0, 0, 0, 0.05f, 0.075f, 0.085f, 10, 8, fur, 1f, 1f);
        FoeModels.tube(b, new float[][] {{0, -0.04f, -0.04f}, {0, -0.12f, -0.02f}, {0, -0.19f, 0.03f}}, new float[] {0.03f, 0.02f, 0.016f}, 7, FoeModels.along(rust, dark));
        FoeModels.ballZ(b, 0, -0.195f, 0.07f, 0.02f, 0.012f, 0.06f, 8, 5, FoeModels.flat(dark), 1f, 1f);
        sqHind = fin(b, Img.FOE_PENGFUR, 0.05f, 8f);
        b = new MeshBuilder();
        FoeModels.tube(b, new float[][] {{0, 0, 0}, {0, -0.07f, 0.02f}, {0, -0.13f, 0.03f}}, new float[] {0.032f, 0.022f, 0.016f}, 6, FoeModels.along(rust2, rust));
        FoeModels.ballZ(b, 0, -0.135f, 0.045f, 0.014f, 0.01f, 0.026f, 6, 4, FoeModels.flat(dark), 1f, 1f);
        sqFore = fin(b, Img.FOE_PENGFUR, 0.05f, 8f);
    }

    void drawSquirrel(Gfx3D g, float[] m, Enemy3 e) {
        if (sqBody == null) buildSquirrel();
        float air = Math.max(0f, Math.min(1f, (e.y - e.baseY) / 0.25f));
        float ph = e.hopT % Enemy3.SQ_CYCLE;
        // fermo dopo la corsa: si alza ritto sulle zampe dietro (e torna giù prima di ripartire), il muso che fiuta
        float sit = ph < Enemy3.SQ_RUN ? 0f : Math.min(1f, (ph - Enemy3.SQ_RUN) / 0.15f) * Math.min(1f, (Enemy3.SQ_CYCLE - ph) / 0.15f);
        float crouch = air > 0.02f || sit > 0 ? 0 : 0.5f;
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.scale(a, 1.5f, 1.5f, 1.5f);
        Mat4.translate(a, 0, 0.02f * air - 0.015f * crouch, -0.1f * sit);
        Mat4.rotateX(a, -0.3f * air + 0.06f * crouch - 0.75f * sit + 0.04f * sit * (float) Math.sin(e.anim * 14f));   // ritto: il muso in su
        g.draw(sqBody, a, 1, 1, 1, 1, 0);
        g.draw(sqEyes, a, 1, 1, 1, 1, 0.05f);
        System.arraycopy(a, 0, b2, 0, 16);
        Mat4.translate(b2, 0, 0.19f, -0.18f);
        Mat4.rotateX(b2, 0.5f * air - 0.1f * (float) Math.sin(e.anim * 4f));
        Mat4.translate(b2, 0, -0.19f, 0.18f);
        g.draw(sqTail, b2, 1, 1, 1, 1, 0);
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(a, 0, b2, 0, 16);
            Mat4.translate(b2, s * 0.075f, 0.19f, -0.1f);
            Mat4.rotateX(b2, 1.2f * air + 0.8f * sit);                      // le zampe dietro spingono e si allungano indietro; ritto, piatte a terra
            g.draw(sqHind, b2, 1, 1, 1, 1, 0);
            System.arraycopy(a, 0, b2, 0, 16);
            Mat4.translate(b2, s * 0.045f, 0.14f - 0.03f * sit, 0.13f - 0.04f * sit);
            Mat4.rotateX(b2, -0.9f * air + 0.2f * crouch - 0.9f * sit);     // quelle davanti si tendono verso l'atterraggio; ritto, le zampine raccolte al petto
            g.draw(sqFore, b2, 1, 1, 1, 1, 0);
        }
    }

    // ================================================================== nuvola temporalesca
    private Mesh cloud, cloudDark, cloudGlow;

    private void buildCloud() {
        final float[] base = rgb(34, 38, 50), mid = rgb(78, 84, 100), top = rgb(150, 154, 168);
        FoeModels.Paint shade = new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) {
                float h = FoeModels.sm((y - 0.05f) / 0.75f);
                if (h < 0.5f) FoeModels.mix(base, mid, h * 2f, o); else FoeModels.mix(mid, top, (h - 0.5f) * 2f, o);
                float n = 0.88f + 0.24f * nz(x * 6f, y * 6f, z * 6f, 2);
                o[0] *= n; o[1] *= n; o[2] *= n;
            }
        };
        MeshBuilder b = new MeshBuilder();
        int m0 = b.mark();
        // base piatta e scura, poi cumuli che si accavallano e salgono a torre
        FoeModels.ballY(b, 0, 0.16f, 0, 0.78f, 0.16f, 0.6f, 20, 8, shade, 1f, 1f);
        float[][] puffs = {{-0.45f, 0.3f, 0.1f, 0.34f}, {0.42f, 0.3f, 0.05f, 0.36f}, {0.05f, 0.34f, 0.25f, 0.34f}, {-0.1f, 0.34f, -0.25f, 0.36f},
                {0.0f, 0.55f, 0.0f, 0.4f}, {-0.3f, 0.6f, -0.05f, 0.28f}, {0.3f, 0.62f, 0.08f, 0.3f}, {0.08f, 0.85f, -0.02f, 0.28f}, {-0.12f, 0.95f, 0.05f, 0.2f}};
        for (float[] p : puffs) FoeModels.ballY(b, p[0], p[1], p[2], p[3], p[3] * 0.9f, p[3], 14, 9, shade, 1f, 1f);
        b.rough(m0, 0.07f, 4.5f, 12, false);
        cloud = fin(b, -1, 0.05f, 6f);
        // velo di pioggia sotto la base: strisce verticali trasparenti
        b = new MeshBuilder();
        b.colorf(0.55f, 0.6f, 0.7f);
        for (int i = 0; i < 6; i++) {
            float an = i * PI / 6f, cx = (float) Math.cos(an) * 0.5f, cz = (float) Math.sin(an) * 0.5f;
            b.quad(-cx, -0.9f, -cz, cx, -0.9f, cz, cx, 0.05f, cz, -cx, 0.05f, -cz, cz, 0, -cx, 0, 0, 1, 1);
        }
        cloudDark = b.build(Img.trial(Img.HV_BOLT), true, true);
        // faccia arrabbiata sul davanti: occhi incavati con la pupilla gialla elettrica, sopracciglia a V, bocca storta
        // bagliore dei lampi dentro la nuvola: nucleo azzurro-bianco visto attraverso i cumuli
        b = new MeshBuilder();
        b.colorf(0.75f, 0.85f, 1f);
        b.ellipsoid(0, 0.45f, 0, 0.62f, 0.32f, 0.48f, 14, 8);
        cloudGlow = b.build(-1, true, true);
    }

    /** ph 0 vaga, 1 si carica (lampi dentro la nuvola), 2 scarica (il fulmine lo disegna chi chiama). */
    /** Mondo del cielo: il temporale è una nuvola vera (le stesse immagini volumetriche del paesaggio), scura, che si illumina da dentro. */
    boolean sky;
    /** Di quanto la nuvola è girata verso chi guarda dall'alto (radianti): nella caduta libera la si vede da sopra. */
    float tilt;
    private Mesh head;

    private void drawThunderhead(Gfx3D g, float[] m, Enemy3 e, float flash) {
        if (head == null || headEden != eden) {
            headEden = eden;
            MeshBuilder b = new MeshBuilder();
            // x, y base, z, mezza larghezza, altezza, casella dell'immagine, tono; dal più lontano al più vicino a chi guarda. Larga e a più
            // strati: torri chiare dietro, pancia bassa e quasi nera davanti, sfilacciata ai lati
            float[][] p = {{0.35f, 0.10f, 0.95f, 1.75f, 2.35f, 1, 1.05f}, {-0.75f, 0.05f, 0.75f, 1.45f, 1.95f, 2, 0.95f}, {1.25f, -0.02f, 0.55f, 1.35f, 1.35f, 0, 0.85f}, {-1.45f, -0.05f, 0.40f, 1.30f, 1.15f, 3, 0.80f},
                    {0.15f, -0.12f, 0.20f, 1.55f, 1.45f, 2, 0.75f}, {0.95f, -0.20f, 0.0f, 1.35f, 0.95f, 3, 0.62f}, {-0.70f, -0.24f, -0.15f, 1.55f, 0.95f, 0, 0.55f}, {0.25f, -0.32f, -0.35f, 1.75f, 0.80f, 3, 0.45f}};
            for (float[] q : p) {
                int c = (int) q[5];
                float u0 = (c % 2) * 0.5f + 0.002f, v0 = (c / 2) * 0.5f + 0.002f, u1 = u0 + 0.496f, v1 = v0 + 0.496f;
                if (q[0] < 0) { float t = u0; u0 = u1; u1 = t; }
                float[][] k = {{q[0] - q[3], q[1], u0, v1}, {q[0] + q[3], q[1], u1, v1}, {q[0] + q[3], q[1] + q[4], u1, v0}, {q[0] - q[3], q[1] + q[4], u0, v0}};
                for (int i : new int[] {0, 1, 2, 0, 2, 3}) {
                    if (eden) { float t = 0.55f + 0.45f * q[6]; if (i < 2) b.colorf(0.50f * t, 0.55f * t, 0.68f * t); else b.colorf(1.02f * t, 1.02f * t, 1.05f * t); }      // in paradiso è un temporalino: bianco, con la pancia grigia
                    else if (i < 2) b.colorf(0.13f * q[6], 0.14f * q[6], 0.18f * q[6]); else b.colorf(0.62f * q[6], 0.62f * q[6], 0.66f * q[6]);
                    b.vert(k[i][0], k[i][1], q[2], 0, 0, -1, k[i][2], k[i][3]);
                }
            }
            head = b.build(com.valeriodipaolo.platformgame.core.Img.R3H_CUMULI, true, true);
            head.spec = FireFx.CLOUDS; head.shine = 0.0026f; head.castShadow = false;
        }
        Mat4.setIdentity(b4);
        Mat4.translate(b4, m[12], m[13] - (tilt > 0 ? 0f : 0.30f), m[14]);
        float sy = (float) Math.sqrt(m[4] * m[4] + m[5] * m[5] + m[6] * m[6]), sx = (float) Math.sqrt(m[0] * m[0] + m[1] * m[1] + m[2] * m[2]);
        float br = 1f + 0.03f * (float) Math.sin(e.anim * 1.7f);
        if (tilt > 0) { Mat4.rotateX(b4, tilt); Mat4.translate(b4, 0, -0.5f * sy, 0); }
        Mat4.scale(b4, sx * br, sy / br, sx);
        g.draw(head, b4, 1f + flash * 1.5f, 1f + flash * 1.6f, 1f + flash * 1.9f, 1, 1);
    }

    private final float[] b4 = new float[16];

    void drawStorm(Gfx3D g, float[] m, Enemy3 e, int ph) {
        if (cloud == null) buildCloud();
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.translate(a, 0, -0.3f, 0);
        Mat4.rotateY(a, 0.15f * (float) Math.sin(e.anim * 0.4f));
        float flash = 0f;
        if (ph == 1) flash = Math.max(0f, (float) Math.sin(e.anim * 37f) * (float) Math.sin(e.anim * 11f)) * 0.6f;
        if (ph == 2) flash = 0.5f;
        if (sky) { drawThunderhead(g, m, e, flash); return; }
        g.draw(cloud, a, 1f + flash * 0.4f, 1f + flash * 0.45f, 1f + flash * 0.6f, 1, flash * 0.5f);
        if (flash > 0.05f) g.draw(cloudGlow, a, 1, 1, 1, flash * 0.5f, 1f);
        if (ph >= 1) g.draw(cloudDark, a, 1, 1, 1, ph == 2 ? 0.45f : 0.22f, 0.3f);
    }

    // ================================================================== tromba d'aria
    private Mesh funnel, dustBase, debris;

    private void buildTornado() {
        final float[] dust = rgb(150, 138, 120), light = rgb(236, 232, 224), dark = rgb(70, 64, 56);
        MeshBuilder b = new MeshBuilder();
        int rings = 16, segs = 18;
        for (int i = 0; i < rings; i++) {
            float t0 = i / (float) rings, t1 = (i + 1f) / rings;
            for (int j = 0; j < segs; j++) {
                float a0 = 2 * PI * j / segs, a1 = 2 * PI * (j + 1) / segs;
                float[][] q = new float[4][];
                float[] ts = {t0, t0, t1, t1}, as = {a0, a1, a1, a0};
                for (int k = 0; k < 4; k++) {
                    float t = ts[k], an = as[k];
                    float r = 0.07f + 0.6f * (float) Math.pow(t, 1.7f);
                    float twist = an + t * 5f;                                   // le strisce di polvere si avvitano salendo
                    float wob = 1f + 0.18f * (nz((float) Math.cos(an) * 2f, t * 6f, (float) Math.sin(an) * 2f, 4) - 0.5f);
                    float sx = 0.06f * (float) Math.sin(t * 7f);                // il fusto ondeggia
                    q[k] = new float[] {sx + (float) Math.cos(an) * r * wob, t * 1.45f, (float) Math.sin(an) * r * wob, twist, t};
                }
                int[] ord = {0, 1, 2, 0, 2, 3};
                for (int k : ord) {
                    float tw = q[k][3], t = q[k][4];
                    float st = 0.5f + 0.5f * (float) Math.sin(tw * 3f) * (float) Math.sin(tw * 1.3f + 1f);
                    float[] c = new float[3];
                    FoeModels.mix(dark, light, st, c);
                    FoeModels.mix(c, dust, 0.15f + 0.35f * (1f - t), c);
                    b.colorf(c[0], c[1], c[2]);
                    float an = (float) Math.atan2(q[k][2], q[k][0]);
                    b.vert(q[k][0], q[k][1], q[k][2], (float) Math.cos(an), 0.3f, (float) Math.sin(an), 0, 0);
                }
            }
        }
        funnel = b.build(-1, true, true);
        b = new MeshBuilder();
        int m0 = b.mark();
        FoeModels.ballY(b, 0, 0.1f, 0, 0.55f, 0.16f, 0.55f, 16, 7, FoeModels.ud(dust, light), 1f, 1f);
        b.rough(m0, 0.08f, 5f, 6, false);
        dustBase = b.build(-1, true, true);
        // detriti che girano: foglie secche, rametti, zolle
        b = new MeshBuilder();
        java.util.Random r = new java.util.Random(7);
        for (int i = 0; i < 16; i++) {
            float an = r.nextFloat() * 2 * PI, t = r.nextFloat();
            float rad = 0.12f + 0.62f * (float) Math.pow(t, 1.7f) + 0.06f, y = t * 1.4f;
            float x = (float) Math.cos(an) * rad, z = (float) Math.sin(an) * rad;
            if (i % 3 == 0) { b.colorf(0.35f, 0.25f, 0.15f); b.box(x, y, z, 0.12f, 0.015f, 0.015f); }
            else { b.colorf(0.55f + 0.2f * r.nextFloat(), 0.4f, 0.16f); int mm = b.mark(); b.ellipsoid(x, y, z, 0.04f, 0.008f, 0.03f, 6, 3); b.rough(mm, 0.01f, 30f, i); }
        }
        debris = fin(b, -1, 0.1f, 8f);
    }

    void drawWhirl(Gfx3D g, float[] m, Enemy3 e) {
        if (funnel == null) buildTornado();
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.rotateY(a, e.anim * 6f);
        g.draw(funnel, a, 1, 1, 1, 0.55f, 0.1f);
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.rotateY(a, -e.anim * 3f + 1f);
        Mat4.scale(a, 1.12f, 0.98f, 1.12f);
        g.draw(funnel, a, 1, 1, 1, 0.3f, 0.1f);
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.rotateY(a, e.anim * 2f);
        Mat4.scale(a, 1f + 0.08f * (float) Math.sin(e.anim * 5f), 1f, 1f + 0.08f * (float) Math.sin(e.anim * 5f + 1f));
        g.draw(dustBase, a, 1, 1, 1, 0.45f, 0.05f);
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.rotateY(a, e.anim * 8f);
        g.draw(debris, a, 1, 1, 1, 1, 0);
    }

    // ================================================================== meteora
    private Mesh meteor;

    /** Un masso di magma (la crosta la dipinge lo shader); la scia di fuoco e fumo sono particelle: Scene3D.meteorTrails. */
    private void buildMeteor() {
        MeshBuilder b = new MeshBuilder();
        int m0 = b.mark();
        FoeModels.ballZ(b, 0, 0, 0, 0.23f, 0.20f, 0.25f, 26, 18, FoeFire.POS, 1f, 1f);
        b.rough(m0, 0.06f, 7f, 3, false);
        meteor = FoeFire.crust(b, 7.5f);
    }

    /** Un blocco di ghiaccio staccato dalla montagna, spigoloso, che rotola mentre cade. */
    private Mesh serac;
    void drawIce(Gfx3D g, float[] m, Enemy3 e, int q) {
        if (serac == null) {
            MeshBuilder b = new MeshBuilder();
            b.colorf(0.86f, 0.95f, 1f);
            b.rock(0, 0, 0, 0.44f, 0.40f, 0.42f, 77, 9, 6);
            b.rock(0.24f, 0.16f, 0.10f, 0.24f, 0.22f, 0.25f, 78, 7, 5);
            b.rock(-0.20f, -0.14f, 0.16f, 0.25f, 0.20f, 0.22f, 79, 7, 5);
            serac = b.build(com.valeriodipaolo.platformgame.core.Img.R3B_ICE, false, true);
            serac.spec = 0.9f; serac.shine = 60f; serac.snow = 0.45f;
        }
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.rotateX(a, e.anim * 2.3f + q); Mat4.rotateZ(a, e.anim * 1.4f + q * 2f);
        g.draw(serac, a, 1, 1, 1, 1, 0.12f);
    }

    /** In vetta le meteore sono blocchi di ghiaccio. */
    boolean ice;

    boolean eden;
    private boolean headEden;
    private Mesh edenStar, edenSun;

    void drawMeteor(Gfx3D g, float[] m, Enemy3 e) {
        if (eden) {
            if (edenStar == null) edenStar = Eden.star();
            Mat4.setIdentity(a); Mat4.translate(a, m[12], m[13] + 0.35f, m[14]); Mat4.rotateX(a, 0.45f); Mat4.rotateY(a, 0.5f * (float) Math.sin(e.anim * 2.3f)); Mat4.rotateZ(a, e.anim * 3f); Mat4.scale(a, 1.15f, 1.15f, 1.15f);
            g.draw(edenStar, a, 1f, 0.95f, 0.85f, 1, 0.30f);
            return;
        }
        if (ice) { drawIce(g, m, e, Math.round(e.z0)); return; }
        if (meteor == null) buildMeteor();
        float vx = e.lo != 0 ? e.lo : 3.2f, vy = e.hi != 0 ? e.hi : -4.6f;
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.rotateX(a, -(float) Math.atan2(vy, vx) + e.anim * 5f);            // rotola mentre cade
        Mat4.scale(a, 1.35f, 1.35f, 1.35f);                                  // più grande: si vede arrivare
        g.draw(meteor, a, 1, 1, 1, 1, FoeFire.HEAT * 1.5f);
    }

    // ================================================================== fulmine globulare
    private Mesh orbCore, orbHalo;
    private final Mesh[] arcs = new Mesh[3];

    private void buildOrb() {
        MeshBuilder b = new MeshBuilder();
        b.colorf(0.95f, 0.97f, 1f); b.ellipsoid(0, 0, 0, 0.13f, 0.13f, 0.13f, 12, 8);
        orbCore = fin(b, -1, 0f, 1f);
        b = new MeshBuilder();
        b.colorf(0.55f, 0.7f, 1f); b.ellipsoid(0, 0, 0, 0.3f, 0.3f, 0.3f, 16, 10);
        orbHalo = b.build(-1, true, true);
        // scariche: filamenti a zig-zag che partono dal centro, tre varianti che si alternano
        java.util.Random r = new java.util.Random(19);
        for (int v = 0; v < 3; v++) {
            b = new MeshBuilder();
            for (int k = 0; k < 6; k++) {
                float th = r.nextFloat() * 2 * PI, ph = (float) Math.acos(2 * r.nextFloat() - 1);
                float dx = (float) (Math.sin(ph) * Math.cos(th)), dy = (float) Math.cos(ph), dz = (float) (Math.sin(ph) * Math.sin(th));
                int n = 6;
                float[][] c = new float[n][];
                float[] rr = new float[n];
                float len = 0.32f + 0.2f * r.nextFloat();
                for (int i = 0; i < n; i++) {
                    float t = i / (n - 1f), j = i == 0 ? 0 : 0.06f;
                    c[i] = new float[] {dx * len * t + (r.nextFloat() - 0.5f) * j, dy * len * t + (r.nextFloat() - 0.5f) * j, dz * len * t + (r.nextFloat() - 0.5f) * j};
                    rr[i] = 0.012f * (1f - t * 0.7f);
                }
                FoeModels.tube(b, c, rr, 4, FoeModels.along(rgb(240, 246, 255), rgb(140, 170, 255)));
            }
            arcs[v] = fin(b, -1, 0f, 1f);
        }
    }

    void drawOrb(Gfx3D g, float[] m, Enemy3 e) {
        if (eden) {
            if (edenSun == null) edenSun = Eden.sun();
            System.arraycopy(m, 0, a, 0, 16); Mat4.translate(a, 0, 0.35f, 0); Mat4.rotateY(a, e.anim * 1.3f);
            g.draw(edenSun, a, 1f, 0.95f, 0.9f, 1, 1f);
            return;
        }
        if (orbCore == null) buildOrb();
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.translate(a, 0, 0.35f, 0);
        Mat4.scale(a, 1.7f, 1.7f, 1.7f);                                     // grande abbastanza da vederlo bene
        float p = 1f + 0.1f * (float) Math.sin(e.anim * 33f) + 0.05f * (float) Math.sin(e.anim * 71f);
        System.arraycopy(a, 0, b2, 0, 16);
        Mat4.scale(b2, p, p, p);
        g.draw(orbCore, b2, 1, 1, 1, 1, 1f);
        g.draw(orbHalo, b2, 1, 1, 1, 0.35f, 1f);
        Mat4.scale(b2, 1.5f, 1.5f, 1.5f);
        g.draw(orbHalo, b2, 0.7f, 0.8f, 1f, 0.12f, 1f);
        int v = ((int) (e.anim * 14f)) % 3;
        System.arraycopy(a, 0, b2, 0, 16);
        Mat4.rotateY(b2, e.anim * 5f);
        Mat4.rotateX(b2, e.anim * 3f);
        g.draw(arcs[v], b2, 1, 1, 1, 1, 1f);
        System.arraycopy(a, 0, b2, 0, 16);                                   // una seconda raffica di scariche, più larga e sfasata
        Mat4.rotateY(b2, -e.anim * 4f + 1.3f);
        Mat4.rotateZ(b2, e.anim * 2.5f);
        Mat4.scale(b2, 1.35f, 1.35f, 1.35f);
        g.draw(arcs[(v + 1) % 3], b2, 0.8f, 0.9f, 1f, 1, 1f);
        System.arraycopy(a, 0, b2, 0, 16);                                   // anello di plasma che gira inclinato
        Mat4.rotateX(b2, 1.2f + 0.3f * (float) Math.sin(e.anim * 2f));
        Mat4.rotateY(b2, e.anim * 7f);
        Mat4.scale(b2, 1.4f, 0.12f, 1.4f);
        g.draw(orbHalo, b2, 0.7f, 0.85f, 1f, 0.45f, 1f);
    }

    // ================================================================== rovo in fiore (primavera)

    /** Fogliolina ovale seghettata lungo dir, a partire da (px,py,pz), con la piega della nervatura. */
    private static void leaflet(MeshBuilder b, float px, float py, float pz, float dx, float dy, float dz, float len, float w, float[] c0, float[] c1) { leaflet(b, px, py, pz, dx, dy, dz, len, w, c0, c1, 7); }

    private static void leaflet(MeshBuilder b, float px, float py, float pz, float dx, float dy, float dz, float len, float w, float[] c0, float[] c1, int n) {
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        if (n == 1) n = 2;
        float sx = dz, sy = 0, sz = -dx;                                   // di traverso, orizzontale
        float sl = (float) Math.sqrt(sx * sx + sz * sz);
        if (sl < 1e-3f) { sx = 1; sz = 0; sl = 1; }
        sx /= sl; sz /= sl;
        float nx = sy * dz - sz * dy, ny = sz * dx - sx * dz, nzz = sx * dy - sy * dx;
        if (ny < 0) { nx = -nx; ny = -ny; nzz = -nzz; }
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < n; i++) {
                float t0 = i / (float) n, t1 = (i + 1f) / n;
                float w0 = w * (float) Math.sin(PI * Math.pow(t0, 0.75)) * (i % 2 == 0 ? 1f : 0.86f);
                float w1 = w * (float) Math.sin(PI * Math.pow(t1, 0.75)) * ((i + 1) % 2 == 0 ? 1f : 0.86f);
                float fold = 0.35f;                                         // i lembi scendono un poco dalla nervatura
                float ax = px + dx * len * t0, ay = py + dy * len * t0, az = pz + dz * len * t0;
                float bx = px + dx * len * t1, by = py + dy * len * t1, bz = pz + dz * len * t1;
                float ex0 = ax + side * sx * w0 - nx * w0 * fold, ey0 = ay - ny * w0 * fold, ez0 = az + side * sz * w0 - nzz * w0 * fold;
                float ex1 = bx + side * sx * w1 - nx * w1 * fold, ey1 = by - ny * w1 * fold, ez1 = bz + side * sz * w1 - nzz * w1 * fold;
                float nnx = nx + side * sx * fold, nny = ny, nnz = nzz + side * sz * fold;
                b.colorf(c1[0], c1[1], c1[2]); b.vert(ax, ay, az, nnx, nny, nnz, 0, 0); b.vert(bx, by, bz, nnx, nny, nnz, 0, 0);
                b.colorf(c0[0], c0[1], c0[2]); b.vert(ex1, ey1, ez1, nnx, nny, nnz, 0, 0);
                b.colorf(c1[0], c1[1], c1[2]); b.vert(ax, ay, az, nnx, nny, nnz, 0, 0);
                b.colorf(c0[0], c0[1], c0[2]); b.vert(ex1, ey1, ez1, nnx, nny, nnz, 0, 0); b.vert(ex0, ey0, ez0, nnx, nny, nnz, 0, 0);
            }
        }
    }

    /** Fiore di rovo: cinque petali bianco-rosati attorno al ciuffo di stami, rivolto verso (nx,ny,nz). */
    private static void flower(MeshBuilder b, float px, float py, float pz, float nx, float ny, float nz, float r, int seg) {
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= l; ny /= l; nz /= l;
        float ux = -nz, uy = 0, uz = nx;
        float ul = (float) Math.sqrt(ux * ux + uz * uz);
        if (ul < 1e-3f) { ux = 1; uz = 0; ul = 1; }
        ux /= ul; uz /= ul;
        float vx = ny * uz - nz * uy, vy = nz * ux - nx * uz, vz = nx * uy - ny * ux;
        float[] white = rgb(250, 244, 246), pink = rgb(240, 196, 214);
        for (int k = 0; k < 5; k++) {
            float an = k * 2 * PI / 5;
            float cx = (float) Math.cos(an), cy = (float) Math.sin(an);
            float dx = ux * cx + vx * cy, dy = uy * cx + vy * cy, dz = uz * cx + vz * cy;
            leaflet(b, px, py, pz, dx + nx * 0.25f, dy + ny * 0.25f, dz + nz * 0.25f, r, r * 0.45f, white, pink, seg);
        }
        b.colorf(0.86f, 0.82f, 0.4f); b.ellipsoid(px + nx * 0.01f, py + ny * 0.01f, pz + nz * 0.01f, r * 0.3f, r * 0.3f, r * 0.3f, 6, 4);
    }

    /** Cespuglio di rovo selvatico in primavera: polloni arcuati pieni di spine, foglie composte, fiori e more acerbe. */
    /**
     * Cespuglio di rovo. Una massa piena di foglie larghe che si sovrappongono (normali "da sfera": si illumina come un volume solo e
     * non sfarfalla da lontano) e cinque tralci rossi ad arco con spine chiare e grandi: si legge come pericolo anche da venti metri.
     * Leggero abbastanza da usare lo stesso modello a ogni distanza: le versioni semplificate si vedevano cambiare avvicinandosi.
     */
    static Mesh bramble(int seed) {
        MeshBuilder b = new MeshBuilder();
        java.util.Random r = new java.util.Random(31 + seed * 977);
        final float R = 0.47f, H = 0.52f;
        b.color(20, 44, 28);                                             // dentro è buio: tra una foglia e l'altra si vede ombra
        b.ellipsoid(0, H * 0.42f, 0, R * 0.74f, H * 0.47f, R * 0.74f, 10, 6);
        int[] ring = {14, 14, 12, 9, 5};
        float[] lat = {0.04f, 0.34f, 0.66f, 1.0f, 1.32f};
        for (int k = 0; k < ring.length; k++) for (int i = 0; i < ring[k]; i++) {
            float an = (i + 0.5f * (k & 1) + 0.35f * (r.nextFloat() - 0.5f)) * 2 * PI / ring[k], la = lat[k] + 0.12f * (r.nextFloat() - 0.5f);
            float ox = (float) (Math.cos(an) * Math.cos(la)), oy = (float) Math.sin(la), oz = (float) (Math.sin(an) * Math.cos(la));
            float shade = (0.62f + 0.38f * oy) * (0.88f + 0.24f * r.nextFloat());
            boldLeaf(b, ox * R * 0.82f, H * 0.36f + oy * H * 0.56f, oz * R * 0.82f, ox, oy, oz, 0.25f + 0.06f * r.nextFloat(), 0.105f, shade, r.nextFloat() < 0.10f);
        }
        // i tralci: archi che escono da un lato della massa, la scavalcano e rientrano dall'altro, intrecciandosi; due getti liberi
        final float[] caneA = rgb(74, 24, 34), caneB = rgb(142, 50, 50), th0 = rgb(150, 84, 70), th1 = rgb(232, 202, 158), th2 = rgb(255, 244, 218);
        int canes = 8;
        for (int k = 0; k < canes; k++) {
            boolean free = k >= 6;
            float a0 = (k * 0.618f + 0.08f * r.nextFloat()) * 2 * PI, a1 = a0 + (free ? 0.35f : (1.5f + 1.0f * r.nextFloat()) * (k % 2 == 0 ? 1 : -1));
            float l0 = 0.25f + 0.5f * r.nextFloat(), lift = free ? 0.34f : 0.16f + 0.14f * r.nextFloat();
            float sx = (float) Math.cos(a0) * R * 0.75f, sz = (float) Math.sin(a0) * R * 0.75f, ex = (float) Math.cos(a1) * R * (free ? 1.45f : 1.02f), ez = (float) Math.sin(a1) * R * (free ? 1.45f : 1.02f);
            int n = 7;
            float[][] c = new float[n][];
            float[] rr = new float[n];
            for (int i = 0; i < n; i++) {
                float t = i / (n - 1f), x = sx + (ex - sx) * t, z = sz + (ez - sz) * t;
                float q = Math.min(1f, (x * x + z * z) / (R * R * 1.1f)), dome = H * (0.34f + 0.60f * (float) Math.sqrt(1 - q));     // sopra la massa
                float y = dome * (free ? 1f - 0.35f * t : 1f) + lift * (float) Math.sin(PI * Math.min(1f, 0.1f + 0.95f * t)) - (1 - t) * l0 * 0.1f;
                c[i] = new float[] {x, Math.max(0.05f, y), z};
                rr[i] = 0.027f * (1f - 0.5f * t);
            }
            FoeModels.tube(b, c, rr, 5, FoeModels.along(caneA, caneB));
            for (int i = 1; i < n; i++) {
                float[] q = c[i], o = c[i - 1];
                float tx = q[0] - o[0], ty = q[1] - o[1], tz = q[2] - o[2], tl = (float) Math.sqrt(tx * tx + tz * tz) + 1e-3f, sg = (i & 1) == 0 ? 1 : -1;
                float px = -tz / tl * sg, pz = tx / tl * sg;
                FoeModels.quill(b, q[0], q[1], q[2], px * 0.7f - tx * 2.5f, 0.9f - ty * 2.5f, pz * 0.7f - tz * 2.5f, 0.10f, 0.021f, th0, th1, th2);
                if (i % 2 == 0) {                                           // foglie anche sul tralcio
                    float ol = (float) Math.sqrt(px * px + 0.36f + pz * pz);
                    boldLeaf(b, q[0], q[1], q[2], -px / ol, 0.6f / ol, -pz / ol, 0.19f, 0.075f, 1.0f, r.nextFloat() < 0.10f);
                }
            }
        }
        for (int k = 0; k < 2; k++) {                                       // un paio di roselline
            float an = r.nextFloat() * 2 * PI, la = 0.75f + 0.4f * r.nextFloat();
            float ox = (float) (Math.cos(an) * Math.cos(la)), oy = (float) Math.sin(la), oz = (float) (Math.sin(an) * Math.cos(la));
            flower(b, ox * R * 1.02f, H * 0.36f + oy * H * 0.72f, oz * R * 1.02f, ox, oy + 0.4f, oz, 0.10f, 2);
        }
        Mesh m = b.build(-1, false, true);
        m.spec = 0.12f; m.shine = 14f;
        return m;
    }

    /** Foglia larga a rombo con la nervatura in rilievo: nasce in (px, py, pz), si apre in fuori e in basso lungo la massa del cespuglio. */
    private static void boldLeaf(MeshBuilder b, float px, float py, float pz, float ox, float oy, float oz, float len, float w, float shade, boolean young) {
        // direzione: giù lungo la superficie (tangente) più un poco in fuori, come le tegole
        float hx = ox, hz = oz, hl = (float) Math.sqrt(hx * hx + hz * hz);
        if (hl < 0.15f) { hx = 1; hz = 0.3f; hl = 1.04f; }
        hx /= hl; hz /= hl;
        float dx = ox * 0.55f + hx * oy, dy = oy * 0.55f - (float) Math.sqrt(Math.max(0, 1 - oy * oy)) * 0.75f, dz = oz * 0.55f + hz * oy;
        float dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= dl; dy /= dl; dz /= dl;
        float sx = -hz, sz = hx;
        float mx = px + dx * len * 0.45f + ox * 0.035f, my = py + dy * len * 0.45f + oy * 0.035f, mz = pz + dz * len * 0.45f + oz * 0.035f;   // nervatura
        float tx = px + dx * len, ty = py + dy * len, tz = pz + dz * len;
        float[] in = young ? rgb(74, 104, 40) : rgb(24, 62, 38), tip = young ? rgb(150, 176, 74) : rgb(70, 128, 62);
        for (int s = -1; s <= 1; s += 2) {
            float ex = px + dx * len * 0.42f + s * sx * w, ey = py + dy * len * 0.42f, ez = pz + dz * len * 0.42f + s * sz * w;
            float nx = ox + s * sx * 0.45f, ny = oy + 0.25f, nz = oz + s * sz * 0.45f, k = s > 0 ? shade : shade * 0.84f;
            b.colorf(in[0] * k, in[1] * k, in[2] * k); b.vert(px, py, pz, nx, ny, nz, 0, 0);
            b.colorf(tip[0] * k * 0.8f, tip[1] * k * 0.8f, tip[2] * k * 0.8f); b.vert(ex, ey, ez, nx, ny, nz, 0, 0);
            b.colorf(tip[0] * k, tip[1] * k, tip[2] * k); b.vert(mx, my, mz, nx, ny, nz, 0, 0);
            b.vert(mx, my, mz, nx, ny, nz, 0, 0);
            b.colorf(tip[0] * k * 0.8f, tip[1] * k * 0.8f, tip[2] * k * 0.8f); b.vert(ex, ey, ez, nx, ny, nz, 0, 0);
            b.colorf(tip[0] * k * 1.12f, tip[1] * k * 1.12f, tip[2] * k * 1.05f); b.vert(tx, ty, tz, nx, ny, nz, 0, 0);
        }
    }
}
