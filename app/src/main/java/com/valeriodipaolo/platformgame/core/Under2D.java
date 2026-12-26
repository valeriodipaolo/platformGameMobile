package com.valeriodipaolo.platformgame.core;

/**
 * Il sottosuolo dei livelli 2D (Level.deep): in fondo la caverna con le sue colonne, davanti le radici degli alberi di sopra, poi la terra coi sassi, il
 * muschio sul pavimento, le radichette che pendono dal soffitto, funghi luminosi, cristalli, ragnatele. Le immagini le fa tools/gen_sottosuolo.py.
 */
final class Under2D {
    private Under2D() {}

    /** Una fascia di fondo che si ripete, tagliata fra le colonne a e b: k = quanto segue la camera (1 = come il terreno). */
    private static void band(Painter p, int img, float a, float b, float cam, float k, float top, float h, float s, float al) {
        float w = h * p.aspect(img), off = cam * (1f - k); a = Math.max(a, cam - 0.5f);
        for (float x = a; x < b; ) {
            float u = (x - off) / w; u -= (float) Math.floor(u); if (u > 0.9999f) u = 0f;
            float l = Math.min(b - x, (1f - u) * w); p.quad(img, u, 0f, u + l / w, 1f, (x - cam) * s, top * s, (x + l - cam) * s, top * s, h * s, al); x += Math.max(l, 0.001f);
        }
    }

    static boolean earth(Level lv, int x, int y) { if (y >= lv.h) return lv.get(x, lv.h - 1) == Level.ROCK || lv.get(x, lv.h - 1) == Level.GROUND || !lv.underground(x); char c = lv.get(x, y); return c == Level.ROCK || c == Level.GROUND || y >= lv.surfaceH && !lv.underground(x) || lv.slope(x, y); }

    /** Tutto quello che sta dietro al terreno. */
    static void behind(Game g, Painter p, float s) {
        Level lv = g.level; float cam = g.camX, a = Math.max(lv.underX0, cam - 0.5f), b = Math.min(lv.underX1 + 1, cam + g.viewW + 0.5f), top = lv.surfaceH, t = g.time;
        if (a >= b) return;
        band(p, Img.U2_FAR, a, b, cam, 0.42f, top, lv.h - top, s, 1f); band(p, Img.U2_ROOTS, a, b, cam, 0.72f, top, (lv.h - top) * 0.92f, s, 1f);
        int g0 = lv.surfaceH - 2;                                     // le due bocche: dietro c'è la parete di terra, sempre più buia: si capisce che lì si scende
        for (int x = (int) Math.floor(a); x < b; x++) if (lv.underground(x) && lv.get(x, g0 + 1) != Level.GROUND) {
            float x0 = Math.round((x - cam) * s), x1 = Math.round((x + 1 - cam) * s), y0 = Math.round(g0 * s), y1 = Math.round((g0 + 1) * s), y2 = Math.round((g0 + 2) * s);
            tile(p, x, g0, x0, y0 + 0.30f * s, x1, y1 + 0.30f * s); tile(p, x, g0 + 1, x0, y1, x1, y2);
            for (int i = 0; i < 9; i++) p.rect(x0, y0 + (0.30f + 0.19f * i) * s, x1 - x0, 0.19f * s + 1f, 0x60 + 14 * i << 24 | 0x0E0805);
            p.cell(Img.U2_CEIL, x & 7, 0, 8, 1, x0, y0 - 0.30f * s, x1 - x0, 154f / 96f * s, true);
        }
        for (int x = (int) a; x <= (int) b; x++) if (lv.underground(x) && lv.get(x, lv.h - 1) == Level.EMPTY)      // i vuoti: giù è nero
            for (int i = 0; i < 14; i++) p.rect(Math.round((x - cam) * s), Math.round((lv.h - 2.8f + 0.2f * i) * s), Math.round((x + 1 - cam) * s) - Math.round((x - cam) * s), Math.round((lv.h - 2.6f + 0.2f * i) * s) - Math.round((lv.h - 2.8f + 0.2f * i) * s), Math.min(250, 10 + 5 * i * (i + 1) / 3 + 14 * i) << 24 | 0x0B0806);
        for (float[] q : lv.decor) {
            int img = (int) q[0]; float w = q[3], h = w / p.aspect(img); if (q[1] + w < cam || q[1] - w > cam + g.viewW) continue;
            boolean hang = img == Img.U2_STALA || img == Img.U2_WEB, glow = img >= Img.U2_GLOW && img < Img.U2_STALA;
            float x = q[1] - (img == Img.U2_WEB ? 0f : w / 2), y = hang ? q[2] - 0.12f : q[2] - h + 0.10f;
            if (glow) { float k = w * (1.9f + 0.12f * (float) Math.sin(t * 1.7f + q[1])); p.image((img - Img.U2_GLOW) % 2 == 0 ? Img.HV_SPARK : Img.HV_SPARK, (q[1] - k / 2 - cam) * s, (q[2] - h * 0.55f - k / 2) * s, k * s, k * s, false, 0.10f + 0.03f * (float) Math.sin(t * 1.7f + q[1])); }
            p.image(img, (x - cam) * s, y * s, w * s, h * s, q[4] > 0, 1f);
        }
        for (int[] d : lv.decks) if (d[1] >= lv.surfaceH) p.image(Img.U2_BRIDGE, (d[0] - 0.5f - cam) * s, (d[1] - 64f / 96f) * s, 6f * s, 150f / 96f * s, false, 1f);
    }

