package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Livello 35 del menu (12), "Sulle nuvole": il robot si sveglia in paradiso e lo attraversa in festa. Prati di nuvola, giardini di fontane,
 * ponti d'arcobaleno, una torre di marmo che si sale girandole attorno, l'arcipelago, la valle delle cascate, il colonnato, la grande scala
 * e i pilastri; in fondo la muraglia bianca col portone d'oro. Ogni scena ha il suo modo di muoversi, e quasi tutte vanno anche in alto.
 *
 * Il terreno è disegnato riga per riga (una stringa = un metro, da sinistra a destra). Simboli: spazio = vuoto, . = nuvola, 1-9 = marmo a
 * quella quota, g = gemma a terra, A..I = quota 1-9 con gemma, = ponte d'arcobaleno, h = ponte con gemma, r = nuvoletta che cede,
 * o = molla, c = cassa.
 */
final class LevelEden {
    private LevelEden() {}

    private static final String[] MAP = {
        // 0 · il risveglio: prato di nuvola, un anfiteatro basso
        ".....", ".....", ".....", "..g..", ".....", ".g.g.", ".....", "..g..", ".....", ".....",
        "1...1", "11.11", "1.g.1", "21.12", "2A.A2", "21.12", "11.11", "1...1", "..g..", ".....",
        ".....", "..g..", ".....", ".....",
        // 24 · il giardino delle fontane: aiuole di marmo messe a scacchiera, un mulinello di petali ci gira in mezzo
        "11...", "1A...", "11...", "...11", "...A1", "...11", ".....", ".g...", "..11.", "..2A.",
        "..11.", ".....", "g....", "11..1", "1A.12", "1..22", "...2B", ".g.12", "....1", ".....",
        "..g..", ".....",
        // 46 · il primo ponte d'arcobaleno
        ".....", ".....", " === ", " =h= ", " ==h ", " === ", " === ", " h== ", " =h= ", " === ",
        " === ", " === ", " ==h ", " =h= ", " h== ", " === ", " === ", " === ", ".....", "..g..",
        // 66 · la torre bianca: si sale a tornanti, da un lato all'altro, otto metri sopra le nuvole
        ".....", ".....", "11...", "1A1..", "1122.", "..22.", "..2B3", "...33", "...3C", "..443",
        ".444.", ".4D..", "554..", "55...", "5E6..", ".666.", "..6F7", "..677", "...77", "..88G",
        ".8888", "88888", "88H88", "88888", "8H8H8", "88888", "88888",
        // 93 · e giù: terrazze larghe, a grandi salti
        "77777", "7G777", "66666", "55555", "55E55", "44444", "3C333", "33333", "22222", "111A1",
        "11111", ".....", "..g..", ".....",
        // 107 · l'arcipelago: isole di nuvola, temporalini, nuvolette che cedono sotto i piedi
        ".....", "...  ", ".g.  ", "...  ", "     ", "  ...", "  .g.", "  ...", "   . ", "  r  ",
        "  r  ", " rr  ", " ... ", ".1A1.", ".111.", " ... ", "     ", "     ", " ..  ", "..g  ",
        " .. r", "   rr", "   r ", "  .. ", "  .g.", "  ...", "  .. ", " rr  ", " r   ", "...  ",
        ".g.  ", "...  ", ".....", ".....",
        // 141 · la valle delle cascate: due pareti di cumuli, si serpeggia lungo il bordo dell'acqua
        "..g..", "....1", "...12", " ..2B", "  .22", "  112", " .1A.", " ... ", "...  ", ".g.  ",
        "11.  ", "1A.. ", "221..", "22...", "2B1..", "11...", "...g ", " ..  ", " ..  ", " .g. ",
        "  ...", "  .11", "  .1A", "  .22", "  112", " ..1 ", ".... ", ".g...", ".....", ".....",
        // 171 · le molle: si vola dentro l'arcobaleno
        "ooooo", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        ".....", ".....", "..g..", ".....", ".....",
        // 185 · il colonnato: pilastri e architravi, si passa sotto, in mezzo e sopra; i temporalini ci girano sopra
        "2...2", "2.g.2", "2...2", ".....", ".121.", ".2B2.", ".121.", ".....", "2...2", "3.g.3",
        "2...2", ".....", "g.c.g", ".....", "2.1.2", "32123", "3C2C3", "32123", "2.1.2", ".....",
        ".g.g.", ".....", "..2..", ".232.", ".2C2.", ".232.", "..2..", ".....", "g...g", ".....",
        ".....",
        // 216 · il secondo ponte: l'aquila, e di fianco l'acquedotto di marmo
        " === ", " h== ", " =h= ", " ==h ", " === ", " === ", " === ", " =h= ", " === ", " === ",
        " === ", " h== ", " === ", " === ", " === ", " =h= ", " === ", " === ", " ==h ", " === ",
        ".....", "..g..", ".....",
        // 239 · la grande scala: cinque rampe, ognuna col suo pianerottolo, fino a nove metri
        ".....", "11111", "1A1A1", "22222", "22222", "22222", "2B222", "22222", "33333", "33333",
        "44444", "44444", "444D4", "44444", "44444", "44444", "55555", "55E55", "66666", "66666",
        "66666", "6F666", "66666", "66666", "77777", "77777", "88888", "88888", "88H88", "88888",
        "99999", "9I9I9", "99999", "99999",
        // 273 · i pilastri: da un capitello all'altro, sopra il vuoto
        "99999", " 999 ", "  9  ", "     ", "     ", " 99  ", " 9I  ", " 99  ", "     ", "   99",
        "   9I", "   99", "     ", "     ", " 888 ", " 8H8 ", " 888 ", "     ", "     ", "77   ",
        "7G   ", "77   ", "     ", " 777 ", " 7G7 ", " 777 ", "88888", "88H88", "88888", "88888",
        // 303 · il tuffo nell'arcobaleno
        "77777", "66666", "55555", "44444", "33333", "22222", "11111", ".....", ".....", "..g..",
        // 313 · il frutteto: alberi in fiore, casse, un temporalino pigro, un mulinello di petali
        ".....", "g...g", "c...c", ".....", "..1..", ".1A1.", "..1..", ".....", "g...g", ".....",
        "11.11", "1A.A1", "11.11", ".....", "..g..", ".....", ".....", ".....",
        // 331 · la corsa sulle nuvolette: cedono una dopo l'altra, non ci si ferma
        " ... ", " .g. ", "  r  ", "  rr ", "   r ", "   r ", "  rr ", " rr  ", " r   ", " ..  ",
        " g.  ", " ..  ", " r   ", " rr  ", "  rr ", "   r ", "   rr", "    r", "   ..", "   g.",
        "  ...", " rr  ", "rr   ", "r    ", "rr   ", " r   ", "...  ", ".g.  ", ".....", ".....",
        // 361 · l'ultima salita: due scale che si incrociano, col temporale nel mezzo
        ".....", "1....", "11...", "221..", "2B2..", "333..", ".332.", "..222", "..3C3", "...33",
        "..444", ".44D4", "44444", "44444", "4D4D4", "44444", "44444", "33333", "22222", "11111",
        "11111", ".g.g.", ".....",
        // 384 · il viale della festa e il sagrato
        "..g..", ".....", "g...g", ".....", "..g..", ".....", "c.g.c", ".....", "..g..", ".....",
        "g...g", ".....", "c.g.c", ".....", "g...g", ".....", "..g..", ".....", ".....", ".....",
        ".....", ".....", ".....", ".....", ".....", ".....", ".....", ".....", ".....",
    };

