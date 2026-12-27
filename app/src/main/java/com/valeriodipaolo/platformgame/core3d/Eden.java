package com.valeriodipaolo.platformgame.core3d;

import java.util.Random;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * Il paradiso: i livelli del cielo della storia. Dopo le quattro stagioni e l'incendio il robot è assunto in cielo, e il cielo è un posto
 * gioioso, in festa: si cammina sulle nuvole, tra marmo bianco e oro, fiori, ghirlande, arcobaleni e luce. Niente rocce, notte o bufera.
 * Qui la forma delle nuvole ai lati, la muraglia col portone d'oro in fondo, le cose attorno al sentiero. (Immagini: tools/gen_paradiso.py.)
 */
final class Eden {
    private Eden() {}

    /** Durezza convenzionale che dice allo shader di trattare la superficie come vapore (spec = quanto è gonfia). */
    static final float VAPOR = 400f;
    /** Quanto rosso, verde e blu perde la nuvola dove non ci si regge in piedi: il confine si deve leggere a colpo d'occhio. */
    static final float[] BLUE = {0.66f, 0.46f, 0.08f};

    static final int[] K_TEX = {Img.R3E_CLOUD, Img.R3E_GOLD, Img.R3E_MARBLE, Img.R3E_CLOUD, Img.R3E_CLOUD, Img.R3_BARK,
            Img.R3E_BLOOM, Img.R3D_TUFT, Img.R3_FERN, Img.R3D_FLOWERS, Img.R3E_MARBLE, Img.R3_RAY, Img.R3D_TREE, Img.R3D_FOLIAGE};

    static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    // ------------------------------------------------------------------ nuvole

    /** Cupole di vapore accostate, come la testa di un cavolfiore: 0 negli incavi, 1 in cima. cell = grandezza in metri. */
    static float billow(float x, float z, float cell, int seed) {
        float u = x / cell, v = z / cell, best = 0f;
        int i0 = (int) Math.floor(u), j0 = (int) Math.floor(v);
        for (int i = i0 - 1; i <= i0 + 1; i++) for (int j = j0 - 1; j <= j0 + 1; j++) {
            float r = 0.74f + 0.5f * Scene3D.hash(i, j, seed), dx = u - i - Scene3D.hash(i, j, seed + 1), dz = v - j - Scene3D.hash(i, j, seed + 2), q = 1f - (dx * dx + dz * dz) / (r * r);
            if (q > best) best = q;
        }
        return (float) Math.sqrt(best);
    }

    /** Quota della nuvola ai lati del sentiero: un ciglio di sbuffi, poi la nuvola si gonfia e scende tonda nel mare bianco. d = metri dal bordo. */
    static float height(World3D w, float x, float z, float d) {
        float side = x < 0 ? 40f : 0f, sh = 1.0f + 1.9f * Scene3D.vnoise(z * 0.07f + side, 3.3f, 91);
        sh += (6.0f - sh) * sm((z - w.flagZ + 14f) / 8f);                      // davanti al portone c'è un sagrato
        float u = Math.max(0f, d - sh), y = -0.20f * u - 0.105f * u * u;
        float big = billow(x, z, 3.1f, 501), mid = billow(x, z, 1.35f, 511), small = billow(x, z, 0.6f, 521);
        float puff = 2.1f * (big - 0.50f) + 0.85f * (mid - 0.5f) + 0.20f * (small - 0.5f);
        y += puff * sm((d - 0.05f) / 1.3f) * (0.45f + 0.75f * sm(u / 2f));
        for (float[] c : w.cliffs) {                                          // torri di cumuli di fianco al sentiero
            if (c[2] * x < 0 || z < c[0] - 8f || z > c[1] + 8f) continue;
            float k = sm((z - c[0] + 7f) / 11f) * sm((c[1] + 7f - z) / 11f), v = Math.max(0f, d - 0.9f - 1.2f * Scene3D.vnoise(z * 0.19f + side, 9.1f, 101));
            if (k <= 0) continue;
            float hh = c[3] * (0.55f + 0.75f * billow(z, side, 6.5f, 531));
            float q = hh * (float) Math.sqrt(sm(v / 4.2f)) + (2.0f * (big - 0.5f) + 0.9f * (mid - 0.5f) + 0.25f * (small - 0.5f)) * sm(v / 1.2f) - 1.7f * Math.max(0f, d - 7.5f);
            y += (Math.max(y, q) - y) * k;
        }
        float g = Ridge.gap(w, x, z);
        g += 0.7f * (mid - 0.5f) * sm(g);
        y -= 11f * sm((2.7f - g) / 2.7f) * sm((d + 0.02f) / (0.9f * g + 0.02f));     // accanto a un vuoto la nuvola finisce
        return Math.max(-19f, y);
    }

