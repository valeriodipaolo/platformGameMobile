package com.valeriodipaolo.platformgame.core;

/**
 * Intensità degli effetti dei colpi, scelta nel menu (due selettori, cinque livelli crescenti): una per il salto a segno
 * (nemici, casse, fiori-molla), una per la giravolta e una per la raccolta di gemme e gettone d'oro. Vale per il 2D e il 3D. Il livello 3 è l'effetto di partenza.
 */
public final class Fx {
    public static final int LEVELS = 5;
    public static final String[] NAMES = {"1 MINIMO", "2 LEGGERO", "3 MEDIO", "4 FORTE", "5 MASSIMO"};
    /** Livello scelto, da 0 a 4. */
    public static volatile int jump = 2, spin = 2, pick = 2;
    private static final float[] K = {0.45f, 0.7f, 1f, 1.35f, 1.8f};

    private Fx() {}

    /** Fattore di grandezza dell'effetto per il livello (0..4). */
    public static float k(int level) { return K[Math.max(0, Math.min(LEVELS - 1, level))]; }

    /** Quante particelle, partendo da quante ce ne sono al livello 3. */
    public static int count(int base, int level) { return Math.max(2, Math.round(base * (0.35f + 0.65f * k(level)))); }
}
