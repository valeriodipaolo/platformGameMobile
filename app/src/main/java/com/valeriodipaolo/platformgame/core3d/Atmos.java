package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;

/**
 * L'atmosfera di ogni mondo: luci vicine, chiarore dai lati, foschia a due colori, cortine tra gli alberi e particelle (FireFx).
 * Tutto quello che vola finisce nella stessa mesh del fuoco: un solo disegno per fotogramma, qualunque sia l'effetto.
 * <ul>
 * <li>rogo: due file di fiamme alte e fumo grigio e nero ai lati, fuliggine che cade, fumo basso che attraversa la pista;</li>
 * <li>estate e giungla: umidità tra i tronchi, pulviscolo nella luce, riflessi sull'acqua; di sera luce radente, di notte lucciole
 * e funghi che rischiarano;</li>
 * <li>autunno: foschia dorata; primavera: polline; cielo: veli di nuvola; inverno: nevicata, neve soffiata, cristalli che fanno luce
 * e l'aurora che tinge i fianchi del bosco;</li>
 * <li>deserto: sabbia radente e mulinelli; fabbrica: sfiati di vapore, scintille di saldatura, lampeggianti; miniera: lanterne che
 * illuminano davvero, polvere, scintille dalle ruote.</li>
 * </ul>
 */
final class Atmos {
    private final Scene3D s;
    private final FireFx fx;
    private final float[] mood = new float[Gfx3D.MOOD];
    /** Lampade del livello: x, y, z, forza. Le riempie chi costruisce il mondo (lanterne, cristalli, funghi, lampeggianti). */
    final ArrayList<float[]> lamps = new ArrayList<float[]>();
    private Mesh curtain;
    private float eyeX, eyeY, eyeZ;

    Atmos(Scene3D s, FireFx fx) { this.s = s; this.fx = fx; }

    private static float hash(int a, int b, int c) { return Scene3D.hash(a, b, c); }

    private void set(float... v) { java.util.Arrays.fill(mood, 0f); System.arraycopy(v, 0, mood, 0, v.length); }

    /** Il mondo attuale, per scegliere gli effetti. */
    private boolean night() { return s.isle == 18; }

