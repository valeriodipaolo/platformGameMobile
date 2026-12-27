package com.valeriodipaolo.platformgame.core;

/**
 * I tre livelli 2D del cielo, con gli stessi attrezzi. "Il cielo" (id 11), da capo: nove luoghi diversi uno in fila all'altro, a quote diverse, tutti fatti di casse da prendere saltando. L'idea è una sola: in cielo
 * niente sta fermo. Le nuvole portano, il vento solleva, le campane dondolano, il marmo cede, le meteore aprono le casse di ferro. La grafica è quella originale
 * dei 2D (Level.classic con il tema del cielo); i movimenti sono quelli di Sky2D. Sotto ai passaggi più lunghi c'è quasi sempre una nuvola che raccoglie chi cade.
 */
final class SkyField {
    private final Level lv;

    private SkyField(int id, int w, int h) {
        lv = new Level(w, h);
        lv.id = "l" + id; lv.theme = 5; lv.tall = lv.field = lv.classic = lv.crated = true;
    }

    static Level build(int id) { return id == 23 ? stars() : id == 33 ? stairway() : clouds(); }

    // ------------------------------------------------------------------ attrezzi (c = colonna, r = riga su cui si cammina)

    private void land(int c, int r, int n) { for (int x = c; x < c + n; x++) for (int y = r; y < lv.h; y++) lv.set(x, y, Level.GROUND); }
    /** Scende di n righe in n colonne. */
    private void down(int c, int r, int n) { for (int i = 0; i < n; i++) { for (int y = r + 1 + i; y < lv.h; y++) lv.set(c + i, y, Level.GROUND); lv.set(c + i, r + i, Level.SLOPE_DN); } }
    private void put(int c, int r, int n, char k) { for (int i = 0; i < n; i++) lv.set(c + i, r, k); }
    /** Nuvola ferma: da sotto ci si passa. */
    private void puff(int c, int r, int n) { put(c, r, n, Level.CLOUD); }
    private void marble(int c, int r, int n) { put(c, r, n, Level.STONE); }
    private void cracks(int c, int r, int n) { put(c, r, n, Level.CRUMBLE); }
    /** Casse appoggiate sulla riga r, dal basso in alto. */
    private void pile(int c, int r, String... rows) { for (int k = 0; k < rows.length; k++) box(c, r - 1 - k, rows[k]); }
    /** Casse con la cima alla riga r. */
    private void box(int c, int r, String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(c + i, r, s.charAt(i)); }
    private void line(float x0, float y0, float x1, float y1, float w, float phase, float period) { lv.movers.add(new float[] {Sky2D.LINE, x0, y0, w, phase, x1, y1, period, 0f}); }
    private void wheel(float x, float y, float r, float w, int n, float speed) { for (int i = 0; i < n; i++) lv.movers.add(new float[] {Sky2D.ORBIT, x, y, w, 6.2832f * i / n, r, speed, 0f, 0f}); }
    private void draft(float x0, float x1, float top, float bottom) { lv.drafts.add(new float[] {x0, x1, top, bottom}); }
    private void gem(float x, float y) { lv.shards.add(new float[] {x, y}); }
    private void lay(int c, int r, int n, int st) { for (int i = 0; i < n; i++) gem(c + i * st, r - 1.1f); }
    private void foe(float x, float y, int type, float a, float b) { lv.enemies.add(new float[] {x, y, type, a, b}); }
    private void whirl(int c, int r, int lo, int hi) { foe(c, r - 1, Enemy.WHIRL, lo, hi); }
    private void eagle(float x, float y) { foe(x, y, Enemy.EAGLE, 0, 0); }
    private void angel(float x, int r, float lo, float hi) { foe(x, r - 1.6f, Enemy.ANGEL, lo, hi); }
    private void sun(float x, float y, float r, float w) { foe(x - 0.45f, y - 0.45f, Enemy.SUNNY, w, r); }
    /** Meteora: cade sempre alla colonna c, sulla prima cosa solida che trova (riga r). */
    private void meteor(int c, int r, float vx) { foe(c + 0.5f, r, Enemy.STAR, vx, 8.5f); }
    /** Campana: dondola sopra la riga r. */
    private void bell(float x, int r, float phase) { foe(x, r - 4.75f, Enemy.BELL, r, phase); }

    // ------------------------------------------------------------------ il livello

