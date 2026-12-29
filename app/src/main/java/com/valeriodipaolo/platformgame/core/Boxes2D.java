package com.valeriodipaolo.platformgame.core;

/**
 * "Casse sul lago" (63) è piaciuto più di tutti: qui ce n'è uno per ogni tema. Fra un isolotto e l'altro c'è il vuoto (o l'acqua) e solo casse sospese; ogni stanza è una figura diversa, e ogni tema ci mette
 * del suo: le chiome delle querce (98), le cornici e gli aghi di ghiaccio (99), i soffioni (100), i serpentelli di lava che bruciano le casse (101), le cabine e il camino (102), le nuvole che viaggiano (103),
 * le raffiche (104), i nastri e i raggi (105). Due piani soli: il quadro sta fermo su quello in cui si è. Il gettone è ogni volta un particolare fuori posto.
 */
final class Boxes2D extends Worlds2D {
    private static final int R = 26, HIGH = R - 9;
    private int x; private boolean wet;
    private final Crates2D k;
    private Boxes2D(int id, int theme, int w, boolean wet) { super(id, theme, w, 34, R); this.wet = wet; lv.crateRooms = true; lv.frames = new int[] {7, 16, 22}; k = new Crates2D(lv, R); }

    static boolean has(int id) { return id >= 98 && id <= 105; }

    static Level build(int id) {
        switch (id) {
            case 98: return leaves();
            case 99: return frost();
            case 100: return seeds();
            case 101: return lava();
            case 102: return cliffs();
            case 103: return clouds();
            case 104: return canyon();
            default: return works();
        }
    }

    // ------------------------------------------------------------------ isolotti e vuoti

    private int gap(int n) { int g = x; if (wet) brook(x, n, R); x += n; return g; }
    private int isle(int n) { return isle(n, R); }
    private int isle(int n, int r) { int g = x; land(x, r, n); x += n; return g; }
    /** Isolotto con qualcuno di ronda e qualche gemma. */
    private int guard(int n, int r, int foe) { int g = isle(n, r); lay(g + 2, r, 3, 1); foe(g + n / 2f + 1, r, foe, g + 3, g + n - 2); return g; }
    private int guard(int n, int foe) { return guard(n, R, foe); }
    private void route(int hold, float... at) { k.route(hold, at); }
    private void start() { isle(20); lay(6, R, 2, 2); pile(12, R, "?", "?", "?", "?"); lay(15, R, 2, 2); }
    private Level end(int foe) { int e = isle(lv.w - x); pile(e + 6, R, "?????", " ??? ", "  ?  "); foe(e + 15, R, foe, e + 12, e + 19); lay(e + 13, R, 3, 2); return gate(e + 24, R); }

    private Level close(Level l) { bloom(4, l.w - 12); return l; }

    // ------------------------------------------------------------------ le figure (g = prima colonna di vuoto)