    void mood(World3D w, Gfx3D g) {
        float t = w.time;
        if (s.fire) {
            float fl = 0.9f + 0.07f * (float) Math.sin(t * 7.3f) + 0.05f * (float) Math.sin(t * 17f);
            set(0.12f, 0.10f, 0.095f, 0.85f, 1f, 0.36f, 0.085f, 0.75f * fl, 0.27f, 0.225f, 0.20f, 0.4f, 1f, 0.34f, 0.06f, 1f);
        } else if (s.heaven) set(s.hour.mood);
        else if (s.spring) set(0.99f, 0.80f, 0.72f, 0.6f, 1f, 0.60f, 0.62f, 0.26f, 1f, 0.86f, 0.88f, 0.12f, 1f, 0.84f, 0.62f, 0.6f);
        else if (night()) set(0.05f, 0.09f, 0.20f, 0.7f, 0.36f, 1f, 0.62f, 0.07f, 0.24f, 0.40f, 0.50f, 0.1f, 0.62f, 1f, 0.22f, 0.9f);
        else if (s.isle == 16) set(0.62f, 0.26f, 0.26f, 0.75f, 1f, 0.44f, 0.16f, 0.62f, 1f, 0.62f, 0.42f, 0.15f, 1f, 0.62f, 0.22f, 0.9f);
        else if (s.jungle) set(0.74f, 0.86f, 0.52f, 0.5f, 0.95f, 1f, 0.42f, 0.16f, 0.76f, 0.90f, 0.70f, 0.12f, 0.95f, 1f, 0.55f, 0.6f);
        else if (s.dry == 20) set(0.92f, 0.46f, 0.26f, 0.6f, 1f, 0.56f, 0.22f, 0.40f, 1f, 0.84f, 0.62f, 0.12f, 1f, 0.80f, 0.46f, 0.7f);
        else if (s.dry == 22) set(0.13f, 0.12f, 0.15f, 0.8f, 1f, 0.48f, 0.13f, 0.34f, 0.92f, 0.84f, 0.78f, 0.1f, 1f, 0.66f, 0.24f, 0.9f);
        else if (s.dry == 24) set(0.03f, 0.025f, 0.03f, 0.5f, 1f, 0.56f, 0.20f, 0.05f, 0.46f, 0.33f, 0.22f, 0.1f, 1f, 0.66f, 0.28f, 1f);
        else if (s.aurora) {                                             // l'aurora cambia: dal verde al turchese al viola, molto piano
            float k = 0.5f + 0.5f * (float) Math.sin(t * 0.21f), q = 0.5f + 0.5f * (float) Math.sin(t * 0.13f + 2f);
            set(0.06f, 0.30f + 0.12f * k, 0.34f, 0.7f, 0.16f + 0.5f * q * (1 - k), 0.5f + 0.5f * k, 0.98f - 0.3f * k, 0.42f, 0.62f, 0.80f, 1f, 0.1f, 0.86f, 0.95f, 1f, 0.9f);
        } else if (s.autumn) set(1f, 0.70f, 0.38f, 0.6f, 1f, 0.58f, 0.20f, 0.34f, 1f, 0.80f, 0.52f, 0.12f, 1f, 0.74f, 0.30f, 0.7f);
        else set(0.96f, 0.90f, 0.56f, 0.5f, 1f, 0.84f, 0.42f, 0.16f, 0.90f, 0.94f, 0.72f, 0.08f, 1f, 0.92f, 0.52f, 0.6f);
        if (s.heaven) {                                                  // sotto la cresta: il mare di nuvole inghiotte la roccia
            float[] v = s.view;
            float ey = -(v[4] * v[12] + v[5] * v[13] + v[6] * v[14]);
            mood[16] = -5.4f - ey; mood[17] = 1f / 3.4f; mood[18] = s.lvl.wood ? 0f : 0.92f; mood[19] = ey;
        }
        if (s.heaven && s.skyGloom() > 0f) {                              // nella bufera: foschia di piombo, pioggia fredda, niente oro
            float q = s.skyGloom();
            float[] to = {0.36f, 0.38f, 0.46f, 0.7f, 0.80f, 0.62f, 0.50f, 0.10f, 0.50f, 0.52f, 0.60f, 0.10f, 0.66f, 0.76f, 0.95f, 0.7f};
            for (int i = 0; i < 16; i++) mood[i] += (to[i] * (i > 3 && i < 8 || i > 11 ? 1f : s.hour.dim) - mood[i]) * q;
        }
        if (s.heaven) { float f = s.skyFlash(); mood[4] += (0.72f - mood[4]) * f; mood[5] += (0.86f - mood[5]) * f; mood[6] += (1.25f - mood[6]) * f; }      // la luce del fulmine è fredda
        mood[22] = 1f; mood[23] = 1e6f;
        if (s.lvl.open) {                                                // dove sta il robot visto dalla camera: la roccia davanti a lui si apre
            float[] v = s.view;
            float x = w.px + s.turnAt(w.pz), y = w.py + 0.75f + s.bendAt(w.pz), z = w.pz; s.swing(w.px, w.pz, s.sw); x += s.sw[0]; z += s.sw[1];
            for (int k = 0; k < 3; k++) mood[20 + k] = v[k] * x + v[4 + k] * y + v[8 + k] * z + v[12 + k];
            for (int i = 0; i < 4; i++) for (int k = 0; k < 3; k++) mood[24 + i * 4 + k] = 0f;
            s.skyFx.shades(w, mood, v);
            mood[23] = s.covered < 0.04f ? 1e6f : Math.max(w.py, w.groundY) + 0.55f + 6f * (1f - s.covered);
        }
        g.mood(mood);
    }

    // ------------------------------------------------------------------ cortine tra gli alberi

