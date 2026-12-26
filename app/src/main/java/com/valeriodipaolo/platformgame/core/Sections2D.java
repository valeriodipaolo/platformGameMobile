package com.valeriodipaolo.platformgame.core;

/**
 * Tratti speciali dei livelli 2D, oltre alla grotta segreta del livello 1 (Caves2D). Ognuno compare una volta sola:
 * <ul>
 *   <li>11, ponte che crolla: un ponte di nuvola sopra il vuoto, che cede poco dopo il passaggio, con due pilastri per fermarsi;</li>
 *   <li>3, crepaccio: una rampa scende in fondo, un corridoio con due burroni, una rampa risale;</li>
 *   <li>9, lago: una rampa entra in acqua, si nuota sotto due speroni di roccia, si esce dall'altra parte;</li>
 *   <li>13, colonne: si attraversa un burrone saltando su colonne di pietra a quote diverse;</li>
 *   <li>15, torrente sotterraneo: una rampa scende in una galleria allagata sotto il prato, la corrente spinge avanti;</li>
 *   <li>17, pozzo: ci si cala in un pozzo e si risale dall'altra parte, sporgenza dopo sporgenza, fino a un poggio;</li>
 *   <li>21, stagno: si attraversa saltando sugli isolotti oppure sott'acqua, con gemme diverse nei due modi;</li>
 *   <li>25, catena di molle: fiori a molla in fila sopra il vuoto, da un fiore all'altro.</li>
 * </ul>
 * Le misure stanno dentro le regole del salto (alto cinque caselle, lungo sei o sette): nessuna gemma a mezz'aria sopra un
 * vuoto, ogni salto si fa con un salto normale.
 */
final class Sections2D {
    private Sections2D() {}

    static void apply(Level lv, int levelNo) {
        switch (levelNo) {
            case 11: crumbleBridge(lv, 112); break;
            case 3: burrow(lv, 165); break;            // la grotta delle radici
            case 9: lake(lv, 124, 46); break;
            case 13: pillars(lv, 160); break;
            case 15: stream(lv, 200); break;
            case 17: well(lv, 160); break;
            case 21: pond(lv, 218); break;            // rane e fiori: lo stagno
            case 25: springChain(lv, 120); break;
            default: break;
        }
    }

    private static int groundRow(Level lv) { return lv.surfaceH - 2; }

    /**
     * Toglie dal tratto nemici, gemme, rovi, getti e (sopra il terreno) ogni blocco; controlla che sotto ci sia terreno pieno e
     * che per 'after' colonne dopo non ci siano burroni (uscendo da una rampa che risale non si vedrebbero in tempo).
     */
    private static void clear(Level lv, int x0, int x1, boolean needGround, int after) {
        int g = groundRow(lv);
        for (int x = x0 - 1; x <= x1 + 1; x++) {
            if (needGround) for (int y = g; y < lv.surfaceH; y++) if (!lv.solid(x, y))
                throw new IllegalStateException("livello " + lv.id + ": burrone nel tratto speciale in " + x + "," + y);
            for (int y = 0; y < g; y++) lv.set(x, y, Level.EMPTY);
        }
        float[] foe = lv.coinFoe >= 0 ? lv.enemies.get(lv.coinFoe) : null;     // il nemico col gettone resta, e si ritrova il suo indice
        if (foe != null && foe[0] >= x0 - 2 && foe[0] <= x1 + 2) throw new IllegalStateException("livello " + lv.id + ": il nemico col gettone sta nel tratto speciale");
        lv.enemies.removeIf(e -> e[0] >= x0 - 2 && e[0] <= x1 + 2);
        if (foe != null) lv.coinFoe = lv.enemies.indexOf(foe);
        lv.shards.removeIf(s -> s[0] >= x0 - 1 && s[0] <= x1 + 1);
        lv.thorns.removeIf(t -> t[0] >= x0 - 2 && t[0] <= x1 + 2);
        lv.jets.removeIf(j -> j[0] >= x0 - 2 && j[0] <= x1 + 2);
        if (lv.coin != null && lv.coin[0] >= x0 - 2 && lv.coin[0] <= x1 + 2) throw new IllegalStateException("livello " + lv.id + ": il gettone sta nel tratto speciale");
        if (lv.flagX <= x1 + 12) throw new IllegalStateException("livello " + lv.id + ": tratto speciale troppo vicino al traguardo");
        for (int x = x0 - 2; x <= x1 + after; x++) if (x < x0 - 1 || x > x1 + 1) for (int y = g; y < lv.surfaceH; y++) if (!lv.solid(x, y) && !lv.slope(x, y))
            throw new IllegalStateException("livello " + lv.id + ": burrone vicino al tratto speciale in " + x);
    }

