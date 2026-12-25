package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 40 del menu (43), "Corsa tra le nuvole": si corre dietro a un angioletto che scappa e tira boccioli. Il robot va da solo, da 10 a 13
 * metri al secondo; si sterza e si salta. Le gemme segnano sempre la parte buona: i boccioli, le campane e le stelle arrivano dall'altra. Tutte
 * le gemme si prendono in una corsa sola; il gettone va scoperto.
 */
public final class LevelChase {
    private LevelChase() {}

    private static final String[] PARTS = {
        /* 0 il viale */ "6:..... 8( ..g.. ..... ) 6:.....",
        /* 1 la strada a esse: si sterza e basta */ "2:_..._ _.g._ 3:_..._ 2:__... __.g. 2:__... __.g. 3:__... 2:_..._ _.g._ 3:_..._ 2:...__ .g.__ 2:...__ .g.__ 3:...__ 2:_..._ _.g._ 3:_..._ 2:__... __.g. 2:__... __.g. 3:__... 2:_..._ _.g._ 2:_..._ 4:..... ..g.. 5:.....",
        /* 2 il primo arcobaleno */ "2:_===_ _=h=_ _===_ _h==_ 9:_===_ _=h=_ _===_ _==h_ 9:_===_ 4:..... ..g.. 3:.....",
        /* 3 l'angioletto scappa */ "3( 6:..... .g... ..... .g... ..... .g... 7:..... ...g. ..... ...g. ..... ...g. ..... ) 6:.....",
        /* 4 i salti */ "4:..... ..g.. ..... ..g.. 2:..... 4:_____ 7:..... ..g.. ..... ..g.. 2:..... 4:_____ 6:..... __... __.g. __... __.g. 5:..... ..g.. ..... ..g.. 2:..... 5:_____ 7:..... ...__ .g.__ ...__ .g.__ 5:..... ..g.. ..... ..g.. 2:..... 5:_____ 9:.....",
        /* 5 il viale delle campane */ "4( 5:..... .g... ..... .g... ..... .g... 6:..... ...g. ..... ...g. ..... ...g. ..... ) 6:.....",
        /* 6 i tappeti elastici */ "6:..... ooooo 6:_____ 5:_..._ _ooo_ 6:_____ 5:_..._ _ooo_ 6:_____ 5:..... ..g.. ..... ..g.. 10:.....",
        /* 7 la gradinata */ "7:11111 11A11 11111 11A11 11111 7:22222 22B22 22222 22B22 22222 7:33333 33C33 33333 33C33 33333 7:44444 44D44 44444 44D44 44444 8:55555 55E55 55555 55E55 6:55555",
        /* 8 la cresta dei soli */ "2:_555_ __5E_ __55_ __5E_ __55_ __5E_ 5:_555_ _E5__ _55__ _E5__ _55__ _E5__ 5:_555_ __5E_ __55_ __5E_ 4:_555_ 7:55555",
        /* 9 il volo sulle correnti di petali */ "4:55555 11:..... ..g.. ..... ..g.. 2:..... ooooo 36:_____ 9:..... ..g.. ..... ..g.. 9:.....",
        /* 10 la pioggia di stelle */ "2( ...g. ..... ...g. ..... ...g. 7:..... .g... ..... .g... ..... .g... 7:..... ) ..g.. ..... ..g.. 8:.....",
        /* 11 le nuvolette */ "3:rrrrr ___Rr ___rr ___Rr ___rr 7:rrrrr rr___ rR___ rr___ rR___ 6:rrrrr rrRrr 4:_____ 7:rrrrr rrRrr rrrrr rrRrr 2:rrrrr r_r_r r_R_r r_r_r r_R_r 3:rrrrr 12:.....",
        /* 12 i mulinelli */ "10( ...g. ..... ) 6:..... 10( .g... ..... ) 12:.....",
        /* 13 le voragini */ "3( 11:_____ 6:..... ..g.. ..... ..g.. ..... 7:rrrrr ) 16:.....",
        /* 14 l'ultimo arcobaleno */ "3:_===_ _==h_ _===_ _==h_ 2:_===_ _==h_ 11:_===_ _h==_ _===_ _h==_ 2:_===_ _h==_ 15:_===_ _=h=_ 3:_===_",
        /* 15 il viale della festa */ "4:..... 9( ..g.. ..... ) 38:.....",
    };
    private static final int[] AT = new int[PARTS.length + 1];
    private static final String[] MAP = join(PARTS, AT);

