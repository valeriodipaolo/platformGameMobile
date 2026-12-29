package com.valeriodipaolo.platformgame.core;

/** I livelli 2D dell'isola (86, 87), del deserto (90, 92) e della fabbrica (94, 95), con gli attrezzi di Worlds2D. Ognuno ha la sua macchina: la marea, le liane, le sabbie, i pestelli, i nastri, le gru. */
final class Exotic2D extends Worlds2D {
    private Exotic2D(int id, int theme, int w, int h, int row) { super(id, theme, w, h, row); }

    static boolean has(int id) { return id == 86 || id == 87 || id == 90 || id == 92 || id == 94 || id == 95; }

    static Level build(int id) {
        switch (id) {
            case 86: return tide();
            case 87: return vines();
            case 90: return sands();
            case 92: return pyramid();
            case 94: return line();
            default: return cranes();
        }
    }

    // ------------------------------------------------------------------ attrezzi

    /** Palma su cui si sale: il ciuffo, largo tre, alla riga r; il piede alla riga foot. */
    private void palm(int c, int r, int foot) { fill(c, r, c + 2, r, Level.CLOUD); lv.decks.add(new int[] {c, r, 3, Classic2D.PALM, foot - r}); }
    private void image(int img, float x, int foot, float w, float h, boolean flip) { lv.decor.add(new float[] {img, x, foot - h + 0.06f, w, h, flip ? 1 : 0}); }
    private void cactus(int r, int... at) { for (int c : at) if (lv.get(c, r) == Level.GROUND && lv.get(c, r - 1) == Level.EMPTY) image(Img.DE_CACTUS, c - 0.7f, r, 1.9f + 0.3f * (c % 3), 3.07f + 0.48f * (c % 3), c % 2 == 0); }
    private void lamps(int r, int... at) { for (int c : at) if (lv.solid(c, r)) image(Img.FA_LAMP, c - 0.7f, r, 1.52f, 4.0f, c % 2 == 0); }
    /** Zona di marea: dalla colonna a alla b il pelo dell'acqua va dalla riga low alla high. */
    private float[] sea(int a, int b, float low, float high, float per, float phase) { float[] t = {a, b + 1, low, high, per, phase}; lv.tides.add(t); return t; }
    private void raft(float x, float rest, float w, float[] t) { lv.movers.add(new float[] {Sky2D.FLOAT, x, rest, w, 0, t[2], t[3], t[4], 0, t[5]}); }
    /** Pestello (o pressa) largo tre: il fondo va dalla riga r - high alla riga r. */
    private void press(int c, int r, float high, float per, float phase) { lv.presses.add(new float[] {c, 3f, r - high, r - 0.02f, per, phase, 3f}); }
    private void quick(int c, int r, int n, int deep) { fill(c, r, c + n - 1, r + deep - 1, Level.QUICK); }
    private void gust(int a, int b, float per, float phase, float v) { lv.gusts.add(new float[] {a, b, per, phase, v}); }
    private void belt(int c, int r, int n, float v) { lv.belts.add(new float[] {c, c + n - 1, r, v}); }
    /** Nastro sospeso: è lui stesso il pavimento. */
    private void track(int c, int r, int n, float v) { fill(c, r, c + n - 1, r, Level.CLOUD); lv.decks.add(new int[] {c, r, n, Classic2D.STEEL}); belt(c, r, n, v); }
    private void walk(int c, int r, int n) { fill(c, r, c + n - 1, r, Level.CLOUD); lv.decks.add(new int[] {c, r, n, Classic2D.STEEL}); }
    private void crane(float x0, float x1, float rail, float drop, float per, float phase) { lv.magnets.add(new float[] {x0, x1, rail, per, phase, drop}); }
    private void beam(int c, int top, int bottom, float per, float phase) { lv.beams.add(new float[] {c, top, bottom, per, phase}); }
    private void vine(float x, float top, float len, float amp, float per, float phase) { lv.ropes.add(new float[] {x, top, len, amp, per, phase}); }
    private void line(float x0, float y0, float x1, float y1, float w, float phase, float per, float top) { lv.movers.add(new float[] {Sky2D.LINE, x0, y0, w, phase, x1, y1, per, Classic2D.LIFT, top}); }
    /** Stanza scavata, con la parete di fondo. */
    private void room(int x0, int y0, int x1, int y1) { fill(x0, y0, x1, y1, Level.EMPTY); lv.hollows.add(new int[] {x0, y0, x1, y1, 1}); }
    private void spikes(int c, int r, int n) { for (int i = 0; i < n; i++) lv.thorns.add(new float[] {c + i, r - 1}); }

    // ================================================================== isola

