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
            case 24: heaven(w); break;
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

    // ------------------------------------------------------------------ 24: il cielo — stelle e solleoni
    private static void heaven(World3D w) {
        gemLine3(w, 0, 0.7f, 4, 7); crate(w, 1, 9); crate(w, 3, 9);
        // nuvola d'ingresso e scalinata di marmo; il primo solleone gira attorno alla cima
        for (int x = 1; x <= 3; x++) { set(w, x, 13, 1); set(w, x, 14, 2); set(w, x, 15, 2); set(w, x, 16, 1); }
        sun(w, 0f, 3.2f, 14.5f, 1.4f, 2.2f); gem(w, -2, 0.7f, 14.5f); whirl(w, 0, 22, false, -2f, 2f);
        // ponte di nuvola: tre caselle sul vuoto, una stella cadente lo taglia di traverso
        pit(w, 28, 41, 0, 4); for (int z = 28; z <= 41; z++) for (int x = 1; x <= 3; x++) set(w, x, z, 0);
        star(w, 4, 5f, 32, -3f, -3.2f); star(w, 4, 5f, 38, -3.4f, -3.4f); gem(w, 0, 0.7f, 30.5f); gem(w, 0, 0.7f, 36.5f);
        // corridoio di muri di marmo: i solleoni orbitano sui varchi
        wall(w, 46, 4); wall(w, 50, 0); wall(w, 54, 3); wall(w, 58, 1);
        sun(w, 4, 1.8f, 46, 1.0f, 2.6f); sun(w, 0, 1.8f, 50, 1.0f, -2.6f); crow(w, 0, 56, false, -2f, 2f, 2.4f);
        gem(w, 2, 0.7f, 46.5f); gem(w, -2, 0.7f, 50.5f); gem(w, 1, 0.7f, 54.5f); gem(w, -1, 0.7f, 58.5f);
        // primo vuoto da dieci metri: nuvole a molla e una stella che scende proprio lungo la traiettoria
        padRow(w, 64, 0, 4); pit(w, 65, 74, 0, 4); flight(w, 64); star(w, 3, 7f, 70, -2.4f, -2.6f);
        gemLine3(w, 0, 0.7f, 76, 78);
        // balcone con la cella energetica, raggiungibile dalle nuvole a molla: un solleone ne custodisce la cima
        crate(w, 1, 80); crate(w, 3, 80); padRow(w, 83, 1, 3);
        for (int z = 89; z <= 98; z++) for (int x = 1; x <= 3; x++) set(w, x, z, 4);
        for (int x = 1; x <= 3; x++) { set(w, x, 99, 2); set(w, x, 100, 1); }
        sun(w, 0f, 6.2f, 94f, 1.5f, 2.0f); gem(w, -1, 4.7f, 91.5f); gem(w, 1, 4.7f, 96.5f);
        // sentiero stretto sul vuoto con stelle a due quote
        pit(w, 106, 126, 0, 0); pit(w, 106, 126, 4, 4); star(w, 3, 5f, 110, -2.6f, -2.8f); star(w, -3, 5f, 118, 2.6f, -2.8f); storm(w, 0, 114, true, 108f, 122f, 2.9f);
        for (int z = 106; z <= 126; z += 3) gem(w, 0, 0.7f, z + 0.5f);
        // secondo vuoto da dieci metri, con due solleoni alla partenza
        padRow(w, 132, 0, 4); pit(w, 133, 142, 0, 4); flight(w, 132); sun(w, -1.5f, 2.2f, 130, 0.9f, 3.0f); sun(w, 1.5f, 2.2f, 130, 0.9f, -3.0f);
        gemLine3(w, 0, 0.7f, 144, 146);
        // arcipelago di isolotti con stelle e un mulinello
        crate(w, 1, 149); crate(w, 3, 149);
        pit(w, 152, 183, 0, 4); island(w, 152, 155, 1, 3); island(w, 159, 162, 2, 3); island(w, 166, 169, 1, 2); island(w, 173, 176, 0, 2); island(w, 180, 183, 1, 3);
        gem(w, 0, 0.7f, 153.5f); gem(w, 1, 0.7f, 160.5f); gem(w, -1, 0.7f, 167.5f); gem(w, -1, 0.7f, 174.5f);
        star(w, 4, 6f, 157, -2.4f, -2.4f); star(w, 4, 6f, 171, -2.4f, -2.4f); storm(w, 0, 164, false, -1.5f, 1.5f, 3.4f); whirl(w, 2, 181, false, 1f, 3f);
        // i quattro muri alti con le stelle che scendono nei varchi
        crate(w, 1, 190); crate(w, 3, 190); wall(w, 194, 2); wall(w, 198, 0); wall(w, 202, 4); wall(w, 206, 1);
        star(w, 3, 5f, 196, -2.6f, -3f); sun(w, 0, 1.8f, 200, 1.0f, 2.8f); crow(w, 0, 204, false, -2f, 2f, 2.1f);
        gem(w, 0, 0.7f, 194.5f); gem(w, -2, 0.7f, 198.5f); gem(w, 2, 0.7f, 202.5f); gem(w, -1, 0.7f, 206.5f);
        // la scalinata alta: tre solleoni in fila come lanterne
        for (int x = 0; x < W; x++) { set(w, x, 214, 1); for (int z = 215; z <= 230; z++) set(w, x, z, 2); set(w, x, 231, 1); }
        sun(w, -1f, 3.2f, 218, 1.2f, 2.4f); sun(w, 1f, 3.2f, 223, 1.2f, -2.4f); sun(w, 0f, 3.2f, 228, 1.2f, 2.6f); gemLine3(w, 0, 2.7f, 215, 230);
        // terzo vuoto da dieci metri con la stella finale che attraversa il volo
        padRow(w, 238, 0, 4); pit(w, 239, 248, 0, 4); flight(w, 238); star(w, 4, 7f, 244, -2.6f, -2.6f); star(w, -4, 7f, 247, 2.4f, -2.6f);
        gemLine3(w, 0, 0.7f, 250, 252);
        // il lungo ponte stretto con sei isolotti a zig-zag
        pit(w, 258, 292, 0, 0); pit(w, 258, 292, 4, 4);
        for (int z = 258; z <= 292; z++) { int lane = ((z - 258) / 6) % 2 == 0 ? 1 : 3; for (int x = 1; x <= 3; x++) if (x != lane && z % 6 == 2) set(w, x, z, World3D.PIT); }
        star(w, 4, 5f, 264, -2.6f, -2.8f); star(w, -4, 5f, 272, 2.6f, -2.8f); sun(w, 2, 2.2f, 280, 1.2f, 2.4f); storm(w, 0, 288, true, 284f, 292f, 2.9f);
        for (int z = 258; z <= 292; z += 3) gem(w, 0, 0.7f, z + 0.5f);
        // ultimi muri e il portone
        crate(w, 1, 298); crate(w, 3, 298); wall(w, 302, 2); wall(w, 306, 0); wall(w, 310, 4); wall(w, 314, 1);
        sun(w, 4, 1.8f, 304, 1.0f, 2.6f); star(w, 3, 5f, 308, -2.6f, -3f); crow(w, 0, 312, false, -2f, 2f, 2.1f); whirl(w, 0, 326, false, -2f, 2f);
        gem(w, 0, 0.7f, 302.5f); gem(w, -2, 0.7f, 306.5f); gem(w, 2, 0.7f, 310.5f); gem(w, -1, 0.7f, 314.5f);
        gemLine3(w, 0, 0.7f, 322, 332);
        w.flagZ = 340;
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
