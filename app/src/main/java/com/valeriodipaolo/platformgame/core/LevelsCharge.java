package com.valeriodipaolo.platformgame.core;

/**
 * Il capitolo della batteria, i due livelli 2D: "Scarico" (65), pensato da cima a fondo per il solo salto singolo, e "La sorgente" (67), dove l'acqua profonda
 * ridà la carica e il resto del livello si fa di nuovo a piena potenza. I tre livelli 3D sono in core3d.LevelCharge.
 */
final class LevelsCharge {
    private LevelsCharge() {}
    static boolean has(int id) { return id == 65 || id == 67; }

    static Level build(int id) { return id == 65 ? drained() : spring(); }

    private static final int G = LevelsB.G;

    /** Col salto singolo si sale di quattro righe scarse e si passano quattro colonne di vuoto. Sopra non ci si arriva a forza: ci si rimbalza. */
    private static Level drained() {
        LevelsB b = new LevelsB(352, 65, 1); Level lv = b.lv; lv.startCharge = 0f; lv.crated = true;
        b.g(0, 36); b.g(40, 70); b.g(75, 112); b.g(136, 178); b.g(183, 222); b.g(243, 268); b.g(273, 296); b.g(301, 351);
        // per prenderci la mano: gradini, un topo, un mucchio di casse
        b.sh(5, 9, 4); b.row(12, 9, "???"); b.gem(13, 6); b.en(20, Enemy.BEETLE, 17, 25); b.col(28, 2); b.col(29, 2); b.col(32, 3); b.sh(28, 7, 2); b.gem(32, 6);
        b.arc(37, 3); b.en(46, Enemy.ACORN, 43, 51); b.hill(54, 63, 3); b.sh(56, 6, 5); b.en(67, Enemy.HOG, 65, 69); b.arc(71, 4);
        // la rupe: quattro righe e mezza, ma coi ripiani
        b.en(79, Enemy.SNAIL, 77, 83); b.sh(77, 9, 4); b.col(86, 2); b.col(87, 2); for (int x = 90; x <= 92; x++) b.col(x, 4); for (int x = 93; x <= 101; x++) b.col(x, 6);
        b.sh(86, 7, 2); b.sh(90, 5, 3); b.sh(94, 3, 7); b.en(97, Enemy.BEETLE, 94, 101); b.col(104, 3); b.col(105, 3); b.gem(104, 6); b.gem(105, 6);
        // il guado di ferro: le rinforzate non si rompono, quindi reggono. Sopra, un gufo
        for (int i = 0; i < 4; i++) { b.row(114 + 5 * i + (i > 1 ? 1 : 0), i % 2 == 0 ? 10 : 9, "RRR"); b.gem(115 + 5 * i + (i > 1 ? 1 : 0), i % 2 == 0 ? 8 : 7); }
        b.owl(124, 2.5f, 118, 131);
        // la via alta si prende solo rimbalzando in testa a qualcuno
        b.en(143, Enemy.BEETLE, 139, 147); b.en(147, Enemy.BEETLE, 142, 150); b.plat(152, 5, 11); b.sh(153, 4, 3); b.row(158, 4, "???"); lv.coinCrate = new int[] {160, 4};
        b.en(158, 9, Enemy.HOG, 154, 164); b.sh(153, 9, 8); b.en(170, Enemy.ACORN, 167, 175); b.sh(168, 9, 5); b.arc(179, 4);
        // sotto le tettoie: le castagne cadono, si passa a scatti
        b.plat(188, 5, 12); b.chest(191, 6); b.chest(195, 6); b.chest(198, 6); b.sh(189, 9, 10); b.col(204, 2); b.gem(204, 7); b.en(211, Enemy.SNAIL, 207, 217); b.row(209, 6, "???"); b.sh(208, 9, 4);
        // le molle di legno: ogni cassa si rompe e lancia più in alto di quanto lui sappia saltare
        for (int i = 0; i < 4; i++) { b.row(224 + 5 * i - (i == 3 ? 1 : 0), i == 1 ? 9 : i == 2 ? 7 : 9, i == 2 ? "???" : "???"); }
        b.sh(245, 9, 4); b.en(250, Enemy.HOG, 247, 254); b.col(257, 3); b.col(258, 3); b.gem(257, 6); b.gem(258, 6); b.en(264, Enemy.BEETLE, 260, 267); b.arc(269, 4);
        b.row(277, 9, "???"); b.row(278, 8, "?"); b.en(284, Enemy.HOG, 281, 287); b.en(291, Enemy.ACORN, 288, 295); b.sh(281, 9, 6); b.crow(286, 5f, 280, 293); b.arc(297, 4);
        // l'ultima salita e il prato del portone
        b.sh(303, 9, 3); b.col(308, 2); b.col(309, 2); for (int x = 312; x <= 317; x++) b.col(x, 4); b.sh(312, 5, 6); b.col(320, 2); b.col(321, 2); b.sh(320, 7, 2);
        b.row(326, 9, "????"); b.row(327, 8, "??"); b.sh(333, 9, 5); b.en(335, Enemy.BEETLE, 332, 339);
        lv.flagX = 343; lv.flagBaseY = G;
        return lv;
    }

