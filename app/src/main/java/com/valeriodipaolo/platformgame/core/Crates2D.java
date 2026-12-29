package com.valeriodipaolo.platformgame.core;

/**
 * L'estate con le casse, versione 2D: le stanze da attraversare di cassa in cassa, prese da "Casse sul lago" e messe dentro gli altri livelli d'estate, ognuna
 * dove serve all'idea di quel livello. Sul legno si rimbalza e la cassa non c'è più; la rinforzata regge, e sta solo dove bisogna fermarsi. Le stanze lavorano
 * a partire dalla prima colonna di vuoto g e dalla riga del terreno R; le misure sono quelle provate in quel livello.
 */
final class Crates2D {
    final Level lv; int R;
    Crates2D(Level lv, int row) { this.lv = lv; R = row; }

    void box(int c, int row, String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(c + i, row, s.charAt(i)); }
    /** Le gemme sul salto servono a insegnarlo: solo nel livello 1, e sull'acqua del 13. Altrove le casse hanno già la loro dentro; prize = le poche che premiano una scelta. */
    boolean guide = true;
    void gem(float x, float y) { if (guide) prize(x, y); }
    void prize(float x, float y) { lv.shards.add(new float[] {x, y}); }
    void route(int hold, float... at) { float[] r = new float[at.length + 1]; r[0] = hold; System.arraycopy(at, 0, r, 1, at.length); lv.routes.add(r); }
    /** Pila da terra, dal basso in alto, coi piedi sulla riga y. */
    void pile(int c, int y, String... rows) { for (int k = 0; k < rows.length; k++) box(c, y - 1 - k, rows[k]); }
    void foe(float x, float y, int type, float lo, float hi) { lv.enemies.add(new float[] {x, y, type, lo, hi}); }

    static final int BRIDGE = 15, HANG = 19, ARCH = 27, COLUMNS = 20, FLOOR = 18, FORK = 31, HIGH = 46;

