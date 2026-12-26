package com.valeriodipaolo.platformgame.core;

/**
 * I livelli 2D d'inverno, primavera, fuoco e cielo rifatti da capo: ognuno ha un'idea sola, presentata piano e poi portata avanti fino al portone; casse da
 * attraversare rimbalzando, nemici che c'entrano con l'idea, un gettone nascosto davvero. Tutto si passa anche col solo salto singolo. Nel menu si sceglie
 * fra questi e i vecchi (Levels.choice).
 */
final class Levels2N {
    private Levels2N() {}
    static boolean has(int id) { return id == 5 || id == 17 || id == 27; }

    static Level build(int id) {
        switch (id) {
            case 5: return bowling();
            case 17: return snowmen();
            default: return thin();
        }
    }

    private static final int G = LevelsB.G;
    private static LevelsB start(int w, int id, int theme) { LevelsB b = new LevelsB(w, id, theme); b.lv.crated = true; b.lv.flagX = w - 9; return b; }
    private static Level end(LevelsB b, int flag) { b.lv.flagX = flag; b.lv.flagBaseY = G; return b.lv; }
    /** Pila da terra (o dalla riga y), dal basso in alto. */
    private static void pile(LevelsB b, int x, int y, String... rows) { for (int k = 0; k < rows.length; k++) for (int i = 0; i < rows[k].length(); i++) if (rows[k].charAt(i) != ' ') b.lv.set(x + i, y - 1 - k, rows[k].charAt(i)); }
    private static void hang(LevelsB b, int x, String s) { b.row(x, G, s); }
    /** Terreno rialzato di h righe. */
    private static void raise(LevelsB b, int x0, int x1, int h) { for (int x = x0; x <= x1; x++) for (int k = 1; k <= h; k++) b.lv.set(x, G - k, Level.GROUND); }

    // ================================================================== inverno

    /** Tundra boreale: i pinguini sono palle da bowling. Vedono il robot, si buttano sulla pancia e sfondano tutto, anche le rinforzate: basta saltarli al momento giusto. */
    private static Level bowling() {
        LevelsB b = start(344, 5, 2); Level lv = b.lv;
        b.g(0, 34); b.g(38, 72); b.g(77, 118); b.g(138, 178); b.g(183, 228); b.g(243, 288); b.g(292, 343);
        // il primo: da solo, sul piano
        b.sh(6, 9, 4); pile(b, 13, G, "???", " ? "); b.en(24, Enemy.PENGUIN, 19, 31); b.sh(19, 9, 5); b.arc(35, 3);
        // il primo muro da far cadere: tre file, il pinguino di qua
        b.sh(41, 9, 3); b.en(52, Enemy.PENGUIN, 47, 56); pile(b, 58, G, "??", "??", "??"); b.sh(62, 9, 4); b.row(63, 5, "???"); b.en(68, Enemy.ACORN, 65, 71); b.arc(73, 4);
        // colle, e la corsia col ferro in fondo
        b.hill(80, 90, 3); b.sh(82, 5, 6); b.en(85, Enemy.HOG, 83, 87); b.en(101, Enemy.PENGUIN, 95, 107); pile(b, 109, G, "R", "R", "R"); b.sh(95, 9, 3); b.sh(103, 9, 3); b.sh(112, 9, 5);
        // il primo vuoto largo
        hang(b, 120, "???"); hang(b, 126, "???"); b.plat(131, G, 2); hang(b, 135, "??"); b.crow(127, 6f, 121, 134);
        // due strade: sopra il ghiacciaio con le casse, sotto la corsia di due pinguini
        b.sh(141, 9, 3); b.plat(149, 6, 20); pile(b, 151, 6, "??"); pile(b, 156, 6, "???", " ? "); b.en(162, 5, Enemy.HOG, 160, 166); b.sh(163, 5, 4); b.en(153, 9, Enemy.PENGUIN, 149, 157); b.en(163, 9, Enemy.PENGUIN, 159, 168); b.sh(149, 9, 7); b.sh(160, 9, 7);
        pile(b, 171, G, "??", "??"); b.sh(175, 9, 3); b.arc(179, 4);
        // il tunnel: in fondo, al buio, una rinforzata sola. La apre chi ci fa scivolare dentro il pinguino
        b.up(185, 5); b.plat(190, 5, 15); b.col(190, 3); b.row(191, 9, "R"); lv.coinCrate = new int[] {191, 9}; b.en(198, 9, Enemy.PENGUIN, 194, 203); b.sh(194, 9, 8); b.en(197, 4, Enemy.ACORN, 193, 203); b.sh(192, 4, 3); b.sh(200, 4, 3); b.down(207, 3);
        pile(b, 213, G, "??", "??", "??", "??"); b.en(220, Enemy.PENGUIN, 217, 226); b.sh(217, 9, 8);
        hang(b, 230, "???"); hang(b, 235, "???"); hang(b, 240, "??");
        // lo strike: la piramide grande e il pinguino con tutta la rincorsa
        b.sh(246, 9, 3); b.en(255, Enemy.PENGUIN, 249, 261); pile(b, 264, G, "???????", " ????? ", "  ???  "); b.row(251, 5, "???"); b.sh(273, 9, 4); b.en(278, Enemy.ACORN, 274, 284); b.crow(277, 5f, 271, 286); b.arc(289, 3);
        // l'ultima corsia
        b.sh(295, 9, 3); b.col(300, 1); b.en(306, Enemy.PENGUIN, 302, 312); pile(b, 315, G, "?R", "??", "??"); b.en(322, Enemy.PENGUIN, 319, 327); b.sh(302, 9, 4); b.sh(319, 9, 5); b.row(309, 5, "????"); b.sh(329, 9, 3);
        return end(b, 335);
    }

