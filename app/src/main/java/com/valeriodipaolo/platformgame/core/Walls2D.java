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

    static int sheet(int theme) { return Img.W2_WALLS + Math.max(0, Math.min(5, theme)); }

    static void tile(Level lv, Painter p, int x, int y, float x0, float y0, float x1, float y1, float s, float alpha) {
        int h = side(joins(lv, x - 1, y), joins(lv, x + 1, y)), v = side(joins(lv, x, y - 1), joins(lv, x, y + 1)), i = h * 4 + (x & 3), j = v * 4 + (y & 3);
        float e = 0.4f / 1280f;                                        // mezzo pixel dentro il pezzo: i vicini nell'atlante non si affacciano
        if (alpha >= 1f) p.cell(sheet(lv.theme), i, j, 16, 16, x0, y0, x1 - x0, y1 - y0, false);
        else p.quad(sheet(lv.theme), i / 16f + e, j / 16f + e, (i + 1) / 16f - e, (j + 1) / 16f - e, x0, y0, x1, y0, y1 - y0, alpha);
        if (lv.theme == 5 || v == 1 || v == 2) return;
        int f = lv.theme == 4 ? Img.SP_FRINGE : lv.theme == 3 ? Img.FR_FRINGE : lv.theme == 2 ? Img.AR_FRINGE : lv.theme == 1 ? Img.AU_FRINGE : Img.FRINGE;      // l'erba, le foglie o la neve che spuntano dal bordo
        float a = (h == 0 || h == 3) ? 0.07f * s : 0f, b = (h == 2 || h == 3) ? 0.07f * s : 0f;
        p.image(f, x0 + a, y0 - 0.27f * s, x1 - x0 - a - b, 0.31f * s, false, alpha);
    }
}
