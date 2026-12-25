package com.valeriodipaolo.platformgame.core;

/**
 * I livelli 2D rifatti con la grafica originale (Classic2D). Il percorso lo fa il terreno; intorno pochi elementi di un prato vero: querce su cui salire,
 * massi, ponti, casse posate a terra. Per ora c'è solo "Il prato" (1): gli altri si rifanno quando questo va bene.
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
    public static boolean has(int id) { return id == 1; }

    public static Level build(int id) { return meadow(); }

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

    // ------------------------------------------------------------------ gemme e nemici

    private void gem(float gx, float gy) { lv.shards.add(new float[] {gx, gy}); }
    private void lay(int c, int n, int st) { for (int i = 0; i < n; i++) gem(c + i * st, surf(c + i * st) - 1.1f); }
    private void row(float c, float y, int n, float st) { for (int i = 0; i < n; i++) gem(c + i * st, y - 1.1f); }

    private void foe(int c, int type, float lo, float hi) { lv.enemies.add(new float[] {c, surf(c) - 1f, type, lo, hi}); }
    private void beetle(int c) { foe(c, Enemy.BEETLE, c - 8, c + 8); }
    private void hog(int c, int lo, int hi) { foe(c, Enemy.HOG, lo, hi); }
    private void snail(int c, int lo, int hi) { foe(c, Enemy.SNAIL, lo, hi); }
    private void hopper(int c, int lo, int hi) { foe(c, Enemy.ACORN, lo, hi); }
    private void hopper(int c) { foe(c, Enemy.ACORN, 0, 0); }
    private void bee(float c, float y, float lo, float hi) { lv.enemies.add(new float[] {c, y, Enemy.CROW, lo, hi}); }

    // ------------------------------------------------------------------ piante e sfondi



    private Level done(int gate) { while (x < lv.w) column((char) 0); lv.flagX = gate; lv.flagBaseY = top(gate); return lv; }


    // ------------------------------------------------------------------ tronchi, massi, corde


    /** Quercia: la chioma, larga quattro caselle (o tre), è un posto dove stare; il fusto sta dietro e non ferma nessuno. */
    private void tree(int c, int row, int n) { deck(c, row, n, n == 4 ? Classic2D.OAK : Classic2D.OAK_S); lv.posts.add(new float[] {c + n / 2f, row + 1.6f, Math.min(lv.h, surf(c + n / 2)) + 0.12f, 1f}); }

    /**
     * Tre gemme sul salto vero, di corsa, che stacca dalla colonna edge (riga row): la prima in salita, le altre attorno al punto più alto. Le quote vengono
     * dalla traiettoria del robot e le prende sia il tocco breve sia il salto tenuto premuto (CheckField prova entrambi).
     */
    private void leap(int edge, float row) { gem(edge - 0.1f, row - 2.9f); gem(edge + 1.1f, row - 4.6f); gem(edge + 2.3f, row - 5.05f); leaps.add(new float[] {edge, row}); }
    private final java.util.List<float[]> leaps = new java.util.ArrayList<float[]>();

    /** Ciuffi d'erba e cespugli qua e là, solo sul piano e mai dove c'è qualcosa da leggere. */
    private void bloom(int from, int to) {
        for (int c = from; c < to; c += 5 + rnd.nextInt(7)) {
            int y = top(c); boolean ok = y < lv.h && lv.get(c, y) == Level.GROUND && y == top(c + 1) && y == top(c - 1);
            for (int q = -1; q <= 1; q++) for (int k = 1; k < 3; k++) if (lv.get(c + q, y - k) != Level.EMPTY) ok = false;
            if (!ok) continue;
            for (float[] q : lv.shards) if (Math.abs(q[0] - c) < 1.6f && q[1] > y - 2.2f && q[1] < y) ok = false;
            if (!ok) continue;
            boolean bush = rnd.nextInt(5) < 3; float w = bush ? 1.5f + 0.7f * rnd.nextFloat() : 0.95f, h = bush ? w * 0.62f : w;
            lv.decor.add(new float[] {bush ? Img.O2_CROWN + 1 : Img.R3J_TUFT, c + 0.5f - w / 2, y - h * (bush ? 0.86f : 0.96f), w, h, rnd.nextInt(2)});
        }
    }

    /**
     * Il prato: una sola idea, le colline che crescono. Prima un'ondulazione, poi i rialzi, poi la valle che si può attraversare in alto di chioma in
     * chioma, infine la grande salita a balze e la discesa di corsa. Ogni nemico si incontra da solo prima che insieme ad altro. Il gettone si vede da
     * sotto, in cima alla quercia più alta, durante la discesa: per arrivarci bisogna tornare e planare dalla cima.
     */
    private static Level meadow() {
        FieldLevels b = new FieldLevels(1, 372, 28, 0, 26);
        b.lv.classic = true;
        // 1. l'ondulazione: si cammina, le gemme fanno strada; il cervo volante ha tutto il prato per sé
        b.flat(16).climb(2).flat(6).climb(1).flat(6).slide(3).flat(17);
        b.lay(8, 3, 2); b.lay(16, 2, 1); b.lay(19, 3, 1); b.lay(26, 3, 1); b.lay(31, 3, 1); b.beetle(41);
        // 2. la prima cassa: saltandoci sopra va in pezzi e il rimbalzo porta alle gemme
        int c2 = b.x; b.flat(9); b.crates(c2 + 1, "?"); b.gem(c2 + 1, 22.4f); b.gem(c2 + 1, 20.9f);
        // 3. i rialzi: due gradini, la tartaruga in cima, una quercia per chi vuole salire ancora
        int c3 = b.x; b.step(2).flat(9).step(2).flat(16).slide(4).flat(9);
        b.lay(c3 + 1, 3, 2); b.snail(c3 + 15, c3 + 11, c3 + 23); b.tree(c3 + 15, 18, 4); b.row(c3 + 15.5f, 18, 3, 1); b.lay(c3 + 12, 2, 2); b.lay(c3 + 25, 4, 1);
        // 4. i ruscelli: uno stretto, uno più largo; fra i due la cavalletta
        int c4 = b.x; b.water(4, 1.0f).flat(15).water(5, 1.0f).flat(11);
        b.leap(c4, 26); b.hopper(c4 + 12); b.lay(c4 + 7, 2, 1); b.leap(c4 + 19, 26);
        // 5. la valle: sotto l'istrice e le casse, sopra si passa di chioma in chioma
        int c5 = b.x; b.climb(4).flat(8).slide(4).flat(19).step(2).flat(4).step(2).flat(12);
        b.lay(c5 + 1, 3, 1); b.lay(c5 + 6, 2, 2); b.tree(c5 + 17, 22, 4); b.tree(c5 + 25, 21, 4); b.row(c5 + 17.5f, 22, 3, 1); b.row(c5 + 25.5f, 21, 3, 1); b.gem(c5 + 14, 18.6f); b.gem(c5 + 22.5f, 17.8f); b.gem(c5 + 31.5f, 17.8f);
        b.hog(c5 + 20, c5 + 17, c5 + 25); b.crates(c5 + 28, "??"); b.lay(c5 + 18, 3, 2); b.crates(c5 + 43, "R"); b.beetle(c5 + 46);
        // 6. il ponte sul lago: la vespa plana lungo le assi, si passa sotto quando risale
        int c6 = b.x; b.slide(4).flat(9).water(25, 1.0f).flat(9); int l = c6 + 13;
        b.lay(c6, 4, 1); b.pierAt(l, 26, 10); b.pierAt(l + 14, 26, 11); b.leap(l + 10, 26); b.bee(l + 18, 23f, l + 15, l + 24); b.row(l + 2, 26, 3, 2); b.row(l + 17, 26, 3, 2);
        // 7. la grande salita: tre balze, ciascuna con qualcosa già visto, e in cima il panorama
        int c7 = b.x; b.step(3).flat(11).step(3).flat(12).step(3).flat(13); int top = b.x;
        b.lay(c7 + 2, 3, 2); b.hog(c7 + 7, c7 + 4, c7 + 10); b.hopper(c7 + 17); b.lay(c7 + 13, 3, 2); b.crates(c7 + 20, "?R"); b.lay(c7 + 25, 3, 2); b.bee(c7 + 30, 14f, c7 + 25, c7 + 34);
        // 8. la discesa di corsa; davanti, altissima, la quercia del gettone
        b.slide(9).flat(20); b.lay(top + 1, 8, 1); b.tree(top + 15, 14, 4); b.lv.coin = new float[] {top + 16.5f, 12.6f}; b.snail(top + 21, top + 17, top + 26);
        // 9. tutto insieme: ruscello, rialzo, valletta, l'ultima collina col portone
        int c9 = b.x; b.water(5, 1.0f).flat(10).step(3).flat(15).slide(3).flat(10).climb(3).flat(36);
        b.leap(c9, 26); b.beetle(c9 + 11); b.lay(c9 + 8, 2, 2); b.crates(c9 + 18, "?"); b.crates(c9 + 25, "??"); b.lv.set(c9 + 25, 21, Level.STEEL); b.hog(c9 + 21, c9 + 19, c9 + 23); b.lay(c9 + 30, 3, 1); b.bee(c9 + 38, 23f, c9 + 33, c9 + 42); b.lay(c9 + 35, 3, 2); b.lay(c9 + 43, 3, 1); b.hopper(c9 + 51, c9 + 46, c9 + 56); b.lay(c9 + 48, 3, 2);
        b.bloom(3, c9 + 58);
        b.lv.leaps.addAll(b.leaps);
        return b.done(c9 + 62);
    }

    /** Ponte d'assi a filo della riva, coi pali corti piantati nell'acqua. */
    private void pierAt(int c, int row, int n) { deck(c, row, n, Classic2D.PLANK); for (float q = c + 0.6f; q < c + n; q += 3f) lv.posts.add(new float[] {q, row + 0.3f, lv.h}); }
}
