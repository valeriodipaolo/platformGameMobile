package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Livello 35 del menu (12), "Sulle nuvole": una traversata in cresta, dal pascolo al tempio, in dieci scene che non si somigliano.
 * Il terreno è disegnato riga per riga (una stringa = un metro, da sinistra a destra) proprio per non avere muri dritti e gradini
 * regolari; curve, salite, pareti e tempo atmosferico li dicono turns, relief, cliffs e weather.
 *
 * Simboli: spazio = vuoto, . = terreno, 1-9 = quota, g = gemma a terra, A B C D E = quota 1-5 con gemma, = ponte di corda, h = ponte con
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
        ".....", ".....", " === ", " =h= ", " === ", " === ", " h== ", " === ", " === ", " ==h ",
        " === ", " === ", " =h= ", " === ", " === ", " === ", ".....", "..g..",
        // 66 · la cengia: parete a sinistra, il vuoto a destra, le prime meteore
        ".....", "...g ", "...  ", ".g.  ", "...  ", "1..  ", "11g  ", "111  ", "1A1  ", "121  ",
        "222  ", "22B  ", "222  ", "223  ", "233  ", "33C  ", "333  ", "333  ", "3C3  ", "333  ",
        "332  ", "32B  ", "222  ", "2B2  ", "221  ", "11A  ", "111  ", "1..  ", "...g ", ".....",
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
        " === ", " =h= ", " === ", " === ", " === ", " === ", " =h= ", " === ", " === ", " === ",
        " === ", " =h= ", " === ", " === ", " === ", ".....", ".....",
        // 290 · la radura degli alberi piegati, due casse, due voli in fila
        "..g..", ".....", "c...c", ".....", "g...g", ".....", "..1..", ".111.", ".1A1.", "..1..",
        ".....", "ooooo", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        ".....", ".....", "..g..", ".....", ".....", "ooooo", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", ".....", ".....",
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
                int h = c == ' ' || c == 'r' ? World3D.PIT : c >= '1' && c <= '9' ? c - '0' : c >= 'A' && c <= 'E' ? c - 'A' + 1 : 0;
                w.height[z * w.W + x] = h;
                float cx = x - 2f;
                if (c == 'g' || c >= 'A' && c <= 'E' || c == 'h') gem(w, cx, h + 0.7f, z + 0.5f);
                if (c == '=' || c == 'h') w.look[z * w.W + x] = World3D.LOOK_BRIDGE;
                if (c == 'r') w.rafts.add(new float[] {x, z, -1f, 3.0f});
                if (c == 'o') w.springs.add(new float[] {cx, z + 0.5f});
                if (c == 'c') w.crate[z * w.W + x] = true;
            }
        }
        // --- forra
        whirl(w, 0, 31, false, -2f, 2f); whirl(w, -1f, 39, false, -2f, 2f); crow(w, 0, 47, false, -2f, 2f, 2.1f);
        // --- ponte: raffiche alterne, il falco lo taglia
        Levels3W.wind(w, 51, 63, 4.6f, 0f, 1f); crow(w, 0, 57, false, -2f, 2f, 2.1f);
        // --- cengia: le meteore arrivano dal vuoto e si schiantano sul sentiero
        star(w, 4, 6f, 70.5f, -3f, -3.6f); star(w, 4, 9f, 79.5f, -3f, -3.6f); star(w, 4, 9f, 87.5f, -3f, -3.6f);
        // --- rovine
        storm(w, 0, 101, true, 98f, 105f, 2.9f); storm(w, -1f, 109, true, 106f, 112f, 2.9f);
        // --- volo e arcipelago
        flight(w, 115); crow(w, 0, 120.5f, false, -2f, 2f, 4.6f);
        crow(w, 0, 136, false, -2f, 2f, 2.1f); storm(w, 1f, 140, true, 138f, 142f, 2.9f);
        // --- cascate
        whirl(w, 0, 167, false, -2f, 2f); crow(w, 0, 173, false, -2f, 2f, 2.1f); star(w, -4, 6f, 164.5f, 3f, -3.4f);
        // --- bufera
        storm(w, 0, 186, true, 183f, 188f, 3.9f); storm(w, 0, 192, true, 189f, 194f, 4.9f); storm(w, 0, 199, true, 196f, 201f, 5.9f); storm(w, 0, 205, true, 203f, 207f, 6.9f);
        storm(w, -0.5f, 211, true, 209f, 214f, 6.9f); storm(w, 0.5f, 225, true, 222f, 229f, 6.9f); storm(w, 0, 236, true, 233f, 239f, 4.9f);
        // --- acquedotto
        crow(w, 0, 250.5f, false, -2f, 2f, 5.1f); crow(w, 0, 264, false, -2f, 2f, 5.1f); storm(w, 0, 259, true, 252f, 262f, 5.9f);
        // --- secondo ponte
        whirl(w, 0, 281, true, 275f, 286f); Levels3W.wind(w, 276, 286, 5f, 1.5f, -1f);
        // --- radura e voli
        whirl(w, 0, 294, false, -2f, 2f); flight(w, 301); star(w, 4, 7.5f, 306.5f, -2.6f, -2.8f); flight(w, 315); crow(w, 0, 320.5f, false, -2f, 2f, 4.6f);
        // --- campo delle meteore
        float[][] m = {{4, 328.5f}, {-4, 332.5f}, {4, 336.5f}, {-4, 341.5f}, {4, 345.5f}, {-4, 350.5f}, {4, 352.5f}};
        for (int i = 0; i < m.length; i++) star(w, m[i][0], 6.5f + (i * 7 % 5) * 0.7f, m[i][1], m[i][0] > 0 ? -2.4f - 0.3f * (i % 3) : 2.4f + 0.3f * (i % 3), -4.2f);
        whirl(w, 0, 338, false, -2f, 2f);
        // --- zolle
        crow(w, 0, 361.5f, false, -2f, 2f, 2.1f); crow(w, 0, 369, false, -2f, 2f, 2.1f);
        // --- ultima salita
        whirl(w, 0, 394, false, -2f, 2f); storm(w, 0, 390, true, 387f, 397f, 5.9f); crow(w, 0, 404.5f, false, -2f, 2f, 2.1f);
        w.flagZ = 420;

        // ================================================= com'è fatto il mondo attorno
        w.turns = new float[][] {{12, 0}, {46, 7}, {66, 5}, {98, -2}, {124, -7}, {150, -8}, {178, -1}, {204, 5}, {232, 10}, {262, 3}, {288, -3}, {322, -11}, {354, -5}, {384, 3}, {408, 6}};
        w.relief = new float[][] {{8, 0}, {24, 1}, {46, -1.5f}, {64, -1.5f}, {70, -1.2f}, {96, 4}, {112, 4.5f}, {150, 2}, {180, 2.5f}, {206, 8}, {240, 7}, {270, 5}, {290, 5.5f}, {326, 1.5f}, {356, 2}, {378, 2.5f}, {404, 6}, {424, 7}};
        w.weather = new float[][] {{92, 0}, {104, 0.35f}, {126, 0.12f}, {160, 0.05f}, {190, 1f}, {258, 1f}, {288, 0}};
        w.cliffs.add(new float[] {25, 47, -1, 9.5f}); w.cliffs.add(new float[] {27, 48, 1, 8f});
        w.cliffs.add(new float[] {67, 95, -1, 12f});
        w.cliffs.add(new float[] {151, 178, 1, 11f});
        w.cliffs.add(new float[] {196, 209, -1, 9f});
        w.cliffs.add(new float[] {327, 340, 1, 7f}); w.cliffs.add(new float[] {379, 402, -1, 11f}); w.cliffs.add(new float[] {396, 407, 1, 6f});

        sight(w, SkyDecor.FALLEN, -4.6f, 0, 5, 6.5f, 1.2f); sight(w, SkyDecor.WALL, 3.6f, 0, 8, 7f, 1.6f); sight(w, SkyDecor.TREE, -4.0f, 0, 19, 4.2f, -1f);
        sight(w, SkyDecor.MENHIR, 3.8f, 0, 21, 3.2f, 0);
        sight(w, SkyDecor.FLAGS, 3.4f, 0, 47.5f, 18f, 0); sight(w, SkyDecor.FLAGS, -3.4f, 0, 49, 15f, 0);
        sight(w, SkyDecor.ISLE, 17f, -2f, 60, 5.5f, 0.4f); sight(w, SkyDecor.ISLE, -19f, 1f, 82, 4f, 1.4f); sight(w, SkyDecor.ISLE, 15f, 1.5f, 92, 3.4f, 2.2f); sight(w, SkyDecor.ISLE, 24f, -3f, 118, 8f, 3.1f);
        sight(w, SkyDecor.BIRDS, 14f, 0.5f, 78, 9, 0); sight(w, SkyDecor.BIRDS, 0f, -2.5f, 128, 11, 0);
        for (int i = 0; i < 7; i++) { float a = 3.1416f * (i + 0.5f) / 7f; sight(w, SkyDecor.MENHIR, (i % 2 == 0 ? -1 : 1) * (3.5f + 0.5f * (i % 3)), 0, 97.5f + i * 2.3f, 2.2f + 1.3f * (i * 5 % 3) / 2f, 0); }
        sight(w, SkyDecor.FALLEN, 3.2f, 0, 99, 5.5f, 1.0f); sight(w, SkyDecor.BRAZIER, -3.4f, 0, 113, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.4f, 0, 113, 1f, 0);
        sight(w, SkyDecor.ISLE, -11f, 0.5f, 122, 3.6f, 0.8f); sight(w, SkyDecor.ISLE, 12f, -1.5f, 134, 4.4f, 5.1f); sight(w, SkyDecor.ISLE, -13f, 2f, 145, 4.8f, 2.6f); sight(w, SkyDecor.ISLE, 21f, 1f, 152, 6.5f, 1.1f);
        sight(w, SkyDecor.FALL, 4.6f, 8.2f, 157, 1.8f, 9f); sight(w, SkyDecor.FALL, 4.9f, 9.2f, 164.5f, 2.6f, 10f); sight(w, SkyDecor.FALL, 4.5f, 7.6f, 173, 1.7f, 9f);
        sight(w, SkyDecor.TREE, -4.2f, 0, 178, 3.8f, -1f); sight(w, SkyDecor.FLAGS, 3.5f, 0, 181, 16f, 0);
        for (float z : new float[] {184, 197, 206}) { sight(w, SkyDecor.BRAZIER, 3.5f, 0, z, 1f, 0); }
        sight(w, SkyDecor.BRAZIER, -3.4f, 0, 219, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.4f, 0, 219, 1f, 0); sight(w, SkyDecor.MENHIR, -3.9f, 0, 217.5f, 3.6f, 0); sight(w, SkyDecor.MENHIR, 4.0f, 0, 221, 3.0f, 0);
        sight(w, SkyDecor.AQUEDUCT, 7.2f, 3.4f, 208, 78f, 0); sight(w, SkyDecor.AQUEDUCT, -8.6f, 2.0f, 236, 42f, 0);
        sight(w, SkyDecor.FLAGS, 3.3f, 0, 271.5f, 17f, 0);
        sight(w, SkyDecor.TREE, -4.0f, 0, 291, 4.6f, -1f); sight(w, SkyDecor.TREE, 3.9f, 0, 294, 3.6f, -1f); sight(w, SkyDecor.TREE, -5.0f, 0, 297.5f, 5.2f, -1f); sight(w, SkyDecor.TREE, 4.4f, 0, 299.5f, 4.4f, -1f);
        sight(w, SkyDecor.BIRDS, -10f, 1f, 304, 13, 0); sight(w, SkyDecor.ISLE, 13f, 0f, 312, 5f, 0.7f); sight(w, SkyDecor.ISLE, -14f, -2f, 320, 6f, 2.9f); sight(w, SkyDecor.ISLE, 19f, 2f, 336, 7f, 4.0f);
        sight(w, SkyDecor.MENHIR, -4.0f, 0, 330, 2.6f, 0); sight(w, SkyDecor.MENHIR, -3.6f, 0, 346, 3.4f, 0); sight(w, SkyDecor.FALLEN, 3.4f, 0, 343, 5f, 1.4f);
        sight(w, SkyDecor.ISLE, -12f, 1f, 358, 4f, 1.9f); sight(w, SkyDecor.ISLE, 12f, -1f, 366, 5f, 0.2f); sight(w, SkyDecor.ISLE, -16f, 0f, 380, 7f, 3.3f); sight(w, SkyDecor.BIRDS, 8f, 0f, 372, 9, 0);
        sight(w, SkyDecor.FALL, -4.8f, 9f, 386, 2.2f, 10f); sight(w, SkyDecor.TREE, 3.9f, 0, 381, 4f, 1f);
        sight(w, SkyDecor.FLAGS, 3.6f, 0, 407, 11f, 0); sight(w, SkyDecor.FLAGS, -3.6f, 0, 407, 11f, 0);
        for (float z : new float[] {408, 413}) { sight(w, SkyDecor.BRAZIER, -3.9f, 0, z, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.9f, 0, z, 1f, 0); }
        sight(w, SkyDecor.ISLE, 22f, 2f, 410, 9f, 0.9f); sight(w, SkyDecor.ISLE, -21f, 4f, 422, 8f, 2.1f);
    }

    private static void sight(World3D w, float type, float x, float y, float z, float size, float turn) { w.sights.add(new float[] {type, x, y, z, size, turn}); }
}