    private static Level clouds() {
        SkyField b = new SkyField(11, 408, 40); Level lv = b.lv;
        lv.startX = 3; lv.startY = 32 - 1.25f;

        // 1. il prato: due strati di nuvole, sotto gira il mulinello e sopra ci sono le casse
        b.land(0, 32, 36); b.lay(6, 32, 3, 1);
        b.whirl(18, 32, 12, 29); b.puff(12, 28, 6); b.pile(13, 28, "????", " ?? "); b.puff(20, 25, 5); b.pile(20, 25, "?????"); b.pile(31, 32, "???", " ? ");

        // 2. il traghetto sotto le casse: la nuvola va, le casse stanno sopra la testa e si rompono da sotto; poi un ascensore fra due colonne
        b.line(37, 32, 47, 31, 4f, 0f, 7.5f); b.box(40, 28, "?????????"); b.eagle(45, 22.5f);
        b.line(54, 31, 54, 24, 3.4f, 0.3f, 7.5f); b.box(51, 27, "?"); b.box(51, 28, "?"); b.box(59, 25, "??"); b.box(59, 26, "??");
        b.puff(63, 27, 3); b.pile(63, 27, "???");

        // 3. il ponte che cede, con l'angelo di là: sotto cede il marmo, sopra ci sono le casse; le due pile sono il riparo dalle frecce
        b.land(68, 28, 13); b.pile(76, 28, "??", "??"); b.lay(70, 28, 3, 1);
        b.cracks(82, 28, 5); b.cracks(89, 28, 5); b.box(83, 24, "???"); b.box(88, 24, "???"); b.box(93, 24, "???");
        b.land(96, 28, 13); b.angel(98, 28, 86, 106); b.pile(104, 28, "??", "??", " ?");

        // 4. il pozzo del vento: due correnti sfalsate, le casse sulle mensole ai lati, i soli che ci girano attraverso
        b.draft(110.5f, 114f, 17f, 40f); b.sun(112.2f, 24.5f, 2.4f, 1.5f); b.marble(116, 23, 4); b.pile(116, 23, " ???"); b.box(107, 21, "?"); b.box(107, 20, "?"); b.marble(116, 18, 3); b.pile(117, 18, "??", "??");
        b.draft(120.5f, 124f, 9f, 40f); b.sun(122.2f, 15f, 2.4f, -1.5f); b.box(126, 17, "??"); b.box(126, 16, "??"); b.box(118, 12, "?"); b.box(118, 11, "?");

        // 5. la strada delle aquile: di cassa in cassa, senza terra sotto; chi cade trova una nuvola, chi rimbalza sulle aquile arriva allo scaffale
        b.land(127, 12, 11); b.lay(130, 12, 3, 1); b.pile(134, 12, "??", "? ");
        b.box(140, 12, "???"); b.box(145, 11, "???"); b.box(150, 10, "???"); b.box(155, 11, "RR"); b.box(160, 10, "???"); b.box(165, 11, "???"); b.box(170, 12, "???");
        b.eagle(148, 5.2f); b.eagle(166, 5.4f); b.box(153, 5, "??????");
        b.puff(141, 16, 4); b.puff(148, 15, 4); b.puff(158, 15, 4); b.puff(166, 16, 4); b.puff(172, 14, 2); b.pile(142, 16, "??"); b.pile(159, 15, "??"); b.pile(167, 16, "??");

        // 6. le campane sul marmo: fra una campana e l'altra c'è posto per stare, ma non per starci a lungo
        b.land(175, 13, 6); b.lay(177, 13, 2, 1);
        b.cracks(181, 13, 5); b.marble(186, 13, 3); b.pile(187, 13, "?", "?"); b.cracks(189, 13, 5); b.marble(194, 13, 3); b.pile(195, 13, "?", "?"); b.cracks(197, 13, 5);
        b.bell(183.5f, 13, 0f); b.bell(191.5f, 13, 0.5f); b.bell(199.5f, 13, 1f);
        // e il sole attorno alla catasta: la si smonta quando è dall'altra parte
        b.land(202, 13, 18); b.pile(208, 13, "???", "???", "???"); b.sun(209.5f, 10.2f, 3.1f, 1.7f); b.whirl(215, 13, 213, 218);

        // 7. la giostra: le casse stanno nel mezzo e in cima. In fondo al giro la nuvola passa accanto alla roccia, e lì il quadro scende con lei e mostra la mensola
        b.wheel(230.5f, 14f, 6f, 3.4f, 4, 0.6f); b.box(229, 13, "???"); b.box(229, 14, "???"); b.box(228, 4, "?????");
        for (int x = 212; x < 220; x++) for (int y = 17; y < 20; y++) lv.set(x, y, Level.FAKE_GROUND); lv.darkRects.add(new int[] {212, 17, 218, 19}); lv.views.add(new float[] {210, 240, 13f, 19f, 12.8f});
        b.marble(220, 20, 2); b.pile(220, 20, "??"); lv.coin = new float[] {213.3f, 18.9f}; b.lay(215, 20, 2, 1);

        // 8. le meteore: si scende a balze, e dove cadono aprono le casse di ferro
        b.land(243, 16, 13); b.lay(245, 16, 2, 1); b.pile(250, 16, "RR", "RR"); b.meteor(250, 14, -2.5f);
        b.down(256, 16, 4); b.land(260, 20, 13); b.pile(262, 20, "RRR"); b.meteor(263, 19, 2.5f); b.angel(270, 20, 264, 276); b.box(266, 16, "???");
        b.down(273, 20, 4); b.land(277, 24, 14); b.pile(280, 24, "??", "??"); b.pile(286, 24, "RR", "RR"); b.meteor(286, 22, -2.5f); b.box(281, 18, "???"); b.whirl(284, 24, 282, 285);

        // 9. le colonne: giù di rimbalzo in rimbalzo, con le aquile; sotto passa una nuvola che riporta su
        for (int k = 0; k < 3; k++) for (int y = 0; y < 3; y++) b.box(294 + 6 * k, 24 + k + y, "???");
        b.line(292, 31, 309, 30.4f, 4f, 0.2f, 7.5f); b.eagle(311, 18f);

        // 10. tutto insieme: il vento, il traghetto sotto le campane, l'angelo dall'altra parte
        b.land(314, 29, 14); b.whirl(320, 29, 317, 325); b.puff(318, 25, 6); b.pile(319, 25, "????"); b.pile(325, 29, "??", "??");
        b.line(329, 29, 341, 27, 4f, 0f, 7.5f); b.bell(334.5f, 28, 0.3f); b.bell(341.5f, 27, 0.8f); b.box(337, 24, "???");
        b.draft(348f, 351.5f, 14f, 40f); b.sun(349.7f, 21f, 2.4f, 1.6f); b.box(345, 21, "?"); b.box(345, 20, "?"); b.box(353, 24, "??"); b.box(353, 23, "??");
        b.land(355, 18, 20); b.angel(366, 18, 358, 373); b.pile(360, 18, "??", "??"); b.pile(367, 18, "???", " ? "); b.box(361, 12, "????");
        b.box(377, 18, "???"); b.box(382, 18, "???"); b.eagle(381, 11f); b.puff(378, 22, 6);
        b.land(386, 18, 22); b.lay(388, 18, 3, 1); b.pile(393, 18, "???", "???", " ? ");
        lv.flagX = 402; lv.flagBaseY = 18;
        return lv;
    }

