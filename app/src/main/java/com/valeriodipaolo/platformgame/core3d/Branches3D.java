package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Il bivio del livello 2 e la galleria del 18; negli altri livelli i percorsi a cielo aperto di Passages3D.
 *
 * Bivio: un costone di roccia divide il sentiero. Da una parte una grotta con un percorso impegnativo che finisce in alto, col
 * gettone d'oro: da lì si scende con un salto di cinque fino al prato, e dall'uscita non si risale (il gettone si prende solo
 * facendo la grotta). Dall'altra parte, all'aperto, terrazze di pietra. Per prendere tutte le gemme servono i due rami.
 *
 * Galleria: tutto il sentiero passa per un tratto sotto una volta di roccia, senza bivi.
 *
 * I percorsi sono scritti con poche sigle (vedi {@link #lay}) e controllati qui, prima di giocare, con le regole che la prova sul
 * telefono ha dettato: un vuoto sta solo tra due piani alla stessa quota (mai al piede di un gradino più alto, dove sembrerebbe
 * l'alzata di uno scalino), è lungo al massimo tre passi, e ogni piano dove si atterra è profondo almeno due passi.
 */
final class Branches3D {
    private Branches3D() {}

    /** Salto più alto possibile (doppio salto tenuto) e margine: un muro più alto di così non si scavalca. */
    static final float REACH = 4.2f, MARGIN = 0.8f;
    /** Spazio libero sopra il piano più alto nei dintorni: la volta è solo disegnata, il salto più alto non deve toccarla. */
    static final float HEADROOM = 5.6f;
    private static final int P = World3D.PIT;

    /** Solo per gli strumenti di prova: livelli caricati senza bivi né gallerie. */
    static boolean off;

    static void apply(World3D w) {
        if (off) return;
        switch (w.levelNo) {
            // il solo bivio col gettone: grotta e terrazze; le due stringhe partono dalla riga del bivio, prima la grotta poi le terrazze
            case 2: fork(w, 91, -1, "F4 FORD F2 U U U3 G2 F4 B6 U U0 TOP", "F2 U U U7 G2 N6 F4 G3 F4 V V V4"); break;
            // la sola galleria (tutto il sentiero sotto la volta)
            case 18: tunnel(w, 122, "F3 RIDGE6 F2 GB3:3 F2 PIL6 F2 SPLIT6 F3"); break;
            // negli altri livelli un percorso a cielo aperto, ognuno con la sua forma
            default: Passages3D.apply(w); break;
        }
    }

    private static void set(World3D w, int x, int z, int h) { w.height[z * w.W + x] = h; }

    private static float cx(World3D w, float lane) { return lane - w.HALF + 0.5f; }

    private static void gem(World3D w, float lane, float h, int z) { w.gemsList.add(new float[] {cx(w, lane), h + 0.7f, z + 0.5f}); }

    static void calmZone(World3D w, int z0, int z1) { calm(w, z0, z1); }

    static void clearZone(World3D w, int z0, int z1) { clear(w, z0, z1); }

    /** Svuota il tratto: terreno piano, niente casse, nemici, gemme, molle, rovi, getti. Il gettone (e la sua cassa o il suo nemico) deve stare fuori. */
    private static void clear(World3D w, int z0, int z1) {
        if (w.coinCrate >= 0 && w.coinCrate / w.W >= z0 - 2 && w.coinCrate / w.W < z1 + 2)
            throw new IllegalStateException("livello " + w.levelNo + ": la cassa del gettone sta nel tratto " + z0 + "-" + z1);
        Enemy3 coinFoe = w.coinFoeIdx >= 0 && w.coinFoeIdx < w.enemies.size() ? w.enemies.get(w.coinFoeIdx) : null;
        if (coinFoe != null && coinFoe.z >= z0 - 2 && coinFoe.z < z1 + 2)
            throw new IllegalStateException("livello " + w.levelNo + ": il nemico col gettone sta nel tratto " + z0 + "-" + z1);
        w.gemsList.removeIf(g -> g[2] >= z0 - 0.5f && g[2] < z1 + 5f);         // anche subito dopo: dietro la cima della grotta non si vedrebbero
        w.enemies.removeIf(e -> e.z >= z0 - 1 && e.z < z1 + 1);
        if (coinFoe != null) w.coinFoeIdx = w.enemies.indexOf(coinFoe);
        w.springs.removeIf(s -> s[1] >= z0 - 1 && s[1] < z1 + 1);
        w.thorns.removeIf(s -> s[1] >= z0 - 1 && s[1] < z1 + 1);
        for (int z = z0; z < z1; z++) for (int x = 0; x < w.W; x++) { set(w, x, z, 0); w.crate[z * w.W + x] = false; }
        if (w.coin != null && w.coin[2] >= z0 - 2 && w.coin[2] < z1 + 2)
            throw new IllegalStateException("livello " + w.levelNo + ": il gettone del livello sta nel tratto " + z0 + "-" + z1);
    }

    /** Prima del tratto tre righe e dopo quattro di prato senza vuoti: si arriva al bivio e se ne esce con calma. */
    private static void calm(World3D w, int z0, int z1) {
        for (int z = z0 - 3; z < z1 + 4; z++) {
            if (z >= z0 && z < z1) continue;
            for (int x = 0; x < w.W; x++) if (w.height[z * w.W + x] == P)
                throw new IllegalStateException("livello " + w.levelNo + ": vuoto accanto al tratto speciale in " + x + "," + z + " (tratto " + z0 + "-" + z1 + ")");
        }
    }

    // ------------------------------------------------------------------ percorsi a due corsie

    /**
     * Righe di un ramo a due corsie, {esterna, interna} (l'interna è quella accanto al costone). Sigle:
     * Fn piano per n righe · U gradino in su (due righe; Un: n righe) · V gradino in giù (due righe; Vn) · Gn vuoto di n righe ·
     * FORD guado: pietre alternate larghe una corsia e lunghe due passi · Bn trave sulla corsia esterna · Nn cengia: solo la
     * corsia esterna, lungo il vuoto accanto al costone (come Bn, all'aperto) · Z zig-zag tra le due corsie · Sn n pietre alla
     * stessa quota, alternate, separate da un passo di vuoto · TOP la cima della grotta (quota almeno 5): il gettone e poi il
     * salto giù fino al prato.
     */
    private static List<int[]> lay(String spec) {
        List<int[]> rows = new ArrayList<>();
        int h = 0;
        for (String t : spec.trim().split("\\s+")) {
            int n = t.length() > 1 && Character.isDigit(t.charAt(t.length() - 1)) && !t.startsWith("FORD") ? Integer.parseInt(t.replaceAll("[^0-9]", "")) : -1;
            if (t.startsWith("FORD")) {
                int[][] f = {{P, P}, {h, P}, {h, P}, {P, P}, {P, h}, {P, h}, {P, P}};
                for (int[] r : f) rows.add(r.clone());
            } else if (t.startsWith("TOP")) {
                if (h < 5) throw new IllegalStateException("la cima della grotta dev'essere alta almeno 5 (è " + h + ")");
                for (int k = 0; k < 3; k++) rows.add(new int[] {h, h, -2});          // -2: riga del gettone
            } else {
                char c = t.charAt(0);
                switch (c) {
                    case 'F': for (int k = 0; k < n; k++) rows.add(new int[] {h, h}); break;
                    case 'U': h++; for (int k = 0; k < (n < 0 ? 2 : n); k++) rows.add(new int[] {h, h}); break;
                    case 'V': h--; for (int k = 0; k < (n < 0 ? 2 : n); k++) rows.add(new int[] {h, h}); break;
                    case 'G': for (int k = 0; k < n; k++) rows.add(new int[] {P, P}); break;
                    case 'B': case 'N': for (int k = 0; k < n; k++) rows.add(new int[] {h, P}); break;
                    case 'Z': {
                        int[][] z = {{h, P}, {h, P}, {h, h}, {P, h}, {P, h}, {h, h}, {h, P}, {h, P}};
                        for (int[] r : z) rows.add(r.clone());
                        break;
                    }
                    case 'S':
                        for (int k = 0; k < n; k++) {
                            rows.add(new int[] {P, P});
                            int[] s = k % 2 == 0 ? new int[] {h, P} : new int[] {P, h};
                            rows.add(s.clone()); rows.add(s.clone());
                        }
                        rows.add(new int[] {P, P});
                        break;
                    default: throw new IllegalStateException("sigla sconosciuta: " + t);
                }
            }
        }
        return rows;
    }

    /** Quota di una riga: la più bassa delle corsie non vuote (i pilastri sono ostacoli, non gradini), o P se è tutta vuota. */
    private static int rowH(int[] r, int lanes) {
        int m = Integer.MAX_VALUE;
        for (int i = 0; i < lanes; i++) if (r[i] != P) m = Math.min(m, r[i]);
        return m == Integer.MAX_VALUE ? P : m;
    }

    /**
     * Le regole di leggibilità, su un ramo: vuoti di al massimo tre righe tra piani alla stessa quota (o in discesa), piani
     * d'atterraggio di almeno due righe, gradini in su solo da piano a piano (mai subito dopo un vuoto) e di uno alla volta;
     * su ogni corsia nessun pezzo di piano isolato più corto di due righe.
     */
    private static void check(int lv, String what, List<int[]> rows, int lanes, int startH) {
        int prevH = startH, gap = 0, runway = 4;
        for (int i = 0; i < rows.size(); i++) {
            int h = rowH(rows.get(i), lanes);
            if (h == P) { gap++; continue; }
            if (gap > 0) {
                if (gap > 3) throw new IllegalStateException("livello " + lv + " " + what + ": vuoto di " + gap + " righe alla riga " + i);
                if (gap == 3 && runway < 4) throw new IllegalStateException("livello " + lv + " " + what + ": vuoto di tre righe senza quattro righe di rincorsa alla riga " + i);
                if (h > prevH) throw new IllegalStateException("livello " + lv + " " + what + ": dopo il vuoto alla riga " + i + " si atterra più in alto");
                int run = 0;
                for (int k = i; k < rows.size() && rowH(rows.get(k), lanes) != P; k++) run++;
                if (run < 2) throw new IllegalStateException("livello " + lv + " " + what + ": piano d'atterraggio di una riga alla riga " + i);
            } else if (h > prevH + 1) throw new IllegalStateException("livello " + lv + " " + what + ": gradino di " + (h - prevH) + " alla riga " + i);
            runway = gap == 0 && h == prevH ? runway + 1 : 1;              // rincorsa: righe piene di fila alla stessa quota
            gap = 0;
            prevH = h;
        }
        for (int l = 0; l < lanes; l++) {
            int run = 0;
            for (int i = 0; i <= rows.size(); i++) {
                boolean solid = i < rows.size() && rows.get(i)[l] != P;
                if (solid) run++;
                else {
                    if (run == 1) throw new IllegalStateException("livello " + lv + " " + what + ": pezzo di piano lungo una riga sulla corsia " + l + " alla riga " + (i - 1));
                    run = 0;
                }
            }
        }
    }

    /**
     * Bivio dalla riga z0: costone in corsia 2; la grotta a sinistra (side -1, corsie 0-1) o a destra (side +1, corsie 3-4),
     * le terrazze dall'altra parte. I due percorsi partono dalla riga z0; dopo la cima della grotta tre righe di prato (l'uscita),
     * poi il ricongiungimento.
     */
    static void fork(World3D w, int z0, int side, String caveSpec, String openSpec) {
        final int WALL = 2;
        List<int[]> cave = lay(caveSpec), open = lay(openSpec);
        check(w.levelNo, "grotta", cave, 2, 0);
        check(w.levelNo, "terrazze", open, 2, 0);
        if (rowH(open.get(open.size() - 1), 2) != 0) throw new IllegalStateException("livello " + w.levelNo + ": le terrazze non tornano al prato");
        int z1 = z0 + Math.max(cave.size() + 3, open.size());
        if (z1 > w.flagZ - 12) throw new IllegalStateException("livello " + w.levelNo + ": il bivio arriva troppo vicino al traguardo");
        calm(w, z0, z1);
        clear(w, z0, z1);
        // corsie reali: [esterna, interna]
        int[] caveL = side < 0 ? new int[] {0, 1} : new int[] {4, 3};
        int[] openL = side < 0 ? new int[] {4, 3} : new int[] {0, 1};
        int r = z0;
        for (int i = 0; i < cave.size(); i++) {
            int[] row = cave.get(i);
            for (int k = 0; k < 2; k++) set(w, caveL[k], r + i, row[k]);
            if (row.length > 2 && row[2] == -2 && w.coin == null) {             // il gettone in mezzo alla cima
                w.coin = new float[] {(cx(w, caveL[0]) + cx(w, caveL[1])) * 0.5f, row[0] + 0.7f, r + i + 1.5f};
                w.coinCrate = -1; w.coinFoeIdx = -1;
            }
        }
        gems(w, cave, caveL, r);
        for (int i = 0; i < open.size(); i++) for (int k = 0; k < 2; k++) set(w, openL[k], r + i, open.get(i)[k]);
        gems(w, open, openL, r);
        if (w.coin == null) throw new IllegalStateException("livello " + w.levelNo + ": la grotta non ha la cima col gettone");
        // la volta della grotta: sopra il piano più alto nei dintorni + lo spazio del salto più alto, raccordata
        float[] roof = w.caveRoof != null ? w.caveRoof : nanRoof(w);
        float[] raw = new float[z1 - z0];
        for (int z = z0; z < z1; z++) {
            int top = 0;
            for (int d = -3; d <= 3; d++) {
                int q = Math.max(z0, Math.min(z1 - 1, z + d));
                for (int l : caveL) top = Math.max(top, w.height[q * w.W + l]);
            }
            raw[z - z0] = top + HEADROOM;
        }
        smooth(roof, raw, z0, z1);
        w.caveRoof = roof;
        // il costone: più alto della volta e di qualunque salto dalle terrazze (da nessun lato ci si sale sopra)
        for (int z = z0; z < z1; z++) {
            int right = 0;
            for (int d = -2; d <= 2; d++) {
                int q = Math.max(z0, Math.min(z1 - 1, z + d));
                for (int l : openL) right = Math.max(right, w.height[q * w.W + l]);
            }
            set(w, WALL, z, (int) Math.ceil(Math.max(roof[z] + 0.4f, right + REACH + MARGIN)));
        }
        float x0 = cx(w, Math.min(caveL[0], caveL[1])) - 0.5f, x1 = cx(w, Math.max(caveL[0], caveL[1])) + 0.5f;
        // {x0, x1, z0, z1 della volta, tipo, corsia del costone, inizio e fine del bivio, lato della grotta}
        w.caves.add(new float[] {x0, x1, z0 + 2, z1 - 1, 0, WALL, z0, z1, side});
    }

    /** Gemme: una ogni due righe di piano, in mezzo alle corsie piene (sulla trave, sulla trave); una su ogni pietra. */
    private static void gems(World3D w, List<int[]> rows, int[] lanes, int r) {
        int last = -9;
        for (int i = 0; i < rows.size(); i++) {
            int[] row = rows.get(i);
            if (row.length > 2) continue;                                      // la cima è del gettone
            boolean a = row[0] != P, b = row[1] != P;
            if (!a && !b) continue;
            boolean stone = (i > 0 && rowH(rows.get(i - 1), 2) == P) && (a != b);
            if (i > 0 && rowH(rows.get(i - 1), 2) != P && rowH(rows.get(i - 1), 2) > rowH(row, 2)) continue;   // subito sotto un gradino: la camera non la vede
            if (i - last < 2 && !stone) continue;
            if (stone && i - last < 2) continue;
            float lane = a && b ? (lanes[0] + lanes[1]) * 0.5f : a ? lanes[0] : lanes[1];
            gem(w, lane, a ? row[0] : row[1], r + i);
            last = i;
        }
    }

    private static float[] nanRoof(World3D w) {
        float[] roof = new float[w.length];
        java.util.Arrays.fill(roof, Float.NaN);
        return roof;
    }

    private static void smooth(float[] roof, float[] raw, int z0, int z1) {
        for (int z = z0; z < z1; z++) {
            float s = 0; int n = 0;
            for (int d = -2; d <= 2; d++) { int q = z + d - z0; if (q >= 0 && q < raw.length) { s += Math.max(raw[q], raw[z - z0]); n++; } }
            roof[z] = Math.max(raw[z - z0], s / n);
        }
    }

    // ------------------------------------------------------------------ gallerie a cinque corsie

    /**
     * Righe di una galleria a cinque corsie. Sigle: Fn piano · PILn pilastri di roccia alti da aggirare, sfalsati · RIDGEn una
     * cresta: le tre corsie di mezzo alte uno, ai lati il vuoto · GBn:l vuoto di n righe con un ponte largo una corsia (la l) ·
     * SPLITn un crepaccio in mezzo (corsie 1-3) e due cenge ai lati.
     */
    private static List<int[]> layTunnel(String spec) {
        List<int[]> rows = new ArrayList<>();
        for (String t : spec.trim().split("\\s+")) {
            if (t.startsWith("PIL")) {
                int n = Integer.parseInt(t.substring(3));
                for (int k = 0; k < n; k++) {
                    int[] r = {0, 0, 0, 0, 0};
                    if (k % 3 == 1) { if ((k / 3) % 2 == 0) { r[1] = 3; r[3] = 3; } else { r[0] = 3; r[2] = 3; r[4] = 3; } }
                    rows.add(r);
                }
            } else if (t.startsWith("RIDGE")) {
                int n = Integer.parseInt(t.substring(5));
                rows.add(new int[] {0, 1, 1, 1, 0});
                for (int k = 0; k < n; k++) rows.add(new int[] {P, 1, 1, 1, P});
                rows.add(new int[] {0, 1, 1, 1, 0});
            } else if (t.startsWith("GB")) {
                String[] p = t.substring(2).split(":");
                int n = Integer.parseInt(p[0]), l = Integer.parseInt(p[1]);
                for (int k = 0; k < n; k++) { int[] r = {P, P, P, P, P}; r[l] = 0; rows.add(r); }
            } else if (t.startsWith("SPLIT")) {
                int n = Integer.parseInt(t.substring(5));
                for (int k = 0; k < n; k++) rows.add(new int[] {0, P, P, P, 0});
            } else if (t.startsWith("F")) {
                int n = Integer.parseInt(t.substring(1));
                for (int k = 0; k < n; k++) rows.add(new int[] {0, 0, 0, 0, 0});
            } else throw new IllegalStateException("sigla sconosciuta: " + t);
        }
        return rows;
    }

    /** Galleria dalla riga z0: tutto il sentiero sotto una volta di roccia. */
    static void tunnel(World3D w, int z0, String spec) {
        List<int[]> rows = layTunnel(spec);
        check(w.levelNo, "galleria", rows, 5, 0);
        int z1 = z0 + rows.size() + 2;
        if (z1 > w.flagZ - 20) throw new IllegalStateException("livello " + w.levelNo + ": la galleria arriva troppo vicino al traguardo");
        calm(w, z0, z1);
        clear(w, z0, z1);
        int r = z0 + 1;
        for (int i = 0; i < rows.size(); i++) for (int l = 0; l < 5; l++) set(w, l, r + i, rows.get(i)[l]);
        // gemme: una ogni due righe sulla corsia di mezzo dove c'è piano, altrimenti sulla più vicina piena
        for (int i = 0; i < rows.size(); i += 2) {
            int[] row = rows.get(i);
            int best = -1;
            for (int d = 0; d <= 2 && best < 0; d++) for (int l : new int[] {2 - d, 2 + d}) {
                if (best >= 0 || l < 0 || l >= 5 || row[l] == P || row[l] >= 2) continue;
                boolean hidden = false;                                         // non dietro un pilastro: la camera non la vedrebbe
                for (int k = 1; k <= 3; k++) if (i - k >= 0 && rows.get(i - k)[l] != P && rows.get(i - k)[l] >= 2) hidden = true;
                if (!hidden) best = l;
            }
            if (best >= 0) gem(w, best, row[best], r + i);
        }
        float[] roof = w.caveRoof != null ? w.caveRoof : nanRoof(w);
        float[] raw = new float[z1 - z0];
        for (int z = z0; z < z1; z++) {
            int top = 0;
            for (int d = -3; d <= 3; d++) {
                int q = Math.max(z0, Math.min(z1 - 1, z + d));
                for (int l = 0; l < 5; l++) { int h = w.height[q * w.W + l]; if (h != P && h < 3) top = Math.max(top, h); }
            }
            raw[z - z0] = top + HEADROOM;
        }
        smooth(roof, raw, z0, z1);
        w.caveRoof = roof;
        w.caves.add(new float[] {-w.HALF, w.HALF, z0 + 0.5f, z1 - 0.5f, 0, -1, z0, z1, 0});
    }
}
