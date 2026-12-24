package com.valeriodipaolo.platformgame.core;

/**
 * Tre prove 2D, in coda al menu: "Isole del mattino" (49), "Isole di notte" (51), "Scalata nella neve" (53). Mondi alti (Level.tall): isole
 * sospese a tutte le quote, massi che viaggiano, correnti; ognuno ha la sua ora del giorno e la sua idea.
 */
public final class SkyLevels {
    private final Level lv;
    /** Fine dell'ultima isola: colonna dopo l'ultima e riga del suo piano. */
    private int ex, er;

    private SkyLevels(int id, int w, int h, int hour) {
        lv = new Level(w, h);
        lv.id = "l" + id; lv.theme = 5; lv.tall = true; lv.hour = hour;
    }

    public static Level build(int id) { return id == 51 ? night() : id == 53 ? stair() : day(); }

    // ------------------------------------------------------------------ attrezzi

    /**
     * Isola: comincia alla colonna x con il piano d'erba alla riga r; il profilo dice colonna per colonna se è in piano (-), sale (/) o scende
     * (\). Sotto pende la roccia: la si vede, e ci si sbatte.
     */
    private SkyLevels isle(int x, int r, String prof) {
        int n = prof.length(), low = r, s = r;
        int[] top = new int[n];
        for (int i = 0; i < n; i++) {
            char c = prof.charAt(i);
            if (c == '/') { top[i] = s; s--; lv.set(x + i, s, Level.SLOPE_UP); }
            else if (c == '\\') { lv.set(x + i, s, Level.SLOPE_DN); s++; top[i] = s; }
            else top[i] = s;
            low = Math.max(low, top[i]);
        }
        int bottom = low + (n > 7 ? 2 : 1);
        for (int i = 0; i < n; i++) for (int y = top[i]; y < bottom; y++) lv.set(x + i, y, Level.GROUND);
        float h = Math.min(6.2f, 1.1f + 0.30f * n);
        lv.under.add(new float[] {x, bottom, n, h, lv.under.size() % 2});
        for (int i = 0; i < n; i++) {
            float u = Math.abs(2f * (i + 0.5f) / n - 1f), d = h * 0.86f * (1f - (float) Math.pow(u, 1.7));
            for (int k = 0; k + 0.75f < d; k++) if (lv.get(x + i, bottom + k) == Level.EMPTY) lv.set(x + i, bottom + k, Level.UNDER);
        }
        lv.isles.add(new int[] {x, x + n - 1, r, s});
        ex = x + n; er = s;
        return this;
    }

    private void line(float x0, float y0, float x1, float y1, float w, float phase, float period) { lv.movers.add(new float[] {Sky2D.LINE, x0, y0, w, phase, x1, y1, period}); }
    private void wheel(float x, float y, float r, float w, int n, float speed) { for (int i = 0; i < n; i++) lv.movers.add(new float[] {Sky2D.ORBIT, x, y, w, 6.2832f * i / n, r, speed}); }
    private void draft(float x0, float x1, float top, float bottom) { lv.drafts.add(new float[] {x0, x1, top, bottom}); }
    private void slabs(int x, int r, int n) { for (int i = 0; i < n; i++) lv.set(x + i, r, Level.CRUMBLE); lv.isles.add(new int[] {x, x + n - 1, r, r}); }
    private void ledge(int x, int r, int n) { for (int i = 0; i < n; i++) lv.set(x + i, r, Level.STONE); lv.isles.add(new int[] {x, x + n - 1, r, r}); }
    private void crates(int x, int r, String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(x + i, r, s.charAt(i)); }
    private void pad(int x, int r) { lv.set(x, r, Level.SPRING); }

    private void gem(float x, float y) { lv.shards.add(new float[] {x, y}); }
    /** n gemme appoggiate sul terreno a partire dalla colonna x, una ogni step. */
    private void lay(int x, int n, int step) { for (int i = 0; i < n; i++) gem(x + i * step, top(x + i * step) - 1.05f); }
    /** Arco di gemme sul salto da (x0, y) a (x1, y), alto h. */
    private void arc(float x0, float x1, float y, float h, int n) { for (int i = 0; i < n; i++) { float u = (i + 0.5f) / n; gem(x0 + (x1 - x0) * u - 0.5f, y - h * 4f * u * (1f - u)); } }