    /**
     * La marea (86). L'acqua sale e scende: con la bassa si cammina sul fondo e si entra nelle grotte, con l'alta si nuota e le zattere portano in alto. Ogni bacino si può fare in due modi.
     * Il gettone è in una grotta del fondale: la parete da cui entra ed esce il granchio non è una parete.
     */
    private static Level tide() {
        final int R = 22; Exotic2D b = new Exotic2D(86, 6, 366, 42, R); Level lv = b.lv;
        // 1. la spiaggia, e la prima pozza: si vede l'acqua salire
        b.land(0, R, 38); b.lay(6, R, 3, 1); b.pile(12, R, "???", " ? "); b.foe(21, R, Enemy.BEETLE, 17, 27); b.lay(18, R, 4, 2); b.palm(29, 18, R); b.lay(29, 18, 3, 1); b.down(38, R, 7); b.land(45, 29, 30); b.fill(75, R, 96, 41, Level.GROUND);
        float[] t1 = b.sea(38, 74, 29.8f, 22.9f, 13f, 0f); b.lay(46, 29, 4, 1); b.foe(54, 29, Enemy.BEETLE, 50, 59); b.pile(51, 29, "??", "??"); b.lay(56, 29, 4, 1); b.fill(62, 26, 64, 41, Level.GROUND); b.lay(62, 26, 3, 1); b.raft(69, 28.8f, 3.6f, t1); b.gem(66, 25); b.gem(67, 23.5f); b.gem(73, 22.5f);
        // 2. il promontorio
        b.lay(77, R, 3, 1); b.foe(85, R, Enemy.HOG, 81, 91); b.pile(88, R, "??", "??"); b.palm(82, 18, R); b.pile(82, 18, " ? "); b.lay(92, R, 3, 1);
        // 3. il porto: sopra il molo che cede e le casse, sotto il fondale con la grotta
        b.land(97, 32, 56); b.fill(153, R, 176, 41, Level.GROUND); float[] t2 = b.sea(97, 152, 32.6f, 23.0f, 14f, 0.45f);
        b.planks(98, R, 5); b.box(105, R, "???"); b.planks(110, R, 5); b.box(117, R - 1, "???"); b.palm(122, 20, 32); b.lay(122, 20, 3, 1); b.box(127, R - 1, "???"); b.planks(132, R, 5); b.box(139, R, "???"); b.planks(144, R, 5); b.bee(121, 14.5f, 112, 134); b.gem(100, 20.8f); b.gem(112, 20.8f); b.gem(134, 20.8f); b.gem(146, 20.8f);
        b.lay(99, 32, 4, 1); b.pile(104, 32, "??", "??"); b.foe(110, 32, Enemy.BEETLE, 107, 115); b.fill(116, 29, 120, 41, Level.GROUND); b.lay(117, 29, 3, 1); b.lay(126, 32, 4, 1); b.fill(131, 26, 134, 41, Level.GROUND); b.lay(131, 26, 3, 1); b.spikes(136, 32, 4); b.box(136, 29, "????"); b.lay(141, 32, 4, 1); b.raft(148, 31.6f, 3.6f, t2);
        // la grotta: sotto il promontorio, dietro una parete che non c'è; il granchio fa avanti e indietro
        b.room(85, 30, 95, 31); b.fill(85, 30, 96, 31, Level.FAKE_GROUND); b.fill(85, 32, 97, 32, Level.GROUND); lv.coin = new float[] {86.5f, 30.9f}; b.lay(88, 32, 3, 1); b.foe(99, 32, Enemy.BEETLE, 92, 103);
        // 4. l'isola delle palme: di ciuffo in ciuffo sopra gli spuntoni
        b.lay(155, R, 3, 1); b.pile(161, R, "??", "???"); b.foe(168, R, Enemy.ACORN, 165, 174); b.lay(166, R, 4, 2); b.land(177, 27, 47); b.spikes(180, 27, 40); b.palm(180, 21, 27); b.lay(180, 21, 3, 1); b.box(186, 20, "???"); b.palm(192, 18, 27); b.lay(192, 18, 3, 1); b.bee(196, 13.5f, 184, 210); b.box(198, 18, "???"); b.palm(204, 19, 27); b.pile(204, 19, "???"); b.box(210, 20, "???"); b.palm(216, 22, 27); b.lay(216, 22, 3, 1); b.ledge(178, 25, 2); b.ledge(221, 25, 3);
        b.fill(224, R, 243, 41, Level.GROUND); b.lay(226, R, 3, 1); b.foe(234, R, Enemy.HOG, 230, 240); b.box(232, R - 4, "????"); b.lay(230, R, 4, 2);
        // 5. il tempio allagato: con la bassa si corre sotto i pestelli, con l'alta ci si nuota sopra
        b.land(244, 33, 60); b.fill(304, R, 365, 41, Level.GROUND); float[] t3 = b.sea(244, 303, 33.6f, 23.0f, 15f, 0.2f); b.raft(245.5f, 32.6f, 3.6f, t3); b.fill(251, 30, 253, 41, Level.GROUND); b.lay(251, 30, 3, 1);
        for (int i = 0; i < 3; i++) { b.deck(256 + 10 * i, 24, 7, Classic2D.LOG); b.press(258 + 10 * i, 33, 4.2f, 3.4f, 0.33f * i); b.lay(262 + 10 * i, 33, 4, 1); } b.foe(286, 33, Enemy.BEETLE, 283, 291); b.pile(292, 33, "???", "???"); b.fill(296, 28, 298, 41, Level.GROUND); b.lay(296, 28, 3, 1); b.raft(299.6f, 32.6f, 3.6f, t3); b.box(256, R, "???"); b.box(262, R - 1, "???"); b.box(268, R, "???"); b.box(274, R - 1, "???"); b.box(280, R, "???"); b.box(286, R - 1, "???"); b.box(292, R, "???"); b.bee(276, 14.5f, 262, 290);
        // 6. l'ultima spiaggia
        b.lay(306, R, 3, 1); b.foe(314, R, Enemy.ACORN, 310, 320); b.pile(322, R, "???", "???"); b.lay(326, R, 3, 1); b.palm(331, 18, R); b.pile(331, 18, "???"); b.foe(337, R, Enemy.BEETLE, 333, 342); b.lay(334, R, 4, 2); b.pile(345, R, "???", " ? ");
        b.bloom(4, 350);
        return b.gate(357, R);
    }

