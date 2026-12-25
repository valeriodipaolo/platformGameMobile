package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Seconda estate (58), "Radure sull'acqua": una giornata intera d'estate, da una radura all'altra attorno al lago. Ogni radura ha la sua
 * macchina di legno o il suo gioco: i ceppi, la collina dei tronchi, le zattere, il mulino, le terrazze della cascata, il ponte che cede, il
 * montacarichi, i pali che affondano. Quello che si è imparato nel livello 2 qui si usa in alto e sull'acqua.
 */
public final class LevelGlades {
    private LevelGlades() {}

    private static final String[] PARTS = {
        /* 0 i sassi della partenza */ "5:..... ..g.. ..... .11.. .1A.. .11.. ..... ..11. ..A1. ..11. ..... ..g.. 2:.....",
        /* 1 la radura dei ceppi: isolotti sfalsati nell'acqua bassa */ "2:..... _..._ _.g._ _..._ 2:_____ _..__ _.g__ _..__ 2:_____ __.._ __g._ __.._ 2:_____ _r_r_ _R_R_ _r_r_ _____ 2:..... ..g.. 2:.....",
        /* 2 la collina dei tronchi: si sale a gradoni, su due gradoni dondola un tronco */ "2:..... 11111 11A11 2:11111 22222 22B22 7:22222 33333 3C3C3 2:33333 44444 44D44 7:44444 55555 5E5E5 5:55555",
        /* 3 giù dall'altra parte, a grandi salti */ "2:44444 3D333 33333 2:22222 2B222 111A1 11111 2:..... ..g.. 2:.....",
        /* 4 le zattere */ "..... _..._ 11:_____ _..._ _.g._ _..._ 11:_____ _..._ ..... ..g.. 2:.....",
        /* 5 la radura degli istrici, coi tronchi caduti */ "..... .g.g. ..... .11.. .11.. ..g.. ..... ..11. ..11. ..g.. ..... .g.g. ..... 11111 11A11 11111 ..... c.g.c ..... ..... ..g.. 2:.....",
        /* 6 il mulino: la ruota porta in cima */ "..... 9:_____ 6:55555 55E55 2:55555 5E5E5 2:55555",
        /* 7 le terrazze della cascata: mezza strada per volta, sempre più giù */ "555.. 5E5.. 555.. ..444 ..4D4 ..444 333.. 3C3.. 333.. ..222 ..2B2 ..222 111.. 1A1.. 111.. 2:..... ..g.. 2:.....",
        /* 8 il ponte che cede */ "2:_===_ _=h=_ _===_ _h==_ _=h=_ 4:_===_ _h==_ 3:_===_ _=h=_ 2:_===_ 2:..... ..g.. 2:.....",
        /* 9 le siepi di sasso, con le cavallette in mezzo */ "..... 22.22 2:..... ..g.. 2:..... 2.222 .g... 2:..... ..g.. ..... 222.2 ...g. 2:..... ..2.. ..B.. ..2.. 3:.....",
        /* 10 il montacarichi: dal pontile basso alla cengia */ "_..._ _.g._ _..._ 5:_____ 2:77777 7G777 77777 7:77777 777G7 77777 66666 55555 44D44 33333 22222 11111 2:.....",
        /* 11 i pali che affondano */ "..g.. ..... _rr__ _Rr__ __rr_ __rR_ __rr_ _rr__ _Rr__ _rr__ _____ __.._ __g._ __.._ _____ __rr_ __rR_ _rr__ _Rr__ _r___ _rr__ _rr__ 2:..... ..g.. 2:.....",
        /* 12 le due altalene */ "11111 1A1A1 11111 6:..... ..g.. 5:..... ..g.. 5:..... ..g.. 2:.....",
        /* 13 l'ultima salita, e il portone in cima */ "11111 1A111 22222 222B2 33333 3C333 2:33333 3C3C3 6:33333 33C33 33333 3C3C3 33333 33C33 9:33333",
    };

    /** Quello che si aggiunge in coda a ogni tratto nella versione con le casse (le stanze le riempie crates). */
    private static final String[] MORE = {"", "18:_____ 5:.....", "", "", "", "24:.....", "", "", "", "9:.....", "", "12:_____ 4:..... 10:_____ 5:.....", "1:..... 12:_____ 6:.....", ""};
    private static final int[] AT = new int[PARTS.length + 1];
    private static String[] MAP;
    static { use(false); }

    /** Il tracciato di prima o quello con le casse: gli stessi tratti, alcuni più lunghi. */
    static void use(boolean crates) {
        String[] p = PARTS.clone(); if (crates) for (int i = 0; i < p.length; i++) p[i] += " " + MORE[i];
        MAP = join(p, AT); places();
    }