    /** Il ponte: n terne coi buchi di due. */
    private void bridge(int n) { int g = gap(5 * n + 1); float[] q = new float[2 * n]; for (int i = 0; i < n; i++) { box(g + 1 + 5 * i, R, "???"); q[2 * i] = g + 1.5f + 5 * i; q[2 * i + 1] = R; if (i > 0) gem(g - 0.5f + 5 * i, R - 3.8f); } route(0, q); }
    /** Quote a scelta, una terna ogni cinque colonne. */
    private int hills(int hold, int... up) { int n = up.length, g = gap(5 * n + 3); float[] q = new float[2 * n]; for (int i = 0; i < n; i++) { box(g + 2 + 5 * i, R - up[i], "???"); q[2 * i] = g + 2 + 5 * i; q[2 * i + 1] = R - up[i]; if (i > 0) gem(g + 0.6f + 5 * i, R - 5.4f - Math.max(up[i], up[i - 1]) * 0.9f); } route(hold, q); return g; }
    private void arch() { hills(1, 0, 2, 4, 4, 2, 0); }
    private void wave() { hills(1, 0, 2, 1, 3, 4, 2, 3, 0); }
    /** Colonne alte: si entra dall'alto, si scende rimbalzando e dall'ultima cassa si riparte per la cima della prossima. */
    private void columns(int n, int h) { int g = gap(5 * n + 2); float[] q = new float[2 * n]; for (int i = 0; i < n; i++) { for (int y = 0; y < h; y++) box(g + 2 + 5 * i, R - y, "???"); q[2 * i] = g + 2 + 5 * i; q[2 * i + 1] = R - h + 1; gem(g + 3 + 5 * i, R - h - 3.4f); } route(1, q); }
    /** Il pavimento a due strati. */
    private void floor(int n) { int g = gap(n + 4); String s = "??????????????????????".substring(0, n); box(g + 2, R - 1, s); box(g + 2, R, s); for (int i = 0; i < n / 3; i++) gem(g + 4.5f + 2.4f * i, R - 4.2f - 0.5f * (i % 2)); route(0, g + 4, R - 1, g + 9, R - 1, g + n - 1, R - 1); }
    /** La galleria: un soffitto di casse basso sopra il ponte, a ogni rimbalzo se ne sfonda una di testa. */
    private void tunnel(int n) { int g = gap(5 * n + 1); float[] q = new float[2 * n]; for (int i = 0; i < n; i++) { box(g + 1 + 5 * i, R, "???"); q[2 * i] = g + 1.5f + 5 * i; q[2 * i + 1] = R; } for (int c = g + 1; c < g + 5 * n - 1; c++) box(c, R - 6, "?"); route(0, q); }
    /** Due file: sotto di passo corto, sopra di passo lungo; la prima cassa, a mezza altezza, serve a scegliere. */
    private void twin(int n) {
        int g = gap(7 + 5 * n); box(g + 2, R - 2, "???"); float[] a = new float[2 * n + 2], b = new float[2 * n + 2]; a[0] = b[0] = g + 2; a[1] = b[1] = R - 2;
        for (int i = 0; i < n; i++) { int c = g + 7 + 5 * i, u = i % 2 == 0 ? 5 : 6; box(c, R - u, "???"); box(c, R, "???"); a[2 * i + 2] = b[2 * i + 2] = c; a[2 * i + 3] = R - u; b[2 * i + 3] = R; gem(c - 1.4f, R - u - 3.8f); }
        route(1, a);
    }
    /** Il passo lungo: buchi di quattro, si tiene premuto. */
    private void stride(int n) { int g = gap(7 * n + 1); float[] q = new float[2 * n]; for (int i = 0; i < n; i++) { box(g + 2 + 7 * i, R - 1 - i % 2, "???"); q[2 * i] = g + 2 + 7 * i; q[2 * i + 1] = R - 1 - i % 2; if (i > 0) gem(g + 7 * i, R - 6.2f); } route(1, q); }
    /** Su di gradino in gradino fino al piano di sopra (l'isolotto dopo comincia nove righe più su). */
    private void rise() { int g = gap(22); lv.wells.add(new int[] {g, g + 21, HIGH, R}); float[] q = new float[8]; for (int i = 0; i < 4; i++) { box(g + 2 + 5 * i, R - 1 - 2 * i, "???"); q[2 * i] = g + 2 + 5 * i; q[2 * i + 1] = R - 1 - 2 * i; gem(g + 5.6f + 5 * i, R - 6.2f - 2 * i); } route(1, q); }
    /** Giù dal piano di sopra, a grandi balzi. */
    private void fall() { int g = gap(23); lv.wells.add(new int[] {g, g + 22, HIGH, R}); box(g + 3, HIGH + 2, "???"); box(g + 9, HIGH + 5, "???"); box(g + 14, HIGH + 8, "???"); box(g + 19, R, "???"); gem(g + 7, HIGH - 0.6f); gem(g + 12.6f, HIGH + 2.6f); gem(g + 17.6f, HIGH + 5.4f); }
    /** In quota: terne sul filo del piano di sopra. */
    private void ridge(int... up) { int n = up.length, g = gap(5 * n + 3); for (int i = 0; i < n; i++) { box(g + 2 + 5 * i, HIGH - up[i], "???"); if (i > 0) gem(g + 0.6f + 5 * i, HIGH - 4.6f - Math.max(up[i], up[i - 1]) * 0.6f); } }
    /** La torre a zigzag su un isolotto: piani sfalsati, si sale rompendo quello da cui si parte. */
    private void tower(int g) { box(g, R - 1, "??"); box(g + 3, R - 3, "?????"); box(g + 9, R - 6, "?????"); box(g + 3, R - 9, "?????"); gem(g + 5, R - 5.8f); gem(g + 8.2f, R - 7.8f); gem(g + 11, R - 9.2f); }

