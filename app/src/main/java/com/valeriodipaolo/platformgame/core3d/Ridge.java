package com.valeriodipaolo.platformgame.core3d;

import java.util.Random;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * Il mondo del cielo: una cresta di roccia e pascolo d'alta quota che emerge da un mare di nuvole, al tramonto. Qui ci sono la forma
 * dei fianchi, il mare e i cumuli (immagini di nuvole volumetriche, tools/gen_nubi.py), gli spuntoni, l'erba e le rovine.
 * Percorso, vuoti e collisioni non c'entrano: li decide il livello.
 */
final class Ridge {
    /** Quota del mare di nuvole. */
    static final float SEA = -8.5f;
    static float sea(World3D w, float z) { return w.wood ? Wood.lake(w, z) - 0.9f : SEA; }
    /** Valore di Mesh.shine: lo shader proietta la trama dai tre assi. */
    static final float TRIPLANAR = 1000f;
    /** Metri coperti da una ripetizione dell'immagine del mare. */
    private static final float TILE = 56f;
    private final Scene3D s;
    private Mesh sea, cumuli;

    Ridge(Scene3D s) { this.s = s; }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    private static float ridge(float x, float z, int seed) { return 1f - Math.abs(2f * Scene3D.vnoise(x, z, seed) - 1f); }

    /** Quanto è lontana lungo z la prima casella vuota sul bordo del lato di x: davanti ai vuoti i fianchi si aprono e passa la nuvola. */
    static float gap(World3D w, float x, float z) {
        int xi = x < 0 ? 0 : w.W - 1, zi = (int) Math.floor(z);
        float best = 9f;
        for (int q = zi - 3; q <= zi + 3; q++) if (Scene3D.vis(w, xi, q) == World3D.PIT) best = Math.min(best, Math.max(0f, Math.max(q - z, z - q - 1)));
        return best;
    }