    /** Parete finta: colonne c0..c1, righe r0..r1; dentro è buio. */
    private void fake(int c0, int c1, int r0, int r1) { for (int x = c0; x <= c1; x++) for (int y = r0; y <= r1; y++) lv.set(x, y, Level.FAKE_GROUND); lv.darkRects.add(new int[] {c0, r0, c1, r1}); }
    private void wall(int c, int r0, int r1) { for (int y = r0; y <= r1; y++) lv.set(c, y, Level.STONE); }
    private void climb(float c0, float c1) { lv.climbs.add(new float[] {c0, c1}); }

    /**
     * "Stelle e soli" (id 23). Né le stelle né i soli si battono: le stelle si usano (dove c'è il segno scoppiano, e aprono il ferro), i soli si aspettano. L'osservatorio,
     * la meridiana, la grandinata, i forzieri di ferro, il pozzo, le comete, il traghetto, la piramide del sole.
     */
    private static Level stars() {
        SkyField b = new SkyField(23, 372, 40); Level lv = b.lv; lv.ramps = true;
        lv.startX = 24; lv.startY = 30 - 1.25f;

        // 1. il prato. Si parte guardando a destra; a sinistra, fuori dal quadro, c'è un poggio con delle casse, e la sua parete è finta: lì sotto c'è il gettone. Nessun nemico (un mulinello che sbucava dalla parete era una carognata)
        b.land(0, 26, 11); b.land(11, 30, 36); b.pile(3, 26, "???", " ? "); b.fake(3, 10, 27, 29); lv.coin = new float[] {3.4f, 28.9f};
        b.lay(27, 30, 2, 1); b.pile(30, 30, "???", " ? "); b.puff(29, 26, 5); b.pile(30, 26, "???"); b.pile(38, 30, "RR", "RR", "RR"); b.meteor(38, 27, -2.5f); b.lay(42, 30, 3, 1);

        // 2. l'osservatorio: una torre di marmo a tre piani, un sole su ogni scala
        b.land(50, 30, 22); b.wall(54, 9, 25); b.wall(68, 15, 29); b.marble(54, 9, 15);
        b.marble(55, 25, 9); b.marble(59, 20, 9); b.marble(55, 15, 9); b.climb(54, 69);
        b.pile(57, 30, "???", "???"); b.pile(56, 25, "???", "?? "); b.pile(63, 20, "???", " ??"); b.pile(56, 15, "????", " ?? "); b.sun(65.5f, 25.5f, 1.7f, 1.5f); b.sun(57f, 20.5f, 1.7f, -1.5f);
        b.line(73, 29.5f, 73, 18, 3.4f, 0f, 7f); b.climb(71.5f, 79.5f); b.box(72, 13, "???"); b.box(77, 15, "??"); b.box(77, 16, "??");

        // 3. la meridiana: due soli girano uno contro l'altro; le casse stanno al centro e in cima
        b.land(80, 19, 12); b.lay(82, 19, 3, 1); b.pile(88, 19, "??", "??"); b.puff(94, 19, 5); b.marble(101, 16, 5); b.pile(102, 16, "???", "???"); b.puff(107, 19, 5); b.puff(100, 10, 7); b.pile(101, 10, "?????");
        b.sun(103.5f, 14.5f, 4.4f, 1.25f); b.sun(103.5f, 14.5f, 4.4f, -1.25f);

        // 4. la grandinata: una stella su ogni tratto che cede; fra l'uno e l'altro si sta al riparo. Sotto, le nuvole che raccolgono
        b.land(114, 19, 10); b.lay(116, 19, 3, 1); b.angel(120, 19, 112, 150);
        b.cracks(124, 19, 6); b.marble(130, 19, 3); b.cracks(133, 19, 6); b.marble(139, 19, 3); b.cracks(142, 19, 6); b.meteor(127, 19, 2.5f); b.meteor(136, 19, -2.5f); b.meteor(145, 19, 2.5f);
        b.pile(130, 19, " ? ", " ? "); b.pile(139, 19, " ? ", " ? "); b.puff(125, 24, 5); b.pile(126, 24, "???"); b.puff(134, 24, 5); b.pile(135, 24, "???"); b.puff(143, 24, 5); b.pile(144, 24, "???");

        // 5. i forzieri: tutto ferro, e l'unica chiave sono le stelle. Nel più grande c'è un cuore di legno
        b.land(148, 19, 27); b.pile(152, 19, "RR", "RR"); b.meteor(152, 17, 2.5f); b.puff(155, 14, 7); b.pile(156, 14, "RRRRR"); b.meteor(158, 13, -2.5f); b.whirl(159, 19, 156, 162); b.lay(156, 19, 4, 2);
        b.pile(166, 19, "RRR", "R?R", "RRR"); b.meteor(167, 16, -2.5f);

        // 6. il pozzo: il vento porta su, due soli lo attraversano in versi opposti
        b.draft(176.5f, 180f, 7f, 40f); b.sun(178.2f, 16.5f, 2.4f, 1.5f); b.sun(178.2f, 10.5f, 2.4f, -1.5f); b.marble(182, 15, 4); b.pile(183, 15, "???", " ? "); b.box(173, 12, "??"); b.box(173, 13, "??");
        b.land(188, 9, 13); b.lay(190, 9, 3, 1); b.pile(195, 9, "???", "???");

        // 7. le comete: di cassa in cassa, e le stelle portano via le passerelle di ferro. Più in basso le nuvole tengono la strada aperta
        b.box(203, 10, "???"); b.box(208, 11, "RRR"); b.meteor(209, 11, 2.5f); b.box(213, 12, "???"); b.box(218, 13, "RRR"); b.meteor(219, 13, -2.5f); b.box(223, 14, "???"); b.eagle(214, 6.4f);
        b.puff(202, 15, 4); b.puff(208, 17, 4); b.pile(209, 17, "??"); b.puff(214, 18, 4); b.puff(220, 19, 4); b.pile(221, 19, "??"); b.puff(225, 18, 3);

        // 8. il traghetto: le casse stanno sopra la testa, e due soli rotolano sul percorso
        b.land(229, 17, 11); b.pile(232, 17, "??", "??"); b.line(241, 17, 256, 17, 4f, 0f, 9f); b.box(244, 13, "????"); b.box(251, 13, "????"); b.sun(249.5f, 14.4f, 2.6f, 1.4f); b.puff(247, 21, 5); b.pile(248, 21, "???"); b.puff(256, 21, 4);

        // 9. la piramide del sole: si sale per gradoni, il sole gira attorno alla cima
        b.land(262, 19, 9); b.lay(263, 19, 2, 1); b.pile(267, 19, "RR", "RR"); b.meteor(267, 17, 2.5f); b.land(271, 16, 6); b.pile(272, 16, "??", "??"); b.land(277, 13, 9); b.pile(280, 13, "???", "???", " ? "); b.sun(281.5f, 9.9f, 3.2f, 1.5f);
        b.land(286, 16, 6); b.pile(288, 16, "??", "??"); b.land(292, 19, 12); b.pile(295, 19, "RRR", "RRR"); b.meteor(296, 17, -2.5f); b.lay(299, 19, 3, 1);

        // 10. giù, di rimbalzo in rimbalzo, sotto le ultime stelle; poi il viale
        b.box(306, 20, "???"); b.box(311, 22, "???"); b.box(316, 24, "???"); b.eagle(313, 15f); b.puff(307, 26, 5); b.pile(308, 26, "???"); b.puff(315, 28, 4); b.land(321, 26, 14); b.angel(326, 26, 321, 333); b.pile(330, 26, "??", "??", " ?"); b.puff(323, 22, 5); b.pile(324, 22, "???");
        b.cracks(335, 26, 5); b.meteor(337, 26, 2.5f); b.puff(335, 31, 5); b.pile(336, 31, "???"); b.land(340, 26, 32); b.pile(344, 26, "RRRR", "?RR?"); b.meteor(346, 24, -2.5f); b.lay(350, 26, 3, 1); b.pile(355, 26, "???", " ? ");
        lv.flagX = 365; lv.flagBaseY = 26;
        return lv;
    }