    /** Nicchia sotto l'isolotto che comincia alla colonna c: la parete verso il vuoto è finta, ci si entra di lato. */
    private void niche(int c, int r) { fill(c, r - 2, c + 6, r - 1, Level.FAKE_GROUND); lv.hollows.add(new int[] {c, r - 2, c + 6, r - 1, 1}); lv.coin = new float[] {c + 5.2f, r - 1.1f}; }

    // ================================================================== autunno

    /** Casse fra le foglie. Le querce crescono in mezzo al fiume: sulle chiome ci si ferma. Il gettone: su un isolotto due casse non stanno sul prato, ci sono incassate dentro. */
    private static Level leaves() {
        Boxes2D b = new Boxes2D(98, 1, 395, true); b.start();
        b.bridge(3); b.guard(12, Enemy.BEETLE);
        b.arch(); b.guard(13, Enemy.HOG);
        int g = b.gap(39); b.box(g + 1, R, "???"); b.oak(g + 6, R - 2, 4); b.box(g + 12, R - 3, "???"); b.box(g + 17, R - 1, "???"); b.oak(g + 22, R - 3, 4); b.pile(g + 23, R - 3, "??"); b.box(g + 28, R - 4, "???"); b.box(g + 33, R - 1, "???"); b.gem(g + 10.6f, R - 6.4f); b.gem(g + 15.4f, R - 6.4f); b.gem(g + 26.6f, R - 8.0f); b.lay(g + 6, R - 2, 4, 1);
        b.guard(14, Enemy.ACORN);
        b.tunnel(4); int s = b.guard(18, Enemy.HOG);
        // tutte le casse stanno sul prato, queste due ci sono incassate dentro
        b.fill(s + 7, R, s + 8, R + 4, Level.EMPTY); b.box(s + 7, R, "??"); b.lv.hollows.add(new int[] {s + 7, R + 1, s + 8, R + 4, 1}); b.niche(s + 9, R + 5); b.fill(s + 7, R + 5, s + 16, R + 5, Level.GROUND); b.lv.set(s + 7, R + 2, Level.STONE);
        b.columns(4, 4); b.guard(13, Enemy.BEETLE);
        b.rise(); b.guard(12, HIGH, Enemy.ACORN); b.ridge(0, 1, 3, 1); b.isle(6, HIGH); b.fall(); b.guard(12, Enemy.HOG);
        b.wave();
        return b.close(b.end(Enemy.BEETLE));
    }
    private void oak(int c, int r, int n) { deck(c, r, n, n == 4 ? Classic2D.OAK : Classic2D.OAK_S); lv.posts.add(new float[] {c + n / 2f, r + 1.6f, lv.h + 0.12f, 1f}); }

    // ================================================================== inverno