    /** Quota del terreno alla colonna x: la superficie più alta (metà strada, sui pendii). */
    private float top(int x) {
        for (int y = 0; y < lv.h; y++) { if (lv.slope(x, y)) return y + 0.5f; if (lv.get(x, y) == Level.GROUND) return y; }
        return lv.h;
    }

    private void eagle(float x, float y) { lv.enemies.add(new float[] {x, y, Enemy.EAGLE, 0, 0}); }
    private void ball(float x, float y, float r, float w) { lv.enemies.add(new float[] {x - 0.45f, y - 0.45f, Enemy.SUNNY, w, r}); }
    private void storm(float x, float y, float lo, float hi) { lv.enemies.add(new float[] {x, y, Enemy.STORM, lo, hi}); }
    private void twister(float x, float lo, float hi) { lv.enemies.add(new float[] {x, top((int) x) - 1, Enemy.TWISTER, lo, hi}); }
    /** Meteora (o ghiaccio, all'alba): cade sempre alla colonna x, venendo da sinistra (vx > 0) o da destra. */
    private void meteor(int x, float vx) { lv.enemies.add(new float[] {x + 0.5f, top(x), Enemy.STAR, vx, 8.5f}); }

    private void fall(float x, float y, float w, float len) { lv.decor.add(new float[] {Sky2D.FALL, x, y, w, len}); }
    private void column(float x, int kind) { lv.decor.add(new float[] {Sky2D.COLUMN, x + 0.5f, top((int) x), kind, ((int) x) % 2}); }
    private void brazier(float x) { lv.decor.add(new float[] {Sky2D.BRAZIER, x + 0.5f, top((int) x), 0}); }

    private Level done(int gate) { lv.flagX = gate; lv.flagBaseY = (int) top(gate); return lv; }

    // ------------------------------------------------------------------ 34 · Il cielo: il mattino, si impara a salire

