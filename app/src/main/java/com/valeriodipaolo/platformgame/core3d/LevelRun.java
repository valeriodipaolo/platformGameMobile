package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 40 del menu (43), "Corsa tra le nuvole": al tramonto si corre incontro al sole, e la strada cade a pezzi. Il robot va da solo, da 10 a
 * 13 metri al secondo; si sterza su tutta la larghezza (e fuori si cade) e si salta. Tutte le gemme si prendono in una corsa sola: segnano
 * sempre un passaggio buono, qualunque sia il momento in cui ci si arriva. Il gettone no: quello va scoperto.
 */
final class LevelRun {
    private LevelRun() {}

    private static final String[] PARTS = {
        /* 0 viale */ "6:..... 8( ..g.. ..... ) 8:.....",
        /* 1 crepacci */ "...__ .g.__ ...__ .g.__ 4:..... ..g.. 4:..... __... __.g. __... __.g. 4:..... ..g.. ..... ..g.. 2:..... 4:_____ 7:..... ..g.. ..... ..g.. 4:..... "
            + "_..__ _.g__ _..__ _.g__ 5:..... ..g.. 3:..... __.._ __g._ __.._ __g._ 5:..... ..g.. 2:..... 5:_____ 8:..... ..g.. ..... ..g.. 8:.....",
        /* 2 ponti */ "2:_===_ _=h=_ _===_ _=h=_ 9:_===_ _=h=_ _===_ _=h=_ 9:_===_ 3:..... ..g.. ..... ..g.. 3:..... "
            + "2:_===_ _=h=_ _===_ _=h=_ 12:_===_ _=h=_ _===_ _=h=_ 8:_===_ 4:..... ..g.. ..... ..g.. ..... ..g.. 10:.....",
        /* 3 meteore */ "2( .g... ..... .g... ..... .g... 7:..... ...g. ..... ...g. ..... ...g. 7:..... ) ..g.. ..... ..g.. 8:.....",
        /* 4 lastre */ "3:rrrrr rR___ rr___ rR___ rr___ 7:rrrrr ___rr ___Rr ___rr ___Rr 6:rrrrr rrRrr 4:_____ 7:rrrrr rrRrr rrrrr rrRrr 2:rrrrr r_r_r r_R_r r_r_r r_R_r 3:rrrrr 12:.....",
        /* 5 gradoni */ "7:11111 11A11 11111 11A11 11111 7:22222 22B22 22222 22B22 22222 7:33333 33C33 33333 33C33 33333 7:44444 44D44 44444 44D44 44444 8:55555 55E55 55555 55E55 6:55555",
        /* 6 cresta */ "2:_555_ _E5__ _55__ _E5__ _55__ _E5__ 5:_555_ __5E_ __55_ __5E_ __55_ __5E_ 5:_555_ _E5__ _55__ _E5__ 4:_555_ 7:55555",
        /* 7 acquedotto */ "45:_____",
        /* 8 correnti */ "4:55555 27:_____ 9:..... ..g.. ..... ..g.. 9:.....",
        /* 9 trombe d'aria */ "10( .g... ..... ) 6:..... 10( ...g. ..... ) 12:.....",
        /* 10 bronzi */ "ooooo 6:_____ 5:_..._ _ooo_ 6:_____ 5:_..._ _ooo_ 6:_____ 5:..... ..g.. ..... ..g.. 12:.....",
        /* 11 gola */ "11A11 11111 9:..... .g... ..... .g... ..... ..... 2:..111 .g111 ..111 9:..... ...g. ..... ...g. ..... ..... 2:111.. 111g. 111.. 11:..... 11111 11A11 10:..... .g... ..... .g... 3:..... 1A111 11111 14:.....",
        /* 12 voragini */ "3( 11:_____ 6:..... ..g.. ..... ..g.. ..... 7:rrrrr ) 16:.....",
        /* 13 l'ultimo ponte */ "3:_===_ _h==_ _===_ _h==_ 2:_===_ _h==_ 11:_===_ _==h_ _===_ _==h_ 2:_===_ _==h_ 15:_===_ _=h=_ 3:_===_",
        /* 14 il tempio */ "4:..... 9( ..g.. ..... ) 38:.....",
    };
    private static final int[] AT = new int[PARTS.length + 1];
    private static final String[] MAP;
    static {
        java.util.List<String> all = new java.util.ArrayList<String>();
        for (int i = 0; i < PARTS.length; i++) { AT[i] = all.size(); all.addAll(java.util.Arrays.asList(SkyKit.rows(PARTS[i]))); }
        AT[PARTS.length] = all.size();
        MAP = all.toArray(new String[0]);
    }