    /** Strisce verticali lungo tutto il livello: nel rogo il fronte di fuoco e fumo che stringe il sentiero, altrove banchi di nebbia. */
    void build(World3D w, int z0, int z1) {
        curtain = null;
        if (s.heaven || s.dry != 0 && s.dry != 20 || Levels3W.isSki(w.levelNo)) return;
        MeshBuilder b = new MeshBuilder();
        float[][] rows = s.fire ? new float[][] {{13.5f, 15f}, {8.6f, 9f}, {5.4f, 4.6f}} : new float[][] {{11.5f, 6.5f}, {6.2f, 3.6f}};
        for (int r = 0; r < rows.length; r++) for (int side = -1; side <= 1; side += 2) {
            float x = side * (w.HALF + (w.mazes.isEmpty() ? 0f : 3f) + rows[r][0]), h = rows[r][1];
            for (float z = z0; z < z1; z += 4f) {
                float ya = s.groundAt(x, z) - 0.5f, yb = s.groundAt(x, z + 4f) - 0.5f;
                b.colorf(0.13f + 0.27f * r + (side > 0 ? 0.17f : 0f), h, s.fire ? 0f : 1f);
                float n = -side;
                b.vert(x, ya, z, n, 0, 0, z, 0); b.vert(x, yb, z + 4f, n, 0, 0, z + 4f, 0); b.vert(x, yb + h, z + 4f, n, 0, 0, z + 4f, h);
                b.vert(x, ya, z, n, 0, 0, z, 0); b.vert(x, yb + h, z + 4f, n, 0, 0, z + 4f, h); b.vert(x, ya + h, z, n, 0, 0, z, h);
            }
        }
        curtain = b.build(-1, true, true);
        curtain.spec = FireFx.CURTAIN;
        curtain.castShadow = false;
    }

    /** Le cortine si disegnano prima delle particelle, dopo gli oggetti pieni. */
    void curtains(Gfx3D g, float[] ident) { if (curtain != null) g.draw(curtain, ident, 1, 1, 1, 1, 1); }

    // ------------------------------------------------------------------ particelle

    /** Una coppia seme-età che riparte ogni life secondi: in cyc il numero del giro, per cambiare posto a ogni nascita. */
    private float cyc;
    private float age(float t, float life, int i, int salt) {
        float u = t / life + hash(i, 7, salt);
        cyc = (float) Math.floor(u);
        return u - cyc;
    }

    /** Quanto si può vedere un velo in quel punto: niente davanti alla camera e poco sulla linea tra la camera e il robot. */
    private float clear(World3D w, float x, float y, float z, float size) {
        float dx = x - eyeX, dy = y - eyeY, dz = z - eyeZ, dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float k = Math.max(0f, Math.min(1f, (dist - 2.2f - size * 0.4f) / 3f));
        float u = (z - eyeZ) / Math.max(0.5f, w.pz - eyeZ);
        if (u > 0.05f && u < 1.15f) {
            float lx = eyeX + (w.px - eyeX) * u - x, ly = eyeY + (w.py + 0.7f - eyeY) * u - y, off = (float) Math.sqrt(lx * lx + ly * ly);
            k *= Math.max(0.12f, Math.min(1f, (off - size * 0.35f) / (size * 0.5f + 0.4f)));
        }
        return k;
    }

    /** Sulla pista i veli sono radi (ostacoli e nemici devono vedersi), ai lati pieni: r = raggio dello sbuffo. */
    private float offPath(World3D w, float x, float r) { return 0.28f + 0.72f * Math.max(0f, Math.min(1f, (Math.abs(x) - w.HALF + 0.4f) / r)); }

    private float ground(float x, float z) { return Math.max(-0.2f, s.groundAt(x, z)); }

