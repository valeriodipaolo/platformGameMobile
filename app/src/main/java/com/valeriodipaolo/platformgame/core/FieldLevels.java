package com.valeriodipaolo.platformgame.core;

/**
 * L'estate 2D rifatta: "Il prato" (1), "Giù nella valle" (13), "Le due strade" (29). Percorsi nuovi con la grafica originale (Classic2D): tronchi,
 * passerelle, massi, corde e zattere al posto di mattoncini, blocchi grigi e casse sospese. Il gettone è un segreto fuori strada.
 */
public final class FieldLevels {
    private final Level lv;
    /** Dove si è arrivati posando il terreno: prossima colonna e riga della superficie. */
    private int x, r;
    private final java.util.Random rnd;

    private FieldLevels(int id, int w, int h, int hour, int row) {
        lv = new Level(w, h);
        lv.id = "l" + id; lv.theme = 0; lv.tall = lv.field = true; lv.hour = hour;
        r = row; rnd = new java.util.Random(id * 97L);
        lv.startX = 4; lv.startY = row - 1.25f;
    }

    /** Il livello ha la versione nuova (nel menu: selettore NUOVO/VECCHIO). */
    public static boolean has(int id) { return id == 1 || id == 13 || id == 29; }

    public static Level build(int id) { return id == 13 ? valley() : id == 29 ? roads() : meadow(); }

    // ------------------------------------------------------------------ terreno

    private void column(char slope) {
        if (x >= lv.w) { x++; return; }
        for (int y = r; y < lv.h; y++) lv.set(x, y, Level.GROUND);
        if (slope != 0) lv.set(x, r - 1, slope);
        x++;
    }
    private FieldLevels flat(int n) { for (int i = 0; i < n; i++) column((char) 0); return this; }
    private FieldLevels climb(int n) { for (int i = 0; i < n; i++) { column(Level.SLOPE_UP); r--; } return this; }
    private FieldLevels slide(int n) { for (int i = 0; i < n; i++) { r++; column(Level.SLOPE_DN); } return this; }
    /** Un gradone di n righe: positivo sale, negativo scende. */
    private FieldLevels step(int n) { r -= n; return this; }
    /** Acqua larga n colonne, col pelo una riga e mezza sotto la riva. */
    private FieldLevels water(int n, float deep) { lv.rivers.add(new float[] {x - 0.6f, x + n + 0.6f, r + deep}); x += n; return this; }

    private void slope(int c, int row, char k) { lv.set(c, row, k); }

    private int top(int c) { for (int y = 0; y < lv.h; y++) if (lv.slope(c, y) || lv.get(c, y) == Level.GROUND) return y; return lv.h; }
    private float surf(int c) { int y = top(c); return lv.slope(c, y) ? lv.slopeTop(c, y, c + 0.5f) : y; }

    // ------------------------------------------------------------------ cose su cui si va

    private void deck(int c, int row, int n, int kind) { for (int i = 0; i < n; i++) lv.set(c + i, row, Level.CLOUD); lv.decks.add(new int[] {c, row, n, kind}); }
    private void crates(int c, String s) { int y = (int) surf(c) - 1; for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(c + i, y, s.charAt(i)); }
    private void rope(float px, float py, float len, float amp, float per, float ph) { lv.ropes.add(new float[] {px, py, len, amp, per, ph}); }
    private void raft(float x0, float x1, float y, float w, float ph, float per) { lv.movers.add(new float[] {Sky2D.LINE, x0, y, w, ph, x1, y, per, Classic2D.RAFT, 0}); }

    // ------------------------------------------------------------------ gemme e nemici

    private void gem(float gx, float gy) { lv.shards.add(new float[] {gx, gy}); }
    private void lay(int c, int n, int st) { for (int i = 0; i < n; i++) gem(c + i * st, surf(c + i * st) - 1.1f); }
    private void row(float c, float y, int n, float st) { for (int i = 0; i < n; i++) gem(c + i * st, y - 1.1f); }
    private void arc(float x0, float x1, float y, float h, int n) { for (int i = 0; i < n; i++) { float u = (i + 0.5f) / n; gem(x0 + (x1 - x0) * u - 0.5f, y - h * 4f * u * (1f - u)); } }