    /** Il ponte: tre coppie a filo di riva, una volta sola. */
    void bridge(int g) {
        for (int k = 0; k < 3; k++) { box(g + 2 + 4 * k, R, "??"); gem(g + 0.8f + 4 * k, R - 3.8f); } gem(g + 12.8f, R - 3.8f);
        route(0, g + 2, R, g + 6, R, g + 10, R);
    }
    /** La catasta appesa: la rinforzata è dove ci si ferma per demolirla a testate. */
    void hang(int g) {
        box(g + 2, R, "??"); box(g + 7, R, "RR"); for (int y = R - 8; y < R - 5; y++) box(g + 7, y, "??"); box(g + 12, R, "??"); box(g + 15, R - 1, "??");
        gem(g + 4.9f, R - 3.8f); gem(g + 10f, R - 4.4f); gem(g + 13.9f, R - 4.4f);
        route(0, g + 2, R, g + 7, R, g + 12, R, g + 15, R - 1);
    }
    /** L'arco: su tenendo premuto, giù dall'altra parte. */
    void arch(int g) {
        box(g + 2, R, "??"); box(g + 7, R - 2, "??"); box(g + 12, R - 4, "???"); box(g + 18, R - 2, "??"); box(g + 23, R, "??");
        gem(g + 5.6f, R - 5.5f); gem(g + 10.4f, R - 7.5f); gem(g + 12.5f, R - 8.6f); gem(g + 13.5f, R - 9f); gem(g + 14.5f, R - 8.6f); gem(g + 16.8f, R - 7.5f); gem(g + 21.6f, R - 5.5f);
        route(1, g + 2, R, g + 7, R - 2, g + 12.5f, R - 4, g + 18, R - 2, g + 23, R);
    }
    /** Le tre colonne: si entra dall'alto, si scende rimbalzando, dall'ultima cassa si riparte. */
    void columns(int g) {
        for (int k = 0; k < 3; k++) { for (int y = R - 3; y <= R; y++) box(g + 3 + 5 * k, y, "??"); gem(g + 3.5f + 5 * k, R - 6.4f); gem(g + 3.5f + 5 * k, R - 7.8f); }
        route(1, g + 3, R - 3, g + 8, R - 3, g + 13, R - 3);
    }
    /** Il pavimento a due strati: più casse si prendono, meno ne resta sotto i piedi. */
    void floor(int g) {
        box(g + 4, R - 1, "??????????"); box(g + 4, R, "??????????"); for (int k = 0; k < 5; k++) gem(g + 4.5f + 2 * k, R - 4.2f - (k == 2 ? 0.6f : k % 4 == 0 ? 0 : 0.4f));
        route(0, g + 4, R - 1, g + 9, R - 1, g + 12, R - 1);
    }
    /** Il bivio: sotto di passo corto, sopra di passo lungo; in mezzo la rinforzata, da cui si può tornare a prendere l'altra strada. */
    void fork(int g) {
        for (int k = 0; k < 3; k++) { box(g + 2 + 4 * k, R, "??"); box(g + 19 + 4 * k, R, "??"); gem(g + 4.6f + 4 * k, R - 2.8f); gem(g + 21.6f + 4 * k, R - 2.8f); }
        box(g + 6, R - 6, "???"); box(g + 11, R - 6, "??"); box(g + 15, R - 1, "RR"); box(g + 19, R - 6, "???"); box(g + 25, R - 6, "???");
        gem(g + 3.6f, R - 7.4f); gem(g + 9.4f, R - 10.6f); gem(g + 14f, R - 9f); gem(g + 17.4f, R - 7.6f); gem(g + 23.2f, R - 10.8f); gem(g + 29.2f, R - 9f);
        route(0, g + 2, R, g + 6, R, g + 10, R, g + 15, R - 1, g + 19, R, g + 23, R, g + 27, R); route(1, g + 2, R, g + 6.5f, R - 6, g + 11, R - 6, g + 15, R - 1, g + 19.5f, R - 6, g + 25.5f, R - 6);
    }
    /** La fila alta: la scalinata, un respiro sulla rinforzata, poi quattro salti lunghi senza più fermarsi. */
    void high(int g) {
        box(g + 2, R, "??"); box(g + 7, R - 2, "??"); box(g + 12, R - 4, "??"); box(g + 17, R - 3, "RR"); box(g + 22, R - 6, "???"); box(g + 28, R - 7, "???"); box(g + 34, R - 6, "???"); box(g + 39, R - 4, "??"); box(g + 43, R - 2, "??");
        gem(g + 5.6f, R - 5.5f); gem(g + 10.6f, R - 7.6f); gem(g + 15.4f, R - 8.2f); gem(g + 20.4f, R - 8.4f); gem(g + 26f, R - 10.6f); gem(g + 32f, R - 11.2f); gem(g + 37.6f, R - 10f); gem(g + 41.7f, R - 7.8f); gem(g + 45.4f, R - 5.4f);
        route(1, g + 2, R, g + 7, R - 2, g + 12, R - 4, g + 17, R - 3, g + 22.5f, R - 6, g + 28.5f, R - 7, g + 34.5f, R - 6, g + 39, R - 4, g + 43, R - 2);
    }
    /** La torre a zigzag, sul prato: piani sfalsati, si sale rompendo quello da cui si parte. */
    void tower(int q, boolean three) {
        box(q, R - 1, "??"); box(q + 3, R - 3, "?????"); box(q + 9, R - 6, "?????"); gem(q + 5, R - 5.8f); gem(q + 8.2f, R - 7.8f); gem(q + 11, R - 9.2f);
        if (three) { box(q + 3, R - 9, "?????"); gem(q + 8.2f, R - 11.4f); for (int i = 0; i < 3; i++) prize(q + 4 + i, R - 13.1f); }
    }
    /** Colonna da smontare rimbalzandoci sopra, con le gemme sulla sua verticale. */
    void stack(int c, int y, int n) { for (int k = 1; k <= n; k++) box(c, y - k, "?"); gem(c, y - n - 2.7f); gem(c, y - n - 4.1f); }

    // ------------------------------------------------------------------ le stesse figure, facili: larghe tre caselle, o sul prato

