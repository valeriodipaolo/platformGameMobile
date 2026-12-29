package com.valeriodipaolo.platformgame.core;

/** Disegna una scena completa del gioco su un Painter. */
public final class Renderer {
    /** Immagine del pendio (tools/gen_slopes.py): sporge sopra la casella per i ciuffi e sotto per la fascia d'erba dell'angolo basso. */
    static final float SLOPE_TOP = 28f / 96f + 1f, SLOPE_BOT = 33f / 96f;
    /** Personaggio scelto nel menu (0..4): sceglie la serie di sprite del protagonista. */
    /** Cadenza della corsa (passi per metro), la stessa del modello 3D. */
    public static final float RUN_CADENCE = 0.8f;

    private static final int WHITE = 0xFFFFFFFF;

    /** Painter che sposta tutto in verticale (la camera che scende nelle grotte). */
    private static final class Shifted implements Painter {
        private final Painter p;
        private final float dy;

        Shifted(Painter p, float dy) { this.p = p; this.dy = dy; }

        @Override public float aspect(int img) { return p.aspect(img); }
        @Override public void image(int img, float x, float y, float w, float h, boolean flipX, float alpha) { p.image(img, x, y + dy, w, h, flipX, alpha); }
        @Override public void cell(int img, int i, int j, int n, int m, float x, float y, float w, float h, boolean flipX) { p.cell(img, i, j, n, m, x, y + dy, w, h, flipX); }
        @Override public void quad(int img, float u0, float v0, float u1, float v1, float x0, float y0, float x1, float y1, float h, float alpha) { p.quad(img, u0, v0, u1, v1, x0, y0 + dy, x1, y1 + dy, h, alpha); }
        @Override public void sprite(int img, float x, float y, float w, float h, float px, float py, float deg, boolean flipX, float alpha) { p.sprite(img, x, y + dy, w, h, px, py, deg, flipX, alpha); }
        @Override public void rect(float x, float y, float w, float h, int argb) { p.rect(x, y + dy, w, h, argb); }
        @Override public void text(String s, float x, float y, float size, int align, int argb) { p.text(s, x, y + dy, size, align, argb); }
    }

    /** Le prove 2D (Level.tall) hanno i loro disegni: stessa scena, altre immagini. */
    private static final class Trial implements Painter {
        private final Painter p;

        Trial(Painter p) { this.p = p; }

        @Override public float aspect(int img) { return p.aspect(Img.trial(img)); }
        @Override public void image(int img, float x, float y, float w, float h, boolean flipX, float alpha) { p.image(Img.trial(img), x, y, w, h, flipX, alpha); }
        @Override public void cell(int img, int i, int j, int n, int m, float x, float y, float w, float h, boolean flipX) { p.cell(Img.trial(img), i, j, n, m, x, y, w, h, flipX); }
        @Override public void quad(int img, float u0, float v0, float u1, float v1, float x0, float y0, float x1, float y1, float h, float alpha) { p.quad(Img.trial(img), u0, v0, u1, v1, x0, y0, x1, y1, h, alpha); }
        @Override public void sprite(int img, float x, float y, float w, float h, float px, float py, float deg, boolean flipX, float alpha) { p.sprite(Img.trial(img), x, y, w, h, px, py, deg, flipX, alpha); }
        @Override public void rect(float x, float y, float w, float h, int argb) { p.rect(x, y, w, h, argb); }
        @Override public void text(String s, float x, float y, float size, int align, int argb) { p.text(s, x, y, size, align, argb); }
    }


