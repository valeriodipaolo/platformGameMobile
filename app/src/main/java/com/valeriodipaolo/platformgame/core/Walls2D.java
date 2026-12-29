package com.valeriodipaolo.platformgame.core;

/**
 * La pietra dei livelli 2D (muri, mensole, gradoni, torre del portone): una superficie continua che segue la forma, non blocchetti in fila.
 * Per ogni casella sceglie dall'atlante della stagione (tools/gen_pareti2d.py) il pezzo giusto secondo i lati scoperti; la trama prosegue
 * da una casella all'altra. Nel cielo le file sottili diventano da sole colonne scanalate e architravi di marmo.
 */
final class Walls2D {
    private Walls2D() {}

    private static boolean stone(char c) { return c == Level.STONE || c == Level.FAKE; }

    /** La casella (x, y) continua la pietra accanto? Nelle rocce anche il terreno: il muro ne esce, senza una fessura in mezzo. */
    private static boolean joins(Level lv, int x, int y) {
        if (x < 0 || x >= lv.w || y < 0) return true;
        if (y >= lv.h) return true;
        char c = lv.get(x, y);
        return stone(c) || lv.theme != 5 && (c == Level.GROUND || c == Level.FAKE_GROUND || lv.slope(x, y));
    }

    /** I lati scoperti di una riga o di una colonna: 0 prima, 1 nessuno, 2 dopo, 3 tutti e due. */
    private static int side(boolean before, boolean after) { return before ? after ? 1 : 2 : after ? 0 : 3; }

    static int sheet(Level lv, int y) { return lv.walls >= 0 ? lv.walls : lv.theme >= 6 ? y <= lv.snow ? Img.NE_GROUND + 1 : Img.world(lv.theme, Img.L_WALLS) : sheet(lv.theme); }
    static int sheet(int theme) { return Img.W2_WALLS + Math.max(0, Math.min(5, theme)); }

    static int fringe(Level lv, int y) { return y <= lv.snow ? Img.NE_GROUND + 3 : Img.world(lv.theme, Img.L_FRINGE); }

    private static boolean soil(Level lv, int x, int y) {
        if (x < 0 || x >= lv.w || y >= lv.h) return true;
        if (y < 0) return false;
        char c = lv.get(x, y); return c == Level.GROUND || c == Level.FAKE_GROUND || lv.slope(x, y) || c == Level.STONE && lv.get(x, y - 1) != Level.STONE && lv.get(x, y - 1) != Level.EMPTY;
    }
    /** Il terreno dei mondi aggiunti: anche lui una superficie sola, col manto in cima. */
    static void ground(Level lv, Painter p, int x, int y, float x0, float y0, float x1, float y1, float s, float alpha) {
        boolean top = lv.get(x, y - 1) == Level.GROUND || lv.get(x, y - 1) == Level.FAKE_GROUND || lv.slope(x, y - 1);
        int h = side(soil(lv, x - 1, y), soil(lv, x + 1, y)), v = side(top, soil(lv, x, y + 1) || lv.get(x, y + 1) == Level.STONE), i = h * 4 + (x & 3), sh = y <= lv.snow ? Img.NE_GROUND : Img.world(lv.theme, Img.L_GROUND); float e = 0.4f / 1280f; boolean dark = !top && lv.inner(x, y - 1) > 0; int j = (dark ? v == 3 ? 2 : 1 : v) * 4 + (y & 3);      // sotto terra il pavimento è di terra battuta: niente erba
        if (alpha >= 1f) p.cell(sh, i, j, 16, 16, x0, y0, x1 - x0, y1 - y0, false); else p.quad(sh, i / 16f + e, j / 16f + e, (i + 1) / 16f - e, (j + 1) / 16f - e, x0, y0, x1, y0, y1 - y0, alpha);
        if (top) return;
        float a = (h == 0 || h == 3) ? 0.07f * s : 0f, b = (h == 2 || h == 3) ? 0.07f * s : 0f;
        if (dark) p.image(y <= lv.snow ? Img.NE_RIM : Img.MO_RIM, x0 + a, y0 - 0.13f * s, x1 - x0 - a - b, 0.30f * s, false, alpha); else p.image(fringe(lv, y), x0 + a, y0 - 0.27f * s, x1 - x0 - a - b, 0.31f * s, false, alpha);
    }

    static void tile(Level lv, Painter p, int x, int y, float x0, float y0, float x1, float y1, float s, float alpha) {
        int h = side(joins(lv, x - 1, y), joins(lv, x + 1, y)), v = side(joins(lv, x, y - 1), joins(lv, x, y + 1)), i = h * 4 + (x & 3); boolean dark = lv.theme >= 6 && (v == 0 || v == 3) && lv.inner(x, y - 1) > 0; int j = (dark ? v == 3 ? 2 : 1 : v) * 4 + (y & 3);
        float e = 0.4f / 1280f;                                        // mezzo pixel dentro il pezzo: i vicini nell'atlante non si affacciano
        if (alpha >= 1f) p.cell(sheet(lv, y), i, j, 16, 16, x0, y0, x1 - x0, y1 - y0, false);
        else p.quad(sheet(lv, y), i / 16f + e, j / 16f + e, (i + 1) / 16f - e, (j + 1) / 16f - e, x0, y0, x1, y0, y1 - y0, alpha);
        if (lv.theme == 5 || v == 1 || v == 2) return;
        int f = lv.theme >= 6 ? fringe(lv, y) : lv.theme == 4 ? Img.SP_FRINGE : lv.theme == 3 ? Img.FR_FRINGE : lv.theme == 2 ? Img.AR_FRINGE : lv.theme == 1 ? Img.AU_FRINGE : Img.FRINGE;      // l'erba, le foglie o la neve che spuntano dal bordo
        float a = (h == 0 || h == 3) ? 0.07f * s : 0f, b = (h == 2 || h == 3) ? 0.07f * s : 0f;
        if (dark) p.image(y <= lv.snow ? Img.NE_RIM : Img.MO_RIM, x0 + a, y0 - 0.13f * s, x1 - x0 - a - b, 0.30f * s, false, alpha); else p.image(f, x0 + a, y0 - 0.27f * s, x1 - x0 - a - b, 0.31f * s, false, alpha);
    }
}