    private static Level day() {
        SkyLevels b = new SkyLevels(49, 356, 34, Sky2D.DAY);
        b.lv.startX = 3; b.lv.startY = 24 - 1.2f;
        // la prima isola: colline, colonne cadute, la cascata
        b.isle(0, 24, "----------//----\\----//----"); b.lay(7, 3, 1); b.lay(12, 4, 1); b.lay(22, 4, 1); b.column(5, 0); b.column(8, 1); b.column(19, 1); b.fall(1.2f, 26.5f, 1.6f, 9f);
        b.isle(31, 20, "-----\\---"); b.arc(27, 31, 19f, 2.2f, 3); b.lay(34, 3, 2);
        // il primo masso che viaggia, e l'isola alta che si raggiunge solo da lì
        b.line(42, 21, 49, 18, 3f, 0f, 7f); b.gem(45, 17.4f); b.gem(47, 16.6f);
        b.isle(45, 12, "------"); b.lay(46, 4, 1); b.column(50, 1);
        b.isle(55, 18, "-------\\\\-------"); b.lay(57, 3, 1); b.crates(65, 16, "?B?"); b.storm(63, 12f, 57, 69); b.fall(56.5f, 21f, 1.3f, 9f);
        // le lastre che cedono
        b.ball(85, 14.5f, 2.2f, 1.7f); b.eagle(207, 13f);
        b.slabs(74, 19, 3); b.slabs(79, 17, 3); b.slabs(84, 19, 3); b.slabs(89, 17, 3); for (int i = 0; i < 4; i++) b.gem(75 + 5 * i, i % 2 == 0 ? 17.4f : 15.4f);
        // la collina del tornado: sopra, una fila di mensole
        b.isle(94, 19, "-----//-----------------\\---"); b.twister(110, 103, 116); b.lay(101, 8, 2); b.ledge(101, 12, 3); b.ledge(107, 11, 3); b.ledge(113, 12, 3); b.gem(102, 10.6f); b.gem(108, 9.6f); b.gem(114, 10.6f); b.column(96, 0); b.column(120, 1);
        // la corrente: di qui si va in alto, o ci si butta nel piano di sotto
        b.draft(124, 128, 7f, 33f); for (int i = 0; i < 6; i++) b.gem(125.6f + 0.9f * (float) Math.sin(i * 1.4f), 8.5f + 3f * i);
        b.isle(130, 9, "--------//----"); b.lay(132, 4, 1); b.eagle(139, 3.5f); b.lay(141, 3, 1); b.fall(131.4f, 11.5f, 1.4f, 10f);
        b.isle(131, 22, "--------------"); b.lay(133, 5, 2); b.ball(138, 18.6f, 1.7f, 2.2f); b.line(146, 21, 146, 11, 3f, 0.2f, 8f);
        // la giostra
        b.wheel(156, 12.5f, 5.2f, 2.8f, 5, 0.62f); for (int i = 0; i < 6; i++) b.gem(155.5f + 5.2f * (float) Math.cos(i * 1.047f), 10.8f + 5.2f * (float) Math.sin(i * 1.047f));
        // il campo delle meteore
        b.isle(165, 14, "------\\\\------//------\\-----"); b.meteor(174, 3f); b.meteor(179, -3f); b.meteor(185, 3f); b.lay(167, 3, 1); b.lay(176, 2, 1); b.lay(182, 2, 1); b.lay(188, 3, 1); b.column(168, 1); b.column(191, 0);
        // giù lungo le cascate
        b.isle(196, 18, "------"); b.isle(204, 22, "-------"); b.isle(213, 25, "------"); b.fall(197f, 20f, 1.2f, 10f); b.fall(209f, 24f, 1.4f, 9f); b.lay(197, 4, 1); b.lay(206, 4, 1); b.lay(214, 4, 1); b.arc(202, 204, 19f, 1.0f, 2); b.arc(211, 213, 22f, 1.0f, 2);
        // il traghetto tra i fulmini globulari
        b.line(220, 25, 238, 20, 3.4f, 0f, 12f); b.line(238, 20, 220, 25, 3.4f, 0f, 12f); b.ball(230, 20.4f, 2.0f, 1.9f); for (int i = 0; i < 5; i++) b.gem(222.5f + 3.6f * i, 22.8f - 1.0f * i);
        // l'isola della bufera: due temporali, le mensole per ripararsi
        b.isle(243, 20, "-------/------\\------//------"); b.storm(250, 13f, 245, 257); b.storm(263, 12f, 257, 270); b.lay(246, 3, 1); b.lay(252, 5, 1); b.lay(259, 5, 1); b.crates(253, 15, "B?B"); b.crates(261, 16, "?R"); b.column(244, 1); b.column(270, 0); b.fall(271.2f, 21f, 1.4f, 10f);
        // la scala di massi e di isole piccole
        b.line(274, 18, 274, 12, 3f, 0f, 6f); b.isle(279, 11, "-----"); b.lay(280, 3, 1); b.line(286, 11, 293, 9, 3f, 0.3f, 6f); b.gem(289, 8f); b.gem(291, 7.4f); b.isle(298, 9, "------"); b.lay(299, 4, 1); b.eagle(299, 2.6f);
        // l'ultimo salto di bronzo, e il viale del tempio
        b.flight(303, 9);
        b.isle(314, 11, "-----//----------------------------------"); b.lay(316, 3, 1); b.lay(322, 5, 2); b.twister(331, 324, 336); b.lay(335, 4, 2); b.column(320, 1); b.column(338, 0); b.column(342, 0); b.brazier(339); b.brazier(343);
        // il segreto: un'isola bassa, sotto la collina del tornado; ci si arriva lasciandosi cadere nella corrente e uscendone a sinistra
        b.isle(112, 31, "------"); b.lv.coin = new float[] {113f, 29.8f};
        b.lv.weather = new float[][] {{236, 0}, {248, 0.8f}, {266, 0.8f}, {276, 0}};
        return b.done(346);
    }

    // ------------------------------------------------------------------ 36 · Stelle e soli: la notte, i fulmini globulari

