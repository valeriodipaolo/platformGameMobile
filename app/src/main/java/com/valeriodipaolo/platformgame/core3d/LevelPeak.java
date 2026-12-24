package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 39 del menu (34), "La vetta": l'ultima salita, all'alba, nella neve. Si parte dai pascoli imbiancati e si arriva al tempio in
 * cima alla montagna. Dal cielo non cade fuoco ma ghiaccio (SkyFx: i seracchi). I simboli della mappa li spiega SkyKit.
 */
final class LevelPeak {
    private LevelPeak() {}

    private static final String[] MAP = {
        // 0 · il campo base
        ".....", ".....", ".....", "..g..", ".....", ".g...", ".....", "...11", "..111", "..1A1",
        "...11", ".g...", ".....", "22...", "221..", "2B1..", "11..g", ".....", "..g..", ".....",
        "...1.", ".g.11", "...1.", ".....",
        // 24 · il ghiacciaio: crepacci di sbieco
        ".....", "....g", ".... ", "...  ", "..  .", ".  ..", "  .g.", " ....", ".....", ".g...",
        " ....", "  ...", ".  ..", "..  g", "...  ", ".... ", ".....", "..g..", ".....", "  ...",
        "   ..", ".   .", "..   ", "g..  ", ".....", ".....", "...g.", ".....",
        // 52 · tre ponti di fila: si parte e non ci si ferma più
        " === ", " =h= ", " === ", " === ", " === ", " === ", " h== ", " === ", ".....", "..g..",
        " === ", " ==h ", " === ", " === ", " === ", " === ", " =h= ", " === ", ".....", "..g..",
        " === ", " =h= ", " === ", " === ", " === ", " === ", " ==h ", " === ", ".....", ".....",
        // 82 · la scalinata del gigante: gradoni da due metri, la parete a sinistra
        ".....", ".g.g.", ".....", "22...", "222..", "222..", "2B2..", "22444", "22444", "22D44",
        "22444", "66644", "66644", "6F644", "66644", "66888", "66888", "668H8", "66888", "jjj88",
        "jJj88", "jjj88", "jjj88", "jjlll", "jjlLl", "jjlll", "jllll", "lllll", "lllll", "lLlLl",
        "lllll",
        // 113 · il pianoro nella tormenta
        "lllll", "lLlll", "llnnl", "llnll", "lllll", "Llllm", "llllm", "nnlll", "lnlLl", "lllll",
        "llllL", "lllnl", "llnnl", "lllll", "lLlLl", "lllll",
        // 129 · la funivia: due massi scendono e risalgono l'abisso
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ",
        // 161 · il labirinto dei seracchi: corridoi a terra, o di cima in cima
        "55555", "55E55", "55555", "44444", "33333", "77733", "7G733", "77733", "33333", "3C333",
        "33777", "33777", "5377G", "53777", "33333", "3333C", "77337", "77337", "G7337", "77357",
        "33337", "33337", "3C377", "33777", "33333", "37733", "377C3", "37733", "3G733", "37735",
        "33333", "33C33", "33333", "22333", "22223", "2B222", "22222", "11222", "11111", "1A111",
        "...11", ".....", ".....", ".g.g.", ".....", ".....",
        // 207 · la grande ruota: massi che salgono in tondo fino alla cresta
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "lllll", "llLll",
        "lllll", " lll ", " lL  ", " lll ", "  lL ", " lll ", "lllll", "     ", "     ",
        // 236 · la colata: giù a balzi lungo la cascata di ghiaccio
        "99999", "99I99", "99999", "     ", "     ", "66666", "6F666", "66666", "     ", "     ",
        "33333", "333C3", "33333", "     ", "     ",
        // 251 · la cornice di neve: regge un attimo
        ".....", "..g..", ".....", "rr   ", "rr   ", "rr   ", "rrr  ", " rrr ", "  rrr", "   rr",
        "   rr", "  .g.", "  ...", "   rr", "   rr", "  rrr", " rrr ", "rrr  ", "rr   ", "rr   ",
        "g..  ", "...  ", "rrr  ", " rrr ", "  rrr", " rrr ", ".....", "..g..", ".....",
        // 280 · il volo sulle correnti: da una colonna d'aria all'altra
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ",
        "     ", "     ", "     ", "     ", "     ", "     ", "     ", "     ", "99999", "99I99",
        "99999", "99999", "9I9I9", "99999",
        // 314 · la cresta nella bufera
        " 999 ", " 99  ", " 9I  ", " 99  ", " 999 ", "  99 ", "  jj ", "  jJ ", "  jj ", " jjj ",
        " jj  ", " jJ  ", "kkj  ", "kK   ", "kk   ", "kkk  ", " kkk ", "  kk ", "  kK ", "  kk ",
        " kkk ", "kkkkk", "kkKkk", "kkkkk", "kkkkk", "kKkkk", "kkkkk", "kkkkk", "kkkKk", "kkkkk",
        "kkkkk",
        // 345 · la valanga: giù di corsa mentre vien giù la montagna
        "99kkk", "999kk", "9I999", "99999", "88999", "88889", "8H888", "77888", "77777", "7G777",
        "66777", "66666", "6666F", "55666", "55555", "5E555", "44555", "44444", "444D4", "33444",
        "33333", "3C333", "22333", "22222", "222B2", "11222", "11111", "1A111", "..111", ".....",
        // 375 · l'ultima parete: due rocce fanno da ascensore
        ".....", ".g.g.", ".....", ".....", "     ", "     ", "     ", "     ", "     ", "     ",
        "99999", "99I99", "99999", "99999",
        // 389 · la vetta
        "99999", "9I999", "jjjjj", "jjjJj", "kkkkk", "kKkkk", "lllll", "lllLl", "mmmmm", "mMmmm",
        "nnnnn", "nnNnn", "nnnnn", "NnnnN", "nnnnn", "nnNnn", "nnnnn", "NnnnN", "nnnnn", "nnNnn",
        "nnnnn", "NnnnN", "nnnnn", "nnNnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn",
        "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn", "nnnnn",
        "nnnnn", "nnnnn",
    };