    /** Pulviscolo, polline, lucciole, scintille ferme: puntini luminosi che vagano attorno al giocatore. */
    private void motes(World3D w, int n, int salt, float size, float width, float high, float drift, float str, float blink) {
        final float span = 32f;
        for (int i = 0; i < n; i++) {
            float hx = hash(i, 1, salt), hy = hash(i, 2, salt), hz = hash(i, 3, salt), hs = hash(i, 4, salt), t = w.time;
            float zr = hz * span + 0.5f * (float) Math.sin(t * 0.37f + hs * 40f), z = zr + span * (float) Math.floor((s.camZ + (s.back ? -26f : -3f) - zr) / span + 1f);
            float x = (hx * 2f - 1f) * width + (float) Math.sin(t * (0.3f + 0.4f * hs) + hy * 30f) * drift;
            float y = ground(x, z) + 0.25f + high * ((hy + t * 0.012f * (0.5f + hs)) % 1f) + 0.25f * (float) Math.sin(t * 0.8f + hs * 20f);
            float on = blink > 0 ? Math.max(0f, (float) Math.sin(t * (0.9f + hs) * blink + hs * 40f)) : 0.65f + 0.35f * (float) Math.sin(t * 1.7f + hx * 50f);
            float sz = size * (0.6f + 0.8f * hs);
            fx.add(FireFx.SPARK, x, y, z, sz, sz, 0.5f, 0f, str * on);
        }
    }

    /** Petali e coriandoli che scendono volteggiando: in paradiso è sempre festa. */
    private void petals(World3D w, int n) {
        for (int i = 0; i < n; i++) {
            float l = 7f + 4f * hash(i, 1, 771), a = age(w.time, l, i, 772);
            int c = (int) cyc;
            float h1 = hash(i, c, 773), h2 = hash(i, c, 774), z = zBorn(i, c, s.camZ + 2f + 30f * h2, 9), x = (h1 * 2f - 1f) * 9f + 0.8f * (float) Math.sin(w.time * 1.1f + i) + 1.6f * a, y = Math.max(0f, w.groundY) + 6.5f - 8f * a + 0.2f * (float) Math.sin(w.time * 2.3f + i * 2f);
            float sz = 0.15f + 0.10f * hash(i, 2, 775);
            fx.add(FireFx.PETAL, x, y, z, sz, sz, hash(i, c, 776), a * 2.2f, 0.95f * Math.min(1f, Math.min(a * 8f, (1f - a) * 6f)));
        }
    }

    /** Banchi bassi che scorrono di traverso: nebbia, fumo, neve o sabbia soffiata. ay = quanto sono schiacciati. */
    private void banks(World3D w, int type, int n, int salt, float size, float ay, float x0, float x1, float high, float vx, float life, float str) {
        str = Math.min(0.97f, str * 1.35f);
        for (int i = 0; i < n; i++) {
            float l = life * (0.7f + 0.6f * hash(i, 1, salt)), a = age(w.time, l, i, salt);
            int c = (int) cyc;
            float h1 = hash(i, c, salt + 1), h2 = hash(i, c, salt + 2), h3 = hash(i, c, salt + 3);
            float z = s.camZ + (s.back ? -40f + 44f * h2 : 3f + 44f * h2 * (0.5f + 0.5f * h3)), sd = h1 < 0.5f ? -1f : 1f, u = Math.abs(h1 * 2f - 1f);
            float x = (Math.abs(vx) < 1.2f ? sd : -Math.signum(vx)) * (x0 + (x1 - x0) * u) + vx * (a - 0.5f * (Math.abs(vx) < 1.2f ? 1f : 0f)) * l;     // vento lieve: nascono ai due lati; vento forte: arrivano da sopravvento
            z = (float) Math.floor(z);                                    // la riga resta quella di nascita: il banco non segue il giocatore
            z = zBorn(i, c, z, salt);
            float sz = size * (0.75f + 0.6f * h3) * (0.8f + 0.5f * a), y = ground(x, z) + sz * ay * 0.35f + high * h3;
            float path = offPath(w, x, sz * 0.75f);
            fx.add(type, x, y, z, sz * 1.5f, sz * 1.5f * ay, h2, a, str * path * clear(w, x, y, z, sz));
        }
    }

    /** Riga di nascita di ogni sbuffo: resta la stessa finché vive, anche se il giocatore corre. */
    private final float[] bornC = new float[4096], bornZ = new float[4096];
    { java.util.Arrays.fill(bornC, -1f); }
    private float zBorn(int i, int c, float z, int salt) {
        int k = salt * 64 + i & 4095;
        if (bornC[k] != c || Math.abs(bornZ[k] - s.camZ) > 60f) { bornC[k] = c; bornZ[k] = z; }
        return bornZ[k];
    }

