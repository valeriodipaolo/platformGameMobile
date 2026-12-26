package com.valeriodipaolo.platformgame.core;

/**
 * I livelli 2D d'inverno, primavera, fuoco e cielo rifatti da capo: ognuno ha un'idea sola, presentata piano e poi portata avanti fino al portone; casse da
 * attraversare rimbalzando, nemici che c'entrano con l'idea, un gettone nascosto davvero. Tutto si passa anche col solo salto singolo. Nel menu si sceglie
 * fra questi e i vecchi (Levels.choice).
 */
final class Levels2N {
    private Levels2N() {}
    static boolean has(int id) { return id == 5 || id == 17 || id == 27 || id == 9 || id == 25 || id == 21 || id == 7 || id == 19 || id == 11 || id == 23 || id == 33; }

    static Level build(int id) {
        switch (id) {
            case 5: return bowling();
            case 17: return snowmen();
            case 27: return thin();
            case 9: return thaw();
            case 25: return flowers();
            case 21: return frogs();
            case 7: return shelter();
            case 19: return embers();
            case 11: return layers();
            case 23: return stars();
            default: return stairway();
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

    // ================================================================== primavera

    /** Una distesa di rovi: ci si passa sopra. */
    private static void briar(LevelsB b, int x0, int x1) { for (int x = x0; x <= x1; x++) if (!Level.crate(b.lv.get(x, G - 1))) b.thorn(x); }

    /** Primavera: si passa sopra. Prima i rovi, poi il lago del disgelo: di cassa in cassa finché ce n'è, e chi cade nuota e prende le gemme di sotto. */
    private static Level thaw() {
        LevelsB b = start(372, 9, 4); Level lv = b.lv;
        b.g(0, 48); b.g(52, 104); b.g(109, 246); b.g(265, 306); b.g(311, 371);
        // i primi rovi: pochi, e due file di casse per passarci sopra
        b.sh(5, 9, 4); pile(b, 12, G, "???", " ? "); b.en(22, Enemy.BEETLE, 18, 29); b.sh(18, 9, 5); b.row(34, 8, "???"); b.row(39, 8, "???"); briar(b, 33, 42); b.sh(45, 9, 2); b.arc(49, 3);
        // tre pile in mezzo ai rovi: si smontano rimbalzando, e una arriva fino in fondo a qualcosa
        b.sh(55, 9, 3); b.en(60, Enemy.ACORN, 55, 64); for (int i = 0; i < 3; i++) pile(b, 69 + 6 * i, G, "??", "??", "??"); briar(b, 67, 84); lv.coinCrate = new int[] {82, 9}; b.crow(76, 3f, 68, 84);
        b.sh(88, 9, 4); b.hill(93, 101, 3); b.sh(95, 5, 5); b.arc(105, 4);
        // il filare: casse a due altezze sopra i rovi, con l'ape in mezzo
        b.sh(112, 9, 3); b.row(119, 7, "???"); b.row(124, 5, "???"); b.row(129, 7, "???"); briar(b, 118, 132); b.crow(126, 8f, 119, 132); b.en(139, Enemy.HOG, 135, 146); b.row(138, 5, "???"); b.sh(135, 9, 7);
        // il lago: sopra casse e due scogli, sotto l'acqua
        Sections2D.lake(lv, 158, 64); for (int c = 12; c <= 30; c++) if (c <= 15 || c >= 26) for (int y = G; y < lv.surfaceH; y++) lv.set(158 + c, y, Level.GROUND);      // gli scogli, sopra il pelo dell'acqua, sono prato
        hang(b, 163, "???"); hang(b, 167, "??"); b.sh(171, 9, 2); hang(b, 175, "???"); hang(b, 180, "???"); b.en(186, Enemy.ACORN, 184, 188); hang(b, 191, "???"); hang(b, 196, "???"); b.plat(201, G, 4); hang(b, 207, "???"); hang(b, 212, "???"); b.crow(178, 5.5f, 172, 184); b.crow(200, 5.5f, 193, 210);
        b.sh(224, 9, 3); b.en(231, Enemy.BEETLE, 227, 238); pile(b, 234, G, "???", "???"); b.sh(240, 9, 3);
        // il fiume e il fiore: si vola, ma c'è anche un sasso a metà
        b.pad(246); hang(b, 249, "???"); b.plat(254, G, 3); hang(b, 259, "???"); b.sh(254, 9, 3);
        b.sh(268, 9, 3); b.row(274, 7, "??"); b.row(278, 5, "???"); b.row(283, 5, "???"); b.row(288, 7, "??"); briar(b, 273, 290); b.en(281, 4, Enemy.BEETLE, 0, 0); b.en(298, Enemy.HOG, 294, 303); b.sh(293, 9, 6); b.arc(307, 4);
        // l'ultima distesa, lunga, con le pile e le file insieme
        b.sh(314, 9, 3); pile(b, 320, G, "??", "??"); b.row(325, 7, "???"); b.row(330, 5, "????"); b.row(336, 7, "???"); pile(b, 342, G, "??", "??"); briar(b, 319, 344); b.crow(332, 2.5f, 322, 343); b.sh(348, 9, 5); b.en(354, Enemy.ACORN, 350, 360);
        return end(b, 363);
    }

    /** Un isolotto di fiori a molla sul vuoto. */
    private static void bloom(LevelsB b, int x0, int x1) { for (int x = x0; x <= x1; x++) { b.lv.set(x, G, Level.SPRING); for (int y = G + 1; y < b.lv.h; y++) b.lv.set(x, y, Level.STONE); } }

    /** Valle delle molle: di fiore in fiore. Il fiore lancia, le casse in mezzo al volo tengono su, e si riparte dal fiore dopo. */
    private static Level flowers() {
        LevelsB b = start(388, 25, 4); Level lv = b.lv;
        b.g(0, 36); b.g(47, 84); b.g(101, 146); b.g(187, 232); b.g(255, 300); b.g(334, 387);
        // il primo volo, da solo
        b.sh(5, 9, 4); pile(b, 12, G, "??", "??"); b.pad(20); b.plat(27, 3, 6); b.sh(28, 2, 4); b.en(30, 2, Enemy.BEETLE, 27, 32); b.sh(23, 9, 6); b.pad(36); b.flight(36);
        // il volo lungo: sedici colonne, a metà le casse
        b.sh(50, 9, 3); b.en(56, Enemy.ACORN, 52, 62); b.hill(64, 74, 3); b.sh(66, 5, 6); b.en(69, Enemy.HOG, 67, 72); b.pad(84); hang(b, 91, "?????"); b.gem(88, 3); b.gem(90, 4); b.crow(98, 5f, 94, 101);
        // il balcone delle casse: ci porta il fiore
        b.sh(104, 9, 3); b.pad(109); b.plat(115, 4, 12); pile(b, 117, 4, "??"); pile(b, 122, 4, "???"); b.en(120, 3, Enemy.HOG, 119, 121); b.sh(113, 9, 9); b.en(118, 9, Enemy.BEETLE, 113, 126); pile(b, 131, G, "??", "??", "??"); b.sh(136, 9, 5); b.en(140, Enemy.ACORN, 135, 145);
        // la catena: tre fiori in fila, e casse sospese per chi sbaglia il passo
        b.pad(146); bloom(b, 156, 158); bloom(b, 168, 170); b.gem(150, 3); b.gem(152, 2); b.gem(162, 3); b.gem(164, 2); b.gem(174, 3); b.gem(176, 2); hang(b, 151, "??"); hang(b, 162, "???"); hang(b, 174, "???"); hang(b, 180, "???");
        // qui sotto una pila c'è un fiore: chi la smonta tutta vola dove nessuno arriva
        b.sh(190, 9, 3); b.en(196, Enemy.BEETLE, 191, 200); pile(b, 203, G, "???", "???", "???"); lv.set(204, G, Level.SPRING); b.row(211, 1, "???"); b.plat(214, 1, 2); lv.set(213, 1, Level.BONUS); lv.coinCrate = new int[] {213, 1};
        b.sh(208, 9, 6); b.en(217, Enemy.HOG, 210, 222); b.row(222, 5, "???"); b.sh(225, 9, 3);
        // il volo con le api, poi giù nel fiore di là
        b.pad(232); hang(b, 239, "????"); bloom(b, 246, 247); b.crow(236, 4f, 233, 243); b.gem(237, 2); b.gem(250, 3); b.gem(252, 3);
        b.sh(258, 9, 3); b.plat(265, 6, 11); pile(b, 269, 6, "???", " ? "); b.en(272, 9, Enemy.BEETLE, 268, 274); b.sh(268, 9, 6); b.pad(282); b.row(289, 3, "????"); b.sh(286, 9, 6); b.en(291, Enemy.ACORN, 286, 297);
        // l'esame: quattro lanci, casse e api
        b.pad(300); hang(b, 307, "???"); bloom(b, 312, 313); hang(b, 319, "???"); bloom(b, 324, 325); hang(b, 330, "??"); b.crow(310, 3.5f, 304, 316); b.crow(322, 5.5f, 316, 328); b.gem(305, 2); b.gem(316, 3); b.gem(328, 3);
        b.sh(337, 9, 4); b.en(345, Enemy.HOG, 341, 350); pile(b, 353, G, "??", "???", "??"); b.pad(359); b.row(366, 3, "???"); b.sh(363, 9, 6);
        return end(b, 379);
    }

    /** Rane e fiori: le rane saltano sulle casse come il robot, e le sfondano. Il ponte dura finché loro non ci arrivano. Il gettone sta dove nessuno guarda: alle spalle della partenza. */
    private static Level frogs() {
        LevelsB b = start(396, 21, 4); Level lv = b.lv;
        b.g(0, 9); b.g(14, 66); b.g(81, 122); b.g(127, 240); b.g(258, 300); b.g(320, 395); lv.startX = 28;
        pile(b, 3, G, "???", " ? "); lv.coinCrate = new int[] {4, 9};
        // la rana e la sua cassa: la si vede fare
        b.sh(32, 9, 4); b.row(40, 9, "????"); b.en(45, Enemy.FROG); b.sh(47, 9, 4); b.en(55, Enemy.PLANT); b.row(53, 5, "???"); b.sh(59, 9, 3);
        // il primo ponte: la rana aspetta di là
        hang(b, 68, "????"); hang(b, 74, "?????"); b.en(83, Enemy.FROG); b.sh(85, 9, 3);
        b.en(92, Enemy.PLANT); pile(b, 95, G, "??", "??"); b.en(100, Enemy.PLANT); b.row(94, 4, "????"); b.sh(103, 9, 3); b.en(110, Enemy.FROG); b.row(106, 6, "???"); b.row(112, 6, "???"); b.sh(115, 9, 4); b.arc(123, 4);
        // il giardino a due piani: sopra la passerella con le rane, sotto le piante
        b.sh(130, 9, 3); b.plat(136, 6, 26); pile(b, 141, 6, "??"); b.en(146, 5, Enemy.FROG, 0, 0); pile(b, 150, 6, "???", " ? "); b.en(156, 5, Enemy.FROG, 0, 0); b.en(143, 9, Enemy.PLANT, 0, 0); b.en(154, 9, Enemy.PLANT, 0, 0); b.sh(137, 9, 4); b.sh(146, 9, 6); b.sh(157, 9, 4);
        b.sh(165, 9, 3); b.en(171, Enemy.PLANT); b.thorn(174); b.en(177, Enemy.PLANT); b.row(170, 5, "???"); b.row(175, 5, "???");
        // lo stagno: sopra isolotti e casse con le rane, sotto l'acqua
        Sections2D.pond(lv, 188); lv.shards.removeIf(q -> q[0] == 207f && q[1] > G); for (int x = 207; x <= 208; x++) for (int y = lv.surfaceH + 2; y < lv.h; y++) if (lv.get(x, y) == Level.WATER && lv.get(x, y - 1) == Level.ROCK) lv.set(x, y, Level.ROCK); b.row(195, 6, "???"); b.row(205, 6, "???"); b.row(213, 6, "???"); b.en(204, 9, Enemy.FROG, 0, 0); b.en(214, 9, Enemy.FROG, 0, 0); b.crow(207, 3f, 196, 220);
        b.sh(229, 9, 3); b.en(236, Enemy.PLANT);
        // il ponte lungo, due rane e un sasso per riprendere fiato
        hang(b, 242, "?????"); b.plat(249, G, 2); hang(b, 253, "????"); b.en(260, Enemy.FROG); b.crow(250, 5f, 243, 257);
        b.sh(263, 9, 3); b.hill(269, 281, 4); b.en(275, Enemy.PLANT); b.sh(271, 5, 2); b.sh(278, 5, 2); pile(b, 285, G, "???", "???"); b.en(292, Enemy.FROG); b.sh(289, 9, 6);
        // l'esame: tre pezzi di ponte e una rana per parte
        hang(b, 302, "????"); b.plat(308, G, 3); b.en(309, 9, Enemy.FROG, 0, 0); hang(b, 313, "?????"); b.en(322, Enemy.FROG); b.sh(325, 9, 3);
        b.en(333, Enemy.PLANT); b.row(331, 5, "???"); b.thorn(336); b.en(339, Enemy.PLANT); b.row(337, 5, "???"); b.sh(342, 9, 4); b.plat(350, 6, 11); pile(b, 354, 6, "???"); b.en(355, 9, Enemy.FROG, 0, 0); b.sh(353, 9, 5); b.en(370, Enemy.FROG); pile(b, 374, G, "??", "??"); b.sh(364, 9, 4); b.sh(378, 9, 4);
        return end(b, 387);
    }

    // ================================================================== fuoco

    /** Una galleria sotto il prato, da x0 a x1: pavimento piano, soffitto a quote diverse; si esce a destra per una rampa. Le bocche le apre chi la usa. */
    private static int gallery(Level lv, int x0, int x1) {
        lv.growDown(12); int s = lv.surfaceH, f = s + 10; lv.underX0 = x0; lv.underX1 = x1; lv.underOpen = true;
        for (int x = x0; x <= x1; x++) {
            int c = x1 - x, roof = s + 1 + ((x - x0) / 13 * 7 + 3) % 3;
            for (int y = s; y < lv.h; y++) lv.set(x, y, y >= f || y < roof || x < x0 + 2 ? Level.ROCK : Level.EMPTY);
            if (c <= 11) for (int y = G; y < lv.h; y++) lv.set(x, y, y < G + c ? Level.EMPTY : Level.GROUND);
            if (c <= 11 && c > 0) lv.set(x, G + c, Level.SLOPE_UP);
        }
        lv.sections.add(new int[] {x0, x1, Level.SEC_FIXED, Level.D_CREVASSE});
        return f;
    }
    /** Botola: un tappo di casse nel prato, largo n. Rimbalzandoci sopra si passa di sotto. */
    private static void hatch(Level lv, int x, int n) { for (int i = 0; i < n; i++) for (int y = G; y < lv.surfaceH + 4; y++) if (y < lv.surfaceH || lv.get(x + i, y) == Level.ROCK) lv.set(x + i, y, y == G ? Level.BONUS : Level.EMPTY); }
    /** Getto di fiamma dal prato, anche sotto una fila di casse. */
    private static void jet(LevelsB b, int x, float phase, float period) { b.lv.jets.add(new float[] {x, G, period, phase}); }
    /** Lapillo in fondo a un pozzo di lava del sottosuolo. */
    private static void lapDeep(LevelsB b, float x, float period, float height) { b.lv.enemies.add(new float[] {x + 0.15f, b.lv.h - 0.4f, Enemy.LAPILLO, period, height}); }

    /** Prato in fiamme: il fuoco corre sul prato, e sottoterra non arriva. Sopra si va di corsa, sotto con calma; ci si cala da tre botole di casse. */
    private static Level shelter() {
        LevelsB b = start(388, 7, 3); Level lv = b.lv;
        b.g(0, 40); b.g(45, 86); b.g(105, 268); b.g(273, 306); b.g(326, 387);
        lv.fireStart = -14f; lv.fireZones = new float[][] {{14, 1.4f, 26}, {60, 1.8f, 24}, {106, 2.1f, 23}, {240, 0f}, {286, 2.2f, 22}, {330, 2.5f, 20}, {366, 0f}};
        b.sh(6, 9, 4); pile(b, 14, G, "???", " ? "); b.en(22, Enemy.BEETLE, 18, 28); b.sh(18, 9, 5); jet(b, 31, 0f, 3.6f); b.row(33, 5, "???"); b.sh(33, 9, 4); b.arc(41, 4);
        b.sh(48, 9, 3); b.en(56, Enemy.SALAMANDER, 51, 62); b.row(54, 5, "???"); pile(b, 65, G, "??", "??"); b.sh(68, 9, 4); jet(b, 74, 0f, 3.4f); jet(b, 78, 1.7f, 3.4f); b.sh(75, 9, 3); b.sh(81, 9, 3);
        // la lava: casse larghe, e un lapillo che si vede arrivare
        hang(b, 88, "???"); hang(b, 93, "???"); hang(b, 98, "???"); hang(b, 102, "??"); b.lap(96.6f, 3.0f, 6f);
        // sopra: la strada del fuoco
        b.sh(107, 9, 3); b.en(114, Enemy.BEETLE, 110, 118); b.row(127, 5, "???"); b.sh(126, 9, 6); jet(b, 134, 0f, 3.4f); b.en(141, Enemy.SALAMANDER, 137, 147); b.row(139, 5, "????"); b.sh(148, 9, 4);
        pile(b, 155, G, "??", "??"); b.row(159, 6, "???"); b.en(165, Enemy.ACORN, 160, 170); b.sh(158, 9, 5); b.sh(166, 9, 5); jet(b, 173, 0f, 3.4f); b.hill(184, 195, 3); b.sh(186, 5, 7); b.en(190, Enemy.HOG, 187, 192);
        b.sh(198, 9, 4); b.en(208, Enemy.SALAMANDER, 203, 214); b.row(205, 5, "???"); b.row(211, 5, "???"); b.sh(205, 9, 8); pile(b, 218, G, "??", "??", "??"); b.crow(224, 4.5f, 217, 231); b.sh(222, 9, 5);
        // sotto: il riparo. Pozze di lava coi lapilli, casse, salamandre; a sinistra della prima botola, dalla parte del fuoco, non guarda nessuno
        int f = gallery(lv, 112, 242); hatch(lv, 121, 4); hatch(lv, 177, 4); hatch(lv, 199, 3);
        for (int[] q : new int[][] {{136, 139}, {158, 169}, {204, 214}}) for (int x = q[0]; x <= q[1]; x++) for (int y = f; y < lv.h; y++) lv.set(x, y, Level.EMPTY);
        pile(b, 114, f, "?"); lv.coinCrate = new int[] {114, f - 1};
        b.sh(125, f - 1, 5); b.lv.enemies.add(new float[] {131, f - 1, Enemy.HOG, 127, 134}); lapDeep(b, 137.6f, 3.0f, 5.5f); b.sh(141, f - 1, 3); pile(b, 146, f, "??", "??"); b.lv.enemies.add(new float[] {151, f - 1, Enemy.SALAMANDER, 149, 156}); b.sh(149, f - 1, 7);
        b.row(160, f, "???"); b.row(165, f, "???"); lapDeep(b, 163.6f, 3.2f, 6f); b.sh(171, f - 1, 3); b.lv.enemies.add(new float[] {184, f - 1, Enemy.BEETLE, 180, 188}); b.sh(181, f - 1, 7); pile(b, 190, f, "???", "???"); b.row(192, f - 4, "???"); b.sh(195, f - 1, 5);
        b.row(206, f, "??"); b.row(211, f, "???"); lapDeep(b, 209.2f, 2.8f, 6f); b.sh(216, f - 1, 3); pile(b, 221, f, "??", "??", "??"); b.lv.enemies.add(new float[] {226, f - 1, Enemy.ACORN, 224, 229}); b.sh(224, f - 1, 5);
        // la radura: qui il fuoco si ferma
        b.sh(245, 9, 3); pile(b, 250, G, "????", " ?? ", " ?? "); b.en(258, Enemy.HOG, 255, 264); b.sh(256, 9, 7); b.arc(269, 4);
        b.sh(276, 9, 3); b.row(281, 6, "???"); b.en(286, Enemy.SALAMANDER, 281, 292); b.sh(281, 9, 6); jet(b, 296, 0f, 3.2f); jet(b, 300, 1.6f, 3.2f); b.sh(297, 9, 3); b.sh(303, 9, 3);
        hang(b, 308, "???"); b.plat(313, G, 3); hang(b, 318, "???"); hang(b, 323, "??"); b.lap(311.6f, 3.0f, 6f); b.lap(321.6f, 2.8f, 6f); b.gem(314, 9);
        // lo scatto finale: file di casse sopra i getti
        b.sh(329, 9, 3); b.row(334, 6, "???"); b.row(339, 6, "???"); b.row(344, 6, "???"); jet(b, 335, 0f, 3.2f); jet(b, 340, 1.0f, 3.2f); jet(b, 345, 2.0f, 3.2f); b.sh(336, 9, 3); b.sh(341, 9, 3); b.en(353, Enemy.SALAMANDER, 348, 359); b.sh(349, 9, 8); pile(b, 362, G, "??", "??"); b.sh(367, 9, 4);
        return end(b, 379);
    }

    /** Brace e lapilli: i lapilli saltano dalla lava e bruciano la cassa che hanno sopra. Il ponte si consuma da solo; il ferro resta. */
    private static Level embers() {
        LevelsB b = start(396, 19, 3); Level lv = b.lv;
        b.g(0, 38); b.g(52, 88); b.g(105, 146); b.g(150, 176); b.g(201, 246); b.g(267, 304); b.g(333, 395);
        // la prima lava: una fila di casse, un lapillo per volta
        b.sh(5, 9, 4); pile(b, 13, G, "??", "??"); b.en(23, Enemy.SALAMANDER, 18, 29); b.sh(18, 9, 7); b.row(26, 5, "???"); b.sh(32, 9, 4); hang(b, 40, "?????"); hang(b, 47, "???"); b.lap(42, 3.2f, 5.5f);
        b.sh(55, 9, 3); b.en(62, Enemy.ACORN, 57, 68); pile(b, 70, G, "???", " ? "); b.sh(58, 9, 5); jet(b, 77, 0f, 3.4f); jet(b, 81, 1.7f, 3.4f); b.sh(78, 9, 3); b.sh(84, 9, 3);
        // qui il ferro regge: due rive di rinforzate in mezzo al legno
        hang(b, 90, "???RR???"); hang(b, 100, "???"); b.lap(91, 3.0f, 5.5f); b.lap(97, 2.8f, 5.5f);
        b.sh(108, 9, 3); b.plat(114, 6, 16); pile(b, 116, 6, "??"); pile(b, 123, 6, "???"); b.en(120, 5, Enemy.HOG, 118, 121); b.en(119, 9, Enemy.SALAMANDER, 114, 128); b.sh(114, 9, 6); b.sh(122, 9, 6); b.sh(134, 9, 3); b.en(140, Enemy.BEETLE, 136, 144);
        // un fosso senza lava e senza bagliore: chi ci fa caso ci si cala
        b.sh(153, 9, 4); b.en(161, Enemy.SALAMANDER, 156, 167); b.row(159, 5, "???"); b.sh(160, 9, 5); pile(b, 169, G, "??", "??");
        // la traversata: legno, lapilli, un sasso a metà
        hang(b, 178, "????"); hang(b, 184, "???"); b.plat(188, G, 2); hang(b, 192, "???"); hang(b, 197, "???"); b.lap(180, 3.0f, 5.5f); b.lap(185, 2.7f, 6f); b.lap(193, 3.1f, 5.5f); b.lap(198, 2.8f, 6f); b.sh(188, 9, 2);
        b.sh(204, 9, 3); b.hill(209, 221, 4); b.sh(211, 4, 8); b.en(215, Enemy.ACORN, 212, 218); jet(b, 226, 0f, 3.2f); jet(b, 230, 1.6f, 3.2f); b.row(227, 5, "???"); b.sh(227, 9, 3); b.en(238, Enemy.SALAMANDER, 233, 243); b.sh(233, 9, 7);
        // due file, una sopra l'altra: quella bassa brucia, quella alta no
        hang(b, 248, "???"); hang(b, 253, "????"); hang(b, 259, "????"); b.row(250, 6, "???"); b.row(256, 5, "???"); b.row(262, 6, "???"); b.lap(249, 2.8f, 3.2f); b.lap(254, 3.0f, 3.2f); b.lap(260, 2.7f, 3.2f); b.crow(257, 3f, 249, 266);
        b.sh(270, 9, 3); b.en(277, Enemy.HOG, 273, 282); pile(b, 285, G, "??", "??", "??"); b.sh(275, 9, 7); jet(b, 291, 0f, 3.2f); b.en(297, Enemy.SALAMANDER, 293, 302); b.sh(292, 9, 6);
        // l'esame: ventotto colonne di lava, due sassi, il ferro dove serve
        hang(b, 306, "???"); hang(b, 311, "R??"); b.plat(316, G, 2); hang(b, 320, "???"); hang(b, 325, "?R?"); hang(b, 330, "??"); b.lap(307, 2.8f, 5.5f); b.lap(312, 3.0f, 6f); b.lap(321, 2.6f, 6f); b.lap(327, 2.9f, 5.5f); b.sh(316, 9, 2);
        b.sh(336, 9, 3); b.row(341, 6, "???"); b.row(347, 5, "???"); b.en(345, Enemy.SALAMANDER, 340, 351); b.sh(341, 9, 9); pile(b, 356, G, "???", "???"); jet(b, 363, 0f, 3.2f); jet(b, 367, 1.6f, 3.2f); b.sh(364, 9, 3); b.en(374, Enemy.ACORN, 370, 380); b.sh(371, 9, 6);
        dryPit(lv, 147, 149);
        return end(b, 387);
    }

    /** Il fosso da x0 a x1 non ha lava in fondo: sotto c'è una grotta, col gettone; si risale di mensola in mensola. */
    private static void dryPit(Level lv, int x0, int x1) {
        lv.growDown(12); int s = lv.surfaceH, f = s + 10; lv.underX0 = x0 - 8; lv.underX1 = x1 + 8;
        for (int x = lv.underX0; x <= lv.underX1; x++) for (int y = s; y < lv.h; y++) lv.set(x, y, y < f && (y > s || x >= x0 && x <= x1) && x > lv.underX0 && x < lv.underX1 ? Level.EMPTY : Level.ROCK);
        for (int i = 0; i < 3; i++) { lv.set(x1 + 3 + i, f - 3, Level.STONE); lv.set(x0 - 3 + i, f - 6, Level.STONE); } lv.set(x1, f - 9, Level.STONE);
        lv.coin = new float[] {x0 - 6, f - 1}; for (int i = 0; i < 4; i++) lv.shards.add(new float[] {x0 - 2 + 2 * i, f - 1}); lv.shards.add(new float[] {x1 + 4, f - 4}); lv.shards.add(new float[] {x0 - 2, f - 7});
        lv.sections.add(new int[] {lv.underX0, lv.underX1, Level.SEC_FIXED, Level.D_CAVE});
    }

    // ================================================================== cielo

    /** Nuvolette: da sotto ci si passa attraverso, da sopra reggono. */
    private static void puff(LevelsB b, int x, int y, int n) { for (int i = 0; i < n; i++) b.lv.set(x + i, y, Level.CLOUD); }

    /** Il cielo: a strati. Le nuvole si attraversano saltando da sotto; ogni strato ha le sue casse, e più in alto si va meno si rischia di sotto. Il gettone ce l'ha la rondine che vola più in alto di tutte. */
    private static Level layers() {
        LevelsB b = start(372, 11, 5); Level lv = b.lv;
        b.g(0, 34); b.g(50, 92); b.g(112, 150); b.g(155, 196); b.g(222, 262); b.g(286, 324); b.g(329, 371);
        // la prima nuvola: sopra la testa, sul prato
        b.sh(5, 9, 4); puff(b, 13, 7, 6); pile(b, 15, 7, "??"); b.sh(13, 9, 6); b.whirl(25, 21, 31); b.sh(22, 9, 7);
        // il primo vuoto: nuvole a filo, larghe
        puff(b, 36, G, 4); puff(b, 42, G, 4); hang(b, 47, "??"); b.sh(37, 9, 2); b.sh(43, 9, 2);
        // due strati: sotto il mulinello, sopra le casse
        b.sh(53, 9, 3); b.whirl(66, 59, 74); b.sh(60, 9, 12); puff(b, 59, 6, 7); pile(b, 61, 6, "???"); puff(b, 69, 6, 7); pile(b, 71, 6, "???", " ? "); b.hill(79, 88, 3); b.sh(81, 5, 6); b.en(84, Enemy.BEETLE, 81, 87);
        // il vuoto largo, a due piani: si sceglie, e chi cade da quello alto trova quello basso
        puff(b, 94, G, 4); hang(b, 100, "???"); puff(b, 105, G, 4); puff(b, 97, 6, 3); b.row(102, 5, "???"); puff(b, 107, 6, 3); b.sh(95, 9, 2); b.sh(106, 9, 2); b.crow(101, 7.5f, 95, 108);
        // la scala di nuvole: tre strati, in cima le casse, e lassù le rondini. Una non è come le altre
        b.sh(115, 9, 3); puff(b, 121, 7, 4); puff(b, 127, 4, 5); b.row(134, 3, "????"); puff(b, 140, 6, 4); b.sh(122, 6, 2); b.sh(128, 3, 3); b.sh(124, 9, 9); b.en(134, 9, Enemy.WHIRL, 126, 142); lv.coinFoe = lv.enemies.size(); b.crow(136, 0.6f, 130, 142); b.sh(144, 9, 4); b.arc(151, 4);
        // il temporale: sotto la nuvola nera non ci si ferma, gli strati alti fanno da tetto
        b.sh(158, 9, 3); b.storm(172, 2.0f, 164, 182); puff(b, 164, 6, 5); puff(b, 172, 6, 5); puff(b, 180, 6, 5); b.sh(164, 9, 5); b.sh(172, 9, 5); b.sh(180, 9, 5); pile(b, 189, G, "??", "??", "??"); b.sh(192, 9, 3);
        // la traversata: su e giù fra due strati
        hang(b, 198, "???"); puff(b, 203, 8, 3); b.row(207, 5, "???"); puff(b, 212, 8, 3); hang(b, 217, "????"); b.sh(203, 7, 3); b.sh(212, 7, 3); b.crow(209, 7.5f, 201, 217);
        b.sh(225, 9, 3); b.plat(231, 6, 14); pile(b, 233, 6, "??"); pile(b, 240, 6, "??", "??"); b.en(237, 5, Enemy.BEETLE, 235, 239); b.en(238, 9, Enemy.WHIRL, 231, 245); b.sh(231, 9, 14); puff(b, 236, 3, 4); b.sh(236, 2, 4); b.sh(250, 9, 4); b.en(256, Enemy.BEETLE, 252, 260);
        // l'arcipelago: tre strati di nuvole, casse in mezzo
        puff(b, 264, G, 3); b.row(268, 8, "???"); puff(b, 273, 6, 4); hang(b, 274, "???"); b.row(279, 8, "???"); puff(b, 283, G, 2); b.sh(273, 5, 4); b.crow(270, 3.5f, 264, 282);
        b.sh(289, 9, 3); puff(b, 295, 7, 4); puff(b, 300, 4, 4); puff(b, 306, 7, 4); pile(b, 301, 4, "??"); b.whirl(303, 296, 311); b.sh(296, 6, 2); b.sh(307, 6, 2); b.sh(295, 9, 15); b.sh(316, 9, 4); b.arc(325, 4);
        // l'ultimo prato
        b.sh(332, 9, 3); b.storm(343, 2.0f, 337, 350); puff(b, 338, 6, 6); puff(b, 346, 6, 6); b.sh(338, 9, 6); b.sh(346, 9, 6); pile(b, 355, G, "???", "???", " ? "); b.sh(359, 9, 2);
        return end(b, 363);
    }

    /** Stelle e soli: le stelle cadono sempre sulla stessa scia, e dove cadono sfondano le casse, anche le rinforzate. I soli girano attorno alle pile. Sotto il volo del trampolino c'è un'isola che si vede appena. */
    private static Level stars() {
        LevelsB b = start(388, 23, 5); Level lv = b.lv;
        b.g(0, 40); b.g(44, 88); b.g(106, 148); b.g(181, 226); b.g(231, 270); b.g(288, 334); b.g(352, 387);
        // la stella che apre la pila: la si guarda, poi si passa
        b.sh(5, 9, 4); pile(b, 19, G, "RR", "??"); b.star(28, -2.5f); b.sh(24, 9, 5); pile(b, 32, G, "??"); b.sh(36, 9, 3); b.arc(41, 3);
        // il primo sole: gira attorno a una pila
        b.sh(47, 9, 3); pile(b, 57, G, "??", "??", "??"); b.sun(57.6f, 4.8f, 2.0f, 2.0f); b.sh(63, 9, 4); b.row(70, 5, "???"); b.en(72, Enemy.BEETLE, 68, 77); b.sh(68, 9, 8); b.star(88, -2f); pile(b, 80, G, "??", "??"); b.sh(84, 9, 3);
        // sul vuoto: casse, e la stella che ne prende una
        hang(b, 90, "???"); hang(b, 95, "????"); hang(b, 101, "???"); b.star(104, -2.5f);
        b.sh(109, 9, 3); b.plat(116, 6, 14); pile(b, 118, 6, "??"); b.sun(123, 3.6f, 1.8f, 2.2f); pile(b, 126, 6, "???"); b.sh(116, 9, 14); b.en(123, 9, Enemy.WHIRL, 116, 129); pile(b, 136, G, "???", " ? "); b.sh(140, 9, 4);
        // il volo: col trampolino si passa sopra; ma in mezzo, in basso, c'è un'isola con una pila. Ci si arriva solo di cassa in cassa
        b.pad(148); b.flight(148); b.cr(158, 7, 4); b.g(162, 167); pile(b, 164, G, "??", "??"); lv.coinCrate = new int[] {165, 9}; hang(b, 150, "???"); hang(b, 156, "????"); b.cr(166, 5, 3); b.cr(171, 6, 3); b.cr(176, 8, 3); b.gem(159, 5); b.gem(167, 3); b.gem(172, 4); b.gem(177, 6);
        // il campo delle stelle: tre scie, tre pile di ferro
        b.sh(184, 9, 3); pile(b, 193, G, "RR", "RR"); b.star(202, -2.5f); pile(b, 204, G, "RR", "RR"); b.star(213, -1f); b.sh(197, 9, 5); b.sh(208, 9, 5); pile(b, 217, G, "??", "??"); b.sh(221, 9, 4); b.arc(227, 4);
        b.sh(234, 9, 3); b.hill(240, 252, 4); b.sh(242, 4, 8); b.sun(246, 3.2f, 1.8f, -2.0f); b.row(256, 5, "????"); b.en(258, 9, Enemy.WHIRL, 254, 266); b.sh(256, 9, 9);
        hang(b, 272, "???"); b.plat(277, G, 2); hang(b, 281, "???"); b.star(284, -2.5f); hang(b, 286, "?"); b.sh(277, 9, 2);
        // due soli, uno per verso
        b.sh(291, 9, 3); pile(b, 300, G, "??", "??", "??"); b.sun(300.6f, 4.8f, 2.0f, 2.1f); pile(b, 310, G, "??", "??", "??"); b.sun(310.6f, 4.8f, 2.0f, -2.1f); b.sh(304, 9, 4); b.sh(315, 9, 5); b.en(324, Enemy.BEETLE, 320, 330); b.row(323, 5, "???"); b.sh(322, 9, 7);
        // l'ultimo cielo
        hang(b, 336, "???"); b.cr(341, 8, 3); hang(b, 346, "????"); b.star(350, -2f); b.gem(342, 6);
        b.sh(355, 9, 3); b.sun(364, 4.0f, 1.6f, 2.2f); b.row(362, 6, "?????"); b.sh(361, 9, 7); b.whirl(370, 367, 376); b.sh(371, 9, 4);
        return end(b, 379);
    }

    /** Scala celeste: si sale. Ogni salita è più alta della precedente e finisce su un terrazzo di marmo; si scende rimbalzando sulle casse. Sopra il terrazzo più alto c'è un gradino che non porta da nessuna parte. */
    private static Level stairway() {
        LevelsB b = start(388, 33, 5); Level lv = b.lv;
        b.g(0, 32); b.g(62, 100); b.g(136, 172); b.g(212, 250); b.g(296, 330); b.g(346, 387);
        // la prima scala: tre gradini larghi sul prato, poi il vuoto a scendere
        b.sh(5, 9, 4); b.plat(12, 8, 3); b.plat(17, 6, 3); b.plat(22, 4, 5); b.sh(12, 7, 3); b.sh(17, 5, 3); pile(b, 23, 4, "???"); b.en(20, 9, Enemy.WHIRL, 14, 28); b.sh(15, 9, 11);
        hang(b, 34, "???"); b.plat(39, 8, 3); b.plat(44, 6, 5); pile(b, 45, 6, "???"); b.row(51, 7, "???"); hang(b, 56, "????"); b.sh(39, 7, 3); b.crow(48, 2.6f, 41, 55);
        // nuvole che cedono: di corsa fino al terrazzo
        b.sh(65, 9, 3); b.cr(71, 7, 3); b.cr(76, 5, 3); b.plat(81, 3, 6); pile(b, 83, 3, "??"); b.cr(89, 6, 3); b.gem(72, 5); b.gem(77, 3); b.gem(90, 4); b.en(79, 9, Enemy.BEETLE, 72, 88); b.sh(70, 9, 20); b.sh(95, 9, 3);
        // la salita sul vuoto: casse e marmo, un gradino per volta
        hang(b, 102, "???"); b.plat(107, 8, 2); b.row(111, 6, "???"); b.plat(116, 4, 6); b.sun(118.5f, 1.4f, 1.6f, 2.0f); b.row(124, 6, "???"); b.plat(129, 8, 2); hang(b, 133, "??"); b.sh(107, 7, 2); b.sh(116, 3, 6); b.sh(129, 7, 2);
        b.sh(139, 9, 3); b.pad(144); b.plat(150, 3, 10); pile(b, 152, 3, "??"); pile(b, 156, 3, "???"); b.en(154, 9, Enemy.WHIRL, 146, 164); b.sh(147, 9, 14); b.storm(158, 7.0f, 150, 166); b.sh(166, 9, 4);
        // il doppio terrazzo: in cima un gradino in più, fra le nuvole
        hang(b, 174, "???"); b.cr(179, 8, 3); b.plat(184, 6, 4); b.row(190, 4, "???"); b.plat(195, 3, 5); b.row(196, 0, "?"); lv.coinCrate = new int[] {196, 0}; b.cr(202, 6, 3); hang(b, 207, "???"); b.gem(180, 6); b.sh(184, 5, 4); b.sh(195, 2, 5); b.gem(203, 4); b.crow(193, 6.5f, 186, 201);
        b.sh(215, 9, 3); b.up(221, 4); b.plat(225, 6, 6); b.down(231, 4); pile(b, 226, 6, "???", " ? "); b.sun(234, 3.6f, 1.6f, -2.0f); b.sh(238, 9, 4); b.en(244, Enemy.BEETLE, 239, 248);
        // la grande scala: dal vuoto fino in alto, e giù di cassa in cassa
        hang(b, 252, "???"); b.plat(257, 8, 3); b.cr(262, 6, 3); b.row(267, 4, "???"); b.plat(272, 3, 6); b.row(280, 5, "???"); b.cr(285, 7, 3); hang(b, 290, "????"); b.star(279, -2.5f); b.sh(257, 7, 3); b.gem(263, 4); b.sh(272, 2, 6); b.gem(286, 5);
        b.sh(299, 9, 3); b.plat(305, 6, 5); b.row(312, 4, "????"); b.plat(318, 6, 5); b.en(313, 9, Enemy.WHIRL, 305, 322); b.sh(305, 9, 18); b.sh(305, 5, 5); b.sh(318, 5, 5);
        hang(b, 332, "???"); b.cr(337, 8, 3); hang(b, 342, "???"); b.gem(338, 6);
        b.sh(349, 9, 3); b.plat(355, 8, 3); b.plat(360, 6, 3); b.plat(365, 4, 5); pile(b, 366, 4, "???", " ? "); b.sh(355, 7, 3); b.sh(360, 5, 3); b.sh(358, 9, 11); b.en(362, 9, Enemy.WHIRL, 356, 370); b.sh(373, 9, 3);
        return end(b, 379);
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
