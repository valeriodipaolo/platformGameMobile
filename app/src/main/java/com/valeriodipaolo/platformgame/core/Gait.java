package com.valeriodipaolo.platformgame.core;

/**
 * Stile del passo del protagonista, scelto dal menu (separato per il 2D e per il 3D). Lo stile 0 è la corsa originale.
 * Gli sprite 2D di ogni stile sono ricavati dal modello 3D con lo stesso stile (tools/preview/HeroGaitSprites.java).
 */
public final class Gait {
    private Gait() {}

    public static final int COUNT = 3;
    public static final String[] NAMES = {"Originale", "Gambe più basse", "Tallone dietro"};

    /** Stile scelto per i livelli 2D e per quelli 3D. */
    public static volatile int style2D, style3D;

    /**
     * Parametri di ogni stile, come moltiplicatori della corsa originale: cadenza, ampiezza delle gambe, delle braccia, ritardo delle
     * braccia (radianti), braccia portate avanti (radianti, negativo = avanti), rimbalzo, morbidezza del rimbalzo (0 = a rimbalzi
     * secchi, 1 = ondulato), inclinazione in avanti, ondeggio delle spalle, rotazione del busto, sollevamento del piede, apertura
     * delle braccia; 1 per usare il ciclo di corsa reale a fotogrammi chiave, con ginocchia, caviglie e gomiti (HeroModel);
     * quanto va indietro la gamba rispetto a quanto va avanti; piega del ginocchio dopo la spinta (radianti: il tallone sale dietro).
     */
    public static final float[][] P = {
            //  cad   leg   arm   lag    off    bob   smooth lean  roll  twist lift  spread cycle back  kick
            {1.00f, 1.00f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 1.0f, 1.0f, 0f, 1.0f, 0.0f},   // originale
            {1.00f, 0.60f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 0.5f, 1.0f, 0f, 1.0f, 0.0f},   // gambe più basse: come l'originale, gambe al 60% e piede alzato la metà
            {1.00f, 0.60f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 0.5f, 1.0f, 0f, 1.25f, 1.0f},   // tallone dietro: come gambe più basse, ma la gamba va più indietro e il ginocchio si piega
    };

    public static final int CAD = 0, LEG = 1, ARM = 2, LAG = 3, OFF = 4, BOB = 5, SMOOTH = 6, LEAN = 7, ROLL = 8, TWIST = 9, LIFT = 10, SPREAD = 11, CYCLE = 12, BACK = 13, KICK = 14;
}
