package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 40 del menu (43), "Corsa tra le nuvole": si corre dietro a un angioletto che scappa e tira boccioli. Il robot va da solo, da 10 a 13
 * metri al secondo; si sterza e si salta. Le gemme segnano sempre la parte buona: i boccioli, le campane e le stelle arrivano dall'altra. Tutte
 * le gemme si prendono in una corsa sola, tenendo i piedi per terra: niente lanci, niente gemme a mezz'aria (Valerio: "molle che ti fanno saltare
 * le gemme"). Il gettone va scoperto, e prenderlo non ne fa perdere nessuna.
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
        /* 6 l'onda di marmo: su e giù, a ritmo di salto */ "6:..... 4:_____ 6:11111 11A11 11111 11A11 2:11111 4:_____ 6:22222 22B22 22222 22B22 2:22222 4:_____ 6:_333_ _3C3_ _333_ _3C3_ 2:_333_ 4:_____ 7:22222 22B22 22222 22B22 2:22222 4:_____ 7:11111 11A11 11111 11A11 2:11111 4:_____ 7:..... ..g.. ..... ..g.. 8:.....",
        /* 7 la gradinata; a sinistra della seconda, dietro un pilastro di marmo, un passaggio in basso porta al gettone e torna su */ "7:11111 11A11 11111 11A11 11111 2:55222 11:..222 11:11333 8:22333 33333 33C33 33333 33C33 33333 7:44444 44D44 44444 44D44 44444 8:55555 55E55 55555 55E55 6:55555",
        /* 8 la cresta dei soli */ "2:_555_ __5E_ __55_ __5E_ __55_ __5E_ 5:_555_ _E5__ _55__ _E5__ _55__ _E5__ 5:_555_ __5E_ __55_ __5E_ 4:_555_ 7:55555",
        /* 9 giù per le terrazze, da una parte e dall'altra */ "6:55555 3:_____ 9:444__ 4D4__ 444__ 4D4__ 3:444__ 3:_____ 9:__333 __3C3 __333 __3C3 3:__333 3:_____ 9:222__ 2B2__ 222__ 2B2__ 3:222__ 3:_____ 9:__111 __1A1 __111 __1A1 3:__111 3:_____ 7:..... ..g.. ..... ..g.. 9:.....",
        /* 10 la pioggia di stelle */ "2( ...g. ..... ...g. ..... ...g. 7:..... .g... ..... .g... ..... .g... 7:..... ) ..g.. ..... ..g.. 8:.....",
        /* 11 le nuvolette */ "3:rrrrr ___Rr ___rr ___Rr ___rr 7:rrrrr rr___ rR___ rr___ rR___ 6:rrrrr rrRrr 4:_____ 7:rrrrr rrRrr rrrrr rrRrr 2:rrrrr r_r_r r_R_r r_r_r r_R_r 3:rrrrr 12:.....",
        /* 12 le quinte: marmo basso, da scansare o da saltare */ "3:..... ..g.. ..... ..g.. 5:..... 2:111.. 111g. 111.. 111g. 2:111.. 6:..... 2:..111 .g111 ..111 .g111 2:..111 8:..... 11111 11A11 11111 10:..... ..g.. ..... ..g.. 6:..... 2:..111 .g111 ..111 .g111 2:..111 6:..... 2:111.. 111g. 111.. 111g. 2:111.. 12:.....",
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
        angel(w, AT[3] - 4f, AT[4] - 4f); angel(w, AT[10] - 6f, AT[11] - 6f); angel(w, AT[12] - 6f, AT[12] + 40f);
        // --- le campane: quando il robot arriva sono sempre dalla parte opposta alle gemme
        z = AT[5]; for (int i = 0; i < 8; i++) bell(w, z + 22f * (i / 2) + (i % 2 == 0 ? 7.5f : 18.5f), i % 2 == 0 ? 0f : 0.5f);
        eagle(w, -9f, AT[6] + 40f, 9f);
        // --- la cresta: i soli girano dalla parte opposta alle gemme
        z = AT[8]; ring(w, -2.9f, 5.9f, z + 4.5f, 1.5f, 1.9f); ring(w, 2.9f, 5.9f, z + 14.5f, 1.5f, -2.0f); ring(w, -2.9f, 5.9f, z + 23f, 1.5f, 2.1f);
        // --- le stelle cadono sempre dalla parte dove non sono le gemme
        z = AT[10]; for (float[] q : new float[][] {{-0.9f, 3f}, {0.9f, 15f}, {-0.7f, 26f}, {-1.8f, 29f}, {0.7f, 38f}, {1.8f, 41f}}) LevelFair.fall(w, q[0], z + q[1]);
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
        // il segreto: il pilastro copre il passaggio finché non lo si è superato; la nuvola alta gli fa da sponda
        z = AT[7]; w.cliffs.add(new float[] {z + 14, z + 36, -1, 9f});
    }

    static void finish(World3D w) {
        w.coin = new float[] {-1.5f, 0.7f, AT[7] + 21f};
    }
}