    /** Il ponte largo: terne, coi buchi di due caselle. */
    void wide(int g) {
        for (int k = 0; k < 3; k++) { box(g + 1 + 5 * k, R, "???"); if (k > 0) gem(g + 4.5f + 5 * (k - 1), R - 3.8f); } gem(g + 14f, R - 3.8f); gem(g - 0.5f, R - 3.8f);
        route(0, g + 1.5f, R, g + 6.5f, R, g + 11.5f, R);
    }
    /** Il tavolato: due strati di casse da riva a riva, senza buchi. */
    void deck(int g, int n) {
        for (int k = 0; k < n; k++) { box(g + k, R, "?"); box(g + k, R + 1, "?"); } for (int k = 2; k < n - 1; k += 3) gem(g + k, R - 3.4f);
        route(0, g + 1, R, g + n / 2, R, g + n - 3, R);
    }
    /** La catasta appesa, larga: ci si ferma su tre rinforzate. */
    void hangWide(int g) {
        box(g + 1, R, "???"); box(g + 6, R, "RRR"); for (int y = R - 8; y < R - 5; y++) box(g + 6, y, "???"); box(g + 11, R, "???"); box(g + 15, R - 1, "???");
        gem(g + 4.5f, R - 3.8f); gem(g + 9.6f, R - 4.4f); gem(g + 14f, R - 4.4f);
        route(0, g + 1.5f, R, g + 6.5f, R, g + 11.5f, R, g + 15.5f, R - 1);
    }
    /** Quattro colonne larghe, alte tre: si può sbagliare tre volte su ognuna. */
    void columnsWide(int g) {
        for (int k = 0; k < 4; k++) { for (int y = R - 2; y <= R; y++) box(g + 1 + 5 * k, y, "???"); }
        route(0, g + 1.5f, R - 2, g + 6.5f, R - 2, g + 11.5f, R - 2, g + 16.5f, R - 2);
    }
    /** La scala sul vuoto: tre cataste larghe, ciascuna un gradino più alta. */
    void stairsWide(int g) {
        for (int k = 0; k < 3; k++) for (int y = R - k; y <= R; y++) box(g + 1 + 6 * k, y, k == 2 ? "?????" : "????");
        route(0, g + 2f, R, g + 8f, R - 1, g + 14.5f, R - 2);
    }
    /** Mezzo bivio, largo 13: sotto terne quasi attaccate, sopra due mensole; dopo c'è un isolotto. */
    void forkHalf(int g) {
        for (int k = 0; k < 3; k++) box(g + 1 + 4 * k, R, "???"); box(g + 5, R - 6, "???"); box(g + 10, R - 6, "???");
        gem(g + 4f, R - 2.8f); gem(g + 8f, R - 2.8f); gem(g + 3.6f, R - 7.4f); gem(g + 9f, R - 9.4f); gem(g + 13.6f, R - 9f);
        route(0, g + 1.5f, R, g + 5.5f, R, g + 9.5f, R);
    }
    /** Sul prato, coppie da prendere rimbalzando; chi sbaglia è sull'erba. */
    void chain(int g, int n) { for (int k = 0; k < n; k++) { box(g + 5 * k, R - 1, "??"); if (k > 0) gem(g + 5 * k - 2f, R - 4.8f); } }
    /** L'arco sul prato. */
    void mound(int g) {
        box(g + 2, R - 1, "??"); box(g + 7, R - 3, "??"); box(g + 12, R - 5, "???"); box(g + 18, R - 3, "??"); box(g + 23, R - 1, "??");
        gem(g + 5.6f, R - 6f); gem(g + 10.4f, R - 7.6f); gem(g + 13f, R - 8.4f); gem(g + 16.8f, R - 7.6f); gem(g + 21.6f, R - 6f);
    }
    /** Le colonne sul prato, alte tre. */
    void pillars(int g) { for (int k = 0; k < 3; k++) { for (int y = R - 3; y < R; y++) box(g + 3 + 6 * k, y, "??"); gem(g + 3.5f + 6 * k, R - 5.7f); gem(g + 3.5f + 6 * k, R - 7.1f); } }
    /** La catasta appesa sul prato: la rinforzata è il gradino da cui la si demolisce. */
    void hangLow(int g) { box(g + 2, R - 1, "??"); box(g + 8, R - 1, "RR"); for (int y = R - 8; y < R - 5; y++) box(g + 8, y, "??"); box(g + 14, R - 1, "??"); gem(g + 5.6f, R - 4.8f); gem(g + 11.8f, R - 4.8f); }
    /** La catasta sul prato: due strati, dieci caselle. */
    void heap(int g) { box(g, R - 2, "??????????"); box(g, R - 1, "??????????"); for (int k = 0; k < 5; k++) gem(g + 0.5f + 2 * k, R - 5.4f); }
    /** Il bivio sul prato: sotto coppie, sopra mensole di tre. */
    void forkLow(int g) {
        for (int k = 0; k < 6; k++) { box(g + 2 + 5 * k, R - 1, "??"); if (k > 0) gem(g + 5 * k, R - 3.2f); }
        for (int k = 0; k < 4; k++) { box(g + 6 + 6 * k, R - 7, "???"); gem(g + 10 + 6 * k, R - 10.2f); }
        for (int i = 0; i < 3; i++) prize(g + 29 + i, R - 8.6f + i);      // in fondo alla strada alta, per chi non è mai caduto
    }
    /** La fila alta sopra il prato: chi cade ritrova l'erba e può riprovare dalla scalinata. */
    void highLow(int g) {
        box(g + 2, R - 1, "??"); box(g + 7, R - 3, "???"); box(g + 12, R - 5, "???"); box(g + 17, R - 4, "RRR"); box(g + 22, R - 7, "???"); box(g + 28, R - 8, "???"); box(g + 34, R - 7, "???"); box(g + 40, R - 5, "???");
        gem(g + 5.6f, R - 6.5f); gem(g + 10.6f, R - 8.6f); gem(g + 15.6f, R - 9.0f); gem(g + 20.9f, R - 9.4f); gem(g + 26.2f, R - 11.4f); gem(g + 32.2f, R - 11.8f); gem(g + 38.2f, R - 10.8f); prize(g + 45f, R - 6.8f); prize(g + 46f, R - 5.8f);
    }

