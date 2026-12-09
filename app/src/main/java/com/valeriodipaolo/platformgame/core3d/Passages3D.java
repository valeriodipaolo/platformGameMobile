package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Tratti speciali a cielo aperto dei livelli 3D: platform puro, un percorso con una forma sua in ogni livello (nessuno uguale a
 * un altro), un po' più lungo del sentiero normale. Il gettone d'oro resta dove lo mette Coins3D (in una cassa, addosso a un
 * nemico, in una nicchia, in alto): il tratto non lo tocca.
 *
 * Le regole di leggibilità sono quelle dei bivi (Branches3D): un vuoto che si salta è lungo al massimo tre righe, si atterra
 * alla stessa quota o più in basso, mai al piede di un gradino più alto, e ogni piano d'atterraggio è profondo almeno due righe.
 * Le salite si fanno solo a gradini di uno, su piano continuo.
 */
final class Passages3D {
    private Passages3D() {}

    private static final int P = World3D.PIT;

    /** Mappa del tratto: righe in avanti, cinque corsie; quote (P = vuoto), gemme e casse. */
    static final class Map5 {
        final int[][] h;
        final List<int[]> gems = new ArrayList<>(), crates = new ArrayList<>();

        Map5(int rows, int fill) {
            h = new int[rows][5];
            for (int[] r : h) java.util.Arrays.fill(r, fill);
        }

        Map5 rect(int l0, int l1, int z0, int z1, int v) {
            for (int z = z0; z <= z1; z++) for (int l = l0; l <= l1; l++) h[z][l] = v;
            return this;
        }

        Map5 all(int z0, int z1, int v) { return rect(0, 4, z0, z1, v); }

        Map5 gem(int l, int z) { gems.add(new int[] {l, z}); return this; }

        Map5 crate(int l, int z) { crates.add(new int[] {l, z}); return this; }

        int rows() { return h.length; }
    }

    static void apply(World3D w) {
        switch (w.levelNo) {
            case 4: place(w, 84, stairs()); break;
            case 6: place(w, 99, beams()); break;
            case 10: place(w, 95, columns()); break;
            case 14: place(w, 110, terraces()); break;
            case 16: place(w, 115, islands()); break;
            case 22: place(w, 92, ridge()); break;
            case 28: place(w, 142, tower()); break;
            case 30: place(w, 138, stones()); break;
            default: break;
        }
    }

    // ------------------------------------------------------------------ i percorsi

    /** Gradinata: si sale di tre a gradini larghi tutto il sentiero; in cima un altopiano con un buco in mezzo (si passa sui bordi
     *  o lo si salta) e poi buchi ai lati (si passa sul ponticello in mezzo); un salto di due e si ridiscende. */
    static Map5 stairs() {
        Map5 m = new Map5(34, 0);
        m.all(2, 3, 1).all(4, 5, 2).all(6, 19, 3);
        m.rect(1, 3, 10, 11, P);                         // buco in mezzo all'altopiano
        m.rect(0, 1, 15, 16, P).rect(3, 4, 15, 16, P);   // buchi ai lati: resta il ponticello
        m.all(20, 21, P).all(22, 23, 2).all(24, 25, 1);
        m.gem(2, 3).gem(2, 5).gem(2, 7).gem(0, 10).gem(4, 11).gem(2, 13).gem(2, 16).gem(2, 18).gem(2, 23).gem(2, 28);
        return m;
    }

    /** Travi: un burrone lungo, passato su travi larghe una corsia, interrotte, che cambiano lato su due piazzole. */
    static Map5 beams() {
        Map5 m = new Map5(30, P);
        m.all(0, 2, 0).all(27, 29, 0);
        m.rect(0, 0, 3, 4, 0).rect(0, 0, 7, 8, 0).rect(0, 2, 9, 10, 0);        // trave a sinistra, piazzola
        m.rect(2, 2, 11, 12, 0).rect(2, 2, 15, 16, 0).rect(2, 4, 17, 18, 0);   // trave in mezzo, piazzola
        m.rect(4, 4, 19, 20, 0).rect(4, 4, 23, 24, 0).rect(2, 4, 25, 26, 0);   // trave a destra
        m.gem(0, 3).gem(0, 8).gem(1, 9).gem(2, 11).gem(2, 16).gem(3, 18).gem(4, 19).gem(4, 24).gem(3, 26);
        return m;
    }

