package com.valeriodipaolo.platformgame.core;

/**
 * Tratti speciali dei livelli 2D, oltre alle grotte segrete (Caves2D):
 * <ul>
 *   <li>collina con galleria: si passa sopra o dentro, poi le due strade si ricongiungono (gemme metà sopra, metà dentro);</li>
 *   <li>discesa in un crepaccio: una rampa scende in fondo, un corridoio con due burroni, una rampa risale (senza bivi);</li>
 *   <li>lago: una rampa entra in acqua, si nuota sotto due speroni di roccia, si esce dall'altra parte (senza bivi);</li>
 *   <li>stagno: si attraversa saltando sugli isolotti oppure sott'acqua, con gemme diverse nei due modi;</li>
 *   <li>nuvole: un fiore a molla lancia su una fila di nuvole che corre sopra il percorso normale.</li>
 * </ul>
 * Le misure stanno dentro le regole del salto (alto cinque caselle, lungo sei o sette): nessuna gemma a mezz'aria sopra un
 * vuoto, ogni salto si fa con un salto normale.
 */
final class Sections2D {
    private Sections2D() {}

    static void apply(Level lv, int levelNo) {
        switch (levelNo) {
            case 13: hill(lv, 252); break;            // talpe e lumache: la collina con la galleria
            case 15: hill(lv, 245); break;
            case 17: hill(lv, 248); break;            // collina di neve
            case 3: crevasse(lv, 102); break;         // gola d'autunno
            case 27: crevasse(lv, 102); break;        // crepaccio nel ghiaccio
            case 9: lake(lv, 124); break;
            case 31: lake(lv, 51); break;
            case 21: pond(lv, 220); break;            // rane e fiori: lo stagno
            case 25: clouds(lv, 110); break;          // valle delle molle: la strada tra le nuvole
            default: break;
        }
    }

    private static int groundRow(Level lv) { return lv.surfaceH - 2; }

    /** Toglie dal tratto nemici, gemme, rovi, getti e (sopra il terreno) ogni blocco; controlla che sotto ci sia terreno pieno. */
    private static void clear(Level lv, int x0, int x1, boolean needGround) {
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

    // ------------------------------------------------------------------ collina con galleria

    /**
     * Collina alta cinque a pareti dritte, con dentro una galleria alta tre al livello del prato che la attraversa da parte a
     * parte (le due bocche sono libere: davanti non c'è nulla che le chiuda). Per salire in cima c'è un masso alto tre e largo tre poco prima:
     * dal masso alla cima sono due. Sopra due buche di due caselle (cadendoci si finisce in galleria). Gemme: sette sopra, sei
     * dentro; un nemico per parte (in galleria non lo si può schiacciare: si stende con la giravolta o si salta via di lato).
     */
    static void hill(Level lv, int x0) {
        final int L = 34, g = groundRow(lv), top = g - 5;
        int x1 = x0 + L - 1, h0 = x0 + 6, h1 = x1 - 2;                     // corpo della collina: colonne h0..h1
        clear(lv, x0, x1, true);
        for (int x = h0; x <= h1; x++) for (int y = top; y < g; y++) lv.set(x, y, Level.GROUND);
        for (int x = x0 + 1; x <= x0 + 3; x++) for (int y = g - 3; y < g; y++) lv.set(x, y, Level.STONE);      // il masso per salire
        // la galleria, da una parete all'altra, col pavimento di roccia
        for (int x = h0; x <= h1; x++) { for (int y = g - 3; y < g; y++) lv.set(x, y, Level.EMPTY); lv.set(x, g, Level.ROCK); }
        lv.darkRects.add(new int[] {h0, g - 3, h1, g - 1});
        // due buche in cima, fino alla galleria
        for (int c : new int[] {9, 10, 18, 19}) for (int y = top; y < g - 3; y++) lv.set(h0 + c, y, Level.EMPTY);
        for (int c : new int[] {2, 4, 6, 13, 15, 22, 24}) gem(lv, h0 + c, top - 1);            // sopra
        for (int c : new int[] {1, 3, 12, 14, 21, 23}) gem(lv, h0 + c, g - 1);                 // dentro
        foe(lv, h0 + 14, top - 1, h0 + 11, h0 + 17);                                           // un nemico sopra, tra le buche
        foe(lv, h0 + 17, g - 1, h0 + 8, h0 + 22);                                              // e uno in galleria
        lv.sections.add(new int[] {x0, x1, Level.SEC_OPEN});
    }

    // ------------------------------------------------------------------ crepaccio

    /**
     * Crepaccio largo quarantaquattro: una rampa scende di dodici fino al fondo, un corridoio di venti con due burroni di due
     * caselle e uno scarabeo, una rampa risale. La camera, in fondo, inquadra tutto il corridoio.
     */
    static void crevasse(Level lv, int x0) {
        final int L = 44, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, true);
        lv.growDown(12);
        int s = lv.surfaceH, floor = s + 10;
        lv.underX0 = x0; lv.underX1 = x1;
        for (int c = 0; c < L; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.ROCK);
        for (int c = 0; c < L; c++) {
            int x = x0 + c, top;
            if (c <= 11) top = g + c;                       // rampa in discesa
            else if (c >= L - 12) top = g + (L - 1 - c);    // rampa in salita
            else top = floor;
            for (int y = g; y < top; y++) lv.set(x, y, Level.EMPTY);
            if (c <= 11 && c > 0) lv.set(x, top, Level.SLOPE_DN);
            if (c >= L - 12 && c < L - 1) lv.set(x, top, Level.SLOPE_UP);
        }
        for (int c : new int[] {16, 17, 24, 25}) for (int y = floor; y < lv.h; y++) lv.set(x0 + c, y, Level.EMPTY);
        lv.darkRects.add(new int[] {x0, g, x1, lv.h - 1});
        for (int c : new int[] {13, 14, 20, 22, 28, 30}) gem(lv, x0 + c, floor - 1);
        for (int c : new int[] {5, 9}) gem(lv, x0 + c, g + c - 1);
        for (int c : new int[] {L - 10, L - 6}) gem(lv, x0 + c, g + (L - 1 - c) - 1);
        foe(lv, x0 + 20, floor - 1, x0 + 18, x0 + 23);
        lv.sections.add(new int[] {x0, x1, Level.SEC_FIXED});
    }

