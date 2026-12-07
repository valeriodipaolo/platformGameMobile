package com.valeriodipaolo.platformgame.core3d;

/**
 * Bivi e sezioni speciali dei livelli 3D (prototipo nel livello 2). Un costone di roccia divide il sentiero per un tratto.
 * A sinistra una grotta: guado su pietre, una scalinata piena, una cengia con un vuoto da saltare, una trave, e in cima a due
 * gradini il gettone d'oro; da lì si scende con un salto nel vuoto fino al prato. Quel gradino è più alto di qualunque salto:
 * dall'uscita non si risale, il gettone si prende solo facendo la grotta. A destra, all'aperto, terrazze di pietra lungo il
 * costone: gradini, vuoti da saltare, una cengia stretta, la discesa a gradini. Per prendere tutte le gemme servono i due rami.
 * Regole di leggibilità: i vuoti stanno solo tra piani alla stessa quota (mai al piede di un gradino più alto, dove sembrerebbero
 * l'alzata di uno scalino) e ogni piano dove si atterra è profondo almeno due passi.
 */
final class Branches3D {
    private Branches3D() {}

    /** Salto più alto possibile (doppio salto tenuto) e margine: un muro più alto di così non si scavalca. */
    static final float REACH = 4.2f, MARGIN = 0.8f;
    /** Spazio libero sopra la testa nella grotta, al colmo del salto più alto: la volta è solo disegnata. */
    static final float HEADROOM = 5.6f;

    static void apply(World3D w) {
        if (w.levelNo == 2) fork(w, 91, 131);           // tre passi di prato dopo il burrone: chi lo salta non finisce contro il costone
    }

    private static void set(World3D w, int x, int z, int h) { w.height[z * w.W + x] = h; }

    private static float cx(World3D w, float lane) { return lane - w.HALF + 0.5f; }

    private static void both(World3D w, int a, int b, int z, int h) { set(w, a, z, h); set(w, b, z, h); }

    private static void gem(World3D w, float lane, float h, int z) { w.gemsList.add(new float[] {cx(w, lane), h + 0.7f, z + 0.5f}); }