    private void foe(int c, int type, float lo, float hi) { lv.enemies.add(new float[] {c, surf(c) - 1f, type, lo, hi}); }
    private void beetle(int c) { foe(c, Enemy.BEETLE, c - 8, c + 8); }
    private void hog(int c, int lo, int hi) { foe(c, Enemy.HOG, lo, hi); }
    private void snail(int c, int lo, int hi) { foe(c, Enemy.SNAIL, lo, hi); }
    private void hopper(int c) { foe(c, Enemy.ACORN, 0, 0); }
    private void bee(float c, float y, float lo, float hi) { lv.enemies.add(new float[] {c, y, Enemy.CROW, lo, hi}); }

    // ------------------------------------------------------------------ piante e sfondi



    private Level done(int gate) { while (x < lv.w) column((char) 0); lv.flagX = gate; lv.flagBaseY = top(gate); return lv; }


    // ------------------------------------------------------------------ tronchi, massi, corde

    /** Un masso posato sul terreno: c = colonna, w x h caselle (2x1, 2x2, 3x2, 3x3). Ci si sale. */
    private void boulder(int c, int w, int h) { int t = top(c) - h; for (int a = 0; a < w; a++) for (int y = 0; y < h; y++) lv.set(c + a, t + y, Level.UNDER); lv.boulders.add(new int[] {c, t, w, h}); }
    private void post(float px, float y0) { lv.posts.add(new float[] {px, y0, Math.min(lv.h, surf((int) px) + 0.15f)}); }
    /** Tronco su due pali piantati a terra. */
    private void trunk(int c, int row, int n) { deck(c, row, n, Classic2D.LOG); post(c + 0.6f, row + 0.4f); post(c + n - 0.6f, row + 0.4f); }
    /** Passerella d'assi, coi pali ogni cinque caselle o poco più. */
    private void boards(int c, int row, int n) { deck(c, row, n, Classic2D.PLANK); int k = Math.max(1, Math.round(n / 5.5f)); for (int a = 0; a <= k; a++) post(c + 0.4f + (n - 0.8f) * a / k, row + 0.25f); }
    /** Corda appesa a un telaio alto; sotto, un vuoto di nove caselle fra le due passerelle alla riga row. */
    private void swing(int gap, int row, float ph) { rope(gap + 4.5f, row - 9.2f, 6.2f, 0.60f, 2.9f, ph); deck(gap - 1, row - 10, 11, Classic2D.LOG); for (float q : new float[] {gap - 0.4f, gap + 9.4f}) lv.posts.add(new float[] {q, row - 9.6f, row + 0.3f}); }
    /** Tronco che dondola appeso al suo telaio (lo stesso nemico del 3D): si passa quando è dall'altra parte. */
    private void pendulum(int c, float ph) { float g = surf(c); lv.enemies.add(new float[] {c + 0.5f, g - 4.75f, Enemy.BELL, g, ph}); deck(c - 4, (int) g - 5, 9, Classic2D.LOG); }
    private void eagle(float c, float y) { lv.enemies.add(new float[] {c, y, Enemy.EAGLE, 0, 0}); }
    private void lift(float c, float y0, float y1, float hook, float per) { lv.movers.add(new float[] {Sky2D.LINE, c, y0, 3f, 0f, c, y1, per, Classic2D.LIFT, hook}); }