    static int rows() { return MAP.length; }

    /** Inizio dei tratti, per gli strumenti di prova. */
    public static int at(int part) { return AT[part]; }

    static void build(World3D w) {
        read(w, MAP);
        w.flagZ = MAP.length - 7;
        int z;
        z = AT[0]; beetle(w, 0, z + 15.0f, 0);
        z = AT[2]; bell(w, z + 10.5f, 0f); snail(w, 1, z + 16, z + 14, z + 17, 3f); bell(w, z + 22.5f, 0.5f); crow(w, 0, z + 29.5f, false, -2f, 2f, 6.7f);
        z = AT[4]; ferry(w, -0.6f, -0.35f, z + 3.4f, 0.6f, -0.35f, z + 11.4f, 1.45f, 0f, 9f); ferry(w, 0.6f, -0.35f, z + 17.4f, -0.6f, -0.35f, z + 25.4f, 1.45f, 0.5f, 9f); eagle(w, 9f, z + 34f, 8f);
        z = AT[5]; hog(w, 0, z + 9.5f, false, -2f, 2f); snail(w, 2, z + 14, z + 10, z + 16); hog(w, 0, z + 18.5f, false, -2f, 2f);
        z = AT[6]; wheel(w, 0f, 2.7f, z + 5.2f, 2.9f, 1.35f, 4, -0.55f); acornAt(w, 0, z + 15.5f, 5f);
        z = AT[7]; snail(w, 4, z + 4, z + 3, z + 5, 4f); beetle(w, 0, z + 10.5f, 2);
        z = AT[8]; w.bridgeHoles.add(z + 7); w.bridgeHoles.add(z + 12); eagle(w, -9f, z + 9f, 8f);
        z = AT[9]; acorn(w, 0, z + 4.5f); acorn(w, 0, z + 11.5f);
        z = AT[10]; crow(w, 0, z + 14.5f, false, -2f, 2f, 8.7f);
        z = AT[12]; bell(w, z + 7.5f, 0f); bell(w, z + 13.5f, 0.5f);
        z = AT[13]; hogAt(w, 0, z + 10.5f, false, -2f, 2f, 3f);

        w.turns = new float[][] {{8, 0}, {AT[1], -2}, {AT[2], -6}, {AT[2] + 26, -1}, {AT[4], 6}, {AT[5], 9}, {AT[6], 6}, {AT[7], 0}, {AT[8], -7}, {AT[9], -9}, {AT[10], -3}, {AT[11], 5}, {AT[12], 8}, {AT[13], 2}, {AT[13] + 20, 0}};
        w.relief = new float[][] {{6, 0.6f}, {AT[1], 0}, {AT[2], 0.4f}, {AT[4] - 4, 0.6f}, {AT[4] + 4, 0}, {AT[5], 0.2f}, {AT[5] + 14, 1.6f}, {AT[6], 0.6f}, {AT[7] + 16, 0.8f}, {AT[8] + 4, 0}, {AT[9], 1.2f}, {AT[10], 0.3f}, {AT[11], 0}, {AT[12], 1.6f}, {MAP.length + 60, 1.8f}};
        w.cliffs.add(new float[] {-20, AT[1] - 3, 1, 5f, 6.0f}); w.cliffs.add(new float[] {-20, AT[1] - 8, -1, 4f, 7.0f});
        w.cliffs.add(new float[] {AT[2] + 4, AT[3] + 4, -1, 11f, 2.8f});
        w.cliffs.add(new float[] {AT[5] + 3, AT[6] - 5, 1, 5f, 4.2f}); w.cliffs.add(new float[] {AT[5] + 6, AT[6] - 8, -1, 4f, 5.5f});
        w.cliffs.add(new float[] {AT[6] + 11, AT[7] + 18, 1, 11f, 1.7f});
        w.cliffs.add(new float[] {AT[9] + 2, AT[10] - 5, -1, 6f, 4.0f});
        w.cliffs.add(new float[] {AT[10] + 9, AT[10] + 24, -1, 12f, 2.0f});
        w.cliffs.add(new float[] {AT[13] + (w.crated() ? 14 : -6), MAP.length + 10, 1, 9f, 7.0f}); w.cliffs.add(new float[] {AT[13] + (w.crated() ? 16 : 4), MAP.length + 10, -1, 9f, 7.0f});

        sight(w, SkyDecor.FALL, 4.6f, 8.5f, AT[7] + 5f, 2.4f, 9f); sight(w, SkyDecor.FALL, 4.6f, 6.4f, AT[7] + 12f, 1.8f, 8f); sight(w, SkyDecor.FALL, -4.8f, 9.0f, AT[2] + 20f, 2.0f, 9f);
        sight(w, SkyDecor.LIFT, 0f, -0.8f, AT[10] + 5.6f, 1.45f, 7.4f);
        for (float[] q : STEPS) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]);
        for (float[] q : STUMPS) sight(w, SkyDecor.STUMP, q[0], q[1], q[2], q[3], 0);
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.7f);
        float[][] far = {{-15f, -1.0f, AT[1] + 10f, 4.8f}, {16f, -0.6f, AT[2] + 12f, 5f}, {-13.8f, -2.7f, AT[4] + 4.2f, 5.4f}, {17f, -1.0f, AT[4] + 24f, 5f}, {-15f, -0.6f, AT[6] + 4f, 5f}, {-16f, -1f, AT[7] + 10f, 4.6f}, {15f, -0.6f, AT[8] + 10f, 5.2f}, {16f, -0.8f, AT[10] + 4f, 5f}, {-16f, -1f, AT[11] + 12f, 5f}, {15.5f, -0.6f, AT[11] + 20f, 4.6f}};
        for (int i = 0; i < far.length; i++) sight(w, SkyDecor.ISLE, far[i][0], far[i][1], far[i][2], far[i][3], i * 0.9f);
    }

    private static void beetle(World3D w, float x, float z, float y) { add(w, Enemy3.BEETLE, x, z, false, -2f, 2f, y); }
    private static void hogAt(World3D w, float x, float z, boolean along, float lo, float hi, float y) { add(w, Enemy3.HOG, x, z, along, lo, hi, y); }
    private static void acornAt(World3D w, float x, float z, float y) { add(w, Enemy3.ACORN, x, z, false, -2f, 2f, y); }

    private static float[][] STEPS;
    private static float[][] STUMPS;
    /** Il segreto: dietro l'isola grande accanto alle zattere. */
    private static float[] SECRET;

    private static void places() {
        STEPS = new float[][] {
            {4.6f, -0.7f, AT[1] + 6f, 1.5f}, {5.2f, -0.2f, AT[1] + 10.5f, 1.4f}, {4.6f, 0.2f, AT[1] + 15f, 1.45f},
            {5.4f, 0.0f, AT[4] + 6f, 1.6f}, {5.8f, 0.4f, AT[4] + 11f, 1.5f}, {-5.2f, -0.2f, AT[4] + 20f, 1.6f},
            {-4.8f, 4.4f, AT[6] + 11f, 1.5f}, {-5.6f, 3.6f, AT[7] + 2f, 1.5f}, {-5.0f, 2.6f, AT[7] + 7f, 1.5f},
            {4.7f, -0.6f, AT[8] + 5f, 1.45f}, {5.4f, 0.0f, AT[8] + 9f, 1.4f}, {4.7f, -0.5f, AT[8] + 13f, 1.45f},
            {4.8f, 6.0f, AT[10] + 12f, 1.6f}, {5.6f, 6.6f, AT[10] + 16.5f, 1.4f},
        };
        STUMPS = new float[][] {
            {-4.4f, 0.6f, AT[1] + 8f, 1.0f}, {-5.0f, 1.3f, AT[1] + 11.5f, 0.9f}, {-4.4f, 0.8f, AT[8] + 11f, 1.0f},
            {4.4f, 0.4f, AT[11] + 5f, 1.0f}, {5.2f, 1.1f, AT[11] + 8.5f, 0.9f}, {4.6f, 0.6f, AT[11] + 12f, 1.0f}, {-4.4f, 0.6f, AT[11] + 15f, 1.0f},
        };
        SECRET = new float[] {-21.4f, -1.2f, AT[4] + 8.6f, 1.7f};
    }

    static void finish(World3D w) {
        gemsOnIsles(w, STEPS);
        for (float[] q : STUMPS) gem(w, q[0], q[1] + 0.75f, q[2]);
        for (int i = 0; i < 3; i++) { gem(w, -0.3f + 0.3f * i, 1.1f, AT[4] + 4.5f + 3f * i); gem(w, 0.3f - 0.3f * i, 1.1f, AT[4] + 18.5f + 3f * i); }
        gem(w, 0, 3.6f, AT[10] + 5.6f); gem(w, 0, 6.2f, AT[10] + 5.6f);
        gem(w, 0, 5.2f, AT[6] + 3.0f); gem(w, 0, 7.8f, AT[6] + 5.6f);
        secret(w, SECRET);
    }
}