    /** Il lago comincia alla colonna LAKE. */
    private static final int LAKE = 62;

    private static Level spring() {
        LevelsB b = new LevelsB(330, 67, 1); Level lv = b.lv; lv.startCharge = 0f; lv.crated = true;
        final int L = 46, X = LAKE, X1 = X + L - 1;
        b.g(0, 26); b.g(30, X1 + 24); b.g(X1 + 33, X1 + 66); b.g(X1 + 90, X1 + 128); b.g(X1 + 137, 329);
        // all'inizio come prima: poca roba, e il salto basta appena
        b.sh(5, 9, 4); b.en(16, Enemy.BEETLE, 14, 19); b.col(21, 3); b.gem(21, 6); b.arc(27, 3); b.sh(33, 9, 3); b.en(40, Enemy.HOG, 37, 43); b.hill(46, 55, 3); b.sh(48, 6, 5);
        lake(lv, X, L);
        // di qua si vede cosa vuol dire la carica: muro alto, vuoto largo, ferro da spaccare
        int x = X1 + 4; b.sh(x, 9, 4); for (int q = x + 7; q <= x + 13; q++) b.col(q, 6); b.sh(x + 8, 3, 5); b.en(x + 11, Enemy.BEETLE, x + 8, x + 13);
        for (int i = 0; i < 8; i++) { float u = (i + 0.5f) / 8f; b.gem(X1 + 25 + i, 6.2f - 1.8f * 4f * u * (1f - u)); }
        x = X1 + 36; b.plat(x + 4, 5, 9); for (int y = 6; y <= 9; y++) for (int q = 0; q < 2; q++) lv.set(x + 7 + 3 * q, y, Level.STEEL); b.sh(x, 9, 3); b.sh(x + 5, 4, 7); b.en(x + 18, Enemy.HOG, x + 15, x + 20); b.en(x + 23, Enemy.HOG, x + 21, x + 28); b.sh(x + 16, 9, 10);
        // il festival: casse sospese da prendere rimbalzando e girando
        x = X1 + 67; String[] t = {"????", "???", "????", "???"}; int[] r = {9, 7, 5, 8};
        for (int i = 0; i < 4; i++) { b.row(x + 1 + 6 * i - (i > 1 ? 1 : 0), r[i], t[i]); b.row(x + 1 + 6 * i - (i > 1 ? 1 : 0), r[i] + 1, t[i]); }
        x = X1 + 92; b.en(x + 3, Enemy.SNAIL, x, x + 8); b.sh(x, 9, 6); b.row(x + 11, 9, "??????"); b.row(x + 12, 8, "????"); b.row(x + 13, 7, "??"); b.crow(x + 14, 4.5f, x + 8, x + 22);
        b.plat(x + 23, 3, 7); b.sh(x + 24, 2, 5); b.row(x + 24, 9, "RR"); b.row(x + 24, 8, "RR"); b.row(x + 24, 7, "RR"); b.en(x + 31, Enemy.ACORN, x + 28, x + 35);
        for (int i = 0; i < 8; i++) { float u = (i + 0.5f) / 8f; b.gem(X1 + 129 + i, 6.2f - 1.8f * 4f * u * (1f - u)); }
        x = X1 + 140; b.sh(x, 9, 3); b.hill(x + 6, x + 17, 4); b.sh(x + 9, 5, 6); b.en(x + 24, Enemy.BEETLE, x + 20, x + 28); b.row(x + 32, 9, "?????"); b.row(x + 32, 8, "?????"); b.row(x + 33, 7, "???"); b.sh(x + 40, 9, 5);
        lv.flagX = x + 52; lv.flagBaseY = G;
        return lv;
    }

