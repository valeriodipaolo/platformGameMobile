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
        switch (levelNo) {
            case 1: underground(lv, 1); break;                          // la grotta si allunga verso destra sotto il prato
            // nei livelli col fuoco alle spalle (7, 19) niente deviazioni: chi si attarda in grotta verrebbe raggiunto dalle fiamme
            default: break;
        }
    }

    /**
     * Grotta sotto la nicchia segreta (colonne a..a+2, prato alla riga g), che si allunga verso destra (dir 1) o verso sinistra
     * (dir -1, la stessa grotta a specchio attorno al pozzo; la nicchia resta com'è, con la finta parete a destra). Occupa ventidue
     * colonne e le dodici righe sotto la superficie, esattamente un'inquadratura (la camera lì sta ferma).
     */
    static void underground(Level lv, int dir) {
        if (lv.coin == null) throw new IllegalStateException("livello " + lv.id + ": manca la nicchia segreta per l'ingresso della grotta");
        final int a = (int) lv.coin[0], g = (int) lv.coin[1] + 1;
        final int s = lv.surfaceH;
        java.util.function.IntUnaryOperator X = off -> dir > 0 ? a + off : a + 2 - off;   // colonna a distanza off dal pozzo
        int x0 = Math.min(X.applyAsInt(-2), X.applyAsInt(19)), x1 = Math.max(X.applyAsInt(-2), X.applyAsInt(19));
        for (int x = x0; x <= x1; x++) for (int y = g; y < s; y++)          // sopra la grotta solo terreno pieno: nessun burrone ci finisce dentro
            if (!lv.solid(x, y) && !(x >= a && x <= a + 2 && y >= g - 2)) throw new IllegalStateException("livello " + lv.id + ": burrone sopra la grotta in " + x + "," + y);
        lv.growDown(12);
        lv.underX0 = x0; lv.underX1 = x1;
        lv.sections.add(new int[] {x0, x1, Level.SEC_FIXED, Level.D_CAVE});
        for (int x = x0; x <= x1; x++) for (int y = s; y < s + 12; y++) lv.set(x, y, Level.ROCK);
        // la nicchia: pavimento finto sulle prime due colonne (ci si cade dentro), la terza resta vera (ci si atterra uscendo)
        for (int x = a; x <= a + 1; x++) for (int y = g; y < s; y++) lv.set(x, y, Level.FAKE_GROUND);
        int up0 = s + 1, up1 = s + 3, lo0 = s + 5, lo1 = s + 9, loF = s + 10;
        // pozzo: dal pavimento finto della nicchia fino alla galleria bassa
        for (int x = a; x <= a + 2; x++) for (int y = s; y <= lo1; y++) lv.set(x, y, Level.EMPTY);
        lv.set(a + 1, s + 2, Level.STONE);                     // mensola per risalire: dalla galleria alta alla mensola, dalla mensola alla nicchia
        // galleria alta (si percorre al ritorno, verso il pozzo)
        for (int o = 3; o <= 16; o++) for (int y = up0; y <= up1; y++) lv.set(X.applyAsInt(o), y, Level.EMPTY);
        // galleria bassa (all'andata, dal pozzo verso il fondo)
        for (int o = -1; o <= 18; o++) for (int y = lo0; y <= lo1; y++) lv.set(X.applyAsInt(o), y, Level.EMPTY);
        // in fondo il passaggio dalla galleria bassa a quella alta
        for (int o = 17; o <= 18; o++) for (int y = up0; y <= lo1; y++) lv.set(X.applyAsInt(o), y, Level.EMPTY);
        // ---- galleria bassa: due burroni di due caselle, senza fondo
        for (int o : new int[] {5, 6, 11, 12}) for (int y = loF; y < s + 12; y++) lv.set(X.applyAsInt(o), y, Level.EMPTY);
        // in fondo una mensola: dal pavimento alla mensola, dalla mensola alla galleria alta
        lv.set(X.applyAsInt(18), lo1 - 2, Level.STONE);
        // ---- gemme: per terra, dove si cammina
        for (int o : new int[] {1, 3, 8, 9, 14, 15}) lv.shards.add(new float[] {X.applyAsInt(o), lo1});
        for (int o = 4; o <= 16; o += 2) lv.shards.add(new float[] {X.applyAsInt(o), up1});
        // il gettone d'oro in fondo alla galleria bassa
        lv.coin = new float[] {X.applyAsInt(16), lo1};
        lv.coinFoe = -1;
    }
}
