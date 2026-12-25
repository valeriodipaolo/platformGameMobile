package com.valeriodipaolo.platformgame.core;

/**
 * I livelli 2D rifatti con la grafica originale (Classic2D). Il percorso lo fa il terreno; intorno pochi elementi di un prato vero: querce su cui salire,
 * massi, ponti, casse posate a terra. Ogni livello ha una sua idea e la porta avanti dall'inizio alla fine:
 * "Le colline" (60), "Lungo il fiume" (61), "Fra le querce" (62); "Casse sul lago" (63) è fatto solo di casse. Il gettone è ogni volta un
 * segreto di tipo diverso: un albero, una grotta sull'acqua, un nemico, una cassa.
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

    /** È uno dei livelli disegnati qui. */
    public static boolean has(int id) { return id >= 60 && id <= 63; }

    /** crates = la versione con le stanze di casse (Crates2D) in mezzo al percorso; altrimenti il livello com'era. */
    public static Level build(int id, boolean crates) { Level l = id == 61 ? river(crates) : id == 62 ? woods(crates) : id == 63 ? boxes() : meadow(crates); l.crated = crates; return l; }

    /** Versione con le casse: solo legno, tranne dove una stanza ha bisogno di un posto dove fermarsi. */
    private boolean more;
    /** Una stanza sull'acqua larga n, poi m colonne di prato; restituisce la prima colonna d'acqua. */
    private int room(int n, int m) { int g = x; water(n, 1.0f).flat(m); return g; }
    private Crates2D on(int row) { return new Crates2D(lv, row); }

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
    private void crates(int c, String s) { if (more) s = s.replace('R', '?'); int y = (int) surf(c) - 1; for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(c + i, y, s.charAt(i)); }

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
    private static Level meadow(boolean crates) {
        FieldLevels b = new FieldLevels(60, crates ? 372 + 91 : 372, 28, 0, 26); b.more = crates;
        b.lv.classic = true;
        // 1. l'ondulazione: si cammina, le gemme fanno strada; il cervo volante ha tutto il prato per sé
        b.flat(16).climb(2).flat(6).climb(1).flat(6).slide(3).flat(17);
        b.lay(8, 3, 2); b.lay(16, 2, 1); b.lay(19, 3, 1); b.lay(26, 3, 1); b.lay(31, 3, 1); b.beetle(41);
        // 2. la prima cassa: saltandoci sopra va in pezzi e il rimbalzo porta alle gemme
        int c2 = b.x; b.flat(9); if (crates) { b.on(26).stack(c2 + 1, 26, 2); b.crates(c2 + 4, "???"); b.on(26).box(c2 + 5, 24, "?"); } else { b.crates(c2 + 1, "?"); b.gem(c2 + 1, 22.4f); b.gem(c2 + 1, 20.9f); }
        // 3. i rialzi: due gradini, la tartaruga in cima, una quercia per chi vuole salire ancora
        int c3 = b.x; b.step(2).flat(9).step(2).flat(16).slide(4).flat(9);
        b.lay(c3 + 1, 3, 2); b.snail(c3 + 15, c3 + 11, c3 + 23); b.tree(c3 + 15, 18, 4); b.row(c3 + 15.5f, 18, 3, 1); b.lay(c3 + 12, 2, 2); b.lay(c3 + 25, 4, 1);
        // 4. i ruscelli: uno stretto, uno più largo; fra i due la cavalletta
        int c4 = b.x; b.water(4, 1.0f).flat(15).water(5, 1.0f).flat(11);
        b.leap(c4, 26); b.hopper(c4 + 12); b.lay(c4 + 7, 2, 1); b.leap(c4 + 19, 26);
        // il primo ponte di casse: come i ruscelli, ma da attraversare senza mai toccare terra
        if (crates) { int g = b.room(Crates2D.BRIDGE, 9); b.on(26).bridge(g); b.beetle(g + 19); }
        // 5. la valle: sotto l'istrice e le casse, sopra si passa di chioma in chioma
        int c5 = b.x; b.climb(4).flat(8).slide(4).flat(19).step(2).flat(4).step(2).flat(12);
        b.lay(c5 + 1, 3, 1); b.lay(c5 + 6, 2, 2); b.tree(c5 + 17, 22, 4); b.tree(c5 + 25, 21, 4); b.row(c5 + 17.5f, 22, 3, 1); b.row(c5 + 25.5f, 21, 3, 1); b.hop(c5 + 12, 22); b.hop(c5 + 21, 22); b.hop(c5 + 29, 21);
        b.hog(c5 + 20, c5 + 17, c5 + 25); if (crates) { b.pile(c5 + 28, "??", "??"); b.pile(c5 + 9, "??", " ?"); b.snail(c5 + 33, c5 + 31, c5 + 35); } else b.crates(c5 + 28, "??"); b.lay(c5 + 18, 3, 2); b.crates(c5 + 43, "R"); b.beetle(c5 + 46);
        // 6. il ponte sul lago: la vespa plana lungo le assi, si passa sotto quando risale
        int c6 = b.x; b.slide(4).flat(9).water(25, 1.0f).flat(9); int l = c6 + 13;
        b.lay(c6, 4, 1); b.pierAt(l, 26, 10); b.pierAt(l + 14, 26, 11); b.leap(l + 10, 26); b.bee(l + 18, 23f, l + 15, l + 24); b.row(l + 2, 26, 3, 2); b.row(l + 17, 26, 3, 2);
        // una collina di casse in mezzo al lago: si sale tenendo premuto e si scende dall'altra parte
        if (crates) { int g = b.room(Crates2D.ARCH, 10); b.on(26).arch(g); b.hog(g + 32, g + 28, g + 35); }
        // 7. la grande salita: tre balze, ciascuna con qualcosa già visto, e in cima il panorama
        int c7 = b.x; b.step(3).flat(11).step(3).flat(12).step(3).flat(13); int top = b.x;
        b.lay(c7 + 2, 3, 2); b.hog(c7 + 7, c7 + 4, c7 + 10); b.hopper(c7 + 17); b.lay(c7 + 13, 3, 2); if (crates) { b.pile(c7 + 21, "??", "??"); b.pile(c7 + 9, "??", " ?"); b.beetle(c7 + 27); } else b.crates(c7 + 20, "?R"); b.lay(c7 + 25, 3, 2); b.bee(c7 + 30, 14f, c7 + 25, c7 + 34);
        // 8. la discesa di corsa; davanti, altissima, la quercia del gettone
        b.slide(9).flat(20); b.lay(top + 1, 8, 1); b.tree(top + 15, 14, 4); b.lv.coin = new float[] {top + 16.5f, 12.6f}; b.snail(top + 21, top + 17, top + 26);
        // le tre colonne: come le balze di prima, ma si consumano sotto i piedi
        if (crates) { int g = b.room(Crates2D.COLUMNS, 10); b.on(26).columns(g); b.beetle(g + 24); b.snail(g + 27, g + 22, g + 28); }
        // 9. tutto insieme: ruscello, rialzo, valletta, l'ultima collina col portone
        int c9 = b.x; b.water(5, 1.0f).flat(10).step(3).flat(15).slide(3).flat(10).climb(3).flat(36);
        b.leap(c9, 26); b.beetle(c9 + 11); b.lay(c9 + 8, 2, 2); b.crates(c9 + 18, "?"); b.crates(c9 + 25, "??"); b.lv.set(c9 + 25, 21, crates ? Level.BONUS : Level.STEEL); b.hog(c9 + 21, c9 + 19, c9 + 23); b.lay(c9 + 30, 3, 1); b.bee(c9 + 38, 23f, c9 + 33, c9 + 42); b.lay(c9 + 35, 3, 2); b.lay(c9 + 43, 3, 1); b.hopper(c9 + 51, c9 + 46, c9 + 56); b.lay(c9 + 48, 3, 2);
        b.bloom(3, c9 + 58);
        b.lv.leaps.addAll(b.leaps);
        return b.done(c9 + 62);
    }


    /** Fila di casse, dal basso in alto: '?' di legno, 'R' rinforzata, ' ' niente. */
    private void pile(int c, String... rows) {
        int y = (int) surf(c) - 1;
        for (int k = 0; k < rows.length; k++) for (int i = 0; i < rows[k].length(); i++) { char q = rows[k].charAt(i); if (more && q == 'R') q = '?'; if (q != ' ' && lv.get(c + i, y - k) == Level.EMPTY) lv.set(c + i, y - k, q); }
    }

    /**
     * Casse sul lago: un percorso fatto di casse. Fra un isolotto e l'altro c'è una stanza, e ogni stanza è una figura con la sua domanda: da dove si
     * comincia, che cosa si rompe prima, quanto ci si può permettere di prendere prima che non resti più niente sotto i piedi. Il legno cede sempre e
     * rimbalza; la rinforzata è rara e sta solo dove bisogna fermarsi. Chi cade in acqua ritrova la stanza intera. Il gettone è in una cassa sotto la fila
     * alta dell'ultima stanza: bisogna lasciarsi cadere apposta, e risalire rimbalzando. I percorsi (route) li prova CheckField.
     */
    private static Level boxes() {
        FieldLevels b = new FieldLevels(63, 372, 30, 0, 26);
        b.lv.classic = true; b.lv.crateRooms = true;
        final int R = 26;
        // l'inizio, all'asciutto: la colonna che si smonta rimbalzandoci sopra
        b.flat(20); b.lay(6, 2, 2); b.pile(12, "?", "?", "?", "?"); b.gem(12, 19.3f); b.gem(12, 17.9f); b.lay(15, 2, 2);
        // 1. il ponte: tre coppie a filo d'acqua, ci si passa una volta sola
        int g = b.x; b.water(15, 1.0f).flat(11);
        for (int k = 0; k < 3; k++) { b.box(g + 2 + 4 * k, R, "??"); b.gem(g + 0.8f + 4 * k, 22.2f); } b.gem(g + 12.8f, 22.2f);
        b.route(0, g + 2, R, g + 6, R, g + 10, R); b.beetle(g + 21);
        // 2. la rinforzata è dove ci si ferma: da lì, a testate, si demolisce la catasta che pende sopra (scende di un posto a ogni colpo)
        g = b.x; b.water(19, 1.0f).flat(12);
        b.box(g + 2, R, "??"); b.box(g + 7, R, "RR"); for (int y = 18; y < 21; y++) b.box(g + 7, y, "??"); b.box(g + 12, R, "??"); b.box(g + 15, 25, "??");
        b.gem(g + 4.9f, 22.2f); b.gem(g + 10f, 21.6f); b.gem(g + 13.9f, 21.6f);
        b.route(0, g + 2, R, g + 7, R, g + 12, R, g + 15, 25); b.lay(g + 22, 3, 2); b.hog(g + 25, g + 20, g + 29);
        // 3. l'arco: si sale di gradino in gradino tenendo premuto, e si scende dall'altra parte
        g = b.x; b.water(27, 1.0f).flat(12);
        b.box(g + 2, R, "??"); b.box(g + 7, 24, "??"); b.box(g + 12, 22, "???"); b.box(g + 18, 24, "??"); b.box(g + 23, R, "??");
        b.gem(g + 5.6f, 20.5f); b.gem(g + 10.4f, 18.5f); b.gem(g + 12.5f, 17.4f); b.gem(g + 13.5f, 17.0f); b.gem(g + 14.5f, 17.4f); b.gem(g + 16.8f, 18.5f); b.gem(g + 21.6f, 20.5f);
        b.route(1, g + 2, R, g + 7, 24, g + 12.5f, 22, g + 18, 24, g + 23, R); b.pile(g + 30, "???", " ? "); b.snail(g + 36, g + 33, g + 38);
        // 4. le tre colonne: si entra dall'alto, si scende rimbalzando fino all'ultima, e dall'ultima si riparte per la cima della prossima
        g = b.x; b.water(20, 1.0f).flat(12);
        for (int k = 0; k < 3; k++) { for (int y = 23; y <= 26; y++) b.box(g + 3 + 5 * k, y, "??"); b.gem(g + 3.5f + 5 * k, 19.6f); b.gem(g + 3.5f + 5 * k, 18.2f); }
        b.route(1, g + 3, 23, g + 8, 23, g + 13, 23); b.lay(g + 23, 3, 2); b.beetle(g + 28);
        // 5. il pavimento: due strati di dieci casse. Più se ne prendono, meno ne resta sotto i piedi
        g = b.x; b.water(18, 1.0f).flat(28);
        b.box(g + 4, 25, "??????????"); b.box(g + 4, 26, "??????????"); for (int k = 0; k < 5; k++) b.gem(g + 4.5f + 2 * k, 21.8f - (k == 2 ? 0.6f : k % 4 == 0 ? 0 : 0.4f));
        b.route(0, g + 4, 25, g + 9, 25, g + 12, 25);
        // 6. sull'isola grande la torre a zigzag: tre piani sfalsati, si sale rompendo quello da cui si parte
        int q = g + 22; b.box(q, 25, "??"); b.box(q + 3, 23, "?????"); b.box(q + 9, 20, "?????"); b.box(q + 3, 17, "?????"); b.gem(q + 5, 20.2f); b.gem(q + 8.2f, 18.2f); b.gem(q + 11, 16.8f); b.gem(q + 8.2f, 14.6f); b.row(q + 4, 14, 3, 1);
        b.beetle(q + 13); b.lay(q + 12, 5, 2);
        // 7. il bivio: in basso si va di passo corto, sotto le casse; in alto, dopo il primo doppio salto, di passo lungo. In mezzo l'unica rinforzata:
        //    da lì si può anche tornare indietro a prendere la strada lasciata
        g = b.x; b.water(31, 1.0f).flat(13);
        for (int k = 0; k < 3; k++) { b.box(g + 2 + 4 * k, R, "??"); b.box(g + 19 + 4 * k, R, "??"); b.gem(g + 4.6f + 4 * k, 23.2f); b.gem(g + 21.6f + 4 * k, 23.2f); }
        b.box(g + 6, 20, "???"); b.box(g + 11, 20, "??"); b.box(g + 15, 25, "RR"); b.box(g + 19, 20, "???"); b.box(g + 25, 20, "???");
        b.gem(g + 3.6f, 18.6f); b.gem(g + 9.4f, 15.4f); b.gem(g + 14f, 17f); b.gem(g + 17.4f, 18.4f); b.gem(g + 23.2f, 15.2f); b.gem(g + 29.2f, 17f);
        b.route(0, g + 2, R, g + 6, R, g + 10, R, g + 15, 25, g + 19, R, g + 23, R, g + 27, R); b.route(1, g + 2, R, g + 6.5f, 20, g + 11, 20, g + 15, 25, g + 19.5f, 20, g + 25.5f, 20); b.hopper(g + 38, g + 32, g + 42);
        // 8. l'ultima: la scalinata, un respiro sulla rinforzata, e la fila alta fino in fondo. Sotto la fila, la cassa del gettone
        g = b.x; b.water(46, 1.0f).flat(40);
        b.box(g + 2, R, "??"); b.box(g + 7, 24, "??"); b.box(g + 12, 22, "??"); b.box(g + 17, 23, "RR"); b.box(g + 22, 20, "???"); b.box(g + 28, 19, "???"); b.box(g + 34, 20, "???"); b.box(g + 39, 22, "??"); b.box(g + 43, 24, "??");
        b.box(g + 28, 25, "???"); b.lv.coinCrate = new int[] {g + 29, 25}; b.box(g + 34, 25, "??"); b.box(g + 39, 26, "??");
        b.gem(g + 5.6f, 20.5f); b.gem(g + 10.6f, 18.4f); b.gem(g + 15.4f, 17.8f); b.gem(g + 20.4f, 17.6f); b.gem(g + 26f, 15.4f); b.gem(g + 32f, 14.8f); b.gem(g + 37.6f, 16f); b.gem(g + 41.7f, 18.2f); b.gem(g + 45.4f, 20.6f);
        b.route(1, g + 2, R, g + 7, 24, g + 12, 22, g + 17, 23, g + 22.5f, 20, g + 28.5f, 19, g + 34.5f, 20, g + 39, 22, g + 43, 24);
        // l'arrivo: l'ultima piramide, e il portone
        int e = g + 46; b.pile(e + 6, "?????", " ??? ", "  ?  "); b.beetle(e + 15); b.lay(e + 13, 3, 2);
        b.bloom(3, e + 18);
        return b.done(e + 22);
    }
    /** Casse sospese: la cima della fila sta alla riga row. */
    private void box(int c, int row, String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(c + i, row, s.charAt(i)); }
    private void route(int hold, float... at) { float[] r = new float[at.length + 1]; r[0] = hold; System.arraycopy(at, 0, r, 1, at.length); lv.routes.add(r); }

    private void deckCrates(int c, int row, String s) { for (int i = 0; i < s.length(); i++) lv.set(c + i, row - 1, s.charAt(i)); }

    /** Masso che spunta dal prato o dall'acqua: cima alla riga row, w x h caselle (2x1, 2x2, 3x2, 3x3). */
    private void rock(int c, int row, int w, int h) { for (int a = 0; a < w; a++) for (int y = 0; y < h; y++) lv.set(c + a, row + y, Level.UNDER); lv.boulders.add(new int[] {c, row, w, h}); }
    private void raft(float x0, float x1, float y, float ph, float per) { lv.movers.add(new float[] {Sky2D.LINE, x0, y, 3.6f, ph, x1, y, per, Classic2D.RAFT, 0}); }

    /**
     * Lungo il fiume: l'acqua, sempre più larga. Prima un ruscello, poi i massi da saltare, il ponte rotto, la zattera, due zattere che si danno il cambio.
     * Il segreto: l'ultima zattera non si ferma alla riva, entra in una grotta. Chi salta giù come sempre non la vede.
     */
    private static Level river(boolean crates) {
        FieldLevels b = new FieldLevels(61, crates ? 357 + 124 : 357, 36, 0, 16); b.more = crates;
        b.lv.classic = true;
        // 1. la sorgente: due ruscelli da un passo
        b.flat(17); int a = b.x; b.water(3, 1.0f).flat(12).water(4, 1.0f).flat(12); b.lay(8, 3, 2); b.leap(a, 16); b.beetle(a + 10); b.lay(a + 7, 2, 2); b.leap(a + 15, 16); b.lay(a + 24, 2, 2);
        // il carico che qualcuno ha perso nel fiume: casse in fila, a filo dell'acqua
        if (crates) { int g = b.room(Crates2D.BRIDGE, 10); b.on(16).bridge(g); b.snail(g + 20, g + 17, g + 23); }
        // 2. giù per il pendio, seguendo l'acqua; una quercia sulla riva
        int c2 = b.x; b.slide(4).flat(14); b.lay(c2, 4, 1); b.snail(c2 + 10, c2 + 6, c2 + 14); b.tree(c2 + 8, 16, 4); b.row(c2 + 8.5f, 16, 3, 1); b.lay(c2 + 6, 2, 2);
        // 3. i massi nel guado: a filo della riva, un salto alla volta
        int c3 = b.x; b.water(18, 1.0f).flat(11); b.rock(c3 + 3, 20, 2, 2); b.rock(c3 + 8, 19, 3, 3); b.rock(c3 + 14, 20, 2, 2);
        b.gem(c3 + 3.5f, 18.9f); b.row(c3 + 8.5f, 19, 2, 1); b.gem(c3 + 14.5f, 18.9f); b.hop(c3, 20); b.hop(c3 + 5, 20); b.hop(c3 + 11, 19); b.hopper(c3 + 24, c3 + 19, c3 + 27); b.lay(c3 + 20, 3, 2);
        // la chiatta: due strati di casse. Più se ne prendono, meno ne resta sotto i piedi
        if (crates) { int g = b.room(Crates2D.FLOOR, 12); b.on(20).floor(g); b.beetle(g + 24); b.hog(g + 27, g + 22, g + 28); }
        // 4. ancora giù; il ponte che qualcuno non ha finito, con la vespa di guardia
        int c4 = b.x; b.slide(4).flat(9); int l = b.x; b.water(27, 1.0f).flat(9); b.lay(c4, 4, 1); b.crates(c4 + 6, "??");
        b.pierAt(l, 24, 7); b.pierAt(l + 11, 24, 7); b.pierAt(l + 22, 24, 5); b.leap(l + 7, 24); b.leap(l + 18, 24); b.row(l + 2, 24, 2, 2); b.row(l + 12, 24, 3, 2); b.bee(l + 14, 21f, l + 11.3f, l + 17); b.row(l + 23, 24, 2, 2);
        // 5. il rialzo dell'istrice; di là la prima zattera
        int c5 = b.x; b.step(2).flat(12).slide(2).flat(9); int z = b.x; b.water(15, 1.0f).flat(10);
        b.hog(c5 + 7, c5 + 3, c5 + 10); b.lay(c5 + 2, 4, 2); b.crates(c5 + 11, "R"); b.lay(c5 + 12, 2, 1); b.raft(z + 0.4f, z + 11f, 24.75f, 0f, 7f); for (int i = 0; i < 4; i++) b.gem(z + 3f + 2.8f * i, 22.6f); b.beetle(z + 20);
        // la catasta che pende sull'acqua: ci si ferma sulla rinforzata e la si demolisce a testate
        if (crates) { int g = b.room(Crates2D.HANG, 10); b.on(24).hang(g); b.beetle(g + 24); }
        // 6. l'ultima discesa e il fiume largo: due zattere che si danno il cambio, in mezzo il masso; dall'alto, chi vuole passa sulle querce dell'isola
        int c6 = b.x; b.slide(4).flat(10); int w = b.x; b.water(13, 1.0f).flat(13).water(12, 1.0f); int f = 28;
        b.lay(c6, 4, 1); b.snail(c6 + 9, c6 + 6, c6 + 12); b.lay(c6 + 6, 3, 2); b.raft(w + 0.4f, w + 9f, f + 0.75f, 0f, 6.6f); for (int i = 0; i < 3; i++) b.gem(w + 3.2f + 2.9f * i, f - 1.4f);
        b.hog(w + 18, w + 15, w + 21); b.crates(w + 21, "??"); b.tree(w + 16, 24, 4); b.row(w + 16.5f, 24, 3, 1); b.lay(w + 16, 2, 2);
        // il guado coi massi alti, la vespa in mezzo
        b.rock(w + 29, f, 2, 2); b.rock(w + 34, f - 1, 2, 2); b.gem(w + 29.5f, f - 1.1f); b.gem(w + 34.5f, f - 2.1f); b.hop(w + 26, f); b.hop(w + 31, f); b.flat(13); b.lay(w + 40, 3, 2); b.bee(w + 44, f - 3f, w + 39, w + 49);
        // il fiume si divide in due: sotto si va di passo corto, sopra di passo lungo; in mezzo si può cambiare idea
        if (crates) { int g = b.room(Crates2D.FORK, 12); b.on(f).fork(g); b.hopper(g + 37, g + 33, g + 41); b.beetle(g + 40); }
        // 7. il lago sotto la rupe: la zattera porta alla parete, si salta su. (Restando a bordo si entra nella grotta)
        int g = b.x; b.water(20, 1.0f).step(3).flat(26);
        for (int c = g + 20; c < g + 31; c++) for (int y = f - 1; y < b.lv.h; y++) b.lv.set(c, y, Level.EMPTY);
        b.lv.darkRects.add(new int[] {g + 20, f - 1, g + 30, b.lv.h - 1}); b.lv.rivers.add(new float[] {g + 21f, g + 31.6f, f + 1f});
        b.raft(g + 0.5f, g + 26.5f, f + 0.75f, 0f, 13f); b.lv.coin = new float[] {g + 28.6f, f - 0.65f}; for (int i = 0; i < 4; i++) b.gem(g + 4f + 3.4f * i, f - 1.4f);
        // 8. sulla rupe: l'ultimo tratto all'asciutto, e il portone
        int e = g + 20; b.lay(e + 3, 3, 2); b.hopper(e + 12, e + 7, e + 15); if (crates) b.pile(e + 16, "???", " ? "); else b.crates(e + 16, "?R?"); b.beetle(e + 22); b.lay(e + 20, 3, 2);
        int c8 = b.x; b.slide(3).flat(12).climb(4).flat(40); b.lay(c8, 3, 1); b.hog(c8 + 8, c8 + 5, c8 + 12); b.lay(c8 + 5, 3, 2); b.lay(c8 + 15, 4, 1); b.snail(c8 + 24, c8 + 20, c8 + 27); b.lay(c8 + 21, 3, 2); if (crates) b.on(24).stack(c8 + 29, (int) b.surf(c8 + 29), 3);
        b.bloom(3, c8 + 30); b.lv.leaps.addAll(b.leaps);
        return b.done(c8 + 34);
    }

    /**
     * Fra le querce: due strade una sopra l'altra. In alto si va di chioma in chioma, e chi cade ritrova il prato; in basso ci sono casse e nemici. Le due si
     * dividono tre volte, ogni volta in un modo nuovo, e si ritrovano. Il gettone ce l'ha addosso l'aquila della radura: la si prende quando scende in picchiata.
     */
    private static Level woods(boolean crates) {
        FieldLevels b = new FieldLevels(62, crates ? 344 + 114 : 344, 30, 0, 26); b.more = crates;
        b.lv.classic = true;
        // 1. la prima quercia, bassa: ci si sale con un salto e si capisce che si può
        b.flat(28); b.lay(8, 3, 2); b.tree(17, 22, 4); b.row(17.5f, 22, 3, 1); b.beetle(23); b.lay(23, 3, 1);
        // la torre: tre piani sfalsati, alta come le querce. Si sale rompendo il piano da cui si parte
        if (crates) { int g = b.x; b.flat(24); b.on(26).tower(g + 2, true); b.beetle(g + 13); b.lay(g + 9, 3, 2); b.snail(g + 20, g + 17, g + 23); }
        // 2. la prima strada alta: quattro chiome che salgono e scendono. Sotto, l'istrice e la tartaruga fra le casse
        int c2 = b.x; b.flat(46);
        b.tree(c2 + 2, 21, 4); b.tree(c2 + 11, 20, 4); if (!crates) b.tree(c2 + 20, 21, 4); b.tree(c2 + 29, 20, 4); b.tree(c2 + 38, 22, 4);
        int[] q = {c2 + 2, 21, c2 + 11, 20, c2 + 20, 21, c2 + 29, 20, c2 + 38, 22}; if (crates) {      // la strada alta è interrotta: fra due chiome si passa rimbalzando su due casse
            b.canopy(new int[] {c2 + 2, 21, c2 + 11, 20}); b.canopy(new int[] {c2 + 29, 20, c2 + 38, 22});
            b.box(c2 + 18, 20, "??"); b.box(c2 + 23, 20, "??"); b.gem(c2 + 16.6f, 16.2f); b.gem(c2 + 21f, 16.6f); b.gem(c2 + 26.4f, 16.2f); b.pile(c2 + 34, "???", " ? ");
        } else b.canopy(q);
        b.lay(c2 + 5, 3, 2); b.hog(c2 + 13, c2 + 9, c2 + 17); b.crates(c2 + 19, "?R?"); b.snail(c2 + 28, c2 + 24, c2 + 32); b.lay(c2 + 25, 3, 2); if (!crates) b.crates(c2 + 35, "??"); b.beetle(c2 + 41);
        // lo stagno: le tre colonne
        if (crates) { int g = b.room(Crates2D.COLUMNS, 10); b.on(26).columns(g); b.hog(g + 25, g + 22, g + 28); }
        // 3. il rialzo: le strade si ritrovano davanti alla vespa
        int c3 = b.x; b.step(3).flat(18).slide(3).flat(8); b.lay(c3 + 3, 3, 2); b.bee(c3 + 9, 20f, c3 + 4, c3 + 15); b.crates(c3 + 1, "?"); b.lay(c3 + 12, 2, 2); b.lay(c3 + 18, 3, 1);
        // 4. la conca: chi scende trova casse, cavallette e l'istrice, chi resta in quota parte dal ciglio e non perde un metro
        int c4 = b.x; b.climb(4).flat(9).slide(4).flat(41).step(2).flat(3).step(2).flat(14);
        b.lay(c4 + 1, 3, 1); b.lay(c4 + 6, 2, 2); int[] q4 = {c4 + 18, 21, c4 + 27, 20, c4 + 36, 20, c4 + 45, 21, c4 + 53, 20};
        for (int i = 0; i < 5; i++) b.tree(q4[2 * i], q4[2 * i + 1], 4); b.canopy(q4); b.hop(c4 + 13, 22);
        b.pile(c4 + 24, "??", "?"); b.lay(c4 + 28, 2, 2); b.hopper(c4 + 37, c4 + 32, c4 + 43); b.pile(c4 + 46, "?R"); b.lay(c4 + 34, 3, 2); b.lay(c4 + 51, 2, 2); b.hog(c4 + 53, c4 + 50, c4 + 56); b.crates(c4 + 64, "R?"); b.beetle(c4 + 69);
        // 5. la radura dell'aquila: un prato largo e vuoto, si vede arrivare
        int c5 = b.x; b.slide(4).flat(30); b.lay(c5, 4, 1); b.lay(c5 + 8, 5, 4); b.lv.coinFoe = b.lv.enemies.size(); b.lv.enemies.add(new float[] {c5 + 18, 20.3f, Enemy.EAGLE, 0, 0});
        // lo stagno grande: la fila alta. La scalinata, un respiro sulla rinforzata, e via senza più fermarsi
        if (crates) { int g = b.room(Crates2D.HIGH, 14); b.on(26).high(g); b.beetle(g + 51); b.beetle(g + 55); }
        // 6. la grande quercia: qui la strada è una sola, su per i rami fino alla cima della rupe. In basso il giro delle casse
        int c6 = b.x; b.flat(22); b.tree(c6 + 2, 22, 4); b.tree(c6 + 10, 19, 4); b.tree(c6 + 3, 16, 4); b.tree(c6 + 12, 14, 4);
        b.row(c6 + 2.5f, 22, 3, 1); b.row(c6 + 10.5f, 19, 3, 1); b.row(c6 + 3.5f, 16, 3, 1); b.row(c6 + 12.5f, 14, 3, 1); b.bee(c6 + 12, 17f, c6 + 9.5f, c6 + 14.5f); if (crates) b.pile(c6 + 17, "???", " ? "); else b.crates(c6 + 17, "???"); b.snail(c6 + 12, c6 + 7, c6 + 15); b.lay(c6 + 8, 3, 2);
        int c7 = b.x; b.step(12).flat(14); b.lay(c7 + 3, 4, 2); b.hopper(c7 + 8, c7 + 4, c7 + 12);
        // 7. la discesa in due tempi, poi l'ultimo tratto con le due strade una vicina all'altra
        int c8 = b.x; b.slide(6).flat(12).slide(6).flat(32); b.lay(c8 + 1, 5, 1); b.hog(c8 + 11, c8 + 8, c8 + 15); b.lay(c8 + 9, 3, 2); b.lay(c8 + 19, 5, 1);
        int[] q8 = {c8 + 30, 22, c8 + 39, 21, c8 + 48, 22}; for (int i = 0; i < 3; i++) b.tree(q8[2 * i], q8[2 * i + 1], 4); b.canopy(q8); b.beetle(c8 + 32); b.crates(c8 + 37, "??R"); b.hog(c8 + 44, c8 + 41, c8 + 48); b.lay(c8 + 42, 3, 2);
        int c9 = b.x; b.climb(3).flat(36); b.lay(c9, 3, 1); b.snail(c9 + 10, c9 + 6, c9 + 13); b.lay(c9 + 7, 3, 2);
        b.bloom(3, c9 + 16); b.lv.leaps.addAll(b.leaps);
        return b.done(c9 + 20);
    }

    /** Una gemma sola in cima al salto che stacca dalla colonna edge: la prendono il tocco breve e il salto pieno. */
    private void hop(int edge, float row) { gem(edge + 1.8f, row - 5.1f); }

    /** Le gemme di una strada di chiome {colonna, riga, ...}: tre su ognuna e una sul salto che porta alla prossima, alla quota giusta. */
    private void canopy(int[] q) {
        for (int i = 0; i < q.length; i += 2) {
            row(q[i] + 0.5f, q[i + 1], 3, 1);
            if (i + 2 < q.length) hop(q[i] + 4, q[i + 1]);
        }
    }
    /** Ponte d'assi a filo della riva, coi pali corti piantati nell'acqua. */
    private void pierAt(int c, int row, int n) { deck(c, row, n, Classic2D.PLANK); for (float q = c + 0.6f; q < c + n; q += 3f) lv.posts.add(new float[] {q, row + 0.3f, lv.h}); }
}
