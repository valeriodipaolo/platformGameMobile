package com.valeriodipaolo.platformgame.core;

/**
 * Stile del passo del protagonista, scelto dal menu (separato per il 2D e per il 3D). Lo stile 0 è la corsa originale; gli altri sono la stessa corsa con sempre meno enfasi
 * (gambe e braccia meno alte, meno rimbalzo).
 * Gli sprite 2D di ogni stile sono ricavati dal modello 3D con lo stesso stile (tools/preview/HeroGaitSprites.java).
 */
public final class Gait {
    private Gait() {}

    public static final int COUNT = 5;
    public static final String[] NAMES = {"Originale", "Misurata", "Composta", "Tranquilla", "Sobria"};

    /** Stile scelto per i livelli 2D e per quelli 3D. */
    public static volatile int style2D, style3D;

    /**
     * Parametri di ogni stile, come moltiplicatori della corsa originale: cadenza, ampiezza delle gambe, delle braccia, ritardo delle
     * braccia (radianti), braccia portate avanti (radianti, negativo = avanti), rimbalzo, morbidezza del rimbalzo (0 = a rimbalzi
     * secchi, 1 = ondulato), inclinazione in avanti, ondeggio delle spalle, rotazione del busto, sollevamento del piede, apertura
     * delle braccia.
     */
    public static final float[][] P = {
            //  cad   leg   arm   lag    off    bob   smooth lean  roll  twist lift  spread
            {1.00f, 1.00f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 1.0f, 1.0f},   // originale
            {1.00f, 0.80f, 0.65f, 0.00f, 0.00f, 0.75f, 0.3f, 0.90f, 0.85f, 0.80f, 0.65f, 0.85f}, // misurata: un po' meno ampia
            {1.03f, 0.70f, 0.50f, 0.00f, 0.00f, 0.60f, 0.5f, 0.80f, 0.70f, 0.65f, 0.50f, 0.75f}, // composta
            {1.06f, 0.60f, 0.38f, 0.00f, 0.00f, 0.45f, 0.7f, 0.70f, 0.60f, 0.55f, 0.38f, 0.65f}, // tranquilla
            {1.10f, 0.50f, 0.28f, 0.00f, 0.00f, 0.35f, 0.9f, 0.60f, 0.50f, 0.45f, 0.28f, 0.55f}, // sobria: passo corto, braccia quasi ferme
    };

    public static final int CAD = 0, LEG = 1, ARM = 2, LAG = 3, OFF = 4, BOB = 5, SMOOTH = 6, LEAN = 7, ROLL = 8, TWIST = 9, LIFT = 10, SPREAD = 11;
}