    // ------------------------------------------------------------------ i livelli 1, 3 e 5: il percorso resta, le casse cambiano senso

    private void void_(int g, int n) { for (int x = g; x < g + n; x++) for (int y = R; y < lv.surfaceH; y++) lv.set(x, y, Level.EMPTY); }
    /** Apre lo spazio per una stanza alla colonna c: n colonne di vuoto e m di prato. Restituisce la prima colonna di vuoto. */
    private int open(int c, int n, int m) { lv.insert(c, n + m, R); void_(c, n); return c; }
    /** Via le casse appese, i mattoncini e le gemme fra le colonne a e b. */
    private void clear(int a, int b) {
        for (int x = a; x <= b; x++) for (int y = 0; y < R; y++) { char c = lv.get(x, y); if (Level.crate(c) || c == Level.BRICK || c == Level.SECRET) lv.set(x, y, Level.EMPTY); }
    }
    private void sweep(int a, int b) { for (int i = lv.shards.size() - 1; i >= 0; i--) if (lv.shards.get(i)[0] >= a && lv.shards.get(i)[0] <= b) lv.shards.remove(i); }
    private void beetle(int c) { foe(c, R - 1, Enemy.BEETLE, 0, 0); }
    private void beetle(int c, int lo, int hi) { foe(c, R - 1, Enemy.BEETLE, lo, hi); }
    private void hog(int c, int lo, int hi) { foe(c, R - 1, Enemy.HOG, lo, hi); }
    private void snail(int c, int lo, int hi) { foe(c, R - 1, Enemy.SNAIL, lo, hi); }
    private void hopper(int c, int lo, int hi) { foe(c, R - 1, Enemy.ACORN, lo, hi); }
    private void bee(float c, float y, float lo, float hi) { foe(c, y, Enemy.CROW, lo, hi); }