    static int rows() { return MAP.length; }

    /** Inizio dei tratti, per gli strumenti di prova. */
    public static int at(int part) { return AT[part]; }

    static void build(World3D w) {
        read(w, MAP);
        w.hour = SkyHour.SUNSET;
        w.flagZ = MAP.length - 6;
        Levels3W.cart(w, 0, MAP.length + 10);
        w.autoZ = AT[14] + 26;
        int z;
        // --- ponti: un'aquila per parte
        z = AT[2]; w.bridgeHoles.add(z + 6); w.bridgeHoles.add(z + 18); w.bridgeHoles.add(z + 42); w.bridgeHoles.add(z + 55); w.bridgeHoles.add(z + 56);
        eagle(w, 10f, z + 34f, 8f);
        // --- meteore: sempre dalla parte dove non sono le gemme
        z = AT[3]; meteor(w, 1.6f, z + 3f); meteor(w, -1.6f, z + 15f); meteor(w, 1.4f, z + 26f); meteor(w, 2.0f, z + 29f); meteor(w, -1.4f, z + 38f); meteor(w, -2.0f, z + 41f);
        // --- la cresta: i fulmini globulari girano dalla parte opposta alle gemme
        z = AT[6]; ring(w, 2.9f, 5.9f, z + 4.5f, 1.5f, 1.9f); ring(w, -2.9f, 5.9f, z + 14.5f, 1.5f, -2.0f); ring(w, 2.9f, 5.9f, z + 23f, 1.5f, 2.1f);
        // --- le correnti
        z = AT[8]; w.drafts.add(new float[] {0f, z + 10f, 2.4f, 7.0f, 2.6f}); w.drafts.add(new float[] {1.7f, z + 18.5f, 2.4f, 7.0f, 2.6f}); w.drafts.add(new float[] {-0.6f, z + 27f, 2.4f, 6.0f, 2.6f});
        // --- le trombe d'aria: stanno fuori, sul vuoto, e tirano; le gemme sono sull'altro lato
        z = AT[9]; gust(w, 5.6f, z + 10f); gust(w, -5.6f, z + 36f);
        // --- bronzi
        z = AT[10]; leap(w, z); leap(w, z + 12); leap(w, z + 24); eagle(w, 9f, z + 18f, 9f);
        // --- la gola: fulmini, uno per corsia
        z = AT[11]; storm(w, 1.4f, z + 12f, true, z + 11f, z + 15f, 6f); storm(w, -1.4f, z + 29f, true, z + 28f, z + 32f, 6f); storm(w, 1.5f, z + 57f, true, z + 55f, z + 60f, 6f);
        // --- l'ultimo ponte
        z = AT[13]; w.bridgeHoles.add(z + 11); w.bridgeHoles.add(z + 12); w.bridgeHoles.add(z + 30); w.bridgeHoles.add(z + 31);
        ring(w, 2.7f, 0.9f, z + 6f, 1.5f, 1.9f); ring(w, -2.7f, 0.9f, z + 22f, 1.5f, -2.0f);

        // ================================================= com'è fatto il mondo attorno
        w.turns = new float[][] {{10, 0}, {AT[1] + 10, 3}, {AT[2], 1}, {AT[2] + 40, -7}, {AT[3] + 20, -5}, {AT[4] + 10, 4}, {AT[5], 8}, {AT[5] + 40, 4}, {AT[6] + 20, -5}, {AT[7] + 20, -9}, {AT[8] + 20, -4}, {AT[9] + 20, 6}, {AT[10], 9}, {AT[10] + 30, 3}, {AT[11] + 30, -7}, {AT[12], -4}, {AT[12] + 50, 5}, {AT[13] + 10, 3}, {AT[14], 0}, {AT[14] + 60, 0}};
        w.relief = new float[][] {{8, 2}, {AT[1], 1}, {AT[2], -0.5f}, {AT[2] + 66, 2}, {AT[3] + 30, 4}, {AT[4], 1.5f}, {AT[5], 1}, {AT[6], 4}, {AT[7], 2.5f}, {AT[8] + 20, 0}, {AT[9] + 24, 3}, {AT[10], 1.5f}, {AT[11], 0}, {AT[11] + 40, 4}, {AT[12], 1}, {AT[12] + 60, -1}, {AT[13] + 20, 0}, {AT[14] + 10, 2.5f}, {AT[14] + 60, 3}};
        w.weather = new float[][] {{AT[10] + 10, 0}, {AT[11] + 6, 0.92f}, {AT[12] - 8, 0.92f}, {AT[12] + 40, 0.3f}, {AT[13] + 10, 0}};
        w.cliffs.add(new float[] {AT[3] + 6, AT[3] + 44, -1, 8f});
        w.cliffs.add(new float[] {AT[11] + 2, AT[12] - 10, -1, 13f}); w.cliffs.add(new float[] {AT[11] + 6, AT[12] - 6, 1, 12f});

        // il viale di partenza
        for (int i = 0; i < 4; i++) for (float x : new float[] {-3.6f, 3.6f}) sight(w, SkyDecor.BRAZIER, x, 0, 3f + 8f * i, 1f, 0);
        sight(w, SkyDecor.WALL, 3.9f, 0, 14f, 7f, 2.2f); sight(w, SkyDecor.FALLEN, -3.8f, 0, 22f, 6f, 1.3f); sight(w, SkyDecor.FLAGS, 3.4f, 0, 24f, 13f, 0);
        // l'acquedotto: tre campate in piedi, su cui passa la strada
        z = AT[7]; sight(w, SkyDecor.AQUEDUCT, 0f, 5f, z + 0.5f, 10.4f, 1f); sight(w, SkyDecor.AQUEDUCT, 0f, 5f, z + 17.2f, 10.4f, 1f); sight(w, SkyDecor.AQUEDUCT, 0f, 5f, z + 33.8f, 10.4f, 1f);
        // isole lontane, sparse lungo la corsa
        float[][] far = {{17, -1, 40, 6}, {-18, 2, 66, 5}, {19, 1, 96, 6}, {-16, -2, 122, 5}, {16, 3, 150, 6}, {-19, 1, 178, 7}, {18, 2, 226, 6}, {-17, -1, 246, 5}, {17, 3, 276, 6}, {-18, 4, 300, 6}, {16, 5, 338, 5}, {-17, 4, 352, 6}, {17, 3, 374, 6},
            {-16, 5, 396, 5}, {18, 2, 414, 7}, {-18, 0, 440, 6}, {18, 1, 470, 6}, {-17, 2, 506, 5}, {16, 0, 536, 6}, {-19, 2, 640, 7}, {17, 1, 664, 6}, {-16, -1, 690, 5}, {18, 0, 720, 6}, {-18, 3, 748, 7}, {20, 3, 790, 8}, {-21, 4, 800, 8}};
        for (float[] q : far) if (q[2] < MAP.length + 10) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], 0.37f * q[2]);
        // menhir e alberi sui prati, bracieri a segnare la strada
        for (float[] q : new float[][] {{-3.9f, AT[1] + 40}, {4.1f, AT[1] + 66}, {3.8f, AT[3] + 10}, {4.2f, AT[3] + 24}, {3.8f, AT[3] + 40}, {-3.9f, AT[9] + 4}, {3.9f, AT[9] + 40}, {-4.1f, AT[12] - 8}}) sight(w, SkyDecor.MENHIR, q[0], 0, q[1], 2.6f + (q[1] % 3) * 0.5f, 0);
        for (float[] q : new float[][] {{4.4f, AT[1] + 12}, {-4.4f, AT[2] - 6}, {4.4f, AT[9] + 24}, {-4.4f, AT[10] + 44}}) sight(w, SkyDecor.TREE, q[0], 0, q[1], 4.2f, 1f);
        for (int p : new int[] {2, 4, 5, 9, 10, 13}) for (float x : new float[] {-3.5f, 3.5f}) sight(w, SkyDecor.BRAZIER, x, 0, AT[p] - 2f, 1f, 0);
        for (float x : new float[] {-3.5f, 3.5f}) { sight(w, SkyDecor.BRAZIER, x, 0, AT[6] - 1.5f, 1f, 0); sight(w, SkyDecor.BRAZIER, x, 0, AT[7] - 2f, 1f, 0); }
        // il viale del tempio
        for (int i = 0; i < 7; i++) for (float x : new float[] {-3.8f, 3.8f}) sight(w, SkyDecor.BRAZIER, x, 0, AT[14] + 5f + 7f * i, 1f, 0);
        for (float x : new float[] {-3.6f, 3.6f}) sight(w, SkyDecor.FLAGS, x, 0, AT[14] + 16f, 14f, 0);
        sight(w, SkyDecor.WALL, -3.9f, 0, AT[14] + 34f, 7f, 2f);

        // il segreto: un'isola che sembra di sfondo, sopra il secondo volo di bronzo
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.6f);
    }

    /** Meteora che si schianta sempre nel punto (x, z). */
    private static void meteor(World3D w, float x, float z) { float sd = x > 0 ? 1f : -1f; star(w, x + sd * 5f, 8.4f, z, -sd * 2.5f, -4.2f); }

    /** Tromba d'aria che gira sul vuoto accanto alla strada. */
    private static void gust(World3D w, float x, float z) { Enemy3 e = add(w, Enemy3.WHIRL, x, z, true, z - 4f, z + 4f, 0); e.reach = 1f; e.x0 = x; }

    /** Le gemme lungo un lancio di bronzo, di corsa: più teso che da fermi. */
    private static void leap(World3D w, int z) { for (float[] q : new float[][] {{2.7f, 3.9f}, {5.3f, 5.5f}, {7.9f, 5.3f}, {10.2f, 3.3f}}) gem(w, 0, q[1], z + 0.5f + q[0]); }

    /** {x, y, z, grandezza}. */
    private static final float[] SECRET = {-3.8f, 4.5f, AT[10] + 25.2f, 2.3f};

    static void finish(World3D w) {
        int z = AT[7];
        for (float[] q : new float[][] {{3f, 5.7f}, {6f, 5.7f}, {9f, 5.7f}, {13.5f, 7.6f}, {15.5f, 7.7f}, {23f, 5.7f}, {25.5f, 5.7f}, {31f, 7.7f}, {39.5f, 5.7f}, {42f, 5.7f}}) gem(w, 0, q[1], z + q[0]);
        z = AT[8];                                                      // sul volo da una corrente all'altra
        for (float[] q : new float[][] {{0, 3.4f, 9.5f}, {0, 2.8f, 12f}, {1.2f, 4.3f, 15.5f}, {1.7f, 4.4f, 18.5f}, {1.7f, 6.2f, 21.5f}, {0.4f, 7.7f, 24.2f}, {-0.6f, 6.1f, 28f}, {0f, 7.2f, 31.8f}}) gem(w, q[0], q[1], z + q[2]);
        for (int k = 0; k < 3; k++) for (int i = 1; i < 11; i += 2) { float u = i / 11f; gem(w, 0, Math.max(i > 1 ? 3.4f : 0f, 1.6f + 2.2f * 4f * u * (1f - u)), AT[12] + k * 28 + i + 0.5f); }
        secret(w, SECRET);
    }
}