    void add(World3D w) {
        float[] v = s.view;
        eyeX = -(v[0] * v[12] + v[1] * v[13] + v[2] * v[14]); eyeY = -(v[4] * v[12] + v[5] * v[13] + v[6] * v[14]); eyeZ = -(v[8] * v[12] + v[9] * v[13] + v[10] * v[14]);
        if (s.fire) rogo(w);
        else if (s.aurora) snow(w);
        else if (s.heaven) {
            if (w.wood) { motes(w, 90, 710, 0.09f, 9f, 4.5f, 0.8f, 0.8f, 0f); halos(w); return; }
            motes(w, 90, 610, 0.13f, 9f, 6f, 1.2f, 0.8f, 0f);
            if (w.eden) petals(w, 80);
            banks(w, FireFx.MIST, 16, 620, 3.6f, 0.42f, 2.4f, 10f, 1.2f, 0.55f, 7f, 0.6f);
        } else if (s.dry == 20) desert(w);
        else if (s.dry == 22) factory(w);
        else if (s.dry == 24) mine(w);
        else if (night()) {
            motes(w, 120, 630, 0.26f, 8f, 2.6f, 1.1f, 0.95f, 1.2f);
            banks(w, FireFx.MIST, 18, 640, 3.4f, 0.42f, 1.5f, 9f, 0.2f, 0.25f, 9f, 0.6f);
            water(w, 0.5f);
        } else if (s.jungle) {
            motes(w, 70, 650, s.isle == 16 ? 0.12f : 0.09f, 8f, 4f, 0.8f, 0.75f, 0f);
            banks(w, FireFx.MIST, 22, 660, 3.6f, 0.42f, 2.4f, 9f, 0.3f, 0.2f, 9f, 0.55f);
            water(w, 0.9f);
        } else if (s.spring) {
            motes(w, 110, 670, 0.10f, 9f, 4.5f, 1.1f, 0.85f, 0f);
            banks(w, FireFx.MIST, 18, 680, 3.3f, 0.36f, 2.6f, 9f, 0f, 0.2f, 9f, 0.48f);
            water(w, 0.9f);
        } else if (s.autumn) {
            s.earth.dust(w, fx);
            motes(w, 90, 690, 0.10f, 9f, 4.5f, 0.9f, 0.85f, 0f);
            banks(w, FireFx.MIST, 22, 700, 3.6f, 0.38f, 2.2f, 9f, 0f, 0.3f, 9f, 0.52f);
        } else {
            motes(w, 90, 710, 0.09f, 9f, 4.5f, 0.8f, 0.8f, 0f);
            banks(w, FireFx.MIST, 20, 720, 3.4f, 0.38f, 2.4f, 9f, 0f, 0.22f, 9f, 0.46f);
        }
        halos(w);
    }

    /** Alone attorno alle lampade vicine: la luce si vede nell'aria, non solo su ciò che colpisce. */
    private void halos(World3D w) {
        for (int i = 0; i < lamps.size(); i++) {
            float[] l = lamps.get(i);
            if (l[2] < s.camZ - 2f || l[2] > s.camZ + 48f) continue;
            float f = lampPower(l, w.time), sz = (0.9f + 0.7f * l[3]) * (0.8f + 0.3f * f);
            fx.add(FireFx.SPARK, l[0], l[1], l[2], sz, sz, 0.5f, 0f, Math.min(0.7f, 0.42f * l[3] * f) * clear(w, l[0], l[1], l[2], 0.6f));
        }
    }

    /** Come arde una lampada: tremolio di fiamma, lampeggiante (fabbrica) o respiro lento (cristalli, funghi). */
    float lampPower(float[] l, float t) {
        if (s.dry == 22) { float u = (t * 0.7f + l[2] * 0.13f) % 1f; return u < 0.5f ? (float) Math.sin(u * 2f * Math.PI) : 0.04f; }
        if (s.dry == 24) return 0.88f + 0.08f * (float) Math.sin(t * 9f + l[2] * 5f) + 0.05f * (float) Math.sin(t * 21f + l[2]);
        return 0.8f + 0.2f * (float) Math.sin(t * 1.4f + l[2] * 2.3f);
    }

