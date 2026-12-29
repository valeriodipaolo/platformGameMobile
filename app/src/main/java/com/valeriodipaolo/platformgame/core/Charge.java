package com.valeriodipaolo.platformgame.core;

/**
 * Quello che il robot sa fare, uguale nel 2D e nel 3D: giravolta e doppio salto.
 * Nella modalità libera dipende solo dall'energia, che si accende e si spegne dal menu: con l'energia c'è tutto; senza, resta soltanto il salto singolo (alto
 * come sempre). Nella storia contano le abilità comprate (vedi Story). In tutt'e due l'acqua con le bolle dà quello che manca, finché dura il livello.
 * Sullo schermo non lo dice niente: semplicemente il bottone della giravolta non c'è.
 */
public final class Charge {
    private Charge() {}

    /** Si gioca senza energia (interruttore del menu, solo nella modalità libera). */
    public static volatile boolean off = false;

    /** Con quanta energia si comincia un livello: nella storia è piena solo se si hanno già tutt'e due le abilità. */
    public static float start() { return Story.on ? Story.spin > 0 && Story.jump > 0 ? 1f : 0f : off ? 0f : 1f; }
    /** La prima bolla ridà la giravolta, la seconda il doppio salto. */
    public static boolean spins(float c) { return c > 0.05f || Story.on && Story.spin > 0; }
    public static boolean doubles(float c) { return c > 0.3f || Story.on && Story.jump > 0; }

    /** Ha avuto l'energia da fuori (bolle, minigioco)? Allora vale almeno quanto nella modalità libera. */
    private static boolean lent(boolean mini) { return mini || start() < 1f; }
    /** Giravolta: 0 niente, 1 non plana, 2 plana, 3 plana e dura di più. */
    public static int spin(float c, boolean mini) { return !Story.on ? c > 0.05f ? 2 : 0 : c > 0.05f && lent(mini) ? Math.max(2, Story.spin) : Story.spin; }
    /** Doppio salto: 0 niente, 1 solo mentre si sale, 2 sempre. */
    public static int jump(float c, boolean mini) { return !Story.on ? c > 0.3f ? 2 : 0 : c > 0.3f && lent(mini) ? 2 : Story.jump; }
    /** Quanto può durare la giravolta tenendo premuto. */
    public static float lasts(int spin, float usual) { return spin >= 3 ? 2f * usual : usual; }
}