    /**
     * Di liana in liana (87). Le liane oscillano sopra i burroni: ci si aggrappa passandoci accanto e si salta quando vanno dalla parte giusta. Sotto c'è il tempio coi pestelli: due strade, tre incroci.
     * Il gettone: la prima liana, quando va all'indietro, passa accanto a una mensola che da terra non si vede.
     */
    private static Level vines() {
        final int R = 26; Exotic2D b = new Exotic2D(87, 6, 368, 50, R); Level lv = b.lv;
        b.land(0, R, 38); b.lay(6, R, 3, 1); b.pile(12, R, "??", "??"); b.foe(21, R, Enemy.ACORN, 17, 27); b.lay(18, R, 4, 2); b.lay(31, R, 4, 1);
        // 1. la prima liana, sopra gli spuntoni; in alto a sinistra la mensola del segreto
        b.land(38, 34, 12); b.spikes(39, 34, 10); b.ledge(38, 31, 1); b.deck(36, 13, 16, Classic2D.LOG); b.vine(44, 13.6f, 9.6f, 0.62f, 2.8f, 0f); b.gem(43.5f, 21.4f); b.gem(47.5f, 20.4f); b.fill(25, 16, 34, 17, Level.STONE); lv.coin = new float[] {27.5f, 14.9f}; b.lay(30, 16, 3, 1);
        b.fill(50, R, 66, 49, Level.GROUND); b.lay(52, R, 3, 1); b.foe(59, R, Enemy.HOG, 55, 64); b.pile(62, R, "??", "??");
        // 2. due liane di fila, e casse in mezzo per chi arriva corto
        b.brook(67, 26, R); b.deck(66, 13, 28, Classic2D.LOG); b.vine(73, 13.6f, 9.6f, 0.62f, 2.8f, 0f); b.vine(86, 13.6f, 9.6f, 0.62f, 2.8f, 0.5f); b.box(70, R, "???"); b.box(78, R, "???"); b.box(86, R, "???"); b.gem(72.5f, 21.6f); b.gem(79, 20.4f); b.gem(80, 20.4f); b.gem(85.5f, 21.6f); b.bee(80, 16.5f, 70, 91);
        b.fill(93, R, 106, 49, Level.GROUND); b.lay(95, R, 3, 1); b.foe(101, R, Enemy.BEETLE, 98, 105.5f);
        // 3. il bivio: sotto il tempio, sopra le liane e i ciuffi delle palme, sul tetto
        b.fill(107, 30, 206, 49, Level.STONE); b.fill(107, R, 206, 29, Level.EMPTY); b.fill(107, 30, 206, 31, Level.STONE); b.room(107, 32, 206, 38); b.fill(107, 39, 206, 49, Level.STONE); for (int i = 0; i < 4; i++) b.fill(107 + 3 * i, 27 + 3 * i, 109 + 3 * i, 49, Level.STONE); b.fill(107, R, 109, 26, Level.STONE); b.room(110, 27, 121, 38); for (int i = 0; i < 5; i++) b.fill(107 + 3 * i, 27 + 3 * i, 109 + 3 * i, 49, Level.STONE); b.fill(119, 39, 121, 49, Level.STONE); b.fill(110, 27, 121, 29, Level.EMPTY);
        b.press(127, 39, 4.4f, 3.4f, 0f); b.lay(124, 39, 2, 1); b.lay(131, 39, 3, 1); b.foe(138, 39, Enemy.BEETLE, 134, 142); b.pile(143, 39, "??", "??"); b.press(148, 39, 4.4f, 3.0f, 0.3f); b.press(152, 39, 4.4f, 3.0f, 0.65f); b.lay(156, 39, 3, 1); b.spikes(161, 39, 6); b.box(161, 36, "???"); b.box(165, 36, "??"); b.foe(172, 39, Enemy.HOG, 169, 177); b.lay(169, 39, 4, 2); b.press(180, 39, 4.4f, 2.8f, 0f); b.press(184, 39, 4.4f, 2.8f, 0.33f); b.press(188, 39, 4.4f, 2.8f, 0.66f); b.lay(192, 39, 3, 1); b.pile(196, 39, "??", "??");
        for (int i = 0; i < 4; i++) b.fill(200 + 2 * i, 36 - 3 * i, 206, 49, Level.STONE); b.fill(200, 27, 206, 29, Level.EMPTY); b.fill(200, 30, 203, 31, Level.EMPTY); lv.hollows.add(new int[] {200, 30, 205, 31, 1});
        b.deck(112, 17, 38, Classic2D.LOG); b.vine(118, 17.6f, 7.6f, 0.66f, 2.6f, 0f); b.vine(130, 17.6f, 7.6f, 0.66f, 2.6f, 0.5f); b.vine(142, 17.6f, 7.6f, 0.66f, 2.6f, 0f); b.gem(117.5f, 23.9f); b.gem(124, 22.7f); b.gem(129.5f, 23.9f); b.gem(136, 22.7f); b.gem(141.5f, 23.9f); b.bee(134, 20f, 122, 148);
        b.palm(152, 24, 30); b.lay(152, 24, 3, 1); b.box(158, 23, "???"); b.palm(164, 21, 30); b.pile(164, 21, "???"); b.box(170, 20, "???"); b.palm(176, 21, 30); b.lay(176, 21, 3, 1); b.box(182, 22, "???"); b.palm(188, 24, 30); b.pile(188, 24, "???"); b.foe(160, 30, Enemy.ACORN, 154, 168); b.lay(155, 30, 4, 2); b.foe(180, 30, Enemy.HOG, 174, 188); b.lay(172, 30, 4, 2); b.lay(192, 30, 4, 1);
        // 4. l'altopiano, poi il burrone grande: tre liane e un albero
        b.fill(207, R, 226, 49, Level.GROUND); b.lay(209, R, 3, 1); b.foe(216, R, Enemy.ACORN, 212, 222); b.box(214, R - 4, "???"); b.pile(222, R, "??", "??");
        b.brook(227, 44, R); b.deck(226, 13, 46, Classic2D.LOG); b.vine(233, 13.6f, 9.6f, 0.62f, 2.8f, 0f); b.vine(246, 13.6f, 9.6f, 0.62f, 2.8f, 0.5f); b.box(239, R, "???"); b.palm(254, 22, 32); b.fill(254, 31, 256, 49, Level.GROUND); b.lay(254, 22, 3, 1); b.vine(264, 13.6f, 9.6f, 0.62f, 2.8f, 0f); b.box(229, R, "???"); b.box(247, R, "???"); b.box(260, R, "???"); b.box(266, R, "???"); b.bee(243, 16.5f, 232, 252); b.gem(232.5f, 21.6f); b.gem(239, 20.4f); b.gem(240, 20.4f); b.gem(245.5f, 21.6f); b.gem(263.5f, 21.6f);
        // 5. il secondo tempio, corto: sotto di corsa, sopra le casse
        b.fill(271, R, 338, 49, Level.GROUND); b.lay(273, R, 3, 1); b.pile(279, R, "???", " ? "); b.hole2(286, R, 36); b.room(286, 32, 322, 35); b.hole2(320, R, 36); b.press(294, 36, 3.6f, 3.0f, 0f); b.press(300, 36, 3.6f, 3.0f, 0.5f); b.press(306, 36, 3.6f, 3.0f, 0f); b.lay(291, 36, 2, 1); b.lay(297, 36, 3, 1); b.lay(303, 36, 3, 1); b.lay(310, 36, 3, 1); b.pile(315, 36, "??", "??");
        b.foe(294, R, Enemy.BEETLE, 290, 299); b.lay(291, R, 4, 2); b.pile(302, R, "???", "???"); b.foe(310, R, Enemy.HOG, 306, 316); b.box(308, R - 4, "????"); b.lay(307, R, 4, 2); b.lay(325, R, 3, 1); b.foe(332, R, Enemy.ACORN, 328, 337);
        b.fill(339, R, 367, 49, Level.GROUND); b.pile(342, R, "??", "???"); b.lay(347, R, 3, 1);
        b.bloom(4, 350);
        return b.gate(359, R);
    }
    /** Pozzo largo tre nella roccia, con gli appoggi di legno alternati. */
    private void hole2(int c, int r, int f) { room(c, r, c + 2, f - 1); for (int y = f - 3, k = 0; y > r + 1; y -= 3, k++) lv.set(k % 2 == 0 ? c + 2 : c, y, Level.STONE); }

