package com.valeriodipaolo.platformgame.core;

/** I punti vita in alto a destra, uguali nel 2D e nel 3D: un cuore per ognuno finché ci stanno in due file, poi un cuore solo e il conto. */
public final class Hearts {
    private Hearts() {}

    private static final int ROW = 8;

    /** right = bordo destro; s = pixel per casella; lives = vite rimaste in questo livello, spare = vite extra (dorate, non tornano). */
    public static void draw(Painter p, float right, float s, int hp, int max, int lives, int spare) {
        float z = 0.66f * s, step = 0.72f * s, top = 0.36f * s; int rows = 1;
        if (max > 2 * ROW) {
            String n = hp + "/" + max; p.text(n, right, 0.95f * s, 0.5f * s, Painter.ALIGN_RIGHT, 0xFFFFFFFF);
            p.image(Img.HEART, right - 0.27f * s * n.length() - 0.5f * s - z / 2, top, z, z, false, 1f);
        } else {
            rows = (max + ROW - 1) / ROW;
            for (int i = 0; i < max; i++) p.image(i < hp ? Img.HEART : Img.HEART_OFF, right - z - (i % ROW) * step, top + (i / ROW) * step, z, z, false, 1f);      // il primo a destra; si svuotano da sinistra
        }
        if (lives >= Story.ENDLESS) return;                                             // infinite: non c'è niente da contare
        float y = top + rows * step + 0.04f * s, x = right;
        if (spare > 0) x = count(p, x, y, s, Img.LIFE_EXTRA, spare, 0xFFFFE082) - 0.35f * s;
        count(p, x, y, s, Img.LIFE, lives, 0xFFFFFFFF);
    }
    /** Icona e numero, allineati a destra in x; restituisce dove cominciano. */
    static float count(Painter p, float x, float y, float s, int img, int n, int ink) {
        String t = Integer.toString(n); float z = 0.80f * s, w = 0.32f * s * t.length() + 0.08f * s;
        p.text(t, x, y + 0.60f * s, 0.54f * s, Painter.ALIGN_RIGHT, ink); p.image(img, x - w - z, y, z, z, false, 1f); return x - w - z;
    }
}