    /** Colonne: una scalinata stretta porta a quota tre, poi colonne due per due sopra il vuoto, sfalsate, sempre più basse. */
    static Map5 columns() {
        Map5 m = new Map5(36, P);
        m.all(0, 1, 0).rect(1, 3, 2, 3, 1).rect(1, 3, 4, 5, 2).rect(1, 3, 6, 7, 3);
        m.rect(0, 1, 10, 11, 3).rect(2, 3, 14, 15, 3).rect(3, 4, 18, 19, 2).rect(1, 2, 22, 23, 2).rect(0, 1, 26, 27, 1).rect(1, 3, 30, 31, 0);
        m.all(32, 35, 0);
        m.gem(2, 3).gem(2, 5).gem(2, 7).gem(0, 11).gem(3, 15).gem(4, 19).gem(1, 23).gem(0, 27).gem(2, 31);
        return m;
    }

    /** Terrazze sfalsate: un canale vuoto in mezzo; le terrazze a sinistra e a destra salgono a turno e si passa dall'una
     *  all'altra su ponticelli; in cima un salto di due e si ridiscende. */
    static Map5 terraces() {
        Map5 m = new Map5(34, P);
        m.all(0, 1, 0);
        m.rect(0, 1, 2, 7, 1).rect(3, 4, 2, 5, 0).rect(3, 4, 6, 7, 1).rect(2, 2, 6, 7, 1);    // ponticello 1
        m.rect(3, 4, 8, 13, 2).rect(0, 2, 12, 13, 2);                                           // ponticello 2
        m.rect(0, 1, 14, 19, 3).rect(2, 4, 18, 23, 3);                                          // ponticello 3
        m.rect(2, 4, 24, 25, 3);                                                                // niente vuoto dietro la terrazza alta: si scende a gradini
        m.rect(2, 4, 26, 27, 2).all(28, 29, 1).all(30, 33, 0);
        m.gem(0, 3).gem(4, 4).gem(2, 6).gem(4, 9).gem(2, 12).gem(0, 15).gem(2, 18).gem(4, 21).gem(3, 27).gem(2, 31);
        return m;
    }

    /** Isole: sei isolotti tre per tre a fior di prato, sfalsati a zig-zag, due righe di vuoto tra l'uno e l'altro; su ognuno una
     *  cassa da rompere. */
    static Map5 islands() {
        Map5 m = new Map5(34, P);
        m.all(0, 1, 0).all(29, 33, 0);
        int[][] isl = {{0, 2, 4}, {2, 4, 9}, {1, 3, 14}, {0, 2, 19}, {2, 4, 24}};
        for (int[] i : isl) {
            m.rect(i[0], i[1], i[2], i[2] + 2, 0);
            m.gem(i[0] + 1, i[2] + 1);
        }
        m.crate(0, 5).crate(4, 10).crate(3, 15).crate(0, 20).crate(4, 25);
        return m;
    }

    /** Cresta: una cresta stretta a quota due sopra il vuoto, con una breccia da saltare; si divide in due creste sui bordi e si
     *  ricongiunge; poi un salto di due e si scende. */
    static Map5 ridge() {
        Map5 m = new Map5(36, P);
        m.all(0, 1, 0).rect(1, 3, 2, 3, 1);
        m.rect(2, 2, 4, 6, 2).rect(2, 2, 9, 13, 2);                       // la cresta, con la breccia
        m.all(14, 15, 2).rect(0, 0, 16, 23, 2).rect(4, 4, 16, 23, 2).all(24, 25, 2);
        m.all(28, 29, 1).all(30, 35, 0);
        m.gem(2, 3).gem(2, 5).gem(2, 10).gem(2, 12).gem(2, 15).gem(0, 18).gem(4, 21).gem(2, 25).gem(2, 29);
        return m;
    }

    /** Torre: una torre di pietra alta cinque in mezzo; a sinistra si sale a gradini fino a quota quattro, si passa davanti
     *  alla torre e si scende a destra. Sulla torre, per chi ci salta su, una gemma. */
    static Map5 tower() {
        Map5 m = new Map5(26, P);
        m.all(0, 1, 0).rect(2, 4, 2, 3, 0);
        m.rect(0, 1, 2, 3, 1).rect(0, 1, 4, 5, 2).rect(0, 1, 6, 7, 3).rect(0, 1, 8, 9, 4);
        m.rect(2, 2, 4, 9, 5);                                            // la torre, prima parte
        m.all(10, 11, 4);                                                 // il passaggio in cima, davanti alla torre
        m.rect(2, 2, 12, 17, 5);                                          // seconda parte
        m.rect(3, 4, 12, 13, 3).rect(3, 4, 14, 15, 2).rect(3, 4, 16, 17, 1);
        m.all(18, 25, 0);
        m.gem(0, 3).gem(1, 5).gem(0, 7).gem(1, 9).gem(2, 7).gem(2, 11).gem(4, 13).gem(3, 15).gem(4, 17).gem(2, 20);
        return m;
    }

