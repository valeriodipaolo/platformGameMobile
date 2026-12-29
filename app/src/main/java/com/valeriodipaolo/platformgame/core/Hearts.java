package com.valeriodipaolo.platformgame.core;

/** I punti vita in alto a destra, uguali nel 2D e nel 3D: un cuore per ognuno finché ci stanno in due file, poi un cuore solo e il conto. */
public final class Hearts {
    private Hearts() {}

    private static final int ROW = 8;

    /** right = bordo destro; s = pixel per casella; t = da quanto si è guadagnato l'ultimo. */
    public static void draw(Painter p, float right, float s, int hp, int max, float t) {
        float z = 0.66f * s, step = 0.72f * s, top = 0.36f * s, pop = t < 0.6f ? 1f + 0.55f * (float) Math.sin(t / 0.6f * Math.PI) : 1f;
        if (max > 2 * ROW) {
            float w = z * 1.15f * pop; String n = hp + "/" + max;
            p.text(n, right, 0.95f * s, 0.5f * s, Painter.ALIGN_RIGHT, 0xFFFFFFFF);
            float x = right - 0.27f * s * n.length() - 0.5f * s;
            p.image(Img.HEART, x - w / 2, top + z / 2 - w / 2, w, w, false, 1f);
            return;
        }
        for (int i = 0; i < max; i++) {                                                 // il primo a destra; si svuotano da sinistra
            float w = z * (i == hp - 1 ? pop : 1f), cx = right - z / 2 - (i % ROW) * step, cy = top + z / 2 + (i / ROW) * step;
            p.image(i < hp ? Img.HEART : Img.HEART_OFF, cx - w / 2, cy - w / 2, w, w, false, 1f);
        }
    }
}
