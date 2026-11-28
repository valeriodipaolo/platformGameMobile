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
     * delle braccia, ampiezza della gamba
     * quando va avanti e quando va indietro, piega del gomito (radianti, negativo = avambraccio in avanti), piega del ginocchio fissa e in più quando la gamba
     * torna avanti (radianti), caviglia (1 = il piede non segue tutta l'inclinazione della gamba).
     */
    public static final float[][] P = {
            //  cad   leg   arm   lag    off    bob   smooth lean  roll  twist lift  spread fwd   back  elbow   knee  knee2 ankle
            {1.00f, 1.00f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 1.0f, 1.0f, 1.00f, 1.00f, 0.00f, 0.00f, 0.00f, 0f},  // originale
            {1.00f, 1.00f, 0.80f, 0.00f, 0.00f, 0.80f, 0.4f, 0.90f, 0.85f, 0.85f, 0.45f, 0.8f, 0.55f, 1.25f, -1.25f, 0.00f, 0.00f, 1f}, // raccolta: poco avanti, più indietro, gomiti piegati
            {1.00f, 1.00f, 0.80f, 0.00f, 0.00f, 0.70f, 0.5f, 0.90f, 0.80f, 0.85f, 0.15f, 0.8f, 0.38f, 1.25f, -1.25f, 0.45f, 0.70f, 1f}, // radente: come raccolta, piedi più bassi in avanti e ginocchia piegate
    };

    public static final int CAD = 0, LEG = 1, ARM = 2, LAG = 3, OFF = 4, BOB = 5, SMOOTH = 6, LEAN = 7, ROLL = 8, TWIST = 9, LIFT = 10, SPREAD = 11, FWD = 12, BACK = 13, ELBOW = 14, KNEE = 15, KNEE2 = 16, ANKLE = 17;
}