    /** Scintillio sull'acqua: brevi lampi nelle caselle di vuoto, dove c'è il fiume. */
    private void water(World3D w, float str) {
        for (int i = 0; i < 70; i++) {
            float a = age(w.time, 0.8f + 0.7f * hash(i, 1, 730), i, 731);
            int c = (int) cyc;
            float x = (hash(i, c, 732) * 2f - 1f) * (w.HALF + 0.6f), z = (float) Math.floor(s.camZ) + 4f + 36f * hash(i, c, 733);
            int xi = Math.max(0, Math.min(w.W - 1, (int) Math.floor(x + w.HALF))), zi = (int) Math.floor(z);
            if (zi < 0 || zi >= w.length || w.cell(xi, zi) != World3D.PIT || w.raftIdx != null && w.raftIdx[zi * w.W + xi] >= 0) continue;
            float sz = 0.10f + 0.22f * hash(i, c, 734);
            fx.add(FireFx.SPARK, x, -0.62f, z, sz * 1.6f, sz * 0.7f, 0.5f, 0f, str * (float) Math.sin(a * Math.PI));
        }
    }

    // ------------------------------------------------------------------ rogo
    private void rogo(World3D w) {
        float t = w.time;
        // fuliggine e cenere: scaglie nere e grigie che cadono di traverso, tante, a tutte le distanze
        final float span = 30f;
        for (int i = 0; i < 430; i++) {
            float hx = hash(i, 1, 801), hy = hash(i, 2, 802), hz = hash(i, 3, 803), hs = hash(i, 4, 804), fall = 0.9f + 1.1f * hs, per = 8.5f / fall;
            float a = (t + hy * per * 5f) / per; a -= (float) Math.floor(a);
            float zr = hz * span, z = zr + span * (float) Math.floor((s.camZ - 1f - zr) / span + 1f);
            float x = (hx * 2f - 1f) * 9f + 3.2f * a - 1.6f + 0.6f * (float) Math.sin(t * 1.5f + hs * 30f);
            float y = ground(x, z) + 8.5f * (1f - a), sz = 0.10f + 0.24f * hs * hs * hs + 0.06f * hy;
            fx.add(FireFx.ASH, x, y, z, sz, sz, hx, t * 0.06f * (0.6f + hs) % 1f, 0.95f * Math.min(1f, (1f - a) * 8f));
        }
        // fumo grigio basso che attraversa la pista, spinto dal calore; sotto i piedi resta leggibile
        banks(w, FireFx.MIST, 34, 810, 4.2f, 0.55f, 2.5f, 9f, 0.6f, 0.75f, 6f, 0.68f);
        // volute nere più in alto, sui fianchi e sopra la testa
        for (int i = 0; i < 54; i++) {
            float l = 3.4f + 2.4f * hash(i, 1, 820), a = age(t, l, i, 821);
            int c = (int) cyc;
            float h1 = hash(i, c, 822), h2 = hash(i, c, 823), z = zBorn(i, c, s.camZ + 6f + 40f * h2, 824), sd = h1 < 0.5f ? -1f : 1f, u = Math.abs(h1 * 2f - 1f);
            float x = sd * (3.4f + 7f * u) + 1.4f * a, sz = 2.8f + 4.4f * a, y = ground(x, z) + 1.4f + 5.5f * a;
            fx.add(FireFx.SMOKE, x, y, z, sz, sz, h2, a, 0.95f * offPath(w, x, sz * 0.4f) * clear(w, x, y, z, sz));
        }
    }

