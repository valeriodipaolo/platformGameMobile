package com.valeriodipaolo.platformgame.core;

/**
 * I livelli 2D aggiunti alla fine di dicembre 2026, tutti con gli stessi attrezzi: mondi alti (il quadro sale e scende col robot) disegnati con la grafica originale dei 2D.
 * Una sola idea per livello, strade che si dividono sopra e sotto e che si possono sempre riprendere, casse in mezzo ai salti, un gettone nascosto.
 */
class Worlds2D {
    final Level lv;

    Worlds2D(int id, int theme, int w, int h, int row) {
        lv = new Level(w, h);
        lv.id = "l" + id; lv.theme = theme; lv.tall = lv.field = lv.classic = lv.crated = lv.follow = lv.still = true;
        lv.startX = 3; lv.startY = row - 1.25f;
    }

    static boolean has(int id) { return id == 75 || id == 77 || id == 79 || id == 81 || id == 83 || Exotic2D.has(id) || Boxes2D.has(id); }

    /** Il gettone premia chi guarda: niente gemme lì attorno, che ce lo porterebbero per mano. */
    static Level build(int id) { Level l = draw(id); if (l.coin != null) l.shards.removeIf(q -> Math.hypot(q[0] - l.coin[0], q[1] - l.coin[1]) < 6f); return l; }
    private static Level draw(int id) {
        switch (id) {
            case 75: return cherry();
            case 77: return puffs();
            case 79: return burrows();
            case 81: return face();
            case 83: return cornices();
            default: return Boxes2D.has(id) ? Boxes2D.build(id) : Exotic2D.build(id);
        }
    }

    // ------------------------------------------------------------------ attrezzi (c = colonna, r = riga su cui si cammina)