    private static void gem(Level lv, int x, int y) { lv.shards.add(new float[] {x, y}); }

    /**
     * Un nemico che cammina avanti e indietro tra lo e hi senza cadere dai bordi (lo scarabeo invece cade nelle buche): la
     * lumaca, d'inverno il pinguino.
     */
    private static void foe(Level lv, int x, int y, int lo, int hi) {
        int type = lv.theme == 2 ? Enemy.PENGUIN : Enemy.SNAIL;
        lv.enemies.add(new float[] {x, y, type, lo, hi});
    }

    // ------------------------------------------------------------------ crepaccio

    /**
     * Crepaccio largo L (38-44): una rampa scende di dodici fino al fondo, un corridoio con due burroni di due caselle e una
     * lumaca (d'inverno un pinguino) tra i due, una rampa risale. La camera, in fondo, inquadra tutto il corridoio. Dopo l'uscita
     * dieci colonne senza burroni.
     */
    static void crevasse(Level lv, int x0, int L) {
        final int g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, true, 10);
        lv.growDown(12);
        int s = lv.surfaceH, floor = s + 10;
        lv.underX0 = x0; lv.underX1 = x1; lv.underOpen = true;
        for (int c = 0; c < L; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.ROCK);
        for (int c = 0; c < L; c++) {
            int x = x0 + c, top;
            if (c <= 11) top = g + c;                       // rampa in discesa
            else if (c >= L - 12) top = g + (L - 1 - c);    // rampa in salita
            else top = floor;
            for (int y = g; y < top; y++) lv.set(x, y, Level.EMPTY);
            if (c <= 11 || c >= L - 12) for (int y = top; y < lv.h; y++) lv.set(x, y, Level.GROUND);   // le rampe sono di terra, come il prato
            if (c <= 11 && c > 0) lv.set(x, top, Level.SLOPE_DN);
            if (c >= L - 12 && c < L - 1) lv.set(x, top, Level.SLOPE_UP);
        }
        // fondo: c 12..L-13; burroni in 15-16 e in L-17..L-16, in mezzo il tratto della lumaca
        for (int c : new int[] {15, 16, L - 17, L - 16}) for (int y = floor; y < lv.h; y++) lv.set(x0 + c, y, Level.EMPTY);
        lv.darkRects.add(new int[] {x0, s, x1, lv.h - 1});              // la parete di roccia sotto la superficie; sopra, il cielo
        for (int c : new int[] {13, 14, 18, L - 19, L - 15, L - 14}) gem(lv, x0 + c, floor - 1);
        for (int c : new int[] {5, 9}) gem(lv, x0 + c, g + c - 1);
        for (int c : new int[] {L - 10, L - 6}) gem(lv, x0 + c, g + (L - 1 - c) - 1);
        foe(lv, x0 + 18, floor - 1, x0 + 17, x0 + L - 19);
        lv.sections.add(new int[] {x0, x1, Level.SEC_FIXED, Level.D_CREVASSE});
    }

    // ------------------------------------------------------------------ la grotta delle radici

    /** Quanto è lunga la grotta delle radici, rampe comprese; quante colonne in più ha il livello per farcela stare. */
    static final int BURROW = 140, BURROW_MORE = BURROW - 44;

    /**
     * Due strade, una sull'altra, lunghe uguali. Il prato si apre: chi si lascia andare scende la rampa e corre fra le radici degli alberi, chi salta sulle casse
     * appese alla bocca resta sul prato, che ha i suoi mucchi di casse, i suoi colli e i suoi nemici. Due buche nel prato, coperte da casse, danno sulle radici di
     * sotto. In fondo le strade si ritrovano. Il gettone è sotto, in un mucchio di foglie sulla radice più alta. La camera sta ferma in altezza: sotto, il
     * soffitto è alla riga 12-14 e il pavimento alla 22.
     */
    static void burrow(Level lv, int x0) {
        final int g = groundRow(lv), L = BURROW, x1 = x0 + L - 1;
        clear(lv, x0, x0 + 43, true, 10);
        lv.insert(x0 + 22, BURROW_MORE, g);
        lv.growDown(12); lv.deep = true;
        final int s = lv.surfaceH, floor = s + 10, r0 = 17, r1 = L - 18;
        lv.underX0 = x0; lv.underX1 = x1; lv.underOpen = true;
        for (int c = 0; c < L; c++) {
            int x = x0 + c, top = c <= 11 ? g + c : c >= L - 12 ? g + (L - 1 - c) : floor;
            for (int y = g; y < lv.h; y++) lv.set(x, y, y < top ? Level.EMPTY : c <= 11 || c >= L - 12 ? Level.GROUND : Level.ROCK);
            if (c > 0 && c <= 11) lv.set(x, top, Level.SLOPE_DN); if (c >= L - 12 && c < L - 1) lv.set(x, top, Level.SLOPE_UP);
        }
        int[][] roof = {{r0, 24, 14}, {25, 33, 13}, {34, 43, 14}, {44, 66, 12}, {67, 79, 13}, {80, 85, 13}, {86, 99, 12}, {100, 116, 12}, {117, r1, 13}};
        for (int[] q : roof) for (int c = q[0]; c <= q[1]; c++) for (int y = g; y < q[2]; y++) lv.set(x0 + c, y, y < s ? Level.GROUND : Level.ROCK);
        // ---- sotto
        for (int[] q : new int[][] {{23, 24}, {41, 44}, {66, 70}, {74, 78}, {97, 99}, {109, 115}}) for (int c = q[0]; c <= q[1]; c++) for (int y = floor; y < lv.h; y++) lv.set(x0 + c, y, Level.EMPTY);
        rocks(lv, x0 + 47, 4, floor - 2); rocks(lv, x0 + 102, 7, floor - 2); rocks(lv, x0 + 105, 4, floor - 4);
        for (int[] q : new int[][] {{34, 18}, {52, 17}, {58, 15}, {86, 18}, {92, 15}, {110, 18}}) { for (int i = 0; i < 5; i++) lv.set(x0 + q[0] + i, q[1], Level.CLOUD); lv.decks.add(new int[] {x0 + q[0], q[1], 5, 0}); }
        crates(lv, x0 + 28, floor - 1, "???"); crates(lv, x0 + 29, floor - 2, "?"); crates(lv, x0 + 42, floor, "??"); crates(lv, x0 + 68, floor, "??"); crates(lv, x0 + 72, floor - 1, "?"); crates(lv, x0 + 76, floor, "??");
        crates(lv, x0 + 61, floor - 1, "??"); crates(lv, x0 + 61, floor - 2, "??"); crates(lv, x0 + 80, floor - 4, "???"); crates(lv, x0 + 94, floor - 1, "??"); crates(lv, x0 + 119, floor - 1, "???"); crates(lv, x0 + 120, floor - 2, "?");
        for (int c : new int[] {5, 9}) gem(lv, x0 + c, g + c - 1); for (int c : new int[] {L - 10, L - 6}) gem(lv, x0 + c, g + (L - 1 - c) - 1);
        for (int c : new int[] {13, 14, 15, 26, 27, 33, 34, 53, 54, 55, 56, 64, 65, 79, 90, 91, 92, 101, 116, 117, 125, 126}) gem(lv, x0 + c, floor - 1);
        for (int[] q : new int[][] {{35, 17}, {36, 17}, {37, 17}, {48, 19}, {49, 19}, {53, 16}, {54, 16}, {55, 16}, {59, 14}, {60, 14}, {61, 14}, {87, 17}, {88, 17}, {89, 17}, {103, 19}, {106, 17}, {107, 17}, {111, 17}, {112, 17}, {113, 17}}) gem(lv, x0 + q[0], q[1]);
        foe(lv, Enemy.SNAIL, x0 + 36, floor - 1, x0 + 34, x0 + 39); foe(lv, Enemy.HOG, x0 + 55, floor - 1, x0 + 52, x0 + 59); foe(lv, Enemy.BEETLE, x0 + 83, floor - 1, x0 + 80, x0 + 86);
        foe(lv, Enemy.HOG, x0 + 90, floor - 1, x0 + 88, x0 + 93); foe(lv, Enemy.CROW, x0 + 104, floor - 7, x0 + 100, x0 + 108); foe(lv, Enemy.SNAIL, x0 + 124, floor - 1, x0 + 123, x0 + 127);
        lv.coin = null; lv.leaves.add(new float[] {x0 + 19f, floor, 0}); lv.leaves.add(new float[] {x0 + 94.5f, 15, 1}); lv.leaves.add(new float[] {x0 + 117.6f, floor, 0});
        // ---- sopra: le casse appese alle due bocche, poi il prato
        for (int c : new int[] {4, 10, L - 7, L - 13}) crates(lv, x0 + c, g, c == 10 || c == L - 13 ? c == 10 ? "????" : "???" : "???"); crates(lv, x0 + L - 14, g, "?");
        for (int h : new int[] {57, 110}) { for (int c = h; c < h + 4; c++) for (int y = g; y < s; y++) lv.set(x0 + c, y, Level.EMPTY); crates(lv, x0 + h + 1, g, "??"); }
        crates(lv, x0 + 22, g - 1, "???"); crates(lv, x0 + 23, g - 2, "?"); foe(lv, Enemy.BEETLE, x0 + 30, g - 1, x0 + 27, x0 + 34); for (int c = 27; c <= 34; c++) gem(lv, x0 + c, g - 1);
        crates(lv, x0 + 37, g - 4, "???"); crates(lv, x0 + 43, g - 5, "???"); foe(lv, Enemy.ACORN, x0 + 41, g - 1, x0 + 37, x0 + 46); for (int c = 37; c <= 46; c += 1) if (c != 41) gem(lv, x0 + c, g - 1);
        hump(lv, x0 + 49, 6, 2, g); foe(lv, Enemy.SNAIL, x0 + 51, g - 3, x0 + 49, x0 + 53); for (int c = 50; c <= 53; c++) gem(lv, x0 + c, g - 3);
        crates(lv, x0 + 64, g - 1, "????"); crates(lv, x0 + 65, g - 2, "??"); for (int c = 70; c <= 77; c++) gem(lv, x0 + c, g - 1); foe(lv, Enemy.CROW, x0 + 74, g - 5, x0 + 69, x0 + 79); foe(lv, Enemy.HOG, x0 + 74, g - 1, x0 + 70, x0 + 77);
        for (int h = 1; h <= 3; h++) crates(lv, x0 + 80, g - h, "??");
        crates(lv, x0 + 85, g - 4, "???"); crates(lv, x0 + 91, g - 4, "???"); foe(lv, Enemy.BEETLE, x0 + 87, g - 1, x0 + 84, x0 + 90); foe(lv, Enemy.HOG, x0 + 93, g - 1, x0 + 91, x0 + 96); for (int c = 84; c <= 96; c += 2) gem(lv, x0 + c, g - 1);
        hump(lv, x0 + 99, 9, 1, g); hump(lv, x0 + 101, 5, 3, g); crates(lv, x0 + 102, g - 4, "???"); gem(lv, x0 + 99, g - 2); gem(lv, x0 + 107, g - 2);
        crates(lv, x0 + 115, g - 1, "??"); crates(lv, x0 + 115, g - 2, "??"); foe(lv, Enemy.ACORN, x0 + 119, g - 1, x0 + 118, x0 + 121); for (int c = 118; c <= 121; c++) gem(lv, x0 + c, g - 1);
        // l'arredo: {immagine, x al centro, y del piede (o dell'attacco in alto), larghezza, specchiata}
        int G = Img.U2_GLOW, T = Img.U2_STALA, M = Img.U2_STALAG, W = Img.U2_WEB;
        float[][] d = {{T, 21.5f, 14, 2.4f, 0}, {T, 28.5f, 13, 2.6f, 1}, {M, 39.6f, 22, 2.2f, 0}, {W, 34f, 14, 1.8f, 0}, {T, 47.4f, 12, 2.7f, 0}, {G, 45.9f, 22, 1.5f, 1}, {T, 65.0f, 12, 2.2f, 1}, {T, 71.2f, 13, 2.8f, 0}, {T, 77.4f, 13, 2.2f, 1},
                {W, 80f, 13, 2.0f, 0}, {G, 84.8f, 22, 1.8f, 0}, {T, 83.6f, 13, 2.0f, 0}, {T, 99.6f, 12, 2.8f, 1}, {M, 100.6f, 22, 1.7f, 0}, {T, 106.0f, 12, 2.4f, 0}, {W, 117f, 13, 1.7f, 0}, {M, 127.4f, 22, 2.2f, 0}, {T, 119.6f, 13, 2.2f, 0}};
        for (float[] q : d) lv.decor.add(new float[] {q[0], x0 + q[1], q[2], q[3], q[4]});
        lv.sections.add(new int[] {x0, x1, Level.SEC_FIXED, Level.D_CREVASSE});
    }
    private static void foe(Level lv, int type, int x, int y, int lo, int hi) { lv.enemies.add(new float[] {x, y, type, lo, hi}); }
    /** Un dosso di prato largo n e alto h. */
    private static void hump(Level lv, int x, int n, int h, int g) { for (int i = 0; i < n; i++) for (int k = 1; k <= h; k++) lv.set(x + i, g - k, Level.GROUND); }
    private static void rocks(Level lv, int x, int n, int top) { for (int i = 0; i < n; i++) for (int y = top; y < lv.h; y++) lv.set(x + i, y, Level.ROCK); }
    private static void crates(Level lv, int x, int y, String t) { for (int i = 0; i < t.length(); i++) if (t.charAt(i) == '?') lv.set(x + i, y, Level.BONUS); }

    // ------------------------------------------------------------------ lago

    /**
     * Lago largo L (40-46): una rampa entra in acqua, due speroni di roccia scendono dal pelo dell'acqua e si passa solo
     * nuotando sotto (il secondo più in fondo), tra uno e l'altro si riprende fiato in superficie; dall'altra parte una rampa
     * esce. Gemme lungo i passaggi sott'acqua.
     */
    static void lake(Level lv, int x0, int L) {
        final int g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, true, 10);
        lv.growDown(12);
        int s = lv.surfaceH, surf = s, bottom = lv.h - 1;         // l'acqua comincia alla superficie: sopra, solo cielo
        lv.underX0 = x0; lv.underX1 = x1; lv.underOpen = true;
        for (int c = 0; c < L; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.ROCK);
        for (int c = 0; c < L; c++) {
            int x = x0 + c, top;
            if (c <= 4) top = g + c;                         // rampa che entra in acqua
            else if (c >= L - 5) top = g + (L - 1 - c);      // rampa che ne esce
            else top = bottom;                               // il fondo del lago
            for (int y = g; y < top; y++) lv.set(x, y, Level.EMPTY);
            if (c <= 4 || c >= L - 5) for (int y = top; y < lv.h; y++) lv.set(x, y, Level.GROUND);     // le rive sono di terra
            if (c <= 4 && c > 0) lv.set(x, top, Level.SLOPE_DN);
            if (c >= L - 5 && c < L - 1) lv.set(x, top, Level.SLOPE_UP);
        }
        for (int c = 12; c <= 15; c++) for (int y = g; y <= s + 5; y++) lv.set(x0 + c, y, Level.ROCK);      // primo sperone: si passa sotto
        for (int c = 26; c <= 30; c++) for (int y = g; y <= s + 7; y++) lv.set(x0 + c, y, Level.ROCK);      // secondo, più profondo
        for (int y = bottom - 3; y < bottom; y++) lv.set(x0 + 20, y, Level.ROCK);                          // uno scoglio sul fondo
        for (int c = 0; c < L; c++) for (int y = surf; y < lv.h; y++) if (lv.get(x0 + c, y) == Level.EMPTY) lv.set(x0 + c, y, Level.WATER);
        lv.darkRects.add(new int[] {x0, s, x1, lv.h - 1});              // sotto il pelo dell'acqua la parete di roccia; sopra, il cielo
        int[][] gems = {{9, surf + 3}, {13, s + 8}, {14, s + 8}, {18, surf + 1}, {20, bottom - 5}, {23, surf + 3}, {27, s + 9}, {29, s + 9}, {34, surf + 5}, {L - 8, bottom - 1}};
        for (int[] gm : gems) gem(lv, x0 + gm[0], gm[1]);
        lv.sections.add(new int[] {x0, x1, Level.SEC_FOLLOW, Level.D_LAKE});
    }

    // ------------------------------------------------------------------ stagno

    /**
     * Stagno largo quaranta al livello del prato: sopra, isolotti di tre caselle a salti di due (un saltello basta); sotto, l'acqua profonda con le
     * sue gemme sul fondo e dentro una nicchia di roccia. Si può passare in tutti e due i modi e cambiare quando si vuole.
     */
    static void pond(Level lv, int x0) {
        final int L = 40, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, true, 4);
        lv.growDown(12);
        int s = lv.surfaceH, bottom = lv.h - 2;
        lv.underX0 = x0; lv.underX1 = x1; lv.underOpen = true;
        for (int c = 0; c < L; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.ROCK);
        for (int c = 3; c <= 34; c++) for (int y = g; y < bottom; y++) lv.set(x0 + c, y, Level.WATER);
        for (int c = 0; c < L; c++) if (c < 3 || c > 34) for (int y = g; y < s; y++) lv.set(x0 + c, y, Level.GROUND);   // le rive: prato come il resto
        for (int c = 5; c <= 30; c += 5) for (int d = 0; d < 3; d++) lv.set(x0 + c + d, g, Level.STONE);             // isolotti
        for (int y = bottom - 4; y < bottom; y++) for (int c = 18; c <= 21; c++) lv.set(x0 + c, y, Level.ROCK);   // scoglio sul fondo
        lv.set(x0 + 19, bottom - 1, Level.WATER); lv.set(x0 + 20, bottom - 1, Level.WATER);                         // con una nicchia sotto
        for (int c = 6; c <= 31; c += 10) gem(lv, x0 + c, g - 1);                                                  // sopra: un isolotto sì e uno no
        int[][] deep = {{6, bottom - 1}, {11, bottom - 1}, {15, bottom - 3}, {19, bottom - 1}, {25, bottom - 1}, {30, bottom - 2}, {34, bottom - 1}};
        for (int[] d : deep) gem(lv, x0 + d[0], d[1]);
        lv.darkRects.add(new int[] {x0 + 3, s, x0 + 34, lv.h - 1});
        lv.sections.add(new int[] {x0, x1, Level.SEC_FOLLOW, Level.D_POND});
    }

    // ------------------------------------------------------------------ colonne

    /**
     * Colonne (estate): un burrone attraversato saltando su nove colonne di pietra larghe tre, a due caselle l'una dall'altra; le
     * cime salgono e scendono di due righe alla volta (un'onda: si sale con un salto pieno, si scende con un saltello). Una gemma
     * su ogni colonna.
     */
    static void pillars(Level lv, int x0) {
        final int L = 49, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, false, 6);   // il tratto si ricostruisce tutto: i burroni che c'erano spariscono
        for (int c = 2; c <= 47; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.EMPTY);
        int[] tops = {9, 7, 5, 7, 9, 7, 5, 7, 9};
        for (int i = 0; i < tops.length; i++) {
            int c0 = 3 + 5 * i;
            for (int c = c0; c < c0 + 3; c++) for (int y = tops[i]; y < lv.h; y++) lv.set(x0 + c, y, Level.STONE);
            for (int y = 0; y < tops[i]; y++) for (int c = c0; c < c0 + 3; c++) lv.set(x0 + c, y, Level.EMPTY);
            gem(lv, x0 + c0 + 1, tops[i] - 1);
        }
        lv.sections.add(new int[] {x0, x1, Level.SEC_OPEN, Level.D_PILLARS});
    }

    // ------------------------------------------------------------------ torrente sotterraneo

    /** Correnti dell'acqua: {x0, x1, velocità in caselle al secondo} (positiva verso destra). */
    static void current(Level lv, int x0, int x1, float v) { lv.currents.add(new float[] {x0, x1, v}); }

    /**
     * Torrente sotterraneo (autunno): una rampa scende di dieci righe, aperta sul cielo, e finisce in una galleria allagata che
     * corre sotto il prato (il prato sopra fa da volta: dall'inizio non lo si raggiunge, il buco della rampa è largo dieci). Dentro,
     * la corrente spinge avanti; si passa sotto una lama di roccia, sopra uno scoglio, di nuovo sotto, e a metà c'è una sacca d'aria
     * dove riaffiorare. Dall'altra parte una rampa risale al prato.
     */
    static void stream(Level lv, int x0) {
        final int L = 50, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, false, 10);   // il tratto si ricostruisce tutto: i burroni che c'erano spariscono
        lv.growDown(12);
        int s = lv.surfaceH, bottom = lv.h - 1, wTop = s + 4;              // l'acqua comincia quattro righe sotto la superficie
        lv.underX0 = x0; lv.underX1 = x1; lv.underOpen = true;
        for (int c = 0; c < L; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.ROCK);
        for (int c = 0; c < L; c++) {
            int x = x0 + c;
            if (c <= 10) {                                                  // rampa in discesa, aperta sopra
                int top = g + c;
                for (int y = 0; y < top; y++) lv.set(x, y, Level.EMPTY);
                for (int y = top; y < lv.h; y++) lv.set(x, y, Level.GROUND);
                if (c > 0) lv.set(x, top, Level.SLOPE_DN);
            } else if (c >= L - 11) {                                       // rampa in salita
                int top = g + (L - 1 - c);
                for (int y = 0; y < top; y++) lv.set(x, y, Level.EMPTY);
                for (int y = top; y < lv.h; y++) lv.set(x, y, Level.GROUND);
                if (c < L - 1) lv.set(x, top, Level.SLOPE_UP);
            } else {                                                        // galleria: volta di prato sopra, acqua sotto
                for (int y = g; y < s; y++) lv.set(x, y, Level.GROUND);
                for (int y = wTop; y < bottom; y++) lv.set(x, y, Level.EMPTY);
            }
        }
        for (int c = 16; c <= 18; c++) for (int y = wTop; y <= wTop + 2; y++) lv.set(x0 + c, y, Level.ROCK);         // lama dalla volta
        for (int c = 23; c <= 25; c++) for (int y = bottom - 3; y < bottom; y++) lv.set(x0 + c, y, Level.ROCK);       // scoglio dal fondo
        for (int c = 26; c <= 28; c++) for (int y = s + 1; y < wTop; y++) lv.set(x0 + c, y, Level.EMPTY);            // sacca d'aria
        for (int c = 31; c <= 33; c++) for (int y = wTop; y <= wTop + 3; y++) lv.set(x0 + c, y, Level.ROCK);         // seconda lama, più bassa
        for (int c = 0; c < L; c++) for (int y = wTop; y < bottom; y++) if (lv.get(x0 + c, y) == Level.EMPTY) lv.set(x0 + c, y, Level.WATER);
        current(lv, x0 + 11, x0 + L - 12, 1.4f);
        lv.darkRects.add(new int[] {x0, s, x1, lv.h - 1});
        int[][] gems = {{4, g + 3}, {13, wTop + 2}, {17, bottom - 2}, {20, wTop + 1}, {24, wTop + 1}, {27, wTop - 1}, {29, bottom - 2}, {32, bottom - 1}, {36, wTop + 2}, {44, g + 5}};
        for (int[] gm : gems) gem(lv, x0 + gm[0], gm[1]);
        lv.sections.add(new int[] {x0, x1, Level.SEC_FOLLOW, Level.D_STREAM});
    }

    // ------------------------------------------------------------------ pozzo

    /**
     * Pozzo (inverno): il sentiero finisce su un pozzo largo dodici; dall'altra parte un poggio alto quattro che da qui non si
     * raggiunge. Ci si cala sul fondo (dove passeggia un pinguino) e si risale a zig-zag su quattro sporgenze, un salto pieno
     * l'una, fino al poggio; poi una discesa riporta al prato. Chi salta bene arriva dal bordo direttamente sulla terza sporgenza.
     */
    static void well(Level lv, int x0) {
        final int L = 28, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, false, 10);   // il tratto si ricostruisce tutto: i burroni che c'erano spariscono
        lv.growDown(12);
        int s = lv.surfaceH, floor = s + 10, plateau = g - 4;
        lv.underX0 = x0 + 5; lv.underX1 = x0 + 16; lv.underOpen = true;
        for (int c = 0; c < L; c++) {
            int x = x0 + c, top = c <= 4 ? g : c <= 16 ? floor : c <= 23 ? plateau : plateau + (c - 23);
            for (int y = 0; y < top; y++) lv.set(x, y, Level.EMPTY);
            for (int y = top; y < lv.h; y++) lv.set(x, y, y < s ? Level.GROUND : Level.ROCK);
            if (c >= 24) lv.set(x, top, Level.SLOPE_DN);
        }
        int[][] ledges = {{13, 15, floor - 4}, {6, 8, floor - 8}, {11, 13, floor - 12}, {15, 16, plateau}};
        for (int[] l : ledges) for (int c = l[0]; c <= l[1]; c++) lv.set(x0 + c, l[2], Level.STONE);
        int[][] gems = {{6, floor - 1}, {9, floor - 1}, {14, floor - 5}, {7, floor - 9}, {12, floor - 13}, {16, plateau - 1}, {19, plateau - 1}, {21, plateau - 1}};
        for (int[] gm : gems) gem(lv, x0 + gm[0], gm[1]);
        foe(lv, x0 + 8, floor - 1, x0 + 5, x0 + 10);
        lv.darkRects.add(new int[] {x0 + 5, s, x0 + 16, lv.h - 1});
        lv.sections.add(new int[] {x0, x1, Level.SEC_FOLLOW, Level.D_WELL});
    }

    // ------------------------------------------------------------------ catena di molle

    /**
     * Catena di molle (primavera): un burrone di trentatré colonne; sul ciglio un fiore a molla, poi due piazzole di tre fiori
     * ciascuna, ogni dodici colonne (un lancio porta dritto alla piazzola dopo), infine il prato. Tre gemme in cima a ogni arco.
     */
    static void springChain(Level lv, int x0) {
        final int L = 40, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, false, 6);   // il tratto si ricostruisce tutto: i burroni che c'erano spariscono
        for (int c = 1; c <= 33; c++) for (int y = 0; y < lv.h; y++) lv.set(x0 + c, y, Level.EMPTY);
        lv.set(x0, g, Level.SPRING);
        for (int c : new int[] {11, 12, 13, 23, 24, 25}) {
            lv.set(x0 + c, g, Level.SPRING);
            for (int y = g + 1; y < lv.h; y++) lv.set(x0 + c, y, Level.STONE);
        }
        for (int k = 0; k < 3; k++) for (int[] d : new int[][] {{4, 3}, {6, 2}, {9, 3}}) gem(lv, x0 + 12 * k + d[0], d[1]);
        lv.sections.add(new int[] {x0, x1, Level.SEC_OPEN, Level.D_SPRINGS});
    }

    /**
     * Ponte che crolla (cielo): un burrone di trentadue colonne, attraversato da un ponte di nuvola che cede poco dopo che lo si
     * tocca. Due pilastri pieni a un terzo e a due terzi per fermarsi e riprendere fiato; nel secondo tratto un buco di due caselle
     * da saltare di corsa. Le gemme stanno sul ponte, dove si passa.
     */
    static void crumbleBridge(Level lv, int x0) {
        final int L = 36, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, false, 6);   // il tratto si ricostruisce tutto: i burroni che c'erano spariscono
        for (int c = 2; c <= 33; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.EMPTY);
        for (int c = 2; c <= 33; c++) lv.set(x0 + c, g, Level.CRUMBLE);
        for (int c : new int[] {11, 12, 22, 23}) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.STONE);   // i pilastri per fermarsi
        for (int c : new int[] {16, 17}) lv.set(x0 + c, g, Level.EMPTY);                                          // il buco da saltare
        for (int c : new int[] {4, 7, 12, 14, 19, 23, 26, 30}) gem(lv, x0 + c, g - 1);
        lv.sections.add(new int[] {x0, x1, Level.SEC_OPEN, Level.D_CRUMBLE});
    }
}
