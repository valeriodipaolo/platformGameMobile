package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 37 del menu (24), "Cielo alto": la notte di luna piena tra le rovine sospese. Qui il mondo si muove: massi in giostra, traghetti,
 * spole; e si combatte coi fulmini globulari invece che col vento. I simboli della mappa li spiega SkyKit.
 */
final class LevelNight {
    private LevelNight() {}

    private static final String[] MAP = {
        // 0 · il foro: un podio con un fulmine globulare che gli gira attorno, muri crollati
        ".....", ".....", ".....", "..g..", ".....", ".g.g.", ".....", ".111.", ".222.", ".2B2.",
        ".222.", ".111.", ".....", "g...g", ".....", "11...", "221..", "2B1..", "21..g", ".....",
        "..g..", "...12", "..122", ".g.22", "....2", ".....", "g....", ".....", "..g..", ".....",
        // 30 · la giostra: massi che girano in tondo sull'abisso; al centro il pilastro, per chi ha fretta
        "     ", "     ", " 1   ", " 1   ", "     ", "     ", "   2 ", "   2 ", "     ", "     ",
        "     ", " 333 ", " 333 ", " 3C3 ", " 333 ", "     ", "     ", "     ", "  2  ", "  2  ",
        "     ", "     ", " 1   ", " 1   ", "     ", "     ", ".....", "..g..", ".....", ".g.g.",
        ".....", ".....",
        // 62 · la fenditura: tra due pareti, cengia a destra, cengia a sinistra, sempre più su
        ".....", "...g.", ".....", "...22", "..222", "..2B2", "..222", "g..22", "44...", "444..",
        "4D4..", "444..", "44..g", "...66", "..666", "..6F6", "..666", "g..66", "88...", "888..",
        "8H8..", "888..", "88888", "88888", "8H8H8", "88888", "88888", "88H88", "88888",
        // 91 · le torri: cime sparse, ognuna a una quota diversa
        "88888", " 888 ", " 888 ", "     ", "     ", "  77 ", "  7G ", "  77 ", "     ", "     ",
        "     ", "99   ", "9I9  ", "99   ", "     ", "     ", "  88 ", "  888", "  8H8", "     ",
        "     ", "     ", " 66  ", " 6F  ", " 66  ", "     ", "     ", "   77", "   7G", "   77",
        "     ", "     ", "55555", "55E55", "55555", "55555", "5E5E5", "55555",
        // 129 · il traghetto: due massi fanno la spola sul vuoto
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ",
        // 153 · il giardino dei fulmini: la bufera copre la luna, si va di braciere in braciere
        "55555", "55E55", "55555", "55555", "44455", "44D45", "34444", "33444", "3C344", "33334",
        "33333", "33533", "33333", "C333C", "33333", "53335", "33333", "33C33", "33533", "33333",
        "22333", "2B233", "22223", "22222", "2222B", "42224", "22222", "22B22", "22222", "12222",
        "11122", "1A112", "11111", ".....", "..g..", ".....",
        // 189 · i tre bronzi: tre lanci di fila, da un'isola all'altra
        "ooooo", "     ", "     ", "     ", "     ", "     ", "     ", " ... ", " ... ", " .g. ",
        " ... ", " ... ", " ooo ", "     ", "     ", "     ", "     ", "     ", "     ", "...  ",
        "...  ", ".g.  ", "...  ", "...  ", "ooo  ", "     ", "     ", "     ", "     ", "     ",
        "     ", " ....", " ....", " ..g.", " ....", ".....", ".....",
        // 226 · il pozzo del vento: la corrente porta in cima alla parete
        "..g..", ".....", ".....", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "99999", "99I99", "99999", "99999", "99999", "9I999", "99999", "99999",
        // 245 · la cresta dei globi
        " 999 ", " 99  ", " 9I  ", " 99  ", " 999 ", "  99 ", "  9I ", "  99 ", "  88 ", " 888 ",
        " 88  ", " 8H  ", " 88  ", " 88  ", " 888 ", "88888", "88H88", "88888",
        // 263 · la scalinata spezzata
        "77788", "77777", "7G777", "66777", "66666", "     ", "     ", "55555", "5E555", "55544",
        "44444", "     ", "     ", "33333", "333C3", "22333", "22222", "11122", "11111", "..111",
        ".....", ".g.g.", ".....",
        // 286 · il ponte delle lanterne
        " === ", " =h= ", " === ", " h== ", " === ", " === ", " === ", " === ", " === ", " === ",
        " =h= ", " === ", " ==h ", " === ", " === ", " === ", " =h= ", " === ", ".....", ".....",
        // 306 · il pavimento che crolla: del tempio restano le lastre, e non reggono
        "..g..", "1...1", ".....", "rrrrr", "rrrrr", "r   r", "r   r", "rr.rr", " rgr ", "  .  ",
        " r r ", "rr rr", "r   r", "rrrrr", "rrrrr", "  r  ", "  r  ", " .g. ", " ... ", "r   r",
        "r   r", "rr rr", " rrr ", "  r  ", ".....", "..g..", ".....",
        // 333 · le quattro spole: massi che attraversano la strada, uno più su dell'altro
        ".....", ".g.g.", ".....", ".....", ".....", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "77777", "77G77", "77777", "7G7G7", "77777",
        // 361 · la terrazza della tromba d'aria
        "77777", "77777", "7G777", "77777", "777G7", "77777", "77777", "7G777", "77777", "77777",
        "77G77", "77777",
        // 373 · la discesa sotto le meteore
        "66777", "66667", "6F666", "55666", "55555", "5E555", "45555", "44445", "444D4", "44444",
        "34444", "33344", "3C333", "33333", "23333", "22223", "222B2", "22222", "12222", "11112",
        "1A111", "11111", "..111", "...11", ".....", "g...g", ".....", "..g..", ".....",
        // 402 · il cortile e il viale
        ".....", ".3.3.", ".....", "g...g", ".....", "3...3", ".....", "..g..", ".....", ".3.3.",
        ".....", "g...g", ".....", ".....", "..g..", ".....", ".....", "g...g", ".....", ".....",
        "..g..", ".....", ".....", "g...g", ".....", ".....", "..g..", ".....", ".....", ".....",
        ".....", ".....", ".....", ".....", ".....", ".....", ".....", ".....",
    };

