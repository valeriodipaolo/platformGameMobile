package com.valeriodipaolo.platformgame.core;

/**
 * Sezioni in grotta dei livelli 2D, sotto la superficie. Prototipo nel livello 1 (il primo: la grotta è facile, la sfida è
 * trovarla). L'ingresso è segreto, nella nicchia dietro la finta parete dello sperone di roccia: il pavimento della nicchia è
 * finto e si cade nel pozzo fino alla galleria bassa. Due burroni di due caselle, il gettone d'oro in fondo, una mensola per
 * salire nella galleria alta, il ritorno lungo la fila di gemme fino al pozzo e, da una mensola, di nuovo nella nicchia: si esce
 * dalla finta parete esattamente dove si era entrati. Le gemme stanno tutte per terra, dove si cammina.
 */
final class Caves2D {
    private Caves2D() {}

    static void apply(Level lv, int levelNo) {
        if (levelNo == 1) underground(lv);
    }

    /**
     * Grotta sotto la nicchia segreta (colonne a..a+2, prato alla riga g). Tutto in coordinate relative ad a: la grotta occupa
     * le colonne a-2..a+19 e le dodici righe sotto la superficie, esattamente un'inquadratura (la camera lì sta ferma).
     */
    static void underground(Level lv) {
        if (lv.coin == null) throw new IllegalStateException("livello " + lv.id + ": manca la nicchia segreta per l'ingresso della grotta");
        int a = (int) lv.coin[0], g = (int) lv.coin[1] + 1;
        int s = lv.surfaceH;
        int x0 = a - 2, x1 = a + 19;
        for (int x = x0; x <= x1; x++) for (int y = g; y < s; y++)          // sopra la grotta solo terreno pieno: nessun burrone ci finisce dentro
            if (!lv.solid(x, y) && !(x >= a && x <= a + 2 && y >= g - 2)) throw new IllegalStateException("livello " + lv.id + ": burrone sopra la grotta in " + x + "," + y);
        lv.growDown(12);
        lv.underX0 = x0; lv.underX1 = x1;
        for (int x = x0; x <= x1; x++) for (int y = s; y < s + 12; y++) lv.set(x, y, Level.ROCK);
        // la nicchia: pavimento finto sulle prime due colonne (ci si cade dentro), la terza resta vera (ci si atterra uscendo)
        for (int x = a; x <= a + 1; x++) for (int y = g; y < s; y++) lv.set(x, y, Level.FAKE_GROUND);
        int up0 = s + 1, up1 = s + 3, upF = s + 4, lo0 = s + 5, lo1 = s + 9, loF = s + 10;
        // pozzo: dal pavimento finto della nicchia fino alla galleria bassa
        for (int x = a; x <= a + 2; x++) for (int y = s; y <= lo1; y++) lv.set(x, y, Level.EMPTY);
        lv.set(a + 1, s + 2, Level.STONE);                     // mensola per risalire: dalla galleria alta alla mensola, dalla mensola alla nicchia
        // galleria alta (si percorre al ritorno, verso sinistra): da a+3 a a+16
        for (int x = a + 3; x <= a + 16; x++) for (int y = up0; y <= up1; y++) lv.set(x, y, Level.EMPTY);
        // galleria bassa (all'andata, verso destra): da a-1 a a+18
        for (int x = a - 1; x <= a + 18; x++) for (int y = lo0; y <= lo1; y++) lv.set(x, y, Level.EMPTY);
        // in fondo a destra il passaggio dalla galleria bassa a quella alta
        for (int x = a + 17; x <= a + 18; x++) for (int y = up0; y <= lo1; y++) lv.set(x, y, Level.EMPTY);
        // ---- galleria bassa: due burroni di due caselle, senza fondo
        int[][] pits = {{a + 5, 2}, {a + 11, 2}};
        for (int[] pt : pits) for (int x = pt[0]; x < pt[0] + pt[1]; x++) for (int y = loF; y < s + 12; y++) lv.set(x, y, Level.EMPTY);
        // in fondo a destra una mensola: dal pavimento alla mensola, dalla mensola alla galleria alta
        lv.set(a + 18, lo1 - 2, Level.STONE);
        // ---- gemme: per terra, dove si cammina
        int[] lowGems = {a + 1, a + 3, a + 8, a + 9, a + 14, a + 15};
        for (int x : lowGems) lv.shards.add(new float[] {x, lo1});
        for (int x = a + 4; x <= a + 16; x += 2) lv.shards.add(new float[] {x, up1});
        // il gettone d'oro in fondo alla galleria bassa
        lv.coin = new float[] {a + 16, lo1};
        lv.coinFoe = -1;
    }
}