    // ================================================================== deserto

    /**
     * Sabbie mobili (90). Dove la sabbia è increspata si affonda: ci si salta fuori a ogni salto, ma piano. Le raffiche spingono: con quella giusta si salta il doppio. Sotto la rovina c'è una strada fresca,
     * coi pestelli. Il gettone: una pozza di sabbia non ha il fondo.
     */
    private static Level sands() {
        final int R = 24; Exotic2D b = new Exotic2D(90, 7, 372, 44, R); Level lv = b.lv;
        b.land(0, R, 372); b.lay(6, R, 3, 1); b.pile(12, R, "???", " ? "); b.foe(21, R, Enemy.BEETLE, 17, 27); b.lay(18, R, 4, 2);
        // 1. la prima pozza: corta. Poi una più lunga, con le casse sopra
        b.quick(31, R, 5, 3); b.gem(33, R - 3.4f); b.lay(37, R, 3, 1); b.foe(44, R, Enemy.HOG, 41, 49); b.quick(52, R, 14, 3); b.box(54, R - 2, "???"); b.box(60, R - 2, "???"); b.gem(58, R - 4.6f); b.gem(64, R - 4f); b.lay(68, R, 3, 1);
        // 2. il vento a favore: tre buche larghe, da saltare con la raffica
        b.gust(74, 132, 4.4f, 0f, 5.2f); b.foe(77, R, Enemy.ACORN, 73, 82); for (int i = 0; i < 3; i++) { b.fill(84 + 16 * i, R, 92 + 16 * i, 43, Level.EMPTY); b.fill(84 + 16 * i, R + 8, 92 + 16 * i, 43, Level.GROUND); b.spikes(84 + 16 * i, R + 8, 9); b.ledge(84 + 16 * i, R + 4, 2); b.gem(86 + 16 * i, R - 4.2f); b.gem(88 + 16 * i, R - 4.6f); b.gem(90 + 16 * i, R - 4.2f); b.lay(94 + 16 * i, R, 4, 1); } b.box(88, R - 1, "?"); b.box(104, R - 1, "?"); b.box(120, R - 1, "?");
        // 3. la rovina: sopra i gradoni e gli avvoltoi, sotto il corridoio coi pestelli
        b.fill(136, 21, 220, 23, Level.STONE); b.fill(142, 18, 214, 20, Level.STONE); b.fill(148, 15, 208, 17, Level.STONE); b.fill(154, 12, 202, 14, Level.STONE); b.room(136, 28, 224, 33); b.hole2(139, 21, 34); b.hole2(178, 12, 34); b.hole2(217, 21, 34);
        b.lay(143, 18, 3, 1); b.lay(149, 15, 3, 1); b.pile(155, 12, "???", " ? "); b.foe(164, 12, Enemy.BEETLE, 160, 170); b.lay(161, 12, 4, 2); b.box(166, 8, "???"); b.pile(172, 12, "??", "??"); b.bee(188, 6f, 183, 195); b.lay(183, 12, 3, 1); b.foe(190, 12, Enemy.HOG, 186, 196); b.box(188, 8, "????"); b.pile(198, 12, "??", "???"); b.lay(205, 15, 3, 1); b.lay(211, 18, 3, 1);
        b.lay(143, 34, 3, 1); b.press(148, 34, 3.8f, 3.2f, 0f); b.foe(156, 34, Enemy.BEETLE, 152, 161); b.lay(153, 34, 4, 2); b.pile(162, 34, "??", "??"); b.press(167, 34, 3.8f, 3.0f, 0.2f); b.press(171, 34, 3.8f, 3.0f, 0.55f); b.lay(175, 34, 3, 1); b.quick(184, 34, 9, 3); b.fill(184, 37, 192, 38, Level.STONE); b.box(185, 32, "???"); b.box(190, 32, "??"); b.lay(194, 34, 3, 1); b.press(199, 34, 3.8f, 2.8f, 0f); b.press(203, 34, 3.8f, 2.8f, 0.33f); b.press(207, 34, 3.8f, 2.8f, 0.66f); b.lay(211, 34, 3, 1);
        // 4. la distesa: pozze lunghe, scorpioni sugli isolotti, e la pozza senza fondo (è quella da cui cade un filo di sabbia)
        b.lay(226, R, 3, 1); b.foe(233, R, Enemy.ACORN, 229, 238); b.quick(240, R, 9, 3); b.box(243, R - 2, "???"); b.lay(249, R, 6, 1); b.foe(252, R, Enemy.HOG, 249.5f, 255); b.quick(256, R, 10, 3); b.box(258, R - 2, "??"); b.box(263, R - 2, "??"); b.lay(267, R, 3, 1);
        b.quick(274, R, 6, 1); b.fill(274, R + 1, 279, R + 1, Level.EMPTY); b.room(270, R + 2, 290, R + 7); b.fill(274, R + 1, 279, R + 1, Level.EMPTY); lv.hollows.add(new int[] {274, R + 1, 279, R + 1, 1}); lv.coin = new float[] {271.5f, R + 6.9f}; b.lay(281, R + 8, 4, 1); b.room(291, R + 2, 293, R + 7); b.hole2(291, R, R + 8); b.gem(276, R - 3.4f); b.gem(278, R - 3.4f);
        // 5. controvento: qui la raffica rimanda indietro, e le colonne fanno da riparo
        b.gust(296, 340, 4.6f, 0.3f, -5.0f); b.foe(299, R, Enemy.BEETLE, 295, 304); b.lay(297, R, 4, 2); b.fill(306, R - 3, 307, R - 1, Level.STONE); b.quick(309, R, 7, 3); b.box(311, R - 2, "???"); b.fill(318, R - 4, 319, R - 1, Level.STONE); b.gem(318, R - 5.2f); b.quick(321, R, 8, 3); b.box(323, R - 2, "???"); b.fill(331, R - 3, 332, R - 1, Level.STONE); b.pile(334, R, "??", "??"); b.bee(320, R - 9, 308, 333); b.lay(337, R, 3, 1);
        b.foe(345, R, Enemy.ACORN, 341, 350); b.pile(352, R, "???", "???"); b.lay(356, R, 3, 1);
        b.cactus(R, 4, 15, 29, 40, 72, 98, 114, 130, 230, 269, 343); b.tufts(4, 360);
        return b.gate(364, R);
    }
    /** Ciuffi secchi: niente fogliame verde nel deserto. */
    private void tufts(int from, int to) { }

