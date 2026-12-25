package com.valeriodipaolo.platformgame.core;

/**
 * I livelli 2D rifatti con la grafica originale (Classic2D). Il percorso lo fa il terreno; intorno pochi elementi di un prato vero: querce su cui salire,
 * massi, ponti, casse posate a terra. Ogni livello ha una sua idea e la porta avanti dall'inizio alla fine:
 * "Le colline" (60), "Lungo il fiume" (61), "Fra le querce" (62); "Colline e casse" (63) è il primo pieno di casse e nemici. Il gettone è ogni volta un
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

    public static Level build(int id) { return id == 61 ? river() : id == 62 ? woods() : meadow(id); }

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
    private static Level meadow(int id) {
        FieldLevels b = new FieldLevels(id, 372, 28, 0, 26);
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
        b.lay(c5 + 1, 3, 1); b.lay(c5 + 6, 2, 2); b.tree(c5 + 17, 22, 4); b.tree(c5 + (id == 63 ? 24 : 25), 21, 4); b.row(c5 + 17.5f, 22, 3, 1); b.row(c5 + 25.5f, 21, 3, 1); b.hop(c5 + 12, 22); b.hop(c5 + 21, 22); b.hop(c5 + 29, 21);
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
        if (id == 63) b.crowd(c2, c3, c4, c5, c6, c7, top, c9);
        b.bloom(3, c9 + 58);
        b.lv.leaps.addAll(b.leaps);
        return b.done(c9 + 62);
    }


    /** Fila di casse, dal basso in alto: '?' di legno, 'R' rinforzata, ' ' niente. */
    private void pile(int c, String... rows) {
        int y = (int) surf(c) - 1;
        for (int k = 0; k < rows.length; k++) for (int i = 0; i < rows[k].length(); i++) { char q = rows[k].charAt(i); if (q != ' ' && lv.get(c + i, y - k) == Level.EMPTY) lv.set(c + i, y - k, q); }
    }

    /**
     * Le colline piene: stesso terreno, ma si può attraversare quasi tutto senza toccare terra. Il rimbalzo su una cassa sale di cinque caselle e, tenendo
     * avanti, arriva fino a sette caselle più in là: ogni gruppo di casse sta dove si ricade dal precedente, con un poco di margine, le gemme in cima all'arco (alto se si tiene premuto il salto, basso e di cinque caselle se si lascia fare al rimbalzo), i nemici a terra nei
     * vuoti (chi sbaglia li trova, chi rimbalza li scavalca). Sei movimenti, fra l'uno e l'altro si riprende fiato. Il gettone è nella cassa più in basso
     * della torre della valle: bisogna demolirla tutta, un rimbalzo alla volta. CheckField fa la strada correndo avanti da una cassa all'altra.
     */
    private void crowd(int c2, int c3, int c4, int c5, int c6, int c7, int top, int c9) {
        lv.shards.clear(); lv.enemies.clear(); leaps.clear(); lv.coin = null;
        for (int x = 0; x < lv.w; x++) for (int y = 0; y < lv.h; y++) if (lv.get(x, y) == Level.BONUS || lv.get(x, y) == Level.STEEL) lv.set(x, y, Level.EMPTY);
        // 1. la colonna: si rimbalza sul posto, una cassa in meno a ogni colpo, con le gemme sopra. Poi tre rimbalzi lunghi su per la collina
        lay(4, 2, 2); pile(8, "?", "?", "?"); gem(8, 20.4f); gem(8, 19.1f);
        chain(new int[] {13, 19, 25}, true, "??", "??", "??"); lay(22, 2, 1); lay(31, 3, 1); between(Enemy.BEETLE, 21, 24); between(Enemy.BEETLE, 27, 30);
        // 2. il passo corto: senza tenere premuto si va da una cassa all'altra; poi le torri crescono e si arriva di slancio sul rialzo
        chain(new int[] {36, 41, 45, 49, 53, 57}, false, "??", "??", "??", "RR/??", "RR/??/??", "RR/??/??/??"); lay(63, 3, 2); between(Enemy.BEETLE, 61, 65); between(Enemy.BEETLE, 63, 68);
        // 3. le casse sulla quercia, con la tartaruga sotto; poi giù dal ciglio e oltre il ruscello
        deckCrates(c3 + 15, 18, "????"); row(c3 + 15.5f, 14, 3, 1); between(Enemy.SNAIL, 73, 80); lay(73, 4, 2);
        chain(new int[] {82, 89, 96, 102}, true, "??", "RR/??/??", "??", "??/??"); between(Enemy.HOG, 91, 95); lay(92, 2, 2); lay(106, 4, 2); beetle(107); beetle(112); between(Enemy.ACORN, 105, 113);
        // 4. la strada alta: dalla riva su per le torri, sulle chiome e oltre, senza mai toccare la valle. Sotto si passa a piedi, fra i nemici
        chain(new int[] {115, 122, 127, 131, 137, 143}, true, "RR/??/??", "??/??", "RR/??/??", "RR/??/??/??", "??", "RR/??/??"); between(Enemy.HOG, 124, 126); between(Enemy.BEETLE, 139, 142); lay(140, 2, 2);
        deckCrates(150, 22, "????"); deckCrates(157, 21, "????"); arcs(151, 21); arcs(158, 20); chains.add(new int[] {1, 143, 151, 157, 165, 170, 176, 181});
        chain(new int[] {165}, true, "??/RR/??/??/??"); lv.coinCrate = new int[] {166, 25}; chain(new int[] {165, 170, 176, 181}, true, "", "??/??", "??", "??"); chains.remove(chains.size() - 1);
        lay(145, 4, 1); between(Enemy.HOG, 150, 155); between(Enemy.SNAIL, 156, 163); beetle(160); beetle(150); lay(151, 6, 2); between(Enemy.BEETLE, 178, 180); lay(178, 2, 2); lay(184, 4, 1);
        // 5. il ponte: due torri per prendere quota, poi si salta il pezzo che manca
        chain(new int[] {188, 194, 200, 205, 211}, true, "RR/??/??", "??/??", "??", "??", "???"); between(Enemy.HOG, 190, 193); lay(191, 2, 1); row(202, 26, 3, 1); row(215, 26, 3, 2); bee(218, 23f, 214.5f, 221);
        // 6. la grande salita: a ogni balza due gradini di casse, si sale rimbalzando fino in cima
        chain(new int[] {225, 231, 237, 243, 249, 255, 261}, true, "??/??", "??", "??/??", "??", "??/??", "??", "??"); between(Enemy.BEETLE, 227, 230); lay(228, 2, 1); between(Enemy.HOG, 233, 236); lay(234, 2, 1); between(Enemy.ACORN, 245, 248); lay(246, 2, 1); between(Enemy.BEETLE, 251, 253); between(Enemy.SNAIL, 257, 260); lay(258, 2, 1); between(Enemy.HOG, 263, 266);
        lay(top, 9, 1); deckCrates(top + 15, 14, "????"); row(top + 15.5f, 11, 3, 1);      // la quercia più alta: ci si arriva solo planando dalla cima
        // 7. il finale: prima il passo corto, poi il lungo, dal prato oltre il ruscello, al rialzo, alla valletta, fin sotto il portone
        chain(new int[] {281, 286, 290, 294}, false, "??", "??", "??", "RR/??"); chain(new int[] {294, 301, 306, 312, 318, 323, 330, 336, 342, 348}, true, "", "??", "??/??", "??", "??", "??/??", "??/??", "??/??", "??", "RR/??");
        between(Enemy.BEETLE, 276, 279); between(Enemy.BEETLE, 303, 305); between(Enemy.HOG, 314, 317); lay(315, 2, 1); between(Enemy.BEETLE, 320, 322); lay(326, 3, 1); between(Enemy.SNAIL, 332, 335); lay(333, 2, 1); lay(339, 3, 1); between(Enemy.HOG, 344, 347); lay(345, 2, 1); between(Enemy.SNAIL, 350, 356); between(Enemy.BEETLE, 351, 357); lay(351, 3, 2);
        for (int k = 0; k < chains.size(); k++) lv.chains.add(chains.get(k));
    }

    private final java.util.List<int[]> chains = new java.util.ArrayList<int[]>();
    /** Una fila di gruppi di casse su cui passare rimbalzando: at = prima colonna di ognuno; shape = righe dal basso separate da '/'. Fra l'uno e l'altro, le gemme sull'arco. */
    private void chain(int[] at, boolean hold, String... shape) {
        for (int k = 0; k < at.length; k++) {
            if (shape[k].isEmpty()) continue;                       // gruppo già messo da un'altra fila
            String[] rows = shape[k].split("/");
            int row = (int) surf(at[k]); for (int y = row - 1; y > 1; y--) if (lv.get(at[k], y) == Level.CLOUD && at[k] > 196 && at[k] < 222) { row = y; break; }
            for (int y = 0; y < rows.length; y++) deckCrates(at[k], row - y, rows[y]);
            if (k + 1 < at.length) { if (hold) arcs(at[k] + 1, row - rows.length); else gem(at[k] + 2.4f, row - rows.length - 4.0f); }
        }
        if (at.length > 1) { int[] c = new int[at.length + 1]; c[0] = hold ? 1 : 0; System.arraycopy(at, 0, c, 1, at.length); chains.add(c); }
    }
    /** Due gemme sull'arco del rimbalzo lungo che parte dal centro c di un gruppo con la cima alla riga r. */
    private void arcs(int c, int r) { gem(c + 1.9f, r - 5.3f); gem(c + 3.6f, r - 6.0f); }
    /** Un nemico a terra fra due gruppi, che va e viene fra le colonne a e b. */
    private void between(int type, int a, int b) { foe((a + b) / 2, type, a, b); }
    private void deckCrates(int c, int row, String s) { for (int i = 0; i < s.length(); i++) lv.set(c + i, row - 1, s.charAt(i)); }

    /** Masso che spunta dal prato o dall'acqua: cima alla riga row, w x h caselle (2x1, 2x2, 3x2, 3x3). */
    private void rock(int c, int row, int w, int h) { for (int a = 0; a < w; a++) for (int y = 0; y < h; y++) lv.set(c + a, row + y, Level.UNDER); lv.boulders.add(new int[] {c, row, w, h}); }
    private void raft(float x0, float x1, float y, float ph, float per) { lv.movers.add(new float[] {Sky2D.LINE, x0, y, 3.6f, ph, x1, y, per, Classic2D.RAFT, 0}); }

    /**
     * Lungo il fiume: l'acqua, sempre più larga. Prima un ruscello, poi i massi da saltare, il ponte rotto, la zattera, due zattere che si danno il cambio.
     * Il segreto: l'ultima zattera non si ferma alla riva, entra in una grotta. Chi salta giù come sempre non la vede.
     */
    private static Level river() {
        FieldLevels b = new FieldLevels(61, 357, 36, 0, 16);
        b.lv.classic = true;
        // 1. la sorgente: due ruscelli da un passo
        b.flat(17); int a = b.x; b.water(3, 1.0f).flat(12).water(4, 1.0f).flat(12); b.lay(8, 3, 2); b.leap(a, 16); b.beetle(a + 10); b.lay(a + 7, 2, 2); b.leap(a + 15, 16); b.lay(a + 24, 2, 2);
        // 2. giù per il pendio, seguendo l'acqua; una quercia sulla riva
        int c2 = b.x; b.slide(4).flat(14); b.lay(c2, 4, 1); b.snail(c2 + 10, c2 + 6, c2 + 14); b.tree(c2 + 8, 16, 4); b.row(c2 + 8.5f, 16, 3, 1); b.lay(c2 + 6, 2, 2);
        // 3. i massi nel guado: a filo della riva, un salto alla volta
        int c3 = b.x; b.water(18, 1.0f).flat(11); b.rock(c3 + 3, 20, 2, 2); b.rock(c3 + 8, 19, 3, 3); b.rock(c3 + 14, 20, 2, 2);
        b.gem(c3 + 3.5f, 18.9f); b.row(c3 + 8.5f, 19, 2, 1); b.gem(c3 + 14.5f, 18.9f); b.hop(c3, 20); b.hop(c3 + 5, 20); b.hop(c3 + 11, 19); b.hopper(c3 + 24, c3 + 19, c3 + 27); b.lay(c3 + 20, 3, 2);
        // 4. ancora giù; il ponte che qualcuno non ha finito, con la vespa di guardia
        int c4 = b.x; b.slide(4).flat(9); int l = b.x; b.water(27, 1.0f).flat(9); b.lay(c4, 4, 1); b.crates(c4 + 6, "??");
        b.pierAt(l, 24, 7); b.pierAt(l + 11, 24, 7); b.pierAt(l + 22, 24, 5); b.leap(l + 7, 24); b.leap(l + 18, 24); b.row(l + 2, 24, 2, 2); b.row(l + 12, 24, 3, 2); b.bee(l + 14, 21f, l + 11.3f, l + 17); b.row(l + 23, 24, 2, 2);
        // 5. il rialzo dell'istrice; di là la prima zattera
        int c5 = b.x; b.step(2).flat(12).slide(2).flat(9); int z = b.x; b.water(15, 1.0f).flat(10);
        b.hog(c5 + 7, c5 + 3, c5 + 10); b.lay(c5 + 2, 4, 2); b.crates(c5 + 11, "R"); b.lay(c5 + 12, 2, 1); b.raft(z + 0.4f, z + 11f, 24.75f, 0f, 7f); for (int i = 0; i < 4; i++) b.gem(z + 3f + 2.8f * i, 22.6f); b.beetle(z + 20);
        // 6. l'ultima discesa e il fiume largo: due zattere che si danno il cambio, in mezzo il masso; dall'alto, chi vuole passa sulle querce dell'isola
        int c6 = b.x; b.slide(4).flat(10); int w = b.x; b.water(13, 1.0f).flat(13).water(12, 1.0f); int f = 28;
        b.lay(c6, 4, 1); b.snail(c6 + 9, c6 + 6, c6 + 12); b.lay(c6 + 6, 3, 2); b.raft(w + 0.4f, w + 9f, f + 0.75f, 0f, 6.6f); for (int i = 0; i < 3; i++) b.gem(w + 3.2f + 2.9f * i, f - 1.4f);
        b.hog(w + 18, w + 15, w + 21); b.crates(w + 21, "??"); b.tree(w + 16, 24, 4); b.row(w + 16.5f, 24, 3, 1); b.lay(w + 16, 2, 2);
        // il guado coi massi alti, la vespa in mezzo
        b.rock(w + 29, f, 2, 2); b.rock(w + 34, f - 1, 2, 2); b.gem(w + 29.5f, f - 1.1f); b.gem(w + 34.5f, f - 2.1f); b.hop(w + 26, f); b.hop(w + 31, f); b.flat(13); b.lay(w + 40, 3, 2); b.bee(w + 44, f - 3f, w + 39, w + 49);
        // 7. il lago sotto la rupe: la zattera porta alla parete, si salta su. (Restando a bordo si entra nella grotta)
        int g = b.x; b.water(20, 1.0f).step(3).flat(26);
        for (int c = g + 20; c < g + 31; c++) for (int y = f - 1; y < b.lv.h; y++) b.lv.set(c, y, Level.EMPTY);
        b.lv.darkRects.add(new int[] {g + 20, f - 1, g + 30, b.lv.h - 1}); b.lv.rivers.add(new float[] {g + 21f, g + 31.6f, f + 1f});
        b.raft(g + 0.5f, g + 26.5f, f + 0.75f, 0f, 13f); b.lv.coin = new float[] {g + 28.6f, f - 0.65f}; for (int i = 0; i < 4; i++) b.gem(g + 4f + 3.4f * i, f - 1.4f);
        // 8. sulla rupe: l'ultimo tratto all'asciutto, e il portone
        int e = g + 20; b.lay(e + 3, 3, 2); b.hopper(e + 12, e + 7, e + 15); b.crates(e + 16, "?R?"); b.beetle(e + 22); b.lay(e + 20, 3, 2);
        int c8 = b.x; b.slide(3).flat(12).climb(4).flat(40); b.lay(c8, 3, 1); b.hog(c8 + 8, c8 + 5, c8 + 12); b.lay(c8 + 5, 3, 2); b.lay(c8 + 15, 4, 1); b.snail(c8 + 24, c8 + 20, c8 + 27); b.lay(c8 + 21, 3, 2);
        b.bloom(3, c8 + 30); b.lv.leaps.addAll(b.leaps);
        return b.done(c8 + 34);
    }

    /**
     * Fra le querce: due strade una sopra l'altra. In alto si va di chioma in chioma, e chi cade ritrova il prato; in basso ci sono casse e nemici. Le due si
     * dividono tre volte, ogni volta in un modo nuovo, e si ritrovano. Il gettone ce l'ha addosso l'aquila della radura: la si prende quando scende in picchiata.
     */
    private static Level woods() {
        FieldLevels b = new FieldLevels(62, 344, 30, 0, 26);
        b.lv.classic = true;
        // 1. la prima quercia, bassa: ci si sale con un salto e si capisce che si può
        b.flat(28); b.lay(8, 3, 2); b.tree(17, 22, 4); b.row(17.5f, 22, 3, 1); b.beetle(23); b.lay(23, 3, 1);
        // 2. la prima strada alta: quattro chiome che salgono e scendono. Sotto, l'istrice e la tartaruga fra le casse
        int c2 = b.x; b.flat(46);
        b.tree(c2 + 2, 21, 4); b.tree(c2 + 11, 20, 4); b.tree(c2 + 20, 21, 4); b.tree(c2 + 29, 20, 4); b.tree(c2 + 38, 22, 4);
        int[] q = {c2 + 2, 21, c2 + 11, 20, c2 + 20, 21, c2 + 29, 20, c2 + 38, 22}; b.canopy(q);
        b.lay(c2 + 5, 3, 2); b.hog(c2 + 13, c2 + 9, c2 + 17); b.crates(c2 + 19, "?R?"); b.snail(c2 + 28, c2 + 24, c2 + 32); b.lay(c2 + 25, 3, 2); b.crates(c2 + 35, "??"); b.beetle(c2 + 41);
        // 3. il rialzo: le strade si ritrovano davanti alla vespa
        int c3 = b.x; b.step(3).flat(18).slide(3).flat(8); b.lay(c3 + 3, 3, 2); b.bee(c3 + 9, 20f, c3 + 4, c3 + 15); b.crates(c3 + 1, "?"); b.lay(c3 + 12, 2, 2); b.lay(c3 + 18, 3, 1);
        // 4. la conca: chi scende trova casse, cavallette e l'istrice, chi resta in quota parte dal ciglio e non perde un metro
        int c4 = b.x; b.climb(4).flat(9).slide(4).flat(41).step(2).flat(3).step(2).flat(14);
        b.lay(c4 + 1, 3, 1); b.lay(c4 + 6, 2, 2); int[] q4 = {c4 + 18, 21, c4 + 27, 20, c4 + 36, 20, c4 + 45, 21, c4 + 53, 20};
        for (int i = 0; i < 5; i++) b.tree(q4[2 * i], q4[2 * i + 1], 4); b.canopy(q4); b.hop(c4 + 13, 22);
        b.pile(c4 + 24, "??", "?"); b.lay(c4 + 28, 2, 2); b.hopper(c4 + 37, c4 + 32, c4 + 43); b.pile(c4 + 46, "?R"); b.lay(c4 + 34, 3, 2); b.lay(c4 + 51, 2, 2); b.hog(c4 + 53, c4 + 50, c4 + 56); b.crates(c4 + 64, "R?"); b.beetle(c4 + 69);
        // 5. la radura dell'aquila: un prato largo e vuoto, si vede arrivare
        int c5 = b.x; b.slide(4).flat(30); b.lay(c5, 4, 1); b.lay(c5 + 8, 5, 4); b.lv.coinFoe = b.lv.enemies.size(); b.lv.enemies.add(new float[] {c5 + 18, 20.3f, Enemy.EAGLE, 0, 0});
        // 6. la grande quercia: qui la strada è una sola, su per i rami fino alla cima della rupe. In basso il giro delle casse
        int c6 = b.x; b.flat(22); b.tree(c6 + 2, 22, 4); b.tree(c6 + 10, 19, 4); b.tree(c6 + 3, 16, 4); b.tree(c6 + 12, 14, 4);
        b.row(c6 + 2.5f, 22, 3, 1); b.row(c6 + 10.5f, 19, 3, 1); b.row(c6 + 3.5f, 16, 3, 1); b.row(c6 + 12.5f, 14, 3, 1); b.bee(c6 + 12, 17f, c6 + 9.5f, c6 + 14.5f); b.crates(c6 + 17, "???"); b.snail(c6 + 12, c6 + 7, c6 + 15); b.lay(c6 + 8, 3, 2);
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
