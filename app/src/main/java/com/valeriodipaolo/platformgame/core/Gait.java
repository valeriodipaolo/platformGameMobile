package com.valeriodipaolo.platformgame.core;

/**
 * Stile del passo del protagonista, scelto dal menu (separato per il 2D e per il 3D). Lo stile 0 è la corsa originale.
 * Gli sprite 2D di ogni stile sono ricavati dal modello 3D con lo stesso stile (tools/preview/HeroGaitSprites.java).
 */
public final class Gait {
    private Gait() {}

    public static final int COUNT = 3;
    public static final String[] NAMES = {"Originale", "Raccolta", "Radente"};

    /** Stile scelto per i livelli 2D e per quelli 3D. */
    public static volatile int style2D, style3D;

    /**
     * Parametri di ogni stile, come moltiplicatori della corsa originale: cadenza, ampiezza delle gambe, delle braccia, ritardo delle
     * braccia (radianti), braccia portate avanti (radianti, negativo = avanti), rimbalzo, morbidezza del rimbalzo (0 = a rimbalzi
     * secchi, 1 = ondulato), inclinazione in avanti, ondeggio delle spalle, rotazione del busto, sollevamento del piede, apertura
     * delle braccia. Poi, in radianti: quanto va avanti e quanto indietro la coscia (0 = come la corsa originale, che è molto
     * esagerata: circa 110 gradi per gamba), piega del gomito (negativo = avambraccio in avanti), piega fissa del ginocchio e piega in più
     * quando la gamba torna avanti; caviglia (1 = il piede non segue tutta l'inclinazione della gamba); ampiezza delle braccia (usata solo
     * se la coscia ha angoli propri).
     */
    public static final float[][] P = {
            //  cad   leg   arm   lag    off    bob   smooth lean  roll  twist lift  spread fwd   back  elbow   knee  knee2 ankle arm°
            {1.00f, 1.00f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 1.0f, 1.0f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0f, 0f},  // originale
            {1.10f, 1.00f, 1.00f, 0.00f, 0.00f, 0.45f, 0.6f, 0.55f, 0.60f, 0.70f, 0.25f, 0.8f, 0.42f, 0.60f, -0.95f, 0.00f, 0.00f, 1f, 0.55f}, // raccolta: coscia 24° avanti e 34° indietro, gomiti piegati
            {1.10f, 1.00f, 1.00f, 0.00f, 0.00f, 0.40f, 0.7f, 0.55f, 0.55f, 0.70f, 0.10f, 0.8f, 0.30f, 0.55f, -0.95f, 0.30f, 0.65f, 1f, 0.55f}, // radente: come raccolta, passo più corto davanti e ginocchia piegate
    };

    public static final int CAD = 0, LEG = 1, ARM = 2, LAG = 3, OFF = 4, BOB = 5, SMOOTH = 6, LEAN = 7, ROLL = 8, TWIST = 9, LIFT = 10, SPREAD = 11, FWD = 12, BACK = 13, ELBOW = 14, KNEE = 15, KNEE2 = 16, ANKLE = 17, ARMR = 18;
}