    /**
     * Dentro la piramide (92). Si entra dal fianco e si sale: quattro sale una sopra l'altra, di qua e di là, coi pestelli, i pavimenti che cedono, le sabbie e le lastre che vanno. Chi cade torna alla sala di
     * sotto. Il gettone è nella camera del re, dietro l'occhio di sole inciso nella parete della terza sala.
     */
    private static Level pyramid() {
        final int R = 92; Exotic2D b = new Exotic2D(92, 7, 150, 106, R); Level lv = b.lv;
        b.land(0, R, 150); b.lay(5, R, 3, 1); b.foe(17, R, Enemy.BEETLE, 14, 19); b.pile(20, R, "???", " ? "); b.lay(24, R, 2, 1);
        // la mole: un gradone ogni sei righe
        for (int i = 0; i < 13; i++) b.fill(28 + 4 * i, R - 6 * (i + 1), 145 - 4 * i > 99 ? 145 : 145, R - 6 * i - 1, Level.STONE);
        // sala 1 (pavimento 92), verso destra
        b.room(28, 86, 138, 91); b.lay(31, R, 3, 1); b.press(37, R, 4.0f, 3.4f, 0f); b.foe(46, R, Enemy.BEETLE, 42, 51); b.lay(43, R, 4, 2); b.pile(53, R, "??", "??"); b.spikes(58, R, 6); b.box(58, 89, "???"); b.box(62, 89, "??"); b.foe(69, R, Enemy.HOG, 66, 74); b.lay(66, R, 4, 2); b.press(78, R, 4.0f, 3.0f, 0f); b.press(82, R, 4.0f, 3.0f, 0.4f); b.lay(86, R, 3, 1); b.fill(91, R, 101, R + 2, Level.QUICK); b.box(92, 90, "???"); b.box(97, 90, "???"); b.lay(104, R, 3, 1); b.pile(109, R, "???", "???"); b.foe(116, R, Enemy.ACORN, 113, 122); b.box(114, 88, "???"); b.lay(114, R, 4, 2); b.press(126, R, 4.0f, 2.8f, 0f); b.lay(131, R, 3, 1);
        b.shaft(135, 72, 91);
        // sala 2 (pavimento 76), verso sinistra
        b.room(52, 70, 134, 75); b.lay(130, 76, 3, 1); b.foe(124, 76, Enemy.BEETLE, 120, 129); b.lay(121, 76, 4, 2); b.pile(116, 76, "??", "??"); b.fill(100, 76, 113, 80, Level.EMPTY); lv.hollows.add(new int[] {100, 76, 113, 80, 1}); b.spikes(100, 81, 14); b.planks(110, 76, 4); b.box(105, 75, "???"); b.planks(100, 76, 4); b.gem(111, 74.9f); b.gem(101, 74.9f); b.ledge(100, 78, 1); b.ledge(113, 78, 1); b.lay(95, 76, 3, 1); b.press(89, 76, 4.0f, 3.0f, 0f); b.press(85, 76, 4.0f, 3.0f, 0.5f); b.lay(80, 76, 3, 1); b.foe(75, 76, Enemy.HOG, 71, 79); b.box(73, 72, "???"); b.fill(60, 76, 68, 78, Level.QUICK); b.box(62, 74, "???"); b.gem(66, 73f); b.lay(55, 76, 3, 1);
        b.shaft(50, 56, 75);
        // sala 3 (pavimento 60), verso destra
        b.room(53, 54, 122, 59); b.lay(55, 60, 3, 1); b.foe(63, 60, Enemy.ACORN, 59, 68); b.lay(60, 60, 4, 2); b.pile(70, 60, "???", " ? "); b.fill(75, 60, 91, 64, Level.EMPTY); lv.hollows.add(new int[] {75, 60, 91, 64, 1}); b.spikes(75, 65, 17); b.line(76, 60, 86, 60, 3.4f, 0f, 6.5f, 54); b.box(81, 56, "???"); b.ledge(75, 62, 1); b.ledge(91, 62, 1); b.gem(78, 57.6f); b.gem(88, 57.6f); b.lay(93, 60, 3, 1); b.press(98, 60, 4.0f, 2.8f, 0f); b.press(102, 60, 4.0f, 2.8f, 0.33f); b.press(106, 60, 4.0f, 2.8f, 0.66f); b.foe(114, 60, Enemy.BEETLE, 111, 119); b.lay(111, 60, 4, 2);
        b.shaft(119, 40, 59);
        // la camera del re: dalla quarta sala, in fondo a sinistra, la parete è finta
        b.room(72, 40, 82, 43); b.fill(72, 40, 87, 43, Level.FAKE); lv.coin = new float[] {74.5f, 42.9f}; b.lay(77, 44, 3, 1);
        // sala 4 (pavimento 44), verso sinistra, poi su fino alla cima
        b.room(88, 38, 118, 43); b.lay(114, 44, 3, 1); b.foe(107, 44, Enemy.HOG, 103, 112); b.lay(104, 44, 4, 2); b.pile(99, 44, "???", "???"); b.lay(93, 44, 3, 1); b.pile(89, 44, "?", "?");
        b.room(92, 22, 96, 37); b.ledge(92, 40, 2); b.ledge(95, 36, 2); b.ledge(92, 33, 2); b.ledge(95, 30, 2); b.ledge(92, 27, 2); b.ledge(95, 24, 2); b.gem(92.5f, 31.9f); b.gem(95.5f, 28.9f); b.gem(92.5f, 25.9f);
        b.fill(76, 14, 145, 13, Level.EMPTY); b.fill(97, 21, 145, 21, Level.STONE); b.fill(70, 0, 149, 20, Level.EMPTY); b.fill(92, 20, 96, 21, Level.EMPTY); b.lay(99, 21, 3, 1); b.foe(107, 21, Enemy.ACORN, 103, 112); b.box(105, 17, "???"); b.lay(104, 21, 4, 2); b.bee(110, 13.5f, 100, 120); b.pile(115, 21, "???", "???"); b.foe(123, 21, Enemy.HOG, 119, 128); b.lay(120, 21, 4, 2); b.pile(130, 21, "???", " ? ");
        b.cactus(R, 3, 18); return b.gate(140, 21);
    }
    /** Pozzo largo quattro fra due sale, con le mensole alternate. */
    private void shaft(int c, int top, int bottom) { room(c, top, c + 3, bottom); for (int y = bottom - 2, k = 0; y > top + 3; y -= 3, k++) ledge(k % 2 == 0 ? c : c + 2, y, 2); }

