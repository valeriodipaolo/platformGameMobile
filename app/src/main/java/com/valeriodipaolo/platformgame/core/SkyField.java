package com.valeriodipaolo.platformgame.core;

/**
 * "Il cielo" (id 11), da capo: nove luoghi diversi uno in fila all'altro, a quote diverse, tutti fatti di casse da prendere saltando. L'idea è una sola: in cielo
 * niente sta fermo. Le nuvole portano, il vento solleva, le campane dondolano, il marmo cede, le meteore aprono le casse di ferro. La grafica è quella originale
 * dei 2D (Level.classic con il tema del cielo); i movimenti sono quelli di Sky2D. Sotto ai passaggi più lunghi c'è quasi sempre una nuvola che raccoglie chi cade.
 */
final class SkyField {
    private final Level lv;

    private SkyField(int id, int w, int h) {
        lv = new Level(w, h);
        lv.id = "l" + id; lv.theme = 5; lv.tall = lv.field = lv.classic = lv.crated = true;
    }

    static Level build(int id) { return clouds(); }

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
        for (int i = 0; i < 4; i++) b.gem(111.7f, 34f - 4.4f * i);
        b.draft(120.5f, 124f, 9f, 40f); b.sun(122.2f, 15f, 2.4f, -1.5f); b.box(126, 17, "??"); b.box(126, 16, "??"); b.box(118, 12, "?"); b.box(118, 11, "?"); for (int i = 0; i < 4; i++) b.gem(121.7f, 28f - 4.4f * i);

        // 5. la strada delle aquile: di cassa in cassa, senza terra sotto; chi cade trova una nuvola, chi rimbalza sulle aquile arriva allo scaffale
        b.land(127, 12, 11); b.lay(130, 12, 3, 1); b.pile(134, 12, "??", "? ");
        b.box(140, 12, "???"); b.box(145, 11, "???"); b.box(150, 10, "???"); b.box(155, 11, "RR"); b.box(160, 10, "???"); b.box(165, 11, "???"); b.box(170, 12, "???");
        b.eagle(148, 5.2f); b.eagle(166, 5.4f); b.box(153, 5, "??????");
        b.puff(141, 17, 4); b.puff(148, 16, 4); b.puff(158, 16, 4); b.puff(166, 17, 4); b.puff(172, 15, 2); b.pile(142, 17, "??"); b.pile(159, 16, "??"); b.pile(167, 17, "??");

        // 6. le campane sul marmo: fra una campana e l'altra c'è posto per stare, ma non per starci a lungo
        b.land(175, 13, 6); b.lay(177, 13, 2, 1);
        b.cracks(181, 13, 5); b.marble(186, 13, 3); b.pile(187, 13, "?", "?"); b.cracks(189, 13, 5); b.marble(194, 13, 3); b.pile(195, 13, "?", "?"); b.cracks(197, 13, 5);
        b.bell(183.5f, 13, 0f); b.bell(191.5f, 13, 0.5f); b.bell(199.5f, 13, 1f);
        // e il sole attorno alla catasta: la si smonta quando è dall'altra parte
        b.land(202, 13, 18); b.pile(208, 13, "???", "???", "???"); b.sun(209.5f, 10.2f, 3.1f, 1.7f); b.whirl(215, 13, 213, 218);

        // 7. la giostra: le casse stanno nel mezzo e in cima. In fondo al giro la nuvola passa accanto alla roccia
        b.wheel(230.5f, 14f, 6f, 3.4f, 4, 0.6f); b.box(229, 13, "???"); b.box(229, 14, "???"); b.box(228, 4, "?????");
        for (int x = 212; x < 220; x++) for (int y = 19; y < 22; y++) lv.set(x, y, Level.FAKE_GROUND); lv.darkRects.add(new int[] {212, 19, 218, 21});
        b.marble(220, 22, 2); b.pile(220, 22, "??"); lv.coin = new float[] {213.3f, 20.9f}; b.lay(215, 22, 2, 1);

        // 8. le meteore: si scende a balze, e dove cadono aprono le casse di ferro
        b.land(243, 16, 13); b.lay(245, 16, 2, 1); b.pile(250, 16, "RR", "RR"); b.meteor(250, 14, -2.5f);
        b.down(256, 16, 4); b.land(260, 20, 13); b.pile(262, 20, "RRR"); b.meteor(263, 19, 2.5f); b.angel(270, 20, 264, 276); b.box(266, 16, "???");
        b.down(273, 20, 4); b.land(277, 24, 14); b.pile(280, 24, "??", "??"); b.pile(286, 24, "RR", "RR"); b.meteor(286, 22, -2.5f); b.box(281, 18, "???"); b.whirl(284, 24, 282, 285);

        // 9. le colonne: giù di rimbalzo in rimbalzo, con le aquile; sotto passa una nuvola che riporta su
        for (int k = 0; k < 3; k++) for (int y = 0; y < 4; y++) b.box(294 + 6 * k, 24 + k + y, "???");
        b.eagle(300, 16.5f); b.line(292, 33, 309, 31, 4f, 0.2f, 7.5f); b.eagle(311, 18f);

        // 10. tutto insieme: il vento, il traghetto sotto le campane, l'angelo dall'altra parte
        b.land(314, 29, 14); b.whirl(320, 29, 317, 325); b.puff(318, 25, 6); b.pile(319, 25, "????"); b.pile(325, 29, "??", "??");
        b.line(329, 29, 341, 27, 4f, 0f, 7.5f); b.bell(334.5f, 28, 0.3f); b.bell(341.5f, 27, 0.8f); b.box(337, 24, "???");
        b.draft(348f, 351.5f, 14f, 40f); b.sun(349.7f, 21f, 2.4f, 1.6f); b.box(345, 21, "?"); b.box(345, 20, "?"); b.box(353, 24, "??"); b.box(353, 23, "??");
        b.land(355, 18, 20); b.angel(366, 18, 358, 373); b.pile(360, 18, "??", "??"); b.pile(367, 18, "???", " ? "); b.box(361, 12, "????");
        b.box(377, 18, "???"); b.box(382, 18, "???"); b.eagle(381, 11f); b.puff(378, 23, 6);
        b.land(386, 18, 22); b.lay(388, 18, 3, 1); b.pile(393, 18, "???", "???", " ? ");
        lv.flagX = 402; lv.flagBaseY = 18;
        return lv;
    }
}