    /**
     * Il prato: il primo livello, dove si impara una cosa alla volta. Camminare e raccogliere, le casse, i nemici, il ruscello, salire sui tronchi,
     * lo stagno coi tronchi galleggianti, la corda. Il gettone sta su un tronco fuori strada, tornando indietro dalla cima dei primi tronchi.
     */
    private static Level meadow() {
        FieldLevels b = new FieldLevels(1, 357, 26, 0, 24);
        b.lv.classic = true;
        // 1. si cammina: una collinetta e le gemme che fanno strada
        b.flat(15).climb(2).flat(7).slide(2).flat(10); b.lay(8, 3, 2); b.lay(15, 2, 1); b.lay(18, 3, 2); b.lay(24, 2, 1); b.beetle(33); b.lay(29, 3, 2);
        // 2. le casse, posate a terra: prima quella semplice, poi la rinforzata
        int c2 = b.x; b.flat(18); b.crates(c2 + 2, "?"); b.gem(c2 + 2, 20.9f); b.crates(c2 + 7, "??"); b.crates(c2 + 13, "R"); b.gem(c2 + 13, 20.9f);
        // 3. la tartaruga sul dosso, poi due ruscelli da saltare
        int c3 = b.x; b.climb(3).flat(9).slide(3).flat(8).water(3, 1.0f).flat(8).water(4, 1.0f).flat(8);
        b.lay(c3, 3, 1); b.snail(c3 + 7, c3 + 4, c3 + 10); b.lay(c3 + 5, 3, 2); b.lay(c3 + 12, 3, 1); b.arc(c3 + 23, c3 + 26, 23f, 1.3f, 2); b.hopper(c3 + 30); b.arc(c3 + 34, c3 + 38, 23f, 1.5f, 3);
        // 4. i primi tronchi: si sale un gradino alla volta; chi vuole resta sul prato
        int c4 = b.x; b.flat(34); b.boulder(c4 + 2, 2, 1); b.boulder(c4 + 5, 2, 2); b.trunk(c4 + 9, 20, 5); b.trunk(c4 + 16, 17, 5); b.boards(c4 + 23, 15, 9);
        b.gem(c4 + 5.5f, 20.9f); b.row(c4 + 10, 20, 3, 1); b.row(c4 + 17, 17, 3, 1); b.row(c4 + 24, 15, 4, 2); b.lay(c4 + 11, 5, 3); b.hog(c4 + 20, c4 + 13, c4 + 27); b.bee(c4 + 27, 13f, c4 + 23, c4 + 30);
        // il segreto: dalla passerella si torna indietro, in alto
        b.trunk(c4 + 15, 12, 4); b.trunk(c4 + 6, 9, 4); b.trunk(c4 - 4, 8, 4); b.lv.coin = new float[] {c4 - 2.5f, 6.7f};
        // 5. il gradone: si sale dal masso; sopra, l'istrice; poi la discesa di corsa
        int c5 = b.x; b.flat(8).step(4).flat(14).slide(4).flat(10); b.boulder(c5 + 4, 3, 2); b.gem(c5 + 5, 20.9f); b.lay(c5 + 9, 6, 2); b.hog(c5 + 15, c5 + 11, c5 + 19); b.lay(c5 + 22, 4, 1); b.beetle(c5 + 30);
        // 6. lo stagno: tronchi fermi e una zattera che va e viene
        int c6 = b.x; b.water(12, 1.0f).flat(7).water(14, 1.0f).flat(9);
        b.trunk(c6 + 2, 23, 3); b.trunk(c6 + 7, 22, 3); b.row(c6 + 2, 23, 3, 1); b.row(c6 + 7, 22, 3, 1); b.lay(c6 + 13, 3, 2); b.raft(c6 + 19.4f, c6 + 29f, 24.75f, 3.6f, 0f, 7.5f); for (int i = 0; i < 4; i++) b.gem(c6 + 21f + 3f * i, 22.9f); b.snail(c6 + 38, c6 + 35, c6 + 40);
        // 7. la collina grande, coi grilli in cima e la lunga discesa
        int c7 = b.x; b.climb(4).flat(8).climb(4).flat(13).slide(8).flat(10); b.lay(c7 + 1, 3, 1); b.lay(c7 + 6, 3, 2); b.lay(c7 + 12, 4, 1); b.hopper(c7 + 21); b.crates(c7 + 25, "??"); b.lay(c7 + 18, 3, 2); b.lay(c7 + 29, 8, 1);
        // 8. il tronco che dondola: da solo, su un prato largo, per prenderci le misure
        int c8 = b.x; b.flat(16); b.pendulum(c8 + 8, 0f); b.lay(c8 + 1, 2, 1); b.lay(c8 + 7, 2, 1); b.lay(c8 + 13, 2, 1);
        // 9. la corda sul ruscello
        int c9 = b.x; b.flat(5).water(9, 1.0f).flat(12); b.swing(c9 + 5, 24, 0f); b.arc(c9 + 6, c9 + 14, 21.2f, -0.6f, 3); b.beetle(c9 + 20); b.lay(c9 + 16, 3, 2);
        // 10. l'ultima salita e il portone nella roccia
        int c10 = b.x; b.climb(3).flat(9).slide(3).flat(40); b.lay(c10, 3, 1); b.crates(c10 + 7, "?R"); b.lay(c10 + 12, 3, 1); b.bee(c10 + 23, 22f, c10 + 18, c10 + 28); b.lay(c10 + 18, 5, 2);
        return b.done(c10 + 36);
    }

