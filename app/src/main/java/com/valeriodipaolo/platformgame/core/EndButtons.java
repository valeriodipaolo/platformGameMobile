package com.valeriodipaolo.platformgame.core;

/**
 * Fine del livello: due pulsanti in fondo alla schermata. Finito: RICOMINCIA a sinistra e, a destra, il livello successivo (o il menu, dopo
 * l'ultimo; nella storia la mappa). Finiti i punti vita: RIPROVA, oppure la mappa o il menu. Stessa geometria nel 2D e nel 3D; s = pixel per casella (altezza dello schermo / 12).
 */
public final class EndButtons {
    public static final int NONE = 0, RESTART = 1, NEXT = 2;

    private EndButtons() {}

    public static float w(float s) { return 4.6f * s; }
    public static float h(float s) { return 1.25f * s; }
    public static float y(float s) { return 8.6f * s; }
    public static float x(int which, float sw, float s) { return which == RESTART ? sw / 2 - w(s) - 0.4f * s : sw / 2 + 0.4f * s; }

    public static String label(int which, int levelId, boolean won) {
        if (which == RESTART) return won ? "RICOMINCIA" : "RIPROVA";
        if (Story.on) return "MAPPA";
        if (!won) return "MENU";
        int n = Levels.next(levelId);
        return n == 0 ? "MENU" : "LIVELLO " + (Levels.slot(n) + 1);
    }

    /** Disegna i due pulsanti (in evidenza quello che di solito si vuole). */
    public static void draw(Painter p, float sw, float s, int levelId, boolean won) {
        for (int k = RESTART; k <= NEXT; k++) {
            float bx = x(k, sw, s), by = y(s);
            p.rect(bx, by, w(s), h(s), 0xFFFFE082);
            p.rect(bx + 0.06f * s, by + 0.06f * s, w(s) - 0.12f * s, h(s) - 0.12f * s, (k == NEXT) == won ? 0xFF2E7D32 : 0xFF37474F);
            p.text(label(k, levelId, won), bx + w(s) / 2, by + h(s) * 0.66f, 0.5f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        }
    }

    /** Quale pulsante sta sotto il tocco (con un po' di margine attorno). */
    public static int hit(float tx, float ty, float sw, float sh) {
        float s = sh / 12f, m = 0.35f * s;
        for (int k = RESTART; k <= NEXT; k++) {
            float bx = x(k, sw, s), by = y(s);
            if (tx >= bx - m && tx <= bx + w(s) + m && ty >= by - m && ty <= by + h(s) + m) return k;
        }
        return NONE;
    }
}