    static void apply(Level lv, int id) {
        Crates2D b = new Crates2D(lv, 10);
        for (int y = 0; y < lv.h; y++) for (int x = 0; x < lv.w; x++) if (lv.get(x, y) == Level.STEEL) lv.set(x, y, Level.BONUS);
        b.guide = id == 1;
        if (id == 1) { b.one(); for (int y = 0; y < lv.h; y++) for (int x = 0; x < lv.w; x++) if (lv.get(x, y) == Level.SPRING) lv.set(x, y, Level.GROUND); }      // niente fiori a molla: i rialzi si raggiungono anche senza
         else if (id == 13) b.three(); else if (id == 29) b.five(); else if (id == 3) b.leaves(); else if (id == 15) b.owls(); else b.burrs();
        if (lv.theme == 1) b.burrsUp();
        lv.shards.removeIf(q -> { int x = Math.round(q[0]), y = Math.round(q[1]); if (lv.solid(x, y)) return true;      // dove ora c'è una cassa: la gemma è dentro
            if (lv.theme == 1) for (int k = 1; k <= 3; k++) if (Level.crate(lv.get(x, y + k))) return true;      // e niente gemme sopra le casse
            return false; });
        lv.crated = true;
    }

    /** Da destra a sinistra, così le colonne di partenza restano quelle del livello di prima. */
    private void one() {
        // il primo livello non chiede precisione: tutte le figure sono sull'erba; sullo stagno di prima c'è una fila di casse che aiuta a passare
        clear(200, 212); sweep(205, 212); int g = open(203, 0, 61); mound(g); tower(g + 31, false); beetle(g + 50, g + 45, g + 52); stack(g + 56, R, 3);
        pile(161, R, "???", " ? "); foeAt(Enemy.HOG, 160, 170, 166, 165, 169);
        clear(136, 142); sweep(124, 141); box(126, R, "????"); gem(126, 5.2f); gem(127.5f, 4.8f); gem(129, 5.2f); route(0, 127, R); chain(133, 2);
        clear(82, 88); sweep(82, 89); pile(80, R, "?????", " ??? ", "  ?  "); gem(82, 4.2f); gem(82, 2.9f); foeAt(Enemy.HOG, 80, 90, 88, 86, 89);
        clear(15, 19); stack(17, R, 2);
    }

    private void three() {
        // l'unico passaggio sul vuoto: un tavolato senza buchi
        clear(450, 456); stack(468, R, 3); prize(472.6f, 1.6f); hopper(472, 469, 476);
        int g = open(458, 10, 18); deck(g, 10); chain(g + 13, 3);
        clear(414, 421); pile(414, R, "?????", " ??? ", "  ?  "); gem(416, 4.2f); gem(416, 2.9f);
        g = open(378, 0, 29); pillars(g + 2); beetle(g + 26, g + 23, g + 28);
        clear(336, 342); pile(338, R, "???", " ? ");
        clear(314, 319); box(316, 4, "???");
        clear(288, 294); g = open(291, 0, 29); hangLow(g + 3); beetle(g + 24, g + 21, g + 28); stack(288, R, 2);
        clear(100, 104); box(102, 5, "???"); box(103, 4, "?");
        // da pilastro a pilastro: su ognuno una cassa, e il salto dopo è un rimbalzo
        for (int c = 164; c <= 204; c += 5) { int y = 0; while (y < 12 && lv.get(c, y) != Level.STONE) y++; box(c, y - 1, "?"); final int cc = c; lv.shards.removeIf(q -> Math.abs(q[0] - cc) < 0.6f); }
        pile(127, R, "??", "? "); pile(235, R, "??", "??");
        clear(50, 58); pile(48, R, "??", "??"); stack(52, R, 3);
        clear(8, 14); pile(10, R, "???", " ? ");
    }

    private void five() {
        // due strade fino in fondo: sul vuoto si passa una volta, col ponte largo
        int g = open(352, 0, ARCH + 9); mound(g); beetle(g + ARCH + 4, g + ARCH + 1, g + ARCH + 8);
        clear(308, 314); pile(308, R, "?????", " ??? ", "  ?  "); gem(310, 4.2f); gem(310, 2.9f);
        g = open(302, 0, FLOOR + 8); box(g + 4, R - 2, "??????????"); box(g + 4, R - 1, "??????????"); for (int k = 0; k < 5; k++) gem(g + 4.5f + 2 * k, R - 5.4f); prize(g + 16.6f, R - 6.4f); prize(g + 17.7f, R - 5.6f); snail(g + FLOOR + 4, g + FLOOR, g + FLOOR + 7);
        g = open(266, 0, COLUMNS + 4); pillars(g);
        clear(230, 236); box(231, 5, "???"); box(232, 4, "?");
        pile(208, R, "???", " ? ");
        clear(182, 188); g = open(184, BRIDGE, 9); wide(g); hopper(g + BRIDGE + 5, g + BRIDGE + 3, g + BRIDGE + 8);
        clear(136, 141); stack(139, R, 3); pile(145, R, "??", "??");
        clear(60, 74); box(61, 5, "???"); box(62, 4, "?"); box(69, 5, "???"); box(70, 4, "?");
        clear(30, 36); pile(31, R, "???", " ? ");
    }

