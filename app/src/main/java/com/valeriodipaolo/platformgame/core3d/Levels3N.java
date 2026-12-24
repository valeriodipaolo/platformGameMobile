package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Livelli 3D riprogettati (dicembre 2026). Ogni livello qui ha anche la versione vecchia, che resta nel codice di prima
 * (LevelTwo, Levels3B, ...): nel menu si sceglie quale giocare. Il livello nuovo costruisce terreno, gemme e nemici (build) e poi,
 * dopo le rifiniture comuni, mette casse rinforzate, gettone e tratti speciali da sé (finish): niente LevelFix, niente rinforzo
 * automatico di una cassa su tre, niente Coins3D/Branches3D.
 *
 * Principi seguiti in tutti i livelli nuovi:
 *  - un'idea centrale per livello (una meccanica o un nemico del tema), presentata da sola, poi messa alla prova, poi combinata;
 *  - difficoltà che cresce dentro il livello e da un livello all'altro; un finale che riassume;
 *  - mai un vuoto dietro una cresta o un'altura: ogni burrone si vede arrivare, in piano o dall'alto;
 *  - fossi al massimo di 4 righe, atterraggi di almeno 2 righe, salite a gradini di uno;
 *  - le gemme indicano la strada o il gesto (sopra una cassa, ad arco sopra un salto, nel varco): mai sparse a caso;
 *  - niente tratti vuoti lunghi, niente copie: un ostacolo che torna, torna con qualcosa in più;
 *  - il gettone è una sfida facoltativa vera, diversa in ogni livello, fuori dal percorso che basta per finire.
 */
public final class Levels3N {
    private Levels3N() {}

    private static final int W = World3D.W5;

    /** Il livello ha una versione nuova. */
    public static boolean has(int id) {
        switch (id) {
            case 2: case 4: case 6: case 8: case 10: case 12: case 14: case 16: case 18: case 20: case 22: case 24: case 26: case 28: case 30: case 32: case 34: case 35: case 36: case 37: case 38: case 39: return true;
            default: return false;
        }
    }

    /**
     * Livelli in cui Valerio ha scelto la versione nuova: niente più selettore nel menu, si gioca solo quella.
     * 8 (4): il nuovo è superiore; 10 (16): tracciato vecchio con il gettone nascosto; 12 (26): il nuovo è nettamente migliore;
     * 14 (6): meglio il nuovo, allungato; 16 (18): prima metà nuova, seconda metà e gettone del vecchio; 18 (28): il nuovo, allungato;
     * 22 (10): il vecchio, con le gemme portate a cento; 2, 4 (14), 26 (30), 29 (8) e 32 (32): nuovi. Restano da decidere, dopo il
     * 34 del menu: 35 (12), 37 (24), 39 (34) e 42-46 (35-39).
     */
    public static boolean decided(int id) {
        return id <= 34 && id % 2 == 0 && id != 12 && id != 24 && id != 34;
    }

    /** Livelli del cielo in cui si esce dal sentiero (World3D.open). */
    static boolean openSides(int id) { return id == 12 || id == 24 || id == 34; }

    /** Zone di sfida facoltativa (righe da-a), dove CheckDesign accetta vuoti tra pilastri e simili. */
    public static int[][] challengeZones(int id) {
        switch (id) {
            case 2: return new int[][] {{91, 130}};              // il bivio: terrazze e grotta
            case 4: return new int[][] {{118, 152}};             // la cresta alta del gettone
            case 12: return new int[][] {{67, 95}, {116, 152}, {300, 324}, {354, 377}};   // la cengia, la guglia, l'arcipelago e la corsa sulle zolle che cedono
            case 14: return new int[][] {{70, 103}, {128, 146}}; // terrazze sospese e pilastri del gettone
            case 6: return new int[][] {{136, 146}};             // il lastrone del gettone
            case 8: return new int[][] {{84, 100}};              // la torre del gettone nella radura
            case 10: return new int[][] {{0, 999}};              // tracciato vecchio: regole vecchie
            case 16: return new int[][] {{0, 999}};              // tracciato vecchio: regole vecchie
            case 18: return new int[][] {{112, 150}, {150, 320}};  // la galleria; la seconda metà è quella vecchia
            case 20: return new int[][] {{0, 999}};              // è una corsa: tre corsie a tutta velocità, come 27, 33 e 45
            case 22: return new int[][] {{178, 190}};            // il pilastro del gettone nel delta
            case 24: return new int[][] {{98, 104}};
            case 26: return new int[][] {{0, 999}};
            case 28: return new int[0][];
            case 30: return new int[][] {{122, 136}};
            case 32: return new int[0][];
            case 34: return new int[][] {{100, 124}, {202, 226}};   // il ponte di nuvole a zig-zag, la cresta del gettone
            case 35: case 36: case 37: case 38: case 39: return new int[][] {{0, 999}};   // tracciato vecchio: regole vecchie              // labirinto: siepi alte ovunque, le regole dei vuoti non c'entrano
            default: return new int[0][];
        }
    }

    /** Terreno, gemme, nemici. */
    static void build(World3D w, int id) {
        switch (id) {
            case 2: LevelTwoN.build(w); break;
            case 4: base(w, 302); burroni(w); break;
            case 6: base(w, 326); lagoGelato(w); break;
            case 8: base(w, 390); boscoInFiamme(w); break;
            // il 22: il vecchio è nettamente migliore (parere di Valerio); resta il vecchio, con le gemme portate a cento
            case 10: LevelTen.build(w); LevelFix.apply(w); break;
            case 12: base(w, LevelSky.rows()); LevelSky.build(w); break;
            case 14: base(w, 254); radure(w); break;
            // il 10: il tracciato vecchio è migliore del nuovo (parere di Valerio); cambia solo il gettone, nascosto
            case 16: Levels3B.build(w, 16); LevelFix.apply(w); break;
            case 18: base(w, 318); ghiaccio(w); break;
            case 20: base(w, ROGO_LEN + 10); rogo(w); break;
            case 22: base(w, 366); giardino(w); break;
            case 24: base(w, 414); cieloAlto(w); break;
            case 26: labirinto(w); break;
            case 28: base(w, 342); arcipelago(w); break;
            case 30: base(w, 380); rovi(w); break;
            case 32: base(w, 404); fugaDalRogo(w); break;
            case 34: base(w, 420); vetta(w); break;
            // l'isola, le dune, la fabbrica: il tracciato vecchio regge (un'idea per livello, in quattro tempi); cambia il gettone,
            // che torna nel punto di sfida pensato per lui invece di cadere da un nemico, e il forte di casse del 35
            case 35: case 36: case 37: Levels3J.build(w, id); LevelFix.apply(w); if (id == 35) forte(w); if (id == 36) tempioFine(w); isola2(w, id); break;
            case 38: case 39: Levels3W.build(w, id); LevelFix.apply(w); isola2(w, id); break;
            default: throw new IllegalArgumentException("livello senza versione nuova: " + id);
        }
    }

    /** Dopo le rifiniture comuni: casse rinforzate, gettone, tratti speciali. */
    static void finish(World3D w, int id) {
        switch (id) {
            case 2:
                steel(w, 4, 33);
                Branches3D.fork(w, 91, -1, "F4 FORD F2 U U U3 G2 F4 B6 U U0 TOP", "F2 U U U7 G2 N6 F4 G3 F4 V V V4");
                break;
            case 4:
                steel(w, 4, 136);
                w.coin = new float[] {-2f, 5.9f, 149.5f};        // in fondo alla cresta alta, oltre la ghianda
                break;
            case 6:
                steel(w, 0, 140);
                w.coinCrate = 140 * w.W + 0;                     // la cassa rinforzata sul lastrone isolato nel crepaccio
                steel(w, 4, 64);
                break;
            case 8:
                steel(w, 3, 120);
                w.coin = new float[] {-1.5f, 5.9f, 95.5f};       // in cima alla torre di massi nella radura, tra i getti di fiamma
                break;
            case 10:
                w.reinforceLikeOld();
                Coins3D.place(w);                                // gettone e percorso del vecchio
                Branches3D.apply(w);
                break;
            case 12:
                w.coin = new float[] {-14.4f, 4.8f, 385.8f};     // sull'isola grande della cascata, dietro la parete: dal sentiero non si vede (LevelSky.finish)
                LevelSky.finish(w);
                break;
            case 14:
                steel(w, 4, 57);
                Passages3D.place(w, 70, Passages3D.terraces());
                w.coin = new float[] {-1f, 6.9f, 144.0f};        // sul quarto pilastro della sfida dopo la collina
                break;
            case 18:
                w.coinFoeIdx = coinFoe18;                        // il gettone del vecchio (pupazzo cecchino sul zig-zag); prima della galleria, che ricalcola l'indice
                Branches3D.tunnel(w, 112, "F3 RIDGE6 F2 GB3:3 F2 PIL6 F2 SPLIT6 F3");
                break;
            case 24:
                steel(w, 4, 96);
                w.coin = new float[] {-2f, 2.8f, 101.0f};        // sul pilastro a sinistra, al centro dell'orbita di un solleone
                break;
            case 28:
                steel(w, 4, 125);
                w.coin = new float[] {2f, 6.6f, 138.5f};          // alto a destra, sul volo della gazza: molla + doppio salto, sterzando
                break;
            case 20:
                w.coin = new float[] {-1f, 0.8f, ROGO_COIN + 0.5f};   // sull'isolotto in mezzo alla lava, dall'altra parte della strada
                break;
            case 22:
                w.coin = null;                                   // dentro la pianta carnivora sul pilastro isolato nel delta: esce quando la si schiaccia (vedi sotto)
                break;
            case 32:
                steel(w, 0, 162);
                w.coinCrate = 162 * w.W + 0;                     // cassa rinforzata sull'isolotto: fermarsi a girarla costa tempo col fuoco dietro
                steel(w, 4, 104);
                break;
            case 34:
                steel(w, 4, 160);
                w.coin = new float[] {-2f, 8.9f, 221.5f};        // in fondo alla cresta altissima a sinistra: ci porta solo la molla
                break;
            case 35:
                w.reinforceLikeOld();
                w.coinCrate = 143 * w.W + 2;                     // la cassa rinforzata al centro del forte di instabili
                break;
            case 36:
                w.reinforceLikeOld();
                w.coin = new float[] {2f, 3.9f, 101.5f};         // sulla colonna a destra: doppio salto senza fermarsi, col masso alle spalle
                break;
            case 37:
                w.reinforceLikeOld();
                w.coin = new float[] {-2f, 0.8f, 106.5f};        // sull'isolotto a sinistra, oltre la fila di zattere a parte
                break;
            case 38:
                w.reinforceLikeOld();
                w.coin = new float[] {0f, 3.9f, 85.5f};          // in fondo alla mesa: ci si sale con la cassa a molla
                break;
            case 39:
                w.reinforceLikeOld();
                w.coin = new float[] {2f, 3.9f, 116.5f};         // in fondo alla passerella sopra le presse
                break;
            case 30:
                steel(w, 4, 140);
                w.coin = new float[] {-2f, 0.8f, 130.0f};        // nella radura di due caselle in mezzo al roveto: ci si salta dentro in obliquo
                break;
            case 16:
                w.reinforceLikeOld();
                Branches3D.apply(w);                             // le isole con le casse (Passages3D), come nel vecchio
                Coins3D.nook(w, 4, 178);                         // nascosto: nella nicchia subito dietro l'ultimo muro, dal varco non si vede
                break;
            default: break;
        }
        tidyEnemies(w);
        sunsOutOfWalls(w);
        if (id == 22)                                            // dopo il riordino dei nemici, che può spostare gli indici
            for (int i = 0; i < w.enemies.size(); i++) {
                Enemy3 e = w.enemies.get(i);
                if (e.type == Enemy3.PLANT && Math.abs(e.x + 2f) < 0.3f && Math.abs(e.z - 185.5f) < 0.6f) w.coinFoeIdx = i;
            }
        if (id != 2 && id != 35) noGemsOnCrates(w);               // la gemma sopra la cassa è il tutorial del livello 2 (e delle casse dell'isola): altrove no
        fillGems(w, 105);
    }

    /** I solleoni girano di traverso alla strada: se la loro riga è un muro col varco, per mezzo giro sparivano dentro la pietra. Si mettono davanti al muro. */
    static void sunsOutOfWalls(World3D w) {
        for (Enemy3 e : w.enemies) {
            if (e.type != Enemy3.SUNNY) continue;
            for (int k = 0; k < 4; k++) {
                int z = (int) Math.floor(e.z);
                boolean in = false;
                for (int x = 0; x < w.W; x++) { int h = w.cell(x, z), h2 = w.cell(x, (int) Math.floor(e.z + 0.5f)); if ((h < 90 && h > e.y0 - 0.9f) || (h2 < 90 && h2 > e.y0 - 0.9f)) in = true; }
                if (!in) break;
                e.z -= 0.8f;
            }
        }
    }

    /** Toglie le gemme messe sopra le casse. */
    static void noGemsOnCrates(World3D w) {
        w.gemsList.removeIf(g -> {
            int col = World3D.xi5(g[0]), row = (int) Math.floor(g[2]);
            if (col < 0 || col >= w.W || row < 0 || row >= w.length || !w.crate[row * w.W + col]) return false;
            return g[1] > 1.2f;                                    // le casse stanno a terra (la loro casella vale già 1): sopra la cassa = oltre 1,2
        });
    }

    /**
     * Almeno cento gemme per livello (regola di Valerio). Se il livello ne ha meno, se ne aggiungono sulle righe piane e libere
     * che non ne hanno vicino, nella corsia dell'ultima gemma incontrata: allungano le file che già indicano la strada.
     */
    static void fillGems(World3D w, int target) {
        int need = target - w.gemsList.size();
        if (need <= 0) return;
        int n = Math.min(w.length - 2, (int) w.flagZ - 3);
        boolean[] has = new boolean[w.length + 2];
        float[] laneAt = new float[w.length + 2];
        for (float[] g : w.gemsList) { int z = (int) Math.floor(g[2]); if (z >= 0 && z < w.length) { has[z] = true; laneAt[z] = g[0]; } }
        java.util.List<int[]> cand = new java.util.ArrayList<>();
        float lane = 0;
        for (int z = 4; z < n; z++) {
            if (has[z]) { lane = Math.round(laneAt[z]); continue; }
            int col = (int) lane + 2, h = w.cell(col, z);
            if (h == World3D.PIT || h >= 99 || w.crate[z * w.W + col]) { col = 2; lane = 0; h = w.cell(col, z); }
            if (h == World3D.PIT || h >= 99 || w.crate[z * w.W + col]) continue;
            boolean flat = true;                                       // terreno piano intorno (niente gradini, niente bordi di vuoto)
            for (int dz = -1; dz <= 1 && flat; dz++) if (w.cell(col, z + dz) != h) flat = false;
            for (int dz = 2; dz <= 4 && flat; dz++) { int hb = w.cell(col, Math.max(0, z - dz)); if (hb != World3D.PIT && hb > h) flat = false; }   // un gradino dietro la nasconderebbe alla camera
            for (float[] t : w.thorns) if (Math.abs(t[0] - lane) < 0.6f && Math.abs(t[1] - (z + 0.5f)) < 1.2f) flat = false;
            for (float[] sp : w.springs) if (Math.abs(sp[1] - (z + 0.5f)) < 1.5f) flat = false;
            if (flat) cand.add(new int[] {z, (int) lane, h});
        }
        int step = Math.max(1, cand.size() / Math.max(1, need));
        for (int i = 0; i < cand.size() && need > 0; i += step, need--) {
            int[] c = cand.get(i);
            gem(w, c[1], c[2] + 0.7f, c[0] + 0.5f);
        }
    }

    // ------------------------------------------------------------------ comuni
    /**
     * Chi cammina parte sul terreno su cui sta (non dentro un rialzo) e fa la ronda solo sul tratto continuo alla sua stessa
     * quota: niente scoiattoli che balzano sopra i burroni o che restano incastrati in una parete. Chi vola resta com'è.
     */
    static void tidyEnemies(World3D w) {
        for (Enemy3 e : w.enemies) {
            if (e.flies() || e.type == Enemy3.LAPILLO) continue;
            int col = World3D.xi5(e.x), row = World3D.zi(e.z);
            if (col < 0 || col >= w.W || row < 0 || row >= w.length) continue;
            int h = w.cell(col, row);
            if (h == World3D.PIT || h >= 99) continue;
            if (e.y < h) { e.y = h; e.baseY = h; e.y0 = h; }
            if (e.type == Enemy3.SNOWMAN || e.type == Enemy3.PLANT || e.type == Enemy3.FROG) continue;   // stanno fermi (o balzano verso il robot)
            if (e.alongZ) {
                int a = row, b = row;
                while (a > 0 && w.cell(col, a - 1) == h) a--;
                while (b < w.length - 1 && w.cell(col, b + 1) == h) b++;
                float lo = Math.max(Math.min(e.lo, e.hi), a + 0.45f), hi = Math.min(Math.max(e.lo, e.hi), b + 0.55f);
                if (hi > lo) { e.lo = lo; e.hi = hi; }
            } else {
                int a = col, b = col;
                while (a > 0 && w.cell(a - 1, row) == h && w.cell(a - 1, Math.min(w.length - 1, row + 1)) != World3D.PIT && w.cell(a - 1, Math.max(0, row - 1)) != World3D.PIT) a--;
                while (b < w.W - 1 && w.cell(b + 1, row) == h && w.cell(b + 1, Math.min(w.length - 1, row + 1)) != World3D.PIT && w.cell(b + 1, Math.max(0, row - 1)) != World3D.PIT) b++;
                float lo = Math.max(Math.min(e.lo, e.hi), a - 2f), hi = Math.min(Math.max(e.lo, e.hi), b - 2f);
                if (hi >= lo) { e.lo = lo; e.hi = hi; e.x = Math.max(lo, Math.min(hi, e.x)); }
            }
        }
    }
    static void base(World3D w, int len) {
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
    }

    /** Cassa rinforzata (si apre solo con la giravolta) alla corsia x, riga z. */
    static void steel(World3D w, int x, int z) {
        int k = z * w.W + x;
        if (!w.crate[k]) throw new IllegalStateException("nessuna cassa in " + x + "," + z);
        w.crateKind[k] = World3D.C_STEEL;
    }