    // ------------------------------------------------------------------ inverno
    private void snow(World3D w) {
        float t = w.time;
        boolean ski = Levels3W.isSki(w.levelNo);
        final float span = 32f;
        for (int i = 0; i < 420; i++) {                                    // la nevicata: vicino fiocchi grandi e morbidi, lontano polvere
            float hx = hash(i, 1, 901), hy = hash(i, 2, 902), hz = hash(i, 3, 903), hs = hash(i, 4, 904), fall = 0.9f + 1.2f * hs, per = 9f / fall;
            float a = (t + hy * per * 5f) / per; a -= (float) Math.floor(a);
            float zr = hz * span, z = zr + span * (float) Math.floor((s.camZ - 2f - zr) / span + 1f);
            float x = (hx * 2f - 1f) * 9.5f + 2.8f * a - 1.4f + 0.7f * (float) Math.sin(t * 1.1f + hs * 30f), sz = 0.09f + 0.13f * hs;
            fx.add(FireFx.SPARK, x, ground(x, z) + 9f * (1f - a), z, sz, sz, 0.5f, 0f, 0.9f);
        }
        banks(w, FireFx.MIST, ski ? 12 : 22, 910, 3.0f, 0.3f, 2f, 10f, 0f, 1.6f, 4.5f, ski ? 0.4f : 0.6f);   // neve soffiata rasoterra
        for (int i = 0; i < 60; i++) {                                     // brillantini sulla neve
            float a = age(t, 0.9f + hash(i, 1, 920), i, 921);
            int c = (int) cyc;
            float x = (hash(i, c, 922) * 2f - 1f) * 7f, z = (float) Math.floor(s.camZ) + 3f + 26f * hash(i, c, 923), y = s.groundAt(x, z);
            if (Math.abs(x) < w.HALF && !solid(w, x, z)) continue;
            fx.add(FireFx.SPARK, x, y + 0.06f, z, 0.16f, 0.16f, 0.5f, 0f, 0.8f * (float) Math.sin(a * Math.PI));
        }
    }

    private boolean solid(World3D w, float x, float z) {
        int xi = (int) Math.floor(x + w.HALF), zi = (int) Math.floor(z);
        return xi >= 0 && xi < w.W && zi >= 0 && zi < w.length && w.cell(xi, zi) == 0;
    }

    // ------------------------------------------------------------------ deserto
    private void desert(World3D w) {
        float push = w.windPush(w.pz, w.time) / World3D.GUST_PUSH, k = Math.abs(push);
        banks(w, FireFx.MIST, 48, 930, 3.6f, 0.27f, 2f, 10f, 0f, (push < 0 ? -1f : 1f) * (1.8f + 3f * k), 3.4f, 0.72f + 0.25f * k);      // sabbia radente
        motes(w, 60, 940, 0.07f, 9f, 3f, 1.5f, 0.7f, 0f);
        for (int d = 0; d < 2; d++) {                                      // due mulinelli lontani, uno per lato, che vagano tra le dune
            float per = 46f, zr = d * 23f, z = zr + per * (float) Math.floor((s.camZ + 12f - zr) / per + 1f), sd = ((int) Math.floor(z / per) + d) % 2 == 0 ? -1f : 1f;
            float cx = sd * (w.HALF + 7f + 2f * (float) Math.sin(w.time * 0.3f + d)), cz = z + 2f * (float) Math.cos(w.time * 0.23f + d), gy = ground(cx, cz);
            for (int i = 0; i < 16; i++) {
                float a = age(w.time, 1.6f, i + d * 20, 950), an = a * 9f + i * 2.4f, r = 0.25f + 1.5f * a, y = gy + 0.2f + 5.5f * a, sz = 0.8f + 1.5f * a;
                fx.add(FireFx.MIST, cx + r * (float) Math.cos(an) + 0.5f * a * (float) Math.sin(w.time), y, cz + r * (float) Math.sin(an), sz, sz * 1.1f, hash(i, d, 951), 0.12f + 0.76f * a, 0.62f);
            }
        }
    }