    /** Neve e pupazzi: le casse fanno da scudo, ma ogni palla di neve ne porta via una. Si avanza da un riparo all'altro. */
    private static Level snowmen() {
        LevelsB b = start(396, 17, 2); Level lv = b.lv;
        b.g(0, 38); b.g(42, 86); b.g(103, 150); b.g(154, 236); b.g(241, 284); b.g(304, 346); b.g(351, 395);
        // un pupazzo e un riparo: la palla si rompe sulle casse, e le casse pure
        b.sh(5, 9, 4); pile(b, 15, G, "??", "??"); b.sh(12, 9, 2); b.en(27, Enemy.SNOWMAN); b.sh(20, 9, 5); b.en(34, Enemy.PENGUIN, 30, 37); b.arc(39, 3);
        // tre ripari, due pupazzi, il secondo in alto
        pile(b, 46, G, "??", "??"); pile(b, 53, G, "??", "??"); b.sh(49, 9, 3); b.en(59, Enemy.SNOWMAN); pile(b, 64, G, "??", "??", "??"); b.up(70, 3); b.plat(73, 7, 5); b.en(75, 6, Enemy.SNOWMAN, 0, 0); b.down(78, 3); b.sh(67, 9, 2); b.sh(82, 9, 4);
        // sul vuoto col pupazzo di là: le casse sospese le mangia lui
        hang(b, 88, "???"); hang(b, 93, "RR"); hang(b, 98, "???"); b.en(108, Enemy.SNOWMAN); b.sh(104, 9, 3);
        // il ghiacciaio basso: sotto si passa al riparo, sopra ci sono le gemme e la linea di tiro
        b.plat(114, 6, 15); pile(b, 117, 6, "??"); pile(b, 123, 6, "??"); b.sh(115, 9, 13); b.en(121, Enemy.HOG, 115, 127); b.sh(119, 5, 3); b.sh(125, 5, 3); b.en(133, Enemy.SNOWMAN); b.en(140, Enemy.ACORN, 136, 148); pile(b, 137, G, "???", " ? "); b.sh(142, 9, 6); b.arc(151, 3);
        // giù nel pozzo ghiacciato
        b.sh(157, 9, 3); b.row(160, 5, "???"); b.en(163, Enemy.PENGUIN, 158, 170); Sections2D.well(lv, 176); nook(lv); b.sh(208, 9, 4); b.en(213, Enemy.SNOWMAN); pile(b, 206, G, "??", "??");
        // la torretta: due pupazzi a quote diverse, e il masso di neve dove nessuno guarda
        pile(b, 220, G, "??", "??", "??"); b.col(227, 4); b.en(227, 5, Enemy.SNOWMAN, 0, 0); b.sh(223, 9, 3); b.sh(230, 9, 5); b.arc(237, 4);
        b.hill(244, 256, 4); b.sh(247, 4, 6); b.en(250, Enemy.SNOWMAN); pile(b, 259, G, "??", "??"); b.en(266, Enemy.PENGUIN, 262, 271); pile(b, 273, G, "??", "??"); b.en(280, Enemy.SNOWMAN); b.sh(262, 9, 8); b.sh(276, 9, 3); b.crow(268, 5f, 260, 274);
        hang(b, 286, "???"); hang(b, 291, "???"); hang(b, 296, "RR"); hang(b, 301, "??");
        // la fila: tre ripari sospesi sopra la neve, e sotto i pinguini
        b.row(308, 6, "???"); b.row(315, 6, "???"); b.row(322, 6, "???"); b.en(313, Enemy.PENGUIN, 307, 319); b.en(328, Enemy.SNOWMAN); b.sh(307, 9, 6); b.sh(316, 9, 8); pile(b, 333, G, "??", "??"); b.en(340, Enemy.ACORN, 336, 345); b.sh(336, 9, 6); b.arc(347, 4);
        // l'ultima postazione
        pile(b, 355, G, "??", "??"); b.sh(358, 9, 3); pile(b, 363, G, "??", "??", "??"); b.up(369, 2); b.plat(371, 8, 4); b.en(373, 7, Enemy.SNOWMAN, 0, 0); b.down(375, 2); b.sh(366, 9, 2); b.sh(379, 9, 4);
        return end(b, 387);
    }