    /**
     * Giù nella valle: si parte in alto, si scende di balza in balza fino ai ruscelli e al lago, e si risale la parete di fronte coi tronchi e il
     * montacarichi. Dall'alto della parete, chi torna indietro sopra il lago trova il segreto.
     */
    private static Level valley() {
        FieldLevels b = new FieldLevels(13, 349, 40, 0, 16);
        b.lv.classic = true;
        // 1. il prato in alto
        b.flat(16).climb(2).flat(6).slide(2).flat(9); b.lay(8, 4, 2); b.lay(19, 3, 2); b.beetle(31); b.lay(28, 3, 2);
        // 2. la prima discesa; in alto prosegue una passerella, per chi preferisce restare in quota
        int c2 = b.x; b.slide(5).flat(12).slide(5).flat(12); b.boards(c2 + 3, 15, 10); b.trunk(c2 + 17, 17, 6); b.trunk(c2 + 27, 20, 5);
        b.lay(c2 + 1, 4, 1); b.row(c2 + 5, 15, 4, 2); b.row(c2 + 18, 17, 4, 1); b.row(c2 + 28, 20, 3, 1); b.hog(c2 + 11, c2 + 7, c2 + 15); b.lay(c2 + 8, 3, 3); b.lay(c2 + 18, 4, 1); b.snail(c2 + 28, c2 + 24, c2 + 32); b.lay(c2 + 25, 3, 3); b.bee(c2 + 8, 13f, c2 + 4, c2 + 11);
        // 3. le balze: ancora giù, un prato alla volta, ognuno col suo guardiano (discese, non salti: dove si va si deve vedere)
        int c3 = b.x; b.slide(3).flat(11).slide(3).flat(12).slide(4).flat(14); b.lay(c3, 3, 1); b.lay(c3 + 4, 3, 2); b.hopper(c3 + 9); b.lay(c3 + 14, 3, 1); b.boulder(c3 + 19, 2, 2); b.gem(c3 + 19.5f, b.surf(c3 + 18) - 3.1f); b.lay(c3 + 23, 2, 2); b.hog(c3 + 25, c3 + 22, c3 + 27);
        b.lay(c3 + 29, 4, 1); b.lay(c3 + 34, 3, 2); b.bee(c3 + 38, 34f, c3 + 34, c3 + 43);
        // 4. il fondovalle: ruscelli, tronchi che dondolano, il lago con le zattere e l'aquila
        int c4 = b.x, f = b.r; b.water(5, 1.0f).flat(22).water(6, 1.0f).flat(9).water(13, 1.0f).flat(8).water(21, 1.0f).flat(6);
        b.arc(c4, c4 + 5, f - 1f, 1.6f, 3); b.pendulum(c4 + 11, 0f); b.pendulum(c4 + 21, 1f); b.lay(c4 + 7, 1, 1); b.lay(c4 + 15, 3, 1); b.lay(c4 + 25, 2, 1); b.arc(c4 + 27, c4 + 33, f - 1f, 1.7f, 3); b.crates(c4 + 36, "?R?");
        int l = c4 + 42; b.raft(l + 0.4f, l + 9f, f + 0.75f, 3.6f, 0f, 7f); b.raft(l + 21.6f, l + 29f, f + 0.75f, 3.6f, 0.5f, 6.4f); b.raft(l + 29.8f, l + 37.8f, f + 0.75f, 3.6f, 0f, 6.4f);
        for (int i = 0; i < 4; i++) b.gem(l + 2f + 2.8f * i, f - 1.1f); b.snail(l + 17, l + 14, l + 19); b.lay(l + 14, 3, 2); for (int i = 0; i < 6; i++) b.gem(l + 23f + 2.9f * i, f - 1.1f); b.eagle(l + 17, f - 12f);
        // 5. la parete: tronchi a zigzag, il montacarichi a metà, vespe a guardia; chi cade ritrova il prato
        int c5 = b.x, top = 14; b.flat(26); b.boulder(c5 + 3, 3, 2); b.trunk(c5 + 8, f - 5, 5); b.trunk(c5 + 1, f - 8, 5); b.trunk(c5 + 9, f - 11, 6);
        b.gem(c5 + 4, f - 3.1f); b.row(c5 + 9, f - 5, 3, 1); b.row(c5 + 2, f - 8, 3, 1); b.row(c5 + 10, f - 11, 4, 1); b.bee(c5 + 12, f - 13f, c5 + 9, c5 + 14);
        b.lift(c5 + 17, f - 11f, 16f, 12f, 7f); b.trunk(c5 + 15, 12, 7); for (int i = 0; i < 3; i++) b.gem(c5 + 18f, f - 13f - 2.2f * i); b.trunk(c5 + 8, 19, 5); b.row(c5 + 9, 19, 3, 1); b.hopper(c5 + 21);
        b.trunk(c5 - 1, 17, 4); b.trunk(c5 - 10, 15, 4); b.lv.coin = new float[] {c5 - 8.5f, 13.7f};
        // 6. in cima: i colli, i tronchi che dondolano in fila, l'ultima vespa
        b.step(f - top); int c6 = b.x; b.flat(14).climb(3).flat(9).slide(3).flat(34); b.lay(c6 + 3, 4, 2); b.hog(c6 + 9, c6 + 5, c6 + 12); b.lay(c6 + 14, 3, 1); b.snail(c6 + 21, c6 + 18, c6 + 25); b.lay(c6 + 19, 3, 2); b.lay(c6 + 26, 3, 1);
        b.pendulum(c6 + 38, 0f); b.pendulum(c6 + 48, 0.5f); b.pendulum(c6 + 58, 1f); b.lay(c6 + 33, 1, 1); b.lay(c6 + 42, 3, 1); b.lay(c6 + 52, 3, 1); b.crates(c6 + 62, "?");
        int c7 = b.x; b.climb(3).flat(8).slide(3).flat(30); b.lay(c7, 3, 1); b.beetle(c7 + 7); b.lay(c7 + 5, 3, 2); b.lay(c7 + 11, 3, 1); b.bee(c7 + 20, 12f, c7 + 16, c7 + 25); b.lay(c7 + 17, 4, 2);
        return b.done(c7 + 34);
    }