    /** Casse sul ghiaccio. Fra una cassa e l'altra ci sono le cornici di neve, che cedono sotto i piedi. Il gettone: su un isolotto, la neve ha una crepa e sopra pende un ago solo. */
    private static Level frost() {
        Boxes2D b = new Boxes2D(99, 2, 399, true); b.start();
        b.bridge(3); b.guard(12, Enemy.PENGUIN);
        int g = b.gap(33); for (int i = 0; i < 3; i++) { b.box(g + 1 + 11 * i, R - i % 2, "???"); if (i < 3) b.planks(g + 6 + 11 * i, R - 1, 4); b.gem(g + 5 + 11 * i, R - 5f); b.gem(g + 8 + 11 * i, R - 2.6f); }
        b.guard(13, Enemy.HOG);
        b.columns(4, 3); b.guard(13, Enemy.ACORN);
        b.rise(); int h = b.guard(26, HIGH, Enemy.PENGUIN); b.ridge(1, 3, 2, 4, 1); b.isle(6, HIGH); b.fall();
        // l'ago solitario: si stacca alle spalle di chi passa di corsa; chi si volta vede che sotto la neve era vuoto
        int t = h + 9; b.fill(t, 0, t + 3, HIGH - 8, Level.GROUND); b.needle(t + 1, HIGH - 7, 0.1f); b.thin(t, HIGH, 4, 1); b.fill(t, HIGH + 1, t + 10, HIGH + 3, Level.FAKE_GROUND); b.lv.hollows.add(new int[] {t, HIGH + 1, t + 10, HIGH + 3, 4}); b.lv.coin = new float[] {t + 9.2f, HIGH + 2.9f};
        b.guard(13, Enemy.HOG);
        b.floor(14); b.guard(13, Enemy.ACORN);
        g = b.gap(43); b.box(g + 2, R, "???"); b.planks(g + 7, R - 2, 4); b.box(g + 13, R - 4, "???"); b.planks(g + 18, R - 5, 4); b.box(g + 24, R - 4, "???"); b.box(g + 29, R - 2, "???"); b.planks(g + 34, R - 1, 4); b.box(g + 40, R, "??"); b.gem(g + 8, R - 4.4f); b.gem(g + 11.6f, R - 7.4f); b.gem(g + 19, R - 7.4f); b.gem(g + 27.6f, R - 8f); b.gem(g + 35, R - 3.4f);
        b.guard(13, Enemy.PENGUIN);
        b.twin(5);
        return b.close(b.end(Enemy.HOG));
    }

    // ================================================================== primavera

    /** Casse e soffioni. I semi portano da un gruppo di casse all'altro. Il gettone: un soffione va dalla parte sbagliata, e passa sotto l'isolotto da cui si è partiti. */
    private static Level seeds() {
        Boxes2D b = new Boxes2D(100, 4, 399, true); b.start();
        b.bridge(3); b.guard(13, Enemy.FROG);
        int g = b.gap(30); b.box(g + 1, R - 1, "???"); b.seed(g + 6, R - 2, 1.7f, 1.0f, 2.4f); b.box(g + 13, R - 2, "???"); b.seed(g + 18, R - 3, 1.7f, 1.0f, 2.4f); b.box(g + 25, R - 3, "???"); for (int i = 0; i < 2; i++) { b.gem(g + 7 + 12 * i, R - 5.4f - i); b.gem(g + 9 + 12 * i, R - 5f - i); }
        b.guard(13, Enemy.ACORN);
        b.tunnel(4); b.guard(13, Enemy.HOG);
        b.rise(); int h = b.guard(13, HIGH, Enemy.FROG);
        g = b.gap(43); b.box(g + 2, HIGH - 1, "???"); b.seed(g + 7, HIGH - 2, 1.7f, 0.9f, 2.4f); b.box(g + 14, HIGH - 2, "???"); b.box(g + 19, HIGH - 3, "???"); b.seed(g + 24, HIGH - 2, 1.7f, 0.9f, 2.4f); b.box(g + 31, HIGH - 1, "???"); b.box(g + 36, HIGH, "???"); b.gem(g + 8, HIGH - 5.2f); b.gem(g + 10, HIGH - 5f); b.gem(g + 17.6f, HIGH - 6.4f); b.gem(g + 25, HIGH - 5.2f); b.gem(g + 27, HIGH - 5f);
        // quello che torna indietro
        b.seed(g + 5, HIGH + 4, -1.5f, 0.0f, 4.0f); b.niche(h + 6, HIGH + 5); b.fill(h + 6, HIGH + 5, h + 12, HIGH + 5, Level.GROUND);
        b.isle(6, HIGH); b.fall(); b.guard(13, Enemy.HOG);
        b.columns(4, 4); b.guard(13, Enemy.PLANT);
        b.stride(4); b.guard(13, Enemy.FROG);
        b.wave();
        return b.close(b.end(Enemy.ACORN));
    }

    // ================================================================== fuoco