    /** Quota dei fianchi: spalla erbosa di larghezza variabile, poi giù a balze rocciose fin dentro le nuvole. d = metri dal bordo. */
    static float height(World3D w, float x, float z, float d) {
        if (w.eden) return Eden.height(w, x, z, d);
        if (w.wood && w.alp == 0) return Wood.height(w, x, z, d);
        float side = x < 0 ? 40f : 0f;
        float sh = 0.5f + 2.6f * Scene3D.vnoise(z * 0.07f + side, 3.3f, 91), u = Math.max(0f, d - sh);
        int fl0 = w.flagZ;
        sh += (3.4f - sh) * sm((z - fl0 + 9f) / 5f);                       // davanti al tempio d'arrivo c'è un piazzale
        float slope = 0.75f + 0.75f * Scene3D.vnoise(z * 0.05f + side, 7.7f, 92);
        float y = -slope * u * (1f + 0.035f * u);
        float crag = 1.5f * (ridge(x * 0.34f, z * 0.30f, 93) - 0.55f) + 0.75f * (ridge(x * 0.85f, z * 0.8f, 94) - 0.55f) + 0.28f * (ridge(x * 2.1f, z * 2.0f, 95) - 0.5f);
        y += crag * sm((d - 0.35f) / 2.6f) * (u > 0 ? 1.25f : 0.55f);
        float t = y / 1.35f, fl = (float) Math.floor(t);                  // balze: gradoni di strati spezzati
        y += (1.35f * (fl + sm((t - fl - 0.22f) / 0.56f)) - y) * 0.65f * sm(u / 1.5f);
        float g = gap(w, x, z);
        // accanto a un vuoto il fianco non c'è: sprofonda nelle nuvole già dal bordo; dove il sentiero riprende, risale a scarpata
        g += 0.9f * (Scene3D.vnoise(x * 0.8f, z * 0.8f, 98) - 0.5f) * sm(g);
        y -= (w.alp > 0 ? 42f : 11f) * sm((2.7f - g) / 2.7f) * sm((d + 0.02f) / (0.9f * g + 0.02f));
        float e0 = w.sheer ? edge(w, x, z) : 0f, near = 0f;
        for (float[] c : w.cliffs) {                                       // pareti: la montagna sale a picco di fianco al sentiero
            if (c[2] * x < 0 || z < c[0] - 7f || z > c[1] + 7f) continue;
            float k = sm((z - c[0] + 6f) / 9f) * sm((c[1] + 6f - z) / 9f);
            if (k <= 0) continue; near = Math.max(near, k);
            float foot = 0.30f + 0.8f * Scene3D.vnoise(z * 0.23f + side, 9.1f, 101) + 1.1f * (1f - ridge(z * 0.31f + side, 4.4f, 107)) * Scene3D.vnoise(z * 0.11f + side, 1.4f, 108), v = Math.max(0f, d - foot);
            float hh = c[3] * (0.62f + 0.62f * Scene3D.vnoise(z * 0.10f + side, 5.5f, 102));
            float rise = hh * sm(v / (1.5f + 1.6f * Scene3D.vnoise(z * 0.17f + side, 2.2f, 103)));
            float rock = 2.6f * (ridge(x * 0.45f, z * 0.42f, 104) - 0.5f) + 1.9f * (ridge(x * 0.95f, z * 0.90f, 105) - 0.5f) + 0.9f * (ridge(x * 2.1f, z * 1.9f, 106) - 0.5f);
            float q = rise + rock * sm(v / 1.3f);
            float tt = q / 1.7f, ff = (float) Math.floor(tt);                  // cenge
            q += (1.7f * (ff + sm((tt - ff - 0.3f) / 0.5f)) - q) * 0.55f * sm(v / 1.2f);
            q -= 1.9f * Math.max(0f, d - 7f);                               // dietro la cima scende di nuovo nelle nuvole
            q -= 12f * sm((2.4f - g) / 2.4f) * sm((d + 0.02f) / (0.9f * g + 0.02f)) * (1f - sm((d - 0.5f) / 1.3f));   // accanto a un vuoto la parete sale dal fondo
            // il sentiero che sale lungo la parete è appoggiato alla montagna: niente fossato tra i due
            float e = edge(w, x, z);
            if (e > 0f) q = Math.max(q, e - (0.10f + 0.22f * Scene3D.vnoise(x * 1.3f, z * 1.3f, 109)) * sm((d - 0.2f) / 0.9f) + 0.9f * sm((d - 1.0f) / 2f) * Scene3D.vnoise(z * 0.6f, 2f, 110) - 9f * Math.max(0f, d - 5f));
            y += (q - y) * k;
        }
        if (e0 >= 2f) {                                                    // accanto a un tratto rialzato non resta mai un corridoio ai suoi piedi: o la montagna ci si appoggia, o c'è il vuoto
            float lean = sm((near - 0.35f) / 0.2f);
            if (lean > 0f) y = Math.max(y, e0 - 60f * (1f - lean) - (0.10f + 0.22f * Scene3D.vnoise(x * 1.3f, z * 1.3f, 109)) * sm((d - 0.2f) / 0.9f) - 9f * Math.max(0f, d - 5f));
            y -= 42f * (1f - lean) * sm((d + 0.02f) / 0.37f);
        }
        return Math.max(w.alp > 0 ? Wood.lake(w, z) - 3f : -19f, y);
    }

    /** Quota della corsia di bordo in z (tra due caselle, la più bassa); 0 se è a terra o c'è il vuoto. */
    private static float edge(World3D w, float x, float z) {
        int xi = x < 0 ? 0 : w.W - 1, a = (int) Math.floor(z - 0.01f), b = (int) Math.floor(z + 0.01f), ha = Scene3D.vis(w, xi, a), hb = Scene3D.vis(w, xi, b);
        return ha == World3D.PIT || hb == World3D.PIT ? 0f : Math.max(0, Math.min(ha, hb));
    }