    /** Pietre: un vuoto lungo passato su pietre larghe una corsia, a zig-zag da un bordo all'altro, con un isolotto a metà. */
    static Map5 stones() {
        Map5 m = new Map5(36, P);
        m.all(0, 2, 0).all(33, 35, 0);
        int[][] st = {{1, 3}, {2, 7}, {3, 11}, {3, 19}, {2, 23}, {1, 27}};
        for (int[] s : st) { m.rect(s[0], s[0], s[1], s[1] + 1, 0); m.gem(s[0], s[1]); }
        m.rect(2, 4, 15, 16, 0).gem(3, 15);
        m.rect(0, 2, 31, 32, 0).gem(1, 31);
        return m;
    }

    // ------------------------------------------------------------------ posa e controlli

    /** Controlla le regole su ogni corsia e posa il tratto dalla riga z0. */
    static void place(World3D w, int z0, Map5 m) {
        check(w.levelNo, m);
        int z1 = z0 + m.rows();
        if (z1 > w.flagZ - 12) throw new IllegalStateException("livello " + w.levelNo + ": il tratto arriva troppo vicino al traguardo");
        Branches3D.calmZone(w, z0, z1);
        Branches3D.clearZone(w, z0, z1);
        for (int z = 0; z < m.rows(); z++) for (int l = 0; l < 5; l++) w.height[(z0 + z) * w.W + l] = m.h[z][l];
        // se dopo il tratto il sentiero è più alto, le ultime righe (sempre di prato piano) fanno da gradini di uno
        int next = Integer.MAX_VALUE;
        for (int l = 0; l < 5; l++) { int hn = w.height[Math.min(w.length - 1, z1) * w.W + l]; if (hn != P) next = Math.min(next, hn); }
        for (int d = 1; next != Integer.MAX_VALUE && d < next; d++)
            for (int z = z1 - 2 * d; z < z1 - 2 * d + 2; z++) {
                boolean flat = true;
                for (int l = 0; l < 5; l++) if (m.h[z - z0][l] != 0) flat = false;
                if (!flat) throw new IllegalStateException("livello " + w.levelNo + ": dopo il tratto il sentiero sale di " + next + " e mancano righe piane per i gradini");
                for (int l = 0; l < 5; l++) w.height[z * w.W + l] = next - d;
            }
        for (int[] g : m.gems) {
            int hh = w.height[(z0 + g[1]) * w.W + g[0]];                  // dopo gli eventuali gradini d'uscita
            if (hh == P) throw new IllegalStateException("livello " + w.levelNo + ": gemma sul vuoto in " + g[0] + "," + g[1]);
            w.gemsList.add(new float[] {g[0] - w.HALF + 0.5f, hh + 0.7f, z0 + g[1] + 0.5f});
        }
        for (int[] c : m.crates) {
            if (m.h[c[1]][c[0]] != 0) throw new IllegalStateException("livello " + w.levelNo + ": cassa non a terra in " + c[0] + "," + c[1]);
            int k = (z0 + c[1]) * w.W + c[0];
            w.crate[k] = true;
            if (w.crateKind != null) w.crateKind[k] = World3D.C_WOOD;
        }
        w.passages.add(new float[] {z0, z1});
    }

    /**
     * Su ogni corsia: un vuoto corto (fino a tre righe) tra due piani si salta, quindi si atterra alla stessa quota o più in
     * basso e su un piano profondo almeno due righe. I vuoti più lunghi non si saltano per quella corsia (si passa da un'altra).
     */
    static void check(int lv, Map5 m) {
        for (int l = 0; l < 5; l++) {
            int z = 0, n = m.rows();
            while (z < n) {
                if (m.h[z][l] != P) { z++; continue; }
                int a = z;
                while (z < n && m.h[z][l] == P) z++;
                int len = z - a;
                if (a == 0 || z >= n || len > 3) continue;
                int before = m.h[a - 1][l], after = m.h[z][l];
                if (after > before) throw new IllegalStateException("livello " + lv + ": corsia " + l + ", dopo il vuoto alla riga " + a + " si atterra più in alto");
                int run = 0;
                for (int k = z; k < n && m.h[k][l] != P; k++) run++;
                if (run < 2) throw new IllegalStateException("livello " + lv + ": corsia " + l + ", piano d'atterraggio di una riga alla riga " + z);
            }
        }
    }
}
