package com.valeriodipaolo.platformgame.core;

/**
 * Sezioni in grotta dei livelli 2D: sotto la superficie, raggiunte e lasciate senza stacchi (la camera scende e risale col
 * robot). Prototipo nel livello 1: un pozzo nel prato porta giù in una galleria di sfida (pozzi senza fondo, una passerella
 * che crolla) con il gettone d'oro in fondo; si risale alla galleria di sopra, si torna indietro raccogliendo le gemme e,
 * saltando di sporgenza in sporgenza su per lo stesso pozzo, si riemerge al bivio, dove il livello continua.
 */
final class Caves2D {
    private Caves2D() {}

    static void apply(Level lv, int levelNo) {
        if (levelNo == 1) underground(lv, 139);
    }

    /**
     * Grotta a due piani sotto le colonne [e-3, e+36]. Pozzo d'ingresso largo tre (e..e+2) dalla superficie fino in fondo;
     * galleria bassa (righe s+6..s+9) verso destra con i pozzi; in fondo a destra il gettone e la salita alla galleria alta
     * (righe s+1..s+4), che torna a sinistra fino al pozzo; nel pozzo sporgenze alternate per risalire. s = surfaceH.
     */
    static void underground(Level lv, int e) {
        int s = lv.surfaceH;
        lv.growDown(12);
        int x0 = e - 3, x1 = e + 36;
        lv.underX0 = x0; lv.underX1 = x1;
        int g = s - 2;                                         // riga del prato (la superficie è a righe s-2, s-1)
        for (int x = x0; x <= x1; x++) for (int y = s; y < s + 12; y++) lv.set(x, y, Level.ROCK);
        int up0 = s + 1, up1 = s + 4, lo0 = s + 6, lo1 = s + 9;  // gallerie: alta e bassa (pavimenti a s+5 e s+10)
        // pozzo d'ingresso: dal prato fino al fondo della galleria bassa
        for (int x = e; x <= e + 2; x++) for (int y = g; y <= lo1; y++) lv.set(x, y, Level.EMPTY);
        // sporgenze per risalire: a sinistra, poi a destra, poi la superficie
        lv.set(e + 2, up1 + 1, Level.STONE);                   // la galleria alta finisce su una mensola nel pozzo (la colonna di mezzo resta libera)
        lv.set(e, up1 - 1, Level.STONE);
        lv.set(e + 2, up0, Level.STONE);
        // galleria alta: da e+3 a x1-3, pavimento a s+5
        for (int x = e + 3; x <= x1 - 3; x++) for (int y = up0; y <= up1; y++) lv.set(x, y, Level.EMPTY);
        // galleria bassa: da e+3 a x1-1
        for (int x = e + 3; x <= x1 - 1; x++) for (int y = lo0; y <= lo1; y++) lv.set(x, y, Level.EMPTY);
        // pozzi senza fondo nella galleria bassa (la sfida), con una passerella che crolla sopra il più largo
        int[][] pits = {{e + 8, 3}, {e + 15, 5}, {e + 24, 3}};
        for (int[] pt : pits) for (int x = pt[0]; x < pt[0] + pt[1]; x++) for (int y = lo1 + 1; y < s + 12; y++) lv.set(x, y, Level.EMPTY);
        lv.set(e + 17, lo1 + 1, Level.CRUMBLE);
        // in fondo a destra: dalla galleria bassa a quella alta, una sporgenza e un'apertura nel soffitto
        lv.set(x1 - 3, lo1 - 1, Level.STONE);                  // sporgenza sotto l'apertura, poi su fino al pavimento di sopra
        for (int x = x1 - 4; x <= x1 - 3; x++) lv.set(x, up1 + 1, Level.EMPTY);
        // gemme: una scia giù per il pozzo, sopra i pozzi della galleria bassa, lungo tutta la galleria alta
        for (int y = g - 2; y <= lo1 - 1; y += 2) lv.shards.add(new float[] {e + 1, y});
        for (int[] pt : pits) for (int k = 0; k < pt[1]; k++) lv.shards.add(new float[] {pt[0] + k, lo0});
        for (int x = e + 4; x <= x1 - 6; x += 2) lv.shards.add(new float[] {x, up1});
        // il gettone d'oro in fondo alla galleria bassa, dopo i salti
        lv.coin = new float[] {x1 - 2, lo1};
        lv.coinFoe = -1;
        // uno scarabeo che pattuglia la galleria alta
        lv.enemies.add(new float[] {e + 20, up1});
    }
}
