package com.valeriodipaolo.platformgame.core3d;

/**
 * Bivi e sezioni speciali dei livelli 3D (prototipo nel livello 2). Il sentiero si divide per un tratto: a destra si resta
 * all'aperto, con una fila di gemme; a sinistra si entra senza stacchi in una grotta di roccia (volta, buio, cristalli che
 * brillano) con un percorso impegnativo: pietre da guado su un vuoto, colonne a salire e scendere, una trave larga una corsia,
 * un salto lungo; in fondo, su un piedistallo, il gettone d'oro. Poi i due rami si ricongiungono: per prendere tutte le gemme
 * bisogna rifare il livello dall'altra parte (o tornare indietro).
 */
final class Branches3D {
    private Branches3D() {}

    static void apply(World3D w) {
        if (w.levelNo == 2) fork(w, 88, 128);
    }

    private static void set(World3D w, int x, int z, int h) { w.height[z * w.W + x] = h; }

    private static float cx(World3D w, float lane) { return lane - w.HALF + 0.5f; }

    /**
     * Divide il sentiero tra z0 e z1 (escluso): un costone di roccia in corsia 2 separa la grotta di sfida a sinistra (corsie 0-1,
     * dentro una caverna più larga del percorso) dal sentiero all'aperto a destra (corsie 3-4), con le gemme in fila.
     */
    static void fork(World3D w, int z0, int z1) {
        final int P = World3D.PIT, WALL = 2;
        // via tutto quello che c'era su questo tratto
        w.gemsList.removeIf(g -> g[2] >= z0 - 0.5f && g[2] < z1 + 0.5f);
        w.enemies.removeIf(e -> e.z >= z0 - 1 && e.z < z1 + 1);
        for (int z = z0; z < z1; z++) for (int x = 0; x < w.W; x++) { set(w, x, z, 0); w.crate[z * w.W + x] = false; }
        // ---- ramo destro, all'aperto: gemme in fila, due casse, un istrice che va avanti e indietro
        for (int z = z0 + 2; z < z1 - 2; z += 2) w.gemsList.add(new float[] {cx(w, 3.5f), 0.7f, z + 0.5f});
        w.crate[(z0 + 11) * w.W + 4] = true;                  // a righe dispari: le gemme stanno su quelle pari
        w.crate[(z0 + 27) * w.W + 3] = true;
        Levels3B.hog(w, cx(w, 3.5f), z0 + 19, true, z0 + 15, z0 + 23);
        // ---- ramo sinistro, la grotta: corsie 0 e 1
        int z = z0 + 4;
        // 1. guado: un vuoto lungo con pietre larghe una casella, alternate
        for (int k = 0; k < 7; k++) { set(w, 0, z + k, P); set(w, 1, z + k, P); }
        int[][] stones = {{0, 1}, {1, 3}, {0, 5}};
        for (int[] st : stones) { set(w, st[0], z + st[1], 0); w.gemsList.add(new float[] {cx(w, st[0]), 0.7f, z + st[1] + 0.5f}); }
        z += 9;
        // 2. colonne che salgono e scendono, separate dal vuoto
        int[] hs = {1, 2, 3, 2, 1};
        for (int k = 0; k < hs.length; k++) {
            set(w, 0, z, hs[k]); set(w, 1, z, hs[k]);
            w.gemsList.add(new float[] {cx(w, 0.5f), hs[k] + 0.7f, z + 0.5f});
            set(w, 0, z + 1, P); set(w, 1, z + 1, P);
            z += 2;
        }
        z += 1;
        // 3. la trave: la corsia esterna sola, sopra il vuoto
        for (int k = 0; k < 6; k++) { set(w, 1, z + k, P); if (k % 2 == 0) w.gemsList.add(new float[] {cx(w, 0), 0.7f, z + k + 0.5f}); }
        z += 7;
        // 4. salto lungo, poi il piedistallo col gettone d'oro
        for (int k = 0; k < 3; k++) { set(w, 0, z + k, P); set(w, 1, z + k, P); }
        z += 5;
        set(w, 0, z, 1); set(w, 1, z, 1);
        w.coin = new float[] {cx(w, 0.5f), 1.7f, z + 0.5f};
        w.coinCrate = -1; w.coinFoeIdx = -1;
        // il costone che divide i due rami regge anche la volta, che sta sopra il salto più alto possibile
        // (doppio salto da una colonna: la volta è solo disegnata, non deve mai sembrare d'esser passati attraverso la roccia)
        for (int zz = z0; zz < z1; zz++) {
            int top = 0;
            for (int d = -2; d <= 2; d++) {
                int q = Math.max(z0, Math.min(z1 - 1, zz + d));
                for (int x = 0; x < WALL; x++) top = Math.max(top, w.height[q * w.W + x]);
            }
            set(w, WALL, zz, (int) Math.ceil(Math.max(6.4f, top + 5.6f) + 0.3f));
        }
        // la grotta: la volta copre il ramo sinistro, un passo dopo il bivio fino a un passo prima del ricongiungimento
        // {x0, x1, z0, z1, tipo, corsia del costone, inizio e fine del bivio}
        w.caves.add(new float[] {cx(w, 0) - 0.5f, cx(w, WALL - 1) + 0.5f, z0 + 2, z1 - 1, 0, WALL, z0, z1});
    }
}
