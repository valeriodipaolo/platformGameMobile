package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Seconda estate (57), "Il lago": la mattina d'estate in cui tutto comincia. È il primo livello in 3D, quindi insegna: una cosa alla
 * volta, sempre in un posto dove sbagliare non costa niente, e poi subito un posto dove usarla. Si cammina tra il bosco e il lago; chi vuole esce
 * dal sentiero e trova altre gemme su massi, ceppi e faraglioni.
 */
public final class LevelLake {
    private LevelLake() {}

    private static final String[] PARTS = {
        /* 0 la radura: camminare */ "3:..... ..g.. ..... ..g.. ..... .g... ..... .g... ..... ...g. ..... ...g. 2:.....",
        /* 1 la prima collina: saltare i gradini */ "2:..... 2:11111 11A11 11111 22222 22B22 2:22222 33333 33C33 3:33333 22222 2B2B2 11111 1A1A1 3:.....",
        /* 2 il ruscello: saltare un vuoto, poi uno più largo */ "..g.. 2:..... 2:_____ 3:..... ..g.. 2:..... 3:_____ 3:..... ..g.. 3:.....",
        /* 3 le casse */ "..c.. 3:..... .c.c. 3:..... ..g.. ..... ccccc 4:..... ..g.. 2:.....",
        /* 4 il pontile */ "2:..... 2:_..._ _===_ _=h=_ _===_ _=h=_ _===_ _=h=_ _===_ _=h=_ 2:_===_ 2:_..._ _.g._ 2:.....",
        /* 5 il prato degli scarabei */ "..g.. ..... ..... .g.g. ..... ..... ..g.. ..... ..... .11.. .1A.. .11g. ..... ..... .g.g. ..... ..... ..g.. 3:.....",
        /* 6 i pali */ "2:..... _rrr_ _rRr_ _rrr_ 2:..... _rr__ _Rr__ _rr__ __rr_ __rR_ __rr_ 3:..... ..g.. 2:.....",
        /* 7 il trampolino e il poggio */ "2:..... ..g.. 4:..... ooooo ..... 4:44444 44D44 3:44444 4D4D4 4:44444 33333 3C3C3 22222 2B2B2 11111 1A1A1 2:.....",
        /* 8 la riva: si passa a sinistra, poi a destra */ "..g.. ..... 2:...__ .g.__ ...__ .g.__ 2:...__ 2:..... 2:__... __.g. __... __.g. 2:__... ..... ..g.. 2:.....",
        /* 9 il tronco che dondola */ "..... ..g.. 5:..... ..g.. 5:..... ..g.. 3:.....",
        /* 10 la parete della cascata: su e giù lungo la roccia */ "..... 11... 1A... 22... 2B2.. .22.. .33.. .3C3. ..33. ..333 ..3C3 2:33333 2D222 22222 11111 1A1A1 2:..... ..g.. 2:.....",
        /* 11 il secondo pontile, con i ceppi */ "_..._ _===_ _=h=_ _===_ _=h=_ _===_ _=h=_ 2:_===_ _.._. _.g__ _..__ 2:__... __.g. 2:__... 2:.....",
        /* 12 il ripasso */ "..g.. ..... .c.c. ..... 11111 1A1A1 22222 2B2B2 2:22222 11111 2:..... 3:_____ 2:..... ..g.. ..... .g.g. 2:.....",
        /* 13 il viale */ "..g.. ..... .g.g. ..... ..g.. 2:..... ..c.. 3:..... .g.g. ..... ..g.. ..... c.g.c ..... .g.g. 9:.....",
    };

    /** Quello che si aggiunge in coda a ogni tratto nella versione con le casse (le stanze le riempie crates). */
    private static final String[] MORE = {"", "", "", "18:_____ 5:.....", "", "8:.....", "", "3:..... 14:_____ 4:.....", "", "", "", "", "22:_____ 5:.....", ""};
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
        w.firm = true;                                                                          // qui i ponti non crollano
        int z;
        // --- la gemma sopra la cassa: si impara a saltarci sopra, e a girare
        z = AT[3]; gem(w, 0, 1.9f, z + 0.5f); gem(w, -1, 1.9f, z + 4.5f); gem(w, 1, 1.9f, z + 4.5f);
        for (int i = -2; i <= 2; i += 2) gem(w, i, 1.9f, z + 10.5f);
        // --- gemme ad arco sui salti
        z = AT[2]; arc(w, 0, z + 3, z + 4); arc(w, 0, z + 11, z + 13);
        z = AT[12]; arc(w, 0, z + 13, z + 15);
        // --- nemici, uno per volta
        z = AT[5]; beetle(w, 0, z + 5.5f, false, -2f, 2f); snail(w, 1, z + 15, z + 12, z + 18);
        z = AT[7]; hog(w, 0, z + 14.5f, false, -2f, 2f);
        z = AT[8]; beetle(w, -1, z + 6.5f, true, z + 3.5f, z + 8.5f);
        z = AT[9]; bell(w, z + 9.5f, 0f);
        z = AT[10]; crow(w, 0, z + 13.5f, false, -2f, 2f, 2.2f);
        z = AT[12]; hog(w, 0, z + 9.5f, false, -2f, 2f);
        z = AT[13]; acorn(w, 0, z + 9f);