    void land(int c, int r, int n) { fill(c, r, c + n - 1, lv.h - 1, Level.GROUND); }
    void fill(int x0, int y0, int x1, int y1, char k) { for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) lv.set(x, y, k); }
    /** Salita e discesa a quarantacinque gradi, n righe in n colonne, dalla riga r. */
    void up(int c, int r, int n) { for (int i = 0; i < n; i++) { fill(c + i, r - i, c + i, lv.h - 1, Level.GROUND); lv.set(c + i, r - 1 - i, Level.SLOPE_UP); } }
    void down(int c, int r, int n) { for (int i = 0; i < n; i++) { fill(c + i, r + 1 + i, c + i, lv.h - 1, Level.GROUND); lv.set(c + i, r + i, Level.SLOPE_DN); } }
    void ledge(int c, int r, int n) { fill(c, r, c + n - 1, r, Level.STONE); }
    void box(int c, int r, String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(c + i, r, s.charAt(i)); }
    void pile(int c, int r, String... rows) { for (int k = 0; k < rows.length; k++) box(c, r - 1 - k, rows[k]); }
    void deck(int c, int r, int n, int kind) { fill(c, r, c + n - 1, r, Level.CLOUD); lv.decks.add(new int[] {c, r, n, kind}); }
    void bough(int c, int r, int n) { deck(c, r, n, Classic2D.BOUGH); }
    /** Un ciliegio: sulla chioma, larga tre o quattro caselle, si sta in piedi; il fusto arriva alla riga foot. */
    void tree(int c, int r, int n, int foot) { deck(c, r, n, n == 4 ? Classic2D.CHERRY : Classic2D.CHERRY_S); lv.posts.add(new float[] {c + n / 2f, r + 1.6f, foot + 0.12f, 1f}); }
    void gem(float x, float y) { lv.shards.add(new float[] {x, y}); }
    void lay(float c, float r, int n, float st) { for (int i = 0; i < n; i++) gem(c + i * st, r - 1.1f); }
    void foe(float x, int r, int type, float a, float b) { lv.enemies.add(new float[] {x, r - 1, type, a, b}); }
    void bee(float x, float y, float a, float b) { lv.enemies.add(new float[] {x, y, Enemy.CROW, a, b}); }
    void brook(int c, int n, int r) { lv.rivers.add(new float[] {c - 0.6f, c + n + 0.6f, r + 1f}); }
    /** Seme di soffione: v colonne e g righe al secondo quando porta il robot, per t secondi. */
    void seed(float x, float y, float v, float g, float t) { lv.movers.add(new float[] {Sky2D.SEED, x, y, 3f, x, v, g, t, 0f}); }
    void clock(float x, int r, float h) { lv.decor.add(new float[] {Img.CH_CLOCK, x, r - h + 0.05f, h * 200f / 420f, h, 0}); }
    /** Ciuffi d'erba e cespugli, dove il terreno è piano e non c'è niente da leggere. */
    void bloom(int from, int to) { if (lv.theme == 2 || lv.theme == 3 || lv.theme == 5 || lv.theme == 7 || lv.theme == 8) return;      // neve, cenere, nuvole, sabbia e cemento non fioriscono
        java.util.Random q = new java.util.Random(lv.w * 31L + from);
        for (int c = from; c < to; c += 4 + q.nextInt(6)) for (int y = 1; y < lv.h; y++) {
            if (lv.get(c, y) != Level.GROUND || lv.get(c, y - 1) != Level.EMPTY) continue;
            if (lv.inner(c, y - 1) > 0) continue;
            boolean ok = lv.get(c + 1, y) == Level.GROUND && lv.get(c - 1, y) == Level.GROUND;
            for (int k = -1; k <= 1; k++) for (int j = 1; j < 3; j++) if (lv.get(c + k, y - j) != Level.EMPTY) ok = false;
            for (float[] g : lv.shards) if (Math.abs(g[0] - c) < 1.5f && g[1] > y - 2.2f && g[1] < y) ok = false;
            for (float[] g : lv.decor) if (Math.abs(g[1] + g[3] / 2 - c) < 1.4f && g[2] > y - 5 && g[2] < y) ok = false;
            if (ok) lv.decor.add(new float[] {Img.R3J_TUFT, c, y - 0.92f, 0.95f, 0.95f, q.nextInt(2)});
        }
    }
    Level gate(int c, int r) { lv.flagX = c; lv.flagBaseY = r; return lv; }

    // ================================================================== primavera

    /**
     * Il grande ciliegio (75). Un albero solo, gigantesco, da attraversare: ci si arriva dal prato o di chioma in chioma, dentro è cavo, e se ne esce dall'alto lungo i rami oppure dal basso
     * fra le radici. Il gettone si vede da fuori, in un nodo del tronco: la parete giusta si trova solo da dentro.
     */
    private static Level cherry() {
        final int R = 50; Worlds2D b = new Worlds2D(75, 4, 332, 62, R); Level lv = b.lv; lv.walls = Img.W2_CHERRY;

        lv.wells.add(new int[] {43, 57, 33, R}); lv.wells.add(new int[] {102, 125, 13, R});
        // 1. il prato, e un ciliegio giovane per imparare a salire
        b.land(0, R, 201); b.lay(6, R, 3, 1); b.pile(12, R, "???", " ? "); b.foe(22, R, Enemy.BEETLE, 17, 27); b.lay(18, R, 4, 2); b.tree(27, 46, 3, R); b.lay(27, 46, 3, 1); b.foe(36, R, Enemy.HOG, 32, 41); b.lay(32, R, 4, 2);
        lv.posts.add(new float[] {50f, 36f, R + 0.12f, 1f});
        b.bough(43, 47, 5); b.pile(44, 47, "??"); b.bough(51, 44, 5); b.lay(52, 44, 3, 1); b.bough(43, 41, 5); b.pile(43, 41, "??"); b.gem(46, 39.9f); b.bough(51, 38, 5); b.lay(52, 38, 3, 1); b.tree(45, 34, 4, 36); b.lay(45, 34, 4, 1);

        // 2. la strada alta: di chioma in chioma, con le casse in mezzo ai salti
        b.box(52, 34, "???"); b.tree(58, 33, 4, R); b.lay(58, 33, 3, 1); b.box(65, 32, "???"); b.tree(71, 32, 4, R); b.pile(72, 32, "??"); b.bee(68, 28.5f, 60, 76); b.box(78, 32, "???"); b.tree(84, 33, 4, R); b.lay(84, 33, 4, 1); b.bough(91, 35, 7); b.pile(93, 35, "??");
        // la strada bassa: il prato sotto i ciliegi
        b.pile(57, R, "??", "??"); b.foe(65, R, Enemy.FROG, 0, 0); b.lay(61, R, 3, 1); b.box(67, 46, "???"); b.foe(74, R, Enemy.PLANT, 0, 0); b.lay(68, R, 4, 1); b.lay(77, R, 2, 1); b.pile(81, R, "???", "???"); b.foe(89, R, Enemy.ACORN, 86, 95); b.lay(86, R, 5, 2);

        // 3. il tronco: cavo, con le mensole. Due ingressi a sinistra, una botola nel pavimento, l'uscita in alto a destra
        b.fill(98, 8, 129, R + 1, Level.STONE); b.fill(102, 13, 125, R - 1, Level.EMPTY); lv.hollows.add(new int[] {102, 13, 125, R - 1}); lv.hollows.add(new int[] {98, 46, 101, R - 1}); lv.hollows.add(new int[] {98, 31, 101, 34}); lv.hollows.add(new int[] {126, 18, 129, 21}); lv.hollows.add(new int[] {98, 25, 101, 27}); b.fill(98, 46, 101, R - 1, Level.EMPTY); b.fill(98, 31, 101, 34, Level.EMPTY); b.fill(126, 18, 129, 21, Level.EMPTY);
        b.ledge(102, 47, 6); b.pile(103, 47, "??"); b.ledge(118, 44, 8); b.pile(122, 44, "???", "?? "); b.deck(110, 45, 4, Classic2D.LOG); b.lay(110, 45, 3, 1); b.ledge(102, 40, 7); b.pile(103, 40, "??", "??"); b.deck(111, 41, 4, Classic2D.LOG); b.foe(119.5f, 44, Enemy.BEETLE, 118, 121.5f);
        b.ledge(102, 35, 5); b.deck(111, 37, 4, Classic2D.LOG); b.lay(111, 37, 3, 1); b.ledge(118, 34, 8); b.pile(122, 34, "???", "?? "); b.bee(113, 33f, 104, 123); b.deck(110, 31, 4, Classic2D.LOG); b.lay(110, 31, 3, 1); b.ledge(102, 28, 7); b.pile(104, 28, "???", " ? "); b.deck(111, 25, 5, Classic2D.LOG); b.lay(112, 25, 3, 1); b.ledge(119, 22, 7); b.pile(121, 22, "??");
        // il nodo del legno: aperto verso fuori, finto verso dentro
        b.fill(98, 25, 100, 27, Level.EMPTY); b.fill(101, 25, 101, 27, Level.FAKE); lv.coin = new float[] {98.6f, 26.7f};
        // il pavimento, e sotto le radici
        b.fill(102, R, 125, R + 1, Level.STONE); b.box(112, R, "????"); b.fill(112, R + 1, 115, R + 1, Level.EMPTY); b.lay(104, R, 3, 2); b.foe(121, R, Enemy.ACORN, 117, 125);
        b.fill(103, R + 2, 148, 57, Level.EMPTY); b.fill(98, R + 2, 102, 61, Level.STONE); b.fill(103, 58, 151, 61, Level.STONE); b.fill(126, R + 1, 142, R + 1, Level.STONE); b.fill(149, R + 1, 151, 57, Level.STONE); lv.hollows.add(new int[] {103, R + 1, 148, 58}); lv.hollows.add(new int[] {143, R, 148, R});
        b.ledge(107, 54, 4); b.pile(105, 58, "??"); b.lay(114, 58, 3, 1); b.foe(121, 58, Enemy.HOG, 118, 125); b.ledge(119, 54, 4); b.pile(120, 54, "??"); b.lay(118, 58, 4, 2);
        for (int c = 127; c <= 136; c++) lv.thorns.add(new float[] {c, 57}); b.box(127, 55, "???"); b.box(133, 54, "???"); b.lay(138, 58, 2, 1);
        b.fill(140, 56, 142, 58, Level.STONE); b.fill(143, 54, 145, 58, Level.STONE); b.fill(146, 52, 148, 58, Level.STONE); b.fill(143, R, 148, R + 1, Level.EMPTY); b.lay(140, 56, 2, 1); b.lay(143, 54, 2, 1); b.lay(146, 52, 2, 1);

        // 4. dalla cima si scende lungo i rami; sotto, il prato di là dall'albero
        b.bough(130, 22, 7); b.pile(132, 22, "???"); b.tree(140, 25, 4, R); b.lay(140, 25, 4, 1); b.box(147, 27, "???"); b.tree(153, 29, 4, R); b.pile(154, 29, "??"); b.bee(149, 23f, 141, 157); b.box(160, 31, "???"); b.tree(166, 34, 4, R); b.lay(166, 34, 4, 1); b.box(173, 37, "???"); b.tree(178, 40, 4, R); b.pile(179, 40, "??", "??"); b.tree(185, 45, 4, R); b.lay(185, 45, 4, 1);
        b.foe(155, R, Enemy.HOG, 151, 160); b.lay(151, R, 4, 2); b.pile(162, R, "??", "???"); b.box(169, 46, "???"); b.foe(170, R, Enemy.FROG, 0, 0); b.lay(166, R, 5, 1); b.foe(177, R, Enemy.PLANT, 0, 0); b.pile(181, R, "??"); b.foe(192, R, Enemy.BEETLE, 188, 198); b.lay(190, R, 5, 2);

        // 5. il ruscello, e un bosco di fiori a molla
        b.brook(201, 14, R); b.box(203, R, "???"); b.box(208, R - 1, "???"); b.box(212, R, "??"); b.land(215, R, 32); b.lay(217, R, 3, 1); b.foe(224, R, Enemy.FROG, 0, 0); lv.set(229, R, Level.SPRING); b.tree(233, 41, 4, R); b.pile(234, 41, "???", " ? "); b.foe(236, R, Enemy.PLANT, 0, 0); b.lay(231, R, 3, 1); b.lay(238, R, 4, 2);

        // 6. le altalene: corde appese a un ramo lungo; sotto, casse per chi non se la sente
        b.brook(247, 20, R); lv.posts.add(new float[] {245.5f, 37f, R + 0.12f, 1f}); lv.posts.add(new float[] {268.5f, 37f, R + 0.12f, 1f}); b.bough(244, 36, 26); lv.ropes.add(new float[] {251.5f, 36.6f, 8.6f, 0.62f, 2.7f, 0f}); lv.ropes.add(new float[] {260.5f, 36.6f, 8.6f, 0.62f, 2.7f, 0.5f});
        b.gem(249, 41.6f); b.gem(255.5f, 40.6f); b.gem(256.5f, 40.6f); b.gem(263, 41.6f); b.box(249, R, "???"); b.box(255, R, "???"); b.box(261, R, "???");

        // 7. l'ultimo boschetto: tutto insieme, in alto e in basso
        b.land(267, R, 65); b.lay(270, R, 3, 1); b.foe(278, R, Enemy.HOG, 274, 283); b.tree(276, 46, 4, R); b.pile(277, 46, "??"); b.tree(283, 42, 4, R); b.lay(283, 42, 4, 1); b.box(290, 41, "???"); b.tree(296, 42, 4, R); b.pile(297, 42, "??", "??"); b.bee(291, 38f, 283, 300);
        b.foe(289, R, Enemy.PLANT, 0, 0); b.lay(284, R, 3, 1); b.pile(293, R, "???", "???"); b.foe(303, R, Enemy.FROG, 0, 0); b.lay(299, R, 3, 1); b.pile(310, R, "???", " ? "); b.lay(315, R, 3, 1);
        b.clocks(R, 9, 31, 60, 79, 164, 196, 219, 242, 273, 306);
        b.bloom(4, 322);
        return b.gate(324, R);
    }
    void clocks(int r, int... at) { for (int i = 0; i < at.length; i++) if (lv.get(at[i], r) == Level.GROUND && lv.get(at[i], r - 1) == Level.EMPTY) clock(at[i] - 0.3f, r, 1.9f + 0.35f * (i * 5 % 4)); }

    /**
     * Soffioni (77). I semi di soffione reggono il robot, ma sotto il suo peso scendono, e il vento li porta: si salta via prima che sia troppo basso. Poi quelli controvento, quelli che l'aria calda
     * fa salire, e la fila lunga sul lago. Chi resta sul seme fino in fondo, davanti alla rupe, scopre cosa c'è sotto.
     */
    private static Level puffs() {
        final int R = 30; Worlds2D b = new Worlds2D(77, 4, 366, 46, R); Level lv = b.lv;

        // 1. il prato dei soffioni; il primo seme, da solo, su un ruscello
        b.land(0, R, 38); b.lay(6, R, 3, 1); b.pile(13, R, "??", "??"); b.foe(22, R, Enemy.ACORN, 17, 28); b.lay(18, R, 5, 2); b.box(31, R - 4, "???"); b.lay(31, R, 3, 1);
        b.brook(38, 11, R); b.seed(40, R - 0.5f, 1.6f, 0.9f, 2.2f); b.gem(40, R - 3); b.gem(42, R - 3); b.gem(44, R - 2.6f);
        b.land(49, R, 25); b.lay(51, R, 3, 1); b.foe(59, R, Enemy.HOG, 55, 64); b.pile(66, R, "??", "???"); b.lay(70, R, 3, 1);

        // 2. il burrone: tre semi e casse. Il terzo passa davanti alla rupe, e se lo si lascia fare scende fino a una grotta
        b.seed(76, R - 1, 1.8f, 1.1f, 2.6f); b.box(83, R - 3, "???"); b.seed(88, R - 2, 1.8f, 1.1f, 2.6f); b.box(95, R - 4, "???"); b.bee(92, R - 7, 84, 99); b.seed(100, R - 2, 1.25f, 2.1f, 4.6f);
        b.gem(77, R - 3.4f); b.gem(79, R - 3); b.gem(89, R - 4.4f); b.gem(91, R - 4); b.gem(101.5f, R - 4.6f); b.gem(103.5f, R - 4.2f);
        b.land(109, R, 41); b.fill(109, 36, 118, 39, Level.EMPTY); lv.hollows.add(new int[] {109, 36, 118, 39, 1}); lv.coin = new float[] {116.5f, 38.8f}; b.lay(111, 40, 3, 1); b.seed(105.4f, 39.4f, 0f, -2.6f, 4.0f);
        b.lay(111, R, 3, 1); b.foe(120, R, Enemy.FROG, 0, 0); b.pile(125, R, "???", "???"); b.foe(133, R, Enemy.PLANT, 0, 0); b.box(131, R - 4, "???"); b.lay(136, R, 4, 1);

        // 3. il bivio: sopra le rupi, col vento a favore; sotto la valle, con le rane. Dalla valle si risale sui semi che vanno in su
        b.up(142, R, 8); b.fill(150, 22, 156, 45, Level.GROUND); b.lay(151, 22, 3, 1); b.pile(154, 22, "??");
        b.land(157, 38, 63); b.box(159, 23, "???"); b.seed(164, 21, 1.8f, 1.0f, 2.6f); b.box(171, 20, "???"); b.fill(176, 21, 183, 45, Level.GROUND); b.fill(176, 25, 183, 37, Level.EMPTY); b.fill(176, 25, 176, 25, Level.EMPTY); b.lay(177, 21, 3, 1); b.foe(181, 21, Enemy.BEETLE, 177, 182.5f);
        b.seed(186, 20, 1.8f, 1.0f, 2.6f); b.box(193, 19, "???"); b.seed(198, 19, 1.8f, 1.0f, 2.6f); b.box(205, 20, "???"); b.bee(196, 14.5f, 187, 207); b.gem(165, 18.4f); b.gem(167, 18.8f); b.gem(187, 17.4f); b.gem(189, 17.8f); b.gem(199, 16.4f); b.gem(201, 16.8f); b.bough(210, 21, 6); b.lay(211, 21, 3, 1);
        b.lay(159, 38, 3, 1); b.foe(166, 38, Enemy.FROG, 0, 0); b.pile(171, 38, "??", "??"); b.lay(174, 38, 6, 1); b.foe(185, 38, Enemy.PLANT, 0, 0); b.box(183, 34, "???"); b.foe(193, 38, Enemy.HOG, 188, 199); b.lay(188, 38, 5, 2); b.pile(202, 38, "???", "???"); b.lay(208, 38, 3, 1); b.seed(213, 37.4f, 0f, -2.8f, 5.6f); b.seed(153, 21.2f, 0f, 0f, 1f); lv.movers.remove(lv.movers.size() - 1);

        // 4. l'altopiano: chi è salito e chi veniva dall'alto si ritrovano
        b.fill(220, 22, 247, 45, Level.GROUND); b.lay(222, 22, 3, 1); b.foe(230, 22, Enemy.ACORN, 226, 236); b.pile(237, 22, "??", "???"); b.foe(243, 22, Enemy.PLANT, 0, 0); b.box(241, 18, "???"); b.lay(226, 22, 4, 2);

        // 5. controvento: qui i semi tornano indietro, e non si può aspettare
        b.seed(251, 21, -1.4f, 0.9f, 2.4f); b.box(256, 21, "???"); b.seed(262, 21, -1.4f, 0.9f, 2.4f); b.box(267, 20, "???"); b.seed(273, 20, -1.4f, 0.9f, 2.4f); b.gem(252, 18.4f); b.gem(254, 18f); b.gem(263, 18.4f); b.gem(265, 18f); b.gem(274, 17.4f); b.bee(264, 15.5f, 254, 273);
        b.land(279, 23, 10); b.lay(281, 23, 2, 1); b.pile(285, 23, "??", "??"); b.down(289, 23, 7); for (int i = 0; i < 3; i++) b.gem(290 + 2 * i, 23.0f + 2 * i); b.land(296, R, 9); b.foe(300, R, Enemy.HOG, 297, 303.5f);

        // 6. il lago: la fila lunga, un seme dopo l'altro, le casse per riprendere quota
        b.brook(305, 36, R); b.seed(307, R - 1, 1.7f, 1.0f, 2.4f); b.box(313.0f, R - 2, "???"); b.seed(318, R - 2, 1.7f, 1.0f, 2.4f); b.box(324.0f, R - 3, "???"); b.seed(329, R - 2, -1.2f, 0.9f, 2.4f); b.box(334.0f, R - 2, "???"); b.bee(320, R - 8, 310, 332);
        b.gem(308, R - 3.4f); b.gem(310, R - 3); b.gem(319, R - 4.4f); b.gem(321, R - 4); b.gem(330, R - 4.4f); b.box(338, R, "??");
        b.land(341, R, 25); b.lay(343, R, 3, 1); b.pile(348, R, "???", " ? ");
        b.clocks(R, 4, 10, 16, 29, 36, 50, 54, 64, 113, 128, 139, 345); b.clocks(38, 161, 169, 181, 200, 207); b.clocks(22, 224, 233, 240);
        b.bloom(4, 355);
        return b.gate(357, R);
    }
    void box(float c, int r, String s) { box((int) c, r, s); }

    // ================================================================== montagna

    /** Galleria scavata nella roccia: colonne x0..x1, righe y0..y1 vuote; dietro si vede la parete della tana. */
    void dig(int x0, int y0, int x1, int y1) { fill(x0, y0, x1, y1, Level.EMPTY); lv.hollows.add(new int[] {x0, y0, x1, y1, 1}); }
    /** Buca larga tre dalla riga r al pavimento f: ha un appoggio ogni tre righe, una volta di qua e una di là, così ci si scende e ci si risale. */
    void hole(int c, int r, int f) { lv.wells.add(new int[] {c, c + 2, r, f}); dig(c, r, c + 2, f - 1); for (int y = f - 3, k = 0; y > r + 1; y -= 3, k++) lv.set(k % 2 == 0 ? c + 2 : c, y, Level.STONE); }
    void fir(float x, int r, float h) { boolean n = r <= lv.snow; lv.decor.add(new float[] {n ? Img.NE_FIR : Img.MO_FIR, x, r - h + 0.06f, h * 300f / 460f, h, 0}); }
    void firs(int r, float h, int... at) { for (int c : at) if (lv.get(c, r) == Level.GROUND && lv.get(c, r - 1) != Level.GROUND && lv.inner(c, r - 1) == 0) fir(c + 0.5f - h * 0.326f, r, h * (0.85f + 0.06f * (c * 7 % 6))); }
    /** Cabina: un pianale di tronchi appeso alle funi, che va da un punto all'altro; top = riga a cui sono attaccate le funi. */
    void lift(float x0, float y0, float x1, float y1, float w, float phase, float period, float top) { lv.movers.add(new float[] {Sky2D.LINE, x0, y0, w, phase, x1, y1, period, Classic2D.LIFT, top}); }
    void planks(int c, int r, int n) { fill(c, r, c + n - 1, r, Level.CRUMBLE); }
    /** Sasso (o ghiacciolo) che si stacca quando si passa sotto. */
    void drop(float x, float y) { lv.enemies.add(new float[] {x + 0.1f, y, Enemy.CHESTNUT, 0, 0}); }

    /** Pozzo largo quattro fra due piani, coi ripiani di assi: da sotto ci si salta attraverso. rungs = righe dei ripiani, dall'alto, una volta a sinistra e una a destra. */
    void shaft(int c, int r, int f, int kind, int... rungs) { lv.wells.add(new int[] {c, c + 3, r, f}); fill(c, r, c + 3, f - 1, Level.EMPTY); lv.hollows.add(new int[] {c, r, c + 3, f - 1, kind}); for (int i = 0; i < rungs.length; i++) deck(i % 2 == 0 ? c : c + 2, rungs[i], 2, Classic2D.PLANK); }
    /** Stanza sotto terra: kind = parete di fondo (1 terra, 2 galleria, 3 cristalli, 4 ghiaccio). */
    void room(int x0, int y0, int x1, int y1, int kind) { fill(x0, y0, x1, y1, Level.EMPTY); lv.hollows.add(new int[] {x0, y0, x1, y1, kind}); }
    /** Roccia che scende dal soffitto, a gradini irregolari: larga n dalla colonna c, dalla riga y, profonda al massimo d. */
    void hang(int c, int y, int n, int d) { for (int i = 0; i < n; i++) { int e = Math.min(i, n - 1 - i), k = Math.min(d, 1 + e + ((c + i) * 7 % 3 == 0 ? 1 : 0)); fill(c + i, y, c + i, y + k - 1, Level.GROUND); } }
    /** Arredo: figura larga w e alta h coi piedi alla riga f (o appesa alla riga f, se h è negativa). */
    void prop(int img, float x, int f, float w, float h) { lv.decor.add(new float[] {img, x, h < 0 ? f - 0.05f : f - h + 0.05f, w, Math.abs(h), 0}); }

    /**
     * Tane e marmotte (79). La montagna ha tre piani: la cresta, il pascolo e, sotto, la città delle marmotte. Ogni stanza ha la sua cosa: la dispensa coi ripiani, la galleria dei massi che rotolano,
     * la grotta di cristallo, il lago nero coi suoi isolotti, la miniera col ponte marcio, il camino che risale fino in vetta. I pozzi uniscono i piani, e il quadro sta fermo su quello in cui si è.
     * Il gettone è sott'acqua: nel lago, dove le gemme portano contro la parete di sinistra, la parete non c'è; dietro c'è una stanzetta allagata.
     */
    private static Level burrows() {
        final int T = 11, S = 20, U = 33; Worlds2D b = new Worlds2D(79, 9, 362, 40, S); Level lv = b.lv; lv.frames = new int[] {3, 12, 25};
        b.land(0, S, 262);
        // 1. il pascolo; sotto, la dispensa: un labirinto di ripiani carichi di casse, con le marmotte di guardia
        b.lay(6, S, 3, 1); b.pile(12, S, "???", " ? "); b.foe(21, S, Enemy.BEETLE, 17, 26); b.lay(18, S, 4, 2);
        b.box(38, S - 4, "???"); b.foe(43, S, Enemy.HOG, 39, 49); b.lay(39, S, 4, 2); b.pile(51, S, "??", "???"); b.lay(56, S, 3, 1);
        b.room(28, 27, 65, U - 1, 1); b.shaft(30, S, U, 1, 23, 27, 31); b.shaft(60, S, U, 1, 23, 27, 31); b.hang(35, 27, 5, 2); b.hang(47, 27, 7, 3); b.fill(28, 31, 28, U - 1, Level.GROUND); b.fill(28, 32, 29, 32, Level.GROUND);
        b.deck(38, 30, 6, Classic2D.PLANK); b.box(39, 29, "????"); b.deck(53, 30, 5, Classic2D.PLANK); b.box(54, 29, "???"); b.box(54, 28, " ? "); b.fill(46, 32, 51, 32, Level.GROUND); b.lay(47, 32, 4, 1); b.foe(41, U, Enemy.BEETLE, 35, 45); b.lay(38, U, 3, 2); b.foe(56, U, Enemy.HOG, 52.5f, 59); b.lay(54, U, 3, 1.5f);
        b.prop(Img.MO_SHELF, 34.6f, U, 4.0f, 3.25f); b.prop(Img.MO_NUTS, 41.4f, U, 3.0f, 1.73f); b.prop(Img.MO_BED, 46.9f, 32, 3.7f, 1.6f); b.prop(Img.MO_NUTS, 56.6f, U, 2.6f, 1.5f); b.prop(Img.MO_LANTERN, 42.6f, 27, 2.6f, -3.03f); b.prop(Img.MO_LANTERN, 55.6f, 27, 2.6f, -3.03f); b.prop(Img.MO_ROOT, 40.2f, 27, 2.4f, -1.9f); b.prop(Img.MO_ROOT, 57.2f, 27, 2.0f, -1.6f);
        // 2. la prima montagna: in cresta le capre e i gracchi, dentro la galleria dove i massi rotolano: ci si scansa sui ripiani o si saltano
        b.up(70, S, 9); b.fill(79, T, 121, 39, Level.GROUND); b.down(122, T, 9);
        for (int x = 70; x <= 131; x++) for (int y = 14; y < S; y++) lv.set(x, y, Level.EMPTY); lv.hollows.add(new int[] {76, 14, 125, S - 1, 2});
        b.ledge(68, 17, 4); b.ledge(130, 17, 4); b.gem(69, 15.9f); b.gem(70, 15.9f);
        b.lay(80, T, 3, 1); b.foe(88, T, Enemy.ACORN, 84, 95); b.box(86, T - 4, "???"); b.lay(85, T, 4, 2); b.pile(96, T, "??", "??"); b.shaft(102, T, 14, 2); b.bee(100, 4.5f, 90, 112); b.foe(111, T, Enemy.HOG, 107.5f, 117); b.lay(109, T, 4, 2); b.pile(118, T, "???", " ? ");
        lv.rollers.add(new float[] {113, 79, S, 6.2f, 7.2f, 0f}); lv.rollers.add(new float[] {113, 79, S, 6.2f, 7.2f, 3.6f});
        b.deck(85, 17, 4, Classic2D.PLANK); b.box(86, 16, "??"); b.deck(93, 17, 4, Classic2D.PLANK); b.lay(94, 17, 2, 1); b.deck(102, 17, 4, Classic2D.PLANK); b.box(103, 16, "??"); b.lay(82, S, 2, 1); b.lay(90, S, 3, 1); b.lay(98, S, 3, 1); b.lay(107, S, 3, 1);
        for (int x : new int[] {80, 90, 107}) b.prop(Img.MO_TIMBER, x, S, 4.3f, 6.05f); b.prop(Img.MO_LANTERN, 86.7f, 14, 2.2f, -2.57f); b.prop(Img.MO_LANTERN, 98.6f, 14, 2.2f, -2.57f); b.prop(Img.MO_LANTERN, 114.6f, 14, 2.2f, -2.57f);
        // 3. dalla galleria un pozzo scende nella grotta di cristallo, che dà sul lago nero
        b.room(100, 26, 133, U - 1, 3); b.shaft(117, S, U, 3, 23, 27, 31); b.fill(100, 26, 101, 29, Level.GROUND); b.hang(105, 26, 6, 3); b.hang(123, 26, 6, 2); b.lay(119, U, 2, 1);
        b.foe(111, U, Enemy.ACORN, 105, 115.5f); b.lay(106, U, 4, 2); b.pile(101, U, "???", "???", "??"); b.fill(124, 31, 133, U, Level.GROUND); b.lay(125, 31, 3, 1); b.foe(129, 31, Enemy.BEETLE, 126, 133);
        b.prop(Img.MO_CRYSTALS, 104.2f, U, 3.6f, 2.77f); b.prop(Img.MO_CRYSTALS, 113.0f, U, 2.8f, 2.15f); b.prop(Img.MO_CRYSTALS, 129.6f, 31, 3.0f, 2.3f); b.prop(Img.MO_SHROOMS, 121.6f, U, 1.5f, 1.03f);
        // il lago: a cielo aperto in mezzo; di sopra lo si passa sulle assi e sulle casse, chi cade nuota
        b.fill(134, S, 183, 25, Level.GROUND); b.fill(134, 26, 172, 35, Level.EMPTY); b.fill(145, S, 168, 25, Level.EMPTY); lv.hollows.add(new int[] {134, 26, 144, 35, 3}); lv.hollows.add(new int[] {145, 34, 168, 35, 3}); lv.hollows.add(new int[] {169, 26, 172, 35, 3}); lv.tides.add(new float[] {134, 173, 33.4f, 33.4f, 9f, 0f}); b.hang(136, 26, 6, 2);
        b.lay(133, S, 3, 1); b.foe(139, S, Enemy.BEETLE, 135.5f, 144); b.planks(146, S, 4); b.box(152, S - 1, "???"); b.planks(157, S - 1, 3); b.box(162, S - 1, "???"); b.gem(147, 18.9f); b.gem(149, 18.9f); b.gem(158, 17.9f); b.gem(159, 17.9f); b.bee(156, 12.5f, 147, 167);
        b.fill(146, 32, 149, 39, Level.GROUND); b.lay(146, 32, 4, 1); b.fill(155, 31, 158, 39, Level.GROUND); b.box(155, 30, " ?? "); b.fill(164, 32, 167, 39, Level.GROUND); b.lay(164, 32, 4, 1); b.gem(151.5f, 30.5f); b.gem(152.5f, 30.5f); b.gem(160.5f, 30.3f); b.gem(161.5f, 30.3f);
        b.prop(Img.MO_CRYSTALS, 140.2f, 36, 3.4f, 2.6f);
        // il gettone: dal piede della parete di sinistra, sott'acqua, ogni tanto escono delle bollicine
        lv.bubbles.add(new float[] {134.25f, 35.6f});
        b.fill(116, 34, 133, 35, Level.FAKE_GROUND); lv.hollows.add(new int[] {116, 34, 133, 35, 3}); lv.tides.add(new float[] {116, 133, 33.4f, 33.4f, 9f, 0f}); lv.coin = new float[] {117.5f, 34.4f}; 
        // 4. la miniera abbandonata: il montacarichi, la pedana sopra i cardi, il ponte marcio, e il camino che risale fino in vetta
        b.fill(173, U, 262, 39, Level.GROUND); b.room(173, 27, 251, U - 1, 2); b.lay(174, U, 3, 1); b.shaft(182, S, U, 2); b.lift(182.3f, U, 182.3f, S, 3.4f, 0f, 9f, 9); b.gem(183, 28.5f); b.gem(184, 25.5f); b.gem(183, 22.5f); b.foe(190, U, Enemy.HOG, 187, 194); b.pile(178, U, "??", "??"); b.lay(188, U, 3, 1.5f);
        b.fill(196, U, 210, 35, Level.EMPTY); lv.hollows.add(new int[] {196, U, 210, 35, 2}); b.thorns(196, 36, 15); b.line(197, 32, 206, 32, 3.4f, 0f, 6.5f, 26); b.box(202, 28, "???"); b.gem(199, 29.6f); b.gem(208, 29.6f);
        b.lay(212, U, 3, 1); b.foe(215, U, Enemy.BEETLE, 212, 218); b.pile(219, U, "??", "???"); b.hang(216, 27, 6, 3); b.fill(224, U, 238, 35, Level.EMPTY); lv.hollows.add(new int[] {224, U, 238, 35, 2}); b.thorns(224, 36, 15); b.planks(224, U, 5); b.deck(230, 31, 3, Classic2D.PLANK); b.planks(234, U, 5); b.gem(225, 31.9f); b.gem(227, 31.9f); b.gem(231, 29.9f); b.gem(235, 31.9f); b.gem(237, 31.9f);
        b.foe(243, U, Enemy.ACORN, 240, 247); b.lay(240, U, 3, 1.5f); b.pile(250, U, "??", "??", "??");
        for (int x : new int[] {174, 188, 211, 240}) b.prop(Img.MO_TIMBER, x, U, 4.3f, 6.05f); b.prop(Img.MO_LANTERN, 179.4f, 27, 2.4f, -2.8f); b.prop(Img.MO_LANTERN, 193.0f, 27, 2.4f, -2.8f); b.prop(Img.MO_LANTERN, 224.4f, 27, 2.4f, -2.8f); b.prop(Img.MO_LANTERN, 236.4f, 27, 2.4f, -2.8f); b.prop(Img.MO_SHROOMS, 222.0f, U, 1.5f, 1.03f);
        // di sopra: il pascolo alto, a gradoni
        b.lay(170, S, 3, 1); b.pile(175, S, "??", "??"); b.lay(188, S, 3, 1); b.foe(194, S, Enemy.BEETLE, 189, 199); b.box(192, S - 4, "???"); b.fill(200, 17, 262, 26, Level.GROUND); b.lay(202, 17, 3, 1); b.pile(206, 17, "???", " ? "); b.foe(211, 17, Enemy.HOG, 209, 216.5f); b.ledge(213, 14, 3); b.lay(213, 14, 3, 1); b.fill(218, T, 262, 26, Level.GROUND);
        b.lay(220, T, 3, 1); b.foe(228, T, Enemy.ACORN, 224, 234); b.box(226, T - 4, "????"); b.lay(225, T, 4, 2); b.bee(233, 4.5f, 223, 242); b.pile(238, T, "???", "???"); b.lay(254, T, 3, 1);
        b.shaft(246, T, U, 2, 14, 17, 20, 23, 27, 31); b.gem(249, 28.9f); b.gem(247, 25.9f); b.gem(249, 21.9f); b.gem(247, 18.9f); b.gem(249, 15.9f); b.gem(247, 12.9f);
        // 5. la funivia
        b.fill(263, 0, 361, 39, Level.EMPTY); b.lift(264, T, 276, 9, 3.4f, 0f, 7f, 0); b.box(269, 5, "???"); b.fill(281, 10, 287, 39, Level.GROUND); b.lay(282, 10, 2, 1); b.pile(285, 10, "??"); b.lift(289, 10, 301, T, 3.4f, 0.5f, 7f, 0); b.box(294, 6, "???");
        // 6. giù per l'ultimo prato fino al portone
        b.fill(306, T, 315, 39, Level.GROUND); b.lay(308, T, 3, 1); b.pile(312, T, "??", "??"); b.down(316, T, 9); b.fill(325, S, 361, 39, Level.GROUND); for (int i = 0; i < 4; i++) b.gem(317.0f + 2 * i, 10.7f + 2 * i); b.lay(326, S, 3, 1); b.foe(334, S, Enemy.BEETLE, 330, 339); b.box(332, S - 4, "???"); b.lay(331, S, 4, 2); b.pile(342, S, "???", " ? ");
        b.firs(S, 3.6f, 3, 16, 28, 37, 50, 67, 136, 173, 180, 198); b.firs(T, 3.2f, 83, 91, 106, 116, 223, 236, 243, 258, 310); b.firs(17, 3.0f, 204); b.firs(S, 3.6f, 328, 340, 347); b.firs(10, 2.6f, 283);
        b.bloom(4, 350);
        return b.gate(353, S);
    }
    void line(float x0, float y0, float x1, float y1, float w, float phase, float per, float top) { lift(x0, y0, x1, y1, w, phase, per, top); }
    void thorns(int c, int r, int n) { for (int i = 0; i < n; i++) lv.thorns.add(new float[] {c + i, r - 1}); }

    /**
     * La parete (81). Si sale: quattro cenge una sopra l'altra, percorse una volta di qua e una volta di là. Chi cade atterra sulla cengia di sotto e riprende da lì. In basso prati e casse, poi le cabine, poi
     * la neve coi ghiaccioli, e in cima il portone.
     */
    private static Level face() {
        final int R = 122; Worlds2D b = new Worlds2D(81, 9, 132, 134, R); Level lv = b.lv; lv.snow = 62; lv.wells.add(new int[] {0, 14, 40, 56});
        // cengia 1, verso destra: il prato ai piedi della parete
        b.land(0, R, 132); b.lay(6, R, 3, 1); b.pile(12, R, "???", " ? "); b.foe(20, R, Enemy.BEETLE, 16, 26); b.lay(17, R, 4, 2); b.ledge(28, R - 4, 5); b.pile(29, R - 4, "???"); b.foe(33, R, Enemy.ACORN, 29, 38); b.lay(29, R, 3, 2); b.fill(40, R - 3, 52, R, Level.GROUND); b.lay(42, R - 3, 3, 1); b.foe(48, R - 3, Enemy.HOG, 45, 51); b.fill(53, R - 7, 62, R, Level.GROUND); b.pile(55, R - 7, "??", "??"); b.lay(58, R - 7, 3, 1);
        b.box(65, R - 7, "???"); b.box(70, R - 6, "???"); b.box(75, R - 5, "???"); b.bee(71, R - 12, 63, 78); b.pile(66, R, "??", "???"); b.lay(72, R, 4, 1); b.foe(79, R, Enemy.HOG, 75, 84); b.lay(80, R, 3, 1); b.pile(87, R, "???", "???"); b.foe(95, R, Enemy.BEETLE, 91, 100); b.lay(92, R, 4, 2); b.box(97, R - 4, "???");
        // il primo camino: due pareti coi ferri, dall'una all'altra fino alla cengia di sopra; a metà due nicchie. Il gettone: nella parete di destra, in alto, mancano dei ferri
        b.fill(110, 98, 117, 108, Level.GROUND); b.fill(112, 98, 117, R - 4, Level.GROUND); b.fill(123, 91, 131, R, Level.GROUND); lv.hollows.add(new int[] {112, R - 3, 122, R - 1, 2}); lv.hollows.add(new int[] {118, 99, 122, R - 4, 2}); b.lay(108, R, 3, 1);
        lv.flues.add(new int[] {118, 122, 104, R - 4}); lv.flues.add(new int[] {118, 122, 97, 100}); b.flueL(118, 101, 103); for (int k = 0; k < 6; k++) b.gem(k % 2 == 0 ? 121.6f : 118.4f, 116.6f - 3.0f * k);
        b.room(123, 108, 127, 110, 2); b.pile(125, 111, "???", "???"); b.room(114, 104, 117, 106, 2); b.pile(114, 107, "??", "??");
        b.fill(123, 101, 128, 103, Level.FAKE_GROUND); lv.hollows.add(new int[] {123, 101, 128, 103, 2}); lv.coin = new float[] {127.4f, 102.9f};
        // cengia 2, verso sinistra (riga 98): ponti di assi e massi che cadono
        final int A = 98; b.slab(84, A, 111, 105); b.lay(104, A, 3, 1); b.foe(98, A, Enemy.ACORN, 94, 103); b.pile(90, A, "??", "???"); b.lay(94, A, 4, 2); b.drop(87, A - 9); b.ledge(85, A - 10, 5); b.lay(85, A, 2, 1);
        b.planks(79, A, 4); b.box(74, A - 1, "???"); b.planks(69, A, 4); b.gem(80, A - 1.2f); b.gem(82, A - 1.2f); b.gem(70, A - 1.2f); b.gem(72, A - 1.2f); b.slab(44, A, 67, 106); b.lay(62, A, 3, 1); b.foe(56, A, Enemy.HOG, 52, 61); b.lay(53, A, 4, 2); b.ledge(48, A - 9, 14); b.drop(50, A - 8); b.drop(55, A - 8); b.drop(60, A - 8); b.pile(46, A, "??", "??");
        b.box(39, A, "???"); b.box(34, A - 1, "???"); b.box(29, A, "???"); b.bee(35, A - 6, 28, 43); b.slab(4, A, 26, 107); b.lay(21, A, 3, 1); b.foe(15, A, Enemy.BEETLE, 11, 20); b.lay(12, A, 4, 2); b.pile(6, A, "???", "???");
        // il secondo camino, a sinistra: i ferri ci sono a tratti, una volta di qua e una di là; dove la roccia è liscia si scivola
        b.fill(0, 74, 4, 107, Level.GROUND); b.fill(10, 77, 19, A - 4, Level.GROUND); lv.hollows.add(new int[] {5, 77, 9, A - 1, 2}); lv.hollows.add(new int[] {10, A - 3, 19, A - 1, 2});
        lv.flues.add(new int[] {5, 9, 91, A - 2}); b.flueL(5, 86, 90); b.flueR(9, 81, 85); lv.flues.add(new int[] {5, 9, 76, 80}); for (int k = 0; k < 6; k++) b.gem(k % 2 == 0 ? 8.6f : 5.4f, A - 5.4f - 2.9f * k); b.room(10, 84, 13, 86, 2); b.pile(11, 87, "???", "??");
        // cengia 3, verso destra (riga 77): cabine sopra i vuoti
        final int B = 77; b.slab(18, B, 36, 85); b.lay(20, B, 3, 1); b.foe(27, B, Enemy.BEETLE, 23, 32); b.lay(24, B, 4, 2); b.pile(33, B, "??", "??"); b.lift(38, B, 49, B - 3, 3.4f, 0f, 6.5f, B - 16); b.box(42, B - 7, "???"); b.slab(54, B - 3, 66, 83); b.lay(56, B - 3, 3, 1); b.foe(61, B - 3, Enemy.HOG, 57, 65); b.lift(68, B - 3, 79, B, 3.4f, 0.5f, 6.5f, B - 16); b.box(72, B - 8, "???"); b.bee(74, B - 11, 66, 84);
        b.slab(84, B, 112, 86); b.lay(86, B, 3, 1); b.foe(93, B, Enemy.ACORN, 89, 99); b.box(92, B - 4, "????"); b.pile(101, B, "???", "???"); b.foe(107, B, Enemy.BEETLE, 105, 111.5f); b.lay(105, B, 3, 2);
        // il terzo camino: tappi di casse da sfondare di testa, e i sassi che si staccano dall'alto
        b.fill(113, 56, 119, 66, Level.GROUND); b.fill(115, 56, 119, B - 4, Level.GROUND); b.fill(125, 50, 131, 87, Level.GROUND); b.fill(113, B, 124, 87, Level.GROUND); lv.hollows.add(new int[] {115, B - 3, 124, B - 1, 2}); lv.hollows.add(new int[] {120, 57, 124, B - 4, 2}); lv.flues.add(new int[] {120, 124, 54, B - 4}); b.box(120, 68, "????"); b.box(121, 62, "????");
        b.gem(123.6f, 71.4f); b.gem(120.4f, 65.6f); b.gem(123.6f, 59.6f); b.gem(120.4f, 57.6f); b.room(125, 64, 128, 66, 2); b.pile(126, 67, "???", "???");
        // cengia 4, verso sinistra (riga 56): la neve. Cornici che cedono e ghiaccioli
        final int D = 56; b.slab(92, D, 118, 63); b.lay(112, D, 3, 1); b.foe(106, D, Enemy.HOG, 102, 111); b.ledge(96, D - 9, 12); b.drop(98, D - 8); b.drop(102, D - 8); b.drop(106, D - 8); b.lay(101, D, 4, 2); b.pile(94, D, "??", "??");
        b.planks(86, D, 5); b.planks(79, D - 1, 5); b.gem(87, D - 1.2f); b.gem(89, D - 1.2f); b.gem(80, D - 2.2f); b.gem(82, D - 2.2f); b.box(74, D - 1, "???"); b.slab(48, D, 72, 64); b.lay(68, D, 3, 1); b.foe(62, D, Enemy.ACORN, 58, 67); b.box(60, D - 4, "???"); b.lay(58, D, 4, 2); b.ledge(49, D - 9, 7); b.drop(51, D - 8); b.drop(54, D - 8); b.pile(50, D, "???");
        b.planks(41, D, 5); b.box(36, D - 1, "???"); b.planks(30, D, 5); b.gem(42, D - 1.2f); b.gem(44, D - 1.2f); b.gem(31, D - 1.2f); b.gem(33, D - 1.2f); b.bee(37, D - 7, 29, 46); b.slab(6, D, 28, 65); b.lay(23, D, 3, 1); b.foe(17, D, Enemy.HOG, 13, 22); b.pile(9, D, "???", "???"); b.lay(13, D, 4, 2);
        // l'ultima salita: due cabine e le cornici, fino alla cima
        b.lift(1, D - 1, 1, D - 13, 3.4f, 0f, 7f, D - 22); b.box(1, D - 17, "???"); b.ledge(7, D - 13, 6); b.pile(8, D - 13, "??"); b.planks(15, D - 15, 4); b.ledge(21, D - 17, 6); b.lay(22, D - 17, 3, 1); b.planks(29, D - 19, 4); b.ledge(35, D - 21, 6); b.pile(36, D - 21, "??", "??"); b.lift(43, D - 21, 54, D - 27, 3.4f, 0f, 7f, D - 38); b.box(48, D - 30, "???"); b.gem(16, D - 16.2f); b.gem(30, D - 20.2f);
        b.fill(59, D - 28, 131, D - 22, Level.GROUND); b.under(59, D - 21, 131); b.lay(61, D - 28, 3, 1); b.foe(69, D - 28, Enemy.ACORN, 65, 74); b.lay(66, D - 28, 4, 2); b.pile(76, D - 28, "???", "???"); for (int i = 0; i < 6; i++) { b.fill(82 + i, D - 28 - i, 82 + i, D - 22, Level.GROUND); lv.set(82 + i, D - 29 - i, Level.SLOPE_UP); } b.fill(88, D - 34, 131, D - 22, Level.GROUND); b.lay(90, D - 34, 3, 1); b.foe(98, D - 34, Enemy.HOG, 94, 103); b.lay(95, D - 34, 4, 2); b.pile(106, D - 34, "????", " ?? "); b.lay(112, D - 34, 3, 1);
        b.firs(R, 3.8f, 4, 15, 38, 64, 86, 102, 124); b.firs(A, 3.2f, 107, 92, 64, 24, 10); b.firs(B, 3.2f, 20, 31, 88, 104); b.firs(D, 3.4f, 115, 100, 70, 56, 26, 12); b.firs(D - 28, 3.2f, 62, 74); b.firs(D - 34, 3.6f, 92, 104, 111);
        b.bloom(4, 130);
        return b.gate(121, D - 34);
    }
    /** Tratto coi ferri solo sulla parete di sinistra (colonna x) o solo su quella di destra. */
    void flueL(int x, int y0, int y1) { lv.flues.add(new int[] {x, x, y0, y1}); }
    void flueR(int x, int y0, int y1) { lv.flues.add(new int[] {x, x, y0, y1}); }

    /** Cengia: un lastrone di roccia da x0 a x1, con la cima alla riga r e il fondo irregolare. */
    void slab(int x0, int r, int x1, int y1) { for (int x = x0; x <= x1; x++) { int e = Math.min(x - x0, x1 - x), d = y1 - r, n = Math.min(d, 2 + e * 2 + (x * 5 % 3)); fill(x, r, x, r + n - 1, Level.GROUND); } }
    void under(int x0, int y, int x1) { for (int x = x0; x <= x1; x++) { int e = x - x0; fill(x, y, x, y + Math.min(5, e / 2) + (x * 5 % 3) - 1, Level.GROUND); } }

    /** Ago di ghiaccio appeso alla riga y (la prima vuota sotto il soffitto), colonne c e c + 1; reach = da quante colonne di distanza si stacca. Lungo quattro: piantato, fa un gradino di tre. */
    void needle(int c, int y, float reach) { lv.needles.add(new float[] {c, y, 4f, reach, 0f, 0f, y}); }
    void thin(int c, int r, int n, int deep) { fill(c, r, c + n - 1, r + deep - 1, Level.THIN); }
    /** Arco di roccia a cui è appeso un ago: due piedi non servono, sporge dalla parete di sinistra o sta in aria come un lastrone gelato. */
    void eave(int c, int r, int n) { for (int i = 0; i < n; i++) { int e = Math.min(i, n - 1 - i); fill(c + i, r - Math.min(2, e + 1) + 1, c + i, r, Level.GROUND); } }

    /**
     * Aghi di ghiaccio (83). Dentro il ghiacciaio gli aghi appesi si staccano quando ci si passa sotto, si piantano nella neve con la punta e restano lì: larghi in cima, fanno da gradino per salire dove non
     * si arriva, da pali per passare i crepacci, da maglio per sfondare il ghiaccio sottile e aprire la strada di sotto; e schiacciano chi c'è sotto. Tre piani come in montagna: la cresta, le gallerie, il fondo.
     * Il gettone: nel fondo, dalla parte opposta a quella dove si va, un ago solo, senza niente da raggiungere; sotto, la neve ha una crepa.
     */
    private static Level cornices() {
        final int T = 11, S = 20, U = 33; Worlds2D b = new Worlds2D(83, 9, 346, 40, S); Level lv = b.lv; lv.snow = 99; lv.frames = new int[] {3, 12, 25};
        b.land(0, S, 346);
        // 1. il primo ago: si pianta davanti a un muro troppo alto, e ci si sale
        b.lay(6, S, 3, 1); b.pile(12, S, "???", " ? "); b.foe(20, S, Enemy.ACORN, 16, 25); b.lay(17, S, 4, 2);
        b.eave(27, 12, 6); b.needle(29, 13, 0.6f); b.fill(34, 14, 46, 39, Level.GROUND); b.lay(36, 14, 3, 1); b.pile(41, 14, "??", "??"); b.lay(44, 14, 2, 1); b.gem(30, 15.4f);
        // 2. la bocca del ghiacciaio: due crepacci troppo larghi, e gli aghi che ci cadono dentro uno dopo l'altro
        b.fill(47, 9, 176, 12, Level.GROUND); b.fill(47, 10, 48, 12, Level.EMPTY); b.room(47, 13, 170, S - 1, 4); b.lay(48, S, 3, 1); b.foe(54, S, Enemy.HOG, 50, 58);
        b.fill(60, S, 70, 22, Level.EMPTY); lv.hollows.add(new int[] {60, S, 70, 22, 4}); b.thorns(60, 23, 11); b.needle(64, 13, 5.2f); b.gem(65, 18.4f); b.gem(62, 17.6f); b.gem(68, 17.6f);
        b.lay(72, S, 3, 1); b.pile(75, S, "??", "??"); b.fill(79, S, 99, 22, Level.EMPTY); lv.hollows.add(new int[] {79, S, 99, 22, 4}); b.thorns(79, 23, 21); b.needle(83, 13, 5.2f); b.needle(89, 13, 5.2f); b.needle(95, 13, 5.2f); for (int i = 0; i < 3; i++) { b.gem(84 + 6 * i, 18.4f); b.gem(81 + 6 * i, 17.4f); }
        // 3. il ghiaccio sottile: l'ago lo sfonda e apre il pozzo per il fondo. Oppure si tira dritto
        b.lay(101, S, 2, 1); b.foe(105, S, Enemy.BEETLE, 102, 109); b.fill(100, S, 170, 24, Level.GROUND); b.thin(112, S, 6, 2); b.fill(112, 22, 117, 26, Level.EMPTY); lv.wells.add(new int[] {112, 117, S, U}); lv.hollows.add(new int[] {112, S, 117, 26, 4}); b.needle(114, 13, 0.2f); b.lay(110, S, 2, 1); b.lay(118, S, 2, 1);
        // di qua: la galleria dei guardiani, uno per ago, e il gradone che dà sulla cresta
        b.foe(127, S, Enemy.HOG, 123, 131); b.needle(126, 13, 1.2f); b.lay(123, S, 4, 2); b.pile(133, S, "???", "???"); b.foe(142, S, Enemy.ACORN, 138, 147); b.needle(139, 13, 0.8f); b.needle(144, 13, 0.8f); b.lay(138, S, 4, 2.4f); b.hang(130, 13, 5, 2); b.hang(149, 13, 6, 3);
        b.fill(150, S, 160, 22, Level.EMPTY); lv.hollows.add(new int[] {150, S, 160, 22, 4}); b.thorns(150, 23, 11); b.planks(150, S, 4); b.planks(157, S - 1, 4); b.gem(151, 18.8f); b.gem(158, 17.8f); b.gem(155, 16.9f); b.lay(162, S, 3, 1); b.pile(166, S, "??", "??");
        // il fondo: grotte azzurre. A sinistra non si va da nessuna parte...
        b.room(92, 27, 214, U - 1, 4); b.fill(92, 27, 93, 30, Level.GROUND); b.deck(112, 30, 2, Classic2D.PLANK); b.deck(116, 27, 2, Classic2D.PLANK); b.deck(112, 24, 2, Classic2D.PLANK); b.hang(103, 27, 7, 3); b.lay(106, U, 3, 1.5f); b.foe(107, U, Enemy.BEETLE, 104, 110);
        b.thin(95, U, 4, 1); b.fill(95, 34, 104, 35, Level.FAKE_GROUND); lv.hollows.add(new int[] {95, U, 104, 35, 4}); b.needle(96, 27, 0.2f); lv.coin = new float[] {103.2f, 34.9f};
        // ... a destra gli aghi vanno fatti cadere nel punto giusto: le mensole di casse stanno in alto, e il lago gelato non ha ponte
        b.foe(124, U, Enemy.HOG, 120, 129); b.needle(123, 27, 1f); b.lay(120, U, 4, 2); b.fill(132, 27, 141, 28, Level.EMPTY); b.fill(136, 27, 142, U - 1, Level.GROUND); b.fill(136, 24, 142, 26, Level.EMPTY); lv.hollows.add(new int[] {130, 24, 146, 26, 4}); b.fill(130, 24, 146, 26, Level.EMPTY); b.needle(132, 27, 0.4f); b.fill(130, 26, 133, 26, Level.GROUND); b.pile(138, 27, "???", "???"); b.lay(136, 27, 2, 1);
        b.fill(148, U, 176, 35, Level.EMPTY); lv.hollows.add(new int[] {148, U, 176, 35, 4}); b.thorns(148, 36, 29); b.lay(144, U, 2, 1);
        for (int i = 0; i < 4; i++) b.needle(152 + 6 * i, 27, 5.2f); for (int i = 0; i < 4; i++) { b.gem(153 + 6 * i, 31.4f); if (i > 0) b.gem(150 + 6 * i, 30.4f); } b.bee(163, 29.0f, 158, 170);
        b.lay(178, U, 3, 1); b.pile(182, U, "???", "???"); b.foe(190, U, Enemy.ACORN, 186, 195); b.needle(188, 27, 0.8f); b.lay(186, U, 4, 2); b.pile(198, U, "??", "???"); b.hang(193, 27, 6, 3); b.prop(Img.MO_CRYSTALS, 101.2f, U, 2.4f, 1.85f); b.prop(Img.MO_CRYSTALS, 179.6f, U, 3.2f, 2.46f); b.prop(Img.MO_CRYSTALS, 201.0f, U, 3.0f, 2.3f);
        // il camino che dal fondo riporta su, alle gallerie e alla cresta
        b.shaft(208, T, U, 4, 14, 17, 20, 23, 27, 30); b.gem(211, 28.9f); b.gem(209, 25.9f); b.gem(211, 21.9f); b.gem(209, 18.9f); b.gem(211, 15.9f); b.gem(209, 12.9f);
        // 4. dalle gallerie si esce sul nevaio: due muri, due aghi, e si è in cresta
        b.fill(171, 0, 176, 12, Level.EMPTY); b.fill(171, 13, 190, S - 1, Level.EMPTY); b.fill(168, 9, 176, 12, Level.EMPTY); b.lay(172, S, 3, 1); b.eave(178, 12, 6); b.needle(180, 13, 0.6f); b.fill(185, 14, 345, 26, Level.GROUND); b.shaft(208, T, U, 4, 14, 17, 20, 23, 27, 30); b.fill(196, T, 345, 26, Level.GROUND); b.shaft(208, T, U, 4, 14, 17, 20, 23, 27, 30);
        b.lay(186, 14, 3, 1); b.foe(191, 14, Enemy.HOG, 188, 195); b.lay(198, T, 3, 1); b.pile(203, T, "??", "??");
        // 5. la cresta: cornici che cedono sul vuoto, il gracchio, e gli archi con gli aghi sopra i crepacci
        b.lay(214, T, 3, 1); b.foe(220, T, Enemy.ACORN, 216, 225); b.box(219, T - 4, "???"); b.fill(228, T, 262, 39, Level.EMPTY); b.planks(228, T, 5); b.planks(235, T - 1, 4); b.box(241, T - 1, "???"); b.planks(246, T - 2, 5); b.planks(253, T - 1, 4); b.box(258, T - 1, "???"); b.gem(229, 9.8f); b.gem(231, 9.8f); b.gem(236, 8.8f); b.gem(247, 7.8f); b.gem(249, 7.8f); b.gem(254, 8.8f); b.bee(244, 5.4f, 236, 254);
        b.fill(263, T, 272, 39, Level.GROUND); b.lay(264, T, 3, 1); b.foe(269, T, Enemy.BEETLE, 266, 272); b.fill(273, T, 299, 39, Level.EMPTY); b.fill(273, 14, 299, 39, Level.GROUND); b.thorns(273, 14, 27);
        b.fill(276, 0, 297, 1, Level.GROUND); for (int i = 0; i < 4; i++) { b.eave(275 + 6 * i, 3, 6); b.needle(277 + 6 * i, 4, 5.2f); b.gem(278 + 6 * i, 9.8f); if (i > 0) b.gem(275 + 6 * i, 8.8f); }
        b.fill(300, T, 345, 39, Level.GROUND); b.lay(302, T, 3, 1); b.foe(309, T, Enemy.HOG, 305, 314); b.box(307, T - 4, "???"); b.lay(306, T, 4, 2); b.pile(317, T, "???", "???"); b.lay(321, T, 3, 1); b.foe(326, T, Enemy.ACORN, 323, 330);
        b.firs(S, 3.6f, 3, 16, 24); b.firs(14, 3.2f, 38, 193); b.firs(T, 3.2f, 52, 70, 88, 110, 134, 158, 201, 217, 225, 265, 303, 314, 324, 331); b.firs(S, 3.2f, 173);
        return b.gate(337, T);
    }
}