    // ------------------------------------------------------------------ LIVELLO 8 · Bosco d'autunno (4)
    /**
     * L'idea: i ponti. Sentieri stretti sopra i burroni, presentati uno alla volta (un ponte, due ponti tra cui scegliere, un ponte
     * largo due con il riccio sopra, un ponte che sale e scende, tre ponti sfalsati da collegare con salti di lato), poi combinati
     * con i nemici dell'autunno. Il gettone sta in fondo a una cresta alta e stretta, con due buchi e una ghianda: parallela al
     * sentiero, facoltativa, e chi cade perde una vita.
     */
    private static void burroni(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. un ponte solo, al centro
        pit(w, 14, 20, 0, 1); pit(w, 14, 20, 3, 4); gemLine(w, 0, 13, 20);
        // 2. due ponti ai lati: si sceglie (a destra una cassa con la gemma sopra)
        pit(w, 25, 33, 1, 3); gemLine(w, -2, 25, 33); crate(w, 4, 29); gem(w, 2, 1.9f, 29.5f);
        // 3. il riccio: punge (non si schiaccia), sta su un ponte largo due; si passa accanto o lo si gira con la giravolta
        pit(w, 38, 47, 0, 0); pit(w, 38, 47, 3, 4); hog(w, -1f, 42, true, 38.5f, 46.5f); gemLine(w, 0, 37, 47);
        // ghianda che balza di traverso, poi un muretto
        acorn(w, 0, 51); stones(w, 55, new int[] {1, 1, 0, 1, 1}); gem(w, 0, 0.7f, 55.5f);
        // 4. un ponte che sale e scende (si vede tutto: il vuoto è ai lati, non davanti)
        pit(w, 60, 67, 0, 1); pit(w, 60, 67, 3, 4);
        set(w, 2, 60, 1); set(w, 2, 61, 1); set(w, 2, 62, 2); set(w, 2, 63, 2); set(w, 2, 64, 2); set(w, 2, 65, 2); set(w, 2, 66, 1); set(w, 2, 67, 1);
        gem(w, 0, 1.7f, 60.5f); gem(w, 0, 2.7f, 63.5f); gem(w, 0, 2.3f, 66.2f);
        // 5. tre ponti sfalsati: sinistra, centro, destra; si passa dall'uno all'altro con un salto di lato. Il corvo sul secondo
        pit(w, 72, 89, 0, 4);
        for (int z = 72; z <= 77; z++) set(w, 0, z, 0);
        for (int z = 77; z <= 83; z++) set(w, 2, z, 0);
        for (int z = 83; z <= 89; z++) set(w, 4, z, 0);
        set(w, 0, 71, 0); set(w, 4, 90, 0);
        gemLine(w, -2, 72, 76); gemLine(w, 0, 78, 82); gemLine(w, 2, 84, 88);
        crow(w, 0, 80.5f, true, 78f, 83f, 2.0f);                     // avanti e indietro lungo il ponte centrale
        // radura: due ricci di traverso, uno dietro l'altro, e casse
        hog(w, 0, 96, false, -2f, 2f); crate(w, 0, 100); crate(w, 4, 100); hog(w, 0, 104, false, -2f, 2f);
        gemLine(w, 0, 93, 95); gemLine(w, 0, 106, 108);
        // 6. ponte largo tre con le ghiande che lo attraversano a balzi
        pit(w, 111, 118, 0, 0); pit(w, 111, 118, 4, 4); acorn(w, -1f, 113); acorn(w, 1f, 116); gemLine(w, 0, 110, 118);
        // 7. la cresta alta (facoltativa): a sinistra si sale a gradini fino a quota 5 e si corre su una cresta larga una corsia, con
        //    due buchi e una ghianda; in fondo il gettone. Dal sentiero (a destra, oltre un vuoto largo due) la cresta è troppo alta
        //    e lontana per saltarci sopra. Il sentiero intanto ha il suo da fare: riccio, casse, ghianda, corvo
        set(w, 0, 119, 1); set(w, 0, 120, 2); set(w, 0, 121, 3); set(w, 0, 122, 4); set(w, 0, 123, 5);
        for (int z = 124; z <= 150; z++) set(w, 0, z, 5);
        pit(w, 124, 150, 1, 2); pit(w, 130, 131, 0, 0); pit(w, 138, 139, 0, 0);
        add(w, Enemy3.ACORN, -2f, 145.5f, true, 143f, 148f, 0);
        gem(w, -2, 1.7f, 119.5f); gem(w, -2, 2.7f, 120.5f); gem(w, -2, 3.7f, 121.5f); gem(w, -2, 4.7f, 122.5f); gem(w, -2, 6.4f, 130.5f); gem(w, -2, 6.4f, 138.5f);
        hog(w, 1.5f, 128, false, 1f, 2f); crate(w, 3, 136); crate(w, 4, 136); gem(w, 1, 1.9f, 136.5f); gem(w, 2, 1.9f, 136.5f);
        add(w, Enemy3.ACORN, 1.5f, 142, false, 1f, 2f, 0); crow(w, 1.5f, 146, true, 140.5f, 150.5f, 2.0f); gemLine(w, 1.5f, 131, 134); gemLine(w, 1.5f, 144, 146);   // la gazza va avanti e indietro sul sentiero, lontana dal muro
        // 8. il finale: un ponte solo con una ghianda che ci balza sopra avanti e indietro, poi due fossi (3 e 4 righe) e il traguardo
        pit(w, 156, 166, 0, 1); pit(w, 156, 166, 3, 4); add(w, Enemy3.ACORN, 0f, 161.5f, true, 157f, 165f, 0); gemLine(w, 0, 155, 157); gemLine(w, 0, 165, 167);
        pit(w, 171, 173, 0, 4); arc(w, 0, 171, 173);
        pit(w, 178, 181, 0, 4); arc(w, 0, 178, 181);
        crow(w, 0, 186f, true, 183f, 190f, 2.0f); gemLine(w, 0, 184, 188);
        // 9. i ponti che scivolano: largo due, si sposta di una corsia ogni cinque righe, con un riccio di traverso dove si sposta
        pit(w, 194, 218, 0, 4);
        int[] sl = {0, 1, 2, 3, 2};
        for (int z = 194; z <= 218; z++) { int a = sl[Math.min(sl.length - 1, (z - 194) / 5)]; set(w, a, z, 0); set(w, a + 1, z, 0); }
        hog(w, -1f, 203, false, -1f, 0f); hog(w, 1.5f, 213, false, 1f, 2f);
        for (int z = 194; z <= 218; z += 2) gem(w, sl[Math.min(sl.length - 1, (z - 194) / 5)] - 1.5f, 0.7f, z + 0.5f);
        // la radura delle ghiande: tre ghiande che balzano di traverso a ritmi diversi tra due file di casse
        crate(w, 0, 224); crate(w, 4, 224); acorn(w, -1f, 227); acorn(w, 1f, 230); acorn(w, 0f, 233); crate(w, 1, 236); crate(w, 3, 236);
        gemLine(w, 0, 223, 234);
        // i tre ponti paralleli: quello centrale ha la ghianda, quelli laterali il riccio; si cambia ponte saltando a metà
        pit(w, 242, 262, 0, 4); for (int z = 242; z <= 262; z++) { set(w, 0, z, 0); set(w, 2, z, 0); set(w, 4, z, 0); }
        add(w, Enemy3.ACORN, 0f, 248.5f, true, 243f, 252f, 0); hog(w, -2f, 254, true, 252.5f, 261.5f); hog(w, 2f, 246, true, 242.5f, 251.5f);
        gemLine(w, -2, 242, 250); gemLine(w, 2, 253, 261);
        // il finale bis: corvo sopra il fosso lungo, il riccio sulla sponda, l'ultimo ponte stretto
        pit(w, 268, 271, 0, 4); arc(w, 0, 268, 271); crow(w, 0, 269.5f, true, 266.5f, 273.5f, 2.4f);              // fa la spola sopra il fosso: si salta quando è lontana hog(w, 0, 275, false, -2f, 2f);
        pit(w, 280, 286, 0, 1); pit(w, 280, 286, 3, 4); gemLine(w, 0, 280, 286); gemLine(w, 0, 290, 292);
        w.flagZ = 296;
    }



    // ------------------------------------------------------------------ LIVELLO 14 · Lago gelato (6)
    /**
     * L'idea: il crepaccio. Il lago gelato è spaccato e si passa saltando su lastroni e colonne di ghiaccio: prima lastroni larghi
     * e bassi, poi colonne che salgono e scendono, poi colonne strette a zig-zag con la gazza che le sorvola; in mezzo, sulla neve,
     * lepri e pinguini. Una diga di ghiaccio a gradini con la gazza in cima. Il gettone è in una cassa rinforzata su un lastrone
     * isolato nel crepaccio laterale: ci si salta, la si apre con la giravolta stando in equilibrio, e si torna.
     */
    private static void lagoGelato(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. il primo crepaccio: due lastroni larghi tre
        pit(w, 14, 24, 0, 4);
        for (int x = 1; x <= 3; x++) for (int z = 16; z <= 18; z++) set(w, x, z, 0);
        for (int x = 0; x <= 2; x++) for (int z = 21; z <= 23; z++) set(w, x, z, 0);
        gem(w, 0, 1.6f, 15f); gem(w, 0, 0.7f, 17.5f); gem(w, -0.5f, 1.6f, 20f); gem(w, -1, 0.7f, 22.5f);
        // 2. colonne che salgono e scendono
        pit(w, 30, 51, 0, 4);
        for (int z = 32; z <= 34; z++) set(w, 2, z, 0);
        for (int z = 37; z <= 39; z++) { set(w, 2, z, 1); set(w, 3, z, 1); }
        for (int z = 42; z <= 44; z++) { set(w, 1, z, 2); set(w, 2, z, 2); }
        for (int z = 47; z <= 49; z++) set(w, 2, z, 1);
        gem(w, 0, 0.7f, 33.5f); gem(w, 0.5f, 1.7f, 38.5f); gem(w, -0.5f, 2.7f, 43.5f); gem(w, 0, 1.7f, 48.5f);
        // 3. sulla neve: la lepre che balza di traverso, poi due pinguini che fanno la ronda tra le casse (una rinforzata)
        acorn(w, 0, 56); gemLine(w, 0, 54, 58);
        add(w, Enemy3.BEETLE, 0, 61, false, -2f, 2f, 0); crate(w, 0, 64); crate(w, 4, 64); gem(w, -2, 1.9f, 64.5f); gem(w, 2, 1.9f, 64.5f);
        add(w, Enemy3.BEETLE, 0, 67, false, -2f, 2f, 0);
        // 4. colonne strette a zig-zag, una casella ciascuna; la gazza vola di traverso in mezzo
        pit(w, 72, 96, 0, 4);
        int[][] cols = {{2, 73}, {3, 78}, {2, 83}, {1, 88}, {2, 93}};
        for (int[] c : cols) { for (int z = c[1]; z <= c[1] + 2; z++) set(w, c[0], z, 0); gem(w, c[0] - 2, 0.7f, c[1] + 1.5f); }
        crow(w, -0.5f, 86f, true, 83f, 89.5f, 2.2f);         // la gazza fa la spola tra un lastrone e l'altro
        // 5. la diga di ghiaccio: si sale a gradini, in cima la gazza e la lepre, si riscende a gradini
        for (int x = 0; x < W; x++) {
            set(w, x, 98, 1); set(w, x, 99, 1); set(w, x, 100, 2); set(w, x, 101, 2);
            for (int z = 102; z <= 113; z++) set(w, x, z, 3);
            set(w, x, 114, 2); set(w, x, 115, 2); set(w, x, 116, 1); set(w, x, 117, 1);
        }
        gem(w, 0, 1.7f, 98.5f); gem(w, 0, 2.7f, 100.5f); crow(w, 0, 106, true, 103f, 110f, 5.2f); acorn(w, 0, 110);
        gemLine3(w, -2, 3.7f, 103, 105); gemLine3(w, 2, 3.7f, 108, 111);
        // il riccio di ghiaccio di traverso, un muretto col varco, due casse
        hog(w, 0, 122, false, -2f, 2f); stones(w, 126, new int[] {1, 1, 0, 1, 1}); gem(w, 0, 0.7f, 126.5f); crate(w, 1, 130); crate(w, 3, 130); gem(w, -1, 1.9f, 130.5f); gem(w, 1, 1.9f, 130.5f);
        // 6. il crepaccio laterale del gettone (facoltativo): a sinistra un vuoto largo due con un lastrone di una casella; sopra,
        //    la cassa rinforzata col gettone. Il sentiero (corsie 2-4) ha un pinguino e una lepre
        pit(w, 136, 146, 0, 1); set(w, 0, 140, 0); crate(w, 0, 140);
        add(w, Enemy3.BEETLE, 1f, 138, false, 0f, 2f, 0); acorn(w, 1f, 144); gemLine(w, 1, 134, 136);
        // 7. la piana innevata: lepri e riccio di ghiaccio tra le casse
        acorn(w, 0, 153); crate(w, 0, 156); crate(w, 2, 156); crate(w, 4, 156); hog(w, 0, 159, false, -2f, 2f); acorn(w, 1f, 162);
        gem(w, -2, 1.9f, 156.5f); gem(w, 0, 1.9f, 156.5f); gem(w, 2, 1.9f, 156.5f); gemLine(w, 0, 150, 152);
        // 8. il grande crepaccio: lastroni che salgono e scendono e si stringono (tre, due, una corsia), con la gazza in mezzo
        pit(w, 168, 196, 0, 4);
        for (int x = 1; x <= 3; x++) for (int z = 169; z <= 171; z++) set(w, x, z, 0);
        for (int x = 2; x <= 3; x++) for (int z = 174; z <= 176; z++) set(w, x, z, 1);
        for (int x = 1; x <= 2; x++) for (int z = 179; z <= 181; z++) set(w, x, z, 2);
        for (int z = 184; z <= 186; z++) set(w, 1, z, 1);
        for (int x = 0; x <= 2; x++) for (int z = 189; z <= 191; z++) set(w, x, z, 0);
        for (int z = 194; z <= 196; z++) set(w, 2, z, 0);
        gem(w, 0, 0.7f, 170.5f); gem(w, 0.5f, 1.7f, 175.5f); gem(w, -0.5f, 2.7f, 180.5f); gem(w, -1, 1.7f, 185.5f); gem(w, -1, 0.7f, 190.5f); gem(w, 0, 0.7f, 195.5f);
        crow(w, -0.5f, 182.5f, true, 179.5f, 186f, 3.4f);
        // 9. lo slalom tra i lastroni di ghiaccio piantati nella neve: muretti alti due con un varco che cambia lato, una lepre in mezzo
        for (int[] q : new int[][] {{202, 1}, {207, 3}, {212, 0}}) { for (int x = 0; x < W; x++) if (x != q[1]) set(w, x, q[0], 2); gem(w, q[1] - 2, 0.7f, q[0] + 0.5f); }
        acorn(w, 0, 209); add(w, Enemy3.BEETLE, 0, 216, false, -2f, 2f, 0);
        // 7. il finale: colonne che salgono (1, 2) e un ultimo crepaccio con lastroni stretti e la gazza
        pit(w, 222, 232, 0, 4);
        for (int x = 1; x <= 3; x++) { set(w, x, 224, 1); set(w, x, 225, 1); }
        set(w, 2, 228, 2); set(w, 2, 229, 2); set(w, 3, 228, 2);
        gem(w, 0, 1.7f, 224.5f); gem(w, 0, 2.7f, 228.5f);
        pit(w, 238, 250, 0, 4);
        for (int z = 240; z <= 242; z++) set(w, 1, z, 0);
        for (int z = 245; z <= 247; z++) set(w, 2, z, 0);
        gem(w, -1, 0.7f, 241.5f); gem(w, 0, 0.7f, 246.5f); crow(w, -0.5f, 244, true, 240.5f, 247.5f, 2.2f);
        // 10. il pupazzo sul ponte: un ponte stretto sul crepaccio e, in fondo, un pupazzo che tira palle di neve lungo il ponte
        pit(w, 254, 266, 0, 1); pit(w, 254, 266, 3, 4); snowman(w, 2, 270); gemLine(w, 0, 254, 260);
        // i lastroni alla deriva: isolotti stretti sfalsati, la lepre su quello lungo, la gazza sopra l'ultimo salto
        pit(w, 276, 298, 0, 4); island(w, 276, 279, 1, 2); island(w, 283, 289, 2, 4); island(w, 293, 295, 1, 2); island(w, 298, 298, 1, 3);
        add(w, Enemy3.BEETLE, 1f, 286, false, 0f, 2f, 0); crow(w, -0.5f, 296.5f, true, 293f, 300f, 2.2f);
        gem(w, -0.5f, 0.7f, 277.5f); gem(w, 1, 0.7f, 285.5f); gem(w, -0.5f, 0.7f, 294.5f);
        // il finale: due pupazzi ai lati del sentiero tra due muretti di ghiaccio, poi il portone
        for (int x = 0; x < W; x++) if (x != 2) set(w, x, 302, 2); snowman(w, 0, 305); snowman(w, 4, 308);
        for (int x = 0; x < W; x++) if (x != 2) set(w, x, 311, 2); gem(w, 0, 0.7f, 302.5f); gem(w, 0, 0.7f, 311.5f); gemLine(w, 0, 313, 316);
        w.flagZ = 320;
    }


    // ------------------------------------------------------------------ LIVELLO 16 · Ghiaccio (18)
    /** Indice del pupazzo che porta il gettone. */
    private static int coinFoe18;