    public void draw(Game g, Painter p, float sw, float sh) {
        // classic: percorso nuovo (colline, passerelle, zattere, camera che sale) con la grafica originale dei livelli 2D
        boolean classic = g.level.classic, tall = g.level.tall && !classic;
        if (tall) p = new Trial(p);
        float s = sh / (g.mini != null ? g.mini.ROWS : 12f);      // pixel per casella: 12 caselle in altezza (di più nei minigiochi con la telecamera lontana)
        g.viewW = sw / s;
        float cam = g.camX;
        Level lv = g.level;

        // ---- sfondi in parallasse (grandi uguali anche con la telecamera lontana)
        final float sb = sh / 12f;
        int th = lv.theme;                          // 0 estate, 1 autunno, 2 aurora boreale, 3 incendio, 4 primavera, 5 cielo
        boolean au = th >= 1;
        float down = classic ? 0.10f * (lv.h - 12f - g.camY) * s : 0f;
        if (classic && th == 9) down = Math.min(down, 3.4f * s);      // salendo in quota le vette restano: calano appena      // salendo, monti e bosco scendono un poco
        if (tall) Sky2D.backdrop(g, p, s, sw, sh); else {
        final boolean nw = th >= 6;
        layer(p, nw ? Img.world(th, Img.L_SKY) : th == 5 ? Img.HV_SKY : th == 4 ? Img.SP_SKY : th == 3 ? Img.FR_SKY : th == 2 ? Img.AR_SKY : th == 1 ? Img.AU_SKY : Img.SKY, cam * sb * 0.03f, 0, sh, sw);
        if (th == 5) p.image(Img.HV_SUN, sw * 0.17f - 3.4f * sb, 0.2f * sb, 6.8f * sb, 6.8f * sb, false, 1f);       // il sole sta fermo nel cielo
        if (nw) { float mh = th == 9 ? 9.0f : 6.6f; layer(p, Img.world(th, Img.L_MOUNTAINS), cam * sb * 0.12f, (10.5f - mh) * sb + down * 0.6f, mh * sb, sw); layer(p, lv.snow > lv.h ? Img.NE_HILLS : Img.world(th, Img.L_HILLS), cam * sb * 0.35f, 6.2f * sb + down, 5.8f * sb, sw); }
        else { layer(p, th == 5 ? Img.HV_MOUNTAINS : th == 4 ? Img.SP_MOUNTAINS : th == 3 ? Img.FR_MOUNTAINS : th == 2 ? Img.AR_MOUNTAINS : th == 1 ? Img.AU_MOUNTAINS : Img.MOUNTAINS, cam * sb * 0.12f, 3.9f * sb + down * 0.6f, 6.6f * sb, sw);
        layer(p, th == 5 ? Img.HV_HILLS : th == 4 ? Img.SP_HILLS : th == 3 ? Img.FR_HILLS : th == 2 ? Img.AR_HILLS : th == 1 ? Img.AU_HILLS : Img.HILLS, cam * sb * 0.35f, 6.2f * sb + down, 5.8f * sb, sw); }
        }

        if (classic && th == 5) for (int i = 0; i < 40; i++) { float ya = Math.round((2f + 0.25f * i) * sb), yb = i == 39 ? sh : Math.round((2.25f + 0.25f * i) * sb); p.rect(0, ya, sw, yb - ya, Math.min(0x52, 5 * i) << 24 | 0x2F6FB8); }      // un velo d'aria sul paesaggio: le nuvole su cui si va restano bianche, quelle lontane no

        // ---- da qui in poi il mondo: spostato in su quando la camera scende nelle grotte
        final Painter screen = p;
        if (g.camY > 0.001f) p = new Shifted(screen, -g.camY * s);
        // ---- grotta: parete di fondo scura sotto la superficie, solo dove c'è il sottosuolo
        if (lv.deep) Under2D.behind(g, p, s);
        else if (lv.underX1 >= lv.underX0) {                 // anche dalla superficie: nel pozzo d'ingresso si vede il buio della grotta, non il cielo
            int top = lv.underOpen ? lv.surfaceH : lv.surfaceH - 2;      // lago e crepaccio sono aperti: sopra la superficie il cielo
            float gx0 = (lv.underX0 - cam) * s, gx1 = (lv.underX1 + 1 - cam) * s, gy0 = top * s, gh = (lv.h - top) * s;
            float tw = gh * 2f;
            for (float x = gx0; x < gx1; x += tw) p.image(Img.caveBg(th), x, gy0, Math.min(tw, gx1 - x) + 1, gh, false, 1);
        }

        // ---- fiume: l'acqua scorre sotto ai burroni (le caselle del terreno la coprono altrove)
        if ((th == 4 || th == 5) && g.mini == null) {
            float wh = (th == 5 ? 2.2f : 1.6f) * s, ww = wh * 256f / 96f, wy = (th == 5 ? 10.2f + lv.h - 12 : 10.45f) * s;
            for (int k = 0; k < 2; k++) {
                float drift = (g.time * (0.35f + 0.25f * k) * s + cam * s * (1f - 0.15f * k) + k * 0.4f * ww) % ww;
                float ox0 = (lv.underX0 - cam) * s, ox1 = (lv.underX1 + 1 - cam) * s;
                for (float x = -drift - ww; x < sw + ww; x += ww) {
                    if (lv.underOpen && x + ww > ox0 && x < ox1) continue;       // sopra il lago aperto il fiume di sfondo sembrerebbe acqua più alta
                    p.image(th == 5 ? Img.HV_SEA : Img.SP_WATER, x, wy + k * 0.12f * s, ww + 1, wh, k == 1, k == 0 ? 1f : 0.55f);
                }
            }
        }

        // ---- traguardo: portone di pietra (dietro alle caselle); i battenti si aprono quando il livello è finito
        float gx = (lv.flagX + 0.5f - 1.5f - cam) * s, gy = (lv.flagBaseY - 4f) * s;
        if (gx > -3.5f * s && gx < sw + 0.5f * s) {
            p.image(Img.GATE, gx, gy, 3f * s, 4f * s, false, 1);
            float t = Math.max(0f, Math.min(1f, g.gateOpen));
            float lw = 0.95f * s * (1f - 0.88f * t * t * (3f - 2f * t)), ly = (lv.flagBaseY - 3.05f) * s;
            p.image(Img.GATE_DOOR, gx + 0.55f * s, ly, lw, 3.05f * s, false, 1);
            p.image(Img.GATE_DOOR, gx + 2.45f * s - lw, ly, lw, 3.05f * s, true, 1);
        }

        if (!lv.deep) for (int[] d : lv.darkRects) {                  // gallerie nelle colline, crepacci, laghi: la stessa parete di fondo (sopra il fiume dello sfondo)
            if (d[2] + 1 < cam || d[0] > cam + g.viewW + 1) continue;
            if (lv.classic && !behindFake(lv, g.player)) continue;      // da fuori il buio della stanza non traspare fra le pietre
            float gx0 = (d[0] - cam) * s, gx1 = (d[2] + 1 - cam) * s, gy0 = d[1] * s, gh = (d[3] - d[1] + 1) * s, tw = Math.max(gh, 6f * s) * 2f;
            for (float x = gx0; x < gx1; x += tw) p.image(Img.caveBg(th), x, gy0, Math.min(tw, gx1 - x) + 1, gh, false, 1);
        }
        if (classic) Classic2D.behind(g, p, s, sh); else if (tall) Sky2D.behind(g, p, s);
        if (g.mini != null) g.mini.behind(p, s, cam);
        // ---- caselle
        int tx0 = (int) Math.floor(cam), tx1 = (int) Math.floor(cam + g.viewW) + 1;
        int ry0 = lv.tall ? Math.max(0, (int) g.camY - 1) : 0, ry1 = lv.tall ? Math.min(lv.h, (int) g.camY + 14) : lv.h;
        for (int ty = ry0; ty < ry1; ty++) {
            for (int tx = tx0; tx <= tx1; tx++) {
                if (tx < 0 || tx >= lv.w) continue;
                char c = lv.get(tx, ty);
                if (c == Level.EMPTY && ty >= lv.surfaceH && !lv.underground(tx)) c = Level.ROCK;   // fuori dalla grotta, sotto terra: roccia (solo disegnata)
                if (c == Level.EMPTY || c == Level.UNDER || c == Level.DOOR || c == Level.FAKE || c == Level.FAKE_GROUND || c == Level.WATER || c == Level.THIN) continue;      // la finta parete e l'acqua si disegnano dopo il robot
                if (g.cracked != null && tx >= g.cracked[0] && tx <= g.cracked[0] + 1 && ty >= g.cracked[1] && ty <= g.cracked[1] + 1) {
                    if (tx == g.cracked[0] && ty == g.cracked[1] || tx == tx0 && ty == g.cracked[1]) p.image(Img.FX_BOULDER, (g.cracked[0] - 0.08f - cam) * s, (ty - 0.1f) * s, 2.16f * s, 2.13f * s, false, 1);
                    continue;
                }
                if (classic && th != 5 && (c == Level.CLOUD || c == Level.STONE && th < 6 && (lv.walls < 0 || tx >= lv.flagX - 1))) continue;
                if (th >= 6 && c == Level.GROUND && !(lv.deep && ty >= lv.surfaceH)) { Walls2D.ground(lv, p, tx, ty, Math.round((tx - cam) * s), Math.round(ty * s), Math.round((tx + 1 - cam) * s), Math.round((ty + 1) * s), s, 1f); continue; }        // tronchi, assi e roccia: Classic2D
                if (lv.deep && c == Level.CLOUD) continue;              // le radici-ponte: Under2D
                if (c == Level.CLOUD) {                                                   // nuvola: un batuffolo, più largo della casella
                    float x0 = (tx - cam - 0.12f) * s, y0 = (ty - 0.15f) * s;
                    p.image(Img.HV_GRASS, x0, y0, 1.24f * s, 0.75f * s, (tx & 1) == 1, 1);
                    continue;
                }
                if (lv.deep && ty >= lv.surfaceH && (c == Level.ROCK || c == Level.GROUND && (lv.get(tx, ty - 1) == Level.GROUND || lv.slope(tx, ty - 1)))) { Under2D.tile(p, tx, ty, Math.round((tx - cam) * s), Math.round(ty * s), Math.round((tx + 1 - cam) * s), Math.round((ty + 1) * s)); continue; }
                if (c == Level.SLOPE_UP || c == Level.SLOPE_DN) continue;                // i pendii si disegnano dopo (vedi sotto)
                int img;
                boolean softEdge = false;
                switch (c) {
                    case Level.GROUND:
                        boolean under = lv.get(tx, ty - 1) == Level.GROUND || lv.slope(tx, ty - 1) || lv.get(tx, ty - 1) == Level.FAKE_GROUND && (th == 5 || lv.still);     // sotto un pendio è terra
                        if (au) {      // d'autunno gli spigoli del terreno sono arrotondati dove finisce il burrone o la collina
                            boolean el = !lv.ground(tx - 1, ty) && !((th == 5 || lv.still) && lv.get(tx - 1, ty) == Level.FAKE_GROUND), er = !lv.ground(tx + 1, ty) && !((th == 5 || lv.still) && lv.get(tx + 1, ty) == Level.FAKE_GROUND);
                            img = under ? (el ? Img.AU_DIRT_L : er ? Img.AU_DIRT_R : Img.AU_DIRT)
                                    : (el ? Img.AU_GRASS_L : er ? Img.AU_GRASS_R : Img.AU_GRASS);
                            if (th == 2) img = img == Img.AU_DIRT_L ? Img.AR_DIRT_L : img == Img.AU_DIRT_R ? Img.AR_DIRT_R : img == Img.AU_DIRT ? Img.AR_DIRT
                                    : img == Img.AU_GRASS_L ? Img.AR_GRASS_L : img == Img.AU_GRASS_R ? Img.AR_GRASS_R : Img.AR_GRASS;
                            if (th == 3) img = img == Img.AU_DIRT_L ? Img.FR_DIRT_L : img == Img.AU_DIRT_R ? Img.FR_DIRT_R : img == Img.AU_DIRT ? Img.FR_DIRT
                                    : img == Img.AU_GRASS_L ? Img.FR_GRASS_L : img == Img.AU_GRASS_R ? Img.FR_GRASS_R : Img.FR_GRASS;
                            if (th == 4) img = img == Img.AU_DIRT_L ? Img.SP_DIRT_L : img == Img.AU_DIRT_R ? Img.SP_DIRT_R : img == Img.AU_DIRT ? Img.SP_DIRT
                                    : img == Img.AU_GRASS_L ? Img.SP_GRASS_L : img == Img.AU_GRASS_R ? Img.SP_GRASS_R : Img.SP_GRASS;
                            if (th == 5) img = img == Img.AU_DIRT_L ? Img.HV_DIRT_L : img == Img.AU_DIRT_R ? Img.HV_DIRT_R : img == Img.AU_DIRT ? Img.HV_DIRT
                                    : img == Img.AU_GRASS_L ? Img.HV_GRASS_L : img == Img.AU_GRASS_R ? Img.HV_GRASS_R : Img.HV_GRASS;
                            softEdge = el || er;
                        } else {
                            img = under ? Img.DIRT : Img.GRASS;
                        }
                        break;
                    case Level.BRICK:
                    case Level.SECRET: img = th == 5 ? Img.HV_BRICK : th == 4 ? Img.SP_BRICK : th == 3 ? Img.FR_BRICK : th == 2 ? Img.AR_BRICK : au ? Img.AU_BRICK : Img.BRICK; break;
                    case Level.CRUMBLE: img = ty <= lv.snow ? Img.NE_CRUMBLE : th >= 6 ? Img.world(th, Img.L_CRUMBLE) : th == 5 ? Img.HV_CRUMBLE : th == 2 ? Img.AR_CRUMBLE : Img.FR_CRUMBLE; break;
                    case Level.SPRING: img = th == 5 ? Img.HV_SPRING : Img.SP_SPRING; break;
                    case Level.BONUS: img = Img.CRATE2; break;               // le casse di legno dell'isola, in tutti i mondi
                    case Level.STEEL: img = Img.CRATE2_STEEL; break;
                    case Level.ROCK: img = Img.caveRock(th); break;
                    case Level.USED: img = Img.CRATE2_USED; break;
                    default: img = th == 5 ? Img.HV_STONE : th == 4 ? Img.SP_STONE : th == 3 ? Img.FR_STONE : th == 2 ? Img.AR_STONE : au ? Img.AU_STONE : Img.STONE; break;
                }
                if (tall && c == Level.GROUND) { Sky2D.ground(lv, p, tx, ty, Math.round((tx - cam) * s), Math.round(ty * s), Math.round((tx + 1 - cam) * s), Math.round((ty + 1) * s), s); continue; }
                float off = Level.crate(c) ? -g.fallOf(tx, ty) * s : 0f;
                if (tx == g.bumpTx && ty == g.bumpTy) {
                    off = -(float) Math.sin(Math.PI * g.bumpAge / Game.BUMP_TIME) * 0.3f * s;
                }
                float x0 = Math.round((tx - cam) * s), x1 = Math.round((tx + 1 - cam) * s);
                float y0 = Math.round(ty * s), y1 = Math.round((ty + 1) * s);
                if (c == Level.STONE) { Walls2D.tile(lv, p, tx, ty, x0, y0, x1, y1, s, 1f); continue; }
                float ca = 1f, cj = 0f;
                if (c == Level.CRUMBLE) {                  // sta per cedere: trema e svanisce
                    float age = g.crumbleAge(tx, ty);
                    if (age >= 0) {
                        cj = (float) Math.sin(g.time * 90f) * 0.05f * s;
                        ca = 1f - 0.5f * age / Game.CRUMBLE_DELAY;
                    }
                }
                if (c == Level.SPRING && tx == g.springTx && ty == g.springTy && g.springAge < 0.32f) {      // il fiore si schiaccia e rimbalza
                    float k = (float) Math.sin(Math.PI * g.springAge / 0.32f);
                    float hh = (y1 - y0) * (1f - 0.3f * k), ww2 = (x1 - x0) * (1f + 0.12f * k);
                    p.image(img, x0 - (ww2 - (x1 - x0)) / 2, y1 - hh, ww2, hh, false, 1);
                    continue;
                }
                if (c == Level.CRUMBLE && th == 5) { int q = tx & 3; p.quad(Img.W2_CRUMBLE, q / 4f, 0f, (q + 1) / 4f, 1f, x0 + cj, y0, x1 + cj, y0, y1 - y0, ca); continue; }
                p.image(img, x0 + cj, y0 + off, x1 - x0, y1 - y0, false, ca);
                if (img == Img.GRASS && !lv.ground(tx, ty - 1)) {
                    p.image(Img.FRINGE, x0, y0 - 0.27f * s, x1 - x0, 0.29f * s, false, 1);
                } else if ((img == Img.AU_GRASS || img == Img.AR_GRASS || img == Img.FR_GRASS || img == Img.SP_GRASS || img == Img.HV_GRASS) && !lv.ground(tx, ty - 1) && !((th == 5 || lv.still) && lv.get(tx, ty - 1) == Level.FAKE_GROUND)) {
                    p.image(th == 5 ? Img.HV_FRINGE : th == 4 ? Img.SP_FRINGE : th == 3 ? Img.FR_FRINGE : th == 2 ? Img.AR_FRINGE : Img.AU_FRINGE, x0, y0 - 0.27f * s, x1 - x0, 0.29f * s, false, 1);
                }
            }
        }

        // ---- pendii, dopo le altre caselle: la fascia d'erba prosegue sotto la casella del pendio, sopra la terra della casella di
        //      sotto, fino a raccordarsi con quella del prato in piano (prima finiva di netto all'angolo basso, a gradino)
        for (int ty = ry0; ty < ry1; ty++) {
            for (int tx = tx0; tx <= tx1; tx++) {
                char c = lv.get(tx, ty);
                if (c != Level.SLOPE_UP && c != Level.SLOPE_DN) continue;
                float x0 = Math.round((tx - cam) * s), x1 = Math.round((tx + 1 - cam) * s), y1 = Math.round((ty + 1) * s);
                if (lv.deep && ty >= lv.surfaceH - 1) { Under2D.slope(p, tx, ty, c == Level.SLOPE_DN, x0, Math.round(ty * s), x1, y1); continue; }
                p.image(tall ? Img.SK_SLOPE : th >= 6 ? ty <= lv.snow ? Img.NE_GROUND + 2 : Img.world(th, Img.L_SLOPE) : Img.SLOPE + Math.max(0, Math.min(5, th)), x0, y1 - SLOPE_TOP * s, x1 - x0, (SLOPE_TOP + SLOPE_BOT) * s, c == Level.SLOPE_DN, 1);
            }
        }

        if (lv.deep) Under2D.edges(g, p, s);
        if (tall) Sky2D.front(g, p, s);
        if (tall) Sky2D.veil(g, p, g.camY * s, sw, sh, 0.74f);
        // ---- braci che salgono nel livello dell'incendio
        if (th == 3) {
            for (int i = 0; i < 46; i++) {
                float ph = (g.time * (0.07f + 0.05f * (i % 5)) + i * 0.137f) % 1f;
                float ex = ((i * 97 % 211) / 211f * (g.viewW + 6f) - cam * 0.6f % (g.viewW + 6f) + (g.viewW + 6f)) % (g.viewW + 6f) - 1f;
                float ey = (1f - ph) * 12.5f - 0.3f;
                float sz = (0.06f + 0.04f * (i % 3)) * s;
                p.rect((ex + 0.35f * (float) Math.sin(g.time * 1.3f + i)) * s, ey * s, sz, sz, i % 2 == 0 ? 0xFFFFA030 : 0xFFFF5A18);
            }
        }

        // ---- rovi
        for (float[] t : lv.thorns) {
            float tx2 = (t[0] - cam) * s;
            if (tx2 < -2 * s || tx2 > sw + s) continue;
            p.image(t[1] <= lv.snow ? Img.NE_THORN : th >= 6 ? Img.world(th, Img.L_THORN) : Img.SP_THORN, tx2 - 0.12f * s, (t[1] + 1f) * s - 1.0f * s, 1.24f * s, 1.0f * s, false, 1);
        }

        // ---- petali (primavera) o scintille dorate (cielo) che cadono
        if (th == 4 || th == 5 && !tall) {
            for (int i = 0; i < 38; i++) {
                float ph = (g.time * (0.05f + 0.03f * (i % 5)) + i * 0.173f) % 1f;
                float ex = ((i * 89 % 197) / 197f * (g.viewW + 8f) - cam * 0.5f % (g.viewW + 8f) + (g.viewW + 8f)) % (g.viewW + 8f) - 1f + 1.6f * ph;
                float ey = ph * 12.4f - 0.3f;
                float sz = (0.16f + 0.07f * (i % 3)) * s;
                p.image(th == 5 ? Img.HV_SPARK : Img.SP_PETAL, (ex + 0.4f * (float) Math.sin(g.time * 1.4f + i)) * s, ey * s, sz * (0.55f + 0.45f * (float) Math.abs(Math.sin(g.time * 2f + i))), sz, i % 2 == 0, 0.9f);
            }
        }

        if (lv.snow > g.camY + 6f) for (int i = 0; i < 60; i++) {          // in quota nevica piano
            float ph = (g.time * (0.05f + 0.03f * (i % 5)) + i * 0.173f) % 1f, ex = ((i * 89 % 197) / 197f * (g.viewW + 8f) - cam * 0.5f % (g.viewW + 8f) + (g.viewW + 8f)) % (g.viewW + 8f) - 1f + 1.6f * ph, sz = (0.09f + 0.05f * (i % 3)) * s;
            if (!lv.hollows.isEmpty() && lv.inner((int) (ex + cam), (int) (g.camY + ph * 12.4f)) > 0 || lv.solid((int) (ex + cam), (int) (g.camY + ph * 12.4f))) continue;      // dentro la montagna no
            p.image(Img.HV_SPARK, (ex + 0.4f * (float) Math.sin(g.time * 1.4f + i)) * s, (g.camY + ph * 12.4f - 0.3f) * s, sz * 1.8f, sz * 1.8f, false, 0.95f);
        }

        // ---- pezzi di gemma e gettone d'oro
        int frame = (int) (g.time * 9f) % 6;
        for (float[] c : g.shards) {
            float x = (c[0] - cam) * s;
            if (x < -s || x > sw) continue;
            float bob = (float) Math.sin(g.time * 3f + c[0]) * 0.06f;
            p.image(Img.GEM + (frame + (int) c[0]) % 6, x + 0.14f * s, (c[1] + 0.1f + bob) * s, 0.72f * s, 0.72f * s, false, 1);
        }
        if (g.coin != null) {
            float x = (g.coin[0] - cam) * s;
            if (x > -s && x < sw) {
                float bob = (float) Math.sin(g.time * 3f) * 0.07f;
                coin(p, x + 0.5f * s, (g.coin[1] + 0.5f + bob) * s, 0.8f * s, g.time, 1f);
            }
        }
        for (float[] c : g.pops) {
            float a = Math.min(1f, ((c[4] == 1 ? 0.8f : 0.5f) - c[3]) * 6f);
            if (c[4] == 1) {
                coin(p, (c[0] - cam + 0.5f) * s, (c[1] + 0.5f) * s, 0.85f * s, g.time * 3f, a);
            } else {
                p.image(Img.GEM + (int) (c[3] * 24f) % 6, (c[0] - cam + 0.14f) * s, (c[1] + 0.1f) * s, 0.72f * s, 0.72f * s, false, a);
            }
        }

        // ---- nemici: un animale diverso per stagione, stesso comportamento
        int sk = th >= 6 ? Img.world(th, Img.L_FOES) : Img.S2 + Math.max(0, Math.min(5, th)) * 10;
        for (Enemy e : g.enemies) {
            if (e.dead) continue;
            if (tall && Sky2D.foe(g, p, s, e)) continue;
            float x = (e.x + e.w / 2 - cam) * s;
            if (x < -2 * s || x > sw + 2 * s) continue;
            if (lv.deep && e.type == Enemy.CROW && e.y > lv.surfaceH) p.image(Img.HV_SPARK, x - 1.3f * s, (e.y + e.h / 2 - 1.3f) * s, 2.6f * s, 2.6f * s, false, 0.34f);      // un alone, se no nel buio non si vede
            int fr = (int) (e.anim * (e.type == Enemy.CROW ? 9f : e.type == Enemy.WHIRL ? 12f : 7f)) % 2;
            int img;
            float w = 1.083f * s, h = 0.875f * s;
            switch (e.type) {
                case Enemy.HOG: img = sk + 3 + fr; w = 1.25f * s; h = 0.85f * s; break;
                case Enemy.CROW: img = (lv.deep && e.y > lv.surfaceH ? Img.S2 + 30 : sk) + 5 + fr;      // sottoterra è un pipistrello
                    w = 1.25f * s; h = 1.0f * s; break;
                case Enemy.STORM:
                    img = Game.stormPhase(e.hop) > 0 && e.flatTime <= 0 ? Img.HV_STORM_C : Img.HV_STORM;
                    w = 1.7f * s; h = 1.36f * s;
                    break;
                case Enemy.WHIRL: img = Img.HV_WHIRL + fr; w = 1.2f * s; h = 1.38f * s; break;
                case Enemy.SNAIL: img = Img.S2_SN + (th == 0 ? 0 : 3) + e.mode; w = (e.mode == 1 ? 0.78f : 1.2f) * s; h = (e.mode == 1 ? 0.65f : 0.9f) * s; break;
                case Enemy.CHESTNUT: img = th == 9 ? e.y0 < lv.snow ? Img.NE_ICICLE : Img.MO_ROCK : Img.FX_CHESTNUT; w = 1.05f * s; h = 1.05f * s; if (e.mode == 1) x += 0.06f * s * (float) Math.sin(g.time * 45f); break;
                case Enemy.OWL: img = Img.FX_OWL_0 + (e.mode == 1 ? 0 : fr); w = 1.5f * s; h = 1.3f * s; break;
                case Enemy.PENGUIN: if (e.mode == 1) { img = Img.FX_PENGUIN; w = 1.25f * s; h = 1.0f * s; } else img = Img.S2 + 20 + (e.mode == 2 ? 0 : fr); break;      // zampetta; sulla pancia quando scivola
                case Enemy.EAGLE: img = Img.S2 + 55 + (e.mode == 2 ? 1 : (int) (e.anim * (e.mode == 1 ? 14f : 7f)) % 2); w = 1.9f * s; h = 1.52f * s; break;
                case Enemy.ANGEL: img = Img.FX_ANGEL + (e.mode == 1 ? 2 : (int) (e.anim * 8f) % 2); w = 1.36f * s; h = 1.28f * s; break;
                case Enemy.BELL: {                            // appeso a una corda, gira attorno al suo perno
                    float ax = (e.x0 - cam) * s, ay = e.y0 * s, deg = -(float) Math.toDegrees(Foes2D.logAngle(e)), len = Foes2D.LOG_L * s, top = len - Foes2D.LOG_H * s;
                    rope(p, Img.FX_ROPE, ax, ay, ax + (float) Math.sin(Foes2D.logAngle(e)) * top, ay + (float) Math.cos(Foes2D.logAngle(e)) * top, 0.16f * s);
                    p.sprite(th == 5 ? Img.FX_BELL : Img.FX_LOG, ax, ay, 1.32f * s, 1.56f * s, 0.5f, -(top - 0.2f * s) / (1.56f * s), deg, false, 1f);
                    continue;
                }
                case Enemy.SNOWMAN: img = Img.FX_SNOWMAN; w = 1.05f * s; h = 1.5f * s; break;
                case Enemy.LAPILLO: img = Img.FX_LAPILLO; w = 0.9f * s; h = 1.2f * s; break;
                case Enemy.SALAMANDER: img = e.mode > 0 ? Img.FX_SALA_B : Img.FX_SALA; w = 1.6f * s; h = 0.93f * s; break;
                case Enemy.FROG: img = e.onGround ? Img.FX_FROG : Img.FX_FROG_J; w = 1.1f * s; h = (e.onGround ? 0.8f : 1.1f) * s; break;
                case Enemy.PLANT:
                    img = Img.FX_PLANT; w = 1.0f * s; h = 1.0f * s;
                    if (e.mode == 2 && e.flatTime <= 0 && !e.flung) {          // la testa si allunga a mordere verso il robot
                        float bx = x, by = (e.y + 0.55f) * s, sx = (float) Math.sin(e.aim), cy = (float) Math.cos(e.aim), r = (e.reach + 0.35f) * s, hx = bx + sx * r, hy = by - cy * r;
                        rope(p, Img.FX_STEM, bx, (e.y + e.h) * s, bx, by, 0.26f * s); rope(p, Img.FX_STEM, bx, by, hx, hy, 0.26f * s);
                        p.sprite(Img.FX_TRAP, hx, hy, 0.95f * s, 1.02f * s, 0.5f, 0.62f, (float) Math.toDegrees(e.aim), false, 1f);
                        continue;
                    }
                    if (e.mode == 1) x += 0.05f * s * (float) Math.sin(g.time * 50f);
                    break;
                case Enemy.STAR: img = Img.FX_STAR; w = 1.5f * s; h = 1.5f * s; break;
                case Enemy.SUNNY: img = Img.FX_SUNNY; w = 1.25f * s; h = 1.25f * s; break;
                case Enemy.ACORN:
                    img = e.flatTime > 0 ? sk + 9 : sk + 7 + (e.onGround ? 0 : 1);
                    w = 0.95f * s; h = 1.05f * s;
                    break;
                default: img = e.flatTime > 0 ? sk + 2 : sk + fr; break;
            }
            w *= Enemy.size(e.type); h *= Enemy.size(e.type);
            if ((e.type == Enemy.CROW || e.type == Enemy.STORM || e.type >= Enemy.MOLE) && e.flatTime > 0) h *= 0.35f;      // schiacciato
            if (e.type == Enemy.STAR && e.mode == 1) {                                               // schiantata: lampo e polvere, poi più niente
                if (e.t < 0.35f && lv.get((int) (e.x + e.w / 2), (int) (e.y + e.h) - 1) != Level.FAKE_GROUND) p.image(Img.FX_BURST, x - 1.4f * s, (e.y + e.h) * s - 1.5f * s * (0.6f + e.t), 2.8f * s, 1.5f * s * (0.6f + e.t), false, 1f - e.t / 0.35f);
                continue;
            }
            if (e.type == Enemy.LAPILLO) { serpent(g, p, e, s, cam); continue; }
            if (e.type == Enemy.SALAMANDER && e.mode == 2 && e.flatTime <= 0) {                      // la fiammata davanti al muso
                float fx0 = e.dir > 0 ? e.x + e.w : e.x - 2.2f;
                p.image(Img.FX_BREATH, (fx0 - cam) * s, (e.y - 0.25f) * s, 2.2f * s, 0.8f * s, e.dir > 0, 0.85f + 0.15f * (float) Math.sin(g.time * 40f));
            }
            if (e.type == Enemy.STORM && e.flatTime <= 0 && Game.stormPhase(e.hop) > 0) {            // fulmine: prima un avviso tremolante, poi la scarica
                float bx = (e.x + e.w / 2 - cam) * s, by = (e.y + e.h) * s, bot = g.boltBottom(e) * s;
                boolean strike = Game.stormPhase(e.hop) == 2;
                float a = strike ? 1f : 0.2f + 0.2f * (float) Math.sin(g.time * 40f);
                float bw = strike ? 0.9f * s : 0.5f * s;
                p.image(Img.HV_BOLT, bx - bw / 2, by - 0.1f * s, bw, bot - by + 0.1f * s, ((int) (g.time * 30f) & 1) == 0, Math.max(0.05f, a));
            }
            // girandosi il nemico non si assottiglia più come un foglio di carta: fa un saltello sul posto e si volta in aria
            // (si ribalta quando è in alto); atterrando si schiaccia un poco, come un corpo con un po' di peso
            float sd = Float.isNaN(e.sdir) ? e.dir : e.sdir;
            float prog = Math.min(1f, Math.abs(sd));                           // il giro va da 0 (appena deciso) a 1 (finito)
            boolean turning = !Float.isNaN(e.sdir) && prog < 0.999f && (sd == 0f || Math.signum(sd) == Math.signum(e.dir));
            boolean airTurn = turning && e.type != Enemy.PLANT && e.type != Enemy.SNOWMAN && e.type != Enemy.LAPILLO && e.onGround;
            float hop = airTurn ? 0.22f * s * (float) Math.sin(Math.PI * prog) : 0f;
            float squash = airTurn ? 0.08f * (float) Math.abs(Math.cos(Math.PI * prog)) * (prog < 0.15f || prog > 0.85f ? 1f : 0f) : 0f;
            float tw = w * (1f + squash * 0.6f), th2 = h * (1f - squash);
            boolean faceR = turning && prog < 0.5f ? e.dir < 0 : (sd > 0 || (sd == 0 && e.dir > 0));    // si volta in cima al saltello
            if (e.flatTime <= 0 && !e.flung) {
                if (e.type == Enemy.ACORN || e.type == Enemy.FROG) {                        // si raccoglie prima del balzo, si allunga in volo, si schiaccia atterrando
                    float k = !e.onGround ? 0.10f * Math.min(1f, Math.abs(e.vy) / 9f) : e.hop < 0.10f ? -0.18f * (1f - Math.max(0f, e.hop) / 0.10f) : 0f;
                    th2 *= 1f + k; tw *= 1f - 0.7f * k;
                } else if (e.onGround && Math.abs(e.vx) > 0.2f && e.type != Enemy.PENGUIN) th2 *= 1f + 0.035f * (float) Math.sin(e.anim * 14f);      // il passo
            }
            boolean bird = e.type == Enemy.CROW;
            if (Math.abs(e.tilt) > 0.7f && e.flatTime <= 0 && !e.flung) p.sprite(img, x, (e.y + e.h + 0.03f) * s - hop - (bird ? th2 / 2 : 0f), tw, th2, 0.5f, bird ? 0.5f : 1f, e.tilt, faceR, 1f);
            else p.image(img, x - tw / 2, (e.y + e.h + 0.03f) * s - th2 - hop, tw, th2, faceR, 1);
            if (e == g.coinFoe) {                      // chi ha addosso il gettone luccica d'oro ogni tanto, per un attimo
                float gl = (g.time + e.x0 * 0.37f) % 3.2f;
                if (gl < 0.35f) {
                    float k = (float) Math.sin(Math.PI * gl / 0.35f), gs = 0.7f * s * k;
                    p.image(Img.HV_SPARK, x - gs / 2 + 0.15f * w, (e.y + e.h * 0.35f) * s - gs / 2, gs, gs, false, 0.9f * k);
                }
            }
        }

        if (g.coinCrate != null) {                          // la cassa del gettone luccica ogni tanto, come i nemici che ne hanno uno addosso
            float gl = g.time % 3.2f;
            if (gl < 0.35f) { float k = (float) Math.sin(Math.PI * gl / 0.35f), gs = 0.7f * s * k; p.image(Img.HV_SPARK, (g.coinCrate[0] + 0.68f - cam) * s - gs / 2, (g.coinCrate[1] + 0.3f) * s - gs / 2, gs, gs, false, 0.9f * k); }
        }
        for (float[] w : g.wrecks) {                        // la cassa in pezzi: le assi schizzano via girando e cadono
            float t = w[2], a = Math.min(1f, (Game.WRECK_LIFE - t) / 0.25f); int seed = (int) (w[0] * 31f + w[1] * 7f);
            if (w[0] < cam - 3 || w[0] > cam + g.viewW + 3) continue;
            for (int i = 0; i < 9; i++) {
                float r1 = hr(seed, i), r2 = hr(seed + 9, i), r3 = hr(seed + 23, i), px = (i % 3 - 1) * 0.3f, py = (i / 3 - 1) * 0.3f;
                float ex = w[0] + px + (px * 9f + (r1 - 0.5f) * 5f) * t, ey = w[1] + py - (3f + 6f * r2) * t + 17f * t * t;
                int im = w[3] > 0 && i % 3 == 1 ? Img.CRATE_BIT + 2 : Img.CRATE_BIT + (i & 1);
                p.sprite(im, (ex - cam) * s, ey * s, (0.55f + 0.25f * r3) * s, 0.2f * s, 0.5f, 0.5f, r1 * 180f + (r2 - 0.5f) * 1400f * t, false, a);
            }
        }
        for (float[] q : g.shots) if (q[4] == 1f) p.sprite(Img.FX_ROSE, (q[0] - cam) * s, q[1] * s, 0.7f * s, 0.52f * s, 0.4f, 0.5f, 180f + (float) Math.toDegrees(Math.atan2(q[3], q[2])), false, 1f); else p.image(Img.FX_SNOWBALL, (q[0] - cam - 0.25f) * s, (q[1] - 0.25f) * s, 0.5f * s, 0.5f * s, false, 1);
        for (float[] b : g.booms) {                         // il riccio che scoppia
            float k = Math.min(1f, b[2] / 0.22f), bw = 2f * (0.6f + (Foes2D.BURR_R - 0.6f) * k) * s;
            p.image(Img.FX_BURST, (b[0] - cam) * s - bw / 2, b[1] * s - bw * 0.55f, bw, bw * 0.57f, false, Math.min(1f, (0.7f - b[2]) / 0.35f));
        }

        // ---- getti di fiamma a tempo e muro di fuoco
        for (float[] j : lv.jets) {
            float jx = (j[0] - cam) * s;
            if (jx < -2 * s || jx > sw + s) continue;
            float pw = Game.jetPower(j, g.time), warn = Game.jetWarn(j, g.time);
            float pulse = 0.5f + 0.5f * (float) Math.sin(g.time * 4f + j[0] * 1.7f);
            p.image(Img.R3C_EMBER, jx - 1.0f * s, j[1] * s - 1.15f * s, 2.6f * s, 1.7f * s, false, 0.3f + 0.25f * pulse + 0.4f * Math.max(pw, warn));   // alone rosso: si nota da lontano
            p.image(Img.FR_VENT, jx - 0.25f * s, j[1] * s - 0.52f * s, 1.5f * s, 0.62f * s, false, 1);      // la bocca si vede sempre
            if (pw > 0) {
                float hgt = 3.0f * s * (0.45f + 0.55f * pw);
                p.image(Img.R3C_FLAME, jx - 0.45f * s, j[1] * s - hgt, 1.9f * s, hgt, false, 0.95f);
            } else {
                float k = warn > 0 ? 0.35f + 0.9f * warn : 0.3f;           // spento: fiammelle basse sempre accese, più alte nell'avviso
                float hgt = k * s * (0.8f + 0.2f * (float) Math.sin(g.time * 22f + j[0]));
                p.image(Img.R3C_FLAME, jx + 0.0f * s, j[1] * s - hgt - 0.05f * s, 0.55f * s, hgt, false, 0.8f);
                p.image(Img.R3C_FLAME, jx + 0.45f * s, j[1] * s - hgt * 0.8f - 0.05f * s, 0.55f * s, hgt * 0.8f, true, 0.8f);
            }
        }
        if (!Float.isNaN(g.fireX)) {
            float dgap = g.player.x - g.fireX;
            if (dgap < 16f) {                           // il fuoco è vicino: bagliore rosso sul bordo sinistro
                float k = (float) Math.pow(1f - Math.max(0f, dgap) / 16f, 1.5f);
                for (int i = 0; i < 8; i++) p.rect(i * 0.18f * s, 0, 0.18f * s, sh, ((int) (k * (150 - i * 17)) << 24) | 0xFF4A10);
            }
            float fx = (g.fireX - cam) * s;
            if (fx > -4 * s) {
                p.rect(Math.min(0f, fx - 6 * s), 0, Math.max(fx + 0.4f * s, 0f) - Math.min(0f, fx - 6 * s), sh, 0xC8A01806);
                for (int i = 0; i < 9; i++) {
                    float fl = 0.85f + 0.3f * (float) Math.sin(g.time * (6f + i) + i * 1.9f);
                    float fh = 5.2f * s * fl, fwid = 2.8f * s;
                    float fy = sh - fh + (i % 3) * 0.2f * s + 0.8f * s;
                    p.image(Img.R3C_FLAME, fx - 1.8f * s + (i % 2) * 0.5f * s, Math.max(-2f * s, fy - (i / 3) * 2.2f * s), fwid, fh, i % 2 == 1, 0.95f);
                }
                p.image(Img.R3C_FLAME, fx - 2.4f * s, 0, 3.2f * s, sh * 0.55f, false, 0.7f);
            }
        }

        // ---- giocatore
        Body pl = g.player;
        int img;
        if (g.swimming && g.state == Game.PLAYING) img = Img.HERO_SWIM + ((int) Math.floor(g.swimPhase * Img.SWIM_FRAMES) % Img.SWIM_FRAMES + Img.SWIM_FRAMES) % Img.SWIM_FRAMES;   // bracciate
        else if (g.state == Game.DYING || (!pl.onGround && g.state == Game.PLAYING)) img = Img.HERO_JUMP;
        else if (Math.abs(pl.vx) > 0.3f) {                    // ciclo fluido a 24 fotogrammi
            img = Img.runFrame((int) (g.runPhase * RUN_CADENCE * Gait.P[0][Gait.CAD] * (Img.RUN_FRAMES / 4f)) % Img.RUN_FRAMES);
        } else img = Img.HERO_IDLE;
        float hw = 1.167f * s, hh = 1.5f * s;
        float cx = (pl.x + pl.w / 2 - cam) * s, by = (pl.y + pl.h + 0.03f) * s;
        float al = (g.state == Game.PLAYING && g.invuln > 0 && ((int) (g.time * 14f) % 2 == 0)) ? 0.35f : 1f;
        boolean flip = g.facing < 0;
        if (g.spinning()) {                         // giravolta: il robot ruota attorno al proprio asse
            float ang = g.spinAngle + (g.facing < 0 ? (float) Math.PI : 0f);
            int pose = (int) Math.floor(ang / (2 * Math.PI) * Img.SPIN_POSES) % Img.SPIN_POSES;
            img = Img.HERO_SPIN + pose;
            flip = false;
            al = 1f;
        }
        float inGate = pl.x + pl.w / 2 - (lv.flagX + 0.5f);                  // dentro al portone: si rimpicciolisce e svanisce nel buio
        if (g.gateOpen > 0.5f && inGate > 0f) {
            float f2 = Math.max(0f, 1f - inGate / 1.0f);
            al *= f2;
            hw *= 0.8f + 0.2f * f2; hh *= 0.8f + 0.2f * f2;
        }
        if (g.swimming) drawWater(g, p, s, cam, th);          // a nuoto il robot si vede sopra l'acqua, non velato: le bracciate si vedono
        p.image(Img.skin(img, Skin.hero), cx - hw / 2, by - hh, hw, hh, flip, al);
        drawFake(g, p, s, cam, th, au, pl);
        drawLeaves(g, p, s, cam);
        for (float[] q : g.sparks) {                 // le bolle di carica: respirano, e prese si allargano e svaniscono
            float t = q[2] < 0f ? 0f : (g.time - q[2]) / 0.35f; if (t >= 1f || q[0] < cam - 2 || q[0] > cam + g.viewW + 2) continue;
            float k = (1.75f + 0.08f * (float) Math.sin(g.time * 3f + q[0]) + 1.4f * t) * s, yy = q[1] + 0.12f * (float) Math.sin(g.time * 1.6f + q[0]);
            p.image(Img.FX_CHARGE, (q[0] - cam) * s - k / 2, yy * s - k / 2, k, k, false, 1f - t);
        }
        if (!g.swimming) drawWater(g, p, s, cam, th);
        if (classic) Classic2D.front(g, p, s);
        if (lv.deep) Under2D.front(g, p, s);
        if (g.spinning()) {                         // dieci anelli tenui, stessa estensione di prima
            float k = 1.9f * s * (1f + 0.1f * (float) Math.sin(g.time * 45f));
            p.image(Img.SPIN_FX, cx - k / 2, by - 0.55f * s - k / 2, k, k, false, 0.8f);
        }
        if (g.djTime > 0) {                         // anello sotto i piedi dopo il doppio salto
            float f = g.djTime / 0.3f, w = (2.2f - 1.2f * f) * s, h = 0.55f * s;
            p.image(Img.SPIN_FX, (g.djX - cam) * s - w / 2, g.djY * s - h / 2, w, h, false, f * 0.9f);
        }

        if (Debug.on) {                                     // debug: bagliore pulsante dove si trova il gettone (anche dentro un mattoncino)
            float[] c = g.debugCoinPos();
            if (c != null) {
                float pul = 0.5f + 0.5f * (float) Math.sin(g.time * 6f), dbgX = (c[0] - cam) * s, dbgY = c[1] * s;
                for (int k = 3; k >= 1; k--) {
                    float r = (0.6f + 0.45f * k + 0.25f * pul) * s;
                    p.image(Img.HV_SPARK, dbgX - r, dbgY - r, 2 * r, 2 * r, false, (0.22f + 0.2f * pul) / k);
                }
                float r = (1.0f + 0.3f * pul) * s, t = 0.08f * s;
                int col = ((int) (120 + 100 * pul) << 24) | 0xFFD54F;
                p.rect(dbgX - r, dbgY - r, 2 * r, t, col); p.rect(dbgX - r, dbgY + r - t, 2 * r, t, col);
                p.rect(dbgX - r, dbgY - r, t, 2 * r, col); p.rect(dbgX + r - t, dbgY - r, t, 2 * r, col);
                if (dbgX < 0 || dbgX > sw) {                           // fuori schermo: una freccia sul bordo indica da che parte
                    float ax = dbgX < 0 ? 0.25f * s : sw - 1.05f * s;
                    p.text(dbgX < 0 ? "◀ gettone" : "gettone ▶", dbgX < 0 ? ax : sw - 0.25f * s, Math.max(2.5f * s, Math.min(sh - 3f * s, dbgY)), 0.45f * s, dbgX < 0 ? Painter.ALIGN_LEFT : Painter.ALIGN_RIGHT, 0xFFFFD54F);
                }
            }
        }

        if (g.mini != null) g.mini.front(p, s, cam);
        // ---- effetto dei colpi a segno (lo stesso del 3D)
        drawHits(g, p, s, cam);

        p = screen;                                // l'interfaccia resta ferma sullo schermo
        s = sb;
        if (tall) Sky2D.atmosphere(g, p, s, sw, sh);
        // ---- punteggio e collezionabili
        float m = 0.06f * sw, ts = 0.5f * s, base = 0.95f * s;
        int ci = g.mini != null ? g.mini.icon() : Img.GEM + 3;
        float ch = 0.78f * s / Math.max(1f, p.aspect(ci));
        p.image(ci, m, 0.34f * s + (0.78f * s - ch) / 2, 0.78f * s, ch, false, 1);
        p.text(g.gems + "/" + g.gemTotal, m + 0.9f * s, base, ts, Painter.ALIGN_LEFT, WHITE);
        float ix = m, iy = 1.3f * s, isz = 0.85f * s;
        p.image(Img.COIN, ix, iy, isz, isz, false, g.coinOwned ? 1f : 0.35f);
        ix += isz * 1.25f;
        p.image(Img.GEM_FULL, ix, iy, isz, isz, false, g.gemOwned ? 1f : 0.4f);
        p.text(com.valeriodipaolo.platformgame.core.Levels.title(g.levelNo), sw / 2, base - 0.52f * s, 0.3f * s, Painter.ALIGN_CENTER, 0xFFFFE082);   // numero e nome del livello
        p.text(g.mini != null ? g.mini.status() : "PUNTI " + g.score, sw / 2, base, ts, Painter.ALIGN_CENTER, WHITE);
        if (Debug.on) {
            int cs = g.debugCoinState();
            p.text("DEBUG  ·  gemme saltate: " + g.debugSkipped() + "  ·  gettone: " + (cs == 2 ? "preso" : cs == 1 ? "SALTATO" : "davanti"),
                    sw / 2, base + 0.7f * ts, 0.6f * ts, Painter.ALIGN_CENTER, cs == 1 ? 0xFFFF5252 : 0xFFFFEB3B);
        }
        float hr = Pause.hudRight(sw, s);                            // più a destra c'è il tasto pausa
        p.text("VITE " + g.lives, hr, base, ts, Painter.ALIGN_RIGHT, WHITE);
        float pip = 0.36f * s, gap = 0.12f * s, py = base + 0.22f * s;
        for (int i = 0; i < Game.MAX_HP; i++) {
            float px = hr - (Game.MAX_HP - i) * pip - (Game.MAX_HP - 1 - i) * gap;
            p.rect(px - 0.04f * s, py - 0.04f * s, pip + 0.08f * s, pip + 0.08f * s, 0xB0000000);
            p.rect(px, py, pip, pip, i < g.hp ? 0xFFE53935 : 0xFF4A4A4A);
        }
        if (g.toast != null && g.toastTime > 0) {
            int a = (int) (255 * Math.min(1f, g.toastTime * 2.5f));
            p.text(g.toast, sw / 2, 2.6f * s, 0.7f * s, Painter.ALIGN_CENTER, (a << 24) | 0xFFE082);
        }

        // ---- pulsanti
        float bs = Controls.size(sw, sh), bty = Controls.btnY(sw, sh);
        if (th == 5) for (float bxx : new float[] {Controls.leftX(sw, sh), Controls.rightX(sw, sh), Controls.jumpX(sw, sh), Charge.spins(g.charge) || g.swimming ? Controls.spinX(sw, sh) : -9 * bs}) {
            p.image(Img.HV_PAD, bxx - 0.1f * bs, bty - 0.1f * bs, 1.2f * bs, 1.2f * bs, false, 1);       // fondo scuro: sulle nuvole i comandi bianchi non si vedrebbero
        }
        p.image(Img.BTN_LEFT, Controls.leftX(sw, sh), bty, bs, bs, false, 1);
        p.image(Img.BTN_RIGHT, Controls.rightX(sw, sh), bty, bs, bs, false, 1);
        p.image(Img.BTN_JUMP, Controls.jumpX(sw, sh), bty, bs, bs, false, 1);
        if (Charge.spins(g.charge) || g.swimming) p.image(Img.BTN_SPIN, Controls.spinX(sw, sh), bty, bs, bs, false, g.spinning() || g.spinCool > 0 ? 0.45f : 1f);      // senza energia la giravolta non c'è, e nemmeno il suo bottone (a nuoto serve a salire)

        if (g.mini != null) { g.mini.hud(p, sw, s); g.mini.panel(p, sw, sh); }
        // ---- fine partita
        if (g.state == Game.GAME_OVER || (g.state == Game.WON && g.stateTime > 1.4f)) {
            p.rect(0, 0, sw, sh, 0x99000000);
            boolean won = g.state == Game.WON;
            p.text(won ? "LIVELLO COMPLETATO!" : g.mini != null ? g.mini.lostText() : "PARTITA FINITA", sw / 2, 3.3f * s, 1.1f * s, Painter.ALIGN_CENTER, WHITE);
            p.text(g.mini != null ? g.mini.summary() : "Punti: " + g.score + "   Gemme: " + g.gems + "/" + g.gemTotal, sw / 2, 4.6f * s, 0.6f * s, Painter.ALIGN_CENTER, WHITE);
            if (won) {
                float sz = 1.1f * s, step = 3.6f * s, y0 = 5.3f * s;
                int[] icons = {Img.COIN, Img.GEM_FULL};
                boolean[] owned = {g.coinOwned, g.gemOwned};
                String[] names = {"Gettone d'oro", g.mini != null ? "Gemma" : "Gemma " + g.gems + "/" + g.gemTotal};
                for (int i = 0; i < 2; i++) {
                    float ix2 = sw / 2 + (i - 0.5f) * step;
                    p.image(icons[i], ix2 - sz / 2, y0, sz, sz, false, owned[i] ? 1f : 0.25f);
                    p.text(names[i], ix2, y0 + sz + 0.55f * s, 0.4f * s, Painter.ALIGN_CENTER, owned[i] ? WHITE : 0xFF9E9E9E);
                }
            }
            if (g.stateTime > 1.2f) {
                if (won) EndButtons.draw(p, sw, s, g.levelNo);                 // ricomincia o vai avanti
                else p.text("Tocca lo schermo per riprovare", sw / 2, 9.4f * s, 0.5f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
            }
        }
    }

    /** Gettone d'oro che ruota su se stesso: centro (cx, cy), diametro d in pixel. */
    /** Una corda (o un gambo) tesa da (x0, y0) a (x1, y1), larga w: pezzi uguali messi in fila. */
    static void rope(Painter p, int img, float x0, float y0, float x1, float y1, float w) {
        float dx = x1 - x0, dy = y1 - y0, l = (float) Math.sqrt(dx * dx + dy * dy), deg = (float) Math.toDegrees(Math.atan2(-dx, dy));
        int n = Math.max(1, Math.round(l / (w * 4f)));
        for (int k = 0; k < n; k++) p.sprite(img, x0 + dx * k / n, y0 + dy * k / n, w, l / n + 0.5f, 0.5f, 0f, deg, false, 1f);
    }

    public static void coin(Painter p, float cx, float cy, float d, float t, float a) {
        float k = (float) Math.cos(t * 2.6f), w = d * Math.max(0.12f, Math.abs(k));
        p.image(Img.COIN, cx - w / 2, cy - d / 2, w, d, k < 0, a);
    }

    /**
     * Finte pareti: pietra disegnata davanti al robot; quando il robot ci entra diventano trasparenti attorno a lui, così si vede
     * il nascondiglio.
     */
    /** Acqua, davanti al robot: velo colorato secondo il tema e, in superficie, la riga chiara delle onde che si muove. */
    private static void drawWater(Game g, Painter p, float s, float cam, int th) {
        Level lv = g.level;
        int body = th == 1 ? 0x7a2f6f6a : th == 2 ? 0x7a5aa8d8 : th == 4 ? 0x7a2a9ab8 : 0x7a2a7fc0;
        int tx0 = (int) Math.floor(cam), tx1 = (int) Math.floor(cam + g.viewW) + 1;
        for (int ty = 0; ty < lv.h; ty++) for (int tx = tx0; tx <= tx1; tx++) {
            if (lv.slope(tx, ty) && (lv.water(tx - 1, ty) || lv.water(tx + 1, ty) || lv.water(tx, ty - 1))) {
                // pendio che scende nell'acqua: il triangolo vuoto sopra il pendio è acqua anche lui (prima restava scuro)
                boolean up = lv.get(tx, ty) == Level.SLOPE_UP, topS = !lv.water(tx, ty - 1) && !lv.solid(tx, ty - 1);
                float deepS = Math.min(1f, (ty - lv.surfaceH + 2) / 12f);
                int aS = Math.min(0xd0, ((body >>> 24) & 0xff) + (int) (deepS * 70)), colS = (aS << 24) | (body & 0xffffff);
                float bx = Math.round((tx - cam) * s), by = Math.round(ty * s), skip = topS ? 0.18f * s : 0f;
                int n = 8;
                for (int i = 0; i < n; i++) {
                    float f = (i + 0.5f) / n, empty = (up ? 1f - f : f) * s - skip;                  // altezza libera sopra il pendio
                    float sx0 = Math.round(bx + i * s / n), sx1 = Math.round(bx + (i + 1) * s / n);
                    if (empty > 0) p.rect(sx0, by + skip, sx1 - sx0, empty, colS);
                }
                if (topS) {
                    float wv = (float) Math.sin(g.time * 2.2f + tx * 0.9f) * 0.05f * s;
                    float w0 = up ? bx : bx + 0.55f * s, ww = 0.45f * s;                            // la riga delle onde solo sulla parte libera
                    p.image(Img.SP_WATER, w0, by + 0.08f * s + wv, ww, 0.3f * s, (tx & 1) == 1, 0.85f);
                }
                continue;
            }
            if (!lv.water(tx, ty)) continue;
            float x0 = Math.round((tx - cam) * s), x1 = Math.round((tx + 1 - cam) * s), y0 = Math.round(ty * s), y1 = Math.round((ty + 1) * s);
            boolean top = !lv.water(tx, ty - 1) && !lv.solid(tx, ty - 1);
            float deep = Math.min(1f, (ty - lv.surfaceH + 2) / 12f);
            int a = Math.min(0xd0, ((body >>> 24) & 0xff) + (int) (deep * 70));                // più giù, più scuro
            p.rect(x0, y0 + (top ? 0.18f * s : 0), x1 - x0, y1 - y0 - (top ? 0.18f * s : 0), (a << 24) | (body & 0xffffff));
            if (top) {
                float wv = (float) Math.sin(g.time * 2.2f + tx * 0.9f) * 0.05f * s;
                p.image(Img.SP_WATER, x0, y0 + 0.08f * s + wv, x1 - x0 + 1, 0.3f * s, (tx & 1) == 1, 0.85f);
            }
        }
    }

    /**
     * Il serpentello di magma (Enemy.LAPILLO): prima di uscire fa ribollire la lava, poi guizza su a testa in avanti, si rovescia in cima e si rituffa.
     */
    private static void serpent(Game g, Painter p, Enemy e, float s, float cam) {
        float per = e.lo > 0 ? e.lo : 2.6f, hgt = e.hi > 0 ? e.hi : 3f, c = e.t % per, u = (c - (per - 0.9f)) / 0.9f, x = (e.x + e.w / 2 - cam) * s, t = g.time, pool = Math.min(e.baseY - 0.2f, g.level.h - 0.4f);
        float boil = u < 0f ? Math.max(0f, 1f + u / 0.75f) : u < 0.22f || u > 0.78f ? 1f : 0f;
        if (boil > 0f) for (int i = 0; i < 7; i++) {                                            // spruzzi di lava: avvisano, e accompagnano l'uscita e il tuffo
            float a = (t * 1.9f + i / 7f) % 1f, d = (i - 3) * 0.13f * (1f + a), k = (0.20f + 0.10f * hr(i, 3)) * boil * s;
            p.image(Img.R3C_EMBER, x + d * s - k, (pool - (0.35f + 1.1f * boil) * 4f * a * (1f - a) * (0.6f + 0.5f * hr(i, 7))) * s - k, 2 * k, 2 * k, false, 0.95f);
        }
        if (e.mode == 0) return;
        float turn = Math.max(0f, Math.min(1f, (u - 0.36f) / 0.28f)); turn = turn * turn * (3f - 2f * turn);
        p.image(Img.R3C_EMBER, x - 0.95f * s, (e.y + 0.35f - 0.95f) * s, 1.9f * s, 1.9f * s, false, 0.35f);                    // alone caldo: si stacca dal bosco scuro
        p.sprite(Img.FX_LAPILLO, x, (e.y + 0.35f) * s, 1.32f * s, 2.35f * s, 0.5f, 0.24f, 180f * turn * (((int) e.x0 & 1) == 0 ? 1f : -1f), ((int) (t * 9f) & 1) == 0, 1f);
    }

    /** Il robot è dietro una finta parete? */
    static boolean behindFake(Level lv, Body pl) {
        for (int ty = (int) Math.floor(pl.y); ty <= (int) Math.floor(pl.y + pl.h); ty++)
            for (int tx = (int) Math.floor(pl.x); tx <= (int) Math.floor(pl.x + pl.w); tx++) if (lv.get(tx, ty) == Level.FAKE || lv.get(tx, ty) == Level.FAKE_GROUND) return true;
        return false;
    }

    private static void drawFake(Game g, Painter p, float s, float cam, int th, boolean au, Body pl) {
        Level lv = g.level;
        int img = th == 5 ? Img.HV_STONE : th == 4 ? Img.SP_STONE : th == 3 ? Img.FR_STONE : th == 2 ? Img.AR_STONE : au ? Img.AU_STONE : Img.STONE;
        int tx0 = (int) Math.floor(cam), tx1 = (int) Math.floor(cam + g.viewW) + 1;
        float pcx = pl.x + pl.w / 2, pcy = pl.y + pl.h / 2;
        boolean inside = behindFake(lv, pl);
        for (int ty = 0; ty < lv.h; ty++) for (int tx = Math.max(0, tx0); tx <= Math.min(lv.w - 1, tx1); tx++) {
            char fc = lv.get(tx, ty);
            if (fc != Level.FAKE && fc != Level.FAKE_GROUND) continue;
            float a = 1f;
            if (inside) {
                float d = (float) Math.hypot(tx + 0.5f - pcx, ty + 0.5f - pcy);
                a = Math.max(0.18f, Math.min(1f, (d - 1.2f) / 2.5f));
            }
            float x0 = Math.round((tx - cam) * s), x1 = Math.round((tx + 1 - cam) * s);
            if (lv.deep && ty >= lv.surfaceH) { Under2D.fake(lv, p, tx, ty, x0, Math.round(ty * s), x1, Math.round((ty + 1) * s), s, a < 0.9f); continue; }
            if (fc == Level.FAKE_GROUND && th >= 6) { Walls2D.ground(lv, p, tx, ty, x0, Math.round(ty * s), x1, Math.round((ty + 1) * s), s, a); continue; }
            if (fc == Level.FAKE) { Walls2D.tile(lv, p, tx, ty, x0, Math.round(ty * s), x1, Math.round((ty + 1) * s), s, a); continue; }
            int im = img;
            if (fc == Level.FAKE_GROUND) {                    // finto prato: come la casella di terreno vera (erba sopra, terra sotto)
                boolean under = lv.get(tx, ty - 1) == Level.GROUND || lv.get(tx, ty - 1) == Level.FAKE_GROUND || lv.get(tx, ty - 1) == Level.THIN;
                if (lv.still && au && th != 5) {      // uguale alla terra vera anche sugli spigoli, stagione per stagione
                    boolean gl = lv.ground(tx - 1, ty) || lv.get(tx - 1, ty) == Level.FAKE_GROUND, gr = lv.ground(tx + 1, ty) || lv.get(tx + 1, ty) == Level.FAKE_GROUND; int e = !gl ? 1 : !gr ? 2 : 0;
                    int[] row = th == 2 ? new int[] {Img.AR_DIRT, Img.AR_DIRT_L, Img.AR_DIRT_R, Img.AR_GRASS} : th == 3 ? new int[] {Img.FR_DIRT, Img.FR_DIRT_L, Img.FR_DIRT_R, Img.FR_GRASS} : th == 4 ? new int[] {Img.SP_DIRT, Img.SP_DIRT_L, Img.SP_DIRT_R, Img.SP_GRASS} : new int[] {Img.AU_DIRT, Img.AU_DIRT_L, Img.AU_DIRT_R, Img.AU_GRASS};
                    im = under ? row[e] : row[3];
                } else im = th == 5 ? (lv.get(tx + 1, ty) == Level.FAKE_GROUND || lv.ground(tx + 1, ty) && lv.get(tx + 1, ty) != Level.STONE && !Level.crate(lv.get(tx + 1, ty)) ? Img.HV_DIRT : Img.HV_DIRT_R) : au ? (under ? Img.AU_DIRT : Img.AU_GRASS) : under ? Img.DIRT : Img.GRASS;
            }
            p.image(im, x0, Math.round(ty * s), x1 - x0, Math.round((ty + 1) * s) - Math.round(ty * s), false, a);
        }
    }

    /** Striscia di sfondo ripetuta in orizzontale, spostata di scroll pixel. */
    static void layer(Painter p, int img, float scroll, float y, float h, float sw) {
        float w = (float) Math.floor(h * p.aspect(img));
        float x = -(scroll % w);
        for (; x < sw; x += w) {
            p.image(img, (float) Math.floor(x), y, w + 1, h, false, 1);
        }
    }

    /**
     * Salto su nemici, casse e fiori-molla (e capocciata sotto le casse): lampo a stella nel punto dell'urto, anello d'urto che si allarga
     * e stelline che schizzano in su e ricadono. Giravolta: una scintilla bianca che si accende e si spegne in un lampo, e qualche
     * scintilla piccola che vola via nella direzione del colpo.
     */
    /** Mucchi di foglie (davanti al robot, che ci passa dentro) e foglie che volano via; i pezzi del masso crepato. */
    private void drawLeaves(Game g, Painter p, float s, float cam) {
        for (float[] m : g.leaves) {
            float x = (m[0] - cam) * s, t = m[3], q = m[4];
            if (x < -5 * s || x > (g.viewW + 5) * s) continue;
            int seed = (int) (m[0] * 13f);
            if (t < 0f) {
                float k = q < 0.4f ? 0.05f * (float) Math.sin(q * 40f) * (1f - q / 0.4f) : 0f;
                float w = 2.75f * s * (1f + k), h = 1.33f * s * (1f - k);
                p.image(Img.FX_LEAVES, x - w / 2, (m[1] + 0.1f) * s - h, w, h, (seed & 1) == 1, 1f);
            }
            float u = t < 0f ? q : t; int n = t < 0f ? 5 : 44;
            if (u > Game.LEAF_LIFE) continue;
            for (int i = 0; i < n; i++) {                       // schizzano fuori, poi scendono dondolando
                float r1 = hr(seed, i), r2 = hr(seed + 9, i), r3 = hr(seed + 23, i), sp = t < 0f ? 0.45f : 1f;
                float ox = (r1 - 0.5f) * 2.2f, oy = -(0.15f + 0.9f * r2 * (1f - Math.abs(ox) / 1.3f));
                float e = 1f - (float) Math.exp(-3.2f * u);
                float ex = m[0] + ox + sp * (ox * 1.5f + (r3 - 0.5f) * 3f) * e + 0.18f * (float) Math.sin(u * 6f + r1 * 9f) * Math.min(1f, u * 2f);
                float ey = m[1] + oy - sp * (1.2f + 3.4f * r2) * e + (1.1f + 0.9f * r3) * u * u;
                if (ey > m[1] - 0.05f) ey = m[1] - 0.05f;
                p.sprite(Img.FX_LEAF + i % 3, (ex - cam) * s, ey * s, 0.34f * s, 0.34f * s, 0.5f, 0.5f, r1 * 360f + (r2 - 0.5f) * 700f * e, (i & 1) == 1, Math.min(1f, (Game.LEAF_LIFE - u) / 0.5f));
            }
        }
        if (g.rubble != null) for (int i = 0; i < 12; i++) {
            float t = g.rubble[2], r1 = hr(71, i), r2 = hr(83, i), ox = (i % 4 - 1.5f) * 0.45f, oy = (i / 4 - 1) * 0.55f, k = (0.28f + 0.3f * hr(97, i)) * s;
            float ex = g.rubble[0] + ox + (ox * 5f + (r1 - 0.5f) * 3f) * t, ey = g.rubble[1] + oy - (3f + 6f * r2) * t + 17f * t * t;
            p.sprite(Img.AU_STONE, (ex - cam) * s, ey * s, k, k, 0.5f, 0.5f, r1 * 360f + (r2 - 0.5f) * 900f * t, false, Math.min(1f, (1.6f - t) / 0.3f));
        }
    }

    static float hr(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xffff) / 65536f;
    }