    /** Ghiaccio fragile: dove il ghiaccio è sottile non ci si può fermare. Lastre che cedono, casse da cui rimbalzare, isole dove tirare il fiato. */
    private static Level thin() {
        LevelsB b = start(372, 27, 2); Level lv = b.lv;
        b.g(0, 30); b.g(43, 70); b.g(91, 122); b.g(139, 172); b.g(196, 230); b.g(249, 278); b.g(310, 371);
        // la prima lastra: larga, corta
        b.sh(5, 9, 4); pile(b, 12, G, "???", " ? "); b.en(22, Enemy.ACORN, 18, 28); b.sh(18, 9, 6); b.cr(32, G, 4); b.gem(33, 8); b.cr(38, G, 4); b.gem(39, 8);
        // lastre e casse, a turno
        b.sh(46, 9, 3); b.en(54, Enemy.PENGUIN, 49, 60); b.row(56, 5, "???"); b.sh(62, 9, 5); b.cr(72, G, 3); hang(b, 77, "???"); b.cr(82, G, 3); hang(b, 87, "??");
        // la scala di ghiaccio sopra il prato: chi cade riprova
        b.sh(93, 9, 3); b.cr(98, 7, 3); b.cr(103, 5, 3); b.row(108, 4, "???"); b.cr(113, 5, 3); b.gem(99, 6); b.gem(104, 4); b.gem(114, 4); b.en(106, Enemy.HOG, 101, 112); b.sh(100, 9, 12); b.en(118, Enemy.PENGUIN, 114, 121);
        // il tetto che crolla: una passerella lunga
        b.cr(124, G, 6); b.cr(132, G, 5); b.gem(126, 8); b.gem(128, 8); b.gem(133, 8); b.gem(135, 8); b.crow(131, 6f, 125, 137);
        b.sh(142, 9, 4); pile(b, 149, G, "??", "??", "??"); b.en(156, Enemy.SNOWMAN); b.sh(152, 9, 3); b.row(160, 6, "????"); b.en(165, Enemy.ACORN, 160, 170); b.sh(160, 9, 8);
        // due piani: sopra lastre, sotto casse. Chi sfonda di sopra atterra di sotto
        hang(b, 174, "???"); hang(b, 180, "???"); b.plat(185, G, 2); hang(b, 189, "???"); hang(b, 194, "?"); b.cr(176, 6, 3); b.cr(181, 5, 3); b.cr(186, 5, 3); b.cr(191, 6, 3); b.gem(177, 5); b.gem(182, 4); b.gem(187, 4); b.gem(192, 5);
        b.sh(199, 9, 3); b.hill(204, 216, 3); b.sh(206, 5, 7); b.en(210, Enemy.PENGUIN, 208, 212); b.row(219, 6, "???"); b.en(224, Enemy.HOG, 219, 228); b.sh(219, 9, 9);
        b.cr(232, G, 4); b.cr(238, G, 4); b.cr(244, G, 4); b.gem(233, 8); b.gem(239, 8); b.gem(245, 8);
        b.sh(252, 9, 3); b.en(260, Enemy.PENGUIN, 255, 266); pile(b, 268, G, "??", "??"); b.row(262, 5, "???"); b.sh(271, 9, 6); b.en(275, Enemy.ACORN, 271, 277);
        // il lago: trentuno colonne senza terra, lastre, casse e una rinforzata a metà
        b.cr(280, G, 4); hang(b, 286, "???"); b.cr(291, G, 3); hang(b, 295, "RRR"); b.cr(300, G, 4); hang(b, 306, "???"); b.gem(281, 8); b.gem(292, 8); b.gem(301, 8); b.crow(296, 5.5f, 288, 304);
        b.sh(313, 9, 4); b.en(321, Enemy.SNOWMAN); pile(b, 317, G, "??", "??"); b.cr(326, 7, 3); b.cr(331, 5, 3); b.row(336, 4, "????"); b.gem(327, 6); b.gem(332, 4); b.en(333, 9, Enemy.PENGUIN, 327, 341); b.sh(326, 9, 12); b.sh(346, 9, 5); pile(b, 353, G, "???", " ? ");
        cellar(lv, 252);
        return end(b, 363);
    }