    /**
     * L'idea: leggere le traiettorie. Il pinguino scivola sulla pancia appena ti vede (lungo il sentiero: ti viene addosso, si
     * schiva cambiando corsia o saltandolo); il pupazzo di neve tira palle (ci si ripara dietro i muretti o ci si sposta). Prima
     * uno alla volta in piano, poi il pinguino su un ponte stretto (lo si salta), i pupazzi sui bordi di un fosso, la galleria di
     * ghiaccio. Dopo la galleria il livello prosegue con la seconda metà della versione vecchia, gettone compreso (il pupazzo
     * cecchino sul sentiero a zig-zag): scelta di Valerio.
     */
    private static void ghiaccio(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. il pinguino di traverso: si passa dietro di lui
        peng(w, 14, -2f, 2f); gemLine(w, -2, 12, 17);
        // il pinguino lungo il sentiero: appena ti vede scivola verso di te; le gemme dicono di spostarsi a destra
        peng2(w, 2, 24, 30); gemLine(w, 0, 20, 23); gemLine(w, 2, 25, 30);
        // 2. il pupazzo: tira dal fondo del prato; ci si ripara dietro i muretti a scacchi
        snowman(w, 2, 44); stones(w, 36, new int[] {0, 1, 1, 0, 0}); stones(w, 40, new int[] {0, 0, 1, 1, 0}); gemLine(w, -1, 35, 40);
        pit(w, 47, 49, 0, 4); arc(w, 0, 47, 49);
        // 3. il ponte stretto con il pinguino che scivola: non c'è dove scansarlo, si salta
        pit(w, 54, 66, 0, 1); pit(w, 54, 66, 3, 4); peng2(w, 2, 60, 65); gemLine(w, 0, 54, 57); gem(w, 0, 1.9f, 60.5f); gemLine(w, 0, 63, 66);
        // due pupazzi sui bordi di un fosso: si salta tra un tiro e l'altro
        snowman(w, 0, 74); snowman(w, 4, 74); pit(w, 76, 78, 0, 4); arc(w, 0, 76, 78); gemLine(w, 0, 71, 74);
        // pista: tre pinguini di traverso a ritmi diversi, casse di riparo (una rinforzata)
        peng(w, 86, -2f, 2f); crate(w, 0, 89); crate(w, 4, 89); peng(w, 92, -2f, 2f); peng(w, 97, -2f, 2f);
        gem(w, -2, 1.9f, 89.5f); gem(w, 2, 1.9f, 89.5f); gemLine(w, 0, 99, 102);
        // un muretto e il riccio di ghiaccio prima della galleria
        stones(w, 102, new int[] {1, 1, 0, 1, 1}); gem(w, 0, 0.7f, 102.5f); hog(w, 0, 106, false, -2f, 2f);
        // 4. la galleria di ghiaccio (Branches3D, righe 112-149)
        // ---- seconda metà: quella del livello vecchio (scelta di Valerio), dai muri con i varchi in poi
        // muri con varchi e pupazzi all'ingresso di ognuno
        wall(w, 158, 2); wall(w, 162, 0); wall(w, 166, 4); wall(w, 170, 1); wall(w, 174, 3);
        snowman(w, 4, 154); snowman(w, 0, 164, 0f); peng(w, 168, -2f, 2f);
        gem(w, 0, 0.7f, 158.5f); gem(w, -2, 0.7f, 162.5f); gem(w, 2, 0.7f, 166.5f); gem(w, -1, 0.7f, 170.5f); gem(w, 1, 0.7f, 174.5f);
        // il campo di fessure: tre burroni di una casella nel ghiaccio, lunghi e stretti
        pit(w, 184, 184, 0, 4); pit(w, 189, 189, 0, 4); pit(w, 194, 194, 0, 4); pit(w, 199, 201, 0, 4); snowman(w, 2, 205);
        gemLine(w, 0, 183, 204);
        // pista dei pinguini: quattro pinguini con casse in mezzo
        for (int x = 0; x < W; x += 2) { crate(w, x, 208); crate(w, x, 218); }
        peng(w, 211, -2f, 2f); peng(w, 213, -2f, 2f); peng(w, 215, -2f, 2f);
        // sentiero a zig-zag con i pupazzi come cecchini
        pit(w, 226, 234, 2, 4); pit(w, 237, 245, 0, 2); pit(w, 248, 256, 0, 0); pit(w, 248, 256, 4, 4);
        gemLine(w, -2, 227, 233); gemLine(w, 2, 238, 244); gemLine(w, 0, 249, 255);
        coinFoe18 = w.enemies.size(); snowman(w, 0, 231, 0f); snowman(w, 4, 242, 0f); peng2(w, 2, 249, 255);
        // l'ultima distesa: pupazzi su isolotti, pinguini che passano sotto di essi
        for (int x = 0; x < W; x++) { set(w, x, 264, 1); for (int z = 265; z <= 272; z++) set(w, x, z, 2); set(w, x, 273, 1); }
        snowman(w, 1, 267, 2f); snowman(w, 3, 271, 2f); gemLine3(w, 0, 2.7f, 265, 272);
        peng(w, 278, -2f, 2f); peng(w, 282, -2f, 2f); crate(w, 1, 286); crate(w, 3, 286); snowman(w, 2, 292);
        stones(w, 298, new int[] {1, 1, 0, 1, 1}); snowman(w, 0, 302); stones(w, 306, new int[] {1, 0, 1, 1, 1});
        gemLine(w, 0, 308, 312);
        w.flagZ = 314;
    }


    // ------------------------------------------------------------------ LIVELLO 18 · Arcipelago (28)
    /**
     * L'idea: le molle sono i ponti tra le isole. Una molla su un'isola larga; una molla che porta in alto, su una terrazza; isole
     * che si restringono con i pinguini; due molle di fila (si atterra e si riparte); il volo attraversato dalla gazza (si sterza o
     * la si colpisce con la giravolta). Il gettone sta in alto sopra quel volo, a destra: serve il doppio salto in volo, sterzando.
     * L'esame: l'arcipelago sparso con i pupazzi e l'ultima molla verso la riva.
     */
    private static void arcipelago(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. la prima molla: si atterra su una riva larga
        padRow(w, 16, 0, 4); pit(w, 17, 25, 0, 4); flight(w, 16); gemLine(w, 0, 28, 31); peng(w, 33, -2f, 2f);
        // 2. la molla che porta in alto: una terrazza a quota 3, poi si scende a gradini
        padRow(w, 40, 1, 3); pit(w, 41, 46, 0, 4);
        for (int x = 0; x < W; x++) { for (int z = 47; z <= 54; z++) set(w, x, z, 3); set(w, x, 55, 2); set(w, x, 56, 1); }
        gem(w, 0, 4.2f, 43.5f); gem(w, 0, 4.6f, 45.5f); gemLine3(w, 0, 3.7f, 48, 52); snowman(w, 4, 53, 3f);
        // 3. isole che si restringono (quattro, tre, due corsie), un pinguino su ognuna
        pit(w, 62, 65, 0, 4); arc(w, 0, 62, 65); island(w, 66, 71, 0, 3); pit(w, 66, 71, 4, 4); peng2(w, 1, 66, 71);
        pit(w, 72, 75, 0, 4); arc(w, 0, 72, 75); pit(w, 76, 82, 0, 0); pit(w, 76, 82, 4, 4); peng2(w, 2, 76, 82);
        pit(w, 83, 85, 0, 4); arc(w, 0, 83, 85); pit(w, 86, 91, 0, 1); pit(w, 86, 91, 4, 4); gemLine(w, 0.5f, 86, 91);
        // 4. due molle di fila: si atterra su un'isola e la seconda molla è in fondo
        padRow(w, 98, 0, 4); pit(w, 99, 107, 0, 4); island(w, 108, 112, 1, 3); pit(w, 108, 112, 0, 0); pit(w, 108, 112, 4, 4); padRow(w, 112, 1, 3); pit(w, 113, 120, 0, 4);
        flight(w, 98); flight(w, 112); gemLine(w, 0, 122, 124);
        crate(w, 0, 125); crate(w, 4, 125); gem(w, -2, 1.9f, 125.5f); gem(w, 2, 1.9f, 125.5f);
        // 5. il volo con la gazza che lo attraversa; in alto a destra il gettone
        padRow(w, 130, 0, 4); pit(w, 131, 139, 0, 4); flight(w, 130); crow(w, 0, 135.5f, false, -2f, 2f, 4.6f);
        snowman(w, 2, 146); gemLine(w, -1, 142, 147);
        // 6. le molle a quote diverse: una porta sulla terrazza a quota 2 (con un pinguino), un'altra dalla terrazza al balcone a
        //    quota 4 (con un pupazzo); si scende a gradini
        padRow(w, 152, 1, 3); pit(w, 153, 158, 0, 4);
        for (int x = 0; x < W; x++) for (int z = 159; z <= 166; z++) set(w, x, z, 2);
        gem(w, 0, 3.4f, 155.5f); gem(w, 0, 3.8f, 157.5f); gemLine3(w, 0, 2.7f, 160, 164); peng(w, 162, -2f, 2f);
        padRow(w, 166, 1, 3); pit(w, 167, 172, 0, 4);
        for (int x = 0; x < W; x++) { for (int z = 173; z <= 180; z++) set(w, x, z, 4); set(w, x, 181, 3); set(w, x, 182, 2); set(w, x, 183, 1); }
        gem(w, 0, 5.4f, 169.5f); gem(w, 0, 5.8f, 171.5f); gemLine3(w, 0, 4.7f, 174, 179); snowman(w, 4, 178, 4f);
        gem(w, 0, 3.7f, 181.5f); gem(w, 0, 2.7f, 182.5f); gem(w, 0, 1.7f, 183.5f);
        // 7. tre molle di fila: due isole in mezzo, sulla seconda un pinguino; non ci si ferma
        padRow(w, 190, 0, 4); pit(w, 191, 198, 0, 4); island(w, 199, 204, 1, 3); pit(w, 199, 204, 0, 0); pit(w, 199, 204, 4, 4); padRow(w, 204, 1, 3);
        pit(w, 205, 212, 0, 4); island(w, 213, 218, 1, 3); pit(w, 213, 218, 0, 0); pit(w, 213, 218, 4, 4); padRow(w, 218, 1, 3); pit(w, 219, 226, 0, 4);
        flight(w, 190); flight(w, 204); flight(w, 218); gem(w, 0, 0.7f, 201.5f); gem(w, 0, 0.7f, 215.5f); peng2(w, 2, 213, 216);
        gemLine(w, 0, 228, 230);
        // 6. l'esame: l'arcipelago sparso, un pupazzo su ogni isola e un pinguino sull'isola lunga; poi l'ultima molla
        pit(w, 232, 266, 0, 4); island(w, 232, 236, 1, 3); island(w, 240, 244, 0, 2); island(w, 248, 252, 2, 4); island(w, 256, 262, 1, 3); island(w, 266, 266, 0, 4);
        snowman(w, 0, 243); snowman(w, 4, 251); peng2(w, 2, 256, 262);
        gem(w, 0, 0.7f, 234); gem(w, -1, 0.7f, 242); gem(w, 1, 0.7f, 250); gem(w, 0, 0.7f, 258);
        padRow(w, 270, 0, 4); pit(w, 271, 279, 0, 4); flight(w, 270); gemLine(w, 0, 282, 286); snowman(w, 2, 290);
        // 7. il gran finale sul pack: la passerella di ghiaccio larga una corsia, con un pinguino che la percorre e un pupazzo in
        //    fondo che tira lungo la passerella; poi un ultimo fosso doppio e il portone
        pit(w, 296, 314, 0, 1); pit(w, 296, 314, 3, 4); peng2(w, 2, 299, 309); snowman(w, 2, 318); gemLine(w, 0, 296, 298);
        pit(w, 322, 325, 0, 4); arc(w, 0, 322, 325); gemLine(w, 0, 328, 332);
        w.flagZ = 336;
    }



    // ------------------------------------------------------------------ LIVELLO 29 · Bosco in fiamme (8)
    /**
     * L'idea: la prima fuga dal fuoco, dove ogni ostacolo ha un ritmo da leggere. Il muro di fuoco parte piano: prima i tronchi
     * che rotolano (uno, poi due a ritmi diversi), poi i getti di fiamma (in fila, poi a scacchiera). Nella radura il fuoco si
     * ferma: lì una torre di massi con i getti sui gradini porta al gettone, senza fretta ma con attenzione. Poi il ponte sulla
     * lava attraversato dai tronchi e lo scatto finale tra muri con un varco e getti, con il fuoco sempre più svelto.
     */
    private static void boscoInFiamme(World3D w) {
        w.fireStart = -14f;
        w.fireZones = new float[][] {{8, 1.5f, 20}, {44, 2.0f, 20}, {82, 0f}, {104, 2.5f, 18}, {150, 2.9f, 15}, {190, 0f}, {204, 3.0f, 15}, {290, 3.2f, 14}};
        gemLine(w, 0, 2, 6);
        // 1. i tronchi: uno solo (le gemme dopo il suo passaggio), poi due a ritmi diversi
        log(w, 16, 3.8f, 0f); gemLine(w, 0, 18, 20);
        log(w, 25, 3.8f, 0.6f); log(w, 30, 3.6f, 2.4f); gem(w, 0, 0.7f, 27.5f); gem(w, 0, 0.7f, 32.5f);
        acorn(w, 0, 37); gemLine(w, -1, 38, 41);
        // 2. i getti di fiamma: una fila che si accende a turno, poi la scacchiera
        jet(w, 1, 47, 2.8f, 0f); jet(w, 2, 47, 2.8f, 0.9f); jet(w, 3, 47, 2.8f, 1.8f); gem(w, 0, 0.7f, 45.5f); gem(w, 0, 0.7f, 49.5f);
        for (int i = 0; i < 5; i++) { int a = (i * 2) % 5, b = (a + 2) % 5; float ph = (i % 2) * 1.4f; jet(w, a, 54 + i * 3, 2.8f, ph); jet(w, b, 54 + i * 3, 2.8f, ph + 1.4f); }
        gemLine(w, 2, 53, 66); crow(w, 0, 70, false, -2f, 2f, 2.1f); gemLine(w, 0, 72, 76); log(w, 79, 3.6f, 1.0f);
        // 3. la radura: il fuoco si ferma. A sinistra la torre di massi (facoltativa) fino a quota 5, con i getti sui gradini; in
        //    cima il gettone. Sul sentiero due casse
        int[] st = {1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 5, 5};
        for (int i = 0; i < st.length; i++) { set(w, 0, 86 + i, st[i]); set(w, 1, 86 + i, st[i]); }
        jet(w, 0, 88, 2.6f, 0f); jet(w, 1, 90, 2.6f, 1.3f); jet(w, 0, 92, 2.6f, 0.6f);
        gem(w, -1.5f, 1.7f, 86.5f); gem(w, -1.5f, 3.7f, 90.5f);
        crate(w, 2, 90); crate(w, 4, 90); gem(w, 0, 1.9f, 90.5f); gem(w, 2, 1.9f, 90.5f); gemLine(w, 1, 94, 100);
        // 4. il ponte sulla lava, largo tre: i tronchi lo attraversano e cadono nella lava a destra; un getto in mezzo
        pit(w, 106, 128, 0, 4);
        for (int z = 106; z <= 128; z++) for (int x = 1; x <= 3; x++) set(w, x, z, 0);
        log(w, 110, 3.6f, 0f); jet(w, 2, 114, 2.8f, 0.7f); log(w, 118, 3.6f, 1.8f); jet(w, 1, 122, 2.8f, 0f); jet(w, 3, 122, 2.8f, 1.4f); log(w, 126, 3.4f, 0.9f);
        gem(w, 0, 0.7f, 108.5f); gem(w, 0, 0.7f, 112.5f); gem(w, 0, 0.7f, 116.5f); gem(w, 0, 0.7f, 120.5f); gem(w, 1, 0.7f, 124.5f);
        crate(w, 1, 120); crate(w, 3, 120);
        // 5. lo scatto finale: muri di tronchi con un varco che cambia lato, un getto in ogni varco a turno, l'ultimo tronco
        wall(w, 136, 4); jet(w, 4, 136, 2.6f, 0f); wall(w, 141, 0); jet(w, 0, 141, 2.6f, 1.3f); wall(w, 146, 2); jet(w, 2, 146, 2.6f, 0.6f);
        gem(w, 2, 0.7f, 134.5f); gem(w, -2, 0.7f, 139.5f); gem(w, 0, 0.7f, 144.5f);
        hog(w, 0, 152, false, -2f, 2f); log(w, 158, 3.4f, 0f); log(w, 163, 3.4f, 1.7f); jet(w, 2, 168, 2.4f, 0f);
        gemLine(w, 0, 170, 176); acorn(w, 0, 180); gemLine(w, 0, 182, 184);
        // 6. seconda parte. La seconda radura: il fuoco si ferma ancora; una piazzola con due ricci e casse
        for (int x = 1; x <= 3; x++) { set(w, x, 192, 1); for (int z = 193; z <= 198; z++) set(w, x, z, 2); set(w, x, 199, 1); }
        hog(w, 0, 195, false, -1f, 1f); crate(w, 0, 196); crate(w, 4, 196); gemLine3(w, 0, 2.7f, 193, 194); gem(w, -2, 1.9f, 196.5f); gem(w, 2, 1.9f, 196.5f);
        // il fuoco riparte più svelto: il ponte sulla lava si stringe a una corsia e i tronchi lo attraversano
        pit(w, 206, 224, 0, 4); for (int z = 206; z <= 224; z++) set(w, 2, z, 0);
        log(w, 210, 3.4f, 0f); log(w, 215, 3.4f, 1.1f); log(w, 220, 3.4f, 2.2f);
        gemLine(w, 0, 206, 208); gem(w, 0, 0.7f, 212.5f); gem(w, 0, 0.7f, 217.5f); gem(w, 0, 0.7f, 222.5f);
        // la scala dei getti: tre gradini con un getto per gradino, il corvo che vola in cima, poi giù a gradini
        for (int x = 0; x < W; x++) {
            for (int z = 230; z <= 233; z++) set(w, x, z, 1);
            for (int z = 234; z <= 237; z++) set(w, x, z, 2);
            for (int z = 238; z <= 245; z++) set(w, x, z, 3);
            for (int z = 246; z <= 247; z++) set(w, x, z, 2);
            for (int z = 248; z <= 249; z++) set(w, x, z, 1);
        }
        jet(w, 1, 231, 2.4f, 0f); jet(w, 3, 231, 2.4f, 1.2f); jet(w, 0, 235, 2.4f, 0.6f); jet(w, 2, 235, 2.4f, 1.8f); jet(w, 4, 235, 2.4f, 0.6f);
        crow(w, 0, 241, false, -2f, 2f, 4.2f); jet(w, 2, 244, 2.4f, 0.9f);
        gem(w, 0, 1.7f, 232.5f); gem(w, -1, 2.7f, 236.5f); gemLine3(w, -2, 3.7f, 239, 243); gem(w, 0, 1.7f, 248.5f);
        // gli isolotti di brace: un riccio su ciascuno, i tronchi che cadono nella lava tra l'uno e l'altro
        pit(w, 257, 285, 0, 4); island(w, 257, 261, 1, 3); island(w, 265, 270, 0, 2); island(w, 274, 279, 2, 4); island(w, 283, 285, 1, 3);
        hog(w, 0, 259, false, -1f, 1f); hog(w, -1, 268, false, -2f, 0f); hog(w, 1, 277, false, 0f, 2f);
        gem(w, 0, 0.7f, 258.5f); gem(w, -1, 0.7f, 266.5f); gem(w, 1, 0.7f, 275.5f); gem(w, 0, 0.7f, 284.5f);
        // le ghiande tra i muri di tronchi: ogni varco ha un getto, e dietro ogni varco cade una ghianda
        wall(w, 292, 1); jet(w, 1, 292, 2.4f, 0f); acorn(w, -1f, 295); wall(w, 299, 3); jet(w, 3, 299, 2.4f, 1.2f); acorn(w, 1f, 302);
        wall(w, 306, 0); jet(w, 0, 306, 2.4f, 0.6f); hog(w, 0, 310, false, -2f, 2f);
        gem(w, -1, 0.7f, 292.5f); gem(w, 1, 0.7f, 299.5f); gem(w, -2, 0.7f, 306.5f);
        // la lava a strisce: tre fossi da saltare con un tronco che rotola su ciascuna sponda d'arrivo
        pit(w, 316, 318, 0, 4); arc(w, 0, 316, 318); log(w, 321, 3.4f, 0f);
        pit(w, 326, 328, 0, 4); arc(w, 0, 326, 328); log(w, 331, 3.4f, 1.0f);
        pit(w, 336, 339, 0, 4); arc(w, 0, 336, 339); log(w, 342, 3.4f, 2.0f);
        // 7. lo scatto finale: la scacchiera dei getti col corvo sopra, l'ultimo ponte stretto con il riccio incontro
        for (int i = 0; i < 4; i++) { int a = (i * 2) % 5; float ph = (i % 2) * 1.2f; jet(w, a, 348 + i * 3, 2.4f, ph); jet(w, (a + 2) % 5, 348 + i * 3, 2.4f, ph + 1.2f); }
        crow(w, 0, 353, false, -2f, 2f, 2.1f); gemLine(w, 1, 347, 358);
        pit(w, 363, 373, 0, 1); pit(w, 363, 373, 3, 4); hog(w, 0, 369, true, 363.5f, 373.5f); gemLine(w, 0, 363, 366);
        gemLine(w, 0, 377, 380);
        w.flagZ = 384;
    }


    // ------------------------------------------------------------------ LIVELLO 31 · Rogo (20)
    static final int ROGO_LEN = 640;
    /** Riga del gettone: il centro dell'isolotto sulla corsia di sinistra. */
    static final int ROGO_COIN = 268;