    static int rows() { return MAP.length; }

    /** Inizio dei tratti, per gli strumenti di prova. */
    public static int at(int part) { return AT[part]; }

    static void build(World3D w) {
        read(w, MAP);
        w.flagZ = MAP.length - 6;
        Levels3W.cart(w, 0, MAP.length + 10);
        w.autoZ = AT[15] + 26;
        int z;
        z = AT[2]; w.bridgeHoles.add(z + 6); w.bridgeHoles.add(z + 19); eagle(w, 10f, z + 14f, 8f);
        // --- gli angioletti: volano davanti al robot e tirano dalla parte dove non sono le gemme
        angel(w, AT[3] - 4f, AT[4] - 4f); angel(w, AT[10] - 6f, AT[11] - 6f); angel(w, AT[12] + 2f, AT[13] - 8f);
        // --- le campane: quando il robot arriva sono sempre dalla parte opposta alle gemme
        z = AT[5]; for (int i = 0; i < 8; i++) bell(w, z + 22f * (i / 2) + (i % 2 == 0 ? 7.5f : 18.5f), i % 2 == 0 ? 0f : 0.5f);
        // --- i tappeti
        z = AT[6] + 6; leap(w, z); leap(w, z + 12); leap(w, z + 24); eagle(w, -9f, z + 18f, 9f);
        // --- la cresta: i soli girano dalla parte opposta alle gemme
        z = AT[8]; ring(w, -2.9f, 5.9f, z + 4.5f, 1.5f, 1.9f); ring(w, 2.9f, 5.9f, z + 14.5f, 1.5f, -2.0f); ring(w, -2.9f, 5.9f, z + 23f, 1.5f, 2.1f);
        // --- le correnti
        z = AT[9] + 20; for (float[] q : new float[][] {{-1.2f, 9f}, {1.2f, 18.5f}, {-0.9f, 28f}}) w.drafts.add(new float[] {q[0], z + q[1], 3.0f, 8.0f, 2.6f});
        // --- le stelle cadono sempre dalla parte dove non sono le gemme
        z = AT[10]; for (float[] q : new float[][] {{-0.9f, 3f}, {0.9f, 15f}, {-0.7f, 26f}, {-1.8f, 29f}, {0.7f, 38f}, {1.8f, 41f}}) LevelFair.fall(w, q[0], z + q[1]);
        // --- i mulinelli: stanno fuori, sul vuoto
        z = AT[12]; gust(w, -5.6f, z + 10f); gust(w, 5.6f, z + 36f);
        // --- l'ultimo arcobaleno
        z = AT[14]; w.bridgeHoles.add(z + 11); w.bridgeHoles.add(z + 12); w.bridgeHoles.add(z + 30); w.bridgeHoles.add(z + 31);
        ring(w, -2.7f, 0.9f, z + 6f, 1.5f, 1.9f); ring(w, 2.7f, 0.9f, z + 22f, 1.5f, -2.0f);

        w.turns = new float[][] {{10, 0}, {AT[1] + 24, 4}, {AT[2] + 14, 8}, {AT[3] + 20, 2}, {AT[3] + 60, -6}, {AT[4] + 40, -3}, {AT[5] + 20, 5}, {AT[5] + 70, 9}, {AT[6] + 20, 4}, {AT[7] + 30, -4}, {AT[8] + 16, -9}, {AT[9] + 20, -5}, {AT[10] + 24, 3}, {AT[11] + 30, 8}, {AT[12] + 24, 3}, {AT[13] + 40, -6}, {AT[14] + 10, -8}, {AT[15] + 10, -3}};
        w.relief = new float[][] {{8, 1}, {AT[1], 0}, {AT[2] + 14, -0.5f}, {AT[3] + 30, 2.5f}, {AT[4] + 20, 1}, {AT[5] + 40, 3}, {AT[6] + 10, 1.5f}, {AT[7], 1}, {AT[8], 3}, {AT[9] + 20, 0.5f}, {AT[10] + 20, 3}, {AT[11] + 20, 0.5f}, {AT[12] + 24, 2.5f}, {AT[13] + 20, 0.5f}, {AT[14], 0}, {AT[15] + 10, 4}, {AT[15] + 40, 6}};
        w.cliffs.add(new float[] {AT[3] + 30, AT[3] + 58, 1, 9f}); w.cliffs.add(new float[] {AT[5] + 40, AT[5] + 72, -1, 10f}); w.cliffs.add(new float[] {AT[10] + 6, AT[10] + 40, 1, 9f});

        // alberi, fontane, festoni ai lati, dove la strada è larga
        for (int p : new int[] {0, 3, 5, 10, 12, 15}) for (int i = 0; i < 5; i++) {
            float zz = AT[p] + 6f + i * (AT[p + 1] - AT[p] - 14f) / 4f; if (p == 15 && i > 2) continue;
            float sd = (i + p) % 2 == 0 ? -1f : 1f;
            if (Math.abs((zz - 7f) % 14f - 7f) < 5.2f) { if (i % 2 == 0) sight(w, SkyDecor.TREE, sd * 5.5f, 0, zz, 4.2f + 0.3f * i, sd * 0.35f); else sight(w, SkyDecor.FOUNT, sd * 4.9f, 0, zz, 1.15f, 0); }
        }
        for (int i = 0; i < 26; i++) { float zz = 24f + i * (MAP.length - 40f) / 26f; sight(w, SkyDecor.ISLE, (i % 2 == 0 ? 17f : -17f) + 1.5f * (float) Math.sin(i * 2.1f), 1.5f + 2f * (float) Math.sin(i * 1.3f), zz, 5f + (i * 7 % 3) * 0.6f, i * 0.9f); }
        // il segreto: un'isola che sembra di sfondo, sopra il secondo volo
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.6f);
    }

    /** Tromba di petali che gira sul vuoto accanto alla strada. */
    private static void gust(World3D w, float x, float z) { Enemy3 e = add(w, Enemy3.WHIRL, x, z, true, z - 4f, z + 4f, 0); e.reach = 1f; e.x0 = x; }

    /** Le gemme lungo un lancio, di corsa: più teso che da fermi. */
    private static void leap(World3D w, int z) { for (float[] q : new float[][] {{2.7f, 3.9f}, {5.3f, 5.5f}, {7.9f, 5.3f}, {10.2f, 3.3f}}) gem(w, 0, q[1], z + 0.5f + q[0]); }

    /** {x, y, z, grandezza}. */
    private static final float[] SECRET = {3.8f, 4.5f, AT[6] + 31.2f, 2.3f};

    static void finish(World3D w) {
        int z = AT[9] + 20;                                             // sul volo da una corrente all'altra
        for (float[] q : new float[][] {{0, 3.6f, 2.5f}, {-0.7f, 5.1f, 5f}, {-1.2f, 5.8f, 7.6f}, {-1.2f, 7.9f, 10.1f}, {-0.1f, 9.8f, 12.6f}, {1.15f, 9.1f, 15.6f}, {1.2f, 7.4f, 18.4f}, {0.4f, 8.5f, 21.2f}, {-0.7f, 9.3f, 23.8f}, {-0.9f, 7.8f, 27.2f}, {-0.2f, 9.2f, 31.1f}, {0f, 8.0f, 34.6f}, {0f, 4.6f, 37.4f}}) gem(w, q[0], q[1], z + q[2]);
        for (int k = 0; k < 3; k++) for (int i = 1; i < 11; i += 2) { float u = i / 11f; gem(w, 0, Math.max(i > 1 ? 3.4f : 0f, 1.6f + 2.2f * 4f * u * (1f - u)), AT[13] + k * 28 + i + 0.5f); }
        secret(w, SECRET);
    }
}