    static int rows() { return MAP.length; }

    static void build(World3D w) {
        read(w, MAP);
        w.hour = SkyHour.DAWN;
        w.snow = new float[][] {{0, 0.60f}, {24, 0.74f}, {60, 0.86f}, {110, 1f}, {431, 1f}};
        w.flagZ = 425;
        // --- ghiacciaio
        ice(w, 4, 27.5f); ice(w, -4, 34.5f); ice(w, 4, 42.5f); ice(w, -4, 48.5f);
        // --- tre ponti
        w.bridgeHoles.add(55); w.bridgeHoles.add(65); w.bridgeHoles.add(75); eagle(w, 8.5f, 66f, 9f);
        // --- scalinata del gigante
        ice(w, 4, 87.5f); ice(w, 4, 91.5f); ice(w, 4, 95.5f); ice(w, 4, 103.5f);
        // --- tormenta
        storm(w, 0, 117, true, 114f, 120f, 15f); storm(w, 0, 125, true, 122f, 128f, 15f);
        // --- funivia: l'aquila ci gira attorno, il fulmine globulare la taglia a metà strada
        ferry(w, -2.3f, 12.1f, 131.3f, -2.3f, 5.1f, 158.8f, 2.1f, 0f, 20f); ferry(w, 2.4f, 12.1f, 131.3f, 2.4f, 5.1f, 158.8f, 2.1f, 0.5f, 20f);
        ring(w, 0f, 9.3f, 145f, 3.0f, 1.2f); eagle(w, -10f, 150f, 15f);
        // --- labirinto
        ice(w, 4, 171.5f); ice(w, -4, 175.5f); ice(w, 4, 181.5f); ice(w, -4, 187.5f); ice(w, 4, 191.5f);
        // --- la grande ruota
        wheel(w, 0f, 7.4f, 216.1f, 7.0f, 1.7f, 5, -0.34f);
        eagle(w, 9f, 232f, 17f);
        // --- la cornice
        eagle(w, 8f, 280.5f, 8f);
        // --- le correnti
        w.drafts.add(new float[] {0f, 285.0f, 2.4f, 5.0f, 2.6f}); w.drafts.add(new float[] {-2.6f, 293.0f, 2.4f, 6.5f, 2.6f}); w.drafts.add(new float[] {2.4f, 301.0f, 2.4f, 8.0f, 2.6f}); w.drafts.add(new float[] {0f, 306.6f, 2.4f, 10.4f, 1.6f});
        // --- la bufera sulla cresta
        storm(w, -0.5f, 322, true, 320f, 326f, 12f); storm(w, 0f, 333, true, 330f, 336f, 14f);
        twister(w, 338f, 344f);
        // --- la valanga
        float[][] m = {{4, 347.5f}, {-4, 350.5f}, {4, 353.5f}, {-4, 357.5f}, {4, 360.5f}, {-4, 363.5f}, {4, 366.5f}, {-4, 369.5f}, {4, 372.5f}};
        for (float[] q : m) ice(w, q[0], q[1]);
        ice(w, 4, 409.5f); ice(w, -4, 417.5f);
        // --- l'ultima parete
        sight(w, SkyDecor.LIFT, -1.6f, -1.0f, 380.4f, 1.6f, 9.6f); sight(w, SkyDecor.LIFT, 1.9f, -1.0f, 381.3f, 1.6f, 9.6f);

        // ================================================= com'è fatto il mondo attorno
        w.turns = new float[][] {{10, 0}, {28, 2}, {52, 4}, {82, 3}, {112, -4}, {130, -6}, {160, -6}, {190, 1}, {208, 4}, {236, 6}, {252, 5}, {280, 0}, {314, -5}, {332, -9}, {350, -6}, {374, 2}, {392, 4}, {425, 4}};
        w.relief = new float[][] {{8, 0}, {24, 0}, {52, -1}, {83, -1.5f}, {103, 2}, {129, 2}, {163, 0.5f}, {182, 4}, {207, 3.5f}, {282, 1.5f}, {314, 1}, {352, 5}, {376, 4.5f}, {392, 5}, {425, 6}};
        w.weather = new float[][] {{0, 0.12f}, {106, 0.12f}, {115, 0.8f}, {127, 0.8f}, {140, 0.12f}, {312, 0.14f}, {322, 0.95f}, {343, 0.95f}, {362, 0.4f}, {376, 0.12f}, {392, 0f}};
        w.cliffs.add(new float[] {84, 112, -1, 19f}); w.cliffs.add(new float[] {166, 193, 1, 11f}); w.cliffs.add(new float[] {170, 196, -1, 9f});
        w.cliffs.add(new float[] {349, 372, 1, 14f}); w.cliffs.add(new float[] {392, 440, -1, 13f}); w.cliffs.add(new float[] {392, 440, 1, 11f});

        isles(w, STEPS);
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.6f);
        // il campo base
        sight(w, SkyDecor.FLAGS, -3.4f, 0, 4f, 16f, 0); sight(w, SkyDecor.WALL, 3.6f, 0, 6f, 7f, 1.7f); sight(w, SkyDecor.BRAZIER, 3.5f, 0, 3f, 1f, 0); sight(w, SkyDecor.TREE, 4.2f, 0, 18f, 4.0f, 1f); sight(w, SkyDecor.MENHIR, -3.9f, 0, 21f, 3.2f, 0);
        sight(w, SkyDecor.ISLE, 17f, -2f, 34f, 5.5f, 0.4f); sight(w, SkyDecor.ISLE, -18f, 1f, 46f, 5f, 1.4f); sight(w, SkyDecor.ISLE, 19f, 1f, 74f, 6f, 2.2f); sight(w, SkyDecor.ISLE, -17f, -1f, 66f, 5f, 0.6f);
        // la scalinata
        sight(w, SkyDecor.FLAGS, 3.4f, 0, 83f, 15f, 0); sight(w, SkyDecor.ISLE, 16f, 6f, 98f, 5f, 1.1f);
        // la funivia
        sight(w, SkyDecor.ISLE, 17f, 6f, 138f, 6f, 0.3f); sight(w, SkyDecor.ISLE, -19f, 3f, 144f, 6f, 1.9f); sight(w, SkyDecor.ISLE, 19f, 0f, 160f, 5f, 2.7f);
        // il labirinto
        for (float[] q : new float[][] {{3.5f, 163f}, {-3.5f, 200f}, {3.5f, 205f}, {-3.5f, 205f}}) sight(w, SkyDecor.BRAZIER, q[0], 0, q[1], 1f, 0);
        sight(w, SkyDecor.FALLEN, 3.4f, 0, 198f, 5.5f, 1.4f); sight(w, SkyDecor.MENHIR, 4.0f, 0, 203.5f, 3.4f, 0);
        // la ruota e la colata
        sight(w, SkyDecor.ISLE, -15f, 6f, 224f, 5.5f, 0.8f); sight(w, SkyDecor.ISLE, 16f, 4f, 214f, 6f, 1.7f); sight(w, SkyDecor.AQUEDUCT, -6.0f, 8.6f, 236f, 31f, 0);
        // la cornice e le correnti
        sight(w, SkyDecor.ISLE, 15f, 0f, 262f, 5f, 0.5f); sight(w, SkyDecor.ISLE, 17f, 2f, 290f, 6f, 2.5f); sight(w, SkyDecor.ISLE, -17f, 1f, 302f, 6f, 1.2f); sight(w, SkyDecor.ISLE, 15f, 7f, 318f, 5f, 0.2f);
        for (float x : new float[] {-3.5f, 3.5f}) sight(w, SkyDecor.BRAZIER, x, 0, 278.6f, 1f, 0);
        // la valanga e l'ultima parete
        sight(w, SkyDecor.MENHIR, -3.8f, 0, 356f, 3.4f, 0); sight(w, SkyDecor.MENHIR, -4.1f, 0, 364f, 2.6f, 0); sight(w, SkyDecor.WALL, -3.7f, 0, 366f, 7f, 1.9f);
        for (float x : new float[] {-3.5f, 3.5f}) sight(w, SkyDecor.BRAZIER, x, 0, 376f, 1f, 0);
        sight(w, SkyDecor.ISLE, -16f, 6f, 384f, 6f, 1.6f); sight(w, SkyDecor.ISLE, 17f, 3f, 392f, 6f, 2.6f);
    }

    /** Ghiaccio che si stacca dall'alto: da che lato arriva, dove cade. */
    private static void ice(World3D w, float side, float z) {
        float g = Math.max(0f, w.height[(int) z * w.W + 2]);
        star(w, side, g + 8f, z, side > 0 ? -2.2f : 2.2f, -4.2f);
    }

    /** Isolotti a cui si arriva saltando, fuori dal sentiero: {x, y, z, grandezza}. */
    private static final float[][] STEPS = {
        {4.4f, 0.2f, 27.5f, 1.6f}, {5.4f, 0.8f, 31.5f, 1.55f}, {-4.4f, 0.4f, 38f, 1.6f}, {-5.2f, 1.0f, 42.4f, 1.55f},                                           // attorno ai crepacci
        {4.4f, 0.3f, 51.4f, 1.6f}, {5.4f, 0.8f, 55.6f, 1.55f}, {4.5f, 0.5f, 59.6f, 1.6f}, {-4.4f, 0.4f, 63.4f, 1.6f}, {-5.2f, 0.9f, 67.4f, 1.55f}, {4.6f, 0.4f, 71.6f, 1.6f}, {5.0f, 0.8f, 75.6f, 1.55f}, {4.2f, 0.4f, 79.6f, 1.6f},      // accanto ai ponti
        {4.6f, 9.4f, 224.5f, 1.6f}, {5.4f, 10.4f, 229f, 1.6f},                                                                   // sopra la cresta della ruota
        {4.4f, 4.6f, 240.5f, 1.6f}, {4.8f, 2.4f, 246f, 1.6f},                                                                  // la colata, di lato
        {4.6f, 0.4f, 256f, 1.6f}, {5.4f, 0.9f, 260.4f, 1.55f}, {-4.6f, 0.4f, 263.5f, 1.6f}, {5.0f, 0.6f, 270f, 1.6f}, {4.6f, 0.3f, 274.4f, 1.55f},           // attorno alla cornice
        {5.6f, 4.6f, 296f, 1.7f}, {-5.8f, 5.4f, 299.6f, 1.7f},                                                                 // tra una corrente e l'altra
    };

    /** Il segreto: un masso dietro l'isola grande a sinistra dei ponti; ci si arriva tornando indietro, dal suo orlo in fondo. */
    private static final float[] SECRET = {-23.4f, -1.0f, 55.4f, 1.75f};

    private static final float[][] PERCHES = {{3.6f, 8f}, {3.6f, 10.6f}, {-3.9f, 21f}, {3.4f, 199f}, {4.0f, 203.5f}, {-3.8f, 356f}, {-4.1f, 364f}, {-3.7f, 368f}, {-3.7f, 370.6f}};

    static void finish(World3D w) {
        for (float z = 134f; z < 158f; z += 4f) { float y = 12.1f - 7f * (z - 131.3f) / 27.5f; gem(w, -2.3f, y + 1.0f, z); gem(w, 2.4f, y + 1.0f, z + 2f); }                       // lungo la funivia
        for (int i = 0; i < 6; i++) { float a = 3.5f - i * 0.5f; gem(w, 0f, 7.4f + 7.0f * (float) Math.sin(a) + 1.0f, 216.1f + 7.0f * (float) Math.cos(a)); }                         // sul giro della ruota
        gem(w, 0f, 10.2f, 239.8f); gem(w, 0f, 7.2f, 244.8f); gem(w, 0f, 4.2f, 249.8f);                                                                                           // i balzi della colata
        for (float[] d : w.drafts) for (int i = 0; i < 3; i++) gem(w, d[0] + 0.9f * (i - 1), 1.4f + 0.36f * d[3] * i, d[1]);
        for (int i = 0; i < 4; i++) { gem(w, -1.6f, 2f + 2.1f * i, 380.4f); }
        for (float z = 238f; z < 266f; z += 2.6f) { float y = w.topAt(-6.0f, z); if (y > 6f) gem(w, -6.0f, y + 0.7f, z); }
        gemsOnIsles(w, STEPS);
        perch(w, PERCHES);
        secret(w, SECRET);
    }
}