    /**
     * L'idea: la lava viva, di corsa. Come nelle altre corse il robot va da solo (da 10 a 13 m/s) sulle tre corsie centrali; il
     * fuoco è alle calcagna. Gli ostacoli sono quelli del rogo: salamandre che sputano fuoco, lapilli che schizzano dalla lava,
     * getti, tronchi che rotolano, ponti che si stringono. Due regole perché si possa prendere tutto in un passaggio solo:
     * accanto a ogni ostacolo a tempo c'è sempre una corsia libera, ed è quella con le gemme; dove si salta, le gemme stanno
     * prima dello stacco e oltre l'atterraggio (Levels3W.jumpGems). Il gettone è su un isolotto dall'altra parte della lava:
     * due salti di traverso di fila, nel tratto in cui la strada non ha gemme.
     */
    private static void rogo(World3D w) {
        final int end = ROGO_LEN - 12;
        Levels3W.cart(w, 0, ROGO_LEN + 10);
        w.autoZ = end - 10;
        w.fireStart = -14f;
        w.fireZones = new float[][] {{0, World3D.CART_SPEED - 1.2f, Levels3W.RUN_GAP}};
        gemLine(w, 0, 6, 14);
        // 1. le salamandre: una da scansare, il primo salto col lapillo, poi due affiancate
        sala(w, 1, 27, 23, 31); gemLine(w, 1, 23, 30);
        pit(w, 42, 44, 0, 4); lap(w, 1, 43, 2.4f, 3.2f); Levels3W.jumpGems(w, 42, 1f);
        sala(w, 1, 70, 66, 74); sala(w, 2, 72, 67, 75); gemLine(w, 1, 66, 74);
        // 2. il ponte stretto tra i lapilli: una corsia sola, si va dritti
        pit(w, 86, 106, 0, 1); pit(w, 86, 106, 3, 4); lap(w, 1, 90, 2.6f, 3.4f); lap(w, 3, 95, 2.2f, 3.4f); lap(w, 1, 100, 2.8f, 3.4f); lap(w, 3, 104, 2.4f, 3.4f);
        for (int z = 86; z <= 106; z += 2) gem(w, 0, 0.7f, z + 0.5f);
        // 3. il tronco che attraversa: si salta; poi i getti a due a due, la corsia libera cambia ogni volta
        log(w, 121, 3.6f, 0f); Levels3W.jumpGems(w, 121, 0f);
        jet(w, 1, 150, 2.6f, 0f); jet(w, 2, 150, 2.6f, 1.3f); gemLine(w, 1, 148, 152);
        jet(w, 2, 161, 2.6f, 0.6f); jet(w, 3, 161, 2.6f, 1.9f); gemLine(w, -1, 159, 163);
        jet(w, 1, 172, 2.6f, 0f); jet(w, 3, 172, 2.6f, 1.3f); gemLine(w, 0, 170, 174);
        // 4. la strada a zig-zag sulla lava
        zigzag(w, 186, new int[] {2, 3, 2, 1, 2}, 6);
        lap(w, 1, 194, 2.4f, 3.4f); lap(w, 3, 206, 2.4f, 3.4f);
        gemLine(w, 0, 222, 228);
        // 5. l'isolotto del gettone: la strada è a destra, il gettone a sinistra, in mezzo la lava. Lungo l'isolotto la strada non ha
        //    gemme: chi va a prenderlo non perde niente
        pit(w, 250, 286, 0, 2); pit(w, 250, 286, 4, 4);
        for (int z = ROGO_COIN - 3; z <= ROGO_COIN + 3; z++) set(w, 1, z, 0);
        lap(w, 0, 258, 2.4f, 3.4f); lap(w, 0, 279, 2.4f, 3.4f);
        gemLine(w, 1, 244, 253); gemLine(w, 1, 283, 288);
        // 6. tre salamandre a lati alterni
        sala(w, 1, 302, 299, 305); gemLine(w, 1, 299, 304);
        sala(w, 3, 314, 311, 317); gemLine(w, -1, 311, 316);
        sala(w, 2, 326, 323, 329); gemLine(w, 1, 323, 328);
        // 7. il primo fiume largo: serve il doppio salto, tra due lapilli
        fiume(w, 342); lap(w, 0, 345, 2.2f, 3.6f); lap(w, 4, 350, 2.2f, 3.6f);
        // 8. la gola: pareti alte ai fianchi e un getto a turno su ogni corsia
        for (int z = 370; z <= 400; z++) { set(w, 0, z, 3); set(w, 4, z, 3); }
        jet(w, 1, 375, 2.4f, 0f); jet(w, 2, 375, 2.4f, 1.2f); gemLine(w, 1, 373, 377);
        jet(w, 3, 386, 2.4f, 0.8f); jet(w, 2, 386, 2.4f, 2.0f); gemLine(w, -1, 384, 388);
        sala(w, 1, 396, 393, 399); gemLine(w, 0, 394, 398);
        // 9. due tronchi di fila: due salti a tempo
        log(w, 416, 3.4f, 0f); gemLine(w, 0, 408, 412); log(w, 431, 3.4f, 1.6f); { int land = (int) Math.ceil(431 + 1.3f * w.cartSpeed(431)); gemLine(w, 0, land, land + 4); }
        // 10. il zig-zag veloce, poi un fosso con il lapillo sulla corsia senza gemme
        zigzag(w, 462, new int[] {3, 2, 1, 2, 3}, 5);
        lap(w, 3, 471, 2.2f, 3.4f); lap(w, 3, 475, 2.2f, 3.4f); lap(w, 1, 484, 2.2f, 3.4f);
        pit(w, 500, 502, 0, 4); lap(w, 3, 501, 2.2f, 3.2f); Levels3W.jumpGems(w, 500, -1f);
        // 11. getti e salamandre insieme: resta sempre una corsia
        jet(w, 1, 534, 2.4f, 0f); sala(w, 2, 535, 532, 537); gemLine(w, 1, 531, 537);
        jet(w, 3, 547, 2.4f, 0f); sala(w, 2, 548, 545, 550); gemLine(w, -1, 544, 550);
        // 12. il secondo fiume largo, poi il ponte dei lapilli fino al portone
        fiume(w, 566); lap(w, 0, 569, 2.0f, 3.6f); lap(w, 4, 575, 2.0f, 3.6f);
        pit(w, 588, 610, 0, 1); pit(w, 588, 610, 3, 4); lap(w, 1, 591, 2.2f, 3.4f); lap(w, 3, 595, 2.0f, 3.4f); lap(w, 1, 599, 2.0f, 3.4f); lap(w, 3, 603, 2.0f, 3.4f); lap(w, 1, 607, 2.2f, 3.4f);
        for (int z = 588; z <= 610; z += 2) gem(w, 0, 0.7f, z + 0.5f);
        gemLine(w, 0, end + 2, end + 8);
        w.flagZ = ROGO_LEN - 2;
    }

    /** Una corsia sola sulla lava, che si sposta di una alla volta; al cambio le due corsie restano unite per tre caselle, le gemme vengono dopo. */
    private static void zigzag(World3D w, int z, int[] lanes, int seg) {
        for (int k = 0; k < lanes.length; k++) {
            int zs = z + k * seg;
            for (int q = zs; q < zs + seg; q++) for (int c = 0; c < W; c++) {
                if (c != lanes[k] && !(k > 0 && c == lanes[k - 1] && q < zs + 3)) pit(w, q, q, c, c);
            }
            for (int q = zs + seg - 1; q >= zs + 3; q -= 2) gem(w, lanes[k] - 2, 0.7f, q + 0.5f);
        }
    }

    /** Fiume di lava largo quanto un doppio salto, con le gemme lungo la traiettoria. */
    private static void fiume(World3D w, int z) {
        int L = Math.max(9, Math.round(0.95f * w.cartSpeed(z)));
        pit(w, z, z + L - 1, 0, 4);
        gemLine(w, 0, z - 6, z - 3);
        for (int k = 1; k < L; k += 2) { float u = k / (float) L; gem(w, 0, 1.6f + 2.2f * 4f * u * (1f - u), z + k + 0.5f); }
        gemLine(w, 0, z + L + 1, z + L + 4);
    }


    // ------------------------------------------------------------------ LIVELLO 32 · Fuga dal rogo (32)
    /**
     * L'idea: scegliere la strada mentre il fuoco corre sempre di più. Un riscaldamento con tutto quello che si conosce, poi il
     * bivio: un canale di lava divide il sentiero, a sinistra la via diretta battuta dai lapilli, a destra la via lunga con muretti
     * e getti. Nella radura il fuoco si ferma; poi riparte più svelto e la strada si stringe sulla lava; il fiume con gli isolotti;
     * lo scatto finale. Il gettone è in una cassa rinforzata su un isolotto del fiume: fermarsi a girarla costa tempo prezioso.
     */
    private static void fugaDalRogo(World3D w) {
        w.fireStart = -16f;
        w.fireZones = new float[][] {{8, 1.7f, 22}, {50, 2.2f, 20}, {96, 0f}, {114, 2.7f, 18}, {170, 3.1f, 15}, {232, 0f}, {244, 3.2f, 15}, {310, 3.4f, 13}};
        gemLine(w, 0, 2, 6);
        // 1. riscaldamento: lapillo nella fossa, salamandra, una fila di getti
        pit(w, 16, 19, 0, 4); lap(w, 2, 17, 2.4f, 3.2f); arc(w, 0, 16, 19); sala(w, 3, 27, 23, 31); gemLine(w, -1, 23, 31);
        jet(w, 0, 36, 2.8f, 0f); jet(w, 2, 36, 2.8f, 0.9f); jet(w, 4, 36, 2.8f, 1.8f); gem(w, -1, 0.7f, 36.5f); gem(w, 1, 0.7f, 36.5f);
        // 2. il canale di lava spacca la strada in due, con due ponti di terra. Le gemme sono una linea sola che passa da una riva
        //    all'altra: col fuoco alle spalle non si torna indietro, quindi niente vie alternative con gemme da entrambe le parti
        pit(w, 44, 54, 2, 2); pit(w, 57, 65, 2, 2); pit(w, 68, 78, 2, 2);
        lap(w, 2, 50, 2.4f, 3.2f); lap(w, 2, 61, 2.2f, 3.2f); lap(w, 2, 73, 2.3f, 3.2f);
        gemLine(w, -1.5f, 44, 53); gem(w, 0, 0.7f, 55.5f); gemLine(w, 1.5f, 58, 64); gem(w, 0, 0.7f, 66.5f); gemLine(w, -1.5f, 69, 78);
        for (int z : new int[] {50, 72}) { set(w, 3, z, 1); set(w, 4, z, 1); }
        jet(w, 0, 48, 2.8f, 0f); jet(w, 3, 60, 2.8f, 0.7f); jet(w, 4, 63, 2.8f, 2.1f); jet(w, 1, 71, 2.8f, 0f); jet(w, 0, 75, 2.8f, 1.4f);
        sala(w, 2, 84, 80, 88); gemLine(w, 1, 82, 88); log(w, 92, 3.6f, 0.8f);
        // 3. la radura: il fuoco si ferma; una terrazza e casse
        for (int x = 1; x <= 3; x++) { set(w, x, 98, 1); for (int z = 99; z <= 103; z++) set(w, x, z, 2); set(w, x, 104, 1); }
        gemLine3(w, 0, 2.7f, 99, 103); crate(w, 0, 104); crate(w, 4, 104); gem(w, -2, 1.9f, 104.5f); gem(w, 2, 1.9f, 104.5f);
        // 4. il fuoco riparte più svelto e la strada si stringe sulla lava, con i lapilli ai lati
        pit(w, 116, 138, 0, 1); pit(w, 116, 138, 3, 4); lap(w, 1, 121, 2.4f, 3.4f); lap(w, 3, 127, 2.2f, 3.4f); lap(w, 1, 133, 2.6f, 3.4f);
        gemLine(w, 0, 116, 138); sala(w, 2, 143, 140, 146);
        // 5. il fiume di lava con gli isolotti; sull'isolotto lungo, a sinistra, la cassa rinforzata del gettone
        pit(w, 150, 176, 0, 4); island(w, 150, 153, 1, 3); island(w, 157, 164, 0, 2); island(w, 168, 172, 2, 4); island(w, 176, 176, 0, 4);
        lap(w, 2, 155, 2.4f, 3.4f); lap(w, 3, 166, 2.6f, 3.4f); lap(w, 1, 174, 2.2f, 3.4f); crate(w, 0, 162);
        gem(w, 0, 0.7f, 151); gem(w, -1, 0.7f, 159); gem(w, 1, 0.7f, 170);
        // 6. lo scatto finale: getti a scacchiera, due tronchi, due salamandre, l'ultimo fosso
        for (int i = 0; i < 4; i++) { int a = (i * 2) % 5; float ph = (i % 2) * 1.3f; jet(w, a, 182 + i * 3, 2.6f, ph); jet(w, (a + 2) % 5, 182 + i * 3, 2.6f, ph + 1.3f); }
        gemLine(w, 1, 181, 193);
        log(w, 198, 3.4f, 0f); log(w, 202, 3.4f, 1.6f); sala(w, 1, 210, 206, 214); sala(w, 3, 214, 208, 218);
        pit(w, 222, 224, 0, 4); arc(w, 0, 222, 224); gemLine(w, 0, 227, 230);
        // 7. seconda parte. Una sosta su una piazzola (il fuoco si ferma), poi i pilastri di basalto sulla lava: ognuno più alto e
        //    spostato di lato, con un lapillo che schizza in mezzo a ogni salto. Dall'ultimo si scende a gradini, senza vuoti nascosti
        for (int x = 1; x <= 3; x++) { set(w, x, 234, 1); for (int z = 235; z <= 239; z++) set(w, x, z, 2); set(w, x, 240, 1); }
        sala(w, 2, 237, 235, 239, 2f); crate(w, 0, 238); crate(w, 4, 238); gem(w, 0, 2.7f, 235.5f);
        pit(w, 250, 276, 0, 4);
        for (int z = 251; z <= 254; z++) for (int x = 1; x <= 3; x++) set(w, x, z, 1);
        for (int z = 257; z <= 260; z++) for (int x = 0; x <= 2; x++) set(w, x, z, 2);
        for (int z = 263; z <= 266; z++) for (int x = 2; x <= 4; x++) set(w, x, z, 3);
        for (int z = 269; z <= 276; z++) for (int x = 0; x < W; x++) set(w, x, z, z <= 272 ? 3 : z <= 274 ? 2 : 1);
        lap(w, 1, 255, 2.4f, 4.6f); lap(w, 3, 261, 2.2f, 5.6f); lap(w, 2, 267, 2.4f, 6.2f); jet(w, 1, 271, 2.4f, 0f); jet(w, 3, 271, 2.4f, 1.2f);
        gem(w, 0, 1.7f, 252.5f); gem(w, 0, 1.7f, 253.5f); gem(w, -1, 2.7f, 258.5f); gem(w, -1, 2.7f, 259.5f); gem(w, 1, 3.7f, 264.5f); gem(w, 1, 3.7f, 265.5f);
        gem(w, 0, 3.7f, 270.5f); gem(w, 0, 3.7f, 271.5f); gem(w, 0, 2.7f, 273.5f); gem(w, 0, 1.7f, 275.5f);
        // la scala di basalto: tre gradini, su ognuno una salamandra di traverso al sentiero; in cima i getti, poi si scende
        for (int x = 0; x < W; x++) {
            for (int z = 284; z <= 288; z++) set(w, x, z, 1);
            for (int z = 289; z <= 293; z++) set(w, x, z, 2);
            for (int z = 294; z <= 302; z++) set(w, x, z, 3);
            for (int z = 303; z <= 304; z++) set(w, x, z, 2);
            for (int z = 305; z <= 306; z++) set(w, x, z, 1);
        }
        sala(w, 1, 286, 284, 288, 1f); sala(w, 3, 291, 289, 293, 2f); sala(w, 2, 299, 295, 302, 3f);
        jet(w, 0, 297, 2.4f, 0f); jet(w, 4, 297, 2.4f, 1.2f);
        gem(w, 1, 1.7f, 285.5f); gem(w, -1, 2.7f, 290.5f); gemLine3(w, -2, 3.7f, 295, 301); gem(w, 0, 1.7f, 305.5f);
        // il fiume largo: gli isolotti si stringono a una corsia, un lapillo per salto e tronchi sugli isolotti lunghi
        pit(w, 314, 344, 0, 4); island(w, 314, 318, 1, 3); island(w, 322, 327, 2, 3); island(w, 331, 336, 1, 2); island(w, 340, 344, 2, 2);
        lap(w, 2, 320, 2.2f, 3.4f); lap(w, 2, 329, 2.2f, 3.4f); lap(w, 1, 338, 2.2f, 3.4f); log(w, 325, 3.4f, 0.4f); log(w, 334, 3.4f, 1.4f);
        gem(w, 0, 0.7f, 315.5f); gem(w, 0.5f, 0.7f, 323.5f); gem(w, -0.5f, 0.7f, 332.5f); gem(w, 0, 0.7f, 341.5f);
        // 8. lo scatto finale: muri con varco, ogni varco con un getto; due salamandre; l'ultimo fosso col lapillo
        wall(w, 352, 1); jet(w, 1, 352, 2.2f, 0f); wall(w, 357, 3); jet(w, 3, 357, 2.2f, 1.1f); wall(w, 362, 0); jet(w, 0, 362, 2.2f, 0.5f);
        gem(w, -1, 0.7f, 352.5f); gem(w, 1, 0.7f, 357.5f); gem(w, -2, 0.7f, 362.5f);
        sala(w, 1, 370, 366, 374); sala(w, 3, 374, 368, 378); gemLine(w, 0, 366, 378);
        pit(w, 384, 387, 0, 4); lap(w, 2, 385, 2.2f, 3f); arc(w, 0, 384, 387); gemLine(w, 0, 391, 394);
        w.flagZ = 398;
    }