    // ------------------------------------------------------------------ l'autunno: livelli 14, 16 e 18

    /** Conca: due scale di casse che scendono una verso l'altra; ci si butta dentro rimbalzando e si risale dall'altra parte. */
    void hollow(int c) { for (int k = 0; k < 3; k++) { for (int j = 0; j < 3 - k; j++) { box(c + k, R - 1 - j, "?"); box(c + 8 - k, R - 1 - j, "?"); } } }
    /** Mensole di casse sopra chi fa la ronda: chi ci resta sopra non lo tocca nessuno, ma ogni salto ne consuma una. */
    void shelves(int c, int n, int row) { for (int k = 0; k < n; k++) box(c + 6 * k, row, "???"); }
    /** Il muro: alto quattro e largo due. Lo si sfonda con la giravolta, una fila per volta, o lo si scavalca smontandolo da sopra. */
    void wall(int c) { for (int y = R - 4; y < R; y++) box(c, y, "??"); }
    /** L'arco sul vuoto, largo: gradini di tre, con buchi di due. Lungo 27. */
    void archWide(int g) {
        box(g + 2, R, "???"); box(g + 7, R - 2, "???"); box(g + 12, R - 4, "????"); box(g + 18, R - 2, "???"); box(g + 23, R, "???");
        route(1, g + 2.5f, R, g + 7.5f, R - 2, g + 13f, R - 4, g + 18.5f, R - 2, g + 23.5f, R);
    }
    /** I mattoncini diventano casse: qui non si rompe altro. */
    private void noBricks() { for (int y = 0; y < lv.h; y++) for (int x = 0; x < lv.w; x++) if (lv.get(x, y) == Level.BRICK || lv.get(x, y) == Level.SECRET) lv.set(x, y, Level.BONUS); }

    /** 14 · Prato d'autunno: si ricomincia piano. Topi e ricci in basso, casse in alto; un ponte solo sul vuoto. Il gettone è lassù, nel buio della grotta. */
    private void leaves() {
        noBricks();
        final int M = Sections2D.BURROW_MORE;
        int g = open(222 + M, BRIDGE, 24); wide(g); hopper(g + BRIDGE + 5, g + BRIDGE + 3, g + BRIDGE + 8); wall(g + BRIDGE + 13); beetle(g + BRIDGE + 19, g + BRIDGE + 16, g + BRIDGE + 22);
        clear(126, 131); hollow(125); foeAt(Enemy.BEETLE, 132, 134, 135, 134, 136); foeAt(Enemy.BEETLE, 135, 135, 142, 140, 146);
        clear(70, 90); shelves(68, 3, 6); box(88, 4, "???"); prize(87.2f, 3.4f);
        clear(12, 16); pile(12, R, "???", " ? ");
        // i mucchi di foglie: uno solo ha il gettone, ed è sottoterra (Sections2D.burrow)
        for (int c : new int[] {29, 78, 123, 214 + M, 268 + M}) lv.leaves.add(new float[] {c, R, 0});
    }