    /** Quanto è vicina una parete su quel lato (0 = nessuna, 1 = in piena parete): lì niente colonne né ciuffi in piedi sul vuoto. */
    static float cliffK(World3D w, float x, float z) {
        float m = 0f;
        for (float[] c : w.cliffs) if (c[2] * x > 0) m = Math.max(m, sm((z - c[0] + 6f) / 9f) * sm((c[1] + 6f - z) / 9f));
        return m;
    }

    void build(World3D w, int z0, int z1) {
        if (w.wood) { s.wood.build(w, z0, z1); return; }
        MeshBuilder b = new MeshBuilder();
        // il mare: un rettangolo enorme; la trama è ancorata al mondo, quindi scorre mentre si corre
        final float x0 = -520f, x1 = 520f, za = z0 - 60f, zb = z1 + 700f;
        for (float z = za; z < zb; z += 40f) for (float x = x0; x < x1; x += 80f)
            b.quad(x, SEA, z, x + 80f, SEA, z, x + 80f, SEA, z + 40f, x, SEA, z + 40f, 0, 1, 0, x / TILE, -(z + 40f) / (TILE * 0.62f), (x + 80f) / TILE, -z / (TILE * 0.62f));
        sea = b.build(w.eden ? Img.R3E_SEA : Img.R3H_SEA, false, true);
        sea.spec = FireFx.CLOUDS; sea.shine = 0.0026f; sea.castShadow = false; sea.noBend = true;
        // i cumuli: dal più lontano al più vicino, così si coprono nell'ordine giusto senza riordinarli a ogni fotogramma
        b = new MeshBuilder();
        Random r = new Random(41);
        final float cp = (float) Math.cos(0.30f), sp = (float) Math.sin(0.30f);
        for (float z = z1 + 330f; z > z0 - 10f; z -= 5f + 5f * r.nextFloat()) {
            boolean far = z > z1 + 60f;
            for (int side = -1; side <= 1; side += 2) {
                if (r.nextFloat() < 0.25f) continue;
                float k = r.nextFloat(), size = 9f + 20f * r.nextFloat() * (0.35f + k), x = side * (size * 0.38f + 8f + 110f * k * k);
                if (far && r.nextFloat() < 0.4f) x *= 0.5f;                 // oltre la fine del livello anche al centro
                int cell = r.nextInt(4);
                boolean flip = r.nextBoolean();
                float u0 = (cell % 2) * 0.5f + 0.002f, u1 = u0 + 0.496f, v0 = (cell / 2) * 0.5f + 0.002f, v1 = v0 + 0.496f;
                if (flip) { float q = u0; u0 = u1; u1 = q; }
                x += s.turnAt(z);                                          // seguono le curve: il sentiero non ci passa mai attraverso
                float y = SEA + 0.05f, hw = size * 0.5f, ty = y + size * 0.66f * cp, tz = z + size * 0.66f * sp, c = 0.92f + 0.12f * r.nextFloat();
                puff(b, x, y, z, hw, ty, tz, c, u0, v0, u1, v1);
                // brandelli di nuvola addosso alla roccia: nascondono dove il fianco entra nel mare
                for (int k2 = 0; k2 < 2; k2++) {
                    float ws = 5f + 4f * r.nextFloat(), wz = z - 1f - 2.5f * k2, wx = side * (8.5f + 5f * r.nextFloat()) + s.turnAt(wz);
                    int wc = r.nextInt(4);
                    float a0 = (wc % 2) * 0.5f + 0.002f, a1 = a0 + 0.496f, b0 = (wc / 2) * 0.5f + 0.002f, b1 = b0 + 0.496f;
                    puff(b, wx, SEA + 0.05f, wz, ws * 0.8f, SEA + 0.05f + ws * 0.62f, wz + ws * 0.3f, 0.9f, a0, b0, a1, b1);
                }
            }
        }
        cumuli = b.build(w.eden ? Img.R3E_CUMULI : Img.R3H_CUMULI, true, true);
        cumuli.spec = FireFx.CLOUDS; cumuli.shine = 0.0026f; cumuli.castShadow = false; cumuli.noBend = true;
        if (w.eden) Eden.scatter(s, w, z0, z1); else scatter(w, z0, z1);
    }

