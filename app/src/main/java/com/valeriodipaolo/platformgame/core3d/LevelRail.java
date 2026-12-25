package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 9 del menu (59), "La ferrovia": la vecchia ferrovia dei boscaioli gira attorno al lago, sale sulle colline e
 * lo attraversa su ponti di travi. Il carrello corre da solo, da 10 a 13 metri al secondo; si cambia binario e si salta. Le gemme segnano sempre
 * il binario buono, e si prendono tutte in una corsa sola; il gettone va scoperto.
 */
public final class LevelRail {
    private LevelRail() {}

    private static final String[] PARTS = {
        /* 0 la stazione */ "10:..... 6( ..g.. ..... ) 4:.....",
        /* 1 i binari interrotti: si impara a cambiare corsia */ "5:..... .__g. .__g. .__g. 9:..... .g__. .g__. .g__. 9:..... ._g_. ._g_. ._g_. 8:..... .__g. .__g. .__g. 9:..... .g__. .g__. .g__. 6:.....",
        /* 2 il primo ponte sul lago, con due tratti crollati */ "2:..... 3:_===_ _=h=_ _===_ _=h=_ _===_ _=h=_ 4:_===_ 3:_____ 4:_===_ _=h=_ _===_ _=h=_ _===_ _h==_ _===_ _h==_ 4:_===_ 4:_____ 5:_===_ 4:..... ..g.. ..... ..g.. 4:.....",
        /* 3 la segheria: tronchi che dondolano a tempo col carrello */ "3( 5:..... .g... ..... .g... ..... .g... 6:..... ...g. ..... ...g. ..... ...g. ..... ) 6:.....",
        /* 4 le cataste: barili di dinamite sui binari */ "5:..... ...g. ..... ...g. ...g. ...g. ..... ...g. 4:..... .g... ..... .g... .g... .g... ..... .g... 3:..... ..g.. ..... ..g.. ..g.. ..g.. ..... ..g.. 3:..... ...g. ..... ...g. ...g. ...g. ..... ...g. 4:..... .g... ..... .g... .g... .g... ..... .g... 7:.....",
        /* 5 il ponte crollato: un salto dopo l'altro */ "2:..... 5:_===_ 3:_____ 3:_===_ _=h=_ _=h=_ 3:_===_ 4:_____ 3:_===_ _==h_ _==h_ 4:_===_ 4:_____ 3:_===_ _h==_ _h==_ 4:_===_ 5:_____ 6:_===_ 4:..... ..g.. ..... ..g.. 4:.....",
        /* 6 la gola delle cascate: calabroni di traverso, un binario per volta */ "8:..... ...g. ..... ...g. 5:..... .__g. .__g. .__g. 8:..... .g... ..... .g... 5:..... .g__. .g__. .g__. 8:..... ..g.. ..... ..g.. 8:.....",
        /* 7 i trampolini dei boscaioli */ "6:..... ooooo 7:_____ 12:_..._ _.g._ _ooo_ 7:_____ 12:_..._ _.g._ _ooo_ 7:_____ 9:_..._ 6:..... ..g.. ..... ..g.. 10:.....",
        /* 8 la collina: gradini di traversine */ "7:11111 11A11 11111 11A11 11111 7:22222 22B22 22222 22B22 22222 7:33333 33C33 33333 33C33 33333 8:33333 ",
        /* 9 e giù, un salto alla volta */ "7:22222 2B222 22222 2B222 7:11111 111A1 11111 111A1 9:..... ..g.. ..... ..g.. 6:.....",
        /* 10 i vagoni morti: istrici sui binari, buche, barili */ "5:..... .__g. .__g. .__g. 6:..... ...g. ..... ...g. ...g. ...g. ..... ...g. 7:..... ._g_. ._g_. ._g_. 6:..... .g... ..... .g... .g... .g... ..... .g... 7:..... .g__. .g__. .g__. 9:.....",
        /* 11 il gran ponte: tutta la baia, con i vuoti e i tronchi */ "3:_===_ _==h_ _===_ _==h_ 7:_===_ 4:_____ 5:_===_ _h==_ _===_ _h==_ 8:_===_ 5:_____ 5:_===_ _==h_ _===_ _==h_ 9:_===_ 4:_____ 6:_===_ _=h=_ 3:_===_",
        /* 12 la festa della stazione d'arrivo */ "4:..... 9( ..g.. ..... ) 34:.....",
    };
    private static final int[] AT = new int[PARTS.length + 1];
    private static final String[] MAP = join(PARTS, AT);

    static int rows() { return MAP.length; }

    /** Inizio dei tratti, per gli strumenti di prova. */
    public static int at(int part) { return AT[part]; }