    private static Level night() {
        SkyLevels b = new SkyLevels(51, 408, 36, Sky2D.NIGHT);
        b.lv.startX = 3; b.lv.startY = 22 - 1.2f;
        b.isle(0, 22, "------------//---\\----"); b.brazier(6); b.brazier(20); b.column(3, 0); b.column(9, 1); b.lay(8, 3, 1); b.lay(14, 3, 1); b.ball(16, 16.6f, 1.8f, 2.0f); b.fall(1.4f, 24.5f, 1.4f, 10f);
        // la grande ruota sull'abisso
        b.wheel(33, 19, 5.8f, 2.9f, 4, 0.66f); for (int i = 0; i < 8; i++) b.gem(32.5f + 5.8f * (float) Math.cos(i * 0.785f), 17.2f + 5.8f * (float) Math.sin(i * 0.785f)); b.ball(33, 19f, 1.2f, -2.4f);
        b.isle(44, 18, "-------\\-------//-----"); b.brazier(46); b.brazier(65); b.meteor(55, -3f); b.meteor(59, 3f); b.lay(48, 3, 1); b.lay(53, 6, 1); b.crates(56, 15, "?B?"); b.column(62, 1);
        // il pavimento del tempio: cede a ogni passo, i fulmini gli girano attorno
        b.slabs(70, 19, 7); b.slabs(79, 18, 6); b.slabs(87, 17, 6); b.ball(78, 16.6f, 2.0f, 2.1f); b.ball(86, 15.4f, 2.0f, -2.2f); for (int i = 0; i < 9; i++) b.gem(71.5f + 2.6f * i, i % 2 == 0 ? 15.2f : 13.9f);
        b.isle(95, 16, "------"); b.brazier(97); b.lay(98, 2, 1);
        // tre correnti in fila, con un globo tra l'una e l'altra
        b.draft(105, 108.5f, 7f, 35f); b.draft(114, 117.5f, 5f, 35f); b.draft(123, 126.5f, 6f, 35f); b.isle(109, 15, "----"); b.isle(118, 18, "----"); b.ball(111.2f, 9.5f, 1.9f, 1.9f); b.ball(120.2f, 11f, 1.9f, -1.9f); b.gem(110, 13.95f); b.gem(111, 13.95f); b.gem(119, 16.95f); b.gem(120, 16.95f);
        for (int k = 0; k < 3; k++) for (int i = 0; i < 4; i++) b.gem(106.2f + 9 * k + 0.8f * (float) Math.sin(i * 2f), 9f + 3.4f * i);
        // il pozzo tra le due torri: giù di mensola in mensola
        b.isle(130, 9, "---------"); b.brazier(133); b.lay(134, 3, 1); b.eagle(134, 3f);
        b.tower(141, 5, 27, 2); b.tower(154, 5, 25, 2);
        b.ledge(143, 12, 4); b.ledge(150, 16, 4); b.ledge(143, 20, 4); b.ledge(150, 24, 4); for (int i = 0; i < 4; i++) { b.gem(i % 2 == 0 ? 144 : 151, 10.6f + 4 * i); b.gem(i % 2 == 0 ? 145 : 152, 10.6f + 4 * i); }
        b.ball(148.5f, 14f, 1.8f, 2.0f); b.ball(148.5f, 18.5f, 1.8f, -2.2f); b.ball(148.5f, 23f, 1.8f, 2.4f);
        b.isle(139, 31, "----------------------"); b.brazier(141); b.brazier(158); b.lay(144, 6, 1); b.lay(156, 3, 1); b.lv.isles.add(new int[] {141, 142, 5, 5}); b.lv.isles.add(new int[] {154, 155, 5, 5}); b.gem(141.5f, 3.9f); b.gem(154, 3.9f); b.gem(155, 3.9f);
        b.line(163, 30, 163, 21, 3f, 0f, 6.5f); b.gem(164, 25); b.gem(164, 22.5f);
        // la notte si chiude: temporali, e di luce restano i bracieri
        b.isle(169, 20, "-------/------\\-------//----"); b.storm(176, 12.5f, 171, 183); b.storm(191, 13f, 184, 197); b.brazier(171); b.brazier(180); b.brazier(188); b.brazier(196); b.lay(173, 3, 1); b.lay(177, 4, 1); b.lay(186, 4, 1); b.crates(182, 15, "R?");
        // due ruote che girano al contrario: si passa dall'una all'altra
        b.wheel(209, 20, 5.4f, 2.7f, 4, 0.74f); b.wheel(222, 20, 5.4f, 2.7f, 4, -0.74f); for (int i = 0; i < 6; i++) { b.gem(208.5f + 5.4f * (float) Math.cos(i * 1.047f), 18.2f + 5.4f * (float) Math.sin(i * 1.047f)); b.gem(221.5f + 5.4f * (float) Math.cos(i * 1.047f), 18.2f + 5.4f * (float) Math.sin(i * 1.047f)); }
        // il segreto: un'isola sopra le ruote, appena oltre il bordo alto del quadro; ci si salta dalla cima della prima
        b.isle(200, 7, "-----"); b.lv.coin = new float[] {201.5f, 5.6f};
        // isole piccole sotto la pioggia di stelle
        b.isle(233, 19, "-------"); b.isle(244, 22, "-------"); b.isle(255, 19, "-------"); b.isle(266, 16, "-------");
        b.meteor(236, 3f); b.meteor(247, -3f); b.meteor(258, 3f); b.meteor(269, -3f); for (int k = 0; k < 4; k++) b.lay(234 + 11 * k, 5, 1); b.eagle(252, 10f);
        // la cresta del tornado, con le mensole e i globi sopra
        b.isle(278, 18, "-----//--------------------------\\-----"); b.twister(296, 287, 309); b.ledge(287, 10, 3); b.ledge(294, 9, 3); b.ledge(301, 10, 3); b.gem(288, 8.6f); b.gem(295, 7.6f); b.gem(302, 8.6f); b.ball(292.5f, 7.6f, 1.6f, 2f); b.ball(299.5f, 7.6f, 1.6f, -2f);
        b.lay(286, 12, 2); b.brazier(280); b.brazier(315); b.column(283, 0); b.column(313, 1);
        // due lanci di bronzo di fila
        b.isle(322, 18, "----"); b.flight(325, 18); b.isle(336, 18, "-----"); b.flight(340, 18); b.ball(333, 11.5f, 2f, 2.2f); b.brazier(323); b.brazier(337);
        // la scalinata del tempio
        b.isle(351, 18, "------//---//---//------------------------------"); b.lay(353, 3, 1); b.lay(359, 3, 1); b.lay(364, 3, 1); b.lay(371, 4, 2); b.lay(382, 3, 2); b.storm(362, 10f, 356, 370); b.ball(376, 7.6f, 1.8f, 2.1f);
        b.column(357, 1); b.column(370, 0); b.column(376, 0); b.column(382, 0); b.brazier(373); b.brazier(379); b.brazier(385); b.fall(353f, 20f, 1.4f, 12f);
        b.lv.weather = new float[][] {{160, 0}, {174, 0.9f}, {194, 0.9f}, {204, 0}, {350, 0}, {358, 0.5f}, {368, 0.4f}, {376, 0}};
        return b.done(388);
    }