    // ------------------------------------------------------------------ LIVELLO 24 · Giardino (22)
    /**
     * L'idea: le trappole del giardino. La pianta carnivora si schiaccia solo da chiusa (quando trema sta per scattare: si
     * aspetta); la rana si gira verso di te e ti balza addosso (si salta o ci si sposta). Prima una alla volta, poi due piante a
     * ritmi sfalsati, le rane sulle sponde del ruscello, le piante sulle terrazze fiorite, i varchi delle siepi con la pianta
     * dentro. Il gettone sta in fondo a una serra stretta, larga una corsia, con tre piante in fila: niente scorciatoie, si
     * schiacciano una dopo l'altra al momento giusto.
     */
    private static void giardino(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. subito insieme: due piante sfalsate ai lati e la rana in mezzo che balza; poi il muretto col varco presidiato
        plant(w, 1, 12); plant(w, 3, 15); frog(w, 2, 19); gem(w, -1, 1.4f, 12.5f); gem(w, 1, 1.4f, 15.5f);
        stones(w, 24, new int[] {0, 1, 1, 1, 1}); plant(w, 0, 24); frog(w, 3, 27); gemLine(w, -2, 21, 23);
        // 2. il ruscello largo (doppio salto) con la rana che aspetta sull'altra sponda, poi il ponte stretto: la pianta sta SUL
        //    ponte, non la si aggira: si aspetta il morso e la si schiaccia
        pit(w, 33, 36, 0, 4); arc(w, 0, 33, 36); frog(w, 2, 40); gemLine(w, 1, 39, 42);
        pit(w, 46, 58, 0, 4); for (int z = 46; z <= 58; z++) set(w, 2, z, 0);
        plant(w, 2, 52); gemLine(w, 0, 46, 50); gemLine(w, 0, 54, 58);
        // 3. le terrazze fiorite a gradoni: una pianta su ogni gradino, la rana in cima; si scende a gradoni dall'altra parte
        for (int x = 0; x < W; x++) {
            for (int z = 64; z <= 67; z++) set(w, x, z, 1);
            for (int z = 68; z <= 71; z++) set(w, x, z, 2);
            for (int z = 72; z <= 80; z++) set(w, x, z, 3);
            for (int z = 81; z <= 83; z++) set(w, x, z, 2);
            for (int z = 84; z <= 86; z++) set(w, x, z, 1);
        }
        plant(w, 3, 66, 1f); plant(w, 1, 70, 2f); frog(w, 2, 76); plant(w, 4, 79, 3f);
        gem(w, -1, 1.7f, 65.5f); gem(w, 1, 2.7f, 69.5f); gemLine3(w, -2, 3.7f, 73, 78); gem(w, 0, 2.7f, 82.5f); gem(w, 0, 1.7f, 85.5f);
        // 4. le siepi doppie: due muri ravvicinati con i varchi su lati opposti; tra i due una rana, nel secondo varco una pianta
        wall(w, 94, 0); frog(w, 2, 96); wall(w, 98, 4); plant(w, 4, 98);
        gem(w, -2, 0.7f, 94.5f); gem(w, 2, 1.4f, 98.5f);
        wall(w, 106, 3); plant(w, 1, 108); wall(w, 110, 1); frog(w, 3, 112);
        gem(w, 1, 0.7f, 106.5f); gem(w, -1, 0.7f, 110.5f);
        // 5. il fiore a molla sopra il fiume; all'atterraggio due rane, una per lato
        padRow(w, 118, 0, 4); pit(w, 119, 127, 0, 4); flight(w, 118); frog(w, 1, 132); frog(w, 3, 134); gemLine(w, 0, 136, 138);
        // 6. il sentiero di rovi con le piante agli angoli: dove il sentiero svolta c'è sempre una pianta
        thornPath(w, 142, 149, 1); thornPath(w, 150, 157, 3); thornPath(w, 158, 163, 2);
        plant(w, 1, 149); plant(w, 3, 157); frog(w, 2, 161); gemLine(w, -1, 142, 147); gemLine(w, 1, 151, 155);
        // 7. il delta: isolotti con rane e piante; a sinistra, isolato nel fiume, il pilastro del gettone (facoltativo) con una pianta
        //    sopra: dal sasso sull'isolotto si salta sul pilastro quando la pianta ha appena morso, la si schiaccia, si prende il
        //    gettone e si salta sull'isolotto dopo
        pit(w, 170, 204, 0, 4); island(w, 170, 174, 1, 3); island(w, 178, 184, 2, 4); island(w, 189, 194, 1, 3); island(w, 199, 204, 2, 4);
        set(w, 2, 181, 1); set(w, 0, 185, 2); plant(w, 0, 185, 2f);
        frog(w, 2, 172); plant(w, 4, 183); frog(w, 2, 192); plant(w, 3, 202);
        gem(w, 0, 0.7f, 171.5f); gem(w, 1, 0.7f, 179.5f); gem(w, 0, 1.7f, 181.5f); gem(w, -1, 0.7f, 190.5f); gem(w, 1, 0.7f, 200.5f);
        // 8. il giardino incolto (seconda parte, tutto insieme). Il ponte a zig-zag con una pianta a ogni svolta e una rana sul
        //    tratto lungo
        pit(w, 212, 238, 0, 4);
        for (int z = 212; z <= 219; z++) set(w, 1, z, 0);
        for (int x = 1; x <= 3; x++) set(w, x, 220, 0);
        for (int z = 220; z <= 229; z++) set(w, 3, z, 0);
        for (int x = 1; x <= 3; x++) set(w, x, 230, 0);
        for (int z = 230; z <= 238; z++) set(w, 1, z, 0);
        plant(w, 1, 220); plant(w, 3, 230); frog(w, 3, 225); plant(w, 1, 236);
        gemLine(w, -1, 212, 218); gemLine(w, 1, 222, 228); gemLine(w, -1, 231, 234);
        // la serra alta: la molla sale sul tetto a quota 3, dove piante e rane si alternano su una corsia larga tre; si scende a gradini
        padRow(w, 246, 1, 3);
        for (int z = 252; z <= 268; z++) for (int x = 0; x < W; x++) set(w, x, z, (x == 0 || x == 4) ? 4 : 3);
        for (int x = 0; x < W; x++) { set(w, x, 269, 2); set(w, x, 270, 2); set(w, x, 271, 1); set(w, x, 272, 1); }
        plant(w, 1, 255, 3f); frog(w, 3, 258); plant(w, 2, 262, 3f); frog(w, 1, 265); plant(w, 3, 267, 3f);
        gemLine3(w, 0, 3.7f, 253, 254); gem(w, 1, 3.7f, 257.5f); gem(w, -1, 3.7f, 261.5f); gem(w, 1, 3.7f, 264.5f); gemLine3(w, 0, 1.7f, 271, 272);
        // gli stagni: tre fossi sempre più lunghi, una rana su ogni sponda d'arrivo e piante ai lati della corsa
        pit(w, 282, 283, 0, 4); arc(w, 0, 282, 283); frog(w, 2, 286);
        plant(w, 0, 289); plant(w, 4, 289); pit(w, 292, 294, 0, 4); arc(w, 0, 292, 294); frog(w, 1, 298); frog(w, 3, 299);
        pit(w, 304, 307, 0, 4); arc(w, 0, 304, 307); plant(w, 2, 311);
        // la siepe tripla: tre muri a una riga l'uno dall'altro, i varchi a zig-zag, una pianta nell'ultimo
        wall(w, 318, 0); wall(w, 320, 2); wall(w, 322, 4); plant(w, 4, 322); frog(w, 1, 326);
        gem(w, -2, 0.7f, 318.5f); gem(w, 0, 0.7f, 320.5f); gem(w, 2, 1.4f, 322.5f);
        // 9. il finale: il ponte stretto sul ruscello con pianta e rana, poi le piante a coppie davanti al portone
        pit(w, 332, 344, 0, 1); pit(w, 332, 344, 3, 4); frog(w, 2, 336); plant(w, 2, 341); gemLine(w, 0, 332, 334);
        plant(w, 0, 349); plant(w, 4, 349); frog(w, 2, 352); gemLine(w, 0, 354, 356);
        w.flagZ = 360;
    }


    // ------------------------------------------------------------------ LIVELLO 26 · Rovi (30)
    /** Rovi su tutte le corsie tranne lane, una riga sì e una no. */
    private static void thornPath(World3D w, int z0, int z1, int lane) {
        for (int z = z0; z <= z1; z += 2) for (int x = 0; x < W; x++) if (x != lane) thorn(w, x, z);
    }

    /**
     * L'idea: i rovi disegnano il sentiero. Un sentiero dritto, poi che svolta, poi che si divide in due (a sinistra una rana e più
     * gemme, a destra una pianta), poi sale su una terrazza spinosa; un roveto intero da scavalcare col fiore a molla; le rane che
     * abitano il sentiero; l'esame su un ponte stretto. Il gettone sta in una radura di una casella in mezzo al roveto accanto al
     * sentiero: ci si salta dentro con precisione e si risalta fuori.
     */
    private static void rovi(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. il sentiero dritto, con una pianta in fondo
        thornPath(w, 14, 24, 2); gemLine(w, 0, 14, 24); plant(w, 2, 28);
        // 2. il sentiero che svolta due volte
        thornPath(w, 34, 41, 1); thornPath(w, 42, 49, 3); gemLine(w, -1, 34, 41); gemLine(w, 1, 42, 49);
        // 3. il sentiero che si divide: a sinistra la rana e più gemme, a destra la pianta; in mezzo il roveto
        for (int z = 54; z <= 66; z += 2) for (int x = 1; x <= 3; x++) thorn(w, x, z);
        frog(w, 0, 60); gemLine(w, -2, 54, 66); plant(w, 4, 61);
        // 4. la terrazza spinosa: si sale, in cima il sentiero fa lo slalom tra i rovi, si scende
        for (int x = 0; x < W; x++) { set(w, x, 72, 1); set(w, x, 73, 1); for (int z = 74; z <= 83; z++) set(w, x, z, 2); set(w, x, 84, 1); set(w, x, 85, 1); }
        for (int z = 74; z <= 83; z++) { thorn(w, 0, z); thorn(w, 4, z); }
        thorn(w, 1, 76); thorn(w, 2, 76); thorn(w, 2, 79); thorn(w, 3, 79); thorn(w, 1, 82); thorn(w, 2, 82);
        gem(w, 1, 2.7f, 76.5f); gem(w, -1, 2.7f, 79.5f); gem(w, 1, 2.7f, 82.5f);
        // 5. il roveto intero: il fiore a molla lo scavalca (ai lati dei fiori, rovi). Prima era lungo otto righe e chi arrivava piano
        //    sul fiore atterrava dentro, colpito a ripetizione
        thorn(w, 0, 92); thorn(w, 4, 92); padRow(w, 92, 1, 3);
        for (int z = 93; z <= 98; z++) for (int x = 0; x < W; x++) thorn(w, x, z);   // sei righe: il volo atterra con tre righe di margine
        flight(w, 92);
        // 6. le rane abitano il sentiero: si salta loro in testa o si aspetta che balzino
        thornPath(w, 108, 120, 2); frog(w, 2, 111); frog(w, 2, 117); gemLine(w, 0, 108, 109); gemLine(w, 0, 119, 120);
        // 7. il roveto del gettone (facoltativo) a sinistra: rovi fitti su due corsie, con una radura di due caselle: dal sentiero ci si
        //    salta dentro in obliquo scavalcando la corsia di rovi, e si risalta fuori. Il sentiero a
        //    destra ha una pianta, casse (una rinforzata) e una rana
        for (int z = 124; z <= 134; z++) for (int x = 0; x <= 1; x++) if (!(x == 0 && (z == 129 || z == 130))) thorn(w, x, z);
        plant(w, 3, 127); crate(w, 2, 140); crate(w, 4, 140); frog(w, 3, 134);
        // 8. l'esame: il ponte stretto a zig-zag tra rovi e acqua, con pianta e rana; poi il fiume col fiore a molla
        pit(w, 148, 170, 0, 4);
        for (int z = 148; z <= 155; z++) set(w, 1, z, 0);
        for (int z = 155; z <= 163; z++) set(w, 3, z, 0);
        for (int z = 155; z <= 155; z++) set(w, 2, z, 0);
        for (int z = 163; z <= 170; z++) set(w, 2, z, 0);
        set(w, 2, 163, 0); plant(w, 1, 151); frog(w, 3, 159); thorn(w, 2, 167);
        gem(w, -1, 0.7f, 149.5f); gem(w, 0, 0.7f, 155.5f); gem(w, 1, 0.7f, 160.5f); gem(w, 0, 1.6f, 167.5f);
        padRow(w, 178, 0, 4); pit(w, 179, 187, 0, 4); flight(w, 178); frog(w, 1, 192); frog(w, 3, 195); gemLine(w, 0, 190, 198);
        // 9. seconda parte: il roveto sale. Gradoni spinosi: su ogni gradino i rovi lasciano libera una corsia diversa, in cima una
        //    rana; si scende a gradoni con una pianta sull'ultimo
        for (int x = 0; x < W; x++) {
            for (int z = 204; z <= 208; z++) set(w, x, z, 1);
            for (int z = 209; z <= 213; z++) set(w, x, z, 2);
            for (int z = 214; z <= 222; z++) set(w, x, z, 3);
            for (int z = 223; z <= 225; z++) set(w, x, z, 2);
            for (int z = 226; z <= 228; z++) set(w, x, z, 1);
        }
        for (int x = 0; x < W; x++) { if (x != 0) thorn(w, x, 206); if (x != 4) thorn(w, x, 211); if (x != 2) thorn(w, x, 216); }
        frog(w, 1, 219); plant(w, 3, 227, 1f);
        gem(w, -2, 1.7f, 206.5f); gem(w, 2, 2.7f, 211.5f); gem(w, 0, 3.7f, 216.5f); gemLine3(w, 0, 3.7f, 218, 221); gem(w, -1, 1.7f, 227.5f);
        // il sentiero che si divide e uno dei due rami finisce nei rovi: si legge in anticipo quale prendere
        for (int z = 236; z <= 252; z += 2) { thorn(w, 0, z); thorn(w, 2, z); thorn(w, 4, z); }
        for (int x = 0; x < W; x++) if (x != 1) thorn(w, x, 253);
        for (int z = 254; z <= 262; z += 2) for (int x = 0; x < W; x++) if (x != 1 && x != 2) thorn(w, x, z);
        frog(w, 3, 244); plant(w, 1, 248); gemLine(w, -1, 236, 246); gem(w, -1, 0.7f, 253.5f); gemLine(w, -0.5f, 255, 261);
        // la passerella spinosa: larga una corsia sopra l'acqua, con un rovo ogni tre righe da saltare e una rana che viene incontro
        pit(w, 268, 290, 0, 4); for (int z = 268; z <= 290; z++) set(w, 2, z, 0);
        for (int z = 271; z <= 288; z += 4) thorn(w, 2, z);
        frog(w, 2, 285); gem(w, 0, 1.6f, 271.5f); gem(w, 0, 1.6f, 275.5f); gem(w, 0, 1.6f, 279.5f); gem(w, 0, 1.6f, 283.5f);
        // il fiore a molla che atterra in un roveto: una sola tasca libera di due corsie, a destra
        padRow(w, 296, 0, 4); pit(w, 297, 305, 0, 4); flight(w, 296);
        for (int z = 306; z <= 314; z += 2) for (int x = 0; x <= 2; x++) thorn(w, x, z);
        plant(w, 4, 312); frog(w, 3, 317); gemLine(w, 1.5f, 307, 310);
        // gli stagni spinosi: tre fossi, sull'altra sponda i rovi lasciano libera una corsia sempre diversa
        pit(w, 324, 326, 0, 4); arc(w, 0, 324, 326); for (int x = 0; x < W; x++) if (x != 1) thorn(w, x, 328);
        pit(w, 333, 335, 0, 4); arc(w, -1, 333, 335); for (int x = 0; x < W; x++) if (x != 4) thorn(w, x, 337);
        pit(w, 342, 345, 0, 4); arc(w, 1, 342, 345); for (int x = 0; x < W; x++) if (x != 0) thorn(w, x, 347);
        gem(w, -1, 0.7f, 328.5f); gem(w, 2, 0.7f, 337.5f); gem(w, -2, 0.7f, 347.5f);
        // il finale: piante ai due lati del sentiero di rovi, la rana davanti al portone
        thornPath(w, 354, 364, 2); plant(w, 1, 357); plant(w, 3, 361); frog(w, 2, 368); gemLine(w, 0, 354, 365);
        w.flagZ = 374;
    }



    // ------------------------------------------------------------------ LIVELLO 12 · Labirinto (26)
    /**
     * L'idea resta quella del labirinto di siepi da ricordare, ma in crescendo: uno piccolo (sei righe) per capire che le strade
     * si biforcano e finiscono nei vicoli ciechi; una radura; uno medio con lumache e ricci nei corridoi; una seconda radura con le
     * ghiande; poi il grande, con il gettone nel vicolo cieco più profondo. All'uscita niente più prato vuoto: pochi passi al portone.
     */
    private static void labirinto(World3D w) {
        int len = 184;
        w.length = len;
        w.height = new int[len * w.W];
        w.crate = new boolean[len * w.W];
        w.gemsList.clear(); w.enemies.clear(); w.jets.clear(); w.logs.clear(); w.springs.clear(); w.thorns.clear();
        w.chase = 0; w.fireStart = Float.NaN; w.fireZones = new float[0][]; w.hiveZ = Float.NaN;
        int mid = w.W / 2;
        for (int z = 1; z <= 7; z += 2) gem(w, 0, 0.7f, z + 0.5f);
        crate(w, mid - 2, 9); crate(w, mid + 2, 9);
        // 1. il labirinto piccolo
        Levels3C.carveMaze(w, 15, 6, 3, new long[] {1048, 6}, false, false);
        // la radura: un poggio con le gemme in cima e il gufo, casse ai lati
        int r0 = 30;
        for (int x = mid - 2; x <= mid + 2; x++) { set(w, x, r0 + 3, 1); for (int z = r0 + 4; z <= r0 + 8; z++) set(w, x, z, 2); set(w, x, r0 + 9, 1); }
        for (int z = r0 + 5; z <= r0 + 7; z++) gem(w, 0, 2.7f, z + 0.5f);
        add(w, Enemy3.OWL, Levels3C.cxw(w, mid), r0 + 7f, true, r0 + 3.5f, r0 + 10.5f, 4.1f);
        for (int x = 1; x < w.W; x += 3) crate(w, x, r0 + 1);
        // 2. il labirinto medio, con i nemici nei corridoi
        Levels3C.carveMaze(w, 46, 12, 3, new long[] {162, 6}, false, true);
        // la seconda radura: ghiande che balzano di traverso, lumache ai bordi
        int q0 = 70;
        add(w, Enemy3.ACORN, 0, q0 + 3f, false, -4f, 4f, 0); add(w, Enemy3.ACORN, 0, q0 + 7f, false, -4f, 4f, 0);
        Levels3C.snailW(w, 1, q0 + 5, q0 + 2, q0 + 9); Levels3C.snailW(w, w.W - 2, q0 + 5, q0 + 2, q0 + 9);
        for (int z = q0 + 1; z <= q0 + 9; z += 2) gem(w, 0, 0.7f, z + 0.5f);
        // 3. il labirinto grande: gettone nel vicolo cieco più profondo, casse negli altri, nemici nei corridoi
        Levels3C.carveMaze(w, 84, 22, 3, Levels3C.MAZE_B, true, true);
        int e0 = 84 + 2 * 22 + 2;
        for (int z = e0 + 2; z <= e0 + 8; z += 2) gem(w, 0, 0.7f, z + 0.5f);
        add(w, Enemy3.HOG, 0, e0 + 6f, false, -4f, 4f, 0);
        w.flagZ = e0 + 13;
    }


