package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Livello 35 del menu (12), "Sulle nuvole": una traversata in cresta, dal pascolo al tempio, in dieci scene che non si somigliano.
 * Il terreno è disegnato riga per riga (una stringa = un metro, da sinistra a destra) proprio per non avere muri dritti e gradini
 * regolari; curve, salite, pareti e tempo atmosferico li dicono turns, relief, cliffs e weather.
 *
 * Simboli: spazio = vuoto, . = terreno, 1-9 = quota, g = gemma a terra, A..I = quota 1-9 con gemma, = ponte di corda, h = ponte con
 * gemma, r = zolla sospesa che cede, o = disco di bronzo che lancia, c = cassa.
 */
final class LevelSky {
    private LevelSky() {}

    private static final String[] MAP = {
        // 0 · il pascolo: colonne cadute, un dosso di sbieco
        ".....", ".....", ".....", "..g..", ".....", ".g...", ".....", "g....", ".....", ".g...",
        "....1", "...11", ".g111", "..111", ".11A1", "11221", "12B21", "12221", "1221.", ".111.",
        ".11..", "...g.", "g....", "..g..",
        // 24 · la forra: massi crollati tra due pareti, un mulinello che la percorre
        "1...2", "11..2", "1..g1", "...11", "..112", ".g..2", ".....", ".....", "22g..", "21...",
        ".....", "...g1", "..122", "...12", ".g...", ".....", ".....", "..2..", ".122g", "..21.",
        "g....", "1...1", "1.g.1", ".....",
        // 48 · il ponte di corda, con le raffiche
        ".....", ".....", " === ", " =h= ", " h== ", " === ", " === ", " === ", " ==h ", " =h= ",
        " === ", " === ", " === ", " h== ", " =h= ", " === ", ".....", "..g..",
        // 66 · la cengia che si arrampica sulla parete: il vuoto a destra, le prime meteore, in cima sei metri, poi giù
        ".....", "...g ", "...  ", ".g.  ", "1..  ", "11g  ", "221  ", "2B2  ", "332  ", "33C  ",
        "443  ", "444  ", "4D4  ", "554  ", "55E  ", "555  ", "665  ", "666  ", "6F6  ", "666  ",
        "664  ", "554  ", "444  ", "4D2  ", "222  ", "2B2  ", "221  ", "11A  ", "1..  ", "...g ",
        ".....",
        // 97 · le rovine sotto il temporale
        "..g..", ".....", ".....", "111..", ".111g", "..11.", ".....", ".....", "g....", "....g",
        ".....", "...11", ".g111", ".11..", ".....", ".c.c.", ".....", ".....",
        // 115 · i dischi di bronzo e il volo sull'abisso
        "ooooo", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        // 124 · l'arcipelago: isolotti storti e zolle che cedono; il gettone sul pilastro a destra
        ".....", ".....", ".g...", ".....", ".....", "...  ", "  r  ", " rr  ", " .g  ", "...  ",
        " ..  ", "   r ", "  rr ", "  ...", "  .g.", " ....", "1.1..", "11A..", "221.r", "22B r",
        " 21 r", " 1  2", " .  2", " .g  ", "...  ", ".....", "..g..", ".....", ".....",
        // 153 · la gola delle cascate: si zigzaga sul bordo dell'acqua
        " ....", " ..g.", "  ...", "  .1.", "  111", " .1A1", " ..22", " .12B", ".1222", "11221",
        "1A1..", "11...", "1....", ".....", "...g.", ".....", "...  ", "..   ", ".g   ", "..   ",
        "...  ", " ... ", "  ...", "  .g.", "  ...", " ....", ".....",
        // 180 · la salita nella bufera: quattro terrazze, un temporale su ognuna
        ".....", "1...g", "11.1.", "11111", "11111", "1A111", "11111", "11121", "12221", "22222",
        "222B2", "22222", "22222", "22222", "32222", "33223", "33333", "33333", "3C333", "33333",
        "33333", "33433", "34443", "44444", "44444", "44D44", "44444", "44444",
        // 208 · la lama: larga due, sotto i fulmini, con un riparo a metà
        " 444 ", " 44  ", " 4D  ", " 44  ", " 444 ", "  44 ", "  4D ", "  44 ", " 444 ", "44444",
        "44444", "44D44", "44444", "44444", "  444", "  44 ", "  4D ", "  44 ", " 444 ", " 44  ",
        " 4D  ", " 44  ", " 444 ", "44444", "33443", "33333", "3C3C3", "23332", "22222", "22B22",
        "12221", "11111", "1A.1.", ".....",
        // 242 · in cima all'acquedotto spezzato
        " 11  ", " 22  ", " 33  ", " 33  ", " 3C  ", " 33  ", " 33  ", "     ", "     ", " 333 ",
        " 3C  ", " 333 ", "  33 ", "  3C ", "  33 ", "     ", "     ", "  33 ", " 333 ", " 333 ",
        " 3C  ", " 333 ", "     ", "     ", "     ", " 222 ", " 2B2 ", " 111 ", ".....", "..g..",
        ".....",
        // 273 · il secondo ponte, dove la bufera finisce: un mulinello ci cammina sopra
        " =h= ", " ==h ", " === ", " === ", " === ", " =h= ", " === ", " === ", " === ", " h== ",
        " === ", " === ", " === ", " =h= ", " ==h ", ".....", ".....",
        // 290 · la radura degli alberi piegati, due casse, e il tornado che la spazza
        "..g..", ".....", "c...c", ".....", "g...g", ".....", ".....", "..g..", ".....", ".....",
        // 300 · la guglia: a zig-zag nel vuoto fino a nove metri
        ".1...", "g11..", " 122 ", "  22 ", "  2D4", "   44", "  444", " 445 ", "55   ", "5E5  ",
        " 566 ", "  66 ", "  6F ", "   77", "  777", " 78  ", "998  ", "99999", "99I99", "88999",
        // 320 · e il tuffo: dalla cima si salta e si vola giù lungo il pendio
        "77788", "66677", "55566", "4D445", "32333", "21B22",
        // 326 · il campo delle meteore: crateri, massi dietro cui ripararsi
        ".....", "g....", "....g", ".22..", ".22..", ".....", "g...g", "1..22", "..g21", ".....",
        ".....", "..g..", "21...", "22..1", "..g..", ".....", "...2.", "..22g", "..1..", ".....",
        "g....", "..11.", ".122.", ".12..", "....g", ".....", ".....", "..g..",
        // 354 · la corsa sulle zolle: non ci si ferma
        ".....", " ... ", "  r  ", "  r  ", "  rr ", "   r ", "   . ", "  .g ", "  .. ", "  r  ",
        " rr  ", " r   ", " r   ", " ..  ", " g.  ", " ... ", "  rr ", "   r ", "  rr ", "  r  ",
        "  r  ", " ... ", ".....", "..g..",
        // 378 · l'ultima salita: gradoni di sbieco, il falco e il mulinello, il temporale sul ripiano
        ".....", ".....", "1....", "111..", "11111", "2111A", "2221.", "22221", "22222", "B2222",
        "32222", "33322", "33333", "3333C", "33333", "33333", "33C33", "33333", "33333", "33333",
        "23333", "22333", "12223", "11222", ".A112", "..111", "....1", ".....",
        // 406 · il viale del tempio
        "..g..", ".....", "g...g", ".....", "..g..", ".....", "g...g", ".....", "..g..", ".....",
        ".....", ".....", ".....", ".....", ".....", ".....", ".....", ".....", ".....", ".....",
    };