    /**
     * "Scala celeste" (id 33). Si sale da un prato in basso fin sopra le nuvole, e ogni scala è di un'altra specie: gradoni, nuvole a zigzag, ascensori, marmo sotto le campane.
     * In cima si torna giù (di rimbalzo, a scivolo), poi su col vento e con la scala mobile, giù dentro una torre dai pavimenti di casse, e l'ultima rampa.
     */
    private static Level stairway() {
        SkyField b = new SkyField(33, 346, 64); Level lv = b.lv; lv.ramps = lv.follow = true;
        lv.startX = 3; lv.startY = 56 - 1.25f;

        // 1. i gradoni
        b.land(0, 56, 26); b.lay(6, 56, 3, 1); b.whirl(16, 56, 11, 21); b.puff(11, 52, 5); b.pile(12, 52, "???"); b.pile(22, 56, "???", " ??");
        b.land(26, 53, 6); b.pile(29, 53, "???", " ??"); b.land(32, 50, 6); b.lay(33, 50, 2, 1); b.pile(35, 50, "???", " ??"); b.land(38, 47, 9); b.pile(41, 47, "??", "??"); b.lay(39, 47, 1, 1);
        // 2. le nuvole a zigzag, con l'aquila in mezzo; la prima nuvola, in basso, raccoglie chi cade, e riporta sotto l'ultimo gradone: la roccia lì è finta
        b.puff(47, 51, 17); b.lay(49, 51, 3, 2);      // attaccata alla parete finta: staccata, nessuno proverebbe a entrarci
        b.fake(39, 46, 48, 50); lv.coin = new float[] {39.4f, 49.9f};
        b.puff(49, 44, 5); b.pile(50, 44, "???"); b.puff(57, 41, 5); b.pile(58, 41, "???"); b.puff(49, 38, 5); b.pile(50, 38, "???"); b.puff(57, 35, 5); b.pile(58, 35, "???"); b.eagle(55, 33f);

        // 3. gli ascensori: due massi fuori tempo, le casse in mezzo
        b.land(65, 33, 14); b.lay(67, 33, 3, 1); b.angel(72, 33, 66, 78); b.pile(74, 33, "??", "??", " ?");
        b.line(80, 33, 80, 25, 3.4f, 0f, 7f); b.line(88, 27, 88, 19, 3.4f, 0.5f, 7f); b.box(85, 26, "??"); b.box(85, 27, "??"); b.box(80, 20, "???"); b.box(80, 21, "???");

        // 4. la scala di marmo sotto le campane: i gradini in mezzo cedono
        b.land(94, 20, 12); b.lay(96, 20, 3, 1); b.pile(101, 20, "???", " ? ");
        b.marble(108, 18, 3); b.pile(109, 18, "?", "?"); b.cracks(113, 16, 5); b.bell(115.5f, 16, 0f); b.marble(120, 14, 3); b.pile(121, 14, "?", "?"); b.cracks(125, 12, 5); b.bell(127.5f, 12, 0.5f); b.marble(132, 10, 3); b.pile(133, 10, "?", "?");
        b.puff(108, 23, 5); b.puff(115, 21, 5); b.pile(116, 21, "???"); b.puff(122, 19, 4); b.puff(128, 17, 5); b.pile(129, 17, "???"); b.puff(134, 14, 3);

        // 5. la cima: il sole attorno alla catasta, l'angelo che fa la guardia
        b.land(138, 9, 20); b.lay(140, 9, 3, 1); b.pile(146, 9, "???", "???", "???"); b.sun(147.5f, 6.4f, 3.1f, 1.6f); b.angel(154, 9, 151, 157); b.pile(155, 9, "??", "??");

        // 6. giù di rimbalzo in rimbalzo, poi lo scivolo
        for (int k = 0; k < 4; k++) for (int y = 0; y < 2; y++) b.box(160 + 6 * k, 12 + 3 * k + y, "???"); b.eagle(170, 9f);
        b.puff(161, 19, 5); b.puff(168, 23, 5); b.puff(177, 27, 5);
        b.land(184, 24, 9); b.lay(186, 24, 3, 1); b.down(193, 24, 12); for (int i = 0; i < 5; i++) b.gem(194 + 2 * i, 24.0f + 2 * i); b.land(205, 36, 13); b.whirl(209, 36, 206, 212); b.pile(214, 36, "???", "???");

        // 7. il camino: il vento, i soli che lo attraversano, le mensole ai lati
        b.draft(219.5f, 223f, 17f, 64f); b.sun(221.2f, 29.5f, 2.4f, 1.5f); b.sun(221.2f, 22.5f, 2.4f, -1.5f); b.marble(225, 29, 4); b.pile(226, 29, "???", " ? "); b.box(216, 26, "??"); b.box(216, 27, "??"); b.box(225, 22, "??"); b.box(225, 23, "??");
        b.land(231, 19, 11); b.lay(233, 19, 3, 1); b.pile(238, 19, "???", " ? ");

        // 8. la scala mobile: la nuvola sale di traverso, le casse stanno dove passa la testa
        b.line(243, 19, 259, 10, 4f, 0f, 9f); for (int k = 0; k < 4; k++) b.box(245 + 4 * k, 14 - 2 * k, "??"); b.eagle(258, 5f); b.puff(247, 23, 5); b.puff(254, 20, 5); b.puff(260, 16, 4); b.pile(261, 16, "???", "???");
        b.land(265, 10, 12); b.lay(267, 10, 3, 1); b.angel(270, 10, 266, 274);

        // 9. la torre: i pavimenti sono fatti di casse, si scende sfondandoli
        b.land(277, 32, 28); b.wall(277, 10, 31); b.wall(292, 4, 27);
        b.marble(278, 14, 10); b.box(288, 14, "????"); b.pile(280, 14, "???", " ? "); b.box(278, 20, "????"); b.marble(282, 20, 10); b.pile(286, 20, "???", "???"); b.marble(278, 26, 10); b.box(288, 26, "????"); b.pile(281, 26, "???"); b.sun(284f, 17f, 1.5f, 1.5f); b.sun(284f, 23.2f, 1.5f, -1.5f); b.pile(280, 32, "???", " ? ");
        b.lay(294, 32, 3, 1); b.pile(299, 32, "???", "???");

        // 10. l'ultima rampa: si sale rimbalzando; di fianco, le nuvole
        b.box(306, 30, "???"); b.box(311, 27, "???"); b.box(316, 24, "???"); b.box(321, 21, "???"); b.puff(306, 35, 4); b.puff(312, 32, 4); b.pile(313, 32, "??"); b.puff(318, 29, 4); b.puff(323, 25, 3); b.eagle(315, 19.5f);
        b.land(326, 20, 20); b.lay(328, 20, 3, 1); b.pile(333, 20, "????", " ?? ");
        lv.flagX = 340; lv.flagBaseY = 20;
        return lv;
    }
}