    /** In fondo al pozzo, a destra, la parete è finta: dietro c'è il gettone. */
    private static void nook(Level lv) {
        int a = lv.underX1, f = lv.surfaceH + 10;
        for (int x = a + 1; x <= a + 5; x++) for (int y = lv.surfaceH; y < lv.h; y++) lv.set(x, y, x < a + 5 && y >= f - 2 && y < f ? Level.FAKE : Level.ROCK);
        lv.underX1 = a + 5; lv.coin = new float[] {a + 3, f - 1};
    }

    /** Un pezzo di prato di ghiaccio sottile: di corsa ci si passa e non succede niente. Chi si ferma cade in una grotta, e là sotto c'è il gettone; si risale di mensola in mensola. */
    private static void cellar(Level lv, int x0) {
        lv.growDown(12); int s = lv.surfaceH, f = s + 10; lv.underX0 = x0 - 6; lv.underX1 = x0 + 12;
        for (int x = lv.underX0; x <= lv.underX1; x++) for (int y = s; y < lv.h; y++) lv.set(x, y, y < f && y > s + 1 && x > lv.underX0 && x < lv.underX1 ? Level.EMPTY : Level.ROCK);
        for (int x = x0; x < x0 + 4; x++) { lv.set(x, G, Level.CRUMBLE); for (int y = G + 1; y < s + 2; y++) lv.set(x, y, Level.EMPTY); }
        for (int i = 0; i < 3; i++) { lv.set(x0 + 6 + i, f - 3, Level.STONE); lv.set(x0 + 1 + i, f - 6, Level.STONE); if (i < 2) lv.set(x0 - 3 + i, f - 8, Level.STONE); }
        lv.coin = new float[] {x0 + 10, f - 1}; for (int i = 0; i < 4; i++) lv.shards.add(new float[] {x0 - 4 + 2 * i, f - 1}); lv.shards.add(new float[] {x0 + 7, f - 4}); lv.shards.add(new float[] {x0 + 2, f - 7});
        lv.sections.add(new int[] {lv.underX0, lv.underX1, Level.SEC_FIXED, Level.D_CAVE});
    }
}
