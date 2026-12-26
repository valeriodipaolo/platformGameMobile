package com.valeriodipaolo.platformgame.core;

/**
 * L'energia del robot, uguale nel 2D e nel 3D. Non dipende dal livello: è qualcosa che gli succede da fuori, e per ora la si accende e si spegne dal menu.
 * Con l'energia c'è tutto; senza, resta soltanto il salto singolo (alto come sempre): niente doppio salto e niente giravolta. L'acqua con le bolle la ridà.
 */
public final class Charge {
    private Charge() {}

    /** Si gioca senza energia (interruttore del menu). */
    public static volatile boolean off = false;

    /** Con quanta energia si comincia un livello. */
    public static float start() { return off ? 0f : 1f; }
    /** La prima bolla ridà la giravolta, la seconda il doppio salto. */
    public static boolean spins(float c) { return c > 0.05f; }
    public static boolean doubles(float c) { return c > 0.3f; }

    /** La batteria sotto i cuori: si vede solo se si è cominciato senza energia. blink = appena cambiata. */
    public static void draw(Painter p, float right, float top, float s, float c, float time, float blink) {
        float w = 1.36f * s, h = 0.46f * s, x = right - w - 0.1f * s, e = 0.05f * s;
        int col = c > 0.6f ? 0xFF6FE05A : c > 0.3f ? 0xFFFFC93C : 0xFFFF5340;
        boolean low = !spins(c), on = !low || time % 0.9f < 0.55f;
        p.rect(x - e, top - e, w + 2 * e, h + 2 * e, blink > 0f ? 0xFFFFFFFF : 0xE0101418);
        p.rect(x + w + e, top + h * 0.28f, 0.09f * s, h * 0.44f, blink > 0f ? 0xFFFFFFFF : 0xE0101418);
        p.rect(x, top, w, h, 0xFF2B3138);
        int n = 5; float g = 0.05f * s, cw = (w - g * (n + 1)) / n;
        for (int i = 0; i < n; i++) {
            float k = Math.max(0f, Math.min(1f, c * n - i));
            if (k > 0.02f) p.rect(x + g + i * (cw + g), top + g + (h - 2 * g) * (1f - k), cw, (h - 2 * g) * k, col);
        }
        if (low && on) p.text("SCARICO", x + w / 2, top + h * 0.72f, 0.3f * s, Painter.ALIGN_CENTER, 0xFFFF8A80);
    }
}