    // ------------------------------------------------------------------ lago

    /**
     * Lago largo quarantasei: una rampa entra in acqua, due speroni di roccia scendono dal pelo dell'acqua e si passa solo
     * nuotando sotto (il secondo più in fondo), tra uno e l'altro si riprende fiato in superficie; dall'altra parte una rampa
     * esce. Gemme lungo i passaggi sott'acqua.
     */
    static void lake(Level lv, int x0) {
        final int L = 46, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, true);
        lv.growDown(12);
        int s = lv.surfaceH, surf = s + 1, bottom = lv.h - 1;
        lv.underX0 = x0; lv.underX1 = x1;
        for (int c = 0; c < L; c++) for (int y = g; y < lv.h; y++) lv.set(x0 + c, y, Level.ROCK);
        for (int c = 0; c < L; c++) {
            int x = x0 + c, top;
            if (c <= 4) top = g + c;                         // rampa che entra in acqua
            else if (c >= L - 5) top = g + (L - 1 - c);      // rampa che ne esce
            else top = bottom;                               // il fondo del lago
            for (int y = g; y < top; y++) lv.set(x, y, Level.EMPTY);
            if (c <= 4 && c > 0) lv.set(x, top, Level.SLOPE_DN);
            if (c >= L - 5 && c < L - 1) lv.set(x, top, Level.SLOPE_UP);
        }
        for (int c = 12; c <= 15; c++) for (int y = g; y <= s + 5; y++) lv.set(x0 + c, y, Level.ROCK);      // primo sperone: si passa sotto
        for (int c = 26; c <= 30; c++) for (int y = g; y <= s + 7; y++) lv.set(x0 + c, y, Level.ROCK);      // secondo, più profondo
        for (int y = bottom - 3; y < bottom; y++) lv.set(x0 + 20, y, Level.ROCK);                          // uno scoglio sul fondo
        for (int c = 0; c < L; c++) for (int y = surf; y < lv.h; y++) if (lv.get(x0 + c, y) == Level.EMPTY) lv.set(x0 + c, y, Level.WATER);
        lv.darkRects.add(new int[] {x0, g, x1, lv.h - 1});
        int[][] gems = {{9, surf + 3}, {13, s + 8}, {14, s + 8}, {18, surf + 1}, {20, bottom - 5}, {23, surf + 3}, {27, s + 9}, {29, s + 9}, {34, surf + 5}, {38, bottom - 1}};
        for (int[] gm : gems) gem(lv, x0 + gm[0], gm[1]);
        lv.sections.add(new int[] {x0, x1, Level.SEC_FOLLOW});
    }

    // ------------------------------------------------------------------ stagno

    /**
     * Stagno largo quaranta al livello del prato: sopra, isolotti di tre caselle a salti di due (un saltello basta); sotto, l'acqua profonda con le
     * sue gemme sul fondo e dentro una nicchia di roccia. Si può passare in tutti e due i modi e cambiare quando si vuole.
     */
    static void pond(Level lv, int x0) {
        final int L = 40, g = groundRow(lv);
        int x1 = x0 + L - 1;
        clear(lv, x0, x1, true);
        lv.growDown(12);
        int s = lv.surfaceH, bottom = lv.h - 2;
        lv.underX0 = x0; lv.underX1 = x1;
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
        lv.sections.add(new int[] {x0, x1, Level.SEC_FOLLOW});
    }

    // ------------------------------------------------------------------ nuvole

    /**
     * Strada tra le nuvole: un fiore a molla sul prato lancia su una fila di nuvole alla riga 3 (il primo batuffolo è lungo e
     * copre tutta la ricaduta del lancio, poi altri quattro separati da due caselle), con le gemme sopra; alla fine si scende. Sotto resta il percorso normale con le sue gemme.
     */
    static void clouds(Level lv, int x0) {
        final int g = groundRow(lv), row = 3;
        int[][] puffs = {{2, 12}, {15, 18}, {21, 24}, {27, 30}, {33, 37}};
        int x1 = x0 + 39;
        for (int x = x0; x <= x1; x++) for (int y = 0; y <= row + 1; y++) lv.set(x, y, Level.EMPTY);     // sopra, nulla d'intralcio
        lv.shards.removeIf(sh -> sh[0] >= x0 && sh[0] <= x1 && sh[1] <= row + 1);
        if (!lv.solid(x0, g)) throw new IllegalStateException("livello " + lv.id + ": il fiore a molla delle nuvole non ha terreno sotto");
        lv.set(x0, g, Level.SPRING);
        for (int y = 0; y < g; y++) if (lv.get(x0, y) != Level.EMPTY) lv.set(x0, y, Level.EMPTY);
        for (int[] p : puffs) {
            for (int c = p[0]; c <= p[1]; c++) lv.set(x0 + c, row, Level.CLOUD);
            for (int c = p[0]; c <= p[1]; c += 2) gem(lv, x0 + c, row - 1);
        }
        lv.sections.add(new int[] {x0, x1, Level.SEC_OPEN});
    }
}