    // ------------------------------------------------------------------ LIVELLO 35 · Sulle nuvole (12)
    /**
     * L'idea: il temporale. La nuvola nera vaga piano, si ferma, si carica (si vede) e scaglia un fulmine dritto in basso: non
     * bisogna farsi trovare sotto. Il mulinello corre veloce e non si schiaccia: si aspetta che passi. Prima uno alla volta sulla
     * nuvola larga, poi il temporale sopra un ponte stretto, il falco sul volo della nuvola a molla, il balcone, gli isolotti. Il
     * gettone sta in fondo a un'isola a sinistra del sentiero dove due mulinelli fanno la ronda avanti e indietro, sfasati.
     */
    private static void nuvole(World3D w) {
        gemLine(w, 0, 2, 6);
        // la scalinata di marmo, su e giù
        for (int x = 0; x < W; x++) { set(w, x, 13, 1); set(w, x, 14, 2); set(w, x, 15, 2); set(w, x, 16, 2); set(w, x, 17, 1); }
        gem(w, 0, 2.7f, 15.5f);
        // 1. il mulinello: corre di traverso, si passa dietro di lui
        whirl(w, 0, 22, false, -2f, 2f); gemLine(w, 0, 24, 26);
        // 2. il temporale sulla nuvola larga: le gemme a sinistra e a destra, ci si sposta quando si carica
        storm(w, 0, 33, true, 30f, 37f, 2.9f); gemLine(w, -2, 30, 33); gemLine(w, 2, 34, 37);
        // il temporale sopra un ponte largo tre
        pit(w, 42, 54, 0, 0); pit(w, 42, 54, 4, 4); storm(w, 0, 48, true, 44f, 52f, 2.9f); gemLine(w, -1, 42, 46); gemLine(w, 1, 50, 54);
        // 3. la nuvola a molla, con il falco che attraversa il volo
        padRow(w, 60, 0, 4); pit(w, 61, 69, 0, 4); flight(w, 60); crow(w, 0, 65.5f, false, -2f, 2f, 4.6f);
        crate(w, 0, 74); crate(w, 4, 74); gem(w, -2, 1.9f, 74.5f); gem(w, 2, 1.9f, 74.5f);
        // 4. il balcone: la molla porta su, in cima un temporale; si scende a gradini
        padRow(w, 79, 1, 3);
        for (int x = 0; x < W; x++) { for (int z = 85; z <= 94; z++) set(w, x, z, 4); set(w, x, 95, 3); set(w, x, 96, 2); set(w, x, 97, 1); }
        storm(w, 0, 90, true, 86f, 93f, 6.8f); gemLine3(w, -1, 4.7f, 86, 88); gemLine3(w, 1, 4.7f, 91, 93);
        // muri di marmo con varco e mulinelli
        wall(w, 103, 4); whirl(w, 0, 106, false, -2f, 2f); wall(w, 109, 0); whirl(w, 0, 112, false, -2f, 2f); wall(w, 115, 2);
        gem(w, 2, 0.7f, 103.5f); gem(w, -2, 0.7f, 109.5f); gem(w, 0, 0.7f, 115.5f);
        // 5. l'isola dei mulinelli (facoltativa): a sinistra, oltre un vuoto, un'isola lunga larga due; due mulinelli la percorrono
        //    avanti e indietro, sfasati; il gettone in fondo. Il sentiero a destra ha un temporale e il falco
        pit(w, 122, 138, 0, 1); island(w, 125, 134, 0, 1);
        whirl(w, -2f, 127, true, 125.5f, 133.5f); whirl(w, -1f, 132, true, 125.5f, 133.5f);
        storm(w, 1.5f, 128, true, 124f, 134f, 2.9f); crow(w, 1f, 136, false, 0f, 2f, 2.1f); gemLine(w, 1, 121, 125);
        // 6. gli isolotti con i temporali sopra
        pit(w, 144, 172, 0, 4); island(w, 144, 148, 1, 3); island(w, 152, 156, 2, 4); island(w, 160, 164, 0, 2); island(w, 168, 172, 1, 3);
        storm(w, 1f, 154, true, 152f, 156f, 2.9f); storm(w, -1f, 162, true, 160f, 164f, 2.9f);
        gem(w, 0, 0.7f, 146); gem(w, 1, 0.7f, 154); gem(w, -1, 0.7f, 162); gem(w, 0, 0.7f, 170);
        // 7. il finale: due muri con varco, un mulinello, un temporale davanti al portone
        wall(w, 178, 1); whirl(w, 0, 181, false, -2f, 2f); wall(w, 184, 3); storm(w, 0, 190, true, 187f, 193f, 2.9f);
        gem(w, -1, 0.7f, 178.5f); gem(w, 1, 0.7f, 184.5f); gemLine(w, 0, 187, 193);
        // 8. seconda parte, più in alto. La scalinata di nuvole: un temporale su ogni pianerottolo, il mulinello in cima
        for (int x = 0; x < W; x++) {
            for (int z = 198; z <= 203; z++) set(w, x, z, 1);
            for (int z = 204; z <= 209; z++) set(w, x, z, 2);
            for (int z = 210; z <= 220; z++) set(w, x, z, 3);
            for (int z = 221; z <= 222; z++) set(w, x, z, 2);
            for (int z = 223; z <= 224; z++) set(w, x, z, 1);
        }
        storm(w, 0, 201, true, 199f, 203f, 3.9f); storm(w, 0, 207, true, 205f, 209f, 4.9f); whirl(w, 0, 215, false, -2f, 2f);
        gemLine3(w, -2, 1.7f, 199, 202); gemLine3(w, 2, 2.7f, 205, 208); gemLine3(w, 0, 3.7f, 211, 213); gem(w, 0, 1.7f, 223.5f);
        // il ponte di una nuvola: un mulinello lo percorre avanti e indietro (lo si salta), il falco lo taglia di traverso
        pit(w, 232, 256, 0, 4); for (int z = 232; z <= 256; z++) set(w, 2, z, 0);
        whirl(w, 0, 240, true, 233.5f, 247.5f); crow(w, 0, 251, false, -2f, 2f, 2.1f);
        gemLine(w, 0, 232, 236); gemLine(w, 0, 250, 256);
        // due nuvole a molla in fila: la prima porta su un isolotto con la seconda molla, il falco attraversa il secondo volo
        padRow(w, 262, 0, 4); pit(w, 263, 271, 0, 4); flight(w, 262);
        island(w, 272, 277, 1, 3); padRow(w, 276, 1, 3); pit(w, 277, 285, 0, 4); flight(w, 276); crow(w, 0, 281.5f, false, -2f, 2f, 4.6f);
        storm(w, 0, 291, true, 288f, 294f, 2.9f); gemLine(w, -2, 288, 294);
        // gli isolotti a scacchiera: si salta di lato e in avanti, un mulinello di traverso su quelli larghi, temporali sui piccoli
        pit(w, 298, 330, 0, 4);
        island(w, 298, 301, 0, 4); island(w, 305, 308, 0, 1); island(w, 305, 308, 3, 4); island(w, 312, 316, 1, 3); island(w, 320, 323, 0, 1); island(w, 327, 330, 2, 4);
        whirl(w, 0, 300, false, -2f, 2f); storm(w, -1.5f, 307, true, 305f, 308.9f, 2.9f); whirl(w, 0, 314, false, -1f, 1f); storm(w, 1f, 328, true, 327f, 330.9f, 2.9f);
        gem(w, -1.5f, 0.7f, 306.5f); gem(w, 1.5f, 0.7f, 306.5f); gem(w, 0, 0.7f, 313.5f); gem(w, -1.5f, 0.7f, 321.5f); gem(w, 1, 0.7f, 328.5f);
        // il terrazzo dei temporali: due temporali che si inseguono su un piano largo, casse ai lati
        for (int x = 0; x < W; x++) { set(w, x, 338, 1); for (int z = 339; z <= 350; z++) set(w, x, z, 2); set(w, x, 351, 1); }
        storm(w, -1f, 342, true, 339f, 350f, 4.9f); storm(w, 1f, 347, true, 339f, 350f, 4.9f); crate(w, 0, 345); crate(w, 4, 345);
        gemLine3(w, 0, 2.7f, 339, 350);
        // 9. il finale: muri con varco e un mulinello per varco, poi il ponte stretto col temporale sopra
        wall(w, 358, 4); whirl(w, 0, 361, false, -2f, 2f); wall(w, 364, 0); whirl(w, 0, 367, false, -2f, 2f); wall(w, 370, 2);
        gem(w, 2, 0.7f, 358.5f); gem(w, -2, 0.7f, 364.5f); gem(w, 0, 0.7f, 370.5f);
        pit(w, 378, 392, 0, 1); pit(w, 378, 392, 3, 4); storm(w, 0, 385, true, 378f, 392f, 2.9f); gemLine(w, 0, 378, 392);
        gemLine(w, 0, 397, 400);
        w.flagZ = 404;
    }


    // ------------------------------------------------------------------ LIVELLO 37 · Cielo alto (24)
    /**
     * L'idea: le orbite. Il solleone gira in tondo attorno a un punto (si passa quando è dall'altra parte); la stella cadente
     * attraversa il cielo in diagonale (si legge da dove arriva). Prima uno alla volta sulla nuvola larga, poi le stelle sul ponte,
     * i solleoni sui varchi dei muri, la stella sul volo della molla, la scalinata dei solleoni-lanterna, gli isolotti, il ponte a
     * zig-zag. Il gettone sta su un pilastro a sinistra, proprio al centro dell'orbita di un solleone: si salta dentro tra un
     * passaggio e l'altro.
     */
    private static void cieloAlto(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. il solleone: gira attorno al centro del sentiero; le gemme ai lati
        sun(w, 0f, 1.8f, 18.5f, 1.3f, 2.2f); gem(w, -2, 0.7f, 18.5f); gem(w, 2, 0.7f, 18.5f); gemLine(w, 0, 14, 15); gemLine(w, 0, 22, 23);
        // 2. la stella cadente: arriva da destra in diagonale; poi due, da lati opposti
        star(w, 4, 5f, 30, -3f, -3.2f); gemLine(w, 0, 27, 29); star(w, 4, 5f, 36, -3f, -3.2f); star(w, -4, 5f, 40, 3f, -3.2f); gemLine(w, 0, 37, 39);
        // il ponte largo tre con le stelle che lo tagliano
        pit(w, 45, 57, 0, 4); for (int z = 45; z <= 57; z++) for (int x = 1; x <= 3; x++) set(w, x, z, 0);
        star(w, 4, 5f, 49, -3f, -3.2f); star(w, -4, 5f, 54, 3.2f, -3.2f); gem(w, 0, 0.7f, 47.5f); gem(w, 0, 0.7f, 51.5f); gem(w, 0, 0.7f, 56.5f);
        // 3. i muri con il varco, un solleone che orbita sopra ogni varco
        wall(w, 62, 4); sun(w, 4, 1.8f, 62, 1.0f, 2.6f); wall(w, 67, 0); sun(w, 0, 1.8f, 67, 1.0f, -2.6f); wall(w, 72, 2); sun(w, 2, 1.8f, 72, 1.0f, 2.8f);
        gem(w, 2, 0.7f, 60.5f); gem(w, -2, 0.7f, 65.5f); gem(w, 0, 0.7f, 70.5f);
        // 4. la nuvola a molla con la stella che attraversa il volo
        padRow(w, 78, 0, 4); pit(w, 79, 87, 0, 4); flight(w, 78); star(w, 4, 7f, 83, -2.4f, -2.6f);
        crate(w, 3, 96); crate(w, 4, 96); gem(w, 1, 1.9f, 96.5f); gem(w, 2, 1.9f, 96.5f); crow(w, 1f, 92, false, 0f, 2f, 2.1f);
        // 5. il pilastro del gettone (facoltativo): a sinistra, alto due, con un solleone che gli gira attorno
        set(w, 0, 100, 2); set(w, 0, 101, 2); sun(w, -2f, 3.4f, 101.0f, 1.3f, 2.4f);
        storm(w, 1f, 101, true, 98f, 105f, 2.9f); gemLine(w, 1, 98, 99);
        // 6. la scalinata alta: tre solleoni in fila come lanterne
        for (int x = 0; x < W; x++) { set(w, x, 110, 1); for (int z = 111; z <= 124; z++) set(w, x, z, 2); set(w, x, 125, 1); }
        sun(w, -1f, 3.2f, 114, 1.2f, 2.4f); sun(w, 1f, 3.2f, 118, 1.2f, -2.4f); sun(w, 0f, 3.2f, 122, 1.2f, 2.6f); gemLine3(w, 0, 2.7f, 111, 124);
        // 7. gli isolotti, con le stelle e un temporale
        pit(w, 132, 156, 0, 4); island(w, 132, 135, 1, 3); island(w, 139, 142, 2, 3); island(w, 146, 149, 1, 2); island(w, 153, 156, 0, 2);
        gem(w, 0, 0.7f, 133.5f); gem(w, 1, 0.7f, 140.5f); gem(w, -1, 0.7f, 147.5f); gem(w, -1, 0.7f, 154.5f);
        star(w, 4, 6f, 137, -2.4f, -2.4f); storm(w, 0, 144, false, -1.5f, 1.5f, 3.4f); star(w, 4, 6f, 151, -2.4f, -2.4f);
        // 8. il ponte a zig-zag con stelle, un solleone e il temporale
        pit(w, 162, 186, 0, 0); pit(w, 162, 186, 4, 4);
        for (int z = 162; z <= 186; z++) { int lane = ((z - 162) / 6) % 2 == 0 ? 1 : 3; for (int x = 1; x <= 3; x++) if (x != lane && z % 6 == 2) set(w, x, z, World3D.PIT); }
        star(w, 4, 5f, 166, -2.6f, -2.8f); star(w, -4, 5f, 174, 2.6f, -2.8f); sun(w, 2, 2.2f, 180, 1.2f, 2.4f);
        for (int z = 162; z <= 186; z += 3) gem(w, 0, 0.7f, z + 0.5f);
        // 9. il finale: muri con varco, una stella, il falco
        wall(w, 192, 2); star(w, 3, 5f, 195, -2.6f, -3f); wall(w, 198, 0); crow(w, 0, 202, false, -2f, 2f, 2.1f); wall(w, 205, 4);
        gem(w, 0, 0.7f, 192.5f); gem(w, -2, 0.7f, 198.5f); gem(w, 2, 0.7f, 205.5f); gemLine(w, 0, 208, 210);
        // 10. seconda parte, la notte: le orbite si intrecciano. Due solleoni che girano in versi opposti sullo stesso centro
        sun(w, 0f, 1.8f, 218.5f, 1.4f, 2.2f); sun(w, 0f, 1.8f, 218.5f, 1.4f, -2.2f); gem(w, -2, 0.7f, 218.5f); gem(w, 2, 0.7f, 218.5f);
        // il ponte di una corsia con i solleoni che orbitano attorno al ponte stesso: si passa quando sono dall'altra parte
        pit(w, 226, 248, 0, 4); for (int z = 226; z <= 248; z++) set(w, 2, z, 0);
        sun(w, 0f, 1.6f, 231f, 1.2f, 2.4f); sun(w, 0f, 1.6f, 238f, 1.2f, -2.6f); sun(w, 0f, 1.6f, 245f, 1.2f, 2.8f);
        gemLine(w, 0, 226, 228); gemLine(w, 0, 234, 235); gemLine(w, 0, 241, 242);
        // la pioggia di stelle: cinque stelle da lati alterni su un piano largo, a ritmo serrato, poi il falco
        for (int i = 0; i < 5; i++) star(w, i % 2 == 0 ? 4 : -4, 5f, 256 + i * 3, i % 2 == 0 ? -3f : 3f, -3.2f);
        crow(w, 0, 274, false, -2f, 2f, 2.1f); gemLine(w, 0, 254, 270);
        // la molla verso un isolotto rialzato: in volo una stella, sull'isolotto un solleone
        padRow(w, 280, 0, 4); pit(w, 281, 289, 0, 4); flight(w, 280);
        for (int x = 0; x < W; x++) for (int z = 290; z <= 297; z++) set(w, x, z, 1);
        star(w, 4, 8f, 284, -2.4f, -2.4f); sun(w, 0f, 2.6f, 294f, 1.3f, 2.4f); gem(w, -2, 1.7f, 293.5f); gem(w, 2, 1.7f, 295.5f);
        // gli isolotti in fila, sempre più piccoli, con le stelle che tagliano i salti e un temporale sull'ultimo
        pit(w, 304, 334, 0, 4); island(w, 304, 308, 1, 3); island(w, 312, 315, 1, 2); island(w, 319, 321, 2, 3); island(w, 325, 327, 1, 2); island(w, 331, 334, 1, 3);
        star(w, 4, 6f, 310, -2.4f, -2.4f); star(w, -4, 6f, 317, 2.4f, -2.4f); star(w, 4, 6f, 323, -2.4f, -2.4f); storm(w, 0, 332, true, 331f, 334.9f, 2.9f);
        gem(w, 0, 0.7f, 305.5f); gem(w, -0.5f, 0.7f, 313.5f); gem(w, 0.5f, 0.7f, 320.5f); gem(w, -0.5f, 0.7f, 326.5f); gem(w, 0, 0.7f, 332.5f);
        // la scalinata delle lanterne, in salita e senza ringhiera: larga tre, i solleoni orbitano anche sopra il vuoto
        pit(w, 340, 364, 0, 0); pit(w, 340, 364, 4, 4);
        for (int z = 340; z <= 364; z++) for (int x = 1; x <= 3; x++) set(w, x, z, z < 346 ? 0 : z < 352 ? 1 : z < 358 ? 2 : 3);
        sun(w, -1f, 2.6f, 349f, 1.4f, 2.4f); sun(w, 1f, 3.6f, 355f, 1.4f, -2.4f); sun(w, 0f, 4.6f, 361f, 1.4f, 2.6f);
        gem(w, 0, 0.7f, 343.5f); gem(w, 0, 1.7f, 346.5f); gem(w, 0, 2.7f, 352.5f); gem(w, 0, 3.7f, 358.5f);
        for (int z = 365; z <= 368; z++) for (int x = 0; x < W; x++) set(w, x, z, 3);
        for (int z = 369; z <= 370; z++) for (int x = 0; x < W; x++) set(w, x, z, 2);
        for (int z = 371; z <= 372; z++) for (int x = 0; x < W; x++) set(w, x, z, 1);
        // 11. il finale: muri con varco, un solleone su ogni varco e una stella tra l'uno e l'altro
        wall(w, 380, 1); sun(w, -1f, 1.8f, 380f, 1.0f, 2.6f); star(w, 4, 5f, 384, -2.6f, -3f); wall(w, 388, 3); sun(w, 1f, 1.8f, 388f, 1.0f, -2.6f);
        star(w, -4, 5f, 392, 2.6f, -3f); wall(w, 396, 0); sun(w, -2f, 1.8f, 396f, 1.0f, 2.8f);
        gem(w, -1, 0.7f, 378.5f); gem(w, 1, 0.7f, 386.5f); gem(w, -2, 0.7f, 394.5f); gemLine(w, 0, 401, 404);
        w.flagZ = 408;
    }


    // ------------------------------------------------------------------ LIVELLO 39 · La vetta (34)
    /** Da z in poi (fino in fondo al livello) il terreno è a quota h su tutta la larghezza. */
    private static void riseTo(World3D w, int z, int h) { for (int zz = z; zz < w.length; zz++) for (int x = 0; x < W; x++) set(w, x, zz, h); }

    /** Muro alto h sopra il piano, con un varco alla corsia gap. */
    private static void wallUp(World3D w, int z, int gap, int h) {
        int b = Math.max(0, w.height[(z - 1) * W + 2]);
        for (int x = 0; x < W; x++) set(w, x, z, x == gap ? b : b + h);
    }