    /**
     * Le due strade: una bassa, fra prati, ruscelli, istrici e tronchi che dondolano, e una alta di tronchi e passerelle, dove si salta e ci si appende
     * di più ma chi cade ritrova il prato e non un burrone. Si dividono e si ritrovano tre volte. Grafica originale dei livelli 2D.
     */
    private static Level roads() {
        FieldLevels b = new FieldLevels(29, 372, 26, 0, 24);
        b.lv.classic = true;
        // 1. il prato: una collina e un cervo volante
        b.flat(16).climb(2).flat(7).slide(2).flat(9); b.lay(8, 4, 2); b.lay(19, 3, 2); b.beetle(31); b.lay(29, 3, 2);
        // 2. il bivio: masso, tronco, tronco e si è sulla strada alta; il sentiero passa sotto
        int c2 = b.x; b.flat(34); b.boulder(c2 + 2, 3, 2); b.trunk(c2 + 7, 19, 4); b.trunk(c2 + 13, 16, 5); b.boards(c2 + 20, 14, 13);
        b.gem(c2 + 3, 20.9f); b.row(c2 + 8, 19, 2, 1); b.row(c2 + 14, 16, 3, 1); b.row(c2 + 22, 14, 5, 2);
        b.lay(c2 + 9, 4, 2); b.snail(c2 + 24, c2 + 19, c2 + 31); b.lay(c2 + 21, 4, 2);
        // 3. in alto tronchi e vespe; in basso i ruscelli. A metà si può risalire
        int c3 = b.x; b.flat(6).water(5, 1.0f).flat(22).water(5, 1.0f).flat(12);
        b.trunk(c3 + 3, 14, 8); b.trunk(c3 + 15, 13, 7); b.boards(c3 + 26, 12, 12); b.trunk(c3 + 42, 14, 5);
        b.arc(c3 - 1, c3 + 3, 12.6f, 0.8f, 2); b.row(c3 + 5, 14, 3, 2); b.arc(c3 + 11, c3 + 15, 12f, 0.9f, 2); b.row(c3 + 17, 13, 3, 2); b.row(c3 + 28, 12, 5, 2); b.row(c3 + 43, 14, 3, 1);
        b.bee(c3 + 18, 11f, c3 + 15, c3 + 21); b.bee(c3 + 32, 10f, c3 + 27, c3 + 36);
        b.arc(c3 + 6, c3 + 11, 23f, 1.6f, 3); b.hog(c3 + 15, c3 + 12, c3 + 18); b.lay(c3 + 13, 2, 3); b.boulder(c3 + 20, 3, 3); b.trunk(c3 + 24, 18, 4); b.trunk(c3 + 19, 16, 3); b.gem(c3 + 25, 16.9f); b.gem(c3 + 20, 14.9f); b.gem(c3 + 21, 19.9f);
        b.arc(c3 + 33, c3 + 38, 23f, 1.6f, 3); b.hopper(c3 + 43); b.lay(c3 + 40, 3, 2);
        // 4. la collina dove le strade si ritrovano
        int c4 = b.x; b.climb(5).flat(16).slide(5).flat(12); b.lay(c4 + 1, 4, 1); b.crates(c4 + 9, "??"); b.snail(c4 + 14, c4 + 12, c4 + 19); b.lay(c4 + 13, 3, 2); b.lay(c4 + 21, 5, 1); b.beetle(c4 + 31);
        // 5. il montacarichi di tronchi porta alle corde; sotto, i tronchi che dondolano
        int c5 = b.x; b.flat(14).water(5, 1.0f).flat(26).water(5, 1.0f).flat(12);
        b.lift(c5 + 5, 23f, 14f, 10f, 7f); b.trunk(c5 + 3, 10, 7); for (int i = 0; i < 4; i++) b.gem(c5 + 6f, 21f - 2f * i);
        b.boards(c5 + 10, 14, 9); b.swing(c5 + 19, 14, 0f); b.trunk(c5 + 28, 14, 6); b.swing(c5 + 34, 14, 0.5f); b.boards(c5 + 43, 14, 9);
        b.row(c5 + 12, 14, 3, 2); b.arc(c5 + 20, c5 + 28, 11.2f, -0.6f, 3); b.row(c5 + 30, 14, 2, 2); b.arc(c5 + 35, c5 + 43, 11.2f, -0.6f, 3); b.row(c5 + 45, 14, 3, 2);
        b.deck(c5 + 30, 5, 3, Classic2D.LOG); b.lv.posts.add(new float[] {c5 + 31.5f, 5.4f, 14.2f}); b.lv.coin = new float[] {c5 + 31f, 3.7f};
        b.arc(c5 + 14, c5 + 19, 23f, 1.6f, 3); b.pendulum(c5 + 25, 0f); b.pendulum(c5 + 36, 1f); b.lay(c5 + 21, 2, 1); b.lay(c5 + 30, 3, 1); b.lay(c5 + 40, 2, 1); b.arc(c5 + 45, c5 + 50, 23f, 1.6f, 3); b.hog(c5 + 56, c5 + 52, c5 + 60);
        // 6. il lago: sotto le zattere, sopra la passerella lunga, con l'aquila che gira
        int c6 = b.x; b.flat(8).water(13, 1.0f).flat(7).water(21, 1.0f).flat(12);
        b.trunk(c5 + 56, 13, 5); b.row(c5 + 57, 13, 3, 1); b.boards(c6 + 3, 14, 20); b.boards(c6 + 26, 13, 24); b.row(c6 + 5, 14, 6, 3); b.row(c6 + 28, 13, 7, 3); b.eagle(c6 + 26, 8f);
        b.raft(c6 + 8.4f, c6 + 17f, 24.75f, 3.6f, 0f, 7f); b.raft(c6 + 28.6f, c6 + 36f, 24.75f, 3.6f, 0.5f, 6.4f); b.raft(c6 + 36.8f, c6 + 44.8f, 24.75f, 3.6f, 0f, 6.4f);
        for (int i = 0; i < 4; i++) b.gem(c6 + 10f + 2.8f * i, 22.9f); b.lay(c6 + 24, 2, 2); for (int i = 0; i < 6; i++) b.gem(c6 + 30f + 2.9f * i, 22.9f); b.hopper(c6 + 53); b.boulder(c6 + 22, 2, 1);
        // 7. i gradoni di roccia: le strade finiscono insieme, in cima; poi la lunga discesa
        int c7 = b.x; b.boulder(c7 - 6, 2, 2); b.step(4).flat(10).step(4).flat(16).slide(4).flat(9).slide(4).flat(34);
        b.trunk(c6 + 53, 15, 6); b.row(c6 + 54, 15, 3, 2); b.lay(c7 + 2, 3, 2); b.boulder(c7 + 7, 2, 2); b.snail(c7 + 18, c7 + 13, c7 + 24); b.lay(c7 + 13, 5, 2); b.bee(c7 + 18, 13f, c7 + 12, c7 + 25);
        b.lay(c7 + 26, 4, 1); b.hog(c7 + 35, c7 + 31, c7 + 38); b.lay(c7 + 32, 3, 2); b.lay(c7 + 39, 4, 1); b.pendulum(c7 + 53, 0f); b.lay(c7 + 47, 2, 1); b.lay(c7 + 58, 4, 2);
        return b.done(c7 + 71);
    }

}