    /** Casse sulla lava. Dalla lava guizzano i serpentelli, e la cassa che hanno sopra brucia: non si aspetta troppo. Il gettone: in un vuoto non c'è il bagliore, e in fondo si sta in piedi. */
    private static Level lava() {
        Boxes2D b = new Boxes2D(101, 3, 392, false); b.start();
        int g = b.x; b.bridge(3); b.laps(g, 4, 9, 14); b.guard(13, Enemy.SALAMANDER);
        g = b.x; b.arch(); b.laps(g, 5.5f, 15.5f, 25.5f); b.guard(13, Enemy.BEETLE);
        g = b.x; b.floor(16); b.laps(g, 6, 11, 16); b.guard(13, Enemy.SALAMANDER);
        // il vuoto senza bagliore
        g = b.x; b.gap(4); b.fill(g, R + 5, g + 3, 33, Level.GROUND); b.fill(g - 7, R + 5, g - 1, R + 5, Level.GROUND); b.fill(g - 7, R + 3, g - 1, R + 4, Level.FAKE_GROUND); b.lv.hollows.add(new int[] {g - 7, R + 3, g - 1, R + 4, 1}); b.lv.coin = new float[] {g - 5.8f, R + 3.9f}; b.ledge(g + 2, R + 2, 2);
        b.guard(12, Enemy.HOG);
        g = b.x; b.twin(5); b.laps(g, 11, 21, 31); b.guard(13, Enemy.SALAMANDER);
        b.rise(); b.guard(12, HIGH, Enemy.ACORN); b.ridge(0, 2, 4, 2); b.isle(6, HIGH); b.fall(); b.guard(13, Enemy.SALAMANDER);
        g = b.x; b.columns(4, 4); b.laps(g, 6, 16); b.guard(13, Enemy.HOG);
        g = b.x; b.stride(5); b.laps(g, 6, 13, 20, 27);
        return b.close(b.end(Enemy.SALAMANDER));
    }
    private void laps(int g, float... at) { for (int i = 0; i < at.length; i++) lv.enemies.add(new float[] {g + at[i] + 0.15f, lv.h - 0.4f, Enemy.LAPILLO, 2.8f + 0.25f * (i % 3), 9.0f}); }

    // ================================================================== montagna

    /** Casse nel vuoto. Da un picco all'altro: le cabine che vanno e vengono, il camino coi ferri. Il gettone: una cabina scende più del necessario, e là sotto la parete ha un'ombra che non torna. */
    private static Level cliffs() {
        Boxes2D b = new Boxes2D(102, 9, 392, false); Level lv = b.lv; b.start();
        b.bridge(3); b.guard(13, Enemy.BEETLE);
        b.wave(); b.guard(13, Enemy.HOG);
        int g = b.gap(41); b.box(g + 1, R - 1, "???"); b.lift(g + 6, R - 1, g + 13, R - 3, 3.4f, 0f, 5.5f, 8); b.box(g + 19, R - 3, "???"); b.box(g + 24, R - 5, "???"); b.lift(g + 29, R - 4, g + 34, R, 3.4f, 0.5f, 5.5f, 8); b.gem(g + 10, R - 5f); b.gem(g + 13, R - 5.6f); b.gem(g + 22.6f, R - 8f); b.gem(g + 32, R - 6f);
        b.guard(13, Enemy.ACORN);
        // casse dentro il camino: si sale a rimbalzi da una parete all'altra e si sbuca in cresta
        g = b.isle(6); b.fill(g + 1, HIGH - 0, g + 5, R - 4, Level.GROUND); int c = b.isle(5); int w = b.isle(8, HIGH); lv.hollows.add(new int[] {g + 1, R - 3, c + 4, R - 1, 2}); lv.hollows.add(new int[] {c, HIGH + 1, c + 4, R - 4, 2}); lv.flues.add(new int[] {c, c + 4, HIGH - 1, R - 4}); b.box(c, R - 5, "??"); b.box(c + 3, HIGH + 2, "??");
        b.ridge(1, 3, 4, 2); int s = b.isle(9, HIGH);
        // la cabina che scende troppo: la nicchia sta sotto il ciglio di partenza
        g = b.gap(27); b.lift(g + 1, HIGH + 6, g + 1, HIGH - 1, 3.4f, 0f, 7f, 0); b.box(g + 7, HIGH + 1, "???"); b.box(g + 12, HIGH + 4, "???"); b.box(g + 17, HIGH + 7, "???"); b.box(g + 22, R, "???"); b.gem(g + 10.6f, HIGH - 2f); b.gem(g + 15.6f, HIGH + 1f); b.gem(g + 20.6f, HIGH + 4f);
        b.fill(s + 2, HIGH + 4, s + 8, HIGH + 5, Level.FAKE_GROUND); lv.hollows.add(new int[] {s + 2, HIGH + 4, s + 8, HIGH + 5, 2}); lv.coin = new float[] {s + 3f, HIGH + 4.9f};
        b.guard(13, Enemy.HOG);
        b.columns(4, 4); b.guard(13, Enemy.BEETLE);
        b.twin(5); b.guard(13, Enemy.ACORN);
        b.stride(4);
        b.firs(R, 3.2f, 4, 17);
        return b.close(b.end(Enemy.HOG));
    }