    /** Tratto z0..z1 (escluso): grotta nelle corsie 0-1, costone in corsia 2, terrazze nelle corsie 3-4. */
    static void fork(World3D w, int z0, int z1) {
        final int P = World3D.PIT, WALL = 2;
        w.gemsList.removeIf(g -> g[2] >= z0 - 0.5f && g[2] < z1 + 0.5f);
        w.enemies.removeIf(e -> e.z >= z0 - 1 && e.z < z1 + 1);
        for (int z = z0; z < z1; z++) for (int x = 0; x < w.W; x++) { set(w, x, z, 0); w.crate[z * w.W + x] = false; }
        int r = z0;
        // ---- grotta (corsie 0, 1)
        both(w, 0, 1, r + 4, P);                                                  // guado: pietre larghe una corsia e lunghe due passi
        set(w, 0, r + 5, 0); set(w, 1, r + 5, P); set(w, 0, r + 6, 0); set(w, 1, r + 6, P);
        both(w, 0, 1, r + 7, P);
        set(w, 0, r + 8, P); set(w, 1, r + 8, 0); set(w, 0, r + 9, P); set(w, 1, r + 9, 0);
        both(w, 0, 1, r + 10, P);
        gem(w, 0, 0, r + 5); gem(w, 1, 0, r + 8);
        for (int k = 13; k <= 14; k++) both(w, 0, 1, r + k, 1);                   // scalinata piena
        for (int k = 15; k <= 16; k++) both(w, 0, 1, r + k, 2);
        for (int k = 17; k <= 19; k++) both(w, 0, 1, r + k, 3);
        gem(w, 0.5f, 1, r + 13); gem(w, 0.5f, 2, r + 15); gem(w, 0.5f, 3, r + 18);
        for (int k = 20; k <= 21; k++) both(w, 0, 1, r + k, P);                   // vuoto tra due piani alla stessa quota
        for (int k = 22; k <= 25; k++) both(w, 0, 1, r + k, 3);
        gem(w, 0.5f, 3, r + 23);
        for (int k = 26; k <= 31; k++) { set(w, 0, r + k, 3); set(w, 1, r + k, P); }   // la trave lungo il vuoto
        gem(w, 0, 3, r + 27); gem(w, 0, 3, r + 29); gem(w, 0, 3, r + 31);
        for (int k = 32; k <= 33; k++) both(w, 0, 1, r + k, 4);
        for (int k = 34; k <= 36; k++) both(w, 0, 1, r + k, 5);
        gem(w, 0.5f, 4, r + 32);
        w.coin = new float[] {cx(w, 0.5f), 5.7f, r + 35 + 0.5f};                 // in cima: il gettone d'oro
        w.coinCrate = -1; w.coinFoeIdx = -1;
        // r+37.. : si scende di cinque nel prato (le caselle sono già a 0)
        // ---- terrazze all'aperto (corsie 3, 4)
        for (int k = 2; k <= 3; k++) both(w, 3, 4, r + k, 1);
        for (int k = 4; k <= 5; k++) both(w, 3, 4, r + k, 2);
        for (int k = 6; k <= 12; k++) both(w, 3, 4, r + k, 3);
        for (int k = 13; k <= 14; k++) both(w, 3, 4, r + k, P);
        for (int k = 15; k <= 20; k++) { set(w, 3, r + k, P); set(w, 4, r + k, 3); }   // cengia stretta: tra la cengia e il costone il vuoto
        for (int k = 21; k <= 24; k++) both(w, 3, 4, r + k, 3);
        for (int k = 25; k <= 27; k++) both(w, 3, 4, r + k, P);                   // salto lungo
        for (int k = 28; k <= 31; k++) both(w, 3, 4, r + k, 3);
        for (int k = 32; k <= 33; k++) both(w, 3, 4, r + k, 2);
        for (int k = 34; k <= 35; k++) both(w, 3, 4, r + k, 1);
        gem(w, 3.5f, 1, r + 2); gem(w, 3.5f, 2, r + 4);
        gem(w, 3.5f, 3, r + 7); gem(w, 3.5f, 3, r + 9); gem(w, 3.5f, 3, r + 11);
        gem(w, 4, 3, r + 16); gem(w, 4, 3, r + 18); gem(w, 4, 3, r + 20);
        gem(w, 3.5f, 3, r + 22); gem(w, 3.5f, 3, r + 29); gem(w, 3.5f, 2, r + 32); gem(w, 3.5f, 1, r + 35);
        // ---- la volta della grotta: sopra il salto più alto possibile in quel punto e nei dintorni, raccordata
        float[] roof = new float[w.length];
        java.util.Arrays.fill(roof, Float.NaN);
        float[] raw = new float[z1 - z0];
        for (int z = z0; z < z1; z++) {
            int top = 0;
            for (int d = -3; d <= 3; d++) {
                int q = Math.max(z0, Math.min(z1 - 1, z + d));
                for (int x = 0; x < WALL; x++) top = Math.max(top, w.height[q * w.W + x]);
            }
            raw[z - z0] = top + HEADROOM;                            // il piano più alto nei dintorni + lo spazio del salto più alto
        }
        for (int z = z0; z < z1; z++) {
            float s = 0; int n = 0;
            for (int d = -2; d <= 2; d++) { int q = z + d - z0; if (q >= 0 && q < raw.length) { s += Math.max(raw[q], raw[z - z0]); n++; } }
            roof[z] = Math.max(raw[z - z0], s / n);
        }
        w.caveRoof = roof;
        // ---- il costone: più alto della volta e di qualunque salto dalle terrazze (da nessun lato ci si sale sopra)
        for (int z = z0; z < z1; z++) {
            int right = 0;
            for (int d = -2; d <= 2; d++) {
                int q = Math.max(z0, Math.min(z1 - 1, z + d));
                for (int x = WALL + 1; x < w.W; x++) right = Math.max(right, w.height[q * w.W + x]);
            }
            set(w, WALL, z, (int) Math.ceil(Math.max(roof[z] + 0.4f, right + REACH + MARGIN)));
        }
        // la grotta: la volta copre il ramo sinistro, un passo dopo il bivio fino a un passo prima del ricongiungimento
        // {x0, x1, z0, z1, tipo, corsia del costone, inizio e fine del bivio}
        w.caves.add(new float[] {cx(w, 0) - 0.5f, cx(w, WALL - 1) + 0.5f, z0 + 2, z1 - 1, 0, WALL, z0, z1});
    }
}