    static int rows() { return MAP.length; }

    static void build(World3D w) {
        int n = w.length;
        w.look = new byte[n * w.W];
        for (int z = 0; z < n; z++) {
            String s = MAP[Math.min(z, MAP.length - 1)];
            for (int x = 0; x < 5; x++) {
                char c = s.charAt(x);
                int h = c == ' ' || c == 'r' ? World3D.PIT : c >= '1' && c <= '9' ? c - '0' : c >= 'A' && c <= 'I' ? c - 'A' + 1 : 0;
                w.height[z * w.W + x] = h;
                float cx = x - 2f;
                if (c == 'g' || c >= 'A' && c <= 'I' || c == 'h') gem(w, cx, h + 0.7f, z + 0.5f);
                if (c == '=' || c == 'h') w.look[z * w.W + x] = World3D.LOOK_BRIDGE;
                if (c == 'r') w.rafts.add(new float[] {x, z, -1f, 3.0f});
                if (c == 'o') w.springs.add(new float[] {cx, z + 0.5f});
                if (c == 'c') w.crate[z * w.W + x] = true;
            }
        }
        // --- forra: il primo tornado, tra due pareti
        twister(w, 31f, 43f);
        // --- ponte: perde le assi mentre ci si passa, poi crolla
        w.bridgeHoles.add(54); w.bridgeHoles.add(59);
        // --- cengia: le meteore arrivano dal vuoto e si schiantano sul sentiero, l'aquila gira al largo
        star(w, 4, 6f, 70.5f, -3f, -3.6f); star(w, 4, 12f, 79.5f, -3f, -3.6f); star(w, 4, 9.6f, 87.5f, -3f, -3.6f);
        eagle(w, 8.5f, 91f, 13f);
        // --- rovine
        storm(w, 0, 101, true, 98f, 105f, 2.9f); storm(w, -1f, 109, true, 106f, 112f, 2.9f);
        // --- volo e arcipelago
        flight(w, 115); storm(w, 1f, 140, true, 138f, 142f, 2.9f);
        // --- cascate
        eagle(w, -8f, 160f, 7.5f); star(w, -4, 6f, 164.5f, 3f, -3.4f);
        // --- bufera
        storm(w, 0, 186, true, 183f, 188f, 3.9f); storm(w, 0, 192, true, 189f, 194f, 4.9f); storm(w, 0, 199, true, 196f, 201f, 5.9f); storm(w, 0, 205, true, 203f, 207f, 6.9f);
        storm(w, -0.5f, 211, true, 209f, 214f, 6.9f); storm(w, 0.5f, 225, true, 222f, 229f, 6.9f); storm(w, 0, 236, true, 233f, 239f, 4.9f);
        // --- acquedotto
        storm(w, 0, 259, true, 252f, 262f, 5.9f);
        // --- secondo ponte
        w.bridgeHoles.add(276); w.bridgeHoles.add(280); w.bridgeHoles.add(284);
        // --- radura e voli
        twister(w, 291f, 298f);
        for (float[] q : new float[][] {{320.2f, 11.6f}, {321.4f, 11.4f}, {322.6f, 10.4f}, {323.8f, 8.8f}, {325f, 6.6f}, {326.1f, 3.8f}}) gem(w, 0, q[1], q[0]);      // il tuffo: le gemme segnano il volo
        // --- campo delle meteore
        float[][] m = {{4, 328.5f}, {-4, 332.5f}, {4, 336.5f}, {-4, 341.5f}, {4, 345.5f}, {-4, 350.5f}, {4, 352.5f}};
        for (int i = 0; i < m.length; i++) star(w, m[i][0], 6.5f + (i * 7 % 5) * 0.7f, m[i][1], m[i][0] > 0 ? -2.4f - 0.3f * (i % 3) : 2.4f + 0.3f * (i % 3), -4.2f);
        // --- ultima salita: l'aquila, poi il tornado che scende dai gradoni, il temporale sul ripiano
        eagle(w, 8f, 384f, 8f); twister(w, 396f, 403f); storm(w, 0, 390, true, 387f, 394f, 5.9f);
        eagle(w, -9f, 404f, 7f);
        w.flagZ = 420;

        // ================================================= com'è fatto il mondo attorno
        w.turns = new float[][] {{12, 0}, {46, 7}, {66, 5}, {98, -2}, {124, -7}, {150, -8}, {178, -1}, {204, 5}, {232, 10}, {262, 3}, {288, -3}, {322, -11}, {354, -5}, {384, 3}, {408, 6}};
        w.relief = new float[][] {{8, 0}, {24, 1}, {46, -1.5f}, {64, -1.5f}, {70, -1.2f}, {96, 4}, {112, 4.5f}, {150, 2}, {180, 2.5f}, {206, 8}, {240, 7}, {270, 5}, {290, 5.5f}, {326, 1.5f}, {356, 2}, {378, 2.5f}, {404, 6}, {424, 7}};
        w.weather = new float[][] {{92, 0}, {104, 0.35f}, {126, 0.12f}, {160, 0.05f}, {190, 1f}, {258, 1f}, {288, 0}};
        w.cliffs.add(new float[] {25, 47, -1, 9.5f}); w.cliffs.add(new float[] {27, 37, 1, 8f});
        w.cliffs.add(new float[] {67, 95, -1, 15f});
        w.cliffs.add(new float[] {151, 178, 1, 11f});
        w.cliffs.add(new float[] {196, 209, -1, 9f});
        w.cliffs.add(new float[] {327, 334, 1, 7f}); w.cliffs.add(new float[] {379, 402, -1, 11f}); w.cliffs.add(new float[] {396, 407, 1, 6f});

        sight(w, SkyDecor.LIFT, -7.6f, 0f, 128.0f, 1.75f, 6.6f); sight(w, SkyDecor.LIFT, -5.0f, 0f, 303.5f, 1.75f, 6.4f); sight(w, SkyDecor.LIFT, 6.4f, 0f, 347f, 1.7f, 6.0f);
        w.drafts.add(new float[] {-5.2f, 160.8f, 3.6f, 7.6f, 5.0f}); w.drafts.add(new float[] {-5.4f, 343f, 3.4f, 7.8f, 4.8f});
        for (float[] q : STEPS) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]);
        sight(w, SkyDecor.FALLEN, -4.6f, 0, 5, 6.5f, 1.2f); sight(w, SkyDecor.WALL, 3.6f, 0, 8, 7f, 1.6f); sight(w, SkyDecor.TREE, -4.0f, 0, 19, 4.2f, -1f);
        sight(w, SkyDecor.MENHIR, 3.8f, 0, 21, 3.2f, 0);
        sight(w, SkyDecor.FLAGS, -3.4f, 0, 48, 17f, 0);
        sight(w, SkyDecor.ISLE, 17f, -2f, 60, 5.5f, 0.4f); sight(w, SkyDecor.ISLE, -19f, 1f, 82, 4f, 1.4f); sight(w, SkyDecor.ISLE, 15f, 1.5f, 92, 3.4f, 2.2f); sight(w, SkyDecor.ISLE, 24f, -3f, 118, 8f, 3.1f);
       
        for (int i = 0; i < 7; i++) { float a = 3.1416f * (i + 0.5f) / 7f; sight(w, SkyDecor.MENHIR, (i % 2 == 0 ? -1 : 1) * (3.5f + 0.5f * (i % 3)), 0, 97.5f + i * 2.3f, 2.2f + 1.3f * (i * 5 % 3) / 2f, 0); }
        sight(w, SkyDecor.FALLEN, 3.2f, 0, 99, 5.5f, 1.0f); sight(w, SkyDecor.BRAZIER, -3.4f, 0, 113, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.4f, 0, 113, 1f, 0);
        sight(w, SkyDecor.ISLE, -11f, 0.5f, 122, 3.6f, 0.8f); sight(w, SkyDecor.ISLE, 12f, -1.5f, 134, 4.4f, 5.1f); sight(w, SkyDecor.ISLE, -20f, -0.5f, 147, 4.8f, 2.6f); sight(w, SkyDecor.ISLE, 21f, 1f, 152, 6.5f, 1.1f);
        sight(w, SkyDecor.FALL, 4.6f, 6.3f, 157, 1.8f, 9f); sight(w, SkyDecor.FALL, 4.9f, 7.0f, 164.5f, 2.6f, 10f); sight(w, SkyDecor.FALL, 4.5f, 5.8f, 173, 1.7f, 9f);
        sight(w, SkyDecor.TREE, -4.2f, 0, 178, 3.8f, -1f); sight(w, SkyDecor.FLAGS, 3.5f, 0, 181, 16f, 0);
        for (float z : new float[] {184, 197, 206}) { sight(w, SkyDecor.BRAZIER, 3.5f, 0, z, 1f, 0); }
        sight(w, SkyDecor.BRAZIER, -3.4f, 0, 219, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.4f, 0, 219, 1f, 0); sight(w, SkyDecor.MENHIR, -3.9f, 0, 217.5f, 3.6f, 0); sight(w, SkyDecor.MENHIR, 4.0f, 0, 221, 3.0f, 0);
        sight(w, SkyDecor.AQUEDUCT, 5.6f, 3.6f, 207, 63f, 0); sight(w, SkyDecor.AQUEDUCT, -8.6f, 2.0f, 236, 42f, 0);
        sight(w, SkyDecor.FLAGS, 3.3f, 0, 271.5f, 17f, 0);
        sight(w, SkyDecor.TREE, -4.0f, 0, 291, 4.6f, -1f); sight(w, SkyDecor.TREE, 3.9f, 0, 294, 3.6f, -1f); sight(w, SkyDecor.TREE, -5.0f, 0, 297.5f, 5.2f, -1f); sight(w, SkyDecor.TREE, 4.4f, 0, 299.5f, 4.4f, -1f);
        sight(w, SkyDecor.ISLE, 13f, 0f, 312, 5f, 0.7f); sight(w, SkyDecor.ISLE, -14f, -2f, 320, 6f, 2.9f); sight(w, SkyDecor.ISLE, 19f, 2f, 336, 7f, 4.0f);
        sight(w, SkyDecor.MENHIR, -4.0f, 0, 330, 2.6f, 0); sight(w, SkyDecor.MENHIR, -3.6f, 0, 346, 3.4f, 0); sight(w, SkyDecor.FALLEN, 3.4f, 0, 343, 5f, 1.4f);
        sight(w, SkyDecor.ISLE, -12f, 1f, 358, 4f, 1.9f); sight(w, SkyDecor.ISLE, 12f, -1f, 366, 5f, 0.2f); sight(w, SkyDecor.ISLE, -16f, 0f, 380, 7f, 3.3f);
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 1.1f);
        sight(w, SkyDecor.FALL, -4.8f, 6.6f, 386, 2.2f, 10f); sight(w, SkyDecor.TREE, 3.9f, 0, 381, 4f, 1f);
        sight(w, SkyDecor.FLAGS, 3.6f, 0, 407, 11f, 0); sight(w, SkyDecor.FLAGS, -3.6f, 0, 407, 11f, 0);
        for (float z : new float[] {408, 413}) { sight(w, SkyDecor.BRAZIER, -3.9f, 0, z, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.9f, 0, z, 1f, 0); }
        sight(w, SkyDecor.ISLE, 22f, 2f, 410, 9f, 0.9f); sight(w, SkyDecor.ISLE, -21f, 4f, 422, 8f, 2.1f);
    }

    /** Isolotti a cui si arriva saltando, fuori dal sentiero: {x, y, z, grandezza}. */
    private static final float[][] STEPS = {
        {4.4f, 0.1f, 50.5f, 1.65f}, {5.9f, 0.7f, 54f, 1.45f}, {5.2f, 1.2f, 58f, 1.78f}, {4.2f, 0.6f, 62f, 1.52f},                     // accanto al primo ponte
        {3.6f, 0.4f, 69.5f, 1.58f}, {5.4f, 1.6f, 73f, 1.32f}, {6.4f, 3.4f, 77f, 1.85f}, {4.6f, 5.0f, 81.5f, 1.45f}, {3.8f, 4.6f, 86f, 1.58f},      // nel vuoto della cengia
        {-4.6f, 0.3f, 131f, 1.58f}, {-5.8f, 1.1f, 135f, 1.45f}, {-4.4f, 1.6f, 139f, 1.72f},                                          // l'arcipelago, a sinistra
        {-4.4f, 0.4f, 171.5f, 1.58f}, {-3.6f, 0.9f, 175.5f, 1.45f},                                                           // davanti alle cascate
        {-4.2f, 2.8f, 247f, 1.58f}, {-4.8f, 3.2f, 251.5f, 1.45f}, {-4.0f, 2.8f, 256f, 1.58f},                                       // dall'altra parte dell'acquedotto
        {4.4f, 0.3f, 274.5f, 1.58f}, {5.4f, 0.9f, 278.5f, 1.52f}, {4.6f, 0.5f, 282.4f, 1.65f}, {3.9f, 0.4f, 286.3f, 1.45f},                                      // accanto al secondo ponte
        {-9.6f, 7.0f, 132.5f, 1.85f}, {-10.4f, 7.8f, 137.5f, 1.80f}, {-9.2f, 8.6f, 142.5f, 1.98f},                                             // il piano di sopra dell'arcipelago: ci porta la roccia-ascensore
        {-6.2f, 6.4f, 167.5f, 1.85f}, {-4.9f, 7.4f, 172f, 1.58f}, {-5.6f, 8.4f, 176.5f, 1.98f},                                         // sopra le cascate: ci porta la corrente
        {-4.8f, 7.6f, 309f, 1.72f}, {-5.2f, 9.0f, 313.5f, 1.72f},                                                               // accanto alla guglia
        {5.2f, 5.6f, 323f, 1.85f},
        {-6.4f, 6.6f, 349.5f, 1.85f}, {-5.0f, 7.6f, 354f, 1.58f}, {-4.4f, 5.4f, 358.5f, 1.72f},                                         // sopra il campo delle meteore
        {9.0f, 6.4f, 351f, 1.90f}, {9.6f, 5.2f, 356f, 1.80f},                                                                 // dall'altra parte, con l'ascensore
        {4.0f, 0.2f, 357.5f, 1.58f}, {5.6f, 0.5f, 362.5f, 1.55f}, {-3.9f, 0.4f, 368f, 1.58f}, {-4.4f, 0.9f, 372.5f, 1.52f},                 // attorno alle zolle
    };

    /**
     * Il segreto del livello: un masso sospeso dietro l'isola grande della cascata, più in basso del suo orlo. Niente gemme e niente isolotti
     * che ci portino: sull'isola si arriva solo con un doppio salto lungo che nessuno suggerisce, e il gettone si vede solo dall'orlo in fondo.
     */
    private static final float[] SECRET = {-17.4f, -1.2f, 391.4f, 1.7f};

    /** Dove, fuori dal sentiero, c'è una gemma da prendere: sopra colonne, muri, menhir, acquedotto, isolotti. */
    private static final float[][] PERCHES = {
        {-3.55f, 7.8f}, {-2.75f, 9.9f}, {3.6f, 2.6f}, {3.6f, 4.6f}, {3.8f, 21f}, {3.5f, 13f}, {3.9f, 101.2f},
        {-3.8f, 293f}, {3.7f, 343.8f}, {3.9f, 398f}, {-4.0f, 330f},
    };

    /** Dopo che il terreno attorno esiste (World3D.props): le gemme appollaiate, ognuna sulla superficie vera. */
    static void finish(World3D w) {
        for (float z = 208.5f; z < 270f; z += 2.6f) { float y = w.topAt(5.6f, z); if (y > 3f) gem(w, 5.6f, y + 0.7f, z); }           // il canale dell'acquedotto: una strada sospesa parallela al crinale
        for (float[] q : STEPS) gem(w, q[0], q[1] + 0.47f * q[3] + 0.75f, q[2]);
        if (w.coin != null) { w.coin[0] = SECRET[0]; w.coin[2] = SECRET[2] + 0.2f; w.coin[1] = w.groundUnder(w.coin[0], w.coin[2], 9f) + 0.7f; }
        for (float[] d : w.drafts) for (int i = 0; i < 3; i++) gem(w, d[0], 1.2f + 2.2f * i, d[1]);                         // una fila di gemme che sale: è lì che l'aria solleva
        for (float[] q : PERCHES) { float y = w.topAt(q[0], q[1]); if (y > -3f) gem(w, q[0], y + 0.7f, q[1]); else if (Boolean.getBoolean("sky.log")) System.out.println("     nessun appoggio a x " + q[0] + " z " + q[1]); }
    }

    private static void sight(World3D w, float type, float x, float y, float z, float size, float turn) { w.sights.add(new float[] {type, x, y, z, size, turn}); }
}