    // ================================================================== cielo

    /** Casse fra le nuvole. Le nuvole piccole viaggiano; le casse no. Il gettone: una nuvola gira per conto suo, in alto, lontano dalla strada: porta dove non si vede. */
    private static Level clouds() {
        Boxes2D b = new Boxes2D(103, 5, 413, false); Level lv = b.lv; b.start();
        b.bridge(4); b.isle(12); b.lay(b.x - 9, R, 3, 1);
        b.arch(); b.isle(12); b.lay(b.x - 9, R, 3, 1);
        int g = b.gap(42); b.box(g + 1, R - 1, "???"); b.drift(g + 6, R - 2, g + 13, R - 2, 0f); b.box(g + 19, R - 3, "???"); b.box(g + 24, R - 5, "???"); b.drift(g + 29, R - 4, g + 35, R - 2, 0.5f); b.gem(g + 10, R - 5.4f); b.gem(g + 13, R - 5.8f); b.gem(g + 22.6f, R - 8f); b.gem(g + 32, R - 7f); b.bee(g + 20, R - 8.5f, g + 12, g + 30);
        b.isle(12); b.lay(b.x - 9, R, 3, 1);
        b.rise(); int h = b.isle(13, HIGH); b.lay(h + 2, HIGH, 3, 1);
        b.ridge(1, 3, 4, 2, 4, 1); b.isle(7, HIGH); b.fall(); b.isle(12); b.lay(b.x - 9, R, 3, 1);
        // la nuvola che se ne va per conto suo
        b.drift(h + 3, HIGH - 4, h - 15, HIGH - 5, 0f); b.fill(h - 22, HIGH - 5, h - 18, HIGH - 5, Level.CLOUD); lv.coin = new float[] {h - 21f, HIGH - 6.1f};
        b.tunnel(5); b.isle(12); b.lay(b.x - 9, R, 3, 1);
        b.stride(5); b.isle(12); b.lay(b.x - 9, R, 3, 1);
        b.twin(5);
        int e = b.isle(lv.w - b.x); b.pile(e + 6, R, "?????", " ??? ", "  ?  "); b.lay(e + 13, R, 3, 2);
        return b.close(b.gate(e + 24, R));
    }
    private void drift(float x0, float y0, float x1, float y1, float phase) { lv.movers.add(new float[] {Sky2D.LINE, x0, y0, 3.2f, phase, x1, y1, 6f, 0f}); }

    // ================================================================== deserto

