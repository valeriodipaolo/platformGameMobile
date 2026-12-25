package com.valeriodipaolo.platformgame.core3d;

/**
 * Seconda serie dei livelli 3D (14, 16, 18, 20, 22, 24): stesso aspetto delle controparti (2, 4, 6, 8, 10, 12), lunghi il doppio, con più
 * ostacoli e due nemici propri ciascuno. Ogni burrone ha un motivo (un nemico lo sorveglia, un arrivo da scegliere, una molla da trovare) e
 * ogni nemico sta dove costringe a un gesto preciso: aspettare, schiacciare, girare attorno, scattare.
 */
public final class Levels3B {
    private Levels3B() {}

    private static final int W = World3D.W5;

    public static void build(World3D w, int id) {
        int len = id == 16 ? 316 : 352;
        w.length = len;
        w.height = new int[len * W];
        w.crate = new boolean[len * W];
        w.gemsList.clear();
        w.enemies.clear();
        w.jets.clear();
        w.logs.clear();
        w.springs.clear();
        w.thorns.clear();
        w.chase = 0;
        w.fireStart = Float.NaN;
        w.fireZones = new float[0][];
        w.hiveZ = Float.NaN;
        switch (id) {
            case 16: autumn(w); break;
            default: throw new IllegalArgumentException("livello 3D senza versione vecchia: " + id);
        }
    }

    // ------------------------------------------------------------------ 16: il bosco d'autunno — castagne e gufi
    private static void autumn(World3D w) {
        gemLine(w, 0, 0, 5); crate(w, 1, 9); crate(w, 3, 9);
        // sotto la prima quercia pende una castagna: cade appena ci si passa sotto, e rotola verso chi scappa
        chest(w, 2, 16, 3.4f); gemLine(w, 2, 11, 19); acorn(w, -1f, 22);
        // burrone con il gufo che lo pattuglia alto: si passa quando si è girato
        pit(w, 28, 31, 0, 4); owl(w, 0, 24, 36, 3.4f); arc(w, 0, 28, 31);
        // il filare: tre castagne in fila, una per corsia, a cadere a ritmi diversi se si rallenta
        chest(w, 1, 40, 3.4f); chest(w, 3, 44, 3.4f); chest(w, 0, 48, 3.4f); chest(w, 2, 52, 3.4f); hog(w, 2, 46, false, -2f, 2f);
        gem(w, 0, 0.7f, 41); gem(w, 4, 0.7f, 45); gem(w, 2, 0.7f, 49); gem(w, 1, 0.7f, 53);
        // muro di pietra e gufo: dietro al muro il gufo si tuffa su chi sbuca
        stones(w, 58, new int[] {1, 1, 1, 0, 1}); owl(w, 1, 56, 66, 3.2f); stones(w, 64, new int[] {1, 0, 1, 1, 1}); crate(w, 2, 61);
        // sentiero nel bosco: due burroni stretti e una castagna sopra il secondo
        pit(w, 72, 74, 0, 4); chest(w, 2, 79, 3.4f); pit(w, 82, 84, 0, 4); gemLine(w, -1, 76, 80); arc(w, 0, 72, 74); arc(w, 0, 82, 84);
        // terrazza con la cella energetica e un gufo di guardia
        for (int x = 1; x <= 3; x++) { set(w, x, 92, 1); for (int z = 93; z <= 99; z++) set(w, x, z, 2); set(w, x, 100, 1); }
        owl(w, 0, 93, 100, 4.1f); gemLine3(w, 0, 2.7f, 94, 99);
        // la strada di foglie: ghiande e castagne alternate
        acorn(w, 0f, 106); chest(w, 3, 109, 3.4f); acorn(w, 1f, 112); chest(w, 1, 115, 3.4f); acorn(w, 2f, 118); hog(w, 0, 121, false, -2f, 2f);
        gemLine(w, -2, 105, 122);
        // due gufi che si alternano su un tratto stretto sopra il vuoto
        pit(w, 128, 142, 0, 0); pit(w, 128, 142, 4, 4); owl(w, 1, 128, 135, 3.2f); owl(w, 3, 135, 142, 3.2f); gemLine(w, 0, 128, 142);
        // gradinata: castagne che cadono dall'alto delle scale
        for (int x = 0; x < W; x++) { set(w, x, 148, 1); for (int z = 149; z <= 156; z++) set(w, x, z, 2); set(w, x, 157, 1); }
        chest(w, 1, 151, 5f); chest(w, 3, 154, 5f); gemLine3(w, 0, 2.7f, 149, 156);
        // muri con varco: gufi che sorvegliano i varchi
        wall(w, 164, 2); wall(w, 168, 0); wall(w, 172, 4); wall(w, 176, 1);
        owl(w, 2, 160, 170, 3.2f); owl(w, 0, 170, 178, 3.2f); gem(w, 0, 0.7f, 164.5f); gem(w, -2, 0.7f, 168.5f); gem(w, 2, 0.7f, 172.5f); gem(w, -1, 0.7f, 176.5f);
        // il fiume di foglie: tre burroni di fila, isolotti con castagna
        pit(w, 184, 187, 0, 4); chest(w, 2, 190, 3.6f); pit(w, 193, 196, 0, 4); chest(w, 2, 199, 3.6f); pit(w, 202, 205, 0, 4);
        arc(w, 0, 184, 187); arc(w, 0, 193, 196); arc(w, 0, 202, 205);
        // il boschetto di funghi: casse con guardiani
        for (int x = 0; x < W; x += 2) { crate(w, x, 212); crate(w, x, 216); }
        owl(w, 2, 210, 220, 3.4f); hog(w, 1, 214, false, -2f, 2f); acorn(w, 2f, 223);
        // tratto stretto a zig-zag
        pit(w, 230, 238, 2, 4); pit(w, 241, 249, 0, 2); pit(w, 252, 260, 0, 0); pit(w, 252, 260, 4, 4);
        gemLine(w, -2, 231, 237); gemLine(w, 2, 242, 248); gemLine(w, 0, 253, 259);
        chest(w, 1, 234, 3.4f); chest(w, 3, 245, 3.4f); owl(w, 2, 253, 260, 3.2f);
        // l'ultima quercia: due castagne che cadono insieme e un gufo dopo di esse
        chest(w, 1, 268, 3.6f); chest(w, 3, 268, 3.6f); owl(w, 2, 272, 282, 3.2f); gem(w, 2, 0.7f, 268); gem(w, 0, 0.7f, 276);
        stones(w, 288, new int[] {1, 1, 0, 1, 1}); chest(w, 2, 292, 3.4f); stones(w, 296, new int[] {1, 0, 1, 1, 1}); owl(w, 1, 298, 306, 3.4f);
        gemLine(w, 0, 303, 308);
        w.flagZ = 312;
    }