    // ================================================================== fabbrica

    /**
     * Catena di montaggio (94). I nastri portano dove vogliono loro: a favore si corre, contro si fatica, e le presse picchiano in mezzo. Due piani: la passerella in alto e la linea in basso.
     * Il gettone: il nastro che torna indietro, sotto la partenza, finisce dietro una paratia.
     */
    private static Level line() {
        final int R = 26; Exotic2D b = new Exotic2D(94, 8, 372, 46, R); Level lv = b.lv;
        b.land(0, R, 372); b.lay(6, R, 3, 1); b.pile(12, R, "??", "??"); b.foe(21, R, Enemy.BEETLE, 17, 26); b.lay(18, R, 4, 2);
        // 1. il primo nastro, a favore; poi uno contro, con una pressa
        b.belt(30, R, 14, 3.4f); b.lay(32, R, 5, 2); b.belt(48, R, 14, -3.2f); b.press(53, R, 4.4f, 3.4f, 0f); b.lay(49, R, 3, 1); b.lay(58, R, 3, 1); b.pile(65, R, "???", " ? ");
        // 2. i nastri sospesi sul vuoto
        b.fill(71, R, 109, 45, Level.EMPTY); b.track(72, R, 7, 3.2f); b.box(82, R - 1, "???"); b.track(87, R, 7, -3.0f); b.box(97, R - 1, "???"); b.track(102, R, 7, 3.2f); b.bee(90, R - 8, 78, 102); b.gem(74, R - 1.1f); b.gem(76, R - 1.1f); b.gem(89, R - 1.1f); b.gem(91, R - 1.1f); b.gem(104, R - 1.1f); b.gem(106, R - 1.1f);
        b.lay(111, R, 3, 1); b.foe(118, R, Enemy.HOG, 114, 123);
        // 3. il reparto a due piani: in alto la passerella, in basso la linea con le presse; tre scale li uniscono
        b.room(128, 32, 236, 38); b.hole2(126, R, 39); b.room(126, 32, 129, 38); b.hole2(180, R, 39); b.hole2(234, R, 39);
        b.lay(131, R, 3, 1); b.belt(136, R, 12, -3.0f); b.foe(154, R, Enemy.ACORN, 150, 160); b.box(140, R - 4, "????"); b.lay(137, R, 4, 2); b.beam(149, R - 5, R, 3.0f, 0f); b.pile(162, R, "???", "???"); b.beam(168, R - 5, R, 3.0f, 0.5f); b.lay(170, R, 4, 2); b.lay(185, R, 3, 1); b.walk(188, R - 4, 10); b.pile(190, R - 4, "???"); b.foe(194, R - 4, Enemy.BEETLE, 193, 197); b.belt(190, R, 16, 3.4f); b.press(200, R, 4.4f, 3.0f, 0f); b.lay(191, R, 4, 2); b.foe(212, R, Enemy.HOG, 208, 217); b.lay(209, R, 4, 2); b.beam(219, R - 5, R, 2.6f, 0f); b.beam(223, R - 5, R, 2.6f, 0.5f); b.lay(220, R, 3, 1); b.pile(227, R, "??", "??");
        b.belt(131, 39, 20, 3.0f); b.press(136, 39, 4.4f, 3.2f, 0f); b.press(144, 39, 4.4f, 3.2f, 0.5f); b.lay(133, 39, 3, 1); b.lay(140, 39, 3, 1); b.lay(148, 39, 3, 1); b.foe(157, 39, Enemy.BEETLE, 153, 162); b.pile(163, 39, "??", "??"); b.belt(167, 39, 11, -2.8f); b.press(171, 39, 4.4f, 2.8f, 0.2f); b.lay(168, 39, 2, 1); b.lay(175, 39, 3, 1); b.lay(184, 39, 3, 1); b.spikes(189, 39, 7); b.box(189, 36, "???"); b.box(193, 36, "???"); b.belt(198, 39, 24, 3.4f); b.press(202, 39, 4.4f, 2.6f, 0f); b.press(208, 39, 4.4f, 2.6f, 0.33f); b.press(214, 39, 4.4f, 2.6f, 0.66f); b.lay(199, 39, 2, 1); b.lay(205, 39, 3, 1); b.lay(211, 39, 3, 1); b.lay(218, 39, 3, 1); b.pile(226, 39, "??", "???");
        // il nastro nascosto: in fondo a sinistra della linea bassa la paratia è finta
        b.room(104, 36, 124, 38); b.fill(104, 36, 125, 38, Level.FAKE_GROUND); b.belt(110, 39, 16, -2.6f); lv.coin = new float[] {106.5f, 37.9f}; b.lay(112, 39, 3, 2);
        // 4. il forno: nastri corti e raggi, sul vuoto
        b.lay(239, R, 3, 1); b.fill(246, R, 288, 45, Level.EMPTY); b.track(247, R, 6, 3.0f); b.track(256, R - 2, 6, -2.8f); b.track(265, R - 4, 6, 3.0f); b.beam(262, R - 9, R - 2, 2.6f, 0f); b.box(274, R - 4, "???"); b.track(280, R - 2, 7, -3.0f); b.bee(270, R - 11, 265, 276); b.gem(249, R - 1.1f); b.gem(251, R - 1.1f); b.gem(258, R - 3.1f); b.gem(260, R - 3.1f); b.gem(267, R - 5.1f); b.gem(269, R - 5.1f); b.gem(282, R - 3.1f); b.gem(284, R - 3.1f);
        // 5. l'imballaggio: tutto insieme, poi l'uscita
        b.lay(291, R, 3, 1); b.foe(299, R, Enemy.ACORN, 295, 304); b.belt(307, R, 26, -3.2f); b.press(311, R, 4.4f, 2.8f, 0f); b.press(319, R, 4.4f, 2.8f, 0.5f); b.press(327, R, 4.4f, 2.8f, 0f); b.lay(308, R, 2, 1); b.lay(315, R, 3, 1); b.lay(323, R, 3, 1); b.box(314, R - 6, "????"); b.pile(336, R, "???", "???"); b.foe(344, R, Enemy.HOG, 340, 349); b.lay(341, R, 4, 2); b.pile(352, R, "???", " ? ");
        b.lamps(R, 4, 15, 28, 46, 66, 113, 133, 160, 207, 242, 290, 306, 339, 357);
        return b.gate(364, R);
    }