    /** 16 · Castagne e gufi: sotto le tettoie cadono i ricci, sopra si corre sulle casse. Due passaggi sul vuoto, larghi. */
    private void owls() {
        noBricks();
        int g = open(438, COLUMNS, 8); columnsWide(g); snail(g + COLUMNS + 4, g + COLUMNS + 2, g + COLUMNS + 7);
        g = open(343, HANG, 8); hangWide(g); hog(g + HANG + 4, g + HANG + 2, g + HANG + 7);
        for (int c : new int[] {331, 264, 84, 59}) { int y = 0; while (y < 11 && lv.get(c, y) != Level.STONE) y++; final int a = c, z = c + 5; lv.shards.removeIf(q -> q[0] >= a - 0.5f && q[0] <= z && q[1] < 5f); box(c, y - 1, "???"); if (c != 59) box(c + 1, y - 2, "?"); }
        clear(175, 180); box(175, 6, "????"); wall(186); clear(306, 312);
        clear(251, 255); shelves(250, 2, 6);
        foeAt(Enemy.HOG, 318, 326, 321, 319, 324); pile(326, R, "??");      // un gradino per la tettoia: ci si sale anche col salto singolo
        // la strada sopra il torrente: ci si arriva in tre salti sulle casse appese al buco della rampa (o si passa di sotto), e di là si scende allo stesso modo
        box(204, R, "???"); box(242, R, "???");
        pile(212, R, "???", " ? "); hog(218, 216, 223); box(219, 5, "????"); foe(219.8f, 6f, Enemy.CHESTNUT, 0, 0); foe(221.8f, 6f, Enemy.CHESTNUT, 0, 0); for (int c = 216; c <= 223; c++) prize(c, R - 1);
        wall(225); foe(227f, 2.2f, Enemy.OWL, 219, 235);
        hopper(230, 228, 231); box(232, 5, "???"); foe(233f, 6f, Enemy.CHESTNUT, 0, 0); for (int c = 229; c <= 235; c++) prize(c, R - 1);
        // il gettone è dentro un masso crepato, in fondo alla strada di sopra che chi scende nel torrente non vede nemmeno. Lo spacca il riccio appeso lassù in alto, sotto
        // due casse da cui non passa nessuno: bisogna capirlo, e salire apposta a romperle rimbalzando sulla mensola
        lv.cracked = new int[] {237, R - 2}; for (int i = 0; i < 4; i++) lv.set(237 + i % 2, R - 2 + i / 2, Level.STONE);
        box(237, 1, "??"); lv.coin = null; lv.coinCrate = null; lv.coinFoe = lv.enemies.size(); foe(237.45f, 2f, Enemy.CHESTNUT, 0, 0);
        foeAt(Enemy.ACORN, 414, 418, 406.5f, 405, 409);
        box(415, 4, "?????"); foe(417.45f, 5f, Enemy.CHESTNUT, 0, 0);
    }

    /** Ogni riccio di castagno sta attaccato a qualcosa: al blocco poco sopra, o a tre casse messe lì per reggerlo. */
    private void burrsUp() {
        for (float[] e : lv.enemies) {
            if ((int) e[2] != Enemy.CHESTNUT) continue;
            int x = (int) Math.floor(e[0] + 0.4f), y = (int) Math.floor(e[1] - 0.3f);
            if (!lv.solid(x, y) && !lv.solid(x, y - 1)) box(x - 1, y - 1, "???");
            e[1] = lv.solid(x, y) ? y + 1 : y;
        }
    }

    /** 18 · Pioggia di ricci: le due strade di prima, sopra e sotto le tettoie; in più l'arco e le colonne sul vuoto. */
    private void burrs() {
        noBricks();
        int g = open(340, ARCH, 8); archWide(g); hog(g + ARCH + 4, g + ARCH + 2, g + ARCH + 7);
        foeAt(Enemy.ACORN, 290, 294, 301, 298.5f, 303.5f); pile(289, R, "?????", " ??? ", "  ?  ");
        g = open(186, COLUMNS, 7); stairsWide(g); snail(g + COLUMNS + 3, g + COLUMNS + 2, g + COLUMNS + 6);
        wall(142);
        lv.shards.removeIf(q -> q[0] >= 58 && q[0] <= 64 && q[1] < 5f); box(59, 4, "?????"); box(60, 3, "???");
        hollow(18); foeAt(Enemy.BEETLE, 25, 27, 29.5f, 28.4f, 31.5f);
    }

    /** Il nemico di quel tipo fra le colonne a e b passa a fare la ronda fra lo e hi, partendo da x. */
    private void foeAt(int type, int a, int b, float x, float lo, float hi) { for (float[] e : lv.enemies) if (e.length > 2 && e[2] == type && e[0] >= a && e[0] <= b) { e[0] = x; e[3] = lo; e[4] = hi; return; } }
}