    /** Gemme del volo della molla da un piano a quota base. */
    private static void flightFrom(World3D w, int z, float base) {
        float[][] g = {{2.7f, 3.9f}, {5.3f, 5.2f}, {7.9f, 5.6f}};
        for (float[] q : g) gem(w, 0, q[1] + base, z + 0.5f + q[0]);
    }

    /** Arco di gemme sopra un vuoto, partendo da un piano a quota base. */
    private static void arcFrom(World3D w, int z0, int z1, float base) {
        int n = z1 - z0 + 1;
        for (int i = 0; i < n; i++) { float u = (i + 0.5f) / n; gem(w, 0, base + 0.9f + 1.5f * 4f * u * (1f - u), z0 + i + 0.5f); }
    }

    /**
     * L'idea: il gran finale sale. Una scala di piani sempre più alti; su ogni piano torna un'idea del cielo (la stella cadente, i
     * solleoni, il mulinello, il temporale, la molla) e alla fine tutte insieme. I vuoti arrivano sempre qualche passo dopo un
     * gradino, mai subito dietro. Il gettone: una molla sola, a sinistra sul quarto piano, lancia su una cresta altissima con un
     * solleone e una stella; in fondo il gettone. Senza la molla la cresta è irraggiungibile.
     */
    private static void vetta(World3D w) {
        gemLine(w, 2, 2, 6);
        // 1. primo piano: il gradino, la stella cadente, un vuoto corto più avanti
        riseTo(w, 14, 1); gemLine3(w, 0, 1.7f, 15, 19); star(w, 4, 6f, 22, -3f, -3.2f);
        pit(w, 29, 31, 0, 4); arcFrom(w, 29, 31, 1f); gemLine3(w, 0, 1.7f, 33, 36);
        // 2. secondo piano: il solleone sopra i gradini, il mulinello, due muri con varco
        riseTo(w, 42, 2); sun(w, 0f, 3.6f, 48f, 1.4f, 2.4f); whirl(w, 0, 54, false, -2f, 2f); gemLine3(w, -2, 2.7f, 44, 56);
        wallUp(w, 60, 1, 3); sun(w, 1, 3.4f, 60, 1.0f, -2.6f); wallUp(w, 65, 3, 3); gem(w, -1, 2.7f, 60.5f); gem(w, 1, 2.7f, 65.5f);
        // la molla porta al balcone a quota 5, da cui si scende al terzo piano
        padRow(w, 71, 1, 3);
        for (int z = 77; z <= 85; z++) for (int x = 0; x < W; x++) set(w, x, z, 5);
        riseTo(w, 86, 4); riseTo(w, 87, 3);
        sun(w, 0f, 7.2f, 81f, 1.5f, 2.0f); gem(w, -1, 5.7f, 79.5f); gem(w, 1, 5.7f, 83.5f);
        // 3. terzo piano: il ponte di nuvole a zig-zag sopra il vuoto, con stelle e temporale
        pit(w, 100, 122, 0, 4);
        for (int z = 100; z <= 122; z++) for (int x = 1; x <= 3; x++) if (((z - 100) / 6) % 2 == 0 ? x != 3 : x != 1) set(w, x, z, 3);
        star(w, 4, 7f, 106, -2.6f, -2.8f); star(w, -4, 7f, 114, 2.6f, -2.8f); storm(w, 0, 119, true, 112f, 122f, 5f);
        for (int z = 100; z <= 122; z += 2) gem(w, 0, 3.7f, z + 0.5f);
        sun(w, 2, 4.8f, 130, 1.2f, 2.6f); gemLine3(w, 0, 3.7f, 126, 134);
        // la molla dal terzo piano: volo sopra il vuoto, si atterra al quarto
        padRow(w, 140, 0, 4); pit(w, 141, 149, 0, 4); flightFrom(w, 140, 3f);
        riseTo(w, 150, 4);
        // 4. quarto piano: la stella, il mulinello, casse, i muri alti con i solleoni nei varchi
        star(w, 4, 9f, 156, -2.6f, -2.8f); crate(w, 0, 160); crate(w, 4, 160); gem(w, -2, 5.9f, 160.5f); gem(w, 2, 5.9f, 160.5f); whirl(w, 0, 165, false, -2f, 2f);
        wallUp(w, 172, 2, 7); sun(w, 2, 5.8f, 172, 0.9f, 2.6f); wallUp(w, 178, 0, 7); sun(w, 0, 5.8f, 178, 0.9f, -2.6f); wallUp(w, 184, 4, 7); star(w, -4, 9f, 188, 2.6f, -2.8f);
        gem(w, 0, 4.7f, 172.5f); gem(w, -2, 4.7f, 178.5f); gem(w, 2, 4.7f, 184.5f); whirl(w, 0, 194, false, -2f, 2f); gemLine3(w, 0, 4.7f, 191, 192);
        // 5. la cresta del gettone (facoltativa): una molla sola a sinistra lancia sulla cresta a quota 8 (dal piano non ci si
        //    arriva), con un solleone e una stella; in fondo il gettone. Sul sentiero: il temporale e un vuoto di tre righe
        padRow(w, 202, 0, 0);
        for (int z = 208; z <= 222; z++) set(w, 0, z, 8);
        sun(w, -2f, 8.8f, 216f, 1.1f, 2.4f); star(w, 4, 12f, 218, -2.6f, -2.8f); gem(w, -2, 8.7f, 210.5f);
        storm(w, 1f, 206, true, 200f, 212f, 6.8f); pit(w, 214, 216, 1, 4); arcFrom(w, 214, 216, 4f); gemLine3(w, 1, 4.7f, 203, 208);
        // 6. la vetta: un ultimo vuoto e il portone
        pit(w, 230, 232, 0, 4); arcFrom(w, 230, 232, 4f); whirl(w, 0, 238, false, -2f, 2f); gemLine3(w, 0, 4.7f, 240, 244);
        // 6. seconda parte: sopra le nuvole. Quinto piano: due solleoni intrecciati sul gradino, la pioggia di stelle
        riseTo(w, 248, 5); sun(w, 0f, 6.8f, 254f, 1.4f, 2.4f); sun(w, 0f, 6.8f, 254f, 1.4f, -2.4f); gem(w, -2, 5.7f, 254.5f); gem(w, 2, 5.7f, 254.5f);
        for (int i = 0; i < 4; i++) star(w, i % 2 == 0 ? 4 : -4, 10f, 262 + i * 3, i % 2 == 0 ? -3f : 3f, -3.2f);
        gemLine3(w, 0, 5.7f, 260, 272);
        // il ponte stretto con il mulinello che lo percorre e il temporale sopra
        pit(w, 280, 300, 0, 4); for (int z = 280; z <= 300; z++) set(w, 2, z, 5);
        whirl(w, 0, 288, true, 281.5f, 293.5f); storm(w, 0, 297, true, 294f, 300f, 7.9f);
        gemLine3(w, 0, 5.7f, 280, 283); gemLine3(w, 0, 5.7f, 294, 300);
        // sesto piano: la molla dal ponte porta più in alto, sopra gli isolotti con le stelle
        riseTo(w, 301, 5); padRow(w, 306, 0, 4); pit(w, 307, 315, 0, 4); flightFrom(w, 306, 5f);
        riseTo(w, 316, 6); star(w, 4, 11f, 320, -2.6f, -2.8f); whirl(w, 0, 324, false, -2f, 2f); gemLine3(w, 0, 6.7f, 318, 322);
        pit(w, 330, 352, 0, 4); island(w, 330, 333, 1, 3); island(w, 337, 340, 0, 2); island(w, 344, 347, 2, 4); island(w, 350, 352, 1, 3);
        for (int z = 330; z <= 352; z++) for (int x = 0; x < W; x++) if (w.height[z * W + x] == 0) set(w, x, z, 6);
        star(w, -4, 11f, 335, 2.4f, -2.4f); sun(w, -1.5f, 7.8f, 338.5f, 1.0f, 2.6f); star(w, 4, 11f, 342, -2.4f, -2.4f); sun(w, 1.5f, 7.8f, 345.5f, 1.0f, -2.6f);
        gem(w, 0, 6.7f, 331.5f); gem(w, -1.5f, 6.7f, 338.5f); gem(w, 1.5f, 6.7f, 345.5f); gem(w, 0, 6.7f, 351.5f);
        // settimo piano: l'ultimo gradino, i muri alti con un solleone per varco e il mulinello tra l'uno e l'altro
        riseTo(w, 358, 7); wallUp(w, 366, 1, 4); sun(w, -1f, 8.8f, 366f, 0.9f, 2.6f); whirl(w, 0, 369, false, -2f, 2f);
        wallUp(w, 372, 3, 4); sun(w, 1f, 8.8f, 372f, 0.9f, -2.6f); storm(w, 0, 377, true, 374f, 381f, 9.9f); wallUp(w, 384, 0, 4);
        gem(w, -1, 7.7f, 366.5f); gem(w, 1, 7.7f, 372.5f); gem(w, -2, 7.7f, 384.5f);
        // 7. la vetta: l'ultimo vuoto col doppio salto, la stella e il portone
        pit(w, 392, 395, 0, 4); arcFrom(w, 392, 395, 7f); star(w, 4, 12f, 400, -2.6f, -2.8f); gemLine3(w, 0, 7.7f, 402, 410);
        w.flagZ = 414;
    }


    // ------------------------------------------------------------------ LIVELLO 42 · Isola: le casse (35)
    /**
     * Il forte di casse al posto di quello vecchio: al centro la cassa rinforzata col gettone, tutt'attorno casse instabili (basta
     * sfiorarle per farle scoppiare), davanti una TNT. Il gioco: salire sulla TNT, scappare, lasciare che l'esplosione liberi
     * (o apra) il forte, poi tornare e girare la cassa. Il sentiero passa ai lati, il forte è facoltativo.
     */
    private static void forte(World3D w) {
        for (int z = 141; z <= 145; z++) for (int x = 0; x < W; x++) { int k = z * w.W + x; w.crate[k] = false; w.crateKind[k] = 0; }
        for (int z = 142; z <= 144; z++) for (int x = 1; x <= 3; x++) {
            int k = z * w.W + x;
            w.crate[k] = true;
            w.crateKind[k] = (x == 2 && z == 143) ? World3D.C_STEEL : World3D.C_NITRO;
        }
        int t = 140 * w.W + 2; w.crate[t] = true; w.crateKind[t] = World3D.C_TNT;
        w.gemsList.removeIf(g -> g[2] > 139.5f && g[2] < 145.5f && Math.abs(g[0]) < 1.6f);
    }


    /** Livello 43: dopo che il masso si è incagliato, la piazza del tempio non è più vuota: due totem prima del portone. */
    private static void tempioFine(World3D w) {
        for (int[] t : new int[][] {{1, 232}, {3, 238}}) {         // due totem sui lati della piazza (le casse resterebbero sospese: piazza a quota 3)
            Enemy3 e = add(w, Enemy3.SNOWMAN, t[0] - 2f, t[1] + 0.5f, false, t[0] - 2f, t[0] - 2f, 3f);
            e.skin = Enemy3.SKIN_TIKI;
        }
    }

    // ------------------------------------------------------------------ Isola tropicale: la seconda parte (35-39)
    /** Allunga il livello a len righe: le righe nuove sono a quota h, gli strati per casella (casse, sabbie, nastri...) seguono. */
    static void extend(World3D w, int len, int h) {
        int old = w.length, n = len * W;
        int[] hh = java.util.Arrays.copyOf(w.height, n);
        for (int k = old * W; k < n; k++) hh[k] = h;
        w.height = hh;
        w.crate = java.util.Arrays.copyOf(w.crate, n);
        if (w.crateKind != null) w.crateKind = java.util.Arrays.copyOf(w.crateKind, n);
        if (w.quick != null) w.quick = java.util.Arrays.copyOf(w.quick, n);
        if (w.belt != null) w.belt = java.util.Arrays.copyOf(w.belt, n);
        if (w.breakH != null) w.breakH = java.util.Arrays.copyOf(w.breakH, n);
        if (w.breakFloor != null) w.breakFloor = java.util.Arrays.copyOf(w.breakFloor, n);
        if (w.rampCell != null) w.rampCell = java.util.Arrays.copyOf(w.rampCell, n);
        w.length = len;
    }

    /**
     * L'isola finiva dove gli altri temi cominciano a fare sul serio: ogni livello ha una seconda parte, più lunga e più dura,
     * che rimescola le meccaniche dell'isola (casse, masso e pestelli, zattere, sabbie e vento, nastri e laser).
     */
    private static void isola2(World3D w, int id) {
        switch (id) {
            case 35: casse2(w); break;
            case 36: tempio2(w); break;
            case 37: fiume2(w); break;
            case 38: dune2(w); break;
            case 39: fabbrica2(w); break;
            default: break;
        }
    }

    private static void k(World3D w, int x, int z, byte kind) { Levels3J.kc(w, x, z, kind); }

    /** 42 · Le casse: la seconda parte. */
    private static void casse2(World3D w) {
        extend(w, 412, 0);
        Levels3J.crab(w, 232);
        // instabili ravvicinate: due file a tre righe, i varchi agli estremi opposti, un granchio subito dopo
        Levels3J.nitroRow(w, 238, 0); Levels3J.nitroRow(w, 241, 4); Levels3J.crab(w, 245); gem(w, -2, 0.7f, 238.5f); gem(w, 2, 0.7f, 241.5f);
        // il fiume delle tre molle: tre casse a molla in fila sulle isolette, un piranha tra l'una e l'altra
        pit(w, 252, 274, 0, 4);
        for (int z : new int[] {254, 261, 268}) { island(w, z, z + 1, 2, 2); k(w, 2, z + 1, World3D.C_BOUNCE); }
        Levels3J.fish(w, 2, 258, 2.4f, 3.4f); Levels3J.fish(w, 2, 265, 2.4f, 3.4f, 1.2f); Levels3J.fish(w, 2, 272, 2.4f, 3.4f, 0.6f);
        gem(w, 0, 3.6f, 258.5f); gem(w, 0, 3.6f, 265.5f); gem(w, 0, 3.6f, 272.5f);
        // la terrazza dei granchi: ci si sale solo con la cassa a molla, sopra due granchi; si scende a gradini
        k(w, 2, 282, World3D.C_BOUNCE);
        for (int x = 0; x < W; x++) { for (int z = 285; z <= 296; z++) set(w, x, z, 3); set(w, x, 297, 2); set(w, x, 298, 1); }
        Levels3J.crab(w, 288); Levels3J.crab(w, 293); gemLine3(w, 0, 3.7f, 286, 295);
        // il ponte delle TNT, più lungo: una corsia sul fiume, quattro TNT e i piranha che saltano ai lati
        pit(w, 306, 326, 0, 1); pit(w, 306, 326, 3, 4);
        for (int z = 309; z <= 321; z += 4) k(w, 2, z, World3D.C_TNT);
        Levels3J.fish(w, 1, 312, 2.2f, 3.4f); Levels3J.fish(w, 3, 318, 2.2f, 3.4f, 1.1f); Levels3J.fish(w, 1, 324, 2.2f, 3.4f, 0.5f);
        gemLine(w, 0, 306, 308); gemLine(w, 0, 323, 326);
        // il campo minato: instabili a ogni seconda riga, il varco che si sposta di una o due corsie ogni volta
        int[] gaps = {1, 3, 4, 2, 0, 1, 3};
        for (int i = 0; i < gaps.length; i++) { Levels3J.nitroRow(w, 334 + i * 2, gaps[i]); gem(w, gaps[i] - 2, 0.7f, 334.5f + i * 2); }
        Levels3J.crab(w, 350);
        // l'esame: il muro alto con la molla, i granchi, l'ultimo fosso coi piranha e il forte di legno con la TNT
        k(w, 2, 356, World3D.C_BOUNCE); for (int x = 0; x < W; x++) { set(w, x, 359, 3); set(w, x, 360, 3); } gem(w, 0, 4.6f, 359.5f);
        Levels3J.crab(w, 364); Levels3J.crab(w, 368);
        pit(w, 374, 377, 0, 4); arc(w, 0, 374, 377); Levels3J.fish(w, 1, 375, 2.2f, 3.4f); Levels3J.fish(w, 3, 376, 2.2f, 3.4f, 1.1f);
        for (int z = 384; z <= 386; z++) for (int x = 1; x <= 3; x++) k(w, x, z, x == 2 && z == 385 ? World3D.C_TNT : World3D.C_WOOD);
        Levels3J.crab(w, 391); gemLine(w, -2, 382, 388); gemLine(w, 0, 396, 402);
        w.flagZ = 406;
    }

    /** 43 · Il tempio: dopo il masso, l'interno del tempio (senza inseguimento, ma con i pestelli che fanno sul serio). */
    private static void tempio2(World3D w) {
        extend(w, 424, 3);
        int b = 3;
        tiki2(w, 2, 246, b);
        // il corridoio dei pestelli veloci: colonne ai lati, un pestello ogni tre righe al centro, sfasati
        for (int z = 252; z <= 270; z++) for (int x = 0; x < W; x++) if (x != 2) set(w, x, z, b + 3);
        for (int z = 254; z <= 268; z += 3) Levels3J.crusher(w, 2, z, 1.8f, (z - 254) * 0.3f);
        gemLine3(w, 0, b + 0.7f, 252, 270);
        // le buche del tempio: tre fossi, un totem su ogni sponda d'arrivo
        pit(w, 276, 278, 0, 4); arcFrom(w, 276, 278, b); tiki2(w, 1, 281, b);
        pit(w, 286, 288, 0, 4); arcFrom(w, 286, 288, b); tiki2(w, 3, 291, b);
        pit(w, 296, 299, 0, 4); arcFrom(w, 296, 299, b); tiki2(w, 2, 304, b);
        // il ponte sul vuoto: una corsia, i pestelli sopra il ponte e un totem in fondo che spara lungo il ponte
        pit(w, 310, 332, 0, 1); pit(w, 310, 332, 3, 4);
        Levels3J.crusher(w, 2, 315, 2.0f, 0f); Levels3J.crusher(w, 2, 321, 2.0f, 0.9f); Levels3J.crusher(w, 2, 327, 2.0f, 1.6f);
        gemLine3(w, 0, b + 0.7f, 310, 313); gemLine3(w, 0, b + 0.7f, 317, 319); gemLine3(w, 0, b + 0.7f, 323, 325);
        // le file di pestelli: due righe da tre, uno sempre alzato; tra l'una e l'altra un totem
        for (int z : new int[] {340, 348}) { set(w, 0, z, b + 3); set(w, 4, z, b + 3); for (int x = 1; x <= 3; x++) Levels3J.crusher(w, x, z, 2.0f, (x - 1) * 0.7f + (z == 348 ? 0.35f : 0f)); }
        tiki2(w, 0, 344, b); gemLine3(w, 0, b + 0.7f, 337, 339); gemLine3(w, 0, b + 0.7f, 350, 352);
        // la scalinata dei totem: si sale di due, un totem per gradino, si scende
        for (int x = 0; x < W; x++) {
            for (int z = 358; z <= 362; z++) set(w, x, z, b + 1);
            for (int z = 363; z <= 372; z++) set(w, x, z, b + 2);
            set(w, x, 373, b + 1); set(w, x, 374, b + 1);
        }
        tiki2(w, 4, 360, b + 1); tiki2(w, 0, 366, b + 2); tiki2(w, 4, 371, b + 2);
        gem(w, 0, b + 1.7f, 359.5f); gemLine3(w, -1, b + 2.7f, 364, 369); gem(w, 0, b + 1.7f, 373.5f);
        // l'uscita: muri del tempio col varco che cambia lato, un pestello in ogni varco, l'ultima buca
        for (int[] q : new int[][] {{382, 1}, {388, 3}, {394, 0}}) { for (int x = 0; x < W; x++) if (x != q[1]) set(w, x, q[0], b + 3); Levels3J.crusher(w, q[1], q[0], 1.9f, q[0] * 0.2f); gem(w, q[1] - 2, b + 0.7f, q[0] - 1.5f); }
        pit(w, 402, 405, 0, 4); arcFrom(w, 402, 405, b); gemLine3(w, 0, b + 0.7f, 410, 414);
        w.flagZ = 418;
    }

