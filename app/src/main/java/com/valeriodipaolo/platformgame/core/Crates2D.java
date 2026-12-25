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
    void gem(float x, float y) { lv.shards.add(new float[] {x, y}); }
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
        if (three) { box(q + 3, R - 9, "?????"); gem(q + 8.2f, R - 11.4f); for (int i = 0; i < 3; i++) gem(q + 4 + i, R - 13.1f); }
    }
    /** Colonna da smontare rimbalzandoci sopra, con le gemme sulla sua verticale. */
    void stack(int c, int y, int n) { for (int k = 1; k <= n; k++) box(c, y - k, "?"); gem(c, y - n - 2.7f); gem(c, y - n - 4.1f); }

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
        if (id == 1) b.one(); else if (id == 13) b.three(); else b.five();
        lv.crated = true;
    }

    /** Da destra a sinistra, così le colonne di partenza restano quelle del livello di prima. */
    private void one() {
        // l'arrivo: l'arco, la torre e una fila di scarabei su cui rimbalzare
        clear(200, 212); sweep(205, 212); int g = open(203, ARCH, 34); arch(g); g += ARCH; tower(g + 4, false); beetle(g + 21, g + 19, g + 26); beetle(g + 24, g + 20, g + 28); snail(g + 28, g + 26, g + 30); stack(g + 32, R, 3); gem(g + 21, R - 4.4f); gem(g + 24, R - 4.4f);
        // il prato fiorito: le casse in terra, la colonna da smontare
        pile(161, R, "???", " ? "); foeAt(Enemy.HOG, 160, 170, 166, 165, 169);
        // lo stagno diventa il primo ponte di casse
        clear(136, 142); sweep(124, 141); void_(125, BRIDGE); bridge(125); beetle(146, 142, 148);
        // il boschetto: la piramide si scavalca o si smonta
        clear(82, 88); sweep(82, 89); pile(80, R, "?????", " ??? ", "  ?  "); gem(82, 4.2f); gem(82, 2.9f); foeAt(Enemy.HOG, 80, 90, 88, 86, 89);
        // la prima cassa: due, una sull'altra
        clear(15, 19); stack(17, R, 2);
    }

    private void three() {
        // l'ultimo tratto: il pavimento sopra l'ultimo burrone, poi la colonna davanti al portone
        clear(450, 456); stack(468, R, 3); hopper(472, 469, 476);
        int g = open(458, FLOOR, 10); floor(g); beetle(g + FLOOR + 4, g + FLOOR, g + FLOOR + 8);
        clear(414, 421); pile(414, R, "?????", " ??? ", "  ?  "); gem(416, 4.2f); gem(416, 2.9f);
        // dopo l'isolotto: le tre colonne, con la vespa che le attraversa
        g = open(378, COLUMNS, 9); columns(g); bee(g + 10, 3.4f, g + 2, g + 18); hog(g + COLUMNS + 5, g + COLUMNS + 2, g + COLUMNS + 8);
        clear(336, 342); pile(338, R, "???", " ? ");
        clear(314, 319); box(316, 4, "???");
        // la catasta appesa, prima della piramide di pietra
        clear(288, 294); g = open(291, HANG, 10); hang(g); beetle(g + HANG + 4, g + HANG + 1, g + HANG + 9); stack(288, R, 2);
        clear(100, 104); box(102, 5, "???"); box(103, 4, "?");
        // da pilastro a pilastro: su ognuno una cassa, e il salto dopo è un rimbalzo
        for (int c = 164; c <= 204; c += 5) { int y = 0; while (y < 12 && lv.get(c, y) != Level.STONE) y++; box(c, y - 1, "?"); for (float[] q : lv.shards) if (Math.abs(q[0] - c) < 0.6f) q[1] = Math.min(q[1], y - 3.2f); }
        pile(127, R, "??", "? "); pile(235, R, "??", "??");
        clear(50, 58); pile(48, R, "??", "??"); stack(52, R, 3);
        clear(8, 14); pile(10, R, "???", " ? ");
    }

    private void five() {
        // due strade fino in fondo: l'ultima è tutta di casse
        int g = open(352, ARCH, 9); arch(g); beetle(g + ARCH + 4, g + ARCH + 1, g + ARCH + 8);
        clear(308, 314); pile(308, R, "?????", " ??? ", "  ?  "); gem(310, 4.2f); gem(310, 2.9f);
        g = open(302, FLOOR, 8); floor(g); snail(g + FLOOR + 4, g + FLOOR + 1, g + FLOOR + 7);
        // fra i due muretti, invece di camminare: le tre colonne
        g = open(266, COLUMNS, 4); columns(g);
        clear(230, 236); box(231, 5, "???"); box(232, 4, "?");
        pile(208, R, "???", " ? ");
        clear(182, 188); g = open(184, BRIDGE, 9); bridge(g); hopper(g + BRIDGE + 4, g + BRIDGE + 1, g + BRIDGE + 7); bee(g + 7.5f, 5f, g + 1, g + 14);
        clear(136, 141); stack(139, R, 3); pile(145, R, "??", "??");
        clear(60, 74); box(61, 5, "???"); box(62, 4, "?"); box(69, 5, "???"); box(70, 4, "?");
        clear(30, 36); pile(31, R, "???", " ? ");
    }

    /** Il nemico di quel tipo fra le colonne a e b passa a fare la ronda fra lo e hi, partendo da x. */
    private void foeAt(int type, int a, int b, int x, int lo, int hi) { for (float[] e : lv.enemies) if (e.length > 2 && e[2] == type && e[0] >= a && e[0] <= b) { e[0] = x; e[3] = lo; e[4] = hi; return; } }
}
