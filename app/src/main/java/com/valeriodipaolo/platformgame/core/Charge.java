package com.valeriodipaolo.platformgame.core;

/**
 * L'energia del robot, uguale nel 2D e nel 3D. Non dipende dal livello: è qualcosa che gli succede da fuori, e per ora la si accende e si spegne dal menu.
 * Con l'energia c'è tutto; senza, resta soltanto il salto singolo (alto come sempre): niente doppio salto e niente giravolta. L'acqua con le bolle la ridà.
 * Sullo schermo non lo dice niente: semplicemente il bottone della giravolta non c'è.
 */
public final class Charge {
    private Charge() {}

    /** Si gioca senza energia (interruttore del menu). */
    public static volatile boolean off = false;

    /** Con quanta energia si comincia un livello. */
    public static float start() { return off ? 0f : 1f; }
    /** La prima bolla ridà la giravolta, la seconda il doppio salto. */
    public static boolean spins(float c) { return c > 0.05f; }
    public static boolean doubles(float c) { return c > 0.3f; }
}