    static int rows() { return MAP.length; }

    static void build(World3D w) {
        read(w, MAP);
        w.hour = SkyHour.NIGHT;
        w.flagZ = 434;
        // --- foro
        ring(w, 0f, 3.1f, 9.5f, 1.9f, 1.5f); sun(w, 0f, 1.7f, 26.5f, 1.4f, 2.0f);
        // --- giostra: sette massi in tondo; il fulmine gira stretto attorno al pilastro
        carousel(w, 0f, 1.2f, 43f, 8.6f, 1.72f, 6, 0.36f);
        ring(w, 0f, 3.9f, 43.0f, 3.3f, -1.35f);
        // --- fenditura: uno per cengia, tra una parete e l'altra
        sun(w, 0f, 3.6f, 69.9f, 1.7f, 1.9f); sun(w, 0f, 5.8f, 74.6f, 1.7f, -2.1f); sun(w, 0f, 7.8f, 79.6f, 1.7f, 2.3f);
        eagle(w, 8f, 97f, 15f);
        // --- torri
        ring(w, -1f, 10.0f, 103.5f, 2.3f, 1.9f); star(w, -4, 14f, 126.5f, 1.9f, -3.6f);
        // --- traghetto
        ferry(w, -2.3f, 5.1f, 131.3f, -2.3f, 5.1f, 150.8f, 2.1f, 0f, 15f); ferry(w, 2.4f, 5.1f, 131.3f, 2.4f, 5.1f, 150.8f, 2.1f, 0.5f, 15f);
        ring(w, 0f, 5.9f, 141f, 2.9f, 1.25f); eagle(w, -9f, 146f, 12f);
        // --- giardino dei fulmini
        storm(w, 0, 158, true, 155f, 161f, 7f); storm(w, 0, 165, true, 162f, 168f, 6f); storm(w, 0, 172, true, 169f, 175f, 6f); storm(w, 0, 179, true, 176f, 182f, 5f);
        // --- bronzi
        flight(w, 189); flight(w, 201); flight(w, 213); ring(w, 0f, 1.0f, 199.5f, 2.6f, 1.6f); eagle(w, 9f, 212f, 8f);
        // --- cresta dei globi: girano attorno alla lama e la attraversano due volte a giro
        ring(w, -0.5f, 9.9f, 248.5f, 2.6f, 1.7f); ring(w, 0.7f, 9.8f, 253.2f, 2.6f, -1.8f); ring(w, -0.5f, 8.9f, 258.4f, 2.6f, 1.9f);
        // --- scalinata
        eagle(w, -8f, 272f, 12f); star(w, 4, 12f, 271.5f, -3f, -3.6f); star(w, -4, 10f, 278.5f, 3f, -3.6f);
        // --- ponte delle lanterne: due fulmini gli girano attorno
        w.bridgeHoles.add(291); w.bridgeHoles.add(294); w.bridgeHoles.add(300);
        sun(w, 0f, 0.6f, 293f, 2.6f, 1.7f); sun(w, 0f, 0.6f, 298f, 2.6f, -1.9f);
        // --- pavimento che crolla
        storm(w, 0, 315, true, 311f, 319f, 5f); storm(w, 0, 327, true, 323f, 329f, 5f);
        // --- spole
        ferry(w, -4.2f, 1.1f, 340.6f, 4.2f, 1.1f, 340.6f, 1.75f, 0f, 8f); ferry(w, 4.4f, 2.9f, 344.9f, -4.4f, 2.9f, 344.9f, 1.75f, 0.1f, 8.6f);
        ferry(w, -4.4f, 4.7f, 349.2f, 5.6f, 4.7f, 349.2f, 1.75f, 0.2f, 8.2f); ferry(w, 3.6f, 6.3f, 353.3f, -3.6f, 6.3f, 353.3f, 1.75f, 0.1f, 7.6f);
        // --- terrazza
        twister(w, 366f, 372f); storm(w, 0, 359, true, 357f, 361f, 12f);
        // --- meteore
        float[][] m = {{4, 376.5f}, {-4, 380.5f}, {4, 385.5f}, {-4, 389.5f}, {4, 393.5f}, {-4, 398.5f}};
        for (float[] q : m) star(w, q[0], 14f, q[1], q[0] > 0 ? -2.6f : 2.6f, -4.2f);
        // --- cortile
        ring(w, 0f, 1.0f, 407.5f, 1.05f, 1.7f); sun(w, 0f, 1.8f, 409.5f, 1.8f, 2.1f); sun(w, 0f, 1.8f, 419.5f, 1.7f, -2.0f);

        // ================================================= com'è fatto il mondo attorno
        w.turns = new float[][] {{10, 0}, {30, 0}, {60, -2}, {92, 5}, {126, 9}, {153, 7}, {188, -1}, {224, -7}, {246, -10}, {286, -3}, {306, 2}, {338, 6}, {358, 4}, {382, -4}, {404, -8}, {430, -8}};
        w.relief = new float[][] {{8, 1}, {30, 0}, {57, -1}, {69, 2.5f}, {94, 2}, {153, 0.5f}, {164, 4}, {190, 3.5f}, {229, 3}, {286, 0}, {338, -1.5f}, {358, -1.5f}, {400, 5}, {430, 6}};
        w.weather = new float[][] {{142, 0}, {156, 0.92f}, {184, 0.92f}, {200, 0}, {304, 0}, {314, 0.45f}, {328, 0.45f}, {338, 0.1f}, {356, 0.1f}, {364, 0.6f}, {374, 0.5f}, {398, 0}};
        w.cliffs.add(new float[] {9, 25, -1, 7f});
        w.cliffs.add(new float[] {64, 89, -1, 14f}); w.cliffs.add(new float[] {64, 89, 1, 13f});
        w.cliffs.add(new float[] {157, 178, -1, 10f}); w.cliffs.add(new float[] {263, 267, 1, 7f});
        w.cliffs.add(new float[] {374, 396, 1, 11f}); w.cliffs.add(new float[] {402, 412, -1, 6f});

        isles(w, STEPS);
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.6f);
        // il foro
        for (float[] q : new float[][] {{-3.6f, 1.5f}, {3.6f, 1.5f}, {3.5f, 13f}, {3.4f, 28f}, {-3.4f, 28.4f}}) sight(w, SkyDecor.BRAZIER, q[0], 0, q[1], 1f, 0);
        sight(w, SkyDecor.WALL, 3.7f, 0, 4f, 7.5f, 2.2f); sight(w, SkyDecor.FALLEN, 3.4f, 0, 16f, 6f, 1.3f); sight(w, SkyDecor.TREE, 4.2f, 0, 24f, 4.4f, 1f);
        // dopo la giostra
        sight(w, SkyDecor.BRAZIER, -3.4f, 0, 58f, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.4f, 0, 58f, 1f, 0); sight(w, SkyDecor.MENHIR, 3.8f, 0, 60.5f, 3.4f, 0);
        sight(w, SkyDecor.FLAGS, 3.2f, 8f, 89.5f, 12f, 0);
        // le torri: isole lontane
        sight(w, SkyDecor.ISLE, 17f, 3f, 104f, 5f, 0.4f); sight(w, SkyDecor.ISLE, -18f, 2f, 118f, 6f, 1.4f); sight(w, SkyDecor.ISLE, 20f, -2f, 140f, 7f, 2.4f); sight(w, SkyDecor.ISLE, -19f, 5f, 150f, 5f, 0.7f);
        // il giardino: i bracieri segnano la strada nel buio
        for (float[] q : new float[][] {{3.5f, 156f}, {3.5f, 163f}, {3.5f, 170f}, {3.5f, 177f}, {-3.5f, 183f}, {3.4f, 187f}}) sight(w, SkyDecor.BRAZIER, q[0], 0, q[1], 1f, 0);
        for (int i = 0; i < 6; i++) sight(w, SkyDecor.MENHIR, 4.6f + 0.6f * (i % 2), 0, 157.5f + i * 4.3f, 2.4f + 0.9f * (i * 5 % 3), 0);
        sight(w, SkyDecor.WALL, -3.7f, 0, 180f, 6f, 1.8f);
        // i bronzi
        sight(w, SkyDecor.ISLE, 15f, 0f, 200f, 5f, 0.8f); sight(w, SkyDecor.ISLE, -16f, 1f, 208f, 6f, 2.2f); sight(w, SkyDecor.ISLE, 14f, -2f, 222f, 4.4f, 0.1f);
        for (float x : new float[] {-3.5f, 3.5f}) sight(w, SkyDecor.BRAZIER, x, 0, 226.5f, 1f, 0);
        // il pozzo
        w.drafts.add(new float[] {0f, 233f, 2.5f, 10.3f, 3.6f});
        sight(w, SkyDecor.AQUEDUCT, 6.4f, 7.2f, 238.5f, 31f, 0); sight(w, SkyDecor.ISLE, -15f, 5f, 243f, 6f, 1.0f);
        // la scalinata
        sight(w, SkyDecor.BRAZIER, -3.5f, 0, 266f, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.5f, 0, 272.5f, 1f, 0); sight(w, SkyDecor.BRAZIER, -3.5f, 0, 279f, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.5f, 0, 284.5f, 1f, 0); sight(w, SkyDecor.BRAZIER, -3.5f, 0, 284.5f, 1f, 0);
        sight(w, SkyDecor.TREE, 4.2f, 0, 281f, 4.2f, 1f);
        // ponte e tempio crollato
        for (float x : new float[] {-3.5f, 3.5f}) { sight(w, SkyDecor.BRAZIER, x, 0, 305f, 1f, 0); sight(w, SkyDecor.BRAZIER, x, 0, 331f, 1f, 0); sight(w, SkyDecor.BRAZIER, x, 0, 336f, 1f, 0); }
        sight(w, SkyDecor.ISLE, -15f, 0f, 296f, 5f, 0.3f); sight(w, SkyDecor.ISLE, 16f, 1f, 312f, 6f, 1.7f); sight(w, SkyDecor.ISLE, -17f, -1f, 326f, 5.5f, 2.9f); sight(w, SkyDecor.ISLE, 15.4f, 2.1f, 346f, 6f, 0.9f); sight(w, SkyDecor.ISLE, -18f, 4f, 356f, 5f, 2.0f);
        // terrazza e discesa
        for (float z : new float[] {358f, 370f}) { sight(w, SkyDecor.BRAZIER, -3.4f, 0, z, 1f, 0); sight(w, SkyDecor.BRAZIER, 3.4f, 0, z, 1f, 0); }
        for (float[] q : new float[][] {{-3.5f, 379f}, {-3.5f, 387f}, {-3.5f, 394f}, {3.5f, 400f}}) sight(w, SkyDecor.BRAZIER, q[0], 0, q[1], 1f, 0);
        sight(w, SkyDecor.FALL, 4.7f, 7.5f, 383f, 2.0f, 9f); sight(w, SkyDecor.MENHIR, -4.0f, 0, 383f, 3.6f, 0); sight(w, SkyDecor.MENHIR, -3.8f, 0, 391f, 2.8f, 0);
        // cortile e viale
        sight(w, SkyDecor.WALL, 3.6f, 0, 403f, 8f, 2.4f); sight(w, SkyDecor.FALLEN, 3.6f, 0, 413.5f, 5f, 1.5f);
        for (float z : new float[] {404f, 411f, 417f, 422f, 427f}) { sight(w, SkyDecor.BRAZIER, -3.8f, 0, z, 1f, 0); if (z > 412f) sight(w, SkyDecor.BRAZIER, 3.8f, 0, z, 1f, 0); }
        sight(w, SkyDecor.FLAGS, 3.6f, 0, 419f, 11f, 0); sight(w, SkyDecor.FLAGS, -3.6f, 0, 419f, 11f, 0);
        sight(w, SkyDecor.ISLE, 20f, 2f, 418f, 8f, 0.9f); sight(w, SkyDecor.ISLE, -21f, 4f, 434f, 8f, 2.1f);
    }

    /** Isolotti a cui si arriva saltando, fuori dal sentiero: {x, y, z, grandezza}. */
    private static final float[][] STEPS = {
        {-4.2f, 6.6f, 95.5f, 1.6f}, {-5.6f, 7.6f, 99.5f, 1.5f},                                                               // le torri: la via di sinistra
        {5.0f, 7.4f, 103.0f, 1.6f}, {-4.0f, 5.8f, 109.5f, 1.6f}, {-4.6f, 5.0f, 114f, 1.5f}, {4.6f, 5.4f, 123f, 1.7f},
        {-4.6f, 0.4f, 191.5f, 1.7f}, {-6.0f, 1.0f, 196f, 1.6f}, {-4.8f, 0.6f, 200f, 1.7f}, {4.8f, 0.3f, 206f, 1.7f}, {5.6f, 0.9f, 210.5f, 1.6f},      // tra un lancio e l'altro
        {4.4f, 0.3f, 285.6f, 1.6f}, {5.6f, 0.8f, 289.6f, 1.55f}, {4.8f, 0.5f, 293.8f, 1.6f}, {5.6f, 0.9f, 298.0f, 1.55f}, {4.4f, 0.4f, 302.0f, 1.6f},   // accanto al ponte
        {-4.3f, 0.3f, 310f, 1.6f}, {-5.4f, 0.9f, 314.3f, 1.55f}, {-4.4f, 0.5f, 318.6f, 1.6f}, {4.4f, 0.4f, 322.6f, 1.6f}, {5.0f, 0.8f, 327f, 1.55f},     // attorno al pavimento
    };

    /** Il segreto: un masso dietro l'isola grande a destra delle spole. La terza spola, quando è tutta a destra, le passa abbastanza vicino. */
    private static final float[] SECRET = {22.4f, 2.0f, 356.6f, 1.8f};

    private static final float[][] PERCHES = {{3.7f, 6.4f}, {3.7f, 9.2f}, {3.4f, 17f}, {3.8f, 60.5f}, {-3.7f, 182.4f}, {-4.0f, 383f}, {3.6f, 405.6f}, {3.6f, 408.6f}, {3.7f, 414.5f}, {5.2f, 161.8f}, {5.2f, 170.4f}};

    static void finish(World3D w) {
        for (int i = 0; i < 8; i++) { float a = i * 0.7854f + 0.39f; gem(w, 8.6f * (float) Math.cos(a), 2.0f, 43f + 8.6f * (float) Math.sin(a)); }      // sulla strada della giostra: si prendono girando
        for (float z = 135f; z < 150f; z += 3f) { gem(w, -2.3f, 5.9f, z); gem(w, 2.4f, 5.9f, z + 1.5f); }                                                    // e su quella dei traghetti
        for (int i = 0; i < 7; i++) gem(w, 1.5f * (float) Math.sin(i * 1.5f), 0.9f + 1.5f * i, 233f + 1.9f * (float) Math.cos(i * 1.5f));                    // nel pozzo: una spirale che sale
        gem(w, 0f, 2.0f, 340.6f); gem(w, 0f, 3.8f, 344.9f); gem(w, 0f, 5.6f, 349.2f); gem(w, 0f, 7.2f, 353.3f);
        for (float z = 240f; z < 268f; z += 2.6f) { float y = w.topAt(6.4f, z); if (y > 5f) gem(w, 6.4f, y + 0.7f, z); }                               // sull'acquedotto
        gemsOnIsles(w, STEPS);
        perch(w, PERCHES);
        secret(w, SECRET);
    }
}