        w.turns = new float[][] {{8, 0}, {AT[1], 2}, {AT[2], 5}, {AT[3], 4}, {AT[4], -1}, {AT[5], -6}, {AT[6], -8}, {AT[7], -4}, {AT[8], 3}, {AT[9], 7}, {AT[10], 6}, {AT[11], 0}, {AT[12], -5}, {AT[13], -7}};
        w.relief = new float[][] {{0, 0}, {MAP.length + 60, 0}};
        // sponde di roccia col bosco in cima
        w.cliffs.add(new float[] {-20, AT[1] + 6, -1, 5.0f, 5.5f}); w.cliffs.add(new float[] {-20, AT[1] - 4, 1, 4.0f, 6.5f});
        w.cliffs.add(new float[] {AT[2] + 18, AT[4] - 5, 1, 4.5f, 4.2f}); w.cliffs.add(new float[] {AT[5] + 2, AT[6] - 6, -1, 5f, 4.0f});
        w.cliffs.add(new float[] {AT[9] - 2, AT[10] - 2, 1, 4.5f, 5.0f}); w.cliffs.add(new float[] {AT[10] - 1, AT[11] - 5, -1, 9f, 1.6f});
        w.cliffs.add(new float[] {w.crated() ? AT[13] + 8 : AT[12] + 20, MAP.length + 10, 1, 6f, 7.5f}); w.cliffs.add(new float[] {w.crated() ? AT[13] + 10 : AT[12] + 26, MAP.length + 10, -1, 6f, 7.5f});

        sight(w, SkyDecor.FALL, -4.6f, 6.2f, AT[10] + 9f, 2.2f, 9f);
        for (float[] q : STEPS) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]);
        for (float[] q : STUMPS) sight(w, SkyDecor.STUMP, q[0], q[1], q[2], q[3], 0);
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.7f);
        float[][] far = {{16f, -1.2f, AT[2] + 6f, 4.6f}, {-13.6f, -2.5f, AT[4] + 4f, 5.0f}, {17f, -1.0f, AT[5] + 8f, 5.0f}, {15f, -0.4f, AT[7] + 8f, 4.6f}, {-16f, -1.0f, AT[8] + 8f, 5.0f}, {16f, -0.6f, AT[11] + 8f, 5.2f}, {-15f, -1f, AT[12] + 6f, 4.6f}};
        for (int i = 0; i < far.length; i++) sight(w, SkyDecor.ISLE, far[i][0], far[i][1], far[i][2], far[i][3], i * 0.9f);
    }

    private static void beetle(World3D w, float x, float z, boolean along, float lo, float hi) { add(w, Enemy3.BEETLE, x, z, along, lo, hi, 0); }

    /** Faraglioni fuori dal sentiero, su cui si salta: {x, y, z, grandezza}. */
    private static float[][] STEPS;
    /** Ceppi giganti: {x, quota del taglio, z, raggio}. */
    private static float[][] STUMPS;
    /** Il segreto: dietro il faraglione grande a sinistra del pontile. */
    private static float[] SECRET;

    private static void places() {
        STEPS = new float[][] {
            {4.6f, -0.7f, AT[4] + 6f, 1.5f}, {5.4f, -0.4f, AT[4] + 10f, 1.4f}, {4.6f, -0.7f, AT[4] + 14f, 1.5f},
            {-4.6f, -0.7f, AT[8] + 15f, 1.5f}, {-5.6f, -0.2f, AT[8] + 18.5f, 1.4f},
            {4.8f, -0.6f, AT[11] + 4f, 1.5f}, {5.2f, 0.1f, AT[11] + 8f, 1.4f},
        };
        STUMPS = new float[][] {
            {-4.4f, 0.5f, AT[6] + 4f, 1.0f}, {-5.2f, 1.2f, AT[6] + 7.5f, 0.9f}, {4.4f, 0.6f, AT[8] + 5f, 1.0f}, {5.0f, 1.3f, AT[8] + 8f, 0.9f}, {-4.4f, 0.4f, AT[11] + 11f, 1.0f},
        };
        SECRET = new float[] {-20.6f, -1.2f, AT[4] + 7.5f, 1.7f};
    }

    static void finish(World3D w) {
        gemsOnIsles(w, STEPS);
        for (float[] q : STUMPS) gem(w, q[0], q[1] + 0.75f, q[2]);
        secret(w, SECRET);
        steel(w, 2, AT[3] + 10);
    }

    private static void steel(World3D w, int x, int z) { Levels3N.steel(w, x, z); }
}