    static final int FLAG = 404;

    static int rows() { return MAP.length; }

    static void build(World3D w) {
        SkyKit.read(w, MAP);
        // giardino: il mulinello di petali
        twister(w, 29f, 43f);
        // primo ponte
        w.bridgeHoles.add(56); w.bridgeHoles.add(62);
        // torre: in cima un temporalino; l'aquila aspetta sulle terrazze della discesa
        eagle(w, 9f, 98f, 11.5f); storm(w, 0, 89.5f, true, 87f, 91.5f, 10.9f);
        // arcipelago
        storm(w, 0, 121f, true, 119.5f, 122.5f, 3.9f); storm(w, 1f, 132f, true, 131f, 134f, 2.9f);
        // cascate
        storm(w, 0f, 143f, true, 141f, 145f, 2.9f); storm(w, -1f, 153f, true, 151f, 156f, 4.9f);
        // molle
        flight(w, 171);
        // colonnato
        storm(w, 0, 188f, true, 186f, 189f, 2.9f); storm(w, 0, 196.5f, true, 194f, 198.5f, 2.9f); storm(w, 0, 206f, true, 204f, 207f, 2.9f);
        // secondo ponte
        w.bridgeHoles.add(221); w.bridgeHoles.add(225); w.bridgeHoles.add(229); eagle(w, -9f, 226f, 7f);
        // grande scala: un temporalino su due pianerottoli, un mulinello su quello in mezzo
        storm(w, 0, 244f, true, 241.5f, 246.5f, 4.9f); twister(w, 251.2f, 254.2f); storm(w, 0, 260f, true, 257.5f, 262.5f, 8.9f); storm(w, 0, 271f, true, 269.5f, 273f, 11.9f);
        // pilastri
        eagle(w, 9f, 283f, 15f);
        // il tuffo: le gemme segnano il volo
        for (float[] q : new float[][] {{302.6f, 11.4f}, {303.8f, 11.2f}, {305f, 10.2f}, {306.2f, 8.6f}, {307.4f, 6.4f}, {308.6f, 3.8f}}) gem(w, 0, q[1], q[0]);
        // frutteto
        storm(w, 0, 318f, true, 316f, 320f, 2.9f); twister(w, 326f, 330f);
        // ultima salita
        storm(w, 0, 374.5f, true, 372f, 377f, 6.9f); eagle(w, -9f, 368f, 8f);
        w.flagZ = FLAG;

        w.turns = new float[][] {{10, 0}, {28, -4}, {46, -6}, {66, -2}, {92, 6}, {112, 9}, {140, 3}, {168, -5}, {190, -8}, {216, -4}, {238, 4}, {272, 9}, {300, 5}, {326, -3}, {346, -8}, {366, -3}, {388, 2}};
        w.relief = new float[][] {{8, 0}, {26, 1.4f}, {44, 0}, {66, 0}, {92, 3}, {106, 2}, {140, 0.5f}, {168, 3}, {184, 3}, {214, 4.5f}, {238, 4.5f}, {272, 8}, {300, 7}, {314, 3}, {330, 2}, {360, 2}, {384, 5}, {400, 6}, {420, 6}};
        w.cliffs.add(new float[] {142, 169, 1, 11f}); w.cliffs.add(new float[] {150, 163, -1, 8f});
        w.cliffs.add(new float[] {362, 380, 1, 9f});

        for (float[] q : STEPS) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]);
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 1.1f); for (float[] q : BACK) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], 0.4f);
        sight(w, SkyDecor.LIFT, 5.2f, 0f, 124f, 1.75f, 6.0f); sight(w, SkyDecor.LIFT, -5.0f, 0f, 319f, 1.75f, 6.2f);
        w.drafts.add(new float[] {-5.4f, 131.5f, 3.4f, 7.6f, 4.6f}); w.drafts.add(new float[] {5.3f, 345f, 3.4f, 7.8f, 4.8f});
        // fontane
        for (float[] q : new float[][] {{-4.8f, 23.6f}, {4.8f, 23.6f}, {4.9f, 30f}, {-4.9f, 40.5f}, {4.7f, 182.5f}, {-4.7f, 182.5f}, {-4.8f, 323f}, {4.8f, 325.5f}, {-5.0f, 390f}, {5.0f, 390f}, {-5.0f, 396f}, {5.0f, 396f}}) sight(w, SkyDecor.FOUNT, q[0], 0, q[1], 1.15f, 0);
        // festoni di bandierine, alberi in fiore
        sight(w, SkyDecor.FLAGS, -3.5f, 0, 47.5f, 18.5f, 0); sight(w, SkyDecor.FLAGS, 3.5f, 0, 215f, 22f, 0); sight(w, SkyDecor.FLAGS, 3.4f, 0, 386.6f, 15f, 0); sight(w, SkyDecor.FLAGS, -3.4f, 0, 386.6f, 15f, 0);
        float[][] trees = {{-4.3f, 6f, 4.0f}, {4.4f, 9.5f, 4.6f}, {-4.6f, 27f, 4.4f}, {4.6f, 43f, 4.2f}, {-4.4f, 104f, 4.2f}, {4.3f, 187f, 4.6f}, {-4.4f, 200f, 4.4f}, {4.4f, 210f, 4.0f}, {-4.4f, 313.5f, 4.8f}, {4.2f, 315.5f, 4.2f}, {4.6f, 321.5f, 5.0f}, {-4.4f, 328f, 4.4f}, {-7.4f, 399f, 4.8f}, {7.4f, 399f, 4.8f}};
        for (float[] q : trees) sight(w, SkyDecor.TREE, q[0], 0, q[1], q[2], q[0] < 0 ? -0.35f : 0.35f);
        sight(w, SkyDecor.AQUEDUCT, 5.6f, 4.2f, 213f, 31.2f, 1f);
        sight(w, SkyDecor.FALL, 4.7f, 6.6f, 147f, 2.0f, 9f); sight(w, SkyDecor.FALL, 4.8f, 7.2f, 154f, 2.6f, 10f); sight(w, SkyDecor.FALL, 4.6f, 6.0f, 161f, 1.8f, 9f);
        // isole grandi attorno, qualcuna con la sua cascata
        float[][] far = {{15f, -1f, 24f, 5f}, {-17f, 0f, 44f, 5.5f}, {18f, 2f, 62f, 5f}, {-20f, 3f, 84f, 6f}, {17f, 1f, 104f, 5f}, {-15f, -1f, 122f, 4.6f}, {20f, 0f, 138f, 6f}, {-18f, 2f, 172f, 6f}, {16f, 1f, 186f, 4.6f}, {-19f, 0f, 208f, 6f}, {19f, 3f, 244f, 6.5f}, {-17f, 4f, 268f, 5.5f}, {18f, 5f, 292f, 6f}, {-18f, 1f, 316f, 5.5f}, {17f, 0f, 336f, 5f}, {-20f, 1f, 356f, 6f}};
        for (int i = 0; i < far.length; i++) sight(w, SkyDecor.ISLE, far[i][0], far[i][1], far[i][2], far[i][3], i * 0.9f);
    }

    /** Isolotti di nuvola a cui si arriva saltando, fuori dal sentiero: {x, y, z, grandezza}. */
    private static final float[][] STEPS = {
        {4.4f, 0.1f, 48.5f, 1.65f}, {5.8f, 0.7f, 52f, 1.5f}, {5.2f, 1.2f, 56f, 1.75f}, {4.3f, 0.6f, 60f, 1.55f},                       // accanto al primo ponte
        {-4.6f, 7.4f, 88f, 1.6f}, {4.8f, 6.8f, 94f, 1.6f}, {5.6f, 5.0f, 98.5f, 1.6f},                                                 // attorno alla cima della torre
        {4.4f, 0.4f, 109.5f, 1.6f}, {-4.4f, 0.3f, 114f, 1.6f}, {-5.4f, 1.0f, 118f, 1.5f},                                            // l'arcipelago
        {9.2f, 6.2f, 126.5f, 1.8f}, {8.4f, 7.2f, 131f, 1.7f}, {6.6f, 6.2f, 135.5f, 1.7f},                                             // il piano di sopra, con la nuvola-ascensore
        {-7.4f, 7.0f, 137f, 1.8f}, {-5.8f, 7.8f, 141.5f, 1.7f}, {-5.2f, 6.6f, 146f, 1.8f},                                            // e dall'altra parte, con la corrente
        {-4.4f, 0.4f, 217f, 1.6f}, {-5.4f, 0.9f, 221f, 1.5f}, {-4.6f, 0.5f, 225f, 1.65f}, {-4.4f, 0.4f, 229f, 1.6f}, {-4.4f, 0.4f, 233f, 1.6f},  // accanto al secondo ponte
        {4.6f, 8.2f, 276.5f, 1.7f}, {-4.4f, 8.0f, 283.5f, 1.7f}, {4.6f, 7.4f, 291f, 1.7f},                                            // tra i pilastri
        {-8.4f, 6.4f, 322f, 1.8f}, {-7.6f, 7.4f, 326.5f, 1.7f}, {-6.0f, 6.0f, 331f, 1.7f},                                            // sopra il frutteto
        {-3.9f, 0.4f, 336f, 1.6f}, {4.6f, 0.4f, 333.5f, 1.55f},                                                                    // attorno alle nuvolette
        {7.0f, 7.0f, 350.5f, 1.8f}, {5.6f, 6.0f, 355f, 1.7f},                                                                      // sopra le nuvolette, con la corrente
    };

    /**
     * Il segreto: una nuvola bassa dietro l'isola grande a sinistra della torre bianca, che la copre alla vista. Nessuna gemma e nessun
     * isolotto lo suggerisce: bisogna provare a buttarsi sull'isola con un doppio salto lungo e girarle attorno. Da lì tre nuvole riportano giù.
     */
    static final float[] SECRET = {-21.5f, -0.4f, 93f, 1.8f};
    private static final float[][] BACK = {{-15.8f, 0.6f, 97.5f, 1.6f}, {-10.0f, 1.6f, 94.5f, 1.6f}, {-5.4f, 0.8f, 100f, 1.5f}};

    /** Dopo che il terreno attorno esiste (World3D.props): le gemme appollaiate, ognuna sulla superficie vera. */
    static void finish(World3D w) {
        for (float z = 214.5f; z < 243f; z += 2.6f) { float y = w.topAt(5.6f, z); if (y > 3f) gem(w, 5.6f, y + 0.7f, z); }          // il canale dell'acquedotto
        for (float[] q : STEPS) gem(w, q[0], q[1] + 0.47f * q[3] + 0.75f, q[2]);
        for (float[] d : w.drafts) for (int i = 0; i < 3; i++) gem(w, d[0], 1.2f + 2.2f * i, d[1]);                         // una fila di gemme che sale: è lì che l'aria solleva
        w.coin = new float[] {SECRET[0], w.groundUnder(SECRET[0], SECRET[2] + 0.2f, 9f) + 0.7f, SECRET[2] + 0.2f};
    }

    private static void sight(World3D w, float type, float x, float y, float z, float size, float turn) { w.sights.add(new float[] {type, x, y, z, size, turn}); }
}