    // ------------------------------------------------------------------ fabbrica
    private void factory(World3D w) {
        float t = w.time;
        int k0 = (int) Math.floor(s.camZ / 7f);
        for (int k = k0; k < k0 + 7; k++) {                                // sfiati di vapore dalle tubazioni, a turno, dai due lati
            float z = k * 7f + 2f, sd = k % 2 == 0 ? -1f : 1f, per = 4.2f, ph = (t + hash(k, 1, 960) * per) % per;
            if (z < 0) continue;
            float x = sd * (w.HALF + 0.75f), y = ground(x, z) + 0.25f, on = ph < 2.6f ? 1f : 0.25f;
            for (int i = 0; i < 9; i++) {
                float a = age(t, 1.05f, i, 961 + k), sz = 0.45f + 2.3f * a;
                fx.add(FireFx.MIST, x + sd * 0.7f * a + 0.15f * (float) Math.sin(i * 2f), y + 3.2f * a, z + 0.2f * (float) Math.cos(i * 3f), sz, sz, hash(i, k, 962), 0.1f + 0.8f * a, 0.9f * on);
            }
        }
        int p0 = (int) Math.floor((s.camZ - 3f) / 10f);
        for (int p = p0; p < p0 + 5; p++) {                                // saldature sui portali: una cascata di scintille ogni tanto, che rimbalza a terra
            float z = 3f + p * 10f, per = 3.6f, ph = (t + hash(p, 1, 970) * per) % per;
            if (ph > 1.7f || z < 0) continue;
            float x = (hash(p, (int) ((t + hash(p, 1, 970) * per) / per), 971) * 2f - 1f) * (w.HALF + 0.8f), top = 5.3f;
            for (int i = 0; i < 26; i++) {
                float a = i / 26f * 1.2f, u = (ph - a);
                if (u < 0 || u > 1.25f) continue;
                float vx = (hash(i, p, 972) - 0.5f) * 3f, vz = (hash(i, p, 973) - 0.5f) * 2.4f, y = top - 7f * u * u;
                if (y < 0.05f) { float q = u - 0.866f; y = 0.05f + Math.max(0f, 2.2f * q - 7f * q * q); }
                fx.add(FireFx.SPARK, x + vx * u, y, z + vz * u, 0.17f, 0.24f, 0.5f, 0f, 1f - u * 0.7f);
            }
            fx.add(FireFx.SPARK, x, top, z, 1.5f, 1.5f, 0.5f, 0f, 0.5f + 0.45f * (float) Math.sin(t * 60f + p));
        }
        banks(w, FireFx.MIST, 18, 980, 3.4f, 0.4f, 2.4f, 8f, 0f, 0.4f, 7f, 0.34f);
    }

    // ------------------------------------------------------------------ miniera
    private void mine(World3D w) {
        float t = w.time;
        motes(w, 90, 990, 0.08f, 4.5f, 5f, 0.6f, 0.8f, 0f);
        banks(w, FireFx.MIST, 16, 1000, 2.8f, 0.45f, 1.6f, 5f, 0.6f, 0.35f, 7f, 0.42f);
        for (int k = (int) Math.floor(s.camZ / 9f); k < s.camZ / 9f + 5; k++) {     // rivoli di polvere che colano dalla volta
            float x = (hash(k, 1, 1010) * 2f - 1f) * 3f, z = k * 9f + 4f;
            for (int i = 0; i < 6; i++) {
                float a = age(t, 1.5f, i, 1011 + k), sz = 0.25f + 0.55f * a;
                fx.add(FireFx.MIST, x + 0.1f * (float) Math.sin(i * 3f), 6.4f - 6f * a * a, z, sz, sz * 1.8f, hash(i, k, 1012), 0.15f + 0.7f * a, 0.5f);
            }
        }
        if (w.inCart() && !Levels3W.isRun(w.levelNo) && w.onGround && w.state == World3D.PLAYING) for (int i = 0; i < 30; i++) {       // scintille dalle ruote sui binari
            float a = age(t, 0.32f + 0.22f * hash(i, 1, 1020), i, 1021);
            int c = (int) cyc;
            float sd = i % 2 == 0 ? -1f : 1f, vx = (hash(i, c, 1022) - 0.3f) * 1.6f * sd, vy = 1.2f + 2.6f * hash(i, c, 1023);
            fx.add(FireFx.SPARK, w.px + sd * 0.42f + vx * a, w.py + 0.08f + vy * a * 0.5f - 1.6f * a * a, w.pz - 0.35f - 1.9f * a, 0.12f, 0.12f, 0.5f, 0f, 1f - a);
        }
    }
}