    /** Luce della nuvola in quel punto: bianca sulle cupole, celeste negli incavi; sul sentiero appena mossa, così resta leggibile. d = metri dal bordo. */
    static void shade(float x, float z, float d, float[] o) {
        float q = 0.42f * billow(x, z, 3.1f, 501) + 0.36f * billow(x, z, 1.35f, 511) + 0.22f * billow(x, z, 0.6f, 521), t = sm((q - 0.36f) / 0.46f), k = 0.35f + 0.65f * sm((d + 0.2f) / 0.8f);
        o[0] = o[1] = o[2] = 1.02f - k * 0.34f * (1 - t);
    }

    // ------------------------------------------------------------------ nemici e festa

    /** Stella d'oro a cinque punte, sfaccettata come un ornamento. */
    static Mesh star() {
        MeshBuilder b = new MeshBuilder();
        b.colorf(1f, 1f, 1f);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 10; i++) {
            float a0 = i * 0.62832f + 1.5708f, a1 = a0 + 0.62832f, r0 = i % 2 == 0 ? 0.55f : 0.24f, r1 = i % 2 == 0 ? 0.24f : 0.55f;
            float x0 = r0 * (float) Math.cos(a0), y0 = r0 * (float) Math.sin(a0), x1 = r1 * (float) Math.cos(a1), y1 = r1 * (float) Math.sin(a1), z = s * 0.20f;
            float nx = y0 * z - y1 * z, ny = x1 * z - x0 * z, nz = x0 * y1 - x1 * y0, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) * Math.signum(nz * s);
            nx /= l; ny /= l; nz /= l;
            b.vert(0, 0, z, nx, ny, nz, 0.5f, 0.5f); b.vert(x0, y0, 0, nx, ny, nz, 0.5f + x0, 0.5f + y0); b.vert(x1, y1, 0, nx, ny, nz, 0.5f + x1, 0.5f + y1);
        }
        Mesh m = b.build(Img.R3E_GOLD, false, true);
        m.spec = 0.95f; m.shine = 26f;
        return m;
    }

    /** Un piccolo sole: globo incandescente (la corona di fiamme la fa corona). */
    static Mesh sun() {
        MeshBuilder b = new MeshBuilder();
        b.colorf(1f, 1f, 1f);
        b.ellipsoid(0, 0, 0, 0.42f, 0.42f, 0.42f, 24, 16);
        for (int i = 0; i < b.n; i += Mesh.STRIDE) { b.d[i + 6] = 0.5f + 1.1f * b.d[i]; b.d[i + 7] = 0.5f + 1.1f * b.d[i + 1]; }      // la trama proiettata di fronte: si vede sempre da lì
        Mesh m = b.build(Img.R3E_SUN, false, true);
        m.castShadow = false;
        return m;
    }

    static void corona(FireFx fx, float t, float x, float y, float z, int q) {
        fx.add(FireFx.SPARK, x, y, z, 2.4f, 2.4f, 0.5f, 0f, 0.22f);
        for (int i = 0; i < 12; i++) {                                                // lingue corte che si staccano dal bordo
            float a = i * 0.5236f + 0.5f * t, u = t * 1.5f + Scene3D.hash(i, q, 601), ag = u - (float) Math.floor(u), r = 0.40f + 0.32f * ag, sz = 0.42f * (1f - 0.6f * ag);
            fx.add(FireFx.FLAME, x + r * (float) Math.cos(a), y + r * (float) Math.sin(a), z, sz, sz * 1.15f, Scene3D.hash(i, q, 602), 0.05f + 0.6f * ag, 0.9f);
        }
    }

    /** Stella cadente: scia di luce e polvere d'oro; toccando la nuvola scoppia in scintille. */
    static void comet(FireFx fx, World3D w, Enemy3 e, int q, float y) {
        float vx = e.lo != 0 ? e.lo : 3.2f, vy = e.hi != 0 ? e.hi : -4.6f, l = (float) Math.sqrt(vx * vx + vy * vy), t = w.time;
        vx /= l; vy /= l;
        fx.add(FireFx.SPARK, e.x, y, e.z, 2.6f, 2.6f, 0.5f, 0f, 0.9f);
        for (int i = 0; i < 22; i++) {
            float ag = (t / 0.7f + Scene3D.hash(i, q, 611)) % 1f, d = 0.3f + 4.6f * ag, h1 = Scene3D.hash(i, q, 612) - 0.5f, h2 = Scene3D.hash(i, q, 613) - 0.5f, sz = 0.52f * (1f - 0.75f * ag);
            fx.add(FireFx.SPARK, e.x - vx * d + h1 * 0.7f * ag, y - vy * d + h2 * 0.7f * ag, e.z + h2 * 0.3f, sz, sz, 0.5f, 0f, 0.95f * (1f - ag));
        }
    }

    static void burst(FireFx fx, Enemy3 e, int q) {
        float a = e.t;
        if (a > 1.2f) return;
        fx.add(FireFx.SPARK, e.x, e.y + 0.4f, e.z, 5f * Math.min(1f, 0.4f + 2f * a), 5f * Math.min(1f, 0.4f + 2f * a), 0.5f, 0f, Math.max(0f, 1f - a / 0.4f));
        for (int i = 0; i < 34; i++) {
            float an = 6.283f * Scene3D.hash(i, q, 621), v = 1.4f + 3.6f * Scene3D.hash(i, q, 622), up = 2.5f + 4f * Scene3D.hash(i, q, 623), yy = e.y + 0.2f + up * a - 5f * a * a, sz = 0.22f * (1f - a / 1.2f);
            if (yy > e.y) fx.add(FireFx.SPARK, e.x + v * a * (float) Math.cos(an), yy, e.z + v * a * (float) Math.sin(an), sz, sz, 0.5f, 0f, 1f - a / 1.2f);
        }
    }

    // ------------------------------------------------------------------ arcobaleni

    /** Dove un arcobaleno scavalca il sentiero: uno ogni novanta metri circa. */
    static void bows(World3D w, Gfx3D g, Mesh[] bow, float[] m) {
        if (bow[0] == null) {
            MeshBuilder b = new MeshBuilder();
            b.quad(-1, 0, 0, 1, 0, 0, 1, 1, 0, -1, 1, 0, 0, 0, -1, 0, 0, 1, 1);
            bow[0] = b.build(Img.R3E_RAINBOW, true, true); bow[0].castShadow = false;
        }
        for (float z = 34f; z < w.flagZ - 20f; z += 88f) {
            float d = z - w.pz;
            if (d < 3f || d > 120f) continue;
            Mat4.setIdentity(m); Mat4.translate(m, 0, -3.2f, z); Mat4.scale(m, 8.6f, 11.5f, 1f);
            g.draw(bow[0], m, 1, 1, 1, 0.72f * sm((d - 3f) / 9f) * sm((120f - d) / 30f), 1);
        }
    }

    // ------------------------------------------------------------------ il portone

    /**
     * La muraglia del paradiso: marmo bianco a perdita d'occhio, più larga e, da vicino, più alta dell'inquadratura, così oltre la porta non si vede niente.
     * Lesene e cornici d'oro le mette gold. Origine al centro della soglia, z in avanti; gy = quota del pavimento davanti.
     */
    static final float WALL_H = 17f, WALL_W = 20f, WALL_Y = -30f;

    static void wall(MeshBuilder b, float gy) {
        final float top = WALL_H + gy;                                                 // la muraglia sale col portone: da vicino non si vede mai oltre
        Random r = new Random(77);
        float y = WALL_Y;
        for (int row = 0; y < top; row++) {
            float h = y < gy - 4f ? 1.72f : y < gy + 6f ? 0.86f : 1.5f, x = -WALL_W - (row % 2) * 0.8f;
            while (x < WALL_W) {
                float wd = y > gy - 4f && y < gy + 6f && Math.abs(x) < 14f ? 1.6f : 3.2f, xa = Math.max(-WALL_W, x), xb = Math.min(WALL_W, x + wd);
                boolean door = y < gy + 3.7f && y + h > gy + 0.05f;
                float[][] parts = !door || xa >= 1.3f || xb <= -1.3f ? new float[][] {{xa, xb}} : new float[][] {{xa, -1.3f}, {1.3f, xb}};
                for (float[] p : parts) {
                    float q = p[1] - p[0];
                    if (q < 0.06f) continue;
                    float t = 0.94f + 0.07f * r.nextFloat();
                    b.colorf(t, t * 0.995f, t * 0.985f);
                    if (Math.abs(x) < 14f && y < gy + 9f && y > gy - 4f) b.roundBox((p[0] + p[1]) / 2, y + h / 2, 0.5f, q * 0.992f, h * 0.988f, 0.9f, 0.035f, 32, 1);
                    else b.box((p[0] + p[1]) / 2, y + h / 2, 0.5f, q * 0.994f, h * 0.99f, 0.9f);
                }
                x += wd;
            }
            y += h;
        }
        b.colorf(0.62f, 0.62f, 0.66f);                                              // dietro ai conci un muro pieno: nessuna fessura
        b.box(-WALL_W / 2 - 0.65f, (top + WALL_Y) / 2, 0.75f, WALL_W - 1.3f, top - WALL_Y, 0.5f);
        b.box(WALL_W / 2 + 0.65f, (top + WALL_Y) / 2, 0.75f, WALL_W - 1.3f, top - WALL_Y, 0.5f);
        for (int sd = -1; sd <= 1; sd += 2) {                                        // il palazzo finisce con due torri tonde: larga fino all'orizzonte, da lontano la facciata era una parete color crema al posto del cielo
            b.colorf(0.97f, 0.965f, 0.955f); b.cylinder(sd * (WALL_W + 1.2f), WALL_Y, top + 3f, 0.4f, 2.9f, 2.6f, 28, true, false);
            for (int k = 0; k < 9; k++) { float a = 3.14159f + (k - 4) * 0.36f; b.box(sd * (WALL_W + 1.2f) + 2.72f * (float) Math.sin(a), top + 3.5f, 0.4f + 2.72f * (float) Math.cos(a), 0.55f, 1.0f, 0.5f); }
        }
        b.box(0, (gy + 3.6f + top) / 2, 0.75f, 2.7f, top - gy - 3.6f, 0.5f);
        b.box(0, (gy - 9f) / 2, 0.75f, 2.7f, gy + 9f, 0.5f);
        b.colorf(0.5f, 0.49f, 0.47f);                                               // il corridoio dietro i battenti
        b.box(-1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f); b.box(1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f);
        b.box(0, gy + 3.75f, 3.2f, 2.9f, 0.3f, 6.4f); b.box(0, gy + 0.02f, 3.0f, 2.9f, 0.1f, 6.8f);      // la soglia sta sopra la nuvola, che sennò spuntava a chiazze dal marmo
        for (int sd = -1; sd <= 1; sd += 2) {                                       // lesene, e le due grandi colonne del portale
            for (int k = 0; k < 3; k++) { float x = sd * (5.4f + 6.2f * k); b.colorf(1f, 0.995f, 0.985f); b.box(x, (top + WALL_Y) / 2, -0.05f, 1.5f, top - WALL_Y, 0.5f); }
            column(b, sd * 2.45f, gy - 0.05f, -1.35f, 0.42f, 5.2f);
        }
        b.colorf(1f, 0.995f, 0.985f);
        b.roundBox(0, gy + 6.0f, -0.9f, 6.4f, 0.7f, 1.9f, 0.05f, 63, 1);               // architrave
        for (int i = 0; i < 9; i++) { float hw = 3.35f - i * 0.36f; b.box(0, gy + 6.5f + i * 0.2f, -0.85f, hw * 2f, 0.205f, 1.5f); }      // timpano
        for (int k = 0; k < 4; k++) b.roundBox(0, gy - 0.04f - 0.18f * k, -1.6f - 0.35f * k, 7.2f + 0.7f * k, 0.2f, 1.6f + 0.7f * k, 0.03f, 63, 1);
    }

    /** L'oro della muraglia: cornici, capitelli, stipite, raggiera sul timpano, sfere in cima alle colonne. */
    static void gold(MeshBuilder b, float gy) {
        final float top = WALL_H + gy;
        b.colorf(1f, 1f, 1f);
        for (float y : new float[] {gy + 9.2f, gy + 9.9f, top}) b.box(0, y, -0.12f, 2f * WALL_W, y > gy + 12f ? 0.5f : 0.24f, 0.72f);
        for (int sd = -1; sd <= 1; sd += 2) {
            capital(b, sd * 2.45f, gy + 5.1f, -1.35f, 0.42f);
            b.cylinder(sd * (WALL_W + 1.2f), top + 2.6f, top + 3.0f, 0.4f, 2.95f, 2.95f, 28, true, true); b.cylinder(sd * (WALL_W + 1.2f), top + 3.0f, top + 8.5f, 0.4f, 2.3f, 0.02f, 28, false, false);      // le torri d'angolo
            b.box(sd * 1.42f, gy + 1.85f, -0.02f, 0.22f, 3.9f, 0.5f);
            for (int k = 0; k < 3; k++) { float x = sd * (5.4f + 6.2f * k); b.box(x, gy + 8.6f, -0.18f, 1.8f, 0.7f, 0.8f); b.box(x, -0.1f, -0.18f, 1.8f, 0.5f, 0.8f); }
        }
        b.box(0, gy + 3.75f, -0.02f, 3.06f, 0.24f, 0.5f);
        b.box(0, gy + 5.72f, -0.95f, 6.6f, 0.12f, 2.0f); b.box(0, gy + 6.36f, -0.95f, 6.7f, 0.12f, 2.05f);
        for (int i = 0; i < 24; i++) {                                                // raggiera
            float a = i * 6.2832f / 24, l = i % 2 == 0 ? 0.72f : 0.50f, ca = (float) Math.cos(a), sa = (float) Math.sin(a), px = -sa * 0.05f, py = ca * 0.05f, cy = gy + 7.15f, z = -1.66f;
            b.quad(0.2f * ca - px, cy + 0.2f * sa - py, z, l * ca, cy + l * sa, z + 0.02f, l * ca, cy + l * sa, z + 0.02f, 0.2f * ca + px, cy + 0.2f * sa + py, z, 0, 0, -1, 0, 0, 1, 1);
        }
        b.ellipsoid(0, gy + 7.15f, -1.62f, 0.27f, 0.27f, 0.12f, 20, 12);
    }

    /** Colonna scanalata intera, di marmo: base, fusto rastremato. */
    static void column(MeshBuilder b, float x, float y, float z, float rad, float h) {
        b.colorf(1f, 0.995f, 0.985f);
        b.roundBox(x, y + 0.10f, z, rad * 2.9f, 0.24f, rad * 2.9f, 0.03f, 63, 1);
        b.cylinder(x, y + 0.2f, y + 0.36f, z, rad * 1.32f, rad * 1.18f, 24, true, false);
        final int seg = 40, rows = 7;
        for (int i = 0; i < rows; i++) for (int j = 0; j < seg; j++) for (int[] q : new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 0}, {1, 1}, {1, 0}}) {
            float v = (i + q[0]) / (float) rows, a = (j + q[1]) * 6.2832f / seg, r = rad * (1f - 0.16f * v * v) * ((j + q[1]) % 2 == 0 ? 1f : 0.925f), am = (j + 0.5f) * 6.2832f / seg, tw = j % 2 == 0 ? 0.42f : -0.42f;
            float t = i == 0 && q[0] == 0 ? 0.8f : 1f;
            b.colorf(t, t * 0.995f, t * 0.985f);
            b.vert(x + r * (float) Math.cos(a), y + 0.34f + (h - 0.34f) * v, z + r * (float) Math.sin(a), (float) Math.cos(am + tw), 0, (float) Math.sin(am + tw), a * 0.25f, v * h * 0.4f);
        }
    }

    /** Capitello d'oro: collarino, campana di foglie, abaco. */
    static void capital(MeshBuilder b, float x, float y, float z, float rad) {
        b.colorf(1f, 1f, 1f);
        b.cylinder(x, y - 0.05f, y + 0.04f, z, rad * 0.98f, rad * 0.98f, 20, true, true);
        b.cylinder(x, y + 0.02f, y + rad * 1.05f, z, rad * 0.84f, rad * 1.30f, 20, false, false);
        for (int k = 0; k < 8; k++) { float a = k * 0.7854f; b.ellipsoid(x + rad * 1.22f * (float) Math.cos(a), y + rad * 0.92f, z + rad * 1.22f * (float) Math.sin(a), rad * 0.24f, rad * 0.26f, rad * 0.24f, 8, 6); }
        b.roundBox(x, y + rad * 1.18f, z, rad * 2.8f, rad * 0.28f, rad * 2.8f, 0.03f, 63, 1);
    }

    /** Battente: lastra bianca con riquadri e pomo d'oro (la trama è l'oro; il bianco viene dal colore). Cardine sull'origine, verso x positivo. */
    static void door(MeshBuilder b) {
        b.colorf(1f, 1f, 1f);
        b.box(0.64f, 1.8f, 0, 1.4f, 3.9f, 0.10f);
        for (int k = 0; k < 3; k++) for (int s = -1; s <= 1; s += 2) {
            float y = 0.75f + k * 1.15f;
            b.colorf(0.72f, 0.70f, 0.66f); b.box(0.64f, y, s * 0.055f, 0.98f, 0.92f, 0.02f);
            b.colorf(1.15f, 1.12f, 1.0f); b.ellipsoid(0.64f, y, s * 0.06f, 0.30f, 0.30f, 0.06f, 16, 8);
        }
        b.ellipsoid(1.18f, 1.75f, -0.13f, 0.09f, 0.09f, 0.09f, 12, 8);
    }

    // ------------------------------------------------------------------ attorno al sentiero

    /** Colonne intere a due a due, lungo i lati: le stesse che si toccano. {COLUMN, x, y, z, raggio, altezza, seme}. */
    static void place(SkyProps p, World3D w, Flank f) {
        for (float z = 7f; z < w.flagZ - 6f; z += 14f) for (int side = -1; side <= 1; side += 2) {
            float x = side * (w.HALF + 1.05f);
            if (Ridge.gap(w, x, z) < 1.8f || Ridge.cliffK(w, x, z) > 0.2f) continue;
            float y = f.y(x, z);
            p.pieces.add(new float[] {SkyProps.COLUMN, x, y, z, 0.24f, 2.9f, 0});
            p.solids.add(new Solid(Solid.BOX, x, z, y - 0.6f, y + 0.24f, 0.36f, 0.36f, 0));
            p.solids.add(new Solid(Solid.CYL, x, z, y - 0.6f, y + 3.35f, 0.27f, 0, 0));
        }
    }

    /** Disegna le colonne col capitello, la ghirlanda di fiori che le unisce, le aiuole che fioriscono sulla nuvola. */
    static void scatter(Scene3D s, World3D w, int z0, int z1) {
        float[][] last = new float[2][];
        for (float[] p : w.props.pieces) {
            if (p[0] != SkyProps.COLUMN) continue;
            float x = p[1], z = p[3], y = s.meshAt(x, z) - 0.1f, top = y + p[5];
            column(s.mb(Scene3D.K_STONE, z), x, y, z, p[4], p[5]);
            capital(s.mb(Scene3D.K_DIRT, z), x, top, z, p[4]);
            int sd = x < 0 ? 0 : 1;
            if (last[sd] != null && z - last[sd][2] < 15f) garland(s, last[sd][0], last[sd][1], last[sd][2], x, top + 0.18f, z, 31 + (int) z);
            last[sd] = new float[] {x, top + 0.18f, z};
        }
        Random r = new Random(23);
        for (float z = z0 + 6f; z < Math.min(z1, w.flagZ - 2f); z += 2.6f + 3.4f * r.nextFloat()) for (int side = -1; side <= 1; side += 2) {      // aiuole
            if (r.nextFloat() < 0.35f) continue;
            float cx = side * (w.HALF + 0.5f + 2.4f * r.nextFloat()), cz = z + r.nextFloat(), rad = 0.35f + 0.55f * r.nextFloat();
            if (Ridge.gap(w, cx, cz) < 1.2f || Ridge.cliffK(w, cx, cz) > 0.3f) continue;
            int n = Math.round(26 * rad);
            for (int i = 0; i < n; i++) {
                float a = 6.283f * r.nextFloat(), q = rad * (float) Math.sqrt(r.nextFloat()), x = cx + q * (float) Math.cos(a), zz = cz + q * (float) Math.sin(a), y = s.meshAt(x, zz);
                if (Math.abs(x) < w.HALF + 0.1f || y < -2f) continue;
                s.tuft(i % 3 == 0 ? Scene3D.K_TUFT : Scene3D.K_FLOWER, x, y - 0.03f, zz, 0.26f + 0.20f * r.nextFloat(), 3, 0.3f, r);
            }
        }
    }

    // ------------------------------------------------------------------ isole di nuvola

    /** Il piano di un'isola: la stessa forma che si calpesta (SkyfallScene.capY), di vapore. size = quanto sarà ingrandita (il rilievo resta in metri). */
    static Mesh isleTop(int seed, float size) { return vapor(SkyfallScene.capMesh(seed), size, 0.55f); }

    /** Il corpo: la forma che si tocca, gonfiata di sbuffi tondi tutt'attorno, più piccoli verso il basso. Le isole grandi ne hanno di più e più fitti; far = versione leggera per quando è lontana. */
    static Mesh isleBody(int seed, float size, boolean far) {
        boolean big = size > 3f;
        MeshBuilder b = SkyfallScene.rockMesh(seed);
        for (int i = 0; i < b.n; i += Mesh.STRIDE) {                                    // niente sfaccettature: è vapore
            float x = b.d[i], y = b.d[i + 1], z = b.d[i + 2], ny = -0.45f - 0.35f * Math.max(0f, -y), l = (float) Math.sqrt(x * x + ny * ny + z * z) + 1e-4f, t = 0.92f + 0.10f * y;
            b.d[i + 3] = x / l; b.d[i + 4] = ny / l; b.d[i + 5] = z / l; b.d[i + 8] = b.d[i + 9] = b.d[i + 10] = t;
        }
        Random r = new Random(seed);
        int rings = big ? 7 : 4;
        for (int ring = 0; ring < rings; ring++) {
            int n = big ? 24 - 3 * ring : 16 - 3 * ring;
            float v = ring / (float) rings;
            for (int i = 0; i < n; i++) {
                float a = 6.2832f * (i + 0.5f * ring + 0.45f * r.nextFloat()) / n, R = SkyfallScene.rim(a, seed), k = (big ? 0.21f - 0.07f * v : 0.27f - 0.10f * v) * (0.70f + 0.65f * r.nextFloat());
                float q = R * (big ? 0.93f - 0.72f * v * v - 0.10f * v : 0.89f - 0.72f * v), x = q * (float) Math.cos(a), z = q * (float) Math.sin(a), top = SkyfallScene.capY(x, z, seed);
                float y = ring == 0 ? top - k * 0.80f : top - 0.30f - (big ? 1.35f : 1.26f) * (v - 1f / rings) - 0.12f * r.nextFloat(), t = 1.0f - 0.36f * v;
                b.colorf(t, t, t);
                b.ellipsoid(x, y, z, k, k * 0.78f, k, far ? 6 : big ? 8 : 10, far ? 4 : big ? 5 : 6);
            }
        }
        return vapor(b, size, 0.9f);
    }

    /** Una nuvoletta da cui pende qualcosa: solo sbuffi, base piatta; larga circa due metri. */
    static Mesh puff(int seed) {
        MeshBuilder b = new MeshBuilder();
        Random r = new Random(seed);
        for (int i = 0; i < 26; i++) {
            float a = i * 2.39996f, q = (float) Math.sqrt((i + 0.5f) / 26f), k = (0.36f - 0.15f * q) * (0.85f + 0.35f * r.nextFloat()), y = 0.42f * (1f - q * q) * (0.4f + 0.6f * r.nextFloat()), t = 0.92f + 0.12f * y;
            b.colorf(t, t, t);
            b.ellipsoid(0.95f * q * (float) Math.cos(a), y, 0.62f * q * (float) Math.sin(a), k, k * 0.80f, k, 14, 10);
        }
        return vapor(b, 1.2f, 0.8f);
    }

    private static Mesh vapor(MeshBuilder b, float size, float puff) {
        b.worldUV();
        for (int i = 0; i < b.n; i += Mesh.STRIDE) { b.d[i + 6] *= size; b.d[i + 7] *= size; }
        Mesh m = b.build(Img.R3E_CLOUD, false, true);
        m.spec = puff; m.shine = VAPOR;
        return m;
    }

    // ------------------------------------------------------------------ fontane

    /** Fontana: vasca rotonda di marmo con l'orlo d'oro, uno stelo, una coppa in alto. k = raggio della vasca. */
    static void fountain(Scene3D s, float x, float y, float z, float k) {
        MeshBuilder b = s.mb(Scene3D.K_STONE, z), g = s.mb(Scene3D.K_DIRT, z), a = s.mb(Scene3D.K_GLOW, z);
        b.colorf(1f, 0.995f, 0.985f);
        b.cylinder(x, y - 0.5f, y + 0.10f, z, k * 1.12f, k * 1.12f, 36, true, false);
        b.cylinder(x, y + 0.10f, y + 0.52f, z, k * 0.88f, k * 1.0f, 36, false, false);
        b.cylinder(x, y + 0.50f, y + 1.45f, z, k * 0.17f, k * 0.12f, 20, false, false);
        b.cylinder(x, y + 1.42f, y + 1.68f, z, k * 0.12f, k * 0.44f, 28, false, false);
        g.colorf(1f, 1f, 1f);
        ringOf(g, x, y + 0.55f, z, k * 0.97f, 0.065f); ringOf(g, x, y + 1.69f, z, k * 0.43f, 0.035f); ringOf(g, x, y + 0.62f, z, k * 0.19f, 0.05f);
        g.ellipsoid(x, y + 1.80f, z, 0.10f, 0.13f, 0.10f, 12, 8);
        a.colorf(0.42f, 0.74f, 0.90f);
        a.cylinder(x, y + 0.40f, y + 0.47f, z, k * 0.94f, k * 0.94f, 32, true, false); a.cylinder(x, y + 1.6f, y + 1.66f, z, k * 0.41f, k * 0.41f, 24, true, false);
    }

    private static void ringOf(MeshBuilder b, float x, float y, float z, float r, float t) {
        final int n = 32;
        for (int i = 0; i < n; i++) { float a = i * 6.2832f / n, c = a + 6.2832f / n; FoeModels.tube(b, x + r * (float) Math.cos(a), y, z + r * (float) Math.sin(a), x + r * (float) Math.cos(c), y, z + r * (float) Math.sin(c), t, t, 7, FoeModels.flat(new float[] {1f, 1f, 1f})); }
    }

    /** L'acqua: uno zampillo in alto, il velo che cade dalla coppa, gli spruzzi nella vasca. */
    static void water(FireFx fx, float t, float x, float y, float z, float k, int q) {
        for (int i = 0; i < 26; i++) {
            float u = t * 1.05f + i / 26f, c = (float) Math.floor(u), ag = u - c, an = 6.2832f * Scene3D.hash(i, (int) c, 641), v = 0.42f + 0.25f * Scene3D.hash(i, (int) c, 642), d = v * ag, yy = y + 1.8f + 3.6f * ag - 4.4f * ag * ag;
            fx.add(FireFx.SPARK, x + d * (float) Math.cos(an), yy, z + d * (float) Math.sin(an), 0.07f, 0.24f, 0.5f, 0f, 0.55f);
        }
        for (int i = 0; i < 40; i++) {
            float u = t * 1.6f + Scene3D.hash(i, q, 643), ag = u - (float) Math.floor(u), an = i * 0.157f, r = k * (0.45f + 0.16f * ag), yy = y + 1.66f - 1.2f * ag * ag;
            fx.add(FireFx.SPARK, x + r * (float) Math.cos(an), yy, z + r * (float) Math.sin(an), 0.07f, 0.34f, 0.5f, 0f, 0.42f);
        }
        for (int i = 0; i < 6; i++) { float u = t * 0.8f + i / 6f, ag = u - (float) Math.floor(u), an = i * 1.9f; fx.add(FireFx.MIST, x + 0.55f * k * (float) Math.cos(an), y + 0.55f + 0.35f * ag, z + 0.55f * k * (float) Math.sin(an), 0.55f, 0.35f, i * 0.17f, 0.3f + 0.4f * ag, 0.5f * (1f - ag)); }
    }

    private static final float[][] BLOOM = {{1.0f, 0.42f, 0.55f}, {1.0f, 0.95f, 0.92f}, {1.0f, 0.78f, 0.30f}, {0.98f, 0.62f, 0.78f}, {0.62f, 0.55f, 0.98f}};

    /** Ghirlanda: foglie e fiori lungo una catenaria. */
    static void garland(Scene3D s, float x0, float y0, float z0, float x1, float y1, float z1, int seed) {
        Random r = new Random(seed);
        float len = (float) Math.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0));
        int n = Math.round(len / 0.13f);
        float px = x0, py = y0, pz = z0;
        for (int i = 1; i <= n; i++) {
            float t = i / (float) n, x = x0 + (x1 - x0) * t, z = z0 + (z1 - z0) * t, y = y0 + (y1 - y0) * t - 0.95f * 4f * t * (1 - t);
            MeshBuilder b = s.mb(Scene3D.K_PROP, z);
            if (i % 3 == 0) { FoeModels.tube(b, px, py, pz, x, y, z, 0.035f, 0.035f, 5, FoeModels.flat(new float[] {0.16f, 0.36f, 0.12f})); px = x; py = y; pz = z; }
            float a = 6.283f * r.nextFloat(), q = 0.05f + 0.05f * r.nextFloat(), fx = x + q * (float) Math.cos(a), fy = y + q * (float) Math.sin(a);
            if (i % 2 == 0) { float g = 0.75f + 0.5f * r.nextFloat(); b.colorf(0.24f * g, 0.50f * g, 0.16f * g); float q2 = 6.283f * r.nextFloat(), lx = 0.14f * (float) Math.cos(q2), lz = 0.09f * (float) Math.sin(q2), ly = 0.05f * (r.nextFloat() - 0.6f); for (float[] v : new float[][] {{-1, 0}, {0, 1}, {1, 0}, {-1, 0}, {1, 0}, {0, -1}}) b.vert(fx + v[0] * lx - v[1] * lz * 0.6f, fy + v[0] * ly + v[1] * 0.05f, z + v[0] * lz + v[1] * lx * 0.4f, 0, 0.8f, -0.6f, 0.5f, 0.5f); }
            else { float[] c = BLOOM[r.nextInt(BLOOM.length)]; flower(b, fx, fy, z - 0.05f, 0.095f + 0.05f * r.nextFloat(), c, r); }
        }
    }

    /** Un fiore piccolo, rivolto a chi arriva: cinque petali appena concavi attorno a un bottone giallo. Pochi triangoli: ce ne sono migliaia. */
    static void flower(MeshBuilder b, float x, float y, float z, float k, float[] c, Random r) {
        float a0 = 6.283f * r.nextFloat(), t = 0.9f + 0.2f * r.nextFloat();
        for (int i = 0; i < 5; i++) {
            float a = a0 + i * 1.2566f, ca = (float) Math.cos(a), sa = (float) Math.sin(a), q = 1.45f * k, wd = 0.60f * k;
            float[][] p = {{x, y}, {x + 0.62f * q * ca - wd * sa, y + 0.62f * q * sa + wd * ca}, {x + q * ca - 0.45f * wd * sa, y + q * sa + 0.45f * wd * ca}, {x + q * ca + 0.45f * wd * sa, y + q * sa - 0.45f * wd * ca}, {x + 0.62f * q * ca + wd * sa, y + 0.62f * q * sa - wd * ca}};
            for (int j = 1; j < 4; j++) for (int v : new int[] {0, j, j + 1}) {
                float g = v == 0 ? 0.72f * t : t;
                b.colorf(c[0] * g, c[1] * g, c[2] * g);
                b.vert(p[v][0], p[v][1], z + (v == 0 ? 0f : -0.25f * k), 0.35f * ca, 0.55f + 0.35f * sa, -0.75f, 0.5f, 0.5f);
            }
        }
        b.colorf(1f, 0.82f, 0.22f);
        for (int j = 0; j < 4; j++) for (int v = 0; v < 3; v++) { float a = v == 0 ? 0 : (j + v - 1) * 1.5708f, q = v == 0 ? 0f : 0.36f * k; b.vert(x + q * (float) Math.cos(a), y + q * (float) Math.sin(a), z - (v == 0 ? 0.35f : 0.16f) * k, 0, 0.6f, -0.8f, 0.5f, 0.5f); }
    }
}