    /** Una casella di terra: la trama è larga otto caselle. */
    static void tile(Painter p, int tx, int ty, float x0, float y0, float x1, float y1) { p.cell(Img.U2_MASS, tx & 7, ty & 7, 8, 8, x0, y0, x1 - x0, y1 - y0, false); }

    /** Il pendio: terra scura sotto la diagonale, e sopra la fascia d'erba del prato. */
    static void slope(Painter p, int tx, int ty, boolean down, float x0, float y0, float x1, float y1) {
        float u = (tx & 7) / 8f, v = (ty & 7) / 8f; p.quad(Img.U2_MASS, u, v, u + 0.125f, v + 0.125f, x0, down ? y0 : y1, x1, down ? y1 : y0, y1 - y0 + 1f, 1f);
        p.image(Img.U2_SLOPE, x0, y1 - Renderer.SLOPE_TOP * (y1 - y0), x1 - x0, (Renderer.SLOPE_TOP + Renderer.SLOPE_BOT) * (y1 - y0), down, 1f);
    }

    /** I bordi, sopra le caselle: pareti, soffitto, pavimento; poi i funghi a molla. */
    static void edges(Game g, Painter p, float s) {
        Level lv = g.level; float cam = g.camX; int a = Math.max(lv.underX0, (int) Math.floor(cam) - 1), b = Math.min(lv.underX1, (int) Math.floor(cam + g.viewW) + 1);
        for (int pass = 0; pass < 3; pass++) for (int x = a; x <= b; x++) for (int y = lv.surfaceH - 1; y < lv.h; y++) {
            char c = lv.get(x, y); if (c != Level.ROCK && c != Level.GROUND) continue;
            float x0 = Math.round((x - cam) * s), x1 = Math.round((x + 1 - cam) * s);
            if (pass == 0 && y >= lv.surfaceH) {
                if (!earth(lv, x - 1, y)) p.cell(Img.U2_WALL, 0, y & 7, 1, 8, x0 - 22f / 96f * s, Math.round(y * s), s, Math.round((y + 1) * s) - Math.round(y * s), false);
                if (!earth(lv, x + 1, y)) p.cell(Img.U2_WALL, 0, y + 3 & 7, 1, 8, x1 + 22f / 96f * s - s, Math.round(y * s), s, Math.round((y + 1) * s) - Math.round(y * s), true);
            }
            if (pass == 1 && y + 1 < lv.h && g.camY > 0.4f && !earth(lv, x, y + 1)) p.cell(Img.U2_CEIL, x & 7, 0, 8, 1, x0, (y + 1 - 70f / 96f) * s, x1 - x0, 154f / 96f * s, false);
            if (pass == 2 && y > lv.surfaceH && !earth(lv, x, y - 1)) p.cell(Img.U2_FLOOR, x & 7, 0, 8, 1, x0, (y - 40f / 96f) * s, x1 - x0, 136f / 96f * s, false);
        }
        for (int x = a; x <= b; x++) for (int y = lv.surfaceH; y < lv.h; y++) if (lv.get(x, y) == Level.MUSH && lv.get(x - 1, y) != Level.MUSH) {
            float k = g.springTx == x && g.springTy == y && g.springAge < 0.45f ? (float) (Math.exp(-6f * g.springAge) * Math.cos(g.springAge * 26f)) * 0.34f : 0.012f * (float) Math.sin(g.time * 2f + x), w = 2.2f * (1f + 0.5f * k), h = 132f / 216f * 2.2f * (1f - k);
            p.image(Img.U2_SHROOM, (x + 1 - w / 2 - cam) * s, (y + 1.08f - h) * s, w * s, h * s, false, 1f);
        }
    }

    /** Davanti a tutto: la luce che entra dalle due bocche e le spore che salgono. */
    static void front(Game g, Painter p, float s) {
        Level lv = g.level; float cam = g.camX, t = g.time;
        for (int k = 0; k < 2; k++) { float x = k == 0 ? lv.underX0 + 7f : lv.underX1 - 17f; p.image(Img.U2_RAY, (x - cam) * s, (lv.surfaceH - 0.1f) * s, 9f * s, 10.6f * s, k == 1, 0.80f + 0.12f * (float) Math.sin(t * 0.7f + k)); }
        for (int i = 0; i < 46; i++) {
            float sp = 0.03f + 0.03f * Renderer.hr(31, i), ph = (t * sp + Renderer.hr(37, i)) % 1f, span = g.viewW + 4f, x = ((Renderer.hr(41, i) * span - cam * (0.6f + 0.5f * Renderer.hr(43, i))) % span + span) % span - 2f + 0.5f * (float) Math.sin(t * 0.6f + i), wx = cam + x;
            float y = lv.h - 1.6f - ph * 9.5f; if (wx < lv.underX0 + 11 || wx > lv.underX1 - 11 || lv.solid((int) wx, (int) y)) continue;
            float z = (0.10f + 0.14f * Renderer.hr(47, i)) * s; p.image(Img.HV_SPARK, x * s - z / 2, y * s - z / 2, z, z, false, 0.75f * (float) Math.sin(Math.PI * ph) * (0.55f + 0.45f * (float) Math.sin(t * 2.4f + i * 1.3f)));
        }
    }
}