    static void build(World3D w) {
        read(w, MAP);
        w.firm = true; w.crateKind = new byte[w.crate.length];
        w.flagZ = MAP.length - 6;
        Levels3W.cart(w, 0, MAP.length + 10);
        w.autoZ = AT[12] + 24;
        int z;
        z = AT[3]; for (int i = 0; i < 6; i++) bell(w, z + 22f * (i / 2) + (i % 2 == 0 ? 7.5f : 18.5f), i % 2 == 0 ? 0f : 0.5f);
        z = AT[4]; keg(w, -1, z + 8); keg(w, 0, z + 9); keg(w, 1, z + 19); keg(w, 0, z + 20); keg(w, -1, z + 29); keg(w, 1, z + 29); keg(w, -1, z + 39); keg(w, 0, z + 40); keg(w, 1, z + 50); keg(w, 0, z + 51);
        z = AT[5]; eagle(w, 9f, z + 30f, 8f);
        z = AT[6]; wasp(w, -1.1f, z + 9.5f); wasp(w, 1.1f, z + 25.5f); wasp(w, -1.4f, z + 41.5f);
        z = AT[7] + 6; for (int i = 0; i < 3; i++) leap(w, z + PITCH * i);
        z = AT[10]; keg(w, -1, z + 17); keg(w, 0, z + 18); keg(w, 1, z + 40); keg(w, 0, z + 41);
        z = AT[11]; eagle(w, 10f, z + 34f, 9f);

        w.turns = new float[][] {{10, 0}, {AT[1] + 24, 5}, {AT[2] + 20, 2}, {AT[2] + 44, -6}, {AT[3] + 30, -10}, {AT[4] + 20, -4}, {AT[5] + 10, 5}, {AT[5] + 46, 10}, {AT[6] + 30, 3}, {AT[7] + 20, -5}, {AT[8] + 20, -9}, {AT[9] + 14, -4}, {AT[10] + 24, 6}, {AT[11] + 16, 9}, {AT[11] + 60, 2}, {AT[12] + 20, -2}};
        w.relief = new float[][] {{10, 0.6f}, {AT[1] + 30, 2.2f}, {AT[2] + 6, 1.6f}, {AT[2] + 40, 2.4f}, {AT[3] + 26, 6.5f}, {AT[4] + 4, 5.5f}, {AT[4] + 44, 3.0f}, {AT[5] + 10, 4.2f}, {AT[5] + 60, 3.6f}, {AT[6] + 28, 7.0f}, {AT[7], 4.5f}, {AT[7] + 50, 2.0f}, {AT[8] + 20, 3.6f}, {AT[9] + 10, 3.0f}, {AT[10], 0.8f}, {AT[10] + 40, 3.2f}, {AT[11] + 8, 5.0f}, {AT[11] + 66, 3.4f}, {AT[12] + 20, 1.2f}, {AT[12] + 60, 1.0f}};
        w.cliffs.add(new float[] {-20, AT[1] + 20, -1, 5f, 5.5f}); w.cliffs.add(new float[] {AT[1] + 6, AT[2] - 8, 1, 5f, 4.5f});
        w.cliffs.add(new float[] {AT[3] + 4, AT[4] + 26, -1, 8f, 3.8f}); w.cliffs.add(new float[] {AT[4] + 10, AT[5] - 8, 1, 6f, 4.0f});
        w.cliffs.add(new float[] {AT[6] - 1, AT[7] - 8, 1, 12f, 2.0f}); w.cliffs.add(new float[] {AT[6] + 6, AT[7] - 10, -1, 11f, 2.2f});
        w.cliffs.add(new float[] {AT[8] + 6, AT[9] + 18, 1, 9f, 4.0f}); w.cliffs.add(new float[] {AT[10] + 4, AT[11] - 8, -1, 6f, 4.5f});
        w.cliffs.add(new float[] {AT[12] + 14, MAP.length + 10, 1, 7f, 6.5f}); w.cliffs.add(new float[] {AT[12] + 14, MAP.length + 10, -1, 7f, 6.5f});

        sight(w, SkyDecor.FALL, 4.8f, 8.0f, AT[6] + 14f, 2.4f, 10f); sight(w, SkyDecor.FALL, -4.8f, 7.6f, AT[6] + 28f, 2.6f, 10f); sight(w, SkyDecor.FALL, 4.8f, 8.4f, AT[6] + 42f, 2.2f, 10f);
        for (int i = 0; i < 26; i++) { float zz = 60f + i * (MAP.length - 110f) / 26f; sight(w, SkyDecor.ISLE, (i % 2 == 0 ? 17f : -17f) + 1.5f * (float) Math.sin(i * 2.1f), -1.0f - Wood.LAKE + Wood.lake(w, zz) + 1.2f * (i % 3), zz, 4.6f + (i * 7 % 3) * 0.6f, i * 0.9f); }
        // il segreto: un faraglione che sembra di sfondo, di fianco all'ultimo volo: ci si posa sopra dopo aver preso le gemme, e con un salto si torna sui binari
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.6f);
    }

    private static void keg(World3D w, int lane, int z) { Levels3W.crateK(w, lane + 2, z, World3D.C_NITRO); }

    /** Un calabrone che resta sul binario sbagliato, ondeggiando di poco. */
    private static void wasp(World3D w, float x, float z) { crow(w, x, z, false, x - 0.35f, x + 0.35f, 0.9f); }

    /** Da un trampolino all'altro: sette metri d'acqua e un isolotto lungo, dove si atterra comodi anche col doppio salto. */
    private static final int PITCH = 21;

    /** Le gemme di un lancio stanno tutte nella salita, dove si passa comunque: dal culmine in poi si è liberi di sterzare e di risaltare. */
    private static void leap(World3D w, int z) { for (float[] q : new float[][] {{1.5f, 2.3f}, {3.1f, 4.2f}, {4.8f, 5.3f}}) gem(w, 0, q[1], z + 0.5f + q[0]); }

    /** {x, y, z, grandezza}. */
    private static final float[] SECRET = {4.3f, -0.9f, AT[7] + 6 + 2 * PITCH + 12.2f, 2.3f};

    static void finish(World3D w) {
        for (int p : new int[] {2, 5, 11}) for (int z = AT[p]; z < AT[p + 1]; z++) if (w.cell(2, z) == World3D.PIT && w.cell(2, z - 1) != World3D.PIT) {      // un arco di gemme su ogni vuoto
            int n = 0; while (w.cell(2, z + n) == World3D.PIT) n++;
            for (int i = 0; i < 3; i++) { float u = (i + 0.5f) / 3f; gem(w, 0, 1.3f + 1.5f * 4f * u * (1f - u) * 0.8f, z + u * n); }
        }
        secret(w, SECRET);
    }
}
