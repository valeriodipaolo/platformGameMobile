package com.valeriodipaolo.platformgame.core;

/**
 * Intensità degli effetti dei colpi, scelta nel menu (due selettori, cinque livelli crescenti): una per il salto a segno
 * (nemici, casse, fiori-molla), una per la giravolta e una per la raccolta di gemme e gettone d'oro. Vale per il 2D e il 3D. Il livello 3 è l'effetto di partenza.
 */
public final class Fx {
    public static final int LEVELS = 5;
    public static final String[] NAMES = {"1 MINIMO", "2 LEGGERO", "3 MEDIO", "4 FORTE", "5 MASSIMO"};
    /** Livello scelto, da 0 a 4. */
    public static volatile int jump = 1, spin = 0, pick = 2;      // salto, giravolta e gemme fissi ai livelli scelti (2, 1, 3)
    /** Colpo subito dal robot e attacco inefficace (cassa rinforzata, giravolta sul guscio): regolabili dal menu. */
    public static volatile int hurt = 2, dud = 2;
    private static final float[] K = {0.45f, 0.7f, 1f, 1.35f, 1.8f};

    private Fx() {}

    /** Fattore di grandezza dell'effetto per il livello (0..4). */
    public static float k(int level) { return K[Math.max(0, Math.min(LEVELS - 1, level))]; }

    private static final float[] KSPIN = {1.0f, 1.35f, 1.75f, 2.2f, 2.8f};
    private static final float[] STOP = {0f, 0.035f, 0.055f, 0.075f, 0.1f}, SHAKE = {0f, 0.12f, 0.2f, 0.3f, 0.42f};

    /** Grandezza dell'effetto della giravolta: il livello 1 vale quanto il vecchio livello 3, il 5 molto di più. */
    public static float kSpin(int level) { return KSPIN[Math.max(0, Math.min(LEVELS - 1, level))]; }

    /** Fermo-immagine al colpo della giravolta (secondi): dà peso al colpo. */
    public static float hitStop(int level) { return STOP[Math.max(0, Math.min(LEVELS - 1, level))]; }

    /** Scossa della camera al colpo della giravolta (3D). */
    public static float shake(int level) { return SHAKE[Math.max(0, Math.min(LEVELS - 1, level))]; }

    private static final float[] HSTOP = {0f, 0f, 0.05f, 0.08f, 0.12f}, HSHAKE = {0f, 0.15f, 0.25f, 0.38f, 0.55f}, VIGN = {0.3f, 0.45f, 0.6f, 0.75f, 0.9f};

    /** Colpo subito: fermo-immagine, scossa della camera (3D), intensità del bordo rosso dello schermo. */
    public static float hurtStop(int level) { return HSTOP[Math.max(0, Math.min(LEVELS - 1, level))]; }
    public static float hurtShake(int level) { return HSHAKE[Math.max(0, Math.min(LEVELS - 1, level))]; }
    public static float vignette(int level) { return VIGN[Math.max(0, Math.min(LEVELS - 1, level))]; }

    /** Quante particelle, partendo da quante ce ne sono al livello 3. */
    public static int count(int base, int level) { return Math.max(2, Math.round(base * (0.35f + 0.65f * k(level)))); }
}