    /** Un cumulo: in cima prende il sole, alla base è in ombra e azzurrato dal cielo. */
    static void puff(MeshBuilder b, float x, float y, float z, float hw, float ty, float tz, float c, float u0, float v0, float u1, float v1) {
        float[][] p = {{x - hw, y, z, u0, v1}, {x + hw, y, z, u1, v1}, {x + hw, ty, tz, u1, v0}, {x - hw, ty, tz, u0, v0}};
        for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
            if (k < 2) b.colorf(0.74f * c, 0.73f * c, 0.82f * c); else b.colorf(1.04f * c, 0.97f * c, 0.90f * c);
            b.vert(p[k][0], p[k][1], p[k][2], 0, 0.3f, -0.95f, p[k][3], p[k][4]);
        }
    }

    /** flash = lampo in corso, gloom = cielo cupo: il mare di nuvole si fa di piombo. */
    void draw(Gfx3D g, float[] ident, float flash, float gloom, SkyHour h) { if (sea == null) { s.wood.draw(g, ident); return; } float k = 1f - 0.52f * gloom, f = 0.38f * flash; g.draw(sea, ident, h.sea[0] * k * (1f - 0.10f * gloom) + f, h.sea[1] * k * (1f - 0.02f * gloom) + f, h.sea[2] * k * (1f + 0.10f * gloom) + f, 1, 1); }

    void drawCumuli(Gfx3D g, float[] ident, float flash, float gloom, SkyHour h) { if (cumuli == null) return; float k = 1f - 0.60f * gloom, f = 0.65f * flash; g.draw(cumuli, ident, h.cumuli[0] * k * (1f - 0.08f * gloom) + f, h.cumuli[1] * k + f, h.cumuli[2] * k * (1f + 0.12f * gloom) + f, 1, 1); }

    /** Spuntoni, massi, erba secca e rovine sulle spalle della cresta. */
    private void scatter(World3D w, int z0, int z1) {
        Random r = new Random(17);
        final float H = w.HALF;
        for (int side = -1; side <= 1; side += 2) {
            for (float z = z0; z < z1; z += 0.55f) {                            // ciuffi: fitti sulla spalla, radi tra le rocce
                float d = 0.15f + 5.5f * r.nextFloat() * r.nextFloat(), x = side * (H + d), zz = z + 0.5f * r.nextFloat();
                if (gap(w, x, zz) < 0.7f) continue;
                float y = s.meshAt(x, zz);
                if (y < -3.6f || Math.abs(s.meshAt(x + 0.3f, zz) - y) + Math.abs(s.meshAt(x, zz + 0.3f) - y) > 0.45f) continue;     // niente ciuffi sulle pareti
                s.tuft(Scene3D.K_TUFT, x, y, zz, 0.26f + 0.34f * r.nextFloat(), 3, 0.34f, r);
            }
        }
        for (float[] p : w.props.pieces) {                                    // massi, colonne spezzate, rocchi e muri: gli stessi che si toccano (SkyProps)
            float x = p[1], z = p[3];
            if (p[0] == SkyProps.ROCK) {
                s.lightAt(x, z, 1f);
                MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
                b.colorf(s.lt[0] * p[8], s.lt[1] * p[8], s.lt[2] * p[8]);
                b.rock(x, s.meshAt(x, z) + p[9] * 0.12f, z, p[4], p[5], p[6], (int) p[7], 9, 6);
            } else if (p[0] == SkyProps.COLUMN) {
                s.lightAt(x, z, 1f);
                column(s.mb(Scene3D.K_STONE, z), s.lt[0] * 1.35f, s.lt[1] * 1.33f, s.lt[2] * 1.3f, x, s.meshAt(x, z), z, p[4], p[5], true, new Random((long) p[6]));
            } else if (p[0] == SkyProps.DRUM) drumAt(x, z, p[4], p[5], p[6], p[7]);
            else s.skyDecor.block(p);
        }
    }

    /** Colonna scanalata spezzata: plinto, toro, fusto che si assottiglia, rottura irregolare in cima. */
    private static void column(MeshBuilder b, float lr, float lg, float lb, float x, float y, float z, float rad, float h, boolean broken, Random r) {
        b.colorf(lr * 0.95f, lg * 0.95f, lb * 0.95f);
        int mk = b.mark();
        b.roundBox(x, y + 0.06f, z, rad * 3f, 0.30f, rad * 3f, 0.05f, 63, 2);
        b.rough(mk, 0.05f, 2.2f, 5);
        final int seg = 40, rows = Math.max(3, Math.round(h / 0.3f));
        float lx = broken ? (r.nextFloat() - 0.5f) * 0.10f : 0f, lz = broken ? (r.nextFloat() - 0.5f) * 0.10f : 0f, tilt = broken ? 0.15f + 0.45f * r.nextFloat() : 0f, ta = 6.283f * r.nextFloat();
        float base = y + 0.2f;
        float[][][] p = new float[rows + 1][seg + 1][];
        for (int i = 0; i <= rows; i++) for (int j = 0; j <= seg; j++) {
            float a = j * 6.2832f / seg, v = i / (float) rows, top = h + tilt * rad * 2f * (float) Math.cos(a - ta) + (broken ? 0.16f * (Scene3D.vnoise(a * 3f, x * 7f, 96) - 0.5f) : 0f);
            float hh = v * top, flute = j % 2 == 0 ? 1f : 0.93f, foot = 1f + 0.35f * Math.max(0f, 1f - hh / 0.16f);
            float chip = 1f - 0.05f * sm((Scene3D.vnoise(a * 1.6f + x, hh * 1.7f + z, 97) - 0.68f) * 6f);
            float q = rad * (1f - 0.05f * hh) * flute * foot * chip;
            p[i][j] = new float[] {x + lx * hh + q * (float) Math.cos(a), base + hh, z + lz * hh + q * (float) Math.sin(a), a, hh};
        }
        for (int i = 0; i < rows; i++) for (int j = 0; j < seg; j++) {
            float am = (j + 0.5f) * 6.2832f / seg, tw = j % 2 == 0 ? 0.38f : -0.38f, nx = (float) Math.cos(am + tw), nz = (float) Math.sin(am + tw);
            float ao = i == 0 ? 0.7f : 1f, dr = Math.abs((p[i][j][4] % 0.9f) - 0.45f) > 0.42f ? 0.72f : 1f;       // giunti tra i rocchi
            b.colorf(lr * ao * dr, lg * ao * dr, lb * ao * dr);
            int[][] o = {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i, j}, {i + 1, j + 1}, {i + 1, j}};
            for (int[] q : o) { float[] v = p[q[0]][q[1]]; b.vert(v[0], v[1], v[2], nx, 0, nz, 0.10f + v[3] * 0.127f, 0.9f - Math.abs((v[4] * 0.27f) % 1.6f - 0.8f)); }
        }
        b.colorf(lr * 1.05f, lg * 1.03f, lb);
        for (int j = 0; j < seg; j++) {                                          // la rottura: pietra viva, più chiara
            float[] v = p[rows][j], q = p[rows][j + 1];
            b.vert(x + lx * h, base + h - 0.05f, z + lz * h, 0, 1, 0, 0.5f, 0.5f);
            b.vert(q[0], q[1], q[2], 0, 1, 0, 0.5f + (q[0] - x), 0.5f + (q[2] - z));
            b.vert(v[0], v[1], v[2], 0, 1, 0, 0.5f + (v[0] - x), 0.5f + (v[2] - z));
        }
    }

    /**
     * Il tempio d'arrivo: facciata di calcare con il vano del portone, quattro colonne, architrave e frontone spezzato, e la cella dietro.
     * Origine al centro della soglia, x a destra, z in avanti; gy = quota del pavimento davanti.
     */
    static void temple(MeshBuilder b, float gy) {
        Random r = new Random(77);
        final float c0 = 0.86f;
        // facciata a filari di conci sfalsati
        float y = gy - 1.2f;
        for (int row = 0; y < gy + 5.3f; row++) {
            float h = 0.62f + 0.12f * r.nextFloat(), x = -3.9f - (row % 2) * 0.45f;
            while (x < 3.9f) {
                float wd = 0.85f + 0.6f * r.nextFloat(), xa = Math.max(-3.9f, x), xb = Math.min(3.9f, x + wd);
                boolean door = y < gy + 3.7f && y + h > gy + 0.05f;
                float[][] parts = !door || xa >= 1.3f || xb <= -1.3f ? new float[][] {{xa, xb}} : new float[][] {{xa, -1.3f}, {1.3f, xb}};
                for (float[] p : parts) {
                    float q = p[1] - p[0];
                    if (q < 0.1f) continue;
                    if (y > gy + 4.3f && p[0] > 1.6f && r.nextFloat() < 0.75f) continue;            // l'angolo destro è crollato
                    float t = c0 * (0.82f + 0.3f * r.nextFloat());
                    b.colorf(t, t * 0.97f, t * 0.93f);
                    int mk = b.mark();
                    b.roundBox((p[0] + p[1]) / 2, y + h / 2, 0.35f + 0.05f * r.nextFloat(), q * 0.985f, h * 0.98f, 0.7f, 0.05f, 63, 2);
                    b.rough(mk, 0.045f, 2.1f, 300 + row);
                }
                x += wd;
            }
            y += h;
        }
        // cella dietro: fianchi, fondo e volta; dentro è buio, in fondo la luce
        b.colorf(0.5f, 0.48f, 0.46f);
        for (int sd = -1; sd <= 1; sd += 2) for (int k = 0; k < 5; k++) for (int j = 0; j < 7; j++) {
            float t = 0.62f + 0.24f * r.nextFloat();
            b.colorf(t, t * 0.97f, t * 0.93f);
            int mk = b.mark();
            b.box(sd * 3.6f, gy - 0.9f + j * 0.88f, 1.35f + k * 1.3f, 0.6f, 0.86f, 1.28f);
            b.rough(mk, 0.04f, 1.8f, 700 + j);
        }
        b.colorf(0.16f, 0.15f, 0.14f);
        b.box(-1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f);
        b.box(1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f);
        b.box(0, gy + 3.75f, 3.2f, 2.9f, 0.3f, 6.4f);
        b.box(0, gy - 0.05f, 3.2f, 2.9f, 0.1f, 6.4f);
        b.box(-2.5f, gy + 1.9f, 6.6f, 2.4f, 6f, 0.3f);
        b.box(2.5f, gy + 1.9f, 6.6f, 2.4f, 6f, 0.3f);
        // pronao: colonne, capitelli, architrave, frontone rotto
        float[] cx = {-3.45f, -1.85f, 1.85f, 3.45f};
        for (int k = 0; k < 4; k++) {
            boolean stump = k == 3;
            column(b, 1.0f, 0.97f, 0.93f, cx[k], gy - 0.05f, -1.15f, 0.36f, stump ? 2.4f : 4.1f, stump, r);
            if (stump) continue;
            b.colorf(0.98f, 0.95f, 0.9f);
            int mk = b.mark();
            b.cylinder(cx[k], gy + 4.12f, gy + 4.36f, -1.15f, 0.37f, 0.56f, 28, false, false);
            b.roundBox(cx[k], gy + 4.46f, -1.15f, 1.2f, 0.22f, 1.2f, 0.04f, 63, 2);
            b.rough(mk, 0.03f, 2.4f, 40 + k);
        }
        float[][] beam = {{-4.1f, -1.85f}, {-1.85f, 0.1f}, {0.1f, 2.35f}};
        for (float[] q : beam) for (int lv = 0; lv < 2; lv++) {
            float t = c0 * (1f + 0.12f * r.nextFloat());
            b.colorf(t, t * 0.97f, t * 0.93f);
            int mk = b.mark();
            b.roundBox((q[0] + q[1]) / 2, gy + 4.85f + lv * 0.56f, -0.75f - lv * 0.06f, (q[1] - q[0]) * 0.99f, 0.54f, 1.4f + lv * 0.25f, 0.05f, 63, 2);
            b.rough(mk, 0.05f, 1.9f, 60 + lv);
        }
        for (int i = 0; i < 6; i++) {                                              // frontone: resta solo la metà sinistra
            float x0 = -3.9f + i * 0.72f, hh = 0.30f + i * 0.27f;
            float t = c0 * (0.9f + 0.2f * r.nextFloat());
            b.colorf(t, t * 0.97f, t * 0.93f);
            int mk = b.mark();
            b.roundBox(x0 + 0.36f, gy + 5.68f + hh / 2, -0.7f, 0.71f, hh, 0.9f, 0.05f, 63, 2);
            b.rough(mk, 0.07f, 1.7f, 80 + i);
        }
    }

    /** Rocchio caduto, mezzo affondato nell'erba. */
    void drumAt(float x, float z, float rad, float len, float ang, float tone) {
        float y = s.meshAt(x, z);
        if (y < -4f) return;
        MeshBuilder b = s.mb(Scene3D.K_STONE, z);
        s.lightAt(x, z, 1f);
        b.colorf(s.lt[0] * 1.35f * tone, s.lt[1] * 1.33f * tone, s.lt[2] * 1.3f * tone);
        float a = ang, dx = (float) Math.cos(a), dz = (float) Math.sin(a), cy = y + rad * 0.55f;
        final int seg = 28;
        for (int j = 0; j < seg; j++) {
            float[] c = new float[2], sn = new float[2], q = new float[2];
            for (int k = 0; k < 2; k++) { float t = (j + k) * 6.2832f / seg; c[k] = (float) Math.cos(t); sn[k] = (float) Math.sin(t); q[k] = rad * ((j + k) % 2 == 0 ? 1f : 0.91f); }
            float cm = (c[0] + c[1]) * 0.5f, sm = (sn[0] + sn[1]) * 0.5f;
            float[][] e = new float[4][];
            for (int k = 0; k < 4; k++) {
                int g = k == 1 || k == 2 ? 1 : 0;
                float l = (k < 2 ? -0.5f : 0.5f) * len;
                e[k] = new float[] {x + dx * l - dz * c[g] * q[g], cy + sn[g] * q[g], z + dz * l + dx * c[g] * q[g]};
            }
            int[] o = {0, 1, 2, 0, 2, 3};
            for (int k : o) b.vert(e[k][0], e[k][1], e[k][2], -dz * cm, sm, dx * cm, 0.1f + (j + (k == 1 || k == 2 ? 1 : 0)) / 36f, k < 2 ? 0.15f : 0.15f + Math.min(0.7f, len * 0.5f));
            for (int end = 0; end < 2; end++) {
                float l = (end == 0 ? -0.5f : 0.5f) * len, nd = end == 0 ? -1 : 1;
                int i0 = end == 0 ? 0 : 3, i1 = end == 0 ? 1 : 2;
                b.vert(x + dx * l, cy, z + dz * l, dx * nd, 0, dz * nd, 0.5f, 0.5f);
                b.vert(e[i0][0], e[i0][1], e[i0][2], dx * nd, 0, dz * nd, 0.5f + 0.4f * c[0], 0.5f + 0.4f * sn[0]);
                b.vert(e[i1][0], e[i1][1], e[i1][2], dx * nd, 0, dz * nd, 0.5f + 0.4f * c[1], 0.5f + 0.4f * sn[1]);
            }
        }
    }
}
