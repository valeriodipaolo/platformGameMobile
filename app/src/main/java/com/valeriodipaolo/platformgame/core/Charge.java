package com.valeriodipaolo.platformgame.core;

/**
 * La batteria del robot, uguale nel 2D e nel 3D: 1 = carica, 0 = scarica. Scendendo si accorcia la giravolta, poi sparisce il doppio salto, il salto si
 * abbassa; a zero resta soltanto il salto singolo. La scaricano le casse avariate, la ridà l'acqua.
 */
public final class Charge {
    private Charge() {}

    /** Sotto questa carica la giravolta non parte più, sotto quest'altra non c'è il doppio salto. */
    public static final float NO_SPIN = 0.05f, NO_AIR = 0.5f;

    public static boolean spins(float c) { return c > NO_SPIN; }
    public static boolean doubles(float c) { return c >= NO_AIR; }
    /** Quanto dura al massimo la giravolta (min quando è un tocco) e quanto si aspetta per la prossima. */
    public static float spinMax(float c, float min, float max) { return min + (max - min) * c; }
    public static float spinPause(float c, float full) { return full * (1f + 1.5f * (1f - c)); }
    /** Spinta del salto, in frazione di quella piena. */
    public static float jump(float c) { return 0.9f + 0.1f * c; }

    /** La batteria sotto i cuori: si vede solo nei livelli in cui può scaricarsi. blink = appena cambiata. */
    public static void draw(Painter p, float right, float top, float s, float c, float time, float blink) {
        float w = 1.36f * s, h = 0.46f * s, x = right - w - 0.1f * s, e = 0.05f * s;
        int col = c > 0.6f ? 0xFF6FE05A : c > 0.3f ? 0xFFFFC93C : 0xFFFF5340;
        boolean low = c <= NO_SPIN, on = !low || time % 0.9f < 0.55f;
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
