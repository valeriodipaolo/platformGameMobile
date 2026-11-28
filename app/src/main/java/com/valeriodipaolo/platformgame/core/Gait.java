package com.valeriodipaolo.platformgame.core;

/**
 * Stile del passo del protagonista, scelto dal menu (separato per il 2D e per il 3D). Lo stile 0 è la corsa originale.
 * Gli sprite 2D di ogni stile sono ricavati dal modello 3D con lo stesso stile (tools/preview/HeroGaitSprites.java).
 */
public final class Gait {
    private Gait() {}

    public static final int COUNT = 5;
    public static final String[] NAMES = {"Possente", "Agile", "Elegante", "Sciolta", "Leggera"};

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
            {1.00f, 1.00f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 1.0f, 1.0f},     // possente (l'originale)
            {1.30f, 0.95f, 1.40f, 0.50f, -0.20f, 0.70f, 0.6f, 1.35f, 0.60f, 0.90f, 1.8f, 1.3f},  // agile: passo svelto ed elastico, busto in avanti, braccia sciolte e larghe
            {0.80f, 1.05f, 0.45f, 0.25f, 0.00f, 0.15f, 1.0f, 0.30f, 0.30f, 0.30f, 0.6f, 0.6f},   // elegante: dritto, falcata lunga e scivolata, braccia composte
            {1.00f, 0.75f, 0.90f, 0.90f, 0.15f, 0.50f, 0.8f, 0.70f, 1.20f, 0.70f, 0.9f, 0.6f},   // sciolta: corsetta rilassata, spalle che dondolano, braccia basse e molli
            {1.45f, 0.55f, 0.50f, 0.30f, -0.60f, 0.70f, 0.0f, 1.10f, 0.40f, 0.50f, 2.2f, 1.1f},  // leggera: passettini veloci in punta di piedi, braccia avanti
    };

    public static final int CAD = 0, LEG = 1, ARM = 2, LAG = 3, OFF = 4, BOB = 5, SMOOTH = 6, LEAN = 7, ROLL = 8, TWIST = 9, LIFT = 10, SPREAD = 11;
}