    // ------------------------------------------------------------------ attrezzi
    static void set(World3D w, int x, int z, int h) { w.height[z * w.W + x] = h; }

    static void pit(World3D w, int z0, int z1, int x0, int x1) {
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) set(w, x, z, World3D.PIT);
    }

    static void island(World3D w, int z0, int z1, int x0, int x1) {
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) set(w, x, z, 0);
    }

    static void stones(World3D w, int z, int[] h) { for (int x = 0; x < W; x++) set(w, x, z, h[x]); }

    static void wall(World3D w, int z, int gap) { for (int x = 0; x < W; x++) set(w, x, z, x == gap ? 0 : 1); }

    static void crate(World3D w, int x, int z) { w.crate[z * w.W + x] = true; }

    static void gem(World3D w, float cx, float y, float z) { w.gemsList.add(new float[] {cx, y, z}); }

    static void gemLine(World3D w, float cx, int z0, int z1) { for (int z = z0; z <= z1; z++) gem(w, cx, 0.7f, z + 0.5f); }

    static void gemLine3(World3D w, float cx, float y, int z0, int z1) { for (int z = z0; z <= z1; z++) gem(w, cx, y, z + 0.5f); }

    /** Arco di gemme sopra un burrone da z0 a z1. */
    static void arc(World3D w, float cx, int z0, int z1) {
        int n = z1 - z0 + 1;
        for (int i = 0; i < n; i++) { float u = (i + 0.5f) / n; gem(w, cx, 0.9f + 1.5f * 4f * u * (1f - u), z0 + i + 0.5f); }
    }

    static void flight(World3D w, int z) {
        float[][] g = {{2.7f, 3.9f}, {5.3f, 5.2f}, {7.9f, 5.6f}, {10.5f, 4.5f}};
        for (float[] q : g) gem(w, 0, q[1], z + 0.5f + q[0]);
    }

    static void padRow(World3D w, int z, int c0, int c1) {
        for (int c = c0; c <= c1; c++) w.springs.add(new float[] {c - w.HALF + 0.5f, z + 0.5f});
    }

    static void thorn(World3D w, int xi, int z) { w.thorns.add(new float[] {xi - w.HALF + 0.5f, z + 0.5f}); }

    static void jet(World3D w, int xi, int z, float period, float phase) { w.jets.add(new float[] {xi - w.HALF + 0.5f, z + 0.5f, period, phase}); }

    static void log(World3D w, int z, float period, float phase) {
        pit(w, z, z, 4, 4);
        w.logs.add(new float[] {z + 0.5f, period, phase});
    }

    static Enemy3 add(World3D w, int type, float x, float z, boolean alongZ, float lo, float hi, float y) {
        Enemy3 e = new Enemy3(x, z, alongZ, lo, hi);
        e.type = type; e.y = y; e.baseY = y; e.y0 = y;
        w.enemies.add(e);
        return e;
    }

    /** x è una colonna 0..4: le colonne dei livelli sono indicate da -2 a 2 nelle gemme e nei pattugliamenti, qui da 0 a 4. */
    static float cx(int col) { return col - 2f; }

    static void hog(World3D w, float x, float z, boolean alongZ, float lo, float hi) { add(w, Enemy3.HOG, x, z, alongZ, lo, hi, 0); }

    static void acorn(World3D w, float x, float z) { add(w, Enemy3.ACORN, x, z, false, -2f, 2f, 0); }

    static void crow(World3D w, float x, float z, boolean alongZ, float lo, float hi, float y) { add(w, Enemy3.CROW, x, z, alongZ, lo, hi, y); }

    static void storm(World3D w, float x, float z, boolean alongZ, float lo, float hi, float y) { add(w, Enemy3.STORM, x, z, alongZ, lo, hi, y); }

    /** Aquila che gira attorno a (x, z) alla quota y e piomba su chi passa. */
    static void eagle(World3D w, float x, float z, float y) { Enemy3 e = add(w, Enemy3.EAGLE, x, z, true, z, z, y); e.x0 = x; e.z0 = z; e.x = x + 6f; }

    /** Angioletto con l'arco: sta davanti al robot e indietreggia, senza uscire dal tratto z0..z1. */
    static void angel(World3D w, float z0, float z1) { add(w, Enemy3.ANGEL, 0, z0, true, z0, z1, 0); }

    /** Campana che dondola di traverso a quota z; phase (0..1) la sfasa rispetto alle altre. */
    static void bell(World3D w, float z, float phase) { add(w, Enemy3.BELL, 0, z, true, z, z, 0).hopT = phase * 6.28319f; }

    /** Tornado che percorre il sentiero da z0 a z1 serpeggiando. */
    static void twister(World3D w, float z0, float z1) { add(w, Enemy3.WHIRL, 0, (z0 + z1) / 2, true, z0, z1, 0).reach = 1f; }

    static void whirl(World3D w, float x, float z, boolean alongZ, float lo, float hi) { add(w, Enemy3.WHIRL, x, z, alongZ, lo, hi, 0); }



    static void snail(World3D w, int col, int z, int z0, int z1) { snail(w, col, z, z0, z1, 0f); }

    static void snail(World3D w, int col, int z, int z0, int z1, float y) { add(w, Enemy3.SNAIL, cx(col), z + 0.5f, true, z0 + 0.5f, z1 + 0.5f, y); }

    static void chest(World3D w, int col, int z, float y) { add(w, Enemy3.CHESTNUT, cx(col), z + 0.5f, true, z, z, y); }

    static void owl(World3D w, int col, int z0, int z1, float y) { add(w, Enemy3.OWL, cx(col), (z0 + z1) / 2f, true, z0 + 0.5f, z1 + 0.5f, y); }

    /** Pinguino che scivola di traverso nella corsia, tra le colonne lo e hi. */
    static void peng(World3D w, int z, float lo, float hi) { add(w, Enemy3.PENGUIN, 0, z + 0.5f, false, lo, hi, 0); }

    /** Pinguino che scivola lungo il corridoio tra z0 e z1 nella colonna col. */
    static void peng2(World3D w, int col, int z0, int z1) { add(w, Enemy3.PENGUIN, cx(col), (z0 + z1) / 2f + 0.5f, true, z0 + 0.5f, z1 + 0.5f, 0); }

    static void snowman(World3D w, int col, int z) { snowman(w, col, z, 0f); }

    static void snowman(World3D w, int col, int z, float y) { add(w, Enemy3.SNOWMAN, cx(col), z + 0.5f, false, cx(col), cx(col), y); }

    static void lap(World3D w, int col, int z, float period, float height) { add(w, Enemy3.LAPILLO, cx(col), z + 0.5f, false, period, height, 0); }

    static void sala(World3D w, int col, int z, int z0, int z1) { sala(w, col, z, z0, z1, 0f); }

    static void sala(World3D w, int col, int z, int z0, int z1, float y) { add(w, Enemy3.SALAMANDER, cx(col), z + 0.5f, true, z0 + 0.5f, z1 + 0.5f, y); }

    static void frog(World3D w, int col, int z) { add(w, Enemy3.FROG, cx(col), z + 0.5f, false, -2f, 2f, 0); }

    static void plant(World3D w, int col, int z) { plant(w, col, z, 0f); }

    static void plant(World3D w, int col, int z, float y) { add(w, Enemy3.PLANT, cx(col), z + 0.5f, false, cx(col), cx(col), y); }

    /** Stella cadente: parte da (x, y, z) e si muove con velocità (vx, vy); lo si dà in colonne -4..4. */
    static void star(World3D w, float x, float y, float z, float vx, float vy) { add(w, Enemy3.STAR, x, z, false, vx, vy, y); }

    static void sun(World3D w, int col, float y, float z, float r, float speed) { sun(w, cx(col), y, z, r, speed); }

    /** Fulmine globulare che gira in orizzontale attorno a (x, z), alla quota y. */
    static void ring(World3D w, float x, float y, float z, float r, float speed) {
        Enemy3 e = add(w, Enemy3.SUNNY, x, z, true, speed, r, y);
        e.x0 = x; e.y0 = y; e.z0 = z;
    }

    static void sun(World3D w, float x, float y, float z, float r, float speed) {
        Enemy3 e = add(w, Enemy3.SUNNY, x, z, false, speed, r, y);
        e.x0 = x; e.y0 = y;
    }
}