    /**
     * Le gru (95). Le calamite corrono sui binari: chi ci salta sotto resta attaccato per lo zaino e viaggia, il salto stacca. Sotto c'è la fonderia, sopra le casse. Il gettone viaggia con la gru sbagliata:
     * quella che torna indietro, in alto, porta a un balcone.
     */
    private static Level cranes() {
        final int R = 30; Exotic2D b = new Exotic2D(95, 8, 368, 48, R); Level lv = b.lv;
        b.land(0, R, 36); b.lay(6, R, 3, 1); b.pile(12, R, "???", " ? "); b.foe(21, R, Enemy.ACORN, 17, 27); b.lay(18, R, 4, 2); b.lay(31, R, 3, 1);
        // 1. la prima gru, sul vuoto
        b.crane(37, 51, 20f, 6.4f, 6.5f, 0f); b.gem(41, 27.4f); b.gem(44, 27.4f); b.gem(47, 27.4f); b.box(40, R, "???"); b.box(46, R, "???"); b.land(54, R, 24); b.lay(56, R, 3, 1); b.foe(63, R, Enemy.BEETLE, 59, 68); b.pile(70, R, "??", "??"); b.lay(74, R, 3, 1);
        // 2. due gru che si incontrano a metà
        b.crane(79, 92, 20f, 6.4f, 6.0f, 0f); b.crane(96, 109, 18f, 6.4f, 6.0f, 0.5f); b.walk(92, R - 1, 4); b.box(84, R, "???"); b.box(101, R - 1, "???"); b.gem(83, 27.4f); b.gem(87, 27.4f); b.gem(100, 25.4f); b.gem(104, 25.4f); b.bee(95, 21f, 86, 106);
        b.land(112, R, 20); b.lay(114, R, 3, 1); b.foe(121, R, Enemy.HOG, 117, 126); b.pile(127, R, "??", "???");
        // 3. il bivio: sopra le gru e le passerelle, sotto la fonderia coi nastri
        b.land(132, 40, 96); b.fill(132, R, 134, 47, Level.GROUND); b.fill(135, 33, 137, 47, Level.GROUND); b.fill(138, 36, 140, 47, Level.GROUND); b.fill(228, R, 250, 47, Level.GROUND);
        b.crane(136, 152, 18f, 6.4f, 6.5f, 0f); b.walk(155, 27, 8); b.pile(157, 27, "???"); b.foe(161, 27, Enemy.BEETLE, 160, 163); b.crane(166, 182, 16f, 6.4f, 6.5f, 0.5f); b.box(171, 28, "???"); b.box(177, 28, "???"); b.walk(185, 25, 9); b.pile(187, 25, "??", "??"); b.lay(190, 25, 3, 1); b.crane(197, 215, 16f, 6.4f, 7.0f, 0f); b.box(204, 27, "???"); b.walk(218, 27, 8); b.lay(219, 27, 4, 1); b.gem(141, 25.4f); b.gem(146, 25.4f); b.gem(171, 23.4f); b.gem(177, 23.4f); b.gem(203, 23.4f); b.gem(209, 23.4f); b.bee(174, 18f, 164, 186); b.bee(207, 18f, 196, 218);
        b.lay(142, 40, 3, 1); b.foe(149, 40, Enemy.HOG, 146, 154); b.belt(156, 40, 14, 3.2f); b.press(161, 40, 4.4f, 3.0f, 0f); b.lay(157, 40, 3, 1); b.lay(166, 40, 3, 1); b.pile(172, 40, "???", "???"); b.beam(178, 35, 40, 2.8f, 0f); b.beam(182, 35, 40, 2.8f, 0.5f); b.lay(179, 40, 3, 1); b.foe(189, 40, Enemy.BEETLE, 185, 194); b.lay(186, 40, 4, 2); b.spikes(197, 40, 8); b.box(197, 37, "???"); b.box(202, 37, "???"); b.belt(207, 40, 12, -3.0f); b.press(211, 40, 4.4f, 2.8f, 0.3f); b.lay(208, 40, 2, 1); b.lay(215, 40, 3, 1); b.fill(222, 37, 227, 47, Level.GROUND); b.fill(225, 34, 227, 47, Level.GROUND); b.lay(222, 37, 2, 1);
        // il balcone: ci porta la gru che passa in alto e torna indietro
        b.crane(236, 252, 12f, 5.4f, 7.0f, 0f); b.walk(222, 19, 9); lv.coin = new float[] {223.5f, 17.9f}; b.lay(226, 19, 3, 1); b.pile(241, R, "??", "??", "??", "??"); b.walk(243, 22, 4); b.lay(243, 22, 3, 1);
        b.lay(230, R, 3, 1); b.foe(236, R, Enemy.ACORN, 233, 240); b.lay(247, R, 3, 1);
        // 4. la traversata: tre gru di fila, e le casse per chi stacca presto
        b.crane(252, 266, 19f, 6.4f, 6.0f, 0.25f); b.box(256, R, "???"); b.box(262, R, "???"); b.crane(270, 284, 17f, 6.4f, 6.0f, 0.75f); b.walk(267, 28, 3); b.box(273, 29, "???"); b.box(279, 29, "???"); b.crane(288, 302, 19f, 6.4f, 6.0f, 0.25f); b.walk(285, 27, 3); b.box(291, R, "???"); b.box(297, R, "???"); b.beam(277, 18, 27, 3.0f, 0f); b.gem(257, 26.4f); b.gem(262, 26.4f); b.gem(274, 24.4f); b.gem(281, 24.4f); b.gem(292, 26.4f); b.gem(298, 26.4f);
        // 5. il magazzino
        b.land(305, R, 63); b.lay(307, R, 3, 1); b.foe(314, R, Enemy.HOG, 310, 319); b.pile(321, R, "???", "???"); b.walk(326, R - 4, 9); b.pile(329, R - 4, "???"); b.belt(326, R, 12, 3.2f); b.press(331, R, 3.0f, 2.8f, 0f); b.lay(327, R, 3, 1); b.lay(336, R, 3, 1); b.foe(343, R, Enemy.BEETLE, 340, 348); b.pile(350, R, "???", " ? ");
        b.lamps(R, 4, 16, 29, 57, 73, 115, 130, 232, 249, 308, 324, 346); b.lamps(40, 144, 171, 196);
        return b.gate(360, R);
    }
}