    /**
     * Il lago: profondo undici righe, con scogli e cinque bolle di carica da raggiungere nuotando. In fondo a sinistra, sotto la riva da cui si è scesi, un
     * cunicolo torna indietro fino a una sacca d'aria: lì c'è il gettone.
     */
    private static void lake(Level lv, int x0, int L) {
        int x1 = x0 + L - 1; lv.growDown(12);
        int s = lv.surfaceH, bottom = lv.h - 1, a = x0 - 18;
        lv.underX0 = a; lv.underX1 = x1; lv.underOpen = true;
        for (int x = a; x <= x1; x++) for (int y = x < x0 ? s : G; y < lv.h; y++) lv.set(x, y, Level.ROCK);
        for (int x = x0; x <= x1; x++) for (int y = G; y < s; y++) lv.set(x, y, Level.GROUND);
        for (int c = 3; c <= L - 4; c++) for (int y = G; y < bottom; y++) lv.set(x0 + c, y, Level.WATER);
        rock(lv, x0 + 9, bottom - 5, 3, 5); rock(lv, x0 + 17, G, 3, 6); rock(lv, x0 + 25, bottom - 7, 3, 7); rock(lv, x0 + 33, G + 3, 6, 2); rock(lv, x0 + 36, bottom - 3, 2, 3);
        lv.set(x0 + 33, G + 3, Level.ROCK);
        // il cunicolo: basso, allagato, poi la sacca d'aria
        for (int x = x0 - 8; x < x0 + 3; x++) for (int y = bottom - 2; y < bottom; y++) lv.set(x, y, Level.WATER);
        for (int x = x0 - 15; x < x0 - 8; x++) for (int y = bottom - 5; y < bottom; y++) lv.set(x, y, y < bottom - 2 ? Level.EMPTY : Level.WATER);
        for (int x = x0 - 15; x <= x0 - 13; x++) lv.set(x, bottom - 2, Level.ROCK);
        for (int x = x0 - 15; x <= x0 - 13; x++) lv.set(x, bottom - 1, Level.ROCK);
        lv.coin = new float[] {x0 - 14.5f, bottom - 3.1f};
        float[][] e = {{6.5f, bottom - 1.6f}, {14f, G + 3f}, {21.5f, bottom - 2f}, {30f, G + 2.5f}, {39.5f, bottom - 1.6f}};
        for (float[] q : e) lv.sparks.add(new float[] {x0 + q[0], q[1]});
        float[][] g = {{4f, G + 2f}, {8f, G + 4f}, {13f, bottom - 1.5f}, {18f, G + 7.5f}, {24f, G + 2f}, {28.5f, bottom - 4f}, {33f, bottom - 1.5f}, {35f, G + 6f}, {41f, G + 5f}, {41f, G + 2f}};
        for (float[] q : g) lv.shards.add(new float[] {x0 + q[0], q[1]});
        lv.shards.add(new float[] {x0 - 4f, bottom - 1.6f});
        lv.darkRects.add(new int[] {x0 + 3, s, x1 - 3, lv.h - 1}); lv.darkRects.add(new int[] {x0 - 15, bottom - 5, x0 + 2, lv.h - 1});
        lv.sections.add(new int[] {a, x1, Level.SEC_FOLLOW, Level.D_POND});
    }
    private static void rock(Level lv, int x, int y, int w, int h) { for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) lv.set(x + i, y + j, Level.ROCK); }
}