    // ------------------------------------------------------------------ 38 · Scala celeste: si sale, dalle nuvole alla cima, nella neve

    private static Level stair() {
        SkyLevels b = new SkyLevels(53, 128, 122, Sky2D.DAWN);
        b.lv.steep = true; b.lv.startX = 5; b.lv.startY = 113 - 1.2f;
        b.isle(2, 113, "-------------//----//------"); b.column(4, 0); b.column(12, 1); b.brazier(8); b.lay(9, 4, 1); b.lay(18, 3, 1); b.lay(24, 4, 1); b.meteor(19, 3f);
        b.line(32, 109, 32, 99, 3f, 0f, 6.5f); for (int i = 0; i < 3; i++) b.gem(33, 106.5f - 3 * i);
        // il segreto: più in basso della partenza, oltre il primo ascensore
        b.isle(41, 118, "------"); b.lv.coin = new float[] {43f, 116.6f}; b.line(48, 118, 41, 105, 2.8f, 0f, 8f);
        b.isle(37, 98, "---------//------"); b.lay(39, 4, 1); b.lay(48, 4, 1); b.meteor(41, 3f); b.meteor(50, -3f); b.eagle(46, 88f); b.column(52, 1);
        // le lastre a zig-zag, un globo a guardia
        b.slabs(57, 93, 3); b.slabs(62, 90, 3); b.slabs(67, 87, 3); b.slabs(62, 84, 3); b.slabs(57, 81, 3); b.ball(63.5f, 87.4f, 1.6f, 2f); for (float[] q : new float[][] {{58, 91.4f}, {63, 88.4f}, {68, 85.4f}, {63, 82.4f}, {58, 79.4f}}) b.gem(q[0], q[1]);
        b.isle(37, 79, "----------------"); b.twister(44, 39, 51); b.lay(39, 7, 2); b.ledge(43, 73, 4); b.gem(44, 71.6f); b.gem(45, 71.6f); b.brazier(38);
        // la corrente della parete sinistra
        b.draft(30, 33.4f, 59.5f, 82f); for (int i = 0; i < 5; i++) b.gem(31.2f + 0.8f * (float) Math.sin(i * 1.7f), 64f + 3.4f * i);
        b.isle(16, 63, "------------"); b.lay(18, 8, 1); b.eagle(21, 54f); b.column(17, 0); b.brazier(26);
        // la ruota
        b.wheel(39, 58, 6.2f, 3f, 5, 0.55f); for (int i = 0; i < 8; i++) b.gem(38.5f + 6.2f * (float) Math.cos(i * 0.785f), 56.2f + 6.2f * (float) Math.sin(i * 0.785f));
        b.isle(50, 55, "----------\\----"); b.lay(52, 6, 1); b.meteor(55, 3f); b.meteor(63, -3f); b.lay(62, 3, 1); b.column(51, 1);
        // la funivia nella tormenta
        b.line(68, 56, 85, 48, 3.4f, 0f, 11f); b.line(85, 48, 68, 56, 3.4f, 0f, 11f); for (int i = 0; i < 5; i++) b.gem(70.5f + 3.6f * i, 53.2f - 1.7f * i); b.ball(78, 47.6f, 1.8f, 1.8f);
        b.isle(91, 47, "--------//-----"); b.storm(96, 41f, 92, 104); b.lay(93, 5, 1); b.lay(101, 4, 1); b.brazier(92); b.meteor(96, -3f); b.meteor(103, 3f);
        b.line(109, 45, 109, 35, 3f, 0f, 6.5f); b.gem(110, 42); b.gem(110, 39); b.gem(110, 36);
        b.isle(93, 34, "-------------"); b.lay(95, 9, 1); b.storm(98, 25f, 93, 104); b.brazier(104); b.column(94, 0);
        // a ritroso, di lastra in lastra
        b.slabs(86, 32, 3); b.slabs(80, 29, 3); b.slabs(74, 32, 3); b.slabs(68, 29, 3); b.ball(83.5f, 28f, 1.7f, 2f); b.ball(71.5f, 28f, 1.7f, -2f); for (int i = 0; i < 4; i++) b.gem(87 - 6 * i, i % 2 == 0 ? 30.4f : 27.4f);
        b.isle(48, 30, "----------------"); b.twister(56, 51, 62); b.lay(50, 7, 2); b.ledge(54, 24, 4); b.gem(55, 22.6f); b.gem(56, 22.6f);
        // l'ultima corrente, e la vetta
        b.draft(41, 44.4f, 10.5f, 33f); for (int i = 0; i < 6; i++) b.gem(42.2f + 0.8f * (float) Math.sin(i * 1.7f), 13f + 3.2f * i); b.eagle(50, 9f);
        b.isle(27, 14, "------------"); b.lay(29, 8, 1); b.column(28, 1); b.brazier(37);
        b.line(48, 13, 62, 11, 3.2f, 0f, 8f); b.gem(54, 10f); b.gem(57, 9.6f); b.gem(60, 9.2f);
        b.isle(69, 13, "-----//---//---------------------"); b.lay(71, 3, 1); b.lay(76, 2, 1); b.lay(82, 4, 2); b.column(81, 0); b.column(86, 0); b.brazier(83); b.brazier(88); b.meteor(77, 3f); b.fall(70.3f, 15f, 1.4f, 12f);
        b.lv.weather = new float[][] {{0, 0}, {44, 0}, {58, 0.3f}, {68, 0.9f}, {88, 0.9f}, {98, 0.3f}, {108, 0f}};
        return b.done(94);
    }

    /** Torre di roccia viva, dalla riga r0 alla riga r1, larga n: chiude un pozzo. */
    private void tower(int x, int r0, int r1, int n) {
        for (int i = 0; i < n; i++) for (int y = r0; y < r1; y++) lv.set(x + i, y, Level.GROUND);
        lv.under.add(new float[] {x, r1, n, 1.6f, lv.under.size() % 2});
    }

    /** Disco di bronzo alla colonna x, riga r, con le gemme lungo il volo che ne parte. */
    private void flight(int x, int r) {
        pad(x, r);
        for (float[] q : new float[][] {{2f, -5.3f}, {3.5f, -7f}, {5f, -8f}, {6.4f, -8.4f}, {8f, -7.8f}, {9.4f, -5.9f}}) gem(x + 0.5f + q[0], r + q[1]);
    }
}
