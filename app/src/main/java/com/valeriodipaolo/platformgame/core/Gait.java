package com.valeriodipaolo.platformgame.core;

/**
 * Stile del passo del protagonista, scelto dal menu (separato per il 2D e per il 3D). Lo stile 0 è la corsa originale.
 * Gli sprite 2D di ogni stile sono ricavati dal modello 3D con lo stesso stile (tools/preview/HeroGaitSprites.java).
 */
public final class Gait {
    private Gait() {}

    public static final int COUNT = 2;
    public static final String[] NAMES = {"Originale", "Gambe più basse"};

    /** Stile scelto per i livelli 2D e per quelli 3D. */
    public static volatile int style2D, style3D;

    /**
     * Velocità massima del protagonista a piedi (2D e 3D, non carrello né modi speciali) e ritmo dei passi, scelti dal menu. Con "Gambe più
     * basse" il piede a terra non scivola con 25% e ×1, 50% e ×2, 100% e ×4. Velocità basse possono rendere impossibili alcuni salti lunghi.
     */
    public static final float[] SPEED_K = {1f, 0.75f, 0.5f, 0.25f}, RHYTHM_K = {1f, 1.5f, 2f, 4f};
    public static final String[] SPEED_NAMES = {"100%", "75%", "50%", "25%"}, RHYTHM_NAMES = {"x1", "x1,5", "x2", "x4"};
    public static volatile int speed, rhythm;

    public static float speedK() { return SPEED_K[Math.max(0, Math.min(SPEED_K.length - 1, speed))]; }

    public static float rhythmK() { return RHYTHM_K[Math.max(0, Math.min(RHYTHM_K.length - 1, rhythm))]; }

    /**
     * Parametri di ogni stile, come moltiplicatori della corsa originale: cadenza, ampiezza delle gambe, delle braccia, ritardo delle
     * braccia (radianti), braccia portate avanti (radianti, negativo = avanti), rimbalzo, morbidezza del rimbalzo (0 = a rimbalzi
     * secchi, 1 = ondulato), inclinazione in avanti, ondeggio delle spalle, rotazione del busto, sollevamento del piede, apertura
     * delle braccia; infine 1 per usare il ciclo di corsa reale a fotogrammi chiave, con ginocchia, caviglie e gomiti (HeroModel).
     */
    public static final float[][] P = {
            //  cad   leg   arm   lag    off    bob   smooth lean  roll  twist lift  spread cycle
            {1.00f, 1.00f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 1.0f, 1.0f, 0f},   // originale
            {1.00f, 0.60f, 1.00f, 0.00f, 0.00f, 1.00f, 0.0f, 1.00f, 1.00f, 1.00f, 0.5f, 1.0f, 0f},   // gambe più basse: come l'originale, gambe al 60% e piede alzato la metà
    };

    public static final int CAD = 0, LEG = 1, ARM = 2, LAG = 3, OFF = 4, BOB = 5, SMOOTH = 6, LEAN = 7, ROLL = 8, TWIST = 9, LIFT = 10, SPREAD = 11, CYCLE = 12;
}
