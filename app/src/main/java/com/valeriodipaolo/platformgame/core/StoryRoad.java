package com.valeriodipaolo.platformgame.core;

/**
 * La strada della mappa: dove sta ogni livello e la curva che li unisce, uguali per chi disegna i fondali (tools/gen_mappa.py, attraverso tools/preview/DumpRoad) e
 * per chi li gioca. Misure in altezze di schermo: ogni tema è largo WIDE, uno di seguito all'altro.
 */
public final class StoryRoad {
    private StoryRoad() {}

    public static final float WIDE = 2.2f;
    /** Un posto per livello, nell'ordine di gioco. */
    public static final float[] X, Y;
    /** Tratti di curva fra un livello e il successivo, con STEPS punti ciascuno. */
    public static final int STEPS = 24;

    static {
        int n = Levels.ORDER.length; X = new float[n]; Y = new float[n];
        for (int g = 0, k = 0; g < Levels.GROUPS.length; g++) {
            int m = Levels.GROUPS[g].length; float gap = (WIDE - 0.36f) / (m - 1), wave = m > 10 ? 1.30f : m > 7 ? 1.55f : 1.95f;
            for (int i = 0; i < m; i++, k++) {
                float u = i * wave + g * 2.1f;
                X[k] = g * WIDE + 0.18f + i * gap + (i == 0 || i == m - 1 ? 0f : 0.20f * gap * (float) Math.sin(i * 2.3f + g));
                Y[k] = 0.515f + 0.175f * (float) Math.sin(u) + 0.035f * (float) Math.sin(2.7f * u + g);
            }
        }
    }

    /** Il punto a frazione u (0..1) fra il livello i e il successivo. */
    public static void at(int i, float u, float[] out) {
        int n = X.length; if (i >= n - 1) { i = n - 2; u = 1f; } int a = Math.max(0, i - 1), b = i, c = i + 1, d = Math.min(n - 1, i + 2);
        out[0] = spline(X[a], X[b], X[c], X[d], u); out[1] = spline(Y[a], Y[b], Y[c], Y[d], u);
    }
    private static float spline(float p, float a, float b, float q, float u) { float m = (b - p) * 0.42f, k = (q - a) * 0.42f, u2 = u * u, u3 = u2 * u; return (2 * u3 - 3 * u2 + 1) * a + (u3 - 2 * u2 + u) * m + (3 * u2 - 2 * u3) * b + (u3 - u2) * k; }

    /** Il tema in cui si trova l'ascissa x. */
    public static int group(float x) { return Math.max(0, Math.min(Levels.GROUPS.length - 1, (int) (x / WIDE))); }
    /** Il tema di un livello, per posizione. */
    public static int groupOf(int slot) { int g = 0; while (slot >= Levels.GROUPS[g].length) slot -= Levels.GROUPS[g++].length; return g; }
    public static int first(int g) { int n = 0; for (int i = 0; i < g; i++) n += Levels.GROUPS[i].length; return n; }
}