    private static void tiki2(World3D w, int col, int z, float y) {
        Enemy3 e = add(w, Enemy3.SNOWMAN, col - 2f, z + 0.5f, false, col - 2f, col - 2f, y);
        e.skin = Enemy3.SKIN_TIKI;
    }

    /** 44 · Il fiume: la seconda parte, a valle. */
    private static void fiume2(World3D w) {
        extend(w, 432, 0);
        Levels3J.tiki(w, 4, 230); Levels3J.crab(w, 236);
        // l'isola dei granchi: un'isola larga in mezzo al fiume, ci si arriva e se ne esce sulle zattere
        pit(w, 242, 280, 0, 4);
        for (int z = 242; z <= 247; z++) Levels3J.raft(w, 2, z);
        island(w, 248, 262, 0, 4); Levels3J.crab(w, 252); Levels3J.crab(w, 258);
        for (int z = 263; z <= 280; z++) Levels3J.raft(w, z < 272 ? 1 : 3, z);
        Levels3J.fish(w, 3, 266, 2.2f, 3.4f); Levels3J.fish(w, 1, 276, 2.2f, 3.4f, 1.1f);
        gemLine(w, 0, 242, 247); gemLine(w, 0, 249, 261); gemLine(w, -1, 263, 271); gemLine(w, 1, 272, 280);
        // i totem sulle sponde: si passa tra i loro colpi, poi le instabili
        Levels3J.tiki(w, 0, 286); Levels3J.tiki(w, 4, 290); Levels3J.nitroRow(w, 294, 3); Levels3J.nitroRow(w, 297, 1);
        gem(w, 1, 0.7f, 294.5f); gem(w, -1, 0.7f, 297.5f);
        // la cascata di zattere a zig-zag; piranha negli angoli
        pit(w, 304, 330, 0, 4);
        int[] zz = {0, 1, 2, 3, 2, 1, 0};                              // due corsie di zattere che scivolano di lato ogni quattro righe
        for (int z = 304; z <= 330; z++) { int i = Math.min(zz.length - 1, (z - 304) / 4); Levels3J.raft(w, zz[i], z); Levels3J.raft(w, zz[i] + 1, z); }
        Levels3J.fish(w, 4, 310, 2.0f, 3.2f); Levels3J.fish(w, 0, 322, 2.0f, 3.2f, 1.0f); Levels3J.fish(w, 4, 328, 2.0f, 3.2f, 0.5f);
        for (int z = 304; z <= 330; z += 2) gem(w, zz[Math.min(zz.length - 1, (z - 304) / 4)] - 1.5f, 0.9f, z + 0.5f);
        Levels3J.crab(w, 336);
        // le molle sulle isolette e una TNT a galla prima di ciascuna
        pit(w, 342, 364, 0, 4);
        island(w, 344, 346, 2, 2); k(w, 2, 344, World3D.C_TNT); k(w, 2, 346, World3D.C_BOUNCE);
        island(w, 352, 354, 2, 2); k(w, 2, 352, World3D.C_TNT); k(w, 2, 354, World3D.C_BOUNCE);
        for (int z = 360; z <= 364; z++) Levels3J.raft(w, 2, z);
        Levels3J.fish(w, 1, 350, 2.4f, 3.4f); Levels3J.fish(w, 3, 358, 2.4f, 3.4f, 1.2f);
        gem(w, 0, 3.6f, 349.5f); gem(w, 0, 3.6f, 357.5f); gemLine(w, 0, 360, 364);
        // la rapida finale: tre file di zattere, le due laterali piene, quella centrale a tratti, piranha e granchi sulle sponde
        pit(w, 372, 404, 0, 4);
        for (int z = 372; z <= 404; z++) { Levels3J.raft(w, 1, z); Levels3J.raft(w, 3, z); if ((z / 6) % 2 == 0) Levels3J.raft(w, 2, z); }
        for (int z = 376; z <= 400; z += 6) Levels3J.fish(w, (z / 6) % 2 == 0 ? 0 : 4, z, 2.0f, 3.2f, (z % 4) * 0.4f);
        gemLine(w, -1, 372, 404);
        Levels3J.tiki(w, 1, 410); Levels3J.crab(w, 414); gemLine(w, 0, 418, 424);
        w.flagZ = 426;
    }

    /** 45 · Le dune: la seconda parte, nel deserto profondo. */
    private static void dune2(World3D w) {
        extend(w, 440, 0);
        // le sabbie a scacchiera: si salta da un'isola di sodo all'altra, uno scorpione sul sodo largo
        Levels3W.quick(w, 234, 252, 0, 4);
        for (int z = 234; z <= 252; z++) for (int x = 0; x < W; x++) if (((z - 234) / 3 + x) % 2 == 0) w.quick[z * W + x] = false;
        for (int z = 243; z <= 245; z++) for (int x = 0; x < W; x++) w.quick[z * W + x] = false;
        Levels3W.scorpion(w, 244); gemLine(w, 0, 234, 236); gemLine(w, -1, 240, 242); gemLine(w, 1, 247, 249);
        // il canyon a raffiche alterne, più lungo, con un avvoltoio che lo percorre e un cactus in mezzo
        pit(w, 258, 286, 0, 0); pit(w, 258, 286, 4, 4);
        Levels3W.wind(w, 256, 272, 2.6f, 0f, 1f); Levels3W.wind(w, 272, 288, 2.6f, 1.3f, -1f);
        thorn(w, 2, 266); thorn(w, 2, 279); Levels3W.vultureZ(w, 272, 3.2f);
        gemLine(w, -1, 258, 264); gemLine(w, 1, 268, 277); gemLine(w, -1, 281, 286);
        // la mesa alta: la cassa a molla porta su, in cima due scorpioni; tutt'attorno sabbie mobili
        Levels3W.crateK(w, 2, 294, World3D.C_BOUNCE); Levels3W.quick(w, 295, 297, 0, 4);
        for (int z = 298; z <= 312; z++) for (int x = 0; x < W; x++) set(w, x, z, 3);
        for (int x = 0; x < W; x++) { set(w, x, 313, 2); set(w, x, 314, 1); }
        Levels3W.scorpion(w, 302); Levels3W.scorpion(w, 309); gemLine3(w, 0, 3.7f, 299, 311);
        // le dune a onde: gradini su e giù con le sabbie negli avvallamenti e gli scorpioni sulle creste
        int[] wave = {0, 1, 2, 1, 0, 0, 1, 2, 2, 1, 0, 0};
        for (int i = 0; i < wave.length; i++) for (int z = 322 + i * 2; z <= 323 + i * 2; z++) for (int x = 0; x < W; x++) set(w, x, z, wave[i]);
        Levels3W.quick(w, 330, 331, 0, 4); Levels3W.quick(w, 342, 343, 0, 4); Levels3W.scorpion(w, 326); Levels3W.scorpion(w, 338);
        // il labirinto di cactus nelle sabbie: un solo sentiero di sodo, a zig-zag, con un avvoltoio sopra
        Levels3W.quick(w, 352, 372, 0, 4);
        int[] lane = {0, 0, 1, 2, 2, 3, 4, 4, 3, 2, 2, 1, 1, 2, 3, 3, 4, 4, 3, 2, 2};
        for (int z = 352; z <= 372; z++) w.quick[z * W + lane[z - 352]] = false;
        thorn(w, 4, 354); thorn(w, 0, 360); thorn(w, 0, 366); thorn(w, 0, 371); Levels3W.vulture(w, 362, 3f);
        for (int z = 352; z <= 372; z += 2) gem(w, lane[z - 352] - 2, 0.7f, z + 0.5f);
        // l'esame: il vento sul ponte stretto, poi il fosso corto con gli avvoltoi, gli scorpioni prima del portone
        pit(w, 380, 400, 0, 1); pit(w, 380, 400, 3, 4); Levels3W.wind(w, 378, 402, 2.4f, 0.4f, 1f); gemLine(w, 0, 380, 400);
        pit(w, 408, 411, 0, 4); arc(w, 0, 408, 411); Levels3W.vulture(w, 409, 3f);
        Levels3W.scorpion(w, 418); Levels3W.scorpion(w, 424); gemLine(w, 0, 427, 432);
        w.flagZ = 434;
    }

    /** 46 · La fabbrica: la seconda parte, la catena di montaggio. */
    private static void fabbrica2(World3D w) {
        extend(w, 452, 0);
        Levels3W.drone(w, 234);
        // il nastro contro con i laser a varco: si corre controcorrente scegliendo la corsia libera
        Levels3W.belt(w, 242, 262, 0, 4, 4);
        Levels3W.laser(w, 246, 2.0f, 0f, 0); Levels3W.laser(w, 251, 2.0f, 0.6f, 4); Levels3W.laser(w, 256, 2.0f, 1.2f, 2); Levels3W.laser(w, 261, 2.0f, 0.3f, 1);
        gem(w, -2, 0.7f, 246.5f); gem(w, 2, 0.7f, 251.5f); gem(w, 0, 0.7f, 256.5f); gem(w, -1, 0.7f, 261.5f); Levels3W.robot(w, 266);
        // le presse in fila sul nastro veloce: tre righe di presse, il nastro porta sotto, il tempo lo decide il nastro
        Levels3W.belt(w, 272, 294, 0, 4, 3);
        for (int z : new int[] {277, 283, 289}) { set(w, 0, z, 3); set(w, 4, z, 3); for (int x = 1; x <= 3; x++) Levels3J.crusher(w, x, z, 2.0f, (x - 1) * 0.66f + z * 0.1f); }
        gemLine(w, 0, 272, 275); gemLine(w, 0, 279, 281); gemLine(w, 0, 285, 287); Levels3W.drone(w, 292);
        // la passerella sopra il vuoto: nastro di traverso verso il vuoto, un robot di ronda e un laser da saltare
        pit(w, 300, 322, 4, 4); pit(w, 300, 322, 0, 0); Levels3W.belt(w, 300, 322, 1, 3, 1);
        Levels3W.laser(w, 306, 2.2f, 0f, -1); Levels3W.laser(w, 316, 2.2f, 1.1f, -1);
        Enemy3 r = add(w, Enemy3.BEETLE, 0, 311.5f, true, 309f, 314f, 0); r.skin = Enemy3.SKIN_ROBOT;
        gemLine(w, -1, 300, 322);
        // la piattaforma alta: cassa a molla, sopra le presse a scacchiera e un drone
        Levels3W.crateK(w, 2, 328, World3D.C_BOUNCE);
        for (int z = 331; z <= 346; z++) for (int x = 0; x < W; x++) set(w, x, z, 3);
        for (int x = 0; x < W; x++) { set(w, x, 347, 2); set(w, x, 348, 1); }
        for (int i = 0; i < 4; i++) { int a = (i * 2) % 5; Levels3J.crusher(w, a, 333 + i * 3, 1.9f, i * 0.5f); Levels3J.crusher(w, (a + 2) % 5, 333 + i * 3, 1.9f, i * 0.5f + 0.95f); }
        Levels3W.drone(w, 340); gemLine3(w, 0, 3.7f, 332, 345);
        // i nastri incrociati sopra il vuoto, con i laser
        pit(w, 356, 380, 0, 0); pit(w, 356, 380, 4, 4);
        for (int z = 356; z <= 380; z++) for (int x = 1; x <= 3; x++) w.belt[z * W + x] = (byte) (((z - 356) / 4) % 2 == 0 ? 1 : 2);
        Levels3W.laser(w, 362, 2.0f, 0f, -1); Levels3W.laser(w, 370, 2.0f, 1.0f, -1); Levels3W.laser(w, 378, 2.0f, 0.5f, -1);
        gemLine(w, 0, 356, 380);
        // l'esame: presse, robot, il fosso col drone, i laser a varco prima del portone
        Levels3W.robot(w, 386); Levels3W.robot(w, 390);
        for (int x = 0; x < W; x++) if (x != 2) set(w, x, 396, 3); Levels3J.crusher(w, 2, 396, 1.7f, 0f);
        pit(w, 404, 407, 0, 4); arc(w, 0, 404, 407); Levels3W.drone(w, 410);
        Levels3W.laser(w, 418, 1.8f, 0f, 3); Levels3W.laser(w, 423, 1.8f, 0.6f, 1); Levels3W.laser(w, 428, 1.8f, 1.2f, 4);
        gem(w, 1, 0.7f, 418.5f); gem(w, -1, 0.7f, 423.5f); gem(w, 2, 0.7f, 428.5f); Levels3W.robot(w, 437); gemLine(w, 0, 434, 442);
        w.flagZ = 446;
    }

    // ------------------------------------------------------------------ LIVELLO 4 · Radure (14)
    private static void radure(World3D w) {
        // avvio: prato, gemme al centro, due casse
        gemLine(w, 0, 0, 5); crate(w, 1, 9); crate(w, 3, 9);
        // 1. la lumaca: arriva incontro al centro, con una gemma sopra il suo percorso (saltandoci sopra la si schiaccia)
        gemLine(w, 0, 10, 11); snail(w, 2, 16, 13, 18); gem(w, 0, 1.6f, 15.5f);
        // primo fosso corto
        pit(w, 21, 23, 0, 4); arc(w, 0, 21, 23); gemLine(w, 0, 25, 26);
        // 2. il cinghiale: corre di traverso, le gemme ad arco sopra la sua corsa dicono di saltarlo
        hog(w, 0, 33, false, -2f, 2f); gem(w, -1, 1.9f, 33.5f); gem(w, 0, 2.3f, 33.5f); gem(w, 1, 1.9f, 33.5f);
        // muretto con il varco al centro: la gemma nel varco
        stones(w, 40, new int[] {1, 1, 0, 1, 1}); gem(w, 0, 0.7f, 40.5f); gemLine(w, 0, 43, 44);
        // 3. il corvo: vola di traverso sopra un fossetto, proprio dove si salta (lo si prende con la giravolta)
        pit(w, 50, 51, 0, 4); crow(w, 0, 50.5f, false, -2f, 2f, 2.2f); gem(w, 0, 1.4f, 48.5f); gem(w, 0, 1.4f, 53.5f);
        // casse: una semplice e una rinforzata
        crate(w, 0, 57); crate(w, 4, 57); gem(w, -2, 1.9f, 57.5f); gem(w, 2, 1.9f, 57.5f);
        gemLine(w, 0, 61, 63); crate(w, 1, 65); crate(w, 3, 65);
        // 4. le terrazze sospese (Passages3D, righe 70-103), poi la collina: si sale a gradoni, in cima il corvo, e si scende a gradoni
        //    (nessun burrone dietro la cresta: dal basso non si vedrebbe)
        for (int x = 0; x < W; x++) {
            set(w, x, 108, 1); set(w, x, 109, 1); set(w, x, 110, 2); set(w, x, 111, 2); set(w, x, 112, 3); set(w, x, 113, 3);
            for (int z = 114; z <= 121; z++) set(w, x, z, 4);
            set(w, x, 122, 3); set(w, x, 123, 3);
        }
        for (int x = 2; x < W; x++) { set(w, x, 124, 2); set(w, x, 125, 2); set(w, x, 126, 1); set(w, x, 127, 1); }
        gem(w, 0, 1.7f, 108.5f); gem(w, 0, 2.7f, 110.5f); gem(w, 0, 3.7f, 112.5f);
        crow(w, 0, 117.5f, false, -2f, 2f, 5.7f); gemLine3(w, -2, 4.7f, 115, 116); gemLine3(w, 2, 4.7f, 119, 120);
        gem(w, 1, 2.7f, 124.5f); gem(w, 1, 1.7f, 126.5f);
        // la sfida del gettone, facoltativa: finita la discesa, a sinistra del prato un vuoto con quattro pilastri sempre più alti,
        // sfalsati tra le due corsie; il vuoto comincia in piano (si vede bene, non dietro una cresta). Dal prato si arriva solo al
        // primo e al secondo; il terzo è largo una riga sola, sul quarto c'è il gettone
        for (int x = 0; x < 2; x++) { set(w, x, 124, 2); set(w, x, 125, 2); set(w, x, 126, 1); set(w, x, 127, 1); }
        pit(w, 130, 145, 0, 1);
        for (int z = 132; z <= 133; z++) set(w, 0, z, 2);
        for (int z = 136; z <= 137; z++) set(w, 1, z, 4);
        set(w, 0, 140, 5);
        for (int z = 143; z <= 144; z++) set(w, 1, z, 6);
        gem(w, -2, 2.7f, 132.5f); gem(w, -1, 4.7f, 136.5f); gem(w, -2, 5.7f, 140.5f);
        // 5. tre muretti, ognuno con qualcosa in più: il primo da solo, il secondo con una lumaca nel varco, il terzo pieno con il cinghiale dietro
        stones(w, 146, new int[] {1, 1, 1, 1, 0}); gem(w, 2, 0.7f, 146.5f);
        stones(w, 154, new int[] {0, 1, 1, 1, 1}); snail(w, 0, 157, 154, 160); gem(w, -2, 0.7f, 154.5f);
        stones(w, 162, new int[] {1, 1, 1, 1, 1}); gem(w, 0, 1.8f, 162.5f); hog(w, 0, 165, false, -2f, 2f);
        // un solo sentiero a zig-zag sopra il vuoto: prima a sinistra, poi a destra, con un corvo che lo percorre
        pit(w, 171, 177, 2, 4); pit(w, 180, 186, 0, 2);
        gemLine(w, -2, 172, 176); gemLine(w, 2, 181, 185); crow(w, 2, 183, true, 180f, 186f, 2.2f);
        // 6. le ghiande: cadono tra le casse (la giravolta le rimanda indietro)
        crate(w, 0, 194); crate(w, 2, 194); crate(w, 4, 194);
        acorn(w, -1f, 199); acorn(w, 1f, 204); gemLine(w, 0, 197, 206);
        // 7. il finale: fossi sempre più lunghi (2, 3, 4: l'ultimo vuole il doppio salto), poi il ponticello con una lumaca incontro
        pit(w, 212, 213, 0, 4); arc(w, 0, 212, 213);
        pit(w, 217, 219, 0, 4); arc(w, 0, 217, 219);
        pit(w, 223, 226, 0, 4); arc(w, 0, 223, 226);
        pit(w, 231, 238, 0, 1); pit(w, 231, 238, 3, 4); snail(w, 2, 236, 231, 238); gemLine(w, 0, 231, 233);
        gemLine(w, 0, 241, 244);
        w.flagZ = 246;
    }

}