    /** Casse nel canyon. Quando soffia, il vento spinge anche in volo: si aspetta che cali, o si va con lui. Il gettone: un cactus è cresciuto dove non c'è terra. */
    private static Level canyon() {
        Boxes2D b = new Boxes2D(104, 7, 395, false); Level lv = b.lv; b.start();
        b.bridge(3); b.guard(13, Enemy.BEETLE);
        b.columns(4, 3); b.guard(13, Enemy.ACORN);
        int g = b.gap(33); for (int i = 0; i < 6; i++) { b.box(g + 2 + 5 * i, R - (i % 3 == 1 ? 2 : 0), "???"); if (i > 0) b.gem(g + 0.6f + 5 * i, R - 5.6f); } lv.gusts.add(new float[] {g - 3, g + 36, 4.6f, 0f, 3.6f});
        b.guard(14, Enemy.HOG);
        b.wave(); b.guard(13, Enemy.BEETLE);
        b.rise(); b.guard(12, HIGH, Enemy.ACORN); b.ridge(0, 2, 3, 1); int s = b.isle(10, HIGH);
        // il cactus sul vuoto: sta su una mensola di sabbia, sotto il ciglio, e dietro c'è posto
        g = b.x; b.fall(); lv.set(g, HIGH + 5, Level.STONE); lv.set(g + 1, HIGH + 5, Level.STONE); lv.decor.add(new float[] {Img.DE_CACTUS, g - 0.1f, HIGH + 5 - 2.94f, 1.8f, 3.0f, 0}); b.fill(s + 3, HIGH + 3, s + 9, HIGH + 4, Level.FAKE_GROUND); lv.hollows.add(new int[] {s + 3, HIGH + 3, s + 9, HIGH + 4, 1}); lv.coin = new float[] {s + 4f, HIGH + 3.9f};
        b.guard(13, Enemy.HOG);
        g = b.gap(38); for (int i = 0; i < 7; i++) { b.box(g + 2 + 5 * i, R - new int[] {0, 2, 4, 3, 4, 2, 0}[i], "???"); if (i > 0) b.gem(g + 0.6f + 5 * i, R - 8.4f); } lv.gusts.add(new float[] {g - 3, g + 41, 5.0f, 0.4f, -3.2f});
        b.guard(13, Enemy.BEETLE);
        b.tunnel(4);
        return b.close(b.end(Enemy.ACORN));
    }

    // ================================================================== fabbrica

    /** Catena di casse. I nastri portano avanti e indietro, i raggi si accendono a tempo: si passa fra un lampo e l'altro. Il gettone: un raggio è sempre spento. Perché metterlo lì, allora? */
    private static Level works() {
        Boxes2D b = new Boxes2D(105, 8, 391, false); Level lv = b.lv; b.start();
        b.bridge(3); b.guard(13, Enemy.BEETLE);
        int g = b.gap(39); b.box(g + 2, R - 1, "???"); b.track(g + 7, R - 1, 6, 3.0f); b.box(g + 16, R - 2, "???"); b.track(g + 21, R - 3, 6, -2.8f); b.box(g + 30, R - 3, "???"); b.box(g + 35, R - 1, "???"); b.gem(g + 9, R - 2.1f); b.gem(g + 11, R - 2.1f); b.gem(g + 14.6f, R - 6f); b.gem(g + 23, R - 4.1f); b.gem(g + 25, R - 4.1f); b.gem(g + 33.6f, R - 7f);
        b.guard(13, Enemy.HOG);
        b.tunnel(4); b.guard(13, Enemy.ACORN);
        // terne e raggi: uno ogni due salti
        g = b.gap(43); for (int i = 0; i < 4; i++) { b.box(g + 2 + 11 * i, R - 1, "???"); if (i < 3) { b.track(g + 7 + 11 * i, R - 1, 4, 0f); lv.beams.add(new float[] {g + 11.0f + 11 * i, R - 9, R + 1, 3.0f, 0.33f * i}); b.gem(g + 8.5f + 11 * i, R - 2.1f); } }
        b.guard(13, Enemy.BEETLE);
        b.rise(); int h = b.guard(13, HIGH, Enemy.HOG); b.ridge(1, 3, 2, 4); int s = b.isle(9, HIGH); b.fall();
        // il raggio spento: sbarra una nicchia nel fianco dell'isolotto alto, dalla parte del vuoto
        lv.beams.add(new float[] {h + 13f, HIGH + 1, HIGH + 5, 1e6f, 0.2f}); b.track(h + 13, HIGH + 5, 3, 0f); b.fill(h + 6, HIGH + 3, h + 12, HIGH + 4, Level.FAKE_GROUND); lv.hollows.add(new int[] {h + 6, HIGH + 3, h + 12, HIGH + 4, 1}); lv.coin = new float[] {h + 7f, HIGH + 3.9f};
        b.guard(13, Enemy.ACORN);
        b.columns(4, 4); b.guard(13, Enemy.HOG);
        b.stride(4);
        return b.close(b.end(Enemy.BEETLE));
    }
    private void track(int c, int r, int n, float v) { fill(c, r, c + n - 1, r, Level.CLOUD); lv.decks.add(new int[] {c, r, n, Classic2D.STEEL}); if (v != 0f) lv.belts.add(new float[] {c, c + n - 1, r, v}); }
}
