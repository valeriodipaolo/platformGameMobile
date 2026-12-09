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
     * 14 (6): meglio il nuovo, allungato; 16 (18): prima metà nuova, seconda metà e gettone del vecchio; 18 (28): il nuovo, allungato.
     */
    public static boolean decided(int id) {
        return id == 4 || id == 6 || id == 16 || id == 18 || id == 26 || id == 28;
    }

    /** Zone di sfida facoltativa (righe da-a), dove CheckDesign accetta vuoti tra pilastri e simili. */
    public static int[][] challengeZones(int id) {
        switch (id) {
            case 2: return new int[][] {{91, 130}};              // il bivio: terrazze e grotta
            case 4: return new int[][] {{118, 152}};             // la cresta alta del gettone
            case 12: return new int[][] {{122, 138}};            // l'isola dei mulinelli
            case 14: return new int[][] {{70, 103}, {128, 146}}; // terrazze sospese e pilastri del gettone
            case 6: return new int[][] {{136, 146}};             // il lastrone del gettone
            case 8: return new int[][] {{84, 100}};              // la torre del gettone nella radura
            case 10: return new int[][] {{164, 176}};            // lo sperone del gettone nella fuga
            case 16: return new int[][] {{0, 999}};              // tracciato vecchio: regole vecchie
            case 18: return new int[][] {{112, 150}, {150, 320}};  // la galleria; la seconda metà è quella vecchia
            case 20: return new int[][] {{100, 110}};
            case 22: return new int[][] {{108, 126}};            // la serra del gettone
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
            case 4: base(w, 200); burroni(w); break;
            case 6: base(w, 274); lagoGelato(w); break;
            case 8: base(w, 196); boscoInFiamme(w); break;
            case 10: base(w, 252); api(w); break;
            case 12: base(w, 204); nuvole(w); break;
            case 14: base(w, 254); radure(w); break;
            // il 10: il tracciato vecchio è migliore del nuovo (parere di Valerio); cambia solo il gettone, nascosto
            case 16: Levels3B.build(w, 16); LevelFix.apply(w); break;
            case 18: base(w, 318); ghiaccio(w); break;
            case 20: base(w, 224); rogo(w); break;
            case 22: base(w, 196); giardino(w); break;
            case 24: base(w, 220); cieloAlto(w); break;
            case 26: labirinto(w); break;
            case 28: base(w, 304); arcipelago(w); break;
            case 30: base(w, 212); rovi(w); break;
            case 32: base(w, 240); fugaDalRogo(w); break;
            case 34: base(w, 256); vetta(w); break;
            // l'isola, le dune, la fabbrica: il tracciato vecchio regge (un'idea per livello, in quattro tempi); cambia il gettone,
            // che torna nel punto di sfida pensato per lui invece di cadere da un nemico, e il forte di casse del 35
            case 35: case 36: case 37: Levels3J.build(w, id); LevelFix.apply(w); if (id == 35) forte(w); if (id == 36) tempioFine(w); break;
            case 38: case 39: Levels3W.build(w, id); LevelFix.apply(w); break;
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
                steel(w, 3, 120);
                w.coin = new float[] {-2f, 2.9f, 171.5f};        // sullo sperone a sinistra, durante la fuga: costa un secondo di vantaggio
                break;
            case 12:
                steel(w, 4, 74);
                w.coin = new float[] {-2f, 0.8f, 133.5f};        // in fondo all'isola dei mulinelli, a sinistra del sentiero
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
                steel(w, 3, 126);
                Coins3D.nook(w, 4, 104);                         // nicchia passata di corsa col fuoco alle spalle: ci si torna nella radura
                break;
            case 22:
                steel(w, 4, 116);
                w.coin = new float[] {-2f, 0.8f, 123.5f};        // in fondo alla serra stretta, oltre tre piante carnivore in fila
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
                w.coin = new float[] {-2f, 0.8f, 129.5f};        // nella radura di una casella in mezzo al roveto: ci si salta dentro
                break;
            case 16:
                w.reinforceLikeOld();
                Branches3D.apply(w);                             // le isole con le casse (Passages3D), come nel vecchio
                Coins3D.nook(w, 4, 178);                         // nascosto: nella nicchia subito dietro l'ultimo muro, dal varco non si vede
                break;
            default: break;
        }
        tidyEnemies(w);
        if (id != 2 && id != 35) noGemsOnCrates(w);               // la gemma sopra la cassa è il tutorial del livello 2 (e delle casse dell'isola): altrove no
        fillGems(w, 105);
    }

    /** Toglie le gemme messe sopra le casse. */
    static void noGemsOnCrates(World3D w) {
        w.gemsList.removeIf(g -> {
            int col = World3D.xi5(g[0]), row = (int) Math.floor(g[2]);
            if (col < 0 || col >= w.W || row < 0 || row >= w.length || !w.crate[row * w.W + col]) return false;
            int h = Math.max(0, w.cell(col, row));
            return g[1] > h + 1.2f;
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
        crow(w, 0, 80.5f, false, -1f, 1f, 2.0f);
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
        add(w, Enemy3.ACORN, 1.5f, 142, false, 1f, 2f, 0); crow(w, 0.5f, 147, false, -0.5f, 2f, 2.0f); gemLine(w, 1.5f, 131, 134); gemLine(w, 1.5f, 144, 146);   // la gazza vola anche sopra il vuoto (non fino alla cresta)
        // 8. il finale: un ponte solo con una ghianda che ci balza sopra avanti e indietro, poi due fossi (3 e 4 righe) e il traguardo
        pit(w, 156, 166, 0, 1); pit(w, 156, 166, 3, 4); add(w, Enemy3.ACORN, 0f, 161.5f, true, 157f, 165f, 0); gemLine(w, 0, 155, 157); gemLine(w, 0, 165, 167);
        pit(w, 171, 173, 0, 4); arc(w, 0, 171, 173);
        pit(w, 178, 181, 0, 4); arc(w, 0, 178, 181);
        crow(w, 0, 185.5f, false, -2f, 2f, 2.0f); gemLine(w, 0, 184, 188);
        w.flagZ = 192;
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
        crow(w, 0, 86f, false, -2f, 2f, 2.2f);
        // 5. la diga di ghiaccio: si sale a gradini, in cima la gazza e la lepre, si riscende a gradini
        for (int x = 0; x < W; x++) {
            set(w, x, 98, 1); set(w, x, 99, 1); set(w, x, 100, 2); set(w, x, 101, 2);
            for (int z = 102; z <= 113; z++) set(w, x, z, 3);
            set(w, x, 114, 2); set(w, x, 115, 2); set(w, x, 116, 1); set(w, x, 117, 1);
        }
        gem(w, 0, 1.7f, 98.5f); gem(w, 0, 2.7f, 100.5f); crow(w, 0, 106, false, -2f, 2f, 5.2f); acorn(w, 0, 110);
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
        crow(w, 0, 182.5f, false, -2f, 2f, 3.4f);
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
        gem(w, -1, 0.7f, 241.5f); gem(w, 0, 0.7f, 246.5f); crow(w, 0, 244, false, -2f, 2f, 2.2f);
        gemLine(w, 0, 254, 258);
        w.flagZ = 264;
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
        snowman(w, -1, 267, 2f); snowman(w, 1, 271, 2f); gemLine3(w, 0, 2.7f, 265, 272);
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
        w.flagZ = 296;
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
        w.fireZones = new float[][] {{8, 1.5f, 20}, {44, 2.0f, 20}, {82, 0f}, {104, 2.5f, 18}, {150, 2.9f, 15}};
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
        w.flagZ = 188;
    }


    // ------------------------------------------------------------------ LIVELLO 31 · Rogo (20)
    /**
     * L'idea: la lava viva. La salamandra cammina e ogni tanto sputa fuoco davanti a sé (si passa quando ha appena finito, o le
     * si salta in testa da dietro); il lapillo schizza dalla lava e ricade (si salta mentre ricade). Prima una salamandra, poi un
     * lapillo, poi le salamandre nei varchi dei muri e il ponte con i lapilli ai lati, sempre col fuoco alle spalle. Il gettone è in
     * una nicchia a destra che si passa di corsa: nella radura il fuoco si ferma, e chi ha coraggio torna indietro a prenderlo.
     */
    private static void rogo(World3D w) {
        w.fireStart = -14f;
        w.fireZones = new float[][] {{8, 1.7f, 20}, {60, 2.2f, 20}, {114, 0f}, {136, 2.6f, 18}, {186, 3.0f, 15}};
        gemLine(w, 0, 2, 6);
        // 1. la salamandra viene incontro sulla corsia di sinistra; le gemme a destra
        sala(w, 1, 18, 13, 24); gemLine(w, 1, 14, 24);
        // 2. il lapillo: schizza dalla fossa di lava, si salta mentre ricade
        pit(w, 29, 32, 0, 4); lap(w, 2, 30, 2.4f, 3.2f); arc(w, 0, 29, 32);
        // 3. due muri con il varco, una salamandra davanti a ciascun varco
        wall(w, 40, 4); sala(w, 4, 38, 36, 39); wall(w, 47, 0); sala(w, 0, 45, 43, 46);
        gem(w, 2, 0.7f, 40.5f); gem(w, -2, 0.7f, 47.5f);
        // 4. il ponte stretto con i lapilli che schizzano dalla lava ai lati, a tempi diversi
        pit(w, 54, 70, 0, 1); pit(w, 54, 70, 3, 4); lap(w, 1, 57, 2.6f, 3.4f); lap(w, 3, 62, 2.2f, 3.4f); lap(w, 1, 67, 2.8f, 3.4f);
        gemLine(w, 0, 54, 70);
        // tronchi e getti, di corsa
        log(w, 76, 3.8f, 0f); jet(w, 2, 80, 2.8f, 0.9f); log(w, 84, 3.6f, 1.6f); sala(w, 2, 92, 88, 96); gemLine(w, -1, 88, 96);
        // 5. la nicchia del gettone (Coins3D.nook, corsia 4, riga 104): passandoci il fuoco incalza. Poi la radura: qui il fuoco
        //    si ferma, e si può tornare indietro alla nicchia
        gemLine(w, -1, 100, 108); crate(w, 0, 110); gem(w, -2, 1.9f, 110.5f);
        for (int x = 1; x <= 3; x++) { set(w, x, 118, 1); for (int z = 119; z <= 124; z++) set(w, x, z, 2); set(w, x, 125, 1); }
        sala(w, 2, 122, 119, 124, 2f); gemLine3(w, -2, 0.7f, 118, 124); crate(w, 1, 126); crate(w, 3, 126); gem(w, -1, 1.9f, 126.5f); gem(w, 1, 1.9f, 126.5f);
        lap(w, 2, 131, 2.4f, 3.2f); pit(w, 130, 132, 0, 4); arc(w, -1, 130, 132);
        // 6. il fuoco riparte: il fiume di lava con gli isolotti e un lapillo su ciascun salto
        pit(w, 140, 160, 0, 4); island(w, 140, 143, 1, 3); island(w, 147, 151, 0, 2); island(w, 155, 160, 2, 4);
        lap(w, 1, 145, 2.4f, 3.4f); lap(w, 3, 153, 2.6f, 3.4f); gem(w, 0, 0.7f, 141); gem(w, -1, 0.7f, 149); gem(w, 1, 0.7f, 157);
        // 7. lo scatto finale: muri con varco e salamandre, getti, le due strisce di lava con i lapilli ai bordi
        wall(w, 168, 2); sala(w, 2, 166, 164, 167); wall(w, 174, 0); jet(w, 0, 174, 2.6f, 0f); wall(w, 180, 4); sala(w, 4, 178, 176, 179);
        gem(w, 0, 0.7f, 168.5f); gem(w, -2, 0.7f, 174.5f); gem(w, 2, 0.7f, 180.5f);
        pit(w, 188, 204, 0, 0); pit(w, 188, 204, 4, 4); lap(w, 0, 191, 2.4f, 3f); lap(w, 4, 197, 2.4f, 3f); lap(w, 0, 202, 2.4f, 3f);
        sala(w, 2, 196, 190, 202); gemLine(w, 1, 188, 204);
        gemLine(w, 0, 208, 212);
        w.flagZ = 216;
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
        w.fireZones = new float[][] {{8, 1.7f, 22}, {50, 2.2f, 20}, {96, 0f}, {114, 2.7f, 18}, {170, 3.1f, 15}};
        gemLine(w, 0, 2, 6);
        // 1. riscaldamento: lapillo nella fossa, salamandra, una fila di getti
        pit(w, 16, 19, 0, 4); lap(w, 2, 17, 2.4f, 3.2f); arc(w, 0, 16, 19); sala(w, 3, 27, 23, 31); gemLine(w, -1, 23, 31);
        jet(w, 0, 36, 2.8f, 0f); jet(w, 2, 36, 2.8f, 0.9f); jet(w, 4, 36, 2.8f, 1.8f); gem(w, -1, 0.7f, 36.5f); gem(w, 1, 0.7f, 36.5f);
        // 2. il bivio: il canale di lava al centro; a sinistra la via diretta con i lapilli che schizzano dal canale, a destra muretti e getti
        pit(w, 44, 78, 2, 2);
        lap(w, 2, 50, 2.4f, 3.2f); lap(w, 2, 58, 2.2f, 3.2f); lap(w, 2, 66, 2.6f, 3.2f); lap(w, 2, 73, 2.3f, 3.2f);
        gemLine(w, -1.5f, 44, 78);
        for (int z : new int[] {50, 58, 66}) { set(w, 3, z, 1); set(w, 4, z, 1); }
        jet(w, 3, 54, 2.8f, 0f); jet(w, 4, 62, 2.8f, 1.4f); jet(w, 3, 70, 2.8f, 0.7f); gem(w, 1.5f, 1.7f, 50.5f); gem(w, 1.5f, 1.7f, 58.5f); gem(w, 1.5f, 1.7f, 66.5f);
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
        log(w, 198, 3.2f, 0f); log(w, 202, 3.2f, 1.6f); sala(w, 1, 210, 206, 214); sala(w, 3, 214, 208, 218);
        pit(w, 222, 224, 0, 4); arc(w, 0, 222, 224); gemLine(w, 0, 227, 230);
        w.flagZ = 232;
    }

    // ------------------------------------------------------------------ LIVELLO 22 · Primavera e api (10)
    /**
     * L'idea: la fuga. Nel giardino si imparano, uno alla volta e con calma, gli ostacoli che poi torneranno di corsa: i rovi (una
     * corsia resta libera), la rana che balza, la processionaria, la rondine in picchiata, il fiore a molla sul fiume, un ponte con
     * i rovi a slalom. Poi il nido cade e lo sciame insegue: gli stessi ostacoli, in un ordine nuovo e senza pause. Il gettone sta
     * su uno sperone a sinistra durante la fuga: prenderlo costa un secondo di vantaggio sullo sciame.
     */
    private static void api(World3D w) {
        gemLine(w, 0, 2, 6);
        // 1. i rovi: uno solo al centro (le gemme ci girano attorno), poi tre file a zig-zag con una corsia sempre libera
        thorn(w, 2, 15); gem(w, -1, 0.7f, 14.5f); gem(w, -1, 0.7f, 15.5f); gem(w, 1, 0.7f, 16.5f);
        thorn(w, 0, 21); thorn(w, 1, 21); thorn(w, 3, 25); thorn(w, 4, 25); thorn(w, 1, 29); thorn(w, 2, 29);
        gem(w, 1, 0.7f, 21.5f); gem(w, -1, 0.7f, 25.5f); gem(w, 1, 0.7f, 29.5f);
        // 2. la rana che balza di traverso e la processionaria (punge: non si schiaccia)
        acorn(w, 0, 35); hog(w, 0, 40, false, -2f, 2f); gemLine(w, 0, 36, 38);
        // 3. la rondine che scende lungo il sentiero, sopra un fossetto
        crow(w, 0, 48, true, 44, 53, 1.9f); pit(w, 49, 50, 0, 4); arc(w, 0, 49, 50);
        // 4. il fiume: il fiore a molla in riva lancia dall'altra parte
        padRow(w, 58, 0, 4); pit(w, 59, 67, 0, 4); flight(w, 58); gemLine(w, 0, 69, 71);
        // 5. il ponte con i rovi a slalom e la rana in fondo
        pit(w, 76, 86, 0, 0); pit(w, 76, 86, 4, 4); thorn(w, 1, 79); thorn(w, 3, 83); gem(w, 1, 0.7f, 79.5f); gem(w, -1, 0.7f, 83.5f); acorn(w, 0, 90);
        crate(w, 1, 95); crate(w, 3, 95); gem(w, -1, 1.9f, 95.5f); gem(w, 1, 1.9f, 95.5f);
        // il ciliegio col nido: passato il nido, lo sciame esce
        gemLine(w, 0, 100, 106); crow(w, 0, 103, false, -2f, 2f, 1.9f);
        w.hiveZ = 108;
        // ---- la fuga
        w.chase = 1;
        w.fireZones = new float[][] {{108f, 2.3f, 16}, {170f, 2.8f, 15}, {225f, 3.1f, 14}};
        gemLine(w, 0, 112, 117); crate(w, 0, 112); crate(w, 4, 112); crate(w, 1, 120); crate(w, 3, 120);
        // rovi a zig-zag, ma ora la corsia libera cambia lato
        thorn(w, 0, 128); thorn(w, 1, 128); thorn(w, 3, 132); thorn(w, 4, 132); thorn(w, 1, 136); thorn(w, 2, 136); thorn(w, 3, 136);
        gem(w, 1, 0.7f, 128.5f); gem(w, -1, 0.7f, 132.5f); gem(w, 2, 0.7f, 136.5f);
        // il fiume
        padRow(w, 144, 0, 4); pit(w, 145, 153, 0, 4); flight(w, 144);
        // lo sperone del gettone (facoltativo) a sinistra; sul sentiero una rana
        set(w, 0, 166, 1); for (int z = 167; z <= 172; z++) set(w, 0, z, 2); set(w, 0, 173, 1);
        gem(w, -2, 1.7f, 166.5f); acorn(w, 1f, 169); gemLine(w, 1, 158, 164);
        // il ponte stretto
        pit(w, 180, 190, 0, 1); pit(w, 180, 190, 3, 4); gemLine(w, 0, 180, 190);
        // la collinetta: salire rallenta, lo sciame si avvicina
        for (int x = 0; x < W; x++) { set(w, x, 196, 1); set(w, x, 197, 1); for (int z = 198; z <= 202; z++) set(w, x, z, 2); set(w, x, 203, 1); set(w, x, 204, 1); }
        gemLine3(w, 0, 2.7f, 198, 202);
        // lo sprint finale: rovi alternati, la processionaria, l'ultimo fosso
        thorn(w, 2, 210); thorn(w, 0, 214); thorn(w, 4, 214); thorn(w, 2, 218); hog(w, 0, 222, false, -2f, 2f);
        gem(w, -1, 0.7f, 210.5f); gem(w, 0, 0.7f, 214.5f); gem(w, 1, 0.7f, 218.5f);
        pit(w, 229, 231, 0, 4); arc(w, 0, 229, 231); gemLine(w, 0, 234, 238);
        w.flagZ = 244;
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
        // 1. la pianta sola, con la gemma sopra: da chiusa la si schiaccia
        plant(w, 2, 14); gem(w, 0, 1.4f, 14.5f); gemLine(w, 0, 11, 13);
        // due piante sfalsate: si passa tra un morso e l'altro
        plant(w, 1, 20); plant(w, 3, 23); gem(w, -1, 1.4f, 20.5f); gem(w, 1, 1.4f, 23.5f);
        // 2. la rana: si gira verso di te e balza
        frog(w, 2, 31); gemLine(w, -2, 28, 33);
        // il ruscello con una rana per sponda
        frog(w, 1, 37); pit(w, 40, 42, 0, 4); arc(w, 0, 40, 42); frog(w, 3, 45);
        // 3. le terrazze fiorite: si sale, due piante sopra, si scende
        for (int x = 0; x < W; x++) { set(w, x, 50, 1); set(w, x, 51, 1); for (int z = 52; z <= 61; z++) set(w, x, z, 2); set(w, x, 62, 1); set(w, x, 63, 1); }
        plant(w, 1, 55, 2f); plant(w, 3, 58, 2f); gem(w, -1, 3.4f, 55.5f); gem(w, 1, 3.4f, 58.5f); gemLine3(w, 0, 2.7f, 53, 54);
        // 4. tre siepi con un varco: nella prima il varco è libero, nella seconda c'è una rana dopo, nella terza la pianta nel varco
        wall(w, 70, 2); gem(w, 0, 0.7f, 70.5f);
        wall(w, 76, 0); gem(w, -2, 0.7f, 76.5f); frog(w, 1, 79);
        wall(w, 84, 4); plant(w, 4, 84); gem(w, 2, 1.4f, 84.5f); frog(w, 2, 87);
        // 5. il fiume col fiore a molla: sull'altra sponda una rana aspetta chi atterra
        padRow(w, 93, 0, 4); pit(w, 94, 102, 0, 4); flight(w, 93); frog(w, 2, 106);
        // 6. la serra del gettone (facoltativa): a sinistra un corridoio largo una corsia, chiuso da una siepe alta, con tre piante
        //    in fila. Sul sentiero intanto casse (una rinforzata) e una rana
        for (int z = 110; z <= 125; z++) set(w, 1, z, 5);             // siepe alta cinque: non la si scavalca, si entra solo dal fondo
        set(w, 0, 125, 5);
        plant(w, 0, 114); plant(w, 0, 117); plant(w, 0, 120);
        crate(w, 3, 116); crate(w, 4, 116); gem(w, 1, 1.9f, 116.5f); gem(w, 2, 1.9f, 116.5f); frog(w, 3, 121); gemLine(w, 0.5f, 108, 111);
        // 7. il delta: isolotti con rane e piante
        pit(w, 132, 154, 0, 4); island(w, 132, 136, 1, 3); island(w, 140, 145, 0, 2); island(w, 149, 154, 2, 4);
        frog(w, 2, 134); plant(w, 1, 143); frog(w, 3, 152); gem(w, 0, 0.7f, 135); gem(w, -1, 0.7f, 141); gem(w, 1, 0.7f, 150);
        // 8. il finale: piante a coppie ai lati con la rana in mezzo, poi un muretto e l'ultimo ruscello
        plant(w, 0, 161); plant(w, 4, 161); frog(w, 2, 164); plant(w, 1, 168); plant(w, 3, 168);
        gem(w, 0, 0.7f, 160.5f); gem(w, 0, 0.7f, 168.5f);
        stones(w, 173, new int[] {1, 1, 0, 1, 1}); pit(w, 177, 179, 0, 4); arc(w, 0, 177, 179); gemLine(w, 0, 182, 185);
        w.flagZ = 188;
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
        thornPath(w, 14, 24, 2); gemLine(w, 0, 14, 24); plant(w, 2, 28); gem(w, 0, 1.4f, 28.5f);
        // 2. il sentiero che svolta due volte
        thornPath(w, 34, 41, 1); thornPath(w, 42, 49, 3); gemLine(w, -1, 34, 41); gemLine(w, 1, 42, 49);
        // 3. il sentiero che si divide: a sinistra la rana e più gemme, a destra la pianta; in mezzo il roveto
        for (int z = 54; z <= 66; z += 2) for (int x = 1; x <= 3; x++) thorn(w, x, z);
        frog(w, 0, 60); gemLine(w, -2, 54, 66); plant(w, 4, 61); gem(w, 2, 1.4f, 61.5f);
        // 4. la terrazza spinosa: si sale, in cima il sentiero fa lo slalom tra i rovi, si scende
        for (int x = 0; x < W; x++) { set(w, x, 72, 1); set(w, x, 73, 1); for (int z = 74; z <= 83; z++) set(w, x, z, 2); set(w, x, 84, 1); set(w, x, 85, 1); }
        for (int z = 74; z <= 83; z++) { thorn(w, 0, z); thorn(w, 4, z); }
        thorn(w, 1, 76); thorn(w, 2, 76); thorn(w, 2, 79); thorn(w, 3, 79); thorn(w, 1, 82); thorn(w, 2, 82);
        gem(w, 1, 2.7f, 76.5f); gem(w, -1, 2.7f, 79.5f); gem(w, 1, 2.7f, 82.5f);
        // 5. il roveto intero: il fiore a molla lo scavalca (ai lati dei fiori, rovi)
        thorn(w, 0, 92); thorn(w, 4, 92); padRow(w, 92, 1, 3);
        for (int z = 93; z <= 100; z++) for (int x = 0; x < W; x++) thorn(w, x, z);
        flight(w, 92);
        // 6. le rane abitano il sentiero: si salta loro in testa o si aspetta che balzino
        thornPath(w, 108, 120, 2); frog(w, 2, 111); frog(w, 2, 117); gemLine(w, 0, 108, 109); gemLine(w, 0, 119, 120);
        // 7. il roveto del gettone (facoltativo) a sinistra: rovi fitti su due corsie, con una radura di una casella. Il sentiero a
        //    destra ha una pianta, casse (una rinforzata) e una rana
        for (int z = 124; z <= 134; z++) for (int x = 0; x <= 1; x++) if (!(x == 0 && z == 129)) thorn(w, x, z);
        plant(w, 3, 127); gem(w, 1, 1.4f, 127.5f); crate(w, 2, 140); crate(w, 4, 140); gem(w, 0, 1.9f, 140.5f); gem(w, 2, 1.9f, 140.5f); frog(w, 3, 134);
        // 8. l'esame: il ponte stretto a zig-zag tra rovi e acqua, con pianta e rana; poi il fiume col fiore a molla
        pit(w, 148, 170, 0, 4);
        for (int z = 148; z <= 155; z++) set(w, 1, z, 0);
        for (int z = 155; z <= 163; z++) set(w, 3, z, 0);
        for (int z = 155; z <= 155; z++) set(w, 2, z, 0);
        for (int z = 163; z <= 170; z++) set(w, 2, z, 0);
        set(w, 2, 163, 0); plant(w, 1, 151); frog(w, 3, 159); thorn(w, 2, 167);
        gem(w, -1, 0.7f, 149.5f); gem(w, 0, 0.7f, 155.5f); gem(w, 1, 0.7f, 160.5f); gem(w, 0, 1.6f, 167.5f);
        padRow(w, 178, 0, 4); pit(w, 179, 187, 0, 4); flight(w, 178); frog(w, 1, 192); frog(w, 3, 195); gemLine(w, 0, 190, 198);
        w.flagZ = 204;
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
        w.flagZ = 196;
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
        w.flagZ = 212;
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
        w.flagZ = 248;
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