    private static void drawHits(Game g, Painter p, float s, float cam) {
        for (float[] h : g.hits) {
            float t = h[2], k = 1f - t / Game.FX_LIFE;
            float x = (h[0] - cam) * s, y = h[1] * s;
            if (h[3] == Game.FX_HURT) {                           // colpo subito: la botta nel punto dell'urto (ferma durante il fermo-immagine)
                float q = Fx.k(Fx.hurt), life = 0.24f;
                if (t > life) continue;
                float pop = t < 0.035f ? 0.55f + 0.6f * t / 0.035f : t < 0.13f ? 1.15f - 0.15f * (t - 0.035f) / 0.095f : 1f - (t - 0.13f) / (life - 0.13f);
                float sz = 1.2f * (0.65f + 0.35f * q) * pop * s;
                p.image(Img.HIT_IMPACT, x - sz / 2, y - sz / 2, sz, sz, hr((int) (h[0] * 13f), 3) < 0.5f, t < 0.13f ? 1f : Math.max(0f, pop));
                continue;
            }
            if (h[3] == Game.FX_DUD) {                            // colpo a vuoto: l'acciaio (o il guscio) respinge il colpo e sprizza scintille
                int lv = Fx.dud;
                float q = Fx.k(lv);
                if (t > 0.6f) continue;
                if (t < 0.07f) {
                    float sz = 1.1f * q * (1f - (t / 0.07f) * (t / 0.07f)) * s;
                    p.image(Img.HIT_TWINKLE, x - sz / 2, y - sz / 2, sz, sz, false, 1f);
                }
                int n = Fx.count(10, lv), seed = (int) (h[0] * 131f + h[1] * 71f);
                for (int i = 0; i < n; i++) {
                    float r1 = hr(seed, i), r2 = hr(seed + 17, i), life = 0.28f + 0.3f * hr(seed + 31, i);
                    if (t > life) continue;
                    float an = -(float) Math.PI * (0.08f + 0.84f * (i + 0.6f * r1) / n), sp = (3.5f + 4f * r2) * (0.75f + 0.25f * q);   // ventaglio verso l'alto
                    float vx = (float) Math.cos(an) * sp, vy = (float) Math.sin(an) * sp, u = t / life;
                    for (int tr = 0; tr < 3; tr++) {                 // la testa e due puntini di scia: sembra una striscia in volo
                        float tt = Math.max(0f, t - tr * 0.022f);
                        float ex = x + vx * tt * s, ey = y + (vy * tt + 4.9f * tt * tt) * s;
                        float sz = (0.44f - 0.1f * tr) * (0.7f + 0.3f * q) * s;
                        p.image(Img.HIT_EMBER, ex - sz / 2, ey - sz / 2, sz, sz, false, (float) Math.pow(1f - u, 0.6f) * (1f - 0.3f * tr));
                    }
                }
                continue;
            }
            if (h[3] == Game.FX_GEM || h[3] == Game.FX_COIN) {    // raccolta: corona di scintille (stelline d'oro per il gettone) che si apre e sale
                int lv = Fx.pick;
                float q = Fx.k(lv), life = 0.55f, u = t / life;
                if (t > life) continue;
                boolean gold = h[3] == Game.FX_COIN;
                if (t < 0.18f) {
                    float f = t / 0.18f, sz = 1.6f * q * (float) Math.sin(f * Math.PI) * (gold ? 1.3f : 1f) * s;
                    p.image(Img.HIT_TWINKLE, x - sz / 2, y - sz / 2, sz, sz, false, 1f);
                }
                int n = Fx.count(gold ? 10 : 7, lv);
                for (int i = 0; i < n; i++) {
                    float an = i * 6.2832f / n + t * 2f, rr = (0.15f + 0.85f * (1f - (1f - u) * (1f - u))) * (0.6f + 0.4f * q);
                    float px = x + (float) Math.cos(an) * rr * s, py = y + (float) Math.sin(an) * rr * s - 0.7f * u * s;
                    float sz = (gold ? 0.42f : 0.6f) * (0.6f + 0.4f * q) * (1f - u) * (0.75f + 0.25f * (float) Math.sin(t * 45f + i * 1.7f)) * s;
                    p.image(gold ? Img.HIT_STAR + (i + (int) (t * 20f)) % 4 : Img.HIT_TWINKLE, px - sz / 2, py - sz / 2, sz, sz, false, 1f);
                }
                continue;
            }
            if (h[3] == Game.FX_SPIN) {
                int lv = Fx.spin;
                float q = Fx.kSpin(lv), life = 0.5f;
                if (t > life) continue;
                if (t < 0.3f) {                                    // pieno subito (si vede anche nel fermo-immagine), poi si spegne
                    float f = t / 0.3f, sz = 2.0f * q * (float) Math.pow(1f - f, 0.6f) * s;
                    p.image(Img.HIT_STAR + (int) (f * 3.9f), x - sz * 0.35f, y - sz * 0.35f, sz * 0.7f, sz * 0.7f, false, 0.85f);   // alone dorato
                    p.image(Img.HIT_TWINKLE, x - sz / 2, y - sz / 2, sz, sz, false, 1f);
                    p.image(Img.HIT_TWINKLE, x - sz * 0.3f, y - sz * 0.3f, sz * 0.6f, sz * 0.6f, false, 1f);
                }
                float u = t / life;
                int n = Fx.count(8, lv);
                for (int i = 0; i < n; i++) {
                    float an = (i - (n - 1) / 2f) * (2.2f / n), sp = (1.6f + 0.45f * ((i * 7) % 3)) * (0.6f + 0.4f * q), d = sp * (1f - (1f - u) * (1f - u));
                    float px = x + h[4] * (float) Math.cos(an) * d * s, py = y + (float) Math.sin(an) * d * s - 0.25f * u * s;
                    float sz = 0.7f * (0.6f + 0.4f * q) * (1f - u * u) * (0.7f + 0.3f * (float) Math.sin(t * 40f + i)) * s;
                    p.image(Img.HIT_TWINKLE, px - sz / 2, py - sz / 2, sz, sz, false, 1f);
                }
                continue;
            }
            int lv = Fx.jump;
            float q = Fx.k(lv);
            if (t < 0.16f) {                                       // lampo
                float f = t / 0.16f, sz = 1.6f * q * (float) Math.sin(f * Math.PI) * s;
                p.image(Img.HIT_STAR + (int) (f * 3), x - sz / 2, y - sz / 2, sz, sz, false, 1f);
            }
            if (lv >= 1) for (int r = 0; r < (lv >= 4 ? 2 : 1); r++) {     // anello d'urto, schiacciato in prospettiva (dal livello 2; al 5 sono due)
                float tr = t - r * 0.1f;
                if (tr < 0) continue;
                float rw = (1.0f + tr * 6.8f * q) * s;
                p.image(Img.HIT_RING, x - rw / 2, y - rw / 8, rw, rw / 4, false, 0.8f * (1f - tr / Game.FX_LIFE));
            }
            int n = Fx.count(7, lv);
            for (int i = 0; i < n; i++) {                          // stelline a raggiera che salgono e ricadono
                float an = i * 6.2832f / n + 0.3f, sc = 0.6f + 0.4f * q, d = 0.3f + t * 2.4f * sc, up = 0.25f + (t * 2.6f - t * t * 5f) * sc;
                float px = x + (float) Math.cos(an) * d * s, py = y - up * s + (float) Math.sin(an) * 0.25f * d * s;
                float sz = 0.42f * sc * (0.4f + 0.6f * k) * s;
                p.image(Img.HIT_STAR + ((int) (t * 30f) + i) % 4, px - sz / 2, py - sz / 2, sz, sz, false, 1f);
            }
        }
    }
}
